# Livrable attendu : pack `pack-these-E4`

Même principe que les packs E1 à E3, intégrés tels quels dans la thèse.

```
pack-these-E4/
  generated/
    chiffres-e4.tex          macros \Audit... (lettres seulement), une par chiffre cité
    tab-e4-*.tex             tableaux booktabs avec légende et étiquette tab-e4-...
    tab-e4-exemple-*.tex     les trois explications d'exemple (annexe D)
    plot-e4-*.tex            coordonnées pgfplots (une série par fichier), si une figure sert
  rapport/generated/         tableaux bruts du rapport complet (sans flottant)
  validation-experimentale-E4.tex   section du chapitre 8 (étiquette sec-val-e4), avec une
                                    sous-section « Limites et menaces à la validité »
  validation-E4-controle.tex        document minimal qui compile la section seule
  RAPPORT-E4.md
  DEVIATIONS-E4.md           écarts D4-1, D4-2, …
  ecarts/                    E4-protocole.md, E4-criteres.md (figés), livrable-E4.md
  results/                   CSV/JSON bruts de synthèse (sources uniques des chiffres)
  pdf/                       rapport-E4.pdf, validation-E4-controle.pdf
  MANIFESTE.json             SHA-256 de chaque fichier
  PROVENANCE.md              commit, étiquette E4-final, date, machine (CPU, RAM, OS, JVM, Python)
  LISEZMOI-INTEGRATION.md    guide d'intégration (comme pour E3), dont la liste des décisions
                             qui reviennent à l'auteur
```

## Règles d'écriture des fichiers LaTeX générés

- **Aucun numéro de résultat de la thèse écrit en dur** : `\cref{…}` pour une proposition, une
  définition, une section, un tableau ; `code~\ref{ocl-decision}` ; `l'\cref{alg-gouvernance}` ;
  `hypothèse~\ref{h-expl}`. Le script de génération refuse « définition 6.x », « tableau 6.x »,
  etc. écrits en dur.
- Étiquettes des tableaux et figures générés : `tab-e4-…`, `fig-e4-…`. **Réservée** :
  `tab-e4-criteres`, qui existe déjà au chapitre 6 (critères proposés). Le tableau des critères
  figés et de leurs résultats s'appelle `tab-e4-h4`.
- Écarts cités par une macro `\ecartA{n}` (définie à l'intégration), jamais en dur.
- Macros préfixées `\Audit` (ne pas utiliser `\R`, `\Rinj`, `\Gouv`, `\Gv`, déjà prises, ni `\Expl`, réservé par LaTeX3 : `\ExplSyntaxOn`, `\ExplFileDate`). Pas
  d'accents ni de chiffres dans les noms de macros.
- Nombres avec `\num{…}` (siunitx, `locale=FR`). Notations de la thèse : `\Oe`, `\Oact`,
  `\fichier{…}`, `\cls{…}` pour un nom de métaclasse.
- Le verdict de H4 se cite **avec sa lecture** (règle apprise d'E2 et d'E3) : ce qui le porte,
  et ce qu'il ne dit pas (compréhension par un utilisateur, bien-fondé des décisions,
  authenticité des traces).

## Étiquettes de la thèse utilisables

Chapitre 6 : `ch-gouvernance`, `sec-6-3-6`, `sec-6-5-4`, `sec-g-conflits`, `def-justifiable`,
`def-signaux-tbox`, `def-conflit-chronique`, `def-battement`, `prop-rejouabilite`,
`prop-cout-cycle`, `prop-conflit-chronique`, `cor-gouvernance`, `alg-gouvernance`,
`ocl-configuration`, `ocl-decision`, `fig-gouvernance-mm`, `tab-questions-traces`,
`tab-questions-conflits`, `tab-e4-criteres`.
Chapitre 5 : `ch-reinjection`, `alg-reinjection`, `def-politique`, `def-operations`,
`fig-learning`, `ocl-provenance`, `ocl-unite-stat`, `ocl-statut-courant`, `ocl-action`.
Autres : `h-expl`, `h-gouv`, `tab-experiences`, `sec-7-stat`, `sec-val-e1`, `sec-val-e2`,
`sec-val-e3`, `sec-val-e3-limites`, `sec-7-methode-e3`.
Une étiquette qui manque est signalée dans le guide d'intégration ; on n'en invente pas.

## Chiffres attendus au minimum

- Phase 0 : taille du corpus, décisions par type et par motif, ce que le référentiel enregistre
  (présent / déductible / complément).
- E4.0 (si B) : conservativité, mutations, invariants, identité d'E4.R avec E3.
- E4.1 : verdicts de l'auditeur sur les référentiels construits.
- E4.2 : décisions retrouvées, strict et complété, J2-faible et J2-fort, compléments par type,
  désaccords entre rejoueurs.
- E4.3 : par strate, population, taille de l'échantillon, échecs par condition et borne
  supérieure à 95 %.
- E4.4 : détection par opérateur et par condition ; part vue par J2-faible seul ; témoins ;
  falsification cohérente.
- E4.5 : par question, décisions concernées, réponses complètes, temps (médiane, quantile 95).
- E4.6 (si oui) : idem, sur les référentiels d'exercice, à part.
- E4.7 : coût de J1, J2, J3 ; appels au raisonneur.
