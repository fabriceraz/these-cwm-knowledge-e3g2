-- W3-01 (W3) : Inscriptions à la fois diplômées et en abandon
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : disjonction Diplômé / EnAbandon (K2), clé
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT a.code_module, a.id_student
FROM studentInfo a
JOIN studentInfo b ON b.code_module = a.code_module AND b.code_presentation = a.code_presentation
  AND b.id_student = a.id_student
WHERE a.code_presentation = '${P}' AND a.final_result IN ('Pass', 'Distinction') AND b.final_result = 'Withdrawn'
ORDER BY a.code_module, a.id_student
