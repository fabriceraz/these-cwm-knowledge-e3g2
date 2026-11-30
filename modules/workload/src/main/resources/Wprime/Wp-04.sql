-- Wp-04 (W') : deux des colonnes corrélées, jointes aux désinscriptions, par module
-- Mécanisme susceptible d'agir : dépendances fonctionnelles de la statistique de s3, par l'estimation de la jointure (S12, D5-19)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant toute mesure (docs/G2-diagnostic-E2G2.md, S12).
SELECT si.code_module, COUNT(*) AS desinscrits
FROM studentInfo si
JOIN studentRegistration sr ON sr.code_module = si.code_module AND sr.code_presentation = si.code_presentation
  AND sr.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND si.imd_band = '0-10%' AND si.highest_education = 'Lower Than A Level'
  AND sr.date_unregistration IS NOT NULL
GROUP BY si.code_module
ORDER BY si.code_module
