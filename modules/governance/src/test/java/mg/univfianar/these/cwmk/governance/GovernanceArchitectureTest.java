package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proposition 6.1 (sûreté) et proposition 6.3 (ii) : le module governance n'a accès ni au raisonneur ni au service de
 * réinjection ni aux stratégies ; il ne peut donc ni appeler le raisonneur pendant l'évaluation, ni modifier O^e, un
 * statut ou une décision de réinjection.
 */
class GovernanceArchitectureTest {

    private static final List<String> FORBIDDEN = List.of("org.semanticweb", "uk.ac.manchester", "openllet",
            "mg.univfianar.these.cwmk.reinjection", "mg.univfianar.these.cwmk.strategies");

    @Test
    @Tag("prop-6.1")
    @Tag("prop-6.3")
    void noReasonerNoReinjectionNoStrategyInGovernance() throws Exception {
        Path module = ProjectRoot.locate().resolve("modules/governance");
        String pom = Files.readString(module.resolve("pom.xml"), StandardCharsets.UTF_8);
        for (String artifact : List.of("owlapi", "hermit", "openllet", "cwmk-reinjection", "cwmk-strategies")) {
            assertFalse(pom.toLowerCase().contains(artifact), "pom.xml dépend de " + artifact);
        }
        try (Stream<Path> files = Files.walk(module.resolve("src/main/java"))) {
            for (Path p : files.filter(x -> x.toString().endsWith(".java")).toList()) {
                String text = Files.readString(p, StandardCharsets.UTF_8);
                for (String f : FORBIDDEN) {
                    assertFalse(text.contains("import " + f), p + " importe " + f);
                }
            }
        }
    }

    @Test
    @Tag("prop-6.1")
    void controllerWritesOnlyConfigurationAndDecisions() {
        assertTrue(GovernanceStore.WRITABLE_BY_CONTROLLER.containsAll(List.of("LearningConfiguration",
                "GovernanceDecision")));
        for (String forbidden : List.of("ReinjectionDecision", "AcquiredKnowledge", "ReinjectionPolicy", "LearningStrategy",
                "GovernancePolicy")) {
            assertFalse(GovernanceStore.WRITABLE_BY_CONTROLLER.contains(forbidden), forbidden);
        }
    }
}
