-- Wp-02 (W') : filtre conjoint de W2-02, joint aux évaluations, score moyen par type d'évaluation
-- Mécanisme susceptible d'agir : statistique conjointe sur studentInfo (s3), par l'ordre de deux jointures (S12, D5-19)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant toute mesure (docs/G2-diagnostic-E2G2.md, S12).
SELECT a.assessment_type, COUNT(*) AS remises, AVG(sa.score) AS moyenne
FROM studentInfo si
JOIN assessments a ON a.code_module = si.code_module AND a.code_presentation = si.code_presentation
JOIN studentAssessment sa ON sa.id_assessment = a.id_assessment AND sa.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND si.region = 'Scotland' AND si.imd_band = '0-10%'
  AND si.highest_education = 'Lower Than A Level'
GROUP BY a.assessment_type
ORDER BY a.assessment_type
