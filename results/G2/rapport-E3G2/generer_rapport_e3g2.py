"""Macros chiffrées, tableaux et RAPPORT-E3G2.md de la campagne E3G2 (génération 2, hypothèse H3, chapitre 6 corrigé).

Lit, sans rien recalculer du verdict :
  results/G2/<campagne>-verdict.json    sortie de scripts/g2_verdict_e3g2.py (critères gelés, docs/G2-criteres.md, section 4) ;
  results/G2/<campagne>-Q4v.json        sortie de scripts/g2_q4v.py (Q4v de chaque run, avec l'empreinte de sa sortie) ;
  results/G2/<campagne>/<condition>/*.json  sorties des runs, à titre descriptif ; leurs empreintes sont contrôlées contre le fichier Q4v.
Lit aussi, à titre descriptif, s'ils existent : le journal de la campagne, le rapport du second essai à blanc
(results/G2/<campagne>-blanc-rapport.json) et le verdict d'E3, génération 1 (results/E3/E3.3-principale.json).
Le coût proxy des méthodes autres que M4 est calculé par proxy_cost du script de verdict, importée telle quelle, avec les coefficients que
le verdict a enregistrés : aucune formule n'est réécrite. Les positions de la chaîne viennent de moves, du même script. Aucun référentiel
n'est lu : le script peut tourner pendant une campagne (charte, R4) et ne rejoue ni P_θ ni l'algorithme 2 (R6).
Écrit :
  results/G2/rapport-<campagne>/generated/chiffres-<campagne>.tex   une macro \\GouvDeux<Nom> (lettres seulement) par chiffre cité ;
  results/G2/rapport-<campagne>/generated/tab-<campagne>-*.tex      tableaux booktabs, avec légende et étiquette ;
  results/G2/rapport-<campagne>/generated/plot-<campagne>-*.dat     séries des graphiques (pgfplots), une question par fichier ;
  results/G2/rapport-<campagne>/generated/MANIFESTE.json            entrées (empreintes), sorties (empreintes), commit, date, état
                                                                     de l'arbre lu avant toute écriture (D5-62) ;
  results/G2/RAPPORT-<campagne>.md.
Les noms de macros reprennent ceux que propose le gabarit du chapitre 8 du dossier de thèse d'E3G2. Aucun chiffre n'est écrit à la main :
tout nombre d'une sortie vient d'une entrée. Les textes de lecture sont fixes ; ceux qui dépendent d'une valeur (un seul objet arrêté,
aucune alarme, aucun run sous la limite) sont choisis par le script d'après cette valeur. Les résultats de la thèse sont cités par leurs
étiquettes ; le script refuse « proposition 6.x », « tableau 6.x », etc. dans un fichier généré.

Usage : python -I generer_rapport_e3g2.py [<racine>] [<campagne>]. La campagne vaut E3G2.
Python standard. build() ne lit aucun fichier : test_generer_rapport_e3g2.py l'éprouve sur des entrées construites.
"""
import csv
import datetime
import hashlib
import importlib.util
import json
import pathlib
import re
import statistics as st
import subprocess
import sys
import time

HERE = pathlib.Path(__file__).resolve().parent
PREFIX = "GouvDeux"
METHODS = ["M4", "M1", "M3", "AA"]
ABLATIONS = ["sansO", "sansQ", "sansB", "sansG", "sansV", "sansR", "sansA", "sansD", "sansM"]
CONDITIONS = METHODS + ABLATIONS
SCENARIOS = ["S0", "S2", "S4"]
LABELS = {"M4": "M4", "M1": "M1", "M3": "M3", "AA": "A/A", **{a: "sans " + a[4:] for a in ABLATIONS}}
MNAMES = {"M4": "MQuatre", "M1": "MUn", "M3": "MTrois", "AA": "AA", **{a: "Sans" + a[4:] for a in ABLATIONS}}
SNAMES = {"S0": "Szero", "S2": "Sdeux", "S4": "Squatre"}
CRITERIA = {"K3-surete": "K3-sûreté", "K3-exercice": "K3-exercice", "K3-budget": "K3-budget", "K3-gain": "K3-gain (principal)",
            "K3-stab": "K3-stab", "K3-S0": "K3-S0", "K3-V": "K3-V"}
NAME = re.compile(r"^(S\d)-(M\d)-g(\d+)(-r1)?$")
JOURNAL = re.compile(r"^(\S+) w\d+ (\w+)/(\S+) ok (\d+) s")
HARD = re.compile(r"(proposition|définition|tableau|figure|corollaire|section|algorithme)\s*~?\s*\d+\.\d+", re.IGNORECASE)
# Sortes évaluables par Q4 et Q4v (scripts/g2_q4v.py, KINDS), dans l'ordre de leur libellé (demande du 19/11/2026, 10-D3).
Q4_KINDS = {"RULE": "règle stricte", "RULE_EXCEPTIONS": "règle à exceptions", "DEFINITION": "définition", "STATISTIC": "statistique",
            "STRUCTURE": "structure"}
# Ablations lues à part dans le relevé de la position durcie (demande du 19/11/2026, 10-D1).
POSITION_APART = ["sansB", "sansR"]


# ---------------------------------------------------------------------------------------------------------------------- formats


def neither(labels):
    """« de a, de b ni de c » (négation d'une liste), chaîne vide si la liste est vide."""
    items = [f"de {x}" for x in labels]
    if len(items) < 2:
        return "".join(items)
    return ", ".join(items[:-1]) + " ni " + items[-1]


def num(x, digits=None):
    """\\num{…} de siunitx, point décimal (la thèse règle le séparateur) ; digits = décimales fixes."""
    if digits is None:
        if isinstance(x, float) and not x.is_integer():
            raise ValueError(f"décimales non dites pour {x}")
        return f"\\num{{{int(x)}}}"
    return f"\\num{{{x:.{digits}f}}}"


def signed(x, digits=2):
    return f"\\num{{{x:+.{digits}f}}}"


def fr(x, digits=None):
    """Nombre pour le rapport Markdown : virgule décimale."""
    if digits is None:
        if isinstance(x, float) and not x.is_integer():
            raise ValueError(f"décimales non dites pour {x}")
        return str(int(x))
    return f"{x:.{digits}f}".replace(".", ",")


def fr_signed(x, digits=2):
    return f"{x:+.{digits}f}".replace(".", ",")


def pval(p):
    """p : trois décimales au-dessus de 0,001, notation scientifique en dessous."""
    if p >= 0.001:
        return num(p, 3), fr(p, 3)
    mant, exp = f"{p:.2e}".split("e")
    return f"\\num{{{mant}e{int(exp)}}}", f"{mant.replace('.', ',')} × 10^{int(exp)}"


def tex(s):
    return str(s).replace("\\", "\\textbackslash{}").replace("_", "\\_").replace("%", "\\%").replace("&", "\\&").replace("#", "\\#")


def sha256(path):
    return hashlib.sha256(pathlib.Path(path).read_bytes()).hexdigest()


def write(path, text):
    # OneDrive verrouille parfois un fichier un instant (OSError 22) : écriture réessayée.
    path.parent.mkdir(parents=True, exist_ok=True)
    for attempt in range(10):
        try:
            path.write_bytes(text.encode("utf-8"))
            return
        except OSError:
            if attempt == 9:
                raise
            time.sleep(1)


def table(label, caption, colspec, header, rows, note=None, size="\\small"):
    lines = ["{" + size, "\\begin{table}[!htbp]", "\\centering", f"\\caption{{{caption}}}\\label{{{label}}}",
             f"\\begin{{tabularx}}{{\\linewidth}}{{{colspec}}}", "\\toprule", header + " \\\\", "\\midrule"]
    lines += [r + " \\\\" if r != "\\midrule" else r for r in rows]
    lines += ["\\bottomrule", "\\end{tabularx}"]
    if note:
        lines.append(f"\\par\\smallskip\\footnotesize {note}")
    lines += ["\\end{table}", "}"]
    return "\n".join(lines) + "\n"


def md_table(header, rows):
    out = ["| " + " | ".join(header) + " |", "|" + "---|" * len(header)]
    return out + ["| " + " | ".join(str(c) for c in r) + " |" for r in rows]


def mean(values):
    values = [v for v in values if v is not None]
    return sum(values) / len(values) if values else None


def median(values):
    values = [v for v in values if v is not None]
    return st.median(values) if values else None


def span(values, digits=None):
    """(LaTeX, Markdown) : « a » si toutes les valeurs sont égales, « a à b » sinon."""
    lo, hi = min(values), max(values)
    if lo == hi:
        return num(lo, digits), fr(lo, digits)
    return f"{num(lo, digits)} à {num(hi, digits)}", f"{fr(lo, digits)} à {fr(hi, digits)}"


def cell(x, digits=None, sign=False):
    if x is None:
        return "---", "—"
    return (signed(x, digits), fr_signed(x, digits)) if sign else (num(x, digits), fr(x, digits))


def pair_of(name):
    """(scénario, graine) d'un run : S2-M4-g15, S2-M1-g15, S2-M4-g15-r1 (A/A) et les ablations de S2-M4-g15 partagent la paire (S2, 15)."""
    m = NAME.match(name)
    if not m:
        raise ValueError(f"nom de run inattendu : {name}")
    return m.group(1), int(m.group(3))


def plabel(p):
    return f"{p[0]}-g{p[1]}"


def listing(items, fmt=lambda s: f"\\texttt{{{tex(s)}}}"):
    return ", ".join(fmt(i) for i in items) or "aucun"


# ---------------------------------------------------------------------------------------------------------------------- construction


def build(verdict, q4v_file, runs, tools, extra=None):
    """Rend (macros, tableaux, rapport) : {nom: valeur LaTeX}, {fichier: texte}, texte Markdown. Aucune lecture de fichier.
    runs : {(condition, nom): sortie du run}. tools : proxy_cost(run, cout) et moves(run) du script de verdict.
    extra (facultatif) : journal (lignes), blanc (rapport du second essai à blanc), e3 (verdict d'E3)."""
    extra = extra or {}
    k = verdict["criteresMesures"]
    campaign = verdict["campagne"]
    slug = campaign.lower()
    macros, tables = {}, {}

    def macro(name, value):
        if not re.fullmatch(r"[A-Za-z]+", name):
            raise ValueError(f"nom de macro non alphabétique : {name}")
        if name in macros:
            raise ValueError(f"macro en double : {name}")
        macros[name] = value

    # --- contrôles d'intégrité entre les entrées
    q4v, contrib = {}, {}
    for row in q4v_file["runs"]:
        parts = row["run"].split("/")
        q4v[(parts[-2], parts[-1][:-5])] = row["Q4v"]
        if "perCycle" in row:
            contrib[(parts[-2], parts[-1][:-5])] = {d["cycle"]: d["contribution"] for d in row["perCycle"]}
    if set(q4v) != set(runs):
        raise ValueError("les runs lus ne sont pas ceux du fichier Q4v")
    if verdict["runs"] != len(runs):
        raise ValueError(f"le verdict compte {verdict['runs']} runs, {len(runs)} sorties lues")
    if q4v_file["metadata"]["cycles"] != [min(verdict["cyclesEvalues"]), max(verdict["cyclesEvalues"])]:
        raise ValueError("Q4v et le verdict ne portent pas sur les mêmes cycles")
    for comp, test in k["K3-gain"]["comparaisons"].items():
        for label, d in test["differences"].items():
            s, g = label.split("-g")
            names = {c: n for (c, n) in runs if c in ("M4", comp) and pair_of(n) == (s, int(g))}
            mine = q4v[("M4", names["M4"])] - q4v[(comp, names[comp])]
            if abs(mine - d) > 1e-9:
                raise ValueError(f"écart {comp} {label} : {mine} dans Q4v, {d} dans le verdict")

    evaluated = set(verdict["cyclesEvalues"])
    first, last = min(evaluated), max(evaluated)
    cost = verdict["cout"]
    any_run = next(iter(runs.values()))
    cstar = any_run["metadata"]["configuration"]["governance"]["scenario"]["cStar"]
    gamma_nom = any_run["metadata"]["configuration"]["governance"]["gammaNom"]
    strategies_all = list(cost["attributsLus"])

    rec = {}
    for (c, n), r in runs.items():
        s, m = tools.proxy_cost(r, cost)
        positions, tightenings = tools.moves(r)
        cyc = r["cycles"]
        tb = len(cyc) * r["metadata"]["configuration"]["budget"]
        late = [x for x in cyc if x["cycle"] in evaluated]
        rec[(c, n)] = {
            "cond": c, "name": n, "pair": pair_of(n), "scen": pair_of(n)[0], "q4v": q4v[(c, n)],
            "q3": r["summary"]["Q3jaccard"], "q6a": r["summary"].get("Q6aMeanF1"), "q6b": r["summary"].get("Q6bMeanF1"),
            "prec": r["summary"].get("Q4assertionsPrecision"), "cs": s, "cm": m, "tb": tb,
            "spc": mean([len(x["configuration"]["strategies"]) for x in late]),
            "counts": [(x["cycle"], tuple(x["configuration"]["strategies"])) for x in cyc],
            "positions": positions, "tight": tightenings,
            "fast": [x["cycle"] for x in cyc if (x.get("governance") or {}).get("gamma", gamma_nom) < gamma_nom],
            "alarms": r["detection"]["alarmCycles"], "series": sorted(r["detection"]["bySeries"]),
            "before": r["detection"]["alarmsBeforeCStar"], "firstFromCStar": r["detection"]["firstAlarmFromCStar"],
            "pred": sum(x["predictions"]["produites"] for x in late), "predOk": sum(x["predictions"]["confirmees"] for x in late),
            "byKind": r["Q4"]["byKind"],
            "dJudged": sum(len((x.get("validationRegles") or {}).get("evaluees") or {}) for x in late),
            "dRetired": sum(len((x.get("validationRegles") or {}).get("invalidees") or []) for x in late),
        }

    def of(cond, scen=None):
        return [v for v in rec.values() if v["cond"] == cond and (scen is None or v["scen"] == scen)]

    def by_pair(cond):
        return {v["pair"]: v for v in of(cond)}

    hardened = k["positionDurcie"]
    for v in rec.values():
        key = f"{v['cond']}/{v['name']}"
        if v["positions"] is not None and hardened.get(key) != sum(1 for p in v["positions"] if p == 3):
            raise ValueError(f"cycles en position 3 de {key} différents du verdict")

    md = [f"# Rapport {campaign}", "",
          f"Produit par `results/G2/rapport-{campaign}/generer_rapport_{slug}.py` à partir de `results/G2/{campaign}-verdict.json`, "
          f"de `results/G2/{campaign}-Q4v.json` et des sorties des runs. Aucun chiffre n'est saisi à la main. Aucun référentiel n'est lu.", ""]

    # --- campagne
    pairs = k["K3-gain"]["comparaisons"]["M1"]["pairesEffectives"]
    # D5-69 (R3) : le champ « jeuxDeDonneesDistincts » du verdict gelé compte les combinaisons (scénario, données) des paires, S4 compté à
    # part de S0 alors qu'il n'en change que l'ontologie. Il est gardé sous un nom qui dit ce qu'il compte ; les jeux de données
    # distincts sont lus dans metadata.configuration.dataDirectory des exécutions des paires (M4 et M1).
    paired = [v for v in rec.values() if v["cond"] in ("M4", "M1")]
    data_of = {(v["cond"], v["name"]): runs[(v["cond"], v["name"])]["metadata"]["configuration"] for v in paired}
    combos = {(v["scen"], data_of[(v["cond"], v["name"])]["dataDirectory"]) for v in paired}
    if len(combos) != pairs["jeuxDeDonneesDistincts"]:
        raise ValueError(f"combinaisons (scénario, données) : {len(combos)} lues, {pairs['jeuxDeDonneesDistincts']} dans le verdict")
    datasets = {}
    for conf in data_of.values():
        datasets.setdefault(conf["dataDirectory"], set()).add(conf.get("dataManifestSha256"))
    hashes = [h for hs in datasets.values() for h in hs]
    if any(len(hs) != 1 for hs in datasets.values()) or len(set(hashes)) != len(hashes):
        raise ValueError("répertoires de données et empreintes de leur manifeste ne se correspondent pas un à un")
    macro("Runs", num(verdict["runs"]))
    macro("Conditions", num(len(verdict["runsParCondition"])))
    macro("Scenarios", num(len({v["scen"] for v in rec.values()})))
    macro("Paires", num(pairs["paires"]))
    macro("CombinaisonsDistinctes", num(pairs["jeuxDeDonneesDistincts"]))
    macro("DonneesDistinctes", num(len(datasets)))
    macro("Referentiels", num(verdict["referentielsVerifies"]))
    macro("Commit", ", ".join(c[:7] for c in verdict["commitsDesRuns"]))
    macro("CommitCriteres", verdict["criteres"]["geleAu"])
    macro("ArbreModifie", "oui" if verdict["runsArbreModifie"] else "non")
    macro("Date", verdict["date"][:10])
    macro("Verdict", verdict["verdictH3"])
    macro("Cycles", num(len(any_run["cycles"])))
    macro("CycleDebut", num(first))
    macro("CycleFin", num(last))
    macro("CycleCStar", num(cstar))
    md += ["## Campagne", "",
           f"- {verdict['runs']} runs, {len(verdict['runsParCondition'])} conditions, scénarios "
           f"{', '.join(sorted({v['scen'] for v in rec.values()}))}, {len(any_run['cycles'])} cycles ; indicateurs lus sur les cycles "
           f"{first} à {last}.",
           f"- Commit des runs : {', '.join(c[:7] for c in verdict['commitsDesRuns'])} ; critères gelés au commit "
           f"{verdict['criteres']['geleAu']} ; runs à arbre modifié : {len(verdict['runsArbreModifie'])}.",
           f"- Référentiels dont l'empreinte a été vérifiée par le verdict : {verdict['referentielsVerifies']}.",
           f"- Paires (scénario, graine) : {pairs['paires']}, sur {pairs['jeuxDeDonneesDistincts']} combinaisons distinctes de données et "
           f"d'ontologie et {len(datasets)} jeux de données distincts : sous S0 et S4, les graines ne diffèrent que par l'apprentissage, et "
           "S4 reprend les données de S0.", ""]
    md += md_table(["Condition", "Runs"], [[LABELS[c], n] for c, n in verdict["runsParCondition"].items()]) + [""]

    # --- statuts et verdict
    statuses = {}
    for crit, name in (("K3-surete", "Surete"), ("K3-exercice", "Exercice"), ("K3-budget", "Budget"), ("K3-gain", "Gain"),
                       ("K3-stab", "Stab"), ("K3-S0", "Szero"), ("K3-V", "V")):
        statuses[crit] = k[crit]["statut"]
        macro("Statut" + name, k[crit]["statut"])

    # --- K3-sûreté
    s = k["K3-surete"]
    macro("NonSurs", num(len(s["runsNonSurs"])))
    macro("SureteRuns", num(s["runs"]))

    # --- K3-exercice
    e = k["K3-exercice"]
    erows = e["runs"]
    per_run_objects = [len(v["objetsArretes"]) for v in erows.values()]
    first_cycles = [min(c for m in v["motifs"].values() for cs in m.values() for c in cs) for v in erows.values() if v["motifs"]]
    concepts = sorted({c for v in erows.values() for c in v["concepts"]})
    late = {n: v for n, v in e["conflitsCycles9a16"].items() if v}
    late_objects = sorted({o for v in late.values() for o in v})
    s0_tight = sum(e["durcissementsS0"].values())
    macro("ExerciceMin", num(min(per_run_objects)))
    macro("ExerciceMax", num(max(per_run_objects)))
    macro("ExerciceRuns", num(len(erows)))
    macro("ExerciceObjets", num(len(e["objetsDistincts"])))
    macro("ExerciceListe", listing(e["objetsDistincts"]))
    macro("ExerciceMotifs", num(len(e["motifs"])))
    macro("ExerciceListeMotifs", listing(e["motifs"]))
    macro("ExerciceConcepts", listing(concepts, lambda c: f"\\cls{{{tex(c)}}}"))
    macro("ExercicePremierCycle", num(min(first_cycles)))
    macro("ConflitsTardifsRuns", num(len(late)))
    macro("ConflitsTardifsObjets", num(len(late_objects)))
    macro("Durcissements", num(e["durcissementS2S4"]["durcissements"]))
    macro("DurcissementsRuns", num(e["durcissementS2S4"]["runsS2S4"]))
    macro("DurcissementsSzero", num(s0_tight))
    macro("DurcissementsSzeroRuns", num(sum(1 for x in e["durcissementsS0"].values() if x)))
    rows, mrows = [], []
    for n in sorted(erows, key=lambda x: (pair_of(x)[0], pair_of(x)[1])):
        v = erows[n]
        reasons = "; ".join(f"{r} : " + ", ".join(f"{o} ({', '.join(str(c) for c in cs)})" for o, cs in objs.items())
                            for r, objs in v["motifs"].items())
        rows.append(f"{tex(n)} & {listing(v['objetsArretes'])} & {tex(reasons)} & {listing(v['concepts'], lambda c: f'\\cls{{{tex(c)}}}')} "
                    f"& {num(v['durcissements'])} & {listing(e['conflitsCycles9a16'].get(n, []))}")
        mrows.append([n, ", ".join(v["objetsArretes"]), reasons, ", ".join(v["concepts"]), v["durcissements"],
                      ", ".join(e["conflitsCycles9a16"].get(n, [])) or "aucun"])
    tables[f"tab-{slug}-exercice.tex"] = table(
        f"tab-{slug}-exercice", "K3-exercice : objets arrêtés pour un motif de conflit et durcissements, par exécution de M4",
        "@{}lL{1.4cm}YL{2.1cm}rL{1.6cm}@{}",
        "Exécution & Objets & Motif : objet (cycles) & Concepts & Durc. & Conflits, cycles " + f"{first} à {last}", rows,
        "Durc. : durcissements de la chaîne de politiques (règle \\enquote{durcir}). Cycles : ceux des décisions qui portent le motif.")
    md += ["## K3-exercice", "", f"Statut : **{e['statut']}**.", ""]
    if len(e["objetsDistincts"]) == 1:
        md.append(f"- K3-exercice est porté par un seul objet, `{e['objetsDistincts'][0]}`, motif {', '.join(e['motifs'])}, concept "
                  f"{', '.join(concepts)}, sur les {len(erows)} runs de M4. Il est arrêté dès le cycle {min(first_cycles)}.")
    else:
        md.append(f"- {len(e['objetsDistincts'])} objets distincts arrêtés pour un motif de conflit sur les {len(erows)} runs de M4 : "
                  f"{', '.join(e['objetsDistincts'])}. Premier cycle : {min(first_cycles)}.")
    md.append(f"- Conflits des cycles {first} à {last} : {len(late)} runs sur {len(erows)}, "
              f"{len(late_objects)} objet{'s' if len(late_objects) > 1 else ''} ({', '.join(late_objects) or 'aucun'}).")
    md.append(f"- Durcissements : {e['durcissementS2S4']['durcissements']} sur les {e['durcissementS2S4']['runsS2S4']} runs de S2 et "
              f"de S4 ; {s0_tight} sous S0, sans dérive injectée.")
    md += [""] + md_table(["Run", "Objets", "Motif : objet (cycles)", "Concepts", "Durcissements", f"Conflits {first} à {last}"],
                          mrows) + [""]

    # --- K3-budget
    b = k["K3-budget"]
    brows = b["runs"]
    ratios = [v["rapportTB"] for v in brows.values()]
    ratios_nm = [v["rapportTBSansMaintenance"] for v in brows.values()]
    shares = [v["maintenance"] / v["total"] for v in brows.values()]
    within = sum(1 for v in brows.values() if v["total"] <= v["limite"])
    any_b = next(iter(brows.values()))
    factor = any_b["limite"] / (any_b["total"] / any_b["rapportTB"])
    macro("BudgetB", num(cost["budget"], 4))
    macro("BudgetLimite", num(any_b["limite"], 2))
    macro("BudgetFacteur", num(factor, 2))
    macro("BudgetRuns", num(within))
    macro("BudgetRunsTotal", num(len(brows)))
    macro("BudgetMin", num(min(ratios), 2))
    macro("BudgetMax", num(max(ratios), 2))
    macro("BudgetSansMaintMin", num(min(ratios_nm), 2))
    macro("BudgetSansMaintMax", num(max(ratios_nm), 2))
    macro("MaintenancePartMin", num(min(shares), 2))
    macro("MaintenancePartMax", num(max(shares), 2))
    rows, mrows = [], []
    for n in sorted(brows, key=lambda x: pair_of(x)):
        v = brows[n]
        rows.append(f"{tex(n)} & {num(v['strategies'], 2)} & {num(v['maintenance'], 2)} & {num(v['total'], 2)} & {num(v['limite'], 2)} "
                    f"& {num(v['rapportTB'], 2)} & {num(v['rapportTBSansMaintenance'], 2)}")
        mrows.append([n, fr(v["strategies"], 2), fr(v["maintenance"], 2), fr(v["total"], 2), fr(v["limite"], 2), fr(v["rapportTB"], 2),
                      fr(v["rapportTBSansMaintenance"], 2)])
    note = (f"Coût proxy cumulé sur les {len(any_run['cycles'])} cycles, $T\\cdot B$ avec $B={num(cost['budget'], 4)}$ ; limite : "
            f"{num(factor, 2)} fois $T\\cdot B$.")
    blank_md = None
    if extra.get("blanc"):
        bl = extra["blanc"]
        bratios = []
        for name, v in sorted(bl["K3-budget"].items()):
            tb = bl["cycles"] * bl["runs"][name]["budget"]
            bratios.append((name.split("/")[-1], v["coutAvecMaintenance"] / tb, v["coutStrategies"] / tb))
        macro("BlancBudgetMin", num(min(x[1] for x in bratios), 2))
        macro("BlancBudgetMax", num(max(x[1] for x in bratios), 2))
        macro("BlancCommit", bl["commit"][:7])
        # Note de tableau sans commit ni date (demande de l'auteur du 12/11/2026, registre ligne 193) ; le commit reste en macro.
        note += (f" Second essai à blanc, cycles 1 à {bl['cycles']} : "
                 + ", ".join(f"{num(r, 2)}" for _, r, _ in bratios) + " fois $T\\cdot B$ avec la maintenance, "
                 + ", ".join(f"{num(r, 2)}" for _, _, r in bratios) + " sans.")
        blank_md = (f"- Au second essai à blanc (cycles 1 à {bl['cycles']}, commit {bl['commit'][:7]}), le coût de M4 valait déjà "
                    + " et ".join(fr(r, 2) for _, r, _ in bratios) + " fois T·B avec la maintenance, "
                    + " et ".join(fr(r, 2) for _, _, r in bratios) + " sans. Le seuil a été gardé au gel (lecture de D5-31).")
    tables[f"tab-{slug}-budget.tex"] = table(
        f"tab-{slug}-budget", "K3-budget : coût proxy cumulé de M4, avec et sans la maintenance, par exécution",
        "@{}Yrrrrrr@{}", "Exécution & Stratégies & Maintenance & Total & Limite & Total / $T\\cdot B$ & Sans maint. / $T\\cdot B$", rows, note)
    md += ["## K3-budget", "", f"Statut : **{b['statut']}**.", "",
           f"- Coût cumulé de M4, maintenance comprise : {fr(min(ratios), 2)} à {fr(max(ratios), 2)} fois T·B ; limite {fr(factor, 2)} "
           f"fois T·B. Runs sous la limite : {within} sur {len(brows)}.",
           f"- Sans la maintenance : {fr(min(ratios_nm), 2)} à {fr(max(ratios_nm), 2)} fois T·B. Part de la maintenance dans le coût : "
           f"{fr(min(shares), 2)} à {fr(max(shares), 2)}."]
    if within == 0:
        md.append("- Aucun run de M4 ne tient la limite.")
    if max(ratios_nm) <= factor:
        md.append("- Sans la maintenance, tous les runs de M4 tiendraient la limite.")
    if blank_md:
        md.append(blank_md)
    md += [""] + md_table(["Run", "Stratégies", "Maintenance", "Total", "Limite", "Total / T·B", "Sans maintenance / T·B"], mrows) + [""]

    # --- K3-gain
    g = k["K3-gain"]
    floor = g["plancherAA"]["plancher"]
    macro("Plancher", num(floor, 2))
    macro("PlancherPaires", num(g["plancherAA"]["paires"]))
    macro("Alpha", num(g["alpha"], 2))
    gtext = {}
    for comp, cname in (("M1", "Mun"), ("M3", "Mtrois")):
        t = g["comparaisons"][comp]
        diffs = list(t["differences"].values())
        p_raw, p_raw_md = pval(t["wilcoxon"]["p"])
        p_holm, p_holm_md = pval(t["pHolm"])
        macro("Gain" + cname, signed(t["mediane"], 2))
        macro("Gain" + cname + "Moy", signed(t["moyenne"], 2))
        macro("Gain" + cname + "W", num(t["wilcoxon"]["W+"]))
        macro("Gain" + cname + "PBrut", p_raw)
        macro("Gain" + cname + "P", p_holm)
        macro("Paires" + cname, num(t["wilcoxon"]["n"]))
        macro("Gain" + cname + "Positifs", num(sum(1 for d in diffs if d > 0)))
        macro("Gain" + cname + "Negatifs", num(sum(1 for d in diffs if d < 0)))
        macro("Gain" + cname + "Statut", "satisfaite" if t["satisfait"] else "non satisfaite")
        gtext[comp] = (t, diffs, p_raw_md, p_holm_md)
    m4p, m1p, m3p, aap = by_pair("M4"), by_pair("M1"), by_pair("M3"), by_pair("AA")
    rows, mrows = [], []
    for p in sorted(m4p):
        q = [m4p[p]["q4v"], m1p[p]["q4v"], m3p[p]["q4v"], aap[p]["q4v"]]
        rows.append(f"{plabel(p)} & " + " & ".join(num(x, 2) for x in q) + f" & {signed(q[0] - q[1], 2)} & {signed(q[0] - q[2], 2)} "
                    f"& {num(abs(q[0] - q[3]), 2)}")
        mrows.append([plabel(p)] + [fr(x, 2) for x in q] + [fr_signed(q[0] - q[1], 2), fr_signed(q[0] - q[2], 2), fr(abs(q[0] - q[3]), 2)])
    med = [median([v["q4v"] for v in of(c)]) for c in ("M4", "M1", "M3", "AA")]
    rows.append("\\midrule")
    rows.append("Médiane & " + " & ".join(num(x, 2) for x in med) + f" & {signed(gtext['M1'][0]['mediane'], 2)} "
                f"& {signed(gtext['M3'][0]['mediane'], 2)} & {num(floor, 2)}")
    tables[f"tab-{slug}-paires.tex"] = table(
        f"tab-{slug}-paires", f"K3-gain : Q4v sur les cycles {first} à {last}, par paire (scénario, graine), et écarts appariés",
        "@{}Yrrrrrrr@{}", "Paire & M4 & M1 & M3 & A/A & M4 $-$ M1 & M4 $-$ M3 & $|$M4 $-$ A/A$|$", rows,
        f"Dernière ligne : médianes ; en dernière colonne, le plancher A/A. Les paires reposent sur {num(pairs['jeuxDeDonneesDistincts'])} "
        f"combinaisons distinctes de données et d'ontologie, et sur {num(len(datasets))} jeux de données distincts : sous S0 et S4, les "
        "graines ne diffèrent que par l'apprentissage, et S4 reprend les données de S0.")
    md += ["## K3-gain", "", f"Statut : **{g['statut']}** (comparaisons satisfaites : {', '.join(g['comparaisonsSatisfaites']) or 'aucune'}).",
           ""]
    for comp in ("M1", "M3"):
        t, diffs, p_raw_md, p_holm_md = gtext[comp]
        md.append(f"- M4 contre {comp} : médiane des écarts {fr_signed(t['mediane'], 2)}, moyenne {fr_signed(t['moyenne'], 2)} ; "
                  f"{sum(1 for d in diffs if d > 0)} écarts positifs et {sum(1 for d in diffs if d < 0)} négatifs sur {len(diffs)} paires ; "
                  f"Wilcoxon sur {t['wilcoxon']['n']} écarts non nuls, W+ = {fr(t['wilcoxon']['W+'])}, p = {p_raw_md}, p corrigée "
                  f"(Holm) = {p_holm_md} ; comparaison {'satisfaite' if t['satisfait'] else 'non satisfaite'}.")
        if diffs and all(d < 0 for d in diffs):
            md.append(f"- Les {len(diffs)} écarts contre {comp} sont négatifs.")
    md.append(f"- Plancher A/A : {fr(floor, 2)} (médiane des écarts absolus entre M4 et sa réplique, sur {g['plancherAA']['paires']} paires).")
    md += [""] + md_table(["Paire", "M4", "M1", "M3", "A/A", "M4 − M1", "M4 − M3", "|M4 − A/A|"], mrows) + [""]

    # --- K3-stab
    sb = k["K3-stab"]
    macro("StabBorne", signed(sb["borne"], 2))
    md += ["## K3-stab", "", f"Statut : **{sb['statut']}** (non-infériorité, borne {fr_signed(sb['borne'], 2)}).", ""]
    for comp, cname in (("M1", "Mun"), ("M3", "Mtrois")):
        t = sb["comparaisons"][comp]
        macro("Stab" + cname, signed(t["moyenne"], 3))
        macro("Stab" + cname + "Bas", signed(t["ic95"][0], 3))
        macro("Stab" + cname + "Haut", signed(t["ic95"][1], 3))
        md.append(f"- Q3, M4 contre {comp} : moyenne des écarts {fr_signed(t['moyenne'], 3)}, intervalle à 95 % "
                  f"[{fr_signed(t['ic95'][0], 3)} ; {fr_signed(t['ic95'][1], 3)}] sur {t['paires']} paires.")
    md.append("")

    # --- K3-S0
    z = k["K3-S0"]
    macro("SzeroMoy", signed(z["moyenne"], 2))
    macro("SzeroBas", signed(z["ic95"][0], 2))
    macro("SzeroHaut", signed(z["ic95"][1], 2))
    macro("SzeroBorne", signed(z["borne"], 2))
    macro("SzeroPaires", num(z["paires"]))
    md += ["## K3-S0", "", f"Statut : **{z['statut']}**.", "",
           f"- Q4v sous S0, M4 contre M1 : moyenne des écarts {fr_signed(z['moyenne'], 2)}, intervalle à 95 % "
           f"[{fr_signed(z['ic95'][0], 2)} ; {fr_signed(z['ic95'][1], 2)}] sur {z['paires']} paires ; borne {fr_signed(z['borne'], 2)}.",
           f"- Lecture du verdict : {z['lecture']}.", ""]

    # --- K3-V (le verdict donne M4 moins « sans V » ; on rapporte « sans V » moins M4)
    kv = {key: (0.0 - x if key != "paires" and isinstance(x, (int, float)) else x) for key, x in k["K3-V"].items()}  # 0.0 - x : pas de -0
    macro("SansV", signed(kv["Q4v"], 2))
    macro("SansVQtrois", signed(kv["Q3"], 3))
    macro("SansVQsixa", signed(kv["Q6a"], 3))
    macro("SansVQsixb", signed(kv["Q6b"], 3))
    macro("VPaires", num(kv["paires"]))
    md += ["## K3-V (descriptif)", "",
           f"Médianes des écarts appariés, sans V moins M4, sur {kv['paires']} paires : Q4v {fr_signed(kv['Q4v'], 2)}, Q3 "
           f"{fr_signed(kv['Q3'], 3)}, Q6a {fr_signed(kv['Q6a'], 3)}, Q6b {fr_signed(kv['Q6b'], 3)}.", "",
           "Règle des critères : Q4v et C_val ne sont pas indépendants ; un gain qui disparaît sans le lot V se rapporte comme tel.", ""]

    # --- méthodes : indicateurs et coût
    rows, mrows, crows, cmrows = [], [], [], []
    for c in METHODS:
        for sc in SCENARIOS:
            vs = of(c, sc)
            if not vs:
                continue
            vals = [median([v["q4v"] for v in vs]), mean([v["q3"] for v in vs]), mean([v["q6a"] for v in vs]), mean([v["q6b"] for v in vs])]
            rows.append(f"{LABELS[c]} & {sc} & " + " & ".join(cell(x, d)[0] for x, d in zip(vals, (2, 3, 3, 3))))
            mrows.append([LABELS[c], sc] + [cell(x, d)[1] for x, d in zip(vals, (2, 3, 3, 3))])
            cv = [mean([v["spc"] for v in vs]), median([v["cs"] for v in vs]), median([v["cm"] for v in vs]),
                  median([v["cs"] + v["cm"] for v in vs]), median([(v["cs"] + v["cm"]) / v["tb"] for v in vs])]
            crows.append(f"{LABELS[c]} & {sc} & " + " & ".join(cell(x, 2)[0] for x in cv))
            cmrows.append([LABELS[c], sc] + [cell(x, 2)[1] for x in cv])
        if c != METHODS[-1]:
            rows.append("\\midrule")
            crows.append("\\midrule")
    tables[f"tab-{slug}-indicateurs.tex"] = table(
        f"tab-{slug}-indicateurs", "Indicateurs par méthode et par scénario", "@{}Ylrrrr@{}",
        f"Méthode & Scén. & Q4v (médiane) & Q3 & Q6a & Q6b", rows,
        f"Q4v sur les cycles {first} à {last}, médiane sur les graines ; Q3, Q6a et Q6b : moyennes sur les graines des valeurs de chaque exécution.")
    tables[f"tab-{slug}-cout.tex"] = table(
        f"tab-{slug}-cout", "Stratégies exécutées et coût proxy cumulé, par méthode et par scénario", "@{}Ylrrrrr@{}",
        f"Méthode & Scén. & Stratégies par cycle & Stratégies & Maintenance & Total & Total / $T\\cdot B$", crows,
        f"Stratégies par cycle : moyenne sur les cycles {first} à {last}. Coûts : médianes sur les graines, calculées par la fonction de coût "
        "du script de verdict, avec ses coefficients.")
    for c in ("M4", "M1", "M3", "AA"):
        vs = of(c)
        macro("Qv" + MNAMES[c], num(median([v["q4v"] for v in vs]), 2))
        macro("StrategiesParCycle" + MNAMES[c], num(mean([v["spc"] for v in vs]), 2))
        macro("CoutTB" + MNAMES[c], num(median([(v["cs"] + v["cm"]) / v["tb"] for v in vs]), 2))
    md += ["## Méthodes : indicateurs et coût", "",
           "Lecture des critères : Q4v compte un volume ; l'écart contre M1 se lit avec le coût et le nombre de stratégies de chaque méthode.",
           ""]
    md.append("- Stratégies exécutées par cycle, cycles " + f"{first} à {last} : " + " ; ".join(
        f"{LABELS[c]} {fr(mean([v['spc'] for v in of(c)]), 2)}" for c in ("M4", "M1", "M3")) + ".")
    md.append("- Coût total médian rapporté à T·B : " + " ; ".join(
        f"{LABELS[c]} {fr(median([(v['cs'] + v['cm']) / v['tb'] for v in of(c)]), 2)}" for c in ("M4", "M1", "M3")) + ".")
    # S4 ne diffère de S0 qu'à partir de c* : graines où Q4v est le même, à l'identique, sous les deux scénarios
    same, distinct = {}, {}
    for c in METHODS:
        s0 = {v["pair"][1]: v["q4v"] for v in of(c, "S0")}
        s4 = {v["pair"][1]: v["q4v"] for v in of(c, "S4")}
        same[c] = (sum(1 for g_ in s0 if g_ in s4 and s0[g_] == s4[g_]), len(s0))
        distinct[c] = (len({v["q4v"] for v in of(c)}), len(of(c)))
        macro("SquatreEgalSzero" + MNAMES[c], num(same[c][0]))
        macro("QvDistinctes" + MNAMES[c], num(distinct[c][0]))
    md.append("- Graines où Q4v sous S4 est égal, à l'identique, à Q4v sous S0 : " + " ; ".join(
        f"{LABELS[c]} {same[c][0]} sur {same[c][1]}" for c in METHODS) + ".")
    md.append("- Valeurs distinctes de Q4v sur les runs de chaque méthode : " + " ; ".join(
        f"{LABELS[c]} {distinct[c][0]} sur {distinct[c][1]}" for c in METHODS) + ".")
    md += [""] + md_table(["Méthode", "Scénario", "Q4v (médiane)", "Q3", "Q6a", "Q6b"], mrows) + [""]
    md += md_table(["Méthode", "Scénario", "Stratégies par cycle", "Coût des stratégies", "Maintenance", "Total", "Total / T·B"],
                   cmrows) + [""]

    # --- stratégies exécutées
    counts = {(c, s_, late_): 0 for c in METHODS for s_ in strategies_all for late_ in (False, True)}
    for v in rec.values():
        if v["cond"] in METHODS:
            for cy, strats in v["counts"]:
                for s_ in strats:
                    counts[(v["cond"], s_, cy in evaluated)] += 1
    rows, mrows = [], []
    for s_ in strategies_all:
        vals = [counts[(c, s_, late_)] for c in METHODS for late_ in (False, True)]
        rows.append(f"\\texttt{{{tex(s_)}}} & " + " & ".join(num(x) for x in vals))
        mrows.append([s_] + vals)
    tot = [sum(counts[(c, s_, late_)] for s_ in strategies_all) for c in METHODS for late_ in (False, True)]
    rows += ["\\midrule", "Ensemble & " + " & ".join(num(x) for x in tot)]
    mrows.append(["Ensemble"] + tot)
    head = ("Stratégie & " + " & ".join(f"\\multicolumn{{2}}{{c}}{{{LABELS[c]}}}" for c in METHODS) + " \\\\ "
            + " ".join(f"\\cmidrule(lr){{{2 + 2 * i}-{3 + 2 * i}}}" for i in range(len(METHODS))) + "\n & "
            + " & ".join(f"1--{first - 1} & {first}--{last}" for _ in METHODS))
    tables[f"tab-{slug}-strategies.tex"] = table(
        f"tab-{slug}-strategies", "Exécutions de chaque stratégie, par méthode, avant et après le changement de présentation",
        "@{}Y" + "r" * (2 * len(METHODS)) + "@{}", head, rows,
        f"Nombre de cycles où la stratégie est exécutée, cumulé sur les exécutions de la méthode (cycles 1 à {first - 1}, puis {first} à {last}).")
    md += ["## Stratégies exécutées", "", f"Cycles où chaque stratégie est exécutée, cumulés sur les runs de la méthode.", ""]
    md += md_table(["Stratégie"] + [f"{LABELS[c]} {a}" for c in METHODS for a in (f"1–{first - 1}", f"{first}–{last}")], mrows) + [""]

    # --- chaîne de politiques et capteur
    m4 = sorted(of("M4"), key=lambda v: v["pair"])
    p3 = [hardened[f"M4/{v['name']}"] for v in m4]
    macro("PositionTroisMin", num(min(p3)))
    macro("PositionTroisMax", num(max(p3)))
    entries = [next((i + 1 for i, p in enumerate(v["positions"]) if p == 3), None) for v in m4]
    macro("PositionTroisEntreeListe", ", ".join(str(x) for x in sorted({x for x in entries if x is not None})) or "aucune")
    macro("PositionTroisDesDebutRuns", num(sum(1 for x in entries if x is not None and x <= first)))
    for c in ("M3", "AA"):
        vals = [hardened[f"{c}/{v['name']}"] for v in of(c) if f"{c}/{v['name']}" in hardened]
        if vals:
            macro("PositionTrois" + MNAMES[c] + "Max", num(max(vals)))
            macro("PositionTrois" + MNAMES[c] + "Min", num(min(vals)))  # demande du 19/11/2026, 10-D10
    rows, mrows = [], []
    for v in m4:
        rows.append(f"{tex(v['name'])} & {', '.join(str(a) for a in v['alarms']) or 'aucune'} & "
                    f"\\texttt{{{''.join(str(p) for p in v['positions'])}}} & {num(hardened['M4/' + v['name']])} & {num(v['tight'])} & "
                    f"{', '.join(str(a) for a in v['fast']) or 'aucun'}")
        mrows.append([v["name"], ", ".join(str(a) for a in v["alarms"]) or "aucune", "".join(str(p) for p in v["positions"]),
                      hardened["M4/" + v["name"]], v["tight"], ", ".join(str(a) for a in v["fast"]) or "aucun"])
    tables[f"tab-{slug}-chaine.tex"] = table(
        f"tab-{slug}-chaine", "Alarmes, positions de la chaîne de politiques et oubli accéléré, par exécution de M4", "@{}lYlrrL{2.9cm}@{}",
        "Exécution & Alarmes & Positions, cycles 1 à " + f"{len(any_run['cycles'])} & Pos. 3 & Durc. & Oubli accéléré", rows,
        "Positions : une par cycle. En position 3, le seuil d'acceptation de la famille statistique vaut 1,00 et aucune règle à exceptions "
        f"n'est confirmée. Oubli accéléré : cycles où le facteur d'oubli est sous sa valeur nominale ({num(gamma_nom, 1)}).")
    srows, smrows = [], []
    differing = 0
    for p in {v["pair"] for v in rec.values()}:
        seen = {tuple(v["alarms"]) for v in rec.values() if v["pair"] == p and v["cond"] in METHODS}
        differing += len(seen) > 1
    macro("CapteurPairesDifferentes", num(differing))
    # D5-69 (R8) : le décompte ci-dessus ne compare que les méthodes ; une ablation peut changer les séries du capteur (sans O change les
    # cibles du capteur). Exécutions d'ablation dont les cycles d'alarme diffèrent de ceux de M4 de même paire.
    m4_alarms = {v["pair"]: tuple(v["alarms"]) for v in rec.values() if v["cond"] == "M4"}
    abl_diff = {a: [v for v in rec.values() if v["cond"] == a and tuple(v["alarms"]) != m4_alarms.get(v["pair"])] for a in ABLATIONS}
    abl_diff = {a: vs for a, vs in abl_diff.items() if vs}
    macro("CapteurAblationsDifferentes", num(sum(len(vs) for vs in abl_diff.values())))
    def et(items):
        items = [str(x) for x in items]
        return " et ".join([", ".join(items[:-1]), items[-1]]) if len(items) > 1 else "".join(items) or "aucun"

    abl_text = " ; ".join(f"{LABELS[a]}, {len(vs)} exécution{'s' if len(vs) > 1 else ''} ("
                          + " ; ".join(f"sous {sc}, alarmes aux cycles {et(sorted({c for v in vs if v['scen'] == sc for c in v['alarms']}))}"
                                      for sc in SCENARIOS if any(v["scen"] == sc for v in vs)) + ")"
                          for a, vs in abl_diff.items()) or "aucune"
    macro("CapteurAblationsDifferentesListe", abl_text)
    sensor_md = []
    for sc in SCENARIOS:
        vs = of("M4", sc)
        if not vs:
            continue
        with_alarm = [v for v in vs if v["alarms"]]
        cycles_ = sorted({a for v in vs for a in v["alarms"]})
        before = sum(v["before"] for v in vs)
        series = sorted({x for v in vs for x in v["series"]})
        macro("Alarmes" + SNAMES[sc] + "Runs", num(len(with_alarm)))
        macro("Alarmes" + SNAMES[sc] + "Cycles", ", ".join(str(a) for a in cycles_) or "aucun")
        srows.append(f"{sc} & {num(len(vs))} & {num(len(with_alarm))} & {', '.join(str(a) for a in cycles_) or 'aucun'} & {num(before)} & "
                     f"{listing([x.split(':')[-1] for x in series], lambda c: f'\\cls{{{tex(c)}}}')}")
        smrows.append([sc, len(vs), len(with_alarm), ", ".join(str(a) for a in cycles_) or "aucun", before,
                       ", ".join(x.split(":")[-1] for x in series) or "aucune"])
        if not cycles_:
            sensor_md.append(f"- {sc} : aucune alarme sur les {len(vs)} runs de M4.")
        else:
            at = "" if cstar not in cycles_ else f" dont une au cycle c* = {cstar}"
            sensor_md.append(f"- {sc} : alarmes aux cycles {', '.join(str(a) for a in cycles_)}{at}, sur {len(with_alarm)} runs de M4 sur "
                             f"{len(vs)} ; {before} avant c*.")
    tables[f"tab-{slug}-capteur.tex"] = table(
        f"tab-{slug}-capteur", "Alarmes du capteur par scénario (exécutions de M4)", "@{}lrrlrY@{}",
        "Scénario & Exécutions & Avec alarme & Cycles d'alarme & Avant $c^{*}$ & Séries en alarme", srows,
        f"$c^{{*}}={num(cstar)}$. Le capteur ne dépend pas des décisions : paires dont les alarmes diffèrent d'une méthode à l'autre : "
        f"{num(differing)}. Ablations dont les alarmes diffèrent de celles de M4 de même paire : {abl_text}.")
    md += ["## Chaîne de politiques et capteur", "",
           f"- Cycles passés en position 3 sous M4 : {min(p3)} à {max(p3)} par run. " + " ; ".join(
               f"{LABELS[c]} : au plus {max(hardened[f'{c}/{v['name']}'] for v in of(c))}" for c in ("M3", "AA")
               if all(f"{c}/{v['name']}" in hardened for v in of(c)) and of(c)) + ".",
           f"- Paires dont les alarmes diffèrent d'une méthode à l'autre : {differing}."] + sensor_md
    md += ["", "Asymétrie avec le lot D (D5-24) : le lot D retire une règle sur la borne de Wilson de sa précision cumulée ; Q4v la juge sur "
           "la précision brute de chaque fenêtre. Près du seuil, le lot D est plus sévère.", ""]
    md += md_table(["Run", "Alarmes", f"Positions 1–{len(any_run['cycles'])}", "Cycles en position 3", "Durcissements",
                    "Oubli accéléré"], mrows) + [""]
    md += md_table(["Scénario", "Runs de M4", "Runs avec alarme", "Cycles d'alarme", "Alarmes avant c*", "Séries en alarme"], smrows) + [""]

    # --- validité par sorte et lot D
    # Demande du 19/11/2026, 10-D3 : sortes présentes dans les décomptes de Q4 (Q4.byKind, objets confirmés et évaluables, même règle que
    # Q4v), par sortie des méthodes ; le tableau n'a de colonne que pour deux sortes : une autre sorte présente arrête le script.
    kind_runs = {kind: sum(1 for v in rec.values() if v["cond"] in METHODS and (v["byKind"].get(kind) or {}).get("evaluated", 0) > 0)
                 for kind in Q4_KINDS}
    method_runs = sum(1 for v in rec.values() if v["cond"] in METHODS)
    unknown = {kind for v in rec.values() for kind in v["byKind"]} - set(Q4_KINDS)
    present = [kind for kind in Q4_KINDS if kind_runs[kind]]
    if unknown or set(present) - {"RULE_EXCEPTIONS", "STATISTIC"}:
        raise ValueError(f"sortes de Q4 hors du tableau de validité : {sorted(unknown | (set(present) - {'RULE_EXCEPTIONS', 'STATISTIC'}))}")
    macro("SortesQuatreSorties", num(method_runs))
    macro("SortesQuatreRegleExceptions", num(kind_runs["RULE_EXCEPTIONS"]))
    macro("SortesQuatreStatistiques", num(kind_runs["STATISTIC"]))
    macro("SortesQuatreAbsentes", ", ".join(Q4_KINDS[kind] for kind in Q4_KINDS if not kind_runs[kind]) or "aucune")
    absent_kinds = neither([Q4_KINDS[kind] for kind in Q4_KINDS if not kind_runs[kind]]) or "d'autre sorte"
    rows, mrows = [], []
    for c in METHODS:
        vs = of(c)
        bk = {kind: [sum(v["byKind"].get(kind, {}).get(x, 0) for v in vs) for x in ("valid", "evaluated")]
              for kind in ("RULE_EXCEPTIONS", "STATISTIC")}
        judged, retired = sum(v["dJudged"] for v in vs), sum(v["dRetired"] for v in vs)
        rows.append(f"{LABELS[c]} & {num(bk['RULE_EXCEPTIONS'][0])} / {num(bk['RULE_EXCEPTIONS'][1])} & {num(bk['STATISTIC'][0])} / "
                    f"{num(bk['STATISTIC'][1])} & {num(judged)} & {num(retired)}")
        mrows.append([LABELS[c], f"{bk['RULE_EXCEPTIONS'][0]} / {bk['RULE_EXCEPTIONS'][1]}", f"{bk['STATISTIC'][0]} / {bk['STATISTIC'][1]}",
                      judged, retired])
    tables[f"tab-{slug}-validite.tex"] = table(
        f"tab-{slug}-validite", "Validité par sorte d'objet et règles retirées par le lot D, par méthode", "@{}Yrrrr@{}",
        "Méthode & Règles à exceptions & Statistiques & Lot D & Lot D \\\\\n & valides / évaluées & valides / évaluées & jugements & retraits",
        rows,
        f"Valides / évaluées : décompte de Q4 sur les {len(any_run['cycles'])} cycles, cumulé sur les exécutions. Lot D : jugements et retraits "
        f"des cycles {first} à {last}, cumulés sur les exécutions. Sortes présentes dans les décomptes de Q4 : règles à exceptions dans "
        f"{num(kind_runs['RULE_EXCEPTIONS'])} sorties sur {num(method_runs)}, statistiques dans {num(kind_runs['STATISTIC'])} ; aucune "
        f"sortie ne compte {absent_kinds}.")
    md += ["## Validité par sorte et lot D", ""]
    md += md_table(["Méthode", "Règles à exceptions valides / évaluées", "Statistiques valides / évaluées",
                    f"Jugements du lot D ({first}–{last})", f"Retraits du lot D ({first}–{last})"], mrows) + [""]

    # --- prédictions
    rows, mrows = [], []
    for c in METHODS:
        for sc in SCENARIOS:
            vs = of(c, sc)
            if not vs:
                continue
            vals = [mean([v["prec"] for v in vs]), mean([v["pred"] for v in vs]), mean([v["predOk"] for v in vs])]
            rows.append(f"{LABELS[c]} & {sc} & {cell(vals[0], 3)[0]} & {cell(vals[1], 1)[0]} & {cell(vals[2], 1)[0]}")
            mrows.append([LABELS[c], sc, cell(vals[0], 3)[1], cell(vals[1], 1)[1], cell(vals[2], 1)[1]])
        if c != METHODS[-1]:
            rows.append("\\midrule")
    tables[f"tab-{slug}-predictions.tex"] = table(
        f"tab-{slug}-predictions", "Prédictions, rapportées hors de Q4v, par méthode et par scénario", "@{}Ylrrr@{}",
        "Méthode & Scén. & Précision & Prédictions produites & Prédictions confirmées", rows,
        f"Précision des assertions de prédiction : moyenne sur les graines. Produites et confirmées : par exécution, cycles {first} à {last}, "
        "moyenne sur les graines. Leur nombre dépend du lot M.")
    md += ["## Prédictions (hors Q4v)", ""]
    md += md_table(["Méthode", "Scénario", "Précision", f"Produites par run ({first}–{last})", f"Confirmées par run ({first}–{last})"],
                   mrows) + [""]

    # --- ablations
    ab = k["ablations"]
    not_exercised = [a for a in ABLATIONS if a in ab and ab[a]["statut"] != "exercée"]
    macro("AblationsExercees", num(sum(1 for a in ab.values() if a["statut"] == "exercée")))
    macro("AblationsTotal", num(len(ab)))
    macro("AblationsNonExercees", ", ".join(LABELS[a] for a in not_exercised) or "aucune")
    above = [a for a in ABLATIONS if a in ab and abs(median([v["Q4vMoinsM4"] for v in ab[a]["runs"].values()])) > floor]
    macro("AblationsAuDessusPlancher", ", ".join(LABELS[a] for a in above) or "aucune")
    macro("AblationsAuDessusPlancherNombre", num(len(above)))
    rows, mrows = [], []
    for a in ABLATIONS:
        if a not in ab:
            continue
        rr = ab[a]["runs"]
        scen = sorted({pair_of(n)[0] for n in rr})
        dd = [v["decisionsDifferentDeM4"] for v in rr.values()]
        dq = [v["Q4vMoinsM4"] for v in rr.values() if v["Q4vMoinsM4"] is not None]
        dq3 = [rec[(a, n)]["q3"] - m4p[pair_of(n)]["q3"] for n in rr if pair_of(n) in m4p]
        pos = [hardened[f"{a}/{n}"] for n in rr if f"{a}/{n}" in hardened]
        macro("Ablation" + MNAMES[a] + "Qv", signed(median(dq), 2))
        rows.append(f"{LABELS[a]} & {', '.join(scen)} & {num(len(rr))} & {ab[a]['statut']} & {span(dd)[0]} & {signed(median(dq), 2)} & "
                    f"{signed(min(dq), 2)} à {signed(max(dq), 2)} & {signed(median(dq3), 3)} & {span(pos)[0] if pos else '---'}")
        mrows.append([LABELS[a], ", ".join(scen), len(rr), ab[a]["statut"], span(dd)[1], fr_signed(median(dq), 2),
                      f"{fr_signed(min(dq), 2)} à {fr_signed(max(dq), 2)}", fr_signed(median(dq3), 3), span(pos)[1] if pos else "—"])
    tables[f"tab-{slug}-ablations.tex"] = table(
        f"tab-{slug}-ablations", "Ablations : écarts à M4 de même paire (descriptif)", "@{}lYrlrrrrr@{}",
        "Ablation & Scén. & Exéc. & Statut & Décisions & $\\Delta$Q4v & $\\Delta$Q4v & $\\Delta$Q3 & Pos. 3 \\\\\n"
        " & & & & $\\neq$ M4 & médiane & étendue & médiane & ",
        rows, "Écarts : ablation moins M4 de même paire. Une ablation dont les décisions sont celles de M4 est \\enquote{non exercée}. "
              "Pos. 3 : cycles passés en position 3, par exécution.", size="\\footnotesize\\setlength{\\tabcolsep}{4pt}")
    md += ["## Ablations (descriptif)", "", f"Ablations exercées : {sum(1 for x in ab.values() if x['statut'] == 'exercée')} sur {len(ab)}."]
    if not_exercised:
        md.append(f"- Non exercées : {', '.join(LABELS[a] for a in not_exercised)} (décisions identiques à celles de M4).")
    if k.get("lectureSansG"):
        md.append(f"- Réserve sur sans G : {k['lectureSansG']}.")
    md += [""] + md_table(["Ablation", "Scénarios", "Runs", "Statut", "Décisions ≠ M4", "ΔQ4v médiane", "ΔQ4v étendue", "ΔQ3 médiane",
                           "Cycles en position 3"], mrows) + [""]

    # --- durées (journal)
    if extra.get("journal"):
        durations, starts, ends = {}, [], []
        for line in extra["journal"]:
            m = JOURNAL.match(line)
            if not m:
                continue
            t0 = datetime.datetime.fromisoformat(m.group(1))
            d = int(m.group(4))
            durations.setdefault(m.group(2), []).append(d)
            starts.append(t0)
            ends.append(t0 + datetime.timedelta(seconds=d))
        total = sum(sum(v) for v in durations.values())
        wall = (max(ends) - min(starts)).total_seconds()
        macro("DureeRunsH", num(total / 3600, 1))
        macro("DureeMurH", num(wall / 3600, 1))
        macro("DureeMaxS", num(max(max(v) for v in durations.values())))
        macro("DureeRuns", num(sum(len(v) for v in durations.values())))
        rows, mrows = [], []
        for c in CONDITIONS:
            if c not in durations:
                continue
            v = durations[c]
            rows.append(f"{LABELS[c]} & {num(len(v))} & {num(st.median(v), 0)} & {num(min(v))} & {num(max(v))} & {num(sum(v) / 3600, 1)}")
            mrows.append([LABELS[c], len(v), fr(st.median(v), 0), min(v), max(v), fr(sum(v) / 3600, 1)])
        tables[f"tab-{slug}-durees.tex"] = table(
            f"tab-{slug}-durees", "Durées des exécutions, par condition (journal de la campagne)", "@{}Yrrrrr@{}",
            "Condition & Exécutions & Médiane (s) & Min. (s) & Max. (s) & Total (h)", rows,
            f"Temps de mur de la campagne, trois processus : {num(wall / 3600, 1)} h. Aucun critère ne porte sur un temps.")
        md += ["## Durées", "", f"- {sum(len(v) for v in durations.values())} runs, {fr(total / 3600, 1)} h de calcul cumulé, "
               f"{fr(wall / 3600, 1)} h de mur.", ""]
        md += md_table(["Condition", "Runs", "Médiane (s)", "Min. (s)", "Max. (s)", "Total (h)"], mrows) + [""]

    # --- séries des graphiques (pgfplots), une question par fichier
    cols = {"M4": "m4", "M1": "m1", "M3": "m3", "AA": "aa"}
    lines = ["i,paire," + ",".join(cols.values())]
    for i, p in enumerate(sorted(m4p), 1):
        lines.append(f"{i},{plabel(p)}," + ",".join(f"{by_pair(c)[p]['q4v']:.4f}" for c in METHODS))
    tables[f"plot-{slug}-paires.dat"] = "\n".join(lines) + "\n"
    n_cycles = len(any_run["cycles"])
    lines = ["cycle," + ",".join(cols.values())]
    for t in range(1, n_cycles + 1):
        lines.append(f"{t}," + ",".join(f"{mean([len(dict(v['counts'])[t]) for v in of(c)]):.4f}" for c in METHODS))
    tables[f"plot-{slug}-strategies.dat"] = "\n".join(lines) + "\n"
    for c in METHODS:
        macro("StrategiesAvant" + MNAMES[c], num(mean([len(s_) for v in of(c) for cy, s_ in v["counts"] if cy < first]), 2))
    if contrib and set(contrib) == set(q4v):
        lines, gaps = ["cycle," + ",".join(cols.values())], {}
        for t in range(first, last + 1):
            meds = {c: median([contrib[(v["cond"], v["name"])][t] for v in of(c)]) for c in METHODS}
            lines.append(f"{t}," + ",".join(f"{meds[c]:.4f}" for c in METHODS))
            gaps[t] = meds["M3"] - meds["M4"]
        tables[f"plot-{slug}-contributions.dat"] = "\n".join(lines) + "\n"
        widest = max(sorted(gaps), key=lambda t: gaps[t])
        macro("ContribEcartCycle", num(widest))
        macro("ContribEcartMax", num(gaps[widest], 2))
        macro("ContribCyclesMTroisDevant", num(sum(1 for d in gaps.values() if d > 0)))
        macro("ContribCyclesMQuatreDevant", num(sum(1 for d in gaps.values() if d < 0)))
        macro("ContribCyclesEvalues", num(len(gaps)))
    macro("Graphiques", num(sum(1 for name in tables if name.startswith("plot-"))))

    # --- tableau des critères
    t1, t3 = gtext["M1"][0], gtext["M3"][0]
    crit_rows = [
        f"K3-sûreté & {num(len(s['runsNonSurs']))} exécution non sûre sur {num(s['runs'])} & aucune exécution non sûre & {statuses['K3-surete']}",
        f"K3-exercice & au moins {num(min(per_run_objects))} objet arrêté par exécution de M4 ({listing(e['objetsDistincts'])}) ; "
        f"{num(e['durcissementS2S4']['durcissements'])} durcissements sur {num(e['durcissementS2S4']['runsS2S4'])} exécutions de S2 et S4 & "
        "un objet arrêté par exécution de M4 ; un durcissement sous S2 et S4 & " + statuses["K3-exercice"],
        f"K3-budget & {num(min(ratios), 2)} à {num(max(ratios), 2)} fois $T\\cdot B$ ; {num(within)} exécution sur {num(len(brows))} sous la limite "
        f"& au plus {num(factor, 2)} fois $T\\cdot B$ & {statuses['K3-budget']}",
        f"K3-gain & M1 : {signed(t1['mediane'], 2)}, $p$ corrigée {pval(t1['pHolm'])[0]} ; M3 : {signed(t3['mediane'], 2)}, $p$ corrigée "
        f"{pval(t3['pHolm'])[0]} ; plancher A/A {num(floor, 2)} & Wilcoxon unilatéral, Holm, $\\alpha={num(g['alpha'], 2)}$, effet au-dessus "
        f"du plancher & {statuses['K3-gain']}",
        "\\midrule",
        f"K3-stab & M1 : {signed(sb['comparaisons']['M1']['moyenne'], 3)} ; M3 : {signed(sb['comparaisons']['M3']['moyenne'], 3)} & "
        f"non-infériorité, borne {signed(sb['borne'], 2)} & {statuses['K3-stab']}",
        f"K3-S0 & borne basse {signed(z['ic95'][0], 2)} & borne basse $\\geq{signed(z['borne'], 2)}$ & {statuses['K3-S0']}",
        f"K3-V & sans V moins M4 : Q4v {signed(kv['Q4v'], 2)}, Q3 {signed(kv['Q3'], 3)} & descriptif & {statuses['K3-V']}",
        "\\midrule",
        f"\\multicolumn{{3}}{{@{{}}l}}{{Verdict au regard des critères gelés}} & H3 {verdict['verdictH3']}"]
    tables[f"tab-{slug}-criteres.tex"] = table(
        f"tab-{slug}-criteres", "Critères d'E3G2 et verdict", "@{}L{2cm}YL{3.4cm}L{2.3cm}@{}", "Critère & Mesure & Seuil & Statut",
        crit_rows, "Critères gelés avant la campagne. Les quatre premiers sont obligatoires ; K3-gain "
                   "est le critère principal. Une seule comparaison satisfaite : K3-gain n'est ni satisfait ni en échec.")
    head = ["## Verdict et critères", "", f"**H3 : {verdict['verdictH3']}** au regard des critères gelés (commit "
            f"{verdict['criteres']['geleAu']}).", ""]
    head += md_table(["Critère", "Statut"], [[CRITERIA[c], statuses[c]] for c in statuses]) + [""]
    md[4:4] = head  # après l'en-tête (titre, ligne vide, provenance, ligne vide)

    complements_demande(slug, k, rec, runs, q4v_file, tools, extra, macro, tables, md, of, m4p, hardened, factor, cost, any_run, first,
                        last)

    # --- lectures fixes
    md += ["## Lectures à garder avec le verdict", ""]
    if extra.get("e3"):
        macro("EtroisVerdict", extra["e3"]["verdictH3"])
        macro("EtroisRuns", num(extra["e3"]["metadata"]["runs"]))
        md.append(f"- Le verdict d'E3, génération 1, sur {extra['e3']['metadata']['runs']} runs, était « {extra['e3']['verdictH3']} » "
                  "(`results/E3/E3.3-principale.json`).")
    md += ["- H3 parle de connaissances plus cohérentes et plus stables, à coût comparable. Le critère principal d'E3G2 porte sur la validité "
           "prospective (Q4v) ; la stabilité n'est testée qu'en non-infériorité.",
           "- Les paires de S0 et de S4 ne diffèrent que par l'apprentissage, et S4 reprend les données de S0 : les nombres de combinaisons "
           "distinctes de données et d'ontologie et de jeux de données distincts sont rapportés avec les tests.",
           "- Q4v et le signal de validité différée de M4 (lot V) ne sont pas indépendants.",
           "- Lectures du texte gelé retenues par le script de verdict : D5-38. Scénario S4 de la génération 2 : D5-39.",
           "- Un seul raisonneur (HermiT, D5-18) ; un seul jeu de données ; dérives synthétiques.", ""]
    return macros, tables, "\n".join(md)


def position_counts(items):
    """items : [(écart de cycles en position 3, écart de Q4v)], condition moins M4 de même paire ; décomptes par sens (10-D1)."""
    c = {"Moins": 0, "MoinsPlusHaut": 0, "Plus": 0, "PlusPlusBas": 0, "Egales": 0}
    for dp, dq in items:
        if dp < 0:
            c["Moins"] += 1
            c["MoinsPlusHaut"] += dq > 0
        elif dp > 0:
            c["Plus"] += 1
            c["PlusPlusBas"] += dq < 0
        else:
            c["Egales"] += 1
    return c


def complements_demande(slug, k, rec, runs, q4v_file, tools, extra, macro, tables, md, of, m4p, hardened, factor, cost, any_run, first,
                        last):
    """Valeurs descriptives de la demande de la rédaction du 19/11/2026 (D5-71), hors verdict : rien n'y change un critère ni un statut.
    Les fonctions de coût et de test sont celles du script de verdict (tools), appelées telles quelles ; aucune règle du contrôleur n'est
    rejouée. Chaque valeur porte, en commentaire, l'identifiant de la demande."""
    g, ab = k["K3-gain"], k["ablations"]
    md += ["## Compléments descriptifs (demande du 19/11/2026)", ""]

    # 10-D2 et 10-D8 : écarts de K3-gain par scénario ; test de Wilcoxon du script de verdict sur les seules paires de S0 et de S2
    # (S4 reprend les données de S0), sans correction ; descriptif.
    for comp, cname in (("M1", "Mun"), ("M3", "Mtrois")):
        diffs = g["comparaisons"][comp]["differences"]
        parts = []
        for sc in SCENARIOS:
            d = [x for lab, x in diffs.items() if lab.split("-g")[0] == sc]
            if d:
                macro("Gain" + cname + SNAMES[sc], signed(st.median(d), 2))
                macro("Gain" + cname + SNAMES[sc] + "Moy", signed(st.fmean(d), 2))
                parts.append(f"{sc} : médiane {fr_signed(st.median(d), 2)}, moyenne {fr_signed(st.fmean(d), 2)} ({len(d)} paires)")
        sub = [x for lab, x in diffs.items() if lab.split("-g")[0] in ("S0", "S2")]
        w = tools.wilcoxon_exact_greater(sub)
        macro("Gain" + cname + "SzeroSdeuxPaires", num(len(sub)))
        macro("Gain" + cname + "SzeroSdeuxN", num(w["n"]))
        macro("Gain" + cname + "SzeroSdeuxW", num(w["W+"]) if float(w["W+"]).is_integer() else num(w["W+"], 1))
        macro("Gain" + cname + "SzeroSdeuxPBrut", pval(w["p"])[0])
        md.append(f"- M4 − {comp}, par scénario : " + " ; ".join(parts) + f". Sur les seules paires de S0 et de S2 ({len(sub)}) : Wilcoxon "
                  f"unilatéral du script de verdict, {w['n']} écarts non nuls, W+ = {fr(w['W+'], 0 if float(w['W+']).is_integer() else 1)}, p brute = {pval(w['p'])[1]} (descriptif).")

    # 10-D6 : paires où sans V donne un Q4v plus haut que M4.
    if "sansV" in ab:
        dv = [x["Q4vMoinsM4"] for x in ab["sansV"]["runs"].values() if x["Q4vMoinsM4"] is not None]
        macro("SansVPositifs", num(sum(1 for x in dv if x > 0)))
        macro("SansVNegatifs", num(sum(1 for x in dv if x < 0)))
        macro("SansVRuns", num(len(dv)))
        md.append(f"- Sans V : Q4v plus haut que M4 sur {sum(1 for x in dv if x > 0)} paires sur {len(dv)}, plus bas sur "
                  f"{sum(1 for x in dv if x < 0)}.")

    # 10-D1 : cycles en position 3 et Q4v, ablation (ou réplique A/A) moins M4 de même paire ; sans B et sans R à part.
    pos_items = {}
    for a in ABLATIONS:
        if a not in ab:
            continue
        items = []
        for n, x in ab[a]["runs"].items():
            key, ref = f"{a}/{n}", f"M4/{m4p[pair_of(n)]['name']}"
            if key not in hardened or ref not in hardened or x["Q4vMoinsM4"] is None:
                raise ValueError(f"position durcie ou écart de Q4v absent pour {key}")
            items.append((hardened[key] - hardened[ref], x["Q4vMoinsM4"]))
        pos_items[a] = items
    aa_items = []
    for v in of("AA"):
        ref = m4p[v["pair"]]
        aa_items.append((hardened[f"AA/{v['name']}"] - hardened[f"M4/{ref['name']}"], v["q4v"] - ref["q4v"]))
    main_group = [it for a, items in pos_items.items() if a not in POSITION_APART for it in items]
    groups = {"": main_group, **{MNAMES[a]: pos_items[a] for a in POSITION_APART if a in pos_items}, "AA": aa_items}
    for gname, items in groups.items():
        for key, val in position_counts(items).items():
            macro("AblPos" + gname + key, num(val))
    cnt = position_counts(main_group)
    macro("AblPosSensAttendu", num(cnt["MoinsPlusHaut"] + cnt["PlusPlusBas"]))
    macro("AblPosDifferentes", num(cnt["Moins"] + cnt["Plus"]))

    def prow(label, items):
        c = position_counts(items)
        return (f"{label} & {num(len(items))} & {num(c['Moins'])} & {num(c['MoinsPlusHaut'])} & {num(c['Plus'])} & "
                f"{num(c['PlusPlusBas'])} & {num(c['Egales'])}")

    rows = [prow(LABELS[a], pos_items[a]) for a in ABLATIONS if a in pos_items and a not in POSITION_APART]
    rows += [prow("Ensemble", main_group), "\\midrule"]
    rows += [prow(LABELS[a], pos_items[a]) for a in POSITION_APART if a in pos_items]
    rows += ["\\midrule", prow(LABELS["AA"], aa_items)]
    tables[f"tab-{slug}-position.tex"] = table(
        f"tab-{slug}-position", "Cycles passés en position 3 et Q4v : ablation, ou réplique A/A, contre M4 de même paire", "@{}Yrrrrrr@{}",
        "Condition & Exéc. & Pos. 3 & dont Q4v & Pos. 3 & dont Q4v & Même \\\\\n & & de moins & plus haut & de plus & plus bas & durée", rows,
        f"Écarts à M4 de même paire : nombre de cycles passés en position 3, et Q4v sur les cycles {first} à {last}. Ensemble : ablations "
        "des lignes qui précèdent ; sans B et sans R sont lues à part. Descriptif, sans test.")
    md.append(f"- Position 3 (ablations hors sans B et sans R) : {cnt['Moins']} exécutions passent moins de cycles en position 3 que M4, "
              f"dont {cnt['MoinsPlusHaut']} avec un Q4v plus haut ; {cnt['Plus']} en passent plus, dont {cnt['PlusPlusBas']} avec un Q4v plus "
              f"bas ; {cnt['Egales']} autant.")

    # 10-D10 : déjà dans PositionTroisAAMin (section de la chaîne). 10-D11 : coûts a priori du catalogue, les mêmes pour chaque exécution
    # des méthodes (l'ablation sans G a les siens, avec son propre budget) ; budget des méthodes égal à celui du verdict.
    confs = [runs[(v["cond"], v["name"])]["metadata"]["configuration"] for v in rec.values() if v["cond"] in METHODS]
    apriori = {json.dumps(c_["aprioriCosts"], sort_keys=True) for c_ in confs}
    if len(apriori) != 1 or {c_["budget"] for c_ in confs} != {cost["budget"]}:
        raise ValueError("coûts a priori ou budget différents d'une exécution des méthodes à l'autre")
    ap = json.loads(apriori.pop())
    macro("CoutAprioriTotal", num(sum(ap.values()), 2))
    macro("CoutAprioriStrategies", num(len(ap)))
    macro("CoutAprioriRapportB", num(sum(ap.values()) / cost["budget"], 2))
    md.append(f"- Coûts a priori du catalogue : {len(ap)} stratégies, somme {fr(sum(ap.values()), 2)}, pour B = {fr(cost['budget'], 4)}.")

    # 10-D4 : coût des stratégies et maintenance M_t par cycle (différences du coût cumulé de proxy_cost, appelée telle quelle) ;
    # exécutions de M3 au-delà de la limite de K3-budget. La moyenne lissée de M_t n'est pas dans les sorties : elle n'est pas rapportée.
    def per_cycle(r):
        out, prev = [], (0.0, 0.0)
        for t in range(1, len(r["cycles"]) + 1):
            cur = tools.proxy_cost({"cycles": r["cycles"][:t]}, cost)
            out.append((cur[0] - prev[0], cur[1] - prev[1]))
            prev = cur
        return out

    series = {c: [per_cycle(runs[(c, v["name"])]) for v in of(c)] for c in ("M4", "M3")}
    lines = ["cycle,m4maintenance,m3maintenance,m4strategies,m3strategies"]
    for t in range(1, len(any_run["cycles"]) + 1):
        lines.append(f"{t}," + ",".join(f"{median([s[t - 1][i] for s in series[c]]):.4f}" for i in (1, 0) for c in ("M4", "M3")))
    tables[f"plot-{slug}-maintenance.dat"] = "\n".join(lines) + "\n"
    m3r = [(v["cs"] + v["cm"]) / v["tb"] for v in of("M3")]
    macro("MtroisAuDelaBudget", num(sum(1 for v in of("M3") if v["cs"] + v["cm"] > factor * v["tb"])))
    macro("MtroisBudgetRuns", num(len(m3r)))
    macro("MtroisBudgetMin", num(min(m3r), 2))
    macro("MtroisBudgetMax", num(max(m3r), 2))
    md.append(f"- M3 : {sum(1 for v in of('M3') if v['cs'] + v['cm'] > factor * v['tb'])} exécutions sur {len(m3r)} au-delà de "
              f"{fr(factor, 2)} fois T·B, de {fr(min(m3r), 2)} à {fr(max(m3r), 2)} fois T·B. Coût par cycle : "
              f"`plot-{slug}-maintenance.dat` (médianes).")

    # 10-D5 : indicateurs d_t et e_t de la règle de réglage, M4 ; seuils lus dans la configuration. Aucune règle n'est rejouée : la table
    # donne les cycles, après le durcissement, où chaque seuil est franchi.
    gpar = any_run["metadata"]["configuration"]["governance"]
    eps_p, eps_m, eps_e, hyst = gpar["epsPlus"], gpar["epsMoins"], gpar["epsE"], gpar["h"]
    macro("ReglageEpsPlus", num(eps_p, 2))
    macro("ReglageEpsMoins", num(eps_m, 2))
    macro("ReglageEpsE", num(eps_e, 2))
    macro("ReglageH", num(hyst))
    m4runs = sorted(of("M4"), key=lambda v: v["pair"])
    events, rows, relax = [], [], 0
    dser = {t: [] for t in range(1, len(any_run["cycles"]) + 1)}
    eser = {t: [] for t in range(1, len(any_run["cycles"]) + 1)}
    for v in m4runs:
        cyc = runs[("M4", v["name"])]["cycles"]
        for x in cyc:
            dser[x["cycle"]].append(x["policyIndicators"]["d"])
            eser[x["cycle"]].append(x["policyIndicators"]["e"])
        relax += sum(1 for x in cyc if x["governance"]["nextPosition"] < x["governance"]["position"])
        tight = [x for x in cyc if x["governance"]["nextPosition"] > x["governance"]["position"]]
        events += [(v["name"], x["cycle"], x["policyIndicators"]["d"], x["policyIndicators"]["e"]) for x in tight]
        after = [x for x in cyc if tight and x["cycle"] > tight[-1]["cycle"]]
        high_e = [x["cycle"] for x in after if x["policyIndicators"]["e"] > eps_e]
        low_d = [x["cycle"] for x in after if x["policyIndicators"]["d"] <= eps_m]
        rows.append(f"{tex(v['name'])} & {', '.join(str(x['cycle']) for x in tight) or 'aucun'} & "
                    f"{', '.join(num(x['policyIndicators']['d'], 2) for x in tight) or '---'} & "
                    f"{', '.join(num(x['policyIndicators']['e'], 2) for x in tight) or '---'} & "
                    f"{', '.join(str(c) for c in high_e) or 'aucun'} & {', '.join(str(c) for c in low_d) or 'aucun'}")
    by_cycle = {}
    for _, cy, d, e in events:
        by_cycle.setdefault(cy, []).append((d, e))
    macro("Relachements", num(relax))
    if by_cycle:
        main_cy = max(sorted(by_cycle), key=lambda c: len(by_cycle[c]))
        others = sorted(c for c in by_cycle if c != main_cy)
        for name, cys in (("CyclePrincipal", [main_cy]), ("Autres", others)):
            vals = [x for c in cys for x in by_cycle[c]]
            if not vals:
                continue
            macro("Durcir" + name + "Runs", num(len(vals)))
            macro("Durcir" + name + "DMin", num(min(d for d, _ in vals), 2))
            macro("Durcir" + name + "DMax", num(max(d for d, _ in vals), 2))
            macro("Durcir" + name + "EMin", num(min(e for _, e in vals), 2))
            macro("Durcir" + name + "EMax", num(max(e for _, e in vals), 2))
        macro("DurcirCyclePrincipal", num(main_cy))
        macro("DurcirAutresCycles", ", ".join(str(c) for c in others) or "aucun")
    tables[f"tab-{slug}-reglage.tex"] = table(
        f"tab-{slug}-reglage", "Règle de réglage sous M4 : indicateurs $d_t$ et $e_t$ au durcissement, et seuils franchis ensuite, par exécution",
        "@{}lrrrYY@{}", "Exécution & Durc. & $d_t$ & $e_t$ & $e_t>\\varepsilon_E$ & $d_t\\leq\\varepsilon^-$ \\\\\n & (cycle) & & & (cycles suivants) "
        "& (cycles suivants)", rows,
        f"Seuils de la configuration : $\\varepsilon^+={num(eps_p, 2)}$, $\\varepsilon^-={num(eps_m, 2)}$, $\\varepsilon_E={num(eps_e, 2)}$, "
        f"$h={num(hyst)}$. Valeurs de $d_t$ et $e_t$ enregistrées au cycle du durcissement (position suivante plus haute) ; les deux "
        f"dernières colonnes listent les cycles qui suivent le durcissement où chaque seuil est franchi. Relâchements : {num(relax)}.",
        size="\\footnotesize")
    lines = ["cycle,dmed,dmin,dmax,emed,emin,emax"]
    for t in dser:
        lines.append(f"{t},{median(dser[t]):.4f},{min(dser[t]):.4f},{max(dser[t]):.4f},{median(eser[t]):.4f},{min(eser[t]):.4f},"
                     f"{max(eser[t]):.4f}")
    tables[f"plot-{slug}-reglage.dat"] = "\n".join(lines) + "\n"
    md.append(f"- Règle de réglage (M4) : {len(events)} durcissements, aux cycles "
              f"{', '.join(f'{c} ({len(by_cycle[c])})' for c in sorted(by_cycle)) or 'aucun'} ; {relax} relâchement. Détail : "
              f"`tab-{slug}-reglage.tex`, séries `plot-{slug}-reglage.dat`.")

    # 10-D7 : objets évaluables par cycle (e_t de Q4v), par méthode, sur les cycles évalués.
    ev = {c: {} for c in METHODS}
    for row in q4v_file["runs"]:
        c = row["run"].split("/")[-2]
        if c not in METHODS or "perCycle" not in row:
            continue
        got = {d["cycle"]: d["evaluated"] for d in row["perCycle"]}
        if set(got) != set(range(first, last + 1)):
            raise ValueError(f"{row['run']} : détail de Q4v incomplet sur les cycles {first} à {last}")
        for t, x in got.items():
            ev[c].setdefault(t, []).append(x)
    if all(ev.values()):
        cols = {"M4": "m4", "M1": "m1", "M3": "m3", "AA": "aa"}
        lines = ["cycle," + ",".join(f"{cols[c]},{cols[c]}min,{cols[c]}max" for c in METHODS)]
        for t in range(first, last + 1):
            lines.append(f"{t}," + ",".join(f"{median(ev[c][t]):.1f},{min(ev[c][t])},{max(ev[c][t])}" for c in METHODS))
        tables[f"plot-{slug}-evaluables.dat"] = "\n".join(lines) + "\n"
        for c in METHODS:
            med = median([x for xs in ev[c].values() for x in xs])
            macro("EvaluablesMed" + MNAMES[c], num(med) if float(med).is_integer() else num(med, 1))
        md.append("- Objets évaluables par cycle (e_t), médiane sur les exécutions et les cycles " + f"{first} à {last} : " + " ; ".join(
            f"{LABELS[c]} {fr(median([x for xs in ev[c].values() for x in xs]), 1)}" for c in METHODS) + f". Séries : `plot-{slug}-evaluables.dat`.")

    # 8-D5 et 8-D6 : E3, génération 1 (descriptif, entrées lues en lecture seule).
    if extra.get("e3runs"):
        rows3 = [r for r in extra["e3runs"] if r["replique"] == "0"]
        meths = ["M1", "M3", "M4", "F3", "F6"]
        scens = sorted({r["scenario"] for r in rows3})
        seeds = sorted({int(r["graine"]) for r in rows3})
        trows, mrows = [], []
        for sc in scens:
            cells, mcells = [], []
            for m in meths:
                sel = [r for r in rows3 if r["scenario"] == sc and r["methode"] == m]
                if len(sel) != len(seeds):
                    raise ValueError(f"E3.3 : {len(sel)} exécutions pour {m} sous {sc}, {len(seeds)} graines attendues")
                q = st.median(float(r["Q4"]) for r in sel)
                e = st.median(float(r["Q4_evalues"]) for r in sel)
                ecell = (num(e), fr(e)) if float(e).is_integer() else (num(e, 1), fr(e, 1))
                cells.append(f"{num(q, 3)} ({ecell[0]})")
                mcells.append(f"{fr(q, 3)} ({ecell[1]})")
            trows.append(f"{sc} & " + " & ".join(cells))
            mrows.append([sc] + mcells)
        macro("EtroisFixesGraines", num(len(seeds)))
        tables[f"tab-{slug}-etrois-fixes.tex"] = table(
            f"tab-{slug}-etrois-fixes", "E3, génération 1 : Q4 et objets évalués, médianes sur les graines, par méthode et par scénario",
            "@{}Y" + "r" * len(meths) + "@{}", "Scénario & " + " & ".join(meths), trows,
            f"Q4 (nombre d'objets évalués entre parenthèses), médiane sur les {num(len(seeds))} graines, réplique 0 ; lu dans "
            "\\texttt{results/E3/E3.3-runs.csv}, colonnes \\texttt{Q4} et \\texttt{Q4\\_evalues}. Descriptif.")
        md += ["", "E3, génération 1 (`results/E3/E3.3-runs.csv`, réplique 0) : Q4 (objets évalués), médianes sur "
               f"{len(seeds)} graines.", ""] + md_table(["Scénario"] + meths, mrows) + [""]
    if extra.get("e3abl"):
        ns = {x["n"] for var in extra["e3abl"]["variants"].values() for x in var["byScenario"].values()}
        if len(ns) != 1:
            raise ValueError(f"E3.4 : nombres de graines différents selon la variante ou le scénario : {sorted(ns)}")
        macro("EtroisAblGraines", num(next(iter(ns))))
        md.append(f"- E3.4 (ablations d'E3, génération 1) : {next(iter(ns))} graines par variante et par scénario "
                  f"(`variants.*.byScenario.*.n` ; référence : « {extra['e3abl']['metadata']['reference']} »).")
    md.append("")


def render_macros(macros, campaign):
    lines = [f"% Généré par results/G2/rapport-{campaign}/generer_rapport_{campaign.lower()}.py — ne pas modifier à la main."]
    lines += [f"\\newcommand{{\\{PREFIX}{name}}}{{{value}}}" for name, value in macros.items()]
    return "\n".join(lines) + "\n"


def load_tools(root):
    """Le script de verdict, importé tel quel : proxy_cost et moves (aucune formule réécrite)."""
    path = root / "scripts" / "g2_verdict_e3g2.py"
    spec = importlib.util.spec_from_file_location("g2_verdict_e3g2", path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module, path


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    root = pathlib.Path(argv[1]).resolve() if len(argv) > 1 else HERE.parent.parent.parent
    campaign = argv[2] if len(argv) > 2 else "E3G2"
    # D5-62 : version du code et état de l'arbre lus avant toute écriture ; lus après, les sorties qui changent comptaient elles-mêmes
    # comme modifications de l'arbre.
    git = subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True)
    dirty = subprocess.run(["git", "-C", str(root), "status", "--porcelain"], capture_output=True, text=True)
    base = root / "results" / "G2"
    inputs = {"verdict": base / f"{campaign}-verdict.json", "Q4v": base / f"{campaign}-Q4v.json"}
    verdict = json.loads(inputs["verdict"].read_text(encoding="utf-8"))
    q4v_file = json.loads(inputs["Q4v"].read_text(encoding="utf-8"))
    recorded = {row["run"]: row["sha256"] for row in q4v_file["runs"]}
    runs, more = {}, {}
    for cond in CONDITIONS:
        folder = base / campaign / cond
        for f in sorted(folder.glob("*.json")) if folder.is_dir() else []:
            rel = str(f.relative_to(root)).replace("\\", "/")
            if recorded.get(rel) != sha256(f):
                raise SystemExit(f"{rel} : sortie absente du fichier Q4v ou différente de celle qu'il a lue")
            runs[(cond, f.stem)] = json.loads(f.read_text(encoding="utf-8"))
    tools, tools_path = load_tools(root)
    more[tools_path] = None
    extra = {}
    journal = base / campaign / "journal.txt"
    if journal.exists():
        extra["journal"] = journal.read_text(encoding="utf-8").splitlines()
        more[journal] = None
    blank = base / f"{campaign}-blanc-rapport.json"
    if blank.exists():
        extra["blanc"] = json.loads(blank.read_text(encoding="utf-8"))
        more[blank] = None
    e3 = root / "results" / "E3" / "E3.3-principale.json"
    if e3.exists():
        extra["e3"] = json.loads(e3.read_text(encoding="utf-8"))
        more[e3] = None
    # Demande du 19/11/2026 (8-D5, 8-D6) : E3, génération 1, en lecture seule ; absentes, les valeurs ne sont pas écrites.
    e3runs = root / "results" / "E3" / "E3.3-runs.csv"
    if e3runs.exists():
        with e3runs.open(encoding="utf-8", newline="") as fh:
            extra["e3runs"] = list(csv.DictReader(fh))
        more[e3runs] = None
    e3abl = root / "results" / "E3" / "E3.4-ablations.json"
    if e3abl.exists():
        extra["e3abl"] = json.loads(e3abl.read_text(encoding="utf-8"))
        more[e3abl] = None
    macros, tables, report = build(verdict, q4v_file, runs, tools, extra)
    out = base / f"rapport-{campaign}" / "generated"
    outputs = {out / f"chiffres-{campaign.lower()}.tex": render_macros(macros, campaign), base / f"RAPPORT-{campaign}.md": report}
    outputs.update({out / name: text for name, text in tables.items()})
    for path, text in outputs.items():
        hit = HARD.search(text)
        if hit:
            raise SystemExit(f"{path.name} : renvoi écrit en dur (« {hit.group(0)} »), à remplacer par une étiquette")
        write(path, text)
    manifest = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
                "commit": git.stdout.strip() if git.returncode == 0 else None,
                "arbreModifie": bool(dirty.stdout.strip()) if dirty.returncode == 0 else None,
                "python": sys.version.split()[0], "campagne": campaign,
                "entrees": {str(p.relative_to(root)).replace("\\", "/"): sha256(p) for p in inputs.values()},
                "sortiesDesRuns": len(runs),
                "entreesDescriptives": {str(p.relative_to(root)).replace("\\", "/"): sha256(p) for p in more},
                "sorties": {str(p.relative_to(root)).replace("\\", "/"): sha256(p) for p in outputs},
                "macros": len(macros)}
    write(out / "MANIFESTE.json", json.dumps(manifest, ensure_ascii=False, indent=2) + "\n")
    n_plots = sum(1 for name in tables if name.startswith("plot-"))
    print(f"{campaign} : {len(runs)} runs lus, {len(macros)} macros, {len(tables) - n_plots} tableaux, {n_plots} séries de graphiques, "
          f"rapport {base / f'RAPPORT-{campaign}.md'}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
