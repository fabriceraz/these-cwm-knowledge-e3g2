#!/usr/bin/env bash
# Installe dans le dépôt Maven local, avec leur version exacte, les jars du générateur EMF et de JDT
# (absents de la pile Maven du projet), pris dans le dépôt p2 d'une installation Eclipse Modeling.
# Usage : P2=<dossier .p2/pool/plugins> ./installer-generateur-emf.sh   (Git Bash, JAVA_HOME et mvn requis)
set -euo pipefail
P2="${P2:-$HOME/.p2/pool/plugins}"
MVN="${MVN:-mvn}"
JARS=(
  org.eclipse.emf.codegen.ecore_2.47.0.v20260704-1256
  org.eclipse.emf.codegen_2.29.0.v20260704-1256
  org.eclipse.jdt.core_3.46.0.v20260423-2048
  org.eclipse.jdt.core.compiler.batch_3.46.0.v20260421-0704
  org.eclipse.core.resources_3.24.0.v20260417-0624
  org.eclipse.core.runtime_3.34.200.v20251220-0953
  org.eclipse.core.filesystem_1.11.400.v20251107-0507
  org.eclipse.core.jobs_3.15.800.v20260325-1353
  org.eclipse.core.contenttype_3.9.800.v20251105-1620
  org.eclipse.core.expressions_3.9.500.v20250608-0434
  org.eclipse.equinox.common_3.20.300.v20251111-0312
  org.eclipse.equinox.preferences_3.12.100.v20251111-0704
  org.eclipse.equinox.registry_3.12.600.v20250906-0651
  org.eclipse.equinox.app_1.7.600.v20251211-1038
  org.eclipse.osgi_3.24.200.v20260413-1500
  org.eclipse.text_3.14.700.v20260326-1107
  org.osgi.service.prefs_1.1.2.202109301733
)
for j in "${JARS[@]}"; do
  a="${j%%_*}"; v="${j#*_}"
  f="$P2/$j.jar"
  [ -f "$f" ] || { echo "absent : $f" >&2; exit 1; }
  echo "$(sha256sum "$f" | cut -d' ' -f1)  $j.jar"
  "$MVN" -B -q -o install:install-file -Dfile="$(cygpath -w "$f" 2>/dev/null || echo "$f")" \
    -DgroupId=org.eclipse.emf.codegen.deps -DartifactId="$a" -Dversion="$v" -Dpackaging=jar -DgeneratePom=true
done
