package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** E1.5 (tableaux 4.6 et 4.8) : T_MD→K sur le fragment du code 4.9 et la dimension Module. */
@Tag("tab-4.6")
@Tag("tab-4.8")
@Tag("E1.5")
class Md2kCaseStudyTest {

    private static TransfoContext ctx;
    private static Map<EObject, AlignmentDegrees.Verdict> verdicts;

    @BeforeAll
    static void run() throws Exception {
        CaseStudy.Setup s = CaseStudy.load(ProjectRoot.locate());
        ctx = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "schéma CWM", "2026-10-22T00:00:00Z",
                s.alignment(), s.existingRoots());
        new Md2k(ctx, new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false)).run(s.cwmRoots());
        verdicts = new AlignmentDegrees(s.oeOwl()).apply(ctx);
        KnowledgeToOwl toOwl = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        for (EObject c : ctx.correspondences()) {
            EObject src = (EObject) CwmObjects.get(c, "source");
            EObject tgt = (EObject) CwmObjects.get(c, "target");
            boolean axiom = tgt.eClass().getEAllSuperTypes().stream().anyMatch(x -> x.getName().equals("Axiom"));
            String alignment = c.eClass().getName().equals("DescriptionCorrespondence") ? " [" + CwmObjects.get(c, "alignment") + "]" : "";
            System.out.println("[E1.5] " + CwmObjects.get(c, "name") + " " + c.eClass().getName().replace("Correspondence", "")
                    + " " + src.eClass().getName() + ":" + CwmObjects.get(src, "name") + " -> "
                    + (axiom ? toOwl.toAxiom(tgt) : CwmObjects.get(tgt, "uri")) + alignment);
        }
        ctx.log().forEach(l -> System.out.println("[E1.5] journal : " + l));
    }

    @Test
    void shouldProduceCorrespondencesAndTraces() {
        assertFalse(ctx.correspondences().isEmpty());
        assertFalse(ctx.traces().isEmpty());
    }

    @Test
    void alphaFiveShouldBeInConflict() {
        assertTrue(verdicts.values().stream().anyMatch(v -> v.degree().equals("conflict")));
    }
}
