package mg.univfianar.these.cwmk.owlio;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.AddOntologyAnnotation;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotation;
import org.semanticweb.owlapi.model.OWLAnnotationValue;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataRange;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLFacetRestriction;
import org.semanticweb.owlapi.model.OWLIndividual;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyExpression;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.model.OWLPropertyExpression;
import org.semanticweb.owlapi.vocab.OWLFacet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Sérialisation d'un modèle des paquetages Ontology et DL de la couche Knowledge en ontologie
 * OWL 2 (inverse de {@link OwlToKnowledge} ; expérience E1.4).
 *
 * Les entités nommées reçoivent une déclaration, sauf les entités prédéfinies d'OWL 2
 * (owl:Thing, xsd:integer, rdfs:label…) ; les caractéristiques des propriétés (attributs
 * {@code functional}, {@code transitive}…) redeviennent des axiomes ; les annotations dont le
 * sujet est un axiome sont portées par cet axiome.
 */
public final class KnowledgeToOwl {

    private final OWLOntologyManager manager;
    private final OWLDataFactory df;
    private final Map<EObject, List<OWLAnnotation>> axiomAnnotations = new HashMap<>();

    public KnowledgeToOwl(OWLOntologyManager manager) {
        this.manager = Objects.requireNonNull(manager, "manager must not be null");
        this.df = manager.getOWLDataFactory();
    }

    public OWLOntology serialize(EObject ontologyObject) throws OWLOntologyCreationException {
        OWLOntology o = manager.createOntology(IRI.create((String) CwmObjects.get(ontologyObject, "uri")));
        @SuppressWarnings("unchecked")
        List<EObject> annotations = (List<EObject>) CwmObjects.get(ontologyObject, "annotation");
        @SuppressWarnings("unchecked")
        List<EObject> elements = (List<EObject>) CwmObjects.get(ontologyObject, "element");

        Set<OWLAxiom> axioms = new LinkedHashSet<>();
        for (EObject a : annotations) {
            EObject subject = (EObject) CwmObjects.get(a, "subject");
            OWLAnnotation ann = df.getOWLAnnotation(df.getOWLAnnotationProperty(uri(CwmObjects.get(a, "property"))), value(a));
            if (subject == ontologyObject) {
                manager.applyChange(new AddOntologyAnnotation(o, ann));
            } else if (isAxiom(subject)) {
                axiomAnnotations.computeIfAbsent(subject, k -> new ArrayList<>()).add(ann);
            } else {
                axioms.add(df.getOWLAnnotationAssertionAxiom(ann.getProperty(), uri(subject), ann.getValue()));
            }
        }
        for (EObject e : elements) {
            if (isAxiom(e)) {
                axioms.add(axiom(e));
            } else {
                declarationAndCharacteristics(e, axioms);
            }
        }
        manager.addAxioms(o, axioms.stream());
        return o;
    }

    private static boolean isAxiom(EObject o) {
        return o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("Axiom"));
    }

    private void declarationAndCharacteristics(EObject e, Set<OWLAxiom> out) {
        String type = e.eClass().getName();
        if (CwmObjects.get(e, "uri") == null) {
            return; // expression anonyme : produite avec l'axiome qui l'emploie
        }
        OWLEntity entity = switch (type) {
            case "AtomicClass" -> df.getOWLClass(uri(e));
            case "ObjectProperty" -> df.getOWLObjectProperty(uri(e));
            case "DataTypeProperty" -> df.getOWLDataProperty(uri(e));
            case "Individual" -> df.getOWLNamedIndividual(uri(e));
            case "Datatype" -> df.getOWLDatatype(uri(e));
            case "AnnotationProperty" -> df.getOWLAnnotationProperty(uri(e));
            default -> null;
        };
        if (entity == null) {
            return;
        }
        if (!entity.isBuiltIn()) {
            out.add(df.getOWLDeclarationAxiom(entity));
        }
        if (entity instanceof OWLObjectProperty p) {
            if (isTrue(e, "functional")) {
                out.add(df.getOWLFunctionalObjectPropertyAxiom(p));
            }
            if (isTrue(e, "transitive")) {
                out.add(df.getOWLTransitiveObjectPropertyAxiom(p));
            }
            if (isTrue(e, "symmetric")) {
                out.add(df.getOWLSymmetricObjectPropertyAxiom(p));
            }
            if (isTrue(e, "inverseFunctional")) {
                out.add(df.getOWLInverseFunctionalObjectPropertyAxiom(p));
            }
        } else if (entity instanceof OWLDataProperty p && isTrue(e, "functional")) {
            out.add(df.getOWLFunctionalDataPropertyAxiom(p));
        }
    }

    private static boolean isTrue(EObject e, String feature) {
        return Boolean.TRUE.equals(CwmObjects.get(e, feature));
    }

    // ------------------------------------------------------------------ axiomes

    /** Axiome OWL 2 correspondant à un objet du paquetage DL (sans ses annotations). */
    public OWLAxiom toAxiom(EObject axiomObject) {
        return axiom(axiomObject);
    }

    @SuppressWarnings("unchecked")
    private OWLAxiom axiom(EObject a) {
        List<OWLAnnotation> anns = axiomAnnotations.getOrDefault(a, List.of());
        return switch (a.eClass().getName()) {
            case "SubClassOf" -> df.getOWLSubClassOfAxiom(cls(ref(a, "subClass")), cls(ref(a, "superClass")), anns);
            case "EquivalentClasses" -> df.getOWLEquivalentClassesAxiom(classes(a, "classes"), anns);
            case "DisjointClasses" -> df.getOWLDisjointClassesAxiom(classes(a, "classes"), anns);
            case "SubPropertyOf" -> {
                EObject sub = ref(a, "subProperty");
                yield sub.eClass().getName().equals("ObjectProperty")
                        ? df.getOWLSubObjectPropertyOfAxiom(objectProperty(sub), objectProperty(ref(a, "superProperty")), anns)
                        : df.getOWLSubDataPropertyOfAxiom(dataProperty(sub), dataProperty(ref(a, "superProperty")), anns);
            }
            case "PropertyChain" -> df.getOWLSubPropertyChainOfAxiom(
                    ((List<EObject>) CwmObjects.get(a, "properties")).stream().map(this::objectProperty).toList(),
                    objectProperty(ref(a, "superProperty")), anns);
            case "HasKey" -> df.getOWLHasKeyAxiom(cls(ref(a, "keyClass")),
                    ((List<EObject>) CwmObjects.get(a, "properties")).stream().map(this::property).toList(), anns);
            case "ClassAssertion" -> df.getOWLClassAssertionAxiom(cls(ref(a, "type")), individual(ref(a, "individual")), anns);
            case "ObjectPropertyAssertion" -> df.getOWLObjectPropertyAssertionAxiom(objectProperty(ref(a, "property")),
                    individual(ref(a, "subject")), individual(ref(a, "object")), anns);
            case "DataPropertyAssertion" -> df.getOWLDataPropertyAssertionAxiom(dataProperty(ref(a, "property")),
                    individual(ref(a, "subject")), literal(ref(a, "value")), anns);
            case "SameIndividual" -> df.getOWLSameIndividualAxiom(individuals(a), anns);
            case "DifferentIndividuals" -> df.getOWLDifferentIndividualsAxiom(individuals(a), anns);
            default -> throw new IllegalArgumentException("Unknown axiom metaclass " + a.eClass().getName());
        };
    }

    @SuppressWarnings("unchecked")
    private List<OWLClassExpression> classes(EObject a, String feature) {
        return ((List<EObject>) CwmObjects.get(a, feature)).stream().map(this::cls).toList();
    }

    @SuppressWarnings("unchecked")
    private List<OWLIndividual> individuals(EObject a) {
        return ((List<EObject>) CwmObjects.get(a, "individuals")).stream().map(this::individual).toList();
    }

    private static EObject ref(EObject o, String feature) {
        return (EObject) CwmObjects.get(o, feature);
    }

    // ------------------------------------------------------------------ expressions

    @SuppressWarnings("unchecked")
    private OWLClassExpression cls(EObject c) {
        switch (c.eClass().getName()) {
            case "AtomicClass":
                return df.getOWLClass(uri(c));
            case "Intersection":
                return df.getOWLObjectIntersectionOf(((List<EObject>) CwmObjects.get(c, "operand")).stream().map(this::cls));
            case "Union":
                return df.getOWLObjectUnionOf(((List<EObject>) CwmObjects.get(c, "operand")).stream().map(this::cls));
            case "Complement":
                return df.getOWLObjectComplementOf(cls(ref(c, "operand")));
            case "EnumeratedClass":
                return df.getOWLObjectOneOf(((List<EObject>) CwmObjects.get(c, "oneOf")).stream().map(this::individual));
            case "SomeValuesFrom": {
                EObject p = ref(c, "onProperty");
                return isObject(p) ? df.getOWLObjectSomeValuesFrom(objectProperty(p), cls(ref(c, "someValuesFrom")))
                        : df.getOWLDataSomeValuesFrom(dataProperty(p), range(ref(c, "someValuesFrom")));
            }
            case "AllValuesFrom": {
                EObject p = ref(c, "onProperty");
                return isObject(p) ? df.getOWLObjectAllValuesFrom(objectProperty(p), cls(ref(c, "allValuesFrom")))
                        : df.getOWLDataAllValuesFrom(dataProperty(p), range(ref(c, "allValuesFrom")));
            }
            case "CardinalityRestriction":
                return cardinality(c);
            default:
                throw new IllegalArgumentException("Not a class expression: " + c.eClass().getName());
        }
    }

    private OWLClassExpression cardinality(EObject c) {
        int n = (Integer) CwmObjects.get(c, "cardinality");
        String kind = CwmObjects.get(c, "kind").toString();
        EObject p = ref(c, "onProperty");
        EObject q = ref(c, "onClass");
        if (isObject(p)) {
            OWLObjectPropertyExpression r = objectProperty(p);
            OWLClassExpression filler = q == null ? df.getOWLThing() : cls(q);
            return switch (kind) {
                case "min" -> df.getOWLObjectMinCardinality(n, r, filler);
                case "max" -> df.getOWLObjectMaxCardinality(n, r, filler);
                default -> df.getOWLObjectExactCardinality(n, r, filler);
            };
        }
        OWLDataProperty u = dataProperty(p);
        OWLDataRange filler = q == null ? df.getTopDatatype() : range(q);
        return switch (kind) {
            case "min" -> df.getOWLDataMinCardinality(n, u, filler);
            case "max" -> df.getOWLDataMaxCardinality(n, u, filler);
            default -> df.getOWLDataExactCardinality(n, u, filler);
        };
    }

    @SuppressWarnings("unchecked")
    private OWLDataRange range(EObject d) {
        switch (d.eClass().getName()) {
            case "Datatype":
                return df.getOWLDatatype(uri(d));
            case "DatatypeRestriction": {
                List<OWLFacetRestriction> facets = new ArrayList<>();
                for (EObject fr : (List<EObject>) CwmObjects.get(d, "facet")) {
                    facets.add(df.getOWLFacetRestriction(OWLFacet.getFacet(IRI.create((String) CwmObjects.get(fr, "facet"))),
                            literal(ref(fr, "value"))));
                }
                return df.getOWLDatatypeRestriction((OWLDatatype) range(ref(d, "onDatatype")), facets);
            }
            case "DataOneOf":
                return df.getOWLDataOneOf(((List<EObject>) CwmObjects.get(d, "value")).stream().map(this::literal));
            default:
                throw new IllegalArgumentException("Not a data range: " + d.eClass().getName());
        }
    }

    private OWLLiteral literal(EObject l) {
        String lexical = (String) CwmObjects.get(l, "lexicalForm");
        String lang = (String) CwmObjects.get(l, "language");
        if (lang != null) {
            return df.getOWLLiteral(lexical, lang);
        }
        return df.getOWLLiteral(lexical, df.getOWLDatatype(uri(ref(l, "datatype"))));
    }

    private OWLAnnotationValue value(EObject annotation) {
        EObject literal = ref(annotation, "value");
        return literal != null ? literal(literal) : IRI.create((String) CwmObjects.get(annotation, "valueUri"));
    }

    private static boolean isObject(EObject property) {
        return property.eClass().getName().equals("ObjectProperty");
    }

    private OWLPropertyExpression property(EObject p) {
        return isObject(p) ? objectProperty(p) : dataProperty(p);
    }

    private OWLObjectProperty objectProperty(EObject p) {
        return df.getOWLObjectProperty(uri(p));
    }

    private OWLDataProperty dataProperty(EObject p) {
        return df.getOWLDataProperty(uri(p));
    }

    private OWLIndividual individual(EObject i) {
        return df.getOWLNamedIndividual(uri(i));
    }

    private static IRI uri(Object o) {
        return IRI.create((String) CwmObjects.get((EObject) o, "uri"));
    }
}
