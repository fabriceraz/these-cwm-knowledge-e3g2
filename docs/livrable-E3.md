# Livrable attendu : pack `pack-these-E3`

Même principe que les packs E1 et E2, intégrés tels quels dans la thèse.

```
pack-these-E3/
  generated/
    chiffres-e3.tex          macros \Gouv... (lettres seulement), une par chiffre cité
    tab-e3-*.tex             tableaux booktabs avec légende et étiquette tab-e3-...
    plot-e3-*.tex            coordonnées pgfplots (une série par fichier)
  rapport/generated/         tableaux bruts du rapport complet (sans flottant)
  profils-mesures/           profils mesurés des stratégies, au format des hypothèses de
                             simuler.py (section 6.6), pour rejouer l'illustration
  validation-experimentale-E3.tex   section du chapitre 8 (étiquette sec-val-e3)
  validation-E3-controle.tex        document minimal qui compile la section seule
  RAPPORT-E3.md
  DEVIATIONS-E3.md           écarts D3-1, D3-2, …
  ecarts/                    E3-protocole.md, E3-criteres.md (figés), livrable-E3.md
  results/                   CSV/JSON bruts de synthèse (sources uniques des chiffres)
  pdf/                       rapport-E3.pdf, validation-E3-controle.pdf
  MANIFESTE.json             SHA-256 de chaque fichier
  PROVENANCE.md              commit, étiquette E3-final, date, machine (CPU, RAM, OS, JVM)
  LISEZMOI-INTEGRATION.md    guide d'intégration (comme pour E2)
```

## Règles d'écriture des fichiers LaTeX générés

- **Aucun numéro de résultat de la thèse écrit en dur** : `\cref{…}` pour une proposition, une
  définition, une section, un tableau, une équation ; `corollaire~\ref{cor-gouvernance}` ;
  `code~\ref{ocl-decision}` ; `l'\cref{alg-gouvernance}` ; `hypothèse~\ref{h-gouv}`. Le script de
  génération refuse « proposition 6.x », « tableau 6.x », etc. écrits en dur.
- Étiquettes des tableaux et figures générés : `tab-e3-…`, `fig-e3-…` (tirets).
- Écarts cités par une macro `\ecartG{n}` (à définir à l'intégration), jamais en dur.
- Macros préfixées `\Gouv` (ne pas utiliser `\Gv`, déjà pris par l'illustration de la section 6.6,
  ni `\R`, `\Rinj`). Pas d'accents ni de chiffres dans les noms de macros.
- Nombres avec `\num{…}` (siunitx, `locale=FR`). Notations de la thèse : `\Oe`, `\Oact`,
  `\fichier{…}`, `\Strat`, `\Pol`.
- Le verdict de H3 se cite **avec sa lecture** (règle apprise d'E2, D2-22) : la section ne
  présente pas un verdict calculé sans dire ce qui le porte.

## Étiquettes de la thèse utilisables

Chapitre 6 : `ch-gouvernance`, `sec-6-1` … `sec-6-6-5` (sous-sections `sec-6-k-j`),
`sec-g-ontologie`, `sec-g-composants`, `sec-g-algorithme`, `sec-g-conflits`, `sec-g-illustration`,
`def-configuration`, `def-controleur`, `def-reflexif`, `def-signaux-tbox`, `def-capteur`,
`def-admissible`, `def-alarme`, `def-oubli`, `def-chaine`, `def-indicateurs-reglage`, `def-ajuster`,
`def-matrice-conflits`, `def-conflit-chronique`, `def-battement`, `def-justifiable`,
`prop-surete-gouvernance`, `prop-exogeneite`, `prop-criteres`, `prop-readmission`,
`prop-rejouabilite`, `prop-variation-theta`, `prop-cout-cycle`, `prop-conflit-chronique`,
`cor-gouvernance`, `eq-dynamique`, `eq-coh`, `eq-cov`, `eq-stab`, `eq-cost`, `eq-utilite`, `eq-ucb`,
`alg-gouvernance`, `ocl-configuration`, `ocl-decision`, `fig-gouvernance-mm`,
`fig-ontologie-gouvernance`, `fig-niveaux-reflexif`, `fig-gouv-utilites`, `tab-criteres-ecarts`,
`tab-principes-gouv`, `tab-services-gouv`, `tab-questions-traces`, `tab-alg-ecarts`, `tab-conflits`,
`tab-diagnostic`, `tab-e4-criteres`, `tab-gouv-hypotheses`, `tab-gouv-capteur`, `tab-gouv-deroule`,
`tab-gouv-evaluations`, `tab-bilan-v3`.
Autres : `h-gouv`, `h-expl`, `tab-scenarios-derive`, `tab-experiences`, `tab-strategies`,
`alg-reinjection`, `def-politique`, `prop-monotonie`, `sec-5-6-3`, `sec-7-methode-e2`, `sec-7-stat`,
`sec-val-e1`, `sec-val-e2`, `sec-val-e2-limites`.

## Chiffres attendus au minimum

- E3.0–E3.2 : nombre de cas et de succès par propriété ; métaclasses ajoutées ; mutations ;
  invariants ; décisions identiques au simulateur.
- E3.3 : pour chaque méthode × scénario, Q1 à Q7 (médiane et quartiles sur les graines), tests et
  p ajustées, plancher A/A, verdict de H3 et ce qui le porte.
- E3.4 : tableau des ablations (descriptif).
- E3.5 : délais de détection et de réaction, fausses alarmes, identité du capteur entre méthodes.
- E3.6 : taux de décisions rejouées à l'identique ; invariants.
- E3.7 : appels au raisonneur et durée par étape de l'algorithme 2.
- Profils mesurés par stratégie (coût, concepts concernés, C_coh et C_stab avant/après c*) pour
  rejouer la section 6.6 avec des valeurs mesurées.
