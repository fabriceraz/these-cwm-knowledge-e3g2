package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.reinjection.G2Lots;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D5-63 (lot H2-B, B3) : sans la propriété g2.sansVariablesAcquises, s6 reçoit ses variables acquises sous le lot B, comme sous C2 ;
 * avec elle, plus aucune ; sans le lot B, la propriété est refusée. Le test échoue si l'option est active par défaut, si elle ne coupe
 * rien, ou si elle est acceptée sans le lot B.
 */
@Tag("d5-63")
class G2SansVariablesTest {

    static final G2Lots C2 = G2Lots.parse("C,O,Q,B,R,A,D,M");
    static final G2Lots WITHOUT_B = G2Lots.parse("C,O,Q,R,A,D,M");

    @AfterEach
    void restore() {
        System.clearProperty(E3Run.WITHOUT_ACQUIRED_VARIABLES);
    }

    @Test
    void sansOptionCommeC2() {
        System.clearProperty(E3Run.WITHOUT_ACQUIRED_VARIABLES);
        assertTrue(E3Run.acquiredVariables(C2));
        assertFalse(E3Run.acquiredVariables(WITHOUT_B));
    }

    @Test
    void optionCoupeLesVariables() {
        System.setProperty(E3Run.WITHOUT_ACQUIRED_VARIABLES, "true");
        assertFalse(E3Run.acquiredVariables(C2));
    }

    @Test
    void optionRefuseeSansLotB() {
        System.setProperty(E3Run.WITHOUT_ACQUIRED_VARIABLES, "true");
        assertThrows(IllegalStateException.class, () -> E3Run.acquiredVariables(WITHOUT_B));
    }

    @Test
    void optionFausseSansEffet() {
        System.setProperty(E3Run.WITHOUT_ACQUIRED_VARIABLES, "false");
        assertTrue(E3Run.acquiredVariables(C2));
    }
}
