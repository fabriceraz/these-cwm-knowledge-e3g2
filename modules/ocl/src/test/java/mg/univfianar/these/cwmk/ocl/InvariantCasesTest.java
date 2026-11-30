package mg.univfianar.these.cwmk.ocl;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.InvariantCases.Result;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.3 (codes 4.1 à 4.7) : les cas positifs sont acceptés et les négatifs rejetés par les
 * invariants de la spécification (noms adaptés). Les cas limites (L) confrontent les invariants
 * à la définition 4.4 et aux tableaux 4.6 et 4.8 ; leurs verdicts sont des résultats de
 * l'expérience (results/E1.3-invariants.csv, DEVIATIONS.md D-21 à D-24).
 */
@Tag("sec-4.4")
@Tag("E1.3")
class InvariantCasesTest {

    private static List<Result> results;

    @BeforeAll
    static void run() throws Exception {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        KnowledgeInvariants invariants = new KnowledgeInvariants(Files.readString(
                ProjectRoot.locate().resolve("spec/knowledge-layer.ocl"), StandardCharsets.UTF_8),
                layer.cwm(), layer.knowledge());
        results = InvariantCases.run(invariants, new CwmObjects(layer.cwm(), layer.knowledge()));
        results.forEach(r -> System.out.println("[E1.3] " + r.c().code() + " " + r.c().id() + " attendu="
                + r.c().expected() + " adapté=" + r.adapted() + " corrigé=" + r.corrected() + " — " + r.c().description()));
    }

    private static String mismatches(boolean corrected, boolean includeLimits) {
        return results.stream()
                .filter(r -> includeLimits || !r.c().id().startsWith("L"))
                .filter(r -> corrected ? !r.correctedAsExpected() : !r.adaptedAsExpected())
                .map(r -> r.c().code() + " " + r.c().id())
                .collect(Collectors.joining(", "));
    }

    @Test
    void positiveAndNegativeCasesShouldMatchTheSpecification() {
        assertEquals("", mismatches(false, false));
    }

    @Test
    void limitCasesShouldRevealTheDocumentedGaps() {
        assertEquals("4.1 L1, 4.1 L2, 4.4 L1, 4.5 L1, 4.5 L2, 4.5 L3, 4.5 L4, 4.6 L1", mismatches(false, true));
    }

    /** Les corrections (D-21 à D-24, D-32) ne changent aucun verdict P/N et règlent tous les cas limites. */
    @Test
    void correctedInvariantsShouldSettleEveryLimitCase() {
        assertEquals("", mismatches(true, true));
    }

    @Test
    void everyCodeShouldHaveAPositiveAndANegativeCase() {
        for (String code : List.of("4.1", "4.2", "4.3", "4.4", "4.5", "4.6", "4.7")) {
            assertTrue(results.stream().anyMatch(r -> r.c().code().equals(code) && r.c().id().startsWith("P")), code);
            assertTrue(results.stream().anyMatch(r -> r.c().code().equals(code) && r.c().id().startsWith("N")), code);
        }
    }
}
