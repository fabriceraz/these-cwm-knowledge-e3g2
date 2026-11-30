"""Épreuve de scripts/g2_inference.py (volet E2G2v2-I) sur de faux JSON au format de G2Inference, construits dans un dossier temporaire.

Aucune sortie du volet n'est lue, aucune JVM n'est lancée. Le test échoue si l'analyse ignore une réponse perdue, compte un état invalide
ou incohérent, inverse le plancher A/A, tire le bootstrap sans graine, se trompe de seuil pour N (8 h, inégalité stricte), oublie que A/A
est estimé comme C2, ne ramène pas les contrôles du pilote à 16 puis à 120 états, compte le chargement, applique un test unilatéral,
oublie Holm, inverse la précision, ou déclare mesurable un volet sous 90 % d'états valides.
Usage : python -I scripts/test_g2_inference.py [<chemin d'une version de g2_inference.py>]. Python standard (unittest).
"""
import importlib.util
import json
import math
import os
import pathlib
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
SCRIPT = pathlib.Path(sys.argv.pop(1)).resolve() if len(sys.argv) > 1 and sys.argv[1].endswith(".py") else HERE / "g2_inference.py"
SPEC = importlib.util.spec_from_file_location("g2_inference_teste", SCRIPT)
I = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(I)

SEEDS, CYCLES, CONDS = list(range(10, 15)), list(range(9, 17)), ["C0", "C2", "AA"]
CONCEPTS = ["Activite", "EtudiantASuivre", "PreditARisque"]
OPS = ["I-coh", "I-cla", "I-rea"]


def quart(v, n=1):
    return {"median": v, "q1": v, "q3": v, "executions": [v] * n}


def measure(key, cond, g, t, times, load=400.0):
    m = {"etat": key, "condition": cond, "seed": g, "cycle": t, "ordre": 0, "axiomesActifs": 100 + (cond != "C0") * 20,
         "assertionsABox": 5000, "assertionsDeduites": 1000}
    for op, v in zip(OPS, times):
        m[op] = quart(v)
    m["chargement"] = quart(load)
    return m


def campaign_data(times=lambda c, g, t: (100.0, 200.0, 400.0), invalid=(), incoherent=(), losses=None, gains=None, judged=None,
                  drop_answers=()):
    losses, gains, judged = losses or {}, gains or {}, judged or {}
    controls, measures, answers = {}, [], []
    for c in CONDS:
        for g in SEEDS:
            for t in CYCLES:
                key = f"{c}/g{g}/{t}"
                valid, coherent = key not in invalid, key not in incoherent
                controls[key] = {"taille": valid, "Q1": True, "Q6a": True, "dataConsistent": True, "valide": valid,
                                 "coherenteAvecDonnees": coherent}
                measures.append(measure(key, c, g, t, times(c, g, t)) if coherent else {"etat": key, "ordre": 0, "mesure": "incoherent"})
    for c in ("C2", "AA"):
        for g in SEEDS:
            for t in CYCLES:
                key, ref = f"{c}/g{g}/{t}", f"C0/g{g}/{t}"
                if key in incoherent or ref in incoherent or key in drop_answers:
                    continue  # comme G2Inference : pas de réponses si l'un des deux états est incohérent
                concepts = {}
                for k in CONCEPTS:
                    row = {"reponses": 50, "reponsesC0": 50, "gagnees": gains.get((key, k), 0), "perdues": losses.get((key, k), 0),
                           "empreinte": "x"}
                    if k in ("EtudiantASuivre", "PreditARisque"):
                        j, r = judged.get((key, k), (0, 0))
                        row.update({"gagneesJugees": j, "gagneesJustes": r})
                    concepts[k] = row
                answers.append({"etat": key, "condition": c, "seed": g, "cycle": t, "concepts": concepts})
    return {"date": "2026-11-12T00:00:00+03:00", "commit": "abc", "arbrePropre": "true", "mode": "campagne", "campagne": "E2G2v2",
            "scenario": "S2", "oracleUnique": True,
            "plan": {"echauffement": 1, "executions": 10, "conditions": CONDS, "graines": SEEDS, "cycles": [9, 16], "operations": OPS,
                     "concepts": 35},
            "referentiels": {f"r{i}": "s" for i in range(15)}, "referentielsInchanges": {f"r{i}": True for i in range(15)},
            "controles": controls, "oracles": [], "mesures": measures, "reponses": answers}


def pilot_data(c0=(5000.0, 5000.0, 10000.0), c2=(5000.0, 5000.0, 10000.0), incoherent=(), load=400.0, c2_last=None):
    controls, measures = {}, []
    for c, times in (("C0", c0), ("C2", c2)):
        for t in range(1, 9):
            key = f"{c}/g10/{t}"
            coherent = key not in incoherent
            controls[key] = {"taille": True, "Q1": True, "Q6a": None, "dataConsistent": None, "valide": True, "coherenteAvecDonnees": coherent}
            own = c2_last if (c2_last and key == "C2/g10/8") else times
            measures.append(measure(key, c, 10, t, own, load) if coherent else {"etat": key, "ordre": 0, "mesure": "incoherent"})
    return {"mode": "pilote", "campagne": "E2G2v2", "scenario": "S2", "oracleUnique": True,
            "plan": {"echauffement": 0, "executions": 1, "conditions": ["C0", "C2"], "graines": [10], "cycles": [1, 8]},
            "controles": controls, "mesures": measures, "reponses": []}


def journal(span_s=150.0, start=1000.0, same=False):
    lines = [f"{start:.3f}\t# début", f"{start + 5:.3f}\tchargement"]
    for i in range(16):
        stamp = start + 30 if same else start + 30 + i * span_s / 15
        lines.append(f"{stamp:.3f}\t[E2G2-I] contrôle C0/g10/{i % 8 + 1} : valide=true, cohérent avec A_t=true, Openllet non interroge")
    lines.append(f"{start + 30 + span_s + 20:.3f}\t[E2G2-I] écrit : x")
    return lines


class StatisticsTest(unittest.TestCase):

    def test_wilcoxon_two_sided_exact(self):
        self.assertAlmostEqual(I.wilcoxon_exact_two_sided([1, 2, 3, 4, 5])["p"], 2 / 32)
        self.assertAlmostEqual(I.wilcoxon_exact_two_sided([-1, -2, -3, -4, -5])["p"], 2 / 32)
        self.assertAlmostEqual(I.wilcoxon_exact_two_sided([1, 2, 3, -4, 5])["p"], 14 / 32)
        tied = I.wilcoxon_exact_two_sided([1, 1, -1])
        self.assertEqual((tied["W+"], tied["p"]), (4.0, 1.0))
        self.assertEqual(I.wilcoxon_exact_two_sided([0, 0, 3])["n"], 1)
        self.assertEqual(I.wilcoxon_exact_two_sided([0, 0])["p"], 1.0)
        self.assertAlmostEqual(I.wilcoxon_exact_two_sided([math.log(2)] * 40)["p"], 2 / 2 ** 40)

    def test_holm(self):
        self.assertEqual(I.holm({"I-coh": 0.01, "I-cla": 0.04, "I-rea": 0.03}), {"I-coh": 0.03, "I-rea": 0.06, "I-cla": 0.06})

    def test_bootstrap_is_seeded(self):
        # Avec 10 000 tirages, les percentiles des médianes tombent souvent sur les mêmes valeurs quelle que soit la graine ; avec 7
        # tirages, ils en dépendent : un générateur sans graine donnerait deux intervalles différents.
        values = [math.log(1 + 0.05 * ((g + t) % 7)) + 0.001 * ((3 * g + 5 * t) % 11) for g in SEEDS for t in CYCLES]
        a, b = I.bootstrap_median(values, draws=7), I.bootstrap_median(values, draws=7)
        self.assertEqual(a, b)
        self.assertNotEqual(a, I.bootstrap_median(values, seed=1, draws=7))
        full = I.bootstrap_median(values)
        median = sorted(values)[19] / 2 + sorted(values)[20] / 2
        self.assertLessEqual(full[0], median)
        self.assertGreaterEqual(full[1], median)


class PilotTest(unittest.TestCase):

    def test_formula_with_controls(self):
        # t̄_C0 = 1 000, t̄_C2 = 2 000 ; contrôles 150 s sur 15 intervalles → 160 s pour 16 → × 120/16 = 1 200 s.
        p = I.pilot(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0)), journal(150.0))
        self.assertEqual(p["tMoyenMs"], {"C0": 1000.0, "C2": 2000.0})
        self.assertAlmostEqual(p["controlesPiloteMs"], 160_000.0)
        self.assertAlmostEqual(p["T"]["T(10)"]["ms"], 11 * 40 * 5000 + 1_200_000)
        self.assertAlmostEqual(p["T"]["T(5)"]["ms"], 6 * 40 * 5000 + 1_200_000)
        self.assertEqual((p["N"], p["statut"]), (10, "déterminé"))

    def test_eight_hours_exactly_keeps_ten(self):
        # 440 × (20 000 + 2 × 20 000) + 320 000 × 7,5 = 28 800 000 ms = 8 h : « plus de 8 h » est faux, N = 10.
        p = I.pilot(pilot_data(), journal(300.0))
        self.assertEqual(p["T"]["T(10)"]["ms"], 8 * 3_600_000)
        self.assertEqual(p["N"], 10)
        p = I.pilot(pilot_data(c2_last=(5000.0, 5000.0, 10001.0)), journal(300.0))
        self.assertGreater(p["T"]["T(10)"]["ms"], 8 * 3_600_000)
        self.assertEqual(p["N"], 5)

    def test_without_journal(self):
        p = I.pilot(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0)))
        self.assertIsNone(p["N"])
        self.assertIn("non mesuré", p["statut"])
        p = I.pilot(pilot_data(c0=(30000.0, 30000.0, 30000.0), c2=(30000.0, 30000.0, 30000.0)))
        self.assertEqual(p["N"], 5)  # T(10) dépasse déjà 8 h sans les contrôles

    def test_unusable_journal(self):
        p = I.pilot(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0)), journal(150.0, same=True))
        self.assertIsNone(p["controlesPiloteMs"])
        self.assertIn("inutilisable", p["controles"])
        self.assertIsNone(p["N"])
        lines = [l for l in journal(150.0) if "C0/g10/3" not in l]
        self.assertIn("lignes", I.pilot(pilot_data(), lines)["controles"])

    def test_journal_with_replaced_accent(self):
        # D5-48 : la JVM écrit « ô » en cp1252, « horodater » le lit en UTF-8 avec remplacement → « contr\ufffdle ».
        replaced = [l.replace("contrôle", "contr\ufffdle") for l in journal(150.0)]
        p = I.pilot(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0)), replaced)
        self.assertAlmostEqual(p["controlesPiloteMs"], 160_000.0)
        self.assertEqual((p["N"], p["statut"]), (10, "déterminé"))
        # Seules les deux graphies sont reconnues : une autre ligne ne compte pas comme contrôle.
        other = [l.replace("contrôle", "contrxle") for l in journal(150.0)]
        self.assertIn("0 lignes", I.pilot(pilot_data(), other)["controles"])
        # Le flux réel : octets cp1252 décodés comme « horodater » les décode (UTF-8, remplacement).
        raw = "[E2G2-I] contrôle C0/g10/1 : valide=true".encode("cp1252").decode("utf-8", errors="replace")
        self.assertTrue(raw.startswith(I.CONTROL_MARKS))

    def test_incoherent_state_and_loading(self):
        p = I.pilot(pilot_data(incoherent=("C2/g10/4",), load=99_999.0), journal(150.0))
        self.assertEqual(p["etatsMesures"], {"C0": 8, "C2": 7})
        self.assertEqual(p["tMoyenMs"]["C0"], 20000.0)  # le chargement n'entre pas dans la somme des trois opérations
        self.assertEqual(p["chargementMoyenMs"]["C0"], 99_999.0)

    def test_wrong_mode(self):
        with self.assertRaises(SystemExit):
            I.pilot(campaign_data())
        with self.assertRaises(SystemExit):
            I.campaign(pilot_data())


class CampaignTest(unittest.TestCase):

    def test_all_good(self):
        r = I.campaign(campaign_data())
        self.assertTrue(r["plan"]["conforme"], r["plan"])
        self.assertTrue(r["corpus"]["intact"])
        self.assertEqual((r["statutDuVolet"], r["KI-controle"]["statut"]), ("mesurable", "satisfait"))
        m = r["KI-monotonie"]
        self.assertEqual((m["statut"], m["C2contreC0"]["paires"], m["C2contreC0"]["reponsesPerdues"]), ("satisfait", 40, 0))
        self.assertEqual(r["KI-gain"]["statut"], "non exercé")
        self.assertEqual(r["KI-gain"]["C2contreC0"]["precisionDesGagnees"]["EtudiantASuivre"]["statut"], "non exercé")

    def test_control_threshold(self):
        four = tuple(f"C0/g10/{t}" for t in range(9, 13))
        r = I.campaign(campaign_data(invalid=four))
        self.assertEqual((r["KI-controle"]["conditions"]["C0"]["valides"], r["statutDuVolet"]), (36, "mesurable"))
        r = I.campaign(campaign_data(invalid=four + ("C0/g10/13",)))
        self.assertEqual((r["KI-controle"]["statut"], r["statutDuVolet"]), ("non satisfait", "non mesurable"))

    def test_loss_is_detected(self):
        r = I.campaign(campaign_data(losses={("C2/g11/12", "Activite"): 2}))
        m = r["KI-monotonie"]
        self.assertEqual((m["statut"], m["C2contreC0"]["reponsesPerdues"]), ("non satisfait", 2))
        self.assertEqual(m["C2contreC0"]["etats"][0]["etat"], "C2/g11/12")
        self.assertEqual(m["C2contreC0"]["parConcept"], {"Activite": 2})

    def test_invalid_state_is_excluded_and_counted(self):
        r = I.campaign(campaign_data(invalid=("C2/g11/12",), losses={("C2/g11/12", "Activite"): 2},
                                     gains={("C2/g11/12", "Activite"): 7}))
        self.assertEqual(r["KI-monotonie"]["statut"], "satisfait")
        self.assertEqual(r["KI-monotonie"]["C2contreC0"]["paires"], 39)
        self.assertEqual(r["KI-gain"]["C2contreC0"]["reponsesGagnees"], 0)
        self.assertEqual(r["exclusions"]["C2"]["invalides"], 1)
        self.assertEqual(r["KI-cout"]["operations"]["I-rea"]["C2contreC0"]["paires"], 39)

    def test_aa_losses_reported_apart(self):
        r = I.campaign(campaign_data(losses={("AA/g10/9", "PreditARisque"): 1}))
        m = r["KI-monotonie"]
        self.assertEqual((m["statut"], m["AAcontreC0RapporteAPart"]["statut"]), ("satisfait", "non satisfait"))

    def test_incoherent_state_excluded_everywhere(self):
        r = I.campaign(campaign_data(incoherent=("C2/g12/10",)))
        self.assertEqual(r["exclusions"]["C2"]["incoherentsAvecDonnees"], 1)
        self.assertEqual(r["KI-monotonie"]["C2contreC0"]["paires"], 39)
        self.assertEqual(r["KI-cout"]["operations"]["I-coh"]["C2contreC0"]["paires"], 39)
        self.assertEqual(r["KI-controle"]["statut"], "satisfait")

    def test_missing_answers_are_reported(self):
        r = I.campaign(campaign_data(drop_answers=("C2/g13/15",)))
        self.assertEqual(r["KI-monotonie"]["C2contreC0"]["pairesSansReponses"], ["C2/g13/15"])

    def test_gain_and_precision(self):
        r = I.campaign(campaign_data(gains={("C2/g10/9", "EtudiantASuivre"): 4, ("C2/g10/10", "Activite"): 10},
                                     judged={("C2/g10/9", "EtudiantASuivre"): (4, 3)}))
        g = r["KI-gain"]["C2contreC0"]
        self.assertEqual((r["KI-gain"]["statut"], g["reponsesGagnees"]), ("descriptif", 14))
        self.assertEqual(g["precisionDesGagnees"]["EtudiantASuivre"]["precision"], 0.75)
        self.assertIsNone(g["precisionDesGagnees"]["PreditARisque"]["precision"])

    def test_cost_ratio_and_floor(self):
        def times(c, g, t):
            k = 2.0 if c in ("C2", "AA") else 1.0
            return (100.0 * k, 200.0 * k, 400.0 * k)
        op = I.campaign(campaign_data(times=times))["KI-cout"]["operations"]["I-rea"]
        self.assertAlmostEqual(op["C2contreC0"]["medianeLogR"], math.log(2))
        self.assertAlmostEqual(op["C2contreC0"]["medianeR"], 2.0)
        self.assertAlmostEqual(op["C2contreC0"]["ic95R"][0], 2.0)
        self.assertAlmostEqual(op["plancherC2contreAA"]["medianeLogR"], 0.0)
        self.assertTrue(op["auDessusDuPlancher"])
        self.assertAlmostEqual(op["wilcoxon"]["p"], 2 / 2 ** 40)
        self.assertGreaterEqual(op["pHolm"], op["wilcoxon"]["p"])

    def test_small_effect_under_the_floor(self):
        def times(c, g, t):
            k = {"C0": 1.0, "C2": 1.1, "AA": 0.55}[c]
            return (100.0 * k, 200.0 * k, 400.0 * k)
        op = I.campaign(campaign_data(times=times))["KI-cout"]["operations"]["I-cla"]
        self.assertAlmostEqual(op["C2contreC0"]["medianeLogR"], math.log(1.1))
        self.assertAlmostEqual(op["plancherC2contreAA"]["medianeLogR"], math.log(2))
        self.assertFalse(op["auDessusDuPlancher"])

    def test_faster_is_detected_two_sided_and_holm_applied(self):
        def times(c, g, t):
            noise = 1 + 0.01 * ((g * 7 + t * 3) % 5)
            return {"C0": (100.0, 200.0, 400.0), "C2": (50.0 * noise, 200.0 * noise, 400.0 * (1 + 0.001 * (t - 12))),
                    "AA": (100.0, 200.0, 400.0)}[c]
        ops = I.campaign(campaign_data(times=times))["KI-cout"]["operations"]
        self.assertLess(ops["I-coh"]["C2contreC0"]["medianeLogR"], 0)
        self.assertLess(ops["I-coh"]["wilcoxon"]["p"], 1e-6)
        p = {op: ops[op]["wilcoxon"]["p"] for op in OPS}
        self.assertEqual({op: ops[op]["pHolm"] for op in OPS}, I.holm(p))
        self.assertAlmostEqual(ops["I-coh"]["pHolm"], 3 * ops["I-coh"]["wilcoxon"]["p"])

    def test_bootstrap_ci_is_reproducible(self):
        def times(c, g, t):
            return (100.0, 200.0, 400.0 * (1 + 0.05 * ((g + t) % 7)) if c == "C2" else 400.0)
        a = I.campaign(campaign_data(times=times))["KI-cout"]["operations"]["I-rea"]["C2contreC0"]
        b = I.campaign(campaign_data(times=times))["KI-cout"]["operations"]["I-rea"]["C2contreC0"]
        self.assertEqual(a["ic95LogR"], b["ic95LogR"])
        self.assertLess(a["ic95LogR"][0], a["ic95LogR"][1])


class CommandLineTest(unittest.TestCase):

    def run_cli(self, *args, stdin=None):
        p = subprocess.run([sys.executable, "-I", str(SCRIPT), *map(str, args)], input=stdin, capture_output=True, text=True,
                           encoding="utf-8", errors="replace")
        return p.returncode, p.stdout, p.stderr

    def test_stamp(self):
        code, out, _ = self.run_cli("horodater", stdin="ligne une\n[E2G2-I] contrôle C0/g10/1 : valide=true\n")
        lines = out.splitlines()
        self.assertEqual(code, 0)
        self.assertEqual([l.split("\t", 1)[1] for l in lines], ["# début", "ligne une", "[E2G2-I] contrôle C0/g10/1 : valide=true"])
        stamps = [float(l.split("\t", 1)[0]) for l in lines]
        self.assertEqual(stamps, sorted(stamps))

    def test_outputs_carry_metadata(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = pathlib.Path(tmp)
            src, out = tmp / "inference.json", tmp / "analyse.json"
            src.write_text(json.dumps(campaign_data()), encoding="utf-8")
            code, text, err = self.run_cli("campagne", "--entree", src, "--sortie", out)
            self.assertEqual(code, 0, err)
            r = json.loads(out.read_text(encoding="utf-8"))
            self.assertEqual(r["mode"], "campagne")
            self.assertEqual(r["sources"], {str(src): I.sha256(src)})
            self.assertEqual(r["script"]["sha256"], I.sha256(SCRIPT))
            self.assertIn("KI-cout", r)
            src2, jr, out2 = tmp / "pilote.json", tmp / "journal.txt", tmp / "pilote-analyse.json"
            src2.write_text(json.dumps(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0))), encoding="utf-8")
            jr.write_text("\n".join(journal(150.0)) + "\n", encoding="utf-8")
            code, text, err = self.run_cli("pilote", "--entree", src2, "--journal", jr, "--sortie", out2)
            self.assertEqual(code, 0, err)
            r2 = json.loads(out2.read_text(encoding="utf-8"))
            self.assertEqual(r2["pilote"]["N"], 10)
            self.assertEqual(set(r2["sources"]), {str(src2), str(jr)})
            self.assertEqual(r2["pilote"]["memoire"]["statut"], "journal GC absent (--gc)")
            gc, out3 = tmp / "gc.log", tmp / "pilote-gc.json"
            gc.write_text("\n".join(gc_log()) + "\n", encoding="utf-8")
            src2.write_text(json.dumps(sized(pilot_data(c0=(200.0, 300.0, 500.0), c2=(400.0, 600.0, 1000.0)))), encoding="utf-8")
            code, text, err = self.run_cli("pilote", "--entree", src2, "--journal", jr, "--gc", gc, "--sortie", out3)
            self.assertEqual(code, 0, err)
            mem = json.loads(out3.read_text(encoding="utf-8"))["pilote"]["memoire"]
            self.assertIn("picCampagneGio", mem)
            self.assertIn(str(gc), json.loads(out3.read_text(encoding="utf-8"))["sources"])


ABOX_2013 = [69107, 57753, 56698, 47258, 115363, 98582, 81141, 77342]


def sized(data, ratio=1.02):
    """Tailles d'ABox et de réponses de 2013 dans un pilote construit (celles de l'ancien pilote d'E2G2, en ordre de grandeur)."""
    for m in data["mesures"]:
        if "assertionsABox" in m:
            t = m["cycle"]
            m["assertionsABox"] = ABOX_2013[t - 1]
            m["assertionsDeduites"] = round(ABOX_2013[t - 1] * ratio)
    return data


def gc_log(pre=("2900M", "2500M"), fulls=(("900M", "400M"), ("1.2G", "430M")), during=(("1228M", "512M"),)):
    """Journal -Xlog:gc construit : collectes pendant les contrôles, puis collectes complètes (System.gc()) et jeunes pendant les mesures."""
    lines, k = ["[0.010s][info][gc] Using G1"], 0
    for before, after in [pre]:
        lines.append(f"[5.{k:03d}s][info][gc] GC({k}) Pause Young (Normal) (G1 Evacuation Pause) {before}->{after}(3072M) 25.123ms")
        k += 1
    lines.append(f"[6.000s][info][gc] GC({k}) Concurrent Mark Cycle")
    for i, (before, after) in enumerate(fulls):
        k += 1
        lines.append(f"[9.{k:03d}s][info][gc] GC({k}) Pause Full (System.gc()) {before}->{after}(3072M) 300.5ms")
        if i == 0:
            for b, a in during:
                k += 1
                lines.append(f"[9.{k:03d}s][info][gc] GC({k}) Pause Young (Normal) (G1 Evacuation Pause) {b}->{a}(3072M) 12.0ms")
    return lines


class HeapTest(unittest.TestCase):

    def test_parse_units(self):
        p = I.gc_pauses(["[1.0s][info][gc] GC(3) Pause Young (Normal) (G1 Evacuation Pause) 512K->256K(1G) 1.0ms",
                         "[2.0s][info][gc] GC(4) Pause Full (System.gc()) 1.5G->800M(3072M) 10.0ms",
                         "[3.0s][info][gc] GC(5) Concurrent Mark Cycle 12.0ms"])
        self.assertEqual(len(p), 2)
        self.assertAlmostEqual(p[0][1], 512 / 2 ** 20)
        self.assertAlmostEqual(p[0][2], 256 / 2 ** 20)
        self.assertEqual(p[1][0], "Pause Full (System.gc())")
        self.assertAlmostEqual(p[1][1], 1.5)
        self.assertAlmostEqual(p[1][2], 800 / 1024)
        self.assertAlmostEqual(p[1][3], 3.0)

    def test_regime_and_transient_come_from_the_measure_phase(self):
        # La collecte jeune des contrôles (2 900 → 2 500 Mio) n'entre ni dans le régime ni dans le transitoire.
        mem = I.heap(sized(pilot_data()), gc_log())
        self.assertAlmostEqual(mem["regimePiloteGio"], 430 / 1024)
        self.assertAlmostEqual(mem["transitoirePiloteGio"], 1.2 - 430 / 1024)
        self.assertAlmostEqual(mem["picPiloteGio"], 2900 / 1024)
        self.assertEqual(mem["collectesCompletes"], 2)

    def test_extrapolation(self):
        data = sized(pilot_data())
        mem = I.heap(data, gc_log())
        self.assertAlmostEqual(mem["facteurTransitoire"], 11260 / 8845)  # plus grande ABox : cycle 5 (2013J), ramenée à 2014J
        self.assertTrue(7 < mem["facteurDeRegime"] < 12, mem["facteurDeRegime"])
        self.assertAlmostEqual(mem["regimeCampagneGio"], 0.15 + (430 / 1024 - 0.15) * mem["facteurDeRegime"])
        self.assertAlmostEqual(mem["picCampagneGio"], mem["regimeCampagneGio"] + mem["facteurTransitoire"] * mem["transitoirePiloteGio"])
        without = I.heap(data, gc_log(), dedup=False)
        # Les réponses pèsent plus dans la campagne que dans le pilote : les réduire (déduplication, 64 o au lieu de 152) baisse le facteur
        # (8,8 contre 9,7 aux tailles de 2013).
        self.assertGreater(without["facteurDeRegime"] - mem["facteurDeRegime"], 0.5)

    def test_regime_below_the_base(self):
        mem = I.heap(sized(pilot_data()), gc_log(fulls=(("200M", "100M"),), during=()))
        self.assertAlmostEqual(mem["regimeCampagneGio"], 0.15)

    def test_entry_rule(self):
        data = sized(pilot_data())
        peak = I.heap(data, gc_log(), xmx=10.0)["picCampagneGio"]
        self.assertTrue(I.heap(data, gc_log(), xmx=peak * 1.25)["entreeEnCampagne"])  # égalité : permise (≤)
        self.assertFalse(I.heap(data, gc_log(), xmx=peak * 1.25 - 1e-9)["entreeEnCampagne"])
        self.assertFalse(I.heap(data, gc_log(), xmx=peak * 1.1)["entreeEnCampagne"])
        mem = I.heap(data, gc_log())
        self.assertEqual((mem["xmxGio"], mem["ramLibreRequiseGio"]), (3.0, 4.5))
        self.assertEqual(mem["options"], ["-Xmx3g", "-XX:+UseStringDeduplication"])
        self.assertIn("arrêt" if not mem["entreeEnCampagne"] else "entrée", mem["statut"])

    def test_without_full_collection(self):
        mem = I.heap(sized(pilot_data()), gc_log(fulls=(), during=()))
        self.assertIn("non déterminé", mem["statut"])
        self.assertEqual(mem["ramLibreRequiseGio"], 4.5)
        self.assertNotIn("entreeEnCampagne", mem)


if __name__ == "__main__":
    unittest.main()
