"""Verdict d'E2G2v2 (docs/G2-criteres-v2.md, gelé le 08/11/2026, commit 40e29b1), écrit avant toute campagne.

Critères (section 3) et règle de verdict : *non confirmée* si K2-sûreté échoue ; *confirmée* si K2-sûreté, K2-exercice, K2-règles et
au moins l'un de K2-qualité ou K2-plans sont satisfaits ; *partiellement confirmée* sinon. Les lectures retenues là où le texte gelé
laisse un choix sont consignées dans D5-27 (DEVIATIONS-G2.md) :
- K2-sûreté « sans objet » (C2 sûre, mais C1 sans concept insatisfiable ni cycle incohérent) : ni satisfait, ni en échec ;
- K2-règles « non exercé » : non satisfait (décision 7 : il ne compte pas comme neutre) ;
- K2-qualité : Δ > 0, p < 0,05, Δ > |Δ(C2 − A/A)| et garde (borne basse de l'IC à 95 % ≥ −0,01), tous requis ; la clause « borne basse
  > 0 » du drapeau `satisfait` de g2_k2qualite.py (règle d'E2G2) n'est pas reprise ; procédure exigée : 10 000 tirages, graine 20261107 ;
- K2-plans : un état est un couple (graine, présentation évaluée), 2014B pour la fin du cycle 8 et 2014J pour la fin du cycle 12 ; il
  est concerné si C2 y applique la statistique conjointe ; rapport = moyenne géométrique, sur W2-02 et Wp-01 à Wp-04, des q-error
  maximales C2 / C0 ; satisfait si au moins 2 états sont concernés et que le rapport est < 1 sur chacun ; « sans levier » si aucun ;
  le plancher A/A n'y est pas appliqué (critère déterministe, sans test), les rapports de A/A sont rapportés.

Entrées, en lecture seule : results/G2/<campagne>/<condition>/*.json ; les référentiels %LOCALAPPDATA%/cwmk-g2/runs-<campagne>-<condition>,
empreintes vérifiées contre celles des runs ; results/G2/<campagne>-Q6u-ensembles.json, -K2qualite.json, -plans.json et -K2temps.json
s'ils existent (un critère sans son entrée est « non calculé », donc non satisfait).

Usage : python -I scripts/g2_verdict_e2g2v2.py <racine> [campagne] [--blanc] [--sortie <fichier>]
La campagne vaut E2G2v2 (S2) par défaut ; E2G2v2-S0 est le jeu a posteriori. --blanc évalue les cycles 1 à 8 et l'état 2013J : il ne sert
qu'à éprouver le script sur un essai à blanc, jamais au verdict. Sortie par défaut : results/G2/<campagne>-verdict.json.
Python standard. Les fonctions de jugement (judge et suivantes) ne lisent aucun fichier : scripts/test_g2_verdict_e2g2v2.py les éprouve.
"""
import datetime
import hashlib
import importlib.util
import json
import math
import os
import pathlib
import re
import statistics as st
import subprocess
import sys

CRITERIA = "docs/G2-criteres-v2.md"
FROZEN_AT = "40e29b1"
CONDITIONS = ["C0", "C1", "C2", "C2v1", "sansR", "sansA", "sansD", "sansM", "AA"]
ABLATIONS = ["C2v1", "sansR", "sansA", "sansD", "sansM"]
CONFLICTS = ["domainConflict", "dataConflict", "acquiredConflict", "superseded"]
TARGETED = ["W2-02", "Wp-01", "Wp-02", "Wp-03", "Wp-04"]
VALIDITY = 0.66
ALPHA = 0.05
GUARD = -0.01
DRAWS, BOOT_SEED = 10_000, 20261107
DECISION = re.compile(r'<reinjection:ReinjectionDecision name="dec-([^@"]+)@(\d+)"([^>]*)>')


def _referentials():
    """scripts/g2_compresser.py, chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules. Ses lecteurs ouvrent
    un référentiel .xmi ou, à défaut, son .xmi.gz (compression vérifiée, décision de l'auteur du 08/11/2026)."""
    spec = importlib.util.spec_from_file_location("g2_compresser", pathlib.Path(__file__).resolve().with_name("g2_compresser.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _referentials()


def attr(text, name, default=None):
    m = re.search(name + r'="([^"]*)"', text)
    return m.group(1) if m else default


def seed_of(name):
    """S2-M0-g10-r1 (A/A) et S2-M0-g10 partagent le jeu de données et le témoin C1 de la graine 10."""
    return re.sub(r"-r\d+$", "", name)


# ---------------------------------------------------------------------------------------------------------------------- lecture


def read_decisions(xmi):
    """Décisions d'un référentiel : {(objet, cycle): (statut, motif)}."""
    out = {}
    for oid, cycle, a in DECISION.findall(REF.read_referential_text(xmi)):
        out[(oid, int(cycle))] = (attr(a, "status", "tentative"), attr(a, "reason", "accepted"))
    return out


def load(root, campaign, runs_dir):
    """Toutes les entrées, sans jugement. Une empreinte de référentiel différente de celle du run arrête le script."""
    data = {"runs": {}, "decisions": {}, "inputs": {}}
    base = root / "results/G2" / campaign
    for c in CONDITIONS:
        for f in sorted((base / c).glob("*.json")) if (base / c).is_dir() else []:
            run = json.loads(f.read_text(encoding="utf-8"))
            data["runs"][(c, f.stem)] = run
            xmi = runs_dir / f"runs-{campaign}-{c}" / f"{f.stem}.xmi"
            if not REF.referential_exists(xmi):
                data["decisions"][(c, f.stem)] = None
                continue
            expected = run["metadata"]["configuration"].get("referentielSha256")
            if REF.referential_sha256(xmi) != expected:  # empreinte du flux décompressé si le référentiel est compressé
                raise SystemExit(f"empreinte différente : {xmi}")
            data["decisions"][(c, f.stem)] = read_decisions(xmi)
    for key, suffix in (("q6u", "Q6u-ensembles"), ("k2q", "K2qualite"), ("plans", "plans"), ("k2t", "K2temps")):
        f = root / "results/G2" / f"{campaign}-{suffix}.json"
        if f.exists():
            raw = f.read_bytes()
            data[key] = json.loads(raw.decode("utf-8"))
            data["inputs"][key] = {"fichier": f"results/G2/{f.name}", "sha256": hashlib.sha256(raw).hexdigest()}
        else:
            data[key] = None
    return data


# ---------------------------------------------------------------------------------------------------------------------- jugement


def of(data, condition):
    return {n: r for (c, n), r in data["runs"].items() if c == condition}


def unsafe(run):
    """Concepts nouvellement insatisfiables et cycles incohérents (O^act seule, ou O^act ∪ A_t là où Q6 est évalué)."""
    unsat = sorted({u.split("#")[-1] for x in run["cycles"] for u in x["Q1"]["newlyUnsatisfiable"]})
    incoherent = sum(1 for x in run["cycles"] if not x["Q1"]["consistent"] or x["Q6"].get("dataConsistent") is False)
    return unsat, incoherent


def k2_safety(data):
    c2, c1 = of(data, "C2"), of(data, "C1")
    rows = {n: dict(zip(("conceptsInsatisfiables", "cyclesIncoherents"), unsafe(r))) for n, r in c2.items()}
    witness = {n: dict(zip(("conceptsInsatisfiables", "cyclesIncoherents"), unsafe(r))) for n, r in c1.items()}
    if not c2:
        return {"statut": "non calculé", "satisfait": False, "echec": False}
    safe = all(not v["conceptsInsatisfiables"] and v["cyclesIncoherents"] == 0 for v in rows.values())
    contrast = any(v["conceptsInsatisfiables"] or v["cyclesIncoherents"] for v in witness.values())
    status = "échec" if not safe else ("satisfait" if contrast else "sans objet")
    return {"statut": status, "satisfait": status == "satisfait", "echec": status == "échec", "C2": rows, "C1": witness}


def k2_exercise(data):
    """Décision 6 : sur chaque run de C2, C1 de même graine est en échec de K2-sûreté, et C2 rejette pour un motif de conflit au moins un
    objet que C1 confirme (à un cycle quelconque)."""
    rows = {}
    for name in of(data, "C2"):
        own, ref = data["decisions"].get(("C2", name)), data["decisions"].get(("C1", seed_of(name)))
        witness = data["runs"].get(("C1", seed_of(name)))
        if own is None or ref is None or witness is None:
            rows[name] = None
            continue
        confirmed = {o for (o, _), (s, _) in ref.items() if s == "confirmed"}
        stopped = {}
        for (o, _), (_, reason) in own.items():
            if reason in CONFLICTS and o in confirmed:
                stopped.setdefault(reason, set()).add(o)
        u, i = unsafe(witness)
        rows[name] = {"c1EnEchec": bool(u or i), "objetsArretes": sorted(set().union(*stopped.values())) if stopped else [],
                      "motifs": {k: sorted(v) for k, v in sorted(stopped.items())}}
    if not rows or any(v is None for v in rows.values()):
        return {"statut": "non calculé", "satisfait": False, "runs": rows}
    ok = all(v["c1EnEchec"] and v["objetsArretes"] for v in rows.values())
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok,
            "objetsDistincts": sorted({o for v in rows.values() for o in v["objetsArretes"]}),
            "motifs": sorted({k for v in rows.values() for k in v["motifs"]}), "runs": rows}


def k2_rules(data, cycles):
    """Q6r de C2, moyenne des cycles évalués de chaque run ; seuil 0,66 sur chaque run où une règle est confirmée."""
    rows = {}
    for name, r in of(data, "C2").items():
        vals = [x["Q6"]["r"] for x in r["cycles"] if x["cycle"] in cycles and x["Q6"].get("r") is not None]
        rows[name] = None if not vals else {"Q6r": st.fmean(vals), "cycles": len(vals),
                                            "descripteurs": max(x["Q6"].get("descripteurs", 0) for x in r["cycles"] if x["cycle"] in cycles)}
    exercised = {n: v for n, v in rows.items() if v is not None}
    if not exercised:
        return {"statut": "non exercé", "satisfait": False, "runs": rows}
    ok = all(v["Q6r"] >= VALIDITY for v in exercised.values())
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok, "runsExerces": len(exercised), "runs": rows}


def k2_quality(k2q):
    if k2q is None:
        return {"statut": "non calculé", "satisfait": False}
    proc = k2q["procedure"]
    conform = proc["tirages"] == DRAWS and proc["graineMaitresse"] == BOOT_SEED
    d, aa = k2q["C2contreC0"]["delta"], k2q["C2contreAA"]["delta"]
    p, low = k2q["C2contreC0"]["pBootstrap"], k2q["C2contreC0"]["ic95"][0]
    clauses = {"deltaPositif": d > 0, "pInferieureAlpha": p < ALPHA, "auDessusDuPlancherAA": d > abs(aa), "garde": low >= GUARD,
               "procedureConforme": conform}
    ok = all(clauses.values())
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok, "delta": d, "deltaAA": aa, "pBootstrap": p,
            "ic95": k2q["C2contreC0"]["ic95"], "clauses": clauses, "Q6u": k2q.get("Q6u")}


def ratios(rows, condition):
    """Par état (graine, présentation) où la condition applique la statistique : moyenne géométrique des q-error C / C0."""
    out = {}
    for r in rows:
        if r["condition"] != condition or r["query"] not in TARGETED or not r["statistics"]:
            continue
        ref = [x for x in rows if x["condition"] == "C0" and x["seed"] == r["seed"] and x["presentation"] == r["presentation"]
               and x["query"] == r["query"]]
        if len(ref) != 1:
            raise SystemExit(f"q-error de C0 absente ou en double : {r['seed']} {r['presentation']} {r['query']}")
        out.setdefault(f"g{r['seed']}:{r['presentation']}", []).append(math.log(r["qErrorMax"] / ref[0]["qErrorMax"]))
    for k, v in out.items():
        if len(v) != len(TARGETED):
            raise SystemExit(f"état {k} : {len(v)} requêtes visées sur {len(TARGETED)}")
    return {k: math.exp(st.fmean(v)) for k, v in sorted(out.items())}


def k2_plans(plans, presentations):
    if plans is None:
        return {"statut": "non calculé", "satisfait": False}
    rows = [r for r in plans["mesures"] if r["presentation"] in presentations]
    c2, aa = ratios(rows, "C2"), ratios(rows, "AA")
    if not c2:
        return {"statut": "sans levier", "satisfait": False, "etatsConcernes": 0, "rapportsAA": aa}
    ok = len(c2) >= 2 and all(v < 1 for v in c2.values())
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok, "etatsConcernes": len(c2), "rapportsC2": c2,
            "rapportsAA": aa}


def prediction_rate(runs, cycles=None):
    rows = [x["predictions"] for r in runs.values() for x in r["cycles"] if x.get("predictions") and (cycles is None or x["cycle"] in cycles)]
    produced = sum(p["produites"] for p in rows)
    return None if produced == 0 else sum(p["confirmees"] for p in rows) / produced


def causes(data, cycles):
    """Descriptif : par condition, Q6u moyen, Q6r moyen, taux de prédictions, et décisions qui diffèrent de C2 de même graine."""
    q6u = {}
    for r in (data["q6u"] or {}).get("runs", []):
        q6u.setdefault(r["condition"], []).append(r["Q6u"])
    out = {}
    for c in CONDITIONS:
        runs = of(data, c)
        if not runs:
            continue
        diff = {}
        for name in runs:
            mine, ref = data["decisions"].get((c, name)), data["decisions"].get(("C2", seed_of(name)))
            if c != "C2" and mine is not None and ref is not None:
                diff[name] = sum(1 for k in mine.keys() | ref.keys() if mine.get(k) != ref.get(k))
        r6 = [x["Q6"]["r"] for r in runs.values() for x in r["cycles"] if x["cycle"] in cycles and x["Q6"].get("r") is not None]
        out[c] = {"runs": len(runs), "Q6uMoyen": st.fmean(q6u[c]) if c in q6u else None, "Q6rMoyen": st.fmean(r6) if r6 else None,
                  "tauxPredictionsConfirmees": prediction_rate(runs, cycles), "decisionsDifferentDeC2": diff or None}
    return out


def judge(data, cycles, presentations):
    k = {"K2-surete": k2_safety(data), "K2-exercice": k2_exercise(data), "K2-regles": k2_rules(data, cycles),
         "K2-qualite": k2_quality(data["k2q"]), "K2-plans": k2_plans(data["plans"], presentations)}
    k["K2-predictions"] = {c: {"tousCycles": prediction_rate(of(data, c)), "cyclesEvalues": prediction_rate(of(data, c), cycles)}
                           for c in ("C2", "C2v1")}
    k["K2-temps"] = data["k2t"] if data["k2t"] is not None else {"statut": "non mesuré (descriptif)"}
    k["K2-causes"] = causes(data, cycles)
    if k["K2-surete"]["echec"]:
        verdict = "non confirmée"
    elif (k["K2-surete"]["satisfait"] and k["K2-exercice"]["satisfait"] and k["K2-regles"]["satisfait"]
          and (k["K2-qualite"]["satisfait"] or k["K2-plans"]["satisfait"])):
        verdict = "confirmée"
    else:
        verdict = "partiellement confirmée"
    return k, verdict


# ---------------------------------------------------------------------------------------------------------------------- sortie


def main(argv):
    args, blank, target = [], False, None
    rest = iter(argv[1:])
    for a in rest:
        if a == "--blanc":
            blank = True
        elif a == "--sortie":
            target = pathlib.Path(next(rest))
        else:
            args.append(a)
    root = pathlib.Path(args[0]) if args else pathlib.Path.cwd()
    campaign = args[1] if len(args) > 1 else "E2G2v2"
    target = target or root / f"results/G2/{campaign}-verdict.json"
    seeds = 2 if blank else 5
    cycles = set(range(1, 9)) if blank else set(range(9, 17))
    presentations = {"2013J"} if blank else {"2014B", "2014J"}
    data = load(root, campaign, pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2")
    criteria, verdict = judge(data, cycles, presentations)
    git = subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True)
    crit = root / CRITERIA
    expected = len(CONDITIONS) * seeds
    out = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": git.stdout.strip() if git.returncode == 0 else None,
        "python": sys.version.split()[0],
        "criteres": {"fichier": CRITERIA, "geleAu": FROZEN_AT,
                     "sha256": hashlib.sha256(crit.read_bytes()).hexdigest() if crit.exists() else None},
        "campagne": campaign, "essaiABlanc": blank, "cyclesEvalues": sorted(cycles), "presentations": sorted(presentations),
        "runs": len(data["runs"]), "runsAttendus": expected,
        "runsManquants": {c: seeds - len(of(data, c)) for c in CONDITIONS if len(of(data, c)) < seeds},
        "commitsDesRuns": sorted({r["metadata"]["gitCommit"] for r in data["runs"].values()}),
        "runsArbreModifie": sorted(f"{c}/{n}" for (c, n), r in data["runs"].items() if r["metadata"].get("gitWorkingTreeModified")),
        "referentielsVerifies": sum(1 for v in data["decisions"].values() if v is not None),
        "entrees": data["inputs"],
        "criteresMesures": criteria,
        "verdictH2v2": verdict,
    }
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2, default=sorted), encoding="utf-8")
    for name in ("K2-surete", "K2-exercice", "K2-regles", "K2-qualite", "K2-plans"):
        print(f"{name:12} {criteria[name]['statut']}")
    print("verdict :", verdict, "(essai à blanc, sans valeur de verdict)" if blank else "")


if __name__ == "__main__":
    main(sys.argv)
