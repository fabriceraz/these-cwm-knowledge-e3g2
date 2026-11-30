# Données OULAD

## Fichiers d'origine

Open University Learning Analytics Dataset (Kuzilek, Hlosta et Zdrahal, 2017),
décompressé depuis `data/open+university+learning+analytics+dataset.zip`
(archive fournie par l'auteur de la thèse, 21/10/2026). Les empreintes SHA-256 des
fichiers sont dans `SHA256SUMS` ; les CSV ne sont pas versionnés (taille :
`studentVle.csv` fait environ 450 Mo) et se régénèrent par décompression de l'archive.

Remarque : `OULAD.names` annonce 32 953 inscriptions (« students in courses »),
alors que `studentInfo.csv` et `studentRegistration.csv` comptent 32 593 lignes de
données. Les expériences utilisent les fichiers, pas la documentation. De même, `OULAD.names` déclare
`assessments.weight` entier, mais 14 valeurs valent 7.5 (colonne `DECIMAL(5,2)` dans le schéma H2, D-25).

## Base H2

`OuladDatabase` charge les CSV dans une base H2 hors du dépôt (`%LOCALAPPDATA%/cwmk-e1/h2`, ou la
propriété `e1.h2.dir`) avec le schéma `modules/ic-check/src/main/resources/sql/oulad-schema.sql`.
Le chargement complet prend environ 5 minutes et vérifie toutes les clés et contraintes déclarées.

## Fichier construit pour l'expérience : `hierarchie-module.csv`

OULAD ne contient **ni programme ni domaine**. La hiérarchie de la dimension Module
(Module → Programme → Domaine, section 4.6.1 du chapitre 4) est donc **construite pour
l'expérimentation** (décision du 21/10/2026, consigne « À vérifier (1) » de la section 4.6) :

- **Domaine.** Répartition des sept modules entre sciences sociales (`SOC` : AAA, BBB, GGG)
  et STEM (`STEM` : CCC, DDD, EEE, FFF), d'après l'article de description du jeu de
  données (Kuzilek et al., 2017, *Scientific Data* 4:170171). **À vérifier sur l'article** :
  cette répartition ne figure pas dans les fichiers du jeu.
- **Programme.** Regroupement arbitraire, deux programmes par domaine. Il ne prétend
  représenter aucune offre réelle de l'Open University.
- **Hiérarchie stricte.** Chaque module a un seul programme et chaque programme un seul
  domaine, comme le suppose la règle O3. Un programme bidisciplinaire, s'il est utilisé
  (E1.6), sera fourni dans un fichier séparé pour ne pas rompre la stricte.

L'écart de nommage avec l'ontologie du cas d'étude (`Sciences`/`Lettres` contre
`STEM`/`SOC`) est consigné dans `DEVIATIONS.md`.
