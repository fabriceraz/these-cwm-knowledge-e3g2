-- W1-05 (W1) : Clics totaux par domaine
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.domaine, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN Module m ON m.code_module = sv.code_module
WHERE sv.code_presentation = '${P}'
GROUP BY m.domaine
ORDER BY m.domaine
