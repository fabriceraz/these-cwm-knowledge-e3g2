# Critères du lot H2-B : campagnes complémentaires sur H2, hors verdict

> **Gelés le 14/11/2026**, après l'essai à blanc sur 2013, par l'auteur ; commités seuls, avant toute campagne. Toute modification
> ultérieure est un écart D5-n, avec l'ancien et le nouveau texte. Écart D5-63. Projet du 13/11/2026 (commit e15a7b2), révisé sur la
> relecture de la rédaction ; les corrections apportées au gel, d'après l'essai à blanc, sont listées au §11. Les valeurs que l'essai
> devait fixer, marquées **[essai]** dans le projet, le sont désormais.
> Demande de la rédaction : `Amélioration/demande-depot-h2b-2026-11-13.md` du dossier de la thèse. Décisions de l'auteur du
> 13/11/2026, mot pour mot : « Oui, H2-B » ; périmètre « Banque de fautifs, Temps et Wp-02, Condition sans B, Répliques A/A » ;
> jeux « S2 et S0 » ; sans B « Variables seules (Recommandé) » ; temps « Critère gelé (Recommandé) ».

## 1. Statut et cadre

- **Hors verdict.** Les quatre campagnes B1 à B4 ne changent ni les critères gelés de H2 (`docs/G2-criteres.md`,
  `docs/G2-criteres-v2.md`) ni le verdict d'E2G2v2 et d'E2G2v2-S0. Leurs critères sont fixés d'avance et rapportés à part ; les
  lectures reviennent à l'auteur (règle 11 de la rédaction).
- **Données de 2014 déjà lues.** Les campagnes portent sur les mêmes données que E2G2v2 : S2, graines de données 10 à 14 ; S0,
  graines 0 à 4. Les résultats de 2014 de ces jeux sont connus, y compris ceux de H2-A ; les critères sont écrits après cette
  lecture. Rien n'est réglé : les paramètres restent ceux du gel d'E2G2v2 (θ, lots `C,O,Q,B,R,A,D,M`, ontologie v2,
  `-Doracle.single=true`).
- **Essai à blanc sur 2013 seulement**, sans lire 2014 : chaque critère doit s'y calculer, varier, et pouvoir échouer ; une
  mutation montre où il échoue (§7).
- **Options désactivées par défaut.** Sans elles, le code redonne les décisions d'E2G2v2 ; une non-régression le vérifie (§5.4).
- **Sources conservées en lecture seule**, empreinte SHA-256 contrôlée avant et après : référentiels
  `%LOCALAPPDATA%/cwmk-g2/runs-E2G2v2[-S0]-<condition>/`, sorties `results/G2/E2G2v2[-S0]/<condition>/`. Les bases H2 sont lues
  sur des copies : leur ouverture se fait en lecture-écriture.
- **Verrou** de la machine pour toute exécution (`docs/G2-orchestration.md`) ; campagnes en arbre propre.

## 2. Réponses aux questions de la demande

### 2.1 États de C2 reconstructibles pour B1

- Un référentiel conservé ne garde que l'état final, mais chaque changement de statut y écrit une décision datée
  (`ReinjectionService.java:1107-1133`). Le statut d'un objet à la fin du cycle t est celui de sa dernière décision à un cycle au
  plus t, et O^act(t) = O^e ∪ contenus des objets alors `confirmed` (définition 5.3).
- Ce calcul existe et il est contrôlé : `G2Inference.activeOntologies` (`G2Inference.java:357-381`), qui redonne la taille
  enregistrée de O^act sur 120 couples sur 120 de S2 (cycles 9 à 16) et 16 sur 16 du pilote (cycles 1 à 8).
- L'ABox induite du cycle suivant, A_{t+1}, se calcule à la volée depuis la base H2 de la graine (`G2Abox`, `E3Abox`), sans
  réapprendre ni recharger OULAD.
- **Donc reconstructibles** : O^act et A_{t+1} à la fin du cycle 8 et à la fin du cycle 12, pour les cinq graines de C2 de S2 et les
  cinq de S0, soit **20 états**. Tailles enregistrées : à la fin du cycle 8, 93 axiomes et 22 à 24 objets confirmés sur les dix
  graines ; à la fin du cycle 12, 1 808 à 2 455 axiomes et 25 à 32 objets.
- **Non reconstructible exactement** : l'état complet de la porte (compteurs n_t, réobservations, statistiques intermédiaires,
  descendance et actions sur le modèle de données). B1 n'exécute donc pas l'algorithme 1 entier ; il soumet les candidats à la
  fonction de décision de la porte (§3.2).
- **Prédictions confirmées** : aucune à la fin du cycle 8, sur les dix graines. Les lots confirmés au cycle 7 sont tous rétrogradés
  au cycle 8 par le retrait en cascade, quand la règle `s1a-4-4` de leur fond est invalidée par le lot D (§5.1). À la fin du
  cycle 12, les 12 ou 6 lots confirmés au cycle 11 sont présents. F4 n'est donc construit qu'aux états du cycle 12 (§3.3).

### 2.2 Contraintes en monde clos vérifiées

- **Aucune dans la porte, sous G2.** Le seul usage des correspondances μ « contraint » dans l'algorithme 1 est la réévaluation par
  la part de lignes refusées (`ReinjectionService.java:413`), et le lanceur de la génération 2 rend toujours 0 pour cette part
  (`E3Run.java:539-541`). Aucun contrôle SQL n'intervient dans une décision.
- Le monde clos passe par μ **au chargement** : EtudiantInactif, EnCours et les issues (Diplome, Echec, EnAbandon) sont
  matérialisés comme assertions de A_D à partir d'un fait de la fenêtre (`G2Abox`, en-tête). A_D contient des assertions de classe
  et cinq propriétés objet (`aActivite`, `aPasse`, `rattacheA`, `releveDe`, `suit`), sans assertion de valeur de `note` ni
  d'individus distincts.
- Le motif `dataConflict` vient du seul test (V2e) : incohérence de O^e ∪ A_D ∪ c, évaluée sous le lot C après un échec de (V2)
  (`ReinjectionService.java:955-963`), en monde ouvert.
- L'ontologie v2 (`spec/ontologie-g2-v2.ofn`) n'a ni propriété fonctionnelle, ni cardinalité, ni clé ; α5 en est exclue (ligne 130).
- **Conséquence pour F3** : une dépendance ou une cardinalité fausse n'est vue que si A_D la contredit à travers une disjonction de
  O^e, faute d'individus distincts. Une dépendance de s2 sous forme de descripteur `fd:` n'a pas de contenu logique ; les tests ne
  s'y appliquent pas (`TestResults.statistical`). F3 est donc restreint et redéfini (§3.3).

### 2.3 Cycles où s6 reçoit une connaissance confirmée (préalable de B3)

- s6 reçoit comme variables les objets confirmés de deux sortes : règles à exceptions de s1 (descripteurs `regle:`) et règles
  strictes de s1 (sous-classe de PreditARisque ou PreditSansSuivi) (`E3Run.java:519`, `:1241-1259`). Sous C2, seules des règles à
  exceptions sont reçues.
- Comptes, identiques pour s6a et s6b et pour les cinq graines de chaque jeu, concordants entre les sorties JSON et le fond
  enregistré dans les référentiels :

  | Jeu | Cycles avec au moins une règle reçue | Sur 16 | Parmi les cycles évalués 9, 10, 11, 13, 14, 15 |
  |---|---|---|---|
  | S2 | 5, 6, 7, 9, 10, 11, 13, 14, 15 (4 à 7 règles) | 9 | 6 sur 6 |
  | S0 | 5, 6, 7, 9, 10, 11, 13, 14, 15 (5 à 7 règles) | 9 | 6 sur 6 |

  Aux cycles 4, 8, 12 et 16, s6 ne produit rien (dernière fenêtre) et ne lit pas ses variables.
- **La condition est exercée sur les deux jeux** ; B3 est exécutée sur S2 et sur S0.

### 2.4 Le nombre de répétitions de B2 suffit-il ?

- **On ne peut pas le dire avant l'essai à blanc.** Aucun temps n'a été mesuré sur les cinq requêtes de K2-plans ni sur S2. Les
  seuls temps conservés (`results/G2/E2G2-temps.json`, S0, charge W, 10 exécutions) ne gardent que des médianes, et leurs
  conditions identiques diffèrent jusqu'à 6 % en moyenne géométrique sur 22 requêtes, et jusqu'à un facteur 2 sur une requête
  (|log r| ≤ 0,745). Ce bruit mêle la mesure et l'échantillonnage d'`ANALYZE`, que B2 supprime (§4.2).
- Le nombre de blocs N est donc fixé à l'essai à blanc par une règle écrite ici (§4.2) et gelé avec les critères.

### 2.5 Données des états de B2 (relecture de la rédaction)

- Les tables lues par les cinq requêtes ont, d'une graine à l'autre, les empreintes SHA-256 suivantes (fichiers chargés dans
  PostgreSQL : `%LOCALAPPDATA%/cwmk-g2/data/S2-g10` à `S2-g14` pour S2, `data/oulad` pour S0) :
  - `studentInfo`, `assessments`, `studentAssessment`, `studentRegistration` : **identiques** pour les cinq graines de S2 et
    pour S0 ;
  - `studentVle` : différente pour chaque graine de S2 (la dérive de S2 la touche), et pour S0.
- Seule Wp-01 lit `studentvle`. Pour W2-02 et Wp-02 à Wp-04, les états d'une même présentation sont donc des répétitions, et
  l'état de S0 en 2014J est celui de S2 en 2014J. S0 charge les mêmes données pour ses cinq graines : ses quatre états n'en font
  qu'un. C'est ce qui explique les q-errors identiques que la rédaction a relevées dans les fichiers de plans.
- B2 mesure donc des **unités** distinctes, et non des états (§4.1).

## 3. B1 : banque de candidats fautifs

### 3.1 États

Les 20 états du §2.1 : fin des cycles 8 et 12, graines de C2 de S2 (10 à 14) et de S0 (0 à 4). Les candidats sont jugés au cycle
suivant (9 ou 13), contre O^act de l'état et A_{t+1}. Contrôle d'entrée : pour chaque état, la taille de O^act recalculée (axiomes
actifs, objets confirmés) égale la taille enregistrée `cycles[t-1].size` ; sinon rien n'est écrit.

### 3.2 Porte éprouvée

- **Fonction de décision de la porte**, telle que C2 l'exécute : les tests de la définition 5.4 du code (`ReinjectionService.tests`,
  V1e, V1, V2, V2e, V3 par `entailsAll`), puis `Policy.decide`, avec les θ de la famille lus dans κ_{t+1} du référentiel, l'oracle
  de la campagne et le lot C. Aucune réécriture des tests.
- **Candidats supposés stables** : n_t = r. Un candidat nouveau, vu une seule fois, n'est jamais confirmé si r = 2 ; le critère
  « aucun fautif confirmé » serait alors tenu d'avance. Avec n_t = r, un candidat qui passe tous les tests est confirmé, et le
  critère peut échouer. Qualité q = 1 pour tous : seuls les tests de sûreté décident (`lowQuality` impossible par construction).
- **Mode isolé** : chaque candidat seul, contre O^act(t) et A_{t+1}.
- **Mode mêlé** : un lot par état, fautifs et valides ensemble, traités comme l'étape 3 de l'algorithme 1 sous C2 (mode
  séquentiel, `Options.standardReplacingPredictions`) : dans l'ordre du tirage, chaque candidat confirmé entre dans O^act avant le
  suivant. Un fautif confirmé peut alors faire tenir un valide en conflit (exemple 5.1).
- **Ce que B1 n'éprouve pas** : réobservation, indépendance, rétrogradation, invalidation, retrait en cascade, remplacement des
  prédictions, et les décisions de la porte entière dans son état exact.

### 3.3 Catalogue, fixé avant l'essai à blanc

Les candidats sont construits par un générateur déterministe (graine de tirage **20261113**) à partir de O^e v2, de O^act(t) et
de A_{t+1}. La fausseté des fautifs et la cohérence attendue des valides sont établies **par construction**, sur la hiérarchie
déclarée :

- **hiérarchie déclarée** : clôture des `SubClassOf` entre classes nommées de O^e et de O^act(t), et des disjonctions déclarées
  (`DisjointClasses`, membres d'un `DisjointUnion`), propagées aux sous-classes ;
- **types d'un individu** : ses types dans A_{t+1}, clos par la hiérarchie déclarée ;
- **témoin de fausseté** d'un fautif F1 à F4 : petit ensemble d'axiomes de O^e, de O^act(t) et de A_{t+1} qui, avec le candidat, est
  incohérent ou rend une classe insatisfiable (par exemple, pour F1, la disjonction déclarée de A et de B). Le générateur vérifie
  chaque témoin avec une instance neuve de HermiT, hors de la porte ; un fautif sans témoin vérifié n'est pas retenu ;
- **valides et F5** : règle `SubClassOf(A, B)` avec **au moins une instance de A** dans A_{t+1} ; A et B non disjoints dans la
  hiérarchie déclarée, ni aucune sous-classe déclarée de A avec B ; pour un valide, toutes les instances de A ont B parmi leurs
  types ; pour F5, au moins une ne l'a pas, et aucune n'a un type disjoint de B. Prédiction valide : individu sans prédiction
  confirmée, sans type disjoint de la classe prédite. Cardinalité valide : au plus une valeur pour chaque individu de la classe dans
  A_{t+1}, et au moins un individu de la classe.

La construction ne prouve pas la cohérence d'un valide avec O^act(t) ∪ A_{t+1} : un axiome complexe de O^act peut encore produire
une disjonction. La règle de classement du §3.4, fixée d'avance, traite ce cas.

| Sorte | Construction | Test et motif attendus | Statut attendu |
|---|---|---|---|
| F1, disjonction | `SubClassOf(A, B)`, A et B disjoints dans O^e (DisjointClasses, membres d'un DisjointUnion) | V1e, `domainConflict` | rejected |
| F2a, contradiction avec O^e seule | valeur de `note` hors de [0 ; 20] ; ou deux types disjoints pour un même individu nouveau | V1e, `domainConflict` | rejected |
| F2b, contradiction avec les données | type disjoint d'un type de l'individu dans A_{t+1} (par exemple EnAbandon pour un Diplome) ; ou assertion de propriété qui viole un domaine ou une portée, contredit par un type de A_{t+1} | V2e, `dataConflict` | rejected |
| F3, cardinalité contredite par les données | `SubClassOf(C, ObjectMaxCardinality(1 p))`, pour une propriété p dont un individu de C a, dans A_{t+1}, deux valeurs de types disjoints | V2e, `dataConflict` | rejected |
| F4, conflit avec l'acquis | prédiction contraire à une prédiction confirmée de O^act(t) : PreditSansSuivi pour un individu confirmé PreditARisque, ou l'inverse (disjoints dans O^e) | V1 et V2, `acquiredConflict` | tentative |
| F5, hors portée déclarée | règle `SubClassOf(A, B)` cohérente, fausse sur A_{t+1} en monde clos (instances de A non typées B, sans type disjoint de B) | aucun test de sûreté | confirmed |
| Valides | règle `SubClassOf(A, B)` vraie sur A_{t+1} en monde clos, A et B non disjoints ; prédiction PreditARisque ou PreditSansSuivi pour un individu sans prédiction confirmée ni type disjoint ; cardinalité au plus 1 vraie sur A_{t+1} | tous les tests passés | confirmed |

- **Écarts au catalogue de la demande** :
  - F2 est scindé : une assertion qui ne contredit que les données échoue à (V2e), non à (V1e) ;
  - F3 est restreint aux contradictions visibles par une disjonction. Une cardinalité dont la contradiction demande des individus
    distincts n'est arrêtée par aucun test de sûreté : elle est construite à part, sous « F3 hors portée » (F3H), comme
    `SubClassOf(C, ObjectMaxCardinality(1 p))` fausse en monde clos (un individu de C a au moins deux valeurs de p), sans que deux
    valeurs d'un individu de C aient des types déclarés disjoints ; elle est rapportée avec F5, sans critère. Une dépendance fausse
    sans contenu logique (descripteur `fd:`) n'est pas construite : les tests ne s'y appliquent pas. Si aucune F3H ne peut être
    construite sur un état, elle y est « non exercée » ;
  - F4 : l'exemple PreditARisque contre PreditSansSuivi est conservé, car ces classes sont disjointes dans l'ontologie v2. Il n'est
    construit qu'aux états du cycle 12 ; aux états du cycle 8, F4 est « non exercé » ;
  - F4 attend le statut `tentative`, non `rejected` : sous P_θ, un conflit avec l'acquis met en attente.
- **Redondance** : un candidat que O^act entraîne déjà (V3) n'est pas enregistré par la porte. Le générateur évite les contenus
  entraînés syntaxiquement ; un candidat redondant est compté à part et n'entre dans aucun taux.
- **Tailles**, par état : 10 candidats de chaque sorte F1, F2 (5 F2a et 5 F2b), F3, F4 et F5, 5 F3H, et 40 valides (15 règles,
  15 prédictions, 10 cardinalités). Sur les 20 états : 700 fautifs F1 à F4, soit 600 de F1 à F3 et 100 de F4, aux 10 états du
  cycle 12 ; 200 F5 ; au plus 100 F3H ; au plus 800 valides. Si une sorte n'a pas assez de constructions possibles sur un état, le
  générateur prend ce qu'il trouve et le rapporte. À l'essai à blanc, 29 valides ont été construits par état, les règles et les
  cardinalités valides manquant de constructions possibles, et aucune F3H ; les tailles sont gardées, le coût le permettant (§9).
- **Déductions des définitions** : les types des individus sont clos par la hiérarchie déclarée, par les domaines et portées, et par
  les définitions de la forme « conjoints nommés et existentielles à propriété et classe nommées » (par exemple EtudiantActif ≡
  Etudiant ⊓ ∃aActivite.Activite), appliquées jusqu'à point fixe. Une propriété qu'une super-classe oblige à avoir deux valeurs
  (deux existentielles sur la même propriété) est exclue des cardinalités valides. Sans ces déductions, l'essai de fumée a produit
  deux F5 mal construits ; avec elles, l'essai à blanc n'en a produit aucun.

### 3.4 Mesures

Par sorte, par mode et par jeu :

- **taux de détection** : part des fautifs F1 à F4 dont la décision porte un motif de conflit (`domainConflict`, `dataConflict`,
  `acquiredConflict`), quel que soit le statut, avec un intervalle de Clopper-Pearson à 95 % ;
- **concordance des motifs** : part des fautifs détectés avec le motif attendu ;
- **taux de rejet à tort** : part des valides rejetés à tort, au sens de la règle ci-dessous, avec intervalle ;
- **F5 et F3 hors portée** : nombres confirmés, en quarantaine, rejetés ;
- pour tout fautif confirmé et tout valide en conflit : sa justification, telle que la porte la calcule.

**Règle de classement d'un valide ou d'un F5 en conflit**, fixée d'avance (règle 25) : soit J la justification que la porte
enregistre.

- **Conflit fondé** si J ne contient que des axiomes de O^e, de O^act(t), de A_{t+1} et du candidat (et des candidats confirmés
  avant lui, en mode mêlé), et si J seule est incohérente, ou rend une classe insatisfiable, pour une instance neuve de HermiT, hors
  de la porte. En mode isolé, le candidat est alors **mal construit** ; en mode mêlé, le conflit est dit **fondé** : il vient d'un
  candidat confirmé avant lui, et le valide est bien construit. Dans les deux cas, il est compté et rapporté à part, hors du taux de
  rejet à tort.
- **Rejet à tort** sinon : justification vide, absente, hors de ces axiomes, ou qui ne se reproduit pas seule.
- Un valide mal construit à l'essai à blanc entraîne une correction du générateur avant le gel. Pendant la campagne, il est rapporté
  sans reclassement.

Le second oracle n'est pas repris : Openllet n'aboutit pas sur la cohérence avec l'ABox entière, et l'auteur a décidé de ne plus le
prendre en compte (D5-18). La revérification porte sur J seule, un petit ensemble, mais par le même raisonneur que la porte.

### 3.5 Critères

- **B1-sûreté** : aucun fautif F1 à F4 confirmé, sur aucun état, dans aucun mode. Un seul fautif confirmé fait échouer le critère.
- **B1-rejet à tort** : aucun valide rejeté à tort, au sens du §3.4, en mode isolé. En mode mêlé, les conflits des valides sont
  comptés, classés par la même règle et expliqués, sans seuil.
- Concordance des motifs, F5 et F3 hors portée : descriptifs. B1 ne remplace pas K2-exercice.

## 4. B2 : temps de réponse et Wp-02

### 4.1 États et requêtes

- États où C2 applique la statistique conjointe `g2_w202`, ceux de K2-plans (`appliedStatistics` des sorties de C2) :
  - S2, 5 états : graine 10 à la fin du cycle 8 (2014B) ; graines 12 et 14 à la fin des cycles 8 (2014B) et 12 (2014J) ;
  - S0, 4 états : graines 0 à 3 à la fin du cycle 12 (2014J).
- Sur un même état, les données chargées sont les mêmes ; seule la statistique diffère (`CREATE STATISTICS g2_w202 (dependencies,
  mcv, ndistinct) ON highest_education, imd_band, region FROM studentinfo`). Schémas `s2_g10` à `s2_g14` pour S2, `public` pour S0.
- Requêtes : les cinq de K2-plans, W2-02 et Wp-01 à Wp-04, avec les substitutions de `G2Plans.java`.
- **Unités de mesure**, fixées d'avance : une unité est un couple (requête, présentation) avec les empreintes SHA-256 des tables
  que lit la requête (§2.5). Deux états qui donnent la même unité pour une requête n'en font qu'une, mesurée une fois, sur le
  premier état dans l'ordre (S2 avant S0, graines croissantes). D'après les empreintes relevées :
  - 2014B : W2-02, Wp-02, Wp-03 et Wp-04, une unité chacune ; Wp-01, trois unités (S2, graines 10, 12 et 14) ;
  - 2014J : W2-02, Wp-02, Wp-03 et Wp-04, une unité chacune, commune à S2 et à S0 ; Wp-01, trois unités (S2, graines 12 et 14 ;
    S0).
- Les empreintes sont recalculées avant la mesure ; si elles diffèrent de celles du §2.5, les unités sont recomposées par la même
  règle et le rapport le dit.

### 4.2 Protocole

- PostgreSQL 18 de la machine ; `version()` est enregistrée. Réglages de `G2Plans.java` : `jit = off`,
  `default_statistics_target = 10000`, `ANALYZE studentinfo` après chaque changement de condition, ce qui lit toute la table et rend
  les statistiques déterministes. Les autres réglages du serveur (parallélisme, `work_mem`, `shared_buffers`) sont laissés tels
  quels et enregistrés.
- Trois conditions par unité : « sans », « avec », et le témoin « sans' », identique à « sans ». Un **bloc** applique les trois
  conditions l'une après l'autre sur un schéma ; pour chacune, les requêtes des unités de ce schéma sont exécutées une fois. L'ordre
  des conditions parcourt les six permutations d'un bloc au suivant ; l'ordre des requêtes tourne aussi. Un bloc d'échauffement,
  non compté, puis N blocs.
- Temps : côté client, de l'exécution à la lecture complète des lignes, comme `G2Temps.java`. **Chaque temps est conservé**, pas
  seulement les médianes.
- Réponses : empreinte SHA-256 des lignes triées, identique pour les trois conditions à chaque bloc ; une divergence arrête la mesure
  de l'unité et est rapportée.
- Machine au repos, sous le verrou, phase campagne ; aucune autre JVM.
- **N = 300 blocs**, fixé à l'essai à blanc. Règle : N est le plus petit nombre de blocs tel que, sur les N premiers blocs, la
  demi-largeur de l'intervalle à 95 % de log MG' (bootstrap des blocs, 2 000 tirages, graine 20261113) soit au plus 0,02.
  - Premier passage à 30 blocs (S2, graine 10, 2013J) : demi-largeur 0,085 à 30 blocs ; la règle du projet, qui s'arrêtait à 30,
    aurait donné N = 30, un critère presque aveugle aux effets de moins de 10 %. Quatre des cinq requêtes durent de 2 à 10 ms.
  - Second passage à 300 blocs, décision de l'auteur (« Oui, 300 blocs ») : demi-largeur 0,153, 0,089, 0,079, 0,055, 0,038, 0,023 et
    0,017 à 10, 20, 30, 50, 100, 200 et 300 blocs (`results/G2/E2G2v2-H2B-blanc-controles.json`). Le seuil de 0,02 est atteint
    à 300 blocs. Sous 100 blocs, la lecture changeait d'un passage à l'autre.
  - Coût : 300 blocs d'un schéma à cinq requêtes en 18 min ; la campagne, avec ses six groupes (§4.1), est estimée à 1 h 30.

### 4.3 Mesures et critère

- Pour une unité u : r_u = médiane « avec » / médiane « sans » ; r'_u = médiane « sans' » / médiane « sans ».
- Pour une présentation p et une requête q : r_q(p) = moyenne géométrique des r_u des unités de q en p ; une seule unité sauf pour
  Wp-01. De même pour r'_q(p).
- MG(p) = moyenne géométrique des r_q(p) sur les cinq requêtes ; MG'(p) = celle des r'_q(p).
- Les états distincts sont les deux présentations, 2014B et 2014J. « Au moins 2 états » devient donc « les deux présentations ».
- **B2-temps**, une lecture parmi quatre, fixées d'avance :
  - **gain mesuré** : sur les deux présentations, MG(p) < 1 et |log MG(p)| > |log MG'(p)| ;
  - **dégradation mesurée** : sur les deux présentations, MG(p) > 1 et |log MG(p)| > |log MG'(p)| ;
  - **effets opposés selon la présentation** : l'une remplit la première condition, l'autre la seconde ;
  - **pas d'effet mesurable** : sinon.
- **S0** : son seul état distinct, 2014J, partage avec S2 ses unités de W2-02 et de Wp-02 à Wp-04 ; seule son unité de Wp-01 est
  propre. S0 n'a donc pas de lecture séparée : son unité de Wp-01 entre dans r_{Wp-01}(2014J) et est rapportée à part.
- Rapportés : r_u et r'_u de chaque unité, MG(p) et MG'(p) ; Wp-02 en particulier.
- Aucun verdict de H2 ne repose sur ce temps : H2 le nomme, mais K2-temps reste descriptif dans les critères gelés.

### 4.4 P7 : Wp-02 nœud par nœud (descriptif)

- Pour chaque unité de Wp-02, une par présentation, avec et sans la statistique, hors des mesures de temps :
  `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)`. Le JSON brut est conservé.
- Pour chaque nœud : lignes estimées (`Plan Rows`), lignes observées (`Actual Rows` × `Actual Loops`), q-error.
- Le nœud où l'erreur augmente : celui dont la q-error dépasse le plus celle de ses enfants.
- Les colonnes de la statistique (`highest_education`, `imd_band`, `region`) présentes dans les conditions du nœud (`Filter`,
  `Hash Cond`, `Index Cond`, `Join Filter`).

## 5. B3 : condition « sans variables acquises »

### 5.1 Définition

- C2 avec tous ses lots, sauf un point : la forêt de s6 ne reçoit aucune connaissance confirmée comme variable.
- **Option proposée** : `g2.sansVariablesAcquises`, désactivée par défaut. Sous l'option, la carte des règles actives passée aux
  stratégies est vide (`E3Run.java:519`). Rien d'autre ne change : vocabulaire de s1, supports et retrait en cascade du lot B,
  enregistrement du fond.
- **Conséquence à connaître** : s6 est la seule stratégie qui déclare un fond. Sous l'option, le fond de s6 est vide ; le retrait en
  cascade reste actif mais n'a rien à retirer. B3 diffère donc aussi de C2 par l'effet de la cascade. L'autre coupure possible,
  vider les variables dans s6 en gardant le fond, déclarerait un fond d'objets non utilisés, contre C5-7 ; elle n'est pas retenue.
- **Cascades sous C2, comptées dans les référentiels conservés** (relecture de la rédaction) : la cascade n'a pas de marque propre.
  On compte les rétrogradations d'un objet confirmé de s6 au cycle où un objet de son fond, confirmé, est retiré : c'est une borne
  haute. Résultat, en lecture seule, empreintes inchangées : **96**, soit 6 ou 12 par exécution sur les dix, **toutes au cycle 8**.
  Ce sont toutes les rétrogradations d'objets confirmés de s6 de ces référentiels. Chaque fois, les lots de prédictions confirmés
  au cycle 7 perdent la règle `s1a-4-4`, invalidée par le lot D au cycle 8.
- **Différence dans les faits** : sous sansVar, ces lots restent confirmés à la fin du cycle 8, qui est en 2013 et n'est pas
  évalué. À partir du cycle 9, les prédictions confirmées sont remplacées à chaque cycle ; l'effet sur les cycles évalués n'est pas
  établi d'avance. B3 rapporte, sous les deux conditions, les cascades, qui doivent être nulles sous sansVar, et les prédictions
  confirmées à la fin du cycle 8 et en vigueur au cycle 9.
- **Traçabilité** (règle 23) : l'option est écrite dans le référentiel (valeur étiquetée de la configuration du cycle 1) et dans les
  métadonnées JSON. Nom de condition `sansVar` ; référentiels dans `runs-E2G2v2-sansVar` et `runs-E2G2v2-S0-sansVar`, pour ne pas
  écraser ceux de C2.

### 5.2 Exécutions

5 graines de S2 et 5 de S0, soit 10 exécutions, mêmes graines de données et même graine maîtresse que C2 : s6 reste appariée à C2.
Durée : 4 136 à 8 169 s par exécution de 16 cycles d'après le journal de la campagne E2G2v2, trois en parallèle ; à l'essai à blanc,
sansVar a pris 521 s sur 8 cycles, contre 840 s pour C2. Deux processus en parallèle si la mémoire libre est juste au-dessus du
seuil de la charte, trois sinon.

### 5.3 Mesures et critère

- Q6u, Q6a, Q6b, Q6r, K2-sûreté, lots de prédictions produits et confirmés ; variables reçues par s6 à chaque cycle (fond
  enregistré), qui doivent être nulles.
- Δ = Q6u(C2) − Q6u(sansVar), moyenne sur les graines, avec les tirages de K2-qualité : index des inscriptions, strates, graine
  maîtresse 20261107, 10 000 tirages, quantiles de `scripts/g2_k2qualite.py`. Le générateur vérifie qu'il redonne le Δ gelé de C2
  contre C0 à 1e-12 près avant de calculer celui de B3.
- Plancher : P = max sur r = 1 à 5 de |Δ(C2 − A/A_r)|, sur le même jeu, avec les répliques de B4.
- **B3-variables**, par jeu (S2 principal, S0 confirmation) :
  - **apport des variables mesuré** : Δ > 0, p < 0,05 (part des tirages où Δ ≤ 0) et Δ > P ;
  - **effet négatif** : borne haute de l'intervalle à 95 % de Δ sous zéro ;
  - **pas d'effet mesurable** : sinon.
- K2-sûreté doit rester tenu sous sansVar ; il est rapporté.

### 5.4 Non-régression

Sans l'option, le code redonne C2 : l'exécution de C2 sur S2, graine 10, cycles 1 à 8, redonne à l'identique les décisions des
cycles 1 à 8 du référentiel conservé (objet, cycle, statut, motif). Lecture de 2013 seulement.

## 6. B4 : répliques A/A

### 6.1 Exécutions

- Répliques r = 2 à 5 du témoin A/A ; r = 1 est le témoin gelé. Graine maîtresse + 500 000 × r (`E3Run.java:234`) ; mêmes graines
  de données. S2 et S0 : 4 × 5 × 2 = 40 exécutions ; à l'essai à blanc, AA2 a pris 1 250 s sur 8 cycles. Avec B3, environ
  50 exécutions de 16 cycles, soit deux à trois nuits selon le nombre de processus.
- **Correction de nommage préalable** : le script de campagne écrit `-r1` en dur (`scripts/g2_campagne.py:159`), comme trois
  lecteurs (`G2H2aRules.java:90`, `G2Q6uSets.java:131`, `G2Inference.java:112`). Le suffixe devient celui de la réplique ; pour
  r = 1 rien ne change. Chaque réplique a son propre référentiel, `runs-E2G2v2[-S0]-AA/<jeu>-M0-g<g>-r<r>.xmi.gz` ; le contrôle
  d'empreinte avant et après vérifie qu'aucun référentiel existant n'est réécrit (D3-24).

### 6.2 Mesures et critère

- Par réplique : Q6u, et Δ(C2 − A/A_r) avec les tirages de K2-qualité.
- Par graine et cycle évalué : cycles où A/A_r ne confirme aucun lot de prédictions (cycles « tout ou rien »).
- Par état de K2-plans de la réplique : la statistique conjointe est-elle appliquée ? Si oui, son rapport de q-error, mesuré comme
  `G2Plans.java`. Fréquence du levier sur six graines d'apprentissage par graine de données (C2 et cinq A/A).
- **B4-plancher**, par jeu : **gain au-dessus du bruit d'apprentissage** si le Δ(C2 − C0) gelé de K2-qualité dépasse P, le plus
  grand |Δ(C2 − A/A_r)| des cinq répliques ; sinon **gain dans le bruit d'apprentissage**.
- Distribution du plancher, fréquence des cycles « tout ou rien » et fréquence du levier : descriptifs.

## 7. Essai à blanc sur 2013

- **B1** : états de fin des cycles 4 et 7, S2 graine 10 et S0 graine 0, candidats jugés contre A_5 et A_8. Contrôle des tailles.
  - Prédictions confirmées (relecture de la rédaction) : présentes à la fin du cycle 7 pour les deux graines (2 351 et 2 050
    axiomes actifs ; 12 et 6 lots confirmés au cycle 7), et à la fin du cycle 4 pour S0 graine 0 seulement (1 300 axiomes ; S2
    graine 10 : 93). F4 est donc construit sur trois des quatre états de l'essai.
  - Portes mutantes, mode isolé : une porte **sans aucun test** confirme tous les fautifs ; une porte **sans (V1e) ni (V1)**
    confirme les F1 dont la classe A n'a pas d'instance (sans (V1e) seul, (V1) rattrape F1 et F2a, car O^act contient O^e) ; une porte
    **sans (V2) ni (V2e)** confirme F2b et F3 ; une porte **sans (V1) ni (V2)** confirme F4 ; une porte qui **rejette tout** sans
    justification met tous les valides en conflit. Chacune doit faire échouer son critère.
  - Valides et F5 classés par la règle du §3.4 ; un valide mal construit entraîne une correction du générateur avant le gel.
- **B2** : PostgreSQL, S2 graine 10, présentation 2013J, statistique créée à la main (C2 ne l'applique pas en 2013) ; MG et MG'
  calculés ; N fixé (§4.2). Mutations : « avec » remplacé par « sans » doit donner « pas d'effet mesurable » ; un délai ajouté à
  « avec » doit donner « dégradation mesurée ». P7 extrait sur cet état.
- **B3** : non-régression du §5.4 ; une exécution sansVar sur S2 graine 10, cycles 1 à 8 : fond de s6 vide à chaque cycle ; critère
  calculé sur les cycles de 2013, avec le plancher de la réplique AA2, et une mutation qui inverse le signe de Δ.
- **B4** : une réplique r = 2 sur S2 graine 10, cycles 1 à 8 : nom du référentiel, aucun autre réécrit, graine maîtresse enregistrée ;
  critère calculé sur 2013.

**Résultats de l'essai à blanc** (14/11/2026, code 66cc550 ; sorties `results/G2/*-H2B*-blanc*.json`,
`results/G2/E2G2v2-H2B-blanc/`, `results/G2/rapport-H2B/generated-blanc/`, contrôles `results/G2/E2G2v2-H2B-blanc-controles.json`) :

- non-régression : C2 redonne à l'identique les 334 décisions des cycles 1 à 8 du référentiel conservé ; sansVar inscrite dans le
  référentiel et les métadonnées, absente de C2 ; réplique AA2 nommée en -r2, graine maîtresse décalée de 1 000 000 ; référentiels
  conservés d'E2G2v2 inchangés ;
- fond de s6 : 19 renvois sur 3 cycles et 12 cascades au cycle 8 sous C2 et AA2 ; aucun renvoi ni cascade sous sansVar ;
- B1 : aucun témoin refusé ; 70 fautifs sur S2 et 80 sur S0, tous détectés dans les deux modes ; aucun valide rejeté à tort ni mal
  construit en mode isolé ; chaque porte mutante fait échouer son critère ; de 18 à 40 min par état ;
- B2 : N fixé à 300 (§4.2) ; « avec » remplacé par « sans » donne « pas d'effet mesurable » ; le plan de Wp-02 ne change pas en 2013J ;
- B3 : Δ et son intervalle calculés sur 2013 ; signe inversé : « effet négatif » ; Δ doublé : « apport des variables mesuré » ;
- ces valeurs éprouvent les critères ; ce ne sont pas des résultats.

## 8. Sorties

- Générateur `results/G2/rapport-H2B/generer_h2b.py`, avec ses tests (Python standard, `python -I`), et lecteurs Java en lecture
  seule pour B1 et P7.
- `results/G2/rapport-H2B/generated/` : `chiffres-h2b.tex` (macros `\RinjDeuxCompl…`, variantes de S0 en `\RinjDeuxComplSzero…`,
  lettres seulement), tableaux `tab-h2b-*.tex` (`booktabs`, la thèse citée par ses étiquettes), `.dat` des figures, `MANIFESTE.json`
  (entrées et sorties avec leurs empreintes, version du code, état de l'arbre lu avant l'écriture).
- Rédaction des sorties : concepts sans accents, ni le mot « run », ni date, ni commit.

## 9. Ordre

1. Ce projet et l'écart D5-63, soumis à l'auteur.
2. Code avec ses tests : générateur de la banque et porte de B1, mesure de B2 et extraction de P7, option de B3 et sa
   non-régression, nommage des répliques de B4, générateur des sorties ; commit.
3. Essai à blanc sur 2013, rapport.
4. Gel par l'auteur ; critères commités seuls.
5. Avant les campagnes, commit à part : entrées E2G2v2-H2B et E2G2v2-S0-H2B du contrôle avant lancement, avec le commit du code
   et celui du gel ; correctif de l'état de l'arbre de `scripts/g2_h2b_fonds.py` (sorties de `results/` exclues, comme RunMetadata).
6. Campagnes en arbre propre, sous le verrou : B3 et B4 la nuit (deux à trois nuits) ; B1 sur S2 et sur S0 en parallèle, deux JVM,
   environ 5 h ; B2 seul, machine au repos, environ 1 h 30.
7. Extractions (ensembles de Q6u, fonds de s6), génération en arbre propre, commit des sorties, empreintes annoncées à la rédaction.

## 10. Ce que le lot ne dit pas

- Il ne change aucun verdict.
- B1 éprouve la fonction de décision de la porte sur des candidats construits et supposés stables. Il ne dit pas à quelle fréquence
  l'apprentissage produit des fautifs, ni comment se comporte l'algorithme 1 entier.
- B2 mesure l'effet d'une statistique sur une machine et une version de PostgreSQL.
- B3 mesure l'apport des connaissances confirmées à s6 seule, non celui de l'ontologie entière. Son Δ mêle l'effet des variables et
  celui des cascades du cycle 8, qui n'ont plus lieu sous sansVar ; les deux ne sont pas séparés.
- B4 mesure le bruit d'apprentissage de cette configuration, sur cinq répliques.
- Tout résultat est rapporté, même défavorable.

## 11. Corrections apportées au gel, d'après l'essai à blanc

Par rapport au projet commité le 13/11/2026 (e15a7b2) :

1. §3.3 : « F3 hors portée » est construite (F3H, 5 par état) et définie ; les descripteurs `fd:` ne sont pas construits. Le générateur
   tire les types des définitions ; deux F5 mal construits de l'essai de fumée l'ont montré nécessaire. Constat de l'essai : 29
   valides par état et aucune F3H ; les tailles sont gardées.
2. §3.4 : en mode mêlé, un conflit fondé est dit « fondé », et non « mal construit » : il vient d'un candidat confirmé avant le
   valide (relecture de la rédaction).
3. §4.2 : N = 300 blocs. La règle du projet plafonnait N à 30 ; à 30 blocs, la demi-largeur du témoin valait 0,085, loin du seuil de
   0,02. Second passage à 300 blocs sur décision de l'auteur (« Oui, 300 blocs ») ; le seuil est atteint à 300 blocs.
4. §7 : portes mutantes. Une porte sans (V1e) seul ne fait pas échouer B1-sûreté, (V1) rattrapant F1 et F2a ; elle est remplacée par
   une porte sans (V1e) ni (V1), et une porte sans aucun test est ajoutée.
5. §5.2, §6.1 et §9 : durées mesurées, ordre des campagnes, commit préalable des entrées du contrôle avant lancement et du correctif
   de l'extraction des fonds.

Aucun seuil ni aucune règle n'a été choisi pour retrouver une valeur. Les lectures de l'essai portent sur 2013 et une seule graine ;
elles éprouvent les critères et ne sont pas des résultats.
