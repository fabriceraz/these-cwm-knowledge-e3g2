package mg.univfianar.these.cwmk.workload;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Charge de requêtes W (spec/charge-W.md) : 22 requêtes en cinq familles (W1 agrégats OLAP témoins, W2 sélections sur
 * colonnes corrélées, W3 requêtes simplifiables par une contrainte, W4 « étudiants à suivre », W5 jointures lourdes
 * sur studentVle), fichiers {@code W/<id>.sql}. Une exécution mesure, après échauffement, la médiane et les quartiles
 * de N exécutions, cache de résultats de H2 désactivé (D-44), et enregistre l'empreinte SHA-256 de la réponse
 * (lignes rendues dans l'ordre de la requête, qui trie toujours) pour l'indicateur I4a.
 */
public final class Workload {

    /** Une requête de W. */
    public record Query(String id, String family, String title, String mechanism, String sql) {

        /** Texte exécutable pour une présentation, paramètres facultatifs substitués. */
        public String bind(String presentation, Map<String, String> parameters) {
            String s = sql.replace("${P}", presentation);
            for (Map.Entry<String, String> e : parameters.entrySet()) {
                s = s.replace("${" + e.getKey() + "}", e.getValue());
            }
            if (s.contains("${")) {
                throw new IllegalArgumentException(id + " : paramètre non fourni dans " + s);
            }
            return s;
        }
    }

    /** Mesure d'une requête : temps en ms (médiane, quartiles, toutes les exécutions), réponse. */
    public record Measure(String id, String family, double medianMs, double q1Ms, double q3Ms, double[] runsMs,
                          long rows, String answerSha256) {
    }

    public static final List<String> IDS = List.of(
            "W1-01", "W1-02", "W1-03", "W1-04", "W1-05", "W1-06",
            "W2-01", "W2-02", "W2-03", "W2-04", "W2-05",
            "W3-01", "W3-02", "W3-03", "W3-04",
            "W4-01", "W4-02", "W4-03",
            "W5-01", "W5-02", "W5-03", "W5-04");

    /** Paramètres par défaut : seuil d'échecs du concept appris de W4-02. */
    public static final Map<String, String> DEFAULTS = Map.of("N_ECHECS", "2");

    private Workload() {
    }

    public static List<Query> load() {
        List<Query> out = new ArrayList<>();
        for (String id : IDS) {
            String text;
            try (InputStream in = Workload.class.getResourceAsStream("/W/" + id + ".sql")) {
                text = new String(Objects.requireNonNull(in, id).readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            String[] lines = text.split("\n", 3);
            String head = lines[0].substring(3);
            String title = head.substring(head.indexOf(':') + 1).strip();
            String family = head.substring(head.indexOf('(') + 1, head.indexOf(')'));
            String mechanism = lines[1].substring(lines[1].indexOf(':') + 1).strip();
            String sql = text.lines().filter(l -> !l.startsWith("--")).reduce((a, b) -> a + "\n" + b).orElse("");
            out.add(new Query(id, family, title, mechanism, sql.strip()));
        }
        return out;
    }

    /** Exécute une requête : {@code warmup} exécutions non mesurées, puis {@code n} mesurées. */
    public static Measure measure(Connection c, Query q, String presentation, Map<String, String> parameters, int warmup, int n)
            throws SQLException {
        String sql = q.bind(presentation, parameters);
        try (Statement st = c.createStatement()) {
            st.execute("SET OPTIMIZE_REUSE_RESULTS FALSE");
        }
        String sha = null;
        long rows = 0;
        double[] runs = new double[n];
        for (int i = 0; i < warmup + n; i++) {
            long t0 = System.nanoTime();
            Answer a = answer(c, sql);
            double ms = (System.nanoTime() - t0) / 1e6;
            if (sha == null) {
                sha = a.sha256;
                rows = a.rows;
            } else if (!sha.equals(a.sha256)) {
                throw new IllegalStateException(q.id() + " : réponse instable d'une exécution à l'autre");
            }
            if (i >= warmup) {
                runs[i - warmup] = ms;
            }
        }
        double[] sorted = runs.clone();
        Arrays.sort(sorted);
        return new Measure(q.id(), q.family(), quantile(sorted, 0.5), quantile(sorted, 0.25), quantile(sorted, 0.75), runs,
                rows, sha);
    }

    private record Answer(long rows, String sha256) {
    }

    private static Answer answer(Connection c, String sql) throws SQLException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
        long rows = 0;
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            while (rs.next()) {
                StringBuilder line = new StringBuilder();
                for (int i = 1; i <= cols; i++) {
                    if (i > 1) {
                        line.append('\t');
                    }
                    Object v = rs.getObject(i);
                    line.append(v instanceof Double d ? String.format(java.util.Locale.ROOT, "%.6f", d) : String.valueOf(v));
                }
                line.append('\n');
                md.update(line.toString().getBytes(StandardCharsets.UTF_8));
                rows++;
            }
        }
        return new Answer(rows, HexFormat.of().formatHex(md.digest()));
    }

    /** Quantile par interpolation linéaire (type 7) d'un tableau trié. */
    static double quantile(double[] sorted, double p) {
        if (sorted.length == 0) {
            return Double.NaN;
        }
        double h = (sorted.length - 1) * p;
        int lo = (int) Math.floor(h);
        int hi = Math.min(lo + 1, sorted.length - 1);
        return sorted[lo] + (h - lo) * (sorted[hi] - sorted[lo]);
    }

    /** Requêtes par identifiant. */
    public static Map<String, Query> byId() {
        Map<String, Query> m = new LinkedHashMap<>();
        load().forEach(q -> m.put(q.id(), q));
        return m;
    }
}
