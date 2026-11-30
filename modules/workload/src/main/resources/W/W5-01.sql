-- W5-01 (W5) : Clics par type d'activité, par semaine et par module
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique (index proposés ou appliqués)
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sv.code_module, v.activity_type, sv."date" / 7 AS semaine, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN vle v ON v.id_site = sv.id_site
WHERE sv.code_presentation = '${P}'
GROUP BY sv.code_module, v.activity_type, sv."date" / 7
ORDER BY sv.code_module, v.activity_type, semaine
