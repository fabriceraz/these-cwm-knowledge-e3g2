package mg.univfianar.these.cwmk.learning;

import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodelBuilder;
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
 * Construit les paquetages Learning (couche Analysis) et Reinjection (couche Management) du
 * chapitre 5 (section 5.4, figure 5.2) comme deux paquetages Ecore nouveaux qui <em>référencent</em>
 * le CWM 1.1 et la couche Knowledge sans les modifier (corollaire 5.7).
 *
 * <p>Règles de construction, qui réalisent les hypothèses du corollaire 5.7 :
 * <ul>
 *   <li>toute métaclasse spécialise {@code CoreExtension::AnnotatedElement} ou {@code MLModel} ;</li>
 *   <li>les références vers le CWM ({@code ModelElement}, {@code MiningModel}, {@code ChangeRequest}) et
 *       vers la couche Knowledge sont unidirectionnelles, possédées par les métaclasses nouvelles ;</li>
 *   <li>aucune métaclasse ne porte d'opération (section 5.4.1) ;</li>
 *   <li>les attributs sont typés par les types de données de {@code Core}, comme dans la couche Knowledge.</li>
 * </ul>
 * Multiplicités : celles de la figure 5.2 ; un attribut ou une référence sans multiplicité dans la figure
 * reçoit [1..1] (défaut d'UML), sauf {@code MLModel.miningModel}, [0..1] (« lorsqu'il existe », section 5.4.2,
 * D2-8). Noms du CWM : ceux de la conversion Ecore (D2-1).
 */
public final class LearningMetamodelBuilder {

    public static final List<String> PACKAGE_NAMES = List.of("Learning", "Reinjection");

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private final EPackage cwm;
    private final List<EPackage> knowledge;
    private final EDataType tString;
    private final EDataType tBoolean;
    private final EDataType tInteger;
    private final EDataType tFloat;
    private final boolean assertionFamily;

    public LearningMetamodelBuilder(EPackage cwm, List<EPackage> knowledge) {
        this(cwm, knowledge, false);
    }

    /**
     * @param assertionFamily ajoute le littéral {@code assertion} (valeur 4) à {@code KnowledgeFamily}, pour la
     *                        politique par famille de la figure 6.3 (E3, D3-2) ; faux pour E2, dont les paquetages
     *                        restent ceux de models/learning.
     */
    public LearningMetamodelBuilder(EPackage cwm, List<EPackage> knowledge, boolean assertionFamily) {
        this.assertionFamily = assertionFamily;
        this.cwm = Objects.requireNonNull(cwm, "cwm must not be null");
        this.knowledge = List.copyOf(knowledge);
        this.tString = (EDataType) cwmClassifier("Core::String");
        this.tBoolean = (EDataType) cwmClassifier("Core::Boolean");
        this.tInteger = (EDataType) cwmClassifier("Core::Integer");
        this.tFloat = (EDataType) cwmClassifier("Core::Float");
    }

    /** Les deux paquetages, dans l'ordre de {@link #PACKAGE_NAMES}. */
    public List<EPackage> build() {
        EClass modelElement = (EClass) cwmClassifier("Core::ModelElement");
        // D2-1 : DataMining::MiningModel dans le chapitre.
        EClass miningModel = (EClass) cwmClassifier("MiningCore::MiningModel::MiningModel");
        EClass changeRequest = (EClass) cwmClassifier("WarehouseOperation::ChangeRequest");
        EClass annotatedElement = (EClass) knowledgeClassifier("CoreExtension", "AnnotatedElement");
        EClass ontology = (EClass) knowledgeClassifier("Ontology", "Ontology");
        EClass axiom = (EClass) knowledgeClassifier("DL", "Axiom");
        EClass knowledgeUnit = (EClass) knowledgeClassifier("AcquiredExplicit", "KnowledgeUnit");
        EClass acquiredKnowledge = (EClass) knowledgeClassifier("AcquiredExplicit", "AcquiredKnowledge");
        EEnum knowledgeStatus = (EEnum) knowledgeClassifier("AcquiredExplicit", "KnowledgeStatus");

        // ---------------------------------------------------------------- Learning (sections 5.4.2 à 5.4.4)
        EPackage learning = pkg("Learning");
        EEnum reasoningKind = enumeration(learning, "ReasoningKind", "deductive", "inductive", "abductive", "hybrid");
        EEnum knowledgeFamily = assertionFamily
                ? enumeration(learning, "KnowledgeFamily", "logical", "structural", "statistical", "correspondence",
                        "assertion")
                : enumeration(learning, "KnowledgeFamily", "logical", "structural", "statistical", "correspondence");
        EEnum ontologyKind = enumeration(learning, "OntologyKind", "domain", "task", "upper");
        EEnum dataRepresentationKind = enumeration(learning, "DataRepresentationKind", "raw", "embedded", "annotated");
        EEnum reasoningMechanismKind = enumeration(learning, "ReasoningMechanismKind", "ruleBased", "probabilistic",
                "hybrid");
        EEnum statisticKind = enumeration(learning, "StatisticKind", "distribution", "selectivity", "correlation",
                "accessFrequency", "duration");
        // Niveaux d'entrée ℓ (définition 5.2, tableau 5.5) ; utilisé aussi par le paquetage Reinjection.
        EEnum reinjectionLevel = enumeration(learning, "ReinjectionLevel", "tbox", "abox", "metadata", "structure",
                "query", "administration");

        EClass mlModel = cls(learning, "MLModel", true, annotatedElement);
        EClass leo = cls(learning, "LearningEnhancedOntology", false, mlModel);
        EClass sdm = cls(learning, "SemanticDataMining", false, mlModel);
        EClass lrs = cls(learning, "LearningAndReasoningSystem", false, mlModel);
        EClass statisticalDescriptor = cls(learning, "StatisticalDescriptor", false, annotatedElement);

        attr(mlModel, "reasoningType", reasoningKind, 1, 1);
        attr(mlModel, "produces", knowledgeFamily, 1, -1);
        attr(mlModel, "entryLevel", reinjectionLevel, 0, 1);
        attr(mlModel, "qualityMeasure", tString, 1, 1);
        ref(mlModel, "miningModel", miningModel, 0, 1);
        ref(mlModel, "ontology", ontology, 0, 1);
        ref(mlModel, "background", knowledgeUnit, 0, -1);
        ref(mlModel, "trainingData", modelElement, 0, -1);

        attr(leo, "ontologyType", ontologyKind, 1, 1);
        attr(leo, "conceptualMapping", tBoolean, 1, 1);
        ref(leo, "target", ontology, 1, 1);

        attr(sdm, "dataRepresentation", dataRepresentationKind, 1, 1);
        attr(sdm, "embeddingMethod", tString, 0, 1);
        ref(sdm, "semanticConstraints", axiom, 0, -1);

        attr(lrs, "modelArchitecture", tString, 1, 1);
        attr(lrs, "reasoningMechanism", reasoningMechanismKind, 1, 1);
        attr(lrs, "dynamicKnowledgeBase", tBoolean, 1, 1);

        attr(statisticalDescriptor, "kind", statisticKind, 1, 1);
        attr(statisticalDescriptor, "estimate", tString, 1, 1);
        attr(statisticalDescriptor, "sampleSize", tInteger, 1, 1);
        ref(statisticalDescriptor, "describes", modelElement, 1, -1);
        ref(statisticalDescriptor, "unit", acquiredKnowledge, 1, 1);

        // ---------------------------------------------------------------- Reinjection (section 5.4.4)
        EPackage reinjection = pkg("Reinjection");
        EEnum actionKind = enumeration(reinjection, "ActionKind", "structure", "statistics", "rewriting", "scheduling",
                "physicalDesign", "nomenclature");
        EEnum actionMode = enumeration(reinjection, "ActionMode", "applied", "proposed");
        EEnum decisionReason = enumeration(reinjection, "DecisionReason", "accepted", "quarantined", "domainConflict",
                "dataConflict", "acquiredConflict", "lowQuality", "expired", "demoted", "invalidated");

        EClass decision = cls(reinjection, "ReinjectionDecision", false, annotatedElement);
        EClass action = cls(reinjection, "ReinjectionAction", false, annotatedElement);

        attr(decision, "cycle", tInteger, 1, 1);
        attr(decision, "status", knowledgeStatus, 1, 1);
        attr(decision, "reason", decisionReason, 1, 1);
        attr(decision, "entryLevel", reinjectionLevel, 1, 1);
        attr(decision, "quality", tFloat, 1, 1);
        attr(decision, "stability", tInteger, 1, 1);
        ref(decision, "knowledge", acquiredKnowledge, 1, 1);
        ref(decision, "justification", axiom, 0, -1);

        attr(action, "kind", actionKind, 1, 1);
        attr(action, "level", reinjectionLevel, 1, 1);
        attr(action, "mode", actionMode, 1, 1);
        ref(action, "target", modelElement, 1, -1);
        ref(action, "support", acquiredKnowledge, 1, -1);
        ref(action, "changeRequest", changeRequest, 0, 1);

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

    private static EPackage pkg(String name) {
        EPackage p = F.createEPackage();
        p.setName(name);
        p.setNsURI(KnowledgeMetamodelBuilder.NS_BASE + name);
        p.setNsPrefix(Character.toLowerCase(name.charAt(0)) + name.substring(1));
        return p;
    }

    private static EClass cls(EPackage pkg, String name, boolean isAbstract, EClass superType) {
        EClass c = F.createEClass();
        c.setName(name);
        c.setAbstract(isAbstract);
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

    private static EAttribute attr(EClass owner, String name, EClassifier type, int lower, int upper) {
        EAttribute a = F.createEAttribute();
        a.setName(name);
        a.setEType(type);
        a.setLowerBound(lower);
        a.setUpperBound(upper);
        owner.getEStructuralFeatures().add(a);
        return a;
    }

    private static EReference ref(EClass owner, String name, EClass type, int lower, int upper) {
        EReference r = F.createEReference();
        r.setName(name);
        r.setEType(type);
        r.setLowerBound(lower);
        r.setUpperBound(upper);
        r.setOrdered(false);
        owner.getEStructuralFeatures().add(r);
        return r;
    }
}
