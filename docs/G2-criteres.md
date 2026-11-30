# Critères de la génération 2 : proposition à valider

**Gelés le 06/11/2026**, après validation de l'auteur (décisions 1 à 6 de la section 6). Ce fichier est commité seul, avant toute campagne ; toute modification ultérieure est un écart D5-n, avec l'ancien et le nouveau texte.
Réglage : `results/G2/G2.5.json`, sur les cycles 1 à 8 (2013) seulement, sous la garde `g2.lastCycle = 8`.
Section 4 (E3G2) révisée le 08/11/2026, avant toute exécution d'E3G2 : écart D5-26. K3-exercice et la lecture de K3-budget fixés le 08/11/2026, après le premier essai à blanc d'E3G2 et avant le gel : écart D5-31. Section 4 gelée le 08/11/2026 sur le second essai à blanc d'E3G2 (`ff49188`) : écart D5-36.

## 1. Éléments figés

| Élément | Valeur |
|---|---|
| Ontologie | `spec/ontologie-g2.ofn`, empreinte dans `spec/ontologie-g2.sha256` |
| Spécification | `spec/corrections-g2.md` |
| Paramètres | `config/g2.json` : seuils par famille, q_min^f, seuil de validité 0,66, coût, budget, D = 3, w_val = 0,3 |
| Règle des seuils | θ_acc de la position 2 = médiane de q de la famille sur 2013 ; θ_rej = θ_acc − 0,35 ; positions 1 et 3 comme la chaîne d'E3 |
| Évaluation | Indicateurs principaux sur les cycles 9 à 16 (2014) |
| Graines | S2 : données 10 à 14, neuves ; S0 et S4 : graines d'apprentissage 0 à 4 |
| Tests | Holm à α = 0,05 ; effet supérieur au plancher A/A |
| Oracles | HermiT et Openllet ; Openllet limité à 30 s sur la cohérence avec l'ABox, cas interrompus comptés par run (D5-14) |

`w_val` n'est pas réglé : huit cycles et un délai de trois cycles ne permettent pas de l'estimer. La valeur 0,3 est un choix a priori.

## 2. Règle commune de verdict

Les clauses s'examinent dans l'ordre : **non confirmée** si K-sûreté échoue ; **non confirmée** si le critère principal échoue ; **confirmée** si tous les critères obligatoires sont satisfaits ; **partiellement confirmée** sinon. Un mécanisme sans décision est « non exercé », ni succès ni échec.

## 3. E2 génération 2 (H2)

Proposition : E2G2 tourne sur `E3Run`, 16 fenêtres, méthode M0, et non sur le lanceur à 4 cycles d'E2 (décision 2).

| Condition | Définition |
|---|---|
| C0 | Sans réinjection |
| C1 | Réinjection non filtrée |
| C2 | Lots C, O, Q, B |
| Ablations | C2 sans O, sans Q, sans B, sans C |
| A/A | C2 à graine d'apprentissage différente, pour le plancher de bruit |

Soit 8 conditions × 5 graines = 40 runs (décision 4). L'ABox de la génération 2 ne contient pas d'individu de famille d'activité (décision 1) : ces concepts et leurs disjonctions sont dans l'ontologie, sans instance.

| Critère | Mesure | Seuil |
|---|---|---|
| **K2-sûreté** | Nouveaux concepts insatisfiables, C2 ; O^act ∪ A_t cohérente à chaque cycle de C2 évalué par Q6 | 0 et cohérente sur tous les runs ; C1 > 0, sinon le test est sans objet |
| **K2-exercice** | Motifs de conflit distincts, C2 | Au moins 2 parmi `domainConflict`, `dataConflict`, `acquiredConflict` |
| **K2-qualité** (principal) | Q6u sur 2014, C2 contre C0, sous la même ontologie | Écart > 0, Holm, supérieur au plancher A/A |
| **K2-temps** (principal) | W sur PostgreSQL 18, états C2 et C0 de fin de 2013J et de fin de 2014B, évalués sur 2014B et 2014J | Par requête, r_q = médiane C2 / médiane C0 ; Wilcoxon signé unilatéral sur les 22 log r_q, Holm < 0,05 ; C2 plus rapide que C0 d'un effet supérieur à l'écart entre C2 et A/A |
| K2-rejets | Rejets à tort | 0 ; « non exercé » si aucune structure SQL n'est produite |
| K2-causes | Effet de chaque ablation | Descriptif |

**Q6u** (D5-13) : F1, moyen sur les cycles 9 à 16 dont la vérité est définie, de l'ensemble des étudiants signalés par le référentiel au cycle t : instances d'`EtudiantASuivre` déduites (Q6a), réunies aux individus des prédictions confirmées à la fin de t (Q6b). La vérité est celle de Q6 : « à suivre à la fenêtre suivante ». Q6u se recalcule après la campagne, à partir des référentiels et des données ; le contrôle exige de retrouver à l'identique les Q6a et Q6b enregistrés. Les prédictions n'entrent pas dans `EtudiantASuivre` : la séparation est préservée.

Le gain dû à `Decrocheur ⊑ EtudiantASuivre` est présent sous C0 et C2 : il ne compte pas comme un gain de la réinjection.

**K2-temps** (décision 3, révisée le 06/11/2026, D5-12) : la base est PostgreSQL 18 ; les statistiques confirmées y sont appliquées par `CREATE STATISTICS`, avec les structures de la condition. Mêmes données, mêmes requêtes, ordre des conditions alterné dans une même fenêtre de temps, 1 échauffement puis 10 exécutions, réponses comparées par empreinte. La famille de Holm est {K2-temps sur 2014B, K2-temps sur 2014J, K2-qualité}.

**Verdict d'E2G2**, à la place du critère principal unique de la section 2 : *non confirmée* si K2-sûreté échoue ; *confirmée* si K2-sûreté, K2-exercice et au moins l'un de K2-temps ou K2-qualité sont satisfaits ; *partiellement confirmée* sinon. Une structure ou statistique absente rend K2-temps « sans levier », non satisfait.

## 4. E3 génération 2 (H3)

> **Révisée le 08/11/2026, avant toute exécution d'E3G2** : décisions de l'auteur du 08/11/2026 (`docs/G2-diagnostic-E3G2.md`,
> section 6) ; écart D5-26, qui cite le texte du 06/11/2026. Pour E3G2, ce qui suit prime sur la section 1 (ontologie, oracles,
> graines S2). K3-exercice et la lecture de K3-budget sont fixés le 08/11/2026 après le premier essai à blanc d'E3G2
> (`results/G2/E3G2-blanc-be5ad3d-rapport.json`), avant le gel : écart D5-31, qui cite le texte précédent.
> **Gelée le 08/11/2026** sur le second essai à blanc d'E3G2 (`ff49188`, `results/G2/E3G2-blanc-rapport.json`), décision de
> l'auteur du 08/11/2026 : écart D5-36, qui cite le texte précédent.

| Élément | Valeur |
|---|---|
| Lots | C, O, Q, B, G, V, R, A, D, M ; `g2.traces` actif (E4G2 en a besoin) |
| Oracle | HermiT seul (`oracle.single`, D5-18) |
| Ontologie | v2 : `spec/ontologie-g2-v2.ofn` (`g2.ontologie=v2`) |
| Code | `ff49188` : D5-24 à D5-35 |
| Méthodes | M4, M1, M3, témoin A/A |
| Ablations | Sans O, Q, B, G, V sur S0, S2 et S4 ; sans R, A, D, M sur S2 seulement |
| Données | S0 et S4 : graines d'apprentissage 0 à 4 ; S2 : graines de données 15 à 19, neuves (les graines 10 à 14 servent à E2G2v2) |
| Runs | 155 (135, plus 20 ablations sur S2). Le repli à 145 runs (sans R et sans D seulement sur S2) n'est pas retenu. Durée estimée sur le second essai à blanc : 21 à 39 h de mur avec 3 processus ; 0,6 à 1,1 Go de référentiels compressés, plus 4,6 Go de copies H2 |
| Réglage | Sur 2013 seulement (`g2.lastCycle = 8`), sur le code ci-dessus : coefficients de coût et budget seulement ; q_min seulement s'il dépend des coûts ; seuils de famille inchangés (décision 5 de `docs/G2-criteres-v2.md`). Valeurs : clé `e3g2` de `config/g2.json`, lue sous le lot G seulement (D5-28, D5-29) : a_L = 3,30·10⁻⁶, a_V = 0,334, a_J = 3,34, coûts a priori de `results/G2/E3G2-reglage.json`, B = 12,3768 (`results/G2/E3G2-reglage-maintenance.json`) |
| Essai à blanc | M4, M1, M3, A/A sur S0, graines 0 et 1, 2013 : 8 runs, avant le gel ; ses runs M4 servent aussi au contrôle de S1 (`docs/G2-diagnostic-E4.md`). Le second essai (`ff49188`, 08/11/2026, `results/G2/E3G2-blanc-rapport.json`) fait foi ; le premier (`be5ad3d`) est archivé sous `results/G2/E3G2-blanc-be5ad3d*` |
| Ordre des campagnes | E2G2v2 (S2), puis E3G2 (155 runs), puis E2G2v2-S0 ; décision de l'auteur du 08/11/2026 : « Oui, E3G2 d'abord » ; compatible avec la décision 4 de `docs/G2-criteres-v2.md` (S0 après S2) |

| Critère | Mesure | Seuil |
|---|---|---|
| **K3-sûreté** | Q1 | 0 run non sûr |
| **K3-exercice** | Sous M4 : objets dont une décision porte un motif de conflit (`domainConflict`, `dataConflict`, `acquiredConflict`, `superseded`), quel que soit son statut ; durcissements de la chaîne (règle « durcir ») | Sur chaque run de M4 : au moins un objet arrêté pour un motif de conflit ; motifs, objets distincts, concepts et cycles rapportés. Sur l'ensemble des runs de M4 de S2 et de S4 : au moins un durcissement. Sous S0 : durcissements rapportés, sans seuil. Conflits des cycles 9 à 16 rapportés à part (descriptif). Fixé le 08/11/2026 après le premier essai à blanc (D5-31) |
| **K3-budget** | Coût proxy cumulé de M4, maintenance comprise : Σ_t (Σ_{s ∈ S_t} cost(s, t) + M_t) (C6-1, C6-2) | ≤ 1,10 × T·B sur tous les runs ; lecture fixée le 08/11/2026 (D5-31) |
| **K3-gain** (principal) | Q4v sur 2014, M4 contre M1 et M4 contre M3 : différences appariées sur les 15 paires (scénario, graine) | Wilcoxon signé exact unilatéral, Holm sur les deux comparaisons, α = 0,05 ; effet supérieur au plancher A/A ; nombre effectif de paires rapporté (sous S0 et S4, les graines ne diffèrent que par l'apprentissage) |
| K3-stab | Q3, M4 contre M1 et M3 | Non-infériorité, borne −0,05, validée le 08/11/2026, avant toute donnée |
| K3-S0 | Q4v sous S0, M4 contre M1 | Borne basse de l'IC à 95 % ≥ −0,02 |
| K3-V | Q4v, M4 contre M4 sans V, avec Q3, Q6a, Q6b | Descriptif |

Les ablations sont descriptives. Une ablation dont les décisions sont identiques à celles de M4 (sans A, inerte en 2013 à l'essai à blanc
d'E2G2v2) est rapportée « non exercée ».

**Q4v** : pour un run, Q4v = Σ_{t=9}^{16} W(v_t / e_t, e_t) · e_t. e_t est le nombre d'objets confirmés à la fin du cycle t et évaluables
sur au moins une des fenêtres t + 1 et t + 2 : règles, règles à exceptions, définitions, statistiques, structures ; ni prédictions, ni
correspondances. v_t est le nombre de ceux qui sont valides sur chaque fenêtre évaluable (règle de Q4). W est la borne basse de Wilson
(z = 1,96) ; un cycle sans objet évaluable compte 0. Une règle à exceptions est jugée comme une règle : précision ≥ 0,66 sur chaque
fenêtre, avec le décompte du lot D et de Q6r (D5-24) ; les autres statistiques gardent D3-20. Les prédictions sont rapportées à part
(précision, taux de lots confirmés), car leur granularité dépend du lot M. Q4v récompense le volume valide, et non l'inaction.

**Position durcie** : la chaîne fixe θ_acc à 1,00 pour la famille statistique en position 3. La qualité d'une règle à exceptions étant
sa stabilité (0,98 à 0,999), aucune n'y est confirmée. La chaîne est gardée, et les cycles passés en position 3 sont rapportés par run.

**Lecture de K3-gain** : Q4v et C_val ne sont pas indépendantes. Un gain qui disparaît sans le lot V se rapporte comme tel.

**Lecture de K3-budget** (gel du 08/11/2026, seuil inchangé) : au second essai à blanc (2013, S0), le coût cumulé de M4, maintenance
comprise, vaut 1,22 et 1,16 × T·B (120,6 et 114,5 pour une limite de 108,9) ; sans la maintenance, 0,63 et 0,62. La maintenance M_t
a des pics de 13 à 14 aux cycles 2, 3 et 8, au-dessus de B à elle seule, et un B plus haut laisse entrer plus de stratégies. Le
contrôleur décide vraisemblablement sur une maintenance moyenne actualisée et sur des coûts estimés, que le réalisé dépasse. Le seuil et
la lecture de D5-31 ne changent pas ; un dépassement en campagne est un résultat, rapporté avec ses causes.

**Ablation « sans G »** : sans le lot G, le coût observé d'une stratégie est son nombre d'appels au raisonneur, qui peut varier d'un
appel d'un run à l'autre (D5-32, D5-35 ; décision de l'auteur du 08/11/2026 : « Oui, poursuivre ») ; la sélection de cette ablation en
dépend. Les autres conditions ont le lot G, dont le coût proxy compte les tests demandés.

## 5. E4 génération 2 (H4)

Rejoueur mis à jour sans lire le code Java (règle 22) ; invariant `rouvertureMotivee` évalué.

| Critère | Mesure | Seuil |
|---|---|---|
| **K4-rejeu** | Décisions de gouvernance retrouvées, volet strict | 100 % |
| **K4-audit** | J1, J2, J3 sur toutes les décisions | 0 échec, sans élément tiré d'un texte |
| **K4-mutation** | Mutants détectés | 100 %, hors neutres fixés d'avance |
| K4-couverture | Questions exercées | Rapporté, QA6, QA7, QA9, QA10 visées |

Un échec de trace est distingué d'un défaut du prototype : les deux restent des échecs, avec leur cause rapportée.

## 6. Décisions de l'auteur

Toutes retenues le 06/11/2026.

| # | Décision | Retenu |
|---|---|---|
| 1 | Retirer de l'ABox les individus par famille d'activité | **Oui** : temps divisé par 4, indicateurs identiques sur le contrôle. Les concepts restent dans l'ontologie, sans instance |
| 2 | E2G2 sur 16 fenêtres avec `E3Run` | **Oui** : même machinerie qu'E3G2, écart au protocole d'E2 à consigner |
| 3 | K-temps | **Rétabli sur PostgreSQL 18**, décision de l'auteur du 06/11/2026 après le gel (D5-12) |
| 4 | 5 graines pour E2G2, et non 10 | **Oui** |
| 5 | Seuil de la famille assertion | **Garder la règle** : précision 0,83 sous M4, mais 0,58 sous M0 ; ne pas retoucher après coup |
| 6 | Bornes −0,05 (K3-stab) et −0,02 (K3-S0) | Reprises des critères d'E3 pour la seconde ; la première est à valider. **La première est validée le 08/11/2026**, avant toute donnée d'E3G2 (D5-26) |
