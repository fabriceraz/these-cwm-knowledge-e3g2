package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DataState;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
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
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;

import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Expérience E2.3 — stratégies s1 à s6 (section 5.5, tableau 5.7) et charge W (spec/charge-W.md), avant le gel des
 * critères. Par stratégie et par cycle : candidats par famille, coût (temps, mémoire allouée), connaissance de fond et
 * contraintes de chargement ; vérifications : règle d'indépendance (sections 5.5.3, 5.6.3), séparation des prédictions
 * (section 5.3.2), porte unique en exécution (P-porte, contrôle dynamique) ; essai à blanc de W (une exécution par
 * requête, réponses et durées indicatives, non des mesures d'E2.4).
 *
 * Sorties : results/E2/E2.3-strategies.json, results/E2/E2.3-strategies.csv, results/E2/E2.3-charge-W.json.
 */
public final class E23Strategies {

    private E23Strategies() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E2"));
        JsonNode config = E2Oulad.config(root);
        long master = config.path("graineMaitresse").asLong();
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        Set<OWLAxiom> expert = E2Oulad.expert(root);
        Repository repo = E2Oulad.repository(root, mm, expert);
        DualOracle oracle = new DualOracle();
        ReinjectionService service = new ReinjectionService(repo, oracle, Theta.theta0(), ReinjectionService.Options.standard(),
                E2Oulad.SCHEMA_NS);
        E2Oulad.describe(service, config);

        List<Strategy> strategies = List.of(new S1AssociationRules(), new S2FunctionalDependencies(), new S3Profiling(),
                new S4RestrictedRefinement(), new S5NameSimilarity(), new S6RiskForest());
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long[] notifications = new long[1];
        EContentAdapter watcher = new EContentAdapter() {
            @Override
            public void notifyChanged(Notification n) {
                super.notifyChanged(n);
                if (!n.isTouch()) {
                    notifications[0]++;
                }
            }
        };

        List<Map<String, Object>> runs = new ArrayList<>();
        List<List<Candidate>> perCycle = new ArrayList<>();
        StringBuilder csv = new StringBuilder("strategie,cycle,candidats,logical,structural,statistical,correspondence,"
                + "assertions,ms,octets_alloues,contraintes_de_chargement\n");
        OuladDatabase.Loaded db = E2Database.open();
        Map<String, Object> database = RunMetadata.ordered("directory", E2Database.directory().toString(),
                "builtNowSeconds", db.buildNanos() / 1e9, "rows", OuladDatabase.rowCounts(db.connection()));
        Map<String, Object> workload;
        try (Connection c = db.connection()) {
            OuladFeatures features = new OuladFeatures(c);
            for (int t = 1; t <= E2Database.CYCLES.size(); t++) {
                List<String> presentations = E2Database.CYCLES.subList(0, t);
                String next = t < E2Database.CYCLES.size() ? E2Database.presentation(t + 1) : null;
                features.of(presentations.get(t - 1));
                if (next != null) {
                    features.of(next);
                }
                List<Candidate> cycle = new ArrayList<>();
                for (int k = 0; k < strategies.size(); k++) {
                    Strategy s = strategies.get(k);
                    long seed = master + 1000L * t + k;
                    Strategy.Context ctx = new Strategy.Context(t, presentations, next, features, repo, expert,
                            config.path(s.id()), seed);
                    repo.resource().eAdapters().add(watcher);
                    long bytes0 = threads.getCurrentThreadAllocatedBytes();
                    long t0 = System.nanoTime();
                    List<Candidate> out = s.run(ctx);
                    double ms = (System.nanoTime() - t0) / 1e6;
                    long bytes = threads.getCurrentThreadAllocatedBytes() - bytes0;
                    repo.resource().eAdapters().remove(watcher);
                    cycle.addAll(out);
                    Map<String, Integer> families = new LinkedHashMap<>();
                    for (String fam : List.of("logical", "structural", "statistical", "correspondence")) {
                        families.put(fam, 0);
                    }
                    int assertions = 0;
                    int withLoad = 0;
                    List<String> examples = new ArrayList<>();
                    for (Candidate c0 : out) {
                        families.merge(c0.family().literal(), 1, Integer::sum);
                        assertions += (int) c0.content().stream().filter(a -> a instanceof OWLClassAssertionAxiom).count();
                        withLoad += c0.loadConstraints().isEmpty() ? 0 : 1;
                        if (examples.size() < 5) {
                            examples.add(c0.id() + " q=" + c0.quality() + " : " + describe(c0));
                        }
                    }
                    Map<String, Object> run = RunMetadata.ordered("strategy", s.id(), "cycle", t, "presentation",
                            presentations.get(t - 1), "seed", seed, "candidates", out.size(), "byFamily", families,
                            "assertions", assertions, "withLoadConstraints", withLoad, "ms", ms, "allocatedBytes", bytes,
                            "background", config.path(s.id()).path("description").path("connaissanceDeFond").asText(),
                            "backgroundObjects", out.stream().flatMap(x -> x.background().stream()).distinct().toList(),
                            "examples", examples);
                    if (s instanceof S2FunctionalDependencies s2) {
                        run.put("excluded", s2.excluded());
                    } else if (s instanceof S4RestrictedRefinement s4) {
                        Map<String, Object> m = new LinkedHashMap<>();
                        s4.measures().forEach((n, v) -> m.put("n=" + n, RunMetadata.ordered("precision", v[0], "recall", v[1],
                                "cover", (long) v[2])));
                        run.put("refinements", m);
                    } else if (s instanceof S6RiskForest s6) {
                        run.put("predictedPositive", s6.predictedPositive());
                        run.put("filteredByDisjunctions", s6.filtered());
                        run.put("brier", s6.brier());
                        run.put("predictedPresentation", next);
                    }
                    runs.add(run);
                    csv.append(String.join(",", s.id(), String.valueOf(t), String.valueOf(out.size()),
                            String.valueOf(families.get("logical")), String.valueOf(families.get("structural")),
                            String.valueOf(families.get("statistical")), String.valueOf(families.get("correspondence")),
                            String.valueOf(assertions), String.format(java.util.Locale.ROOT, "%.1f", ms), String.valueOf(bytes),
                            String.valueOf(withLoad))).append('\n');
                    System.out.printf("[E2.3] %s cycle %d : %d candidats %s, %.0f ms%n", s.id(), t, out.size(), families, ms);
                }
                perCycle.add(cycle);
            }
            workload = dryRunWorkload(c);
        }

        Map<String, Object> checks = new LinkedHashMap<>();
        checks.put("porteDynamique", RunMetadata.ordered("notificationsDuringStrategies", notifications[0],
                "verdict", notifications[0] == 0 ? "conforme" : "en écart"));
        checks.put("separationDesPredictions", separation(perCycle));
        checks.put("independance", independence(root, mm, expert, config, perCycle));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.3/strategies", RunMetadata.ordered("config", E2Oulad.describeConfig(config),
                "alignment", "data/alignement-oulad.csv", "cycles", E2Database.CYCLES, "e2ToolVersions", E2Files.e2Versions())));
        out.put("database", database);
        out.put("runs", runs);
        out.put("checks", checks);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E2.3-strategies.json").toFile(), out);
        Files.writeString(results.resolve("E2.3-strategies.csv"), csv.toString(), StandardCharsets.UTF_8);
        Map<String, Object> w = new LinkedHashMap<>();
        w.put("metadata", RunMetadata.collect(root, "E2.3/charge-W", RunMetadata.ordered("note",
                "essai à blanc : une exécution par requête sur le cycle 2 (présentation 2013J), sans échauffement ; ni les"
                        + " durées ni les réponses ne sont des mesures d'E2.4")));
        w.put("queries", workload);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E2.3-charge-W.json").toFile(), w);
        System.out.println("[E2.3] contrôles : " + checks);
    }

    private static String describe(Candidate c) {
        if (c.statistic() != null) {
            return c.statistic().quantity() + " = " + c.statistic().estimate();
        }
        if (c.proposal() != null) {
            return c.proposal().kind() + " " + Vocabulary.name(c.proposal().source()) + " -> " + c.proposal().targetIri();
        }
        if (c.content().size() > 3) {
            return c.content().size() + " axiomes, dont " + Repository.render(c.content().iterator().next());
        }
        return Repository.render(c.content()) + (c.loadConstraints().isEmpty() ? "" : " [contrainte de chargement]");
    }

    /** Séparation des prédictions : toute assertion de s6 vise PreditARisque ; aucune ne vise EtudiantASuivre. */
    private static Map<String, Object> separation(List<List<Candidate>> perCycle) {
        long toPrediction = 0;
        long toFollow = 0;
        long otherAssertions = 0;
        for (List<Candidate> cycle : perCycle) {
            for (Candidate c : cycle) {
                for (OWLAxiom a : c.content()) {
                    if (a instanceof OWLClassAssertionAxiom ca) {
                        String target = ca.getClassExpression().asOWLClass().getIRI().toString();
                        if (target.equals(Vocabulary.EDU + "PreditARisque")) {
                            toPrediction++;
                        } else if (target.equals(Vocabulary.EDU + "EtudiantASuivre")) {
                            toFollow++;
                        } else {
                            otherAssertions++;
                        }
                    }
                }
            }
        }
        return RunMetadata.ordered("assertionsPreditARisque", toPrediction, "assertionsEtudiantASuivre", toFollow,
                "autresAssertions", otherAssertions, "verdict", toFollow == 0 ? "conforme" : "en écart");
    }

    /**
     * Règle d'indépendance, sur les candidats réels (hors prédictions de s6) traités par l'algorithme 1, données vides
     * (le test (V2) est exercé en E2.4) : réobservations indépendantes et dépendantes par stratégie ; puis cas témoin
     * de la connaissance de fond (un candidat de s4 réémis avec, pour connaissance de fond, l'objet qu'il réobserve).
     */
    private static Map<String, Object> independence(Path root, LearningMetamodel.Extended mm, Set<OWLAxiom> expert,
                                                    JsonNode config, List<List<Candidate>> perCycle) throws Exception {
        Repository repo = E2Oulad.repository(root, mm, expert);
        ReinjectionService service = new ReinjectionService(repo, new DualOracle(), Theta.theta0(),
                ReinjectionService.Options.standard(), E2Oulad.SCHEMA_NS);
        E2Oulad.describe(service, config);
        // Les descripteurs et propositions désignent des éléments du premier référentiel : ils sont reliés à celui-ci.
        Map<String, Map<String, Integer>> byStrategy = new LinkedHashMap<>();
        Map<String, Integer> confirmations = new LinkedHashMap<>();
        for (int t = 1; t <= perCycle.size(); t++) {
            List<Candidate> cycle = new ArrayList<>();
            for (Candidate c : perCycle.get(t - 1)) {
                if (!c.strategy().equals("s6")) {
                    cycle.add(Rebind.into(c, repo));
                }
            }
            ReinjectionService.CycleReport r = service.runCycle(t, cycle, DataState.of(Set.of()));
            confirmations.put("cycle " + t, r.confirmations());
            for (ReinjectionService.Outcome o : r.outcomes()) {
                String strategy = o.candidate().substring(0, 2);
                byStrategy.computeIfAbsent(strategy, k -> new LinkedHashMap<>()).merge(o.kind(), 1, Integer::sum);
            }
        }
        // Témoin : connaissance de fond.
        Repository repo2 = E2Oulad.repository(root, mm, expert);
        ReinjectionService s2 = new ReinjectionService(repo2, new DualOracle(), Theta.theta0(),
                ReinjectionService.Options.standard(), E2Oulad.SCHEMA_NS);
        E2Oulad.describe(s2, config);
        Candidate s4 = perCycle.stream().flatMap(List::stream).filter(c -> c.strategy().equals("s4")).findFirst().orElse(null);
        Map<String, Object> witness = new LinkedHashMap<>();
        if (s4 != null) {
            s2.runCycle(1, List.of(s4), DataState.of(Set.of()));
            ReinjectionService.CycleReport r2 = s2.runCycle(2, List.of(new Candidate("temoin-fond", "s4", s4.family(),
                    s4.level(), s4.content(), null, s4.quality(), Set.of(s4.id()), Set.of())), DataState.of(Set.of()));
            witness.put("dependentObservations", r2.dependentObservations());
            witness.put("stability", s2.objects().get(s4.id()).stability(2));
            witness.put("verdict", r2.dependentObservations() == 1 && s2.objects().get(s4.id()).stability(2) == 0
                    ? "conforme" : "en écart");
        }
        // s2 : une dépendance entre niveaux, imposée au chargement par la hiérarchie stricte, ne s'autoconfirme pas.
        long s2Dependent = byStrategy.getOrDefault("s2", Map.of()).getOrDefault("dependent", 0);
        long s2Reobserved = byStrategy.getOrDefault("s2", Map.of()).getOrDefault("reobservation", 0);
        return RunMetadata.ordered("outcomesByStrategy", byStrategy, "confirmationsByCycle", confirmations,
                "s2DependentReobservations", s2Dependent, "s2IndependentReobservations", s2Reobserved,
                "backgroundWitness", witness);
    }

    /** Essai à blanc de W sur 2013J : nombre de lignes, empreinte, durée d'une exécution. */
    private static Map<String, Object> dryRunWorkload(Connection c) throws Exception {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Workload.Query q : Workload.load()) {
            Workload.Measure m = Workload.measure(c, q, E2Database.presentation(2), Workload.DEFAULTS, 0, 1);
            out.put(q.id(), RunMetadata.ordered("family", q.family(), "title", q.title(), "mechanism", q.mechanism(),
                    "rows", m.rows(), "ms", m.medianMs(), "answerSha256", m.answerSha256(), "sql", q.sql()));
            System.out.printf("[E2.3] %s (%s) : %d lignes, %.0f ms%n", q.id(), q.family(), m.rows(), m.medianMs());
        }
        return out;
    }
}
