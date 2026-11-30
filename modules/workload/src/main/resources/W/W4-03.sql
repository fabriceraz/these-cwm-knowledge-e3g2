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
