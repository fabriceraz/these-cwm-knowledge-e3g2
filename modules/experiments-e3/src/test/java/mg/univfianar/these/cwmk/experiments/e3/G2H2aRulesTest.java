package mg.univfianar.these.cwmk.experiments.e3;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D5-60 (lot H2-A, P5, docs/G2-plan-H2A.md) : le lecteur des règles lit les grandeurs des descripteurs, reconnaît les règles à
 * exceptions comme Q6r, dit une règle en vigueur au cycle t d'après sa dernière décision à un cycle au plus t, et s'arrête si le Q6r
 * recalculé diffère du Q6r enregistré.
 */
@Tag("d5-60")
class G2H2aRulesTest {

    @Test
    void grandeurDuDescripteur() {
        assertEquals("regle:EtudiantInactif&clicsS1_faible=>PreditARisque",
                G2H2aRules.quantityOf("regle:EtudiantInactif&clicsS1_faible=>PreditARisque = 0.971774"));
        assertEquals("selectivite:x", G2H2aRules.quantityOf("selectivite:x = 0.5"));
        assertThrows(IllegalArgumentException.class, () -> G2H2aRules.quantityOf("sans estimation"));
    }

    @Test
    void regleAExceptions() {
        G2H2aRules.Rule r = G2H2aRules.exceptionRule("regle:EtudiantInactif&AbandonDeclare=>PreditARisque");
        assertEquals(G2H2aRules.EXCEPTIONS, r.sort());
        assertEquals(List.of("AbandonDeclare", "EtudiantInactif"), r.antecedent());
        assertEquals("PreditARisque", r.consequent());
        assertTrue(r.risk());
        assertFalse(G2H2aRules.exceptionRule("regle:EtudiantActif=>PreditSansSuivi").risk());
    }

    @Test
    void enVigueurSelonLaDerniereDecision() {
        TreeMap<Integer, String> d = new TreeMap<>();
        d.put(3, "tentative");
        d.put(4, "confirmed");
        d.put(13, "retired");
        assertFalse(G2H2aRules.inForce(d, 2));
        assertFalse(G2H2aRules.inForce(d, 3));
        assertTrue(G2H2aRules.inForce(d, 4));
        assertTrue(G2H2aRules.inForce(d, 9));
        assertTrue(G2H2aRules.inForce(d, 12));
        assertFalse(G2H2aRules.inForce(d, 13));
        assertFalse(G2H2aRules.inForce(d, 15));
        assertFalse(G2H2aRules.inForce(null, 9));
    }

    @Test
    void controleDeQsixr() {
        assertDoesNotThrow(() -> G2H2aRules.check("x", 9, 4, 4, 100, 100, 0.75, 0.75));
        assertDoesNotThrow(() -> G2H2aRules.check("x", 9, 0, 0, 0, 0, null, null));
        assertThrows(IllegalStateException.class, () -> G2H2aRules.check("x", 9, 4, 4, 100, 100, 0.75, 0.76));
        assertThrows(IllegalStateException.class, () -> G2H2aRules.check("x", 9, 4, 5, 100, 100, 0.75, 0.75));
        assertThrows(IllegalStateException.class, () -> G2H2aRules.check("x", 9, 4, 4, 100, 101, 0.75, 0.75));
        assertThrows(IllegalStateException.class, () -> G2H2aRules.check("x", 9, 4, 4, 100, 100, null, 0.75));
        assertThrows(IllegalStateException.class, () -> G2H2aRules.check("x", 9, 4, 4, 100, 100, 0.75, null));
    }

    @Test
    void cleDUneRegle() {
        assertEquals("s1a-3-2", G2H2aRules.ruleKey("s1a-3-2", 0, 1));
        assertEquals("s1a-3-2#2", G2H2aRules.ruleKey("s1a-3-2", 1, 2));
    }
}
