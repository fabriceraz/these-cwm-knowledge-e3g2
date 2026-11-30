package mg.univfianar.these.cwmk.learning;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Codes 5.1 à 5.4 : tous les cas sont conformes à l'attendu du chapitre sur la version corrigée ;
 * sur la version adaptée (noms seuls), le cas L1 de rejetJustifie s'en écarte (D2-7), et l'invariant d'unicité,
 * absent de la spécification (D2-11), n'a pas de version adaptée.
 */
@Tag("codes-5.1-5.4")
class LearningInvariantCasesTest {

    @Test
    void casesMatchTheChapter() throws Exception {
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        String spec = Files.readString(ProjectRoot.locate().resolve("spec/learning-reinjection.ocl"), StandardCharsets.UTF_8);
        LearningInvariants invariants = new LearningInvariants(spec, mm.cwm(), mm.addedPackages());
        List<LearningInvariantCases.Result> results =
                LearningInvariantCases.run(invariants, new CwmObjects(mm.cwm(), mm.addedPackages()));
        results.forEach(r -> System.out.println(r.c().invariant() + " " + r.c().id() + " attendu " + r.c().expected()
                + " adapté " + r.adapted() + " corrigé " + r.corrected()));
        assertEquals(List.of(), results.stream().filter(r -> !r.correctedAsExpected())
                .map(r -> r.c().invariant() + "/" + r.c().id()).toList());
        assertEquals(List.of("code-5.2/uniteStatistique/L2", "code-5.3/decisionUnique/P1", "code-5.3/decisionUnique/N1", "code-5.3/decisionUnique/L1",
                        "code-5.3/rejetJustifie/L1"), results.stream().filter(r -> !r.adaptedAsExpected())
                .map(r -> r.c().invariant() + "/" + r.c().id()).toList());
    }
}
