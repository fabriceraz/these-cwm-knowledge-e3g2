"""Épreuve de scripts/g2_s8.py (S8 d'E4G2, déterminisme de deux runs d'E3G2).

Tout est construit dans un répertoire temporaire déclaré comme %LOCALAPPDATA%, avec une fausse racine de dépôt : aucun référentiel de
campagne n'est lu, aucune JVM n'est lancée (le lancement est éprouvé avec un faux processus Java et un faux état du verrou). Le test
échoue si la comparaison donne « identique » malgré une décision, une stabilité, un coût ou une décision de gouvernance qui diffère, si
elle compte une durée comme un écart, si elle confond un attribut changé avec une ligne d'une autre forme, si elle accepte un run absent,
si le contrôle du journal laisse passer d'autres propriétés ou deux lignes « ok », si la commande s'écarte de celle des campagnes, ou si
le lancement part sans le verrou voulu, écrase une copie de base, ne copie pas la base ou ne compresse pas les référentiels.
Usage : python -I scripts/test_g2_s8.py. Python standard (unittest).
"""
import gzip
import importlib.util
import json
import os
import pathlib
import shutil
import tempfile
import unittest
from unittest import mock

HERE = pathlib.Path(__file__).resolve().parent
TMP = pathlib.Path(tempfile.mkdtemp(prefix="test-g2-s8-"))
os.environ["LOCALAPPDATA"] = str(TMP)  # avant le chargement : g2_compresser fixe son répertoire à l'import


def _load():
    spec = importlib.util.spec_from_file_location("g2_s8_teste", HERE / "g2_s8.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


M = _load()
WORK = TMP / "cwmk-g2"
HOLDER = "orchestrateur"
PROPS = "-Doracle.single=true -Dg2.ontologie=v2 -De3.seededDbPerWorker=true"
LOTS = "C,O,Q,B,G,V,R,A,D,M"


def xmi(status="confirmed", stability="2", observed="0.25"):
    return ('<?xml version="1.0" encoding="UTF-8"?>\n'
            '<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" xmlns:reinjection="http://r" xmlns:governance="http://g">\n'
            '  <reinjection:ReinjectionPolicy name="pol-1"/>\n'
            f'  <reinjection:ReinjectionDecision name="dec-a@1" status="{status}" reason="accepted" quality="0.8" stability="{stability}"'
            ' policy="/0"/>\n'
            '  <reinjection:ReinjectionDecision name="dec-b@2" reason="lowQuality" quality="0.1" stability="1" policy="/0"/>\n'
            f'  <governance:GovernanceDecision name="gov@1" rule="hold" observedCost="{observed}"/>\n'
            '</xmi:XMI>\n')


def output(position=3, cost=1.5, seconds=10.0, cpu=2.0, tests=158, nanos=(110458825000, 1479672200)):
    return {"metadata": {"gitCommit": "1c175f9", "gitWorkingTreeModified": False, "configuration": {"referentielSha256": "x"}},
            "cycles": [{"cycle": 1, "governance": {"alarm": False, "position": position, "rule": "hold", "next": ["s2", "s5"]},
                        "strategies": {"s2": {"cost": cost, "cpuSeconds": cpu}}}],
            "summary": {"Q4": 0.5, "Q5seconds": seconds}, "costs": {"s2": cost},
            "consistencyByReasoner": {"0": [tests, *nanos]}}


def write_run(json_dir, ref_dir, method, text, data, gz=False):
    nom = f"S2-{method}-g15"
    (json_dir / method).mkdir(parents=True, exist_ok=True)
    (json_dir / method / f"{nom}.json").write_text(json.dumps(data), encoding="utf-8")
    ref_dir.mkdir(parents=True, exist_ok=True)
    if gz:
        with gzip.open(ref_dir / f"{nom}.xmi.gz", "wb") as f:
            f.write(text.encode("utf-8"))
    else:
        (ref_dir / f"{nom}.xmi").write_bytes(text.encode("utf-8"))  # mêmes octets que le .gz (write_text mettrait CRLF sous Windows)


class Base(unittest.TestCase):
    def setUp(self):
        for p in (WORK, TMP / "depot"):
            shutil.rmtree(p, ignore_errors=True)
        self.root = TMP / "depot"
        self.root.mkdir()
        self.patch = mock.patch.object(M, "ROOT", self.root)
        self.patch.start()
        self.addCleanup(self.patch.stop)

    def runs(self, new=None, ref=None, gz=False):
        """Référence et rejeu des deux runs ; new et ref : {méthode: (texte XMI, sortie JSON)}."""
        for m in M.RUNS:
            rt, rd = (ref or {}).get(m, (xmi(), output()))
            write_run(self.root / "results/G2/E3G2", WORK / f"runs-E3G2-{m}", m, rt, rd, gz=gz)
            if new is not None and m in new and new[m] is None:
                continue
            nt, nd = (new or {}).get(m, (xmi(), output()))
            write_run(self.root / M.OUT, WORK / f"{M.PREFIX}-{m}", m, nt, nd)
        return M.compare()


class Comparaison(Base):
    def test_identiques(self):
        rows, ok = self.runs()
        self.assertTrue(ok)
        self.assertEqual({v["statut"] for v in rows.values()}, {"identique"})

    def test_reference_compressee(self):
        rows, ok = self.runs(gz=True)
        self.assertTrue(ok)
        self.assertEqual(rows["M4"]["statut"], "identique")

    def test_durees_ignorees(self):
        rows, ok = self.runs(new={"M4": (xmi(), output(seconds=99.0, cpu=7.0))})
        self.assertTrue(ok)
        self.assertEqual(rows["M4"]["json"]["ecarts"], 0)
        self.assertEqual(rows["M4"]["statut"], "identique")

    def test_nanosecondes_du_raisonneur_ignorees(self):
        rows, ok = self.runs(new={"M4": (xmi(), output(nanos=(100847894000, 1558894600)))})
        self.assertTrue(ok)
        self.assertEqual(rows["M4"]["statut"], "identique")

    def test_nombre_de_tests_du_raisonneur_compare(self):
        rows, ok = self.runs(new={"M3": (xmi(), output(tests=157))})
        self.assertFalse(ok)
        self.assertEqual(rows["M3"]["statut"], "DIFFÉRENT")

    def test_attribut_seul(self):
        rows, ok = self.runs(new={"M3": (xmi(observed="0.31"), output())})
        self.assertTrue(ok)
        self.assertEqual(rows["M3"]["statut"], "décisions et coûts identiques")
        self.assertEqual(rows["M3"]["referentiels"]["attributsQuiDifferent"], {"observedCost": 1})
        self.assertEqual(rows["M3"]["referentiels"]["autresLignes"], 0)

    def test_ligne_en_plus(self):
        text = xmi().replace("</xmi:XMI>", '  <governance:GovernanceDecision name="gov@2" rule="tighten"/>\n</xmi:XMI>')
        rows, ok = self.runs(new={"M4": (text, output())})
        self.assertFalse(ok)  # aucune décision de réinjection ni grandeur JSON ne change, mais une décision de gouvernance s'ajoute
        self.assertEqual(rows["M4"]["statut"], "DIFFÉRENT")
        self.assertGreater(rows["M4"]["referentiels"]["autresLignes"], 0)

    def test_statut_different(self):
        rows, ok = self.runs(new={"M4": (xmi(status="rejected"), output())})
        self.assertFalse(ok)
        self.assertEqual(rows["M4"]["statut"], "DIFFÉRENT")
        self.assertEqual(rows["M4"]["decisions"]["ecartsEssentiels"], {"status": 1})

    def test_stabilite_differente(self):
        rows, ok = self.runs(new={"M3": (xmi(stability="3"), output())})
        self.assertFalse(ok)
        self.assertEqual(rows["M3"]["statut"], "DIFFÉRENT")

    def test_cout_different(self):
        rows, ok = self.runs(new={"M4": (xmi(), output(cost=1.6))})
        self.assertFalse(ok)
        self.assertEqual(rows["M4"]["statut"], "DIFFÉRENT")
        self.assertGreaterEqual(rows["M4"]["json"]["ecarts"], 2)

    def test_gouvernance_differente(self):
        rows, ok = self.runs(new={"M4": (xmi(), output(position=4))})
        self.assertFalse(ok)
        self.assertEqual(rows["M4"]["statut"], "DIFFÉRENT")

    def test_run_absent(self):
        rows, ok = self.runs(new={"M3": None})
        self.assertFalse(ok)
        self.assertEqual(rows["M3"]["statut"], "absent")


def journal(lines):
    path = TMP / "depot" / "results/G2/E3G2" / "journal.txt"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return path


GOOD = [f"2026-11-09T18:12:28 w2 M4/S2-M4-g15 ok 1270 s lots={LOTS} {PROPS} ; compressé, 38893107 -> 2463902 octets",
        f"2026-11-09T18:25:02 w1 M3/S2-M3-g15 ok 1289 s lots={LOTS} {PROPS} ; compressé, 32802636 -> 2157842 octets",
        f"2026-11-09T11:20:25 w1 M1/S2-M1-g15 ok 1156 s lots={LOTS} -Doracle.single=true -Dg2.ontologie=v2 ; compressé, 1 -> 1 octets"]


class Journal(Base):
    def test_conforme(self):
        self.assertEqual(M.journal_check(journal(GOOD + ["2026-11-09T19:00:00 w1 M4/S2-M4-g15 reprise ok ; déjà compressé"])), [])

    def test_autres_proprietes(self):
        bad = [GOOD[0].replace(" -De3.seededDbPerWorker=true", ""), GOOD[1]]
        self.assertEqual(len(M.journal_check(journal(bad))), 1)

    def test_autres_lots(self):
        bad = [GOOD[0], GOOD[1].replace(f"lots={LOTS}", "lots=C,O,Q,B")]
        self.assertEqual(len(M.journal_check(journal(bad))), 1)

    def test_deux_lignes_ok(self):
        self.assertEqual(len(M.journal_check(journal(GOOD + [GOOD[0]]))), 1)

    def test_run_manquant(self):
        self.assertEqual(len(M.journal_check(journal(GOOD[1:]))), 1)

    def test_commande_des_campagnes(self):
        cmd = M.command("M4", "java", "cp")
        self.assertEqual(cmd, ["java", "-Xmx4g", "-Doracle.single=true", "-Dg2.ontologie=v2", "-De3.seededDbPerWorker=true",
                               "-Dg2.traces=true", f"-Dg2.lots={LOTS}", "-Dg2.condition=C2", "-De3.home=cwmk-g2",
                               "-De3.refDir=runs-E4G2-S8-M4", "-De3.scenario=S2", "-De3.method=M4", "-De3.seed=15", "-De3.replica=0",
                               "-De3.out=results/G2/E4G2-S8/M4", "-De3.dbSuffix=-s8m4", "-cp", "cp",
                               "mg.univfianar.these.cwmk.experiments.e3.E3Run", str(self.root)])


def slot(holder=HOLDER, jvm=2, phase="creneau"):
    return {"etat": "tenu", "verrou": {"par": holder, "phase": phase, "jvm": jvm}}


class Lancement(Base):
    def setUp(self):
        super().setUp()
        journal(GOOD)
        (WORK / "h2" / "S2-g15").mkdir(parents=True)
        (WORK / "h2" / "S2-g15" / "base.mv.db").write_text("base", encoding="utf-8")
        self.calls = []

    def fake_java(self):
        def call(cmd, **kwargs):
            self.calls.append(cmd)
            value = {a.split("=", 1)[0]: a.split("=", 1)[1] for a in cmd if a.startswith("-D") and "=" in a}
            self.assertEqual(cmd[cmd.index("-cp") + 1], "classes;lib.jar")
            self.assertTrue((WORK / "h2" / f"S2-g15{value['-De3.dbSuffix']}" / "base.mv.db").exists())
            nom = f"S2-{value['-De3.method']}-g15"
            (WORK / value["-De3.refDir"]).mkdir(parents=True, exist_ok=True)
            path = WORK / value["-De3.refDir"] / f"{nom}.xmi"
            path.write_bytes(xmi().encode("utf-8"))
            data = output()
            data["metadata"]["configuration"]["referentielSha256"] = M.REF.referential_sha256(path)
            (self.root / value["-De3.out"] / f"{nom}.json").write_text(json.dumps(data), encoding="utf-8")
            return 0
        return call

    def launch(self, state):
        env = {"JAVA_HOME": str(TMP / "jdk"), "G2_CP": "classes;lib.jar"}
        with mock.patch.dict(os.environ, env), mock.patch.object(M, "lock_state", lambda tool: state), \
                mock.patch.object(M.subprocess, "call", self.fake_java()), mock.patch.object(M, "STAGGER_S", 0):
            M.launch(HOLDER, "outil")

    def test_lance_copie_et_compresse(self):
        self.launch(slot())
        self.assertEqual(len(self.calls), 2)
        for m, s in M.RUNS.items():
            self.assertTrue((WORK / f"runs-E4G2-S8-{m}" / f"S2-{m}-g15.xmi.gz").exists())
            self.assertFalse((WORK / f"runs-E4G2-S8-{m}" / f"S2-{m}-g15.xmi").exists())
            self.assertTrue((WORK / "h2" / f"S2-g15-{s}").is_dir())
        log = (self.root / M.OUT / "journal.txt").read_text(encoding="utf-8")
        self.assertEqual(log.count(" ok "), 2)
        rows, ok = M.compare(reference=self.root / M.OUT, ref_prefix=M.PREFIX)  # le rejeu comparé à lui-même
        self.assertTrue(ok)

    def test_sans_verrou(self):
        for state in ({"etat": "libre", "verrou": None}, slot(holder="solutions-e4"), slot(jvm=1), slot(phase="campagne"), None):
            with self.assertRaises(SystemExit):
                self.launch(state)
        self.assertEqual(self.calls, [])
        self.assertFalse((self.root / M.OUT).exists())

    def test_copie_deja_presente(self):
        (WORK / "h2" / "S2-g15-s8m3").mkdir()
        with self.assertRaises(SystemExit):
            self.launch(slot())
        self.assertEqual(self.calls, [])

    def test_journal_non_conforme(self):
        journal(GOOD[1:])
        with self.assertRaises(SystemExit):
            self.launch(slot())
        self.assertEqual(self.calls, [])

    def test_comparer_sans_verrou(self):
        with mock.patch.object(M, "lock_state", lambda tool: slot(holder="solutions-e4")), self.assertRaises(SystemExit):
            M.main(["g2_s8", "comparer", "--par", HOLDER])


if __name__ == "__main__":
    try:
        unittest.main(verbosity=1)
    finally:
        shutil.rmtree(TMP, ignore_errors=True)
