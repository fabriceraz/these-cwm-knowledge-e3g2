# Protocole de l'expérience E2 — réinjection contrôlée (chapitre 5)

Hypothèse testée (H2, introduction de la thèse) :
> Une réinjection filtrée par une politique fondée sur la validation ontologique
> améliore les indicateurs opérationnels (temps de réponse, qualité des réponses) par
> rapport à l'absence de réinjection, tout en préservant la cohérence de la base de
> connaissances, contrairement à une réinjection non filtrée.

Le chapitre 5 établit **formellement** la partie « cohérence » (prop. 5.2) ; la partie
« indicateurs opérationnels » n'est établie par aucun résultat et ne peut être que
**mesurée** (section 5.6.4). E2 a donc deux rôles : vérifier que le prototype réalise ce
que le chapitre établit (E2.1–E2.3, E2.6, E2.7), et **mesurer** l'utilité de la
réinjection contre des solutions de référence (E2.4, E2.5, E2.8).

Cycles, données et vérité terrain : `spec/oulad-mapping.md`. Charge de requêtes :
`spec/charge-W.md`. Stratégies : `spec/strategies.md`. Critères : `docs/E2-criteres.md`.

---

## Phase 0 — Inventaire et reprise (avant tout code)

1. Vérifier dans le CWM Ecore les noms cités par les sections 5.3 et 5.4 :
   `DataMining::MiningModel` (et réglages), `WarehouseOperation::ChangeRequest`,
   `ActivityExecution`, `StepExecution`, `Measurement`, `WarehouseProcess::WarehouseProcess`,
   `WarehouseActivity`, `WarehouseEvent` (et sous-classes), `Relational::View`,
   `Relational::SQLIndex`, paquetages `Expressions`, `InformationReporting`,
   `BusinessNomenclature::Concept`/`Term`, `Olap::MemberSelection`. Sortie :
   `results/E2/inventaire-cwm-ch5.md` ; écarts D2-n pour tout nom différent.
2. Vérifier que l'étiquette `E1-final` reconstruit les résultats d'E1 (un lanceur
   au choix) : le dépôt est sain.
3. Tester hors ligne : Smile, TANE maison, DL-Learner (ou repli), plongements (ou repli).
4. Plan des étapes et risques.

## E2.0 — Métamodèle Learning + Reinjection (sections 5.4, figure 5.2)

- Créer `Learning.ecore` (MLModel, LearningEnhancedOntology, SemanticDataMining,
  LearningAndReasoningSystem, StatisticalDescriptor) et `Reinjection.ecore`
  (ReinjectionDecision, ReinjectionAction), énumérations de la figure 5.2.
- Appliquer à la couche Knowledge la modification annoncée : `KnowledgeUnit.content`
  [1..*] → [0..*] (section 5.4.4).
- **Aucune opération** dans les métaclasses (section 5.4.1) : un test le vérifie.

## E2.1 — Conservativité et non-régression (corollaire 5.7)

- Rejouer le vérificateur S1–S4 d'E1.1 sur CWM + Knowledge + Learning + Reinjection,
  relativement au CWM 1.1 ; mutations (au moins une par condition) détectées.
- Non-régression **vis-à-vis de la couche Knowledge** (section 5.4.6) : tous les
  modèles produits par E1 restent conformes ; compter ceux qui violent le code 5.1
  (restriction de `Provenance.strategy`) et dire pourquoi.
- E1.3 étendue : invariants codes 5.1 à 5.4 (`spec/learning-reinjection.ocl`), cas
  positifs, négatifs et limites, comme en E1.3.

## E2.2 — Garanties de la politique sur entrées aléatoires (tests par propriétés)

Générateur d'ontologies et de candidats dans le fragment F_K d'E1.9, avec injection
contrôlée de paires conflictuelles. Pour chaque propriété, N cas (protocole :
N ≥ 500), graine journalisée :
- **P-mono** (prop. 5.1) : θ ⪯ θ' ⇒ confirmé(θ') ⊆ confirmé(θ), rejeté(θ) ⊆ rejeté(θ').
- **P-coh** (prop. 5.2) : à l'issue de l'algorithme 1, O^act cohérente, O^act ∪ A_D
  cohérente, aucun concept nommé devenu insatisfiable.
- **P-lot** (exemple 5.1) : la variante « tester séparément puis confirmer ensemble »
  produit des incohérences ou insatisfiabilités sur une proportion > 0 des cas avec
  paires conflictuelles ; la variante séquentielle, 0.
- **P-prim** (prop. 5.3) : O^e inchangée après toute séquence d'opérations.
- **P-rev** (prop. 5.5) : Confirmer(k) puis Retirer(k, σ0) restitue MD, O, μ à
  l'identique (comparaison XMI canonique), traces complètes ; et contre-exemple
  attendu si une autre opération a modifié la descendance entre-temps.
- **P-reec** (prop. 5.6) : pour des paires (Q, Q') équivalentes sous α, réponses
  égales sur tout état accepté quand α est appliqué par K1–K3 ; au moins un état
  accepté où elles diffèrent quand α n'est pas appliqué.
- **P-porte** (section 5.4.7) : aucun service de `strategies/` n'écrit dans le
  référentiel (test d'architecture + test dynamique).

## E2.3 — Stratégies (section 5.5, tableau 5.7)

Implémenter s1–s6 (`spec/strategies.md`) comme services produisant des candidats.
Par stratégie et par cycle : nombre de candidats par famille, coût (temps, mémoire),
connaissance de fond utilisée (enregistrée dans la provenance). Vérifier :
- la règle d'indépendance (section 5.5.3) : une réobservation par une stratégie qui
  avait k dans sa connaissance de fond ne compte pas ; une dépendance impliquée par
  une clé ou par une contrainte appliquée au chargement ne compte pas (section 5.6.3) ;
- la séparation des prédictions (`PréditÀRisque` ≠ `ÉtudiantÀSuivre`, section 5.3.2).

## E2.4 — Expérience principale : utilité et sûreté (H2)

Conditions (même données, mêmes stratégies, mêmes graines) :
- **C0** sans réinjection (O^act = O^e à tous les cycles ; aucune action) ;
- **C1** réinjection non filtrée : tout candidat est confirmé dès sa production, par
  lot, propagé par K1–K6 (K4, K5 compris), actions opérationnelles appliquées ;
- **C2** réinjection par P_θ0 (algorithme 1), θ0 = (0,5 ; 0,85 ; 2 ; 3 ; ∅) sauf
  décision contraire de l'auteur, **fixée dans E2-criteres.md avant exécution**.

Indicateurs par cycle et par condition (définitions exactes dans E2-criteres.md) :
- I1 cohérence de O^act et nombre de concepts nommés insatisfiables ;
- I2 rejets à tort : lignes des données du cycle t+1 refusées par les structures issues
  de la réinjection jusqu'au cycle t, alors qu'elles sont acceptées en C0 et cohérentes
  avec O^e ;
- I3 temps de la charge W : médiane et Q1/Q3 par requête (N exécutions après
  échauffement), cache H2 désactivé ;
- I4 exactitude des réponses : (a) réponses de W identiques à C0 sur les états acceptés
  (pour les actions opérationnelles : obligatoire) ; (b) qualité de la requête
  « étudiants à suivre » (précision, rappel, F1) contre la vérité terrain du cycle t+1 ;
- I5 taille du référentiel : axiomes de O^act, objets par statut, structures, actions,
  décisions ;
- I6 coût d'un cycle : temps total, appels au raisonneur, temps des tests V1.

Répétitions : 10 graines (forêts aléatoires, échantillonnages) ; comparaisons appariées
(Wilcoxon signé) entre conditions, correction de Holm ; intervalles bootstrap pour F1.

## E2.5 — Ablations

Mêmes indicateurs que E2.4 pour : **C2a** r = 1 (sans stabilité) ; **C2b** sans (V2) ;
**C2c** sans règle d'indépendance ; **C2d** confirmation par lot (exemple 5.1) ;
**C2e** prédictions assertées dans `ÉtudiantÀSuivre` (sans séparation). Objectif :
montrer quel mécanisme du chapitre protège contre quel défaut.

## E2.6 — Reproduction de l'illustration (section 5.6)

Exécuter réellement le déroulé de la section 5.6 : fragment de la section 4.6
(ontologie avec β1–β3), stratégies s1–s4, θ0, deux premiers cycles. Produire le
tableau qui **remplace** le tableau 5.8 (valeurs mesurées), l'état final (objets par
statut, décisions, actions, demande de changement pour la hiérarchie Programme →
Domaine) et la justification calculée pour le candidat « programme → domaine ».
Tester aussi la réversibilité sur l'objet confirmé.

## E2.7 — Traçabilité (préparation d'E4)

Sur toutes les campagnes de E2.4 : pour chaque objet, reconstituer son histoire depuis
`ReinjectionDecision` ; vérifier que tout rejet pour conflit porte sa justification,
que toute action appliquée a un support confirmé (code 5.4), que toute descendance est
retrouvable par les traces. Taux de complétude.

## E2.8 — Sensibilité à θ (prépare le chapitre 6)

Grille réduite : θ_acc ∈ {0,7 ; 0,85 ; 0,95}, r ∈ {1 ; 2 ; 3}, w ∈ {2 ; 3}. Courbes
sûreté (I1, I2) / utilité (I3, I4b) / taille (I5). Aucun verdict : sert de motivation
au chapitre 6 (« un même seuil pour des connaissances différentes », section 5.6.3).

## Rapport

`results/E2/RAPPORT-E2.md` (même plan que RAPPORT-E1), tableaux LaTeX, macros
`\Rinj…`, `DEVIATIONS-E2.md`, section `validation-experimentale-E2.tex` pour le
chapitre 8, et pack `pack-these-E2` (voir `docs/livrable-E2.md`).
