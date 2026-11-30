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
