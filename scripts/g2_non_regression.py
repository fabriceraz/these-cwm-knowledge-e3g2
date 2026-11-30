"""Non-régression de la génération 2 (règle 26, D5-19) : un run rejoué après les corrections doit redonner, sans les nouveaux lots, les
décisions et les indicateurs du run de référence.

Compare (1) les décisions des deux référentiels XMI, objet par objet et cycle par cycle (statut, motif, niveau, qualité, stabilité), en
appliquant aux anciens référentiels les valeurs par défaut qu'EMF n'écrivait pas (tbox, tentative) ; (2) dans les sorties JSON, les
grandeurs de chaque cycle présentes dans la référence (les clés ajoutées depuis, comme Q6r, sont ignorées). Les durées sont ignorées.

Usage : python -I scripts/g2_non_regression.py <référence.json> <rejeu.json> <référence.xmi | -> <rejeu.xmi | ->
Sortie : un résumé sur la sortie standard ; code de retour 0 si identique, 1 sinon.
"""
import importlib.util
import pathlib
import json
import re
import sys

DECISION = re.compile(r'<reinjection:ReinjectionDecision name="dec-([^@"]+)@(\d+)"([^>]*)>')
IGNORED = re.compile(r"(?i)seconds|cpu|nanos|date|time|duree|commit|referentiel|sha|path|home|out|e37|disagree")


def _referentials():
    """scripts/g2_compresser.py, chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules. Ses lecteurs ouvrent
    un référentiel .xmi ou, à défaut, son .xmi.gz (compression vérifiée, décision de l'auteur du 08/11/2026)."""
    spec = importlib.util.spec_from_file_location("g2_compresser", pathlib.Path(__file__).resolve().with_name("g2_compresser.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _referentials()


def attr(a, name, default):
    m = re.search(name + r'="([^"]*)"', a)
    return m.group(1) if m else default


def decisions(path):
    text = REF.read_referential_text(path)
    out = {}
    for oid, cy, a in DECISION.findall(text):
        out[(oid, int(cy))] = (attr(a, "status", "tentative"), attr(a, "reason", "accepted"), attr(a, "entryLevel", "tbox"),
                               attr(a, "quality", ""), attr(a, "stability", ""))
    return out


def compare(ref, new, path, diffs):
    if isinstance(ref, dict):
        if not isinstance(new, dict):
            diffs.append(f"{path} : type")
            return
        for k, v in ref.items():
            if IGNORED.search(k):
                continue
            if k not in new:
                diffs.append(f"{path}/{k} : absent du rejeu")
            else:
                compare(v, new[k], f"{path}/{k}", diffs)
    elif isinstance(ref, list):
        if not isinstance(new, list) or len(ref) != len(new):
            diffs.append(f"{path} : longueur {len(ref)} contre {len(new) if isinstance(new, list) else '?'}")
            return
        for i, (a, b) in enumerate(zip(ref, new)):
            compare(a, b, f"{path}[{i}]", diffs)
    elif isinstance(ref, float) and isinstance(new, (int, float)):
        if abs(ref - new) > 1e-9 * max(1.0, abs(ref)):
            diffs.append(f"{path} : {ref} contre {new}")
    elif ref != new:
        diffs.append(f"{path} : {ref!r} contre {new!r}")


def main():
    sys.stdout.reconfigure(encoding="utf-8")  # python -I ignore PYTHONIOENCODING
    ref_json, new_json, ref_xmi, new_xmi = sys.argv[1:5]
    with open(ref_json, encoding="utf-8") as f:
        ref = json.load(f)
    with open(new_json, encoding="utf-8") as f:
        new = json.load(f)
    diffs = []
    compare(ref.get("cycles"), new.get("cycles"), "cycles", diffs)
    compare(ref.get("summary"), new.get("summary"), "summary", diffs)
    print(f"JSON : {len(diffs)} écart(s)")
    for d in diffs[:20]:
        print("  ", d)
    ok = not diffs
    if ref_xmi != "-" and new_xmi != "-":
        a, b = decisions(ref_xmi), decisions(new_xmi)
        only_a = sorted(set(a) - set(b))
        only_b = sorted(set(b) - set(a))
        changed = sorted(k for k in set(a) & set(b) if a[k] != b[k])
        print(f"XMI : {len(a)} décisions de référence, {len(b)} rejouées ; {len(only_a)} absentes, {len(only_b)} en plus, {len(changed)} différentes")
        for k in (only_a + only_b + changed)[:20]:
            print("  ", k, a.get(k), "->", b.get(k))
        ok = ok and not (only_a or only_b or changed)
    print("identique" if ok else "DIFFÉRENT")
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
