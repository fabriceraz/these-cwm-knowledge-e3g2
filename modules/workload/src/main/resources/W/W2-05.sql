-- W2-05 (W2) : Handicap déclaré et inscription précoce (plus de 30 jours avant le début)
-- Mécanisme de la section 5.3 susceptible d'agir : statistiques et corrélations (s3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, si.id_student
FROM studentInfo si
JOIN studentRegistration r ON r.code_module = si.code_module AND r.code_presentation = si.code_presentation
  AND r.id_student = si.id_student
WHERE si.code_presentation = '${P}' AND si.disability = 'Y' AND r.date_registration < -30
ORDER BY si.code_module, si.id_student
