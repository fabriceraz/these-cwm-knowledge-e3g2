package mg.univfianar.these.cwmk.governance;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lots V et G de spec/corrections-g2.md : utilité à validation différée (C6-7) et maintenance imputée au budget (C6-2). */
class G2ControllerTest {

    private static GovernanceParameters params(double budget) {
        return new GovernanceParameters(0.35, 0.25, 0.25, 0.15, budget, 0.6, 0.5, 0.02, 0.9, 0.6, 2, 1.0, 0.01, 0.08, 0.15,
                0.05, 0.4, 3, 3, 4, 3, 2, 0, List.of("A", "B", "C"));
    }

    private static List<Controller.Strategy> catalogue() {
        return List.of(new Controller.Strategy("s1", 0.25), new Controller.Strategy("s2", 0.45),
                new Controller.Strategy("s3", 0.10), new Controller.Strategy("s4", 0.40));
    }

    private interface Hook {
        void before(Controller c, int t);
    }

    private static List<Controller.Decision> run(Controller c, Hook hook) {
        Random r = new Random(11);
        List<Controller.Decision> out = new ArrayList<>();
        for (int t = 1; t <= 15; t++) {
            Map<String, Observation> obs = new LinkedHashMap<>();
            for (String s : c.currentStrategies()) {
                obs.put(s, new Observation(10, r.nextInt(5), Set.of("x" + r.nextInt(3)), Set.of("A"), 0.3, null, null));
            }
            hook.before(c, t);
            out.add(c.decide(obs, Map.of("pi:A", r.nextDouble()), r.nextDouble() * 0.1, r.nextDouble()));
        }
        return out;
    }

    @Test
    @Tag("c6-7")
    void zeroShareGivesTheCurrentIndexWhateverIsReceived() {
        Controller on = new Controller(params(0.8), catalogue());
        on.useValidity(0);
        List<Controller.Decision> with = run(on, (c, t) -> c.observeValidity(Map.of("s1", 0.9, "s2", 0.1)));
        assertEquals(run(new Controller(params(0.8), catalogue()), (c, t) -> { }), with);
    }

    @Test
    @Tag("c6-7")
    void validityChangesTheIndexOnceReceivedAndNotBefore() {
        Controller on = new Controller(params(0.8), catalogue());
        on.useValidity(0.5);
        List<Controller.Decision> with = run(on, (c, t) -> c.observeValidity(t > 3 ? Map.of("s1", 0.0, "s3", 1.0) : Map.of()));
        List<Controller.Decision> without = run(new Controller(params(0.8), catalogue()), (c, t) -> { });
        assertEquals(without.subList(0, 3), with.subList(0, 3), "aucun retour avant t = 4");
        assertNotEquals(without.get(14).scores(), with.get(14).scores());
    }

    @Test
    @Tag("c6-7")
    void validityStatisticsAreDiscountedWithTheDecisionFactor() {
        Controller c = new Controller(params(0.8), catalogue());
        c.useValidity(0.5);
        run(c, (x, t) -> x.observeValidity(t == 1 ? Map.of("s1", 0.5) : Map.of()));
        double[] s1 = c.validityStatistics().get("s1");
        assertTrue(s1[0] > 0 && s1[0] < 1);
        assertEquals(0.5, s1[1] / s1[0], 1e-9);
    }

    @Test
    @Tag("c6-2")
    void maintenanceReducesTheBudgetOfTheSelection() {
        Controller c = new Controller(params(0.8), catalogue());
        c.useMaintenance();
        List<Controller.Decision> with = run(c, (x, t) -> x.observeMaintenance(0.7));
        List<Controller.Decision> without = run(new Controller(params(0.8), catalogue()), (x, t) -> { });
        assertEquals(1, with.get(14).next().size(), "il ne reste que la première stratégie");
        assertTrue(without.get(14).next().size() > 1);
    }
}
