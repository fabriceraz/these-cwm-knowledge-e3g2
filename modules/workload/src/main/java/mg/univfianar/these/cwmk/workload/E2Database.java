package mg.univfianar.these.cwmk.workload;

import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

/**
 * Base H2 d'OULAD propre à E2, hors du dépôt (%LOCALAPPDATA%/cwmk-e2/h2), construite depuis data/oulad par le même
 * script qu'E1 (schéma ic-check, écart D-25) : les structures et index que la réinjection pourra y poser
 * n'atteignent pas la base d'E1, dont dépendent ses mesures (règle 8).
 */
public final class E2Database {

    public static final String H2_DIR_PROPERTY = "e2.h2.dir";

    /** Cycles d'E2 : une présentation d'OULAD chacun, dans l'ordre chronologique (décision de l'auteur, 4 cycles). */
    public static final List<String> CYCLES = List.of("2013B", "2013J", "2014B", "2014J");

    private E2Database() {
    }

    public static Path directory() {
        String configured = System.getProperty(H2_DIR_PROPERTY);
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured);
        }
        String local = System.getenv("LOCALAPPDATA");
        return Path.of(local != null ? local : System.getProperty("java.io.tmpdir"), "cwmk-e2", "h2");
    }

    /** Ouvre la base d'E2 ; la construit depuis les CSV d'OULAD si elle n'existe pas. */
    public static OuladDatabase.Loaded open() throws SQLException {
        return OuladDatabase.openFull(directory(), ProjectRoot.locate().resolve("data/oulad"));
    }

    /** Présentation du cycle t (1…4). */
    public static String presentation(int cycle) {
        return CYCLES.get(cycle - 1);
    }
}
