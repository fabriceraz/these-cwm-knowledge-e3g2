#!/usr/bin/env bash
# Campagne E2 jusqu'à E2.3 (avant E2.4) : build et tests, phase 0, E2.0, E2.1, E2.2, E2.3, puis rapport LaTeX.
# Usage (depuis la racine de CWM_EMF-master, arbre propre hors results/) :
#   MVN=/chemin/vers/mvn MVN_WIN=C:/chemin/vers/mvn.cmd ./scripts/campagne-E2.sh
# (MVN_WIN : Maven tel que Python le lance sous Windows, pour la reconstruction d'E1-final dans un worktree.)
# Chaque lanceur écrit dans results/E2/ avec le commit courant ; le statut de chaque étape fait foi.
set -uo pipefail
cd "$(dirname "$0")/.."
MVN="${MVN:-mvn}"
MVN_WIN="${MVN_WIN:-$MVN}"
LOG="$(mktemp)"

run() {
  local label="$1"; shift
  echo "=== $label $(date +%T)"
  if ! "$@" > "$LOG" 2>&1; then
    echo "ÉCHEC : $label"; tail -30 "$LOG"; exit 1
  fi
  { grep -E "^\[E2" "$LOG" || true; } | cut -c1-240
}

run "build et tests" "$MVN" -B -o -q install
for c in E2Phase0 E20Metamodel E21Conservativity E21Invariants E22PropertyTests E23Strategies; do
  run "$c" "$MVN" -B -o -q -f modules/experiments-e2/pom.xml exec:java \
      -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e2.$c
done
run "reconstruction d'E1-final" env MVN="$MVN_WIN" python -I scripts/e2_phase0_reconstruction.py
run "rapport (macros et tableaux)" python -I results/E2/rapport/generer_rapport_e2.py
cd results/E2/rapport
for pass in 1 2 3; do
  pdflatex -interaction=nonstopmode -halt-on-error rapport-E2.tex > /dev/null 2>&1
done
echo "== rapport-E2 : $(grep -c '^!' rapport-E2.log) erreur(s), $(grep -c 'undefined' rapport-E2.log) référence(s) indéfinie(s)"
echo "=== fin $(date +%T)"
