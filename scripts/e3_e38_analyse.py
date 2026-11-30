"""E3.8 : volet « mécanismes » (docs/E3-plan-experimentation.md, section 5 ; attendus de docs/E3-criteres.md).
Quatre analyses descriptives, sans seuil de verdict.

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e38_analyse.py

- E3.8a, validité des critères : runs M0 instrumentés (results/E3/E3.8a/runs, D3-26). Corrélations de Spearman de V(s, t)
  (part des classes retenues valides sur t+1 … t+2, règle de Q4) avec C_coh, C_cov, C_stab, U et q̄ ; contraste
  ρ(U, V) − ρ(q̄, V) avec un IC bootstrap à 95 % qui rééchantillonne les graines ; mêmes mesures par famille et sur les
  seuls confirmés ; sous S1–S3, variation de C_coh, C_stab et U entre [c*−3, c*−1] et [c*+1, c*+3] pour les
  stratégies sensibles aux clics (s1a, s6a) et pour les autres (s1b, s4a, s6b).
- E3.8b, exploration et exploitation : runs M4 (E3.3) et variantes d'E3.4. Configurations distinctes, exécutions par
  stratégie, durée de l'exploration initiale, part des choix dus au bonus (sélection S^exploit recalculée à partir des
  estimations enregistrées, en retirant b de l'indice, admissibilité inchangée), réessais après alarme.
- E3.8c, admissibilité seule : plan 2 × 2 (M4, Aeta, Awcoh, Acoh) sur S0, S2, S4, graines 0 à 4. Exclusions, durée,
  stratégies exclues, réadmissions et délai, comparés à la borne m* de la prop. 6.4 (calcul sur la formule).
- E3.8d, signaux et conflits : sur chaque référentiel (XMI) ; signaux de révision et d'inadéquation (déf. 6.4, fenêtre
  W), conflits entre connaissances acquises (déf. 6.12), conflits chroniques (déf. 6.13), battements (déf. 6.14,
  Q3flapping), ChangeRequest émises.
Sorties : results/E3/E3.8-mecanismes.json, results/E3/E3.8-mecanismes.md.
"""
import datetime
import json
import math
import os
import pathlib
import random
import re
import statistics
import subprocess
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
E3 = ROOT / "results" / "E3"
LOCAL = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-e3" / "runs"
C_STAR = 9
SENSITIVE = ["s1a", "s6a"]
OTHERS = ["s1b", "s4a", "s6b"]
BOOTSTRAP = 2000
BOOTSTRAP_SEED = 20261103


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def read_json(p):
    return json.loads(pathlib.Path(p).read_text(encoding="utf-8"))


def config(name):
    text = (ROOT / "config" / name).read_text(encoding="utf-8")
    return json.loads("\n".join(l for l in text.splitlines() if not l.strip().startswith("//")))


def runs_in(directory):
    out = {}
    for p in sorted(pathlib.Path(directory).glob("*.json")):
        parts = p.stem.split("-")
        if len(parts) != 3 or not parts[2].startswith("g"):
            continue
        out[(parts[0], parts[1], int(parts[2][1:]))] = p
    return out


def ranks(xs):
    order = sorted(range(len(xs)), key=lambda i: xs[i])
    r = [0.0] * len(xs)
    i = 0
    while i < len(order):
        j = i
        while j + 1 < len(order) and xs[order[j + 1]] == xs[order[i]]:
            j += 1
        for k in range(i, j + 1):
            r[order[k]] = (i + j) / 2 + 1
        i = j + 1
    return r


def spearman(xs, ys):
    if len(xs) < 3:
        return None
    rx, ry = ranks(xs), ranks(ys)
    mx, my = statistics.fmean(rx), statistics.fmean(ry)
    sxy = sum((a - mx) * (b - my) for a, b in zip(rx, ry))
    sx = math.sqrt(sum((a - mx) ** 2 for a in rx))
    sy = math.sqrt(sum((b - my) ** 2 for b in ry))
    return None if sx == 0 or sy == 0 else sxy / (sx * sy)


def med(vals):
    vals = [v for v in vals if v is not None]
    return statistics.median(vals) if vals else None


# ------------------------------------------------------------------ E3.8a

def e38a():
    directory = E3 / "E3.8a" / "runs"
    runs = runs_in(directory) if directory.exists() else {}
    if not runs:
        return {"available": False, "note": "runs M0 instrumentés absents (results/E3/E3.8a/runs)"}
    families = {s: v["famille"] for s, v in config("strategies-e3.json").items() if isinstance(v, dict) and "famille" in v}
    rows = []
    for (s, m, g), p in runs.items():
        d = read_json(p)
        for c in d["cycles"]:
            e = c.get("e38a")
            if not e:
                continue
            for st, crit in e["criteria"].items():
                val = e.get("validity", {}).get(st, {})
                rows.append({"scenario": s, "seed": g, "cycle": c["cycle"], "strategy": st, "family": families.get(st),
                             "coh": crit["coherence"], "cov": crit["coverage"], "stab": crit["stability"],
                             "U": crit["utility"], "q": crit["meanQuality"],
                             "V": val["valid"] / val["evaluated"] if val.get("evaluated") else None,
                             "Vconf": val["validConfirmed"] / val["evaluatedConfirmed"] if val.get("evaluatedConfirmed") else None})

    def correlations(sample, target):
        out = {}
        for k in ("coh", "cov", "stab", "U", "q"):
            pairs = [(r[k], r[target]) for r in sample if r[target] is not None and r[k] is not None
                     and not (k == "coh" and r["strategy"] == "s3")]
            out[k] = {"rho": spearman([a for a, _ in pairs], [b for _, b in pairs]), "n": len(pairs)}
        return out

    def contrast(sample, target):
        def value(rs):
            pu = [(r["U"], r[target]) for r in rs if r[target] is not None]
            a = spearman([x for x, _ in pu], [y for _, y in pu])
            b = spearman([r["q"] for r in rs if r[target] is not None], [r[target] for r in rs if r[target] is not None])
            return None if a is None or b is None else a - b

        point = value(sample)
        seeds = sorted({r["seed"] for r in sample})
        by_seed = {g: [r for r in sample if r["seed"] == g] for g in seeds}
        rng = random.Random(BOOTSTRAP_SEED)
        boots = []
        for _ in range(BOOTSTRAP):
            draw = [r for g in (rng.choice(seeds) for _ in seeds) for r in by_seed[g]]
            v = value(draw)
            if v is not None:
                boots.append(v)
        boots.sort()
        ci = [boots[int(0.025 * len(boots))], boots[int(0.975 * len(boots)) - 1]] if boots else None
        return {"value": point, "ci95": ci, "bootstrap": len(boots), "resampling": "graines (avec remise)"}

    out = {"available": True, "runs": len(runs), "pairs": len(rows),
           "pairsWithV": sum(1 for r in rows if r["V"] is not None),
           "all": {"spearman": correlations(rows, "V"), "contrast": contrast(rows, "V")},
           "confirmedOnly": {"spearman": correlations(rows, "Vconf"), "contrast": contrast(rows, "Vconf")},
           "byFamily": {}}
    for fam in sorted({r["family"] for r in rows if r["family"]}):
        sample = [r for r in rows if r["family"] == fam]
        out["byFamily"][fam] = {"pairsWithV": sum(1 for r in sample if r["V"] is not None),
                                "spearman": correlations(sample, "V"), "contrast": contrast(sample, "V")}
    # Sensibilité aux clics, S1–S3.
    sens = {}
    for group, members in (("sensibles", SENSITIVE), ("autres", OTHERS)):
        diffs = {k: [] for k in ("coh", "stab", "U")}
        for (s, m, g) in runs:
            if s not in ("S1", "S2", "S3"):
                continue
            for st in members:
                before = [r for r in rows if r["scenario"] == s and r["seed"] == g and r["strategy"] == st
                          and C_STAR - 3 <= r["cycle"] <= C_STAR - 1]
                after = [r for r in rows if r["scenario"] == s and r["seed"] == g and r["strategy"] == st
                         and C_STAR + 1 <= r["cycle"] <= C_STAR + 3]
                for k in diffs:
                    b = [r[k] for r in before if r[k] is not None]
                    a = [r[k] for r in after if r[k] is not None]
                    if a and b:
                        diffs[k].append(statistics.fmean(a) - statistics.fmean(b))
        sens[group] = {"strategies": members, **{k: {"medianChange": med(v), "n": len(v)} for k, v in diffs.items()}}
    out["clickSensitivity"] = sens
    rho_u = out["all"]["spearman"]["U"]["rho"]
    rho_q = out["all"]["spearman"]["q"]["rho"]
    out["expected"] = {"text": "si ρ(U, V) n'est pas supérieure à ρ(q̄, V), le mécanisme qu'invoque H3 n'est pas soutenu",
                       "rhoU": rho_u, "rhoQ": rho_q,
                       "supported": None if rho_u is None or rho_q is None else rho_u > rho_q,
                       "contrastCiExcludesZero": None if not out["all"]["contrast"]["ci95"]
                       else out["all"]["contrast"]["ci95"][0] > 0 or out["all"]["contrast"]["ci95"][1] < 0}
    cu, cq = out["confirmedOnly"]["spearman"]["U"]["rho"], out["confirmedOnly"]["spearman"]["q"]["rho"]
    out["expected"]["supportedConfirmed"] = None if cu is None or cq is None else cu > cq
    out["evaluableStrategies"] = sorted({r["strategy"] for r in rows if r["V"] is not None})
    out["cohValuesWhereV"] = sorted({r["coh"] for r in rows if r["V"] is not None and r["strategy"] != "s3"})
    out["limits"] = ["C_coh vaut 1 pour s3 (statistique) : s3 exclue de ρ(C_coh, V)",
                     "V n'est pas défini sur les 2 derniers cycles ni pour les prédictions et correspondances"]
    return out


# ------------------------------------------------------------------ E3.8b

def select(scores, index_of, budget, order):
    adm = [x for x in scores if x["admissible"]]
    adm.sort(key=lambda x: (-index_of(x), order.index(x["strategy"])))
    out, total = [], 0.0
    for x in adm:
        if not out or total + x["estimatedCost"] <= budget:
            out.append(x["strategy"])
            total += x["estimatedCost"]
    return out


def e38b(m4runs, variants):
    out = {}
    sanity = [0, 0]
    for label, runs in [("M4", m4runs)] + [(v, r) for v, r in variants.items() if v in ("Xi0", "Xi005", "Xi08")]:
        per = []
        for key, p in runs.items():
            d = read_json(p)
            conf = d["metadata"]["configuration"]
            order = list(conf["aprioriCosts"].keys())
            budget = conf["budget"]
            cycles = d["cycles"]
            configs = [tuple(c["configuration"]["strategies"]) for c in cycles]
            executions = {s: sum(1 for x in configs if s in x) for s in order}
            seen, explored = set(), None
            for c in cycles:
                seen |= set(c["configuration"]["strategies"])
                if explored is None and seen == set(order):
                    explored = c["cycle"]
            differ, extra, chosen = 0, 0, 0
            for c in cycles:
                sc = c["governance"]["scores"]
                inf = float("inf")
                rec = select(sc, lambda x: inf if x["index"] is None else x["index"], budget, order)
                sanity[0] += 1
                sanity[1] += rec == c["governance"]["next"]
                exploit = select(sc, lambda x: inf if x["estimatedUtility"] is None else x["estimatedUtility"], budget, order)
                nxt = c["governance"]["next"]
                differ += set(nxt) != set(exploit)
                extra += len(set(nxt) - set(exploit))
                chosen += len(nxt)
            retries = 0
            L = conf["governance"]["L"]
            for i, c in enumerate(cycles):
                if c["governance"]["alarm"]:
                    for u in range(i, min(i + L, len(cycles))):
                        retries += len(set(cycles[u]["governance"]["next"]) - set(cycles[u]["configuration"]["strategies"]))
            per.append({"scenario": key[0], "seed": key[2], "distinctConfigurations": len(set(map(frozenset, configs))),
                        "executions": executions, "initialExploration": explored,
                        "bonusDecisionShare": differ / len(cycles), "bonusStrategyShare": extra / chosen if chosen else None,
                        "retriesAfterAlarm": retries})
        out[label] = {
            "runs": len(per),
            "distinctConfigurations": med(r["distinctConfigurations"] for r in per),
            "initialExplorationMedian": med(r["initialExploration"] for r in per),
            "initialExplorationCensored": sum(1 for r in per if r["initialExploration"] is None),
            "bonusDecisionShareMedian": med(r["bonusDecisionShare"] for r in per),
            "bonusStrategyShareMedian": med(r["bonusStrategyShare"] for r in per),
            "retriesAfterAlarmTotal": sum(r["retriesAfterAlarm"] for r in per),
            "executionsMedian": {s: med(r["executions"][s] for r in per) for s in (per[0]["executions"] if per else {})},
            "perRun": per}
    out["selectionRecomputedFromScores"] = f"{sanity[1]}/{sanity[0]}"
    out["note"] = ("S^exploit : indice = Ū (b retiré), +∞ pour une stratégie jamais exécutée ; admissibilité et coûts"
                   " estimés enregistrés inchangés ; sous ξ = 0, b = 0 sauf N(t) ≤ 1, et l'admissibilité change aussi")
    return out


# ------------------------------------------------------------------ E3.8c

def m_star(eta, xi, decay, floor):
    v = math.log(eta * eta / (4 * xi * (1 - decay) * math.log(1 + floor))) / math.log(1 / decay)
    return max(0.0, v)


def e38c(m4runs, variants):
    gc = config("gouvernance-e3.json")
    eta, xi, gnom, gbas = gc["etaCoh"], gc["xi"], gc["gammaNom"], gc["gammaBas"]
    out = {"bound": {"mStarGammaNom": m_star(eta, xi, gnom, gnom), "mStarGammaBas": m_star(eta, xi, gbas, gbas),
                     "mStarVariable": m_star(eta, xi, gnom, gbas),
                     "parameters": {"etaCoh": eta, "xi": xi, "gammaNom": gnom, "gammaBas": gbas},
                     "note": "calcul sur la formule de la prop. 6.4, pas une mesure"}}
    plan = {"M4": {k: v for k, v in m4runs.items() if k[0] in ("S0", "S2", "S4") and k[2] <= 4}}
    for v in ("Aeta", "Awcoh", "Acoh"):
        plan[v] = variants.get(v, {})
    for label, runs in plan.items():
        exclusions, streaks, readmissions, delays, excluded = 0, [], 0, [], {}
        for key, p in runs.items():
            d = read_json(p)
            cycles = d["cycles"]
            current = {}
            for c in cycles:
                for x in c["governance"]["scores"]:
                    s = x["strategy"]
                    if not x["admissible"]:
                        exclusions += 1
                        excluded[s] = excluded.get(s, 0) + 1
                        current[s] = current.get(s, 0) + 1
                    elif current.get(s):
                        readmissions += 1
                        delays.append(current[s])
                        streaks.append(current[s])
                        current[s] = 0
            streaks += [v for v in current.values() if v]
        out[label] = {"runs": len(runs), "exclusions": exclusions, "excludedStrategies": dict(sorted(excluded.items())),
                      "exclusionStreakMedian": med(streaks), "exclusionStreakMax": max(streaks) if streaks else None,
                      "readmissions": readmissions, "readmissionDelayMax": max(delays) if delays else None,
                      "withinBound": all(dl <= out["bound"]["mStarGammaNom"] for dl in delays)}
    out["expected"] = "l'admissibilité agit peu sur un horizon court (section 6.6.3)"
    return out


# ------------------------------------------------------------------ E3.8d

XSI = "{http://www.w3.org/2001/XMLSchema-instance}type"


def signals(xmi, base, window):
    """Signaux (déf. 6.4) à partir des rejets (V1e) et (V2) enregistrés et de leurs justifications ; conflits acquis."""
    kids = list(ET.parse(xmi).getroot())
    expert = next((i for i, k in enumerate(kids) if k.tag.endswith("Ontology") and k.get("name") == "expert"), None)
    rejections, acquired, change_requests = [], 0, {"proposed": 0, "accepted": 0}
    for k in kids:
        tag = k.tag.split("}")[-1]
        if tag == "ChangeRequest":
            change_requests[k.get("status", "proposed")] = change_requests.get(k.get("status", "proposed"), 0) + 1
        if tag != "ReinjectionDecision":
            continue
        reason = k.get("reason")
        if reason == "acquiredConflict":
            acquired += 1
        if reason not in ("domainConflict", "dataConflict"):
            continue
        unit = kids[int(k.get("knowledge").strip("/"))]
        strategy = unit.get("name").split("-")[0]
        axioms = set()
        for ref in (k.get("justification") or "").split():
            m = re.match(r"/(\d+)/@element\.(\d+)", ref)
            if m and int(m.group(1)) == expert:
                el = list(kids[expert])[int(m.group(2))]
                axioms.add(el.get("name"))
        if axioms:
            rejections.append((strategy, int(k.get("cycle")), frozenset(axioms)))
    found = {}
    cycles = sorted({c for _, c, _ in rejections})
    for t in cycles:
        win = [r for r in rejections if t - window + 1 <= r[1] <= t]
        j = {}
        for s, _, axs in win:
            for a in axs:
                j.setdefault(a, set()).add(s)
        for a, ss in j.items():
            ss = sorted(ss)
            revision = any(base.get(x, x) != base.get(y, y) for i, x in enumerate(ss) for y in ss[i + 1:])
            prev = found.get(a)
            found[a] = {"revision": (prev or {}).get("revision", False) or revision,
                        "strategies": sorted(set((prev or {}).get("strategies", [])) | set(ss))}
    return {"rejectionsWithExpertJustification": len(rejections),
            "revisionSignals": sum(1 for v in found.values() if v["revision"]),
            "inadequacySignals": sum(1 for v in found.values() if not v["revision"]),
            "signalledAxioms": dict(sorted(found.items())), "acquiredConflicts": acquired,
            "changeRequests": change_requests}


def e38d():
    gc = config("gouvernance-e3.json")
    window = gc["W"]
    base = {s: v["base"] for s, v in config("strategies-e3.json").items() if isinstance(v, dict) and "base" in v}
    reexec = runs_in(E3 / "E3.6" / "reexec" / "runs") if (E3 / "E3.6" / "reexec" / "runs").exists() else {}
    table, missing = {}, []
    for directory in (E3 / "E3.3" / "runs", E3 / "E3.4" / "runs"):
        for key, p in runs_in(directory).items():
            s, m, g = key
            d = read_json(reexec[key]) if key in reexec else read_json(p)
            xmi = LOCAL / f"{s}-{m}-g{g}.xmi"
            if not xmi.exists():
                missing.append(xmi.name)
                continue
            sig = signals(xmi, base, window)
            sig["flapping"] = d["summary"]["Q3flapping"]
            table.setdefault(s, {}).setdefault(m, []).append(sig)
    summary = {}
    for s, methods in sorted(table.items()):
        summary[s] = {}
        for m, rows in sorted(methods.items()):
            summary[s][m] = {"runs": len(rows),
                             "revisionSignals": sum(r["revisionSignals"] for r in rows),
                             "inadequacySignals": sum(r["inadequacySignals"] for r in rows),
                             "runsWithRevisionSignal": sum(1 for r in rows if r["revisionSignals"]),
                             "acquiredConflicts": sum(r["acquiredConflicts"] for r in rows),
                             "chronicConflicts": 0 if all(r["acquiredConflicts"] == 0 for r in rows) else None,
                             "flapping": sum(r["flapping"] for r in rows),
                             "changeRequestsProposed": sum(r["changeRequests"].get("proposed", 0) for r in rows),
                             "changeRequestsAccepted": sum(r["changeRequests"].get("accepted", 0) for r in rows),
                             "axioms": sorted({a for r in rows for a in r["signalledAxioms"]})}
    return {"window": window, "independence": "bases différentes (config/strategies-e3.json) ; aucune stratégie du"
            " catalogue ne lit d'objet acquis (connaissance de fond = O^e, schéma et données) : usesProducts faux",
            "chronic": "aucun conflit entre connaissances acquises (acquiredConflict) dans aucun référentiel : K_W est"
            " vide, aucun conflit chronique ni ArbitrationSignal possible",
            "changeRequestsNote": "accepted = révision de O^e de S4 (scénario) ; proposed = demandes de révision émises"
            " par l'algorithme 1 (conflits de domaine sur la structure)",
            "missingReferentiels": missing, "byScenarioMethod": summary,
            "expected": "des signaux de révision sous S4, aucun ou presque sous S0"}


def main():
    m4 = {k: v for k, v in runs_in(E3 / "E3.3" / "runs").items() if k[1] == "M4"}
    variants = {}
    for k, v in runs_in(E3 / "E3.4" / "runs").items():
        variants.setdefault(k[1], {})[k] = v
    out = {
        "metadata": {"experiment": "E3.8/mecanismes",
                     "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
                     "gitCommit": git("rev-parse", "HEAD"),
                     "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
                     "bootstrap": {"draws": BOOTSTRAP, "seed": BOOTSTRAP_SEED},
                     "note": "descriptif : aucun seuil ; les attendus écrits d'avance sont mis en regard"},
        "E3.8a": e38a(), "E3.8b": e38b(m4, variants), "E3.8c": e38c(m4, variants), "E3.8d": e38d()}
    (E3 / "E3.8-mecanismes.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    md = ["# E3.8 — mécanismes (descriptif)", ""]
    a = out["E3.8a"]
    if a["available"]:
        sp = a["all"]["spearman"]
        md += ["## E3.8a — validité des critères (runs M0 instrumentés)", "",
               f"{a['runs']} runs, {a['pairsWithV']} couples (s, t) avec V défini.", "",
               "| Prédicteur | ρ(·, V) tous retenus | n | ρ(·, V) confirmés |", "|---|---|---|---|"]
        for k, lab in (("coh", "C_coh (s3 exclue)"), ("cov", "C_cov"), ("stab", "C_stab"), ("U", "U"), ("q", "q̄")):
            r1, r2 = sp[k]["rho"], a["confirmedOnly"]["spearman"][k]["rho"]
            md.append(f"| {lab} | {'—' if r1 is None else f'{r1:+.3f}'} | {sp[k]['n']} | {'—' if r2 is None else f'{r2:+.3f}'} |")
        def ctr(c):
            return "non défini" if c["value"] is None else \
                f"{c['value']:+.3f}, IC 95 % [{c['ci95'][0]:+.3f} ; {c['ci95'][1]:+.3f}]"

        md += ["", f"Stratégies où V est défini : {', '.join(a['evaluableStrategies'])} ; C_coh y est constant"
                   f" ({a['cohValuesWhereV']}), d'où ρ(C_coh, V) non défini.",
               "", f"Contraste ρ(U, V) − ρ(q̄, V) (bootstrap sur les graines, {a['all']['contrast']['bootstrap']} tirages) :"
                   f" tous retenus {ctr(a['all']['contrast'])} ; confirmés seuls {ctr(a['confirmedOnly']['contrast'])}.",
               f"Attendu : {a['expected']['text']} — soutenu (tous retenus) : {a['expected']['supported']} ;"
               f" sur les confirmés seuls : {a['expected']['supportedConfirmed']}.", "",
               "| Famille | Couples avec V | ρ(C_cov, V) | ρ(C_stab, V) | ρ(U, V) | ρ(q̄, V) | Contraste |",
               "|---|---|---|---|---|---|---|"]
        for fam, v in a["byFamily"].items():
            if not v["pairsWithV"]:
                continue
            r = {k: v["spearman"][k]["rho"] for k in ("cov", "stab", "U", "q")}
            md.append(f"| {fam} | {v['pairsWithV']} | " + " | ".join("—" if x is None else f"{x:+.3f}" for x in r.values())
                      + f" | {ctr(v['contrast'])} |")
        cs = a["clickSensitivity"]
        md += ["", "Sensibilité aux clics (S1–S3, variation médiane entre [c*−3, c*−1] et [c*+1, c*+3]) : "
               + " ; ".join(f"{g} ({', '.join(v['strategies'])}) : ΔU = {v['U']['medianChange']:+.4f},"
                            f" ΔC_stab = {v['stab']['medianChange']:+.4f}, ΔC_coh = {v['coh']['medianChange']:+.4f}"
                            for g, v in cs.items()) + ".", ""]
    b = out["E3.8b"]
    md += ["## E3.8b — exploration et exploitation", "",
           "| Méthode | Runs | Config. distinctes | Exploration initiale (médiane ; censurés) | Part des décisions dues au bonus | Part des stratégies dues au bonus | Réessais après alarme |",
           "|---|---|---|---|---|---|---|"]
    for lab in ("M4", "Xi0", "Xi005", "Xi08"):
        if lab in b:
            r = b[lab]
            md.append(f"| {lab} | {r['runs']} | {r['distinctConfigurations']} | {r['initialExplorationMedian']} ;"
                      f" {r['initialExplorationCensored']} | {r['bonusDecisionShareMedian']} | {r['bonusStrategyShareMedian']} |"
                      f" {r['retriesAfterAlarmTotal']} |")
    md += ["", f"Sélection recalculée à partir des estimations enregistrées : {b['selectionRecomputedFromScores']}.", ""]
    c = out["E3.8c"]
    md += ["## E3.8c — admissibilité seule (plan 2 × 2)", "",
           f"Borne de la prop. 6.4 (calcul) : m*(γ_nom) = {c['bound']['mStarGammaNom']:.1f}, m*(γ_bas) ="
           f" {c['bound']['mStarGammaBas']:.1f}.", "",
           "| Variante | Runs | Exclusions | Stratégies exclues | Durée max. | Réadmissions |", "|---|---|---|---|---|---|"]
    for lab in ("M4", "Aeta", "Awcoh", "Acoh"):
        r = c[lab]
        md.append(f"| {lab} | {r['runs']} | {r['exclusions']} | {r['excludedStrategies']} | {r['exclusionStreakMax']} |"
                  f" {r['readmissions']} |")
    dd = out["E3.8d"]
    md += ["", "## E3.8d — signaux et conflits", "", dd["chronic"], "",
           "| Scénario | Méthode | Runs | Signaux de révision | Signaux d'inadéquation | Battements | ChangeRequest proposées |",
           "|---|---|---|---|---|---|---|"]
    for s, methods in dd["byScenarioMethod"].items():
        for m, r in methods.items():
            if m in ("M0", "M1", "M3", "M4"):
                md.append(f"| {s} | {m} | {r['runs']} | {r['revisionSignals']} | {r['inadequacySignals']} | {r['flapping']} |"
                          f" {r['changeRequestsProposed']} |")
    (E3 / "E3.8-mecanismes.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print("[E3.8] écrit ; E3.8a", "disponible" if a["available"] else "absent", "; sélection recalculée",
          b["selectionRecomputedFromScores"])


if __name__ == "__main__":
    main()
