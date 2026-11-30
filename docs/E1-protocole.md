# Protocole de l'expérience E1 — couche Knowledge du CWM

Hypothèse testée (H1, introduction de la thèse) :
> Une extension conservative du CWM (couche Knowledge et `AnnotatedElement` sous
> `ModelElement`) permet de représenter conjointement métadonnées et connaissances
> OWL 2 DL d'un fragment donné, avec aller-retour UML ↔ OWL sans perte d'axiomes et
> sans modification des paquetages CWM existants.

Le chapitre 4 établit H1 *formellement* (corollaire 4.3, proposition 4.5). E1 ne
« démontre » pas H1 : il **vérifie que le prototype réalise ce que le chapitre
établit**, et **mesure ce qui se passe hors du fragment couvert**. Chaque
sous-expérience ci-dessous cite le résultat du chapitre qu'elle met à l'épreuve.

Numérotation du chapitre (version compilée) : définition 4.4 (correspondance),
déf. 4.7 (extension conservative), déf. 4.8 (sans perte), proposition 4.1
(concordance des lectures), remarque 4.1 (axiomes existentiels), proposition 4.2
(conditions S1–S4), corollaire 4.3, proposition 4.4 (effet de T_K→MD),
proposition 4.5 (aller-retour sans perte), tableaux 4.4 (métaclasses ↔ OWL 2),
4.6 (règles MD→K), 4.7 (règles K→MD).

---

## Phase 0 — Inventaire (avant tout code)

1. Charger le(s) fichier(s) `models/cwm/*.ecore` et produire `results/inventaire-cwm.md` :
   paquetages, nombre de classes, et **présence/nom exact** des éléments utilisés
   par le chapitre : `ModelElement`, `Constraint`, `Relational::Table`, `Column`
   (+ attributs `isNullable`, `owner`/`type`), `ForeignKey`, `PrimaryKey`,
   `UniqueConstraint`, `CheckConstraint`, énumération `NullableType`,
   `KeysIndexes::UniqueKey`, `KeyRelationship`, `OLAP::Dimension`, `Level`,
   `Hierarchy`, `LevelBasedHierarchy`, `HierarchyLevelAssociation`,
   `MemberSelection`, `Relationships::Association`, paquetage
   `BusinessNomenclature` (`Concept`, `Term`, relations).
2. Tout nom absent ou différent → entrée dans `DEVIATIONS.md` (cela lève la consigne
   « noms exacts des métaclasses du CWM 1.1 » des sections 4.4 et 4.5).
3. Vérifier l'outillage : EMF standalone, OCL Pivot, OWL API + HermiT, H2, ATL
   EMFTVM. Un test « hello » par brique.

## Phase 1 — Construire le métamodèle de la couche Knowledge

Source : section 4.4 et figures 4.4–4.5 du chapitre ; tableau 4.4.

- Paquetages Ecore nouveaux : `CoreExtension` (`AnnotatedElement` sous
  `ModelElement`), `Ontology`, `DL`, `AcquiredExplicit`, `Mapping`.
- Les liens vers le CWM sont des références **unidirectionnelles** depuis les
  nouvelles classes (`Correspondence.source`, `Provenance.strategy`/`data`,
  `TransformationTrace.inputs`/`outputs`), typées `ModelElement`.
- Compter les métaclasses ajoutées (→ consigne 4.7 « nombre exact »).

## E1.1 — Conservativité structurelle (proposition 4.2, corollaire 4.3)

Écrire un **vérificateur automatique** des conditions S1–S4 qui compare le
métamodèle CWM d'origine et le métamodèle étendu :
- S1 : toute EClass / EStructuralFeature / contrainte d'origine est présente et
  identique (nom, type, multiplicité, abstraite ou non, ESuperTypes) ;
- S2 : toute généralisation ajoutée a pour sous-classe une classe nouvelle ;
- S3 : toute feature ajoutée à une classe d'origine a `lowerBound = 0` (idéalement :
  aucune) ;
- S4 : toute contrainte OCL ajoutée a pour contexte une classe nouvelle.

Sortie : `results/E1.1-conservativite.json` (verdict par condition, liste des
éléments en cause). Ajouter un **test de mutation** : injecter volontairement une
violation de chaque condition dans une copie et vérifier que le vérificateur la
détecte (4 mutations → 4 détections attendues).

## E1.2 — Non-régression (définition 4.7, condition (ii))

- Corpus : modèles CWM conformes au CWM d'origine dans `models/reference/` +
  modèle CWM **généré** à partir du schéma OULAD (import JDBC → instances
  `Relational`) + modèle OLAP de la dimension *Module* (hiérarchie Module →
  Programme → Domaine, section 4.6).
- Pour chaque modèle : valider avec le CWM d'origine, puis charger et valider avec
  le métamodèle étendu (EMF `Diagnostician` + invariants OCL).
- Mesure : nombre de modèles valides avant / après ; attendu **100 % → 100 %**.
- Sortie : `results/E1.2-non-regression.csv`.

## E1.3 — Invariants OCL (section 4.4, `spec/knowledge-layer.ocl`)

- Charger les 7 invariants. Pour chacun, un jeu de **cas positifs** (modèle valide)
  et **négatifs** (violation ciblée), y compris la clause « non-nullité d'une
  colonne » de `ConstraintCorrespondence`.
- Mesure : matrice invariant × cas, attendu : positifs acceptés, négatifs rejetés.
- Signaler tout invariant non exprimable tel quel en OCL Pivot (→ DEVIATIONS).

## E1.4 — Aller-retour OWL 2 ↔ couche Knowledge (proposition 4.5 (i))

- Corpus :
  (a) `spec/ontologie-cas-etude.ofn` ;
  (b) 3 à 5 ontologies publiques de tailles et expressivités différentes (si fournies
  dans `data/ontologies/`) ;
  (c) un corpus **synthétique** : un axiome de chaque type OWL 2 DL, dans et hors du
  fragment F_K (liste hors F_K : section 4.5.4).
- Pipeline : OWL → désérialisation → modèle couche Knowledge (XMI) → sérialisation
  → OWL'.
- Mesures, par type d'axiome :
  - taux de préservation **syntaxique** (axiome identique) ;
  - taux de préservation **logique** : pour chaque axiome α de O, `O' ⊨ α` et
    réciproquement (HermiT) ;
  - attendu : 100 % logique sur F_K ; hors F_K : mesurer et lister les pertes.
- Sorties : `results/E1.4-allerretour-K.csv` (une ligne par axiome),
  `results/E1.4-synthese.csv` (par type d'axiome et par ontologie).

## E1.5 — Transformations CWM ↔ couche Knowledge (tableaux 4.6, 4.7 ; prop. 4.5 (ii))

- Implémenter T_MD→K (R1–R6, O1–O5, N1–N3) et T_K→MD (K1–K6). Chaque application crée
  la correspondance μ du bon type et une `TransformationTrace`.
- Vérifier sur le schéma OULAD et la dimension *Module* :
  - les éléments produits correspondent au tableau 4.8 (section 4.6.2) ;
  - l'invariant `sourceTracee` est satisfait ;
  - aller-retour K→MD→K sur les axiomes de F_MD : préservation logique attendue 100 % ;
  - axiomes hors F_MD : aucun élément CWM produit, axiome conservé dans la couche.
- Mesures : nombre d'éléments, de correspondances et de traces par règle ; temps
  d'exécution de chaque transformation en fonction de la taille du schéma.
- Sorties : `results/E1.5-*.csv`.

## E1.6 — Sémantique des correspondances (prop. 4.1, rem. 4.1, prop. 4.4)

Expérience la plus importante pour la nouveauté du chapitre.
- Charger OULAD dans H2 ; construire l'ABox induite A_D (équation 4.1) via les
  correspondances `réalise`.
- Pour chaque forme d'axiome — (i) disjonction, (ii) plage de valeurs de données,
  (iii) cardinalité maximale, (iv) existentielle :
  - injecter k violations contrôlées dans les données (graine fixée), k ∈ {0,1,10,100} ;
  - détecter par **SQL** (lecture monde clos, équation 4.2) ;
  - détecter par **HermiT** (incohérence de {α} ∪ A_D ; pour (iii), ajouter
    `DifferentIndividuals` sur l'échantillon) ;
  - comparer.
- Attendus : formes (i)–(iii) → mêmes violations détectées par les deux voies
  (prop. 4.1) ; forme (iv) → SQL détecte, HermiT ne détecte jamais (rem. 4.1).
- Mesurer les temps des deux voies selon la taille de l'ABox (sous-échantillons
  OULAD : 1 %, 5 %, 10 %, 25 %…, s'arrêter quand HermiT dépasse un délai fixé,
  ex. 10 min) : c'est l'argument de coût de la section 4.5.3.
- Prop. 4.4 : appliquer K1–K3 et K5, vérifier que les données acceptées par la
  structure produite coïncident avec la cohérence pour K1–K3, et sont strictement
  moins nombreuses pour K5.
- Sorties : `results/E1.6-concordance.csv`, `results/E1.6-couts.csv`. Le second fichier (mesure unique
  des coûts) est retiré à la clôture (25/10/2026) : ses temps SQL étaient faussés par le cache de H2
  (D-44), et la répétition des coûts ci-dessous le remplace ; la mesure unique reste disponible
  (`-De16.costs=true`) mais n'est plus lancée par défaut.
- Répétition des coûts (ajoutée le 24/10/2026 à la demande de l'auteur, avant exécution) : les
  temps uniques des grands échantillons varient d'une exécution à l'autre (forme (iv), OULAD
  complet : 212 à 373 s). Pour chaque forme et chaque taille de la mesure des coûts (k = 10),
  une exécution d'échauffement non comptée puis N = 10 exécutions mesurées, pour HermiT comme
  pour SQL, dans une même JVM, tailles croissantes ; même délai maximal (600 s), arrêt des
  tailles supérieures si dépassé. Statistiques : médiane, quartiles Q1 et Q3 (interpolation
  linéaire), minimum, maximum, écart interquartile relatif (Q3 − Q1)/médiane, coefficient de
  variation. Machine et JVM consignées. Sorties : `results/E1.6-couts-repetes.csv` (une ligne
  par exécution), `results/E1.6-couts-synthese.csv` et `.json`.
- Compléments (24/10/2026, décision de l'auteur après une première mesure) : (a) la lecture
  close de la disjonction (i) est une jointure ; le schéma d'expérience n'ayant aucun index, elle
  est aussi mesurée avec un index **non unique** sur les colonnes de jointure de `EnAbandon` et de
  `Diplome` (il n'empêche pas les violations ; détections inchangées), mêmes tailles, mêmes
  répétitions ; la mesure sans index est conservée. Sorties : `results/E1.6-couts-index-*`.
  (b) Les temps HermiT de la première session de répétitions (commit 8c4bd65, temps SQL non
  valides, D-44) sont conservés dans `results/E1.6-session1/` et rapportés avec ceux de la
  seconde : la variabilité entre sessions est donnée par le rapport des médianes.

## E1.7 — Reproduction de l'illustration (section 4.6)

- Ajouter β1–β3 (déjà dans l'ontologie du cas d'étude) ; appliquer T_MD→K à la
  hiérarchie Module → Programme → Domaine.
- Vérifier : correspondance `décrit` de α5 classée **en conflit** ;
  `ProgrammeBidisciplinaire` insatisfiable ; justification calculée par
  `owlexplanation` = {β1, β2, β3, α5}.
- Si la justification calculée diffère, garder celle de l'outil et le signaler
  (consigne de la section 4.6).
- Sortie : `results/E1.7-illustration.json`.

## E1.8 — Outils hérités du CWM (principe P5, seconde conséquence)

Ajoutée le 22/10/2026 à la demande de l'auteur, avant toute exécution. P5 (section 4.2)
annonce que « tout outil qui exploite le CWM d'origine continue de fonctionner sur le
référentiel étendu, en ignorant simplement les éléments qu'il ne connaît pas » ; E1.2
n'a vérifié que la conformité des modèles. Matériel : le code Java généré en 2014 par
EMF à partir du même `cwm.ecore` (`net.dinkla.cwm/src`, genmodel
`net.dinkla.mof2ecore/generated/models/cwm.genmodel`), **utilisé sans modification**.

- C1 — Compilation : `net.dinkla.cwm/src` compile tel quel avec la pile figée (EMF 2.43,
  Java 21). Sinon : écart consigné, correction minimale hors du code d'origine.
- C2 — Contre-validation du mode dynamique : chaque modèle CWM d'E1.2 et le modèle étendu
  d'E1.5 sont chargés avec le CWM généré (statique) et avec le CWM dynamique d'E1 ; mêmes
  nombres d'objets par métaclasse et mêmes diagnostics EMF.
- C3 — Outil informé (CWM généré + couche Knowledge chargée) : un outil hérité écrit
  contre la seule API générée du CWM (module séparé, sans dépendance vers la couche)
  produit, sur chaque modèle étendu, exactement la même sortie que sur sa projection CWM
  (modèle privé des éléments de la couche), sans exception ; aucune référence d'un objet
  CWM vers un objet de la couche (« fuite »). Modèles étendus : cas d'étude après
  T_MD→K (E1.5), cas d'étude après T_K→MD sur F_MD (structures ajoutées), OULAD après T_MD→K.
- C4 — Outil ignorant (CWM généré seul, couche inconnue) : (a) modèle étendu en un seul
  fichier, chargement par défaut puis tolérant : comportement mesuré ; (b) couche
  persistée dans un fichier séparé (les références allant de la couche vers le CWM) : le
  fichier CWM se charge et donne la même sortie que la projection.
- C5 — T_MD→K ne modifie pas le modèle CWM de départ (section 4.6.5 (d)) : sortie de
  l'outil sur la partie CWM du modèle étendu d'E1.5 = sortie sur le modèle d'E1.2.
- Sorties : `results/E1.8-outils-herites.json`, `results/E1.8-outils-herites.csv`.

## E1.9 — Tests par propriétés (oracle = propriété du chapitre)

Ajoutée le 24/10/2026 à la demande de l'auteur, avant toute exécution, pour réduire la
circularité de l'oracle : les cas d'E1.1 à E1.8 sont écrits par l'auteur du prototype. Ici, les
entrées sont **générées aléatoirement** (graine maîtresse fixée et consignée, une graine par cas,
rejouable) et le seul oracle est l'énoncé du chapitre. Tout contre-exemple est consigné avec sa
graine et son contenu ; aucune réduction automatique.

- P1 (prop. 4.5 (i)) — N ontologies aléatoires de F_K, dans OWL 2 DL (signature aléatoire ;
  rôles simples et un rôle composé, pour respecter les restrictions globales ; expressions de
  classe de profondeur ≤ 2 avec les constructeurs du tableau 4.4) ; variante « F_K élargi »
  avec les constructions réécrites (D-27) et `DataOneOf` (D-12). Contrôle préalable : profil
  OWL 2 DL (OWL API) ; une ontologie hors profil est un défaut du générateur, comptée et écartée.
  Propriété : pour toute ontologie cohérente, tout axiome logique α de O vérifie O′ ⊨ α et tout
  axiome logique de O′ est impliqué par O ; pour une ontologie incohérente, O′ est incohérente.
  Mesures : taux de préservation à l'identique, cas non décidés par HermiT.
- P2 (prop. 4.1, rem. 4.1, prop. 4.4) — N jeux de données aléatoires au schéma d'OULAD (base en
  mémoire, tailles, modules, présentations, résultats et scores tirés au hasard), puis la chaîne
  d'E1.6 sans changement (schéma d'expérience, injection de k violations, k aléatoire, ABox
  induite, HermiT, structures de T_K→MD). Propriétés : (i)–(iii) détection SQL ⇔ incohérence ;
  (iv) jamais d'incohérence ; K1, K2 et K3 corrigée : acceptation ⇔ cohérence ; K5 : acceptation
  ⇒ cohérence ; K3 telle qu'écrite : mesure seule (D-38).
- P3 (déf. 4.7 (ii), P5) — N schémas relationnels aléatoires (tables, colonnes typées, clés
  primaires, uniques, étrangères, CHECK de plusieurs formes) créés dans H2 et importés dans le
  CWM par le chemin d'E1.2, puis transformés par T_MD→K. Propriétés : mêmes diagnostics avec le
  CWM d'origine et le CWM étendu ; aucune fuite CWM → couche ; T_MD→K laisse l'inventaire de
  l'outil hérité inchangé ; outil ignorant de la couche (lecture tolérante et fichier séparé) :
  même inventaire que la projection CWM.
- N par défaut : P1 500 (moitié F_K, moitié F_K élargi), P2 200 par forme, P3 200.
- Sorties : `results/E1.9-proprietes.json` (graines, comptes, contre-exemples) et `.csv`.

## Croisement des raisonneurs (E1.4 à E1.7, E1.9)

Ajouté le 24/10/2026 à la demande de l'auteur, après la découverte d'une réponse erronée de
HermiT (D-45) : un seul raisonneur sert d'oracle à plusieurs verdicts. Chaque verdict où HermiT
tranche est recalculé avec un second raisonneur indépendant, Openllet 2.6.5 (successeur de
Pellet, même OWL API 5.1.20) :
- E1.4 et E1.9 (P1) : implications O′ ⊨ α et O ⊨ α′, cohérence de O et de O′ ;
- E1.5 : degrés d'alignement (aligné, compatible, en conflit) ;
- E1.6 et E1.9 (P2) : cohérence de {α} ∪ A_D (grille de concordance ; pas les coûts) ;
- E1.7 : conflit de α5, insatisfiabilité, justification calculée.
Règle de décision fixée d'avance : un verdict est retenu quand les deux raisonneurs concordent ;
tout désaccord est consigné et compté à part, jamais tranché d'office. Pour la préservation, un
axiome présent à l'identique est préservé (D-45) ; il n'y a violation que si aucun raisonneur ne
trouve l'implication. Les temps restent ceux de HermiT.

Rejeu des désaccords (ajout du 25/10/2026, avant exécution) : la réponse erronée de HermiT (D-45) a été
observée dans une exécution d'E1.9 et non dans une autre, pour la même graine. Chaque cas de désaccord
connu (graines 21261391, F_K, et 21261042, F_K élargi) est rejoué R = 10 fois, avec des raisonneurs neufs à
chaque fois : implications de chaque axiome de O sur O elle-même, puis sur O′ après l'aller-retour. On
compte, par raisonneur, les rejeux où au moins une réponse « non impliqué » porte sur un axiome présent
(ou sur une réécriture équivalente). Sortie : section `reasonerReplays` de `results/E1.9-proprietes.json`.

## Rapport final

`results/RAPPORT-E1.md` : un tableau par sous-expérience (attendu / obtenu /
verdict), les écarts (renvoi à `DEVIATIONS.md`), et les chiffres prêts à reporter
dans le tableau 4.9 de la thèse (colonne « reste à établir ») et au chapitre 8.
Fournir aussi les tableaux principaux en LaTeX (`booktabs`).
