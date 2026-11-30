package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * D5-34 : {@code MLModel.produces} écrit comme le prototype l'applique, sur le catalogue réel (config/strategies-e3.json). Sous le lot
 * R, les modèles de base s1 portent aussi {@code statistical} (L1 d'E4G2, D5-21) ; les modèles de base s6 portent {@code assertion}
 * au lieu de {@code logical} (P7, tableau de C5-2 ; décision de l'auteur du 08/11/2026) ; les autres ne changent pas. Le test échoue
 * si l'une de ces valeurs manque, ou si {@code statistical} est ajouté hors du lot R.
 */
@Tag("d5-34")
@Tag("c5-2")
class G2ProducesTraceTest {

    static final Path ROOT = ProjectRoot.locate();

    /** Modèles décrits comme E3Phase0DryRun.describe (famille produite de la configuration), sur le métamodèle de la génération 2. */
    static Map<String, EObject> models(JsonNode config, List<String> order) {
        String saved = System.getProperty("g2.traces");
        System.setProperty("g2.traces", "true");
        try {
            LearningMetamodel.Extended mm = GovernanceMetamodel.load();
            CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
            Map<String, EObject> out = new LinkedHashMap<>();
            for (String id : order) {
                JsonNode d = config.path(id).path("description");
                EObject m = f.create("Learning::" + d.path("metaclasse").asText(), id);
                EEnum family = (EEnum) m.eClass().getEStructuralFeature("produces").getEType();
                d.path("produces").forEach(p -> CwmObjects.add(m, "produces", family.getEEnumLiteral(p.asText()).getInstance()));
                out.put(id, m);
            }
            return out;
        } finally {
            if (saved == null) {
                System.clearProperty("g2.traces");
            } else {
                System.setProperty("g2.traces", saved);
            }
        }
    }

    static List<String> produces(EObject m) {
        return ((List<?>) CwmObjects.get(m, "produces")).stream().map(Object::toString).toList();
    }

    @Test
    void producesFollowsWhatThePrototypeApplies() throws Exception {
        JsonNode config = E3Phase0DryRun.config(ROOT);
        List<String> order = new ArrayList<>();
        config.path("ordre").forEach(n -> order.add(n.asText()));
        for (boolean lotR : List.of(true, false)) {
            Map<String, EObject> models = models(config, order);
            Map<String, List<String>> before = new LinkedHashMap<>();
            models.forEach((id, m) -> before.put(id, produces(m)));
            E3Run.traceProduces(models, config, order, lotR);
            for (String id : order) {
                String base = config.path(id).path("base").asText(id);
                List<String> expected = switch (base) {
                    case "s1" -> lotR ? List.of("logical", "statistical") : List.of("logical");
                    case "s6" -> List.of("assertion");
                    default -> before.get(id);
                };
                assertEquals(expected, produces(models.get(id)), id + (lotR ? " sous le lot R" : " sans le lot R"));
            }
            assertEquals(List.of("logical"), before.get("s6a"), "famille déclarée d'avant : logical");
        }
    }
}
