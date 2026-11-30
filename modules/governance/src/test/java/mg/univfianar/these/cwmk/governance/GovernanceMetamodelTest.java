package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Figure 6.3 et section 6.3.1 : structure du paquetage Reinjection complété par la gouvernance. */
class GovernanceMetamodelTest {

    @Test
    @Tag("fig-6.3")
    void filesAreThoseTheBuilderProduces() throws Exception {
        for (Map.Entry<Path, byte[]> e : GovernanceMetamodel.generate(true).entrySet()) {
            assertArrayEquals(Files.readAllBytes(e.getKey()), e.getValue(), e.getKey() + " : relancer GovernanceMetamodel");
        }
        for (Map.Entry<Path, byte[]> e : GovernanceMetamodel.generateG2().entrySet()) {
            assertArrayEquals(Files.readAllBytes(e.getKey()), e.getValue(), e.getKey() + " : relancer GovernanceMetamodel");
        }
        for (Map.Entry<Path, byte[]> e : GovernanceMetamodel.generate().entrySet()) {
            assertArrayEquals(e.getValue(), Files.readAllBytes(e.getKey()),
                    e.getKey() + " n'est pas à jour : relancer GovernanceMetamodel");
        }
    }

    @Test
    @Tag("fig-6.3")
    void elevenMetaclassesAreAddedToReinjection() {
        LearningMetamodel.Extended e3 = GovernanceMetamodel.load();
        LearningMetamodel.Extended e2 = LearningMetamodel.load();
        List<String> added = e3.reinjection().getEClassifiers().stream()
                .filter(c -> c instanceof EClass && e2.reinjection().getEClassifier(c.getName()) == null)
                .map(EClassifier::getName).toList();
        assertEquals(GovernanceMetamodelBuilder.GOVERNANCE_METACLASSES, added);
        EStructuralFeature policy = ((EClass) e3.reinjection().getEClassifier("ReinjectionDecision"))
                .getEStructuralFeature("policy");
        assertEquals(0, policy.getLowerBound());
        assertEquals(1, policy.getUpperBound());
    }

    @Test
    @Tag("sec-6.3.1")
    void noOperationEverythingUnderAnnotatedElementNoOpposite() {
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        for (EPackage p : mm.learningPackages()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e) {
                    assertEquals(0, e.getEOperations().size(), e.getName());
                    assertTrue(e.getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("AnnotatedElement")),
                            e.getName());
                    for (EReference r : e.getEReferences()) {
                        assertNull(r.getEOpposite(), e.getName() + "." + r.getName());
                    }
                }
            }
        }
    }
}
