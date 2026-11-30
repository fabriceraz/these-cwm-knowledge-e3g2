package mg.univfianar.these.cwmk.experiments;

import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataRange;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.vocab.OWL2Datatype;
import org.semanticweb.owlapi.vocab.OWLFacet;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Générateur d'ontologies aléatoires du fragment F_K (E1.9, propriété P1), avec les constructeurs du
 * tableau 4.4 (ceux du corpus synthétique d'E1.4, catégorie « F_K ») et, en mode élargi, les
 * constructions réécrites en F_K (D-27) et {@code DataOneOf} (D-12).
 *
 * Pour rester dans OWL 2 DL (restrictions globales sur les rôles), la signature distingue des rôles
 * simples (seuls admis dans les restrictions de cardinalité, HasKey, fonctionnalité et fonctionnalité
 * inverse) et un rôle composé {@code rc}, seul transitif et seul super-rôle d'une chaîne.
 */
final class FkOntologyGenerator {

    static final String NS = "http://www.univ-fianarantsoa.mg/these/e19/p1#";

    private final OWLDataFactory df;
    private final Random rnd;
    private final boolean extended;
    private final List<OWLClass> classes = new ArrayList<>();
    private final List<OWLObjectProperty> simple = new ArrayList<>();
    private final List<OWLDataProperty> data = new ArrayList<>();
    private final List<OWLNamedIndividual> individuals = new ArrayList<>();
    private final OWLObjectProperty complex;
    private final OWLDatatype integer;
    private final OWLDatatype string;

    FkOntologyGenerator(OWLDataFactory df, long seed, boolean extended) {
        this.df = df;
        this.rnd = new Random(seed);
        this.extended = extended;
        int nc = 2 + rnd.nextInt(5);
        int nr = 1 + rnd.nextInt(3);
        int nd = 1 + rnd.nextInt(2);
        int ni = 1 + rnd.nextInt(3);
        for (int i = 0; i < nc; i++) {
            classes.add(df.getOWLClass(IRI.create(NS + "C" + i)));
        }
        for (int i = 0; i < nr; i++) {
            simple.add(df.getOWLObjectProperty(IRI.create(NS + "r" + i)));
        }
        for (int i = 0; i < nd; i++) {
            data.add(df.getOWLDataProperty(IRI.create(NS + "u" + i)));
        }
        for (int i = 0; i < ni; i++) {
            individuals.add(df.getOWLNamedIndividual(IRI.create(NS + "i" + i)));
        }
        complex = df.getOWLObjectProperty(IRI.create(NS + "rc"));
        integer = OWL2Datatype.XSD_INTEGER.getDatatype(df);
        string = OWL2Datatype.XSD_STRING.getDatatype(df);
    }

    /** Ontologie de 1 à 12 axiomes logiques, plus les déclarations de sa signature. */
    OWLOntology generate(OWLOntologyManager m, String id) throws OWLOntologyCreationException {
        List<OWLAxiom> axioms = new ArrayList<>();
        int n = 1 + rnd.nextInt(12);
        int kinds = extended ? 26 : 19;
        for (int i = 0; i < n; i++) {
            axioms.add(axiom(rnd.nextInt(kinds)));
        }
        OWLOntology o = m.createOntology(IRI.create(NS.replace("#", "/") + id));
        Set<OWLAxiom> all = new HashSet<>(axioms);
        for (OWLAxiom a : axioms) {
            a.signature().filter(e -> !e.isBuiltIn()).forEach(e -> all.add(df.getOWLDeclarationAxiom(e)));
        }
        m.addAxioms(o, all.stream());
        return o;
    }

    private OWLAxiom axiom(int kind) {
        return switch (kind) {
            case 0 -> df.getOWLSubClassOfAxiom(ce(2), ce(2));
            case 1 -> {
                OWLClassExpression[] p = distinctPair(2);
                yield df.getOWLEquivalentClassesAxiom(p[0], p[1]);
            }
            case 2 -> {
                OWLClassExpression[] p = distinctPair(1);
                yield df.getOWLDisjointClassesAxiom(p[0], p[1]);
            }
            case 3 -> rnd.nextBoolean() || simple.size() < 2
                    ? df.getOWLSubObjectPropertyOfAxiom(pick(simple), complex)
                    : df.getOWLSubObjectPropertyOfAxiom(simple.get(0), simple.get(1));
            case 4 -> data.size() < 2 ? df.getOWLSubDataPropertyOfAxiom(data.get(0), data.get(0))
                    : df.getOWLSubDataPropertyOfAxiom(data.get(0), data.get(1));
            case 5 -> df.getOWLSubPropertyChainOfAxiom(List.of(pick(simple), pick(simple)), complex);
            case 6 -> df.getOWLHasKeyAxiom(pick(classes), Set.of(pick(simple), pick(data)));
            case 7 -> df.getOWLClassAssertionAxiom(ce(2), pick(individuals));
            case 8 -> df.getOWLObjectPropertyAssertionAxiom(anyRole(), pick(individuals), pick(individuals));
            case 9 -> df.getOWLDataPropertyAssertionAxiom(pick(data), pick(individuals), df.getOWLLiteral(rnd.nextInt(30)));
            case 10 -> individuals.size() < 2 ? df.getOWLClassAssertionAxiom(pick(classes), individuals.get(0))
                    : df.getOWLSameIndividualAxiom(individuals.get(0), individuals.get(1));
            case 11 -> individuals.size() < 2 ? df.getOWLClassAssertionAxiom(pick(classes), individuals.get(0))
                    : df.getOWLDifferentIndividualsAxiom(individuals.get(0), individuals.get(1));
            case 12 -> df.getOWLFunctionalObjectPropertyAxiom(pick(simple));
            case 13 -> df.getOWLTransitiveObjectPropertyAxiom(complex);
            case 14 -> df.getOWLSymmetricObjectPropertyAxiom(anyRole());
            case 15 -> df.getOWLInverseFunctionalObjectPropertyAxiom(pick(simple));
            case 16 -> df.getOWLFunctionalDataPropertyAxiom(pick(data));
            case 17 -> df.getOWLAnnotationAssertionAxiom(pick(classes).getIRI(),
                    df.getOWLAnnotation(df.getRDFSComment(), df.getOWLLiteral("note " + rnd.nextInt(10))));
            case 18 -> df.getOWLSubClassOfAxiom(ce(1), ce(1),
                    Set.of(df.getOWLAnnotation(df.getRDFSComment(), df.getOWLLiteral("annoté"))));
            // ---- F_K élargi : constructions réécrites (D-27)
            case 19 -> df.getOWLObjectPropertyDomainAxiom(anyRole(), ce(1));
            case 20 -> df.getOWLObjectPropertyRangeAxiom(anyRole(), ce(1));
            case 21 -> df.getOWLDataPropertyDomainAxiom(pick(data), ce(1));
            case 22 -> df.getOWLDataPropertyRangeAxiom(pick(data), dataRange());
            case 23 -> classes.size() < 3 ? df.getOWLSubClassOfAxiom(classes.get(0), ce(1))
                    : df.getOWLDisjointUnionAxiom(classes.get(0), Set.of(classes.get(1), classes.get(2)));
            case 24 -> simple.size() < 2 ? df.getOWLSubClassOfAxiom(ce(1), ce(1))
                    : df.getOWLEquivalentObjectPropertiesAxiom(simple.get(0), simple.get(1));
            default -> data.size() < 2 ? df.getOWLSubClassOfAxiom(ce(1), ce(1))
                    : df.getOWLEquivalentDataPropertiesAxiom(data.get(0), data.get(1));
        };
    }

    /** Expression de classe de profondeur au plus {@code depth}. */
    private OWLClassExpression ce(int depth) {
        if (depth == 0 || rnd.nextInt(3) == 0) {
            return pick(classes);
        }
        int d = depth - 1;
        return switch (rnd.nextInt(14)) {
            case 0 -> {
                OWLClassExpression[] p = distinctPair(d);
                yield df.getOWLObjectIntersectionOf(p[0], p[1]);
            }
            case 1 -> {
                OWLClassExpression[] p = distinctPair(d);
                yield df.getOWLObjectUnionOf(p[0], p[1]);
            }
            case 2 -> df.getOWLObjectComplementOf(ce(d));
            case 3 -> df.getOWLObjectOneOf(pick(individuals));
            case 4 -> df.getOWLObjectSomeValuesFrom(anyRole(), ce(d));
            case 5 -> df.getOWLObjectAllValuesFrom(anyRole(), ce(d));
            case 6 -> df.getOWLObjectMinCardinality(rnd.nextInt(3), pick(simple), ce(d));
            case 7 -> rnd.nextBoolean() ? df.getOWLObjectMaxCardinality(rnd.nextInt(3), pick(simple))
                    : df.getOWLObjectMaxCardinality(rnd.nextInt(3), pick(simple), ce(d));
            case 8 -> df.getOWLObjectExactCardinality(rnd.nextInt(3), pick(simple), ce(d));
            case 9 -> df.getOWLDataSomeValuesFrom(pick(data), dataRange());
            case 10 -> df.getOWLDataAllValuesFrom(pick(data), dataRange());
            case 11 -> df.getOWLDataMaxCardinality(rnd.nextInt(3), pick(data));
            default -> pick(classes);
        };
    }

    private OWLDataRange dataRange() {
        int k = rnd.nextInt(extended ? 4 : 3);
        return switch (k) {
            case 0 -> integer;
            case 1 -> string;
            case 2 -> df.getOWLDatatypeRestriction(integer,
                    df.getOWLFacetRestriction(OWLFacet.MIN_INCLUSIVE, df.getOWLLiteral(rnd.nextInt(10))),
                    df.getOWLFacetRestriction(OWLFacet.MAX_INCLUSIVE, df.getOWLLiteral(10 + rnd.nextInt(20))));
            default -> {
                OWLLiteral a = literal();
                OWLLiteral b = literal();
                while (b.equals(a)) {
                    b = literal();
                }
                yield df.getOWLDataOneOf(a, b);
            }
        };
    }

    /**
     * Deux expressions distinctes (le profil OWL 2 DL exige au moins deux opérandes après élimination des
     * doublons) ; à défaut après quelques essais, deux classes nommées distinctes.
     */
    private OWLClassExpression[] distinctPair(int depth) {
        for (int i = 0; i < 10; i++) {
            OWLClassExpression a = ce(depth);
            OWLClassExpression b = ce(depth);
            if (!a.equals(b)) {
                return new OWLClassExpression[] {a, b};
            }
        }
        return new OWLClassExpression[] {classes.get(0), classes.get(1)};
    }

    private OWLLiteral literal() {
        return df.getOWLLiteral(rnd.nextInt(30));
    }

    private OWLObjectProperty anyRole() {
        return rnd.nextInt(simple.size() + 1) == 0 ? complex : pick(simple);
    }

    private <T> T pick(List<T> l) {
        return l.get(rnd.nextInt(l.size()));
    }
}
