-- W2-03 (W2) : Moins de 35 ans, déjà inscrits, au moins 120 crédits
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
WHERE si.code_presentation = '${P}' AND si.age_band = '0-35' AND si.num_of_prev_attempts > 0
  AND si.studied_credits >= 120
ORDER BY si.code_module, si.id_student
