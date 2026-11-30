package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.reinjection.Repository;
import org.eclipse.emf.ecore.EObject;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Structures du référentiel produites par la réinjection (sorties des traces « revision » d'un objet de connaissance
 * acquise), traduites en contrôles SQL sur les lignes d'une présentation (indicateurs I2 et I3 d'E2.4) :
 * <ul>
 *   <li>CHECK (K1) : ligne refusée si {@code NOT (clause)} ;</li>
 *   <li>UNIQUE (K3, K4) : ligne refusée si sa valeur de clé figure déjà dans une autre ligne chargée (présentations
 *       ≤ e) ; un index est créé pour la mesure des temps (non unique : la base contient aussi les présentations
 *       postérieures, que la structure n'a pas filtrées) ;</li>
 *   <li>NOT NULL (K5, valeur antérieure {@code isNullable} tracée) : ligne refusée si la colonne est nulle ;</li>
 *   <li>contrôle ETL de dépendance fonctionnelle (K3 corrigée) : ligne refusée si son identité a plusieurs valeurs de
 *       la clé étrangère ; contrôle ETL de disjonction (K2) : ligne de e_A dont l'identité figure dans e_B.</li>
 * </ul>
 * Sélections de membres (K6), valeurs étiquetées de hiérarchie et correspondances n'ont pas d'effet SQL. Tout autre
 * objet structurel est compté comme non évaluable. Les descripteurs statistiques confirmés (action « statistics »,
 * appliquée) n'ont pas de moyen d'atteindre l'optimiseur de H2, qui ne reçoit que des sélectivités de colonne
 * calculées par ANALYZE (D2-18).
 */
public final class E24Structures {

    /** Une structure SQL : objet support, table, prédicat de refus (SQL, sur un alias implicite de la table). */
    record Structure(String object, String kind, String name, String table, String refusal, List<String> indexColumns,
                     List<String> otherColumns) {
    }

    /** Structures et objets sans effet SQL, à l'issue d'un cycle. */
    public record State(List<Structure> structures, Map<String, Integer> withoutSqlEffect, List<String> notEvaluable) {

        public Map<String, Object> describe() {
            List<Map<String, Object>> s = new ArrayList<>();
            for (Structure x : structures) {
                s.add(RunMetadata.ordered("object", x.object(), "kind", x.kind(), "name", x.name(), "table", x.table(),
                        "refusal", x.refusal(), "indexColumns", x.indexColumns(), "otherColumns", x.otherColumns()));
            }
            return RunMetadata.ordered("structures", s, "withoutSqlEffect", withoutSqlEffect, "notEvaluable", notEvaluable);
        }
    }

    private E24Structures() {
    }

    public static State collect(Repository repo) {
        List<Structure> out = new ArrayList<>();
        Map<String, Integer> without = new TreeMap<>();
        List<String> notEvaluable = new ArrayList<>();
        for (EObject trace : repo.roots("TransformationTrace")) {
            String object = null;
            for (EObject in : list(trace, "inputs")) {
                if (in.eClass().getName().equals("AcquiredKnowledge")) {
                    object = String.valueOf(CwmObjects.get(in, "name"));
                }
            }
            if (object == null) {
                continue;
            }
            for (EObject o : list(trace, "outputs")) {
                String type = o.eClass().getName();
                switch (type) {
                    case "CheckConstraint" -> {
                        EObject body = (EObject) CwmObjects.get(o, "body");
                        String clause = body == null ? null : (String) CwmObjects.get(body, "body");
                        out.add(new Structure(object, "CHECK", name(o), name(o.eContainer()), "NOT (" + clause + ")", List.of(), List.of()));
                    }
                    case "UniqueConstraint" -> {
                        List<String> cols = list(o, "feature").stream().map(E24Structures::name).toList();
                        out.add(new Structure(object, "UNIQUE", name(o), name(o.eContainer()), null, cols, List.of()));
                    }
                    case "TaggedValue" -> {
                        String tag = String.valueOf(CwmObjects.get(o, "tag"));
                        EObject owner = o.eContainer();
                        if (tag.equals(Repository.PREVIOUS + "isNullable") && owner != null
                                && owner.eClass().getName().equals("Column")) {
                            out.add(new Structure(object, "NOT NULL", name(owner), name(owner.eContainer()),
                                    "r." + quote(name(owner)) + " IS NULL", List.of(), List.of()));
                        } else {
                            without.merge("TaggedValue " + tag, 1, Integer::sum);
                        }
                    }
                    case "Constraint" -> {
                        String n = name(o);
                        List<EObject> constrained = list(o, "constrainedElement");
                        if (n.startsWith("etl_k3_")) {
                            EObject fk = constrained.stream().filter(x -> x.eClass().getName().equals("ForeignKey")).findFirst().orElse(null);
                            List<String> id = constrained.stream().filter(x -> x.eClass().getName().equals("Column"))
                                    .map(E24Structures::name).toList();
                            if (fk == null || id.isEmpty()) {
                                notEvaluable.add(object + " : " + n);
                                continue;
                            }
                            List<String> fkCols = list(fk, "feature").stream().map(E24Structures::name).toList();
                            out.add(new Structure(object, "ETL-FD", n, name(fk.eContainer()), null, id, fkCols));
                        } else if (n.startsWith("etl_k2_") && constrained.size() == 2
                                && constrained.stream().allMatch(x -> x.eClass().getName().equals("Table"))) {
                            List<String> pk = primaryKey(constrained.get(0));
                            if (pk.isEmpty()) {
                                notEvaluable.add(object + " : " + n + " (pas de clé primaire)");
                                continue;
                            }
                            out.add(new Structure(object, "ETL-DISJOINT", n, name(constrained.get(0)),
                                    name(constrained.get(1)), pk, List.of()));
                        } else {
                            notEvaluable.add(object + " : " + n);
                        }
                    }
                    case "MemberSelection", "RealizationCorrespondence", "DescriptionCorrespondence",
                         "ConstraintCorrespondence", "AcquiredKnowledge" -> without.merge(type, 1, Integer::sum);
                    default -> without.merge(type, 1, Integer::sum);
                }
            }
        }
        return new State(out, without, notEvaluable);
    }

    // ------------------------------------------------------------------ SQL

    /** Filtre des lignes d'une présentation, pour une table de la base d'OULAD désignée par {@code alias}. */
    static String presentationFilter(Connection c, String table, String alias, String presentation) throws SQLException {
        if (hasColumn(c, table, "code_presentation")) {
            return alias + ".code_presentation = '" + presentation + "'";
        }
        return switch (table) {
            case "studentAssessment" -> alias + ".id_assessment IN (SELECT id_assessment FROM assessments WHERE"
                    + " code_presentation = '" + presentation + "')";
            case "Module" -> alias + ".code_module IN (SELECT code_module FROM courses WHERE code_presentation = '"
                    + presentation + "')";
            default -> "TRUE";
        };
    }

    /** Lignes chargées jusqu'à e (présentations données). */
    static String loadedFilter(Connection c, String table, String alias, List<String> presentations) throws SQLException {
        List<String> parts = new ArrayList<>();
        for (String p : presentations) {
            parts.add("(" + presentationFilter(c, table, alias, p) + ")");
        }
        return String.join(" OR ", parts);
    }

    /** Prédicat de refus d'une structure, sur les lignes de {@code table} (alias {@code r}). */
    static String refusal(Connection c, Structure s, List<String> loaded) throws SQLException {
        return switch (s.kind()) {
            case "CHECK" -> s.refusal().replace("NOT (", "NOT (").replaceAll("\"([^\"]+)\"", "r.\"$1\"");
            case "NOT NULL" -> s.refusal();
            case "UNIQUE" -> {
                String on = String.join(" AND ", s.indexColumns().stream().map(x -> "d." + quote(x) + " = r." + quote(x)).toList());
                yield "EXISTS (SELECT 1 FROM " + s.table() + " d WHERE " + on + " AND (" + loadedFilter(c, s.table(), "d", loaded)
                        + ") AND d._ROWID_ <> r._ROWID_)";
            }
            case "ETL-FD" -> {
                String on = String.join(" AND ", s.indexColumns().stream().map(x -> "d." + quote(x) + " = r." + quote(x)).toList());
                String diff = String.join(" OR ", s.otherColumns().stream().map(x -> "d." + quote(x) + " <> r." + quote(x)).toList());
                yield "EXISTS (SELECT 1 FROM " + s.table() + " d WHERE " + on + " AND (" + loadedFilter(c, s.table(), "d", loaded)
                        + ") AND (" + diff + "))";
            }
            case "ETL-DISJOINT" -> "EXISTS (SELECT 1 FROM " + s.refusal() + " d WHERE "
                    + String.join(" AND ", s.indexColumns().stream().map(x -> "d." + quote(x) + " = r." + quote(x)).toList()) + ")";
            default -> throw new IllegalArgumentException(s.kind());
        };
    }

    /** Lignes de la présentation refusées, par table (prédicats de toutes les structures en disjonction). */
    static Map<String, Long> refused(Connection c, List<Structure> structures, String presentation, List<String> loaded)
            throws SQLException {
        Map<String, List<String>> byTable = new LinkedHashMap<>();
        for (Structure s : structures) {
            byTable.computeIfAbsent(s.table(), k -> new ArrayList<>()).add("(" + refusal(c, s, loaded) + ")");
        }
        Map<String, Long> out = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> e : byTable.entrySet()) {
            String sql = "SELECT COUNT(*) FROM " + e.getKey() + " r WHERE (" + presentationFilter(c, e.getKey(), "r", presentation)
                    + ") AND (" + String.join(" OR ", e.getValue()) + ")";
            out.put(e.getKey(), count(c, sql));
        }
        return out;
    }

    /** Lignes refusées par les structures d'un objet, sur les présentations données, et lignes de ces tables. */
    static long[] refusedOf(Connection c, List<Structure> structures, String object, List<String> presentations,
                            List<String> loaded) throws SQLException {
        long refused = 0;
        long total = 0;
        Set<String> tables = new LinkedHashSet<>();
        for (Structure s : structures) {
            if (s.object().equals(object)) {
                tables.add(s.table());
            }
        }
        for (String table : tables) {
            List<String> preds = new ArrayList<>();
            for (Structure s : structures) {
                if (s.object().equals(object) && s.table().equals(table)) {
                    preds.add("(" + refusal(c, s, loaded) + ")");
                }
            }
            String where = "(" + loadedFilter(c, table, "r", presentations) + ")";
            total += count(c, "SELECT COUNT(*) FROM " + table + " r WHERE " + where);
            refused += count(c, "SELECT COUNT(*) FROM " + table + " r WHERE " + where + " AND (" + String.join(" OR ", preds) + ")");
        }
        return new long[] {refused, total};
    }

    /**
     * Applique l'état à la base pour la mesure de W : lignes refusées de la présentation déplacées dans une table de
     * côté, index des structures d'unicité. {@link #restore} le défait ; {@link #recover} le défait après une
     * interruption.
     */
    static List<String> apply(Connection c, List<Structure> structures, String presentation, List<String> loaded)
            throws SQLException {
        List<String> undo = new ArrayList<>();
        Map<String, List<String>> byTable = new LinkedHashMap<>();
        for (Structure s : structures) {
            byTable.computeIfAbsent(s.table(), k -> new ArrayList<>()).add("(" + refusal(c, s, loaded) + ")");
        }
        int i = 0;
        try (Statement st = c.createStatement()) {
            for (Map.Entry<String, List<String>> e : byTable.entrySet()) {
                String side = "E24_REFUSED_" + e.getKey();
                String where = "(" + presentationFilter(c, e.getKey(), "r", presentation) + ") AND ("
                        + String.join(" OR ", e.getValue()) + ")";
                st.execute("CREATE TABLE \"" + side + "\" AS SELECT r.* FROM " + e.getKey() + " r WHERE " + where);
                st.execute("DELETE FROM " + e.getKey() + " r WHERE " + where);
                undo.add("table:" + e.getKey());
            }
            for (Structure s : structures) {
                if (s.kind().equals("UNIQUE") || s.kind().equals("ETL-FD")) {
                    String idx = "E24_IDX_" + (++i);
                    st.execute("CREATE INDEX \"" + idx + "\" ON " + s.table() + " ("
                            + String.join(", ", s.indexColumns().stream().map(E24Structures::quote).toList()) + ")");
                    undo.add("index:" + idx);
                }
            }
        }
        return undo;
    }

    static void restore(Connection c, List<String> undo) throws SQLException {
        try (Statement st = c.createStatement()) {
            for (String u : undo) {
                if (u.startsWith("index:")) {
                    st.execute("DROP INDEX IF EXISTS \"" + u.substring(6) + "\"");
                }
            }
            for (String u : undo) {
                if (u.startsWith("table:")) {
                    String table = u.substring(6);
                    st.execute("INSERT INTO " + table + " SELECT * FROM \"E24_REFUSED_" + table + "\"");
                    st.execute("DROP TABLE \"E24_REFUSED_" + table + "\"");
                }
            }
        }
    }

    /** Remet la base dans son état d'origine si une mesure a été interrompue (tables de côté, index). */
    static List<String> recover(Connection c) throws SQLException {
        List<String> undo = new ArrayList<>();
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME LIKE 'E24_REFUSED_%'")) {
            while (rs.next()) {
                undo.add("table:" + rs.getString(1).substring("E24_REFUSED_".length()));
            }
        }
        try (Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT INDEX_NAME FROM INFORMATION_SCHEMA.INDEXES WHERE INDEX_NAME LIKE 'E24_IDX_%'")) {
            while (rs.next()) {
                undo.add("index:" + rs.getString(1));
            }
        }
        restore(c, undo);
        return undo;
    }

    // ------------------------------------------------------------------ aides

    private static long count(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        try (ResultSet rs = c.getMetaData().getColumns(null, null, table, column)) {
            return rs.next();
        }
    }

    private static String quote(String column) {
        return "\"" + column + "\"";
    }

    private static String name(EObject o) {
        return o == null ? null : String.valueOf(CwmObjects.get(o, "name"));
    }

    private static List<String> primaryKey(EObject table) {
        for (EObject owned : list(table, "ownedElement")) {
            if (owned.eClass().getName().equals("PrimaryKey")) {
                return list(owned, "feature").stream().map(E24Structures::name).toList();
            }
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private static List<EObject> list(EObject o, String feature) {
        Object v = CwmObjects.get(o, feature);
        return v instanceof List<?> l ? (List<EObject>) l : v == null ? List.of() : List.of((EObject) v);
    }
}
