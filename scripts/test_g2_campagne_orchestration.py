"""Épreuve du branchement de la charte dans le lanceur (scripts/g2_campagne.py, porte P6) : le contrôle avant lancement et le verrou
sont remplacés par des doubles, et les vagues de runs par un enregistreur ; aucune JVM n'est lancée, aucun vrai verrou n'est touché.
Usage : python -I scripts/test_g2_campagne_orchestration.py. Python standard (unittest).
"""
import importlib.util
import pathlib
import sys
import types
import unittest

SPEC = importlib.util.spec_from_file_location("campagne", pathlib.Path(__file__).resolve().parent / "g2_campagne.py")
C = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(C)


class Refus(Exception):
    pass


class Orchestration(unittest.TestCase):

    def setUp(self):
        self.events = []
        self.preflight_code, self.lock_refused, self.waves_fail = 0, False, False
        test = self

        preflight = types.SimpleNamespace(CAMPAIGNS={"E3G2": {}, "E2G2v2": {}})
        def pf_main(argv):
            test.events.append(("preflight", argv[1]))
            return test.preflight_code
        preflight.main = pf_main

        verrou = types.SimpleNamespace(Refus=Refus, lock_path=lambda: pathlib.Path("verrou-de-test.json"))
        def take(lock, holder, phase, purpose, pid=None, jvm=0):
            if test.lock_refused:
                raise Refus("tenu par Solutions E4")
            test.events.append(("prendre", holder, phase, purpose, pid is not None, jvm))
        verrou.take = take
        verrou.release = lambda lock, holder: test.events.append(("rendre", holder))

        def waves(args, units, commit, directory):
            test.events.append(("vagues", len(units)))
            if test.waves_fail:
                raise RuntimeError("worker en échec")

        self.saved = C._script, C.run_waves, sys.argv
        C._script = lambda name: {"g2_preflight": preflight, "g2_verrou": verrou}[name]
        C.run_waves = waves

    def tearDown(self):
        C._script, C.run_waves, sys.argv = self.saved

    def launch(self, *argv):
        sys.argv = ["g2_campagne.py", *argv]
        C.main()

    def kinds(self):
        return [e[0] for e in self.events]

    def test_green_takes_runs_and_releases(self):
        self.launch("E3G2", "--workers", "3")
        self.assertEqual(self.kinds(), ["preflight", "prendre", "vagues", "rendre"])
        self.assertEqual(self.events[1], ("prendre", "orchestrateur", "campagne", "E3G2", True, 3))
        self.assertEqual(self.events[2], ("vagues", 155))

    def test_red_preflight_launches_nothing(self):
        self.preflight_code = 1
        with self.assertRaises(SystemExit):
            self.launch("E3G2")
        self.assertEqual(self.kinds(), ["preflight"])

    def test_refused_lock_launches_nothing(self):
        self.lock_refused = True
        with self.assertRaises(SystemExit):
            self.launch("E2G2v2")
        self.assertEqual(self.kinds(), ["preflight"])

    def test_lock_released_when_a_wave_fails(self):
        self.waves_fail = True
        with self.assertRaises(RuntimeError):
            self.launch("E3G2")
        self.assertEqual(self.kinds(), ["preflight", "prendre", "vagues", "rendre"])

    def test_listing_needs_neither_preflight_nor_lock(self):
        self.launch("E3G2", "--lister")
        self.assertEqual(self.events, [])

    def test_older_campaign_is_locked_without_preflight(self):
        self.launch("E2G2")
        self.assertEqual(self.kinds(), ["prendre", "vagues", "rendre"])


class UnitesH2B(unittest.TestCase):
    """D5-63 : unités du lot H2-B ; noms des répliques ; une réplique n'écrase ni le témoin gelé ni une autre réplique."""

    def test_noms_des_repliques(self):
        u = dict(scenario="S2", method="M0", seed=10, replica=0)
        self.assertEqual(C.run_name(u), "S2-M0-g10")
        self.assertEqual(C.run_name(dict(u, replica=1)), "S2-M0-g10-r1")  # témoin gelé : nom inchangé
        self.assertEqual(C.run_name(dict(u, replica=3)), "S2-M0-g10-r3")

    def test_campagne_s2(self):
        units = C.h2b("S2", C.S2_SEEDS)
        self.assertEqual(len(units), 25)
        keys = {(u["condition"], C.run_name(u)) for u in units}
        self.assertEqual(len(keys), 25)  # aucun couple (dossier, nom) partagé
        for u in units:
            self.assertEqual(u["lots"], C.V2)
            self.assertEqual(u["g2condition"], "C2")
            if u["condition"] == "sansVar":
                self.assertEqual(u["replica"], 0)
                self.assertIn("-Dg2.sansVariablesAcquises=true", u["props"])
            else:
                self.assertEqual(u["condition"], f"AA{u['replica']}")
                self.assertIn(u["replica"], range(2, 6))
                self.assertNotIn("-Dg2.sansVariablesAcquises=true", u["props"])
        self.assertEqual(sorted({u["condition"] for u in units}), ["AA2", "AA3", "AA4", "AA5", "sansVar"])

    def test_essai_a_blanc(self):
        units = C.h2b("S2", [10], C.BLANC, replicas=[2], regression=True)
        self.assertEqual([u["condition"] for u in units], ["C2", "sansVar", "AA2"])
        for u in units:
            for p in C.BLANC:
                self.assertIn(p, u["props"])
        self.assertNotIn("-Dg2.sansVariablesAcquises=true", units[0]["props"])


if __name__ == "__main__":
    unittest.main(verbosity=1)
