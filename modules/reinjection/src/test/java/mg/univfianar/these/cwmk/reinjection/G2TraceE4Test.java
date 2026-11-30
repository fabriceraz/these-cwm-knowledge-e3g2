package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Traces d'E4G2 (docs/G2-traces-E4G2.md, décision de l'auteur du 08/11/2026 : « Oui, corriger »), sous le métamodèle de la
 * génération 2 : verdicts de l'étape 1 (L14, D5-32), promotion testée sans changement (D5-32), exécutions et leur fond (L13, MM-12,
 * D5-32), stabilité d'une décision `reopened` (L25, D5-33). Chaque cas peut échouer si la trace manque ou si elle change une décision.
 */
class G2TraceE4Test {

    private static final String NS = "http://www.univ-fianarantsoa.mg/these/test#";
    private final OWLDataFactory df = OWLManager.getOWLDataFactory();
    private final OWLClass a = df.getOWLClass(IRI.create(NS + "A"));
    private final OWLClass b = df.getOWLClass(IRI.create(NS + "B"));
    private final OWLClass p = df.getOWLClass(IRI.create(NS + "P"));
    private final OWLClass r = df.getOWLClass(IRI.create(NS + "R"));
    private final DataState none = DataState.of(Set.of());

    private static LearningMetamodel.Extended g2() {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        EPackage learning = layer.loader().load(ProjectRoot.locate().resolve("models/g2/Learning.ecore"));
        EPackage reinjection = layer.loader().load(ProjectRoot.locate().resolve("models/g2/Reinjection.ecore"));
        return new LearningMetamodel.Extended(layer.cwm(), layer.knowledge(), learning, reinjection, layer.loader());
    }

    private Repository repo;

    private ReinjectionService service(Set<OWLAxiom> expert, String lots, Theta theta) {
        repo = new Repository(g2(), List.of(), expert, NS + "expert", "2026-11-05T00:00:00Z");
        ReinjectionService s = new ReinjectionService(repo, new DualOracle(), theta, ReinjectionService.Options.standard(), NS);
        s.useLots(G2Lots.parse(lots));
        return s;
    }

    private Candidate rule(String id, OWLClass sub, OWLClass sup, double q) {
        return Candidate.logical(id, "s1", Family.LOGICAL, Level.TBOX, Set.of(df.getOWLSubClassOfAxiom(sub, sup)), q);
    }

    private EObject decision(String key) {
        return repo.roots("ReinjectionDecision").stream().filter(d -> ("dec-" + key).equals(CwmObjects.get(d, "name"))).findFirst()
                .orElse(null);
    }

    private static boolean isSet(EObject o, String feature) {
        return o.eIsSet(o.eClass().getEStructuralFeature(feature));
    }

    @Test
    @Tag("d5-32")
    @Tag("mm-2")
    void stepOneVerdictsAreWrittenAloneOnALaterDecisionOfTheCycle() {
        ReinjectionService s = service(Set.of(), "C", new Theta(0.5, 0.85, 5, 1, 3, Set.of(), 0.05));
        s.runCycle(1, List.of(rule("k", a, b, 0.7)), none);
        assertEquals(Status.TENTATIVE, s.objects().get("k").status());
        s.runCycle(2, List.of(rule("k2", a, b, 0.7)), none);
        EObject d = decision("k@2");
        assertNotNull(d, "réobservation : décision du cycle");
        assertEquals(Boolean.TRUE, CwmObjects.get(d, "testV1e"));
        assertEquals(Boolean.TRUE, CwmObjects.get(d, "testV2e"));
        for (String notTested : List.of("testV1", "testV2", "testV3")) {
            assertFalse(isSet(d, notTested), notTested + " n'a pas eu lieu");
        }
        assertEquals(Status.TENTATIVE, s.objects().get("k").status(), "trace seulement");
    }

    /** Conflit acquis révélé par les données (C5-9) : k2 reste en quarantaine avec q ≥ θ_acc. */
    private ReinjectionService acquiredConflict() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        ReinjectionService s = service(expert, "C", new Theta(0.5, 0.85, 1, 1, 3, Set.of(), 0.05));
        s.enableObservingCycles(Map.of("s1", Set.of(Family.LOGICAL)));
        s.runCycle(1, List.of(rule("k1", a, p, 0.95)), data, Set.of("s1"));
        s.runCycle(2, List.of(rule("k2", b, r, 0.9)), data, Set.of("s1"));
        assertEquals(Status.TENTATIVE, s.objects().get("k2").status());
        return s;
    }

    @Test
    @Tag("d5-32")
    @Tag("alg-1")
    void aTestedPromotionWithoutChangeIsRecorded() {
        ReinjectionService s = acquiredConflict();
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        assertNull(decision("k2@3"));
        // Cycle 3 non observant pour s1 : n reste 1 ≥ r, la promotion est testée, le conflit acquis demeure.
        ReinjectionService.CycleReport report = s.runCycle(3, List.of(), data, Set.of());
        assertTrue(report.promotions().stream().anyMatch(o -> o.object().equals("k2")), "promotion testée");
        EObject d = decision("k2@3");
        assertNotNull(d, "décision du cycle ajoutée par la trace");
        assertEquals("tentative", CwmObjects.get(d, "status").toString());
        assertEquals("acquiredConflict", CwmObjects.get(d, "reason").toString());
        assertTrue(isSet(d, "testV3"), "verdicts du test de promotion");
        assertEquals(Status.TENTATIVE, s.objects().get("k2").status(), "trace seulement");
        assertEquals(1, repo.roots("ReinjectionDecision").stream().filter(x -> "dec-k2@3".equals(CwmObjects.get(x, "name"))).count(),
                "au plus une décision par objet et par cycle (D2-11)");
    }

    @Test
    @Tag("d5-32")
    void anExistingDecisionOfTheCycleOnlyGainsTheVerdicts() {
        // Décision k@1 écrite à l'entrée (quarantaine, sans justification) ; le test de promotion du même cycle ne la réécrit pas.
        ReinjectionService s = service(Set.of(), "C", new Theta(0.5, 0.85, 5, 1, 3, Set.of(), 0.05));
        s.runCycle(1, List.of(rule("k", a, b, 0.7)), none);
        KnowledgeObject k = s.objects().get("k");
        EObject d = decision("k@1");
        Object reason = CwmObjects.get(d, "reason");
        Object stability = CwmObjects.get(d, "stability");
        assertTrue(((List<?>) CwmObjects.get(d, "justification")).isEmpty());
        OWLAxiom other = df.getOWLSubClassOfAxiom(p, r);
        boolean added = repo.testedWithoutChange(k, 1, Reason.ACQUIRED_CONFLICT, 7, List.of(other),
                new TestResults(true, true, true, false, List.of(other), Set.of(), false, true), 2);
        assertFalse(added, "la décision du cycle existe déjà");
        assertEquals(reason, CwmObjects.get(d, "reason"), "motif inchangé");
        assertEquals(stability, CwmObjects.get(d, "stability"), "stabilité inchangée");
        assertTrue(((List<?>) CwmObjects.get(d, "justification")).isEmpty(), "justification inchangée");
        assertEquals(Boolean.FALSE, CwmObjects.get(d, "testV3"), "verdicts du test de promotion");
        assertEquals(2, CwmObjects.get(d, "candidateCount"));
        assertEquals(1, repo.roots("ReinjectionDecision").stream().filter(x -> "dec-k@1".equals(CwmObjects.get(x, "name"))).count());
    }

    @Test
    @Tag("d5-33")
    @Tag("c5-5")
    void aReopenedDecisionWritesTheStabilityAfterTheReset() {
        ReinjectionService s = service(Set.of(), "C", new Theta(0.5, 0.85, 5, 1, 3, Set.of(), 0.05));
        s.runCycle(1, List.of(rule("k", a, b, 0.3)), none);
        assertEquals(Status.REJECTED, s.objects().get("k").status());
        s.runCycle(2, List.of(rule("k2", a, b, 0.3)), none);
        ReinjectionService.CycleReport report = s.runCycle(3, List.of(rule("k3", a, b, 0.9)), none);
        assertEquals("reopened", report.outcomes().get(0).kind());
        EObject d = decision("k@3");
        assertEquals("reopened", CwmObjects.get(d, "reason").toString());
        assertEquals(1, CwmObjects.get(d, "stability"), "n_t(k) repart de 1 (C5-5), et non 3");
        assertEquals(1, s.stability(s.objects().get("k"), 3));
    }

    @Test
    @Tag("d5-32")
    @Tag("mm-12")
    void eachExecutedStrategyHasAnExecutionWithItsSortedBackground() {
        ReinjectionService s = service(Set.of(), "C", new Theta(0.5, 0.85, 1, 1, 3, Set.of(), 0.05));
        // Noms choisis pour que l'ordre d'un HashSet (b0 avant ap) diffère de l'ordre par nom : le tri doit se voir.
        s.runCycle(1, List.of(rule("ap", a, b, 0.95), rule("b0", p, r, 0.95)), none, Set.of("s1"));
        Candidate withBackground = rule("k9", b, p, 0.6).withProvenance(Set.of("b0", "ap", "inconnu"), Set.of());
        s.runCycle(2, List.of(withBackground), none, Set.of("s1", "s4"));
        List<EObject> executions = repo.roots("StrategyExecution");
        assertEquals(3, executions.size(), "une par stratégie exécutée et par cycle");
        EObject e = executions.stream().filter(x -> "execution-s1-2".equals(CwmObjects.get(x, "name"))).findFirst().orElseThrow();
        assertEquals(2, CwmObjects.get(e, "cycle"));
        assertEquals(repo.model("s1"), CwmObjects.get(e, "model"));
        List<?> bg = (List<?>) CwmObjects.get(e, "background");
        assertEquals(List.of("ap", "b0"), bg.stream().map(x -> CwmObjects.get((EObject) x, "name")).toList());
        EObject e4 = executions.stream().filter(x -> "execution-s4-2".equals(CwmObjects.get(x, "name"))).findFirst().orElseThrow();
        assertTrue(((List<?>) CwmObjects.get(e4, "background")).isEmpty());
    }

    @Test
    @Tag("d5-35")
    @Tag("c6-6")
    void anAcquiredConflictJustificationReferencesAllItsAssertions() {
        ReinjectionService s = acquiredConflict();
        EObject d = decision("k2@2");
        assertEquals("acquiredConflict", CwmObjects.get(d, "reason").toString());
        String text = ((List<?>) CwmObjects.get(d, "taggedValue")).stream().map(EObject.class::cast)
                .filter(t -> "reinjection:justification".equals(CwmObjects.get(t, "tag")))
                .map(t -> (String) CwmObjects.get(t, "value")).findFirst().orElseThrow();
        List<?> refs = (List<?>) CwmObjects.get(d, "justification");
        assertEquals(text.split(" ; ").length, refs.size(), "chaque axiome de la justification a son objet DL : " + text);
        assertTrue(refs.stream().filter(o -> ((EObject) o).eClass().getName().equals("ClassAssertion")).count() >= 2,
                "les assertions de l'ABox induite (A(i), B(i)) sont référencées");
        // Une seule traduction par référentiel : une autre décision de même justification réutilise les mêmes objets.
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        OWLAxiom ai = df.getOWLClassAssertionAxiom(a, i);
        int translated = repo.justificationAxiomsTranslated();
        EObject again = repo.decision(s.objects().get("k2"), 9, Status.TENTATIVE, Reason.ACQUIRED_CONFLICT, 1,
                List.of(ai, df.getOWLClassAssertionAxiom(b, i)));
        List<?> refs9 = (List<?>) CwmObjects.get(again, "justification");
        assertEquals(2, refs9.size());
        assertTrue(refs.containsAll(refs9), "mêmes objets DL, sans nouvelle traduction");
        assertEquals(translated, repo.justificationAxiomsTranslated());
        assertNull(repo.axiomObject(ai), "axiomObject ne change pas");
        assertEquals(Status.TENTATIVE, s.objects().get("k2").status(), "trace seulement");
    }
}
