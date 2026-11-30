"""Épreuve courte de scripts/g2_bayes.py (analyse bayésienne d'E2G2v2-I) : chaînes de quelques centaines à quelques milliers
d'itérations, données construites ou synthétiques, aucune sortie du volet lue, aucune MCMC complète (elle relève d'un créneau).

Le test échoue si le R-hat n'est pas découpé ou pas replié, si la taille effective ignore l'autocorrélation, si un terme de la
vraisemblance binomiale négative manque, si la translation conjointe biaise la loi a posteriori (comparée à la loi exacte à variances
connues), si les catégories ou la p prédictive sont mal seuillées, si le plancher oublie la valeur absolue, si l'alternative de Student
n'est jamais déclenchée, si la validation réussit malgré une couverture insuffisante, ou si l'analyse se fait sans validation complète ou
sans le verrou voulu.
Usage : python -I scripts/test_g2_bayes.py [<chemin d'une version de g2_bayes.py>]. Python standard (unittest). Durée : environ 1 min.
"""
import importlib.util
import json
import math
import pathlib
import random
import statistics as st
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
SCRIPT = pathlib.Path(sys.argv.pop(1)).resolve() if len(sys.argv) > 1 and sys.argv[1].endswith(".py") else HERE / "g2_bayes.py"
SPEC = importlib.util.spec_from_file_location("g2_bayes_teste", SCRIPT)
B = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(B)
SEEDS, CYCLES, CONDS, OPS = list(range(10, 15)), list(range(9, 17)), ["C0", "C2", "AA"], ["I-coh", "I-cla", "I-rea"]
CONCEPTS = ["Activite", "EtudiantASuivre", "PreditARisque"]


def chains_of(gen, m=4, n=2000, seed=7):
    rng = random.Random(seed)
    return [gen(rng, k, n) for k in range(m)]


def campaign(scale=lambda c, g, t: {"C0": 1.0, "C2": 1.2, "AA": 1.2}[c], gains=None):
    """Sortie construite au format de G2Inference (comme dans scripts/test_g2_inference.py)."""
    gains = gains or {}
    controls, measures, answers = {}, [], []
    for c in CONDS:
        for g in SEEDS:
            for t in CYCLES:
                key = f"{c}/g{g}/{t}"
                controls[key] = {"valide": True, "coherenteAvecDonnees": True}
                k = scale(c, g, t) * (1 + 0.02 * math.sin(g * 3.1 + t * 1.7 + 5 * CONDS.index(c)))
                m = {"etat": key, "condition": c, "seed": g, "cycle": t, "ordre": 0, "axiomesActifs": 100, "assertionsDeduites": 10}
                for op, base in zip(OPS, (100.0, 200.0, 400.0)):
                    m[op] = {"median": base * k}
                m["chargement"] = {"median": 10.0}
                measures.append(m)
    for c in ("C2", "AA"):
        for g in SEEDS:
            for t in CYCLES:
                key = f"{c}/g{g}/{t}"
                concepts = {}
                for name in CONCEPTS:
                    row = {"gagnees": gains.get((name, g, t), 0), "perdues": 0}
                    if name in ("EtudiantASuivre", "PreditARisque"):
                        n = gains.get((name, g, t), 0)
                        row.update({"gagneesJugees": n, "gagneesJustes": n // 2})
                    concepts[name] = row
                answers.append({"etat": key, "condition": c, "seed": g, "cycle": t, "concepts": concepts})
    return {"mode": "campagne", "controles": controls, "mesures": measures, "reponses": answers}


class FunctionsTest(unittest.TestCase):

    def test_negative_binomial_terms(self):
        self.assertAlmostEqual(sum(math.exp(B.nb_logpmf(n, 5.0, 2.0)) for n in range(3000)), 1.0, places=9)
        counts = [0, 0, 3, 7, 1, 0, 12]
        lam, r = 2.5, 1.7
        hist = {}
        for n in counts:
            hist[n] = hist.get(n, 0) + 1
        full = sum(B.nb_logpmf(n, lam, r) for n in counts)
        split_terms = B.nb_concept(len(counts), sum(counts), lam, r) + B.nb_size_term(hist, r) - sum(math.lgamma(n + 1) for n in counts)
        self.assertAlmostEqual(full, split_terms, places=9)

    def test_beta_quantiles(self):
        self.assertAlmostEqual(B.beta_quantile(0.3, 1, 1), 0.3, places=9)
        self.assertAlmostEqual(B.beta_quantile(0.25, 2, 1), 0.5, places=9)
        self.assertAlmostEqual(B.beta_quantile(0.75, 1, 2), 0.5, places=9)
        self.assertAlmostEqual(B.beta_cdf(0.3, 3.5, 2.0) + B.beta_cdf(0.7, 2.0, 3.5), 1.0, places=9)

    def test_samplers_moments(self):
        rng = random.Random(3)
        for lam in (3.5, 50.0):
            x = [B.poisson(rng, lam) for _ in range(20000)]
            self.assertLess(abs(st.fmean(x) - lam), 0.05 * lam)
            self.assertLess(abs(st.pvariance(x) - lam), 0.08 * lam)
        x = [B.negbin(rng, 4.0, 2.0) for _ in range(20000)]
        self.assertLess(abs(st.fmean(x) - 4.0), 0.15)
        self.assertLess(abs(st.pvariance(x) - (4.0 + 16.0 / 2.0)), 0.8)

    def test_rhat(self):
        iid = chains_of(lambda rng, k, n: [rng.gauss(0, 1) for _ in range(n)])
        self.assertLess(B.rhat_rank(iid), 1.01)
        shifted = chains_of(lambda rng, k, n: [rng.gauss(1.0 if k == 3 else 0.0, 1) for _ in range(n)])
        self.assertGreater(B.rhat_rank(shifted), 1.1)
        # Même moyenne, échelles différentes : seul le R-hat replié le voit.
        wide = chains_of(lambda rng, k, n: [rng.gauss(0, 3.0 if k == 3 else 1.0) for _ in range(n)])
        self.assertLess(B.rhat_basic(B.rank_normalize(B.split(wide))), 1.01)
        self.assertGreater(B.rhat_rank(wide), 1.01)
        # Chaque chaîne dérive de la même façon : seul le découpage le voit.
        drift = chains_of(lambda rng, k, n: [rng.gauss(0.0 if i < n // 2 else 1.0, 1) for i in range(n)])
        self.assertGreater(B.rhat_rank(drift), 1.1)

    def test_ess(self):
        iid = chains_of(lambda rng, k, n: [rng.gauss(0, 1) for _ in range(n)])
        self.assertGreater(B.ess_bulk(iid), 0.8 * 8000)
        self.assertLess(B.ess_bulk(iid), 1.25 * 8000)

        def ar(rng, k, n, rho=0.9):
            x, out = 0.0, []
            for _ in range(n):
                x = rho * x + math.sqrt(1 - rho * rho) * rng.gauss(0, 1)
                out.append(x)
            return out
        expected = 8000 * 0.1 / 1.9
        self.assertLess(abs(B.ess_bulk(chains_of(ar)) - expected), 0.3 * expected)

    def test_categories_and_ppp(self):
        rng = random.Random(5)
        self.assertEqual(B.category([rng.uniform(-0.01, 0.01) for _ in range(1000)])["categorie"], "équivalence")
        self.assertEqual(B.category([0.2 + rng.uniform(-0.01, 0.01) for _ in range(1000)])["categorie"], "plus lent probable")
        self.assertEqual(B.category([-0.2 + rng.uniform(-0.01, 0.01) for _ in range(1000)])["categorie"], "plus rapide probable")
        # 93 % au-dessus de la zone : sous le seuil de 0,95, « incertain ».
        self.assertEqual(B.category([0.2] * 930 + [0.0] * 70)["categorie"], "incertain")
        self.assertEqual(B.category([0.2] * 950 + [0.0] * 50)["categorie"], "plus lent probable")
        self.assertEqual(B.ppp(0, [0] * 100), 0.5)
        self.assertEqual(B.ppp(1.0, [2.0] * 30 + [0.0] * 70), 0.3)

    def test_floor_probability(self):
        self.assertEqual(B.floor_probability([-0.5] * 100, [0.1] * 100), 1.0)
        self.assertEqual(B.floor_probability([0.05] * 100, [-0.2] * 100), 0.0)
        a, b = [0.1 * (i % 7) for i in range(100)], [0.1 * (i % 5) for i in range(100)]
        self.assertEqual(B.floor_probability(a, b), B.floor_probability(a, b))


class SamplerTest(unittest.TestCase):

    def test_known_variances_match_exact_posterior(self):
        obs = B.synth_cost(random.Random(11))
        mean, sd = B.exact_mu_posterior(obs, B.COST_PRIOR["mu"], B.TRUE_COST["tau_a"], B.TRUE_COST["tau_b"], B.TRUE_COST["sigma"])
        chains = B.run_chains("cout", obs, B.COST_PRIOR, 3000, 500, fixed=B.TRUE_COST)
        s = B.summary(B.pooled(chains, "mu"))
        self.assertLess(abs(s["moyenne"] - mean) / sd, 0.05)
        self.assertLess(abs(s["ecartType"] - sd) / sd, 0.05)

    def test_exact_posterior_reduces_to_conjugate(self):
        obs = [(g, t, 0.1 * g - 0.05 * t) for g in range(3) for t in range(4)]
        mean, sd = B.exact_mu_posterior(obs, 0.5, 1e-9, 1e-9, 0.2)
        prec = 1 / 0.25 + len(obs) / 0.04
        self.assertAlmostEqual(mean, sum(o[2] for o in obs) / 0.04 / prec, places=9)
        self.assertAlmostEqual(sd, 1 / math.sqrt(prec), places=9)

    def test_cost_and_gain_recover_parameters(self):
        obs = B.synth_cost(random.Random(12))
        s = B.summary(B.pooled(B.run_chains("cout", obs, B.COST_PRIOR, 2000, 500), "mu"))
        self.assertLess(abs(s["moyenne"] - B.TRUE_COST["mu"]), 3 * s["ecartType"])
        counts = B.synth_gain(random.Random(13))
        g = B.summary(B.pooled(B.run_chains("gain", counts, B.GAIN_PRIOR, 800, 300), "eta"))
        self.assertLess(abs(g["moyenne"] - B.TRUE_GAIN["eta"]), 3 * g["ecartType"])

    def test_student_alternative_on_an_outlier(self):
        obs = B.synth_cost(random.Random(14))
        obs[5] = (obs[5][0], obs[5][1], obs[5][2] + 3.0)
        m = B.cost_model(obs, iterations=1500, warmup=500)
        self.assertFalse(m["gaussien"]["predictive"]["adequat"])
        self.assertEqual(m["variante"], "student")
        self.assertIn("nu", m["student"])
        self.assertEqual(set(m["sensibilite"]), {"0.5", "2.0"})


class PipelineTest(unittest.TestCase):

    def test_analyse_on_a_constructed_campaign(self):
        gains = {("Activite", g, t): (g + t) % 4 for g in SEEDS for t in CYCLES}
        gains.update({("EtudiantASuivre", g, t): 2 for g in SEEDS for t in CYCLES if t % 2})
        r = B.analyse(campaign(gains=gains), iterations=1200, warmup=400)
        self.assertEqual(len(r["M-cout"]), 6)
        m = r["M-cout"]["M-cout I-rea C2 contre C0"]
        self.assertEqual(m["statut"], "ajusté")
        self.assertAlmostEqual(m["mu"]["moyenne"], math.log(1.2), delta=0.03)
        self.assertEqual(m["categorie"], "plus lent probable")
        self.assertEqual(r["M-cout"]["M-cout I-rea C2 contre A/A"]["categorie"], "équivalence")
        self.assertGreater(r["plancherAA"]["P(|mu0| > |muAA|)"]["I-rea"], 0.99)
        self.assertEqual(r["M-gain"]["statut"], "ajusté")
        self.assertEqual(r["precision"]["EtudiantASuivre"]["jugees"], 40)
        self.assertEqual(r["precision"]["EtudiantASuivre"]["justes"], 20)
        self.assertEqual(r["precision"]["PreditARisque"]["statut"], "non exercé")

    def test_gain_not_exercised_without_gains(self):
        self.assertEqual(B.gain_model([("Activite", 0)] * 10)["statut"], "non exercé")

    def test_recovery_rule(self):
        def rows(covered, error=0.01, sd=0.05):
            return [{"couvre": k < covered, "erreur": error, "ecartType": sd} for k in range(20)]
        self.assertTrue(B.recovery_verdict(rows(17))["reussi"])
        self.assertFalse(B.recovery_verdict(rows(16))["reussi"])  # erreur sous l'écart type, couverture insuffisante
        self.assertFalse(B.recovery_verdict(rows(20, error=0.05))["reussi"])  # couverture complète, erreur égale à l'écart type
        self.assertEqual(B.recovery_verdict(rows(18))["couverture"], 18)

    def test_validation_logic(self):
        v = B.validate(iterations=600, warmup=200, datasets=2, min_cover=1)
        self.assertFalse(v["complete"])
        self.assertEqual(set(v["analytique"]["exacte"]), {"moyenne", "ecartType"})
        self.assertEqual(len(v["M-gain"]["jeuxDetail"]), 2)
        v = B.validate(iterations=600, warmup=200, datasets=2, min_cover=3)
        self.assertFalse(v["M-cout"]["reussi"])
        self.assertFalse(v["reussie"])


class CommandLineTest(unittest.TestCase):

    def run_cli(self, *args):
        p = subprocess.run([sys.executable, "-I", str(SCRIPT), *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                           errors="replace")
        return p.returncode, p.stdout + p.stderr

    def tool(self, tmp, state):
        t = tmp / "verrou.py"
        t.write_text(f"import json\nprint(json.dumps({state!r}))\n", encoding="utf-8")
        return t

    def test_analysis_needs_a_complete_validation_and_the_lock(self):
        with tempfile.TemporaryDirectory() as tmp:
            tmp = pathlib.Path(tmp)
            src, val, out = tmp / "inference.json", tmp / "validation.json", tmp / "bayes.json"
            data = campaign()
            for c in data["controles"].values():  # aucun état valide : une analyse faite à tort reste brève (rien à ajuster)
                c["valide"] = False
            src.write_text(json.dumps(data), encoding="utf-8")
            val.write_text(json.dumps({"reussie": True, "complete": False}), encoding="utf-8")
            free = self.tool(tmp, {"etat": "libre", "verrou": None})
            code, text = self.run_cli("analyser", "--par", "solutions-e3", "--verrou", free, "--entree", src, "--validation", val,
                                      "--sortie", out)
            self.assertEqual(code, 0, text)
            r = json.loads(out.read_text(encoding="utf-8"))
            self.assertEqual(r["statut"], "non faite")
            self.assertFalse(out.with_suffix(".csv").exists())
            out.unlink()
            mine = self.tool(tmp, {"etat": "tenu", "verrou": {"par": "solutions-e3", "phase": "campagne"}})
            code, text = self.run_cli("analyser", "--par", "solutions-e3", "--verrou", mine, "--entree", src, "--validation", val,
                                      "--sortie", out)
            self.assertEqual(code, 0, text)
            out.unlink()
            held = self.tool(tmp, {"etat": "tenu", "verrou": {"par": "orchestrateur", "phase": "campagne"}})
            code, text = self.run_cli("analyser", "--par", "solutions-e3", "--verrou", held, "--entree", src, "--validation", val,
                                      "--sortie", out)
            self.assertNotEqual(code, 0)
            self.assertIn("verrou", text)
            self.assertFalse(out.exists())


if __name__ == "__main__":
    unittest.main()
