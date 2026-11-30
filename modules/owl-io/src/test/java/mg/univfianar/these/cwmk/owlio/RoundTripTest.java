package mg.univfianar.these.cwmk.owlio;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.RoundTrip.AxiomRow;
import mg.univfianar.these.cwmk.owlio.RoundTrip.Entailed;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.semanticweb.owlapi.apibinding.OWLManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.4 (proposition 4.5 (i)) : l'aller-retour OWL 2 → couche Knowledge (XMI) → OWL 2 préserve
 * logiquement les axiomes de F_K ; les constructions hors F_K sont perdues et signalées.
 */
@Tag("prop-4.5")
@Tag("E1.4")
class RoundTripTest {

    @TempDir
    static Path dir;

    private static RoundTrip roundTrip;

    @BeforeAll
    static void setUp() {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>(layer.knowledge());
        metamodel.add(0, layer.cwm());
        roundTrip = new RoundTrip(new CwmObjects(layer.cwm(), layer.knowledge()), metamodel);
    }

    @Test
    void caseStudyOntologyShouldBeLogicallyPreserved() throws Exception {
        RoundTrip.Report r = roundTrip.run(OntologyFiles.load(ProjectRoot.locate().resolve("spec/ontologie-cas-etude.ofn")),
                dir.resolve("cas-etude.xmi"));
        r.rows().stream().filter(x -> !x.syntactic()).forEach(x ->
                System.out.println("[E1.4] cas d'étude, non identique : " + x.status() + " " + x.axiom() + " → " + x.entailed()));
        assertTrue(r.resultConsistent());
        assertTrue(r.rows().stream().filter(AxiomRow::logical).allMatch(x -> x.entailed() == Entailed.YES),
                "every logical axiom of the case study must be entailed after the round trip");
        assertEquals(0, r.reverseNotEntailed(), "no axiom added: " + r.reverseExtra());
    }

    @Test
    void syntheticCorpusShouldMatchTheChapterClassification() throws Exception {
        Map<String, List<String>> byCategory = new java.util.LinkedHashMap<>();
        List<String> mismatches = new ArrayList<>();
        for (SyntheticCorpus.Case c : SyntheticCorpus.build(OWLManager.createOWLOntologyManager())) {
            RoundTrip.Report r = roundTrip.run(c.ontology(), dir.resolve(c.id() + ".xmi"));
            AxiomRow probe = r.rows().stream().filter(x -> x.axiom().equals(c.probe().toString())).findFirst().orElseThrow();
            String line = c.id() + " " + c.construct() + " : " + probe.status() + " syn=" + probe.syntactic()
                    + " log=" + probe.entailed() + (probe.reason().isEmpty() ? "" : " (" + probe.reason() + ")");
            System.out.println("[E1.4] [" + c.category() + "] " + line);
            byCategory.computeIfAbsent(c.category(), k -> new ArrayList<>()).add(line);
            boolean preserved = probe.logical() ? probe.entailed() == Entailed.YES : probe.syntactic();
            switch (c.category()) {
                case "F_K", "ajout D-12" -> {
                    if (!probe.syntactic() || !preserved) {
                        mismatches.add(line);
                    }
                }
                case "réécrit" -> {
                    if (!preserved) {
                        mismatches.add(line);
                    }
                }
                default -> {
                    // hors F_K, non classé : perte attendue, l'axiome n'est pas reproduit à l'identique
                    if (probe.syntactic()) {
                        mismatches.add(line);
                    }
                }
            }
            assertEquals(0, r.reverseNotEntailed(), c.id() + " adds axioms: " + r.reverseExtra());
        }
        assertEquals("", mismatches.stream().collect(Collectors.joining("\n")));
    }
}
