# Rapport E3G2

Produit par `results/G2/rapport-E3G2/generer_rapport_e3g2.py` à partir de `results/G2/E3G2-verdict.json`, de `results/G2/E3G2-Q4v.json` et des sorties des runs. Aucun chiffre n'est saisi à la main. Aucun référentiel n'est lu.

## Verdict et critères

**H3 : partiellement confirmée** au regard des critères gelés (commit fdd9a2b).

| Critère | Statut |
|---|---|
| K3-sûreté | satisfait |
| K3-exercice | satisfait |
| K3-budget | non satisfait |
| K3-gain (principal) | une seule comparaison satisfaite |
| K3-stab | satisfait |
| K3-S0 | satisfait |
| K3-V | descriptif |

## Campagne

- 155 runs, 13 conditions, scénarios S0, S2, S4, 16 cycles ; indicateurs lus sur les cycles 9 à 16.
- Commit des runs : 1c175f9 ; critères gelés au commit fdd9a2b ; runs à arbre modifié : 0.
- Référentiels dont l'empreinte a été vérifiée par le verdict : 155.
- Paires (scénario, graine) : 15, sur 7 combinaisons distinctes de données et d'ontologie et 6 jeux de données distincts : sous S0 et S4, les graines ne diffèrent que par l'apprentissage, et S4 reprend les données de S0.

| Condition | Runs |
|---|---|
| M4 | 15 |
| M1 | 15 |
| M3 | 15 |
| A/A | 15 |
| sans O | 15 |
| sans Q | 15 |
| sans B | 15 |
| sans G | 15 |
| sans V | 15 |
| sans R | 5 |
| sans A | 5 |
| sans D | 5 |
| sans M | 5 |

## K3-exercice

Statut : **satisfait**.

- K3-exercice est porté par un seul objet, `s2-1-1`, motif domainConflict, concept Programme, sur les 15 runs de M4. Il est arrêté dès le cycle 1.
- Conflits des cycles 9 à 16 : 15 runs sur 15, 1 objet (s2-1-1).
- Durcissements : 10 sur les 10 runs de S2 et de S4 ; 5 sous S0, sans dérive injectée.

| Run | Objets | Motif : objet (cycles) | Concepts | Durcissements | Conflits 9 à 16 |
|---|---|---|---|---|---|
| S0-M4-g0 | s2-1-1 | domainConflict : s2-1-1 (1, 11) | Programme | 1 | s2-1-1 |
| S0-M4-g1 | s2-1-1 | domainConflict : s2-1-1 (1, 10, 16) | Programme | 1 | s2-1-1 |
| S0-M4-g2 | s2-1-1 | domainConflict : s2-1-1 (1, 10, 16) | Programme | 1 | s2-1-1 |
| S0-M4-g3 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S0-M4-g4 | s2-1-1 | domainConflict : s2-1-1 (1, 11) | Programme | 1 | s2-1-1 |
| S2-M4-g15 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S2-M4-g16 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S2-M4-g17 | s2-1-1 | domainConflict : s2-1-1 (1, 10, 15) | Programme | 1 | s2-1-1 |
| S2-M4-g18 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S2-M4-g19 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S4-M4-g0 | s2-1-1 | domainConflict : s2-1-1 (1, 11) | Programme | 1 | s2-1-1 |
| S4-M4-g1 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S4-M4-g2 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S4-M4-g3 | s2-1-1 | domainConflict : s2-1-1 (1, 10) | Programme | 1 | s2-1-1 |
| S4-M4-g4 | s2-1-1 | domainConflict : s2-1-1 (1, 11) | Programme | 1 | s2-1-1 |

## K3-budget

Statut : **non satisfait**.

- Coût cumulé de M4, maintenance comprise : 1,18 à 1,32 fois T·B ; limite 1,10 fois T·B. Runs sous la limite : 0 sur 15.
- Sans la maintenance : 0,56 à 0,68 fois T·B. Part de la maintenance dans le coût : 0,45 à 0,56.
- Aucun run de M4 ne tient la limite.
- Sans la maintenance, tous les runs de M4 tiendraient la limite.
- Au second essai à blanc (cycles 1 à 8, commit ff49188), le coût de M4 valait déjà 1,22 et 1,16 fois T·B avec la maintenance, 0,63 et 0,62 sans. Le seuil a été gardé au gel (lecture de D5-31).

| Run | Stratégies | Maintenance | Total | Limite | Total / T·B | Sans maintenance / T·B |
|---|---|---|---|---|---|---|
| S0-M4-g0 | 115,78 | 144,52 | 260,30 | 217,83 | 1,31 | 0,58 |
| S0-M4-g1 | 131,48 | 118,49 | 249,97 | 217,83 | 1,26 | 0,66 |
| S0-M4-g2 | 129,81 | 119,82 | 249,63 | 217,83 | 1,26 | 0,66 |
| S0-M4-g3 | 117,52 | 143,19 | 260,71 | 217,83 | 1,32 | 0,59 |
| S0-M4-g4 | 115,78 | 144,52 | 260,30 | 217,83 | 1,31 | 0,58 |
| S2-M4-g15 | 112,91 | 121,16 | 234,07 | 217,83 | 1,18 | 0,57 |
| S2-M4-g16 | 115,81 | 138,51 | 254,33 | 217,83 | 1,28 | 0,58 |
| S2-M4-g17 | 134,38 | 111,14 | 245,52 | 217,83 | 1,24 | 0,68 |
| S2-M4-g18 | 114,35 | 127,16 | 241,52 | 217,83 | 1,22 | 0,58 |
| S2-M4-g19 | 112,91 | 121,16 | 234,07 | 217,83 | 1,18 | 0,57 |
| S4-M4-g0 | 110,62 | 139,18 | 249,80 | 217,83 | 1,26 | 0,56 |
| S4-M4-g1 | 123,16 | 115,15 | 238,31 | 217,83 | 1,20 | 0,62 |
| S4-M4-g2 | 121,50 | 116,48 | 237,98 | 217,83 | 1,20 | 0,61 |
| S4-M4-g3 | 112,18 | 144,52 | 256,70 | 217,83 | 1,30 | 0,57 |
| S4-M4-g4 | 110,62 | 139,18 | 249,80 | 217,83 | 1,26 | 0,56 |

## K3-gain

Statut : **une seule comparaison satisfaite** (comparaisons satisfaites : M1).

- M4 contre M1 : médiane des écarts +29,48, moyenne +30,65 ; 15 écarts positifs et 0 négatifs sur 15 paires ; Wilcoxon sur 15 écarts non nuls, W+ = 120, p = 3,05 × 10^-5, p corrigée (Holm) = 6,10 × 10^-5 ; comparaison satisfaite.
- M4 contre M3 : médiane des écarts -11,94, moyenne -11,11 ; 0 écarts positifs et 15 négatifs sur 15 paires ; Wilcoxon sur 15 écarts non nuls, W+ = 0, p = 1,000, p corrigée (Holm) = 1,000 ; comparaison non satisfaite.
- Les 15 écarts contre M3 sont négatifs.
- Plancher A/A : 4,67 (médiane des écarts absolus entre M4 et sa réplique, sur 15 paires).

| Paire | M4 | M1 | M3 | A/A | M4 − M1 | M4 − M3 | |M4 − A/A| |
|---|---|---|---|---|---|---|---|
| S0-g0 | 48,91 | 9,34 | 59,97 | 37,09 | +39,56 | -11,06 | 11,81 |
| S0-g1 | 35,79 | 9,34 | 43,48 | 41,60 | +26,45 | -7,69 | 5,81 |
| S0-g2 | 38,82 | 9,34 | 43,99 | 43,00 | +29,48 | -5,17 | 4,18 |
| S0-g3 | 38,93 | 9,34 | 52,09 | 42,94 | +29,58 | -13,17 | 4,01 |
| S0-g4 | 47,54 | 9,34 | 52,40 | 40,66 | +38,20 | -4,86 | 6,88 |
| S2-g15 | 27,17 | 1,37 | 48,08 | 28,60 | +25,80 | -20,90 | 1,43 |
| S2-g16 | 30,71 | 1,37 | 44,62 | 21,76 | +29,34 | -13,91 | 8,95 |
| S2-g17 | 27,38 | 1,75 | 39,80 | 30,40 | +25,63 | -12,42 | 3,02 |
| S2-g18 | 25,72 | 1,37 | 39,02 | 24,63 | +24,35 | -13,30 | 1,10 |
| S2-g19 | 28,60 | 1,37 | 51,61 | 23,64 | +27,23 | -23,01 | 4,96 |
| S4-g0 | 47,35 | 9,34 | 59,97 | 38,70 | +38,01 | -12,62 | 8,65 |
| S4-g1 | 37,40 | 9,34 | 43,48 | 42,83 | +28,06 | -6,08 | 5,43 |
| S4-g2 | 40,05 | 9,34 | 43,99 | 43,00 | +30,71 | -3,93 | 2,95 |
| S4-g3 | 40,16 | 9,34 | 52,09 | 44,17 | +30,82 | -11,94 | 4,01 |
| S4-g4 | 45,81 | 9,34 | 52,40 | 41,14 | +36,47 | -6,60 | 4,67 |

## K3-stab

Statut : **satisfait** (non-infériorité, borne -0,05).

- Q3, M4 contre M1 : moyenne des écarts -0,020, intervalle à 95 % [-0,023 ; -0,017] sur 15 paires.
- Q3, M4 contre M3 : moyenne des écarts +0,010, intervalle à 95 % [+0,006 ; +0,015] sur 15 paires.

## K3-S0

Statut : **satisfait**.

- Q4v sous S0, M4 contre M1 : moyenne des écarts +32,65, intervalle à 95 % [+28,29 ; +37,27] sur 5 paires ; borne -0,02.
- Lecture du verdict : borne d'E3, où Q4 était une proportion, appliquée telle qu'écrite à Q4v, qui est un volume : décalage d'échelle noté, seuil inchangé (D5-38, décision de l'auteur du 08/11/2026).

## K3-V (descriptif)

Médianes des écarts appariés, sans V moins M4, sur 15 paires : Q4v +3,33, Q3 +0,001, Q6a +0,000, Q6b +0,000.

Règle des critères : Q4v et C_val ne sont pas indépendants ; un gain qui disparaît sans le lot V se rapporte comme tel.

## Méthodes : indicateurs et coût

Lecture des critères : Q4v compte un volume ; l'écart contre M1 se lit avec le coût et le nombre de stratégies de chaque méthode.

- Stratégies exécutées par cycle, cycles 9 à 16 : M4 3,45 ; M1 3,00 ; M3 3,93.
- Coût total médian rapporté à T·B : M4 1,26 ; M1 0,69 ; M3 1,21.
- Graines où Q4v sous S4 est égal, à l'identique, à Q4v sous S0 : M4 0 sur 5 ; M1 5 sur 5 ; M3 5 sur 5 ; A/A 1 sur 5.
- Valeurs distinctes de Q4v sur les runs de chaque méthode : M4 15 sur 15 ; M1 3 sur 15 ; M3 10 sur 15 ; A/A 14 sur 15.

| Méthode | Scénario | Q4v (médiane) | Q3 | Q6a | Q6b |
|---|---|---|---|---|---|
| M4 | S0 | 38,93 | 0,820 | 0,485 | 0,253 |
| M4 | S2 | 27,38 | 0,815 | 0,457 | 0,264 |
| M4 | S4 | 40,16 | 0,814 | 0,471 | 0,253 |
| M1 | S0 | 9,34 | 0,838 | 0,485 | 0,367 |
| M1 | S2 | 1,37 | 0,832 | 0,457 | 0,158 |
| M1 | S4 | 9,34 | 0,838 | 0,471 | 0,367 |
| M3 | S0 | 52,09 | 0,810 | 0,485 | 0,348 |
| M3 | S2 | 44,62 | 0,797 | 0,457 | 0,338 |
| M3 | S4 | 52,09 | 0,810 | 0,471 | 0,348 |
| A/A | S0 | 41,60 | 0,817 | 0,485 | 0,243 |
| A/A | S2 | 24,63 | 0,820 | 0,457 | 0,267 |
| A/A | S4 | 42,83 | 0,817 | 0,471 | 0,222 |

| Méthode | Scénario | Stratégies par cycle | Coût des stratégies | Maintenance | Total | Total / T·B |
|---|---|---|---|---|---|---|
| M4 | S0 | 3,55 | 117,52 | 143,19 | 260,30 | 1,31 |
| M4 | S2 | 3,05 | 114,35 | 121,16 | 241,52 | 1,22 |
| M4 | S4 | 3,75 | 112,18 | 139,18 | 249,80 | 1,26 |
| M1 | S0 | 3,00 | 118,76 | 14,02 | 132,78 | 0,67 |
| M1 | S2 | 3,00 | 118,76 | 22,03 | 140,79 | 0,71 |
| M1 | S4 | 3,00 | 118,76 | 14,02 | 132,78 | 0,67 |
| M3 | S0 | 4,03 | 120,90 | 113,15 | 239,70 | 1,21 |
| M3 | S2 | 3,75 | 124,45 | 123,83 | 244,26 | 1,23 |
| M3 | S4 | 4,03 | 120,90 | 113,15 | 239,70 | 1,21 |
| A/A | S0 | 3,55 | 118,48 | 133,17 | 252,39 | 1,27 |
| A/A | S2 | 2,88 | 112,91 | 125,83 | 238,74 | 1,21 |
| A/A | S4 | 3,75 | 113,13 | 139,18 | 251,25 | 1,27 |

## Stratégies exécutées

Cycles où chaque stratégie est exécutée, cumulés sur les runs de la méthode.

| Stratégie | M4 1–8 | M4 9–16 | M1 1–8 | M1 9–16 | M3 1–8 | M3 9–16 | A/A 1–8 | A/A 9–16 |
|---|---|---|---|---|---|---|---|---|
| s1a | 120 | 49 | 120 | 120 | 114 | 61 | 115 | 48 |
| s1b | 120 | 55 | 0 | 0 | 120 | 73 | 116 | 59 |
| s2 | 15 | 18 | 0 | 0 | 55 | 28 | 15 | 16 |
| s3 | 120 | 65 | 0 | 0 | 119 | 79 | 120 | 61 |
| s4a | 109 | 51 | 120 | 120 | 85 | 54 | 108 | 47 |
| s4b | 106 | 46 | 0 | 0 | 85 | 54 | 107 | 44 |
| s5 | 120 | 90 | 0 | 0 | 119 | 81 | 120 | 88 |
| s6a | 74 | 23 | 120 | 120 | 61 | 17 | 73 | 23 |
| s6b | 75 | 17 | 0 | 0 | 70 | 25 | 73 | 21 |
| Ensemble | 859 | 414 | 360 | 360 | 828 | 472 | 847 | 407 |

## Chaîne de politiques et capteur

- Cycles passés en position 3 sous M4 : 3 à 8 par run. M3 : au plus 0 ; A/A : au plus 8.
- Paires dont les alarmes diffèrent d'une méthode à l'autre : 0.
- S0 : alarmes aux cycles 12, 15, sur 5 runs de M4 sur 5 ; 0 avant c*.
- S2 : alarmes aux cycles 9, 12, 13 dont une au cycle c* = 9, sur 5 runs de M4 sur 5 ; 0 avant c*.
- S4 : aucune alarme sur les 5 runs de M4.

Asymétrie avec le lot D (D5-24) : le lot D retire une règle sur la borne de Wilson de sa précision cumulée ; Q4v la juge sur la précision brute de chaque fenêtre. Près du seuil, le lot D est plus sévère.

| Run | Alarmes | Positions 1–16 | Cycles en position 3 | Durcissements | Oubli accéléré |
|---|---|---|---|---|---|
| S0-M4-g0 | 12, 15 | 2222222222222333 | 3 | 1 | 12, 13, 15, 16 |
| S0-M4-g1 | 12, 15 | 2222222233333333 | 8 | 1 | 12, 13, 15, 16 |
| S0-M4-g2 | 12, 15 | 2222222233333333 | 8 | 1 | 12, 13, 15, 16 |
| S0-M4-g3 | 12, 15 | 2222222233333333 | 8 | 1 | 12, 13, 15, 16 |
| S0-M4-g4 | 12, 15 | 2222222222222333 | 3 | 1 | 12, 13, 15, 16 |
| S2-M4-g15 | 9, 12, 13 | 2222222233333333 | 8 | 1 | 9, 10, 12, 13, 14 |
| S2-M4-g16 | 9, 12, 13 | 2222222233333333 | 8 | 1 | 9, 10, 12, 13, 14 |
| S2-M4-g17 | 9, 12, 13 | 2222222233333333 | 8 | 1 | 9, 10, 12, 13, 14 |
| S2-M4-g18 | 9, 12, 13 | 2222222233333333 | 8 | 1 | 9, 10, 12, 13, 14 |
| S2-M4-g19 | 9, 12, 13 | 2222222233333333 | 8 | 1 | 9, 10, 12, 13, 14 |
| S4-M4-g0 | aucune | 2222222222222333 | 3 | 1 | aucun |
| S4-M4-g1 | aucune | 2222222233333333 | 8 | 1 | aucun |
| S4-M4-g2 | aucune | 2222222233333333 | 8 | 1 | aucun |
| S4-M4-g3 | aucune | 2222222233333333 | 8 | 1 | aucun |
| S4-M4-g4 | aucune | 2222222222222333 | 3 | 1 | aucun |

| Scénario | Runs de M4 | Runs avec alarme | Cycles d'alarme | Alarmes avant c* | Séries en alarme |
|---|---|---|---|---|---|
| S0 | 5 | 5 | 12, 15 | 0 | EtudiantASuivre, EtudiantActif |
| S2 | 5 | 5 | 9, 12, 13 | 0 | Decrocheur, EtudiantASuivre, EtudiantActif |
| S4 | 5 | 0 | aucun | 0 | aucune |

## Validité par sorte et lot D

| Méthode | Règles à exceptions valides / évaluées | Statistiques valides / évaluées | Jugements du lot D (9–16) | Retraits du lot D (9–16) |
|---|---|---|---|---|
| M4 | 812 / 905 | 1084 / 1228 | 585 | 5 |
| M1 | 502 / 595 | 0 / 0 | 375 | 5 |
| M3 | 816 / 909 | 1295 / 1493 | 591 | 5 |
| A/A | 808 / 895 | 1118 / 1226 | 573 | 5 |

## Prédictions (hors Q4v)

| Méthode | Scénario | Précision | Produites par run (9–16) | Confirmées par run (9–16) |
|---|---|---|---|---|
| M4 | S0 | 0,674 | 16,2 | 2,4 |
| M4 | S2 | 0,692 | 15,8 | 5,4 |
| M4 | S4 | 0,674 | 6,4 | 2,4 |
| M1 | S0 | 0,734 | 39,0 | 32,0 |
| M1 | S2 | 0,476 | 39,0 | 6,0 |
| M1 | S4 | 0,734 | 39,0 | 32,0 |
| M3 | S0 | 0,653 | 11,8 | 10,6 |
| M3 | S2 | 0,716 | 14,4 | 9,2 |
| M3 | S4 | 0,653 | 11,8 | 10,6 |
| A/A | S0 | 0,702 | 14,8 | 2,6 |
| A/A | S2 | 0,703 | 14,4 | 2,8 |
| A/A | S4 | 0,710 | 7,8 | 1,2 |

## Ablations (descriptif)

Ablations exercées : 8 sur 9.
- Non exercées : sans A (décisions identiques à celles de M4).
- Réserve sur sans G : sans le lot G, le coût observé est le nombre d'appels au raisonneur, qui peut varier d'un appel d'un run à l'autre (D5-32, D5-35 ; décision de l'auteur du 08/11/2026 : « Oui, poursuivre ») : la sélection de l'ablation « sans G » en dépend.

| Ablation | Scénarios | Runs | Statut | Décisions ≠ M4 | ΔQ4v médiane | ΔQ4v étendue | ΔQ3 médiane | Cycles en position 3 |
|---|---|---|---|---|---|---|---|---|
| sans O | S0, S2, S4 | 15 | exercée | 111 à 289 | -0,63 | -5,97 à +6,06 | -0,002 | 3 à 8 |
| sans Q | S0, S2, S4 | 15 | exercée | 239 à 375 | +4,19 | -5,91 à +25,30 | -0,008 | 0 à 8 |
| sans B | S0, S2, S4 | 15 | exercée | 351 à 430 | -23,82 | -34,67 à -2,54 | +0,067 | 0 |
| sans G | S0, S2, S4 | 15 | exercée | 335 à 382 | -4,55 | -10,64 à -1,92 | -0,003 | 8 |
| sans V | S0, S2, S4 | 15 | exercée | 68 à 251 | +3,33 | -3,94 à +18,63 | +0,001 | 0 à 8 |
| sans R | S2 | 5 | exercée | 335 à 381 | -8,14 | -10,78 à -1,34 | +0,054 | 0 à 2 |
| sans A | S2 | 5 | non exercée | 0 | +0,00 | +0,00 à +0,00 | +0,000 | 8 |
| sans D | S2 | 5 | exercée | 23 à 202 | +0,55 | -1,61 à +11,81 | -0,003 | 3 à 7 |
| sans M | S2 | 5 | exercée | 244 à 310 | -2,73 | -7,06 à -1,37 | -0,017 | 8 |

## Durées

- 155 runs, 53,5 h de calcul cumulé, 18,1 h de mur.

| Condition | Runs | Médiane (s) | Min. (s) | Max. (s) | Total (h) |
|---|---|---|---|---|---|
| M4 | 15 | 993 | 575 | 2389 | 4,7 |
| M1 | 15 | 1680 | 1020 | 2828 | 7,4 |
| M3 | 15 | 1235 | 592 | 2449 | 5,6 |
| A/A | 15 | 1015 | 564 | 2444 | 4,8 |
| sans O | 15 | 910 | 674 | 1519 | 4,0 |
| sans Q | 15 | 854 | 637 | 1879 | 3,8 |
| sans B | 15 | 845 | 575 | 1584 | 3,8 |
| sans G | 15 | 1951 | 1161 | 4339 | 9,0 |
| sans V | 15 | 859 | 505 | 1582 | 4,1 |
| sans R | 5 | 764 | 696 | 2601 | 1,6 |
| sans A | 5 | 1270 | 775 | 1892 | 1,8 |
| sans D | 5 | 1418 | 1200 | 2001 | 2,0 |
| sans M | 5 | 419 | 379 | 1084 | 0,8 |

## Compléments descriptifs (demande du 19/11/2026)

- M4 − M1, par scénario : S0 : médiane +29,58, moyenne +32,65 (5 paires) ; S2 : médiane +25,80, moyenne +26,47 (5 paires) ; S4 : médiane +30,82, moyenne +32,81 (5 paires). Sur les seules paires de S0 et de S2 (10) : Wilcoxon unilatéral du script de verdict, 10 écarts non nuls, W+ = 55, p brute = 9,77 × 10^-4 (descriptif).
- M4 − M3, par scénario : S0 : médiane -7,69, moyenne -8,39 (5 paires) ; S2 : médiane -13,91, moyenne -16,71 (5 paires) ; S4 : médiane -6,60, moyenne -8,23 (5 paires). Sur les seules paires de S0 et de S2 (10) : Wilcoxon unilatéral du script de verdict, 10 écarts non nuls, W+ = 0, p brute = 1,000 (descriptif).
- Sans V : Q4v plus haut que M4 sur 13 paires sur 15, plus bas sur 2.
- Position 3 (ablations hors sans B et sans R) : 13 exécutions passent moins de cycles en position 3 que M4, dont 11 avec un Q4v plus haut ; 10 en passent plus, dont 10 avec un Q4v plus bas ; 52 autant.
- Coûts a priori du catalogue : 9 stratégies, somme 11,54, pour B = 12,3768.
- M3 : 15 exécutions sur 15 au-delà de 1,10 fois T·B, de 1,15 à 1,32 fois T·B. Coût par cycle : `plot-e3g2-maintenance.dat` (médianes).
- Règle de réglage (M4) : 15 durcissements, aux cycles 8 (11), 13 (4) ; 0 relâchement. Détail : `tab-e3g2-reglage.tex`, séries `plot-e3g2-reglage.dat`.
- Objets évaluables par cycle (e_t), médiane sur les exécutions et les cycles 9 à 16 : M4 8,0 ; M1 3,0 ; M3 11,5 ; A/A 8,0. Séries : `plot-e3g2-evaluables.dat`.

E3, génération 1 (`results/E3/E3.3-runs.csv`, réplique 0) : Q4 (objets évalués), médianes sur 10 graines.

| Scénario | M1 | M3 | M4 | F3 | F6 |
|---|---|---|---|---|---|
| S0 | 1,000 (47) | 0,917 (181) | 0,928 (225,5) | 1,000 (108) | 1,000 (108) |
| S1 | 0,511 (47) | 0,897 (179) | 0,823 (241,5) | 1,000 (108) | 1,000 (108) |
| S2 | 0,390 (41) | 0,927 (178,5) | 0,832 (238) | 1,000 (108) | 1,000 (108) |
| S3 | 0,488 (41) | 0,926 (176) | 0,844 (237,5) | 1,000 (108) | 1,000 (108) |
| S4 | 1,000 (47) | 0,928 (181) | 0,928 (225,5) | 1,000 (108) | 1,000 (108) |
| S5 | 1,000 (47) | 0,865 (185,5) | 0,884 (248) | 1,000 (108) | 1,000 (108) |

- E3.4 (ablations d'E3, génération 1) : 5 graines par variante et par scénario (`variants.*.byScenario.*.n` ; référence : « M4 d'E3.3, graines 0 à 4 »).

## Lectures à garder avec le verdict

- Le verdict d'E3, génération 1, sur 620 runs, était « partiellement confirmée » (`results/E3/E3.3-principale.json`).
- H3 parle de connaissances plus cohérentes et plus stables, à coût comparable. Le critère principal d'E3G2 porte sur la validité prospective (Q4v) ; la stabilité n'est testée qu'en non-infériorité.
- Les paires de S0 et de S4 ne diffèrent que par l'apprentissage, et S4 reprend les données de S0 : les nombres de combinaisons distinctes de données et d'ontologie et de jeux de données distincts sont rapportés avec les tests.
- Q4v et le signal de validité différée de M4 (lot V) ne sont pas indépendants.
- Lectures du texte gelé retenues par le script de verdict : D5-38. Scénario S4 de la génération 2 : D5-39.
- Un seul raisonneur (HermiT, D5-18) ; un seul jeu de données ; dérives synthétiques.
