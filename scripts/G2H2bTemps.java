import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * D5-63 (lot H2-B, B2 et P7, §4 de docs/G2-criteres-H2B.md) : temps de réponse des cinq requêtes de K2-plans sur PostgreSQL, avec et sans
 * la statistique conjointe g2_w202, et témoin « sans » contre « sans' » ; plans bruts de Wp-02 pour P7.
 *
 * Unités (§4.1) : une unité est un couple (requête, présentation) avec les empreintes SHA-256 des fichiers des tables que lit la requête ;
 * deux états qui donnent la même unité n'en font qu'une, mesurée sur le premier état (S2 avant S0, graines croissantes). Les états sont ceux
 * où C2 applique la statistique (sortie de C2, fin des cycles 8 et 12), comme G2Plans.
 *
 * Protocole (§4.2) : jit = off, default_statistics_target = 10000, ANALYZE studentinfo après chaque changement de condition (statistiques
 * déterministes). Un bloc applique les trois conditions sur un schéma, dans l'ordre d'une des six permutations, qui changent d'un bloc au
 * suivant ; dans chaque condition, les requêtes des unités du schéma s'exécutent une fois, dans un ordre qui tourne. Le bloc 0 est
 * l'échauffement, non compté. Temps côté client, de l'exécution à la lecture complète des lignes ; chaque temps est conservé. Réponses :
 * empreinte des lignes triées, la même pour les trois conditions à chaque bloc ; une divergence arrête l'unité. P7 : EXPLAIN (ANALYZE,
 * BUFFERS, FORMAT JSON) de Wp-02, hors des mesures de temps, JSON brut conservé.
 *
 * Usage : java -cp <pilote postgresql> scripts/G2H2bTemps.java <racine> campagne <N>   (S2 et S0, 2014B et 2014J)
 *         java -cp <pilote postgresql> scripts/G2H2bTemps.java <racine> blanc <N>      (S2 graine 10, 2013J, statistique posée à la main)
 * Sortie : results/G2/E2G2v2-H2B-B2[-blanc].json. Version du code et état de l'arbre lus avant toute mesure.
 */
public class G2H2bTemps {

    static final String STATISTICS = "CREATE STATISTICS g2_w202 (dependencies, mcv, ndistinct) ON highest_education, imd_band, region FROM studentinfo";
    static final List<String> QUERIES = List.of("W2-02", "Wp-01", "Wp-02", "Wp-03", "Wp-04");
    static final String[] CONDITIONS = {"sans", "avec", "sansPrime"};
    static final int[][] PERMUTATIONS = {{0, 1, 2}, {1, 2, 0}, {2, 0, 1}, {0, 2, 1}, {2, 1, 0}, {1, 0, 2}};
    static final Pattern TABLE = Pattern.compile("(?i)\\b(?:from|join)\\s+([a-z_]+)");
    static final List<String> SETTINGS = List.of("jit", "default_statistics_target", "max_parallel_workers_per_gather", "work_mem",
            "shared_buffers", "random_page_cost", "effective_cache_size");

    record State(String scenario, int seed, int cycle, String presentation, String schema, Path data) {
        String label() {
            return scenario + "-g" + seed + "-c" + cycle;
        }
    }

    record Unit(String query, String presentation, String schema, Map<String, String> tables, List<String> states) {
        String key() {
            return query + "|" + presentation + "|" + tables;
        }
    }

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        boolean blank = a[1].equals("blanc");
        int blocks = Integer.parseInt(a[2]);
        String commit = git(root, "rev-parse", "HEAD").trim();
        boolean dirty = !git(root, "status", "--porcelain", "--", ".", ":(exclude)results", ":(exclude)models/generated").isBlank();
        Map<String, String> sql = queries(root);
        Path local = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");
        List<State> states = new ArrayList<>();
        if (blank) {
            states.add(new State("S2", 10, 4, "2013J", "s2_g10", local.resolve("data/S2-g10")));
        } else {
            for (int g = 10; g < 15; g++) {
                for (int[] cp : new int[][] {{8, 0}, {12, 1}}) {
                    if (conjoint(root.resolve("results/G2/E2G2v2/C2/S2-M0-g" + g + ".json"), cp[0])) {
                        states.add(new State("S2", g, cp[0], cp[1] == 0 ? "2014B" : "2014J", "s2_g" + g, local.resolve("data/S2-g" + g)));
                    }
                }
            }
            for (int g = 0; g < 5; g++) {
                for (int[] cp : new int[][] {{8, 0}, {12, 1}}) {
                    if (conjoint(root.resolve("results/G2/E2G2v2-S0/C2/S0-M0-g" + g + ".json"), cp[0])) {
                        states.add(new State("S0", g, cp[0], cp[1] == 0 ? "2014B" : "2014J", "public", root.resolve("data/oulad")));
                    }
                }
            }
        }
        // Unités : une par (requête, présentation, empreintes des tables lues), sur le premier état qui la donne.
        Map<String, String> hashes = new TreeMap<>();
        Map<String, Unit> units = new LinkedHashMap<>();
        for (State s : states) {
            for (String q : QUERIES) {
                Map<String, String> tables = new TreeMap<>();
                for (String t : tables(sql.get(q))) {
                    Path f = csv(s.data(), t);
                    tables.put(t, hashes.computeIfAbsent(f.toString(), x -> sha256(f)));
                }
                Unit u = new Unit(q, s.presentation(), s.schema(), tables, new ArrayList<>());
                units.computeIfAbsent(u.key(), k -> u).states().add(s.label());
            }
        }
        Map<String, Object> settings = new LinkedHashMap<>();
        String version;
        Map<String, List<Map<String, Object>>> measures = new LinkedHashMap<>();
        Map<String, Map<String, String>> plans = new LinkedHashMap<>();
        Map<String, Map<String, Map<String, Double>>> qErrors = new LinkedHashMap<>();
        try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5432/cwmk_g2?user=cwmk"); Statement st = c.createStatement()) {
            version = one(st, "SELECT version()");
            st.execute("SET jit = off");
            st.execute("SET default_statistics_target = 10000");
            for (String name : SETTINGS) {
                settings.put(name, one(st, "SHOW " + name));
            }
            Map<String, List<Unit>> bySchemaAndPresentation = new LinkedHashMap<>();
            for (Unit u : units.values()) {
                bySchemaAndPresentation.computeIfAbsent(u.schema() + "|" + u.presentation(), k -> new ArrayList<>()).add(u);
            }
            for (List<Unit> group : bySchemaAndPresentation.values()) {
                String schema = group.get(0).schema();
                st.execute("SET search_path TO " + schema);
                Map<String, String> answer = new TreeMap<>();
                Map<String, Boolean> divergent = new TreeMap<>();
                Map<String, Map<String, List<Double>>> times = new TreeMap<>();
                for (int b = 0; b <= blocks; b++) {
                    for (int ci : PERMUTATIONS[b % PERMUTATIONS.length]) {
                        apply(st, CONDITIONS[ci].equals("avec"));
                        for (int k = 0; k < group.size(); k++) {
                            Unit u = group.get((k + b) % group.size());
                            if (divergent.getOrDefault(u.key(), false)) {
                                continue;
                            }
                            String text = sql.get(u.query()).replace("${P}", u.presentation());
                            long t0 = System.nanoTime();
                            List<String> rows = new ArrayList<>();
                            try (ResultSet r = st.executeQuery(text)) {
                                ResultSetMetaData m = r.getMetaData();
                                while (r.next()) {
                                    StringBuilder row = new StringBuilder();
                                    for (int col = 1; col <= m.getColumnCount(); col++) {
                                        row.append(r.getString(col)).append('\u001f');
                                    }
                                    rows.add(row.toString());
                                }
                            }
                            double ms = (System.nanoTime() - t0) / 1e6;
                            rows.sort(null);
                            String h = sha256(String.join("\n", rows).getBytes(StandardCharsets.UTF_8));
                            String first = answer.putIfAbsent(u.key(), h);
                            if (first != null && !first.equals(h)) {
                                divergent.put(u.key(), true);
                                System.out.printf("réponse divergente : %s, bloc %d, condition %s%n", u.key(), b, CONDITIONS[ci]);
                                continue;
                            }
                            if (b > 0) {
                                times.computeIfAbsent(u.key(), x -> new TreeMap<>()).computeIfAbsent(CONDITIONS[ci], x -> new ArrayList<>()).add(ms);
                            }
                        }
                    }
                    System.out.printf("%s %s bloc %d%n", schema, group.get(0).presentation(), b);
                }
                for (Unit u : group) {
                    Map<String, Object> rec = new LinkedHashMap<>();
                    rec.put("requete", u.query());
                    rec.put("presentation", u.presentation());
                    rec.put("schema", u.schema());
                    rec.put("tables", u.tables());
                    rec.put("etats", u.states());
                    rec.put("reponse", answer.get(u.key()));
                    rec.put("divergente", divergent.getOrDefault(u.key(), false));
                    rec.put("temps", times.getOrDefault(u.key(), Map.of()));
                    measures.computeIfAbsent(u.presentation(), x -> new ArrayList<>()).add(rec);
                }
                // P7 : plans bruts de Wp-02, hors des mesures de temps.
                for (Unit u : group) {
                    if (u.query().equals("Wp-02")) {
                        Map<String, String> pair = new LinkedHashMap<>();
                        for (boolean with : new boolean[] {false, true}) {
                            apply(st, with);
                            pair.put(with ? "avec" : "sans", one(st, "EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON) "
                                    + sql.get("Wp-02").replace("${P}", u.presentation())));
                        }
                        plans.put(u.presentation() + "|" + u.schema(), pair);
                    }
                }
                st.execute("DROP STATISTICS IF EXISTS g2_w202");
            }
            // B4 (§6.2) : q-error maximale de chaque requête, avec et sans la statistique, pour chaque schéma et chaque présentation de
            // 2014, comme G2Plans (EXPLAIN ANALYZE, TIMING OFF) ; le rapport d'un état de réplique où la statistique est appliquée s'en lit.
            if (!blank) {
                List<String> schemas = new ArrayList<>();
                for (int g = 10; g < 15; g++) {
                    schemas.add("s2_g" + g);
                }
                schemas.add("public");
                for (String schema : schemas) {
                    st.execute("SET search_path TO " + schema);
                    for (String presentation : List.of("2014B", "2014J")) {
                        Map<String, Map<String, Double>> pair = new LinkedHashMap<>();
                        for (boolean with : new boolean[] {false, true}) {
                            apply(st, with);
                            Map<String, Double> q = new TreeMap<>();
                            for (String name : QUERIES) {
                                q.put(name, qErrorMax(one(st, "EXPLAIN (ANALYZE, TIMING OFF, FORMAT JSON) "
                                        + sql.get(name).replace("${P}", presentation))));
                            }
                            pair.put(with ? "avec" : "sans", q);
                        }
                        qErrors.put(schema + "|" + presentation, pair);
                    }
                    st.execute("DROP STATISTICS IF EXISTS g2_w202");
                }
            }
            st.execute("RESET default_statistics_target");
            st.execute("RESET search_path");
        }
        StringBuilder out = new StringBuilder();
        out.append("{\n\"metadata\": ").append(json(meta(commit, dirty, version, settings, blocks, blank, states))).append(",\n");
        out.append("\"empreintes\": ").append(json(hashes)).append(",\n");
        out.append("\"mesures\": ").append(json(measures)).append(",\n");
        out.append("\"plansWp02\": ").append(json(plans)).append(",\n");
        out.append("\"qerreursMax\": ").append(json(qErrors)).append("\n}\n");
        Path target = root.resolve("results/G2/E2G2v2-H2B-B2" + (blank ? "-blanc" : "") + ".json");
        Files.writeString(target, out.toString());
        System.out.println("[H2B-B2] " + target);
    }

    static Map<String, Object> meta(String commit, boolean dirty, String version, Map<String, Object> settings, int blocks, boolean blank,
                                    List<State> states) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        m.put("commit", commit);
        m.put("arbreModifie", dirty);
        m.put("java", System.getProperty("java.version"));
        m.put("postgresql", version);
        m.put("reglages", settings);
        m.put("blocs", blocks);
        m.put("echauffement", 1);
        m.put("essaiABlanc", blank);
        m.put("permutations", "sans/avec/sansPrime en six ordres, un par bloc");
        List<String> labels = new ArrayList<>();
        states.forEach(s -> labels.add(s.label() + " " + s.presentation() + " " + s.schema()));
        m.put("etats", labels);
        return m;
    }

    static void apply(Statement st, boolean with) throws Exception {
        st.execute("DROP STATISTICS IF EXISTS g2_w202");
        if (with) {
            st.execute(STATISTICS);
        }
        st.execute("ANALYZE studentinfo");
    }

    static final Pattern PLAN_ROWS = Pattern.compile("\"Plan Rows\": (\\d+)");
    static final Pattern ACTUAL_ROWS = Pattern.compile("\"Actual Rows\": ([\\d.]+)");

    /** q-error maximale d'un plan, comme G2Plans.measure : nœuds appariés par ordre d'apparition, effectifs ramenés à 1 au moins. */
    static double qErrorMax(String plan) {
        List<Double> estimated = new ArrayList<>();
        Matcher p = PLAN_ROWS.matcher(plan);
        while (p.find()) {
            estimated.add(Double.parseDouble(p.group(1)));
        }
        List<Double> actual = new ArrayList<>();
        Matcher r = ACTUAL_ROWS.matcher(plan);
        while (r.find()) {
            actual.add(Double.parseDouble(r.group(1)));
        }
        double max = 0;
        for (int i = 0; i < Math.min(estimated.size(), actual.size()); i++) {
            double e = Math.max(estimated.get(i), 1);
            double o = Math.max(actual.get(i), 1);
            max = Math.max(max, Math.max(e / o, o / e));
        }
        return max;
    }

    static Map<String, String> queries(Path root) throws Exception {
        Map<String, String> out = new TreeMap<>();
        for (String dir : List.of("W", "Wprime")) {
            try (DirectoryStream<Path> d = Files.newDirectoryStream(root.resolve("modules/workload/src/main/resources/" + dir), "*.sql")) {
                for (Path f : d) {
                    String name = f.getFileName().toString().replace(".sql", "");
                    if (QUERIES.contains(name)) {
                        String text = String.join("\n", Files.readAllLines(f).stream().filter(l -> !l.startsWith("--")).toList());
                        out.put(name, text.replace("${N_ECHECS}", "2").replace("AS DOUBLE)", "AS DOUBLE PRECISION)"));
                    }
                }
            }
        }
        if (!out.keySet().containsAll(QUERIES)) {
            throw new IllegalStateException("requêtes manquantes : " + out.keySet());
        }
        return out;
    }

    static TreeSet<String> tables(String sql) {
        TreeSet<String> out = new TreeSet<>();
        Matcher m = TABLE.matcher(sql);
        while (m.find()) {
            out.add(m.group(1).toLowerCase(Locale.ROOT));
        }
        return out;
    }

    static Path csv(Path dir, String table) throws Exception {
        try (DirectoryStream<Path> d = Files.newDirectoryStream(dir, "*.csv")) {
            for (Path f : d) {
                if (f.getFileName().toString().equalsIgnoreCase(table + ".csv")) {
                    return f;
                }
            }
        }
        throw new IllegalStateException("table " + table + " absente de " + dir);
    }

    static String sha256(Path f) {
        try (InputStream in = Files.newInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 20];
            for (int n; (n = in.read(buf)) > 0; ) {
                md.update(buf, 0, n);
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static String sha256(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }

    static String one(Statement st, String q) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (ResultSet r = st.executeQuery(q)) {
            while (r.next()) {
                sb.append(r.getString(1));
            }
        }
        return sb.toString();
    }

    /** La statistique conjointe de W2-02 est-elle appliquée dans l'état de fin du cycle ? Même lecture que G2Plans. */
    static boolean conjoint(Path run, int cycle) throws Exception {
        String text = Files.readString(run);
        int at = text.indexOf("\"cycle\" : " + cycle + ",");
        int end = text.indexOf("\"cycle\" : " + (cycle + 1) + ",");
        return at >= 0 && end > at && text.substring(at, end).contains("selectivite:W2-02:conjointe");
    }

    static String git(Path root, String... args) throws Exception {
        List<String> cmd = new ArrayList<>(List.of("git", "-C", root.toString()));
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        p.waitFor();
        return out;
    }

    /** Sérialisation JSON minimale : chaînes, nombres, booléens, listes et tables ; un plan brut est une chaîne échappée. */
    static String json(Object o) {
        if (o == null) {
            return "null";
        }
        if (o instanceof String s) {
            StringBuilder b = new StringBuilder("\"");
            for (char ch : s.toCharArray()) {
                switch (ch) {
                    case '"' -> b.append("\\\"");
                    case '\\' -> b.append("\\\\");
                    case '\n' -> b.append("\\n");
                    case '\r' -> b.append("\\r");
                    case '\t' -> b.append("\\t");
                    default -> {
                        if (ch < 0x20) {
                            b.append(String.format("\\u%04x", (int) ch));
                        } else {
                            b.append(ch);
                        }
                    }
                }
            }
            return b.append('"').toString();
        }
        if (o instanceof Number || o instanceof Boolean) {
            return o instanceof Double d ? String.format(Locale.ROOT, "%.4f", d) : o.toString();
        }
        if (o instanceof Map<?, ?> m) {
            List<String> parts = new ArrayList<>();
            m.forEach((k, v) -> parts.add(json(String.valueOf(k)) + ": " + json(v)));
            return "{" + String.join(", ", parts) + "}";
        }
        if (o instanceof Iterable<?> it) {
            List<String> parts = new ArrayList<>();
            it.forEach(v -> parts.add(json(v)));
            return "[" + String.join(", ", parts) + "]";
        }
        return json(o.toString());
    }
}
