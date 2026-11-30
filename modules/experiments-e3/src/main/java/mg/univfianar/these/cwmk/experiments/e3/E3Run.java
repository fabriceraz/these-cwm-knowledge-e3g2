package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.evaluation.ValidityEvaluator;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.governance.ConflictAnalysis;
import mg.univfianar.these.cwmk.governance.Controller;
import mg.univfianar.these.cwmk.governance.DriftDetector;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.governance.GovernanceParameters;
import mg.univfianar.these.cwmk.governance.GovernanceStore;
import mg.univfianar.these.cwmk.governance.Observation;
import mg.univfianar.these.cwmk.governance.PolicyEvaluator;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DataState;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.Explanation;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.reinjection.G2Lots;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.scenarios.ScenarioGenerator;
import mg.univfianar.these.cwmk.strategies.S2FunctionalDependencies;
import mg.univfianar.these.cwmk.strategies.S3Profiling;
import mg.univfianar.these.cwmk.strategies.S5NameSimilarity;
import mg.univfianar.these.cwmk.strategies.Strategy;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules;
import mg.univfianar.these.cwmk.strategies.windowed.S4WindowedRefinement;
import mg.univfianar.these.cwmk.strategies.windowed.S6WindowedForest;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import mg.univfianar.these.cwmk.strategies.windowed.WindowedOuladView;
import mg.univfianar.these.cwmk.strategies.windowed.WindowedStrategy;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.io.OutputStream;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Un run d'E3 : un scénario (S0–S5), une méthode, une graine de données, les 16 cycles par fenêtres. Boucle de
 * l'algorithme 2 :
 * <ol>
 *   <li>κ_t lue dans le référentiel (définition 6.3 (ii)) ; θ^(p_t) et la politique de chaque décision en viennent ;</li>
 *   <li>exécution des seules stratégies de S_t (candidats seulement, porte unique) ; algorithme 1 avec compteurs
 *       observants (D3-17) et remplacement des prédictions (D3-3) ;</li>
 *   <li>capteur sur O^e ∪ A^e(D⁺_t) ; observations des stratégies exécutées et indicateurs de la politique, lus dans les
 *       décisions enregistrées ;</li>
 *   <li>M4 : décision du contrôleur (étapes 2 à 5), κ_{t+1} enregistrée ; méthodes fixes : κ_{t+1} = κ_t.</li>
 * </ol>
 * L'évaluation (Q1–Q6, détection) est calculée à part, après le run, par le module evaluation-e3 et ce lanceur ; le
 * contrôleur n'en lit rien (règle 16).
 *
 * <p>Propriétés : {@code e3.scenario} (S0), {@code e3.method} (M4 ; M0, M1, ou F1…F6 pour les configurations de F),
 * {@code e3.seed} (0), {@code e3.cycles} (16), {@code e3.out} (results/E3/pilote).
 */
public final class E3Run {

    static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private E3Run() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        String scenario = System.getProperty("e3.scenario", "S0");
        String method = System.getProperty("e3.method", "M4");
        int g = Integer.getInteger("e3.seed", 0);
        int replica = Integer.getInteger("e3.replica", 0);
        int cyclesRun = Integer.getInteger("e3.cycles", 16);
        Path out = Files.createDirectories(root.resolve(System.getProperty("e3.out", "results/E3/pilote")));
        Map<String, Object> result = run(root, scenario, method, g, cyclesRun, replica);
        String name = scenario + "-" + method + "-g" + g + (replica > 0 ? "-r" + replica : "");
        E3Phase0DryRun.JSON.writeValue(out.resolve(name + ".json").toFile(), result);
        System.out.printf("[E3 run] %s : %s%n", name, ((Map<?, ?>) result.get("summary")));
    }

    static JsonNode governanceConfig(Path root) throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper m = new com.fasterxml.jackson.databind.ObjectMapper();
        m.enable(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_COMMENTS);
        return m.readTree(Files.readString(root.resolve("config/gouvernance-e3.json")));
    }

    /** Coûts a priori (moyennes des appels au raisonneur, D3-6) de la synthèse de la phase 0. */
    static Map<String, Double> aprioriCosts(Path root, List<String> order) throws Exception {
        JsonNode s = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(root.resolve("results/E3/E3-phase0-synthese.json").toFile());
        Map<String, Double> out = new LinkedHashMap<>();
        for (String id : order) {
            out.put(id, s.path("aprioriCost").path(id).path("meanReasonerCalls").asDouble());
        }
        return out;
    }

    static JsonNode ablations(Path root) throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper m = new com.fasterxml.jackson.databind.ObjectMapper();
        m.enable(com.fasterxml.jackson.core.JsonParser.Feature.ALLOW_COMMENTS);
        return m.readTree(Files.readString(root.resolve("config/ablations-e3.json")));
    }

    /** Politique de gouvernance d'une variante d'E3.4 : poids mis à zéro (autres renormalisés) ou remplacés, η, ξ, λ, γ. */
    static GovernanceParameters variantParameters(JsonNode gc, double budget, JsonNode v) {
        GovernanceParameters b = parameters(gc, budget);
        double[] w = {b.wCoh(), b.wCov(), b.wStab(), b.wCost()};
        if (v.has("poids")) {
            for (int i = 0; i < 4; i++) {
                w[i] = v.path("poids").get(i).asDouble();
            }
        }
        List<String> names = List.of("coherence", "couverture", "stabilite", "cout");
        v.path("poidsZero").forEach(n -> w[names.indexOf(n.asText())] = 0);
        double sum = w[0] + w[1] + w[2] + w[3];
        for (int i = 0; i < 4; i++) {
            w[i] /= sum;
        }
        double gNom = v.path("gammaNom").asDouble(b.gammaNom());
        double gBas = v.path("gammaBas").asDouble(b.gammaBas());
        return new GovernanceParameters(w[0], w[1], w[2], 1 - w[0] - w[1] - w[2], b.budget(), v.path("etaCoh").asDouble(b.eta()),
                b.qMin(), v.path("xi").asDouble(b.xi()), gNom, gBas, b.driftDuration(), v.path("lambda").asDouble(b.lambda()),
                b.zeta(), b.phThreshold(), b.epsPlus(), b.epsMinus(), b.epsE(), b.hysteresis(), b.horizon(), b.signalWindow(),
                b.chainLength(), b.initialPosition(), b.seasonPeriod(), b.targets());
    }

    static GovernanceParameters parameters(JsonNode gc, double budget) {
        List<String> targets = new ArrayList<>();
        gc.path("cibles").forEach(n -> targets.add(n.asText()));
        JsonNode w = gc.path("poids");
        return new GovernanceParameters(w.path("coherence").asDouble(), w.path("couverture").asDouble(),
                w.path("stabilite").asDouble(), w.path("cout").asDouble(), budget, gc.path("etaCoh").asDouble(),
                gc.path("qMin").asDouble(), gc.path("xi").asDouble(), gc.path("gammaNom").asDouble(),
                gc.path("gammaBas").asDouble(), gc.path("L").asInt(), gc.path("lambda").asDouble(), gc.path("zeta").asDouble(),
                gc.path("Lambda").asDouble(), gc.path("epsPlus").asDouble(), gc.path("epsMoins").asDouble(),
                gc.path("epsE").asDouble(), gc.path("h").asInt(), gc.path("H").asInt(), gc.path("W").asInt(),
                gc.path("chaine").size(), gc.path("positionInitiale").asInt(), gc.path("periodeCapteur").asInt(), targets);
    }

    /** Révision de O^e du scénario S4 (D3-4) : ÉtudiantActif redéfini par ActiviteReguliere ; PreditARisque ⊓ Diplome ⊑ ⊥. */
    static Set<OWLAxiom>[] s4Revision() {
        OWLClass etudiant = Vocabulary.cls("Etudiant");
        OWLClass actif = Vocabulary.cls("EtudiantActif");
        OWLAxiom before = DF.getOWLEquivalentClassesAxiom(actif, DF.getOWLObjectIntersectionOf(etudiant,
                DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aActivite"), Vocabulary.cls("Activite"))));
        Set<OWLAxiom> added = new LinkedHashSet<>();
        added.add(DF.getOWLDeclarationAxiom(Vocabulary.cls("ActiviteReguliere")));
        added.add(DF.getOWLSubClassOfAxiom(Vocabulary.cls("ActiviteReguliere"), Vocabulary.cls("Activite")));
        added.add(DF.getOWLEquivalentClassesAxiom(actif, DF.getOWLObjectIntersectionOf(etudiant,
                DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aActivite"), Vocabulary.cls("ActiviteReguliere")))));
        added.add(DF.getOWLDisjointClassesAxiom(Vocabulary.cls("PreditARisque"), Vocabulary.cls("Diplome")));
        @SuppressWarnings("unchecked")
        Set<OWLAxiom>[] out = new Set[] {Set.of(before), added};
        return out;
    }

    /**
     * S4 de la génération 2 : redéfinition d'EtudiantActif seule. ActiviteReguliere est déjà dans O^e, et la disjonction de
     * PreditARisque avec Diplome est écartée (une prédiction n'est pas un fait, spec/ontologie-g2-relecture.md).
     */
    @SuppressWarnings("unchecked")
    static Set<OWLAxiom>[] s4RevisionG2() {
        Set<OWLAxiom>[] old = s4Revision();
        Set<OWLAxiom> kept = new HashSet<>();
        for (OWLAxiom a : old[1]) {
            if (a instanceof org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom) {
                kept.add(a);
            }
        }
        return new Set[] {old[0], kept};
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> run(Path root, String scenario, String method, int g, int cyclesRun) throws Exception {
        return run(root, scenario, method, g, cyclesRun, 0);
    }

    /**
     * @param replica 0 pour la campagne ; 1 pour le témoin A/A (docs/E3-criteres.md) : même graine de données, graine
     *                maîtresse des stratégies + 500 000
     */
    @SuppressWarnings("unchecked")
    static Map<String, Object> run(Path root, String scenario, String method, int g, int cyclesRun, int replica)
            throws Exception {
        ThreadMXBean cpu = ManagementFactory.getThreadMXBean();
        JsonNode config = E3Phase0DryRun.config(root);
        JsonNode gc = governanceConfig(root);
        if (G2Lots.current().o()) {
            // Lot O : concepts cibles de l'ontologie gelée (capteur et couverture).
            JsonNode overrides = g2Config(root);
            ((com.fasterxml.jackson.databind.node.ObjectNode) gc).set("cibles", overrides.path("cibles"));
            // D5-21 : sous l'ontologie v2, PreditSansSuivi n'a pas de concept cible (PreditReussite -> Diplome était un contresens).
            String targets = "v2".equals(System.getProperty("g2.ontologie")) && overrides.has("ciblesConceptsV2")
                    ? "ciblesConceptsV2" : "ciblesConcepts";
            ((com.fasterxml.jackson.databind.node.ObjectNode) gc).set("ciblesConcepts", overrides.path(targets));
        }
        List<String> order = new ArrayList<>();
        config.path("ordre").forEach(n -> order.add(n.asText()));
        long master = config.path("graineMaitresse").asLong() + 1_000_000L * g + 500_000L * replica;
        Map<String, Double> apriori = aprioriCosts(root, order);
        double budgetE3 = gc.path("budgetPart").asDouble() * apriori.values().stream().mapToDouble(Double::doubleValue).sum();
        if (G2Lots.current().g()) {
            // Lot G : coûts a priori et budget du proxy (C6-1, C6-2), fixés sur 2013 par scripts/g2_pilote.py ; ceux de la clé
            // « e3g2 » (D5-28).
            budgetE3 = lotGCosts(g2Config(root), order, apriori);
        }
        double budget = budgetE3;
        // E3.4 : variante de M4 (config/ablations-e3.json, D3-23), appliquée à la politique de gouvernance.
        JsonNode variant = method.startsWith("M") || method.startsWith("F") ? null
                : ablations(root).path("variantes").path(method);
        if (variant != null && variant.isMissingNode()) {
            throw new IllegalArgumentException("unknown method or variant " + method);
        }
        GovernanceParameters gp = variant == null ? parameters(gc, budget) : variantParameters(gc, budget, variant);
        Controller.Options variantOptions = variant == null ? Controller.Options.STANDARD : new Controller.Options(
                !variant.path("reglage").asBoolean(true), variant.path("deltaL").asBoolean(false),
                variant.path("oubliCible").asBoolean(false));
        boolean observingCounters = variant == null || variant.path("observants").asBoolean(true);
        JsonNode sc = gc.path("scenario");
        ScenarioGenerator.Params sp = new ScenarioGenerator.Params(scenario, sc.path("cStar").asInt(), sc.path("rampe").asInt(),
                sc.path("extensionnelle").asDouble(), sc.path("bruit").asDouble(), sc.path("contradictions").asDouble());

        // Données du scénario (graine de données g) et base H2 hors dépôt.
        String local = System.getenv("LOCALAPPDATA");
        // e3.home : données et bases de travail ; E4.R travaille sur des copies (règle 21).
        Path e3 = Path.of(local != null ? local : System.getProperty("java.io.tmpdir"), System.getProperty("e3.home", "cwmk-e3"));
        Path dataDir = ScenarioGenerator.dataDirectory(root.resolve("data/oulad"), e3.resolve("data"), sp, g);
        boolean dataSeeded = !(scenario.equals("S0") || scenario.equals("S4"));
        // S4 a sa propre copie de la base de S0 (mêmes données) : runs de S0 et de S4 en parallèle sans verrou H2.
        // e3.dbSuffix : copie de la base propre à un processus de la campagne (S0 et S4 sont joués par plusieurs
        // processus en parallèle ; une base H2 embarquée ne s'ouvre que dans un seul).
        // e3.seededDbPerWorker (D5-19, S13) : sous S2, une copie de la base de la graine par processus, pour jouer plusieurs conditions
        // d'une même graine en parallèle ; le lanceur la copie depuis la base construite par un premier run.
        boolean ownCopy = !dataSeeded || Boolean.getBoolean("e3.seededDbPerWorker");
        Path dbDir = e3.resolve("h2").resolve((dataSeeded ? scenario + "-g" + g : scenario.equals("S4") ? "S4-g0" : "S0-g0")
                + (ownCopy ? System.getProperty("e3.dbSuffix", "") : ""));
        OuladDatabase.Loaded loaded = OuladDatabase.openFull(dbDir, dataDir);
        List<int[]> refused = E3Abox.readRefused(dataDir.resolve(ScenarioGenerator.REFUSED));

        List<String> fixed = switch (method) {
            case "M0" -> order;
            case "M1" -> list(gc.path("M1"));
            case "M1ind" -> list(gc.path("M1ind"));
            case "M2", "M3", "M4" -> null;
            default -> method.startsWith("F") ? list(gc.path("F").get(Integer.parseInt(method.substring(1)) - 1)) : null;
        };
        if (fixed == null && !List.of("M2", "M3", "M4").contains(method) && variant == null) {
            throw new IllegalArgumentException("unknown method " + method);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        List<Map<String, Object>> cycles = new ArrayList<>();
        try (Connection c = loaded.connection()) {
            WindowFeatures data = new WindowFeatures(c);
            LearningMetamodel.Extended mm = GovernanceMetamodel.load();
            G2Lots lots = G2Lots.current();
            if (lots.any() && !GovernanceMetamodel.g2Traces()) {
                throw new IllegalStateException("les lots demandent -Dg2.traces=true");
            }
            JsonNode g2 = lots.any() ? g2Config(root) : null;
            Set<OWLAxiom> expert0 = lots.o() ? E2Oulad.expert(root, G2OntologyCheck.ontology()) : E2Oulad.expert(root);
            Repository repo = E2Oulad.repository(root, mm, expert0);
            DualOracle oracle = new DualOracle();
            List<double[]> chain = new ArrayList<>();
            gc.path("chaine").forEach(n -> chain.add(new double[] {n.get(0).asDouble(), n.get(1).asDouble(),
                    n.get(2).asDouble(), n.get(3).asDouble()}));
            int rAssert = gc.path("politiqueAssertions").path("r").asInt(1);
            // E2 génération 2 : C0 sans réinjection, C1 non filtrée, C2 par P_θ (docs/E2-criteres.md), sur les fenêtres d'E3.
            String condition = System.getProperty("g2.condition", "C2");
            boolean unfiltered = condition.equals("C1");
            ReinjectionService service = new ReinjectionService(repo, oracle, theta(chain.get(gp.initialPosition() - 1),
                    rAssert), unfiltered ? ReinjectionService.Options.unfilteredBatch()
                    : ReinjectionService.Options.standardReplacingPredictions(), E2Oulad.SCHEMA_NS);
            List<Map<String, Object>> pilot = new ArrayList<>();
            boolean pilotRun = Boolean.getBoolean("g2.pilot");
            service.useLots(lots);
            if (lots.r()) {
                // D5-23 : sous le lot R, s1 ne produit une règle à exceptions que si sa borne de Wilson atteint le seuil de validité du
                // lot D ; produite en dessous, elle serait invalidée par construction. Écrit avec les paramètres de la stratégie.
                double threshold = g2.path("seuilValidite").asDouble(gp.qMin());
                for (String id : order) {
                    if (config.path(id).path("base").asText().equals("s1")) {
                        ((com.fasterxml.jackson.databind.node.ObjectNode) config.path(id)).put("seuilValidite", threshold);
                    }
                }
            }
            Map<String, EObject> models = E3Phase0DryRun.describe(service, config, order);
            Map<String, Set<Family>> families = new LinkedHashMap<>();
            for (String id : order) {
                Set<Family> f = new HashSet<>();
                config.path(id).path("description").path("produces").forEach(n -> {
                    for (Family x : Family.values()) {
                        if (x.literal().equals(n.asText())) {
                            f.add(x);
                        }
                    }
                });
                if (lots.r() && config.path(id).path("base").asText().equals("s1")) {
                    // D5-21 : sous le lot R, s1 produit aussi des règles à exceptions (famille statistique, C5-11). Sans cela, aucun
                    // cycle n'est observant pour elles : leur stabilité reste nulle et elles ne peuvent jamais être confirmées.
                    f.add(Family.STATISTICAL);
                }
                families.put(id, f);
            }
            Map<String, String> bases = new LinkedHashMap<>();
            order.forEach(id -> bases.put(id, config.path(id).path("base").asText(id)));
            if (observingCounters) {
                service.enableObservingCycles(families, bases);
            }

            // Politique de gouvernance, catalogue et chaîne écrits une fois dans le référentiel (règle 14).
            GovernanceStore store = new GovernanceStore(repo.objects(), repo.resource());
            List<Controller.Strategy> catalogue = order.stream().map(id -> new Controller.Strategy(id, apriori.get(id))).toList();
            List<GovernanceStore.PolicyParams> chainP = chain.stream().map(x -> new GovernanceStore.PolicyParams(null, x[0],
                    x[1], (int) x[2], (int) x[3])).toList();
            double[] nominal = chain.get(gp.initialPosition() - 1);
            store.setup(gp, catalogue, models, chainP, List.of(new GovernanceStore.PolicyParams("assertion", nominal[0],
                    nominal[1], rAssert, (int) nominal[3])));
            Controller controller = method.equals("M4") ? new Controller(gp, catalogue)
                    : variant != null ? new Controller(gp, catalogue, mg.univfianar.these.cwmk.governance.ThresholdRule.Variant.STANDARD,
                    Controller.Mode.ONTOLOGICAL, variantOptions)
                    : method.equals("M3") ? new Controller(gp, catalogue, mg.univfianar.these.cwmk.governance.ThresholdRule.Variant.STANDARD,
                    Controller.Mode.STATISTICAL) : null;
            // M2 : sous-ensemble tiré uniformément parmi ceux qui respectent B (coûts a priori), graine journalisée.
            List<List<String>> feasible = new ArrayList<>();
            java.util.Random m2 = new java.util.Random(20261101L + g);
            if (method.equals("M2")) {
                for (int mask = 1; mask < (1 << order.size()); mask++) {
                    List<String> subset = new ArrayList<>();
                    double sum = 0;
                    for (int i = 0; i < order.size(); i++) {
                        if ((mask & (1 << i)) != 0) {
                            subset.add(order.get(i));
                            sum += apriori.get(order.get(i));
                        }
                    }
                    if (sum <= budget) {
                        feasible.add(subset);
                    }
                }
                fixed = feasible.get(m2.nextInt(feasible.size()));
            }
            // Option d'E4 : ajouts B1 à B8 de docs/E4-criteres.md, sans effet sur les décisions.
            boolean audit = GovernanceMetamodel.auditTraces();
            int auditK = Integer.getInteger("e4.attributions", 5);
            List<Object[]> explanations = new ArrayList<>();
            if (audit) {
                store.setupAudit(gp, bases, method.equals("M3") ? "statistical" : controller != null ? "ontological" : "none",
                        variantOptions, observingCounters);
            }
            int validityDelay = g2 == null ? 3 : g2.path("delai").asInt(3);
            double validityThreshold = g2 == null ? gp.qMin() : g2.path("seuilValidite").asDouble(gp.qMin());
            double validityShare = lots.v() ? g2.path("w_val").asDouble() : 0;
            double[] costCoefficients = costCoefficients(g2, lots.g());
            Map<String, Double> qMinFamily = new HashMap<>();
            if (lots.q()) {
                g2.path("qMinParFamille").fields().forEachRemaining(x -> qMinFamily.put(x.getKey(), x.getValue().asDouble()));
            }
            if (GovernanceMetamodel.g2Traces()) {
                store.setupG2(validityDelay, validityShare, costCoefficients, lots.q() ? familyPolicies(g2, chain, rAssert, lots.r()) : List.of(),
                        qMinFamily);
                if (lots.r() && !lots.q()) {
                    store.setupStrictLogical(strictLogicalPolicies(chain)); // D5-25 : ablation « sans Q » d'E3G2
                }
                store.recordValidityThreshold(validityThreshold); // D5-22 : seuil de validité des lots D et V
                store.recordLots(lots.active()); // D5-32 (MM-11) : lots actifs du run
                traceProduces(models, config, order, lots.r()); // D5-34 : MLModel.produces conforme à ce qui est appliqué
                writeFeatureMappings(repo, models, config, order, gc);
            }
            if (controller != null && lots.v()) {
                controller.useValidity(validityShare);
            }
            if (controller != null && lots.g()) {
                controller.useMaintenance();
            }
            Map<Integer, Map<String, Set<String>>> retainedByCycle = new TreeMap<>();
            DeferredValidator deferred = !lots.v() ? null : new DeferredValidator(new ValidityEvaluator(data, config, validityThreshold, 0.05, (s, u) -> {
                List<String> pres = WindowFeatures.PRESENTATIONS.subList(0, WindowFeatures.PRESENTATIONS.indexOf(u.presentation()) + 1);
                return runStrategy(s, config, u, c, data, repo, repo.expert(), master + 1000L * u.t() + order.indexOf(s),
                        new WindowedOuladView(c, data, u.presentation(), u.window()), pres);
            }), data, validityDelay);
            EObject kappa1 = store.recordConfiguration(1, controller != null ? controller.currentStrategies() : fixed, gp.initialPosition());
            if (!acquiredVariables(lots) && lots.b()) {
                // D5-63 (B3) : la condition sansVar est lisible dans le référentiel seul (règle 23).
                repo.tag(kappa1, Repository.TAG_PREFIX + "sansVariablesAcquises", "true");
            }

            E3Abox aboxes = new E3Abox(c, data, refused);
            G2Abox g2Aboxes = lots.o() ? new G2Abox(c, data, aboxes) : null;
            List<String> extraTargets = new ArrayList<>(gp.targets());
            extraTargets.removeAll(E3Sensor.TARGETS.keySet());
            E3Sensor sensor = new E3Sensor(extraTargets);
            DriftDetector shadow = new DriftDetector(gp.zeta(), gp.phThreshold(), gp.seasonPeriod());
            Set<OWLClass> expertUnsat = oracle.analyse(expert0).unsatisfiable();
            List<PolicyEvaluator.Transition> transitions = new ArrayList<>();
            Map<Integer, Set<String>> confirmedAt = new TreeMap<>();
            Map<String, Map<Integer, String>> statusHistory = new HashMap<>();
            Map<Integer, List<String>> selected = new TreeMap<>();
            Map<String, Set<String>> retainedBefore = new HashMap<>();
            // E3.8a (D3-26) : critères et qualité moyenne de chaque stratégie exécutée, recalculés par Criteria sur les
            // observations du cycle (prop. 6.3 (iii)), et classes retenues, dont la validité future est évaluée après le run.
            boolean e38a = Boolean.getBoolean("e3.e38a");
            Map<String, Set<String>> e38Previous = new HashMap<>();
            Map<Integer, Map<String, Set<String>>> e38Retained = new TreeMap<>();
            long[] totals = new long[4];
            double[] seconds = new double[4];
            int conflictsTotal = 0;
            int candidatesTotal = 0;
            JsonNode targetConcepts = gc.path("ciblesConcepts");
            JsonNode targetTables = gc.path("ciblesTables");

            Map<String, Integer> confirmedSince = new HashMap<>();
            for (Cycle cy : WindowFeatures.cycles().subList(0, cyclesRun)) {
                int t = cy.t();
                Map<String, Object> cyc = new LinkedHashMap<>();
                cyc.put("cycle", t);
                cyc.put("presentation", cy.presentation());
                cyc.put("window", cy.window());
                // S4 : révision de O^e par l'expert à c*, avant le cycle (ChangeRequest acceptée) ; capteur recommencé.
                if (scenario.equals("S4") && t == sp.cStar()) {
                    Set<OWLAxiom>[] rev = lots.o() ? s4RevisionG2() : s4Revision();
                    repo.reviseExpert(rev[0], rev[1]);
                    EObject cr = repo.objects().create("WarehouseOperation::ChangeRequest", "S4-c" + t);
                    CwmObjects.set(cr, "changeDescription", "Redéfinition d'EtudiantActif (ActiviteReguliere) ; PreditARisque ⊓ Diplome ⊑ ⊥");
                    CwmObjects.set(cr, "changeReason", "scénario S4 (spec/scenarios-derive.md, D3-4)");
                    CwmObjects.set(cr, "status", "accepted");
                    CwmObjects.set(cr, "completed", Boolean.TRUE);
                    CwmObjects.add(cr, "modelElement", repo.expertOntology());
                    repo.resource().getContents().add(cr);
                    if (GovernanceMetamodel.g2Traces()) {
                        EObject revision = repo.objects().create("Reinjection::OntologyRevision", "revision-c" + t);
                        CwmObjects.set(revision, "cycle", t);
                        CwmObjects.set(revision, "request", cr);
                        repo.resource().getContents().add(revision);
                    }
                    if (controller != null) {
                        controller.restartSensor();
                    }
                    shadow.restart();
                    cyc.put("expertRevision", "S4");
                }
                Set<OWLAxiom> expert = repo.expert();

                // 1. κ_t lue dans le référentiel.
                GovernanceStore.Configuration kappa = GovernanceStore.read(repo.resource(), t);
                GovernanceStore.PolicyParams def = kappa.policies().get(0);
                service.useTheta(new Theta(def.reject(), def.accept(), def.r(), rAssert, def.w(),
                        unfiltered ? Set.of(Theta.ALL) : Set.of(), 0.05));
                List<EObject> policies = (List<EObject>) CwmObjects.get(store.configuration(t), "policies");
                if (lots.q()) {
                    // C6-3 : seuils lus dans κ_t (règle 14) ; chaque décision désigne la politique de sa famille (A10).
                    Map<String, double[]> thresholds = new HashMap<>();
                    Map<String, EObject> byFamily = new HashMap<>();
                    for (int i = 1; i < policies.size(); i++) {
                        GovernanceStore.PolicyParams pp = kappa.policies().get(i);
                        thresholds.put(pp.family(), new double[] {pp.reject(), pp.accept()});
                        byFamily.put(pp.family(), policies.get(i));
                    }
                    service.useFamilyThresholds(thresholds);
                    repo.useDecisionPolicy(k -> byFamily.get(k.level() == Level.ABOX ? "assertion" : k.family().literal()));
                } else {
                    // D5-25 : sous le lot R sans le lot Q, κ_t porte aussi la politique logique de C5-11 ; la décision d'un objet
                    // logique la désigne. Sans elle (hors lot R, ou sans g2.traces), rien ne change.
                    EObject strictLogical = null;
                    for (int i = 1; i < policies.size(); i++) {
                        if ("logical".equals(kappa.policies().get(i).family())) {
                            strictLogical = policies.get(i);
                        }
                    }
                    EObject logical = strictLogical;
                    repo.useDecisionPolicy(k -> k.level() == Level.ABOX ? policies.get(1)
                            : logical != null && k.family() == Family.LOGICAL ? logical : policies.get(0));
                }
                List<String> executed = kappa.strategies();
                selected.put(t, executed);
                cyc.put("configuration", RunMetadata.ordered("strategies", executed, "policy", def));

                // 2. Stratégies de S_t.
                List<String> presentations = WindowFeatures.PRESENTATIONS.subList(0,
                        WindowFeatures.PRESENTATIONS.indexOf(cy.presentation()) + 1);
                WindowedOuladView view = new WindowedOuladView(c, data, cy.presentation(), cy.window());
                List<Candidate> candidates = new ArrayList<>();
                Map<String, Map<String, Object>> perStrategy = new LinkedHashMap<>();
                // E3.7 (prop. 6.8) : appels au raisonneur et durées par étape du cycle, sans effet sur le run.
                long stepCalls0 = oracle.reasonerCalls();
                long stepReal0 = sensor.realizations();
                Map<String, S6WindowedForest> forests = new HashMap<>();
                Map<String, java.util.function.Predicate<WindowFeatures.WindowInscription>> activeRules = acquiredVariables(lots)
                        ? activeRules(service) : Map.of();
                for (String id : executed) {
                    long c0 = cpu.getCurrentThreadCpuTime();
                    List<Candidate> produced = runStrategy(id, config, cy, c, data, repo, expert, master + 1000L * t
                            + order.indexOf(id), view, presentations, forests, activeRules);
                    double learning = (cpu.getCurrentThreadCpuTime() - c0) / 1e9;
                    seconds[0] += learning;
                    candidates.addAll(produced);
                    perStrategy.put(id, RunMetadata.ordered("candidates", produced.size(), "learningCpuSeconds", learning));
                }

                // 3. Algorithme 1.
                Set<OWLAxiom> abox = lots.o() ? g2Aboxes.of(cy) : aboxes.of(cy);
                DataState state = new DataState() {
                    @Override
                    public Set<OWLAxiom> abox() {
                        return abox;
                    }

                    @Override
                    public double refusedRatio(KnowledgeObject k) {
                        return 0;
                    }
                };
                if (lots.d()) {
                    // C5-13 : validité des règles confirmées sur les fenêtres étiquetées depuis leur confirmation, jusqu'à t − 1.
                    // D5-21 : même garde que le lot V ; une lecture au-delà du cycle t − 1 lève une exception (règles 11 et 16).
                    data.limitReads(t - 1);
                    Map<String, double[]> validityOfRules;
                    try {
                        validityOfRules = ruleValidity(service, data, t, confirmedSince);
                    } finally {
                        data.limitReads(Integer.MAX_VALUE);
                    }
                    Map<String, Double> known = new TreeMap<>();
                    Set<String> invalid = new TreeSet<>();
                    for (Map.Entry<String, double[]> e : validityOfRules.entrySet()) {
                        if (e.getValue()[1] >= RULE_VALIDITY_MIN_COVER) {
                            known.put(e.getKey(), e.getValue()[0]);
                            if (t - confirmedSince.get(e.getKey()) >= validityDelay && e.getValue()[0] < validityThreshold) {
                                invalid.add(e.getKey());
                            }
                        }
                    }
                    service.useValidity(known);
                    service.invalidate(invalid);
                    cyc.put("validationRegles", RunMetadata.ordered("evaluees", known, "invalidees", invalid));
                    if (GovernanceMetamodel.g2Traces()) {
                        // D5-22 : validité de chaque règle évaluée, effectif compris, dans le référentiel (rejeu de C5-12 et C5-13).
                        for (Map.Entry<String, double[]> e : validityOfRules.entrySet()) {
                            EObject ev = repo.objects().create("Reinjection::RuleValidityEvaluation", "validite-" + e.getKey() + "@" + t);
                            CwmObjects.set(ev, "cycle", t);
                            CwmObjects.set(ev, "knowledge", service.objects().get(e.getKey()).unit());
                            CwmObjects.set(ev, "confirmedSince", confirmedSince.get(e.getKey()));
                            CwmObjects.set(ev, "coveredCount", (int) e.getValue()[1]);
                            CwmObjects.set(ev, "validity", (float) e.getValue()[0]);
                            repo.resource().getContents().add(ev);
                        }
                    }
                }
                Map<String, Status> before = new HashMap<>();
                service.objects().forEach((id, k) -> before.put(id, k.status()));
                long strategyCalls = oracle.reasonerCalls() - stepCalls0;
                long strategyRealizations = sensor.realizations() - stepReal0;
                int quarantineBefore = (int) before.values().stream().filter(x -> x == Status.TENTATIVE).count();
                long just0 = oracle.justifications();
                long justCalls0 = oracle.justificationCalls();
                long calls0 = oracle.reasonerCalls();
                long r0 = System.nanoTime();
                ReinjectionService.CycleReport report = service.runCycle(t, condition.equals("C0") ? List.of() : candidates, state,
                        new HashSet<>(executed));
                if (pilotRun) {
                    for (ReinjectionService.Outcome o : report.outcomes()) {
                        Candidate cand = candidates.stream().filter(x -> x.id().equals(o.candidate())).findFirst().orElse(null);
                        if (cand != null) {
                            pilot.add(RunMetadata.ordered("cycle", t, "candidate", cand.id(), "strategy", cand.strategy(), "family", familyOf(cand),
                                    "quality", cand.quality(), "kind", o.kind(), "object", o.object(), "reason",
                                    o.reason() == null ? null : o.reason().literal()));
                        }
                    }
                }
                double reinjectionSeconds = (System.nanoTime() - r0) / 1e9;
                seconds[1] += reinjectionSeconds;
                totals[0] += oracle.reasonerCalls() - calls0;
                long reinjectionCalls = oracle.reasonerCalls() - calls0;
                long justifications = oracle.justifications() - just0;
                long justificationCalls = oracle.justificationCalls() - justCalls0;
                Map<String, long[]> cost = service.cycleCost();
                if (audit) {
                    // B8 : prédictions confirmées de ce cycle ; TreeSHAP après l'algorithme 1, sans tirage.
                    for (ReinjectionService.Outcome o : report.outcomes()) {
                        KnowledgeObject k = o.object() == null ? null : service.objects().get(o.object());
                        if (k != null && k.status() == Status.CONFIRMED && forests.containsKey(k.strategy())) {
                            explanations.add(new Object[] {k.id(), forests.get(k.strategy()).explain(t, auditK)});
                        }
                    }
                }
                Set<String> replaced = report.events().stream().filter(e -> e.startsWith("remplacée("))
                        .map(e -> e.substring("remplacée(".length(), e.indexOf(')'))).collect(Collectors.toSet());
                for (EObject d : repo.roots("ReinjectionDecision")) {
                    if (Integer.valueOf(t).equals(CwmObjects.get(d, "cycle"))) {
                        EObject unit = (EObject) CwmObjects.get(d, "knowledge");
                        for (KnowledgeObject k : service.objects().values()) {
                            if (k.unit() == unit) {
                                String reason = String.valueOf(CwmObjects.get(d, "reason"));
                                Status was = before.get(k.id());
                                if (was != k.status()) {
                                    transitions.add(new PolicyEvaluator.Transition(k.id(), t,
                                            was == null ? null : was.literal(), k.status().literal(), reason,
                                            replaced.contains(k.id())));
                                }
                            }
                        }
                    }
                }
                Set<String> confirmed = new TreeSet<>();
                for (KnowledgeObject k : service.objects().values()) {
                    statusHistory.computeIfAbsent(k.id(), x -> new HashMap<>()).put(t, k.status().literal());
                    if (k.status() == Status.CONFIRMED) {
                        confirmed.add(k.id());
                    }
                }
                confirmedAt.put(t, confirmed);

                // Observations des stratégies exécutées (section 6.2.4), lues dans les décisions du cycle.
                Map<String, Candidate> byId = new HashMap<>();
                candidates.forEach(x -> byId.put(x.id(), x));
                Map<String, List<Observation.CandidateRecord>> records = new LinkedHashMap<>();
                executed.forEach(s -> records.put(s, new ArrayList<>()));
                for (ReinjectionService.Outcome o : report.outcomes()) {
                    Candidate cand = byId.get(o.candidate());
                    if (cand == null) {
                        continue;
                    }
                    String cls = o.object() != null ? o.object() : "redondant:" + cand.content();
                    String reason = o.reason() == null ? null : o.reason().literal();
                    records.computeIfAbsent(cand.strategy(), x -> new ArrayList<>()).add(Observation.fromDecision(
                            o.candidate(), reason, false, cand.quality(), cls,
                            concepts(cand, gp.targets(), targetConcepts, targetTables)));
                }
                Map<String, Observation> observations = new LinkedHashMap<>();
                for (String s : executed) {
                    long calls = cost.getOrDefault(s, new long[2])[0];
                    double observedCost = lots.g() ? proxyCost(s, config, t, data, service.candidateWork().getOrDefault(s, new long[2]), costCoefficients, g2) : calls;
                    Observation obs = !lots.q() ? Observation.fromRecords(records.get(s), gp.qMin(), observedCost)
                            : Observation.fromRecords(records.get(s), r -> qMinFamily.getOrDefault(familyOf(byId.get(r.candidate())), gp.qMin()), observedCost);
                    observations.put(s, obs);
                    conflictsTotal += obs.conflicts();
                    candidatesTotal += obs.candidates();
                    Map<String, Object> m = perStrategy.get(s);
                    m.put("reasonerCalls", calls);
                    if (GovernanceMetamodel.g2Traces()) {
                        long[] work = service.candidateWork().getOrDefault(s, new long[2]);
                        m.put("reinjectionNanos", cost.getOrDefault(s, new long[2])[1]);
                        m.put("testsRequested", work[0]);
                        m.put("justifications", work[1]);
                    }
                    m.put("conflicts", obs.conflicts());
                    m.put("retainedClasses", obs.retainedClasses().size());
                    m.put("retainedConcepts", new TreeSet<>(obs.retainedConcepts()));
                }
                cyc.put("strategies", perStrategy);
                if (GovernanceMetamodel.g2Traces() && cy.lastWindow()) {
                    // K2-temps : état SQL en fin de présentation, rejoué sur PostgreSQL après la campagne ; sans effet sur le run.
                    cyc.put("sqlState", mg.univfianar.these.cwmk.experiments.e2.E24Structures.collect(repo).describe());
                    cyc.put("appliedStatistics", service.objects().values().stream()
                            .filter(k -> k.status() == Status.CONFIRMED && k.isStatistical())
                            .map(k -> RunMetadata.ordered("quantity", k.statistic().quantity(), "kind", k.statistic().kind())).toList());
                }
                if (GovernanceMetamodel.g2Traces()) {
                    long[] maintenanceWork = service.maintenanceWork();
                    cyc.put("maintenance", RunMetadata.ordered("tests", maintenanceWork[0], "justifications", maintenanceWork[1]));
                    cyc.put("inscriptions", data.of(cy.presentation(), cy.window()).size());
                }
                cyc.put("reinjection", RunMetadata.ordered("confirmations", report.confirmations(), "retirements",
                        report.retirements(), "newObjects", report.newObjects(), "reobservations", report.reobservations(),
                        "replacements", replaced.size()));
                for (KnowledgeObject k : service.objects().values()) {
                    if (k.status() == Status.CONFIRMED) {
                        confirmedSince.putIfAbsent(k.id(), t);
                    } else {
                        confirmedSince.remove(k.id());
                    }
                }
                if (GovernanceMetamodel.g2Traces()) {
                    // S9 : taux de lots de prédictions confirmés au cycle de leur production ; arbitrages (C5-12) et réparations (C5-14).
                    List<String> produced = candidates.stream().filter(x -> x.level() == Level.ABOX).map(Candidate::id).sorted().toList();
                    long kept = produced.stream().map(service.objects()::get).filter(k -> k != null && k.status() == Status.CONFIRMED).count();
                    int[] ar = service.arbitrationsAndRepairs();
                    cyc.put("predictions", RunMetadata.ordered("produites", produced.size(), "confirmees", kept,
                            "arbitragesCumules", ar[0], "reparationsCumulees", ar[1]));
                }

                // Capteur sur O^e ∪ A^e(D⁺_t).
                Set<OWLAxiom> plus = lots.o() ? abox : aboxes.plus(cy);
                long sensorCalls0 = oracle.reasonerCalls();
                long sensorReal0 = sensor.realizations();
                E3Sensor.Reading reading = sensor.read(expert, plus);
                long sensorOracleCalls = oracle.reasonerCalls() - sensorCalls0;
                long sensorRealizations = sensor.realizations() - sensorReal0;
                seconds[2] += reading.seconds();
                Map<String, Double> values = new LinkedHashMap<>();
                reading.proportions().forEach((k, v) -> values.put("pi:" + k, v));
                reading.novelty().forEach((k, v) -> values.put("nu:" + k, v));
                cyc.put("sensor", values);
                Set<String> shadowAlarms = shadow.update(values);
                if (e38a) {
                    Map<String, Double> omega = new LinkedHashMap<>();
                    for (String target : gp.targets()) {
                        omega.put(target, 1 + gp.lambda() * (shadowAlarms.contains("pi:" + target) ? 1 : 0));
                    }
                    Map<String, Object> crit = new LinkedHashMap<>();
                    Map<String, Set<String>> retainedNow = new LinkedHashMap<>();
                    for (String s : executed) {
                        Observation obs = observations.get(s);
                        mg.univfianar.these.cwmk.governance.Criteria.Values v = mg.univfianar.these.cwmk.governance.Criteria
                                .evaluate(gp, obs, e38Previous.get(s), omega);
                        crit.put(s, RunMetadata.ordered("coherence", v.coherence(), "coverage", v.coverage(), "stability",
                                v.stability(), "cost", v.cost(), "utility", v.utility(), "meanQuality", obs.meanQuality(),
                                "retained", obs.retainedClasses().size()));
                        e38Previous.put(s, obs.retainedClasses());
                        retainedNow.put(s, obs.retainedClasses());
                    }
                    e38Retained.put(t, retainedNow);
                    cyc.put("e38a", RunMetadata.ordered("criteria", crit));
                }
                cyc.put("sensorAlarms", shadowAlarms);

                // Indicateurs de la politique (définition 6.10).
                int quarantine = (int) service.objects().values().stream().filter(k -> k.status() == Status.TENTATIVE).count();
                int horizonD = lots.c() ? gp.horizon() + chain.stream().mapToInt(x -> (int) x[3]).max().orElse(0) : gp.horizon();
                double d = PolicyEvaluator.prematureConfirmationRate(transitions, t, horizonD);
                double e = PolicyEvaluator.expirationRate(transitions, t);
                Map<String, Double> indicators = new LinkedHashMap<>();
                values.forEach((k, v) -> indicators.put(k.startsWith("pi:") ? "domain:proportion:" + k.substring(3)
                        : "domain:novelty:" + k.substring(3), v));
                PolicyEvaluator.indicators(transitions, t, horizonD, quarantine)
                        .forEach((k, v) -> indicators.put("policy:" + k, v));
                Map<String, Set<String>> retainedNow2 = new LinkedHashMap<>();
                observations.forEach((s, o) -> retainedNow2.put(s, o.retainedClasses()));
                retainedByCycle.put(t, retainedNow2);
                Map<String, double[]> validityNow = new LinkedHashMap<>();
                if (deferred != null && t > validityDelay) {
                    // Garde (règles 11 et 16) : toute lecture au-delà de t − 1 lève une exception.
                    data.limitReads(t - 1);
                    validityNow = deferred.evaluate(t, retainedByCycle.get(t - validityDelay), service.objects());
                    data.limitReads(Integer.MAX_VALUE);
                }
                if (lots.g()) {
                    long[] work = service.maintenanceWork();
                    indicators.put("policy:maintenanceCost", costCoefficients[1] * work[0] + costCoefficients[2] * work[1]);
                }
                cyc.put("policyIndicators", RunMetadata.ordered("d", d, "e", e, "quarantine", quarantine));

                // 4. Décision.
                long govCalls0 = oracle.reasonerCalls();
                long govReal0 = sensor.realizations();
                long g0 = System.nanoTime();
                if (controller != null) {
                    if (lots.v()) {
                        Map<String, Double> received = new LinkedHashMap<>();
                        validityNow.forEach((s, v) -> received.put(s, v[2]));
                        controller.observeValidity(received);
                    }
                    if (lots.g()) {
                        controller.observeMaintenance(indicators.get("policy:maintenanceCost"));
                    }
                    Controller.Decision decision = controller.decide(observations, values, d, e);
                    Map<String, Double> observedCosts = new LinkedHashMap<>();
                    observations.forEach((s, o) -> observedCosts.put(s, o.cost()));
                    if (GovernanceMetamodel.g2Traces()) {
                        // D5-22 (S1) : chaque série du capteur désigne son concept ; l'audit ne lit plus le nom de l'indicateur.
                        Set<String> concepts = new java.util.TreeSet<>();
                        values.keySet().forEach(x -> concepts.add(x.substring(3)));
                        store.seriesConcepts(concepts);
                    }
                    EObject governanceDecision = store.recordDecision(decision, indicators, observedCosts);
                    if (GovernanceMetamodel.g2Traces()) {
                        Map<String, List<EObject>> backgroundUnits = new HashMap<>();
                        for (Candidate cand : candidates) {
                            for (String id : cand.background()) {
                                KnowledgeObject k = service.objects().get(id);
                                if (k != null) {
                                    backgroundUnits.computeIfAbsent(cand.strategy(), x -> new ArrayList<>()).add(k.unit());
                                }
                            }
                        }
                        Map<String, List<EObject>> evidence = new HashMap<>();
                        for (EObject dec : repo.roots("ReinjectionDecision")) {
                            if (Integer.valueOf(t).equals(CwmObjects.get(dec, "cycle"))) {
                                EObject unit = (EObject) CwmObjects.get(dec, "knowledge");
                                service.objects().values().stream().filter(k -> k.unit() == unit).findFirst()
                                        .ifPresent(k -> evidence.computeIfAbsent(k.strategy(), x -> new ArrayList<>()).add(dec));
                            }
                        }
                        store.recordG2(governanceDecision, decision, validityDelay, validityNow, controller.validityStatistics(),
                                backgroundUnits, evidence);
                    }
                    cyc.put("governance", RunMetadata.ordered("alarm", decision.alarm(), "alarmedSeries",
                            decision.alarmedSeries(), "gamma", decision.gamma(), "next", decision.next(),
                            "position", decision.position(), "nextPosition", decision.nextPosition(), "rule", decision.rule(),
                            "evaluations", decision.evaluations(), "scores", decision.scores()));
                } else {
                    if (method.equals("M2")) {
                        fixed = feasible.get(m2.nextInt(feasible.size()));
                    }
                    store.recordConfiguration(t + 1, fixed, gp.initialPosition());
                }
                double governanceSeconds = (System.nanoTime() - g0) / 1e9;
                seconds[3] += governanceSeconds;
                long governanceCalls = oracle.reasonerCalls() - govCalls0 + sensor.realizations() - govReal0;
                long evalCalls0 = oracle.reasonerCalls();

                // Évaluation du cycle (indépendante du contrôleur) : Q1 et Q6.
                Set<OWLAxiom> act = service.active();
                DualOracle.Analysis a = oracle.analyse(act);
                Set<String> newUnsat = a.unsatisfiable().stream().filter(x -> !expertUnsat.contains(x))
                        .map(x -> x.getIRI().toString()).collect(Collectors.toCollection(TreeSet::new));
                cyc.put("Q1", RunMetadata.ordered("consistent", a.consistent(), "newlyUnsatisfiable", newUnsat,
                        "disagreement", a.disagreement()));
                cyc.put("Q6", q6(act, abox, data, cy, service));
                cyc.put("size", RunMetadata.ordered("activeAxioms", act.size(), "objects", service.objects().size(),
                        "confirmed", confirmed.size(), "tentative", quarantine));
                cyc.put("e37", RunMetadata.ordered("candidates", candidates.size(), "quarantineBefore", quarantineBefore,
                        "strategyCalls", strategyCalls + strategyRealizations, "reinjectionCalls", reinjectionCalls,
                        "unattributedReinjectionCalls", cost.getOrDefault("?", new long[2])[0],
                        "justifications", justifications, "justificationCalls", justificationCalls,
                        "sensorRealizations", sensorRealizations, "sensorOracleCalls", sensorOracleCalls,
                        "governanceCalls", governanceCalls, "evaluationCalls", oracle.reasonerCalls() - evalCalls0,
                        "reinjectionSeconds", reinjectionSeconds, "sensorSeconds", reading.seconds(),
                        "governanceSeconds", governanceSeconds));
                cycles.add(cyc);
                System.out.printf("[E3 run] %s %s g%d cycle %d : S_t=%s, %d candidats, conf %d, quar %d, capteur %s%n",
                        scenario, method, g, t, executed, candidates.size(), confirmed.size(), quarantine, shadowAlarms);
            }

            // Évaluation après le run : Q2, Q3, Q4, Q5, détection.
            ValidityEvaluator validity = new ValidityEvaluator(data, config, validityThreshold, 0.05, (s, u) -> {
                List<String> pres = WindowFeatures.PRESENTATIONS.subList(0, WindowFeatures.PRESENTATIONS.indexOf(u.presentation()) + 1);
                return runStrategy(s, config, u, c, data, repo, repo.expert(), master + 1000L * u.t() + order.indexOf(s),
                        new WindowedOuladView(c, data, u.presentation(), u.window()), pres);
            });
            int horizon = gc.path("Q4horizon").asInt(2);
            if (GovernanceMetamodel.g2Traces()) {
                out.put("consistencyByReasoner", oracle.consistencyByReasoner());
                out.put("openlletTimeouts", oracle.openlletTimeouts());
            }
            if (pilotRun) {
                // Pilote : validité de chaque objet sur les fenêtres suivantes de 2013 (réglage du lot Q).
                for (Map<String, Object> row : pilot) {
                    KnowledgeObject k = row.get("object") == null ? null : service.objects().get((String) row.get("object"));
                    if (k != null && k.level() == Level.ABOX) {
                        int[] h = new DeferredValidator(validity, data, 3).assertions(k, (Integer) row.get("cycle"));
                        row.put("assertions", h[0]);
                        row.put("assertionsCorrect", h[1]);
                    } else if (k != null) {
                        row.put("valid", validity.valid(k, (Integer) row.get("cycle"), horizon));
                        // Pouvoir discriminant de la règle de validité : autres seuils de précision, mesurés seulement.
                        for (double threshold : new double[] {0.6, 0.66, 0.7}) {
                            row.put("valid" + Math.round(threshold * 100), strict(threshold, data, config, c, repo, master, order)
                                    .valid(k, (Integer) row.get("cycle"), horizon));
                        }
                    }
                }
                out.put("g2Pilot", pilot);
            }
            Map<String, Object> q4 = new LinkedHashMap<>();
            int validTotal = 0;
            int evaluatedTotal = 0;
            Map<String, int[]> byKind = new TreeMap<>();
            double[] assertions = new double[2];
            for (int t = 1; t <= cyclesRun; t++) {
                int valid = 0;
                int evaluated = 0;
                for (String id : confirmedAt.get(t)) {
                    KnowledgeObject k = service.objects().get(id);
                    ValidityEvaluator.Kind kind = ValidityEvaluator.kind(k);
                    if (kind == ValidityEvaluator.Kind.ASSERTIONS) {
                        if (k.firstCycle() == t) {
                            double[] h = validity.assertionHits(k);
                            assertions[0] += h[0];
                            assertions[1] += h[1];
                        }
                        continue;
                    }
                    Boolean v = validity.valid(k, t, horizon);
                    if (v == null) {
                        continue;
                    }
                    evaluated++;
                    valid += v ? 1 : 0;
                    int[] bk = byKind.computeIfAbsent(kind.name(), x -> new int[2]);
                    bk[0] += v ? 1 : 0;
                    bk[1]++;
                }
                validTotal += valid;
                evaluatedTotal += evaluated;
                q4.put(String.valueOf(t), RunMetadata.ordered("valid", valid, "evaluated", evaluated,
                        "value", evaluated == 0 ? null : (double) valid / evaluated));
            }
            // E3.8a : V(s, t), part des classes retenues valides sur t+1 … t+horizon (règle de Q4 ; prédictions et
            // correspondances non évaluées), sur tous les retenus et sur les seuls confirmés au cycle t.
            for (Map.Entry<Integer, Map<String, Set<String>>> e : e38Retained.entrySet()) {
                int t = e.getKey();
                Map<String, Object> perS = new LinkedHashMap<>();
                for (Map.Entry<String, Set<String>> r : e.getValue().entrySet()) {
                    int[] all = new int[2];
                    int[] conf = new int[2];
                    int notEvaluable = 0;
                    for (String id : r.getValue()) {
                        KnowledgeObject k = service.objects().get(id);
                        ValidityEvaluator.Kind kind = k == null ? null : ValidityEvaluator.kind(k);
                        Boolean v = kind == null || kind == ValidityEvaluator.Kind.ASSERTIONS
                                || kind == ValidityEvaluator.Kind.CORRESPONDENCE ? null : validity.valid(k, t, horizon);
                        if (v == null) {
                            notEvaluable++;
                            continue;
                        }
                        all[0] += v ? 1 : 0;
                        all[1]++;
                        if (confirmedAt.get(t).contains(id)) {
                            conf[0] += v ? 1 : 0;
                            conf[1]++;
                        }
                    }
                    perS.put(r.getKey(), RunMetadata.ordered("valid", all[0], "evaluated", all[1], "validConfirmed", conf[0],
                            "evaluatedConfirmed", conf[1], "notEvaluable", notEvaluable));
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> slot = (Map<String, Object>) cycles.get(t - 1).get("e38a");
                slot.put("validity", perS);
            }
            Map<String, Object> kinds = new TreeMap<>();
            byKind.forEach((k, v) -> kinds.put(k, RunMetadata.ordered("valid", v[0], "evaluated", v[1])));

            // Q3 : stabilité de l'ensemble des objets confirmés (hors assertions), rétrogradations, battements.
            double jaccardSum = 0;
            int pairs = 0;
            for (int t = 2; t <= cyclesRun; t++) {
                Set<String> a0 = nonAssertions(confirmedAt.get(t - 1), service);
                Set<String> a1 = nonAssertions(confirmedAt.get(t), service);
                Set<String> inter = new HashSet<>(a0);
                inter.retainAll(a1);
                Set<String> union = new HashSet<>(a0);
                union.addAll(a1);
                if (!union.isEmpty()) {
                    jaccardSum += (double) inter.size() / union.size();
                    pairs++;
                }
            }
            long demotions = transitions.stream().filter(x -> "confirmed".equals(x.from()) && !x.replaced()
                    && ("demoted".equals(x.reason()) || "invalidated".equals(x.reason()))).count();
            ConflictAnalysis.History history = new ConflictAnalysis.History() {
                @Override
                public String status(String o, int u) {
                    return u < 1 ? null : statusHistory.getOrDefault(o, Map.of()).get(u);
                }

                @Override
                public boolean observed(String o, int u) {
                    return service.objects().get(o).observedAt(u);
                }

                @Override
                public boolean observing(String o, int u) {
                    return service.observing(service.objects().get(o), u);
                }
            };
            long flapping = service.objects().values().stream().filter(k -> k.level() != Level.ABOX)
                    .filter(k -> ConflictAnalysis.flapping(history, k.id(), cyclesRun, cyclesRun)).count();

            Map<String, Object> detection = detection(cycles, scenario, sp.cStar(), selected);
            Map<String, Object> summary = RunMetadata.ordered(
                    "Q1allConsistent", cycles.stream().allMatch(x -> Boolean.TRUE.equals(((Map<?, ?>) x.get("Q1")).get("consistent"))),
                    "Q2", candidatesTotal == 0 ? null : 1 - (double) conflictsTotal / candidatesTotal,
                    "Q3jaccard", pairs == 0 ? null : jaccardSum / pairs, "Q3demotions", demotions, "Q3flapping", flapping,
                    "Q4", evaluatedTotal == 0 ? null : (double) validTotal / evaluatedTotal, "Q4evaluated", evaluatedTotal,
                    "Q4assertionsPrecision", assertions[1] == 0 ? null : assertions[0] / assertions[1],
                    "Q5reasonerCalls", totals[0] + sensor.realizations(), "Q5seconds", seconds[0] + seconds[1] + seconds[2] + seconds[3],
                    "Q5governanceShare", (seconds[2] + seconds[3]) / Math.max(1e-9, seconds[0] + seconds[1] + seconds[2] + seconds[3]),
                    "Q6aMeanF1", mean(cycles, "a"), "Q6bMeanF1", mean(cycles, "b"),
                    "firstAlarm", detection.get("firstAlarmFromCStar"));

            // e3.refDir : dossier des référentiels (runs instrumentés d'E3.7 à part, pour ne pas écraser ceux de la campagne).
            Path runs = Files.createDirectories(e3.resolve(System.getProperty("e3.refDir", "runs")));
            // Le nom porte la réplique : sans elle, le témoin A/A écrasait le référentiel du run principal (D3-24).
            Path xmi = runs.resolve(scenario + "-" + method + "-g" + g + (replica > 0 ? "-r" + replica : "") + ".xmi");
            explanations.forEach(x -> service.recordExplanation((String) x[0], (Explanation) x[1]));
            repo.resource().setURI(URI.createFileURI(xmi.toString()));
            try (OutputStream os = Files.newOutputStream(xmi)) {
                repo.resource().save(os, Map.of(XMLResource.OPTION_ENCODING, "UTF-8"));
            }

            Map<String, Object> runConfiguration = RunMetadata.ordered(
                    "scenario", scenario, "scenarioParams", sp, "method", method, "dataSeed", g, "replica", replica,
                    "masterSeed", master, "m2Seed", method.equals("M2") ? 20261101L + g : null,
                    "cycles", cyclesRun, "budget", budget, "aprioriCosts", apriori, "governance", gc,
                    "variant", variant, "effectiveParameters", gp, "variantOptions", variantOptions,
                    "observingCounters", observingCounters,
                    "dataDirectory", dataDir.toString(), "database", dbDir.toString(),
                    "dataManifestSha256", dataSeeded ? E3Files.sha256(dataDir.resolve("manifest.json")) : null,
                    "referentiel", xmi.toString(), "referentielSha256", E3Files.sha256(xmi));
            if (!acquiredVariables(lots) && lots.b()) {
                runConfiguration.put("sansVariablesAcquises", true); // D5-63 (B3) ; clé absente sans l'option
            }
            out.put("metadata", RunMetadata.collect(root, "E3/run", runConfiguration));
            out.put("summary", summary);
            out.put("Q4", RunMetadata.ordered("horizon", horizon, "perCycle", q4, "byKind", kinds));
            out.put("detection", detection);
            out.put("costs", RunMetadata.ordered("learningCpuSeconds", seconds[0], "reinjectionSeconds", seconds[1],
                    "sensorSeconds", seconds[2], "governanceSeconds", seconds[3], "reinjectionReasonerCalls", totals[0],
                    "sensorRealizations", sensor.realizations()));
            out.put("cycles", cycles);
            out.put("disagreements", oracle.disagreements());
        }
        return out;
    }

    static List<String> list(JsonNode n) {
        List<String> out = new ArrayList<>();
        n.forEach(x -> out.add(x.asText()));
        return out;
    }

    static Theta theta(double[] p, int rAssert) {
        return new Theta(p[0], p[1], (int) p[2], rAssert, (int) p[3], Set.of(), 0.05);
    }

    static Set<String> nonAssertions(Set<String> ids, ReinjectionService service) {
        return ids.stream().filter(id -> service.objects().get(id).level() != Level.ABOX).collect(Collectors.toSet());
    }

    /** Évaluateur de validité à un seuil de précision donné (pilote seulement). */
    private static ValidityEvaluator strict(double threshold, WindowFeatures data, JsonNode config, Connection c, Repository repo, long master,
                                            List<String> order) {
        return new ValidityEvaluator(data, config, threshold, 0.05, (s, u) -> {
            List<String> pres = WindowFeatures.PRESENTATIONS.subList(0, WindowFeatures.PRESENTATIONS.indexOf(u.presentation()) + 1);
            return runStrategy(s, config, u, c, data, repo, repo.expert(), master + 1000L * u.t() + order.indexOf(s),
                    new WindowedOuladView(c, data, u.presentation(), u.window()), pres);
        });
    }

    /** Configuration de la génération 2 : valeurs provisoires jusqu'au gel de l'étape 5. */
    static JsonNode g2Config(Path root) throws Exception {
        return new com.fasterxml.jackson.databind.ObjectMapper().readTree(Files.readString(root.resolve("config/g2.json")));
    }

    /**
     * D5-28 : paramètres du coût (C6-1, C6-2 : a_L, a_V, a_J, coûts a priori, budget). Sous le lot G, ceux de la clé « e3g2 » de
     * config/g2.json, fixés par le pilote de réglage d'E3G2 sur 2013 (results/G2/E3G2-reglage.json ; décision de l'auteur du
     * 08/11/2026, « Oui, clé propre ») ; sans le lot G (E2G2, E2G2v2, E3), les clés de G2.5, inchangées. q_min^f et les seuils de
     * famille ne sont pas concernés.
     */
    static JsonNode costParameters(JsonNode g2, boolean lotG) {
        if (!lotG) {
            return g2;
        }
        JsonNode e3g2 = g2.path("e3g2");
        if (!e3g2.isObject()) {
            throw new IllegalStateException("config/g2.json : clé e3g2 absente, exigée par le lot G (D5-28)");
        }
        return e3g2;
    }

    /**
     * D5-34 : {@code MLModel.produces} écrit comme le prototype l'applique, sous {@code g2.traces} ; trace seulement, aucun code ne
     * relit l'attribut (les compteurs observants lisent la configuration, D3-17). Sous le lot R, les modèles de base s1 produisent
     * aussi des règles à exceptions, de famille {@code statistical} (C5-11, D5-21 ; L1 d'E4G2). Les modèles de base s6 produisent
     * des assertions, de famille {@code assertion} et non {@code logical} (tableau de C5-2, une seule famille par objet, C5-1 ; P7
     * d'E4G2) ; la famille interne des candidats de s6 ({@code Family.LOGICAL}, niveau ABox) ne change pas.
     */
    static void traceProduces(Map<String, EObject> models, JsonNode config, List<String> order, boolean lotR) {
        for (String id : order) {
            EObject m = models.get(id);
            String base = config.path(id).path("base").asText(id);
            EEnum family = (EEnum) m.eClass().getEStructuralFeature("produces").getEType();
            @SuppressWarnings("unchecked")
            List<Object> produces = (List<Object>) CwmObjects.get(m, "produces");
            if (lotR && base.equals("s1") && !produces.contains(family.getEEnumLiteral("statistical").getInstance())) {
                produces.add(family.getEEnumLiteral("statistical").getInstance());
            }
            if (base.equals("s6")) {
                produces.clear();
                produces.add(family.getEEnumLiteral("assertion").getInstance());
            }
        }
    }

    /** Lot G : remplace les coûts a priori de chaque stratégie par ceux de la clé « e3g2 » et rend le budget de cette clé (D5-28). */
    static double lotGCosts(JsonNode g2, List<String> order, Map<String, Double> apriori) {
        JsonNode costs = costParameters(g2, true);
        for (String id : order) {
            if (!costs.path("coutAPriori").has(id)) {
                throw new IllegalStateException("config/g2.json, e3g2 : pas de coût a priori pour " + id);
            }
            apriori.put(id, costs.path("coutAPriori").path(id).asDouble());
        }
        return costs.path("budget").asDouble();
    }

    /** Coefficients a_L, a_V, a_J enregistrés dans la politique de gouvernance (MM-10) et utilisés par le proxy ; nuls hors lots. */
    static double[] costCoefficients(JsonNode g2, boolean lotG) {
        if (g2 == null) {
            return new double[3];
        }
        JsonNode c = costParameters(g2, lotG);
        return new double[] {c.path("coutApprentissage").asDouble(), c.path("coutTest").asDouble(), c.path("coutJustification").asDouble()};
    }

    /** Par position de la chaîne, une politique par famille (C5-1, C6-3). */
    static List<List<GovernanceStore.PolicyParams>> familyPolicies(JsonNode g2, List<double[]> chain, int rAssert, boolean strictLogical) {
        List<List<GovernanceStore.PolicyParams>> out = new ArrayList<>();
        for (int p = 0; p < chain.size(); p++) {
            double[] position = chain.get(p);
            List<GovernanceStore.PolicyParams> policies = new ArrayList<>();
            int index = p;
            // D5-22 : sous le lot R, la politique logique enregistrée porte les seuils de C5-11 à toutes les positions, ceux que le
            // service applique ; sans cela, le référentiel désignait des seuils qui n'ont pas servi (diagnostic d'E4, N1).
            g2.path("seuilsParFamille").fields().forEachRemaining(f -> {
                boolean strict = strictLogical && f.getKey().equals("logical");
                policies.add(new GovernanceStore.PolicyParams(f.getKey(),
                        strict ? ReinjectionService.STRICT_REJ : f.getValue().get(index).get(0).asDouble(),
                        strict ? ReinjectionService.STRICT_ACC : f.getValue().get(index).get(1).asDouble(),
                        f.getKey().equals("assertion") ? rAssert : (int) position[2], (int) position[3]));
            });
            out.add(policies);
        }
        return out;
    }

    /**
     * D5-25 : sous le lot R sans le lot Q, politique de la famille logique à chaque position, aux seuils de C5-11 que le service
     * applique (θ_rej = 0,5, θ_acc = 0,98), avec r et w de la position, comme {@code ReinjectionService.theta}.
     */
    static List<GovernanceStore.PolicyParams> strictLogicalPolicies(List<double[]> chain) {
        List<GovernanceStore.PolicyParams> out = new ArrayList<>();
        for (double[] position : chain) {
            out.add(new GovernanceStore.PolicyParams("logical", ReinjectionService.STRICT_REJ, ReinjectionService.STRICT_ACC,
                    (int) position[2], (int) position[3]));
        }
        return out;
    }

    /** Littéral de KnowledgeFamily d'un candidat, prédictions à part (D3-2). */
    static String familyOf(Candidate c) {
        return c.level() == Level.ABOX ? "assertion" : c.family().literal();
    }

    /** Coût proxy (C6-1) : u(s, t) = attributs lus × inscriptions étiquetées à t ; {tests, justifications} des candidats de s. */
    static double proxyCost(String s, JsonNode config, int t, WindowFeatures data, long[] work, double[] a, JsonNode g2) throws Exception {
        long rows = 0;
        for (Cycle cy : WindowFeatures.cycles()) {
            if (cy.t() < t) {
                rows += data.of(cy.presentation(), cy.window()).size();
            }
        }
        double u = g2.path("attributsLus").path(s).asDouble(1) * rows;
        return a[0] * u + a[1] * work[0] + a[2] * work[1];
    }

    /**
     * C5-13 : couverture minimale avant qu'une règle confirmée puisse être invalidée, fixée a priori. Le délai est celui du lot V
     * (`config/g2.json`, delai = 3), lu une seule fois (D5-23).
     */
    static final int RULE_VALIDITY_MIN_COVER = 30;

    /**
     * C5-13 (lot D) : pour chaque règle confirmée depuis le cycle c (règle de O^act, ou règle à exceptions sous le lot R, D5-23), borne
     * de Wilson de sa validité et effectif, sur les inscriptions étiquetées des fenêtres c à t − 1. La vérité de la fenêtre u se lit à
     * la fenêtre u + 1 ≤ t : rien au-delà de t.
     */
    static Map<String, double[]> ruleValidity(ReinjectionService service, WindowFeatures data, int t, Map<String, Integer> since)
            throws java.sql.SQLException {
        Map<String, double[]> out = new TreeMap<>();
        List<Cycle> all = WindowFeatures.cycles();
        for (KnowledgeObject k : service.objects().values()) {
            if (!since.containsKey(k.id())) {
                continue;
            }
            for (Map.Entry<java.util.function.Predicate<WindowFeatures.WindowInscription>, Boolean> rule : rulesOf(k)) {
                int n = 0;
                int ok = 0;
                for (int u = since.get(k.id()); u <= t - 1; u++) {
                    Cycle cu = all.get(u - 1);
                    int[] h = S1WindowedRules.hits(data.of(cu.presentation(), cu.window()), rule.getKey(), rule.getValue());
                    n += h[0];
                    ok += h[1];
                }
                if (n > 0) {
                    out.put(k.id(), new double[] {mg.univfianar.these.cwmk.strategies.Quality.wilson((double) ok / n, n), n});
                }
            }
        }
        return out;
    }

    /**
     * Règles d'un objet confirmé, chacune avec sa couverture et sa conclusion (vrai : à risque) : les règles de O^act (axiomes de
     * conséquent PreditARisque ou sans suivi) et, sous le lot R, la règle à exceptions d'un descripteur {@code regle:} (D5-23).
     */
    static List<Map.Entry<java.util.function.Predicate<WindowFeatures.WindowInscription>, Boolean>> rulesOf(KnowledgeObject k) {
        List<Map.Entry<java.util.function.Predicate<WindowFeatures.WindowInscription>, Boolean>> out = new ArrayList<>();
        if (k.status() != Status.CONFIRMED) {
            return out;
        }
        if (k.isStatistical() && k.statistic().quantity().startsWith(S1WindowedRules.RULE_PREFIX)) {
            String quantity = k.statistic().quantity();
            out.add(Map.entry(S1WindowedRules.coverage(quantity), S1WindowedRules.ruleRisk(quantity)));
            return out;
        }
        if (k.level() != Level.TBOX) {
            return out;
        }
        for (OWLAxiom ax : k.content()) {
            if (ax instanceof org.semanticweb.owlapi.model.OWLSubClassOfAxiom sub && S1WindowedRules.ontologyRule(sub)) {
                out.add(Map.entry(S1WindowedRules.coverage(sub),
                        sub.getSuperClass().asOWLClass().getIRI().getFragment().equals("PreditARisque")));
            }
        }
        return out;
    }

    /**
     * Lot B : règles de s1 et définitions de s4 confirmées, évaluées sur une inscription, sans raisonneur (C5-7). Lot R : aussi les
     * règles à exceptions confirmées (descripteurs statistiques), qui n'entrent pas dans O^act (C5-11).
     */
    /** D5-63 (lot H2-B, B3) : propriété de la condition sansVar ; désactivée par défaut. */
    static final String WITHOUT_ACQUIRED_VARIABLES = "g2.sansVariablesAcquises";

    /**
     * D5-63 (B3) : la forêt de s6 reçoit-elle les connaissances confirmées comme variables ? Oui sous le lot B, sauf sous
     * {@value #WITHOUT_ACQUIRED_VARIABLES}. Le reste du lot B (vocabulaire de s1, supports, retrait en cascade) n'en dépend pas.
     * La propriété est refusée sans le lot B, où elle serait sans objet.
     */
    static boolean acquiredVariables(G2Lots lots) {
        boolean without = Boolean.getBoolean(WITHOUT_ACQUIRED_VARIABLES);
        if (without && !lots.b()) {
            throw new IllegalStateException("-D" + WITHOUT_ACQUIRED_VARIABLES + " demande le lot B");
        }
        return lots.b() && !without;
    }

    static Map<String, java.util.function.Predicate<WindowFeatures.WindowInscription>> activeRules(ReinjectionService service) {
        Map<String, java.util.function.Predicate<WindowFeatures.WindowInscription>> out = new TreeMap<>();
        for (KnowledgeObject k : service.objects().values()) {
            if (k.status() == Status.CONFIRMED && k.isStatistical()
                    && k.statistic().quantity().startsWith(S1WindowedRules.RULE_PREFIX)) {
                out.put(k.id(), S1WindowedRules.coverage(k.statistic().quantity()));
                continue;
            }
            if (k.status() != Status.CONFIRMED || k.level() != Level.TBOX) {
                continue;
            }
            for (OWLAxiom ax : k.content()) {
                if (ax instanceof org.semanticweb.owlapi.model.OWLSubClassOfAxiom sub && S1WindowedRules.ontologyRule(sub)) {
                    out.put(k.id(), S1WindowedRules.coverage(sub));
                }
            }
        }
        return out;
    }

    /** MM-8 : correspondances variables-concepts de s6 (X1), écrites une fois dans le modèle de la stratégie. */
    static void writeFeatureMappings(Repository repo, Map<String, EObject> models, JsonNode config, List<String> order, JsonNode gc) {
        Map<String, String> concepts = new LinkedHashMap<>();
        for (String v : List.of("clicsCoupure", "clicsFenetre", "clicsS1", "clicsS2", "clicsS3")) {
            concepts.put(v, "Activite");
        }
        for (String v : List.of("joursActifsCoupure", "joursActifsFenetre")) {
            concepts.put(v, "ActiviteReguliere");
        }
        for (String v : List.of("remisesCoupure", "remisesFenetre", "premierTMA")) {
            concepts.put(v, "Devoir");
        }
        for (String v : List.of("echecsCoupure", "echecsFenetre")) {
            concepts.put(v, "EvaluationEchouee");
        }
        concepts.put("scoreMoyenCoupure", "Evaluation");
        concepts.put("tentatives", "Reprise");
        concepts.put("credits", "ChargeElevee");
        concepts.put("handicap", null);
        concepts.put("fenetre", null);
        for (String id : order) {
            if (!config.path(id).path("classe").asText().equals("S6WindowedForest")) {
                continue;
            }
            EObject model = models.get(id);
            concepts.forEach((feature, concept) -> {
                EObject m = repo.objects().create("Learning::FeatureMapping", "variable-" + id + "-" + feature);
                CwmObjects.set(m, "feature", feature);
                if (concept != null) {
                    CwmObjects.set(m, "concept", conceptOf(repo, concept));
                }
                CwmObjects.add(model, "featureMappings", m);
            });
        }
    }

    private static EObject conceptOf(Repository repo, String name) {
        String uri = Vocabulary.EDU + name;
        for (EObject o : repo.roots("Ontology")) {
            for (java.util.Iterator<EObject> it = o.eAllContents(); it.hasNext(); ) {
                EObject x = it.next();
                if (x.eClass().getName().equals("AtomicClass") && uri.equals(CwmObjects.get(x, "uri"))) {
                    return x;
                }
            }
        }
        return null;
    }

    /** Une stratégie du catalogue (config/strategies-e3.json) sur les données vues à la fin de la fenêtre du cycle. */
    static List<Candidate> runStrategy(String id, JsonNode config, Cycle cy, Connection c, WindowFeatures data,
                                       Repository repo, Set<OWLAxiom> expert, long seed, WindowedOuladView view,
                                       List<String> presentations) throws Exception {
        return runStrategy(id, config, cy, c, data, repo, expert, seed, view, presentations, new HashMap<>());
    }

    /** @param forests reçoit l'instance de s6 exécutée (explication du modèle, E4.8) */
    static List<Candidate> runStrategy(String id, JsonNode config, Cycle cy, Connection c, WindowFeatures data,
                                       Repository repo, Set<OWLAxiom> expert, long seed, WindowedOuladView view,
                                       List<String> presentations, Map<String, S6WindowedForest> forests) throws Exception {
        return runStrategy(id, config, cy, c, data, repo, expert, seed, view, presentations, forests, Map.of());
    }

    /** @param activeRules lot B : règles confirmées de O^act, lues par s6 seule (fond limité, C5-7) */
    static List<Candidate> runStrategy(String id, JsonNode config, Cycle cy, Connection c, WindowFeatures data,
                                       Repository repo, Set<OWLAxiom> expert, long seed, WindowedOuladView view,
                                       List<String> presentations, Map<String, S6WindowedForest> forests,
                                       Map<String, java.util.function.Predicate<WindowFeatures.WindowInscription>> activeRules) throws Exception {
        JsonNode params = config.path(id);
        return switch (params.path("classe").asText()) {
            case "S1WindowedRules" -> new S1WindowedRules(id).run(new WindowedStrategy.Context(cy, data, repo, expert, params, seed));
            case "S4WindowedRefinement" -> new S4WindowedRefinement(id).run(new WindowedStrategy.Context(cy, data, repo, expert,
                    params, seed));
            case "S6WindowedForest" -> {
                S6WindowedForest s6 = new S6WindowedForest(id);
                forests.put(id, s6);
                yield s6.run(new WindowedStrategy.Context(cy, data, repo, expert, params, seed, activeRules));
            }
            default -> {
                Strategy s = switch (params.path("classe").asText()) {
                    case "S2FunctionalDependencies" -> new S2FunctionalDependencies();
                    case "S3Profiling" -> new S3Profiling();
                    default -> new S5NameSimilarity();
                };
                yield s.run(new Strategy.Context(cy.t(), presentations, null, view, repo, expert, params, seed));
            }
        };
    }

    /**
     * cib(k) (éq. 6.3) : concepts cibles de la signature du contenu ; concepts déclarés pour les concepts appris et les
     * prédictions (D3-19) ; pour un descripteur, une structure ou une correspondance, concepts réalisés par les tables
     * des éléments décrits ou cible de la correspondance.
     */
    static Set<String> concepts(Candidate c, List<String> targets, JsonNode byConcept, JsonNode byTable) {
        Set<String> out = new TreeSet<>();
        for (OWLAxiom ax : c.content()) {
            for (OWLEntity e : ax.signature().toList()) {
                String iri = e.getIRI().toString();
                String shortName = e.getIRI().getShortForm();
                if (targets.contains(shortName)) {
                    out.add(shortName);
                }
                byConcept.path(iri).forEach(n -> out.add(n.asText()));
                byConcept.path(shortName).forEach(n -> out.add(n.asText()));
            }
        }
        if (c.statistic() != null) {
            for (EObject d : c.statistic().describes()) {
                String table = tableOf(d);
                byTable.path(table).forEach(n -> out.add(n.asText()));
            }
        }
        if (c.proposal() != null) {
            String target = c.proposal().targetIri();
            String shortName = IRI.create(target).getShortForm();
            if (targets.contains(shortName)) {
                out.add(shortName);
            }
        }
        out.retainAll(targets);
        return out;
    }

    static String tableOf(EObject column) {
        for (EObject x = column.eContainer(); x != null; x = x.eContainer()) {
            Object name = x.eClass().getEStructuralFeature("name") == null ? null : x.eGet(x.eClass().getEStructuralFeature("name"));
            if (x.eClass().getName().equals("Table") && name != null) {
                return name.toString();
            }
        }
        Object owner = column.eClass().getEStructuralFeature("owner") == null ? null
                : column.eGet(column.eClass().getEStructuralFeature("owner"));
        if (owner instanceof EObject o && o.eClass().getEStructuralFeature("name") != null) {
            return String.valueOf(o.eGet(o.eClass().getEStructuralFeature("name")));
        }
        return "?";
    }

    /**
     * Q6 du cycle : (a) F1 des étudiants « à suivre » déduits de O^act ∪ A_t contre la vérité à court terme de la
     * fenêtre suivante ; (b) F1 des assertions PreditARisque confirmées sur les inscriptions de la fenêtre.
     */
    static Map<String, Object> q6(Set<OWLAxiom> act, Set<OWLAxiom> abox, WindowFeatures data, Cycle cy,
                                  ReinjectionService service) throws Exception {
        Map<String, Boolean> truth = new HashMap<>();
        for (WindowInscription i : data.of(cy.presentation(), cy.window())) {
            if (i.toFollowNext() != null) {
                truth.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString(), i.toFollowNext());
            }
        }
        if (truth.isEmpty()) {
            return RunMetadata.ordered("a", null, "b", null);
        }
        Set<OWLAxiom> all = new HashSet<>(act);
        all.addAll(abox);
        OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(all, IRI.create("urn:e3:q6"));
        OWLReasoner r = new ReasonerFactory().createReasoner(o);
        Set<String> predictedA = new HashSet<>();
        boolean dataConsistent;
        try {
            dataConsistent = r.isConsistent();
            if (dataConsistent) {
                r.getInstances(Vocabulary.cls("EtudiantASuivre"), false).entities()
                        .forEach(i -> predictedA.add(i.getIRI().toString()));
            }
        } finally {
            r.dispose();
        }
        Set<String> predictedB = new HashSet<>();
        for (KnowledgeObject k : service.objects().values()) {
            if (k.level() == Level.ABOX && k.status() == Status.CONFIRMED) {
                for (OWLAxiom ax : k.content()) {
                    if (ax instanceof org.semanticweb.owlapi.model.OWLClassAssertionAxiom ca && ca.getIndividual().isNamed()) {
                        predictedB.add(ca.getIndividual().asOWLNamedIndividual().getIRI().toString());
                    }
                }
            }
        }
        // S9 : Q6r, précision des conclusions des règles confirmées sur les inscriptions étiquetées qu'elles couvrent (micro-moyenne) :
        // règles de O^act et, sous le lot R, règles à exceptions confirmées, que s6 lit par le lot B (D5-23).
        int ruleCount = 0;
        int descriptorCount = 0;
        int covered = 0;
        int correct = 0;
        for (KnowledgeObject k : service.objects().values()) {
            for (Map.Entry<java.util.function.Predicate<WindowFeatures.WindowInscription>, Boolean> rule : rulesOf(k)) {
                ruleCount++;
                descriptorCount += k.isStatistical() ? 1 : 0;
                int[] h = S1WindowedRules.hits(data.of(cy.presentation(), cy.window()), rule.getKey(), rule.getValue());
                covered += h[0];
                correct += h[1];
            }
        }
        return RunMetadata.ordered("a", f1(predictedA, truth), "b", f1(predictedB, truth), "dataConsistent", dataConsistent,
                "positives", truth.values().stream().filter(x -> x).count(), "labelled", truth.size(),
                "r", covered == 0 ? null : (double) correct / covered, "regles", ruleCount, "couvertes", covered,
                "descripteurs", descriptorCount);
    }

    static Double f1(Set<String> predicted, Map<String, Boolean> truth) {
        int tp = 0;
        int fp = 0;
        int fn = 0;
        for (Map.Entry<String, Boolean> e : truth.entrySet()) {
            boolean p = predicted.contains(e.getKey());
            if (p && e.getValue()) {
                tp++;
            } else if (p) {
                fp++;
            } else if (e.getValue()) {
                fn++;
            }
        }
        return 2 * tp + fp + fn == 0 ? null : 2.0 * tp / (2 * tp + fp + fn);
    }

    static Double mean(List<Map<String, Object>> cycles, String key) {
        double s = 0;
        int n = 0;
        for (Map<String, Object> c : cycles) {
            Object v = ((Map<?, ?>) c.get("Q6")).get(key);
            if (v instanceof Double d) {
                s += d;
                n++;
            }
        }
        return n == 0 ? null : s / n;
    }

    /**
     * Détection (E3.5) : alarmes du capteur (test par position de fenêtre, mêmes paramètres pour toutes les méthodes),
     * délai entre c* et la première alarme, alarmes avant c* ; délai de réaction : cycles entre la première alarme et le
     * dernier choix d'une stratégie sensible aux clics (s1a, s6a) avant qu'elle ne soit plus choisie.
     */
    static Map<String, Object> detection(List<Map<String, Object>> cycles, String scenario, int cStar,
                                         Map<Integer, List<String>> selected) {
        List<Integer> alarms = new ArrayList<>();
        Map<String, List<Integer>> bySeries = new TreeMap<>();
        for (Map<String, Object> c : cycles) {
            Set<?> a = (Set<?>) c.get("sensorAlarms");
            int t = (Integer) c.get("cycle");
            if (!a.isEmpty()) {
                alarms.add(t);
            }
            for (Object s : a) {
                bySeries.computeIfAbsent(s.toString(), k -> new ArrayList<>()).add(t);
            }
        }
        Integer first = alarms.stream().filter(t -> t >= cStar).findFirst().orElse(null);
        long before = alarms.stream().filter(t -> t < cStar).count();
        Integer reaction = null;
        if (first != null) {
            Set<String> sensitive = Set.of("s1a", "s6a");
            int last = -1;
            for (Map.Entry<Integer, List<String>> e : selected.entrySet()) {
                if (e.getKey() >= first && e.getValue().stream().anyMatch(sensitive::contains)) {
                    last = e.getKey();
                }
            }
            reaction = last < 0 ? 0 : last - first;
        }
        return RunMetadata.ordered("alarmCycles", alarms, "bySeries", bySeries, "firstAlarmFromCStar", first,
                "detectionDelay", first == null ? null : first - cStar, "alarmsBeforeCStar", before,
                "reactionDelay", reaction, "scenario", scenario);
    }
}
