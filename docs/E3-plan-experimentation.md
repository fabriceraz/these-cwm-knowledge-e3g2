# Plan d'expérimentation E3 — gouvernance adaptative sous dérive (chapitre 6, hypothèse H3)

> Rédigé le 31/10/2026 à partir du kit `kit-claude-code-E3` (CLAUDE-E3, protocole, critères,
> livrable, `spec/*`, chapitres 5, 6, 7 et section 8.2 compilés), avant le prompt 0. Rien n'est
> encore codé ni exécuté. Les durées de la section 6 sont des ordres de grandeur tirés des mesures
> d'E2 ; l'essai à blanc de la phase 0 les remplacera.
>
> **Révision 2 (31/10/2026)** :
> - ajout de trois mesures, regroupées dans une sous-expérience **E3.8** (section 5) : validité des critères, exploration et exploitation, admissibilité seule ; s'y ajoute un décompte des signaux ;
> - quatre corrections issues de la réévaluation (section 3, décisions 9 à 12) : le témoin A/A, Q3 par famille, la saisonnalité du capteur, l'oracle M5 ;
> - la borne de réadmission calculée avec les paramètres par défaut.

## 1. Objet et périmètre

E3 met à l'épreuve **H3** (`h-gouv`) : en présence de dérives, une sélection adaptative des
stratégies guidée par des critères ontologiques produit des connaissances plus cohérentes et plus
stables, à coût comparable, qu'une stratégie fixe ou qu'une sélection fondée sur des seuls critères
statistiques.

L'expérience a trois volets :

- **Volet « réalisation »** (E3.0–E3.2, E3.5 en partie, E3.6, E3.7). Il vérifie que le prototype réalise ce que le chapitre 6 **établit formellement** : props. 6.1 à 6.9, cor. 6.6, codes 6.1–6.2, algorithme 2. Les critères sont de 100 %, sans statistique.
- **Volet « efficacité »** (E3.3–E3.5). Il **mesure** ce que le chapitre n'établit pas (aucune garantie de regret, section 6.2.6), face à M0–M3 et à l'oracle M5, sous les scénarios S0–S5.
- **Volet « mécanismes »** (E3.8, ajouté dans cette révision). Il mesure **pourquoi** la sélection se comporte comme elle le fait. Trois questions :
  - les critères ontologiques annoncent-ils mieux la validité future des connaissances que la qualité statistique ?
  - quelle part des choix vient de l'exploration ?
  - que fait l'admissibilité, prise seule ?

  Sans ce volet, H3 pourrait être confirmée sans que l'on sache si c'est grâce aux critères ontologiques ou malgré eux. C'est la colonne « apport par rapport aux critères statistiques seuls » du tableau 6.15 (`sec-6-6-5`).

Hors périmètre : l'explicabilité (H4, E4 ; E3 conserve les référentiels et les décisions pour elle)
et tout gain de temps de requête (E2 a montré qu'OULAD sous H2 ne le permet pas, D2-18, D2-22).

## 2. Fil de cohérence avec la thèse

Chaque élément du manuscrit que E3 touche, ce que E3 en fait, et ce qu'il produit pour le texte.

| Élément de la thèse | Ce que E3 respecte ou vérifie | Sortie pour le manuscrit |
|---|---|---|
| Introduction, `h-gouv` (H3) | Les critères lisent « plus cohérentes » par Q3 (stabilité) et Q4 (validité prospective), pas par Q2 seul, que M4 optimise (décision 8) ; E3.8 dit si le mécanisme annoncé (critères ontologiques) porte le résultat | Verdict de H3 **avec sa lecture** (sections 8.3 et 8.5) |
| Ch. 3, `tab-scenarios-derive` (S0–S5) | Les six scénarios, construits avant chargement, avec la composante extensionnelle qui les rend visibles du capteur | Paramètres des scénarios pour la section 7.4 (« à rédiger ») |
| Ch. 4 (E1) | Conservativité S1–S4 relativement au CWM 1.1 (même vérificateur) ; `models/cwm` intact (règle 1) | E3.0 |
| Ch. 5, algorithme 1, `def-politique`, porte unique | Algorithme 1 tel que corrigé par E2 (D2-11, D2-13, D2-14, D2-15, D2-19) ; la seule modification est celle des **compteurs observants** (section 6.2.6), testée d'abord en non-régression d'E2.6 | Remarque à ajouter à la déf. 5.5 (consigne (3) de 6.2) |
| Ch. 5, règle 11 d'E2 (vérité = `final_result` de t+1) | En E3, la vérité **à court terme** (fenêtre t+1) remplace `final_result` pour Q4 et Q6 ; `final_result` est rapporté à part. À consigner comme écart (D3-n), puisque c'est un changement de définition | Sections 7.3 et 7.6 |
| Ch. 6, sections 6.1–6.5 | Une sous-expérience par résultat (tableau du § 4) | Section 8.3, tableau des vérifications |
| Ch. 6, prop. 6.4 (`prop-readmission`) | G-readm vérifie la borne ; E3.8c compare les réadmissions observées à la borne m* calculée avec les paramètres gelés | Lecture de la section 6.6.3 (« l'admissibilité agit peu ») |
| Ch. 6, section 6.6 (`tab-gouv-hypotheses` … `tab-gouv-evaluations`) | E3.2 rejoue `simuler.py` à l'identique ; ensuite les **profils mesurés** remplacent les hypothèses (consigne (1) de 6.6), sans réglage vers les chiffres du chapitre (règle 19) | `profils-mesures/`, puis nouvelle exécution de `simuler.py` côté thèse |
| Ch. 6, tableau 6.15 (`sec-6-6-5`) | Colonne « à vérifier » : invariants sur les référentiels (E3.6), apport par rapport aux critères statistiques (E3.3 et **E3.8a**), délai de réaction (E3.5) | Tableau 6.15 complété par renvoi aux résultats |
| Ch. 6, consigne de 6.5 (battement hypothétique) | Les battements (déf. 6.14) sont comptés dans Q3 et dans E3.8d | Cas mesuré, ou constat d'absence |
| Ch. 6, consigne (4) de 6.1 (non-stationnarité approchée) | Mentionnée dans les menaces à la validité | Sous-section « Limites » de `sec-val-e3` |
| Ch. 6, tableau 6.10 (`tab-e4-criteres`) | Référentiels finaux et toutes les GovernanceDecision sérialisés (XMI), rejeu à 100 % (E3.6) | Matière d'E4 |
| Ch. 7, tableau 7.3 (`tab-experiences`) | Comparateurs annoncés : « stratégie fixe (inductive, hybride) », aléatoire, statistique seule, ontologique, oracle ; ablations sans C_coh, C_stab, coût ; sensibilité à w et γ ; regret ; « qualité prédictive » | Ligne E3 à mettre à jour : granularité (16 cycles), délai de réaction (consigne (4) de 6.6), témoin A/A, E3.8 |
| Ch. 7, section 7.6 et bilan d'E2 (8.2.5) | Témoin A/A fixé d'avance et **non trivial** (décision 9) ; conditions **alternées** au sein d'une graine ; aucun critère de verdict sur un temps de requête | Méthode d'E3 (section 7.6, « à rédiger ») |
| Ch. 7, section 7.2 (pile) | Pile réelle : Java 21, EMF, Eclipse OCL classique, OWL API, HermiT + Openllet, Smile, H2 ; ni Jena ni Protégé ; DL-Learner seulement en processus séparé | Texte de 7.2 à aligner (il propose encore scikit-learn, PostgreSQL, ELK) |
| Ch. 8, sections 8.3 et 8.5 | Section `validation-experimentale-E3.tex` (`sec-val-e3`), macros `\Gouv…`, écarts `\ecartG{n}`, étiquettes seulement | Pack `pack-these-E3` |

Le tableau 7.3 annonce **deux** stratégies fixes, inductive et hybride, alors que le protocole du
kit n'en a qu'une (M1, hybride). La décision 6 bis propose d'ajouter **M1-ind** = {s1a, s6a}, une
stratégie inductive sous budget. Elle serait rapportée sans entrer dans la famille de Holm, et
incluse dans F.

## 3. Décisions de l'auteur à prendre avant le prompt 0

Ma recommandation est en gras. Les décisions 9 à 12 sont nouvelles : elles corrigent des défauts
trouvés à la réévaluation. La décision 13 porte sur les mesures de la section 5.

| # | Décision | Recommandation | Pourquoi |
|---|---|---|---|
| 1 | Cycles | **16** (4 présentations × 4 fenêtres) | 32 cycles doublent une campagne déjà longue (§ 6) ; 16 suffit au test de Page–Hinkley avec c* = 9 (8 cycles avant la dérive). Passer à 32 seulement si l'essai à blanc montre un run de moins de 3 min |
| 2a | c* | **9** (début de 2014B) | Huit cycles d'historique avant la dérive, huit après |
| 2b | S1 : durée de la rampe | **6 cycles** (c* … c*+5) | Défaut du kit ; la rampe se termine à c*+5 = 14, avant la fin |
| 2c | S5 : taux | **10 % de scores bruités, 5 % de lignes contradictoires** | Défaut ; vérifier à l'essai du prompt 3 que les contradictions produisent bien des refus au chargement |
| 2d | Composante extensionnelle de S1–S3 | **30 %** | Sans elle, le capteur est aveugle aux dérives S1–S3 ; le rapport dira, scénario par scénario, si la dérive était visible |
| 3 | DL-Learner (s4dl) | **Sans s4dl dans le catalogue de la campagne** ; à garder en comparaison externe | Processus séparé, coût et déterminisme difficiles à garantir sur 16 cycles et des centaines de runs |
| 4 | Coût dans la décision | **(b) proxy déterministe** pour décider ; temps CPU enregistré à côté | Le coût est dominé par la réinjection : en E2, s6 apprend en ≈ 0,6 s, quand l'algorithme 1 prend 15,6 à 36,4 s par cycle sous C2. Le proxy rend les runs reproductibles bit à bit et la prop. 6.5 vérifiable sans réserve. Conséquence pour le témoin A/A : voir la décision 9 |
| 5 | Borne des prédictions confirmées | **Remplacement à chaque cycle** pour la famille assertions (les prédictions du cycle t remplacent celles de t−1) | Une fenêtre w = 1 laisse encore s'accumuler les prédictions confirmées ; le remplacement borne la taille de O^act et le coût de (V2) (leçon de 8.2.5, validité de construit). À consigner (D3-n) car il touche la déf. 5.5 par famille. Conséquence pour Q3 : voir la décision 10 |
| 6 | M1 et F | **M1 = {s1a, s4a, s6a}** ; F = 6 configurations : M1, M1-ind, {s1b, s4a, s6b}, {s3, s4a, s6b}, {s1a, s3, s4b}, {s1b, s4b, s6a}. Toutes doivent tenir dans B, à recalculer avec les coûts a priori mesurés | F mêle des configurations sensibles et insensibles à la dérive des clics, sinon l'oracle est trivial |
| 6 bis | Stratégie fixe inductive (tableau 7.3) | **Ajouter M1-ind**, descriptive | Respect du tableau 7.3 sans élargir la famille de Holm |
| 7 | Graines et durée | **10 graines** (E3.3), **5** (E3.4) ; graine maîtresse journalisée ; plafond fixé après l'essai à blanc | Voir § 6 : si le total dépasse ~60 h, réduire d'abord E3.4 (3 graines), pas E3.3 |
| 8 | Lecture de « plus cohérentes » | **Confirmer la proposition du kit** : Q2 rapporté et testé, mais H3 n'est confirmée que par Q3 **et** Q4 | Q2 est le critère que M4 optimise ; s'en servir seul serait circulaire (même leçon que K-temps en E2) |
| 9 | **Définition du témoin A/A** | **Même graine de données, graine d'apprentissage différente** (forêts de s6, ordre de FP-growth, etc.), pour M1 et M4 sur S0 | Avec le coût proxy (décision 4), deux répliques à graines identiques sont identiques bit à bit : le plancher A/A vaudrait 0 et ne filtrerait rien. C'est le défaut d'E2 : « un critère dont les deux termes sont nuls ». La seule source de variabilité, à données fixées, est le hasard des stratégies : c'est elle qui fait le plancher. Dans E3.3, la graine d'apprentissage est dérivée de la graine de données et commune à toutes les méthodes (appariement) |
| 10 | **Q3 par famille** | Q3 (Jaccard des objets confirmés) **hors famille assertions** pour K3-stab ; Q3 de chaque famille rapporté à part | Avec le remplacement des prédictions à chaque cycle (décision 5), un Q3 toutes familles confondues mesurerait surtout le renouvellement des prédictions, pas la stabilité des connaissances |
| 11 | **Saisonnalité du capteur** | **Mesurer d'abord** les séries du capteur sur S0 (phase 0). Si Page–Hinkley déclenche sur S0, choisir avant le gel entre (a) garder la déf. 6.5 et rapporter les fausses alarmes, ou (b) une série par position de fenêtre (écart à la même fenêtre de la présentation précédente), écart D3-n | Les quatre fenêtres d'une présentation n'ont pas les mêmes proportions (activité en début et en fin de module) : une série de période 4 peut déclencher le test sans aucune dérive injectée, ce qui fausserait K3-S0, les fausses alarmes et γ_t |
| 12 | **Oracle M5 et horizon de Q4** | M5 = la configuration de F de meilleur Q4 **moyen sur les graines**, par scénario ; regret apparié par graine ; Q4 et Q7 sommés sur t ≤ T − k (les k derniers cycles n'ont pas de futur) | Un oracle choisi graine par graine favoriserait le hasard de la graine ; la troncature doit être fixée avant exécution |
| 13 | **Mesures du volet « mécanismes »** (section 5) | **Les inscrire dans `docs/E3-criteres.md` avant le gel**, comme analyses descriptives avec attendus écrits, sans seuil de verdict | Ajoutées après l'exécution, elles seraient un écart ; sans seuil, elles ne changent pas la règle de verdict de H3, mais conditionnent sa lecture |

## 4. Déroulé : phases, sorties, critères

Une étape par prompt, comme en E1 et E2. Chaque étape se termine par un résumé de 5 à 10 lignes ;
l'étape suivante ne commence qu'après sa lecture.

| Prompt | Étape | Contenu | Résultat du chapitre | Sortie | Critère |
|---|---|---|---|---|---|
| 0 | Phase 0 | `CLAUDE-E3.md` ajouté à `CLAUDE.md` ; branche `e3` depuis `E2-final` ; reconstruction et rejeu d'E2.6 (identique hors métadonnées) ; inventaire des noms CWM de 6.3 ; essai à blanc S0, 1 graine, catalogue complet, 16 cycles, θ0 ; **séries du capteur sur S0 et test de Page–Hinkley hors ligne** (décision 11) | — | `results/E3/E3-phase0.json` : coûts par stratégie et par cycle, coût du capteur, durée d'un run, séries du capteur. Premiers D3-n | E2.6 rejoué à l'identique |
| 1 | E3.0 | Onze métaclasses + `ReinjectionDecision.policy`, sans opération ; S1–S4 et mutations vs CWM 1.1 ; constat de (S4) vs Reinjection du ch. 5 ; non-régression des modèles d'E2 ; codes 6.1–6.2 (écrite, adaptée, corrigée) | fig. 6.3, cor. 6.6, codes 6.1–6.2 | `E3.0-metamodele.json` | 100 % ; écart attendu sur `index`/`bonus` [0..1] |
| 2 | E3.1, E3.2 | Modules `governance` et `evaluator` ; compteurs observants dans l'algorithme 1 ; tests par propriétés G-crit, G-readm, G-var, G-chron, G-sûreté, G-causal, G-obs ; rejeu du simulateur sur 10 cycles. **Instrumentation dès ce prompt** : appels au raisonneur par étape (E3.7) ; enregistrement, dans `StrategyScore`, de Ū, b et C̄_coh séparément (E3.8b, E3.8c) ; outil de rejeu capable de recalculer une sélection sous un paramètre modifié (E3.6, E3.8b) | props. 6.1, 6.3, 6.4, 6.7, 6.9 ; déf. 6.3 (ii) ; 6.2.6 ; 6.6 | `E3.1-proprietes.json`, `E3.2-simulateur.json` | 100 % ; contre-exemple pour chaque variante fautive ; décisions identiques au simulateur |
| 3 | Avant le gel | Générateur S0–S5 (empreintes des données), catalogue (`config/strategies-e3.json`), `evaluation-e3` (Q1–Q7, détection, regret, **indicateurs d'E3.8**) ; un run par scénario (1 graine, M4, M1 et M0) | — | `E3-essai-scenarios.json` ; **dossier de validation** pour l'auteur : paramètres, catalogue et coûts a priori, B, M1, F, Q4, définition du témoin A/A, mesures d'E3.8 | Chaque scénario exerce ce qu'il doit (capteur, dégradation des stratégies sensibles) ; aucun critère dont les deux termes seraient nuls ; le plancher A/A est non nul |
| 4 | Gel | `docs/E3-criteres.md` complété, sans `[À FIXER]`, avec les décisions 9 à 13, commité **seul** (« E3 : critères fixés avant exécution ») | règle 12 | commit de gel | Rien n'est lancé |
| 5 | E3.3 | M0–M5 (+ M1-ind), S0–S5, 10 graines, méthodes alternées dans chaque graine, témoin A/A (décision 9), arbre propre, référentiels conservés | H3 | `E3.3-principale.json`, runs, référentiels XMI | K3-sûreté, K3-stab, K3-valid, K3-coût, K3-S0 ; Q2 et Q7 rapportés ; chaque effet comparé au plancher A/A et rattaché à son mécanisme |
| 6 | E3.4, E3.5 | Ablations, dont celles d'E3.8b et E3.8c (§ 5) ; V-δL, V-ciblé ; grilles w et (γ_nom, γ_bas), sur S0, S2, S4. Séries du capteur, identité entre méthodes, délais de détection et de réaction, fausses alarmes | 6.6.3 ; prop. 6.2 | `E3.4-ablations.json`, `E3.5-detection.json` | Descriptif (attendus écrits d'avance) ; prop. 6.2 : séries identiques (hors S4 après c*) |
| 7 | E3.6, E3.7, **E3.8** | Rejeu de toutes les décisions depuis les seuls enregistrements ; invariants 5.1–5.4, 6.1, 6.2, `decisionUnique` sur chaque référentiel ; appels au raisonneur et durée par étape ; **analyses d'E3.8** sur les runs d'E3.3 et E3.4 (aucun run nouveau) | props. 6.5, 6.8 ; tableau 6.15 | `E3.6-traces.json`, `E3.7-cout.json`, `E3.8-mecanismes.json` | 100 % rejoué ; 0 appel hors réinjection et capteur ; E3.8 descriptif |
| 8 | Restitution | `RAPPORT-E3.md`, `rapport-E3.pdf`, `validation-experimentale-E3.tex` (avec « Limites et menaces à la validité »), tableaux `tab-e3-…`, macros `\Gouv…`, profils mesurés, pack `pack-these-E3`, étiquette `E3-final` | — | `livrables/pack-these-E3-<commit>.zip` | Aucun numéro de la thèse en dur (contrôle du générateur), aucun chiffre saisi à la main |

Ordre des dépendances : 0 → 1 → 2 → 3 → **validation de l'auteur** → 4 → 5 → 6 → 7 → 8.
E3.6, E3.7 et E3.8 relisent les runs d'E3.3 et d'E3.4 sans nouvelle campagne. C'est pourquoi tout
ce qu'ils lisent doit être enregistré **dès le prompt 2**.

## 5. Volet « mécanismes » : E3.8 (ajouté)

Ce sont quatre analyses descriptives. Elles n'ont pas de seuil de verdict ; leurs attendus sont
écrits dans les critères avant le gel (décision 13). Les trois premières sont les mesures
ajoutées ; la quatrième est un décompte peu coûteux, qui complète E3.5.

### E3.8a — Validité des critères ontologiques

Question : les critères qui guident M4 (C_coh, C_cov, C_stab, U) **annoncent-ils** la validité
future des connaissances d'une stratégie mieux que la qualité statistique q̄ qu'utilise M3 ?

- **Données** : les runs **M0** d'E3.3, soit 6 scénarios × 10 graines. Sous M0, toutes les
  stratégies sont exécutées à chaque cycle, donc évaluées à chaque cycle. Il n'y a pas de biais de
  sélection, alors que M4 n'évalue que ce qu'il a choisi. Les critères sont recalculés à partir des
  enregistrements de M0 par le module d'évaluation des stratégies (prop. 6.3 (iii) : ils ne
  dépendent pas de θ).
- **Variable expliquée** : V(s, t), la part des candidats **retenus** R^s_t (classes modulo ∼)
  qui restent valides sur les fenêtres t+1 … t+k, selon la règle de validité de Q4. On prend tous
  les retenus, et pas seulement les confirmés, parce que les critères jugent les candidats. La
  variante restreinte aux confirmés est rapportée à part.
- **Mesures** :
  1. corrélation de Spearman de V avec C_coh, C_cov, C_stab, U, et avec q̄ ;
  2. le **contraste** ρ(U, V) − ρ(q̄, V), avec un IC bootstrap à 95 % qui rééchantillonne les
     graines (les couples (s, t) d'un même run ne sont pas indépendants) ;
  3. les mêmes mesures par famille ;
  4. pour S1–S3, la variation de C_coh, C_stab et U entre [c*−3, c*−1] et [c*+1, c*+3], pour les
     stratégies sensibles aux clics (s1a, s6a) et pour les autres (s1b, s4a, s6b). Cette
     sensibilité est connue par construction des scénarios.
- **Limites à dire** : C_coh vaut 1 pour une stratégie purement statistique (s3), qui est exclue
  de ρ(C_coh, V) ; V n'est pas défini sur les k derniers cycles.
- **Attendu écrit** : si ρ(U, V) n'est pas supérieure à ρ(q̄, V), le mécanisme qu'invoque H3
  n'est pas soutenu, même si K3-stab et K3-valid sont satisfaits. La lecture du verdict de H3 doit
  alors le dire.

### E3.8b — Exploration et exploitation

Question : quelle part des choix de M4 vient du bonus d'exploration b, et que se passe-t-il sans
lui ?

- **Indicateurs**, par run de M4 et de ses ablations, calculés sur les enregistrements :
  - le nombre de configurations distinctes et le nombre d'exécutions par stratégie ;
  - la **durée de l'exploration initiale**, c'est-à-dire le nombre de cycles avant que toutes les
    stratégies aient été exécutées une fois. Leur indice est +∞ tant qu'elles ne l'ont pas été :
    sous un budget de 3 à 5 stratégies sur 9, cette phase occupe plusieurs des 16 cycles ;
  - la **part des choix dus au bonus**. L'outil de rejeu d'E3.6 recalcule, à partir des
    enregistrements, la sélection S^exploit_{t+1} qu'on aurait obtenue en retirant b de
    l'indice, l'admissibilité restant inchangée. On rapporte la part des cycles où
    S_{t+1} ≠ S^exploit_{t+1}, et la part des stratégies de S_{t+1} \ S^exploit_{t+1}. C'est un
    contrefactuel calculé, sans run ;
  - les réessais après alarme : stratégies délaissées, choisies dans les L cycles qui suivent une
    alarme.
- **Ablations** (ajoutées à E3.4) : ξ = 0, c'est-à-dire l'exploitation pure après l'exploration
  initiale, et ξ ∈ {0,005 ; 0,08} autour de la valeur nominale 0,02. Avec ξ = 0, l'admissibilité
  change aussi, puisqu'elle contient b : le rapport le dit.

### E3.8c — Admissibilité seule

Question : que fait le seuil η_coh, séparé du poids de la cohérence dans l'utilité ?

- **Problème du protocole du kit** : l'ablation « sans C_coh » met à zéro à la fois w_coh et
  η_coh, ce qui confond deux mécanismes.
- **Ablations, en plan factoriel 2 × 2**, ajoutées à E3.4 :
  - M4 complet ;
  - η_coh = 0 seul : tout est admissible, w_coh est conservé ;
  - w_coh = 0 seul : η_coh est conservé ;
  - les deux à zéro, c'est-à-dire l'ablation « sans C_coh » du kit.
- **Indicateurs** :
  - les exclusions (couples stratégie × cycle non admissibles), leur durée, et les stratégies
    exclues ;
  - les réadmissions observées, comparées à la borne de la prop. 6.4.
- **Borne calculée** avec les paramètres par défaut (η_coh = 0,6 ; ξ = 0,02). C'est un calcul
  sur la formule, pas une mesure : m*(γ_nom = 0,9) ≈ 40,3 cycles, et m*(γ_bas = 0,6) ≈ 6,2
  cycles. Sur 16 cycles, la borne ne garantit donc une réadmission qu'après une alarme. La borne
  est un majorant : le délai réel peut être plus court.
- **Attendu écrit** (section 6.6.3) : l'admissibilité agit peu sur un horizon court. Ce que les
  données en montreront, quel qu'il soit, est rapporté tel quel.

### E3.8d — Signaux et conflits

Par scénario, méthode et graine, on compte :
- les RevisionSignal, ArbitrationSignal, conflits chroniques (déf. 6.13) et battements
  (déf. 6.14) ;
- les ChangeRequest émises.

Attendu écrit : des signaux de révision sous S4, aucun ou presque sous S0. Le jugement de ces
signaux revient à E4 ; E3 ne les compte que pour le tableau 6.15.

## 6. Budget de calcul (ordre de grandeur, à remplacer par la phase 0)

Repères mesurés en E2 :
- l'apprentissage est négligeable : s1 ≈ 40 ms, s2 ≈ 80 ms, s6 ≈ 0,6 s par cycle ;
- le coût d'un cycle est dominé par l'algorithme 1 : 15,6 à 36,4 s sous C2.

En E3, (V2) ne porte que sur la fenêtre t et le catalogue est sous budget, mais il y a 16 cycles
au lieu de 4. Hypothèse de travail : **3 à 10 min par run**.

| Campagne | Runs | Durée estimée |
|---|---|---|
| E3.3 : M0–M4 + M1-ind (6 méthodes) × 6 scénarios × 10 graines | 360 | |
| E3.3 : témoin A/A (M1, M4 sur S0, seconde graine d'apprentissage) | 20 | |
| E3.3 : oracle M5, F = 6 configurations (M1 et M1-ind déjà joués) | 4 × 60 = 240 | |
| **Total E3.3** | **620** | **≈ 30 à 100 h** |
| E3.4 : 6 ablations du kit + 2 du plan 2 × 2 (E3.8c) + 3 valeurs de ξ (E3.8b) + 2 variantes (V-δL, V-ciblé) + 5 vecteurs w + 4 couples γ = 22 × 3 scénarios × 5 graines | 330 | ≈ 17 à 55 h |
| E3.6, E3.7, E3.8 | 0 (relecture) | minutes à heures |

Conséquences pratiques :
- La campagne E3.3 se lance en arrière-plan, graine par graine : toutes les méthodes d'une graine
  à la suite, l'ordre des méthodes permuté d'une graine à l'autre. Elle doit pouvoir reprendre
  après une interruption, et le poste doit rester éveillé.
- Si la phase 0 donne plus de 6 min par run, trois leviers, dans cet ordre : réduire E3.4 à 3
  graines ; jouer M5 sur les seuls scénarios de dérive ; réduire F à 4 configurations.
- Ne pas réduire les graines d'E3.3 sans écart D3-n.

## 7. Écarts anticipés (à confirmer, pas encore consignés)

Relevés à la lecture du kit et des chapitres ; chacun sera vérifié avant d'être écrit dans
`DEVIATIONS-E3.md`.

1. **`index` et `bonus` typés [0..1]** dans la figure 6.3, alors que l'indice vaut +∞ pour une
   stratégie jamais exécutée et que b peut dépasser 1 (signalé par le kit).
2. **Ordre des étapes 2 et 3 de l'algorithme 2** : C_cov (étape 2) utilise ω_t = 1 + λ·δ_t, mais
   δ_t n'est calculé qu'à l'étape 3 ; le simulateur calcule le capteur **avant** l'évaluation.
   E3.2 le tranchera ; la correction minimale probable est de calculer le capteur en premier (il
   est exogène, donc l'ordre ne crée aucune circularité).
3. **Invariant `parametres`** : la consigne (1) de 6.4 demande d'y vérifier que `policyChain` est
   ordonnée et contient les politiques des configurations ; le code 6.1 ne le fait pas.
4. **ρ dans la chaîne** : la règle d'ajustement ne s'applique pas à ρ (consigne (5) de 6.4) ;
   toutes les politiques de la chaîne partagent ρ = ∅.
5. **Compteurs observants** : modification de l'algorithme 1 et de la sémantique de la déf. 5.5
   quand la configuration varie (consigne (3) de 6.2) ; sans effet sur E2 si G-obs passe.
6. **Vérité terrain à court terme** au lieu de `final_result` de t+1 (règle 11) : changement de
   définition à écrire.
7. **(V2) sur la fenêtre t** au lieu des données complètes de la présentation (section 7.3 et E2).
8. **S4 modifie O^e** : c'est hors des hypothèses de la prop. 6.2, et le capteur est recommencé
   à c*. La modification de la TBox est un acte de l'expert (ChangeRequest acceptée), pas du
   contrôleur. Elle doit passer par un service distinct, et un test doit vérifier que `governance`
   ne l'appelle pas (règle 13).
9. **Retrait sur signal d'arbitrage** (consigne (7) de 6.5) : E3 émet les signaux mais ne simule
   pas la décision de l'expert ; à dire dans les limites.
10. **Remplacement des prédictions** (décision 5), si retenu.
11. **`ChangeRequest`** : elle est présente dans `models/cwm/cwm.ecore`, avec `changeDescription`,
    `changeReason`, `status`, `completed`, `requestDate`, `completionDate` et
    `modelElement [1..*]`. Il reste à vérifier :
    - son paquetage exact (`WarehouseOperation`) dans la conversion Ecore ;
    - le typage de `self.knowledge.provenance.strategy` dans `connexionCausale` (consigne (2) de 6.3).
12. **Concepts cibles** : le simulateur utilise `Inscription` comme cible ; `scenarios-derive.md`
    utilise `EnAbandon` et `Diplômé`, sans `Inscription`. Ce n'est pas une contradiction, puisque
    les profils du simulateur sont hypothétiques. Mais E3.2 rejoue les cibles du simulateur, et
    E3.3 celles des critères.
13. **Témoin A/A** redéfini (décision 9) : le kit le décrit comme deux répliques d'un même run,
    ce qui, avec un coût proxy, ne mesure aucun bruit.
14. **Saisonnalité du capteur** (décision 11), si l'option (b) est retenue : c'est une
    modification de la déf. 6.5.
15. **Ablation « sans C_coh » du kit** : elle confond poids et admissibilité ; le plan 2 × 2
    d'E3.8c la complète sans la remplacer.

## 8. Risques et parades

| Risque | Effet | Parade |
|---|---|---|
| Le capteur ne voit pas S1–S3 | K3 jugé sur des dérives invisibles, délai de détection indéfini | Composante extensionnelle (décision 2d) ; contrôle au prompt 3, avant le gel |
| Le capteur déclenche sur S0 (saisonnalité des fenêtres) | Fausses alarmes, γ_t abaissé sans raison, K3-S0 faussé | Séries de S0 examinées dès la phase 0 ; décision 11 avant le gel |
| Plancher A/A nul | Aucun effet filtré : répétition de K-rejets d'E2 | Décision 9 ; contrôle au prompt 3 que le plancher est non nul |
| Un critère dont les deux termes sont nuls (leçon d'E2) | Critère satisfait sans rien discriminer | Essai du prompt 3 : chaque critère doit varier entre au moins deux méthodes ; sinon le signaler avant le gel |
| Q3 dominé par le renouvellement des prédictions | K3-stab mesure la décision 5, pas la gouvernance | Décision 10 |
| Budget B qui couvre presque tout le catalogue | M4 ≈ M0, rien à explorer | B = 75 % des coûts a priori mesurés (D3-8 ; 40 % excluait s1a de toute configuration sous budget) ; rapporter la part des cycles où le choix ne porte que sur s1a |
| Exploration initiale longue | Une part notable des 16 cycles est jouée avant toute adaptation | Mesurée par E3.8b ; si elle dépasse c*, le dire avant le gel (il faudrait alors 32 cycles ou un catalogue réduit) |
| Admissibilité sans effet sur 16 cycles (m*(γ_nom) ≈ 40) | Ablation de l'admissibilité nulle | Attendu écrit ; E3.8c le mesure au lieu de le supposer |
| Coût mesuré non reproductible | Rejeu de la prop. 6.5 faussé | Proxy déterministe (décision 4) ; temps CPU enregistré à part, jamais dans un verdict |
| Accumulation des prédictions dans O^act | Coût de (V2) et taille dominés par les assertions | Décision 5 |
| Biais de sélection dans l'analyse des critères | Corrélations calculées sur les seules stratégies choisies | E3.8a sur les runs M0 |
| Durée de la campagne | Campagne interrompue ou tronquée | Lancement par graine avec reprise, ordre des méthodes permuté, poste éveillé ; leviers du § 6 |
| Fuite du futur vers le contrôleur | Résultat invalide (règle 16) | Test d'architecture : `governance` ne dépend pas d'`evaluation-e3` ni d'une fenêtre > t ; E3.8 vit dans `evaluation-e3` |
| Contraste fabriqué par le cas d'étude (leçon β1–β3 d'E2) | Effet attribué à tort à la gouvernance | Le rapport dit, pour chaque critère satisfait, ce qui le porte (E3.8 en donne les éléments), et signale les contrastes dus à la construction des scénarios |
| Régression d'E2 par la modification de l'algorithme 1 | Résultats d'E2 changés (règle 18) | G-obs en premier ; si E2.6 change, écart D3-n et relance datée, sans écraser |

## 9. Ce qui reviendra au manuscrit

- **Chapitre 6** :
  - écarts D3-n à reporter dans les consignes ;
  - tableaux 6.11–6.14 à régénérer à partir des profils mesurés (`simuler.py` côté thèse) ;
  - cas de battement mesuré, ou absence constatée ;
  - colonne « à vérifier » du tableau 6.15 renseignée (dont l'apport des critères ontologiques,
    E3.8a) ;
  - lecture de la section 6.6.3 (admissibilité, réaction) confrontée à E3.8c et E3.5 ;
  - décompte des métaclasses et des invariants pour le bilan.
- **Chapitre 5** : remarque sur les compteurs observants dans la déf. 5.5 ; politique par famille
  et remplacement des prédictions, si retenus.
- **Chapitre 7** : sections 7.2 (pile), 7.4 (scénarios), 7.6 (méthode d'E3 : témoin A/A,
  alternance, oracle, regret, E3.8) et ligne E3 du tableau 7.3.
- **Chapitre 8** : section 8.3 (`sec-val-e3`), dont une sous-section sur les mécanismes, et
  paragraphe H3 de la section 8.5.
- **Hors E3, encore ouvert** : la formulation du verdict de H2 dans la conclusion et le résumé
  (section 8.5, décision de l'auteur en attente).

## 10. Résultats de la phase 0 (prompt 0, 31/10/2026)

Sources : `results/E3/phase0-reconstruction-E2.json`, `results/E3/phase0-reconstruction-E2-6f5c119.json`,
`results/E3/inventaire-cwm-ch6.md`, `results/E3/E3-phase0.json` (commit `320dc51`, arbre propre),
`results/E3/E3-phase0-synthese.md`. Écarts : `DEVIATIONS-E3.md`, D3-1 à D3-6.

- **Reconstruction.**
  - `E2-final` se reconstruit (`mvn -o verify`, tests compris), et E2.6 redonne un résultat identique hors métadonnées et hors durées mesurées.
  - Même résultat avec le code d'E3 (commit `6f5c119`) : le remplacement des prédictions est désactivé par défaut, et le relevé des coûts est sans effet sur les décisions.
  - Maven 3.10 ne fonctionne pas hors ligne (plugin absent du dépôt local) : les campagnes utilisent Maven 3.9.9, comme en E2.
- **Inventaire** :
  - les 9 noms du CWM de la section 6.3 (`ChangeRequest` et ses propriétés) existent tels quels ;
  - `ReinjectionDecision.policy` et les 14 éléments de la figure 6.3 sont absents, comme attendu avant E3.0 ;
  - `KnowledgeFamily` n'a pas de famille « assertions » (D3-2).
- **Essai à blanc** (S0, graine 0, 9 stratégies, 16 cycles, θ0, remplacement des prédictions) :
  - Un run de M0 dure environ 4 min et une base de scénario se construit en environ 4 min. Estimation : 19 à 44 h pour E3.3, 10 à 23 h pour E3.4, plus 2,6 h de bases. C'est dans la fourchette basse du § 6.
  - Le coût est dominé par la réinjection. s1a coûte environ 5,6 s par cycle : ses règles concluent sur ∃aPasse.EvaluationEchouee, ce qui sollicite (V2) avec les données. s1b coûte 0,02 s. Le coût d'une stratégie est donc lié à sa sensibilité à la dérive des clics, un confondant à signaler dans les limites.
  - Le proxy « lignes + appels » n'explique la durée qu'à moitié (R² ≈ 0,47) : il faut choisir le proxy avant le gel.
  - O^act reste bornée (environ 1 700 à 2 600 axiomes), grâce au remplacement des prédictions.
- **Problèmes à trancher avant le gel** :
  1. **Saisonnalité confirmée** (décision 11 ; **tranchée le 31/10/2026 : série par position de fenêtre, D3-7** ; sur S0, 3 alarmes restantes, aux cycles 13 et 15, contre 14). Sur S0, 4 des 8 séries du capteur déclenchent le test de Page–Hinkley aux frontières de présentation (cycles 4, 8, 12, 16) : `EtudiantActif`, `EnAbandon`, `Diplome` (non nulle qu'en dernière fenêtre, par construction) et la nouveauté. Sans correction, γ serait abaissé à chaque fin de présentation, et K3-S0 et les fausses alarmes seraient faussés. L'option (b) du § 3, une série par position de fenêtre, devient nécessaire ; c'est un écart à la déf. 6.5.
  2. **M1 hors budget** (**tranché le 31/10/2026 : B = 75 %, soit 8,93 s, D3-8** ; M1, M1-ind et F sont sous budget ; sans s1a, les huit autres stratégies tiennent ensemble dans B, ce qui restreint l'exploration). Avec B = 40 % des coûts a priori (4,76 s), M1 = {s1a, s4a, s6a} coûte 8,61 s et M1-ind 7,49 s ; toute configuration qui contient s1a dépasse B.
  3. **Proxy de coût** (**tranché le 01/11/2026 : appels au raisonneur seuls, D3-9** ; coût a priori = moyenne sur les cycles avec candidats, D3-6 ; B = 45,9 appels ; M1 = 37,2 appels, M1-ind 30,5, F3 à F6 entre 14,4 et 25,2) : « appels au raisonneur seuls », ou la régression ci-dessus avec ses limites.
  4. **Scénario S4** inapplicable tel qu'écrit (D3-4 ; **tranché le 01/11/2026 : ActiviteReguliere typée au chargement si au moins 8 jours actifs dans la fenêtre, EtudiantActif ≡ Etudiant ⊓ ∃aActivite.ActiviteReguliere à c*** ; π(ÉtudiantActif) 0,875 → 0,690 au cycle 9, contre 0,843 avec « deux jours »), et classes de référence du capteur (D3-5 ; **tranché le 01/11/2026 : celles de l'essai à blanc** ; Module et Programme gardés dans C_cible pour C_cov ; S5 visible par π(EvaluationEchouee), alarme attendue).
  5. **Coût a priori** (**tranché le 01/11/2026 : moyenne des appels sur les cycles avec candidats, D3-6**).
  6. **Famille « assertions »** (**tranché le 01/11/2026 : littéral `assertion` ajouté à `KnowledgeFamily` par une option du constructeur, E2 inchangée, D3-2**).
- **E3.0 (prompt 1, 01/11/2026)** : `results/E3/E3.0-metamodele.json`, `E3.0-mutations.csv`, `E3.0-invariants.{json,csv}`, `E3.0-invariants-corriges.ocl`.
  - Structure : onze métaclasses et la propriété `policy` [0..1] ajoutées au paquetage Reinjection (`models/governance/*.ecore`, construits par `GovernanceMetamodelBuilder` ; `models/learning` d'E2 inchangé), aucune opération, toutes sous AnnotatedElement, aucune opposée ; cinq compositions (D3-13).
  - Corollaire 6.6 : S1–S4 satisfaites vis-à-vis du CWM 1.1 ; 14 mutations sur 14 détectées, 6 témoins sur 6 acceptés. Vis-à-vis du chapitre 5 : (S4) non satisfaite (`connexionCausale`), comme le dit la section 6.3.7 ; s'y ajoutent `policy` [0..1] et le littéral `assertion` de `KnowledgeFamily` (D3-2).
  - Non-régression : 79 modèles du dépôt, mêmes diagnostics sous les métamodèles d'E2 et d'E3 ; 29 cas des codes 5.1 à 5.4, mêmes verdicts ; aucun référentiel d'E2 conservé (D2-24), conformité d'un référentiel à configuration fixe vérifiée par `connexionCausale/L2`.
  - Codes 6.1 et 6.2 : 7 invariants, tous analysés tels qu'écrits (aucune adaptation de noms ; le typage de `provenance.strategy` face à `s.model`, consigne (2), passe) ; 35 cas, 33 conformes à l'attendu tels qu'écrits, 35 après correction (D3-11, D3-12). Indice et bonus vides pour +∞ (D3-10).
- **E3.1 et E3.2 (prompt 2, 01/11/2026)** : `results/E3/E3.1-proprietes.json`, `E3.2-simulateur.json`, `E3.2-controleur.json`, `phase0-reconstruction-E2-6c1a6be[-compteurs-observants].json`.
  - Module `governance` : contrôleur (algorithme 2, étapes 2 à 4), capteur et Page–Hinkley par position de fenêtre (D3-7), critères, statistiques actualisées, sélection sous budget, règle de la définition 6.11, évaluateur de la politique (d_t, e_t), signaux de révision, conflits, enregistrement (`GovernanceStore`) ; compteurs observants dans l'algorithme 1 (D3-17).
  - G-crit 2 000/2 000 (critères dans [0, 1], indépendants de θ ; aucun raisonneur accessible au module) ; G-readm : 3 905/3 905 exclusions levées dans la borne m* (γ constant), 4 959/4 959 (γ variable, borne de la section 6.4.1) ; G-var 5 000/5 000, contre-exemples trouvés sans (c) (relâchement juste après un durcissement) et sans (d) (relâchements rapprochés) ; G-chron : 3 030/3 030 avec la lecture corrigée (D3-16), 4 029/4 474 telle qu'écrite (445 cas limites) ; G-sûreté : statique conforme, 6 941 écritures examinées, aucune hors configuration et décisions ; G-causal : 0/277 décisions rejetées en lecture du référentiel, variante fautive détectée 50/50, enregistrements conformes aux codes 6.1 et 6.2 ; G-obs : E2.6 rejouée avec compteurs observants et configuration complète, identique à `E2-final` (et sans eux sur le même commit).
  - E3.2 : décisions et estimations identiques au simulateur sur les 10 cycles (0 écart), avec les précisions D3-14.
  - Reste pour le prompt 3 : la politique par famille (D3-15, à valider) ; le test dynamique de sûreté sur un run réel (O^e et statuts du service de réinjection), à faire avec la boucle gouvernée.
- **Non fait en phase 0** :
  - aucune structure SQL n'est appliquée dans l'essai à blanc (taux de lignes refusées nul) ;
  - les compteurs observants et la gouvernance ne sont pas codés (prompt 2) ;
  - les scénarios S1–S5 ne sont pas générés (prompt 3).
