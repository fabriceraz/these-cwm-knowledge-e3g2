-- Wp-01 (W') : filtre conjoint de W2-02, joint aux clics, agrégé par module
-- Mécanisme susceptible d'agir : statistique conjointe sur studentInfo (s3), par l'estimation de la jointure (S12, D5-19)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant toute mesure (docs/G2-diagnostic-E2G2.md, S12).
SELECT si.code_module, COUNT(*) AS lignes, SUM(sv.sum_click) AS clics
FROM studentInfo si
JOIN studentVle sv ON sv.code_module = si.code_module AND sv.code_presentation = si.code_presentation
  AND sv.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND si.region = 'Scotland' AND si.imd_band = '0-10%'
  AND si.highest_education = 'Lower Than A Level'
GROUP BY si.code_module
ORDER BY si.code_module
