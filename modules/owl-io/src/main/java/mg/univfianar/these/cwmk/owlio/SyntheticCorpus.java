package mg.univfianar.these.cwmk.owlio;

import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotation;
import org.semanticweb.owlapi.model.OWLAnnotationProperty;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.model.SWRLAtom;
import org.semanticweb.owlapi.model.SWRLVariable;
import org.semanticweb.owlapi.vocab.OWL2Datatype;
import org.semanticweb.owlapi.vocab.OWLFacet;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Corpus synthétique de l'expérience E1.4 : un axiome « sonde » par construction d'OWL 2 DL,
 * chacun dans une petite ontologie qui déclare son vocabulaire.
 *
 * Catégorie attendue, d'après le chapitre :
 * <ul>
 *   <li>{@code F_K} : constructeurs du tableau 4.4 (préservation syntaxique et logique attendue) ;</li>
 *   <li>{@code réécrit} : construction absente du tableau 4.4 mais réécrite en F_K
 *       (préservation logique attendue, pas syntaxique ; D-17) ;</li>
 *   <li>{@code ajout D-12} : {@code DataOneOf}, ajouté au métamodèle pour la règle R6 ;</li>
 *   <li>{@code hors F_K} : liste de la section 4.5.4 (perte attendue) ;</li>
 *   <li>{@code non classé} : ni dans le tableau 4.4 ni dans la liste hors F_K (D-17).</li>
 * </ul>
 */
public final class SyntheticCorpus {

    public static final String NS = "http://www.univ-fianarantsoa.mg/these/e14/synth#";

    public record Case(String id, String construct, String category, OWLAxiom probe, OWLOntology ontology) {
    }

    private SyntheticCorpus() {
    }

    public static List<Case> build(OWLOntologyManager manager) throws OWLOntologyCreationException {
        OWLDataFactory df = manager.getOWLDataFactory();
        OWLClass a = df.getOWLClass(IRI.create(NS + "A"));
        OWLClass b = df.getOWLClass(IRI.create(NS + "B"));
        OWLClass c = df.getOWLClass(IRI.create(NS + "C"));
        OWLObjectProperty r = df.getOWLObjectProperty(IRI.create(NS + "r"));
        OWLObjectProperty s = df.getOWLObjectProperty(IRI.create(NS + "s"));
        OWLObjectProperty t = df.getOWLObjectProperty(IRI.create(NS + "t"));
        OWLDataProperty u = df.getOWLDataProperty(IRI.create(NS + "u"));
        OWLDataProperty v = df.getOWLDataProperty(IRI.create(NS + "v"));
        OWLNamedIndividual i = df.getOWLNamedIndividual(IRI.create(NS + "i"));
        OWLNamedIndividual j = df.getOWLNamedIndividual(IRI.create(NS + "j"));
        OWLDatatype integer = OWL2Datatype.XSD_INTEGER.getDatatype(df);
        OWLDatatype string = OWL2Datatype.XSD_STRING.getDatatype(df);
        OWLAnnotationProperty comment = df.getRDFSComment();
        OWLAnnotation note = df.getOWLAnnotation(comment, df.getOWLLiteral("note"));

        List<Object[]> specs = new ArrayList<>();
        // ---- F_K : axiomes du tableau 4.4
        specs.add(new Object[] {"SubClassOf", "F_K", df.getOWLSubClassOfAxiom(a, b)});
        specs.add(new Object[] {"EquivalentClasses", "F_K", df.getOWLEquivalentClassesAxiom(a, b)});
        specs.add(new Object[] {"DisjointClasses", "F_K", df.getOWLDisjointClassesAxiom(a, b, c)});
        specs.add(new Object[] {"SubObjectPropertyOf", "F_K", df.getOWLSubObjectPropertyOfAxiom(r, s)});
        specs.add(new Object[] {"SubDataPropertyOf", "F_K", df.getOWLSubDataPropertyOfAxiom(u, v)});
        specs.add(new Object[] {"SubPropertyChainOf", "F_K", df.getOWLSubPropertyChainOfAxiom(List.of(r, s), t)});
        specs.add(new Object[] {"HasKey", "F_K", df.getOWLHasKeyAxiom(a, Set.of(r, u))});
        specs.add(new Object[] {"ClassAssertion", "F_K", df.getOWLClassAssertionAxiom(a, i)});
        specs.add(new Object[] {"ObjectPropertyAssertion", "F_K", df.getOWLObjectPropertyAssertionAxiom(r, i, j)});
        specs.add(new Object[] {"DataPropertyAssertion", "F_K", df.getOWLDataPropertyAssertionAxiom(u, i, df.getOWLLiteral(7))});
        specs.add(new Object[] {"SameIndividual", "F_K", df.getOWLSameIndividualAxiom(i, j)});
        specs.add(new Object[] {"DifferentIndividuals", "F_K", df.getOWLDifferentIndividualsAxiom(i, j)});
        specs.add(new Object[] {"FunctionalObjectProperty", "F_K", df.getOWLFunctionalObjectPropertyAxiom(r)});
        specs.add(new Object[] {"TransitiveObjectProperty", "F_K", df.getOWLTransitiveObjectPropertyAxiom(r)});
        specs.add(new Object[] {"SymmetricObjectProperty", "F_K", df.getOWLSymmetricObjectPropertyAxiom(r)});
        specs.add(new Object[] {"InverseFunctionalObjectProperty", "F_K", df.getOWLInverseFunctionalObjectPropertyAxiom(r)});
        specs.add(new Object[] {"FunctionalDataProperty", "F_K", df.getOWLFunctionalDataPropertyAxiom(u)});
        specs.add(new Object[] {"AnnotationAssertion", "F_K", df.getOWLAnnotationAssertionAxiom(a.getIRI(), note)});
        specs.add(new Object[] {"annotation d'axiome", "F_K", df.getOWLSubClassOfAxiom(a, b, Set.of(note))});
        // ---- F_K : expressions de classes et de données du tableau 4.4 (dans SubClassOf)
        specs.add(new Object[] {"ObjectIntersectionOf", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectIntersectionOf(b, c))});
        specs.add(new Object[] {"ObjectUnionOf", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectUnionOf(b, c))});
        specs.add(new Object[] {"ObjectComplementOf", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectComplementOf(b))});
        specs.add(new Object[] {"ObjectOneOf", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectOneOf(i, j))});
        specs.add(new Object[] {"ObjectSomeValuesFrom", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectSomeValuesFrom(r, b))});
        specs.add(new Object[] {"ObjectAllValuesFrom", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectAllValuesFrom(r, b))});
        specs.add(new Object[] {"ObjectMinCardinality (qualifiée)", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectMinCardinality(2, r, b))});
        specs.add(new Object[] {"ObjectMaxCardinality", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectMaxCardinality(1, r))});
        specs.add(new Object[] {"ObjectExactCardinality (qualifiée)", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectExactCardinality(1, r, b))});
        specs.add(new Object[] {"DataSomeValuesFrom", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLDataSomeValuesFrom(u, integer))});
        specs.add(new Object[] {"DataAllValuesFrom", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLDataAllValuesFrom(u, integer))});
        specs.add(new Object[] {"DataMaxCardinality", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLDataMaxCardinality(1, u))});
        specs.add(new Object[] {"DatatypeRestriction", "F_K", df.getOWLSubClassOfAxiom(a, df.getOWLDataAllValuesFrom(u,
                df.getOWLDatatypeRestriction(integer, df.getOWLFacetRestriction(OWLFacet.MIN_INCLUSIVE, df.getOWLLiteral(0)),
                        df.getOWLFacetRestriction(OWLFacet.MAX_INCLUSIVE, df.getOWLLiteral(20)))))});
        // ---- ajout D-12
        specs.add(new Object[] {"DataOneOf", "ajout D-12", df.getOWLSubClassOfAxiom(a, df.getOWLDataAllValuesFrom(u,
                df.getOWLDataOneOf(df.getOWLLiteral(1), df.getOWLLiteral(2))))});
        // ---- réécrits en F_K (D-17)
        specs.add(new Object[] {"ObjectPropertyDomain", "réécrit", df.getOWLObjectPropertyDomainAxiom(r, a)});
        specs.add(new Object[] {"ObjectPropertyRange", "réécrit", df.getOWLObjectPropertyRangeAxiom(r, a)});
        specs.add(new Object[] {"DataPropertyDomain", "réécrit", df.getOWLDataPropertyDomainAxiom(u, a)});
        specs.add(new Object[] {"DataPropertyRange", "réécrit", df.getOWLDataPropertyRangeAxiom(u, integer)});
        specs.add(new Object[] {"DisjointUnion", "réécrit", df.getOWLDisjointUnionAxiom(a, Set.of(b, c))});
        specs.add(new Object[] {"EquivalentObjectProperties", "réécrit", df.getOWLEquivalentObjectPropertiesAxiom(r, s)});
        specs.add(new Object[] {"EquivalentDataProperties", "réécrit", df.getOWLEquivalentDataPropertiesAxiom(u, v)});
        // ---- hors F_K (section 4.5.4)
        specs.add(new Object[] {"ObjectHasSelf", "hors F_K", df.getOWLSubClassOfAxiom(a, df.getOWLObjectHasSelf(r))});
        specs.add(new Object[] {"ObjectInverseOf (dans une expression)", "hors F_K",
                df.getOWLSubClassOfAxiom(a, df.getOWLObjectSomeValuesFrom(df.getOWLObjectInverseOf(r), b))});
        specs.add(new Object[] {"ReflexiveObjectProperty", "hors F_K", df.getOWLReflexiveObjectPropertyAxiom(r)});
        specs.add(new Object[] {"IrreflexiveObjectProperty", "hors F_K", df.getOWLIrreflexiveObjectPropertyAxiom(r)});
        specs.add(new Object[] {"AsymmetricObjectProperty", "hors F_K", df.getOWLAsymmetricObjectPropertyAxiom(r)});
        specs.add(new Object[] {"DisjointObjectProperties", "hors F_K", df.getOWLDisjointObjectPropertiesAxiom(r, s)});
        specs.add(new Object[] {"DisjointDataProperties", "hors F_K", df.getOWLDisjointDataPropertiesAxiom(u, v)});
        specs.add(new Object[] {"DataUnionOf", "hors F_K", df.getOWLSubClassOfAxiom(a,
                df.getOWLDataAllValuesFrom(u, df.getOWLDataUnionOf(integer, string)))});
        specs.add(new Object[] {"DataComplementOf", "hors F_K", df.getOWLSubClassOfAxiom(a,
                df.getOWLDataAllValuesFrom(u, df.getOWLDataComplementOf(integer)))});
        specs.add(new Object[] {"NegativeObjectPropertyAssertion", "hors F_K", df.getOWLNegativeObjectPropertyAssertionAxiom(r, i, j)});
        specs.add(new Object[] {"NegativeDataPropertyAssertion", "hors F_K",
                df.getOWLNegativeDataPropertyAssertionAxiom(u, i, df.getOWLLiteral(7))});
        specs.add(new Object[] {"individu anonyme", "hors F_K",
                df.getOWLObjectPropertyAssertionAxiom(r, i, df.getOWLAnonymousIndividual("x"))});
        specs.add(new Object[] {"annotation d'annotation", "hors F_K", df.getOWLSubClassOfAxiom(a, b,
                Set.of(df.getOWLAnnotation(comment, df.getOWLLiteral("note"), Set.of(df.getOWLAnnotation(comment,
                        df.getOWLLiteral("sous-note"))))))});
        SWRLVariable x = df.getSWRLVariable(IRI.create(NS + "x"));
        specs.add(new Object[] {"règle SWRL", "hors F_K", df.getSWRLRule(Set.<SWRLAtom>of(df.getSWRLClassAtom(a, x)),
                Set.<SWRLAtom>of(df.getSWRLClassAtom(b, x)))});
        // ---- non classés (D-17)
        specs.add(new Object[] {"ObjectHasValue", "non classé", df.getOWLSubClassOfAxiom(a, df.getOWLObjectHasValue(r, i))});
        specs.add(new Object[] {"DataHasValue", "non classé", df.getOWLSubClassOfAxiom(a, df.getOWLDataHasValue(u, df.getOWLLiteral(7)))});
        specs.add(new Object[] {"InverseObjectProperties", "non classé", df.getOWLInverseObjectPropertiesAxiom(r, s)});
        specs.add(new Object[] {"DataIntersectionOf", "non classé", df.getOWLSubClassOfAxiom(a,
                df.getOWLDataAllValuesFrom(u, df.getOWLDataIntersectionOf(integer, df.getOWLDatatypeRestriction(integer,
                        df.getOWLFacetRestriction(OWLFacet.MIN_INCLUSIVE, df.getOWLLiteral(0))))))});
        specs.add(new Object[] {"DatatypeDefinition", "non classé", df.getOWLDatatypeDefinitionAxiom(
                df.getOWLDatatype(IRI.create(NS + "petitEntier")), df.getOWLDatatypeRestriction(integer,
                        df.getOWLFacetRestriction(OWLFacet.MAX_INCLUSIVE, df.getOWLLiteral(9))))});
        specs.add(new Object[] {"SubAnnotationPropertyOf", "non classé", df.getOWLSubAnnotationPropertyOfAxiom(
                df.getOWLAnnotationProperty(IRI.create(NS + "remarque")), comment)});

        List<Case> cases = new ArrayList<>();
        int n = 0;
        for (Object[] spec : specs) {
            String id = String.format("S%02d", ++n);
            OWLAxiom probe = (OWLAxiom) spec[2];
            OWLOntology o = manager.createOntology(IRI.create(NS.replace("#", "/") + id));
            List<OWLAxiom> axioms = new ArrayList<>();
            probe.signature().filter(e -> !e.isBuiltIn()).forEach(e -> axioms.add(df.getOWLDeclarationAxiom(e)));
            if (probe instanceof org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom) {
                // Le sujet d'une assertion d'annotation est un IRI, absent de la signature : on le déclare.
                axioms.add(df.getOWLDeclarationAxiom(a));
            }
            axioms.add(probe);
            manager.addAxioms(o, axioms.stream());
            cases.add(new Case(id, (String) spec[0], (String) spec[1], probe, o));
        }
        return cases;
    }

    public static List<Case> build() throws OWLOntologyCreationException {
        return build(OWLManager.createOWLOntologyManager());
    }
}
