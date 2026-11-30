package mg.univfianar.these.cwmk.metamodel;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Racine du dépôt E1 (dossier qui contient spec/, data/, models/, results/).
 *
 * Donnée par la propriété système {@code e1.root} (fournie par Surefire), sinon
 * trouvée en remontant depuis le répertoire courant jusqu'au dossier qui contient
 * {@code models/cwm/cwm.ecore} : les tests marchent ainsi sous Maven comme sous
 * Eclipse, dont le lanceur JUnit part du dossier du module.
 */
public final class ProjectRoot {

    public static final String PROPERTY = "e1.root";
    public static final String CWM_ECORE = "models/cwm/cwm.ecore";

    private ProjectRoot() {
    }

    public static Path locate() {
        String configured = System.getProperty(PROPERTY);
        if (configured != null && !configured.isBlank()) {
            return Path.of(configured).toAbsolutePath().normalize();
        }
        Path start = Path.of("").toAbsolutePath();
        for (Path dir = start; dir != null; dir = dir.getParent()) {
            if (Files.isRegularFile(dir.resolve(CWM_ECORE))) {
                return dir;
            }
        }
        throw new IllegalStateException("E1 root not found above " + start + " (no " + CWM_ECORE
                + "); set -D" + PROPERTY + "=<path>");
    }

    /** Fichier du CWM 1.1 d'origine (lecture seule). */
    public static Path cwmEcore() {
        return locate().resolve(CWM_ECORE);
    }
}
