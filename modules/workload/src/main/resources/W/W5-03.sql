-- W5-03 (W5) : Clics avant la première évaluation, par inscription
-- Mécanisme de la section 5.3 susceptible d'agir : conception physique
-- Paramètres : ${P} présentation du cycle évalué. Charge fixée avant exécution (spec/charge-W.md).
WITH premiere AS (
  SELECT code_module, MIN("date") AS d
  FROM assessments
  WHERE code_presentation = '${P}' AND "date" IS NOT NULL
  GROUP BY code_module)
SELECT sv.code_module, sv.id_student, SUM(sv.sum_click) AS clics
FROM studentVle sv JOIN premiere p ON p.code_module = sv.code_module
WHERE sv.code_presentation = '${P}' AND sv."date" < p.d
GROUP BY sv.code_module, sv.id_student
ORDER BY sv.code_module, sv.id_student
