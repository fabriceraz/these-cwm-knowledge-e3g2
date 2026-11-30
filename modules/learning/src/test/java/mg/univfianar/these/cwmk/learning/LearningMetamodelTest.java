package mg.univfianar.these.cwmk.learning;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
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

/** Figure 5.2 et section 5.4.1 : structure des paquetages Learning et Reinjection. */
class LearningMetamodelTest {

    @Test
    @Tag("fig-5.2")
    void filesAreThoseTheBuilderProduces() throws Exception {
        for (Map.Entry<Path, byte[]> e : LearningMetamodel.generate().entrySet()) {
            assertArrayEquals(e.getValue(), Files.readAllBytes(e.getKey()),
                    e.getKey() + " n'est pas à jour : relancer LearningMetamodel");
        }
    }

    @Test
    @Tag("sec-5.4.1")
    void noMetaclassCarriesAnOperation() {
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        for (EPackage p : mm.learningPackages()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e) {
                    assertEquals(0, e.getEOperations().size(), e.getName());
                }
            }
        }
    }

    @Test
    @Tag("cor-5.7")
    void everyMetaclassIsUnderAnnotatedElementAndReferencesAreUnidirectional() {
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        for (EPackage p : mm.learningPackages()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e) {
                    assertTrue(e.getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("AnnotatedElement")),
                            e.getName());
                    for (EReference r : e.getEReferences()) {
                        assertNull(r.getEOpposite(), e.getName() + "." + r.getName());
                    }
                }
            }
        }
    }

    @Test
    @Tag("fig-6.3")
    void assertionFamilyOnlyWhenAskedFor() {
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        EEnum e2 = (EEnum) mm.learningPackages().get(0).getEClassifier("KnowledgeFamily");
        assertEquals(List.of("logical", "structural", "statistical", "correspondence"),
                e2.getELiterals().stream().map(l -> l.getName()).toList());
        EEnum e3 = (EEnum) new LearningMetamodelBuilder(mm.cwm(), mm.knowledge(), true).build().get(0)
                .getEClassifier("KnowledgeFamily");
        assertEquals(4, e3.getEEnumLiteral("assertion").getValue());
        assertEquals(5, e3.getELiterals().size());
    }
}
