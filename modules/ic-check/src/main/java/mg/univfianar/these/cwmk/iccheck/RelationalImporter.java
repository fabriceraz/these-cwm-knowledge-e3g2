package mg.univfianar.these.cwmk.iccheck;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EObject;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Import d'un schéma relationnel (métadonnées JDBC d'une base H2) en modèle CWM du
 * paquetage {@code Relational} : {@code Catalog} → {@code Schema} → {@code Table}
 * ({@code Column}, {@code PrimaryKey}, {@code UniqueConstraint}, {@code ForeignKey},
 * {@code CheckConstraint}) et un {@code SQLSimpleType} par type SQL employé.
 *
 * Les contraintes CHECK et UNIQUE, absentes de {@link DatabaseMetaData}, sont lues dans
 * l'INFORMATION_SCHEMA de H2 2.x. Les attributs obligatoires du CWM que H2 ne renseigne pas
 * ({@code collationName}, {@code characterSetName}, {@code default*Name} du catalogue) reçoivent
 * la chaîne vide.
 */
public final class RelationalImporter {

    /** Modèle importé et index des éléments par nom (table, table.colonne). */
    public record Result(EObject catalog, EObject schema, Map<String, EObject> tables, Map<String, EObject> columns,
                         Map<String, EObject> keys, Map<String, Integer> counts) {
    }

    private final CwmObjects cwm;

    public RelationalImporter(CwmObjects cwm) {
        this.cwm = Objects.requireNonNull(cwm, "cwm must not be null");
    }

    public Result importSchema(Connection c, String catalogName, String schemaName) throws SQLException {
        DatabaseMetaData md = c.getMetaData();
        EObject catalog = cwm.create("Relational::Catalog", catalogName);
        CwmObjects.set(catalog, "defaultCharacterSetName", "");
        CwmObjects.set(catalog, "defaultCollationName", "");
        EObject schema = cwm.create("Relational::Schema", schemaName);
        CwmObjects.add(catalog, "ownedElement", schema);

        Map<String, EObject> tables = new LinkedHashMap<>();
        Map<String, EObject> columns = new LinkedHashMap<>();
        Map<String, EObject> types = new TreeMap<>();
        Map<String, EObject> keys = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();

        try (ResultSet rs = md.getTables(null, schemaName, "%", new String[] {"TABLE", "BASE TABLE"})) {
            while (rs.next()) {
                String name = rs.getString("TABLE_NAME");
                EObject table = cwm.create("Relational::Table", name);
                CwmObjects.add(schema, "ownedElement", table);
                tables.put(name, table);
            }
        }
        for (Map.Entry<String, EObject> t : tables.entrySet()) {
            try (ResultSet rs = md.getColumns(null, schemaName, t.getKey(), "%")) {
                while (rs.next()) {
                    String typeName = rs.getString("TYPE_NAME");
                    EObject type = types.computeIfAbsent(typeName, n -> {
                        EObject sqlType = cwm.create("Relational::SQLSimpleType", n);
                        CwmObjects.add(schema, "ownedElement", sqlType);
                        return sqlType;
                    });
                    if (CwmObjects.get(type, "typeNumber") == null) {
                        CwmObjects.set(type, "typeNumber", rs.getInt("DATA_TYPE"));
                    }
                    EObject col = cwm.create("Relational::Column", rs.getString("COLUMN_NAME"));
                    CwmObjects.setEnum(col, "changeability", "ck_changeable");
                    CwmObjects.set(col, "type", type);
                    CwmObjects.setEnum(col, "isNullable", switch (rs.getInt("NULLABLE")) {
                        case DatabaseMetaData.columnNoNulls -> "columnNoNulls";
                        case DatabaseMetaData.columnNullable -> "columnNullable";
                        default -> "columnNullableUnknown";
                    });
                    int size = rs.getInt("COLUMN_SIZE");
                    if (typeName.contains("CHAR")) {
                        CwmObjects.set(col, "length", size);
                    } else if (typeName.contains("DECIMAL") || typeName.contains("NUMERIC")) {
                        CwmObjects.set(col, "precision", size);
                        CwmObjects.set(col, "scale", rs.getInt("DECIMAL_DIGITS"));
                    }
                    CwmObjects.set(col, "collationName", "");
                    CwmObjects.set(col, "characterSetName", "");
                    CwmObjects.add(t.getValue(), "feature", col);
                    columns.put(t.getKey() + "." + rs.getString("COLUMN_NAME"), col);
                }
            }
        }
        // Clés primaires, puis contraintes UNIQUE, avant les clés étrangères qui les référencent.
        for (Map.Entry<String, EObject> t : tables.entrySet()) {
            Map<Integer, String> cols = new TreeMap<>();
            String pkName = null;
            try (ResultSet rs = md.getPrimaryKeys(null, schemaName, t.getKey())) {
                while (rs.next()) {
                    pkName = rs.getString("PK_NAME");
                    cols.put(rs.getInt("KEY_SEQ"), rs.getString("COLUMN_NAME"));
                }
            }
            if (pkName != null) {
                keys.put(t.getKey() + "#PK", key("Relational::PrimaryKey", pkName, t, cols.values(), columns));
            }
        }
        for (Map.Entry<String, List<String>> u : constraintColumns(c, schemaName, "UNIQUE").entrySet()) {
            String[] tc = u.getKey().split("\\|");
            keys.put(tc[0] + "#" + tc[1], key("Relational::UniqueConstraint", tc[1],
                    Map.entry(tc[0], tables.get(tc[0])), u.getValue(), columns));
        }
        int fkCount = 0;
        for (Map.Entry<String, EObject> t : tables.entrySet()) {
            Map<String, ForeignKeyRow> fks = new LinkedHashMap<>();
            try (ResultSet rs = md.getImportedKeys(null, schemaName, t.getKey())) {
                while (rs.next()) {
                    ForeignKeyRow fk = fks.computeIfAbsent(rs.getString("FK_NAME"), n -> new ForeignKeyRow());
                    fk.referencedTable = rs.getString("PKTABLE_NAME");
                    fk.columns.put(rs.getInt("KEY_SEQ"), rs.getString("FKCOLUMN_NAME"));
                    fk.referencedColumns.put(rs.getInt("KEY_SEQ"), rs.getString("PKCOLUMN_NAME"));
                    fk.updateRule = rs.getInt("UPDATE_RULE");
                    fk.deleteRule = rs.getInt("DELETE_RULE");
                    fk.deferrability = rs.getInt("DEFERRABILITY");
                }
            }
            for (Map.Entry<String, ForeignKeyRow> e : fks.entrySet()) {
                ForeignKeyRow row = e.getValue();
                EObject fk = cwm.create("Relational::ForeignKey", e.getKey());
                row.columns.values().forEach(col -> CwmObjects.add(fk, "feature", columns.get(t.getKey() + "." + col)));
                CwmObjects.set(fk, "uniqueKey", referencedKey(keys, row));
                CwmObjects.setEnum(fk, "updateRule", rule(row.updateRule));
                CwmObjects.setEnum(fk, "deleteRule", rule(row.deleteRule));
                CwmObjects.setEnum(fk, "deferrability", deferrability(row.deferrability));
                CwmObjects.add(t.getValue(), "ownedElement", fk);
                keys.put(t.getKey() + "#" + e.getKey(), fk);
                fkCount++;
            }
        }
        int checkCount = 0;
        for (CheckRow check : checks(c, schemaName)) {
            EObject cc = cwm.create("Relational::CheckConstraint", check.name);
            EObject body = cwm.create("Core::BooleanExpression", null);
            CwmObjects.set(body, "body", check.clause);
            CwmObjects.set(body, "language", "SQL");
            CwmObjects.set(cc, "body", body);
            CwmObjects.setEnum(cc, "deferrability", "notDeferrable");
            check.columns.forEach(col -> CwmObjects.add(cc, "constrainedElement", columns.get(check.table + "." + col)));
            CwmObjects.add(tables.get(check.table), "ownedElement", cc);
            keys.put(check.table + "#" + check.name, cc);
            checkCount++;
        }
        counts.put("tables", tables.size());
        counts.put("columns", columns.size());
        counts.put("sqlTypes", types.size());
        counts.put("primaryKeys", (int) keys.keySet().stream().filter(k -> k.endsWith("#PK")).count());
        counts.put("foreignKeys", fkCount);
        counts.put("checkConstraints", checkCount);
        counts.put("notNullColumns", (int) columns.values().stream()
                .filter(col -> CwmObjects.get(col, "isNullable").toString().equals("columnNoNulls")).count());
        return new Result(catalog, schema, tables, columns, keys, counts);
    }

    private EObject key(String metaclass, String name, Map.Entry<String, EObject> table, Iterable<String> cols,
                        Map<String, EObject> columns) {
        EObject key = cwm.create(metaclass, name);
        cols.forEach(col -> CwmObjects.add(key, "feature", columns.get(table.getKey() + "." + col)));
        CwmObjects.setEnum(key, "deferrability", "notDeferrable");
        CwmObjects.add(table.getValue(), "ownedElement", key);
        return key;
    }

    /** Clé référencée par une clé étrangère : la clé primaire ou la contrainte UNIQUE de mêmes colonnes. */
    private static EObject referencedKey(Map<String, EObject> keys, ForeignKeyRow row) {
        List<String> wanted = new ArrayList<>(row.referencedColumns.values());
        for (Map.Entry<String, EObject> k : keys.entrySet()) {
            if (!k.getKey().startsWith(row.referencedTable + "#")) {
                continue;
            }
            @SuppressWarnings("unchecked")
            List<EObject> features = (List<EObject>) CwmObjects.get(k.getValue(), "feature");
            List<String> names = features.stream().map(f -> (String) CwmObjects.get(f, "name")).toList();
            if (names.equals(wanted)) {
                return k.getValue();
            }
        }
        throw new IllegalStateException("No key on " + row.referencedTable + " for columns " + wanted);
    }

    private static final class ForeignKeyRow {
        String referencedTable;
        final Map<Integer, String> columns = new TreeMap<>();
        final Map<Integer, String> referencedColumns = new TreeMap<>();
        int updateRule;
        int deleteRule;
        int deferrability;
    }

    private record CheckRow(String table, String name, String clause, List<String> columns) {
    }

    private static List<CheckRow> checks(Connection c, String schema) throws SQLException {
        String sql = "SELECT tc.TABLE_NAME, tc.CONSTRAINT_NAME, cc.CHECK_CLAUSE FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc "
                + "JOIN INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc ON cc.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA "
                + "AND cc.CONSTRAINT_NAME = tc.CONSTRAINT_NAME "
                + "WHERE tc.CONSTRAINT_TYPE = 'CHECK' AND tc.TABLE_SCHEMA = ? ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME";
        List<CheckRow> rows = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, schema);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CheckRow(rs.getString(1), rs.getString(2), rs.getString(3), new ArrayList<>()));
                }
            }
        }
        String usage = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.CONSTRAINT_COLUMN_USAGE "
                + "WHERE CONSTRAINT_SCHEMA = ? AND CONSTRAINT_NAME = ? ORDER BY COLUMN_NAME";
        try (PreparedStatement ps = c.prepareStatement(usage)) {
            for (CheckRow row : rows) {
                ps.setString(1, schema);
                ps.setString(2, row.name());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        row.columns().add(rs.getString(1));
                    }
                }
            }
        }
        return rows;
    }

    /** Colonnes des contraintes d'un type donné, par clé « table|contrainte », dans l'ordre de la clé. */
    private static Map<String, List<String>> constraintColumns(Connection c, String schema, String type) throws SQLException {
        String sql = "SELECT tc.TABLE_NAME, tc.CONSTRAINT_NAME, k.COLUMN_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc "
                + "JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE k ON k.CONSTRAINT_SCHEMA = tc.CONSTRAINT_SCHEMA "
                + "AND k.CONSTRAINT_NAME = tc.CONSTRAINT_NAME "
                + "WHERE tc.CONSTRAINT_TYPE = ? AND tc.TABLE_SCHEMA = ? "
                + "ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME, k.ORDINAL_POSITION";
        Map<String, List<String>> out = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setString(2, schema);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.computeIfAbsent(rs.getString(1) + "|" + rs.getString(2), k -> new ArrayList<>()).add(rs.getString(3));
                }
            }
        }
        return out;
    }

    private static String rule(int jdbc) {
        return switch (jdbc) {
            case DatabaseMetaData.importedKeyCascade -> "importedKeyCascade";
            case DatabaseMetaData.importedKeyRestrict -> "importedKeyRestrict";
            case DatabaseMetaData.importedKeySetNull -> "importedKeySetNull";
            case DatabaseMetaData.importedKeySetDefault -> "importedKeySetDefault";
            default -> "importedKeyNoAction";
        };
    }

    private static String deferrability(int jdbc) {
        return switch (jdbc) {
            case DatabaseMetaData.importedKeyInitiallyDeferred -> "initiallyDeferred";
            case DatabaseMetaData.importedKeyInitiallyImmediate -> "initiallyImmediate";
            default -> "notDeferrable";
        };
    }
}
