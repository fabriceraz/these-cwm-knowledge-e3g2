package mg.univfianar.these.cwmk.ocl;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Outcome;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Cas de test des invariants de la couche Knowledge (expérience E1.3) : pour chaque code
 * 4.1 à 4.7, des cas positifs (P, modèle valide), négatifs (N, violation ciblée) et limites
 * (L, cas que le chapitre admet ou exclut par ailleurs — définitions 4.4, tableaux 4.6 et 4.8 —
 * et dont le verdict révèle un écart entre l'invariant et le reste de la spécification).
 *
 * Chaque cas construit un petit modèle dans un ResourceSet propre et désigne l'objet évalué.
 */
public final class InvariantCases {

    public record Case(String code, String id, String description, Outcome expected, String basis,
                       Function<Builder, EObject> build) {
    }

    /** Verdicts observés sur la version adaptée (noms seuls) et sur la version corrigée de l'invariant. */
    public record Result(Case c, Outcome adapted, Outcome corrected) {
        public boolean adaptedAsExpected() {
            return c.expected() == adapted;
        }

        public boolean correctedAsExpected() {
            return c.expected() == corrected;
        }
    }

    /** Fabrique d'objets d'un cas, placés à la racine d'une même ressource. */
    public static final class Builder {
        private final CwmObjects f;
        private final Resource resource;
        private int counter;

        Builder(CwmObjects f) {
            this.f = f;
            ResourceSetImpl rs = new ResourceSetImpl();
            this.resource = new ResourceImpl(URI.createURI("mem:/case.xmi"));
            rs.getResources().add(resource);
        }

        public EObject root(String metaclass, String name) {
            EObject o = f.create(metaclass, name);
            resource.getContents().add(o);
            return o;
        }

        public EObject root(String metaclass) {
            return root(metaclass, metaclass.substring(metaclass.lastIndexOf(':') + 1).toLowerCase() + (++counter));
        }

        // --- couche Knowledge
        public EObject atomicClass(String name) {
            return CwmObjects.set(root("Ontology::AtomicClass", name), "uri", "urn:k#" + name);
        }

        public EObject objectProperty(String name, Boolean transitive) {
            EObject p = CwmObjects.set(root("Ontology::ObjectProperty", name), "uri", "urn:k#" + name);
            return transitive == null ? p : CwmObjects.set(p, "transitive", transitive);
        }

        public EObject dataProperty(String name) {
            return CwmObjects.set(root("Ontology::DataTypeProperty", name), "uri", "urn:k#" + name);
        }

        public EObject maxCardinality(EObject property, int n) {
            EObject r = root("Ontology::CardinalityRestriction");
            CwmObjects.set(r, "onProperty", property);
            CwmObjects.setEnum(r, "kind", "max");
            return CwmObjects.set(r, "cardinality", n);
        }

        public EObject someValuesFrom(EObject property, EObject filler) {
            EObject r = root("Ontology::SomeValuesFrom");
            CwmObjects.set(r, "onProperty", property);
            return CwmObjects.set(r, "someValuesFrom", filler);
        }

        public EObject subClassOf(EObject sub, EObject sup) {
            EObject a = root("DL::SubClassOf");
            CwmObjects.set(a, "subClass", sub);
            return CwmObjects.set(a, "superClass", sup);
        }

        public EObject subClassOf() {
            return subClassOf(atomicClass("A" + (++counter)), atomicClass("B" + (++counter)));
        }

        public EObject explicitUnit(EObject... axioms) {
            EObject u = root("AcquiredExplicit::ExplicitKnowledge");
            CwmObjects.setEnum(u, "kind", "domain");
            for (EObject a : axioms) {
                CwmObjects.add(u, "content", a);
            }
            return u;
        }

        public EObject acquiredUnit(double confidence, EObject... axioms) {
            EObject u = root("AcquiredExplicit::AcquiredKnowledge");
            CwmObjects.setEnum(u, "kind", "domain");
            CwmObjects.set(u, "confidence", (float) confidence);
            CwmObjects.setEnum(u, "status", "tentative");
            EObject p = f.create("AcquiredExplicit::Provenance", "prov" + (++counter));
            CwmObjects.set(p, "cycle", 1);
            CwmObjects.set(p, "timestamp", "2026-10-22T00:00:00Z");
            CwmObjects.set(u, "provenance", p);
            for (EObject a : axioms) {
                CwmObjects.add(u, "content", a);
            }
            return u;
        }

        public EObject correspondence(String kind, EObject source, EObject target) {
            EObject c = root("Mapping::" + kind + "Correspondence");
            CwmObjects.set(c, "source", source);
            CwmObjects.set(c, "target", target);
            if (kind.equals("Description")) {
                CwmObjects.setEnum(c, "alignment", "unchecked");
            }
            return c;
        }

        public EObject trace(String operation, List<EObject> outputs, List<EObject> produced) {
            EObject t = root("Mapping::TransformationTrace");
            CwmObjects.set(t, "timestamp", "2026-10-22T00:00:00Z");
            CwmObjects.setEnum(t, "operation", operation);
            outputs.forEach(o -> CwmObjects.add(t, "outputs", o));
            produced.forEach(p -> CwmObjects.add(t, "produced", p));
            return t;
        }

        // --- CWM
        public EObject column(String nullable) {
            return CwmObjects.setEnum(root("Relational::Column"), "isNullable", nullable);
        }
    }

    private InvariantCases() {
    }

    public static List<Case> all() {
        List<Case> cases = new ArrayList<>();
        Outcome A = Outcome.ACCEPT;
        Outcome R = Outcome.REJECT;

        // ---------------------------------------------------------------- Code 4.1 roleSimple
        cases.add(new Case("4.1", "P1", "≤1 r, r non transitive, aucune chaîne", A, "code 4.1",
                b -> b.maxCardinality(b.objectProperty("r", false), 1)));
        cases.add(new Case("4.1", "N1", "≤1 r, r transitive", R, "code 4.1",
                b -> b.maxCardinality(b.objectProperty("r", true), 1)));
        cases.add(new Case("4.1", "N2", "≤1 t, t conclusion d'une chaîne r ∘ s ⊑ t", R, "code 4.1",
                b -> {
                    EObject t = b.objectProperty("t", false);
                    EObject chain = b.root("DL::PropertyChain");
                    CwmObjects.add(chain, "properties", b.objectProperty("r", false));
                    CwmObjects.add(chain, "properties", b.objectProperty("s", false));
                    CwmObjects.set(chain, "superProperty", t);
                    return b.maxCardinality(t, 1);
                }));
        cases.add(new Case("4.1", "L1", "≤1 r, attribut transitive non renseigné (r non transitive)", A,
                "Property.transitive [0..1] (fig. 4.4)", b -> b.maxCardinality(b.objectProperty("r", null), 1)));
        cases.add(new Case("4.1", "L2", "≤1 u, u propriété de données (simple par définition)", A,
                "OWL 2 DL : restriction de cardinalité sur une propriété de données",
                b -> b.maxCardinality(b.dataProperty("u"), 1)));

        // ---------------------------------------------------------------- Code 4.2 partition
        cases.add(new Case("4.2", "P1", "axiome dans une seule unité explicite", A, "code 4.2", b -> {
            EObject a = b.subClassOf();
            b.explicitUnit(a);
            return a;
        }));
        cases.add(new Case("4.2", "P2", "axiome dans une seule unité acquise", A, "code 4.2", b -> {
            EObject a = b.subClassOf();
            b.acquiredUnit(0.9, a);
            return a;
        }));
        cases.add(new Case("4.2", "N1", "axiome dans aucune unité", R, "code 4.2", Builder::subClassOf));
        cases.add(new Case("4.2", "N2", "axiome dans une unité explicite et une unité acquise", R, "code 4.2", b -> {
            EObject a = b.subClassOf();
            b.explicitUnit(a);
            b.acquiredUnit(0.9, a);
            return a;
        }));

        // ---------------------------------------------------------------- Code 4.3 confianceBornee
        for (double v : new double[] {0.8, 0.0, 1.0}) {
            cases.add(new Case("4.3", "P(" + v + ")", "confiance " + v, A, "code 4.3",
                    b -> b.acquiredUnit(v, b.subClassOf())));
        }
        for (double v : new double[] {1.5, -0.1}) {
            cases.add(new Case("4.3", "N(" + v + ")", "confiance " + v, R, "code 4.3",
                    b -> b.acquiredUnit(v, b.subClassOf())));
        }

        // ---------------------------------------------------------------- Code 4.4 RealizationCorrespondence
        realization(cases, "P1", "Table → AtomicClass (R1)", A, "Relational::Table", "class");
        realization(cases, "P2", "Olap::Dimension → AtomicClass (O1)", A, "Olap::Dimension", "class");
        realization(cases, "P3", "Olap::Level → AtomicClass (O2)", A, "Olap::Level", "class");
        realization(cases, "P4", "Olap::MemberSelection → AtomicClass (O5)", A, "Olap::MemberSelection", "class");
        realization(cases, "P5", "ForeignKey → ObjectProperty (R5)", A, "Relational::ForeignKey", "objectProperty");
        realization(cases, "P6", "HierarchyLevelAssociation → ObjectProperty (O3)", A,
                "Olap::HierarchyLevelAssociation", "objectProperty");
        realization(cases, "P7", "Column → DataTypeProperty (R2)", A, "Relational::Column", "dataProperty");
        realization(cases, "N1", "Table → ObjectProperty", R, "Relational::Table", "objectProperty");
        realization(cases, "N2", "Column → AtomicClass", R, "Relational::Column", "class");
        realization(cases, "N3", "ForeignKey → DataTypeProperty", R, "Relational::ForeignKey", "dataProperty");
        realization(cases, "N4", "Multidimensional::Dimension → AtomicClass (D-6)", R,
                "Multidimensional::Dimension", "class");
        cases.add(new Case("4.4", "L1", "Table → restriction anonyme ∃r.C (pas un symbole)", R,
                "déf. 4.4 : « réalise » relie une structure à un symbole de même arité",
                b -> b.correspondence("Realization", b.root("Relational::Table"),
                        b.someValuesFrom(b.objectProperty("r", false), b.atomicClass("C")))));

        // ---------------------------------------------------------------- Code 4.5 DescriptionCorrespondence
        description(cases, "P1", "ForeignKey → SubClassOf (R5)", A, "Relational::ForeignKey", "code 4.5");
        description(cases, "P2", "LevelBasedHierarchy → SubClassOf (O4)", A, "Olap::LevelBasedHierarchy", "code 4.5");
        description(cases, "P3", "HierarchyLevelAssociation → SubClassOf (O3)", A,
                "Olap::HierarchyLevelAssociation", "code 4.5");
        description(cases, "P4", "Relationships::Association → SubClassOf", A, "Relationships::Association", "code 4.5");
        description(cases, "N1", "Table → SubClassOf", R, "Relational::Table", "code 4.5");
        cases.add(new Case("4.5", "N2", "ForeignKey → ClassAssertion (axiome d'ABox)", R, "code 4.5",
                b -> {
                    EObject ca = b.root("DL::ClassAssertion");
                    CwmObjects.set(ca, "individual", b.root("Ontology::Individual", "i"));
                    CwmObjects.set(ca, "type", b.atomicClass("C"));
                    return b.correspondence("Description", b.root("Relational::ForeignKey"), ca);
                }));
        description(cases, "L1", "Column → SubClassOf (R2 : « décrit », tableau 4.6 ; colonne note, tableau 4.8)", A,
                "Relational::Column", "tableaux 4.6 et 4.8");
        description(cases, "L2", "Level → DisjointClasses (O2 : « décrit », tableau 4.6 ; niveaux, tableau 4.8)", A,
                "Olap::Level", "tableaux 4.6 et 4.8");
        cases.add(new Case("4.5", "L3", "BusinessNomenclature::Concept → AtomicClass (N1 : « décrit », tableau 4.6)", A,
                "tableau 4.6 (règle N1)",
                b -> b.correspondence("Description", b.root("BusinessNomenclature::Concept"), b.atomicClass("C"))));
        cases.add(new Case("4.5", "L4", "MemberSelection → C_S ⊑ C_L0 (O5, tableau 4.6 ; D-32)", A,
                "tableau 4.6 (règle O5) et code 4.7",
                b -> b.correspondence("Description", b.root("Olap::MemberSelection"), b.subClassOf())));

        // ---------------------------------------------------------------- Code 4.6 ConstraintCorrespondence
        constraint(cases, "P1", "CheckConstraint → axiome (R6)", A, b -> b.root("Relational::CheckConstraint"));
        constraint(cases, "P2", "PrimaryKey (UniqueKey) → HasKey (R4)", A, b -> b.root("Relational::PrimaryKey"));
        constraint(cases, "P3", "ForeignKey (KeyRelationship) → axiome (R5)", A, b -> b.root("Relational::ForeignKey"));
        constraint(cases, "P4", "Column NOT NULL → axiome (R3)", A, b -> b.column("columnNoNulls"));
        constraint(cases, "N1", "Column nullable → axiome", R, b -> b.column("columnNullable"));
        cases.add(new Case("4.6", "L1", "HierarchyLevelAssociation → C_Li ⊑ ≤1 r_i (O3 : « contraint », tableau 4.6)", A,
                "tableau 4.6 (règle O3)",
                b -> b.correspondence("Constraint", b.root("Olap::HierarchyLevelAssociation"), b.subClassOf())));
        constraint(cases, "N2", "Table → axiome", R, b -> b.root("Relational::Table"));
        cases.add(new Case("4.6", "N3", "CheckConstraint → AtomicClass (pas un axiome)", R, "code 4.6",
                b -> b.correspondence("Constraint", b.root("Relational::CheckConstraint"), b.atomicClass("C"))));

        // ---------------------------------------------------------------- Code 4.7 sourceTracee
        cases.add(new Case("4.7", "P1", "md2k : la sortie C est reliée par une correspondance produite", A, "code 4.7",
                b -> {
                    EObject c = b.atomicClass("C");
                    return b.trace("md2k", List.of(c), List.of(b.correspondence("Realization", b.root("Relational::Table"), c)));
                }));
        cases.add(new Case("4.7", "N1", "md2k : la sortie D n'est reliée par aucune correspondance produite", R,
                "code 4.7", b -> {
                    EObject c = b.atomicClass("C");
                    EObject d = b.atomicClass("D");
                    return b.trace("md2k", List.of(c, d),
                            List.of(b.correspondence("Realization", b.root("Relational::Table"), c)));
                }));
        cases.add(new Case("4.7", "N2", "k2md : la CheckConstraint produite n'est reliée à rien", R, "code 4.7",
                b -> b.trace("k2md", List.of(b.root("Relational::CheckConstraint")), List.of())));
        cases.add(new Case("4.7", "P2", "createCorrespondence : l'implication ne s'applique pas", A, "code 4.7",
                b -> b.trace("createCorrespondence", List.of(b.atomicClass("C")), List.of())));
        return cases;
    }

    private static void realization(List<Case> cases, String id, String description, Outcome expected,
                                    String source, String target) {
        cases.add(new Case("4.4", id, description, expected, "code 4.4", b -> b.correspondence("Realization",
                b.root(source), switch (target) {
                    case "class" -> b.atomicClass("C");
                    case "objectProperty" -> b.objectProperty("r", false);
                    default -> b.dataProperty("u");
                })));
    }

    private static void description(List<Case> cases, String id, String description, Outcome expected, String source,
                                    String basis) {
        cases.add(new Case("4.5", id, description, expected, basis,
                b -> b.correspondence("Description", b.root(source), source.endsWith("Level")
                        ? disjoint(b) : b.subClassOf())));
    }

    private static EObject disjoint(Builder b) {
        EObject d = b.root("DL::DisjointClasses");
        CwmObjects.add(d, "classes", b.atomicClass("L1"));
        CwmObjects.add(d, "classes", b.atomicClass("L2"));
        return d;
    }

    private static void constraint(List<Case> cases, String id, String description, Outcome expected,
                                   Function<Builder, EObject> source) {
        cases.add(new Case("4.6", id, description, expected, "code 4.6",
                b -> b.correspondence("Constraint", source.apply(b), b.subClassOf())));
    }

    /** Exécute tous les cas sur les versions adaptée et corrigée ; chaque cas a son propre ResourceSet. */
    public static List<Result> run(KnowledgeInvariants invariants, CwmObjects objects) {
        List<Result> results = new ArrayList<>();
        for (Case c : all()) {
            EObject target = c.build().apply(new Builder(objects));
            KnowledgeInvariants.Invariant inv = invariants.byCode(c.code());
            results.add(new Result(c, invariants.evaluate(inv, Variant.ADAPTED, target),
                    invariants.evaluate(inv, Variant.CORRECTED, target)));
        }
        return results;
    }
}
