# Stratégies du cas d'étude (tableau 5.7, déf. 5.8)

Chaque stratégie s = ⟨A, P, C, I⟩ est un **service d'exécution** : elle lit le référentiel
et les données, et renvoie des **candidats** (jamais d'écriture directe). Elle est décrite
dans le référentiel par une instance de la spécialisation de `MLModel` indiquée, avec
`produces`, `entryLevel`, `qualityMeasure`, `background` (= C) et, si utile,
`miningModel`. Les paramètres P sont fixés dans `config/strategies.yaml` et cités dans
E2-criteres.md.

| | A (métaclasse ; algorithme) | C (connaissance de fond) | I = (familles, ℓ0, q) | Implémentation |
|---|---|---|---|---|
| s1 | SemanticDataMining ; règles d'association (FP-growth) sur attributs discrétisés (activité par semaine, scores, résultat) | concepts réalisés (choix des attributs) | logique ; tbox ; confiance | Smile |
| s2 | SemanticDataMining ; découverte de dépendances fonctionnelles (TANE) | domaines des propriétés réalisées (élagage) ; **exclure les dépendances impliquées par une clé** | structurelle ; tbox ; 1 − erreur g3 | maison |
| s3 | SemanticDataMining ; profilage (histogrammes, sélectivités, corrélations entre colonnes de W2) | — | statistique ; metadata ; validité (stabilité de l'estimation entre sous-échantillons) | maison |
| s4 | LearningEnhancedOntology ; apprentissage d'expressions de classe à partir d'exemples (cible : inscriptions Fail/Withdrawn du cycle) | O^e uniquement | logique ; tbox ; précision | DL-Learner si disponible hors ligne ; sinon apprenant par raffinement restreint au gabarit `ÉtudiantActif ⊓ ≥n aPassé.ÉvaluationÉchouée ⊓ …` (écart D2-n) |
| s5 | LearningEnhancedOntology (conceptualMapping = vrai) ; similarité des intitulés de colonnes/tables avec les concepts | signature de O^e | correspondance ; metadata ; similarité | Word2Vec si disponible hors ligne ; sinon n-grammes de caractères TF-IDF (écart D2-n) |
| s6 | LearningAndReasoningSystem ; forêt aléatoire de prédiction du risque, sorties filtrées par les disjonctions de O^e | disjonctions de O^e | logique (assertions `PréditÀRisque`) ; structure (attribut) ; calibrage (Brier ou ECE) | Smile |

Points de vigilance :
- **Prédictions (s6)** : les assertions vont dans `PréditÀRisque`, jamais dans
  `ÉtudiantÀSuivre` (sauf condition d'ablation C2e). Elles sont **remplacées** à chaque
  cycle (opération Remplacer), pas accumulées. Le seuil de stabilité r n'a pas de sens
  pour elles (section 5.6.3) : l'auteur décide au prompt 0 s'il est mis à 1 pour la
  famille « assertions » (paramètre par famille) ou si s6 n'entre qu'au niveau
  structure ; à consigner.
- **Qualité q** ∈ [0, 1] pour toutes les familles ; formule exacte écrite dans le code
  et dans le rapport.
- **Coût** : temps d'exécution et mémoire de chaque stratégie, par cycle (pour E2.3 et
  pour le chapitre 6).
- **Provenance** : enregistrer la connaissance de fond **effectivement utilisée** à chaque
  exécution et les contraintes appliquées au chargement des données d'apprentissage,
  sinon la règle d'indépendance n'est pas vérifiable (consigne 4 de la section 5.5,
  consigne 3 de la section 5.6).
