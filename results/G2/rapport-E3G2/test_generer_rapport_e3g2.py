"""Épreuve de generer_rapport_e3g2.py sur une campagne construite : trois paires (S0, S2, S4), M4, M1, M3, A/A, sans A et sans V.

Chaque cas peut échouer : les contrôles d'intégrité doivent refuser une entrée incohérente, et les textes qui dépendent d'une valeur
doivent changer avec elle. Les fonctions de coût et de positions sont celles du script de verdict, importées telles quelles.
Usage : python -I test_generer_rapport_e3g2.py
"""
import copy
import importlib.util
import json
import pathlib
import subprocess
import sys
import unittest
from unittest import mock

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent.parent.parent


def _module(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


GEN = _module("generer_rapport_e3g2", HERE / "generer_rapport_e3g2.py")
TOOLS = _module("g2_verdict_e3g2", ROOT / "scripts" / "g2_verdict_e3g2.py")

PAIRS = [("S0", 0), ("S2", 15), ("S4", 0)]
Q4V = {"M4": [40.0, 30.0, 40.0], "M1": [10.0, 2.0, 10.0], "M3": [50.0, 45.0, 50.0], "AA": [38.0, 29.0, 41.0]}
POSITIONS = [2] * 8 + [3] * 8  # durcissement au cycle 8 : 8 cycles en position 3
COST = {"coefficients": [0.0, 1.0, 0.0], "attributsLus": {"s1a": 1, "s3": 1, "s4a": 1, "s6a": 1}, "budget": 1.0}


def make_run(method, alarms=(), tests=1):
    cycles = []
    for t in range(1, 17):
        strats = ["s1a", "s4a", "s6a"] if method == "M1" else ["s1a", "s3"]
        c = {"cycle": t, "configuration": {"strategies": strats},
             "strategies": {s: {"testsRequested": tests, "justifications": 0} for s in strats},
             "maintenance": {"tests": 2, "justifications": 0}, "inscriptions": 100,
             "predictions": {"produites": 2, "confirmees": 1},
             "validationRegles": {"evaluees": {"r1": 0.7}, "invalidees": ["r1"] if t == 10 else []}}
        c["policyIndicators"] = {"d": 0.2 if t == 8 else 0.0, "e": 0.5 if t in (8, 12) else 0.0}
        if method != "M1":
            c["governance"] = {"position": POSITIONS[t - 1], "nextPosition": POSITIONS[min(t, 15)], "gamma": 0.6 if t in alarms else 0.9,
                               "rule": "durcir" if t == 8 else "—"}
        cycles.append(c)
    return {"metadata": {"configuration": {"budget": 1.0, "aprioriCosts": {"s1a": 0.5, "s3": 0.25},
                                           "governance": {"scenario": {"cStar": 9}, "gammaNom": 0.9, "epsPlus": 0.15,
                                                          "epsMoins": 0.05, "epsE": 0.4, "h": 3}}},
            "summary": {"Q3jaccard": 0.8, "Q6aMeanF1": 0.4, "Q6bMeanF1": 0.3, "Q4assertionsPrecision": 0.7},
            "Q4": {"byKind": {"RULE_EXCEPTIONS": {"valid": 3, "evaluated": 4}, "STATISTIC": {"valid": 5, "evaluated": 6}}},
            "detection": {"alarmCycles": list(alarms), "bySeries": {"pi:EtudiantActif": list(alarms)} if alarms else {},
                          "alarmsBeforeCStar": 0, "firstAlarmFromCStar": alarms[0] if alarms else None},
            "cycles": cycles}


def campaign():
    """(verdict, fichier Q4v, runs) cohérents entre eux."""
    runs, q4v, positions = {}, {}, {}
    for method in ("M4", "M1", "M3", "AA"):
        for i, (s, g) in enumerate(PAIRS):
            name = f"{s}-M4-g{g}-r1" if method == "AA" else f"{s}-{method}-g{g}"
            alarms = {"S0": (12,), "S2": (9, 12), "S4": ()}[s]
            runs[(method, name)] = make_run(method, alarms)
            q4v[(method, name)] = Q4V[method][i]
    for abl, delta in (("sansA", 0.0), ("sansV", 3.0)):
        for i, (s, g) in enumerate(PAIRS):
            name = f"{s}-M4-g{g}"
            runs[(abl, name)] = make_run("M4", {"S0": (12,), "S2": (9, 12), "S4": ()}[s])
            q4v[(abl, name)] = Q4V["M4"][i] + delta
    for (c, n), r in runs.items():  # S4 reprend les données de S0 : deux jeux de données pour trois paires
        data = "data/oulad" if n.startswith(("S0", "S4")) else f"S2-g{n.split('-g')[1][:2]}"
        r["metadata"]["configuration"].update({"dataDirectory": data, "dataManifestSha256": "h-" + data})
    for (c, n), r in runs.items():
        if c != "M1":
            positions[f"{c}/{n}"] = sum(1 for p in POSITIONS if p == 3)
    m4 = [n for (c, n) in runs if c == "M4"]
    budget = {}
    for n in m4:
        s, m = TOOLS.proxy_cost(runs[("M4", n)], COST)
        budget[n] = {"strategies": s, "maintenance": m, "total": s + m, "limite": 1.10 * 16, "rapportTB": (s + m) / 16,
                     "rapportTBSansMaintenance": s / 16, "B": 1.0}
    labels = [f"{s}-g{g}" for s, g in PAIRS]

    def comparison(other, ok):
        diffs = {lab: Q4V["M4"][i] - Q4V[other][i] for i, lab in enumerate(labels)}
        values = sorted(diffs.values())
        return {"differences": diffs, "mediane": values[1], "moyenne": sum(values) / 3, "wilcoxon": {"n": 3, "W+": 6.0 if ok else 0.0,
                "p": 0.125 if ok else 1.0}, "pairesEffectives": {"paires": 3, "jeuxDeDonneesDistincts": 3, "parScenario": {}},
                "pHolm": 0.25 if ok else 1.0, "satisfait": ok}

    exercise_runs = {n: {"objetsArretes": ["s2-1-1"], "motifs": {"domainConflict": {"s2-1-1": [1, 10]}}, "concepts": ["Programme"],
                         "durcissements": 1, "scenario": n[:2]} for n in m4}
    verdict = {
        "campagne": "E3G2", "runs": len(runs), "runsParCondition": {c: sum(1 for (x, _) in runs if x == c) for c in
                                                                    ("M4", "M1", "M3", "AA", "sansV", "sansA")},
        "referentielsVerifies": len(runs), "commitsDesRuns": ["1c175f997d29362f26c4811be58b4725d2c9ac90"],
        "criteres": {"geleAu": "fdd9a2b"}, "runsArbreModifie": [], "date": "2026-11-10T05:27:32+03:00",
        "verdictH3": "partiellement confirmée", "cyclesEvalues": list(range(9, 17)), "cout": COST,
        "criteresMesures": {
            "K3-surete": {"statut": "satisfait", "runs": len(runs), "runsNonSurs": []},
            "K3-exercice": {"statut": "satisfait", "objetsDistincts": ["s2-1-1"], "motifs": ["domainConflict"],
                            "conflitsCycles9a16": {n: ["s2-1-1"] for n in m4}, "durcissementS2S4": {"runsS2S4": 2, "durcissements": 2},
                            "durcissementsS0": {"S0-M4-g0": 1}, "runs": exercise_runs},
            "K3-budget": {"statut": "non satisfait", "runs": budget},
            "K3-gain": {"statut": "une seule comparaison satisfaite", "comparaisonsSatisfaites": ["M1"],
                        "plancherAA": {"plancher": 1.0, "paires": 3}, "alpha": 0.05,
                        "comparaisons": {"M1": comparison("M1", True), "M3": comparison("M3", False)}},
            "K3-stab": {"statut": "satisfait", "borne": -0.05, "comparaisons": {
                "M1": {"paires": 3, "moyenne": -0.01, "ic95": [-0.02, 0.0], "satisfait": True},
                "M3": {"paires": 3, "moyenne": 0.01, "ic95": [0.0, 0.02], "satisfait": True}}},
            "K3-S0": {"statut": "satisfait", "paires": 1, "moyenne": 30.0, "ic95": [30.0, 30.0], "borne": -0.02, "lecture": "telle qu'écrite"},
            "K3-V": {"paires": 3, "Q4v": -3.0, "Q3": 0.0, "Q6a": 0.0, "Q6b": 0.0, "statut": "descriptif"},
            "ablations": {"sansV": {"statut": "exercée", "runs": {f"{s}-M4-g{g}": {"decisionsDifferentDeM4": 5, "Q4vMoinsM4": 3.0}
                                                                 for s, g in PAIRS}},
                          "sansA": {"statut": "non exercée", "runs": {f"{s}-M4-g{g}": {"decisionsDifferentDeM4": 0, "Q4vMoinsM4": 0.0}
                                                                     for s, g in PAIRS}}},
            "positionDurcie": positions, "lectureSansG": "réserve"}}
    q4v_file = {"metadata": {"cycles": [9, 16]},
                "runs": [{"run": f"results/G2/E3G2/{c}/{n}.json", "Q4v": v,
                          "perCycle": [{"cycle": t, "contribution": v / 8 + (1.0 if c == "M3" and t == 11 else 0.0), "evaluated": 3}
                                       for t in range(9, 17)]}
                         for (c, n), v in q4v.items()]}
    return verdict, q4v_file, runs


def build(verdict=None, q4v_file=None, runs=None, extra=None):
    v, q, r = campaign()
    return GEN.build(verdict or v, q4v_file or q, runs or r, TOOLS, extra)


class Report(unittest.TestCase):
    def test_macros_et_valeurs(self):
        macros, tables, md = build()
        self.assertEqual(macros["Verdict"], "partiellement confirmée")
        self.assertEqual(macros["GainMun"], "\\num{+30.00}")
        self.assertEqual(macros["GainMtrois"], "\\num{-10.00}")
        self.assertEqual(macros["BudgetRuns"], "\\num{0}")
        self.assertEqual(macros["ExerciceMin"], "\\num{1}")
        self.assertEqual(macros["PositionTroisMax"], "\\num{8}")
        self.assertEqual(macros["SansV"], "\\num{+3.00}")
        for name in ("Runs", "NonSurs", "ExerciceMin", "Durcissements", "BudgetMax", "BudgetRuns", "GainMun", "GainMunP", "GainMtrois",
                     "GainMtroisP", "PairesMun", "PairesMtrois", "Plancher", "StabMun", "StabMtrois", "SzeroBas", "SansV", "Verdict"):
            self.assertIn(name, macros, f"macro du gabarit absente : {name}")
        self.assertIn("tab-e3g2-criteres.tex", tables)
        self.assertIn("**H3 : partiellement confirmée**", md)

    def test_ecart_du_verdict_different_de_q4v_refuse(self):
        v, q, r = campaign()
        v["criteresMesures"]["K3-gain"]["comparaisons"]["M3"]["differences"]["S2-g15"] += 0.5
        with self.assertRaisesRegex(ValueError, "écart M3 S2-g15"):
            GEN.build(v, q, r, TOOLS)

    def test_runs_differents_du_fichier_q4v_refuses(self):
        v, q, r = campaign()
        del r[("sansA", "S4-M4-g0")]
        with self.assertRaisesRegex(ValueError, "fichier Q4v"):
            GEN.build(v, q, r, TOOLS)

    def test_nombre_de_runs_du_verdict_controle(self):
        v, q, r = campaign()
        v["runs"] += 1
        with self.assertRaisesRegex(ValueError, "le verdict compte"):
            GEN.build(v, q, r, TOOLS)

    def test_cycles_differents_refuses(self):
        v, q, r = campaign()
        q["metadata"]["cycles"] = [1, 8]
        with self.assertRaisesRegex(ValueError, "mêmes cycles"):
            GEN.build(v, q, r, TOOLS)

    def test_position_3_differente_du_verdict_refusee(self):
        v, q, r = campaign()
        v["criteresMesures"]["positionDurcie"]["M4/S2-M4-g15"] = 7
        with self.assertRaisesRegex(ValueError, "position 3"):
            GEN.build(v, q, r, TOOLS)

    def test_un_seul_objet_ou_plusieurs(self):
        _, _, md = build()
        self.assertIn("porté par un seul objet, `s2-1-1`", md)
        v, q, r = campaign()
        e = v["criteresMesures"]["K3-exercice"]
        e["objetsDistincts"] = ["s2-1-1", "s1a-9-1"]
        e["runs"]["S2-M4-g15"]["objetsArretes"].append("s1a-9-1")
        _, _, md = GEN.build(v, q, r, TOOLS)
        self.assertNotIn("porté par un seul objet", md)
        self.assertIn("2 objets distincts", md)

    def test_texte_du_budget_suit_la_valeur(self):
        _, _, md = build()
        self.assertIn("Aucun run de M4 ne tient la limite.", md)
        v, q, r = campaign()
        row = v["criteresMesures"]["K3-budget"]["runs"]["S0-M4-g0"]
        row["total"] = row["limite"] - 1
        macros, _, md = GEN.build(v, q, r, TOOLS)
        self.assertNotIn("Aucun run de M4 ne tient la limite.", md)
        self.assertEqual(macros["BudgetRuns"], "\\num{1}")

    def test_pas_de_zero_negatif(self):
        macros, _, md = build()
        self.assertEqual(macros["SansVQsixa"], "\\num{+0.000}")
        self.assertNotIn("-0,000", md)

    def test_capteur_par_scenario(self):
        macros, _, md = build()
        self.assertIn("S4 : aucune alarme", md)
        self.assertIn("dont une au cycle c* = 9", md)
        self.assertEqual(macros["AlarmesSquatreCycles"], "aucun")
        v, q, r = campaign()
        r[("M3", "S2-M3-g15")]["detection"]["alarmCycles"] = [9]
        macros, _, _ = GEN.build(v, q, r, TOOLS)
        self.assertEqual(macros["CapteurPairesDifferentes"], "\\num{1}")

    def test_s4_egal_s0_compte(self):
        macros, _, _ = build()
        self.assertEqual(macros["SquatreEgalSzeroMQuatre"], "\\num{1}")
        self.assertEqual(macros["SquatreEgalSzeroAA"], "\\num{0}")

    def test_ablation_non_exercee(self):
        macros, _, md = build()
        self.assertEqual(macros["AblationsNonExercees"], "sans A")
        self.assertIn("Non exercées : sans A", md)

    def test_verdict_e3_cite_seulement_s_il_est_lu(self):
        _, _, md = build()
        self.assertNotIn("Le verdict d'E3", md)
        macros, _, md = build(extra={"e3": {"verdictH3": "partiellement confirmée", "metadata": {"runs": 620}}})
        self.assertIn("Le verdict d'E3, génération 1, sur 620 runs", md)
        self.assertEqual(macros["EtroisRuns"], "\\num{620}")

    def test_durees_du_journal(self):
        lines = ["2026-11-09T11:20:25 w1 M1/S2-M1-g15 ok 3600 s lots=…", "2026-11-09T11:20:35 w2 M4/S2-M4-g15 ok 7200 s lots=…",
                 "ligne sans run"]
        macros, tables, _ = build(extra={"journal": lines})
        self.assertEqual(macros["DureeRunsH"], "\\num{3.0}")
        self.assertEqual(macros["DureeRuns"], "\\num{2}")
        self.assertIn("tab-e3g2-durees.tex", tables)

    def test_essai_a_blanc(self):
        blank = {"commit": "ff49188b7", "cycles": 8, "runs": {"M4/S0-M4-g0": {"budget": 1.0}},
                 "K3-budget": {"M4/S0-M4-g0": {"coutStrategies": 4.0, "coutAvecMaintenance": 10.0}}}
        macros, _, md = build(extra={"blanc": blank})
        self.assertEqual(macros["BlancBudgetMax"], "\\num{1.25}")
        self.assertIn("Le seuil a été gardé au gel", md)

    def test_series_des_graphiques(self):
        macros, tables, _ = build()
        paires = tables["plot-e3g2-paires.dat"].splitlines()
        self.assertEqual(paires[0], "i,paire,m4,m1,m3,aa")
        self.assertEqual(paires[1], "1,S0-g0,40.0000,10.0000,50.0000,38.0000")
        self.assertEqual(len(tables["plot-e3g2-strategies.dat"].splitlines()), 17)
        self.assertEqual(macros["StrategiesAvantMUn"], "\\num{3.00}")
        self.assertEqual(macros["ContribEcartCycle"], "\\num{11}")  # le cycle où M3 reçoit 1 de plus dans l'épreuve
        self.assertEqual(macros["Graphiques"], "\\num{3}")
        v, q, r = campaign()
        for row in q["runs"]:
            del row["perCycle"]
        macros, tables, _ = GEN.build(v, q, r, TOOLS)
        self.assertNotIn("plot-e3g2-contributions.dat", tables)
        self.assertEqual(macros["Graphiques"], "\\num{2}")

    def test_formats(self):
        self.assertEqual(GEN.pval(3.05e-5)[0], "\\num{3.05e-5}")
        self.assertEqual(GEN.pval(0.25)[0], "\\num{0.250}")
        with self.assertRaises(ValueError):
            GEN.num(1.5)
        self.assertTrue(GEN.HARD.search("voir le tableau 6.3"))
        self.assertIsNone(GEN.HARD.search("voir \\cref{tab-criteres}"))
        self.assertTrue(GEN.render_macros({"Runs": "\\num{3}"}, "E3G2").splitlines()[1].startswith("\\newcommand{\\GouvDeuxRuns}"))

    def test_nom_de_macro_controle(self):
        macros = {}
        v, q, r = campaign()
        r2 = copy.deepcopy(r)
        GEN.build(v, q, r2, TOOLS)  # aucun nom non alphabétique dans un build réel
        with self.assertRaises(ValueError):
            GEN.pair_of("S2-M4-15")

    def test_etat_de_l_arbre_lu_avant_les_ecritures(self):
        """D5-62 : main lit la version du code et l'état de l'arbre avant d'écrire la première sortie, et le manifeste en dernier.

        main tourne sur les entrées réelles d'E3G2, mais write et git sont remplacés : rien n'est écrit, aucun git n'est lancé.
        """
        if not (ROOT / "results" / "G2" / "E3G2-verdict.json").exists():
            self.skipTest("entrées réelles d'E3G2 absentes")
        events, manifest = [], {}

        def fake_run(args, **kwargs):
            events.append(("git", args[3]) if args[:1] == ["git"] else ("autre", tuple(args)))
            return subprocess.CompletedProcess(args, 0, stdout="abc1234\n" if "rev-parse" in args else "", stderr="")

        def fake_write(path, text):
            events.append(("write", pathlib.Path(path).name))
            if pathlib.Path(path).name == "MANIFESTE.json":
                manifest.update(json.loads(text))

        real_sha = GEN.sha256  # une sortie nouvelle n'existe pas encore : write est remplacé, son empreinte ne se lit pas

        def fake_sha(path):
            return real_sha(path) if pathlib.Path(path).exists() else "absente"

        with mock.patch.object(GEN.subprocess, "run", fake_run), mock.patch.object(GEN, "write", fake_write), \
                mock.patch.object(GEN, "sha256", fake_sha):
            GEN.main(["generer_rapport_e3g2.py", str(ROOT), "E3G2"])
        writes = [i for i, e in enumerate(events) if e[0] == "write"]
        self.assertNotIn("autre", [e[0] for e in events])
        self.assertLess(events.index(("git", "status")), writes[0])
        self.assertLess(events.index(("git", "rev-parse")), writes[0])
        self.assertEqual(events[-1], ("write", "MANIFESTE.json"))
        self.assertEqual((manifest["commit"], manifest["arbreModifie"]), ("abc1234", False))

    # --- demande du 19/11/2026 (D5-71)
    def test_jeux_de_donnees_et_combinaisons(self):
        macros, tables, _ = build()
        self.assertNotIn("JeuxDistincts", macros)
        self.assertEqual(macros["CombinaisonsDistinctes"], "\\num{3}")
        self.assertEqual(macros["DonneesDistinctes"], "\\num{2}")
        self.assertIn("\\num{2} jeux de données distincts", tables["tab-e3g2-paires.tex"])
        v, q, r = campaign()
        v["criteresMesures"]["K3-gain"]["comparaisons"]["M1"]["pairesEffectives"]["jeuxDeDonneesDistincts"] = 2
        with self.assertRaises(ValueError):
            GEN.build(v, q, r, TOOLS)
        v, q, r = campaign()
        r[("M4", "S4-M4-g0")]["metadata"]["configuration"]["dataManifestSha256"] = "autre"
        with self.assertRaises(ValueError):
            GEN.build(v, q, r, TOOLS)

    def test_position_trois_par_sens(self):
        v, q, r = campaign()
        pos = v["criteresMesures"]["positionDurcie"]
        pos["sansV/S0-M4-g0"] = 5  # 3 cycles de moins que M4, Q4v plus haut (+3)
        pos["sansA/S2-M4-g15"] = 10  # 2 de plus, Q4v égal : ni plus haut ni plus bas
        for c_, n in (("sansV", "S0-M4-g0"), ("sansA", "S2-M4-g15")):
            r[(c_, n)]["cycles"] = [dict(x, governance=dict(x["governance"], position=3 if i >= 16 - pos[f"{c_}/{n}"] else 2))
                                    for i, x in enumerate(r[(c_, n)]["cycles"])]
        macros, tables, _ = GEN.build(v, q, r, TOOLS)
        self.assertEqual((macros["AblPosMoins"], macros["AblPosMoinsPlusHaut"]), ("\\num{1}", "\\num{1}"))
        self.assertEqual((macros["AblPosPlus"], macros["AblPosPlusPlusBas"]), ("\\num{1}", "\\num{0}"))
        self.assertEqual((macros["AblPosSensAttendu"], macros["AblPosDifferentes"]), ("\\num{1}", "\\num{2}"))
        self.assertEqual(macros["AblPosAAEgales"], "\\num{3}")
        self.assertIn("tab-e3g2-position.tex", tables)

    def test_sortes_et_complements(self):
        macros, tables, _ = build()
        self.assertEqual(macros["SortesQuatreRegleExceptions"], "\\num{12}")
        self.assertIn("ni de structure", tables["tab-e3g2-validite.tex"])
        self.assertEqual(macros["SansVPositifs"], "\\num{3}")
        self.assertEqual(macros["CoutAprioriTotal"], "\\num{0.75}")
        self.assertEqual(macros["DurcirCyclePrincipal"], "\\num{8}")
        self.assertEqual(macros["DurcirCyclePrincipalRuns"], "\\num{3}")
        self.assertEqual(macros["Relachements"], "\\num{0}")
        self.assertEqual(macros["EvaluablesMedMQuatre"], "\\num{3}")
        self.assertEqual(macros["PositionTroisAAMin"], "\\num{8}")
        self.assertEqual(macros["GainMunSdeux"], "\\num{+28.00}")
        self.assertEqual(macros["GainMunSzeroSdeuxPaires"], "\\num{2}")
        v, q, r = campaign()
        r[("M4", "S0-M4-g0")]["Q4"]["byKind"]["RULE"] = {"valid": 1, "evaluated": 1}
        with self.assertRaises(ValueError):
            GEN.build(v, q, r, TOOLS)
        v, q, r = campaign()
        r[("M3", "S0-M3-g0")]["metadata"]["configuration"]["aprioriCosts"] = {"s1a": 1.0}
        with self.assertRaises(ValueError):
            GEN.build(v, q, r, TOOLS)

    def test_generation_un_lue_si_presente(self):
        rows = [{"scenario": s, "methode": m, "graine": str(g), "replique": "0", "Q4": "0.5", "Q4_evalues": str(10 + g)}
                for s in ("S0", "S2") for m in ("M1", "M3", "M4", "F3", "F6") for g in (0, 1)]
        abl = {"metadata": {"reference": "graines 0 à 1"}, "variants": {"M4": {"byScenario": {"S0": {"n": 2}, "S2": {"n": 2}}}}}
        macros, tables, _ = build(extra={"e3runs": rows, "e3abl": abl})
        self.assertEqual(macros["EtroisAblGraines"], "\\num{2}")
        self.assertIn("\\num{0.500} (\\num{10.5})", tables["tab-e3g2-etrois-fixes.tex"])
        abl["variants"]["M4"]["byScenario"]["S2"]["n"] = 3
        with self.assertRaises(ValueError):
            build(extra={"e3abl": abl})
        with self.assertRaises(ValueError):
            build(extra={"e3runs": rows[:-1]})


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    unittest.main(verbosity=1)
