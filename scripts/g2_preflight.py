"""Contrôle avant lancement (charte d'orchestration, docs/G2-orchestration.md, porte P6).

Avant toute campagne ou tout essai à blanc, chaque point bloquant doit être vert ; sinon rien n'est lancé. Les points :
  arbre_propre          état de l'arbre au sens des runs (RunMetadata : git status --porcelain -- . hors results et models/generated) ;
  worktrees_internes    aucun worktree dans la copie principale (un worktree ignoré par git n'est qu'un avertissement) ;
  classes_a_jour        chaque source Java et chaque ressource de modules/*/src/main a sa classe ou sa copie, plus récente ;
  cwm_intact            models/cwm identique à E1-final (règle 1) ;
  code_gele             modules, models, config et pom.xml identiques au commit du code gelé de la campagne (ou les chemins propres
                        à la campagne, code_paths, avec exclusions de git « :(exclude)… ») ;
  criteres_geles        fichier des critères marqué gelé et inchangé depuis le commit du gel ;
  scripts_verdict       scripts d'analyse et de verdict présents et suivis par git (porte P5) ;
  donnees               bases de départ présentes (lecture seule de cwmk-e3, règle 21) ;
  java                  JAVA_HOME/bin/java et chaque entrée de G2_CP existent ;
  machine_libre         verrou libre et aucune JVM active (scripts/g2_verrou.py) ;
  disque, ram           espace libre au-dessus du seuil de la campagne.

Usage : python -I scripts/g2_preflight.py <campagne> [--sortie <fichier.json>] [--ram-min <Go>] [--racine <copie>]
Code de retour : 0 si tous les points bloquants sont verts, 1 sinon. Python standard. La fonction check() reçoit sa configuration et ses
sondes en paramètres : scripts/test_g2_preflight.py l'éprouve sur un dépôt construit.
"""
import datetime
import importlib.util
import json
import os
import pathlib
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCAL = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp"))
CODE_PATHS = ["modules", "models", "config", "pom.xml"]
FROZEN_CODE = "ff49188"  # D5-36 : code des campagnes E2G2v2, E3G2 et E2G2v2-S0 ; aucune modification jusqu'à la dernière (charte, règle R3)
V2 = ("docs/G2-criteres-v2.md", "40e29b1", "Gelé le")
E3G2 = ("docs/G2-criteres.md", "fdd9a2b", "Section 4 gelée le")
# E2G2v2-I : critères gelés le 07/11/2026 (dcb9d60) et révisés par D5-20 (3e56565), marque « Gelés le » ; inchangés depuis 3e56565.
INFERENCE = ("docs/G2-criteres-inference.md", "3e56565", "Gelés le")
# Code d'E2G2v2-I (D5-46) : ff49188 sur tout ce que charge G2Inference. Les modules d'E4G2 (audit, mutation, experiments-e4) et sa
# configuration de mutations, modifiés après ff49188, ne sont ni des dépendances d'experiments-e3 ni lus par le lanceur : exclus.
INFERENCE_CODE_PATHS = ["modules", ":(exclude)modules/audit", ":(exclude)modules/mutation", ":(exclude)modules/experiments-e4", "models",
                        "config", ":(exclude)config/mutations-e4g2.json", "pom.xml"]
H2B_CODE = "66cc550"
H2B = ("docs/G2-criteres-H2B.md", "7e9dd04", "Gelés le")
H2B_SCRIPTS = ["results/G2/rapport-H2B/generer_h2b.py", "scripts/g2_h2b_fonds.py", "scripts/G2H2bTemps.java"]
CAMPAIGNS = {
    "E2G2v2": dict(code=FROZEN_CODE, criteria=V2, scripts=["scripts/g2_verdict_e2g2v2.py", "scripts/g2_k2qualite.py"], disk=6,
                   data=[]),
    "E2G2v2-S0": dict(code=FROZEN_CODE, criteria=V2, scripts=["scripts/g2_verdict_e2g2v2.py", "scripts/g2_k2qualite.py"], disk=6,
                      data=["cwmk-e3/h2/S0-g0-w1"]),
    "E3G2": dict(code=FROZEN_CODE, criteria=E3G2, scripts=["scripts/g2_q4v.py", "scripts/g2_verdict_e3g2.py"], disk=10,
                 data=["cwmk-e3/h2/S0-g0-w1", "cwmk-e3/h2/S4-g0-w1"] + [f"cwmk-g2/h2/S2-g{g}" for g in range(15, 20)]),
    # Sorties d'E2G2v2-I : quelques Mo de JSON (120 états, 35 concepts) ; seuil de disque pour les fichiers temporaires de H2 et les journaux.
    "E2G2v2-I": dict(code=FROZEN_CODE, code_paths=INFERENCE_CODE_PATHS, criteria=INFERENCE,
                     scripts=["scripts/g2_inference.py", "scripts/g2_bayes.py"], disk=2,
                     data=[f"cwmk-g2/{kind}/S2-g{g}" for kind in ("h2", "data") for g in range(10, 15)]),
    "E2G2v2-blanc": dict(code=None, criteria=None, scripts=[], disk=4, data=["cwmk-e3/h2/S0-g0-w1"]),
    "E3G2-blanc": dict(code=None, criteria=None, scripts=[], disk=4, data=["cwmk-e3/h2/S0-g0-w1"]),
    # D5-63 : essai à blanc du lot H2-B sur 2013 (S2, graine 10). Les campagnes E2G2v2-H2B et E2G2v2-S0-H2B entrent ici au gel de
    # docs/G2-criteres-H2B.md, avec le commit du code et celui du gel.
    "E2G2v2-H2B-blanc": dict(code=None, criteria=None, scripts=[], disk=4, data=["cwmk-g2/h2/S2-g10", "cwmk-g2/data/S2-g10"]),
    # D5-63 : code du lot H2-B au commit 66cc550 (modules inchangés depuis) ; critères gelés au commit 7e9dd04.
    "E2G2v2-H2B": dict(code=H2B_CODE, criteria=H2B, scripts=H2B_SCRIPTS, disk=6,
                       data=[f"cwmk-g2/{kind}/S2-g{g}" for kind in ("h2", "data") for g in range(10, 15)]),
    "E2G2v2-S0-H2B": dict(code=H2B_CODE, criteria=H2B, scripts=H2B_SCRIPTS, disk=6, data=["cwmk-e3/h2/S0-g0-w1"]),
}
RAM_MIN_GB = 6.0


def git(root, *args):
    return subprocess.run(["git", "-C", str(root), *args], capture_output=True, text=True, encoding="utf-8", errors="replace")


def lock_module():
    spec = importlib.util.spec_from_file_location("g2_verrou", pathlib.Path(__file__).resolve().with_name("g2_verrou.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


# ---------------------------------------------------------------------------------------------------------------------- points


def tree_clean(root):
    out = git(root, "status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated").stdout.strip()
    return not out, out.splitlines()[:10]


def inner_worktrees(root):
    top = pathlib.Path(git(root, "rev-parse", "--show-toplevel").stdout.strip()).resolve()
    blocking, ignored = [], []
    for line in git(root, "worktree", "list", "--porcelain").stdout.splitlines():
        if not line.startswith("worktree "):
            continue
        path = pathlib.Path(line[len("worktree "):]).resolve()
        if path == top or top not in path.parents:
            continue
        (ignored if git(top, "check-ignore", "-q", str(path)).returncode == 0 else blocking).append(str(path))
    return blocking, ignored


def stale_classes(root):
    """Sources (ou ressources) sans classe (ou copie) au moins aussi récente dans target/classes."""
    stale = []
    for module in sorted((root / "modules").glob("*/")):
        target = module / "target" / "classes"
        for kind, suffix in (("java", ".class"), ("resources", None)):
            base = module / "src" / "main" / kind
            if not base.is_dir():
                continue
            for src in base.rglob("*"):
                if not src.is_file() or src.name == "package-info.java":
                    continue
                rel = src.relative_to(base)
                built = target / (rel.with_suffix(suffix) if suffix else rel)
                if not built.exists() or built.stat().st_mtime < src.stat().st_mtime:
                    stale.append(str(src.relative_to(root)).replace("\\", "/"))
    return stale


def same_as(root, commit, paths):
    existing = [p for p in paths if p.startswith(":(") or (root / p).exists()]  # « :(exclude)… » : spécification de chemins de git
    r = git(root, "diff", "--quiet", commit, "HEAD", "--", *existing)
    return r.returncode == 0, git(root, "diff", "--stat", commit, "HEAD", "--", *existing).stdout.strip().splitlines()[-1:]


def tracked(root, path):
    return git(root, "ls-files", "--error-unmatch", path).returncode == 0


def check(root, campaign, cfg, probes, ram_min=RAM_MIN_GB):
    """Rend la liste des points : {id, ok, bloquant, detail}. probes : verrou (code, verrou, jvm), ram (Go), disque (Go), env."""
    points = []

    def point(pid, ok, detail, blocking=True):
        points.append({"id": pid, "ok": bool(ok), "bloquant": blocking, "detail": detail})

    ok, lines = tree_clean(root)
    point("arbre_propre", ok, lines or "propre")
    blocking, ignored = inner_worktrees(root)
    point("worktrees_internes", not blocking, blocking or "aucun")
    if ignored:
        point("worktrees_internes_ignores", False, ignored, blocking=False)
    stale = stale_classes(root)
    point("classes_a_jour", not stale, stale[:10] or "à jour")
    if git(root, "rev-parse", "-q", "--verify", "E1-final").returncode == 0:
        ok, stat = same_as(root, "E1-final", ["models/cwm"])
        point("cwm_intact", ok, stat or "identique à E1-final")
    else:
        point("cwm_intact", False, "étiquette E1-final absente")
    if cfg["code"]:
        ok, stat = same_as(root, cfg["code"], cfg.get("code_paths", CODE_PATHS))
        point("code_gele", ok, stat or f"identique à {cfg['code']}")
    if cfg["criteria"]:
        path, frozen, marker = cfg["criteria"]
        text = (root / path).read_text(encoding="utf-8") if (root / path).exists() else ""
        unchanged, stat = same_as(root, frozen, [path]) if text else (False, ["absent"])
        point("criteres_geles", marker in text and unchanged,
              f"{path} : marque {'présente' if marker in text else 'absente'}, {'inchangé' if unchanged else 'modifié'} depuis {frozen}")
    missing = [s for s in cfg["scripts"] if not (root / s).exists() or not tracked(root, s)]
    point("scripts_verdict", not missing, missing or "présents et suivis")
    absent = [d for d in cfg["data"] if not (probes["local"] / d).exists()]
    point("donnees", not absent, absent or "présentes")
    java = pathlib.Path(probes["env"].get("JAVA_HOME", "")) / "bin" / ("java.exe" if os.name == "nt" else "java")
    cp = [p for p in probes["env"].get("G2_CP", "").split(os.pathsep) if p]
    bad = [p for p in cp if not pathlib.Path(p).exists()]
    point("java", java.exists() and cp and not bad, {"java": str(java), "entreesAbsentes": bad[:5], "entrees": len(cp)})
    code, current, running = probes["verrou"]
    point("machine_libre", code == 0, {"verrou": current, "jvmActives": running})
    point("disque", probes["disque"] >= cfg["disk"], f"{probes['disque']:.1f} Go libres, seuil {cfg['disk']} Go")
    point("ram", probes["ram"] >= ram_min, f"{probes['ram']:.1f} Go libres, seuil {ram_min} Go")
    return points


def main(argv):
    args = argv[1:]
    if not args or args[0] not in CAMPAIGNS:
        print(f"campagne attendue parmi {sorted(CAMPAIGNS)}", file=sys.stderr)
        return 64
    campaign = args[0]
    ram_min = float(args[args.index("--ram-min") + 1]) if "--ram-min" in args else RAM_MIN_GB
    # --racine : la copie à contrôler (par défaut celle qui contient ce script) ; sert à éprouver le script depuis un worktree.
    root = pathlib.Path(args[args.index("--racine") + 1]).resolve() if "--racine" in args else ROOT
    lock = lock_module()
    probes = {"verrou": lock.state(lock.lock_path()), "ram": lock.free_ram_gb(), "disque": lock.free_disk_gb(LOCAL),
              "env": dict(os.environ), "local": LOCAL}
    points = check(root, campaign, CAMPAIGNS[campaign], probes, ram_min)
    green = all(p["ok"] for p in points if p["bloquant"])
    report = {"campagne": campaign, "date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "racine": str(root),
              "commit": git(root, "rev-parse", "HEAD").stdout.strip(), "vert": green, "points": points}
    for p in points:
        flag = "OK    " if p["ok"] else ("ÉCHEC " if p["bloquant"] else "AVERT ")
        print(f"{flag}{p['id']:28} {json.dumps(p['detail'], ensure_ascii=False)[:150]}")
    print("VERT : lancement permis" if green else "ROUGE : lancement refusé")
    if "--sortie" in args:
        out = pathlib.Path(args[args.index("--sortie") + 1])
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps(report, ensure_ascii=False, indent=2, default=str) + "\n", encoding="utf-8")
    return 0 if green else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
