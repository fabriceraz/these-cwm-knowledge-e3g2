package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker.Change;
import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker.Verdict;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sensibilité de l'instrument H1a : chaque type d'altération du CWM est détecté
 * et classé, et les extensions conservatives sont reconnues comme telles.
 */
@Tag("prop-4.2")
@Tag("cor-4.3")
class ConservativeExtensionCheckerTest {

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private static EPackage original;
    private static MetamodelSignature baseSignature;

    private final MetamodelSignatureExtractor extractor = new MetamodelSignatureExtractor();
    private final ConservativeExtensionChecker checker = new ConservativeExtensionChecker();
    private EPackage extended;

    @BeforeAll
    static void loadOriginal() {
        original = new MetamodelLoader().loadCwm();
        baseSignature = new MetamodelSignatureExtractor().extract(original);
    }

    @BeforeEach
    void copyOriginal() {
        extended = EcoreUtil.copy(original);
    }

    @Test
    void identicalMetamodelShouldBeStrictlyConservative() {
        Report report = check();
        assertEquals(Verdict.STRICTLY_CONSERVATIVE, report.verdict());
        assertTrue(report.differences().isEmpty());
        assertEquals(1.0, report.preservationRate());
    }

    @Test
    void newKnowledgePackageWithSubclassOfModelElementShouldBeStrictlyConservative() {
        EPackage knowledge = newPackage("Knowledge");
        EClass annotated = newClass(knowledge, "AnnotatedElement", true, classifier("Core", "ModelElement"));
        EClass ontologyElement = newClass(knowledge, "OntologyElement", true, annotated);
        addAttribute(ontologyElement, "uri");
        EClass mapping = newClass(knowledge, "MetadataKnowledgeMapping", false, classifier("Core", "ModelElement"));
        addReference(mapping, "metadataElement", classifier("Core", "ModelElement"));
        addReference(mapping, "knowledgeElement", annotated);

        Report report = check();

        assertEquals(Verdict.STRICTLY_CONSERVATIVE, report.verdict());
        assertEquals(0, report.violations().size());
        assertEquals(7, report.countByChange().get(Change.ADDED_IN_NEW_ELEMENT)); // 1 paquetage, 3 classes, 1 attribut, 2 références
        assertEquals(1.0, report.preservationRate());
    }

    @Test
    void annotatedElementInsideCorePackageShouldBePackageEnrichment() {
        newClass(corePackage(), "AnnotatedElement", true, classifier("Core", "ModelElement"));

        Report report = check();

        assertEquals(Verdict.CONSERVATIVE_WITH_PACKAGE_ENRICHMENT, report.verdict());
        assertEquals(1, report.countByChange().get(Change.ADDED_TO_EXISTING_PACKAGE));
    }

    @Test
    void attributeAddedToModelElementShouldBeAViolation() {
        addAttribute(classifier("Core", "ModelElement"), "ontologyUri");

        Report report = check();

        assertEquals(Verdict.NON_CONSERVATIVE, report.verdict());
        assertEquals(1, report.countByChange().get(Change.ADDED_TO_EXISTING_CLASSIFIER));
    }

    @Test
    void bidirectionalAssociationWithModelElementShouldBeAViolation() {
        EPackage knowledge = newPackage("Knowledge");
        EClass annotation = newClass(knowledge, "SemanticAnnotation", false, classifier("Core", "ModelElement"));
        EReference toElement = addReference(annotation, "annotatedElement", classifier("Core", "ModelElement"));
        EReference back = addReference(classifier("Core", "ModelElement"), "semanticAnnotation", annotation);
        toElement.setEOpposite(back);
        back.setEOpposite(toElement);

        Report report = check();

        assertEquals(Verdict.NON_CONSERVATIVE, report.verdict());
        assertEquals(1, report.countByChange().get(Change.ADDED_TO_EXISTING_CLASSIFIER));
    }

    @Test
    void modifiedMultiplicityShouldBeAViolation() {
        EClass modelElement = classifier("Core", "ModelElement");
        ((EAttribute) modelElement.getEStructuralFeature("name")).setLowerBound(0);

        Report report = check();

        assertEquals(Verdict.NON_CONSERVATIVE, report.verdict());
        assertEquals(1, report.countByChange().get(Change.MODIFIED));
    }

    @Test
    void insertingAnnotatedElementAsSupertypeOfTableShouldBeAViolation() {
        EClass annotated = newClass(newPackage("Knowledge"), "AnnotatedElement", true, classifier("Core", "ModelElement"));
        classifier("Relational", "Table").getESuperTypes().add(annotated);

        Report report = check();

        assertEquals(Verdict.NON_CONSERVATIVE, report.verdict());
        assertTrue(report.differences().stream().anyMatch(d ->
                d.change() == Change.MODIFIED && d.qualifiedName().equals("CWM::Relational::Table")));
    }

    @Test
    void removedClassShouldBeAViolationAndLowerPreservationRate() {
        EcoreUtil.remove(classifier("Relational", "Table"));

        Report report = check();

        assertEquals(Verdict.NON_CONSERVATIVE, report.verdict());
        assertTrue(report.countByChange().get(Change.REMOVED) >= 1);
        assertTrue(report.preservationRate() < 1.0);
    }

    // ------------------------------------------------------------------

    private Report check() {
        return checker.compare(baseSignature, extractor.extract(extended));
    }

    private EPackage corePackage() {
        return extended.getESubpackages().stream().filter(p -> p.getName().equals("Core")).findFirst().orElseThrow();
    }

    private EClass classifier(String packageName, String className) {
        return (EClass) extended.getESubpackages().stream()
                .filter(p -> p.getName().equals(packageName)).findFirst().orElseThrow()
                .getEClassifier(className);
    }

    private EPackage newPackage(String name) {
        EPackage pkg = F.createEPackage();
        pkg.setName(name);
        pkg.setNsURI("CWM/" + name);
        pkg.setNsPrefix(name);
        extended.getESubpackages().add(pkg);
        return pkg;
    }

    private static EClass newClass(EPackage pkg, String name, boolean isAbstract, EClass superType) {
        EClass eClass = F.createEClass();
        eClass.setName(name);
        eClass.setAbstract(isAbstract);
        eClass.getESuperTypes().add(superType);
        pkg.getEClassifiers().add(eClass);
        return eClass;
    }

    private static void addAttribute(EClass owner, String name) {
        EAttribute attribute = F.createEAttribute();
        attribute.setName(name);
        attribute.setEType(EcorePackage.Literals.ESTRING);
        owner.getEStructuralFeatures().add(attribute);
    }

    private static EReference addReference(EClass owner, String name, EClass type) {
        EReference reference = F.createEReference();
        reference.setName(name);
        reference.setEType(type);
        reference.setUpperBound(-1);
        owner.getEStructuralFeatures().add(reference);
        return reference;
    }
}
