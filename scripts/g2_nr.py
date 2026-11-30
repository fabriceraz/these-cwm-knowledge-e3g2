"""Non-régression croisée en une commande (porte P2 de la charte d'orchestration, docs/G2-orchestration.md : « décisions identiques sur
l'ensemble standard »).

Ensemble standard (cinq runs, ceux des non-régressions de D5-24 à D5-35) :
  e3     E3, S2-M4-g0, sans lot de la génération 2 (16 cycles, HermiT et Openllet)
  e2g2   C2 d'E2G2, S0-M0-g0, lots C, O, Q, B, Openllet limité à 30 s (16 cycles)
  c2     C2 d'E2G2v2 sur 2013, S0-M0-g0, lots C, O, Q, B, R, A, D, M, HermiT seul, ontologie v2
  c2v1   C2v1 d'E2G2v2 sur 2013, S0-M0-g0, lots C, O, Q, B, HermiT seul, ontologie v2
  m4     M4 sur 2013, S0-M4-g0, dix lots, HermiT seul, ontologie v2

Usage (depuis la racine du dépôt) :
  python -I scripts/g2_nr.py lister
  python -I scripts/g2_nr.py lancer <étiquette> --par <atelier> [--seul e3,c2] [--workers 3] [--verrou <g2_verrou.py>]
      (variables JAVA_HOME, et G2_CP : le classpath, ou le chemin d'un fichier qui le contient)
  python -I scripts/g2_nr.py comparer <référence> <rejeu> --par <atelier> [--seul e3,c2] [--sortie <fichier.json>] [--verrou <g2_verrou.py>]

Jeux. Un jeu se nomme par une étiquette (sorties %LOCALAPPDATA%/cwmk-g2/nr/<étiquette>/<run>/<nom>.json, référentiels
%LOCALAPPDATA%/cwmk-g2/runs-nr-<étiquette>-<run>/<nom>.xmi) ou, pour les non-régressions faites avant cet outil, par
« <dossier des sorties>|<préfixe des référentiels> », par exemple « …/scratchpad/nr11|runs-nr11 ».

Verrou (règle R4 de la charte : un Python qui charge des référentiels compte comme une JVM). L'état est lu par
« g2_verrou.py etat --json » (par défaut scripts/g2_verrou.py ; sinon --verrou). « lancer » exige que la machine soit tenue par
<atelier>, en créneau, pour au moins autant de JVM que --workers. « comparer » exige qu'elle soit libre, ou tenue par <atelier> en
créneau. Sans outil de verrou lisible, rien ne se lance.

« lancer » n'écrit que sous %LOCALAPPDATA%/cwmk-g2 (règle 21), refuse une étiquette déjà employée et compresse chaque référentiel contre
l'empreinte enregistrée par le run (g2_compresser.compress).

« comparer », run par run :
  - JSON : grandeurs des cycles et du résumé présentes dans la référence (règle de g2_non_regression.compare, durées ignorées) ;
  - décisions k@t : absentes, en plus ; écarts essentiels (statut, motif, niveau, qualité, politique désignée par son nom) ; autres
    écarts rapportés à part, comme dans la non-régression des traces (D5-32 à D5-35) : stabilité (par motif), verdicts ajoutés
    (absents de la référence) ou modifiés, nombre de candidats, nombre d'objets de la justification ;
  - référentiels : identiques à l'octet, ou lignes qui ne diffèrent que par l'ordre des valeurs d'un attribut multivalué, ou autres.
Statut d'un run : « identique » (aucun écart d'aucune sorte), « décisions identiques » (aucune décision absente, en plus ou différente
par un champ essentiel ; d'autres écarts), « DIFFÉRENT », « absent » (sortie ou référentiel manquant). Code de retour : 0 si aucun run
n'est « DIFFÉRENT » ni « absent », 1 sinon. Les référentiels sont lus en flux, sans les garder en mémoire. Lecture des décisions
enregistrées seulement : ni P_θ ni l'algorithme 2 ne sont rejoués (règle R6).
"""
import collections
import datetime
import importlib.util
import io
import itertools
import json
import os
import pathlib
import queue
import re
import shutil
import subprocess
import sys
import threading
import time
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
HERE = pathlib.Path(__file__).resolve().parent
SINGLE = ["-Doracle.single=true", "-Dg2.ontologie=v2"]
Y2013 = ["-De3.cycles=8", "-Dg2.lastCycle=8"]


def traces(lots):
    """Propriétés des runs des traces, dans l'ordre des lanceurs des non-régressions nr10 et nr11."""
    return ["-Dg2.traces=true", f"-Dg2.lots={lots}", "-Dg2.condition=C2"]


STANDARD = {
    "e3": {"scenario": "S2", "method": "M4", "props": [], "base": None, "nom": "S2-M4-g0"},
    "e2g2": {"scenario": "S0", "method": "M0", "props": ["-Doracle.openlletTimeoutMs=30000", *traces("C,O,Q,B")], "base": "S0",
             "nom": "S0-M0-g0"},
    "c2": {"scenario": "S0", "method": "M0", "props": SINGLE + traces("C,O,Q,B,R,A,D,M") + Y2013, "base": "S0", "nom": "S0-M0-g0"},
    "c2v1": {"scenario": "S0", "method": "M0", "props": SINGLE + traces("C,O,Q,B") + Y2013, "base": "S0", "nom": "S0-M0-g0"},
    "m4": {"scenario": "S0", "method": "M4", "props": SINGLE + traces("C,O,Q,B,G,V,R,A,D,M") + Y2013, "base": "S0", "nom": "S0-M4-g0"},
}
TESTS = ["testV1e", "testV1", "testV2", "testV3", "testV2e"]
DEFAULTS = {"status": "tentative", "reason": "accepted", "entryLevel": "tbox"}
CORE = ("status", "reason", "entryLevel", "quality", "policy")
ATTRIBUTE = re.compile(r'([\w:]+)="([^"]*)"')


def _module(name):
    """Module voisin chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules."""
    spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _module("g2_compresser")
NR = _module("g2_non_regression")


def work():
    return pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2"


def jeu(spec):
    """(dossier des sorties, préfixe des référentiels) d'un jeu nommé par une étiquette ou par « dossier|préfixe »."""
    if "|" in spec:
        folder, prefix = spec.split("|", 1)
        return pathlib.Path(folder), prefix
    return work() / "nr" / spec, f"runs-nr-{spec}"


# ---------------------------------------------------------------------------------------------------------------------- comparaison


def local(tag):
    return tag.split("}", 1)[-1]


def decisions(xmi):
    """Décisions d'un référentiel, lues en flux. Les objets racines sont numérotés dans l'ordre (fragments « /i » d'EMF) ; la politique
    d'une décision est désignée par son nom, et non par sa position, qui bouge si des objets racines s'ajoutent."""
    names, raw, depth, index = {}, {}, 0, 0
    with REF.open_referential(xmi) as f:
        for event, e in ET.iterparse(f, events=("start", "end")):
            if event == "start":
                depth += 1
                continue
            depth -= 1
            if depth != 1:  # seuls les objets racines (enfants de xmi:XMI) ; leurs enfants sont libérés avec eux
                continue
            a = e.attrib
            names[f"/{index}"] = a.get("name")
            index += 1
            if local(e.tag) == "ReinjectionDecision":
                d = {k: a.get(k, DEFAULTS.get(k)) for k in ("status", "reason", "entryLevel", "quality", "stability", "candidateCount")}
                d["policy"] = a.get("policy")
                for t in TESTS:
                    d[t] = a.get(t)
                d["justification"] = len(a.get("justification", "").split())
                raw[a["name"]] = d
            e.clear()
    for d in raw.values():
        d["policy"] = names.get(d["policy"], d["policy"])
    return raw


def compare_decisions(a, b):
    missing, extra = sorted(set(a) - set(b)), sorted(set(b) - set(a))
    core, stability = collections.Counter(), collections.Counter()
    added, changed, others = collections.Counter(), collections.Counter(), collections.Counter()
    examples = []
    for k in sorted(set(a) & set(b)):
        x, y = a[k], b[k]
        bad = [f for f in CORE if x[f] != y[f]]
        if bad:
            core.update(bad)
            if len(examples) < 10:
                examples.append({"decision": k, "reference": {f: x[f] for f in bad}, "rejeu": {f: y[f] for f in bad}})
        if x["stability"] != y["stability"]:
            stability[f"{x['reason']} {x['stability']}->{y['stability']}"] += 1
        for t in TESTS:
            if x[t] is None and y[t] is not None:
                added[t] += 1
            elif x[t] != y[t]:
                changed[t] += 1
        for f in ("candidateCount", "justification"):
            if x[f] != y[f]:
                others[f] += 1
    essential = not missing and not extra and not core
    return {"decisions": [len(a), len(b)], "nombreAbsentes": len(missing), "absentes": missing[:20], "nombreEnPlus": len(extra),
            "enPlus": extra[:20], "ecartsEssentiels": dict(core), "exemples": examples, "ecartsDeStabilite": dict(stability),
            "verdictsAjoutes": dict(added), "verdictsModifies": dict(changed), "autresEcarts": dict(others),
            "essentielsIdentiques": essential,
            "identiques": essential and not stability and not added and not changed and not others}


def _lines(xmi):
    with io.TextIOWrapper(REF.open_referential(xmi), encoding="utf-8") as f:
        for line in f:
            yield line.rstrip("\n")


def order_only(u, v):
    """Les deux lignes ne diffèrent que par l'ordre des valeurs d'attributs multivalués (mêmes attributs, dans le même ordre, même
    texte hors attributs) ; rend les attributs concernés, ou None."""
    pu, pv = ATTRIBUTE.findall(u), ATTRIBUTE.findall(v)
    if len(pu) != len(pv) or any(k != j for (k, _), (j, _) in zip(pu, pv)) or ATTRIBUTE.sub("", u) != ATTRIBUTE.sub("", v):
        return None
    differing = [(k, s, t) for (k, s), (_, t) in zip(pu, pv) if s != t]
    if not differing or any(sorted(s.split()) != sorted(t.split()) for _, s, t in differing):
        return None
    return [k for k, _, _ in differing]


def compare_bytes(x, y):
    """Identiques à l'octet (empreintes du XMI non compressé), ou, ligne à ligne, lignes qui ne diffèrent que par l'ordre des valeurs
    d'un attribut multivalué, et autres lignes (une ligne présente d'un seul côté en est une)."""
    sa, sb = REF.referential_sha256(x), REF.referential_sha256(y)
    if sa == sb:
        return {"identiquesALOctet": True, "empreinte": sa}
    counts, ordered, other, attributes = [0, 0], 0, 0, collections.Counter()
    for u, v in itertools.zip_longest(_lines(x), _lines(y)):
        counts[0] += u is not None
        counts[1] += v is not None
        if u == v:
            continue
        keys = None if u is None or v is None else order_only(u, v)
        if keys:
            ordered += 1
            attributes.update(keys)
        else:
            other += 1
    return {"identiquesALOctet": False, "empreintes": [sa, sb], "lignes": counts, "ordreSeulement": ordered,
            "attributsDOrdreVariable": dict(attributes), "autresLignes": other}


def compare_json(x, y):
    ref, new = (json.loads(pathlib.Path(p).read_text(encoding="utf-8")) for p in (x, y))
    diffs = []
    NR.compare(ref.get("cycles"), new.get("cycles"), "cycles", diffs)
    NR.compare(ref.get("summary"), new.get("summary"), "summary", diffs)
    meta = [r.get("metadata", {}) for r in (ref, new)]
    return {"ecarts": len(diffs), "exemples": diffs[:10], "commits": [(m.get("gitCommit") or "")[:7] for m in meta],
            "arbreModifie": [m.get("gitWorkingTreeModified") for m in meta],
            "empreintesEnregistrees": [m.get("configuration", {}).get("referentielSha256") for m in meta]}


def compare(reference, replay, runs):
    (fa, pa), (fb, pb) = jeu(reference), jeu(replay)
    out = {}
    for r in runs:
        nom = STANDARD[r]["nom"]
        ja, jb = fa / r / f"{nom}.json", fb / r / f"{nom}.json"
        xa, xb = work() / f"{pa}-{r}" / f"{nom}.xmi", work() / f"{pb}-{r}" / f"{nom}.xmi"
        missing = [str(p) for p in (ja, jb) if not p.exists()] + [str(p) for p in (xa, xb) if not REF.referential_exists(p)]
        if missing:
            out[r] = {"statut": "absent", "manquants": missing}
            continue
        row = {"json": compare_json(ja, jb), "decisions": compare_decisions(decisions(xa), decisions(xb)), "referentiels": compare_bytes(xa, xb)}
        if not row["decisions"]["essentielsIdentiques"]:
            row["statut"] = "DIFFÉRENT"
        elif row["decisions"]["identiques"] and row["json"]["ecarts"] == 0 and row["referentiels"]["identiquesALOctet"]:
            row["statut"] = "identique"
        else:
            row["statut"] = "décisions identiques"
        out[r] = row
    ok = all(v["statut"] in ("identique", "décisions identiques") for v in out.values())
    return out, ok


# ---------------------------------------------------------------------------------------------------------------------- verrou


def lock_state(tool):
    """État du verrou (sortie de « g2_verrou.py etat --json »), ou None si l'outil manque ou ne répond pas."""
    tool = pathlib.Path(tool)
    if not tool.exists():
        return None
    p = subprocess.run([sys.executable, "-I", "-X", "utf8", str(tool), "etat", "--json"], capture_output=True, text=True, encoding="utf-8",
                       errors="replace")
    try:
        return json.loads(p.stdout)
    except json.JSONDecodeError:
        return None


def held_by(state, holder, jvm):
    lock = (state or {}).get("verrou") or {}
    return (state or {}).get("etat") == "tenu" and bool(holder) and lock.get("par") == holder and lock.get("phase") == "creneau" \
        and int(lock.get("jvm") or 0) >= jvm


def may_launch(state, holder, workers):
    """« lancer » : machine tenue par l'atelier, en créneau, pour au moins autant de JVM que de processus."""
    return held_by(state, holder, workers)


def may_compare(state, holder):
    """« comparer » (charge des référentiels, compte pour une JVM) : machine libre, ou tenue par l'atelier en créneau."""
    return (state or {}).get("etat") == "libre" or held_by(state, holder, 1)


# ---------------------------------------------------------------------------------------------------------------------- lancement


def classpath():
    cp = os.environ["G2_CP"]
    return pathlib.Path(cp).read_text(encoding="utf-8").strip() if os.path.isfile(cp) else cp


def command(r, label, slot, java, cp, out):
    s = STANDARD[r]
    suffix = [] if s["base"] is None else [f"-De3.dbSuffix=-w{6 + slot}"]
    return [java, "-Xmx4g", *s["props"], *suffix, "-De3.home=cwmk-g2", f"-De3.refDir=runs-nr-{label}-{r}", f"-De3.scenario={s['scenario']}",
            f"-De3.method={s['method']}", "-De3.seed=0", "-De3.replica=0", f"-De3.out={out}", "-cp", cp,
            "mg.univfianar.these.cwmk.experiments.e3.E3Run", str(ROOT)]


def launch(label, runs, workers, holder, tool):
    if not re.fullmatch(r"[\w.-]+", label):
        raise SystemExit(f"étiquette invalide : {label!r}")
    if not may_launch(lock_state(tool), holder, workers):
        raise SystemExit(f"verrou : la machine doit être tenue par {holder or '?'}, en créneau, pour {workers} JVM ({tool})")
    folder, _ = jeu(label)
    clash = [p for p in [folder, *(work() / f"runs-nr-{label}-{r}" for r in runs)] if p.exists()]
    if clash:
        raise SystemExit(f"déjà présents : {[str(p) for p in clash]} ; choisir une autre étiquette")
    java = str(pathlib.Path(os.environ["JAVA_HOME"]) / "bin" / "java")
    cp = classpath()
    todo = queue.Queue()
    for r in runs:
        todo.put(r)
    folder.mkdir(parents=True)
    log = folder / "journal.txt"
    lock = threading.Lock()

    def worker(slot):
        time.sleep((slot - 1) * 10)
        while True:
            try:
                r = todo.get_nowait()
            except queue.Empty:
                return
            out = folder / r
            out.mkdir()
            if STANDARD[r]["base"] is not None:
                base = work() / "h2" / f"{STANDARD[r]['base']}-g0-w{6 + slot}"
                if not base.exists():
                    shutil.copytree(work() / "h2" / f"{STANDARD[r]['base']}-g0-w1", base)
            t0 = time.time()
            with open(folder / f"{r}.log", "w", encoding="utf-8") as f:
                code = subprocess.call(command(r, label, slot, java, cp, out), stdout=f, stderr=subprocess.STDOUT, cwd=ROOT)
            target = out / f"{STANDARD[r]['nom']}.json"
            detail = ""
            if code == 0 and target.exists():
                sha = json.loads(target.read_text(encoding="utf-8"))["metadata"]["configuration"].get("referentielSha256")
                try:
                    before, after, status = REF.compress(work() / f"runs-nr-{label}-{r}" / f"{STANDARD[r]['nom']}.xmi", sha)
                    detail = f" ; {status}, {before} -> {after} octets"
                except SystemExit as e:
                    detail, code = f" ; compression refusée : {e}", 1
            with lock, open(log, "a", encoding="utf-8") as f:
                f.write(f"{datetime.datetime.now().isoformat(timespec='seconds')} w{slot} {r} code {code} {time.time() - t0:.0f} s{detail}\n")

    threads = [threading.Thread(target=worker, args=(k,)) for k in range(1, workers + 1)]
    for t in threads:
        t.start()
    for t in threads:
        t.join()
    print(log.read_text(encoding="utf-8"), end="")


# ---------------------------------------------------------------------------------------------------------------------- entrée


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def positional(args):
    """Arguments qui ne sont ni une option ni la valeur d'une option."""
    out, skip = [], False
    for a in args:
        if skip:
            skip = False
        elif a.startswith("--"):
            skip = True
        else:
            out.append(a)
    return out


def summary_line(r, v):
    if v["statut"] == "absent":
        return f"{r:5} absent : {v['manquants']}"
    d, b, j = v["decisions"], v["referentiels"], v["json"]
    refs = ("référentiels identiques à l'octet" if b["identiquesALOctet"]
            else f"référentiels : {b['ordreSeulement']} ligne(s) d'ordre seulement, {b['autresLignes']} autre(s)")
    return (f"{r:5} {v['statut']} ; décisions {d['decisions'][0]} -> {d['decisions'][1]}, absentes {d['nombreAbsentes']}, en plus "
            f"{d['nombreEnPlus']}, écarts essentiels {d['ecartsEssentiels'] or 0}, stabilité {d['ecartsDeStabilite'] or 0}, verdicts "
            f"ajoutés {d['verdictsAjoutes'] or 0}, modifiés {d['verdictsModifies'] or 0}, autres {d['autresEcarts'] or 0} ; "
            f"JSON {j['ecarts']} écart(s) ; {refs}")


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    if len(argv) < 2 or argv[1] not in ("lister", "lancer", "comparer"):
        print(__doc__)
        return 64
    args = argv[2:]
    runs = option(args, "--seul", ",".join(STANDARD)).split(",")
    unknown = [r for r in runs if r not in STANDARD]
    if unknown:
        raise SystemExit(f"runs inconnus : {unknown}")
    tool = option(args, "--verrou", str(HERE / "g2_verrou.py"))
    holder = option(args, "--par", "")
    names = positional(args)
    if argv[1] == "lister":
        for r, s in STANDARD.items():
            print(f"{r:5} {s['scenario']}-{s['method']}-g0 {' '.join(s['props'])}")
        return 0
    if argv[1] == "lancer":
        if len(names) != 1:
            raise SystemExit("lancer <étiquette> --par <atelier>")
        launch(names[0], runs, int(option(args, "--workers", "3")), holder, tool)
        return 0
    if len(names) != 2:
        raise SystemExit("comparer <référence> <rejeu> --par <atelier>")
    if not may_compare(lock_state(tool), holder):
        raise SystemExit(f"verrou : la machine doit être libre, ou tenue par {holder or '?'} en créneau ({tool})")
    rows, ok = compare(names[0], names[1], runs)
    out = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "reference": names[0], "rejeu": names[1],
           "runs": rows, "decisionsIdentiques": ok}
    target = option(args, "--sortie")
    if target:
        pathlib.Path(target).write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for r, v in rows.items():
        print(summary_line(r, v))
    print("décisions identiques sur les runs comparés" if ok else "DÉCISIONS DIFFÉRENTES OU RUNS ABSENTS")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
