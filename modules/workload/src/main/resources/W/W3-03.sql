-- W3-03 (W3) : Scores hors de l'intervalle [0, 100]
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : co-domaine (K1)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sa.id_assessment, sa.id_student
FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
WHERE a.code_presentation = '${P}' AND (sa.score < 0 OR sa.score > 100)
ORDER BY sa.id_assessment, sa.id_student
