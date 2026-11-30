-- W1-01 (W1) : Inscriptions par module
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT si.code_module, COUNT(*) AS inscriptions
FROM studentInfo si
WHERE si.code_presentation = '${P}'
GROUP BY si.code_module
ORDER BY si.code_module
