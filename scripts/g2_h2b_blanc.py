"""Lot H2-B, contrôles de l'essai à blanc sur 2013 (§5.4, §6.1 et §7 de docs/G2-criteres-H2B.md), en lecture seule.

1. Non-régression de B3 (§5.4) : sans l'option, C2 de la campagne d'essai (S2, graine 10, cycles 1 à 8) redonne à l'identique les
   décisions des cycles 1 à 8 du référentiel conservé d'E2G2v2 (objet, cycle, statut, motif).
2. sansVar : valeur étiquetée reinjection:sansVariablesAcquises dans le référentiel, clé sansVariablesAcquises dans les métadonnées.
3. Réplique AA2 (§6.1) : nom en -r2, graine maîtresse décalée de 500 000 × 2 par rapport à C2, et référentiels conservés d'E2G2v2
   inchangés (empreinte du flux décompressé égale à celle qu'enregistre leur sortie).
4. Mutations du §7 sur B2 (« avec » remplacé par « sans » ; délai ajouté à « avec ») : le critère doit changer de lecture.
5. Choix de N pour B2 : demi-largeur de l'intervalle de log MG' et lecture sur les N premiers blocs, de 10 à 300 blocs (second passage
   à 300 blocs, décision de l'auteur) ; premier passage à 30 blocs gardé sous E2G2v2-H2B-B2-blanc-30blocs.json.
Écrit results/G2/E2G2v2-H2B-blanc-controles.json. Usage : python -I scripts/g2_h2b_blanc.py [<racine>]. Python standard.
"""
import copy
import datetime
import gzip
import hashlib
import importlib.util
import json
import os
import pathlib
import subprocess
import sys

BASE = pathlib.Path(os.environ.get("LOCALAPPDATA", "/tmp")) / "cwmk-g2"


def module(name, path):
    spec = importlib.util.spec_from_file_location(name, path)
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m


def decisions(fonds, path, last):
    """Décisions (objet, cycle, statut, motif) des cycles 1 à last d'un référentiel compressé."""
    with gzip.open(path, "rb") as f:
        names, _, _, decs = fonds.read(f)
    out = set()
    for name, ref, cycle, status, reason in decs:
        if cycle <= last:
            out.add((names[int(ref.lstrip("/"))], cycle, status, reason))
    return out


def stream_sha(path):
    h = hashlib.sha256()
    with gzip.open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    root = pathlib.Path(argv[1]).resolve() if len(argv) > 1 else pathlib.Path(__file__).resolve().parent.parent
    commit = subprocess.run(["git", "-C", str(root), "rev-parse", "--short", "HEAD"], capture_output=True, text=True).stdout.strip()
    dirty = bool(subprocess.run(["git", "-C", str(root), "status", "--porcelain", "--", ".", ":(exclude)results"], capture_output=True,
                                text=True).stdout.strip())
    fonds = module("g2_h2b_fonds", root / "scripts/g2_h2b_fonds.py")
    gen = module("generer_h2b", root / "results/G2/rapport-H2B/generer_h2b.py")
    g2 = root / "results/G2"
    out = {"metadata": {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": commit,
                        "arbreModifieHorsResults": dirty, "python": sys.version.split()[0], "ecart": "D5-63"}}

    # 1. Non-régression.
    essai = decisions(fonds, BASE / "runs-E2G2v2-H2B-blanc-C2/S2-M0-g10.xmi.gz", 8)
    gele = decisions(fonds, BASE / "runs-E2G2v2-C2/S2-M0-g10.xmi.gz", 8)
    out["nonRegression"] = {"decisionsEssai": len(essai), "decisionsGelees": len(gele), "identiques": essai == gele,
                            "seulementEssai": sorted(map(list, essai - gele))[:20], "seulementGele": sorted(map(list, gele - essai))[:20]}

    # 2. sansVar.
    with gzip.open(BASE / "runs-E2G2v2-H2B-blanc-sansVar/S2-M0-g10.xmi.gz", "rb") as f:
        text = f.read().decode("utf-8")
    run_sv = json.loads((g2 / "E2G2v2-H2B-blanc/sansVar/S2-M0-g10.json").read_text(encoding="utf-8"))
    run_c2 = json.loads((g2 / "E2G2v2-H2B-blanc/C2/S2-M0-g10.json").read_text(encoding="utf-8"))
    run_aa = json.loads((g2 / "E2G2v2-H2B-blanc/AA2/S2-M0-g10-r2.json").read_text(encoding="utf-8"))
    with gzip.open(BASE / "runs-E2G2v2-H2B-blanc-C2/S2-M0-g10.xmi.gz", "rb") as f:
        text_c2 = f.read().decode("utf-8")
    out["sansVar"] = {"etiquetteReferentiel": 'tag="reinjection:sansVariablesAcquises" value="true"' in text,
                      "etiquetteAbsenteDeC2": "sansVariablesAcquises" not in text_c2,
                      "metadonnee": run_sv["metadata"]["configuration"].get("sansVariablesAcquises"),
                      "metadonneeAbsenteDeC2": "sansVariablesAcquises" not in run_c2["metadata"]["configuration"]}

    # 3. Réplique AA2 et référentiels conservés.
    m_c2, m_aa = run_c2["metadata"]["configuration"]["masterSeed"], run_aa["metadata"]["configuration"]["masterSeed"]
    unchanged = {}
    for cond, name in (("C2", "S2-M0-g10"), ("AA", "S2-M0-g10-r1")):
        stored = json.loads((g2 / "E2G2v2" / cond / f"{name}.json").read_text(encoding="utf-8"))
        expected = stored["metadata"]["configuration"]["referentielSha256"]
        unchanged[f"{cond}/{name}"] = stream_sha(BASE / f"runs-E2G2v2-{cond}" / f"{name}.xmi.gz") == expected
    out["replique"] = {"nom": run_aa["metadata"]["configuration"]["referentiel"].endswith("S2-M0-g10-r2.xmi"),
                       "replica": run_aa["metadata"]["configuration"]["replica"], "decalageGraine": m_aa - m_c2,
                       "decalageAttendu": 500_000 * 2, "referentielsConservesInchanges": unchanged}

    # 4. Mutations du §7 sur B2 et B3.
    b2 = json.loads((g2 / "E2G2v2-H2B-B2-blanc.json").read_text(encoding="utf-8"))
    observed = gen.b2(b2)["lecture"]
    same = copy.deepcopy(b2)
    for units in same["mesures"].values():
        for u in units:
            u["temps"]["avec"] = list(u["temps"]["sans"])
    delayed = copy.deepcopy(b2)
    for units in delayed["mesures"].values():
        for u in units:
            u["temps"]["avec"] = [1.5 * x for x in u["temps"]["avec"]]
    out["mutationsB2"] = {"observee": observed, "avecRemplaceParSans": gen.b2(same)["lecture"],
                          "delaiDeMoitieSurAvec": gen.b2(delayed)["lecture"]}
    out["choixN"] = gen.choose_n(b2)
    # Second passage à 300 blocs (décision de l'auteur, « Oui, 300 blocs ») : demi-largeur du témoin et lecture sur les N premiers blocs.
    blocks = min(len(u["temps"]["sans"]) for units in b2["mesures"].values() for u in units)
    choices = tuple(n for n in (10, 20, 30, 50, 100, 200, 300) if n <= blocks)
    saved = gen.N_CHOICES
    gen.N_CHOICES = choices
    try:
        out["choixNEtendu"] = gen.choose_n(b2)
    finally:
        gen.N_CHOICES = saved
    readings = {}
    for n in choices:
        cut = copy.deepcopy(b2)
        for units in cut["mesures"].values():
            for u in units:
                u["temps"] = {c: x[:n] for c, x in u["temps"].items()}
        v = gen.b2(cut)
        readings[str(n)] = {"lecture": v["lecture"], **{p: {"MG": pv["MG"], "MGprime": pv["MGprime"]}
                                                        for p, pv in v["presentations"].items()}}
    out["lectureSelonN"] = readings
    thirty = g2 / "E2G2v2-H2B-B2-blanc-30blocs.json"
    if thirty.exists():
        out["premierPassage30Blocs"] = {"lecture": gen.b2(json.loads(thirty.read_text(encoding="utf-8")))["lecture"],
                                        "choixN": gen.choose_n(json.loads(thirty.read_text(encoding="utf-8")))}
    # Mutation du §7 sur B3 : signe de Δ inversé (valeurs du générateur en mode essai) ; la lecture doit changer.
    valeurs = root / "results/G2/rapport-H2B/generated-blanc/valeurs-h2b.json"
    if valeurs.exists():
        b3 = json.loads(valeurs.read_text(encoding="utf-8"))["S2"]["B3"]
        out["mutationB3"] = {"observee": b3["lecture"], "delta": b3["delta"], "plancher": b3["plancher"],
                             "signeInverse": gen.b3_reading(-b3["delta"], 1 - b3["pBootstrap"], -b3["ic95"][0], b3["plancher"]),
                             "deltaDoubleSansPlancherDepasse": gen.b3_reading(2 * b3["delta"], b3["pBootstrap"], 2 * b3["ic95"][1],
                                                                              b3["plancher"])}
    target = g2 / "E2G2v2-H2B-blanc-controles.json"
    target.write_text(json.dumps(out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({k: v for k, v in out.items() if k != "metadata"}, ensure_ascii=False, indent=1)[:3000])
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
