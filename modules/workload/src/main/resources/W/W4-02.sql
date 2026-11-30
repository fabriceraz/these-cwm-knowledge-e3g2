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
