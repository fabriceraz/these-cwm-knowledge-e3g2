package mg.univfianar.these.cwmk.metamodel;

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
 * Construit le métamodèle de la couche Knowledge (chapitre 4, section 4.4,
 * figures 4.4 et 4.5, tableau 4.4) comme cinq paquetages Ecore nouveaux qui
 * <em>référencent</em> le CWM 1.1 sans le modifier (proposition 4.2) :
 * {@code CoreExtension}, {@code Ontology}, {@code DL}, {@code AcquiredExplicit}
 * et {@code Mapping}.
 *
 * Règles de construction, qui réalisent les hypothèses du corollaire 4.3 :
 * <ul>
 *   <li>la seule généralisation vers le CWM est {@code AnnotatedElement ≺ Core::ModelElement} ;
 *       toutes les autres métaclasses spécialisent {@code AnnotatedElement} ou une métaclasse nouvelle ;</li>
 *   <li>les références vers le CWM ({@code Correspondence.source}, {@code Provenance.strategy}/{@code data},
 *       {@code TransformationTrace.inputs}/{@code outputs}) sont unidirectionnelles (aucune opposée) ;</li>
 *   <li>les attributs sont typés par les types de données de {@code Core} (String, Boolean, Integer, Float, Time).</li>
 * </ul>
 * Les éléments ajoutés par rapport aux figures du chapitre sont signalés en commentaire
 * et consignés dans DEVIATIONS.md (D-11 à D-13).
 */
public final class KnowledgeMetamodelBuilder {

    public static final String NS_BASE = "http://www.univ-fianarantsoa.mg/these/cwmk/";
    public static final List<String> PACKAGE_NAMES =
            List.of("CoreExtension", "Ontology", "DL", "AcquiredExplicit", "Mapping");

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private final EPackage cwm;
    private final EDataType tString;
    private final EDataType tBoolean;
    private final EDataType tInteger;
    private final EDataType tFloat;
    private final EDataType tTime;

    public KnowledgeMetamodelBuilder(EPackage cwm) {
        this.cwm = Objects.requireNonNull(cwm, "cwm must not be null");
        this.tString = (EDataType) cwmClassifier("Core", "String");
        this.tBoolean = (EDataType) cwmClassifier("Core", "Boolean");
        this.tInteger = (EDataType) cwmClassifier("Core", "Integer");
        this.tFloat = (EDataType) cwmClassifier("Core", "Float");
        this.tTime = (EDataType) cwmClassifier("Core", "Time");
    }

    /** Les cinq paquetages, dans l'ordre de {@link #PACKAGE_NAMES}. */
    public List<EPackage> build() {
        EClass modelElement = (EClass) cwmClassifier("Core", "ModelElement");

        // ---------------------------------------------------------------- CoreExtension (section 4.4.1)
        EPackage coreExt = pkg("CoreExtension");
        EClass annotatedElement = cls(coreExt, "AnnotatedElement", true, modelElement);

        // ---------------------------------------------------------------- Ontology (section 4.4.2, fig. 4.4)
        EPackage ont = pkg("Ontology");
        EClass knowledgeElement = cls(ont, "KnowledgeElement", true, annotatedElement);
        EClass ontology = cls(ont, "Ontology", false, annotatedElement);
        EClass ontologyElement = cls(ont, "OntologyElement", true, knowledgeElement);
        EClass klass = cls(ont, "Class", true, ontologyElement);
        EClass property = cls(ont, "Property", true, ontologyElement);
        EClass dataRange = cls(ont, "DataRange", true, ontologyElement);
        EClass individual = cls(ont, "Individual", false, ontologyElement);
        // AnnotationProperty et Annotation : section 4.4.1 (absentes de la figure 4.4).
        EClass annotationProperty = cls(ont, "AnnotationProperty", false, ontologyElement);
        EClass annotation = cls(ont, "Annotation", false, annotatedElement);
        // Literal et FacetRestriction : valeurs de données, non nommées dans le chapitre (D-11).
        EClass literal = cls(ont, "Literal", false, annotatedElement);
        EClass facetRestriction = cls(ont, "FacetRestriction", false, annotatedElement);

        EClass atomicClass = cls(ont, "AtomicClass", false, klass);
        EClass restriction = cls(ont, "Restriction", true, klass);
        EClass someValuesFrom = cls(ont, "SomeValuesFrom", false, restriction);
        EClass allValuesFrom = cls(ont, "AllValuesFrom", false, restriction);
        EClass cardinalityRestriction = cls(ont, "CardinalityRestriction", false, restriction);
        EClass booleanCombination = cls(ont, "BooleanCombination", true, klass);
        EClass intersection = cls(ont, "Intersection", false, booleanCombination);
        EClass union = cls(ont, "Union", false, booleanCombination);
        EClass complement = cls(ont, "Complement", false, booleanCombination);
        EClass enumeratedClass = cls(ont, "EnumeratedClass", false, klass);
        EClass objectProperty = cls(ont, "ObjectProperty", false, property);
        EClass dataTypeProperty = cls(ont, "DataTypeProperty", false, property);
        EClass datatype = cls(ont, "Datatype", false, dataRange);
        EClass datatypeRestriction = cls(ont, "DatatypeRestriction", false, dataRange);
        // DataOneOf : produit par la règle R6 (IN), absent du tableau 4.4 (D-12).
        EClass dataOneOf = cls(ont, "DataOneOf", false, dataRange);
        // ≤n, ≥n, =n : le tableau 4.4 ne précise pas la forme (D-13).
        EEnum cardinalityKind = enumeration(ont, "CardinalityKind", "min", "max", "exact");

        attr(ontology, "uri", tString, 1, 1);
        attr(ontology, "versionInfo", tString, 0, 1);
        containment(ontology, "element", knowledgeElement, 0, -1);
        containment(ontology, "annotation", annotation, 0, -1);
        // uri facultatif : les expressions de classes anonymes (restrictions, combinaisons) n'en ont pas.
        attr(ontologyElement, "uri", tString, 0, 1);
        attr(property, "functional", tBoolean, 0, 1);
        attr(property, "deprecated", tBoolean, 0, 1);
        attr(objectProperty, "transitive", tBoolean, 0, 1);
        attr(objectProperty, "symmetric", tBoolean, 0, 1);
        attr(objectProperty, "inverseFunctional", tBoolean, 0, 1);

        ref(restriction, "onProperty", property, 1, 1);
        // Remplissage : une Class (restriction d'objet) ou un DataRange (restriction de données).
        ref(someValuesFrom, "someValuesFrom", ontologyElement, 1, 1);
        ref(allValuesFrom, "allValuesFrom", ontologyElement, 1, 1);
        attr(cardinalityRestriction, "kind", cardinalityKind, 1, 1);
        attr(cardinalityRestriction, "cardinality", tInteger, 1, 1);
        ref(cardinalityRestriction, "onClass", ontologyElement, 0, 1); // restriction qualifiée (OWL 2)
        ref(intersection, "operand", klass, 2, -1);
        ref(union, "operand", klass, 2, -1);
        ref(complement, "operand", klass, 1, 1);
        ref(enumeratedClass, "oneOf", individual, 1, -1);
        ref(datatypeRestriction, "onDatatype", datatype, 1, 1);
        containment(datatypeRestriction, "facet", facetRestriction, 1, -1);
        containment(dataOneOf, "value", literal, 1, -1);

        attr(literal, "lexicalForm", tString, 1, 1);
        ref(literal, "datatype", datatype, 0, 1);
        attr(literal, "language", tString, 0, 1);
        attr(facetRestriction, "facet", tString, 1, 1); // IRI de la facette, ex. xsd:minInclusive
        containment(facetRestriction, "value", literal, 1, 1);

        // Navigable de l'annotation vers l'élément annoté (section 4.4.1) : CoreExtension ne dépend pas d'Ontology.
        ref(annotation, "subject", annotatedElement, 1, 1);
        ref(annotation, "property", annotationProperty, 1, 1);
        containment(annotation, "value", literal, 0, 1);
        attr(annotation, "valueUri", tString, 0, 1);

        // ---------------------------------------------------------------- DL (section 4.4.2, tableau 4.4)
        EPackage dl = pkg("DL");
        EClass axiom = cls(dl, "Axiom", true, knowledgeElement);
        EClass tboxAxiom = cls(dl, "TBoxAxiom", true, axiom);
        EClass aboxAxiom = cls(dl, "ABoxAxiom", true, axiom);
        EClass subClassOf = cls(dl, "SubClassOf", false, tboxAxiom);
        EClass equivalentClasses = cls(dl, "EquivalentClasses", false, tboxAxiom);
        EClass disjointClasses = cls(dl, "DisjointClasses", false, tboxAxiom);
        EClass subPropertyOf = cls(dl, "SubPropertyOf", false, tboxAxiom);
        EClass propertyChain = cls(dl, "PropertyChain", false, tboxAxiom);
        EClass hasKey = cls(dl, "HasKey", false, tboxAxiom);
        EClass classAssertion = cls(dl, "ClassAssertion", false, aboxAxiom);
        EClass objectPropertyAssertion = cls(dl, "ObjectPropertyAssertion", false, aboxAxiom);
        EClass dataPropertyAssertion = cls(dl, "DataPropertyAssertion", false, aboxAxiom);
        EClass sameIndividual = cls(dl, "SameIndividual", false, aboxAxiom);
        EClass differentIndividuals = cls(dl, "DifferentIndividuals", false, aboxAxiom);

        ref(subClassOf, "subClass", klass, 1, 1);
        ref(subClassOf, "superClass", klass, 1, 1);
        ref(equivalentClasses, "classes", klass, 2, -1);
        ref(disjointClasses, "classes", klass, 2, -1);
        ref(subPropertyOf, "subProperty", property, 1, 1);
        ref(subPropertyOf, "superProperty", property, 1, 1);
        EReference chain = ref(propertyChain, "properties", objectProperty, 2, -1);
        chain.setOrdered(true);
        chain.setUnique(false); // une chaîne peut répéter une propriété (r ∘ r ⊑ s)
        ref(propertyChain, "superProperty", objectProperty, 1, 1); // nom imposé par le code 4.1
        ref(hasKey, "keyClass", klass, 1, 1);
        ref(hasKey, "properties", property, 1, -1);
        ref(classAssertion, "individual", individual, 1, 1);
        ref(classAssertion, "type", klass, 1, 1);
        ref(objectPropertyAssertion, "subject", individual, 1, 1);
        ref(objectPropertyAssertion, "property", objectProperty, 1, 1);
        ref(objectPropertyAssertion, "object", individual, 1, 1);
        ref(dataPropertyAssertion, "subject", individual, 1, 1);
        ref(dataPropertyAssertion, "property", dataTypeProperty, 1, 1);
        containment(dataPropertyAssertion, "value", literal, 1, 1);
        ref(sameIndividual, "individuals", individual, 2, -1);
        ref(differentIndividuals, "individuals", individual, 2, -1);

        // ---------------------------------------------------------------- AcquiredExplicit (section 4.4.3, fig. 4.5)
        EPackage ae = pkg("AcquiredExplicit");
        EEnum knowledgeKind = enumeration(ae, "KnowledgeKind", "domain", "technical");
        EEnum knowledgeStatus = enumeration(ae, "KnowledgeStatus", "tentative", "confirmed", "rejected");
        EClass knowledgeUnit = cls(ae, "KnowledgeUnit", true, annotatedElement);
        EClass explicitKnowledge = cls(ae, "ExplicitKnowledge", false, knowledgeUnit);
        EClass acquiredKnowledge = cls(ae, "AcquiredKnowledge", false, knowledgeUnit);
        EClass provenance = cls(ae, "Provenance", false, annotatedElement);

        attr(knowledgeUnit, "kind", knowledgeKind, 1, 1);
        // [1..*] au chapitre 4 ; [0..*] depuis le chapitre 5 (section 5.4.4) : une unité statistique n'a pas
        // d'axiome et est décrite par un Learning::StatisticalDescriptor (code 5.2). Modification d'E2.0 (D2-6).
        ref(knowledgeUnit, "content", axiom, 0, -1);
        attr(explicitKnowledge, "author", tString, 0, 1);
        attr(explicitKnowledge, "source", tString, 0, 1);
        attr(acquiredKnowledge, "confidence", tFloat, 1, 1);
        attr(acquiredKnowledge, "support", tFloat, 0, 1);
        attr(acquiredKnowledge, "status", knowledgeStatus, 1, 1);
        containment(acquiredKnowledge, "provenance", provenance, 1, 1);
        attr(provenance, "cycle", tInteger, 1, 1);
        attr(provenance, "timestamp", tTime, 1, 1);
        ref(provenance, "strategy", modelElement, 0, 1);
        ref(provenance, "data", modelElement, 0, -1);

        // ---------------------------------------------------------------- Mapping (section 4.4.4, fig. 4.5)
        EPackage map = pkg("Mapping");
        EEnum alignmentDegree = enumeration(map, "AlignmentDegree", "unchecked", "aligned", "compatible", "conflict");
        EEnum traceKind = enumeration(map, "TraceKind",
                "k2md", "md2k", "createCorrespondence", "deleteCorrespondence", "revision");
        EClass correspondence = cls(map, "Correspondence", true, annotatedElement);
        EClass realization = cls(map, "RealizationCorrespondence", false, correspondence);
        EClass description = cls(map, "DescriptionCorrespondence", false, correspondence);
        EClass constraint = cls(map, "ConstraintCorrespondence", false, correspondence);
        EClass trace = cls(map, "TransformationTrace", false, annotatedElement);

        ref(correspondence, "source", modelElement, 1, 1);
        ref(correspondence, "target", knowledgeElement, 1, 1);
        attr(description, "alignment", alignmentDegree, 1, 1);
        attr(constraint, "lastCheck", tTime, 0, 1);
        attr(constraint, "violations", tInteger, 0, 1);
        attr(trace, "timestamp", tTime, 1, 1);
        attr(trace, "operation", traceKind, 1, 1);
        ref(trace, "inputs", modelElement, 0, -1);
        ref(trace, "outputs", modelElement, 0, -1);
        ref(trace, "produced", correspondence, 0, -1);

        return List.of(coreExt, ont, dl, ae, map);
    }

    // ------------------------------------------------------------------

    private EClassifier cwmClassifier(String packageName, String name) {
        EClassifier c = cwm.getESubpackages().stream()
                .filter(p -> p.getName().equals(packageName)).findFirst()
                .orElseThrow(() -> new IllegalStateException("CWM package not found: " + packageName))
                .getEClassifier(name);
        if (c == null) {
            throw new IllegalStateException("CWM classifier not found: " + packageName + "::" + name);
        }
        return c;
    }

    private static EPackage pkg(String name) {
        EPackage p = F.createEPackage();
        p.setName(name);
        p.setNsURI(NS_BASE + name);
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

    private static EReference containment(EClass owner, String name, EClass type, int lower, int upper) {
        EReference r = ref(owner, name, type, lower, upper);
        r.setContainment(true);
        return r;
    }
}
