package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.5 : comparaison au tableau 4.8, et aller-retour K→MD→K sur F_MD (proposition 4.5 (ii)) :
 * axiomes préservés, aucun symbole nouveau au second passage, aucune structure pour les axiomes
 * hors F_MD.
 */
@Tag("prop-4.5")
@Tag("tab-4.7")
@Tag("tab-4.8")
@Tag("E1.5")
class FmdRoundTripTest {

    private static CaseStudy.Setup setup;
    private static TransfoContext pass1;
    private static FmdRoundTrip.Report report;
    private static List<Table48.Row> table;

    static final Md2k.Config CONFIG = new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false);

    @BeforeAll
    static void run() throws Exception {
        setup = CaseStudy.load(ProjectRoot.locate());
        pass1 = new TransfoContext(setup.objects(), CaseStudy.SCHEMA_NS, "schéma CWM", "2026-10-22T00:00:00Z",
                setup.alignment(), setup.existingRoots());
        new Md2k(pass1, CONFIG).run(setup.cwmRoots());
        new AlignmentDegrees(setup.oeOwl()).apply(pass1);
        table = Table48.compare(setup, pass1);
        table.forEach(r -> System.out.println("[E1.5] 4.8/" + r.id() + " " + (r.match() ? "OK " : "DIFF ") + r.observed()));

        FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(setup.objects(), pass1, CaseStudy.SCHEMA_NS);
        EObject evaluation = b.sym(setup.relational().tables().get("Evaluation"));
        EObject idEval = b.sym(setup.relational().columns().get("Evaluation.id_eval"));
        EObject note = b.sym(setup.relational().columns().get("Evaluation.note"));
        EObject concerne = b.entity("Ontology::ObjectProperty", CaseStudy.SCHEMA_NS + "concerne");
        EObject module = b.entity("Ontology::AtomicClass", CaseStudy.EDU + "Module");
        b.subClassOf("F1", "K1", b.thing(), b.all(idEval, b.facetRange("integer", "minInclusive", "1")))
                .disjoint("F2", "K2", evaluation, module)
                .subClassOf("F3", "K3", evaluation, b.maxOne(concerne))
                .hasKey("F4", "K4", evaluation, note)
                .subClassOf("F5", "K5", evaluation, b.some(note, b.datatype("decimal")))
                .subClassOf("F6", "K6", b.newClass(CaseStudy.EDU + "ModuleARisque"), module)
                .subClassOf("H1", "hors F_MD", evaluation, b.all(concerne, b.entity("Ontology::AtomicClass", CaseStudy.EDU + "EtudiantActif")))
                .subClassOf("H2", "hors F_MD", b.entity("Ontology::AtomicClass", CaseStudy.EDU + "EvaluationEchouee"),
                        b.entity("Ontology::AtomicClass", CaseStudy.EDU + "Evaluation"));
        List<EObject> existing = new ArrayList<>(setup.existingRoots());
        existing.addAll(pass1.roots());
        existing.addAll(b.roots());
        report = FmdRoundTrip.run(setup.objects(), setup.cwmRoots(), existing, b, setup.alignment(), CONFIG,
                CaseStudy.SCHEMA_NS, "2026-10-22T00:00:00Z");
        report.axioms().forEach(a -> System.out.println("[E1.5] " + a.id() + " [" + a.expected() + "] " + a.appliedRule()
                + " : " + a.k2md() + " → " + a.preservedAfterRoundTrip()));
        System.out.println("[E1.5] objets CWM " + report.cwmObjectsBefore() + " / " + report.cwmObjectsAfterOutsideFmd()
                + " / " + report.cwmObjectsAfterFmd() + " ; symboles nouveaux au second passage : " + report.secondPassNewSymbols());
    }

    @Test
    void table48ShouldMatchExceptTheInverseProperty() {
        assertEquals("4b", table.stream().filter(r -> !r.match()).map(Table48.Row::id).collect(Collectors.joining(",")));
    }

    @Test
    void everyFmdAxiomShouldBeTranslatedByItsRuleAndPreserved() {
        for (FmdRoundTrip.AxiomResult a : report.axioms()) {
            if (a.expected().startsWith("hors")) {
                assertEquals("aucune", a.appliedRule(), a.id());
            } else {
                assertEquals(a.expected(), a.appliedRule(), a.id());
                assertTrue(a.preservedAfterRoundTrip().startsWith("oui"), a.id() + " : " + a.preservedAfterRoundTrip());
            }
        }
    }

    @Test
    void outsideFmdShouldLeaveTheCwmModelUnchangedAndSecondPassShouldCreateNoSymbol() {
        assertEquals(report.cwmObjectsBefore(), report.cwmObjectsAfterOutsideFmd());
        assertTrue(report.cwmObjectsAfterFmd() > report.cwmObjectsAfterOutsideFmd());
        assertEquals(0, report.secondPassNewSymbols());
    }
}
