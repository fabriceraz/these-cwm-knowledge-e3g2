package mg.univfianar.these.cwmk.iccheck;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Base H2 embarquée qui contient OULAD (schéma {@code sql/oulad-schema.sql}, chargement
 * {@code sql/oulad-load.sql}) ou le fragment du cas d'étude ({@code sql/cas-etude-4.9.sql}).
 *
 * Les identifiants gardent leur casse ({@code DATABASE_TO_UPPER=FALSE}) pour que les noms
 * du modèle CWM importé soient ceux du schéma ({@code Module}, {@code note}…).
 * La base OULAD complète (≈ 10,9 millions de lignes) est écrite hors du dépôt, dans le dossier
 * donné par la propriété {@code e1.h2.dir} (par défaut {@code %LOCALAPPDATA%/cwmk-e1/h2}),
 * pour ne pas la synchroniser avec OneDrive.
 */
public final class OuladDatabase {

    public static final String H2_DIR_PROPERTY = "e1.h2.dir";
    static final String OPTIONS = ";DATABASE_TO_UPPER=FALSE";

    /** Tables d'OULAD dans l'ordre de chargement (clés étrangères). */
    public static final List<String> TABLES = List.of("Module", "courses", "assessments", "vle", "studentInfo",
            "studentRegistration", "studentAssessment", "studentVle");

    private OuladDatabase() {
    }

    /** Base en mémoire avec le seul schéma d'OULAD (aucune donnée). */
    public static Connection schemaOnly(String name) throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:h2:mem:" + name + OPTIONS + ";DB_CLOSE_DELAY=-1");
        run(c, script("sql/oulad-schema.sql"));
        return c;
    }

    /** Base en mémoire avec le fragment relationnel du code 4.9. */
    public static Connection caseStudy(String name) throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:h2:mem:" + name + OPTIONS + ";DB_CLOSE_DELAY=-1");
        run(c, script("sql/cas-etude-4.9.sql"));
        return c;
    }

    public static Path defaultDirectory() {
        String configured = System.getProperty(H2_DIR_PROPERTY);
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }
        String local = System.getenv("LOCALAPPDATA");
        return Path.of(local != null ? local : System.getProperty("java.io.tmpdir"), "cwmk-e1", "h2");
    }

    /**
     * Ouvre la base OULAD complète ; la (re)construit si elle n'existe pas encore.
     * Rend aussi la durée de construction (0 si la base existait).
     */
    public static Loaded openFull(Path directory, Path ouladCsvDir) throws SQLException {
        Path dbFile = directory.resolve("oulad.mv.db");
        String url = "jdbc:h2:" + directory.resolve("oulad").toAbsolutePath() + OPTIONS;
        long elapsed = 0;
        if (!Files.exists(dbFile)) {
            try {
                Files.createDirectories(directory);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            long start = System.nanoTime();
            try (Connection c = DriverManager.getConnection(url)) {
                run(c, script("sql/oulad-schema.sql"));
                run(c, script("sql/oulad-load.sql").replace("${dir}",
                        ouladCsvDir.toAbsolutePath().toString().replace('\\', '/').replace("'", "''")));
                // Compactage : sans lui, le fichier atteint ≈ 5 Go après chargement (≈ 300 Mo compacté).
                try (Statement s = c.createStatement()) {
                    s.execute("SHUTDOWN COMPACT");
                }
            } catch (SQLException e) {
                try {
                    Files.deleteIfExists(dbFile);
                } catch (IOException ignored) {
                    // la base partielle sera reconstruite au prochain appel
                }
                throw e;
            }
            elapsed = System.nanoTime() - start;
        }
        return new Loaded(DriverManager.getConnection(url), dbFile, elapsed);
    }

    public static Loaded openFull() throws SQLException {
        return openFull(defaultDirectory(), ProjectRoot.locate().resolve("data/oulad"));
    }

    public record Loaded(Connection connection, Path file, long buildNanos) {
    }

    public static Map<String, Long> rowCounts(Connection c) throws SQLException {
        Map<String, Long> counts = new LinkedHashMap<>();
        try (Statement s = c.createStatement()) {
            for (String t : TABLES) {
                try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM \"" + t + "\"")) {
                    rs.next();
                    counts.put(t, rs.getLong(1));
                }
            }
        }
        return counts;
    }

    static String script(String resource) {
        try (InputStream in = OuladDatabase.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("SQL resource not found: " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Exécute un script : instructions séparées par ';' en fin de ligne, commentaires '--' ignorés. */
    static void run(Connection c, String script) throws SQLException {
        try (Statement s = c.createStatement()) {
            for (String statement : statements(script)) {
                s.execute(statement);
            }
        }
    }

    static List<String> statements(String script) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : script.split("\\R")) {
            String code = line.contains("--") ? line.substring(0, line.indexOf("--")) : line;
            current.append(code).append('\n');
            if (code.strip().endsWith(";")) {
                String st = current.toString().strip();
                out.add(st.substring(0, st.length() - 1));
                current.setLength(0);
            }
        }
        if (!current.toString().isBlank()) {
            out.add(current.toString().strip());
        }
        return out;
    }
}
