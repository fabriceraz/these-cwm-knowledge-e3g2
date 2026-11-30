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
