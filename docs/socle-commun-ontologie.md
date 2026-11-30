# Socle commun et ontologie enrichie : projet à valider

Proposition du 05/11/2026. Rien n'est appliqué : ni `spec/ontologie-cas-etude.ofn`, ni le code. Les axiomes ci-dessous sont un **projet soumis à
l'auteur**, à garder ou à retirer un par un. Les chiffres viennent de `results/E4/ontologie-candidats.json` (`scripts/ontologie_candidats.py`),
calculés sur **2013B et 2013J seulement** : 2014 n'a pas été lu, pour préserver l'évaluation de la génération 2.

## 1. Le socle commun

| Couche | Contenu | Touche |
|---|---|---|
| S1. Spécification | Chapitres 5 et 6 corrigés d'abord (algorithme 1, définitions 5.5, 6.10, 6.15, figures 5.2 et 6.3) | E2, E3, E4 |
| S2. Ontologie et données | O^e enrichie, correspondances μ, ABox induite, contraintes de chargement, variables → concepts | E1 à recontrôler, E2, E3, E4 |
| S3. Algorithme 1 | Seuils par famille, q commensurable, transitions, précision unique, réouverture | E2, E3 |
| S4. Stratégies | s1 et s4 sur le vocabulaire de O^e, s2 avec mémoire, s6 calibrée et à variables ontologiques | E2, E3 |
| S5. Gouvernance | Coût réel, d_t, C_coh sur plusieurs conflits, capteur redéfini | E3 |
| S6. Métamodèle | B1 à B8 en standard, candidats enregistrés, révision et alarmes structurées | E3, E4 |
| S7. Banc d'essai | Options par lot, non-régression, Q4v, A/A, audit E4 réutilisé | toutes |

Ordre : S1 → S2 → S6 → S3 → S4 → S5 → S7. Le métamodèle précède les algorithmes, parce qu'ils y écrivent leurs traces.

## 2. Limite de « enrichir au maximum »

Enrichir beaucoup est utile, mais trois limites sont structurelles :

1. **Une exception rend l'ABox incohérente.** Un axiome strict violé par une seule ligne rend O^act ∪ A incohérente : (V2) ne teste plus rien, puisqu'elle
   suppose la base cohérente. Ce qui a des exceptions doit donc être une contrainte de chargement, pas un axiome.
2. **Tout ce qu'on écrit n'est plus à apprendre.** Un axiome déjà dans O^e rend le candidat redondant (V3). Il faut laisser aux stratégies les
   régularités qui ne sont pas des règles de domaine.
3. **Le monde est ouvert.** OWL ne conclut rien d'une absence : « aucune activité » ne se déduit pas. Il faut un fait matérialisé par μ, ou un contrôle SQL
   en monde clos (`ic-check`).

D'où un classement en trois niveaux :

| Niveau | Forme | Critère | Exemple mesuré sur 2013 |
|---|---|---|---|
| **A1** | Axiome strict de O^e | Vrai par définition du domaine, 0 exception | 4 résultats exclusifs ; `Diplome` a une activité (0 exception sur 6 570) ; scores dans [0, 100] |
| **A2** | Contrainte `contraint`, en monde clos, avec `violations` | Règle de gestion, avec des exceptions | Activité après désinscription : 456 inscriptions ; remises après désinscription : 160 ; `Withdrawn` sans désinscription : 3, désinscrit non `Withdrawn` : 9 |
| **A3** | Rien : à apprendre | Régularité statistique | Un diplômé a réussi ses devoirs : 692 exceptions sur 6 570 ; a réussi son examen : 41 |

Le niveau A2 a un effet direct : les proportions de lignes refusées alimentent `refusedRatio`, donc `invalidated`, qui n'a jamais été exercé sur données réelles.

**Une correction à ma propre analyse.** J'avais proposé des disjonctions incluant `PreditARisque`. C'est une erreur de domaine : un étudiant prédit à risque peut
obtenir son diplôme. Une prédiction n'est pas un fait, et cette disjonction ne doit pas entrer dans O^e. Le scénario S4 d'E3 l'utilise comme révision artificielle : à revoir.

## 3. Contraintes techniques vérifiées

- Fragment F_K : pas de `DisjointObjectProperties`, propriétés asymétriques ou irréflexives, assertions négatives, ni règles.
- `OwlToKnowledge` traite `SubClassOf`, `DisjointUnion`, `HasKey`, les chaînes de propriétés, domaines et portées.
- Le coût de (V2) sur l'ABox est à mesurer : une centaine d'axiomes de plus peut ralentir, surtout avec des `DisjointUnion` et des existentielles.
- Le temps n'est pas dans le modèle : tout état qui change pendant une présentation doit se comprendre **dans la fenêtre courante**, comme l'ABox d'E3.

## 4. Projet d'axiomes, par module

Environ 75 à 90 axiomes, contre 11 aujourd'hui. Les 11 actuels, β1 à β3 compris, sont conservés : E1 les cite.

**Décision de l'auteur du 05/11/2026 : `Etudiant` désigne une inscription**, c'est-à-dire un étudiant inscrit à une présentation d'un module. L'annexe C doit l'écrire explicitement.

- Les résultats portent sur une inscription : une même personne peut échouer puis réussir, ce qui serait incohérent avec des résultats disjoints posés sur une `Personne`.
- Le parcours est très partiellement observable : sur 2013, 202 étudiants ont plusieurs inscriptions, pour 1 907 reprises.
- `Reprise` est alimenté par μ à partir de `num_of_prev_attempts > 0`, sans relier deux inscriptions entre elles.
- Limite assumée : pas d'axiome de parcours, et les connaissances apprises ne se généralisent pas à des trajectoires. Une `Personne` séparée reste une perspective.

```
# Module 1 : cycle de vie de l'inscription (A1)
DisjointUnion(:Issue :Diplome :Echec :EnAbandon)
SubClassOf(:Distinction :Diplome)
SubClassOf(:Etudiant ObjectAllValuesFrom(:aIssue :Issue))
FunctionalObjectProperty(:aIssue)
DisjointClasses(:EnCours :Terminee)
SubClassOf(:Diplome :Terminee)
SubClassOf(:Echec :Terminee)
SubClassOf(:Reprise :Etudiant)

# Module 2 : évaluations (A1)
DisjointUnion(:Evaluation :Devoir :Examen)
DisjointUnion(:Devoir :DevoirTuteur :DevoirAuto)          # TMA, CMA
DisjointClasses(:EvaluationReussie :EvaluationEchouee)
SubClassOf(:EvaluationReussie :Evaluation)
SubClassOf(:EvaluationReportee :Evaluation)               # is_banked
FunctionalDataProperty(:note)
ObjectPropertyDomain(:aPasse :Etudiant)
ObjectPropertyRange(:aPasse :Evaluation)

# Module 3 : activité (A1 ; seuils portés par μ)
DisjointUnion(:Activite :Consultation :Interaction :Collaboration :AutoEvaluation)
SubClassOf(:ActiviteReguliere :Activite)
DisjointClasses(:EtudiantActif :EtudiantInactif)          # EtudiantInactif est matérialisé par μ
EquivalentClasses(:Decrocheur ObjectIntersectionOf(:EnCours :EtudiantInactif))
SubClassOf(:Decrocheur :EtudiantASuivre)
SubClassOf(:Diplome ObjectSomeValuesFrom(:aActivite :Activite))   # 0 exception sur 2013

# Module 4 : profil et cursus
SubClassOf(:ChargeElevee :Etudiant)
SubClassOf(:Module ObjectExactCardinality(1 :releveDe :Programme))
HasKey(:Presentation () (:codeModule :codePresentation))
SubPropertyChainOf(ObjectPropertyChain(:suit :releveDe) :inscritAuProgramme)

# Module 5 : concepts de prédiction, épistémiques
SubClassOf(:PreditARisque :Etudiant)                      # pas de disjonction avec un état réel
```

Regroupement proposé des 19 types d'activité observés :

| Concept | `activity_type` |
|---|---|
| Consultation | resource, url, oucontent, subpage, page, homepage, glossary, folder, dualpane, sharedsubpage |
| Interaction | dataplus, repeatactivity, questionnaire |
| Collaboration | forumng, ouwiki, oucollaborate, ouelluminate |
| AutoEvaluation | quiz, externalquiz |

Ce regroupement relève du jugement de domaine : c'est à l'auteur de le valider.

**Correspondances variables → concepts (17 variables de s6, X1)** :

| Variables | Concept |
|---|---|
| clicsCoupure, clicsFenetre, clicsS1, clicsS2, clicsS3 | `NiveauActivite` |
| joursActifsCoupure, joursActifsFenetre | `ActiviteReguliere` |
| remisesCoupure, remisesFenetre, premierTMA | `Devoir` |
| echecsCoupure, echecsFenetre | `EvaluationEchouee` |
| scoreMoyenCoupure | `note` |
| tentatives | `Reprise` |
| credits | `ChargeElevee` |
| handicap | profil, sans concept du domaine |
| fenetre | temps, hors de l'ontologie |

**Contraintes A2** : pas d'activité ni de remise après désinscription ; `Withdrawn` si et seulement si désinscrit ; poids des devoirs à 100 ; score présent pour une remise (84 absents).

## 5. Ce que chaque axiome devrait permettre (à vérifier, pas un résultat)

| Mécanisme | Source espérée |
|---|---|
| `acquiredConflict` | Deux règles de même antécédent vers `Diplome` et `EnAbandon`, désormais disjoints |
| Conflit de domaine varié | Règles de s1 et s4 contre les partitions, au lieu du seul conflit de s2 |
| `dataConflict` | Prédictions ou règles contre états déjà connus |
| `invalidated` | Contraintes A2 et lignes refusées |
| Q6a et K-qualité | `Decrocheur ⊑ EtudiantASuivre` ajoute des instances au concept cible |
| Explications | 15 des 17 variables reliées à un concept |

Risque de la ligne `Decrocheur` : elle améliore le F1 par un choix de modélisation, et non par la réinjection. Pour K-qualité, la comparaison reste C2 contre C0 sous **la même** ontologie.

## 6. Répercussions à prévoir

- **E1** : recontrôler O1 à O5, l'alignement, la conservativité ; le conflit β reste.
- **S4** : à redéfinir, car `ActiviteReguliere` entre dans O^e, et la révision actuelle ajoute une disjonction écartée ci-dessus.
- **Capteur** : nouveaux concepts cibles, séries à revoir.
- **Seuils de μ** (`EtudiantInactif`, `ChargeElevee`, `ActiviteReguliere`) : fixés sur 2013.
- **Annexe C** : cette ontologie, une fois validée, est celle de la thèse.
