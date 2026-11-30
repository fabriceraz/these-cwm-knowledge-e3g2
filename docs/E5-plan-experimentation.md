# Plan de l'expérience E5 — consolidation de la réinjection et de la gouvernance

> **Remplacé** par `docs/generation2-plan.md` (décision de l'auteur du 05/11/2026, option B).

Proposition du 05/11/2026, à valider par l'auteur. Rien n'est lancé, et aucune branche n'est créée. Point de départ :
`docs/analyse-reajustements-E2-E4.md`. E5 **n'est pas** une reprise d'E2, E3 ou E4 : leurs verdicts restent ceux des critères
gelés. Les durées et efforts ci-dessous sont des estimations.

## 1. Question et hypothèse

L'analyse attribue les résultats défavorables à quatre causes : ontologie pauvre, qualités incomparables, boucle hybride non fermée,
coût et indicateurs biaisés. Ce sont des interprétations. E5 les met à l'épreuve, et elle répond à deux questions :

1. Une fois ces causes corrigées, les mécanismes s'exercent-ils vraiment ?
2. Et la gouvernance apporte-t-elle alors un gain mesurable, à budget respecté ?

**H5 proposée** : *une ontologie enrichie, des mesures de qualité commensurables et une boucle hybride fermée rendent effectifs les
mécanismes de réinjection et de gouvernance sans perdre la sûreté, et permettent à la gouvernance de battre une stratégie fixe et
une sélection statistique, à budget respecté.*

Le résultat peut être négatif : si M4+ ne gagne toujours pas, l'interprétation de l'analyse est fausse ou incomplète, et ce sera à dire.

## 2. Faisabilité vérifiée le 05/11/2026

| Élément | Constat | Conséquence |
|---|---|---|
| Calibration | `PlattScaling` et `IsotonicRegressionScaling` présents dans Smile 3.1.1 | Disponible hors ligne |
| Réseau bayésien | Aucune classe de réseau bayésien général dans Smile ; `NaiveBayes` et `DiscreteNaiveBayes` présents | Bayes naïf immédiat ; un TAN ou un réseau contraint serait à écrire |
| Réseau de neurones | `MLP` présent | Possible, non recommandé |
| PostgreSQL | Pilote JDBC dans `.m2`, **aucun serveur installé** | La mesure d'utilité sur SQL demande une installation par l'auteur (décision 7) |
| Python | Bibliothèque standard seule (ni numpy, ni scikit-learn) | Analyses sans dépendance, comme en E4 |
| Données | OULAD seul dans `data/` | Pas de second cas d'étude sans apport de l'auteur |
| Disque | 14 Go libres sur `C:` | Suffisant pour 120 runs ; à surveiller (les mutants d'E4 occupent environ 1 Go) |
| Durée d'un run | Médiane 19 min sous 3 processus (E4.R), option B8 comprise | Base du budget de calcul |

## 3. Lots de réajustements

Chaque lot est derrière une option, désactivée par défaut, pour isoler son effet.

| Lot | Contenu | Réajustements |
|---|---|---|
| **C** Corrections | Comparaison dans une seule précision ; rétrogradation puis quarantaine ; réobservation qui rouvre un objet expiré ; d_t sur une fenêtre ≥ w + H, comptant les retraits ; révision qui rouvre les rejets | A4, A5, A6, A8, G2 |
| **O** Ontologie | Ontologie définitive (annexe C) ; disjonctions vérifiables tôt ; concepts d'activité définis ; second conflit non construit | O1, O2, O5, O6 |
| **Q** Qualité | Seuils par famille ; borne de Wilson ; précision calibrée pour s6 (Platt ou isotonique) | A1, A2, A3 |
| **B** Boucle | Mémoire des rejets de s2 ; variables de s6 issues de la classification par O^act ; antécédents de s1 dans le vocabulaire de O^e ; correspondances variables-concepts | s1, s2, s6, X1 |
| **G** Coût et métamodèle | Coût réel (CPU, maintenance) ; ajouts B1 à B8 en standard ; précision déclarée ; cycle de révision structuré ; alarmes et règles structurées | G1, M1, M2, M3, M6 |
| **N** Facultatif | s7, modèle bayésien, comparé à s6 calibrée | section 6.1 de l'analyse |

Exclus d'E5 pour rester dans un budget tenable : temps (O4), grain fin des prédictions (A7), bandit contextuel, DL-Learner, second cas d'étude,
étude auprès d'utilisateurs. Ils restent en perspectives.

Point de vigilance sur **B** : dès qu'une stratégie lit O^act, ses réobservations ne sont plus indépendantes de ce qu'elle a lu. La règle
d'indépendance (D2-15) entre alors réellement en jeu : c'est voulu, et elle réduira des confirmations.

## 4. Plan d'expérience

**Conditions.** La comparaison porte sur la configuration complète, et chaque lot est retiré à son tour : c'est ce qui teste les causes.

| Condition | Définition | Runs |
|---|---|---|
| M4+ | tous les lots C, O, Q, B, G | 15 |
| M1+, M3+ | comparateurs dans le même cadre | 30 |
| M4+ sans O, sans Q, sans B, sans G | ablations d'un lot | 60 |
| A/A | M4+ à graine d'apprentissage différente | 15 |
| **Total** | S0, S2, S4 × 5 graines | **120** |

Soit environ 13 h de calcul à 3 processus, si une ontologie plus riche ne ralentit pas V2 ; compter jusqu'au double par prudence. Le lot N
ajouterait 15 runs. Avant cela : 6 runs de non-régression, toutes options désactivées, qui doivent redonner les décisions d'E3.

**Éviter la confusion réglage-évaluation.** C'est la menace principale, car tout le diagnostic vient d'OULAD :

- graines de données **neuves** pour S2 (10 à 14) ; E3 a utilisé 0 à 9 ;
- seuils par famille, ontologie et paramètres fixés sur les présentations de 2013 seulement (cycles 1 à 8), et gelés ;
- indicateurs principaux sur les cycles 9 à 16 (2014) ;
- l'ontologie est écrite à partir du domaine et du schéma, sans regarder les résultats par individu ;
- cela reste imparfait : S0 et S4 n'ont pas de graine de données, et 2014 a été vu en E3. Ce sera dit dans les limites.

**Indicateurs.** Conservés d'E3 : Q1, Q2, Q3, Q5, Q6b. Modifiés :

- **Q4v** (principal) : nombre de connaissances confirmées encore valides à deux fenêtres, avec la validité en borne de Wilson, pour ne plus
  récompenser l'inaction ;
- **Exercice** : conflits par famille, nombre de concepts distincts, signaux de révision, arbitrages, durcissements ;
- **Informativité de C_coh** : variance entre stratégies hors s2, et ρ(U, V) par famille, à comparer à E3.8a ;
- **Coût** : temps CPU total, et part de chaque poste.

## 5. Critères proposés (à figer avant exécution)

| Critère | Mesure | Seuil proposé |
|---|---|---|
| K5-sûreté | Q1, tous runs | 0 run non sûr |
| K5-exercice | au moins 2 familles de conflit, 3 concepts distincts, `acquiredConflict` > 0, au moins 1 durcissement, sur M4+ | tous satisfaits |
| K5-budget | coût réel cumulé de M4+ | ≤ 1,10 × T·B sur tous les runs |
| K5-gain/M1, K5-gain/M3 | Q4v, M4+ contre M1+ et M3+ | écart > 0, p Holm < 0,05, > plancher A/A |
| K5-stab | Q3, M4+ contre M1+ et M3+ | au moins non inférieur (borne à fixer) |
| K5-S0 | Q4v sous S0, M4+ contre M1+ | non-dégradation (borne à fixer) |
| K5-causes | chaque ablation dégrade Q4v ou l'exercice | descriptif |
| K5-audit | J1 à J3 et rejeu sur tous les runs, sans élément déduit d'un texte | 0 échec ; mutations ≥ E4 |

**Règle de verdict, avec ordre de priorité explicite** (leçon de D4-4 et D4-27) : *non confirmée* si K5-sûreté échoue, ou si K5-gain échoue contre les
deux comparateurs ; *confirmée* si K5-sûreté, K5-exercice, K5-budget, K5-gain contre les deux, K5-S0 et K5-audit sont satisfaits ; *partiellement
confirmée* sinon. Les clauses s'examinent dans cet ordre.

## 6. Règles propres à E5 (à la suite des règles 1 à 27)

28. **Options désactivées par défaut** : sans elles, le code redonne les décisions d'E3. Corpus, résultats et étiquettes d'E1 à E4 intouchés.
29. **Ontologie figée** avant le pilote, avec son empreinte ; toute modification ultérieure est un écart D5-n.
30. **Réglage sur 2013 seulement** ; aucun seuil touché après avoir vu un indicateur sur 2014.
31. **Critères gelés avant la campagne**, commités seuls, après un pilote limité à S0, graine de réglage, cycles 1 à 8.
32. **Lecture de H5** : E5 ne reconfirme pas H2, H3 ni H4. Un gain ne vaut que pour le cadre modifié, et sur OULAD.

## 7. Déroulé

| Prompt | Étape | Effort estimé |
|---|---|---|
| 0 | Branche `e5` depuis `E4-final` ; inventaire ; non-régression de base ; écarts D5-n | 0,5 j |
| 1 | Lots C et G, avec tests de propriétés | 2 j |
| 2 | Lot O : ontologie, mapping, ABox ; revue par l'auteur (décision 3) | 3 j, dont la relecture de l'auteur |
| 3 | Lots Q et B | 2 à 3 j |
| 4 | Pilote sur 2013, seuils par famille, gel des critères | 1 j |
| 5 | Campagne, A/A, ablations | 1 à 2 j de calcul |
| 6 | Audit E4 reconduit (J1–J3, rejeu, mutations) | 1 j |
| 7 | Rapport, section de thèse, pack, étiquette `E5-final` | 1 j |

Total : environ 2 semaines. Le lot N ajouterait 3 à 5 jours pour un modèle bayésien contraint par la TBox, ou moins d'un jour pour un Bayes naïf.

## 8. Risques

| Risque | Parade |
|---|---|
| Ontologie écrite pour faire gagner M4 | Règles 29 et 30 ; revue par l'auteur ; justification de chaque axiome par le domaine |
| V2 plus lente avec plus de disjonctions | Mesure au pilote ; module de l'ABox (A9) si besoin |
| Trop de rejets : la politique étouffe l'apprentissage | Rejets à tort mesurés, comme en E2 |
| Résultat encore défavorable | Il reste publiable : c'est une réfutation de l'interprétation causale |
| Effets confondus entre lots | Ablations ; le lot C n'est pas ablaté, car il corrige des défauts |
| Dépassement de délai pour la thèse | Lot N et audit des mutations réductibles ; E5 facultative pour le manuscrit |

## 9. Décisions de l'auteur

| # | Décision | Recommandation |
|---|---|---|
| 1 | Faire E5, et sa place dans la thèse | Section propre du chapitre 8, présentée comme consolidation, ou annexe si le calendrier est serré |
| 2 | Formulation de H5, et son statut par rapport à H2, H3 et H4 | Hypothèse complémentaire, sans modifier les verdicts précédents |
| 3 | **Ontologie définitive** : qui l'écrit ? | L'auteur la valide : c'est une connaissance de domaine, et l'annexe C doit de toute façon exister. Je propose un projet à partir du schéma et de la thèse |
| 4 | Lots retenus | C, O, Q, B, G ; N facultatif |
| 5 | Plan : 120 runs, 5 graines, 3 scénarios | Oui |
| 6 | Modèle probabiliste (lot N) | Bayes naïf si le temps le permet ; pas de réseau de neurones |
| 7 | Utilité SQL sur PostgreSQL : installer un serveur ? | Non dans E5 : hors ligne, et un autre effort ; perspective |
| 8 | Critères de la section 5 et bornes à fixer | À fixer après le pilote, avant la campagne |
| 9 | Coût réel en temps CPU, alors que E3 s'en méfiait (D2-22) | Temps CPU du fil d'exécution, conditions alternées, témoin A/A ; aucun verdict sur un temps de requête |
| 10 | Conservation des données d'E3 et d'E4 | Les garder jusqu'à `E5-final` ; le disque est à 98 % |
