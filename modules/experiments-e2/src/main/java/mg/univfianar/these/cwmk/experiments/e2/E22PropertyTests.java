package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Canonical;
import mg.univfianar.these.cwmk.reinjection.DataState;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Policy;
import mg.univfianar.these.cwmk.reinjection.Reason;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.reinjection.TestResults;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Expérience E2.2 — garanties de la politique et des opérations sur entrées aléatoires (tests par propriétés,
 * docs/E2-protocole.md), graines journalisées : P-mono (prop. 5.1), P-coh (prop. 5.2), P-lot (exemple 5.1), P-prim
 * (prop. 5.3), P-rev (prop. 5.5), P-reec (prop. 5.6), P-porte (section 5.4.7).
 *
 * Sorties : results/E2/E2.2-proprietes.json, results/E2/E2.2-proprietes.csv.
 */
public final class E22PropertyTests {

    static final int MAX_EXAMPLES = 20;

    /** Bilan d'une propriété (même forme qu'en E1.9). */
    static final class Tally {
        final String id;
        final String statement;
        int cases;
        int holds;
        int violations;
        int undecided;
        final Map<String, Integer> details = new LinkedHashMap<>();
        final List<Map<String, Object>> counterexamples = new ArrayList<>();

        Tally(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        void ok() {
            cases++;
            holds++;
        }

        void fail(Map<String, Object> example) {
            cases++;
            violations++;
            if (counterexamples.size() < MAX_EXAMPLES) {
                counterexamples.add(example);
            }
        }

        /** Violation observée en présence d'un désaccord des raisonneurs : comptée à part (leçon d'E1.9). */
        void undecided(Map<String, Object> example) {
            cases++;
            undecided++;
            if (counterexamples.size() < MAX_EXAMPLES) {
                counterexamples.add(example);
            }
        }

        void count(String key) {
            details.merge(key, 1, Integer::sum);
        }

        Map<String, Object> toMap() {
            return RunMetadata.ordered("id", id, "statement", statement, "cases", cases, "holds", holds,
                    "violations", violations, "undecided", undecided, "details", details, "counterexamples", counterexamples);
        }
    }

    private E22PropertyTests() {
    }

    static long seed(long master, int property, int index) {
        return master + 1_000_003L * property + index;
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E2"));
        long master = Long.parseLong(System.getProperty("e22.seed", "20261027"));
        int nMono = Integer.parseInt(System.getProperty("e22.mono", "1000"));
        int nScen = Integer.parseInt(System.getProperty("e22.scenarios", "500"));
        int nRev = Integer.parseInt(System.getProperty("e22.rev", "500"));
        int nCounter = Integer.parseInt(System.getProperty("e22.revCounter", "100"));
        int nReec = Integer.parseInt(System.getProperty("e22.reec", "500"));
        // 6 cycles : la fenêtre w = 3 de θ0 fait expirer ou rétrograder des objets à partir des cycles 5 et 6.
        int cycles = Integer.parseInt(System.getProperty("e22.cycles", "6"));

        LearningMetamodel.Extended mm = LearningMetamodel.load();
        LearningInvariants invariants = new LearningInvariants(
                Files.readString(root.resolve("spec/learning-reinjection.ocl"), StandardCharsets.UTF_8), mm.cwm(), mm.addedPackages());
        Map<String, Double> durations = new LinkedHashMap<>();
        List<Tally> tallies = new ArrayList<>();
        Map<String, Object> oracleStats = new LinkedHashMap<>();

        long t0 = System.nanoTime();
        tallies.add(pMono(master, nMono));
        durations.put("P-mono", (System.nanoTime() - t0) / 1e9);
        t0 = System.nanoTime();
        tallies.addAll(pScenarios(master, nScen, cycles, mm, invariants, oracleStats));
        durations.put("P-coh, P-lot, P-prim", (System.nanoTime() - t0) / 1e9);
        t0 = System.nanoTime();
        tallies.add(pRev(master, nRev, mm));
        tallies.add(pRevCounter(master, nCounter, mm));
        durations.put("P-rev", (System.nanoTime() - t0) / 1e9);
        t0 = System.nanoTime();
        tallies.addAll(pReec(master, nReec, mm));
        durations.put("P-reec", (System.nanoTime() - t0) / 1e9);
        tallies.add(pPorte());

        Theta theta0 = Theta.theta0();
        Map<String, Object> config = RunMetadata.ordered("masterSeed", master, "monoCases", nMono, "scenarios", nScen,
                "cyclesPerScenario", cycles, "revCases", nRev, "revCounterCases", nCounter, "reecStatesPerFamily", nReec,
                "theta0", RunMetadata.ordered("thetaRej", theta0.thetaRej(), "thetaAcc", theta0.thetaAcc(), "r", theta0.r(),
                        "rAssertions", theta0.rAssertions(), "w", theta0.w(), "rho", "par scénario (candidats K5 tirés au sort)",
                        "statisticTolerance", theta0.statisticTolerance()),
                "caseSeed", "masterSeed + 1 000 003 × propriété + indice", "maxCounterexamplesKept", MAX_EXAMPLES,
                "e2ToolVersions", E2Files.e2Versions());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.2/proprietes", config));
        out.put("durationsSeconds", durations);
        out.put("oracle", oracleStats);
        out.put("properties", tallies.stream().map(Tally::toMap).toList());
        out.put("verdicts", verdicts(tallies));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E2.2-proprietes.json").toFile(), out);
        StringBuilder csv = new StringBuilder("id,cases,holds,violations,undecided,statement\n");
        for (Tally t : tallies) {
            csv.append(String.join(",", t.id, String.valueOf(t.cases), String.valueOf(t.holds), String.valueOf(t.violations),
                    String.valueOf(t.undecided), "\"" + t.statement.replace("\"", "'") + "\"")).append('\n');
        }
        Files.writeString(results.resolve("E2.2-proprietes.csv"), csv.toString(), StandardCharsets.UTF_8);
        for (Tally t : tallies) {
            System.out.printf("[E2.2] %s : %d cas, %d tenus, %d violations, %d non décidés %s%n",
                    t.id, t.cases, t.holds, t.violations, t.undecided, t.details);
        }
    }

    /** Verdicts au regard de docs/E2-criteres.md. */
    static Map<String, Object> verdicts(List<Tally> tallies) {
        Map<String, Object> v = new LinkedHashMap<>();
        for (Tally t : tallies) {
            String value;
            if (t.id.equals("P-lot")) {
                int batch = t.details.getOrDefault("échecs, variante lot", 0);
                int seq = t.details.getOrDefault("échecs, variante séquentielle", 0);
                value = batch > 0 && seq == 0 ? "conforme" : "en écart";
            } else if (t.id.equals("P-reec-sans-structure")) {
                value = t.holds > 0 ? "conforme" : "en écart";
            } else {
                value = t.violations == 0 && t.cases > 0 ? "conforme" : "en écart";
            }
            v.put(t.id, value);
        }
        return v;
    }

    // ------------------------------------------------------------------ P-mono (proposition 5.1)

    static Tally pMono(long master, int n) {
        Tally tally = new Tally("P-mono", "prop. 5.1 : θ ⪯ θ′ ⇒ confirmé(θ′) ⊆ confirmé(θ) et rejeté(θ) ⊆ rejeté(θ′)");
        for (int i = 0; i < n; i++) {
            long s = seed(master, 1, i);
            Random rnd = new Random(s);
            Theta a = randomTheta(rnd);
            Theta b = stricter(a, rnd);
            if (!a.atMostAsStrictAs(b)) {
                throw new IllegalStateException("générateur : θ′ n'est pas plus stricte");
            }
            boolean v1e = rnd.nextInt(5) != 0;
            boolean v1 = v1e && rnd.nextInt(4) != 0;
            TestResults tests = new TestResults(v1e, v1, rnd.nextInt(5) != 0, true, List.of(), Set.of(), false);
            double q = rnd.nextDouble();
            int stab = 1 + rnd.nextInt(5);
            Level level = rnd.nextInt(4) == 0 ? Level.ABOX : Level.TBOX;
            Policy.Decision da = Policy.decide(a, tests, q, stab, level);
            Policy.Decision db = Policy.decide(b, tests, q, stab, level);
            boolean holds = (db.status() != Status.CONFIRMED || da.status() == Status.CONFIRMED)
                    && (da.status() != Status.REJECTED || db.status() == Status.REJECTED);
            tally.count("θ : " + da.status().literal() + ", θ′ : " + db.status().literal());
            if (holds) {
                tally.ok();
            } else {
                tally.fail(RunMetadata.ordered("seed", s, "theta", a.toString(), "thetaPrime", b.toString(),
                        "tests", tests.toString(), "q", q, "n", stab));
            }
        }
        return tally;
    }

    private static Theta randomTheta(Random rnd) {
        double rej = rnd.nextDouble() * 0.8;
        double acc = rej + rnd.nextDouble() * (1 - rej);
        Set<String> rho = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            if (rnd.nextBoolean()) {
                rho.add("urn:c" + i);
            }
        }
        return new Theta(rej, acc, 1 + rnd.nextInt(3), 1 + rnd.nextInt(2), 1 + rnd.nextInt(4), rho, 0.05);
    }

    private static Theta stricter(Theta a, Random rnd) {
        double rej = a.thetaRej() + rnd.nextDouble() * (a.thetaAcc() - a.thetaRej());
        double acc = Math.max(rej, a.thetaAcc() + rnd.nextDouble() * (1 - a.thetaAcc()));
        Set<String> rho = new HashSet<>(a.rho());
        rho.removeIf(x -> rnd.nextBoolean());
        return new Theta(rej, acc, a.r() + rnd.nextInt(2), a.rAssertions() + rnd.nextInt(2), Math.max(1, a.w() - rnd.nextInt(2)),
                rho, a.statisticTolerance());
    }

    // ------------------------------------------------------------------ P-coh, P-lot, P-prim (prop. 5.2, ex. 5.1, prop. 5.3)

    static List<Tally> pScenarios(long master, int n, int cycles, LearningMetamodel.Extended mm, LearningInvariants invariants,
                                  Map<String, Object> oracleStats) throws Exception {
        Tally coh = new Tally("P-coh", "prop. 5.2 : après chaque cycle, O^act et O^act ∪ A_D cohérentes, aucun concept nommé"
                + " devenu insatisfiable");
        Tally lot = new Tally("P-lot", "exemple 5.1 : confirmation par lot (tests séparés, confirmation groupée) : échecs > 0"
                + " sur les cas à paires conflictuelles ; séquentielle : 0");
        Tally prim = new Tally("P-prim", "prop. 5.3 : O^e inchangée après toute séquence d'opérations ; R bien formé"
                + " (aucune erreur EMF, invariants des codes 5.1–5.4 et D2-11 satisfaits)");
        long calls = 0;
        double seconds = 0;
        double justification = 0;
        int disagreements = 0;
        for (int i = 0; i < n; i++) {
            long s = seed(master, 2, i);
            DualOracle oracle = new DualOracle();
            E22Scenario sc = E22Scenario.generate(s, mm, cycles, oracle);
            Theta theta = Theta.theta0().withRho(sc.rho);
            Map<String, Object> ex = RunMetadata.ordered("seed", s, "ddl", sc.ddl, "pattern46", sc.pattern46,
                    "conflictingPair", sc.conflictingPair);
            try {
                Run seq = run(sc, mm, oracle, theta, ReinjectionService.Options.standard(), cycles);
                boolean disagree = !oracle.disagreements().isEmpty();
                if (seq.failure == null) {
                    coh.ok();
                } else if (disagree) {
                    coh.undecided(with(ex, "failure", seq.failure, "disagreements", oracle.disagreements()));
                } else {
                    coh.fail(with(ex, "failure", seq.failure));
                }
                coh.details.merge("objets créés", seq.created, Integer::sum);
                coh.details.merge("confirmations", seq.confirmations, Integer::sum);
                coh.details.merge("retraits", seq.retirements, Integer::sum);
                coh.details.merge("réobservations", seq.reobservations, Integer::sum);
                coh.details.merge("réobservations dépendantes", seq.dependent, Integer::sum);
                coh.details.merge("redondants", seq.redundant, Integer::sum);
                seq.reasons.forEach((k, v) -> coh.details.merge("décisions " + k, v, Integer::sum));
                if (disagree) {
                    coh.count("scénarios avec désaccord des raisonneurs");
                    disagreements += oracle.disagreements().size();
                }

                String primFailure = primitivity(seq, sc, invariants);
                if (primFailure == null) {
                    prim.ok();
                } else {
                    prim.fail(with(ex, "failure", primFailure));
                }

                if (sc.conflictingPair) {
                    lot.cases++;
                    lot.count("scénarios à paire conflictuelle");
                    DualOracle batchOracle = new DualOracle();
                    Run batch = run(sc, mm, batchOracle, theta, new ReinjectionService.Options(false, true, true), cycles);
                    if (batch.failure != null) {
                        lot.count("échecs, variante lot");
                        lot.holds++;
                        if (lot.counterexamples.size() < MAX_EXAMPLES) {
                            lot.counterexamples.add(with(ex, "batchFailure", batch.failure));
                        }
                    }
                    if (seq.failure != null) {
                        lot.count("échecs, variante séquentielle");
                    }
                    calls += batchOracle.reasonerCalls();
                    seconds += batchOracle.reasonerSeconds();
                }
            } catch (Exception | Error e) {
                coh.fail(with(ex, "exception", e.getClass().getSimpleName() + " : " + e.getMessage(), "at", stack(e)));
            }
            calls += oracle.reasonerCalls();
            seconds += oracle.reasonerSeconds();
            justification += oracle.justificationSeconds();
        }
        oracleStats.put("reasonerCalls", calls);
        oracleStats.put("reasonerSeconds", seconds);
        oracleStats.put("justificationSeconds", justification);
        oracleStats.put("disagreements", disagreements);
        return List.of(coh, lot, prim);
    }

    /** Résultat d'un scénario exécuté sur un référentiel neuf. */
    static final class Run {
        String failure;
        Repository repo;
        ReinjectionService service;
        int created;
        int confirmations;
        int retirements;
        int reobservations;
        int dependent;
        int redundant;
        final Map<String, Integer> reasons = new LinkedHashMap<>();
    }

    static Run run(E22Scenario sc, LearningMetamodel.Extended mm, DualOracle oracle, Theta theta,
                   ReinjectionService.Options options, int cycles) throws Exception {
        Run run = new Run();
        run.repo = sc.repository(mm);
        run.service = new ReinjectionService(run.repo, oracle, theta, options, E22Scenario.NS);
        DataState data = DataState.of(sc.abox);
        Set<OWLClass> unsatExpert = oracle.analyse(sc.expert).unsatisfiable();
        for (int t = 1; t <= cycles; t++) {
            ReinjectionService.CycleReport r = run.service.runCycle(t, sc.cycle(t, run.repo), data);
            run.created += r.newObjects();
            run.confirmations += r.confirmations();
            run.retirements += r.retirements();
            run.reobservations += r.reobservations();
            run.dependent += r.dependentObservations();
            run.redundant += r.redundant();
            r.outcomes().stream().filter(o -> o.reason() != null)
                    .forEach(o -> run.reasons.merge(o.reason().literal(), 1, Integer::sum));
            if (!r.unrecordedChanges().isEmpty()) {
                run.failure = "cycle " + t + " : modifications non tracées " + r.unrecordedChanges();
                return run;
            }
            Set<OWLAxiom> act = run.service.active();
            DualOracle.Analysis a = oracle.analyse(act);
            if (!a.consistent()) {
                run.failure = "cycle " + t + " : O^act incohérente ; " + confirmedIds(run.service);
                return run;
            }
            Set<OWLAxiom> withData = new HashSet<>(act);
            withData.addAll(sc.abox);
            if (!oracle.consistent(withData).value()) {
                run.failure = "cycle " + t + " : O^act ∪ A_D incohérente ; " + confirmedIds(run.service);
                return run;
            }
            Set<OWLClass> unsat = new HashSet<>(a.unsatisfiable());
            unsat.removeAll(unsatExpert);
            if (!unsat.isEmpty()) {
                run.failure = "cycle " + t + " : concepts devenus insatisfiables " + unsat + " ; " + confirmedIds(run.service);
                return run;
            }
        }
        return run;
    }

    private static String confirmedIds(ReinjectionService s) {
        return "confirmés : " + s.objects().values().stream().filter(k -> k.status() == Status.CONFIRMED)
                .map(k -> k.id() + " " + Repository.render(k.content())).toList();
    }

    /** P-prim : O^e (OWL et objets de la couche) inchangée et incluse dans O^act ; référentiel bien formé. */
    static String primitivity(Run run, E22Scenario sc, LearningInvariants invariants) {
        if (!run.repo.expert().equals(sc.expert)) {
            return "O^e (OWL) modifiée";
        }
        KnowledgeToOwl toOwl = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        Set<OWLAxiom> fromUnit = new HashSet<>();
        for (Object a : (List<?>) CwmObjects.get(run.repo.expertUnit(), "content")) {
            fromUnit.add(toOwl.toAxiom((EObject) a));
        }
        if (!fromUnit.equals(sc.expert)) {
            return "unité de l'expert modifiée : " + fromUnit.size() + " axiomes au lieu de " + sc.expert.size();
        }
        if (!run.service.active().containsAll(sc.expert)) {
            return "O^e non incluse dans O^act";
        }
        List<String> errors = ModelFiles.errors(run.repo.resource());
        if (!errors.isEmpty()) {
            return "erreurs EMF : " + errors.subList(0, Math.min(5, errors.size()));
        }
        List<EObject> all = new ArrayList<>();
        run.repo.resource().getAllContents().forEachRemaining(all::add);
        for (Map.Entry<String, int[]> e : invariants.evaluateAll(all, Variant.CORRECTED).entrySet()) {
            if (e.getValue()[2] > 0 || e.getValue()[3] > 0) {
                return "invariant " + e.getKey() + " : " + e.getValue()[2] + " rejet(s), " + e.getValue()[3] + " invalide(s)";
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ P-rev (proposition 5.5)

    static Tally pRev(long master, int n, LearningMetamodel.Extended mm) throws Exception {
        Tally tally = new Tally("P-rev", "prop. 5.5 : Confirmer(k) puis Retirer(k, tentative) restitue MD, O^act et μ à"
                + " l'identique (forme canonique), traces complètes");
        OWLDataFactory df = OWLManager.getOWLDataFactory();
        for (int i = 0; i < n; i++) {
            long s = seed(master, 3, i);
            Random rnd = new Random(s);
            DualOracle oracle = new DualOracle();
            E22Scenario sc = E22Scenario.generate(s, mm, 0, oracle);
            Repository repo = sc.repository(mm);
            List<String> tables = new ArrayList<>(sc.classes.keySet());
            String a = tables.get(rnd.nextInt(tables.size()));
            String b = tables.get(rnd.nextInt(tables.size()));
            int kind = rnd.nextInt(4);
            Set<String> rho = new HashSet<>();
            OWLAxiom ax;
            String label;
            if (kind == 0 && sc.values.containsKey(a)) {
                ax = df.getOWLSubClassOfAxiom(df.getOWLThing(), df.getOWLDataAllValuesFrom(sc.values.get(a),
                        df.getOWLDatatypeMinMaxInclusiveRestriction(0, 100)));
                label = "K1 co-domaine";
            } else if (kind == 1 && !a.equals(b)) {
                ax = df.getOWLDisjointClassesAxiom(sc.classes.get(a), sc.classes.get(b));
                label = "K2 disjonction";
            } else if (kind == 2 && !sc.refs.isEmpty()) {
                String k = new ArrayList<>(sc.refs.keySet()).get(rnd.nextInt(sc.refs.size()));
                ax = df.getOWLSubClassOfAxiom(sc.classes.get(k), df.getOWLObjectMaxCardinality(1, sc.refs.get(k)));
                label = "K3 cardinalité";
            } else if (sc.values.containsKey(a)) {
                ax = df.getOWLSubClassOfAxiom(sc.classes.get(a), df.getOWLDataSomeValuesFrom(sc.values.get(a),
                        df.getIntegerOWLDatatype()));
                rho.add(sc.classes.get(a).getIRI().toString());
                label = "K5 existentiel (ρ)";
            } else {
                ax = df.getOWLSubClassOfAxiom(sc.classes.get(a), df.getOWLThing());
                label = "sans structure";
            }
            ReinjectionService service = new ReinjectionService(repo, oracle, Theta.theta0().withRho(rho),
                    ReinjectionService.Options.standard(), E22Scenario.NS);
            Map<String, Object> ex = RunMetadata.ordered("seed", s, "ddl", sc.ddl, "kind", label, "axiom", Repository.render(ax));
            try {
                KnowledgeObject k = service.admit(Candidate.logical("k", "s1", Family.LOGICAL, Level.TBOX, Set.of(ax), 0.9), 1);
                String before = Canonical.of(repo, service.active());
                service.confirm(k, 1, Reason.ACCEPTED);
                String confirmed = Canonical.of(repo, service.active());
                service.retire(k, Status.TENTATIVE, Reason.DEMOTED, 1);
                String after = Canonical.of(repo, service.active());
                tally.count(label);
                if (!confirmed.equals(before)) {
                    tally.count("Confirmer a modifié MD, μ ou O^act");
                }
                if (!service.unrecordedChanges().isEmpty()) {
                    tally.fail(with(ex, "unrecorded", service.unrecordedChanges()));
                } else if (before.equals(after)) {
                    tally.ok();
                } else {
                    tally.fail(with(ex, "difference", firstDifference(before, after)));
                }
            } catch (Exception | Error e) {
                tally.fail(with(ex, "exception", e.getClass().getSimpleName() + " : " + e.getMessage()));
            }
        }
        return tally;
    }

    /**
     * Hors des hypothèses de la proposition 5.5 : Confirmer(k1) et Confirmer(k2) portent K5 sur la même colonne ;
     * Retirer(k1) restaure la colonne facultative, alors que k2 reste confirmé. L'état obtenu diffère de celui où seul
     * k2 a été confirmé : contre-exemple attendu.
     */
    static Tally pRevCounter(long master, int n, LearningMetamodel.Extended mm) throws Exception {
        Tally tally = new Tally("P-rev-hors-hypotheses", "prop. 5.5 hors hypothèses : une autre opération modifie la"
                + " descendance entre Confirmer et Retirer ; contre-exemple attendu (état ≠ état sans k1)");
        OWLDataFactory df = OWLManager.getOWLDataFactory();
        for (int i = 0; i < n; i++) {
            long s = seed(master, 4, i);
            Random rnd = new Random(s);
            DualOracle oracle = new DualOracle();
            E22Scenario sc = E22Scenario.generate(s, mm, 0, oracle);
            List<String> tables = new ArrayList<>(sc.values.keySet());
            String a = tables.get(rnd.nextInt(tables.size()));
            OWLAxiom ax1 = df.getOWLSubClassOfAxiom(sc.classes.get(a),
                    df.getOWLDataSomeValuesFrom(sc.values.get(a), df.getIntegerOWLDatatype()));
            OWLAxiom ax2 = df.getOWLSubClassOfAxiom(sc.classes.get(a), df.getOWLDataSomeValuesFrom(sc.values.get(a),
                    df.getOWLDatatypeMinInclusiveRestriction(0)));
            Theta theta = Theta.theta0().withRho(Set.of(sc.classes.get(a).getIRI().toString()));
            Map<String, Object> ex = RunMetadata.ordered("seed", s, "ddl", sc.ddl, "table", a);
            try {
                Repository r1 = sc.repository(mm);
                ReinjectionService s1 = new ReinjectionService(r1, oracle, theta, ReinjectionService.Options.standard(),
                        E22Scenario.NS);
                KnowledgeObject k1 = s1.admit(Candidate.logical("k1", "s4", Family.LOGICAL, Level.TBOX, Set.of(ax1), 0.9), 1);
                KnowledgeObject k2 = s1.admit(Candidate.logical("k2", "s4", Family.LOGICAL, Level.TBOX, Set.of(ax2), 0.9), 1);
                s1.confirm(k1, 1, Reason.ACCEPTED);
                s1.confirm(k2, 1, Reason.ACCEPTED);
                s1.retire(k1, Status.TENTATIVE, Reason.DEMOTED, 1);
                String observed = Canonical.of(r1, s1.active());

                Repository r2 = sc.repository(mm);
                ReinjectionService s2 = new ReinjectionService(r2, oracle, theta, ReinjectionService.Options.standard(),
                        E22Scenario.NS);
                s2.admit(Candidate.logical("k1", "s4", Family.LOGICAL, Level.TBOX, Set.of(ax1), 0.9), 1);
                KnowledgeObject k2b = s2.admit(Candidate.logical("k2", "s4", Family.LOGICAL, Level.TBOX, Set.of(ax2), 0.9), 1);
                s2.confirm(k2b, 1, Reason.ACCEPTED);
                String reference = Canonical.of(r2, s2.active());
                if (!observed.equals(reference)) {
                    tally.ok();
                    if (tally.counterexamples.size() < 3) {
                        tally.counterexamples.add(with(ex, "difference", firstDifference(reference, observed)));
                    }
                } else {
                    tally.fail(ex);
                }
            } catch (Exception | Error e) {
                tally.fail(with(ex, "exception", e.getClass().getSimpleName() + " : " + e.getMessage()));
            }
        }
        return tally;
    }

    // ------------------------------------------------------------------ P-reec (proposition 5.6)

    /** Famille de réécriture : schéma, axiome α, structure attendue, requêtes Q et Q′ équivalentes sous α. */
    record Rewriting(String id, String ddl, String expectedStructure, String q, String qPrime) {
    }

    static final List<Rewriting> REWRITINGS = List.of(
            new Rewriting("K1", "CREATE TABLE T0 (id INTEGER NOT NULL PRIMARY KEY, v INTEGER)", "CheckConstraint",
                    "SELECT id FROM T0 WHERE v BETWEEN 0 AND 100", "SELECT id FROM T0 WHERE v IS NOT NULL"),
            new Rewriting("K2", "CREATE TABLE A (id INTEGER NOT NULL PRIMARY KEY);\nCREATE TABLE B (id INTEGER NOT NULL PRIMARY KEY)",
                    "Constraint", "SELECT id FROM A WHERE id NOT IN (SELECT id FROM B)", "SELECT id FROM A"),
            new Rewriting("K3", "CREATE TABLE P (id INTEGER NOT NULL PRIMARY KEY);\n"
                    + "CREATE TABLE C (id INTEGER NOT NULL PRIMARY KEY, ref INTEGER REFERENCES P(id))", "UniqueConstraint",
                    "SELECT DISTINCT ref FROM C WHERE ref IS NOT NULL", "SELECT ref FROM C WHERE ref IS NOT NULL"));

    static List<Tally> pReec(long master, int n, LearningMetamodel.Extended mm) throws Exception {
        Tally with = new Tally("P-reec", "prop. 5.6 : Q et Q′ équivalentes sous α ont les mêmes réponses sur tout état accepté"
                + " par la structure que K1–K3 produisent pour α");
        Tally without = new Tally("P-reec-sans-structure", "prop. 5.6 : sans la structure de α, au moins un état accepté où"
                + " les réponses de Q et Q′ diffèrent");
        CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
        OWLDataFactory df = OWLManager.getOWLDataFactory();
        int family = 0;
        for (Rewriting rw : REWRITINGS) {
            family++;
            String acceptance;
            try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e22reec_" + rw.id() + ";DATABASE_TO_UPPER=FALSE")) {
                exec(c, rw.ddl());
                RelationalImporter.Result model = new RelationalImporter(f).importSchema(c, "reec", "PUBLIC");
                TransfoContext ctx = new TransfoContext(f, E22Scenario.NS, "reec", E22Scenario.TS, Map.of(), List.of());
                new Md2k(ctx, Md2k.Config.all()).run(List.of(model.catalog()));
                List<EObject> roots = new ArrayList<>(List.of(model.catalog()));
                roots.addAll(ctx.roots());
                Map<String, IRI> symbols = new LinkedHashMap<>();
                for (EObject corr : ctx.correspondences()) {
                    if (corr.eClass().getName().equals("RealizationCorrespondence")) {
                        EObject source = (EObject) CwmObjects.get(corr, "source");
                        symbols.put(source.eClass().getName() + ":" + CwmObjects.get(source, "name"),
                                IRI.create((String) CwmObjects.get((EObject) CwmObjects.get(corr, "target"), "uri")));
                    }
                }
                OWLAxiom alpha = switch (rw.id()) {
                    case "K1" -> df.getOWLSubClassOfAxiom(df.getOWLThing(), df.getOWLDataAllValuesFrom(
                            df.getOWLDataProperty(symbols.get("Column:v")), df.getOWLDatatypeMinMaxInclusiveRestriction(0, 100)));
                    case "K2" -> df.getOWLDisjointClassesAxiom(df.getOWLClass(symbols.get("Table:A")),
                            df.getOWLClass(symbols.get("Table:B")));
                    default -> df.getOWLSubClassOfAxiom(df.getOWLClass(symbols.get("Table:P")),
                            df.getOWLObjectMaxCardinality(1, df.getOWLObjectProperty(symbolOfForeignKey(symbols))));
                };
                Repository repo = new Repository(mm, roots, Set.of(), E22Scenario.NS + "expert", E22Scenario.TS);
                ReinjectionService service = new ReinjectionService(repo, new DualOracle(), Theta.theta0(),
                        ReinjectionService.Options.standard(), E22Scenario.NS);
                KnowledgeObject k = service.admit(Candidate.logical("alpha", "s0", Family.STRUCTURAL, Level.STRUCTURE,
                        Set.of(alpha), 1), 1);
                service.confirm(k, 1, Reason.ACCEPTED);
                acceptance = acceptance(repo, rw.expectedStructure());
                with.details.put("structure " + rw.id() + (acceptance == null ? " absente" : " : " + acceptance), 1);
            }
            for (int i = 0; i < n; i++) {
                long s = seed(master, 5 + family, i);
                Random rnd = new Random(s);
                try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e22reec_" + rw.id() + "_" + i + ";DATABASE_TO_UPPER=FALSE")) {
                    exec(c, rw.ddl());
                    fill(c, rw.id(), rnd);
                    boolean differ = !rows(c, rw.q()).equals(rows(c, rw.qPrime()));
                    Map<String, Object> ex = RunMetadata.ordered("family", rw.id(), "seed", s);
                    if (acceptance == null) {
                        with.fail(with(ex, "failure", "structure attendue absente"));
                    } else if (count(c, acceptance) == 0) {
                        if (differ) {
                            with.fail(ex);
                        } else {
                            with.ok();
                        }
                    } else {
                        with.count("états refusés par la structure (" + rw.id() + ")");
                    }
                    without.cases++;
                    if (differ) {
                        without.holds++;
                        without.count("états acceptés sans structure où Q et Q′ diffèrent (" + rw.id() + ")");
                    }
                }
            }
        }
        return List.of(with, without);
    }

    private static IRI symbolOfForeignKey(Map<String, IRI> symbols) {
        return symbols.entrySet().stream().filter(e -> e.getKey().startsWith("ForeignKey:")).map(Map.Entry::getValue)
                .findFirst().orElseThrow();
    }

    /** Requête de comptage des violations de la structure produite, ou null si elle est absente. */
    private static String acceptance(Repository repo, String structure) {
        List<EObject> found = new ArrayList<>();
        repo.resource().getAllContents().forEachRemaining(o -> {
            if (o.eClass().getName().equals(structure) && String.valueOf(CwmObjects.get(o, "name")).contains("k")) {
                found.add(o);
            }
        });
        if (found.isEmpty()) {
            return null;
        }
        EObject s = found.get(0);
        return switch (structure) {
            case "CheckConstraint" -> "SELECT COUNT(*) FROM T0 WHERE NOT ("
                    + CwmObjects.get((EObject) CwmObjects.get(s, "body"), "body") + ")";
            case "Constraint" -> "SELECT COUNT(*) FROM A JOIN B ON A.id = B.id";
            default -> {
                List<?> features = (List<?>) CwmObjects.get(s, "feature");
                String col = (String) CwmObjects.get((EObject) features.get(0), "name");
                yield "SELECT COUNT(*) FROM (SELECT " + col + " FROM C WHERE " + col + " IS NOT NULL GROUP BY " + col
                        + " HAVING COUNT(*) > 1)";
            }
        };
    }

    private static void fill(Connection c, String family, Random rnd) throws Exception {
        try (Statement st = c.createStatement()) {
            switch (family) {
                case "K1" -> {
                    int m = 1 + rnd.nextInt(8);
                    for (int i = 1; i <= m; i++) {
                        String v = rnd.nextInt(6) == 0 ? "NULL" : String.valueOf(rnd.nextInt(141) - 20);
                        st.execute("INSERT INTO T0 VALUES (" + i + ", " + v + ")");
                    }
                }
                case "K2" -> {
                    for (int i = 1; i <= 10; i++) {
                        if (rnd.nextInt(3) == 0) {
                            st.execute("INSERT INTO A VALUES (" + i + ")");
                        }
                        if (rnd.nextInt(3) == 0) {
                            st.execute("INSERT INTO B VALUES (" + i + ")");
                        }
                    }
                }
                default -> {
                    int p = 1 + rnd.nextInt(5);
                    for (int i = 1; i <= p; i++) {
                        st.execute("INSERT INTO P VALUES (" + i + ")");
                    }
                    int m = rnd.nextInt(7);
                    for (int i = 1; i <= m; i++) {
                        String ref = rnd.nextInt(5) == 0 ? "NULL" : String.valueOf(1 + rnd.nextInt(p));
                        st.execute("INSERT INTO C VALUES (" + i + ", " + ref + ")");
                    }
                }
            }
        }
    }

    private static void exec(Connection c, String ddl) throws Exception {
        try (Statement st = c.createStatement()) {
            for (String s : ddl.split(";\n")) {
                st.execute(s);
            }
        }
    }

    private static List<String> rows(Connection c, String sql) throws Exception {
        List<String> out = new ArrayList<>();
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                out.add(rs.getString(1));
            }
        }
        out.sort(null);
        return out;
    }

    private static long count(Connection c, String sql) throws Exception {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    // ------------------------------------------------------------------ P-porte (section 5.4.7)

    /**
     * Porte unique : (1) aucune classe du module des stratégies n'appelle d'opération d'écriture d'EMF ou du référentiel
     * (analyse des références de méthodes du code compilé) ; (2) le référentiel n'expose en écriture aucune méthode
     * publique : seules celles de lecture le sont, l'écriture passe par le service de réinjection. Le contrôle dynamique
     * (exécution des stratégies sur un référentiel observé) est fait avec les stratégies, en E2.3.
     */
    static Tally pPorte() throws Exception {
        Tally tally = new Tally("P-porte", "section 5.4.7 : aucun service de strategies/ n'écrit dans le référentiel"
                + " (analyse du code compilé ; API du référentiel en lecture seule)");
        Set<String> forbidden = Set.of(
                "org/eclipse/emf/ecore/EObject.eSet", "org/eclipse/emf/ecore/EObject.eUnset",
                "org/eclipse/emf/ecore/util/EcoreUtil.delete", "org/eclipse/emf/ecore/util/EcoreUtil.remove",
                "org/eclipse/emf/ecore/util/EcoreUtil.replace", "mg/univfianar/these/cwmk/metamodel/CwmObjects.set",
                "mg/univfianar/these/cwmk/metamodel/CwmObjects.setEnum", "mg/univfianar/these/cwmk/metamodel/CwmObjects.add",
                "mg/univfianar/these/cwmk/metamodel/CwmObjects.create", "mg/univfianar/these/cwmk/reinjection/ReinjectionService.confirm",
                "mg/univfianar/these/cwmk/reinjection/ReinjectionService.retire", "mg/univfianar/these/cwmk/reinjection/ReinjectionService.replace",
                "mg/univfianar/these/cwmk/reinjection/ReinjectionService.admit", "mg/univfianar/these/cwmk/reinjection/ReinjectionService.runCycle");
        Path classes = Path.of(Class.forName("mg.univfianar.these.cwmk.strategies.fd.Tane").getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        List<Path> files;
        if (Files.isDirectory(classes)) {
            try (Stream<Path> s = Files.walk(classes)) {
                files = s.filter(p -> p.toString().endsWith(".class")).sorted().toList();
            }
            for (Path file : files) {
                List<String> refs;
                try (InputStream in = Files.newInputStream(file)) {
                    refs = methodReferences(in);
                }
                List<String> bad = refs.stream().filter(forbidden::contains).toList();
                String name = classes.relativize(file).toString().replace('\\', '/');
                if (bad.isEmpty()) {
                    tally.ok();
                } else {
                    tally.fail(RunMetadata.ordered("class", name, "writes", bad));
                }
            }
        } else {
            try (java.util.zip.ZipFile jar = new java.util.zip.ZipFile(classes.toFile())) {
                for (var e : java.util.Collections.list(jar.entries())) {
                    if (!e.getName().endsWith(".class")) {
                        continue;
                    }
                    List<String> refs;
                    try (InputStream in = jar.getInputStream(e)) {
                        refs = methodReferences(in);
                    }
                    List<String> bad = refs.stream().filter(forbidden::contains).toList();
                    if (bad.isEmpty()) {
                        tally.ok();
                    } else {
                        tally.fail(RunMetadata.ordered("class", e.getName(), "writes", bad));
                    }
                }
            }
        }
        tally.details.put("classes analysées (module strategies)", tally.cases);
        List<String> publicWrites = new ArrayList<>();
        Set<String> readOnly = Set.of("resource", "objects", "expert", "expertUnit", "expertOntology", "timestamp",
                "axiomObject", "roots", "render", "toString");
        for (Method m : Repository.class.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && !readOnly.contains(m.getName())) {
                publicWrites.add(m.getName());
            }
        }
        tally.cases++;
        if (publicWrites.isEmpty()) {
            tally.holds++;
        } else {
            tally.violations++;
            tally.counterexamples.add(RunMetadata.ordered("repositoryPublicMethods", publicWrites));
        }
        return tally;
    }

    /** Références de méthodes (classe.méthode) d'un fichier de classe, lues dans sa table des constantes. */
    static List<String> methodReferences(InputStream raw) throws IOException {
        DataInputStream in = new DataInputStream(raw);
        in.readInt();
        in.readUnsignedShort();
        in.readUnsignedShort();
        int count = in.readUnsignedShort();
        Object[] pool = new Object[count];
        int[][] refs = new int[count][];
        int[] classNames = new int[count];
        int[][] nameTypes = new int[count][];
        for (int i = 1; i < count; i++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> pool[i] = in.readUTF();
                case 3, 4 -> in.readInt();
                case 5, 6 -> {
                    in.readLong();
                    i++;
                }
                case 7, 8, 16, 19, 20 -> classNames[i] = in.readUnsignedShort();
                case 9, 10, 11 -> refs[i] = new int[] {in.readUnsignedShort(), in.readUnsignedShort()};
                case 12 -> nameTypes[i] = new int[] {in.readUnsignedShort(), in.readUnsignedShort()};
                case 15 -> {
                    in.readUnsignedByte();
                    in.readUnsignedShort();
                }
                case 17, 18 -> in.readInt();
                default -> throw new IOException("constant pool tag " + tag);
            }
        }
        List<String> out = new ArrayList<>();
        for (int i = 1; i < count; i++) {
            if (refs[i] != null) {
                String owner = (String) pool[classNames[refs[i][0]]];
                String name = (String) pool[nameTypes[refs[i][1]][0]];
                out.add(owner + "." + name);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ aides

    private static Map<String, Object> with(Map<String, Object> base, Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>(base);
        for (int i = 0; i < kv.length; i += 2) {
            m.put((String) kv[i], kv[i + 1]);
        }
        return m;
    }

    private static List<String> stack(Throwable e) {
        return Stream.of(e.getStackTrace()).limit(8).map(StackTraceElement::toString).toList();
    }

    private static String firstDifference(String a, String b) {
        Set<String> la = new java.util.TreeSet<>(List.of(a.split("\n")));
        Set<String> lb = new java.util.TreeSet<>(List.of(b.split("\n")));
        List<String> onlyA = la.stream().filter(x -> !lb.contains(x)).limit(3).toList();
        List<String> onlyB = lb.stream().filter(x -> !la.contains(x)).limit(3).toList();
        return "avant seulement : " + onlyA + " ; après seulement : " + onlyB;
    }

}
