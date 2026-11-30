-- W3-04 (W3) : Évaluations d'étudiants non inscrits au module
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : dépendance d'inclusion
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sa.id_assessment, sa.id_student
FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
WHERE a.code_presentation = '${P}'
  AND NOT EXISTS (SELECT 1 FROM studentInfo si WHERE si.code_module = a.code_module
                  AND si.code_presentation = a.code_presentation AND si.id_student = sa.id_student)
ORDER BY sa.id_assessment, sa.id_student
