# Plan d'expérimentation E2 — réinjection contrôlée (chapitre 5)

Rédigé le 25/10/2026 à partir du kit `kit-claude-code-E2` (protocole, critères, spécification
exécutable, stratégies, charge W, correspondance OULAD) et du chapitre 5 compilé, confrontés au
dépôt d'E1 (`main`, étiquette `E1-final`). Ce plan ne remplace pas `docs/E2-protocole.md` : il
en ordonne l'exécution, relève ce que la confrontation au dépôt a déjà montré, et liste les
décisions qui reviennent à l'auteur avant le prompt 0.

## 1. Ce qu'E2 doit établir

L'hypothèse H2 a deux moitiés, qui ne se traitent pas de la même façon.

| Moitié de H2 | Statut dans le chapitre 5 | Rôle d'E2 | Sous-expériences |
|---|---|---|---|
| Sûreté : la réinjection filtrée préserve la cohérence, contrairement à la réinjection non filtrée | démontrée (prop. 5.1 à 5.6, cor. 5.4, 5.7) | **vérifier** que le prototype réalise les garanties ; exhiber le contre-exemple du lot (ex. 5.1) | E2.0, E2.1, E2.2, E2.6, E2.7 |
| Utilité : la réinjection améliore temps de réponse et qualité des réponses | aucun résultat formel (section 5.6.4) | **mesurer** contre des références C0 (sans) et C1 (non filtrée), avec critères gelés | E2.3, E2.4, E2.5, E2.8 |

Conséquence de méthode : la première moitié se juge en « 100 % des cas », comme E1 ; la
seconde appelle le protocole statistique (section 6) et un gel des critères avant exécution.

## 2. Ce que la confrontation au dépôt montre déjà

Vérifié le 25/10/2026, sans rien modifier.

| Point | Constat | Conséquence |
|---|---|---|
| Noms du CWM cités par 5.3–5.4 | Tous présents dans `models/cwm/cwm.ecore` : `Relational::View`, `Relational::SQLIndex`, `Olap::MemberSelection`, `BusinessNomenclature::Concept`/`Term`, `WarehouseProcess::WarehouseProcess`/`WarehouseActivity`, `WarehouseProcess::Events::WarehouseEvent`, `WarehouseOperation::Measurement`/`ChangeRequest`/`ActivityExecution`/`StepExecution` | Phase 0 rapide |
| `DataMining::MiningModel` (code 5.1, fig. 5.2) | S'appelle `MiningCore::MiningModel::MiningModel` dans la conversion Ecore | Écart **D2-1** pressenti (comme D-4) ; adapter le code 5.1 |
| Paquetage `Information Reporting` (tableau 5.5) | **Absent** de la conversion Ecore (seul `InformationVisualization` existe) | Écart **D2-2** pressenti : niveau « rapports » du tableau 5.5 sans métaclasse cible |
| `KnowledgeUnit.content` [1..*] → [0..*] | Modifie `models/knowledge/knowledge.ecore`, éprouvé par E1 | Relancer E1.1 et E1.3 **dans un dossier daté** (règle 8) ; ne pas toucher `results/` d'E1 |
| θ, niveau d'entrée ℓ, valeurs antérieures des traces, littéraux `TraceKind` pour Confirmer/Retirer | Sans métaclasse dans la fig. 5.2 (consignes (1) et (2) de 5.2) | Écarts pressentis ; à rapprocher de D-39 (justification dans la trace) |
| Smile, DL-Learner, Word2Vec (DL4J) | **Absents** du dépôt Maven local | Téléchargement unique avant E2 (la règle 6 n'interdit le réseau qu'à l'exécution) ; DL-Learner risque un conflit d'OWL API avec HermiT/Openllet → repli probable (D2-n). *Phase 0 : Smile 3.1.1 téléchargé ; DL-Learner introuvable sur Maven Central (D2-3).* |
| PostgreSQL | **Non installé** sur la machine | L'option « temps sur PostgreSQL » suppose une installation |
| OULAD | 2013B : 3 modules, 4 684 inscriptions ; 2013J : 6, 8 845 ; 2014B : 6, 7 804 ; 2014J : 7, 11 260. Durées 234–269 jours | Voir décision 1 : avec 4 cycles, 3 seulement ont une vérité terrain t+1 |
| Base de départ | `main` a deux commits après `E1-final` (textes du chapitre 4, pack) | Voir décision 0 |

## 3. Décisions de l'auteur avant le prompt 0

Recommandation en gras ; la justification suit.

0. **Point de départ de la branche `e2`** : le kit dit `E1-final` ; **je recommande `main`**
   (713028f), qui ne diffère d'`E1-final` que par des documents et le script du pack, et
   garde `scripts/pack_these.py`, réutilisable pour `pack-these-E2`. Les résultats d'E1 sont
   identiques sur les deux.
1. **Cycles : 4 présentations (défaut), avec une réserve.** Avec 4 cycles, l'apprentissage
   tourne aux cycles 1 à 3 et l'évaluation porte sur 2 à 4 ; avec r = 2, rien n'est confirmé
   avant le cycle 2, donc l'effet de la réinjection n'est mesurable que sur 2 évaluations
   (cycles 3 et 4). Les 8 demi-présentations donnent plus de points, mais **la vérité terrain
   d'une première moitié est le `final_result` des mêmes inscriptions que la seconde
   moitié** : c'est une fuite d'information du futur (règle 11) si la seconde moitié sert
   d'évaluation. Si 8 cycles sont retenus, il faut évaluer la moitié t sur la présentation
   suivante, pas sur la moitié suivante. Je recommande 4 cycles, et de compenser par le
   nombre de graines et par E2.8.
2. **θ0 = (0,5 ; 0,85 ; 2 ; 3 ; ∅)**, celui de la section 5.6 : c'est le seul qui permette de
   confronter E2.6 au texte. La règle 10 interdit de le régler ensuite.
3. **Prédictions s6 : r = 1 pour la famille « assertions »** (paramètre par famille). C'est la
   lecture que la section 5.6.3 suggère sans la trancher ; s6 limitée au niveau structure
   priverait E2.5 (C2e) de son objet. À consigner comme écart D2-n (θ devient par famille
   pour r seulement).
4. **Mesures de temps : H2 pour les verdicts, et PostgreSQL seulement si l'auteur accepte
   l'installation.** Point important : l'optimiseur de H2 n'exploite pas de statistiques
   multicolonnes ; la famille W2 (corrélations fournies par s3) a donc peu de chances de
   montrer un gain sur H2 — K-temps risque d'échouer pour une raison d'outil. PostgreSQL
   (`CREATE STATISTICS`) exercerait réellement le mécanisme. Si H2 seul est retenu, l'écrire
   dans les critères avant exécution, pour qu'un K-temps négatif ne soit pas lu comme un
   échec de la réinjection.
5. **s4 et s5 : accepter les replis** (apprenant par raffinement restreint, n-grammes TF-IDF).
   DL-Learner apporte une dépendance lourde et probablement conflictuelle ; le repli suffit
   à produire `ÉtudiantEnDifficulté`, qui est ce que l'illustration exige.
6. **Budget : 10 graines**, et une durée maximale de campagne fixée **après** un essai
   pilote (étape P), pas avant : le coût de (V1), qui teste tous les concepts nommés, n'est pas
   connu (consigne (7) de 5.2).

## 4. Déroulé

Chaque étape correspond à un prompt du kit et se termine par un résumé, des résultats dans
`results/E2/` et les écarts éventuels. Les arrêts marqués ■ attendent une validation de
l'auteur.

| Étape | Prompt | Contenu | Sortie principale | Critère |
|---|---|---|---|---|
| 0 | 0 | Branche `e2`, `CLAUDE-E2.md` ajouté à `CLAUDE.md`, copie du kit ; inventaire des noms (§ 2) ; reconstruction d'un lanceur d'E1 ; installation et test hors ligne de Smile, TANE, replis s4/s5 | `inventaire-cwm-ch5.md`, `phase0-outillage-E2.json`, D2-1, D2-2… | dépôt sain, outils fonctionnels hors ligne |
| 1 | 1 | E2.0 : `Learning.ecore`, `Reinjection.ecore`, `content` [0..*] ; E2.1 : S1–S4, mutations, non-régression des modèles d'E1, codes 5.1–5.4 ; relance datée d'E1.1 et E1.3 | `E2.0-metamodele.json`, `E2.1-conservativite.json` | tableau « vérifications » de `E2-criteres.md` |
| 2 | 2 | Module `reinjection` (ontologie active, V1e/V1/V2/V3 avec justifications et double raisonneur, P_θ, Confirmer/Retirer/Remplacer, algorithme 1, actions, distributeur) ; E2.2 : P-mono, P-coh, P-lot, P-prim, P-rev, P-reec, P-porte, N ≥ 500 par propriété | `E2.2-proprietes.json` | 100 % ; P-lot : échecs > 0 en lot, 0 en séquentiel |
| 3 | 3 | Stratégies s1–s6 (candidats seulement), charge W (20–30 requêtes, 5 familles, empreintes de réponses) ; E2.3 : candidats, coûts, indépendance, séparation des prédictions | `E2.3-strategies.json`, `W/*.sql`, `config/strategies.yaml` | ■ **validation de W et des paramètres** |
| P | — | **Essai pilote** (ajouté à ce plan) : C0 et C2, 2 graines, 4 cycles ; mesure de la durée d'un cycle, du coût de (V1), de la variance des temps de W | `E2.P-pilote.json` (non utilisé pour les verdicts) | sert à fixer N et le budget |
| 4 | 4 | Gel de `E2-criteres.md` (θ0, cycles, N, jour de troncature, tolérances, commits de W et des stratégies, protocole statistique § 6) ; commit seul | commit « E2 : critères fixés avant exécution » | ■ **gel** |
| 5 | 5 | E2.4 (C0, C1, C2 × 10 graines × cycles) puis E2.5 (C2a–C2e), arbre propre | `E2.4-principale.json`, `E2.5-ablations.json` | verdict sur H2 selon les critères gelés |
| 6 | 6 | E2.6 (déroulé réel de la section 5.6, remplace le tableau 5.8), E2.7 (complétude des traces), E2.8 (grille θ, 18 points) | `E2.6-illustration.json`, `E2.7-traces.json`, `E2.8-sensibilite.json` | E2.6 : rejet de k_a avec {k_a, β1, β2, β3} ; E2.7 : 100 % |
| 7 | 7 | Rapport, macros `\Rinj…`, section du chapitre 8 (étiquettes, jamais de numéros en dur), `pack-these-E2`, étiquette `E2-final` | pack et manifeste | campagne finale sur un seul commit |

L'essai pilote P ne figure pas dans le kit. Je l'ajoute parce que deux paramètres à geler
— N exécutions par requête et budget — dépendent de mesures qu'on n'a pas encore ; les
fixer avant tout essai obligerait soit à deviner, soit à modifier les critères après coup.
Le pilote n'entre dans aucun verdict, et ses résultats sont archivés séparément.

## 5. Ordre des risques

| Risque | Probabilité | Effet | Parade |
|---|---|---|---|
| Coût de (V1) : satisfiabilité de tous les concepts nommés à chaque candidat, × conditions × graines × cycles × ablations × grille | élevée | campagne de plusieurs jours | mesurer au pilote ; restreindre (V1) à la signature du candidat et à ses sous-concepts **si** l'auteur l'accepte (consigne (7)), consigné avant gel |
| K-contraste : C1 ne produit aucune incohérence sur OULAD | moyenne | moitié « contrairement à… » de H2 non confirmée | prévu par les critères ; l'ontologie β1–β3 garantit au moins le conflit k_a ; ne pas « fabriquer » de conflit après coup |
| K-temps nul sur H2 (pas de statistiques multicolonnes) | élevée sur H2 | utilité non démontrée pour une raison d'outil | décision 4 ; écrire l'attendu avant gel |
| Peu de points d'évaluation (4 cycles, r = 2) | certaine | tests appariés de faible puissance | apparier sur les requêtes et les inscriptions, pas sur les cycles (§ 6) ; E2.8 |
| Autoconfirmation : l'entrepôt réapprend ses contraintes (5.6.3) | certaine pour s2 | fausses confirmations | règle d'indépendance étendue aux contraintes de chargement, provenance par exécution ; C2c la mesure |
| DL-Learner / DL4J inutilisables hors ligne ou en conflit | élevée | s4/s5 en repli | replis prévus (décision 5) |
| Un changement du code commun modifie un résultat d'E1 | moyenne (`content` [0..*]) | traçabilité d'E1 | relances datées, écart D2-n, `E1-final` intact |
| Désaccords HermiT / Openllet | connue (D-45, D-46) | verdicts P-coh | comptés à part et rejoués, comme E1.9 |

## 6. Protocole statistique (à geler à l'étape 4)

Il s'applique à la moitié « utilité » ; la moitié « sûreté » se juge sur 100 % des cas.

- **Sources d'aléa** : forêts aléatoires (s6), échantillonnages (s3, validation croisée). Les
  autres stratégies sont déterministes : une graine ne change pas leur sortie, ce qui sera
  vérifié et rapporté (variance nulle attendue).
- **Unités d'analyse** :
  - K-temps : la **requête** de W (20–30 unités), appariée C2/C0, statistique = rapport des
    médianes de temps ; Wilcoxon signé sur les log-rapports. Les graines et les N
    exécutions servent à estimer la médiane de chaque requête, pas à multiplier les unités.
  - K-qualité : la **graine** (10 unités) pour la différence de F1 C2 − C0 au dernier cycle
    évalué ; intervalle bootstrap à 95 % par rééchantillonnage des **inscriptions** du cycle
    t+1 (stratifié par module), percentile, 10 000 tirages, graine fixée.
  - K-rejets, K-réponses, K-coh : comptes exacts, sans test.
- **N exécutions par requête** : fixé au pilote pour que la demi-largeur de l'intervalle de
  confiance de la médiane (statistiques d'ordre) soit ≤ 10 % de la médiane pour au moins
  90 % des requêtes ; défaut 10 après 1 échauffement si le pilote le permet.
- **Famille de Holm** : les comparaisons de E2.4 qui portent un seuil, soit K-temps et
  K-qualité, aux cycles évalués (au plus 2 × 3 = 6 tests) ; α = 0,05. Les ablations et la
  grille θ sont **descriptives** : pas de test, pas de correction.
- **Taille d'effet** rapportée à côté de toute valeur p (rapport médian des temps, différence
  de F1 avec son intervalle).
- Ce cadre peut être généralisé à E3 dans `docs/protocole-statistique.md` (comparaisons de
  plusieurs méthodes sur plusieurs jeux : Friedman puis tests post hoc, Holm).

## 7. Écarts

Consignés après la phase 0 (`DEVIATIONS-E2.md`) :
- **D2-1** noms qualifiés de la conversion Ecore : `MiningCore::MiningModel::MiningModel`,
  `WarehouseProcess::Events::WarehouseEvent` ;
- **D2-2** paquetage « Information Reporting » absent (vraisemblablement Information
  Visualization) ;
- **D2-3** s4 : DL-Learner introuvable sur Maven Central, apprenant restreint ;
- **D2-4** s5 : pas de plongements hors ligne, n-grammes TF-IDF ;
- **D2-5** r par famille, r = 1 pour les prédictions.

Encore pressentis, à consigner quand l'étape concernée les rencontre :
- `content` [0..*] : relance datée d'E1.1 et E1.3 ; modèles d'E1 qui violent le code 5.1
  (prompt 1) ;
- θ et ℓ sans emplacement dans la fig. 5.2 (consigne (1) de 5.2, prompt 1) ;
- valeurs antérieures et littéraux `TraceKind` pour Confirmer / Retirer : `TransformationTrace`
  n'a que `timestamp`, `operation`, `inputs`, `outputs`, `produced`, et `TraceKind` aucun
  littéral pour ces opérations (consigne (2) de 5.2 ; même question que D-39 ; prompts 1–2).

## 8. Décisions de l'auteur (25/10/2026)

Toutes les recommandations de la section 3 sont acceptées : branche `e2` depuis `main`,
4 cycles, θ0 de la section 5.6, r = 1 pour les prédictions (D2-5), H2 seul pour les temps,
replis de s4 et s5 (D2-3, D2-4), 10 graines, budget fixé après le pilote ; téléchargement
unique des dépendances accepté.

## 9. Résultats de la phase 0 (prompt 0)

Sorties : `results/E2/inventaire-cwm-ch5.{md,json}`, `results/E2/phase0-outillage-E2.json`
(lanceur `E2Phase0`), `results/E2/phase0-reconstruction-E1.json`
(`scripts/e2_phase0_reconstruction.py`).

- **Inventaire** : 14 des 16 noms de classes cités par les sections 5.3–5.4 sont trouvés
  tels quels, 2 sous un autre nom qualifié (D2-1) ; 6 paquetages sur 8, `DataMining`
  (D2-1) et `InformationReporting` (D2-2) manquent. Côté couche Knowledge, tout ce que
  supposent les codes 5.1 à 5.4 existe ; `KnowledgeUnit.content` est bien [1..*] (à passer à
  [0..*] au prompt 1) et `Provenance.strategy` est typée `ModelElement` [0..1].
- **Reconstruction d'E1-final** : extraite dans un worktree temporaire, l'étiquette se
  construit (`mvn -o verify`, tests compris) et le lanceur E1.1 redonne un résultat identique
  au résultat versionné hors métadonnées. Les CSV d'OULAD, ignorés par Git, doivent être
  fournis à l'extraction ; le script les copie après contrôle de `SHA256SUMS`.
- **Outillage hors ligne** : Smile 3.1.1 (FP-growth, forêt aléatoire à graines fixées)
  fonctionne sur OULAD sans bibliothèque native ; TANE (module `strategies`) est conforme
  à une recherche exhaustive sur 300 tables aléatoires et 3 seuils. DL-Learner et
  Deeplearning4j sont absents : replis (D2-3, D2-4).
- **Licence** : Smile 3.x est sous GPL-3.0. Sans conséquence pour l'expérience ; à
  mentionner au chapitre 7 si le prototype est diffusé.

Deux observations pour la stratégie s2 (prompt 3), tirées des essais de TANE :
- sur `courses` (22 lignes), TANE trouve la dépendance exacte
  `module_presentation_length → code_presentation`, pure coïncidence sur un petit
  échantillon : c'est exactement le cas que le seuil de stabilité r et la qualité doivent
  arrêter ;
- sur un extrait filtré (une seule présentation), la colonne de filtre devient constante et
  donne `∅ → code_presentation` : s2 doit écarter les colonnes constantes et celles du filtre
  de chargement, en plus des dépendances impliquées par une clé (section 5.6.3).

## 10. Résultats du prompt 1 (E2.0, E2.1)

Résultats sur le commit `d32823e`, arbre propre : `results/E2/E2.0-metamodele.json`,
`E2.1-conservativite.json`, `E2.1-mutations.csv`, `E2.1-invariants.{json,csv}`,
`E2.1-invariants-corriges.ocl`, `relances-E1/2026-10-27/`.

- **E2.0 — conforme.** 7 métaclasses ajoutées (Learning : MLModel, abstraite, et ses trois
  spécialisations, StatisticalDescriptor ; Reinjection : ReinjectionDecision, ReinjectionAction),
  10 énumérations, aucune opération ; `KnowledgeUnit.content` passe de [1..*] à [0..*] (D2-6).
  Multiplicités non indiquées par la figure 5.2 : D2-8.
- **E2.1, conservativité — conforme.** S1–S4 satisfaites relativement au CWM 1.1 pour l'ensemble
  Knowledge + Learning + Reinjection (57 métaclasses, 15 énumérations) et les invariants des codes
  4.1–4.7 et 5.1–5.4 ; 10 mutations sur 10 détectées (les 6 d'E1.1 et une par condition sur les
  références du chapitre 5), 4 témoins sur 4 acceptés. Relativement à la couche Knowledge d'E1-final,
  une seule différence (la multiplicité de `content`) et deux invariants de contexte Knowledge, comme
  l'annonce la section 5.4.6.
- **E2.1, non-régression.** 79 modèles d'E1 relus : aucune nouvelle erreur ; aucun ne contient de
  provenance, donc aucune violation possible du code 5.1. 25 modèles d'E1.4 portaient une erreur avec
  le métamodèle d'E1 (unité explicite vide), qui disparaît avec [0..*] (D2-10).
- **E2.1, invariants — conforme après correction.** 6 invariants (4 analysables tels qu'écrits ;
  D2-1 et D2-9 pour les deux autres), 25 cas : 24 conformes à l'attendu du chapitre sur la version
  adaptée, 25 sur la version corrigée (D2-7 : justification exigée aussi pour `acquiredConflict`).
  Le cas limite de deux décisions au même cycle confirme la consigne (4) (D2-11, à trancher au
  prompt 2).
- **Relance datée d'E1 (règle 8).** E1.1, E1.3 et E1.8 identiques à `E1-final` hors métadonnées ;
  E1.2 ne diffère que par une durée. La relance d'E1.8 a révélé que la lecture stricte de l'outil
  hérité tentait un accès réseau (D2-12, corrigé).

## 11. Résultats du prompt 2 (module reinjection, E2.2)

Résultats sur le commit `18bcd6f`, arbre propre : `results/E2/E2.2-proprietes.{json,csv}`, E2.1 relancée
(invariant d'unicité D2-11 : 7 invariants, 28 cas, conformes après correction), relance datée d'E1
`results/E2/relances-E1/2026-10-27-b/`.

- **E2.2 — toutes les propriétés conformes**, graine maîtresse 20261027, aucun désaccord HermiT / Openllet :
  - P-mono (prop. 5.1) : 1 000 cas sur 1 000 ;
  - P-coh (prop. 5.2) : 500 scénarios de 6 cycles sur 500 (8 928 objets, 1 221 confirmations, 43 retraits) ;
  - P-lot (exemple 5.1) : la confirmation par lot échoue dans 117 des 350 scénarios à paire conflictuelle, la
    variante séquentielle jamais ;
  - P-prim (prop. 5.3) : 500 sur 500 (O^e inchangée, aucune erreur EMF, codes 5.1–5.4 et D2-11 satisfaits) ;
  - P-rev (prop. 5.5) : 500 sur 500, traces complètes ; hors hypothèses, contre-exemple observé dans 100 cas
    sur 100 ;
  - P-reec (prop. 5.6) : 530 états acceptés sur 530 avec des réponses égales ; sans la structure, 970 états
    sur 1 500 où les réponses diffèrent ;
  - P-porte : aucune écriture dans le code des stratégies (contrôle dynamique reporté à E2.3).
- **Relance datée d'E1** après la modification d'`OwlToKnowledge` : E1.4, E1.5, E1.7, E1.9 identiques hors
  métadonnées, à trois exceptions près, toutes attendues : durées (E1.5, E1.7, E1.9), ordre des lignes d'un CSV
  d'E1.4, et caractère intermittent de D-45 (absent de cette exécution d'E1.9 ; rejeu HermiT après aller-retour
  8 sur 10 au lieu de 6).
- Couverture non exercée par E2.2 : K6 (pas de dimension OLAP dans les schémas aléatoires) ; contrôle dynamique
  de P-porte (E2.3).

## 12. Suite : prompt 3

Stratégies s1 à s6 et charge W (E2.3), puis validation par l'auteur du SQL de W et des paramètres des stratégies.

## 13. Résultats du prompt 5 (E2.4, E2.5)

Campagne `scripts/campagne-E2-4-5.sh` sur le commit `b35d0c3`, arbre propre, du 29/10/2026 01:32 au 31/10/2026 02:54
(plan de mesure D2-21) ; sorties `results/E2/E2.4/`, `results/E2/E2.5/`, `results/E2/E2.4-principale.{json,csv}`,
`results/E2/E2.5-ablations.{json,csv}` (commit `830431e`) ; lecture de K-temps `results/E2/E2.4-dispersion-temps.{json,csv}`
(`scripts/e2_dispersion_temps.py`).

- **E2.4 — verdict calculé sur H2 : « confirmée »**, avec la réserve D2-22 :
  - K-coh satisfait : O^act cohérente, aucun nouveau concept insatisfiable pour C2 (10 graines × 4 cycles) ;
  - K-contraste satisfait : sous C1, `ProgrammeBidisciplinaire` devient insatisfiable à chaque cycle et à chaque graine
    (40 cas) ; C2 rejette la dépendance programme → domaine (`domainConflict`) ;
  - K-rejets satisfait : 0 rejet à tort pour C2 (et pour C1) ;
  - K-réponses satisfait : 36 couples (requête, état) touchés seulement par des actions opérationnelles, aucune
    différence ; 624 non touchés ;
  - K-temps satisfait au cycle évalué 4 (rapport médian 0,988, p Holm 0,023), non au cycle 3 (1,000, p Holm 1) ;
  - K-qualité non satisfait : F1 identique sous C0 et C2 (0,2355 au cycle 4), Δ = 0, attendu signalé avant exécution ;
  - garde de non-dégradation respectée ; coût de C2 (I6) : environ 103 s de réinjection par run, dont 82 s de
    raisonneur (166 appels).
- **Réserve D2-22** : aucune structure SQL appliquée (I2 = 0 sur 240 passages), C0 et C2 interrogent la même base ;
  entre répliques de C0, le rapport médian varie de 0,889 à 1,051. L'utilité opérationnelle de H2 n'est pas démontrée
  sur OULAD ; la sûreté l'est.
- **E2.5 (descriptif)** : aucune ablation ne produit d'incohérence, de nouveau concept insatisfiable, de rejet à tort ni
  de différence de réponse avec C0. C2a (r = 1) : 275 confirmations contre 118 ; C2b (sans V2) : identique à C2 sur ces
  données ; C2c (sans indépendance) : 0 réobservation dépendante contre 30 ; C2d : identique à C2 ; C2e (sans séparation
  des prédictions) : F1 de 0,838 contre 0,235, s6 prédisant alors directement `EtudiantASuivre`. Les temps d'E2.5 ne
  sont pas comparables à ceux d'E2.4 (D2-22).

## 14. Résultats du prompt 6 (E2.6, E2.7, E2.8)

Code au commit `ae8f955` (écarts D2-23, D2-24) ; campagne `scripts/campagne-E2-6-8.sh` sur ce commit, arbre propre,
31/10/2026 10:15 → 14:31 ; sorties `results/E2/E2.6-illustration.{json,csv}`, `E2.7-traces.{json,csv}`,
`E2.8-sensibilite.{json,csv}` et `results/E2/E2.8/runs/` (commit `d3d87b0`).

- **E2.6 — conforme.** Déroulé de la section 5.6 sur OULAD (s1–s4, θ0, 2013B et 2013J, graine 0) : k_a
  (`Programme ⊑ ≤1 rattachéÀ`, s2) rejeté au cycle 1 pour conflit avec le domaine, justification calculée exactement
  {k_a, β1, β2, β3} ; action de structure proposée avec demande de changement sur `Programme` ; au cycle 2,
  réobservation dépendante, statut inchangé. k_b (`ÉtudiantEnDifficulté`, s4) en quarantaine (q = 0,86) puis confirmé
  (q = 0,91, n = 2), classé sous `ÉtudiantÀSuivre`. Règles de s1 en quarantaine (qualité 0,66) ; trois descripteurs de
  s3 confirmés au cycle 2, chacun support d'une action de statistiques appliquée. État final : 4 confirmés,
  13 en quarantaine, 2 rejetés, 24 décisions ; O^act cohérente, `ProgrammeBidisciplinaire` satisfiable. Réversibilité :
  retirer les 4 objets confirmés au cycle 2 rend l'état canonique de la fin du cycle 1. Le tableau mesuré (24 lignes)
  remplace le tableau 5.8.
- **E2.7 — conforme.** 20 rejeux (C1, C2, 10 graines) identiques aux runs de la campagne E2.4 ; complétude des traces
  2 316 / 2 316 (histoire, justification des rejets pour conflit, support confirmé des actions appliquées, trace des
  confirmations et des retraits, descendance présente, aucun changement non tracé, invariants des codes 5.1–5.4).
- **E2.8 (descriptif).** 18 points × 10 graines : aucune incohérence, aucun concept insatisfiable, aucun rejet à tort,
  aucune structure SQL ; F1 au cycle évalué 4 identique sur toute la grille (0,2355, celui de C0). θ ne change que la
  taille : de 60 à 373 confirmations ; r = 1 confirme dès la première observation ; w = 2 fait expirer ou rétrograder ;
  à θ_acc = 0,95, aucune connaissance logique n'est confirmée (O^act = O^e). Le point θ0 redonne les 118 confirmations
  de C2 en E2.4.

## 15. Prompt 7 : rapport final, section de la thèse, pack

- `results/E2/rapport/generer_rapport_e2.py` écrit en plus, dans `results/E2/rapport/these/generated/`, les tableaux
  pour la thèse : environnements `table` complets, étiquettes `tab-e2-…`, résultats du chapitre cités par leurs
  étiquettes (`\cref`, `corollaire~\ref`, `code~\ref`), écarts par `\ecartE{n}` ; un contrôle refuse tout numéro
  du chapitre écrit en dur. Nouveaux : synthèse des verdicts, indicateurs I1 à I6 par condition (C0, C1, C2) et par
  cycle (aussi en CSV : `results/E2/E2.4-indicateurs-par-cycle.csv`), déroulé d'E2.6 aux colonnes du tableau du
  chapitre (`tab-e26-deroule.tex`, contenus à part), coût de l'algorithme par cycle (figure).
- Le même script écrit `results/E2/RAPPORT-E2.md` (synthèse, aucun chiffre saisi à la main).
- Section `results/E2/rapport/these/validation-experimentale-E2.tex` (étiquette `sec-val-e2`) et document de contrôle
  `validation-E2-controle.tex`, qui remplace les étiquettes extérieures par leur rendu attendu.
- Pack : `scripts/pack_these_e2.py` → `livrables/pack-these-E2-<commit>.zip`, avec `MANIFESTE.json` (SHA-256) et
  `PROVENANCE.md` (commit, étiquette `E2-final`, date, machine, JVM) ; guide `docs/pack-these/LISEZMOI-INTEGRATION-E2.md`.
- Aucune nouvelle exécution d'expérience : les chiffres sont ceux des campagnes des prompts 5 et 6.
