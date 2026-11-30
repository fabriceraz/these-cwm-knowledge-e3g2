"""E2.1, règle 8 : relance datée des sous-expériences d'E1 touchées par la modification de la couche Knowledge.

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e2_relance_e1.py [motif] [lanceur…]

La modification KnowledgeUnit.content [1..*] -> [0..*] (section 5.4.4, D2-6) change le métamodèle éprouvé par
E1 et le code généré de la couche. Ce script extrait le commit courant (HEAD, qui doit contenir la modification)
dans un worktree temporaire, y construit le projet (`mvn -o verify`, tests compris), y exécute les lanceurs
E1.1, E1.2, E1.3, E1.8 (génération du code et outils hérités), puis copie leurs sorties dans
results/E2/relances-E1/<date>/ et compare chaque JSON, hors métadonnées, à celui de l'étiquette E1-final.
Les résultats d'E1 du dépôt et l'étiquette ne sont pas touchés. Sortie supplémentaire :
results/E2/relances-E1/<date>/comparaison.json. Si le dossier du jour existe déjà, la relance va dans <date>-b,
<date>-c… (une relance n'en écrase jamais une autre). Arguments facultatifs : le motif de la relance, puis les
lanceurs à relancer (par défaut ceux de LAUNCHERS).
"""
import datetime
import importlib.util
import json
import os
import pathlib
import shutil
import sys
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
_spec = importlib.util.spec_from_file_location("phase0", ROOT / "scripts" / "e2_phase0_reconstruction.py")
phase0 = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(phase0)

PKG = "mg.univfianar.these.cwmk.experiments."
LAUNCHERS = [
    ("E11Conservativity", ["E1.1-conservativite.json", "E1.1-mutations.csv"]),
    ("E12NonRegression", ["E1.2-non-regression.json", "E1.2-non-regression.csv"]),
    ("E13Invariants", ["E1.3-invariants.json", "E1.3-invariants.csv", "E1.3-invariants-corriges.ocl"]),
    ("E18CodeGeneration", ["E1.8-generation-code.json"]),
    ("E18LegacyTools", ["E1.8-outils-herites.json", "E1.8-outils-herites.csv"]),
]
OTHERS = {
    "E14RoundTripOwl": ["E1.4-allerretour-K.json", "E1.4-allerretour-K.csv", "E1.4-synthese.csv"],
    "E15Transformations": ["E1.5-transformations.json", "E1.5-temps.csv", "E1.5-regles.csv", "E1.5-tableau-4.8.csv",
                           "E1.5-allerretour-FMD.csv"],
    "E17Illustration": ["E1.7-illustration.json"],
    "E19PropertyTests": ["E1.9-proprietes.json", "E1.9-proprietes.csv"],
}


def differences(a, b, path="", limit=50):
    out = []
    if isinstance(a, dict) and isinstance(b, dict):
        for k in sorted(set(a) | set(b)):
            out += differences(a.get(k), b.get(k), f"{path}/{k}", limit)
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            out += differences(x, y, f"{path}[{i}]", limit)
    elif a != b:
        out.append({"path": path or "/", "E1-final": a, "relance": b})
    return out[:limit]


def main():
    head = phase0.git("rev-parse", "HEAD")
    dirty = bool(phase0.git("status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated"))
    reason = sys.argv[1] if len(sys.argv) > 1 else "KnowledgeUnit.content [1..*] -> [0..*] (section 5.4.4, D2-6)"
    known = dict(LAUNCHERS) | OTHERS
    launchers = [(name, known[name]) for name in sys.argv[2:]] if len(sys.argv) > 2 else LAUNCHERS
    day = datetime.date.today().isoformat()
    target = ROOT / "results" / "E2" / "relances-E1" / day
    suffix = ord("b")
    while target.exists():
        target = ROOT / "results" / "E2" / "relances-E1" / f"{day}-{chr(suffix)}"
        suffix += 1
    work = pathlib.Path(tempfile.mkdtemp(prefix="e2-relance-"))
    tree = work / "wt"
    report = {"commit": head, "workingTreeModifiedAtLaunch": dirty, "reference": phase0.TAG, "launchers": []}
    try:
        r = phase0.run(["git", "worktree", "add", "--detach", str(tree), head], ROOT)
        if r.returncode != 0:
            sys.exit(r.stderr)
        project = tree / "CWM_EMF-master"
        report["ouladFilesCopied"] = phase0.copy_oulad(project)
        build = phase0.run([phase0.MVN, "-B", "-o", "-q", "verify"], project, shell=os.name == "nt")
        report["buildExitCode"] = build.returncode
        report["buildTail"] = (build.stdout + build.stderr).strip().splitlines()[-15:]
        if build.returncode != 0:
            raise SystemExit("échec du build dans le worktree")
        phase0.run([phase0.MVN, "-B", "-o", "-q", "dependency:build-classpath", "-Dmdep.outputFile=" + str(work / "cp.txt")],
                   project / "modules" / "experiments", shell=os.name == "nt")
        classpath = [str(project / "modules" / "experiments" / "target" / "classes")]
        for e in (work / "cp.txt").read_text(encoding="utf-8").split(os.pathsep):
            p = pathlib.PurePath(e)
            if "mg" in p.parts and "univfianar" in p.parts and p.name.startswith("cwmk-"):
                classpath.append(str(project / "modules" / p.parent.parent.name.removeprefix("cwmk-") / "target" / "classes"))
            else:
                classpath.append(e)
        java = pathlib.Path(os.environ.get("JAVA_HOME", "")) / "bin" / "java"
        target.mkdir(parents=True)
        for launcher, files in launchers:
            launch = phase0.run([str(java) if java.parent.exists() else "java", "-cp", os.pathsep.join(classpath),
                                 PKG + launcher, str(project)], project)
            entry = {"launcher": launcher, "exitCode": launch.returncode,
                     "tail": (launch.stdout + launch.stderr).strip().splitlines()[-3:], "files": []}
            for name in files:
                produced = project / "results" / name
                shutil.copy2(produced, target / name)
                f = {"file": name}
                if name.endswith(".json"):
                    before = json.loads(phase0.run(["git", "show", f"{phase0.TAG}:./results/{name}"], ROOT).stdout)
                    after = json.loads(produced.read_text(encoding="utf-8"))
                    f["producedCommit"] = after["metadata"].get("gitCommit")
                    f["producedWorkingTreeModified"] = after["metadata"].get("gitWorkingTreeModified")
                    diff = differences(phase0.strip_metadata(before), phase0.strip_metadata(after))
                    f["identicalOutsideMetadata"] = not diff
                    f["differences"] = diff
                else:
                    before = phase0.run(["git", "show", f"{phase0.TAG}:./results/{name}"], ROOT).stdout
                    f["identical"] = before.replace("\r\n", "\n") == produced.read_text(encoding="utf-8").replace("\r\n", "\n")
                entry["files"].append(f)
            report["launchers"].append(entry)
        # Le code régénéré par E1.8 dans le worktree doit être celui du commit (aucune modification hors results/).
        report["worktreeStatusAfterRuns"] = phase0.git("status", "--porcelain", "--", ".", ":(exclude)results",
                                                       cwd=project).splitlines()
    finally:
        phase0.run(["git", "worktree", "remove", "--force", str(tree)], ROOT)
        shutil.rmtree(work, ignore_errors=True)

    out = {"metadata": {"experiment": "E2.1/relance-E1",
                        "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
                        "gitCommit": head, "gitWorkingTreeModified": dirty,
                        "reason": reason},
           **report}
    (target / "comparaison.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    for e in report["launchers"]:
        same = [f.get("identicalOutsideMetadata", f.get("identical")) for f in e["files"]]
        print(f"[E2.1 relance] {e['launcher']} : code {e['exitCode']}, fichiers identiques à E1-final : {same}")


if __name__ == "__main__":
    main()
