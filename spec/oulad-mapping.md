# OULAD pour E2 : cycles, concepts, vérité terrain

OULAD (Kuzilek et al., 2017) est déjà chargé dans la base H2 d'E1 (schéma
`modules/ic-check/src/main/resources/sql/oulad-schema.sql`, écart D-25), avec la
dimension Module → Programme → Domaine construite pour l'expérience (D-9, D-10).
**Réutiliser cette base et ce schéma** ; toute modification est un écart D2-n.

## Cycles

Par défaut, un cycle = une présentation, dans l'ordre chronologique :
`2013B` → `2013J` → `2014B` → `2014J` (4 cycles). Tous les modules ne sont pas présents à
toutes les présentations : le rapport donne, par cycle, les modules et les effectifs.

Option à décider par l'auteur (prompt 0) : découper chaque présentation à mi-parcours
(jour `module_presentation_length / 2`) pour obtenir 8 cycles, ce qui laisse plus de
place au seuil de stabilité r et à la fenêtre w. La vérité terrain reste alors celle de
la présentation.

Au cycle t, l'apprentissage ne voit que les données des cycles ≤ t ; la réinjection est
évaluée sur les données du cycle t + 1 (chargement, requêtes, vérité terrain).

## Correspondance concepts ↔ données (ontologie de travail d'E1, à compléter)

| Concept / rôle | Lecture dans OULAD (identité : D-37) |
|---|---|
| `Étudiant` | inscription (code_module, code_presentation, id_student) de `studentInfo` |
| `Diplômé` | `final_result` ∈ {Pass, Distinction} |
| `EnAbandon` | `final_result` = Withdrawn |
| `Activité`, `aActivité` | lignes de `studentVle` (sum_click > 0) de l'inscription |
| `ÉtudiantActif` | défini par l'ontologie (ex. 2.1) : au moins une activité dans la fenêtre du cycle |
| `Évaluation`, `aPassé` | `studentAssessment` × `assessments` |
| `ÉvaluationÉchouée` | score < 40 (seuil de réussite d'OULAD) ; **échelle 0–100, comme en E1** |
| `ÉtudiantÀSuivre` | concept du **domaine** (TBox de l'ex. 2.1), jamais cible directe d'assertion de prédiction |
| `PréditÀRisque` | concept **réservé aux prédictions** de s6 (section 5.3.2) — à déclarer dans l'ontologie de travail |
| `Module`, `relèveDe`, `Programme`, `rattachéÀ`, `Domaine`, `STEM`, `SciencesSociales` | dimension Module (D-9, D-10) ; β1–β3 de la section 4.6 |

Aucun concept appris (par ex. `ÉtudiantEnDifficulté`) n'est déclaré d'avance : il doit
être produit par une stratégie.

## Vérité terrain pour l'indicateur I4b

« Étudiant effectivement à suivre » au cycle t + 1 := `final_result` ∈ {Fail, Withdrawn}
pour l'inscription. La requête « étudiants à suivre » de la charge W est évaluée au
**milieu** de la présentation t + 1 (données d'activité et d'évaluation tronquées au jour
`module_presentation_length / 2`), pour que la prédiction ait un sens ; la vérité terrain
est le résultat final. Le jour de troncature est fixé dans E2-criteres.md.

Remarque : l'écart d'échelle entre la contrainte du chapitre 4 (note entre 0 et 20) et
OULAD (score entre 0 et 100) est connu ; E2 garde l'échelle d'OULAD, comme E1.
