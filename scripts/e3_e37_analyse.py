"""E3.7 : coût du méta-niveau (prop. 6.8 ; critère de docs/E3-criteres.md : 0 appel au raisonneur hors réinjection et
capteur ; bornes respectées).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e37_analyse.py

- Runs instrumentés (results/E3/E3.7/runs : M4 sur S0, S2, S4, graine 0) : par cycle et par étape de l'algorithme 2,
  appels au raisonneur (stratégies, réinjection, capteur, décision) et durées. Bornes de la prop. 6.8 :
  réinjection ≤ 3(n_t + |Q_t|) tests et ϱ_t justifications, où n_t = candidats du cycle, Q_t = quarantaine au début du
  cycle ; un test fait deux appels (double oracle HermiT + Openllet), une justification des appels HermiT seuls,
  comptés à part ; capteur = une réalisation par cycle ; aucun autre appel. Les runs instrumentés sont comparés aux
  runs d'E3.3 de même nom (décisions et indicateurs identiques attendus).
- Campagne (E3.3 et E3.4) : durées cumulées par étape, part de la gouvernance, réalisations du capteur par cycle.
Sorties : results/E3/E3.7-cout.json, results/E3/E3.7-cout.md.
"""
import datetime
import json
import pathlib
import statistics
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def read(p):
    return json.loads(pathlib.Path(p).read_text(encoding="utf-8"))


def quantiles(vals):
    vals = sorted(v for v in vals if v is not None)
    if not vals:
        return None
    q = statistics.quantiles(vals, n=4) if len(vals) > 1 else [vals[0]] * 3
    return {"median": statistics.median(vals), "q1": q[0], "q3": q[2], "max": vals[-1], "n": len(vals)}


def comparable(run):
    """Décisions et indicateurs d'un run, sans durées."""
    out = []
    for c in run["cycles"]:
        g = c.get("governance", {})
        out.append([c["configuration"], {k: g.get(k) for k in ("next", "position", "nextPosition", "rule", "gamma", "alarm",
                                                              "scores", "evaluations")},
                    c["reinjection"], c["sensor"], c["sensorAlarms"], c["policyIndicators"], c["size"]])
    s = run["summary"]
    return out, {k: s.get(k) for k in ("Q2", "Q3jaccard", "Q4", "Q5reasonerCalls", "Q6bMeanF1")}


def main():
    inst = sorted((E3 / "E3.7" / "runs").glob("*.json")) if (E3 / "E3.7" / "runs").exists() else []
    per_cycle, violations, identical = [], [], {}
    for p in inst:
        d = read(p)
        ref = E3 / "E3.3" / "runs" / p.name
        identical[p.stem] = ref.exists() and comparable(read(ref)) == comparable(d)
        for c in d["cycles"]:
            e = c["e37"]
            tests = (e["reinjectionCalls"] - e["justificationCalls"]) / 2
            bound = 3 * (e["candidates"] + e["quarantineBefore"])
            attributed = sum(v["reasonerCalls"] for v in c["strategies"].values()) + e["unattributedReinjectionCalls"]
            row = {"run": p.stem, "cycle": c["cycle"], "candidates": e["candidates"], "quarantineBefore": e["quarantineBefore"],
                   "tests": tests, "testBound": bound, "justifications": e["justifications"],
                   "justificationCalls": e["justificationCalls"], "reinjectionCalls": e["reinjectionCalls"],
                   "attributedCalls": attributed, "maintenanceCalls": e["reinjectionCalls"] - attributed, "strategyCalls": e["strategyCalls"], "sensorRealizations": e["sensorRealizations"],
                   "sensorOracleCalls": e["sensorOracleCalls"], "governanceCalls": e["governanceCalls"],
                   "reinjectionSeconds": e["reinjectionSeconds"], "sensorSeconds": e["sensorSeconds"],
                   "governanceSeconds": e["governanceSeconds"],
                   "learningCpuSeconds": sum(v["learningCpuSeconds"] for v in c["strategies"].values())}
            checks = {"0 appel des stratégies": row["strategyCalls"] == 0,
                      "0 appel de la décision": row["governanceCalls"] == 0,
                      "capteur : 1 réalisation, 0 appel à l'oracle": row["sensorRealizations"] == 1 and row["sensorOracleCalls"] == 0,
                      "tests ≤ 3(n_t + |Q_t|)": tests <= bound,
                      "appels pairs hors justification (double oracle)": (e["reinjectionCalls"] - e["justificationCalls"]) % 2 == 0,
                      "appels attribués aux stratégies exécutées ≤ appels de la réinjection": attributed <= e["reinjectionCalls"]}
            row["checks"] = checks
            violations += [f"{p.stem} cycle {c['cycle']} : {k}" for k, ok in checks.items() if not ok]
            per_cycle.append(row)

    campaign = {"governanceSeconds": [], "sensorSeconds": [], "reinjectionSeconds": [], "learningCpuSeconds": [],
                "governanceShare": [], "sensorRealizationsPerCycle": [], "reinjectionCalls": []}
    for directory in (E3 / "E3.3" / "runs", E3 / "E3.4" / "runs"):
        for p in sorted(directory.glob("*.json")):
            d = read(p)
            k, n = d["costs"], len(d["cycles"])
            governed = "governance" in d["cycles"][0]
            if governed:
                campaign["governanceSeconds"].append(k["governanceSeconds"] / n)
            campaign["sensorSeconds"].append(k["sensorSeconds"] / n)
            campaign["reinjectionSeconds"].append(k["reinjectionSeconds"] / n)
            campaign["learningCpuSeconds"].append(k["learningCpuSeconds"] / n)
            campaign["governanceShare"].append(d["summary"]["Q5governanceShare"])
            campaign["sensorRealizationsPerCycle"].append(k["sensorRealizations"] / n)
            campaign["reinjectionCalls"].append(k["reinjectionReasonerCalls"])
    sensor_one = all(v == 1 for v in campaign["sensorRealizationsPerCycle"])
    ok = bool(per_cycle) and not violations and all(identical.values())
    out = {
        "metadata": {"experiment": "E3.7/cout", "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
                     "gitCommit": git("rev-parse", "HEAD"),
                     "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
                     "instrumentedRuns": [p.stem for p in inst],
                     "instrumentedCommit": read(inst[0])["metadata"]["gitCommit"] if inst else None,
                     "campaignRuns": len(campaign["reinjectionCalls"])},
        "criterion": "prop. 6.8 : 0 appel au raisonneur hors réinjection et capteur ; bornes respectées",
        "structural": "le module governance ne dépend d'aucun raisonneur ni du service de réinjection"
                      " (GovernanceArchitectureTest) ; les stratégies ne créent aucun raisonneur (aucun appel dans"
                      " modules/strategies) ; seuls DualOracle (réinjection, et Q1 pour l'évaluation) et E3Sensor en créent",
        "instrumented": {
            "cycles": len(per_cycle), "violations": violations,
            "identicalToCampaign": identical,
            "perStep": {k: quantiles(r[k] for r in per_cycle) for k in
                        ("strategyCalls", "reinjectionCalls", "maintenanceCalls", "tests", "testBound", "justifications", "justificationCalls",
                         "sensorRealizations", "governanceCalls", "learningCpuSeconds", "reinjectionSeconds",
                         "sensorSeconds", "governanceSeconds")},
            "testsOverBoundMax": max((r["tests"] / r["testBound"] for r in per_cycle if r["testBound"]), default=None),
            "perCycle": per_cycle},
        "campaign": {**{k: quantiles(v) for k, v in campaign.items()}, "oneSensorRealizationPerCycle": sensor_one},
        "verdict": {"value": "conforme" if ok and sensor_one else "en écart"},
    }
    (E3 / "E3.7-cout.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    ps = out["instrumented"]["perStep"]

    def f(k):
        q = ps.get(k)
        return "—" if not q else f"{q['median']:.4g} [{q['q1']:.4g} ; {q['q3']:.4g}], max {q['max']:.4g}"

    md = ["# E3.7 — coût du méta-niveau (prop. 6.8)", "",
          f"Runs instrumentés : {', '.join(out['metadata']['instrumentedRuns']) or '—'} ({len(per_cycle)} cycles) ;"
          f" identiques aux runs d'E3.3 : {identical}.", "",
          "| Étape (par cycle) | Médiane [Q1 ; Q3], max |", "|---|---|",
          f"| Appels des stratégies | {f('strategyCalls')} |", f"| Appels de la réinjection | {f('reinjectionCalls')} |",
          f"| dont maintenance (objets de stratégies non exécutées) | {f('maintenanceCalls')} |",
          f"| Tests (double oracle) | {f('tests')} |", f"| Borne 3(n_t + |Q_t|) | {f('testBound')} |",
          f"| Justifications ϱ_t | {f('justifications')} |", f"| Appels des justifications | {f('justificationCalls')} |",
          f"| Réalisations du capteur | {f('sensorRealizations')} |", f"| Appels de la décision | {f('governanceCalls')} |",
          f"| Apprentissage (s CPU) | {f('learningCpuSeconds')} |", f"| Réinjection (s) | {f('reinjectionSeconds')} |",
          f"| Capteur (s) | {f('sensorSeconds')} |", f"| Décision, étapes 2 à 5 (s) | {f('governanceSeconds')} |", "",
          f"Rapport tests / borne, maximum : {out['instrumented']['testsOverBoundMax']}.",
          f"Violations : {len(violations)}. Campagne ({out['metadata']['campaignRuns']} runs) : une réalisation du capteur"
          f" par cycle : {sensor_one} ; part médiane de la gouvernance (capteur + décision) dans la durée d'un run :"
          f" {out['campaign']['governanceShare']['median']:.4f}.", "", f"Verdict : {out['verdict']['value']}."]
    (E3 / "E3.7-cout.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"[E3.7] {len(per_cycle)} cycles instrumentés, {len(violations)} violation(s) ; verdict {out['verdict']['value']}")


if __name__ == "__main__":
    main()
