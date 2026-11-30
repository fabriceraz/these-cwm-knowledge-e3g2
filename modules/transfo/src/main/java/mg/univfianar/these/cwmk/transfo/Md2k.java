package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.transfo.TransfoContext.Application;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Transformation T_MD→K (chapitre 4, tableau 4.6 ; spec/regles-transformation.md), écrite en
 * Java (écart D-2), une classe par règle. Chaque application crée les éléments cibles, les
 * correspondances μ du type indiqué et une {@code TransformationTrace} md2k ; les axiomes vont
 * dans l'unité {@code ExplicitKnowledge} « schéma CWM ».
 *
 * Ordre : symboles d'abord (R1, O1, O2, N1), puis propriétés et axiomes (R2–R6, O2 disjonction,
 * O3–O5, N2, N3). Les tables de faits ne sont pas transformées, sauf sélection explicite.
 */
public final class Md2k {

    public static final String XSD = "http://www.w3.org/2001/XMLSchema#";
    public static final String OWL_THING = "http://www.w3.org/2002/07/owl#Thing";
    public static final String RDFS_LITERAL = "http://www.w3.org/2000/01/rdf-schema#Literal";
    public static final String RDFS_LABEL = "http://www.w3.org/2000/01/rdf-schema#label";
    public static final String SKOS = "http://www.w3.org/2004/02/skos/core#";

    /**
     * @param tables     tables à transformer (null : toutes, sauf les tables de faits)
     * @param factTables tables de faits, exclues par défaut
     * @param withChain  règle O4 (option) : chaîne de propriétés le long de la hiérarchie
     */
    public record Config(Set<String> tables, Set<String> factTables, boolean withChain) {
        public static Config all() {
            return new Config(null, Set.of(), false);
        }
    }

    private final TransfoContext ctx;
    private final Config config;

    public Md2k(TransfoContext ctx, Config config) {
        this.ctx = ctx;
        this.config = config;
    }

    public TransfoContext context() {
        return ctx;
    }

    /** Applique T_MD→K aux modèles CWM donnés (racines). */
    public void run(List<EObject> cwmRoots) {
        List<EObject> all = new ArrayList<>();
        for (EObject root : cwmRoots) {
            all.add(root);
            root.eAllContents().forEachRemaining(all::add);
        }
        List<EObject> tables = all.stream().filter(o -> is(o, "Table")).filter(this::selected).toList();
        List<EObject> dimensions = all.stream().filter(o -> o.eClass().getName().equals("Dimension")
                && o.eClass().getEPackage().getName().equals("Olap")).toList();
        List<EObject> concepts = all.stream().filter(o -> is(o, "Concept")
                && o.eClass().getEPackage().getName().equals("BusinessNomenclature")).toList();
        List<EObject> terms = all.stream().filter(o -> is(o, "Term")).toList();

        // symboles
        tables.forEach(t -> R1TableToConcept.apply(this, t));
        dimensions.forEach(d -> O1DimensionToBaseConcept.apply(this, d));
        dimensions.forEach(d -> O2LevelsToConcepts.apply(this, d));
        concepts.forEach(c -> N1ConceptToClass.apply(this, c));
        // propriétés et axiomes
        for (EObject t : tables) {
            columns(t).stream().filter(c -> !isForeignKeyColumn(t, c)).forEach(c -> R2ColumnToDataProperty.apply(this, t, c));
        }
        for (EObject t : tables) {
            foreignKeys(t).forEach(fk -> R5ForeignKeyToObjectProperty.apply(this, t, fk));
        }
        for (EObject t : tables) {
            columns(t).stream().filter(c -> !isForeignKeyColumn(t, c) && notNull(c))
                    .forEach(c -> R3NotNullColumn.apply(this, t, c));
            keys(t).forEach(k -> R4KeyToHasKey.apply(this, t, k));
            checks(t).forEach(k -> R6CheckToDatatypeRestriction.apply(this, t, k));
        }
        all.stream().filter(o -> o.eClass().getName().equals("Constraint") && etl(o))
                .forEach(c -> R6CheckToDatatypeRestriction.applyEtl(this, c));
        for (EObject d : dimensions) {
            for (EObject h : hierarchies(d)) {
                O3LevelAssociations.apply(this, d, h);
                if (config.withChain()) {
                    O4HierarchyChain.apply(this, d, h);
                }
            }
            memberSelections(d).forEach(s -> O5MemberSelection.apply(this, d, s));
        }
        terms.forEach(t -> N2TermToLabel.apply(this, t));
        terms.forEach(t -> N3BroaderTerm.apply(this, t));
        concepts.forEach(c -> N3BroaderTerm.applyRelated(this, c));
    }

    // ------------------------------------------------------------------ règles Relational

    /** R1 : table T → concept C_T (réalise). */
    static final class R1TableToConcept {
        static void apply(Md2k m, EObject t) {
            Application a = m.ctx.begin(RuleId.R1, t);
            EObject c = a.symbol(t, "Table:" + name(t), "Ontology::AtomicClass", name(t));
            a.realise(t, c);
            a.end("md2k");
        }
    }

    /** R2 : colonne c (hors FK) → u_c ; ∃u_c.⊤ ⊑ C_T ; ⊤ ⊑ ∀u_c.dt(c) ; u_c fonctionnelle (réalise, décrit). */
    static final class R2ColumnToDataProperty {
        static void apply(Md2k m, EObject t, EObject c) {
            Application a = m.ctx.begin(RuleId.R2, c);
            EObject ct = m.concept(a, t);
            EObject u = m.dataProperty(a, t, c);
            a.realise(c, u);
            if (a.outputs.contains(u)) {
                CwmObjects.set(u, "functional", Boolean.TRUE);
            } else {
                m.ctx.log(RuleId.R2, "fonctionnalité non posée sur le symbole existant " + CwmObjects.get(u, "uri") + " (D-29)");
            }
            EObject domain = m.subClassOf(a, m.some(a, u, a.entity("Ontology::Datatype", RDFS_LITERAL)), ct);
            EObject range = m.subClassOf(a, a.entity("Ontology::AtomicClass", OWL_THING), m.all(a, u, m.datatype(a, c)));
            a.decrit(c, domain);
            a.decrit(c, range);
            a.end("md2k");
        }
    }

    /** R3 : colonne c NOT NULL → C_T ⊑ ∃u_c.dt(c) (contraint). */
    static final class R3NotNullColumn {
        static void apply(Md2k m, EObject t, EObject c) {
            Application a = m.ctx.begin(RuleId.R3, c);
            EObject ax = m.subClassOf(a, m.concept(a, t), m.some(a, m.dataProperty(a, t, c), m.datatype(a, c)));
            a.contraint(c, ax);
            a.end("md2k");
        }
    }

    /** R4 : clé primaire ou unique sur c → HasKey(C_T, u_c) (contraint). */
    static final class R4KeyToHasKey {
        static void apply(Md2k m, EObject t, EObject key) {
            Application a = m.ctx.begin(RuleId.R4, key);
            EObject ax = a.axiom("DL::HasKey");
            CwmObjects.set(ax, "keyClass", m.concept(a, t));
            for (EObject c : list(key, "feature")) {
                EObject fk = m.foreignKeyOf(t, c);
                CwmObjects.add(ax, "properties", fk != null ? m.objectProperty(a, t, fk) : m.dataProperty(a, t, c));
            }
            a.contraint(key, ax);
            a.end("md2k");
        }
    }

    /** R5 : clé étrangère f de T vers T′ → r_f ; domaine ; co-domaine ; ≤1 ; ∃ si non nulle (réalise, décrit, contraint). */
    static final class R5ForeignKeyToObjectProperty {
        static void apply(Md2k m, EObject t, EObject fk) {
            Application a = m.ctx.begin(RuleId.R5, fk);
            EObject ct = m.concept(a, t);
            EObject r = m.objectProperty(a, t, fk);
            a.realise(fk, r);
            EObject target = m.referencedTable(fk);
            EObject ctp = target == null ? null : m.conceptIfAny(a, target);
            EObject thing = a.entity("Ontology::AtomicClass", OWL_THING);
            a.decrit(fk, m.subClassOf(a, m.some(a, r, thing), ct));
            if (ctp != null) {
                a.decrit(fk, m.subClassOf(a, thing, m.all(a, r, ctp)));
            } else {
                m.ctx.log(RuleId.R5, "table référencée sans concept (ni transformée ni alignée) : co-domaine omis pour " + name(fk));
            }
            EObject max = m.subClassOf(a, ct, m.cardinality(a, r, "max", 1));
            a.decrit(fk, max);
            a.contraint(fk, max);
            if (ctp != null && list(fk, "feature").stream().allMatch(Md2k::notNull)) {
                EObject some = m.subClassOf(a, ct, m.some(a, r, ctp));
                a.decrit(fk, some);
                a.contraint(fk, some);
            }
            a.end("md2k");
        }
    }

    /**
     * R6 : CHECK de forme reconnue (=, <, <=, >, >=, BETWEEN avec constantes ; IN → DataOneOf)
     * → ⊤ ⊑ ∀u_c.dt(c)[facettes] (contraint). Une contrainte de contrôle ETL créée par K2 n'a pas
     * de forme SQL reconnue : elle est retraduite par la correspondance « contraint » que K2 a créée
     * (proposition 4.5 (ii), éléments de preuve).
     */
    static final class R6CheckToDatatypeRestriction {
        private static final Pattern BETWEEN = Pattern.compile("^\"?(\\w+)\"?\\s+BETWEEN\\s+(-?[\\d.]+)\\s+AND\\s+(-?[\\d.]+)$",
                Pattern.CASE_INSENSITIVE);
        private static final Pattern COMPARE = Pattern.compile("^\"?(\\w+)\"?\\s*(<=|>=|<|>|=)\\s*(-?[\\d.]+)$");
        private static final Pattern IN = Pattern.compile("^\"?(\\w+)\"?\\s+IN\\s*\\(([^)]*)\\)$", Pattern.CASE_INSENSITIVE);

        static void apply(Md2k m, EObject t, EObject check) {
            List<EObject> cols = list(check, "constrainedElement");
            String clause = ((String) CwmObjects.get((EObject) CwmObjects.get(check, "body"), "body")).strip();
            while (clause.startsWith("(") && clause.endsWith(")")) {
                clause = clause.substring(1, clause.length() - 1).strip();
            }
            Matcher b = BETWEEN.matcher(clause);
            Matcher c = COMPARE.matcher(clause);
            Matcher in = IN.matcher(clause);
            if (cols.size() != 1 || !(b.matches() || c.matches() || in.matches())) {
                m.ctx.log(RuleId.R6, "forme non reconnue, non traduite : " + clause);
                return;
            }
            EObject col = cols.get(0);
            Application a = m.ctx.begin(RuleId.R6, check);
            EObject dt = m.datatype(a, col);
            EObject range;
            if (in.matches()) {
                range = a.expression("Ontology::DataOneOf");
                for (String v : in.group(2).split(",")) {
                    CwmObjects.add(range, "value", m.literal(v.strip().replaceAll("^'|'$", ""), dt));
                }
            } else {
                range = a.expression("Ontology::DatatypeRestriction");
                CwmObjects.set(range, "onDatatype", dt);
                if (b.matches()) {
                    CwmObjects.add(range, "facet", m.facet("minInclusive", b.group(2), dt));
                    CwmObjects.add(range, "facet", m.facet("maxInclusive", b.group(3), dt));
                } else {
                    String op = c.group(2);
                    if (op.equals("=")) {
                        CwmObjects.add(range, "facet", m.facet("minInclusive", c.group(3), dt));
                        CwmObjects.add(range, "facet", m.facet("maxInclusive", c.group(3), dt));
                    } else {
                        CwmObjects.add(range, "facet", m.facet(switch (op) {
                            case "<" -> "maxExclusive";
                            case "<=" -> "maxInclusive";
                            case ">" -> "minExclusive";
                            default -> "minInclusive";
                        }, c.group(3), dt));
                    }
                }
            }
            EObject ax = m.subClassOf(a, a.entity("Ontology::AtomicClass", OWL_THING), m.all(a, m.dataProperty(a, t, col), range));
            a.contraint(check, ax);
            a.end("md2k");
        }

        static void applyEtl(Md2k m, EObject constraint) {
            EObject axiom = m.existingConstraintTarget(constraint);
            if (axiom == null) {
                m.ctx.log(RuleId.R6, "contrainte ETL sans correspondance « contraint » : non traduite " + name(constraint));
                return;
            }
            Application a = m.ctx.begin(RuleId.R6, constraint);
            EObject copy = EcoreUtil.copy(axiom);
            CwmObjects.set(copy, "name", "ax-" + RuleId.R6 + "-etl-" + name(constraint));
            CwmObjects.add(m.ctx.ontology(), "element", copy);
            CwmObjects.add(m.ctx.unit(), "content", copy);
            a.outputs.add(copy);
            m.ctx.counts().get(RuleId.R6).axioms++;
            a.contraint(constraint, copy);
            a.end("md2k");
        }
    }

    // ------------------------------------------------------------------ règles OLAP

    /** O1 : dimension D de niveau de base L0 → concept C_L0 (réalise). */
    static final class O1DimensionToBaseConcept {
        static void apply(Md2k m, EObject d) {
            List<EObject> levels = m.levels(d);
            Application a = m.ctx.begin(RuleId.O1, d);
            String base = levels.isEmpty() ? name(d) : name(levels.get(0));
            EObject c = a.symbol(d, "Dimension:" + name(d), "Ontology::AtomicClass", base);
            a.realise(d, c);
            a.end("md2k");
            if (!levels.isEmpty()) {
                m.baseConcept.put(levels.get(0), c);
            }
        }
    }

    /** O2 : niveau L_i (i > 0) → concept C_Li (réalise) ; niveaux deux à deux disjoints (décrit). */
    static final class O2LevelsToConcepts {
        static void apply(Md2k m, EObject d) {
            List<EObject> levels = m.levels(d);
            for (int i = 1; i < levels.size(); i++) {
                EObject level = levels.get(i);
                Application a = m.ctx.begin(RuleId.O2, level);
                a.realise(level, a.symbol(level, "Level:" + name(d) + "/" + name(level), "Ontology::AtomicClass", name(level)));
                if (i == levels.size() - 1) {
                    EObject disjoint = a.axiom("DL::DisjointClasses");
                    levels.forEach(l -> CwmObjects.add(disjoint, "classes", m.levelConcept(l)));
                    levels.subList(1, levels.size()).forEach(l -> a.decrit(l, disjoint));
                }
                a.end("md2k");
            }
        }
    }

    /**
     * O3 : association L_i → L_i+1 → r_i ; C_Li ⊑ ∃r_i.C_Li+1 ; C_Li ⊑ ≤1 r_i (réalise, décrit,
     * contraint). L'axiome ≤1 n'est produit que si la hiérarchie est déclarée stricte (D-19).
     */
    static final class O3LevelAssociations {
        static void apply(Md2k m, EObject d, EObject h) {
            List<EObject> hla = list(h, "hierarchyLevelAssociation");
            boolean strict = OlapModels.isStrict(h);
            for (int i = 0; i + 1 < hla.size(); i++) {
                EObject assoc = hla.get(i);
                EObject child = (EObject) CwmObjects.get(assoc, "currentLevel");
                EObject parent = (EObject) CwmObjects.get(hla.get(i + 1), "currentLevel");
                Application a = m.ctx.begin(RuleId.O3, assoc);
                EObject r = a.symbol(assoc, "Association:" + name(d) + "/" + name(child), "Ontology::ObjectProperty",
                        name(child) + "_" + name(parent));
                a.realise(assoc, r);
                EObject some = m.subClassOf(a, m.levelConcept(child), m.some(a, r, m.levelConcept(parent)));
                a.decrit(assoc, some);
                a.contraint(assoc, some);
                if (strict) {
                    EObject max = m.subClassOf(a, m.levelConcept(child), m.cardinality(a, r, "max", 1));
                    a.decrit(assoc, max);
                    a.contraint(assoc, max);
                } else {
                    m.ctx.log(RuleId.O3, "hiérarchie " + name(h) + " non déclarée stricte : pas d'axiome ≤1 (D-19)");
                }
                a.end("md2k");
            }
        }
    }

    /** O4 (option) : hiérarchie L0 → … → Ln → r* ; r_0 ∘ … ∘ r_n-1 ⊑ r* (décrit). */
    static final class O4HierarchyChain {
        static void apply(Md2k m, EObject d, EObject h) {
            List<EObject> hla = list(h, "hierarchyLevelAssociation");
            if (hla.size() < 3) {
                return;
            }
            Application a = m.ctx.begin(RuleId.O4, h);
            EObject star = a.symbol(h, "Hierarchy:" + name(d) + "/" + name(h), "Ontology::ObjectProperty", name(h) + "_star");
            EObject chain = a.axiom("DL::PropertyChain");
            for (int i = 0; i + 1 < hla.size(); i++) {
                CwmObjects.add(chain, "properties", m.ctx.realized(hla.get(i)));
            }
            CwmObjects.set(chain, "superProperty", star);
            a.decrit(h, chain);
            a.end("md2k");
        }
    }

    /** O5 : sélection de membres S de D → C_S ⊑ C_L0 (réalise ; décrit ajoutée, D-32). */
    static final class O5MemberSelection {
        static void apply(Md2k m, EObject d, EObject s) {
            Application a = m.ctx.begin(RuleId.O5, s);
            EObject cs = a.symbol(s, "MemberSelection:" + name(d) + "/" + name(s), "Ontology::AtomicClass", name(s));
            a.realise(s, cs);
            EObject base = m.ctx.realized(d);
            if (base == null) {
                m.ctx.log(RuleId.O5, "dimension sans concept de base : " + name(d));
            } else {
                EObject ax = m.subClassOf(a, cs, base);
                a.decrit(s, ax);
            }
            a.end("md2k");
        }
    }

    // ------------------------------------------------------------------ règles Business Nomenclature

    /** N1 : concept métier → concept (décrit, D-24). */
    static final class N1ConceptToClass {
        static void apply(Md2k m, EObject concept) {
            Application a = m.ctx.begin(RuleId.N1, concept);
            EObject c = a.symbol(concept, "Concept:" + name(concept), "Ontology::AtomicClass", name(concept));
            m.businessConcept.put(concept, c);
            a.decrit(concept, c);
            a.end("md2k");
        }
    }

    /** N2 : terme → annotation rdfs:label du concept (non inscrite comme sortie, D-32). */
    static final class N2TermToLabel {
        static void apply(Md2k m, EObject term) {
            Application a = m.ctx.begin(RuleId.N2, term);
            for (EObject concept : list(term, "concept")) {
                EObject c = m.businessConcept.get(concept);
                if (c != null) {
                    m.annotate(a, c, RDFS_LABEL, name(term), null);
                }
            }
            a.end("md2k");
        }
    }

    /**
     * N3 : relation « plus général que » → annotation skos:broader (aucune relation d'inclusion
     * n'est déclarable dans le CWM, D-8) ; {@code relatedConcept} → annotation skos:related.
     */
    static final class N3BroaderTerm {
        static void apply(Md2k m, EObject term) {
            for (EObject narrower : list(term, "narrowerTerm")) {
                Application a = m.ctx.begin(RuleId.N3, narrower);
                for (EObject broad : list(term, "concept")) {
                    for (EObject spec : list(narrower, "concept")) {
                        EObject cs = m.businessConcept.get(spec);
                        EObject cb = m.businessConcept.get(broad);
                        if (cs != null && cb != null) {
                            m.annotate(a, cs, SKOS + "broader", null, (String) CwmObjects.get(cb, "uri"));
                        }
                    }
                }
                a.end("md2k");
            }
        }

        static void applyRelated(Md2k m, EObject concept) {
            for (EObject related : list(concept, "relatedConcept")) {
                Application a = m.ctx.begin(RuleId.N3, concept);
                EObject c1 = m.businessConcept.get(concept);
                EObject c2 = m.businessConcept.get(related);
                if (c1 != null && c2 != null) {
                    m.annotate(a, c1, SKOS + "related", null, (String) CwmObjects.get(c2, "uri"));
                }
                a.end("md2k");
            }
        }
    }

    // ------------------------------------------------------------------ aides

    private final Map<EObject, EObject> baseConcept = new java.util.HashMap<>();
    private final Map<EObject, EObject> businessConcept = new java.util.HashMap<>();

    EObject concept(Application a, EObject table) {
        EObject c = conceptIfAny(a, table);
        if (c == null) {
            throw new IllegalStateException("No concept for table " + name(table));
        }
        return c;
    }

    /** Concept d'une table : réalisé, ou aligné si la table n'est pas transformée (ex. Etudiant). */
    EObject conceptIfAny(Application a, EObject table) {
        EObject c = ctx.realized(table);
        if (c != null) {
            return c;
        }
        if (selected(table)) {
            return a.symbol(table, "Table:" + name(table), "Ontology::AtomicClass", name(table));
        }
        return a.symbolIfAligned(table, "Table:" + name(table));
    }

    EObject levelConcept(EObject level) {
        EObject c = baseConcept.containsKey(level) ? baseConcept.get(level) : ctx.realized(level);
        if (c == null) {
            throw new IllegalStateException("No concept for level " + name(level));
        }
        return c;
    }

    EObject dataProperty(Application a, EObject t, EObject c) {
        return a.symbol(c, "Column:" + name(t) + "." + name(c), "Ontology::DataTypeProperty", name(t) + "_" + name(c));
    }

    EObject objectProperty(Application a, EObject t, EObject fk) {
        String cols = String.join(",", list(fk, "feature").stream().map(Md2k::name).toList());
        return a.symbol(fk, "ForeignKey:" + name(t) + "(" + cols + ")", "Ontology::ObjectProperty",
                name(t) + "_" + cols.replace(',', '_'));
    }

    EObject datatype(Application a, EObject column) {
        EObject type = (EObject) CwmObjects.get(column, "type");
        String sql = type == null ? "" : name(type).toUpperCase();
        String xsd;
        if (sql.contains("INT")) {
            xsd = "integer";
        } else if (sql.contains("DECIMAL") || sql.contains("NUMERIC")) {
            xsd = "decimal";
        } else if (sql.contains("DOUBLE") || sql.contains("REAL") || sql.contains("FLOAT")) {
            xsd = "double";
        } else if (sql.contains("BOOL")) {
            xsd = "boolean";
        } else if (sql.equals("DATE")) {
            xsd = "date";
        } else if (sql.contains("TIMESTAMP")) {
            xsd = "dateTime";
        } else {
            xsd = "string";
        }
        return a.entity("Ontology::Datatype", XSD + xsd);
    }

    EObject subClassOf(Application a, EObject sub, EObject sup) {
        EObject ax = a.axiom("DL::SubClassOf");
        CwmObjects.set(ax, "subClass", sub);
        CwmObjects.set(ax, "superClass", sup);
        return ax;
    }

    EObject some(Application a, EObject property, EObject filler) {
        EObject e = a.expression("Ontology::SomeValuesFrom");
        CwmObjects.set(e, "onProperty", property);
        CwmObjects.set(e, "someValuesFrom", filler);
        return e;
    }

    EObject all(Application a, EObject property, EObject filler) {
        EObject e = a.expression("Ontology::AllValuesFrom");
        CwmObjects.set(e, "onProperty", property);
        CwmObjects.set(e, "allValuesFrom", filler);
        return e;
    }

    EObject cardinality(Application a, EObject property, String kind, int n) {
        EObject e = a.expression("Ontology::CardinalityRestriction");
        CwmObjects.set(e, "onProperty", property);
        CwmObjects.setEnum(e, "kind", kind);
        CwmObjects.set(e, "cardinality", n);
        return e;
    }

    EObject literal(String lexical, EObject datatype) {
        EObject l = ctx.f.create("Ontology::Literal", "lit-" + lexical);
        CwmObjects.set(l, "lexicalForm", lexical);
        CwmObjects.set(l, "datatype", datatype);
        return l;
    }

    EObject facet(String facet, String value, EObject datatype) {
        EObject fr = ctx.f.create("Ontology::FacetRestriction", "facet-" + facet);
        CwmObjects.set(fr, "facet", XSD + facet);
        CwmObjects.set(fr, "value", literal(value, datatype));
        return fr;
    }

    void annotate(Application a, EObject subject, String property, String literal, String iri) {
        EObject ann = ctx.f.create("Ontology::Annotation", "ann-" + name(subject));
        CwmObjects.set(ann, "subject", subject);
        CwmObjects.set(ann, "property", a.entity("Ontology::AnnotationProperty", property));
        if (literal != null) {
            CwmObjects.set(ann, "value", literal(literal, a.entity("Ontology::Datatype", XSD + "string")));
        } else {
            CwmObjects.set(ann, "valueUri", iri);
        }
        CwmObjects.add(ctx.ontology(), "annotation", ann);
    }

    /** Axiome visé par une correspondance « contraint » existante de {@code source} (K2), ou null. */
    EObject existingConstraintTarget(EObject source) {
        return ctx.constraintTargetOf(source);
    }

    boolean selected(EObject table) {
        String n = name(table);
        return config.tables() != null ? config.tables().contains(n) : !config.factTables().contains(n);
    }

    List<EObject> levels(EObject dimension) {
        List<EObject> hs = hierarchies(dimension);
        if (!hs.isEmpty()) {
            return list(hs.get(0), "hierarchyLevelAssociation").stream()
                    .map(x -> (EObject) CwmObjects.get(x, "currentLevel")).toList();
        }
        return list(dimension, "memberSelection").stream().filter(o -> is(o, "Level")).toList();
    }

    static List<EObject> hierarchies(EObject dimension) {
        return list(dimension, "hierarchy").stream().filter(o -> is(o, "LevelBasedHierarchy")).toList();
    }

    static List<EObject> memberSelections(EObject dimension) {
        return list(dimension, "memberSelection").stream().filter(o -> o.eClass().getName().equals("MemberSelection")).toList();
    }

    public static List<EObject> columns(EObject table) {
        return list(table, "feature").stream().filter(o -> is(o, "Column")).toList();
    }

    public static List<EObject> foreignKeys(EObject table) {
        return list(table, "ownedElement").stream().filter(o -> is(o, "ForeignKey"))
                .sorted(Comparator.comparing(Md2k::name)).toList();
    }

    public static List<EObject> keys(EObject table) {
        return list(table, "ownedElement").stream().filter(o -> is(o, "PrimaryKey") || is(o, "UniqueConstraint")).toList();
    }

    static List<EObject> checks(EObject table) {
        return list(table, "ownedElement").stream().filter(o -> is(o, "CheckConstraint")).toList();
    }

    EObject foreignKeyOf(EObject table, EObject column) {
        return foreignKeys(table).stream().filter(fk -> list(fk, "feature").contains(column)).findFirst().orElse(null);
    }

    boolean isForeignKeyColumn(EObject table, EObject column) {
        return foreignKeyOf(table, column) != null;
    }

    EObject referencedTable(EObject fk) {
        EObject key = (EObject) CwmObjects.get(fk, "uniqueKey");
        return key == null ? null : key.eContainer();
    }

    static boolean notNull(EObject column) {
        return "columnNoNulls".equals(CwmObjects.get(column, "isNullable").toString());
    }

    static boolean etl(EObject constraint) {
        EObject body = (EObject) CwmObjects.get(constraint, "body");
        return body != null && "ETL".equals(CwmObjects.get(body, "language"));
    }

    static boolean is(EObject o, String metaclass) {
        return o.eClass().getName().equals(metaclass);
    }

    public static String name(EObject o) {
        return (String) CwmObjects.get(o, "name");
    }

    @SuppressWarnings("unchecked")
    public static List<EObject> list(EObject o, String feature) {
        return (List<EObject>) CwmObjects.get(o, feature);
    }
}
