"""Campagnes E3.3 (prompt 5, --plan e33) et E3.4 (prompt 6, --plan e34 : 22 variantes de M4 de
config/ablations-e3.json, scénarios S0, S2, S4, graines 0 à 4, 330 runs). E3.3 : M0, M1, M1-ind, M2, M3, M4 et F3 à F6 (oracle M5), scénarios S0 à S5, graines 0 à 9,
plus le témoin A/A (M1 et M4 sur S0, réplique 1). 620 runs. --plan reexec (prompt 7, D3-24) : les 20 runs principaux
M1 et M4 sur S0 (graines 0 à 9) dont le référentiel XMI avait été écrasé par celui de la réplique A/A, rejoués dans
results/E3/E3.6/reexec/runs pour reconstituer leur référentiel et vérifier la reproductibilité des sorties. --plan e37
(prompt 7) : M4 sur S0, S2, S4, graine 0, avec les appels au raisonneur et les durées par étape et par cycle (prop. 6.8),
dans results/E3/E3.7/runs. --plan e38a (prompt 7, D3-26) : M0 sur S0 à S5, graines 0 à 9, qui enregistre en plus les
critères, q̄ et la validité future des retenus de chaque stratégie (E3.8a), dans results/E3/E3.8a/runs.

Usage (depuis la racine d'un arbre propre, idéalement un worktree dédié) :
    JAVA_HOME=<jdk-21> MVN=<mvn> python -I scripts/e3_campagne.py [--workers 4] [--seeds 0-9] [--xmx 3g]

- Unités (scénario, graine) réparties entre les processus ; dans une unité, l'ordre des méthodes tourne avec la graine
  et le scénario (méthodes alternées au sein de chaque graine, docs/E3-protocole.md) ;
- reprise : un run dont la sortie results/E3/E3.3/runs/<S>-<M>-g<g>[-r1].json existe n'est pas rejoué ;
- S0 et S4 n'ont pas de graine de données : chaque processus a sa copie de leur base (propriété e3.dbSuffix) ;
- après le premier run d'une unité à données générées, les CSV du scénario sont supprimés (sauf le manifeste et les
  lignes refusées de S5) : la base suffit, et le jeu se régénère à l'identique depuis sa graine.
Journal par processus : results/E3/E3.3/journal-w<k>.txt.
"""
import argparse
import datetime
import json
import os
import pathlib
import shutil
import subprocess
import sys
import threading

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "results" / "E3" / "E3.3"
E34_VARIANTS = ["Acoh", "Aeta", "Awcoh", "Astab", "Acout", "Acapt", "Aregl", "Aobs", "Xi0", "Xi005", "Xi08", "VdL",
                "Vcib", "W1", "W2", "W3", "W4", "W5", "G1", "G2", "G3", "G4"]
SCENARIOS = ["S0", "S1", "S2", "S3", "S4", "S5"]
METHODS = ["M0", "M1", "M1ind", "M2", "M3", "M4", "F3", "F4", "F5", "F6"]
MVN = os.environ.get("MVN", "mvn")
LOCAL = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-e3"
REF_DIR = "runs"
EXTRA = []


def classpath():
    target = OUT / "cp.txt"
    subprocess.run([MVN, "-B", "-o", "-q", "dependency:build-classpath", "-Dmdep.outputFile=" + str(target)],
                   cwd=ROOT / "modules" / "experiments-e3", check=True, shell=os.name == "nt")
    entries = target.read_text(encoding="utf-8").split(os.pathsep)
    cp = [str(ROOT / "modules" / "experiments-e3" / "target" / "classes")]
    for e in entries:
        p = pathlib.PurePath(e)
        if "mg" in p.parts and "univfianar" in p.parts and p.name.startswith("cwmk-"):
            cp.append(str(ROOT / "modules" / p.parent.parent.name.removeprefix("cwmk-") / "target" / "classes"))
        else:
            cp.append(e)
    return os.pathsep.join(cp)


def units(seeds, plan="e33"):
    out = []
    if plan == "reexec":
        return [("S0", g, [("M1", 0), ("M4", 0)]) for g in seeds]
    if plan == "e38a":
        return [(s, g, [("M0", 0)]) for g in seeds for s in SCENARIOS]
    if plan == "e37":
        return [(s, g, [("M4", 0)]) for g in seeds for s in ("S0", "S2", "S4")]
    scenarios = SCENARIOS if plan == "e33" else ["S0", "S2", "S4"]
    methods = METHODS if plan == "e33" else E34_VARIANTS
    for g in seeds:
        for i, s in enumerate(scenarios):
            k = (g + i) % len(methods)
            runs = [(m, 0) for m in methods[k:] + methods[:k]]
            if s == "S0" and plan == "e33":
                runs += [("M1", 1), ("M4", 1)]
            out.append((s, g, runs))
    return out


def name(s, m, g, r):
    return f"{s}-{m}-g{g}" + (f"-r{r}" if r else "")


def worker(k, todo, cp, java, xmx, log):
    suffix = f"-w{k}"
    for s, g, runs in todo:
        for m, r in runs:
            target = OUT / "runs" / (name(s, m, g, r) + ".json")
            if target.exists():
                continue
            for base in ("S0-g0", "S4-g0"):
                copy = LOCAL / "h2" / (base + suffix)
                if s == base[:2] and not copy.exists() and (LOCAL / "h2" / base).exists():
                    shutil.copytree(LOCAL / "h2" / base, copy)
            t0 = datetime.datetime.now()
            cmd = [java, f"-Xmx{xmx}", f"-De3.scenario={s}", f"-De3.method={m}", f"-De3.seed={g}", f"-De3.replica={r}",
                   f"-De3.out={OUT.relative_to(ROOT).as_posix()}/runs", f"-De3.dbSuffix={suffix}", f"-De3.refDir={REF_DIR}", *EXTRA, "-cp", cp,
                   "mg.univfianar.these.cwmk.experiments.e3.E3Run", str(ROOT)]
            p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
            status = "ok" if p.returncode == 0 and target.exists() else f"ÉCHEC ({p.returncode})"
            with open(log, "a", encoding="utf-8") as f:
                f.write(f"{t0.isoformat(timespec='seconds')} {name(s, m, g, r)} {status} "
                        f"{(datetime.datetime.now() - t0).total_seconds():.0f} s\n")
                if status != "ok":
                    f.write("\n".join((p.stdout + p.stderr).splitlines()[-30:]) + "\n")
            # Données générées : la base suffit après le premier run de l'unité.
            data = LOCAL / "data" / f"{s}-g{g}"
            if status == "ok" and s not in ("S0", "S4") and data.exists():
                for x in data.iterdir():
                    if x.suffix == ".csv" and x.name != "studentAssessment-refusees.csv":
                        x.unlink()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--workers", type=int, default=4)
    ap.add_argument("--seeds", default="0-9")
    ap.add_argument("--xmx", default="3g")
    ap.add_argument("--plan", default="e33", choices=["e33", "e34", "reexec", "e37", "e38a"])
    a = ap.parse_args()
    global OUT, REF_DIR, EXTRA
    if a.plan == "e34":
        OUT = ROOT / "results" / "E3" / "E3.4"
    elif a.plan == "reexec":
        OUT = ROOT / "results" / "E3" / "E3.6" / "reexec"
    elif a.plan == "e37":
        OUT = ROOT / "results" / "E3" / "E3.7"
        REF_DIR = "runs-e37"
    elif a.plan == "e38a":
        OUT = ROOT / "results" / "E3" / "E3.8a"
        REF_DIR = "runs-e38a"
        EXTRA = ["-De3.e38a=true"]
    lo, hi = (int(x) for x in a.seeds.split("-"))
    (OUT / "runs").mkdir(parents=True, exist_ok=True)
    java = str(pathlib.Path(os.environ.get("JAVA_HOME", "")) / "bin" / "java")
    cp = classpath()
    all_units = units(range(lo, hi + 1), a.plan)
    # Répartition circulaire, graine par graine : les premières graines se terminent d'abord.
    parts = [all_units[k::a.workers] for k in range(a.workers)]
    meta = {"started": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip(),
            "plan": a.plan, "workers": a.workers, "seeds": [lo, hi], "runs": sum(len(u[2]) for u in all_units),
            "methods": METHODS if a.plan == "e33" else ["M1", "M4"] if a.plan == "reexec" else ["M4"] if a.plan == "e37"
            else ["M0"] if a.plan == "e38a" else E34_VARIANTS,
            "scenarios": SCENARIOS if a.plan == "e33" else ["S0"] if a.plan == "reexec" else SCENARIOS if a.plan == "e38a"
            else ["S0", "S2", "S4"],
            "aa": "M1 et M4 sur S0, réplique 1 (graine maîtresse + 500 000)" if a.plan == "e33" else None}
    (OUT / "campagne.json").write_text(json.dumps(meta, ensure_ascii=False, indent=2), encoding="utf-8")
    threads = [threading.Thread(target=worker, args=(k + 1, parts[k], cp, java, a.xmx, OUT / f"journal-w{k + 1}.txt"))
               for k in range(a.workers)]
    for t in threads:
        t.start()
    for t in threads:
        t.join()
    done = len(list((OUT / "runs").glob("*.json")))
    print(f"[{a.plan}] campagne terminée : {done}/{meta['runs']} runs")


if __name__ == "__main__":
    main()
