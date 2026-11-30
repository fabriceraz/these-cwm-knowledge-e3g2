"""Phase 0 d'E2, point 2 : vérifie que l'étiquette E1-final se reconstruit et redonne un résultat d'E1.

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e2_phase0_reconstruction.py

L'étiquette est extraite dans un worktree Git temporaire, hors du dépôt ; le build (`mvn -o verify`,
tests compris) et le lanceur E1.1 s'y exécutent, sans rien installer dans le dépôt Maven local (les
modules du projet sont pris dans les target/classes du worktree). Le résultat produit est comparé,
hors métadonnées, à celui qui est versionné sous l'étiquette. Les résultats d'E1 du dépôt ne sont pas
touchés (règle 8). Les CSV d'OULAD, ignorés par Git, sont copiés dans le worktree après contrôle
de leurs empreintes (data/oulad/SHA256SUMS). Sortie : results/E2/phase0-reconstruction-E1.json.
"""
import datetime
import hashlib
import json
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
TAG = "E1-final"
LAUNCHER = "mg.univfianar.these.cwmk.experiments.E11Conservativity"
RESULT = "results/E1.1-conservativite.json"
MVN = os.environ.get("MVN", "mvn")


def run(cmd, cwd, **kw):
    return subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, encoding="utf-8", errors="replace", **kw)


def git(*args, cwd=ROOT):
    return run(["git", *args], cwd).stdout.strip()


def strip_metadata(doc):
    return {k: v for k, v in doc.items() if k != "metadata"}


def differences(a, b, path=""):
    """Chemins où deux documents JSON diffèrent (au plus 20)."""
    out = []
    if isinstance(a, dict) and isinstance(b, dict):
        for k in sorted(set(a) | set(b)):
            out += differences(a.get(k), b.get(k), f"{path}/{k}")
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            out += differences(x, y, f"{path}[{i}]")
    elif a != b:
        out.append(path or "/")
    return out[:20]


def copy_oulad(project):
    """Les CSV d'OULAD sont ignorés par Git : copiés dans le worktree après contrôle de data/oulad/SHA256SUMS."""
    src = ROOT / "data" / "oulad"
    copied = []
    for line in (src / "SHA256SUMS").read_text(encoding="utf-8").splitlines():
        digest, name = line.split(maxsplit=1)
        name = name.lstrip("*")
        if hashlib.sha256((src / name).read_bytes()).hexdigest() != digest:
            sys.exit(f"empreinte incorrecte : data/oulad/{name}")
        target = project / "data" / "oulad" / name
        if not target.exists():
            shutil.copy2(src / name, target)
            copied.append(name)
    return copied


def main():
    tag_commit = git("rev-list", "-n", "1", TAG)
    if not tag_commit:
        sys.exit(f"étiquette {TAG} introuvable")
    work = pathlib.Path(tempfile.mkdtemp(prefix="e1final-"))
    tree = work / "wt"
    report = {"tag": TAG, "tagCommit": tag_commit, "launcher": LAUNCHER, "result": RESULT}
    try:
        r = run(["git", "worktree", "add", "--detach", str(tree), TAG], ROOT)
        if r.returncode != 0:
            sys.exit(r.stderr)
        project = tree / "CWM_EMF-master"
        expected = json.loads((project / RESULT).read_text(encoding="utf-8"))
        report["ouladFilesCopied"] = copy_oulad(project)

        build = run([MVN, "-B", "-o", "-q", "verify"], project, shell=os.name == "nt")
        report["buildExitCode"] = build.returncode
        report["buildTail"] = (build.stdout + build.stderr).strip().splitlines()[-15:]
        if build.returncode == 0:
            cp = run([MVN, "-B", "-o", "-q", "dependency:build-classpath", "-Dmdep.outputFile=" + str(work / "cp.txt")],
                     project / "modules" / "experiments", shell=os.name == "nt")
            # Hors du worktree, pour que l'arbre extrait reste propre (gitWorkingTreeModified du résultat produit).
            entries = (work / "cp.txt").read_text(encoding="utf-8").split(os.pathsep)
            classpath = [str(project / "modules" / "experiments" / "target" / "classes")]
            for e in entries:
                p = pathlib.PurePath(e)
                # Modules du projet : classes du worktree, jamais les SNAPSHOT du dépôt Maven local.
                if "mg" in p.parts and "univfianar" in p.parts and p.name.startswith("cwmk-"):
                    module = p.parent.parent.name.removeprefix("cwmk-")
                    classpath.append(str(project / "modules" / module / "target" / "classes"))
                else:
                    classpath.append(e)
            java = pathlib.Path(os.environ.get("JAVA_HOME", "")) / "bin" / "java"
            launch = run([str(java) if java.parent.exists() else "java", "-cp", os.pathsep.join(classpath), LAUNCHER,
                          str(project)], project)
            report["launcherExitCode"] = launch.returncode
            report["launcherTail"] = (launch.stdout + launch.stderr).strip().splitlines()[-5:]
            produced = json.loads((project / RESULT).read_text(encoding="utf-8"))
            report["producedCommit"] = produced["metadata"].get("gitCommit")
            report["producedWorkingTreeModified"] = produced["metadata"].get("gitWorkingTreeModified")
            diff = differences(strip_metadata(expected), strip_metadata(produced))
            report["identicalOutsideMetadata"] = not diff
            report["differences"] = diff
    finally:
        run(["git", "worktree", "remove", "--force", str(tree)], ROOT)
        shutil.rmtree(work, ignore_errors=True)

    out = {
        "metadata": {
            "experiment": "E2/phase-0/reconstruction-E1",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results",
                                               ":(exclude)models/generated")),
        },
        **report,
    }
    target = ROOT / "results" / "E2" / "phase0-reconstruction-E1.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[E2 phase 0] {TAG} ({tag_commit[:7]}) : build {report.get('buildExitCode')}, "
          f"lanceur {report.get('launcherExitCode')}, identique hors métadonnées : {report.get('identicalOutsideMetadata')}")


if __name__ == "__main__":
    main()
