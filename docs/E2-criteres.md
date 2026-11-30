# Critères de validation d'E2 — fixés avant exécution

> Fichier complété et **commité avant** la première exécution de E2.4 et E2.5 (règle 7 de CLAUDE.md), le
> 27/10/2026, après validation par l'auteur de la charge W et des paramètres des stratégies. Il n'est plus modifié
> ensuite sans écart D2-n (ancien et nouveau texte).
>
> Verdicts possibles, comme en E1 : **conforme**, **conforme après correction** (correction minimale consignée),
> **en écart**. Pour E2.4, verdict sur H2 : **confirmée**, **partiellement confirmée**, **non confirmée**.

## Éléments figés

| Élément | Valeur |
|---|---|
| Charge W | 22 requêtes, `modules/workload/src/main/resources/W/*.sql`, commit `f66984c` ; SHA-256 de la concaténation des 22 fichiers dans l'ordre des noms : `03840785ef46470a08ce0acab062e82910f7687ad9ac990bcd83ed382eced8bd` ; relecture : `docs/E2-charge-W-et-parametres.md` |
| Paramètres des stratégies | `config/strategies.json`, commit `f66984c`, SHA-256 `b6cf5e6a5e78f53e56e108c2c1c3eed22d140f0a8c0e5ac2fbb5ed809d21947f` ; alignement d'OULAD `data/alignement-oulad.csv` (même commit) |
| Validation de l'auteur | W et paramètres validés tels quels le 27/10/2026 |
| θ0 | (θ_rej, θ_acc, r, w, ρ) = (0,5 ; 0,85 ; 2 ; 3 ; ∅), r = 1 pour la famille « assertions » (niveau abox, D2-5) ; tolérance relative de réobservation d'un descripteur statistique : 0,05 |
| Cycles | 4 : présentations 2013B, 2013J, 2014B, 2014J (cycles 1 à 4) ; au cycle t, l'apprentissage ne voit que les présentations ≤ t (règle 11) |
| Cycles évalués | e = t + 1 ∈ {2, 3, 4} ; un objet ne peut être confirmé avant le cycle 2 (r = 2), d'où un effet attendu aux cycles évalués 3 et 4 seulement |
| Jour de troncature (mi-présentation) | jour `module_presentation_length / 2` (division entière) de chaque cours ; données d'activité et d'évaluation jusqu'à ce jour inclus |
| Graines | 10 graines ; graine g ∈ {0, …, 9} : graine maîtresse 20261027 + 1 000 000 × g ; graine d'une exécution de stratégie : graine de g + 1 000 × cycle + rang de la stratégie (`config/strategies.json`) |
| Mesure des temps | H2 seul (décision de l'auteur, 25/10/2026), base d'E2 hors dépôt ; `SET OPTIMIZE_REUSE_RESULTS FALSE` (D-44) ; par requête : 1 échauffement puis N = 10 exécutions, médiane, Q1, Q3 ; même ordre des requêtes dans toutes les conditions ; `ANALYZE` au même moment du cycle dans toutes les conditions |
| Pilote | non réalisé (décision de l'auteur, 27/10/2026) : N = 10 est le défaut du kit ; la précision obtenue est rapportée (demi-largeur de l'intervalle de la médiane), sans servir à régler N |
| Budget indicatif | d'après l'essai à blanc d'E2.3 (≈ 149 s par passage de W, dont 113 s pour W5) : ≈ 27 min par passage de 11 exécutions, ≈ 4 h pour E2.4, ≈ 7 h pour E2.5 |
| α | 0,05 ; correction de Holm sur la famille définie plus bas |

## Vérifications du chapitre (attendu : 100 %)

| Sous-exp. | Résultat du chapitre | Critère |
|---|---|---|
| E2.0 | section 5.4.1 | aucune opération dans les métaclasses Learning / Reinjection |
| E2.1 | corollaire 5.7 | S1–S4 satisfaites vis-à-vis du CWM 1.1 ; toutes les mutations détectées ; modèles E1 conformes à la couche modifiée, sauf violations du code 5.1 comptées et expliquées |
| E2.1 | codes 5.1–5.4 | cas positifs acceptés, négatifs rejetés (100 %), cas limites rapportés |
| E2.2 | prop. 5.1 | P-mono vraie sur 100 % des cas |
| E2.2 | prop. 5.2 | P-coh vraie sur 100 % des cas (hors désaccords de raisonneurs, comptés à part) |
| E2.2 | exemple 5.1 | variante lot : proportion d'échecs > 0 sur les cas conflictuels ; variante séquentielle : 0 |
| E2.2 | prop. 5.3 | P-prim vraie sur 100 % des cas |
| E2.2 | prop. 5.5 | P-rev vraie sur 100 % des cas sous hypothèses ; contre-exemple observé hors hypothèses |
| E2.2 | prop. 5.6 | P-reec : 100 % d'égalité sous structure K1–K3 ; ≥ 1 différence sans structure |
| E2.2 | section 5.4.7 | P-porte : aucune écriture directe |
| E2.6 | section 5.6 | le candidat « programme → domaine » est rejeté avec la justification {k_a, β1, β2, β3} ; les autres décisions sont **rapportées**, sans critère de valeur |
| E2.7 | prop. 5.5, code 5.4, (d) de V2 | complétude des traces = 100 % |

## Conditions d'E2.4 et ablations d'E2.5

Mêmes données, mêmes stratégies, mêmes graines, même référentiel de départ (`E2Oulad` : schéma d'OULAD, dimension
Module stricte, T_MD→K avec `data/alignement-oulad.csv`, O^e = TBox du cas d'étude + `PreditARisque`).

- **C0** sans réinjection : les stratégies s'exécutent, aucun candidat n'est enregistré ; O^act = O^e ; aucune action.
- **C1** réinjection non filtrée : tout candidat est confirmé dès sa production, sans les tests de la définition 5.4,
  par lot ; propagé par K1–K6 avec K4 et K5 pour tous les concepts (ρ = tous) ; actions opérationnelles appliquées ;
  les prédictions de s6 remplacent celles du cycle précédent.
- **C2** réinjection par P_θ0 (algorithme 1, traitement séquentiel).
- **C2a** r = 1 pour toutes les familles ; **C2b** sans (V2) ; **C2c** sans règle d'indépendance ; **C2d** confirmation
  par lot (exemple 5.1) ; **C2e** prédictions de s6 assertées dans `EtudiantASuivre` (sans séparation, section 5.3.2).

## Indicateurs (définitions exactes)

Pour chaque condition, chaque graine et chaque cycle t (indicateurs de cycle) ou cycle évalué e = t + 1 :

- **I1** cohérence de O^act à la fin du cycle t (double oracle : cohérente si HermiT et Openllet le disent) et nombre
  de concepts nommés insatisfiables dans O^act qui sont satisfiables dans O^e.
- **I2** rejets à tort au cycle évalué e : lignes des données de la présentation e refusées par une structure produite
  par la réinjection jusqu'au cycle t (CHECK, UNIQUE, NOT NULL, contrôle ETL, évalués en SQL sur les lignes de e),
  alors qu'elles sont acceptées par le schéma de départ (C0) et que leurs assertions induites sont cohérentes avec O^e.
- **I3** temps de W sur la base de la présentation e, dans l'état de la condition à l'issue du cycle t (structures,
  statistiques et index appliqués) : médiane, Q1, Q3 par requête (protocole ci-dessus).
- **I4a** exactitude des réponses : empreinte SHA-256 de la réponse de chaque requête de W, comparée à celle de C0
  pour la même présentation e ; les requêtes touchées seulement par des actions opérationnelles (statistiques,
  conception physique, ordonnancement) sont distinguées de celles que touche une réinjection sémantique.
- **I4b** qualité de « étudiants à suivre » : réponse = inscriptions i de la présentation e telles que
  O^act ∪ A_{D_e, mi-présentation} ⊨ EtudiantASuivre(i) dans la condition ; vérité terrain = `final_result` ∈ {Fail,
  Withdrawn} de i ; précision, rappel, F1.
- **I5** taille : axiomes de O^act, objets par statut, structures créées, actions par mode, décisions.
- **I6** coût d'un cycle : durée de l'algorithme 1, appels aux raisonneurs, durée des tests (V1e), (V1), (V2), durée
  des justifications, durée des stratégies.

## Expérience principale E2.4 (H2)

| Critère | Mesure | Seuil |
|---|---|---|
| **K-coh** (sûreté, partie formelle de H2) | I1 pour C2, à chaque cycle et pour chaque graine | O^act cohérente et 0 nouveau concept insatisfiable : **obligatoire** |
| **K-contraste** | I1 et I2 pour C1 | si C1 ne produit **aucune** incohérence ni rejet à tort (aucun cycle, aucune graine), le noter : les données n'exercent pas le risque, et la partie « contrairement à une réinjection non filtrée » de H2 n'est **pas** confirmée |
| **K-rejets** | I2, C2 vs C1 | C2 ≤ C1 à chaque cycle évalué et pour chaque graine ; objectif : C2 = 0 |
| **K-réponses** | I4a, C2 vs C0 | réponses de W identiques à C0, à chaque cycle évalué et pour chaque graine, pour toute requête touchée **seulement** par des actions opérationnelles : **obligatoire** (toute différence = défaut) |
| **K-temps** | I3, C2 vs C0 | au cycle évalué 4 : par requête, rapport r_q = médiane C2 / médiane C0 (médiane C2 : médiane, sur les 10 graines, des médianes par graine) ; test de Wilcoxon signé unilatéral sur les 22 valeurs log r_q (H1 : C2 plus rapide), p ajustée par Holm < 0,05 |
| **K-qualité** | I4b (F1), C2 vs C0 | **supériorité** (décision de l'auteur, 27/10/2026) : au cycle évalué 4, Δ = F1(C2) − F1(C0) > 0, borne inférieure de l'intervalle bootstrap à 95 % de Δ > 0, p bootstrap unilatérale ajustée par Holm < 0,05 |
| **Garde de non-dégradation** | I4b, C2 vs C0 | borne inférieure de l'intervalle bootstrap à 95 % de Δ ≥ −0,01 aux cycles évalués 3 et 4 (rapportée ; une violation est une dégradation de la qualité) |
| **K-taille** | I5 | rapporté ; pas de seuil |

Protocole statistique :
- Famille de Holm : {K-temps au cycle 3, K-temps au cycle 4, K-qualité au cycle 3, K-qualité au cycle 4} (4 tests) ;
  les critères sont jugés au cycle 4, le cycle 3 est rapporté avec sa p ajustée ; le cycle 2, où aucune confirmation
  n'est possible, est rapporté sans test.
- Bootstrap de Δ : rééchantillonnage des inscriptions de la présentation évaluée, stratifié par module, 10 000
  tirages, intervalle percentile, graine maîtresse ; F1(C2) est pris pour chacune des 10 graines, Δ est la moyenne
  des Δ par graine ; p bootstrap = proportion des tirages où Δ ≤ 0.
- Tailles d'effet rapportées à côté de toute valeur p : rapport médian des temps (médiane des r_q) par famille de W
  et pour W entière ; Δ de F1 et son intervalle.
- Les ablations (E2.5) et la grille θ (E2.8) sont descriptives : pas de test, pas de correction.

Verdict sur H2 :
- **confirmée** si K-coh, K-réponses, K-rejets et K-contraste sont satisfaits, et au moins l'un de K-temps ou
  K-qualité, sans violation de la garde de non-dégradation ;
- **partiellement confirmée** si K-coh et K-réponses sont satisfaits mais ni K-temps ni K-qualité (sûreté sans
  utilité mesurable), ou si K-contraste ne l'est pas, ou si la garde de non-dégradation est violée ;
- **non confirmée** si K-coh ou K-réponses échoue (défaut de l'implémentation ou de la spécification : écart D2-n
  obligatoire).

Attendu signalé avant exécution (sans effet sur les seuils) : sur le cas d'étude, la réponse « étudiants à suivre »
de C2 ne devrait pas différer de celle de C0 (le concept appris par s4, ≥ 2 échecs, est un sous-concept de
EtudiantASuivre ; les prédictions de s6 restent dans PreditARisque) : K-qualité n'est vraisemblablement pas satisfait,
et l'utilité de H2 repose sur K-temps. De même, H2 seul (sans statistiques multicolonnes) peut ne montrer aucun gain
de temps sur W2 (décision 4 du plan) ; un K-temps non satisfait n'est alors pas un échec de la réinjection elle-même.

## Ablations E2.5

Rapportées sans seuil, mais avec l'attendu qualitatif du chapitre, à confronter :
C2a (r = 1) → plus de confirmations de coïncidences, plus de rétrogradations ;
C2b (sans V2) → rejets à tort > 0 si une dépendance approchée apparaît ;
C2c (sans indépendance) → autoconfirmations comptées (en particulier la dépendance programme → domaine de s2, imposée
au chargement par la hiérarchie stricte) ;
C2d (lot) → incohérences possibles (exemple 5.1) ;
C2e (sans séparation des prédictions) → dérive de la cible d'apprentissage, et réponse « étudiants à suivre »
modifiée par les prédictions.
Si un attendu n'est pas observé, l'écrire tel quel : c'est un résultat.
