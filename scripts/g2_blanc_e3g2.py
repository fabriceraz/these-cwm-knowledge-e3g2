"""Essai à blanc d'E3G2 sur 2013 (décision 8 de l'auteur du 08/11/2026 ; section 4 de docs/G2-criteres.md, D5-26).

Sur les 8 runs de results/G2/E3G2-blanc (M4, M1, M3 et A/A sur S0, graines 0 et 1, cycles 1 à 8, garde g2.lastCycle = 8), relève ce que
les critères d'E3G2 demandent, pour fixer K3-exercice avant le gel : K3-sûreté (Q1), K3-budget (coût proxy cumulé de M4 contre
1,10 × T·B), K3-exercice (objets arrêtés pour un motif de conflit, concepts, durcissements), Q4v (sans test : 2013 seulement), Q3, et
cycles en position durcie (E-18). Rien n'est jugé : c'est un relevé.

Réserve de S6 (décisions d'E4G2 de l'auteur du 08/11/2026) : les référentiels de l'essai sont lus, jamais rejoués. Le script lit les
décisions de réinjection (statut, motif), les demandes de changement qui nomment le concept d'un conflit, les coûts observés que la
décision de gouvernance enregistre (`evaluations.observedCost`) et les indicateurs de portée `domain` (contrôle S1,
`g2_controle_traces.check_s1`) ; il ne rejoue ni P_θ, ni l'algorithme 2.

Coût proxy cumulé : somme, sur les cycles, des coûts observés des stratégies exécutées (C6-1), lus dans le référentiel et recalculés
depuis la sortie du run (a_L·u + a_V·v + a_J·j, coefficients enregistrés par la politique de gouvernance) ; rapporté sans et avec la
maintenance M_t (C6-2 : a_V·tests + a_J·justifications de l'étape 1), le texte du critère ne disant pas si M_t y entre.

Usage : python -I scripts/g2_blanc_e3g2.py <racine> [--journal <journal.txt>] [--precedent <campagne>]. Sortie :
results/G2/E3G2-blanc-rapport.json. Avec --precedent (par exemple E3G2-blanc-be5ad3d, premier essai à blanc), le rapport compare,
sans jugement, chaque run à celui de même nom de l'essai antérieur : budget, stratégies par cycle, Q4v, Q3, coût, décisions, arrêts
pour conflit. Les traces de D5-32 à D5-35 sont relevées par run : exécutions (StrategyExecution), lots de la politique, familles
produites des modèles, complétude des justifications.

Ablation « sans G » : sans le lot G, le coût observé d'une stratégie est son nombre d'appels au raisonneur, qui peut varier d'un appel
d'un run à l'autre (cache LRU de l'oracle ; D5-32, D5-35, décision de l'auteur du 08/11/2026 : « Oui, poursuivre »). Le coût de cette
ablation, et donc sa sélection, en dépend ; les autres conditions d'E3G2 ont le lot G, dont le coût proxy compte les tests demandés.
"""
import collections
import datetime
import importlib.util
import json
import os
import pathlib
import re
import struct
import subprocess
import sys
import xml.etree.ElementTree as ET

HERE = pathlib.Path(__file__).resolve().parent
CAMPAIGN = "E3G2-blanc"
CONDITIONS = ["M4", "M1", "M3", "AA"]
CONFLICTS = ["domainConflict", "dataConflict", "acquiredConflict", "superseded"]
CYCLES = 8
RUNS = pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2"


def module(name):
    spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


REF = module("g2_compresser")
Q4V = module("g2_q4v")
TRACES = module("g2_controle_traces")


def f32(x):
    return struct.unpack("f", struct.pack("f", float(x)))[0]


def local(tag):
    return tag.split("}", 1)[-1]


def traces(xmi):
    """D5-32 à D5-35, lecture seule : exécutions, lots, familles produites, justifications complètes (objets contre copie textuelle)."""
    with REF.open_referential(xmi) as f:
        roots = list(ET.parse(f).getroot())
    executions, lots, produces, just = 0, [], {}, [0, 0]
    for e in roots:
        kind, a = local(e.tag), e.attrib
        if kind == "StrategyExecution":
            executions += 1
        elif kind == "GovernancePolicy":
            lots = [x.text for x in e if local(x.tag) == "lots"]
        elif kind == "ReinjectionDecision":
            text = next((t.get("value") for t in e if local(t.tag) == "taggedValue" and t.get("tag") == "reinjection:justification"), None)
            if text is not None:
                just[0] += 1
                just[1] += len(a.get("justification", "").split()) == len(text.split(" ; "))
        families = [x.text for x in e if local(x.tag) == "produces"]
        if families:
            produces[a.get("name")] = families
    return {"executions": executions, "lots": lots, "produces": produces,
            "justifications": {"avecJustification": just[0], "completes": just[1]}}


def referential(condition, name):
    """Lecture seule : décisions de réinjection, demandes de changement, coûts observés, coefficients de la politique."""
    xmi = RUNS / f"runs-{CAMPAIGN}-{condition}" / f"{name}.xmi"
    with REF.open_referential(xmi) as f:
        roots = list(ET.parse(f).getroot())
    names = {f"/{i}": e.attrib.get("name") for i, e in enumerate(roots)}
    stopped = {k: collections.defaultdict(set) for k in CONFLICTS}  # motif -> objet -> {statuts}
    requests = collections.defaultdict(set)  # objet -> concepts des demandes de changement
    observed = collections.defaultdict(dict)  # cycle -> stratégie -> coût observé
    policy = {}
    decisions = 0
    for e in roots:
        kind, a = local(e.tag), e.attrib
        if kind == "ReinjectionDecision":
            decisions += 1
            reason = a.get("reason", "accepted")
            if reason in stopped:
                oid = re.match(r"dec-([^@]+)@", a["name"]).group(1)
                stopped[reason][oid].add(a.get("status", "tentative"))
        elif kind == "ChangeRequest":
            m = re.match(r"(\w+) \(([^)]+)\)", a.get("changeReason", ""))
            c = re.match(r"réviser (\S+)", a.get("changeDescription", ""))
            if m and c:
                requests[m.group(2)].add(c.group(1))
        elif kind == "GovernancePolicy":
            policy = {k: a.get(k) for k in ("costLearning", "costTest", "costJustification", "budget", "validityThreshold")}
        elif kind == "GovernanceDecision":
            t = int(a["cycle"])
            for x in e:
                if local(x.tag) == "evaluations" and "observedCost" in x.attrib:
                    observed[t][names.get(x.attrib.get("strategy"), x.attrib.get("strategy"))] = float(x.attrib["observedCost"])
    conflicts = {k: {o: sorted(s) for o, s in sorted(v.items())} for k, v in stopped.items()}
    concepts = {k: sorted({c for o in v for c in requests.get(o, ())}) for k, v in stopped.items()}
    return {"xmi": xmi, "decisions": decisions, "conflicts": conflicts, "concepts": concepts, "observed": observed, "policy": policy}


def proxy_from_output(run, policy, attributes):
    """Coût proxy recalculé depuis la sortie du run (même formule qu'E3Run.proxyCost), par cycle et par stratégie exécutée."""
    a = [f32(policy["costLearning"]), f32(policy["costTest"]), f32(policy["costJustification"])]
    out, rows = {}, 0
    for c in run["cycles"]:
        t = c["cycle"]
        out[t] = {s: a[0] * attributes.get(s, 1) * rows + a[1] * c["strategies"][s]["testsRequested"]
                  + a[2] * c["strategies"][s]["justifications"] for s in c["configuration"]["strategies"]}
        rows += c["inscriptions"]
    return out


def maintenance(run, policy):
    return {c["cycle"]: f32(policy["costTest"]) * c["maintenance"]["tests"] + f32(policy["costJustification"])
            * c["maintenance"]["justifications"] for c in run["cycles"]}


def journal_rows(path):
    """Durée, octets avant et après compression, statut, par run, depuis le journal du lanceur."""
    out = {}
    if not path.exists():
        return out
    for line in path.read_text(encoding="utf-8").splitlines():
        m = re.match(r"(\S+) w(\d+) (\w+)/(\S+) (ok|ÉCHEC \([^)]*\)) (\d+) s.*?(?:; compressé, (\d+) -> (\d+) octets)?$", line)
        if m:
            out[(m.group(3), m.group(4))] = {"debut": m.group(1), "processus": int(m.group(2)), "statut": m.group(5).strip(),
                                             "secondes": int(m.group(6)),
                                             "octetsXmi": int(m.group(7)) if m.group(7) else None,
                                             "octetsGz": int(m.group(8)) if m.group(8) else None}
    return out


def archived_replays(root):
    """Runs archivés parce que leur arbre était modifié (results/G2/E3G2-blanc-arbre-modifie), contre leur rejeu : JSON (cycles et
    résumé) et décisions, comme g2_non_regression.py ; empreintes des référentiels ; lignes du XMI qui ne diffèrent que par l'ordre
    des références d'un attribut multivalué. Lecture des décisions, sans rejeu de P_θ (réserve de S6)."""
    nr = module("g2_non_regression")
    out = {}
    for f in sorted((root / "results/G2" / f"{CAMPAIGN}-arbre-modifie").glob("*/*.json")):
        c, name = f.parent.name, f.stem
        old, new = json.loads(f.read_text(encoding="utf-8")), json.loads((root / "results/G2" / CAMPAIGN / c / f.name).read_text(encoding="utf-8"))
        diffs = []
        nr.compare(old.get("cycles"), new.get("cycles"), "cycles", diffs)
        nr.compare(old.get("summary"), new.get("summary"), "summary", diffs)
        xa = RUNS / f"runs-{CAMPAIGN}-arbre-modifie-{c}" / f"{name}.xmi"
        xb = RUNS / f"runs-{CAMPAIGN}-{c}" / f"{name}.xmi"
        da, db = nr.decisions(xa), nr.decisions(xb)
        la, lb = REF.read_referential_text(xa).split("\n"), REF.read_referential_text(xb).split("\n")
        order_only, other, attributes = 0, 0, collections.Counter()
        for x, y in zip(la, lb):
            if x == y:
                continue
            px, py = re.findall(r'(\w+)="([^"]*)"', x), re.findall(r'(\w+)="([^"]*)"', y)
            differing = [(k, v, w) for (k, v), (_, w) in zip(px, py) if v != w]
            if len(px) == len(py) and differing and all(sorted(v.split()) == sorted(w.split()) for _, v, w in differing):
                order_only += 1
                attributes.update(k for k, _, _ in differing)
            else:
                other += 1
        out[f"{c}/{name}"] = {
            "arbreModifieAncien": old["metadata"]["gitWorkingTreeModified"], "arbreModifieRejeu": new["metadata"]["gitWorkingTreeModified"],
            "commits": [old["metadata"]["gitCommit"][:7], new["metadata"]["gitCommit"][:7]],
            "ecartsJson": len(diffs), "decisions": [len(da), len(db)], "decisionsDifferentes": sum(1 for k in set(da) | set(db) if da.get(k) != db.get(k)),
            "empreintesIdentiques": old["metadata"]["configuration"]["referentielSha256"] == new["metadata"]["configuration"]["referentielSha256"],
            "lignesXmi": [len(la), len(lb)], "lignesDifferantParOrdreSeulement": order_only, "autresLignesDifferentes": other,
            "attributsDOrdreVariable": dict(attributes)}
    return out


def compare(root, previous, runs):
    """Comparaison descriptive avec un essai antérieur (même noms de runs), à partir de son rapport et de ses sorties."""
    old = json.loads((root / "results/G2" / f"{previous}-rapport.json").read_text(encoding="utf-8"))["runs"]
    out = {"essai": previous}
    for k, v in runs.items():
        o = old.get(k)
        if o is None:
            continue
        out[k] = {"budget": [o["budget"], v["budget"]],
                  "strategiesParCycle": [[len(x) for x in o["strategiesParCycle"]], [len(x) for x in v["strategiesParCycle"]]],
                  "Q4v": [o["Q4v_1_8"], v["Q4v_1_8"]], "Q3": [o["Q3"], v["Q3"]], "Q4": [o["Q4"], v["Q4"]],
                  "coutAvecMaintenance": [o["coutProxyAvecMaintenance"], v["coutProxyAvecMaintenance"]],
                  "limite": [o["limiteBudget"], v["limiteBudget"]], "decisions": [o["decisions"], v["decisions"]],
                  "arretsParMotif": [o["arretsParMotif"], v["arretsParMotif"]], "durcissements": [o["durcissements"], v["durcissements"]],
                  "octetsXmi": [(o.get("journal") or {}).get("octetsXmi"), (v.get("journal") or {}).get("octetsXmi")],
                  "octetsGz": [(o.get("journal") or {}).get("octetsGz"), (v.get("journal") or {}).get("octetsGz")],
                  "secondes": [(o.get("journal") or {}).get("secondes"), (v.get("journal") or {}).get("secondes")]}
    return out


def estimate(root, runs):
    """Estimation de la campagne E3G2 (16 cycles, 155 runs, 3 processus) à partir de l'essai à blanc (8 cycles), sans autre run.

    Deux modèles d'extrapolation de 8 à 16 cycles, tirés des seules tailles des fenêtres : (a) durée et taille proportionnelles au
    nombre d'inscriptions des fenêtres jouées ; (b) proportionnelles à la somme, sur les cycles, des inscriptions déjà vues (travail
    d'apprentissage u de C6-1, qui croît avec l'historique). Inscriptions de 2013 : sorties de l'essai ; de 2014 : manifeste du jeu
    S2-g15 (statistique de génération, identique pour S0 : les fenêtres gardent leurs inscriptions). Les durées sont celles du journal,
    mesurées avec 3 processus en parallèle ; elles ne valent que comme ordre de grandeur.
    """
    campagne = module("g2_campagne")
    units = campagne.e3g2()
    first = next(iter(sorted((root / "results/G2" / CAMPAIGN / "M4").glob("*.json"))))
    y2013 = [c["inscriptions"] for c in json.loads(first.read_text(encoding="utf-8"))["cycles"]]
    manifest = json.loads((RUNS / "data" / "S2-g15" / "manifest.json").read_text(encoding="utf-8"))
    y2014 = [manifest["statistics"]["perCycle"][str(t)]["inscriptions"] for t in range(9, 17)]
    windows = y2013 + y2014
    seen = [sum(windows[:t]) for t in range(1, 17)]
    factors = {"a": sum(windows) / sum(y2013), "b": sum(seen) / sum(seen[:8])}
    by_method = collections.defaultdict(list)
    for v in runs.values():
        if v["journal"]:
            by_method["M4" if v["methode"] == "M4" else v["methode"]].append(v["journal"])
    mean = {m: {"secondes": sum(j["secondes"] for j in js) / len(js), "octetsGz": sum(j["octetsGz"] for j in js) / len(js),
                "octetsXmi": sum(j["octetsXmi"] for j in js) / len(js)} for m, js in by_method.items()}
    count = collections.Counter("M4" if u["method"] == "M4" else u["method"] for u in units)
    out = {"runs": dict(count), "inscriptions2013": y2013, "inscriptions2014": y2014, "facteurs8a16": factors,
           "moyennesParMethodeSur8Cycles": mean}
    for model, f in factors.items():
        seconds = sum(count[m] * mean[m]["secondes"] * f for m in count)
        out[f"modele_{model}"] = {"heuresDeRunCumulees": seconds / 3600, "heuresMurAvec3Processus": seconds / 3600 / 3,
                                  "goReferentielsCompresses": sum(count[m] * mean[m]["octetsGz"] * f for m in count) / 1e9,
                                  "moReferentielNonCompresseMax": max(mean[m]["octetsXmi"] for m in mean) * f / 1e6}
    base = (RUNS / "h2" / "S2-g15" / "oulad.mv.db").stat().st_size
    out["goCopiesH2"] = {"S2": 5 * 3 * base / 1e9, "S4": 3 * base / 1e9,
                         "note": "une copie par processus et par graine sous S2, par processus sous S4 ; S0 a déjà ses copies"}
    return out


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    root = pathlib.Path(argv[1])
    journal = pathlib.Path(argv[argv.index("--journal") + 1]) if "--journal" in argv else root / "results/G2" / CAMPAIGN / "journal.txt"
    g2 = json.loads((root / "config/g2.json").read_text(encoding="utf-8"))
    attributes = g2["attributsLus"]
    jr = journal_rows(journal)
    runs = {}
    for c in CONDITIONS:
        for f in sorted((root / "results/G2" / CAMPAIGN / c).glob("*.json")):
            run = json.loads(f.read_text(encoding="utf-8"))
            ref = referential(c, f.stem)
            conf = run["metadata"]["configuration"]
            if REF.referential_sha256(ref["xmi"]) != conf["referentielSha256"]:
                raise SystemExit(f"empreinte différente : {ref['xmi']}")
            q4v, detail = Q4V.from_run(run, 1, CYCLES)
            recomputed = proxy_from_output(run, ref["policy"], attributes)
            gaps = [abs(recomputed[t][s] - v) for t, row in ref["observed"].items() for s, v in row.items() if s in recomputed.get(t, {})]
            # Sans contrôleur (M1), aucune décision de gouvernance n'enregistre de coût observé : le coût est celui recalculé.
            cost_source = "référentiel" if ref["observed"] else "sortie du run"
            observed_total = (sum(v for t, row in ref["observed"].items() for s, v in row.items()
                                  if s in run["cycles"][t - 1]["configuration"]["strategies"]) if ref["observed"]
                              else sum(v for row in recomputed.values() for v in row.values()))
            per_cycle_m = maintenance(run, ref["policy"])
            m_total = sum(per_cycle_m.values())
            gov = [x.get("governance") for x in run["cycles"]]
            positions = [g["position"] for g in gov] if all(gov) else None
            moves = [(g["position"], g["nextPosition"]) for g in gov] if all(gov) else []
            q1 = all(x["Q1"]["consistent"] for x in run["cycles"]) and not any(x["Q1"]["newlyUnsatisfiable"] for x in run["cycles"])
            s = run["summary"]
            row = {
                "condition": c, "methode": conf["method"], "graine": conf["dataSeed"], "replique": conf["replica"],
                "gitCommit": run["metadata"]["gitCommit"], "gitWorkingTreeModified": run["metadata"]["gitWorkingTreeModified"],
                "cycles": len(run["cycles"]), "budget": conf["budget"],
                "coefficients": ref["policy"],
                "Q1sur": q1, "Q3": s["Q3jaccard"], "Q3retrogradations": s["Q3demotions"], "Q3battements": s["Q3flapping"],
                "Q4": s["Q4"], "Q4evalues": s["Q4evaluated"], "Q4v_1_8": q4v,
                "Q4vParCycle": {d["cycle"]: [d["valid"], d["evaluated"]] for d in detail},
                "precisionPredictions": s["Q4assertionsPrecision"],
                "strategiesParCycle": [x["configuration"]["strategies"] for x in run["cycles"]],
                "positions": positions,
                "durcissements": sum(1 for p, n in moves if n > p), "relachements": sum(1 for p, n in moves if n < p),
                "cyclesEnPosition3": sum(1 for p in positions or [] if p == 3),
                "coutProxyStrategies": observed_total, "sourceDuCout": cost_source, "maintenance": m_total,
                "coutProxyAvecMaintenance": observed_total + m_total,
                "coutParCycle": {t: {"strategies": sum(recomputed[t].values()), "maintenance": per_cycle_m[t]} for t in sorted(recomputed)},
                "limiteBudget": 1.10 * CYCLES * conf["budget"],
                "ecartMaxCoutRecalcule": max(gaps) if gaps else None,
                "decisions": ref["decisions"],
                "arretsParMotif": {k: len(v) for k, v in ref["conflicts"].items()},
                "objetsArretes": ref["conflicts"], "conceptsDesDemandes": ref["concepts"],
                "journal": jr.get((c, f.stem)),
            }
            if conf["method"] == "M4" and conf["replica"] == 0:
                counts, concepts = TRACES.check_s1(ref["xmi"])
                row["controleS1"] = {**counts, "concepts": concepts}
            row["traces"] = traces(ref["xmi"])
            runs[f"{c}/{f.stem}"] = row
    m4 = {k: v for k, v in runs.items() if v["condition"] == "M4"}

    def pair(comp, key):
        out = {}
        for k, v in m4.items():
            other = runs.get(k.replace("M4/S0-M4", f"{comp}/S0-{'M4' if comp == 'AA' else comp}") + ("-r1" if comp == "AA" else ""))
            if other is not None:
                out[f"g{v['graine']}"] = v[key] - other[key]
        return out

    report = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip(),
        "campagne": CAMPAIGN, "cycles": CYCLES, "criteres": "section 4 de docs/G2-criteres.md (D5-26)",
        "reserveS6": "référentiels lus, jamais rejoués (ni P_θ, ni algorithme 2)",
        "runs": runs,
        "K3-surete": {"runs": len(runs), "nonSurs": [k for k, v in runs.items() if not v["Q1sur"]]},
        "K3-budget": {k: {"coutStrategies": v["coutProxyStrategies"], "coutAvecMaintenance": v["coutProxyAvecMaintenance"],
                          "limite": v["limiteBudget"], "sousLaLimiteSansM": v["coutProxyStrategies"] <= v["limiteBudget"],
                          "sousLaLimiteAvecM": v["coutProxyAvecMaintenance"] <= v["limiteBudget"]} for k, v in m4.items()},
        "lecturesD5-31": {"K3-budget": "maintenance comprise (sousLaLimiteAvecM)",
                          "K3-exercice": "conflit sur chaque run de M4 ; durcissement exigé sur l'ensemble des runs M4 de S2 et S4, absents de "
                                         "l'essai à blanc (S0 seul) : durcissements de S0 rapportés sans seuil ; conflits des cycles 9 à 16 "
                                         "hors de l'essai (2013)"},
        "K3-exercice": {k: {"arretsParMotif": v["arretsParMotif"], "concepts": v["conceptsDesDemandes"], "durcissements": v["durcissements"],
                            "relachements": v["relachements"]} for k, v in m4.items()},
        "Q4v": {"parRun": {k: v["Q4v_1_8"] for k, v in runs.items()}, "M4-M1": pair("M1", "Q4v_1_8"), "M4-M3": pair("M3", "Q4v_1_8"),
                "M4-AA": pair("AA", "Q4v_1_8"), "note": "2013 seulement, sans test : K3-gain se lit sur 2014"},
        "Q3": {"parRun": {k: v["Q3"] for k, v in runs.items()}, "M4-M1": pair("M1", "Q3"), "M4-M3": pair("M3", "Q3"),
               "M4-AA": pair("AA", "Q3")},
        "positionDurcie": {k: v["cyclesEnPosition3"] for k, v in runs.items() if v["positions"] is not None},
        "commitsDesRuns": sorted({v["gitCommit"] for v in runs.values()}),
        "arbreModifie": sorted(k for k, v in runs.items() if v["gitWorkingTreeModified"]),
        "rejeuxApresArbreModifie": archived_replays(root),
        "estimationCampagne": estimate(root, runs),
        "coutSansG": ("sans le lot G, le coût observé est le nombre d'appels au raisonneur, qui peut varier d'un appel d'un run à l'autre "
                      "(D5-32, D5-35 ; décision de l'auteur du 08/11/2026 : « Oui, poursuivre ») : le coût de l'ablation « sans G », et sa "
                      "sélection, en dépendent ; les autres conditions ont le lot G (coût proxy sur les tests demandés)"),
    }
    if "--precedent" in argv:
        report["comparaisonAvecPrecedent"] = compare(root, argv[argv.index("--precedent") + 1], runs)
    out = root / "results/G2" / f"{CAMPAIGN}-rapport.json"
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for k, v in runs.items():
        print(f"{k:16} Q1 {v['Q1sur']} Q3 {v['Q3']:.3f} Q4v {v['Q4v_1_8']:.2f} pos {v['positions']} durc {v['durcissements']} "
              f"coût {v['coutProxyStrategies']:.1f}+{v['maintenance']:.1f}/{v['limiteBudget']:.1f} arrêts {v['arretsParMotif']}")
    print("écrit", out)


if __name__ == "__main__":
    main(sys.argv)
