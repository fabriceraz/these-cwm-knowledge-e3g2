package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 1 : le métamodèle de la couche Knowledge (section 4.4, figures 4.4 et 4.5,
 * tableau 4.4) se charge avec le CWM qu'il référence et respecte les hypothèses
 * structurelles du corollaire 4.3.
 */
@Tag("sec-4.4")
@Tag("cor-4.3")
class KnowledgeMetamodelTest {

    private static KnowledgeMetamodel.Layer layer;

    @BeforeAll
    static void load() {
        layer = KnowledgeMetamodel.load();
    }

    @Test
    void ecoreFileShouldBeExactlyTheBuilderOutput() throws IOException {
        assertArrayEquals(KnowledgeMetamodel.generate(), Files.readAllBytes(KnowledgeMetamodel.file()),
                "models/knowledge/knowledge.ecore is stale: regenerate it with KnowledgeMetamodel");
    }

    @Test
    void shouldDefineTheFivePackagesOfTheChapter() {
        assertEquals(KnowledgeMetamodelBuilder.PACKAGE_NAMES, layer.knowledge().stream().map(EPackage::getName).toList());
    }

    @Test
    void annotatedElementShouldSpecializeTheCwmModelElementInstance() {
        EClass annotated = (EClass) layer.knowledgePackage("CoreExtension").getEClassifier("AnnotatedElement");
        EClassifier modelElement = layer.cwm().getESubpackages().stream()
                .filter(p -> p.getName().equals("Core")).findFirst().orElseThrow().getEClassifier("ModelElement");
        assertTrue(annotated.isAbstract());
        assertEquals(1, annotated.getESuperTypes().size());
        assertSame(modelElement, annotated.getESuperTypes().get(0));
    }

    /** Consigne 4.7 (1) : nombre exact de métaclasses ajoutées. */
    @Test
    void shouldAdd50MetaclassesAnd5Enumerations() {
        Map<String, Integer> classes = new TreeMap<>();
        int enums = 0;
        for (EPackage p : layer.knowledge()) {
            classes.put(p.getName(), (int) p.getEClassifiers().stream().filter(EClass.class::isInstance).count());
            enums += (int) p.getEClassifiers().stream().filter(EEnum.class::isInstance).count();
        }
        assertEquals(Map.of("AcquiredExplicit", 4, "CoreExtension", 1, "DL", 14, "Mapping", 5, "Ontology", 26), classes);
        assertEquals(5, enums);
    }

    @Test
    void everyNewMetaclassShouldSpecializeAnnotatedElement() {
        EClass annotated = (EClass) layer.knowledgePackage("CoreExtension").getEClassifier("AnnotatedElement");
        List<String> outside = new ArrayList<>();
        for (EPackage p : layer.knowledge()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e && e != annotated && !annotated.isSuperTypeOf(e)) {
                    outside.add(p.getName() + "::" + e.getName());
                }
            }
        }
        assertEquals(List.of(), outside);
    }

    /** Consigne « À vérifier (4) » de la section 4.4 : les propriétés typées par un élément du CWM restent unidirectionnelles. */
    @Test
    void referencesToTheCwmShouldBeUnidirectional() {
        int toCwm = 0;
        for (EPackage p : layer.knowledge()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e) {
                    for (EReference r : e.getEReferences()) {
                        if (r.getEReferenceType().getEPackage().getESuperPackage() == layer.cwm()) {
                            toCwm++;
                            assertNull(r.getEOpposite(), e.getName() + "." + r.getName());
                        }
                    }
                }
            }
        }
        // Correspondence.source, Provenance.strategy, Provenance.data, TransformationTrace.inputs, .outputs
        assertEquals(5, toCwm);
    }

    @Test
    void knowledgePackagesShouldHaveNoEcoreValidationError() {
        for (EPackage p : layer.knowledge()) {
            assertEquals(List.of(), new MetamodelValidator().errors(p), p.getName());
        }
    }

    @Test
    void loadingTheLayerShouldNotAddAnyCwmValidationError() {
        // Les 43 erreurs connues du CWM d'origine (classes *_container) ne changent pas.
        assertEquals(43, new MetamodelValidator().errors(layer.cwm()).size());
    }
}
