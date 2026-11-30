#!/usr/bin/env bash
# Campagne E2.6 (déroulé de la section 5.6), E2.7 (traçabilité, rejeu de C1 et C2 d'E2.4) et E2.8 (grille θ, 18 points,
# 10 graines). Usage (depuis la racine de CWM_EMF-master, arbre propre hors results/) :
#   MVN=/chemin/vers/mvn ./scripts/campagne-E2-6-8.sh
# Reprenable pour E2.8 : un run de results/E2/E2.8 déjà écrit sur le même commit n'est pas recalculé.
set -uo pipefail
cd "$(dirname "$0")/.."
MVN="${MVN:-mvn}"
LOG="$(mktemp)"

run() {
  local label="$1"; shift
  echo "=== $label $(date +%T)"
  if ! "$@" > "$LOG" 2>&1; then
    echo "ÉCHEC : $label"; tail -30 "$LOG"; exit 1
  fi
  { grep -E "^\[E2" "$LOG" || true; } | cut -c1-300
}

E="$MVN -B -o -q -f modules/experiments-e2/pom.xml exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e2"
run "build et tests" "$MVN" -B -o -q install
run "E2.6" $E.E26Illustration
run "E2.7" $E.E27Traces
run "E2.8" $E.E28Sensitivity
echo "=== fin $(date +%T)"
