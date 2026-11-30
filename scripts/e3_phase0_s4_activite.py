"""Phase 0 d'E3 : activité par inscription et par fenêtre, pour la redéfinition d'ÉtudiantActif du scénario S4 (D3-4).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_phase0_s4_activite.py

Lit data/oulad (studentInfo, studentRegistration, studentVle, vle, courses) sans passer par H2. Étudiants comptés comme
dans E3Abox : inscriptions de studentInfo des présentations 2013B, 2013J, 2014B, 2014J non désinscrites avant le début
de la fenêtre ; fenêtres de WindowFeatures (quatre par présentation, la première ouverte à gauche, la dernière à droite).
Pour chaque cycle : part des étudiants ayant au moins k jours actifs (k = 1, 2, 4, 6, 8, 10, 12), au moins deux
ressources, au moins deux types d'activité, et nombre d'individus d'activité selon le codage (un par jour, un par
ressource, min(n, 2), un seul aujourd'hui).
Sorties : results/E3/phase0-s4-activite.{json,csv}. Analyse de conception du scénario, pas un résultat d'E3.
"""
import csv
import datetime
import json
import pathlib
import statistics
import subprocess
from collections import defaultdict

ROOT = pathlib.Path(__file__).resolve().parent.parent
DATA = ROOT / "data" / "oulad"
E3 = ROOT / "results" / "E3"
PRESENTATIONS = ["2013B", "2013J", "2014B", "2014J"]
WINDOWS = 4
KS = [1, 2, 4, 6, 8, 10, 12]
K_RETENU = 8  # décision de l'auteur du 01/11/2026 (D3-4) : au moins un jour actif par semaine


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def rows(name):
    with open(DATA / name, encoding="utf-8", newline="") as f:
        yield from csv.DictReader(f)


def first_day(length, j):
    return -10**9 if j <= 1 else (j - 1) * length // WINDOWS


def cut_day(length, j):
    return 10**9 if j >= WINDOWS else j * length // WINDOWS - 1


def window(length, d):
    for j in range(1, WINDOWS + 1):
        if first_day(length, j) <= d <= cut_day(length, j):
            return j
    raise ValueError(d)


def main():
    length = {(r["code_module"], r["code_presentation"]): int(r["module_presentation_length"]) for r in rows("courses.csv")}
    unreg = {(r["code_module"], r["code_presentation"], r["id_student"]):
             None if r["date_unregistration"] in ("?", "") else int(r["date_unregistration"])
             for r in rows("studentRegistration.csv")}
    students = [(r["code_module"], r["code_presentation"], r["id_student"]) for r in rows("studentInfo.csv")
                if r["code_presentation"] in PRESENTATIONS]
    atype = {r["id_site"]: r["activity_type"] for r in rows("vle.csv")}
    days, sites, types = defaultdict(set), defaultdict(set), defaultdict(set)
    for r in rows("studentVle.csv"):
        p = r["code_presentation"]
        if p not in PRESENTATIONS:
            continue
        m, d = r["code_module"], int(r["date"])
        k = (m, p, r["id_student"], window(length[(m, p)], d))
        days[k].add(d)
        sites[k].add(r["id_site"])
        types[k].add(atype.get(r["id_site"], "?"))
    cycles = []
    for p in PRESENTATIONS:
        for j in range(1, WINDOWS + 1):
            n, at_least, sites2, types2 = 0, {k: 0 for k in KS}, 0, 0
            per_day = per_site = capped = 0
            active_days = []
            weeks = []
            for (m, pp, s) in students:
                if pp != p:
                    continue
                u = unreg.get((m, p, s))
                if u is not None and u < first_day(length[(m, p)], j):
                    continue
                n += 1
                weeks.append(length[(m, p)] / WINDOWS / 7)
                key = (m, p, s, j)
                nd, ns, nt = len(days.get(key, ())), len(sites.get(key, ())), len(types.get(key, ()))
                for k in KS:
                    at_least[k] += nd >= k
                sites2 += ns >= 2
                types2 += nt >= 2
                per_day += nd
                per_site += ns
                capped += min(nd, 2)
                if nd:
                    active_days.append(nd)
            cycles.append({
                "cycle": PRESENTATIONS.index(p) * WINDOWS + j, "presentation": p, "window": j, "students": n,
                "shareAtLeastKActiveDays": {str(k): at_least[k] / n for k in KS},
                "shareAtLeast2Resources": sites2 / n, "shareAtLeast2ActivityTypes": types2 / n,
                "activityIndividuals": {"onePerActiveDay": per_day, "onePerResource": per_site, "minN2": capped,
                                        "current": at_least[1]},
                "regularActivityAssertionsK": at_least[K_RETENU],
                "medianActiveDays": statistics.median(active_days) if active_days else 0,
                "medianWindowWeeks": statistics.median(weeks),
            })
    out = {
        "metadata": {
            "experiment": "E3/phase-0/S4-activite",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "source": "data/oulad (CSV)",
            "kRetenu": K_RETENU,
            "note": "analyse de conception de S4 (D3-4) ; aucun verdict d'E3 n'en dépend",
        },
        "cycles": cycles,
    }
    E3.mkdir(parents=True, exist_ok=True)
    (E3 / "phase0-s4-activite.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    with open(E3 / "phase0-s4-activite.csv", "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(["cycle", "presentation", "fenetre", "etudiants", *[f"part_au_moins_{k}_jours" for k in KS],
                    "part_2_ressources", "part_2_types", "indiv_par_jour", "indiv_par_ressource", "indiv_min_n_2",
                    "indiv_actuel", f"assertions_ActiviteReguliere_k{K_RETENU}", "mediane_jours_actifs",
                    "semaines_fenetre"])
        for c in cycles:
            a = c["activityIndividuals"]
            w.writerow([c["cycle"], c["presentation"], c["window"], c["students"],
                        *[f"{c['shareAtLeastKActiveDays'][str(k)]:.4f}" for k in KS],
                        f"{c['shareAtLeast2Resources']:.4f}", f"{c['shareAtLeast2ActivityTypes']:.4f}",
                        a["onePerActiveDay"], a["onePerResource"], a["minN2"], a["current"],
                        c["regularActivityAssertionsK"], c["medianActiveDays"], f"{c['medianWindowWeeks']:.1f}"])
    c9 = next(c for c in cycles if c["cycle"] == 9)
    print(f"[E3 phase 0] S4 : au cycle 9, actifs {c9['shareAtLeastKActiveDays']['1']:.3f}, "
          f">= {K_RETENU} jours {c9['shareAtLeastKActiveDays'][str(K_RETENU)]:.3f}")


if __name__ == "__main__":
    main()
