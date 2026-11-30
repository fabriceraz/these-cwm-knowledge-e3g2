"""Contrôle des axiomes candidats du socle commun sur les seules présentations de 2013 (règle de réglage proposée).

Usage (depuis la racine) : python -I scripts/ontologie_candidats.py
Compte, pour chaque contrainte de domaine envisagée, ses exceptions dans OULAD. Un axiome strict qui a des exceptions serait rejeté par
(V2) ou rendrait l'ABox incohérente. Les présentations de 2014 ne sont pas lues. Sortie : results/E4/ontologie-candidats.json.
"""
import collections
import csv
import json
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
D = ROOT / "data/oulad"
KEEP = {"2013B", "2013J"}


def rows(name):
    with open(D / f"{name}.csv", newline="", encoding="utf-8") as f:
        yield from csv.DictReader(f)


def main():
    info = {(r["code_module"], r["code_presentation"], r["id_student"]): r for r in rows("studentInfo") if r["code_presentation"] in KEEP}
    reg = {(r["code_module"], r["code_presentation"], r["id_student"]): r for r in rows("studentRegistration") if r["code_presentation"] in KEEP}
    assess = {r["id_assessment"]: r for r in rows("assessments") if r["code_presentation"] in KEEP}
    length = {(r["code_module"], r["code_presentation"]): int(r["module_presentation_length"]) for r in rows("courses")}
    out = {"inscriptions": len(info), "resultats": collections.Counter(r["final_result"] for r in info.values()),
           "typesEvaluation": collections.Counter(a["assessment_type"] for a in assess.values())}
    unreg = {k: int(r["date_unregistration"]) for k, r in reg.items() if r["date_unregistration"] not in ("?", "")}
    withdrawn = {k for k, r in info.items() if r["final_result"] == "Withdrawn"}
    out["withdrawnSansDesinscription"] = len(withdrawn - set(unreg))
    out["desinscritNonWithdrawn"] = len(set(unreg) - withdrawn)
    out["desinscritAvantDebut"] = sum(v <= 0 for v in unreg.values())
    weights = collections.defaultdict(float)
    for a in assess.values():
        weights[(a["code_module"], a["code_presentation"], a["assessment_type"] == "Exam")] += float(a["weight"] or 0)
    out["poidsHorsExamen"] = collections.Counter(v for k, v in weights.items() if not k[2])
    out["poidsExamen"] = collections.Counter(v for k, v in weights.items() if k[2])
    out["presentationsAvecExamen"] = sum(1 for k in weights if k[2])
    out["presentations"] = len({k[:2] for k in weights})
    scores = collections.Counter()
    submitted = collections.defaultdict(list)
    missing_score = banked = late_unreg = 0
    for r in rows("studentAssessment"):
        a = assess.get(r["id_assessment"])
        if a is None:
            continue
        k = (a["code_module"], a["code_presentation"], r["id_student"])
        banked += r["is_banked"] == "1"
        if r["score"] in ("?", ""):
            missing_score += 1
        else:
            s = float(r["score"])
            scores["<0 ou >100"] += not 0 <= s <= 100
            submitted[k].append((a["assessment_type"], s))
        if k in unreg and int(r["date_submitted"]) > unreg[k]:
            late_unreg += 1
    out.update({"scoreAbsent": missing_score, "scoreHorsBornes": scores["<0 ou >100"], "reportees": banked, "remisesApresDesinscription": late_unreg})
    passed = {k for k, r in info.items() if r["final_result"] in ("Pass", "Distinction")}
    out["diplomesSansAucuneRemise"] = len(passed - set(submitted))
    out["diplomesAvecEchecUnDevoir"] = sum(any(s < 40 for _, s in submitted.get(k, [])) for k in passed)
    out["diplomes"] = len(passed)
    out["diplomesAvecExamenEchoue"] = sum(any(t == "Exam" and s < 40 for t, s in submitted.get(k, [])) for k in passed)
    active = collections.defaultdict(lambda: [0, -10 ** 6])
    after = set()
    for r in rows("studentVle"):
        if r["code_presentation"] not in KEEP:
            continue
        k = (r["code_module"], r["code_presentation"], r["id_student"])
        day = int(r["date"])
        active[k][0] += int(r["sum_click"])
        active[k][1] = max(active[k][1], day)
        if k in unreg and day > unreg[k]:
            after.add(k)
    out["inscriptionsSansActivite"] = len(set(info) - set(active))
    out["diplomesSansActivite"] = len(passed - set(active))
    out["activiteApresDesinscription"] = len(after)
    out["activiteApresFin"] = sum(v[1] > length[k[:2]] for k, v in active.items())
    by_student = collections.Counter(k[2] for k in info)
    out["etudiantsPlusieursInscriptions"] = sum(v > 1 for v in by_student.values())
    out["reinscritsMemeModule"] = sum(int(r["num_of_prev_attempts"]) > 0 for r in info.values())
    res = json.loads(json.dumps(out, default=dict))
    (ROOT / "results/E4/ontologie-candidats.json").write_text(json.dumps(res, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(res, ensure_ascii=False))


if __name__ == "__main__":
    main()
