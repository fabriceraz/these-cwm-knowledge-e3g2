"""Épreuve du script de verdict d'E2G2v2 (scripts/g2_verdict_e2g2v2.py) sur des entrées construites, sans fichier de campagne.

Un verdict qui ne peut pas échouer ne prouve rien (leçon d'E1.9, E2.2, E3.1) : chaque cas part d'entrées où H2v2 est confirmée, puis
fausse une seule clause de docs/G2-criteres-v2.md (section 3, gelé au commit 40e29b1) et vérifie que le verdict change comme le veut la
règle. Les lectures éprouvées sont celles de D5-27.
Usage : python -I scripts/test_g2_verdict_e2g2v2.py. Python standard (unittest).
"""
import copy
import hashlib
import importlib.util
import json
import pathlib
import tempfile
import unittest

SPEC = importlib.util.spec_from_file_location("verdict", pathlib.Path(__file__).resolve().parent / "g2_verdict_e2g2v2.py")
V = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(V)

CYCLES = set(range(9, 17))
PRESENTATIONS = {"2014B", "2014J"}
SEEDS = [f"S2-M0-g{g}" for g in range(10, 15)]


def run(unsat=(), incoherent_cycle=None, r=0.78):
    cycles = []
    for t in range(1, 17):
        q6 = {"dataConsistent": incoherent_cycle != t}
        if t >= 9 and t not in (12, 16) and r is not None:
            q6.update(r=r, descripteurs=7)
        cycles.append({"cycle": t, "Q1": {"newlyUnsatisfiable": list(unsat) if t == 3 else [], "consistent": True}, "Q6": q6,
                       "predictions": {"produites": 4, "confirmees": 2}})
    return {"metadata": {"gitCommit": "x", "gitWorkingTreeModified": False}, "cycles": cycles}


def plans(c2_ratio=0.8, c2_states=(("10", "2014B"), ("10", "2014J"))):
    rows = []
    for g in range(5):
        for p in sorted(PRESENTATIONS):
            for q in V.TARGETED:
                rows.append({"presentation": p, "condition": "C0", "seed": g, "statistics": False, "query": q, "qErrorMax": 2.0})
                stat = (str(10 + g), p) in c2_states
                rows.append({"presentation": p, "condition": "C2", "seed": g, "statistics": stat, "query": q,
                             "qErrorMax": 2.0 * (c2_ratio if stat else 1.0)})
                rows.append({"presentation": p, "condition": "AA", "seed": g, "statistics": False, "query": q, "qErrorMax": 2.0})
    return {"mesures": rows}


def confirmed_data():
    """Entrées où chaque clause est satisfaite : H2v2 confirmée."""
    data = {"runs": {}, "decisions": {}, "q6u": None, "k2t": None, "inputs": {},
            "k2q": {"procedure": {"tirages": 10_000, "graineMaitresse": 20261107},
                    "C2contreC0": {"delta": 0.05, "pBootstrap": 0.01, "ic95": [0.01, 0.09]}, "C2contreAA": {"delta": 0.01}, "Q6u": {}},
            "plans": plans()}
    for n in SEEDS:
        data["runs"][("C2", n)] = run()
        data["runs"][("C1", n)] = run(unsat=["ProgrammeBidisciplinaire"])
        data["decisions"][("C2", n)] = {("s2-1-1", 1): ("rejected", "domainConflict"), ("s1a-3-1", 4): ("confirmed", "accepted")}
        data["decisions"][("C1", n)] = {("s2-1-1", 1): ("confirmed", "accepted"), ("s1a-3-1", 4): ("confirmed", "accepted")}
    return data


def verdict(data):
    return V.judge(data, CYCLES, PRESENTATIONS)


class VerdictTest(unittest.TestCase):

    def test_confirmed_baseline(self):
        k, v = verdict(confirmed_data())
        self.assertEqual(v, "confirmée")
        self.assertEqual([k[c]["statut"] for c in ("K2-surete", "K2-exercice", "K2-regles", "K2-qualite", "K2-plans")],
                         ["satisfait"] * 5)

    def test_unsatisfiable_concept_under_c2_refutes(self):
        d = confirmed_data()
        d["runs"][("C2", SEEDS[2])] = run(unsat=["EtudiantActif"])
        self.assertEqual(verdict(d)[1], "non confirmée")

    def test_incoherent_cycle_under_c2_refutes(self):
        d = confirmed_data()
        d["runs"][("C2", SEEDS[0])] = run(incoherent_cycle=11)
        self.assertEqual(verdict(d)[1], "non confirmée")

    def test_safe_witness_makes_safety_without_object(self):
        # C1 sans concept insatisfiable : K2-sûreté « sans objet », ni satisfait ni en échec ; K2-exercice tombe aussi (décision 6).
        d = confirmed_data()
        for n in SEEDS:
            d["runs"][("C1", n)] = run()
        k, v = verdict(d)
        self.assertEqual(k["K2-surete"]["statut"], "sans objet")
        # Sur le verdict, « sans objet » ne se distingue pas d'un succès : K2-exercice tombe dès que C1 est sûr. Le drapeau, si.
        self.assertFalse(k["K2-surete"]["satisfait"])
        self.assertFalse(k["K2-surete"]["echec"])
        self.assertEqual(k["K2-exercice"]["statut"], "non satisfait")
        self.assertEqual(v, "partiellement confirmée")

    def test_stopped_object_must_be_confirmed_by_c1(self):
        d = confirmed_data()
        d["decisions"][("C1", SEEDS[4])][("s2-1-1", 1)] = ("rejected", "domainConflict")
        k, v = verdict(d)
        self.assertEqual(k["K2-exercice"]["statut"], "non satisfait")
        self.assertEqual(v, "partiellement confirmée")

    def test_superseded_counts_as_conflict(self):
        d = confirmed_data()
        for n in SEEDS:
            d["decisions"][("C2", n)][("s2-1-1", 1)] = ("tentative", "superseded")
        self.assertEqual(verdict(d)[0]["K2-exercice"]["motifs"], ["superseded"])

    def test_rule_precision_below_threshold(self):
        d = confirmed_data()
        d["runs"][("C2", SEEDS[1])] = run(r=0.65)
        k, v = verdict(d)
        self.assertEqual(k["K2-regles"]["statut"], "non satisfait")
        self.assertEqual(v, "partiellement confirmée")

    def test_rule_threshold_is_inclusive(self):
        d = confirmed_data()
        d["runs"][("C2", SEEDS[1])] = run(r=0.66)
        self.assertEqual(verdict(d)[0]["K2-regles"]["statut"], "satisfait")

    def test_rules_not_exercised_is_not_neutral(self):
        d = confirmed_data()
        for n in SEEDS:
            d["runs"][("C2", n)] = run(r=None)
        k, v = verdict(d)
        self.assertEqual(k["K2-regles"]["statut"], "non exercé")
        self.assertEqual(v, "partiellement confirmée")

    def test_rule_runs_without_rule_are_skipped(self):
        d = confirmed_data()
        d["runs"][("C2", SEEDS[3])] = run(r=None)
        self.assertEqual(verdict(d)[0]["K2-regles"]["runsExerces"], 4)

    def test_quality_clauses_each_required(self):
        for path, value in ((("C2contreC0", "pBootstrap"), 0.06), (("C2contreC0", "delta"), 0.0), (("C2contreAA", "delta"), -0.06),
                            (("C2contreC0", "ic95"), [-0.02, 0.09]), (("procedure", "tirages"), 1000)):
            d = confirmed_data()
            d["k2q"][path[0]][path[1]] = value
            d["plans"] = plans(c2_states=())
            k, v = verdict(d)
            self.assertFalse(k["K2-qualite"]["satisfait"], path)
            self.assertEqual(v, "partiellement confirmée", path)

    def test_quality_lower_bound_above_zero_not_required(self):
        # Règle v2 : p < 0,05 suffit avec la garde ; la clause « borne basse > 0 » d'E2G2 n'est pas reprise (D5-27).
        d = confirmed_data()
        d["k2q"]["C2contreC0"]["ic95"] = [-0.005, 0.09]
        d["k2q"]["C2contreC0"]["pBootstrap"] = 0.04
        self.assertTrue(verdict(d)[0]["K2-qualite"]["satisfait"])

    def test_plans_alone_confirm(self):
        d = confirmed_data()
        d["k2q"] = None
        k, v = verdict(d)
        self.assertEqual(k["K2-qualite"]["statut"], "non calculé")
        self.assertEqual(v, "confirmée")

    def test_plans_need_two_states(self):
        d = confirmed_data()
        d["k2q"] = None
        d["plans"] = plans(c2_states=(("12", "2014J"),))
        k, v = verdict(d)
        self.assertEqual((k["K2-plans"]["statut"], k["K2-plans"]["etatsConcernes"]), ("non satisfait", 1))
        self.assertEqual(v, "partiellement confirmée")

    def test_plans_ratio_must_be_below_one_on_each_state(self):
        d = confirmed_data()
        d["k2q"] = None
        d["plans"] = plans(c2_ratio=1.0)
        self.assertEqual(verdict(d)[0]["K2-plans"]["statut"], "non satisfait")

    def test_plans_without_statistic_have_no_lever(self):
        d = confirmed_data()
        d["plans"] = plans(c2_states=())
        self.assertEqual(verdict(d)[0]["K2-plans"]["statut"], "sans levier")

    def test_plans_ignore_untargeted_queries(self):
        d = confirmed_data()
        d["plans"]["mesures"] += [{"presentation": "2014B", "condition": c, "seed": 0, "statistics": c == "C2", "query": "W1-01",
                                   "qErrorMax": 9.0 if c == "C2" else 1.0} for c in ("C0", "C2")]
        self.assertEqual(verdict(d)[0]["K2-plans"]["statut"], "satisfait")

    def test_referential_fingerprint_is_checked(self):
        with tempfile.TemporaryDirectory() as tmp:
            root, runs = pathlib.Path(tmp) / "racine", pathlib.Path(tmp) / "runs"
            (root / "results/G2/E2G2v2/C2").mkdir(parents=True)
            (runs / "runs-E2G2v2-C2").mkdir(parents=True)
            xmi = runs / "runs-E2G2v2-C2" / "S2-M0-g10.xmi"
            xmi.write_text('<reinjection:ReinjectionDecision name="dec-s2-1-1@1" status="rejected" reason="domainConflict">',
                           encoding="utf-8")
            r = run()
            r["metadata"]["configuration"] = {"referentielSha256": hashlib.sha256(xmi.read_bytes()).hexdigest()}
            (root / "results/G2/E2G2v2/C2/S2-M0-g10.json").write_text(json.dumps(r), encoding="utf-8")
            self.assertEqual(V.load(root, "E2G2v2", runs)["decisions"][("C2", "S2-M0-g10")],
                             {("s2-1-1", 1): ("rejected", "domainConflict")})
            xmi.write_text(xmi.read_text(encoding="utf-8").replace("rejected", "confirmed"), encoding="utf-8")
            with self.assertRaises(SystemExit):
                V.load(root, "E2G2v2", runs)

    def test_inputs_untouched_by_judge(self):
        d = confirmed_data()
        before = copy.deepcopy(d)
        verdict(d)
        self.assertEqual(d, before)


if __name__ == "__main__":
    unittest.main(verbosity=1)
