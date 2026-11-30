"""E3.4 : ablations et variantes de M4 (descriptif, docs/E3-protocole.md ; attendus de docs/E3-criteres.md).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e34_analyse.py

Référence : M4 d'E3.3 sur les mêmes scénarios (S0, S2, S4) et les mêmes graines (0 à 4). Pour chaque variante de
config/ablations-e3.json : médianes de Q2, Q3, Q4, Q5 (appels), Q6b ; écart apparié médian à M4 ; exclusions
(couples stratégie × cycle non admissibles), réadmissions, part des cycles où s2 est choisie, taux d'expiration
moyen, rétrogradations, battements, délai de réaction (cycles entre la première alarme à partir de c* et le dernier
choix de s1a ou s6a, censuré s'ils sont encore choisis au dernier cycle). Chaque attendu écrit d'avance est mis en
regard de ce qui est observé, sans seuil ni test.
Sorties : results/E3/E3.4-ablations.json, results/E3/E3.4-ablations.md.
"""
import datetime
import json
import pathlib
import statistics
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
SCENARIOS = ["S0", "S2", "S4"]
SEEDS = [0, 1, 2, 3, 4]
C_STAR = 9
SENSITIVE = {"s1a", "s6a"}

# Attendus écrits avant exécution (docs/E3-criteres.md, « Ablations E3.4 — attendus qualitatifs » ; plan, § 5).
EXPECTED = {
    "Acoh": ("s2 (incohérente) plus souvent choisie", "s2Share", ">"),
    "Awcoh": ("s2 plus souvent choisie (poids seul)", "s2Share", ">"),
    "Aeta": ("l'admissibilité agit peu sur un horizon court : peu d'écart", "Q4", "≈"),
    "Astab": ("plus de battements", "flapping", ">"),
    "Acout": ("choix plus chers", "Q5calls", ">"),
    "Acapt": ("délai de réaction plus long sous S1–S3 (ici S2)", "reaction", ">"),
    "Aregl": ("plus de rétrogradations après c*", "demotions", ">"),
    "Aobs": ("plus d'expirations", "expiration", ">"),
    "VdL": ("délai de réaction plus court", "reaction", "<"),
    "Vcib": ("délai de réaction plus court, exploration moins dispersée", "reaction", "<"),
}


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def indicators(d):
    cycles = d["cycles"]
    scores = [c.get("governance", {}).get("scores", []) for c in cycles]
    exclusions = sum(1 for sc in scores for x in sc if not x["admissible"])
    readmissions = 0
    for i in range(1, len(scores)):
        before = {x["strategy"]: x["admissible"] for x in scores[i - 1]}
        for x in scores[i]:
            if x["admissible"] and before.get(x["strategy"]) is False:
                readmissions += 1
    alarms = [c["cycle"] for c in cycles if c["sensorAlarms"] and c["cycle"] >= C_STAR]
    first = alarms[0] if alarms else None
    reaction, censored = None, None
    if first is not None:
        chosen = [c["cycle"] for c in cycles if c["cycle"] >= first and SENSITIVE & set(c["configuration"]["strategies"])]
        reaction = max(chosen) - first if chosen else 0
        censored = bool(chosen) and max(chosen) == cycles[-1]["cycle"]
    q = d["summary"]
    return {"Q2": q["Q2"], "Q3": q["Q3jaccard"], "Q4": q["Q4"], "Q5calls": d["costs"]["reinjectionReasonerCalls"],
            "Q6b": q["Q6bMeanF1"], "exclusions": exclusions, "readmissions": readmissions,
            "s2Share": sum(1 for c in cycles if "s2" in c["configuration"]["strategies"]) / len(cycles),
            "expiration": statistics.fmean(c["policyIndicators"]["e"] for c in cycles),
            "demotions": q["Q3demotions"], "flapping": q["Q3flapping"], "reaction": reaction, "censored": censored,
            "positions": [c.get("governance", {}).get("position") for c in cycles]}


def load(directory, methods=None):
    out = {}
    for p in sorted(directory.glob("*.json")):
        parts = p.stem.split("-")
        if len(parts) > 3:
            continue
        s, m, g = parts[0], parts[1], int(parts[2][1:])
        if s in SCENARIOS and g in SEEDS and (methods is None or m in methods):
            out[(s, m, g)] = indicators(json.loads(p.read_text(encoding="utf-8")))
    return out


def med(vals):
    vals = [v for v in vals if v is not None]
    return statistics.median(vals) if vals else None


def main():
    variants = json.loads("\n".join(l for l in (ROOT / "config" / "ablations-e3.json").read_text(encoding="utf-8")
                                    .splitlines() if not l.strip().startswith("//")))["variantes"]
    data = load(E3 / "E3.3" / "runs", {"M4"})
    data.update(load(E3 / "E3.4" / "runs"))
    keys = ["Q2", "Q3", "Q4", "Q5calls", "Q6b", "exclusions", "readmissions", "s2Share", "expiration", "demotions",
            "flapping", "reaction"]
    table = {}
    for v in ["M4"] + list(variants):
        row = {"description": "M4 complet (E3.3)" if v == "M4" else variants[v]["description"], "byScenario": {}}
        for s in SCENARIOS:
            runs = [data[(s, v, g)] for g in SEEDS if (s, v, g) in data]
            base = [data[(s, "M4", g)] for g in SEEDS if (s, v, g) in data and (s, "M4", g) in data]
            entry = {"n": len(runs)}
            for k in keys:
                entry[k] = med(r[k] for r in runs)
                if v != "M4" and runs:
                    diffs = [r[k] - b[k] for r, b in zip(runs, base) if r[k] is not None and b[k] is not None]
                    entry[k + "Diff"] = med(diffs)
            entry["reactionCensored"] = sum(1 for r in runs if r["censored"])
            row["byScenario"][s] = entry
        if v in EXPECTED:
            text, key, sign = EXPECTED[v]
            scen = ["S2"] if key == "reaction" else SCENARIOS
            diffs = [row["byScenario"][s].get(key + "Diff") for s in scen]
            diffs = [d for d in diffs if d is not None]
            observed = None if not diffs else ("plus" if med(diffs) > 0 else "moins" if med(diffs) < 0 else "égal")
            row["expected"] = {"text": text, "indicator": key, "direction": sign, "medianDifference": med(diffs),
                               "observed": observed,
                               "matches": None if observed is None else (sign == ">" and observed == "plus")
                               or (sign == "<" and observed == "moins") or (sign == "≈" and observed == "égal")}
        table[v] = row
    n_runs = sum(1 for (s, m, g) in data if m != "M4")
    out = {
        "metadata": {
            "experiment": "E3.4/ablations",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "variantsFile": "config/ablations-e3.json (D3-23)", "reference": "M4 d'E3.3, graines 0 à 4",
            "runs": n_runs, "expectedRuns": 330, "complete": n_runs == 330,
            "note": "descriptif : aucun seuil ni test ; un attendu non observé est un résultat",
        },
        "variants": table,
    }
    (E3 / "E3.4-ablations.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    md = ["# E3.4 — ablations et variantes de M4 (descriptif)", "",
          f"{n_runs} runs sur 330 ; référence : M4 d'E3.3 (S0, S2, S4, graines 0 à 4). Écarts : médianes appariées"
          " variante − M4.", "",
          "| Variante | Q4 (écart S0 / S2 / S4) | Q3 (écart) | Q5 appels (écart) | Exclusions | Réaction S2 (censurés) | Attendu | Observé |",
          "|---|---|---|---|---|---|---|---|"]
    for v, row in table.items():
        b = row["byScenario"]

        def f(k):
            vals = [b[s].get(k + "Diff") if v != "M4" else b[s].get(k) for s in SCENARIOS]
            return " / ".join("—" if x is None else f"{x:+.3f}" if v != "M4" else f"{x:.3f}" for x in vals)

        e = row.get("expected")
        md.append(f"| {v} | {f('Q4')} | {f('Q3')} | {f('Q5calls')} | {b['S2'].get('exclusions')} | "
                  f"{b['S2'].get('reaction')} ({b['S2'].get('reactionCensored')}) | {e['text'] if e else '—'} | "
                  f"{(e['observed'] or '—') + (' (conforme)' if e and e['matches'] else ' (non conforme)' if e and e['matches'] is False else '') if e else '—'} |")
    (E3 / "E3.4-ablations.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[E3.4] {n_runs}/330 runs analysés")


if __name__ == "__main__":
    main()
