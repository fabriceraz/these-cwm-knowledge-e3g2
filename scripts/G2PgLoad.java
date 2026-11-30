import java.io.BufferedReader;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Arrays;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;

/**
 * Charge un jeu OULAD dans la base cwmk_g2 de PostgreSQL 18, avec le schéma d'E1 (oulad-schema.sql).
 *
 * Usage : G2PgLoad <racine> [<répertoire des CSV> <schéma>]. Sans les deux derniers arguments : data/oulad (S0) dans le schéma public,
 * comme pour K2-temps d'E2G2. Avec : un jeu de scénario (par exemple %LOCALAPPDATA%/cwmk-g2/data/S2-g10) dans son propre schéma (s2_g10),
 * pour K2-plans d'E2G2 v2 (décision 1 des critères v2, D5-19). Le schéma est recréé ; aucune autre donnée n'est touchée.
 */
public class G2PgLoad {

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        Path data = a.length > 2 ? Path.of(a[1]) : root.resolve("data/oulad");
        String schema = a.length > 2 ? a[2] : "public";
        if (!schema.matches("[a-z][a-z0-9_]*")) {
            throw new IllegalArgumentException("schéma invalide : " + schema);
        }
        try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5432/cwmk_g2?user=cwmk")) {
            try (Statement s = c.createStatement()) {
                s.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
                s.execute("CREATE SCHEMA " + schema);
                s.execute("SET search_path TO " + schema);
                String sql = Files.readString(root.resolve("modules/ic-check/src/main/resources/sql/oulad-schema.sql"));
                for (String st : sql.replaceAll("(?m)--.*$", "").split(";")) {
                    if (!st.isBlank()) {
                        s.execute(st);
                    }
                }
            }
            CopyManager cm = ((BaseConnection) c.unwrap(BaseConnection.class)).getCopyAPI();
            String[][] files = {{"Module", "hierarchie-module.csv"}, {"courses", "courses.csv"}, {"assessments", "assessments.csv"},
                    {"vle", "vle.csv"}, {"studentInfo", "studentInfo.csv"}, {"studentRegistration", "studentRegistration.csv"},
                    {"studentAssessment", "studentAssessment.csv"}, {"studentVle", "studentVle.csv"}};
            for (String[] f : files) {
                Path p = data.resolve(f[1]);
                if (!Files.exists(p)) {
                    // Les jeux de scénario peuvent ne pas recopier la hiérarchie des modules : celle de data/oulad est la même.
                    p = root.resolve("data/oulad").resolve(f[1]);
                }
                String head;
                try (BufferedReader r = Files.newBufferedReader(p)) {
                    head = r.readLine();
                }
                String cols = f[0].equals("Module") ? "code_module,programme,domaine"
                        : String.join(",", Arrays.stream(head.replace("\"", "").split(",")).map(x -> "\"" + x.toLowerCase() + "\"").toList());
                long t0 = System.nanoTime();
                long n;
                try (Reader r = Files.newBufferedReader(p)) {
                    n = cm.copyIn("COPY " + schema + "." + f[0] + " (" + cols + ") FROM STDIN WITH (FORMAT csv, HEADER true, NULL '?', FORCE_NULL ("
                            + cols + "))", r);
                }
                System.out.printf("%s.%s %d lignes %.0f s (%s)%n", schema, f[0], n, (System.nanoTime() - t0) / 1e9, p);
            }
            try (Statement s = c.createStatement()) {
                s.execute("ANALYZE");
            }
        }
    }
}
