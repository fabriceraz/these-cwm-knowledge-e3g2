-- W3-02 (W3) : Regroupement redondant programme → domaine
-- Mécanisme de la section 5.3 susceptible d'agir : optimisation sémantique : dépendance programme → domaine (α5, K3)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT m.programme, m.domaine, COUNT(*) AS inscriptions
FROM studentInfo si JOIN Module m ON m.code_module = si.code_module
WHERE si.code_presentation = '${P}'
GROUP BY m.programme, m.domaine
ORDER BY m.programme, m.domaine
