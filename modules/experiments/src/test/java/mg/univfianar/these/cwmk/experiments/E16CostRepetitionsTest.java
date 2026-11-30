package mg.univfianar.these.cwmk.experiments;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** E1.6, répétition des coûts : statistiques de dispersion (quantiles par interpolation linéaire, type 7). */
@Tag("E1.6")
class E16CostRepetitionsTest {

    @Test
    void quantilesAndDispersion() {
        Map<String, Object> s = E16CostRepetitions.stats(new double[] {4, 1, 3, 2, 10});
        assertEquals(5, s.get("n"));
        assertEquals(3.0, s.get("median"));
        assertEquals(2.0, s.get("q1"));
        assertEquals(4.0, s.get("q3"));
        assertEquals(1.0, s.get("min"));
        assertEquals(10.0, s.get("max"));
        assertEquals(0.667, s.get("relIqr"));
        assertEquals(4.0, s.get("mean"));
        assertEquals(3.536, s.get("sd")); // écart type d'échantillon (n - 1)
        assertEquals(0, E16CostRepetitions.stats(new double[0]).get("n"));
    }
}
