package mg.univfianar.these.cwmk.experiments;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.profiles.OWL2DLProfile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.9 (petit nombre de cas) : le générateur reste dans OWL 2 DL, et les propriétés P1 à P3 tiennent ;
 * seule K3 telle qu'écrite peut échouer (D-38).
 */
@Tag("prop-4.5")
@Tag("prop-4.1")
@Tag("prop-4.4")
@Tag("P5")
@Tag("E1.9")
class E19PropertyTestsTest {

    @Test
    void generatorStaysInOwl2Dl() throws Exception {
        for (int i = 0; i < 100; i++) {
            OWLOntologyManager m = OWLManager.createOWLOntologyManager();
            var o = new FkOntologyGenerator(m.getOWLDataFactory(), 7L + i, i % 2 == 1).generate(m, "t" + i);
            assertTrue(new OWL2DLProfile().checkOntology(o).isInProfile(), "graine " + (7L + i));
        }
    }

    @Test
    void propertiesHoldOnFewCases() throws Exception {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        List<EPackage> dynamic = new ArrayList<>(List.of(layer.cwm()));
        dynamic.addAll(layer.knowledge());
        Path tmp = Files.createTempDirectory("e19-test");
        List<E19PropertyTests.Tally> all = new ArrayList<>(E19PropertyTests.p1(11L, 20, f, dynamic, tmp));
        all.addAll(E19PropertyTests.p2(11L, 2, f));
        all.addAll(E19PropertyTests.p3(11L, 10, f, layer, dynamic, tmp));
        for (E19PropertyTests.Tally t : all) {
            if (!t.id.equals("P2-K3-tel-qu-ecrit")) {
                assertEquals(0, t.violations, t.id + " : " + t.counterexamples);
            }
        }
    }
}
