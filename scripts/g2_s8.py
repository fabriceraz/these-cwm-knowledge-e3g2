"""S8 d'E4G2, déterminisme (docs/G2-criteres-E4G2.md, section 6, K4-déterminisme : préalable rapporté hors verdict). Deux runs d'E3G2,
M4 et M3 sur S2, graine de données 15 (décision de l'auteur du 11/11/2026 : « S2, graine 15 (Recommended) »), sont rejoués par E3Run
avec les lots et les propriétés que le journal de la campagne leur donne, puis comparés à leurs homologues de la campagne.

Usage (depuis la racine du dépôt) :
  python -I scripts/g2_s8.py lister
  python -I scripts/g2_s8.py lancer --par <atelier> [--verrou <g2_verrou.py>]
      (arbre propre, classes compilées ; variables JAVA_HOME, et G2_CP : le classpath ou le chemin d'un fichier qui le contient)
  python -I scripts/g2_s8.py comparer --par <atelier> [--verrou <g2_verrou.py>]

« lancer »
  - exige la machine tenue par <atelier>, en créneau, pour 2 JVM au moins (même règle que scripts/g2_nr.py) ;
  - vérifie d'abord que la ligne « ok » du journal d'E3G2 (results/G2/E3G2/journal.txt) de chaque run porte les lots et les propriétés
    de la commande rejouée ;
  - copie la base de la graine, %LOCALAPPDATA%/cwmk-g2/h2/S2-g15, en une copie neuve par run (S2-g15-s8m4, S2-g15-s8m3), comme le
    lanceur des campagnes en faisait une par processus (e3.seededDbPerWorker) ;
  - joue les deux runs en parallèle, démarrages décalés de 10 s, avec une relance si un run échoue en moins de 10 s (S13, comme
    g2_campagne.py) ; sorties results/G2/E4G2-S8/<M>/S2-<M>-g15.json, référentiels cwmk-g2/runs-E4G2-S8-<M>/S2-<M>-g15.xmi, compressés
    contre l'empreinte que le run enregistre ; journal results/G2/E4G2-S8/journal.txt ;
  - ne lance rien si une sortie, un référentiel ou une copie de base existe déjà.
  Rien n'est écrit sous cwmk-e3 ni cwmk-e4 (règle 21). results/G2/E3G2, ses référentiels et la base S2-g15 sont seulement lus.

« comparer » (machine libre, ou tenue par <atelier> en créneau : charger des référentiels compte pour une JVM, règle R4)
  Chaque run est comparé à son homologue de la campagne, avec les lecteurs de scripts/g2_nr.py (décisions enregistrées seulement ;
  ni P_θ ni l'algorithme 2 ne sont rejoués, règle R6) :
  - décisions de réinjection, toutes leurs grandeurs : statut, motif, niveau, qualité, politique, stabilité, verdicts, candidats,
    justification ;
  - sortie JSON entière hors metadata : cycles (dont la gouvernance : alarme, position, règle, configuration suivante, évaluations),
    résumé, coûts, Q4, détection ; durées ignorées (règle de g2_non_regression.compare, et, depuis la correction du 11/11/2026 faite
    après la première comparaison, les nanosecondes de consistencyByReasoner, dont seul le nombre de tests est comparé) ;
  - référentiels : identiques à l'octet, sinon lignes qui diffèrent et attributs touchés.
  Statut d'un run : « identique » (rien ne diffère) ; « décisions et coûts identiques » (décisions et sortie JSON identiques ; les
  référentiels ne diffèrent que par des valeurs d'attributs, sur des lignes de même forme, et ces attributs sont rapportés) ;
  « DIFFÉRENT » (une décision, une grandeur JSON ou une ligne d'une autre forme diffère, ou une ligne n'existe que d'un côté) ; « absent ». K4-déterminisme : « identiques » si aucun run n'est
  « DIFFÉRENT » ni « absent », « différents » sinon. Sortie : results/G2/E4G2-S8.json, avec la date, le commit, l'état de l'arbre, le
  commit des runs de référence et les fichiers de code changés depuis ce commit. Code de retour 0 si « identiques », 1 sinon.
"""
import collections
import datetime
import importlib.util
import itertools
import json
import os
import pathlib
import platform
import re
import shutil
import subprocess
import sys
import threading
import time

ROOT = pathlib.Path(__file__).resolve().parent.parent
HERE = pathlib.Path(__file__).resolve().parent
CAMPAIGN = "E3G2"
SEED = 15
LOTS = "C,O,Q,B,G,V,R,A,D,M"
# Propriétés des runs S2 d'E3G2 hors première vague, telles que le journal les enregistre (g2_campagne.py : SINGLE, puis
# e3.seededDbPerWorker pour une copie de base par processus).
PROPS = ["-Doracle.single=true", "-Dg2.ontologie=v2", "-De3.seededDbPerWorker=true"]
RUNS = {"M4": "s8m4", "M3": "s8m3"}  # méthode -> suffixe de la copie de base
OUT = "results/G2/E4G2-S8"
PREFIX = "runs-E4G2-S8"
REPORT = "results/G2/E4G2-S8.json"
CODE = ("modules", "models", "config", "pom.xml")
STAGGER_S, QUICK_FAILURE_S = 10, 10


def _module(name):
    """Module voisin chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules."""
    spec = importlib.util.spec_from_file_location(name, HERE / f"{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


NR = _module("g2_nr")
REF, COMPARE = NR.REF, NR.NR.compare
lock_state, may_launch, may_compare, option = NR.lock_state, NR.may_launch, NR.may_compare, NR.option


def work():
    return pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2"


def name(method):
    return f"S2-{method}-g{SEED}"


def command(method, java, cp):
    """Commande d'E3Run, dans l'ordre du lanceur des campagnes (g2_campagne.worker) ; seuls changent les dossiers de sortie et la copie
    de base."""
    return [java, "-Xmx4g", *PROPS, "-Dg2.traces=true", f"-Dg2.lots={LOTS}", "-Dg2.condition=C2", "-De3.home=cwmk-g2",
            f"-De3.refDir={PREFIX}-{method}", "-De3.scenario=S2", f"-De3.method={method}", f"-De3.seed={SEED}", "-De3.replica=0",
            f"-De3.out={OUT}/{method}", f"-De3.dbSuffix=-{RUNS[method]}", "-cp", cp, "mg.univfianar.these.cwmk.experiments.e3.E3Run",
            str(ROOT)]


def journal_check(journal):
    """Écarts entre la ligne « ok » du journal de la campagne et la commande rejouée, run par run (liste vide si aucun)."""
    found = collections.defaultdict(list)
    for line in pathlib.Path(journal).read_text(encoding="utf-8").splitlines():
        for m in RUNS:
            if f" {m}/{name(m)} ok " in line and " lots=" in line:
                lots, _, rest = line.split(" lots=", 1)[1].partition(" ")
                found[m].append((lots, rest.split(" ; ", 1)[0].split()))
    problems = []
    for m in RUNS:
        if len(found[m]) != 1:
            problems.append(f"{m} : {len(found[m])} ligne(s) « ok » pour {name(m)}")
        elif found[m][0] != (LOTS, PROPS):
            problems.append(f"{m} : journal {found[m][0]} contre {(LOTS, PROPS)}")
    return problems


# ---------------------------------------------------------------------------------------------------------------------- lancement


def launch(holder, tool):
    if not may_launch(lock_state(tool), holder, len(RUNS)):
        raise SystemExit(f"verrou : la machine doit être tenue par {holder or '?'}, en créneau, pour {len(RUNS)} JVM ({tool})")
    problems = journal_check(ROOT / "results/G2" / CAMPAIGN / "journal.txt")
    if problems:
        raise SystemExit("journal d'E3G2 : " + " ; ".join(problems))
    seed_base = work() / "h2" / f"S2-g{SEED}"
    if not seed_base.is_dir():
        raise SystemExit(f"base de la graine absente : {seed_base}")
    folder = ROOT / OUT
    copies = {m: work() / "h2" / f"S2-g{SEED}-{s}" for m, s in RUNS.items()}
    clash = [p for p in [folder, *(work() / f"{PREFIX}-{m}" for m in RUNS), *copies.values()] if p.exists()]
    if clash:
        raise SystemExit(f"déjà présents, rien n'est lancé : {[str(p) for p in clash]}")
    java = str(pathlib.Path(os.environ["JAVA_HOME"]) / "bin" / "java")
    cp = NR.classpath()
    folder.mkdir(parents=True)
    for m, copy in copies.items():
        shutil.copytree(seed_base, copy)
    log = folder / "journal.txt"
    lock = threading.Lock()

    def worker(slot, method):
        time.sleep((slot - 1) * STAGGER_S)
        out = folder / method
        out.mkdir()
        cmd = command(method, java, cp)
        t0 = time.time()
        with open(folder / f"{method}.log", "w", encoding="utf-8") as f:
            code = subprocess.call(cmd, stdout=f, stderr=subprocess.STDOUT, cwd=ROOT)
        if code != 0 and time.time() - t0 < QUICK_FAILURE_S:  # S13 : échec au démarrage, une seule relance
            time.sleep(STAGGER_S)
            t0 = time.time()
            with open(folder / f"{method}.log", "a", encoding="utf-8") as f:
                code = subprocess.call(cmd, stdout=f, stderr=subprocess.STDOUT, cwd=ROOT)
        target = out / f"{name(method)}.json"
        detail = ""
        if code == 0 and target.exists():
            sha = json.loads(target.read_text(encoding="utf-8"))["metadata"]["configuration"].get("referentielSha256")
            try:
                before, after, status = REF.compress(work() / f"{PREFIX}-{method}" / f"{name(method)}.xmi", sha)
                detail = f" ; {status}, {before} -> {after} octets"
            except SystemExit as e:
                detail, code = f" ; compression refusée : {e}", 1
        elif code == 0:
            code, detail = 1, " ; sortie absente"
        with lock, open(log, "a", encoding="utf-8") as f:
            f.write(f"{datetime.datetime.now().isoformat(timespec='seconds')} w{slot} {method}/{name(method)} "
                    f"{'ok' if code == 0 else f'ÉCHEC ({code})'} {time.time() - t0:.0f} s lots={LOTS} {' '.join(PROPS)} "
                    f"-De3.dbSuffix=-{RUNS[method]}{detail}\n")

    threads = [threading.Thread(target=worker, args=(k, m)) for k, m in enumerate(RUNS, 1)]
    for t in threads:
        t.start()
    for t in threads:
        t.join()
    print(log.read_text(encoding="utf-8"), end="")


# ---------------------------------------------------------------------------------------------------------------------- comparaison


def without_measures(data):
    """Sortie JSON hors metadata, sans les durées que le filtre par nom de clé ne voit pas. consistencyByReasoner donne, par raisonneur,
    la liste {nombre de tests, ns cumulées, ns maximum} (DualOracle : « Mesure seulement ») : seul le nombre de tests est gardé.
    Correction du 11/11/2026, faite après la première comparaison (results/G2/E4G2-S8-premiere-comparaison.json), décision de l'auteur
    « Corriger et recomparer (Recommended) »."""
    out = {k: v for k, v in data.items() if k != "metadata"}
    if isinstance(out.get("consistencyByReasoner"), dict):
        out["consistencyByReasoner"] = {r: v[:1] if isinstance(v, list) else v for r, v in out["consistencyByReasoner"].items()}
    return out


def compare_json(x, y):
    """Sortie JSON entière hors metadata, durées ignorées."""
    ref, new = (json.loads(pathlib.Path(p).read_text(encoding="utf-8")) for p in (x, y))
    diffs = []
    COMPARE(without_measures(ref), without_measures(new), "", diffs)
    meta = [r.get("metadata", {}) for r in (ref, new)]
    return {"ecarts": len(diffs), "exemples": diffs[:10], "commits": [(m.get("gitCommit") or "")[:7] for m in meta],
            "arbreModifie": [m.get("gitWorkingTreeModified") for m in meta],
            "empreintesEnregistrees": [m.get("configuration", {}).get("referentielSha256") for m in meta]}


def compare_bytes(x, y):
    """Identiques à l'octet (empreintes du XMI non compressé) ; sinon, ligne à ligne, attributs dont la valeur diffère sur des lignes de
    même forme, et autres lignes (forme différente, ou ligne d'un seul côté)."""
    sa, sb = REF.referential_sha256(x), REF.referential_sha256(y)
    if sa == sb:
        return {"identiquesALOctet": True, "empreinte": sa}
    counts, attributes, other = [0, 0], collections.Counter(), 0
    for u, v in itertools.zip_longest(NR._lines(x), NR._lines(y)):
        counts[0] += u is not None
        counts[1] += v is not None
        if u == v:
            continue
        if u is None or v is None:
            other += 1
            continue
        pu, pv = NR.ATTRIBUTE.findall(u), NR.ATTRIBUTE.findall(v)
        if [k for k, _ in pu] == [k for k, _ in pv] and NR.ATTRIBUTE.sub("", u) == NR.ATTRIBUTE.sub("", v):
            attributes.update(k for (k, s), (_, t) in zip(pu, pv) if s != t)
        else:
            other += 1
    return {"identiquesALOctet": False, "empreintes": [sa, sb], "lignes": counts, "attributsQuiDifferent": dict(attributes),
            "autresLignes": other}


def compare(reference=None, replay=None, ref_prefix=f"runs-{CAMPAIGN}", new_prefix=PREFIX):
    """Compare chaque run rejoué à son homologue ; rend (lignes par run, K4-déterminisme satisfait)."""
    reference = pathlib.Path(reference or ROOT / "results/G2" / CAMPAIGN)
    replay = pathlib.Path(replay or ROOT / OUT)
    rows = {}
    for m in RUNS:
        ja, jb = reference / m / f"{name(m)}.json", replay / m / f"{name(m)}.json"
        xa, xb = work() / f"{ref_prefix}-{m}" / f"{name(m)}.xmi", work() / f"{new_prefix}-{m}" / f"{name(m)}.xmi"
        missing = [str(p) for p in (ja, jb) if not p.exists()] + [str(p) for p in (xa, xb) if not REF.referential_exists(p)]
        if missing:
            rows[m] = {"statut": "absent", "manquants": missing}
            continue
        row = {"json": compare_json(ja, jb), "decisions": NR.compare_decisions(NR.decisions(xa), NR.decisions(xb)),
               "referentiels": compare_bytes(xa, xb)}
        b = row["referentiels"]
        same = row["decisions"]["identiques"] and row["json"]["ecarts"] == 0 and (b["identiquesALOctet"] or b["autresLignes"] == 0)
        row["statut"] = ("identique" if same and b["identiquesALOctet"] else "décisions et coûts identiques" if same else "DIFFÉRENT")
        rows[m] = row
    return rows, all(v["statut"] in ("identique", "décisions et coûts identiques") for v in rows.values())


def git(*args):
    p = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
    return p.stdout.strip() if p.returncode == 0 else None


def metadata(rows, state):
    commits = sorted({c for v in rows.values() if "json" in v for c in [v["json"]["commits"][0]] if c})
    full = [git("rev-parse", c) for c in commits]
    status = git("status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated")
    changed = sorted(set().union(*[(git("diff", "--name-only", c, "HEAD", "--", *CODE) or "").split() for c in full if c])) if full else []
    return {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "script": "scripts/g2_s8.py",
            "gitCommit": git("rev-parse", "HEAD"), "gitWorkingTreeModified": None if status is None else bool(status),
            "python": platform.python_version(), "verrou": (state or {}).get("verrou"),
            "decisionDeLAuteur": "11/11/2026, S8 : « S2, graine 15 (Recommended) »", "campagne": CAMPAIGN, "graineDeDonnees": SEED,
            "runs": {m: name(m) for m in RUNS}, "lots": LOTS, "proprietes": PROPS, "commitsDeReference": full,
            "codeChangeDepuisLaReference": changed}


def summary_line(m, v):
    if v["statut"] == "absent":
        return f"{m} absent : {v['manquants']}"
    d, b, j = v["decisions"], v["referentiels"], v["json"]
    refs = ("référentiels identiques à l'octet" if b["identiquesALOctet"] else
            f"référentiels : attributs {b['attributsQuiDifferent'] or 0}, {b['autresLignes']} autre(s) ligne(s)")
    return (f"{m} {v['statut']} ; décisions {d['decisions'][0]} -> {d['decisions'][1]}, absentes {d['nombreAbsentes']}, en plus "
            f"{d['nombreEnPlus']}, écarts essentiels {d['ecartsEssentiels'] or 0}, stabilité {d['ecartsDeStabilite'] or 0}, verdicts "
            f"{d['verdictsAjoutes'] or 0}/{d['verdictsModifies'] or 0}, autres {d['autresEcarts'] or 0} ; JSON {j['ecarts']} écart(s) ; {refs}")


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    if len(argv) < 2 or argv[1] not in ("lister", "lancer", "comparer"):
        print(__doc__)
        return 64
    args = argv[2:]
    tool = option(args, "--verrou", str(HERE / "g2_verrou.py"))
    holder = option(args, "--par", "")
    if argv[1] == "lister":
        for m in RUNS:
            print(f"{name(m)} : {' '.join(command(m, 'java', '<classpath>')[1:-4])}")
        problems = journal_check(ROOT / "results/G2" / CAMPAIGN / "journal.txt")
        print("journal d'E3G2 : " + ("conforme" if not problems else " ; ".join(problems)))
        return 0 if not problems else 1
    if argv[1] == "lancer":
        launch(holder, tool)
        return 0
    state = lock_state(tool)
    if not may_compare(state, holder):
        raise SystemExit(f"verrou : la machine doit être libre, ou tenue par {holder or '?'} en créneau ({tool})")
    rows, ok = compare()
    out = {"metadata": metadata(rows, state), "runs": rows, "K4determinisme": "identiques" if ok else "différents"}
    (ROOT / REPORT).write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    for m, v in rows.items():
        print(summary_line(m, v))
    print(f"K4-déterminisme : {out['K4determinisme']} ({REPORT})")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
