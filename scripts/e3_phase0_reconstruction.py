"""Phase 0 d'E3, point 1 : vérifie que l'étiquette E2-final se reconstruit et que le lanceur E2.6 redonne un
résultat identique hors métadonnées.

Usage (depuis la racine de CWM_EMF-master) : JAVA_HOME=<jdk-21> MVN=<mvn> python -I scripts/e3_phase0_reconstruction.py

Même méthode que scripts/e2_phase0_reconstruction.py (reconstruction d'E1-final) : l'étiquette est extraite dans un
worktree Git temporaire, hors du dépôt ; le build (`mvn -o verify`, tests compris) et le lanceur E2.6 s'y exécutent,
avec les classes du worktree. Le résultat produit est comparé, hors métadonnées et hors durées mesurées, à celui qui est versionné sous
l'étiquette. Les résultats d'E2 du dépôt ne sont pas touchés (règle 18). Les CSV d'OULAD, ignorés par Git, sont copiés
dans le worktree après contrôle de leurs empreintes. Sortie : results/E3/phase0-reconstruction-E2.json.
"""
import datetime
import hashlib
import json
import os
import re
import pathlib
import shutil
import subprocess
import sys
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
TAG = "E2-final"
# Commit rejoué (par défaut l'étiquette) ; E3_REF=HEAD rejoue E2.6 sur le code courant d'E3 (non-régression du code
# commun modifié par E3, règle 18), toujours comparé au résultat versionné sous l'étiquette.
REF = os.environ.get("E3_REF", TAG)
# Options de la JVM du lanceur (E3.1, G-obs : -Dcwmk.observingCycles=true) ; suffixe du fichier produit.
JAVA_OPTS = os.environ.get("E3_JAVA_OPTS", "").split()
SUFFIX = os.environ.get("E3_SUFFIX", "")
LAUNCHER = "mg.univfianar.these.cwmk.experiments.e2.E26Illustration"
RESULT = "results/E2/E2.6-illustration.json"
LAUNCHER_MODULE = "experiments-e2"
MVN = os.environ.get("MVN", "mvn")


def run(cmd, cwd, **kw):
    return subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, encoding="utf-8", errors="replace", **kw)


def git(*args, cwd=ROOT):
    return run(["git", *args], cwd).stdout.strip()


def strip_metadata(doc):
    return {k: v for k, v in doc.items() if k != "metadata"}


TIMING = re.compile(r"(Seconds|Ms)$")


def differences(a, b, path="", timings=False):
    """Chemins où deux documents JSON diffèrent (au plus 20). Sans {@code timings}, les durées mesurées (clés en
    « …Seconds » ou « …Ms », et leur contenu) sont ignorées : elles varient d'une exécution à l'autre."""
    out = []
    if isinstance(a, dict) and isinstance(b, dict):
        for k in sorted(set(a) | set(b)):
            if not timings and TIMING.search(k):
                continue
            out += differences(a.get(k), b.get(k), f"{path}/{k}", timings)
    elif isinstance(a, list) and isinstance(b, list) and len(a) == len(b):
        for i, (x, y) in enumerate(zip(a, b)):
            out += differences(x, y, f"{path}[{i}]", timings)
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
    ref_commit = git("rev-parse", REF)
    if not tag_commit:
        sys.exit(f"étiquette {TAG} introuvable")
    work = pathlib.Path(tempfile.mkdtemp(prefix="e2final-"))
    tree = work / "wt"
    report = {"tag": TAG, "tagCommit": tag_commit, "replayedRef": REF, "replayedCommit": ref_commit, "launcher": LAUNCHER,
              "result": RESULT}
    try:
        r = run(["git", "worktree", "add", "--detach", str(tree), ref_commit], ROOT)
        if r.returncode != 0:
            sys.exit(r.stderr)
        project = tree / "CWM_EMF-master"
        expected = json.loads(git("show", f"{tag_commit}:CWM_EMF-master/{RESULT}"))
        report["ouladFilesCopied"] = copy_oulad(project)

        build = run([MVN, "-B", "-o", "-q", "verify"], project, shell=os.name == "nt")
        report["buildExitCode"] = build.returncode
        report["buildTail"] = (build.stdout + build.stderr).strip().splitlines()[-15:]
        if build.returncode == 0:
            cp = run([MVN, "-B", "-o", "-q", "dependency:build-classpath", "-Dmdep.outputFile=" + str(work / "cp.txt")],
                     project / "modules" / LAUNCHER_MODULE, shell=os.name == "nt")
            # Hors du worktree, pour que l'arbre extrait reste propre (gitWorkingTreeModified du résultat produit).
            entries = (work / "cp.txt").read_text(encoding="utf-8").split(os.pathsep)
            classpath = [str(project / "modules" / LAUNCHER_MODULE / "target" / "classes")]
            for e in entries:
                p = pathlib.PurePath(e)
                # Modules du projet : classes du worktree, jamais les SNAPSHOT du dépôt Maven local.
                if "mg" in p.parts and "univfianar" in p.parts and p.name.startswith("cwmk-"):
                    module = p.parent.parent.name.removeprefix("cwmk-")
                    classpath.append(str(project / "modules" / module / "target" / "classes"))
                else:
                    classpath.append(e)
            java = pathlib.Path(os.environ.get("JAVA_HOME", "")) / "bin" / "java"
            launch = run([str(java) if java.parent.exists() else "java", *JAVA_OPTS, "-cp", os.pathsep.join(classpath), LAUNCHER,
                          str(project)], project)
            report["launcherExitCode"] = launch.returncode
            report["launcherTail"] = (launch.stdout + launch.stderr).strip().splitlines()[-5:]
            produced = json.loads((project / RESULT).read_text(encoding="utf-8"))
            report["producedCommit"] = produced["metadata"].get("gitCommit")
            report["producedWorkingTreeModified"] = produced["metadata"].get("gitWorkingTreeModified")
            diff = differences(strip_metadata(expected), strip_metadata(produced))
            report["identicalOutsideMetadataAndTimings"] = not diff
            report["differences"] = diff
            report["timingDifferences"] = differences(strip_metadata(expected), strip_metadata(produced), timings=True)
    finally:
        run(["git", "worktree", "remove", "--force", str(tree)], ROOT)
        shutil.rmtree(work, ignore_errors=True)

    out = {
        "metadata": {
            "experiment": "E3/phase-0/reconstruction-E2",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results",
                                               ":(exclude)models/generated")),
        },
        "javaOptions": JAVA_OPTS,
        **report,
    }
    suffix = ("" if REF == TAG else "-" + ref_commit[:7]) + SUFFIX
    target = ROOT / "results" / "E3" / f"phase0-reconstruction-E2{suffix}.json"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[E3 phase 0] {REF} ({ref_commit[:7]}) contre {TAG} : build {report.get('buildExitCode')}, "
          f"lanceur {report.get('launcherExitCode')}, identique hors métadonnées et durées : "
          f"{report.get('identicalOutsideMetadataAndTimings')}")


if __name__ == "__main__":
    main()
