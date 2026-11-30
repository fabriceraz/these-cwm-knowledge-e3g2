"""Contrôle de D5-25 (E-17) dans un référentiel de la génération 2 : politiques de κ_t, et politique désignée par chaque décision
selon son niveau d'entrée.

Attendu sous le lot R sans le lot Q (ablation « sans Q » d'E3G2), avec g2.traces : une décision de niveau tbox désigne
theta<p>-logical (θ_rej = 0,5 ; θ_acc = 0,98, C5-11), p étant la position de la chaîne dans κ_t ; une décision de niveau abox désigne
theta-assertion ; les autres niveaux, theta<p>. Hors du lot R, κ_t n'a pas de politique logique et toute décision non abox désigne
theta<p>. Le script ne s'applique pas sous le lot Q, où chaque famille a sa politique (D5-22).

Usage : python -I scripts/g2_controle_politique_logique.py <référentiel.xmi> [R-sans-Q]
Avec R-sans-Q, le run est déclaré sous le lot R sans le lot Q : une décision tbox doit désigner theta<p>-logical, même si κ_t n'en a
pas (c'est le défaut corrigé par D5-25, que le contrôle doit pouvoir voir).
Sortie : politiques logiques, κ_1 et κ_8, décomptes (niveau, politique) et désignations inattendues ; code de retour 0 si aucune.
"""
import collections
import importlib.util
import pathlib
import re
import sys
import xml.etree.ElementTree as ET


def _referentials():
    """scripts/g2_compresser.py, chargé par son chemin : python -I n'ajoute pas scripts/ au chemin des modules. Ses lecteurs ouvrent
    un référentiel .xmi ou, à défaut, son .xmi.gz (compression vérifiée, décision de l'auteur du 08/11/2026)."""
    spec = importlib.util.spec_from_file_location("g2_compresser", pathlib.Path(__file__).resolve().with_name("g2_compresser.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


REF = _referentials()


def local(tag):
    return tag.split("}")[-1]


def main():
    sys.stdout.reconfigure(encoding="utf-8")  # python -I ignore PYTHONIOENCODING
    with REF.open_referential(sys.argv[1]) as f:
        kids = list(ET.parse(f).getroot())
    declared = len(sys.argv) > 2 and sys.argv[2] == "R-sans-Q"

    def at(ref):
        return kids[int(ref.strip("/"))]

    kappa = {}
    for e in kids:
        if local(e.tag) == "LearningConfiguration":
            kappa[int(e.get("cycle"))] = [at(r).get("name") for r in e.get("policies", "").split()]
    logical = {e.get("name"): (e.get("rejectThreshold"), e.get("acceptThreshold"), e.get("stabilityThreshold"), e.get("window"))
               for e in kids if local(e.tag) == "ReinjectionPolicy" and e.get("name", "").endswith("-logical")}
    print("politiques logiques (θ_rej, θ_acc, r, w) :", logical)
    print("κ_1 :", kappa.get(1), " κ_8 :", kappa.get(8))
    pairs = collections.Counter()
    wrong = collections.Counter()
    for e in kids:
        if local(e.tag) != "ReinjectionDecision":
            continue
        t = int(e.get("cycle"))
        level = e.get("entryLevel", "tbox")  # littéral par défaut, qu'EMF n'écrit pas
        policy = at(e.get("policy")).get("name")
        chain = next(p for p in kappa[t] if re.fullmatch(r"theta\d", p))
        if level == "tbox" and (declared or chain + "-logical" in kappa[t]):
            expected = chain + "-logical"
        else:
            expected = "theta-assertion" if level == "abox" else chain
        pairs[(level, re.sub(r"\d", "<p>", policy))] += 1
        if policy != expected:
            wrong[(level, policy, expected)] += 1
    print("décisions (niveau, politique) :", dict(pairs))
    print("désignations inattendues :", dict(wrong) if wrong else 0)
    sys.exit(1 if wrong else 0)


if __name__ == "__main__":
    main()
