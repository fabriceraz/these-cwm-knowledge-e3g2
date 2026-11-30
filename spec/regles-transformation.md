# Règles de transformation (chapitre 4, section 4.5, tableaux 4.6 et 4.7)

Notation : C_e = concept créé pour l'élément e ; u_c = propriété de données de la
colonne c ; r_e = propriété d'objet ; dt(c) = type OWL du type SQL de c.
Si le symbole existe déjà dans l'ontologie (table d'alignement des noms fournie par
le concepteur), **le réutiliser** au lieu d'en créer un, et calculer le degré
d'alignement de la correspondance `décrit` (aligné / compatible / en conflit,
section 4.3.2).

Chaque application de règle crée : les éléments cibles, la correspondance μ du type
indiqué, une `TransformationTrace` (opération `md2k` ou `k2md`). Les axiomes
produits depuis le schéma vont dans une `ExplicitKnowledge` de source
« schéma CWM ».

## T_MD→K (métadonnées → connaissances)

| Id | Élément CWM | Éléments produits | Type μ |
|----|-------------|-------------------|--------|
| R1 | table T | concept C_T | réalise |
| R2 | colonne c de T (hors FK) | u_c ; ∃u_c.⊤ ⊑ C_T ; ⊤ ⊑ ∀u_c.dt(c) ; u_c fonctionnelle | réalise, décrit |
| R3 | colonne c NOT NULL | C_T ⊑ ∃u_c.dt(c) | contraint |
| R4 | clé primaire / unique sur c | HasKey(C_T, u_c) | contraint |
| R5 | FK f de T vers T' | r_f ; ∃r_f.⊤ ⊑ C_T ; ⊤ ⊑ ∀r_f.C_T' ; C_T ⊑ ≤1 r_f ; si non nulle : C_T ⊑ ∃r_f.C_T' | réalise, décrit, contraint |
| R6 | CHECK sur c de forme reconnue (=, <, <=, BETWEEN avec constantes ; IN → DataOneOf) | ⊤ ⊑ ∀u_c.dt(c)[facettes] | contraint |
| O1 | dimension D de niveau de base L0 | concept C_L0 | réalise |
| O2 | niveau L_i (i>0) | C_Li ; niveaux deux à deux disjoints | réalise, décrit |
| O3 | association de niveaux L_i → L_i+1 | r_i ; C_Li ⊑ ∃r_i.C_Li+1 ; C_Li ⊑ ≤1 r_i | réalise, décrit, contraint |
| O4 | hiérarchie L0 → … → Ln (option) | r* ; r_0 ∘ … ∘ r_n-1 ⊑ r* | décrit |
| O5 | sélection de membres S de D | C_S ⊑ C_L0 | réalise |
| N1 | concept métier | concept | décrit |
| N2 | terme | annotation rdfs:label | — |
| N3 | relation « plus général que » | C ⊑ D si déclarée d'inclusion, sinon annotation (type skos:broader) | décrit |

Les tables de faits ne sont **pas** transformées par défaut.

## T_K→MD (connaissances → métadonnées)

Pré-condition : les symboles de l'axiome sont déjà cibles de correspondances `réalise`.

| Id | Axiome | Structure CWM produite | Sémantique (prop. 4.4) |
|----|--------|------------------------|------------------------|
| K1 | ⊤ ⊑ ∀u.dt[facettes] | CheckConstraint sur c | préservée |
| K2 | A ⊓ B ⊑ ⊥ | contrainte de contrôle ETL (aucun membre commun à e_A et e_B) | préservée |
| K3 | A ⊑ ≤1 r | unicité de la source dans la table qui réalise r (rien à faire si r est une FK de e_A) | préservée |
| K4 | HasKey(A, u) | clé unique sur c | préservée |
| K5 | A ⊑ ∃r.B, A ⊑ ∃u.dt | NOT NULL sur f ou c — **uniquement sur décision explicite** (paramètre) | renforcée |
| K6 | A ⊑ B, A non réalisé, B réalisé par une dimension | MemberSelection sur la dimension (ou attribut booléen) | structure nouvelle |
| — | autres axiomes | aucune : l'axiome reste dans la couche Knowledge | — |

## Fragments

- F_K : axiomes construits avec les constructeurs du tableau 4.4 (AtomicClass,
  Intersection/Union/Complement, Some/AllValuesFrom, CardinalityRestriction
  qualifiée, EnumeratedClass, DatatypeRestriction ; SubClassOf, EquivalentClasses,
  DisjointClasses, SubPropertyOf, PropertyChain, HasKey ; ClassAssertion,
  Object/DataPropertyAssertion, SameIndividual, DifferentIndividuals ; propriétés
  transitive / symétrique / fonctionnelle / inverse-fonctionnelle ; annotations).
- Hors F_K (à mesurer en E1.4) : ObjectHasSelf, inverses dans les expressions de
  classes, propriétés réflexives / irréflexives / asymétriques, DisjointObjectProperties,
  DataUnionOf / DataComplementOf, NegativePropertyAssertion, individus anonymes,
  annotations d'annotations, règles SWRL.
- F_MD : axiomes de la forme K1–K6 dont tous les symboles sont réalisés.
