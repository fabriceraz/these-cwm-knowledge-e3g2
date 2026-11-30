"""Épreuve du script de verdict d'E3G2 (scripts/g2_verdict_e3g2.py) sur des entrées construites, sans fichier de campagne.

Un verdict qui ne peut pas échouer ne prouve rien (leçon d'E1.9, E2.2, E3.1) : chaque cas part d'entrées où H3 est confirmée, puis
fausse une seule clause de docs/G2-criteres.md (section 4, gelée au commit fdd9a2b) et vérifie que le verdict change comme le veut la
règle. Les lectures éprouvées sont celles de D5-38. Les statistiques (Wilcoxon exact, Holm, bootstrap) sont éprouvées sur des valeurs
calculées à la main.
Usage : python -I scripts/test_g2_verdict_e3g2.py [<module à tester>]   (l'argument sert aux mutants). Python standard (unittest).
"""
import copy
import importlib.util
import pathlib
import sys
import unittest

TARGET = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else pathlib.Path(__file__).resolve().parent / "g2_verdict_e3g2.py")
SPEC = importlib.util.spec_from_file_location("verdict_e3g2", TARGET)
V = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(V)

PAIRS = [("S0", g) for g in range(5)] + [("S2", g) for g in range(15, 20)] + [("S4", g) for g in range(5)]
CYCLES = set(range(9, 17))
COST = {"coefficients": [0.0, 0.1, 1.0], "attributsLus": {}, "budget": 10.0}


def run(governed=True, q3=0.70, consistent=True, unsat=(), tighten_at=None, tests=1, maintenance=1, budget=10.0, cycles=16):
    """Sortie d'E3Run réduite à ce que lit le script : Q1, positions, stratégies exécutées et leurs tests, maintenance, inscriptions."""
    out = []
    for t in range(1, cycles + 1):
        c = {"cycle": t, "Q1": {"consistent": consistent or t != 10, "newlyUnsatisfiable": list(unsat) if t == 12 else []},
             "configuration": {"strategies": ["s1a"]}, "strategies": {"s1a": {"testsRequested": tests, "justifications": 0}},
             "maintenance": {"tests": maintenance, "justifications": 0}, "inscriptions": 100}
        if governed:
            c["governance"] = {"position": 2, "nextPosition": 3 if tighten_at == t else 2}
        out.append(c)
    return {"cycles": out, "metadata": {"configuration": {"budget": budget}, "gitCommit": "x", "gitWorkingTreeModified": False},
            "summary": {"Q3jaccard": q3, "Q6aMeanF1": 0.5, "Q6bMeanF1": 0.3}}


def name(scenario, method, g, replica=False):
    return f"{scenario}-{method}-g{g}" + ("-r1" if replica else "")


def confirmed():
    """H3 confirmée : M4 sûr, un conflit par run de M4, un durcissement sous S2, coût sous la limite, Q4v de M4 au-dessus de M1 et M3."""
    data = {"runs": {}, "decisions": {}, "concepts": {}, "q4v": {}, "cout": copy.deepcopy(COST)}
    for i, (s, g) in enumerate(PAIRS):
        for cond, method, replica, q4v, governed in (("M4", "M4", False, 30.0 + 0.1 * i, True), ("M1", "M1", False, 10.0 + 0.1 * i, False),
                                                     ("M3", "M3", False, 20.0 + 0.1 * i, True), ("AA", "M4", True, 30.0 + 0.1 * i + 0.05, True),
                                                     ("sansV", "M4", False, 29.0 + 0.1 * i, True), ("sansA", "M4", False, 30.0 + 0.1 * i, True)):
            n = name(s, method, g, replica)
            data["runs"][(cond, n)] = run(governed=governed, tighten_at=12 if (cond == "M4" and s == "S2" and g == 15) else None)
            data["q4v"][(cond, n)] = q4v
            dec = {("s2-1-1", 1): ("rejected", "domainConflict"), ("s1a-3-2", 10): ("tentative", "quarantined")}
            if cond == "sansV":
                dec[("s1a-3-2", 11)] = ("confirmed", "accepted")
            data["decisions"][(cond, n)] = dec
            data["concepts"][(cond, n)] = {"s2-1-1": ["Programme"]}
    return data


def verdict(data, cycles=CYCLES):
    return V.judge(data, cycles)


def m4_names(data):
    return [n for (c, n) in data["runs"] if c == "M4"]


class StatisticsTest(unittest.TestCase):

    def test_wilcoxon_exact_values(self):
        self.assertEqual(V.wilcoxon_exact_greater([1, 2, 3, 4, 5])["p"], 1 / 32)
        self.assertAlmostEqual(V.wilcoxon_exact_greater([1, 2, 3, -4, 5])["p"], 7 / 32)
        tied = V.wilcoxon_exact_greater([1, 1, -1])
        self.assertEqual((tied["W+"], tied["p"]), (4.0, 0.5))
        self.assertEqual(V.wilcoxon_exact_greater([0, 0, 3])["n"], 1, "différences nulles écartées")
        self.assertEqual(V.wilcoxon_exact_greater([0, 0])["p"], 1.0)

    def test_holm(self):
        self.assertEqual(V.holm({"M1": 0.01, "M3": 0.04}), {"M1": 0.02, "M3": 0.04})
        self.assertEqual(V.holm({"M1": 0.03, "M3": 0.02}), {"M3": 0.04, "M1": 0.04})

    def test_bootstrap_is_seeded(self):
        self.assertEqual(V.bootstrap_ci([0.1, -0.2, 0.3, 0.0]), V.bootstrap_ci([0.1, -0.2, 0.3, 0.0]))
        lo, hi = V.bootstrap_ci([1.0] * 5)
        self.assertEqual((lo, hi), (1.0, 1.0))

    def test_proxy_cost_with_maintenance(self):
        # 16 cycles : a_V · 1 test par cycle = 1,6 ; maintenance a_V · 1 = 1,6 ; a_L nul.
        s, m = V.proxy_cost(run(), COST)
        self.assertAlmostEqual(s, 1.6)
        self.assertAlmostEqual(m, 1.6)
        cost = dict(COST, coefficients=[0.001, 0.1, 1.0])
        s2, _ = V.proxy_cost(run(cycles=2), cost)  # cycle 2 : 0,001 × 1 attribut × 100 lignes vues
        self.assertAlmostEqual(s2, 0.2 + 0.1)

    def test_effective_pairs(self):
        e = V.effective_pairs(PAIRS)
        self.assertEqual((e["paires"], e["jeuxDeDonneesDistincts"]), (15, 7))


class VerdictTest(unittest.TestCase):

    def test_confirmed(self):
        k, v = verdict(confirmed())
        self.assertEqual(v, "confirmée", {c: k[c]["statut"] for c in ("K3-surete", "K3-exercice", "K3-budget", "K3-gain")})
        self.assertEqual(k["K3-gain"]["comparaisons"]["M1"]["wilcoxon"]["n"], 15)

    def test_safety_failure(self):
        d = confirmed()
        d["runs"][("M1", "S4-M1-g3")]["cycles"][9]["Q1"]["consistent"] = False
        self.assertEqual(verdict(d)[1], "non confirmée")
        d = confirmed()
        d["runs"][("sansA", "S2-M4-g17")]["cycles"][11]["Q1"]["newlyUnsatisfiable"] = ["urn#Diplome"]
        k, v = verdict(d)
        self.assertEqual(v, "non confirmée")
        self.assertEqual(k["K3-surete"]["runsNonSurs"], ["sansA/S2-M4-g17"])

    def test_gain_with_one_comparison_only(self):
        # D5-38, décision de l'auteur du 08/11/2026 : une seule comparaison satisfaite, K3-gain ni satisfait ni en échec ; H3 au mieux
        # partiellement confirmée, et la comparaison satisfaite est rapportée.
        for beaten, kept in (("M3", "M1"), ("M1", "M3")):
            with self.subTest(perdue=beaten):
                d = confirmed()
                for (c, n) in list(d["q4v"]):
                    if c == beaten:
                        d["q4v"][(c, n)] = 40.0
                k, v = verdict(d)
                g = k["K3-gain"]
                self.assertEqual((g["statut"], g["satisfait"], g["echec"]), ("une seule comparaison satisfaite", False, False))
                self.assertEqual(g["comparaisonsSatisfaites"], [kept])
                self.assertEqual(v, "partiellement confirmée")

    def test_gain_failure_against_both_comparators(self):
        d = confirmed()
        for (c, n) in list(d["q4v"]):
            if c in ("M1", "M3"):
                d["q4v"][(c, n)] = 40.0
        k, v = verdict(d)
        self.assertEqual((k["K3-gain"]["statut"], k["K3-gain"]["comparaisonsSatisfaites"], v), ("échec", [], "non confirmée"))

    def test_gain_below_the_aa_floor(self):
        d = confirmed()
        for (c, n) in list(d["q4v"]):
            if c == "AA":
                d["q4v"][(c, n)] = d["q4v"][("M4", n.replace("-r1", ""))] + 25.0
        k, v = verdict(d)
        self.assertGreater(k["K3-gain"]["plancherAA"]["plancher"], k["K3-gain"]["comparaisons"]["M1"]["mediane"])
        self.assertEqual((k["K3-gain"]["statut"], v), ("échec", "non confirmée"))
        d = confirmed()
        for (c, n) in list(d["q4v"]):
            if c == "AA":  # plancher entre les deux effets (10 contre M3, 20 contre M1) : seul M1 le dépasse
                d["q4v"][(c, n)] = d["q4v"][("M4", n.replace("-r1", ""))] + 15.0
        k, v = verdict(d)
        self.assertEqual((k["K3-gain"]["comparaisonsSatisfaites"], v), (["M1"], "partiellement confirmée"))

    def test_holm_matters(self):
        # 5 paires toutes positives : p brut 1/32 < 0,05, p de Holm 2/32 ≥ 0,05 pour le plus petit des deux.
        d = confirmed()
        keep = {name(s, m, g, r) for s, g in PAIRS if s == "S2" for m, r in (("M4", False), ("M1", False), ("M3", False), ("M4", True))}
        for key in [k for k in d["runs"] if k[1] not in keep]:
            for table in ("runs", "q4v", "decisions", "concepts"):
                d[table].pop(key, None)
        k, v = verdict(d)
        t = k["K3-gain"]["comparaisons"]["M1"]
        self.assertEqual(t["wilcoxon"]["p"], 1 / 32)
        self.assertGreaterEqual(t["pHolm"], 0.05)
        self.assertEqual(v, "non confirmée")

    def test_exercise_requires_a_conflict_on_every_m4_run(self):
        d = confirmed()
        d["decisions"][("M4", "S4-M4-g2")] = {("s1a-3-2", 10): ("tentative", "quarantined")}
        k, v = verdict(d)
        self.assertEqual((k["K3-exercice"]["statut"], v), ("non satisfait", "partiellement confirmée"))

    def test_exercise_counts_tightenings_on_s2_and_s4_only(self):
        d = confirmed()
        d["runs"][("M4", "S2-M4-g15")] = run(tighten_at=None)
        d["runs"][("M4", "S0-M4-g1")] = run(tighten_at=11)  # un durcissement sous S0 ne compte pas
        k, v = verdict(d)
        self.assertEqual(k["K3-exercice"]["durcissementsS0"]["S0-M4-g1"], 1)
        self.assertEqual((k["K3-exercice"]["statut"], v), ("non satisfait", "partiellement confirmée"))

    def test_exercise_not_exercised_without_s2_and_s4(self):
        d = confirmed()
        for key in [k for k in d["runs"] if not k[1].startswith("S0")]:
            for table in ("runs", "q4v", "decisions", "concepts"):
                d[table].pop(key, None)
        k, v = verdict(d)
        self.assertEqual(k["K3-exercice"]["statut"], "non exercé")
        self.assertFalse(k["K3-exercice"]["satisfait"], "non exercé n'est pas satisfait")
        self.assertNotEqual(v, "confirmée")

    def test_late_conflicts_are_reported_apart(self):
        d = confirmed()
        d["decisions"][("M4", "S2-M4-g16")][("s4a-9-1", 11)] = ("rejected", "acquiredConflict")
        k, _ = verdict(d)
        self.assertEqual(k["K3-exercice"]["conflitsCycles9a16"]["S2-M4-g16"], ["s4a-9-1"])
        self.assertEqual(k["K3-exercice"]["conflitsCycles9a16"]["S2-M4-g17"], [])

    def test_budget_counts_the_maintenance(self):
        # Stratégies : 16 × 0,1 × 50 = 80 ; maintenance : 16 × 0,1 × 50 = 80 ; limite 1,10 × 16 × 10 = 176 : 160 passe, sans marge.
        d = confirmed()
        d["runs"][("M4", "S0-M4-g4")] = run(tests=50, maintenance=50)
        self.assertEqual(verdict(d)[1], "confirmée")
        d["runs"][("M4", "S0-M4-g4")] = run(tests=50, maintenance=70)  # 80 + 112 = 192 > 176, alors que 80 seuls passeraient
        k, v = verdict(d)
        self.assertEqual(k["K3-budget"]["runsAuDessus"], ["S0-M4-g4"])
        self.assertLess(k["K3-budget"]["runs"]["S0-M4-g4"]["strategies"], k["K3-budget"]["runs"]["S0-M4-g4"]["limite"])
        self.assertEqual(v, "partiellement confirmée")

    def test_secondary_criteria_do_not_change_the_verdict(self):
        d = confirmed()
        for (c, n) in d["runs"]:
            if c == "M4":
                d["runs"][(c, n)]["summary"]["Q3jaccard"] = 0.50
        k, v = verdict(d)
        self.assertEqual(k["K3-stab"]["statut"], "non satisfait")
        self.assertEqual(v, "confirmée")

    def test_k3_s0_uses_s0_pairs_only(self):
        d = confirmed()
        for g in range(5):
            d["q4v"][("M4", f"S0-M4-g{g}")] = 9.0
        k, _ = verdict(d)
        self.assertEqual(k["K3-S0"]["paires"], 5)
        self.assertEqual(k["K3-S0"]["statut"], "non satisfait")

    def test_ablations_not_exercised_when_identical(self):
        k, _ = verdict(confirmed())
        self.assertEqual(k["ablations"]["sansA"]["statut"], "non exercée")
        self.assertEqual(k["ablations"]["sansV"]["statut"], "exercée")
        self.assertEqual(k["K3-V"]["Q4v"], 1.0)

    def test_hardened_position(self):
        d = confirmed()
        d["runs"][("M4", "S2-M4-g18")]["cycles"][13]["governance"]["position"] = 3
        k, _ = verdict(d)
        self.assertEqual(k["positionDurcie"]["M4/S2-M4-g18"], 1)
        self.assertNotIn("M1/S2-M1-g18", k["positionDurcie"], "M1 n'est pas gouverné")

    def test_inputs_untouched_by_judge(self):
        d = confirmed()
        before = copy.deepcopy(d)
        verdict(d)
        self.assertEqual(d, before)


if __name__ == "__main__":
    unittest.main(argv=[sys.argv[0]], verbosity=1)
