package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.governance.GovernanceParameters;
import mg.univfianar.these.cwmk.governance.GovernanceStore;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceImpl;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * D5-28 : la clé « e3g2 » de config/g2.json (pilote de réglage d'E3G2 sur 2013, décision de l'auteur du 08/11/2026, « Oui, clé
 * propre ») n'est lue que sous le lot G. Sous le lot G, ses coûts (a_L, a_V, a_J, coûts a priori, budget) arrivent dans la politique de
 * gouvernance écrite par GovernanceStore ; sans lui, ce sont ceux d'avant (a_L, a_V, a_J de G2.5 ; budget d'E3). Le budget attendu est
 * celui de results/G2/E3G2-reglage-maintenance.json (terme de maintenance mesuré sous M4, D5-29). Les autres valeurs attendues
 * sont lues dans results/G2/E3G2-reglage.json, source indépendante de config/g2.json. Le test échoue si E3Run lit la clé hors du lot G,
 * l'ignore sous le lot G, ou accepte une configuration sans elle sous le lot G.
 */
@Tag("c6-1")
@Tag("c6-2")
@Tag("d5-28")
class G2CostKeyTest {

    static final Path ROOT = ProjectRoot.locate();

    static JsonNode json(String path) throws Exception {
        return new ObjectMapper().readTree(ROOT.resolve(path).toFile());
    }

    static List<String> order() throws Exception {
        List<String> order = new ArrayList<>();
        E3Phase0DryRun.config(ROOT).path("ordre").forEach(n -> order.add(n.asText()));
        return order;
    }

    /**
     * Politique de gouvernance écrite par GovernanceStore, comme dans E3Run (setup puis setupG2), sans catalogue, sur le métamodèle de
     * la génération 2 (g2.traces, que les lots exigent) ; la propriété est rendue à sa valeur d'avant.
     */
    static EObject governancePolicy(double budget, double[] costCoefficients) throws Exception {
        String saved = System.getProperty("g2.traces");
        System.setProperty("g2.traces", "true");
        try {
            LearningMetamodel.Extended mm = GovernanceMetamodel.load();
            CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
            Resource r = new XMIResourceImpl();
            GovernanceStore store = new GovernanceStore(f, r);
            GovernanceParameters gp = E3Run.parameters(E3Run.governanceConfig(ROOT), budget);
            store.setup(gp, List.of(), Map.of(), List.of(new GovernanceStore.PolicyParams(null, 0.5, 0.85, 2, 3)), List.of());
            store.setupG2(3, 0.3, costCoefficients, List.of(), Map.of());
            return r.getContents().stream().filter(o -> o.eClass().getName().equals("GovernancePolicy")).findFirst().orElseThrow();
        } finally {
            if (saved == null) {
                System.clearProperty("g2.traces");
            } else {
                System.setProperty("g2.traces", saved);
            }
        }
    }

    static float get(EObject o, String feature) {
        return (Float) o.eGet(o.eClass().getEStructuralFeature(feature));
    }

    @Test
    void underLotGTheE3G2CostsReachTheGovernancePolicy() throws Exception {
        JsonNode g2 = E3Run.g2Config(ROOT);
        JsonNode proposed = json("results/G2/E3G2-reglage.json").path("propose");
        List<String> order = order();
        Map<String, Double> apriori = E3Run.aprioriCosts(ROOT, order);
        double budget = E3Run.lotGCosts(g2, order, apriori);
        for (String id : order) {
            assertEquals(proposed.path("coutAPriori").path(id).asDouble(), apriori.get(id), 0.0, id);
        }
        double expectedBudget = json("results/G2/E3G2-reglage-maintenance.json").path("budget").asDouble();  // D5-29
        assertEquals(expectedBudget, budget, 0.0);
        EObject policy = governancePolicy(budget, E3Run.costCoefficients(g2, true));
        assertEquals((float) proposed.path("coutApprentissage").asDouble(), get(policy, "costLearning"));
        assertEquals((float) proposed.path("coutTest").asDouble(), get(policy, "costTest"));
        assertEquals((float) proposed.path("coutJustification").asDouble(), get(policy, "costJustification"));
        assertEquals((float) expectedBudget, get(policy, "budget"));
    }

    @Test
    void withoutLotGTheCostsOfBeforeStay() throws Exception {
        JsonNode g2 = E3Run.g2Config(ROOT);
        JsonNode reglage = json("results/G2/E3G2-reglage.json");
        JsonNode before = reglage.path("actuel");  // valeurs de config/g2.json avant la clé e3g2 (G2.5)
        List<String> order = order();
        // Sans le lot G, E3Run garde le budget d'E3 : part du budget × somme des coûts a priori de la phase 0 (aucune lecture de g2.json).
        Map<String, Double> apriori = E3Run.aprioriCosts(ROOT, order);
        double budget = E3Run.governanceConfig(ROOT).path("budgetPart").asDouble()
                * apriori.values().stream().mapToDouble(Double::doubleValue).sum();
        EObject policy = governancePolicy(budget, E3Run.costCoefficients(g2, false));
        assertEquals((float) before.path("coutApprentissage").asDouble(), get(policy, "costLearning"));
        assertEquals((float) before.path("coutTest").asDouble(), get(policy, "costTest"));
        assertEquals((float) before.path("coutJustification").asDouble(), get(policy, "costJustification"));
        assertEquals((float) budget, get(policy, "budget"));
        assertNotEquals((float) reglage.path("propose").path("coutTest").asDouble(), get(policy, "costTest"));
        assertNotEquals((float) json("results/G2/E3G2-reglage-maintenance.json").path("budget").asDouble(), get(policy, "budget"));
        // Les clés de G2.5 n'ont pas bougé dans config/g2.json.
        assertEquals(before.path("budget").asDouble(), g2.path("budget").asDouble(), 0.0);
        assertEquals(before.path("coutAPriori"), g2.path("coutAPriori"));
        // Hors des lots de la génération 2 (E3) : coefficients nuls, comme avant.
        assertEquals(List.of(0.0, 0.0, 0.0), java.util.Arrays.stream(E3Run.costCoefficients(null, false)).boxed().toList());
    }

    @Test
    void lotGWithoutTheKeyIsRefused() throws Exception {
        ObjectNode g2 = (ObjectNode) E3Run.g2Config(ROOT);
        ObjectNode partial = g2.deepCopy();
        ((ObjectNode) partial.path("e3g2").path("coutAPriori")).remove("s6b");
        assertThrows(IllegalStateException.class, () -> E3Run.lotGCosts(partial, order(), new java.util.HashMap<>()));
        g2.remove("e3g2");
        assertThrows(IllegalStateException.class, () -> E3Run.costCoefficients(g2, true));
        assertThrows(IllegalStateException.class, () -> E3Run.lotGCosts(g2, order(), new java.util.HashMap<>()));
        assertEquals(g2.path("coutTest").asDouble(), E3Run.costCoefficients(g2, false)[1], 0.0);
    }
}
