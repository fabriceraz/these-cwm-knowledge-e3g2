# Plan d'analyse du lot H2-A : réanalyses a posteriori de H2, hors verdict

> Projet du 13/11/2026, à commiter seul, avec l'écart D5-60, avant tout calcul. Il tient lieu de critères : une fois commité, il
> n'est plus modifié ; toute modification est un écart D5-n, avec l'ancien et le nouveau texte.
> Demande de la rédaction : `Amélioration/demande-depot-h2a-2026-11-13.md` du dossier de la thèse, d'après la décision de l'auteur
> « Lot H2-A d'abord », prise après l'analyse `Amélioration/recommandations-h2-analyse-2026-11-13.md` d'une recommandation externe.

## 1. Statut, données lues, ce qui a déjà été vu

- **Hors verdict.** Les sept analyses sont descriptives. Elles ne changent ni les critères gelés de H2 (`docs/G2-criteres.md`,
  `docs/G2-criteres-v2.md`) ni le verdict d'E2G2v2 et d'E2G2v2-S0. Aucun test n'y porte de verdict ; les lectures reviennent à
  l'auteur (règle 11 de la rédaction).
- **Aucune exécution nouvelle.** Seules sont lues les sorties conservées des campagnes E2G2v2 (S2, graines de données 10 à 14) et
  E2G2v2-S0 (S0, graines 0 à 4), et leurs référentiels conservés, en lecture seule, empreinte SHA-256 contrôlée avant et après.
- **Données de 2014.** Les cycles évalués sont 9, 10, 11, 13, 14 et 15 (présentations 2014B et 2014J) ; les cycles 12 et 16, sans
  vérité « à suivre à la fenêtre suivante », ne sont pas évalués. Aucun réglage n'est fait ; les décisions de 2013 ne sont lues que
  comme historique des objets (P5).
- **Ce qui a déjà été vu avant ce plan** :
  - exploration de la rédaction, sur S2 : le repère trivial (F1 de 0,491), la précision et le rappel de C0 et de C2, l'explication
    du témoin A/A (graine 11 au cycle 10, graine 13 au cycle 11) et l'écart C2 − C0 de Q6u par module ;
  - session principale, demande A2 : les états d'A/A sans prédiction confirmée (graine 11 au cycle 10, graine 13 aux cycles 11 et 12)
    et l'absence de prédiction aux cycles 12 et 16, lues dans les traces de la campagne ;
  - thèse : Q6u sous C1 par graine (D5-57), donc les écarts C2 − C1 par graine, sur S2 et S0 ; le tableau des indicateurs par
    condition (axiomes actifs, objets confirmés, invalidations), Q6r par condition, K2-sûreté ; le tableau de K2-plans par requête,
    dont Wp-02.

## 2. Sources et contrôles d'entrée

Sources, en lecture seule :

- ensembles de Q6u : `results/G2/E2G2v2-Q6u-ensembles.json` et `-ensembles-C1.json` ; mêmes fichiers pour `E2G2v2-S0` ;
- K2-qualité gelé : `results/G2/E2G2v2-K2qualite.json` et `E2G2v2-S0-K2qualite.json` ;
- sorties des exécutions : `results/G2/E2G2v2/<condition>/` et `results/G2/E2G2v2-S0/<condition>/` ; verdicts
  `results/G2/E2G2v2-verdict.json` et `E2G2v2-S0-verdict.json` ;
- référentiels : `%LOCALAPPDATA%/cwmk-g2/runs-E2G2v2[-S0]-<condition>/` (P2 et P5 seulement) ;
- plans : `results/G2/E2G2v2-plans.json` et `E2G2v2-S0-plans.json` (P7).

Le générateur s'arrête, sans rien écrire, si l'un de ces contrôles échoue :

1. le Q6u recalculé de chaque exécution, à partir des ensembles, égale le Q6u enregistré, à 1e-9 près ;
2. les fichiers d'ensembles de C1 et des ablations reposent sur les mêmes cycles, inscriptions étiquetées, vérités et déductions que
   le fichier gelé de la campagne, et leurs contrôles sur Q6a et Q6b sont tous verts (`controlesEnEcart` nul) ;
3. **mêmes tirages que K2-qualité** : l'index des inscriptions, les strates (jeu, présentation, module), le générateur aléatoire, la
   graine maîtresse 20261107 et les 10 000 tirages sont ceux de `scripts/g2_k2qualite.py`. Le générateur recalcule avec ses propres
   tirages le Δ de C2 contre C0, celui de C2 contre A/A et leurs intervalles, et les compare à ceux du fichier K2-qualité gelé, à
   1e-12 près, sur S2 et sur S0.

## 3. Définitions communes

Pour une exécution et un cycle évalué t :

- L_t : inscriptions étiquetées du cycle ; P_t ⊆ L_t : celles qui sont « à suivre à la fenêtre suivante » ;
- A_t : inscriptions déduites (`deduits`), restreintes à L_t ; B_t : inscriptions prédites (`predits`), restreintes à L_t ;
  U_t = A_t ∪ B_t ;
- pour un ensemble X ⊆ L_t : précision |X ∩ P_t| / |X|, non définie si X est vide ; rappel |X ∩ P_t| / |P_t| ; F1 comme
  `scripts/g2_k2qualite.py`, nul si X et P_t sont vides.

Moyennes, comme Q6u : moyenne sur les cycles évalués de l'exécution, puis moyenne sur les cinq graines. Pour la précision, un cycle
où X est vide est laissé de côté, et le nombre de cycles retenus est rapporté ; s'il n'en reste aucun, la valeur est « --- ».
Intervalles : percentiles 2,5 % et 97,5 % des tirages, avec la fonction de quantile de `g2_k2qualite.py`.

## 4. Les analyses

### P1. Non-infériorité de C2 face à C1 sur Q6u (S2 et S0)

- Δ = moyenne sur les graines de Q6u(C2, g) − Q6u(C1, g). Pour chaque tirage de K2-qualité, Δ est recalculé avec les mêmes poids.
  Rapportés : Δ observé, intervalle à 95 %, et Δ observé par graine.
- **Marge** m, proposée par ce plan, après lecture des données de 2014, et soumise à l'auteur avec le commit du plan :
  - planchers A/A gelés, signés, tels que les fichiers K2-qualité les enregistrent (Δ de C2 contre A/A) : 0,009554602822511948 sur
    S2 et −0,007830003537027164 sur S0 ;
  - m = la valeur absolue de ce Δ, soit 0,009554602822511948 sur S2 et 0,007830003537027164 sur S0 ;
  - justification : K2-qualité, tel que le lit le script de verdict gelé (D5-27, lecture 2), compare Δ à |Δ(C2 − A/A)|. Le plancher
    du critère est donc cette valeur absolue ; le signe dit seulement si le témoin est au-dessus ou au-dessous de C2. Prendre le Δ
    signé ferait de P1, sur S0, un test de supériorité (borne basse au-dessus de +0,0078), et non plus de non-infériorité ;
  - ces valeurs ont été gelées comme planchers de K2-qualité, non comme marges de non-infériorité : la marge est un choix a
    posteriori, déclaré par D5-60 ;
  - traçabilité : l'auteur a d'abord répondu « Valeur absolue (Recommandé) » à la rédaction, puis « Le plan décidera », de
    préférence à cette réponse (registre, lignes 300 et 301) ; le plan propose donc la valeur absolue, et l'auteur la valide en
    accordant le commit du plan.
- La non-infériorité est dite **tenue** si la borne basse de l'intervalle à 95 % de Δ est strictement au-dessus de −m.
- **Contraste de structure, C2 contre C1**, par graine et en moyenne, avec les définitions déjà publiées :
  - axiomes actifs et objets confirmés à la fin du cycle 16 (`size.activeAxioms`, `size.confirmed` du dernier cycle) ;
  - invalidations par exécution, sur les 16 cycles (somme des `validationRegles.invalidees`) ;
  - Q6r moyen, avec la définition du tableau des conditions de la thèse ;
  - concepts insatisfiables et cycles incohérents, tels que K2-sûreté les compte.

### P2. Q6u des ablations sans R, sans A, sans D et sans M (S2 et S0)

- Ensembles extraits par `G2Q6uSets`, option `g2.q6uConditions=sansR,sansA,sansD,sansM`, déjà présente (D5-57) : aucun changement de
  code. Une extraction par campagne, en lecture seule sur les référentiels, sous un créneau du verrou.
- Rapportés : Q6u par graine et en moyenne ; d_X(g) = Q6u(X, g) − Q6u(C2, g) ; à côté, d_AA(g) = Q6u(C2, g) − Q6u(A/A, g) de la même
  graine, et le nombre de graines où |d_X(g)| dépasse |d_AA(g)|. Aucun test.
- « Sans A » doit redonner C2, aucune décision ne différant : c'est un contrôle, rapporté comme tel et non comme un résultat. S'il
  ne redonne pas C2, l'écart est rapporté.

### P3. Décomposition de Q6u et repère trivial (S2 et S0)

- Pour C0, C1, C2, C2v1 et A/A : précision, rappel et F1 moyens de U_t, de A_t seul et de B_t seul. Le F1 moyen de U_t est Q6u ;
  ceux de A_t et de B_t sont les Q6a et Q6b moyens de la thèse.
- **Repère trivial** : X = L_t, toutes les inscriptions étiquetées du cycle. Précision |P_t| / |L_t|, rappel 1. Moyenne sur les
  cycles évalués, puis sur les jeux de données (cinq sur S2, un sur S0).
- Définitions en une phrase, pour le tableau des indicateurs de la thèse :
  - précision de l'union : part des inscriptions signalées par l'ontologie active ou par les prédictions qui sont « à suivre à la
    fenêtre suivante » ;
  - rappel de l'union : part des inscriptions « à suivre à la fenêtre suivante » que l'ontologie active ou les prédictions signalent ;
  - précision et rappel de A_t, de B_t : mêmes grandeurs pour les seules déductions, pour les seules prédictions ;
  - repère trivial : F1 obtenu en signalant toutes les inscriptions étiquetées du cycle ; il ne dépend que des données.

### P4. Gain par module (S2 et S0)

- Pour un module M : L_t^M, P_t^M et U_t^M sont les restrictions à ses inscriptions. Q6u^M(c, g) est la moyenne du F1 de U_t^M sur
  les cycles évalués où L_t^M n'est pas vide. Δ^M = moyenne sur les graines de Q6u^M(C2, g) − Q6u^M(C0, g).
- Intervalle à 95 % : les tirages de K2-qualité, restreints aux inscriptions du module, ce qui revient à un bootstrap apparié par
  strate (jeu, présentation) dans le module.
- Rapportés par module : Q6u^M de C0 et de C2, Δ^M, son intervalle, et le nombre de couples (graine, cycle) retenus.
- `plot-h2a-modules.dat` (S2) et `plot-h2a-modules-szero.dat` (S0) : une ligne par module, dans l'ordre alphabétique, colonnes
  `module,czero,cdeux,delta,bas,haut,couples`.

### P5. Règles confirmées sous C2 et taux de base (S2)

- **Règles** : dans les cinq référentiels de C2 sur S2, les objets de sorte règle (axiome de sous-classe de s1, sorte « stricte ») ou
  règle à exceptions (descripteur `regle:…`, sorte « à exceptions »), au sens de `ValidityEvaluator.kind`, **en vigueur** à au moins
  un cycle évalué.
- **En vigueur au cycle t** : comptée par Q6r au cycle t, c'est-à-dire dont la dernière décision à un cycle au plus t est
  `confirmed`, comme pour O^act (déf. 5.3), et qui n'est donc pas invalidée, quel que soit le cycle de la décision de confirmation.
  Les règles comptées par Q6r sont confirmées en 2013 et lues sur les cycles évalués de 2014. Le contrôle du lecteur (Q6r recalculé
  égal au Q6r enregistré) vérifie que cette lecture est bien celle de Q6r.
- Pour chacune : antécédent et conséquent en noms de l'ontologie ; sorte ; cycles de confirmation (décisions `confirmed`, tous
  cycles) et d'invalidation (`validationRegles.invalidees`) ; précision : nombre d'inscriptions couvertes justes sur nombre
  d'inscriptions couvertes, cumulés sur les cycles évalués où la règle est en vigueur, avec le décompte de Q6r
  (`S1WindowedRules.hits`) ; taux de base du conséquent : même décompte sur toutes les inscriptions étiquetées des mêmes cycles ;
  gain : précision sur taux de base.
- Une ligne par règle distincte (même antécédent, même conséquent, même sorte), décomptes cumulés sur les graines, avec le nombre de
  graines où elle est confirmée.
- **Par cycle évalué** : Q6r moyen sur les exécutions qui ont une règle en vigueur (valeur enregistrée `Q6.r`) et taux de base moyen
  des conséquents de leurs règles en vigueur ; `plot-h2a-regles.dat`, colonnes `cycle,qsixr,tauxBase`.
- **Mise en œuvre** : un lecteur Java en lecture seule, qui réutilise `S1WindowedRules` et `WindowFeatures` sans réécrire le calcul
  des items, écrit `results/G2/E2G2v2-H2A-regles.json`. Contrôle : le Q6r qu'il recalcule pour chaque exécution et chaque cycle
  évalué égale le Q6r enregistré, à 1e-9 près ; sinon il s'arrête.

### P6. Le témoin A/A cycle par cycle (S2 et S0)

- Pour chaque graine g et chaque cycle évalué t : F1 de U_t sous C2 et sous A/A ; lots de prédictions produits et confirmés sous
  chacun (`predictions.produites`, `predictions.confirmees`).
- T0(g) : cycles évalués où A/A n'a confirmé aucun lot (`confirmees` nul).
- Part de l'écart venue de T0(g) : somme sur T0(g) de F1(C2) − F1(A/A), divisée par la somme sur tous les cycles évalués. Elle n'est
  rapportée que si ce dénominateur est positif ; sinon « --- ».

### P7. Wp-02 : non faisable sur les sorties conservées

Les plans conservés ne gardent, par requête, que le nombre de nœuds, la q-error à la racine et la q-error maximale, et la forme du
plan. Ni les cardinalités estimées et observées nœud par nœud, ni les colonnes de la statistique conjointe ne sont conservées. P7
n'est pas fait ; l'item passe au lot H2-B, qui demande PostgreSQL. Le rapport le dit.

## 5. Sorties

- Générateur : `results/G2/rapport-H2A/generer_h2a.py`, avec `test_generer_h2a.py` (Python standard, `python -I`). Il ne lit que les
  sources du §2 et les deux extractions de P2 et de P5.
- `results/G2/rapport-H2A/generated/` :
  - `chiffres-h2a.tex` : macros `\RinjDeuxPost…`, lettres seulement ; variantes de S0 en `\RinjDeuxPostSzero…` ;
  - `tab-h2a-*.tex` : tableaux `booktabs`, qui citent la thèse par ses étiquettes ;
  - `plot-h2a-modules.dat`, `plot-h2a-modules-szero.dat`, `plot-h2a-regles.dat` ;
  - `MANIFESTE.json` : entrées et sorties avec leurs empreintes, version du code, état de l'arbre.
- Rédaction : aucun numéro écrit en dur, concepts sans accents, ni date ni commit dans les tableaux, ni le mot « run ».
- Valeurs : 4 décimales pour les écarts, 3 pour F1, précision et rappel, 3 pour les taux et les gains.

## 6. Ordre

1. Commit de ce plan et de l'écart D5-60, seuls.
2. Code : le lecteur de P5 avec ses tests, le générateur avec ses tests ; commit.
3. Extractions sous créneaux du verrou, en lecture seule : `G2Q6uSets` pour les ablations de S2 et de S0, puis le lecteur de P5.
4. Génération en arbre propre, commit des sorties, empreintes annoncées à la rédaction. Le bootstrap, en Python, compte comme Python
   lourd pour le verrou.

## 7. Ce que le lot ne dit pas

- Il ne change aucun verdict, et la marge de P1 est lue a posteriori.
- Les modules partagent la même dérive et les mêmes graines : P4 n'est pas une validation sur une population exclue.
- P5 décrit les règles ; il n'annonce pas qu'elles expliquent l'attente non vérifiée de la thèse.
