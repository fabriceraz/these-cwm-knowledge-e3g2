package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import mg.univfianar.these.cwmk.workload.E2Database;
import mg.univfianar.these.cwmk.workload.Workload;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Verdicts d'E2.4 et tableau descriptif d'E2.5, strictement selon docs/E2-criteres.md (figé avant exécution) : lit
 * les sorties brutes de {@link E24Main} ({@code results/E2/E2.4/} et {@code results/E2/E2.5/}) et écrit
 * {@code results/E2/E2.4-principale.{json,csv}} et {@code results/E2/E2.5-ablations.{json,csv}}.
 *
 * <ul>
 *   <li>K-coh : I1 de C2 à chaque cycle et graine (cohérente selon les deux raisonneurs, aucun nouveau concept
 *       insatisfiable) ;</li>
 *   <li>K-contraste : C1 produit-il au moins une incohérence, un nouveau concept insatisfiable ou un rejet à tort ?</li>
 *   <li>K-rejets : I2(C2) ≤ I2(C1) à chaque cycle évalué et graine ;</li>
 *   <li>K-réponses : empreintes de W identiques à C0 pour toute requête non touchée par une réinjection sémantique
 *       (requêtes touchées seulement par des actions opérationnelles, et requêtes non touchées, rapportées à part) ;
 *       une requête est touchée par une réinjection sémantique si elle lit une table dont des lignes ont été
 *       refusées ;</li>
 *   <li>K-temps : au cycle évalué 4 (3 rapporté), r_q = médiane sur les graines des médianes C2 / même chose pour C0 ;
 *       Wilcoxon signé unilatéral sur les 22 log r_q (H1 : C2 plus rapide) ;</li>
 *   <li>K-qualité : Δ = moyenne sur les graines de F1(C2) − F1(C0) ; bootstrap stratifié par module, 10 000
 *       tirages, percentile, graine maîtresse ; p = proportion des tirages où Δ ≤ 0 ;</li>
 *   <li>Holm sur {K-temps e3, K-temps e4, K-qualité e3, K-qualité e4}, α = 0,05 ; garde de non-dégradation.</li>
 * </ul>
 */
public final class E24Analysis {

    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final double ALPHA = 0.05;
    private static final int DRAWS = 10_000;
    private static final Pattern TABLE = Pattern.compile("\\b(?:FROM|JOIN)\\s+([A-Za-z_][A-Za-z0-9_]*)", Pattern.CASE_INSENSITIVE);

    private E24Analysis() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = root.resolve("results/E2");
        String main = System.getProperty("e2.e24.main", "E2.4");
        String ablations = System.getProperty("e2.e24.ablations", "E2.5");
        List<Integer> seeds = new ArrayList<>();
        for (int g = 0; g < Integer.getInteger("e2.e24.nseeds", 10); g++) {
            seeds.add(g);
        }
        long master = E2Oulad.config(root).path("graineMaitresse").asLong();
        Map<String, Workload.Query> queries = Workload.byId();
        Map<String, Set<String>> tablesOf = new LinkedHashMap<>();
        queries.forEach((id, q) -> tablesOf.put(id, tables(q.sql())));

        Data d = new Data(results.resolve(main), seeds);
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> criteria = new LinkedHashMap<>();

        // K-coh
        List<String> cohFailures = new ArrayList<>();
        for (int g : seeds) {
            for (JsonNode cyc : d.run("C2", g).path("cycles")) {
                JsonNode i1 = cyc.path("I1");
                if (!i1.path("consistent").asBoolean() || !i1.path("newlyUnsatisfiable").isEmpty()) {
                    cohFailures.add("g" + g + " cycle " + cyc.path("cycle").asInt() + " : " + i1);
                }
            }
        }
        boolean kCoh = cohFailures.isEmpty();
        criteria.put("K-coh", RunMetadata.ordered("satisfied", kCoh, "failures", cohFailures));

        // K-contraste
        List<String> c1Events = new ArrayList<>();
        for (int g : seeds) {
            for (JsonNode cyc : d.run("C1", g).path("cycles")) {
                JsonNode i1 = cyc.path("I1");
                if (!i1.path("consistent").asBoolean() || !i1.path("newlyUnsatisfiable").isEmpty()) {
                    c1Events.add("g" + g + " cycle " + cyc.path("cycle").asInt() + " : I1 " + i1);
                }
                long wrongful = cyc.path("evaluation").path("I2").path("wrongfulRejections").asLong(0);
                if (wrongful > 0) {
                    c1Events.add("g" + g + " e " + (cyc.path("cycle").asInt() + 1) + " : I2 = " + wrongful);
                }
            }
        }
        boolean kContrast = !c1Events.isEmpty();
        criteria.put("K-contraste", RunMetadata.ordered("satisfied", kContrast, "c1Events", c1Events, "note", kContrast ? ""
                : "C1 ne produit aucune incohérence ni rejet à tort : les données n'exercent pas le risque ; la partie"
                + " « contrairement à une réinjection non filtrée » de H2 n'est pas confirmée"));

        // K-rejets
        List<String> rejFailures = new ArrayList<>();
        Map<String, Object> rejTable = new LinkedHashMap<>();
        boolean c2Zero = true;
        for (int e = 2; e <= 4; e++) {
            List<Long> c1 = new ArrayList<>();
            List<Long> c2 = new ArrayList<>();
            for (int g : seeds) {
                long a = wrongful(d.evaluation("C1", g, e));
                long b = wrongful(d.evaluation("C2", g, e));
                c1.add(a);
                c2.add(b);
                c2Zero &= b == 0;
                if (b > a) {
                    rejFailures.add("e" + e + " g" + g + " : C2 " + b + " > C1 " + a);
                }
            }
            rejTable.put("e" + e, RunMetadata.ordered("C1", c1, "C2", c2));
        }
        criteria.put("K-rejets", RunMetadata.ordered("satisfied", rejFailures.isEmpty(), "c2AlwaysZero", c2Zero,
                "byEvaluatedCycle", rejTable, "failures", rejFailures));

        // K-réponses
        List<String> answerDefects = new ArrayList<>();
        Map<String, Integer> classification = new TreeMap<>();
        for (int e = 2; e <= 4; e++) {
            for (int g : seeds) {
                JsonNode w0 = d.workload("C0", g, e);
                JsonNode w2 = d.workload("C2", g, e);
                JsonNode ev = d.evaluation("C2", g, e);
                Set<String> refusedTables = new HashSet<>();
                ev.path("I2").path("refusedByTable").fields().forEachRemaining(x -> {
                    if (x.getValue().asLong() > 0) {
                        refusedTables.add(x.getKey().toLowerCase(Locale.ROOT));
                    }
                });
                Set<String> indexed = new HashSet<>();
                for (JsonNode s : ev.path("sqlState").path("structures")) {
                    if (s.path("kind").asText().equals("UNIQUE") || s.path("kind").asText().equals("ETL-FD")) {
                        indexed.add(s.path("table").asText().toLowerCase(Locale.ROOT));
                    }
                }
                List<String> stats = new ArrayList<>();
                ev.path("appliedStatistics").forEach(x -> stats.add(x.asText()));
                for (String q : queries.keySet()) {
                    Set<String> t = tablesOf.get(q);
                    boolean semantic = t.stream().anyMatch(refusedTables::contains);
                    boolean operational = stats.stream().anyMatch(s -> s.contains(":" + q + ":"))
                            || t.stream().anyMatch(indexed::contains);
                    String cls = semantic ? "sémantique" : operational ? "opérationnelle seulement" : "non touchée";
                    classification.merge(cls, 1, Integer::sum);
                    String a0 = w0.path("queries").path(q).path("answerSha256").asText();
                    String a2 = w2.path("queries").path(q).path("answerSha256").asText();
                    if (!semantic && !a0.equals(a2)) {
                        answerDefects.add("e" + e + " g" + g + " " + q + " (" + cls + ")");
                    }
                }
            }
        }
        boolean kAnswers = answerDefects.isEmpty();
        criteria.put("K-réponses", RunMetadata.ordered("satisfied", kAnswers, "classification", classification,
                "defects", answerDefects));

        // K-temps et K-qualité, cycles évalués 3 et 4
        Map<String, Double> pRaw = new LinkedHashMap<>();
        Map<String, Object> time = new LinkedHashMap<>();
        Map<String, Object> quality = new LinkedHashMap<>();
        Map<String, double[]> deltaCi = new LinkedHashMap<>();
        for (int e = 2; e <= 4; e++) {
            Map<String, Object> t = timeComparison(d, seeds, queries, e);
            time.put("e" + e, t);
            Map<String, Object> qy = qualityComparison(root, d, seeds, e, master);
            quality.put("e" + e, qy);
            deltaCi.put("e" + e, new double[] {(double) qy.get("ciLow"), (double) qy.get("ciHigh")});
            if (e >= 3) {
                pRaw.put("K-temps e" + e, (Double) t.get("pWilcoxon"));
                pRaw.put("K-qualité e" + e, (Double) qy.get("pBootstrap"));
            }
        }
        Map<String, Double> pAdj = holm(pRaw);
        ((Map<String, Object>) time.get("e3")).put("pHolm", pAdj.get("K-temps e3"));
        ((Map<String, Object>) time.get("e4")).put("pHolm", pAdj.get("K-temps e4"));
        ((Map<String, Object>) quality.get("e3")).put("pHolm", pAdj.get("K-qualité e3"));
        ((Map<String, Object>) quality.get("e4")).put("pHolm", pAdj.get("K-qualité e4"));
        boolean kTime = pAdj.get("K-temps e4") < ALPHA;
        Map<String, Object> q4 = (Map<String, Object>) quality.get("e4");
        boolean kQuality = (double) q4.get("delta") > 0 && (double) q4.get("ciLow") > 0 && pAdj.get("K-qualité e4") < ALPHA;
        boolean guard = deltaCi.get("e3")[0] >= -0.01 && deltaCi.get("e4")[0] >= -0.01;
        criteria.put("K-temps", RunMetadata.ordered("satisfied", kTime, "byEvaluatedCycle", time));
        criteria.put("K-qualité", RunMetadata.ordered("satisfied", kQuality, "byEvaluatedCycle", quality));
        criteria.put("garde-non-degradation", RunMetadata.ordered("satisfied", guard, "ciLowE3", deltaCi.get("e3")[0],
                "ciLowE4", deltaCi.get("e4")[0]));
        criteria.put("holm", RunMetadata.ordered("family", pRaw.keySet(), "raw", pRaw, "adjusted", pAdj, "alpha", ALPHA));
        criteria.put("K-taille", size(d, seeds));

        String verdict;
        if (!kCoh || !kAnswers) {
            verdict = "non confirmée";
        } else if (kContrast && rejFailures.isEmpty() && (kTime || kQuality) && guard) {
            verdict = "confirmée";
        } else {
            verdict = "partiellement confirmée";
        }
        out.put("metadata", RunMetadata.collect(root, "E2.4/principale", RunMetadata.ordered("criteria", "docs/E2-criteres.md",
                "criteriaSha256", E2Files.sha256(root.resolve("docs/E2-criteres.md")), "seeds", seeds, "draws", DRAWS,
                "alpha", ALPHA, "rawCommits", d.commits())));
        out.put("criteria", criteria);
        out.put("verdictH2", verdict);
        out.put("i6", cost(d, seeds, List.of("C0", "C1", "C2")));
        JSON.writeValue(results.resolve(main + "-principale.json").toFile(), out);
        Files.writeString(results.resolve(main + "-principale.csv"), csvTime(time), StandardCharsets.UTF_8);
        System.out.printf("[E2.4] K-coh %s, K-contraste %s, K-rejets %s, K-réponses %s, K-temps %s, K-qualité %s, garde %s"
                        + " : H2 %s%n", kCoh, kContrast, rejFailures.isEmpty(), kAnswers, kTime, kQuality, guard, verdict);

        Path ab = results.resolve(ablations);
        if (Files.isDirectory(ab.resolve("runs"))) {
            ablations(root, results, ablations, d, new Data(ab, seeds), seeds, queries);
        }
    }

    // ------------------------------------------------------------------ temps

    @SuppressWarnings("unchecked")
    private static Map<String, Object> timeComparison(Data d, List<Integer> seeds, Map<String, Workload.Query> queries,
                                                      int e) throws Exception {
        Map<String, Object> perQuery = new LinkedHashMap<>();
        double[] logs = new double[queries.size()];
        Map<String, List<Double>> byFamily = new TreeMap<>();
        int i = 0;
        for (String q : queries.keySet()) {
            double m0 = medianOverSeeds(d, "C0", seeds, e, q);
            double m2 = medianOverSeeds(d, "C2", seeds, e, q);
            double m1 = medianOverSeeds(d, "C1", seeds, e, q);
            double r = m2 / m0;
            logs[i++] = Math.log(r);
            byFamily.computeIfAbsent(queries.get(q).family(), k -> new ArrayList<>()).add(r);
            perQuery.put(q, RunMetadata.ordered("medianC0Ms", m0, "medianC1Ms", m1, "medianC2Ms", m2, "ratioC2C0", r,
                    "halfWidthC0", halfWidth(d, "C0", seeds, e, q), "halfWidthC2", halfWidth(d, "C2", seeds, e, q)));
        }
        Map<String, Object> families = new LinkedHashMap<>();
        byFamily.forEach((f, rs) -> families.put(f, median(rs.stream().mapToDouble(Double::doubleValue).toArray())));
        double[] ratios = Arrays.stream(logs).map(Math::exp).toArray();
        return RunMetadata.ordered("medianRatio", median(ratios), "medianRatioByFamily", families,
                "pWilcoxon", wilcoxonLess(logs), "queries", perQuery);
    }

    private static double medianOverSeeds(Data d, String cond, List<Integer> seeds, int e, String q) throws Exception {
        double[] m = new double[seeds.size()];
        for (int i = 0; i < seeds.size(); i++) {
            m[i] = d.workload(cond, seeds.get(i), e).path("queries").path(q).path("medianMs").asDouble();
        }
        return median(m);
    }

    /**
     * Demi-largeur relative de l'intervalle à 95 % de la médiane (statistiques d'ordre, approximation binomiale), sur
     * les N exécutions de la première graine : précision obtenue, rapportée (pilote non réalisé).
     */
    private static double halfWidth(Data d, String cond, List<Integer> seeds, int e, String q) throws Exception {
        JsonNode runs = d.workload(cond, seeds.get(0), e).path("queries").path(q).path("runsMs");
        double[] x = new double[runs.size()];
        for (int i = 0; i < x.length; i++) {
            x[i] = runs.get(i).asDouble();
        }
        Arrays.sort(x);
        int n = x.length;
        if (n < 3) {
            return Double.NaN;
        }
        int lo = Math.max(0, (int) Math.floor(n / 2.0 - 0.98 * Math.sqrt(n)));
        int hi = Math.min(n - 1, (int) Math.ceil(n / 2.0 + 0.98 * Math.sqrt(n)) - 1);
        double med = median(x);
        return med == 0 ? Double.NaN : (x[hi] - x[lo]) / 2 / med;
    }

    /**
     * Test de Wilcoxon signé unilatéral (H1 : médiane < 0) : loi exacte de W+ en l'absence d'ex æquo, approximation
     * normale avec correction de continuité et correction des ex æquo sinon. Les différences nulles sont écartées.
     */
    static double wilcoxonLess(double[] x) {
        double[] nz = Arrays.stream(x).filter(v -> v != 0).toArray();
        int n = nz.length;
        if (n == 0) {
            return 1;
        }
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) {
            idx[i] = i;
        }
        Arrays.sort(idx, (a, b) -> Double.compare(Math.abs(nz[a]), Math.abs(nz[b])));
        double[] rank = new double[n];
        boolean ties = false;
        double tieTerm = 0;
        for (int i = 0; i < n; ) {
            int j = i;
            while (j + 1 < n && Math.abs(nz[idx[j + 1]]) == Math.abs(nz[idx[i]])) {
                j++;
            }
            double r = (i + j + 2) / 2.0;
            for (int k = i; k <= j; k++) {
                rank[idx[k]] = r;
            }
            int t = j - i + 1;
            if (t > 1) {
                ties = true;
                tieTerm += t * t * t - t;
            }
            i = j + 1;
        }
        double wPlus = 0;
        for (int i = 0; i < n; i++) {
            if (nz[i] > 0) {
                wPlus += rank[i];
            }
        }
        if (!ties) {
            // P(W+ ≤ w) sous H0 : dénombrement des sous-ensembles de {1…n} de somme ≤ w.
            int max = n * (n + 1) / 2;
            double[] count = new double[max + 1];
            count[0] = 1;
            for (int k = 1; k <= n; k++) {
                for (int s = max; s >= k; s--) {
                    count[s] += count[s - k];
                }
            }
            double total = Math.pow(2, n);
            double cum = 0;
            for (int s = 0; s <= (int) Math.round(wPlus); s++) {
                cum += count[s];
            }
            return cum / total;
        }
        double mean = n * (n + 1) / 4.0;
        double var = n * (n + 1) * (2 * n + 1) / 24.0 - tieTerm / 48.0;
        double z = (wPlus - mean + 0.5) / Math.sqrt(var);
        return normalCdf(z);
    }

    static double normalCdf(double z) {
        // Abramowitz et Stegun 7.1.26 sur erf.
        double t = 1 / (1 + 0.3275911 * Math.abs(z) / Math.sqrt(2));
        double y = 1 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592) * t
                * Math.exp(-z * z / 2);
        return z >= 0 ? (1 + y) / 2 : (1 - y) / 2;
    }

    // ------------------------------------------------------------------ qualité

    private static Map<String, Object> qualityComparison(Path root, Data d, List<Integer> seeds, int e, long master)
            throws Exception {
        String presentation = E2Database.presentation(e);
        List<Inscription> rows;
        try (Connection c = E2Database.open().connection()) {
            rows = new ArrayList<>(new OuladFeatures(c).of(presentation));
        }
        Map<String, Inscription> byIri = new LinkedHashMap<>();
        for (Inscription i : rows) {
            byIri.put(mg.univfianar.these.cwmk.strategies.Vocabulary.inscription(i.module(), i.presentation(), i.student())
                    .getIRI().toString(), i);
        }
        List<String> keys = new ArrayList<>(byIri.keySet());
        int n = keys.size();
        boolean[] truth = new boolean[n];
        Map<String, List<Integer>> strata = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            Inscription in = byIri.get(keys.get(i));
            truth[i] = in.atRisk();
            strata.computeIfAbsent(in.module(), k -> new ArrayList<>()).add(i);
        }
        int s = seeds.size();
        boolean[][] a0 = new boolean[s][n];
        boolean[][] a2 = new boolean[s][n];
        double[] f0 = new double[s];
        double[] f2 = new double[s];
        Map<String, Integer> pos = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            pos.put(keys.get(i), i);
        }
        for (int gi = 0; gi < s; gi++) {
            for (JsonNode x : d.evaluation("C0", seeds.get(gi), e).path("I4b").path("answerSet")) {
                Integer p = pos.get(x.asText());
                if (p != null) {
                    a0[gi][p] = true;
                }
            }
            for (JsonNode x : d.evaluation("C2", seeds.get(gi), e).path("I4b").path("answerSet")) {
                Integer p = pos.get(x.asText());
                if (p != null) {
                    a2[gi][p] = true;
                }
            }
            int[] w = new int[n];
            Arrays.fill(w, 1);
            f0[gi] = f1(a0[gi], truth, w);
            f2[gi] = f1(a2[gi], truth, w);
        }
        double delta = 0;
        for (int gi = 0; gi < s; gi++) {
            delta += f2[gi] - f0[gi];
        }
        delta /= s;
        Random rnd = new Random(master);
        double[] boot = new double[DRAWS];
        int[] w = new int[n];
        for (int b = 0; b < DRAWS; b++) {
            Arrays.fill(w, 0);
            for (List<Integer> stratum : strata.values()) {
                for (int k = 0; k < stratum.size(); k++) {
                    w[stratum.get(rnd.nextInt(stratum.size()))]++;
                }
            }
            double sum = 0;
            for (int gi = 0; gi < s; gi++) {
                sum += f1(a2[gi], truth, w) - f1(a0[gi], truth, w);
            }
            boot[b] = sum / s;
        }
        double[] sorted = boot.clone();
        Arrays.sort(sorted);
        long nonPositive = Arrays.stream(boot).filter(x -> x <= 0).count();
        return RunMetadata.ordered("presentation", presentation, "f1C0", f0, "f1C2", f2, "delta", delta,
                "ciLow", quantile(sorted, 0.025), "ciHigh", quantile(sorted, 0.975),
                "pBootstrap", (double) nonPositive / DRAWS, "draws", DRAWS, "strata", strata.size());
    }

    private static double f1(boolean[] answer, boolean[] truth, int[] w) {
        long tp = 0;
        long fp = 0;
        long fn = 0;
        for (int i = 0; i < answer.length; i++) {
            if (w[i] == 0) {
                continue;
            }
            if (answer[i] && truth[i]) {
                tp += w[i];
            } else if (answer[i]) {
                fp += w[i];
            } else if (truth[i]) {
                fn += w[i];
            }
        }
        return tp == 0 ? 0 : 2.0 * tp / (2.0 * tp + fp + fn);
    }

    // ------------------------------------------------------------------ E2.5

    private static void ablations(Path root, Path results, String name, Data main, Data ab, List<Integer> seeds,
                                  Map<String, Workload.Query> queries) throws Exception {
        List<String> conds = List.of("C2", "C2a", "C2b", "C2c", "C2d", "C2e");
        Map<String, Object> table = new LinkedHashMap<>();
        StringBuilder csv = new StringBuilder("condition,confirmations,retraits,reobservations_dependantes,incoherences,"
                + "nouveaux_insatisfiables,rejets_a_tort,f1_e4_moyen,reponses_W_differentes_de_C0,rapport_temps_e4\n");
        for (String cond : conds) {
            Data src = cond.equals("C2") ? main : ab;
            long conf = 0;
            long ret = 0;
            long dep = 0;
            long incoh = 0;
            long unsat = 0;
            long wrongfulRows = 0;
            double f1 = 0;
            long answerDiffs = 0;
            for (int g : seeds) {
                for (JsonNode cyc : src.run(cond, g).path("cycles")) {
                    conf += cyc.path("report").path("confirmations").asLong();
                    ret += cyc.path("report").path("retirements").asLong();
                    dep += cyc.path("report").path("dependentObservations").asLong();
                    incoh += cyc.path("I1").path("consistent").asBoolean() ? 0 : 1;
                    unsat += cyc.path("I1").path("newlyUnsatisfiable").size();
                    wrongfulRows += cyc.path("evaluation").path("I2").path("wrongfulRejections").asLong(0);
                }
                f1 += src.evaluation(cond, g, 4).path("I4b").path("f1").asDouble() / seeds.size();
                for (int e = 2; e <= 4; e++) {
                    JsonNode w0 = main.workload("C0", g, e).path("queries");
                    JsonNode wx = src.workload(cond, g, e).path("queries");
                    for (String q : queries.keySet()) {
                        if (!w0.path(q).path("answerSha256").asText().equals(wx.path(q).path("answerSha256").asText())) {
                            answerDiffs++;
                        }
                    }
                }
            }
            double[] logs = new double[queries.size()];
            int i = 0;
            for (String q : queries.keySet()) {
                logs[i++] = Math.log(medianOverSeeds(src, cond, seeds, 4, q) / medianOverSeeds(main, "C0", seeds, 4, q));
            }
            double ratio = median(Arrays.stream(logs).map(Math::exp).toArray());
            table.put(cond, RunMetadata.ordered("confirmations", conf, "retirements", ret, "dependentObservations", dep,
                    "inconsistentCycles", incoh, "newlyUnsatisfiable", unsat, "wrongfulRejections", wrongfulRows,
                    "meanF1e4", f1, "answerDifferencesWithC0", answerDiffs, "medianTimeRatioE4", ratio));
            csv.append(String.join(",", cond, String.valueOf(conf), String.valueOf(ret), String.valueOf(dep),
                    String.valueOf(incoh), String.valueOf(unsat), String.valueOf(wrongfulRows),
                    String.format(Locale.ROOT, "%.4f", f1), String.valueOf(answerDiffs),
                    String.format(Locale.ROOT, "%.4f", ratio))).append('\n');
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.5/ablations", RunMetadata.ordered("note",
                "descriptif : ni test ni correction (docs/E2-criteres.md)", "seeds", seeds, "rawCommits", ab.commits())));
        out.put("comparedToC2", table);
        JSON.writeValue(results.resolve(name + "-ablations.json").toFile(), out);
        Files.writeString(results.resolve(name + "-ablations.csv"), csv, StandardCharsets.UTF_8);
        System.out.println("[E2.5] " + table);
    }

    // ------------------------------------------------------------------ I5, I6

    private static Map<String, Object> size(Data d, List<Integer> seeds) throws Exception {
        Map<String, Object> out = new LinkedHashMap<>();
        for (String cond : List.of("C0", "C1", "C2")) {
            JsonNode last = null;
            for (JsonNode cyc : d.run(cond, seeds.get(0)).path("cycles")) {
                last = cyc;
            }
            out.put(cond, last == null ? null : last.path("I5"));
        }
        return out;
    }

    private static Map<String, Object> cost(Data d, List<Integer> seeds, List<String> conds) throws Exception {
        Map<String, Object> out = new LinkedHashMap<>();
        for (String cond : conds) {
            double reinj = 0;
            long calls = 0;
            double reasoner = 0;
            for (int g : seeds) {
                for (JsonNode cyc : d.run(cond, g).path("cycles")) {
                    reinj += cyc.path("I6").path("reinjectionSeconds").asDouble();
                    calls += cyc.path("I6").path("reasonerCalls").asLong();
                    reasoner += cyc.path("I6").path("reasonerSeconds").asDouble();
                }
            }
            out.put(cond, RunMetadata.ordered("meanReinjectionSecondsPerRun", reinj / seeds.size(),
                    "meanReasonerCallsPerRun", (double) calls / seeds.size(), "meanReasonerSecondsPerRun", reasoner / seeds.size()));
        }
        return out;
    }

    // ------------------------------------------------------------------ aides

    static Map<String, Double> holm(Map<String, Double> p) {
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(p.entrySet());
        sorted.sort(Map.Entry.comparingByValue());
        Map<String, Double> out = new LinkedHashMap<>();
        double running = 0;
        int m = sorted.size();
        for (int i = 0; i < m; i++) {
            running = Math.max(running, Math.min(1, (m - i) * sorted.get(i).getValue()));
            out.put(sorted.get(i).getKey(), running);
        }
        Map<String, Double> ordered = new LinkedHashMap<>();
        p.keySet().forEach(k -> ordered.put(k, out.get(k)));
        return ordered;
    }

    private static long wrongful(JsonNode evaluation) {
        JsonNode w = evaluation.path("I2").path("wrongfulRejections");
        return w.isNull() || w.isMissingNode() ? evaluation.path("I2").path("refusedRows").asLong() : w.asLong();
    }

    static Set<String> tables(String sql) {
        Set<String> out = new HashSet<>();
        Matcher m = TABLE.matcher(sql);
        while (m.find()) {
            out.add(m.group(1).toLowerCase(Locale.ROOT));
        }
        return out;
    }

    static double median(double[] x) {
        double[] s = x.clone();
        Arrays.sort(s);
        return quantile(s, 0.5);
    }

    static double quantile(double[] sorted, double p) {
        if (sorted.length == 0) {
            return Double.NaN;
        }
        double h = (sorted.length - 1) * p;
        int lo = (int) Math.floor(h);
        int hi = Math.min(lo + 1, sorted.length - 1);
        return sorted[lo] + (h - lo) * (sorted[hi] - sorted[lo]);
    }

    private static String csvTime(Map<String, Object> time) {
        StringBuilder sb = new StringBuilder("cycle_evalue,requete,mediane_C0_ms,mediane_C1_ms,mediane_C2_ms,rapport_C2_C0\n");
        time.forEach((e, v) -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> qs = (Map<String, Object>) ((Map<String, Object>) v).get("queries");
            qs.forEach((q, m) -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> mm = (Map<String, Object>) m;
                sb.append(e.substring(1)).append(',').append(q).append(',')
                        .append(String.format(Locale.ROOT, "%.3f,%.3f,%.3f,%.4f", mm.get("medianC0Ms"), mm.get("medianC1Ms"),
                                mm.get("medianC2Ms"), mm.get("ratioC2C0"))).append('\n');
            });
        });
        return sb.toString();
    }

    /** Sorties brutes d'une expérience (E2.4 ou E2.5), lues une fois. */
    static final class Data {
        private final Path dir;
        private final Map<String, JsonNode> cache = new LinkedHashMap<>();

        Data(Path dir, List<Integer> seeds) {
            this.dir = dir;
        }

        JsonNode run(String cond, int g) throws Exception {
            return read("runs/" + cond + "-g" + g + ".json");
        }

        JsonNode workload(String cond, int g, int e) throws Exception {
            return read("W/" + cond + "-g" + g + "-e" + e + ".json");
        }

        JsonNode evaluation(String cond, int g, int e) throws Exception {
            for (JsonNode cyc : run(cond, g).path("cycles")) {
                if (cyc.path("cycle").asInt() == e - 1) {
                    return cyc.path("evaluation");
                }
            }
            throw new IllegalStateException(cond + " g" + g + " e" + e + " absent");
        }

        Set<String> commits() {
            Set<String> out = new java.util.TreeSet<>();
            cache.values().forEach(n -> out.add(n.path("metadata").path("gitCommit").asText()));
            return out;
        }

        private JsonNode read(String rel) throws Exception {
            JsonNode n = cache.get(rel);
            if (n == null) {
                Path p = dir.resolve(rel);
                if (!Files.exists(p)) {
                    throw new IllegalStateException("sortie manquante : " + p);
                }
                n = JSON.readTree(p.toFile());
                cache.put(rel, n);
            }
            return n;
        }
    }
}
