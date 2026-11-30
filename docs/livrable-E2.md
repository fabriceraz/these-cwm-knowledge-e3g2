# Livrable attendu : pack `pack-these-E2`

Même principe que le pack E1 (qui a été intégré tel quel dans la thèse) :

```
pack-these-E2/
  generated/
    chiffres-e2.tex          macros \Rinj... (lettres seulement), une par chiffre cité
    tab-e2-*.tex             tableaux booktabs, un par sous-expérience
    tab-e26-deroule.tex      remplace le tableau 5.8 (section 5.6), mêmes colonnes
  validation-experimentale-E2.tex   section du chapitre 8 (sera adaptée à l'intégration)
  RAPPORT-E2.md
  DEVIATIONS-E2.md           écarts D2-1, D2-2, …
  results/                   CSV/JSON bruts nécessaires aux figures (coûts, sensibilité)
  MANIFESTE.json             SHA-256 de chaque fichier
  PROVENANCE.md              commit, étiquette E2-final, date, machine (CPU, RAM, OS, JVM)
```

## Règles d'écriture des fichiers LaTeX générés

- Aucun numéro de résultat de la thèse écrit en dur : utiliser les étiquettes.
  Pour une proposition, une définition, une section, un tableau : `\cref{…}`.
  Pour un corollaire : `corollaire~\ref{…}`. Pour un code OCL : `code~\ref{…}`.
  Pour l'algorithme : `l'\cref{alg-reinjection}`.
- Étiquettes des tableaux générés : `tab-e2-…` (tirets, pas de deux-points).
- Écarts cités par une macro `\ecartE{n}` (à définir à l'intégration), jamais en dur.
- Pas d'accents dans les noms de macros ; texte en français.

## Étiquettes de la thèse utilisables

Chapitre 5 : `ch-reinjection`, `sec-5-1`, `sec-5-1-5`, `def-reinjection`,
`tab-reinj-proprietes`, `sec-r-cycle`, `def-objetK`, `def-ontologie-active`,
`def-validation`, `def-politique`, `prop-monotonie`, `def-operations`, `fig-cycle`,
`alg-reinjection`, `prop-preservation`, `ex-5-lot`, `prop-operations`,
`cor-propagation`, `prop-reversibilite`, `tab-garanties`, `sec-r-niveaux`,
`def-action`, `prop-reecriture`, `tab-niveaux`, `sec-r-learning`, `fig-learning`,
`ocl-provenance`, `ocl-unite-stat`, `ocl-statut-courant`, `ocl-action`,
`cor-learning`, `tab-services-exec`, `sec-r-strategies`, `def-strategie`,
`tab-strategies`, `sec-5-5-3`, `sec-r-illustration`, `tab-deroule`, `sec-5-6-3`,
`tab-bilan-v2`.
Autres : `h-reinj`, `tab-experiences`, `prop-kmd-semantique`, `eq-abox-induite`,
`sec-4-6`, `sec-val-e1`.

## Chiffres attendus au minimum

Pour chaque condition (C0, C1, C2) et chaque cycle : I1 à I6 ; pour E2.2 : nombre de cas
et de succès par propriété ; pour E2.6 : le tableau qui remplace le tableau 5.8 ; pour
E2.7 : taux de complétude ; verdicts de E2-criteres.md.
