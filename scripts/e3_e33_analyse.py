"""E3.3 : analyse de la campagne et verdicts, strictement selon docs/E3-criteres.md (gelé au commit b4db259).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e33_analyse.py [dossier des runs]
(défaut : results/E3/E3.3/runs).

Calcule, par (scénario, graine) et par méthode, Q1 à Q6b ; M5 (configuration de F de Q4 moyen le plus élevé, par
scénario, choisie après coup) et Q7 ; les critères K3-sûreté, K3-stab, K3-valid (Wilcoxon signé unilatéral apparié,
correction de Holm sur {K3-stab, K3-valid} × {M1, M3}, scénarios de dérive S1–S4 regroupés, et plancher A/A),
K3-coût (D3-22), K3-S0 (IC bootstrap à 95 %), K3-cohérence et K3-regret (rapportés) ; le verdict sur H3.
Sorties : results/E3/E3.3-principale.json, results/E3/E3.3-principale.md, results/E3/E3.3-runs.csv.
Aucune dépendance hors bibliothèque standard ; tests calculés ici (approximation normale avec correction de
continuité et des ex aequo pour Wilcoxon ; bootstrap à graine fixe).
"""
import datetime
import json
import math
import pathlib
import random
import statistics
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
SCENARIOS = ["S0", "S1", "S2", "S3", "S4", "S5"]
DRIFT = ["S1", "S2", "S3", "S4"]
F = {"F1": "M1", "F2": "M1ind", "F3": "F3", "F4": "F4", "F5": "F5", "F6": "F6"}
ALPHA = 0.05
CYCLES = 16
BOOT = 10000
BOOT_SEED = 20261101


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def load(runs_dir):
    runs = {}
    for p in sorted(runs_dir.glob("*.json")):
        d = json.loads(p.read_text(encoding="utf-8"))
        md = d["metadata"]["configuration"] if "configuration" in d["metadata"] else d["metadata"]
        key = p.stem
        runs[key] = d
    return runs


def parse(stem):
    parts = stem.split("-")
    s, m, g = parts[0], parts[1], int(parts[2][1:])
    r = int(parts[3][1:]) if len(parts) > 3 else 0
    return s, m, g, r


def indicators(d):
    q = d["summary"]
    newly = sum(len(c["Q1"]["newlyUnsatisfiable"]) for c in d["cycles"])
    consistent = all(c["Q1"]["consistent"] for c in d["cycles"])
    q4t = {int(t): v["value"] for t, v in d["Q4"]["perCycle"].items()}
    return {"Q1": consistent and newly == 0, "Q1newlyUnsat": newly, "Q2": q["Q2"], "Q3": q["Q3jaccard"],
            "Q3demotions": q["Q3demotions"], "Q3flapping": q["Q3flapping"], "Q4": q["Q4"], "Q4evaluated": q["Q4evaluated"],
            "Q4byKind": d["Q4"]["byKind"], "Q4t": q4t, "Q4assertions": q["Q4assertionsPrecision"],
            "Q5calls": d["costs"]["reinjectionReasonerCalls"], "Q5seconds": q["Q5seconds"], "Q6b": q["Q6bMeanF1"],
            "budget": d["metadata"]["configuration"]["budget"] if "configuration" in d["metadata"] else None,
            "detection": d["detection"],
            "selected": {c["cycle"]: c["configuration"]["strategies"] for c in d["cycles"]}}


def wilcoxon_greater(diffs):
    """Wilcoxon signé unilatéral (médiane > 0), approximation normale, ex aequo et correction de continuité."""
    d = [x for x in diffs if x != 0]
    n = len(d)
    if n == 0:
        return {"n": 0, "W+": 0.0, "p": 1.0}
    order = sorted(range(n), key=lambda i: abs(d[i]))
    ranks = [0.0] * n
    i = 0
    ties = 0.0
    while i < n:
        j = i
        while j + 1 < n and abs(d[order[j + 1]]) == abs(d[order[i]]):
            j += 1
        r = (i + j) / 2 + 1
        for k in range(i, j + 1):
            ranks[order[k]] = r
        c = j - i + 1
        ties += c ** 3 - c
        i = j + 1
    wplus = sum(r for r, x in zip(ranks, d) if x > 0)
    mean = n * (n + 1) / 4
    var = n * (n + 1) * (2 * n + 1) / 24 - ties / 48
    if var <= 0:
        return {"n": n, "W+": wplus, "p": 1.0}
    z = (wplus - mean - 0.5) / math.sqrt(var)
    p = 0.5 * math.erfc(z / math.sqrt(2))
    return {"n": n, "W+": wplus, "z": z, "p": p}


def holm(pvalues):
    items = sorted(pvalues.items(), key=lambda kv: kv[1])
    m = len(items)
    adj = {}
    running = 0.0
    for i, (k, p) in enumerate(items):
        running = max(running, min(1.0, (m - i) * p))
        adj[k] = running
    return adj


def bootstrap_lower(diffs, seed=BOOT_SEED):
    rnd = random.Random(seed)
    n = len(diffs)
    means = sorted(statistics.fmean(rnd.choice(diffs) for _ in range(n)) for _ in range(BOOT))
    return means[int(0.025 * BOOT)], means[int(0.975 * BOOT) - 1]


def main():
    runs_dir = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else E3 / "E3.3" / "runs"
    raw = load(runs_dir)
    data = {}
    for stem, d in raw.items():
        s, m, g, r = parse(stem)
        data[(s, m, g, r)] = indicators(d)
    seeds = sorted({g for (_, _, g, _) in data})
    methods = sorted({m for (_, m, _, _) in data})

    def get(s, m, g, r=0):
        return data.get((s, m, g, r))

    # M5 : configuration de F de Q4 moyen le plus élevé, par scénario (après coup).
    m5 = {}
    for s in SCENARIOS:
        best, best_q = None, -1.0
        for fid, run_m in F.items():
            vals = [get(s, run_m, g)["Q4"] for g in seeds if get(s, run_m, g) and get(s, run_m, g)["Q4"] is not None]
            if len(vals) == len(seeds) and statistics.fmean(vals) > best_q:
                best, best_q = fid, statistics.fmean(vals)
        m5[s] = {"configuration": best, "method": F.get(best), "meanQ4": best_q if best else None}

    def q7(s, m, g):
        ref = get(s, m5[s]["method"], g) if m5[s]["method"] else None
        x = get(s, m, g)
        if ref is None or x is None:
            return None
        total = 0.0
        for t in range(1, CYCLES + 1):
            a, b = ref["Q4t"].get(t), x["Q4t"].get(t)
            if a is not None and b is not None:
                total += a - b
        return total

    # Plancher A/A (S0) : médiane, sur les graines, des écarts absolus entre répliques.
    def floor(m, key):
        diffs = []
        for g in seeds:
            a, b = get("S0", m, g, 0), get("S0", m, g, 1)
            if a and b and a[key] is not None and b[key] is not None:
                diffs.append(abs(a[key] - b[key]))
        return statistics.median(diffs) if diffs else None

    floors = {k: {"M4": floor("M4", k), "M1": floor("M1", k)} for k in ("Q3", "Q4", "Q5calls")}

    def paired(key, a, b, scenarios):
        out = []
        for s in scenarios:
            for g in seeds:
                x, y = get(s, a, g), get(s, b, g)
                if x and y and x[key] is not None and y[key] is not None:
                    out.append(x[key] - y[key])
        return out

    tests = {}
    pvals = {}
    for crit, key in (("K3-stab", "Q3"), ("K3-valid", "Q4")):
        for comp in ("M1", "M3"):
            diffs = paired(key, "M4", comp, DRIFT)
            w = wilcoxon_greater(diffs)
            med = statistics.median(diffs) if diffs else None
            fl = floors[key]["M4"] if comp == "M3" else max(x for x in (floors[key]["M4"], floors[key]["M1"]) if x is not None) \
                if any(x is not None for x in (floors[key]["M4"], floors[key]["M1"])) else None
            tests[f"{crit}/{comp}"] = {"indicator": key, "pairs": len(diffs), "medianDifference": med,
                                        "meanDifference": statistics.fmean(diffs) if diffs else None,
                                        "wilcoxon": w, "aaFloor": fl}
            pvals[f"{crit}/{comp}"] = w["p"]
    adjusted = holm(pvals)
    for k, t in tests.items():
        t["pHolm"] = adjusted[k]
        t["satisfied"] = (t["medianDifference"] is not None and t["medianDifference"] > 0 and adjusted[k] < ALPHA
                          and t["aaFloor"] is not None and t["medianDifference"] > t["aaFloor"])

    # K3-sûreté : Q1 sur tous les runs.
    unsafe = [f"{s}-{m}-g{g}" + (f"-r{r}" if r else "") for (s, m, g, r), x in data.items() if not x["Q1"]]
    k3_safety = {"runs": len(data), "unsafeRuns": unsafe, "satisfied": not unsafe}

    # K3-coût (D3-22) : coût cumulé de M4 ≤ 1,10 × T·B, sur chaque run de M4.
    cost_rows = []
    for (s, m, g, r), x in data.items():
        if m == "M4" and r == 0:
            limit = 1.10 * CYCLES * x["budget"]
            cost_rows.append({"run": f"{s}-g{g}", "calls": x["Q5calls"], "limit": limit, "ok": x["Q5calls"] <= limit})
    ratios = {}
    for comp in ("M1", "M3"):
        rr = []
        for s in SCENARIOS:
            for g in seeds:
                a, b = get(s, "M4", g), get(s, comp, g)
                if a and b and b["Q5calls"]:
                    rr.append(a["Q5calls"] / b["Q5calls"])
        ratios[comp] = {"median": statistics.median(rr) if rr else None, "min": min(rr) if rr else None,
                        "max": max(rr) if rr else None, "n": len(rr)}
    k3_cost = {"runs": len(cost_rows), "withinLimit": sum(r["ok"] for r in cost_rows),
               "maxCalls": max((r["calls"] for r in cost_rows), default=None),
               "limit": cost_rows[0]["limit"] if cost_rows else None, "ratios": ratios,
               "satisfied": bool(cost_rows) and all(r["ok"] for r in cost_rows)}

    # K3-S0 : Q4 sur S0, M4 − M1, borne basse de l'IC bootstrap à 95 % ≥ −0,02.
    s0 = paired("Q4", "M4", "M1", ["S0"])
    lo, hi = bootstrap_lower(s0) if s0 else (None, None)
    k3_s0 = {"pairs": len(s0), "meanDifference": statistics.fmean(s0) if s0 else None, "ci95": [lo, hi],
             "satisfied": lo is not None and lo >= -0.02}

    # K3-cohérence (Q2) et K3-regret (Q7) : rapportés.
    coherence = {}
    for comp in ("M1", "M3"):
        diffs = paired("Q2", "M4", comp, DRIFT)
        coherence[comp] = {"pairs": len(diffs), "medianDifference": statistics.median(diffs) if diffs else None,
                           "wilcoxon": wilcoxon_greater(diffs)}
    regret = {}
    for m in methods:
        vals = [q7(s, m, g) for s in SCENARIOS for g in seeds if q7(s, m, g) is not None]
        regret[m] = {"n": len(vals), "median": statistics.median(vals) if vals else None,
                     "mean": statistics.fmean(vals) if vals else None}

    # Tableau par méthode et par scénario (médianes sur les graines).
    table = {}
    for s in SCENARIOS:
        for m in methods:
            rows = [get(s, m, g) for g in seeds if get(s, m, g)]
            if not rows:
                continue

            def med(key):
                v = [x[key] for x in rows if x[key] is not None]
                return statistics.median(v) if v else None

            table[f"{s}/{m}"] = {"n": len(rows), "Q2": med("Q2"), "Q3": med("Q3"), "Q4": med("Q4"),
                                 "Q4evaluated": med("Q4evaluated"), "Q5calls": med("Q5calls"), "Q6b": med("Q6b"),
                                 "Q4assertions": med("Q4assertions"), "Q3demotions": med("Q3demotions")}

    # Mécanismes (descriptif) : fréquence d'exécution des stratégies après c* sous M4, M3 et M2, scénarios de dérive.
    mechanisms = {}
    for m in ("M4", "M3", "M2"):
        counts = {}
        total = 0
        for s in DRIFT:
            for g in seeds:
                x = get(s, m, g)
                if not x:
                    continue
                for t, strategies in x["selected"].items():
                    if int(t) >= 9:
                        total += 1
                        for st in strategies:
                            counts[st] = counts.get(st, 0) + 1
        mechanisms[m] = {"cyclesAfterCStar": total,
                         "executionShare": {k: v / total for k, v in sorted(counts.items())} if total else {}}
    kinds = {}
    for m in ("M4", "M1", "M3"):
        agg = {}
        for s in DRIFT:
            for g in seeds:
                x = get(s, m, g)
                if not x:
                    continue
                for k, v in x["Q4byKind"].items():
                    a = agg.setdefault(k, [0, 0])
                    a[0] += v["valid"]
                    a[1] += v["evaluated"]
        kinds[m] = {k: {"valid": v[0], "evaluated": v[1], "share": v[0] / v[1] if v[1] else None} for k, v in agg.items()}

    stab = [tests["K3-stab/M1"]["satisfied"], tests["K3-stab/M3"]["satisfied"]]
    valid = [tests["K3-valid/M1"]["satisfied"], tests["K3-valid/M3"]["satisfied"]]
    if not k3_safety["satisfied"]:
        verdict = "non confirmée"
    elif all(stab) and all(valid) and k3_cost["satisfied"] and k3_s0["satisfied"]:
        verdict = "confirmée"
    elif any(stab) or any(valid):
        verdict = "partiellement confirmée"
    else:
        verdict = "non confirmée"

    complete = len(data) == 620
    out = {
        "metadata": {
            "experiment": "E3.3/principale",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "criteria": "docs/E3-criteres.md (commit b4db259)",
            "runsDirectory": str(runs_dir), "runs": len(data), "expectedRuns": 620, "complete": complete,
            "seeds": seeds, "methods": methods,
            "runCommits": sorted({d["metadata"].get("gitCommit") for d in raw.values()}),
            "runTreesModified": sorted({bool(d["metadata"].get("gitWorkingTreeModified")) for d in raw.values()}),
            "tests": "Wilcoxon signé unilatéral apparié (approximation normale, ex aequo, continuité), Holm sur 4 tests ;"
                     " bootstrap de la moyenne, 10 000 tirages, graine 20261101",
            "aaFloorRule": "médiane sur les graines des écarts absolus entre répliques de S0 ; comparaison à M1 : le plus"
                           " grand des planchers de M4 et de M1",
        },
        "M5": m5,
        "aaFloors": floors,
        "criteria": {"K3-surete": k3_safety, "tests": tests, "K3-cout": k3_cost, "K3-S0": k3_s0,
                     "K3-coherence": coherence, "K3-regret": regret},
        "verdictH3": verdict if complete else f"{verdict} (campagne incomplète : {len(data)}/620 runs, provisoire)",
        "table": table,
        "mechanisms": {"executionAfterCStar": mechanisms, "q4ByKindDriftScenarios": kinds},
    }
    (E3 / "E3.3-principale.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    with open(E3 / "E3.3-runs.csv", "w", encoding="utf-8") as f:
        f.write("scenario,methode,graine,replique,Q1,Q2,Q3,Q4,Q4_evalues,Q5_appels,Q6b,Q7,premiere_alarme\n")
        for (s, m, g, r), x in sorted(data.items()):
            f.write(",".join(str(v) for v in (s, m, g, r, x["Q1"], x["Q2"], x["Q3"], x["Q4"], x["Q4evaluated"],
                                              x["Q5calls"], x["Q6b"], q7(s, m, g) if r == 0 else None,
                                              x["detection"].get("firstAlarmFromCStar"))) + "\n")
    md = [f"# E3.3 — expérience principale (H3)", "",
          f"Généré par `scripts/e3_e33_analyse.py` ; {len(data)} runs sur 620 ; critères : `docs/E3-criteres.md`.", "",
          f"**Verdict H3 : {out['verdictH3']}**", "", "| Critère | Valeur | Satisfait |", "|---|---|---|",
          f"| K3-sûreté | {len(unsafe)} run(s) non sûr(s) sur {len(data)} | {k3_safety['satisfied']} |"]
    for k, t in tests.items():
        md.append(f"| {k} ({t['indicator']}) | médiane des écarts {fmt(t['medianDifference'])}, p Holm {fmt(t['pHolm'])},"
                  f" plancher A/A {fmt(t['aaFloor'])}, {t['pairs']} paires | {t['satisfied']} |")
    md.append(f"| K3-coût | {k3_cost['withinLimit']}/{k3_cost['runs']} runs de M4 ≤ 1,10 × T·B ; M4/M1 médiane "
              f"{fmt(ratios['M1']['median'])}, M4/M3 {fmt(ratios['M3']['median'])} | {k3_cost['satisfied']} |")
    md.append(f"| K3-S0 | écart moyen {fmt(k3_s0['meanDifference'])}, IC 95 % [{fmt(lo)} ; {fmt(hi)}] | {k3_s0['satisfied']} |")
    md += ["", "M5 par scénario : " + ", ".join(f"{s} {v['configuration']} ({fmt(v['meanQ4'])})" for s, v in m5.items()), ""]
    (E3 / "E3.3-principale.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[E3.3] {len(data)}/620 runs ; verdict H3 : {out['verdictH3']}")


def fmt(x):
    return "—" if x is None else f"{x:.3f}" if isinstance(x, float) else str(x)


if __name__ == "__main__":
    main()
