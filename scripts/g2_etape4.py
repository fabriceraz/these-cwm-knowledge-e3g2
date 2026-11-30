"""G2.4 : bilan de l'étape 4 de docs/generation2-plan.md, à partir des deux runs de contrôle.

Usage (depuis la racine) : python -I scripts/g2_etape4.py
Non-régression : S2-M4-g0 sans lot, référentiel comparé à celui d'E3. Essai : S0-M4-g0 sur les cycles 1 à 8 (2013), tous les lots, valeurs
provisoires de config/g2.json. L'essai n'est pas un résultat : il montre que les mécanismes s'exécutent et mesure leur coût.
Sortie : results/G2/G2.4.json.
"""
import collections
import datetime
import hashlib
import json
import os
import pathlib
import re
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCAL = pathlib.Path(os.environ["LOCALAPPDATA"])


def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()


def main():
    new, old = LOCAL / "cwmk-g2/runs-nr/S2-M4-g0.xmi", LOCAL / "cwmk-e3/runs/S2-M4-g0.xmi"
    xmi = (LOCAL / "cwmk-g2/runs-essai/S0-M4-g0.xmi").read_text(encoding="utf-8")
    d = json.loads((ROOT / "results/G2/essai/S0-M4-g0.json").read_text(encoding="utf-8"))
    cycles = d["cycles"]
    out = {
        "experience": "G2.4", "date": datetime.datetime.now().isoformat(timespec="seconds"),
        "commit": subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip(),
        "nonRegression": {"run": "S2-M4-g0, sans lot", "identique": sha(new) == sha(old), "empreinte": sha(new)},
        "essai": {
            "run": "S0-M4-g0, cycles 1 à 8, lots C, O, Q, B, G, V, valeurs provisoires",
            "resume": d["summary"], "couts": d["costs"],
            "motifs": collections.Counter(re.findall(r' reason="(\w+)"', xmi)),
            "reinjectionSecondesParCycle": [round(c["e37"]["reinjectionSeconds"]) for c in cycles],
            "regles": [c.get("governance", {}).get("rule") for c in cycles],
            "d": [round(c["policyIndicators"]["d"], 3) for c in cycles],
            "validitesDifferees": len(re.findall(r'deferredValidity="', xmi)),
        },
    }
    (ROOT / "results/G2/G2.4.json").write_text(json.dumps(out, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps({"nonRegression": out["nonRegression"], "motifs": out["essai"]["motifs"]}, ensure_ascii=False))


if __name__ == "__main__":
    main()
