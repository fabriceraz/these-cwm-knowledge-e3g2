# Charge de requêtes W (indicateurs I3 et I4)

La charge est **fixée avant exécution** : Claude Code écrit le SQL exact de chaque requête
dans `modules/workload/src/main/resources/W/*.sql`, l'auteur la valide, et le commit est
cité dans E2-criteres.md. Elle n'est plus modifiée ensuite.

Objectif : une charge réaliste d'entrepôt, qui contienne à la fois des requêtes que la
réinjection **peut** accélérer et des requêtes qu'elle ne touche pas (témoins). 20 à 30
requêtes, réparties ainsi :

| Famille | Nombre | Exemples | Mécanisme de la section 5.3 susceptible d'agir |
|---|---|---|---|
| W1 agrégats OLAP le long de la hiérarchie | 5–6 | nombre d'inscrits, moyenne des scores par module / programme / domaine et présentation | aucun (témoins), sauf structures nouvelles |
| W2 sélections multi-prédicats sur colonnes corrélées | 5–6 | inscriptions avec peu de clics les semaines 1–3 **et** score < 40 au premier TMA **et** région = … | statistiques et corrélations (s3) fournies à l'optimiseur |
| W3 requêtes rendues vides ou simplifiables par une contrainte | 3–4 | inscriptions à la fois Pass/Distinction et Withdrawn ; regroupement redondant module → programme | optimisation sémantique (prop. 5.6), si la contrainte est **appliquée** |
| W4 requêtes « étudiants à suivre » | 2–3 | définition du domaine (`ÉtudiantÀSuivre`) ; variante qui utilise un concept appris s'il existe (sélection de membres K6) | extension du vocabulaire ; sert à I4b |
| W5 jointures lourdes sur `studentVle` | 3–4 | clics par type d'activité et par semaine, par module | conception physique (index proposés ou appliqués) |

Règles :
- Les réponses de chaque requête sont enregistrées (empreinte SHA-256 du résultat trié)
  pour I4a ; une requête dont la réponse change en C2 sans réinjection sémantique de
  support est un défaut.
- Mesure : `SET OPTIMIZE_REUSE_RESULTS FALSE` (D-44), 1 échauffement + N exécutions,
  médiane, Q1, Q3 ; même ordre d'exécution dans toutes les conditions ; base compactée
  et statistiques recalculées (`ANALYZE`) au même moment du cycle dans toutes les
  conditions, pour ne pas confondre l'effet de la réinjection et celui d'`ANALYZE`.
- Si l'auteur préfère PostgreSQL à H2 pour les mesures de temps (optimiseur plus
  représentatif), le décider au prompt 0 ; les verdicts logiques restent sur H2.
