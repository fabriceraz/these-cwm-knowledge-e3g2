# Critères de validation d'E3 — à fixer AVANT exécution

> Complété le 01/11/2026 avec les valeurs validées par l'auteur (phase 0, prompts 1 à 3 ; écarts D3-1 à D3-22 de
> `DEVIATIONS-E3.md`), puis **commité seul** avant la première exécution de E3.3, E3.4 et E3.5
> (règle 12 de CLAUDE-E3.md), avec le message « E3 : critères fixés avant exécution ». Il n'est
> plus modifié ensuite sans écart D3-n (ancien et nouveau texte).
>
> Verdicts, comme en E1 et E2 : **conforme**, **conforme après correction**, **en écart**. Pour
> H3 : **confirmée**, **partiellement confirmée**, **non confirmée**.

## Éléments figés

| Élément | Valeur |
|---|---|
| Cycles | 16 = 4 présentations (2013B, 2013J, 2014B, 2014J) × 4 fenêtres ; vérité à court terme de la fenêtre suivante (D3-1) |
| Scénarios | S0–S5 de `spec/scenarios-derive.md`, générés avant chargement par `ScenarioGenerator` (paramètres dans `config/gouvernance-e3.json`) ; c* = 9 (fenêtre 1 de 2014B) ; S1 : f de 1/6 à 1 en 6 cycles ; S2 : f = 1 dès c* ; S3 : blocs {9, 10}, {13, 14} ; composante extensionnelle de S1–S3 : toutes les activités de la fenêtre retirées pour 30 % des inscriptions permutées (D3-18) ; S4 : à c*, ChangeRequest acceptée : EtudiantActif ≡ Etudiant ⊓ ∃aActivite.ActiviteReguliere, ActiviteReguliere ⊑ Activite (au moins 8 jours actifs dans la fenêtre, typée au chargement, D3-4), PreditARisque ⊓ Diplome ⊑ ⊥ ; capteur recommencé ; S5 : à partir de c*, 10 % des scores tirés dans [0, 100], 5 % de lignes contradictoires refusées au chargement et comptées dans D⁺ |
| Catalogue | 9 stratégies, dans l'ordre fixe s1a, s1b, s2, s3, s4a, s4b, s5, s6a, s6b (sans s4dl, décision 3) ; `config/strategies-e3.json`, commit `2fb45a9`, SHA-256 `f7fda590a583c2dde3079e714f5f9b3adbea2a945a7e7fe400d33e4aa7aca87d` ; politique de gouvernance `config/gouvernance-e3.json`, SHA-256 `89351cb56990ac7d61fff818859bbd6f4110f67e178ec6328dcf08bf8d182b1d` |
| Coûts a priori | moyennes des appels au raisonneur sur les cycles avec candidats de l'essai à blanc (S0, graine 0, toutes les stratégies, D3-6), produit au commit `9ba76ed` (`results/E3/E3-phase0-synthese.json`) : s1a 22,5 ; s1b 8,5 ; s2 5,0 ; s3 0 ; s4a 6,7 ; s4b 2,7 ; s5 0,1 ; s6a 8,0 ; s6b 7,6 (somme 61,3) |
| Mesure du coût | proxy déterministe : appels au raisonneur faits par la réinjection pour les candidats et les objets de chaque stratégie (D3-9) ; temps CPU et durées enregistrés à côté |
| Politique de gouvernance | w = (0,35 ; 0,25 ; 0,25 ; 0,15) ; B = 75 % de la somme des coûts a priori = 45,9 appels (D3-6, D3-8, D3-9) ; η_coh = 0,6 ; q_min = 0,5 ; ξ = 0,02 ; γ_nom = 0,9 ; γ_bas = 0,6 ; L = 2 ; λ = 1 ; ζ = 0,01 ; Λ = 0,08, sur la série par position de fenêtre y_t = x_t − x_{t−4} (D3-7) ; ε+ = 0,15 ; ε− = 0,05 ; ε_e = 0,4 ; h = 3 ; H = 3 ; W = 4 cycles ; compteurs observants par base de stratégie (D3-17) ; précisions de l'algorithme 2 de D3-14 |
| Chaîne de politiques | (0,5 ; 0,80 ; 2 ; 4 ; ∅) ⪯ θ0 = (0,5 ; 0,85 ; 2 ; 3 ; ∅) ⪯ (0,6 ; 0,90 ; 3 ; 2 ; ∅), position initiale θ0 ; politique de la famille assertion hors chaîne, r = 1 (D2-5, D3-2, D3-15) ; prédictions remplacées à chaque cycle (D3-3) |
| Concepts cibles | EtudiantASuivre, EtudiantActif, EnAbandon, Diplome (classe de référence Etudiant) ; EvaluationEchouee (classe de référence Evaluation) ; Module, Programme (eux-mêmes) ; nouveauté de Etudiant (D3-5) ; cib des connaissances qui ne nomment pas de concept cible : D3-19 |
| M1 (fixe sous budget) | {s1a, s4a, s6a} (37,2 appels a priori) ; M1-ind = {s1a, s6a} rapporté |
| F (famille de l'oracle M5) | F1 = {s1a, s4a, s6a} ; F2 = {s1a, s6a} ; F3 = {s1b, s4a, s6b} ; F4 = {s3, s4a, s6b} ; F5 = {s1a, s3, s4b} ; F6 = {s1b, s4b, s6a} ; M5 = la configuration de F de Q4 moyen le plus élevé, par scénario, choisie après coup ; Q7 = Σ_t (Q4_t de M5 − Q4_t de la méthode) |
| Q4 : horizon k et règle de validité | k = 2 fenêtres ; objets confirmés au cycle t hors prédictions et correspondances, valides sur chaque fenêtre évaluable de t + 1 à t + 2 ; règle ou définition : précision ≥ q_min sur les inscriptions étiquetées ; descripteur : grandeur retrouvée en rejouant la stratégie, à 0,05 près en écart absolu pour une proportion, à 5 % près en écart relatif sinon ; structure : même axiome ; Q4 de la campagne = objets valides / objets évalués sur les 16 cycles, toutes sortes confondues pour le critère ; Q4 par sorte rapporté ; prédictions : précision rapportée à part (D3-20) |
| Graines | graines de données 0 à 9 par scénario (E3.3), 0 à 4 (E3.4) ; graine maîtresse des stratégies 20261031 (graine d'une exécution = maîtresse + 1 000 000 × g + 1 000 × t + rang) ; M2 : tirages par graine journalisée 20261101 + g ; témoin A/A : M1 et M4 rejoués sur S0 avec la graine maîtresse 20261031 + 500 000 (même graine de données) |
| α, tests | α = 0,05 ; Wilcoxon signé unilatéral apparié ; correction de Holm sur la famille définie plus bas |
| Plancher A/A | dispersion entre répliques (E3.3, témoin) : pour Q3, Q4 et Q5, un effet (médiane des écarts appariés) doit dépasser la médiane, sur les 10 graines, des écarts absolus entre les deux répliques de M4 (et de M1 pour les comparaisons à M1) |

## Vérifications du chapitre (attendu : 100 %)

| Sous-exp. | Résultat du chapitre | Critère |
|---|---|---|
| E3.0 | section 6.3, figure 6.3 | onze métaclasses, aucune opération |
| E3.0 | corollaire 6.6 | S1–S4 satisfaites vis-à-vis du CWM 1.1 ; mutations détectées, témoins acceptés ; (S4) non satisfaite vis-à-vis du paquetage Reinjection du chapitre 5, constatée et expliquée ; modèles d'E2 conformes |
| E3.0 | codes 6.1, 6.2 | positifs acceptés, négatifs rejetés, limites rapportés |
| E3.1 | prop. 6.3 | G-crit vraie sur 100 % des cas ; 0 appel au raisonneur pendant l'évaluation |
| E3.1 | prop. 6.4 | G-readm vraie sur 100 % des cas |
| E3.1 | prop. 6.7 | G-var vraie sur 100 % des cas ; contre-exemple pour chaque variante fautive |
| E3.1 | prop. 6.9 | G-chron vraie sur 100 % des cas |
| E3.1 | prop. 6.1 | G-sûreté : aucune écriture hors configuration et décisions |
| E3.1 | déf. 6.3 (ii) | G-causal : variante fautive détectée par `connexionCausale` |
| E3.1 | section 6.2.6 | G-obs : avec configuration complète, décisions identiques à E2.6 |
| E3.2 | section 6.6 | décisions identiques au simulateur sur les 10 cycles |
| E3.5 | prop. 6.2 | séries du capteur identiques sous toutes les méthodes, pour chaque scénario et graine (hors S4 après c*, capteur recommencé) |
| E3.6 | prop. 6.5 | 100 % des décisions de gouvernance rejouées à l'identique ; tous les invariants satisfaits |
| E3.7 | prop. 6.8 | 0 appel au raisonneur hors réinjection et capteur ; bornes respectées |

## Expérience principale E3.3 (H3)

Comparaisons : **M4 contre M1** (stratégie fixe) et **M4 contre M3** (critères statistiques
seuls). Unité appariée : (scénario, graine). Scénarios de dérive : S1, S2, S3, S4 ; S5 et S0
rapportés à part.

| Critère | Mesure | Seuil |
|---|---|---|
| **K3-sûreté** | Q1, toutes méthodes | O^act cohérente, 0 nouveau concept insatisfiable : **obligatoire** |
| **K3-stab** | Q3 (Jaccard de O^act confirmée), M4 vs M1 et M4 vs M3, scénarios de dérive regroupés | médiane des écarts appariés > 0, Wilcoxon unilatéral, p Holm < 0,05, et écart > plancher A/A |
| **K3-valid** | Q4 (validité prospective), mêmes comparaisons | idem |
| **K3-coût** | Q5, M4 | coût cumulé de M4 (appels au raisonneur de la réinjection, D3-9) ≤ 1,10 × T·B (« à coût comparable » = même budget que M2 et M3, D3-22) ; rapports M4/M1 et M4/M3 rapportés avec l'intervalle, sans seuil |
| **K3-S0** | Q4 sur S0, M4 vs M1 | borne basse de l'IC bootstrap à 95 % de l’écart ≥ −0,02 (non-dégradation) |
| **K3-cohérence** | Q2, mêmes comparaisons | rapporté avec test ; **aligné sur le critère que M4 optimise** : ne suffit pas, seul, à confirmer H3 |
| **K3-regret** | Q7 | rapporté ; pas de seuil |

Famille de Holm : {K3-stab, K3-valid} × {M1, M3} = 4 tests (scénarios regroupés). Les tests par
scénario sont rapportés sans correction, à titre descriptif.

Verdict sur H3 :
- **confirmée** si K3-sûreté, et K3-stab **et** K3-valid contre M1 **et** contre M3, avec K3-coût
  et K3-S0 satisfaits ;
- **partiellement confirmée** si K3-sûreté, et au moins un des critères K3-stab, K3-valid contre au
  moins un comparateur, ou si K3-coût ou K3-S0 échoue ;
- **non confirmée** si aucun critère d'utilité n'est satisfait, ou si K3-sûreté échoue (défaut :
  écart D3-n obligatoire).

## Attendus écrits avant exécution (sans effet sur les seuils)

- Sur S0, la gouvernance n'a rien à gagner : M4 devrait égaler M1 au mieux.
- Les dérives S1–S3 ne sont vues du capteur que par leur composante extensionnelle ; sans elle,
  seule d_t peut réagir (via les rétrogradations).
- L'admissibilité agit peu sur un horizon court (section 6.6.3).
- Q6a (« étudiants à suivre ») est retiré des indicateurs comparés (D3-21) : dans ce cas d'étude, seul l'axiome
  de O^e déduit des étudiants à suivre, et Q6a est identique sous toutes les méthodes ; il est rapporté une fois.
  Q6b peut varier selon la variante de s6 choisie.
- Avec un budget qui couvre presque tout le catalogue, M4 ≈ M0 : il n'y a rien à explorer.
- Sous S5, π(EvaluationEchouee) (classe de référence Evaluation, D3-5) devrait monter d'environ 0,045 à 0,13 (valeur de l'essai des scénarios, graine 0 ; estimation antérieure 0,08, sans les lignes contradictoires) et déclencher une alarme : le bruit est symétrique sur les scores, pas sur le seuil de 40. Cette alarme est attendue et n'est pas comptée comme fausse alarme. Les séries de Module et Programme sont constantes : aucune alarme possible.

## Ablations E3.4 — attendus qualitatifs

Sans C_coh → s2 (incohérente) plus souvent choisie ; sans C_stab → plus de battements ; sans coût →
dépassements de budget évités mais choix plus chers ; sans capteur → délai de réaction plus long
sous S1–S3 ; sans réglage → plus de rétrogradations après c* ; sans compteurs observants → plus
d'expirations sous M4 ; V-δL et V-ciblé → délai de réaction plus court, exploration moins
dispersée. Si un attendu n'est pas observé, l'écrire tel quel : c'est un résultat.
