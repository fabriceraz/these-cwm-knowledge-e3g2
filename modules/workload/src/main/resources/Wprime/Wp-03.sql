-- Wp-03 (W') : effectifs par combinaison des trois colonnes corrélées
-- Mécanisme susceptible d'agir : nombre de valeurs distinctes conjoint (ndistinct) de la statistique de s3 (S12, D5-19)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant toute mesure (docs/G2-diagnostic-E2G2.md, S12).
SELECT si.region, si.imd_band, si.highest_education, COUNT(*) AS inscriptions
FROM studentInfo si
WHERE si.code_presentation = '${P}'
GROUP BY si.region, si.imd_band, si.highest_education
ORDER BY si.region, si.imd_band, si.highest_education
