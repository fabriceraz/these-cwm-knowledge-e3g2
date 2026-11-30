# Critères d'E2G2 v2 (après le diagnostic) : gelés

> Projet du 07/11/2026 (D5-19). **Gelé le 08/11/2026** par l'auteur, sur le troisième essai à blanc (code `6201fc5`, sorties au commit
> `926cd49`), avant toute campagne E2G2v2 ou E2G2v2-S0. Les critères d'E2G2 (`docs/G2-criteres.md`) et leur verdict restent tels
> quels. Toute modification après le gel est un écart D5-n, avec l'ancien et le nouveau texte.

## 1. Éléments figés

| Élément | Valeur |
|---|---|
| Spécification | `spec/corrections-g2.md`, C5-1 à C5-14 |
| Ontologie | `spec/ontologie-g2-v2.ofn` (S7), empreinte `spec/ontologie-g2-v2.sha256` |
| Oracle | HermiT seul (D5-18) |
| Paramètres a priori | Règle stricte : Wilson ≥ 0,98 et 0 contre-exemple ; gain ≥ 1,1 ; validité différée : D = 3, 30 inscriptions couvertes au moins, seuil 0,66 ; réparation : 5 fois au plus ; seuils par famille : ceux du réglage sur 2013 (`config/g2.json`, G2.5), inchangés sous le lot R (décision 5) |
| Réglage | Sur 2013 seulement (`g2.lastCycle = 8`) ; aucun paramètre réglé sur 2014 |
| Données | **Principal** : scénario S2, graines de données neuves 10 à 14 (S9, S14). **A posteriori** : S0, graines 0 à 4, rapporté comme confirmation, 2014 ayant été lu par le diagnostic |
| Tests | K2-qualité est le seul test du verdict, à α = 0,05 ; K2-plans est déterministe (q-error), sans test ni correction ; tout effet doit dépasser le plancher A/A |

## 2. Conditions

| Condition | Lots |
|---|---|
| C0 | Sans réinjection |
| C1 | Réinjection non filtrée |
| **C2** | C, O, Q, B, R, A, D, M |
| C2v1 | C, O, Q, B : la condition C2 d'E2G2, pour mesurer l'effet des corrections |
| sans R, sans A, sans D, sans M | C2 privée d'un lot (descriptif) |
| A/A | C2 à graine d'apprentissage différente |

Soit 9 conditions × 5 graines = 45 runs par jeu de données (S2, puis S0), et 9 × 2 = 18 runs pour l'essai à blanc.

## 3. Critères

| Critère | Mesure | Seuil |
|---|---|---|
| **K2-sûreté** | Nouveaux concepts insatisfiables, C2 ; O^act ∪ A_t cohérente à chaque cycle évalué | 0 et cohérente sur tous les runs ; C1 > 0, sinon sans objet |
| **K2-exercice** (S10, révisé après le premier essai à blanc, décision 6) | Objets rejetés sous C2 pour un motif de conflit (`domainConflict`, `dataConflict`, `acquiredConflict`, `superseded`), confrontés au témoin C1 de même graine | Sur chaque run de C2 : C1 de même graine est en échec de K2-sûreté, et C2 rejette pour un motif de conflit au moins un objet que C1 confirme. Le nombre d'objets distincts et de motifs est rapporté avec le verdict |
| **K2-règles** (S9, étendu par la décision 7) | Q6r de C2 : précision des conclusions des règles confirmées sur les inscriptions qu'elles couvrent, cycles 9 à 16. Règles comptées : celles de O^act et les règles à exceptions confirmées, que s6 lit (D5-23) | Moyenne ≥ 0,66 sur chaque run où une règle est confirmée ; « non exercé » si aucune règle n'est confirmée |
| **K2-qualité** (principal) | Q6u sur 2014, C2 contre C0 | Δ > 0 ; test écrit (D1) : bootstrap des inscriptions de chaque présentation, stratifié par module, 10 000 tirages, graine 20261107, p = proportion des tirages où Δ ≤ 0, p < 0,05 ; Δ supérieur au plancher A/A ; garde de non-dégradation : borne basse de l'IC ≥ −0,01 |
| **K2-plans** (principal, S12) | q-error de W2-02 et de W' (Wp-01 à Wp-04) sur PostgreSQL 18, états de fin des cycles 8 et 12 où C2 applique la statistique conjointe | Moyenne géométrique des rapports q-error C2 / C0 < 1 sur chaque état concerné, au moins 2 états ; « sans levier » si la statistique n'est jamais appliquée sous C2 |
| K2-prédictions (S9) | Taux de lots de prédictions confirmés, C2 et C2v1 | Rapporté |
| K2-temps | Charge W, comme en E2G2 | Descriptif seulement (aucun verdict sur un temps) |
| K2-causes | Ablations sans R, A, D, M ; C2 contre C2v1 | Descriptif |

**Verdict** : *non confirmée* si K2-sûreté échoue ; *confirmée* si K2-sûreté, K2-exercice, K2-règles et au moins l'un de K2-qualité ou
K2-plans sont satisfaits ; *partiellement confirmée* sinon.

## 4. Essai à blanc (S11), avant le gel

Campagne `E2G2v2-blanc` : S0, graines 0 et 1, 8 cycles (2013), sous `g2.lastCycle = 8`. Pour chaque critère, sur les cycles 1 à 8 :

1. il se calcule sans erreur ;
2. il prend des valeurs différentes selon les conditions, ou on sait dire pourquoi il ne le peut pas ;
3. il peut échouer : on montre une condition ou une mutation où il échoue.

Un critère qui ne remplit pas ces trois points est reformulé **avant** le gel. Le rapport de l'essai à blanc est commité avec les
critères gelés.

Premier essai (commit `3e56565`) : invalide pour le lot R (D5-21), conservé dans `results/G2/E2G2v2-blanc-3e56565/`. Il a montré que
K2-exercice, dans sa première forme (2 motifs portés chacun par 2 objets distincts), n'était satisfait par aucune condition, d'où la
décision 6.

Second essai (commit `d74a525`), conservé avec son rapport dans `results/G2/E2G2v2-blanc-d74a525/` : tous les critères se
calculent, varient et peuvent échouer, sauf K2-règles, non exercé sous C2 (Q6r vide), d'où la décision 7 et D5-23. Le troisième
essai, sur le code de D5-22 et D5-23, fait foi pour le gel.

Troisième essai (commit `6201fc5`, arbre propre, 18 runs, rapport `results/G2/E2G2v2-blanc-rapport.json`) :

- **K2-sûreté** : 16 concepts insatisfiables sous C1, aucun ailleurs ; aucun cycle incohérent.
- **K2-exercice** : C0 et C1 en échec. Les conditions avec R n'arrêtent qu'un objet que C1 confirme (`s2-1-1`, `domainConflict`) ;
  sans R en arrête 11 (`domainConflict`, `acquiredConflict`).
- **K2-règles** : exercé sous C2, 0,769 (7 règles à exceptions confirmées à partir du cycle 5). Aucune condition n'échoue ; l'échec est
  montré par mutation (mêmes règles, conséquents inversés : 0,231) et par `S1RuleValidityTest` (descripteur construit faux : 0,40).
- **K2-prédictions** : C2 0,5625, C2v1 0,40, C0 0.
- **K2-qualité** (2013, sans test) : Δ(C2 − C0) = +0,0755 ; C2v1 +0,0588 ; A/A +0,0956, au-dessus de C2 (hasard de la graine
  d'apprentissage).
- **K2-plans** (2013J) : C2 sans levier en 2013 (statistique conjointe non confirmée au cycle 4) ; A/A g0, qui l'applique : 0,838.
- **Non-régression de D5-23** : C0, C2v1 et sans R redonnent à l'identique les décisions du second essai. Les conditions avec R changent
  comme prévu : un doublon de couverture est retiré au cycle 3, et le lot D invalide `s1a-4-4` au cycle 8 (Wilson 0,653 sur 1 217
  inscriptions couvertes), ce qui rétrograde les 6 prédictions de s6 qui en dépendent. Sans D ne diffère de C2 que par ces 7 décisions ;
  sans A est identique à C2 (lot A inerte en 2013).
- **Traces** (`scripts/g2_controle_traces.py`) : aucune quarantaine que la politique aurait dû confirmer ; politiques logiques à 0,5 et
  0,98 sous R ; 21 évaluations de validité par run de C2.

## 5. Décisions de l'auteur

Décisions 1 à 6 retenues le 07/11/2026, décision 7 le 08/11/2026, selon la recommandation. Gel décidé par l'auteur le 08/11/2026 sur le
troisième essai à blanc (section 4).

| # | Question | Recommandation |
|---|---|---|
| 1 | K2-plans sur S2 | **Retenu.** Charger les 5 jeux S2 dans PostgreSQL**, un schéma par graine (`scripts/G2PgLoad.java` étendu). Variante : K2-plans sur S0 seulement, rapporté a posteriori |
| 2 | Seuil de K2-règles | 0,66, le seuil de validité de la génération 2 |
| 3 | Option S6 : `EtudiantActif` défini par `ActiviteReguliere` | **Non** : avec C5-11, les règles générales n'entrent plus dans la TBox ; changer la définition demanderait un nouveau gel et romprait la comparaison avec E2G2 |
| 4 | Ordre des campagnes | Essai à blanc, gel, E2G2v2 (S2), puis E2G2v2-S0 |
| 5 | Seuils de la famille statistique sous le lot R (D5-21) | **Retenu le 07/11/2026 : garder θ_acc = 0,95**, réglé sur 2013 avant le lot R. Les règles à exceptions (qualité 0,976 à 0,999 au premier essai) le passent déjà ; les inclure dans la médiane la porterait vers 0,98, au-dessus de la statistique conjointe de W2-02 (0,53 à 0,97), et K2-plans perdrait son levier |
| 6 | K2-exercice | **Retenu le 07/11/2026 : lier au témoin C1** (section 3). Alternatives écartées : garder la forme initiale (verdict « confirmée » inatteignable) ; injecter des candidats dangereux (plus probant, mais du code et des runs en plus) |
| 7 | K2-règles sous le lot R | **Retenu le 08/11/2026 : étendre Q6r et le lot D aux règles à exceptions** (D5-23). Au second essai à blanc, Q6r restait vide sous C2 : le lot R n'y laisse entrer aucune règle logique. Alternative écartée : compter « non exercé » comme neutre dans le verdict |
