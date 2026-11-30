# Diagnostic d'E2G2 et solutions proposées

> 07/11/2026, après le verdict d'E2G2 (H2 partiellement confirmée, `results/G2/E2G2-verdict.json`). Les chiffres viennent de
> `results/G2/E2G2-diagnostic.json` (script `scripts/g2_diagnostic_e2g2.py`), de `results/G2/E2G2-K2temps.json` et de
> `results/G2/E2G2-K2qualite.json`. Openllet est écarté de l'analyse, à la demande de l'auteur (proposition S16).
> Ce diagnostic lit les résultats de 2014 : toute correction qui en découle est fondée sur un mécanisme, pas sur un chiffre, et doit être
> évaluée sur des données neuves (section 4).

## 1. Le constat central

Sous C2 et A/A, aucun lot de prédictions n'est confirmé en 2014. Q6b vaut donc 0 et Q6u se réduit à Q6a, identique dans toutes les
conditions. Or chaque ablation qui retire **un seul** lot rend les prédictions :

| Condition | Q6a 2014 | Q6b 2014 | Objets confirmés (moyenne 2014) |
|---|---|---|---|
| C0 | 0,476 | 0 | 0 |
| C1 | 0 (O^act ∪ A_t incohérente) | 0,647 à 0,657 | 59,2 |
| **C2** | 0,476 | **0** | 25,6 |
| sans Q | 0,476 | 0,632 à 0,652 | 16,2 |
| sans B | 0,476 | 0,534 à 0,661 | 38,0 |
| sans C | 0,476 | 0,505 à 0,658 | 19,4 |

La combinaison complète des lots C, O, Q et B est la pire des conditions sûres pour la qualité. Le défaut n'est pas statistique : il est
dans l'algorithme, les seuils et la représentation des règles apprises.

## 2. Problèmes, preuves et solutions

### A. Algorithme 1 et lots

**A1. Des règles statistiques deviennent des axiomes stricts.** Les sept règles TBox confirmées sous C2 ont une confiance de 0,72 à 0,93
(`s1a-2-1` : 0,784 ; `s4a-3-1` : 0,715). Toutes concluent sur `PreditReussite` ou `PreditARisque`. Une règle vraie à 78 % devient
`EtudiantActif ⊑ PreditReussite`, vraie pour **tous** les étudiants actifs. Avec `PreditARisque ⊓ PreditReussite ⊑ ⊥`, toute prédiction
« à risque » portant sur un étudiant actif devient une contradiction. C'est l'axiome le plus présent dans les justifications enregistrées.
En monde ouvert, aucune donnée ne contredit jamais cette règle : `PreditReussite` n'est jamais observé. Seules les prédictions la
contredisent, et elles perdent.

> **S1. Statut des règles apprises.** Une règle n'entre dans la TBox que si elle est stricte sur les données : borne basse de Wilson de
> la confiance ≥ 0,98, et aucun contre-exemple sur les fenêtres étiquetées, vérifié en monde clos par μ. Une règle à exceptions devient
> un `StatisticalDescriptor` du paquetage Learning (déjà au métamodèle) : elle sert de variable à s6 par la boucle hybride (C5-7), sans
> entrer dans O^act. C'est la séparation entre connaissance logique et connaissance statistique que le chapitre 5 suppose sans l'imposer.

**A2. Le conflit acquis donne la priorité au premier occupant.** C5-9 met le *nouveau* candidat en quarantaine et se contente de
« signaler » les objets de sa justification. Or C5-10 invoque la section 5.2.3 : « aucun n'a de priorité sur l'autre ». Les traces
montrent l'effet. Sous C2 g0, les règles `s1a-2-*` sont en conflit avec les prédictions confirmées aux cycles 3 à 5. Elles sont
confirmées au cycle 6, le seul où le lot de prédictions (q = 0,63) reste sous le seuil. Ensuite, 14 lots de prédictions sur 14 sont
bloqués. Sous A/A g4, les règles entrent au cycle 3, et aucun lot n'est jamais confirmé. Le résultat dépend de l'ordre d'arrivée, et non
de la qualité.

> **S2. Arbitrage symétrique.** Lors d'un `acquiredConflict`, comparer le candidat aux objets confirmés de sa justification, sur la même
> grandeur commensurable : la validité différée (lot V) pour les objets confirmés, la qualité calibrée pour le candidat. Le moins valide
> cède : soit le candidat reste en quarantaine, soit les objets confirmés sont rétrogradés (Retirer(k, tentative)) et le candidat est
> décidé au cycle suivant. Égalités départagées par l'ordre fixe du catalogue. La proposition 5.2 tient : un seul côté est confirmé à la
> fois. À écrire comme C5-11.

**A3. Aucune validation après confirmation, dans E2G2.** Le lot V (validation différée) n'existe que dans la gouvernance (E3). Sous M0,
une règle confirmée n'est jamais confrontée à la vérité des fenêtres suivantes. Une règle fausse à 22 % reste confirmée 14 cycles.

> **S3. Validation différée dans la réinjection.** Une règle confirmée dont la conclusion porte sur un concept jugeable est réévaluée
> après D = 3 cycles sur la vérité devenue disponible. Si la borne de Wilson de sa validité passe sous `seuilValidite` (0,66), elle est
> rétrogradée. L'évaluateur ne lit aucune fenêtre postérieure au cycle courant (règle 16).

**A4. Un lot de prédictions forme un seul objet.** Un lot porte toutes les assertions d'une fenêtre, jusqu'à environ 3 100 axiomes au
cycle 5. Une seule assertion contradictoire bloque tout. Le lot n'est jamais réobservé (un nouvel objet par fenêtre) : il vit au plus un
cycle.

> **S4. Granularité.** Un lot par module et par fenêtre, et une réparation minimale : retirer du lot les assertions présentes dans la
> justification, enregistrer ce retrait, puis décider le reste. Coût : environ 7 lots par fenêtre au lieu d'un. Sans S1 ou S2, la
> réparation retirerait presque tout, puisque presque tous les étudiants signalés sont actifs : S4 complète S1 et S2, sans les remplacer.

**A5. Seuils par famille fixés à la médiane (lot Q).** La règle de C5-1 prend θ_acc = médiane de q de la famille sur 2013. Elle admet donc
par construction la moitié des candidats de chaque famille, quelle que soit leur nature. Pour la famille logique, θ_acc = 0,71 contre 0,85
en E2 ; sans le lot Q, les règles ne passent pas, et les prédictions reviennent (Q6b = 0,632 à 0,652).

> **S5. Seuils liés au sens de la famille.** Pour la famille logique, le seuil découle de S1 (règle stricte), et non d'un quantile. La
> règle de la médiane reste pour les familles « assertion », « correspondance » et « statistique », où un objet faux n'en contredit pas
> d'autres. Pour les règles, exiger aussi un gain sur le taux de base (lift) : 0,78 de confiance pour « pas à suivre » quand le taux de
> base est de 0,65 à 0,71 dans les fenêtres évaluées (`results/G2/E2G2-Q6u-ensembles.json`) apporte très peu d'information.

### B. Ontologie et axiomes

**B1. `EtudiantActif` est presque universel.** Un seul clic dans la fenêtre suffit (`aActivite(i, a_i)`, `E3Abox`). Toute règle dont
l'antécédent est `EtudiantActif` vise presque toute la population, d'où des règles très générales et peu informatives.

> **S6.** Ne pas toucher l'ontologie gelée sans décision explicite. Avec S1, ces règles n'entrent plus dans la TBox, et le problème
> disparaît. Option, à décider : définir `EtudiantActif` par `ActiviteReguliere`, ce qui change l'empreinte de l'ontologie et demande un
> nouveau gel.

**B2. `PreditReussite` ne veut pas dire « réussite ».** s1 étiquette `PreditReussite` toute inscription non « à suivre » à la fenêtre
suivante (`S1WindowedRules`, ligne 85). Le nom induit le lecteur en erreur, en particulier dans les justifications et les explications
d'E4.

> **S7.** Renommer en `PreditSansSuivi` dans la prochaine version gelée de l'ontologie, ou documenter le sens exact dans la thèse.

**B3. La séparation de D5-13 rend Q6a insensible à la réinjection logique.** Les prédictions et les règles concluent sur `Predit*`,
jamais sur `EtudiantASuivre`. Q6a ne peut donc pas bouger sous C2, sauf par incohérence : il vaut 0,476 partout, et 0 sous C1.

> **S8.** Garder la séparation, qui protège le domaine, mais mesurer la réinjection logique ailleurs (indicateur Q6r, S9).

**B4. La dépendance fonctionnelle `Programme ⊑ ≤1 rattacheA` contredit `ProgrammeBidisciplinaire`.** C'est le seul objet en
`domainConflict` : une même dépendance, décidée à chaque cycle (16 décisions), dans tous les runs. Le domaine prévoit des programmes
bidisciplinaires que les données ne contiennent pas. Le rejet est correct, et la `ChangeRequest` (une seule) l'est aussi.

> Rien à corriger dans l'algorithme. Pour la thèse : signaler que K2-exercice repose, pour ce motif, sur un seul objet (S10).

### C. Indicateurs

**C1. Les graines d'apprentissage ne font pas varier 2014.** Q6u vaut exactement 0,47615 pour les 15 runs C0, C2 et A/A. Le plancher A/A
est nul, et cinq graines valent une seule réplication. Le bootstrap des inscriptions mesure la variabilité de l'échantillon, pas celle du
système.

> **S9.** Répliquer sur les graines de données (S2, graines 10 à 14, neuves), pas seulement sur les graines d'apprentissage. Ajouter
> deux indicateurs : **Q6r**, la précision des conclusions des règles confirmées sur les inscriptions qu'elles couvrent, contre la vérité
> à court terme ; et le **taux de lots de prédictions confirmés**. Q6u seul ne voit pas une règle fausse qui bloque tout.

**C2. Q6 n'a pas de vérité aux cycles 12 et 16.** Six cycles sur huit portent K2-qualité. C'est une limite connue, à rapporter.

### D. Critères

**D1. Le test de K2-qualité n'était pas écrit.** J'ai appliqué celui de K-qualité d'E2 (bootstrap stratifié). Ici sans effet, Δ valant 0.

**D2. K2-exercice est satisfait par un objet unique.** `domainConflict` vient d'une seule dépendance, et `dataConflict` est presque
impossible sous le lot C, qui reclasse en `acquiredConflict` tout conflit impliquant un objet acquis.

> **S10.** Exiger au moins deux objets distincts par motif, et compter les objets, pas les décisions.

**D3. K2-temps n'avait pas de levier exploitable** (section E).

**D4. Quatre révisions après le gel** (D5-12 à D5-15). Chacune est justifiée et consignée, mais l'ensemble affaiblit le préenregistrement.

> **S11.** Avant tout gel, faire sur 2013 un essai à blanc de chaque critère : chaque critère doit pouvoir être exercé, varier entre les
> conditions et échouer. Un critère qui ne le peut pas est reformulé avant le gel, pas après.

### E. Charge SQL

**E1. Le seul levier physique ne peut pas agir.** La statistique conjointe vise W2-02, un filtre sur une seule table, sans jointure, qui
dure 2,8 à 3,7 ms. Une meilleure estimation ne change aucun plan. W2-01 représente 55 à 65 % du temps total et n'a aucun levier. Sous M0,
aucune structure n'est confirmée : la seule candidate, la dépendance `s2-1-1`, est rejetée.

> **S12 (charge).** Construire W', gelée avant les mesures, à partir des types de connaissance réinjectables : (1) le filtre de W2-02
> joint aux tables de clics et d'évaluations, pour que l'estimation des cardinalités pèse sur l'ordre des jointures ; (2) des requêtes
> simplifiables par une dépendance confirmée (proposition 5.6), si s2 en produit. Pour les statistiques, mesurer l'erreur d'estimation
> (q-error = max(estimé/réel, réel/estimé), lue par `EXPLAIN ANALYZE`) plutôt que le temps : elle est déterministe, ne dépend pas de la
> machine et suit la leçon d'E3 (aucun critère sur un temps).

### F. Processus

**F1. Onze runs ont échoué au démarrage** (code 0xC0000142, échec d'initialisation d'une DLL), lors du lancement simultané des JVM.

> **S13.** Décaler les démarrages de quelques secondes et relancer automatiquement une fois un run qui échoue en moins de 10 s.

**F2. Le diagnostic lit 2014.** D5-15 et ce document ont lu les résultats de 2014.

> **S14.** Fonder chaque correction sur un mécanisme écrit avant toute nouvelle mesure, la geler, régler sur 2013 seulement, puis
> l'évaluer sur les données S2 neuves (graines 10 à 14). Une relance d'E2G2 sur 2014 se rapporte comme une confirmation *a posteriori*,
> pas comme un test de H2.

### G. Modèles et métamodèles

**G1. Les valeurs par défaut ne sont pas écrites dans le XMI.** EMF n'écrit pas un attribut égal à sa valeur par défaut : 201 décisions
par run (toutes celles de niveau `tbox`) n'ont pas d'`entryLevel`, et les décisions `tentative` n'ont pas de `status`. Tout lecteur
externe, en particulier le rejoueur Python d'E4G2, doit connaître ces valeurs par défaut, sinon il classe mal ces décisions.

> **S15.** Rendre ces attributs `unsettable` dans `models/g2/*.ecore`, ou ajouter un littéral initial `unspecified`, pour que la valeur
> soit toujours écrite. À défaut, documenter les valeurs par défaut dans `spec/audit-spec.md` et les tester dans le rejoueur.

**G2. Pas de représentation des règles à exceptions.** Une règle apprise est soit un axiome DL strict, soit rien. Le paquetage Learning a
un `StatisticalDescriptor` (kind, estimate, sampleSize) que la réinjection n'utilise pas pour les règles.

> Couvert par S1.

**G3. Un lot de prédictions est un `AcquiredKnowledge` de plusieurs milliers d'axiomes.** Couvert par S4.

### H. Openllet

> **S16.** Abandonner Openllet dans la génération 2, à la demande de l'auteur : HermiT seul, KI-oracles retiré d'E2G2-I, `DualOracle`
> en mode simple. À consigner comme écart D5-18, avec l'ancien et le nouveau texte des critères concernés.

## 3. Priorités

| Rang | Solutions | Effet attendu | Coût |
|---|---|---|---|
| 1 | S1, S5 | Supprime la cause directe du blocage : plus de règle à exceptions dans la TBox | Moyen : admission stricte, contrôle en monde clos, `StatisticalDescriptor` |
| 2 | S2, S3 | Supprime la dépendance à l'ordre d'arrivée ; une règle fausse finit retirée | Moyen : C5-11, réutilise le lot V |
| 3 | S9, S10, S11 | Critères et indicateurs capables d'échouer et de varier | Faible |
| 4 | S12 | K2-temps devient testable, sans critère sur un temps | Moyen : W' et lecture des plans |
| 5 | S4 | Moins de blocages en bloc | Moyen : plus d'objets, plus de tests |
| 6 | S13, S15, S16 | Robustesse et lisibilité des traces | Faible |
| 7 | S6, S7 | Ontologie plus juste | Nouveau gel de l'ontologie |

## 4. Comment les évaluer sans biais

1. Écrire les corrections retenues (C5-11 et suivantes) dans `spec/corrections-g2.md`, avec les tests qui doivent échouer sans elles.
2. Régler sur 2013 seulement, sous `g2.lastCycle = 8`.
3. Geler des critères révisés (S10, S11, Q6r, W') après un essai à blanc sur 2013.
4. Évaluer sur S2 (graines de données 10 à 14, neuves), puis rejouer E2G2 sur 2014 comme confirmation a posteriori, rapportée comme
   telle.
5. Garder les résultats actuels d'E2G2 : ils sont le constat qui motive les corrections, et la thèse les rapporte.
