"""Lanceur unique des expériences E1 à E4 et de la génération 2 : catalogue, classpath, verrou, vérification.

Le catalogue (CATALOGUE) donne, pour chaque sous-expérience des protocoles, ses étapes dans l'ordre : classes Java (avec leurs
propriétés), scripts Python, générateurs de rapports. Il reprend les lanceurs existants sans les modifier ; il y ajoute les chaînes
qui n'existaient qu'en commandes notées dans les messages de commit (extractions de Q6u des lots 3 et H2-B, fonds de s6).

  liste                          le catalogue, en Markdown, sur la sortie standard ;
  classpath                      compile tous les modules hors ligne (mvn -o compile, sans install : le dépôt Maven local, que
                                 les campagnes partagent, n'est pas réécrit) et écrit le classpath de cette version du code ;
  lancer <id> [--etape k]        exécute une entrée du catalogue (verrou de la machine pris pour les étapes Java) ;
  verifier --niveau 0|1|2        vérifie les lanceurs, du plus léger au plus lourd :
      0  chaque fichier du catalogue existe ; chaque script Python se compile ; les épreuves Python passent ;
      1  le classpath se construit ; chaque classe exécutable se charge ; les générateurs de rapports redonnent leurs sorties
         (comparées aux sorties commitées, champs variables exclus) ;
      2  les lanceurs légers tournent pour de bon (E1, et les volets courts d'E2 à E4 et de la génération 2, dont un run de
         8 cycles d'E2G2v2 et d'E3G2), %LOCALAPPDATA% redirigé vers un dossier de vérification : rien n'est écrit dans
         cwmk-e3, cwmk-e4 ni cwmk-g2, et seule la base de S0 d'E3 est lue (copiée, comme le fait g2_campagne.py) ;
         les sorties sont comparées aux sorties commitées.
     À lancer dans un dossier de travail isolé (git worktree) : les niveaux 1 et 2 réécrivent des sorties de results/, comparées puis
     rétablies (git checkout) à la fin ; chaque sortie qui diffère est d'abord copiée hors du dépôt. Les différences sont classées
     (environnement, temps, ordre, empreintes d'entrée, contenu) ; une différence de contenu est rapprochée des explications
     connues (EXPLANATIONS), sinon déclarée inexpliquée. Les rapports vont dans results/G2/verification-lanceurs/.
  rapport                        synthèse en Markdown des derniers rapports de vérification (RAPPORT-lanceurs.md).
  versions                       version figée de chaque étape (TEMOINS) : le commit du code qui a produit sa sortie commitée,
                                 lu dans les métadonnées de cette sortie ; tableau sur la sortie standard, versions-figees.json.

Version figée. Le code a continué d'évoluer après chaque campagne : une étape rejouée sur la version courante peut ne plus redonner
sa sortie commitée (E1.1 depuis D2-6), ou ne plus tourner (E41Validation depuis b1e8227). Sa version figée est le commit inscrit dans
les métadonnées de sa sortie témoin (gitCommit, commit, codeCommit), ou, pour un générateur qui n'en inscrit pas, le commit qui a versé
cette sortie au dépôt ; le tableau dit lequel, et si l'arbre était modifié lors de la production.
  lancer <id> --figee            rejoue les étapes rejouables de l'entrée à leurs versions figées ;
  verifier --niveau 2 --figee    rejoue les étapes du niveau 2 à leurs versions figées ;
  verifier --niveau 1 --figee    rejoue les générateurs de rapports à leurs versions figées.
Les autres étapes (campagnes, audits, verdicts) lisent ou écrivent les dossiers des campagnes : leur version figée est donnée, et elles
ne sont pas rejouées. Chaque version est extraite dans un worktree détaché, allégé pour le niveau 2 (sans les sorties lourdes de
results/, que ces étapes ne lisent pas), complet pour les générateurs ; les CSV d'OULAD, non suivis, y sont des liens physiques vers
ceux de cette copie, contrôlés par data/oulad/SHA256SUMS après le jeu. Elle est compilée hors ligne, jouée avec %LOCALAPPDATA% redirigé,
puis retirée. Les fichiers écrits par le jeu sont comparés aux sorties
commitées de la version courante (HEAD) et ceux qui diffèrent sont gardés hors du dépôt. Une version n'est jouée que si le disque a la
place qu'elle demande ; une étape est arrêtée si l'espace libre passe sous un plancher, et c'est rapporté.

Usage : python -I scripts/lancer.py liste
        python -I scripts/lancer.py versions
        python -I scripts/lancer.py classpath --java-home <JDK 21> --mvn <mvn>
        python -I scripts/lancer.py lancer e1.7 --java-home <JDK 21> --mvn <mvn> [--figee --local <dossier>]
        python -I scripts/lancer.py verifier --niveau 2 --local <dossier> --java-home <JDK 21> --mvn <mvn> [--seulement e1.1,e1.2] [--seul]
        python -I scripts/lancer.py verifier --niveau 2 --figee --local <dossier> [--seulement 'e1.*,g2-e3g2-run'] [--figees <dossier>]
        python -I scripts/lancer.py rapport
Python standard.
"""
import argparse
import collections
import csv
import fnmatch
import functools
import io
import xml.etree.ElementTree as ET
import datetime
import hashlib
import json
import os
import pathlib

import re
import shutil
import subprocess
import sys
import tempfile
import time

ROOT = pathlib.Path(__file__).resolve().parent.parent
REAL_LOCAL = pathlib.Path(os.environ.get("LOCALAPPDATA", tempfile.gettempdir()))
P1, P2, P3, P4 = ("mg.univfianar.these.cwmk.experiments.", "mg.univfianar.these.cwmk.experiments.e2.",
                  "mg.univfianar.these.cwmk.experiments.e3.", "mg.univfianar.these.cwmk.experiments.e4.")
SINGLE = ["-Doracle.single=true", "-Dg2.ontologie=v2"]
TRACES = ["-Dg2.traces=true"]
AUDIT = ["-De4.auditTraces=true"]  # E4 (règle 26) : extension B1 à B8, comme dans scripts/e4_*.py
VOLATILE = re.compile(r"(?i)(date|timestamp|gitcommit|commit$|worktree|arbre|java$|^os$|toolversions|secondes|seconds|duree|duration|ms$|nanos|"
                      r"cpu|memoire|mio$|heap|tas|elapsed|temps|timing|pic|^python$|^machine$|liste$|travail$|racine$)")


def J(cls, *args, props=(), xmx="3g"):
    """Étape Java : classe, arguments (« {racine} » remplacé par la racine), propriétés."""
    return {"java": cls, "args": list(args), "props": list(props), "xmx": xmx}


def PY(path, *args, cwd=None, lock=None, jvm=1):
    """Étape Python (python -I), lancée depuis la racine ou depuis cwd (relatif à la racine). lock : « self », le script prend lui-même
    le verrou de la machine (g2_campagne.py) ; « held », il exige qu'il soit tenu par le nom donné à --par, pour jvm JVM ; None : sans
    verrou. Arguments remplacés à l'exécution : {racine}, {cwmk-g2}, {par}, {jeu:<motif>} (fichiers du motif, triés) et
    {groupes:<sortie>} (« groupe=motif » inscrits dans une sortie de g2_strates_e4g2.py)."""
    return {"py": path, "args": list(args), "cwd": cwd, "lock": lock, "jvm": jvm}


def NOTE(text):
    return {"note": text}


AT_E4_FINAL = ("Lit la sortie du rejoueur au format d'E4-final ; depuis b1e8227 le rejoueur suit le format d'E4G2 : "
               "à jouer à sa version figée (lancer <entrée> --figee).")

# Chaque entrée : expérience, titre, étapes, et la partie jouée au niveau 2 (indices d'étapes), si elle est légère.
CATALOGUE = {
    # ------------------------------------------------------------------------------------------------ E1 (chapitre 4)
    "e1.0": ("E1", "Phase 0 : inventaire du CWM et de l'outillage", [J(P1 + "Phase0Inventory", "{racine}")], [0]),
    "e1.1": ("E1", "Conservativité structurelle (prop. 4.2)", [J(P1 + "E11Conservativity", "{racine}")], [0]),
    "e1.2": ("E1", "Non-régression (déf. 4.7)", [J(P1 + "E12NonRegression", "{racine}")], [0]),
    "e1.3": ("E1", "Invariants OCL (section 4.4)", [J(P1 + "E13Invariants", "{racine}")], [0]),
    "e1.4": ("E1", "Aller-retour OWL 2 et couche Knowledge (prop. 4.5 (i))", [J(P1 + "E14RoundTripOwl", "{racine}")], [0]),
    "e1.5": ("E1", "Transformations CWM et couche Knowledge (prop. 4.5 (ii))", [J(P1 + "E15Transformations", "{racine}")], [0]),
    "e1.6": ("E1", "Sémantique des correspondances (prop. 4.1, 4.4), coûts répétés",
             [J(P1 + "E16Concordance", "{racine}"), J(P1 + "E16CostRepetitions", "{racine}"),
              J(P1 + "E16CostRepetitions", "{racine}", props=["-De16.variant=index"])], [0]),
    "e1.7": ("E1", "Illustration de la section 4.6", [J(P1 + "E17Illustration", "{racine}")], [0]),
    "e1.8": ("E1", "Outils hérités du CWM ; génération du code de la couche (D-41)",
             [J(P1 + "E18CodeGeneration", "{racine}"), J(P1 + "E18LegacyTools", "{racine}")], [1]),
    "e1.9": ("E1", "Tests par propriétés", [J(P1 + "E19PropertyTests", "{racine}")], [0]),
    "e1.rapport": ("E1", "Tableaux, chiffres et rapport d'E1 ; compléments de la génération 2",
                   [PY("results/rapport/generer_tables.py"), PY("generer_rapport_e1.py", cwd="results/rapport"),
                    PY("results/G2/rapport-E1/generer_complements_e1.py")], None),
    # ------------------------------------------------------------------------------------------------ E2 (chapitre 5)
    "e2.0p": ("E2", "Phase 0 : inventaire et reprise", [J(P2 + "E2Phase0", "{racine}"), PY("scripts/e2_phase0_reconstruction.py")], None),
    "e2.0": ("E2", "Métamodèle Learning et Reinjection (figure 5.2)", [J(P2 + "E20Metamodel", "{racine}")], [0]),
    "e2.1": ("E2", "Conservativité (cor. 5.7) et invariants des codes 5.1 à 5.4",
             [J(P2 + "E21Conservativity", "{racine}"), J(P2 + "E21Invariants", "{racine}"), PY("scripts/e2_relance_e1.py")], [0, 1]),
    "e2.2": ("E2", "Garanties de la politique (tests par propriétés)", [J(P2 + "E22PropertyTests", "{racine}")], None),
    "e2.3": ("E2", "Stratégies s1 à s6 et charge W", [J(P2 + "E23Strategies", "{racine}")], None),
    "e2.4": ("E2", "Expérience principale (C0, C1, C2) et verdicts ; E2.5, ablations",
             [NOTE("Chaîne complète : bash scripts/campagne-E2-4-5.sh (fait mvn install : à lancer seul sur la machine)."),
              J(P2 + "E24Main", "{racine}"), J(P2 + "E24Analysis", "{racine}"), PY("scripts/e2_dispersion_temps.py")], None),
    "e2.6": ("E2", "Déroulé réel de la section 5.6", [J(P2 + "E26Illustration", "{racine}")], [0]),
    "e2.7": ("E2", "Traçabilité", [J(P2 + "E27Traces", "{racine}")], None),
    "e2.8": ("E2", "Sensibilité à θ", [NOTE("Chaîne : bash scripts/campagne-E2-6-8.sh."), J(P2 + "E28Sensitivity", "{racine}")], None),
    "e2.rapport": ("E2", "Rapport d'E2", [PY("generer_rapport_e2.py", cwd="results/E2/rapport")], None),
    # ------------------------------------------------------------------------------------------------ E3 (chapitre 6)
    "e3.0p": ("E3", "Phase 0 : reprise, inventaire, essai à blanc",
              [J(P3 + "E3Phase0Inventory", "{racine}"), J(P3 + "E3Phase0DryRun", "{racine}"), PY("scripts/e3_phase0_analyse.py")], None),
    "e3.0": ("E3", "Métamodèle de gouvernance (figure 6.3), conservativité (cor. 6.6), invariants",
             [J(P3 + "E30Metamodel", "{racine}"), J(P3 + "E30Invariants", "{racine}")], [0, 1]),
    "e3.1": ("E3", "Propriétés du contrôleur", [J(P3 + "E31Properties", "{racine}")], [0]),
    "e3.2": ("E3", "Conformité au simulateur de la section 6.6",
             [J(P3 + "E32Simulator", "{racine}"), PY("scripts/e3_e32_compare.py")], [0, 1]),
    "e3.3": ("E3", "Expérience principale (H3) et verdicts",
             [PY("scripts/e3_campagne.py", "--plan", "e33"), PY("scripts/e3_e33_analyse.py")], None),
    "e3.4": ("E3", "Ablations et variantes", [PY("scripts/e3_campagne.py", "--plan", "e34"), PY("scripts/e3_e34_analyse.py")], None),
    "e3.5": ("E3", "Détection et réaction", [PY("scripts/e3_e35_analyse.py")], None),
    "e3.6": ("E3", "Traces et rejouabilité (prop. 6.5)", [J(P3 + "E36Traces", "{racine}")], None),
    "e3.7": ("E3", "Coût du méta-niveau (prop. 6.8)", [PY("scripts/e3_e37_analyse.py")], None),
    "e3.8": ("E3", "Volet « mécanismes »", [PY("scripts/e3_e38_analyse.py")], None),
    "e3.profils": ("E3", "Profils mesurés et rejeu de la section 6.6", [PY("scripts/e3_profils_mesures.py")], None),
    "e3.rapport": ("E3", "Rapport d'E3", [PY("generer_rapport_e3.py", cwd="results/E3/rapport")], None),
    # ------------------------------------------------------------------------------------------------ E4 (section 6.5.4)
    "e4.0p": ("E4", "Phase 0 : inventaire et faisabilité",
              [PY("scripts/e4_phase0_inventaire.py"), PY("scripts/e4_phase0_noms.py"), PY("scripts/e4_phase0_lecteur.py"),
               PY("scripts/e4_phase0_essai_j2.py"), PY("scripts/e4_phase0_synthese.py")], None),
    "e4.0": ("E4", "Extension du métamodèle (B1 à B8, option e4.auditTraces)",
             [J(P4 + "E40Metamodel", "{racine}", props=AUDIT)], None),
    "e4.r": ("E4", "Corpus E4.R et comparaison à E3", [PY("scripts/e4_campagne.py"), PY("scripts/e4_er_compare.py")], None),
    "e4.1": ("E4", "Auditeur et rejoueur : validation", [J(P4 + "E41Validation", "{racine}", props=AUDIT),
                                                         NOTE("python -I scripts/e4_tolerance.py <référentiels construits par E41Validation, "
                                                              ".xmi> : sans fichier, il écrirait une sortie vide."), NOTE(AT_E4_FINAL)], [0]),
    "e4.2": ("E4", "Volet (a) : rejeu des décisions de gouvernance",
             [NOTE(AT_E4_FINAL), PY("scripts/e4_complements.py"), PY("scripts/e4_e42.py")], None),
    "e4.3": ("E4", "Volet (b) : audit par échantillon", [NOTE(AT_E4_FINAL), PY("scripts/e4_tirage.py"), PY("scripts/e4_e43.py", "--workers", "3", lock="held", jvm=3)], None),
    "e4.4": ("E4", "Volet (c) : mutations", [NOTE(AT_E4_FINAL), PY("scripts/e4_e44.py", "--plan"), PY("scripts/e4_e44.py", "--workers", "3", lock="held", jvm=3)], None),
    "e4.5": ("E4", "Questions d'audit", [NOTE("java -De4.auditTraces=true ... E45Questions <racine> <corpus> : voir docs/E4-protocole.md.")],
             None),
    "e4.6": ("E4", "Volet (d) : non réalisé, décision de l'auteur (D4-31)", [NOTE("Version de la génération 2 : g2-e4g2.e46.")], None),
    "e4.7": ("E4", "Coût de l'audit", [PY("scripts/e4_e47.py")], None),
    "e4.8": ("E4", "Explication des modèles appris", [PY("scripts/e4_e48.py")], None),
    "e4.rapport": ("E4", "Rapport d'E4", [PY("results/E4/rapport/generer_rapport_e4.py")], None),
    # ------------------------------------------------------------------------------------------------ génération 2 : socle
    "g2.0": ("G2", "État de référence", [PY("scripts/g2_reference.py")], None),
    "g2.1": ("G2", "Métamodèle de la génération 2 (MM-1 à MM-10, option g2.traces)", [J(P4 + "G21Metamodel", "{racine}")], [0]),
    "g2.2": ("G2", "Contrôle de l'ontologie v2 sur 2013", [J(P3 + "G2OntologyCheck", "{racine}", props=SINGLE),
                                                         PY("scripts/ontologie_candidats.py")], None),
    "g2.4": ("G2", "Bilan de l'étape 4", [PY("scripts/g2_etape4.py")], None),
    "g2.5": ("G2", "Réglage sur 2013", [PY("scripts/g2_pilote.py")], None),
    "g2.nr": ("G2", "Non-régression croisée", [PY("scripts/g2_nr.py")], None),
    # ------------------------------------------------------------------------------------------------ E2G2v2 (H2)
    "g2-e2g2v2": ("E2G2v2", "Campagne sur S2, extraction de Q6u, K2-qualité, K2-plans, verdict, rapport",
                  [PY("scripts/g2_campagne.py", "E2G2v2", "--workers", "2", lock="self"),
                   J(P3 + "G2Q6uSets", "{racine}", "E2G2v2", "S2", "9", "16", props=SINGLE + TRACES),
                   PY("scripts/g2_k2qualite.py", ".", "10000", "E2G2v2"),
                   NOTE("PostgreSQL 18, base cwmk_g2, pilote JDBC sur le classpath : chargement des jeux par "
                        "java -cp <pilote> scripts/G2PgLoad.java . <CSV> <schéma> ; K2-plans par "
                        "java -cp <pilote> scripts/G2Plans.java . E2G2v2 S2 ; K2-temps par java -cp <pilote> scripts/G2Temps.java ."),
                   PY("scripts/g2_verdict_e2g2v2.py", ".", "E2G2v2"),
                   PY("results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py", ".", "E2G2v2")], None),
    "g2-e2g2v2-s0": ("E2G2v2", "Relance sur S0 (confirmation)",
                     [PY("scripts/g2_campagne.py", "E2G2v2-S0", "--workers", "2", lock="self"),
                      J(P3 + "G2Q6uSets", "{racine}", "E2G2v2-S0", "S0", "9", "16", props=SINGLE + TRACES),
                      PY("scripts/g2_k2qualite.py", ".", "10000", "E2G2v2-S0"), PY("scripts/g2_verdict_e2g2v2.py", ".", "E2G2v2-S0"),
                      PY("results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py", ".", "E2G2v2-S0")], None),
    "g2-e2g2v2-blanc": ("E2G2v2", "Essai à blanc sur 2013", [PY("scripts/g2_campagne.py", "E2G2v2-blanc", "--workers", "2", lock="self"),
                                                           PY("scripts/g2_blanc.py")], None),
    "g2-e2g2v2-run": ("E2G2v2", "Un run de contrôle : C2, S2, graine 10, cycles 1 à 8 (comme la non-régression d'H2-B)",
                      [{"run": dict(campaign="E2G2v2-H2B-blanc", condition="C2", scenario="S2", method="M0", seed=10, replica=0,
                                    lots="C,O,Q,B,R,A,D,M", g2condition="C2", props=SINGLE + ["-De3.cycles=8", "-Dg2.lastCycle=8"])}], [0]),
    "g2-e2g2v2-i": ("E2G2v2", "Volet d'inférence (hors verdict)",
                    [NOTE("G2Inference : voir docs/G2-inference-protocole.md."), PY("scripts/g2_inference.py", "campagne"),
                     PY("scripts/g2_bayes.py", "valider", "--par", "{par}", lock="held"),
                     PY("scripts/g2_bayes.py", "analyser", "--par", "{par}", lock="held"),
                     PY("results/G2/rapport-E2G2v2-I/generer_rapport_e2g2v2i.py")], None),
    "g2-h2a": ("E2G2v2", "Lot H2-A, P5 sur S2 et S0, rapport",
               [J(P3 + "G2H2aRules", "{racine}", "E2G2v2", "S2", "C2", props=TRACES + ["-Dg2.ontologie=v2"]),
                J(P3 + "G2H2aRules", "{racine}", "E2G2v2-S0", "S0", "C2", props=TRACES + ["-Dg2.ontologie=v2"]),
                PY("results/G2/rapport-H2A/generer_h2a.py")], None),
    "g2-h2b": ("E2G2v2", "Lot H2-B : campagnes B3 et B4, extractions de Q6u et des fonds, rapport",
               [PY("scripts/g2_campagne.py", "E2G2v2-H2B", "--workers", "2", lock="self"), PY("scripts/g2_campagne.py", "E2G2v2-S0-H2B", "--workers", "2", lock="self"),
                J(P3 + "G2Q6uSets", "{racine}", "E2G2v2-H2B", "S2", "9", "16",
                  props=SINGLE + TRACES + ["-Dg2.q6uConditions=sansVar,AA2,AA3,AA4,AA5"], xmx="2500m"),
                J(P3 + "G2Q6uSets", "{racine}", "E2G2v2-S0-H2B", "S0", "9", "16",
                  props=SINGLE + TRACES + ["-Dg2.q6uConditions=sansVar,AA2,AA3,AA4,AA5"], xmx="2500m"),
                PY("scripts/g2_h2b_fonds.py", ".", "results/G2/E2G2v2-H2B-fonds.json", "E2G2v2:C2", "E2G2v2-H2B:sansVar"),
                PY("scripts/g2_h2b_fonds.py", ".", "results/G2/E2G2v2-S0-H2B-fonds.json", "E2G2v2-S0:C2", "E2G2v2-S0-H2B:sansVar"),
                NOTE("B2 (temps sur PostgreSQL 18, D5-63) : java -cp <pilote> scripts/G2H2bTemps.java, voir sa documentation."),
                PY("results/G2/rapport-H2B/generer_h2b.py")], None),
    "g2-q6u-c1": ("E2G2v2", "Q6u sous C1 (lot 3, D1), rapport",
                  [J(P3 + "G2Q6uSets", "{racine}", "E2G2v2", "S2", "9", "16", props=SINGLE + TRACES + ["-Dg2.q6uConditions=C1"], xmx="2500m"),
                   J(P3 + "G2Q6uSets", "{racine}", "E2G2v2-S0", "S0", "9", "16", props=SINGLE + TRACES + ["-Dg2.q6uConditions=C1"], xmx="2500m"),
                   PY("results/G2/rapport-Q6u-C1/generer_q6u_c1.py")], None),
    # ------------------------------------------------------------------------------------------------ E3G2 (H3)
    "g2-e3g2": ("E3G2", "Jeux S2, campagne, Q4v, verdict, rapport",
                [NOTE("Jeux S2 (graines 15 à 19) : java -cp <classpath> scripts/G2DonneesS2.java . <sortie.json> <travail> 15 16 17 18 19"), PY("scripts/g2_campagne.py", "E3G2", "--workers", "2", lock="self"),
                 PY("scripts/g2_q4v.py", "--sortie", "results/G2/E3G2-Q4v.json", "{jeu:results/G2/E3G2/*/*.json}"), PY("scripts/g2_verdict_e3g2.py"), PY("results/G2/rapport-E3G2/generer_rapport_e3g2.py")], None),
    "g2-e3g2-blanc": ("E3G2", "Essai à blanc sur 2013", [PY("scripts/g2_campagne.py", "E3G2-blanc", "--workers", "2", lock="self"),
                                                       PY("scripts/g2_blanc_e3g2.py", ".")], None),
    "g2-e3g2-run": ("E3G2", "Un run de contrôle : M4, S0, graine 0, cycles 1 à 8 (comme l'essai à blanc)",
                    [{"run": dict(campaign="E3G2-blanc", condition="M4", scenario="S0", method="M4", seed=0, replica=0,
                                  lots="C,O,Q,B,G,V,R,A,D,M", g2condition="C2", props=SINGLE + ["-De3.cycles=8", "-Dg2.lastCycle=8"])}], [0]),
    # ------------------------------------------------------------------------------------------------ E4G2 (H4)
    "g2-e4g2.e41": ("E4G2", "Auditeur validé sur des référentiels construits (E4.1 étendu)",
                    [J(P4 + "G2E41Validation", "{racine}", props=TRACES), PY("scripts/g2_tolerance_e4g2.py"),
                     PY("scripts/test_g2_e4_classement.py")], [0, 2]),
    "g2-e4g2.audit": ("E4G2", "Strates, tirage, audit du corpus, classement",
                      [PY("scripts/g2_strates_e4g2.py", "results/G2/E4G2-strates-corpus.json", "{groupes:results/G2/E4G2-strates-corpus.json}"),
                       PY("scripts/g2_strates_e4g2_resume.py", "results/G2/E4G2-strates-corpus.json",
                          "results/G2/E4G2-strates-corpus-resume.json"),
                       PY("scripts/g2_e4_audit.py", "--liste"),
                       PY("scripts/g2_e4_audit.py", "--par", "{par}", "--groupes", "verdict", lock="held"),
                       PY("scripts/g2_e4_audit.py", "--par", "{par}", "--groupes", "S0", "--sortie", "results/G2/E4G2-audit-S0", lock="held"),
                       PY("scripts/g2_e4_audit.py", "--par", "{par}", "--groupes", "verdict", "--passage2", lock="held"),
                       PY("scripts/g2_e4_classement_v2.py")], None),
    "g2-e4g2.mutations": ("E4G2", "Volet c : tirage, mutations, classement après écart",
                          [PY("scripts/g2_tirage_mutations_e4g2.py", "{cwmk-g2}", "results/G2/E4G2-tirage-mutations.json"),
                           PY("scripts/g2_e44_mutations.py", "--par", "{par}", "--rangs", ",".join(str(k) for k in range(16)), "--workers", "2",
                              "--sortie", "results/G2/E4G2-mutations-partie1", lock="held", jvm=2),
                           PY("scripts/g2_e44_mutations.py", "--par", "{par}", "--rangs", "16,17,18,19", "--workers", "1",
                              "--sortie", "results/G2/E4G2-mutations-partie2", lock="held"),
                           PY("scripts/g2_e44_mutations.py", "--par", "{par}", "--workers", "1", lock="held"),
                           PY("scripts/g2_e44_ecarts.py"),
                           PY("scripts/g2_e44_mutations.py", "--par", "{par}", "--workers", "1", "--passage2", "--operateurs", "X18,X19",
                              lock="held")], None),
    "g2-e4g2.e46": ("E4G2", "Mécanismes non exercés (E4.6 d'E4G2)", [PY("scripts/g2_e46_exercice.py", "--par", "{par}", lock="held")], None),
    "g2-e4g2.s8": ("E4G2", "Déterminisme (S8)", [PY("scripts/g2_s8.py", "lancer", "--par", "{par}", lock="held", jvm=2),
                                                        PY("scripts/g2_s8.py", "comparer", "--par", "{par}", lock="held")], None),
    "g2-e4g2.rapport": ("E4G2", "Rapport d'E4G2", [PY("results/G2/rapport-E4G2/generer_rapport_e4g2.py")], None),
    # ------------------------------------------------------------------------------------------------ illustrations, écarts
    "g2-illustration-ch5": ("G2", "Illustration de la réinjection rejouée (section 5.6)",
                            [NOTE("python -I scripts/g2_illustration_ch5.py <référentiel> <sortie du run> --par <atelier>")], None),
    "g2-illustration-ch6": ("G2", "Illustration de la gouvernance (section 6.6), version de la génération 2",
                            [PY("simuler_g2.py", cwd="results/G2/illustration-ch6-g2")], None),
    "g2-ecarts": ("G2", "Tableau des écarts de la génération 2", [PY("results/G2/rapport-G2-ecarts/generer_tableau_ecarts_g2.py")], None),
}

# Épreuves qui lisent une sortie non suivie d'un lanceur : jouées au niveau 2, juste après lui (et non au niveau 0).
DEPENDENT_TESTS = {"scripts/test_g2_e4_classement.py": "g2-e4g2.e41 (lit results/G2/E4G2-E41/cas/R-C5-10.xmi, écrit par G2E41Validation)"}

# Témoin de chaque étape, dans l'ordre des étapes : la sortie commitée qui date sa version figée. Un chemin finissant par « / » vaut
# pour toutes les sorties JSON du dossier qui inscrivent un commit ; une liste, pour une étape jouée en plusieurs fois ; None, pour une
# étape sans sortie propre (note, épreuve), qui ne se rejoue pas figée.
TEMOINS = {
    # E1 : toutes les sorties inscrivent b5bdc08 (CLAUDE.md : « résultats au commit b5bdc08 », étiquette E1-final sur d76337a).
    "e1.0": ["results/phase0-outillage.json"],
    "e1.1": ["results/E1.1-conservativite.json"],
    "e1.2": ["results/E1.2-non-regression.json"],
    "e1.3": ["results/E1.3-invariants.json"],
    "e1.4": ["results/E1.4-allerretour-K.json"],
    "e1.5": ["results/E1.5-transformations.json"],
    "e1.6": ["results/E1.6-concordance.json", "results/E1.6-couts-synthese.json", "results/E1.6-couts-index-synthese.json"],
    "e1.7": ["results/E1.7-illustration.json"],
    "e1.8": ["results/E1.8-generation-code.json", "results/E1.8-outils-herites.json"],
    "e1.9": ["results/E1.9-proprietes.json"],
    # Sorties sans commit inscrit : le témoin est un fichier que chaque exécution change (date, commits), car un tableau resté identique
    # daterait une exécution plus ancienne (tab-e14-allerretour.tex : 65da548, du 22/10/2026, avant le gel d'E1).
    "e1.rapport": ["results/rapport/generated/chiffres.tex", "results/RAPPORT-E1.md", "results/G2/rapport-E1/generated/MANIFESTE.json"],
    # E4 d'origine : les volets qui lisent le rejoueur au format d'E4-final.
    "e4.1": ["results/E4/E4.1-validation.json", None, None],
    "e4.2": [None, "results/E4/E4.2/complements.json", "results/E4/E4.2-rejeu.json"],
    "e4.3": [None, "results/E4/E4.3-tirage.json", "results/E4/E4.3-audit.json"],
    "e4.4": [None, "results/E4/E4.4-plan.json", "results/E4/E4.4-mutations.json"],
    # E2G2v2
    "g2-e2g2v2": ["results/G2/E2G2v2/", "results/G2/E2G2v2-Q6u-ensembles.json", "results/G2/E2G2v2-K2qualite.json", None,
                  "results/G2/E2G2v2-verdict.json", "results/G2/rapport-E2G2v2/generated/MANIFESTE.json"],
    "g2-e2g2v2-s0": ["results/G2/E2G2v2-S0/", "results/G2/E2G2v2-S0-Q6u-ensembles.json", "results/G2/E2G2v2-S0-K2qualite.json",
                     "results/G2/E2G2v2-S0-verdict.json", "results/G2/rapport-E2G2v2-S0/generated/MANIFESTE.json"],
    "g2-e2g2v2-blanc": ["results/G2/E2G2v2-blanc/", "results/G2/E2G2v2-blanc-rapport.json"],
    "g2-e2g2v2-run": ["results/G2/E2G2v2-H2B-blanc/C2/S2-M0-g10.json"],
    "g2-e2g2v2-i": [None, "results/G2/E2G2v2-inference-analyse.json", "results/G2/E2G2v2-bayes-validation.json", "results/G2/E2G2v2-bayes.json",
                    "results/G2/rapport-E2G2v2-I/generated/MANIFESTE.json"],
    "g2-h2a": ["results/G2/E2G2v2-H2A-regles-C2.json", "results/G2/E2G2v2-S0-H2A-regles-C2.json",
               "results/G2/rapport-H2A/generated/MANIFESTE.json"],
    "g2-h2b": ["results/G2/E2G2v2-H2B/", "results/G2/E2G2v2-S0-H2B/",
               "results/G2/E2G2v2-H2B-Q6u-ensembles-sansVar-AA2-AA3-AA4-AA5.json",
               "results/G2/E2G2v2-S0-H2B-Q6u-ensembles-sansVar-AA2-AA3-AA4-AA5.json",
               "results/G2/E2G2v2-H2B-fonds.json", "results/G2/E2G2v2-S0-H2B-fonds.json", None,
               "results/G2/rapport-H2B/generated/MANIFESTE.json"],
    "g2-q6u-c1": ["results/G2/E2G2v2-Q6u-ensembles-C1.json", "results/G2/E2G2v2-S0-Q6u-ensembles-C1.json",
                  "results/G2/rapport-Q6u-C1/generated/MANIFESTE.json"],
    # E3G2
    "g2-e3g2": [None, "results/G2/E3G2/", "results/G2/E3G2-Q4v.json", "results/G2/E3G2-verdict.json",
                "results/G2/rapport-E3G2/generated/MANIFESTE.json"],
    "g2-e3g2-blanc": ["results/G2/E3G2-blanc/", "results/G2/E3G2-blanc-rapport.json"],
    "g2-e3g2-run": ["results/G2/E3G2-blanc/M4/S0-M4-g0.json"],
    # E4G2 : le volet c a été joué en deux parties (rangs 0 à 15, puis 16 à 19 ; les rangs sont inscrits dans les sorties).
    "g2-e4g2.e41": ["results/G2/E4G2-E41-validation.json", "results/G2/E4G2-E41-tolerance.json", None],
    "g2-e4g2.audit": ["results/G2/E4G2-strates-corpus.json", "results/G2/E4G2-strates-corpus-resume.json",
                      "results/G2/E4G2-audit-liste.json", "results/G2/E4G2-audit.json", "results/G2/E4G2-audit-S0.json",
                      "results/G2/E4G2-audit-passage2.json", "results/G2/E4G2-classement-v2.json"],
    "g2-e4g2.mutations": ["results/G2/E4G2-tirage-mutations.json",
                          "results/G2/E4G2-mutations-partie1.json", "results/G2/E4G2-mutations-partie2.json",
                          "results/G2/E4G2-mutations.json", "results/G2/E4G2-mutations-apres-ecarts.json",
                          "results/G2/E4G2-mutations-passage2.json"],
    "g2-e4g2.e46": ["results/G2/E4G2-E46.json"],
    "g2-e4g2.s8": ["results/G2/E4G2-S8/", "results/G2/E4G2-S8.json"],
    "g2-e4g2.rapport": ["results/G2/rapport-E4G2/generated/MANIFESTE.json"],
}
# Worktree figé allégé : sorties lourdes non extraites (aucune étape ne les lit) ; entrées lues par E3Run gardées.
FIGEES_EXCLUES = ["results/G2/**", "results/E2/**", "results/E4/**", "results/E3/*/**"]
FIGEES_ENTREES_RUN = ["results/E3/E3-phase0-synthese.json"]
# Ce qu'un générateur lit sous %LOCALAPPDATA% : copié dans le dossier redirigé (petits fichiers JSON, source lue seulement).
FIGEES_LECTURES = {"results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py": "cwmk-g2/data/S2-g*/manifest.json"}
GO = 1e9
# Place demandée par une version : worktree et classes compilées, plus l'étape la plus gourmande, plus une marge ; une étape en cours
# est arrêtée sous le plancher. Une étape qui construit la base d'OULAD depuis les CSV (OuladDatabase.openFull) demande plus de 4 Go
# passagers (fichier H2 avant compactage) : le 24/11/2026, E1.2 a ainsi fait passer l'espace libre de 2,9 à 0,23 Go et a été arrêtée.
BASE_OULAD = {"E12NonRegression", "E15Transformations", "E16Concordance", "E16CostRepetitions"}
BESOIN = {"arbre": 0.25 * GO, "arbreComplet": 0.9 * GO, "java": 0.35 * GO, "baseOulad": 6 * GO, "S0": 0.35 * GO, "S2": 0.65 * GO,
          "marge": 0.3 * GO}
PLANCHER = 0.25 * GO

# Générateurs rejoués au niveau 1 (rapports, tableaux, macros) : (commande, dossier de travail relatif à la racine).
GENERATORS = [(["results/rapport/generer_tables.py"], "."), (["generer_rapport_e1.py"], "results/rapport"),
              (["results/G2/rapport-E1/generer_complements_e1.py"], "."), (["generer_rapport_e2.py"], "results/E2/rapport"),
              (["generer_rapport_e3.py"], "results/E3/rapport"), (["results/E4/rapport/generer_rapport_e4.py"], "."),
              (["results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py", ".", "E2G2v2"], "."),
              (["results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py", ".", "E2G2v2-S0"], "."),
              (["results/G2/rapport-E2G2v2-I/generer_rapport_e2g2v2i.py"], "."), (["results/G2/rapport-E3G2/generer_rapport_e3g2.py"], "."),
              (["results/G2/rapport-E4G2/generer_rapport_e4g2.py"], "."), (["results/G2/rapport-G2-ecarts/generer_tableau_ecarts_g2.py"], "."),
              (["results/G2/rapport-H2A/generer_h2a.py"], "."), (["results/G2/rapport-H2B/generer_h2b.py"], "."),
              (["results/G2/rapport-Q6u-C1/generer_q6u_c1.py"], "."), (["simuler_g2.py"], "results/G2/illustration-ch6-g2")]


def fail(message):
    raise SystemExit(f"[lanceur] {message}")


def git(*args, root=None):
    r = subprocess.run(["git", "-C", str(root or ROOT), *args], capture_output=True, text=True, encoding="utf-8", errors="replace")
    return r.stdout.strip() if r.returncode == 0 else ""


def git_checked(*args, root=None):
    r = subprocess.run(["git", "-C", str(root or ROOT), *args], capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r.returncode != 0:
        fail(f"git {' '.join(args)} : {(r.stderr or r.stdout).strip()[-400:]}")
    return r.stdout.strip()


def commit(root=None):
    return git("rev-parse", "--short", "HEAD", root=root) or "inconnu"


def script_path(step, root=None):
    base = (root or ROOT) / (step.get("cwd") or ".")
    return base / step["py"]


def files_of(entry, root=None):
    out = []
    for s in entry[2]:
        if "py" in s:
            out.append(script_path(s, root))
        elif "java" in s:
            parts = s["java"].split(".")
            module = {"experiments": "experiments", "e2": "experiments-e2", "e3": "experiments-e3", "e4": "experiments-e4"}[parts[-2]]
            out.append((root or ROOT) / "modules" / module / "src/main/java" / pathlib.Path(*parts[:-1]) / (parts[-1] + ".java"))
    return out


def step_label(s):
    if "java" in s:
        return s["java"].rsplit(".", 1)[-1]
    if "py" in s:
        return s["py"]
    if "run" in s:
        u = s["run"]
        return f"E3Run {u['campaign']}/{u['condition']} {u['scenario']}-g{u['seed']}"
    return "note"


# ------------------------------------------------------------------------------------------------------------ liste


def cmd_liste(_):
    print("| Entrée | Expérience | Sous-expérience | Étapes | Niveau 2 |")
    print("|---|---|---|---|---|")
    for key, (exp, title, steps, n2) in CATALOGUE.items():
        desc = []
        for s in steps:
            if "java" in s:
                desc.append(f"`{s['java'].rsplit('.', 1)[-1]}`")
            elif "py" in s:
                desc.append(f"`{s['py']}`" + (" " + " ".join(s["args"]) if s["args"] else ""))
            elif "run" in s:
                desc.append(f"run `{s['run']['campaign']}/{s['run']['condition']}`")
            else:
                desc.append("note")
        print(f"| `{key}` | {exp} | {title} | {' ; '.join(desc)} | {'oui' if n2 else '–'} |")
    return 0


# ------------------------------------------------------------------------------------------------------------ verrou et classpath


HOLDER = "lanceur"  # nom sous lequel le lanceur tient le verrou de la machine, donné aussi aux scripts qui le demandent (--par)


def verrou(*args, env=None):
    return subprocess.run([sys.executable, "-I", str(ROOT / "scripts/g2_verrou.py"), *args], capture_output=True, text=True,
                          encoding="utf-8", errors="replace", env=env)


class Lock:
    def __init__(self, objet, jvm=1):
        self.objet, self.jvm = objet, jvm

    def __enter__(self):
        state = verrou("etat")
        if state.returncode != 0:
            fail("la machine n'est pas libre (g2_verrou.py etat) : rien n'est lancé\n" + state.stdout)
        taken = verrou("prendre", "--par", HOLDER, "--phase", "creneau", "--objet", self.objet, "--jvm", str(self.jvm),
                       "--pid", str(os.getpid()))
        if taken.returncode != 0:
            fail("verrou refusé : " + taken.stdout + taken.stderr)
        return self

    def __exit__(self, *exc):
        verrou("rendre", "--par", HOLDER)


def cp_cache():
    return REAL_LOCAL / "cwmk-lanceurs" / (hashlib.sha256(str(ROOT).encode()).hexdigest()[:8] + "-" + commit())


def dependency_plugin():
    """Version la plus récente du greffon maven-dependency-plugin du dépôt Maven local (lu, jamais écrit)."""
    base = pathlib.Path.home() / ".m2/repository/org/apache/maven/plugins/maven-dependency-plugin"
    versions = [d.name for d in base.glob("*") if (d / f"maven-dependency-plugin-{d.name}.jar").exists()]
    if not versions:
        fail(f"maven-dependency-plugin absent de {base}")
    return max(versions, key=lambda v: [int(x) for x in re.findall(r"\d+", v)])


def build_classpath(mvn, java_home, root=None, cache=None):
    """mvn -o compile de tout le réacteur, puis classpath : classes de chaque module, et dépendances externes (les artefacts cwmk
    du dépôt Maven local sont écartés : seules les classes compilées ici servent). root : une autre copie du code (version figée),
    dont le classpath est rangé dans cache."""
    root = root or ROOT
    cache = cache or cp_cache()
    target = cache / "cp.txt"
    if target.exists():
        return target.read_text(encoding="utf-8")
    cache.mkdir(parents=True, exist_ok=True)
    env = {**os.environ, "JAVA_HOME": str(java_home)}
    # Les poms ne fixent pas la version du greffon qui liste les dépendances : hors ligne, celle de la version courante se résout, pas
    # celle des versions anciennes (b5bdc08). Pour une version figée, il est appelé par ses coordonnées complètes, à la version la plus
    # récente du dépôt Maven local ; il ne compile rien, il écrit la liste des jars.
    goal = "dependency:build-classpath" if root == ROOT else f"org.apache.maven.plugins:maven-dependency-plugin:{dependency_plugin()}:build-classpath"
    r = subprocess.run([str(mvn), "-o", "-q", "-B", "-DskipTests", "-f", str(root / "pom.xml"), "compile", goal,
                        "-Dmdep.outputFile=cp-lanceur.txt"], cwd=str(root), env=env, capture_output=True, text=True,
                       encoding="utf-8", errors="replace")
    if r.returncode != 0:
        (cache / "mvn.log").write_text(r.stdout + r.stderr, encoding="utf-8")
        fail(f"compilation : échec (journal {cache / 'mvn.log'})")
    classes, jars = [], []
    for m in sorted((root / "modules").iterdir()):
        if (m / "target/classes").is_dir():
            classes.append(str(m / "target/classes"))
        f = m / "cp-lanceur.txt"
        if f.exists():
            for e in f.read_text(encoding="utf-8").strip().split(os.pathsep):
                if e and "univfianar" not in e.replace("\\", "/") and e not in jars and not e.endswith("classes"):
                    jars.append(e)
            f.unlink()
    (root / "cp-lanceur.txt").unlink(missing_ok=True)  # celui du pom agrégateur, vide
    cp = os.pathsep.join(classes + jars)
    target.write_text(cp, encoding="utf-8")
    return cp


def cmd_classpath(a):
    with Lock("classpath du lanceur (mvn -o compile)"):
        cp = build_classpath(a.mvn, a.java_home)
    print(f"classpath : {len(cp.split(os.pathsep))} entrées, {cp_cache() / 'cp.txt'}")
    return 0


# ------------------------------------------------------------------------------------------------------------ exécution


def java_bin(java_home):
    return str(pathlib.Path(java_home) / "bin" / ("java.exe" if os.name == "nt" else "java"))


def run_process(cmd, cwd, env, floor):
    """Lance cmd ; si l'espace libre du disque passe sous floor octets, le processus est arrêté (la machine ne se remplit pas)."""
    with tempfile.TemporaryFile() as out, tempfile.TemporaryFile() as err:
        p = subprocess.Popen(cmd, cwd=str(cwd), env=env, stdout=out, stderr=err)
        stopped, lowest = None, shutil.disk_usage(str(cwd)).free
        while p.poll() is None:
            free = shutil.disk_usage(str(cwd)).free
            lowest = min(lowest, free)
            if floor and free < floor:
                p.kill()
                p.wait()
                stopped = free
                break
            time.sleep(2)
        out.seek(0)
        err.seek(0)
        return p.returncode, out.read().decode("utf-8", "replace"), err.read().decode("utf-8", "replace"), stopped, lowest


def copy_campaign_store(env, kind, name, source_home):
    """Copie, sous le %LOCALAPPDATA% redirigé, une base H2 ou un jeu de données d'une campagne : la source est lue, jamais écrite."""
    target = pathlib.Path(env["LOCALAPPDATA"]) / "cwmk-g2" / kind / name
    source = REAL_LOCAL / source_home / kind / name
    marker = "oulad.mv.db" if kind == "h2" else "manifest.json"
    if not (target / marker).exists():
        if not (source / marker).exists():
            fail(f"copie impossible : {source} n'a pas {marker}")
        shutil.rmtree(target, ignore_errors=True)
        shutil.copytree(source, target)
    return str(source)


def run_step(step, cp, java_home, env, log, root=None, copy_s2=False, floor=None):
    """Une étape, jouée dans root (la copie courante, ou une version figée). copy_s2 : le jeu S2 et sa base sont copiés depuis
    cwmk-g2 au lieu d'être régénérés (version figée : leur régénération est vérifiée au niveau 2 sur la version courante)."""
    root = root or ROOT
    t0 = time.time()
    copied = []
    if "note" in step:
        return {"etape": "note", "texte": step["note"], "statut": "à faire à la main"}
    if "java" in step:
        props = list(step["props"])
        cmd = [java_bin(java_home), "-Xmx" + step["xmx"], *props, "-cp", cp, step["java"],
               *[str(root) if x == "{racine}" else x for x in step["args"]]]
        cwd = root
    elif "py" in step:
        cmd = [sys.executable, "-I", str(script_path(step, root)), *expand_args(step["args"], root, env)]
        cwd = root / (step.get("cwd") or ".")
    else:
        u = step["run"]
        out = root / "results/G2" / u["campaign"] / u["condition"]
        out.mkdir(parents=True, exist_ok=True)
        if u["scenario"] != "S2":
            # Comme g2_campagne.py : la base de S0 (ou S4) est copiée depuis celle d'E3, lue sans être modifiée. La construire depuis
            # data/oulad demande plus de 4 Go d'espace disque transitoire (fichier H2 avant compactage).
            copied.append(copy_campaign_store(env, "h2", f"{u['scenario']}-g0-w1", "cwmk-e3"))
        elif copy_s2:
            copied.append(copy_campaign_store(env, "data", f"S2-g{u['seed']}", "cwmk-g2"))
            copied.append(copy_campaign_store(env, "h2", f"S2-g{u['seed']}", "cwmk-g2"))
        cmd = [java_bin(java_home), "-Xmx4g", *u["props"], "-Dg2.traces=true", f"-Dg2.lots={u['lots']}", f"-Dg2.condition={u['g2condition']}",
               "-De3.home=cwmk-g2", f"-De3.refDir=runs-{u['campaign']}-{u['condition']}", f"-De3.scenario={u['scenario']}",
               f"-De3.method={u['method']}", f"-De3.seed={u['seed']}", f"-De3.replica={u['replica']}",
               f"-De3.out={out.relative_to(root).as_posix()}", "-De3.dbSuffix=-w1", "-cp", cp, P3 + "E3Run", str(root)]
        cwd = root
    label = step_label(step)
    code, stdout, stderr, stopped, lowest = run_process(cmd, cwd, env, floor)
    with open(log, "a", encoding="utf-8") as f:
        f.write(f"\n===== {label} (code {code}, {time.time() - t0:.0f} s)\n{stdout[-6000:]}\n{stderr[-6000:]}\n")
    res = {"etape": label, "code": code, "secondes": round(time.time() - t0), "statut": "ok" if code == 0 else "échec",
           "fin": (stderr.strip() or stdout.strip())[-400:] if code else "", "disqueLibreMinGo": round(lowest / GO, 2)}
    if copied:
        res["copies"] = copied
    if stopped is not None:
        res["statut"] = "arrêté"
        res["fin"] = f"arrêté : {stopped / GO:.2f} Go libres, sous le plancher de {floor / GO:.2f} Go"
    return res


def expand_args(args, root, env):
    """Arguments d'une étape Python, marques remplacées (voir PY)."""
    out = []
    for x in args:
        if x.startswith("{jeu:"):
            files = sorted(f.relative_to(root).as_posix() for f in root.glob(x[5:-1]))
            if not files:
                fail(f"aucun fichier pour {x}")
            out += files
        elif x.startswith("{groupes:"):
            groups = json.loads((root / x[9:-1]).read_text(encoding="utf-8"))["groupes"]
            out += [f"{g}={v['motif']}" for g, v in groups.items()]
        else:
            out.append({"{racine}": str(root), "{cwmk-g2}": str(pathlib.Path(env["LOCALAPPDATA"]) / "cwmk-g2"), "{par}": HOLDER}.get(x, x))
    return out


def needs_classpath(step, root=None):
    """Étape Java, run, ou script qui lit le classpath dans G2_CP ou E4_CP."""
    if "java" in step or "run" in step:
        return True
    return "py" in step and bool(re.search(r"environ(\[|\.get\()\"(G2|E4)_CP\"", script_path(step, root).read_text(encoding="utf-8")))


def step_env(a, cp):
    env = {**os.environ}
    env.update({k: v for k, v in (("JAVA_HOME", str(a.java_home or "")), ("MVN", str(a.mvn or "")), ("G2_CP", cp), ("E4_CP", cp)) if v})
    return env


def cmd_lancer(a):
    if a.entree not in CATALOGUE:
        fail(f"entrée inconnue : {a.entree} (voir « liste »)")
    steps = CATALOGUE[a.entree][2]
    if a.figee:
        if not a.local:
            fail("--local <dossier> est demandé avec --figee (le jeu se fait hors des dossiers des campagnes)")
        indices = [a.etape] if a.etape is not None else list(range(len(steps)))
        with Lock(f"lanceur : {a.entree} à sa version figée"):
            rep = run_frozen([(a.entree, i) for i in indices], a)
        print(json.dumps(rep, ensure_ascii=False, indent=1)[:20000])
        return 0 if frozen_ok(rep) else 1
    chosen = [steps[a.etape]] if a.etape is not None else steps
    log = cp_cache() / f"lancer-{a.entree}.log"
    log.parent.mkdir(parents=True, exist_ok=True)
    cp, res = "", []
    if any(needs_classpath(s) for s in chosen):
        with Lock(f"lanceur : classpath de {a.entree}"):
            cp = build_classpath(a.mvn, a.java_home)
    env = step_env(a, cp)
    for s in chosen:
        # Le verrou est pris étape par étape : un script de campagne le prend lui-même (« self »), ou exige de le voir tenu (« held »).
        if "java" in s or "run" in s or s.get("lock") == "held":
            with Lock(f"lanceur : {a.entree}", jvm=s.get("jvm", 1)):
                r = run_step(s, cp, a.java_home, env, log, floor=PLANCHER)
        else:
            r = run_step(s, cp, a.java_home, env, log, floor=PLANCHER)
        res.append(r)
        print(json.dumps(r, ensure_ascii=False), flush=True)
        if r["statut"] not in ("ok", "à faire à la main"):
            print("arrêt : les étapes suivantes lisent les sorties de celle-ci", flush=True)
            break
    print(f"journal : {log}")
    return 0 if all(r.get("statut") in ("ok", "à faire à la main") for r in res) else 1


# ------------------------------------------------------------------------------------------------------------ vérification


def normalize(x):
    if isinstance(x, dict):
        return {k: normalize(v) for k, v in x.items() if not VOLATILE.search(k)}
    if isinstance(x, list):
        return [normalize(v) for v in x]
    return x


def differences(a, b, path="", out=None):
    """Tous les chemins où deux JSON normalisés diffèrent (réels comparés à 1e-9 près, en relatif)."""
    out = [] if out is None else out
    if type(a) is not type(b):
        out.append(path or "/")
    elif isinstance(a, dict):
        for k in sorted(set(a) | set(b)):
            if k not in a or k not in b:
                out.append(f"{path}/{k} (absent d'un côté)")
            else:
                differences(a[k], b[k], f"{path}/{k}", out)
    elif isinstance(a, list):
        if len(a) != len(b):
            out.append(f"{path}[longueur {len(a)} contre {len(b)}]")
        else:
            for i, (x, y) in enumerate(zip(a, b)):
                differences(x, y, f"{path}[{i}]", out)
    elif isinstance(a, float) and isinstance(b, float):
        if abs(a - b) > 1e-9 * max(1.0, abs(a)):
            out.append(path or "/")
    elif a != b:
        out.append(path or "/")
    return out


COMMIT_HASH = re.compile(rb"\b[0-9a-f]{7,40}\b")
FLOAT = re.compile(rb"-?\d+\.\d+(?:[eE]-?\d+)?")
HEADER = re.compile(rb"^\s*-?\s*(Date|Commit)\s*:")  # en-tête d'exécution d'un rapport Markdown (inventaire-cwm.md)
# Champs JSON qui dépendent de l'environnement de la vérification (dossiers redirigés, arbre où lancer.py n'est pas encore commité),
# ou du temps mesuré : comptés à part, jamais mêlés aux différences de contenu. consistencyByReasoner : [appels, ns total, ns max].
ENVIRONMENT = re.compile(r"(/(gitWorkingTreeModified|h2Directory|h2File|dataDirectory|database|referentiel|dataManifestSha256)|/fichiers\[\d+\]/file)$")
TIMING = re.compile(r"(/consistencyByReasoner/[^/]+\[[12]\]|/Q5governanceShare)$")
INPUTS = re.compile(r"/entrees\w*/")


# Différences de contenu déjà expliquées par l'historique du dépôt : (fichier, motif que doivent suivre tous les chemins JSON qui
# diffèrent, ou None pour un fichier texte ; explication avec ses références). Une différence sans explication reste « inexpliquée ».
EXPLANATIONS = [
    (r"^results/E1\.1-conservativite\.json$", r"knowledgeEcoreSha256$",
     "knowledge.ecore modifié en E2 (KnowledgeUnit.content [0..*], D2-6, d32823e) après le gel d'E1 ; E1 relancée en E2 par "
     "scripts/e2_relance_e1.py (règle 8)"),
    (r"^results/E1\.9-proprietes\.json$",
     r"^(/reasonerReplays\[\d+\]/(direct|roundTrip)(Hermit|Openllet)|/properties\[\d+\]/details/.*(D-45|désaccord|21261391).*)$",
     "défaut intermittent de HermiT (D-45) : il apparaît ou non selon l'exécution (absent sur ca6787d, présent sur b5bdc08), et le "
     "nombre de rejeux, sur 10, où il se manifeste varie"),
    (r"^results/G2/E4G2-E41/j2\.json$", r"/reinjection/exemples/[^/]+\[\d+\]/notes\[",
     "note d'attente après C5-10 ajoutée au rejoueur après la dernière exécution d'E4.1 étendu (083c502, codes et verdicts "
     "inchangés) ; E4G2-E41-validation.json est identique"),
    (r"^results/G2/rapport-Q6u-C1/generated/MANIFESTE\.json$", r"^(/entrees\w*/.*|/sorties/results/G2/E2G2v2-Q6u-C1\.json)$",
     "dans 1193acf, Q6u-C1 a été généré avant la régénération des chiffres d'E2G2v2 : ses empreintes d'entrée sont celles de la "
     "version précédente (e4551acc…), et l'empreinte de sa sortie les suit ; aucune valeur ne change"),
    (r"^results/E2/E2\.6-illustration\.json$", r"/run/options$",
     "option replacePredictions ajoutée en E3 (6f5c119), désactivée par défaut : seul le texte des options change"),
    (r"^results/E3/E3\.0-invariants", None,
     "cas P3 et réécriture de l'invariant origine ajoutés en E4 (D4-16, b4b00bc) après le gel d'E3"),
    (r"^results/E3/E3\.1-proprietes\.json$", r"controllerCreates",
     "GovernanceStore réorganisé après E3 (b4b00bc, a8fe445, 8bcb539, 9fa415a) : la lecture statique du source ne trouve plus "
     "qu'une création directe dans recordConfiguration et recordDecision ; le verdict statique reste tenu"),
    (r"^results/G2/G2\.1", None,
     "models/g2/Reinjection.ecore étendu par MM-11 et MM-12 (D5-32 à D5-34, 22564aa) après G2.1 ; la liste close de "
     "G21Metamodel n'a pas suivi : relancé, G2.1 rend « en écart » sur ces 16 ajouts"),
]
# À une version figée, seules valent les explications qui ne tiennent pas à un changement du code : les autres disent justement
# pourquoi la version courante diffère, et ne doivent pas couvrir une différence apparue à la version qui a produit la sortie.
FROZEN_EXPLANATIONS = [e for e in EXPLANATIONS if e[0] == r"^results/E1\.9-proprietes\.json$"]
STEP_EXPLANATIONS = [
    ("E41Validation", r"NullPointerException",
     "rejoueur passé au format d'E4G2 (b1e8227 : chemin complet dans « file », champs renommés) ; E41Validation lit le format "
     "d'E4-final : lanceur jouable à l'étiquette E4-final seulement (de même e4_e42.py, e4_e43.py, e4_e44.py)"),
]


def compare_json(old, new):
    d = differences(normalize(json.loads(old.decode("utf-8"))), normalize(json.loads(new.decode("utf-8"))))
    parts = {"environnement": [x for x in d if ENVIRONMENT.search(x)], "temps": [x for x in d if TIMING.search(x)],
             "empreintesEntree": [x for x in d if INPUTS.search(x)]}
    seen = {x for v in parts.values() for x in v}
    parts["contenu"] = [x for x in d if x not in seen]
    if parts["contenu"]:
        return "diffère", parts
    if parts["empreintesEntree"]:
        return "sorties identiques, empreintes d'entrée changées", parts
    return "identique hors environnement et temps", parts


def compare_text(rel, old, new):
    o, n = old.replace(b"\r\n", b"\n").split(b"\n"), new.replace(b"\r\n", b"\n").split(b"\n")
    rows = [i for i in range(max(len(o), len(n))) if (o[i] if i < len(o) else None) != (n[i] if i < len(n) else None)]
    masked = [i for i in rows if i >= len(o) or i >= len(n) or COMMIT_HASH.sub(b"#", o[i]) != COMMIT_HASH.sub(b"#", n[i])]
    content = [i for i in masked if not (i < len(o) and i < len(n) and HEADER.match(o[i]) and HEADER.match(n[i]))]
    if masked and not content:
        detail = [f"ligne {i + 1} : « {o[i].decode('utf-8', 'replace')[:120]} » contre « {n[i].decode('utf-8', 'replace')[:120]} »"
                  for i in rows[:6]]
        return "diffère par l'en-tête d'exécution (date, commit) seulement", detail
    detail = [f"ligne {i + 1} : « {(o[i] if i < len(o) else b'').decode('utf-8', 'replace')[:120]} » contre "
              f"« {(n[i] if i < len(n) else b'').decode('utf-8', 'replace')[:120]} »" for i in rows[:6]]
    detail.append(f"{len(rows)} lignes différentes, {len(masked)} hors numéro de commit")
    if not masked:
        return "diffère par le numéro de commit seulement", detail
    if sorted(o) == sorted(n):
        return "mêmes lignes dans un autre ordre", detail
    if "temps" in rel and [FLOAT.sub(b"#", x) for x in o] == [FLOAT.sub(b"#", x) for x in n]:
        return "identique hors temps mesurés", detail
    if rel.endswith(".csv") and csv_without_timing(old) == csv_without_timing(new):
        return "identique hors temps mesurés", detail
    if rel.endswith(".xmi"):
        try:
            if xmi_canonical(old) == xmi_canonical(new):
                return "même modèle, éléments dans un autre ordre", detail
        except ET.ParseError as e:
            detail.append(f"XMI illisible : {e}")
    return "diffère", detail


def csv_without_timing(data):
    """Lignes d'un CSV sans ses colonnes de temps (en-tête reconnu par VOLATILE : …Ms, secondes, durée…)."""
    rows = list(csv.reader(io.StringIO(data.decode("utf-8", "replace"))))
    if not rows:
        return rows
    keep = [i for i, h in enumerate(rows[0]) if not VOLATILE.search(h)]
    return [[r[i] for i in keep if i < len(r)] for r in rows]


REF = re.compile(r"^/(\d*)((?:/@[\w]+\.\d+)+)$")


def xmi_canonical(data):
    """Un XMI d'EMF ramené à un multiensemble d'objets dont les références par position (/0/@element.5) sont remplacées par le type et
    le nom de l'objet visé : deux fichiers qui ne diffèrent que par l'ordre des objets donnent le même multiensemble."""
    root = ET.fromstring(data)
    xsi = "{http://www.w3.org/2001/XMLSchema-instance}type"
    tops = list(root) if root.tag.endswith("}XMI") else [root]
    paths = {}

    def walk(e, path):
        paths[path] = e
        counts = {}
        for c in e:
            tag = c.tag.split("}")[-1]
            walk(c, f"{path}/@{tag}.{counts.get(tag, 0)}")
            counts[tag] = counts.get(tag, 0) + 1

    for i, t in enumerate(tops):
        walk(t, f"/{i}" if len(tops) > 1 or root.tag.endswith("}XMI") else "/")

    # Noms générés dans l'ordre d'itération (E1.4, E1.5, E1.8) : ax15-SubClassOf, ce10-Intersection, facet23, lit24.
    numbered = re.compile(r"^(?:(?:ax|ce)\d+-|(?:facet|lit)\d+$)")

    def label(e, depth=0):
        """Un objet nommé par son type et son nom ; un objet au nom numéroté, par sa structure (récursivement)."""
        name = e.get("name") or e.get("uri") or ""
        if not numbered.match(name) or depth > 12:
            return f"{e.get(xsi) or e.tag}:{numbered.sub('', name)}"
        return f"{e.get(xsi) or e.tag}({';'.join(attrs_of(e, depth + 1))})"

    def resolve(token, depth):
        key = token if token in paths else ("/" + token.lstrip("/")) if ("/" + token.lstrip("/")) in paths else None
        return "→" + label(paths[key], depth) if key and token.startswith("/") else token

    def attrs_of(e, depth):
        return [f"{k}={' '.join(sorted(resolve(t, depth) for t in v.split()))}" for k, v in sorted(e.attrib.items())
                if k != "name" and not VOLATILE.search(k)]

    out = []
    for path, e in paths.items():
        parent = path.rsplit("/@", 1)[0] if "/@" in path else ""
        out.append((e.tag, label(e), tuple(attrs_of(e, 0)), label(paths[parent]) if parent in paths else ""))
    return sorted(out)


def classify(rel, old, new, explanations=None):
    """Verdict d'une sortie régénérée face à la sortie commitée, avec son explication connue s'il y en a une."""
    explanations = EXPLANATIONS if explanations is None else explanations
    if rel.endswith(".json"):
        try:
            verdict, detail = compare_json(old, new)
        except ValueError as e:
            verdict, detail = "diffère", [f"JSON illisible : {e}"]
    elif old.replace(b"\r\n", b"\n") == new.replace(b"\r\n", b"\n"):
        verdict, detail = "identique aux fins de ligne près", []
    else:
        verdict, detail = compare_text(rel, old, new)
    entry = {"fichier": rel, "verdict": verdict, "detail": detail}
    if verdict == "diffère":
        content = detail["contenu"] if isinstance(detail, dict) else None
        entry["explication"] = next((t for f, pat, t in explanations if re.search(f, rel)
                                     and (pat is None or (content and all(re.search(pat, x) for x in content)))), None)
    return entry


def compare_changes(keep=None):
    """Fichiers suivis modifiés (sorties régénérées) comparés aux commités ; chaque fichier qui diffère est copié dans keep."""
    out = []
    names = [n for n in git("diff", "--name-only", "--", ".").splitlines() if n]
    for name in names:
        rel = name.split("CWM_EMF-master/", 1)[-1]
        p = ROOT / rel
        old = subprocess.run(["git", "-C", str(ROOT), "show", f"HEAD:./{rel}"], capture_output=True).stdout
        new = p.read_bytes() if p.exists() else b""
        if old == new:
            continue
        if keep is not None and p.exists():
            (keep / rel).parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(p, keep / rel)
        out.append(classify(rel, old, new))
    untracked = [n for n in git("status", "--porcelain", "--untracked-files=all", "--", "results").splitlines()
                 if n.startswith("??") and "verification-lanceurs" not in n]
    out += [{"fichier": n[3:].split("CWM_EMF-master/", 1)[-1], "verdict": "nouveau", "detail": ""} for n in untracked]
    return out


STAMP = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")


def keep_dir(level):
    """Copies des sorties régénérées qui diffèrent des commitées, hors du dépôt, pour les examiner après le rétablissement."""
    return cp_cache() / f"sorties-niveau{level}-{STAMP}"


def restore():
    """Sorties rétablies dans l'état commité ; les rapports de vérification sont gardés."""
    git("checkout", "--", ".")
    git("clean", "-fdq", "-e", "verification-lanceurs", "--", "results")


def level0():
    rep = {"fichiersManquants": [], "pyCompile": [], "epreuves": []}
    for key, entry in CATALOGUE.items():
        for f in files_of(entry):
            if not f.exists():
                rep["fichiersManquants"].append({"entree": key, "fichier": str(f.relative_to(ROOT))})
    scripts = sorted(set(list((ROOT / "scripts").glob("*.py")) + list(ROOT.glob("results/**/*.py")) + list(ROOT.glob("demo/**/*.py"))
                         + list(ROOT.glob("rejoueur/**/*.py"))))
    for s in scripts:  # compilation en mémoire : aucun .pyc écrit
        if "__pycache__" in s.parts or "site" in s.parts:
            continue
        try:
            compile(s.read_bytes(), str(s), "exec", dont_inherit=True)
        except (SyntaxError, ValueError) as e:
            rep["pyCompile"].append({"fichier": str(s.relative_to(ROOT)), "erreur": str(e)[:300]})
    tests = sorted(p for p in scripts if p.name.startswith("test_") and "__pycache__" not in p.parts
                   and "rejoueur" not in p.relative_to(ROOT).parts)
    local = pathlib.Path(tempfile.mkdtemp(prefix="cwmk-lanceurs-epreuves-"))
    env = {**os.environ, "LOCALAPPDATA": str(local)}  # aucune épreuve ne voit les dossiers des campagnes
    runs = [([str(t)], t.parent, str(t.relative_to(ROOT))) for t in tests if t.relative_to(ROOT).as_posix() not in DEPENDENT_TESTS]
    # Le rejoueur se teste comme le dit tests/__init__.py : découverte depuis son dossier (sys.path posé par unittest).
    runs.append((["-m", "unittest", "discover", "-s", "tests", "-t", "."], ROOT / "rejoueur", "rejoueur/tests (unittest discover)"))
    for args, cwd, label in runs:
        t0 = time.time()
        p = subprocess.run([sys.executable, "-I", *args], cwd=str(cwd), capture_output=True, text=True, encoding="utf-8",
                           errors="replace", timeout=1800, env=env)
        tail = (p.stderr or p.stdout).strip().splitlines()[-1:] or [""]
        rep["epreuves"].append({"fichier": label, "code": p.returncode, "secondes": round(time.time() - t0), "fin": tail[0][:200]})
    rep["epreuvesDependantes"] = [{"fichier": k, "jouee": v} for k, v in DEPENDENT_TESTS.items()]
    return rep


CHECKER = r"""
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
public class VerifierClasses {
    public static void main(String[] a) throws Exception {
        int bad = 0;
        for (String name : Files.readAllLines(Path.of(a[0]))) {
            if (name.isBlank()) continue;
            try {
                Class<?> c = Class.forName(name.trim(), false, VerifierClasses.class.getClassLoader());
                Method m = c.getMethod("main", String[].class);
                if (!Modifier.isStatic(m.getModifiers())) throw new IllegalStateException("main non statique");
                System.out.println("ok " + name);
            } catch (Throwable t) {
                bad++;
                System.out.println("ECHEC " + name + " : " + t);
            }
        }
        System.exit(bad == 0 ? 0 : 1);
    }
}
"""


def main_classes():
    out = []
    for p in sorted(ROOT.glob("modules/*/src/main/java/**/*.java")):
        src = p.read_text(encoding="utf-8", errors="replace")
        if re.search(r"public static void main\(", src):
            pkg = re.search(r"^package ([\w.]+);", src, re.M)
            out.append((pkg.group(1) + "." if pkg else "") + p.stem)
    return out


def pg_driver():
    """Le pilote JDBC de PostgreSQL le plus récent du dépôt Maven local (lu, jamais écrit), ou None."""
    base = pathlib.Path.home() / ".m2/repository/org/postgresql/postgresql"
    jars = [j for j in base.glob("*/postgresql-*.jar") if not j.name.endswith("-sources.jar")]
    key = lambda j: [int(x) for x in re.findall(r"\d+", j.parent.name)]
    return str(max(jars, key=key)) if jars else None


def level1(a, env, only=()):
    rep = {"classpath": None, "classes": [], "scriptsJava": [], "generateurs": [], "comparaison": []}
    cp = build_classpath(a.mvn, a.java_home)
    rep["classpath"] = len(cp.split(os.pathsep))
    javac = str(pathlib.Path(a.java_home) / "bin" / ("javac.exe" if os.name == "nt" else "javac"))
    with tempfile.TemporaryDirectory() as d:
        (pathlib.Path(d) / "VerifierClasses.java").write_text(CHECKER, encoding="utf-8")
        (pathlib.Path(d) / "classes.txt").write_text("\n".join(main_classes()), encoding="utf-8")
        p = subprocess.run([java_bin(a.java_home), "-cp", cp, str(pathlib.Path(d) / "VerifierClasses.java"), str(pathlib.Path(d) / "classes.txt")],
                           capture_output=True, text=True, encoding="utf-8", errors="replace")
        for line in p.stdout.splitlines():
            ok, _, rest = line.partition(" ")
            rep["classes"].append({"classe": rest.split(" : ")[0], "statut": "ok" if ok == "ok" else "échec",
                                   "detail": rest.split(" : ", 1)[1] if " : " in rest else ""})
        # Lanceurs Java en un seul fichier (scripts/*.java) : compilés contre le même classpath, sans rien écrire dans le dépôt.
        driver = pg_driver()
        for s in sorted((ROOT / "scripts").glob("*.java")):
            out = pathlib.Path(d) / ("javac-" + s.stem)
            # Les lanceurs PostgreSQL (K2-plans, K2-temps, B2) se lancent avec le pilote sur le classpath (« java -cp <pilote> ») :
            # on le leur donne ici aussi, et on le dit.
            uses_pg = "org.postgresql" in s.read_text(encoding="utf-8", errors="replace")
            path = cp + (os.pathsep + driver if uses_pg and driver else "")
            p = subprocess.run([javac, "-encoding", "UTF-8", "-proc:none", "-cp", path, "-d", str(out), str(s)], capture_output=True,
                               text=True, encoding="utf-8", errors="replace")
            rep["scriptsJava"].append({"fichier": f"scripts/{s.name}", "statut": "ok" if p.returncode == 0 else "échec",
                                       "pilote": driver if uses_pg else None,
                                       "detail": (p.stderr or p.stdout).strip()[-300:] if p.returncode else ""})
    for args, cwd in GENERATORS:
        if only and not any(o in " ".join(args) for o in only):
            continue
        t0 = time.time()
        p = subprocess.run([sys.executable, "-I", *args], cwd=str(ROOT / cwd), env=env, capture_output=True, text=True,
                           encoding="utf-8", errors="replace")
        rep["generateurs"].append({"commande": " ".join(args), "dossier": cwd, "code": p.returncode, "secondes": round(time.time() - t0),
                                   "fin": ((p.stderr or p.stdout).strip().splitlines() or [""])[-1][:300]})
    rep["comparaison"] = compare_changes(keep_dir(1))
    rep["sortiesGardees"] = str(keep_dir(1))
    restore()
    return rep


def level2(a, only):
    """Lanceurs légers joués pour de bon, %LOCALAPPDATA% redirigé : rien n'est lu ni écrit dans les dossiers des campagnes."""
    local = pathlib.Path(a.local).resolve()
    for forbidden in ("cwmk-e3", "cwmk-e4", "cwmk-g2"):
        if (REAL_LOCAL / forbidden).resolve() in [local, *local.parents]:
            fail(f"dossier local interdit : {local}")
    local.mkdir(parents=True, exist_ok=True)
    for old in (local / "cwmk-g2").glob("runs-*"):  # référentiels d'une vérification précédente (jamais ceux des campagnes)
        shutil.rmtree(old)
    env = {**os.environ, "LOCALAPPDATA": str(local), "G2_VERROU": str(REAL_LOCAL / "cwmk-g2" / "verrou.json")}
    cp = build_classpath(a.mvn, a.java_home)
    log = local / f"niveau2-{commit()}.log"
    # Chemin donné, et chemin réel : sous une application empaquetée (MSIX), %LOCALAPPDATA% peut être virtualisé.
    rep = {"local": str(a.local), "localReel": str(local), "entrees": []}
    for key, (exp, title, steps, n2) in CATALOGUE.items():
        if not n2 or (only and key not in only):
            continue
        t0 = time.time()
        results = [run_step(steps[i], cp, a.java_home, env, log, floor=PLANCHER) for i in n2]
        for r in results:
            if r["statut"] == "échec":
                r["explication"] = next((t for lab, pat, t in STEP_EXPLANATIONS
                                         if lab == r["etape"] and re.search(pat, r.get("fin", ""))), None)
        rep["entrees"].append({"entree": key, "experience": exp, "titre": title, "etapes": results,
                               "secondes": round(time.time() - t0)})
        print(f"[niveau 2] {key} : {', '.join(r['statut'] for r in results)} ({time.time() - t0:.0f} s)", flush=True)
    rep["comparaison"] = compare_changes(keep_dir(2))
    rep["sortiesGardees"] = str(keep_dir(2))
    rep["journal"] = str(log)
    restore()
    return rep


# ------------------------------------------------------------------------------------------------------------ versions figées


@functools.lru_cache(maxsize=None)
def toplevel_prefix():
    """Chemin de la racine des expériences dans le dépôt git (« CWM_EMF-master/ »)."""
    return git("rev-parse", "--show-prefix")


def head_blobs(rels):
    """Contenu de chaque chemin (relatif à la racine) dans HEAD, en un seul processus git cat-file ; None s'il n'y est pas."""
    if not rels:
        return {}
    prefix = toplevel_prefix()
    p = subprocess.run(["git", "-C", str(ROOT), "cat-file", "--batch"], capture_output=True,
                       input="".join(f"HEAD:{prefix}{r}\n" for r in rels).encode("utf-8"))
    data, pos, out = p.stdout, 0, {}
    for r in rels:
        nl = data.index(b"\n", pos)
        head = data[pos:nl].split()
        pos = nl + 1
        out[r] = None
        if len(head) == 3 and head[2].isdigit():  # « <oid> <type> <taille> », suivi du contenu
            size = int(head[2])
            if head[1] == b"blob":
                out[r] = data[pos:pos + size]
            pos += size + 1
    return out


def head_listing(directory):
    """Sorties JSON suivies (dans HEAD) sous un dossier relatif à la racine."""
    prefix = toplevel_prefix()
    names = git("ls-tree", "-r", "--name-only", "--full-tree", "HEAD", "--", prefix + directory).splitlines()
    return sorted(n[len(prefix):] for n in names if n.startswith(prefix) and n.endswith(".json"))


COMMIT_KEYS = ("gitCommit", "commit", "codeCommit")
DIRTY_KEYS = ("gitWorkingTreeModified", "arbreModifie", "arbre")
MD_COMMIT = re.compile(rb"^\s*-?\s*Commit\s*:\s*`?([0-9a-f]{7,40})", re.M)


def as_dirty(v):
    """Arbre modifié lors de la production : booléen, liste des fichiers modifiés, ou sortie de git status ; None s'il n'est pas dit."""
    if isinstance(v, bool):
        return v
    if isinstance(v, str):
        return bool(v.strip())
    if isinstance(v, list):
        return bool(v)
    return None


def recorded_commit(rel, data):
    """Commit inscrit dans une sortie (métadonnées JSON, ou en-tête « Commit : » d'un rapport Markdown) et état de l'arbre."""
    if rel.endswith(".json"):
        try:
            d = json.loads(data.decode("utf-8"))
        except ValueError:
            return None, None
        for holder in ((d.get("metadata"), d) if isinstance(d, dict) else ()):
            if isinstance(holder, dict):
                c = next((holder[k] for k in COMMIT_KEYS if isinstance(holder.get(k), str)), None)
                if c and re.fullmatch(r"[0-9a-f]{7,40}", c):
                    return c, as_dirty(next((holder[k] for k in DIRTY_KEYS if k in holder), None))
        return None, None
    m = MD_COMMIT.search(data)
    return (m.group(1).decode(), None) if m else (None, None)


_RESOLVED = {}


def resolve_commit(c):
    """Commit complet, ou None s'il n'est pas dans le dépôt."""
    if c not in _RESOLVED:
        _RESOLVED[c] = git("rev-parse", "--verify", "--quiet", c + "^{commit}") or None
    return _RESOLVED[c]


@functools.lru_cache(maxsize=None)
def tags_of(full):
    return tuple(git("tag", "--points-at", full).split()) if full else ()


def witness_info(witness):
    """Version figée désignée par un témoin (chemin, dossier « …/ », ou liste de chemins), lue dans HEAD : commits trouvés, source
    (« inscrit » dans la sortie, ou « versé » : commit qui a versé une sortie sans commit inscrit), état de l'arbre."""
    paths = [witness] if isinstance(witness, str) else list(witness)
    files, in_dirs = [], set()
    for p in paths:
        if p.endswith("/"):
            listed = head_listing(p)
            files += listed
            in_dirs.update(listed)
        else:
            files.append(p)
    blobs = head_blobs(files)
    rows, ignored, missing = [], 0, []
    for f in files:
        if blobs.get(f) is None:
            missing.append(f)
            continue
        c, dirty = recorded_commit(f, blobs[f])
        source = "inscrit"
        if c is None:
            if f in in_dirs:  # fichier d'un dossier de campagne sans commit (préparation) : pas une sortie de run
                ignored += 1
                continue
            c, dirty, source = git("log", "-1", "--format=%H", "--", f), None, "versé"
        rows.append((f, resolve_commit(c) if c else None, dirty, source, c))
    versions = collections.Counter(r[1] for r in rows)
    full = next(iter(versions)) if len(versions) == 1 and not missing else None
    dirt = [r[2] for r in rows]
    return {"temoins": paths, "fichiers": len(rows), "ignores": ignored, "absents": missing,
            "introuvables": sorted({r[4] for r in rows if r[1] is None}),
            "versions": {(k[:7] if k else "introuvable"): n for k, n in versions.items()},
            "sources": sorted({r[3] for r in rows}),
            "arbreModifie": True if any(x is True for x in dirt) else False if dirt and all(x is False for x in dirt) else None,
            "version": full[:7] if full else None, "complet": full, "etiquettes": tags_of(full)}


def versions_rows(keys=None):
    rows = []
    for key, (exp, title, steps, _) in CATALOGUE.items():
        if key not in TEMOINS or (keys and key not in keys):
            continue
        for i, s in enumerate(steps):
            w = TEMOINS[key][i]
            row = {"entree": key, "experience": exp, "etape": i, "libelle": step_label(s)}
            if w is None:
                row["raison"] = "note" if "note" in s else "épreuve, sans sortie propre"
            else:
                row.update(witness_info(w))
            rows.append(row)
    return rows


def cmd_versions(a):
    rows = versions_rows()
    print("| Entrée | Étape | Témoin | Version figée | Source | Arbre modifié |")
    print("|---|---|---|---|---|---|")
    for r in rows:
        if "raison" in r:
            print(f"| `{r['entree']}` | {r['libelle']} | – | {r['raison']} | – | – |")
            continue
        ver = (f"`{r['version']}`" + (f" ({', '.join(r['etiquettes'])})" if r["etiquettes"] else "") if r["version"]
               else "plusieurs : " + ", ".join(f"`{k}` ×{n}" for k, n in r["versions"].items()))
        dirty = {True: "oui", False: "non", None: "non dit"}[r["arbreModifie"]]
        print(f"| `{r['entree']}` | {r['libelle']} | {', '.join(r['temoins'])} ({r['fichiers']}) | {ver} | {', '.join(r['sources'])} | {dirty} |")
    out = ROOT / "results/G2/verification-lanceurs"
    out.mkdir(parents=True, exist_ok=True)
    meta = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": commit(),
            "lanceurModifie": bool(git("status", "--porcelain", "--", "scripts/lancer.py"))}
    (out / "versions-figees.json").write_text(json.dumps({"metadata": meta, "etapes": rows}, ensure_ascii=False, indent=1) + "\n",
                                               encoding="utf-8")
    return 0


def replayable(key, i):
    """Étape que --figee sait rejouer hors des dossiers des campagnes : celles du niveau 2, et les générateurs de rapports."""
    _, _, steps, n2 = CATALOGUE[key]
    s = steps[i]
    return bool(n2 and i in n2) or ("py" in s and (s.get("cwd") or ".", s["py"]) in {(cwd, args[0]) for args, cwd in GENERATORS})


def frozen_plan(selection):
    """Étapes choisies groupées par version figée (commit complet), et celles qui ne se rejouent pas figées, avec la raison."""
    groups, skipped = {}, []
    for key, i in selection:
        step = CATALOGUE[key][2][i]
        base = {"entree": key, "etape": i, "libelle": step_label(step)}
        w = TEMOINS[key][i] if key in TEMOINS else None
        if key not in TEMOINS:
            skipped.append({**base, "raison": "entrée sans témoins"})
        elif w is None:
            skipped.append({**base, "raison": "note" if "note" in step else "épreuve, sans sortie propre : jouée sur la version courante"})
        elif not replayable(key, i):
            info = witness_info(w)
            skipped.append({**base, "raison": "étape de campagne ou d'analyse, qui lit ou écrit les dossiers des campagnes : sa version figée "
                                              "est donnée, --figee ne la rejoue pas", "version": info["version"]})
        else:
            info = witness_info(w)
            if info["complet"]:
                groups.setdefault(info["complet"], []).append((key, i, info))
            else:
                skipped.append({**base, "raison": "plusieurs versions" if len(info["versions"]) > 1 else "version introuvable",
                                "versions": info["versions"], "absents": info["absents"]})
    return groups, skipped


def frozen_need(steps, light=True):
    worst = 0
    for s in steps:
        if "run" in s:
            worst = max(worst, BESOIN["S2"] if s["run"]["scenario"] == "S2" else BESOIN["S0"])
        elif "java" in s:
            worst = max(worst, BESOIN["baseOulad"] if step_label(s) in BASE_OULAD else BESOIN["java"])
    return BESOIN["arbre" if light else "arbreComplet"] + worst + BESOIN["marge"]


def is_light(items):
    """Worktree allégé seulement si toutes les étapes sont du niveau 2 : ce sont les seules dont on a vérifié qu'elles ne lisent pas
    les sorties lourdes de results/. Les générateurs, verdicts et analyses, eux, les lisent : worktree complet."""
    return all(CATALOGUE[k][3] and i in CATALOGUE[k][3] for k, i, _ in items)


def frozen_tree(full, base, light=True):
    """Worktree détaché à la version full, allégé ou complet ; les CSV d'OULAD non suivis y sont des liens physiques."""
    top = base / full[:7]
    if top.exists():  # reste d'un jeu interrompu
        git("worktree", "remove", "--force", str(top))
        shutil.rmtree(top, ignore_errors=True)
        git("worktree", "prune")
    base.mkdir(parents=True, exist_ok=True)
    git_checked("worktree", "add", "--detach", "--no-checkout", str(top), full)
    prefix = toplevel_prefix()
    if light:
        git_checked("sparse-checkout", "set", "--no-cone", "/*", *[f"!/{prefix}{p}" for p in FIGEES_EXCLUES], root=top)
    git_checked("checkout", root=top)
    root = top / prefix.rstrip("/")
    linked = 0
    for f in sorted((ROOT / "data/oulad").glob("*.csv")):
        dst = root / "data/oulad" / f.name
        if not dst.exists():
            dst.parent.mkdir(parents=True, exist_ok=True)
            os.link(f, dst)
            linked += 1
    return top, root, linked


def drop_tree(top):
    git("worktree", "remove", "--force", str(top))
    shutil.rmtree(top, ignore_errors=True)
    git("worktree", "prune")


def sha256_file(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            h.update(block)
    return h.hexdigest()


def oulad_check():
    """CSV d'OULAD de cette copie (que les liens physiques partagent) dont l'empreinte ne suit plus data/oulad/SHA256SUMS."""
    bad = []
    for line in (ROOT / "data/oulad/SHA256SUMS").read_text(encoding="utf-8").splitlines():
        parts = line.split()
        if len(parts) >= 2:
            p = ROOT / "data/oulad" / parts[-1].lstrip("*")
            if p.exists() and sha256_file(p) != parts[0].lower():
                bad.append(p.name)
    return bad


SKIP_DIRS = {".git", "target", "__pycache__", "node_modules"}


def written_since(root, t0):
    """Fichiers écrits dans root depuis t0, hors classes compilées et dépôt git."""
    out = []
    for d, dirs, names in os.walk(root):
        dirs[:] = [x for x in dirs if x not in SKIP_DIRS]
        for n in names:
            p = pathlib.Path(d) / n
            try:
                if p.stat().st_mtime >= t0:
                    out.append(p)
            except OSError:
                pass
    return sorted(out)


DATED = "identique, hors empreintes de sorties datées"


def settle_manifests(comparison):
    """Un manifeste qui ne diffère que par l'empreinte de sorties contenant la date d'exécution : admis si chacune de ces sorties est
    comparée dans le même jeu et y est « identique hors environnement et temps ». Sinon, la différence reste."""
    verdicts = {c["fichier"]: c["verdict"] for c in comparison}
    for c in comparison:
        content = c["detail"].get("contenu") if c["verdict"] == "diffère" and isinstance(c["detail"], dict) else None
        if content and all(p.startswith("/sorties/") and verdicts.get(p[len("/sorties/"):]) == "identique hors environnement et temps"
                           for p in content):
            c["verdict"] = DATED
    return comparison


def compare_frozen(root, files, keep):
    """Fichiers écrits à une version figée, comparés aux sorties commitées de la version courante (HEAD)."""
    rels = [p.relative_to(root).as_posix() for p in files]
    heads = head_blobs(rels)
    out = []
    for p, rel in zip(files, rels):
        new, old = p.read_bytes(), heads.get(rel)
        if old is None:
            out.append({"fichier": rel, "verdict": "nouveau", "detail": ""})
            continue
        if old == new:
            out.append({"fichier": rel, "verdict": "identique", "detail": ""})
            continue
        entry = classify(rel, old, new, FROZEN_EXPLANATIONS)
        (keep / rel).parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(p, keep / rel)
        out.append(entry)
    return settle_manifests(out)


def frozen_keep():
    return cp_cache() / f"sorties-figees-{STAMP}"


def check_dirs(local, base):
    for forbidden in ("cwmk-e3", "cwmk-e4", "cwmk-g2"):
        if (REAL_LOCAL / forbidden).resolve() in [local, *local.parents]:
            fail(f"dossier local interdit : {local}")
    top = pathlib.Path(git("rev-parse", "--show-toplevel")).resolve()
    for d in (local, base):
        if top in [d, *d.parents]:
            fail(f"dossier dans le dépôt : {d}")


def group_status(steps):
    """« joué » si toutes les étapes ont réussi, « partiel » sinon."""
    return "joué" if steps and all(s["statut"] == "ok" for s in steps) else "partiel"


def frozen_ok(rep):
    """Jeu réussi : chaque version jouée en entier, aucune sortie qui diffère sans explication, données d'OULAD intactes, et aucune
    étape écartée pour sa version (notes et épreuves mises à part)."""
    return (bool(rep["versions"]) and all(g["statut"] == "joué" and not g.get("ouladModifies") for g in rep["versions"])
            and not any(c["verdict"] == "diffère" and not c.get("explication") for g in rep["versions"] for c in g["comparaison"])
            and not any("version" in s["raison"] and "versions" in s for s in rep["nonFigees"]))


def run_frozen(selection, a):
    """Étapes choisies rejouées à leurs versions figées, une version après l'autre, chacune dans son worktree, retiré ensuite."""
    local, base = pathlib.Path(a.local).resolve(), pathlib.Path(a.figees).resolve()
    check_dirs(local, base)
    local.mkdir(parents=True, exist_ok=True)
    groups, skipped = frozen_plan(selection)
    rep = {"local": str(a.local), "localReel": str(local), "figees": str(base), "versions": [], "nonFigees": skipped,
           "exclusDesWorktrees": FIGEES_EXCLUES, "besoinGo": {k: v / GO for k, v in BESOIN.items()}, "plancherGo": PLANCHER / GO}
    for full, items in groups.items():
        short = full[:7]
        steps = [CATALOGUE[k][2][i] for k, i, _ in items]
        g = {"version": short, "complet": full, "etiquettes": tags_of(full), "dateDuCommit": git("log", "-1", "--format=%cs", full),
             "entrees": list(dict.fromkeys(k for k, _, _ in items)), "etapes": [], "comparaison": []}
        light = is_light(items)
        g["worktree"] = "allégé" if light else "complet"
        need, free = frozen_need(steps, light), shutil.disk_usage(str(local)).free
        g["disque"] = {"libreAvantGo": round(free / GO, 2), "demandeGo": round(need / GO, 2)}
        if free < need:
            g["statut"] = "non joué : espace disque insuffisant"
            g["etapes"] = [{"entree": k, "etape": step_label(CATALOGUE[k][2][i]), "statut": "non joué"} for k, i, _ in items]
            rep["versions"].append(g)
            print(f"[figée {short}] non jouée : {free / GO:.2f} Go libres, {need / GO:.2f} Go demandés", flush=True)
            continue
        top, glocal, t_start = None, local / short, time.time()
        try:
            top, root, g["liensOulad"] = frozen_tree(full, base, light)
            if any("run" in s for s in steps):
                absent = [x for x in FIGEES_ENTREES_RUN if not (root / x).exists()]
                if absent:
                    fail(f"entrées d'E3Run absentes du worktree allégé : {absent}")
            glocal.mkdir(parents=True, exist_ok=True)
            env = {**os.environ, "LOCALAPPDATA": str(glocal), "G2_VERROU": str(REAL_LOCAL / "cwmk-g2" / "verrou.json")}
            cache = local / f"cp-{short}"  # hors du worktree : le journal de compilation reste après son retrait
            for stale in ("cp.txt", "mvn.log"):  # classpath et journal d'un worktree précédent, dont les classes n'existent plus
                (cache / stale).unlink(missing_ok=True)
            cp = ""
            if any("java" in s or "run" in s for s in steps):
                cp = build_classpath(a.mvn, a.java_home, root=root, cache=cache)
                g["classpath"], g["greffonDependances"] = len(cp.split(os.pathsep)), dependency_plugin()
            g["preparationSecondes"] = round(time.time() - t_start)
            log, t0 = local / f"figee-{short}.log", time.time()
            stop, files = None, {}
            for k, i, info in items:
                step = CATALOGUE[k][2][i]
                t_step = time.time()
                for f in sorted(REAL_LOCAL.glob(FIGEES_LECTURES[step["py"]])) if step.get("py") in FIGEES_LECTURES else []:
                    target = glocal / f.relative_to(REAL_LOCAL)
                    target.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copyfile(f, target)
                if stop:  # disque presque plein : les étapes suivantes de la version ne sont pas lancées
                    r = {"etape": step_label(step), "statut": "non joué", "fin": f"après l'arrêt de {stop}"}
                else:
                    r = run_step(step, cp, a.java_home, env, log, root=root, copy_s2=True, floor=PLANCHER)
                    print(f"[figée {short}] {k} {r['etape']} : {r['statut']} ({r['secondes']} s)", flush=True)
                r.update({"entree": k, "temoin": info["temoins"]})
                g["etapes"].append(r)
                if r["statut"] == "arrêté":
                    stop = r["etape"]
                if not light:
                    # Un générateur part de l'état commité de sa version, pas des sorties réécrites par le précédent.
                    for c in compare_frozen(root, written_since(root, t_step), frozen_keep() / short):
                        files[c["fichier"]] = c
                    git("checkout", "--", ".", root=top)
                    git("clean", "-fdq", "--", toplevel_prefix() + "results", root=top)
            g["comparaison"] = list(files.values()) if not light else compare_frozen(root, written_since(root, t0), frozen_keep() / short)
            g["statut"], g["journal"] = group_status(g["etapes"]), str(log)
        except SystemExit as e:
            g["statut"] = f"échec : {e}"
        finally:
            lows = [s["disqueLibreMinGo"] for s in g["etapes"] if "disqueLibreMinGo" in s]
            g["disque"]["libreMinGo"] = min(lows) if lows else None
            if not a.garder:
                if top is not None:
                    drop_tree(top)
                shutil.rmtree(glocal, ignore_errors=True)
            g["disque"]["libreApresGo"] = round(shutil.disk_usage(str(local)).free / GO, 2)
        g["ouladModifies"] = oulad_check()
        g["secondes"] = round(time.time() - t_start)
        rep["versions"].append(g)
    rep["sortiesGardees"] = str(frozen_keep())
    return rep


def write_report(level, rep, a, stem=None):
    out = ROOT / "results/G2/verification-lanceurs"
    out.mkdir(parents=True, exist_ok=True)
    stamp = datetime.datetime.now().strftime("%Y%m%d-%H%M%S")
    meta = {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": commit(),
            "branche": git("rev-parse", "--abbrev-ref", "HEAD"), "niveau": level, "python": sys.version.split()[0],
            "javaHome": str(a.java_home) if a.java_home else None,
            "lanceurModifie": bool(git("status", "--porcelain", "--", "scripts/lancer.py"))}
    path = out / f"{stem or f'niveau{level}'}-{stamp}.json"
    path.write_text(json.dumps({"metadata": meta, **rep}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return path


def frozen_selection(patterns):
    """Étapes du niveau 2 des entrées qui ont des témoins, filtrées par motifs (« e1.* »)."""
    return [(k, i) for k, (_, _, _, n2) in CATALOGUE.items() if n2 and k in TEMOINS
            and (not patterns or any(fnmatch.fnmatch(k, p) for p in patterns)) for i in n2]


def frozen_generators(patterns):
    """Étapes qui sont des générateurs de rapports (GENERATORS), dans les entrées qui ont des témoins."""
    return [(k, i) for k, (_, _, steps, n2) in CATALOGUE.items() if k in TEMOINS
            and (not patterns or any(fnmatch.fnmatch(k, p) for p in patterns))
            for i in range(len(steps)) if replayable(k, i) and not (n2 and i in n2)]


def cmd_verifier(a):
    level = a.niveau
    if a.figee:
        # Le code joué vient des versions figées et la référence des comparaisons est HEAD : l'état de l'arbre de cette copie n'entre
        # ni dans l'un ni dans l'autre (il est inscrit dans le rapport).
        if level not in (1, 2) or not a.local:
            fail("--figee se joue avec --niveau 1 (générateurs) ou 2, et --local <dossier>")
        patterns = a.seulement.split(",") if a.seulement else []
        selection = frozen_selection(patterns) if level == 2 else frozen_generators(patterns)
        if not selection:
            fail("aucune étape choisie")
        with Lock(f"vérification des lanceurs, niveau {level} aux versions figées"):
            rep = run_frozen(selection, a)
        print("rapport :", write_report(level, rep, a, stem="figee" if level == 2 else "figee-generateurs"))
        return 0 if frozen_ok(rep) else 1
    only = set(a.seulement.split(",")) if a.seulement else set()
    dirty = git("status", "--porcelain", "--untracked-files=no", "--", ".") or any(
        n.startswith("??") and "verification-lanceurs" not in n
        for n in git("status", "--porcelain", "--untracked-files=all", "--", "results").splitlines())
    if level >= 1 and dirty:
        fail("arbre modifié : la vérification réécrit des sorties et les rétablit ; lancer sur un arbre propre, dans un dossier isolé")
    reports = {}
    lower = not a.seul  # --seul : ce niveau seulement, les niveaux inférieurs ayant déjà leurs rapports
    if lower or level == 0:
        reports[0] = level0()
        print(f"[niveau 0] manquants {len(reports[0]['fichiersManquants'])}, py_compile {len(reports[0]['pyCompile'])} échecs, "
              f"épreuves {sum(1 for e in reports[0]['epreuves'] if e['code'])} en échec sur {len(reports[0]['epreuves'])}", flush=True)
    if level >= 1 and (lower or level == 1):
        with Lock("vérification des lanceurs, niveau 1 (mvn compile, générateurs)"):
            reports[1] = level1(a, dict(os.environ), only if level == 1 else ())
        c = reports[1]
        print(f"[niveau 1] classes {sum(1 for x in c['classes'] if x['statut'] == 'ok')}/{len(c['classes'])}, scripts Java "
              f"{sum(1 for x in c['scriptsJava'] if x['statut'] == 'ok')}/{len(c['scriptsJava'])}, générateurs "
              f"{sum(1 for g in c['generateurs'] if g['code'] == 0)}/{len(c['generateurs'])}, fichiers qui diffèrent "
              f"{sum(1 for x in c['comparaison'] if x['verdict'] == 'diffère')}", flush=True)
    if level >= 2:
        if not a.local:
            fail("--local <dossier> est demandé au niveau 2")
        with Lock("vérification des lanceurs, niveau 2 (lanceurs légers, LOCALAPPDATA redirigé)"):
            reports[2] = level2(a, only)
    paths = [str(write_report(k, v, a)) for k, v in reports.items()]
    print("rapports :", ", ".join(paths))
    return 0


def cmd_rapport(a):
    """Synthèse en Markdown des derniers rapports de vérification (un par niveau), sans rien rejouer."""
    out = ROOT / "results/G2/verification-lanceurs"
    latest = {k: sorted(out.glob(f"niveau{k}-*.json"))[-1] for k in (0, 1, 2) if list(out.glob(f"niveau{k}-*.json"))}
    reps = {k: json.loads(p.read_text(encoding="utf-8")) for k, p in latest.items()}
    kept2 = reps.get(2, {}).get("sortiesGardees")
    redone = {}
    for k in (1, 2):
        if k in reps:
            keep = reps[k].get("sortiesGardees") or (kept2.replace("sorties-niveau2-", "sorties-niveau1-") if kept2 and k == 1 else None)
            reps[k]["comparaison"], redone[k] = reclassify(reps[k], keep)
    L = ["# Vérification des lanceurs", "",
         f"Produit par `scripts/lancer.py rapport` à partir de : {', '.join(f'`{p.name}`' for p in latest.values())}.",
         "Chaque chiffre vient de ces rapports JSON ; les explications citent l'historique du dépôt (`EXPLANATIONS` du lanceur).",
         "Les verdicts de comparaison sont recalculés par le comparateur de cette version du lanceur, à partir des sorties régénérées "
         f"gardées hors du dépôt (niveaux recalculés : {', '.join(str(k) for k, v in redone.items() if v) or 'aucun'}) ; "
         "le détail est dans `synthese-lanceurs.json`.", ""]
    n = len(CATALOGUE)
    L += [f"Catalogue : {n} entrées ({', '.join(f'{e} {sum(1 for v in CATALOGUE.values() if v[0] == e)}' for e in dict.fromkeys(v[0] for v in CATALOGUE.values()))}).", ""]
    if 0 in reps:
        r = reps[0]
        bad = [e for e in r["epreuves"] if e["code"]]
        L += ["## Niveau 0 : existence, compilation, épreuves", "", f"- Version du code : `{r['metadata']['commit']}`.",
              f"- Fichiers du catalogue manquants : {len(r['fichiersManquants'])}.",
              f"- Scripts Python qui ne se compilent pas : {len(r['pyCompile'])}.",
              f"- Épreuves Python : {len(r['epreuves']) - len(bad)} réussies sur {len(r['epreuves'])}"
              + (f" ; en échec : {', '.join(e['fichier'] for e in bad)}" if bad else "") + ".",
              f"- Épreuves jouées au niveau 2, après le lanceur qui écrit ce qu'elles lisent : "
              f"{', '.join(d['fichier'] for d in r.get('epreuvesDependantes', []))}.", ""]
    if 1 in reps:
        r = reps[1]
        L += ["## Niveau 1 : compilation, chargement, générateurs", "", f"- Version du code : `{r['metadata']['commit']}`.",
              f"- Classpath : {r['classpath']} entrées (mvn -o compile du réacteur, sans install).",
              f"- Classes exécutables chargées : {sum(1 for x in r['classes'] if x['statut'] == 'ok')} sur {len(r['classes'])}.",
              f"- Lanceurs Java en un seul fichier compilés : {sum(1 for x in r['scriptsJava'] if x['statut'] == 'ok')} sur "
              f"{len(r['scriptsJava'])}.",
              f"- Générateurs de rapports exécutés sans erreur : {sum(1 for g in r['generateurs'] if g['code'] == 0)} sur "
              f"{len(r['generateurs'])}.", ""]
        L += comparison_section(r["comparaison"])
    if 2 in reps:
        r = reps[2]
        steps = [s for e in r["entrees"] for s in e["etapes"]]
        L += ["## Niveau 2 : lanceurs joués pour de bon", "", f"- Version du code : `{r['metadata']['commit']}`.",
              f"- `%LOCALAPPDATA%` redirigé vers `{r['local']}` : aucun dossier de campagne lu ni écrit, sauf la base de S0 "
              "d'E3, copiée comme le fait g2_campagne.py.",
              f"- Étapes réussies : {sum(1 for s in steps if s['statut'] == 'ok')} sur {len(steps)}.", "",
              "| Entrée | Expérience | Étapes | Statut | Secondes |", "|---|---|---|---|---|"]
        for e in r["entrees"]:
            L.append(f"| `{e['entree']}` | {e['experience']} | {', '.join(s['etape'] for s in e['etapes'])} | "
                     f"{', '.join(s['statut'] for s in e['etapes'])} | {e['secondes']} |")
        fails = [s for s in steps if s["statut"] != "ok"]
        if fails:
            L += ["", "Échecs :", ""]
            L += [f"- {s['etape']} : {s.get('explication') or 'inexpliqué'}." for s in fails]
        L.append("")
        L += comparison_section(r["comparaison"])
    if (out / "versions-figees.json").exists():
        L += versions_section(json.loads((out / "versions-figees.json").read_text(encoding="utf-8")))
    frozen = {k: [(p.name, json.loads(p.read_text(encoding="utf-8"))) for p in sorted(out.glob(pattern))]
              for k, pattern in (("niveau2", "figee-2*.json"), ("generateurs", "figee-generateurs-*.json"))}
    if frozen["niveau2"]:
        L += frozen_section("Niveau 2 aux versions figées", "verifier --niveau 2 --figee", frozen["niveau2"])
    if frozen["generateurs"]:
        L += frozen_section("Générateurs de rapports aux versions figées", "verifier --niveau 1 --figee", frozen["generateurs"])
    path = out / "RAPPORT-lanceurs.md"
    path.write_text("\n".join(L) + "\n", encoding="utf-8")
    synthesis = {"metadata": {"date": datetime.datetime.now().astimezone().isoformat(timespec="seconds"), "commit": commit(),
                              "sources": [p.name for p in latest.values()] + [n for rs in frozen.values() for n, _ in rs],
                              "recalcules": [k for k, v in redone.items() if v]},
                 **{f"niveau{k}": {"comparaison": reps[k]["comparaison"]} for k in (1, 2) if k in reps}}
    for k, rs in frozen.items():
        versions, _, incomplete = merge_frozen(rs)
        synthesis[f"figee-{k}"] = {"jeuxIncomplets": incomplete,
                                   "versions": {v["version"]: {"statut": group_status(list(v["steps"].values())),
                                                               "comparaison": list(v["files"].values())} for v in versions.values()}}
    (out / "synthese-lanceurs.json").write_text(json.dumps(synthesis, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(path)
    return 0


def reclassify(rep, keep):
    """Verdicts recalculés avec le comparateur courant à partir des copies gardées, face aux sorties commitées de la version vérifiée
    (celle du rapport, pas la version courante)."""
    if not keep or not pathlib.Path(keep).is_dir() or not resolve_commit(rep["metadata"]["commit"]):
        return rep["comparaison"], False
    out = []
    for c in rep["comparaison"]:
        kept = pathlib.Path(keep) / c["fichier"]
        if c["verdict"] == "nouveau" or not kept.is_file():
            out.append(c)
            continue
        old = subprocess.run(["git", "-C", str(ROOT), "show", f"{rep['metadata']['commit']}:./{c['fichier']}"], capture_output=True).stdout
        out.append(classify(c["fichier"], old, kept.read_bytes()))
    return out, True


def versions_section(vf):
    rows = vf["etapes"]
    frozen = [r for r in rows if "raison" not in r]
    L = ["## Versions figées des étapes", "",
         f"Produit par `scripts/lancer.py versions` (`versions-figees.json`, lanceur à `{vf['metadata']['commit']}`"
         + (", modifié" if vf["metadata"].get("lanceurModifie") else "") + ").", "",
         f"- Étapes des entrées qui ont des témoins : {len(rows)} ; sans sortie propre (notes, épreuves) : {len(rows) - len(frozen)}.",
         f"- Étapes à une seule version : {sum(1 for r in frozen if r['version'])} ; à plusieurs versions : "
         f"{sum(1 for r in frozen if not r['version'] and len(r['versions']) > 1)} ; version introuvable : "
         f"{sum(1 for r in frozen if not r['version'] and len(r['versions']) <= 1)}.",
         f"- Version lue dans la sortie : {sum(1 for r in frozen if r['sources'] == ['inscrit'])} ; datée par le commit qui l'a versée "
         f"(générateur sans commit inscrit) : {sum(1 for r in frozen if 'versé' in r['sources'])}.",
         f"- Produites sur un arbre modifié : {sum(1 for r in frozen if r['arbreModifie'] is True)} ; état de l'arbre non dit : "
         f"{sum(1 for r in frozen if r['arbreModifie'] is None)}.", "",
         "| Entrée | Versions de ses étapes |", "|---|---|"]
    by_entry = {}
    for r in frozen:
        label = (r["version"] + (f" ({', '.join(r['etiquettes'])})" if r["etiquettes"] else "")) if r["version"] else \
            "plusieurs : " + ", ".join(r["versions"])
        mark = " arbre modifié" if r["arbreModifie"] is True else ""
        by_entry.setdefault(r["entree"], []).append(f"`{label}`{mark}")
    L += [f"| `{k}` | {' ; '.join(dict.fromkeys(v))} |" for k, v in by_entry.items()]
    return L + [""]


def merge_frozen(reports):
    """Jeux figés réunis : [(nom, rapport)] du plus ancien au plus récent. Pour chaque version, le dernier jeu de chaque étape et la
    dernière comparaison de chaque sortie ; les jeux incomplets sont nommés, même si un jeu suivant les a complétés."""
    versions, skipped, incomplete = {}, {}, []
    last_version = {(s["entree"], s["etape"]): g["version"] for _, rep in reports for g in rep["versions"] for s in g["etapes"]}
    for name, rep in reports:
        for g in rep["versions"]:
            dropped = [s for s in g["etapes"] if last_version[s["entree"], s["etape"]] != g["version"]]
            if dropped and len(dropped) == len(g["etapes"]):  # témoin corrigé depuis : l'étape se joue à une autre version
                differing = sum(1 for c in g["comparaison"] if c["verdict"] == "diffère")
                incomplete.append({"rapport": name, "version": g["version"], "reussies": sum(1 for s in dropped if s["statut"] == "ok"),
                                   "etapes": len(dropped), "cause": f"version écartée, témoin corrigé : {', '.join(s['entree'] for s in dropped)} "
                                   f"se joue à {last_version[dropped[0]['entree'], dropped[0]['etape']]} ; {differing} sorties y différaient"})
                continue
            m = versions.setdefault(g["version"], {"version": g["version"], "etiquettes": g["etiquettes"], "steps": {}, "files": {},
                                                   "worktree": g.get("worktree", "allégé"), "oulad": []})
            for s in g["etapes"]:
                if s["statut"] != "non joué" or (s["entree"], s["etape"]) not in m["steps"]:
                    m["steps"][s["entree"], s["etape"]] = {**s, "rapport": name}
            m["files"].update({c["fichier"]: c for c in g["comparaison"]})
            m["oulad"] += g.get("ouladModifies") or []
            # Statut recalculé : les premiers rapports disaient « joué » d'une version dont des étapes avaient été arrêtées.
            if group_status(g["etapes"]) != "joué":
                done = sum(1 for s in g["etapes"] if s["statut"] == "ok")
                incomplete.append({"rapport": name, "version": g["version"], "reussies": done, "etapes": len(g["etapes"]),
                                   "cause": next((s.get("fin", "") for s in g["etapes"] if s["statut"] in ("arrêté", "échec")), g["statut"])})
        for s in rep["nonFigees"]:
            skipped[s["entree"], s["etape"]] = s
    # Différences inexpliquées d'un jeu, disparues au jeu suivant de la même version : nommées, pas effacées.
    for name, rep in reports:
        for g in rep["versions"]:
            now = versions.get(g["version"], {}).get("files", {})
            gone = [c["fichier"] for c in g["comparaison"] if c["verdict"] == "diffère" and not c.get("explication")
                    and c["fichier"] in now and now[c["fichier"]]["verdict"] != "diffère"]
            if gone:
                incomplete.append({"rapport": name, "version": g["version"], "reussies": sum(1 for s in g["etapes"] if s["statut"] == "ok"),
                                   "etapes": len(g["etapes"]), "cause": "sorties qui différaient, identiques au jeu suivant : " + ", ".join(gone)})
    return versions, list(skipped.values()), incomplete


def frozen_section(title, command, reports):
    versions, skipped, incomplete = merge_frozen(reports)
    steps = [s for v in versions.values() for s in v["steps"].values()]
    last = reports[-1][1]
    L = [f"## {title}", "",
         f"Produit par `scripts/lancer.py {command}` : {', '.join(f'`{n}` (lanceur à `{r['metadata']['commit']}`' + (', modifié' if r['metadata'].get('lanceurModifie') else '') + ')' for n, r in reports)}.",
         f"Versions extraites sous `{last['figees']}`, `%LOCALAPPDATA%` redirigé vers `{last['local']}`. Les fichiers écrits sont comparés "
         "aux sorties commitées de la version courante ; seules valent les explications qui ne tiennent pas à un changement du code.", "",
         f"- Étapes réussies : {sum(1 for s in steps if s['statut'] == 'ok')} sur {len(steps)}.",
         f"- CSV d'OULAD contrôlés après chaque version : {'modifiés' if any(v['oulad'] for v in versions.values()) else 'inchangés'}."]
    if incomplete:
        L += ["- Jeux incomplets, écartés ou repris par un jeu suivant :"]
        L += [f"  - `{x['rapport']}`, version `{x['version']}` : {x['reussies']} étapes réussies sur {x['etapes']} ({x['cause']})." for x in incomplete]
    L += ["", "| Version | Étiquette | Worktree | Étapes | Statuts | Secondes |", "|---|---|---|---|---|---|"]
    for v in versions.values():
        st = list(v["steps"].values())
        L.append(f"| `{v['version']}` | {', '.join(v['etiquettes']) or '–'} | {v['worktree']} | {', '.join(f'`{s['entree']}`' for s in st)} | "
                 f"{', '.join(s['statut'] for s in st)} | {', '.join(str(s.get('secondes', '–')) for s in st)} |")
    if skipped:
        L += ["", "Étapes choisies qui ne se rejouent pas figées :", ""]
        L += [f"- `{s['entree']}`, {s['libelle']} : {s['raison']}." for s in skipped]
    return L + [""] + comparison_section([c for v in versions.values() for c in v["files"].values()])


def comparison_section(comp):
    count = collections.Counter(c["verdict"] for c in comp)
    L = ["Sorties régénérées, comparées aux sorties commitées :", ""]
    L += [f"- {v} : {k}" for v, k in sorted(count.items(), key=lambda x: -x[1])]
    diff = [c for c in comp if c["verdict"] == "diffère"]
    if diff:
        L += ["", "| Fichier | Explication |", "|---|---|"]
        L += [f"| `{c['fichier']}` | {c.get('explication') or '**inexpliqué**'} |" for c in diff]
    return L + [""]


def main(argv):
    sys.stdout.reconfigure(encoding="utf-8")
    ap = argparse.ArgumentParser(description="Lanceur unique des expériences.")
    sub = ap.add_subparsers(dest="cmd", required=True)
    sub.add_parser("liste")
    sub.add_parser("rapport")
    sub.add_parser("versions")
    for name in ("classpath", "lancer", "verifier"):
        p = sub.add_parser(name)
        p.add_argument("--java-home", default=os.environ.get("JAVA_HOME"))
        p.add_argument("--mvn", default=shutil.which("mvn.cmd") or shutil.which("mvn"))
        if name == "lancer":
            p.add_argument("entree")
            p.add_argument("--etape", type=int)
        if name == "verifier":
            p.add_argument("--niveau", type=int, choices=[0, 1, 2], required=True)
            p.add_argument("--seulement", help="entrées séparées par des virgules ; avec --figee, motifs (« e1.* »)")
            p.add_argument("--seul", action="store_true", help="ce niveau seulement, sans rejouer les niveaux inférieurs")
        if name in ("lancer", "verifier"):
            p.add_argument("--local", help="%%LOCALAPPDATA%% redirigé (niveau 2, version figée)")
            p.add_argument("--figee", action="store_true", help="jouer chaque étape à sa version figée (voir « versions »)")
            p.add_argument("--figees", default=str(pathlib.Path.home() / "g2-figees"), help="dossier des worktrees figés, hors du dépôt")
            p.add_argument("--garder", action="store_true", help="garder les worktrees figés et leurs données après le jeu")
    a = ap.parse_args(argv[1:])
    return {"liste": cmd_liste, "classpath": cmd_classpath, "lancer": cmd_lancer, "verifier": cmd_verifier,
            "rapport": cmd_rapport, "versions": cmd_versions}[a.cmd](a)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
