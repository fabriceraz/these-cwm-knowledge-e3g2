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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lots C, Q et B de spec/corrections-g2.md, chaque correction contre son comportement sans lot. */
class G2ReinjectionTest {

    private static final String NS = "http://www.univ-fianarantsoa.mg/these/test#";
    private static final Theta THETA = new Theta(0.5, 0.85, 1, 1, 2, Set.of(), 0.05);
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

    private ReinjectionService service(Set<OWLAxiom> expert, String lots, Theta theta) {
        Repository repo = new Repository(g2(), List.of(), expert, NS + "expert", "2026-11-05T00:00:00Z");
        ReinjectionService s = new ReinjectionService(repo, new DualOracle(), theta, ReinjectionService.Options.standard(), NS);
        s.useLots(G2Lots.parse(lots));
        return s;
    }

    private Candidate rule(String id, OWLClass sub, OWLClass sup, double q) {
        return Candidate.logical(id, "s1", Family.LOGICAL, Level.TBOX, Set.of(df.getOWLSubClassOfAxiom(sub, sup)), q);
    }

    @Test
    @Tag("c5-3")
    void equalityWithAThresholdReadInSinglePrecisionPasses() {
        TestResults ok = new TestResults(true, true, true, true, List.of(), Set.of(), false);
        Theta widened = new Theta(0.5, (double) 0.85f, 1, 1, 3, Set.of(), 0.05);
        assertEquals(Status.TENTATIVE, Policy.decide(widened, ok, 0.85, 1, Level.TBOX).status(), "défaut de D4-27");
        assertEquals(Status.CONFIRMED, Policy.decide(widened, ok, 0.85, 1, Level.TBOX, true).status());
    }

    @Test
    @Tag("c5-4")
    void demotionLeavesWCyclesInQuarantine() {
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(Set.of(), lot ? "C" : "", THETA);
            s.runCycle(1, List.of(rule("k", a, b, 0.95)), none);
            assertEquals(Status.CONFIRMED, s.objects().get("k").status());
            s.runCycle(2, List.of(), none);
            s.runCycle(3, List.of(), none);
            s.runCycle(4, List.of(), none);
            assertEquals(lot ? Status.TENTATIVE : Status.REJECTED, s.objects().get("k").status());
        }
    }

    @Test
    @Tag("c5-5")
    void aReobservedExpiredObjectReopensWithStabilityOne() {
        ReinjectionService s = service(Set.of(), "C", new Theta(0.5, 0.85, 2, 1, 1, Set.of(), 0.05));
        s.runCycle(1, List.of(rule("k", a, b, 0.7)), none);
        s.runCycle(2, List.of(), none);
        s.runCycle(3, List.of(), none);
        assertEquals(Status.REJECTED, s.objects().get("k").status());
        ReinjectionService.CycleReport report = s.runCycle(4, List.of(rule("k2", a, b, 0.9)), none);
        assertEquals("reopened", report.outcomes().get(0).kind());
        assertEquals(Status.TENTATIVE, s.objects().get("k").status());
        assertEquals(1, s.stability(s.objects().get("k"), 4));
        assertTrue(s.active().isEmpty(), "Rouvrir n'ajoute rien à O^act");
    }

    @Test
    @Tag("c5-5")
    void aDomainConflictDoesNotReopen() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(a, b));
        ReinjectionService s = service(expert, "C", THETA);
        s.runCycle(1, List.of(rule("k", a, b, 0.95)), none);
        assertEquals(Status.REJECTED, s.objects().get("k").status());
        ReinjectionService.CycleReport report = s.runCycle(2, List.of(rule("k2", a, b, 0.95)), none);
        assertEquals("reobservation", report.outcomes().get(0).kind());
        assertEquals(Status.REJECTED, s.objects().get("k").status());
    }

    @Test
    @Tag("c5-9")
    void aConflictBetweenAcquiredObjectsRevealedByDataGoesToQuarantine() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(expert, lot ? "C" : "", THETA);
            s.runCycle(1, List.of(rule("k1", a, p, 0.95)), data);
            assertEquals(Status.CONFIRMED, s.objects().get("k1").status());
            ReinjectionService.CycleReport report = s.runCycle(2, List.of(rule("k2", b, r, 0.9)), data);
            KnowledgeObject k2 = s.objects().get("k2");
            if (lot) {
                assertEquals(Status.TENTATIVE, k2.status());
                assertEquals(Reason.ACQUIRED_CONFLICT, report.outcomes().get(0).reason());
                assertTrue(k2.conflicting().contains("k1"));
                assertFalse(report.outcomes().get(0).tests().v2());
                assertTrue(report.outcomes().get(0).tests().v2e());
            } else {
                assertEquals(Status.REJECTED, k2.status());
                assertEquals(Reason.DATA_CONFLICT, report.outcomes().get(0).reason());
            }
        }
    }

    @Test
    @Tag("c5-9")
    void aContradictionWithTheDomainAloneStaysADataConflict() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(r, i)));
        ReinjectionService s = service(expert, "C", THETA);
        ReinjectionService.CycleReport report = s.runCycle(1, List.of(rule("k", a, p, 0.95)), data);
        assertEquals(Reason.DATA_CONFLICT, report.outcomes().get(0).reason());
    }

    @Test
    @Tag("c5-10")
    void newDataContradictingConfirmedObjectsDemotesThem() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        OWLNamedIndividual j = df.getOWLNamedIndividual(IRI.create(NS + "j"));
        DataState separate = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, j)));
        DataState both = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        ReinjectionService s = service(expert, "C", THETA);
        s.runCycle(1, List.of(rule("k1", a, p, 0.95), rule("k2", b, r, 0.9)), separate);
        assertEquals(Status.CONFIRMED, s.objects().get("k1").status());
        assertEquals(Status.CONFIRMED, s.objects().get("k2").status());
        ReinjectionService.CycleReport report = s.runCycle(2, List.of(), both);
        assertEquals(Status.TENTATIVE, s.objects().get("k1").status());
        assertEquals(Status.TENTATIVE, s.objects().get("k2").status());
        assertEquals(2, report.retirements());
        Set<OWLAxiom> all = new java.util.HashSet<>(s.active());
        all.addAll(both.abox());
        assertTrue(new DualOracle().consistentOnly(all).value());
    }

    @Test
    @Tag("c5-11")
    void underLotRALogicalRuleNeedsTheStrictThreshold() {
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(Set.of(), lot ? "R" : "", THETA);
            s.runCycle(1, List.of(rule("k", a, b, 0.95)), none);
            assertEquals(lot ? Status.TENTATIVE : Status.CONFIRMED, s.objects().get("k").status());
        }
    }

    @Test
    @Tag("c5-12")
    void aBetterCandidateSupersedesTheConfirmedObjectItContradicts() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(expert, lot ? "C,A" : "C", THETA);
            s.runCycle(1, List.of(rule("k1", a, p, 0.86)), data);
            assertEquals(Status.CONFIRMED, s.objects().get("k1").status());
            s.runCycle(2, List.of(rule("k2", b, r, 0.95)), data);
            assertEquals(lot ? Status.TENTATIVE : Status.CONFIRMED, s.objects().get("k1").status());
            assertEquals(lot ? Status.CONFIRMED : Status.TENTATIVE, s.objects().get("k2").status());
            Set<OWLAxiom> all = new java.util.HashSet<>(s.active());
            all.addAll(data.abox());
            assertTrue(new DualOracle().consistentOnly(all).value(), "prop. 5.2 : O^act ∪ A_t reste cohérente");
            if (lot) {
                // D5-22 : la décision `superseded` désigne le vainqueur, pour un rejeu à partir du seul référentiel.
                EObject d = decision(s, "k1", 2);
                assertEquals("superseded", CwmObjects.get(d, "reason").toString());
                assertSame(s.objects().get("k2").unit(), CwmObjects.get(d, "supersededBy"));
                assertNull(CwmObjects.get(decision(s, "k2", 2), "supersededBy"));
            }
        }
    }

    /** Décision enregistrée d'un objet à un cycle (une au plus, D2-11). */
    private static EObject decision(ReinjectionService s, String id, int cycle) {
        return s.repository().resource().getContents().stream()
                .filter(o -> o.eClass().getName().equals("ReinjectionDecision") && ("dec-" + id + "@" + cycle).equals(CwmObjects.get(o, "name")))
                .findFirst().orElseThrow();
    }

    @Test
    @Tag("c5-12")
    void aWeakerCandidateDoesNotSupersede() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(a, i), df.getOWLClassAssertionAxiom(b, i)));
        ReinjectionService s = service(expert, "C,A", THETA);
        s.runCycle(1, List.of(rule("k1", a, p, 0.95)), data);
        s.runCycle(2, List.of(rule("k2", b, r, 0.95)), data);
        assertEquals(Status.CONFIRMED, s.objects().get("k1").status(), "égalité : l'objet confirmé garde sa place");
        assertEquals(Status.TENTATIVE, s.objects().get("k2").status());
    }

    @Test
    @Tag("c5-13")
    void anInvalidatedRuleIsRejectedAtTheNextCycle() {
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(Set.of(), lot ? "D" : "", THETA);
            s.runCycle(1, List.of(rule("k", a, b, 0.95)), none);
            s.invalidate(Set.of("k"));
            s.runCycle(2, List.of(), none);
            assertEquals(lot ? Status.REJECTED : Status.CONFIRMED, s.objects().get("k").status());
        }
    }

    @Test
    @Tag("c5-14")
    void aContradictedAssertionIsRemovedAndTheRestConfirmed() {
        Set<OWLAxiom> expert = Set.of(df.getOWLDisjointClassesAxiom(p, r));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        OWLNamedIndividual j = df.getOWLNamedIndividual(IRI.create(NS + "j"));
        DataState data = DataState.of(Set.of(df.getOWLClassAssertionAxiom(r, i)));
        OWLAxiom pi = df.getOWLClassAssertionAxiom(p, i);
        OWLAxiom pj = df.getOWLClassAssertionAxiom(p, j);
        for (boolean lot : List.of(false, true)) {
            ReinjectionService s = service(expert, lot ? "M" : "", THETA);
            s.runCycle(1, List.of(Candidate.logical("d", "s6", Family.LOGICAL, Level.ABOX, Set.of(pi, pj), 0.95)), data);
            KnowledgeObject d = s.objects().get("d");
            assertEquals(lot ? Status.CONFIRMED : Status.REJECTED, d.status());
            if (lot) {
                assertEquals(Set.of(pj), d.content());
                assertEquals(1, s.arbitrationsAndRepairs()[1]);
                // D5-22 : assertion retirée et nombre d'itérations sur la décision du cycle, comme objets et non comme texte.
                EObject dec = decision(s, "d", 1);
                assertEquals(1, CwmObjects.get(dec, "repairCount"));
                assertEquals(1, ((List<?>) CwmObjects.get(dec, "repairedAssertions")).size());
            }
        }
    }

    @Test
    @Tag("c5-1")
    void thresholdsFollowTheFamily() {
        ReinjectionService s = service(Set.of(), "Q", THETA);
        s.useFamilyThresholds(Map.of("logical", new double[] {0.5, 0.70}));
        s.runCycle(1, List.of(rule("k", a, b, 0.75)), none);
        assertEquals(Status.CONFIRMED, s.objects().get("k").status());
    }

    @Test
    @Tag("c5-7")
    void retiringASupportRetiresWhatDependsOnIt() {
        ReinjectionService s = service(Set.of(), "B", THETA);
        s.runCycle(1, List.of(rule("k", a, b, 0.95)), none);
        s.runCycle(2, List.of(Candidate.logical("d", "s6", Family.LOGICAL, Level.ABOX, Set.of(df.getOWLSubClassOfAxiom(p, r)), 0.95)
                .withProvenance(Set.of("k"), Set.of())), none);
        assertEquals(Status.CONFIRMED, s.objects().get("d").status());
        s.retire(s.objects().get("k"), Status.TENTATIVE, Reason.DEMOTED, 3);
        assertEquals(Status.TENTATIVE, s.objects().get("d").status());
    }
}
