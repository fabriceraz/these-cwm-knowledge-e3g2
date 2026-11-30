-- W1-03 (W1) : Inscriptions par domaine et résultat final
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.domaine, si.final_result, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.domaine, si.final_result
ORDER BY m.domaine, si.final_result
