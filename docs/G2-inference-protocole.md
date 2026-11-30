# Volet complémentaire E2G2-I : efficacité et coût de l'inférence en monde ouvert

> Validé par l'auteur le 07/11/2026. Les critères sont dans `docs/G2-criteres-inference.md`, commités seuls avant toute
> exécution (règles 7, 12 et 20). Ce volet n'entre pas dans le verdict d'E2G2 sur H2, déjà fixé par `docs/G2-criteres.md`.

> **Replanifié par D5-20 (07/11/2026)** : le volet porte sur les référentiels d'E2G2v2 (S2, graines de données 10 à 14), sous
> l'ontologie v2 et HermiT seul. Lancement : `G2Inference <racine> pilote E2G2v2 S2`, puis `campagne E2G2v2 S2`, avec
> `-Doracle.single=true -Dg2.ontologie=v2`, après la fin de la campagne E2G2v2.

## 1. Pourquoi ce volet

E2G2 mesure le monde clos en efficience (K2-temps, charge W sur PostgreSQL) et en innocuité (K-réponses, K2-rejets). Il mesure le monde
ouvert en efficacité (Q6u) et en sûreté (K2-sûreté). Il ne mesure pas ce que coûte l'inférence quand on interroge O^act ∪ A_t, ni ce que
les connaissances confirmées y ajoutent en réponses, concept par concept. Les grandeurs voisines enregistrées (temps de la réinjection,
nombre de tests et de justifications, tests Openllet interrompus) portent sur la *validation*, pas sur la *réponse aux requêtes*.

Question : sur les référentiels conservés d'E2G2, l'ontologie active de C2 change-t-elle les réponses aux requêtes d'instances, et à quel
coût de raisonnement, comparée à C0 et au témoin A/A ?

## 2. Ce qui n'est pas fait

- Aucun nouveau run, aucune nouvelle décision : le volet lit les référentiels d'E2G2, en lecture seule.
- Pas de SPARQL, pas de réécriture de requêtes, pas de passage monde ouvert vers monde clos (K1 à K3) : ce serait un autre volet.
- Pas de critère sur un temps dans le verdict de H2 (leçon d'E3).

## 3. Corpus

| Élément | Valeur |
|---|---|
| Référentiels | `%LOCALAPPDATA%/cwmk-g2/runs-E2G2-{C0,C2,AA}/*.xmi`, 15 fichiers ; empreinte SHA-256 vérifiée avant et après, comparée à `referentielSha256` du JSON du run |
| Données | Base H2 `S0-g0-w1` de la campagne, ABox A_t de `G2Abox`, comme pour Q6 et Q6u |
| Ontologie | `spec/ontologie-g2.ofn`, empreinte de `spec/ontologie-g2.sha256` |
| États | Fin des cycles 9 à 16 (2014), soit 8 états par run, 120 en tout |
| C1 et ablations | Exclues : sous C1, O^act peut être incohérente et la réalisation n'a pas de sens ; les ablations relèvent de K2-causes |

## 4. Reconstitution de O^act(t)

O^act(t) = O^e ∪ contenus des objets dont la dernière décision de réinjection à un cycle ≤ t est `confirmed` (définition 5.3), contenus
convertis par `KnowledgeToOwl`. Même principe que les prédictions de `G2Q6u`, étendu aux objets de niveau TBox.

**Contrôles, par état** (un état en échec est exclu et compté, jamais corrigé) :

1. |O^act(t)| égal à `size.activeAxioms` enregistré par le run au cycle t ;
2. cohérence de O^act(t) égale à `Q1.consistent` ;
3. instances d'`EtudiantASuivre` sur O^act(t) ∪ A_t : F1 égal à `Q6.a` enregistré, à 10⁻⁹ près ;
4. cohérence de O^act(t) ∪ A_t égale à `Q6.dataConsistent`.

## 5. Charge d'inférence I

Fixée par l'ontologie, et non par les résultats :

| Code | Opération |
|---|---|
| I-coh | Cohérence de O^act(t) ∪ A_t |
| I-cla | Classification de la TBox (hiérarchie des concepts nommés) |
| I-rea | Réalisation : instances de chacun des 35 concepts nommés de `ontologie-g2.ofn` |

La réalisation répond d'un coup aux 35 requêtes d'instances. Les ensembles de réponses Ans_C(t) sont enregistrés par leur empreinte et
leur effectif, par concept.

## 6. Mesures

**Efficacité (réponses)**, pour chaque concept C, chaque graine et chaque état :

- réponses gagnées : |Ans_C(C2) \ Ans_C(C0)| ;
- réponses perdues : |Ans_C(C0) \ Ans_C(C2)|. O^e ⊆ O^act et A_t est la même sous C0 et C2 : par monotonie, ce nombre doit être nul ;
- pour `EtudiantASuivre` et `PreditARisque`, les deux concepts que la vérité de Q6 (« à suivre à la fenêtre suivante ») permet de
  juger : précision des seules réponses gagnées. Les autres concepts n'ont pas de vérité ; leur gain reste un effectif.

**Coût (efficience)**, par opération de la charge I :

- temps HermiT : 1 échauffement puis N exécutions, médiane et Q1/Q3, un raisonneur neuf à chaque exécution, `System.gc()` avant ;
- chargement de l'ontologie mesuré à part ;
- taille : axiomes de O^act(t), assertions de classe déduites ;
- r = médiane C2 / médiane C0, et r_AA = médiane C2 / médiane A/A, par état et par opération.

**Oracles.** HermiT seul est chronométré. Openllet calcule les mêmes réponses, limité à 30 s par opération (D5-14). Les désaccords et
les interruptions sont comptés, jamais chronométrés.

## 7. Déroulement

1. **Après la fin de K2-temps** : la machine est au repos, aucune autre mesure en cours.
2. **Pilote sur 2013** (états de fin des cycles 1 à 8 de C0 g0 et C2 g0) : temps d'une exécution de chaque opération. Il fixe N à 10,
   ou à 5 si le volet dépasse 8 h estimées. Le pilote ne lit aucune donnée de 2014 (garde `g2.lastCycle = 8`).
3. Tirage de l'ordre des conditions par bloc (graine, cycle) : rotation C0, C2, AA décalée d'un cran par bloc, comme K2-temps.
4. Contrôles de la section 4 sur les 120 états, puis mesures.
5. Vérification des empreintes des 15 référentiels.
6. Analyse : `scripts/g2_inference.py`, lancé avec `python -I`, qui lit `results/G2/E2G2-inference.json`.

## 8. Mise en œuvre

- `modules/experiments-e3/.../G2Inference.java` : chargement en lecture seule, reconstitution, contrôles, charge I, mesures ; aucune
  classe du contrôleur ni de la politique n'est appelée.
- Sorties : `results/G2/E2G2-inference.json` (date, commit, état de l'arbre, versions, empreintes, N, ordre des conditions, contrôles,
  mesures) et `results/G2/E2G2-inference.csv`.
- Écart à consigner : D5-16, « volet complémentaire hors verdict », avec la décision de l'auteur.

## 9. Lecture

- Des réponses gagnées sans réponse perdue montrent que la réinjection enrichit l'inférence sans la contredire. Leur précision dit si cet
  enrichissement est juste. Elle ne remplace pas Q6u, qui reste le critère principal.
- Un surcoût de raisonnement se lit avec la taille de O^act et avec le plancher A/A. Un rapport r sous le plancher n'est pas un effet.
- `EtudiantASuivre` ne reçoit aucune prédiction (séparation de D5-13) : un gain de réponses n'y vient que d'axiomes TBox confirmés. Un
  gain nul sur ce concept est donc attendu si aucune règle confirmée n'y conduit, et n'est pas un échec.
