package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * D5-30 : le fond d'une exécution (MM-6, référence multivaluée {@code background} de StrategyEvaluation) s'écrit dans un ordre
 * déterministe. Deux écritures de la même trace, avec les mêmes objets reçus dans des ordres différents, donnent les mêmes octets ;
 * la collection reçue (celle dont se sert l'algorithme) n'est pas modifiée. Le test échoue si l'écriture suit l'ordre reçu.
 */
@Tag("d5-30")
@Tag("mm-6")
class TraceOrderTest {

    static final List<String> NAMES = List.of("s6a-3-2", "s1a-1-1", "s4b-2-7", "s2-1-1", "s5-1-8", "s3-2-4", "s1a-1-10");

    /** Référentiel construit (objets créés toujours dans le même ordre), puis fond écrit dans l'ordre d'entrée donné ; ses octets. */
    static byte[] write(List<Integer> inputOrder, List<String> received) throws Exception {
        String saved = System.getProperty("g2.traces");
        System.setProperty("g2.traces", "true");
        try {
            LearningMetamodel.Extended mm = GovernanceMetamodel.load();
            CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
            Resource r = new XMIResourceImpl(URI.createURI("urn:essai.xmi"));
            List<EObject> units = new ArrayList<>();
            for (String n : NAMES) {
                EObject u = f.create("AcquiredExplicit::AcquiredKnowledge", n);
                r.getContents().add(u);
                units.add(u);
            }
            EObject ev = f.create("Reinjection::StrategyEvaluation", "evaluation-s6a-6");
            r.getContents().add(ev);
            List<EObject> input = new ArrayList<>();
            inputOrder.forEach(i -> input.add(units.get(i)));
            List<EObject> before = new ArrayList<>(input);
            GovernanceStore.writeBackground(ev, input);
            assertEquals(before, input, "la collection reçue ne doit pas changer");
            ((List<?>) CwmObjects.get(ev, "background")).forEach(o -> received.add((String) CwmObjects.get((EObject) o, "name")));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            r.save(out, Map.of(XMLResource.OPTION_ENCODING, "UTF-8", XMLResource.OPTION_LINE_DELIMITER, "\n"));
            return out.toByteArray();
        } finally {
            if (saved == null) {
                System.clearProperty("g2.traces");
            } else {
                System.setProperty("g2.traces", saved);
            }
        }
    }

    @Test
    void sameTraceWhateverTheInputOrder() throws Exception {
        List<String> a = new ArrayList<>();
        List<String> b = new ArrayList<>();
        byte[] first = write(List.of(0, 1, 2, 3, 4, 5, 6), a);
        byte[] second = write(List.of(6, 4, 2, 0, 5, 3, 1), b);
        assertArrayEquals(first, second);
        assertEquals(a, b);
    }

    @Test
    void orderIsByName() throws Exception {
        List<String> got = new ArrayList<>();
        write(List.of(3, 0, 5, 1, 6, 2, 4), got);
        List<String> expected = new ArrayList<>(NAMES);
        expected.sort(String::compareTo);
        assertEquals(expected, got);
        assertFalse(got.equals(List.of("s2-1-1", "s6a-3-2", "s3-2-4", "s1a-1-1", "s1a-1-10", "s4b-2-7", "s5-1-8")));
    }

    @Test
    void subsetAndDuplicatesAreWrittenOnceInOrder() throws Exception {
        List<String> got = new ArrayList<>();
        write(List.of(4, 1, 4, 0, 1), got);
        assertEquals(List.of("s1a-1-1", "s5-1-8", "s6a-3-2"), got);
    }
}
