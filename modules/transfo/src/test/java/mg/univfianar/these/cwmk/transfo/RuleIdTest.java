package mg.univfianar.these.cwmk.transfo;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Les identifiants couvrent les 14 règles du tableau 4.6 et les 6 règles du tableau 4.7. */
@Tag("tab-4.6")
@Tag("tab-4.7")
class RuleIdTest {

    @Test
    void shouldList14Md2kAnd6K2mdRules() {
        assertEquals(14, Arrays.stream(RuleId.values()).filter(r -> r.direction() == RuleId.Direction.MD2K).count());
        assertEquals(6, Arrays.stream(RuleId.values()).filter(r -> r.direction() == RuleId.Direction.K2MD).count());
    }
}
