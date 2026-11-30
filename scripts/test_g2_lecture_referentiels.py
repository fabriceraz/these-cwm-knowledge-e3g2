"""Épreuve de scripts/g2_lecture_referentiels.py (demande au paquet du 19/11/2026, 9-D10 et 9-D11) sur des référentiels construits, au
format XMI de la génération 2. Aucun référentiel de campagne n'est lu, aucune JVM n'est lancée.

Le test échoue si O^act est recalculé avec un statut lu après le cycle, ou sans tenir compte de l'ordre des décisions d'un même cycle ; si
un axiome présent dans deux objets confirmés est compté deux fois ; si la composition se trompe de sorte, de classe, de famille ou de
stratégie ; si un écart avec les confirmés enregistrés, une taille de O^e qui varie ou un axiome acquis identique à un axiome expert passe
le contrôle ; si les cycles de vigueur, d'évaluation et de validité d'une règle sont faux ; si une empreinte différente ou un verrou tenu
par un autre laisse écrire une sortie.
Usage : python -I scripts/test_g2_lecture_referentiels.py [<chemin d'une version de g2_lecture_referentiels.py>]. Python standard.
"""
import hashlib
import importlib.util
import json
import pathlib
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
SCRIPT = pathlib.Path(sys.argv.pop(1)).resolve() if len(sys.argv) > 1 and sys.argv[1].endswith(".py") else HERE / "g2_lecture_referentiels.py"
SPEC = importlib.util.spec_from_file_location("g2_lecture_referentiels_teste", SCRIPT)
G = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(G)
NS = "http://fianarantsoa.mg/these/education#"
O_E = 5  # |O^e| enregistré par les sorties construites


def cls(name):
    return f'    <element xsi:type="ontology:AtomicClass" name="{name}" uri="{NS}{name}"/>'


def ind(name):
    return f'    <element xsi:type="ontology:Individual" name="{name}" uri="{NS}{name}"/>'


def xmi(logical="/1/@element.4", second_owner=False, same_cycle_reversed=False):
    expert = ['  <ontology:Ontology name="expert" uri="urn:expert">', cls("A"), cls("PreditSansSuivi"), cls("B"),
              '    <element xsi:type="dL:SubClassOf" subClass="/0/@element.0" superClass="/0/@element.2"/>', "  </ontology:Ontology>"]
    acquired = ['  <ontology:Ontology name="acquis" uri="urn:acquis">', ind("i1"), ind("i2"),
                '    <element xsi:type="dL:ClassAssertion" individual="/1/@element.0" type="/0/@element.1"/>',
                '    <element xsi:type="dL:ClassAssertion" individual="/1/@element.1" type="/0/@element.1"/>',
                '    <element xsi:type="dL:SubClassOf" subClass="/0/@element.2" superClass="/0/@element.1"/>',
                '    <element xsi:type="dL:SubClassOf" subClass="/0/@element.0" superClass="/0/@element.2"/>',  # = axiome expert
                '    <element xsi:type="dL:ClassAssertion" individual="/1/@element.0" type="/0/@element.1"/>',  # doublon de 2
                "  </ontology:Ontology>"]

    def unit(name, cycle, model, content=None):
        attrs = f' content="{content}"' if content else ""
        return (f'  <acquiredExplicit:AcquiredKnowledge name="{name}"{attrs}>\n    <provenance name="prov-{name}" cycle="{cycle}" '
                f'strategy="{model}"/>\n  </acquiredExplicit:AcquiredKnowledge>')

    def decision(knowledge, cycle, status="tentative", reason="accepted"):
        attrs = f' cycle="{cycle}" knowledge="{knowledge}" policy="/5" quality="0.9" stability="1"'
        attrs += "" if status == "tentative" else f' status="{status}"'
        attrs += "" if reason == "accepted" else f' reason="{reason}"'
        return f'  <reinjection:ReinjectionDecision name="dec{knowledge}@{cycle}"{attrs}/>'

    pred_content = "/1/@element.2 /1/@element.3"
    roots = ["\n".join(expert), "\n".join(acquired)]  # /0, /1
    roots += [f'  <learning:SemanticDataMining name="{s}"/>' for s in ("s6a", "s1a", "s4a")]  # /2 à /4
    roots += ['  <reinjection:ReinjectionPolicy name="theta2-statistical" rejectThreshold="0.5" acceptThreshold="0.85"/>']  # /5
    roots += [unit("s6a-2-1", 2, "/2", pred_content),  # /6
              unit("s1a-1-1", 1, "/3"),  # /7
              '  <learning:StatisticalDescriptor name="stat-s1a-1-1" estimate="regle:A=&gt;PreditSansSuivi = 0.7" unit="/7"/>',  # /8
              unit("s4a-3-1", 3, "/4", logical),  # /9
              unit("s6b-2-1", 2, "/2", "/1/@element.6" if second_owner else "/1/@element.3")]  # /10
    rule = [decision("/7", 1, reason="quarantined"), decision("/7", 2, "confirmed"), decision("/7", 4, reason="demoted"),
            decision("/7", 6, "rejected", "expired")]
    pred = [decision("/6", 2, "confirmed"), decision("/6", 3, "rejected", "demoted")]
    if same_cycle_reversed:  # au cycle 3, la décision écrite en dernier l'emporte : confirmed, puis tentative
        pred = [decision("/6", 2, "confirmed"), decision("/6", 3, "confirmed"), decision("/6", 3, reason="demoted")]
    roots += rule + pred + [decision("/9", 3, "confirmed"), decision("/10", 2, "confirmed"), decision("/10", 3, "rejected", "demoted")]
    roots += ['  <reinjection:RuleValidityEvaluation name="validite-s1a-1-1@3" cycle="3" knowledge="/7" confirmedSince="2" '
              'coveredCount="10" validity="0.7"/>']
    head = ('<?xml version="1.0" encoding="UTF-8"?>\n<xmi:XMI xmi:version="2.0" xmlns:xmi="http://www.omg.org/XMI" '
            'xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:acquiredExplicit="urn:ae" xmlns:dL="urn:dl" '
            'xmlns:learning="urn:learning" xmlns:ontology="urn:ontology" xmlns:reinjection="urn:reinjection">')
    return head + "\n" + "\n".join(roots) + "\n</xmi:XMI>\n"


# Confirmés et axiomes acquis attendus : cycle 2 = s6a-2-1, s6b-2-1, s1a-1-1 (2 assertions distinctes) ; cycle 3 = s1a-1-1, s4a-3-1
# (1 axiome) ; à partir du cycle 4 = s4a-3-1 (1 axiome).
EXPECTED = {1: (0, 0), 2: (3, 2), 3: (2, 1)} | {t: (1, 1) for t in range(4, 17)}


def run_json(sha="0" * 64, expected=EXPECTED, shift=None):
    cycles = []
    for t in range(1, 17):
        conf, acq = expected[t]
        size = {"confirmed": conf, "activeAxioms": O_E + acq + (1 if shift == t else 0)}
        cycles.append({"cycle": t, "size": size, "configuration": {"policy": {"w": 3}},
                       "validationRegles": {"evaluees": {"s1a-1-1": 0.7} if t == 3 else {}}})
    return {"metadata": {"configuration": {"referentielSha256": sha}}, "cycles": cycles}


class Fixture(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.dir = pathlib.Path(self.tmp.name)

    def tearDown(self):
        self.tmp.cleanup()

    def read(self, run=None, **kw):
        path = self.dir / "ref.xmi"
        path.write_text(xmi(**kw), encoding="utf-8")
        return G.read_run(path, run or run_json(), "essai")


class Composition(Fixture):
    def test_oact_par_cycle(self):
        r = self.read()
        self.assertEqual(r["tailleOe"], O_E)
        for t, (conf, acq) in EXPECTED.items():
            c = r["cycles"][str(t)]
            self.assertEqual((c["confirmes"], c["axiomesAcquis"]), (conf, acq), t)
        c2 = r["cycles"]["2"]
        self.assertEqual(c2["parSorte"], {"ClassAssertion": 2})
        self.assertEqual(c2["assertionsParClasse"], {"PreditSansSuivi": 2})
        self.assertEqual(c2["parFamille"], {"assertion": 2})
        self.assertEqual(c2["parStrategie"], {"s6a": 2})  # s6b-2-1 porte la même assertion que s6a-2-1, sous la même stratégie
        self.assertEqual(r["cycles"]["3"]["parSorte"], {"SubClassOf": 1})
        self.assertEqual(r["cycles"]["3"]["parFamille"], {"logique": 1})
        self.assertEqual(r["cycles"]["3"]["parStrategie"], {"s4a": 1})
        self.assertEqual(r["w"], [3])

    def test_axiome_commun_a_deux_objets_compte_une_fois(self):
        r = self.read(second_owner=True)  # s6b-2-1 porte un doublon textuel de la première assertion
        self.assertEqual(r["cycles"]["2"]["axiomesAcquis"], 2)

    def test_ordre_des_decisions_d_un_meme_cycle(self):
        r = self.read(same_cycle_reversed=True)
        self.assertEqual(r["cycles"]["3"]["confirmes"], 2)  # s6a-2-1 est tentative à la fin du cycle 3


class Controles(Fixture):
    def test_confirmes_enregistres_differents(self):
        bad = dict(EXPECTED)
        bad[5] = (2, 1)
        with self.assertRaisesRegex(G.ControlError, "cycle 5 : 1 confirmés recalculés, 2 enregistrés"):
            self.read(run=run_json(expected=bad))

    def test_taille_de_oe_qui_varie(self):
        with self.assertRaisesRegex(G.ControlError, "varie selon le cycle"):
            self.read(run=run_json(shift=7))

    def test_axiome_acquis_identique_a_un_axiome_expert(self):
        with self.assertRaisesRegex(G.ControlError, "identiques à des axiomes experts"):
            self.read(logical="/1/@element.5")


class Regles(Fixture):
    def test_cycle_de_vie(self):
        r = self.read()["regles"]
        self.assertEqual(sorted(r), ["s1a-1-1"])
        rule = r["s1a-1-1"]
        self.assertEqual(rule["enVigueur"], [2, 3])
        self.assertEqual(rule["evalueeParLaValidationDifferee"], [3])
        self.assertEqual([(d["cycle"], d["status"], d["reason"]) for d in rule["decisions"]],
                         [(1, "tentative", "quarantined"), (2, "confirmed", "accepted"), (4, "tentative", "demoted"),
                          (6, "rejected", "expired")])
        self.assertEqual(rule["validite"], [{"cycle": 3, "validite": 0.7, "couvertes": 10, "confirmeeDepuis": 2}])
        self.assertEqual(rule["regle"], "regle:A=>PreditSansSuivi = 0.7")
        self.assertEqual((rule["strategie"], rule["cycleProduction"], rule["famille"]), ("s1a", 1, "statistique"))

    def test_regle_evaluee_absente_du_referentiel(self):
        run = run_json()
        run["cycles"][4]["validationRegles"] = {"evaluees": {"s1a-9-9": 0.5}}
        with self.assertRaisesRegex(G.ControlError, "s1a-9-9"):
            self.read(run=run)


class LigneDeCommande(Fixture):
    def prepare(self, lock='{"etat": "libre"}', sha_ok=True):
        runs, sorties, out = self.dir / "runs" / "runs-CAMP-C2", self.dir / "sorties", self.dir / "out"
        runs.mkdir(parents=True)
        sorties.mkdir()
        data = xmi().encode("utf-8")
        sha = hashlib.sha256(data).hexdigest()
        for g in range(5):
            (runs / f"S0-M0-g{g}.xmi").write_bytes(data)
            (sorties / f"S0-M0-g{g}.json").write_text(json.dumps(run_json(sha if sha_ok or g < 3 else "1" * 64)), encoding="utf-8")
        tool = self.dir / "verrou.py"
        tool.write_text(f"print({lock!r})\n", encoding="utf-8")
        args = [sys.executable, "-I", str(SCRIPT), "--campagne", "CAMP", "--scenario", "S0", "--condition", "C2",
                "--racine-runs", str(self.dir / "runs"), "--sorties-runs", str(sorties), "--sortie", str(out), "--verrou", str(tool)]
        return args, out

    def test_ecrit_json_et_csv(self):
        args, out = self.prepare()
        p = subprocess.run(args, capture_output=True, text=True, encoding="utf-8")
        self.assertEqual(p.returncode, 0, p.stderr)
        doc = json.loads((out / "CAMP-lecture-referentiels-C2.json").read_text(encoding="utf-8"))
        self.assertEqual(sorted(doc["executions"]), [f"S0-M0-g{g}" for g in range(5)])
        self.assertTrue(all(s["sha256Avant"] == s["sha256Apres"] for s in doc["sources"]))
        rows = (out / "CAMP-lecture-referentiels-C2-composition.csv").read_text(encoding="utf-8").splitlines()
        self.assertEqual(len(rows), 1 + 5 * 16)
        self.assertIn("sorte:ClassAssertion", rows[0])

    def test_empreinte_differente_rien_n_est_ecrit(self):
        args, out = self.prepare(sha_ok=False)
        p = subprocess.run(args, capture_output=True, text=True, encoding="utf-8")
        self.assertNotEqual(p.returncode, 0)
        self.assertIn("empreinte", p.stderr)
        self.assertFalse(out.exists())

    def test_verrou_tenu_par_un_autre(self):
        args, out = self.prepare(lock='{"etat": "tenu", "verrou": {"par": "autre", "phase": "creneau"}}')
        p = subprocess.run(args, capture_output=True, text=True, encoding="utf-8")
        self.assertNotEqual(p.returncode, 0)
        self.assertIn("verrou", p.stderr)
        self.assertFalse(out.exists())


if __name__ == "__main__":
    unittest.main(verbosity=1)
