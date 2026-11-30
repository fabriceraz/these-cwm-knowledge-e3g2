# Plan de la génération 2 : socle commun, puis E2, E3 et E4 rejouées

Décision de l'auteur du 05/11/2026 : option B, socle commun puis génération 2 réduite. Ce plan remplace `docs/E5-plan-experimentation.md`, dont il reprend les lots,
répartis sur H2, H3 et H4 au lieu d'une hypothèse H5. Durées estimées, non mesurées. Rien n'est lancé.

Sources : `docs/analyse-reajustements-E2-E4.md`, `docs/socle-commun-ontologie.md`.

## 1. Principes

- **Deux générations** : la génération 1 (E2, E3, E4, étiquettes `E*-final`) reste intacte et documente les défauts trouvés. La génération 2 valide le cadre corrigé.
  *Présentation à confirmer par l'auteur (décision 1).*
- **Spécification d'abord** : les chapitres corrigés font foi avant le code.
- **Options par lot**, désactivées par défaut ; sans elles, le code redonne les décisions d'E3.
- **Critères gelés avant chaque campagne**, commités seuls, avec priorité explicite des clauses de verdict.
- **Réglage sur 2013 seulement** ; graines de données neuves pour S2 (10 à 14) ; indicateurs principaux sur 2014. OULAD ayant servi au diagnostic, cette réserve reste à dire.
- Branche `g2` depuis `E4-final`. Écarts D5-n. Sorties dans `results/G2/`.
- **Lot V, utilité à validation différée** (décision de l'auteur du 05/11/2026) : lot à part, pour que son ablation soit lisible. Un gain sur Q4v n'est pas indépendant de ce signal ; il se lit avec cette ablation, Q3, Q6a et Q6b.

## 2. Déroulé

| Étape | Contenu | Sortie | Durée estimée |
|---|---|---|---|
| 0 | Branche, inventaire, non-régression de référence | `G2.0` | 0,5 j |
| 1 | Corrections des chapitres 5 et 6 (texte à valider) | spécification v2 | 2 j, plus ta relecture |
| 2 | Ontologie, μ, ABox, contraintes A2, E1 recontrôlée | ontologie gelée, empreinte | 3 j, plus ta relecture |
| 3 | Métamodèle : B1 à B8 en standard, candidats, révision, alarmes | `G2.1` | 1 j |
| 4 | Algorithme 1, stratégies, gouvernance, par lot | tests de propriétés | 4 j |
| 5 | Pilote sur 2013, seuils par famille, gel des critères | critères G2 | 1 j |
| 6 | **E2 génération 2** : C0, C1, C2, 10 graines, ablations | `E2G2` | 1 j de calcul |
| 7 | **E3 génération 2** : M1, M3, M4, A/A, ablations, S0, S2, S4, 5 graines (135 runs, ablation du lot V comprise) | `E3G2` | 1 à 2 j de calcul |
| 8 | **E4 génération 2** : rejeu, audit exhaustif, mutations, questions | `E4G2` | 1 j |
| 9 | Rapports, section de thèse, pack, étiquette `G2-final` | pack | 1 à 2 j |

Total : environ 3 semaines, hors relectures de l'auteur.

## 3. Ce qui reste à décider

| # | Décision | Recommandation |
|---|---|---|
| 1 | Présentation : deux générations ou remplacement | Deux générations |
| 2 | Identité : `Etudiant` = inscription, ou `Personne` séparée | **Décidé le 05/11/2026 : `Etudiant` = inscription, avec `Reprise` par μ** |
| 3 | Projet d'ontologie : validation axiome par axiome | Requise avant le gel |
| 4 | PostgreSQL pour K-temps | À installer si tu veux démontrer l'utilité opérationnelle de H2 ; sinon, K-temps reste sans levier |
| 5 | Lot N, modèle probabiliste | Après le socle, facultatif |
| 6 | Échéance de la thèse | À préciser |
| 7 | Espace disque | 14 Go libres : à surveiller |
