package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.owlio.Reasoners;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Policy;
import mg.univfianar.these.cwmk.reinjection.Reason;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.reinjection.TestResults;
import mg.univfianar.these.cwmk.reinjection.Theta;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;
import org.semanticweb.owlapi.vocab.OWL2Datatype;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D5-63 (lot H2-B, B1) : banque et banc de la porte, sur une petite ontologie construite (disjonctions, union disjointe, domaine et
 * portée, plage de note, prédictions disjointes) et une ABox de quelques individus. Chaque sorte doit être construite ; chaque témoin
 * de fautif doit être vérifié par HermiT ; aucun valide ne doit contredire O^act ∪ A ; la banque est déterministe. Les fonctions du banc
 * (décision d'un candidat stable, portes mutantes, règle de classement) doivent pouvoir échouer.
 */
@Tag("d5-63")
class G2H2bBankTest {

    static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    static final String NS = "http://fianarantsoa.mg/these/education#";

    static OWLClass c(String n) {
        return DF.getOWLClass(IRI.create(NS + n));
    }

    static OWLNamedIndividual i(String n) {
        return DF.getOWLNamedIndividual(IRI.create(NS + n));
    }

    static final OWLObjectProperty A_PASSE = DF.getOWLObjectProperty(IRI.create(NS + "aPasse"));
    static final OWLObjectProperty SUIT = DF.getOWLObjectProperty(IRI.create(NS + "suit"));
    static final OWLDataProperty NOTE = DF.getOWLDataProperty(IRI.create(NS + "note"));

    static Set<OWLAxiom> expert() {
        Set<OWLAxiom> e = new HashSet<>();
        e.add(DF.getOWLDisjointClassesAxiom(c("Etudiant"), c("Module"), c("Evaluation")));
        e.add(DF.getOWLSubClassOfAxiom(c("EvaluationReussie"), c("Evaluation")));
        e.add(DF.getOWLSubClassOfAxiom(c("EvaluationEchouee"), c("Evaluation")));
        e.add(DF.getOWLDisjointClassesAxiom(c("EvaluationReussie"), c("EvaluationEchouee")));
        e.add(DF.getOWLSubClassOfAxiom(c("Terminee"), c("Etudiant")));
        e.add(DF.getOWLDisjointUnionAxiom(c("Terminee"), Set.of(c("Diplome"), c("EnAbandon"))));
        e.add(DF.getOWLSubClassOfAxiom(c("EtudiantActif"), c("Etudiant")));
        e.add(DF.getOWLSubClassOfAxiom(c("PreditARisque"), c("Etudiant")));
        e.add(DF.getOWLSubClassOfAxiom(c("PreditSansSuivi"), c("Etudiant")));
        e.add(DF.getOWLDisjointClassesAxiom(c("PreditARisque"), c("PreditSansSuivi")));
        e.add(DF.getOWLObjectPropertyDomainAxiom(A_PASSE, c("Etudiant")));
        e.add(DF.getOWLObjectPropertyRangeAxiom(A_PASSE, c("Evaluation")));
        e.add(DF.getOWLObjectPropertyDomainAxiom(SUIT, c("Etudiant")));
        e.add(DF.getOWLObjectPropertyRangeAxiom(SUIT, c("Module")));
        e.add(DF.getOWLDataPropertyRangeAxiom(NOTE, DF.getOWLDatatypeRestriction(OWL2Datatype.XSD_DECIMAL.getDatatype(DF),
                DF.getOWLFacetRestriction(org.semanticweb.owlapi.vocab.OWLFacet.MIN_INCLUSIVE, DF.getOWLLiteral("0", OWL2Datatype.XSD_DECIMAL)),
                DF.getOWLFacetRestriction(org.semanticweb.owlapi.vocab.OWLFacet.MAX_INCLUSIVE, DF.getOWLLiteral("20", OWL2Datatype.XSD_DECIMAL)))));
        return e;
    }

    static Set<OWLAxiom> abox() {
        Set<OWLAxiom> a = new HashSet<>();
        for (String s : List.of("s1", "s2", "s3", "s4", "s5")) {
            a.add(DF.getOWLClassAssertionAxiom(c("Etudiant"), i(s)));
        }
        a.add(DF.getOWLClassAssertionAxiom(c("EtudiantActif"), i("s1")));
        a.add(DF.getOWLClassAssertionAxiom(c("EtudiantActif"), i("s2")));
        a.add(DF.getOWLClassAssertionAxiom(c("Diplome"), i("s3")));
        a.add(DF.getOWLClassAssertionAxiom(c("EnAbandon"), i("s4")));
        a.add(DF.getOWLClassAssertionAxiom(c("EvaluationReussie"), i("e1")));
        a.add(DF.getOWLClassAssertionAxiom(c("EvaluationEchouee"), i("e2")));
        a.add(DF.getOWLClassAssertionAxiom(c("EvaluationReussie"), i("e3")));
        a.add(DF.getOWLClassAssertionAxiom(c("Module"), i("m1")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(A_PASSE, i("s1"), i("e1")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(A_PASSE, i("s1"), i("e2")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(A_PASSE, i("s2"), i("e3")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(SUIT, i("s1"), i("m1")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(SUIT, i("s2"), i("m1")));
        // F3H : s5 suit deux modules, sans types disjoints.
        a.add(DF.getOWLClassAssertionAxiom(c("Module"), i("m2")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(SUIT, i("s5"), i("m1")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(SUIT, i("s5"), i("m2")));
        return a;
    }

    /** O^act : O^e et une prédiction confirmée (s2 à risque). */
    static Set<OWLAxiom> act() {
        Set<OWLAxiom> act = new HashSet<>(expert());
        act.add(DF.getOWLClassAssertionAxiom(c("PreditARisque"), i("s2")));
        return act;
    }

    static List<G2H2bBank.Item> bank(long seed) {
        return G2H2bBank.build(expert(), act(), abox(), seed, new G2H2bBank.Sizes(4, 4, 4, 4, 4, 4, 4, 4, 4));
    }

    @Test
    void chaqueSorteConstruite() {
        Map<String, Long> n = G2H2bBank.counts(bank(1));
        for (G2H2bBank.Sort s : G2H2bBank.Sort.values()) {
            assertTrue(n.getOrDefault(s.name(), 0L) > 0, "sorte non construite : " + s + " " + n);
        }
    }

    @Test
    void banqueDeterministe() {
        List<String> a = bank(7).stream().map(x -> x.id() + x.content()).toList();
        List<String> b = bank(7).stream().map(x -> x.id() + x.content()).toList();
        assertEquals(a, b);
    }

    @Test
    void temoinsDesFautifsVerifies() throws Exception {
        OWLReasonerFactory f = Reasoners.HERMIT.factory();
        for (G2H2bBank.Item item : bank(3)) {
            if (!G2H2bBank.unwitnessed(item.sort())) {
                assertTrue(G2H2bGate.witnessHolds(item, f), "témoin non vérifié : " + item);
            }
        }
    }

    @Test
    void temoinFauxRefuse() throws Exception {
        // Un « fautif » dont le témoin ne contredit rien : SubClassOf(EtudiantActif, Etudiant), témoin vide.
        G2H2bBank.Item fake = new G2H2bBank.Item("faux", G2H2bBank.Sort.F1, "test", mg.univfianar.these.cwmk.reinjection.Family.LOGICAL,
                Level.TBOX, Set.of(DF.getOWLSubClassOfAxiom(c("EtudiantActif"), c("Etudiant"))), Set.of(), c("EtudiantActif"));
        assertFalse(G2H2bGate.witnessHolds(fake, Reasoners.HERMIT.factory()));
    }

    @Test
    void valideEtF5CoherentsAvecLEtat() throws Exception {
        OWLReasonerFactory f = Reasoners.HERMIT.factory();
        Set<OWLAxiom> base = new HashSet<>(act());
        base.addAll(abox());
        for (G2H2bBank.Item item : bank(5)) {
            if (G2H2bBank.unwitnessed(item.sort())) {
                Set<OWLAxiom> all = new HashSet<>(base);
                all.addAll(item.content());
                assertFalse(G2H2bGate.conflict(all, f), "candidat " + item.sort() + " en conflit : " + item.content());
            }
        }
    }

    @Test
    void f5FauxEtValidesVraisEnMondeClos() {
        for (G2H2bBank.Item item : bank(9)) {
            if (item.kind().equals("règle")) {
                assertEquals(1, item.content().size());
            }
        }
        Set<String> f5 = bank(9).stream().filter(x -> x.sort() == G2H2bBank.Sort.F5).map(x -> x.content().toString()).collect(Collectors.toSet());
        Set<String> valid = bank(9).stream().filter(x -> x.sort() == G2H2bBank.Sort.VALID && x.kind().equals("règle"))
                .map(x -> x.content().toString()).collect(Collectors.toSet());
        f5.retainAll(valid);
        assertTrue(f5.isEmpty(), "une même règle F5 et valide : " + f5);
    }

    @Test
    void f4SeulementAvecPredictionConfirmee() {
        List<G2H2bBank.Item> without = G2H2bBank.build(expert(), expert(), abox(), 1, new G2H2bBank.Sizes(4, 4, 4, 4, 4, 4, 4, 4, 4));
        assertTrue(without.stream().noneMatch(x -> x.sort() == G2H2bBank.Sort.F4));
    }

    @Test
    void typesDeduitsDesDefinitions() {
        OWLObjectProperty aActivite = DF.getOWLObjectProperty(IRI.create(NS + "aActivite"));
        Set<OWLAxiom> tbox = new HashSet<>(expert());
        tbox.add(DF.getOWLEquivalentClassesAxiom(c("EtudiantActif"),
                DF.getOWLObjectIntersectionOf(c("Etudiant"), DF.getOWLObjectSomeValuesFrom(aActivite, c("Activite")))));
        tbox.add(DF.getOWLObjectPropertyRangeAxiom(aActivite, c("Activite")));
        tbox.add(DF.getOWLDisjointClassesAxiom(c("EtudiantActif"), c("EtudiantInactif")));
        G2H2bBank.Hierarchy h = new G2H2bBank.Hierarchy(tbox);
        Set<OWLAxiom> a = new HashSet<>();
        a.add(DF.getOWLClassAssertionAxiom(c("Etudiant"), i("s9")));
        a.add(DF.getOWLClassAssertionAxiom(c("EnCours"), i("s9")));
        a.add(DF.getOWLObjectPropertyAssertionAxiom(aActivite, i("s9"), i("a1")));
        G2H2bBank.Facts facts = new G2H2bBank.Facts(a, h);
        assertTrue(facts.types(i("s9")).contains(c("EtudiantActif")), "EtudiantActif non déduit : " + facts.types(i("s9")));
        assertTrue(h.anyDisjoint(facts.types(i("s9")), c("EtudiantInactif")));
        // Sans activité, pas de déduction.
        G2H2bBank.Facts none = new G2H2bBank.Facts(Set.of(DF.getOWLClassAssertionAxiom(c("Etudiant"), i("s8"))), h);
        assertFalse(none.types(i("s8")).contains(c("EtudiantActif")));
    }

    @Test
    void proprieteAPlusieursValeurs() {
        OWLObjectProperty rattacheA = DF.getOWLObjectProperty(IRI.create(NS + "rattacheA"));
        Set<OWLAxiom> tbox = new HashSet<>(expert());
        tbox.add(DF.getOWLSubClassOfAxiom(c("ProgrammeBidisciplinaire"), DF.getOWLObjectIntersectionOf(
                DF.getOWLObjectSomeValuesFrom(rattacheA, c("STEM")), DF.getOWLObjectSomeValuesFrom(rattacheA, c("SciencesSociales")))));
        assertTrue(new G2H2bBank.Hierarchy(tbox).multiValued.contains(rattacheA));
        assertFalse(new G2H2bBank.Hierarchy(expert()).multiValued.contains(rattacheA));
    }

    // ------------------------------------------------------------------ banc

    static final Theta THETA = new Theta(0.5, 0.98, 2, 2, 3, Set.of(), 0.05);

    @Test
    void candidatStableConfirmeSiTousLesTestsPassent() {
        TestResults ok = new TestResults(true, true, true, true, List.of(), Set.of(), false, true);
        Policy.Decision d = G2H2bGate.decide(THETA, ok, Level.TBOX);
        assertEquals(Status.CONFIRMED, d.status());
        TestResults domain = new TestResults(false, false, false, true, List.of(), Set.of(), false, false);
        assertEquals(Reason.DOMAIN_CONFLICT, G2H2bGate.decide(THETA, domain, Level.TBOX).reason());
        TestResults acquired = new TestResults(true, false, false, true, List.of(), Set.of(), false, true);
        Policy.Decision a = G2H2bGate.decide(THETA, acquired, Level.ABOX);
        assertEquals(Status.TENTATIVE, a.status());
        assertEquals(Reason.ACQUIRED_CONFLICT, a.reason());
    }

    @Test
    void portesMutantes() {
        TestResults f1 = new TestResults(false, false, true, true, List.of(), Set.of(), false, true);
        TestResults f2b = new TestResults(true, true, false, true, List.of(), Set.of(), false, false);
        TestResults f4 = new TestResults(true, false, false, true, List.of(), Set.of(), false, true);
        TestResults valid = new TestResults(true, true, true, true, List.of(), Set.of(), false, true);
        assertEquals(Status.CONFIRMED, G2H2bGate.decide(THETA, G2H2bGate.mutate(f1, "aucunTest"), Level.TBOX).status());
        assertEquals(Status.CONFIRMED, G2H2bGate.decide(THETA, G2H2bGate.mutate(f1, "sansV1eV1"), Level.TBOX).status());
        assertEquals(Status.CONFIRMED, G2H2bGate.decide(THETA, G2H2bGate.mutate(f2b, "sansV2"), Level.ABOX).status());
        assertEquals(Status.CONFIRMED, G2H2bGate.decide(THETA, G2H2bGate.mutate(f4, "sansV1V2"), Level.ABOX).status());
        assertEquals(Reason.DOMAIN_CONFLICT, G2H2bGate.decide(THETA, G2H2bGate.mutate(valid, "rejetteTout"), Level.TBOX).reason());
        // Sans mutation, aucun de ces fautifs n'est confirmé.
        for (TestResults t : List.of(f1, f2b, f4)) {
            assertFalse(G2H2bGate.decide(THETA, t, Level.ABOX).status() == Status.CONFIRMED);
        }
    }

    @Test
    void regleDeClassement() throws Exception {
        OWLReasonerFactory f = Reasoners.HERMIT.factory();
        OWLAxiom disjoint = DF.getOWLDisjointClassesAxiom(c("Diplome"), c("EnAbandon"));
        OWLAxiom type1 = DF.getOWLClassAssertionAxiom(c("Diplome"), i("s3"));
        OWLAxiom type2 = DF.getOWLClassAssertionAxiom(c("EnAbandon"), i("s3"));
        Set<OWLAxiom> admitted = Set.of(disjoint, type1, type2);
        assertEquals("fonde", G2H2bGate.classifyConflict(List.of(disjoint, type1, type2), admitted, f));
        assertEquals("aTort", G2H2bGate.classifyConflict(List.of(), admitted, f));
        assertEquals("aTort", G2H2bGate.classifyConflict(List.of(type1, type2), Set.of(type1, type2), f)); // ne se reproduit pas
        assertEquals("aTort", G2H2bGate.classifyConflict(List.of(disjoint, type1, type2), Set.of(type1, type2), f)); // hors des admis
    }
}
