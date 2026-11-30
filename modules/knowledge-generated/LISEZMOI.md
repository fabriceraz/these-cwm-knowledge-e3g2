# knowledge-generated — code Java de la couche Knowledge

Code généré par EMF (expérience E1.8, écart D-41) : **ne pas modifier à la main**.

- Métamodèle : `models/knowledge/knowledge.ecore`.
- Genmodel : `models/knowledge/knowledge.genmodel`, qui **référence** le genmodel du CWM de
  J. Dinkla (`net.dinkla.mof2ecore/generated/models/cwm.genmodel`, `usedGenPackages`) sans le
  regénérer. Le code produit étend directement l'API générée du CWM
  (`AnnotatedElementImpl extends CWM.Core.impl.ModelElementImpl`).
- Paquetages Java : `mg.univfianar.these.cwmk.knowledge.{CoreExtension, Ontology, DL, AcquiredExplicit, Mapping}`.
- Niveau Java : 11, comme `cwm-generated` (D-40).
- Seul le code du modèle est conservé : le générateur produit aussi `plugin.xml`, `MANIFEST.MF`,
  `build.properties` et `plugin.properties`, inutiles hors d'Eclipse.

## Régénérer

Le générateur EMF (`org.eclipse.emf.codegen.ecore`) et JDT ne sont pas dans la pile Maven du projet :
ils viennent du dépôt p2 d'Eclipse Modeling (2024-12, mis à jour), installés une fois dans le dépôt
Maven local avec leur version exacte (écart D-43). Empreintes : `generateur-emf.sha256`.

```bash
P2=$HOME/.p2/pool/plugins ./modules/knowledge-generated/installer-generateur-emf.sh
mvn -B -q install -DskipTests
mvn -B -q -f modules/experiments/pom.xml exec:java \
    -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.E18CodeGeneration
```

Le lanceur réécrit `src/main/java` et `knowledge.genmodel`, et consigne dans
`results/E1.8-generation-code.json` le nombre de fichiers, les diagnostics du générateur et
l'empreinte de `net.dinkla.cwm/src` avant et après la génération (code du CWM inchangé).
Le test `E18LegacyToolsTest` vérifie que ce code a la même signature que `knowledge.ecore`.
