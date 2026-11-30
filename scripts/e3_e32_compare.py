"""E3.2 : comparaison du contrôleur Java (results/E3/E3.2-controleur.json, lanceur E32Simulator) avec le simulateur de
référence de la section 6.6 (spec/simulateur-reference/simuler.py).

Usage (depuis la racine de CWM_EMF-master) : python -I scripts/e3_e32_compare.py

Le simulateur est exécuté sur une copie, dans un dossier temporaire (il écrit ses sorties à côté de lui-même : la copie
évite d'écrire dans spec/). Son journal (generated/journal.txt) donne, par cycle, S_t, A_t, δ_t, γ_t, les admissibles,
S_{t+1}, la politique, d_t, e_t, la règle et le coût ; puis les estimations (U, indice, cohérence, admissibilité) par
stratégie. Les décisions (S_t, A_t, γ_t, position, règle, S_{t+1}, admissibles, δ_t) doivent être identiques ; les
valeurs réelles sont comparées à 1e-12 près.
Sortie : results/E3/E3.2-simulateur.json (et le journal du simulateur, results/E3/E3.2-simulateur-journal.txt).
"""
import ast
import datetime
import json
import math
import pathlib
import shutil
import subprocess
import sys
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
SIM = ROOT / "spec" / "simulateur-reference" / "simuler.py"
E3 = ROOT / "results" / "E3"
DECISIONS = ["S", "A", "delta", "gamma", "adm", "Snext", "pol", "regle"]
TOL = 1e-12


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def close(a, b):
    if a is None or b is None:
        return a is None and b is None
    if isinstance(a, float) and math.isinf(a):
        return b is None or (isinstance(b, float) and math.isinf(b))
    return abs(float(a) - float(b)) <= TOL


def main():
    with tempfile.TemporaryDirectory() as tmp:
        copy = pathlib.Path(tmp) / "simuler.py"
        shutil.copy(SIM, copy)
        subprocess.run([sys.executable, "-I", str(copy)], check=True, cwd=tmp)
        journal = (pathlib.Path(tmp) / "generated" / "journal.txt").read_text(encoding="utf-8")
    (E3 / "E3.2-simulateur-journal.txt").write_text(journal, encoding="utf-8")
    rows = [ast.literal_eval(line) for line in journal.splitlines() if line.strip()]
    sim_cycles = [r for r in rows if "S" in r]
    sim_indices = [r for r in rows if "ind" in r]
    java = json.loads((E3 / "E3.2-controleur.json").read_text(encoding="utf-8"))
    jc = {c["t"]: c for c in java["cycles"]}

    per_cycle = []
    diffs = []
    for s in sim_cycles:
        t = s["t"]
        j = jc.get(t)
        mism = []
        for k in DECISIONS:
            a, b = s[k], j[k]
            same = close(a, b) if isinstance(a, float) else a == b
            if not same:
                mism.append({"champ": k, "simulateur": a, "controleur": b})
        for k in ("d", "e", "cout"):
            if not close(s[k], j[k]):
                mism.append({"champ": k, "simulateur": s[k], "controleur": j[k]})
        per_cycle.append({"t": t, "identique": not mism, "ecarts": mism})
        diffs += [dict(m, t=t) for m in mism]
    index_diffs = []
    for r in sim_indices:
        sc = jc[r["t"]]["scores"][r["s"]]
        for k_sim, k_java in (("U", "U"), ("ind", "ind"), ("coh", "coh")):
            if not close(r[k_sim], sc[k_java]):
                index_diffs.append({"t": r["t"], "s": r["s"], "champ": k_sim, "simulateur": r[k_sim],
                                    "controleur": sc[k_java]})
        if bool(r["adm"]) != sc["adm"]:
            index_diffs.append({"t": r["t"], "s": r["s"], "champ": "adm", "simulateur": r["adm"], "controleur": sc["adm"]})

    identical = not diffs and not index_diffs and len(sim_cycles) == len(jc) == 10
    out = {
        "metadata": {
            "experiment": "E3.2/simulateur",
            "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"),
            "gitCommit": git("rev-parse", "HEAD"),
            "gitWorkingTreeModified": bool(git("status", "--porcelain", "--", ".", ":(exclude)results")),
            "simulateur": "spec/simulateur-reference/simuler.py (exécuté sur une copie temporaire)",
            "controleur": "results/E3/E3.2-controleur.json",
            "controleurCommit": java["metadata"].get("gitCommit"),
            "python": sys.version.split()[0],
            "tolerance": TOL,
        },
        "cycles": len(sim_cycles),
        "champsCompares": DECISIONS + ["d", "e", "cout", "U", "ind", "coh", "adm (par stratégie)"],
        "parCycle": per_cycle,
        "ecartsDecisions": diffs,
        "ecartsEstimations": index_diffs,
        "verdict": {"criterion": "section 6.6 : décisions identiques au simulateur sur les 10 cycles",
                    "value": "conforme" if identical else "en écart"},
    }
    (E3 / "E3.2-simulateur.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[E3.2] {len(sim_cycles)} cycles ; écarts de décision : {len(diffs)} ; écarts d'estimation : "
          f"{len(index_diffs)} ; verdict {out['verdict']['value']}")


if __name__ == "__main__":
    main()
