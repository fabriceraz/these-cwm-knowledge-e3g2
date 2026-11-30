# Catalogue des stratégies d'E3 (𝒮)

Le catalogue d'E2 (s1–s6, `spec/chapitre5-complet.pdf`, tableau 5.7) est **réutilisé tel quel**,
avec ses replis (D2-3 : s4 par gabarit ; D2-4 : s5 par n-grammes). E2 a montré qu'il est trop
pauvre pour une sélection : s5 produit les mêmes candidats à chaque cycle, s4 un seul, et rien
ne distingue les stratégies sous une dérive de l'activité en ligne. La section 6.3.2 fixe la
règle : **une variante de paramètres est une autre stratégie du catalogue** (le contrôleur ne
règle pas d'hyperparamètre, il choisit entre variantes).

## Catalogue par défaut (10 stratégies ; à valider par l'auteur au prompt 3)

| Id | Base | Variante | Familles | Sensible à S1–S3 (clics) | Coût a priori (aprioriCost) |
|---|---|---|---|---|---|
| s1a | s1 | FP-growth, support 5 %, confiance 0,6, attributs d'activité | logique | oui | mesuré à l'essai à blanc |
| s1b | s1 | FP-growth, attributs d'évaluation seulement (scores, remises) | logique | non | idem |
| s2 | s2 | TANE (inchangée) | structurelle | non | idem |
| s3 | s3 | profilage (inchangé) | statistique | partiellement | idem |
| s4a | s4 | gabarit n = 2 | logique | non | idem |
| s4b | s4 | gabarit n = 3 | logique | non | idem |
| s5 | s5 | n-grammes (inchangée) | correspondance | non | idem |
| s6a | s6 | forêt aléatoire, variables d'activité (clics) | assertions | oui | idem |
| s6b | s6 | forêt aléatoire, variables d'évaluation | assertions | non | idem |
| s4dl | s4 | DL-Learner (CELOE), processus séparé, si l'auteur l'accepte (comparaison externe d'E2) | logique | oui (règle « aucune activité ») | idem |

- Le **coût a priori** est la moyenne de l'essai à blanc (cycle 1, une graine), apprentissage
  **et** traitement des candidats par la réinjection, exprimée dans l'unité du budget B. Il est
  figé dans `docs/E3-criteres.md`.
- **Budget B** : défaut = 40 % de la somme des coûts a priori (environ 3 à 5 stratégies par
  cycle). Si B couvre toutes les stratégies admissibles, il n'y a rien à explorer (section 6.2.6).
- **Coût mesuré et déterminisme** : le coût entre dans la décision (C_cost, c̄). Un temps
  mesuré varie d'une exécution à l'autre ; la prop. 6.5 n'en souffre pas (on rejoue à partir
  des coûts *enregistrés*), mais deux répétitions d'un même scénario divergent. Décision de
  l'auteur au prompt 0 : (a) temps CPU mesuré (défaut, réaliste) ; (b) coût **proxy
  déterministe** (lignes lues + appels au raisonneur × constante), qui rend les runs
  reproductibles bit à bit. Dans les deux cas, enregistrer les deux.
- Indépendance (déf. 6.4) : s1a/s1b, s4a/s4b, s6a/s6b partagent leur algorithme : ils ne sont
  **pas** indépendants au sens des signaux de révision. Paires indépendantes utiles : (s1·, s4·),
  (s1·, s4dl), (s4·, s6·) pour les connaissances logiques.
- Prédictions (s6a, s6b) : séparation maintenue (`PréditÀRisque`) ; r = 1 pour la famille
  assertions (D2-5). Leçon d'E2 : les assertions confirmées s'accumulent et dominent la taille de
  O^act et le coût de (V2) → décision de l'auteur : borner (remplacement à chaque cycle, ou
  fenêtre w = 1 pour cette famille), à consigner.
