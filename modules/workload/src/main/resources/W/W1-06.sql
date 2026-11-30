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
