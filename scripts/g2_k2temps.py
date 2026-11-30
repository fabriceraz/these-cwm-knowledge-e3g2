"""K2-temps d'E2G2 (docs/G2-criteres.md, section 3) : analyse de results/G2/E2G2-temps.json.

Par présentation p et requête q : médiane C2 = médiane, sur les 5 graines, des médianes par graine ; de même pour C0 et A/A.
r_q = médiane C2 / médiane C0. Test de Wilcoxon signé unilatéral exact (H1 : C2 plus rapide) sur les 22 log r_q.
Plancher A/A : mêmes grandeurs pour C2 contre A/A. Réponses comparées par empreinte. Python standard, lancé avec python -I.
Sortie : results/G2/E2G2-K2temps.json.
"""
import datetime
import hashlib
import json
import math
import pathlib
import statistics
import subprocess
import sys

ROOT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path.cwd()
SRC = ROOT / "results/G2/E2G2-temps.json"
OUT = ROOT / "results/G2/E2G2-K2temps.json"
ALPHA = 0.05
FAMILY = 3  # Holm sur {K2-temps 2014B, K2-temps 2014J, K2-qualité}


def wilcoxon_lower(d):
    """p exacte de P(W+ <= w+ observé) sous H0, rangs moyens pour les ex aequo, différences nulles retirées."""
    d = [x for x in d if x != 0]
    n = len(d)
    order = sorted(range(n), key=lambda i: abs(d[i]))
    ranks = [0.0] * n
    i = 0
    while i < n:
        j = i
        while j + 1 < n and abs(d[order[j + 1]]) == abs(d[order[i]]):
            j += 1
        for k in range(i, j + 1):
            ranks[order[k]] = (i + j) / 2 + 1
        i = j + 1
    doubled = [int(round(2 * r)) for r in ranks]
    w_obs = sum(r for r, x in zip(doubled, d) if x > 0)
    dist = {0: 1}
    for r in doubled:
        nxt = dict(dist)
        for s, c in dist.items():
            nxt[s + r] = nxt.get(s + r, 0) + c
        dist = nxt
    total = 2 ** n
    p = sum(c for s, c in dist.items() if s <= w_obs) / total
    return n, w_obs / 2, p


def summary(logs):
    return {
        "rapportGeometrique": math.exp(statistics.fmean(logs)),
        "rapportMedian": math.exp(statistics.median(logs)),
        "medianeAbsLog": statistics.median(abs(x) for x in logs),
        "requetesPlusRapides": sum(1 for x in logs if x < 0),
        "requetesPlusLentes": sum(1 for x in logs if x > 0),
    }


def main():
    raw = SRC.read_bytes()
    data = json.loads(raw.decode("utf-8"))
    rows = data["mesures"]
    presentations = sorted({r["presentation"] for r in rows})
    queries = sorted({r["query"] for r in rows})
    out = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
        "python": sys.version.split()[0],
        "source": {"fichier": str(SRC.relative_to(ROOT)), "sha256": hashlib.sha256(raw).hexdigest(), "plan": data.get("plan")},
        "requetes": len(queries),
        "presentations": {},
    }
    for p in presentations:
        sub = [r for r in rows if r["presentation"] == p]
        stats = {}
        for r in sub:
            stats.setdefault(r["condition"], {})[r["seed"]] = r["statistics"]
        divergent = [q for q in queries if len({r["sha"] for r in sub if r["query"] == q}) > 1]
        med = {}
        for c in ("C0", "C2", "AA"):
            for q in queries:
                med[(c, q)] = statistics.median(r["medianMs"] for r in sub if r["condition"] == c and r["query"] == q)
        log_c0 = [math.log(med[("C2", q)] / med[("C0", q)]) for q in queries]
        log_aa = [math.log(med[("C2", q)] / med[("AA", q)]) for q in queries]
        n, w, p_raw = wilcoxon_lower(log_c0)
        n_aa, w_aa, p_aa = wilcoxon_lower(log_aa)
        effect = summary(log_c0)
        floor = summary(log_aa)
        lever = any(stats["C2"].values())
        above_floor = effect["rapportGeometrique"] < 1 and abs(statistics.fmean(log_c0)) > abs(statistics.fmean(log_aa))
        if not lever:
            holm = "sans levier"
        elif p_raw * FAMILY < ALPHA:
            holm = "significatif quelle que soit K2-qualité"
        elif p_raw >= ALPHA:
            holm = "non significatif quelle que soit K2-qualité"
        else:
            holm = "dépend de la p de K2-qualité"
        # Descriptif : rapport apparié par graine, sur les graines où C2 applique la statistique.
        with_stat = sorted(g for g, s in stats["C2"].items() if s)
        per_seed = {}
        for g in sorted(stats["C2"]):
            logs = []
            for q in queries:
                a = next(r["medianMs"] for r in sub if r["condition"] == "C2" and r["seed"] == g and r["query"] == q)
                b = next(r["medianMs"] for r in sub if r["condition"] == "C0" and r["seed"] == g and r["query"] == q)
                logs.append(math.log(a / b))
            per_seed[str(g)] = {"statistiqueC2": stats["C2"][g], "rapportGeometrique": math.exp(statistics.fmean(logs))}
        out["presentations"][p] = {
            "statistiqueAppliquee": {c: {str(g): v for g, v in sorted(s.items())} for c, s in sorted(stats.items())},
            "levier": lever,
            "requetesAReponsesDivergentes": divergent,
            "C2contreC0": {**effect, "wilcoxon": {"n": n, "wPlus": w, "pUnilaterale": p_raw}},
            "C2contreAA": {**floor, "wilcoxon": {"n": n_aa, "wPlus": w_aa, "pUnilaterale": p_aa}},
            "auDessusDuPlancherAA": above_floor,
            "holm": holm,
            "parGraine": per_seed,
            "grainesAvecStatistique": with_stat,
            "parRequete": {q: {"C0ms": med[("C0", q)], "C2ms": med[("C2", q)], "AAms": med[("AA", q)],
                               "r": med[("C2", q)] / med[("C0", q)], "rAA": med[("C2", q)] / med[("AA", q)]} for q in queries},
        }
    OUT.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    for p, v in out["presentations"].items():
        e, f = v["C2contreC0"], v["C2contreAA"]
        print(f"{p} levier={v['levier']} divergentes={len(v['requetesAReponsesDivergentes'])} "
              f"r_geo={e['rapportGeometrique']:.4f} r_med={e['rapportMedian']:.4f} rapides={e['requetesPlusRapides']}/22 "
              f"p={e['wilcoxon']['pUnilaterale']:.4g} | AA r_geo={f['rapportGeometrique']:.4f} p={f['wilcoxon']['pUnilaterale']:.4g} "
              f"plancher={v['auDessusDuPlancherAA']} holm={v['holm']}")
        print("   par graine :", {g: (s["statistiqueC2"], round(s["rapportGeometrique"], 4)) for g, s in v["parGraine"].items()})


if __name__ == "__main__":
    main()
