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
