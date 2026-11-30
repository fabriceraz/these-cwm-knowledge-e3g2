"""Contrôle avant audit du second essai à blanc d'E3G2, et liste pour E4Audit.

Usage : python -I scripts/g2_controle_blanc2.py <results/G2/E3G2-blanc> <liste.txt> <contrôle.json>

Verrouillé sur %LOCALAPPDATA%/cwmk-g2/runs-E3G2-blanc-{AA, M1, M3, M4}, sans suffixe de commit ; un chemin qui contient
« be5ad3d » ou « arbre-modifie » est refusé. Pour chaque référentiel, le JSON de son run (<results>/<méthode>/<nom>.json) doit
porter metadata.gitCommit ff49188…, metadata.gitWorkingTreeModified false, et une empreinte referentielSha256 égale au SHA-256
du XMI décompressé. La liste n'est écrite que si les 8 référentiels passent ; sinon, code de sortie 2 et liste vide.
"""
import glob
import gzip
import hashlib
import json
import os
import sys

COMMIT = "ff49188"
METHODS = ("AA", "M1", "M3", "M4")
FORBIDDEN = ("be5ad3d", "arbre-modifie")


def sha256_xmi(path):
    h = hashlib.sha256()
    with (gzip.open(path, "rb") if path.endswith(".gz") else open(path, "rb")) as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def find(d, key):
    """Valeurs de la clé `key` à toute profondeur du JSON."""
    out = []
    if isinstance(d, dict):
        for k, v in d.items():
            if k == key:
                out.append(v)
            out += find(v, key)
    elif isinstance(d, list):
        for v in d:
            out += find(v, key)
    return out


def check(xmi, run_json):
    """Écarts d'un référentiel à son JSON de run (liste vide : contrôle passé)."""
    problems = []
    if any(s in xmi for s in FORBIDDEN):
        return [f"chemin refusé : {xmi}"]
    if not os.path.isfile(run_json):
        return [f"JSON du run absent : {run_json}"]
    d = json.load(open(run_json, encoding="utf-8"))
    meta = d.get("metadata", {})
    if not str(meta.get("gitCommit", "")).startswith(COMMIT):
        problems.append(f"gitCommit {meta.get('gitCommit')}")
    if meta.get("gitWorkingTreeModified") is not False:
        problems.append(f"gitWorkingTreeModified {meta.get('gitWorkingTreeModified')}")
    recorded = set(find(d, "referentielSha256"))
    actual = sha256_xmi(xmi)
    if len(recorded) != 1:
        problems.append(f"referentielSha256 : {len(recorded)} valeur(s) {sorted(recorded)}")
    elif actual not in recorded:
        problems.append(f"referentielSha256 {next(iter(recorded))} différent du XMI décompressé {actual}")
    return problems, actual


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    results, out_list, out_report = sys.argv[1], sys.argv[2], sys.argv[3]
    base = os.path.join(os.environ["LOCALAPPDATA"], "cwmk-g2")
    rows, ok = [], []
    for m in METHODS:
        d = os.path.join(base, "runs-E3G2-blanc-" + m)
        found = sorted(glob.glob(os.path.join(d, "*.xmi.gz"))) if os.path.isdir(d) else []
        if not found:
            rows.append({"methode": m, "referentiel": None, "ecarts": [f"aucun référentiel dans {d}"]})
        for x in found:
            name = os.path.basename(x)[: -len(".xmi.gz")]
            r = check(x, os.path.join(results, m, name + ".json"))
            problems, sha = (r, None) if isinstance(r, list) else r
            rows.append({"methode": m, "referentiel": x, "sha256": sha, "ecarts": problems})
            if not problems:
                ok.append(x)
            print(m, name, "OK" if not problems else problems)
    passed = len(ok) == 8 and all(not r["ecarts"] for r in rows)
    with open(out_report, "w", encoding="utf-8", newline="\n") as f:
        json.dump({"commitAttendu": COMMIT, "passes": len(ok), "attendus": 8, "verdict": passed, "referentiels": rows},
                  f, ensure_ascii=False, indent=1)
        f.write("\n")
    with open(out_list, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(os.path.normpath(x) for x in ok) + "\n" if passed else "")
    print(f"contrôle : {len(ok)} sur 8", "— liste écrite" if passed else "— ARRÊT, liste vide")
    sys.exit(0 if passed else 2)


if __name__ == "__main__":
    main()
