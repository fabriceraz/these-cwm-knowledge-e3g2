"""Phase 0 d'E3 : synthèse de l'essai à blanc (results/E3/E3-phase0.json).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_phase0_analyse.py

Calcule, sans rien mesurer de nouveau :
- le coût de chaque stratégie par cycle (apprentissage + traitement de ses candidats par la réinjection) ;
- le coût proxy retenu (décision de l'auteur du 01/11/2026, D3-9) : le nombre d'appels au raisonneur, dont la moyenne
  sur les cycles où la stratégie produit des candidats est le coût a priori (D3-6, décision du 01/11/2026 ; le kit
  prévoyait le cycle 1 seul, où s1, s4 et s6 ne produisent rien) ; médianes rapportées pour information ;
- le budget B (75 % de la somme des coûts a priori, D3-8, exprimé en appels, D3-9 ; défaut du catalogue : 40 %), le
  nombre de stratégies qu'il admet et les comparateurs M1, M1-ind, F qu'il contient ; le même calcul en secondes, pour
  information ;
- l'accord du proxy avec la durée mesurée : moindres carrés sur les appels seuls et sur lignes + appels, corrélation de
  Spearman ;
- la durée d'un run et l'ordre de grandeur des campagnes d'E3.3 et d'E3.4 (bornes : run de M0, run réduit au budget) ;
- les alarmes de Page-Hinkley sur les séries du capteur de S0 (décision 11), telles quelles et par position de fenêtre
  (décision de l'auteur du 31/10/2026, D3-7 : écart à la même fenêtre de la présentation précédente).
Sorties : results/E3/E3-phase0-synthese.{json,md}. Ce sont des estimations de dimensionnement, pas des résultats d'E3.
"""
import datetime
import json
import pathlib
import statistics
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
BUDGET_SHARE = 0.75  # décision de l'auteur du 31/10/2026 (D3-8) ; défaut du catalogue : 0,40
# Plan d'E3 (docs/E3-plan-experimentation.md, § 6) : nombre de runs.
RUNS_E33 = 620
RUNS_E34 = 330
# Bases de scénario : S0 et S4 partagent les données d'OULAD ; S1, S2, S3, S5 dépendent de la graine (10 graines).
DATABASES = 1 + 4 * 10
# Comparateurs proposés par le plan (décisions 6 et 6 bis) : M1, M1-ind et la famille F de l'oracle M5.
CONFIGURATIONS = {
    "M1": ["s1a", "s4a", "s6a"], "M1-ind": ["s1a", "s6a"], "F3": ["s1b", "s4a", "s6b"], "F4": ["s3", "s4a", "s6b"],
    "F5": ["s1a", "s3", "s4b"], "F6": ["s1b", "s4b", "s6a"],
}


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def r2(ys, pred):
    mean = statistics.fmean(ys)
    ss_tot = sum((y - mean) ** 2 for y in ys)
    ss_res = sum((y - p) ** 2 for y, p in zip(ys, pred))
    return 1 - ss_res / ss_tot if ss_tot else None


def lstsq1(xs, ys):
    """y ≈ a·x (sans constante)."""
    sxx = sum(x * x for x in xs)
    if sxx == 0:
        return None
    a = sum(x * y for x, y in zip(xs, ys)) / sxx
    return {"secondsPerReasonerCall": a, "r2": r2(ys, [a * x for x in xs]), "n": len(ys)}


def ranks(v):
    """Rangs moyens (ex aequo)."""
    order = sorted(range(len(v)), key=lambda i: v[i])
    out = [0.0] * len(v)
    i = 0
    while i < len(order):
        j = i
        while j + 1 < len(order) and v[order[j + 1]] == v[order[i]]:
            j += 1
        for k in range(i, j + 1):
            out[order[k]] = (i + j) / 2
        i = j + 1
    return out


def lstsq2(xs, ys):
    """y ≈ a·x1 + b·x2 (sans constante), équations normales."""
    s11 = sum(x[0] * x[0] for x in xs)
    s22 = sum(x[1] * x[1] for x in xs)
    s12 = sum(x[0] * x[1] for x in xs)
    s1y = sum(x[0] * y for x, y in zip(xs, ys))
    s2y = sum(x[1] * y for x, y in zip(xs, ys))
    det = s11 * s22 - s12 * s12
    if det == 0:
        return None
    a = (s1y * s22 - s2y * s12) / det
    b = (s2y * s11 - s1y * s12) / det
    pred = [a * x[0] + b * x[1] for x in xs]
    return {"secondsPerRow": a, "secondsPerReasonerCall": b, "r2": r2(ys, pred), "n": len(ys)}


WINDOWS = 4


def page_hinkley(xs, zeta, lam):
    """Cycles (rang dans xs, à partir de 0) où le test bilatéral déclenche, avec remise à zéro (E3 PageHinkley, simuler.py)."""
    seen, mp, mm, minp, minm, alarms = [], 0.0, 0.0, 0.0, 0.0, []
    for k, x in enumerate(xs):
        seen.append(x)
        mean = statistics.fmean(seen)
        mp += x - mean - zeta
        mm += mean - x - zeta
        minp, minm = min(minp, mp), min(minm, mm)
        if mp - minp > lam or mm - minm > lam:
            alarms.append(k)
            seen, mp, mm, minp, minm = [], 0.0, 0.0, 0.0, 0.0
    return alarms


def by_window_position(series):
    """Série par position de fenêtre (D3-7) : y_t = x_t − x_{t−4}, définie à partir du cycle 5."""
    return [series[t] - series[t - WINDOWS] for t in range(WINDOWS, len(series))]


def main():
    run = json.loads((E3 / "E3-phase0.json").read_text(encoding="utf-8"))
    cycles = run["cycles"]
    order = run["metadata"]["configuration"]["strategies"]
    per = {s: [] for s in order}
    xs, ys = [], []
    for c in cycles:
        for s in order:
            m = c["strategies"][s]
            total = m["learningSeconds"] + m["reinjectionSeconds"]
            per[s].append({"cycle": c["cycle"], "candidates": m["candidates"], "seconds": total,
                           "learningSeconds": m["learningSeconds"], "reinjectionSeconds": m["reinjectionSeconds"],
                           "rows": m["rowsUsed"], "calls": m["reinjectionReasonerCalls"]})
            if m["candidates"] > 0:
                xs.append((m["rowsUsed"], m["reinjectionReasonerCalls"]))
                ys.append(total)
    apriori = {}
    for s, rows in per.items():
        active = [r for r in rows if r["candidates"] > 0]
        apriori[s] = {
            "cyclesWithCandidates": len(active),
            "medianSeconds": statistics.median(r["seconds"] for r in active) if active else 0.0,
            "cycle1Seconds": rows[0]["seconds"],
            "medianCandidates": statistics.median(r["candidates"] for r in active) if active else 0,
            "medianRows": statistics.median(r["rows"] for r in active) if active else 0,
            "medianReasonerCalls": statistics.median(r["calls"] for r in active) if active else 0,
            "meanReasonerCalls": statistics.fmean(r["calls"] for r in active) if active else 0.0,
            "maxReasonerCalls": max((r["calls"] for r in active), default=0),
            "cycle1ReasonerCalls": rows[0]["calls"],
        }
    def fit(seq, limit):
        """Nombre de stratégies admises par B, dans l'ordre donné (au moins la première, éq. 6.7)."""
        n, acc = 0, 0.0
        for x in seq:
            if acc + x > limit and n > 0:
                break
            acc += x
            n += 1
        return n
    # Coût proxy retenu (D3-9) : appels au raisonneur ; B en appels.
    # Coût a priori = moyenne des appels sur les cycles avec candidats (D3-6).
    total_calls = sum(a["meanReasonerCalls"] for a in apriori.values())
    budget_calls = BUDGET_SHARE * total_calls
    calls_sorted = sorted(a["meanReasonerCalls"] for a in apriori.values())
    # Pour information : le même budget en secondes mesurées.
    total_apriori = sum(a["medianSeconds"] for a in apriori.values())
    budget = BUDGET_SHARE * total_apriori
    costs = sorted(a["medianSeconds"] for a in apriori.values())
    configurations = {}
    for name, members in CONFIGURATIONS.items():
        calls = sum(apriori[m]["meanReasonerCalls"] for m in members)
        cost = sum(apriori[m]["medianSeconds"] for m in members)
        configurations[name] = {"strategies": members, "aprioriReasonerCalls": calls,
                                "withinBudget": calls <= budget_calls, "aprioriSeconds": cost,
                                "withinBudgetSeconds": cost <= budget}
    run_seconds = sum(c["cycleSeconds"] for c in cycles)
    strategy_seconds = sum(sum(r["seconds"] for r in rows) for rows in per.values())
    fixed_seconds = run_seconds - strategy_seconds
    budget_run = fixed_seconds + BUDGET_SHARE * strategy_seconds
    sensor = [c["sensor"]["seconds"] for c in cycles]
    q1 = [c["Q1"]["seconds"] for c in cycles]
    build = run.get("databaseBuildSeconds", 0.0)
    ph = run["pageHinkleyS0"]
    seasonal = {}
    for k, v in ph["series"].items():
        y = by_window_position(v)
        cycles_fired = [i + WINDOWS + 1 for i in page_hinkley(y, ph["zeta"], ph["lambda"])]
        if cycles_fired:
            seasonal[k] = cycles_fired
    out = {
        "metadata": {
            "experiment": "E3/phase-0/synthese",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "source": "results/E3/E3-phase0.json",
            "sourceCommit": run["metadata"]["gitCommit"],
            "note": "estimations de dimensionnement ; aucun verdict d'E3 n'en dépend",
        },
        "cycles": len(cycles),
        "costUnit": "appels au raisonneur (D3-9)",
        "aprioriCost": apriori,
        "aprioriTotalReasonerCalls": total_calls,
        "aprioriTotalSeconds": total_apriori,
        "budget": {"share": BUDGET_SHARE, "reasonerCalls": budget_calls,
                   "strategiesIfCheapestFirst": fit(calls_sorted, budget_calls),
                   "strategiesIfDearestFirst": fit(list(reversed(calls_sorted)), budget_calls),
                   "secondsForInformation": {"seconds": budget, "strategiesIfCheapestFirst": fit(costs, budget),
                                             "strategiesIfDearestFirst": fit(list(reversed(costs)), budget)}},
        "configurations": configurations,
        "proxyAgreement": {"callsOnly": lstsq1([x[1] for x in xs], ys), "rowsAndCalls": lstsq2(xs, ys),
                           "spearmanSecondsCalls": statistics.correlation(ranks(ys), ranks([x[1] for x in xs])),
                           "spearmanSecondsRows": statistics.correlation(ranks(ys), ranks([x[0] for x in xs]))},
        "run": {"seconds": run_seconds, "strategySeconds": strategy_seconds, "fixedSeconds": fixed_seconds,
                "budgetedRunSecondsEstimate": budget_run, "sensorSecondsMedian": statistics.median(sensor),
                "sensorSecondsMax": max(sensor), "q1SecondsMedian": statistics.median(q1),
                "lastCycleActiveAxioms": cycles[-1]["size"]["activeAxioms"],
                "lastCycleObjectsByStatus": cycles[-1]["size"]["objectsByStatus"]},
        "databases": {"buildSeconds": build, "count": DATABASES, "totalHours": DATABASES * build / 3600},
        "campaign": {
            "E33runs": RUNS_E33, "E34runs": RUNS_E34,
            "E33hoursLow": RUNS_E33 * budget_run / 3600, "E33hoursHigh": RUNS_E33 * run_seconds / 3600,
            "E34hoursLow": RUNS_E34 * budget_run / 3600, "E34hoursHigh": RUNS_E34 * run_seconds / 3600,
            "note": f"borne basse : run réduit au budget (part fixe + {BUDGET_SHARE:.0%} du coût des stratégies) ; borne haute : run de M0",
        },
        "pageHinkleyS0": {"zeta": ph["zeta"], "lambda": ph["lambda"], "alarms": ph["alarms"],
                          "seriesWithAlarm": ph["seriesWithAlarm"], "seriesTotal": ph["seriesTotal"],
                          "byWindowPosition": {"definition": "y_t = x_t - x_(t-4), cycles 5 a 16 (D3-7)",
                                               "alarms": seasonal, "seriesWithAlarm": len(seasonal)}},
    }
    (E3 / "E3-phase0-synthese.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")

    md = ["# Essai à blanc d'E3 (phase 0) — synthèse", "",
          f"Généré par `scripts/e3_phase0_analyse.py` à partir de `results/E3/E3-phase0.json` (commit "
          f"`{run['metadata']['gitCommit'][:7]}`, S0, graine {run['metadata']['configuration']['seed']}, {len(cycles)} cycles). "
          "Estimations de dimensionnement : aucun verdict n'en dépend.", "",
          "## Coût par stratégie (apprentissage + traitement par la réinjection), en secondes et en appels au raisonneur", "",
          "| Stratégie | Cycles avec candidats | Secondes (médiane) | Secondes (cycle 1) | Candidats (médiane) | "
          "Lignes (médiane) | Appels (cycle 1) | Appels (médiane) | Appels (moyenne = coût a priori) | Appels (max) |",
          "|---|---|---|---|---|---|---|---|---|---|"]
    for s, a in apriori.items():
        md.append(f"| {s} | {a['cyclesWithCandidates']} | {a['medianSeconds']:.3f} | {a['cycle1Seconds']:.3f} | "
                  f"{a['medianCandidates']} | {a['medianRows']} | {a['cycle1ReasonerCalls']} | {a['medianReasonerCalls']} | "
                  f"{a['meanReasonerCalls']:.1f} | {a['maxReasonerCalls']} |")
    b = out["budget"]
    bs = b["secondsForInformation"]
    md += ["", "## Coût proxy (appels au raisonneur, D3-9) et budget B (D3-8)", "",
           f"Somme des coûts a priori (moyennes, D3-6) : {total_calls:.1f} appels ; B = {BUDGET_SHARE:.0%} : {budget_calls:.1f} appels, soit "
           f"{b['strategiesIfDearestFirst']} à {b['strategiesIfCheapestFirst']} stratégies par cycle. Pour information, en "
           f"secondes : {total_apriori:.2f} s, B = {bs['seconds']:.2f} s ({bs['strategiesIfDearestFirst']} à "
           f"{bs['strategiesIfCheapestFirst']} stratégies).", ""]
    md += ["Comparateurs (plan, décisions 6 et 6 bis) au regard de B :", ""]
    for name, cf in configurations.items():
        md.append(f"- {name} = {{{', '.join(cf['strategies'])}}} : {cf['aprioriReasonerCalls']:.1f} appels, "
                  f"{'dans' if cf['withinBudget'] else 'hors'} budget ({cf['aprioriSeconds']:.2f} s, "
                  f"{'dans' if cf['withinBudgetSeconds'] else 'hors'} budget en secondes)")
    md.append("")
    pa = out["proxyAgreement"]
    if pa["callsOnly"] and pa["rowsAndCalls"]:
        md += [f"Accord du proxy avec la durée mesurée (n = {pa['callsOnly']['n']}) : appels seuls, durée ≈ "
               f"{pa['callsOnly']['secondsPerReasonerCall']:.3f} s × appels (R² = {pa['callsOnly']['r2']:.2f}) ; lignes + "
               f"appels, R² = {pa['rowsAndCalls']['r2']:.2f} ; Spearman durée/appels = {pa['spearmanSecondsCalls']:.2f}, "
               f"durée/lignes = {pa['spearmanSecondsRows']:.2f}.", ""]
    r = out["run"]
    md += ["## Durée d'un run et des campagnes", "",
           f"- Run de M0 (toutes les stratégies) : {r['seconds'] / 60:.1f} min, dont {r['fixedSeconds'] / 60:.1f} min hors "
           f"stratégies (capteur, Q1, chargement) ; run réduit au budget estimé à {r['budgetedRunSecondsEstimate'] / 60:.1f} min.",
           f"- Capteur : médiane {r['sensorSecondsMedian']:.1f} s par cycle (max {r['sensorSecondsMax']:.1f} s) ; "
           f"Q1 : médiane {r['q1SecondsMedian']:.2f} s.",
           f"- O^act au dernier cycle : {r['lastCycleActiveAxioms']} axiomes ; objets : {r['lastCycleObjectsByStatus']}.",
           f"- Construction d'une base de scénario : {build / 60:.1f} min ; {DATABASES} bases : {out['databases']['totalHours']:.1f} h.",
           f"- E3.3 ({RUNS_E33} runs) : {out['campaign']['E33hoursLow']:.0f} à {out['campaign']['E33hoursHigh']:.0f} h ; "
           f"E3.4 ({RUNS_E34} runs) : {out['campaign']['E34hoursLow']:.0f} à {out['campaign']['E34hoursHigh']:.0f} h.", "",
           "## Page-Hinkley sur les séries du capteur de S0 (décision 11)", "",
           f"ζ = {ph['zeta']}, Λ = {ph['lambda']} : {ph['seriesWithAlarm']} série(s) sur {ph['seriesTotal']} déclenchent "
           "sans dérive injectée.", ""]
    for k, v in ph["alarms"].items():
        md.append(f"- `{k}` : alarmes aux cycles {v}")
    md += ["", f"Par position de fenêtre (D3-7 : y_t = x_t − x_(t−4), cycles 5 à 16) : {len(seasonal)} série(s) sur "
           f"{ph['seriesTotal']} déclenchent.", ""]
    for k, v in seasonal.items():
        md.append(f"- `{k}` : alarmes aux cycles {v}")
    md += ["", "Séries (une valeur par cycle) :", ""]
    for k, v in ph["series"].items():
        md.append(f"- `{k}` : " + ", ".join(f"{x:.3f}" for x in v))
    (E3 / "E3-phase0-synthese.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[E3 phase 0] synthèse : run {run_seconds / 60:.1f} min, B = {budget_calls:.1f} appels, "
          f"{ph['seriesWithAlarm']}/{ph['seriesTotal']} séries avec alarme sur S0")


if __name__ == "__main__":
    main()
