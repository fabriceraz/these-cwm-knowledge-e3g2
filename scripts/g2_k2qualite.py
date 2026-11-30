"""K2-qualité d'E2G2 (docs/G2-criteres.md, section 3), avec la procédure de K-qualité d'E2 (docs/E2-criteres.md) :
Δ = moyenne sur les graines de Q6u(C2) − Q6u(C0) ; bootstrap des inscriptions de chaque présentation évaluée, stratifié par module,
10 000 tirages, intervalle percentile, graine maîtresse journalisée ; p bootstrap = proportion des tirages où Δ ≤ 0.
Plancher A/A : même grandeur pour C2 contre A/A. Holm sur {K2-temps 2014B, K2-temps 2014J, K2-qualité} pour E2G2 ; pour les
campagnes v2, K2-qualité est le seul test du verdict (K2-plans est déterministe, docs/G2-criteres-v2.md).
Usage : python -I scripts/g2_k2qualite.py <racine> [tirages] [campagne]. Entrées : results/G2/<campagne>-Q6u-ensembles.json (et, pour
E2G2, results/G2/E2G2-K2temps.json). Sortie : results/G2/<campagne>-K2qualite.json. Sous S2, chaque graine a son jeu de données : les
inscriptions sont rééchantillonnées par jeu, par présentation et par module. Python standard, lancé avec python -I.
"""
import datetime
import hashlib
import json
import pathlib
import random
import subprocess
import sys

ROOT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path.cwd()
DRAWS = int(sys.argv[2]) if len(sys.argv) > 2 else 10_000
CAMPAIGN = sys.argv[3] if len(sys.argv) > 3 else "E2G2"
SEED = 20261107
ALPHA = 0.05


def f1(tp, fp, fn):
    return 0.0 if 2 * tp + fp + fn == 0 else 2 * tp / (2 * tp + fp + fn)


def main():
    src = ROOT / f"results/G2/{CAMPAIGN}-Q6u-ensembles.json"
    raw = src.read_bytes()
    data = json.loads(raw.decode("utf-8"))
    assert data["controlesEnEcart"] == 0, "les ensembles ne redonnent pas Q6a et Q6b"
    # Clés « jeu:cycle » ; l'ancien format d'E2G2 (clé = cycle, un seul jeu) est ramené au jeu 0.
    all_cycles = {(k if ":" in k else "0:" + k): v for k, v in data["cycles"].items()}
    cycles = sorted({int(k.split(":")[1]) for k in all_cycles})
    # Index des inscriptions, par jeu de données, présentation et module.
    index = {}
    strata = {}
    for k, c in sorted(all_cycles.items()):
        dataset = k.split(":")[0]
        for iri, v in c["inscriptions"].items():
            key = (dataset, c["presentation"], iri)
            if key not in index:
                index[key] = len(index)
                strata.setdefault((dataset, c["presentation"], v["module"]), []).append(index[key])
    n = len(index)
    # Par jeu et cycle : indices étiquetés, positifs ; par run et cycle : indices prédits (Q6a ∪ Q6b), prédits positifs.
    per_cycle = {}
    for k, c in all_cycles.items():
        dataset = k.split(":")[0]
        labelled = {iri: index[(dataset, c["presentation"], iri)] for iri in c["inscriptions"]}
        positives = [labelled[i] for i, v in c["inscriptions"].items() if v["verite"]]
        per_cycle[k] = (c["presentation"], labelled, positives, set(c["deduits"]))
    runs = {}
    for r in data["runs"]:
        dataset = str(r.get("donnees", "0"))
        sets = {}
        for t in cycles:
            k = f"{dataset}:{t}"
            p, labelled, positives, deduced = per_cycle[k]
            union = (deduced | set(r["predits"][str(t)])) & labelled.keys()
            idx = [labelled[i] for i in union]
            truth = all_cycles[k]["inscriptions"]
            sets[t] = (k, idx, [labelled[i] for i in union if truth[i]["verite"]])
        runs[(r["condition"], r["seed"])] = sets
    seeds = sorted({g for c, g in runs if c == "C2"})

    def q6u(weights, cond, g):
        total = 0.0
        for t in cycles:
            k, idx, idx_pos = runs[(cond, g)][t]
            positives = per_cycle[k][2]
            pos = sum(weights[i] for i in positives)
            pred = sum(weights[i] for i in idx)
            tp = sum(weights[i] for i in idx_pos)
            total += f1(tp, pred - tp, pos - tp)
        return total / len(cycles)

    def deltas(weights):
        c0 = sum(q6u(weights, "C2", g) - q6u(weights, "C0", g) for g in seeds) / len(seeds)
        aa = sum(q6u(weights, "C2", g) - q6u(weights, "AA", g) for g in seeds) / len(seeds)
        return c0, aa

    ones = [1] * n
    obs = {c: {g: q6u(ones, c, g) for g in seeds} for c in ("C0", "C2", "AA")}
    d_obs, aa_obs = deltas(ones)
    for c in ("C0", "C2", "AA"):
        for r in data["runs"]:
            if r["condition"] == c:
                assert abs(obs[c][r["seed"]] - r["Q6u"]) < 1e-9, (c, r["seed"])
    per_cycle_delta = {}
    for t in cycles:
        vals = []
        for g in seeds:
            out_ = []
            for cond in ("C2", "C0"):
                k, idx, idx_pos = runs[(cond, g)][t]
                pos = len(per_cycle[k][2])
                out_.append(f1(len(idx_pos), len(idx) - len(idx_pos), pos - len(idx_pos)))
            vals.append(out_[0] - out_[1])
        per_cycle_delta[t] = sum(vals) / len(vals)

    rng = random.Random(SEED)
    boot = []
    groups = list(strata.values())
    for b in range(DRAWS):
        w = [0] * n
        for members in groups:
            for i in rng.choices(members, k=len(members)):
                w[i] += 1
        boot.append(deltas(w))
        if (b + 1) % 1000 == 0:
            print(f"[K2-qualité] {b + 1} tirages", flush=True)
    d_boot = sorted(x for x, _ in boot)
    aa_boot = sorted(y for _, y in boot)
    q = lambda s, a: s[min(len(s) - 1, max(0, int(round(a * (len(s) - 1)))))]
    p_boot = sum(1 for x in d_boot if x <= 0) / DRAWS
    p_aa = sum(1 for y in aa_boot if y <= 0) / DRAWS

    if CAMPAIGN == "E2G2":
        k2t = json.loads((ROOT / "results/G2/E2G2-K2temps.json").read_text(encoding="utf-8"))
        family = {"K2-temps 2014B": k2t["presentations"]["2014B"]["C2contreC0"]["wilcoxon"]["pUnilaterale"],
                  "K2-temps 2014J": k2t["presentations"]["2014J"]["C2contreC0"]["wilcoxon"]["pUnilaterale"],
                  "K2-qualité": p_boot}
    else:
        family = {"K2-qualité": p_boot}
    ordered = sorted(family.items(), key=lambda kv: kv[1])
    adjusted, running = {}, 0.0
    for i, (name, p) in enumerate(ordered):
        running = max(running, min(1.0, (len(ordered) - i) * p))
        adjusted[name] = running
    above_floor = d_obs > abs(aa_obs)
    satisfied = d_obs > 0 and q(d_boot, 0.025) > 0 and adjusted["K2-qualité"] < ALPHA and above_floor

    out = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
        "python": sys.version.split()[0],
        "source": {"fichier": str(src.relative_to(ROOT)), "sha256": hashlib.sha256(raw).hexdigest()},
        "procedure": {"tirages": DRAWS, "graineMaitresse": SEED, "strates": len(groups), "inscriptions": n,
                      "cycles": [int(t) for t in cycles], "reference": "docs/E2-criteres.md, K-qualité"},
        "Q6u": {c: {str(g): v for g, v in obs[c].items()} for c in obs},
        "C2contreC0": {"delta": d_obs, "ic95": [q(d_boot, 0.025), q(d_boot, 0.975)], "pBootstrap": p_boot,
                       "deltaParCycle": per_cycle_delta},
        "C2contreAA": {"delta": aa_obs, "ic95": [q(aa_boot, 0.025), q(aa_boot, 0.975)], "pBootstrap": p_aa},
        "auDessusDuPlancherAA": above_floor,
        "gardeNonDegradation": q(d_boot, 0.025) >= -0.01,
        "holm": {"brutes": family, "ajustees": adjusted},
        "satisfait": satisfied,
    }
    (ROOT / f"results/G2/{CAMPAIGN}-K2qualite.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({k: out[k] for k in ("Q6u", "C2contreC0", "C2contreAA", "auDessusDuPlancherAA", "gardeNonDegradation",
                                          "holm", "satisfait")}, ensure_ascii=False, indent=1))


if __name__ == "__main__":
    main()
