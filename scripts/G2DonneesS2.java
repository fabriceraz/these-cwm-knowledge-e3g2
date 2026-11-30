import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.scenarios.ScenarioGenerator;

/**
 * Jeux de données S2 d'E3G2 (section 4 de docs/G2-criteres.md, décision 3 du 08/11/2026 : graines de données 15 à 19, neuves).
 *
 * Pour chaque graine : génération par le générateur déterministe d'E3 (ScenarioGenerator, règle 17), avec les paramètres de scénario
 * que lit E3Run (config/gouvernance-e3.json) ; contrôle des empreintes du manifeste sur les fichiers écrits ; base H2 hors dépôt,
 * construite comme par le premier run d'une graine (OuladDatabase.openFull) ; décompte des lignes ; puis suppression des CSV du jeu,
 * manifeste gardé, comme scripts/e3_campagne.py. Déterminisme : le jeu de la première graine est produit une seconde fois dans un
 * répertoire de travail, et ses empreintes sont comparées. Les jeux S2 des graines 10 à 14 (E2G2v2) sont relevés avant et après
 * (présence et empreinte du manifeste) : ils ne doivent pas changer. Rien n'est écrit sous cwmk-e3 ni cwmk-e4 (règle 21).
 *
 * Usage : java -cp <classpath> scripts/G2DonneesS2.java <racine> <sortie.json> <répertoire de travail> 15 16 17 18 19
 * Refuse une graine dont le jeu ou la base existe déjà : les jeux sont neufs.
 */
public class G2DonneesS2 {

    static final HexFormat HEX = HexFormat.of();

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]).toAbsolutePath();
        Path out = Path.of(a[1]);
        Path scratch = Path.of(a[2]);
        List<Long> seeds = new ArrayList<>();
        for (int i = 3; i < a.length; i++) {
            seeds.add(Long.parseLong(a[i]));
        }
        Path work = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");
        ObjectMapper m = new ObjectMapper().enable(JsonParser.Feature.ALLOW_COMMENTS);
        JsonNode sc = m.readTree(Files.readString(root.resolve("config/gouvernance-e3.json"))).path("scenario");
        ScenarioGenerator.Params p = new ScenarioGenerator.Params("S2", sc.path("cStar").asInt(), sc.path("rampe").asInt(),
                sc.path("extensionnelle").asDouble(), sc.path("bruit").asDouble(), sc.path("contradictions").asDouble());
        Path oulad = root.resolve("data/oulad");
        for (long g : seeds) {
            if (g >= 10 && g <= 14) {
                throw new IllegalArgumentException("graine " + g + " : réservée à E2G2v2");
            }
            if (Files.exists(work.resolve("data/S2-g" + g)) || Files.exists(work.resolve("h2/S2-g" + g))) {
                throw new IllegalStateException("jeu S2-g" + g + " déjà présent sous " + work + " : les jeux d'E3G2 sont neufs");
            }
        }
        Map<String, Object> before = e2g2v2State(work);

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, Object> determinism = null;
        for (long g : seeds) {
            Path data = work.resolve("data/S2-g" + g);
            Path h2 = work.resolve("h2/S2-g" + g);
            long t0 = System.nanoTime();
            System.out.printf("[G2 données S2] graine %d : génération%n", g);
            Map<String, Object> manifest = ScenarioGenerator.generate(oulad, data, p, g);
            double generation = (System.nanoTime() - t0) / 1e9;
            @SuppressWarnings("unchecked")
            Map<String, String> sha = (Map<String, String>) manifest.get("sha256");
            Map<String, String> onDisk = csvHashes(data);
            if (!onDisk.equals(sha)) {
                throw new IllegalStateException("S2-g" + g + " : empreintes du manifeste différentes des fichiers écrits");
            }
            if (determinism == null) {
                System.out.printf("[G2 données S2] graine %d : seconde génération (déterminisme)%n", g);
                Path again = scratch.resolve("S2-g" + g + "-bis");
                if (Files.exists(again)) {
                    throw new IllegalStateException(again + " existe déjà");
                }
                Map<String, Object> second = ScenarioGenerator.generate(oulad, again, p, g);
                boolean same = second.get("sha256").equals(manifest.get("sha256"))
                        && m.writeValueAsString(second.get("statistics")).equals(m.writeValueAsString(manifest.get("statistics")));
                determinism = ordered("seed", g, "directory", again.toString(), "identicalSha256AndStatistics", same,
                        "manifestSha256Bis", sha256(again.resolve("manifest.json")));
                deleteTree(again);
                if (!same) {
                    throw new IllegalStateException("S2-g" + g + " : deux générations différentes (règle 17)");
                }
            }
            System.out.printf("[G2 données S2] graine %d : base H2%n", g);
            long t1 = System.nanoTime();
            Map<String, Long> counts;
            OuladDatabase.Loaded loaded = OuladDatabase.openFull(h2, data);
            try (Connection c = loaded.connection()) {
                counts = OuladDatabase.rowCounts(c);
            }
            double build = (System.nanoTime() - t1) / 1e9;
            List<String> removed = new ArrayList<>();
            try (Stream<Path> files = Files.list(data)) {
                for (Path x : files.sorted().toList()) {
                    String name = x.getFileName().toString();
                    if (name.endsWith(".csv") && !name.equals(ScenarioGenerator.REFUSED)) {
                        Files.delete(x);
                        removed.add(name);
                    }
                }
            }
            Map<String, Object> stats = new LinkedHashMap<>();
            @SuppressWarnings("unchecked")
            Map<String, Object> st = (Map<String, Object>) manifest.get("statistics");
            stats.put("rowsUnchanged", st.get("rowsUnchanged"));
            stats.put("rowsRemoved", st.get("rowsRemoved"));
            rows.add(ordered("seed", g, "dataDirectory", data.toString(), "manifestSha256", sha256(data.resolve("manifest.json")),
                    "csvSha256", sha, "statistics", stats, "generationSeconds", round(generation),
                    "h2Directory", h2.toString(), "h2Bytes", Files.size(loaded.file()), "h2BuildSeconds", round(build),
                    "h2RowCounts", counts, "csvRemovedAfterLoad", removed));
            System.out.printf("[G2 données S2] graine %d : %.0f s + %.0f s, studentVle %s%n", g, generation, build,
                    sha.get("studentVle.csv"));
        }
        Map<String, Object> after = e2g2v2State(work);
        if (!before.equals(after)) {
            throw new IllegalStateException("jeux S2 des graines 10 à 14 modifiés : " + before + " -> " + after);
        }
        long distinct = rows.stream().map(r -> ((Map<?, ?>) r.get("csvSha256")).get("studentVle.csv")).distinct().count();

        Map<String, Object> meta = ordered("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString(),
                "gitCommit", git(root, "rev-parse", "HEAD").strip(), "gitStatus", git(root, "status", "--porcelain").strip(),
                "java", System.getProperty("java.version"), "program", "scripts/G2DonneesS2.java",
                "generator", "mg.univfianar.these.cwmk.scenarios.ScenarioGenerator", "source", oulad.toString(),
                "sourceSha256SUMS", sha256(oulad.resolve("SHA256SUMS")), "params", p, "seeds", seeds,
                "criteria", "section 4 de docs/G2-criteres.md (D5-26), décision 3 du 08/11/2026");
        Map<String, Object> result = ordered("metadata", meta, "datasets", rows, "determinism", determinism,
                "distinctStudentVle", distinct + " empreintes distinctes sur " + rows.size(),
                "e2g2v2SeedsBefore", before, "e2g2v2SeedsAfter", after, "e2g2v2SeedsUnchanged", true);
        Files.createDirectories(out.toAbsolutePath().getParent());
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(out.toFile(), result);
        System.out.println("[G2 données S2] écrit " + out);
    }

    /** Présence et empreinte du manifeste des jeux S2 des graines 10 à 14, et présence de leurs bases H2. */
    static Map<String, Object> e2g2v2State(Path work) throws IOException {
        Map<String, Object> s = new TreeMap<>();
        for (int g = 10; g <= 14; g++) {
            Path manifest = work.resolve("data/S2-g" + g + "/manifest.json");
            s.put("S2-g" + g, ordered("manifestSha256", Files.exists(manifest) ? sha256(manifest) : null,
                    "h2", Files.exists(work.resolve("h2/S2-g" + g + "/oulad.mv.db"))));
        }
        return s;
    }

    static Map<String, String> csvHashes(Path dir) throws IOException {
        Map<String, String> sha = new TreeMap<>();
        try (Stream<Path> files = Files.list(dir)) {
            for (Path x : files.filter(x -> x.toString().endsWith(".csv")).sorted().toList()) {
                sha.put(x.getFileName().toString(), sha256(x));
            }
        }
        return sha;
    }

    static String sha256(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 20];
            for (int n; (n = in.read(buf)) > 0; ) {
                d.update(buf, 0, n);
            }
            return HEX.formatHex(d.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static void deleteTree(Path dir) throws IOException {
        try (Stream<Path> w = Files.walk(dir)) {
            for (Path x : w.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(x);
            }
        }
    }

    static String git(Path root, String... args) throws Exception {
        List<String> cmd = new ArrayList<>(List.of("git"));
        cmd.addAll(List.of(args));
        Process pr = new ProcessBuilder(cmd).directory(root.toFile()).redirectErrorStream(true).start();
        String s = new String(pr.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        pr.waitFor();
        return s;
    }

    static double round(double x) {
        return Math.round(x * 10) / 10.0;
    }

    static Map<String, Object> ordered(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }
}
