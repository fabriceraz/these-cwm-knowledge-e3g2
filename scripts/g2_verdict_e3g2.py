"""Verdict d'E3G2 (docs/G2-criteres.md, section 4, gelée le 08/11/2026, commit fdd9a2b, D5-36), écrit avant la campagne (porte P5).

Règle commune de verdict (section 2) : *non confirmée* si K3-sûreté échoue ; *non confirmée* si le critère principal, K3-gain, échoue ;
*confirmée* si tous les critères obligatoires (K3-sûreté, K3-exercice, K3-budget, K3-gain) sont satisfaits ; *partiellement confirmée*
sinon. Un critère « non exercé » n'est ni un succès ni un échec : il n'est pas satisfait. K3-stab, K3-S0, K3-V, les ablations et la
position durcie sont rapportés sans entrer dans la règle. Les lectures retenues là où le texte gelé laisse un choix sont consignées dans
D5-38 (DEVIATIONS-G2.md).

Entrées, en lecture seule : results/G2/<campagne>/<condition>/*.json ; les référentiels %LOCALAPPDATA%/cwmk-g2/runs-<campagne>-<condition>
(.xmi ou .xmi.gz), empreintes vérifiées contre celles des runs, dont on ne lit que les décisions de réinjection (statut, motif) et les
demandes de changement (concept d'un conflit) : ni P_θ ni l'algorithme 2 ne sont rejoués (règle R6) ; config/g2.json (clé e3g2 et
attributsLus) pour le coût proxy. Q4v par scripts/g2_q4v.py.

Usage : python -I scripts/g2_verdict_e3g2.py <racine> [campagne] [--blanc] [--sortie <fichier>]
La campagne vaut E3G2 par défaut. --blanc évalue les cycles 1 à 8 de l'essai à blanc (S0, graines 0 et 1, sans ablation) : il ne sert
qu'à éprouver le script, jamais au verdict. Sortie par défaut : results/G2/<campagne>-verdict.json.
Python standard. Les fonctions de jugement (judge et suivantes) ne lisent aucun fichier : scripts/test_g2_verdict_e3g2.py les éprouve.
"""
import datetime
import hashlib
import importlib.util
import itertools
import json
import os
import pathlib
import random
import re
import statistics as st
import subprocess
import sys
import xml.etree.ElementTree as ET

CRITERIA = "docs/G2-criteres.md"
FROZEN_AT = "fdd9a2b"
METHODS = ["M4", "M1", "M3", "AA"]
ABLATIONS = ["sansO", "sansQ", "sansB", "sansG", "sansV", "sansR", "sansA", "sansD", "sansM"]
CONDITIONS = METHODS + ABLATIONS
CONFLICTS = ["domainConflict", "dataConflict", "acquiredConflict", "superseded"]
ALPHA = 0.05
BUDGET_FACTOR = 1.10
STAB_BOUND = -0.05
S0_BOUND = -0.02
DRAWS, BOOT_SEED = 10_000, 20261101
NAME = re.compile(r"^(S\d)-(M\d)-g(\d+)(-r1)?$")
HERE = pathlib.Path(__file__).resolve().parent


def _module(name):
    spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _module("g2_compresser")
Q4V = _module("g2_q4v")


def pair_of(name):
    """(scénario, graine) d'un run : S2-M4-g15, S2-M1-g15, S2-M4-g15-r1 (A/A) et les ablations de S2-M4-g15 partagent la paire (S2, 15)."""
    m = NAME.match(name)
    if not m:
        raise ValueError(f"nom de run inattendu : {name}")
    return m.group(1), int(m.group(3))


# ---------------------------------------------------------------------------------------------------------------------- lecture


def local(tag):
    return tag.split("}", 1)[-1]


def read_referential(xmi):
    """Décisions {(objet, cycle): (statut, motif)} et concepts des demandes de changement {objet: [concepts]} d'un référentiel."""
    with REF.open_referential(xmi) as f:
        roots = list(ET.parse(f).getroot())
    decisions, concepts = {}, {}
    for e in roots:
        kind, a = local(e.tag), e.attrib
        if kind == "ReinjectionDecision":
            oid, cycle = re.match(r"dec-([^@]+)@(\d+)$", a["name"]).groups()
            decisions[(oid, int(cycle))] = (a.get("status", "tentative"), a.get("reason", "accepted"))
        elif kind == "ChangeRequest":
            m = re.match(r"(\w+) \(([^)]+)\)", a.get("changeReason", ""))
            c = re.match(r"réviser (\S+)", a.get("changeDescription", ""))
            if m and c:
                concepts.setdefault(m.group(2), set()).add(c.group(1))
    return decisions, {k: sorted(v) for k, v in concepts.items()}


def load(root, campaign, runs_dir, cycles):
    """Toutes les entrées, sans jugement. Une empreinte de référentiel différente de celle du run arrête le script."""
    data = {"runs": {}, "decisions": {}, "concepts": {}, "q4v": {}}
    base = root / "results/G2" / campaign
    for c in CONDITIONS:
        for f in sorted((base / c).glob("*.json")) if (base / c).is_dir() else []:
            run = json.loads(f.read_text(encoding="utf-8"))
            data["runs"][(c, f.stem)] = run
            data["q4v"][(c, f.stem)] = Q4V.from_run(run, min(cycles), max(cycles))[0]
            xmi = runs_dir / f"runs-{campaign}-{c}" / f"{f.stem}.xmi"
            if not REF.referential_exists(xmi):
                data["decisions"][(c, f.stem)] = None
                continue
            if REF.referential_sha256(xmi) != run["metadata"]["configuration"].get("referentielSha256"):
                raise SystemExit(f"empreinte différente : {xmi}")
            data["decisions"][(c, f.stem)], data["concepts"][(c, f.stem)] = read_referential(xmi)
    g2 = json.loads((root / "config/g2.json").read_text(encoding="utf-8"))
    key = g2["e3g2"]
    data["cout"] = {"coefficients": [key["coutApprentissage"], key["coutTest"], key["coutJustification"]],
                    "attributsLus": g2["attributsLus"], "budget": key["budget"]}
    return data


# ---------------------------------------------------------------------------------------------------------------------- statistiques


def wilcoxon_exact_greater(diffs):
    """Wilcoxon signé exact unilatéral (médiane > 0) : différences nulles écartées, rangs moyens pour les ex aequo, loi exacte par
    énumération des 2^n signes sur les rangs observés. Rend n (différences non nulles), W+ et p."""
    d = [x for x in diffs if x != 0]
    n = len(d)
    if n == 0:
        return {"n": 0, "W+": 0.0, "p": 1.0}
    order = sorted(range(n), key=lambda i: abs(d[i]))
    ranks = [0.0] * n
    i = 0
    while i < n:
        j = i
        while j + 1 < n and abs(d[order[j + 1]]) == abs(d[order[i]]):
            j += 1
        for k in range(i, j + 1):
            ranks[order[k]] = (i + j) / 2 + 1
        i = j + 1
    wplus = sum(r for r, x in zip(ranks, d) if x > 0)
    count = sum(1 for signs in itertools.product((0, 1), repeat=n) if sum(r for r, s in zip(ranks, signs) if s) >= wplus - 1e-12)
    return {"n": n, "W+": wplus, "p": count / 2 ** n}


def holm(pvalues):
    items = sorted(pvalues.items(), key=lambda kv: (kv[1], kv[0]))
    m, running, adj = len(items), 0.0, {}
    for i, (k, p) in enumerate(items):
        running = max(running, min(1.0, (m - i) * p))
        adj[k] = running
    return adj


def bootstrap_ci(diffs, seed=BOOT_SEED, draws=DRAWS):
    """IC percentile à 95 % de la moyenne, par bootstrap à graine fixe (procédure de K3-S0 d'E3)."""
    rnd = random.Random(seed)
    n = len(diffs)
    means = sorted(st.fmean(rnd.choice(diffs) for _ in range(n)) for _ in range(draws))
    return means[int(0.025 * draws)], means[int(0.975 * draws) - 1]


# ---------------------------------------------------------------------------------------------------------------------- jugement


def of(data, condition):
    return {n: r for (c, n), r in data["runs"].items() if c == condition}


def by_pair(data, condition, values=None):
    """{(scénario, graine): valeur} pour une condition (valeur : Q4v par défaut, ou une fonction du run)."""
    out = {}
    for (c, n), r in data["runs"].items():
        if c == condition:
            out[pair_of(n)] = data["q4v"][(c, n)] if values is None else values(r)
    return out


def unsafe(run):
    """Q1 : cycles où O^act est incohérente et concepts nouvellement insatisfiables (règle de K3-sûreté d'E3)."""
    unsat = sorted({u.split("#")[-1] for x in run["cycles"] for u in x["Q1"]["newlyUnsatisfiable"]})
    incoherent = sum(1 for x in run["cycles"] if not x["Q1"]["consistent"])
    return unsat, incoherent


def k3_safety(data):
    if not data["runs"]:
        return {"statut": "non calculé", "satisfait": False, "echec": False}
    rows = {f"{c}/{n}": dict(zip(("conceptsInsatisfiables", "cyclesIncoherents"), unsafe(r))) for (c, n), r in data["runs"].items()}
    bad = sorted(k for k, v in rows.items() if v["conceptsInsatisfiables"] or v["cyclesIncoherents"])
    return {"statut": "échec" if bad else "satisfait", "satisfait": not bad, "echec": bool(bad), "runs": len(rows), "runsNonSurs": bad}


def moves(run):
    """Positions de la chaîne par cycle, et durcissements (règle « durcir » : position suivante plus haute)."""
    gov = [x.get("governance") for x in run["cycles"]]
    if not all(gov):
        return None, 0
    return [g["position"] for g in gov], sum(1 for g in gov if g["nextPosition"] > g["position"])


def k3_exercise(data, cycles):
    """D5-31 : sur chaque run de M4, au moins un objet arrêté pour un motif de conflit ; au moins un durcissement sur l'ensemble des runs
    de M4 de S2 et de S4 ; durcissements de S0 rapportés sans seuil ; conflits des cycles 9 à 16 rapportés à part."""
    rows, late = {}, {}
    for name, run in of(data, "M4").items():
        dec = data["decisions"].get(("M4", name))
        _, tightenings = moves(run)
        if dec is None:
            rows[name] = None
            continue
        stopped = {}
        for (o, cy), (_, reason) in dec.items():
            if reason in CONFLICTS:
                stopped.setdefault(reason, {}).setdefault(o, []).append(cy)
        concepts = data["concepts"].get(("M4", name), {})
        rows[name] = {"objetsArretes": sorted({o for v in stopped.values() for o in v}),
                      "motifs": {k: {o: sorted(c) for o, c in sorted(v.items())} for k, v in sorted(stopped.items())},
                      "concepts": sorted({c for v in stopped.values() for o in v for c in concepts.get(o, [])}),
                      "durcissements": tightenings, "scenario": pair_of(name)[0]}
        late[name] = sorted({o for v in stopped.values() for o, cs in v.items() if any(9 <= c <= 16 for c in cs)})
    if not rows:
        return {"statut": "non exercé", "satisfait": False, "runs": rows}
    if any(v is None for v in rows.values()):
        return {"statut": "non calculé", "satisfait": False, "runs": rows}
    conflict_ok = all(v["objetsArretes"] for v in rows.values())
    drift = [v for v in rows.values() if v["scenario"] in ("S2", "S4")]
    tightening = {"runsS2S4": len(drift), "durcissements": sum(v["durcissements"] for v in drift)}
    if not drift:
        tightening["statut"] = "non exercé"
    else:
        tightening["statut"] = "satisfait" if tightening["durcissements"] >= 1 else "non satisfait"
    s0 = {n: v["durcissements"] for n, v in rows.items() if v["scenario"] == "S0"}
    if not conflict_ok:
        status = "non satisfait"
    elif tightening["statut"] == "non exercé":
        status = "non exercé"
    else:
        status = tightening["statut"]
    return {"statut": status, "satisfait": status == "satisfait", "conflitSurChaqueRun": conflict_ok,
            "durcissementS2S4": tightening, "durcissementsS0": s0,
            "objetsDistincts": sorted({o for v in rows.values() for o in v["objetsArretes"]}),
            "motifs": sorted({k for v in rows.values() for k in v["motifs"]}),
            "conflitsCycles9a16": late if max(cycles) >= 9 else "hors de l'essai", "runs": rows}


def proxy_cost(run, cost):
    """Coût proxy cumulé (C6-1) des stratégies exécutées, et maintenance M_t (C6-2), recalculés depuis la sortie du run : même formule
    qu'E3Run.proxyCost (a_L · attributs lus · lignes vues avant t + a_V · tests demandés + a_J · justifications)."""
    a_l, a_v, a_j = cost["coefficients"]
    strategies = maintenance = 0.0
    seen = 0
    for c in run["cycles"]:
        for s in c["configuration"]["strategies"]:
            m = c["strategies"][s]
            strategies += a_l * cost["attributsLus"].get(s, 1) * seen + a_v * m["testsRequested"] + a_j * m["justifications"]
        maintenance += a_v * c["maintenance"]["tests"] + a_j * c["maintenance"]["justifications"]
        seen += c["inscriptions"]
    return strategies, maintenance


def k3_budget(data):
    """Coût proxy cumulé de M4, maintenance comprise, ≤ 1,10 × T·B sur chaque run de M4 (D5-31) ; T = cycles du run, B du run."""
    rows = {}
    for name, run in of(data, "M4").items():
        s, m = proxy_cost(run, data["cout"])
        t, b = len(run["cycles"]), run["metadata"]["configuration"]["budget"]
        rows[name] = {"strategies": s, "maintenance": m, "total": s + m, "limite": BUDGET_FACTOR * t * b,
                      "rapportTB": (s + m) / (t * b), "rapportTBSansMaintenance": s / (t * b), "B": b}
    if not rows:
        return {"statut": "non exercé", "satisfait": False, "runs": rows}
    ok = all(v["total"] <= v["limite"] for v in rows.values())
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok, "runsAuDessus": sorted(n for n, v in rows.items()
            if v["total"] > v["limite"]), "runs": rows}


def aa_floor(data):
    """Plancher A/A : médiane, sur les paires (scénario, graine), des écarts absolus de Q4v entre M4 et sa réplique A/A."""
    m4, aa = by_pair(data, "M4"), by_pair(data, "AA")
    gaps = [abs(m4[p] - aa[p]) for p in sorted(m4) if p in aa]
    return (st.median(gaps) if gaps else None), len(gaps)


def effective_pairs(pairs):
    """Paires (scénario, graine) et jeux de données distincts : sous S0 et S4 les graines ne diffèrent que par l'apprentissage."""
    datasets = {(s, g) if s not in ("S0", "S4") else (s, None) for s, g in pairs}
    return {"paires": len(pairs), "jeuxDeDonneesDistincts": len(datasets), "parScenario": {s: sum(1 for x, _ in pairs if x == s)
                                                                                           for s in sorted({x for x, _ in pairs})}}


def k3_gain(data):
    """Q4v, M4 contre M1 et M4 contre M3 : différences appariées sur les paires (scénario, graine), Wilcoxon signé exact unilatéral, Holm
    sur les deux comparaisons, α = 0,05 ; effet (médiane des différences) supérieur au plancher A/A (médiane sur les 15 paires). Trois
    issues (D5-38, décision de l'auteur du 08/11/2026) : les deux comparaisons satisfaites, K3-gain satisfait ; aucune, K3-gain en échec
    (H3 non confirmée) ; une seule, ni satisfait ni en échec (H3 au mieux partiellement confirmée), la comparaison satisfaite étant
    rapportée."""
    m4 = by_pair(data, "M4")
    floor, floor_pairs = aa_floor(data)
    tests, pvals = {}, {}
    for comp in ("M1", "M3"):
        other = by_pair(data, comp)
        pairs = sorted(p for p in m4 if p in other)
        diffs = [m4[p] - other[p] for p in pairs]
        w = wilcoxon_exact_greater(diffs)
        tests[comp] = {"differences": dict(zip([f"{s}-g{g}" for s, g in pairs], diffs)), "mediane": st.median(diffs) if diffs else None,
                       "moyenne": st.fmean(diffs) if diffs else None, "wilcoxon": w, "pairesEffectives": effective_pairs(pairs)}
        pvals[comp] = w["p"]
    if not any(t["differences"] for t in tests.values()):
        return {"statut": "non exercé", "satisfait": False, "echec": False, "comparaisons": tests}
    adjusted = holm(pvals)
    for comp, t in tests.items():
        t["pHolm"] = adjusted[comp]
        t["satisfait"] = (t["mediane"] is not None and t["mediane"] > 0 and adjusted[comp] < ALPHA and floor is not None
                          and t["mediane"] > floor)
    passed = sorted(comp for comp, t in tests.items() if t["satisfait"])
    if len(passed) == len(tests):
        status = "satisfait"
    elif not passed:
        status = "échec"
    else:
        status = "une seule comparaison satisfaite"
    return {"statut": status, "satisfait": status == "satisfait", "echec": status == "échec", "comparaisonsSatisfaites": passed,
            "plancherAA": {"plancher": floor, "paires": floor_pairs}, "alpha": ALPHA, "comparaisons": tests}


def k3_stab(data):
    """Q3, M4 contre M1 et M3 : non-infériorité, borne basse de l'IC bootstrap à 95 % de la différence moyenne ≥ −0,05 (D5-38)."""
    q3 = lambda r: r["summary"]["Q3jaccard"]
    m4 = by_pair(data, "M4", q3)
    out = {}
    for comp in ("M1", "M3"):
        other = by_pair(data, comp, q3)
        diffs = [m4[p] - other[p] for p in sorted(m4) if p in other and m4[p] is not None and other[p] is not None]
        lo, hi = bootstrap_ci(diffs) if diffs else (None, None)
        out[comp] = {"paires": len(diffs), "moyenne": st.fmean(diffs) if diffs else None, "ic95": [lo, hi],
                     "satisfait": lo is not None and lo >= STAB_BOUND}
    ok = all(v["satisfait"] for v in out.values())
    exercised = any(v["paires"] for v in out.values())
    return {"statut": ("satisfait" if ok else "non satisfait") if exercised else "non exercé", "satisfait": ok and exercised,
            "borne": STAB_BOUND, "comparaisons": out}


def k3_s0(data):
    """Q4v sous S0, M4 contre M1 : borne basse de l'IC bootstrap à 95 % de la différence moyenne ≥ −0,02 (procédure d'E3)."""
    m4, m1 = by_pair(data, "M4"), by_pair(data, "M1")
    diffs = [m4[p] - m1[p] for p in sorted(m4) if p in m1 and p[0] == "S0"]
    if not diffs:
        return {"statut": "non exercé", "satisfait": False}
    lo, hi = bootstrap_ci(diffs)
    ok = lo >= S0_BOUND
    return {"statut": "satisfait" if ok else "non satisfait", "satisfait": ok, "paires": len(diffs), "moyenne": st.fmean(diffs),
            "ic95": [lo, hi], "borne": S0_BOUND,
            "lecture": ("borne d'E3, où Q4 était une proportion, appliquée telle qu'écrite à Q4v, qui est un volume : décalage d'échelle "
                        "noté, seuil inchangé (D5-38, décision de l'auteur du 08/11/2026)")}


def k3_v(data):
    """Descriptif : Q4v, Q3, Q6a, Q6b de M4 contre M4 sans V, médianes des différences appariées."""
    keys = {"Q3": lambda r: r["summary"]["Q3jaccard"], "Q6a": lambda r: r["summary"]["Q6aMeanF1"],
            "Q6b": lambda r: r["summary"]["Q6bMeanF1"]}
    m4, sv = by_pair(data, "M4"), by_pair(data, "sansV")
    pairs = sorted(p for p in m4 if p in sv)
    out = {"paires": len(pairs), "Q4v": st.median([m4[p] - sv[p] for p in pairs]) if pairs else None}
    for k, f in keys.items():
        a, b = by_pair(data, "M4", f), by_pair(data, "sansV", f)
        d = [a[p] - b[p] for p in pairs if a[p] is not None and b[p] is not None]
        out[k] = st.median(d) if d else None
    out["statut"] = "descriptif" if pairs else "non exercé"
    return out


def ablations(data):
    """Descriptif : par ablation, Q4v et Q3 contre M4 de même paire ; « non exercée » si ses décisions sont identiques à celles de M4."""
    m4_dec = {pair_of(n): data["decisions"].get(("M4", n)) for n in of(data, "M4")}
    m4_q4v = by_pair(data, "M4")
    out = {}
    for c in ABLATIONS:
        runs = of(data, c)
        if not runs:
            continue
        rows = {}
        for name in runs:
            p = pair_of(name)
            mine, ref = data["decisions"].get((c, name)), m4_dec.get(p)
            diff = None if mine is None or ref is None else sum(1 for k in mine.keys() | ref.keys() if mine.get(k) != ref.get(k))
            rows[name] = {"decisionsDifferentDeM4": diff, "Q4vMoinsM4": data["q4v"][(c, name)] - m4_q4v[p] if p in m4_q4v else None}
        exercised = any(v["decisionsDifferentDeM4"] for v in rows.values())
        known = all(v["decisionsDifferentDeM4"] is not None for v in rows.values())
        out[c] = {"statut": "exercée" if exercised else ("non exercée" if known else "non calculé"), "runs": rows}
    return out


def hardened_position(data):
    """E-18 : cycles passés en position 3 (θ_acc = 1,00 pour la famille statistique), par run gouverné."""
    out = {}
    for (c, n), r in data["runs"].items():
        positions, _ = moves(r)
        if positions is not None:
            out[f"{c}/{n}"] = sum(1 for p in positions if p == 3)
    return out


def judge(data, cycles):
    k = {"K3-surete": k3_safety(data), "K3-exercice": k3_exercise(data, cycles), "K3-budget": k3_budget(data), "K3-gain": k3_gain(data),
         "K3-stab": k3_stab(data), "K3-S0": k3_s0(data), "K3-V": k3_v(data)}
    k["ablations"] = ablations(data)
    k["positionDurcie"] = hardened_position(data)
    k["lectureSansG"] = ("sans le lot G, le coût observé est le nombre d'appels au raisonneur, qui peut varier d'un appel d'un run à "
                         "l'autre (D5-32, D5-35 ; décision de l'auteur du 08/11/2026 : « Oui, poursuivre ») : la sélection de "
                         "l'ablation « sans G » en dépend")
    mandatory = ("K3-surete", "K3-exercice", "K3-budget", "K3-gain")
    if k["K3-surete"]["echec"]:
        verdict = "non confirmée"
    elif k["K3-gain"]["echec"]:
        verdict = "non confirmée"
    elif all(k[c]["satisfait"] for c in mandatory):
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
    campaign = args[1] if len(args) > 1 else ("E3G2-blanc" if blank else "E3G2")
    target = target or root / f"results/G2/{campaign}-verdict.json"
    cycles = set(range(1, 9)) if blank else set(range(9, 17))
    data = load(root, campaign, pathlib.Path(os.environ["LOCALAPPDATA"]) / "cwmk-g2", cycles)
    criteria, verdict = judge(data, cycles)
    git = subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True)
    crit = root / CRITERIA
    out = {
        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
        "commit": git.stdout.strip() if git.returncode == 0 else None,
        "python": sys.version.split()[0],
        "criteres": {"fichier": CRITERIA, "geleAu": FROZEN_AT,
                     "sha256": hashlib.sha256(crit.read_bytes()).hexdigest() if crit.exists() else None},
        "campagne": campaign, "essaiABlanc": blank, "cyclesEvalues": sorted(cycles),
        "runs": len(data["runs"]), "runsParCondition": {c: len(of(data, c)) for c in CONDITIONS if of(data, c)},
        "commitsDesRuns": sorted({r["metadata"]["gitCommit"] for r in data["runs"].values()}),
        "runsArbreModifie": sorted(f"{c}/{n}" for (c, n), r in data["runs"].items() if r["metadata"].get("gitWorkingTreeModified")),
        "referentielsVerifies": sum(1 for v in data["decisions"].values() if v is not None),
        "cout": data["cout"],
        "criteresMesures": criteria,
        "verdictH3": verdict,
    }
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2, default=sorted) + "\n", encoding="utf-8")
    sys.stdout.reconfigure(encoding="utf-8")
    for name in ("K3-surete", "K3-exercice", "K3-budget", "K3-gain", "K3-stab", "K3-S0", "K3-V"):
        print(f"{name:12} {criteria[name]['statut']}")
    print("verdict :", verdict, "(essai à blanc, sans valeur de verdict)" if blank else "")


if __name__ == "__main__":
    main(sys.argv)
