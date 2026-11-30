# Critères de l'analyse bayésienne complémentaire (E2G2 et E2G2-I)

> **Gelés le 07/11/2026**, après validation de l'auteur (décisions 1 à 4, recommandations retenues), commités seuls avant toute
> lecture des temps de K2-temps (`results/G2/E2G2-temps.json`, écrit à 16 h 32, non lu), des valeurs de Q6u et du pilote d'E2G2-I. Toute modification ultérieure est un écart D5-n, avec l'ancien et le nouveau texte.

## 1. Statut

- Analyse **complémentaire**. Elle ne change aucun verdict : H2 se juge par `docs/G2-criteres.md`, E2G2-I par
  `docs/G2-criteres-inference.md`. Elle est consignée par l'écart D5-17.
- Elle répond à une faiblesse connue des tests prévus : les paires (graine, cycle) d'une même graine ne sont pas indépendantes. Les modèles
  hiérarchiques tiennent compte de cette dépendance. Ils expriment aussi les résultats en probabilités a posteriori.
- Si le verdict fréquentiste et la lecture bayésienne divergent, les deux sont rapportés côte à côte, sans arbitrage après coup.

## 2. Données analysées

| Code | Source | Observation |
|---|---|---|
| B-qual | `results/G2/E2G2-Q6u.json` | d_{g,t} = Q6u(C2) − Q6u(C0), et d^AA_{g,t} = Q6u(C2) − Q6u(A/A), par graine g et cycle évalué t |
| B-temps | `results/G2/E2G2-temps.json` | y_{q,g,p} = log(médiane C2 / médiane C0), par requête q, graine g, présentation p ; de même C2 contre A/A |
| B-cout | `results/G2/E2G2-inference.json` | y_{g,t,o} = log(médiane C2 / médiane C0), par graine, cycle et opération o ; de même C2 contre A/A |
| B-gain | `results/G2/E2G2-inference.json` | n_{c,g,t} : réponses gagnées par concept c ; pour `EtudiantASuivre` et `PreditARisque`, réponses gagnées jugées et justes |

Les états exclus par les contrôles d'E2G2-I, ou incohérents avec A_t, sont exclus ici aussi, et comptés.

## 3. Modèles

Tous les modèles sont fixés ici, avec leurs lois a priori. Les échelles sont celles du logarithme népérien pour les temps (0,1 ≈ 10 %) et
de F1 pour la qualité.

**M-qual** (B-qual), un modèle pour C2 contre C0 et un pour C2 contre A/A :
d_{g,t} = μ + a_g + b_t + ε_{g,t} ; a_g ~ N(0, τ_a²), b_t ~ N(0, τ_b²), ε ~ N(0, σ²).
A priori : μ ~ N(0, 0,1²) ; τ_a, τ_b, σ ~ demi-normale(0, 0,05).

**M-temps** (B-temps), un modèle par présentation p ∈ {2014B, 2014J}, puis de même contre A/A :
y_{q,g} = μ + u_q + a_g + ε_{q,g} ; u_q ~ N(0, τ_u²), a_g ~ N(0, τ_a²), ε ~ N(0, σ²).
A priori : μ ~ N(0, 0,5²) ; τ_u, τ_a, σ ~ demi-normale(0, 0,5).

**M-cout** (B-cout), un modèle par opération o ∈ {I-coh, I-cla, I-rea}, puis de même contre A/A :
y_{g,t} = μ + a_g + b_t + ε_{g,t}, avec les lois a priori de M-temps.

**M-gain** (B-gain) :
n_{c,g,t} ~ binomiale négative(λ_c, φ) ; log λ_c = η + v_c, v_c ~ N(0, τ_v²).
A priori : η ~ N(0, 2²) ; τ_v ~ demi-normale(0, 1) ; 1/φ ~ demi-normale(0, 1).
Précision des réponses gagnées sur les deux concepts jugeables : justes ~ binomiale(jugées, π_c), π_c ~ Bêta(1, 1). Ce modèle est
conjugué et ne demande pas de MCMC.

**Alternative prédéclarée, unique** : si la vérification prédictive (section 5) échoue pour un modèle gaussien, il est refait une fois avec
des résidus de Student, ε ~ t_ν(0, σ²), ν ~ Gamma(2, 0,1). Aucune autre modification n'est permise.

## 4. Échantillonneur

| Élément | Valeur |
|---|---|
| Mise en œuvre | `scripts/g2_bayes.py`, Python standard, sans bibliothèque externe (aucune n'est installée hors ligne), lancé avec `python -I` |
| Méthode | Metropolis dans Gibbs, pas d'échantillonnage réglés pendant le seul rodage ; tirages exacts pour les lois conjuguées |
| Chaînes | 4, graines 20261107, 20261108, 20261109, 20261110, journalisées |
| Longueur | 20 000 itérations par chaîne, dont 5 000 de rodage, sans éclaircissement |
| Convergence | R-hat de rang, découpé, < 1,01, et taille effective (centrale et des queues) ≥ 400 pour chaque paramètre rapporté |
| Non-convergence | Longueur doublée une fois ; si elle persiste, le modèle est rapporté « non convergé », sans résultat |

**Validation avant usage** (leçon d'E1 à E4 : un test qui ne peut pas échouer ne prouve rien) :

1. **Retrouver des paramètres connus.** Pour chaque modèle, 20 jeux synthétiques aux tailles réelles, tirés de paramètres fixés. L'intervalle
   à 95 % de μ (ou de η) doit contenir la vraie valeur pour au moins 17 jeux sur 20, et l'erreur moyenne doit être plus petite que l'écart
   type a posteriori.
2. **Cas analytique.** M-qual à variances connues comparé à sa loi a posteriori exacte : écart sur la moyenne et l'écart type inférieur à
   2 % de l'écart type.
3. Un échantillonneur qui échoue à l'une de ces épreuves n'est pas utilisé ; l'analyse est rapportée « non faite ».

## 5. Vérifications

- **Prédictive a posteriori** : 1 000 réplications ; statistiques moyenne, écart type, minimum, maximum. Une p-value prédictive hors de
  [0,05 ; 0,95] marque le modèle comme inadéquat, ce qui déclenche l'alternative de Student (gaussiens) ou est rapporté (M-gain).
- **Sensibilité aux lois a priori** : échelles des lois a priori multipliées par 0,5 puis par 2. On rapporte si une lecture de la section 6
  change de catégorie.

## 6. Lecture

Pour chaque modèle, on rapporte la moyenne a posteriori de μ, son intervalle crédible à 95 % (quantiles 2,5 % et 97,5 %), et les
probabilités suivantes :

| Grandeur | Zone d'équivalence pratique | Catégories |
|---|---|---|
| Qualité, μ de M-qual | |μ| < 0,01, comme la garde de non-dégradation d'E2 | « gain probable » si P(μ > 0,01) ≥ 0,95 ; « équivalence » si P(|μ| < 0,01) ≥ 0,95 ; « perte probable » si P(μ < −0,01) ≥ 0,95 ; sinon « incertain » |
| Temps et coût, μ de M-temps et M-cout | |μ| < log 1,05 | « plus rapide probable » si P(μ < −log 1,05) ≥ 0,95 ; « équivalence » si P(|μ| < log 1,05) ≥ 0,95 ; « plus lent probable » si P(μ > log 1,05) ≥ 0,95 ; sinon « incertain » |
| Gain de réponses, λ_c de M-gain | Aucune | λ_c et son intervalle, par concept ; π_c pour les deux concepts jugeables |

- **Plancher A/A** : l'effet C2 contre C0 se lit avec la loi a posteriori de μ du modèle C2 contre A/A. En notant μ⁰ le μ du modèle
  C2 contre C0 et μ^AA celui du modèle C2 contre A/A, on rapporte P(|μ⁰| > |μ^AA|), calculée sur les tirages des deux modèles, appariés au
  hasard, les modèles étant ajustés séparément.
- **2014B sans levier** : si la statistique conjointe n'est appliquée sous C2 pour aucune graine, M-temps sur 2014B est rapporté comme mesure
  du bruit, et non comme un effet de la réinjection.
- **Interdits** : aucune prédiction hors des états mesurés (règle 5), aucune loi a priori choisie après lecture des données, aucun modèle
  ajouté après coup.

## 7. Sorties

`results/G2/E2G2-bayes.json` et `results/G2/E2G2-bayes.csv` : date, commit, état de l'arbre, version de Python, graines, longueurs,
diagnostics par paramètre, validation synthétique, vérifications prédictives, sensibilité, résumés a posteriori et catégories.

## 8. Décisions de l'auteur

Toutes retenues le 07/11/2026, selon la recommandation.

| # | Question | Recommandation |
|---|---|---|
| 1 | Périmètre | Les quatre analyses B-qual, B-temps, B-cout et B-gain. Variante : E2G2-I seulement (B-cout, B-gain) |
| 2 | Zones d'équivalence pratique | ±0,01 de F1 pour la qualité ; ±5 % pour les temps |
| 3 | Seuil de probabilité des catégories | 0,95 |
| 4 | Place dans la thèse | Annexe méthodologique, avec une phrase de renvoi dans chaque section de validation ; écart D5-17 |
