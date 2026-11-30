# Révision d'E3G2 au regard des corrections D5-18 à D5-20

> 07/11/2026. E3G2 est la reprise d'E3 dans la génération 2 (`docs/G2-criteres.md`, section 4 : M4, M1, M3, A/A, ablations des lots
> O, Q, B, G, V, sur S0, S2 et S4, 5 graines, 135 runs). Rien n'a encore été lancé. Les résultats d'E3 (`E3-final`) ne sont pas touchés.
> Les chiffres cités viennent de l'essai à blanc d'E2G2v2 (`results/G2/E2G2v2-blanc/`) et des runs d'E3.3 (`results/E3/E3.3/runs/`).

## 1. Problèmes trouvés

| # | Problème | Gravité | Preuve | Traitement |
|---|---|---|---|---|
| E-1 | **Les règles à exceptions ne peuvent jamais être confirmées.** Sous le lot R, s1 produit des descripteurs statistiques, mais la configuration déclare que s1 ne produit que des règles logiques. Avec les compteurs observants (section 6.2.6), aucun cycle n'est observant pour ces descripteurs : leur stabilité reste à 0 | **Bloquant**, touche aussi E2G2v2 | Essai à blanc, C2 g0 : les 40 décisions de s1 sont des descripteurs en quarantaine, aucune n'est confirmée ; Q6r vide, car aucune règle n'entre dans O^act | **Corrigé** : sous le lot R, s1 déclare aussi la famille statistique (D5-21). L'essai à blanc d'E2G2v2 est à refaire |
| E-2 | **Les lots d'E3G2 datent d'avant le diagnostic** : C, O, Q, B, G, V, sans R, A, D, M ; Openllet ; ontologie gelée v1 | Élevée | `scripts/g2_campagne.py`, `e3g2()` | Décision 1 |
| E-3 | **Concept cible faux pour le capteur.** `config/g2.json` relie `PreditReussite` à `Diplome`, alors que le concept veut dire « pas à suivre à la fenêtre suivante ». Sous l'ontologie v2, la clé ne correspond plus à rien | Moyenne : touche les signaux de conflit par concept de M4 et K3-exercice | `config/g2.json`, `ciblesConcepts` | **Corrigé** : `ciblesConceptsV2`, sans cible pour `PreditSansSuivi`, lu sous l'ontologie v2 (D5-21) |
| E-4 | **Paramètres réglés avec les anciens lots.** La médiane de la famille statistique ne contient pas les descripteurs de s1. Le budget (≈ 450) et les coefficients de coût datent d'avant le lot M, qui multiplie environ par 7 les candidats de s6 et leurs tests | Élevée pour E3G2 (K3-budget, admissibilité de s6) ; moyenne pour E2G2v2 (seuil statistique) | `config/g2.json` ; essai à blanc : 12 lots de prédictions par fenêtre sous C2, contre 2 sous C2v1 | Décision 4 : refaire le réglage sur 2013 (`g2_pilote.py`, seuils et coûts) |
| E-5 | **Q4v, critère principal d'E3G2, n'est implémenté nulle part, et sa définition est ambiguë** : quels objets compter (prédictions, descripteurs) ? Le lot M change le nombre d'objets de prédiction | Élevée | Aucun code ne calcule Q4v | Décision 5 : définition écrite (section 3) et script, avant le gel |
| E-6 | **Le test de K3-gain n'est pas écrit, et il ne peut pas réussir tel quel.** Avec 5 graines par scénario, le Wilcoxon exact unilatéral a une p minimale de 1/32 ≈ 0,031, supérieure à α/2 = 0,025 (Holm sur deux comparaisons) | Élevée | Calcul exact | Décision 5 : test sur les 15 paires (scénario, graine) |
| E-7 | **Pseudo-réplication.** Dans E3.3, Q4 de M1 est identique pour les 5 graines dans les trois scénarios ; M4 et M3 varient peu. S4 est égal à S0 avant c* | Moyenne : la variabilité se réduit à celle de M4 et des données S2 | `results/E3/E3.3/runs`, Q4 de M1 : 1,0 (S0, S4), 0,3902 (S2), pour chaque graine | Rapporter n effectif ; répliquer surtout par les graines de données S2 |
| E-8 | **K3-exercice peut devenir inatteignable.** « acquiredConflict > 0 » : le lot R retire les règles à exceptions de la TBox, d'où viennent la plupart des conflits acquis, et le lot A enregistre la décision finale après l'arbitrage, pas le conflit initial | Moyenne | Essai à blanc, C2 : 0 conflit acquis ; C2v1 : 2 | Décision 6 : compter les objets, et les arbitrages (`superseded`) comme exercice du mécanisme de conflit |
| E-9 | **Graines S2 partagées.** E2G2v2 utilise les graines de données 10 à 14, les mêmes que celles prévues pour E3G2. Une fois les résultats d'E2G2v2 lus, elles ne sont plus neuves pour E3G2 | Moyenne | `docs/G2-criteres.md` et `docs/G2-criteres-v2.md` | Décision 3 : graines 15 à 19 pour E3G2 |
| E-10 | **La borne −0,05 de K3-stab n'a jamais été validée** (décision 6 du 06/11/2026, laissée « à valider ») | Faible | `docs/G2-criteres.md`, section 6 | Décision 7 |
| E-11 | **Lot D et lot V** : D retire une règle invalide dans la réinjection ; V note la validité des stratégies dans la gouvernance. Ils sont complémentaires et emploient le même seuil (0,66) et le même délai (3). La validité du lot D ne lisait pas sous la garde de lecture du lot V | Faible | `E3Run.ruleValidity` | **Corrigé** : même garde `limitReads(t − 1)` (D5-21) |
| E-12 | **Sous le lot R, les seuils de la famille logique sont fixes** (0,5 et 0,98) à toutes les positions de la chaîne : le durcissement ou l'assouplissement de M4 n'agit plus sur cette famille | Faible, à dire dans la thèse | C5-11 | Rien à corriger ; K3-exercice reste atteignable par les autres familles |
| E-13 | **Le lanceur aurait échoué sous S2** : la première vague, qui construit la base de chaque graine, cherchait la condition C0, qu'E3G2 n'a pas | Bloquant | `scripts/g2_campagne.py` | **Corrigé** : C0 s'il existe, sinon M1, sinon le premier run de la graine (D5-21) |
| E-14 | **Ablations des nouveaux lots** : R, A, D, M ne sont pas ablatés dans E3G2 | Moyenne | `e3g2()` | Décision 2 |
| E-15 | **Durées inconnues** sous les nouveaux lots | Faible | — | Essai à blanc d'E3G2 (S11), décision 8 |
| E-16 | **Q4v jugeait une règle à exceptions comme une statistique.** L'évaluateur rejouait s1 sur la fenêtre et ne la tenait pour valide que si s1 y produisait la même grandeur, à 0,05 près. Le verdict dépendait des réglages de production de s1 (Wilson ≥ 0,66, gain ≥ 1,1, doublons, `reglesMax`, passage en règle stricte), pas de la justesse de la règle. Le lot V lit le même évaluateur | Élevée : K3-gain repose sur Q4v ; sous M4, le contrôleur aurait noté s1 sur ce biais | `ValidityEvaluator.statistic` ; troisième essai à blanc d'E2G2v2 : le lot D invalide un vrai descripteur (`s1a-4-4`) | **Corrigé** (D5-24) : jugée comme une règle, précision ≥ 0,66 sur chaque fenêtre, avec le décompte du lot D et de Q6r |
| E-17 | **Ablation « sans Q »** : sous R sans Q, la décision d'un objet logique désignait la politique de la chaîne, alors que le service applique 0,5 et 0,98 (limite de D5-22) | Moyenne : le rejoueur d'E4G2 ne retrouverait pas ces décisions | `E3Run`, désignation de la politique hors lot Q | **Corrigé** (D5-25), traces seulement |
| E-18 | **Effet de seuil sur la famille statistique** : la chaîne la règle à θ_acc = 0,90, 0,95, 1,00 (positions 1 à 3). La qualité d'une règle à exceptions est sa stabilité (0,98 à 0,999). En position 3, aucune nouvelle règle à exceptions n'est confirmée, et s6 n'en reçoit plus par le lot B | Moyenne : sous M4, le réglage agit sur ces règles en tout ou rien | `config/g2.json`, `seuilsParFamille.statistical` ; D5-23 | Décision : chaîne gardée (cohérent avec la décision 5 d'E2G2v2) ; cycles en position 3 rapportés |

Vérifié sans défaut : la validité des descripteurs dans l'évaluateur (`ValidityEvaluator`) rejoue s1 sur la fenêtre et compare la
confiance à 0,05 près ; le lot M ne change pas les seuils de la famille assertion, la qualité d'un lot restant celle de la calibration.

## 2. Corrections déjà faites (code source, compilées après l'essai à blanc en cours)

- E-1 : `E3Run`, familles de s1 sous le lot R.
- E-3 : `config/g2.json`, `ciblesConceptsV2` ; `E3Run` la lit sous `g2.ontologie=v2`.
- E-11 : `E3Run.ruleValidity` sous `limitReads(t − 1)`.
- E-13 : `scripts/g2_campagne.py`, première vague S2.
- E-16 (D5-24, 08/11/2026) : `ValidityEvaluator`, sorte `RULE_EXCEPTIONS` ; `S1WindowedRules.ruleRisk`, commune avec `E3Run.rulesOf`.
- E-17 (D5-25, 08/11/2026) : `GovernanceStore.setupStrictLogical`, `E3Run.strictLogicalPolicies` et désignation de la politique logique
  hors lot Q.

## 3. Proposition pour E3G2 v2 (retenue le 08/11/2026, à geler après son essai à blanc)

| Élément | Proposition |
|---|---|
| Lots | C, O, Q, B, G, V, R, A, D, M ; HermiT seul ; ontologie v2 ; `g2.traces` actif (E4G2 en a besoin) ; code de `6201fc5` ou plus récent, avec D5-24 et D5-25 |
| Méthodes | M4, M1, M3, A/A |
| Ablations | Sans O, Q, B, G, V comme prévu ; sans R, A, D, M sur S2 seulement (+20 runs, soit 155). Repli : seulement sans R et sans D (145 runs) si l'essai à blanc annonce une campagne trop longue |
| Données | S0, S4 (graines 0 à 4) ; **S2, graines de données 15 à 19** (jeux de données et bases H2 à générer) |
| Réglage | Sur 2013 seulement, sur le code de `6201fc5` ou plus récent : **coefficients de coût et budget seulement** ; q_min seulement s'il dépend des coûts ; seuils de famille inchangés (décision 5 d'E2G2v2, E-18) |
| **Q4v** | Q4v = Σ_{t=9}^{16} W(v_t / e_t, e_t) · e_t, où e_t est le nombre d'objets confirmés au cycle t et évaluables (les objets de Q4 : règles, règles à exceptions, définitions, statistiques, structures), v_t le nombre de valides sur t+1 … t+2, et W la borne basse de Wilson (z = 1,96). Une règle à exceptions est jugée comme une règle (E-16, D5-24). Les prédictions sont rapportées à part (précision, taux de lots confirmés) : leur granularité dépend du lot M |
| **K3-gain** | Q4v, M4 contre M1 et M4 contre M3 : différences appariées sur les 15 paires (scénario, graine), Wilcoxon signé exact unilatéral, Holm sur les deux comparaisons, α = 0,05 ; effet supérieur au plancher A/A ; nombre effectif de paires rapporté (E-7) |
| **K3-exercice** | Fixé après l'essai à blanc d'E3G2, sur le modèle de K2-exercice. Forme visée : au moins un objet arrêté pour un motif de conflit sur chaque run de M4, et au moins un durcissement ; motifs et concepts rapportés |
| K3-stab | Non-infériorité, borne −0,05, **validée le 08/11/2026**, avant toute donnée |
| Position durcie | Chaîne gardée ; cycles passés en position 3 rapportés par run (E-18) |
| Essai à blanc | M4, M1, M3, A/A sur S0, graines 0 et 1, 2013 (8 runs), avant le gel ; ses runs M4 servent aussi au contrôle de S1 (`docs/G2-diagnostic-E4.md`) |

## 4. Effet sur E2G2v2

- **E-1 rend l'essai à blanc d'E2G2v2 invalide pour le lot R** : il est à refaire après compilation, avec la famille statistique réglée de
  nouveau sur 2013 (E-4).
- E-3 et E-11 n'ont pas d'effet sous M0 sur les décisions d'E2G2v2 (le capteur n'y pilote rien) ; E-11 n'ajoute qu'une garde.
- Le gel des critères v2 attend ce second essai à blanc.
- Suite (08/11/2026) : la famille statistique n'a pas été réglée de nouveau (décision 5 de `docs/G2-criteres-v2.md`) ; un troisième essai
  à blanc, sur le code de D5-22 et D5-23 (`6201fc5`), a servi au gel des critères v2 (commit `40e29b1`).
- E-16 et E-17 ne changent aucune décision d'E2G2v2, qui n'a ni le lot V ni le lot G, et garde le lot Q : seul le Q4 descriptif de ses
  JSON change (D5-24).

## 5. Ce que D5-22, D5-23 et le troisième essai à blanc d'E2G2v2 changent pour E3G2

| Point | Effet sur E3G2 |
|---|---|
| Q6r et le lot D comptent les règles à exceptions (D5-23) | L'ablation « sans D » devient informative. Au troisième essai, sous C2, `s1a-4-4` est invalidée au cycle 8 (borne de Wilson 0,653 sur 1 217 inscriptions couvertes), et les 6 prédictions `s6a-7-*` qui en dépendent sont rétrogradées : sans D ne diffère de C2 que par ces 7 décisions |
| s1 ne produit une règle à exceptions qu'au-dessus de 0,66, sans doublon (D5-23) | Moins de candidats de s1 : le réglage des coûts et du budget se fait sur le code de `6201fc5` ou plus récent |
| Traces des lots R, A, D, M (D5-22) | `g2.traces` actif dans E3G2 ; la limite « sans Q » est levée par D5-25 |
| Lot A inerte en 2013 | Aucune décision `superseded` sur les 18 runs du troisième essai. L'ablation « sans A » risque d'être identique à M4 : elle est gardée, et rapportée « non exercée » si c'est le cas |
| Conflits acquis | Avec le lot R, un seul objet arrêté que C1 confirme (`s2-1-1`, conflit de domaine) ; sans R, 11. Les conflits acquis viennent surtout des règles que R retire de la TBox (E-8) : K3-exercice est fixé après l'essai à blanc d'E3G2 |
| Asymétrie lot D / Q4 (D5-24) | Le lot D décide sur la borne de Wilson cumulée depuis la confirmation, Q4 sur la précision brute de chaque fenêtre. `s1a-4-4` (précision ≈ 0,68) est retirée par le lot D, alors que Q4 la compte valide sur une fenêtre où sa précision reste au-dessus de 0,66. Les deux jugements ne sont pas alignés : le lot D décide sans voir l'avenir, Q4v évalue après coup |

## 6. Décisions de l'auteur (08/11/2026)

Réponse de l'auteur : « Selon les recommandations ».

| # | Décision | Retenu |
|---|---|---|
| 1 | Lots | Les dix (C, O, Q, B, G, V, R, A, D, M), HermiT seul, ontologie v2, `g2.traces` activé |
| 2 | Ablations | Sans R, A, D, M sur S2 seulement (+20 runs, soit 155). Repli : sans R et sans D seulement, si l'essai à blanc annonce une campagne trop longue |
| 3 | Graines S2 | 15 à 19 (jeux de données et bases H2 à générer) |
| 4 | Réglage | Sur 2013, sur le code de `6201fc5` ou plus récent : coefficients de coût et budget seulement ; q_min seulement s'il dépend des coûts ; seuils de famille inchangés |
| 5 | Q4v et K3-gain | Q4v tel que proposé, avec E-16 ; Wilcoxon apparié exact unilatéral sur les 15 paires (scénario, graine), Holm sur les deux comparaisons, α = 0,05 ; nombre effectif de paires rapporté (E-7) |
| 6 | K3-exercice | Fixé après l'essai à blanc d'E3G2, sur le modèle de K2-exercice ; forme visée : un objet arrêté pour un motif de conflit sur chaque run de M4, au moins un durcissement, motifs et concepts rapportés |
| 7 | K3-stab | Borne de non-infériorité −0,05 validée, avant toute donnée |
| 8 | Essai à blanc | M4, M1, M3, A/A sur S0, graines 0 et 1, 2013 (8 runs) ; ses runs M4 servent aussi au contrôle de S1 |
| E-16 | Règle à exceptions dans Q4v et le lot V | Jugée comme une règle : précision ≥ 0,66 sur chaque fenêtre, décompte du lot D et de Q6r (D5-24) |
| E-17 | Politique logique sous R sans Q | 0,5 et 0,98 enregistrés dès que le lot R est actif, y compris sans Q ; traces seulement (D5-25) |
| E-18 | Effet de seuil sur la famille statistique | Chaîne gardée ; cycles en position durcie rapportés |

Les critères d'E3G2 sont révisés en conséquence dans `docs/G2-criteres.md`, section 4 (D5-26).
