"""Lot H2-B, B3 (D5-63, §5.1 de docs/G2-criteres-H2B.md) : fond de s6 et retraits en cascade, lus dans les référentiels conservés.

Pour chaque référentiel des couples <campagne>:<condition> donnés : par cycle, le fond déclaré par les objets de s6 produits à ce cycle
(valeur étiquetée reinjection:background de leur provenance), et les cascades possibles, rétrogradations d'un objet confirmé de s6 au
cycle où un objet confirmé de son fond est retiré. La cascade n'a pas de marque propre : c'est une borne haute. Contrôle : chaque décision
« dec-<objet>@<cycle> » renvoie à l'objet <objet>. Lecture seule : empreinte SHA-256 de chaque fichier avant et après.

Usage : python -I scripts/g2_h2b_fonds.py <racine> <sortie.json> <campagne>:<condition> [...], par exemple
        python -I scripts/g2_h2b_fonds.py . results/G2/E2G2v2-H2B-fonds.json E2G2v2:C2 E2G2v2-H2B:sansVar
Python standard.
"""
import collections
import datetime
import gzip
import hashlib
import json
import os
import pathlib
import subprocess
import sys
import xml.etree.ElementTree as ET

BASE = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2"


def sha(p):
    h = hashlib.sha256()
    with p.open("rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def read(stream):
    """Objets (rang, nom, cycle de provenance, fond) et décisions (nom, renvoi, cycle, statut, motif) d'un XMI."""
    names, provenance, fond, decisions = {}, {}, {}, []
    depth, idx = 0, -1
    for ev, el in ET.iterparse(stream, events=("start", "end")):
        if ev == "start":
            depth += 1
            if depth == 2:
                idx += 1
            continue
        depth -= 1
        if depth != 1:
            continue
        tag = el.tag.rsplit("}", 1)[-1]
        if tag == "AcquiredKnowledge":
            name = el.get("name")
            names[idx] = name
            for child in el.iter():
                if child.tag.rsplit("}", 1)[-1] == "provenance" and child.get("cycle") is not None:
                    provenance[name] = int(child.get("cycle"))
                if child.get("tag") == "reinjection:background":
                    fond[name] = [x for x in (child.get("value") or "").split() if x]
        elif tag == "ReinjectionDecision":
            decisions.append((el.get("name"), el.get("knowledge"), int(el.get("cycle")), el.get("status") or "tentative",
                              el.get("reason")))
        el.clear()
    return names, provenance, fond, decisions


def analyse(names, provenance, fond, decisions):
    hist = collections.defaultdict(list)
    bad = 0
    for dname, ref, cyc, status, reason in decisions:
        obj = names.get(int(ref.lstrip("/")))
        if obj is None or dname != f"dec-{obj}@{cyc}":
            bad += 1
            continue
        hist[obj].append((cyc, status, reason))
    if bad:
        raise SystemExit(f"{bad} décisions qui ne renvoient pas à leur objet")
    for h in hist.values():
        h.sort()

    def status_at(o, t):
        s = None
        for c, st, _ in hist.get(o, []):
            if c <= t:
                s = st
        return s

    def retired_at(o, t):
        return any(c == t and st != "confirmed" for c, st, _ in hist.get(o, [])) and status_at(o, t - 1) == "confirmed"

    per_cycle = collections.defaultdict(lambda: {"fondS6": set(), "objetsS6": 0, "cascades": 0})
    for o, t in provenance.items():
        if o.startswith("s6"):
            per_cycle[t]["objetsS6"] += 1
            per_cycle[t]["fondS6"].update(fond.get(o, []))
    for o, h in hist.items():
        if not o.startswith("s6"):
            continue
        for c, st, reason in h:
            if st == "tentative" and reason == "demoted" and status_at(o, c - 1) == "confirmed" and any(
                    retired_at(k, c) for k in fond.get(o, [])):
                per_cycle[c]["cascades"] += 1
    return {str(t): {"fondS6": sorted(v["fondS6"]), "objetsS6": v["objetsS6"], "cascades": v["cascades"]}
            for t, v in sorted(per_cycle.items())}


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    root = pathlib.Path(argv[1]).resolve()
    target = root / argv[2]
    commit = subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip()
    # État de l'arbre au sens des runs (RunMetadata) : les sorties de results/ en attente de commit ne comptent pas (D5-63, gel).
    dirty = bool(subprocess.run(["git", "-C", str(root), "status", "--porcelain", "--", ".", ":(exclude)results",
                                 ":(exclude)models/generated"], capture_output=True, text=True).stdout.strip())
    out = {"metadata": {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": commit,
                        "arbreModifie": dirty, "python": sys.version.split()[0], "ecart": "D5-63"}, "executions": {}}
    for pair in argv[3:]:
        campaign, condition = pair.split(":")
        for p in sorted((BASE / f"runs-{campaign}-{condition}").glob("*.xmi.gz")):
            before = sha(p)
            with gzip.open(p, "rb") as f:
                cycles = analyse(*read(f))
            if sha(p) != before:
                raise SystemExit(f"{p} : empreinte changée pendant la lecture")
            key = f"{campaign}/{condition}/{p.name[:-len('.xmi.gz')]}"
            out["executions"][key] = {"referentiel": str(p), "sha256Compresse": before, "cycles": cycles}
            total = sum(len(c["fondS6"]) for c in cycles.values())
            print(f"{key} : fond de s6 sur {sum(1 for c in cycles.values() if c['fondS6'])} cycles ({total} renvois), "
                  f"{sum(c['cascades'] for c in cycles.values())} cascades possibles")
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(target)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
