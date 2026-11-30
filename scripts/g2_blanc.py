"""Essai à blanc des critères v2 sur 2013 (S11, docs/G2-criteres-v2.md, section 4).

Pour chaque critère, sur les cycles 1 à 8 de la campagne E2G2v2-blanc (S0, graines 0 et 1) : (1) il se calcule ; (2) il varie selon les
conditions ; (3) il peut échouer, c'est-à-dire qu'au moins une condition le met en échec. Les seuils sont ceux des critères v2 ; K2-qualité
est remplacé par sa version sur 2013 (Δ de Q6u entre C2 et C0, sans test), K2-plans par l'état de fin du cycle 4 évalué sur 2013J.

Entrées : results/G2/E2G2v2-blanc/<condition>/*.json, les référentiels sous %LOCALAPPDATA%/cwmk-g2/runs-E2G2v2-blanc-<condition>,
results/G2/E2G2v2-blanc-Q6u-ensembles.json et results/G2/E2G2v2-blanc-plans.json s'ils existent.
Usage : python -I scripts/g2_blanc.py <racine> [campagne], la campagne valant E2G2v2-blanc par défaut.
Sortie : results/G2/<campagne>-rapport.json. Python standard, lancé avec python -I.
"""
import datetime
import importlib.util
import json
import math
import os
import pathlib
import re
import statistics as st
import subprocess
import sys

ROOT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else pathlib.Path.cwd()
CAMPAIGN = sys.argv[2] if len(sys.argv) > 2 else "E2G2v2-blanc"
RUNS = pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2"
CONFLICTS = ["domainConflict", "dataConflict", "acquiredConflict", "superseded"]
DECISION = re.compile(r'<reinjection:ReinjectionDecision name="dec-([^@"]+)@(\d+)"([^>]*)>')
VALIDITY = 0.66


def _referentials():
    """scripts/g2_compresser.py, chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules. Ses lecteurs ouvrent
    un référentiel .xmi ou, à défaut, son .xmi.gz (compression vérifiée, décision de l'auteur du 08/11/2026)."""
    spec = importlib.util.spec_from_file_location("g2_compresser", pathlib.Path(__file__).resolve().with_name("g2_compresser.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _referentials()


def runs():
    out = {}
    for d in sorted((ROOT / "results/G2" / CAMPAIGN).iterdir()):
        if d.is_dir():
            for f in sorted(d.glob("*.json")):
                out[(d.name, f.stem)] = json.loads(f.read_text(encoding="utf-8"))
    return out


def motifs(condition, name):
    """Objets rejetés par motif de conflit, et objets confirmés au moins une fois, d'après le référentiel du run."""
    xmi = RUNS / f"runs-{CAMPAIGN}-{condition}" / f"{name}.xmi"
    if not REF.referential_exists(xmi):
        return None
    objects = {k: set() for k in CONFLICTS}
    confirmed = set()
    for oid, _, a in DECISION.findall(REF.read_referential_text(xmi)):
        m = re.search(r'reason="(\w+)"', a)
        if m and m.group(1) in objects:
            objects[m.group(1)].add(oid)
        if re.search(r'status="confirmed"', a):
            confirmed.add(oid)
    return objects, confirmed


def seed_of(name):
    """S0-M0-g0-r1 (A/A) et S0-M0-g0 partagent le témoin C1 de la graine g0."""
    return re.sub(r"-r\d+$", "", name)


def verdict(values, passes):
    """values : {condition: valeur} ; passes : fonction valeur -> bool. Rend les trois points de S11."""
    computed = {c: v for c, v in values.items() if v is not None}
    distinct = len({json.dumps(v, sort_keys=True) for v in computed.values()})
    failing = sorted(c for c, v in computed.items() if not passes(v))
    return {"valeurs": values, "calculable": bool(computed), "varie": distinct > 1, "peutEchouer": bool(failing),
            "conditionsEnEchec": failing}


def main():
    data = runs()
    conditions = sorted({c for c, _ in data})
    by = lambda c: [v for (cc, _), v in data.items() if cc == c]
    report = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
              "commit": subprocess.run(["git", "-C", str(ROOT), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
              "campagne": CAMPAIGN, "conditions": conditions, "runs": len(data),
              # Commit et état de l'arbre relevés par chaque run (RunMetadata) : un run « arbre modifié » est signalé, pas écarté.
              "commitsDesRuns": sorted({v["metadata"]["gitCommit"] for v in data.values()}),
              "runsArbreModifie": sorted(f"{c}/{n}" for (c, n), v in data.items() if v["metadata"].get("gitWorkingTreeModified")),
              "criteres": {}}

    def safety(c):
        rs = by(c)
        if not rs:
            return None
        unsat = sum(len(x["Q1"]["newlyUnsatisfiable"]) for r in rs for x in r["cycles"])
        incoherent = sum(1 for r in rs for x in r["cycles"] if x["Q6"].get("dataConsistent") is False or not x["Q1"]["consistent"])
        return {"insatisfiables": unsat, "cyclesIncoherents": incoherent}
    report["criteres"]["K2-surete"] = verdict({c: safety(c) for c in conditions},
                                               lambda v: v["insatisfiables"] == 0 and v["cyclesIncoherents"] == 0)

    # K2-exercice (décision 6) : sur chaque run, C1 de même graine est en échec de K2-sûreté, et le run rejette pour un motif de conflit
    # au moins un objet que C1 confirme. On rapporte, par condition, le minimum sur les runs de ce nombre d'objets, et les motifs vus.
    def c1_unsafe(name):
        r = data.get(("C1", name))
        return r is not None and (sum(len(x["Q1"]["newlyUnsatisfiable"]) for x in r["cycles"]) > 0
                                  or any(x["Q6"].get("dataConsistent") is False or not x["Q1"]["consistent"] for x in r["cycles"]))

    def exercise(c):
        rows = []
        for (cc, name) in data:
            if cc != c:
                continue
            own, ref = motifs(c, name), motifs("C1", seed_of(name))
            if own is None or ref is None:
                return None
            stopped = set().union(*own[0].values()) & ref[1]
            rows.append((c1_unsafe(seed_of(name)), stopped, {k: len(v & ref[1]) for k, v in own[0].items() if v & ref[1]}))
        if not rows:
            return None
        return {"c1EnEchec": all(r[0] for r in rows), "objetsArretesMin": min(len(r[1]) for r in rows),
                "objets": sorted(set().union(*(r[1] for r in rows))), "motifs": sorted({k for r in rows for k in r[2]})}
    report["criteres"]["K2-exercice"] = verdict({c: exercise(c) for c in conditions},
                                                 lambda v: v["c1EnEchec"] and v["objetsArretesMin"] >= 1)

    def rules(c):
        vals = [x["Q6"].get("r") for r in by(c) for x in r["cycles"] if x["Q6"].get("r") is not None]
        return None if not vals else round(st.fmean(vals), 4)
    report["criteres"]["K2-regles"] = verdict({c: rules(c) for c in conditions}, lambda v: v >= VALIDITY)

    # Point 3 (peut échouer) par mutation : mêmes règles, conséquents inversés (PreditARisque ↔ PreditSansSuivi). Sur les inscriptions
    # couvertes et étiquetées, une conclusion inversée est juste exactement quand l'originale est fausse : la précision du mutant vaut
    # 1 − Q6r à chaque cycle. Voir aussi S1RuleValidityTest (descripteur construit faux, précision 0,40).
    def inverted(c):
        vals = [1 - x["Q6"]["r"] for r in by(c) for x in r["cycles"] if x["Q6"].get("r") is not None]
        return None if not vals else round(st.fmean(vals), 4)
    mutants = {c: inverted(c) for c in conditions}
    report["criteres"]["K2-regles"]["mutationConsequentsInverses"] = mutants
    report["criteres"]["K2-regles"]["peutEchouerParMutation"] = any(v is not None and v < VALIDITY for v in mutants.values())

    def predictions(c):
        rows = [x.get("predictions") for r in by(c) for x in r["cycles"] if x.get("predictions")]
        produced = sum(p["produites"] for p in rows)
        return None if produced == 0 else round(sum(p["confirmees"] for p in rows) / produced, 4)
    report["criteres"]["K2-predictions"] = verdict({c: predictions(c) for c in conditions}, lambda v: v > 0)

    sets = ROOT / f"results/G2/{CAMPAIGN}-Q6u-ensembles.json"
    if sets.exists():
        q = json.loads(sets.read_text(encoding="utf-8"))
        q6u = {}
        for r in q["runs"]:
            q6u.setdefault(r["condition"], []).append(r["Q6u"])
        base = st.fmean(q6u["C0"]) if "C0" in q6u else None
        deltas = {c: (None if base is None else round(st.fmean(v) - base, 4)) for c, v in q6u.items()}
        report["criteres"]["K2-qualite (2013, sans test)"] = verdict(deltas, lambda v: v > 0)
        report["criteres"]["K2-qualite (2013, sans test)"]["controlesEnEcart"] = q["controlesEnEcart"]
    else:
        report["criteres"]["K2-qualite (2013, sans test)"] = {"calculable": False, "raison": f"{sets.name} absent"}

    plans = ROOT / f"results/G2/{CAMPAIGN}-plans.json"
    if plans.exists():
        rows = json.loads(plans.read_text(encoding="utf-8"))["mesures"]
        targeted = {"W2-02", "Wp-01", "Wp-02", "Wp-03", "Wp-04"}
        ratios = {}
        for r in rows:
            if r["query"] not in targeted or r["condition"] == "C0":
                continue
            ref = next(x for x in rows if x["condition"] == "C0" and x["seed"] == r["seed"] and x["query"] == r["query"]
                       and x["presentation"] == r["presentation"])
            ratios.setdefault(r["condition"], []).append((r["statistics"], math.log(r["qErrorMax"] / ref["qErrorMax"])))
        values = {c: {"etatsAvecStatistique": sum(1 for s, _ in v if s) // len(targeted),
                      "rapportGeometrique": round(math.exp(st.fmean(x for s, x in v if s)), 4) if any(s for s, _ in v) else None}
                  for c, v in ratios.items()}
        report["criteres"]["K2-plans (2013J)"] = verdict(values, lambda v: v["rapportGeometrique"] is not None
                                                          and v["rapportGeometrique"] < 1)
    else:
        report["criteres"]["K2-plans (2013J)"] = {"calculable": False, "raison": f"{plans.name} absent"}

    (ROOT / f"results/G2/{CAMPAIGN}-rapport.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    for name, v in report["criteres"].items():
        print(f"{name:32} calculable={v.get('calculable')} varie={v.get('varie')} peutEchouer={v.get('peutEchouer')} "
              f"échec={v.get('conditionsEnEchec', v.get('raison'))}")


if __name__ == "__main__":
    main()
