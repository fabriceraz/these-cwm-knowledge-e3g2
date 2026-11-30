-- W2-02 (W2) : Région, indice de défavorisation et niveau d'études conjoints
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
WHERE si.code_presentation = '${P}' AND si.region = 'Scotland' AND si.imd_band = '0-10%'
  AND si.highest_education = 'Lower Than A Level'
ORDER BY si.code_module, si.id_student
