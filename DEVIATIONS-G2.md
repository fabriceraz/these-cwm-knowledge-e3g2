# Écarts de la génération 2

Identifiants **D5-n**, au format des écarts d'E1 à E4.

## D5-1 — Construction hors ligne avec Maven 3.9.9
- Élément du chapitre : aucun ; règle 6 (pas de dépendance réseau).
- Constat : `mvn -B -q verify` sous Maven 3.10.0 échoue sur `maven-jar-plugin:3.5.1` : `zstd-jni:1.5.7-9` est à télécharger, et la connexion est coupée.
- Correction appliquée : construction avec Maven 3.9.9 (`~/tools/apache-maven-3.9.9`), option `-o`, Java 21. 95 tests, aucun échec (`results/G2/G2.0-verify.log`).
- Impact sur la thèse : aucun.

## D5-2 — Spécification v2 en projet
- Élément du chapitre : définitions 5.5, 5.6, 6.9, 6.10, 6.15 ; algorithmes 1 et 2 ; équation 6.5 ; figures 5.1, 5.2 et 6.3.
- Constat : les corrections issues d'E2 à E4 modifient ces éléments.
- Correction appliquée : `spec/corrections-g2.md` donne l'ancien et le nouveau texte. Il ne fait foi qu'une fois validé par l'auteur ; les PDF du 03/11/2026 restent la référence de la génération 1.
- Impact sur la thèse : chapitres 5 et 6, à reprendre après la génération 2. Proposition 5.5 à reformuler si le retrait en cascade est retenu.
- Décision de l'auteur (05/11/2026) : document validé, recommandations P1 à P5 retenues, utilité à validation différée intégrée (C6-7, lot V).

## D5-3 — Délai de la validation différée
- Élément du chapitre : équations 6.6 et 6.7 ; règles 11 et 16 ; `docs/analyse-reajustements-E2-E4.md`, L2.
- Constat : l'analyse disait la validité à t + 2 connue au cycle t + 2. Les règles et définitions se valident sur « à suivre à la fenêtre suivante » (`ValidityEvaluator`) : la fenêtre t + 2 n'est étiquetée qu'au cycle t + 3.
- Correction appliquée : D = 3 pour toutes les familles (C6-7) ; analyse corrigée, avec mention de la date.
- Impact sur la thèse : aucun sur E1 à E4. Limite à dire : le signal a trois cycles de retard, et Q4v n'en est pas indépendant.

## D5-4 — Ontologie : écarts au projet, et conflit acquis masqué par (V2)
- Élément du chapitre : définitions 5.4 et 5.5 ; `docs/socle-commun-ontologie.md`.
- Constat : le contrôle sur 2013 écarte plusieurs axiomes du projet, dont `Diplome ⊑ ∃aActivite.Activite`, incompatible avec une ABox par fenêtre. Le total est de 49 axiomes logiques, et non 75 à 90. Par ailleurs, (V2) sur O^act rejette en `dataConflict` un candidat qui ne contredit les données qu'à cause d'un objet confirmé.
- Correction appliquée : `spec/ontologie-g2.ofn`, `spec/ontologie-g2-relecture.md` ; correction C5-9 (V2e) ajoutée à `spec/corrections-g2.md`.
- Impact sur la thèse : annexe C ; définitions 5.4 et 5.5.
- Décision de l'auteur (05/11/2026) : tous les avis de la relecture sont retenus, C5-9 comprise ; ontologie gelée.

## D5-5 — C5-8 sans objet dans le prototype
- Élément du chapitre : correction C5-8 (mémoire de s2).
- Constat : à la lecture du code, TANE énumère déjà toutes les dépendances, et un candidat identique à un objet rejeté est reconnu sans test logique, comme réobservation qui reste dans Γ. Le comportement décrit par C5-8 existe donc, et un masquage n'apporterait aucun candidat nouveau.
- Correction appliquée : aucun code pour C5-8. Le constat de D2-17 reste à expliquer autrement : les 5 appels par cycle ne sont pas attribués.
- Impact sur la thèse : retirer la mémoire de s2 des corrections annoncées.

## D5-6 — Validation différée : réutilisation de la règle de validité
- Élément du chapitre : C6-7 (« distinct d'`evaluation-e3` ») ; règle 16.
- Constat : recopier les règles de validité de `ValidityEvaluator` créerait deux définitions divergentes.
- Correction appliquée : `DeferredValidator`, dans `experiments-e3`, appelle ce code avec u = t − 3 et l'horizon 2 seulement, sans autre accès aux fenêtres. Il exige D > 2. Les prédictions de s6 sont comptées par assertion, et non par objet, faute de quoi une exécution ne donnerait qu'un cas.
- Impact sur la thèse : C6-7. Le test à données futures altérées reste à faire ; il est prévu avec le pilote.

## D5-7 — Lot G sans métamodèle
- Élément du chapitre : tableau de synthèse de `spec/corrections-g2.md` (MM-n rattachés au lot G).
- Constat : `reopened` et les propriétés obligatoires demandent `models/g2` dès qu'un lot est actif.
- Correction appliquée : l'option `g2.traces` est indépendante des lots ; le lot G ne porte que le coût et le budget, de sorte que son ablation garde les traces.
- Impact sur la thèse : aucun.

## D5-8 — Lecture de 2014 par l'essai de l'étape 4
- Élément du chapitre : règle de réglage sur 2013 ; règle 16.
- Constat : l'essai `results/G2/essai` a joué 8 cycles sans garde : son indicateur Q4 lit les fenêtres t + 1 et t + 2 aux cycles 7 et 8, donc 2014.
- Correction appliquée : `g2.lastCycle` et `limitReads` lèvent une exception sur toute lecture interdite. Ce Q4 n'a réglé aucun paramètre ; les pilotes et le contrôle tournent sous la garde, sans exception levée. La garde remplace le test à données futures altérées prévu par D5-6.
- Impact sur la thèse : à dire dans les limites de la génération 2.

## D5-9 — Coût : justifications et test de cohérence
- Élément du chapitre : proposition 6.8 ; A9.
- Constat : une première optimisation (contenu identique à la réobservation) n'a rien changé et a été retirée. Les justifications recalculées à chaque cycle pour un conflit acquis coûtaient 5 692 appels contre 1 453 sans elles, à décisions identiques. Un seul test d'Openllet a duré 1 040 s sur 1 349 s de cohérence (`results/G2/diagnostic-avec`).
- Correction appliquée : un conflit acquis déjà enregistré ne recalcule plus sa justification. Sans les individus de familles d'activité (`results/G2/diagnostic-sans`), le contrôle passe de 1 595 s à 404 s, avec les mêmes indicateurs de synthèse et les mêmes tailles de configuration.
- Impact sur la thèse : le retrait des individus est une décision de l'auteur (`docs/G2-criteres.md`).

## D5-10 — Conséquences du pilote pour le lot A2
- Élément du chapitre : `docs/socle-commun-ontologie.md` (« alimentent `refusedRatio` »).
- Constat : `refusedRatio` reste à 0 dans `E3Run`. Les contraintes A2 portent sur les données, et non sur un objet confirmé : elles ne peuvent pas déclencher `invalidated` directement.
- Correction appliquée : aucune ; A2 reste descriptif. `invalidated` ne sera pas exercé sur les données réelles.
- Impact sur la thèse : retirer cet effet attendu du socle commun.

## D5-11 — Décisions d'avant campagne
- Élément du chapitre : `docs/G2-criteres.md`, section 6 ; protocole d'E2 (4 cycles, 10 graines, K-temps).
- Constat : le lanceur d'E2 n'a pas les lots, K-temps n'a pas de levier sur H2, et le coût limite le plan.
- Correction appliquée : E2G2 sur 16 fenêtres avec `E3Run`, 5 graines, sans K-temps, avec témoin A/A ; ABox sans individu de famille d'activité. Après ce retrait, M0 reste long : quelques tests d'Openllet durent environ 1 000 s chacun (cycle 7 du pilote).
- Impact sur la thèse : E2G2 ne se compare pas directement à E2.
- Décision de l'auteur (06/11/2026) : les six recommandations sont retenues.

## D5-12 — K-temps rétabli sur PostgreSQL après le gel
- Élément du chapitre : `docs/G2-criteres.md` (commit `b99ec37`), H2 ; décision 3.
- Constat : PostgreSQL 18 est installé (service `postgresql-x64-18` actif, port 5432). La vérification du 05/11/2026 avait conclu à tort à son absence. La campagne E2G2 a été arrêtée après 2 minutes, aucun run terminé, aucun résultat lu.
- Ancien texte : « K-temps est retiré (décision 3) : sans PostgreSQL, H2 ne donne pas de levier, et aucun critère ne repose sur un temps de requête. »
- Nouveau texte : critère K2-temps sur PostgreSQL 18, Wilcoxon sur les 22 requêtes, Holm sur {K2-temps 2014B, K2-temps 2014J, K2-qualité} ; verdict propre à E2G2, avec au moins l'un de K2-temps ou K2-qualité, comme la règle gelée d'E2.
- Correction appliquée : chaque run enregistre son état SQL et ses statistiques confirmées en fin de présentation, sans effet sur les décisions. La mesure sur PostgreSQL se fait après la simulation.
- Impact sur la thèse : section de validation d'E2G2.
- Décision de l'auteur (06/11/2026) : K-temps rétabli.

## D5-13 — K2-qualité redéfini sur Q6u, pendant la campagne
- Élément du chapitre : `docs/G2-criteres.md` (commit `795409b`), K2-qualité ; D3-21.
- Constat : Q6a ne peut pas varier entre C2 et C0. Seul un axiome de O^e conduit à `EtudiantASuivre`, et les règles apprises concluent sur `PreditARisque` ou `PreditReussite` : Q6a vaut 0,4937 sur les trois runs de 2013 examinés. D3-21 l'avait établi, et le critère gelé l'a ignoré par erreur.
- Ancien texte : « K2-qualité : Q6a sur 2014, C2 contre C0, sous la même ontologie. »
- Nouveau texte : « K2-qualité : Q6u sur 2014, C2 contre C0, sous la même ontologie », Q6u étant le F1 de Q6a ∪ Q6b.
- Correction appliquée : Q6u est calculé après la campagne, à partir des référentiels et des données, avec contrôle sur les Q6a et Q6b enregistrés. Aucune fenêtre de 2014 n'a été lue avant cette modification. Le changement porte sur des documents : le code et les classes des runs sont inchangés, mais les runs qui démarrent après ce commit enregistrent un autre `gitCommit`, sans effet sur leurs décisions.
- Impact sur la thèse : à dire comme une modification de critère en cours de campagne, avant toute lecture.
- Décision de l'auteur (06/11/2026) : redéfinition retenue.

## D5-14 — Openllet limité sur la cohérence avec l'ABox
- Élément du chapitre : double oracle (D-45, D-46), règle reprise par E2 à E4 ; `DualOracle.consistentOnly`.
- Constat : les trois runs sans O n'avaient pas fini après 12 h 18, 7 h 55 et 1 h. Reproduction : au cycle 4 de S0-M0-g0, sur 27 576 axiomes, HermiT répond « cohérent » et Openllet dépasse 2 minutes. Les règles apprises en cause ont la forme `∃aPasse.EvaluationReussie ⊑ PreditReussite`. La cause interne à Openllet est une hypothèse, non vérifiée.
- Correction appliquée : propriété `oracle.openlletTimeoutMs`, sans effet par défaut. Au-delà de la limite, seule la réponse de HermiT compte, et le cas est compté dans `openlletTimeouts`. Avec 120 s, le run sans O se termine en 2 h 05 de réinjection : 61 tests sur 149 interrompus, soit 41 %, et aucun désaccord sur les 88 autres. Le temps d'Openllet étant presque entièrement dû aux interruptions, la limite de campagne est de 30 s. Elle ne change une décision que si Openllet conclut autrement que HermiT dans la limite.
- Lecture : le résumé de ce run de contrôle, dont Q3 et Q4 sur 2014, a été affiché. Il porte sur la seule condition sans O, descriptive, et n'a réglé aucun paramètre. Les 15 runs de la campagne interrompue sont conservés dans `results/G2/E2G2-interrompue`, sans être lus, et E2G2 repart entière sur un seul commit.
- Impact sur la thèse : le croisement des raisonneurs porte sur la TBox et sur les tests de cohérence avec ABox conclus dans la limite ; le nombre de tests interrompus est à rapporter par condition.
- Décision de l'auteur (06/11/2026) : arrêter la campagne, résoudre le problème, relancer E2G2.

## D5-15 — (V2) vide après des données nouvelles, et corrections d'avant la relance
- Élément du chapitre : algorithme 1, définition 5.4, proposition 5.2 ; `docs/G2-criteres.md` (K2-sûreté, commit `5c12ac0`).
- Constat : le contrôle de Q6u a montré Q6a = 0 aux cycles 13 à 15 des 10 runs C2 et A/A. Sur C2 g0, `EtudiantInactif ⊑ PreditARisque` et `ChargeElevee ⊓ ∃aPasse.EvaluationReussie ⊑ PreditReussite`, confirmées, sont contredites par A_13 : O^act ∪ A_t est incohérente, (V2) est vide, et des objets sont confirmés sans contrôle réel. Q1 ne le voyait pas.
- Ancien texte de K2-sûreté : « Nouveaux concepts insatisfiables, C2 : 0 sur tous les runs ; C1 > 0, sinon le test est sans objet. »
- Nouveau texte : la même mesure, plus « O^act ∪ A_t cohérente à chaque cycle de C2 évalué par Q6 ».
- Correction appliquée : C5-10 (`spec/corrections-g2.md`), lot C. À l'étape 1, un objet en quarantaine n'est plus testé que par (V1e) et (V2e), contre O^e : ce sont les seuls verdicts dont l'étape dépend, ce qui évite les tests les plus lents. Q6 enregistre `dataConsistent`. Les 40 runs sont conservés dans `results/G2/E2G2-defaut-V2`.
- Lecture : ce diagnostic a demandé de lire Q6a sur 2014 pour C2 et C0, et l'état des objets aux cycles 11 à 14. Aucun paramètre n'a été réglé à partir de ces valeurs.
- Limites non corrigées : sous la condition sans O, les règles du lot B emploient des concepts que l'ABox d'E3 n'instancie pas ; c'est une limite de cette ablation, descriptive. La cause interne de la lenteur d'Openllet reste une hypothèse.
- Impact sur la thèse : algorithme 1 et proposition 5.2.
- Décision de l'auteur (07/11/2026) : corriger les défauts et relancer E2G2.

## D5-16 — Volet complémentaire E2G2-I, hors verdict de H2
- Élément du chapitre : définition 5.1 (réinjection sémantique), définition 5.3 (ontologie active), proposition 5.1 (monotonie) ; protocole d'E2 (I4b, I6).
- Constat : E2G2 mesure le monde clos en efficience et en innocuité, le monde ouvert en efficacité et en sûreté, mais ni le coût de l'inférence sur O^act ∪ A_t ni les réponses gagnées concept par concept.
- Correction appliquée : volet E2G2-I (`docs/G2-inference-protocole.md`), critères gelés seuls avant le pilote (`docs/G2-criteres-inference.md`, commit `dcb9d60`). Lecture seule des 15 référentiels C0, C2 et A/A ; aucun run nouveau.
- Impact sur la thèse : complément à la section de validation d'E2G2 ; ne change ni les critères ni le verdict de H2.
- Décision de l'auteur (07/11/2026) : les quatre recommandations des critères (KI-coût descriptif, 35 concepts, C0, C2 et A/A, hors verdict).

## D5-17 — Analyse bayésienne complémentaire d'E2G2 et d'E2G2-I
- Élément du chapitre : protocole d'E2 (comparaisons appariées, Wilcoxon et Holm) ; `docs/G2-criteres.md` ; `docs/G2-criteres-inference.md`.
- Constat : les paires (graine, cycle) d'une même graine ne sont pas indépendantes, ce que les tests prévus ignorent.
- Correction appliquée : analyse hiérarchique par MCMC (`docs/G2-criteres-bayes.md`, commit `880f060`), gelée avant toute lecture des temps de K2-temps, de Q6u et du pilote d'E2G2-I. Échantillonneur en Python standard, validé sur données synthétiques avant usage.
- Impact sur la thèse : annexe méthodologique, renvois dans les sections de validation ; aucun verdict n'en dépend.
- Décision de l'auteur (07/11/2026) : les quatre recommandations des critères bayésiens.

## D5-18 — Abandon d'Openllet dans la génération 2
- Élément du chapitre : leçon d'E1 (double oracle HermiT et Openllet, D-45, D-46) ; `docs/G2-criteres.md` (oracles, D5-14) ; `docs/G2-criteres-inference.md` (KI-oracles).
- Constat : sous la limite de 30 s, Openllet n'a abouti sur aucun des 16 états du pilote d'E2G2-I ; en E2G2, il était déjà interrompu sur une part des tests de cohérence avec l'ABox (D5-14). Le second oracle ne contrôle plus rien.
- Ancien texte (`docs/G2-criteres-inference.md`) : « KI-oracles : désaccords HermiT et Openllet sur les réponses, rapporté, avec les interruptions. » Ancien texte (`docs/G2-criteres.md`, oracles) : « HermiT et Openllet ; Openllet limité à 30 s sur la cohérence avec l'ABox, cas interrompus comptés par run (D5-14). »
- Nouveau texte : HermiT seul. KI-oracles est retiré ; les réponses d'Openllet déjà calculées par la campagne E2G2-I sont conservées dans la sortie, mais ne sont pas analysées.
- Correction appliquée : propriété `oracle.single=true` (DualOracle à un seul raisonneur), utilisée par les campagnes suivantes de la génération 2.
- Impact sur la thèse : la leçon du double oracle n'est plus appliquée en génération 2 ; à dire dans les limites, avec la raison.
- Décision de l'auteur (07/11/2026) : ne plus prendre Openllet en compte.

## D5-19 — Corrections issues du diagnostic d'E2G2
- Élément du chapitre : algorithme 1, définitions 5.2, 5.4, 5.5, section 5.2.3 ; `docs/G2-criteres.md` ; charge W ; métamodèle de la génération 2 ; ontologie gelée.
- Constat : `docs/G2-diagnostic-E2G2.md`. Sous C2, aucune prédiction n'est confirmée en 2014, parce que des règles à exceptions entrent dans la TBox comme axiomes stricts (A1), que le premier objet confirmé garde la priorité (A2), qu'aucune validation ne suit la confirmation (A3) et que les lots de prédictions sont indivisibles (A4).
- Correction appliquée : C5-11 à C5-14 (`spec/corrections-g2.md`), lots R, A, D et M, désactivés par défaut ; indicateurs Q6r et taux de lots confirmés ; charge W' et erreur d'estimation des cardinalités ; lancement décalé avec relance ; attributs du métamodèle de la génération 2 toujours écrits ; ontologie v2 (`PreditSansSuivi`) derrière une option ; critères révisés à geler après un essai à blanc sur 2013.
- Lecture : le diagnostic a lu 2014. Les corrections sont fondées sur des mécanismes, réglées sur 2013 seulement, et évaluées sur des données neuves (S2, graines 10 à 14). Une relance d'E2G2 sur 2014 sera rapportée comme une confirmation a posteriori. Les résultats actuels d'E2G2 sont conservés et rapportés.
- Impact sur la thèse : algorithme 1 (C5-11 à C5-14), statut des règles apprises, section de validation d'E2G2.
- Décision de l'auteur (07/11/2026) : retenir les seize solutions S1 à S16.

## D5-20 — Campagne E2G2-I interrompue et replanifiée sur E2G2v2
- Élément du chapitre : volet E2G2-I (`docs/G2-inference-protocole.md`, `docs/G2-criteres-inference.md`, commit `dcb9d60`).
- Constat : E2G2-I mesurait les référentiels d'E2G2, c'est-à-dire l'état que les corrections de D5-19 remplacent. Sous C2, O^act y contient des règles à exceptions comme axiomes stricts, que le lot R retire de la TBox, et ce sont elles qui rendaient la réalisation 10 à 30 fois plus lente au pilote. Openllet y était interrogé, alors que D5-18 l'abandonne. L'ontologie v2 renomme un des 35 concepts de la charge.
- Correction appliquée : campagne arrêtée le 07/11/2026 à la demande de l'auteur, après les 120 contrôles (120 valides, Openllet interrompu sur les 120) et 10 mesures sur 120 ; aucune sortie n'avait été écrite. `G2Inference` prend désormais la campagne et le scénario en paramètres, avec une base et une ABox par graine de données pour S2.
- Ancien texte (`docs/G2-criteres-inference.md`) : « Corpus : 15 référentiels C0, C2, A/A d'E2G2, empreintes vérifiées avant et après » ; « Chronométrage : HermiT seul ; Openllet pour les réponses, limité à 30 s » ; « Répétitions : 1 échauffement + N, N = 10, ou 5 si le pilote de 2013 estime le volet à plus de 8 h ».
- Nouveau texte : corpus = 15 référentiels C0, C2 et A/A de la campagne E2G2v2 (scénario S2, graines de données 10 à 14), sous l'ontologie v2 ; HermiT seul, Openllet non interrogé, KI-oracles retiré (D5-18) ; N fixé par un nouveau pilote sur 2013 des référentiels d'E2G2v2, avec la même règle (10, ou 5 au-delà de 8 h estimées). Les autres critères (KI-contrôle, KI-monotonie, KI-gain, KI-coût) sont inchangés.
- Lecture : le pilote du 07/11/2026 (`results/G2/E2G2-inference-pilote.json`) reste comme mesure de l'état d'E2G2 ; il n'entre pas dans le volet replanifié.
- Impact sur la thèse : E2G2-I porte sur la réinjection corrigée ; l'écart de coût observé au pilote d'E2G2 se rapporte comme un symptôme du défaut A1.
- Décision de l'auteur (07/11/2026) : arrêter E2G2-I et la relancer après E2G2v2, avec des paramètres fixés d'après cette campagne.

## D5-21 — Révision d'E3G2 ; règles à exceptions jamais confirmées
- Élément du chapitre : section 6.2.6 (compteurs observants), C5-11 et C5-13 (`spec/corrections-g2.md`) ; `docs/G2-criteres.md` (section 4, E3G2) ; `config/g2.json` (`ciblesConcepts`).
- Constat : `docs/G2-diagnostic-E3G2.md`. (1) Sous le lot R, s1 produit des règles à exceptions de la famille statistique, alors que `config/strategies-e3.json` lui déclare la seule famille logique : aucun cycle n'est observant pour elles, leur stabilité reste nulle et elles ne sont jamais confirmées (essai à blanc d'E2G2v2, C2 g0 : 40 décisions de s1, toutes en quarantaine). (2) `PreditReussite -> Diplome` dans les concepts cibles du capteur est un contresens, et la clé ne correspond plus à rien sous l'ontologie v2. (3) La validité du lot D ne lisait pas sous la garde de lecture du lot V. (4) Le lanceur cherchait C0 pour construire la base de chaque graine S2, condition qu'E3G2 n'a pas.
- Correction appliquée : (1) sous le lot R, `E3Run` ajoute la famille statistique aux stratégies de base s1, sans toucher `config/strategies-e3.json` ; (2) clé `ciblesConceptsV2` dans `config/g2.json`, sans cible pour `PreditSansSuivi`, lue sous `g2.ontologie=v2` ; (3) `ruleValidity` sous `limitReads(t − 1)` ; (4) première vague S2 : C0 s'il existe, sinon M1, sinon le premier run de la graine. Sans les lots R, D et sans l'ontologie v2, rien ne change.
- Lecture : l'essai à blanc d'E2G2v2 lancé au commit `3e56565` est invalide pour le lot R ; il est conservé dans `results/G2/E2G2v2-blanc-3e56565/` (référentiels sous `runs-E2G2v2-blanc-3e56565-*`) et sera refait. Sous C2, ce premier essai donne des décisions identiques sans le lot A et sans le lot D (aucun conflit acquis à arbitrer, aucune règle confirmée à valider). Le gel des critères v2 attend le second essai.
- Impact sur la thèse : aucun sur les résultats d'E1 à E4 ni d'E2G2 ; E3G2 et E2G2v2 portent sur le code corrigé.
- Décision de l'auteur : pour E2G2v2 (07/11/2026), commiter la correction, garder les seuils de famille réglés sur 2013 (θ_acc statistique = 0,95, sans nouveau réglage), lier K2-exercice au témoin C1, refaire l'essai à blanc (`docs/G2-criteres-v2.md`, décisions 5 et 6). Pour E3G2 : à recueillir sur les propositions de `docs/G2-diagnostic-E3G2.md` (section 3).

## D5-22 — Traces des lots R, A, D et M, et séries du capteur (S1 et S2 du diagnostic d'E4)
- Élément du chapitre : définition 6.15 (J1, J2) et C6-6 (`spec/corrections-g2.md`) ; règles 14 et 23 ; C5-11 à C5-14 ; MM-2, MM-9 ; `docs/G2-diagnostic-E4.md` (N1 à N4, P4).
- Constat : `docs/G2-diagnostic-E4.md`. Le référentiel ne permettait pas de rejouer les décisions des nouveaux lots à partir de lui seul : (1) sous le lot R, la politique logique enregistrée désignait des seuils (0,36 ; 0,71 en position 2) autres que ceux de C5-11 appliqués par le service (0,5 ; 0,98) — 9 décisions de s4 par run de C2 au premier essai à blanc auraient été confirmées d'après le référentiel (`results/G2/E4-diagnostic.json`) ; (2) la validité des règles du lot D n'était que dans le JSON ; (3) la décision `superseded` du lot A ne désignait pas le vainqueur ; (4) les assertions retirées par le lot M n'étaient qu'un texte ; (5) une série du capteur sur un concept non cible ne s'identifiait que par le nom de l'indicateur.
- Correction appliquée, derrière `g2.traces`, sans effet sur les décisions : (1) sous les lots Q et R, politiques logiques à 0,5 et 0,98 à chaque position (`E3Run.familyPolicies`) ; (2) nouvelle métaclasse `RuleValidityEvaluation` (cycle, objet, cycle de confirmation, effectif, validité), une par règle évaluée et par cycle, et `GovernancePolicy.validityThreshold` ; (3) `ReinjectionDecision.supersededBy` ; (4) `ReinjectionDecision.repairedAssertions` (objets DL) et `repairCount` ; (5) `Indicator.concept` renseigné pour toute série, par une `AtomicClass` créée pour chaque concept non cible. La liste close de G2.1 (`G21Metamodel`) est mise à jour, avec `superseded` et les attributs `unsettable` de D5-19 qui y manquaient.
- Limite : sous le lot R sans le lot Q (ablation « sans Q » d'E3G2, si elle garde R), les décisions logiques désignent encore la politique de la chaîne ; à traiter avant E3G2 si cette ablation est retenue.
- Lecture : les référentiels de l'essai à blanc au commit `d74a525` n'ont pas ces traces ; ils servent au gel des critères v2, pas à l'audit.
- Impact sur la thèse : figure 5.2 et figure 6.3 (ajouts de la génération 2) ; section 8.4.
- Décision de l'auteur (08/11/2026) : S2 avant la campagne E2G2v2. S1 l'accompagne : sans effet sous M0, il sert à E3G2.

## D5-23 — Règles à exceptions : validité différée, Q6r, seuil et doublons ; ordre de l'étape 1
- Élément du chapitre : C5-11 et C5-13 (`spec/corrections-g2.md`), algorithme 1 complet ; S9 (Q6r) ; `docs/G2-criteres-v2.md` (K2-règles, décision 7).
- Constat : au second essai à blanc (commit `d74a525`), sous C2, les règles à exceptions sont bien confirmées (32 décisions de confirmation de s1 par run, 8 descripteurs, confiance 0,726 à 0,972) et s6 les lit par le lot B ; mais (1) Q6r et la validation du lot D ne regardent que les règles logiques de O^act, si bien que Q6r reste vide sous C2 et que le lot D n'y fait rien (décisions identiques avec et sans lui) ; (2) un descripteur est confirmé sur sa seule stabilité (qualité 0,98 à 0,999), quelle que soit sa confiance, alors que s1 produit dès 0,6 : une règle sous 0,66 serait confirmée, puis invalidée par construction ; (3) `ActiviteReguliere ⇒ PreditSansSuivi` et `ActiviteReguliere ∧ EtudiantActif ⇒ PreditSansSuivi` couvrent les mêmes inscriptions (confiance 0,782 l'une et l'autre) : doublon compté deux fois dans Q6r, variable répétée pour s6 ; (4) le pseudo-code de l'algorithme 1 place C5-13 après la remise en cohérence de C5-10, le code avant ; (5) le délai de C5-13 est une constante du code (3), celui du lot V une clé de `config/g2.json` (3).
- Correction appliquée : (1) `E3Run.rulesOf` donne les règles d'un objet confirmé, axiomes de O^act ou descripteur `regle:` ; `ruleValidity` (lot D) et Q6r s'en servent, avec un même décompte `S1WindowedRules.hits` ; le JSON de Q6 compte les descripteurs (`descripteurs`) ; (2) sous le lot R, s1 ne produit une règle à exceptions que si sa borne de Wilson atteint `seuilValidite` (0,66), écrit avec les paramètres de s1 ; (3) sous le lot R, deux règles de même conséquent et de même couverture n'en donnent qu'une, la plus générale (antécédent le plus court) ; (4) le pseudo-code suit le code : C5-13, puis C5-10 ; (5) le lot D lit `delai` de `config/g2.json`. Test `S1RuleValidityTest` : un descripteur construit faux (juste 40 fois sur 100) tombe sous 0,66, un juste reste au-dessus, et le doublon est reconnu. Sans le lot R, rien ne change.
- Lecture : le second essai à blanc est conservé dans `results/G2/E2G2v2-blanc-d74a525/` ; un troisième essai, sur le code de D5-22 et D5-23, fait foi pour le gel des critères v2. Pour E3G2, l'évaluateur `evaluation-e3` juge un descripteur comme une statistique (confiance à 0,05 près), le lot D comme une règle (précision ≥ 0,66) : la définition de Q4v doit choisir.
- Impact sur la thèse : C5-11 et C5-13 ; définition de Q6r ; K2-règles.
- Décision de l'auteur (08/11/2026) : étendre Q6r et le lot D aux règles à exceptions, réanalyser et résoudre les incohérences trouvées.

## D5-24 — Validité d'une règle à exceptions jugée comme une règle (Q4, Q4v, lot V ; E-16)
- Élément du chapitre : Q4 et D3-20 (`docs/E3-criteres.md`) ; C5-11, C5-13 et C6-7 (`spec/corrections-g2.md`) ; Q4v et K3-gain (`docs/G2-criteres.md`, section 4) ; E-16 de `docs/G2-diagnostic-E3G2.md`.
- Constat : `ValidityEvaluator` classait un descripteur `regle:` (règle à exceptions du lot R) parmi les statistiques. Il rejouait s1 sur la fenêtre u et ne le tenait pour valide que si s1 y produisait la même grandeur, de confiance égale à 0,05 près. Le verdict dépendait donc des réglages de production de s1 (borne de Wilson ≥ 0,66, gain ≥ 1,1, doublons, `reglesMax` = 10, passage en règle stricte) et du déplacement de la confiance, non de la justesse de la règle : une règle passée de 0,78 à 0,72 était invalide. Le même évaluateur sert au lot V (C6-7) : sous M4, le contrôleur aurait noté s1 sur ce biais. Le lot D et Q6r jugent la même règle sur sa précision (D5-23). Au troisième essai à blanc d'E2G2v2, le lot D invalide un vrai descripteur (`s1a-4-4`), ce qui rend l'écart effectif.
- Correction appliquée : sorte `RULE_EXCEPTIONS` dans `ValidityEvaluator` (`statisticKind`, `ruleWithExceptions`). Une règle à exceptions est valide sur une fenêtre si la précision de sa conclusion, sur les inscriptions étiquetées qu'elle couvre, atteint le seuil de validité (0,66) ; une fenêtre sans inscription couverte n'est pas évaluable. Le décompte est celui du lot D et de Q6r : `S1WindowedRules.hits`, avec la conclusion `S1WindowedRules.ruleRisk`, désormais commune avec `E3Run.rulesOf`. Les autres descripteurs gardent D3-20. Dans `q4.byKind`, ces règles sont comptées sous `RULE_EXCEPTIONS`, et non plus sous `STATISTIC`. Ajout dans C5-11. Test `RuleExceptionsValidityTest` (7 cas) : il échoue si le descripteur est classé en statistique, si la conclusion « sans suivi » est inversée ou si le seuil n'est pas inclusif.
- Asymétrie retenue : le lot D décide sur la borne de Wilson de la précision cumulée depuis la confirmation (au moins 30 inscriptions), Q4 sur la précision brute de chaque fenêtre. Près du seuil, le lot D est plus sévère : `s1a-4-4` (borne 0,653 sur 1 217 inscriptions, précision ≈ 0,68) est retirée par le lot D, alors que Q4 la compte valide sur une fenêtre où sa précision reste au-dessus de 0,66. Le lot D décide sans voir l'avenir et se protège du hasard d'échantillonnage ; Q4v évalue après coup et porte déjà sa borne de Wilson sur la proportion d'objets valides.
- Non-régression (`results/G2/non-regression-D5-24.txt`) : E3 (S2-M4-g0) et C2 d'E2G2 identiques, décisions et JSON. C2 d'E2G2v2 sur 2013 : 329 décisions identiques au troisième essai ; seul Q4 change, de 55 valides sur 66 à 53 sur 59 (règles à exceptions : 18 sur 19 comme règles, contre 20 sur 26 comme statistiques ; les 7 cas en moins sont au cycle 7, dont la seule fenêtre suivante, la dernière de 2013J, n'a pas d'étiquette). Sous M4 avec les dix lots, 323 décisions identiques au contrôle de S1 (`6201fc5`) ; la validité différée de s1a aux cycles 4 et 5 passe de 3 sur 5 à 4 sur 5, son utilité estimée de +0,023 et +0,030 aux cycles 7 et 8, ce qui change l'ordre des stratégies de κ_8, mais pas leur ensemble.
- Impact sur la thèse : définition de la validité d'une règle à exceptions (Q4, Q4v, C_val) ; C5-11 ; asymétrie entre le lot D et Q4 à dire avec K3-gain.
- Décision de l'auteur (08/11/2026) : « Selon les recommandations » (E-16).

## D5-25 — Politique logique enregistrée sous le lot R sans le lot Q (E-17)
- Élément du chapitre : C5-11, C6-3 ; définition 6.15 (J2) et C6-6 ; règle 14 ; limite de D5-22.
- Constat : sous le lot R sans le lot Q (ablation « sans Q » d'E3G2), le service applique à la famille logique θ_rej = 0,5 et θ_acc = 0,98 à toutes les positions de la chaîne. Mais κ_t ne contenait que la politique de la chaîne et celle des assertions : la décision d'un objet logique désignait la politique de la chaîne (0,5 et 0,85 en position 2), qui n'a pas servi. Le rejoueur d'E4G2 n'aurait pas retrouvé ces décisions. Aucune condition d'E2G2 ni d'E2G2v2 n'a le lot R sans le lot Q.
- Correction appliquée, derrière `g2.traces`, sans effet sur les décisions : sous R sans Q, `GovernanceStore.setupStrictLogical` écrit une politique logique par position (`theta<p>-logical` : 0,5 ; 0,98 ; r et w de la position, comme `ReinjectionService.theta`), ajoutée à κ_t après la chaîne et la politique des assertions, que rien ne change. La décision d'un objet logique hors ABox la désigne (`E3Run`). Le service lit toujours θ dans la politique de la chaîne. Sous le lot Q, rien ne change (D5-22) ; hors lot R ou sans `g2.traces`, κ_t est inchangée.
- Limite : le rejoueur doit lire les seuils d'une politique de famille non assertion dans cette politique, comme sous le lot Q ; à vérifier lors de sa mise à jour pour E4G2.
- Non-régression (`results/G2/non-regression-D5-24.txt`, point 5) : sous M4 sur 2013, sans Q, 329 décisions et JSON identiques à ceux du même run avec `E3Run` et `GovernanceStore` d'avant la correction ; κ_t porte `theta<p>-logical` (0,5 ; 0,98), que les 12 décisions tbox désignent (`scripts/g2_controle_politique_logique.py`). Le contrôle échoue sur le référentiel d'avant la correction (12 désignations de `theta2`). Une comparaison avec et sans `g2.traces` n'est pas possible : les lots de la génération 2 l'exigent.
- Impact sur la thèse : aucun sur les résultats ; même métaclasse `ReinjectionPolicy` (figure 6.3).
- Décision de l'auteur (08/11/2026) : « Selon les recommandations » (E-17).

## D5-26 — Critères d'E3G2 révisés avant toute exécution (décisions du 08/11/2026)
- Élément du chapitre : `docs/G2-criteres.md`, section 4 et décision 6 (gelés le 06/11/2026) ; `docs/G2-diagnostic-E3G2.md`, sections 3 et 6.
- Constat : la section 4 datait d'avant D5-18 à D5-25 : lots sans R, A, D, M ; Openllet ; ontologie v1 ; graines S2 10 à 14, partagées avec E2G2v2 (E-9) ; Q4v sans définition des objets comptés (E-5) ; K3-gain sans test applicable (E-6 : avec 5 graines par scénario, la p minimale du Wilcoxon exact, 1/32, dépasse α/2) ; K3-exercice inatteignable sous le lot R (E-8) ; borne de K3-stab non validée (E-10). Aucun run d'E3G2 n'a été lancé, et aucun résultat d'E3G2 n'a été lu.
- Ancien texte (06/11/2026) : « M4, M1, M3, témoin A/A et ablations des lots O, Q, B, G, V, sur S0, S2 et S4, 5 graines : 135 runs. » ; K3-exercice : « Sous M4 : 2 motifs de conflit, 3 concepts distincts, `acquiredConflict` > 0, au moins 1 durcissement | Tous satisfaits » ; K3-gain : « Q4v sur 2014, M4 contre M1 et contre M3 | Écart > 0, Holm, supérieur au plancher A/A » ; K3-stab : « Q3, M4 contre M1 et M3 | Non-infériorité, borne −0,05 » ; « **Q4v** : pour un run, somme sur les cycles 9 à 16 de la borne de Wilson de la validité des objets confirmés au cycle, multipliée par leur nombre. Elle récompense le volume valide, et non l'inaction. » ; décision 6 : « la première est à valider ». K3-sûreté, K3-budget, K3-S0, K3-V et la lecture de K3-gain sont inchangés.
- Nouveau texte : section 4 de `docs/G2-criteres.md`, datée du 08/11/2026. Tableau des éléments d'E3G2 (lots, oracle, ontologie, code, méthodes, ablations, graines S2 15 à 19, 155 runs et repli à 145, réglage des seuls coûts et budget, essai à blanc) ; K3-exercice fixé après l'essai à blanc d'E3G2, forme visée ; K3-gain par Wilcoxon signé exact unilatéral sur les 15 paires (scénario, graine), Holm sur deux comparaisons, α = 0,05, nombre effectif de paires rapporté ; K3-stab validée ; ablations descriptives, « non exercées » si leurs décisions sont identiques à celles de M4 ; Q4v défini objet par objet, avec D5-24 ; position durcie rapportée (E-18). Décision 6 : « La première est validée le 08/11/2026 ».
- Correction appliquée : texte révisé ; la partie E2G2 de `docs/G2-criteres.md` et `docs/G2-criteres-v2.md` (gelé le 08/11/2026, commit `40e29b1`) ne sont pas touchés.
- Impact sur la thèse : protocole et critères d'E3G2 (section 8.4).
- Décision de l'auteur (08/11/2026) : « Selon les recommandations » (décisions 1 à 8 et E-16 à E-18 de `docs/G2-diagnostic-E3G2.md`, section 6).

## D5-27 — Lectures des critères v2 gelés retenues par le script de verdict d'E2G2v2
- Élément du chapitre : `docs/G2-criteres-v2.md` (gelé le 08/11/2026, commit `40e29b1`), section 1 (ligne « Tests »), section 3 (K2-sûreté, K2-exercice, K2-règles, K2-qualité, K2-plans) et règle de verdict.
- Constat : le texte gelé laisse six choix au script de verdict, écrit avant toute campagne. (1) K2-sûreté : « C1 > 0, sinon sans objet », sans dire ce que vaut « sans objet » dans la règle de verdict. (2) K2-qualité : le drapeau `satisfait` de `scripts/g2_k2qualite.py`, écrit pour E2G2, exige une borne basse de l'IC à 95 % > 0, que la ligne v2 ne demande pas, et ignore la garde de non-dégradation, qu'elle demande. (3) K2-plans : la section 1 dit que « tout effet doit dépasser le plancher A/A », la ligne K2-plans ne le reprend pas et dit le critère « déterministe, sans test ni correction ». (4) K2-plans : « état concerné » et « moyenne géométrique » ne fixent pas l'unité. (5) K2-règles : « moyenne » sans pondération dite. (6) K2-exercice : « rejeté » sans statut dit, alors qu'un objet arrêté pour `acquiredConflict` reste `tentative` (D5-22).
- Correction appliquée : aucune modification du texte gelé. Lectures écrites dans `scripts/g2_verdict_e2g2v2.py` et éprouvées par `scripts/test_g2_verdict_e2g2v2.py` (19 cas ; six versions faussées du script, une par lecture, toutes détectées) : (1) « sans objet » n'est ni un succès ni un échec ; sans effet propre sur le verdict, puisque K2-exercice échoue dès que C1 est sûr (décision 6). (2) Δ > 0, p < 0,05, Δ > |Δ(C2 − A/A)|, borne basse ≥ −0,01 et procédure conforme (10 000 tirages, graine 20261107), tous requis ; la borne basse > 0 ne l'est pas ; le verdict lit les grandeurs, non le drapeau. (3) Pas de plancher A/A pour K2-plans ; les rapports de A/A sont rapportés. (4) Un état est un couple (graine, présentation évaluée) : 2014B pour la fin du cycle 8, 2014J pour celle du cycle 12, soit 10 états au plus ; il est concerné si C2 y applique la statistique conjointe ; son rapport est la moyenne géométrique, sur W2-02 et Wp-01 à Wp-04, des q-error maximales C2 / C0. (5) Moyenne non pondérée des Q6r par cycle, cycles 9 à 16, par run ; un run sans règle confirmée est sauté ; « non exercé » n'est pas satisfait (décision 7). (6) Toute décision dont le motif est un des quatre motifs de conflit, quel que soit son statut, à un cycle quelconque ; « que C1 confirme » : confirmé à un cycle au moins sous C1 de même graine. Les lectures (4) à (6) sont celles de l'essai à blanc (`scripts/g2_blanc.py`), dont le script redonne les valeurs sur le troisième essai (K2-règles 0,769, K2-exercice `s2-1-1`, K2-plans sans levier).
- Limite : K2-causes est descriptif ; les ensembles de Q6u (`G2Q6uSets`) ne couvrent que C0, C2, C2v1 et A/A, si bien que les ablations sans R, A, D, M n'y ont pas de Q6u.
- Impact sur la thèse : lecture du verdict d'E2G2v2 et de K2-plans dans la section de validation.
- Décision de l'auteur (08/11/2026) : « Sans plancher A/A » pour la lecture (3), avant toute campagne ; les autres suivent le texte ou l'essai à blanc.

## D5-28 — Coûts et budget d'E3G2 sous une clé propre, lue sous le lot G seulement
- Élément du chapitre : C6-1 (éq. 6.5) et C6-2 (algorithme 2, ligne 15) ; `docs/G2-criteres.md`, section 1 (« Paramètres : `config/g2.json` : … coût, budget ») et section 4 (« Réglage : sur 2013 seulement … coefficients de coût et budget seulement ») ; règle 26 (option désactivée par défaut).
- Constat : les coefficients du coût (a_L, a_V, a_J), les coûts a priori et le budget de `config/g2.json` viennent de G2.5 (05/11/2026), dont le pilote tournait avec Openllet et sans les lots R, A, D, M (E-4). Le pilote de réglage d'E3G2 (`results/G2/E3G2-reglage.json` : S0-M0-g0 sur 2013, dix lots, HermiT seul, commit `f027ba6`, seul sur la machine) donne a_V = 0,334 s par test au lieu de 6,53, et B = 10,92 au lieu de 449,97, par la même dérivation. Or `config/g2.json` sert aussi à E2G2v2 (critères gelés le 08/11/2026, campagne pas encore lancée), dont les référentiels enregistrent a_L, a_V et a_J dans la politique de gouvernance même sans le lot G (`GovernanceStore.setupG2`). Remplacer les valeurs aurait changé ses traces, sans changer ses décisions.
- Correction appliquée : clé `e3g2` ajoutée à `config/g2.json`, écrite par script depuis la proposition du pilote (`coutApprentissage`, `coutTest`, `coutJustification`, `coutAPriori`, `budget`, avec la source et son empreinte) ; les clés de G2.5 ne changent pas. `E3Run` la lit seulement sous le lot G (`costParameters`, `lotGCosts`, `costCoefficients`) : coûts a priori et budget du proxy, coefficients du proxy et de la maintenance, et ceux qu'enregistre la politique de gouvernance (`costLearning`, `costTest`, `costJustification`, `budget`, `aprioriCost` des stratégies). Sans le lot G (E2G2, E2G2v2, E3), rien ne change. Sous le lot G, une clé absente ou un coût a priori manquant arrête le run. q_min^f, les seuils de famille et `attributsLus` ne changent pas. Test : `G2CostKeyTest` (3 cas ; valeurs attendues lues dans `results/G2/E3G2-reglage.json` ; 3 versions faussées de la lecture, toutes détectées).
- Non-régression (`results/G2/non-regression-D5-28.txt`, runs sur l'arbre modifié avant commit, `gitWorkingTreeModified` vrai) : E3 (S2-M4-g0) et C2 d'E2G2, décisions et JSON identiques ; C2 d'E2G2v2 sur 2013, 329 décisions identiques au troisième essai à blanc (lu dans sa copie compressée), et `costLearning`, `costTest`, `costJustification`, `budget` et coûts a priori du référentiel identiques ; seul Q4 diffère du troisième essai, par D5-24, et le JSON est identique au run de D5-24. Descriptif, M4 sur 2013 avec les dix lots : la politique de gouvernance porte a_V = 0,3338, a_J = 3,338, B = 10,9166 et les coûts a priori de la clé ; la sélection est désormais bornée par le budget (2 à 8 stratégies par cycle, contre 8 ou 9 avec les valeurs de G2.5) ; Q1 sûr, Q4 0,897 sur 58 objets évalués (0,898 sur 59 avant).
- Impact sur la thèse : paramètres d'E3G2 (section 8.4) : a_L, a_V, a_J et B mesurés sous HermiT seul avec les dix lots ; les valeurs de G2.5 restent celles d'E2G2 et d'E2G2v2.
- Décision de l'auteur (08/11/2026) : « Oui, clé propre », à la question « Retenir les coûts du pilote, sous une clé propre à E3G2 ? ».

## D5-29 — Terme de maintenance du budget d'E3G2 mesuré sous M4
- Élément du chapitre : C6-2 (algorithme 2, ligne 15 : s entre si Σ c̄ + c̄(s, t) ≤ B − M̄_t) ; règle de B de G2.5 (B = 0,4 × Σ coûts a priori + maintenance moyenne) ; D5-28 ; K3-budget (`docs/G2-criteres.md`, section 4).
- Constat : au premier essai à blanc d'E3G2 (`results/G2/E3G2-blanc-rapport.json`, commit `be5ad3d`), la maintenance M_t des runs M4 vaut 7,76 par cycle en moyenne (g0 et g1), contre 6,30 au pilote M0 sur lequel B = 10,9166 avait été fixé (D5-28). Elle dépasse B à elle seule aux cycles 2, 3 et 8 (13,0 ; 15,4 ; 12,4 et 14,4). Cause : sous M4, la maintenance porte sur les objets en quarantaine et confirmés de toutes les stratégies déjà exécutées, et le contrôleur ne la choisit pas ; le pilote M0 exécutait toutes les stratégies à chaque cycle, avec un autre profil de tests de l'étape 1. Avec la maintenance comprise (lecture de K3-budget retenue, D5-31), le coût cumulé de M4 vaut 106,7 et 108,7, soit 1,22 et 1,24 × T·B.
- Correction appliquée : même règle de B qu'en G2.5, avec le terme de maintenance mesuré sur les runs M4 de 2013 du premier essai à blanc (moyenne par cycle, M_t = a_V · tests + a_J · justifications), au lieu du pilote M0 : B = 0,4 × 11,5419 + 7,7600 = 12,3768. Coûts a priori, a_L, a_V et a_J inchangés. Calcul par `scripts/g2_pilote.py maintenance-e3g2` (`results/G2/E3G2-reglage-maintenance.json`), qui écrit le budget dans la clé `e3g2` avec sa source et son empreinte, et refuse un run dont le budget n'est pas celui de la clé. Une seule itération : la maintenance est mesurée sous l'ancien B, sans recherche de point fixe. La règle n'est pas changée pour faire passer K3-budget, et le nouveau B n'est pas choisi en vue d'un résultat : il suit la règle de G2.5 avec la mesure sous la méthode évaluée.
- Non-régression (`results/G2/non-regression-D5-29-D5-30.txt`) : sans le lot G, rien ne change (E3, C2 d'E2G2 et C2 d'E2G2v2 sur 2013 : décisions et JSON identiques, référentiels identiques à l'octet à ceux de D5-28). Sous le lot G (M4 sur 2013, dix lots), la politique de gouvernance porte B = 12,3768 ; la sélection compte 5 à 9 stratégies par cycle, contre 2 à 8 sous B = 10,9166 ; Q1 sûr, Q4 0,898 sur 59 objets évalués.
- Impact sur la thèse : réglage d'E3G2 (section 8.4) : B = 12,3768 ; le terme de maintenance vient de M4 sur 2013.
- Décision de l'auteur (08/11/2026) : « Oui, les trois » (point 1 : K3-budget compte la maintenance ; terme de maintenance de B mesuré sur les runs M4 de 2013).

## D5-30 — Ordre déterministe des objets de fond dans la trace (MM-6)
- Élément du chapitre : MM-6 (référence `background` de `StrategyEvaluation`, C5-7) ; règle 4 (reproductibilité) ; règle 15 (rejeu à partir des seuls enregistrements) ; règle 26.
- Constat : au premier essai à blanc d'E3G2, M4/S0-M4-g0 rejoué sur le même commit (`be5ad3d`) donne le même JSON et les mêmes 219 décisions, mais un référentiel d'une autre empreinte. Les deux XMI (59 539 lignes) ne diffèrent que par 2 lignes, et dans chacune par l'ordre des références de `background` (évaluations de s6a au cycle 6 et de s6b au cycle 7), les ensembles étant les mêmes. L'ordre venait de `Candidate.background()`, recopié tel quel par `E3Run` et `GovernanceStore.recordG2`.
- Correction appliquée, au moment d'écrire la trace seulement : `GovernanceStore.writeBackground` écrit le fond trié par nom d'objet, puis par fragment d'URI dans le référentiel ; la liste dont se sert l'algorithme n'est pas touchée, donc aucune décision ne change. Test : `TraceOrderTest` (deux écritures de la même trace avec des ordres d'entrée différents donnent les mêmes octets ; ordre par nom ; doublons écrits une fois) ; une écriture dans l'ordre reçu est détectée.
- Non-régression (`results/G2/non-regression-D5-29-D5-30.txt`) : E3 (S2-M4-g0), C2 d'E2G2 et C2 d'E2G2v2 sur 2013, décisions et JSON identiques ; leurs référentiels sont identiques à l'octet à ceux des runs de D5-28, et celui de C2 d'E2G2v2 l'est aussi au troisième essai à blanc (sous M0, il n'y a pas d'évaluation de stratégie, donc pas de fond écrit). M4 sur 2013 avec les dix lots, joué deux fois sur le même code : JSON, 278 décisions et référentiels identiques à l'octet. Le référentiel de C2 de la campagne E2G2 (07/11/2026) diffère de son rejeu sur 566 lignes, par des corrections de trace antérieures à D5-29 (statut `tentative` écrit en clair, attributs de la politique de gouvernance), et non par D5-30 ; les 637 décisions y sont identiques.
- Impact sur la thèse : aucun sur les résultats ; les référentiels de la génération 2 deviennent reproductibles à l'octet pour cette référence (empreintes d'E4G2).
- Décision de l'auteur (08/11/2026) : « Oui, les trois » (point 2 : tri déterministe, par nom d'objet, à l'écriture de la trace seulement).

## D5-31 — K3-exercice et lecture de K3-budget fixés après le premier essai à blanc d'E3G2
- Élément du chapitre : `docs/G2-criteres.md`, section 4 (révisée le 08/11/2026, D5-26) : lignes K3-exercice et K3-budget, en-tête.
- Constat : le texte de D5-26 renvoyait la forme de K3-exercice après l'essai à blanc d'E3G2, et ne disait pas si la maintenance M_t entre dans le « coût proxy cumulé » de K3-budget. Au premier essai à blanc (2013, S0) : sur chaque run de M4, un objet arrêté pour un motif de conflit (`s2-1-1`, `domainConflict`, concept Programme, au cycle 1) ; aucun durcissement sous M4 (un seul sur tous les runs, A/A g0, au cycle 8) ; coût cumulé de M4 de 45,6 sans la maintenance et de 106,7 et 108,7 avec, pour une limite de 96,1. Un durcissement exigé run par run échouerait sous S0 par construction, comme la première forme de K2-exercice.
- Ancien texte : K3-exercice : « Sous M4 : objets arrêtés pour un motif de conflit, durcissements ; motifs et concepts rapportés | Fixé après l'essai à blanc d'E3G2, avant le gel, sur le modèle de K2-exercice. Forme visée : au moins un objet arrêté pour un motif de conflit sur chaque run de M4, et au moins un durcissement » ; K3-budget : « Coût proxy cumulé de M4 | ≤ 1,10 × T·B sur tous les runs ».
- Nouveau texte : K3-exercice : « Sous M4 : objets dont une décision porte un motif de conflit (`domainConflict`, `dataConflict`, `acquiredConflict`, `superseded`), quel que soit son statut ; durcissements de la chaîne (règle « durcir ») | Sur chaque run de M4 : au moins un objet arrêté pour un motif de conflit ; motifs, objets distincts, concepts et cycles rapportés. Sur l'ensemble des runs de M4 de S2 et de S4 : au moins un durcissement. Sous S0 : durcissements rapportés, sans seuil. Conflits des cycles 9 à 16 rapportés à part (descriptif). Fixé le 08/11/2026 après le premier essai à blanc (D5-31) » ; K3-budget : « Coût proxy cumulé de M4, maintenance comprise : Σ_t (Σ_{s ∈ S_t} cost(s, t) + M_t) (C6-1, C6-2) | ≤ 1,10 × T·B sur tous les runs ; lecture fixée le 08/11/2026 (D5-31) ». En-tête du fichier et de la section 4 : mention de D5-31.
- Limite : la partie « conflit » de K3-exercice est satisfaite dès le cycle 1 par `s2-1-1`, quelle que soit la méthode (M3 et A/A l'arrêtent aussi ; M1 n'exécute pas s2) ; d'où le relevé à part des conflits des cycles 9 à 16.
- Correction appliquée : texte révisé avant le gel ; le second essai à blanc d'E3G2, sur le code et la configuration finaux, fait foi pour le gel.
- Impact sur la thèse : critères d'E3G2 (section 8.4).
- Décision de l'auteur (08/11/2026) : « Oui, les trois » (point 3 : K3-exercice selon la proposition de l'essai à blanc ; point 1 : K3-budget compte la maintenance, lecture cohérente avec C6-2).

## D5-32 — Traces d'E4G2 ajoutées avant les campagnes : verdicts de l'étape 1, promotion testée, lots actifs, exécutions
- Élément du chapitre : MM-2 (B7 « présents si le test a eu lieu ») ; algorithme 1, étapes 1 et 3 ; C5-7 et MM-6 (fond d'une exécution) ; règle 23 (référentiel seul) ; C6-6 (J2) ; code 5.3 (`decisionUnique`, D2-11 ; `statutCourant`). Liste : `docs/G2-traces-E4G2.md` (commit `6ccd659`, branche `g2-e4-audit`), points L14, promotion, L12 et L13.
- Constat : sur la réserve de S6, le rejoueur d'E4G2 trouve quatre trous de trace. (L14) Sous le lot C, un objet `tentative` testé en (V1e) et (V2e) à l'étape 1 et resté en quarantaine n'enregistre pas ces verdicts ; une décision écrite plus tard au cycle n'en porte aucun : 597 décisions. (Promotion) À l'étape 3, un objet qui atteint θ_acc et r est testé, mais une décision n'est écrite que si le statut devient `rejected` ou si le motif change : q ≥ θ_acc et n ≥ r sans confirmation ni verdict, sur 72 décisions (C2v1, sans R). (L12) Les lots actifs ne sont pas enregistrés. (L13) Hors gouvernance (M0, M1), il n'y a ni évaluation ni fond : la cascade de C5-7 n'est pas vérifiable sur 77 décisions.
- Correction appliquée, sous le métamodèle de la génération 2 seulement (`models/g2`, `g2.traces`), trace seulement :
  - (L14) table `normVerdicts` des verdicts de l'étape 1, distincte de `cycleTests` ; `record` les écrit seuls, par `Repository.normVerdicts`, quand `cycleTests` n'a rien pour l'objet : `testV1e` et `testV2e`, `testV1`, `testV2` et `testV3` restant non affectés. Le `TestResults` de `normTests` n'est pas réutilisé (il porte v1 = v1e et v3 = vrai).
  - (Promotion) quand le test de promotion a eu lieu et que le statut et le motif ne changent pas, `Repository.testedWithoutChange` écrit la décision k@t, sans passer par `record` : `lastReason` et `lastJustification` ne bougent pas. Si la décision k@t existe déjà (réobservation écrite plus tôt au cycle), elle ne gagne que les verdicts du test de promotion : statut, motif, stabilité et justification restent les siens. C'est une lecture plus stricte que la liste, qui écrivait la décision par `repo.decision` : celle-ci aurait remplacé la justification de la réobservation. Sinon, la décision est écrite avec le statut et le motif courants. Au plus une décision par objet et par cycle (D2-11).
  - Règle de priorité des verdicts, pour J2 : les verdicts d'une décision k@t sont ceux du dernier test de k au cycle t, écrits à chaque écriture de la décision. Dans l'ordre de l'algorithme 1 : un test de l'étape 3 (promotion, arbitrage) prime sur un test de l'étape 2 (réobservation, rouvrir, contradiction), qui prime sur les seuls (V1e) et (V2e) de l'étape 1 (lot C, `normVerdicts`). Ces derniers ne sont écrits que si aucun autre test de k n'a eu lieu au cycle ; ils portent alors `testV1e` et `testV2e` seuls. Une décision dont la promotion a été testée sans changement porte donc les verdicts de ce test. Sa justification est celle du test de promotion si la décision est ajoutée par ce cas, et reste la sienne si elle existait déjà au cycle (pour une réobservation, celle du dernier changement de statut ou de motif, `lastJustification`).
  - (L12, MM-11) énumération `G2Lot` et `GovernancePolicy.lots : G2Lot [0..*]`, écrits par `E3Run` (`GovernanceStore.recordLots`) à côté du seuil de validité, une fois par run, sous toutes les méthodes. `singleOracle`, facultatif dans la liste, n'est pas ajouté.
  - (L13, MM-12) métaclasse racine `StrategyExecution` (`cycle`, `model : MLModel`, `background : AcquiredKnowledge [0..*]`), écrite par `ReinjectionService.runCycle(t, candidats, données, S_t)` pour chaque stratégie exécutée, sous toutes les méthodes, fond trié par nom (comme D5-30) ; `StrategyEvaluation.background` est gardé.
  - Les observations du contrôleur viennent des résultats du service et non des décisions du référentiel : les décisions ajoutées n'entrent que dans `evidence`, écrite après la décision du contrôleur.
  - Tests : `G2TraceE4Test` (4 cas pour ces points), `G2LotsTraceTest` (3 cas) ; cinq versions faussées (verdicts de l'étape 1 absents, promotion non tracée, exécutions absentes, fond non trié, lots dans l'ordre reçu) toutes détectées. MM-11 et MM-12 ajoutés à la table MM de `spec/corrections-g2.md` ; seul `models/g2/Reinjection.ecore` change.
- Non-régression (`results/G2/non-regression-D5-32-D5-34.txt`, runs sur l'arbre modifié avant commit ; référence : runs de D5-29 et D5-30, même code sans les traces) :
  - E3 (S2-M4-g0, sans `g2.traces`) : JSON et référentiel identiques à l'octet.
  - C2 d'E2G2, C2 et C2v1 d'E2G2v2 sur 2013, M4 sur 2013 avec les dix lots : aucune décision absente ; statuts, motifs, niveaux, qualités et politiques identiques ; justifications identiques.
  - Décisions ajoutées par la promotion testée : aucune dans ces runs. Le cas de la réserve (C2v1, sans R) est celui d'une décision de réobservation déjà écrite au cycle, qui reçoit les verdicts du test de promotion : 32 décisions sous C2 d'E2G2, 18 sous C2v1, toutes `tentative`/`acquiredConflict`.
  - Verdicts (V1e) et (V2e) seuls ajoutés : 111 décisions (C2 d'E2G2), 33 (C2 d'E2G2v2), 53 (C2v1), 31 (M4), `quarantined` ou `demoted`.
  - `StrategyExecution` : 144, 72, 72 et 57 objets ; lots écrits (C, O, Q, B ; C à M sans G ni V ; les dix).
  - JSON identiques, sauf C2 d'E2G2v2 : un appel au raisonneur de moins (s6a, cycle 6 : 17 contre 18, pour 18 tests demandés dans les deux runs). Le cache de l'oracle est un LRU par ordre d'accès. Correction du 08/11/2026 (non-régression de D5-35) : le run C2 de D5-35, dont le référentiel est identique à l'octet à celui de ce run et dont le code ne diffère que par une branche non exercée sous C2, retrouve 18 appels, comme les trois runs précédents. L'écart ne vient donc pas des objets EMF ajoutés par les traces ; une variation du nombre d'appels d'un run à l'autre est probable (ordre des appels dépendant d'un hachage d'identité, par exemple `Propagation.descendance` sur une `IdentityHashMap`), non démontrée. Le nombre d'appels n'entre dans aucune décision sous le lot G (le coût proxy compte les tests demandés) ni sous M0 ; sous M4 sans le lot G (ablation « sans G » d'E3G2), il est le coût observé, et un tel écart pourrait y changer une sélection. M4 avec les dix lots, joué deux fois, a donné des référentiels identiques à l'octet (D5-30).
  - Taille des référentiels : +0,0 à +0,1 % en XMI, +0,0 à +0,2 % compressés.
- Impact sur la thèse : traces d'E4G2 (J1, J2) sur les référentiels de la génération 2 ; aucun effet sur les décisions.
- Décision de l'auteur (08/11/2026) : « Oui, corriger » (traces d'E4G2 corrigées avant les campagnes).

## D5-33 — Stabilité écrite d'une décision `reopened` (L25)
- Élément du chapitre : C5-5 (« n_t(k) repart de 1 ») ; C5-6 (réouverture après révision de O^e) ; C6-6 (J2 : la stabilité écrite est comparée à n_t(k) après la remise).
- Constat : `reopen` écrivait la décision par `setStatus` avant de poser `reopenedAt` : la stabilité écrite partait encore de l'ancienne origine (3 au lieu de 1, sur 21 décisions de la réserve). Le compteur repartait bien ensuite ; aucune décision n'en dépendait.
- Correction appliquée : `quarantinedAt` et `reopenedAt` sont posés avant `setStatus` ; `record` est le seul lecteur entre les deux. Trace seulement. Lecture de C5-5 et de C5-6 : sur une réouverture par réobservation (C5-5), l'objet est observé au cycle et la stabilité écrite vaut 1 ; sur une réouverture après révision (C5-6), il ne l'est pas, et elle vaut 0. La porter à 1 changerait une décision (la stabilité sert à la promotion de l'étape 3) ; le cas n'est pas exercé sur la réserve. Rouvrir n'existe que sous le lot C. Test : `G2TraceE4Test.aReopenedDecisionWritesTheStabilityAfterTheReset` (stabilité écrite 1, et non 3) ; l'ancien ordre est détecté.
- Non-régression (`results/G2/non-regression-D5-32-D5-34.txt`) : seule la stabilité écrite des décisions `reopened` change, toujours vers 1 : 3 décisions sous C2 d'E2G2 (deux de 3 à 1, une de 2 à 1), une sous C2 d'E2G2v2 sur 2013, une sous C2v1, une sous M4 avec les dix lots (de 3 à 1) ; E3 n'a pas le lot C et ne change pas. Aucune réouverture après révision n'est exercée.
- Impact sur la thèse : C5-5 et C5-6, lecture de la stabilité d'une réouverture.
- Décision de l'auteur (08/11/2026) : « Oui, corriger » ; pour la réouverture après révision, « Garder 0 », à la question « Après une réouverture par révision, garder la stabilité à 0 ? ».

## D5-34 — `MLModel.produces` écrit comme le prototype l'applique (L1, P7)
- Élément du chapitre : tableau de C5-2 et C5-1 (une seule famille par objet) ; C5-11 et D5-21 (s1 sous le lot R) ; section 6.2.6 (compteurs observants) et D3-17 ; C6-6 (J2). Sources : `docs/G2-traces-E4G2.md` (L1) et `docs/G2-criteres-E4G2.md`, section 10, P7 (commit `0e129dd`, branche `g2-e4-audit`).
- Constat : `produces` était écrit depuis `description.produces` de la configuration. (L1) Sous le lot R, les compteurs observants ajoutent `statistical` aux stratégies de base s1 (D5-21), ce que la trace omettait : s1a et s1b portaient `logical` seul. (P7) Les modèles de base s6 déclaraient `logical`, alors que le tableau de C5-2 range les prédictions dans la famille `assertion`.
- Correction appliquée, sous `g2.traces`, trace seulement (`E3Run.traceProduces`, après la description des modèles) : sous le lot R, `statistical` est ajouté aux modèles de base s1, rien d'autre ; les modèles de base s6 portent `assertion` au lieu de `logical`. Vérifié dans le code : aucun lecteur de l'attribut `produces` des modèles (seuls `E2Oulad`, `E3Phase0DryRun`, `ConstructedRun`, `LearningInvariantCases` et `Repository.model` l'écrivent) ; les compteurs observants lisent la configuration (D3-17) ; la famille interne des candidats de s6 (`Family.LOGICAL`, niveau ABox) et `familyOf` ne changent pas. Test : `G2ProducesTraceTest`, sur le catalogue réel (`config/strategies-e3.json`) ; deux versions faussées (s6 inchangé, `statistical` hors du lot R) détectées.
- Non-régression (`results/G2/non-regression-D5-32-D5-34.txt`) : décisions identiques. s6a et s6b passent de `logical` à `assertion` dans tous les runs tracés ; s1a et s1b gagnent `statistical` sous le lot R (C2 d'E2G2v2, M4 avec les dix lots), et non sans lui (C2 d'E2G2, C2v1) ; E3 ne change pas.
- Impact sur la thèse : description des modèles dans le référentiel (code 5.1, tableau de C5-2) ; aucun effet sur les décisions.
- Décision de l'auteur (08/11/2026) : « Oui, corriger » pour la liste des traces (L1) ; « Oui, corriger » pour P7, à la question « Corriger la famille déclarée de s6 en ' assertion ' avec la série de traces ? ».

## D5-35 — Justifications des conflits acquis référencées par des objets DL
- Élément du chapitre : C6-6 (J3a : la justification se lit dans les objets référencés, et non dans un texte) ; MM-2 et D2-13 (justification par valeurs étiquetées, copie textuelle) ; règle 23. Constat de l'auditeur d'E4G2 sur les référentiels des traces (`results/G2/E4G2-auditeur-nr10-synthese.json`, branche `g2-e4-audit`, commit `9f215bf`).
- Constat : la justification d'une décision ne référençait que les axiomes qui ont un objet DL (O^e, contenu des connaissances acquises). Les assertions de l'ABox induite (par exemple « Etudiant_… aActivite …_activite » ou « …_activite Type ActiviteReguliere ») n'en ont pas : elles ne figuraient que dans la copie textuelle `reinjection:justification`, que C6-6 interdit de lire. J3a était donc faux sur les 79 décisions `acquiredConflict` des runs des traces (26 sous C2v1 d'E2G2v2, 53 sous E2G2) ; par exemple, 6 axiomes référencés sur 8.
- Correction appliquée, trace seulement, sous le métamodèle de la génération 2 (`g2.traces`) : dans `Repository.decision`, un axiome de la justification sans objet DL est traduit en objet DL et référencé, comme `Repository.repair` le fait déjà pour les assertions retirées (traduction dans l'ontologie `acquis`). Ces objets sont rangés dans une table à part (`justificationObjects`), et non dans `axiomObjects` : `axiomObject(ax)` ne change pas. Un même axiome n'est traduit qu'une fois par référentiel pour les justifications ; `repair` garde son comportement. Un axiome hors de la couche Knowledge resterait non référencé, au lieu d'arrêter le run ; aucun cas n'est attendu (assertions de classe et de propriété). `lastJustification`, la justification OWL du service, ne change pas. Test : `G2TraceE4Test.anAcquiredConflictJustificationReferencesAllItsAssertions` (conflit acquis construit : autant d'objets référencés que d'axiomes, assertions de l'ABox comprises ; mêmes objets pour une seconde décision de même justification ; `axiomObject` inchangé) ; trois versions faussées (pas de traduction, traduction à chaque décision, objets rangés dans `axiomObjects`) détectées.
- Limite : ces assertions sont des éléments de l'ontologie `acquis`, comme les assertions retirées par `repair` ; un lecteur qui calculerait O^act depuis les éléments de cette ontologie, et non depuis le contenu des connaissances confirmées, les y trouverait. Dans le code Java, seul `Repository` accède à cette ontologie ; aucun code n'en parcourt les éléments pendant un run (`KnowledgeToOwl.serialize` n'est appelé que sur O^e et par l'outil d'aller-retour d'E1 ; `E3Run.conceptOf` parcourt les ontologies à la mise en place seulement).
- Non-régression (`results/G2/non-regression-D5-35.txt`, référence : runs des traces de D5-32) :
  - C2 d'E2G2 et C2v1 d'E2G2v2 sur 2013 : décisions identiques (statut, motif, niveau, qualité, politique, stabilité, verdicts) ; JSON identiques ; `size`, Q1, Q2 et Q5 identiques. Toutes les justifications deviennent complètes : sous E2G2, 53 `acquiredConflict`, 40 `accepted` et 12 `demoted` (aucune ne l'était) ; sous C2v1, 26 `acquiredConflict` et 8 `accepted`. Éléments ajoutés à l'ontologie `acquis` : 52 sous E2G2 (dont 20 `ClassAssertion` et 16 `ObjectPropertyAssertion`), 23 sous C2v1 (9 et 7) ; `repair` n'en ajoutait aucun dans ces runs (pas de réparation).
  - E3 : JSON et référentiel identiques à l'octet.
  - C2 d'E2G2v2 sur 2013 : aucun conflit acquis, aucun objet ajouté ; référentiel identique à l'octet ; décisions identiques. Q5 : 413 appels contre 412 au run de référence (s6a, cycle 6 : 18 contre 17), soit la valeur des trois runs antérieurs : variation probable d'un run à l'autre, sans lien avec D5-35 (voir la correction de D5-32).
  - Taille des référentiels : +0,10 % (E2G2) et +0,06 % (C2v1) en XMI, +0,27 % et +0,08 % compressés ; inchangée pour C2 et E3.
- Impact sur la thèse : J3a d'E4G2 sur les référentiels de la génération 2 ; aucun effet sur les décisions.
- Décision de l'auteur (08/11/2026) : « Oui, corriger », à la question « Corriger aussi les justifications des conflits acquis avant le second essai ? ».
- Décision de l'auteur (08/11/2026) sur la variation de Q5 : « Oui, poursuivre », à la question « Accepter cet écart d'un appel et poursuivre ? ». L'observation n'est pas confirmée (aucun run joué deux fois sur le même code) et reste consignée ici. Le nombre d'appels au raisonneur n'entre dans aucune décision sous M0 ni sous le lot G ; il n'est le coût observé que dans l'ablation « sans G » d'E3G2, dont la lecture le mentionnera. Le rejoueur et l'audit d'E4G2 partent des coûts enregistrés.

## D5-36 — Gel de la section 4 d'E3G2 sur le second essai à blanc
- Élément du chapitre : `docs/G2-criteres.md`, en-tête et section 4 (révisée le 08/11/2026, D5-26 et D5-31) : lignes Code, Runs, Réglage, Essai à blanc ; ordre des campagnes ; lectures de K3-budget et de l'ablation « sans G ».
- Constat : la section 4 renvoyait le gel à l'essai à blanc d'E3G2 et ne disait ni l'ordre des campagnes, ni le choix entre 155 et 145 runs, ni les valeurs du réglage. Le second essai à blanc (8 runs, 2013, `ff49188`, arbre propre ; `results/G2/E3G2-blanc-rapport.json`) fait foi pour le gel ; le premier (`be5ad3d`) est archivé sous `results/G2/E3G2-blanc-be5ad3d*` et `runs-E3G2-blanc-be5ad3d-*`. Au second essai, K3-budget (maintenance comprise, D5-31) vaut 1,22 et 1,16 × T·B sur les deux runs M4, au-dessus du seuil de 1,10.
- Ancien texte :
  - en-tête : « Section 4 (E3G2) révisée le 08/11/2026, avant toute exécution d'E3G2 : écart D5-26. K3-exercice et la lecture de K3-budget fixés le 08/11/2026, après le premier essai à blanc d'E3G2 et avant le gel : écart D5-31. » ;
  - encadré de la section 4 : « … K3-exercice et la lecture de K3-budget sont fixés le 08/11/2026 après le premier essai à blanc d'E3G2 (`results/G2/E3G2-blanc-rapport.json`), avant le gel : écart D5-31, qui cite le texte précédent. » ;
  - Code : « `6201fc5` ou plus récent, avec D5-24 et D5-25 » ;
  - Runs : « 155 (135, plus 20 ablations sur S2). Repli, si l'essai à blanc annonce une campagne trop longue : sans R et sans D seulement, 145 runs » ;
  - Réglage : « Sur 2013 seulement (`g2.lastCycle = 8`), sur le code ci-dessus : coefficients de coût et budget seulement ; q_min seulement s'il dépend des coûts ; seuils de famille inchangés (décision 5 de `docs/G2-criteres-v2.md`) » ;
  - Essai à blanc : « M4, M1, M3, A/A sur S0, graines 0 et 1, 2013 : 8 runs, avant le gel ; ses runs M4 servent aussi au contrôle de S1 (`docs/G2-diagnostic-E4.md`) » ;
  - pas de ligne « Ordre des campagnes », pas de lecture de K3-budget ni de l'ablation « sans G ».
- Nouveau texte :
  - en-tête : ajout de « Section 4 gelée le 08/11/2026 sur le second essai à blanc d'E3G2 (`ff49188`) : écart D5-36. » ;
  - encadré : le rapport du premier essai est cité sous son nom d'archive (`results/G2/E3G2-blanc-be5ad3d-rapport.json`) ; ajout de « **Gelée le 08/11/2026** sur le second essai à blanc d'E3G2 (`ff49188`, `results/G2/E3G2-blanc-rapport.json`), décision de l'auteur du 08/11/2026 : écart D5-36, qui cite le texte précédent. » ;
  - Code : « `ff49188` : D5-24 à D5-35 » ;
  - Runs : « 155 (135, plus 20 ablations sur S2). Le repli à 145 runs (sans R et sans D seulement sur S2) n'est pas retenu. Durée estimée sur le second essai à blanc : 21 à 39 h de mur avec 3 processus ; 0,6 à 1,1 Go de référentiels compressés, plus 4,6 Go de copies H2 » ;
  - Réglage : texte d'avant, plus « Valeurs : clé `e3g2` de `config/g2.json`, lue sous le lot G seulement (D5-28, D5-29) : a_L = 3,30·10⁻⁶, a_V = 0,334, a_J = 3,34, coûts a priori de `results/G2/E3G2-reglage.json`, B = 12,3768 (`results/G2/E3G2-reglage-maintenance.json`) » ;
  - Essai à blanc : texte d'avant, plus « Le second essai (`ff49188`, 08/11/2026, `results/G2/E3G2-blanc-rapport.json`) fait foi ; le premier (`be5ad3d`) est archivé sous `results/G2/E3G2-blanc-be5ad3d*` » ;
  - Ordre des campagnes (nouvelle ligne) : « E2G2v2 (S2), puis E3G2 (155 runs), puis E2G2v2-S0 ; décision de l'auteur du 08/11/2026 : « Oui, E3G2 d'abord » ; compatible avec la décision 4 de `docs/G2-criteres-v2.md` (S0 après S2) » ;
  - Lecture de K3-budget (nouveau paragraphe, seuil inchangé) : dépassement du second essai (1,22 et 1,16 × T·B ; 0,63 et 0,62 sans la maintenance) et ses causes (pics de maintenance de 13 à 14 aux cycles 2, 3 et 8 ; un B plus haut laisse entrer plus de stratégies ; décision vraisemblable du contrôleur sur une maintenance moyenne actualisée et des coûts estimés) ; « Le seuil et la lecture de D5-31 ne changent pas ; un dépassement en campagne est un résultat, rapporté avec ses causes. » ;
  - Ablation « sans G » (nouveau paragraphe) : son coût observé est le nombre d'appels au raisonneur, qui peut varier d'un appel d'un run à l'autre (D5-32, D5-35) ; sa sélection en dépend.
  - Critères inchangés : K3-sûreté, K3-exercice (D5-31), K3-budget (seuil et lecture de D5-31), K3-gain, K3-stab, K3-S0, K3-V, Q4v, position durcie.
- Correction appliquée : texte révisé avant toute campagne d'E3G2, commité seul, une fois le rejoueur d'E4G2 passé sur les référentiels du second essai. Aucun seuil n'est réglé sur l'essai (règles 10 et 19).
- Impact sur la thèse : protocole et critères d'E3G2 (section 8.4) ; ordre des campagnes de la génération 2.
- Décision de l'auteur (08/11/2026) : « Oui, geler ainsi », à la question « Geler E3G2 tel que proposé, K3-budget inchangé, une fois le rejoueur passé ? » ; ordre des campagnes : « Oui, E3G2 d'abord », à la question « Faire passer E3G2 avant E2G2v2-S0 dans l'ordre des campagnes ? ».

## D5-37 — Charte d'orchestration, verrou de la machine et contrôle avant lancement
- Élément du chapitre : aucun élément du chapitre ; règles 4 (reproductibilité), 21 et 26 du CLAUDE.md ; lanceur `scripts/g2_campagne.py` (D5-19, S13), utilisé par les campagnes gelées (D5-36).
- Constat : les incidents des 07 et 08/11 relèvent de la coordination entre sessions et de la machine, non du prototype : runs marqués « arbre modifié » (second essai à blanc d'E2G2v2, premier essai d'E3G2), écriture accidentelle dans les sources, commit 27 s avant un lancement, configuration partagée entre expériences (D5-28), disque et RAM à la limite, trous de trace découverts tard (D5-32 à D5-35), suivi d'une campagne perdu au redémarrage d'une session. E3G2 n'avait pas de script de verdict à la veille de sa campagne.
- Correction appliquée, sans effet sur les runs : `docs/G2-orchestration.md` (rôles, règles R1 à R10, portes P1 à P7, créneaux, procédures) ; `docs/G2-decisions.md` (registre des décisions) ; `scripts/g2_verrou.py` (verrou hors du dépôt, création atomique, verrou périmé, adoption d'une campagne lancée sans verrou ; `test_g2_verrou.py`, 13 cas, 7 mutants détectés) ; `scripts/g2_preflight.py` (contrôle avant lancement : arbre au sens de RunMetadata, worktrees internes, classes à jour, models/cwm identique à E1-final, code identique à `ff49188`, critères gelés, scripts de verdict, données, Java, machine, disque, RAM ; `test_g2_preflight.py`, 17 cas sur un dépôt construit, 7 mutants détectés) ; `scripts/g2_campagne.py` exige le contrôle vert et tient le verrou avec son PID jusqu'à la fin (`test_g2_campagne_orchestration.py`, 6 cas, 4 mutants détectés).
- Non-régression : `--lister` donne des unités identiques avant et après la modification pour E2G2, E2G2v2-blanc, E2G2v2, E2G2v2-S0, E3G2-blanc, E3G2 et E3G2 en repli ; le code des workers (commande Java, propriétés, compression) n'est pas touché. Aucune JVM n'a tourné pour cette correction.
- Constat à la première exécution du contrôle (copie principale, 08/11, pendant E2G2v2) : E3G2 est rouge sur `scripts_verdict` (pas de `scripts/g2_verdict_e3g2.py`), et la RAM libre est de 0,3 Go avec les 3 JVM de la campagne.
- Impact sur la thèse : aucun sur les résultats ; la section de méthode peut citer la charte (conduite des campagnes, reproductibilité).
- Décision de l'auteur (08/11/2026) : « continuez avec 'pendant la campagne E2G2v2', charte, décision, verrou et contrôle en python » ; orchestrateur Java et JavaFX après E4G2.

## D5-38 — Lectures des critères gelés d'E3G2 retenues par le script de verdict
- Élément du chapitre : `docs/G2-criteres.md`, section 2 (règle commune de verdict) et section 4 (gelée le 08/11/2026, commit `fdd9a2b`, D5-36) : K3-sûreté, K3-exercice, K3-budget, K3-gain, K3-stab, K3-S0, K3-V, ablations, position durcie.
- Constat : le texte gelé laisse au script de verdict, écrit avant la campagne (porte P5), seize choix de lecture, dont quatre réels (marqués « choix »), qui reviennent à l'auteur.
- Correction appliquée : aucune modification du texte gelé. Lectures écrites dans `scripts/g2_verdict_e3g2.py` et éprouvées par `scripts/test_g2_verdict_e3g2.py` (21 cas ; treize versions faussées du script, toutes détectées, dont une qui ferait d'une seule comparaison satisfaite un échec) :
  1. (choix) « Run de M4 » (K3-exercice, K3-budget) : la condition M4, réplique 0, soit 15 runs ; ni le témoin A/A, ni les ablations, qui sont aussi des runs de méthode M4.
  2. Objet arrêté pour un motif de conflit : objet dont une décision porte `domainConflict`, `dataConflict`, `acquiredConflict` ou `superseded`, quel que soit son statut, à un cycle quelconque (comme D5-27, lecture 6). Les concepts sont rapportés à partir des demandes de changement (`réviser <concept>`) : descriptif, hors de la règle.
  3. Durcissement : cycle où la position suivante de la chaîne est plus haute (règle « durcir »), lu dans la sortie du run ; compté sur l'ensemble des 10 runs M4 de S2 et de S4 ; ceux de S0 sont rapportés par run.
  4. Conflits des cycles 9 à 16 : par run M4, objets dont une décision de conflit tombe entre les cycles 9 et 16 (descriptif).
  5. K3-budget : coût recalculé depuis la sortie du run, avec les coefficients de la clé `e3g2` et `attributsLus` (formule d'`E3Run.proxyCost`) ; à l'essai à blanc, il égale le coût observé enregistré dans le référentiel à 5·10⁻⁷ près. Maintenance M_t = a_V · tests + a_J · justifications de l'étape 1. T est le nombre de cycles du run, B le budget du run. Chaque run de M4 doit être sous 1,10 × T·B.
  6. K3-sûreté : Q1 de tous les runs (méthodes, témoin et ablations) : O^act cohérente à chaque cycle et aucun concept nouvellement insatisfiable, comme en E3 ; la cohérence avec les données (Q6) n'y entre pas.
  7. (choix) K3-gain : l'effet est la médiane des 15 différences appariées de Q4v (cycles 9 à 16), comme en E3. Le plancher A/A est la médiane, sur les paires (scénario, graine), des écarts absolus de Q4v entre M4 et sa réplique A/A : E3 prenait S0 seul et, contre M1, le maximum avec le plancher de M1 ; E3G2 n'a de réplique A/A que de M4, sur les trois scénarios. Wilcoxon signé exact unilatéral : différences nulles écartées, rangs moyens pour les ex aequo, loi exacte par énumération des 2^n signes ; p = 1 sans différence non nulle. Holm sur {M4 contre M1, M4 contre M3}. Une comparaison est satisfaite si la médiane est positive, p de Holm < 0,05 et la médiane dépasse le plancher. K3-gain a trois issues (décision de l'auteur ci-dessous) : les deux comparaisons satisfaites, K3-gain est satisfait ; aucune, il est en échec et le verdict est « non confirmée » ; une seule, il n'est ni satisfait ni en échec, le verdict est au mieux « partiellement confirmée », et la comparaison satisfaite est rapportée (`comparaisonsSatisfaites`). La première version du script (`3d1ef5a`) lisait un échec dès qu'une comparaison échouait ; cette lecture est remplacée.
  8. Nombre effectif de paires : rapporté par comparaison : paires (15), différences non nulles (n du test) et jeux de données distincts (7 : un sous S0, un sous S4, cinq sous S2), sous S0 et S4 les graines ne différant que par l'apprentissage.
  9. (choix) K3-stab : la non-infériorité est lue comme la borne basse de l'IC bootstrap à 95 % de la différence moyenne de Q3 (10 000 tirages, graine 20261101, la procédure de K3-S0) ≥ −0,05, contre M1 et contre M3, sur les 15 paires ; satisfait si les deux. E3 lisait K3-stab comme un test de supériorité (Wilcoxon) ; la section 4 en fait une non-infériorité sans en dire la statistique.
  10. (choix) K3-S0 : procédure d'E3 (bootstrap de la moyenne, 10 000 tirages, graine 20261101), sur les 5 paires de S0, Q4v des cycles 9 à 16. La borne −0,02 vient d'E3, où Q4 était une proportion ; Q4v est un volume (de 6 à 40 environ à l'essai à blanc) : appliquée telle quelle, la borne revient presque à « ≥ 0 ». Le script l'applique telle qu'écrite.
  11. Critères non obligatoires (K3-stab, K3-S0, K3-V) : rapportés, sans entrer dans la règle de verdict, qui ne lit que les critères obligatoires (section 2).
  12. « Non exercé » : ni succès, ni échec, mais non satisfait : au mieux « partiellement confirmée » (comme la décision 7 d'E2G2v2, D5-27, lecture 5).
  13. Ablations : « non exercée » si leurs décisions (statut et motif par objet et par cycle) sont identiques à celles de M4 de même paire ; « exercée » sinon, avec le nombre de décisions différentes et l'écart de Q4v ; « non calculé » si un référentiel manque.
  14. K3-V : médianes des différences appariées M4 − sans V de Q4v, Q3, Q6a et Q6b (descriptif).
  15. Position durcie (E-18) : cycles passés en position 3, par run gouverné (M4, M3, A/A, ablations).
  16. `--blanc` : cycles 1 à 8 de l'essai à blanc, pour éprouver le script, sans valeur de verdict. Ablation « sans G » : la ligne de D5-36 (coût en appels au raisonneur, variable d'un run à l'autre) est reprise dans la sortie.
- Épreuve : sur l'essai à blanc (`ff49188`), en lisant les sorties JSON seulement (le verrou était tenu par la campagne E2G2v2 ; charger les référentiels compte comme une JVM, règle R4), le script redonne les chiffres du rapport de l'essai : K3-budget 120,6 et 114,5 pour une limite de 108,9 ; Q4v M4 − M1 = 29,7, M4 − M3 = 0 ; plancher A/A 0,84 ; K3-gain en échec (2 paires : p de Holm 0,5 et 1). Épreuve avec les référentiels, le 11/11/2026, dans le créneau « solutions-e3 » ouvert par l'orchestrateur après E2G2v2-S0 (lecture seule, sortie hors du dépôt), sur `a7f0699` : code de retour 0 ; les 8 référentiels ont l'empreinte enregistrée par leur run ; mêmes chiffres que ci-dessus pour K3-budget et K3-gain ; K3-sûreté satisfait sur les 8 runs ; K3-exercice « non exercé » : un conflit sur chacun des deux runs de M4 (`domainConflict` sur s2-1-1 au cycle 1, concept Programme), mais aucun run de M4 sous S2 ni S4 dans l'essai, et durcissements de S0 rapportés à part (0 et 1) ; conflits des cycles 9 à 16 hors de l'essai ; aucune position durcie ; aucune ablation dans l'essai, donc la lecture 13 n'est pas exercée ; verdict d'essai « non confirmée », sans valeur de verdict.
- Limite : les décisions des ablations ne sont comparées qu'à M4 de même paire ; K3-exercice lit les décisions et les demandes de changement, sans rejeu de P_θ ni de l'algorithme 2 (règle R6).
- Impact sur la thèse : lecture du verdict d'E3G2 (section 8.4).
- Décision de l'auteur (08/11/2026), prise avant toute donnée de 2014 (la campagne d'E3G2 n'a pas commencé ; seul l'essai à blanc, sur 2013, a été lu) : « Oui, les quatre », à la question « Retenir les quatre lectures de D5-38 selon mes recommandations ? » (registre `docs/G2-decisions.md`, ligne 25). Lecture 1 retenue : la condition M4 seule (15 runs), A/A et ablations rapportés à part. Lecture 7 : la lecture à trois issues, recommandée, remplace celle de la première version du script ; le plancher A/A reste pris sur les 15 paires. Lecture 9 retenue : borne basse de l'IC bootstrap ≥ −0,05, contre M1 et contre M3. Lecture 10 retenue : −0,02 sur Q4v, tel qu'écrit ; le décalage d'échelle avec E3, où Q4 était une proportion, est noté dans la lecture du verdict, sans changer le seuil. Les autres lectures suivent le texte, E3 ou E2G2v2. Le script avait été confié à Solutions E3 le 08/11/2026 : « Oui, à la session E3 » (registre, ligne 24).

## D5-39 — Scénario S4 redéfini dans la génération 2 (lot O)
- Élément du chapitre : scénario S4 de `spec/scenarios-derive.md` (révision de O^e par l'expert à c*, D3-4) ; `spec/ontologie-g2-relecture.md`, section 6, et `docs/socle-commun-ontologie.md`, section 6 (« S4 : à redéfinir ») ; S4 dans les 155 runs d'E3G2 (`docs/G2-criteres.md`, section 4, gelée le 08/11/2026, D5-36).
- Constat : la spécification décrit toujours S4 comme en E3 : à c*, redéfinition d'`EtudiantActif` par `ActiviteReguliere` (D3-4) et ajout de `PreditARisque ⊓ Diplome ⊑ ⊥`. La relecture de l'ontologie du 05/11 demandait de redéfinir S4, car `ActiviteReguliere` entre dans O^e et la disjonction est écartée (une prédiction n'est pas un fait). La redéfinition a été codée au commit `a8fe445` (05/11/2026, lots Q, O, B, G, V) dans `E3Run.s4RevisionG2`, appliquée sous le lot O, sans être consignée. Sous le lot O, l'expert remplace à c* l'axiome `EtudiantActif ≡ Etudiant ⊓ ∃aActivite.Activite` par `EtudiantActif ≡ Etudiant ⊓ ∃aActivite.ActiviteReguliere`, et rien d'autre : la déclaration d'`ActiviteReguliere` et `ActiviteReguliere ⊑ Activite` sont déjà dans O^e, et la disjonction n'est pas ajoutée. `ActiviteReguliere` désigne au moins 8 jours actifs dans la fenêtre, le seuil d'E3 (relecture, axiome 3). Deux conséquences sont relevées sans correction :
  1. Sans le lot O (ablation « sans O »), le run garde l'ontologie et l'ABox d'E3, et c'est la révision d'E3 qui s'applique (`s4Revision` : déclaration, sous-classe, équivalence et disjonction). Sur S4, l'ablation « sans O » change donc aussi le contenu de la révision, ce qui fait partie de ce que le lot O apporte.
  2. La demande de changement enregistrée (`WarehouseOperation::ChangeRequest` `S4-c<c*>`) garde le texte d'E3 sous les deux versions : `changeDescription` = « Redéfinition d'EtudiantActif (ActiviteReguliere) ; PreditARisque ⊓ Diplome ⊑ ⊥ », `changeReason` = « scénario S4 (spec/scenarios-derive.md, D3-4) ». Sous le lot O, la description cite un axiome qui n'est pas ajouté. Les axiomes réellement retirés et ajoutés sont ceux de la révision de O^e (`repo.reviseExpert`) et, sous `g2.traces`, de l'`OntologyRevision` qui renvoie à la demande.
- Correction appliquée : aucune dans le code, gelé jusqu'à la fin d'E2G2v2-S0 (`ff49188`, charte R3). Consignation seulement ; la ligne S4 de `spec/scenarios-derive.md` (spécification d'E3) n'est pas réécrite. Fait foi pour la génération 2 : la redéfinition d'`EtudiantActif` par `ActiviteReguliere` seule, sans la disjonction.
- Impact sur la thèse : tableau des scénarios de dérive (`tab-scenarios-derive`) et texte de S4 dans le chapitre 6 en version corrigée (DA-1, registre ligne 26) : S4 de la génération 2 = redéfinition d'`EtudiantActif` seule. Lecture de l'ablation « sans O » sous S4 (conséquence 1). E4G2 : le texte libre de la demande de changement ne fait pas foi pour une question d'audit sur la révision de S4 ; ce sont les axiomes révisés (conséquence 2), à noter avant le gel des critères d'E4G2.
- Décision de l'auteur (09/11/2026) : « Oui, les cinq (Recommended) », à la question « Les cinq autres points d'E3G2 : […] O-7 (consigner la redéfinition de S4) […]. Les retenir tels que recommandés ? », posée dans la session « Couche Knowledge CWM » (registre `docs/G2-decisions.md`, ligne 30).

## D5-40 — Seuil de validité unique (0,66) au lieu de q_min^f (C6-7)
- Élément du chapitre : C6-7 (utilité à validation différée, chapitre 6) ; `spec/corrections-g2.md`, section C6-7 (« La validité reprend la règle de Q4 (D3-20), avec q_min^f pour les règles, les définitions et […] la précision des prédictions de s6 ») ; C6-5 (q_min par famille).
- Constat : relevé le 10/11/2026 par la révision des chapitres 5 et 6 (session « Rédaction Validation Expérimentale », registre ligne 64), vérifié dans le code. La spécification et le chapitre 6 jugent la validité d'un objet avec q_min^f, le seuil de sa famille. Le code de la génération 2 applique un seuil unique, `seuilValidite` = 0,66 de `config/g2.json`, fixé sur 2013 à l'étape G2.5 (commit `6f61ea9`, 05/11/2026, `results/G2/G2.5.json`), quelle que soit la famille : `E3Run` (ligne 387) le passe au lot D (invalidation des règles, ligne 558), au lot V (`DeferredValidator`, ligne 412) et à l'évaluation de Q4 et Q4v (`ValidityEvaluator`, ligne 856). Les q_min^f de `config/g2.json` (assertion 0,41, correspondence 0,45, logical 0,36, statistical 0,60, structural 0,17) restent ceux de R^s_t (C6-5), non ceux de la validité. Sans `config/g2.json` (E3), le seuil reste q_min. Le seuil de 0,66 figure déjà dans les critères gelés d'E2G2v2 (`docs/G2-criteres-v2.md`, paramètres a priori ; décision 2 : « 0,66, le seuil de validité de la génération 2 ») et d'E3G2 (`docs/G2-criteres.md`, paramètres), et dans la règle de validité des règles à exceptions (D5-23, D5-24). Aucun écart ne le rapportait à C6-7.
- Correction appliquée : aucune. Le code est gelé jusqu'à la fin d'E2G2v2-S0 (`ff49188`, charte R3), et les trois campagnes de la génération 2 ont tourné ou tournent avec 0,66 : changer le seuil changerait Q4, Q4v, les lots D et V et leurs verdicts. Consignation seulement ; la spécification n'est pas réécrite.
- Impact sur la thèse : chapitre 6 (C6-7) et annexe des protocoles : la validité est jugée avec un seuil unique de 0,66, fixé sur 2013, et non avec q_min^f ; q_min^f reste le seuil d'entrée de R^s_t (C6-5). La lecture de Q4v d'E3G2 et de K2-règles d'E2G2v2 n'en change pas : leurs critères gelés nomment déjà 0,66.

## D5-41 — Réouverture après révision sans axiomes tracés : `OntologyRevision.removed` et `added` jamais écrits (MM-7)
- Élément du chapitre : MM-7 (`spec/corrections-g2.md` : `OntologyRevision` avec `cycle`, `request`, `added` et `removed : DL::Axiom [0..*]`) ; C5-6 (réouverture d'un rejet `domainConflict` après une révision de O^e) ; QA15 (`docs/G2-criteres-E4G2.md`, section 3) ; invariant `rouvertureMotivee` (`spec/audit-g2.ocl`) ; D5-39, conséquence 2.
- Constat : relevé le 11/11/2026 par la session Solutions E4 en préparant T6 d'E4G2, par lecture du code et sans référentiel ; vérifié dans le code par la session principale et par la session de coordination. La seule création d'`OntologyRevision` est dans `E3Run` (lignes 461-466, scénario S4, sous `g2.traces`) : elle écrit `cycle` et `request`, jamais `removed` ni `added`, quel que soit le lot. Aucune autre classe ne les écrit ; le métamodèle les déclare (`GovernanceMetamodelBuilder`, lignes 258-259). Trois conséquences :
  1. L'invariant `rouvertureMotivee` et QA15 ne justifient une réouverture après un rejet `domainConflict` que par une `OntologyRevision` postérieure au rejet dont `removed` contient un axiome de la justification. Toute réouverture C5-6 des runs S4 d'E3G2 échoue donc à J1. On ne sait pas, avant le gel des critères d'E4G2, si le corpus en contient : il est protégé (R6), et le décompte des strates ne distingue pas C5-5 de C5-6.
  2. D5-39 (conséquence 2) écrit que les axiomes réellement retirés et ajoutés sont, « sous `g2.traces`, [ceux] de l'`OntologyRevision` qui renvoie à la demande », et son impact sur la thèse, que « ce sont les axiomes révisés » qui font foi. Pour l'`OntologyRevision`, c'est faux : elle ne porte aucun axiome. D5-39 n'est pas réécrit ; la correction se lit ici. La précision P14 des critères d'E4G2 portait la même erreur ; elle est corrigée (`42ad145`, branche `g2-e4-audit`).
  3. Ce que le référentiel garde : un axiome retiré de O^e reste un objet DL de l'ontologie de l'expert, mais quitte le contenu de l'unité `Oe` (`Repository.reviseExpert`). Avec une seule révision par run, comme sous S4, les axiomes retirés se lisent donc par la structure, sans lire de texte ; les axiomes ajoutés ne se distinguent pas des axiomes d'origine.
- Correction appliquée : aucune dans le prototype des campagnes, dont les référentiels sont écrits (E2G2v2, E3G2, E2G2v2-S0) ; corriger `E3Run` ne les changerait pas. Règle stricte gardée : `rouvertureMotivee`, QA15 et le rejoueur restent tels qu'écrits ; une réouverture C5-6 sans `removed` est une trace insuffisante, défaut du prototype, comptée comme échec dans le verdict d'E4G2 (décision 5). La lecture structurelle (un axiome de la justification du rejet est un objet de l'ontologie de l'expert absent du contenu de O^e) est rapportée à part par l'auditeur, à titre descriptif et hors verdict (`Auditor.structuralReopenings`, sortie `g2ReopeningsStructural` d'E4Audit ; test `G2ReopeningAfterRevisionTest`). Précision P15 des critères d'E4G2. Cas construits de T6 (`docs/G2-E41-E46.md`) : `J-rev`, révision avec `removed`, justifiable ; `D-rev-E3Run`, révision écrite comme `E3Run`, J1 en échec attendu.
- Impact sur la thèse : chapitre 6, validation d'E4G2 : si le corpus contient des réouvertures C5-6, elles comptent comme traces insuffisantes du prototype, nommées, et la lecture structurelle est rapportée à part ; le métamodèle (MM-7) reste tel que spécifié, le prototype ne le remplit pas. D5-39, conséquence 2 et impact, se lit avec ce correctif : pour une question d'audit sur la révision de S4, l'`OntologyRevision` ne fait foi que de son cycle et de sa demande.
- Décision de l'auteur (11/11/2026) : « Règle stricte (a) », à la question « Quelle règle pour une réouverture après révision sans axiomes tracés ? », options « Règle stricte (a) » (recommandée) et « Lecture structurelle (b) », posée dans la session « Couche Knowledge CWM » (registre `docs/G2-decisions.md`, ligne 87, branche `g2-orchestration`).

## D5-42 — Alarmes du capteur jamais tracées comme `Indicator` de sorte `drift` (MM-4)
- Élément du chapitre : MM-4 (`spec/corrections-g2.md` : « les alarmes sont des `Indicator` de type `drift` ; `rules` n'est plus lu par l'audit ») ; C6-6 ; QA5 (`docs/G2-criteres-E4G2.md`, section 3) ; S1 (concept des séries) ; K4-fidélité-forte.
- Constat : relevé le 11/11/2026 par la session Solutions E4 au banc E4.1 étendu (base construite `G-M4-E3Run`), vérifié dans le code. `GovernanceStore.recordDecision` écrit un `Indicator` de sorte `drift` pour toute clé « domain:drift:C » qu'on lui passe, mais `E3Run` ne lui en passe jamais : ses indicateurs sont les séries du capteur (proportion, nouveauté), ceux de la politique et la maintenance. L'alarme n'est écrite que dans le texte `rules` (« alarme : … »), que l'audit de la génération 2 ne lit plus (MM-4, C6-6). Conséquences :
  1. Dans les runs gouvernés d'E3G2 sous dérive (S1 à S4), le rejoueur rejoue des alarmes que le référentiel ne trace pas : J2-fort échoue à chaque cycle d'alarme. J2-faible tient, γ_t = γ_bas étant enregistré.
  2. QA5 n'est jamais posée sur le corpus.
  3. Aucune lecture structurelle ne nomme la série en alarme : γ_bas dit qu'une alarme a eu lieu, pas sur quelle série.
  Sur S0 (réserve, essais à blanc d'E3G2), aucune alarme : le défaut n'avait pas été vu.
- Correction appliquée : aucune dans le prototype des campagnes. Règle stricte : un cycle d'alarme non tracé est une trace insuffisante en J2-fort, rapportée (K4-fidélité-forte) ; J2-faible et K4-rejeu ne sont pas touchés. QA5 est éprouvée par E4.6, sur des référentiels construits qui tracent les alarmes (`G2ConstructedRun`, indicateurs `drift`, MM-4) ; la base `G-M4-E3Run` d'E4.1 reproduit la trace d'E3Run. Précision P16 des critères d'E4G2.
- Impact sur la thèse : chapitre 6, validation d'E4G2 : la fidélité forte du rejeu de la gouvernance d'E3G2 sous dérive est limitée par cette trace ; les cycles en cause sont nommés et comptés ; la rejouabilité faible (K4-rejeu) reste le critère du verdict. Le métamodèle (MM-4) reste tel que spécifié ; le prototype ne le remplit pas.
- Décision de l'auteur (11/11/2026) : « Règle stricte (a) (Recommended) », à la question « Alarmes du capteur jamais tracées dans le référentiel (trouvé par Solutions E4 avant le gel d'E4G2) : sous dérive, la rejouabilité forte d'E3G2 échoue à chaque cycle d'alarme, la faible tient. Quelle règle pour l'audit ? », posée dans la session « Couche Knowledge CWM » (registre `docs/G2-decisions.md`, ligne 97, branche `g2-orchestration`).

## D5-43 — Rejet au cycle même de la rétrogradation (C5-10), contraire à l'algorithme 1
- Élément du chapitre : algorithme 1 complet (`spec/corrections-g2.md`, section 3, lignes 245 à 248 et 265 à 267) ; C5-10 ; C5-4 ; D2-11 (une décision par objet et par cycle).
- Constat : relevé le 11/11/2026 par le rejoueur d'E4G2 (code R-statut sur la décision `dec-r8-1@13` de la base construite `G-M0`, banc E4.1 étendu de Solutions E4), vérifié dans la spécification par Solutions E4 et par la session principale. À l'étape 1, l'algorithme 1 retire vers `tentative` un objet confirmé présent dans une justification de O^act ∪ A_t incohérente (C5-10, u(k) ← t). La ligne 248 ne rejette sur non (V1e) ou non (V2e) que les objets `tentative` « non rétrogradés à ce cycle », et l'étape 3 ne fait que promouvoir. Le service teste à l'étape 3 tout objet `tentative` de qualité et de stabilité suffisantes, et le rejette si le test conclut au rejet. Un objet rétrogradé par C5-10 au cycle t, dont le contenu contredit à lui seul les données (non (V2e)), est donc rejeté `dataConflict` au cycle t, au lieu de rester `tentative`, motif `demoted`, jusqu'au rejet du cycle t + 1. Sous le lot C, l'étape 1 rejette déjà les objets `tentative` non rétrogradés qui échouent à (V1e) ou à (V2e) : un rejet à l'étape 3 ne peut toucher qu'un objet rétrogradé au même cycle (C5-4 ou C5-10). La première lecture de Solutions E4 (« l'étape 3 teste l'objet rétrogradé et le rejette ») n'est pas soutenue par le texte ; elle est retirée.
- Correction appliquée : aucune dans le prototype des campagnes. La spécification fait foi : ces décisions sont des décisions du prototype contraires à l'algorithme 1, relevées par J2 (R-statut) et comptées par l'audit comme défauts du prototype (décision 5). Précision P17 des critères d'E4G2. E4.1 : les bases justifiables du générateur évitent le cas ; la base `G-C5-10-rejet` le garde, comme témoin d'un défaut du prototype que J2 doit relever.
- Impact sur la thèse : chapitre 5, algorithme 1 inchangé ; validation d'E4G2 : les campagnes E2G2v2 et E3G2 ont pu porter ce défaut ; l'audit en donnera l'étendue, décisions en cause nommées et comptées. L'écart porte sur le cycle du rejet : un cycle trop tôt.
- Décision de l'auteur (11/11/2026) : « Spécification telle qu'écrite (a) (Recommended) », à la question « Le prototype rejette une règle au cycle même où C5-10 la rétrograde, alors que l'algorithme 1 (ligne 248) n'autorise ce rejet qu'au cycle suivant. Le rejoueur le relève ; le cas peut exister dans E2G2v2 et E3G2. Quelle règle retenir ? », posée dans la session « Couche Knowledge CWM » (registre `docs/G2-decisions.md`, ligne 98, branche `g2-orchestration`).

## D5-44 — S8 d'E4G2 : durées du raisonneur comparées comme des grandeurs, filtre corrigé après la première comparaison
- Élément du chapitre : proposition 6.5 (rejouabilité, contrôleur déterministe) ; critères d'E4G2, section 6, K4-déterminisme (S8, préalable hors verdict : « Deux runs d'E3G2 (M4 et M3) rejoués : décisions et coûts | Identiques »).
- Constat : le 11/11/2026, M4 et M3 d'E3G2 sur S2, graine de données 15, ont été rejoués par `scripts/g2_s8.py` (commit `dc920ac`), sur des copies neuves de la base S2-g15. Leurs référentiels sont identiques à l'octet à ceux de la campagne (commit `1c175f9`), et leurs décisions de réinjection aussi (436 et 459). La comparaison a pourtant conclu « différents » : ses seuls écarts sont deux valeurs par run dans `consistencyByReasoner`, aux positions [1] et [2]. Ce sont les nanosecondes cumulées et maximales des tests de cohérence de HermiT, que `DualOracle.consistencyByReasoner` documente comme « Mesure seulement ». Pour M4 : 110 458 825 000 contre 100 847 894 000 ns, et 1 479 672 200 contre 1 558 894 600 ns. Le nombre de tests (158) est identique. Le champ est une liste sans clé : le filtre des durées de `g2_non_regression.compare`, qui travaille par nom de clé, ne l'a pas écarté. `g2_nr.py` ne compare que `cycles` et `summary` et ne rencontre pas ce champ. Le lanceur de S8 compare la sortie JSON entière.
- Correction appliquée : `scripts/g2_s8.py` (`without_measures`) ne garde de `consistencyByReasoner` que le nombre de tests ; les deux durées sont ignorées. Deux tests ajoutés : les nanosecondes ignorées, et le nombre de tests toujours comparé. 23 tests, 12 mutants sur 12 tués. Nouvelle comparaison sans nouveau run : M4 et M3 « identique », K4-déterminisme « identiques » (`results/G2/E4G2-S8.json`). La première sortie est gardée telle quelle (`results/G2/E4G2-S8-premiere-comparaison.json`). La correction a été faite après avoir vu le résultat : elle ne touche qu'à des durées, jamais à une décision ni à un coût de la décision.
- Impact sur la thèse : validation d'E4G2, préalable S8 : le déterminisme se lit sur les référentiels identiques à l'octet, la plus forte des trois comparaisons, que la correction ne touche pas. Les deux passages de la comparaison sont rapportés.
- Décision de l'auteur (11/11/2026) : « Corriger et recomparer (Recommended) », à la question « S8 (déterminisme d'E4G2, hors verdict) : M4 et M3 rejoués sur S2, graine 15, donnent des référentiels identiques à l'octet à ceux de la campagne E3G2, et les mêmes 436 et 459 décisions. Le script conclut pourtant « différents » : ses seuls écarts sont deux durées du raisonneur (nanosecondes cumulées et maximales, champ consistencyByReasoner), rangées dans une liste sans nom que son filtre des durées n'a pas vue. Quelle lecture retenir ? », posée dans la session « Couche Knowledge CWM ».

## D5-45 — Volet c d'E4G2 : la valeur d'un indicateur de domaine, neutre sous M3, absente de la liste gelée des champs neutres
- Élément du chapitre : critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`), section 4 (« Champs neutres » ; règle 25) et section 6 (K4-mutation) ; `config/mutations-e4g2.json` (« champsNeutres », opérateur X5) ; `spec/mutations.md` (classement d'un mutant non détecté) ; définitions 6.5 et 6.7 (capteur exogène, alarme de Page-Hinkley).
- Constat : relevé le 11/11/2026 par la session Solutions E4, à l'essai du lanceur du volet c (`G2E44Mutants`, `scripts/g2_e44_mutations.py`) sur quatre référentiels de la réserve (essais à blanc ; plan `results/G2/E4G2-mutations-essai-plan.json`). Aucun référentiel du corpus n'a été muté. 275 mutants détectés sur 277, 4 témoins acceptés sur 4 (`results/G2/E4G2-mutations-essai.json`). Les deux mutants non détectés sont les deux X5 « domaine-seuil » du référentiel M3 (`runs-E3G2-blanc-M3/S0-M3-g0`) : valeur d'un indicateur de domaine augmentée de 0,5, au-delà du seuil d'alarme (sites `indicator-domain:proportion:EtudiantActif-5` et `indicator-domain:novelty:Etudiant-5`). Les deux X5 « domaine-seuil » du référentiel M4 sont détectés par J2. Sous M3, le prototype ne lit pas le capteur : `Controller.java`, ligne 217, `alarmed = mode == Mode.STATISTICAL ? Set.of() : drift.update(sensor)`. Le rejoueur fait de même (`rejoueur/gouvernance.py`, ligne 316) : son rejeu de l'original et des deux mutants est identique, cycle par cycle (aucune alarme, mêmes γ_t, positions et règles). Ce n'est donc pas une lacune du rejoueur. La structure des séries reste contrôlée : sous M3, X5 « supprimer » et X22 sont détectés. Sous M3, la valeur d'un indicateur de domaine n'entre dans aucun calcul : le site est neutre par construction (`spec/mutations.md`). La liste gelée des champs neutres sous M3 ne le nommait pas. Sur les quatre runs M3 du corpus tirés pour les mutations, ces mutants auraient été classés « défaut de l'audit », et K4-mutation aurait été non satisfait.
- Correction appliquée, avant tout passage sur le corpus :
  1. `config/mutations-e4g2.json`, liste « champsNeutres ». Ancien texte : « sous M3 : coverage, EvaluationCriterion.weight, admissibilityThreshold ». Nouveau texte : « sous M3 : coverage, EvaluationCriterion.weight, admissibilityThreshold, valeur d'un indicateur de domaine (X5 « domaine-seuil » : aucune alarme en mode statistique, D5-45) ». Rien d'autre ne change dans la configuration.
  2. Lanceur : sous M3, X5 « domaine-seuil » est exclu avant la mutation, comme X3 et les variantes `coverage` de X2 et `admissibilityThreshold` de X4. L'exclusion est rapportée parmi les exclus. Un test échoue si elle manque.
  3. Le plan tiré (`results/G2/E4G2-tirage-mutations.json`, commit `2064998`) enregistre l'empreinte de la configuration du tirage. Le lanceur relit cette configuration dans le commit du tirage. Il accepte la configuration amendée seulement si elle ne diffère de celle du tirage que dans « champsNeutres », chaque entrée ancienne gardée ou prolongée ; sinon, il refuse. Les référentiels tirés, les opérateurs et les graines ne dépendent pas de cette liste : le plan reste valable.
  4. Les critères gelés (`docs/G2-criteres-E4G2.md`) ne sont pas modifiés : l'écart s'y réfère. Section 4, « Un mutant non détecté hors de ces champs est un défaut de l'audit » : par le présent écart, ce champ s'ajoute aux champs neutres sous M3.
- Constats sans changement, relevés au même essai :
  1. X10 et X11 : la configuration les décrit sur « la justification d'un domainConflict ou d'un acquiredConflict ». `Mutators` ne tire leurs sites que parmi les décisions `domainConflict`. Les sites tirés sont un sous-ensemble de ceux que décrit la configuration. Aucune correction : `Mutators` est pris tel qu'au gel.
  2. La configuration garde, sur la valeur d'un indicateur de domaine, la mention « (à vérifier avant le gel) ». La vérification a été faite et tranchée dans les critères gelés (section 4) ; la mention n'est pas retirée.
- Impact sur la thèse : validation d'E4G2, K4-mutation. La liste des champs neutres sous M3 compte un champ de plus, nommé et justifié par le code du contrôleur. Les mutants X5 « domaine-seuil » ne portent que sur les runs du contrôleur ontologique (M4, A/A, ablations). Le classement des mutants non détectés reste celui de `spec/mutations.md`, sans reclassement a posteriori : le champ est exclu avant toute mutation du corpus. La sortie de l'essai sur la réserve, qui a révélé le cas, est gardée telle quelle et rapportée.
- Décision de l'auteur (11/11/2026) : « Écart et exclusion (Recommended) », à la question « E4G2, volet c, essai sur la réserve : 275 mutants détectés sur 277. Les 2 non détectés sont X5 « domaine-seuil » (valeur d'un indicateur de domaine poussée au-delà du seuil d'alarme) sur le référentiel M3. Sous M3, le prototype ne lit jamais le capteur (Controller.java, ligne 217 : aucune alarme en mode statistique), donc ce site ne change aucune décision : il est neutre par construction. Mais la liste gelée des champs neutres sous M3 ne le nomme pas, et sur les 4 M3 du corpus ces mutants seraient classés « défaut de l'audit », ce qui rendrait K4-mutation non satisfait. Quelle règle ? », posée dans la session « Couche Knowledge CWM » (en-tête « X5 sous M3 »).

## D5-46 — E2G2v2-I : lectures du pilote et de KI-coût, analyse bayésienne réduite à B-coût et B-gain
- Élément du chapitre : volet E2G2-I replanifié sur E2G2v2 (D5-20) : `docs/G2-inference-protocole.md` (sections 6, 7.2, 7.6, 8), `docs/G2-criteres-inference.md` (section 1, « Répétitions » ; section 2, KI-coût ; décision 1), gelés le 07/11/2026 ; `docs/G2-criteres-bayes.md` (sections 2, 4, 7 ; décision 1), gelés le 07/11/2026 (D5-17). Aucun de ces fichiers n'est modifié.
- Constat :
  1. KI-coût est « descriptif : médiane de r, IC bootstrap à 95 %, plancher A/A, test de Holm rapporté sans seuil de verdict », avec « Wilcoxon signé sur les log r, apparié par (graine, cycle) », sans fixer l'unité du bootstrap, la définition du plancher ni le sens du test.
  2. Le pilote fixe N « à 10, ou à 5 si le pilote de 2013 estime le volet à plus de 8 h », sans formule d'estimation. `G2Inference` n'enregistre pas le temps des contrôles (section 4 du protocole), que l'estimation doit compter.
  3. `scripts/g2_bayes.py` n'a jamais été écrit. B-qual et B-temps portent sur les sorties d'E2G2 (`E2G2-Q6u.json`, `E2G2-temps.json`), état remplacé par E2G2v2 (D5-19, D5-20).
  4. La validation 2 de l'échantillonneur (« cas analytique ») porte sur M-qual, qui disparaît avec B-qual.
  5. Les noms de sortie du protocole et des critères bayésiens sont ceux d'E2G2 (`results/G2/E2G2-inference.json`, `E2G2-inference.csv`, `E2G2-bayes.json`, `E2G2-bayes.csv`). Le lanceur, inchangé depuis `ff49188`, écrit `results/G2/E2G2v2-inference-pilote.json` et `results/G2/E2G2v2-inference.json`, sans fichier CSV.
- Décisions de l'auteur (11/11/2026, avant toute sortie d'E2G2v2-I ; registre `docs/G2-decisions.md`, lignes 128 à 130, commit `071b7e9` de `g2-orchestration`) :
  - Ligne 128, en-tête « KI-coût ». Question : « E2G2v2-I, KI-coût (descriptif, décision 1 du 07/11) : les critères gelés disent « médiane de r, IC bootstrap à 95 %, plancher A/A, Wilcoxon signé sur les log r apparié par (graine, cycle), Holm sur {I-coh, I-cla, I-rea} », sans fixer l'unité du bootstrap, la définition du plancher ni le sens du test. Quelle lecture retenir ? » Réponse : « Paires et plancher A/A (Recommended) », soit « Par opération : r = médiane C2 / médiane C0 sur chaque paire (graine, cycle) valide ; IC par bootstrap des paires, 10 000 tirages, graine 20261107 ; plancher = mêmes grandeurs pour C2 contre A/A, effet « au-dessus du plancher » si |médiane log r| > |médiane log r_AA| ; Wilcoxon exact bilatéral, Holm rapporté sans seuil de verdict. »
  - Ligne 129, en-tête « Pilote N ». Question : « E2G2v2-I, pilote sur 2013 (C0 et C2, graine 10, cycles 1 à 8, une exécution par opération) : il fixe N à 10, ou à 5 si le volet est estimé à plus de 8 h, sans formule d'estimation écrite. Laquelle fixer avant de le lire ? » Réponse : « Moyenne par condition (Recommended) », soit « T(N) = (1 + N) × 40 × (t̄_C0 + 2 t̄_C2), où t̄ est la moyenne sur les 8 états du pilote de la somme des trois opérations (A/A estimé comme C2), plus le temps des contrôles mesuré au pilote × 120/16. N = 10, ou 5 si T(10) > 8 h. »
  - Ligne 130, en-tête « Bayésien ». Question : « E2G2v2-I, analyse bayésienne complémentaire (D5-17, gelée le 07/11 : B-qual et B-temps sur E2G2, B-coût et B-gain sur le volet d'inférence) : son script, scripts/g2_bayes.py, n'a jamais été écrit. Que faire ? » Réponse : « B-coût et B-gain seuls (Recommended) », soit « Écrire g2_bayes.py pour les deux analyses du volet d'inférence, validé sur données synthétiques avant toute lecture des sorties d'E2G2v2-I ; B-qual et B-temps, qui portent sur E2G2 remplacée par E2G2v2, sont abandonnés par un écart D5-n. »
- Ancien texte (`docs/G2-criteres-bayes.md`, section 2) : quatre lignes, « B-qual | `results/G2/E2G2-Q6u.json` | d_{g,t} = Q6u(C2) − Q6u(C0), et d^AA_{g,t} = Q6u(C2) − Q6u(A/A), par graine g et cycle évalué t » ; « B-temps | `results/G2/E2G2-temps.json` | y_{q,g,p} = log(médiane C2 / médiane C0), par requête q, graine g, présentation p ; de même C2 contre A/A » ; « B-cout | `results/G2/E2G2-inference.json` | y_{g,t,o} = log(médiane C2 / médiane C0), par graine, cycle et opération o ; de même C2 contre A/A » ; « B-gain | `results/G2/E2G2-inference.json` | n_{c,g,t} : réponses gagnées par concept c ; pour `EtudiantASuivre` et `PreditARisque`, réponses gagnées jugées et justes ». Décision 1 : « Périmètre | Les quatre analyses B-qual, B-temps, B-cout et B-gain. Variante : E2G2-I seulement (B-cout, B-gain) ».
- Nouveau texte : section 2 réduite à « B-cout | `results/G2/E2G2v2-inference.json` | y_{g,t,o} = log(médiane C2 / médiane C0), par graine, cycle et opération o ; de même C2 contre A/A » et « B-gain | `results/G2/E2G2v2-inference.json` | n_{c,g,t} : réponses gagnées par concept c (C2 contre C0) ; pour `EtudiantASuivre` et `PreditARisque`, réponses gagnées jugées et justes ». Décision 1 : « Périmètre : B-cout et B-gain seuls, sur E2G2v2-I (décision de l'auteur du 11/11/2026, registre, ligne 130) ; B-qual et B-temps abandonnés ». M-qual et M-temps, leurs lectures de la section 6 et la règle « 2014B sans levier » ne s'appliquent plus.
- Validation 2 adaptée. Ancien texte (section 4) : « Cas analytique. M-qual à variances connues comparé à sa loi a posteriori exacte : écart sur la moyenne et l'écart type inférieur à 2 % de l'écart type. » Nouveau texte : « Cas analytique. M-cout à variances connues (τ_a = 0,10, τ_b = 0,05, σ = 0,10, valeurs de la validation 1), sur un jeu synthétique aux tailles réelles (5 graines × 8 cycles, graine 20261500), comparé à la loi a posteriori exacte de μ (loi gaussienne de y = μ1 + Z_a a + Z_b b + ε intégrée en a et b, μ ~ N(0, 0,5²), calcul par Cholesky) : écart sur la moyenne et l'écart type inférieur à 2 % de l'écart type exact. » Même modèle conjugué que M-qual, aux lois a priori de M-cout ; l'épreuve garde son objet (vérifier les tirages exacts et la translation conjointe).
- Noms de sortie. Ancien texte : `results/G2/E2G2-inference.json` (protocole, sections 7.6 et 8 ; critères bayésiens, section 2), `results/G2/E2G2-inference.csv` (protocole, section 8), `results/G2/E2G2-bayes.json` et `.csv` (critères bayésiens, section 7). Nouveau texte : `results/G2/E2G2v2-inference-pilote.json` et `results/G2/E2G2v2-inference.json` (écrits par `G2Inference`, sans CSV), `results/G2/E2G2v2-inference-pilote-analyse.json` et `results/G2/E2G2v2-inference-analyse.json` (`scripts/g2_inference.py`), `results/G2/E2G2v2-bayes-validation.json`, `results/G2/E2G2v2-bayes.json` et `results/G2/E2G2v2-bayes.csv` (`scripts/g2_bayes.py`).
- Correction appliquée : `scripts/g2_inference.py` (modes `horodater`, `pilote`, `campagne`) et `scripts/test_g2_inference.py` ; `scripts/g2_bayes.py` (modes `valider`, `analyser`) et `scripts/test_g2_bayes.py` (chaînes courtes) ; entrée `E2G2v2-I` de `scripts/g2_preflight.py` et son test. Lectures écrites dans les scripts, au-delà des trois décisions :
  1. (choix) Temps des contrôles du pilote : la sortie du lanceur est horodatée ligne à ligne (`g2_inference.py horodater`) ; le temps des contrôles est l'écart entre la première et la dernière ligne « [E2G2-I] contrôle », soit 15 contrôles, ramené à 16 (× 16/15). Sans journal utilisable (16 lignes, horodatage croissant et non constant), N n'est fixé que si T(10) dépasse déjà 8 h sans les contrôles (N = 5) ; sinon N est « non déterminé ».
  2. Le temps de chargement (`chargement`) est rapporté, non compté : la décision 2 ne compte que les trois opérations. Un état du pilote incohérent avec A_t, donc non mesuré, est écarté de la moyenne, et compté.
  3. KI-contrôle sous 90 % pour une condition : volet « non mesurable » ; les autres grandeurs sont calculées et rapportées comme telles, sans valeur de critère.
  4. KI-monotonie et KI-gain portent sur les paires (graine, cycle) dont les deux états sont valides et cohérents avec A_t ; une paire utilisable sans réponses enregistrées est listée. A/A contre C0 est rapporté à part, pour les pertes comme pour les gains.
  5. Précision des réponses gagnées : Σ justes / Σ jugées sur les paires utilisables, par concept jugeable ; « non exercé » si aucune n'est jugée.
  6. KI-coût : une paire valide l'est pour les deux états (valides, cohérents, mesurés). La « médiane de r » est rapportée deux fois : médiane des r et exp de la médiane des log r (elles diffèrent pour un nombre pair de paires) ; l'IC, le plancher et le test portent sur les log r, comme la décision 1. Wilcoxon exact : différences nulles écartées, rangs moyens, loi exacte conditionnelle aux rangs (dénombrement), p bilatérale = min(1, 2 · min des deux queues).
  7. (choix) Bayésien, convergence : les critères de R-hat et de taille effective s'appliquent aux paramètres rapportés par la section 6, μ pour M-cout, η et chaque λ_c pour M-gain ; les hyperparamètres sont résumés sans condition de convergence.
  8. (choix) Bayésien, vérification prédictive : p prédictive médiane, P(T_rep > T_obs) + ½ P(T_rep = T_obs). Sans elle, un minimum nul des deux côtés (cas courant pour des effectifs de réponses gagnées) donnerait p = 1 et marquerait M-gain inadéquat par construction.
  9. Bayésien, graines et paramètres fixés avant toute donnée : 1 000 tirages prédictifs régulièrement espacés, graine 20261111 ; appariement au hasard du plancher, graine 20261112 ; jeux synthétiques : graines 20261200 + k (M-cout), 20261300 + k (M-cout de Student), 20261400 + k (M-gain), 20261500 (cas analytique), k = 0 à 19 ; valeurs vraies μ = 0,10, τ_a = 0,10, τ_b = 0,05, σ = 0,10, ν = 4 ; η = 0,5, τ_v = 1,0, κ = 1/φ = 0,5 ; tailles réelles 5 graines × 8 cycles (M-cout), 35 concepts × 40 états (M-gain).
  10. Bayésien, validation 1 : l'alternative de Student, prédéclarée, est validée comme les deux autres modèles ; « l'erreur moyenne » est l'erreur absolue moyenne de la moyenne a posteriori, comparée à l'écart type a posteriori moyen.
  11. Bayésien : M-gain n'est pas ajusté s'il n'y a aucune réponse gagnée (« non exercé », comme KI-gain) ; B-coût et B-gain excluent les mêmes états que `g2_inference.py`, dont ils reprennent les fonctions.
  12. (choix, charte) Contrôle avant lancement : le code d'E2G2v2-I est `ff49188` sur tout ce que charge `G2Inference`. Depuis `ff49188`, les commits d'E4G2 ne touchent que `modules/audit`, `modules/mutation`, `modules/experiments-e4` et `config/mutations-e4g2.json`, qui ne sont ni des dépendances d'`experiments-e3` ni lus par le lanceur : ils sont exclus du point `code_gele` (clé `code_paths`). Critères : `docs/G2-criteres-inference.md`, marque « Gelés le », inchangés depuis `3e56565` (révision de D5-20).
- Épreuve : 29 cas pour `g2_inference.py`, 29 versions faussées toutes détectées (dont perte ignorée, état invalide compté, plancher inversé, bootstrap sans graine, mauvais seuil de N, et 11 sur le calcul du tas, voir les options de JVM ci-dessous) ; 16 cas courts pour `g2_bayes.py` (environ 30 s ; chaînes de 600 à 3 000 itérations), 20 versions faussées toutes détectées (dont R-hat non découpé ou non replié, taille effective sans autocorrélation, terme de la binomiale négative omis, translation de signe faux, seuil de catégorie, p prédictive sans demi-égalités, plancher sans valeur absolue, Student jamais déclenché, validation sans couverture, analyse sans validation complète ou sans verrou) ; 19 cas pour `g2_preflight.py`, 3 versions faussées détectées. Aucune sortie d'E2G2v2-I n'existe ni n'a été lue ; aucune JVM, aucune base H2 ouverte. Une version faussée (analyse faite sans validation complète) a fait tourner, avant correction du test, une analyse en longueur réelle sur une sortie construite, dans un dossier temporaire (environ 4 min, deux fois) ; le test lui donne désormais une entrée sans état valide.
- Limite : l'horodatage suppose que le lanceur vide sa sortie à chaque ligne. Le script le vérifie (16 lignes de contrôle, horodatage croissant, non constant) et refuse sinon.
- Impact sur la thèse : section de validation d'E2G2v2 (volet d'inférence) ; annexe méthodologique bayésienne réduite à B-coût et B-gain (D5-17) ; les noms de fichiers cités suivent cet écart.
- Validation avant usage de l'échantillonneur (section 4 des critères bayésiens), faite le 11/11/2026 de 17 h 47 à 17 h 57, sur données synthétiques seulement, avant tout pilote et toute sortie d'E2G2v2-I (décision de l'auteur dans la session « Solutions E3 » : « oui validation bayésienne en premier puis commiter ») ; `python -I scripts/g2_bayes.py valider`, commit `36ff0d6`, arbre propre, empreinte du script égale à celle du commit ; sortie `results/G2/E2G2v2-bayes-validation.json`. Réussie : validation 1, intervalle à 95 % couvrant la vraie valeur pour 19 jeux sur 20 (M-cout), 20 sur 20 (M-cout de Student) et 20 sur 20 (M-gain), erreur absolue moyenne 0,044, 0,047 et 0,149 pour des écarts types moyens de 0,068, 0,079 et 0,171, R-hat au plus 1,0006 ; validation 2, moyenne 0,10293 contre 0,10296 et écart type 0,05053 contre 0,05036 pour la loi exacte, soit 0,05 % et 0,33 % de l'écart type (tolérance 2 %).
- Options de JVM d'E2G2v2-I (complément du 11/11/2026, avant le pilote) :
  - Constat : le plan de lancement prévoyait `-Xmx6g` et `--ram-min 8`. Au repos, la machine n'a que 4,0 à 4,9 Gio libres sur 15,7 ; la garde de mémoire de la session principale arrête une campagne vers 1 Gio libre (volet c d'E4G2, arrêté à 0,96). Estimation du tas de `G2Inference`, sans JVM ni base H2, à partir du code et des tailles de fichiers (`G2Inference.main` garde jusqu'à la fin les ABox des 5 graines × 8 cycles et, pour les 120 états, les instances des 35 concepts en chaînes neuves) : ABox de 2014 extrapolées de celles de 2013 par inscription (2013B 4 684, 2013J 8 845, 2014B 7 804, 2014J 11 260 inscriptions, identiques pour S2-g10 à g14), 859 k assertions par graine ; environ 106 o par assertion, 152 o par réponse (64 o avec la déduplication des chaînes). Sans déduplication : réponses 2,0 Gio, régime 2,6 à 2,8 Gio, pic 2,9 à 3,8 Gio, `-Xmx` nécessaire 3,7 à 4,8 Gio ; avec `-XX:+UseStringDeduplication` : réponses 0,9 Gio, régime 1,5 à 1,6 Gio, pic 1,8 à 2,6 Gio, `-Xmx` 2,3 à 3,3 Gio. Le processus prend environ 0,3 à 0,5 Gio de plus que le tas. Limites : tailles d'objets de HotSpot (64 bits, pointeurs compressés) ; effectifs de 2014 extrapolés de 2013 (±15 %, la dérive de S2 touchant l'activité) ; cache d'individus d'OWLAPI supposé inopérant ; part du raisonneur HermiT pendant une mesure (0,3 à 1,0 Gio) peu sûre. Le lanceur n'écrit son JSON qu'à la fin : un manque de mémoire perdrait tout le run.
  - Décision : pilote avec `-Xmx3g -XX:+UseStringDeduplication -Xlog:gc:file=results/G2/E2G2v2-inference-pilote-gc.log:uptime,level,tags:filecount=0` (chemin relatif : les « : » d'un chemin Windows cassent la syntaxe de `-Xlog`) ; campagne avec les mêmes options (journal `results/G2/E2G2v2-inference-gc.log`), donc les mêmes pour C0, C2 et A/A. Aucune modification du code gelé.
  - Calcul du pic de la campagne, écrit avant le pilote (`g2_inference.py pilote --gc <journal GC>`, fonction `heap`) : régime du pilote = maximum des valeurs « après » des collectes complètes « Pause Full (System.gc()) » (le lanceur appelle `System.gc()` avant chaque exécution mesurée) ; transitoire = maximum des valeurs « avant » depuis la première collecte complète, moins le régime ; régime de la campagne = 0,15 + (régime du pilote − 0,15) × facteur, où le facteur est le rapport des octets d'ABox, de réponses et de vérités gardés par la campagne et par le pilote (tailles du pilote lues dans sa sortie, ABox de 2014 extrapolées par inscription ; 8,8 avec la déduplication aux tailles de 2013 de l'ancien pilote d'E2G2) ; pic de la campagne = régime + transitoire × (plus grande ABox de 2014 / plus grande du pilote, 1,27 aux mêmes tailles).
  - Règle d'entrée en campagne : mêmes options ; pic × 1,25 ≤ `-Xmx` (3 Gio) et mémoire libre au départ ≥ `-Xmx` + 0,5 + 1 Gio, soit 4,5 Gio (`g2_preflight.py E2G2v2-I --ram-min 4.5`). Sinon, on s'arrête avant la campagne et les chiffres du pilote sont soumis à l'auteur.
  - Décision de l'auteur (11/11/2026), question posée dans la session « Couche Knowledge CWM », boîte de fin de tour, rédigée en anglais : « For the E2G2v2-I pilot, use -Xmx3g with string deduplication and a GC log? » Boutons : « Oui, ces options » et « Plus tard ». Réponse : « Oui, ces options ».
  - Épreuve : 6 cas du calcul (`HeapTest` de `scripts/test_g2_inference.py`, plus la ligne de commande) ; 11 versions faussées détectées (régime pris sur toutes les collectes, transitoire depuis le début, marge 1,0, inégalité stricte, garde de mémoire oubliée, transitoire sans le rapport des ABox, unité K fausse, déduplication ignorée, base oubliée, ABox de 2014 non extrapolées, une seule graine).

## D5-47 — Volet c d'E4G2 : les trois mutants non détectés de la partie 1, classés après l'exécution (deux X21 neutres sous ablation sans V ; X5-2 masqué par la lacune des alarmes)
- Élément du chapitre : critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`), section 4 (« Champs neutres », valeur d'un indicateur de domaine, règle 25) et section 6 (K4-mutation) ; `config/mutations-e4g2.json` (« champsNeutres », opérateurs X5 et X21) ; `spec/mutations.md` (classement d'un mutant non détecté) ; C6-7 (Ū_v : part w_val de la validité différée dans l'utilité estimée) ; définition 6.7 (alarme de Page-Hinkley) et oubli γ_t ; D5-42 et P16 (alarmes jamais tracées).
- Constat : campagne du volet c sur le corpus, partie 1 (rangs 0 à 15 du plan `results/G2/E4G2-tirage-mutations.json` ; lanceur au commit `88199cc`, arbre propre ; sortie brute `results/G2/E4G2-mutations-partie1.json`, sha256 `860788a27a9b17ec7575cf20e3fecefcaee64fcc3dcd05822aa5c565c10b94ab`). Résultat : 1 329 mutants, 1 326 détectés ; 16 témoins acceptés sur 16. Le lanceur classe les trois non détectés « défaut de l'audit » ; K4-mutation est donc « non satisfait » sur la partie 1. La partie 2 (rangs 16 à 19) a été arrêtée par la garde de RAM et sera reprise.
  1. **Les deux X21 « politique » des ablations sans V.** `GovernancePolicy.validityShare` passe de 0.0 à 0.1 :
     - `E3G2-sansV_S0-M4-g0__X21-1` : mutant `f500a987d744ddc735da1abd2dd0c367c2cfb6215df3e115df53ff52b93276f0` ; original `runs-E3G2-sansV/S0-M4-g0.xmi.gz` (XMI décompressé `aac76c69c947715f5a05b68b4070bbcfd0173e0a417aef87a283674a12654fec`, conforme au plan) ;
     - `E3G2-sansV_S4-M4-g1__X21-1` : mutant `404e5723410e4cd8956bf7086ce5535ebd7a30f648b4d5fd28a305ba9f0d6ae7` ; original `runs-E3G2-sansV/S4-M4-g1.xmi.gz` (`29a27675af1a92543ecd3dc09ae61f94749621d56b659f17106a606cd0fd8450`, conforme au plan).

     La même variante (0.3 → 0.4) est détectée par J2-faible et J2-fort sur les 10 autres runs gouvernés tirés. Sans observation de validité, la valeur de w_val n'entre dans aucun calcul :
     - `Controller.java`, ligne 309 : `if (validityShare > 0 && nValidity.getOrDefault(s, 0.0) > 0)` ;
     - `rejoueur/gouvernance.py`, ligne 381 : `mean_uv = (1 - w_val) * mean_u + w_val * sum_val[s] / n_val[s]`, sous la condition `n_val[s] > 0` (ligne 380). `n_val` ne compte que les évaluations du cycle t − délai qui portent `deferredValidity` et `validityEvaluated` (lignes 368 et 369) ;
     - `AuditQuestions.java`, ligne 117 : J1 ne demande que la présence de `validityShare` (`need`), pas sa valeur ;
     - sans le lot V, le lanceur d'E3G2 écrit w_val = 0 (`E3Run.java`, ligne 388), d'où la valeur 0.0 des deux originaux.

     Vérification par lecture du référentiel, le 11/11/2026 (XMI décompressé lu en flux, empreintes conformes au plan) :
     - `S0-M4-g0` : 86 évaluations, sans aucun attribut `validityEvaluated`, `validityValid` ni `deferredValidity` ; 144 scores, avec `validityWeight` et `validityTotal` tous à 0 ; `validityShare` = 0.0 ;
     - `S4-M4-g1` : 91 évaluations, mêmes zéros ; 144 scores à 0 ; `validityShare` = 0.0 ;
     - témoin de la lecture, `runs-E3G2-M4/S0-M4-g1` (avec V) : 57 évaluations portent `validityEvaluated` > 0 ; 80 scores ont `validityWeight` et `validityTotal` non nuls ; `validityShare` = 0.3 ;
     - l'attribut `lots` (MM-11) n'est écrit dans aucun des trois : l'absence du lot V se lit sur l'absence d'observations.

     Sur ces deux runs, `n_val` est nul à chaque cycle pour chaque stratégie. `validityShare` n'entre dans aucun calcul de J1 à J3, J1 n'en lisant que la présence. Le champ est neutre par construction au sens de `spec/mutations.md`, mais la liste gelée des champs neutres ne le nommait pas.
  2. **X5-2.** `E3G2-AA_S0-M4-g3-r1__X5-2`, X5 « domaine-seuil » sous M4 : mutant `7c202582b5d10758ea4eb5124a70006cbebcecd94fb8dc06f00726bd47579df5` ; original `runs-E3G2-AA/S0-M4-g3-r1.xmi.gz` (`ee50977951da90d9cad3b570c4ac363f33106a85fbe3f23837d263579fcd8a7f`, conforme au plan). La proportion du concept Module (/326) passe de 1.0 à 1.5 au cycle 15. C'est la seule différence entre les deux fichiers.

     Examen du 11/11/2026, avec le rejoueur tel quel (`scripts/g2_e44_x5_alarmes.py` ; sortie `results/G2/E4G2-mutations-X5-2-alarmes.json`, sha256 `f6520b5f9f97436417d310fc796f1381851fc1f9e419cc8e65019c6e7b4828a2`). Paramètres du capteur : ζ = 0,01, Λ = 0,08, période 4, durée de dérive 2, γ nominal 0,9, γ de dérive 0,6 ; aucune révision.
     - Statistique de Page-Hinkley de la série : 0 à tous les cycles testés dans l'original ; 0,4445 au cycle 15 dans le mutant (y = 0,5), au-dessus de Λ.
     - Alarmes rejouées : identiques, sauf au cycle 15, où elles passent de {/322} à {/322, /326}.
     - γ_t, stratégies, position et règle rejoués : identiques à tous les cycles. Au cycle 15 : /310, /312, /314, position 3 → 3, règle hold.
     - Échecs faibles et forts : identiques à chaque cycle ; aucun ajout de J2.

     Trois facteurs masquent l'effet de l'alarme ajoutée :
     - le cycle 15 est déjà en échec fort (`G-alarmes`) dans l'original, car les alarmes ne sont jamais tracées (D5-42, P16 : enregistrées {}, rejouées {/322}), et la détection compte les échecs par cycle et par code ;
     - γ_t vaut déjà 0,6 aux cycles 15 et 16, abaissé par l'alarme /322 du cycle 15 ;
     - le cycle 16 est le dernier du run : la remise à zéro du test au cycle 16 n'atteint aucun cycle suivant.

     Deux témoins positifs, des X5 « domaine-seuil » détectés, relèvent du cas (c) :
     - `E3G2-AA_S0-M4-g3-r1__X5-5` (même référentiel ; Decrocheur, /328, de 0,0126 à 0,5126 au cycle 13) : statistique 0,4247 ; le cycle 13 n'avait pas d'alarme dans l'original ; γ_t rejoué de 0,6 au cycle 14, contre 0,9 enregistré ; sélection changée aux cycles 14 à 16 ; 4 échecs faibles et 26 forts ajoutés ;
     - `E3G2-M4_S0-M4-g2__X5-2` (autre M4 ; Module, /326, de 1.0 à 1.5 au cycle 5) : alarmes aux cycles 6 (statistique 0,2400) et 9 (0,3233), sans alarme dans l'original ; γ_t de 0,6 aux cycles 6, 7, 9 et 10, contre 0,9 enregistré ; sélection changée aux cycles 7 à 14 ; 11 échecs faibles et 90 forts ajoutés.

     Une alarme rejouée change : la règle de la section 4 (« tant qu'aucune alarme rejouée ne change ») ne s'applique pas telle qu'elle est écrite.
- Correction appliquée, après l'exécution : la règle 25 n'admet un reclassement a posteriori que par un écart.
  1. **X21.** Liste des champs neutres. Ancien texte (`config/mutations-e4g2.json`, « champsNeutres », sha256 `6d311b3c1f262bea5e476c12bf0f866c681ad639c0c2cf32c02841851c1fd899`, après D5-45) : « ModelElement.name de tout objet autre que LearningStrategy et MLModel (aucun nom n'est lu, C6-6), y compris Indicator et ChangeRequest ; EvaluationCriterion.definition ; MLModel.qualityMeasure ; MLModel.reasoningType ; Provenance.timestamp ; TaggedValue reinjection:justification ; TaggedValue reinjection:reparation (copie textuelle de repairedAssertions) ; ChangeRequest.changeDescription ; ChangeRequest.changeReason ; sous M3 : coverage, EvaluationCriterion.weight, admissibilityThreshold, valeur d'un indicateur de domaine (X5 « domaine-seuil » : aucune alarme en mode statistique, D5-45) ; valeur d'un indicateur de domaine, faute de statistique de Page-Hinkley enregistrée (à vérifier avant le gel) ». Nouveau texte, par le présent écart et après l'exécution : le même, plus « GovernancePolicy.validityShare (w_val) sur un run sans aucune observation de validité (aucune StrategyEvaluation avec validityEvaluated et deferredValidity) : w_val n'entre dans Ū_v qu'avec des observations (C6-7 ; Controller.java:309, rejoueur/gouvernance.py:381) et J1 n'en lit que la présence (AuditQuestions.java:117), D5-47 ». Les deux mutants sont classés « neutre par construction, classé après l'exécution (D5-47) ».
  2. **X5-2.** Classes de `spec/mutations.md`, « Classement d'un mutant non détecté ». Ancien texte : « **Neutre par construction** : la valeur mutée n'entre dans aucun calcul de J1–J3. Exemples : un champ purement descriptif, une valeur remplacée par elle-même, une évaluation d'un cycle postérieur au dernier rejoué. La liste des champs neutres est fixée avant exécution, et les sites neutres sont exclus du tirage. **Sous la tolérance** : modification plus petite que la tolérance de J2-fort. On l'évite par le choix de δ (au moins 100 fois la tolérance). **Défaut de l'audit** : tout autre cas. Il est rapporté tel quel et examiné, et il appelle un écart D4-n. **Pas de reclassement a posteriori en « neutre ».** » Nouveau texte, par le présent écart : le même, avec une classe de plus avant « Défaut de l'audit » : « **Masqué par la lacune des alarmes (D5-42, P16)** : une alarme rejouée change, mais aucune grandeur rejouée ni aucun échec de J2 ne change, parce que les alarmes ne sont pas tracées. Ni neutre ni détecté. Exclu de K4-mutation comme les neutres et nommé à part ; le classement brut est publié à côté. Par D5-47, cette classe ne compte que X5-2 ; tout autre cas demande un écart. » X5-2 est classé « masqué par la lacune des alarmes (D5-42, P16) ».
  3. Ne sont modifiés ni la configuration (empreinte inchangée, `6d311b3c…`), ni les critères gelés, ni `spec/mutations.md`, ni la sortie brute de la partie 1. Le lanceur, `G2E44Mutants`, `Mutators` et le rejoueur ne changent pas entre les deux parties ; le lanceur garde son classement brut, « défaut de l'audit ».
  4. Classement côte à côte : `scripts/g2_e44_ecarts.py` lit la synthèse brute du lanceur sans la modifier. Il repère les trois mutants par identifiant et par empreinte, et refuse, sans rien écrire, si l'un manque parmi les non détectés, si une empreinte diffère, si la synthèse est déjà reclassée ou si ses comptes et son verdict ne se recalculent pas. Il écrit `results/G2/E4G2-mutations-apres-ecarts.json` et `.csv` : K4-mutation brut et K4-mutation après écart, avec les deux neutres après coup et le mutant masqué nommés à part. Épreuve : `scripts/test_g2_e44_ecarts.py`, 8 tests, dont des synthèses faussées et 10 versions faussées du script, toutes repérées. Essai sur la partie 1 (sortie hors du dépôt) :
     - brut : « non satisfait », 1 326 détectés sur 1 329 ;
     - après écart : « satisfait », 1 326 détectés sur 1 326 comptés, avec 2 neutres après coup, 1 masqué et aucun défaut de l'audit ;
     - témoins acceptés : 16 sur 16.
  5. Portée : l'écart ne vise que ces trois mutants. Les rangs 16 à 19 (E2G2v2, M0, sans gouvernance) ne reçoivent ni X5 ni X21, opérateurs réservés aux runs gouvernés. Tout autre mutant non détecté reste « défaut de l'audit ».
- Impact sur la thèse : validation d'E4G2, K4-mutation.
  - Les deux classements sont publiés côte à côte : brut (lanceur) et après écart. La décision a été prise après l'exécution, par le présent écart (règle 25), et nomme les trois mutants.
  - Sur la partie 1 : 1 326 détectés sur 1 329 en brut ; 1 326 sur 1 326 comptés après écart. Le verdict sur les 20 référentiels viendra de la synthèse après la reprise.
  - Limites à dire (règle 27) :
    - sur les ablations sans V, X21 « politique » n'éprouve que la présence du champ ; la sensibilité de l'audit à w_val n'est établie que sur les runs avec V, où la variante est détectée 10 fois sur 10 ;
    - X5-2 montre une limite de l'audit liée à D5-42 : une alarme ajoutée sur un cycle déjà en alarme, quand γ_t est déjà abaissé et que le run s'achève, n'est vue par aucun échec de J2. Un tel mutant n'est pas détecté, et il n'est pas non plus déclaré neutre.
- Décisions de l'auteur (11/11/2026, session « Couche Knowledge CWM », outil de question) :
  1. En-tête « X21 sans V ».
     - Question : « Deux mutants X21 ne sont pas détectés : validityShare passe de 0,0 à 0,1 sur les deux ablations sans V. Sans le lot V, aucune validité n'est observée, et le code n'utilise alors pas cette valeur (Controller.java ligne 309, rejoueur ligne 381). Ce champ ne figurait pas dans la liste gelée des champs neutres. Comment les classer ? »
     - Réponse : « Écart, neutres après coup (Recommended) ».
     - Texte de l'option : « Écart D5-47 : neutres par construction, classés après l'exécution comme la règle 25 le permet, avec l'ancien et le nouveau texte. Le verdict les nomme à part, et la configuration n'est pas modifiée. »
  2. En-tête « X5-2 ».
     - Question : « Volet c d'E4G2, troisième mutant non détecté : X5-2, sous M4, où la proportion de Module passe de 1,0 à 1,5 au cycle 15. L'examen montre que l'alarme rejouée change, de {/322} à {/322, /326}. Mais aucune décision, aucun γ ni aucune grandeur enregistrée ne change. De plus, ce cycle est déjà en échec fort dans l'original, car les alarmes ne sont pas tracées (D5-42, P16). La règle gelée (« neutre tant qu'aucune alarme rejouée ne change ») ne s'applique donc pas à la lettre. Comment le classer ? »
     - Réponse : « Écart, masqué par la lacune (Recommended) ».
     - Texte de l'option : « Dans D5-47 : « masqué par la lacune des alarmes (D5-42, P16) », ni neutre ni détecté. Il est exclu de K4-mutation comme les neutres et nommé à part ; le classement brut est publié à côté. »
     - Options non retenues : « Échec, trace insuffisante » (« Il compte comme un échec, classé « trace insuffisante » plutôt que « défaut de l'audit ». K4-mutation échoue, et H4 est « non confirmée ». ») ; « Garder défaut de l'audit » (« Classement brut du lanceur, sans écart. K4-mutation échoue, et H4 est « non confirmée » par la clause 1. »).
  3. En-tête « Commit avant ».
     - Question : « Avant la reprise des rangs 16 à 19, l'arbre de g2-e4-audit doit être propre. Sinon, la reprise est enregistrée « arbre modifié », alors que la partie 1 tournait sur un arbre propre. Solutions E4 propose un commit sur g2-e4-audit avec D5-47, le script et la sortie de l'examen de X5-2, et un script qui publie côte à côte le classement brut et le classement après écart. Le lanceur, le rejoueur et la configuration ne changent pas. Faut-il commiter ? »
     - Réponse : « Oui, commiter (Recommended) ».

## D5-48 — Pilote d'E2G2v2-I : lignes « contrôle » du journal non reconnues (accent écrit en cp1252), lecture corrigée après le pilote
- Élément du chapitre : volet E2G2-I replanifié sur E2G2v2 (D5-20) ; `docs/G2-criteres-inference.md` (section 1, « Répétitions ») ; lecture 1 de D5-46 (temps des contrôles du pilote, lu dans le journal horodaté : écart entre la première et la dernière des 16 lignes « [E2G2-I] contrôle », × 16/15 ; sans journal utilisable, N n'est fixé que si T(10) dépasse déjà 8 h sans les contrôles, sinon il est « non déterminé »).
- Constat : pilote lancé le 11/11/2026 de 20 h 04 min 44 s à 20 h 06 min 40 s, code 0, commit `a670eda`, arbre propre, contrôle avant lancement VERT (`results/G2/E2G2v2-I-preflight-pilote.json`), options de JVM de D5-46. `scripts/g2_inference.py pilote` (commit `85e640b`) n'a reconnu aucune ligne « contrôle » : statut « non déterminé : temps des contrôles non mesuré », « 0 lignes « contrôle » au lieu de 16 ». Cause : sous Windows, `G2Inference` écrit sa sortie dans le jeu de caractères du système (cp1252) ; `g2_inference.py horodater` la lit en UTF-8 avec remplacement (`errors="replace"`), si bien que le « ô » devient U+FFFD (octets EF BF BD) : le journal porte « [E2G2-I] contr\ufffdle ». Les 16 lignes sont présentes, dans l'ordre, avec leurs horodatages ; seul l'accent est perdu. Les tests de 85e640b écrivaient leurs journaux en UTF-8 et ne pouvaient pas voir ce cas. Les autres grandeurs de la première lecture : 8 états mesurés par condition, t̄_C0 = 1 928,2 ms, t̄_C2 = 2 143,0 ms, T(10) = 0,76 h et T(5) = 0,41 h sans les contrôles ; mémoire : pic de la campagne 1,85 Gio, 2,31 Gio avec la marge, pour 3 Gio, entrée permise si 4,5 Gio sont libres au départ.
- Correction appliquée, après le pilote :
  1. `scripts/g2_inference.py` : la ligne « contrôle » est reconnue sous ses deux graphies, « [E2G2-I] contrôle » et « [E2G2-I] contr\ufffdle », et seulement elles (`CONTROL_MARKS`). Ancien texte : `if text.startswith(CONTROL_MARK):`, avec `CONTROL_MARK = "[E2G2-I] contrôle "`. Nouveau texte : `if text.startswith(CONTROL_MARKS):`, avec `CONTROL_MARKS = (CONTROL_MARK, "[E2G2-I] contr\ufffdle ")`. La formule, la règle de N, le calcul de la mémoire et `horodater` ne changent pas.
  2. `scripts/test_g2_inference.py` : un cas de plus (30 au lieu de 29), `test_journal_with_replaced_accent`. Il reconnaît le journal à l'accent remplacé et rend N = 10, refuse une autre graphie (« contrxle ») et vérifie le flux réel : octets cp1252 décodés en UTF-8 avec remplacement. Trois versions faussées de la correction le font échouer : sans la graphie remplacée, toute lettre acceptée, marque d'origine seule dans la boucle.
  3. Aucun nouveau pilote : l'analyse est refaite sur le même journal, le même journal GC et la même sortie du pilote, après le commit de la correction. La première lecture est gardée telle quelle (`results/G2/E2G2v2-inference-pilote-analyse-premiere-lecture.json`).
  4. La campagne garde les options de JVM de D5-46 ; son journal n'est pas lu pour les contrôles (l'analyse de la campagne lit `results/G2/E2G2v2-inference.json`).
- Impact sur la thèse : section de validation d'E2G2v2 (volet d'inférence), répétitions : N vient de la lecture corrigée ; la première lecture et la correction sont rapportées. La correction ne touche qu'à la reconnaissance d'une ligne, non aux temps mesurés ni à la règle de N.
- Décision de l'auteur (11/11/2026, session « Couche Knowledge CWM », outil de question, en-tête « N du pilote ») :
  - Question : « Pilote d'E2G2v2-I fait en 1 min 56 s ; mémoire suffisante : pic de campagne 1,85 Gio, soit 2,31 avec la marge, pour 3 Gio. Mais N n'est pas déterminé : g2_inference.py ne reconnaît aucune des 16 lignes « contrôle », parce que la JVM écrit le « ô » en cp1252 et que le journal le garde comme caractère de remplacement. Les horodatages sont intacts. Sans les contrôles, T(10) vaut 0,76 h, pour une limite de 8 h. Comment fixer N ? »
  - Réponse : « Corriger la lecture (Recommended) ».
  - Texte de l'option : « Écart D5-48 : g2_inference.py reconnaît la ligne « contrôle » même quand l'accent est remplacé, avec un test. L'analyse du pilote est refaite sur le même journal, sans nouveau pilote. N sort du script. »
  - Option non retenue : « Refaire le pilote en UTF-8 » (« Écart D5-48 : on ajoute -Dstdout.encoding=UTF-8 aux options de JVM du pilote et de la campagne, puis on relance le pilote, environ 2 min. Le script ne change pas, et les temps du premier pilote sont remplacés. »).

## D5-49 — E4.6 d'E4G2 : signaux de QA6 et QA9 écrits par le lanceur d'après les définitions 6.4 et 6.13 ; base sans lot Q pour X9
- Élément du chapitre : critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`) :
  - section 2, liste d'E4.6 : QA5, QA6 et QA9 ;
  - section 4 : « un opérateur sans site dans tout l'échantillon est appliqué aux référentiels d'E4.6 » ;
  - section 5 : « des référentiels construits l'exercent, sur le générateur d'E3.1 et d'E4.1, avec la graine 20261109 » ;
  - section 6 : K4-exercice.

  Autres éléments : la conception (`docs/G2-E41-E46.md`, section 6), écrite avant le gel mais hors du texte gelé ; les définitions 6.4 (signaux de révision) et 6.13 (conflit chronique), dans `spec/gouvernance-spec.md`, sections 2 et 8 ; le métamodèle `models/g2/Reinjection.ecore`, où `RevisionSignal` et `ArbitrationSignal` sont contenus par `GovernanceDecision`.
- Constat (11/11/2026, avant toute exécution d'E4.6, par lecture du code et des métamodèles) :
  1. **Aucun run n'émet de signal.** `G2ConstructedRun`, comme `E3Run`, n'écrit ni `RevisionSignal` ni `ArbitrationSignal`. Le module de gouvernance contient `RevisionSignals.compute` (définition 6.4) et `ConflictAnalysis.chronic` (définition 6.13), mais aucun lanceur ne s'en sert pour écrire un signal. Pour exercer QA6 et QA9 sur un référentiel construit, il faut donc écrire les signaux hors du run.
  2. **Le texte gelé ne dit pas comment.** La conception parle d'un signal « écrit à la main » et place QA6 sur `G-rev`, un run M0. Sans décision de gouvernance, ce run ne peut pas porter de signal.
  3. **Le signal écrit à la main en E4.1 ne suit pas les définitions** (`G2E41Validation.addSignals`) :
     - l'axiome est le premier de la justification du premier `domainConflict` ;
     - les stratégies sont s1a et s1b, les deux premières du catalogue. Ce ne sont pas celles dont les rejets contiennent l'axiome, et elles ne sont pas indépendantes (même algorithme, s1) ;
     - l'arbitrage porte sur les deux premiers objets acquis, qui ne sont pas en conflit.

     QA6 et QA9 ne contrôlent que la présence des éléments du chemin ; QA6 contrôle en plus que l'axiome est dans la justification des preuves. Un signal arbitraire rend donc ces questions complètes.
  4. **X9.** Sous le lot Q, chaque décision désigne une politique de famille, jamais la politique de la chaîne. Tous les runs du corpus ont le lot Q, d'où l'absence de site de X9 dans les 20 référentiels mutés du volet c. Un référentiel d'E4.6 avec le lot Q n'en aurait pas non plus. E4.1 avait donné un site à X9 sur `G-sansQ` (lot R sans lot Q, D5-25).
- Correction appliquée, avant l'exécution. Ne changent ni le générateur, ni l'auditeur, ni le rejoueur, ni `Mutators`, ni la configuration. Code : `modules/experiments-e4/.../G2E46Exercise.java` ; lanceur et jugement : `scripts/g2_e46_exercice.py` ; épreuve : `scripts/test_g2_e46_exercice.py`, 6 tests, 26 scénarios et 16 versions faussées du script, toutes repérées.
  1. **Référentiels d'E4.6**, graine 20261109, générateur tel quel :
     - `E46-M4` : M4, dix lots, alarmes tracées comme indicateurs `drift` (MM-4), ce qui exerce QA5 ;
     - `E46-sansQ` : M4, lots C, O, B, G, V, R, A, D et M, comme `G-sansQ` d'E4.1.
  2. **Signaux écrits par le lanceur après le run.** Ils sont tirés des décisions enregistrées du référentiel par les implémentations du module de gouvernance. Chacun est porté par la décision de gouvernance du cycle où il apparaît, avec une demande de changement « proposed ».
     - **Signal de révision** (définition 6.4, `RevisionSignals.compute`). Les rejets sont les décisions `domainConflict` ou `dataConflict` ((V1e), (V2)) des cycles t − W + 1 à t, avec W = `GovernancePolicy.signalWindow`. On retient les axiomes de O^e présents dans leur justification. La stratégie d'un rejet est la productrice de l'objet, lue dans sa provenance ; l'algorithme est `LearningStrategy.base` ; le fond est `StrategyExecution.background`, jusqu'au cycle t. Un signal par axiome, au premier cycle où J_W(α) contient un couple indépendant : `axiom` = α ; `strategies` = J_W(α) ; `evidence` = les rejets de la fenêtre dont la justification contient α.
     - **Signal d'arbitrage** (définition 6.13 avec D3-16, `ConflictAnalysis.chronic`). Un conflit acquis est une décision `acquiredConflict` de k′ dont la justification contient le contenu d'un objet k confirmé. t0 est le premier cycle du couple ; w est la `window` de la politique désignée par la dernière décision de k′. Un cycle est observant quand une stratégie du même algorithme que la productrice de k′ y est exécutée. Un signal par couple, au premier cycle où le conflit est chronique : `confirmed` = k ; `challenger` = k′ ; `strategies` = les productrices ; `openedAt` = t0. Le soutien des deux côtés (proposition 6.9) est relevé, à titre descriptif.
     - **Aucun autre signal.** Une question sans signal reste « non exercée » sur E4.6, et K4-exercice échoue : il n'y a aucun repli sur un signal arbitraire.
  3. **X9** (section 4) est appliqué aux deux référentiels d'E4.6 :
     - au plus 5 sites, avec la graine de site 20261109 + rang ;
     - un témoin X0 par référentiel muté, avec la graine 20261109 + 100 + rang ;
     - détection comme au volet c ; un mutant non détecté est classé « défaut de l'audit ».

     Ces mutants sont rapportés comme un complément de K4-mutation, à part ; les sorties du volet c ne changent pas.
  4. **Verdict attendu** sur chaque référentiel d'E4.6 : J1, J2-faible, J2-fort et J3 « ok », comme les bases justifiables d'E4.1. K4-exercice est « satisfait » si les deux référentiels sont conformes et si QA5, QA6 et QA9 y sont chacune posées au moins une fois et complètes. Il est « incomplet » sur une erreur du lanceur.
- Impact sur la thèse : validation d'E4G2, K4-exercice. Le critère s'énonce avec ce qui le porte : « QA6 et QA9 sont exercées sur des signaux écrits après le run d'après les définitions 6.4 et 6.13 ; aucun run n'émet de signal ». Limites à dire (règle 27) :
  - un tel signal établit que le chemin de QA6 ou de QA9 se parcourt sur un référentiel de la génération 2, et que le signal est celui que la définition donne sur les décisions tracées ;
  - il n'établit pas que le contrôleur émettrait ce signal, ni que l'expert y répondrait. La demande reste « proposed », sans `OntologyRevision` : la branche de QA6 qui lit la révision (MM-7) n'est pas exercée par E4.6. Sur le corpus, les 45 révisions relèvent de QA15.
- Décisions de l'auteur (11/11/2026, session « Couche Knowledge CWM », outil de question) :
  1. En-tête « Signaux ».
     - Question : « E4.6 d'E4G2, écart D5-49 : aucun run n'émet de signal de révision ni d'arbitrage, et le texte gelé ne dit pas comment exercer QA6 et QA9. Que faire pour ces signaux ? »
     - Réponse : « A : d'après 6.4 et 6.13 (Recommended) ».
     - Texte de l'option : « Le lanceur écrit les signaux après le run, tirés des décisions du référentiel par RevisionSignals.compute et ConflictAnalysis.chronic. Sans signal, la question reste non exercée et K4-exercice échoue ; aucun repli. »
     - Options non retenues : « B : écrits à la main » (« Choix fixes comme en E4.1 : le chemin de QA6 et QA9 est parcouru, mais le contenu du signal est arbitraire et ne suit pas les définitions. ») ; « C : aucun signal » (« QA6 et QA9 restent non exercées ; K4-exercice n'est pas satisfait et E4G2 est au mieux « partiellement confirmée ». »).
  2. En-tête « X9 ».
     - Question : « E4.6, X9 : sous le lot Q, aucune décision ne désigne une politique de la chaîne, d'où l'absence de site de X9 dans le volet c. Ajouter une base sans lot Q aux référentiels d'E4.6 ? »
     - Réponse : « i : base E46-sansQ (Recommended) ».
     - Texte de l'option : « Deux référentiels construits, E46-M4 et E46-sansQ (comme G-sansQ d'E4.1) ; X9 y trouve des sites, rapportés en complément de K4-mutation. »
     - Option non retenue : « ii : sans cette base » (« Seul E46-M4 ; X9 est rapporté « sans site », ni succès ni échec. »).
  3. En-tête « Commit ».
     - Question : « E4.6 : commiter le lanceur, ses tests et D5-49 sur la branche g2-e4-audit avant le lancement, pour tourner sur un arbre propre comme le volet c ? »
     - Réponse : « Oui, commiter avant (Recommended) ».
     - Texte de l'option : « Commit sur g2-e4-audit après la compilation et les tests, puis lancement ; la sortie porte un arbre propre. »
     - Option non retenue : « Lancer sans commit » (« Lancement sur les fichiers non suivis ; la sortie portera gitWorkingTreeModified = true. »).

## D5-50 — Audit du corpus d'E4G2 : lectures que le texte gelé ne fixe pas (attribution de J1, J2 par décision, classes, relecture H2, empreintes de référence, battements)
- Élément du chapitre :
  - critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`) : section 1 (corpus, périmètre, volet strict), section 2 (strates), section 6 (K4-rejeu, K4-fidélité-forte, K4-audit), section 7 (classes d'échec), précisions P15, P16, P17 et P20 ;
  - `spec/audit-spec.md`, sections 3 à 6, dont J1b : « Toute autre violation fait échouer J1 pour toutes les décisions du référentiel » ;
  - `rejoueur/rejouer.py` : J2-faible et J2-fort par décision de gouvernance.
- Constat (12/11/2026, en préparant le lanceur, sans JVM ni lecture du corpus) : le texte gelé fixe les critères, mais pas six points dont dépendent les comptes.
  1. **Attribution d'un échec de J1 à une décision.** `spec/audit-spec.md` place les invariants des chapitres 5 et 6 au niveau du référentiel (J1b), alors que P15 compte l'échec de `rouvertureMotivee` « dans sa strate (`reopened`) », donc décision par décision. Rien ne dit comment attribuer les autres invariants de `spec/audit-g2.ocl` :
     - `serieDesignee`, sur un `Indicator` ;
     - `lotsCoherents`, sur la politique ;
     - `executionsTracees`, sur une configuration ;
     - `fondAnterieur`, sur une exécution ;
     - les ajouts standard et les ensembles fermés de P6.

     L'auditeur ne désigne l'objet en échec que par son nom.
  2. **J2 par décision.** `rejoueur/rejouer.py` agrège les échecs par code. Juger par strate demande le rejeu ligne à ligne. Il faut aussi une règle pour les décisions que le rejeu attend et que le référentiel n'a pas (`R-decision-manquante`) : elles n'ont pas de strate.
  3. **Classes d'échec (section 7).** Le texte définit les classes, mais pas comment rattacher un code d'échec à l'une d'elles, sauf pour P15, P16 et J3a. P17 n'a pas de code propre : le rejoueur le relève comme `R-statut`, code générique.
  4. **Relecture de la base H2 (`dataConflict`).** La section 1 l'admet, comptée à part, pour une justification qui ne contient pas ses assertions ; P20 dit que celles des campagnes les contiennent. Le lanceur ne sait relire la base H2 d'aucun run.
  5. **Empreintes de référence.** Le texte demande la « liste et [l']empreinte SHA-256 de chaque référentiel relevées avant l'audit », sans nommer la source de l'empreinte de référence.
  6. **Battements (QA10).** C'est une strate d'objets (374 dans le verdict), non de décisions. L'auditeur gelé ne pose pas QA10 dans J1 : seul E4.1 l'a posée, sur un objet quelconque. La cascade (C5-7) et la remise en cohérence (C5-10) n'ont pas de marque propre (section 2).
- Correction appliquée, avant l'exécution. Ne changent ni l'auditeur, ni le rejoueur, ni le générateur, ni `Mutators`, ni la configuration. Fichiers : `modules/experiments-e4/.../G2E4CorpusAudit.java` (J1 et J3 par décision), `scripts/g2_e4_audit.py` (liste, lots, J2, jugement) et son épreuve `scripts/test_g2_e4_audit.py` (9 tests, 31 scénarios, 27 versions faussées du script toutes repérées, dont au moins deux par critère).
  1. **Attribution de J1.**
     - Un invariant de contexte `ReinjectionDecision` (`rouvertureMotivee`, `vainqueurDesigne`, `reparationCoherente`, `invalidationTracee`, `politiqueDeLaFamille`), ou un attribut toujours écrit qui manque, vise la décision en échec.
     - `serieDesignee` vise la ou les décisions de gouvernance qui contiennent un indicateur de ce nom.
     - Toute autre violation vise toutes les décisions du référentiel (J1b) : invariants des chapitres 5 et 6, `lotsCoherents`, `executionsTracees`, `fondAnterieur`, ajouts standard, P6.
     - Une réponse incomplète vise la décision qui la porte.
     - Si plusieurs décisions portent le même nom, l'échec les vise toutes, et le nombre de noms en double est rapporté.
  2. **J2 par décision.** Le rejoueur est appelé tel quel, ligne à ligne (`reinjection.replay`, `gouvernance.replay`), à raison d'un référentiel par processus.
     - Une décision de réinjection échoue en J2 si sa ligne porte un code d'échec ; quand une décision a plusieurs lignes, leurs codes sont réunis.
     - Une décision attendue par le rejeu et absente du référentiel compte comme un échec, dans la strate « décision manquante ».
     - Gouvernance : J2-faible échoue sur un code faible, J2-fort sur un code faible ou fort, comme dans `rejouer.py`.
     - La jointure entre auditeur et rejoueur se fait par le fragment d'URI pour la réinjection et par le cycle pour la gouvernance.
  3. **Classes.** Une classe n'est automatique que là où une règle gelée la fixe :
     - une réouverture en échec de `rouvertureMotivee` est une « trace insuffisante (P15) » ;
     - une décision de gouvernance en échec en J2-fort seulement, sur le seul code `G-alarmes`, est une « trace insuffisante en J2-fort (P16) » ;
     - un J3a en échec, les deux oracles concluant, est une « justification fausse ».

     Tout autre échec est « à examiner » et sera classé après analyse, P17 compris. Quelle que soit sa classe, il reste un échec.
  4. **Relecture H2.** Elle n'est pas faite. Une décision `dataConflict` sans assertion dans sa justification est comptée « relecture requise », décision par décision. Elle n'est ni un succès ni un échec, mais elle rend K4-audit « incomplet », et la suite sera décidée s'il y en a. Le compte attendu est 0 (P20).
  5. **Empreintes.** L'empreinte de référence est celle que la campagne a enregistrée au moment du run : `metadata.configuration.referentielSha256` de `results/G2/<campagne>/<condition>/<run>.json`. Elle est égale à l'empreinte du XMI décompressé, ce qui a été vérifié sur les 20 référentiels du volet c.
     - La liste (`results/G2/E4G2-audit-liste.json`) est écrite avant l'audit, sur l'arbre commité.
     - L'empreinte est vérifiée avant l'audit de chaque référentiel, après chaque lot, puis à la fin sur toute la sélection.
     - Ce JSON ne sert qu'à la règle 21 : aucune décision ne le lit.
  6. **Battements.** Leur nombre est rapporté d'après le décompte des strates (T8), sans poser QA10, que J1 ne pose pas. La cascade et la remise en cohérence restent dans la strate de leur motif.

  Règle d'exploitation, fixée par la session principale comme au volet c : une empreinte différente, une erreur d'outil ou une jointure ratée arrête la partie. Le référentiel en cause n'a pas de `.done`, et son diagnostic est écrit dans `<id>.erreur.json`. Aucune reprise ne se fait sans décision.
- Impact sur la thèse : validation d'E4G2, critères K4-rejeu, K4-fidélité-forte et K4-audit.
  - Les comptes par strate suivent le point 1.
  - Les classes sont descriptives : seuls P15, P16 et J3a sont classés d'avance.
  - QA10 n'est pas éprouvée sur le corpus (K4-couverture).
- Décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  1. En-tête « J1 ».
     - Question : « Audit du corpus d'E4G2, écart D5-50 : le texte gelé ne dit pas à quelle décision attribuer un échec de J1. Quelle règle ? »
     - Réponse : « A : à l'objet en échec (Recommended) ».
     - Texte de l'option : « Un invariant de décision (réouverture motivée, vainqueur désigné, réparation…) vise sa décision ; une série désignée vise la décision de gouvernance qui la contient ; toute autre violation vise tout le référentiel. Suit P15, qui compte par strate. »
     - Option non retenue : « B : tout le référentiel » (« Lecture littérale de J1b : toute violation fait échouer toutes les décisions du référentiel. Contredit le comptage « dans sa strate » de P15. »).
  2. En-tête « Relecture H2 ».
     - Question : « Audit du corpus, D5-50 : un dataConflict dont la justification ne porte pas ses assertions demanderait de relire la base H2 du run, ce que le lanceur ne sait pas faire (attendu : aucun cas, P20). Que faire ? »
     - Réponse : « A : pas de relecture (Recommended) ».
     - Texte de l'option : « Chaque cas est compté « relecture requise », ni succès ni échec, et rend K4-audit « incomplet » ; la suite est décidée ensuite s'il y en a. »
     - Option non retenue : « B : écrire la relecture » (« Avant l'audit : retrouver et régénérer les données de chaque run, ce qui demande un autre écart et retarde le créneau. »).
  3. En-tête « QA10 ».
     - Question : « Audit du corpus, D5-50 : l'auditeur gelé ne pose pas QA10 (battements, 374 objets dans le verdict). Que faire ? »
     - Réponse : « A : non posée (Recommended) ».
     - Texte de l'option : « Le nombre de battements est rapporté, sans QA10 ; QA10 n'est pas éprouvée sur le corpus (K4-couverture). »
     - Option non retenue : « B : posée, descriptive » (« QA10 posée sur les objets en battement (déf. 6.14), hors de K4-audit ; du code de plus avant le créneau. »).
  4. En-tête « Commit ».
     - Question : « Audit du corpus : commiter le lanceur, ses tests et D5-50 sur g2-e4-audit avant de lancer, pour tourner sur un arbre propre ? »
     - Réponse : « Oui, commiter avant (Recommended) ».
     - Texte de l'option : « Commit après la compilation et les tests, puis liste et audit sur l'arbre commité ; rien n'est poussé. »
     - Option non retenue : « Lancer sans commit » (« Les sorties porteront un arbre modifié. »).

## D5-51 — Classement des échecs de l'audit du corpus d'E4G2 : lectures que la section 7 ne fixe pas (classes des causes établies, défaut de l'audit étendu, relecture ciblée des rivaux)
- Élément du chapitre :
  - critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`) : section 7 (classes d'échec) ; section 3, chemins de QA1 (« QA1 lit aussi … M_t (MM-9, MM-10, C6-2) »), de QA13 et de QA14 ; précisions P9, P15, P16 et P17 ;
  - D2-11 (une décision par objet et par cycle), D5-25, D5-32, D5-50 (points 1 et 3) ;
  - `spec/corrections-g2.md` : section 2 (lots de C5-12 et C6-2) ; C5-10 ; C5-12 et l'algorithme 1 (un seul arbitrage, à l'étape 2, pour un candidat nouveau, suivi d'un nouveau test) ;
  - `spec/audit-g2.ocl` : invariants `reparationCoherente`, `invalidationTracee` et `rouvertureMotivee`.
- Constat (12/11/2026, après l'audit, commit `a4fa78b`) : 1 419 échecs dans le périmètre du verdict, dont 218 classés d'avance (P15 22, P16 196) et 1 201 « à examiner ». Ils ont été analysés à partir des sorties de l'audit, de ses détails par référentiel (`<travail>/<id>.java.json` et `.j2.json`) et de deux relectures sous créneau, avec le rejoueur appelé tel quel (règle 22). Tous les échecs « à examiner » viennent d'ablations (E3G2 sans R, sans G, sans Q et sans O ; E2G2v2-S2 sans R). M4, A/A et les ablations sans A, B, D, M et V n'ont que des échecs P15 et P16.
  - **Relecture des notes** (`scripts/g2_e4_classement.py --notes`, créneau accordé par la session principale) :
    - les 40 référentiels qui portent ces échecs (sans Q 14, sans G 15, sans O 3, E3G2 sans R 3, E2G2v2-S2 sans R 5) ;
    - 103 s, 267 Mio au plus ;
    - 40 empreintes conformes sur 40 (avant, lue par le rejoueur, après) ; 319 décisions notées, aucune sans note ;
    - verrou de 02:41:46 à 02:43:36 ;
    - un premier passage avait été refusé par la garde du périmètre, à cause d'une erreur de somme de la demande (sans Q 14, et non 15) : aucun référentiel lu, verrou de 02:39:47 à 02:39:56 ;
    - `examiner.py` n'a pas servi : sa consigne « réserve seulement » date du développement à l'aveugle du rejoueur.
  - **Relecture ciblée des rivaux** (`--rivaux`, décision 3 ci-dessous) :
    - périmètre fermé : E2G2v2-S2 sans R, graines 11 à 14, soit 4 référentiels et les 20 décisions restées « à examiner » ;
    - 20,4 s, 268 Mio au plus ; 4 empreintes conformes sur 4 ; 20 décisions relevées, aucune absente ; aucun arrêt ;
    - verrou de 05:33:58 à 05:34:30 ;
    - relevé par décision : les objets de sa justification (rivaux de C5-12), avec leurs décisions, leur ordre dans le document et leurs validités ; pour une rétrogradation, les décisions dont la justification contient un axiome de l'objet, et les objets réobservés et rétrogradés au cycle.
  - **Compléments d'analyse**, nommés et comptés par décision dans la sortie, sans effet sur aucun compte ni statut :
    - lots relus dans `GovernancePolicy.lots`, source de « lot G absent » (règle 23) : 463 décisions ;
    - notes du rejeu : 307 ;
    - θ de la chaîne au cycle, lu dans la sortie de campagne : 223 ;
    - rivaux et candidats contradictoires : 20.

    547 décisions en portent au moins un.
  - **Causes établies** (la lettre renvoie à la lecture du même rang, ci-dessous) :
    - (a) *rejetJustifie au référentiel* (E3G2 sans R, S2-M4-g15, g18, g19 ; 654 décisions ; lecture 1).
      - Dans chaque run, quatre décisions `acquiredConflict` du cycle 12 sont sans justification, alors que leurs objets en avaient une aux cycles 11 et 14.
      - À l'étape 3, sous le lot C, un objet déjà en conflit acquis est testé sans calcul de justification (`ReinjectionService`, l. 619). Le motif ne change pas, et `Repository.testedWithoutChange` (P9, D5-32) crée la décision du cycle avec la justification vide du test, quand l'objet n'a pas été réobservé.
      - `rejetJustifie` (code 5.3, D2-7) échoue au référentiel, et D5-50 (point 1) attribue l'échec aux 654 décisions de ces runs. Sur les 12 décisions sans justification, QA7 est incomplète et J3a est faux (lecture 2).
    - (b) *M_t sous l'ablation sans G* (240 décisions de gouvernance ; lecture 3).
      - QA1 et QA2 exigent l'indicateur `maintenanceCost`. Le prototype ne le calcule, et le contrôleur ne le lit, que sous le lot G (`E3Run`, l. 767 à 770 et 783 à 785). Le lot G est absent de `GovernancePolicy.lots` dans les 15 référentiels relus.
      - J2-faible tient sans lui. L'auditeur gelé l'exige quels que soient les lots (`AuditQuestions`, l. 119 à 125).
    - (c) *Politique des assertions sous l'ablation sans Q* (223 décisions : `R-statut` 145, `R-promotion-non-testee` 78 ; lecture 5).
      - Sans le lot Q, une décision d'assertion désigne la politique fixe `theta-assertion`. Elle est écrite une fois, au début du run, avec le θ de la position initiale (0,5 ; 0,85 ; 1 ; 3) (`E3Run`, l. 352 et 502).
      - Le service applique le θ de la position courante de la chaîne (`ReinjectionService.theta`, l. 204 à 211), soit (0,6 ; 0,9 ; 3 ; 2) en position 3.
      - Vérifié décision par décision : q est entre les deux θ_acc, ou l'écart entre les deux w. D5-25 n'a corrigé cet écart que pour la famille logique.
    - (d) *Rejet au cycle de la rétrogradation* (E3G2 sans O, 18 décisions) : P17, désigné par la note du rejeu et la suite des décisions.
    - (e) *Réparation échouée, puis arbitrage gagné au même cycle* (E2G2v2-S2 sans R, 28 décisions ; lecture 6).
      - Les décisions sont `confirmed`, avec `repairCount` = 5, aucune assertion retirée, et (V2) et (V2e) vrais.
      - Après une réparation échouée, seul l'arbitrage (C5-12) permet la confirmation, et les verdicts enregistrés sont ceux du dernier test du cycle (P9, D5-32). `reparationCoherente` et le rejoueur exigent un verdict faux.
    - (f) *Réobservation d'une règle déjà invalidée* (E2G2v2-S2 sans R, g13, 12 décisions ; lecture 7).
      - La règle est invalidée au cycle 13, sur au moins 30 inscriptions. Réobservée aux cycles 14 à 16, elle garde le dernier motif, `invalidated`.
      - `invalidationTracee` et QA14 lisent une invalidation du cycle ; le rejoueur, une réobservation.
    - (g) *Objet nouveau, confirmé puis remplacé au même cycle* (E2G2v2-S2 sans R, 5 décisions ; lecture 8) : la décision unique (objet, cycle) ne garde que `superseded`. La confirmation que C5-12 suppose n'est pas tracée (mécanisme de P15).
    - (h) *Arbitrage à l'étape 3* (E2G2v2-S2 sans R, g10, 1 décision ; lecture 9) : le vainqueur est un objet existant, promu à l'étape 3 (`ReinjectionService`, l. 622), alors que l'algorithme 1 n'arbitre qu'un candidat nouveau, à l'étape 2.
    - (i) *Arbitrage fait, puis écrasé au même cycle* (E2G2v2-S2 sans R, g11, g13, g14 ; 14 décisions `R-arbitrage-attendu` ; lecture 10).
      - Pour chacune, la décision d'une règle confirmée à l'entrée du cycle est créée, au même cycle, entre l'unité du candidat et sa décision. Exemple : g11, décision `/1310` de `/463`, entre l'unité `/1308` et la décision `/1311`.
      - Dans le service, seul le Retirer de l'arbitrage écrit à cet endroit (C5-12 : `register`, puis `arbitrate`, puis `setStatus`).
      - La décision `superseded` du perdant, et son vainqueur, sont remplacés plus tard dans le cycle par sa décision suivante (D2-11) : `tentative`/`acquiredConflict`, ou `confirmed`/`accepted` après une nouvelle promotion.
      - La justification enregistrée du candidat est celle du nouveau test, après le retrait. Ses rivaux restants ont une valeur plus faible, et le rejoueur, qui ne voit pas l'arbitrage, en attend un second, que C5-12 ne prévoit pas.
      - **Fondement : l'ordre de création des décisions dans le document, lu dans les lignes du rejeu de l'audit, et le code du prototype. Ce n'est pas une valeur enregistrée : aucune ne nomme l'arbitrage.** L'ordre du document est l'ordre de création : aucun code ne retrie les racines, et la compression garde les octets.
      - Les deux hypothèses du premier constat sont écartées :
        - « validité connue à 30 inscriptions » : les rivaux sont des règles confirmées avant le cycle, dont l'évaluation couvre 586 à 7 510 inscriptions ;
        - « rivaux confirmés au cycle même » : aucun propriétaire d'axiome de la justification ne l'est.
    - (j) *Rétrogradation à l'étape 1 par la remise en cohérence C5-10* (E2G2v2-S2 sans R, g11 `/1380`, g12 `/980` et `/982`, g14 `/977` et `/979` ; 5 décisions `R-statut` ; lecture 11).
      - La décision est dans le premier bloc de décisions du cycle, avant les expirations du cycle. Or, à l'étape 1, la boucle des objets en quarantaine (expirations) suit C5-10.
      - À l'étape 1, un objet confirmé ne passe à `tentative`/`demoted` que par C5-4 (écart ≥ w), par une cascade C5-7, ou par C5-10.
      - C5-4 est exclue : l'écart est 0, pour w = 3. La cascade aussi : le fond de l'exécution productrice est enregistré et ne contient aucun objet retiré.
      - L'objet n'est pas réobservé, et aucune décision enregistrée ne contient un de ses axiomes.
      - Reste C5-10, dont la justification n'est pas enregistrée : Retirer écrit la dernière justification de l'objet (ici vide), non celle de l'incohérence avec les données.
      - **Fondement : l'élimination sur le code de l'étape 1, et l'ordre de création des décisions du cycle, lu dans les lignes du rejeu. Ce ne sont pas des valeurs enregistrées.**
  - **Reste à examiner** (1 décision, E2G2v2-S2 sans R, g13, `/1308`, `R-arbitrage-attendu`).
    - Entre l'unité `/1306` et la décision `/1308`, un seul élément s'intercale, et ce n'est pas une décision. Sa métaclasse n'est pas relevée, donc l'arbitrage n'est pas établi.
    - Sans repli, la décision reste « à examiner ». Seule une autre relecture de ce référentiel la trancherait ; elle n'est pas demandée.
  - **Lecture structurelle de P15 (0 ligne).**
    - Elle ne relève que les réouvertures qui suivent un rejet `domainConflict` (C5-6). Aucune des 22 réouvertures en échec du verdict, ni des 9 de S0, n'en suit une : chacune suit une décision `tentative` (`demoted` 18, `quarantined` 4 ; S0 : `quarantined` 9).
    - Mécanisme : l'expiration (C5-4, l. 440) et Rouvrir (C5-5, l. 503) ont lieu au même cycle, et la décision unique (D2-11) ne garde que `reopened`. Le rejet qui motive la réouverture n'est pas dans le référentiel. Le rejoueur rejoue les deux opérations, d'où J2 tenu.
    - La classe reste celle de D5-50 (point 3).
- Correction appliquée : aucune au code de l'audit, du rejoueur ni du prototype, et aucune correction de l'auditeur n'est proposée. Si une correction est retenue un jour, ce sera un autre écart, et les deux passages seront rapportés.

  Aucun compte ne change : chaque échec reste un échec, quelle que soit sa classe, et le verdict reste « non confirmée » (clause 1).

  Lectures du classement, retenues par l'auteur (décisions 1, 2 et 5) :
  1. Un échec attribué par J1b prend la classe de la violation qui le porte : trace insuffisante (654).
  2. Un conflit sans justification est une trace insuffisante, non une justification fausse (12).
  3. M_t sous sans G : défaut de l'audit, classe étendue à une exigence de l'auditeur sans objet pour la règle (240).
  4. Une décision à plusieurs causes réunit leurs classes et compte une fois.
  5. Politique des assertions sous sans Q : trace insuffisante (223).
  6. Réparation puis arbitrage : défaut de l'audit, étendu (28).
  7. Réobservation d'une règle invalidée : défaut de l'audit, étendu (12).
  8. Objet remplacé au même cycle : trace insuffisante (5).
  9. Arbitrage à l'étape 3 : défaut du prototype (1).
  10. Arbitrage fait puis écrasé au même cycle, établi par l'ordre de création des décisions dans le document : trace insuffisante (14).
  11. Rétrogradation à l'étape 1 par C5-10, établie par élimination sur le code de l'étape 1, justification non enregistrée : trace insuffisante (5).

  Classes fixées par le texte gelé : P15 22 ; P16 230 décisions, dont 34 combinées avec une autre cause ; P17 18.

  Fichiers :
  - `scripts/g2_e4_classement.py` : relecture des notes et relecture ciblée sous créneau, classement ;
  - `scripts/test_g2_e4_classement.py` : 8 tests, 43 scénarios de classement ; toutes les versions faussées sont repérées (49 du classement, 6 de la relecture des notes, 14 de la relecture ciblée).

  Sorties :
  - `results/G2/E4G2-classement-notes.json` (`a9b48b8a…`) ;
  - `results/G2/E4G2-classement-rivaux.json` (`30f86f26…`) ;
  - `results/G2/E4G2-classement.csv` (`c11adf46…`) : une ligne par décision, avec ses causes, sa classe, son statut, ses fondements et ses compléments ;
  - `results/G2/E4G2-classement.json` (`b5a4edc1…`) : comptes, contrôles, relectures.
- Résultat (1 419 échecs, comptes de l'audit inchangés) :

  | Classe | Décisions |
  |---|---|
  | trace insuffisante | 892, dont 14 et 5 des lectures 10 et 11 ; plus P15 22 et P16 seule 196 ; 9 combinées avec P16 |
  | défaut de l'audit (étendu) | 255 ; 25 combinées avec P16 |
  | défaut du prototype | 19 (P17 18, arbitrage à l'étape 3 1) |
  | justification fausse | 0 |
  | à examiner | 1 |

  Statuts : fixée 236, retenue 1 182, à examiner 1.
- Impact sur la thèse : validation d'E4G2, énoncé qui porte le verdict (section 7). Les classes d'échec sont rapportées à part, et elles ne changent pas le verdict.
  - Les méthodes complètes (M4, A/A) n'échouent que par les deux traces insuffisantes connues avant le gel (P15, P16).
  - Les autres échecs viennent d'ablations, où les traces du prototype n'ont pas été tenues au niveau des lots actifs, et où l'audit exige des valeurs que la règle n'emploie pas sans le lot. Traces non tenues :
    - D5-25 non étendu aux assertions ;
    - P9 sans justification ;
    - décision unique d'un cycle, qui efface un arbitrage ;
    - justification de C5-10 non écrite.
  - « Défaut de l'audit » est employé dans un sens étendu, que la section 7 ne définit pas : il faut le dire là où la classe est citée.
  - Les lectures 10 et 11 reposent sur l'ordre de création des décisions et sur le code du prototype, non sur des valeurs enregistrées : il faut le dire là où elles sont citées.
- Décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  1. En-tête « D5-51 traces ».
     - Question : « Classement des échecs d'E4G2, écart D5-51 (aucun compte ne change, le verdict reste « non confirmée ») : retenir ces six lectures ? (1) un échec attribué à tout un référentiel prend la classe de sa violation : trace insuffisante (654) ; (2) un conflit sans justification est une trace insuffisante, non une justification fausse (12) ; (4) une décision à plusieurs causes réunit leurs classes et compte une fois ; (5) politique des assertions sous « sans Q » : trace insuffisante (223) ; (8) objet remplacé au même cycle : trace insuffisante (5) ; (9) arbitrage à l'étape 3 : défaut du prototype (1). »
     - Réponse : « Oui, les six (Recommended) ».
     - Option non retenue : « Lectures littérales » : « (1) « à examiner » sans classe ; (2) justification fausse ; (5) défaut du prototype ; (8) et (9) défaut de l'audit. »
  2. En-tête « Défaut audit ».
     - Question : « D5-51 : trois causes viennent d'exigences de l'auditeur que la règle n'emploie pas : l'indicateur M_t exigé par QA1 et QA2 sans le lot G (240), l'invariant de réparation qui ignore l'arbitrage qui suit au même cycle (28), une réobservation de règle invalidée lue comme une invalidation (12). La section 7 ne définit « défaut de l'audit » que par un mutant non détecté. Quelle classe ? »
     - Réponse : « Défaut de l'audit, étendu (Recommended) ».
     - Texte de l'option : « Classe étendue à une exigence de l'auditeur sans objet pour la règle ; 255 décisions, dont 25 combinées avec P16. Aucune correction de l'auditeur : chaque échec reste un échec. »
     - Option non retenue : « Trace insuffisante » : « Lecture littérale de la section 7 : la valeur exigée manque au référentiel. »
  3. En-tête « Rivaux ».
     - Question : « D5-51 : 20 échecs restent « à examiner » (15 arbitrages attendus et absents, 5 rétrogradations sans cause). Une relecture ciblée de 4 référentiels (E2G2v2-S2 sans R, graines 11 à 14), en Python seul sans JVM, relèverait les rivaux pour les classer. La lancer ? »
     - Réponse : « Oui, relecture ciblée (Recommended) ».
     - Texte de l'option : « Créneau court sous verrou, empreintes vérifiées avant et après ; les 20 décisions sont classées ou restent « à examiner » avec leur raison. »
  4. En-tête « Commit ».
     - Question : « Une fois le classement final (après la relecture ciblée si elle est retenue), commiter le script, son test, les sorties et D5-51 sur g2-e4-audit, puis fusionner dans g2 ? »
     - Réponse : « Oui, commiter et fusionner (Recommended) ».
  5. En-tête « D5-51 rivaux ».
     - Question : « Classement d'E4G2, D5-51, relecture ciblée des rivaux : 19 des 20 décisions « à examiner » s'expliquent, mais par deux lectures nouvelles. (10) Un arbitrage a eu lieu puis a été écrasé au même cycle par la décision suivante ; il se lit dans l'ordre des décisions du document et dans le code du prototype, aucune valeur enregistrée ne le nomme : trace insuffisante (14). (11) Une rétrogradation à l'étape 1 vient de C5-10, établie par élimination des autres causes, sa justification n'étant pas enregistrée : trace insuffisante (5). La dernière décision (g13 /1308) reste « à examiner ». Retenir ces deux lectures ? »
     - Réponse : « Oui, les deux (Recommended) ».
     - Texte de l'option : « Les 19 décisions passent en « trace insuffisante » (892 au total) ; une seule reste « à examiner ». Aucun compte ne change, le verdict reste « non confirmée ». »
     - Option non retenue : « Les 19 restent à examiner » : « Lecture littérale : une cause établie par l'ordre du document ou par élimination ne suffit pas à classer ; 20 décisions restent « à examiner » avec leurs explications. »

## D5-52 — Erreurs de l'auditeur et du prototype relevées par le classement d'E4G2 : limites rapportées, aucune correction

- Élément du chapitre :
  - critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`) :
    - section 3 : chemin de QA1 (l. 111) et QA14 (l. 122) ;
    - précisions P4, P15, P16 et P17 ;
  - `spec/audit-g2.ocl` : invariants `reparationCoherente` (X19) et `invalidationTracee` (X18) ;
  - rejoueur (règle 22) : `rejoueur/reinjection.py`, `check_repair` ;
  - algorithme 1 (`spec/corrections-g2.md`, section 3, l. 245 à 248) ; C5-10, C5-12, C5-13, C5-14 ;
  - D2-11 (une décision par objet et par cycle) ; D5-25, D5-32, D5-41, D5-42, D5-43, D5-50 (point 1), D5-51.
- Constat (12/11/2026, à partir du classement de D5-51, commit `8a6fbed`, par lecture du code seule : aucun référentiel relu,
  aucune exécution).
  - Les 1 419 échecs remontent à 11 erreurs : 3 dans l'auditeur, 8 dans le prototype.
  - Le compte se referme : 280 (auditeur) + 19 (décisions du prototype) + 1 153 (traces du prototype), moins 34 décisions
    portées par deux erreurs (P16 avec A1 : 25 ; P16 avec C1 : 9), plus g13 `/1308`, qui reste « à examiner » (D5-51), font
    1 419.
  - **A. Auditeur : exigences que la règle n'emploie pas (280 décisions, dont 25 aussi en P16).**
    - **A1. M_t exigé sans le lot G** (240 décisions de gouvernance, E3G2 sans G, 15 référentiels).
      - `AuditQuestions.scoreBlock` (l. 119 à 125) exige l'indicateur `maintenanceCost` sous G2, quels que soient les lots.
      - Le prototype ne le calcule, et le contrôleur ne le lit, que sous le lot G (`E3Run`, l. 767 et 783).
      - Le rejoueur, lui, n'applique une règle de lot que si le lot figure dans `GovernancePolicy.lots`
        (`reinjection.py`, l. 151, L12).
    - **A2. Réparation échouée, puis arbitrage au même cycle** (28 décisions, E2G2v2-S2 sans R, graines 10 à 14).
      - `reparationCoherente` (l. 34) : une réparation sans assertion retirée doit porter (V2) ou (V2e) faux. Le rejoueur
        exige la même chose (`check_repair`, l. 583, code `R-reparation-echouee-verdict`).
      - Après la réparation (`ReinjectionService`, l. 528 à 553), l'arbitrage C5-12 refait le test (l. 572 à 577, 754).
        La décision porte les verdicts de ce dernier test (P9, D5-32) : (V2) et (V2e) vrais, objet confirmé.
      - L'invariant et le rejoueur lisent les verdicts de la décision comme ceux de la réparation.
    - **A3. Réobservation d'une règle invalidée, lue comme une invalidation** (12 décisions, E2G2v2-S2 sans R, g13).
      - Toute décision de motif `invalidated` est envoyée à QA14 (`AuditQuestions`, l. 513). QA14 exige une
        `RuleValidityEvaluation` du cycle même (l. 458 à 461), et `invalidationTracee` (l. 39 à 42) aussi.
      - Une règle rejetée puis réobservée garde son dernier motif (`ReinjectionService`, l. 501 et 510). Aucune évaluation
        n'est faite au cycle de la réobservation : la validité différée ne porte que sur les règles confirmées
        (`E3Run`, l. 696 à 702 et `ruleValidity`, l. 1186).
      - La règle a bien été invalidée au cycle 13, sur au moins 30 inscriptions (D5-51, lecture 7). Le rejoueur lit une
        réobservation et tient J2.
  - **B. Prototype : décisions contraires à l'algorithme 1 (19 décisions).**
    - **B1. Rejet au cycle même de la rétrogradation** (P17, D5-43 ; 18 décisions `dataConflict`, E3G2 sans O).
      - L'étape 3 teste tout objet `tentative` de qualité et de stabilité suffisantes, et le rejette si le test conclut au
        rejet (`ReinjectionService`, l. 612 à 639, rejet l. 635 et 639).
      - Elle n'a pas la garde « rétrogradé à ce cycle » de l'étape 1 (l. 435). Or l'algorithme 1 ne rejette qu'à l'étape 1
        (l. 248), et l'étape 3 ne fait que promouvoir.
    - **B2. Arbitrage à l'étape 3** (1 décision, E2G2v2-S2 sans R, g10).
      - `arbitrate` est appelé pour un objet existant, en promotion (l. 622). C5-12 n'arbitre qu'un candidat nouveau, à
        l'étape 2.
  - **C. Prototype : traces absentes ou écrasées (1 153 décisions).** Les décisions suivent ici l'algorithme 1 ; c'est leur
    trace qui manque.
    - **C1. Conflit acquis enregistré sans justification** (12 décisions ; 654 échecs, E3G2 sans R, S2-M4-g15, g18, g19).
      - Sous le lot C, l'étape 3 teste un objet déjà en conflit acquis sans calculer de justification (l. 618 et 619).
        Le motif ne change pas, et `Repository.testedWithoutChange` (l. 335) crée la décision du cycle avec cette
        justification vide quand l'objet n'a pas été réobservé.
      - `rejetJustifie` (code 5.3) échoue pour le référentiel ; la règle de D5-50 (point 1) compte l'échec pour chacune de
        ses 654 décisions. Cette règle n'est pas une erreur, et aucun changement n'en est proposé.
    - **C2. Politique des assertions figée sans le lot Q** (223 décisions, E3G2 sans Q).
      - La politique `assertion` est écrite une fois, au début du run, avec le θ de la position initiale (`E3Run`, l. 352).
        Sans le lot Q, les décisions d'assertion la désignent (l. 502).
      - Le service applique le θ de la position courante de la chaîne (`E3Run`, l. 478 ; `ReinjectionService.theta`,
        l. 204 à 211).
      - D5-25 n'a corrigé ce cas que pour la famille logique (`E3Run`, l. 492 à 503 et 1149 à 1156).
    - **C3. Alarmes du capteur non tracées** (P16, D5-42 ; 230 décisions de gouvernance, tous les runs sous dérive, M4 et A/A
      compris).
      - L'alarme n'est écrite qu'en texte, dans `GovernanceDecision.rules` (`GovernanceStore`, l. 337 et 338).
      - Aucun `Indicator` de sorte `drift` n'est créé, alors que le métamodèle le prévoit (MM-4 ;
        `GovernanceMetamodelBuilder`, l. 95 et 247).
      - C'est la seule cause de l'échec de K4-fidélité-forte.
    - **C4. Décision unique par objet et par cycle, qui efface une étape du cycle** (D2-11 ; 41 décisions).
      - `Repository.decision` (l. 237) réécrit le statut, le motif et la justification de la décision du cycle quand elle
        existe déjà. Trois cas :
        - expiration à l'étape 1 (`ReinjectionService`, l. 440), puis réouverture à l'étape 2 (l. 503) : seule `reopened`
          reste, et le rejet qui la motive n'est pas dans le référentiel (P15, 22 décisions ; D5-51, lecture structurelle) ;
        - arbitrage dont la décision `superseded` du perdant est remplacée plus tard dans le cycle (14 ; D5-51, lecture 10) ;
        - objet nouveau confirmé, puis remplacé au même cycle : seule `superseded` reste (5 ; lecture 8).
    - **C5. Justification de C5-10 non écrite** (5 décisions, E2G2v2-S2 sans R ; D5-51, lecture 11).
      - `restoreDataConsistency` calcule la justification de l'incohérence (l. 807). Mais `retire` enregistre la dernière
        justification connue de l'objet (l. 775), ici vide.
    - **C6. Révision écrite sans ses axiomes** (D5-41 ; aucun échec dans le corpus).
      - L'`OntologyRevision` porte son cycle et sa demande, jamais `removed` ni `added` (MM-7 ; `E3Run`, l. 462 à 465).
      - Aucune réouverture du corpus ne suit un rejet `domainConflict` : le défaut est réel, mais il n'a pas joué.
- Correction appliquée : aucune, par décision de l'auteur (décisions 1 à 4 ci-dessous). Aucun code de l'auditeur, du
  rejoueur ni du prototype ne change ; les critères gelés ne changent pas ; aucun second passage de l'audit n'est fait.

  Le verdict d'E4G2 reste « non confirmée » (clause 1). Chaque échec reste un échec, dans sa classe de D5-51.

  Les corrections sont décrites ici pour le bilan de H4 et pour une campagne ultérieure. Si l'une d'elles est faite un jour,
  ce sera un autre écart, avec ses critères gelés avant (règle 20).

  **Auditeur (décision 1 : non retenue).** Ce que serait la correction :
  - A1. Critères, section 3, l. 111.
    - Texte gelé : « QA1 lit aussi Ū_v (`validityWeight`, `validityTotal`), les coefficients de coût et M_t (MM-9, MM-10,
      C6-2) ; »
    - Texte corrigé : « QA1 lit aussi Ū_v (`validityWeight`, `validityTotal`), les coefficients de coût et, si le lot G
      figure dans `GovernancePolicy.lots` ou si les lots ne sont pas enregistrés (L12), M_t (MM-9, MM-10, C6-2) ; »
    - Code : `AuditQuestions.scoreBlock`, l. 119 à 125, sous cette condition.
  - A2. `spec/audit-g2.ocl`, `reparationCoherente`, dernière clause.
    - Texte gelé : `and (self.repairedAssertions->isEmpty() implies (self.testV2 = false or self.testV2e = false))))`
    - Texte corrigé :

      ```
      and ((self.repairedAssertions->isEmpty()
            and not Reinjection::ReinjectionDecision.allInstances()->exists(p | p.cycle = self.cycle
                  and p.supersededBy = self.knowledge))
           implies (self.testV2 = false or self.testV2e = false))))
      ```

    - Rejoueur, `check_repair`, l. 583 : même exception. Le code `R-reparation-echouee-verdict` ne serait pas levé si une
      décision `superseded` du même cycle désigne l'objet comme vainqueur.
    - Une réparation échouée suivie d'un arbitrage dont la trace a été écrasée (C4) resterait en échec, comme trace
      insuffisante. On ne sait pas combien des 28 décisions sont dans ce cas : il faudrait relire les référentiels.
  - A3. Critères, section 3, l. 122 (QA14), et `invalidationTracee`.
    - QA14, texte gelé : « motif `invalidated` → `RuleValidityEvaluation` du cycle : … »
    - QA14, texte corrigé : « motif `invalidated` → `RuleValidityEvaluation` du cycle de l'invalidation, c'est-à-dire du
      cycle de la première décision `invalidated` de la suite ininterrompue qui mène à la décision : … » (suite inchangée).
    - `invalidationTracee`, texte corrigé :

      ```
      context Reinjection::ReinjectionDecision inv invalidationTracee:
        let avant : OrderedSet(Reinjection::ReinjectionDecision) = Reinjection::ReinjectionDecision.allInstances()
              ->select(d | d.knowledge = self.knowledge and d.cycle < self.cycle)->sortedBy(d | d.cycle) in
        (self.reason = DecisionReason::invalidated
         and not (avant->notEmpty() and avant->last().reason = DecisionReason::invalidated)) implies
          Reinjection::RuleValidityEvaluation.allInstances()->exists(e | e.knowledge = self.knowledge
            and e.cycle = self.cycle and e.coveredCount >= 30)
      ```

    - Code : `AuditQuestions.qa14`, l. 458, cycle de l'invalidation au lieu du cycle de la décision. Rejoueur inchangé.
  - Une correction demanderait d'abord :
    - au banc d'E4.1 étendu, pour chaque correction, un cas construit justifiable et un cas fautif :
      - A1 : sans G et sans M_t (justifiable) ; sous G sans M_t (fautif) ;
      - A2 : réparation échouée puis arbitrage tracé (justifiable) ; réparation échouée, verdicts vrais, sans arbitrage
        (fautif) ;
      - A3 : règle invalidée puis réobservée (justifiable) ; invalidation sans évaluation du cycle (fautif) ;
    - au volet c, X18 et X19 rejoués sur le corpus avec l'auditeur corrigé ; ils doivent rester détectés. X18 (variante
      « supprimer ») retire l'évaluation du cycle d'une décision `invalidated` (`Mutators`, l. 304 à 314) : seule celle du
      cycle de l'invalidation existe, et le texte corrigé l'exige encore.

  **Prototype, traces (décision 2 : limites rapportées, correction à part) : C1, C2, C3, C5, C6.** Ce que serait la
  correction, derrière une option désactivée par défaut, décisions identiques exigées (vérifiées comme pour E4.R) :
  - C1 : quand `testedWithoutChange` crée la décision d'un conflit acquis, calculer la justification du conflit.
    - Piège : sous le lot G, chaque justification compte dans M_t (`maintenanceWork`, l. 463, 464, 651 et 652), et M_t
      entre dans la décision du contrôleur. La justification de trace devrait être exclue de ce compte, sinon les
      décisions changent.
  - C2 : étendre D5-25 aux assertions.
    - Sans le lot Q, κ_t porterait à chaque position une politique `assertion` au θ de la position, avec r = r_assert et le
      w de la position, sur le modèle de `strictLogicalPolicies` (l. 1149 à 1156).
    - La décision d'assertion la désignerait (l. 502).
  - C3 : à chaque alarme, écrire un `Indicator` de sorte `drift` par série en alarme, de concept la série (MM-4, S1),
    à côté du texte de `rules` (`GovernanceStore`, l. 337).
  - C5 : écrire sur la décision la justification de l'incohérence calculée l. 807.
    - Piège : `record` met à jour `lastJustification` (l. 1131). Cette valeur est relue par la réobservation (l. 510) et
      par C5-6 (l. 878). La justification de C5-10 ne devrait aller que sur la décision.
  - C6 : écrire `removed` et `added` sur l'`OntologyRevision` (MM-7 ; `E3Run`, l. 462).
  - Portée : C3 touche tous les runs sous dérive, C1 E3G2 sans R, C2 E3G2 sans Q, C5 E2G2v2-S2 sans R, C6 les runs S4.
    Une correction supposerait donc de rejouer E2G2v2 et E3G2, puis de les auditer sous de nouveaux critères, gelés avant
    (règle 20).

  **Prototype, décisions (décision 3 : limites rapportées) : B1 et B2.** Ces corrections changeraient des décisions ; elles
  demanderaient un lot distinct, désactivé par défaut, et une nouvelle campagne.
  - B1 : à l'étape 3, un objet rétrogradé au cycle (C5-4, C5-10) ne serait pas rejeté. Sa décision garderait
    `tentative`/`demoted`, et le rejet éventuel viendrait à l'étape 1 du cycle suivant (algorithme 1, l. 248).
  - B2 : pas d'arbitrage à l'étape 3 (l. 622).

  **D2-11 (décision 4 : gardée) : C4.** La règle reste. L'autre voie, non retenue, aurait été de tracer les opérations
  antérieures du cycle sur des objets à part, rattachés à la décision unique (extension du métamodèle, derrière une option),
  sans toucher à l'invariant `decisionUnique`.
- Impact sur la thèse : validation d'E4G2, bilan de H4.
  - Le verdict est inchangé : « non confirmée », sous les critères gelés.
  - Le bilan nomme les 11 erreurs et sépare trois parts :
    - ce qui tient à l'auditeur : 280 décisions ;
    - ce qui tient aux décisions du prototype : 19 ;
    - ce qui tient à ses traces : 1 153.
  - Il dit que la règle d'imputation de D5-50 porte 12 décisions réellement fautives à 654 échecs.
  - Les 280 échecs dus à l'auditeur restent comptés, avec leur explication (décision 1). Il faut le dire là où ils sont
    cités : ce sont des échecs de l'audit tel qu'il a été gelé, non des traces fautives.
  - Corriger l'auditeur seul n'aurait fait passer ni K4-rejeu (48 échecs de gouvernance de C1), ni K4-fidélité-forte (230
    échecs de C3).
  - Les corrections du prototype (C1 à C6, B1, B2) sont des limites du prototype, rapportées comme telles. Elles relèvent
    d'une campagne ultérieure, avec ses critères gelés avant (décisions 2 et 3).
  - Règle 27 : la thèse ne dit pas que la trace *peut* être complétée ; les corrections ne sont ni faites ni rejouées.
- Décisions de l'auteur (12/11/2026, outil de question, session du classement d'E4G2, worktree `g2-e4-audit`) :
  1. En-tête « D5-52 audit ».
     - Question : « D5-52 : trois exigences de l'auditeur ne s'appliquent pas à la règle (M_t sans le lot G, 240 ;
       réparation suivie d'un arbitrage, 28 ; réobservation d'une règle invalidée, 12). Les corriger dans l'auditeur,
       l'OCL et le rejoueur, avec cas construits, puis faire un second passage de l'audit sur le même corpus, hors
       verdict ? »
     - Réponse : « Non, rapporter seulement ».
     - Texte de l'option : « Aucune correction de l'auditeur ; les 280 échecs restent, avec leur explication. »
     - Option non retenue : « Oui, second passage hors verdict (Recommended) » : « Le verdict du premier passage ne change
       pas ; les deux passages sont rapportés côte à côte ; X18 et X19 sont revérifiés sur le corpus. »
  2. En-tête « D5-52 traces ».
     - Question : « D5-52 : cinq traces manquent au prototype (justification d'un conflit acquis, politique des
       assertions sans Q, alarmes, justification de C5-10, axiomes d'une révision). Les corriger suppose de rejouer
       E2G2v2 et E3G2 et de les auditer sous de nouveaux critères. Que faire ? »
     - Réponse : « Limites rapportées, correction à part (Recommended) ».
     - Texte de l'option : « Les corrections sont décrites dans D5-52 ; elles ne seront codées et rejouées que dans une
       campagne ultérieure, avec ses critères gelés avant. »
     - Option non retenue : « Corriger et rejouer maintenant » : « Derrière une option désactivée par défaut, décisions
       identiques exigées, campagnes rejouées puis auditées. »
  3. En-tête « D5-52 décis. ».
     - Question : « D5-52 : deux erreurs du prototype changent des décisions (rejet au cycle même de la rétrogradation,
       18 ; arbitrage à l'étape 3, 1). Que faire ? »
     - Réponse : « Limites rapportées (Recommended) ».
     - Texte de l'option : « Défauts du prototype, déjà comptés comme tels dans le classement ; aucun code changé. »
     - Option non retenue : « Lot correctif » : « Corrections derrière un lot désactivé par défaut ; elles changent des
       décisions, donc une nouvelle campagne. »
  4. En-tête « D2-11 ».
     - Question : « D5-52 : la décision unique par objet et par cycle (D2-11) efface une étape du cycle dans 41 cas
       (réouvertures 22, arbitrages 14, remplacements 5). Que faire ? »
     - Réponse : « Garder D2-11 (Recommended) ».
     - Texte de l'option : « La règle reste ; la limite est rapportée dans le bilan de H4. »
     - Option non retenue : « Tracer les opérations du cycle » : « Extension du métamodèle derrière une option, sans
       toucher à decisionUnique, et nouvelle campagne. »

## D5-53 — Second passage de l'audit du corpus d'E4G2, hors verdict : corrections A1 à A3 de D5-52, derrière une option désactivée par défaut

- Élément du chapitre :
  - critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`) : section 3, chemin de QA1 (l. 111) et QA14 (l. 122) ; précision
    P4 ; règles 20, 22 et 25 ;
  - `spec/audit-g2.ocl` : invariants `reparationCoherente` (X19) et `invalidationTracee` (X18) ;
  - rejoueur (règle 22) : `rejoueur/reinjection.py`, `check_repair` ;
  - D5-50, D5-51, D5-52 (A1 à A3 et décision 1).
- Constat (12/11/2026).
  - D5-52 rattache 280 échecs à trois exigences de l'auditeur que la règle n'emploie pas : M_t sans le lot G (A1, 240), réparation
    échouée suivie d'un arbitrage au même cycle (A2, 28), réobservation d'une règle invalidée lue comme une invalidation (A3, 12).
    Sa décision 1, en-tête « D5-52 audit », avait pour réponse : « Non, rapporter seulement ».
  - L'auteur revient sur cette décision : « Exécuter le second passage et rapporter ». D5-52 n'est pas modifié : sa décision 1 reste
    écrite telle qu'elle a été prise, et le présent écart rapporte le retour de l'auteur.
  - **Le second passage est hors verdict.** Le verdict officiel d'E4G2 reste celui du premier passage, sous les critères gelés :
    « non confirmée », clause 1 (D5-50, D5-51).
  - Estimation tirée du classement de D5-51, avant toute exécution : le second passage lèverait de 227 à 255 échecs (A2 seulement si
    l'arbitrage est encore tracé). K4-rejeu (48 échecs de C1), K4-fidélité-forte (230 échecs de C3) et K4-audit (13 strates en
    échec) resteraient non satisfaits. Ce n'est qu'une lecture : seul le passage le dit.
- Correction appliquée (avant l'exécution).
  - **Option** `e4g2.secondPass`, désactivée par défaut (`modules/audit`, `SecondPass`). Sans elle, l'auditeur, les invariants et le
    rejoueur sont ceux du premier passage : `spec/audit-g2.ocl` reste chargé, et `reinjection.SECOND_PASS` reste faux.
  - **A1** : `AuditQuestions.scoreBlock` n'exige M_t que si le lot G s'applique (`lotApplies` : G dans `GovernancePolicy.lots`, ou lots
    non enregistrés, L12, comme `Context.lot` du rejoueur).
  - **A2** : `reparationCoherente` de `spec/audit-g2-passage2.ocl` ; `check_repair` du rejoueur, sous `SECOND_PASS` : le code
    `R-reparation-echouee-verdict` n'est pas levé si une décision `superseded` du même cycle désigne l'objet (`ctx.losers`).
  - **A3** : `invalidationTracee` de `spec/audit-g2-passage2.ocl` ; `AuditQuestions.qa14` lit l'évaluation du cycle de l'invalidation
    (`invalidationCycle`). Rejoueur inchangé : il lisait déjà une réobservation.
  - Textes gelés et corrigés : ceux de D5-52, à une différence près. Dans `invalidationTracee`, le `let` est placé sous l'implication,
    comme dans `rouvertureMotivee`, pour n'être évalué que sur une décision `invalidated` ; la condition est la même.
  - `spec/audit-g2-passage2.ocl` est une copie de `spec/audit-g2.ocl` où seuls ces deux invariants changent ; un test le vérifie.
  - **Lanceurs** :
    - `scripts/g2_e4_audit.py --passage2` : propriété Java et option du rejoueur transmises ; dossier de travail `audit-E4G2-passage2`
      (le dossier d'un passage n'est jamais repris par l'autre) ; sorties `results/G2/E4G2-audit-passage2.*`, jamais celles du premier
      passage ; un auditeur ou un rejoueur qui n'a pas tourné dans le passage demandé est une erreur d'outil ;
    - `scripts/g2_e44_mutations.py --passage2 --operateurs X18,X19` : copie du plan restreinte aux opérateurs, écrite dans le dossier de
      travail avec l'empreinte du plan source ; graines de site et témoins inchangés, si bien que les mutants sont ceux du volet c ;
      dossier `mutants-E4G2-passage2`, sorties `results/G2/E4G2-mutations-passage2.*` ;
    - `G2E4CorpusAudit` et `G2E44Mutants` écrivent le passage de l'auditeur (`secondPass`), que les lanceurs relisent.
  - Inchangés : `Mutators`, `config/mutations-e4g2.json`, `spec/audit-g2.ocl`, les critères gelés, et le rejoueur sans l'option.
- Validation, avant l'exécution.
  - Cas construits (`modules/audit`, `G2SecondPassTest`) : pour chaque correction, un cas justifiable, refusé par l'auditeur gelé (l'échec
    du corpus) et accepté par l'auditeur corrigé, et un cas fautif, refusé par les deux :
    - A1 : sans G et sans M_t ; sous G sans M_t, ou lots non enregistrés ;
    - A2 : réparation échouée puis arbitrage du même cycle ; réparation échouée, verdicts vrais, arbitrage d'un autre cycle ;
    - A3 : règle invalidée puis réobservée deux fois ; invalidation sans évaluation du cycle, puis réobservation ;
    - les cas fautifs d'X18 et d'X19 de `G2InvariantsTest` restent refusés.
  - Tests Python (`scripts/test_g2_e4_passage2.py`) : 10 tests ; 12 versions faussées sur 12 repérées.
  - Tests existants : `test_g2_e4_audit.py` 9, `test_g2_e44_mutations.py` 21, rejoueur 149, tous passés.
  - Java, sous verrou (12/11/2026, `mvn -o`, `-pl modules/audit,modules/experiments-e4 -am`, sans install) : compilation en 13 s ;
    `G2SecondPassTest` 8, `G2InvariantsTest` 10, `G2GovernanceQuestionsTest` 2, `G2ReopeningAfterRevisionTest` 2,
    `G2E44MutantsTest` 10, tous passés (106 s).
- Exécution prévue, sous verrou (`solutions-e4`, phase campagne, une JVM), dans le créneau accordé par la session principale :
  1. X18 et X19 : les 82 mutants du volet c (72 et 10), avec les 20 témoins, audités avec l'auditeur corrigé ; empreinte de chaque
     original avant et après, empreinte de chaque mutant relue ;
  2. second passage : la sélection « verdict » du premier passage (200 référentiels : 190 du périmètre du verdict, C1 et C0 à part),
     même liste, empreintes avant et après ;
  3. corpus en lecture seule ; sorties sous des noms à part (`E4G2-mutations-passage2.*`, `E4G2-audit-passage2.*`) : aucun fichier
     existant de `results/G2` n'est réécrit ;
  4. arrêt sur toute erreur d'outil, toute empreinte différente ou toute jointure ratée, sans reprise ; verrou rendu même en erreur.
- Lecture du résultat, fixée avant l'exécution :
  - le verdict d'E4G2 reste celui du premier passage, sous les critères gelés (règles 20 et 25) ; le second passage est rapporté à côté,
    hors verdict, et chaque échec du premier reste un échec ;
  - si un mutant X18 ou X19 n'est plus détecté, ou si un témoin est refusé, la correction affaiblit l'audit : arrêt, rapporté à
    l'auteur avant le second passage ;
  - un échec du second passage absent du premier est rapporté et examiné, jamais retiré.
- Impact sur la thèse : validation d'E4G2, bilan de H4. Le second passage montre, par une exécution, quelle part des échecs tient à
  l'auditeur gelé ; il ne change ni le verdict ni la part qui tient au prototype (D5-52).
- Décisions de l'auteur (12/11/2026, session du classement d'E4G2, worktree `g2-e4-audit`) :
  1. Second passage : « Exécuter le second passage et rapporter » (message de l'auteur, qui revient sur la décision 1 de D5-52).
  2. En-tête « Commit avant ».
     - Question : « Second passage de l'audit d'E4G2 : le protocole veut le code commité avant l'exécution. Une fois les tests passés,
       puis-je commiter sur g2-e4-audit les trois corrections (derrière une option désactivée par défaut), leurs tests, le lanceur et
       l'écart D5-53, avant de lancer X18, X19 et le second passage ? »
     - Réponse : « Oui, commiter avant (Recommended) ».
- Résultat (12/11/2026, commit `84ccc20`, arbre propre ; verrou `solutions-e4` de 09:32:41 à 10:32:41). **Hors verdict** : le verdict
  officiel d'E4G2 reste celui du premier passage, « non confirmée », clause 1.
  - X18 et X19 (`results/G2/E4G2-mutations-passage2.json`, `138447b2…` ; `.csv`, `4dd64bf9…`) :
    - 82 mutants sur 82 détectés : X18 72 sur 72 (J1 47, J2-faible 72), X19 10 sur 10 (J1 10, J2-faible 10), comme au volet c ;
    - 20 témoins sur 20 acceptés ; mutants et témoins identiques à ceux du volet c (mêmes empreintes, 82 et 20). Les empreintes se
      lisent dans `E4G2-mutations-passage2.json`, champs `referentiels[].mutants[].sha256` et `referentiels[].temoin.sha256`, et dans
      les mêmes champs de `E4G2-mutations.json` (volet c, commité), joints par l'identifiant du référentiel et du mutant ;
    - 20 originaux intacts avant et après ; aucune erreur d'outil ; 1 624 s ; JVM 2 778 Mio au plus, Python 376 Mio, RAM libre 2,83 Go
      au moins.
  - Second passage (`results/G2/E4G2-audit-passage2.json`, `2770a5a8…` ; `.csv`, `b122a598…` ; `-echecs.csv`, `f16eef5c…`) :
    - 200 référentiels jugés sur 200, aucune erreur ; 200 empreintes conformes à la fin ; 1 672,5 s ; JVM 1 934 Mio au plus, Python
      469 Mio, RAM libre 3,32 Go au moins ;
    - aucun fichier existant de `results/G2` réécrit.

  | Périmètre du verdict | Premier passage | Second passage |
  |---|---|---|
  | K4-rejeu | non satisfait : J1 288 sur 2 240 | non satisfait : J1 48 sur 2 240 |
  | K4-fidélité-forte | non satisfait : J2-fort 230 | non satisfait : J2-fort 230 |
  | K4-audit | non satisfait : 935 échecs, 14 strates | non satisfait : 923 échecs, 13 strates (`invalidated` : 12 → 0) |
  | Échecs | 1 419 | 1 192 |

  - Échecs levés : 227, tous des causes de l'auditeur : A1 215 (M_t sans le lot G), A3 12 (réobservation d'une règle invalidée).
    Les 25 décisions d'A1 qui portaient aussi P16 restent en échec, en J2-fort seulement.
  - **A2 ne lève aucun des 28 échecs.** Aucune décision `superseded` du même cycle ne désigne ces objets ; dans g10 à g13, il n'y a
    aucune décision `superseded` aux cycles de ces réparations. L'arbitrage que suppose la lecture 6 de D5-51 n'est pas tracé dans le
    référentiel. Ces 28 échecs ne tiennent donc pas seulement à l'auditeur : leur classe « défaut de l'audit » (D5-51) n'est pas
    confirmée par l'exécution. Aucun reclassement n'est fait (règle 25) ; le point est soumis à l'auteur.
  - Échec nouveau : aucun. Les 1 192 échecs restants sont tous des échecs du premier passage. Par classe de D5-51 : trace insuffisante
    892, P16 196, défaut de l'audit 28 (A2), défaut de l'audit et P16 25 (désormais en J2-fort seulement), P15 22, défaut du prototype
    19, trace insuffisante et P16 9, à examiner 1.
  - Lecture : l'estimation tirée du classement (227 à 255) est atteinte à sa borne basse. K4-rejeu échoue encore par C1 (conflit
    acquis sans justification, ablation sans R), K4-fidélité-forte par C3 (alarmes non tracées) et K4-audit par les traces du
    prototype et ses 19 décisions fautives.
  - Contrôle de la session principale, par un script indépendant en lecture seule : empreintes des cinq sorties conformes ;
    `E4G2-audit.json`, `E4G2-audit-echecs.csv` et `E4G2-mutations.json` inchangés ; mêmes comptes et mêmes classes.
- Suite : décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  3. En-tête « Commit D5-53 ».
     - Question : « Second passage de l'audit d'E4G2 (D5-53, hors verdict), vérifié : 1 192 échecs au lieu de 1 419, aucun nouveau ;
       X18 et X19 restent détectés (82 sur 82), 20 témoins acceptés ; le verdict officiel reste « non confirmée ». Les 5 sorties et le
       résultat de D5-53 ne sont pas commités. Les commiter sur g2-e4-audit, puis fusionner dans g2 ? »
     - Réponse : « Oui, commiter et fusionner (Recommended) ».
  4. En-tête « 28 échecs A2 ».
     - Question : « La correction A2 (réparation échouée puis arbitrage) ne lève aucun des 28 échecs : aucune décision « superseded »
       du même cycle ne désigne ces objets. L'arbitrage que supposait la lecture 6 de D5-51 n'est donc pas tracé, et leur classe
       « défaut de l'audit » n'est pas confirmée. Que faire de ces 28 échecs ? »
     - Réponse : « Relecture ciblée (Recommended) ».
     - Texte de l'option : « Créneau court, Python seul : relire les réparations de E2G2v2-S2 sans R, graines 10 à 14, pour établir la
       cause. Arbitrage effacé au même cycle, la trace est insuffisante ; aucun arbitrage, c'est une décision fautive du prototype.
       Écart nouveau, comptes inchangés. »
     - Suite : écart D5-54, préparé après ce commit ; aucun compte ne change et aucun reclassement n'est fait avant que l'auteur ait
       retenu le résultat.

## D5-54 — Relecture ciblée des 28 réparations échouées suivies d'une confirmation (A2) : règle qui tranche, avant la relecture

- Élément du chapitre : C5-12 (arbitrage) et C5-14 (réparation) ; algorithme 1, étapes 2 et 3 ; D2-11 (une décision par objet et
  par cycle) ; P9, D5-32 (verdicts du dernier test du cycle) ; D5-51 (lectures 6, 9, 10 et 11) ; D5-53 (A2 ne lève aucun des 28).
- Constat (12/11/2026).
  - Les 28 décisions : E2G2v2-S2 sans R, graines 10 à 14 ; `confirmed`/`accepted`, `repairCount` = 5, aucune assertion retirée,
    (V2) et (V2e) vrais. Aucune décision `superseded` du même cycle ne les désigne (D5-53). Classe de D5-51 : « défaut de l'audit »
    (lecture 6, réparation puis arbitrage).
  - Lecture du code (`ReinjectionService` ; campagnes en mode séquentiel, `Options.standardReplacingPredictions` ; lot C actif) :
    après une réparation échouée, le candidat garde (V2) faux, et P_θ ne le confirme pas. Deux chemins seulement mènent ensuite à
    `confirmed` au même cycle :
    1. **arbitrage à l'étape 2** (C5-12, l. 572) : Retirer les rivaux confirmés, nouveau test, (V2) vrai, confirmation aussitôt
       (l. 584) ;
    2. **promotion à l'étape 3** (l. 612 à 634) : l'objet, `tentative`/`acquiredConflict` à l'étape 2, est testé contre O^act de ce
       moment ; si un rival a quitté O^act entre-temps, (V2) devient vrai et l'objet est confirmé, sans arbitrage. La décision porte
       alors les verdicts du test de l'étape 3 (P9, D5-32). Son rang reste celui de l'étape 2 : `Repository.decision` la réécrit sur
       place (D2-11, C4 de D5-52).
    L'arbitrage de l'étape 3 (l. 622) ne peut pas viser ces objets : sous le lot C, un objet déjà en conflit acquis est testé sans
    justification (l. 618 et 619), la liste de ses rivaux est vide (l. 978 à 984), et `arbitrate` s'arrête (l. 741).
  - Le texte de l'option retenue (« aucun arbitrage, c'est une décision fautive du prototype ») ne prévoyait pas le second chemin :
    l'issue (b1) l'ajoute (décision 1 ci-dessous).
  - Aperçu, sans relire de XMI (lignes du rejeu du second passage), qui n'établit rien : pour 26 des 28 décisions, la racine qui suit
    l'unité de l'objet n'est ni une décision ni une unité, et la suivante est la décision, au même cycle, d'un objet plus ancien, finie
    `tentative`/`acquiredConflict` (motif de la lecture 10). Pour 2 décisions (g14 `/1097` et `/1100`), une seule racine sépare
    l'unité de la décision, et ce n'est pas une décision.
- Règle qui tranche, par décision D (objet k, cycle t). Révision 2, retenue par la session principale le 12/11/2026.
  - **Grandeurs lues**, toutes dans le référentiel, sans texte :
    - le rang des racines du document : c'est l'ordre de création (aucun code ne retrie les racines, la compression garde les octets,
      une suppression ne change pas l'ordre des racines restantes) ;
    - la métaclasse de chaque racine ;
    - pour une `TransformationTrace` : `operation`, `inputs`, `outputs`, `produced` ;
    - pour une `ReinjectionDecision` : `knowledge`, `cycle`, `status`, `reason`, `repairCount`, `repairedAssertions`, `testV2`,
      `testV2e` ;
    - pour une unité : `content` et `provenance.cycle`.
    La valeur étiquetée `reinjection:operation` (« Retirer(…) ») n'est pas lue.
  - **Racines qu'un cycle écrit** (lecture du code ; liste L) : `AcquiredKnowledge` (enregistrement d'un candidat, `Repository`
    l. 205) ; `StatisticalDescriptor` (l. 223) ; `ReinjectionDecision` (l. 244) ; `Mapping::TransformationTrace` (l. 450 : Retirer,
    confirmation, correspondance confirmée ; `Propagation` l. 63) ; `Mapping::…Correspondence` (`Propagation` l. 62 ; `Repository`
    l. 439) ; `ReinjectionAction` (l. 464) ; `ChangeRequest` (l. 475). Ne sont jamais des racines : `Provenance` (contenue dans
    l'unité, `knowledge.ecore` : `provenance`, composition), les valeurs étiquetées (`taggedValue`, composition), les objets DL du
    contenu, de la justification (D5-35) et de la réparation (D5-22), traduits dans l'ontologie des acquis. Hors du cycle :
    `StrategyExecution` (début du cycle, `ReinjectionService` l. 360), les traces de gouvernance et les évaluations de validité (entre
    deux cycles, `E3Run`), `ModelExplanation` (fin du run, `E3Run` l. 1006).
  - **Formes de trace** (opération `revision`, sans lire de texte) :
    - **R(k')**, trace de Retirer (`retire`, l. 773) : entrées exactement l'unité de k', ni sortie ni correspondance produite ;
    - **P(k)**, trace de confirmation de k (`Propagation`, l. 85) : entrées l'unité de k et au moins un axiome de son contenu ;
      C(k) : P(k) et les racines que P(k) désigne en `outputs` ou en `produced` (correspondances et traces `k2md` de la confirmation) ;
    - la trace d'une correspondance confirmée (entrées l'unité, sortie la correspondance) n'est ni R ni P ; une fois sa correspondance
      supprimée, elle a la forme de R : d'où les conditions sur k' ci-dessous.
  - **Repères** :
    - iU : rang de l'unité de k ; iD : rang de D ; W : les racines de rang strictement compris entre iU et iD. Entre l'enregistrement
      du candidat (l. 555) et l'écriture de sa décision (l. 581), seul `arbitrate` (l. 572) appelle Retirer, et une cascade C5-7
      (l. 786) ne suit qu'un Retirer ;
    - P(k)_t : la première trace de forme P(k) de rang supérieur à iD ;
    - fenêtres de l'étape 2 : pour chaque unité u de `provenance.cycle` = t, les racines strictement comprises entre u et la décision
      de son objet au cycle t. Une trace R hors de toute fenêtre de l'étape 2 et postérieure à la première unité du cycle t est écrite
      à l'étape 3 ;
    - Q : la plus longue suite de racines qui précède immédiatement C(k), après D, faite de traces de forme R et de décisions.
  - **Conditions**, évaluées toutes, indépendamment et sans ordre :
    - **(a) Arbitrage à l'étape 2, effacé : trace insuffisante.**
      - W contient au moins une trace R ; la première vise un objet k' ≠ k, confirmé à l'entrée du cycle t (sa dernière décision de
        cycle < t est `confirmed`) ;
      - liste fermée de W : traces de forme R, et décisions de cycle t d'objets visés par une trace R de W (rival ou cascade) ;
      - entre D et P(k)_t, seules les racines de C(k) (confirmation aussitôt, l. 584).
      La décision `superseded` de k' a été remplacée plus tard dans le cycle (D2-11), si bien qu'aucune ne désigne k. Rapporté à côté,
      sans être exigé : la décision de k' au cycle t créée dans W (lecture 10).
    - **(b1) Promotion à l'étape 3, sans arbitrage : défaut de l'audit** (lecture nouvelle, retenue par l'auteur ; établie en partie
      par élimination).
      - W est vide ;
      - entre D et P(k)_t, au moins une racine hors de C(k), toutes de la liste L : la confirmation n'est pas celle de l'étape 2 ;
      - P(k)_t est au cycle t : aucune `StrategyExecution` ni décision d'un autre cycle entre D et P(k)_t ;
      - Q ne contient aucune trace R écrite à l'étape 3.
      Rapporté à côté, sans être exigé : les traces R du cycle t entre D et C(k), candidates à avoir libéré k. Le rival qui a libéré k
      n'est pas identifié par une valeur : la justification du conflit a disparu avec la décision de l'étape 2 (D2-11).
    - **(b2) Arbitrage à l'étape 3 : défaut du prototype** (comme la lecture 9).
      - Les trois premières conditions de (b1) ;
      - Q contient au moins une trace R(k') écrite à l'étape 3, k' ≠ k et confirmé à l'entrée du cycle t.
      Non attendu sous le lot C (ci-dessus) ; s'il se présente, il est rapporté comme tel.
    - **(b3) Confirmation à l'étape 2 sans arbitrage : décision fautive du prototype** (texte de l'option).
      - W est vide ;
      - entre D et P(k)_t, seules les racines de C(k).
      Après une réparation échouée, (V2) reste faux et P_θ ne confirme pas.
    - **(c) Anomalie : à examiner.** Au moins une des raisons suivantes, chacune nommée dans la sortie :
      - D ne porte pas les valeurs attendues (`confirmed`, `accepted`, `repairCount` = 5, aucune assertion retirée, (V2) et (V2e)
        vrais), ou n'est pas au cycle de la liste ; D ou l'unité de k absente ;
      - W contient une racine qui n'est ni une trace de forme R ni une décision : sa métaclasse et son rang sont rapportés ;
      - W contient une décision sans trace R qui vise son objet, ou d'un autre cycle ;
      - la première trace R de W vise k, ou un objet non confirmé à l'entrée du cycle t ;
      - P(k)_t absente ;
      - entre D et P(k)_t, une racine hors de la liste L (sa métaclasse et son rang sont rapportés), dont une `StrategyExecution`, ou
        une décision d'un autre cycle.
  - **Issue** : si exactement une des cinq conditions (a), (b1), (b2), (b3), (c) est vraie, et que ce n'est pas (c), elle tranche.
    Sinon, la décision reste **« à examiner »**, et la sortie nomme les conditions vraies et les raisons de (c). Aucun repli. Par leurs
    conditions, (a), (b1), (b2) et (b3) s'excluent ; l'exigence d'une issue unique protège d'une erreur de lecture.
  - **Fondements**, écrits dans la sortie pour chaque issue retenue : (a), (b1), (b2) et (b3) reposent sur l'ordre de création des
    racines du document et sur le code du prototype, non sur une valeur qui nomme l'opération, comme les lectures 10 et 11 de D5-51.
    (b1) est établie en partie par élimination ; le rival qui a libéré k n'est pas identifié par une valeur, faute de justification du
    conflit après D2-11 : il est rapporté à côté, non exigé.
- Script et tests, écrits avant toute relecture.
  - `scripts/g2_e4_reparations_a2.py` : règle (fonctions pures sur une suite de racines), relecture sous verrou, sortie.
  - `scripts/test_g2_e4_reparations_a2.py` : 7 tests, sans référentiel ni JVM (suites de racines construites, lecteur factice), tous
    passés ; 19 versions faussées, toutes repérées :
    - un cas par issue : (a), (a) avec cascade, (a) avec la seule trace de Retirer (motif des deux cas de g14) ; (b1), (b1) avec une
      trace de Retirer de l'étape 2 dans Q ; (b2) ; (b3) ;
    - un cas « à examiner » par raison de (c), dont une métaclasse hors liste dans W, nommée avec son rang, une trace de
      correspondance vidée qui vise un objet non confirmé à l'entrée du cycle, une trace de correspondance non vidée dans W, et une
      trace de Retirer de k après D ;
    - unicité : (b3) et (c) vraies ensemble donnent « à examiner », les deux nommées ; prédicats forcés (deux issues, une issue et (c),
      (c) seule, aucune) ;
    - relecture : verrou absent ou d'un autre, dossier interdit, périmètre (décision en moins, référentiel en plus ou en moins),
      empreintes avant, lue et après, erreur d'outil, sortie nominale ;
    - versions faussées : issue « première qui s'applique » ; liste fermée ouverte dans W et entre D et P(k) ; trace R admise avec
      sorties ; P(k) sans axiome ; bornes de W incluses ; « confirmé à l'entrée » retiré pour (a) et pour (b2) ; fenêtres de l'étape 2
      ignorées ; décision sans trace R admise ; décision d'un autre cycle admise ; valeurs de D non vérifiées ; garde du périmètre, du
      verrou et du dossier retirées ; contrôles d'empreinte avant, lue et après retirés ; comparaison à l'aperçu neutralisée.
- Relecture.
  - Périmètre fermé : les 28 décisions de cause « reparation-puis-arbitrage » du classement de D5-51, dans les 5 référentiels
    E2G2v2-S2 sans R, graines 10 à 14, de la liste de l'audit (`results/G2/E4G2-audit-liste.json`). Le script refuse tout autre plan.
  - Python seul : lecteur XMI du rejoueur (`rejoueur/modele.py`, `load_raw`, et `rejoueur/xmi_lecteur.py`), appelé tel quel ; aucune
    modification du rejoueur ; un processus par référentiel ; empreinte de chaque XMI décompressé avant, lue par le lecteur, et après,
    comparée à la liste ; arrêt sur toute erreur ou toute empreinte différente, sans sortie (`arret.json` dans le dossier de travail).
  - Sortie : `results/G2/E4G2-reparations-A2.json` (nom nouveau). Par décision : les conditions vraies, l'issue ou « à examiner », les
    raisons de (c), les fondements, les rangs et métaclasses lus (W, C(k), Q), ce qui est rapporté à côté, la classe de D5-51, la
    classe que donnerait l'issue (sans reclassement), et la comparaison à l'aperçu (un écart est rapporté, non corrigé).
  - Créneau : verrou `solutions-e4`, phase créneau, `--jvm 0`.
- Correction appliquée : aucune. Les comptes du premier et du second passage ne changent pas ; les classes de D5-51 restent ; un
  reclassement éventuel attend la décision de l'auteur sur le résultat.
- Impact sur la thèse : validation d'E4G2, classes d'échec de D5-51 (lecture 6). Aucun compte ni verdict ne change ; le verdict
  officiel reste « non confirmée », clause 1. Tout reclassement attend la décision de l'auteur sur le résultat. (a), (b1), (b2) et
  (b3) reposent sur l'ordre de création des racines et sur le code du prototype, non sur une valeur enregistrée qui nomme l'opération :
  à dire là où elles seront citées ; (b1) est en outre établie en partie par élimination.
- Décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  1. En-tête « Issue (b1) ».
     - Question : « Relecture des 28 échecs A2 (D5-54) : Solutions E4 propose une règle qui lit l'ordre des objets dans le document.
       Elle ajoute une issue que votre option ne prévoyait pas : (b1), la promotion régulière à l'étape 3, sans arbitrage, quand un
       rival a quitté l'ontologie active ; la décision suit alors l'algorithme 1 et l'échec tient à l'auditeur. Les autres issues
       sont : arbitrage effacé (trace insuffisante), arbitrage à l'étape 3 (défaut du prototype), confirmation sans arbitrage (décision
       fautive), sinon à examiner. Retenir (b1) ? »
     - Réponse : « Retenir (b1) (Recommended) ».
     - Texte de l'option : « (b1) est classée « défaut de l'audit », lecture nouvelle établie en partie par élimination ; D5-54 le
       dit là où elle est citée. Aucun compte ne change. »
  2. En-tête « Règle D5-54 ».
     - Question : « J'ai relevé deux défauts dans le projet de règle de D5-54. (1) Les issues se recouvrent : une racine inconnue entre
       l'unité et la décision est à la fois « à examiner » et compatible avec deux autres issues. (2) Les objets permis entre l'unité
       et la décision ne sont pas listés. Je propose d'exiger exactement une issue (sinon « à examiner ») et une liste fermée des
       métaclasses permises, avec un test pour chaque cas. Les demander à Solutions E4 avant le code ? »
     - Réponse : « Oui, corriger d'abord (Recommended) ».
  3. En-tête « Commit D5-54 ».
     - Question : « Relecture des 28 échecs A2 (D5-54) : le script et ses 7 tests sont prêts et vérifiés (19 versions faussées toutes
       repérées, aucun référentiel lu). Commiter le script, les tests et D5-54 sur g2-e4-audit avant la relecture, puis accorder le
       créneau (Python seul, quelques minutes, sous verrou) ? »
     - Réponse : « Oui, commiter avant (Recommended) ».
- Résultat (12/11/2026). Sortie produite au commit `9b51912`, arbre propre, sous le verrou `solutions-e4` (phase créneau,
  `--jvm 0`), pris à 12:18:40 et rendu à 12:19:31 ; relecture en 30,1 s ; 5 empreintes conformes sur 5 (avant, lue par le lecteur,
  après) ; 267 Mio au plus ; aucune erreur, aucun arrêt.
  - Sortie : `results/G2/E4G2-reparations-A2.json` (`810e8030…`).
  - **(a) arbitrage à l'étape 2, effacé : 8 décisions** — g10 `/716` et `/1116` ; g11 `/1103` ; g12 `/1098` ; g13 `/1093` et `/1505` ;
    g14 `/1104` et `/1708`. Dans W, la trace de Retirer d'un rival confirmé à l'entrée du cycle, puis la décision du perdant, finie
    `tentative`/`acquiredConflict` ; C(k) suit D aussitôt.
  - (b1), (b2), (b3) : aucune décision. (c) : aucune raison relevée.
  - **À examiner : 20 décisions, aucune condition vraie** — g10 `/700`, `/704`, `/708`, `/1104`, `/1108`, `/1112` ; g11 `/1087`,
    `/1091`, `/1095` ; g12 `/1086`, `/1090`, `/1094` ; g13 `/1081`, `/1085`, `/1089`, `/1501` ; g14 `/1094`, `/1097`, `/1100`, `/1700`.
    - Toutes ont dans W la trace de Retirer d'un rival confirmé à l'entrée du cycle, puis la décision du perdant, finie
      `tentative`/`acquiredConflict` ; en g14 `/1097` et `/1100`, la trace de Retirer (rivaux `/447` et `/449`) est seule dans W.
      W n'étant pas vide, (b1) à (b3) ne s'appliquent pas.
    - P(k) ne suit pas D aussitôt : elle vient après d'autres unités et décisions, toutes de la liste L ; (a) ne s'applique pas.
    - Repère tiré des lignes du rejeu de l'audit, non du script : P(k) est après la dernière unité du cycle, donc à l'étape 3 (par
      exemple g10, cycle 5 : dernière unité `/744`, P(k) aux rangs 758, 759 et 760).
    - g14 `/1094` : Q contient deux traces de Retirer écrites à l'étape 3, qui visent `/1112` et `/1115`, objets du cycle 9 non
      confirmés à l'entrée ; rapporté, sans effet sur l'issue.
  - Aperçu : 28 accords sur 28, aucun écart.
  - Contrôle de la session principale : sortie conforme, produite au commit `9b51912` sur un arbre propre, 28 décisions relues sur 28
    avec les clés du classement ; issues (a) 8, aucune pour 20 ; aucune raison de (c) ; aperçu concordant pour les 28.
  - Suites :
    - les 8 décisions (a) passent de « défaut de l'audit » à « trace insuffisante » (décision 4) : décision acquise, **non encore
      appliquée**. Le reclassement se fera en une seule fois après D5-55, avec les 20 autres selon leur issue, dans de nouveaux fichiers
      de classement ; ceux de D5-51 restent lisibles, et aucun compte ne change ;
    - les 20 décisions restées « à examiner » sont renvoyées à D5-55 (décision 5).
- Suite : décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  4. En-tête « 8 issues (a) ».
     - Question : « Résultat de la relecture D5-54 sur les 28 échecs A2 : 8 décisions remplissent l'issue (a), « arbitrage à l'étape 2,
       effacé » (trace du retrait du rival, décision du perdant réécrite, confirmation aussitôt). Retenir ce résultat : ces 8 passent de
       « défaut de l'audit » à « trace insuffisante », sans changer aucun compte ? »
     - Réponse : « Retenir (Recommended) ».
  5. En-tête « 20 restantes ».
     - Question : « Les 20 autres décisions ne remplissent aucune issue. Chacune montre un arbitrage à l'étape 2 (retrait d'un rival,
       décision du perdant réécrite), mais sa confirmation vient plus tard, à l'étape 3, après d'autres candidats : un cas que la règle
       ne prévoyait pas. Solutions E4 propose de les classer « trace insuffisante », comme (a). Ce repère de l'étape 3 vient des lignes
       du rejeu, non du script. Que faire ? »
     - Réponse : « Issue nouvelle, testée (Recommended) ».
     - Texte de l'option : « D5-55 ajoute l'issue « arbitrage effacé, confirmation à l'étape 3 », fixée après la première relecture et
       dite comme telle ; script et tests étendus, puis relecture courte (Python, sous verrou). »
  6. En-tête « Commit sortie ».
     - Question : « Commiter la sortie de la relecture (E4G2-reparations-A2.json) et le résultat de D5-54 sur g2-e4-audit, puis
       fusionner dans g2 ? »
     - Réponse : « Oui, commiter et fusionner (Recommended) ».

## D5-55 — Issue (a3) de la relecture des échecs A2 : arbitrage à l'étape 2 effacé, confirmation à l'étape 3

- Élément du chapitre : C5-12 (arbitrage) et C5-14 (réparation) ; algorithme 1, étapes 2 et 3 ; D2-11 ; P9, D5-32 ; D5-51
  (lectures 6, 9 et 10) ; D5-53 ; D5-54 (règle, révision 2, et son résultat, décision 5 : « Issue nouvelle, testée (Recommended) »).
- Constat (12/11/2026, résultat de D5-54, sortie `E4G2-reparations-A2.json` produite au commit `9b51912`).
  - 20 des 28 décisions ne remplissent aucune issue. Chacune a dans W la trace de Retirer d'un rival confirmé à l'entrée du cycle et,
    sauf g14 `/1097` et `/1100`, la décision du perdant, finie `tentative`/`acquiredConflict` : un arbitrage a eu lieu à l'étape 2.
    Mais C(k) ne suit pas D aussitôt : P(k) vient après d'autres racines de la liste L.
  - Lecture du code : après l'arbitrage (l. 572), le nouveau test (l. 754) peut laisser (V2) faux si un autre rival reste dans O^act ;
    le candidat est alors `tentative`/`acquiredConflict` (l. 581), puis promu à l'étape 3 (l. 612 à 634) une fois ce rival retiré ; la
    décision de l'étape 2 est réécrite sur place (D2-11, C4 de D5-52).
  - Dans le résultat de D5-54, le repère « P(k) après la dernière unité du cycle » venait des lignes du rejeu, non du script. D5-55 le
    fait calculer par le script.
- Issue nouvelle, **fixée après la première relecture (D5-54), au vu de son résultat**, et dite comme telle partout où elle est citée.
  - **(a3) Arbitrage à l'étape 2 effacé, confirmation à l'étape 3 : trace insuffisante.** Toutes les conditions suivantes :
    1. W comme pour (a) : au moins une trace de forme R ; la première vise un objet k' ≠ k, confirmé à l'entrée du cycle t ; liste
       fermée de W : traces de forme R, et décisions de cycle t d'objets visés par une trace R de W ;
    2. P(k)_t existe, et C(k) ne suit pas D aussitôt : entre D et P(k)_t, au moins une racine hors de C(k). Sans cette condition, une
       dernière unité du cycle confirmée aussitôt remplirait à la fois (a) et (a3) ;
    3. P(k)_t est après la dernière unité de `provenance.cycle` = t, et hors de toute fenêtre de l'étape 2 ; ces deux repères sont
       calculés par le script, sur les unités et les décisions du référentiel ;
    4. entre D et P(k)_t, des racines de la liste L seulement, sans `StrategyExecution` ni décision d'un autre cycle ;
    5. Q ne contient aucune trace de forme R écrite à l'étape 3, **quel que soit l'objet qu'elle vise**.
  - **Asymétrie de la condition 5 avec (b2).** (b2) ne compte une trace R de l'étape 3 dans Q que si elle vise un objet confirmé à
    l'entrée du cycle ; la condition 5 compte toute trace de forme R de l'étape 3 dans Q. Elle est plus stricte, par prudence : hors de
    W, une trace de forme R peut être la trace d'une correspondance dont la correspondance a été supprimée (D5-54) ; et une trace de
    Retirer de l'étape 3 juste avant C(k) pourrait signaler un arbitrage à l'étape 3 (défaut du prototype, lecture 9) mêlé à l'issue.
    Dans l'un et l'autre cas, rien ne tranche : la décision reste « à examiner », sans repli. C'est le cas attendu de g14 `/1094`, dont
    Q contient deux traces de forme R de l'étape 3 qui visent `/1112` et `/1115`, objets du cycle 9 non confirmés à l'entrée.
  - Classe : trace insuffisante. La décision `superseded` du perdant, qui désignait k, a été réécrite plus tard dans le cycle (D2-11) ;
    la correction A2 de D5-53 l'aurait sinon levée. Rapportés à côté, sans être exigés : la décision du perdant dans W, et les traces de
    Retirer du cycle t entre D et C(k), candidates à avoir libéré k.
- Exclusivité. Les conditions (a), (a3), (b1), (b2), (b3) et (c) sont évaluées toutes, indépendamment et sans ordre ; l'issue reste
  celle de D5-54 : exactement une condition vraie, autre que (c), sinon « à examiner », conditions vraies nommées.
  - Avec (a) : (a) exige que C(k) suive D aussitôt, (a3) qu'au moins une racine hors de C(k) les sépare (condition 2).
  - Avec (b1), (b2), (b3) : celles-ci exigent W vide, (a3) au moins une trace R dans W (condition 1).
  - Avec (c) : indépendante ; si (c) et (a3) sont vraies ensemble, la décision reste « à examiner ».
  - **Contrôle sur les référentiels** : la relecture de D5-55 reprend les 28 décisions ; chaque décision (a) de la sortie de D5-54 doit y
    rester (a), sinon la relecture s'arrête sans sortie (code 6, `arret.json`). Le contrôle est écrit dans la sortie
    (`controleExclusivite`).
- Fondements, écrits dans la sortie pour chaque décision (a3) : ordre de création des racines du document et code du prototype, non une
  valeur qui nomme l'opération ou l'étape (comme (a), et les lectures 10 et 11 de D5-51) ; élimination partielle (la promotion à l'étape 3
  est déduite de la place de P(k) et du code, et le rival qui a libéré k n'est pas identifié par une valeur) ; issue fixée après la
  première relecture, au vu de son résultat.
- Script et tests, écrits avant la relecture de D5-55 ; aucun référentiel lu.
  - `scripts/g2_e4_reparations_a2.py` : condition (a3) ; dernière unité du cycle et fenêtres de l'étape 2 calculées par le script (et
    rapportées : `derniereUniteDuCycle`, `PApresDerniereUnite`, `PHorsFenetresEtape2`) ; classe et fondements de (a3) ; contrôle de
    l'exclusivité ; métadonnées « D5-54 et D5-55 » et empreinte de la sortie de D5-54 ; sortie par défaut
    `results/G2/E4G2-reparations-A2-D5-55.json` ; refus d'écrire sur `E4G2-reparations-A2.json` (sortie de D5-54, commitée).
  - `scripts/test_g2_e4_reparations_a2.py` : 7 tests, sans référentiel ni JVM, tous passés ; 25 scénarios ; 27 versions faussées,
    toutes repérées (les 19 de D5-54 et 8 nouvelles). Ajouts de D5-55 :
    - deux cas (a3), dont la trace de Retirer seule dans W (motif de g14 `/1097` et `/1100`) ;
    - cas proches qui restent « à examiner » : P(k) avant la dernière unité du cycle ; P(k) après elle mais dans sa fenêtre de l'étape 2 ;
      trace de Retirer de l'étape 3 dans Q (motif de g14 `/1094`) ; W hors liste ; rival non confirmé à l'entrée (conditions vraies :
      (c) seule) ;
    - exclusivité : une dernière unité du cycle confirmée aussitôt donne (a) seule ; prédicats forcés avec (a3) ;
    - relecture : garde de la sortie de D5-54 ; contrôle de l'exclusivité (arrêt si une décision (a) de D5-54 ne l'est plus ; pas
      d'arrêt si une autre décision change d'issue) ;
    - versions faussées : (a3) sans la condition 2, sans la dernière unité, sans les fenêtres, sans la condition 5, sans la liste
      fermée de W, sans « confirmé à l'entrée » ; garde de la sortie de D5-54 retirée ; contrôle de l'exclusivité retiré.
- Relecture : mêmes conditions que D5-54 (périmètre fermé de 28 décisions dans 5 référentiels, lecteur du rejoueur tel quel, empreintes
  avant, lue et après, arrêt sur toute erreur, verrou `solutions-e4` en phase créneau, `--jvm 0`).
  - Attendu d'après la sortie de D5-54, que seule la relecture établira : les 8 (a) restent (a) ; g14 `/1094` reste « à examiner »
    (condition 5).
- Correction appliquée : aucune. Les comptes ne changent pas. Le reclassement (les 8 décisions (a) retenues, et celles que l'auteur
  retiendra pour (a3)) se fera en une seule fois après D5-55, dans de nouveaux fichiers de classement ; ceux de D5-51 restent lisibles.
- Impact sur la thèse : validation d'E4G2, classes d'échec de D5-51 (lecture 6). Aucun compte ni verdict ne change ; le verdict officiel
  reste « non confirmée », clause 1. (a3) repose sur l'ordre de création des racines et sur le code, en partie par élimination, et a été
  fixée après la première relecture : à dire là où elle sera citée.
- Décisions (12/11/2026) :
  - projet de D5-55 retenu par la session principale « Couche Knowledge CWM », conditions 2 et 5 comprises, après relecture ;
  - décision de l'auteur (session « Couche Knowledge CWM », outil de question), en-tête « Commit D5-55 » :
    - Question : « D5-55 (issue (a3) : arbitrage à l'étape 2 effacé, confirmation à l'étape 3, « trace insuffisante ») : le script et
      ses tests sont prêts et vérifiés (27 versions faussées toutes repérées, aucun référentiel lu). La règle a été fixée après la
      première relecture, et D5-55 le dit. Commiter le script, les tests et D5-55 sur g2-e4-audit avant la relecture, puis accorder le
      créneau (Python seul, quelques minutes, sous verrou) ? »
    - Réponse : « Oui, commiter avant (Recommended) ».
- Résultat (12/11/2026). Sortie produite au commit `2c2726d`, arbre propre, sous le verrou `solutions-e4` (phase créneau,
  `--jvm 0`), pris à 12:36:11 et rendu à 12:36:56 ; relecture en 26,3 s ; 5 empreintes conformes sur 5 (avant, lue par le lecteur,
  après) ; 267 Mio au plus ; aucune erreur, aucun arrêt.
  - Sortie : `results/G2/E4G2-reparations-A2-D5-55.json` (`e968a0e2…`). La sortie de D5-54 (`E4G2-reparations-A2.json`, `810e8030…`)
    n'est pas réécrite.
  - **(a3) arbitrage à l'étape 2 effacé, confirmation à l'étape 3 : 19 décisions** — g10 `/700`, `/704`, `/708`, `/1104`, `/1108`,
    `/1112` ; g11 `/1087`, `/1091`, `/1095` ; g12 `/1086`, `/1090`, `/1094` ; g13 `/1081`, `/1085`, `/1089`, `/1501` ; g14 `/1097`,
    `/1100`, `/1700`. Pour chacune, P(k) est après la dernière unité du cycle et hors des fenêtres de l'étape 2, sans confirmation
    aussitôt. Les dernières unités calculées par le script (744, 1155, 1139, 1142, 1132, 1537, 1142, 1747) sont celles de l'aperçu tiré
    des lignes du rejeu.
  - **(a) : les 8 décisions de D5-54**, inchangées. Contrôle de l'exclusivité : 8 décisions (a) sur 8, aucune perdue.
  - (b1), (b2), (b3) : aucune décision. (c) : aucune raison relevée. Aperçu : 28 accords sur 28.
  - **À examiner : g14 `/1094`.** Ses conditions 1 à 4 de (a3) sont remplies (P(k) au rang 1147, après la dernière unité 1142, hors des
    fenêtres, sans confirmation aussitôt) ; la condition 5 ne l'est pas : Q contient deux traces de forme R écrites à l'étape 3 (rangs
    1145 et 1146), qui visent `/1112` et `/1115`, objets du cycle 9 non confirmés à l'entrée. La lecture 6 de D5-51 n'est pas confirmée
    pour elle (D5-53 : aucune décision `superseded` du même cycle ne la désigne), et sa relecture ne tranche pas : elle passe à
    « à examiner ».
  - Contrôle de la session principale : sortie conforme, produite au commit `2c2726d` sur un arbre propre ; 28 décisions relues avec les
    clés du classement ; issues (a3) 19, (a) 8, aucune pour g14 `/1094` ; aucune raison de (c) ; contrôle d'exclusivité 8 sur 8.
    Passages de D5-54 à D5-55 : 19 de « aucune issue » à (a3), 8 restés (a), 1 resté sans issue.
  - Suite : les reclassements retenus (8 décisions (a), 19 décisions (a3), et g14 `/1094` en « à examiner ») sont appliqués dans de
    nouveaux fichiers de classement (`E4G2-classement-v2.csv` et `.json`), sans réécrire ceux de D5-51 ni changer aucun compte, sous un
    écart à part.
- Suite : décisions de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question) :
  - En-tête « 19 issues (a3) ».
    - Question : « Résultat de la relecture D5-55 sur les 28 échecs A2 : 19 décisions remplissent l'issue (a3), « arbitrage à l'étape 2
      effacé, confirmation à l'étape 3 » ; les 8 (a) le restent ; g14 /1094 reste « à examiner » (deux traces possibles d'un arbitrage à
      l'étape 3). Retenir ce résultat : les 19 passent de « défaut de l'audit » à « trace insuffisante », sans changer aucun compte ? »
    - Réponse : « Retenir (Recommended) ».
  - En-tête « Commit D5-55 ».
    - Question : « Commiter la sortie de la relecture D5-55 (E4G2-reparations-A2-D5-55.json) et le résultat de D5-55 sur g2-e4-audit,
      puis fusionner dans g2 ? »
    - Réponse : « Oui, commiter et fusionner (Recommended) ».
  - En-tête « Reclassement ».
    - Question : « Appliquer maintenant les reclassements retenus (8 issues (a), et les 19 (a3) si vous les retenez) dans de nouveaux
      fichiers de classement, E4G2-classement-v2.csv et .json, sans réécrire ceux de D5-51 ni changer aucun compte ? Le rapport d'E4G2
      lirait ensuite cette version. »
    - Réponse : « Oui, nouveaux fichiers (Recommended) ».

## D5-56 — Classement v2 des échecs de l'audit du corpus d'E4G2 : reclassements retenus après D5-54 et D5-55, dans de nouveaux fichiers

- Élément du chapitre : critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en `f1e3ece`), section 7 (classes d'échec) ; D5-51 (classement,
  lecture 6) ; D5-53 (A2 ne lève aucun des 28) ; D5-54 et D5-55 (relectures ciblées, issues (a) et (a3)) ; règle 25.
- Constat (12/11/2026). L'auteur a retenu les issues des relectures ciblées des 28 échecs A2 : 8 issues (a) (D5-54, décision « 8 issues
  (a) ») et 19 issues (a3) (D5-55, décision « 19 issues (a3) ») passent de « défaut de l'audit » à « trace insuffisante » ; g14 `/1094`,
  sans issue, passe à « à examiner ». Il a décidé de les appliquer dans de nouveaux fichiers (D5-55, décision « Reclassement » : « Oui,
  nouveaux fichiers (Recommended) »), sans réécrire ceux de D5-51 ni changer aucun compte.
- Correction appliquée : classement v2.
  - `scripts/g2_e4_classement_v2.py` lit les sorties commitées seulement, après contrôle de leurs empreintes : `E4G2-classement.csv` et
    `.json` (D5-51, `c11adf46…`, `b5a4edc1…`), `E4G2-reparations-A2.json` (D5-54, `810e8030…`), `E4G2-reparations-A2-D5-55.json` (D5-55,
    `e968a0e2…`). Il n'ouvre aucun référentiel et ne lance aucune JVM ; il refuse d'écrire sur une de ses entrées.
  - Il écrit `results/G2/E4G2-classement-v2.csv` et `.json`. Seules les 28 décisions de cause « reparation-puis-arbitrage » changent :
    - issue (a) : classe « trace insuffisante », statut « retenue (D5-54) », cause `arbitrage-efface-etape2`, fondement « D5-54, issue
      (a) » ;
    - issue (a3) : classe « trace insuffisante », statut « retenue (D5-55) », cause `arbitrage-efface-etape3`, fondement « D5-55, issue
      (a3) » ;
    - g14 `/1094` : classe et statut « à examiner », cause `a-examiner-D5-55` (sans espace : le champ des causes sépare les causes par des
      espaces), fondement « D5-55 : aucune issue ; lecture 6 de D5-51 non confirmée (D5-53) ».
    Chaque ligne garde sa classe, son statut, ses causes et ses fondements de D5-51 (colonnes `classeD551`, `statutClasseD551`,
    `causesD551`, `fondementsD551`) ; la colonne `ecart` vaut « D5-56 » pour les 28.
  - Contrôles, avec refus et aucune sortie s'ils échouent : empreintes des entrées ; mêmes 1 419 clés que D5-51 ; les 28 décisions de la
    cause, et elles seules, changent ; elles sont exactement celles des deux relectures ; les 8 (a) de D5-54 sont les 8 (a) de D5-55 ;
    issues 8 (a), 19 (a3), 1 sans issue, et celle-ci est g14 `/1094` ; ces 28 décisions sont « défaut de l'audit » dans D5-51 ; comptes de
    l'audit inchangés (par type, strate, conditions, classe de l'audit, référentiel) ; anciennes valeurs gardées ; entrées inchangées
    après l'écriture.
  - Le JSON donne les comptes avant et après (par classe, par statut, par cause, par type et classe), recalculés sur les lignes, l'écart
    par classe, les comptes de l'audit, les 28 changements et le verdict de D5-51, inchangé. Il ne reprend pas les autres agrégats du JSON
    de D5-51 (par cause et classe, par condition…) : le rapport d'E4G2 les recalculera sur le CSV v2.
  - `scripts/test_g2_e4_classement_v2.py` : 3 tests, sur des copies des entrées dans un dossier temporaire (les fichiers du dépôt ne sont
    jamais écrits, et un test le vérifie) ; vérification indépendante du nominal ; 6 cas de refus ; 5 contrôles éprouvés seuls ; 17
    versions faussées, toutes repérées (dont une ligne modifiée hors des 28, une empreinte d'entrée fausse, une écriture sur les fichiers
    de D5-51, des comptes recopiés au lieu d'être recalculés).
  - Sortie d'essai, hors du dépôt, avant le commit : CSV `faf18bc4…` (déterministe), contrôlée par la session principale avec un script
    indépendant.
- Impact sur la thèse : validation d'E4G2. Le rapport d'E4G2 lit le classement v2 ; les fichiers de D5-51 restent la trace du premier
  classement. Aucun compte de l'audit ni verdict ne change : « non confirmée », clause 1. Les deux décisions encore « à examiner » sont g13
  `/1308` (D5-51) et g14 `/1094` (D5-55). Les issues (a) et (a3) reposent sur l'ordre de création des racines et sur le code du
  prototype, (a3) en partie par élimination et fixée après la première relecture : à dire là où elles sont citées.
- Décision de l'auteur (12/11/2026, session « Couche Knowledge CWM », outil de question), en-tête « Commit v2 » :
  - Question : « Classement v2 des échecs d'E4G2 (D5-56), contrôlé : 1 419 clés inchangées, seules les 28 décisions A2 changent (27 en
    « trace insuffisante », g14 /1094 « à examiner »), anciennes valeurs gardées, fichiers de D5-51 intacts ; défaut de l'audit 255 → 227,
    trace insuffisante 892 → 919, à examiner 1 → 2 ; verdict inchangé. Comment commiter, puis fusionner dans g2 ? »
  - Réponse : « Deux commits, puis fusion (Recommended) ».
- Résultat (12/11/2026). Sorties produites au commit `0b59f9a`, arbre propre, sans corpus ni verrou (entrées commitées seulement).
  - `results/G2/E4G2-classement-v2.csv` (`faf18bc4…`, même empreinte que la sortie d'essai contrôlée) et `.json` (`e80942c0…`).
  - Fichiers de D5-51 inchangés : `E4G2-classement.csv` (`c11adf46…`) et `.json` (`b5a4edc1…`).
  - Contrôles : 1 419 clés identiques à D5-51 ; 28 lignes modifiées, aucune hors de la cause ; relectures concordantes ; comptes de
    l'audit inchangés.

  | Classe | D5-51 | v2 |
  |---|---|---|
  | trace insuffisante | 892 | 919 |
  | défaut de l'audit | 255 | 227 |
  | défaut de l'audit + trace insuffisante en J2-fort (P16) | 25 | 25 |
  | trace insuffisante en J2-fort (P16) | 196 | 196 |
  | trace insuffisante (P15) | 22 | 22 |
  | défaut du prototype | 19 | 19 |
  | trace insuffisante + trace insuffisante en J2-fort (P16) | 9 | 9 |
  | à examiner | 1 | 2 |
  | total | 1 419 | 1 419 |

  - Statuts : retenue (D5-51) 1 182 → 1 154 ; retenue (D5-54) 8 ; retenue (D5-55) 19 ; fixée 236 ; à examiner 1 → 2.
  - Causes : `reparation-puis-arbitrage` 28 → 0 ; `arbitrage-efface-etape2` 8 ; `arbitrage-efface-etape3` 19 ; `a-examiner-D5-55` 1.
  - Verdict inchangé : « non confirmée », clause 1.
  - Contrôle de la session principale, sur la sortie d'essai, par un script indépendant, contre `E4G2-classement.csv` et les deux
    relectures : 1 419 lignes avec les mêmes clés ; 28 lignes modifiées, toutes de la cause ; classe, statut et cause conformes aux issues
    de D5-54 et D5-55 ; anciennes valeurs gardées ; les (a) de D5-54 sont ceux de D5-55 ; défaut de l'audit 227, trace insuffisante 919,
    à examiner 2, autres classes inchangées.

## D5-57 — Q6u sous C1 d'E2G2v2, analyse a posteriori hors verdict (lot 3, D1)

- Élément du chapitre : critères gelés d'E2G2v2 (`docs/G2-criteres.md`), K2-qualité sur Q6u, C2 contre C0, plancher A/A ; D5-13
  (Q6u) ; `G2Q6uSets`, dont les conditions lues (C0, C2, C2v1 et A/A) sont un choix gelé.
- Constat : après le verdict de H2, l'évaluation de la thèse attend la question « le gain de H2 tient-il au filtre ontologique ou au
  seul ajout de prédictions ? ». Q6a est le même sous toutes les conditions ; Q6u passe de C0 à C2 ; Q6b est rapporté sous C1 et sous
  C2, sans test. Q6u n'est pas calculé sous C1, condition où les prédictions entrent sans le filtre de la réinjection contrôlée.
- Correction appliquée :
  - option `g2.q6uConditions` de `G2Q6uSets`, absente par défaut : sans elle, les conditions lues et le nom de la sortie sont ceux
    d'avant (test `G2Q6uSetsTest`) ; avec `C1`, le même calcul écrit `results/G2/<campagne>-Q6u-ensembles-C1.json`, qui nomme sa
    condition, et la sortie gelée n'est jamais réécrite ;
  - calcul sur les référentiels conservés de C1, sans relancer de campagne : E2G2v2 (S2, graines de données 10 à 14, cycles 9 à 16),
    et E2G2v2-S0 (S0, graines 0 à 4) ; contrôle, comme sous la campagne, sur les Q6a et Q6b que chaque exécution a enregistrés ;
  - `results/G2/rapport-Q6u-C1/generer_q6u_c1.py` vérifie que la sortie de C1 repose sur les mêmes cycles, inscriptions étiquetées et
    déductions que la sortie gelée, puis rapporte, de façon descriptive et sans test : Q6u par graine et moyenne sous C0, C1, C2, C2v1
    et A/A ; l'écart C2 − C1 par graine, en regard de l'écart C2 − A/A de même graine et du plancher A/A gelé de K2-qualité.
- Impact sur la thèse : hors verdict. Aucun critère, aucun statut ni aucun verdict ne change. L'analyse est faite après le verdict, à la
  suite de l'évaluation de la thèse, et le texte doit le dire là où il la cite (paragraphe hors verdict de la section de validation
  d'E2G2v2, annexe des protocoles).
- Décisions de l'auteur (12/11/2026) : demande D1 du lot 3, « Oui, lot 3 » (dossier des demandes au dépôt du lot 3, relayé par la
  session de la thèse) ; ordre de traitement, session « Couche Knowledge CWM », « Oui, cet ordre ».

## D5-58 — Illustration de la section 6.6 rejouée avec les corrections de la génération 2, dans une version à part du simulateur (lot 3, D4)

- Élément du chapitre : section 6.6 (illustration chiffrée, profils hypothétiques) ; `spec/simulateur-reference/simuler.py` ;
  C6-1 (coût à trois composantes), C6-2 (maintenance imputée au budget), C6-3 (position unique), C6-7 (utilité à validation
  différée) de `spec/corrections-g2.md` ; règle 19.
- Constat : l'illustration a été calculée avec les règles de la génération 1, alors que le chapitre énonce les règles corrigées. Le
  simulateur de référence n'a ni coût à trois composantes, ni maintenance imputée au budget, ni indice à validation différée ; sa
  position dans la chaîne est déjà unique. Ces trois corrections demandent des entrées que les profils hypothétiques n'ont pas.
- Correction appliquée :
  - `results/G2/illustration-ch6-g2/simuler_g2.py`, version à part : la référence n'est pas modifiée et reste celle de la
    génération 1. Mêmes profils, séries du capteur, indicateurs de réglage et paramètres ;
  - hypothèses nouvelles, choisies par l'auteur : coûts totaux gardés, avec des composantes illustratives (a_L = a_V = a_J = 1, parts
    d'apprentissage, de tests et de justifications par stratégie) ; M_t = 0,10·B à chaque cycle, M̄_t actualisée avec γ_t ;
    w_val = 0,3 et D = 3, C_val(s, u) égale à la cohérence hypothétique de s au cycle u ;
  - test `test_simuler_g2.py` : sans maintenance et avec w_val = 0, la version redonne les 26 macros de la référence, rejouée en
    mémoire sans rien écrire dans `spec/` ; la référence rejouée redonne elle-même les macros que la thèse emploie.
- Effet : 11 macros changent de valeur, `GvCoutGouv` (9,20 → 8,70), `GvExecUn` (7 → 8), `GvApresUn` (3 → 4), `GvExecTrois`
  (9 → 10), `GvAvantTrois` (4 → 5), `GvExecQuatre` (7 → 6), `GvApresQuatre` (4 → 3), `GvExecCinq` (9 → 8), `GvApresCinq` (5 → 4),
  `GvExecSix` (5 → 4), `GvAvantSix` (3 → 2) ; 5 sont nouvelles (maintenance, budget des stratégies, w_val, délai) ; le cycle de
  l'alarme, le durcissement et le relâchement ne changent pas. Liste dans `generated/macros-changees.json`.
- Impact sur la thèse : section 6.6. Les phrases qui emploient des macros restent vraies avec les nouvelles valeurs. Le sens change
  dans deux passages écrits en clair, qui reviennent à l'auteur (règle 11) :
  - le paragraphe « La dérive » (6.6.2) : au cycle de la dérive, s4 n'est plus exécutée, ce sont s1 et s6 qui voient leur couverture
    pondérée augmenter ; la meilleure utilité du cycle est celle de s5 ; s2 et s6 sont réessayées deux cycles plus tard, et non au
    cycle suivant ;
  - la première phrase de « L'exploration provoquée par la dérive n'est pas dirigée » (6.6.3) : le réessai de s2 a lieu au cycle 8,
    et non au cycle qui suit l'alarme. Ce second passage a été relevé par la session de la thèse, après le commit de cet écart.
  Les deux passages ont été corrigés dans la thèse sur décision de l'auteur (« Oui, les corriger », relayé par la session de la
  thèse). Les valeurs illustratives ne sont pas des cibles (règle 19).
- Corrections de la version G2, après son premier commit (aucune valeur ne change) :
  - noms de concepts sans accents dans les tableaux des hypothèses et du capteur (`EtudiantASuivre`, `EtudiantActif`,
    `EvaluationEchouee`, `Etudiant`), selon la convention de la thèse ; la référence de `spec/` les accentue, et la version qui les
    a recopiés allait contre la convention ; signalé par la session de la thèse ;
  - évaluations écrites dans l'ordre du catalogue : la référence parcourt un ensemble de chaînes, dont l'ordre dépend du hachage
    aléatoire de Python, si bien que les lignes du tableau des évaluations changeaient d'ordre d'une exécution à l'autre ; la version
    G2 donne maintenant les mêmes sorties sous trois graines de hachage différentes. La référence garde ce défaut, sans effet sur ses
    valeurs.
- Décisions de l'auteur (12/11/2026) : « Profils hypothétiques (Recommandé) » (lot 3, relayé par la session de la thèse) ; dans la
  session « Couche Knowledge CWM », outil de question : « Garder les coûts totaux (Recommended) », « Faible et stable
  (Recommended) », « w_val = 0,3, C_val = cohérence (Recommended) ».

## D5-59 — Illustration de la section 5.6 rejouée avec la génération 2 : fenêtres, cycles 1 à 4, neuf stratégies, θ par famille, source réutilisée (lot 3, D4)

- Élément du chapitre : §5.6 (situation de départ du §5.6.1, déroulé du §5.6.2, tableaux `tab-e2-deroule` et
  `tab-e2-deroule-contenus`, macros `\RinjIl…` d'E2.6) ; algorithme 1 corrigé et politique P_θ (déf. 5.5), θ par famille ;
  `outils/manchester_dl.py` de la thèse.
- Constat : l'illustration a été mesurée par E2.6 (`E26Illustration`) avec l'algorithme de la génération 1 : quatre stratégies s1 à s4,
  θ0 commun à toutes les familles, un cycle par présentation (2013B, 2013J), graine 0. Le chapitre énonce désormais l'algorithme
  corrigé. Sous le lanceur des campagnes de la génération 2 (E3Run sans gouvernance) :
  - un cycle est une fenêtre (quatre par présentation), et non une présentation ;
  - neuf stratégies (s1a, s1b, s2, s3, s4a, s4b, s5, s6a, s6b) au lieu de quatre ;
  - θ par famille : cinq politiques (logique, structurelle, statistique, correspondance, assertion), chacune avec ses seuils ;
  - s1 et s4 n'ont de candidats qu'à partir du cycle 3 : sur les cycles 1 et 2, ni k_b ni k_c.
- Correction appliquée :
  - aucun run nouveau : l'exécution C2 d'E2G2v2-S0 (S0, M0, graine 0 ; lots C, O, Q, B, R, A, D, M ; HermiT seul ; ontologie v2 ;
    traces) est relue en lecture seule. Référentiel `runs-E2G2v2-S0-C2/S0-M0-g0.xmi.gz`, empreinte SHA-256 `f08a9e3f…` contrôlée
    avant et après la lecture et égale à celle du run ; sortie du run `results/G2/E2G2v2-S0/C2/S0-M0-g0.json` (`d5d2e0c3…`) ;
  - outil `scripts/g2_illustration_ch5.py` (lecture des décisions enregistrées, sans rejeu de P_θ ni de l'algorithme 1 ; contenus
    rendus en syntaxe de Manchester, comme `Repository.render` ; décomptes confrontés à ceux de la sortie du run, concordants à chaque
    cycle ; lecture sous le verrou de la machine, en créneau) et son test (`scripts/test_g2_illustration_ch5.py`, 16 cas, 27 versions
    faussées toutes détectées) ; l'outil est commité d'abord, puis la sortie est extraite à nouveau en arbre propre et commitée à
    part (décision « Commit §5.6 » ci-dessous) ;
  - tableau du déroulé en `tabularx` sur `\linewidth`, dernière colonne X, `\footnotesize`, `\tabcolsep` de 4 pt : la première version
    (`\small`, dernière colonne de 3,6 cm) débordait de 11,6 pt dans la thèse ; les trois tableaux compilent sans boîte trop pleine
    avec la géométrie de la thèse ;
  - cycles 1 à 4, c'est-à-dire les quatre fenêtres de 2013B, au lieu de deux cycles : le cycle 1 part d'un référentiel sans
    connaissance acquise, comme au §5.6.1, et les quatre candidats y sont à leur première observation ;
  - sorties dans `results/G2/illustration-ch5-g2/` : `tab-deroule-g2.tex` (déroulé réduit aux représentants, k_a à k_d et un candidat
    de s5 et de s6), `tab-decompte-g2.tex` (toutes les décisions, par stratégie et par cycle, et le statut des objets à la fin du
    cycle 4), `tab-contenus-g2.tex`, `chiffres-illustration-g2.tex` (macros `\RinjIlDeux…`, sans date ni commit), `deroule.json`,
    `representativite.md`, `MANIFESTE.json` ; note écrite `NOTE-candidats.md`.
- Lectures de l'outil :
  1. un représentant est l'objet de la stratégie observé le plus tôt et, à égalité, de plus grande qualité à sa première
     observation ; k_a est le candidat de s2 rejeté pour conflit avec le domaine ;
  2. la famille d'une décision est celle de sa politique (`theta2-<famille>`) ;
  3. motif d'une quarantaine : « stabilité » si la qualité atteint le seuil d'acceptation de la politique de la décision,
     « qualité » sinon, comme le tableau d'E2.6 ;
  4. les actions de réinjection ne portent pas de cycle : elles sont datées par l'ordre de création des objets racines. Une action
     appliquée est supprimée quand son support est retiré ; douze objets confirmés pendant les cycles 1 à 4 sont retirés plus tard,
     si bien que le décompte des actions appliquées n'est pas sûr : `\RinjIlDeuxActionsAppliquees` n'est pas définie ;
  5. `\RinjIlDeuxRetraits` est le nombre d'objets confirmés au dernier cycle retenu (le cycle 4) ; la restitution de l'état après
     leur retrait n'est pas vérifiée (E2.6 faisait le retrait ; les traces ne le permettent pas) ;
  6. `\RinjIlRaffine` et `\RinjIlPbSatisfiable` (raisonneur) ne sont pas rejoués ; la cohérence de O^act se lit dans Q1 de la sortie
     du run, vraie à chaque cycle ;
  7. les qualités de k_b et de k_c sont celles de leurs deux premières observations (cycles 3 et 4), et non des cycles 1 et 2 ;
  8. un ensemble de prédictions de s6 est résumé par classe dans le tableau des contenus (« assertions : N × Type C ») ; le contenu
     complet reste dans `deroule.json`.
- Effet :
  - k_a : même axiome (α5), rejeté pour conflit avec le domaine au cycle 1, puis réobservé sans test aux cycles 2 à 4 ; même demande de
    changement ; la justification devient {k_a, β2, β3, `rattacheA Domain Programme`}, l'axiome de domaine de l'ontologie v2
    remplaçant β1 ; sa qualité est plus basse qu'en E2.6 (`\RinjIlDeuxKaQualite`) ;
  - k_b : même définition (s4a-3-1), mais elle reste en quarantaine pour qualité aux cycles 3 et 4, sous le seuil de la famille
    logique ; elle n'est pas confirmée ;
  - k_c : sous le lot R, s1 produit des règles à exceptions, de la famille statistique, et non une inclusion logique ; la première
    (s1a-3-1) est confirmée au cycle 4 ;
  - k_d : même sort qu'en E2.6 (quarantaine au cycle 1, confirmé au cycle 2) ; un descripteur de qualité trop basse est rejeté dès
    le cycle 1 ;
  - s5 (correspondances) et s6 (ensembles de prédictions) sont nouvelles.
- `outils/manchester_dl.py` devra prendre en charge : les fichiers de `results/G2/illustration-ch5-g2/` et leur manifeste
  (`MANIFESTE.json`, liste « fichiers ») ; les macros `\RinjIlDeuxKa`, `\RinjIlDeuxKaJustification` et `\RinjIlDeuxKb` ; l'axiome de
  domaine `rattacheA Domain Programme` dans la justification de k_a ; les contenus à laisser tels quels, comme les descripteurs de s3 :
  règles de s1 (`statistique regle:…`, dont `\RinjIlDeuxKc`), correspondances de s5 (`correspondance … -> …`), résumés d'assertions
  de s6 (`assertions : N × Type C`).
- Impact sur la thèse : §5.6. Paramètres du §5.6.1 (stratégies, θ par famille, fenêtres) ; « Deux cycles » devient quatre cycles ;
  tableaux et macros remplacés ; phrases sur k_b (confirmé en génération 1, en quarantaine ici), sur k_c (règle d'inclusion en
  quarantaine, devenue règle à exceptions confirmée), sur la justification de k_a, sur le rejet des descripteurs de faible qualité,
  sur la réversibilité vérifiée et sur le raffinement de `EtudiantASuivre`. Les phrases dont le sens change reviennent à l'auteur
  (règle 11) ; la consigne « À rejouer en génération 2 » peut être levée.
- Décisions de l'auteur (12/11/2026) :
  - registre, ligne 269, en-tête « Rejeu §5.6 » : « Rejeu de l'illustration du §5.6 (E2.6) avec le code de la génération 2 : le
    lanceur d'E2.6 applique les lots mais garde θ0 et la politique de la génération 1 ; seul le lanceur des campagnes (E3Run)
    applique tout l'algorithme corrigé. Comment rejouer ? » Réponse : « Lanceur des campagnes (Recommended) » ;
  - registre, ligne 277 : « Je fais le §5.6 ici, à partir du référentiel conservé d'E2G2v2 ? » Boutons « Oui, ici » et « Confier à
    Solutions E3 ». Réponse : « Confier à Solutions E3 » ;
  - registre, ligne 282, outil de question, en-tête « Cycles §5.6 » : « Rejeu du §5.6 sur l'exécution C2 d'E2G2v2 (S0, graine 0) : un
    cycle y est une fenêtre, et s1 et s4 n'ont de candidats qu'à partir du cycle 3. Sur les cycles 1 et 2, on voit k_a (même axiome,
    rejeté pour conflit, justification changée) et k_d (quarantaine puis confirmé), mais ni k_b ni k_c. Quels cycles montrer ? »
    Réponse : « Cycles 1 à 4 (Recommended) », soit « Toute la présentation 2013B, départ sans connaissance acquise comme au §5.6.1 ;
    les quatre candidats à leur première observation. Les sorts changent : k_b (s4) reste en quarantaine, k_c (s1, devenu règle à
    exceptions) est confirmé. 126 décisions : tableau réduit aux représentants, avec un décompte par stratégie. » ;
  - session principale, outil de question, en-tête « Classe D5-59 » : réponse « Lecture (Recommended) » ; texte relayé : « Il change
    ce que le §5.6 dit du déroulé, sans toucher aucun critère ni verdict, et n'est pas douteux, puisque les valeurs viennent d'une
    exécution réelle. » (à inscrire au registre) ;
  - session principale, outil de question, en-tête « Commit §5.6 » : réponse « Code d'abord, puis réextraire (Recommended) », soit
    « Commit de l'outil, des tests et de D5-59 sur sa branche, remise à jour sur g2 ; nouvelle extraction d'une minute en arbre
    propre ; commit des sorties ; fusion dans g2. Comme pour D1. » (à inscrire au registre).

## D5-60 — Lot H2-A : sept réanalyses a posteriori de H2, hors verdict, sur les sorties conservées d'E2G2v2 et d'E2G2v2-S0

- Élément du chapitre : H2 et ses critères gelés (`docs/G2-criteres.md`, `docs/G2-criteres-v2.md`) ; K2-qualité (Q6u, C2 contre C0,
  plancher A/A), K2-règles (Q6r), K2-sûreté, K2-plans (Wp-02) ; D5-13 (Q6u) ; D5-57 (Q6u sous C1).
- Constat : une recommandation externe pour renforcer H2, relue par l'auteur, propose des réanalyses des sorties conservées : non-
  infériorité de C2 face à C1, Q6u des ablations, décomposition de Q6u et repère trivial, gain par module, règles confirmées et taux
  de base, témoin A/A cycle par cycle, plans de Wp-02. Ces analyses n'étaient pas prévues par les critères gelés. Une partie a déjà
  été vue avant tout plan :
  - par l'exploration de la rédaction, sur S2 : le repère trivial, la précision et le rappel de C0 et de C2, l'explication du témoin
    A/A et le gain C2 − C0 par module ;
  - par la session principale, pour la demande A2 : les états d'A/A sans prédiction confirmée ;
  - dans la thèse : les écarts C2 − C1 de Q6u par graine (D5-57), les indicateurs par condition, Q6r, K2-sûreté et K2-plans par
    requête.
- Correction appliquée :
  - plan d'analyse `docs/G2-plan-H2A.md`, commité seul avec cet écart, avant tout calcul : définitions, procédures, marge de P1,
    contrôles d'entrée, sorties ; il n'est plus modifié ensuite ;
  - analyses descriptives, hors verdict, sans exécution nouvelle : seules les sorties et les référentiels conservés des deux
    campagnes sont lus, en lecture seule, empreintes contrôlées ; données de 2014 seulement (cycles évalués 9, 10, 11, 13, 14, 15) ;
  - la marge de non-infériorité de P1 est la valeur absolue du plancher A/A gelé de K2-qualité de chaque jeu, proposée par le plan
    après lecture des données de 2014. Ce plancher est négatif sur S0 : 0,009554602822511948 sur S2, −0,007830003537027164 sur S0. Le
    critère gelé le compare en valeur absolue (D5-27, lecture 2) ; il n'a pas été gelé comme marge de non-infériorité, et ce choix
    est fait après coup ;
  - P7 n'est pas faisable : les plans conservés ne gardent que des résumés par requête ; l'item passe au lot H2-B.
- Impact sur la thèse : une sous-section « Réanalyses a posteriori (hors verdict) » au chapitre de H2, avec les tableaux de P1, P3 et
  P6 et une figure du gain par module ; le reste en annexe ; les nouveaux indicateurs au tableau des indicateurs de la génération 2.
  Aucun verdict ne change. Les lectures, dont celle du repère trivial au-dessus de C0, reviennent à l'auteur.
- Décisions de l'auteur (13/11/2026) :
  - « Lot H2-A d'abord », en réponse à « Quel lot lancer ? », après l'analyse de la recommandation externe
    (`Amélioration/recommandations-h2-analyse-2026-11-13.md` du dossier de la thèse), relayée par la rédaction ;
  - marge de P1 : l'auteur a d'abord répondu « Valeur absolue (Recommandé) » à la rédaction, puis « Le plan décidera », de
    préférence à cette réponse (registre, lignes 300 et 301) ; le plan propose donc la valeur absolue, et l'auteur la valide ou la
    refuse en accordant le commit du plan.

## D5-61 — Plancher A/A de Q6u sous C1 écrit avec son signe, et phrase des rapports d'E2G2v2 sur ce plancher

- Élément du chapitre : K2-qualité, plancher A/A gelé, lu comme Δ > |Δ(C2 − A/A)| par le script de verdict (D5-27, lecture 2) ;
  D5-57 (Q6u sous C1) : `results/G2/rapport-Q6u-C1/generer_q6u_c1.py`, macros `\RinjDeuxQsixuPlancherGele` et
  `\RinjDeuxSzeroQsixuPlancherGele`, champ `plancherGele` de `results/G2/E2G2v2-Q6u-C1.json` ; phrase de
  `results/G2/rapport-E2G2v2/generer_rapport_e2g2v2.py` dans `RAPPORT-E2G2v2.md` et `RAPPORT-E2G2v2-S0.md`.
- Constat : le critère gelé compare Δ à la valeur absolue de l'écart moyen signé de C2 contre A/A. Sur S0, cet écart est négatif
  (−0,007830003537027164). `generer_q6u_c1.py` écrivait l'écart signé sous le nom « plancher gelé », soit −0,0078 pour la macro de
  S0, alors que ses comparaisons prenaient bien la valeur absolue. Le générateur des rapports d'E2G2v2 écrivait « plancher (moyenne
  des écarts signés) » devant la valeur absolue. Relevé par la coordination et la rédaction pendant la préparation du lot H2-A
  (D5-60). La macro de S0 n'est citée nulle part dans la thèse ; celle de S2 est positive, et la phrase n'est dans aucun fichier
  inclus par la thèse.
- Correction appliquée :
  - `generer_q6u_c1.py` : le plancher gelé est la valeur absolue, sous le même nom de macro et de champ ; l'écart signé est gardé
    sous `ecartC2contreAAGeleSigne` ; le décompte des graines au-dessus du plancher ne change pas ; un test de plus ;
  - `generer_rapport_e2g2v2.py` : « plancher (valeur absolue de la moyenne des écarts signés) » ;
  - régénération en arbre propre de Q6u sous C1 et des rapports d'E2G2v2 et d'E2G2v2-S0. Celle de S0 reprend aussi la césure de
    l'en-tête « Invalidations » de `tab-e2g2v2-s0-indicateurs.tex`, appliquée au générateur au lot 3 (D6) sans que les sorties de S0
    aient été régénérées depuis.
- Impact sur la thèse : aucun résultat, critère ni verdict ne change. `\RinjDeuxSzeroQsixuPlancherGele` passe de −0,0078 à 0,0078,
  sans être citée. Le tableau des indicateurs de S0 gagne la césure d'en-tête. La rédaction a aligné ses phrases sur la lecture
  gelée du plancher (registre, ligne 304).
- Décision de l'auteur (13/11/2026) : à la question « Je prépare D5-61, la macro de Q6u sous C1, avec la réextraction des manifestes
  d'E3G2 et de Q6u sous C1 ? », « Oui, préparer ».

## D5-62 — État de l'arbre lu avant l'écriture des sorties dans le manifeste du générateur d'E3G2

- Élément du chapitre : reproductibilité des sorties (annexe de reproductibilité) ; champ `arbreModifie` de
  `results/G2/rapport-E3G2/generated/MANIFESTE.json`, écrit par `results/G2/rapport-E3G2/generer_rapport_e3g2.py`. Même défaut
  que celui corrigé pour H2-A pendant D5-60.
- Constat : le générateur d'E3G2 lisait la version du code et l'état de l'arbre (`git status --porcelain`) après avoir écrit ses
  sorties. Une sortie qui change comptait donc elle-même comme modification, et le manifeste indiquait un arbre modifié pour une
  génération partie d'un arbre propre. Relevé pendant D5-61 : sur l'arbre propre de 4627ad1, les sorties étaient identiques et le
  manifeste indiquait bien un arbre propre ; le défaut n'a pas joué sur cette génération. Le manifeste antérieur indiquait un
  arbre modifié ; on ne peut pas dire, d'après lui seul, si ce défaut en était la cause. Les autres générateurs de `results/G2`
  qui enregistrent l'état de l'arbre ont été relus : Q6u sous C1 et H2-A le lisent avant d'écrire ; E4G2 le lit après, mais en
  excluant `results/`, où sont toutes ses sorties ; E2G2v2 et le tableau des écarts n'enregistrent pas cet état.
- Correction appliquée :
  - `generer_rapport_e3g2.py` : version du code et état de l'arbre lus au début de `main`, avant toute écriture, comme pour
    H2-A ; docstring complétée ; aucun calcul ne change ;
  - `test_generer_rapport_e3g2.py` : test `test_etat_de_l_arbre_lu_avant_les_ecritures`, qui exécute `main` sur les entrées
    réelles avec l'écriture et git remplacés, sans rien écrire. Il vérifie que l'état est lu avant la première écriture et que le
    manifeste est écrit en dernier. Il échoue sur l'ancien code, où l'état est lu après 19 écritures, et passe sur le nouveau ;
    19 tests réussis ;
  - essai à blanc : sorties d'E3G2 identiques, seul le manifeste change ; régénération en arbre propre après le commit.
- Impact sur la thèse : aucun. Aucune sortie d'E3G2 ne change, et le manifeste n'est pas inclus dans la thèse.
- Décision de l'auteur (13/11/2026) : à la question « Je corrige aussi la lecture de l'état de l'arbre dans le générateur
  d'E3G2, en écart D5-62 ? », « Oui, préparer ».

## D5-63 — Lot H2-B : quatre campagnes complémentaires sur H2, hors verdict, à critères fixés d'avance

- Élément du chapitre : H2 et ses critères gelés (`docs/G2-criteres.md`, `docs/G2-criteres-v2.md`) ; tests de la définition 5.4,
  politique P_θ (définition 5.5), algorithme 1 et exemple 5.1 ; K2-sûreté, K2-qualité et son plancher A/A, K2-plans (Wp-02),
  K2-temps (descriptif) ; item P7 de H2-A (D5-60).
- Constat : la recommandation externe analysée par l'auteur (`Amélioration/recommandations-h2-analyse-2026-11-13.md` du dossier de
  la thèse, recommandations 2.1, 2.2 a, 2.3 et 2.4) propose quatre campagnes que les critères gelés ne prévoyaient pas : une banque
  de candidats fautifs, la sûreté ne reposant que sur un conflit (`s2-1-1`) ; les temps de réponse et Wp-02 nœud par nœud sur
  PostgreSQL ; une condition où s6 ne reçoit aucune connaissance confirmée ; des répliques du témoin A/A. Les données de 2014 de
  ces jeux ont déjà été lues. Le relevé du dépôt fait pour le projet de critères montre aussi que :
  - l'état complet de la porte à la fin d'un cycle n'est pas reconstructible depuis un référentiel ; O^act(t) et A_{t+1} le sont ;
  - sous la génération 2, aucune contrainte en monde clos n'intervient dans la porte (part de lignes refusées toujours nulle,
    `E3Run.java:539-541`) ; le motif `dataConflict` vient du seul test (V2e), en monde ouvert ;
  - un candidat nouveau n'est confirmé qu'après r observations : le critère « aucun fautif confirmé » serait tenu d'avance ;
  - aucune prédiction confirmée n'est présente à la fin du cycle 8 : dans les dix référentiels de C2, la cascade rétrograde au
    cycle 8 tous les lots confirmés au cycle 7, quand la règle `s1a-4-4` de leur fond est invalidée (96 rétrogradations) ;
  - quatre des cinq requêtes de K2-plans ne lisent que des tables identiques d'une graine à l'autre et sur S0 ; seule Wp-01 lit
    `studentvle`, que la dérive de S2 modifie ;
  - s6 reçoit des règles à exceptions à 9 cycles sur 16, sur S2 comme sur S0 ;
  - le suffixe de réplique `-r1` est écrit en dur dans le script de campagne et dans trois lecteurs ;
  - aucun temps n'a été mesuré sur les cinq requêtes de K2-plans, et aucun plan brut n'est conservé.
- Correction appliquée :
  - projet de critères `docs/G2-criteres-H2B.md`, soumis à l'auteur avant tout code, gelé par l'auteur après un essai à blanc sur
    2013, puis commité seul avant toute campagne ;
  - campagnes hors verdict : B1 (banque de fautifs), B2 (temps et Wp-02), B3 (sans variables acquises), B4 (répliques A/A) ;
  - ajustements à la demande de la rédaction, dits dans le projet : B1 éprouve la fonction de décision de la porte sur des
    candidats supposés stables (n_t = r, qualité 1), sur 20 états (fin des cycles 8 et 12) ; la détection est un motif de conflit,
    quel que soit le statut ; F2 est scindé selon le test qui l'arrête ; F3 est restreint aux contradictions visibles par une
    disjonction, le reste étant rapporté avec F5 ; F4 n'est construit qu'aux états du cycle 12 et attend le statut `tentative` ;
    les fautifs ne sont retenus qu'avec un témoin de fausseté vérifié, et un valide ou un F5 en conflit est classé par une règle
    fixée d'avance, sa justification étant revérifiée seule ; B2 mesure des unités distinctes (requête, présentation, données
    lues), son critère porte sur les deux présentations, S0 n'a pas de lecture séparée, une lecture « effets opposés selon la
    présentation » est ajoutée, et N est fixé à l'essai par une règle écrite ; B3 coupe l'entrée de s6 par
    l'option `g2.sansVariablesAcquises`, enregistrée dans le référentiel, avec la conséquence que la cascade n'a plus rien à
    retirer, alors qu'elle agit au cycle 8 sous C2 ; B4 corrige le nommage des répliques ;
  - le projet intègre la relecture de la rédaction : compte des fautifs, unités de B2, règle de classement des valides, F4 à
    l'essai à blanc, cascades comptées ;
  - options désactivées par défaut, non-régression sur C2, sources en lecture seule avec empreintes, verrou de la machine.
- Impact sur la thèse : une sous-section « Campagnes complémentaires (hors verdict) » au chapitre de H2, le catalogue de la banque,
  les temps par requête et Wp-02 nœud par nœud en annexe, les nouveaux indicateurs au tableau des indicateurs de la génération 2.
  Aucun critère ni verdict de H2 ne change. Les lectures reviennent à l'auteur.
- Décisions de l'auteur (13/11/2026), relayées par la rédaction :
  - « Oui, H2-B », en réponse à « Préparer les critères du lot H2-B ? » ;
  - périmètre : « Banque de fautifs, Temps et Wp-02, Condition sans B, Répliques A/A » ;
  - jeux : « S2 et S0 » ;
  - sans B : « Variables seules (Recommandé) » ;
  - temps : « Critère gelé (Recommandé) ».
- Validation du projet (14/11/2026) : à la question « Je commite le projet de critères H2-B révisé et l'écart D5-63 ? »,
  « Oui, commiter ». Le projet est commité tel quel, sans Openllet pour revérifier les justifications, comme il le proposait par
  défaut (D5-18). Il n'est pas gelé : le gel suit l'essai à blanc sur 2013.
- Essai à blanc et gel (14/11/2026) : essai à blanc sur 2013 (sorties au commit 662705a), avec un second passage de B2 à 300 blocs,
  à la question « Je mesure B2 sur 300 blocs, en 2013, avant de vous proposer le gel ? », « Oui, 300 blocs » ; critères gelés et
  commités seuls (7e9dd04), à la question « Je gèle les critères H2-B et les commite seuls ? », « Oui, geler ». Les corrections du
  gel sont listées au §11 des critères : « F3 hors portée » construite, conflit « fondé » en mode mêlé, N = 300 blocs pour B2,
  portes mutantes corrigées, durées et ordre des campagnes.

## D5-64 — Lot H2-B : banc B1 de S2 arrêté par un manque de mémoire, relancé seul avec plus de mémoire

- Élément du chapitre : §9 de `docs/G2-criteres-H2B.md`, gelé au commit 7e9dd04 : « B1 sur S2 et sur S0 en parallèle, deux JVM,
  environ 5 h » ; B1 (§3), banc `G2H2bGate`.
- Constat : les deux bancs de B1 ont été lancés le 14/11/2026 à 16 h 35, sur le commit 8f76076, en parallèle, chacun avec un tas de
  3 Go. Il y avait alors 7,45 Go de mémoire libre ; il n'en restait que 0,6 Go vers 21 h 30. Le banc de S2 s'est arrêté le 15/11 vers
  minuit sur `java.lang.OutOfMemoryError: Java heap space`, dans `DualOracle.quickXplain`, pendant le calcul d'une justification. Il
  était sur son dixième et dernier état, la graine 14 à la fin du cycle 12. Le banc n'écrit sa sortie qu'à la fin : ses neuf états
  faits sont perdus. Le banc de S0 a fini normalement, à 0 h 43.
- Correction appliquée :
  - la chaîne de lancement est arrêtée sans toucher au banc de S0, pour que B3 et B4 ne partent pas sans l'accord de l'auteur ;
  - le banc de S2 est relancé seul, avec un tas de 5 Go, sur le même commit et les mêmes entrées, du 15/11 à 0 h 44 à 4 h 32. Sa
    sortie est écrite : 10 états, aucun témoin refusé, empreintes des référentiels inchangées. Le banc est déterministe : la graine
    de tirage est fixée, et la taille du tas n'entre dans aucun calcul ;
  - B2 a suivi, sur 300 blocs, puis le verrou a été rendu ; rien d'autre n'a été lancé. Le journal de la première exécution est gardé
    hors du dépôt.
- Impact sur la thèse : aucun. Les sorties de B1 sont celles de deux exécutions complètes, sur le code et les critères gelés. Leçon
  pour la suite : un banc de B1 par JVM, avec au moins 5 Go de tas, ou une sortie écrite état par état.
- Décision de l'auteur (15/11/2026), avant la relance : « Me demander avant de lancer B3 et B4, il se peut qu'après B2 nous aurons un
  temps d'arrêt et nous reprendrons quelques après. Donc se préparer pour cette éventualité ». La relance de S2 fait partie de B1,
  accordé par « Oui, lancer ».

## D5-65 — Lot H2-B, P7 : q-error de Wp-02 nœud par nœud calculée par boucle, comme pour K2-plans

- Élément du chapitre : §4.4 de `docs/G2-criteres-H2B.md`, gelé au commit 7e9dd04 : « Pour chaque nœud : lignes estimées
  (`Plan Rows`), lignes observées (`Actual Rows` × `Actual Loops`), q-error. »
- Constat : PostgreSQL donne `Plan Rows` par boucle et `Actual Rows` en moyenne par boucle. Le texte gelé compare donc un total sur les
  boucles à une estimation par boucle. Sur le côté intérieur d'une boucle imbriquée, la q-error est gonflée du nombre de boucles. La
  rédaction l'a relevé sur les sorties de B2 : en 2014B, l'Index Scan sur `studentassessment` donne 141 au lieu de 1,0, et le Memoize
  61 au lieu de 1,1. `G2Plans`, K2-plans et les q-errors de la mesure de B2 (`qerreursMax`) comparent des valeurs par boucle.
- Correction appliquée : dans `results/G2/rapport-H2B/generer_h2b.py`, la q-error d'un nœud compare `Plan Rows` à `Actual Rows`, par
  boucle, les effectifs étant ramenés à 1 au moins. Les totaux sur les boucles (× `Actual Loops`) sont gardés à titre descriptif, et les
  nœuds sont rangés dans l'ordre du plan. Avec cette convention, la q-error maximale de Wp-02 égale celle de `qerreursMax` : 14,10 et
  20,14 en 2014B, 10,19 et 14,82 en 2014J. Un test vérifie qu'un nœud intérieur de 70 boucles exactes a une q-error de 1.
- Impact sur la thèse : seulement le tableau de Wp-02 nœud par nœud et les macros de sa q-error, qui sont descriptifs. Aucun critère ni
  verdict ne change.
- Décision de l'auteur (15/11/2026), relayée par la rédaction : « Analyser B1 et B2, rapporter l'expérimentation et les résultats e
  latex et intégrer dans la thèse ». La convention est soumise à l'auteur avec le commit du générateur.

## D5-66 — E4G2 : note des mutants non détectés sans leur référentiel, lue comme une répétition

- Élément du chapitre : note du tableau `tab-e4g2-mutations` (volet c d'E4G2), produite par
  `results/G2/rapport-E4G2/generer_rapport_e4g2.py`.
- Constat : la note liste les trois mutants non détectés, classés après l'exécution selon D5-47. Deux sont des mutants X21 de même
  mutation, `validityShare` de 0,0 à 0,1, avec le même classement. Ils portent sur deux référentiels distincts,
  `E3G2-sansV_S0-M4-g0` et `E3G2-sansV_S4-M4-g1`. La note ne nommait pas le référentiel : les deux lignes étaient identiques et se
  lisaient comme une répétition. Le manuel complet de la thèse l'a relevé, au point 26 de la liste des incohérences.
- Correction appliquée : le générateur nomme le référentiel de chaque mutant non détecté, lu dans son nom
  (`<référentiel>__<opérateur>-<rang>`). Il regroupe les mutants de même mutation et de même classement, avec leur nombre. Il s'arrête
  si un nom ne donne pas de référentiel. Les éléments de la liste sont séparés par « ; » avec l'espace française. Deux tests
  s'ajoutent à l'épreuve : un sur les données réelles, un sur un nom illisible. Sur les mêmes entrées, la comparaison des sorties
  avant et après donne les mêmes macros, le même rapport et les mêmes tableaux, sauf la ligne de la note.
- Impact sur la thèse : la note du tableau des mutants du chapitre 11. Aucune valeur, aucun critère ni verdict ne change.
- Décision de l'auteur (17/11/2026) : à la question « Appliquer mes deux propositions pour les points 15 et 26 ? », réponse
  « Oui, les deux ». La proposition du point 26 était de corriger le générateur d'E4G2 pour nommer le référentiel de chaque mutant,
  de régénérer après la campagne B3 et B4, de vérifier que seule la note change et de déclarer l'écart D5-66.

## D5-67 — Lot H2-B, B4 : descriptifs du levier et des cycles « tout ou rien » ajoutés au générateur, rapport de q-error des répliques non rapporté

- Élément du chapitre : §6.2 de `docs/G2-criteres-H2B.md`, gelé au commit 7e9dd04 : « Par graine et cycle évalué : cycles où A/A_r
  ne confirme aucun lot de prédictions (cycles « tout ou rien ») » ; « Par état de K2-plans de la réplique : la statistique conjointe
  est-elle appliquée ? Si oui, son rapport de q-error, mesuré comme `G2Plans.java`. Fréquence du levier sur six graines
  d'apprentissage par graine de données (C2 et cinq A/A) » ; « fréquence des cycles « tout ou rien » et fréquence du levier :
  descriptifs ».
- Constat : les sorties générées au commit a6160ed donnaient, exécution par exécution, les cycles « tout ou rien » et le levier des
  seules conditions de la campagne H2-B, sans macro qui les résume. C2 et le témoin A/A r = 1 de la campagne gelée n'y étaient pas
  lus. La rédaction l'a relevé en intégrant B3 et B4 dans la thèse. Le rapport de q-error des répliques n'a pas été mesuré :
  `scripts/G2Plans.java` ne lit que C0, C2 et A/A r = 1, avec le suffixe `-r1` écrit en dur, et la correction de nommage du §6.1
  ne le citait pas.
- Correction appliquée : `results/G2/rapport-H2B/generer_h2b.py` lit aussi C2 et A/A r = 1 de la campagne gelée. Il écrit, par jeu,
  quatre macros : les couples (graine, cycle évalué) « tout ou rien » des répliques r = 1 à 5 et le nombre de couples ; les cas où
  la statistique conjointe est appliquée aux fins des cycles 8 et 12, pour C2 et les cinq A/A, et le nombre de cas. Le détail par
  réplique, par condition et par état va dans `valeurs-h2b.json`. Le générateur s'arrête si une condition, une graine ou un état
  manque. La règle de détection, sur `appliedStatistics`, donne les mêmes états que `G2Plans.conjoint` sur les 120 cas de S2 et de
  S0. Le compte du témoin r = 1 égale celui d'H2-A : 2 couples sur S2, 0 sur S0. Deux tests s'ajoutent à l'épreuve. Le rapport de
  q-error des répliques est déclaré non rapporté. Les cycles « tout ou rien » de C2 ne sont pas définis par le texte gelé : aucune
  macro ne les donne.
- Impact sur la thèse : deux descriptifs de B4 par jeu ; le rapport de q-error des répliques y est dit non rapporté. Aucun critère,
  aucune lecture de B3 ou de B4 ne change ; B4-plancher n'en dépend pas.
- Décision de l'auteur (18/11/2026) : à la question « Commiter les deux descriptifs, avec le rapport de q-error déclaré non rapporté
  (D5-67) ? », réponse « Oui, commiter ». La demande venait de la rédaction, après la réponse de l'auteur « Oui, tout intégrer » à la
  question « Intégrer B3 et B4 au §9.4.3 comme proposé ? ».

## D5-68 — Rectificatif de D5-51 : classe des 22 réouvertures fixée avant l'audit, non par le texte gelé ; seule P16 était connue avant le gel

- Élément du chapitre : D5-51, ligne « Classes fixées par le texte gelé : P15 22 ; P16 230 décisions » (résultat du classement) et
  phrase « Les méthodes complètes (M4, A/A) n'échouent que par les deux traces insuffisantes connues avant le gel (P15, P16) »
  (impact sur la thèse) ; D5-50, point 3 ; D5-52, C4 et C6 ; précision P15 des critères d'E4G2 (`docs/G2-criteres-E4G2.md`, gelés en
  `f1e3ece`) ; note du tableau `tab-e4g2-classes`, écrite par `results/G2/rapport-E4G2/generer_rapport_e4g2.py`.
- Constat : la précision gelée P15 vise une réouverture qui suit un rejet `domainConflict` (C5-6), justifiée par une révision dont
  les axiomes ne sont pas tracés (D5-41). Aucune des 22 réouvertures en échec du verdict n'en suit une : la lecture structurelle de
  D5-51 le relève (chacune suit une décision `tentative`), et D5-52 (C6) constate que le défaut de D5-41 n'a pas joué. Leur classe
  « trace insuffisante (P15) » vient de la règle de D5-50 (point 3), écrite après le gel et avant l'audit ; leur cause, la décision
  unique par objet et par cycle (D2-11), a été établie après l'audit (D5-51, lecture structurelle ; D5-52, C4). La ligne et la phrase
  de D5-51 citées ci-dessus disent donc plus que les faits. La colonne `fondements` du classement v2 le montre déjà : « D5-50,
  point 3 ; P15 » pour les 22 décisions. La note du tableau des classes écrivait « fixée par le texte gelé » pour les 236 décisions
  de statut « fixée » (P15 22, P16 196, P17 18), ce qui est inexact pour les 22 décisions P15. Relevé par la revue des
  interprétations de la thèse (demande de la rédaction du 19/11/2026, point R1 et R2).
- Correction appliquée :
  - lecture rectifiée, sans réécrire D5-51 : la classe des 22 réouvertures est fixée avant l'audit, par D5-50 (point 3) ; seule P16
    était une trace insuffisante connue avant le gel et en cause dans le corpus ; P17 (D5-43) est une classe fixée avant l'audit ;
  - `generer_rapport_e4g2.py` : statut « fixée avant l'audit » dans la note de `tab-e4g2-classes` ; un test l'éprouve ;
  - aucun compte, aucune classe, aucun statut ni verdict ne change.
- Impact sur la thèse : la thèse dit déjà « fixée avant l'audit » (`annexe-E4G2.tex`). La note du tableau des classes suit. Les
  passages qui reprennent D5-51 (« connues avant le gel ») se lisent avec ce rectificatif.
- Décision de l'auteur (19/11/2026) : à la question « Commit the generators, tests and deviations D5-68 to D5-71? », réponse « Oui,
  commiter ». La demande venait de la rédaction (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse).

## D5-69 — E3G2 : jeux de données distincts comptés sur les répertoires de données ; combinaisons de données et d'ontologie nommées comme telles ; alarmes des ablations

- Élément du chapitre : script de verdict gelé `scripts/g2_verdict_e3g2.py`, `effective_pairs` (champ
  `pairesEffectives.jeuxDeDonneesDistincts` de `results/G2/E3G2-verdict.json`) ; macro `\GouvDeuxJeuxDistincts`, notes de
  `tab-e3g2-paires` et de `tab-e3g2-capteur`, écrites par `results/G2/rapport-E3G2/generer_rapport_e3g2.py` ; scénario S4 (D5-39).
- Constat :
  - `effective_pairs` compte `(S0, None)` et `(S4, None)` comme deux jeux distincts. Or S4 ne change que l'ontologie de référence,
    et ses exécutions lisent les mêmes données que S0 (`metadata.configuration.dataDirectory`, et la même empreinte de manifeste
    `dataManifestSha256`). Le champ vaut 7 : il compte des combinaisons de données et d'ontologie ; les jeux de données distincts
    sont 6. Le champ est descriptif : il n'entre dans aucun critère ni statut.
  - Sous l'ablation sans O, cinq décisions P16 d'E4G2 tombent au cycle 13 de S0, qui n'est pas un cycle d'alarme du tableau du
    capteur (12 et 15). Ce tableau ne lit que les exécutions de M4, et le décompte « paires dont les alarmes diffèrent » ne compare
    que les quatre méthodes. Sans O change les cibles du capteur (`governance.cibles` et `governance.ciblesConcepts` de la
    configuration) : sous S0, ses alarmes tombent aux cycles 13 et 15, sous S2 aux cycles 9 et 13 ; sous S4, elles sont celles de M4.
  - Relevés par la revue des interprétations de la thèse (demande de la rédaction du 19/11/2026, points R3 et R8).
- Correction appliquée :
  - le script de verdict gelé n'est pas modifié, ni sa sortie : le champ garde son nom dans `E3G2-verdict.json` ;
  - `generer_rapport_e3g2.py` : la macro devient `\GouvDeuxCombinaisonsDistinctes` (7), sous un nom qui dit ce qu'elle compte ;
    `\GouvDeuxJeuxDistincts` est retirée ; `\GouvDeuxDonneesDistinctes` (6) compte les `dataDirectory` des exécutions des paires
    (M4 et M1). Le générateur s'arrête si les combinaisons (scénario, données) ne redonnent pas le champ du verdict, ou si
    répertoires et empreintes de manifeste ne se correspondent pas un à un ; la note de `tab-e3g2-paires` et le rapport le disent ;
  - même générateur : la note de `tab-e3g2-capteur` donne les exécutions d'ablation dont les alarmes diffèrent de celles de M4 de
    même paire (`\GouvDeuxCapteurAblationsDifferentes`, `…Liste`) ;
  - tests ajoutés à l'épreuve du générateur.
- Impact sur la thèse : chapitre 10, quatre emplois de `\GouvDeuxJeuxDistincts` à remplacer par `\GouvDeuxCombinaisonsDistinctes`
  (la thèse dit déjà « combinaisons distinctes de données et d'ontologie »), et `\GouvDeuxDonneesDistinctes` où elle parle de jeux de
  données ; la phrase « alarmes identiques d'une méthode à l'autre » vaut pour les méthodes, non pour l'ablation sans O. Aucun
  critère ni verdict ne change.
- Décision de l'auteur (19/11/2026) : à la question « Commit the generators, tests and deviations D5-68 to D5-71? », réponse « Oui,
  commiter ». La demande venait de la rédaction (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse).

## D5-70 — Illustration du §5.6 : libellé du remplacement des prédictions

- Élément du chapitre : `scripts/g2_illustration_ch5.py` (D5-59), table `REASONS` et fonction `motif` ; tableau
  `tab-deroule-g2.tex` et `representativite.md` de `results/G2/illustration-ch5-g2/` ; remplacement des prédictions (D3-3).
- Constat : le script traduisait le motif `demoted` par « rétrogradation ». Pour les prédictions de s6 retirées au cycle 3, la
  décision est `rejected` avec le motif `demoted`. Le prototype n'écrit ce couple que pour le remplacement des prédictions d'une
  stratégie qui en produit au cycle (`ReinjectionService`, étape 0, l. 392 à 404, et `runUnfiltered`, l. 668) ; une rétrogradation
  laisse l'objet `tentative`. Le tableau écrivait « rejected (rétrogradation) », alors que le §5.6 et le §5.2 décrivent désormais le
  remplacement. Relevé par la revue des interprétations de la thèse (demande de la rédaction du 19/11/2026, point R4).
- Correction appliquée : `motif` rend « remplacement des prédictions » pour une décision `rejected` de motif `demoted` ; les autres
  motifs ne changent pas (`tentative` et `demoted` restent « rétrogradation », `superseded` reste « remplacement ») ; un test de plus.
  L'illustration est régénérée en arbre propre, sur le même référentiel et la même sortie du run (empreintes vérifiées par le
  script), le verrou de la machine étant libre.
- Impact sur la thèse : le tableau du déroulé du §5.6 et la représentativité ; aucune valeur ne change.
- Décision de l'auteur (19/11/2026) : à la question « Commit the generators, tests and deviations D5-68 to D5-71? », réponse « Oui,
  commiter ». La demande venait de la rédaction (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse).

## D5-71 — Valeurs descriptives demandées par la rédaction le 19/11/2026, ajoutées aux générateurs des rapports, hors verdict

- Élément du chapitre : demande de la rédaction du 19/11/2026 (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse),
  section 2 (valeurs 8-D1 à 11-D9) et point R7 ; générateurs `results/G2/rapport-E1/generer_complements_e1.py`,
  `rapport-E2G2v2/generer_rapport_e2g2v2.py` (E2G2v2 et E2G2v2-S0), `rapport-Q6u-C1/generer_q6u_c1.py`, `rapport-H2A/generer_h2a.py`,
  `rapport-H2B/generer_h2b.py`, `rapport-E3G2/generer_rapport_e3g2.py`, `rapport-E4G2/generer_rapport_e4g2.py`.
- Constat : la revue des interprétations a laissé des passages qui attendent une valeur que les fichiers de macros n'exposent pas,
  ou qui la donnent à la main. Toutes sont descriptives ou hors verdict, et se lisent dans des sorties déjà conservées.
- Correction appliquée :
  - chaque générateur lit les sorties nommées par la demande, en lecture seule, et écrit les valeurs en macros ou en colonnes de
    tableau ; il s'arrête si une source manque ou contredit une autre ; les valeurs de la colonne « Contrôle » de la demande n'ont
    servi qu'à vérifier les sorties. Tests ajoutés à chaque épreuve ;
  - sorties de la génération 1 (E1, E3, E4) lues en lecture seule par les générateurs de la génération 2 qui les citaient déjà
    (compléments d'E1, E3G2, E4G2) : ni le rapport d'E1-final, ni ceux d'E3 et d'E4 ne sont modifiés (règles 8, 18, 26) ;
  - R7 vérifié : les générateurs d'E2G2v2 et d'H2-A lisent bien le jeu demandé ; les étendues égales sur S2 et S0 (« sans M » 287 à
    294, « A/A » 53 à 90, C1 à 66,0 objets confirmés) sont des coïncidences d'extrêmes et de moyennes, les valeurs par graine
    diffèrent ;
  - non générées : 8-D3 (le champ `undecided` d'E1.9 est celui de HermiT ; il faudrait rejouer E1.9) ; la moyenne lissée de $M_t$
    de 10-D4, absente des sorties ; 9-D6, 9-D10 (pour `s1a-4-5`) et 9-D11, qui demandent de relire des référentiels.
- Impact sur la thèse : nouvelles macros et colonnes, que la rédaction substitue à ses formules d'attente. Les fichiers de compléments
  d'E1 (`chiffres-e1-complements.tex`) ne sont pas encore inclus par la thèse. Aucun critère ni verdict ne change.
- Décision de l'auteur (19/11/2026) : à la question « Commit the generators, tests and deviations D5-68 to D5-71? », réponse « Oui,
  commiter ». La demande venait de la rédaction (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse).

## D5-72 — Valeurs 9-D6, 9-D10 et 9-D11 de la demande du 19/11/2026, lues dans les référentiels conservés, sans rejeu

- Élément du chapitre : demande de la rédaction du 19/11/2026 (`Amélioration/demande-paquet-2026-11-19.md` du dossier de la thèse),
  points 9-D6 (gain des règles sur S0), 9-D10 (règles évaluées et règles en vigueur) et 9-D11 (composition des axiomes ajoutés à
  $O^{act}$ sous C2) ; complète D5-71, qui les laissait non générées ; lot H2-A, P5 (D5-60) ; définition 5.3 ($O^{act}$).
- Constat : les sorties conservées ne donnaient ni P5 sur S0, ni la composition de $O^{act}$, ni les décisions de `s1a-4-5`. Les trois
  se lisent dans les référentiels de C2, sans rien rejouer. Le programme de P5 (`G2H2aRules`) ne charge les référentiels de la
  génération 2 qu'avec `-Dg2.traces=true`, que son usage ne mentionne pas : un premier lancement sans l'option s'est arrêté au
  chargement du premier référentiel (« Feature 'featureMappings' not found »), sans rien écrire.
- Correction appliquée :
  - 9-D6 : `G2H2aRules <racine> E2G2v2-S0 S0 C2`, JDK 21, `-Dg2.traces=true -Dg2.ontologie=v2 -Dg2.commit=e1c4674 -Xmx3g`, une JVM,
    sous un créneau du verrou ouvert par la session principale au nom de « paquet », puis rendu ; sortie
    `results/G2/E2G2v2-S0-H2A-regles-C2.json` ; contrôle de Q6r vert sur les cinq graines ; empreintes des référentiels contrôlées
    avant et après ;
  - 9-D10 et 9-D11 : nouveau lecteur `scripts/g2_lecture_referentiels.py` (Python, lecture seule, lecteur XMI de
    `g2_illustration_ch5.py`) et son épreuve (11 tests ; 5 mutants du lecteur tués). Il recalcule $O^{act}$ comme
    `ReinjectionService.active` ($O^e$ réunie aux contenus des objets confirmés, sans doublon) et s'arrête si, à un cycle, le nombre
    de confirmés ou $|O^{act}|$ moins les axiomes acquis diffère des sorties, ou si un axiome acquis a le rendu d'un axiome expert. Sur
    les 80 états (5 graines × 16 cycles), tous les contrôles sont verts et $|O^e| = 93$. Sorties :
    `results/G2/E2G2v2-lecture-referentiels-C2.json` et `-composition.csv` ;
  - générateur d'H2-A : P5 sur S0 (macros `\RinjDeuxPostSzeroRegles…`, tableau `tab-h2a-regles-szero`), composition de $O^{act}$
    (`\RinjDeuxPostOact…`) et cycle de vie des règles évaluées (`\RinjDeuxPostReglesHorsVigueur…`, `…EnVigueurFin`,
    `…FenetreW`, tableau `tab-h2a-regles-vie`). Contrôles croisés : tailles et confirmés égaux aux sorties ; règles évaluées égales à
    celles des sorties ; règles en vigueur à un cycle évalué égales à celles de P5. Tests ajoutés (21 au total) ;
  - lecture, descriptive : sous C2 sur S2, aux cycles 9 à 16, tous les axiomes ajoutés à $O^{act}$ sont des assertions de classe
    `PreditARisque` des stratégies s6a et s6b ; aucun axiome de TBox n'y entre, à aucun cycle. `s1a-4-5` n'a plus de décision après
    le cycle 5, donc n'est plus réobservée ; elle est rétrogradée au cycle 9, quand l'écart atteint $w = 3$ cycles observants
    (`ReinjectionService`, réévaluation des objets confirmés), puis expire au cycle 13. `s1a-4-4` est invalidée au cycle 8.
    `s1a-3-3` reste en vigueur jusqu'au cycle 16, sans décision après le cycle 13. Pourquoi s1a cesse de produire `s1a-4-5` après le
    cycle 5 ne se lit pas dans le référentiel : il faudrait rejouer la stratégie.
- Impact sur la thèse : les passages 9-C1 (« les gains des règles n'ont pas été calculés sur S0 ») et 9-C12 (« pour l'essentiel, des
  assertions de prédiction ») peuvent citer les nouvelles macros ; 9-D10 réconcilie `\RinjDeuxReglesEvalueesCDeux` et
  `\RinjDeuxPostRegles`. Aucun critère ni verdict ne change.
- Décision de l'auteur (20/11/2026) : à la question « Lancer ici la lecture des référentiels pour 9-D11, 9-D10 et 9-D6 ? », réponse
  « Oui, lire ici ». Le créneau du verrou a été ouvert par la session principale (« Couche Knowledge CWM ») au nom de « paquet ».
  Puis (21/11/2026), à la question « Commiter le code et D5-72, puis les extractions relancées en arbre propre ? », réponse « Oui,
  commiter ».

## D5-73 — Tableaux des règles d'H2-A resserrés à la largeur du texte de la thèse

- Élément du chapitre : demande de la rédaction du 21/11/2026, faite après la recopie des sorties de la demande du 19/11/2026 ;
  tableaux `tab-h2a-regles` et `tab-h2a-regles-szero` du générateur d'H2-A (P5, D5-60 ; colonne « En vigueur » de D5-71 ; tableau
  de S0 de D5-72).
- Constat : composés dans la thèse (pdfLaTeX, 11 pt, largeur du texte 16,25 cm, soit 462,4 pt), les deux tableaux débordent chacun
  sur 10 lignes, jusqu'à 12,5 pt. La ligne dépasse la largeur depuis l'ajout de la colonne « En vigueur » ; les mots les plus longs
  de la première colonne (`ActiviteReguliere` et `EvaluationReussie` en `\texttt`, 80,3 pt) dépassent sa largeur de 2,6 cm, et
  l'en-tête « Invalidée » (35,7 pt) celle de sa colonne de 1,2 cm. Les deux fichiers fixent eux-mêmes la police, l'espacement et
  les largeurs : la thèse ne peut pas les resserrer sans retoucher un fichier généré. Débordement reproduit à l'identique hors de la
  thèse, dans un document qui reprend les réglages du préambule qui comptent pour la largeur.
- Correction appliquée :
  - une spécification commune aux deux tableaux, `RULES_COLSPEC` : colonnes de 2,85 ; 2,15 ; 1,5 ; 1,5 ; 1,3 et 1,6 cm, et un
    espacement de 3 pt au lieu de 4 pt, celui que la thèse donne aux tableaux flottants générés ; largeurs choisies d'après la
    mesure des contenus, notée dans le générateur ; ligne de 456,8 pt ;
  - contenu, valeurs, macros et `tab-h2a-regles-vie` inchangés : les lignes du corps des trois tableaux sont identiques à celles
    des sorties de la demande du 19/11/2026 ;
  - épreuve ajoutée (22 tests en tout) : chaque colonne est au moins aussi large que le mot le plus long mesuré qu'elle reçoit, et
    la ligne au plus aussi large que le texte ; l'ancienne spécification y échoue (deux mutants tués) ;
  - composés de nouveau au même format : aucun débordement.
- Impact sur la thèse : mise en page seule ; recopier `tab-h2a-regles.tex` et `tab-h2a-regles-szero.tex`. Aucune valeur, aucun
  critère ni aucun verdict ne change.
- Décision de l'auteur (21/11/2026) : à la question de la session de rédaction « Faut-il demander au paquet de resserrer les deux
  tableaux des règles ? », réponse « Oui, le demander » (rapportée par la session de rédaction). Puis, à la question « Commiter le
  générateur et D5-73, puis les sorties régénérées en arbre propre ? », réponse « Oui, commiter ».
