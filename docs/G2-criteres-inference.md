# Critères du volet E2G2-I

> **Gelés le 07/11/2026**, après validation de l'auteur (décisions 1 à 4, recommandations retenues). Commités seuls, avant le pilote. Toute modification ultérieure est un écart D5-n,
> avec l'ancien et le nouveau texte. Protocole : `docs/G2-inference-protocole.md`.

> **Révisé par D5-20 (07/11/2026)** : corpus = référentiels C0, C2 et A/A d'E2G2v2 (S2, graines 10 à 14), ontologie v2, HermiT seul
> (KI-oracles retiré, D5-18), N fixé par un nouveau pilote sur 2013 d'E2G2v2. Ancien et nouveau texte dans `DEVIATIONS-G2.md`.

## 1. Éléments figés

| Élément | Valeur |
|---|---|
| Corpus | 15 référentiels C0, C2, A/A d'E2G2, empreintes vérifiées avant et après |
| États | Fin des cycles 9 à 16 |
| Charge | I-coh, I-cla, I-rea sur les 35 concepts nommés de `spec/ontologie-g2.ofn` |
| Répétitions | 1 échauffement + N, N = 10, ou 5 si le pilote de 2013 estime le volet à plus de 8 h |
| Chronométrage | HermiT seul ; Openllet pour les réponses, limité à 30 s |
| Tests | Wilcoxon signé sur les log r, apparié par (graine, cycle) ; Holm à α = 0,05 sur la famille {I-coh, I-cla, I-rea} |

## 2. Critères

| Critère | Mesure | Seuil |
|---|---|---|
| **KI-contrôle** (préalable) | Contrôles 1 à 4 du protocole | Au moins 90 % des états valides par condition ; sinon le volet est « non mesurable » |
| **KI-monotonie** (obligatoire) | Réponses perdues, C2 contre C0, sur les états valides cohérents | 0 ; toute réponse perdue est un défaut à expliquer |
| **KI-oracles** | Désaccords HermiT et Openllet sur les réponses | Rapporté, avec les interruptions |
| KI-gain | Réponses gagnées par concept, C2 contre C0 ; précision des réponses gagnées sur `EtudiantASuivre` et `PreditARisque` | Descriptif ; « non exercé » si aucune réponse gagnée |
| KI-coût | r par opération ; plancher A/A | Voir la décision 1 |

## 3. Décisions de l'auteur

Toutes retenues le 07/11/2026, selon la recommandation.

| # | Question | Recommandation |
|---|---|---|
| 1 | Statut de KI-coût | **Retenu : descriptif** : médiane de r, IC bootstrap à 95 %, plancher A/A, test de Holm rapporté sans seuil de verdict. Variante : non-infériorité, borne haute de l'IC de la moyenne géométrique de r sous 1,5 |
| 2 | Charge | Les 35 concepts nommés, fixés par l'ontologie. Variante : les seules cibles de `config/g2.json` |
| 3 | Conditions | C0, C2 et A/A. C1 est exclue, car O^act peut y être incohérente |
| 4 | Place dans la thèse | Hors verdict de H2, en complément de la section de validation d'E2G2 (écart D5-16) |
