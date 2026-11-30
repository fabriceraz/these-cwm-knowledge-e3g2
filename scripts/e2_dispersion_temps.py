"""E2.4, lecture de K-temps (écart D2-22) : dispersion des temps de W entre états physiquement identiques.

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e2_dispersion_temps.py

Descriptif, hors protocole (docs/E2-criteres.md n'est pas modifié) : ne relance rien, relit les passages de W d'E2.4
et d'E2.5 (results/E2/<exp>/W/*.json) et écrit results/E2/E2.4-dispersion-temps.{json,csv} :
  - structures SQL appliquées pendant les mesures (I2 ; 0 partout : C0 et C2 interrogent la même base) ;
  - par graine et par cycle évalué 3 et 4 : ordre de mesure de C0 et C2, rapport C2/C0 de la durée totale de W et de
    la médiane des rapports par requête, identité des réponses ;
  - témoin A/A tiré des données : C0 ne dépend pas de la graine (pas de réinjection), ses 10 mesures sont 10 répliques
    du même état ; rapport médian par requête entre deux moitiés des graines (0-4 contre 5-9, paires contre impaires),
    calculé comme r_q de K-temps ;
  - durée d'un passage de W par expérience, condition et cycle évalué (comparabilité des temps d'E2.5).
"""
import csv
import datetime
import json
import math
import pathlib
import statistics as st
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
E2 = ROOT / "results" / "E2"


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def load(p):
    return json.loads(p.read_text(encoding="utf-8"))


def passages(exp):
    out = {}
    for f in sorted((E2 / exp / "W").glob("*.json")):
        d = load(f)
        c = d["metadata"]["configuration"]
        out[(c["condition"], c["seed"], c["evaluatedCycle"])] = d
    return out


def total_s(d):
    return sum(q["medianMs"] for q in d["queries"].values()) / 1000


def median_ratio(per_query_a, per_query_b):
    """exp(médiane des log(b_q / a_q)) sur les requêtes communes, comme r_q de K-temps."""
    return math.exp(st.median(math.log(per_query_b[q] / per_query_a[q]) for q in per_query_a))


def per_query_median(ds):
    """Médiane, sur des passages, des médianes par requête (médiane C0 de K-temps)."""
    return {q: st.median(d["queries"][q]["medianMs"] for d in ds) for q in ds[0]["queries"]}


w24 = passages("E2.4")
w25 = passages("E2.5")
applied = {exp: sum(len(d["applied"]) for d in w.values()) for exp, w in [("E2.4", w24), ("E2.5", w25)]}

paired = []
for e in (3, 4):
    for g in range(10):
        a, b = w24[("C0", g, e)], w24[("C2", g, e)]
        paired.append({
            "evaluatedCycle": e, "seed": g,
            "c2MeasuredAfterC0": b["metadata"]["date"] > a["metadata"]["date"],
            "totalC0s": total_s(a), "totalC2s": total_s(b), "ratioTotal": total_s(b) / total_s(a),
            "medianQueryRatio": median_ratio({q: a["queries"][q]["medianMs"] for q in a["queries"]},
                                             {q: b["queries"][q]["medianMs"] for q in b["queries"]}),
            "identicalAnswers": all(a["queries"][q]["answerSha256"] == b["queries"][q]["answerSha256"] for q in a["queries"]),
        })

aa = {}
for e in (3, 4):
    c0 = [w24[("C0", g, e)] for g in range(10)]
    hashes = {tuple(d["queries"][q]["answerSha256"] for q in sorted(d["queries"])) for d in c0}
    totals = [total_s(d) for d in c0]
    splits = {}
    for name, x, y in [("graines 5-9 / 0-4", range(0, 5), range(5, 10)), ("impaires / paires", range(0, 10, 2), range(1, 10, 2))]:
        splits[name] = median_ratio(per_query_median([c0[g] for g in x]), per_query_median([c0[g] for g in y]))
    aa[f"e{e}"] = {
        "c0IdenticalAnswersAcrossSeeds": len(hashes) == 1,
        "c0TotalSecondsMin": min(totals), "c0TotalSecondsMedian": st.median(totals), "c0TotalSecondsMax": max(totals),
        "c0TotalCoefficientOfVariation": st.stdev(totals) / st.mean(totals),
        "aaMedianQueryRatio": splits,
    }

durations = []
for exp, w in [("E2.4", w24), ("E2.5", w25)]:
    keys = sorted({(c, e) for c, _, e in w})
    for c, e in keys:
        ds = [d for (cc, _, ee), d in w.items() if cc == c and ee == e]
        tot = [total_s(d) for d in ds]
        durations.append({"experiment": exp, "condition": c, "evaluatedCycle": e, "passages": len(ds),
                          "runsPerQuery": ds[0]["metadata"]["configuration"]["runs"],
                          "totalSecondsMin": min(tot), "totalSecondsMedian": st.median(tot), "totalSecondsMax": max(tot)})

principale = load(E2 / "E2.4-principale.json")
out = {
    "metadata": {
        "experiment": "E2.4/dispersion-temps",
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "gitCommit": git("rev-parse", "HEAD"),
        "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated")),
        "configuration": {"note": "descriptif, hors protocole : lecture de K-temps (D2-22) ; aucun critère modifié",
                          "rawCommits": sorted({d["metadata"]["gitCommit"] for d in list(w24.values()) + list(w25.values())})},
    },
    "kTemps": {e: {k: v for k, v in principale["criteria"]["K-temps"]["byEvaluatedCycle"][e].items() if k != "queries"}
               for e in ("e3", "e4")},
    "appliedSqlStructures": applied,
    "pairedBySeed": paired,
    "aaFromC0Replicates": aa,
    "passageDurations": durations,
}
(E2 / "E2.4-dispersion-temps.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
with open(E2 / "E2.4-dispersion-temps.csv", "w", newline="", encoding="utf-8") as f:
    wr = csv.writer(f)
    wr.writerow(["cycle_evalue", "graine", "C2_mesure_apres_C0", "total_C0_s", "total_C2_s", "rapport_total",
                 "rapport_median_requetes", "reponses_identiques"])
    for p in paired:
        wr.writerow([p["evaluatedCycle"], p["seed"], p["c2MeasuredAfterC0"], f"{p['totalC0s']:.1f}", f"{p['totalC2s']:.1f}",
                     f"{p['ratioTotal']:.4f}", f"{p['medianQueryRatio']:.4f}", p["identicalAnswers"]])
print(json.dumps({"appliedSqlStructures": applied, "aaFromC0Replicates": aa}, ensure_ascii=False, indent=1))
