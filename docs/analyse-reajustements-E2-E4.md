# Analyse transverse d'E2, E3 et E4 : réajustements proposés

Document de travail du 05/11/2026. Il ne modifie aucun résultat ni aucun critère gelé. Les chiffres viennent de
`results/E2/RAPPORT-E2.md`, `results/E3/RAPPORT-E3.md`, `results/E4/RAPPORT-E4.md`, de `DEVIATIONS-E2.md` à `DEVIATIONS-E4.md`, et de
`results/E4/analyse-transverse.json` (`scripts/analyse_transverse.py`). Ce qui relève d'une hypothèse est signalé comme tel.
Niveau de chaque réajustement :

- **T** : texte de la thèse ou spécification, sans nouvelle exécution.
- **P** : prototype, avec nouvelle campagne, sur une branche à part (règles 18 et 26).
- **N** : extension nouvelle, à décider.

## 1. Diagnostic d'ensemble

Les trois expériences donnent une image nette : **le cadre est sûr et traçable, mais il est peu sollicité par le cas d'étude.**

| Hypothèse | Ce qui est établi | Ce qui ne l'est pas |
|---|---|---|
| H2 (E2) | Sûreté : 0 nouveau concept insatisfiable sous C2, 10 sous C1 ; 0 rejet à tort | Utilité : 0 structure SQL, ΔF1 = 0, K-temps satisfait entre états identiques (D2-22) |
| H3 (E3) | Sûreté sur 620 runs ; capteur exogène ; rejouabilité | Gain : M4 ne bat aucun comparateur sur Q3 et Q4 à la fois ; budget dépassé sur 60 runs sur 60 ; K3-S0 non satisfait |
| H4 (E4) | 640/640 décisions de gouvernance ; 265/265 justifications ; 828/834 mutants | Verdict « non confirmée » (D4-27) ; 4 questions sur 12 non exercées ; explications non ontologiques |

Le point commun est le suivant : **les garde-fous tiennent parce qu'ils sont rarement appelés à décider.** Quatre causes, liées entre elles,
expliquent la plupart des résultats défavorables :

1. L'ontologie est trop pauvre pour entrer en conflit avec ce qui est appris (section 2).
2. Les mesures de qualité des stratégies ne sont pas comparables, alors qu'un seuil unique s'y applique (section 3.1).
3. Aucune stratégie n'utilise les connaissances confirmées : la boucle hybride n'est pas fermée (section 6.1).
4. Le critère de coût et les indicateurs récompensent l'inaction ou la gratuité (sections 4 et 7).

Je traiterais ces quatre causes avant toute autre chose, y compris avant d'ajouter des réseaux de neurones ou bayésiens.

## 2. Ontologie et axiomes

**Constats**

- `spec/ontologie-cas-etude.ofn` se présente elle-même comme une « version de travail pour E1 », à remplacer par l'ontologie de
  l'annexe C. Elle compte 11 axiomes terminologiques, dont 2 disjonctions.
- Le signal de cohérence repose sur **un seul conflit**, construit : α5 issu de la hiérarchie stricte contre β1–β3
  (`ProgrammeBidisciplinaire`). C'est toujours la même justification : s2 a C_coh = 0 à chaque cycle, et les 105 exclusions
  d'E3.8c sont toutes de s2. C_coh ne varie sur aucune des stratégies où la validité future est définie (E3.8a).
- Aucune disjonction ne touche `PreditARisque` : le filtre de s6 écarte 0 prédiction sur 15 825 (D2-17). Sous S4, c'est la révision
  qui crée les seuls `dataConflict` du corpus (65).
- Les règles de s1 concluent sur des concepts appris, sans définition. Elles ne peuvent donc entrer en conflit avec rien (D2-17, D3-19).
- Conséquences : 0 `acquiredConflict`, 0 signal de révision, 0 arbitrage, 0 battement (E3.8d) ; Q6a identique sous toutes les méthodes (D3-21).
- Une seule activité par inscription dans l'ABox induite (D3-4) ; S4 n'est pas vue par le capteur (0/10).

**Réajustements**

| # | Réajustement | Niveau | Priorité |
|---|---|---|---|
| O1 | Produire l'ontologie définitive de l'annexe C : concepts d'activité (`FaibleActivite`, `ActiviteReguliere`), d'évaluation, de progression, avec définitions | P | **1** |
| O2 | Ajouter des disjonctions réelles et vérifiables tôt dans la présentation, pour que V1 et V2 aient prise : états de l'inscription et types d'évaluation. Pas de disjonction entre `PreditARisque` et `Diplome` dans O^e : une prédiction n'est pas un fait (`docs/socle-commun-ontologie.md`) | P | **1** |
| O3 | Rattacher `PreditARisque` à la TBox par un axiome explicite vers `EtudiantASuivre`, sous contrôle d'une connaissance confirmée (C2e montre qu'un F1 de 0,838 est atteignable, mais sans séparation, section 5.3.2) | P | 2 |
| O4 | Faire porter le temps par l'ontologie : une disjonction ou une fonctionnalité **par fenêtre** demande une modélisation explicite (individus de période) | P | 3 |
| O5 | Exprimer les antécédents de s1 dans le vocabulaire de O^e : une règle sur un concept défini peut alors être testée | P | 2 |
| O6 | Un second cas de conflit, non construit, pour que le signal de cohérence ne dépende plus d'un seul exemple du chapitre 4 | P | 2 |

## 3. Algorithme 1 (réinjection)

### 3.1 Un seuil unique sur des mesures incomparables

C'est à mon sens le défaut le plus lourd de conséquences. Le même θ_acc s'applique à cinq mesures de nature différente :

| Stratégie | Mesure q | q médiane | Sort sous M0 (S0, S2, 5 graines) |
|---|---|---|---|
| s1a | confiance de la règle | 0,79 | 40 confirmées sur 130 |
| s1b | confiance de la règle | 0,965 | 90 sur 100 |
| s3 | stabilité d'une estimation | 0,94 | 210 sur 282, mais 70 encore confirmées à la fin |
| s4a, s4b | précision sur exemples | 0,77 ; 0,79 | **0 sur 20, restées en quarantaine** |
| s5 | cosinus TF-IDF | 0,79 | 40 sur 130 |
| s6a | 1 − Brier | 0,83 à 0,85 | 18 sur 110 |
| s6b | 1 − Brier | 0,87 | 110 sur 110 |

Lecture :

- s4 ne peut jamais être confirmée, même à la position la plus souple (θ_acc = 0,80). Elle coûte des appels sans effet sur O^act, et
  M4 l'exécute 13 cycles sur 16.
- Le sort de s6a et de s6b tient à l'écart entre 0,85 et 0,866. **1 − Brier mesure mal la qualité d'une prédiction rare** : il est élevé
  dès que le modèle prédit peu de risque. La précision médiane des assertions se situe entre 0,68 et 0,75 selon la méthode.
- E3.8a le confirme : q̄ ne prédit presque pas la validité future (ρ = −0,005 sur tous les retenus). L'utilité U fait mieux sur la famille logique
  (écart à q̄ de +0,279), et moins bien sur la famille statistique (−0,613) et sur les seuls confirmés (−0,501).

| # | Réajustement | Niveau | Priorité |
|---|---|---|---|
| A1 | Rendre θ_acc et θ_rej propres à chaque famille, comme r l'est déjà (D2-5), ou normaliser q | T + P | **1** |
| A2 | Remplacer les q ponctuelles par une borne inférieure liée à l'effectif (Wilson pour confiance et précision) | P | **1** |
| A3 | Pour s6, prendre une précision calibrée sur un jeu réservé, et non 1 − Brier | P | **1** |

### 3.2 Statuts et transitions

| # | Constat | Réajustement | Niveau | Priorité |
|---|---|---|---|---|
| A4 | Rétrogradation et expiration testent le même écart au même cycle : 9 542 objets confirmés passent à rejected sans quarantaine (D4-22) | Remettre le compteur à zéro à la rétrogradation, ou tester l'expiration avant ; c'est ce que la définition 5.6 laisse attendre | T + P | **1** |
| A5 | L'expiration est sans retour : **16 965 décisions** réobservent un objet expiré, qui reste rejeté. Sous M4, un objet expire parce qu'on a cessé de le chercher, et sa réobservation ne compte plus | Distinguer rejet motivé (conflit) et expiration, et rouvrir la quarantaine en cas de réobservation indépendante | T + P | **1** |
| A6 | Après une révision de O^e, les objets rejetés pour conflit restent rejetés | Réévaluer ces objets après une révision acceptée | T + P | 2 |
| A7 | Une prédiction de milliers d'assertions est un seul objet : tout ou rien, et remplacée à chaque cycle (D3-3) | Grain plus fin : par individu, ou par segment ontologique | P | 2 |
| A8 | Le test à l'égalité échoue, faute d'une précision commune (D4-27) | Comparer dans une seule précision | P | **1** (coût nul) |
| A9 | Coût de la réinjection dominé par (V2) sur l'ABox : la réinjection représente environ 87 % de l'apprentissage plus réinjection sous M4 | Module de l'ABox limité à la signature du candidat ; le cache de D4-31 montre aussi une forte redondance | P | 2 |
| A10 | Les seuils des prédictions suivent la chaîne, mais `policy` désigne `theta-assertion` (D3-15, D4-26) | Écrire une politique complète par position | P | 2 |

## 4. Algorithme 2 (gouvernance)

**Constats**

- **Budget** : 0 run sur 60 sous la limite de 808,6 appels ; la maintenance des objets de stratégies non exécutées n'est imputée à personne.
- **Coût proxy** : nul pour s2, s3 et s5 (D3-9, D3-27). s3 et s5 tournent 14 cycles sur 16 : le choix se réduit aux stratégies qui
  coûtent. Il varie aussi d'une exécution à l'autre (D3-25, D4-19).
- **Réglage des seuils** : sur 70 runs M4, **0 durcissement et 70 relâchements, un par run.** Avec H = 3 et w ≥ 3, d_t ne peut presque
  jamais voir une perte de réobservation (D4-22). La règle est de fait à sens unique, ce qui explique que « sans réglage » soit égal à M4.
- **Utilité** : 37,5 % des décisions viennent du bonus d'exploration, et M4 visite 10,5 configurations en 16 cycles. C'est beaucoup
  d'exploration pour peu de cycles.
- **Réaction** : sous S1, S2, S3 et S5, médiane de 6 à 7 cycles, censurée sur tous les runs, contre 4 à 5 pour M3, sans censure (E3.5). Seules 4 ablations sur 10 donnent l'effet attendu.
- **C_stab** est nul par construction pour s6, puisque ses prédictions sont remplacées (D3-27).
- **Capteur** : aveugle aux 4 premiers cycles et à S4 ; 20 fausses alarmes sous S0 après c*.

| # | Réajustement | Niveau | Priorité |
|---|---|---|---|
| G1 | Coût réel en temps CPU, apprentissage et maintenance compris, stable et imputé ; ou proxy à plusieurs composantes | P | **1** |
| G2 | Définir d_t sur une fenêtre au moins égale à w + H, et compter les retraits par absence de réobservation | T + P | **1** |
| G3 | Calculer C_coh sur plus d'un conflit (dépend de O1, O2, O6) ; le poids de la cohérence n'a pas de sens tant qu'elle ne varie que sur s2 | T | 1 |
| G4 | Mesurer C_stab par classe de contenu pour s6 (recouvrement des individus, importance des variables), et non par objet | P | 2 |
| G5 | Réduire le catalogue (s4b, s6a) ou fusionner les variantes, pour que 16 cycles suffisent à l'apprentissage des bandits | P | 2 |
| G6 | Capteur de la dérive intensionnelle : une révision de O^e devrait être un signal direct du contrôleur | T + P | 2 |
| G7 | Le coût dépassé, l'indépendance et le lien U-validité sont à dire dans le chapitre 6 | T | 1 |

## 5. Métamodèle

Ce qu'E4 a montré : **le métamodèle d'E3 ne suffit pas à la rejouabilité stricte**, et B1 à B8 y suffisent presque.

| # | Réajustement | Source | Niveau | Priorité |
|---|---|---|---|---|
| M1 | Reprendre B1 à B7 dans les figures 5.2 et 6.3, avec multiplicités obligatoires pour un entrepôt gouverné | D3-25, D4-2, D4-5 | T | **1** |
| M2 | `GovernanceDecision` : remplacer les textes `rules` par des attributs structurés (alarmes, règle, positions), et ajouter `Indicator` de dérive | D4-7 | T | 2 |
| M3 | Cycle d'une révision : attribut de `ChangeRequest`, ou date renseignée (`requestDate` est vide sous S4) | D4-18, D4-24 | T | **1** |
| M4 | Enregistrer les candidats du cycle, ou leur nombre par objet, pour rendre vérifiable la suite d'un objet rejeté | D4-29 | T + P | 2 |
| M5 | Remplir ou retirer `StrategyEvaluation.evidence`, jamais renseigné ; réifier le signal d'inadéquation (1 744 signaux sans métaclasse) | D4-9 | T | 2 |
| M6 | Précision : Double pour les grandeurs de décision, ou précision déclarée | D4-27, D3-25 | T | **1** |
| M7 | Connaissance de fond et contraintes de chargement : propriétés, et non valeurs étiquetées ; assertions de justification sans objet DL | D2-13, D4-27 | T | 2 |
| M8 | Provenance du modèle : graine, paramètres, empreinte des données ; `Provenance.data` à remplir | D4-31 | T | 2 |
| M9 | B8 : pour réduire le volume (× 3,3), n'enregistrer que les attributions confirmées d'un échantillon, avec l'importance complète | D4-21 | T | 3 |
| M10 | `origine` restreint, `parametres` sous η = 0, compositions, multiplicités | D4-16, D3-10 à D3-13 | T | 1 |

## 6. Outils d'apprentissage

### 6.1 Dans la réinjection : la boucle hybride n'est pas fermée

**Aucune stratégie ne lit de connaissance acquise** (E3.8d) : leur fond est O^e, le schéma et les données. Or le chapitre 5 porte sur un
apprentissage *hybride*. Conséquences : l'indépendance n'est jamais en jeu, et ce qui est confirmé n'améliore aucun modèle.

| Outil | Constat | Réajustement | Priorité |
|---|---|---|---|
| s1, FP-growth | Dépend des clics, se dégrade sous dérive (S1 à S3) ; antécédents hors ontologie | Attributs dérivés des concepts de O^e ; mesure Wilson ou lift ; exploiter les règles confirmées comme contraintes | **1** |
| s2, TANE | Un seul candidat, toujours le même, rejeté à chaque cycle, 5 appels et 3 s de calcul (D2-17) | **Mémoire des rejets** : ne pas repousser un candidat rejeté pour la norme tant que les données ou O^e n'ont pas changé. Dépendances conditionnelles | **1** |
| s3, profilage | Descripteurs sans effet sur H2 (D2-18) ; U y prédit la validité moins bien que q̄ | Ne garder que des descripteurs à effet, sur un SGBD à statistiques étendues | 2 |
| s4, raffinement restreint | Gabarit étroit, jamais confirmé ; CELOE trouve une meilleure règle hors gabarit (D2-3) | Étendre le gabarit, ou DL-Learner dans un processus séparé, avec un seuil propre | 2 |
| s5, TF-IDF | 65 correspondances, 20 confirmées, 40 restées tentatives ; sans effet mesuré | Valider par les instances, pas seulement par le nom | 3 |
| s6, forêt aléatoire | Modèle utile, Q6b 0,44 à 0,59 ; qualité mal mesurée ; variables non ontologiques | **Calibration** (Platt ou isotonique) ; variables issues de la classification par O^act : c'est cela qui fermerait la boucle | **1** |

**Réseaux bayésiens et de neurones** (extension notée pour après E4) :

- Un **réseau bayésien** est le plus cohérent avec la thèse : structure contrainte par la TBox, probabilités lisibles, calibration
  naturelle, explication sans SHAP. Il répond à A3 et à la section 6.3. L'apprentissage de sa structure serait à écrire ; le support
  de Smile 3.1.1 reste à vérifier.
- Un **réseau de neurones** n'apporterait rien aux causes identifiées. OULAD est tabulaire, et les forêts y sont déjà bien placées (je n'ai
  pas mesuré cette comparaison) ; il aggraverait l'explicabilité et le coût.
- Avant d'ajouter un apprenant, il faut corriger O1, A1 à A3 et G1 : sinon, le nouvel outil subirait les mêmes biais.

### 6.2 Dans la gouvernance : le méta-apprentissage

Le contrôleur est un bandit à UCB actualisé, aux bras non indépendants. Avec 9 stratégies et 16 cycles, il a peu de marge :

| # | Réajustement | Priorité |
|---|---|---|
| L1 | Peu de bras (G5) et initialisation par essai à blanc, plutôt qu'une exploration en ligne de deux cycles | 2 |
| L2 | Utilité fondée sur une validation différée. E3.8a montre qu'elle serait le signal à apprendre. *Correction du 05/11/2026 : la validité des fenêtres t + 1 et t + 2 n'est connue sans fuite qu'au cycle t + 3, voir C6-7 de `spec/corrections-g2.md`* | **1** |
| L3 | Traiter les stratégies par familles : stratégie par base, variantes comme paramètres | 2 |
| L4 | Bandit contextuel selon l'état du capteur : à essayer seulement avec bien plus de cycles (découpage hebdomadaire, ou un second jeu de données) | 3 |

### 6.3 Dans l'explicabilité

Deux écarts à combler : 0 variable sur 17 dans le vocabulaire de l'ontologie, et une additivité non vérifiée.

| # | Réajustement | Niveau | Priorité |
|---|---|---|---|
| X1 | **Correspondances variables-concepts** dans la couche Mapping : `clicsCoupure` → activité, `scoreMoyenCoupure` → évaluation. Coût faible, gain direct pour H4-a | T + P | **1** |
| X2 | Vérifier l'additivité, avec l'hypothèse de la pondération des arbres | P | 2 |
| X3 | Explications ontologiques : résumer les attributions par concept, ou extraire des règles lisibles dans le vocabulaire de O^e, soumises à P_θ comme des candidats | N | 2 |
| X4 | Couvrir s1 à s5 : support et effectif des règles, lignes témoins de s2, n-grammes de s5 (plan, 11.1, non mesuré) | P | 2 |
| X5 | Enregistrer le modèle ou son empreinte, pour permettre le recalcul | T | 3 |
| X6 | Une étude auprès d'utilisateurs : seule réponse à la « compréhension » (règle 27) | N | 3 |

## 7. Protocole et indicateurs

| # | Constat | Réajustement | Niveau | Priorité |
|---|---|---|---|---|
| R1 | **Q4 récompense l'inaction** : M1 vaut 1,000 sur 47 évaluations, M4 0,884 sur 234. l'oracle M5 retient des configurations fixes à Q4 = 1,000, sur moins d'objets évalués | Couvrir validité et volume : nombre de connaissances valides, ou Q4 avec borne de Wilson | T + P | **1** |
| R2 | Q3 (Jaccard) favorise aussi ce qui change peu | Stabilité conditionnée à la validité | P | 2 |
| R3 | **Aucun effet aval mesuré** : la valeur des connaissances pour la charge W ou pour la détection des étudiants à suivre reste nulle (D2-22, Q6a) | Un cas où la réinjection produit une structure SQL, sur PostgreSQL, avec alternance des conditions et témoin A/A | P | **1** |
| R4 | Un seul jeu de données, 16 cycles, dérives injectées | Second cas d'étude, avec une dérive réelle | N | 2 |
| R5 | Mécanismes non exercés : révision, arbitrage, conflit acquis, battement | Conséquence attendue d'O1, O2 et O6 ; sinon, référentiels d'exercice (E4.6) | P | 2 |
| R6 | Règles de verdict avec clauses concurrentes (D4-4, D4-27) | Fixer d'avance la priorité des clauses, et distinguer une trace insuffisante d'un défaut du prototype | T | 1 |
| R7 | Rejoueur validé sur des cas qui n'exerçaient pas tout (D4-26) | Inclure dans E4.1 des référentiels réels tirés d'une réserve, jamais audités | T | 2 |
| R8 | Indépendance du rejoueur limitée (D4-23) | Écriture par un tiers, si possible | N | 3 |

## 8. Feuille de route proposée

**Étape 1, sans nouvelle exécution (quelques jours).** Reporter dans les chapitres 5, 6 et 8 : M1, M3, M6, M10, A1, A4, A5, A8, G2, G7, R6. Ce sont des
corrections de texte, qui s'appuient sur des résultats acquis. E2, E3 et E4 restent tels quels, avec leurs verdicts.

**Étape 2, E5 consolidée (optionnelle), sur une branche dédiée.** Un seul paquet cohérent, avec de nouveaux critères gelés :

- O1, O2, O5 (ontologie) ; A1 à A5, A8 (algorithme 1) ; G1, G2 (gouvernance) ; s2 avec mémoire, s6 calibrée, variables ontologiques ; X1 ; R1.
- Hypothèses à fixer d'avance, par exemple : le nombre de conflits exercés augmente ; C_coh devient informatif ; M4 respecte le budget ;
  M4 bat M1 sur la validité pondérée par le volume.
- Plan réduit : S0, S2, S4, 5 graines, M1, M3, M4.
- Si le temps le permet, ajouter un réseau bayésien comme stratégie (section 6.1), et le comparer à s6 calibrée.

**Étape 3, perspectives du chapitre 8.** Second cas d'étude, SGBD à statistiques étendues, DL-Learner, étude auprès d'utilisateurs,
bandit contextuel.

## 9. Ce que je déconseille

- Corriger le prototype sur les branches E2 à E4, ou relancer pour améliorer un verdict gelé : les verdicts doivent rester ceux des critères.
- Présenter E5 comme une confirmation de H2, H3 ou H4 : ce serait une nouvelle expérience, avec une ontologie et des algorithmes modifiés.
- Ajuster θ, B ou les poids pour faire gagner M4 sur OULAD sans nouvel échantillon : les données de réglage et d'évaluation seraient confondues.
- Ajouter d'abord un réseau de neurones : c'est l'option la plus visible et la moins utile au regard de ces causes.

## 10. Limites de cette analyse

- Les causes de la section 1 sont des interprétations, appuyées sur les mesures, sans expérience d'ablation dédiée : seule E5 les testerait.
- Les gains attendus des réajustements ne sont pas mesurés.
- Le tableau de la section 3.1 porte sur M0, S0 et S2, 5 graines ; les chiffres de synthèse sont des médianes.
- Les possibilités de Smile 3.1.1 pour les réseaux bayésiens et la calibration n'ont pas été vérifiées.
