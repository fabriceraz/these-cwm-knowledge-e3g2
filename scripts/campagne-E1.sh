#!/usr/bin/env bash
# Campagne complète de l'expérience E1 (chapitre 4) : build, tests, phase 0, E1.1 à E1.9,
# répétition des coûts d'E1.6, génération des rapports. Tous les résultats portent le commit courant ;
# lancer sur un arbre de travail propre (results/ et models/generated/ exceptés).
# Usage (Git Bash, depuis la racine du dépôt) : JAVA_HOME=… MVN=mvn ./scripts/campagne-E1.sh
# Durée : environ 1 h 15, dont l'essentiel pour la répétition des coûts HermiT (E1.6). Pendant ce temps,
# ne pas lancer d'autre mesure sur la machine (temps) ni d'autre accès à la base H2 (verrou).
set -euo pipefail
MVN="${MVN:-mvn}"
cd "$(dirname "$0")/.."
run() {
  echo "=== $1 $(date +%T)"
  shift
  local log
  log="$(mktemp)"
  # Le statut du lanceur fait foi ; le filtre d'affichage ne doit pas pouvoir interrompre la campagne.
  if ! "$MVN" -B -q -o -f modules/experiments/pom.xml exec:java "$@" > "$log" 2>&1; then
    tail -30 "$log"
    echo "ÉCHEC du lanceur" >&2
    exit 1
  fi
  { grep -E "^\[E1|ERROR|Exception" "$log" || true; } | { grep -v "^\[E1.6\] (" || true; } | tail -12
  rm -f "$log"
}

"$MVN" -B -q -o verify > /dev/null
"$MVN" -B -q -o install -DskipTests
# Le code de la couche est versionné ; sa régénération doit redonner les mêmes sources (contrôle).
run E18CodeGeneration -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.E18CodeGeneration
git diff --quiet -- modules/knowledge-generated models/knowledge \
  || { echo "ÉCHEC : le code régénéré de la couche diffère des sources versionnées" >&2; exit 1; }
for c in Phase0Inventory E11Conservativity E12NonRegression E13Invariants E14RoundTripOwl E15Transformations \
         E16Concordance E17Illustration E18LegacyTools E19PropertyTests; do
  run "$c" -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.$c
done
run E16CostRepetitions -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.E16CostRepetitions
run "E16CostRepetitions (index)" -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.E16CostRepetitions -De16.variant=index

cd results/rapport
python -I generer_tables.py
python -I generer_rapport_e1.py
for f in rapport-E1-1-3 rapport-E1 validation-E1-controle tableaux-E1; do
  for i in 1 2 3; do pdflatex -interaction=nonstopmode -halt-on-error "$f.tex" > /dev/null 2>&1 || true; done
  echo "== $f : $(grep -cE '^!' "$f.log") erreur(s), $(grep -c 'undefined' "$f.log") référence(s) indéfinie(s)"
done
echo "=== fin $(date +%T)"
