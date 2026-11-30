#!/usr/bin/env bash
# Campagne E2.4 (C0, C1, C2) et E2.5 (C2a à C2e), 10 graines, puis verdicts (docs/E2-criteres.md, D2-21).
# Usage (depuis la racine de CWM_EMF-master, arbre propre hors results/) : MVN=/chemin/vers/mvn ./scripts/campagne-E2-4-5.sh
# Reprenable : un fichier de results/E2/E2.4 ou E2.5 déjà écrit sur le même commit n'est pas recalculé.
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
  { grep -E "^\[E2" "$LOG" || true; } | cut -c1-240
}

E="$MVN -B -o -q -f modules/experiments-e2/pom.xml exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e2"
run "build et tests" "$MVN" -B -o -q install
run "E2.4" $E.E24Main -De2.e24.experiment=E2.4
run "E2.5" $E.E24Main -De2.e24.experiment=E2.5
run "verdicts" $E.E24Analysis
echo "=== fin $(date +%T)"
