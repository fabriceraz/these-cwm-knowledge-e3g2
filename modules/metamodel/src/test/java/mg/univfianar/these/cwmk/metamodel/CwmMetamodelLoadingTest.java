package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Le CWM 1.1 (Ecore) se charge sans Eclipse, sans référence non résolue,
 * et contient les éléments du Core sur lesquels porte l'extension ICEIS 2024.
 */
@Tag("phase-0")
class CwmMetamodelLoadingTest {

    private static EPackage cwm;

    @BeforeAll
    static void load() {
        cwm = new MetamodelLoader().loadCwm();
    }

    @Test
    void shouldLoadCwmRootPackage() {
        assertEquals("CWM", cwm.getName());
        assertEquals("CWM", cwm.getNsURI());
        assertTrue(MetamodelLoader.findUnresolvedProxies(cwm).isEmpty());
    }

    @Test
    void shouldContainTheFiveCwmLayersPackages() {
        List<String> subpackages = cwm.getESubpackages().stream().map(EPackage::getName).toList();
        for (String expected : List.of(
                // Object Model
                "Core", "Behavioral", "Relationships", "CwmInstance",
                // Foundation
                "BusinessInformation", "DataTypes", "Expressions", "KeysIndexes", "SoftwareDeployment", "TypeMapping",
                // Resource
                "Relational", "Record", "Multidimensional", "CwmXml",
                // Analysis
                "CwmTransformation", "Olap", "BusinessNomenclature", "InformationVisualization",
                // Management
                "WarehouseProcess", "WarehouseOperation")) {
            assertTrue(subpackages.contains(expected), "Missing CWM package: " + expected + " in " + subpackages);
        }
    }

    @Test
    void shouldExposeModelElementAsAbstractSubclassOfElement() {
        EClassifier modelElement = cwm.getESubpackages().stream()
                .filter(p -> p.getName().equals("Core")).findFirst().orElseThrow()
                .getEClassifier("ModelElement");
        assertNotNull(modelElement, "Core::ModelElement must exist");
        EClass eClass = assertInstanceOf(EClass.class, modelElement);
        assertTrue(eClass.isAbstract());
        assertEquals("Element", eClass.getESuperTypes().get(0).getName());
    }

    /**
     * Le CWM d'origine présente 43 erreurs de validation Ecore, toutes liées aux classes
     * {@code *_container} ajoutées par MOF2Ecore. Elles sont figées comme défauts connus
     * de la source : l'extension ne devra en introduire aucune nouvelle.
     */
    @Test
    void validationErrorsShouldMatchKnownSourceDefects() throws IOException {
        List<String> errors = new MetamodelValidator().errors(cwm);
        List<String> known = readKnownErrors();

        assertEquals(43, errors.size());
        assertEquals(known, errors);
    }

    @Test
    void everyKnownValidationErrorShouldInvolveASyntheticContainerClass() {
        List<String> notContainer = new MetamodelValidator().errors(cwm).stream()
                .filter(e -> !e.contains("_container."))
                .collect(Collectors.toList());
        assertTrue(notContainer.isEmpty(), "Errors not related to *_container classes:\n" + String.join("\n", notContainer));
    }

    private static List<String> readKnownErrors() throws IOException {
        try (InputStream in = CwmMetamodelLoadingTest.class.getResourceAsStream("/baseline/cwm-1.1-validation-errors.txt")) {
            assertNotNull(in, "Known validation errors baseline not found");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .map(String::strip)
                    .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                    .toList();
        }
    }
}
