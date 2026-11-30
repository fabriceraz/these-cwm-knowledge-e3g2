package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.transfo.TransfoContext.Application;
import org.eclipse.emf.ecore.EObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transformation T_K→MD (chapitre 4, tableau 4.7), écrite en Java (écart D-2), une classe par
 * règle. Précondition : les symboles de l'axiome sont réalisés (cibles de correspondances
 * « réalise »). Les axiomes d'aucune des formes K1–K6, ou dont un symbole n'est pas réalisé,
 * restent dans la couche Knowledge sans structure CWM.
 *
 * K5 renforce la sémantique sur les données (proposition 4.4 (ii)) : elle n'est appliquée que
 * sur décision explicite ({@link #allowNotNull}), et la décision est inscrite dans le journal.
 */
public final class K2md {

    /** Sort d'un axiome soumis à T_K→MD. */
    public record Outcome(EObject axiom, RuleId rule, String result) {
    }

    private final TransfoContext ctx;
    private final boolean allowNotNull;
    /**
     * Fonction d'identité des individus (D-37) : colonnes identifiantes par table, la clé primaire à défaut.
     * Non vide : K3 corrigée (D-38) ; vide : K3 telle qu'écrite (comportement par défaut, décision du 22/10/2026).
     */
    private final Map<String, List<String>> identities;
    private final List<Outcome> outcomes = new ArrayList<>();
    private int counter;

    public K2md(TransfoContext ctx, boolean allowNotNull) {
        this(ctx, allowNotNull, Map.of());
    }

    public K2md(TransfoContext ctx, boolean allowNotNull, Map<String, List<String>> identities) {
        this.ctx = ctx;
        this.allowNotNull = allowNotNull;
        this.identities = Map.copyOf(identities);
    }

    public List<Outcome> outcomes() {
        return outcomes;
    }

    public void run(List<EObject> axioms) {
        for (EObject ax : axioms) {
            String type = ax.eClass().getName();
            RuleId rule = null;
            String result;
            if (type.equals("SubClassOf") && K1RangeToCheck.matches(this, ax)) {
                rule = RuleId.K1;
                result = K1RangeToCheck.apply(this, ax);
            } else if (type.equals("DisjointClasses") && K2DisjointToEtlControl.matches(this, ax)) {
                rule = RuleId.K2;
                result = K2DisjointToEtlControl.apply(this, ax);
            } else if (type.equals("SubClassOf") && K3MaxOneToUniqueness.matches(this, ax)) {
                rule = RuleId.K3;
                result = K3MaxOneToUniqueness.apply(this, ax);
            } else if (type.equals("HasKey") && K4HasKeyToUnique.matches(this, ax)) {
                rule = RuleId.K4;
                result = K4HasKeyToUnique.apply(this, ax);
            } else if (type.equals("SubClassOf") && K5SomeToNotNull.matches(this, ax)) {
                rule = RuleId.K5;
                result = K5SomeToNotNull.apply(this, ax);
            } else if (type.equals("SubClassOf") && K6SubClassToMemberSelection.matches(this, ax)) {
                rule = RuleId.K6;
                result = K6SubClassToMemberSelection.apply(this, ax);
            } else {
                result = "aucune structure : l'axiome reste dans la couche Knowledge";
            }
            outcomes.add(new Outcome(ax, rule, result));
        }
    }

    // ------------------------------------------------------------------ K1

    /** K1 : ⊤ ⊑ ∀u.dt[facettes] (ou DataOneOf), u réalisée par la colonne c → contrainte CHECK sur c. */
    static final class K1RangeToCheck {
        static boolean matches(K2md k, EObject ax) {
            EObject sup = ref(ax, "superClass");
            if (!isThing(ref(ax, "subClass")) || !is(sup, "AllValuesFrom")) {
                return false;
            }
            EObject range = ref(sup, "allValuesFrom");
            return (is(range, "DatatypeRestriction") || is(range, "DataOneOf"))
                    && k.realizer(ref(sup, "onProperty"), "Column") != null;
        }

        static String apply(K2md k, EObject ax) {
            EObject sup = ref(ax, "superClass");
            EObject column = k.realizer(ref(sup, "onProperty"), "Column");
            String clause = clause(Md2k.name(column), ref(sup, "allValuesFrom"));
            if (clause == null) {
                return "facettes non traduisibles en CHECK : aucune structure";
            }
            EObject table = column.eContainer();
            Application a = k.ctx.begin(RuleId.K1, ax);
            EObject check = k.ctx.f.create("Relational::CheckConstraint", "ck_k1_" + Md2k.name(column) + "_" + (++k.counter));
            EObject body = k.ctx.f.create("Core::BooleanExpression", null);
            CwmObjects.set(body, "body", clause);
            CwmObjects.set(body, "language", "SQL");
            CwmObjects.set(check, "body", body);
            CwmObjects.setEnum(check, "deferrability", "notDeferrable");
            CwmObjects.add(check, "constrainedElement", column);
            CwmObjects.add(table, "ownedElement", check);
            a.structure(check);
            a.contraint(check, ax);
            a.end("k2md");
            return "CHECK " + clause + " sur " + Md2k.name(table);
        }

        static String clause(String column, EObject range) {
            String c = "\"" + column + "\"";
            if (is(range, "DataOneOf")) {
                List<String> values = Md2k.list(range, "value").stream().map(K2md::sqlLiteral).toList();
                return c + " IN (" + String.join(", ", values) + ")";
            }
            Map<String, String> facets = new LinkedHashMap<>();
            for (EObject f : Md2k.list(range, "facet")) {
                String facet = (String) CwmObjects.get(f, "facet");
                facets.put(facet.substring(facet.indexOf('#') + 1), sqlLiteral(ref(f, "value")));
            }
            if (facets.size() == 2 && facets.containsKey("minInclusive") && facets.containsKey("maxInclusive")) {
                return c + " BETWEEN " + facets.get("minInclusive") + " AND " + facets.get("maxInclusive");
            }
            if (facets.size() == 1) {
                Map.Entry<String, String> e = facets.entrySet().iterator().next();
                String op = switch (e.getKey()) {
                    case "minInclusive" -> ">=";
                    case "minExclusive" -> ">";
                    case "maxInclusive" -> "<=";
                    case "maxExclusive" -> "<";
                    default -> null;
                };
                return op == null ? null : c + " " + op + " " + e.getValue();
            }
            return null;
        }
    }

    // ------------------------------------------------------------------ K2

    /** K2 : A ⊓ B ⊑ ⊥ (A, B réalisés par e_A, e_B) → contrainte de contrôle ETL « aucun membre commun ». */
    static final class K2DisjointToEtlControl {
        static boolean matches(K2md k, EObject ax) {
            List<EObject> classes = Md2k.list(ax, "classes");
            return classes.size() >= 2 && classes.stream().allMatch(c -> is(c, "AtomicClass") && k.anyRealizer(c) != null);
        }

        static String apply(K2md k, EObject ax) {
            List<EObject> classes = Md2k.list(ax, "classes");
            Application a = k.ctx.begin(RuleId.K2, ax);
            List<String> created = new ArrayList<>();
            for (int i = 0; i < classes.size(); i++) {
                for (int j = i + 1; j < classes.size(); j++) {
                    EObject ea = k.anyRealizer(classes.get(i));
                    EObject eb = k.anyRealizer(classes.get(j));
                    EObject c = k.ctx.f.create("Core::Constraint", "etl_k2_" + Md2k.name(ea) + "_" + Md2k.name(eb));
                    EObject body = k.ctx.f.create("Core::BooleanExpression", null);
                    CwmObjects.set(body, "body", "aucun membre commun à " + Md2k.name(ea) + " et " + Md2k.name(eb));
                    CwmObjects.set(body, "language", "ETL");
                    CwmObjects.set(c, "body", body);
                    CwmObjects.add(c, "constrainedElement", ea);
                    CwmObjects.add(c, "constrainedElement", eb);
                    CwmObjects.add(namespaceOf(ea), "ownedElement", c);
                    a.structure(c);
                    a.contraint(c, ax);
                    created.add(Md2k.name(c));
                }
            }
            a.end("k2md");
            return "contrôle ETL " + String.join(", ", created);
        }
    }

    // ------------------------------------------------------------------ K3

    /** K3 : A ⊑ ≤1 r → unicité de la source dans la table qui réalise r (rien si r est une FK de e_A). */
    static final class K3MaxOneToUniqueness {
        static boolean matches(K2md k, EObject ax) {
            EObject sup = ref(ax, "superClass");
            return is(ref(ax, "subClass"), "AtomicClass") && is(sup, "CardinalityRestriction")
                    && "max".equals(CwmObjects.get(sup, "kind").toString()) && Integer.valueOf(1).equals(CwmObjects.get(sup, "cardinality"))
                    && ref(sup, "onClass") == null && k.anyRealizer(ref(ax, "subClass")) != null
                    && (k.realizer(ref(sup, "onProperty"), "ForeignKey") != null
                    || k.realizer(ref(sup, "onProperty"), "HierarchyLevelAssociation") != null);
        }

        static String apply(K2md k, EObject ax) {
            EObject sup = ref(ax, "superClass");
            EObject ea = k.anyRealizer(ref(ax, "subClass"));
            EObject fk = k.realizer(ref(sup, "onProperty"), "ForeignKey");
            Application a = k.ctx.begin(RuleId.K3, ax);
            String result;
            if (fk != null && fk.eContainer() == ea && !k.identities.isEmpty()) {
                result = k3Corrected(k, a, ax, ea, fk);
            } else if (fk != null && fk.eContainer() == ea) {
                result = "satisfaite par construction (clé étrangère de " + Md2k.name(ea) + ")";
                a.contraint(fk, ax);
            } else if (fk != null) {
                EObject table = fk.eContainer();
                EObject uk = k.ctx.f.create("Relational::UniqueConstraint", "uk_k3_" + Md2k.name(fk));
                Md2k.list(fk, "feature").forEach(c -> CwmObjects.add(uk, "feature", c));
                CwmObjects.setEnum(uk, "deferrability", "notDeferrable");
                CwmObjects.add(table, "ownedElement", uk);
                a.structure(uk);
                a.contraint(uk, ax);
                result = "UNIQUE sur la clé étrangère " + Md2k.name(fk) + " de " + Md2k.name(table);
            } else {
                EObject assoc = k.realizer(ref(sup, "onProperty"), "HierarchyLevelAssociation");
                EObject hierarchy = (EObject) CwmObjects.get(assoc, "levelBasedHierarchy");
                if (!OlapModels.isStrict(hierarchy)) {
                    EObject tag = k.ctx.f.create("Core::TaggedValue", null);
                    CwmObjects.set(tag, "tag", OlapModels.STRICT_TAG);
                    CwmObjects.set(tag, "value", "true");
                    CwmObjects.add(hierarchy, "taggedValue", tag);
                    result = "hiérarchie " + Md2k.name(hierarchy) + " déclarée stricte (D-19)";
                } else {
                    result = "hiérarchie " + Md2k.name(hierarchy) + " déjà stricte";
                }
                a.contraint(assoc, ax);
            }
            a.end("k2md");
            return result;
        }

        /**
         * K3 corrigée (D-38, décision du 22/10/2026) : une clé étrangère de e_A ne donne qu'une valeur par
         * ligne. L'axiome est satisfait par construction seulement si l'identité des individus de e_A
         * contient une clé (primaire ou unique) de e_A ; sinon, contrôle ETL de la dépendance fonctionnelle
         * identité → clé étrangère. Sans identité connue (ni fournie, ni clé primaire), aucune structure.
         */
        static String k3Corrected(K2md k, Application a, EObject ax, EObject ea, EObject fk) {
            List<String> identity = k.identities.get(Md2k.name(ea));
            EObject pk = Md2k.keys(ea).stream().filter(x -> is(x, "PrimaryKey")).findFirst().orElse(null);
            if (identity == null && pk != null) {
                identity = Md2k.list(pk, "feature").stream().map(Md2k::name).toList();
            }
            if (identity == null) {
                return "aucune identité connue pour " + Md2k.name(ea) + " : l'axiome reste dans la couche Knowledge (D-38)";
            }
            List<String> id = identity;
            EObject key = Md2k.keys(ea).stream()
                    .filter(x -> Md2k.list(x, "feature").stream().allMatch(c -> id.contains(Md2k.name(c)))).findFirst().orElse(null);
            if (key != null) {
                a.contraint(fk, ax);
                return "satisfaite par construction (l'identité " + id + " contient la clé " + Md2k.name(key) + " de "
                        + Md2k.name(ea) + ", D-38)";
            }
            List<String> fkCols = Md2k.list(fk, "feature").stream().map(Md2k::name).toList();
            EObject c = k.ctx.f.create("Core::Constraint", "etl_k3_" + Md2k.name(fk));
            EObject body = k.ctx.f.create("Core::BooleanExpression", null);
            CwmObjects.set(body, "body", "dépendance fonctionnelle " + id + " → " + fkCols + " sur " + Md2k.name(ea));
            CwmObjects.set(body, "language", "ETL");
            CwmObjects.set(c, "body", body);
            CwmObjects.add(c, "constrainedElement", fk);
            Md2k.columns(ea).stream().filter(col -> id.contains(Md2k.name(col))).forEach(col -> CwmObjects.add(c, "constrainedElement", col));
            CwmObjects.add(namespaceOf(ea), "ownedElement", c);
            a.structure(c);
            a.contraint(c, ax);
            return "contrôle ETL " + Md2k.name(c) + " : dépendance fonctionnelle " + id + " → " + fkCols + " (aucune clé dans l'identité, D-38)";
        }
    }

    // ------------------------------------------------------------------ K4

    /** K4 : HasKey(A, u…) (A réalisé par une table, u par ses colonnes) → clé unique sur c. */
    static final class K4HasKeyToUnique {
        static boolean matches(K2md k, EObject ax) {
            EObject ea = k.anyRealizer(ref(ax, "keyClass"));
            return ea != null && is(ea, "Table") && Md2k.list(ax, "properties").stream()
                    .allMatch(p -> { EObject c = k.realizer(p, "Column"); return c != null && c.eContainer() == ea; });
        }

        static String apply(K2md k, EObject ax) {
            EObject table = k.anyRealizer(ref(ax, "keyClass"));
            List<EObject> cols = Md2k.list(ax, "properties").stream().map(p -> k.realizer(p, "Column")).toList();
            Application a = k.ctx.begin(RuleId.K4, ax);
            EObject existing = Md2k.keys(table).stream()
                    .filter(key -> Md2k.list(key, "feature").equals(cols)).findFirst().orElse(null);
            String result;
            if (existing != null) {
                a.contraint(existing, ax);
                result = "clé existante " + Md2k.name(existing) + " réutilisée";
            } else {
                EObject uk = k.ctx.f.create("Relational::UniqueConstraint", "uk_k4_" + Md2k.name(table) + "_" + (++k.counter));
                cols.forEach(c -> CwmObjects.add(uk, "feature", c));
                CwmObjects.setEnum(uk, "deferrability", "notDeferrable");
                CwmObjects.add(table, "ownedElement", uk);
                a.structure(uk);
                a.contraint(uk, ax);
                result = "UNIQUE (" + String.join(", ", cols.stream().map(Md2k::name).toList()) + ") sur " + Md2k.name(table);
            }
            a.end("k2md");
            return result;
        }
    }

    // ------------------------------------------------------------------ K5

    /** K5 : A ⊑ ∃r.B ou A ⊑ ∃u.dt → NOT NULL sur f ou c, uniquement sur décision explicite. */
    static final class K5SomeToNotNull {
        static boolean matches(K2md k, EObject ax) {
            EObject sup = ref(ax, "superClass");
            if (!is(ref(ax, "subClass"), "AtomicClass") || !is(sup, "SomeValuesFrom") || k.anyRealizer(ref(ax, "subClass")) == null) {
                return false;
            }
            EObject p = ref(sup, "onProperty");
            return k.realizer(p, "Column") != null || k.realizer(p, "ForeignKey") != null;
        }

        static String apply(K2md k, EObject ax) {
            EObject p = ref(ref(ax, "superClass"), "onProperty");
            EObject fk = k.realizer(p, "ForeignKey");
            List<EObject> cols = fk != null ? Md2k.list(fk, "feature") : List.of(k.realizer(p, "Column"));
            if (!k.allowNotNull) {
                k.ctx.log(RuleId.K5, "non appliquée sans décision explicite : " + Md2k.name(ax));
                return "non appliquée (décision explicite requise, proposition 4.4 (ii))";
            }
            Application a = k.ctx.begin(RuleId.K5, ax);
            List<String> changed = new ArrayList<>();
            for (EObject c : cols) {
                if (!Md2k.notNull(c)) {
                    CwmObjects.setEnum(c, "isNullable", "columnNoNulls");
                    changed.add(Md2k.name(c));
                }
                a.contraint(c, ax);
            }
            k.ctx.log(RuleId.K5, "décision explicite : NOT NULL sur " + cols.stream().map(Md2k::name).toList());
            a.end("k2md");
            return changed.isEmpty() ? "colonnes déjà NOT NULL" : "NOT NULL posé sur " + String.join(", ", changed);
        }
    }

    // ------------------------------------------------------------------ K6

    /** K6 : A ⊑ B, A non réalisé, B réalisé par une dimension → sélection de membres sur la dimension. */
    static final class K6SubClassToMemberSelection {
        static boolean matches(K2md k, EObject ax) {
            EObject sub = ref(ax, "subClass");
            EObject sup = ref(ax, "superClass");
            return is(sub, "AtomicClass") && is(sup, "AtomicClass") && k.anyRealizer(sub) == null
                    && k.realizer(sup, "Dimension") != null;
        }

        static String apply(K2md k, EObject ax) {
            EObject sub = ref(ax, "subClass");
            EObject dimension = k.realizer(ref(ax, "superClass"), "Dimension");
            Application a = k.ctx.begin(RuleId.K6, ax);
            EObject ms = k.ctx.f.create("Olap::MemberSelection", Md2k.name(sub));
            CwmObjects.add(dimension, "memberSelection", ms);
            a.structure(ms);
            a.realise(ms, sub);
            a.end("k2md");
            return "sélection de membres " + Md2k.name(ms) + " sur " + Md2k.name(dimension);
        }
    }

    // ------------------------------------------------------------------ aides

    /** Élément CWM de la métaclasse donnée qui réalise {@code symbol}, ou null. */
    EObject realizer(EObject symbol, String metaclass) {
        return ctx.realizersOf(symbol).stream().filter(e -> is(e, metaclass)).findFirst().orElse(null);
    }

    EObject anyRealizer(EObject symbol) {
        return ctx.realizersOf(symbol).stream().findFirst().orElse(null);
    }

    static EObject namespaceOf(EObject element) {
        for (EObject c = element; c != null; c = c.eContainer()) {
            if (c != element && c.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("Namespace"))) {
                return c;
            }
        }
        throw new IllegalStateException("No namespace above " + Md2k.name(element));
    }

    static boolean isThing(EObject c) {
        return is(c, "AtomicClass") && Md2k.OWL_THING.equals(CwmObjects.get(c, "uri"));
    }

    static String sqlLiteral(EObject literal) {
        String lex = (String) CwmObjects.get(literal, "lexicalForm");
        try {
            new BigDecimal(lex);
            return lex;
        } catch (NumberFormatException e) {
            return "'" + lex.replace("'", "''") + "'";
        }
    }

    static boolean is(EObject o, String metaclass) {
        return o != null && o.eClass().getName().equals(metaclass);
    }

    static EObject ref(EObject o, String feature) {
        return (EObject) CwmObjects.get(o, feature);
    }
}
