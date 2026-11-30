-- W5-02 (W5) : Vingt ressources les plus consultées
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
SELECT sv.id_site, v.activity_type, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN vle v ON v.id_site = sv.id_site
WHERE sv.code_presentation = '${P}'
GROUP BY sv.id_site, v.activity_type
ORDER BY clics DESC, sv.id_site
LIMIT 20
