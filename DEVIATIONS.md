# Écarts à la spécification (chapitre 4)

Chaque écart cite l'élément du chapitre concerné, ce qui ne marche pas tel quel, la
correction minimale appliquée et ce qu'il faut modifier dans la thèse. Les constats
sur les noms du CWM proviennent de `results/inventaire-cwm.md` (phase 0, 21/10/2026).

## D-1 — Java 21 au lieu de Java 17
- Élément du chapitre : aucun (CLAUDE.md, pile technique).
- Constat : seul le JDK 21.0.4 est installé ; le module `cwm-knowledge` existant compilait déjà en `release 21`.
- Correction appliquée : `maven.compiler.release = 21` dans le pom parent.
- Impact sur la thèse : mentionner Java 21 dans la description de l'environnement (chapitre 7).

## D-2 — Transformations en Java au lieu d'ATL
- Élément du chapitre : section 4.5.5 (« QVT Relations pour la spécification et ATL pour l'implémentation »).
- Constat : décision de l'auteur (21/10/2026), prise avant tout essai d'ATL/EMFTVM. Motifs : EMFTVM n'est pas publié sur Maven Central (versions difficiles à figer) ; plusieurs règles exigent des appels hors transformation de modèles (raisonneur pour le degré d'alignement, table d'alignement des noms, analyse syntaxique des CHECK pour R6, paramètre de décision pour K5) ; mesures par règle plus directes en Java.
- Correction appliquée : T_MD→K et T_K→MD seront écrites en Java, une classe par règle portant l'identifiant du chapitre (`RuleId` : R1–R6, O1–O5, N1–N3, K1–K6). Pas de test « hello » ATL en phase 0.
- Impact sur la thèse : réécrire la fin de la section 4.5.5 (implémentation en Java ; QVT Relations reste le langage de spécification de l'annexe B) et lever la consigne « À vérifier (2) » de la section 4.5 dans ce sens ; reporter en section 2.4.4.

## D-3 — Eclipse OCL « classique » (Ecore) au lieu d'OCL Pivot
- Élément du chapitre : aucun directement (CLAUDE.md : « Eclipse OCL standalone (Pivot) ») ; concerne l'évaluation des codes 4.1 à 4.7.
- Constat : OCL Pivot n'est pas publié sur Maven Central ; il n'est distribué que par les dépôts p2 d'Eclipse. Central ne propose que l'implémentation Ecore d'Eclipse OCL (`org.eclipse.ocl:ecore:3.3.0`, 2013), dont les POM déclarent des intervalles de versions vers des artefacts absents de Central.
- Correction appliquée : `org.eclipse.ocl:ecore` 3.3.0 + `org.eclipse:ocl` 3.4.0 + `org.eclipse.ocl:common` 1.2.0 + `lpg.runtime:java` 2.0.17, dépendances transitives exclues. Le test `OclHelloTest` vérifie l'analyse et l'évaluation d'invariants sur un métamodèle dynamique et sur `Relational::Column` avec EMF 2.43.
- Impact sur la thèse : indiquer l'implémentation OCL utilisée (chapitre 7). Si OCL Pivot est exigé, il faudra installer ses jars depuis le dépôt p2 d'Eclipse (décision à prendre ; non fait).

## D-4 — Paquetage `OLAP` nommé `Olap` dans le CWM
- Élément du chapitre : codes 4.4 et 4.5 (`OLAP::Dimension`, `OLAP::Level`, `OLAP::Hierarchy`, `OLAP::HierarchyLevelAssociation`, `OLAP::MemberSelection`) ; consignes « À vérifier (1) » des sections 4.4 et 4.5.
- Constat : le paquetage du CWM 1.1 (conversion Ecore) s'appelle `Olap`. Les métaclasses `Level`, `Hierarchy`, `LevelBasedHierarchy`, `HierarchyLevelAssociation` et `MemberSelection` y existent sous ces noms.
- Correction appliquée : les invariants seront écrits avec `Olap::` (phase E1.3).
- Impact sur la thèse : remplacer `OLAP::` par `Olap::` dans les codes 4.4 et 4.5, ou préciser que `OLAP` désigne le paquetage `Olap` du XMI de l'OMG.

## D-5 — `NullableType` placé dans `Relational::Enumerations`
- Élément du chapitre : code 4.6 (`Relational::NullableType::columnNoNulls`) ; consigne « À vérifier (1) » de la section 4.4.
- Constat : l'énumération est `Relational::Enumerations::NullableType` (littéraux `columnNoNulls`, `columnNullable`, `columnNullableUnknown`). `Column.isNullable` existe, de type `NullableType`, multiplicité [1..1].
- Correction appliquée : nom qualifié réel dans les invariants (déjà fait dans `OclHelloTest`).
- Impact sur la thèse : écrire `Relational::Enumerations::NullableType::columnNoNulls` dans le code 4.6.

## D-6 — Deux métaclasses `Dimension`
- Élément du chapitre : code 4.4 (`OLAP::Dimension`), règle O1.
- Constat : le CWM contient `Multidimensional::Dimension` et `Olap::Dimension`, toutes deux sous-classes de `Core::Class` et sans lien d'héritage entre elles.
- Correction appliquée : la couche Knowledge vise `Olap::Dimension` (celle du paquetage d'analyse OLAP, qui porte les hiérarchies et les sélections de membres).
- Impact sur la thèse : qualifier explicitement `Olap::Dimension` dans le code 4.4 et la règle O1 ; préciser que les dimensions de `Multidimensional` (couche Resource) ne sont pas transformées.

## D-7 — `Olap::Level` est une sous-classe de `Olap::MemberSelection`
- Élément du chapitre : règles O2 et O5 (tableau 4.6) ; code 4.4 (clauses `Level` et `MemberSelection`).
- Constat : dans le CWM, `Level` spécialise `MemberSelection`. Lue avec `oclIsKindOf`, la règle O5 (« sélection de membres S → C_S ⊑ C_L0 ») s'appliquerait aussi à chaque niveau, en concurrence avec O2. Dans le code 4.4, la clause `Level` est redondante (couverte par `MemberSelection`), sans effet sur le verdict.
- Correction appliquée : aucune à ce stade. Correction minimale prévue en E1.5 : O5 ne s'applique qu'aux instances dont le type exact est `MemberSelection` (`oclIsTypeOf`), les instances de `Level` relevant de O1/O2.
- Impact sur la thèse : préciser dans le tableau 4.6 que O5 exclut les niveaux ; signaler dans la section 4.4 que `Level ≺ MemberSelection`.

## D-8 — Pas de relation « plus général que » entre concepts dans `BusinessNomenclature`
- Élément du chapitre : règle N3 (tableau 4.6) ; consigne « À vérifier (1) » de la section 4.5.
- Constat : `Concept` ne porte que `relatedConcept` (non orientée) et `taxonomy`. La seule relation orientée de généralité est `Term.narrowerTerm`, entre termes et non entre concepts ; `Term.concept` relie un terme à ses concepts.
- Correction appliquée : aucune à ce stade. Correction minimale proposée pour E1.5 : N3 s'applique à `Term.narrowerTerm`, remonté aux concepts par `Term.concept`, et produit une annotation (type `skos:broader`), jamais `C ⊑ D` (aucune déclaration d'inclusion n'existe dans le CWM) ; `relatedConcept` produit une annotation de type `skos:related`.
- Impact sur la thèse : reformuler N3 avec les noms réels (`Term.narrowerTerm`, `Concept.relatedConcept`) et retirer le cas « si déclarée d'inclusion », sans support dans le CWM 1.1.

## D-9 — Niveaux Programme et Domaine construits pour l'expérience
- Élément du chapitre : section 4.6.1 (hiérarchie Module → Programme → Domaine) ; consigne « À vérifier (1) » de la section 4.6.
- Constat : OULAD ne contient ni programme ni domaine.
- Correction appliquée : table `data/oulad/hierarchie-module.csv` (décision de l'auteur, 21/10/2026). Domaines `SOC` (AAA, BBB, GGG) et `STEM` (CCC, DDD, EEE, FFF), d'après Kuzilek et al. (2017), répartition **à vérifier sur l'article** ; quatre programmes arbitraires (`P-SOC-1`, `P-SOC-2`, `P-STEM-1`, `P-STEM-2`) ; hiérarchie stricte. Détails dans `data/oulad/README.md`.
- Impact sur la thèse : écrire en section 4.6 et au chapitre 7 que le niveau Programme est construit pour l'expérimentation ; citer la source de la répartition par domaine.

## D-10 — Noms des domaines : `Sciences`/`Lettres` contre `STEM`/`SOC`
- Élément du chapitre : axiomes β2 et β3 (section 4.6.1) ; `spec/ontologie-cas-etude.ofn`.
- Constat : l'ontologie emploie `Sciences` et `Lettres` ; la classification OULAD distingue STEM et sciences sociales. Les deux paires ne coïncident pas (les sciences sociales ne sont pas les lettres).
- Correction appliquée : aucune à ce stade ; E1.7 se joue au niveau de la TBox et n'en dépend pas. **Décision à prendre** avant E1.5 : renommer dans l'ontologie (`Sciences` → `STEM`, `Lettres` → `SciencesSociales`), ou déclarer l'équivalence dans la table d'alignement des noms.
- Impact sur la thèse : aligner l'exemple de la section 4.6 sur les domaines réellement utilisés.
- Décision (22/10/2026, auteur) : option A. Dans `spec/ontologie-cas-etude.ofn`, `:Sciences` devient `:STEM` et `:Lettres` devient `:SciencesSociales` ; β2 et β3 gardent leur structure. Aucune équivalence fausse n'est introduite dans la table d'alignement.

## D-11 — Classes de valeurs `Literal` et `FacetRestriction` ajoutées au paquetage Ontology
- Élément du chapitre : figure 4.4, tableau 4.4 (`DatatypeRestriction`, `DataPropertyAssertion`, annotations) ; annexe A non rédigée.
- Constat : le chapitre ne dit pas comment représenter une valeur littérale (assertion de propriété de données, valeur d'annotation) ni une facette (`xsd:minInclusive "0"`, nécessaire à α3 et à la règle R6).
- Correction appliquée : deux métaclasses concrètes, `Ontology::Literal` (lexicalForm, datatype, language) et `Ontology::FacetRestriction` (facet, value), sous `AnnotatedElement` comme toutes les autres (corollaire 4.3).
- Impact sur la thèse : les mentionner dans la figure 4.4 ou l'annexe A.

## D-12 — Métaclasse `DataOneOf` ajoutée
- Élément du chapitre : règle R6 (« IN → DataOneOf », tableau 4.6) ; tableau 4.4.
- Constat : R6 produit une énumération de valeurs de données, que le tableau 4.4 ne prévoit pas (seul `EnumeratedClass`, énumération d'individus, y figure).
- Correction appliquée : `Ontology::DataOneOf`, sous-classe de `DataRange`, contenant des `Literal`.
- Impact sur la thèse : ajouter `DataOneOf` (constructeur `{v1, …, vn}` sur les données) au tableau 4.4 et à F_K.

## D-13 — Forme des restrictions non fixée par le chapitre
- Élément du chapitre : tableau 4.4 (`SomeValuesFrom`, `AllValuesFrom`, `CardinalityRestriction` « ≤n r, ≥n r.C ») ; figure 4.4.
- Constat : (a) le chapitre ne distingue pas restrictions d'objet et de données, alors que R2/R3 produisent ∀u.dt et ∃u.dt ; (b) il ne dit pas comment distinguer ≤n, ≥n et =n.
- Correction appliquée : (a) une seule métaclasse par restriction, dont le remplissage (`someValuesFrom`, `allValuesFrom`, `onClass`) est typé `OntologyElement` (une `Class` ou un `DataRange`) ; le contrôle du type sera un invariant de bonne formation (E1.3). (b) `CardinalityRestriction.kind ∈ {min, max, exact}` (énumération `Ontology::CardinalityKind`) et `cardinality`.
- Impact sur la thèse : préciser ces deux points dans l'annexe A ; signaler l'invariant ajouté.

## D-14 — Noms de propriétés choisis faute d'annexe A
- Élément du chapitre : section 4.4 (« la spécification complète de chaque métaclasse figure en annexe A »), non encore rédigée.
- Constat : seules quelques propriétés sont nommées par le chapitre (`onProperty`, `someValuesFrom`, `subClass`, `superClass`, `superProperty`, `content`, `source`, `target`, `produced`, `inputs`, `outputs`, attributs de la figure 4.5). Les autres ont été nommées pour le prototype : `Ontology.element`, `Ontology.annotation`, `Intersection/Union.operand`, `Complement.operand`, `EnumeratedClass.oneOf`, `DatatypeRestriction.onDatatype`/`facet`, `EquivalentClasses/DisjointClasses.classes`, `SubPropertyOf.subProperty`, `PropertyChain.properties` (ordonnée, non unique), `HasKey.keyClass`/`properties`, `ClassAssertion.individual`/`type`, `*PropertyAssertion.subject`/`property`/`object`/`value`, `SameIndividual/DifferentIndividuals.individuals`, `AcquiredKnowledge.provenance` (contenue). `AnnotationProperty` et `Annotation` (section 4.4.1) sont placées dans Ontology ; `functional` et `deprecated` sur `Property`, comme dans la figure 4.4. `ClassDescription` et `OntologyProperty` (structure de 2024) restent omises, comme le propose le texte (consigne « À vérifier (3) » de la section 4.4, à confirmer).
- Correction appliquée : noms ci-dessus, dans `models/knowledge/knowledge.ecore` (généré par `KnowledgeMetamodelBuilder`).
- Impact sur la thèse : reprendre ces noms dans l'annexe A ; trancher la consigne (3).

## D-15 — Le CWM au format Ecore ne porte aucune contrainte OCL
- Élément du chapitre : proposition 4.2, conditions (S1) (« K ⊆ K′ ») et (S4) ; définition 4.6 (K).
- Constat : la conversion MOF → Ecore de Dinkla ne reprend pas les contraintes OCL de la spécification OMG : `cwm.ecore` ne contient aucune annotation de contrainte. Dans ce métamodèle, K = ∅ ; la partie « contraintes » de (S1) est vide.
- Correction appliquée : aucune (le CWM n'est pas modifié). Le vérificateur contrôle quand même les annotations de contrainte Ecore et les contextes des invariants de `spec/knowledge-layer.ocl` pour (S4).
- Impact sur la thèse : préciser au chapitre 7 que E1.1 vérifie (S1) sur les métaclasses, propriétés et énumérations, et (S4) sur les contraintes ajoutées ; les contraintes OCL d'origine du CWM 1.1 ne sont pas représentées dans le prototype.

## D-16 — Attributs obligatoires hérités de `ModelElement`
- Élément du chapitre : section 4.4.1 (`AnnotatedElement` spécialise `ModelElement`).
- Constat : `Core::ModelElement` impose `name [1..1]` et `visibility [1..1]`. Tout objet de la couche Knowledge (axiome, restriction anonyme, littéral, correspondance, trace) hérite de ces deux attributs obligatoires.
- Correction appliquée : aucune dans le métamodèle (ce serait modifier le CWM). Les transformations et la désérialisation OWL devront nommer chaque objet (IRI, identifiant de l'axiome ou nom généré, à journaliser).
- Impact sur la thèse : signaler dans la section 4.4.1 cette conséquence de l'héritage de `ModelElement`.

## D-17 — Constructions OWL 2 DL hors du tableau 4.4 et hors de la liste « hors F_K »
- Élément du chapitre : section 4.5.4 (F_K et liste des constructions hors F_K) ; tableau 4.4.
- Constat : certaines constructions d'OWL 2 DL ne figurent ni parmi les constructeurs du tableau 4.4, ni dans la liste hors F_K : `ObjectHasValue`/`DataHasValue`, `InverseObjectProperties` (utilisé au tableau 4.8 : « concerne, inverse de aPassé »), `EquivalentObjectProperties`, `DisjointUnion`, domaines et co-domaines (`ObjectPropertyDomain`, `DataPropertyRange`…, exprimables par `SubClassOf(⊤, ∀u.D)` et `SubClassOf(∃u.⊤, C)`), propriétés fonctionnelles déclarées par axiome (attribut `functional`), `DataIntersectionOf`.
- Correction appliquée : aucune métaclasse ajoutée pour elles. E1.4 mesurera, pour chacune, si elle est préservée logiquement par réécriture (domaines, co-domaines, `DisjointUnion`, fonctionnalité) ou perdue.
- Impact sur la thèse : compléter la liste de la section 4.5.4, et décider du traitement de `InverseObjectProperties`, nécessaire au tableau 4.8.

## D-18 — Table `Etudiant` absente du code 4.9
- Élément du chapitre : code 4.9 (section 4.6.1), `id_etudiant ... REFERENCES Etudiant(id_etudiant)`.
- Constat : la table `Etudiant` est référencée mais pas définie ; le script n'est pas exécutable tel quel.
- Correction appliquée : `Etudiant(id_etudiant INTEGER PRIMARY KEY)` ajoutée en tête de `modules/ic-check/src/main/resources/sql/cas-etude-4.9.sql`.
- Impact sur la thèse : ajouter la table (ou une note) au code 4.9.

## D-19 — Le CWM ne représente pas le caractère strict d'une hiérarchie
- Élément du chapitre : section 4.6.1 (« elle est déclarée stricte ») ; règle O3 (C_Li ⊑ ≤1 r_i).
- Constat : `Olap::LevelBasedHierarchy` et `Olap::HierarchyLevelAssociation` n'ont aucun attribut qui exprime le caractère strict ; une hiérarchie CWM ne peut pas être « déclarée stricte ». L'axiome ≤1 de O3 repose donc sur une hypothèse extérieure au modèle.
- Correction appliquée : aucune en E1.2 (le modèle OLAP est construit sans cette information). À trancher pour E1.5 : paramètre de la transformation ou valeur étiquetée (`TaggedValue`) sur la hiérarchie.
- Impact sur la thèse : préciser en section 4.6.1 et dans la règle O3 d'où vient l'hypothèse de hiérarchie stricte.
- Décision (22/10/2026, auteur) : option A. Une hiérarchie déclarée stricte porte la valeur étiquetée CWM `Core::TaggedValue` `strict = true` (`OlapModels.STRICT_TAG`) ; sans étiquette, la hiérarchie est non stricte et O3 ne produit pas l'axiome ≤1. La hiérarchie Module → Programme → Domaine du cas d'étude est étiquetée. La règle K3 sur une association de niveaux pose cette étiquette.

## D-20 — Eclipse OCL ne résout pas un chemin de paquetages à trois niveaux hors de son paquetage
- Élément du chapitre : code 4.6 (`Relational::NullableType::columnNoNulls`, corrigé en `Relational::Enumerations::NullableType::columnNoNulls` par D-5).
- Constat : avec Eclipse OCL 3.3 (D-3), ce chemin est refusé (« Unknown type ») depuis un contexte de la couche Knowledge, alors qu'il est accepté depuis `Relational::Column`. Limite de l'outil, non du chapitre.
- Correction appliquée : le littéral est désigné par `Enumerations::NullableType::columnNoNulls` (sous-paquetage enregistré sous son nom, unique dans le CWM).
- Impact sur la thèse : aucun sur le code 4.6 corrigé par D-5 ; mentionner la limite au chapitre 7 si l'outil est cité.

## D-21 — Code 4.1 : invariant indéfini pour un rôle sans attribut `transitive` ou une propriété de données
- Élément du chapitre : code 4.1 (`roleSimple`).
- Constat (E1.3, cas 4.1-L1 et 4.1-L2) : `not self.onProperty.oclAsType(Ontology::ObjectProperty).transitive` vaut *invalid* si l'attribut `transitive` [0..1] n'est pas renseigné, et si `onProperty` est une propriété de données (restriction de cardinalité permise en OWL 2 DL, rôle simple par définition). L'invariant rejette ainsi des modèles valides.
- Correction appliquée : `self.onProperty.oclIsKindOf(Ontology::ObjectProperty) implies (self.onProperty.oclAsType(Ontology::ObjectProperty).transitive <> true and DL::PropertyChain.allInstances()->forAll(pc | pc.superProperty <> self.onProperty))`. Texte complet : `results/E1.3-invariants-corriges.ocl`.
- Impact sur la thèse : remplacer le code 4.1.
- Confirmation (E1.4) : sur les modèles issus de la désérialisation OWL, la version écrite rejette 4 restrictions de cardinalité valides (3 sur des propriétés d'objet sans attribut `transitive`, 1 sur une propriété de données) ; la version corrigée les accepte.

## D-22 — Code 4.4 : « réalise » accepte une expression de classe anonyme
- Élément du chapitre : code 4.4 ; définition 4.4 (« un symbole de même arité »).
- Constat (E1.3, cas 4.4-L1) : `self.target.oclIsKindOf(Ontology::Class)` accepte une restriction ou une combinaison booléenne (sous-classes de `Class`), qui ne sont pas des symboles de Sig(O).
- Correction appliquée : `Ontology::Class` remplacé par `Ontology::AtomicClass` dans la première clause.
- Impact sur la thèse : corriger le code 4.4.

## D-23 — Codes 4.5 et 4.6 plus restrictifs que le tableau 4.6
- Élément du chapitre : codes 4.5 et 4.6 ; tableau 4.6 (règles R2, O2, O3) ; tableau 4.8.
- Constat (E1.3, cas 4.5-L1, 4.5-L2, 4.6-L1) : R2 crée une correspondance `décrit` depuis une colonne (tableau 4.8 : « colonne note … décrit compatible ») et O2 depuis les niveaux (disjonction), mais le code 4.5 n'admet ni `Relational::Column` ni `Olap::Level` comme source ; O3 crée une correspondance `contraint` depuis une association de niveaux, que le code 4.6 n'admet pas. Appliquées telles quelles, ces règles produiraient des correspondances mal typées.
- Correction appliquée : sources ajoutées aux invariants — `Olap::Level` et `Relational::Column` au code 4.5, `Olap::HierarchyLevelAssociation` au code 4.6.
- Impact sur la thèse : mettre en accord les codes 4.5–4.6 et le tableau 4.6 (soit étendre les invariants comme ici, soit rattacher ces correspondances à d'autres sources dans le tableau).
- Confirmation (E1.5) : sur le produit réel de T_MD→K, les codes 4.5 et 4.6 tels qu'écrits rejettent 6 et 4 correspondances du cas d'étude (64 et 4 sur OULAD), toutes issues de R2, O2 ou O3 ; les versions corrigées n'en rejettent aucune.

## D-24 — Règle N1 : « décrit » d'un concept métier vers un concept
- Élément du chapitre : règle N1 (tableau 4.6 : « concept métier → concept, décrit ») ; code 4.5.
- Constat (E1.3, cas 4.5-L3) : une correspondance `décrit` doit viser un axiome de TBox depuis une hiérarchie, une association ou une clé étrangère ; N1 produit un concept depuis un `BusinessNomenclature::Concept`. Le cas est rejeté avant comme après les corrections.
- Correction appliquée : aucune. Deux réparations possibles, qui relèvent de la thèse : typer N1 en `réalise`, ce qui contredit la définition 4.4 (un concept métier n'est pas une structure peuplée), ou faire produire à N1 un axiome (déclaration, ou `SubClassOf` avec N3) visé par la correspondance.
- Impact sur la thèse : trancher le type de correspondance de N1 avant E1.5.
- Décision (22/10/2026, auteur) : option C. Le code 4.5 corrigé admet « décrit » de `BusinessNomenclature::Concept` vers `Ontology::AtomicClass` (clause ajoutée en disjonction ; `results/E1.3-invariants-corriges.ocl`). Le cas 4.5-L3 devient conforme.

## D-25 — Schéma relationnel d'OULAD construit pour l'expérience
- Élément du chapitre : protocole E1.2 (« modèle CWM généré à partir du schéma OULAD ») ; chapitre 7.
- Constat : OULAD est distribué en CSV, sans schéma. Les clés, `NOT NULL` et `CHECK` du schéma H2 (`modules/ic-check/src/main/resources/sql/oulad-schema.sql`) sont déduits de `OULAD.names` et des données. `OULAD.names` déclare `weight` entier, alors que 14 valeurs valent 7.5 : la colonne est `DECIMAL(5,2)`. La table `Module` (dimension) provient de `hierarchie-module.csv` (D-9). Le chargement complet (10 900 977 lignes, 5 min 23 s) a vérifié toutes les contraintes déclarées.
- Correction appliquée : schéma ci-dessus ; base H2 hors du dépôt (`%LOCALAPPDATA%/cwmk-e1/h2`, environ 300 Mo après compactage).
- Impact sur la thèse : décrire au chapitre 7 le schéma utilisé (8 tables, 46 colonnes, 7 clés primaires, 8 clés étrangères, 3 CHECK, 39 colonnes NOT NULL) et signaler l'écart de documentation sur `weight`.

## D-26 — Aucun modèle CWM de référence fourni
- Élément du chapitre : section 4.4.5 et protocole E1.2 (« des modèles CWM de référence, conformes au CWM 1.1 »).
- Constat : `models/reference/` est vide. Le corpus d'E1.2 se réduit aux trois modèles générés (fragment du code 4.9, schéma OULAD, dimension Module), plus un témoin non conforme. Le taux 100 % → 100 % ne porte que sur eux ; « conforme » signifie conforme au CWM Ecore (multiplicités, types, confinement), le CWM Ecore ne portant aucune contrainte OCL (D-15).
- Correction appliquée : aucune ; le lanceur E1.2 intègre automatiquement tout `.xmi` déposé dans `models/reference/`.
- Impact sur la thèse : fournir des modèles de référence externes ou écrire la portée exacte du test de non-régression.

## D-27 — Constructions réécrites en F_K lors de la désérialisation OWL
- Élément du chapitre : section 4.5.4 et proposition 4.5 (i) (« les abréviations d'OWL 2, comme DisjointUnion, sont développées en axiomes élémentaires équivalents ») ; D-17.
- Constat : sept types d'axiomes sans métaclasse dans le tableau 4.4 s'expriment exactement avec ses constructeurs : domaines et co-domaines de propriétés d'objet et de données, `DisjointUnion`, propriétés d'objet ou de données équivalentes.
- Correction appliquée : réécriture à la désérialisation — domaine : `SubClassOf(∃r.⊤, C)` ; co-domaine : `SubClassOf(⊤, ∀r.C)` (forme de la règle R2) ; `DisjointUnion(C, D1…Dn)` : `EquivalentClasses(C, D1 ⊔ … ⊔ Dn)` et `DisjointClasses(D1…Dn)` ; propriétés équivalentes : cycle d'inclusions. E1.4 mesure 7/7 axiomes logiquement préservés, 0/7 syntaxiquement (attendu). Dans le cas d'étude, seul α3 (`DataPropertyRange`) est concerné.
- Impact sur la thèse : ajouter ces réécritures à la section 4.5.4 ; la proposition 4.5 (i) vaut pour F_K élargi à ces sept types, en équivalence logique.

## D-28 — Une annotation ne peut viser qu'une entité ou un élément de la couche
- Élément du chapitre : section 4.4.1 (`Annotation` navigable vers `AnnotatedElement`).
- Constat : en OWL 2, le sujet d'une assertion d'annotation est un IRI quelconque, déclaré ou non. Dans la couche, `Annotation.subject` est un `AnnotatedElement` : une annotation sur un IRI sans entité déclarée n'est pas représentable (perdue, signalée).
- Correction appliquée : aucune ; l'assertion est classée `UNSUPPORTED` avec la raison « sujet d'annotation sans entité déclarée ». Le corpus synthétique déclare le sujet de son assertion d'annotation.
- Impact sur la thèse : préciser en section 4.4.1 que seuls les éléments de la couche peuvent être annotés.

## D-29 — Les caractéristiques de propriétés sont des attributs, non des axiomes
- Élément du chapitre : figure 4.4 (`functional`, `transitive`, `symmetric`, `inverseFunctional` attributs de `Property`/`ObjectProperty`) ; code 4.2 (partition des axiomes).
- Constat : un axiome `FunctionalObjectProperty(r)` devient la valeur d'un attribut : il n'est pas un objet `DL::Axiom`. Il ne peut donc ni porter d'annotation (perdue, statut `PARTIAL` si l'axiome source en avait), ni appartenir à une unité de connaissance, ni recevoir une provenance (définition 4.3), ni être la cible d'une correspondance — alors que la règle R2 produit « u_c fonctionnelle » avec une correspondance.
- Correction appliquée : aucune dans le métamodèle (la figure 4.4 est suivie). La préservation logique et syntaxique de ces axiomes est mesurée (5/5 en E1.4).
- Impact sur la thèse : soit ajouter une métaclasse d'axiome de caractéristique au paquetage DL, soit préciser que ces caractéristiques échappent à la partition Oe/Oa et aux correspondances.
- Décision (22/10/2026, auteur) : l'attribut est conservé (figure 4.4). La fonctionnalité produite par R2 est couverte par la correspondance « réalise » qui relie la colonne à u_c ; aucune correspondance propre ni métaclasse d'axiome n'est ajoutée.

## D-30 — Ontologies publiques absentes du corpus d'E1.4
- Élément du chapitre : protocole E1.4 (b) (« 3 à 5 ontologies publiques de tailles et expressivités différentes »).
- Constat : `data/ontologies/` n'existe pas ; aucune ontologie externe n'a été fournie (pas d'accès réseau pendant les expériences, règle 6).
- Correction appliquée : aucune ; le lanceur E1.4 traite automatiquement tout fichier `.owl`, `.ofn`, `.ttl`, `.rdf`, `.omn` ou `.owx` déposé dans `data/ontologies/`.
- Impact sur la thèse : fournir ces ontologies, ou limiter la portée d'E1.4 au cas d'étude et au corpus synthétique.

## D-31 — Implications que HermiT ne décide pas
- Élément du chapitre : protocole E1.4 (préservation logique « O′ ⊨ α », HermiT).
- Constat : HermiT ne décide pas l'implication d'une règle SWRL (exception) ; l'implication n'a pas de sens pour les axiomes non logiques (déclarations, annotations). Pour ces axiomes, seule la préservation syntaxique est mesurée (`entailed = NA`).
- Correction appliquée : statut `NA` dans `results/E1.4-allerretour-K.csv` ; la règle SWRL est de toute façon perdue (hors OWL 2 DL).
- Impact sur la thèse : aucun ; à mentionner dans la description de la mesure (chapitre 7).

## D-32 — Éléments produits sans type de correspondance (règles O4, O5, N2, N3)
- Élément du chapitre : tableau 4.6 (colonne « Type de µ ») ; code 4.7 (`sourceTracee` : tout élément produit est relié à sa source par une correspondance de la même trace).
- Constat : quatre règles produisent un élément que le tableau 4.6 ne relie par aucune correspondance admise par les codes 4.4–4.6 : O5 produit l'axiome C_S ⊑ C_L0 (μ : réalise seulement, qui vise C_S) ; O4 produit la propriété r* (aucune source admise pour « réalise ») ; N2 et N3 produisent des annotations (« — » pour N2 ; une annotation n'est pas un `KnowledgeElement`, elle ne peut être cible d'une correspondance). Inscrits comme sorties de leur trace, ces éléments violeraient le code 4.7.
- Correction appliquée : O5 crée en outre une correspondance « décrit » de la sélection de membres vers l'axiome, et le code 4.5 corrigé admet `Olap::MemberSelection` comme source (cas 4.5-L4) ; les annotations de N2 et N3 enrichissent un concept déjà tracé et ne sont pas inscrites comme sorties ; O4, facultative, reste désactivée par défaut, et sa vérification par le code 4.7 est rapportée telle quelle par E1.5.
- Impact sur la thèse : compléter la colonne « Type de µ » du tableau 4.6 pour O5 ; préciser le statut des annotations dans les traces et la correspondance de r* (O4).
- Mesure (E1.5) : avec l'option O4 sur le cas d'étude, 1 trace sur 15 viole le code 4.7 corrigé (la trace de O4, dont la propriété r* n'est visée par aucune correspondance) ; sans O4, les 14 traces du cas d'étude et les 86 d'OULAD le satisfont.

## D-33 — Tableau 4.8 : symboles « nouveaux » déjà déclarés dans l'ontologie de travail
- Élément du chapitre : tableau 4.8 (« Évaluation (nouveau) », « Domaine (nouveau) ») ; `spec/ontologie-cas-etude.ofn`.
- Constat : l'ontologie de travail déclare `:Evaluation` (sous-classe de `:EvaluationEchouee`, ajout de travail) et `:Domaine` (super-classe des domaines). Le tableau 4.8 les traite pourtant comme des symboles nouveaux.
- Correction appliquée : la table d'alignement `data/alignement-cas-etude.csv` suit le tableau 4.8 : la table `Evaluation` et le niveau `Domaine` reçoivent des symboles nouveaux dans l'espace `http://fianarantsoa.mg/these/schema#`, sans collision avec l'ontologie. Les degrés d'alignement du tableau sont reproduits avec ce choix.
- Impact sur la thèse : soit aligner `Evaluation` et `Domaine` sur les symboles existants (et recalculer les degrés), soit retirer ces deux classes de l'ontologie de l'annexe C ; préciser que l'alignement des noms est fourni par le concepteur.

## D-34 — La table de faits Evaluation est transformée dans le tableau 4.8
- Élément du chapitre : section 4.5.2 (« les faits ne sont pas transformés par défaut ») ; code 4.9 (`Evaluation -- table de faits`) ; tableau 4.8.
- Constat : le tableau 4.8 applique R1, R2, R5 et R6 à `Evaluation`, déclarée table de faits par le code 4.9 ; la table de dimension `Module` n'est pas transformée par R1 (elle est représentée par la dimension OLAP).
- Correction appliquée : T_MD→K prend une sélection explicite de tables ; pour le cas d'étude, `{Evaluation}` (`CaseStudy.TABLES_4_8`). Par défaut, toutes les tables sauf les tables de faits déclarées.
- Impact sur la thèse : préciser que la transformation de `Evaluation` est une sélection explicite (« à la demande »), et que la table de dimension est traitée par les règles O.

## D-35 — Hiérarchie « couvrante » : l'axiome existentiel de O3 est produit sans condition
- Élément du chapitre : section 4.5.2 (« une hiérarchie stricte et couvrante […] se traduit par une restriction existentielle et une restriction de cardinalité maximale ») ; tableau 4.6 (O3) ; D-19.
- Constat : comme le caractère strict (D-19), le caractère couvrant (tout membre a un parent) n'est pas représenté dans le CWM. Le tableau 4.6 produit C_Li ⊑ ∃r_i.C_Li+1 sans condition.
- Correction appliquée : l'axiome existentiel est produit sans condition (tableau 4.6) ; seul l'axiome ≤1 dépend de la valeur étiquetée `strict` (D-19).
- Impact sur la thèse : soit conditionner l'axiome existentiel à une étiquette `couvrante`, soit indiquer que toute hiérarchie est supposée couvrante.

## D-36 — R2 ne peut pas rendre fonctionnelle une propriété existante
- Élément du chapitre : règle R2 (« u_c fonctionnelle ») ; D-29.
- Constat : quand la colonne est alignée sur une propriété existante de l'ontologie (`note` → `:note`), poser l'attribut `functional` modifierait la connaissance explicite Oe elle-même, hors de toute unité de connaissance (la fonctionnalité est un attribut, D-29).
- Correction appliquée : la fonctionnalité n'est posée que sur les propriétés nouvelles ; pour une propriété existante, le journal de la transformation le signale (« fonctionnalité non posée sur le symbole existant », cas d'étude : `:note`).
- Impact sur la thèse : à rapprocher de D-29 ; si la fonctionnalité devient un axiome, elle pourra être proposée comme connaissance candidate, comme les autres axiomes issus du schéma.

## D-37 — ABox induite : fonction d'identité des individus et restriction à la signature de α
- Élément du chapitre : équation (4.1) (A_D = { k(a) | (e, k) « réalise », a ∈ e^D }) ; proposition 4.1 ; expérience E1.6.
- Constat : l'équation (4.1) ne dit pas quel individu désigne une ligne a. Avec une ligne = un individu, deux tables qui portent sur les mêmes entités (ex. `Diplome` et `EnAbandon`, deux sous-ensembles d'inscriptions) n'ont jamais d'individu commun : la disjonction (i) serait toujours satisfaite. Pour (iii), plusieurs lignes d'une table sans clé doivent pouvoir désigner le même individu, faute de quoi ≤1 r ne peut jamais être violée.
- Correction appliquée : `InducedAbox` prend une fonction d'identité explicite (par table : un nom d'entité et les colonnes identifiantes ; la clé primaire par défaut) ; l'IRI d'un individu est `entité_valeurs`. Pour E1.6 : inscription = (code_module, code_presentation, id_student), résultat = (id_assessment, id_student), site = id_site, cours = (code_module, code_presentation). A_D est restreinte aux assertions sur la signature de α : sans autre axiome de TBox, les autres assertions ne changent pas la cohérence de {α} ∪ A_D. Pour (iii), l'hypothèse du nom unique est explicitée par un axiome DifferentIndividuals sur les cours.
- Impact sur la thèse : compléter l'équation (4.1) par une fonction d'identité id : e^D → individus (ou l'hypothèse « une ligne, un individu » et ses limites) ; mentionner que la proposition 4.1 (iii) suppose l'hypothèse du nom unique.
- Décision (22/10/2026, auteur) : l'équation (4.1) est complétée par une fonction d'identité id_e : e^D → Δ (par défaut, la valeur de la clé primaire de e ; deux tables qui portent sur les mêmes entités partagent la même fonction), et devient A_D = { k(id_e(a)) | (e, k) « réalise », a ∈ e^D } (et k(id_e(a), v) ou k(id_e(a), id_e′(b)) pour les colonnes et les clés étrangères). Pour l'hypothèse du nom unique, une relecture du chapitre montre qu'elle y figure déjà : la proposition 4.1 suppose A_D « complétée par l'assertion que ses individus sont deux à deux distincts », la proposition 4.4 (i) en fait autant pour K3, et l'équation (4.2) adopte l'unicité des noms ; le constat initial de cet écart sur ce point est donc retiré, et seule une précision est proposée (les individus distincts sont les images distinctes par id_e). L'implémentation (`InducedAbox`) suit déjà cette définition ; texte proposé : `docs/texte-chapitre4-D37-D38.tex`.

## D-38 — K3 « satisfaite par construction » suppose que la table a une clé
- Élément du chapitre : tableau 4.7, règle K3 (« rien à faire si r est une FK de e_A ») ; proposition 4.4 (i).
- Constat : une clé étrangère de e_A donne au plus une valeur par **ligne**, non par **individu**. Si e_A n'a pas de clé primaire et que plusieurs lignes désignent le même individu (D-37), l'axiome A ⊑ ≤1 r peut être violé alors que la structure (inchangée) accepte les données. E1.6, forme (iii) : K3 tel qu'écrit accepte les 3 jeux en violation (k = 1, 10, 100) ; acceptation et cohérence coïncident sur 1 jeu sur 4 seulement.
- Correction appliquée : variante corrigée de K3 (constructeur `K2md(ctx, allowNotNull, identities)`) : si e_A n'a pas de clé primaire et qu'une identité est fournie, K3 produit une contrainte UNIQUE sur les colonnes d'identité (« UNIQUE sur l'identité … (table sans clé, D-38) »). Le comportement par défaut reste celui du chapitre ; E1.6 rapporte les deux variantes (colonnes `structureAccepts` et `structureCorrectedAccepts`). La variante corrigée coïncide avec la cohérence sur les 4 jeux de (iii). L'UNIQUE est une condition suffisante (elle refuse aussi deux lignes identiques), plus forte que la dépendance fonctionnelle identité → FK.
- Impact sur la thèse : restreindre « rien à faire » au cas où e_A a une clé (primaire ou unique) qui détermine l'individu ; sinon produire l'unicité de l'identité (ou la dépendance fonctionnelle identité → FK) ; nuancer la proposition 4.4 (i) en conséquence.
- Décision (22/10/2026, auteur) : le comportement par défaut de K3 reste celui du chapitre (« satisfaite par construction »), pour la traçabilité avec le texte tel qu'écrit ; la correction reste une variante explicite (`K2md(ctx, allowNotNull, identities)`), et E1.6 rapporte les deux. Le choix de la structure corrigée (UNIQUE sur l'identité, ou précondition « e_A a une clé » avec contrôle ETL identité → FK) reste ouvert.
- Décision (22/10/2026, auteur) : forme de la correction = précondition et contrôle ETL (recommandation retenue). K3 corrigée : si r est réalisée par une clé étrangère de e_A, l'axiome est satisfait par construction lorsque l'identité id_{e_A} (D-37) contient une clé, primaire ou unique, de e_A ; sinon K3 produit un contrôle ETL « dépendance fonctionnelle id_{e_A} → colonnes de la clé étrangère » (`Core::Constraint`, langage ETL, éléments contraints : la clé étrangère et les colonnes d'identité), relié à l'axiome par une correspondance « contraint » ; sans identité connue (ni fournie, ni clé primaire), aucune structure. La variante UNIQUE est abandonnée (plus forte que nécessaire). Le comportement par défaut reste celui du chapitre (décision précédente) ; la variante corrigée est `K2md(ctx, allowNotNull, identities)` avec une fonction d'identité non vide. E1.6 : la variante corrigée coïncide avec la cohérence sur les 4 jeux de (iii), et préserve la sémantique au sens de la proposition 4.4 (i) (acceptation ⇔ cohérence), comme K2.

## D-39 — Pas d'emplacement pour la justification dans la trace de vérification
- Élément du chapitre : section 4.6.4 (« Le raisonneur la calcule et l'enregistre dans la trace de la vérification ») ; paquetage Mapping, `TransformationTrace` et énumération `TraceKind` (figure 4.5).
- Constat : `TraceKind` = {k2md, md2k, createCorrespondence, deleteCorrespondence, revision} ne contient pas d'opération de vérification, et une trace ne relie que des éléments de modèle (`inputs`, `outputs`) et des correspondances (`produced`) ; rien ne porte le degré calculé ni la justification.
- Correction appliquée : le métamodèle n'est pas modifié. E1.7 attache la justification calculée à la correspondance « décrit » sous forme de valeur étiquetée CWM (`Core::TaggedValue`, tag `justification`), et la consigne dans `results/E1.7-illustration.json`.
- Impact sur la thèse : soit ajouter un littéral `verification` à `TraceKind` (les axiomes de la justification étant alors les `inputs` de la trace), soit reformuler la phrase (« et la conserve avec la correspondance ») ; à rapprocher du chapitre 5 (politique de révision, qui s'appuie sur cette justification).

## D-40 — Le code Java généré du CWM ne compile pas avec Java 16 et plus
- Élément du chapitre : aucun directement (protocole E1.8, critère C1) ; outillage (D-1).
- Constat : le code généré par EMF en 2014 (`net.dinkla.cwm/src`, 839 fichiers) déclare l'interface `CWM.Record.Record` ; à partir de Java 16, `java.lang.Record`, importé implicitement, rend le nom ambigu dans `RecordFactoryImpl`, `RecordSwitch` et `RecordAdapterFactory` (5 erreurs de compilation avec `--release 21`).
- Correction appliquée : le module `cwm-generated` compile ces sources sur place, sans copie ni modification, en `--release 11` ; il compile alors sans erreur avec EMF 2.43 et le JDK 21. Le reste du projet reste en Java 21.
- Impact sur la thèse : aucun sur le chapitre 4 ; à mentionner au chapitre 7 (prototype) : un outil qui exploite le CWM par son code généré dépend de l'âge de ce code, indépendamment de la couche Knowledge.

## D-41 — Avec le CWM généré, la couche Knowledge ne peut pas rester dynamique
- Élément du chapitre : section 4.4.1 (`AnnotatedElement` spécialise `Core::ModelElement`) ; section 4.5.5 (outillage) ; protocole E1.8, critère C3.
- Constat : quand le CWM est chargé par son code généré, EMF instancie une métaclasse dynamique de la couche par la fabrique générée de son plus proche super-type généré, ici `Core::ModelElement`, qui est abstrait : `CoreFactoryImpl.create` lève « The class 'ModelElement' is not a valid classifier » et aucun modèle étendu ne se charge. La couche doit donc, dans ce déploiement, avoir son propre code (généré à partir d'un genmodel qui référence celui du CWM sans le regénérer).
- Correction appliquée : d'abord émulée par une fabrique (objets créés comme sous-classes de `ModelElementImpl`), la correction est désormais réelle (24/10/2026, à la demande de l'auteur) : le code Java de la couche est généré par EMF dans `modules/knowledge-generated` (135 fichiers, paquetages `mg.univfianar.these.cwmk.knowledge.*`, Java 11) à partir de `models/knowledge/knowledge.genmodel`, qui référence le genmodel du CWM de J. Dinkla (`usedGenPackages`) sans le regénérer ; `AnnotatedElementImpl` étend `CWM.Core.impl.ModelElementImpl`. Lanceur `E18CodeGeneration` (sortie `results/E1.8-generation-code.json`) : génération sans erreur, empreinte de `net.dinkla.cwm/src` identique avant et après. Le code généré a la même signature que `knowledge.ecore` (vérifié par E1.8 et par `E18LegacyToolsTest`). `knowledge.ecore` référençant `models/cwm/cwm.ecore` et le genmodel de Dinkla sa copie identique, les deux URI sont confondues à la génération (table d'URI du ResourceSet).
- Impact sur la thèse : préciser en section 4.5.5 (ou au chapitre 7) que l'extension se déploie, avec un CWM généré, par génération du code de la couche à partir d'un genmodel qui importe celui du CWM ; la conservativité vaut aussi au niveau du code (le code du CWM n'est ni regénéré ni modifié).

## D-42 — P5 : un outil CWM « voit » les éléments de la couche, et ne lit un fichier étendu qu'en mode tolérant
- Élément du chapitre : principe P5 (section 4.2 : « tout outil qui exploite le CWM d'origine continue de fonctionner sur le référentiel étendu, en ignorant simplement les éléments qu'il ne connaît pas ») ; protocole E1.8, critères C3 et C4.
- Constat : (1) parce que `AnnotatedElement` spécialise `ModelElement` (choix de la section 4.4.1), un outil écrit contre l'API du CWM qui énumère des `ModelElement` reçoit aussi les éléments de la couche, sous leur forme générique ; il ne les ignore pas. E1.8 : sur les trois modèles étendus, la sortie de l'outil est celle de la projection CWM plus exactement une ligne par racine de la couche (58, 73 et 294), sans aucune ligne du CWM perdue ni exception ; le critère C3 tel qu'il était fixé (« exactement la même sortie ») n'est donc pas atteint au sens strict. (2) Un outil qui ne connaît pas la couche ne lit pas un fichier XMI qui la contient avec les options par défaut d'EMF (`PackageNotFoundException`) ; il le lit avec les options tolérantes (`OPTION_RECORD_UNKNOWN_FEATURE`, `OPTION_LAX_FEATURE_PROCESSING`, gestionnaire de paquetage manquant), ou si la couche est persistée dans un fichier séparé, ce que permettent les références unidirectionnelles : dans ces deux cas, sortie identique à la projection.
- Correction appliquée : aucune au métamodèle ; E1.8 qualifie l'issue de C3 (« projection + n racines de la couche vues comme ModelElement ») sans changer le critère, et mesure les trois modes de lecture de C4.
- Impact sur la thèse : reformuler la seconde conséquence de P5 : un outil qui exploite le CWM d'origine continue de fonctionner sur le référentiel étendu ; il y rencontre les éléments de la couche comme des `ModelElement` génériques, ce qui est la contrepartie de l'ancrage par spécialisation ; et, à la persistance, la couche se range dans des ressources distinctes (ou l'outil lit en mode tolérant), les références allant de la couche vers le CWM.

## D-43 — Générateur EMF et JDT pris dans le dépôt p2 d'Eclipse, hors de la pile Maven
- Élément du chapitre : aucun (outillage ; CLAUDE.md, règle 4 « versions figées (Maven) ») ; D-41.
- Constat : la pile Maven du projet ne contient ni le générateur EMF (`org.eclipse.emf.codegen.ecore`, `org.eclipse.emf.codegen`) ni JDT, que le générateur exige même pour une génération neuve (gestion des imports et fusion : `CodeGenUtil.instantiateFacadeHelper`), avec leurs dépendances Eclipse (`core.runtime`, `core.resources`, `equinox.*`, `osgi`, `text`…). Les expériences s'exécutent sans réseau (règle 6).
- Correction appliquée : les 17 jars sont pris dans le dépôt p2 de l'installation Eclipse Modeling de l'auteur (`~/.p2/pool/plugins`, générateur 2.47.0.v20260704-1256, compatible EMF 2.43) et installés dans le dépôt Maven local sous `org.eclipse.emf.codegen.deps`, avec leur version exacte, par `modules/knowledge-generated/installer-generateur-emf.sh` ; leurs empreintes SHA-256 sont versionnées (`generateur-emf.sha256`). Seul le lanceur `E18CodeGeneration` en dépend (les jars JDT en portée runtime) ; le code généré, lui, est versionné et ne dépend que d'EMF et du CWM généré.
- Impact sur la thèse : à mentionner au chapitre 7 (prototype, reproductibilité) : la régénération du code de la couche suppose une installation Eclipse Modeling (ou ces jars) ; l'exécution des expériences, non.

## D-44 — Temps SQL d'E1.6 mesurés sur le cache de résultats de H2
- Élément du chapitre : aucun (mesure ; protocole E1.6, coûts, et sa répétition du 24/10/2026).
- Constat : H2 réutilise par défaut le résultat d'une requête identique lorsque les tables n'ont pas changé (réglage `OPTIMIZE_REUSE_RESULTS`). Les médianes SQL d'E1.6 (5 exécutions dans `E16Concordance`, 10 après échauffement dans `E16CostRepetitions`) mesuraient donc ce cache : 0,009 à 0,1 ms, au lieu d'un parcours réel. Vérification sur une table de 173 739 lignes : 0,07 à 0,4 ms avec le réglage par défaut après la première exécution, 8 à 23 ms sans réutilisation. Les temps HermiT et tous les verdicts ne sont pas concernés ; la première mesure SQL de chaque jeu de la grille de concordance (`sqlMs`, tables recréées) l'était déjà sans cache.
- Correction appliquée : les deux lanceurs exécutent `SET OPTIMIZE_REUSE_RESULTS FALSE` sur leur connexion avant toute mesure ; E1.6 et sa répétition des coûts sont relancées.
- Impact sur la thèse : aucun sur le chapitre 4 ; au chapitre 8, ne reporter que les temps SQL mesurés sans réutilisation des résultats (les chiffres « < 0,3 ms » des rapports antérieurs au 24/10/2026 sont à écarter). La conclusion (lecture close moins coûteuse de plusieurs ordres de grandeur) est inchangée.

## D-45 — HermiT déclare « non impliqué » un axiome présent dans l'ontologie
- Élément du chapitre : aucun directement (outillage ; mesure de la préservation logique, prop. 4.5 (i), protocoles E1.4 et E1.9) ; à rapprocher de D-31.
- Constat : E1.9 (P1, graine 21261391) a produit une ontologie cohérente de F_K pour laquelle HermiT 1.4.5.519 répond `isEntailed(ObjectPropertyAssertion(r1 i0 i1)) = false` alors que l'axiome appartient à l'ontologie, et que la même instance renvoie `i1` comme valeur de `r1` pour `i0`. Le défaut disparaît sans l'axiome `EquivalentClasses(ObjectOneOf(i1) ObjectExactCardinality(1 r1 ObjectAllValuesFrom(rc C1)))` (nominal et cardinalité qualifiée). L'aller-retour, lui, restitue l'ontologie à l'identique : la « perte » venait du raisonneur.
- Correction appliquée : un axiome présent à l'identique est compté comme préservé (il est trivialement impliqué) ; dans `RoundTrip`, le contrôle inverse ne consulte plus HermiT pour un axiome de O′ présent dans O ; dans E1.9, les réponses contraires de HermiT sont comptées à part (« défaut du raisonneur »). Sans effet sur E1.4 (aucun cas concerné). La préservation des axiomes réécrits ou non identiques reste jugée par HermiT.
- Impact sur la thèse : au chapitre 7 ou 8, signaler que l'oracle de préservation logique est un raisonneur, lui-même faillible ; un second raisonneur (Pellet, Openllet, Konclude) permettrait de croiser les verdicts.
- Complément (24/10/2026, croisement des raisonneurs) : Openllet 2.6.5 répond correctement sur ce cas (l'axiome est impliqué), ce qui confirme de façon indépendante le défaut de HermiT. Sur l'ensemble du croisement, HermiT et Openllet ne sont en désaccord nulle part ailleurs que sur ce cas et sur celui de D-46.
- Complément (25/10/2026, rejeu) : le défaut n'est pas apparu dans la campagne sur ca6787d (même graine), mais il est apparu dans la campagne finale sur b5bdc08 (1 occurrence, graine 21261391). Rejoué 10 fois avec des raisonneurs neufs (E1.9, `reasonerReplays`), il se manifeste à chaque fois quand HermiT est interrogé sur O elle-même, mais seulement dans une partie des rejeux sur O′ après l'aller-retour (même contenu, ordre de construction différent) : la réponse de HermiT dépend du contexte d'exécution. Le décompte de D-45 dans une exécution donnée n'est donc pas une mesure stable ; seul le rejeu l'est.

## D-46 — Openllet ne voit pas l'équivalence DataPropertyRange(u, xsd:string) ≡ ⊤ ⊑ ∀u.xsd:string
- Élément du chapitre : aucun directement (outillage ; croisement des raisonneurs, E1.4 et E1.9) ; réécriture des co-domaines de données (D-27).
- Constat : sur l'ontologie minimale {DataPropertyRange(u, xsd:string)}, Openllet 2.6.5 répond que SubClassOf(owl:Thing, DataAllValuesFrom(u, xsd:string)) n'est pas impliqué, et réciproquement ; plus encore, sur une ontologie qui contient DataPropertyRange(u, xsd:string), il déclare cet axiome lui-même non impliqué, de façon reproductible (rejeu d'E1.9 : à chaque rejeu) ; HermiT répond « impliqué » dans les deux sens, ce qui est correct (les deux axiomes sont équivalents en OWL 2). Avec xsd:integer, les deux raisonneurs répondent « impliqué ». E1.9 (P1, F_K élargi) : 11 ontologies, 22 désaccords (un dans chaque sens par ontologie), tous dus à cette seule construction ; aucune violation, puisque HermiT trouve l'implication.
- Correction appliquée : aucune ; la règle de décision du croisement (violation seulement si aucun raisonneur ne trouve l'implication, désaccords consignés à part) absorbe le défaut. Openllet ne décide pas non plus les implications de chaînes de propriétés, de HasKey, de DisjointUnion, de règles SWRL et de DatatypeDefinition (E1.4) : pour ces constructions, HermiT reste seul juge.
- Impact sur la thèse : au chapitre 7 ou 8, indiquer que la préservation logique est jugée par deux raisonneurs, que chacun a montré un défaut (D-45 pour HermiT, D-46 pour Openllet), et que leur croisement en protège les verdicts.
- Précision (20/11/2026, point R5 de la demande de la rédaction du 19/11/2026) : la règle SWRL fait exception à la dernière phrase de la correction : ni HermiT ni Openllet n'en décident l'implication (E1.4, sonde S54 : `entailed` et `entailed_openllet` valent NA ; D-31). HermiT décide seul les chaînes de propriétés, HasKey et DisjointUnion (S06, S07, S38) ; pour DatatypeDefinition (S59), il répond « non impliqué ». Décision de l'auteur (20/11/2026) : « Appliquer R5 à D-46 dans DEVIATIONS.md ». Sans effet sur les résultats ni sur les sorties générées d'E1.
