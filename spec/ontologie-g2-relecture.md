# Ontologie de la génération 2 : relecture avant gel

Relecture du 05/11/2026. **L'auteur a retenu tous les avis et la proposition C5-9** : `spec/ontologie-g2.ofn` est gelée (`spec/ontologie-g2.sha256`), sans `FunctionalObjectProperty(suit)`. `spec/ontologie-cas-etude.ofn` reste inchangée. L'ABox ne porte pas d'individu de famille d'activité (décision du 06/11/2026, D5-9) : le tableau ci-dessous décrit la version d'avant ce retrait.
Mesures : `results/G2/G2.2-ontologie.json`, produit par `G2OntologyCheck`, sur les cycles 1 à 8 (2013) seulement, rejoué sur l'ontologie gelée. Le tableau ci-dessous donne le contrôle avant gel, à un axiome près.

## 1. Résultat du contrôle

| Contrôle | Résultat |
|---|---|
| Taille de la TBox | **49 axiomes logiques** (38 ajouts aux 11 d'E1), 35 concepts. Mon estimation de 75 à 90 était fausse |
| Fragment F_K | Tout est accepté par `OwlToKnowledge` |
| Aller-retour | 14 axiomes changent d'écriture, sans perte. 3 `DisjointUnion` restent non vérifiables par les raisonneurs ; leur décomposition, elle, est impliquée |
| O^e seule | Cohérente, aucun concept insatisfiable, aucun désaccord entre HermiT et Openllet |
| E1.7 | Degrés inchangés (15 compatibles, 2 alignés, 1 conflit) : α5 rend toujours `ProgrammeBidisciplinaire` insatisfiable |
| O^e ∪ ABox, 8 cycles | Cohérentes, aucun désaccord |
| Faits injectés | 20 cas sur 20 conformes à l'attendu. 17 faits contraires sont bien détectés, et les 2 témoins restent cohérents, dont `PreditARisque + Diplome`. Le dernier cas est signalé à la section 3 |
| Taille de l'ABox | 811 032 assertions contre 328 715 sur les 8 cycles, soit × 2,5 |
| Temps de cohérence | 6,7 à 7,1 s sous E3 contre 17 à 81 s sur trois passages. **Mesure instable**, à refaire au pilote sur machine au repos |

Le coût est le point à surveiller : (V2) domine déjà la réinjection. La majorité de la croissance vient d'une part des familles d'activité, d'autre part des types d'évaluation. Si le pilote montre un coût excessif, je retirerais d'abord les individus par famille d'activité.

## 2. Axiomes à valider

Les 11 axiomes d'E1 sont conservés tels quels. Pour chacun des modules, gardez ou retirez :

| Module | Axiomes | Sens | Justification | Avis |
|---|---|---|---|---|
| 0. Catégories | `DisjointClasses(Etudiant Activite Evaluation Module Programme Domaine)` | Six catégories exclusives | Vrai par définition | Gardé |
| 0 | Domaines et portées de `aActivite`, `aPasse`, `releveDe`, `rattacheA`, `suit` (10 axiomes) | Typage des relations | Vrai par définition | Gardé |
| 0 | `FunctionalObjectProperty(suit)` | Une inscription, un module | Vrai, mais **sans effet** (section 3) | Retiré |
| 0 | `suit ∘ releveDe ⊑ inscritAuProgramme` | Programme d'une inscription | Relie l'étudiant à la dimension Module | Gardé |
| 1. Vie de l'inscription | `EnCours`, `Terminee ⊑ Etudiant` ; `EnCours` et `Terminee` disjoints | État dans la fenêtre | Exclusifs par μ | Gardé |
| 1 | `DisjointUnion(Terminee Diplome Echec EnAbandon)` | Trois issues exclusives et exhaustives | `final_result` | Gardé |
| 1 | `Distinction ⊑ Diplome` ; `Reprise ⊑ Etudiant` | Mention ; reprise | OULAD, décision d'identité | Gardé |
| 2. Évaluations | `DisjointUnion(Evaluation Devoir Examen)` ; `DisjointUnion(Devoir DevoirTuteur DevoirAuto)` | Exam, TMA, CMA | `assessment_type`, aucun autre type | Gardé |
| 2 | `EvaluationReussie ⊑ Evaluation`, disjointe de `EvaluationEchouee` | Score ≥ 40 ou < 40 | Seuil d'OULAD ; un score absent ne donne ni l'un ni l'autre | Gardé |
| 2 | `EvaluationReportee ⊑ Evaluation` | `is_banked` | OULAD | Gardé |
| 3. Activité | 4 familles ⊑ `Activite`, disjointes | Regroupement ci-dessous | **Votre jugement de domaine** | Retenu |
| 3 | `ActiviteReguliere ⊑ Activite` | ≥ 8 jours actifs dans la fenêtre | Seuil d'E3 (D3-4) | Gardé |
| 3 | `EtudiantInactif ⊑ Etudiant`, disjoint de `EtudiantActif` | Aucun clic dans la fenêtre | Matérialisé par μ | Gardé |
| 3 | `Decrocheur ≡ EnCours ⊓ EtudiantInactif` | Encore inscrit, inactif | Définition proposée | Gardé |
| 3 | `Decrocheur ⊑ EtudiantASuivre` | Un décrocheur est à suivre | Augmente Q6a par un choix de modélisation : C2 et C0 se comparent sous la même ontologie | Retenu |
| 4. Profil | `ChargeElevee ⊑ Etudiant` | Plus de 60 crédits | 38 % des inscriptions de 2013 ; 60 est la valeur la plus fréquente, et correspond à un mi-temps annuel | Retenu |
| 5. Prédiction | `PreditARisque`, `PreditReussite ⊑ Etudiant`, disjoints | Deux prédictions exclusives | Une prédiction n'est pas un fait, mais deux prédictions peuvent se contredire | Gardé |

**Familles d'activité** (les 19 types observés) :

| Famille | `activity_type` |
|---|---|
| Consultation | resource, url, oucontent, subpage, page, homepage, glossary, folder, dualpane, sharedsubpage |
| Interaction | dataplus, repeatactivity, questionnaire |
| Collaboration | forumng, ouwiki, oucollaborate, ouelluminate |
| AutoEvaluation | quiz, externalquiz |

## 3. Écarts au projet de `docs/socle-commun-ontologie.md`

| Élément du projet | Sort | Raison |
|---|---|---|
| `Diplome ⊑ ∃aActivite.Activite` | **Retiré**, devient une contrainte A2 | Il n'a aucune exception sur toute une présentation, mais l'ABox est par fenêtre. Un diplômé sans clic dans la dernière fenêtre serait à la fois inféré actif et déclaré `EtudiantInactif` : l'ABox deviendrait incohérente |
| `DisjointUnion(Activite ...)` | Sans clause d'exhaustivité | L'activité générique de chaque inscription, gardée pour E3, n'appartient à aucune famille |
| `aIssue`, `Issue` | Remplacés par `Terminee` | L'issue est un état de l'inscription, pas un objet |
| `Module ⊑ =1 releveDe.Programme` | Retiré | Il doublerait ce que la règle O3 produit depuis la hiérarchie stricte |
| `HasKey(Presentation ...)` | Retiré | Aucune présentation dans l'ABox : l'axiome ne porterait sur rien |
| `FunctionalDataProperty(note)` | Retiré | `note` n'est pas dans l'ABox, et son échelle 0–20 diffère d'OULAD |
| `FunctionalObjectProperty(suit)` | Retiré | OWL n'a pas de nom unique : deux modules seraient fusionnés sans incohérence, comme le montre le cas injecté |

**Ajouts** : catégories exclusives et domaines, parce qu'ils attrapent des erreurs de typage ; `PreditReussite`.

## 4. Contraintes de chargement (A2)

Comptes sur 2013 (`results/E4/ontologie-candidats.json`). Le calcul fenêtre par fenêtre, qui alimentera `violations`, vient à l'étape 4.

| Contrainte | Violations sur 2013 |
|---|---|
| Pas d'activité après la désinscription | 456 inscriptions |
| Pas de remise après la désinscription | 160 remises |
| `Withdrawn` ⇒ désinscrit | 3 |
| Désinscrit ⇒ `Withdrawn` | 9 |
| Score présent pour une remise | 84 absents |
| Poids des devoirs à 100 | 1 présentation sur 9 à 0 |
| Un diplômé a au moins une activité sur la présentation | 0 sur 6 570 |

## 5. Un problème de spécification (C5-9, retenue)

**Constat.** D'après la définition 5.5, tout échec de (V2) rejette le candidat. Or (V2) porte sur O^act : un candidat qui ne contredit les données qu'à cause d'un objet déjà confirmé est donc rejeté comme un conflit avec les données, au lieu d'être mis en quarantaine.

**Exemple.** Une règle confirmée `A ⊑ PreditARisque` et un candidat `B ⊑ PreditReussite` : tout individu de A ⊓ B rend l'ABox incohérente. Le conflit oppose deux connaissances apprises, mais le candidat part en `dataConflict`. La section 5.2.3 veut précisément l'inverse, et `acquiredConflict` resterait presque inatteignable : c'est une cause possible du 0 observé, que je n'ai pas mesurée.

**Proposition.** Ajouter (V2e) : O^e ∪ c ∪ A_{D_t} cohérente.

- rejet si non (V1e), ou non (V2e), ou q < θ_rej ;
- quarantaine avec motif `acquiredConflict` si (V2e) est vrai et (V2) faux ;
- confirmation inchangée : elle exige toujours (V1) et (V2), donc la proposition 5.2 reste vraie.

Coût : un test de plus, seulement quand (V2) échoue. Effet sur la proposition 5.1 : aucun, les tests ne dépendent pas de θ.

**Une conséquence pour l'étape 4.** Une règle apprise qui conclut sur un état réel, par exemple `X ⊑ EnAbandon`, sera presque toujours rejetée par (V2) : la moindre exception la contredit, et l'état est celui de la fenêtre courante. Les règles prédictives de s1 doivent donc conclure sur `PreditARisque` ou `PreditReussite`.

## 6. Autres répercussions

- **S4** : `ActiviteReguliere` entre dans O^e, et sa révision reposait sur une disjonction écartée. Le scénario est à redéfinir à l'étape 4.
- **S5** : un second résultat contradictoire sur une même évaluation rendrait l'ABox du capteur incohérente, avec `EvaluationReussie` disjointe de `EvaluationEchouee`. S5 n'est pas dans le plan de la génération 2 ; à reprendre si cela change.
- **Capteur** : les concepts cibles sont à revoir à l'étape 4.
