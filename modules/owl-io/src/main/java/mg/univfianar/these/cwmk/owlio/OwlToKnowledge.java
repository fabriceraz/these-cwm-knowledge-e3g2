package mg.univfianar.these.cwmk.owlio;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotation;
import org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom;
import org.semanticweb.owlapi.model.OWLAnnotationProperty;
import org.semanticweb.owlapi.model.OWLAnnotationValue;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLCardinalityRestriction;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataAllValuesFrom;
import org.semanticweb.owlapi.model.OWLDataOneOf;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLDataPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLDataPropertyExpression;
import org.semanticweb.owlapi.model.OWLDataPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLDataRange;
import org.semanticweb.owlapi.model.OWLDataSomeValuesFrom;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLDatatypeRestriction;
import org.semanticweb.owlapi.model.OWLDeclarationAxiom;
import org.semanticweb.owlapi.model.OWLDifferentIndividualsAxiom;
import org.semanticweb.owlapi.model.OWLDisjointClassesAxiom;
import org.semanticweb.owlapi.model.OWLDisjointUnionAxiom;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentDataPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentObjectPropertiesAxiom;
import org.semanticweb.owlapi.model.OWLFacetRestriction;
import org.semanticweb.owlapi.model.OWLHasKeyAxiom;
import org.semanticweb.owlapi.model.OWLIndividual;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLNaryBooleanClassExpression;
import org.semanticweb.owlapi.model.OWLObjectAllValuesFrom;
import org.semanticweb.owlapi.model.OWLObjectComplementOf;
import org.semanticweb.owlapi.model.OWLObjectOneOf;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyExpression;
import org.semanticweb.owlapi.model.OWLObjectPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLPropertyExpression;
import org.semanticweb.owlapi.model.OWLSameIndividualAxiom;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import org.semanticweb.owlapi.model.OWLSubDataPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubObjectPropertyOfAxiom;
import org.semanticweb.owlapi.model.OWLSubPropertyChainOfAxiom;
import org.semanticweb.owlapi.model.OWLUnaryPropertyAxiom;
import org.semanticweb.owlapi.vocab.OWLRDFVocabulary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Désérialisation d'une ontologie OWL 2 en modèle des paquetages Ontology et DL de la couche
 * Knowledge (section 4.4, tableau 4.4 ; expérience E1.4).
 *
 * Chaque axiome reçoit un statut :
 * <ul>
 *   <li>{@code SUPPORTED} : un constructeur du tableau 4.4 par construction OWL (fragment F_K) ;</li>
 *   <li>{@code REWRITTEN} : réécrit en axiomes de F_K logiquement équivalents (domaines et
 *       co-domaines, {@code DisjointUnion}, propriétés équivalentes ; écart D-17) ;</li>
 *   <li>{@code PARTIAL} : l'axiome est représenté mais une partie non logique est perdue
 *       (annotations d'annotations ; annotations d'une caractéristique de propriété) ;</li>
 *   <li>{@code UNSUPPORTED} : aucune métaclasse ne le représente ; l'axiome est perdu, avec la raison.</li>
 * </ul>
 * Tous les axiomes produits sont placés dans une unité {@code ExplicitKnowledge} (code 4.2).
 * Chaque objet reçoit un nom, attribut obligatoire hérité de {@code ModelElement} (écart D-16).
 */
public final class OwlToKnowledge {

    public enum Status { SUPPORTED, REWRITTEN, PARTIAL, UNSUPPORTED }

    /** Sort d'un axiome de l'ontologie source. */
    public record Mapping(Status status, String reason, List<EObject> elements) {
    }

    public record Result(EObject ontology, EObject unit, List<EObject> roots, Map<OWLAxiom, Mapping> mappings) {
    }

    /** Construction OWL sans métaclasse dans la couche Knowledge. */
    static final class Unsupported extends RuntimeException {
        Unsupported(String reason) {
            super(reason, null, false, false);
        }
    }

    private final CwmObjects f;
    private EObject ontology;
    private final Map<IRI, EObject> classes = new HashMap<>();
    private final Map<IRI, EObject> objectProperties = new HashMap<>();
    private final Map<IRI, EObject> dataProperties = new HashMap<>();
    private final Map<IRI, EObject> individuals = new HashMap<>();
    private final Map<IRI, EObject> datatypes = new HashMap<>();
    private final Map<IRI, EObject> annotationProperties = new HashMap<>();
    private List<EObject> pending;
    private List<String> losses;
    private int counter;

    public OwlToKnowledge(CwmObjects objects) {
        this.f = Objects.requireNonNull(objects, "objects must not be null");
    }

    public Result deserialize(OWLOntology source) {
        String iri = source.getOntologyID().getOntologyIRI().map(IRI::toString).orElse("urn:anonymous");
        ontology = f.create("Ontology::Ontology", shortName(iri));
        CwmObjects.set(ontology, "uri", iri);
        source.getOntologyID().getVersionIRI().ifPresent(v -> CwmObjects.set(ontology, "versionInfo", v.toString()));
        EObject unit = f.create("AcquiredExplicit::ExplicitKnowledge", "explicite-" + shortName(iri));
        CwmObjects.setEnum(unit, "kind", "domain");
        CwmObjects.set(unit, "source", "OWL : " + iri);
        source.annotations().forEach(a -> CwmObjects.add(ontology, "annotation",
                annotation(ontology, a.getProperty(), a.getValue())));

        Map<OWLAxiom, Mapping> mappings = new LinkedHashMap<>();
        // Déclarations d'abord, pour que les entités existent avant les axiomes qui les emploient.
        List<OWLAxiom> axioms = new ArrayList<>(source.getAxioms());
        axioms.sort((a, b) -> Boolean.compare(!(a instanceof OWLDeclarationAxiom), !(b instanceof OWLDeclarationAxiom)));
        for (OWLAxiom axiom : axioms) {
            mappings.put(axiom, translateInto(axiom, unit));
        }
        return new Result(ontology, unit, List.of(ontology, unit), mappings);
    }

    /**
     * Réutilise une entité nommée déjà présente dans le référentiel (classe atomique, propriété, individu, type de
     * données), indexée par son {@code uri} : les axiomes traduits ensuite la référencent au lieu d'en créer une
     * nouvelle. Ajouté pour E2 (réinjection), sans effet sur {@link #deserialize}.
     */
    public void reuse(EObject entity) {
        Object uri = CwmObjects.get(entity, "uri");
        if (uri == null) {
            return;
        }
        IRI iri = IRI.create((String) uri);
        switch (entity.eClass().getName()) {
            case "AtomicClass" -> classes.putIfAbsent(iri, entity);
            case "ObjectProperty" -> objectProperties.putIfAbsent(iri, entity);
            case "DataTypeProperty" -> dataProperties.putIfAbsent(iri, entity);
            case "Individual" -> individuals.putIfAbsent(iri, entity);
            case "Datatype" -> datatypes.putIfAbsent(iri, entity);
            case "AnnotationProperty" -> annotationProperties.putIfAbsent(iri, entity);
            default -> {
            }
        }
    }

    /**
     * Traduit un seul axiome : ses éléments (axiome, expressions anonymes) et les entités nouvelles sont placés dans
     * {@code target} (une Ontology) ; l'axiome n'est versé dans aucune unité. Ajouté pour E2 (réinjection).
     */
    public Mapping translate(OWLAxiom axiom, EObject target) {
        ontology = Objects.requireNonNull(target, "target must not be null");
        return translateInto(axiom, null);
    }

    private Mapping translateInto(OWLAxiom axiom, EObject unit) {
        pending = new ArrayList<>();
        losses = new ArrayList<>();
        try {
            Status status = translate(axiom);
            for (EObject o : pending) {
                CwmObjects.add(ontology, isAnnotation(o) ? "annotation" : "element", o);
                if (unit != null && o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("Axiom"))) {
                    CwmObjects.add(unit, "content", o);
                }
            }
            if (status != Status.REWRITTEN && !losses.isEmpty()) {
                status = Status.PARTIAL;
            }
            return new Mapping(status, String.join(" ; ", losses), List.copyOf(pending));
        } catch (Unsupported e) {
            return new Mapping(Status.UNSUPPORTED, e.getMessage(), List.of());
        }
    }

    private static boolean isAnnotation(EObject o) {
        return o.eClass().getName().equals("Annotation");
    }

    // ------------------------------------------------------------------ axiomes

    private Status translate(OWLAxiom ax) {
        AxiomType<?> t = ax.getAxiomType();
        if (t == AxiomType.DECLARATION) {
            entity(((OWLDeclarationAxiom) ax).getEntity());
            return Status.SUPPORTED;
        }
        if (t == AxiomType.ANNOTATION_ASSERTION) {
            OWLAnnotationAssertionAxiom a = (OWLAnnotationAssertionAxiom) ax;
            IRI subjectIri = a.getSubject().asIRI()
                    .orElseThrow(() -> new Unsupported("sujet d'annotation anonyme (hors F_K)"));
            EObject subject = entityByIri(subjectIri);
            if (subject == null) {
                throw new Unsupported("sujet d'annotation sans entité déclarée");
            }
            EObject ann = annotation(subject, a.getProperty(), a.getValue());
            a.annotations().forEach(x -> losses.add("annotation d'une annotation perdue (hors F_K)"));
            pending.add(ann);
            return Status.SUPPORTED;
        }
        EObject axiom;
        Status status = Status.SUPPORTED;
        switch (t.getName()) {
            case "SubClassOf" -> {
                OWLSubClassOfAxiom a = (OWLSubClassOfAxiom) ax;
                axiom = subClassOf(cls(a.getSubClass()), cls(a.getSuperClass()));
            }
            case "EquivalentClasses" -> axiom = nary("DL::EquivalentClasses", "classes",
                    ((OWLEquivalentClassesAxiom) ax).classExpressions().map(this::cls).toList());
            case "DisjointClasses" -> axiom = nary("DL::DisjointClasses", "classes",
                    ((OWLDisjointClassesAxiom) ax).classExpressions().map(this::cls).toList());
            case "DisjointUnion" -> {
                OWLDisjointUnionAxiom a = (OWLDisjointUnionAxiom) ax;
                List<OWLClassExpression> parts = a.classExpressions().toList();
                if (parts.size() < 2) {
                    throw new Unsupported("DisjointUnion à moins de deux classes");
                }
                EObject union = expr("Ontology::Union");
                parts.forEach(p -> CwmObjects.add(union, "operand", cls(p)));
                axiom = nary("DL::EquivalentClasses", "classes", List.of(cls(a.getOWLClass()), union));
                nary("DL::DisjointClasses", "classes", parts.stream().map(this::cls).toList());
                status = Status.REWRITTEN;
            }
            case "SubObjectPropertyOf" -> {
                OWLSubObjectPropertyOfAxiom a = (OWLSubObjectPropertyOfAxiom) ax;
                axiom = subProperty(objectProperty(a.getSubProperty()), objectProperty(a.getSuperProperty()));
            }
            case "SubDataPropertyOf" -> {
                OWLSubDataPropertyOfAxiom a = (OWLSubDataPropertyOfAxiom) ax;
                axiom = subProperty(dataProperty(a.getSubProperty()), dataProperty(a.getSuperProperty()));
            }
            case "EquivalentObjectProperties" -> {
                List<EObject> ps = ((OWLEquivalentObjectPropertiesAxiom) ax).properties().map(this::objectProperty).toList();
                axiom = equivalentProperties(ps);
                status = Status.REWRITTEN;
            }
            case "EquivalentDataProperties" -> {
                List<EObject> ps = ((OWLEquivalentDataPropertiesAxiom) ax).properties().map(this::dataProperty).toList();
                axiom = equivalentProperties(ps);
                status = Status.REWRITTEN;
            }
            case "SubPropertyChainOf" -> {
                OWLSubPropertyChainOfAxiom a = (OWLSubPropertyChainOfAxiom) ax;
                axiom = named("DL::PropertyChain");
                for (OWLObjectPropertyExpression p : a.getPropertyChain()) {
                    CwmObjects.add(axiom, "properties", objectProperty(p));
                }
                CwmObjects.set(axiom, "superProperty", objectProperty(a.getSuperProperty()));
            }
            case "HasKey" -> {
                OWLHasKeyAxiom a = (OWLHasKeyAxiom) ax;
                axiom = named("DL::HasKey");
                CwmObjects.set(axiom, "keyClass", cls(a.getClassExpression()));
                for (OWLPropertyExpression p : a.propertyExpressions().toList()) {
                    CwmObjects.add(axiom, "properties", p.isObjectPropertyExpression()
                            ? objectProperty((OWLObjectPropertyExpression) p) : dataProperty((OWLDataPropertyExpression) p));
                }
            }
            case "ObjectPropertyDomain" -> {
                OWLObjectPropertyDomainAxiom a = (OWLObjectPropertyDomainAxiom) ax;
                axiom = subClassOf(some(objectProperty(a.getProperty()), atomic(thing())), cls(a.getDomain()));
                status = Status.REWRITTEN;
            }
            case "ObjectPropertyRange" -> {
                OWLObjectPropertyRangeAxiom a = (OWLObjectPropertyRangeAxiom) ax;
                axiom = subClassOf(atomic(thing()), all(objectProperty(a.getProperty()), cls(a.getRange())));
                status = Status.REWRITTEN;
            }
            case "DataPropertyDomain" -> {
                OWLDataPropertyDomainAxiom a = (OWLDataPropertyDomainAxiom) ax;
                axiom = subClassOf(some(dataProperty(a.getProperty()), datatype(OWLRDFVocabulary.RDFS_LITERAL.getIRI())),
                        cls(a.getDomain()));
                status = Status.REWRITTEN;
            }
            case "DataPropertyRange" -> {
                OWLDataPropertyRangeAxiom a = (OWLDataPropertyRangeAxiom) ax;
                axiom = subClassOf(atomic(thing()), all(dataProperty(a.getProperty()), range(a.getRange())));
                status = Status.REWRITTEN;
            }
            case "FunctionalObjectProperty", "TransitiveObjectProperty", "SymmetricObjectProperty",
                 "InverseFunctionalObjectProperty", "FunctionalDataProperty" -> {
                // Caractéristiques : attributs de la propriété (figure 4.4), pas des objets axiomes.
                @SuppressWarnings("unchecked")
                OWLUnaryPropertyAxiom<OWLPropertyExpression> a = (OWLUnaryPropertyAxiom<OWLPropertyExpression>) ax;
                EObject p = t == AxiomType.FUNCTIONAL_DATA_PROPERTY
                        ? dataProperty((OWLDataPropertyExpression) a.getProperty())
                        : objectProperty((OWLObjectPropertyExpression) a.getProperty());
                String attribute = switch (t.getName()) {
                    case "TransitiveObjectProperty" -> "transitive";
                    case "SymmetricObjectProperty" -> "symmetric";
                    case "InverseFunctionalObjectProperty" -> "inverseFunctional";
                    default -> "functional";
                };
                CwmObjects.set(p, attribute, Boolean.TRUE);
                if (ax.annotations().findAny().isPresent()) {
                    losses.add("annotations d'une caractéristique de propriété perdues (attribut, non objet)");
                }
                return Status.SUPPORTED;
            }
            case "ClassAssertion" -> {
                OWLClassAssertionAxiom a = (OWLClassAssertionAxiom) ax;
                axiom = named("DL::ClassAssertion");
                CwmObjects.set(axiom, "individual", individual(a.getIndividual()));
                CwmObjects.set(axiom, "type", cls(a.getClassExpression()));
            }
            case "ObjectPropertyAssertion" -> {
                OWLObjectPropertyAssertionAxiom a = (OWLObjectPropertyAssertionAxiom) ax;
                axiom = named("DL::ObjectPropertyAssertion");
                CwmObjects.set(axiom, "subject", individual(a.getSubject()));
                CwmObjects.set(axiom, "property", objectProperty(a.getProperty()));
                CwmObjects.set(axiom, "object", individual(a.getObject()));
            }
            case "DataPropertyAssertion" -> {
                OWLDataPropertyAssertionAxiom a = (OWLDataPropertyAssertionAxiom) ax;
                axiom = named("DL::DataPropertyAssertion");
                CwmObjects.set(axiom, "subject", individual(a.getSubject()));
                CwmObjects.set(axiom, "property", dataProperty(a.getProperty()));
                CwmObjects.set(axiom, "value", literal(a.getObject()));
            }
            case "SameIndividual" -> axiom = nary("DL::SameIndividual", "individuals",
                    ((OWLSameIndividualAxiom) ax).individuals().map(this::individual).toList());
            case "DifferentIndividuals" -> axiom = nary("DL::DifferentIndividuals", "individuals",
                    ((OWLDifferentIndividualsAxiom) ax).individuals().map(this::individual).toList());
            default -> throw new Unsupported(t.getName() + " (" + (FragmentK.OUTSIDE_F_K.contains(t.getName())
                    ? "hors F_K, section 4.5.4" : "absent du tableau 4.4, D-17") + ")");
        }
        for (OWLAnnotation a : ax.annotations().toList()) {
            pending.add(annotation(axiom, a.getProperty(), a.getValue()));
            if (a.annotations().findAny().isPresent()) {
                losses.add("annotation d'une annotation perdue (hors F_K)");
            }
        }
        return status;
    }

    private EObject subClassOf(EObject sub, EObject sup) {
        EObject a = named("DL::SubClassOf");
        CwmObjects.set(a, "subClass", sub);
        CwmObjects.set(a, "superClass", sup);
        return a;
    }

    private EObject subProperty(EObject sub, EObject sup) {
        EObject a = named("DL::SubPropertyOf");
        CwmObjects.set(a, "subProperty", sub);
        CwmObjects.set(a, "superProperty", sup);
        return a;
    }

    /** Propriétés équivalentes p1 ≡ … ≡ pn : chaîne circulaire d'inclusions p1 ⊑ p2 ⊑ … ⊑ pn ⊑ p1. */
    private EObject equivalentProperties(List<EObject> ps) {
        EObject first = null;
        for (int i = 0; i < ps.size(); i++) {
            EObject a = subProperty(ps.get(i), ps.get((i + 1) % ps.size()));
            first = first == null ? a : first;
        }
        return first;
    }

    private EObject nary(String metaclass, String feature, List<EObject> operands) {
        EObject a = named(metaclass);
        operands.forEach(o -> CwmObjects.add(a, feature, o));
        return a;
    }

    private EObject named(String metaclass) {
        String simple = metaclass.substring(metaclass.lastIndexOf(':') + 1);
        EObject o = f.create(metaclass, "ax" + (++counter) + "-" + simple);
        pending.add(o);
        return o;
    }

    private EObject expr(String metaclass) {
        String simple = metaclass.substring(metaclass.lastIndexOf(':') + 1);
        EObject o = f.create(metaclass, "ce" + (++counter) + "-" + simple);
        pending.add(o);
        return o;
    }

    // ------------------------------------------------------------------ expressions de classes

    private EObject cls(OWLClassExpression ce) {
        switch (ce.getClassExpressionType()) {
            case OWL_CLASS:
                return atomic(ce.asOWLClass());
            case OBJECT_INTERSECTION_OF:
            case OBJECT_UNION_OF: {
                EObject o = expr(ce.getClassExpressionType() == org.semanticweb.owlapi.model.ClassExpressionType.OBJECT_INTERSECTION_OF
                        ? "Ontology::Intersection" : "Ontology::Union");
                ((OWLNaryBooleanClassExpression) ce).operands().forEach(op -> CwmObjects.add(o, "operand", cls(op)));
                return o;
            }
            case OBJECT_COMPLEMENT_OF: {
                EObject o = expr("Ontology::Complement");
                CwmObjects.set(o, "operand", cls(((OWLObjectComplementOf) ce).getOperand()));
                return o;
            }
            case OBJECT_ONE_OF: {
                EObject o = expr("Ontology::EnumeratedClass");
                ((OWLObjectOneOf) ce).individuals().forEach(i -> CwmObjects.add(o, "oneOf", individual(i)));
                return o;
            }
            case OBJECT_SOME_VALUES_FROM: {
                OWLObjectSomeValuesFrom r = (OWLObjectSomeValuesFrom) ce;
                return some(objectProperty(r.getProperty()), cls(r.getFiller()));
            }
            case OBJECT_ALL_VALUES_FROM: {
                OWLObjectAllValuesFrom r = (OWLObjectAllValuesFrom) ce;
                return all(objectProperty(r.getProperty()), cls(r.getFiller()));
            }
            case DATA_SOME_VALUES_FROM: {
                OWLDataSomeValuesFrom r = (OWLDataSomeValuesFrom) ce;
                return some(dataProperty(r.getProperty()), range(r.getFiller()));
            }
            case DATA_ALL_VALUES_FROM: {
                OWLDataAllValuesFrom r = (OWLDataAllValuesFrom) ce;
                return all(dataProperty(r.getProperty()), range(r.getFiller()));
            }
            case OBJECT_MIN_CARDINALITY:
            case OBJECT_MAX_CARDINALITY:
            case OBJECT_EXACT_CARDINALITY:
            case DATA_MIN_CARDINALITY:
            case DATA_MAX_CARDINALITY:
            case DATA_EXACT_CARDINALITY:
                return cardinality((OWLCardinalityRestriction<?>) ce);
            case OBJECT_HAS_SELF:
                throw new Unsupported("ObjectHasSelf (hors F_K, section 4.5.4)");
            case OBJECT_HAS_VALUE:
            case DATA_HAS_VALUE:
                throw new Unsupported(ce.getClassExpressionType().getName() + " (absent du tableau 4.4, D-17)");
            default:
                throw new Unsupported(ce.getClassExpressionType().getName());
        }
    }

    private EObject some(EObject property, EObject filler) {
        EObject o = expr("Ontology::SomeValuesFrom");
        CwmObjects.set(o, "onProperty", property);
        CwmObjects.set(o, "someValuesFrom", filler);
        return o;
    }

    private EObject all(EObject property, EObject filler) {
        EObject o = expr("Ontology::AllValuesFrom");
        CwmObjects.set(o, "onProperty", property);
        CwmObjects.set(o, "allValuesFrom", filler);
        return o;
    }

    private EObject cardinality(OWLCardinalityRestriction<?> r) {
        EObject o = expr("Ontology::CardinalityRestriction");
        String type = r.getClassExpressionType().getName();
        CwmObjects.setEnum(o, "kind", type.contains("Min") ? "min" : type.contains("Max") ? "max" : "exact");
        CwmObjects.set(o, "cardinality", r.getCardinality());
        boolean data = r.getProperty() instanceof OWLDataPropertyExpression;
        CwmObjects.set(o, "onProperty", data ? dataProperty((OWLDataPropertyExpression) r.getProperty())
                : objectProperty((OWLObjectPropertyExpression) r.getProperty()));
        if (r.isQualified()) {
            CwmObjects.set(o, "onClass", data ? range((OWLDataRange) r.getFiller()) : cls((OWLClassExpression) r.getFiller()));
        }
        return o;
    }

    // ------------------------------------------------------------------ domaines de valeurs et littéraux

    private EObject range(OWLDataRange dr) {
        switch (dr.getDataRangeType()) {
            case DATATYPE:
                return datatype(((OWLDatatype) dr).getIRI());
            case DATATYPE_RESTRICTION: {
                OWLDatatypeRestriction r = (OWLDatatypeRestriction) dr;
                EObject o = expr("Ontology::DatatypeRestriction");
                CwmObjects.set(o, "onDatatype", datatype(r.getDatatype().getIRI()));
                for (OWLFacetRestriction fr : r.facetRestrictions().toList()) {
                    EObject facet = f.create("Ontology::FacetRestriction", "facet" + (++counter));
                    CwmObjects.set(facet, "facet", fr.getFacet().getIRI().toString());
                    CwmObjects.set(facet, "value", literal(fr.getFacetValue()));
                    CwmObjects.add(o, "facet", facet);
                }
                return o;
            }
            case DATA_ONE_OF: {
                EObject o = expr("Ontology::DataOneOf");
                ((OWLDataOneOf) dr).values().forEach(v -> CwmObjects.add(o, "value", literal(v)));
                return o;
            }
            case DATA_UNION_OF:
            case DATA_COMPLEMENT_OF:
                throw new Unsupported(dr.getDataRangeType().getName() + " (hors F_K, section 4.5.4)");
            default:
                throw new Unsupported(dr.getDataRangeType().getName() + " (absent du tableau 4.4, D-17)");
        }
    }

    private EObject literal(OWLLiteral l) {
        EObject o = f.create("Ontology::Literal", "lit" + (++counter));
        CwmObjects.set(o, "lexicalForm", l.getLiteral());
        if (l.hasLang()) {
            CwmObjects.set(o, "language", l.getLang());
        } else {
            CwmObjects.set(o, "datatype", datatype(l.getDatatype().getIRI()));
        }
        return o;
    }

    private EObject annotation(EObject subject, OWLAnnotationProperty property, OWLAnnotationValue value) {
        EObject a = f.create("Ontology::Annotation", "ann" + (++counter));
        CwmObjects.set(a, "subject", subject);
        CwmObjects.set(a, "property", annotationProperty(property.getIRI()));
        if (value.asLiteral().isPresent()) {
            CwmObjects.set(a, "value", literal(value.asLiteral().get()));
        } else if (value.asIRI().isPresent()) {
            CwmObjects.set(a, "valueUri", value.asIRI().get().toString());
        } else {
            throw new Unsupported("valeur d'annotation anonyme (hors F_K)");
        }
        return a;
    }

    // ------------------------------------------------------------------ entités

    private EObject entity(OWLEntity e) {
        if (e.isOWLClass()) {
            return atomic(e.asOWLClass());
        } else if (e.isOWLObjectProperty()) {
            return objectProperty(e.asOWLObjectProperty());
        } else if (e.isOWLDataProperty()) {
            return dataProperty(e.asOWLDataProperty());
        } else if (e.isOWLNamedIndividual()) {
            return individual(e.asOWLNamedIndividual());
        } else if (e.isOWLDatatype()) {
            return datatype(e.getIRI());
        }
        return annotationProperty(e.getIRI());
    }

    /** Entité déjà connue pour cet IRI (pour un sujet d'annotation), ou null. */
    private EObject entityByIri(IRI iri) {
        for (Map<IRI, EObject> m : List.of(classes, objectProperties, dataProperties, individuals, datatypes,
                annotationProperties)) {
            if (m.containsKey(iri)) {
                return m.get(iri);
            }
        }
        return null;
    }

    private EObject atomic(OWLClass c) {
        return named(classes, c.getIRI(), "Ontology::AtomicClass");
    }

    private static OWLClass thing() {
        return OWLManager.getOWLDataFactory().getOWLThing();
    }

    private EObject objectProperty(OWLObjectPropertyExpression p) {
        if (p.isAnonymous()) {
            throw new Unsupported("propriété inverse dans une expression (hors F_K, section 4.5.4)");
        }
        return named(objectProperties, ((OWLObjectProperty) p).getIRI(), "Ontology::ObjectProperty");
    }

    private EObject dataProperty(OWLDataPropertyExpression p) {
        return named(dataProperties, ((OWLDataProperty) p).getIRI(), "Ontology::DataTypeProperty");
    }

    private EObject individual(OWLIndividual i) {
        if (i.isAnonymous()) {
            throw new Unsupported("individu anonyme (hors F_K, section 4.5.4)");
        }
        return named(individuals, ((OWLNamedIndividual) i).getIRI(), "Ontology::Individual");
    }

    private EObject datatype(IRI iri) {
        return named(datatypes, iri, "Ontology::Datatype");
    }

    private EObject annotationProperty(IRI iri) {
        return named(annotationProperties, iri, "Ontology::AnnotationProperty");
    }

    private EObject named(Map<IRI, EObject> index, IRI iri, String metaclass) {
        return index.computeIfAbsent(iri, k -> {
            EObject o = f.create(metaclass, shortName(k.toString()));
            CwmObjects.set(o, "uri", k.toString());
            CwmObjects.add(ontology, "element", o);
            return o;
        });
    }

    static String shortName(String iri) {
        int i = Math.max(iri.lastIndexOf('#'), iri.lastIndexOf('/'));
        String s = i >= 0 && i < iri.length() - 1 ? iri.substring(i + 1) : iri;
        return s.isEmpty() ? iri : s;
    }
}
