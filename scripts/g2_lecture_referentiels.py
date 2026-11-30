"""Lecture seule des référentiels conservés d'une condition (E2G2v2, C2 par défaut) pour la demande au paquet du 19/11/2026 :
composition des axiomes ajoutés à O^act (point 9-D11) et cycle de vie des règles (point 9-D10). Aucune JVM, aucun rejeu.

O^act est recalculé comme le prototype (ReinjectionService.active) : O^e réunie aux contenus des objets dont la dernière décision à un
cycle au plus t est confirmed (déf. 5.3), sans doublon ; les axiomes sont comparés par leur rendu de Manchester (Renderer de
g2_illustration_ch5.py). Contrôles, pour chaque exécution et chaque cycle : le nombre de confirmés égale size.confirmed de la sortie de
l'exécution ; |O^act| moins le nombre d'axiomes acquis distincts est le même à tous les cycles et à toutes les exécutions (|O^e|) ; aucun
axiome acquis n'a le rendu d'un axiome de l'ontologie experte. Sinon le lecteur s'arrête sans rien écrire.

Règles : objets à descripteur « regle:… » et objets nommés par la validation différée (validationRegles.evaluees) de la sortie de
l'exécution. Pour chacun : décisions, cycles où il est en vigueur (dernière décision confirmed), cycles où la validation différée l'évalue,
évaluations de validité du référentiel.

Usage : python -I scripts/g2_lecture_referentiels.py [--campagne E2G2v2] [--scenario S2] [--condition C2] [--racine-runs <dossier>]
        [--sorties-runs <dossier des sorties JSON>] [--sortie <dossier>] [--verrou <g2_verrou.py>] [--par <atelier>]
Écrit <sortie>/<campagne>-lecture-referentiels-<condition>.json et …-composition.csv (par défaut results/G2/).
"""
import csv
import datetime
import hashlib
import importlib.util
import io
import json
import os
import pathlib
import subprocess
import sys

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
_SPEC = importlib.util.spec_from_file_location("g2_illustration_ch5_lu", HERE / "g2_illustration_ch5.py")
ILL = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(ILL)

CYCLES = 16
EXPERT = "expert"
RULE_PREFIX = "regle:"


class ControlError(Exception):
    """Un contrôle de concordance avec la sortie de l'exécution a échoué : rien n'est écrit."""


def seeds_of(scenario):
    return range(10, 15) if scenario == "S2" else range(0, 5)


def decisions_by_unit(ref):
    out = {}
    for d in ref.of("ReinjectionDecision").values():
        a = d["attrib"]
        out.setdefault(a.get("knowledge"), []).append(
            {"cycle": int(a["cycle"]), "index": d["index"], "status": a.get("status", ILL.DECISION_DEFAULTS["status"]),
             "reason": a.get("reason", ILL.DECISION_DEFAULTS["reason"]),
             "quality": float(a["quality"]) if a.get("quality") is not None else None,
             "stability": int(a["stability"]) if a.get("stability") is not None else None})
    for rows in out.values():
        rows.sort(key=lambda r: (r["cycle"], r["index"]))
    return out


def status_at(rows, t):
    """Statut à la fin du cycle t : dernière décision à un cycle au plus t (ordre du référentiel au même cycle)."""
    last = None
    for r in rows or []:
        if r["cycle"] <= t:
            last = r
    return last["status"] if last else None


def expert_axioms(ref, rend):
    """Rendus des axiomes de l'ontologie experte ; les éléments qui ne sont pas des axiomes rendables sont comptés à part."""
    roots = [p for p, r in ref.roots.items() if r["kind"] == "Ontology" and r["attrib"].get("name") == EXPERT]
    if len(roots) != 1:
        raise ControlError(f"ontologie experte introuvable ou multiple : {roots}")
    rendered, skipped = set(), 0
    for path in ref.elements:
        if path.startswith(roots[0] + "/"):
            try:
                rendered.add(rend.axiom(path))
            except ValueError:
                skipped += 1
    return rendered, skipped


class Units:
    """Objets acquis : stratégie, cycle de production, famille (comme unit_info de l'illustration, sans rendre les contenus)."""

    def __init__(self, ref):
        self.descriptors = {d["attrib"].get("unit"): d["attrib"] for d in ref.of("StatisticalDescriptor").values()}
        self.rows = {}
        for path, u in ref.of("AcquiredKnowledge").items():
            prov = next((c for c in u.get("children", []) if c[0] == "provenance"), None)
            strategy = ref.get(prov[1].get("strategy")) if prov and prov[1].get("strategy") else None
            content = ILL.refs(u["attrib"].get("content"))
            kinds = {ref.get(c)["kind"] for c in content}
            if path in self.descriptors:
                family = "statistique"
            elif "reinjection:correspondence" in ILL.tags(u):
                family = "correspondance"
            elif kinds and kinds <= ILL.ABOX_AXIOMS:
                family = "assertion"
            else:
                family = "logique"
            self.rows[path] = {"id": u["attrib"].get("name"), "strategy": strategy["attrib"].get("name") if strategy else None,
                               "cycle": int(prov[1]["cycle"]) if prov and prov[1].get("cycle") else None, "family": family,
                               "content": content}


def composition(ref, rend, units, decisions, t, cache):
    """Axiomes acquis distincts de O^act à la fin du cycle t, par sorte d'axiome, classe (assertions), famille et stratégie."""
    confirmed = [p for p in units.rows if status_at(decisions.get(p), t) == "confirmed"]
    owners = {}
    for p in confirmed:
        for c in units.rows[p]["content"]:
            if c not in cache:
                el = ref.get(c)
                kind = el["kind"]
                cache[c] = (rend.axiom(c), kind, rend.cls(el["attrib"]["type"]) if kind == "ClassAssertion" else None)
            owners.setdefault(cache[c][0], [cache[c], set()])[1].add(p)
    by_kind, by_class, by_family, by_strategy = {}, {}, {}, {}

    def add(d, k):
        d[k] = d.get(k, 0) + 1

    for (text, kind, klass), who in owners.values():
        add(by_kind, kind)
        if klass is not None:
            add(by_class, klass)
        fams = sorted({units.rows[p]["family"] for p in who})
        strats = sorted({units.rows[p]["strategy"] or "?" for p in who})
        add(by_family, fams[0] if len(fams) == 1 else "+".join(fams))
        add(by_strategy, strats[0] if len(strats) == 1 else "+".join(strats))
    srt = lambda d: dict(sorted(d.items()))  # noqa: E731
    return {"confirmes": len(confirmed), "axiomesAcquis": len(owners), "parSorte": srt(by_kind), "assertionsParClasse": srt(by_class),
            "parFamille": srt(by_family), "parStrategie": srt(by_strategy)}, set(owners)


def rules(ref, units, decisions, run):
    evaluated = {}
    for i, cyc in enumerate(run["cycles"], start=1):
        for name in ((cyc.get("validationRegles") or {}).get("evaluees") or {}):
            evaluated.setdefault(name, []).append(i)
    validity = {}
    for e in ref.of("RuleValidityEvaluation").values():
        a = e["attrib"]
        validity.setdefault(a.get("knowledge"), []).append(
            {"cycle": int(a["cycle"]), "validite": float(a["validity"]) if a.get("validity") is not None else None,
             "couvertes": int(a["coveredCount"]) if a.get("coveredCount") is not None else None,
             "confirmeeDepuis": int(a["confirmedSince"]) if a.get("confirmedSince") is not None else None})
    by_name = {u["id"]: p for p, u in units.rows.items()}
    unknown = sorted(n for n in evaluated if n not in by_name)
    if unknown:
        raise ControlError(f"règles évaluées absentes du référentiel : {unknown}")
    paths = {p for p, d in units.descriptors.items() if (d.get("estimate") or "").startswith(RULE_PREFIX)} | {by_name[n] for n in evaluated}
    out = {}
    for p in sorted(paths, key=lambda q: units.rows[q]["id"]):
        u = units.rows[p]
        rows = decisions.get(p, [])
        out[u["id"]] = {"strategie": u["strategy"], "cycleProduction": u["cycle"], "famille": u["family"],
                        "regle": (units.descriptors.get(p) or {}).get("estimate"),
                        "decisions": [{k: r[k] for k in ("cycle", "status", "reason", "quality", "stability")} for r in rows],
                        "enVigueur": [t for t in range(1, CYCLES + 1) if status_at(rows, t) == "confirmed"],
                        "evalueeParLaValidationDifferee": evaluated.get(u["id"], []),
                        "validite": sorted(validity.get(p, []), key=lambda v: v["cycle"])}
    return out


def read_run(xmi, run, name):
    ref = ILL.Referential(xmi)
    rend = ILL.Renderer(ref)
    units = Units(ref)
    decisions = decisions_by_unit(ref)
    expert, skipped = expert_axioms(ref, rend)
    cache, per_cycle, expert_sizes = {}, {}, set()
    for t in range(1, CYCLES + 1):
        comp, axioms = composition(ref, rend, units, decisions, t, cache)
        size = run["cycles"][t - 1]["size"]
        if comp["confirmes"] != size["confirmed"]:
            raise ControlError(f"{name}, cycle {t} : {comp['confirmes']} confirmés recalculés, {size['confirmed']} enregistrés")
        clash = axioms & expert
        if clash:
            raise ControlError(f"{name}, cycle {t} : axiomes acquis identiques à des axiomes experts : {sorted(clash)[:3]}")
        expert_sizes.add(size["activeAxioms"] - comp["axiomesAcquis"])
        comp["axiomesActifsEnregistres"] = size["activeAxioms"]
        per_cycle[str(t)] = comp
    if len(expert_sizes) != 1:
        raise ControlError(f"{name} : |O^act| moins les axiomes acquis varie selon le cycle : {sorted(expert_sizes)}")
    w = sorted({(c.get("configuration") or {}).get("policy", {}).get("w") for c in run["cycles"]} - {None})
    return {"cycles": per_cycle, "regles": rules(ref, units, decisions, run), "tailleOe": expert_sizes.pop(),
            "axiomesExpertsRendus": len(expert), "elementsExpertsNonRendus": skipped, "w": w}


def sha_file(path):
    return hashlib.sha256(pathlib.Path(path).read_bytes()).hexdigest()


def git(*args):
    return subprocess.run(["git", "-C", str(ROOT), *args], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout.strip()


def relative(path):
    try:
        return pathlib.Path(path).resolve().relative_to(ROOT).as_posix()
    except ValueError:
        return str(path)


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def csv_text(runs):
    kinds = sorted({k for r in runs.values() for c in r["cycles"].values() for k in c["parSorte"]})
    fams = sorted({k for r in runs.values() for c in r["cycles"].values() for k in c["parFamille"]})
    buf = io.StringIO()
    w = csv.writer(buf, lineterminator="\n")
    w.writerow(["execution", "cycle", "confirmes", "axiomesActifs", "axiomesAcquis"] + [f"sorte:{k}" for k in kinds]
               + [f"famille:{f}" for f in fams])
    for name, r in runs.items():
        for t, c in r["cycles"].items():
            w.writerow([name, t, c["confirmes"], c["axiomesActifsEnregistres"], c["axiomesAcquis"]]
                       + [c["parSorte"].get(k, 0) for k in kinds] + [c["parFamille"].get(f, 0) for f in fams])
    return buf.getvalue()


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    sys.stderr.reconfigure(encoding="utf-8")
    args = argv[1:]
    campaign, scenario, condition = option(args, "--campagne", "E2G2v2"), option(args, "--scenario", "S2"), option(args, "--condition", "C2")
    if not ILL.lock_allows(option(args, "--verrou", HERE / "g2_verrou.py"), option(args, "--par", "")):
        raise SystemExit("verrou : la machine doit être libre, ou tenue par l'atelier (--par) en créneau")
    runs_dir = pathlib.Path(option(args, "--racine-runs", pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "cwmk-g2"))
    out_dir = pathlib.Path(option(args, "--sortie", ROOT / "results" / "G2"))
    tree_dirty = bool(git("status", "--porcelain", "--", ".", ":(exclude)results"))
    runs_json = pathlib.Path(option(args, "--sorties-runs", ROOT / "results" / "G2" / campaign / condition))
    runs, sources = {}, []
    for g in seeds_of(scenario):
        name = f"{scenario}-M0-g{g}"
        run_path = runs_json / f"{name}.json"
        run = json.loads(run_path.read_text(encoding="utf-8"))
        xmi = runs_dir / f"runs-{campaign}-{condition}" / f"{name}.xmi"
        expected = run["metadata"]["configuration"]["referentielSha256"]
        before = ILL.sha256_of(xmi)
        if before != expected:
            raise SystemExit(f"empreinte de {xmi} ({before}) différente de celle de l'exécution ({expected})")
        try:
            runs[name] = read_run(xmi, run, name)
        except ControlError as e:
            raise SystemExit(f"contrôle en échec, rien n'est écrit : {e}")
        after = ILL.sha256_of(xmi)
        if after != before:
            raise SystemExit(f"référentiel modifié pendant la lecture : {xmi}")
        sources.append({"execution": name, "referentiel": str(xmi), "sha256Avant": before, "sha256Apres": after,
                        "sortieDeLExecution": relative(run_path), "sha256Sortie": sha_file(run_path)})
        print(f"[lecture] {name} : |O^e| = {runs[name]['tailleOe']}, {len(runs[name]['regles'])} règles ; contrôles verts")
    out = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": git("rev-parse", "--short", "HEAD"),
           "arbreHorsResultsModifie": tree_dirty, "python": sys.version.split()[0],
           "script": {"chemin": "scripts/g2_lecture_referentiels.py", "sha256": sha_file(__file__),
                      "lecteur": {"chemin": "scripts/g2_illustration_ch5.py", "sha256": sha_file(HERE / "g2_illustration_ch5.py")}},
           "demande": "Amélioration/demande-paquet-2026-11-19.md, points 9-D10 et 9-D11", "campagne": campaign, "scenario": scenario,
           "condition": condition, "sources": sources, "executions": runs}
    out_dir.mkdir(parents=True, exist_ok=True)
    stem = f"{campaign}-lecture-referentiels-{condition}"
    (out_dir / f"{stem}.json").write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    (out_dir / f"{stem}-composition.csv").write_text(csv_text(runs), encoding="utf-8", newline="\n")
    print(f"écrit {out_dir / (stem + '.json')} et {stem}-composition.csv")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
