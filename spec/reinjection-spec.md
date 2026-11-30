# Spécification exécutable du chapitre 5 (résumé pour l'implémentation)

Ce résumé ne remplace pas `spec/chapitre5-complet.pdf`, qui fait foi en cas de
divergence. Il regroupe ce qu'il faut implémenter et tester. Les numéros sont ceux de
la version compilée ; les étiquettes LaTeX sont entre crochets.

## 1. Effets d'une modification (déf. 5.1 [def-reinjection])

Pour un référentiel R = (MD, O, μ, τ) et un état D :
- Cn(O) : conséquences de l'ontologie (ce que l'entrepôt *sait*) ;
- Acc(MD) : états satisfaisant toutes les contraintes du référentiel (ce qu'il *accepte*) ;
- Rép_W(R, D) : réponses de la charge W enregistrée (ce qu'il *répond*).

Une modification R → R' est une **réinjection sémantique** si Cn, Acc ou Rép_W (sur un
état de Acc(MD) ∩ Acc(MD')) change ; **opérationnelle** si seul le calcul change (plans,
ordonnancement, paramètres) ; un **enrichissement** sinon.

## 2. Objets et ontologie active

- Objet acquis k = ⟨c, π, m, ℓ, σ⟩ (déf. 5.2 [def-objetK]) : contenu (ensemble
  d'axiomes/assertions/correspondances, ou descripteur statistique), provenance
  π = (s, t0, d), mesures m, niveau d'entrée ℓ ∈ {tbox, abox, metadata, structure,
  query, administration}, statut σ ∈ {tentative, confirmed, rejected}.
- Ontologie active (déf. 5.3 [def-ontologie-active]) :
  O^act_t = O^e ∪ ⋃{ c(k) | σ(k) = confirmed }. Seule O^act sert au raisonnement, à
  l'ABox induite et à la propagation. Un objet `tentative` ou `rejected` est **inerte**.
- O^e = connaissance de l'**expert**. Les axiomes tirés du schéma par T_MD→K forment des
  unités explicites distinctes, versées dans O^e seulement après les tests (V1e) et (V2).

## 3. Tests (déf. 5.4 [def-validation])

« O' compatible avec c » ⇔ O' ∪ c cohérente **et** tout concept nommé satisfiable dans
O' le reste dans O' ∪ c.
- (V1e) O^e compatible avec c ;
- (V1) O^act compatible avec c ;
- (V2) si O^act ∪ A_{D_t} cohérente, alors O^act ∪ c ∪ A_{D_t} cohérente
  (A_D : ABox induite avec fonctions d'identité, éq. 4.1 corrigée par D-37) ;
- (V3) nouveauté : O^act ⊭ c.
Échec de (V1e), (V1) ou (V2) ⇒ calcul et enregistrement d'une **justification**.
Famille statistique : (V1e), (V1), (V2) vrais par définition.

**Réobservation** : k' réobserve k si O^act ⊨ c(k) ↔ c(k') (statistiques : même grandeur,
écart < tolérance), **et** si la réobservation est *indépendante* (section 5.5.3, 5.6.3) :
- la stratégie de k' n'avait pas k dans sa connaissance de fond C ;
- k n'est pas équivalent à une contrainte appliquée au chargement des données
  d'apprentissage de k' (clé, hiérarchie stricte, contrôle ETL).
n_t(k) = nombre de cycles consécutifs, jusqu'à t, de production ou de réobservation
indépendante (calculé depuis les décisions tracées).

## 4. Politique (déf. 5.5 [def-politique]) — θ = (θ_rej, θ_acc, r, w, ρ)

Pour un candidat non redondant (V3) :
- **rejected** si non (V1e), ou non (V2), ou q(k) < θ_rej ;
- **confirmed** si (V1), (V2), q(k) ≥ θ_acc et n_t(k) ≥ r ;
- **tentative** sinon (en particulier : (V1e) vrai mais (V1) faux = conflit avec une
  connaissance acquise ⇒ quarantaine, objets en conflit signalés).
- ρ : concepts pour lesquels K5 (et K4, tant que sa correction n'est pas établie) est
  autorisée.
- θ ⪯ θ' (plus strict) ⇔ θ_rej ≤ θ'_rej, θ_acc ≤ θ'_acc, r ≤ r', w' ≤ w, ρ' ⊆ ρ.

## 5. Opérations (déf. 5.6 [def-operations])

- Descendance Desc_τ(k) : plus petit ensemble contenant les axiomes de k et clos par
  « si une trace a un élément de Desc dans `in`, ses `out` sont dans Desc ».
- Traces **complètes** : toute propriété *modifiée* (ex. K5 sur `isNullable`) enregistre
  sa valeur antérieure.
- **Confirmer(k)** : σ := confirmed ; c ajouté à O^act ; T_K→MD (K1–K6, K4/K5 seulement
  pour ρ) en commençant par ℓ(k) ; trace de type `revision` avec `in` ∋ k.
- **Retirer(k, σ')**, σ' ∈ {tentative, rejected} : supprime Desc_τ(k) hors axiomes de k,
  restaure les valeurs antérieures, σ := σ'.
- **Remplacer(k, k')** : Retirer(k, tentative) puis Confirmer(k'), une seule trace,
  seulement si k' satisfait les conditions après le retrait.
- Aucune opération ne modifie O^e ni ne supprime un objet.

## 6. Algorithme 1 [alg-reinjection] — un cycle

1. Réévaluation : pour chaque objet confirmed : si proportion de lignes refusées
   (attribut `violations` de la correspondance `contraint`) sur w cycles > 1 − θ_acc →
   Retirer(k, rejected) ; sinon si non réobservé depuis w cycles ou contredit par un
   candidat réobservé → Retirer(k, tentative). Pour chaque tentative : expiration
   (w cycles sans réobservation) ou non (V1e) ou non (V2) → rejected.
2. Candidats triés par qualité puis stabilité décroissantes (égalités : ordre fixe des
   identifiants), **traités un par un** contre l'O^act courante : réobservation/redondance
   → enregistrée ; sinon P_θ, enregistrement, Confirmer si confirmed.
3. Promotions des tentative qui satisfont (V1), (V2), q ≥ θ_acc, n ≥ r.
4. Tout est tracé (ReinjectionDecision, ReinjectionAction, TransformationTrace).

## 7. Propriétés à tester (section 5.2.6, 5.3)

- prop. 5.1 [prop-monotonie] monotonie de P_θ ;
- prop. 5.2 [prop-preservation] O^act et O^act ∪ A_{D_t} restent cohérentes, aucun concept
  devenu insatisfiable ;
- exemple 5.1 [ex-5-lot] la confirmation par lot peut violer la prop. 5.2 ;
- prop. 5.3 [prop-operations] O^e inchangée ; R_{t+1} bien formé ;
- cor. 5.4 [cor-propagation] structure K1–K3 : accepté ⇔ cohérent ; K5 : ⇒ ; K6 : aucun refus ;
- prop. 5.5 [prop-reversibilite] Confirmer puis Retirer restitue MD, O, μ ;
- prop. 5.6 [prop-reecriture] une réécriture valide sous α est correcte si α est appliqué
  par K1–K3 ; pas en général sinon ;
- déf. 5.7 [def-action] toute action opérationnelle enregistre son support ; retrait du
  support ⇒ retrait de l'action ;
- cor. 5.7 [cor-learning] conservativité du CWM étendu par Learning + Reinjection.

## 8. Niveaux d'action et mode (tableau 5.5 [tab-niveaux])

Appliqué automatiquement : K1–K3, K6 ; K4/K5 pour ρ ; statistiques pour l'évaluation des
requêtes ; réécritures couvertes par la prop. 5.6 ; ordonnancement respectant précédences
et fraîcheur déclarée ; index/vues maintenues. **Proposé** (ChangeRequest) : réorganisation
du schéma (nouveau niveau, hiérarchie non stricte), reformulation de requêtes qui change
leurs réponses, tout ce dont la correction n'est pas établie. Nomenclature métier :
enrichissement.

## 9. Métamodèle (figure 5.2 [fig-learning])

Learning (couche Analysis) : MLModel {abstract} (reasoningType, produces[1..*],
entryLevel[0..1], qualityMeasure, miningModel → DataMining::MiningModel [0..1], ontology
[0..1], background → KnowledgeUnit [0..*], trainingData → ModelElement [0..*]) ;
LearningEnhancedOntology (ontologyType, conceptualMapping, target [1]) ;
SemanticDataMining (dataRepresentation, embeddingMethod [0..1], semanticConstraints →
Axiom [0..*]) ; LearningAndReasoningSystem (modelArchitecture, reasoningMechanism,
dynamicKnowledgeBase) ; StatisticalDescriptor (kind, estimate, sampleSize, describes →
ModelElement [1..*], unit → AcquiredKnowledge [1]).
Reinjection (couche Management) : ReinjectionDecision (cycle, status, reason,
entryLevel, quality, stability, knowledge [1], justification → Axiom [0..*]) ;
ReinjectionAction (kind, level, mode, target [1..*], support → AcquiredKnowledge [1..*],
changeRequest → WarehouseOperation::ChangeRequest [0..1]).
Énumérations : voir la figure. Toutes les classes spécialisent AnnotatedElement ;
références unidirectionnelles ; **aucune opération**. Modification de la couche
Knowledge : `KnowledgeUnit.content` [1..*] → [0..*].
