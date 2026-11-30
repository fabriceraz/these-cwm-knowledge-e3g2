package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.experiments.E16Concordance.Dataset;
import mg.univfianar.these.cwmk.experiments.E16Concordance.Form;

import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * E1.6 — répétition des mesures de coût (protocole, ajout du 24/10/2026) : pour chaque forme et chaque
 * taille de la mesure des coûts d'{@link E16Concordance} (k = 10, mêmes jeux de données et même graine),
 * une exécution d'échauffement non comptée puis N exécutions mesurées, pour HermiT (cohérence de
 * {α} ∪ A_D) et pour SQL (lecture close). Médiane, quartiles, extrêmes, écart interquartile relatif et
 * coefficient de variation.
 *
 * Sorties : results/E1.6-couts-repetes.csv, results/E1.6-couts-synthese.csv et .json.
 * Propriétés : e16.reps (défaut 10), e16.timeout (secondes, défaut 600), e16.variant=index pour la seule
 * forme (i) avec un index non unique sur les colonnes de jointure (sorties results/E1.6-couts-index-*).
 */
public final class E16CostRepetitions {

    private E16CostRepetitions() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        int reps = Integer.parseInt(System.getProperty("e16.reps", "10"));
        long timeout = Long.parseLong(System.getProperty("e16.timeout", "600"));
        boolean indexed = "index".equals(System.getProperty("e16.variant"));
        String suffix = indexed ? "-index" : "";
        List<Form> forms = indexed ? List.of(Form.DISJOINTNESS) : List.of(Form.values());
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "hermit");
            t.setDaemon(true);
            return t;
        });
        List<Map<String, Object>> runs = new ArrayList<>();
        List<Map<String, Object>> summary = new ArrayList<>();
        OuladDatabase.Loaded db = OuladDatabase.openFull();
        try (Connection c = db.connection()) {
            E16Concordance.measureWithoutResultReuse(c);
            for (Form form : forms) {
                for (int pct : E16Concordance.COST_PCTS) {
                    Dataset d = E16Concordance.dataset(c, f, form, pct, E16Concordance.COST_K, indexed);
                    E16Concordance.sqlDetection(c, form); // échauffement
                    double[] sql = new double[reps];
                    for (int i = 0; i < reps; i++) {
                        sql[i] = E16Concordance.sqlDetection(c, form)[1] / 1e6;
                    }
                    Map<String, Object> h = E16Concordance.hermit(c, d, timeout, pool, reps + 1, false);
                    @SuppressWarnings("unchecked")
                    List<Double> all = (List<Double>) h.get("runsMs");
                    boolean ok = "ok".equals(h.get("status"));
                    double[] hermit = ok ? all.subList(1, all.size()).stream().mapToDouble(Double::doubleValue).toArray() : new double[0];
                    for (int i = 0; i < reps; i++) {
                        runs.add(RunMetadata.ordered("form", form.code, "samplePct", pct, "run", i + 1,
                                "sqlMs", sql[i], "hermitMs", i < hermit.length ? hermit[i] : null));
                    }
                    long violations = E16Concordance.sqlDetection(c, form)[0];
                    Map<String, Object> row = RunMetadata.ordered("form", form.code, "samplePct", pct, "baseRows", d.baseRows(),
                            "sqlViolations", violations,
                            "aboxAssertions", h.get("aboxAssertions"), "hermitStatus", h.get("status"),
                            "hermitWarmupMs", all.isEmpty() ? null : all.get(0), "hermit", stats(hermit), "sql", stats(sql));
                    summary.add(row);
                    Map<?, ?> hs = (Map<?, ?>) row.get("hermit");
                    System.out.printf("[E1.6] répétitions (%s) %d %% : HermiT médiane %s ms [Q1 %s ; Q3 %s], CV %s ; SQL médiane %s ms%n",
                            form.code, pct, hs.get("median"), hs.get("q1"), hs.get("q3"), hs.get("cv"),
                            ((Map<?, ?>) row.get("sql")).get("median"));
                    if (!ok) {
                        break; // délai dépassé : on n'essaie pas d'échantillon plus grand
                    }
                }
            }
            try (Statement s = c.createStatement()) {
                s.execute("DROP SCHEMA IF EXISTS \"" + E16Concordance.SCHEMA + "\" CASCADE");
            }
        } finally {
            pool.shutdownNow();
        }

        Runtime rt = Runtime.getRuntime();
        Map<String, Object> config = RunMetadata.ordered("seed", E16Concordance.SEED, "costK", E16Concordance.COST_K,
                "costSamplePct", Arrays.stream(E16Concordance.COST_PCTS).boxed().toList(), "repetitions", reps,
                "warmupRuns", 1, "hermitTimeoutSeconds", timeout, "availableProcessors", rt.availableProcessors(),
                "maxHeapMb", rt.maxMemory() / (1024 * 1024), "jvmArguments", ManagementFactory.getRuntimeMXBean().getInputArguments(),
                "quantiles", "interpolation linéaire (type 7)", "h2File", db.file().toString(),
                "variant", indexed ? "forme (i), index non unique sur les colonnes de jointure" : "toutes formes, sans index");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.6/couts-repetes" + suffix, config));
        out.put("summary", summary);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E1.6-couts" + suffix + "-synthese.json").toFile(), out);
        StringBuilder r = new StringBuilder("form,samplePct,run,sqlMs,hermitMs\n");
        for (Map<String, Object> x : runs) {
            r.append(x.get("form")).append(',').append(x.get("samplePct")).append(',').append(x.get("run")).append(',')
                    .append(x.get("sqlMs")).append(',').append(x.get("hermitMs") == null ? "" : x.get("hermitMs")).append('\n');
        }
        Files.writeString(results.resolve("E1.6-couts" + suffix + "-repetes.csv"), r.toString(), StandardCharsets.UTF_8);
        StringBuilder s = new StringBuilder("form,samplePct,baseRows,aboxAssertions,hermitStatus,n,hermitMedianMs,hermitQ1Ms,hermitQ3Ms,"
                + "hermitMinMs,hermitMaxMs,hermitRelIqr,hermitCv,sqlMedianMs,sqlQ1Ms,sqlQ3Ms\n");
        for (Map<String, Object> x : summary) {
            Map<?, ?> h = (Map<?, ?>) x.get("hermit");
            Map<?, ?> q = (Map<?, ?>) x.get("sql");
            s.append(String.join(",", List.of(String.valueOf(x.get("form")), String.valueOf(x.get("samplePct")),
                    String.valueOf(x.get("baseRows")), String.valueOf(x.get("aboxAssertions")), "\"" + x.get("hermitStatus") + "\"",
                    String.valueOf(h.get("n")), String.valueOf(h.get("median")), String.valueOf(h.get("q1")), String.valueOf(h.get("q3")),
                    String.valueOf(h.get("min")), String.valueOf(h.get("max")), String.valueOf(h.get("relIqr")), String.valueOf(h.get("cv")),
                    String.valueOf(q.get("median")), String.valueOf(q.get("q1")), String.valueOf(q.get("q3"))))).append('\n');
        }
        Files.writeString(results.resolve("E1.6-couts" + suffix + "-synthese.csv"), s.toString(), StandardCharsets.UTF_8);
        System.out.println("[E1.6] répétitions des coûts : résultats dans " + results);
    }

    /** Statistiques d'un échantillon (quantiles par interpolation linéaire). */
    static Map<String, Object> stats(double[] v) {
        if (v.length == 0) {
            return RunMetadata.ordered("n", 0, "median", null, "q1", null, "q3", null, "min", null, "max", null,
                    "relIqr", null, "cv", null);
        }
        double[] x = v.clone();
        Arrays.sort(x);
        double mean = Arrays.stream(x).average().orElse(0);
        double sd = x.length < 2 ? 0 : Math.sqrt(Arrays.stream(x).map(a -> (a - mean) * (a - mean)).sum() / (x.length - 1));
        double med = quantile(x, 0.5);
        double q1 = quantile(x, 0.25);
        double q3 = quantile(x, 0.75);
        return RunMetadata.ordered("n", x.length, "median", round(med), "q1", round(q1), "q3", round(q3), "min", round(x[0]),
                "max", round(x[x.length - 1]), "mean", round(mean), "sd", round(sd),
                "relIqr", med == 0 ? null : round((q3 - q1) / med), "cv", mean == 0 ? null : round(sd / mean));
    }

    static double quantile(double[] sorted, double p) {
        double h = (sorted.length - 1) * p;
        int lo = (int) Math.floor(h);
        int hi = (int) Math.ceil(h);
        return sorted[lo] + (h - lo) * (sorted[hi] - sorted[lo]);
    }

    private static double round(double v) {
        return Math.round(v * 1000) / 1000.0;
    }
}
