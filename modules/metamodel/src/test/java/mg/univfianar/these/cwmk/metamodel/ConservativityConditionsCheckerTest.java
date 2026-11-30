package mg.univfianar.these.cwmk.metamodel;

import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Condition;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Verdict;
import mg.univfianar.these.cwmk.metamodel.ConservativityMutations.Outcome;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.1 : le CWM étendu par la couche Knowledge satisfait (S1)–(S4) (proposition 4.2,
 * corollaire 4.3), et le vérificateur détecte une violation injectée de chaque condition.
 */
@Tag("prop-4.2")
@Tag("cor-4.3")
@Tag("E1.1")
class ConservativityConditionsCheckerTest {

    private static EPackage baseCwm;
    private static KnowledgeMetamodel.Layer layer;
    private static List<OclContexts.Invariant> invariants;

    @BeforeAll
    static void load() throws IOException {
        baseCwm = new MetamodelLoader().loadCwm(); // chargé indépendamment du référentiel étendu
        layer = KnowledgeMetamodel.load();
        invariants = OclContexts.parse(Files.readString(
                ProjectRoot.locate().resolve("spec/knowledge-layer.ocl"), StandardCharsets.UTF_8));
    }

    @Test
    void specificationShouldDeclareTheSevenInvariantsOfCodes41To47() {
        assertEquals(List.of("roleSimple", "partition", "confianceBornee", "bienType", "bienType", "bienType", "sourceTracee"),
                invariants.stream().map(OclContexts.Invariant::name).toList());
    }

    @Test
    void knowledgeLayerShouldSatisfyS1ToS4() {
        Report report = new ConservativityConditionsChecker().check(baseCwm, layer.cwm(), layer.knowledge(), invariants);
        for (Condition c : Condition.values()) {
            assertEquals(Verdict.SATISFIED, report.verdict(c), c + " : " + report.conditions().get(c).findings());
        }
        assertTrue(report.conservative());
        assertEquals(List.of(), report.classesNotUnderAnnotatedElement());
        // Une seule généralisation vers le CWM : AnnotatedElement ≺ ModelElement.
        assertEquals(List.of("CoreExtension::AnnotatedElement ≺ CWM::Core::ModelElement"),
                report.linksToCwm().stream().filter(l -> l.kind().equals("generalization"))
                        .map(l -> l.from() + " ≺ " + l.to()).toList());
        assertTrue(report.linksToCwm().stream().noneMatch(ConservativityConditionsChecker.CwmLink::bidirectional));
    }

    @Test
    void everyMutationShouldBeDetectedAndControlsAccepted() {
        List<Outcome> outcomes = ConservativityMutations.run(baseCwm, layer.cwm(), layer.knowledge(), invariants);
        String details = outcomes.stream().map(o -> o.id() + " " + o.verdicts()).collect(Collectors.joining("\n"));
        assertTrue(outcomes.stream().allMatch(Outcome::asExpected), details);
        // Protocole E1.1 : 4 mutations (une par condition), 4 détections.
        assertEquals(4, outcomes.stream()
                .filter(o -> List.of("M1", "M2", "M3", "M4").contains(o.id()))
                .filter(o -> o.verdicts().get(o.target()) == Verdict.VIOLATED).count());
    }

    @Test
    void mutationsShouldNotAlterTheLoadedLayer() {
        ConservativityMutations.run(baseCwm, layer.cwm(), layer.knowledge(), invariants);
        Report report = new ConservativityConditionsChecker().check(baseCwm, layer.cwm(), layer.knowledge(), invariants);
        assertTrue(report.conservative());
    }

    @Test
    void unknownOclContextShouldLeaveS4Undetermined() {
        Report report = new ConservativityConditionsChecker().check(baseCwm, layer.cwm(), layer.knowledge(),
                List.of(new OclContexts.Invariant("OLAP::Dimension", "x")));
        assertEquals(Verdict.UNDETERMINED, report.verdict(Condition.S4));
    }
}
