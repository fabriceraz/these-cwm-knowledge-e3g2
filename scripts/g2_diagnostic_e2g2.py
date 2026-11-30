"""Diagnostic d'E2G2 : chiffres cités par docs/G2-diagnostic-E2G2.md.

Lit les sorties des runs (results/G2/E2G2/), les référentiels conservés en lecture seule (%LOCALAPPDATA%/cwmk-g2/runs-E2G2-*), config/g2.json
et results/G2/E2G2-K2temps.json. Aucun raisonneur n'est lancé. Sortie : results/G2/E2G2-diagnostic.json. Python standard, python -I.
"""
import datetime
import json
import os
import pathlib
import re
import statistics as st
import subprocess
import sys
from collections import Counter, defaultdict

ROOT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path.cwd()
RUNS = pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2"
CONDITIONS = ["C0", "C1", "C2", "AA", "sansO", "sansQ", "sansB", "sansC"]
DECISION = re.compile(r'<reinjection:ReinjectionDecision name="dec-([^@"]+)@(\d+)"([^>]*)>')


def attr(a, name, default=None):
    m = re.search(name + r'="([^"]*)"', a)
    return m.group(1) if m else default


def histories(xmi):
    """Décisions par objet. Les valeurs par défaut des énumérations ne sont pas écrites dans le XMI : tbox, tentative."""
    h = defaultdict(dict)
    for oid, cy, a in DECISION.findall(xmi):
        h[oid][int(cy)] = {"statut": attr(a, "status", "tentative"), "motif": attr(a, "reason"),
                           "niveau": attr(a, "entryLevel", "tbox"), "q": float(attr(a, "quality", "nan"))}
    return h


def main():
    out = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
           "commit": subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
           "python": sys.version.split()[0]}

    # 1. Q6a et Q6b sur 2014 (cycles évalués 9 à 15), par condition.
    q6 = {}
    for c in CONDITIONS:
        rows = []
        for f in sorted((ROOT / "results/G2/E2G2" / c).glob("*.json")):
            d = json.loads(f.read_text(encoding="utf-8"))
            cy = [x for x in d["cycles"] if x["cycle"] >= 9 and x["Q6"].get("a") is not None]
            rows.append({"run": f.stem, "Q6a": st.fmean(x["Q6"]["a"] for x in cy), "Q6b": st.fmean(x["Q6"]["b"] for x in cy),
                         "objetsConfirmes": st.fmean(x["size"]["confirmed"] for x in d["cycles"] if x["cycle"] >= 9)})
        q6[c] = {"Q6a": [min(r["Q6a"] for r in rows), max(r["Q6a"] for r in rows)],
                 "Q6b": [min(r["Q6b"] for r in rows), max(r["Q6b"] for r in rows)],
                 "objetsConfirmesMoyen": st.fmean(r["objetsConfirmes"] for r in rows), "runs": rows}
    out["Q6parCondition2014"] = q6

    # 2. Histoire des objets sous C2 et A/A : règles TBox confirmées, conflits, lots de prédictions.
    hist = {}
    for c in ("C2", "AA"):
        for xmi in sorted((RUNS / f"runs-E2G2-{c}").glob("*.xmi")):
            h = histories(xmi.read_text(encoding="utf-8"))
            text = xmi.read_text(encoding="utf-8")
            rules = {}
            for oid, d in h.items():
                if oid.startswith(("s1", "s4")):
                    first = min((t for t, v in d.items() if v["statut"] == "confirmed"), default=None)
                    conflicts = sorted(t for t, v in d.items() if v["motif"] == "acquiredConflict")
                    m = re.search(r'name="' + re.escape(oid) + r'"[^>]*confidence="([^"]+)"', text)
                    rules[oid] = {"premiereConfirmation": first, "cyclesEnConflitAcquis": conflicts,
                                  "dernierStatut": d[max(d)]["statut"], "confiance": float(m.group(1)) if m else None}
            predictions = {}
            for oid, d in h.items():
                if oid.startswith("s6"):
                    t0 = min(d)
                    predictions[oid] = {"cycle": t0, "decision": d[t0]["statut"], "motif": d[t0]["motif"], "q": d[t0]["q"]}
            hist[f"{c}/{xmi.stem}"] = {
                "reglesConfirmees": {k: v for k, v in rules.items() if v["premiereConfirmation"] is not None},
                "reglesJamaisConfirmees": sum(1 for v in rules.values() if v["premiereConfirmation"] is None),
                "lotsDePredictions": predictions,
                "lotsBloquesParConflitAcquis": sum(1 for v in predictions.values() if v["motif"] == "acquiredConflict"),
                "lotsConfirmes": sum(1 for v in predictions.values() if v["decision"] == "confirmed"),
                "decisionsParMotif": dict(Counter(v["motif"] for d in h.values() for v in d.values() if v["motif"])),
                "objetsDomainConflict": sorted({o for o, d in h.items() if any(v["motif"] == "domainConflict" for v in d.values())}),
                "changeRequests": text.count("<WarehouseOperation:ChangeRequest"),
                "decisionsSansNiveauEcrit": sum(1 for _, _, a in DECISION.findall(text) if "entryLevel=" not in a),
                "decisionsSansStatutEcrit": sum(1 for _, _, a in DECISION.findall(text) if "status=" not in a),
            }
    out["historiques"] = hist

    # 3. Justifications enregistrées : axiomes les plus fréquents (C2 g0).
    text = (RUNS / "runs-E2G2-C2" / "S0-M0-g0.xmi").read_text(encoding="utf-8")
    axioms = Counter()
    for m in re.finditer(r'value="([^"]*)"', text):
        for part in m.group(1).replace("&lt;", "<").replace("&gt;", ">").split(" ; "):
            if any(k in part for k in ("SubClassOf", "DisjointWith", "EquivalentTo")):
                axioms[part] += 1
    out["axiomesDesJustificationsC2g0"] = dict(axioms.most_common(15))

    # 4. Seuils de la génération 2.
    cfg = json.loads((ROOT / "config/g2.json").read_text(encoding="utf-8"))
    out["seuils"] = {"seuilsParFamille": cfg["seuilsParFamille"], "qMinParFamille": cfg["qMinParFamille"]}

    # 5. Charge W : part de chaque requête dans le temps total, sous C0.
    k2t = json.loads((ROOT / "results/G2/E2G2-K2temps.json").read_text(encoding="utf-8"))
    load = {}
    for p, v in k2t["presentations"].items():
        total = sum(x["C0ms"] for x in v["parRequete"].values())
        load[p] = {"totalMs": total, "parts": {q: x["C0ms"] / total for q, x in sorted(v["parRequete"].items(),
                                                                                        key=lambda kv: -kv[1]["C0ms"])},
                   "W2-02ms": v["parRequete"]["W2-02"]["C0ms"]}
    out["chargeW"] = load
    (ROOT / "results/G2/E2G2-diagnostic.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")

    for c, v in q6.items():
        print(f"{c:6} Q6a {v['Q6a'][0]:.3f}-{v['Q6a'][1]:.3f} Q6b {v['Q6b'][0]:.3f}-{v['Q6b'][1]:.3f} confirmés {v['objetsConfirmesMoyen']:.1f}")
    for k, v in hist.items():
        print(k, "règles", {o: (r["premiereConfirmation"], r["cyclesEnConflitAcquis"], r["confiance"]) for o, r in v["reglesConfirmees"].items()},
              "| lots bloqués", v["lotsBloquesParConflitAcquis"], "confirmés", v["lotsConfirmes"], "| sans niveau", v["decisionsSansNiveauEcrit"])
    for p, v in load.items():
        top = list(v["parts"].items())[:2]
        print(p, "W2-02 %.1f ms" % v["W2-02ms"], "parts", [(q, round(s, 3)) for q, s in top])


if __name__ == "__main__":
    main()
