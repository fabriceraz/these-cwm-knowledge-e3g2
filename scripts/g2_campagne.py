"""Campagnes de la génération 2 (docs/G2-criteres.md) : E2G2 et E3G2, sur E3Run, 16 cycles.

Usage (depuis la racine, arbre propre, classes compilées) :
    JAVA_HOME=<jdk-21> G2_CP=<classpath> python -I scripts/g2_campagne.py E2G2 [--workers 3] [--xmx 4g]

Campagnes issues du diagnostic d'E2G2 (D5-19), HermiT seul (D5-18) :
    E2G2v2-blanc  essai à blanc des critères révisés sur 2013 (8 cycles, garde g2.lastCycle = 8), S0, graines 0 et 1 (S11)
    E2G2v2        données neuves : S2, graines de données 10 à 14 (S9, S14)
    E2G2v2-S0     relance sur S0, graines 0 à 4 : confirmation a posteriori, 2014 ayant été lu par le diagnostic (S14)
Campagnes d'E3G2 (section 4 de docs/G2-criteres.md, révisée le 08/11/2026, D5-26) : lots C, O, Q, B, G, V, R, A, D, M, g2.traces,
HermiT seul, ontologie v2 ; méthodes M4, M1, M3 et témoin A/A (M4, graine d'apprentissage + 500 000).
    E3G2-blanc    essai à blanc sur 2013 (garde g2.lastCycle = 8) : S0, graines 0 et 1, sans ablation (8 runs)
    E3G2          S0 et S4 sur les graines d'apprentissage 0 à 4, S2 sur les graines de données 15 à 19 ; ablations sans O, Q, B, G, V
                  sur les trois scénarios, sans R, A, D, M sur S2 seulement (155 runs). --repli : sur S2, sans R et sans D seulement (145)
Campagnes du lot H2-B (D5-63, docs/G2-criteres-H2B.md), lots d'E2G2v2, HermiT seul, ontologie v2 :
    E2G2v2-H2B-blanc  essai à blanc sur 2013 : S2, graine 10 ; C2 (non-régression), sansVar, AA2 (3 runs)
    E2G2v2-H2B        S2, graines 10 à 14 : sansVar (B3, -Dg2.sansVariablesAcquises=true) et répliques AA2 à AA5 (B4) (25 runs)
    E2G2v2-S0-H2B     S0, graines 0 à 4 : les mêmes (25 runs)
Une réplique r du témoin A/A a la condition AA<r> (AA pour r = 1) et le nom <jeu>-M0-g<graine>-r<r> ; la graine maîtresse est
décalée de 500 000 × r par E3Run.
--lister écrit les unités et leur décompte, sans rien lancer (ni Java, ni répertoire de sortie).
Lancement (S13) : démarrages décalés de 10 s par processus ; un run qui échoue en moins de 10 s est relancé une fois.
S2 : une base H2 par graine ne s'ouvre que dans un processus. Une première vague joue C0 de chaque graine, qui construit la base de la
graine ; ensuite, chaque processus travaille sur sa copie (S2-g<graine>-w<k>, propriété e3.seededDbPerWorker).

Règle 21 : rien n'est écrit dans %LOCALAPPDATA%/cwmk-e3 ni cwmk-e4. Les runs travaillent sous cwmk-g2, une copie de base par processus pour
S0 et S4. Reprise : un run dont la sortie existe sur le même commit n'est pas rejoué ; un autre commit fait échouer le lancement.
Journal : results/G2/<campagne>/journal.txt, une ligne par run, écrite à sa fin, avec ses lots et ses propriétés (E3Run ne les écrit
pas dans ses sorties). Sorties : results/G2/<campagne>/<condition>/.
Compression (décision de l'auteur du 08/11/2026) : après un run « ok », son référentiel runs-<campagne>-<condition>/<nom>.xmi est
compressé en .xmi.gz par g2_compresser.compress, contre l'empreinte enregistrée par le run ; un refus fait passer le run en ÉCHEC dans le
journal, original conservé. À la reprise, un run fait dont le référentiel n'est pas compressé l'est. Ni E2G2, ni E2G2v2-blanc (troisième
essai à blanc, réserve de S6) ne sont compressés.
E3G2 : les jeux S2 des graines 15 à 19 et leurs bases sont produits avant, par scripts/G2DonneesS2.java (results/G2/E3G2-donnees-S2.json) ;
la première vague joue M1 de chaque graine sur la base de la graine (D5-21 : pas de C0 en E3G2).
"""
import argparse
import datetime
import importlib.util
import json
import os
import pathlib
import queue
import shutil
import subprocess
import threading

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCAL = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp"))
SOURCE, WORK = LOCAL / "cwmk-e3", LOCAL / "cwmk-g2"
E2_LOTS = {"C2": "C,O,Q,B", "sansO": "C,Q,B", "sansQ": "C,O,B", "sansB": "C,O,Q", "sansC": "O,Q,B"}
E2_SEEDS = range(5)
S2_SEEDS = range(10, 15)
V2 = "C,O,Q,B,R,A,D,M"
V2_LOTS = {"C2": V2, "C2v1": "C,O,Q,B", "sansR": "C,O,Q,B,A,D,M", "sansA": "C,O,Q,B,R,D,M", "sansD": "C,O,Q,B,R,A,M",
           "sansM": "C,O,Q,B,R,A,D"}
SINGLE = ["-Doracle.single=true", "-Dg2.ontologie=v2"]  # D5-18 et S7
E3_LOTS = "C,O,Q,B,G,V,R,A,D,M"
E3_S2_SEEDS = range(15, 20)  # décision 3 du 08/11/2026 : neuves, distinctes des graines 10 à 14 d'E2G2v2
E3_ABLATIONS = "OQBGV"  # sur S0, S2 et S4
E3_ABLATIONS_S2 = "RADM"  # sur S2 seulement ; repli : "RD"
BLANC = ["-De3.cycles=8", "-Dg2.lastCycle=8"]
H2B_SANSVAR = ["-Dg2.sansVariablesAcquises=true"]  # D5-63, B3
H2B_REPLICAS = range(2, 6)  # D5-63, B4 : répliques 2 à 5 du témoin A/A ; r = 1 est le témoin gelé
assert not set(E3_S2_SEEDS) & set(S2_SEEDS), "graines S2 d'E3G2 et d'E2G2v2 confondues"
STAGGER_S, QUICK_FAILURE_S = 10, 10
# Compression des référentiels (décision de l'auteur du 08/11/2026). Jamais pour E2G2, dont les lecteurs n'ont pas été adaptés, ni pour
# le troisième essai à blanc d'E2G2v2, dont les originaux sont la réserve de S6.
NOT_COMPRESSED = {"E2G2", "E2G2v2-blanc"}


def _compresser():
    """scripts/g2_compresser.py, chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules."""
    spec = importlib.util.spec_from_file_location("g2_compresser", pathlib.Path(__file__).resolve().with_name("g2_compresser.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


COMPRESSER = _compresser()


def _script(name):
    """Module voisin chargé par son chemin (python -I n'ajoute pas scripts/ au chemin des modules)."""
    spec = importlib.util.spec_from_file_location(name, pathlib.Path(__file__).resolve().with_name(f"{name}.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def compress_referential(campaign, condition, name, target):
    """Compresse le référentiel d'un run (g2_compresser.compress) contre l'empreinte qu'il a enregistrée
    (metadata.configuration.referentielSha256) ; rend (réussite, détail). Sur un refus, l'original est conservé."""
    xmi = WORK / f"runs-{campaign}-{condition}" / f"{name}.xmi"
    try:
        expected = json.loads(target.read_text(encoding="utf-8"))["metadata"]["configuration"]["referentielSha256"]
        before, after, status = COMPRESSER.compress(xmi, expected)
    except (SystemExit, Exception) as e:  # compress signale ses refus par SystemExit
        return False, f"compression refusée : {e!r}"
    return True, status + (f", {before} -> {after} octets" if before else "")


def e2g2():
    out = []
    for g in E2_SEEDS:
        for name, lots in E2_LOTS.items():
            out.append(dict(condition=name, scenario="S0", method="M0", seed=g, lots=lots, replica=0, g2condition="C2"))
        out.append(dict(condition="C0", scenario="S0", method="M0", seed=g, lots="C,O,Q,B", replica=0, g2condition="C0"))
        out.append(dict(condition="C1", scenario="S0", method="M0", seed=g, lots="C,O,Q,B", replica=0, g2condition="C1"))
        out.append(dict(condition="AA", scenario="S0", method="M0", seed=g, lots="C,O,Q,B", replica=1, g2condition="C2"))
    return out


def e2g2v2(scenario, seeds, extra=()):
    out = []
    for g in seeds:
        for name, lots in V2_LOTS.items():
            out.append(dict(condition=name, scenario=scenario, method="M0", seed=g, lots=lots, replica=0, g2condition="C2",
                            props=SINGLE + list(extra)))
        out.append(dict(condition="C0", scenario=scenario, method="M0", seed=g, lots=V2, replica=0, g2condition="C0",
                        props=SINGLE + list(extra)))
        out.append(dict(condition="C1", scenario=scenario, method="M0", seed=g, lots=V2, replica=0, g2condition="C1",
                        props=SINGLE + list(extra)))
        out.append(dict(condition="AA", scenario=scenario, method="M0", seed=g, lots=V2, replica=1, g2condition="C2",
                        props=SINGLE + list(extra)))
    return out


def e3g2(scenarios=("S0", "S2", "S4"), seeds=E2_SEEDS, s2_seeds=E3_S2_SEEDS, ablations=E3_ABLATIONS, ablations_s2=E3_ABLATIONS_S2,
         extra=()):
    props = SINGLE + list(extra)
    out = []
    for s in scenarios:
        for g in (s2_seeds if s == "S2" else seeds):
            for method in ("M4", "M1", "M3"):
                out.append(dict(condition=method, scenario=s, method=method, seed=g, lots=E3_LOTS, replica=0, g2condition="C2",
                                props=props))
            out.append(dict(condition="AA", scenario=s, method="M4", seed=g, lots=E3_LOTS, replica=1, g2condition="C2", props=props))
            for lot in ablations + (ablations_s2 if s == "S2" else ""):
                lots = ",".join(x for x in E3_LOTS.split(",") if x != lot)
                out.append(dict(condition="sans" + lot, scenario=s, method="M4", seed=g, lots=lots, replica=0, g2condition="C2",
                                props=props))
    return out


def h2b(scenario, seeds, extra=(), replicas=H2B_REPLICAS, regression=False):
    """Lot H2-B (D5-63) : B3, condition sansVar (C2 dont s6 ne reçoit aucune connaissance confirmée), et B4, répliques AA2 à AA5 du
    témoin A/A ; regression : C2 aussi, pour la non-régression de l'essai à blanc (§5.4 de docs/G2-criteres-H2B.md)."""
    props = SINGLE + list(extra)
    out = []
    for g in seeds:
        if regression:
            out.append(dict(condition="C2", scenario=scenario, method="M0", seed=g, lots=V2, replica=0, g2condition="C2", props=props))
        out.append(dict(condition="sansVar", scenario=scenario, method="M0", seed=g, lots=V2, replica=0, g2condition="C2",
                        props=props + H2B_SANSVAR))
        for r in replicas:
            out.append(dict(condition=f"AA{r}", scenario=scenario, method="M0", seed=g, lots=V2, replica=r, g2condition="C2",
                            props=props))
    return out


def run_name(u):
    """Nom d'un run, comme E3Run : <jeu>-<méthode>-g<graine>, suivi de -r<réplique> pour une réplique du témoin A/A."""
    return f"{u['scenario']}-{u['method']}-g{u['seed']}" + (f"-r{u['replica']}" if u["replica"] else "")


def listing(campaign, units):
    import collections
    for u in units:
        print(f"{u['condition']:7} {run_name(u)} lots={u['lots']} {' '.join(u.get('props', []))}")
    by = collections.Counter((u["scenario"], u["condition"]) for u in units)
    for s in sorted({k[0] for k in by}):
        row = {c: n for (x, c), n in by.items() if x == s}
        seeds = sorted({u["seed"] for u in units if u["scenario"] == s})
        print(f"{s} : {sum(row.values())} runs, graines {seeds}, {dict(sorted(row.items()))}")
    print(f"{campaign} : {len(units)} runs")


def worker(k, todo, cp, java, xmx, campaign, commit, log, lock):
    import time
    time.sleep((k - 1) * STAGGER_S)  # S13 : les JVM ne démarrent pas ensemble
    while True:
        try:
            u = todo.get_nowait()
        except queue.Empty:
            return
        name = run_name(u)
        out = ROOT / "results/G2" / campaign / u["condition"]
        target = out / (name + ".json")
        if target.exists():
            if json.loads(target.read_text(encoding="utf-8"))["metadata"]["gitCommit"] != commit:
                raise SystemExit(f"{target} : autre commit")
            xmi = WORK / f"runs-{campaign}-{u['condition']}" / f"{name}.xmi"
            if campaign not in NOT_COMPRESSED and (xmi.exists() or not COMPRESSER.gz_path(xmi).exists()):
                # Reprise : run fait, référentiel pas encore compressé (ou compression refusée la fois précédente).
                done, detail = compress_referential(campaign, u["condition"], name, target)
                with lock:
                    with open(log, "a", encoding="utf-8") as f:
                        f.write(f"{datetime.datetime.now().isoformat(timespec='seconds')} w{k} {u['condition']}/{name} reprise "
                                f"{'ok' if done else 'ÉCHEC (compression)'} ; {detail}\n")
            continue
        out.mkdir(parents=True, exist_ok=True)
        if u["scenario"] != "S2":
            base = WORK / "h2" / f"{u['scenario']}-g0-w{k}"
            if not base.exists():
                shutil.copytree(SOURCE / "h2" / f"{u['scenario']}-g0-w1", base)
        elif u.get("ownCopy"):
            base = WORK / "h2" / f"S2-g{u['seed']}-w{k}"
            if not base.exists():
                shutil.copytree(WORK / "h2" / f"S2-g{u['seed']}", base)
        t0 = datetime.datetime.now()
        oracle = u.get("props", ["-Doracle.openlletTimeoutMs=30000"]) + (["-De3.seededDbPerWorker=true"] if u.get("ownCopy") else [])
        cmd = [java, f"-Xmx{xmx}", *oracle, "-Dg2.traces=true", f"-Dg2.lots={u['lots']}", f"-Dg2.condition={u['g2condition']}", "-De3.home=cwmk-g2",
               f"-De3.refDir=runs-{campaign}-{u['condition']}", f"-De3.scenario={u['scenario']}", f"-De3.method={u['method']}",
               f"-De3.seed={u['seed']}", f"-De3.replica={u['replica']}", f"-De3.out={out.relative_to(ROOT).as_posix()}", f"-De3.dbSuffix=-w{k}",
               "-cp", cp, "mg.univfianar.these.cwmk.experiments.e3.E3Run", str(ROOT)]
        p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
        if p.returncode != 0 and (datetime.datetime.now() - t0).total_seconds() < QUICK_FAILURE_S:
            # S13 : échec au démarrage (0xC0000142 observé en E2G2) ; une seule relance, après une pause.
            time.sleep(STAGGER_S)
            t0 = datetime.datetime.now()
            p = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace")
        status = "ok" if p.returncode == 0 and target.exists() else f"ÉCHEC ({p.returncode})"
        seconds = (datetime.datetime.now() - t0).total_seconds()
        detail = ""
        if status == "ok" and campaign not in NOT_COMPRESSED:
            done, detail = compress_referential(campaign, u["condition"], name, target)
            status = "ok" if done else "ÉCHEC (compression)"
        with lock:
            with open(log, "a", encoding="utf-8") as f:
                # Les lots et les propriétés ne sont pas dans les sorties d'E3Run : le journal les garde, run par run.
                f.write(f"{t0.isoformat(timespec='seconds')} w{k} {u['condition']}/{name} {status} {seconds:.0f} s"
                        f" lots={u['lots']} {' '.join(oracle)}" + (f" ; {detail}" if detail else "") + "\n")
                if p.returncode != 0 or not target.exists():
                    f.write(p.stderr[-2000:] + "\n")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("campaign", choices=["E2G2", "E2G2v2-blanc", "E2G2v2", "E2G2v2-S0", "E3G2-blanc", "E3G2", "E2G2v2-H2B-blanc",
                                         "E2G2v2-H2B", "E2G2v2-S0-H2B"])
    ap.add_argument("--workers", type=int, default=3)
    ap.add_argument("--xmx", default="4g")
    ap.add_argument("--repli", action="store_true", help="E3G2 : sur S2, ablations sans R et sans D seulement (145 runs)")
    ap.add_argument("--lister", action="store_true", help="écrire les unités et leur décompte, sans rien lancer")
    args = ap.parse_args()
    if args.repli and args.campaign != "E3G2":
        raise SystemExit("--repli ne vaut que pour E3G2")
    units = {"E2G2": e2g2,
             "E2G2v2-blanc": lambda: e2g2v2("S0", range(2), BLANC),
             "E2G2v2": lambda: e2g2v2("S2", S2_SEEDS),
             "E2G2v2-S0": lambda: e2g2v2("S0", E2_SEEDS),
             "E3G2-blanc": lambda: e3g2(scenarios=("S0",), seeds=range(2), ablations="", ablations_s2="", extra=BLANC),
             "E3G2": lambda: e3g2(ablations_s2="RD" if args.repli else E3_ABLATIONS_S2),
             "E2G2v2-H2B-blanc": lambda: h2b("S2", [10], BLANC, replicas=[2], regression=True),
             "E2G2v2-H2B": lambda: h2b("S2", S2_SEEDS),
             "E2G2v2-S0-H2B": lambda: h2b("S0", E2_SEEDS)}[args.campaign]()
    if args.lister:
        listing(args.campaign + (" (repli)" if args.repli else ""), units)
        return
    commit = subprocess.run(["git", "rev-parse", "HEAD"], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    directory = ROOT / "results/G2" / args.campaign
    # Charte d'orchestration (docs/G2-orchestration.md, porte P6) : contrôle avant lancement, puis verrou de la machine, tenu par ce
    # lanceur (son PID) jusqu'à la fin des runs ; un refus du contrôle ou du verrou arrête tout avant le premier run.
    preflight, verrou = _script("g2_preflight"), _script("g2_verrou")
    if args.campaign in preflight.CAMPAIGNS:
        stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
        if preflight.main(["g2_preflight", args.campaign, "--sortie", str(directory / f"preflight-{stamp}.json")]) != 0:
            raise SystemExit("contrôle avant lancement au rouge : rien n'est lancé (voir le rapport preflight dans " + str(directory) + ")")
    else:
        print(f"{args.campaign} : campagne antérieure à la charte, sans contrôle avant lancement")
    lock_file = verrou.lock_path()
    try:
        verrou.take(lock_file, "orchestrateur", "campagne", args.campaign + (" (repli)" if args.repli else ""), pid=os.getpid(),
                    jvm=args.workers)
    except verrou.Refus as e:
        raise SystemExit(f"verrou refusé : {e}")
    try:
        run_waves(args, units, commit, directory)
    finally:
        verrou.release(lock_file, "orchestrateur")
    print(f"{args.campaign}{' (repli)' if args.repli else ''} : {len(units)} runs prévus, commit {commit}")


def run_waves(args, units, commit, directory):
    directory.mkdir(parents=True, exist_ok=True)
    java = str(pathlib.Path(os.environ["JAVA_HOME"]) / "bin" / "java")
    lock = threading.Lock()
    # S2 : première vague, C0 de chaque graine sur la base de la graine (une graine par processus au plus) ; puis le reste, sur des copies.
    # Un run par graine S2 dans la première vague : C0 s'il existe (le plus court), sinon M1, sinon le premier de la graine (D5-21 :
    # E3G2 n'a pas de C0).
    first = []
    for g in sorted({u["seed"] for u in units if u["scenario"] == "S2"}):
        of_seed = [u for u in units if u["scenario"] == "S2" and u["seed"] == g]
        first.append(next((u for pref in ("C0", "M1") for u in of_seed if u["condition"] == pref), of_seed[0]))
    rest = [dict(u, ownCopy=u["scenario"] == "S2") for u in units if u not in first]
    for wave in ([first, rest] if first else [rest]):
        todo = queue.Queue()
        for u in wave:
            todo.put(u)
        threads = [threading.Thread(target=worker, args=(k, todo, os.environ["G2_CP"], java, args.xmx, args.campaign, commit,
                                                         directory / "journal.txt", lock)) for k in range(1, args.workers + 1)]
        for t in threads:
            t.start()
        for t in threads:
            t.join()


if __name__ == "__main__":
    main()
