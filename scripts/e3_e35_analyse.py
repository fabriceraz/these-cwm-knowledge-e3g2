"""E3.5 : détection et réaction (docs/E3-protocole.md), sur les runs d'E3.3 (toutes méthodes) et, s'ils existent, sur
les variantes V-δL et V-ciblé d'E3.4.

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e35_analyse.py

- Prop. 6.2 (critère d'E3.5) : pour chaque (scénario, graine), les séries du capteur sont-elles identiques sous toutes
  les méthodes ? (S4 : le capteur est recommencé à c* sous toutes les méthodes, les séries restent comparables.)
- Alarmes (test par position de fenêtre, D3-7, mêmes paramètres pour toutes les méthodes) : première alarme à partir
  de c*, délai de détection, alarmes avant c* (fausses alarmes), alarmes sous S0 (toutes fausses) ; séries en cause.
- Dérive visible ou invisible du capteur ; d_t après c*.
- Délai de réaction (section 6.6.3) : cycles entre la première alarme à partir de c* et le dernier choix d'une stratégie
  sensible aux clics (s1a, s6a) ; « censuré » si elle est encore choisie au dernier cycle.
Sorties : results/E3/E3.5-detection.json, results/E3/E3.5-detection.md.
"""
import datetime
import json
import pathlib
import statistics
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
C_STAR = 9
SENSITIVE = {"s1a", "s6a"}


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def load(dirs):
    runs = {}
    for d in dirs:
        if not d.exists():
            continue
        for p in sorted(d.glob("*.json")):
            parts = p.stem.split("-")
            if len(parts) > 3:
                continue  # répliques A/A : mêmes données, rapportées par E3.3
            runs[(parts[0], parts[1], int(parts[2][1:]))] = json.loads(p.read_text(encoding="utf-8"))
    return runs


def reaction(run, first):
    if first is None:
        return None, None
    chosen = [c["cycle"] for c in run["cycles"] if c["cycle"] >= first
              and SENSITIVE & set(c["configuration"]["strategies"])]
    if not chosen:
        return 0, False
    last = max(chosen)
    return last - first, last == run["cycles"][-1]["cycle"]


def main():
    runs = load([E3 / "E3.3" / "runs", E3 / "E3.4" / "runs"])
    keys = sorted({(s, g) for (s, _, g) in runs})
    identity = {}
    per = []
    for s, g in keys:
        methods = sorted(m for (s2, m, g2) in runs if s2 == s and g2 == g)
        series = {m: [c["sensor"] for c in runs[(s, m, g)]["cycles"]] for m in methods}
        ref = series[methods[0]]
        same = all(series[m] == ref for m in methods)
        identity[f"{s}-g{g}"] = {"methods": len(methods), "identical": same}
        run = runs[(s, methods[0], g)]
        alarms = [c["cycle"] for c in run["cycles"] if c["sensorAlarms"]]
        series_alarms = {}
        for c in run["cycles"]:
            for a in c["sensorAlarms"]:
                series_alarms.setdefault(a, []).append(c["cycle"])
        first = next((t for t in alarms if t >= C_STAR), None)
        row = {"scenario": s, "seed": g, "alarms": alarms, "bySeries": series_alarms,
               "falseAlarmsBeforeCStar": sum(1 for t in alarms if t < C_STAR),
               "firstAlarmFromCStar": first, "detectionDelay": None if first is None else first - C_STAR,
               "reaction": {}, "dAfterCStar": {}}
        for m in methods:
            r, censored = reaction(runs[(s, m, g)], first)
            row["reaction"][m] = {"delay": r, "censored": censored}
            ds = [c["policyIndicators"]["d"] for c in runs[(s, m, g)]["cycles"] if c["cycle"] >= C_STAR]
            row["dAfterCStar"][m] = max(ds) if ds else None
        per.append(row)

    by_scenario = {}
    for s in sorted({r["scenario"] for r in per}):
        rows = [r for r in per if r["scenario"] == s]
        delays = [r["detectionDelay"] for r in rows if r["detectionDelay"] is not None]
        reactions = {}
        for m in ("M4", "VdL", "Vcib", "M3", "M2", "M1"):
            vals = [r["reaction"][m] for r in rows if m in r["reaction"] and r["reaction"][m]["delay"] is not None]
            if vals:
                reactions[m] = {"n": len(vals), "median": statistics.median(v["delay"] for v in vals),
                                "censored": sum(1 for v in vals if v["censored"])}
        by_scenario[s] = {
            "seeds": len(rows),
            "note": "aucune dérive injectée : les alarmes après c* sont fausses" if s == "S0" else None,
            "detected": len(delays),
            "medianDetectionDelay": statistics.median(delays) if delays else None,
            "falseAlarmsBeforeCStar": sum(r["falseAlarmsBeforeCStar"] for r in rows),
            "alarmsAfterCStar": sum(len([t for t in r["alarms"] if t >= C_STAR]) for r in rows),
            "seriesAfterCStar": sorted({k for r in rows for k, v in r["bySeries"].items() if any(t >= C_STAR for t in v)}),
            "maxDAfterCStarM4": max((r["dAfterCStar"].get("M4") or 0) for r in rows),
            "reaction": reactions,
        }
    identical = sum(1 for v in identity.values() if v["identical"])
    out = {
        "metadata": {
            "experiment": "E3.5/detection",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "runs": len(runs), "sources": ["results/E3/E3.3/runs", "results/E3/E3.4/runs"],
            "note": "S0 : toute alarme est fausse ; S5 : l'alarme sur pi:EvaluationEchouee est attendue (D3-5) ; S4 :"
                    " capteur recommencé à c*, test repris à c* + 4 (D3-7)",
        },
        "prop62": {"scenarioSeeds": len(identity), "identical": identical, "detail": identity,
                   "verdict": "conforme" if identical == len(identity) else "en écart"},
        "byScenario": by_scenario,
        "perScenarioSeed": per,
    }
    (E3 / "E3.5-detection.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    md = ["# E3.5 — détection et réaction", "",
          f"Prop. 6.2 : séries du capteur identiques sous toutes les méthodes pour {identical}/{len(identity)}"
          f" (scénario, graine) ; verdict {out['prop62']['verdict']}.", "",
          "| Scénario | Détectée | Délai médian | Fausses alarmes avant c* | Séries en alarme après c* | Réaction médiane M4 (censurés) |",
          "|---|---|---|---|---|---|"]
    for s, v in by_scenario.items():
        r = v["reaction"].get("M4")
        detected = f"aucune dérive : {v['alarmsAfterCStar']} fausse(s) alarme(s) après c*" if s == "S0"             else f"{v['detected']}/{v['seeds']}"
        md.append(f"| {s} | {detected} | {v['medianDetectionDelay'] if s != 'S0' else '—'} | {v['falseAlarmsBeforeCStar']} | "
                  f"{', '.join(v['seriesAfterCStar'])} | {r['median'] if r else '—'} ({r['censored'] if r else '—'}) |")
    (E3 / "E3.5-detection.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[E3.5] prop. 6.2 : {identical}/{len(identity)} identiques ; " + "; ".join(
        f"{s} détectée {v['detected']}/{v['seeds']}" for s, v in by_scenario.items()))


if __name__ == "__main__":
    main()
