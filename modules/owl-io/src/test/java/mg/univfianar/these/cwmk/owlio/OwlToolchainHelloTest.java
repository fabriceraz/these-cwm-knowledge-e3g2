package mg.univfianar.these.cwmk.owlio;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owl.explanation.api.Explanation;
import org.semanticweb.owl.explanation.api.ExplanationGenerator;
import org.semanticweb.owl.explanation.api.ExplanationGeneratorFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.FunctionalSyntaxDocumentFormat;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0 — briques OWL : l'OWL API lit l'ontologie du cas d'étude
 * (spec/ontologie-cas-etude.ofn), HermiT raisonne, owlexplanation calcule
 * une justification.
 */
@Tag("phase-0")
class OwlToolchainHelloTest {

    static final String NS = "http://fianarantsoa.mg/these/education#";

    static Path caseStudyOntology() {
        Path file = ProjectRoot.locate().resolve("spec/ontologie-cas-etude.ofn");
        assertTrue(Files.isRegularFile(file), "Missing " + file.toAbsolutePath());
        return file;
    }

    @Test
    void caseStudyOntologyShouldParseInFunctionalSyntax() throws Exception {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLOntology ontology = OntologyFiles.load(manager, caseStudyOntology());

        assertInstanceOf(FunctionalSyntaxDocumentFormat.class, manager.getOntologyFormat(ontology));
        // 22 déclarations ; 11 axiomes de TBox (exemple 2.1 : 3, alpha1, 3 ajouts, alpha3, beta1-beta3) ; 5 d'ABox.
        assertEquals(22, ontology.getAxiomCount(AxiomType.DECLARATION));
        assertEquals(16, ontology.getLogicalAxiomCount());
        assertEquals(38, ontology.getAxiomCount());
    }

    @Test
    void hermitShouldFindTheCaseStudyConsistentAndCoherent() throws Exception {
        OWLOntology ontology = OntologyFiles.load(caseStudyOntology());
        OWLReasoner reasoner = new ReasonerFactory().createReasoner(ontology);
        try {
            assertTrue(reasoner.isConsistent());
            assertEquals(0, reasoner.getUnsatisfiableClasses().getEntitiesMinusBottom().size());
        } finally {
            reasoner.dispose();
        }
    }

    @Test
    void owlexplanationShouldComputeAMinimalJustification() {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLDataFactory df = manager.getOWLDataFactory();
        OWLClass a = df.getOWLClass(IRI.create(NS + "A"));
        OWLClass b = df.getOWLClass(IRI.create(NS + "B"));
        OWLClass c = df.getOWLClass(IRI.create(NS + "C"));
        OWLClass d = df.getOWLClass(IRI.create(NS + "D"));
        Set<OWLAxiom> axioms = Set.of(df.getOWLSubClassOfAxiom(a, b), df.getOWLSubClassOfAxiom(b, c),
                df.getOWLSubClassOfAxiom(d, c));

        ExplanationGeneratorFactory<OWLAxiom> factory = Justifications.factory(new ReasonerFactory());
        ExplanationGenerator<OWLAxiom> generator = factory.createExplanationGenerator(axioms);
        Set<Explanation<OWLAxiom>> explanations = generator.getExplanations(df.getOWLSubClassOfAxiom(a, c), 5);

        assertEquals(1, explanations.size());
        assertEquals(Set.of(df.getOWLSubClassOfAxiom(a, b), df.getOWLSubClassOfAxiom(b, c)),
                explanations.iterator().next().getAxioms());
    }
}
