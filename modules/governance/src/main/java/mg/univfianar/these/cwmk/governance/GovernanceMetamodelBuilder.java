package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodelBuilder;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;

import java.util.List;
import java.util.Objects;

/**
 * Construit les paquetages Learning et Reinjection d'E3 : ceux du chapitre 5 ({@link LearningMetamodelBuilder}, avec le
 * littéral {@code assertion} de {@code KnowledgeFamily}, D3-2), complétés par les onze métaclasses de la figure 6.3 et
 * la propriété {@code policy} de {@code ReinjectionDecision} (section 6.3, corollaire 6.6).
 *
 * <p>Règles de construction, qui réalisent les hypothèses du corollaire 6.6 comme celles du chapitre 5 :
 * <ul>
 *   <li>toute métaclasse nouvelle spécialise {@code CoreExtension::AnnotatedElement} et ne porte aucune opération ;</li>
 *   <li>les références vers le CWM ({@code ChangeRequest}), Learning ({@code MLModel}) et la couche Knowledge
 *       ({@code Class}, {@code Axiom}, {@code AcquiredKnowledge}) sont unidirectionnelles, possédées par les métaclasses
 *       nouvelles ;</li>
 *   <li>attributs typés par les types de données de {@code Core} ; multiplicité de la figure, [1..1] à défaut.</li>
 * </ul>
 * Contenance : la section 6.3.6 dit qu'une décision de gouvernance « contient » les évaluations, les estimations, les
 * indicateurs et les signaux du cycle ; ces cinq références sont des compositions. Les autres références de la figure
 * (configurations, politiques, critères, stratégies) désignent des enregistrements partagés entre cycles : elles ne le
 * sont pas (un critère ou une politique sert à plusieurs configurations, section 6.3.1).
 *
 * <p>Option d'E4 ({@code auditTraces}, désactivée par défaut, comme D3-2) : ajouts B1 à B8 de docs/E4-criteres.md, liste
 * close, dans les fichiers models/audit. Ils n'entrent dans aucune décision et suivent les mêmes règles de construction.
 *
 * <p>Option de la génération 2 ({@code g2Traces}, désactivée par défaut) : MM-1 à MM-10 de spec/corrections-g2.md, dans les
 * fichiers models/g2. B1 à B6 y deviennent obligatoires ; un référentiel d'E3 ou d'E4 n'y est donc plus conforme.
 */
public final class GovernanceMetamodelBuilder {

    /** Les onze métaclasses de la figure 6.3, dans l'ordre de la section 6.3. */
    public static final List<String> GOVERNANCE_METACLASSES = List.of("LearningStrategy", "ReinjectionPolicy",
            "LearningConfiguration", "GovernancePolicy", "EvaluationCriterion", "GovernanceDecision", "StrategyEvaluation",
            "StrategyScore", "Indicator", "RevisionSignal", "ArbitrationSignal");

    public static final List<String> GOVERNANCE_ENUMERATIONS = List.of("CriterionKind", "IndicatorScope", "IndicatorKind");

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private final EPackage cwm;
    private final List<EPackage> knowledge;
    private final boolean auditTraces;
    private final boolean g2Traces;

    public GovernanceMetamodelBuilder(EPackage cwm, List<EPackage> knowledge) {
        this(cwm, knowledge, false);
    }

    public GovernanceMetamodelBuilder(EPackage cwm, List<EPackage> knowledge, boolean auditTraces) {
        this(cwm, knowledge, auditTraces, false);
    }

    public GovernanceMetamodelBuilder(EPackage cwm, List<EPackage> knowledge, boolean auditTraces, boolean g2Traces) {
        this.cwm = Objects.requireNonNull(cwm, "cwm must not be null");
        this.knowledge = List.copyOf(knowledge);
        this.auditTraces = auditTraces || g2Traces;
        this.g2Traces = g2Traces;
    }

    /** Learning et Reinjection d'E3, dans l'ordre de {@link LearningMetamodelBuilder#PACKAGE_NAMES}. */
    public List<EPackage> build() {
        List<EPackage> packages = new LearningMetamodelBuilder(cwm, knowledge, true).build();
        EPackage learning = packages.get(0);
        EPackage reinjection = packages.get(1);

        EDataType tString = (EDataType) cwmClassifier("Core::String");
        EDataType tBoolean = (EDataType) cwmClassifier("Core::Boolean");
        EDataType tInteger = (EDataType) cwmClassifier("Core::Integer");
        EDataType tFloat = (EDataType) cwmClassifier("Core::Float");
        // Consigne (1) de la section 6.3 : noms vérifiés dans la conversion Ecore (results/E3/inventaire-cwm-ch6.md).
        EClass changeRequest = (EClass) cwmClassifier("WarehouseOperation::ChangeRequest");
        EClass annotatedElement = (EClass) knowledgeClassifier("CoreExtension", "AnnotatedElement");
        EClass ontologyClass = (EClass) knowledgeClassifier("Ontology", "Class");
        EClass axiom = (EClass) knowledgeClassifier("DL", "Axiom");
        EClass acquiredKnowledge = (EClass) knowledgeClassifier("AcquiredExplicit", "AcquiredKnowledge");
        EClass mlModel = (EClass) learning.getEClassifier("MLModel");
        EEnum knowledgeFamily = (EEnum) learning.getEClassifier("KnowledgeFamily");
        EClass decision = (EClass) reinjection.getEClassifier("ReinjectionDecision");

        // ---------------------------------------------------------------- énumérations (figure 6.3)
        EEnum criterionKind = enumeration(reinjection, "CriterionKind", "coherence", "coverage", "stability", "cost");
        EEnum indicatorScope = enumeration(reinjection, "IndicatorScope", "domain", "policy");
        EEnum indicatorKind = enumeration(reinjection, "IndicatorKind", "proportion", "novelty", "drift",
                "confirmationRate", "quarantineSize", "expirationRate", "demotionRate", "invalidationRate", "refusedRows",
                "reasoningTime", "operationalGain", "repositorySize");

        // ---------------------------------------------------------------- métaclasses (sections 6.3.2 à 6.3.6, 6.5.1)
        EClass strategy = cls(reinjection, "LearningStrategy", annotatedElement);
        EClass policy = cls(reinjection, "ReinjectionPolicy", annotatedElement);
        EClass configuration = cls(reinjection, "LearningConfiguration", annotatedElement);
        EClass governance = cls(reinjection, "GovernancePolicy", annotatedElement);
        EClass criterion = cls(reinjection, "EvaluationCriterion", annotatedElement);
        EClass governanceDecision = cls(reinjection, "GovernanceDecision", annotatedElement);
        EClass evaluation = cls(reinjection, "StrategyEvaluation", annotatedElement);
        EClass score = cls(reinjection, "StrategyScore", annotatedElement);
        EClass indicator = cls(reinjection, "Indicator", annotatedElement);
        EClass revision = cls(reinjection, "RevisionSignal", annotatedElement);
        EClass arbitration = cls(reinjection, "ArbitrationSignal", annotatedElement);

        ref(strategy, "model", mlModel, 1, 1, false);
        attr(strategy, "aprioriCost", tFloat, 1, 1);

        // D3-11 : figure 6.3 [0..1]. Un attribut EMF mono-valué de type énuméré n'est jamais vide (il vaut son premier
        // littéral quand il n'est pas affecté) : la politique par défaut serait de famille logical. Réalisé en [0..*],
        // la borne supérieure 1 étant rétablie par l'invariant bornes corrigé.
        attr(policy, "family", knowledgeFamily, 0, -1);
        attr(policy, "rejectThreshold", tFloat, 1, 1);
        attr(policy, "acceptThreshold", tFloat, 1, 1);
        attr(policy, "stabilityThreshold", tInteger, 1, 1);
        attr(policy, "window", tInteger, 1, 1);
        ref(policy, "reinforced", ontologyClass, 0, -1, false);

        // Propriété ajoutée à une métaclasse du chapitre 5 (section 6.3.3).
        ref(decision, "policy", policy, 0, 1, false);

        attr(configuration, "cycle", tInteger, 1, 1);
        ref(configuration, "strategies", strategy, 1, -1, false);
        ref(configuration, "policies", policy, 1, -1, false);
        ref(configuration, "governance", governance, 1, 1, false);

        for (String name : List.of("discount", "driftDiscount", "exploration", "admissibilityThreshold",
                "relevanceThreshold", "driftWeight", "budget", "phTolerance", "phThreshold")) {
            attr(governance, name, tFloat, 1, 1);
        }
        attr(governance, "driftDuration", tInteger, 1, 1);
        attr(governance, "hysteresis", tInteger, 1, 1);
        for (String name : List.of("tightenRate", "relaxRate", "expiryRate")) {
            attr(governance, name, tFloat, 1, 1);
        }
        ref(governance, "policyChain", policy, 1, -1, false).setOrdered(true);
        ref(governance, "criteria", criterion, 4, 4, false);
        ref(governance, "targets", ontologyClass, 1, -1, false);
        ref(governance, "referenceClasses", ontologyClass, 0, -1, false);

        attr(criterion, "kind", criterionKind, 1, 1);
        attr(criterion, "weight", tFloat, 1, 1);
        attr(criterion, "definition", tString, 1, 1);

        attr(governanceDecision, "cycle", tInteger, 1, 1);
        ref(governanceDecision, "observed", configuration, 1, 1, false);
        ref(governanceDecision, "chosen", configuration, 1, 1, false);
        ref(governanceDecision, "evaluations", evaluation, 0, -1, true);
        ref(governanceDecision, "scores", score, 1, -1, true);
        ref(governanceDecision, "indicators", indicator, 0, -1, true);
        ref(governanceDecision, "signals", revision, 0, -1, true);
        ref(governanceDecision, "arbitrations", arbitration, 0, -1, true);
        attr(governanceDecision, "discountUsed", tFloat, 1, 1);
        attr(governanceDecision, "rules", tString, 0, -1);

        ref(evaluation, "strategy", strategy, 1, 1, false);
        attr(evaluation, "cycle", tInteger, 1, 1);
        for (String name : List.of("candidates", "conflicts", "retained")) {
            attr(evaluation, name, tInteger, 1, 1);
        }
        for (String name : List.of("coherence", "coverage", "cost", "utility")) {
            attr(evaluation, name, tFloat, 1, 1);
        }
        attr(evaluation, "stability", tFloat, 0, 1);
        ref(evaluation, "evidence", decision, 0, -1, false);

        ref(score, "strategy", strategy, 1, 1, false);
        attr(score, "estimatedUtility", tFloat, 0, 1);
        attr(score, "weight", tFloat, 1, 1);
        attr(score, "bonus", tFloat, 0, 1);
        attr(score, "index", tFloat, 0, 1);
        attr(score, "admissible", tBoolean, 1, 1);
        attr(score, "selected", tBoolean, 1, 1);

        attr(indicator, "kind", indicatorKind, 1, 1);
        attr(indicator, "scope", indicatorScope, 1, 1);
        attr(indicator, "value", tFloat, 1, 1);
        ref(indicator, "concept", ontologyClass, 0, 1, false);

        ref(revision, "axiom", axiom, 1, 1, false);
        ref(revision, "strategies", strategy, 2, -1, false);
        ref(revision, "evidence", decision, 1, -1, false);
        ref(revision, "request", changeRequest, 1, 1, false);

        ref(arbitration, "confirmed", acquiredKnowledge, 1, 1, false);
        ref(arbitration, "challenger", acquiredKnowledge, 1, 1, false);
        ref(arbitration, "strategies", strategy, 1, 2, false);
        attr(arbitration, "openedAt", tInteger, 1, 1);
        ref(arbitration, "request", changeRequest, 1, 1, false);

        if (auditTraces) {
            // Propriétés [0..1], comme policy (section 6.3.3) : un modèle d'E3 reste conforme (section 6.3.7).
            // MM-1 : obligatoires sous la génération 2.
            int required = g2Traces ? 1 : 0;
            // B1, B2 (compléments 1 et 2 de D3-25).
            for (String name : List.of("sensorPeriod", "horizon", "signalWindow")) {
                attr(governance, name, tInteger, required, 1);
            }
            attr(governance, "controllerMode", tString, required, 1);
            for (String name : List.of("fixedPosition", "deltaHold", "targetedForgetting", "observingCounters")) {
                attr(governance, name, tBoolean, required, 1);
            }
            attr(evaluation, "observedCost", tFloat, required, 1); // B3 (complément 3, D4-5)
            attr(score, "estimatedCost", tFloat, required, 1);     // B4 (D4-5)
            attr(score, "discount", tFloat, required, 1);          // B5 (complément 4)
            attr(strategy, "base", tString, required, 1);          // B6 (D4-6)
            // B7 (D4-2) : verdicts des tests passés par l'objet à ce cycle ; vides si aucun test n'a eu lieu.
            for (String name : List.of("testV1e", "testV1", "testV2", "testV3")) {
                attr(decision, name, tBoolean, 0, 1);
            }
            // B8 (E4.8) : explication du modèle d'un cycle, et attributions des prédictions confirmées.
            EClass explanation = cls(learning, "ModelExplanation", annotatedElement);
            EClass attribution = cls(learning, "FeatureAttribution", annotatedElement);
            ref(explanation, "model", mlModel, 1, 1, false);
            ref(explanation, "knowledge", acquiredKnowledge, 1, 1, false);
            attr(explanation, "cycle", tInteger, 1, 1);
            attr(explanation, "features", tString, 1, -1).setUnique(false);
            attr(explanation, "importance", tFloat, 1, -1).setUnique(false);
            attr(explanation, "baseValue", tFloat, 1, 1);
            ref(explanation, "attributions", attribution, 0, -1, true);
            attr(attribution, "individual", tString, 1, 1);
            attr(attribution, "score", tFloat, 1, 1);
            attr(attribution, "topFeatures", tInteger, 1, -1).setUnique(false);
            attr(attribution, "topValues", tFloat, 1, -1).setUnique(false);
            attr(attribution, "topContributions", tFloat, 1, -1).setUnique(false);
            attr(attribution, "otherContribution", tFloat, 1, 1);
        }
        if (g2Traces) {
            // MM-2 : C5-9 et nombre de candidats qui ont réobservé l'objet au cycle.
            attr(decision, "testV2e", tBoolean, 0, 1);
            attr(decision, "candidateCount", tInteger, 1, 1);
            // MM-3, MM-5 : littéraux ajoutés à la fin, les valeurs existantes ne changent pas.
            literal((EEnum) reinjection.getEClassifier("DecisionReason"), "reopened");
            // D5-19 : motif d'un objet confirmé qui cède à l'arbitrage (C5-12), ajouté à la fin.
            literal((EEnum) reinjection.getEClassifier("DecisionReason"), "superseded");
            // D5-19 (S15) : statut, motif et niveau toujours écrits dans le XMI, même égaux à leur valeur par défaut.
            for (String name : List.of("status", "reason", "entryLevel")) {
                ((EAttribute) decision.getEStructuralFeature(name)).setUnsettable(true);
            }
            literal(indicatorKind, "maintenanceCost");
            // MM-4 : règle et positions structurées (D4-7) ; les alarmes sont des Indicator de type drift.
            EEnum adjustmentRule = enumeration(reinjection, "AdjustmentRule", "tighten", "relax", "hold");
            attr(governanceDecision, "rule", adjustmentRule, 1, 1);
            attr(governanceDecision, "positionBefore", tInteger, 1, 1);
            attr(governanceDecision, "positionAfter", tInteger, 1, 1);
            // MM-6 : fond de l'exécution (C5-7).
            ref(evaluation, "background", acquiredKnowledge, 0, -1, false);
            // MM-7 : cycle d'une révision (D4-18) ; requestDate du CWM reste vide, le CWM n'est pas modifié.
            EClass ontologyRevision = cls(reinjection, "OntologyRevision", annotatedElement);
            attr(ontologyRevision, "cycle", tInteger, 1, 1);
            ref(ontologyRevision, "request", changeRequest, 1, 1, false);
            ref(ontologyRevision, "added", axiom, 0, -1, false);
            ref(ontologyRevision, "removed", axiom, 0, -1, false);
            // MM-8 : correspondances variables-concepts (X1) ; concept vide pour une variable hors ontologie.
            EClass featureMapping = cls(learning, "FeatureMapping", annotatedElement);
            attr(featureMapping, "feature", tString, 1, 1);
            ref(featureMapping, "concept", ontologyClass, 0, 1, false);
            ref(mlModel, "featureMappings", featureMapping, 0, -1, true);
            // MM-9 : validation différée (C6-7).
            attr(evaluation, "validityEvaluated", tInteger, 0, 1);
            attr(evaluation, "validityValid", tInteger, 0, 1);
            attr(evaluation, "deferredValidity", tFloat, 0, 1);
            attr(score, "validityWeight", tFloat, 1, 1);
            attr(score, "validityTotal", tFloat, 1, 1);
            attr(governance, "validityDelay", tInteger, 1, 1);
            attr(governance, "validityShare", tFloat, 1, 1);
            // MM-10 : q_min par famille (C6-5), coefficients du proxy de coût (C6-1).
            attr(policy, "relevanceThreshold", tFloat, 0, 1);
            for (String name : List.of("costLearning", "costTest", "costJustification")) {
                attr(governance, name, tFloat, 1, 1);
            }
            // D5-22 (S2 du diagnostic d'E4) : ce qui fonde les décisions des lots A, D et M, pour un rejeu à partir du seul référentiel.
            // Lot A (C5-12) : vainqueur de l'arbitrage, sur la décision `superseded` de l'objet qui cède.
            ref(decision, "supersededBy", acquiredKnowledge, 0, 1, false);
            // Lot M (C5-14) : assertions retirées par la réparation, et nombre d'itérations de la réparation.
            ref(decision, "repairedAssertions", axiom, 0, -1, false);
            attr(decision, "repairCount", tInteger, 0, 1);
            // Lot D (C5-13) : validité de chaque règle évaluée au cycle, et seuil de validité de la politique.
            EClass ruleValidity = cls(reinjection, "RuleValidityEvaluation", annotatedElement);
            attr(ruleValidity, "cycle", tInteger, 1, 1);
            ref(ruleValidity, "knowledge", acquiredKnowledge, 1, 1, false);
            attr(ruleValidity, "confirmedSince", tInteger, 1, 1);
            attr(ruleValidity, "coveredCount", tInteger, 1, 1);
            attr(ruleValidity, "validity", tFloat, 1, 1);
            attr(governance, "validityThreshold", tFloat, 0, 1);
            // D5-32 (MM-11, L12 d'E4G2) : lots actifs du run, dans la politique de gouvernance (écrite aussi sous M0 et M1).
            EEnum g2Lot = enumeration(reinjection, "G2Lot", "C", "O", "Q", "B", "G", "V", "R", "A", "D", "M");
            attr(governance, "lots", g2Lot, 0, -1);
            // D5-32 (MM-12, L13 d'E4G2) : exécution d'une stratégie à un cycle, sous toutes les méthodes : modèle et fond (C5-7).
            EClass execution = cls(reinjection, "StrategyExecution", annotatedElement);
            attr(execution, "cycle", tInteger, 1, 1);
            ref(execution, "model", mlModel, 1, 1, false);
            ref(execution, "background", acquiredKnowledge, 0, -1, false);
        }
        return List.of(learning, reinjection);
    }

    // ------------------------------------------------------------------

    private EClassifier cwmClassifier(String path) {
        String[] parts = path.split("::");
        EPackage p = cwm;
        for (int i = 0; i < parts.length - 1; i++) {
            String segment = parts[i];
            p = p.getESubpackages().stream().filter(s -> s.getName().equals(segment)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("CWM package not found: " + path));
        }
        EClassifier c = p.getEClassifier(parts[parts.length - 1]);
        if (c == null) {
            throw new IllegalStateException("CWM classifier not found: " + path);
        }
        return c;
    }

    private EClassifier knowledgeClassifier(String packageName, String name) {
        EClassifier c = knowledge.stream().filter(p -> p.getName().equals(packageName)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Knowledge package not found: " + packageName))
                .getEClassifier(name);
        if (c == null) {
            throw new IllegalStateException("Knowledge classifier not found: " + packageName + "::" + name);
        }
        return c;
    }

    private static EClass cls(EPackage pkg, String name, EClass superType) {
        EClass c = F.createEClass();
        c.setName(name);
        c.getESuperTypes().add(superType);
        pkg.getEClassifiers().add(c);
        return c;
    }

    private static EEnum enumeration(EPackage pkg, String name, String... literals) {
        EEnum e = F.createEEnum();
        e.setName(name);
        for (int i = 0; i < literals.length; i++) {
            EEnumLiteral l = F.createEEnumLiteral();
            l.setName(literals[i]);
            l.setLiteral(literals[i]);
            l.setValue(i);
            e.getELiterals().add(l);
        }
        pkg.getEClassifiers().add(e);
        return e;
    }

    private static void literal(EEnum e, String name) {
        EEnumLiteral l = F.createEEnumLiteral();
        l.setName(name);
        l.setLiteral(name);
        l.setValue(e.getELiterals().size());
        e.getELiterals().add(l);
    }

    private static EAttribute attr(EClass owner, String name, EClassifier type, int lower, int upper) {
        EAttribute a = F.createEAttribute();
        a.setName(name);
        a.setEType(type);
        a.setLowerBound(lower);
        a.setUpperBound(upper);
        owner.getEStructuralFeatures().add(a);
        return a;
    }

    private static EReference ref(EClass owner, String name, EClass type, int lower, int upper, boolean containment) {
        EReference r = F.createEReference();
        r.setName(name);
        r.setEType(type);
        r.setLowerBound(lower);
        r.setUpperBound(upper);
        r.setOrdered(false);
        r.setContainment(containment);
        owner.getEStructuralFeatures().add(r);
        return r;
    }
}
