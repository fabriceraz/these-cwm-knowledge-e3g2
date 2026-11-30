# Écarts à la spécification — expérience E4 (section 6.5.4)

Identifiants D4-n, distincts de D-1 à D-46 d'E1 (`DEVIATIONS.md`), de D2-1 à D2-24 d'E2 (`DEVIATIONS-E2.md`) et de
D3-1 à D3-27 d'E3 (`DEVIATIONS-E3.md`). Même format : élément du chapitre, constat, correction appliquée, impact sur
la thèse, décision de l'auteur le cas échéant. Les numéros de sections, définitions et tableaux sont ceux de
`spec/chapitre6-complet-2026-11-03.pdf`. Les chiffres viennent des sorties de la phase 0 (`results/E4/E4-phase0*.json`).

## D4-1 — Lecture du XMI par la bibliothèque standard de Python
- Élément du chapitre : `CLAUDE.md`, pile d'E4 (« pyecore si disponible hors ligne, sinon lxml, sinon un export réflexif ») ; règle 22.
- Constat : ni `pyecore` ni `lxml` ne sont installés, et aucune installation n'est possible sans réseau. Python 3.14 fournit `xml.etree`, qui suffit à lire le XMI. Deux règles d'EMF doivent cependant être reproduites :
  - une propriété égale à sa valeur par défaut n'est pas écrite (par exemple `reason` absent signifie `accepted`) ;
  - la référence vers le conteneur, opposée d'une composition (`namespace`, `owner`, `modelElement`…), n'est pas écrite non plus.

  Le CWM déclare aussi plusieurs classes de même nom dans un même paquetage Ecore (`Schema`).
- Correction appliquée : `rejoueur/xmi_lecteur.py`, lecteur générique sans logique de gouvernance, qui lit valeurs par défaut, types et opposées dans les `.ecore`. Il est validé contre un export réflexif d'EMF (`E4ReflectiveExport`, eGet et eIsSet) sur 8 référentiels de sortes différentes : 281 923 objets et 2 490 831 propriétés, toutes comparées (affectation et valeur), avec 0 différence (`E4-phase0-lecteur.json`). L'export réflexif reste disponible comme repli.
- Impact sur la thèse : section 7.2 (pile d'E4) ; aucune incidence sur les résultats.

## D4-2 — Les verdicts des tests (V1^e)–(V3) ne sont pas enregistrés
- Élément du chapitre : définition 6.15 (J2 « la définition 5.5 aux tests, à la qualité, à la stabilité et aux paramètres enregistrés ») ; section 6.5.4, « les deux premières conditions se vérifient sans raisonneur » ; figure 5.2 (`ReinjectionDecision`).
- Constat : `ReinjectionDecision` porte `reason`, `status`, `quality`, `stability`, `entryLevel`, `justification` et `policy`, mais aucun verdict de test. Le motif dit quel test a échoué en premier pour un rejet ; rien ne dit qu'une acceptation (130 908 décisions) a passé (V1^e), (V1), (V2) et (V3). J2 ne peut vérifier que la partie numérique de la règle (qualité, stabilité, fenêtre, expiration) ; la partie logique ne se vérifie que par J3, avec un raisonneur, et seulement pour les rejets.
- Correction appliquée : option B retenue par l'auteur (04/11/2026) ; les verdicts sont ajoutés derrière l'option d'E4.0 (ajout B7 du plan, section 13.1).
- Impact sur la thèse : la phrase de la section 6.5.4 est vraie pour la gouvernance, fausse pour la réinjection sur les référentiels d'E3 ; à corriger, ou à rendre vraie par l'ajout des verdicts à la figure 5.2.

## D4-3 — Aucune question d'audit pour les acceptations et les mises en quarantaine
- Élément du chapitre : tableaux 6.5 et 6.9 ; hypothèse H4 (« acceptation ou rejet d'une réinjection »).
- Constat : 275 828 décisions de réinjection sur 336 354 (82 %) sont des acceptations (130 908) ou des mises en quarantaine (144 920). Aucune question des deux tableaux ne les couvre. Les 34 901 expirations relèvent de QA3 (« pourquoi rejeté ? »), dont le chemin (motif, justification) n'explique pas une expiration.
- Correction appliquée : proposition de deux questions, QA11 « Pourquoi ce candidat a-t-il été confirmé ? » et QA12 « Pourquoi est-il resté en quarantaine, ou a-t-il expiré ? », et des strates correspondantes (plan, décision 8). À valider par l'auteur avant le gel.
- Impact sur la thèse : deux lignes à ajouter au tableau 6.9.

## D4-4 — Deux clauses contradictoires dans la règle de verdict de H4
- Élément du chapitre : `docs/E4-criteres.md` (règle de verdict) ; tableau 6.10.
- Constat : la clause « confirmée » exige une réponse complète aux questions « applicables aux décisions du corpus », ce qui exclut QA6, QA7, QA9 et QA10, sans décision dans le corpus. La clause « partiellement confirmée » s'applique « si des strates ou des questions ne sont pas exercées sur données réelles », ce qui les inclut. Selon la clause lue, le même résultat donne deux verdicts.
- Correction appliquée : la seconde clause est gardée, et la première est réécrite pour ne plus s'en distinguer : « confirmée » exige que toutes les questions et strates soient exercées sur données réelles. Le verdict s'énonce en deux niveaux : verdict officiel, puis énoncé précis (décisions exercées justifiables au volet strict sur le métamodèle corrigé, strates et questions non exercées nommées, résultat sur E3 tel quel avec son propre verdict). Texte dans `docs/E4-criteres.md`.
- Impact sur la thèse : sur OULAD, H4 est au mieux « partiellement confirmée », quelle que soit l'option A ou B ; la section 8.4 et la discussion de H4 citent les deux niveaux.
- Décision de l'auteur (04/11/2026) : clause prudente, option B à liste close (plan, section 13).

## D4-5 — Coût estimé non enregistré : le complément 3 de D3-25 touche presque toutes les décisions
- Élément du chapitre : proposition 6.5 ; algorithme 2 (sélection sous budget) ; figure 6.3 (`StrategyScore`, `StrategyEvaluation`) ; D3-25.
- Constat : le contrôleur calcule pour chaque stratégie un coût estimé (moyenne actualisée des coûts observés) qui sert à la sélection, mais `StrategyScore` ne l'enregistre pas. Il se reconstitue à partir de N_γ (`weight`), de γ_t (`discountUsed`) et des coûts observés C_cost × B, sauf quand C_cost vaut 1 : le coût observé dépasse alors B et n'est pas connu. E3.6 comptait 2 270 évaluations concernées. Comme l'erreur reste dans la récurrence du coût estimé, elle atteint toute décision ultérieure où la stratégie est admissible. L'essai à blanc de la sélection (8 référentiels, 128 décisions, `E4-phase0-essai-j2.json`) donne :
  - **volet strict** : 22 sélections retrouvées, et 122 décisions qui demandent le complément 3 ; les 6 qui ne le demandent pas sont toutes retrouvées ;
  - **avec le coût brut** : pris dans la sortie JSON du run, il donne 120 sur 128. Les 8 restantes sont sous V-ciblé, où γ dépend de la stratégie (complément 4).
- Correction appliquée : aucune sur le corpus d'E3. Si option B : enregistrer le coût observé brut dans `StrategyEvaluation` et le coût estimé dans `StrategyScore`.
- Impact sur la thèse : D3-25 sous-estimait la portée du complément 3. Sur les référentiels d'E3, le volet strict de J2-gouvernance échoue pour la quasi-totalité des décisions, ce qui est attendu (kit) mais doit être chiffré dans la section 8.4.

## D4-6 — Base des stratégies absente du référentiel
- Élément du chapitre : section 6.2.6 et D3-17 (compteurs observants par base de stratégie).
- Constat : seul `LearningStrategy.name` (`s1a`, `s1b`…) est enregistré. La base (`s1`) ne s'en déduit que par une convention de nommage, qui n'est pas une métadonnée.
- Correction appliquée : comptée comme complément au volet strict. Si option B : attribut ajouté à `LearningStrategy`.
- Impact sur la thèse : figure 6.3.

## D4-7 — Alarmes et règles d'ajustement enregistrées en texte libre
- Élément du chapitre : définitions 6.7, 6.10 et 6.11 ; tableau 6.5 (QA4, QA5) ; figure 6.3 (`GovernanceDecision`, `Indicator`).
- Constat : l'alarme, les séries en alarme et la règle appliquée sont des chaînes dans `GovernanceDecision.rules` (« alarme : pi:EtudiantActif, nu:Etudiant », « position 1 -> 1 : — »). Aucun `Indicator` de type `drift` n'est écrit, et aucune statistique de Page–Hinkley. Les 7 940 chaînes du corpus suivent toutes deux formes : `position i -> j : règle` et `alarme : séries`. Les statistiques de Page–Hinkley se recalculent à partir des proportions enregistrées, à condition de connaître la période P (complément 1).
- Correction appliquée : grammaire des deux formes vérifiée sur tout le corpus (`E4-phase0-corpus.json`, `rulesOutsideGrammar` vide), proposée pour les critères. Un élément tiré d'un texte est compté comme « déduit d'un texte », à part.
- Impact sur la thèse : figure 6.3 (règles et alarmes comme attributs structurés, ou `Indicator` de dérive) à discuter.

## D4-8 — Noms des indicateurs de portée politique
- Élément du chapitre : définition 6.10 (d_t, e_t) ; énumération `IndicatorKind` (figure 6.3).
- Constat : d_t, le taux de confirmations prématurées, est enregistré sous `demotionRate` (`PolicyEvaluator`), et e_t sous `expirationRate`. `confirmationRate` est un nombre de confirmations du cycle, et non un taux.
- Correction appliquée : correspondance consignée pour le rejoueur (QA4).
- Impact sur la thèse : noms de l'énumération, ou texte de la définition 6.10, à aligner.

## D4-9 — `StrategyEvaluation.evidence` jamais rempli ; signaux d'inadéquation non réifiés
- Élément du chapitre : définition 6.4 ; tableau 6.5 (QA2, « StrategyEvaluation.coherence → ReinjectionDecision en conflit (evidence) ») ; figure 6.3.
- Constat : aucune des 41 042 évaluations du corpus n'a de référence `evidence`. Les 1 744 signaux d'inadéquation qu'E3.8d a comptés ont été déduits des justifications ; aucune métaclasse ne les porte (`RevisionSignal` ne sert qu'aux signaux de révision, 0 dans le corpus).
- Correction appliquée : le chemin de QA2 passera par les décisions de réinjection de la stratégie au cycle (provenance), au lieu d'`evidence` ; à fixer avant le gel.
- Impact sur la thèse : tableau 6.5 (chemin de QA2) et figure 6.3 (`evidence` à remplir, ou à retirer).

## D4-10 — Concept visé d'un conflit non enregistré ; J3a défini sans lui
- Élément du chapitre : définition 6.15 (J3 : « rend le concept insatisfiable »).
- Constat : la décision ne désigne pas le concept rendu insatisfiable. Sur les dix justifications de l'essai à blanc, l'ensemble J (4 axiomes) est cohérent, et rend `ProgrammeBidisciplinaire` insatisfiable. Chaque sous-ensemble strict perd ce défaut (10/10, aucun désaccord entre HermiT et Openllet, 10 appels et 0,06 s par décision ; `E4-phase0-essai.json`).
- Correction appliquée : J3a est défini comme « J est incohérent, ou un concept nommé de la signature de J y est insatisfiable » (plan, décision 10).
- Impact sur la thèse : définition 6.15, précision à ajouter.

## D4-11 — Toutes les rétrogradations du corpus sont des remplacements de prédictions
- Élément du chapitre : tableau 6.9 (QA8) ; D3-3.
- Constat : les 9 868 décisions de motif `demoted` portent toutes sur des prédictions de s6a (5 104) ou de s6b (4 764) : ce sont les remplacements de D3-3. Il n'y a aucune rétrogradation « par absence de réobservation » ou par candidat contradictoire. Le remplacement se déduit de la provenance (stratégie de la famille `assertion`), sans événement explicite.
- Correction appliquée : la strate de QA8 est restreinte aux remplacements ; la rétrogradation ordinaire est « non exercée ».
- Impact sur la thèse : l'exemple de rétrogradation de la section 6.5.2 ne peut pas être illustré par OULAD.

## D4-12 — Bases H2 par jeu de données, et non par run
- Élément du chapitre : `spec/audit-spec.md`, § 2 (exception de J3 pour `dataConflict`).
- Constat : les 49 bases H2 conservées (14 Go) sont faites par scénario, graine de données et processus (`e3.dbSuffix`), et non par run. Les 65 décisions `dataConflict` (toutes sous S4) ne peuvent être relues que dans la base des données du run, sans l'état propre au run.
- Correction appliquée : à vérifier en E4.1 : les contraintes désignées sont-elles celles du chargement, identiques pour toutes les méthodes ?
- Impact sur la thèse : aucun si la vérification réussit ; sinon, limite de J3 pour les conflits avec les données.

## D4-13 — Formulation de H4 modifiée, et sous-expérience E4.8 ajoutée (décision de l'auteur)
- Élément du chapitre : introduction (H4) ; section 6.5.4 ; kit d'E4 (E4.0 à E4.7).
- Constat : E4, tel que le kit le définit, explique les décisions de l'entrepôt, non la production des connaissances par les modèles appris.
- Correction appliquée : décision de l'auteur du 03/11/2026 : mesure descriptive de l'explication des modèles appris (E4.8 : importance des variables et attributions TreeSHAP de s6, enregistrées par l'extension d'E4.0) et formulation H4-a. Ancien texte : « Des traces de décision représentées comme métadonnées CWM suffisent à reconstituer la justification de toute décision de gouvernance (choix de stratégie, acceptation ou rejet d'une réinjection). » Nouveau texte : « … ; elles peuvent aussi porter l'explication de chaque connaissance apprise par le modèle qui l'a produite. » La seconde partie est une extension de portée, établie de façon descriptive, hors du verdict.
- Impact sur la thèse : introduction, section 6.5.4 (paragraphe et QA13), tableau 7.6, section 8.4 et discussion de H4.
- Décision de l'auteur (03/11/2026) : H4-a.

## D4-14 — Doublons instrumentés exclus du corpus
- Élément du chapitre : `docs/E4-protocole.md`, phase 0 (corpus).
- Constat : `%LOCALAPPDATA%/cwmk-e3` contient, outre les 950 référentiels, 3 référentiels d'E3.7 et 60 d'E3.8a, qui rejouent des runs d'E3.3 avec une instrumentation (décisions identiques, D3-26).
- Correction appliquée : exclus du corpus ; comptés dans les métadonnées de l'inventaire.
- Impact sur la thèse : aucun.

## D4-15 — Empreintes des répliques A/A enregistrées sous l'ancien nom du référentiel
- Élément du chapitre : règle 21 ; D3-24.
- Constat : les sorties JSON des 20 répliques `-r1` désignent leur référentiel par l'ancien nom, sans suffixe, qui est aussi celui du run principal réexécuté. Une correspondance par nom de référentiel leur attribue l'empreinte de la réexécution (20 fausses alertes).
- Correction appliquée : la correspondance se fait par le nom de la sortie JSON du run. Les 950 empreintes sont alors toutes conformes.
- Impact sur la thèse : aucun.

## D4-16 — Invariant `origine` restreint aux entrepôts gouvernés
- Élément du chapitre : code 6.2 (`origine`) ; D3-25.
- Constat : sur un comparateur (M0, M1, oracle), aucune `GovernanceDecision` n'existe : l'invariant rejette par construction toute configuration postérieure au premier cycle.
- Correction appliquée : réécriture ajoutée à `GovernanceInvariants` : `Reinjection::GovernanceDecision.allInstances()->notEmpty() and self.cycle > premier implies …` ; cas P3 ajouté à `GovernanceInvariantCases` (comparateur sans décision, accepté). Les 36 cas de E4.0 donnent le verdict attendu. `results/E3` n'est pas recalculé : E3.0 est rejoué seulement dans `results/E4/E4.0/`.
- Impact sur la thèse : code 6.2, à corriger si l'auteur retient la restriction ; le rejet par construction de D3-25 sur les comparateurs disparaît.

## D4-17 — Ajouts B1 à B8 : tous facultatifs, et deux métaclasses pour B8
- Élément du chapitre : figure 6.3 ; plan E4, décision « option B » (liste close B1 à B8).
- Constat : des attributs obligatoires [1..1] rendent les référentiels d'E3 non conformes (391 erreurs à l'essai). B8 demande une explication par modèle et une attribution par individu, avec une liste de contributions.
- Correction appliquée : les 31 ajouts sont [0..1] ou [0..*], dans `models/audit/*.ecore` (mêmes noms et nsURI) sélectionnés par `-De4.auditTraces=true` ; `models/governance` est inchangé, ses empreintes sont vérifiées par E4.0. B8 est réalisé par `Learning::ModelExplanation` et `Learning::FeatureAttribution`. Leur présence sur E4.R est donc à vérifier par J1, le métamodèle ne l'imposant pas.
- Impact sur la thèse : figure 6.3 si les ajouts y sont repris.

## D4-18 — Mise en œuvre d'E4.R
- Élément du chapitre : règle 21 ; `docs/E4-protocole.md`, E4.R.
- Constat : (1) E3Run écrit sous `cwmk-e3` ; (2) les sorties de E3.0 iraient dans `results/E3` ; (3) le contrôleur ne restituait pas γ_t par stratégie, requis par B5 ; (4) le run témoin sans option et le processus chargé de S2-g0 ont ouvert la même base H2 : les 4 runs S2-g0 ont échoué au premier passage (« file is locked »), sans rien écrire ; (5) le référentiel S4-F6-g0 a un diagnostic (`ChangeRequest.requestDate` absent), présent dès E3.
- Correction appliquée : (1) propriété `e3.home`, E4.R travaille sous `cwmk-e4` sur une copie des données et des bases ; (2) propriété `e30.results` ; (3) champ `discounts` de `Controller.Decision`, enregistrement seul ; (4) reprise du script sur le même commit (b4b00bc) : 40/40, le premier passage est conservé dans `campagne-passage1.json` et les échecs dans `journal-w2.txt` ; (5) le critère d'E4.0 devient « mêmes diagnostics sous les deux métamodèles ».
- Impact sur la thèse : aucun, sauf (5) : `requestDate` non renseigné sous S4, à signaler si J1 porte sur `ChangeRequest`.

## D4-19 — Coût proxy d'E3 non strictement reproductible : S4-M3-g4 diffère d'E3 de deux appels au raisonneur
- Élément du chapitre : critère de non-régression d'E4.R (`docs/E4-criteres.md`, « décisions… indicateurs et coûts identiques ») ; D3-6 (coût proxy) ; règle 15 ; proposition 6.5.
- Constat : sur 40 runs, 39 sont identiques à E3 (JSON, et XMI à l'octet près une fois retirés les ajouts). Dans S4-M3-g4, s6b fait 6 appels au raisonneur au cycle 15, contre 8 sous E3 ; le coût et l'utilité de s6b à ce cycle, puis son utilité estimée et son indice aux cycles 15 et 16, changent en conséquence (`Q5reasonerCalls` 1214 / 1216). Aucune sélection ne change. Trois rejeux de contrôle sur le même commit donnent 8 appels : deux avec l'option, un sans l'option (identique à E3 à l'octet près). La variation n'est donc pas due à l'option : elle survient une fois, sur le même code, à données et graines égales. Détail : `summary.controlsS4M3g4` de `results/E4/E4.R-comparaison.json`.
- Rappel : D3-25 avait déjà relevé un cas de même sorte (S0-M1-g1, 460 appels contre 458, s6a au cycle 7, cause non établie). Les deux portent sur s6 et sur 2 appels.
- Cause probable (non reproduite : 0 occurrence sur les 3 rejeux) : `Candidate.content` est un `Set.copyOf`, dont l'ordre d'itération dépend d'un sel tiré à chaque démarrage de la JVM (constaté sur six démarrages), et `DualOracle.entailsAll` s'arrête au premier axiome non impliqué. Le nombre de tests dépend alors de l'ordre si le contenu mêle des assertions impliquées et non impliquées. Rien, dans les enregistrements, ne permet d'attribuer directement ces deux appels à ce mécanisme.
- Correction appliquée : aucune dans le code (E4 ne produit pas de nouvelles décisions, et un ordre fixé changerait les comptes des autres runs). Le critère n'est pas assoupli : le verdict de non-régression d'E4.R reste « en écart », à cause des coûts. Le référentiel de campagne reste dans le corpus, sans remplacement par un rejeu conforme.
- Impact sur la thèse : la rejouabilité de la proposition 6.5 tient à partir des enregistrements (le coût observé y figure) ; en revanche, le coût proxy n'est pas strictement déterministe d'une exécution à l'autre, contrairement à ce que laisse entendre D3-6. Un tel écart pourrait en principe modifier une sélection, ce qui n'est pas arrivé ici.
- Décision de l'auteur (04/11/2026) : le référentiel de campagne de S4-M3-g4 reste dans le corpus d'E4.R ; aucun rejeu ne lui est substitué.

## D4-20 — Verdicts B7 absents sur les décisions réenregistrées
- Élément du chapitre : définition 6.15 (J3), questions d'audit ; ajout B7.
- Constat : les verdicts ne sont enregistrés que si l'objet a été testé au cycle de la décision. Une décision réenregistrée sur un objet déjà confirmé, sans nouveau test, n'en porte pas. Les comptes figurent dans `results/E4/E4.R-comparaison.json` (`carried`).
- Correction appliquée : aucune dans l'enregistrement ; l'audit (QA11) lit les verdicts au cycle de la confirmation, et J1 ne doit pas traiter leur absence comme une lacune sur ces décisions. Règle à inscrire dans les critères avant le gel.
- Impact sur la thèse : à préciser dans la description de B7.

## D4-21 — Volume et coût des ajouts
- Élément du chapitre : plan E4, B8 ; E4.8.
- Constat : les référentiels étendus sont environ 3,3 fois plus lourds (`bytesE3`, `bytesExtended` dans `results/E4/E4.R-comparaison.json`), surtout à cause des attributions. TreeSHAP est déterministe sur le run contrôlé (S2-M4-g0, même empreinte sur deux exécutions). Sa durée est mal estimée par la campagne, faite en parallèle sur une machine chargée ; seul le pilote l'isole. L'additivité de TreeSHAP par rapport au score pondéré de la forêt n'est pas vérifiée (les arbres de Smile sont pondérés).
- Correction appliquée : aucune ; l'additivité est à mesurer en E4.8.
- Impact sur la thèse : à reporter avec E4.8.

## D4-22 — La rétrogradation ordinaire est masquée par l'expiration du même cycle, et `d_t` ne la voit pas
- Élément du chapitre : algorithme 1 (étape 1 : un objet confirmé non réobservé depuis w cycles est retiré vers tentative ; une tentative qui atteint w cycles expire) ; définition 6.10 (d_t, « rétrogradés ou invalidés ») ; définition 6.11 ; D2-11, D2-15 (1) ; D3-17 ; D4-11.
- Constat : établi sur les référentiels construits d'E4.1, sans lecture du corpus, puis confirmé dans le code. Les deux tests de l'étape 1 portent sur le même écart (`gap(k, t) >= w`), et le second s'applique à l'objet que le premier vient de retirer. Un objet confirmé qui atteint w cycles sans réobservation est donc retiré vers tentative, puis expire au même cycle ; une seule décision étant gardée par objet et par cycle (D2-11), il ne reste que `confirmed → rejected`, motif `expired`. Trois conséquences :
  - un objet ainsi retiré passe directement à rejected, alors que la définition 5.6 et l'algorithme le remettent en quarantaine ;
  - `PolicyEvaluator.prematureConfirmationRate` ne compte que les motifs `demoted` et `invalidated` : ces retraits n'entrent pas dans d_t ;
  - D4-11 (« aucune rétrogradation ordinaire ») s'explique ainsi : la rétrogradation par absence de réobservation est masquée, et non absente.
- Correction appliquée : aucune dans le code d'E3 (règle 18). Le rejoueur admet `expired` depuis confirmed quand w est atteint, et il ne compte pas ces objets dans d_t, comme les runs enregistrés. Compter les décisions `confirmed → expired` du corpus relève d'E4.3 (non fait ici : E4.1 ne lit pas le corpus). Si elles sont nombreuses, l'effet sur M4 (réglage des seuils, verdicts de H3) est à évaluer, et une relance relèverait d'une décision de l'auteur.
- Impact sur la thèse : algorithme 1 (ordre des tests de l'étape 1), définition 6.10, section 6.4.2 ; lecture de D4-11 et de la section 8.4 ; d_t rapporté par E3 est une borne inférieure de ce que la définition vise.
- Mesure d'E4.3 (`mesureD422` de `results/E4/E4.3-audit.json`) : 9 542 décisions `confirmed → expired` sur E3, 554 sur E4.R. Recompter d_t avec ces retraits ne fait franchir ε+ à **aucun cycle** des 40 runs d'E4.R : d_t ne porte que sur les objets confirmés aux H derniers cycles, et un objet ne peut expirer qu'après w cycles sans observation ; avec H = 3 et w ≥ 3 le plus souvent, la fenêtre de d_t se referme avant. La crainte formulée à E4.1 (durcissement privé de son signal par ce seul masquage) est donc infirmée sur E4.R, pour cette raison et non parce que ces retraits sont rares : d_t ne peut presque jamais voir une perte de réobservation, quel que soit le motif enregistré. Le premier effet demeure : 9 542 objets confirmés passent à rejected sans repasser par la quarantaine.
- Décision de l'auteur : à prendre.

## D4-23 — Indépendance du rejoueur : indépendance de code, pas de concepteur
- Élément du chapitre : règle 22 ; `spec/audit-spec.md`, § 4.
- Constat : le rejoueur (`rejoueur/`, Python, sans import ni appel du code Java) est écrit d'après le chapitre, `spec/*.md` et les écarts. Mais il a le même auteur que le reste du dépôt, qui a lu le contrôleur à E3 et à E4.0, et, pour écrire le générateur d'E4.1, `Policy.java` et la partie de `ReinjectionService` qui enregistre les décisions. Après le premier passage, `PolicyEvaluator` a été lu pour analyser l'écart de D4-22 ; la relecture de la définition 6.10 a alors conduit à resserrer e_t (« plutôt que par promotion ») et d_t (retraits postérieurs à la confirmation). Aucun échec n'avait été observé sur ces deux points : ce sont des alignements préventifs. Le rejeu de gouvernance a retrouvé les décisions du premier coup (14/14 au volet strict), sans modification de la logique de décision.
- Correction appliquée : consigné. Le rejeu Java d'E3.6 reste un repère à E4.2.
- Impact sur la thèse : section 8.4, limites : décrire le rejoueur comme une seconde implémentation, écrite d'après la spécification, sans dire qu'elle est due à un tiers.

## D4-24 — Ce qu'E4.1 demande de préciser dans les critères avant le gel
- Élément du chapitre : `docs/E4-criteres.md` (champs neutres, X2, X5, grammaire, « déduit d'un texte ») ; `docs/E3-protocole.md` (M3).
- Constat :
  1. Sous M3, le protocole ne donne pas la formule de l'utilité (« la qualité moyenne q̄ des candidats (et le coût) ») : le rejoueur prend `utility` pour une entrée, et J2-fort la contrôle seulement par Ū. Sous M3, `coverage` n'entre dans aucun calcul : la mutation n'est pas détectable (cas `L-M3-coverage`).
  2. X5 sur une proportion : une altération qui ne change aucune alarme n'est pas détectable, car aucune statistique de Page-Hinkley n'est enregistrée (cas `L-X5-faible`, δ relatif de 1e-3). Le tableau des mutations l'annonçait détectée par J2-fort.
  3. Le rejoueur lit dans des noms deux éléments que rien d'autre ne porte : la série d'un indicateur de nouveauté dont le concept n'est pas une cible (`Indicator.name`), et le cycle d'une révision de O^e (`ChangeRequest.name`, `S4-c9`). Or les champs neutres excluent les noms, et `requestDate` n'est pas renseigné (D4-18). Sous S4, c'est un élément de plus nécessaire à J2 : nouveau, absent de D3-25 et de la liste close B1–B8.
  4. X14 n'est visible que si la décision retirée change la stabilité d'une décision suivante ou fait apparaître une sortie manquante. Le rejoueur vérifie donc aussi l'absence de sortie manquante aux cycles sans décision.
- Correction appliquée : portée dans les critères gelés (`docs/E4-criteres.md`, `config/mutations-e4.json`) : `coverage`, `EvaluationCriterion.weight` et `admissibilityThreshold` neutres sous M3 ; valeur d'un indicateur de domaine neutre, sa suppression restant un site de X5 ; `Indicator.name` et `ChangeRequest.name` retirés des champs neutres et comptés « déduits d'un texte » ; cycle de révision déclaré comme tel avec le verdict, sans ajout au métamodèle.
- Impact sur la thèse : section 6.3.6 si le cycle de révision doit être un attribut.
- Décision de l'auteur (04/11/2026) : texte du gel validé, cycle de révision compté « déduit d'un texte » et non complément.

## D4-25 — E4.1 : attendus et contrôles modifiés après le premier passage
- Élément du chapitre : `docs/E4-protocole.md`, E4.1 ; `docs/E4-criteres.md`, E4.1.
- Constat : le premier passage a donné 41 verdicts attendus sur 51. Causes :
  - 5 cas justifiables refusés à tort par le rejoueur (`expired` depuis confirmed, D4-22) : défaut du rejoueur, corrigé après analyse ;
  - 3 attendus faux, écrits par erreur (C-B1, C-B4, C-B7 : J1 attendu « ok » alors que `spec/audit-spec.md`, § 2, dit qu'une décision qui demande un complément échoue au volet strict, par J1 si un chemin le lit) : attendus corrigés ;
  - 2 mutants non détectés (X5-suppression, X14) : défaut de l'audit, corrigé par deux contrôles ajoutés au rejoueur (séries complètes, sorties manquantes).
  Aucun verdict de l'auditeur n'a été forcé. E4.1 ne porte sur aucune donnée réelle : ces corrections précèdent l'audit, comme le demande le prompt 2. Les cas `L-*` documentent des limites : leur attendu est « non détecté ».
- Correction appliquée : passage final conforme à `results/E4/E4.1-validation.json`.
- Impact sur la thèse : aucun.

## D4-26 — Audit E4.3 : défauts du rejoueur vus sur le corpus, et résultats des deux passages
- Élément du chapitre : `spec/audit-spec.md`, § 4.2 ; D2-15, D3-15 ; règle 22.
- Constat : le premier passage sur E4.R donne 348 échecs de J2 sur 17 834 décisions (`results/E4/E4.3-audit-passage1.json`). Trois causes, analysées une à une dans la relecture de l'algorithme 1 et de D3-15 :
  1. 73 décisions `accepted` de prédictions : `ReinjectionDecision.policy` désigne `theta-assertion`, dont les seuils sont ceux de la position nominale, alors que θ_rej, θ_acc et w suivent la position de la chaîne, seul r étant propre aux assertions (D3-15). Le rejoueur lisait les seuils de la politique désignée ;
  2. 225 décisions `domainConflict` : une réobservation dépendante d'un objet rejeté enregistre n = 0 ; n n'entre pas dans la règle pour un objet rejeté, et le rejoueur le contrôlait ;
  3. 45 décisions `quarantined` : une réobservation met à jour la qualité sans repasser par P_θ (algorithme 1, étape 2) ; le rejoueur appliquait θ_rej à chaque décision.
  Les 5 autres font l'objet de D4-27.
  Ce sont des défauts du rejoueur, écrits avant de voir le corpus et qu'E4.1 n'a pas exercés (les référentiels construits n'ont ni position différente pour les prédictions confirmées, ni fond dépendant, ni qualité variable). Un quatrième constat, indépendant : les noms communs des runs d'E3 et d'E4.R mélangeaient J1 et J3 dans le premier calcul d'agrégation ; corrigé (clé par empreinte), sans refaire aucun audit.
- Correction appliquée : trois corrections du rejoueur, conformes à l'algorithme 1 et à D3-15. Critères inchangés. Les deux passages sont conservés et rapportés.
- Impact sur la thèse : section 8.4 ; figure 5.2 : `policy` d'une décision de prédiction ne dit pas les seuils appliqués, ce que le rejeu doit reconstituer depuis la configuration.

## D4-27 — Une qualité égale à θ_acc n'est pas promue : seuil élargi depuis la simple précision
- Élément du chapitre : définition 5.5 (q(k) ≥ θ_acc) ; définition 6.3 (ii) (seuils lus dans le référentiel) ; D3-25 (précision).
- Constat : 5 décisions `quarantined` d'E4.R et 93 de toute la population d'E3 remplissent q ≥ θ_acc et n ≥ r sans confirmation. La qualité enregistrée y est égale au seuil (`egalitesSeuil` de `results/E4/E4.3-audit.json`). Cause, lue dans le code après analyse : les seuils sont relus dans le référentiel en simple précision, puis élargis (0,85 devient 0,8500000238…), alors que la qualité reste en double précision (0,85) : le test du prototype est faux à l'égalité exacte, et l'objet ne monte pas. La connexion causale (règle 14) introduit donc une petite différence avec la définition 5.5. Sur E3, ces décisions portent deux noms : `dec-s3-1-8@3` (90 runs) et `dec-s6b-15-1@15` (3 runs) ; sur E4.R, le premier seul (5 runs). La double précision de la qualité n'étant pas enregistrée, le référentiel seul ne permet pas d'expliquer ces décisions : l'audit les signale, et c'est la lecture du code qui en donne la cause.
- Correction appliquée : aucune. Les critères fixent des décisions identiques sans tolérance : ces décisions restent des échecs de J2, et K4-audit n'est **pas satisfait** sur E4.R (5 échecs sur 16 793 décisions des strates). Elles ne sont pas reclassées.
- Impact sur la thèse : section 8.4 ; dire que la décision enregistrée s'écarte de la définition 5.5 à l'égalité, et que l'audit l'a trouvée : c'est un résultat de l'audit. Recommandation à porter : enregistrer les grandeurs dans la précision utilisée par la décision, et comparer les seuils dans cette même précision.
- Décision de l'auteur (05/11/2026, avant les mutations) : la clause gelée s'applique à la lettre, « non confirmée si une décision n'est pas retrouvée même avec compléments » ; elle prime sur la clause « partiellement confirmée ». Critères inchangés, aucun reclassement, pas de relance d'E4.R. La nuance est portée par le second niveau du verdict (D4-4).

## D4-28 — Strates `expired` : 16 965 décisions hors strates
- Élément du chapitre : `docs/E4-criteres.md`, strates d'E4.3.
- Constat : le tableau gelé donne 34 901 décisions pour les deux lignes `expired`. Le tirage en trouve 8 394 depuis tentative et 9 542 depuis confirmed ; les 16 965 autres sont des décisions d'objets déjà rejetés et réobservés, qui gardent leur motif `expired` (D2-15, 3). Elles n'étaient prévues dans aucune strate.
- Correction appliquée : aucune sur les critères ; elles restent hors de l'échantillon d'E3. J2 les couvre dans le contrôle de toute la population (sans échec), et E4.R les audite exhaustivement (1 041, sans échec), rapportées à part.
- Impact sur la thèse : aucun.

## D4-29 — K4-mutation non satisfait : 6 mutants X14 sur des objets déjà rejetés
- Élément du chapitre : `spec/mutations.md` (X14, détection par J1 ou J2) ; section 6.5.4, volet (c) ; D2-15 (3).
- Constat : 828 mutants détectés sur 834, 20 témoins acceptés sur 20 (`results/E4/E4.4-mutations.json`). Les 6 non détectés sont tous de X14 : 3 décisions `lowQuality` et 3 décisions `expired` d'objets déjà rejetés et réobservés. Une telle décision ne change aucun statut, et sa stabilité n'entre dans aucune règle ; les candidats réobservés ne sont pas enregistrés, si bien que rien ne permet de savoir qu'une observation manque. Le contrôle des conflits par cycle ne couvre que `domainConflict` et `dataConflict`.
- Correction appliquée : aucune. Selon la règle fixée d'avance, ces 6 mutants sont classés **défaut de l'audit**, sans reclassement. L'explication ci-dessus est rapportée avec eux : ce ne sont pas des mutations qui « échappent à l'audit sans explication », au sens de la règle de verdict.
- Impact sur la thèse : section 6.5.4 et section 8.4 : la suite des décisions d'un objet rejeté n'est pas vérifiable. Pour la rendre vérifiable, il faudrait enregistrer les candidats du cycle, ou leur nombre par objet.

## D4-30 — Portée du volet (c) et d'E4.5
- Élément du chapitre : `spec/mutations.md` (falsification cohérente) ; `spec/questions-audit.md` ; `docs/E4-protocole.md`, E4.5.
- Constat :
  1. La falsification cohérente est faite sur un référentiel construit (E4.1, cas `T-falsification`), et non sur un référentiel du corpus : recalculer toutes les grandeurs dérivées d'un vrai run demanderait de le rejouer. Elle reste descriptive, et son attendu est vérifié : non détectée par J1–J3, révélée par l'empreinte.
  2. Plusieurs opérateurs n'ont pas de site dans certains référentiels : 4 comparateurs sur 5 pour X10 et X11 (aucun `domainConflict`), 2 pour X12. Ils sont comptés « sans site », ni succès ni échec. Le plan prévoyait 1 200 mutants ; le dédoublonnage des sites, l'exclusion des champs neutres et ces cas en laissent 834.
  3. Les temps de réponse sont mesurés sur 6 référentiels d'E4.R, et non sur les 40, chaque réponse étant répétée 10 fois après un échauffement. Les décomptes portent sur les 40.
- Correction appliquée : consigné ; aucune de ces décisions n'entre dans un verdict.
- Impact sur la thèse : section 8.4 (limites).

## D4-31 — E4.6 non réalisé ; E4.7 et E4.8 : lecture
- Élément du chapitre : `docs/E4-protocole.md`, E4.6 à E4.8 ; plan, section 11 ; H4-a.
- Constat :
  1. E4.6 n'est pas réalisé (décision de l'auteur du 05/11/2026, permise par les critères : facultatif). QA6, QA7, QA9 et QA10 ne sont exercées que par les cas construits d'E4.1, et restent non exercées sur données réelles.
  2. J3 : 6 590 appels au raisonneur, contre 34 240 selon la formule 2 (|J| + 1), parce qu'une justification répétée est servie par le cache du double oracle.
  3. Additivité de TreeSHAP : base + attributions ne retrouve pas le score à la tolérance de la simple précision (écart médian 1,6e-4, maximal 5,2e-3, en dessous de 0,01 pour toutes les attributions). La cause n'est pas établie ; l'hypothèse est que Smile pondère les arbres dans le score et non dans les attributions. La condition « somme = score » n'est donc pas vérifiée au sens strict.
  4. X-cohérence ontologique : aucune des 17 variables de s6 ne porte le nom d'un concept ou d'une propriété du référentiel. Les explications de s6 ne parlent pas le langage de l'ontologie, faute de correspondance enregistrée entre variables et concepts. La mesure par égalité de nom est sommaire, et ne prouve pas qu'aucun lien n'existe.
  5. Les attendus sur l'importance sont observés pour s6a (clics) et s6b (évaluations). Le changement après c* sous S2 reste faible (`clicsCoupure` de 17,6 % à 21,1 %).
- Correction appliquée : aucune ; rapporté tel quel. E4.8 reste descriptif et hors du verdict de H4.
- Impact sur la thèse : section 8.4 ; pour la seconde partie de H4-a, écrire « faisabilité et complétude » (377 explications sur 377), et non « fidélité stricte ». Une attribution décompose un score : elle n'établit pas une cause.
