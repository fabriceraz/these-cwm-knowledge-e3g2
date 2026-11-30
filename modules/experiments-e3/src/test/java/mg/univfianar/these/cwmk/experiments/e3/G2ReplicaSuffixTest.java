package mg.univfianar.these.cwmk.experiments.e3;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * D5-63 (lot H2-B, B4) : le suffixe du nom d'un run suit sa condition, comme E3Run (« -r » et la réplique) et scripts/g2_campagne.py.
 * Le témoin gelé AA garde « -r1 » ; les répliques AA2 à AA5 ont le leur ; les autres conditions n'en ont pas. Le test échoue si le
 * témoin gelé change de nom ou si deux répliques partagent un nom.
 */
@Tag("d5-63")
class G2ReplicaSuffixTest {

    @Test
    void temoinGeleInchange() {
        assertEquals("-r1", G2Referentials.replicaSuffix("AA"));
    }

    @Test
    void repliquesDistinctes() {
        for (int r = 2; r <= 5; r++) {
            assertEquals("-r" + r, G2Referentials.replicaSuffix("AA" + r));
        }
    }

    @Test
    void autresConditionsSansSuffixe() {
        for (String c : new String[] {"C0", "C1", "C2", "C2v1", "sansVar", "sansR", "AAx", "AA10", "AA1"}) {
            assertEquals("", G2Referentials.replicaSuffix(c), c);
        }
    }
}
