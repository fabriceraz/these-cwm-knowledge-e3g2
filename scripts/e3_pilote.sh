#!/usr/bin/env bash
# Prompt 3 d'E3 : essai de chaque scénario (une graine, M4 et M1), après la relance de l'essai à blanc (coûts a priori
# avec l'ABox de D3-4). Usage (depuis la racine de CWM_EMF-master, arbre propre) :
#   JAVA_HOME=<jdk-21> MVN=<mvn> bash scripts/e3_pilote.sh
# Sorties : results/E3/E3-phase0*.{json,csv,md}, results/E3/pilote/<S>-<M>-g0.json ; référentiels sérialisés dans
# %LOCALAPPDATA%/cwmk-e3/runs.
set -euo pipefail
MVN=${MVN:-mvn}
E3="-o -q -f modules/experiments-e3/pom.xml exec:java"
# SKIP_DRY=1 : coûts a priori de l'essai à blanc déjà calculés (results/E3/E3-phase0-synthese.json).
if [ "${SKIP_DRY:-0}" != "1" ]; then
  "$MVN" $E3 -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e3.E3Phase0DryRun 2>&1 | grep -v SLF4J | tail -3
  python -I -X utf8 scripts/e3_phase0_analyse.py
fi
for s in S0 S1 S2 S3 S4 S5; do
  for m in M4 M1; do
    "$MVN" $E3 -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e3.E3Run -De3.scenario=$s -De3.method=$m \
      -De3.seed=0 2>&1 | grep "\[E3 run\] S.-M" || echo "échec $s $m"
  done
done
