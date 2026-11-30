# Protocole de l'expérience E3 — gouvernance adaptative sous dérive (chapitre 6)

Hypothèse testée (H3 [h-gouv], introduction de la thèse) :
> En présence de dérives du domaine, une sélection adaptative des stratégies guidée par des
> critères ontologiques produit des connaissances plus cohérentes et plus stables, à coût
> comparable, qu'une stratégie fixe ou qu'une sélection fondée sur des seuls critères
> statistiques.

Comme pour E2, le chapitre 6 établit **formellement** une partie de ce qu'il affirme (sûreté de
la gouvernance, prop. 6.1 ; propriétés des critères, prop. 6.3 ; réadmission, prop. 6.4 ;
rejouabilité, prop. 6.5 ; variation bornée des seuils, prop. 6.7 ; coût d'un cycle, prop. 6.8) :
E3 vérifie que le prototype les réalise (E3.0–E3.2, E3.6, E3.7). Le chapitre **n'établit pas**
que la gouvernance est efficace : aucune garantie de regret n'est revendiquée (section 6.2.6) ;
c'est ce que E3 **mesure** (E3.3–E3.5).

Cycles et scénarios : `spec/scenarios-derive.md`. Catalogue : `spec/catalogue-strategies.md`.
Spécification : `spec/gouvernance-spec.md`, `spec/gouvernance.ocl`, `spec/chapitre6-complet.pdf`.
Critères : `docs/E3-criteres.md`.

---

## Phase 0 — Reprise, inventaire, essai à blanc (avant tout code de gouvernance)

1. Vérifier que l'étiquette `E2-final` se reconstruit et qu'un lanceur d'E2 (E2.6) redonne un
   résultat identique hors métadonnées.
2. Inventaire des noms du CWM cités par la section 6.3 (`WarehouseOperation::ChangeRequest` et
   ses propriétés `changeDescription`, `changeReason`, `status`, `completed`, `requestDate`,
   `completionDate`, `modelElement`) ; noms Ecore réels (leçons D-4, D2-1).
3. Essai à blanc : une graine, scénario S0, toutes les stratégies du catalogue sur les 16
   cycles avec la politique θ0, sans gouvernance. Mesurer, par stratégie et par cycle, le
   nombre de candidats, le coût (apprentissage + traitement par la réinjection), et le coût du
   capteur (réalisation de A^e_t). En déduire les coûts a priori, l'ordre de grandeur d'un run et
   le budget de la campagne.
4. Plan et risques ; premiers écarts D3-n.

## E3.0 — Métamodèle de gouvernance (section 6.3, figure 6.3) et conservativité (cor. 6.6)

- Ajouter au paquetage Reinjection les onze métaclasses et la propriété `policy` de
  `ReinjectionDecision` (`spec/gouvernance-spec.md`, § 9). **Aucune opération** (test).
- Conservativité : vérificateur S1–S4 d'E1.1/E2.1, relativement au CWM 1.1, pour l'ensemble
  Knowledge + Learning + Reinjection étendu ; mutations (au moins une par condition) détectées ;
  témoins acceptés. Relativement au paquetage Reinjection du chapitre 5, (S4) n'est **pas**
  attendue (invariant `connexionCausale`) : le constater et le rapporter.
- Non-régression : les modèles produits par E2 (rejeux) restent conformes.
- Invariants des codes 6.1 et 6.2 (`spec/gouvernance.ocl`) : cas positifs, négatifs et limites,
  en version écrite, adaptée (noms), corrigée, comme en E1.3 et E2.1.

## E3.1 — Le contrôleur et ses propriétés (sections 6.2, 6.4 ; tests par propriétés)

Implémenter le module `governance` (capteur, Page–Hinkley, critères, statistiques actualisées,
admissibilité, indice, sélection sous budget, chaîne de politiques, règle d'ajustement, signaux,
matrice des conflits, enregistrement) et le module `evaluator` (indicateurs de la politique).
Vérifier, avec l'énoncé pour seul oracle, sur des entrées générées (graine journalisée) :
- **G-crit** (prop. 6.3) : (i) critères dans [0,1] ; (ii) zéro appel au raisonneur pendant
  l'évaluation des stratégies (compteur d'appels) ; (iii) mêmes critères sous deux θ différents à
  état et candidats donnés.
- **G-readm** (prop. 6.4) : une stratégie qui cesse d'être exécutée redevient admissible en au plus
  m* cycles (γ constant ; puis γ variable selon 6.4.1).
- **G-var** (prop. 6.7) : sur des suites aléatoires de (d_t, e_t), au plus 2⌈T/h⌉ + m − 1
  changements ; relâchements séparés d'au moins h cycles ; variante fautive (sans condition (c)
  ou sans (d)) : un contre-exemple doit apparaître.
- **G-chron** (prop. 6.9) : tout conflit chronique est soutenu des deux côtés.
- **G-sûreté** (prop. 6.1) : test d'architecture (le module `governance` n'a accès en écriture
  qu'à LearningConfiguration et aux métaclasses de décision) et test dynamique (aucune
  modification de O^e, d'un statut ou d'une décision de réinjection pendant les étapes 2 à 5 de
  l'algorithme 2).
- **G-causal** (déf. 6.3 (ii), invariant `connexionCausale`) : les services lisent la configuration
  dans le référentiel ; variante fautive (configuration lue dans un fichier divergent) détectée
  par l'invariant.
- **G-obs** (section 6.2.6) : compteurs observants ; avec toutes les stratégies à chaque cycle,
  les décomptes coïncident avec ceux d'E2 (rejeu d'E2.6 : décisions identiques).

## E3.2 — Conformité au simulateur de la section 6.6

`spec/simulateur-reference/simuler.py` applique les règles des sections 6.2 et 6.4 à des profils
**hypothétiques**. Rejouer ses hypothèses (profils, séries du capteur, indicateurs) dans le
contrôleur Java, sans apprentissage ni réinjection : les décisions (S_t, A_t, γ_t, position,
règle) doivent être **identiques** à celles du simulateur sur les 10 cycles. Toute différence est
soit un défaut du prototype, soit une ambiguïté du chapitre (écart D3-n).

## E3.3 — Expérience principale : H3

Méthodes (mêmes scénarios, mêmes graines de données, même budget B, même catalogue) :
- **M0 fixe complète** : toutes les stratégies à chaque cycle (configuration d'E2, hors budget) ;
  sert de référence de coût et de connaissances.
- **M1 fixe sous budget** : un sous-ensemble choisi a priori par le concepteur, respectant B
  (défaut : {s1a, s4a, s6a}, « hybride ») ; fixé dans les critères avant exécution.
- **M2 aléatoire** : sous-ensemble tiré uniformément parmi ceux qui respectent B, à chaque cycle
  (graine journalisée).
- **M3 statistique seule** : même règle d'indice et même budget, mais l'utilité est la qualité
  moyenne q̄ des candidats (et le coût) ; ni cohérence, ni couverture ontologique, ni admissibilité,
  ni capteur (γ constant = γ_nom). C'est la « sélection fondée sur des seuls critères
  statistiques » de H3.
- **M4 gouvernance ontologique** : algorithme 2 complet.
- **M5 oracle a posteriori** : la meilleure configuration d'une famille F de configurations fixes
  sous budget (F fixée dans les critères), choisie après coup, par scénario, sur l'indicateur Q4 ;
  sert au calcul du regret. Elle n'est pas une méthode réalisable.
- Seuils θ : fixés à θ0 pour M0–M3 et M5 ; M4 les ajuste. L'ablation « M4 sans réglage » (E3.4)
  isole l'effet de la sélection.

Indicateurs (définitions exactes dans les critères ; calculés par le module `evaluator`, **jamais
lus par le contrôleur**) :
- **Q1 sûreté** : O^act cohérente et 0 nouveau concept insatisfiable, à chaque cycle (double oracle).
- **Q2 cohérence des connaissances produites** : 1 − conflits avec la norme / candidats, sur la
  campagne. Attention : c'est le critère que M4 optimise ; il est rapporté, mais ne peut à lui
  seul confirmer H3 (voir les critères).
- **Q3 stabilité** : Jaccard moyen, modulo ∼, des ensembles d'objets confirmés entre cycles
  consécutifs ; taux de rétrogradation ; nombre d'objets qui **battent** (déf. 6.14).
- **Q4 validité prospective** : parmi les objets confirmés au cycle t, part de ceux qui restent
  valides sur les fenêtres t+1 … t+k (évaluateur indépendant : règle ou définition dont la
  précision sur les données futures reste ≥ q_min ; descripteur dans la tolérance ; assertion de
  prédiction exacte selon la vérité terrain à court terme).
- **Q5 coût** : coût cumulé (apprentissage + réinjection + gouvernance), et part du méta-niveau.
- **Q6 qualité** : (a) F1 de « étudiants à suivre » (vérité à court terme), (b) F1 des assertions
  `PréditÀRisque` confirmées, sur la fenêtre suivante.
- **Q7 regret** : Σ_t (Q4 de M5 − Q4 de la méthode), cumulé.
- **Détection** (S1–S5) : délai de détection (cycles entre c* et la première alarme), fausses
  alarmes (S0, S5), **délai de réaction** (cycles entre l'alarme et le dernier choix d'une
  stratégie sensible au scénario ; section 6.6.3).

Témoin A/A (leçon d'E2, D2-22) : M1 et M4 sont joués **deux fois** pour chaque graine sur S0 ; la
dispersion entre ces répliques, mesurée sur Q3, Q4 et Q5, est le plancher de bruit : un effet
plus petit que ce plancher ne compte pas, quel que soit le test.

Répétitions : 10 graines de données par scénario (défaut) ; comparaisons appariées par graine.

## E3.4 — Ablations et variantes (E3b du tableau 7.3)

Descriptives (sans test), sur S0, S2 et S4 (défaut), 5 graines : M4 sans C_coh (w_coh = 0,
η_coh = 0) ; sans C_stab ; sans coût (w_cost = 0) ; sans capteur (λ = 0, γ constant) ; sans
réglage des seuils (p fixe) ; sans compteurs observants ; variantes **V-δL** et **V-ciblé**
(section 6.6.3) ; sensibilité aux poids w (grille de 5 vecteurs fixée d'avance) et à (γ_nom, γ_bas).
Attendus du chapitre écrits dans les critères (par ex. : l'ablation de l'admissibilité ne produit
d'écart que sur des campagnes longues, section 6.6.3).

## E3.5 — Détection et réaction

Pour chaque scénario et chaque graine : séries du capteur, alarmes, δ, γ_t ; le capteur est-il
**identique** sous toutes les méthodes (prop. 6.2) ? Dérive visible ou invisible du capteur ; dans
ce dernier cas, la voit-on par d_t ? Délai de réaction de M4 et des variantes V-δL, V-ciblé.

## E3.6 — Traces et rejouabilité (prop. 6.5 ; préparation d'E4)

Sur tous les runs de M4 (et de ses ablations) : rejouer **chaque** décision de gouvernance à partir
des seuls enregistrements (politique de gouvernance, coûts a priori, configurations, évaluations,
indicateurs) ; taux de décisions identiques (attendu 100 %). Évaluer tous les invariants (codes
5.1–5.4 corrigés, 6.1, 6.2, `decisionUnique`) sur chaque référentiel final. **Conserver** les
référentiels (au moins final et décisions, sérialisés) : E2 ne l'avait pas fait (D2-24), et E4 en
a besoin.

## E3.7 — Coût du méta-niveau (prop. 6.8)

Par cycle et par étape de l'algorithme 2 : appels au raisonneur (attendu : 0 hors réinjection et
capteur), durée du capteur, durée des étapes 2 à 5 ; comparaison à la borne de la prop. 6.8.

## Rapport

`results/E3/RAPPORT-E3.md` (même plan que RAPPORT-E2), tableaux LaTeX, macros `\Gouv…`,
`DEVIATIONS-E3.md`, section `validation-experimentale-E3.tex` pour le chapitre 8, profils mesurés
pour rejouer la section 6.6, et pack `pack-these-E3` (`docs/livrable-E3.md`).
