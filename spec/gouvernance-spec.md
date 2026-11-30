# Spécification exécutable du chapitre 6 (résumé pour l'implémentation)

Ce résumé ne remplace pas `spec/chapitre6-complet.pdf`, qui fait foi en cas de divergence.
Numéros de la version compilée du 31/10/2026 ; étiquettes LaTeX entre crochets.
Le chapitre 5 (`spec/chapitre5-complet.pdf`) et le prototype d'E2 restent la base :
l'algorithme 1 (réinjection), la politique P_θ et la porte unique ne changent pas.

## 1. Objets de la gouvernance (section 6.1)

- **Configuration** κ = (S, θ) (déf. 6.1 [def-configuration]) : S ⊆ 𝒮 stratégies exécutées
  au cycle, θ paramètres de la politique (éventuellement un jeu par famille, section 6.3.3).
- **Dynamique** (éq. 6.1 [eq-dynamique]) : R_{t+1} = Ré_{θ_t}(R_t, D_t, ⋃_{s∈S_t} L_s(D_t, O^act_t)).
- **Contrôleur** M : (I_t, H_t) ↦ κ_{t+1} (déf. 6.2 [def-controleur]). Il ne lit **ni les
  données ni l'ontologie** : seulement les indicateurs I_t et les traces H_t.
- **Sûreté** (prop. 6.1 [prop-surete-gouvernance]) : le contrôleur n'écrit dans le
  référentiel **que** la description de la configuration (LearningConfiguration) et ses
  décisions (GovernanceDecision, scores, évaluations, indicateurs, signaux). Il ne modifie
  jamais O^e, ni un statut, ni une décision de réinjection. → test d'architecture et test
  dynamique, comme la porte unique d'E2 (règle 13 de CLAUDE-E3.md).
- **Connexion causale** (déf. 6.3 [def-reflexif] (ii)) : les services lisent la configuration
  du cycle **dans le référentiel**, jamais dans un fichier de paramètres.

## 2. Signaux de la TBox et capteur de l'ABox (sections 6.2.2, 6.2.3)

- Violations de la norme = échecs de (V1e) ou (V2) seulement. Un échec de (V1) seul
  (conflit entre connaissances acquises) n'est **pas** une violation.
- **Signaux** (déf. 6.4 [def-signaux-tbox]) : pour α ∈ O^e et une fenêtre W, J_W(α) =
  stratégies dont un candidat a été rejeté avec une justification contenant α.
  Aucun couple **indépendant** dans J_W(α) ⇒ signal d'inadéquation ; sinon ⇒ **signal de
  révision** (RevisionSignal + ChangeRequest adressée à l'expert). Indépendantes = algorithmes
  différents et aucune n'a dans sa connaissance de fond un objet produit par l'autre.
- **Capteur** (déf. 6.5 [def-capteur]) : calculé sur O^e ∪ A^e_t, où A^e_t est l'ABox induite
  par **D⁺_t** (données présentées au chargement, lignes refusées comprises) au moyen des
  seules correspondances explicites μ^e. Pour C ∈ C_cible, de classe de référence E :
  π^e_t(C) = |{a : O^e ∪ A^e_t ⊨ C(a)}| / max(1, |{a : … ⊨ E(a)}|) ;
  nouveauté ν_t(E) = part des instances de E dans aucun sous-concept nommé strict de E.
- **Exogénéité** (prop. 6.2 [prop-exogeneite]) : si D⁺ ne dépend pas des décisions et à schéma
  constant, le capteur ne dépend pas de la suite (κ_t). → **test** : pour un même scénario et
  une même graine de données, les séries du capteur sont **identiques** sous toutes les
  méthodes de sélection (C0…C5 de E3.3).

## 3. Critères (section 6.2.4) — par stratégie s exécutée au cycle t

Notations : C^s_t candidats de s (réobservations comprises) ; Γ^s_t ⊆ C^s_t ceux en conflit
avec la norme (rejet pour V1e/V2, ou réobservation d'un objet rejeté pour ce motif) ;
R^s_t = candidats hors Γ de qualité ≥ q_min (constante, indépendante de θ) ; ∼ = l'équivalence
de réobservation de l'algorithme 1 (logique modulo O^act ; statistique : tolérance) ;
[X] = classes de X modulo ∼.

- (éq. 6.2 [eq-coh]) C_coh = 1 − |Γ| / max(1, |C|) ; vaut 1 pour une stratégie purement statistique.
- (éq. 6.3 [eq-cov]) C_cov = Σ_{C∈cib(R)} ω_t(C) / Σ_{C∈C_cible} ω_t(C), ω_t(C) = 1 + λ·δ_t(C).
  cib(k) : concepts cibles de la signature de k **ou** subsumants nommés de ses concepts dans la
  classification déjà calculée lors des tests ; pour un descripteur/structure/correspondance :
  concepts cibles réalisés (μ) par les éléments décrits.
- (éq. 6.4 [eq-stab]) C_stab = |[R_t] ∩ [R_t']| / max(1, |[R_t] ∪ [R_t']|), t' = exécution
  précédente de s ; **non défini** à la première exécution (poids reporté proportionnellement).
- (éq. 6.5 [eq-cost]) C_cost = min(1, cost(s,t)/B) ; cost = apprentissage **+** traitement de ses
  candidats par la réinjection (tests, justifications), attribué par les traces.
- **Propriétés** (prop. 6.3 [prop-criteres]) : (i) valeurs dans [0,1] ; (ii) **aucun appel
  supplémentaire au raisonneur** ; (iii) indépendance vis-à-vis de θ à état donné. → tests.
- Aucun critère n'utilise le statut final (confirmé) ni la qualité q (sauf via q_min).

## 4. Utilité, admissibilité, sélection (sections 6.2.5, 6.2.6, 6.4)

- Statistiques actualisées par récurrence (déf. 6.8 [def-oubli]) :
  N(s,t) = γ_t N(s,t−1) + 1[s∈S_t] ; Σ_X(s,t) = γ_t Σ_X(s,t−1) + X(s,t)·1[s∈S_t] ;
  X̄ = Σ_X / N ; N(t) = Σ_s N(s,t) ; mise à jour **pour toutes** les stratégies, exécutées ou non.
- Bonus : b(s,t) = 2·sqrt(ξ · ln N(t) / N(s,t)).
- Utilité (éq. 6.6 [eq-utilite]) : U = w_coh C_coh + w_cov C_cov + w_stab C_stab + w_cost (1 − C_cost),
  w ≥ 0, Σw = 1.
- Admissible (déf. 6.6 [def-admissible]) : jamais exécutée, ou C̄_coh + b ≥ η_coh.
- Réadmission (prop. 6.4 [prop-readmission]) : borne m* (formule du PDF), avec γ_nom/γ_bas
  comme indiqué en 6.4.1. → test par propriétés.
- Indice (éq. 6.7 [eq-ucb]) : ind = Ū + b ; +∞ si jamais exécutée.
- Sélection : admissibles par indice décroissant, égalités par **ordre fixe** ; on ajoute s tant
  que Σ c̄ ≤ B ; au moins la première. c̄ d'une stratégie jamais exécutée = coût a priori
  (`LearningStrategy.aprioriCost`).
- **Compteurs observants** (section 6.2.6, fin) : n_t(k) et la fenêtre w de la politique sont
  comptés sur les seuls cycles **observants** pour k (S_t contient une stratégie qui produit la
  famille de k et dont la connaissance de fond ne contient pas k). Sans cela, la sélection fait
  expirer des connaissances que personne n'a cherché à réobserver. **Modification de
  l'algorithme 1 du prototype d'E2 : à implémenter, tester (avec une configuration complète,
  les deux décomptes coïncident : non-régression d'E2), consigner.**

## 5. Dérive et oubli (section 6.4.1)

- Alarme (déf. 6.7 [def-alarme]) : Page–Hinkley **bilatéral** sur chaque série du capteur
  (π^e(C) pour C ∈ C_cible, ν(E)), paramètres ζ, Λ ; remise à zéro après alarme.
  δ_t(C) = 1 si la série de C déclenche ; A_t = 1 si au moins une série déclenche.
  On ne surveille **pas** les critères des stratégies (endogènes).
- Oubli (déf. 6.8) : γ_t = γ_bas si A_u = 1 pour un u ∈ {t−L+1, …, t}, sinon γ_nom.
- Variantes à évaluer (section 6.6.3) : **V-δL** δ maintenu pendant L cycles ; **V-ciblé**
  γ_bas appliqué aux seules stratégies qui concernent un concept signalé.

## 6. Réglage des seuils (section 6.4.2)

- Chaîne (déf. 6.9 [def-chaine]) : θ^(1) ⪯ … ⪯ θ^(m) ; position p_t ; par famille si la politique
  a des jeux par famille. Exemple du chapitre : (0,5 ; 0,80 ; 2 ; 4 ; ∅) ⪯ θ0 = (0,5 ; 0,85 ; 2 ; 3 ; ∅)
  ⪯ (0,6 ; 0,90 ; 3 ; 2 ; ∅).
- Indicateurs (déf. 6.10 [def-indicateurs-reglage]), horizon H : d_t = part des objets confirmés
  dans les H derniers cycles depuis rétrogradés ou invalidés ; e_t = part, parmi les objets
  sortis de quarantaine au cycle t, de ceux sortis par expiration.
- Règle (déf. 6.11 [def-ajuster]) : durcir (p+1, borné à m) si d_t > ε+ ; sinon relâcher (p−1)
  si R_t : (a) p_t > 1, (b) e_t > ε_e, (c) d_u ≤ ε− sur les h derniers cycles, (d) aucun
  relâchement aux h−1 cycles précédents ; sinon inchangé. ε− < ε+.
- Variation bornée (prop. 6.7 [prop-variation-theta]) : ≤ 2⌈T/h⌉ + m − 1 changements sur T
  cycles ; deux relâchements séparés d'au moins h cycles. → test par propriétés.
- La dérive du domaine ne durcit **pas** la politique. Le gain opérationnel n'entre **pas** dans
  la règle (indicateur de portée politique, enregistré seulement).

## 7. L'algorithme 2 [alg-gouvernance] — un cycle

1. Exécuter S_t (enregistrer les coûts), puis l'algorithme 1 avec θ^(p_t).
2. Évaluer chaque s ∈ S_t (critères, U) à partir des décisions enregistrées ; émettre les
   signaux de révision de la fenêtre W.
3. Capteur sur O^e ∪ A^e_t ; Page–Hinkley ; δ_t, A_t ; indicateurs de la politique (d_t, e_t, …).
4. γ_t ; mise à jour de N, Σ pour **toutes** les stratégies ; admissibilité ; indices ; sélection
   gloutonne sous B ; p_{t+1}.
5. Enregistrer GovernanceDecision et κ_{t+1} (LearningConfiguration).

Initialisation : toutes les stratégies ont un indice infini ; κ_1 est la seule configuration sans
décision (invariant `origine`) ; p_1 = position de θ0.

- Coût (prop. 6.8 [prop-cout-cycle]) : réinjection ≤ 3(n_t + |Q_t|) tests et ϱ_t justifications ;
  capteur = une réalisation de A^e_t relativement à O^e (classification de O^e calculée une fois) ;
  **aucun autre appel au raisonneur**. → compter les appels par étape.
- Rejouabilité (prop. 6.5 [prop-rejouabilite]) : contrôleur **déterministe** (ordre fixe, aucun
  tirage) ; κ_{t+1} = fonction de la politique de gouvernance, des coûts a priori et des
  enregistrements jusqu'à t. → rejeu de toutes les décisions à partir des seuls enregistrements :
  100 % identiques (prépare E4).

## 8. Conflits et instabilité (section 6.5) — à enregistrer, mesurés par E3, jugés par E4

- Matrice des conflits K_W(s, s') (déf. 6.12) ; conflit chronique (déf. 6.13) ⇒ ArbitrationSignal ;
  prop. 6.9 [prop-conflit-chronique] (un conflit chronique est soutenu des deux côtés) → test ;
  battement (déf. 6.14 [def-battement]) : confirmé ≥ 2 fois sur W, retiré entre deux confirmations.

## 9. Métamodèle (section 6.3, figure 6.3 [fig-gouvernance-mm]) — paquetage Reinjection

Onze métaclasses (toutes spécialisent `AnnotatedElement`, aucune opération) et une propriété
ajoutée à `ReinjectionDecision` :

| Métaclasse | Propriétés |
|---|---|
| LearningStrategy | model : Learning::MLModel [1] ; aprioriCost : Float |
| ReinjectionPolicy | family : KnowledgeFamily [0..1] ; rejectThreshold, acceptThreshold : Float ; stabilityThreshold, window : Integer ; reinforced : Ontology::Class [0..*] |
| ReinjectionDecision (existante) | **policy : ReinjectionPolicy [0..1]** (ajoutée) |
| LearningConfiguration | cycle : Integer ; strategies : LearningStrategy [1..*] ; policies : ReinjectionPolicy [1..*] ; governance : GovernancePolicy [1] |
| GovernancePolicy | discount, driftDiscount, exploration (ξ), admissibilityThreshold (η_coh), relevanceThreshold (q_min), driftWeight (λ), budget (B), phTolerance (ζ), phThreshold (Λ) : Float ; driftDuration (L), hysteresis (h) : Integer ; tightenRate, relaxRate, expiryRate : Float ; policyChain : ReinjectionPolicy [1..*] {ordered} ; criteria : EvaluationCriterion [4] ; targets : Ontology::Class [1..*] ; referenceClasses : Ontology::Class [0..*] |
| EvaluationCriterion | kind : CriterionKind ; weight : Float ; definition : String |
| GovernanceDecision | cycle ; observed, chosen : LearningConfiguration [1] ; evaluations : StrategyEvaluation [0..*] ; scores : StrategyScore [1..*] ; indicators : Indicator [0..*] ; signals : RevisionSignal [0..*] ; arbitrations : ArbitrationSignal [0..*] ; discountUsed : Float ; rules : String [0..*] |
| StrategyEvaluation | strategy [1] ; cycle ; candidates, conflicts, retained : Integer ; coherence, coverage, cost, utility : Float ; stability : Float [0..1] ; evidence : ReinjectionDecision [0..*] |
| StrategyScore | strategy [1] ; estimatedUtility [0..1] ; weight (N_γ) ; bonus [0..1] ; index [0..1] ; admissible, selected : Boolean |
| Indicator | kind : IndicatorKind ; scope : IndicatorScope ; value : Float ; concept : Ontology::Class [0..1] |
| RevisionSignal | axiom : DL::Axiom [1] ; strategies [2..*] ; evidence : ReinjectionDecision [1..*] ; request : WarehouseOperation::ChangeRequest [1] |
| ArbitrationSignal | confirmed, challenger : AcquiredKnowledge [1] ; strategies [1..2] ; openedAt : Integer ; request : ChangeRequest [1] |

Énumérations : CriterionKind = {coherence, coverage, stability, cost} ; IndicatorScope = {domain,
policy} ; IndicatorKind = {proportion, novelty, drift, confirmationRate, quarantineSize,
expirationRate, demotionRate, invalidationRate, refusedRows, reasoningTime, operationalGain,
repositorySize}.

Remarques : `index` et `bonus` sont typés [0..1] dans la figure alors que l'indice d'une
stratégie jamais exécutée est +∞ et que b peut dépasser 1 → **à consigner comme écart D3-n**
(proposition : Float sans borne, ou valeur conventionnelle + booléen `neverExecuted`).
`ChangeRequest` : nom et propriétés à vérifier dans la conversion Ecore (consigne (1) de 6.3).
Invariants : `spec/gouvernance.ocl` (codes 6.1 et 6.2). Conservativité : corollaire 6.6
[cor-gouvernance] ; (S4) n'est pas satisfaite vis-à-vis du paquetage Reinjection du chapitre 5
(invariant `connexionCausale` de contexte ReinjectionDecision), ce que le chapitre discute.
