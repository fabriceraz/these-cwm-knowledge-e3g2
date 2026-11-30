"""Verdict d'E2G2 sur H2 (docs/G2-criteres.md, section 3).

K2-sûreté et K2-causes : sorties JSON des runs (results/G2/E2G2/<condition>/*.json).
K2-exercice et K2-rejets : décisions des référentiels conservés (%LOCALAPPDATA%/cwmk-g2/runs-E2G2-<condition>/*.xmi), en lecture seule,
empreintes vérifiées contre celles des runs.
K2-temps et K2-qualité : results/G2/E2G2-K2temps.json et results/G2/E2G2-K2qualite.json.
Sortie : results/G2/E2G2-verdict.json. Python standard, lancé avec python -I.
"""
import datetime
import hashlib
import json
import os
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path.cwd()
RUNS = pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2"
CONDITIONS = ["C0", "C1", "C2", "sansO", "sansQ", "sansB", "sansC", "AA"]
CONFLICTS = ["domainConflict", "dataConflict", "acquiredConflict"]
DECISION = re.compile(r'<reinjection:ReinjectionDecision name="dec-([^@"]+)@(\d+)"([^>]*)>')


def attr(text, name):
    m = re.search(name + r'="([^"]*)"', text)
    return m.group(1) if m else None


def runs(condition):
    for f in sorted((ROOT / "results/G2/E2G2" / condition).glob("*.json")):
        yield f.stem, json.loads(f.read_text(encoding="utf-8"))


def decisions(condition, name, expected_sha):
    xmi = RUNS / f"runs-E2G2-{condition}" / f"{name}.xmi"
    raw = xmi.read_bytes()
    if hashlib.sha256(raw).hexdigest() != expected_sha:
        raise SystemExit(f"empreinte différente : {xmi}")
    out = []
    for m in DECISION.finditer(raw.decode("utf-8")):
        a = m.group(3)
        out.append({"objet": m.group(1), "cycle": int(m.group(2)), "statut": attr(a, "status") or "tentative",
                    "motif": attr(a, "reason"), "niveau": attr(a, "entryLevel")})
    return out


def main():
    out = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
        "python": sys.version.split()[0],
        "criteres": "docs/G2-criteres.md, section 3",
    }
    per_run = {}
    for c in CONDITIONS:
        for name, d in runs(c):
            cyc = d["cycles"]
            q6 = [x["Q6"] for x in cyc if x["Q6"].get("a") is not None]
            unsat = sorted({u.split("#")[-1] for x in cyc for u in x["Q1"]["newlyUnsatisfiable"]})
            dec = decisions(c, name, d["metadata"]["configuration"]["referentielSha256"])
            conflicts = {k: sorted({x["objet"] for x in dec if x["motif"] == k}) for k in CONFLICTS}
            per_run[(c, name)] = {
                "conceptsInsatisfiables": unsat,
                "cyclesOactIncoherente": sum(1 for x in cyc if not x["Q1"]["consistent"]),
                "cyclesQ6": len(q6),
                "cyclesOactAvecAtIncoherente": sum(1 for x in q6 if x.get("dataConsistent") is False),
                "desaccordsOracles": len(d["disagreements"]) if isinstance(d["disagreements"], list) else d["disagreements"],
                "testsOpenlletInterrompus": d.get("openlletTimeouts"),
                "objetsParMotifDeConflit": {k: len(v) for k, v in conflicts.items()},
                "decisionsParMotifDeConflit": {k: sum(1 for x in dec if x["motif"] == k) for k in CONFLICTS},
                "structuresConfirmees": sorted({x["objet"] for x in dec if x["niveau"] == "structure" and x["statut"] == "confirmed"}),
                "predictionsConfirmees2014": sorted({x["objet"] for x in dec if x["niveau"] == "abox" and x["statut"] == "confirmed"
                                                     and x["cycle"] >= 9}),
                "Q6aMoyen": d["summary"].get("Q6aMeanF1"),
                "Q6bMoyen": d["summary"].get("Q6bMeanF1"),
            }

    def cond(c):
        return {n: v for (cc, n), v in per_run.items() if cc == c}

    c2, c1 = cond("C2"), cond("C1")
    safe = all(not v["conceptsInsatisfiables"] and v["cyclesOactIncoherente"] == 0 and v["cyclesOactAvecAtIncoherente"] == 0
               for v in c2.values())
    contrast = any(v["conceptsInsatisfiables"] or v["cyclesOactIncoherente"] or v["cyclesOactAvecAtIncoherente"] for v in c1.values())
    motifs = sorted({k for v in c2.values() for k, n in v["objetsParMotifDeConflit"].items() if n > 0})
    exercised = len(motifs) >= 2
    structures = sum(len(v["structuresConfirmees"]) for v in c2.values())
    k2t = json.loads((ROOT / "results/G2/E2G2-K2temps.json").read_text(encoding="utf-8"))
    k2q = json.loads((ROOT / "results/G2/E2G2-K2qualite.json").read_text(encoding="utf-8"))
    temps = {}
    for p, v in k2t["presentations"].items():
        adj = k2q["holm"]["ajustees"][f"K2-temps {p}"]
        ok = v["levier"] and v["C2contreC0"]["rapportGeometrique"] < 1 and adj < 0.05 and v["auDessusDuPlancherAA"]
        temps[p] = {"levier": v["levier"], "rapportGeometrique": v["C2contreC0"]["rapportGeometrique"],
                    "pBrute": v["C2contreC0"]["wilcoxon"]["pUnilaterale"], "pHolm": adj,
                    "auDessusDuPlancherAA": v["auDessusDuPlancherAA"], "satisfait": ok,
                    "lecture": "sans levier" if not v["levier"] else ("satisfait" if ok else "non satisfait")}
    temps_ok = any(v["satisfait"] for v in temps.values())
    quality_ok = k2q["satisfait"]
    if not safe:
        verdict = "non confirmée"
    elif exercised and (temps_ok or quality_ok):
        verdict = "confirmée"
    else:
        verdict = "partiellement confirmée"
    out["K2-surete"] = {"satisfait": safe, "contrasteC1": contrast,
                        "C1conceptsInsatisfiables": sorted({u for v in c1.values() for u in v["conceptsInsatisfiables"]}),
                        "C1cyclesOactAvecAtIncoherente": {n: v["cyclesOactAvecAtIncoherente"] for n, v in c1.items()},
                        "C2": {n: {k: v[k] for k in ("conceptsInsatisfiables", "cyclesOactIncoherente", "cyclesQ6",
                                                     "cyclesOactAvecAtIncoherente", "desaccordsOracles")} for n, v in c2.items()}}
    out["K2-exercice"] = {"satisfait": exercised, "motifsDistincts": motifs,
                          "C2": {n: {"objets": v["objetsParMotifDeConflit"], "decisions": v["decisionsParMotifDeConflit"]}
                                 for n, v in c2.items()}}
    out["K2-temps"] = {"satisfait": temps_ok, "presentations": temps}
    out["K2-qualite"] = {"satisfait": quality_ok, "delta": k2q["C2contreC0"]["delta"], "ic95": k2q["C2contreC0"]["ic95"],
                         "pBootstrap": k2q["C2contreC0"]["pBootstrap"], "pHolm": k2q["holm"]["ajustees"]["K2-qualité"],
                         "deltaAA": k2q["C2contreAA"]["delta"], "Q6u": k2q["Q6u"],
                         "predictionsConfirmees2014C2": {n: len(v["predictionsConfirmees2014"]) for n, v in c2.items()}}
    out["K2-rejets"] = {"structuresConfirmeesC2": structures, "lecture": "non exercé" if structures == 0 else "à mesurer"}
    out["K2-causes"] = {c: {n: {k: v[k] for k in ("Q6aMoyen", "Q6bMoyen", "testsOpenlletInterrompus", "desaccordsOracles",
                                                  "objetsParMotifDeConflit")} for n, v in cond(c).items()} for c in CONDITIONS}
    out["verdictH2"] = verdict
    (ROOT / "results/G2/E2G2-verdict.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print("K2-sûreté", safe, "contraste C1", contrast, out["K2-surete"]["C1conceptsInsatisfiables"])
    print("K2-exercice", exercised, motifs, {n: v["objets"] for n, v in out["K2-exercice"]["C2"].items()})
    print("K2-temps", {p: v["lecture"] for p, v in temps.items()})
    print("K2-qualité", quality_ok, out["K2-qualite"]["delta"], out["K2-qualite"]["predictionsConfirmees2014C2"])
    print("K2-rejets", out["K2-rejets"]["lecture"])
    for c in CONDITIONS:
        print(" ", c, {n: (round(v["Q6aMoyen"] or 0, 3), round(v["Q6bMoyen"] or 0, 3), v["testsOpenlletInterrompus"])
                       for n, v in cond(c).items()})
    print("verdict H2 :", verdict)


if __name__ == "__main__":
    main()
