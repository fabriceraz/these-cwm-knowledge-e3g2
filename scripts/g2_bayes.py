"""Analyse bayésienne complémentaire du volet E2G2v2-I (docs/G2-criteres-bayes.md, gelés le 07/11/2026, D5-17 ; périmètre réduit à B-coût
et B-gain par la décision de l'auteur du 11/11/2026, registre ligne 130, écart D5-46).

Python standard, sans bibliothèque externe, lancé avec python -I. Modes :
  python -I scripts/g2_bayes.py valider --par <atelier> [--sortie <json>] [--verrou <g2_verrou.py>]
      Validation avant usage (section 4) : (1) retrouver des paramètres connus, 20 jeux synthétiques aux tailles réelles par modèle
      (M-coût gaussien, M-coût de Student, M-gain), l'intervalle à 95 % de μ (ou de η) doit contenir la vraie valeur pour au moins 17 jeux
      et l'erreur absolue moyenne doit être plus petite que l'écart type a posteriori moyen ; (2) cas analytique, adapté par D5-46 à
      M-coût à variances connues : moyenne et écart type a posteriori de μ à moins de 2 % de l'écart type exact.
      Sortie par défaut : results/G2/E2G2v2-bayes-validation.json.
  python -I scripts/g2_bayes.py analyser --par <atelier> [--entree <json>] [--validation <json>] [--sortie <json>] [--verrou <g2_verrou.py>]
      Lit results/G2/E2G2v2-inference.json (états exclus comme dans scripts/g2_inference.py) ; refuse sans une validation complète réussie.
      M-coût par opération (I-coh, I-cla, I-rea), C2 contre C0 puis C2 contre A/A ; M-gain ; précision des réponses gagnées (Bêta).
      Sorties par défaut : results/G2/E2G2v2-bayes.json et .csv.
Ces deux modes sont du « Python lourd » (charte, règle R4) : ils exigent la machine libre, ou tenue par <atelier> en créneau ou en
campagne.

Échantillonneur (section 4) : Metropolis dans Gibbs ; tirages exacts pour les lois conditionnelles conjuguées (μ, a_g, b_t, et une
translation conjointe μ + δ, a − δ, puis μ + δ, b − δ, qui laisse la vraisemblance inchangée) ; marche aléatoire sur le logarithme des
écarts types, de ν et de κ = 1/φ, pas réglés pendant le seul rodage (cible 0,44 d'acceptation). 4 chaînes, graines 20261107 à 20261110,
20 000 itérations dont 5 000 de rodage, sans éclaircissement. Convergence : R-hat de rang découpé (maximum du R-hat central et du R-hat
replié) < 1,01 et tailles effectives centrale et des queues ≥ 400 pour chaque paramètre rapporté (μ pour M-coût ; η et chaque λ_c pour
M-gain) ; sinon longueur doublée une fois, puis « non convergé ». Vérification prédictive : 1 000 réplications (tirages régulièrement
espacés, graine 20261111), moyenne, écart type, minimum, maximum, p prédictive médiane (moitié des égalités comptée) hors de [0,05 ; 0,95]
: modèle inadéquat, alternative de Student pour M-coût (une fois), rapporté pour M-gain. Sensibilité : échelles a priori × 0,5 et × 2.
Plancher A/A : P(|μ⁰| > |μ^AA|) sur les tirages des deux modèles appariés au hasard (graine 20261112).
"""
import csv
import datetime
import hashlib
import importlib.util
import json
import math
import os
import pathlib
import random
import statistics as st
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
HERE = pathlib.Path(__file__).resolve().parent
CHAIN_SEEDS = [20261107, 20261108, 20261109, 20261110]
PPC_SEED, FLOOR_SEED = 20261111, 20261112
ITERATIONS, WARMUP = 20_000, 5_000
RHAT_MAX, ESS_MIN = 1.01, 400
PPC_DRAWS, PPC_LOW, PPC_HIGH = 1000, 0.05, 0.95
SCALES = (0.5, 2.0)
PROB = 0.95
ROPE = math.log(1.05)
COST_PRIOR = {"mu": 0.5, "tau_a": 0.5, "tau_b": 0.5, "sigma": 0.5}
GAIN_PRIOR = {"eta": 2.0, "tau_v": 1.0, "kappa": 1.0}
NU_SHAPE, NU_RATE = 2.0, 0.1
# Validation (fixée avant toute donnée, D5-46) : paramètres vrais, tailles réelles, graines des jeux synthétiques.
TRUE_COST = {"mu": 0.10, "tau_a": 0.10, "tau_b": 0.05, "sigma": 0.10}
TRUE_NU = 4.0
TRUE_GAIN = {"eta": 0.5, "tau_v": 1.0, "kappa": 0.5}
SYNTH_SEEDS = {"M-cout": 20261200, "M-cout-student": 20261300, "M-gain": 20261400, "analytique": 20261500}
SYNTH_DATASETS, SYNTH_MIN_COVER = 20, 17
ANALYTIC_TOL = 0.02
SEEDS, CYCLES, CONCEPTS = 5, 8, 35
OPERATIONS = ["I-coh", "I-cla", "I-rea"]
JUDGED = ["EtudiantASuivre", "PreditARisque"]


def _module(name):
    spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


# ---------------------------------------------------------------------------------------------------------------------- outils


class Step:
    """Pas d'une marche aléatoire, réglé pendant le rodage par lots de 50 propositions (cible 0,44)."""

    def __init__(self, size):
        self.size, self.accepted, self.proposed, self.kept_accepted, self.kept_proposed = size, 0, 0, 0, 0

    def move(self, rng, x, logp, tuning):
        y = x + self.size * rng.gauss(0.0, 1.0)
        try:
            proposed = logp(y)
        except (ZeroDivisionError, OverflowError, ValueError):  # proposition hors du domaine numérique : refusée
            proposed = -math.inf
        ok = math.log(1.0 - rng.random()) < proposed - logp(x)
        if tuning:
            self.accepted += ok
            self.proposed += 1
            if self.proposed == 50:
                self.size *= math.exp(self.accepted / 50 - 0.44)
                self.accepted = self.proposed = 0
        else:
            self.kept_accepted += ok
            self.kept_proposed += 1
        return y if ok else x

    def rate(self):
        return self.kept_accepted / self.kept_proposed if self.kept_proposed else None


def nb_logpmf(n, lam, r):
    """Binomiale négative de moyenne λ et de taille r (variance λ + λ²/r)."""
    return (math.lgamma(n + r) - math.lgamma(r) - math.lgamma(n + 1) + r * math.log(r / (r + lam)) + n * math.log(lam / (r + lam)))


def poisson(rng, lam):
    """Loi de Poisson : produit d'uniformes sous 30, PTRS (Hörmann, 1993) au-delà."""
    if lam <= 0:
        return 0
    if lam < 30:
        limit, k, p = math.exp(-lam), 0, 1.0
        while True:
            p *= rng.random()
            if p <= limit:
                return k
            k += 1
    slam, loglam = math.sqrt(lam), math.log(lam)
    b = 0.931 + 2.53 * slam
    a = -0.059 + 0.02483 * b
    invalpha = 1.1239 + 1.1328 / (b - 3.4)
    vr = 0.9277 - 3.6224 / (b - 2)
    while True:
        u, v = rng.random() - 0.5, rng.random()
        us = 0.5 - abs(u)
        k = math.floor((2 * a / us + b) * u + lam + 0.43)
        if us >= 0.07 and v <= vr:
            return k
        if k < 0 or (us < 0.013 and v > us):
            continue
        if math.log(v) + math.log(invalpha) - math.log(a / (us * us) + b) <= -lam + k * loglam - math.lgamma(k + 1):
            return k


def negbin(rng, lam, r):
    return poisson(rng, rng.gammavariate(r, lam / r))


def student(rng, nu):
    return rng.gauss(0.0, 1.0) / math.sqrt(rng.gammavariate(nu / 2, 2 / nu))


def betacf(a, b, x):
    """Fraction continue de la fonction bêta incomplète (Numerical Recipes, 6.4)."""
    qab, qap, qam = a + b, a + 1, a - 1
    c, d = 1.0, 1 - qab * x / qap
    d = 1 / (d if abs(d) > 1e-300 else 1e-300)
    h = d
    for m in range(1, 300):
        m2 = 2 * m
        aa = m * (b - m) * x / ((qam + m2) * (a + m2))
        d = 1 + aa * d
        d = 1 / (d if abs(d) > 1e-300 else 1e-300)
        c = 1 + aa / c if abs(1 + aa / c) > 1e-300 else 1e-300
        h *= d * c
        aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2))
        d = 1 + aa * d
        d = 1 / (d if abs(d) > 1e-300 else 1e-300)
        c = 1 + aa / c if abs(1 + aa / c) > 1e-300 else 1e-300
        delta = d * c
        h *= delta
        if abs(delta - 1) < 1e-14:
            break
    return h


def beta_cdf(x, a, b):
    if x <= 0:
        return 0.0
    if x >= 1:
        return 1.0
    front = math.exp(math.lgamma(a + b) - math.lgamma(a) - math.lgamma(b) + a * math.log(x) + b * math.log(1 - x))
    if x < (a + 1) / (a + b + 2):
        return front * betacf(a, b, x) / a
    return 1 - front * betacf(b, a, 1 - x) / b


def beta_quantile(p, a, b):
    lo, hi = 0.0, 1.0
    for _ in range(200):
        mid = (lo + hi) / 2
        if beta_cdf(mid, a, b) < p:
            lo = mid
        else:
            hi = mid
    return (lo + hi) / 2


def quantile(values, p):
    s = sorted(values)
    pos = p * (len(s) - 1)
    lo, hi = math.floor(pos), math.ceil(pos)
    return s[lo] + (s[hi] - s[lo]) * (pos - lo)


# ---------------------------------------------------------------------------------------------------------------------- convergence


def split(chains):
    out = []
    for c in chains:
        h = len(c) // 2
        out += [c[:h], c[len(c) - h:]]
    return out


def average_ranks(values):
    order = sorted(range(len(values)), key=values.__getitem__)
    ranks = [0.0] * len(values)
    i = 0
    while i < len(order):
        j = i
        while j + 1 < len(order) and values[order[j + 1]] == values[order[i]]:
            j += 1
        for k in range(i, j + 1):
            ranks[order[k]] = (i + j) / 2 + 1
        i = j + 1
    return ranks


def rank_normalize(chains):
    flat = [x for c in chains for x in c]
    s = len(flat)
    z = [st.NormalDist().inv_cdf((r - 0.375) / (s + 0.25)) for r in average_ranks(flat)]
    out, k = [], 0
    for c in chains:
        out.append(z[k:k + len(c)])
        k += len(c)
    return out


def rhat_basic(chains):
    n = len(chains[0])
    means = [st.fmean(c) for c in chains]
    w = st.fmean([st.variance(c) for c in chains])
    if w == 0:
        return float("nan")
    b_over_n = st.variance(means)
    return math.sqrt(((n - 1) / n * w + b_over_n) / w)


def rhat_rank(chains):
    """R-hat de rang, découpé (Vehtari et al., 2021) : maximum du R-hat central et du R-hat replié, sur chaînes coupées en deux."""
    halves = split(chains)
    bulk = rhat_basic(rank_normalize(halves))
    med = st.median([x for c in chains for x in c])
    folded = rhat_basic(rank_normalize(split([[abs(x - med) for x in c] for c in chains])))
    return max(bulk, folded)


def ess_basic(chains):
    """Taille effective (Geyer, séquence initiale monotone), sur des chaînes de même longueur."""
    m, n = len(chains), len(chains[0])
    centred, acov0 = [], []
    for c in chains:
        mu = st.fmean(c)
        d = [x - mu for x in c]
        centred.append(d)
        acov0.append(sum(x * x for x in d) / n)
    means = [st.fmean(c) for c in chains]
    w = st.fmean([a * n / (n - 1) for a in acov0])
    var_plus = (n - 1) / n * w + (st.variance(means) if m > 1 else 0.0)
    if var_plus <= 0:
        return float(m * n)

    def rho(t):
        if t == 0:
            return 1.0
        mean_acov = st.fmean([sum(map(float.__mul__, d[:-t], d[t:])) / n for d in centred])
        return 1 - (w - mean_acov) / var_plus

    tau, prev, t = 0.0, float("inf"), 0
    while t + 1 < n:
        pair = rho(t) + rho(t + 1)
        if pair < 0:
            break
        pair = min(pair, prev)
        tau += pair
        prev = pair
        t += 2
    tau = -1 + 2 * tau
    return min(m * n / tau if tau > 0 else float(m * n), m * n * math.log10(m * n))


def ess_bulk(chains):
    return ess_basic(rank_normalize(split(chains)))


def ess_tail(chains):
    flat = [x for c in chains for x in c]
    out = []
    for p in (0.05, 0.95):
        q = quantile(flat, p)
        out.append(ess_basic(split([[1.0 if x <= q else 0.0 for x in c] for c in chains])))
    return min(out)


def diagnose(chains):
    r, eb, et = rhat_rank(chains), ess_bulk(chains), ess_tail(chains)
    return {"rhat": r, "essCentrale": eb, "essQueues": et, "converge": r < RHAT_MAX and eb >= ESS_MIN and et >= ESS_MIN}


# ---------------------------------------------------------------------------------------------------------------------- M-coût


def cost_chain(obs, prior, seed, iterations, warmup, robust=False, fixed=None):
    """Une chaîne de M-coût : y_{g,t} = μ + a_g + b_t + ε. obs : liste de (g, t, y). robust : résidus de Student (mélange d'échelles).
    fixed : τ_a, τ_b, σ connus (validation 2)."""
    rng = random.Random(seed)
    gs, ts = sorted({o[0] for o in obs}), sorted({o[1] for o in obs})
    gi, ti = {g: i for i, g in enumerate(gs)}, {t: i for i, t in enumerate(ts)}
    y = [o[2] for o in obs]
    go, to = [gi[o[0]] for o in obs], [ti[o[1]] for o in obs]
    n, ng, nt = len(y), len(gs), len(ts)
    by_g = [[i for i in range(n) if go[i] == k] for k in range(ng)]
    by_t = [[i for i in range(n) if to[i] == k] for k in range(nt)]
    spread = max(st.pstdev(y) if n > 1 else 0.1, 0.05)
    mu = st.fmean(y) + rng.gauss(0.0, spread)
    a, b, w = [0.0] * ng, [0.0] * nt, [1.0] * n
    if fixed:
        tau_a, tau_b, sigma = fixed["tau_a"], fixed["tau_b"], fixed["sigma"]
    else:
        tau_a = abs(rng.gauss(0.0, prior["tau_a"])) + 0.01
        tau_b = abs(rng.gauss(0.0, prior["tau_b"])) + 0.01
        sigma = spread * (0.5 + rng.random())
    nu = 5.0 + 20.0 * rng.random()
    steps = {k: Step(0.5) for k in ("tau_a", "tau_b", "sigma", "nu")}
    s_mu2 = prior["mu"] ** 2
    out = {k: [] for k in ("mu", "tau_a", "tau_b", "sigma", "nu", "a", "b")}
    for it in range(iterations):
        tuning = it < warmup
        s2 = sigma * sigma
        if robust:
            for i in range(n):
                r = y[i] - mu - a[go[i]] - b[to[i]]
                w[i] = rng.gammavariate((nu + 1) / 2, 2 / (nu + r * r / s2))
        prec = 1 / s_mu2 + sum(w) / s2
        mu = rng.gauss(sum(w[i] * (y[i] - a[go[i]] - b[to[i]]) for i in range(n)) / s2 / prec, 1 / math.sqrt(prec))
        for k in range(ng):
            prec = 1 / tau_a ** 2 + sum(w[i] for i in by_g[k]) / s2
            a[k] = rng.gauss(sum(w[i] * (y[i] - mu - b[to[i]]) for i in by_g[k]) / s2 / prec, 1 / math.sqrt(prec))
        for k in range(nt):
            prec = 1 / tau_b ** 2 + sum(w[i] for i in by_t[k]) / s2
            b[k] = rng.gauss(sum(w[i] * (y[i] - mu - a[go[i]]) for i in by_t[k]) / s2 / prec, 1 / math.sqrt(prec))
        # Translations conjointes : μ + δ et a − δ (puis b − δ) laissent la vraisemblance inchangée ; δ suit sa loi conditionnelle exacte.
        for eff, tau in ((a, tau_a), (b, tau_b)):
            prec = 1 / s_mu2 + len(eff) / tau ** 2
            d = rng.gauss((-mu / s_mu2 + sum(eff) / tau ** 2) / prec, 1 / math.sqrt(prec))
            mu += d
            for k in range(len(eff)):
                eff[k] -= d
        if not fixed:
            sa = sum(x * x for x in a)
            tau_a = math.exp(steps["tau_a"].move(rng, math.log(tau_a), lambda l: -ng * l - sa / (2 * math.exp(2 * l))
                                                 - math.exp(2 * l) / (2 * prior["tau_a"] ** 2) + l, tuning))
            sb = sum(x * x for x in b)
            tau_b = math.exp(steps["tau_b"].move(rng, math.log(tau_b), lambda l: -nt * l - sb / (2 * math.exp(2 * l))
                                                 - math.exp(2 * l) / (2 * prior["tau_b"] ** 2) + l, tuning))
            ss = sum(w[i] * (y[i] - mu - a[go[i]] - b[to[i]]) ** 2 for i in range(n))
            sigma = math.exp(steps["sigma"].move(rng, math.log(sigma), lambda l: -n * l - ss / (2 * math.exp(2 * l))
                                                 - math.exp(2 * l) / (2 * prior["sigma"] ** 2) + l, tuning))
        if robust:
            slw, sw = sum(math.log(x) for x in w), sum(w)

            def lp_nu(l):
                v = math.exp(l)
                return (n * (v / 2 * math.log(v / 2) - math.lgamma(v / 2)) + (v / 2 - 1) * slw - v / 2 * sw
                        + (NU_SHAPE - 1) * l - NU_RATE * v + l)
            nu = math.exp(steps["nu"].move(rng, math.log(nu), lp_nu, tuning))
        if not tuning:
            out["mu"].append(mu)
            out["tau_a"].append(tau_a)
            out["tau_b"].append(tau_b)
            out["sigma"].append(sigma)
            out["nu"].append(nu if robust else None)
            out["a"].append(list(a))
            out["b"].append(list(b))
    out["acceptation"] = {k: s.rate() for k, s in steps.items()}
    out["index"] = (go, to)
    return out


def exact_mu_posterior(obs, prior_sd, tau_a, tau_b, sigma):
    """Loi a posteriori exacte de μ à variances connues : y ~ N(μ1, σ²I + τ_a² Z_a Z_aᵀ + τ_b² Z_b Z_bᵀ), μ ~ N(0, s²)."""
    n = len(obs)
    cov = [[(sigma ** 2 if i == j else 0.0) + (tau_a ** 2 if obs[i][0] == obs[j][0] else 0.0)
            + (tau_b ** 2 if obs[i][1] == obs[j][1] else 0.0) for j in range(n)] for i in range(n)]
    low = [[0.0] * n for _ in range(n)]
    for i in range(n):  # Cholesky
        for j in range(i + 1):
            s = cov[i][j] - sum(low[i][k] * low[j][k] for k in range(j))
            low[i][j] = math.sqrt(s) if i == j else s / low[j][j]

    def solve(v):
        z = [0.0] * n
        for i in range(n):
            z[i] = (v[i] - sum(low[i][k] * z[k] for k in range(i))) / low[i][i]
        x = [0.0] * n
        for i in reversed(range(n)):
            x[i] = (z[i] - sum(low[k][i] * x[k] for k in range(i + 1, n))) / low[i][i]
        return x

    inv_one = solve([1.0] * n)
    prec = 1 / prior_sd ** 2 + sum(inv_one)
    mean = sum(inv_one[i] * obs[i][2] for i in range(n)) / prec
    return mean, 1 / math.sqrt(prec)


# ---------------------------------------------------------------------------------------------------------------------- M-gain


def nb_concept(m, s, lam, r):
    """Part de la log-vraisemblance binomiale négative d'un concept qui dépend de λ : m observations de somme s."""
    return m * r * math.log(r) - (m * r + s) * math.log(r + lam) + (s * math.log(lam) if s else 0.0)


def nb_size_term(hist, r):
    """Part qui ne dépend que de r : Σ_i [lgamma(n_i + r) − lgamma(r)], par l'histogramme des effectifs."""
    return sum(h * (math.lgamma(n + r) - math.lgamma(r)) for n, h in hist.items())


def gain_chain(counts, prior, seed, iterations, warmup):
    """Une chaîne de M-gain : n_{c,g,t} ~ BN(λ_c, φ), log λ_c = η + v_c, v_c ~ N(0, τ_v²) ; κ = 1/φ. counts : liste de (c, n)."""
    rng = random.Random(seed)
    cs = sorted({c for c, _ in counts})
    ci = {c: i for i, c in enumerate(cs)}
    nc = len(cs)
    m, s = [0] * nc, [0] * nc
    hist = {}
    for c, k in counts:
        m[ci[c]] += 1
        s[ci[c]] += k
        hist[k] = hist.get(k, 0) + 1
    mean_all = sum(s) / max(sum(m), 1)
    eta = math.log(mean_all + 0.5) + rng.gauss(0.0, 0.5)
    v = [rng.gauss(0.0, 0.3) for _ in range(nc)]
    tau_v = abs(rng.gauss(0.0, prior["tau_v"])) + 0.1
    kappa = abs(rng.gauss(0.0, prior["kappa"])) + 0.05
    steps = {"eta": Step(0.2), "tau_v": Step(0.5), "kappa": Step(0.3)}
    vsteps = [Step(0.5) for _ in range(nc)]

    def conc(c, lam, r):
        return nb_concept(m[c], s[c], lam, r)

    out = {"eta": [], "tau_v": [], "kappa": [], "lambda": {c: [] for c in cs}}
    se2 = prior["eta"] ** 2
    for it in range(iterations):
        tuning = it < warmup
        r = 1 / kappa
        for c in range(nc):
            v[c] = vsteps[c].move(rng, v[c], lambda x: conc(c, math.exp(eta + x), r) - x * x / (2 * tau_v ** 2), tuning)
        eta = steps["eta"].move(rng, eta, lambda e: sum(conc(c, math.exp(e + v[c]), r) for c in range(nc)) - e * e / (2 * se2), tuning)
        prec = 1 / se2 + nc / tau_v ** 2
        d = rng.gauss((-eta / se2 + sum(v) / tau_v ** 2) / prec, 1 / math.sqrt(prec))
        eta += d
        v = [x - d for x in v]
        sv = sum(x * x for x in v)
        tau_v = math.exp(steps["tau_v"].move(rng, math.log(tau_v), lambda l: -nc * l - sv / (2 * math.exp(2 * l))
                                             - math.exp(2 * l) / (2 * prior["tau_v"] ** 2) + l, tuning))
        lams = [math.exp(eta + x) for x in v]

        def lp_kappa(l):
            k = math.exp(l)
            rr = 1 / k
            return nb_size_term(hist, rr) + sum(conc(c, lams[c], rr) for c in range(nc)) - k * k / (2 * prior["kappa"] ** 2) + l
        kappa = math.exp(steps["kappa"].move(rng, math.log(kappa), lp_kappa, tuning))
        if not tuning:
            out["eta"].append(eta)
            out["tau_v"].append(tau_v)
            out["kappa"].append(kappa)
            for c, lam in zip(cs, lams):
                out["lambda"][c].append(lam)
    out["acceptation"] = {**{k: x.rate() for k, x in steps.items()}, "v_c (moyenne)": st.fmean([x.rate() for x in vsteps])}
    return out


# ---------------------------------------------------------------------------------------------------------------------- ajustement


def run_chains(kind, data, prior, iterations, warmup, **kw):
    fit = cost_chain if kind == "cout" else gain_chain
    return [fit(data, prior, seed, iterations, warmup, **kw) for seed in CHAIN_SEEDS]


def reported(kind, chains):
    """Paramètres rapportés : μ pour M-coût ; η et chaque λ_c pour M-gain."""
    if kind == "cout":
        return {"mu": [c["mu"] for c in chains]}
    out = {"eta": [c["eta"] for c in chains]}
    for k in chains[0]["lambda"]:
        out[f"lambda[{k}]"] = [c["lambda"][k] for c in chains]
    return out


def fit(kind, data, prior, iterations=ITERATIONS, warmup=WARMUP, **kw):
    """Ajuste, contrôle la convergence ; longueur doublée une fois en cas d'échec ; sinon « non convergé »."""
    attempts = []
    for factor in (1, 2):
        chains = run_chains(kind, data, prior, iterations * factor, warmup * factor, **kw)
        diag = {k: diagnose(v) for k, v in reported(kind, chains).items()}
        attempts.append({"iterations": iterations * factor, "rodage": warmup * factor, "converge": all(d["converge"] for d in diag.values())})
        if attempts[-1]["converge"]:
            return {"converge": True, "chains": chains, "diagnostics": diag, "tentatives": attempts}
    return {"converge": False, "chains": chains, "diagnostics": diag, "tentatives": attempts}


def pooled(chains, key):
    return [x for c in chains for x in c[key]]


def summary(draws):
    return {"moyenne": st.fmean(draws), "ecartType": st.stdev(draws), "ic95": [quantile(draws, 0.025), quantile(draws, 0.975)]}


def category(draws, rope=ROPE, prob=PROB):
    n = len(draws)
    p_low = sum(x < -rope for x in draws) / n
    p_eq = sum(abs(x) < rope for x in draws) / n
    p_high = sum(x > rope for x in draws) / n
    if p_low >= prob:
        cat = "plus rapide probable"
    elif p_eq >= prob:
        cat = "équivalence"
    elif p_high >= prob:
        cat = "plus lent probable"
    else:
        cat = "incertain"
    return {"P(mu<-rope)": p_low, "P(|mu|<rope)": p_eq, "P(mu>rope)": p_high, "categorie": cat}


def ppp(observed, replicated):
    """p prédictive médiane : P(T_rep > T_obs) + ½ P(T_rep = T_obs)."""
    above = sum(r > observed for r in replicated)
    ties = sum(r == observed for r in replicated)
    return (above + 0.5 * ties) / len(replicated)


def statistics_of(values):
    return {"moyenne": st.fmean(values), "ecartType": st.pstdev(values), "minimum": min(values), "maximum": max(values)}


def ppc_cost(obs, chains, robust):
    rng = random.Random(PPC_SEED)
    total = len(chains[0]["mu"]) * len(chains)
    picks = [round(k * (total - 1) / (PPC_DRAWS - 1)) for k in range(PPC_DRAWS)]
    go, to = chains[0]["index"]
    obs_stats = statistics_of([o[2] for o in obs])
    reps = {k: [] for k in obs_stats}
    per = len(chains[0]["mu"])
    for p in picks:
        c, i = chains[p // per], p % per
        mu, a, b, sigma, nu = c["mu"][i], c["a"][i], c["b"][i], c["sigma"][i], c["nu"][i]
        y = [mu + a[go[j]] + b[to[j]] + sigma * (student(rng, nu) if robust else rng.gauss(0.0, 1.0)) for j in range(len(obs))]
        for k, v in statistics_of(y).items():
            reps[k].append(v)
    pvals = {k: ppp(obs_stats[k], reps[k]) for k in obs_stats}
    return {"p": pvals, "adequat": all(PPC_LOW <= p <= PPC_HIGH for p in pvals.values())}


def ppc_gain(counts, chains):
    rng = random.Random(PPC_SEED)
    per = len(chains[0]["eta"])
    total = per * len(chains)
    picks = [round(k * (total - 1) / (PPC_DRAWS - 1)) for k in range(PPC_DRAWS)]
    obs_stats = statistics_of([n for _, n in counts])
    reps = {k: [] for k in obs_stats}
    for p in picks:
        c, i = chains[p // per], p % per
        r = 1 / c["kappa"][i]
        y = [negbin(rng, c["lambda"][k][i], r) for k, _ in counts]
        for k, v in statistics_of(y).items():
            reps[k].append(v)
    pvals = {k: ppp(obs_stats[k], reps[k]) for k in obs_stats}
    return {"p": pvals, "adequat": all(PPC_LOW <= p <= PPC_HIGH for p in pvals.values())}


def scaled(prior, factor):
    return {k: v * factor for k, v in prior.items()}


def cost_model(obs, iterations=ITERATIONS, warmup=WARMUP):
    """M-coût, puis l'alternative de Student si la vérification prédictive échoue ; sensibilité sur le modèle retenu."""
    if len(obs) < 2:
        return {"statut": "non exercé", "observations": len(obs)}
    out = {"observations": len(obs)}
    variant = "gaussien"
    f = fit("cout", obs, COST_PRIOR, iterations, warmup)
    out["gaussien"] = {"converge": f["converge"], "diagnostics": f["diagnostics"], "tentatives": f["tentatives"]}
    if not f["converge"]:
        out["statut"] = "non convergé"
        return out
    check = ppc_cost(obs, f["chains"], robust=False)
    out["gaussien"]["predictive"] = check
    if not check["adequat"]:
        variant = "student"
        f = fit("cout", obs, COST_PRIOR, iterations, warmup, robust=True)
        out["student"] = {"converge": f["converge"], "diagnostics": f["diagnostics"], "tentatives": f["tentatives"]}
        if not f["converge"]:
            out["statut"] = "non convergé"
            return out
        out["student"]["predictive"] = ppc_cost(obs, f["chains"], robust=True)
        out["student"]["nu"] = summary(pooled(f["chains"], "nu"))
    mu = pooled(f["chains"], "mu")
    out.update({"statut": "ajusté", "variante": variant, "mu": summary(mu), **category(mu)})
    out["hyperparametres"] = {k: summary(pooled(f["chains"], k)) for k in ("tau_a", "tau_b", "sigma")}
    sens = {}
    for factor in SCALES:
        g = fit("cout", obs, scaled(COST_PRIOR, factor), iterations, warmup, robust=(variant == "student"))
        if g["converge"]:
            m = pooled(g["chains"], "mu")
            sens[str(factor)] = {"mu": summary(m), **category(m), "changeDeCategorie": category(m)["categorie"] != out["categorie"]}
        else:
            sens[str(factor)] = {"statut": "non convergé"}
    out["sensibilite"] = sens
    out["_mu"] = mu
    return out


def gain_model(counts, iterations=ITERATIONS, warmup=WARMUP):
    if not counts or sum(n for _, n in counts) == 0:
        return {"statut": "non exercé", "observations": len(counts), "raison": "aucune réponse gagnée (KI-gain non exercé)"}
    f = fit("gain", counts, GAIN_PRIOR, iterations, warmup)
    out = {"observations": len(counts), "converge": f["converge"], "diagnostics": f["diagnostics"], "tentatives": f["tentatives"]}
    if not f["converge"]:
        out["statut"] = "non convergé"
        return out
    out.update({"statut": "ajusté", "eta": summary(pooled(f["chains"], "eta")), "tau_v": summary(pooled(f["chains"], "tau_v")),
                "kappa": summary(pooled(f["chains"], "kappa")),
                "lambda": {k: summary([x for c in f["chains"] for x in c["lambda"][k]]) for k in f["chains"][0]["lambda"]}})
    out["predictive"] = ppc_gain(counts, f["chains"])
    sens = {}
    for factor in SCALES:
        g = fit("gain", counts, scaled(GAIN_PRIOR, factor), iterations, warmup)
        sens[str(factor)] = ({"eta": summary(pooled(g["chains"], "eta")),
                              "lambda": {k: summary([x for c in g["chains"] for x in c["lambda"][k]]) for k in g["chains"][0]["lambda"]}}
                             if g["converge"] else {"statut": "non convergé"})
    out["sensibilite"] = sens
    return out


def precision(judged, right):
    """π_c ~ Bêta(1, 1), justes ~ binomiale(jugées, π_c) : loi a posteriori Bêta(1 + justes, 1 + jugées − justes), exacte."""
    a, b = 1 + right, 1 + judged - right
    return {"jugees": judged, "justes": right, "loi": f"Beta({a}, {b})", "moyenne": a / (a + b),
            "ic95": [beta_quantile(0.025, a, b), beta_quantile(0.975, a, b)], "statut": "descriptif" if judged else "non exercé"}


def floor_probability(mu0, mu_aa):
    rng = random.Random(FLOOR_SEED)
    other = list(mu_aa)
    rng.shuffle(other)
    k = min(len(mu0), len(other))
    return sum(abs(mu0[i]) > abs(other[i]) for i in range(k)) / k


# ---------------------------------------------------------------------------------------------------------------------- données


def extract(data):
    """B-coût : y_{g,t,o} = log(médiane C2 / médiane C0) (et contre A/A) ; B-gain : réponses gagnées par concept, C2 contre C0 ; mêmes
    exclusions que scripts/g2_inference.py."""
    inf = _module("g2_inference")
    states = inf.state_table(data)
    cost = {}
    for op in OPERATIONS:
        for comp in ("C0", "AA"):
            pairs, logs = inf.log_ratios(data, states, "C2", comp, op)
            cost[(op, comp)] = [(int(p.split("/")[0][1:]), int(p.split("/")[1]), y) for p, y in zip(pairs, logs)]
    rows = inf.answers_by_state(data)
    counts, judged, right = [], {k: 0 for k in JUDGED}, {k: 0 for k in JUDGED}
    for g in inf.SEEDS:
        for t in inf.CYCLES:
            key = f"C2/g{g}/{t}"
            if not inf.usable(states, "C0", "C2", g, t) or key not in rows:
                continue
            for concept, c in sorted(rows[key]["concepts"].items()):
                counts.append((concept, c["gagnees"]))
                if concept in JUDGED:
                    judged[concept] += c.get("gagneesJugees", 0)
                    right[concept] += c.get("gagneesJustes", 0)
    return cost, counts, judged, right, inf.exclusions(states)


def analyse(data, iterations=ITERATIONS, warmup=WARMUP):
    cost, counts, judged, right, excluded = extract(data)
    models = {}
    for (op, comp), obs in cost.items():
        models[f"M-cout {op} C2 contre {'C0' if comp == 'C0' else 'A/A'}"] = cost_model(obs, iterations, warmup)
    floors = {}
    for op in OPERATIONS:
        a, b = models[f"M-cout {op} C2 contre C0"], models[f"M-cout {op} C2 contre A/A"]
        floors[op] = floor_probability(a["_mu"], b["_mu"]) if "_mu" in a and "_mu" in b else None
    for m in models.values():
        m.pop("_mu", None)
    return {"M-cout": models, "plancherAA": {"P(|mu0| > |muAA|)": floors}, "M-gain": gain_model(counts, iterations, warmup),
            "precision": {k: precision(judged[k], right[k]) for k in JUDGED}, "exclusions": excluded}


# ---------------------------------------------------------------------------------------------------------------------- validation


def synth_cost(rng, robust=False):
    a = [rng.gauss(0.0, TRUE_COST["tau_a"]) for _ in range(SEEDS)]
    b = [rng.gauss(0.0, TRUE_COST["tau_b"]) for _ in range(CYCLES)]
    noise = (lambda: TRUE_COST["sigma"] * student(rng, TRUE_NU)) if robust else (lambda: rng.gauss(0.0, TRUE_COST["sigma"]))
    return [(g, t, TRUE_COST["mu"] + a[g] + b[t] + noise()) for g in range(SEEDS) for t in range(CYCLES)]


def synth_gain(rng):
    v = [rng.gauss(0.0, TRUE_GAIN["tau_v"]) for _ in range(CONCEPTS)]
    r = 1 / TRUE_GAIN["kappa"]
    return [(f"c{c:02d}", negbin(rng, math.exp(TRUE_GAIN["eta"] + v[c]), r)) for c in range(CONCEPTS) for _ in range(SEEDS * CYCLES)]


def recovery_verdict(rows, min_cover=SYNTH_MIN_COVER):
    """Validation 1 : l'intervalle à 95 % contient la vraie valeur pour au moins min_cover jeux, et l'erreur absolue moyenne de la
    moyenne a posteriori est plus petite que l'écart type a posteriori moyen."""
    cover = sum(r["couvre"] for r in rows)
    err, sd = st.fmean([r["erreur"] for r in rows]), st.fmean([r["ecartType"] for r in rows])
    return {"couverture": cover, "erreurMoyenne": err, "ecartTypeMoyen": sd, "reussi": cover >= min_cover and err < sd}


def validate(iterations=ITERATIONS, warmup=WARMUP, datasets=SYNTH_DATASETS, min_cover=SYNTH_MIN_COVER):
    out = {"parametresVrais": {"M-cout": TRUE_COST, "nu": TRUE_NU, "M-gain": TRUE_GAIN}, "grainesDesJeux": SYNTH_SEEDS,
           "jeux": datasets, "seuilCouverture": min_cover, "iterations": iterations, "rodage": warmup}
    for model in ("M-cout", "M-cout-student", "M-gain"):
        rows = []
        for k in range(datasets):
            rng = random.Random(SYNTH_SEEDS[model] + k)
            if model == "M-gain":
                data, truth = synth_gain(rng), TRUE_GAIN["eta"]
                chains = run_chains("gain", data, GAIN_PRIOR, iterations, warmup)
                draws, chains_of = pooled(chains, "eta"), [c["eta"] for c in chains]
            else:
                data, truth = synth_cost(rng, robust=(model == "M-cout-student")), TRUE_COST["mu"]
                chains = run_chains("cout", data, COST_PRIOR, iterations, warmup, robust=(model == "M-cout-student"))
                draws, chains_of = pooled(chains, "mu"), [c["mu"] for c in chains]
            s = summary(draws)
            rows.append({"jeu": k, "moyenne": s["moyenne"], "ecartType": s["ecartType"], "ic95": s["ic95"],
                         "couvre": s["ic95"][0] <= truth <= s["ic95"][1], "erreur": abs(s["moyenne"] - truth),
                         "rhat": rhat_rank(chains_of)})
        out[model] = {**recovery_verdict(rows, min_cover), "jeuxDetail": rows}
    rng = random.Random(SYNTH_SEEDS["analytique"])
    data = synth_cost(rng)
    mean, sd = exact_mu_posterior(data, COST_PRIOR["mu"], TRUE_COST["tau_a"], TRUE_COST["tau_b"], TRUE_COST["sigma"])
    chains = run_chains("cout", data, COST_PRIOR, iterations, warmup, fixed=TRUE_COST)
    s = summary(pooled(chains, "mu"))
    out["analytique"] = {"modele": "M-cout à variances connues (D5-46, au lieu de M-qual)", "exacte": {"moyenne": mean, "ecartType": sd},
                         "echantillonneur": {"moyenne": s["moyenne"], "ecartType": s["ecartType"]},
                         "ecartMoyenRelatif": abs(s["moyenne"] - mean) / sd, "ecartEcartTypeRelatif": abs(s["ecartType"] - sd) / sd,
                         "tolerance": ANALYTIC_TOL}
    out["analytique"]["reussi"] = (out["analytique"]["ecartMoyenRelatif"] < ANALYTIC_TOL
                                   and out["analytique"]["ecartEcartTypeRelatif"] < ANALYTIC_TOL)
    out["reussie"] = all(out[m]["reussi"] for m in ("M-cout", "M-cout-student", "M-gain", "analytique"))
    out["complete"] = (iterations, warmup, datasets, min_cover) == (ITERATIONS, WARMUP, SYNTH_DATASETS, SYNTH_MIN_COVER)
    return out


# ---------------------------------------------------------------------------------------------------------------------- sortie


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def git(root, *args):
    return subprocess.run(["git", "-C", str(root), *args], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout.strip()


def metadata(root, sources):
    return {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": git(root, "rev-parse", "HEAD"),
            "arbreModifie": bool(git(root, "status", "--porcelain", "--", ".", ":(exclude)results")), "python": sys.version.split()[0],
            "script": {"chemin": "scripts/g2_bayes.py", "sha256": sha256(pathlib.Path(__file__))},
            "sources": {str(p): sha256(p) for p in sources},
            "reglages": {"grainesDesChaines": CHAIN_SEEDS, "iterations": ITERATIONS, "rodage": WARMUP, "rhatMax": RHAT_MAX,
                         "essMin": ESS_MIN, "grainePredictive": PPC_SEED, "grainePlancher": FLOOR_SEED, "replications": PPC_DRAWS,
                         "echelles": SCALES, "seuilProbabilite": PROB, "zoneCout": "log 1,05",
                         "aPriori": {"M-cout": COST_PRIOR, "M-gain": GAIN_PRIOR, "nu": f"Gamma({NU_SHAPE}, {NU_RATE})"}},
            "criteres": "docs/G2-criteres-bayes.md (gelés le 07/11/2026) ; périmètre B-coût et B-gain (registre, ligne 130 ; D5-46)"}


def write_csv(path, models):
    with open(path, "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(["modele", "statut", "variante", "moyenneMu", "ic2.5", "ic97.5", "P(mu<-rope)", "P(|mu|<rope)", "P(mu>rope)", "categorie"])
        for name, m in models.items():
            mu = m.get("mu", {})
            w.writerow([name, m.get("statut"), m.get("variante"), mu.get("moyenne"), (mu.get("ic95") or [None, None])[0],
                        (mu.get("ic95") or [None, None])[1], m.get("P(mu<-rope)"), m.get("P(|mu|<rope)"), m.get("P(mu>rope)"),
                        m.get("categorie")])


def lock_allows(tool, holder):
    """Machine libre, ou tenue par le détenteur nommé (--par), en créneau ou en campagne (charte, règle R4 : MCMC complète = Python
    lourd)."""
    tool = pathlib.Path(tool)
    if not tool.exists():
        return False
    p = subprocess.run([sys.executable, "-I", "-X", "utf8", str(tool), "etat", "--json"], capture_output=True, text=True, encoding="utf-8",
                       errors="replace")
    try:
        state = json.loads(p.stdout)
    except json.JSONDecodeError:
        return False
    lock = state.get("verrou") or {}
    return state.get("etat") == "libre" or (state.get("etat") == "tenu" and bool(holder) and lock.get("par") == holder
                                             and lock.get("phase") in ("creneau", "campagne"))


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    if len(argv) < 2 or argv[1] not in ("valider", "analyser"):
        print(__doc__)
        return 64
    mode, args = argv[1], argv[2:]
    root = pathlib.Path(option(args, "--racine", ROOT))
    if not lock_allows(option(args, "--verrou", HERE / "g2_verrou.py"), option(args, "--par", "")):
        raise SystemExit("verrou : la machine doit être libre, ou tenue par l'atelier (--par) en créneau")
    if mode == "valider":
        result = validate()
        target = pathlib.Path(option(args, "--sortie", root / "results/G2/E2G2v2-bayes-validation.json"))
        out = {**metadata(root, []), "mode": mode, **result}
        print(f"validation {'réussie' if result['reussie'] else 'ÉCHOUÉE'} : "
              + ", ".join(f"{m} {result[m]['reussi']}" for m in ("M-cout", "M-cout-student", "M-gain", "analytique")))
    else:
        source = pathlib.Path(option(args, "--entree", root / "results/G2/E2G2v2-inference.json"))
        vpath = pathlib.Path(option(args, "--validation", root / "results/G2/E2G2v2-bayes-validation.json"))
        target = pathlib.Path(option(args, "--sortie", root / "results/G2/E2G2v2-bayes.json"))
        validation = json.loads(vpath.read_text(encoding="utf-8")) if vpath.exists() else {}
        if not (validation.get("reussie") and validation.get("complete")):
            result = {"statut": "non faite", "raison": "validation synthétique complète absente ou échouée (section 4, point 3)"}
            sources = [source] + ([vpath] if vpath.exists() else [])
        else:
            result = {"statut": "faite", **analyse(json.loads(source.read_text(encoding="utf-8")))}
            sources = [source, vpath]
            write_csv(target.with_suffix(".csv"), result["M-cout"])
        out = {**metadata(root, sources), "mode": mode, **result}
        print(f"analyse {result['statut']}")
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"écrit : {target}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
