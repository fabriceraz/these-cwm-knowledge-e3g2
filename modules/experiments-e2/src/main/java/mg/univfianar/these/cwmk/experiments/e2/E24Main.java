package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DataState;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import mg.univfianar.these.cwmk.strategies.S1AssociationRules;
import mg.univfianar.these.cwmk.strategies.S2FunctionalDependencies;
import mg.univfianar.these.cwmk.strategies.S3Profiling;
import mg.univfianar.these.cwmk.strategies.S4RestrictedRefinement;
import mg.univfianar.these.cwmk.strategies.S5NameSimilarity;
import mg.univfianar.these.cwmk.strategies.S6RiskForest;
import mg.univfianar.these.cwmk.strategies.Strategy;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.workload.E2Database;
import mg.univfianar.these.cwmk.workload.Workload;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Expériences E2.4 (conditions C0, C1, C2) et E2.5 (ablations C2a à C2e), docs/E2-protocole.md et
 * docs/E2-criteres.md (critères figés avant exécution). Deux phases, reprenables :
 * <ol>
 *   <li><b>simulation</b> — pour chaque graine et chaque condition, les quatre cycles : stratégies (candidats),
 *       réinjection selon la condition (algorithme 1 et ses variantes), puis les indicateurs I1, I2, I4b, I5, I6 ; à
 *       chaque cycle évalué e = t + 1, l'état SQL de la condition (structures issues de la réinjection) est enregistré
 *       pour la seconde phase. Sortie : {@code runs/<condition>-g<graine>.json} ;</li>
 *   <li><b>charge</b> — pour chaque cycle évalué, graine et condition (ordre des conditions tourné d'une graine à
 *       l'autre), l'état est appliqué à la base d'E2, ANALYZE, puis W (indicateurs I3 et I4a), et la base est
 *       restaurée. Sortie : {@code W/<condition>-g<graine>-e<e>.json}.</li>
 * </ol>
 * Les verdicts sont calculés par {@link E24Analysis}. Un fichier déjà écrit sur le même commit n'est pas recalculé ;
 * un fichier d'un autre commit fait échouer le lancement (campagne sur un seul commit).
 *
 * <p>Propriétés : {@code e2.e24.experiment} (E2.4 ou E2.5), {@code e2.e24.conditions}, {@code e2.e24.seeds}
 * (« 0-9 »), {@code e2.e24.phase} (simulation, charge, tout), {@code e2.e24.warmup} (1), {@code e2.e24.runs} (10),
 * {@code e2.e24.allTimed} (faux : seuls les états de K-temps reçoivent 1 + 10 exécutions, les autres une seule, D2-21).
 */
public final class E24Main {

    /** Conditions d'E2.4 et ablations d'E2.5 (docs/E2-criteres.md). */
    enum Condition { C0, C1, C2, C2a, C2b, C2c, C2d, C2e }

    static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private static final OWLClass TO_FOLLOW = Vocabulary.cls("EtudiantASuivre");

    private E24Main() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        String experiment = System.getProperty("e2.e24.experiment", "E2.4");
        List<Condition> conditions = Arrays.stream(System.getProperty("e2.e24.conditions",
                experiment.equals("E2.5") ? "C2a,C2b,C2c,C2d,C2e" : "C0,C1,C2").split(","))
                .map(String::strip).map(Condition::valueOf).toList();
        List<Integer> seeds = seeds(System.getProperty("e2.e24.seeds", "0-9"));
        String phase = System.getProperty("e2.e24.phase", "tout");
        int warmup = Integer.getInteger("e2.e24.warmup", 1);
        int runs = Integer.getInteger("e2.e24.runs", 10);
        boolean singleRun = !Boolean.getBoolean("e2.e24.allTimed");
        Path out = Files.createDirectories(root.resolve("results/E2/" + experiment));
        String commit = String.valueOf(RunMetadata.collect(root, experiment, Map.of()).get("gitCommit"));

        try (Connection c = E2Database.open().connection()) {
            List<String> recovered = E24Structures.recover(c);
            if (!recovered.isEmpty()) {
                System.out.println("[" + experiment + "] base restaurée après interruption : " + recovered);
            }
            OuladFeatures features = new OuladFeatures(c);
            if (phase.equals("simulation") || phase.equals("tout")) {
                Simulation sim = new Simulation(root, c, features);
                for (int g : seeds) {
                    for (Condition cond : conditions) {
                        Path file = out.resolve("runs/" + cond + "-g" + g + ".json");
                        if (reusable(file, commit)) {
                            continue;
                        }
                        Files.createDirectories(file.getParent());
                        Map<String, Object> result = sim.run(experiment, cond, g);
                        JSON.writeValue(file.toFile(), result);
                    }
                }
            }
            if (phase.equals("charge") || phase.equals("tout")) {
                List<Workload.Query> w = Workload.load();
                for (int e = 2; e <= E2Database.CYCLES.size(); e++) {
                    for (int gi = 0; gi < seeds.size(); gi++) {
                        int g = seeds.get(gi);
                        for (int ci = 0; ci < conditions.size(); ci++) {
                            Condition cond = conditions.get((ci + gi) % conditions.size());
                            Path file = out.resolve("W/" + cond + "-g" + g + "-e" + e + ".json");
                            if (reusable(file, commit)) {
                                continue;
                            }
                            Files.createDirectories(file.getParent());
                            JsonNode run = JSON.readTree(out.resolve("runs/" + cond + "-g" + g + ".json").toFile());
                            // Plan de mesure (D2-21, décision de l'auteur du 29/10/2026) : 1 + 10 exécutions pour les
                            // états qui portent K-temps (C0 et C2, cycles évalués 3 et 4) ; une exécution ailleurs
                            // (empreintes pour I4a, durées indicatives).
                            boolean timed = !singleRun || experiment.equals("E2.4")
                                    && (cond == Condition.C0 || cond == Condition.C2) && e >= 3;
                            JSON.writeValue(file.toFile(), workload(root, experiment, c, w, run, cond.name(), g, e,
                                    timed ? warmup : 0, timed ? runs : 1));
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ simulation

    /**
     * Variante simulée.
     *
     * @param reinjection faux pour C0 (aucun candidat enregistré, O^act = O^e)
     * @param s6Target    classe cible de s6 si elle diffère de la configuration (C2e), sinon null
     * @param strategies  identifiants des stratégies exécutées (s1..s6 par défaut)
     * @param cycles      nombre de cycles joués (4 par défaut)
     * @param evaluate    indicateurs du cycle évalué (I2, I4b, état SQL de la phase « charge »)
     */
    record Spec(String label, boolean reinjection, Theta theta, ReinjectionService.Options options, String s6Target,
                List<String> strategies, int cycles, boolean evaluate) {

        static Spec of(Condition cond) {
            Theta theta = switch (cond) {
                case C1 -> Theta.theta0().withRho(Set.of(Theta.ALL));
                case C2a -> Theta.theta0().withR(1);
                default -> Theta.theta0();
            };
            ReinjectionService.Options options = switch (cond) {
                case C1 -> ReinjectionService.Options.unfilteredBatch();
                case C2b -> new ReinjectionService.Options(true, false, true);
                case C2c -> new ReinjectionService.Options(true, true, false);
                case C2d -> new ReinjectionService.Options(false, true, true);
                default -> ReinjectionService.Options.standard();
            };
            return new Spec(cond.name(), cond != Condition.C0, theta, options,
                    cond == Condition.C2e ? "EtudiantASuivre" : null, E2Oulad.STRATEGIES, E2Database.CYCLES.size(), true);
        }
    }

    /** Regard sur le service à la fin de la réinjection d'un cycle (lecture seule : porte unique, règle 9). */
    interface Observer {
        void cycle(int t, ReinjectionService service, ReinjectionService.CycleReport report, List<Candidate> candidates)
                throws Exception;
    }

    /** Simulation des cycles d'une condition, avec les caches partagés entre conditions (ABox, réponses I4b). */
    static final class Simulation {
        private final Path root;
        private final Connection c;
        private final OuladFeatures features;
        private final JsonNode config;
        private final LearningMetamodel.Extended mm;
        private final Set<OWLAxiom> expert;
        private final Map<String, Boolean> expertWithData = new HashMap<>();
        private final Map<String, Set<String>> answers = new HashMap<>();
        private final DualOracle sharedOracle = new DualOracle();

        Simulation(Path root, Connection c, OuladFeatures features) throws Exception {
            this.root = root;
            this.c = c;
            this.features = features;
            this.config = E2Oulad.config(root);
            this.mm = LearningMetamodel.load();
            this.expert = E2Oulad.expert(root);
        }

        Map<String, Object> run(String experiment, Condition cond, int g) throws Exception {
            return run(experiment, Spec.of(cond), g, null);
        }

        /**
         * Simulation d'une variante : condition d'E2.4 ou d'E2.5, point de la grille θ d'E2.8, déroulé d'E2.6.
         * {@code observer}, s'il est donné, voit le service à la fin de la réinjection de chaque cycle (E2.6, E2.7).
         */
        Map<String, Object> run(String experiment, Spec spec, int g, Observer observer) throws Exception {
            long master = config.path("graineMaitresse").asLong() + 1_000_000L * g;
            Repository repo = E2Oulad.repository(root, mm, expert);
            DualOracle oracle = new DualOracle();
            Theta theta = spec.theta();
            ReinjectionService.Options options = spec.options();
            ReinjectionService service = new ReinjectionService(repo, oracle, theta, options, E2Oulad.SCHEMA_NS);
            E2Oulad.describe(service, config);
            List<Strategy> all = List.of(new S1AssociationRules(), new S2FunctionalDependencies(), new S3Profiling(),
                    new S4RestrictedRefinement(), new S5NameSimilarity(), new S6RiskForest());
            // E3.1, G-obs (section 6.2.6) : compteurs observants avec la configuration complète, qui doivent redonner
            // les décisions d'E2. Désactivés par défaut (propriété système cwmk.observingCycles).
            if (Boolean.getBoolean("cwmk.observingCycles")) {
                Map<String, Set<mg.univfianar.these.cwmk.reinjection.Family>> families = new LinkedHashMap<>();
                for (Strategy s : all) {
                    Set<mg.univfianar.these.cwmk.reinjection.Family> f = new HashSet<>();
                    config.path(s.id()).path("description").path("produces").forEach(n -> {
                        for (mg.univfianar.these.cwmk.reinjection.Family x : mg.univfianar.these.cwmk.reinjection.Family.values()) {
                            if (x.literal().equals(n.asText())) {
                                f.add(x);
                            }
                        }
                    });
                    families.put(s.id(), f);
                }
                service.enableObservingCycles(families);
            }
            Set<OWLClass> expertUnsat = oracle.analyse(expert).unsatisfiable();

            List<Map<String, Object>> cycles = new ArrayList<>();
            for (int t = 1; t <= spec.cycles(); t++) {
                List<String> presentations = E2Database.CYCLES.subList(0, t);
                String presentation = presentations.get(t - 1);
                String next = t < E2Database.CYCLES.size() ? E2Database.presentation(t + 1) : null;
                Map<String, Object> cyc = new LinkedHashMap<>();
                cyc.put("cycle", t);
                cyc.put("presentation", presentation);

                // Stratégies : candidats seulement (porte unique, règle 9).
                List<Candidate> candidates = new ArrayList<>();
                Map<String, Object> strategyMs = new LinkedHashMap<>();
                Map<String, Integer> strategyCandidates = new LinkedHashMap<>();
                for (int k = 0; k < all.size(); k++) {
                    Strategy s = all.get(k);
                    if (!spec.strategies().contains(s.id())) {
                        continue;
                    }
                    JsonNode params = config.path(s.id());
                    if (spec.s6Target() != null && s.id().equals("s6")) {
                        params = ((ObjectNode) params.deepCopy()).put("classeCible", spec.s6Target());
                    }
                    // Graine de la stratégie : rang k dans s1..s6, même si la variante n'en exécute qu'une partie.
                    long seed = master + 1000L * t + k;
                    long t0 = System.nanoTime();
                    List<Candidate> outS = s.run(new Strategy.Context(t, presentations, next, features, repo, expert, params, seed));
                    strategyMs.put(s.id(), (System.nanoTime() - t0) / 1e6);
                    strategyCandidates.put(s.id(), outS.size());
                    candidates.addAll(outS);
                }
                cyc.put("candidates", strategyCandidates);
                cyc.put("strategyMs", strategyMs);

                // Réinjection (algorithme 1 ou variante de la condition).
                long calls0 = oracle.reasonerCalls();
                double rs0 = oracle.reasonerSeconds();
                double js0 = oracle.justificationSeconds();
                Map<String, Double> ts0 = service.testSeconds();
                double reinjectionSeconds = 0;
                if (spec.reinjection()) {
                    E24Structures.State before = E24Structures.collect(repo);
                    Set<OWLAxiom> abox = E2Abox.of(c, features, presentation, E2Abox.Cut.FULL);
                    List<String> window = E2Database.CYCLES.subList(Math.max(0, t - theta.w()), t);
                    DataState data = new DataState() {
                        @Override
                        public Set<OWLAxiom> abox() {
                            return abox;
                        }

                        @Override
                        public double refusedRatio(KnowledgeObject k) {
                            try {
                                long[] r = E24Structures.refusedOf(c, before.structures(), k.id(), window, presentations);
                                return r[1] == 0 ? 0 : (double) r[0] / r[1];
                            } catch (java.sql.SQLException e) {
                                throw new IllegalStateException(e);
                            }
                        }
                    };
                    long t0 = System.nanoTime();
                    ReinjectionService.CycleReport report = service.runCycle(t, candidates, data,
                            new HashSet<>(spec.strategies()));
                    reinjectionSeconds = (System.nanoTime() - t0) / 1e9;
                    cyc.put("report", RunMetadata.ordered("confirmations", report.confirmations(), "retirements",
                            report.retirements(), "newObjects", report.newObjects(), "reobservations", report.reobservations(),
                            "dependentObservations", report.dependentObservations(), "redundant", report.redundant(),
                            "unrecordedChanges", report.unrecordedChanges().size(), "events", report.events(),
                            "outcomes", report.outcomes().stream().map(o -> RunMetadata.ordered("candidate", o.candidate(),
                                    "kind", o.kind(), "object", o.object(), "status", o.status() == null ? null : o.status().literal(),
                                    "reason", o.reason() == null ? null : o.reason().literal())).toList()));
                    if (observer != null) {
                        observer.cycle(t, service, report, candidates);
                    }
                }

                // I1 : cohérence de O^act et concepts devenus insatisfiables (double oracle).
                Set<OWLAxiom> act = spec.reinjection() ? service.active() : expert;
                DualOracle.Analysis a = oracle.analyse(act);
                Set<String> newUnsat = a.unsatisfiable().stream().filter(x -> !expertUnsat.contains(x))
                        .map(x -> x.getIRI().toString()).collect(Collectors.toCollection(TreeSet::new));
                cyc.put("I1", RunMetadata.ordered("consistent", a.consistent(), "newlyUnsatisfiable", newUnsat,
                        "disagreement", a.disagreement()));

                // I5 : taille du référentiel.
                Map<String, Integer> byStatus = new TreeMap<>();
                for (KnowledgeObject k : service.objects().values()) {
                    byStatus.merge(k.status().literal(), 1, Integer::sum);
                }
                Map<String, Integer> actions = new TreeMap<>();
                for (EObject x : repo.roots("ReinjectionAction")) {
                    actions.merge(CwmObjects.get(x, "kind") + "/" + CwmObjects.get(x, "mode"), 1, Integer::sum);
                }
                E24Structures.State state = E24Structures.collect(repo);
                cyc.put("I5", RunMetadata.ordered("activeAxioms", act.size(), "objectsByStatus", byStatus,
                        "sqlStructures", state.structures().size(), "withoutSqlEffect", state.withoutSqlEffect(),
                        "notEvaluable", state.notEvaluable(), "actions", actions,
                        "decisions", repo.roots("ReinjectionDecision").size()));

                // I6 : coût du cycle.
                Map<String, Double> ts = service.testSeconds();
                Map<String, Object> tests = new LinkedHashMap<>();
                ts.forEach((k, v) -> tests.put(k, v - ts0.getOrDefault(k, 0.0)));
                cyc.put("I6", RunMetadata.ordered("reinjectionSeconds", reinjectionSeconds,
                        "reasonerCalls", oracle.reasonerCalls() - calls0, "reasonerSeconds", oracle.reasonerSeconds() - rs0,
                        "justificationSeconds", oracle.justificationSeconds() - js0, "testSeconds", tests,
                        "strategySeconds", strategyMs.values().stream().mapToDouble(x -> (Double) x).sum() / 1000));

                if (next != null && spec.evaluate()) {
                    // Actions opérationnelles appliquées (statistiques confirmées) : I4a distingue les requêtes qu'elles touchent.
                    List<String> statistics = service.objects().values().stream()
                            .filter(k -> k.status() == mg.univfianar.these.cwmk.reinjection.Status.CONFIRMED && k.isStatistical())
                            .map(k -> k.statistic().quantity()).sorted().toList();
                    Map<String, Object> ev = evaluate(state, act, presentations, next);
                    ev.put("appliedStatistics", statistics);
                    cyc.put("evaluation", ev);
                }
                cycles.add(cyc);
                System.out.printf("[%s] %s g%d cycle %d : %d candidats, O^act %d axiomes, %s, %d structure(s) SQL, %.0f s%n",
                        experiment, spec.label(), g, t, candidates.size(), act.size(), byStatus, state.structures().size(),
                        reinjectionSeconds);
            }
            Map<String, Object> configuration = RunMetadata.ordered(
                    "condition", spec.label(), "seed", g, "masterSeed", master, "theta", theta.toString(),
                    "options", options.toString(), "config", E2Oulad.describeConfig(config), "cycles", E2Database.CYCLES,
                    "e2ToolVersions", E2Files.e2Versions());
            if (!spec.strategies().equals(E2Oulad.STRATEGIES) || spec.cycles() != E2Database.CYCLES.size()) {
                configuration.put("strategies", spec.strategies());
                configuration.put("cyclesRun", spec.cycles());
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("metadata", RunMetadata.collect(root, experiment + "/" + spec.label() + "/g" + g, configuration));
            result.put("cycles", cycles);
            result.put("disagreements", oracle.disagreements());
            return result;
        }

        /** Indicateurs du cycle évalué e = t + 1 : I2, I4b, et l'état SQL de la condition pour la phase « charge ». */
        private Map<String, Object> evaluate(E24Structures.State state, Set<OWLAxiom> act, List<String> presentations,
                                             String e) throws Exception {
            List<String> loaded = new ArrayList<>(presentations);
            loaded.add(e);
            Map<String, Long> refused = E24Structures.refused(c, state.structures(), e, loaded);
            long refusedRows = refused.values().stream().mapToLong(Long::longValue).sum();
            // Les assertions induites des lignes refusées sont cohérentes avec O^e si A_{D_e} ∪ O^e l'est (sous-ensemble).
            Boolean coherent = expertWithData.get(e);
            if (coherent == null) {
                Set<OWLAxiom> all = new HashSet<>(expert);
                all.addAll(E2Abox.of(c, features, e, E2Abox.Cut.FULL));
                coherent = sharedOracle.consistentOnly(all).value();
                expertWithData.put(e, coherent);
            }
            Map<String, Object> i2 = RunMetadata.ordered("refusedByTable", refused, "refusedRows", refusedRows,
                    "dataConsistentWithExpert", coherent, "wrongfulRejections", coherent ? refusedRows : null);

            // I4b : O^act ∪ A_{D_e, mi-présentation} ⊨ EtudiantASuivre(i), HermiT.
            Map<String, Inscription> inscriptions = E2Abox.inscriptions(features, e);
            Set<OWLAxiom> base = new HashSet<>(act);
            base.addAll(E2Abox.of(c, features, e, E2Abox.Cut.MID));
            String key = e + "/" + Integer.toHexString(Set.copyOf(act).hashCode()) + "/" + act.size();
            Set<String> answer = answers.get(key);
            long t0 = System.nanoTime();
            if (answer == null) {
                answer = toFollow(base, inscriptions.keySet());
                answers.put(key, answer);
            }
            double seconds = (System.nanoTime() - t0) / 1e9;
            long tp = answer.stream().filter(i -> inscriptions.get(i).atRisk()).count();
            long positives = inscriptions.values().stream().filter(Inscription::atRisk).count();
            double precision = answer.isEmpty() ? 0 : (double) tp / answer.size();
            double recall = positives == 0 ? 0 : (double) tp / positives;
            Map<String, Object> i4b = RunMetadata.ordered("answer", answer.size(), "truePositives", tp, "positives", positives,
                    "inscriptions", inscriptions.size(), "precision", precision, "recall", recall,
                    "f1", precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall), "seconds", seconds,
                    "reasoner", "HermiT", "answerSet", new TreeSet<>(answer));
            return RunMetadata.ordered("presentation", e, "I2", i2, "I4b", i4b, "sqlState", state.describe());
        }
    }

    /** Inscriptions de la présentation évaluée que {@code axioms} classe dans EtudiantASuivre (HermiT). */
    static Set<String> toFollow(Set<OWLAxiom> axioms, Set<String> inscriptions) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(axioms, IRI.create("urn:e24:i4b"));
        OWLReasoner r = new ReasonerFactory().createReasoner(o);
        try {
            Set<String> out = new TreeSet<>();
            r.getInstances(TO_FOLLOW, false).entities().map(i -> i.getIRI().toString()).filter(inscriptions::contains)
                    .forEach(out::add);
            return out;
        } finally {
            r.dispose();
        }
    }

    // ------------------------------------------------------------------ charge W

    static Map<String, Object> workload(Path root, String experiment, Connection c, List<Workload.Query> w, JsonNode run,
                                        String cond, int g, int e, int warmup, int runs) throws Exception {
        JsonNode evaluation = null;
        for (JsonNode cyc : run.path("cycles")) {
            if (cyc.path("cycle").asInt() == e - 1) {
                evaluation = cyc.path("evaluation");
            }
        }
        if (evaluation == null || evaluation.isMissingNode()) {
            throw new IllegalStateException(cond + " g" + g + " : pas d'état pour e = " + e);
        }
        List<E24Structures.Structure> structures = new ArrayList<>();
        for (JsonNode s : evaluation.path("sqlState").path("structures")) {
            structures.add(new E24Structures.Structure(s.path("object").asText(), s.path("kind").asText(),
                    s.path("name").asText(), s.path("table").asText(), s.path("refusal").isNull() ? null : s.path("refusal").asText(),
                    strings(s.path("indexColumns")), strings(s.path("otherColumns"))));
        }
        String presentation = E2Database.presentation(e);
        List<String> loaded = E2Database.CYCLES.subList(0, e);
        List<String> undo = E24Structures.apply(c, structures, presentation, loaded);
        Map<String, Object> queries = new LinkedHashMap<>();
        long t0 = System.nanoTime();
        try {
            try (Statement st = c.createStatement()) {
                st.execute("ANALYZE");
            }
            for (Workload.Query q : w) {
                Workload.Measure m = Workload.measure(c, q, presentation, Workload.DEFAULTS, warmup, runs);
                queries.put(q.id(), RunMetadata.ordered("family", q.family(), "medianMs", m.medianMs(), "q1Ms", m.q1Ms(),
                        "q3Ms", m.q3Ms(), "runsMs", m.runsMs(), "rows", m.rows(), "answerSha256", m.answerSha256()));
            }
        } finally {
            E24Structures.restore(c, undo);
        }
        double seconds = (System.nanoTime() - t0) / 1e9;
        System.out.printf("[%s] W %s g%d e%d : %d structure(s) appliquée(s), %.0f s%n", experiment, cond, g, e,
                structures.size(), seconds);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, experiment + "/W/" + cond + "/g" + g + "/e" + e, RunMetadata.ordered(
                "condition", cond, "seed", g, "evaluatedCycle", e, "presentation", presentation, "warmup", warmup,
                "runs", runs, "optimizeReuseResults", false, "analyze", "ANALYZE après application de l'état")));
        out.put("applied", undo);
        out.put("seconds", seconds);
        out.put("queries", queries);
        return out;
    }

    // ------------------------------------------------------------------ aides

    static boolean reusable(Path file, String commit) throws Exception {
        if (!Files.exists(file)) {
            return false;
        }
        String was = JSON.readTree(file.toFile()).path("metadata").path("gitCommit").asText();
        if (!was.equals(commit)) {
            throw new IllegalStateException(file + " vient du commit " + was + " (campagne sur un seul commit : " + commit + ")");
        }
        return true;
    }

    static List<Integer> seeds(String spec) {
        List<Integer> out = new ArrayList<>();
        for (String part : spec.split(",")) {
            if (part.contains("-")) {
                String[] b = part.split("-");
                for (int i = Integer.parseInt(b[0].strip()); i <= Integer.parseInt(b[1].strip()); i++) {
                    out.add(i);
                }
            } else {
                out.add(Integer.parseInt(part.strip()));
            }
        }
        return out;
    }

    private static List<String> strings(JsonNode n) {
        List<String> out = new ArrayList<>();
        n.forEach(x -> out.add(x.asText()));
        return out;
    }
}
