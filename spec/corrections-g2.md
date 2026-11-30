# Spécification v2 : corrections des chapitres 5 et 6 pour la génération 2

**Validé par l'auteur le 05/11/2026**, recommandations P1 à P5 et utilité à validation différée (C6-7) comprises. Ce document fait foi pour la génération 2 ;
`spec/chapitre5-complet-2026-11-03.pdf` et `spec/chapitre6-complet-2026-11-03.pdf` restent la référence de la génération 1. Aucun résultat d'E1 à E4 n'en dépend.

Les corrections sont nommées **C5-n** (chapitre 5), **C6-n** (chapitre 6) et **MM-n** (métamodèle). Le numéro entre parenthèses renvoie à
`docs/analyse-reajustements-E2-E4.md`. Chaque correction est rattachée à un lot, désactivé par défaut ; sans option, le code redonne les décisions d'E3.

Hors de ce document : l'ontologie, μ, les contraintes A2 et le capteur (étape 2), et les règles de verdict (R6, critères gelés de l'étape 5).

## 1. Points arbitrés

Décidés par l'auteur le 05/11/2026 : la recommandation est retenue sur les cinq points.

| # | Question | Décision | Choix écarté |
|---|---|---|---|
| P1 | Position dans la chaîne : une par famille, comme le prévoient les sections 6.3.3 et 6.4.2, ou une seule ? | **Une seule position**, avec des seuils propres à chaque famille à chaque position (C6-3). Sur 16 cycles, les indicateurs par famille porteraient sur trop peu d'objets, et la proposition 6.7 reste vraie telle quelle | Une position par famille, conforme au texte actuel, avec jusqu'à cinq positions à régler |
| P2 | Un objet rejeté pour qualité insuffisante peut-il revenir ? | **Oui** (C5-5). Sinon, une règle faible au cycle 3 ne peut plus jamais être confirmée, même si elle devient forte au cycle 10. L'ampleur du cas n'est pas mesurée | Réouverture limitée aux expirations, seul cas mesuré (16 965 décisions) |
| P3 | Coût : temps CPU, ou proxy ? | **Proxy déterministe à plusieurs composantes**, calibré sur le temps CPU de 2013 (C6-1). Il prolonge votre décision d'E3, garde les runs comparables à l'octet et évite le biais de D2-22 | Temps CPU mesuré, avec conditions alternées et témoin A/A ; un run ne serait plus reproductible à l'identique |
| P4 | Retrait d'une connaissance utilisée comme fond par s6 | **Retrait en cascade** de ce qui en dépend (C5-7) | Pas de cascade : les prédictions restent jusqu'au remplacement du cycle suivant, avec un support retiré |
| P5 | Précision des décisions | **Décider sur les valeurs telles qu'enregistrées**, sans changer le type `Float` (C5-3) | Passer les grandeurs de décision en `Double` dans le métamodèle, ce qui demande d'adapter l'auditeur et le rejoueur |

## 2. Synthèse

| Id | Élément | Correction | Lot | Source |
|---|---|---|---|---|
| C5-1 | Déf. 5.5 | Seuils θ_rej, θ_acc par famille | Q | A1 |
| C5-2 | Section 5.2.2 (qualité) | q commensurable dans une famille, borne de Wilson, précision calibrée pour s6 | Q | A2, A3 |
| C5-3 | Déf. 5.5, alg. 1 | Décision sur les valeurs enregistrées | C | A8, M6 |
| C5-4 | Section 5.2.5, alg. 1 | Rétrogradation puis vraie quarantaine | C | A4 |
| C5-5 | Déf. 5.6, fig. 5.1, alg. 1 | Nouvelle opération Rouvrir | C | A5 |
| C5-6 | Alg. 1 | Réouverture après une révision de O^e | C | A6 |
| C5-7 | Section 5.5.3, déf. 5.6 | Boucle hybride limitée, fond par exécution, retrait en cascade | B | section 6.1 |
| C5-8 | Section 5.5.4 | Mémoire de s2 sans fausser C_coh | B | section 6.1 |
| C5-9 | Déf. 5.4, 5.5 | Test (V2e) : un conflit acquis révélé par les données va en quarantaine | C | `spec/ontologie-g2-relecture.md` |
| C6-1 | Éq. 6.5, section 6.2.4 | Proxy à plusieurs composantes | G | G1 |
| C6-2 | Alg. 2 | Maintenance imputée au budget | G | G1 |
| C6-3 | Déf. 6.9, section 6.3.3 | Une position, des seuils par famille, politique complète | Q | A1, A10 |
| C6-4 | Déf. 6.10 | d_t sur une fenêtre ≥ w + H | C | G2 |
| C6-5 | Section 6.2.4 | q_min par famille | Q | conséquence de C5-2 |
| C6-6 | Déf. 6.15, prop. 6.5 | J1 sans texte, J2 sur les valeurs enregistrées | G | D4-7, D4-27 |
| C6-7 | Éq. 6.6, 6.7, alg. 2 | Utilité à validation différée | V | L2 |
| MM-1 à MM-10 | Fig. 5.2 et 6.3 | Traces en standard, structurées | G, V | M1 à M6, M10, X1, L2 |

## 3. Chapitre 5

### C5-1. Seuils par famille (déf. 5.5)

**Ancien** : θ = (θ_rej, θ_acc, r, w, ρ).

**Nouveau** : θ = ((θ_rej^f, θ_acc^f, r^f)_{f ∈ F}, w, ρ), où F = {logical, structural, statistical, correspondence, assertion}, et 0 ≤ θ_rej^f ≤ θ_acc^f ≤ 1 pour tout f.
Dans P_θ, f est la famille de k. La condition d'invalidation devient : proportion de lignes refusées sur w cycles > 1 − θ_acc^f.

θ ⪯ θ' si θ_rej^f ≤ θ'_rej^f, θ_acc^f ≤ θ'_acc^f et r^f ≤ r'^f pour toute famille, avec w' ≤ w et ρ' ⊆ ρ.

La proposition 5.1 reste vraie, avec la même preuve appliquée à la famille de k. Les valeurs sont fixées sur 2013, à l'étape 5.

### C5-2. Qualité (section 5.2.2)

**Ancien** : « Les mesures m sont résumées par une fonction de qualité q […] propre à chaque famille. La thèse ne fixe pas une fonction unique. »

**Nouveau** : q reste propre à chaque famille, mais se lit comme une proportion dans [0, 1] dès que la mesure s'y prête. Pour p̂ observée sur n cas, q est la borne inférieure de Wilson, avec z = 1,96 :

```
q = ( p̂ + z²/2n − z·√( p̂(1−p̂)/n + z²/4n² ) ) / ( 1 + z²/n )
```

| Famille | Stratégies | p̂ | n |
|---|---|---|---|
| logical | s1 | confiance de la règle | inscriptions qui vérifient l'antécédent |
| logical | s4 | précision de la définition | exemples couverts |
| structural | s2 | 1 − proportion d'exceptions | lignes |
| assertion | s6 | précision sur la classe prédite, après calibration | prédictions positives du jeu réservé |
| statistical | s3 | **sans objet** : indicateur de validité actuel | |
| correspondence | s5 | **sans objet** : cosinus actuel | |

Trois précisions :

- Pour s3 et s5, q n'est pas une proportion. La commensurabilité n'est donc obtenue qu'**à l'intérieur d'une famille**, et c'est pourquoi les seuils sont par famille.
- Pour s6, le jeu réservé est pris dans les données d'apprentissage du cycle t, et jamais dans une fenêtre postérieure (règle 11). La calibration utilise `PlattScaling` ou `IsotonicRegressionScaling` de Smile : le choix se fait sur 2013.
- Sur de grands effectifs, la borne de Wilson est presque égale à p̂. Son effet portera surtout sur les règles et les définitions à faible effectif.

### C5-3. Décision sur les valeurs enregistrées (A8, M6)

**Ajout à la section 5.2.3** : toute comparaison qui fonde une décision porte sur les valeurs **telles qu'elles sont enregistrées**. q et les seuils sont ramenés à la précision de l'enregistrement avant le test, sans tolérance.

Cette règle supprime la cause des échecs de D4-27 : q = 0,85 en double précision comparé à 0,8500000238, seuil en simple précision élargi. Le rejoueur peut alors refaire le test à l'identique à partir du seul référentiel.
Elle vaut aussi pour les indices de l'algorithme 2 : deux indices égaux une fois enregistrés se départagent par l'ordre fixe.

### C5-4. Rétrogradation et quarantaine (A4)

**Constat** : à l'algorithme 1, un objet rétrogradé ligne 3 faute de réobservation est aussitôt rejeté ligne 5, car le même écart de w cycles est testé. D'où 9 542 passages `confirmed → rejected` sans quarantaine, alors que la section 5.2.5 décrit un retrait « avec le statut tentative ».

**Nouveau** : notons u(k) le dernier cycle où k a été produit, réobservé ou placé en quarantaine. Un objet `tentative` expire s'il reste w cycles observants sans réobservation **depuis u(k)**. Un objet rétrogradé au cycle t a donc u(k) = t, et dispose de w cycles pour être réobservé.

### C5-5. Opération Rouvrir (A5, déf. 5.6)

**Constat** : un objet expiré reste rejeté, même réobservé (16 965 décisions). Sous la gouvernance, un objet peut expirer parce qu'on a cessé de le chercher.

**Ajout à la définition 5.6** :

> **Rouvrir(k)**, pour un objet k `rejected` dont le dernier rejet a pour motif `expired` ou `lowQuality`, ou qui remplit la condition de C5-6, passe son statut à `tentative`, pose u(k) := t et enregistre la décision avec le motif `reopened`. Elle ne modifie ni O^e, ni O^act, ni la structure. Elle n'est appliquée que si (V1e) et (V2e) sont satisfaits et si q(k) ≥ θ_rej^f.

Les rejets `domainConflict`, `dataConflict` et `invalidated` ne se rouvrent pas sur simple réobservation : la norme ou les données les ont écartés. Figure 5.1 : ajouter l'arc `rejected → tentative`.

n_t(k) repart de 1 : la stabilité compte des cycles consécutifs. Un objet rouvert peut donc alterner plusieurs fois entre `tentative` et `rejected` ; le battement (déf. 6.14) le mesurera.

### C5-6. Réouverture après une révision (A6)

**Nouveau** : après une révision acceptée de O^e, tout objet rejeté pour `domainConflict` dont la justification contient un axiome **retiré** de O^e est soumis à Rouvrir. Un ajout d'axiome ne rouvre rien. Sans révision, ce test ne coûte aucun appel au raisonneur.

### C5-7. Boucle hybride (section 5.5.3, déf. 5.6)

**Constat** : aucune stratégie ne lit de connaissance acquise (E3.8d). Fermer la boucle pose deux problèmes que le texte actuel ne règle pas.

1. **Risque de gel.** Une stratégie qui a k dans son fond n'observe plus k. Si toutes les stratégies de sa famille l'ont dans leur fond, aucun cycle n'est observant, w n'avance plus, et k reste confirmé sans être jamais remis en cause.
2. **Support perdu.** Si k est retiré, ce qui a été confirmé à partir de k garde un support retiré.

**Nouveau** :

- **Fond limité** : une stratégie ne met dans son fond aucun objet de la famille qu'elle produit. En pratique, s6 (famille assertion) lit les concepts de O^act pour ses variables ; s1 et s4 ne lisent que O^e. La boucle est donc fermée dans un seul sens, ce qui règle le premier problème.
- **Fond par exécution** : l'ensemble des objets utilisés est enregistré à chaque exécution (MM-6).
- **Retrait en cascade** : Retirer(k, σ') applique aussi Retirer(k', tentative) à tout objet confirmé k' produit par une exécution dont le fond contient k, dans la même trace. La cascade se termine, puisque le fond d'une exécution ne contient que des objets antérieurs.

Prop. 5.2 : inchangée, un retrait ne pouvant que retirer des axiomes. Prop. 5.5 : à reformuler pour un objet sans dépendant, ou pour restituer aussi les dépendants retirés.

### C5-8. Mémoire de s2 (section 5.5.4)

**Constat** : s2 produit à chaque cycle le même candidat rejeté (D2-17).

**Piège** : si s2 cessait simplement de le produire, C^s_t serait vide et C_coh passerait de 0 à 1 (éq. 6.2). La gouvernance tiendrait alors pour cohérente la stratégie qui viole la norme, et son exclusion serait levée.

**Nouveau** : s2 masque ses dépendances déjà rejetées pour conflit et poursuit sa recherche, mais chaque dépendance masquée qui tient encore sur les données est **enregistrée comme réobservation** de l'objet rejeté. Elle reste dans C^s_t et dans Γ^s_t : C_coh ne change pas, et la recherche peut trouver d'autres candidats.

### C5-9. Conflit acquis révélé par les données (déf. 5.4 et 5.5)

**Décision de l'auteur du 05/11/2026.** **Constat** : (V2) porte sur O^act. Un candidat qui ne contredit les données qu'à cause d'un objet confirmé est donc rejeté en `dataConflict`, alors que la section 5.2.3 réserve le rejet aux conflits avec le domaine et les données.

**Ajout à la définition 5.4** : (V2e) si O^e ∪ A_{D_t} est cohérente, alors O^e ∪ c ∪ A_{D_t} l'est aussi. (V2) implique (V2e), qui n'est donc testé que lorsque (V2) échoue.

**Définition 5.5** :

```
P_θ(k) = rejected    si non (V1e), ou non (V2e), ou q(k) < θ_rej^f
         confirmed   si (V1), (V2), q(k) ≥ θ_acc^f et n_t(k) ≥ r^f
         tentative   sinon
```

Un candidat avec (V2e) vrai et (V2) faux est mis en quarantaine, avec le motif `acquiredConflict`, et les objets de sa justification sont signalés. Un objet en quarantaine ne rejette plus sur non (V2), mais sur non (V2e). La confirmation exige toujours (V1) et (V2) : les propositions 5.1 et 5.2 restent vraies.

Une violation de la norme (éq. 6.2) devient un échec de (V1e) ou de (V2e).

### C5-10. Connaissances confirmées contredites par de nouvelles données

**Constat** (E2G2, cycles 13 à 15) : deux règles confirmées, compatibles sur les données passées, peuvent être contredites par A_t. O^act ∪ A_t devient incohérente, et (V2), de la forme « si O^act ∪ A est cohérente, alors… », cesse de tester quoi que ce soit. Q1 ne le voit pas, puisqu'elle porte sur O^act sans l'ABox. La proposition 5.2 reste vraie, mais son hypothèse n'est plus assurée d'un cycle à l'autre.

**Nouveau, à l'étape 1 de l'algorithme 1** : tant que O^act ∪ A_t est incohérente et que O^e ∪ A_t ne l'est pas, les objets acquis d'une justification sont rétrogradés, avec Retirer(k, tentative). Aucun n'a de priorité sur l'autre, conformément à la section 5.2.3. Le test est fait avant les candidats : O^act ∪ A_t est cohérente quand (V2) s'applique.

**Proposition 5.2** : son hypothèse devient une conséquence de l'étape 1, si O^e ∪ A_t est cohérente.

### C5-11. Règles strictes et règles à exceptions (lot R, déf. 5.2 et 5.4)

**Constat** (diagnostic d'E2G2, A1) : une règle d'association de confiance 0,78 devient l'axiome strict `EtudiantActif ⊑ PreditReussite`.
Avec `PreditARisque ⊓ PreditReussite ⊑ ⊥`, toute prédiction « à risque » d'un étudiant actif devient une contradiction. En monde ouvert,
aucune donnée ne contredit jamais cette règle : seules les prédictions la contredisent.

**Nouveau** : une règle apprise dont le conséquent est un concept de prédiction est produite sous l'une de deux formes.

- **Règle stricte**, candidat logique de niveau TBox, si elle n'a aucun contre-exemple parmi les inscriptions étiquetées qu'elle couvre et
  si la borne basse de Wilson de sa confiance est au moins 0,98. Ces deux conditions sont vérifiées en monde clos, sur les données lues
  par μ.
- **Règle à exceptions**, sinon : candidat statistique (`Learning::StatisticalDescriptor`, genre `correlation`, grandeur
  `regle:<antécédent>=><conséquent>`, estimation = confiance, effectif = inscriptions couvertes). Elle n'entre jamais dans O^act. Une fois
  confirmée, elle n'a pas d'action opérationnelle ; s6 la lit comme variable (boucle hybride, C5-7).

Une règle dont le gain sur le taux de base du conséquent est inférieur à 1,1 n'est produite sous aucune forme. Les seuils 0,98 et 1,1 sont
fixés a priori, avant tout réglage.

**Ajouts de D5-23.** Une règle à exceptions n'est produite que si la borne basse de Wilson de sa confiance atteint le seuil de validité de
C5-13 (0,66) : en dessous, elle serait confirmée sur sa seule stabilité, puis invalidée par construction. Deux règles de même conséquent
qui couvrent exactement les mêmes inscriptions sont un doublon : seule la plus générale, celle dont l'antécédent est le plus court, est
produite (exemple : `ActiviteReguliere` et `ActiviteReguliere ∧ EtudiantActif`, la première impliquant la seconde).

**Seuils de la famille logique** (remplace C5-1 pour cette famille) : sous le lot R, θ_acc^logical = 0,98 et θ_rej^logical = 0,5 à toutes
les positions de la chaîne. La règle de la médiane reste pour les autres familles.

**Qualité d'une règle à exceptions** : stabilité entre les deux moitiés des données, comme les statistiques de s3 (C5-2).

**Validité d'une règle à exceptions** (ajout de D5-24) : pour Q4, Q4v et la validité différée du lot V (C6-7), elle est jugée comme une
règle, et non comme une statistique (D3-20). Elle est valide sur une fenêtre si la précision de sa conclusion, sur les inscriptions
étiquetées qu'elle couvre, atteint le seuil de validité de C5-13 (0,66). Le décompte est celui de C5-13 et de Q6r ; une fenêtre sans
inscription couverte n'est pas évaluable. Ce jugement ne dépend pas des réglages de production de s1.

### C5-12. Arbitrage des conflits acquis (lot A, déf. 5.5, section 5.2.3)

**Constat** (A2) : C5-9 met le nouveau candidat en quarantaine et se contente de signaler les objets de sa justification. Le premier objet
confirmé garde la priorité, contrairement à la section 5.2.3, et le résultat dépend de l'ordre d'arrivée.

**Nouveau** : quand P_θ(k) donne `acquiredConflict` et que k remplit par ailleurs les conditions de confirmation (q(k) ≥ θ_acc^f,
n_t(k) ≥ r^f), on compare la valeur de k à celle de chaque objet confirmé k' de sa justification :

- valeur de k' : sa validité différée (C5-13) si elle est connue, sinon q(k') ;
- valeur de k : q(k).

Si v(k) > max v(k'), chaque k' est retiré (Retirer(k', tentative), motif `superseded`), puis k est testé à nouveau dans le même cycle
contre la nouvelle O^act, et confirmé si (V1) et (V2) sont vrais. Sinon, k reste en quarantaine. En cas d'égalité, l'objet confirmé
garde sa place. Les propositions 5.1 et 5.2 restent vraies : un seul des deux côtés est confirmé à la fois, et la confirmation exige
toujours (V1) et (V2).

### C5-13. Validation différée des règles confirmées (lot D, section 5.2.5)

**Constat** (A3) : sous M0, une règle confirmée n'est jamais confrontée à la vérité des fenêtres suivantes. Une règle fausse dans 22 % des
cas reste confirmée 14 cycles.

**Nouveau, à l'étape 1** : pour toute règle confirmée depuis au moins D = 3 cycles, stricte ou à exceptions (D5-23), on calcule sa validité
sur les inscriptions étiquetées des fenêtres comprises entre sa confirmation et t − 1, dont la vérité est connue au cycle t : proportion
des inscriptions couvertes dont la vérité est celle du conséquent. Si la borne basse de Wilson de cette validité, sur au moins 30
inscriptions couvertes, est sous le seuil de validité (0,66), la règle est retirée : Retirer(k, rejected), motif `invalidated`. Une règle
à exceptions invalidée cesse d'être lue par s6. Aucune fenêtre postérieure à t n'est lue (règles 11 et 16). Le retrait précède la remise
en cohérence de C5-10 : on écarte d'abord ce qui est invalide, puis on répare (D5-23). Le délai D est celui de la validation du lot V
(`config/g2.json`, `delai`).

### C5-14. Granularité des prédictions et réparation minimale (lot M, déf. 5.2)

**Constat** (A4) : un lot de prédictions porte toutes les assertions d'une fenêtre, jusqu'à 3 100 axiomes. Une seule assertion
contradictoire bloque toutes les autres.

**Nouveau** :

- s6 produit un candidat par module et par fenêtre, et non un par fenêtre.
- Si un candidat de niveau ABox échoue à (V2) ou à (V2e), les assertions du candidat présentes dans la justification sont retirées, puis le
  reste est testé à nouveau, au plus 5 fois. Le candidat enregistré porte le contenu réparé, et les assertions retirées sont tracées. Si
  le contenu devient vide, ou si la cinquième réparation ne suffit pas, le candidat est décidé sans réparation.

### Algorithme 1 complet

```
Input : Rt, Dt, Ct, θ
// 1. Réévaluation
foreach k confirmed do
    if violations de k sur w cycles > 1 − θ_acc^f then Retirer(k, rejected)              // cascade C5-7
    else if k non réobservé depuis w cycles, ou contredit par un candidat réobservé then
        Retirer(k, tentative) ; u(k) ← t                                                 // C5-4
foreach règle k confirmed depuis au moins D cycles, stricte ou à exceptions do                       // D5-23
    if borne de Wilson de la validité de k sur les fenêtres étiquetées < seuil de validité then Retirer(k, rejected)   // C5-13
while O^act ∪ At incohérente et Oe ∪ At cohérente do
    foreach k confirmed présent dans une justification do Retirer(k, tentative) ; u(k) ← t        // C5-10
foreach k tentative, non rétrogradé à ce cycle do
    if w cycles observants sans réobservation depuis u(k), ou non (V1e), ou non (V2e) then σ(k) ← rejected
foreach k rejected, motif domainConflict, avec un axiome de sa justification retiré de Oe do
    if (V1e), (V2e) et q(k) ≥ θ_rej^f then Rouvrir(k)                                    // C5-6
// 2. Candidats, un par un
trier Ct par qualité, puis stabilité, décroissantes
foreach k ∈ Ct do
    if k réobserve un objet existant k0 ou n'est pas nouveau (V3) then
        enregistrer la réobservation de k0 ; mettre à jour q(k0)
        if k0 rejected, motif expired ou lowQuality, réobservation indépendante,
           (V1e), (V2e) et q(k0) ≥ θ_rej^f then Rouvrir(k0)                              // C5-5
    else
        if k de niveau ABox échoue à (V2) ou (V2e) then retirer de k les assertions de la justification, au plus 5 fois   // C5-14
        σ ← P_θ(k)
        if σ = tentative, motif acquiredConflict, et v(k) > v(k') pour tout k' confirmé de la justification then
            Retirer(k', tentative) pour chaque k' ; σ ← P_θ(k)                                                 // C5-12
        enregistrer k ; if σ = confirmed then Confirmer(k)
// 3. Promotions
foreach k tentative do
    if (V1), (V2), q(k) ≥ θ_acc^f et n_t(k) ≥ r^f then Confirmer(k)
toute décision et toute opération sont enregistrées dans τ          // au plus une décision par objet et par cycle
```

## 4. Chapitre 6

### C6-1. Coût (éq. 6.5)

**Constat** : le proxy d'E3 est nul pour s2, s3 et s5, et il dépend d'un nombre d'appels au raisonneur qui a varié une fois sur une même exécution (D4-19).

**Nouveau** : cost(s, t) = a_L·u(s, t) + a_V·v(s, t) + a_J·j(s, t), où :

- u est le travail d'apprentissage, en lignes × attributs lus ;
- v est le nombre de **tests demandés** pour ses candidats, et non d'appels au raisonneur ;
- j est le nombre de justifications calculées.

Les coefficients sont calibrés par régression sur le temps CPU enregistré, sur 2013, puis gelés. Le temps CPU reste enregistré, sans entrer dans la décision. L'équation 6.5 reste C_cost = min(1, cost/B).

### C6-2. Maintenance et budget (algorithme 2, ligne 15)

**Constat** : la maintenance des objets de stratégies non exécutées n'est imputée à personne, ce qui contribue au dépassement du budget sur 60 runs sur 60.

**Nouveau** : soit M_t le coût des tests de l'étape 1 de l'algorithme 1 et des promotions, et M̄_t sa moyenne actualisée. La sélection devient : s entre si S_{t+1} = ∅ ou si Σ c̄ + c̄(s, t) ≤ B − M̄_t. M_t est enregistré (MM-5). B est refixé sur 2013, à l'étape 5.

### C6-3. Chaîne de politiques (déf. 6.9, sections 6.3.3 et 6.4.2)

**Ancien** : « chaque famille a sa chaîne et sa position ». **Nouveau** : la position p_t est unique, et chaque θ^(p) contient les seuils de toutes les familles. d_t et e_t sont calculés toutes familles confondues.

Chaque position est représentée par une politique complète, et une décision désigne celle qui s'applique à sa famille. Ainsi `policy` dit la vérité pour les prédictions (D3-15, D4-26).

### C6-4. Taux de confirmation prématurée (déf. 6.10)

**Ancien** : proportion, parmi les objets confirmés au cours des H derniers cycles, de ceux qui ont depuis été rétrogradés ou invalidés.

**Nouveau** : proportion, parmi les objets confirmés au cours des **W_d = H + max_p w^(p)** derniers cycles, de ceux qui ont depuis été rétrogradés ou invalidés. **Un remplacement (Remplacer) n'est pas un retrait** : sans cette exclusion, les prédictions remplacées à chaque cycle saturent d_t.

Avec H = 3 et w = 4 au plus, W_d = 7. La déf. 6.11 et la prop. 6.7 sont inchangées. Risque : une vague de rétrogradations pèse plus longtemps sur d_t, et peut durcir plusieurs fois de suite. Le pilote devra le regarder.

### C6-5. q_min par famille (section 6.2.4)

C5-2 rend les q incomparables d'une famille à l'autre, ce qui vaut aussi pour la constante q_min de R^s_t. Elle devient q_min^f, constante indépendante de θ : la prop. 6.3 (iii) reste vraie.

### C6-6. Décision justifiable (déf. 6.15, prop. 6.5)

- **(J1)** ajouter : « aucun chemin de navigation ne passe par l'analyse d'un texte ».
- **(J2)** ajouter : « les comparaisons portent sur les valeurs enregistrées, sans tolérance ; la règle appliquée comprend Rouvrir ».
- **Prop. 6.5** : hypothèse à compléter par le coût proxy et M_t enregistrés.

### C6-7. Utilité à validation différée (éq. 6.6 et 6.7, algorithme 2)

**Constat** (E3.8a) : U prédit la validité future un peu mieux que q̄ sur les candidats retenus (ρ(U, V) − ρ(q̄, V) = +0,071), mais nettement moins bien sur les objets confirmés (−0,501) et sur la famille statistique (−0,613). Ce que le contrôleur optimise n'est donc qu'en partie ce qu'on attend de lui.

**Correction à l'analyse.** Celle-ci disait la validité à t + 2 connue au cycle t + 2. C'est faux pour les règles et les définitions : elles se valident sur l'étiquette « à suivre à la fenêtre suivante », et la fenêtre t + 2 n'est étiquetée qu'au cycle t + 3 (règle 11). **Le délai est donc D = 3**, pour toutes les familles, afin de garder une seule règle.

**Nouveau critère.** Soit R^s_u les candidats retenus de s à l'exécution du cycle u, hors correspondances. Soit e le nombre de classes de [R^s_u] évaluables sur au moins une des fenêtres u + 1 et u + 2, et v le nombre de celles qui sont valides sur chaque fenêtre évaluable.

```
C_val(s, u) = borne inférieure de Wilson de v/e, avec e cas        (non définie si e = 0)
```

La validité reprend la règle de Q4 (D3-20), avec q_min^f pour les règles, les définitions et, c'est un ajout, la précision des prédictions de s6.

Trois choix :

- **Candidats retenus, et non objets confirmés** : la section 6.2.4 exclut le statut final des critères. C_val reste donc indépendante de θ, et une stratégie n'est pas jugée sur la seule part que la politique a laissée passer.
- **Borne de Wilson** : 1 sur 1 ne vaut pas 40 sur 40. C'est la leçon de R1 sur la récompense de l'inaction.
- **Un signal à part de U** : C_val arrive trois cycles après l'exécution. Elle n'entre donc ni dans U, ni dans les quatre `EvaluationCriterion`. Les propositions 6.3 et 6.4 restent telles quelles.

**Statistiques** (déf. 6.8), mises à jour au cycle t pour l'exécution de t − D, si s ∈ S_{t−D} et si C_val y est définie :

```
N_val(s, t) = γ_t·N_val(s, t−1) + 1            Σ_val(s, t) = γ_t·Σ_val(s, t−1) + C_val(s, t−D)
```

sans ajout, avec le même γ_t, sinon. **Indice** (éq. 6.7) :

```
Ū_v(s, t) = (1 − w_val)·Ū(s, t) + w_val·Σ_val(s, t)/N_val(s, t)     si N_val(s, t) > 0
Ū_v(s, t) = Ū(s, t)                                                 sinon
ind(s, t) = Ū_v(s, t) + b(s, t)
```

Le bonus b et l'admissibilité ne changent pas. w_val ∈ [0, 1] est un paramètre de `GovernancePolicy`, fixé sur 2013, à l'étape 5. Avec w_val = 0, on retrouve l'indice actuel.

**Algorithme 2.** Une étape s'insère après la ligne 4 : l'évaluateur (section 6.3.5) calcule C_val(s, t − D) et l'enregistre. La ligne 10 met aussi à jour N_val et Σ_val, et la ligne 12 utilise Ū_v.

**Séparations à respecter** :

- **Le contrôleur ne lit pas les données** (déf. 6.2) : il lit C_val dans le référentiel.
- **Aucune fuite** (règles 11 et 16) : l'évaluateur différé ne lit aucune fenêtre postérieure à t. Il est distinct d'`evaluation-e3`, qui lit les fenêtres futures, et un test d'architecture le vérifie. Un second test vérifie qu'à données futures altérées, les décisions jusqu'à t ne changent pas.

**Limites** :

- **Circularité.** La section 6.4.2 écarte le gain opérationnel de la règle de seuils pour ne pas optimiser le critère d'évaluation. Ici, Q4v et C_val mesurent une validité proche : **un gain de M4 sur Q4v n'est plus un test indépendant**. Il se lit donc avec l'ablation du lot V, et avec des indicateurs que C_val ne vise pas (Q3, Q6a, Q6b). Les populations diffèrent aussi : candidats retenus pour C_val, objets confirmés pour Q4v.
- **Réaction.** Le signal a trois cycles de retard : il ne peut pas accélérer la réaction à une dérive.
- **Effectif.** Sur 16 cycles, au plus 13 retours par stratégie, moins encore à cause des dernières fenêtres de présentation, sans étiquette, et pour les stratégies peu exécutées.
- **Coût.** Rejouer s2 et s3 sur une fenêtre a un coût, imputé à M_t (C6-2).
- **Aucune garantie d'effet** : ce signal n'a jamais été mesuré dans la décision. E3.8a l'a seulement observé après coup, sur cinq stratégies.

### Effet sur la borne de coût (prop. 6.8)

La réinjection reste bornée par 3(n_t + |Q_t|) tests pour les réouvertures de l'étape 2, qui remplacent les tests du candidat concerné. Il faut ajouter 2·ρ_t tests pour les ρ_t objets réexaminés après une révision, et un test (V2e) par échec de (V2).

## 5. Métamodèle

Toutes les extensions référencent le CWM sans le modifier (règle 1), derrière l'option de leur lot, dans un nouveau dossier `models/g2/`. `models/cwm`, `models/governance` et `models/audit` restent inchangés.

| Id | Métaclasse | Changement | Source |
|---|---|---|---|
| MM-1 | `GovernancePolicy`, `LearningConfiguration`, `LearningStrategy`, `StrategyEvaluation`, `StrategyScore` | B1 à B6 en standard, obligatoires sur un entrepôt gouverné | M1 |
| MM-2 | `ReinjectionDecision` | B7 en standard, [0..1], présents si le test a eu lieu ; `testV2e : Boolean [0..1]` ; `candidateCount : Integer [1]` | M1, M4, C5-9 |
| MM-3 | `DecisionReason` | Ajout de `reopened` | C5-5 |
| MM-4 | `GovernanceDecision` | `rule : AdjustmentRule [1]` ({tighten, relax, hold}), `positionBefore`, `positionAfter : Integer [1]` ; les alarmes sont des `Indicator` de type `drift` ; `rules` n'est plus lu par l'audit | M2 |
| MM-5 | `IndicatorKind` | Ajout de `maintenanceCost` | C6-2 |
| MM-6 | `StrategyEvaluation` | `background : AcquiredKnowledge [0..*]` ; `evidence` rempli | C5-7, M5 |
| MM-7 | nouvelle `OntologyRevision` | `cycle : Integer [1]`, `request : ChangeRequest [1]`, `added`, `removed : DL::Axiom [0..*]`, plutôt qu'un `requestDate` vide | M3 |
| MM-8 | nouvelle `FeatureMapping` (Learning) | `feature : String [1]`, `concept : Ontology::Class [0..1]`, contenue dans `MLModel` ; concept absent pour `handicap` et `fenetre` | X1 |
| MM-9 | `StrategyEvaluation`, `StrategyScore`, `GovernancePolicy` | `validityEvaluated`, `validityValid : Integer [0..1]`, `deferredValidity : Float [0..1]` portés par l'évaluation du cycle u ; `validityWeight`, `validityTotal : Float [1]` dans le score ; `validityDelay : Integer [1]`, `validityShare : Float [1]` (w_val) dans la politique | C6-7 |
| MM-10 | `ReinjectionPolicy`, `GovernancePolicy` | `relevanceThreshold : Float [0..1]` (q_min^f) ; `costLearning`, `costTest`, `costJustification : Float [1]` (a_L, a_V, a_J), nécessaires au rejeu | C6-1, C6-5 |
| MM-11 | `GovernancePolicy`, nouvelle énumération `G2Lot` | `lots : G2Lot [0..*]` ({C, O, Q, B, G, V, R, A, D, M}), lots actifs du run, écrits une fois par run, sous toutes les méthodes (D5-32) | L12 d'E4G2, règle 23 |
| MM-12 | nouvelle `StrategyExecution` | Objet racine, une par stratégie exécutée et par cycle, sous toutes les méthodes : `cycle : Integer [1]`, `model : Learning::MLModel [1]`, `background : AcquiredKnowledge [0..*]` (trié par nom) ; `StrategyEvaluation.background` (MM-6) est gardé (D5-32) | L13 d'E4G2, C5-7, MM-6 |

B8 reste facultatif, [0..*], pour s6 seulement. Le `Float` est conservé (P5).

**Invariants** :

- `origine` : restreint aux entrepôts gouvernés (D4-16).
- `parametres` : η_coh ≥ 0, et non > 0 (D3-25).
- nouveau `rouvertureMotivee` : une décision `reopened` suit un rejet de motif `expired` ou `lowQuality`, ou une `OntologyRevision` qui retire un axiome de la justification.

## 6. Vérification des garanties

| Résultat | Effet | À tester |
|---|---|---|
| Prop. 5.1, monotonie | Vraie famille par famille | Test par propriétés, sur chaque famille |
| Prop. 5.2, préservation | Inchangée : Rouvrir n'ajoute rien à O^act, la cascade ne fait que retirer | Reconduit, avec réouvertures et cascades |
| Prop. 5.3, primauté | Inchangée : aucune opération nouvelle ne touche O^e | Test d'architecture reconduit |
| Prop. 5.5, réversibilité | **À reformuler** avec la cascade (C5-7) | Cas avec dépendants |
| Prop. 6.1, sûreté | Inchangée : le contrôleur n'écrit ni statut, ni Rouvrir | Porte unique reconduite |
| Prop. 6.3, critères | Inchangée, avec q_min^f : C_val n'est pas un des quatre critères | Reconduit |
| Prop. 6.4, réadmission | Inchangée : l'admissibilité ne lit que C̄_coh et b | Reconduit |
| Prop. 6.5, rejouabilité | Renforcée par C5-3 ; le rejoueur doit intégrer les corrections, C_val comprise, écrit toujours sans le code Java. Il rejoue la décision à partir de C_val enregistrée, sans recalculer cette dernière depuis les données | E4G2 |
| Prop. 6.7, variation bornée | Inchangée (P1) | Reconduit |
| Prop. 6.8, coût | Terme 2·ρ_t à ajouter | Comptage par étape |

## 7. Non traité ici

- **Reporté avec les textes de bilan** : G7 et G3, qui dépendent des résultats de la génération 2.
- **Hors génération 2, pour tenir le budget** : le temps dans l'ontologie (O4), le grain fin des prédictions (A7), C_stab par contenu (G4) et les explications ontologiques complètes (X3). X1 seul est retenu.
- **Module de l'ABox (A9)** : seulement si le pilote montre que (V2) devient trop lente.
- **Rédaction finale** : les chapitres de la thèse seront repris à partir de ce document, une fois celui-ci validé et les résultats connus.
