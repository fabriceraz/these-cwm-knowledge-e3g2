package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Politique, algorithme 1 et exemple 5.1 sur une ontologie minimale, sans modèle CWM. */
class ReinjectionServiceTest {

    private static final String NS = "http://www.univ-fianarantsoa.mg/these/test#";
    private final OWLDataFactory df = OWLManager.getOWLDataFactory();
    private final OWLClass a = df.getOWLClass(IRI.create(NS + "A"));
    private final OWLClass b = df.getOWLClass(IRI.create(NS + "B"));

    @Test
    @Tag("def-5.5")
    void policyFollowsDefinition55() {
        Theta theta = Theta.theta0();
        TestResults ok = new TestResults(true, true, true, true, List.of(), Set.of(), false);
        assertEquals(Status.CONFIRMED, Policy.decide(theta, ok, 0.9, 2, Level.TBOX).status());
        assertEquals(Reason.QUARANTINED, Policy.decide(theta, ok, 0.9, 1, Level.TBOX).reason());
        // D2-5 : r = 1 pour les assertions.
        assertEquals(Status.CONFIRMED, Policy.decide(theta, ok, 0.9, 1, Level.ABOX).status());
        assertEquals(Reason.LOW_QUALITY, Policy.decide(theta, ok, 0.4, 3, Level.TBOX).reason());
        TestResults conflict = new TestResults(true, false, true, true, List.of(), Set.of(), false);
        assertEquals(Reason.ACQUIRED_CONFLICT, Policy.decide(theta, conflict, 0.9, 3, Level.TBOX).reason());
        TestResults domain = new TestResults(false, false, true, true, List.of(), Set.of(), false);
        assertEquals(Reason.DOMAIN_CONFLICT, Policy.decide(theta, domain, 0.9, 3, Level.TBOX).reason());
    }

    @Test
    @Tag("ex-5.1")
    @Tag("prop-5.2")
    void sequentialProcessingPreservesSatisfiabilityAndBatchDoesNot() {
        Set<OWLAxiom> sub = Set.of(df.getOWLSubClassOfAxiom(a, b));
        Set<OWLAxiom> disjoint = Set.of(df.getOWLDisjointClassesAxiom(a, b));
        Theta theta = new Theta(0.5, 0.85, 1, 1, 3, Set.of(), 0.05);
        for (boolean sequential : List.of(true, false)) {
            DualOracle oracle = new DualOracle();
            ReinjectionService s = service(oracle, theta, sequential);
            ReinjectionService.CycleReport r = s.runCycle(1, List.of(
                    Candidate.logical("k1", "s1", Family.LOGICAL, Level.TBOX, sub, 0.95),
                    Candidate.logical("k2", "s2", Family.LOGICAL, Level.TBOX, disjoint, 0.9)), DataState.of(Set.of()));
            boolean aUnsat = oracle.analyse(s.active()).unsatisfiable().contains(a);
            if (sequential) {
                assertEquals(1, r.confirmations());
                assertEquals(Status.TENTATIVE, s.objects().get("k2").status());
                assertTrue(s.objects().get("k2").conflicting().contains("k1"));
                assertFalse(aUnsat);
            } else {
                assertEquals(2, r.confirmations());
                assertTrue(aUnsat, "exemple 5.1 : la confirmation par lot rend A insatisfiable");
            }
        }
    }

    @Test
    @Tag("def-5.4")
    void equivalentReformulationIsAReobservationAndBackgroundMakesItDependent() {
        DualOracle oracle = new DualOracle();
        ReinjectionService s = service(oracle, Theta.theta0(), true);
        DataState none = DataState.of(Set.of());
        s.runCycle(1, List.of(Candidate.logical("k1", "s1", Family.LOGICAL, Level.TBOX,
                Set.of(df.getOWLSubClassOfAxiom(a, b)), 0.9)), none);
        Candidate equivalent = Candidate.logical("k1b", "s1", Family.LOGICAL, Level.TBOX,
                Set.of(df.getOWLEquivalentClassesAxiom(a, df.getOWLObjectIntersectionOf(a, b))), 0.9);
        ReinjectionService.CycleReport r2 = s.runCycle(2, List.of(equivalent.withProvenance(Set.of("k1"), Set.of())), none);
        assertEquals(1, r2.dependentObservations());
        assertEquals(Status.TENTATIVE, s.objects().get("k1").status());
        ReinjectionService.CycleReport r3 = s.runCycle(3, List.of(equivalent), none);
        assertEquals(1, r3.reobservations());
        // Observé aux cycles 1 et 3 seulement (la réobservation dépendante du cycle 2 ne compte pas) : n_3 = 1 < r.
        assertEquals(1, s.objects().get("k1").stability(3));
        assertEquals(Status.TENTATIVE, s.objects().get("k1").status());
    }

    /**
     * Section 6.2.6 (compteurs observants) : k1, produit par s1 au cycle 1, n'est plus réobservé. Avec la configuration
     * complète (s1 exécutée chaque cycle), il expire au cycle 5 ((t − 1) − 1 ≥ w = 3) avec ou sans compteurs observants ; si
     * s1 n'est pas exécutée aux cycles 2 à 5, les compteurs observants ne comptent pas ces cycles et k1 reste en quarantaine.
     */
    @Test
    @Tag("sec-6.2.6")
    void observingCountersSkipCyclesWhereNoProducerIsExecuted() {
        Candidate k1 = Candidate.logical("k1", "s1", Family.LOGICAL, Level.TBOX, Set.of(df.getOWLSubClassOfAxiom(a, b)), 0.9);
        DataState none = DataState.of(Set.of());
        java.util.Map<String, Set<Family>> families = java.util.Map.of("s1", Set.of(Family.LOGICAL),
                "s2", Set.of(Family.STRUCTURAL));
        // Variante 3 (D3-17) : s4, de même famille que s1 mais d'une autre base, ne rend pas un cycle observant pour k1.
        java.util.Map<String, Set<Family>> families3 = java.util.Map.of("s1", Set.of(Family.LOGICAL),
                "s2", Set.of(Family.STRUCTURAL), "s4", Set.of(Family.LOGICAL));
        for (int variant = 0; variant < 4; variant++) {
            ReinjectionService s = service(new DualOracle(), Theta.theta0(), true);
            if (variant == 1 || variant == 2) {
                s.enableObservingCycles(families);
            } else if (variant == 3) {
                s.enableObservingCycles(families3, java.util.Map.of("s1", "s1", "s2", "s2", "s4", "s4"));
            }
            s.runCycle(1, List.of(k1), none, Set.of("s1", "s2"));
            Set<String> later = variant == 2 ? Set.of("s2") : variant == 3 ? Set.of("s2", "s4") : Set.of("s1", "s2");
            for (int t = 2; t <= 5; t++) {
                s.runCycle(t, List.of(), none, later);
            }
            Status expected = variant >= 2 ? Status.TENTATIVE : Status.REJECTED;
            assertEquals(expected, s.objects().get("k1").status(), "variante " + variant);
        }
    }

    private ReinjectionService service(DualOracle oracle, Theta theta, boolean sequential) {
        Repository repo = new Repository(LearningMetamodel.load(), List.of(), Set.of(), NS + "expert", "2026-10-27T00:00:00Z");
        return new ReinjectionService(repo, oracle, theta, new ReinjectionService.Options(sequential, true, true), NS);
    }
}
