-- W1-02 (W1) : Inscriptions par programme
-- Mécanisme de la section 5.3 susceptible d'agir : aucun (témoin), sauf structures nouvelles de la dimension
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.programme, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.programme
ORDER BY m.programme
