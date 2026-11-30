package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * D5-32 (MM-11, L12 d'E4G2) : la politique de gouvernance porte les lots actifs du run, dans l'ordre de l'énumération G2Lot ; un
 * lot inconnu est refusé ; hors du métamodèle de la génération 2, rien n'est écrit. Le test échoue si les lots ne sont pas écrits,
 * s'ils le sont dans l'ordre reçu, ou si un lot inconnu passe.
 */
@Tag("d5-32")
@Tag("mm-11")
class G2LotsTraceTest {

    static EObject governance(boolean g2) {
        String saved = System.getProperty("g2.traces");
        System.setProperty("g2.traces", Boolean.toString(g2));
        try {
            LearningMetamodel.Extended mm = GovernanceMetamodel.load();
            return new CwmObjects(mm.cwm(), mm.addedPackages()).create("Reinjection::GovernancePolicy", "gouvernance");
        } finally {
            if (saved == null) {
                System.clearProperty("g2.traces");
            } else {
                System.setProperty("g2.traces", saved);
            }
        }
    }

    static List<String> lots(EObject g) {
        return ((List<?>) CwmObjects.get(g, "lots")).stream().map(Object::toString).toList();
    }

    @Test
    void activeLotsAreWrittenInEnumerationOrder() {
        EObject g = governance(true);
        GovernanceStore.writeLots(g, List.of("M", "C", "R", "Q"));
        assertEquals(List.of("C", "Q", "R", "M"), lots(g));
        EObject none = governance(true);
        GovernanceStore.writeLots(none, List.of());
        assertEquals(List.of(), lots(none));
    }

    @Test
    void anUnknownLotIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> GovernanceStore.writeLots(governance(true), List.of("C", "X")));
    }

    @Test
    void nothingOutsideTheG2Metamodel() {
        EObject g = governance(false);
        GovernanceStore.writeLots(g, List.of("C"));
        assertNull(g.eClass().getEStructuralFeature("lots"));
    }
}
