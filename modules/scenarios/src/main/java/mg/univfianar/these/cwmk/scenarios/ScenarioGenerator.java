package mg.univfianar.these.cwmk.scenarios;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Générateur des scénarios de dérive d'E3 (spec/scenarios-derive.md, règle 17 de CLAUDE.md) : transformations
 * déterministes des fichiers d'OULAD <em>avant</em> le chargement, une graine de données par répétition, la même pour
 * toutes les méthodes. Chaque jeu produit est enregistré avec ses paramètres, sa graine et l'empreinte de ses fichiers
 * (manifest.json).
 *
 * <ul>
 *   <li>S0, S4 : données d'OULAD telles quelles (S4 modifie O^e, non les données) ;</li>
 *   <li>S1 (graduelle), S2 (soudaine), S3 (récurrente) : à partir de c*, pour une fraction f(t) des inscriptions de chaque
 *       module, les clics de la fenêtre t sont permutés entre ces inscriptions (marges du module et de la fenêtre
 *       conservées, lien activité → résultat détruit) ; composante extensionnelle (D3-18) : toutes les activités de la
 *       fenêtre sont retirées pour une part {@code extensional} des inscriptions permutées ;</li>
 *   <li>S5 : à partir de c*, une part des scores remise au hasard dans [0, 100] ; une part de lignes contradictoires
 *       (même inscription et même évaluation, autre résultat, de l'autre côté du seuil de 40), présentées au chargement et
 *       refusées par la clé de studentAssessment : elles sont écrites à part (studentAssessment-refusees.csv) et
 *       comptent dans D⁺ (capteur), non dans D (définition 6.5).</li>
 * </ul>
 */
public final class ScenarioGenerator {

    /** Paramètres d'un scénario (docs/E3-criteres.md). */
    public record Params(String scenario, int cStar, int ramp, double extensional, double noise, double contradictions) {
        public static Params defaults(String scenario) {
            return new Params(scenario, 9, 6, 0.30, 0.10, 0.05);
        }
    }

    public static final String REFUSED = "studentAssessment-refusees.csv";
    private static final List<String> FILES = List.of("hierarchie-module.csv", "courses.csv", "assessments.csv", "vle.csv",
            "studentInfo.csv", "studentRegistration.csv", "studentAssessment.csv", "studentVle.csv");

    private ScenarioGenerator() {
    }

    /** f(t) : fraction des inscriptions permutées au cycle t (0 hors dérive). */
    public static double fraction(Params p, int t) {
        if (t < p.cStar()) {
            return 0;
        }
        return switch (p.scenario()) {
            case "S1" -> Math.min(1.0, (double) (t - p.cStar() + 1) / p.ramp());
            case "S2" -> 1.0;
            case "S3" -> ((t - p.cStar()) % 4) < 2 ? 1.0 : 0.0;
            default -> 0.0;
        };
    }

    /**
     * Répertoire de données du scénario : data/oulad pour S0 et S4 ; sinon {@code base}/S&lt;n&gt;-g&lt;seed&gt;, produit s'il
     * n'existe pas (manifest.json présent).
     */
    public static Path dataDirectory(Path oulad, Path base, Params p, long seed) throws IOException {
        if (p.scenario().equals("S0") || p.scenario().equals("S4")) {
            return oulad;
        }
        Path dir = base.resolve(p.scenario() + "-g" + seed);
        if (!Files.exists(dir.resolve("manifest.json"))) {
            generate(oulad, dir, p, seed);
        }
        return dir;
    }

    public static Map<String, Object> generate(Path oulad, Path out, Params p, long seed) throws IOException {
        Files.createDirectories(out);
        Map<String, Integer> length = new HashMap<>();
        for (String[] r : read(oulad.resolve("courses.csv"))) {
            length.put(r[0] + "|" + r[1], Integer.parseInt(r[2]));
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        Random rnd = new Random(seed * 1_000_003L + p.scenario().hashCode());
        for (String f : FILES) {
            if (!(f.equals("studentVle.csv") && List.of("S1", "S2", "S3").contains(p.scenario()))
                    && !(f.equals("studentAssessment.csv") && p.scenario().equals("S5"))) {
                Files.copy(oulad.resolve(f), out.resolve(f), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        switch (p.scenario()) {
            case "S1", "S2", "S3" -> stats.putAll(permuteClicks(oulad, out, p, length, rnd));
            case "S5" -> stats.putAll(noisyAssessments(oulad, out, p, length, rnd));
            default -> throw new IllegalArgumentException("no data transformation for " + p.scenario());
        }
        Map<String, String> sha = new TreeMap<>();
        try (Stream<Path> files = Files.list(out)) {
            for (Path x : files.filter(x -> x.toString().endsWith(".csv")).sorted().toList()) {
                sha.put(x.getFileName().toString(), sha256(x));
            }
        }
        Map<String, Object> manifest = new LinkedHashMap<>();
        manifest.put("scenario", p.scenario());
        manifest.put("params", p);
        manifest.put("seed", seed);
        manifest.put("source", oulad.toString());
        manifest.put("statistics", stats);
        manifest.put("sha256", sha);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(out.resolve("manifest.json").toFile(), manifest);
        return manifest;
    }

    /** Cycle t (1 à 16) d'un jour d'une présentation, ou 0 si la présentation n'est pas suivie par E3. */
    static int cycle(String presentation, int len, int day) {
        int idx = WindowFeatures.PRESENTATIONS.indexOf(presentation);
        if (idx < 0) {
            return 0;
        }
        for (int j = 1; j <= WindowFeatures.WINDOWS; j++) {
            if (day >= WindowFeatures.firstDay(len, j) && day <= WindowFeatures.cutDay(len, j)) {
                return idx * WindowFeatures.WINDOWS + j;
            }
        }
        return 0;
    }

    private static Map<String, Object> permuteClicks(Path oulad, Path out, Params p, Map<String, Integer> length,
                                                     Random rnd) throws IOException {
        // Inscriptions de chaque module-présentation (studentInfo), triées : ordre déterministe.
        Map<String, TreeSet<String>> students = new TreeMap<>();
        for (String[] r : read(oulad.resolve("studentInfo.csv"))) {
            students.computeIfAbsent(r[0] + "|" + r[1], k -> new TreeSet<>()).add(r[2]);
        }
        // Lignes de clics des cycles en dérive, par (module|présentation|cycle) puis étudiant : triplets (site, jour,
        // clics) en entiers, pour tenir en mémoire sous S2 (≈ 5 millions de lignes).
        Map<String, Map<String, IntList>> affected = new TreeMap<>();
        Path target = out.resolve("studentVle.csv");
        long kept = 0;
        try (BufferedReader in = Files.newBufferedReader(oulad.resolve("studentVle.csv"), StandardCharsets.UTF_8);
             BufferedWriter w = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            String header = in.readLine();
            w.write(header);
            w.newLine();
            String line;
            while ((line = in.readLine()) != null) {
                String[] r = split(line);
                Integer len = length.get(r[0] + "|" + r[1]);
                int t = len == null ? 0 : cycle(r[1], len, Integer.parseInt(r[4]));
                if (t > 0 && fraction(p, t) > 0) {
                    affected.computeIfAbsent(r[0] + "|" + r[1] + "|" + t, k -> new TreeMap<>())
                            .computeIfAbsent(r[2], k -> new IntList())
                            .add(Integer.parseInt(r[3]), Integer.parseInt(r[4]), Integer.parseInt(r[5]));
                } else {
                    w.write(line);
                    w.newLine();
                    kept++;
                }
            }
            Map<Integer, int[]> perCycle = new TreeMap<>();
            long removedRows = 0;
            for (Map.Entry<String, Map<String, IntList>> g : affected.entrySet()) {
                String[] key = g.getKey().split("\\|");
                int t = Integer.parseInt(key[2]);
                List<String> pool = new ArrayList<>(students.getOrDefault(key[0] + "|" + key[1], new TreeSet<>()));
                Collections.shuffle(pool, rnd);
                int n = (int) Math.round(fraction(p, t) * pool.size());
                List<String> chosen = new ArrayList<>(pool.subList(0, n));
                Collections.sort(chosen);
                List<String> image = new ArrayList<>(chosen);
                Collections.shuffle(image, rnd);
                // Composante extensionnelle (D3-18) : inscriptions permutées privées de toute activité dans la fenêtre.
                List<String> silenced = new ArrayList<>(chosen);
                Collections.shuffle(silenced, rnd);
                java.util.Set<String> silent = new java.util.HashSet<>(
                        silenced.subList(0, (int) Math.round(p.extensional() * chosen.size())));
                Map<String, String> to = new HashMap<>();
                for (int i = 0; i < chosen.size(); i++) {
                    to.put(chosen.get(i), image.get(i));
                }
                int[] c = perCycle.computeIfAbsent(t, k -> new int[4]);
                c[0] += pool.size();
                c[1] += chosen.size();
                c[2] += silent.size();
                for (Map.Entry<String, IntList> s : g.getValue().entrySet()) {
                    String owner = to.getOrDefault(s.getKey(), s.getKey());
                    IntList rows = s.getValue();
                    for (int i = 0; i < rows.size; i += 3) {
                        if (silent.contains(owner)) {
                            removedRows++;
                            c[3]++;
                            continue;
                        }
                        w.write(join(new String[] {key[0], key[1], owner, String.valueOf(rows.v[i]),
                                String.valueOf(rows.v[i + 1]), String.valueOf(rows.v[i + 2])}));
                        w.newLine();
                    }
                }
                g.setValue(new TreeMap<>());
            }
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("rowsUnchanged", kept);
            stats.put("rowsRemoved", removedRows);
            Map<String, Object> cyc = new LinkedHashMap<>();
            perCycle.forEach((t, c) -> cyc.put(String.valueOf(t), Map.of("fraction", fraction(p, t), "inscriptions", c[0],
                    "permuted", c[1], "silenced", c[2], "rowsRemoved", c[3])));
            stats.put("perCycle", cyc);
            return stats;
        }
    }

    private static Map<String, Object> noisyAssessments(Path oulad, Path out, Params p, Map<String, Integer> length,
                                                        Random rnd) throws IOException {
        Map<String, String[]> assessment = new HashMap<>();
        for (String[] r : read(oulad.resolve("assessments.csv"))) {
            assessment.put(r[2], r);
        }
        long noisy = 0;
        long contradictory = 0;
        long eligible = 0;
        try (BufferedReader in = Files.newBufferedReader(oulad.resolve("studentAssessment.csv"), StandardCharsets.UTF_8);
             BufferedWriter w = Files.newBufferedWriter(out.resolve("studentAssessment.csv"), StandardCharsets.UTF_8);
             BufferedWriter refused = Files.newBufferedWriter(out.resolve(REFUSED), StandardCharsets.UTF_8)) {
            String header = in.readLine();
            w.write(header);
            w.newLine();
            refused.write(header);
            refused.newLine();
            String line;
            while ((line = in.readLine()) != null) {
                String[] r = split(line);
                String[] a = assessment.get(r[0]);
                Integer len = a == null ? null : length.get(a[0] + "|" + a[1]);
                int t = len == null ? 0 : cycle(a[1], len, Integer.parseInt(r[2]));
                if (t >= p.cStar() && !r[4].equals("?")) {
                    eligible++;
                    // Tirages dans un ordre fixe : bruit, puis contradiction.
                    double u = rnd.nextDouble();
                    double v = rnd.nextDouble();
                    int draw = rnd.nextInt(101);
                    int other = rnd.nextInt(1000);
                    if (u < p.noise()) {
                        r[4] = String.valueOf(draw);
                        noisy++;
                    }
                    if (v < p.contradictions()) {
                        int score = Integer.parseInt(r[4]);
                        String[] c = r.clone();
                        c[4] = String.valueOf(score >= WindowFeatures.FAILED ? other % WindowFeatures.FAILED
                                : WindowFeatures.FAILED + other % (101 - WindowFeatures.FAILED));
                        refused.write(join(c));
                        refused.newLine();
                        contradictory++;
                    }
                    w.write(join(r));
                } else {
                    w.write(line);
                }
                w.newLine();
            }
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("eligibleScores", eligible);
        stats.put("noisyScores", noisy);
        stats.put("contradictoryLines", contradictory);
        return stats;
    }

    /** Liste d'entiers extensible (triplets de studentVle). */
    static final class IntList {
        int[] v = new int[12];
        int size;

        void add(int a, int b, int c) {
            if (size + 3 > v.length) {
                v = java.util.Arrays.copyOf(v, v.length * 2);
            }
            v[size++] = a;
            v[size++] = b;
            v[size++] = c;
        }
    }

    static List<String[]> read(Path csv) throws IOException {
        List<String[]> out = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            in.readLine();
            String line;
            while ((line = in.readLine()) != null) {
                out.add(split(line));
            }
        }
        return out;
    }

    /** Lignes d'OULAD : champs entre guillemets, sans virgule ni guillemet internes. */
    static String[] split(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].replace("\"", "");
        }
        return parts;
    }

    static String join(String[] r) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < r.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(r[i]).append('"');
        }
        return sb.toString();
    }

    static String sha256(Path file) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (var in = Files.newInputStream(file)) {
                byte[] buf = new byte[1 << 16];
                int n;
                while ((n = in.read(buf)) > 0) {
                    md.update(buf, 0, n);
                }
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
