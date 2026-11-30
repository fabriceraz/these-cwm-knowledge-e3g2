# cwmk-metamodel

Module `modules/metamodel` du projet E1 (anciennement `cwm-knowledge`, à la racine de
`Lab Application`, déplacé le 21/10/2026). Chargement du CWM 1.1, instruments de
vérification de la conservativité (proposition 4.2) et inventaire de la phase 0.

## Source du métamodèle

Le CWM est lu directement depuis `models/cwm/cwm.ecore` (voir `models/cwm/ORIGINE.txt`),
localisé par `ProjectRoot` (propriété `e1.root`, ou remontée jusqu'au dossier qui contient
ce fichier) : aucune copie dans `src/` ni sur le classpath.
`CwmSourceIntegrityTest` vérifie son empreinte SHA-256 :
`c3d0660342cabe74a721c87ac1670ad52e8765c3a1884df5ea33d28607e46d8d`.

## Ce que le module vérifie aujourd'hui (étape 1 — H1a)

| Élément | Rôle |
|---|---|
| `MetamodelLoader` | Charge un métamodèle Ecore sans Eclipse ; refuse toute référence non résolue. |
| `MetamodelSignatureExtractor` / `MetamodelSignature` | Signature canonique : une entrée par paquetage, classe, type, énumération, littéral, attribut, référence, opération. |
| `ConservativeExtensionChecker` | Compare le CWM d'origine et le CWM étendu, classe chaque différence et rend un verdict (strictement conservatif / conservatif avec enrichissement de paquetage / non conservatif) et un taux de préservation. |
| `MetamodelValidator` | Erreurs de validation Ecore sous forme normalisée et comparable. |
| `MetamodelSignatureTool` | Génère les fichiers de référence (baseline). |
| `CwmInventory` | Inventaire de la phase 0 : classifieurs par paquetage, recherche des noms du chapitre (exacts, ailleurs, ambigus, absents). |
| `KnowledgeMetamodelBuilder` / `KnowledgeMetamodel` | Construit, sérialise (`models/knowledge/knowledge.ecore`) et charge la couche Knowledge : 5 paquetages, 50 métaclasses, 5 énumérations. |
| `ConservativityConditionsChecker` | Verdict par condition (S1)–(S4) de la proposition 4.2, liens vers le CWM, hypothèse du corollaire 4.3. |
| `ConservativityMutations` / `OclContexts` | Mutations M1–M4 (une par condition), variantes M3b/M4b, témoins C1/C2 ; relevé des contextes des invariants OCL. |

Références figées le 21/10/2026 (`src/test/resources/baseline/`) :

- `cwm-1.1-signature.txt` : 1 359 entrées — 38 paquetages, 289 classes, 9 types de données,
  33 énumérations, 123 littéraux, 236 attributs, 631 références, 0 opération.
  SHA-256 de la signature : `ad7d0ad14c10d3bf10d9d26ca9706f847a9691025df88dfe61f1c4a5d689c2cf`.
- `cwm-1.1-validation-errors.txt` : 43 erreurs de validation Ecore **du CWM d'origine**.
  Toutes concernent les classes `*_container` ajoutées par MOF2Ecore comme racines XMI :
  leurs références de confinement entrent en conflit avec un conteneur obligatoire `[1..1]`
  issu d'une association composite du CWM (ex. `WarehouseEvent.warehouseProcess`).
  Elles sont conservées telles quelles (corriger le CWM violerait H1a) ; l'extension ne doit
  en introduire aucune nouvelle.

## Règles de classement des différences (H1a)

| Différence | Classement |
|---|---|
| Élément d'origine supprimé | violation |
| Élément d'origine modifié (type, multiplicité, super-types, opposée...) | violation |
| Membre ajouté à une classe ou énumération d'origine (y compris une opposée vers `ModelElement`) | violation |
| Classifieur ou sous-paquetage ajouté dans un paquetage d'origine (« Core v2 ») | enrichissement |
| Nouveau paquetage de premier niveau (nouvelle couche) ou ajout dans un élément nouveau | ajout conservatif |

`ConservativeExtensionCheckerTest` montre la sensibilité de l'instrument : chaque type
d'altération est détecté sur une copie modifiée du CWM.

## Commandes (Git Bash, depuis la racine du dépôt)

```bash
export JAVA_HOME="/c/Program Files/Java/jdk-21"
MVN=mvn
$MVN -B verify
# Régénérer les références (uniquement sur le CWM d'origine) :
$MVN -B -q -f modules/metamodel/pom.xml compile exec:java -Dexec.args="src/test/resources/baseline/cwm-1.1-signature.txt"
```
