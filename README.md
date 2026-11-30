# Gouvernance par méta-apprentissage dans le CWM — expérience E3G2

Code et résultats de l'expérience **E3G2** de la thèse de doctorat de Fabrice Razafindraibe
(Université de Fianarantsoa). E3G2 met à l'épreuve l'hypothèse **H3** de la thèse, sur la
gouvernance de l'apprentissage par méta-apprentissage piloté par ontologies (chapitre 6,
*« Gouvernance par méta-apprentissage piloté par ontologies »*). C'est la campagne de la
génération 2, qui a rejoué l'expérience E3 sur un socle commun corrigé (`spec/corrections-g2.md`,
`docs/generation2-plan.md`).

Ce dépôt est un instantané, sans historique, de la dernière version du code de la génération 2
avant publication. Il fait suite aux dépôts `these-cwm-knowledge-e1` et
`these-cwm-knowledge-e2g2v2`, dont il reprend le code. Le texte de la thèse n'y figure pas (voir
« Différences avec la version de travail »).

## Ce que contient l'expérience

| Volet | Objet | Entrée de `scripts/lancer.py` | Sorties (`results/G2/`) |
|---|---|---|---|
| Essais à blanc | critères éprouvés sur 2013 (S0, graines 0 et 1, 8 cycles) | `g2-e3g2-blanc` | `E3G2-blanc*` |
| Campagne | verdict de H3 : 155 runs, 13 conditions, S0, S2 et S4, 16 cycles | `g2-e3g2` | `E3G2/`, `E3G2-Q4v.json`, `E3G2-verdict.json`, `RAPPORT-E3G2.md` |
| Run de contrôle | M4, S0, graine 0, cycles 1 à 8 | `g2-e3g2-run` | `E3G2-blanc/M4/` |

La campagne compare les méthodes M4, M1 et M3 et un témoin A/A, avec des ablations (sans O, Q, B,
G, V sur les trois scénarios ; sans R, A, D, M sur S2). S0 et S4 portent sur les graines
d'apprentissage 0 à 4 ; S2 sur des graines de données neuves, 15 à 19, dont les jeux sont produits
avant la campagne par `scripts/G2DonneesS2.java` (`E3G2-donnees-S2.json`). Le réglage, fait
sur 2013 seulement, est dans `reglage-E3G2/` et `E3G2-reglage*.json`.

Les critères ont été gelés avant la campagne : `docs/G2-criteres.md`, section 4. Le fichier de
verdict donne H3 « partiellement confirmée ». Le détail par critère, ce qui porte chacun et les
lectures à garder avec le verdict sont dans `results/G2/RAPPORT-E3G2.md`. Les écarts à la
spécification sont dans `DEVIATIONS-G2.md` (D5-n) ; les registres des expériences précédentes
(`DEVIATIONS.md`, `DEVIATIONS-E2.md`, `DEVIATIONS-E3.md`, `DEVIATIONS-E4.md`) sont repris parce
que le code y renvoie.

## Versions du code

Chaque résultat porte dans ses métadonnées le commit du dépôt de travail qui l'a produit (relevé
dans `results/G2/verification-lanceurs/versions-figees.json`) :

| Étape | Version |
|---|---|
| Campagne (155 runs), Q4v, verdict | `1c175f9` (Q4v : arbre de travail modifié au moment du calcul, selon ce relevé) |
| Rapport | `efde2f8` |
| Essai à blanc retenu (8 runs), son rapport, run de contrôle | `ff49188` |
| Premier essai à blanc | `be5ad3d` (arbre modifié, voir `E3G2-blanc-be5ad3d-arbre-modifie/`) |

Ces commits sont ceux du dépôt de travail de la thèse, qui n'est pas public. Le code publié ici est
celui de la version `f17299e`, qui descend de toutes ces versions. Entre `1c175f9` et `f17299e`,
dix fichiers Java du code principal ont changé, pour les lots H2-A et H2-B d'E2G2v2 : trois ajouts
(`G2H2aRules`, `G2H2bBank`, `G2H2bGate`) et sept modifications (`E3Run`, `G2Inference`, `G2Q6u`,
`G2Q6uSets`, `G2Referentials`, `ReinjectionService`, `Repository`). Les lots de la génération 2 sont
derrière des options désactivées par défaut.

## Organisation

```
models/                     CWM 1.1 (lecture seule), couche Knowledge, Learning, Reinjection,
                            gouvernance, ontologie de la génération 2 (models/g2)
net.dinkla.cwm/src          code Java du CWM généré par EMF (2014) — lecture seule
net.dinkla.mof2ecore/       conversion MOF → Ecore d'origine (cwm.ecore, cwm.genmodel)
spec/                       règles, invariants OCL, ontologies, corrections de la génération 2
docs/                       protocoles, critères, plans (E1 à E3, génération 2)
config/                     stratégies, gouvernance, paramètres de la génération 2 (g2.json)
data/                       hiérarchie des modules, tables d'alignement ; CSV d'OULAD à ajouter
modules/
  metamodel … experiments   modules de l'expérience E1 (voir le dépôt these-cwm-knowledge-e1)
  learning, reinjection     paquetages Learning et Reinjection, service de réinjection
  strategies, workload      stratégies d'apprentissage, charge de requêtes
  governance                contrôleur de gouvernance : capteur, critères, sélection, réglage
  evaluation-e3             indicateurs d'évaluation, séparés de la décision
  scenarios                 générateur des scénarios de dérive (S0, S2, S4…)
  experiments-e2            lanceurs d'E2 (génération 1)
  experiments-e3            lanceurs d'E3 et de la génération 2 (E3Run…)
scripts/                    campagnes, Q4v, verdicts, verrou, lanceur unique (lancer.py)
results/G2/                 sorties d'E3G2, rapports, manifestes
results/E3/                 sorties d'E3 (génération 1) lues par E3Run et par le rapport
```

## Prérequis

- JDK 21 et Maven 3.9 ou plus récent. Les versions des dépendances sont figées dans `pom.xml`.
- Python 3 pour les scripts (bibliothèque standard seulement), lancés avec `python -I`.
- Les CSV d'OULAD dans `data/oulad/`, et les jars du générateur EMF installés dans le dépôt Maven
  local : comme pour E1, voir le README du dépôt `these-cwm-knowledge-e1` et
  `modules/knowledge-generated/LISEZMOI.md`.

### Données des campagnes

Les campagnes travaillent hors du dépôt, sous `%LOCALAPPDATA%` (ou `/tmp` à défaut) :

- `cwmk-g2/` : bases H2 et jeux de données des runs, référentiels conservés
  (`runs-<campagne>-<condition>/`) ;
- `cwmk-e3/h2/S0-g0-w1` et `S4-g0-w1` : bases des scénarios S0 et S4, construites par
  l'expérience E3 et copiées par la campagne, sans être modifiées. Les construire depuis
  `data/oulad` demande plus de 4 Go d'espace disque transitoire.

Les référentiels des runs (331 Mo de XMI compressés) ne sont pas publiés.

## Compiler et tester

```bash
mvn -q verify
```

Sur cet instantané, avec les CSV d'OULAD et les jars du générateur EMF, JDK 21 et Maven 3.9.9,
`mvn verify` passe : 168 tests, aucun échec. Il a été lancé avec `%LOCALAPPDATA%` pointant sur un
dossier vide : les tests ne lisent aucune base des campagnes.

## Lancer

```bash
python -I scripts/lancer.py liste
python -I scripts/lancer.py classpath --java-home <JDK 21> --mvn mvn
python -I scripts/lancer.py lancer g2-e3g2 --java-home <JDK 21> --mvn mvn
```

La campagne de 155 runs a demandé la machine entière : 18,1 h de temps réel et 53,5 h de calcul
cumulé (`RAPPORT-E3G2.md`, section « Durées ») ; le verrou (`scripts/g2_verrou.py`) empêche deux
campagnes simultanées. Les entrées du
lanceur qui concernent E4 et le rejeu d'une étape à sa version figée (`--figee`) ne fonctionnent
pas ici : le premier demande le code d'E4, le second l'historique Git, absents de cet instantané.

## Résultats

Les fichiers de `results/` sont repris tels quels. Chaque sortie porte la date, le commit, l'état
de l'arbre, les versions, les graines et les paramètres. Leurs empreintes sont dans
`results/SHA256SUMS` ; pour les vérifier, depuis la racine du dépôt :

```bash
sha256sum -c results/SHA256SUMS
```

Les chemins absolus de la machine d'origine qui figurent dans certaines sorties sont laissés tels
quels : ce sont des sorties brutes.

## Règles de travail citées dans le code

Le code, les rapports et les registres d'écarts renvoient à des règles numérotées d'un fichier de
consignes de travail qui n'est pas repris ici. Les principales :

- règles 1 à 6 (E1) : CWM d'origine jamais modifié ; écarts consignés, jamais corrigés en silence ;
  identifiants du chapitre dans le code ; reproductibilité (versions figées, graines journalisées,
  aucun résultat écrit à la main) ; aucun résultat inventé ; aucune dépendance réseau à l'exécution ;
- règles 7 à 11 (E2) : critères fixés et commités avant exécution ; résultats précédents intacts ;
  porte unique ; valeurs illustratives de la thèse jamais prises pour cibles ; aucune fuite du
  futur vers l'apprentissage d'un cycle ;
- règles 12 à 19 (E3) : critères commités seuls avant la campagne ; contrôleur qui n'écrit que la
  configuration et ses décisions ; connexion causale au référentiel ; contrôleur déterministe ;
  évaluation séparée de la décision ; dérives injectées avant chargement ; résultats précédents
  intacts ; valeurs illustratives jamais prises pour cibles ;
- règle 21 : les bases et référentiels d'E3 ne sont jamais modifiés ;
- génération 2 : chaque lot derrière une option désactivée par défaut ; réglage sur 2013 seulement ;
  indicateurs principaux sur 2014.

Notation : dans la version finale de la thèse, les règles de T_K→MD que le code nomme K1 à K6 sont
notées L1 à L6. Le code et les résultats gardent K.

## Différences avec la version de travail

Le code, les modèles et les résultats repris le sont sans modification, sauf trois fichiers (voir
plus bas). Par rapport à la version de travail `f17299e`, le dépôt a été allégé pour publication :

- retirés : les chapitres de la thèse (PDF), les textes écrits pour la thèse (textes proposés pour
  les chapitres, guides d'intégration), les consignes, les prompts et les kits de travail
  (`CLAUDE.md`, `PROMPTS*.md`, `docs/E2-kit-LISEZMOI.md`, `docs/E3-kit-LISEZMOI.md`), le registre
  des décisions et la charte de coordination du travail (`docs/G2-decisions.md`,
  `docs/G2-orchestration.md`, auxquels renvoient des écarts et des scripts), un script d'analyse
  transverse qui dépend d'E4, le code d'E4 (modules `audit`, `mutation`, `experiments-e4`,
  rejoueur Python, scripts, documents et configurations d'E4 et d'E4G2), les plugins d'éditeur du
  projet de J. Dinkla, et les résultats des autres expériences (E1 à E4 de la génération 1, E2G2,
  E2G2v2, E4G2 dont S8, socle de la génération 2) ;
- gardés hors d'E3G2 : `results/E3/E3-phase0-synthese.json`, que `E3Run` lit à chaque run (coûts a
  priori des stratégies, D3-6) ; `results/E3/E3.3-principale.json` et `E3.3-runs.csv`, lus par le
  générateur du rapport d'E3G2 ; et `results/G2/verification-lanceurs/versions-figees.json` ;
- réécrits : ce `README.md` (qui remplace `LISEZMOI.md` et la notice d'origine, reprise dans
  `NOTICE.md`) et `LICENSE` ;
- ajoutés : `NOTICE.md`, `.gitattributes`, `results/SHA256SUMS`, et quelques règles dans
  `.gitignore` ;
- retouchés : `pom.xml` ne liste plus les trois modules d'E4, `modules/metamodel/README.md` ne
  cite plus un chemin propre à la machine d'origine, et `scripts/e3_pilote.sh` passe en fins de
  ligne LF, comme les autres scripts shell.

## Licences

- Code et documents de la thèse : licence MIT (`LICENSE`).
- Résultats (`results/`, sauf les scripts `*.py`) : Creative Commons Attribution 4.0 International
  (CC BY 4.0).
- Projet « Eclipse CWM » de Joern Dinkla (`net.dinkla.cwm/`, `net.dinkla.mof2ecore/`,
  `models/cwm/cwm.ecore`) : Eclipse Public License 1.0 (`epl-v10.html`).
- OULAD : CC BY 4.0, non inclus.

Le détail et les citations sont dans `NOTICE.md`.
