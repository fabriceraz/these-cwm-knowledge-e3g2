package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DataState;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.S2FunctionalDependencies;
import mg.univfianar.these.cwmk.strategies.S3Profiling;
import mg.univfianar.these.cwmk.strategies.S5NameSimilarity;
import mg.univfianar.these.cwmk.strategies.Strategy;
import mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules;
import mg.univfianar.these.cwmk.strategies.windowed.S4WindowedRefinement;
import mg.univfianar.these.cwmk.strategies.windowed.S6WindowedForest;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowedOuladView;
import mg.univfianar.these.cwmk.strategies.windowed.WindowedStrategy;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Phase 0 du protocole E3, point 3 (docs/E3-protocole.md) : essai à blanc, sans gouvernance. Scénario S0 (données
 * d'OULAD telles quelles), une graine, les 9 stratégies du catalogue (config/strategies-e3.json) à chaque cycle, les 16
 * cycles par fenêtres, politique θ0 et algorithme 1 d'E2 avec remplacement des prédictions (décision 5). Mesures, par
 * stratégie et par cycle : candidats, temps CPU et durée de l'apprentissage, lignes lues, coût de traitement des
 * candidats par la réinjection (appels au raisonneur et durée, attribués par candidat et par objet) ; par cycle :
 * capteur (une réalisation de O^e ∪ A^e_t, durée, séries π^e et ν), cohérence de O^act (double oracle, Q1), taille.
 * Hors ligne : test de Page–Hinkley sur les séries du capteur de S0 (décision 11). Aussi : durée de construction d'une
 * base H2 de scénario (base propre à E3, hors dépôt).
 *
 * <p>Résultats : {@code results/E3/E3-phase0.json} et {@code results/E3/E3-phase0-strategies.csv}. Ce sont des mesures de
 * dimensionnement (coûts a priori, durée d'un run), non des résultats d'E3 : aucun verdict n'en dépend.
 *
 * <p>Propriétés : {@code e3.phase0.seed} (0), {@code e3.phase0.cycles} (16).
 */
public final class E3Phase0DryRun {

    static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    static final double ZETA = 0.01;
    static final double LAMBDA = 0.08;

    private E3Phase0DryRun() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        int g = Integer.getInteger("e3.phase0.seed", 0);
        int cyclesRun = Integer.getInteger("e3.phase0.cycles", 16);
        Path results = Files.createDirectories(root.resolve("results/E3"));
        ThreadMXBean cpu = ManagementFactory.getThreadMXBean();

        // Base de S0 propre à E3, construite depuis data/oulad (durée de construction d'une base de scénario).
        String local = System.getenv("LOCALAPPDATA");
        Path dbDir = Path.of(local != null ? local : System.getProperty("java.io.tmpdir"), "cwmk-e3", "h2", "S0-g" + g);
        OuladDatabase.Loaded loaded = OuladDatabase.openFull(dbDir, root.resolve("data/oulad"));
        double buildSeconds = loaded.buildNanos() / 1e9;
        System.out.printf("[E3 phase 0] base S0 : %s (construction %.0f s)%n", dbDir, buildSeconds);

        JsonNode config = config(root);
        long master = config.path("graineMaitresse").asLong() + 1_000_000L * g;
        List<String> order = new ArrayList<>();
        config.path("ordre").forEach(n -> order.add(n.asText()));

        Map<String, Object> out = new LinkedHashMap<>();
        List<Map<String, Object>> cycles = new ArrayList<>();
        List<String> csv = new ArrayList<>();
        csv.add("cycle,presentation,fenetre,strategie,candidats,apprentissage_cpu_s,apprentissage_s,lignes,"
                + "reinjection_appels,reinjection_s");
        try (Connection c = loaded.connection()) {
            WindowFeatures data = new WindowFeatures(c);
            LearningMetamodel.Extended mm = LearningMetamodel.load();
            Set<OWLAxiom> expert = E2Oulad.expert(root);
            Repository repo = E2Oulad.repository(root, mm, expert);
            DualOracle oracle = new DualOracle();
            Theta theta = Theta.theta0();
            ReinjectionService service = new ReinjectionService(repo, oracle, theta,
                    ReinjectionService.Options.standardReplacingPredictions(), E2Oulad.SCHEMA_NS);
            describe(service, config, order);
            Set<OWLClass> expertUnsat = oracle.analyse(expert).unsatisfiable();
            E3Abox aboxes = new E3Abox(c, data);
            E3Sensor sensor = new E3Sensor();
            Map<String, PageHinkley> ph = new LinkedHashMap<>();
            Map<String, List<Double>> series = new LinkedHashMap<>();
            Map<String, List<Integer>> alarms = new LinkedHashMap<>();

            for (Cycle cy : WindowFeatures.cycles().subList(0, cyclesRun)) {
                long cycleStart = System.nanoTime();
                Map<String, Object> cyc = new LinkedHashMap<>();
                cyc.put("cycle", cy.t());
                cyc.put("presentation", cy.presentation());
                cyc.put("window", cy.window());
                List<String> presentations = WindowFeatures.PRESENTATIONS.subList(0,
                        WindowFeatures.PRESENTATIONS.indexOf(cy.presentation()) + 1);
                WindowedOuladView view = new WindowedOuladView(c, data, cy.presentation(), cy.window());

                // 1. Stratégies : candidats seulement (porte unique, règle 9).
                List<Candidate> candidates = new ArrayList<>();
                Map<String, Map<String, Object>> perStrategy = new LinkedHashMap<>();
                for (int k = 0; k < order.size(); k++) {
                    String id = order.get(k);
                    JsonNode params = config.path(id);
                    long seed = master + 1000L * cy.t() + k;
                    long w0 = System.nanoTime();
                    long c0 = cpu.getCurrentThreadCpuTime();
                    List<Candidate> produced;
                    long rows;
                    switch (params.path("classe").asText()) {
                        case "S1WindowedRules", "S4WindowedRefinement", "S6WindowedForest" -> {
                            WindowedStrategy s = switch (params.path("classe").asText()) {
                                case "S1WindowedRules" -> new S1WindowedRules(id);
                                case "S4WindowedRefinement" -> new S4WindowedRefinement(id);
                                default -> new S6WindowedForest(id);
                            };
                            produced = s.run(new WindowedStrategy.Context(cy, data, repo, expert, params, seed));
                            rows = s.rowsUsed();
                        }
                        default -> {
                            Strategy s = switch (params.path("classe").asText()) {
                                case "S2FunctionalDependencies" -> new S2FunctionalDependencies();
                                case "S3Profiling" -> new S3Profiling();
                                default -> new S5NameSimilarity();
                            };
                            produced = s.run(new Strategy.Context(cy.t(), presentations, null, view, repo, expert, params,
                                    seed));
                            rows = id.equals("s5") ? 0 : view.of(cy.presentation()).size();
                        }
                    }
                    double cpuSeconds = (cpu.getCurrentThreadCpuTime() - c0) / 1e9;
                    double wallSeconds = (System.nanoTime() - w0) / 1e9;
                    candidates.addAll(produced);
                    perStrategy.put(id, RunMetadata.ordered("candidates", produced.size(), "learningCpuSeconds", cpuSeconds,
                            "learningSeconds", wallSeconds, "rowsUsed", rows));
                }

                // 2. Réinjection (algorithme 1), (V2) sur les données de la fenêtre t.
                Set<OWLAxiom> abox = aboxes.of(cy);
                DataState state = new DataState() {
                    @Override
                    public Set<OWLAxiom> abox() {
                        return abox;
                    }

                    @Override
                    public double refusedRatio(KnowledgeObject k) {
                        return 0; // aucune structure SQL appliquée dans l'essai à blanc (limite consignée)
                    }
                };
                long calls0 = oracle.reasonerCalls();
                long r0 = System.nanoTime();
                ReinjectionService.CycleReport report = service.runCycle(cy.t(), candidates, state);
                double reinjectionSeconds = (System.nanoTime() - r0) / 1e9;
                Map<String, long[]> cost = service.cycleCost();
                for (String id : order) {
                    long[] v = cost.getOrDefault(id, new long[2]);
                    Map<String, Object> m = perStrategy.get(id);
                    m.put("reinjectionReasonerCalls", v[0]);
                    m.put("reinjectionSeconds", v[1] / 1e9);
                    csv.add(String.join(",", String.valueOf(cy.t()), cy.presentation(), String.valueOf(cy.window()), id,
                            String.valueOf(m.get("candidates")), fmt((Double) m.get("learningCpuSeconds")),
                            fmt((Double) m.get("learningSeconds")), String.valueOf(m.get("rowsUsed")), String.valueOf(v[0]),
                            fmt(v[1] / 1e9)));
                }
                cyc.put("strategies", perStrategy);
                cyc.put("reinjection", RunMetadata.ordered("seconds", reinjectionSeconds,
                        "reasonerCalls", oracle.reasonerCalls() - calls0, "aboxAxioms", abox.size(),
                        "confirmations", report.confirmations(), "retirements", report.retirements(),
                        "newObjects", report.newObjects(), "reobservations", report.reobservations(),
                        "dependentObservations", report.dependentObservations(), "redundant", report.redundant(),
                        "replacements", report.events().stream().filter(e -> e.startsWith("remplacée(")).count()));

                // 3. Capteur : une réalisation de O^e ∪ A^e_t.
                E3Sensor.Reading reading = sensor.read(expert, abox);
                cyc.put("sensor", reading.describe());
                Map<String, Double> values = new LinkedHashMap<>();
                reading.proportions().forEach((k, v) -> values.put("pi:" + k, v));
                reading.novelty().forEach((k, v) -> values.put("nu:" + k, v));
                List<String> fired = new ArrayList<>();
                for (Map.Entry<String, Double> e : values.entrySet()) {
                    series.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(e.getValue());
                    if (ph.computeIfAbsent(e.getKey(), k -> new PageHinkley(ZETA, LAMBDA)).update(e.getValue())) {
                        alarms.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(cy.t());
                        fired.add(e.getKey());
                    }
                }
                cyc.put("pageHinkleyAlarms", fired);

                // Q1 : cohérence de O^act et concepts devenus insatisfiables (double oracle).
                long q0 = System.nanoTime();
                Set<OWLAxiom> act = service.active();
                DualOracle.Analysis a = oracle.analyse(act);
                Set<String> newUnsat = a.unsatisfiable().stream().filter(x -> !expertUnsat.contains(x))
                        .map(x -> x.getIRI().toString()).collect(Collectors.toCollection(TreeSet::new));
                cyc.put("Q1", RunMetadata.ordered("consistent", a.consistent(), "newlyUnsatisfiable", newUnsat,
                        "disagreement", a.disagreement(), "seconds", (System.nanoTime() - q0) / 1e9));
                Map<String, Integer> byStatus = new TreeMap<>();
                for (KnowledgeObject k : service.objects().values()) {
                    byStatus.merge(k.status().literal(), 1, Integer::sum);
                }
                cyc.put("size", RunMetadata.ordered("activeAxioms", act.size(), "objectsByStatus", byStatus,
                        "decisions", repo.roots("ReinjectionDecision").size()));
                double cycleSeconds = (System.nanoTime() - cycleStart) / 1e9;
                cyc.put("cycleSeconds", cycleSeconds);
                cycles.add(cyc);
                System.out.printf("[E3 phase 0] cycle %d (%s, f%d) : %d candidats, réinjection %.0f s, capteur %.0f s, "
                                + "O^act %d axiomes, %s, cycle %.0f s%n", cy.t(), cy.presentation(), cy.window(),
                        candidates.size(), reinjectionSeconds, reading.seconds(), act.size(), byStatus, cycleSeconds);
            }
            Map<String, Object> pageHinkley = RunMetadata.ordered("zeta", ZETA, "lambda", LAMBDA, "series", series,
                    "alarms", alarms, "seriesWithAlarm", alarms.size(), "seriesTotal", series.size(),
                    "note", "S0 : aucune dérive injectée ; toute alarme est une alarme sans dérive injectée (décision 11)");
            out.put("metadata", RunMetadata.collect(root, "E3/phase-0/essai-a-blanc", RunMetadata.ordered(
                    "scenario", "S0", "seed", g, "masterSeed", master, "cycles", cyclesRun, "theta", theta.toString(),
                    "options", "standardReplacingPredictions", "strategies", order,
                    "config", "config/strategies-e3.json", "database", dbDir.toString(),
                    "note", "mesures de dimensionnement (coûts a priori, durée d'un run) ; aucun verdict d'E3 n'en dépend")));
            out.put("databaseBuildSeconds", buildSeconds);
            out.put("sensorRealizations", sensor.realizations());
            out.put("cycles", cycles);
            out.put("pageHinkleyS0", pageHinkley);
            out.put("disagreements", oracle.disagreements());
        }
        JSON.writeValue(results.resolve("E3-phase0.json").toFile(), out);
        Files.write(results.resolve("E3-phase0-strategies.csv"), csv, StandardCharsets.UTF_8);
    }

    static JsonNode config(Path root) throws Exception {
        ObjectMapper m = new ObjectMapper();
        m.enable(JsonParser.Feature.ALLOW_COMMENTS);
        return m.readTree(Files.readString(root.resolve("config/strategies-e3.json")));
    }

    /** Description des stratégies du catalogue dans le référentiel (Learning::MLModel, code 5.1), comme en E2. */
    static Map<String, EObject> describe(ReinjectionService service, JsonNode config, List<String> order) {
        CwmObjects f = service.repository().objects();
        Map<String, EObject> models = new LinkedHashMap<>();
        for (String s : order) {
            JsonNode d = config.path(s).path("description");
            EObject m = f.create("Learning::" + d.path("metaclasse").asText(), s);
            CwmObjects.setEnum(m, "reasoningType", d.path("reasoningType").asText());
            EEnum family = (EEnum) m.eClass().getEStructuralFeature("produces").getEType();
            d.path("produces").forEach(p -> CwmObjects.add(m, "produces", family.getEEnumLiteral(p.asText()).getInstance()));
            CwmObjects.setEnum(m, "entryLevel", d.path("entryLevel").asText());
            CwmObjects.set(m, "qualityMeasure", d.path("qualityMeasure").asText());
            switch (m.eClass().getName()) {
                case "SemanticDataMining" -> CwmObjects.setEnum(m, "dataRepresentation", d.path("dataRepresentation").asText());
                case "LearningEnhancedOntology" -> {
                    CwmObjects.setEnum(m, "ontologyType", d.path("ontologyType").asText());
                    CwmObjects.set(m, "conceptualMapping", d.path("conceptualMapping").asBoolean());
                    CwmObjects.set(m, "target", service.repository().expertOntology());
                }
                default -> {
                    CwmObjects.set(m, "modelArchitecture", d.path("modelArchitecture").asText());
                    CwmObjects.setEnum(m, "reasoningMechanism", d.path("reasoningMechanism").asText());
                    CwmObjects.set(m, "dynamicKnowledgeBase", d.path("dynamicKnowledgeBase").asBoolean());
                }
            }
            CwmObjects.set(m, "ontology", service.repository().expertOntology());
            service.describeStrategy(s, m);
            models.put(s, m);
        }
        return models;
    }

    private static String fmt(double x) {
        return String.format(java.util.Locale.ROOT, "%.4f", x);
    }
}
