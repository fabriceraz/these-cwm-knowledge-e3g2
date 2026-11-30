"""Q4v d'E3G2 (section 4 de docs/G2-criteres.md, révisée le 08/11/2026, D5-26) : volume valide pondéré par la borne de Wilson.

Q4v = Σ_{t=9}^{16} W(v_t / e_t, e_t) · e_t, où e_t est le nombre d'objets confirmés à la fin du cycle t et évaluables sur au moins une
des fenêtres t + 1 et t + 2 (règles, règles à exceptions, définitions, statistiques, structures ; ni prédictions, ni correspondances),
v_t le nombre de ceux qui sont valides sur chaque fenêtre évaluable (règle de Q4), W la borne basse de Wilson (z = 1,96, comme
strategies/Quality.java). Un cycle sans objet évaluable, ou absent de la sortie, compte 0.

(v_t, e_t) sont lus dans la sortie du run (Q4.perCycle), que E3Run calcule avec cette règle : objets de statut confirmed à la fin du
cycle t, assertions de prédiction écartées, correspondances non évaluées (ValidityEvaluator : null), horizon Q4horizon = 2, seuil de
validité du lot D (0,66), règle à exceptions jugée comme une règle (D5-24). Le script vérifie l'horizon, l'absence de prédictions et
de correspondances dans Q4.byKind, et la somme des e_t ; il échoue sinon. Les prédictions sont rapportées à part
(summary.Q4assertionsPrecision), hors Q4v.

Usage : python -I scripts/g2_q4v.py [--de 9] [--a 16] [--sortie <fichier.json>] <run.json> [<run.json> ...]
--de et --a ne servent qu'à l'essai à blanc sur 2013 (cycles 1 à 8, descriptif) ; Q4v d'E3G2 est défini sur 9 à 16.
"""
import argparse
import datetime
import hashlib
import json
import math
import pathlib
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
Z = 1.96
HORIZON = 2
KINDS = {"RULE", "RULE_EXCEPTIONS", "DEFINITION", "STATISTIC", "STRUCTURE"}


def wilson(p, n):
    """Borne basse de Wilson de p observée sur n cas ; 0 si n = 0 (formule de strategies/Quality.java)."""
    if n <= 0:
        return 0.0
    z2 = Z * Z
    centre = p + z2 / (2 * n)
    margin = Z * math.sqrt(p * (1 - p) / n + z2 / (4 * n * n))
    return max(0.0, min(1.0, (centre - margin) / (1 + z2 / n)))


def q4v(per_cycle, first=9, last=16):
    """per_cycle : {t: (v_t, e_t)}. Renvoie (Q4v, détail par cycle de first à last)."""
    total, detail = 0.0, []
    for t in range(first, last + 1):
        v, e = per_cycle.get(t, (0, 0))
        if not 0 <= v <= e:
            raise ValueError(f"cycle {t} : {v} valides pour {e} évalués")
        w = wilson(v / e, e) if e else 0.0
        total += w * e
        detail.append({"cycle": t, "valid": v, "evaluated": e, "wilson": w, "contribution": w * e})
    return total, detail


def from_run(run, first=9, last=16):
    """(v_t, e_t) d'une sortie d'E3Run, après contrôle de la règle de Q4 ; puis Q4v."""
    q4 = run["Q4"]
    if q4.get("horizon") != HORIZON:
        raise ValueError(f"horizon de Q4 {q4.get('horizon')}, attendu {HORIZON}")
    other = set(q4.get("byKind", {})) - KINDS
    if other:
        raise ValueError(f"sortes hors de Q4v dans Q4.byKind : {sorted(other)}")
    per_cycle = {int(t): (c["valid"], c["evaluated"]) for t, c in q4["perCycle"].items()}
    if sum(e for _, e in per_cycle.values()) != run["summary"]["Q4evaluated"]:
        raise ValueError("somme des e_t différente de summary.Q4evaluated")
    if sum(k["evaluated"] for k in q4.get("byKind", {}).values()) != run["summary"]["Q4evaluated"]:
        raise ValueError("somme de Q4.byKind différente de summary.Q4evaluated")
    cycles = len(run.get("cycles", per_cycle))
    if last > cycles:
        raise ValueError(f"le run a {cycles} cycles, Q4v demandé jusqu'au cycle {last}")
    return q4v(per_cycle, first, last)


def main():
    sys.stdout.reconfigure(encoding="utf-8")  # python -I ignore PYTHONIOENCODING
    sys.stderr.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser()
    ap.add_argument("runs", nargs="+")
    ap.add_argument("--de", type=int, default=9)
    ap.add_argument("--a", type=int, default=16)
    ap.add_argument("--sortie")
    args = ap.parse_args()
    rows = []
    for path in args.runs:
        run = json.loads(pathlib.Path(path).read_text(encoding="utf-8"))
        value, detail = from_run(run, args.de, args.a)
        m = run["metadata"]
        rows.append({"run": pathlib.Path(path).as_posix(), "sha256": hashlib.sha256(pathlib.Path(path).read_bytes()).hexdigest(),
                     "gitCommit": m.get("gitCommit"), "scenario": m.get("scenario"), "method": m.get("method"),
                     "dataSeed": m.get("dataSeed"), "replica": m.get("replica"), "Q4v": value,
                     "Q4assertionsPrecision": run["summary"].get("Q4assertionsPrecision"), "perCycle": detail})
        print(f"{path} : Q4v[{args.de}..{args.a}] = {value:.4f} ; (v_t, e_t) = "
              + " ".join(f"{d['cycle']}:{d['valid']}/{d['evaluated']}" for d in detail))
    if args.sortie:
        commit = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip()
        dirty = bool(subprocess.run(["git", "status", "--porcelain"], cwd=ROOT, capture_output=True, text=True).stdout.strip())
        out = {"metadata": {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "gitCommit": commit,
                            "gitWorkingTreeModified": dirty, "python": sys.version.split()[0], "script": "scripts/g2_q4v.py",
                            "definition": "section 4 de docs/G2-criteres.md (D5-26)", "cycles": [args.de, args.a], "z": Z,
                            "horizon": HORIZON},
               "runs": rows}
        pathlib.Path(args.sortie).write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
