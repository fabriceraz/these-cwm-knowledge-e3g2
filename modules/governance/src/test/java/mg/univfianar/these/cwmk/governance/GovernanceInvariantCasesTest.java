package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Codes 6.1 et 6.2 : analyse des invariants et verdicts des cas positifs, négatifs et limites (version corrigée). */
class GovernanceInvariantCasesTest {

    private static GovernanceInvariants invariants(LearningMetamodel.Extended mm) throws Exception {
        String spec = Files.readString(ProjectRoot.locate().resolve("spec/gouvernance.ocl"), StandardCharsets.UTF_8);
        return new GovernanceInvariants(spec, mm.cwm(), mm.addedPackages());
    }

    @Test
    @Tag("code-6.1")
    @Tag("code-6.2")
    void sevenInvariantsParseAsWritten() throws Exception {
        GovernanceInvariants inv = invariants(GovernanceMetamodel.load());
        assertEquals(7, inv.invariants().size());
        inv.invariants().forEach(i -> assertTrue(i.parsedAsWritten(), i.id() + " : " + i.parseErrors()));
    }

    @Test
    @Tag("code-6.1")
    @Tag("code-6.2")
    void correctedInvariantsGiveTheExpectedVerdicts() throws Exception {
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<GovernanceInvariantCases.Result> results = GovernanceInvariantCases.run(invariants(mm),
                new CwmObjects(mm.cwm(), mm.addedPackages()));
        for (GovernanceInvariantCases.Result r : results) {
            assertTrue(r.correctedAsExpected(), r.c().invariant() + " " + r.c().id() + " : attendu " + r.c().expected()
                    + ", obtenu " + r.corrected());
        }
    }
}
