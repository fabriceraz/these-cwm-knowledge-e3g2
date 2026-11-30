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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Algorithme 2 : initialisation, déterminisme (proposition 6.5), variation bornée des seuils (proposition 6.7). */
class ControllerTest {

    private static GovernanceParameters params(double budget, int h, int m) {
        return new GovernanceParameters(0.35, 0.25, 0.25, 0.15, budget, 0.6, 0.5, 0.02, 0.9, 0.6, 2, 1.0, 0.01, 0.08, 0.15,
                0.05, 0.4, h, 3, 4, m, Math.min(2, m), 0, List.of("A", "B", "C"));
    }

    private static List<Controller.Strategy> catalogue() {
        return List.of(new Controller.Strategy("s1", 0.25), new Controller.Strategy("s2", 0.45),
                new Controller.Strategy("s3", 0.10), new Controller.Strategy("s4", 0.40));
    }

    @Test
    @Tag("alg-6.2")
    void initialConfigurationTakesFirstStrategiesInFixedOrderUnderBudget() {
        // Indices infinis : s1 (0,25), s2 (0,45) ; s3 (0,10) tient encore ; s4 (0,40) dépasserait 1.
        assertEquals(List.of("s1", "s2", "s3"), new Controller(params(1.0, 3, 3), catalogue()).currentStrategies());
        // Au moins la première, même au-delà du budget.
        assertEquals(List.of("s1"), new Controller(params(0.01, 3, 3), catalogue()).currentStrategies());
    }

    @Test
    @Tag("prop-6.5")
    void sameInputsGiveSameDecisions() {
        List<List<Controller.Decision>> runs = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            Random r = new Random(7);
            Controller c = new Controller(params(0.8, 3, 3), catalogue());
            List<Controller.Decision> ds = new ArrayList<>();
            for (int t = 1; t <= 15; t++) {
                Map<String, Observation> obs = new LinkedHashMap<>();
                for (String s : c.currentStrategies()) {
                    obs.put(s, new Observation(10, r.nextInt(5), Set.of("x" + r.nextInt(3)), Set.of("A"), 0.3, null, null));
                }
                ds.add(c.decide(obs, Map.of("pi:A", r.nextDouble()), r.nextDouble() * 0.3, r.nextDouble()));
            }
            runs.add(ds);
        }
        assertEquals(runs.get(0), runs.get(1));
    }

    @Test
    @Tag("prop-6.5")
    void replayFromRecordedEvaluationsGivesSameDecisions() {
        Random r = new Random(13);
        Controller c = new Controller(params(0.8, 3, 3), catalogue());
        Controller replay = new Controller(params(0.8, 3, 3), catalogue());
        for (int t = 1; t <= 15; t++) {
            Map<String, Observation> obs = new LinkedHashMap<>();
            for (String s : c.currentStrategies()) {
                obs.put(s, new Observation(10, r.nextInt(5), Set.of("x" + r.nextInt(3)), Set.of("A"), 0.3, null, null));
            }
            Map<String, Double> sensor = Map.of("pi:A", r.nextDouble());
            double d = r.nextDouble() * 0.3;
            double e = r.nextDouble();
            Controller.Decision original = c.decide(obs, sensor, d, e);
            Map<String, Double> costs = new LinkedHashMap<>();
            Map<String, Set<String>> concepts = new LinkedHashMap<>();
            obs.forEach((s, o) -> {
                costs.put(s, o.cost());
                concepts.put(s, o.retainedConcepts());
            });
            assertEquals(original, replay.replay(original.evaluations(), costs, concepts, sensor, d, e));
        }
    }

    @Test
    @Tag("M3")
    void statisticalModeIgnoresOntologyAndKeepsTheta() {
        Controller c = new Controller(params(0.8, 3, 3), catalogue(), ThresholdRule.Variant.STANDARD,
                Controller.Mode.STATISTICAL);
        for (int t = 1; t <= 8; t++) {
            Map<String, Observation> obs = new LinkedHashMap<>();
            for (String s : c.currentStrategies()) {
                // Que des conflits avec la norme : une stratégie ontologique deviendrait inadmissible.
                obs.put(s, new Observation(10, 10, Set.of(), Set.of(), 0.3, null, null, 0.9));
            }
            Controller.Decision d = c.decide(obs, Map.of("pi:A", t < 5 ? 0.1 : 0.9), 0.0, 0.9);
            assertTrue(d.scores().stream().allMatch(Controller.Score::admissible));
            assertEquals(1.0, d.alarm() ? 0.0 : 1.0);
            assertEquals(d.position(), d.nextPosition());
        }
    }

    @Test
    @Tag("prop-6.7")
    void thresholdChangesAreBounded() {
        Random r = new Random(11);
        for (int c = 0; c < 500; c++) {
            int h = 1 + r.nextInt(5);
            int m = 1 + r.nextInt(5);
            ThresholdRule rule = new ThresholdRule(params(1.0, h, m));
            int t = 5 + r.nextInt(100);
            int changes = 0;
            int lastRelax = -1000;
            for (int u = 1; u <= t; u++) {
                ThresholdRule.Step s = rule.step(r.nextDouble() * 0.3, r.nextDouble());
                assertTrue(Math.abs(s.next() - s.position()) <= 1);
                if (s.next() != s.position()) {
                    changes++;
                }
                if (s.next() < s.position()) {
                    assertTrue(u - lastRelax >= h, "relâchements séparés d'au moins h cycles");
                    lastRelax = u;
                }
            }
            assertTrue(changes <= 2 * (int) Math.ceil((double) t / h) + m - 1);
        }
    }
}
