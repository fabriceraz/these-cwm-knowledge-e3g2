import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * S12 (D5-19) : erreur d'estimation des cardinalités (q-error) de W et de W' sur PostgreSQL 18, sous C0, C2 et A/A, sans critère sur un
 * temps. q-error d'un nœud = max(estimé/réel, réel/estimé), effectifs ramenés à 1 au moins ; on garde celle de la racine, la plus forte
 * du plan et la forme du plan (suite des types de nœuds).
 *
 * Déterminisme : toutes les tables sont analysées une fois au départ ; ensuite, seule studentInfo est réanalysée, avec une cible de
 * statistiques assez grande pour lire toute la table, si bien que deux conditions qui ont les mêmes statistiques étendues ont les mêmes
 * estimations. Chaque requête s'exécute une fois (EXPLAIN ANALYZE, TIMING OFF) ; les réponses ne sont pas lues.
 *
 * Usage : java -cp <pilote postgresql> scripts/G2Plans.java <racine> <campagne> <scénario> [blanc], par exemple E2G2v2-S0 S0, ou
 * E2G2v2-blanc S0 blanc pour l'essai à blanc sur 2013 (S11). Les runs absents sont sautés.
 * Sortie : results/G2/<campagne>-plans.json.
 */
public class G2Plans {

    static final String[] CONDITIONS = {"C0", "C2", "AA"};
    static final String STATISTICS = "CREATE STATISTICS g2_w202 (dependencies, mcv, ndistinct) ON highest_education, imd_band, region FROM studentinfo";
    static final Pattern NODE = Pattern.compile("\"Node Type\": \"([^\"]+)\"");
    static final Pattern PLAN_ROWS = Pattern.compile("\"Plan Rows\": (\\d+)");
    static final Pattern ACTUAL_ROWS = Pattern.compile("\"Actual Rows\": ([\\d.]+)");

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        String campaign = a[1];
        String scenario = a[2];
        Map<String, String> queries = new TreeMap<>();
        for (String dir : List.of("W", "Wprime")) {
            try (DirectoryStream<Path> d = Files.newDirectoryStream(root.resolve("modules/workload/src/main/resources/" + dir), "*.sql")) {
                for (Path f : d) {
                    String sql = String.join("\n", Files.readAllLines(f).stream().filter(l -> !l.startsWith("--")).toList());
                    queries.put(f.getFileName().toString().replace(".sql", ""),
                            sql.replace("${N_ECHECS}", "2").replace("AS DOUBLE)", "AS DOUBLE PRECISION)"));
                }
            }
        }
        // Essai à blanc (S11, 4e argument « blanc ») : état de fin du cycle 4, évalué sur 2013J ; aucune donnée de 2014 n'est lue.
        boolean blank = a.length > 3 && a[3].equals("blanc");
        int[][] evaluated = blank ? new int[][] {{4, 0}} : new int[][] {{8, 0}, {12, 1}};
        String[] presentations = blank ? new String[] {"2013J"} : new String[] {"2014B", "2014J"};
        List<String> rows = new ArrayList<>();
        try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5432/cwmk_g2?user=cwmk"); Statement st = c.createStatement()) {
            st.execute("SET jit = off");
            st.execute("DROP STATISTICS IF EXISTS g2_w202");
            st.execute("ANALYZE");
            st.execute("SET default_statistics_target = 10000");
            for (int[] e : evaluated) {
                for (int g = 0; g < 5; g++) {
                    // Décision 1 des critères v2 : chaque jeu S2 a son schéma (scripts/G2PgLoad.java) ; S0 est dans public.
                    st.execute("SET search_path TO " + (scenario.equals("S2") ? "s2_g" + seed(scenario, g) : "public"));
                    for (String cond : CONDITIONS) {
                        Path run = root.resolve("results/G2/" + campaign + "/" + cond + "/" + scenario + "-M0-g" + seed(scenario, g)
                                + (cond.equals("AA") ? "-r1" : "") + ".json");
                        if (!Files.exists(run)) {
                            continue;
                        }
                        boolean statistics = conjoint(run, e[0]);
                        st.execute("DROP STATISTICS IF EXISTS g2_w202");
                        if (statistics) {
                            st.execute(STATISTICS);
                        }
                        st.execute("ANALYZE studentinfo");
                        for (Map.Entry<String, String> q : queries.entrySet()) {
                            String sql = q.getValue().replace("${P}", presentations[e[1]]);
                            StringBuilder plan = new StringBuilder();
                            try (ResultSet r = st.executeQuery("EXPLAIN (ANALYZE, TIMING OFF, FORMAT JSON) " + sql)) {
                                while (r.next()) {
                                    plan.append(r.getString(1));
                                }
                            }
                            rows.add(measure(presentations[e[1]], cond, g, statistics, q.getKey(), plan.toString()));
                        }
                        System.out.printf("%s %s g%d stat=%b%n", presentations[e[1]], cond, g, statistics);
                    }
                    st.execute("DROP STATISTICS IF EXISTS g2_w202"); // rien ne reste dans le schéma du jeu
                }
            }
            st.execute("DROP STATISTICS IF EXISTS g2_w202");
            st.execute("RESET default_statistics_target");
            st.execute("RESET search_path");
            st.execute("ANALYZE");
        }
        String out = "{\n\"campagne\": \"" + campaign + "\", \"scenario\": \"" + scenario + "\",\n\"base\": \"PostgreSQL 18\",\n\"mesures\": [\n"
                + String.join(",\n", rows) + "\n]\n}\n";
        Files.writeString(root.resolve("results/G2/" + campaign + "-plans.json"), out);
    }

    static int seed(String scenario, int g) {
        return scenario.equals("S2") ? 10 + g : g;
    }

    /** Une ligne de mesure : q-error de la racine, q-error maximale, forme du plan. */
    static String measure(String presentation, String cond, int g, boolean statistics, String query, String plan) {
        List<String> types = new ArrayList<>();
        Matcher n = NODE.matcher(plan);
        while (n.find()) {
            types.add(n.group(1));
        }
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
        int nodes = Math.min(estimated.size(), actual.size());
        double root = nodes == 0 ? Double.NaN : qError(estimated.get(0), actual.get(0));
        double max = 0;
        for (int i = 0; i < nodes; i++) {
            max = Math.max(max, qError(estimated.get(i), actual.get(i)));
        }
        return String.format(Locale.ROOT,
                "{\"presentation\":\"%s\",\"condition\":\"%s\",\"seed\":%d,\"statistics\":%b,\"query\":\"%s\",\"noeuds\":%d,"
                        + "\"qErrorRacine\":%.4f,\"qErrorMax\":%.4f,\"forme\":\"%s\"}",
                presentation, cond, g, statistics, query, nodes, root, max, String.join(">", types));
    }

    static double qError(double estimated, double actual) {
        double e = Math.max(estimated, 1);
        double r = Math.max(actual, 1);
        return Math.max(e / r, r / e);
    }

    /** La sélectivité conjointe de W2-02 est-elle confirmée dans l'état de fin du cycle ? Seule ligne du run lue ici. */
    static boolean conjoint(Path run, int cycle) throws Exception {
        String text = Files.readString(run);
        int at = text.indexOf("\"cycle\" : " + cycle + ",");
        int end = text.indexOf("\"cycle\" : " + (cycle + 1) + ",");
        return at >= 0 && end > at && text.substring(at, end).contains("selectivite:W2-02:conjointe");
    }
}
