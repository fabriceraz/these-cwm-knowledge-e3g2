# E2 — charge W et paramètres des stratégies, à valider avant le gel des critères

Document de relecture (prompt 3). Sources qui font foi : `modules/workload/src/main/resources/W/*.sql` et
`config/strategies.json`. Essai à blanc : une exécution par requête sur la présentation 2013J (cycle 2), base
chaude, sans échauffement ; durées et lignes indicatives, non des mesures d'E2.4 (`results/E2/E2.3-charge-W.json`).

## Charge W (22 requêtes)

| Requête | Famille | Intitulé | Mécanisme susceptible d'agir | Lignes (2013J) | Durée (s) |
|---|---|---|---|---:|---:|
| W1-01 | W1 | Inscriptions par module | aucun (témoin) | 6 | 0.0 |
| W1-02 | W1 | Inscriptions par programme | aucun (témoin), sauf structures nouvelles de la dimension | 4 | 0.0 |
| W1-03 | W1 | Inscriptions par domaine et résultat final | aucun (témoin) | 8 | 0.0 |
| W1-04 | W1 | Score moyen par programme | aucun (témoin) | 4 | 0.1 |
| W1-05 | W1 | Clics totaux par domaine | aucun (témoin) | 2 | 5.5 |
| W1-06 | W1 | Score moyen par domaine et type d'évaluation | aucun (témoin) | 5 | 0.1 |
| W2-01 | W2 | Peu de clics les semaines 1 à 3 et premier TMA < 40 | statistiques et corrélations fournies à l'optimiseur (s3) | 39 | 0.3 |
| W2-02 | W2 | Région, indice de défavorisation et niveau d'études conjoints | statistiques et corrélations (s3) | 21 | 0.0 |
| W2-03 | W2 | Moins de 35 ans, déjà inscrits, au moins 120 crédits | statistiques et corrélations (s3) | 201 | 0.0 |
| W2-04 | W2 | Plus de 100 clics sur le forum et score moyen d'au moins 70 | statistiques et corrélations (s3) | 3310 | 9.4 |
| W2-05 | W2 | Handicap déclaré et inscription précoce (plus de 30 jours avant le début) | statistiques et corrélations (s3) | 713 | 0.1 |
| W3-01 | W3 | Inscriptions à la fois diplômées et en abandon | optimisation sémantique : disjonction Diplômé / EnAbandon (K2), clé | 0 | 0.0 |
| W3-02 | W3 | Regroupement redondant programme → domaine | optimisation sémantique : dépendance programme → domaine (α5, K3) | 4 | 0.0 |
| W3-03 | W3 | Scores hors de l'intervalle [0, 100] | optimisation sémantique : co-domaine (K1) | 0 | 0.0 |
| W3-04 | W3 | Évaluations d'étudiants non inscrits au module | optimisation sémantique : dépendance d'inclusion | 0 | 0.1 |
| W4-01 | W4 | Étudiants à suivre (définition du domaine), à mi-présentation | extension du vocabulaire ; sert à I4b | 609 | 6.5 |
| W4-02 | W4 | Étudiants à suivre, variante qui utilise le concept appris (au moins deux échecs) | extension du vocabulaire (concept appris, sélection de membres K6) ; I4b | 113 | 6.4 |
| W4-03 | W4 | Étudiants à suivre encore inscrits à mi-présentation | extension du vocabulaire ; I4b | 556 | 7.2 |
| W5-01 | W5 | Clics par type d'activité, par semaine et par module | conception physique (index proposés ou appliqués) | 2270 | 42.4 |
| W5-02 | W5 | Vingt ressources les plus consultées | conception physique | 20 | 42.5 |
| W5-03 | W5 | Clics avant la première évaluation, par inscription | conception physique | 7813 | 19.0 |
| W5-04 | W5 | Jours actifs et score moyen par inscription | conception physique | 7075 | 9.0 |

Durée totale d'un passage de W (essai à blanc) : 149 s.

## SQL de W

### W1-01

```sql
-- W1-01 (W1) : Inscriptions par module
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, COUNT(*) AS inscriptions
FROM studentInfo si
WHERE si.code_presentation = '${P}'
GROUP BY si.code_module
ORDER BY si.code_module
```

### W1-02

```sql
-- W1-02 (W1) : Inscriptions par programme
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin), sauf structures nouvelles de la dimension
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.programme, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.programme
ORDER BY m.programme
```

### W1-03

```sql
-- W1-03 (W1) : Inscriptions par domaine et résultat final
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.domaine, si.final_result, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.domaine, si.final_result
ORDER BY m.domaine, si.final_result
```

### W1-04

```sql
-- W1-04 (W1) : Score moyen par programme
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.programme, AVG(CAST(sa.score AS DOUBLE)) AS score_moyen, COUNT(*) AS evaluations
FROM studentAssessment sa
JOIN assessments a ON a.id_assessment = sa.id_assessment
JOIN Module m ON m.code_module = a.code_module
WHERE a.code_presentation = '${P}' AND sa.score IS NOT NULL
GROUP BY m.programme
ORDER BY m.programme
```

### W1-05

```sql
-- W1-05 (W1) : Clics totaux par domaine
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.domaine, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN Module m ON m.code_module = sv.code_module
WHERE sv.code_presentation = '${P}'
GROUP BY m.domaine
ORDER BY m.domaine
```

### W1-06

```sql
-- W1-06 (W1) : Score moyen par domaine et type d'évaluation
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.domaine, a.assessment_type, AVG(CAST(sa.score AS DOUBLE)) AS score_moyen
FROM studentAssessment sa
JOIN assessments a ON a.id_assessment = sa.id_assessment
JOIN Module m ON m.code_module = a.code_module
WHERE a.code_presentation = '${P}' AND sa.score IS NOT NULL
GROUP BY m.domaine, a.assessment_type
ORDER BY m.domaine, a.assessment_type
```

### W2-01

```sql
-- W2-01 (W2) : Peu de clics les semaines 1 à 3 et premier TMA < 40
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations fournies à l'optimiseur (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH clics AS (
  SELECT code_module, id_student, SUM(sum_click) AS n
  FROM studentVle
  WHERE code_presentation = '${P}' AND "date" BETWEEN 0 AND 20
  GROUP BY code_module, id_student),
premier AS (
  SELECT a.code_module, sa.id_student, MIN(a."date") AS d
  FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
  WHERE a.code_presentation = '${P}' AND a.assessment_type = 'TMA'
  GROUP BY a.code_module, sa.id_student)
SELECT si.code_module, si.id_student
FROM studentInfo si
JOIN clics c ON c.code_module = si.code_module AND c.id_student = si.id_student
JOIN premier p ON p.code_module = si.code_module AND p.id_student = si.id_student
JOIN assessments a ON a.code_module = si.code_module AND a.code_presentation = si.code_presentation
  AND a.assessment_type = 'TMA' AND a."date" = p.d
JOIN studentAssessment sa ON sa.id_assessment = a.id_assessment AND sa.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND c.n < 30 AND sa.score < 40
ORDER BY si.code_module, si.id_student
```

### W2-02

```sql
-- W2-02 (W2) : Région, indice de défavorisation et niveau d'études conjoints
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
WHERE si.code_presentation = '${P}' AND si.region = 'Scotland' AND si.imd_band = '0-10%'
  AND si.highest_education = 'Lower Than A Level'
ORDER BY si.code_module, si.id_student
```

### W2-03

```sql
-- W2-03 (W2) : Moins de 35 ans, déjà inscrits, au moins 120 crédits
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
WHERE si.code_presentation = '${P}' AND si.age_band = '0-35' AND si.num_of_prev_attempts > 0
  AND si.studied_credits >= 120
ORDER BY si.code_module, si.id_student
```

### W2-04

```sql
-- W2-04 (W2) : Plus de 100 clics sur le forum et score moyen d'au moins 70
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH forum AS (
  SELECT sv.code_module, sv.id_student, SUM(sv.sum_click) AS n
  FROM studentVle sv JOIN vle v ON v.id_site = sv.id_site
  WHERE sv.code_presentation = '${P}' AND v.activity_type = 'forumng'
  GROUP BY sv.code_module, sv.id_student),
notes AS (
  SELECT a.code_module, sa.id_student, AVG(CAST(sa.score AS DOUBLE)) AS m
  FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
  WHERE a.code_presentation = '${P}' AND sa.score IS NOT NULL
  GROUP BY a.code_module, sa.id_student)
SELECT f.code_module, f.id_student
FROM forum f JOIN notes n ON n.code_module = f.code_module AND n.id_student = f.id_student
WHERE f.n > 100 AND n.m >= 70
ORDER BY f.code_module, f.id_student
```

### W2-05

```sql
-- W2-05 (W2) : Handicap déclaré et inscription précoce (plus de 30 jours avant le début)
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
JOIN studentRegistration r ON r.code_module = si.code_module AND r.code_presentation = si.code_presentation
  AND r.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND si.disability = 'Y' AND r.date_registration < -30
ORDER BY si.code_module, si.id_student
```

### W3-01

```sql
-- W3-01 (W3) : Inscriptions à la fois diplômées et en abandon
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : disjonction Diplômé / EnAbandon (K2), clé
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT a.code_module, a.id_student
FROM studentInfo a
JOIN studentInfo b ON b.code_module = a.code_module AND b.code_presentation = a.code_presentation
  AND b.id_student = a.id_student
WHERE a.code_presentation = '${P}' AND a.final_result IN ('Pass', 'Distinction') AND b.final_result = 'Withdrawn'
ORDER BY a.code_module, a.id_student
```

### W3-02

```sql
-- W3-02 (W3) : Regroupement redondant programme → domaine
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : dépendance programme → domaine (α5, K3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.programme, m.domaine, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.programme, m.domaine
ORDER BY m.programme, m.domaine
```

### W3-03

```sql
-- W3-03 (W3) : Scores hors de l'intervalle [0, 100]
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : co-domaine (K1)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sa.id_assessment, sa.id_student
FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
WHERE a.code_presentation = '${P}' AND (sa.score < 0 OR sa.score > 100)
ORDER BY sa.id_assessment, sa.id_student
```

### W3-04

```sql
-- W3-04 (W3) : Évaluations d'étudiants non inscrits au module
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : dépendance d'inclusion
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sa.id_assessment, sa.id_student
FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
WHERE a.code_presentation = '${P}'
  AND NOT EXISTS (SELECT 1 FROM studentInfo si WHERE si.code_module = a.code_module
                  AND si.code_presentation = a.code_presentation AND si.id_student = sa.id_student)
ORDER BY sa.id_assessment, sa.id_student
```

### W4-01

```sql
-- W4-01 (W4) : Étudiants à suivre (définition du domaine), à mi-présentation
-- Mécanisme de la section 5.3 susceptible d'agir : extension du vocabulaire ; sert à I4b
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH actifs AS (
  SELECT DISTINCT sv.code_module, sv.id_student
  FROM studentVle sv JOIN courses c ON c.code_module = sv.code_module AND c.code_presentation = sv.code_presentation
  WHERE sv.code_presentation = '${P}' AND sv.sum_click > 0 AND sv."date" <= c.module_presentation_length / 2),
echecs AS (
  SELECT a.code_module, sa.id_student, COUNT(*) AS n
  FROM studentAssessment sa
  JOIN assessments a ON a.id_assessment = sa.id_assessment
  JOIN courses c ON c.code_module = a.code_module AND c.code_presentation = a.code_presentation
  WHERE a.code_presentation = '${P}' AND sa.score < 40 AND sa.date_submitted <= c.module_presentation_length / 2
  GROUP BY a.code_module, sa.id_student)
SELECT ac.code_module, ac.id_student
FROM actifs ac JOIN echecs e ON e.code_module = ac.code_module AND e.id_student = ac.id_student
WHERE e.n >= 1
ORDER BY ac.code_module, ac.id_student
```

### W4-02

```sql
-- W4-02 (W4) : Étudiants à suivre, variante qui utilise le concept appris (au moins deux échecs)
-- Mécanisme de la section 5.3 susceptible d'agir : extension du vocabulaire (concept appris, sélection de membres K6) ; I4b
-- Paramètres : ${P} présentation du cycle évalué ; ${N_ECHECS} seuil du concept appris (défaut 2). Charge fixée avant exécution (spec/charge-W.md).
WITH actifs AS (
  SELECT DISTINCT sv.code_module, sv.id_student
  FROM studentVle sv JOIN courses c ON c.code_module = sv.code_module AND c.code_presentation = sv.code_presentation
  WHERE sv.code_presentation = '${P}' AND sv.sum_click > 0 AND sv."date" <= c.module_presentation_length / 2),
echecs AS (
  SELECT a.code_module, sa.id_student, COUNT(*) AS n
  FROM studentAssessment sa
  JOIN assessments a ON a.id_assessment = sa.id_assessment
  JOIN courses c ON c.code_module = a.code_module AND c.code_presentation = a.code_presentation
  WHERE a.code_presentation = '${P}' AND sa.score < 40 AND sa.date_submitted <= c.module_presentation_length / 2
  GROUP BY a.code_module, sa.id_student)
SELECT ac.code_module, ac.id_student
FROM actifs ac JOIN echecs e ON e.code_module = ac.code_module AND e.id_student = ac.id_student
WHERE e.n >= ${N_ECHECS}
ORDER BY ac.code_module, ac.id_student
```

### W4-03

```sql
-- W4-03 (W4) : Étudiants à suivre encore inscrits à mi-présentation
-- Mécanisme de la section 5.3 susceptible d'agir : extension du vocabulaire ; I4b
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH actifs AS (
  SELECT DISTINCT sv.code_module, sv.id_student
  FROM studentVle sv JOIN courses c ON c.code_module = sv.code_module AND c.code_presentation = sv.code_presentation
  WHERE sv.code_presentation = '${P}' AND sv.sum_click > 0 AND sv."date" <= c.module_presentation_length / 2),
echecs AS (
  SELECT DISTINCT a.code_module, sa.id_student
  FROM studentAssessment sa
  JOIN assessments a ON a.id_assessment = sa.id_assessment
  JOIN courses c ON c.code_module = a.code_module AND c.code_presentation = a.code_presentation
  WHERE a.code_presentation = '${P}' AND sa.score < 40 AND sa.date_submitted <= c.module_presentation_length / 2)
SELECT ac.code_module, ac.id_student
FROM actifs ac
JOIN echecs e ON e.code_module = ac.code_module AND e.id_student = ac.id_student
JOIN studentRegistration r ON r.code_module = ac.code_module AND r.code_presentation = '${P}' AND r.id_student = ac.id_student
JOIN courses c ON c.code_module = r.code_module AND c.code_presentation = r.code_presentation
WHERE r.date_unregistration IS NULL OR r.date_unregistration > c.module_presentation_length / 2
ORDER BY ac.code_module, ac.id_student
```

### W5-01

```sql
-- W5-01 (W5) : Clics par type d'activité, par semaine et par module
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique (index proposés ou appliqués)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sv.code_module, v.activity_type, sv."date" / 7 AS semaine, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN vle v ON v.id_site = sv.id_site
WHERE sv.code_presentation = '${P}'
GROUP BY sv.code_module, v.activity_type, sv."date" / 7
ORDER BY sv.code_module, v.activity_type, semaine
```

### W5-02

```sql
-- W5-02 (W5) : Vingt ressources les plus consultées
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sv.id_site, v.activity_type, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN vle v ON v.id_site = sv.id_site
WHERE sv.code_presentation = '${P}'
GROUP BY sv.id_site, v.activity_type
ORDER BY clics DESC, sv.id_site
LIMIT 20
```

### W5-03

```sql
-- W5-03 (W5) : Clics avant la première évaluation, par inscription
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH premiere AS (
  SELECT code_module, MIN("date") AS d
  FROM assessments
  WHERE code_presentation = '${P}' AND "date" IS NOT NULL
  GROUP BY code_module)
SELECT sv.code_module, sv.id_student, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN premiere p ON p.code_module = sv.code_module
WHERE sv.code_presentation = '${P}' AND sv."date" < p.d
GROUP BY sv.code_module, sv.id_student
ORDER BY sv.code_module, sv.id_student
```

### W5-04

```sql
-- W5-04 (W5) : Jours actifs et score moyen par inscription
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH jours AS (
  SELECT code_module, id_student, COUNT(DISTINCT "date") AS j
  FROM studentVle
  WHERE code_presentation = '${P}'
  GROUP BY code_module, id_student),
notes AS (
  SELECT a.code_module, sa.id_student, AVG(CAST(sa.score AS DOUBLE)) AS m
  FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
  WHERE a.code_presentation = '${P}' AND sa.score IS NOT NULL
  GROUP BY a.code_module, sa.id_student)
SELECT j.code_module, j.id_student, j.j, n.m
FROM jours j JOIN notes n ON n.code_module = j.code_module AND n.id_student = j.id_student
ORDER BY j.code_module, j.id_student
```

## Paramètres des stratégies (`config/strategies.json`)

- **s1** (SemanticDataMining, produit logical, niveau tbox, q = confiance de la règle ; C : concepts réalisés (choix des attributs)) : `supportMin` = 0.05 ; `confianceMin` = 0.6 ; `antecedentMax` = 2 ; `reglesMax` = 10 ; `clicsFaibleMax` = 9 ; `clicsMoyenMax` = 49 ; `consequents` = ["premierTMA_echec", "resultat_Fail", "resultat_Withdrawn"]
- **s2** (SemanticDataMining, produit structural, niveau tbox, q = 1 - erreur g3 ; C : domaines des propriétés réalisées (élagage : colonnes réalisées seulement)) : `epsilon` = 0.05 ; `colonnesStudentInfo` = ["code_module", "region", "highest_education", "imd_band", "age_band", "disability", "final_result"]
- **s3** (SemanticDataMining, produit statistical, niveau metadata, q = stabilité de l'estimation entre deux moitiés ; C : aucune) : `clicsSemaines1a3Seuil` = 30 ; `echecSeuil` = 40
- **s4** (LearningEnhancedOntology, produit logical, niveau tbox, q = précision sur les exemples ; C : O^e uniquement) : `nMax` = 3 ; `couvertureMin` = 50 ; `echecSeuil` = 40
- **s5** (LearningEnhancedOntology, produit correspondence, niveau metadata, q = similarité cosinus (TF-IDF, n-grammes de caractères) ; C : signature de O^e) : `ngramme` = 3 ; `similariteMin` = 0.35
- **s6** (LearningAndReasoningSystem, produit logical, niveau abox, q = 1 - score de Brier (part réservée) ; C : disjonctions de O^e) : `arbres` = 100 ; `mtry` = 4 ; `profondeurMax` = 20 ; `noeudsMax` = 500 ; `tailleNoeud` = 5 ; `partReservee` = 0.2 ; `seuil` = 0.5

Graine maîtresse : 20261027 (graine d'une exécution : maîtresse + 1 000 × cycle + rang de la stratégie).

## Autres choix soumis à validation

- Alignement d'OULAD (`data/alignement-oulad.csv`) : dimension Module → `Module`, niveaux Programme et Domaine → `Programme` et `Domaine` de l'ontologie, associations → `releveDe` et `rattacheA`, table studentInfo → `Etudiant`.
- O^e : TBox de `spec/ontologie-cas-etude.ofn` (sans son ABox d'exemple), plus la déclaration de `PreditARisque`.
- Cycles : 2013B, 2013J, 2014B, 2014J ; mi-présentation : jour `module_presentation_length / 2` de chaque cours.
