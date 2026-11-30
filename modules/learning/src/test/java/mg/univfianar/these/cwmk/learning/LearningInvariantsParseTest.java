package mg.univfianar.these.cwmk.learning;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Les six invariants des codes 5.1 à 5.4 s'analysent après adaptation des noms (section 5.4.5). */
@Tag("codes-5.1-5.4")
class LearningInvariantsParseTest {

    @Test
    void sixInvariantsParseOnceNamesAreAdapted() throws Exception {
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        String spec = Files.readString(ProjectRoot.locate().resolve("spec/learning-reinjection.ocl"), StandardCharsets.UTF_8);
        LearningInvariants invariants = new LearningInvariants(spec, mm.cwm(), mm.addedPackages());
        assertEquals(List.of("code-5.1/strategieApprentissage", "code-5.2/uniteStatistique", "code-5.3/statutCourant",
                        "code-5.3/rejetJustifie", "code-5.4/supportConfirme", "code-5.4/propositionPortee",
                        "code-5.3/decisionUnique"),
                invariants.invariants().stream().map(LearningInvariants.Invariant::id).toList());
        for (LearningInvariants.Invariant inv : invariants.invariants()) {
            System.out.println(inv.id() + " " + inv.parseErrors());
            if (!inv.name().equals("decisionUnique")) {
                assertNull(inv.parseErrors().get(Variant.ADAPTED), inv.id());
            }
            assertNull(inv.parseErrors().get(Variant.CORRECTED), inv.id());
        }
    }
}
