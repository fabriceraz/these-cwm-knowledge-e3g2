import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;
import java.util.regex.*;

/**
 * K2-temps de docs/G2-criteres.md (D5-12) : la charge W sur PostgreSQL, états C0, C2 et A/A de fin de 2013J et de fin de 2014B, évalués sur 2014B
 * et 2014J. Chaque état applique ce que ses connaissances confirmées permettent ; E2G2 ne produit aucune structure SQL, seules comptent donc les
 * statistiques. La seule statistique traduisible en objet PostgreSQL est la sélectivité conjointe de W2-02 : CREATE STATISTICS sur les colonnes
 * de son filtre. Le reste n'a pas d'objet équivalent, et ANALYZE couvre déjà les statistiques d'une colonne.
 *
 * Usage (depuis la racine, machine au repos, classpath avec le pilote PostgreSQL) : java -cp <pilote> scripts/G2Temps.java <racine>
 * Plan : 1 échauffement puis 10 exécutions par requête ; ordre des conditions tourné d'une graine à l'autre ; réponses comparées par empreinte.
 * Sortie : results/G2/E2G2-temps.json.
 */
public class G2Temps {

    static final String[] CONDITIONS = {"C0", "C2", "AA"};
    static final int WARMUP = 1;
    static final int RUNS = 10;
    static final String STATISTICS = "CREATE STATISTICS g2_w202 (dependencies, mcv, ndistinct) ON highest_education, imd_band, region FROM studentinfo";

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        Map<String, String> queries = new TreeMap<>();
        try (DirectoryStream<Path> d = Files.newDirectoryStream(root.resolve("modules/workload/src/main/resources/W"), "*.sql")) {
            for (Path f : d) {
                String sql = String.join("\n", Files.readAllLines(f).stream().filter(l -> !l.startsWith("--")).toList());
                queries.put(f.getFileName().toString().replace(".sql", ""), sql.replace("${N_ECHECS}", "2").replace("AS DOUBLE)", "AS DOUBLE PRECISION)"));
            }
        }
        int[][] evaluated = {{8, 0}, {12, 1}};
        String[] presentations = {"2014B", "2014J"};
        StringBuilder out = new StringBuilder("{\n\"plan\": {\"echauffement\": 1, \"executions\": 10, \"base\": \"PostgreSQL 18\"},\n\"mesures\": [\n");
        boolean first = true;
        try (Connection c = DriverManager.getConnection("jdbc:postgresql://localhost:5432/cwmk_g2?user=cwmk"); Statement st = c.createStatement()) {
            st.execute("SET jit = off");
            for (int[] e : evaluated) {
                for (int g = 0; g < 5; g++) {
                    for (int k = 0; k < CONDITIONS.length; k++) {
                        String cond = CONDITIONS[(k + g) % CONDITIONS.length];
                        boolean statistics = conjoint(root, cond, g, e[0]);
                        st.execute("DROP STATISTICS IF EXISTS g2_w202");
                        if (statistics) {
                            st.execute(STATISTICS);
                        }
                        st.execute("ANALYZE");
                        for (Map.Entry<String, String> q : queries.entrySet()) {
                            String sql = q.getValue().replace("${P}", presentations[e[1]]);
                            double[] ms = new double[RUNS];
                            String sha = null;
                            long rows = 0;
                            for (int i = 0; i < WARMUP + RUNS; i++) {
                                MessageDigest md = MessageDigest.getInstance("SHA-256");
                                long n = 0;
                                long t0 = System.nanoTime();
                                try (ResultSet r = st.executeQuery(sql)) {
                                    int cols = r.getMetaData().getColumnCount();
                                    while (r.next()) {
                                        StringBuilder line = new StringBuilder();
                                        for (int j = 1; j <= cols; j++) {
                                            line.append(r.getString(j)).append('\t');
                                        }
                                        md.update(line.toString().getBytes(StandardCharsets.UTF_8));
                                        n++;
                                    }
                                }
                                double t = (System.nanoTime() - t0) / 1e6;
                                if (i >= WARMUP) {
                                    ms[i - WARMUP] = t;
                                }
                                sha = HexFormat.of().formatHex(md.digest());
                                rows = n;
                            }
                            double[] sorted = ms.clone();
                            Arrays.sort(sorted);
                            double median = (sorted[RUNS / 2 - 1] + sorted[RUNS / 2]) / 2;
                            out.append(first ? "" : ",\n").append(String.format(Locale.ROOT,
                                    "{\"presentation\":\"%s\",\"condition\":\"%s\",\"seed\":%d,\"statistics\":%b,\"query\":\"%s\",\"medianMs\":%.3f,\"rows\":%d,\"sha\":\"%s\"}",
                                    presentations[e[1]], cond, g, statistics, q.getKey(), median, rows, sha));
                            first = false;
                        }
                        System.out.printf("%s %s g%d stat=%b%n", presentations[e[1]], cond, g, statistics);
                    }
                }
            }
            st.execute("DROP STATISTICS IF EXISTS g2_w202");
        }
        out.append("\n]\n}\n");
        Files.writeString(root.resolve("results/G2/E2G2-temps.json"), out.toString());
    }

    /** La sélectivité conjointe de W2-02 est-elle confirmée dans l'état de fin du cycle ? Seule ligne du run lue ici. */
    static boolean conjoint(Path root, String cond, int g, int cycle) throws Exception {
        String name = "S0-M0-g" + g + (cond.equals("AA") ? "-r1" : "");
        String text = Files.readString(root.resolve("results/G2/E2G2/" + cond + "/" + name + ".json"));
        int at = text.indexOf("\"cycle\" : " + cycle + ",");
        int end = text.indexOf("\"cycle\" : " + (cycle + 1) + ",");
        Matcher m = Pattern.compile("selectivite:W2-02:conjointe").matcher(text.substring(at, end));
        return m.find();
    }
}
