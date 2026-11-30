"""Verrou de la machine (charte d'orchestration, docs/G2-orchestration.md, rôle de l'orchestrateur).

Un seul fichier, hors du dépôt pour ne jamais marquer l'arbre : %LOCALAPPDATA%/cwmk-g2/verrou.json (ou la variable G2_VERROU). Il dit qui
tient la machine, pour quelle phase et quel objet, avec le PID du processus qui la tient. Toute session lit l'état avant de lancer une JVM,
Maven ou un Python lourd ; seul le détenteur rend le verrou. Chaque action est ajoutée à verrou-historique.jsonl, à côté.

États (code de retour de « etat ») :
  0 libre           pas de verrou et aucune JVM active ;
  1 tenu            verrou présent, PID vivant ou verrou sans PID ;
  2 périmé          verrou présent, PID mort : seule « liberer-perime » le retire, avec un motif ;
  3 JVM sans verrou pas de verrou mais des JVM actives (une campagne lancée sans verrou, un outil oublié) : la machine n'est pas libre.

Usage : python -I scripts/g2_verrou.py etat [--json]
        python -I scripts/g2_verrou.py prendre --par <qui> --phase campagne|creneau|maintenance --objet <texte> [--pid N] [--jvm K]
                                               [--adopter]   (campagne déjà lancée sans verrou : PID vivant du lanceur exigé)
        python -I scripts/g2_verrou.py rendre --par <qui>
        python -I scripts/g2_verrou.py liberer-perime --par <qui> --motif <texte>
Python standard, sans dépendance. Les fonctions prennent leurs sondes (PID vivant, JVM actives) en paramètre : test_g2_verrou.py les remplace.
"""
import ctypes
import datetime
import json
import os
import pathlib
import shutil
import socket
import subprocess
import sys

PHASES = ("campagne", "creneau", "maintenance")
FREE, HELD, STALE, JVM_WITHOUT_LOCK = 0, 1, 2, 3
LABELS = {FREE: "libre", HELD: "tenu", STALE: "périmé", JVM_WITHOUT_LOCK: "JVM sans verrou"}


class Refus(Exception):
    """Action refusée : le verrou n'est pas dans l'état voulu."""


def lock_path():
    custom = os.environ.get("G2_VERROU")
    return pathlib.Path(custom) if custom else pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2" / "verrou.json"


def history_path(lock):
    return lock.with_name("verrou-historique.jsonl")


def now():
    return datetime.datetime.now().astimezone().isoformat(timespec="seconds")


# ---------------------------------------------------------------------------------------------------------------------- sondes


def pid_alive(pid):
    """Le processus existe-t-il ? (tasklist, Windows)."""
    out = subprocess.run(["tasklist", "/FI", f"PID eq {int(pid)}", "/NH", "/FO", "CSV"], capture_output=True, text=True,
                         errors="replace").stdout
    return f'"{int(pid)}"' in out


def java_pids():
    """PID des processus java.exe actifs (tasklist, Windows)."""
    out = subprocess.run(["tasklist", "/FI", "IMAGENAME eq java.exe", "/NH", "/FO", "CSV"], capture_output=True, text=True,
                         errors="replace").stdout
    pids = []
    for line in out.splitlines():
        cells = [c.strip('"') for c in line.split('","')]
        if len(cells) > 1 and cells[0].lower().startswith("java") and cells[1].isdigit():
            pids.append(int(cells[1]))
    return pids


def free_ram_gb():
    """Mémoire physique libre, en Go (GlobalMemoryStatusEx)."""
    class Status(ctypes.Structure):
        _fields_ = [("dwLength", ctypes.c_ulong), ("dwMemoryLoad", ctypes.c_ulong), ("ullTotalPhys", ctypes.c_ulonglong),
                    ("ullAvailPhys", ctypes.c_ulonglong), ("ullTotalPageFile", ctypes.c_ulonglong),
                    ("ullAvailPageFile", ctypes.c_ulonglong), ("ullTotalVirtual", ctypes.c_ulonglong),
                    ("ullAvailVirtual", ctypes.c_ulonglong), ("ullAvailExtendedVirtual", ctypes.c_ulonglong)]
    s = Status()
    s.dwLength = ctypes.sizeof(Status)
    ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(s))
    return s.ullAvailPhys / 2**30


def free_disk_gb(path):
    return shutil.disk_usage(path).free / 2**30


# ---------------------------------------------------------------------------------------------------------------------- verrou


def read(lock):
    try:
        return json.loads(lock.read_text(encoding="utf-8"))
    except FileNotFoundError:
        return None


def log(lock, action, **fields):
    with open(history_path(lock), "a", encoding="utf-8") as f:
        f.write(json.dumps({"date": now(), "action": action, **fields}, ensure_ascii=False) + "\n")


def state(lock, alive=None, jvms=None):
    """(code, verrou, JVM actives). Un verrou sans PID est tenu jusqu'à ce que son détenteur le rende."""
    alive, jvms = alive or pid_alive, jvms or java_pids  # résolues à l'appel : un test peut les remplacer
    current = read(lock)
    running = jvms()
    if current is None:
        return (JVM_WITHOUT_LOCK if running else FREE), None, running
    if current.get("pid") is not None and not alive(current["pid"]):
        return STALE, current, running
    return HELD, current, running


def take(lock, holder, phase, purpose, pid=None, jvm=0, adopt=False, alive=None, jvms=None):
    """Prend le verrou s'il est libre ; création atomique (O_EXCL), si bien que deux preneurs simultanés ne peuvent réussir tous deux.

    adopt : régularise une campagne lancée sans verrou. Admis seulement s'il n'y a pas de verrou, que le PID donné est vivant (le lanceur
    de la campagne) ; les JVM actives sont alors inscrites dans le verrou comme adoptées.
    """
    alive, jvms = alive or pid_alive, jvms or java_pids
    if phase not in PHASES:
        raise Refus(f"phase inconnue : {phase}")
    if not holder or not purpose:
        raise Refus("--par et --objet sont exigés")
    code, current, running = state(lock, alive, jvms)
    adopted = []
    if code == JVM_WITHOUT_LOCK and adopt:
        if pid is None or not alive(pid):
            raise Refus("adoption : le PID vivant du lanceur est exigé")
        adopted = running
    elif code != FREE:
        raise Refus(f"machine non libre ({LABELS[code]}) : {json.dumps(current, ensure_ascii=False) if current else running}")
    entry = {"par": holder, "phase": phase, "objet": purpose, "pid": pid, "jvm": int(jvm), "debut": now(),
             "machine": socket.gethostname()}
    if adopted:
        entry["jvmAdoptees"] = adopted
    lock.parent.mkdir(parents=True, exist_ok=True)
    try:
        fd = os.open(lock, os.O_CREAT | os.O_EXCL | os.O_WRONLY)
    except FileExistsError:
        raise Refus("verrou pris entre-temps par une autre session")
    with os.fdopen(fd, "w", encoding="utf-8") as f:
        f.write(json.dumps(entry, ensure_ascii=False, indent=2) + "\n")
    log(lock, "prendre", **entry)
    return entry


def release(lock, holder):
    """Rend le verrou : seul son détenteur le peut."""
    current = read(lock)
    if current is None:
        raise Refus("aucun verrou à rendre")
    if current.get("par") != holder:
        raise Refus(f"verrou tenu par {current.get('par')}, pas par {holder}")
    lock.unlink()
    log(lock, "rendre", par=holder, verrou=current)
    return current


def release_stale(lock, holder, reason, alive=None):
    """Retire un verrou dont le PID est mort ; jamais un verrou vivant ou sans PID."""
    alive = alive or pid_alive
    current = read(lock)
    if current is None:
        raise Refus("aucun verrou")
    if current.get("pid") is None:
        raise Refus("verrou sans PID : seul son détenteur le rend")
    if alive(current["pid"]):
        raise Refus(f"le PID {current['pid']} est vivant : le verrou n'est pas périmé")
    if not reason:
        raise Refus("un motif est exigé")
    lock.unlink()
    log(lock, "liberer-perime", par=holder, motif=reason, verrou=current)
    return current


# ---------------------------------------------------------------------------------------------------------------------- ligne de commande


def option(args, name, default=None):
    return args[args.index(name) + 1] if name in args else default


def main(argv):
    lock = lock_path()
    if len(argv) < 2:
        print(__doc__)
        return 64
    command, args = argv[1], argv[2:]
    try:
        if command == "etat":
            code, current, running = state(lock)
            report = {"etat": LABELS[code], "verrou": current, "jvmActives": running, "ramLibreGo": round(free_ram_gb(), 2),
                      "disqueLibreGo": round(free_disk_gb(lock.parent if lock.parent.exists() else pathlib.Path.home()), 2),
                      "fichier": str(lock)}
            print(json.dumps(report, ensure_ascii=False, indent=None if "--json" in args else 2))
            return code
        if command == "prendre":
            pid = option(args, "--pid")
            entry = take(lock, option(args, "--par"), option(args, "--phase"), option(args, "--objet"),
                         int(pid) if pid else None, int(option(args, "--jvm", 0)), adopt="--adopter" in args)
            print(json.dumps(entry, ensure_ascii=False))
            return 0
        if command == "rendre":
            print(json.dumps(release(lock, option(args, "--par")), ensure_ascii=False))
            return 0
        if command == "liberer-perime":
            print(json.dumps(release_stale(lock, option(args, "--par"), option(args, "--motif")), ensure_ascii=False))
            return 0
    except Refus as e:
        print(f"REFUS : {e}", file=sys.stderr)
        return 1
    print(f"commande inconnue : {command}", file=sys.stderr)
    return 64


if __name__ == "__main__":
    sys.exit(main(sys.argv))
