package mg.univfianar.these.cwmk.ocl;

import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.3 (section 4.4, codes 4.1 à 4.7) : les sept invariants de spec/knowledge-layer.ocl
 * sont relevés et analysés par Eclipse OCL sur le CWM étendu.
 */
@Tag("sec-4.4")
@Tag("E1.3")
class KnowledgeInvariantsParseTest {

    private static KnowledgeInvariants invariants;

    @BeforeAll
    static void load() throws Exception {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        invariants = new KnowledgeInvariants(Files.readString(ProjectRoot.locate().resolve("spec/knowledge-layer.ocl"),
                StandardCharsets.UTF_8), layer.cwm(), layer.knowledge());
        for (KnowledgeInvariants.Invariant i : invariants.invariants()) {
            System.out.println("[E1.3] " + i.id() + " " + i.parseErrors() + " " + i.rewrites());
        }
    }

    @Test
    void shouldFindTheSevenCodes() {
        assertEquals(List.of("4.1", "4.2", "4.3", "4.4", "4.5", "4.6", "4.7"),
                invariants.invariants().stream().map(KnowledgeInvariants.Invariant::code).toList());
    }

    @Test
    void everyInvariantShouldBeUsableAfterNameAdaptations() {
        for (KnowledgeInvariants.Variant v : List.of(KnowledgeInvariants.Variant.ADAPTED, KnowledgeInvariants.Variant.CORRECTED)) {
            assertTrue(invariants.invariants().stream().allMatch(i -> i.usable(v)), v.name());
        }
    }
}
