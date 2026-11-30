"""Compression vérifiée des référentiels XMI de la génération 2 (décision de l'auteur du 08/11/2026 : place sur le disque).

Pour chaque sortie de run results/G2/<dossier>/<condition>/<nom>.json : le référentiel %LOCALAPPDATA%/cwmk-g2/<runs>-<condition>/<nom>.xmi
doit avoir l'empreinte SHA-256 enregistrée par le run (metadata.configuration.referentielSha256). Il est compressé en <nom>.xmi.gz
(gzip, niveau 9, date d'en-tête nulle et sans nom de fichier : deux compressions du même fichier donnent les mêmes octets), puis
décompressé et recontrôlé ; l'original n'est supprimé qu'après ce contrôle. L'empreinte de référence reste celle du XMI non compressé.
Un référentiel déjà compressé est seulement recontrôlé. Une empreinte différente arrête le script sans rien supprimer.
Rien n'est écrit sous %LOCALAPPDATA%/cwmk-e3 ni cwmk-e4 (règle 21) : le script refuse tout autre répertoire que cwmk-g2.

Usage : python -I scripts/g2_compresser.py <racine> <dossier de résultats> <préfixe des référentiels> [--journal <fichier>]
Exemple : results/G2/E2G2v2-blanc-3e56565 et runs-E2G2v2-blanc-3e56565. Fonction réutilisable : compress(xmi, sha256).
"""
import gzip
import hashlib
import io
import json
import os
import pathlib
import sys

WORK = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2"


def sha256_of(stream):
    h = hashlib.sha256()
    for chunk in iter(lambda: stream.read(1 << 20), b""):
        h.update(chunk)
    return h.hexdigest()


def gz_path(xmi):
    return xmi.with_name(xmi.name + ".gz")


def open_referential(xmi):
    """Flux binaire du référentiel, compressé ou non : à utiliser par les lecteurs. xmi peut aussi nommer le .xmi.gz lui-même."""
    xmi = pathlib.Path(xmi)
    if xmi.name.endswith(".xmi.gz"):
        return gzip.open(xmi, "rb")
    return open(xmi, "rb") if xmi.exists() else gzip.open(gz_path(xmi), "rb")


def referential_path(path):
    """Chemin .xmi d'un référentiel nommé par son .xmi ou par son .xmi.gz."""
    path = pathlib.Path(path)
    return path.with_name(path.name[:-3]) if path.name.endswith(".xmi.gz") else path


def referential_exists(xmi):
    xmi = referential_path(xmi)
    return xmi.exists() or gz_path(xmi).exists()


def read_referential_text(xmi):
    """Texte du référentiel, compressé ou non ; mêmes fins de ligne que Path.read_text(encoding="utf-8")."""
    with io.TextIOWrapper(open_referential(xmi), encoding="utf-8") as f:
        return f.read()


def referential_sha256(xmi):
    """Empreinte du référentiel non compressé, qu'il soit compressé ou non (celle qu'enregistre le run)."""
    with open_referential(xmi) as f:
        return sha256_of(f)


def list_referentials(directory):
    """Référentiels d'un répertoire, compressés ou non, nommés par leur chemin .xmi, triés ; un nom présent sous les deux formes
    n'est compté qu'une fois."""
    directory = pathlib.Path(directory)
    names = {x.name for x in directory.glob("*.xmi")} | {x.name[:-3] for x in directory.glob("*.xmi.gz")}
    return [directory / n for n in sorted(names)]


def compress(xmi, expected):
    """Compresse xmi en xmi.gz après contrôle de son empreinte ; rend (octets avant, octets après, statut)."""
    xmi = pathlib.Path(xmi)
    if WORK.resolve() not in xmi.resolve().parents:
        raise SystemExit(f"{xmi} : hors de {WORK}, refusé (règle 21)")
    gz = gz_path(xmi)
    if not xmi.exists():
        if not gz.exists():
            raise SystemExit(f"{xmi} : référentiel absent")
        with gzip.open(gz, "rb") as f:
            if sha256_of(f) != expected:
                raise SystemExit(f"{gz} : empreinte différente")
        return None, gz.stat().st_size, "déjà compressé, contrôlé"
    with open(xmi, "rb") as f:
        if sha256_of(f) != expected:
            raise SystemExit(f"{xmi} : empreinte différente de celle du run, rien n'est compressé")
    tmp = gz.with_name(gz.name + ".tmp")
    with open(xmi, "rb") as src, open(tmp, "wb") as raw:
        with gzip.GzipFile(filename="", mode="wb", fileobj=raw, compresslevel=9, mtime=0) as out:
            for chunk in iter(lambda: src.read(1 << 20), b""):
                out.write(chunk)
    with gzip.open(tmp, "rb") as f:
        if sha256_of(f) != expected:
            tmp.unlink()
            raise SystemExit(f"{tmp} : la décompression ne redonne pas le référentiel, original conservé")
    before = xmi.stat().st_size
    tmp.replace(gz)
    xmi.unlink()
    return before, gz.stat().st_size, "compressé"


def main(argv):
    args, journal = [], None
    rest = iter(argv[1:])
    for a in rest:
        if a == "--journal":
            journal = pathlib.Path(next(rest))
        else:
            args.append(a)
    root, results, prefix = pathlib.Path(args[0]), args[1], args[2]
    rows = []
    for f in sorted((root / results).glob("*/*.json")):
        run = json.loads(f.read_text(encoding="utf-8"))
        conf = run.get("metadata", {}).get("configuration", {})
        if "referentielSha256" not in conf:
            continue
        condition = f.parent.name
        xmi = WORK / f"{prefix}-{condition}" / f"{f.stem}.xmi"
        before, after, status = compress(xmi, conf["referentielSha256"])
        rows.append({"run": f"{condition}/{f.stem}", "referentiel": f"{prefix}-{condition}/{f.stem}.xmi.gz",
                     "sha256NonCompresse": conf["referentielSha256"], "octetsAvant": before, "octetsApres": after, "statut": status})
        print(f"{condition}/{f.stem} : {status}" + (f", {before} -> {after} octets" if before else ""))
    total_before = sum(r["octetsAvant"] or 0 for r in rows)
    total_after = sum(r["octetsApres"] for r in rows if r["octetsAvant"])
    print(f"{len(rows)} référentiels ; {total_before / 1e6:.1f} Mo -> {total_after / 1e6:.1f} Mo")
    if journal:
        out = json.loads(journal.read_text(encoding="utf-8")) if journal.exists() else {"lots": []}
        out["lots"].append({"resultats": results, "prefixe": prefix, "referentiels": rows,
                            "octetsAvant": total_before, "octetsApres": total_after})
        journal.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main(sys.argv)
