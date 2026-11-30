package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.Justifications;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owl.explanation.api.Explanation;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.7 : illustration de la section 4.6.4. Avec la hiérarchie stricte, la correspondance « décrit »
 * de α5 est en conflit (ProgrammeBidisciplinaire insatisfiable) et la justification calculée est
 * {β1, β2, β3, α5} ; avec la hiérarchie non stricte, aucun conflit.
 */
@Tag("sec-4.6.4")
@Tag("E1.7")
class IllustrationTest {

    static final Md2k.Config CONFIG = new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false);

    @Test
    void alpha5ConflictAndJustification() throws Exception {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CaseStudy.Setup s = CaseStudy.load(ProjectRoot.locate(), layer, true);
        TransfoContext ctx = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "test", "2026-10-22T00:00:00Z",
                s.alignment(), s.existingRoots());
        new Md2k(ctx, CONFIG).run(s.cwmRoots());
        List<AlignmentDegrees.Verdict> conflicts = new AlignmentDegrees(s.oeOwl()).apply(ctx).values().stream()
                .filter(v -> v.degree().equals("conflict")).toList();
        assertEquals(1, conflicts.size());
        assertEquals(List.of(CaseStudy.EDU + "ProgrammeBidisciplinaire"), conflicts.get(0).newlyUnsatisfiable());

        OWLDataFactory df = OWLManager.getOWLDataFactory();
        OWLClass prog = df.getOWLClass(IRI.create(CaseStudy.EDU + "Programme"));
        OWLClass bi = df.getOWLClass(IRI.create(CaseStudy.EDU + "ProgrammeBidisciplinaire"));
        OWLClass stem = df.getOWLClass(IRI.create(CaseStudy.EDU + "STEM"));
        OWLClass soc = df.getOWLClass(IRI.create(CaseStudy.EDU + "SciencesSociales"));
        OWLObjectProperty r = df.getOWLObjectProperty(IRI.create(CaseStudy.EDU + "rattacheA"));
        OWLAxiom alpha5 = df.getOWLSubClassOfAxiom(prog, df.getOWLObjectMaxCardinality(1, r, df.getOWLThing()));
        Set<OWLAxiom> expected = Set.of(df.getOWLSubClassOfAxiom(bi, prog),
                df.getOWLSubClassOfAxiom(bi, df.getOWLObjectIntersectionOf(df.getOWLObjectSomeValuesFrom(r, stem),
                        df.getOWLObjectSomeValuesFrom(r, soc))),
                df.getOWLDisjointClassesAxiom(stem, soc), alpha5);
        assertEquals(alpha5.toString(), conflicts.get(0).axiom());

        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(s.oeOwl().axioms());
        m.addAxiom(o, alpha5);
        Set<Explanation<OWLAxiom>> ex = Justifications.factory(new ReasonerFactory()).createExplanationGenerator(o)
                .getExplanations(df.getOWLSubClassOfAxiom(bi, df.getOWLNothing()), 5);
        assertEquals(1, ex.size());
        assertEquals(expected, ex.iterator().next().getAxioms().stream()
                .<OWLAxiom>map(a -> a.getAxiomWithoutAnnotations()).collect(Collectors.toSet()));

        CaseStudy.Setup ns = CaseStudy.load(ProjectRoot.locate(), layer, false);
        TransfoContext nctx = new TransfoContext(ns.objects(), CaseStudy.SCHEMA_NS, "test", "2026-10-22T00:00:00Z",
                ns.alignment(), ns.existingRoots());
        new Md2k(nctx, CONFIG).run(ns.cwmRoots());
        assertTrue(new AlignmentDegrees(ns.oeOwl()).apply(nctx).values().stream().noneMatch(v -> v.degree().equals("conflict")));
    }
}
