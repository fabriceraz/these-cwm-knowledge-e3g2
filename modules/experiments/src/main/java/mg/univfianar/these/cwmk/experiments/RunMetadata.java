package mg.univfianar.these.cwmk.experiments;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * Métadonnées jointes à tout résultat écrit dans results/ (règle 4) : date,
 * commit Git (et état modifié ou non de l'arbre de travail), versions de
 * l'outillage et configuration propre à l'expérience.
 */
public final class RunMetadata {

    private RunMetadata() {
    }

    public static Map<String, Object> collect(Path root, String experiment, Map<String, Object> configuration) {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("experiment", experiment);
        meta.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        meta.put("gitCommit", git(root, "rev-parse", "HEAD"));
        // results/ et models/generated/ sont exclus : les sorties des lanceurs ne rendent pas l'arbre « modifié ».
        String status = git(root, "status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated");
        meta.put("gitWorkingTreeModified", status == null ? null : !status.isBlank());
        meta.put("java", System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        meta.put("os", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        meta.put("toolVersions", toolVersions());
        meta.put("configuration", configuration);
        return meta;
    }

    /**
     * Objet JSON à clés ordonnées comme données ({@code Map.of} n'a pas d'ordre d'itération stable :
     * l'ordre des clés changerait d'un lancement à l'autre). Arguments : clé, valeur, clé, valeur…
     */
    public static Map<String, Object> ordered(Object... keysAndValues) {
        if (keysAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("expected key/value pairs");
        }
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            m.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return m;
    }

    /** Versions figées dans le pom parent, injectées par filtrage Maven. */
    public static Map<String, String> toolVersions() {
        Properties p = new Properties();
        try (InputStream in = RunMetadata.class.getResourceAsStream("/e1-versions.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> versions = new LinkedHashMap<>();
        p.stringPropertyNames().stream().sorted().forEach(k -> versions.put(k, p.getProperty(k)));
        return versions;
    }

    private static String git(Path root, String... args) {
        String[] command = new String[args.length + 1];
        command[0] = "git";
        System.arraycopy(args, 0, command, 1, args.length);
        try {
            Process process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
            String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            if (!process.waitFor(30, TimeUnit.SECONDS) || process.exitValue() != 0) {
                return null;
            }
            return out;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
