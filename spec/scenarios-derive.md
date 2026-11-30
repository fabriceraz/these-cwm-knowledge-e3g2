# Cycles et scénarios de dérive d'E3 (tableau 3.4 [tab-scenarios-derive], section 6.1.5)

## Pourquoi des cycles plus fins qu'en E2

Avec quatre présentations d'OULAD, aucune méthode de sélection ne peut rien apprendre
(section 6.1.5) : six stratégies, quatre cycles, un retour partiel. E3 découpe donc le temps
plus finement, et place des dérives **connues** (cycle et nature) pour mesurer la détection
et le délai de réaction. Les dérives sont **semi-synthétiques** : construites par
transformation déterministe des données d'OULAD **avant le chargement**, ce qui préserve
l'hypothèse de la prop. 6.2 (D⁺ ne dépend pas des décisions).

## Cycles (décision de l'auteur au prompt 0 ; défaut ci-dessous)

- **Défaut : 16 cycles** = 4 présentations (2013B, 2013J, 2014B, 2014J) × 4 fenêtres par
  présentation, découpées par jour : [0, L/4), [L/4, L/2), [L/2, 3L/4), [3L/4, L] où
  L = `module_presentation_length` du cours.
- Au cycle t, les stratégies voient toutes les données des fenêtres ≤ t (cumul, comme E2) ;
  la réinjection et (V2) portent sur les données de la fenêtre t (pour borner le coût de
  (V2), leçon D2-19) ; l'évaluation porte sur la fenêtre t + 1.
- **Vérité terrain à court terme** (cycle évalué e = t + 1) : pour une inscription active,
  « à suivre » := échec (score < 40) ou non-remise de la prochaine évaluation de la fenêtre e,
  ou désinscription pendant e. `final_result` reste la vérité terrain de fin de présentation,
  rapportée à part. Aucune donnée d'une fenêtre > t ne sert à l'apprentissage du cycle t
  (règle 11).
- Option : 8 fenêtres par présentation (32 cycles) si le budget le permet.

## Scénarios (un générateur, une graine de données par répétition)

Notation : c* = cycle de la dérive (défaut c* = 9, début de 2014B), π = transformation.
Toutes les transformations s'appliquent aux fichiers d'OULAD avant chargement, et sont
enregistrées (scénario, paramètres, graine, empreinte des données produites).

| Scén. | Type | Construction sur OULAD (défaut) | Vérité de la dérive | Effet attendu sur les stratégies |
|---|---|---|---|---|
| S0 | aucune | données d'OULAD telles quelles (dérive naturelle B/J et 2013/2014 seulement) | aucune dérive injectée | aucune ; la gouvernance ne doit pas dégrader |
| S1 | données, graduelle | « passage à l'enseignement hybride » : à partir de c*, une fraction f(t) croissante (0 → 1 en 6 cycles) des inscriptions voit ses clics `studentVle` **permutés** entre inscriptions du même module et de la même fenêtre (marges conservées, lien activité → résultat détruit) | c* … c*+5 | dégradation progressive de s1 et de s6-clics ; s4 et s6-éval peu touchées |
| S2 | données, soudaine | même permutation, f = 1 dès c* | c* | idem, brutale |
| S3 | données, récurrente | régimes alternés : permutation pendant les cycles {c*, c*+1}, {c*+4, c*+5}, … | début de chaque bloc | réactivation d'une stratégie déjà efficace |
| S4 | sémantique (intensionnelle) | à c*, l'expert modifie O^e (événement daté, enregistré comme ChangeRequest acceptée) : par défaut, redéfinition de `ÉtudiantActif` (au moins **deux** activités dans la fenêtre) et ajout d'une disjonction `PréditÀRisque ⊓ Diplômé ⊑ ⊥` | c* | réévaluation sous la nouvelle norme ; signaux de révision possibles ; capteur recommencé (prop. 6.2, schéma constant mais O^e modifiée : à consigner) |
| S5 | bruit et contradictions | à partir de c*, 10 % des scores d'évaluation tirés au hasard dans [0, 100] et 5 % de lignes contradictoires (même inscription, deux résultats) présentées au chargement | c* | robustesse : distinguer bruit et dérive ; pas d'alarme attendue sur les proportions si le bruit est symétrique |

Points de vigilance :
- La permutation de S1–S3 doit **changer p(y | X)** sans changer les proportions des concepts
  cibles calculées par le capteur, sinon le capteur ne voit rien : ajouter, pour S1–S3, une
  composante **extensionnelle** contrôlée (par défaut : à partir de c*, retrait de 30 % des
  activités des inscriptions permutées, ce qui fait baisser π^e(ÉtudiantActif)). Le rapport
  dit, scénario par scénario, si le capteur pouvait voir la dérive (dérive « visible » ou
  « invisible »). Une dérive invisible du capteur ne peut être vue que par d_t (rétrogradations) :
  c'est un résultat, pas un échec.
- S4 modifie O^e : la prop. 6.2 suppose O^e constante pour l'exogénéité ; le capteur est
  recommencé à c* (comme après une révision de schéma, section 6.2.3).
- Les paramètres (c*, f, taux) sont fixés dans `docs/E3-criteres.md` **avant** exécution.
- Chaque scénario est rejoué pour plusieurs **graines de données** (tirages des permutations,
  du bruit) et la même graine sert à toutes les méthodes (comparaisons appariées).

## Concepts cibles et classes de référence (défaut, à valider)

C_cible = {ÉtudiantÀSuivre, ÉtudiantActif, ÉvaluationÉchouée, EnAbandon, Diplômé, Module,
Programme} ; classes de référence de la nouveauté : {Étudiant}. Les concepts appris
(ÉtudiantEnDifficulté, …) ne sont pas des cibles : ils sont concernés par subsomption.
