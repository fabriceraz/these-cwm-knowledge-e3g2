package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import mg.univfianar.these.cwmk.owlio.Reasoners;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.reasoner.InferenceType;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;
import org.semanticweb.owlapi.reasoner.SimpleConfiguration;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Volet E2G2-I (docs/G2-inference-protocole.md, critères docs/G2-criteres-inference.md) : réponses et coût de l'inférence sur
 * O^act(t) ∪ A_t, reconstituée depuis les référentiels conservés d'E2G2, en lecture seule. N'appelle ni le contrôleur ni la politique.
 * Usage : G2Inference &lt;racine&gt; pilote|campagne [&lt;campagne&gt; &lt;scénario&gt;], avec -Dg2.traces=true ; -Dinference.runs=N (10 par
 * défaut) pour la campagne. Par défaut, E2G2 sur S0 (graines 0 à 4) ; D5-20 : E2G2v2 sur S2 (graines de données 10 à 14, une base et une
 * ABox par graine). Le pilote lit les cycles 1 à 8 de C0 et C2 de la première graine sous la garde g2.lastCycle = 8, une exécution par
 * opération. Sous oracle.single=true (D5-18), Openllet n'est pas interrogé.
 */
public final class G2Inference {

    private static final List<String> CONDITIONS = List.of("C0", "C2", "AA");
    private static final List<String> OPERATIONS = List.of("I-coh", "I-cla", "I-rea");
    private static final List<String> JUDGED = List.of("EtudiantASuivre", "PreditARisque");
    private static final long OPENLLET_TIMEOUT_MS = 30_000;
    private static final double TOLERANCE = 1e-9;

    private G2Inference() {
    }

    /** Un état : une condition, une graine, la fin d'un cycle. */
    private record State(String condition, int seed, int cycle, Set<OWLAxiom> act) {
        String key() {
            return condition + "/g" + seed + "/" + cycle;
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        boolean pilot = args.length > 1 && args[1].equals("pilote");
        if (pilot) {
            System.setProperty("g2.lastCycle", "8");
        }
        int runs = pilot ? 1 : Integer.getInteger("inference.runs", 10);
        int warmup = pilot ? 0 : 1;
        String campaign = args.length > 3 ? args[2] : "E2G2";
        String scenario = args.length > 3 ? args[3] : "S0";
        boolean seededData = scenario.equals("S2");
        int seed0 = seededData ? 10 : 0;
        List<String> conditions = pilot ? List.of("C0", "C2") : CONDITIONS;
        List<Integer> seeds = pilot ? List.of(seed0) : List.of(seed0, seed0 + 1, seed0 + 2, seed0 + 3, seed0 + 4);
        int first = pilot ? 1 : 9;
        int last = pilot ? 8 : 16;

        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>();
        metamodel.add(mm.cwm());
        metamodel.addAll(mm.addedPackages());
        Set<OWLAxiom> expert = E2Oulad.expert(root, G2OntologyCheck.ontology());
        List<OWLClass> concepts = concepts(root);
        if (concepts.size() != 35) {
            throw new IllegalStateException("charge I : 35 concepts attendus, " + concepts.size() + " trouvés");
        }

        // Référentiels : empreintes avant, puis reconstitution de O^act(t).
        Map<String, String> before = new TreeMap<>();
        Map<String, JsonNode> stored = new HashMap<>();
        List<State> states = new ArrayList<>();
        for (String condition : conditions) {
            for (int g : seeds) {
                String name = scenario + "-M0-g" + g + G2Referentials.replicaSuffix(condition);
                JsonNode run = json.readTree(root.resolve("results/G2/" + campaign + "/" + condition + "/" + name + ".json").toFile());
                Path xmi = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2", "runs-" + campaign + "-" + condition, name + ".xmi");
                String sha = G2Referentials.sha256(xmi); // référentiel compressé : empreinte du flux décompressé
                String expected = run.path("metadata").path("configuration").path("referentielSha256").asText();
                if (!sha.equals(expected)) {
                    throw new IllegalStateException("empreinte de " + xmi + " différente de celle du run");
                }
                before.put(xmi.toString(), sha);
                Map<Integer, Set<OWLAxiom>> act = activeOntologies(G2Referentials.load(xmi, metamodel), expert, first, last);
                for (int t = first; t <= last; t++) {
                    State s = new State(condition, g, t, act.get(t));
                    states.add(s);
                    stored.put(s.key(), run.path("cycles").get(t - 1));
                }
            }
        }

        Map<String, Object> controls = new TreeMap<>();
        Map<String, Map<String, Set<String>>> answers = new HashMap<>();
        Map<String, Boolean> dataConsistent = new HashMap<>();
        List<Map<String, Object>> oracles = new ArrayList<>();
        List<Map<String, Object>> measures = new ArrayList<>();
        // ABox et vérité par jeu de données et par cycle : un seul jeu sous S0, un par graine sous S2 (D5-20).
        Map<String, Map<String, Boolean>> truths = new HashMap<>();
        Map<String, Set<OWLAxiom>> aboxes = new HashMap<>();
        for (int g : seededData ? seeds : List.of(seed0)) {
            Path local = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");
            Path db = seededData ? local.resolve("h2").resolve(scenario + "-g" + g) : local.resolve("h2").resolve("S0-g0-w1");
            Path csv = seededData ? local.resolve("data").resolve(scenario + "-g" + g) : root.resolve("data/oulad");
            try (Connection c = OuladDatabase.openFull(db, csv).connection()) {
                WindowFeatures data = new WindowFeatures(c);
                G2Abox abox = new G2Abox(c, data, new E3Abox(c, data));
                for (Cycle cy : WindowFeatures.cycles()) {
                    if (cy.t() < first || cy.t() > last) {
                        continue;
                    }
                    aboxes.put(dataKey(seededData, g, cy.t()), abox.of(cy));
                    Map<String, Boolean> truth = new HashMap<>();
                    for (WindowInscription i : data.of(cy.presentation(), cy.window())) {
                        if (i.toFollowNext() != null) {
                            truth.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString(), i.toFollowNext());
                        }
                    }
                    truths.put(dataKey(seededData, g, cy.t()), truth);
                }
            }
        }

        // Contrôles 1 à 4, réponses (HermiT) et comparaison avec Openllet : non chronométrés.
        for (State s : states) {
            JsonNode cyc = stored.get(s.key());
            Set<OWLAxiom> all = union(s.act(), aboxes.get(dataKey(seededData, s.seed(), s.cycle())));
            boolean c1 = s.act().size() == cyc.path("size").path("activeAxioms").asInt(-1);
            boolean tboxConsistent = consistent(Reasoners.HERMIT.factory(), s.act());
            boolean c2 = tboxConsistent == cyc.path("Q1").path("consistent").asBoolean();
            boolean withData = consistent(Reasoners.HERMIT.factory(), all);
            dataConsistent.put(s.key(), withData);
            Map<String, Set<String>> hermit = withData ? realize(Reasoners.HERMIT.factory(), all, concepts, 0) : Map.of();
            answers.put(s.key(), hermit);
            Boolean c3 = null;
            Boolean c4 = null;
            JsonNode q6 = cyc.path("Q6");
            Map<String, Boolean> truthOfState = truths.get(dataKey(seededData, s.seed(), s.cycle()));
            if (!truthOfState.isEmpty() && !q6.path("a").isNull() && !q6.path("a").isMissingNode()) {
                c4 = withData == q6.path("dataConsistent").asBoolean(true);
                Double f1 = E3Run.f1(hermit.getOrDefault(Vocabulary.cls("EtudiantASuivre").getIRI().toString(), Set.of()),
                        truthOfState);
                c3 = Math.abs((f1 == null ? 0 : f1) - q6.path("a").asDouble(0)) < TOLERANCE;
            }
            boolean valid = c1 && c2 && (c3 == null || c3) && (c4 == null || c4);
            controls.put(s.key(), RunMetadata.ordered("taille", c1, "Q1", c2, "Q6a", c3, "dataConsistent", c4, "valide", valid,
                    "coherenteAvecDonnees", withData));
            // Openllet : mêmes réponses, borné à 30 s ; jamais chronométré.
            String verdict;
            int disagreeing = 0;
            if (!withData) {
                verdict = "incoherent";
            } else if (Boolean.getBoolean("oracle.single")) {
                verdict = "non interroge (D5-18)";
            } else {
                try {
                    Map<String, Set<String>> other = realize(Reasoners.OPENLLET.factory(), all, concepts, OPENLLET_TIMEOUT_MS);
                    for (OWLClass k : concepts) {
                        String iri = k.getIRI().toString();
                        if (!hermit.getOrDefault(iri, Set.of()).equals(other.getOrDefault(iri, Set.of()))) {
                            disagreeing++;
                        }
                    }
                    verdict = disagreeing == 0 ? "accord" : "desaccord";
                } catch (org.semanticweb.owlapi.reasoner.TimeOutException
                         | org.semanticweb.owlapi.reasoner.ReasonerInterruptedException e) {
                    verdict = "interrompu";
                }
            }
            oracles.add(RunMetadata.ordered("etat", s.key(), "openllet", verdict, "conceptsEnDesaccord", disagreeing));
            System.out.printf("[E2G2-I] contrôle %s : valide=%b, cohérent avec A_t=%b, Openllet %s%n", s.key(), valid, withData, verdict);
        }

        // Mesures : blocs (graine, cycle), ordre des conditions décalé d'un cran par bloc ; un raisonneur neuf par exécution.
        int block = 0;
        for (int g : seeds) {
            for (int t = first; t <= last; t++, block++) {
                for (int k = 0; k < conditions.size(); k++) {
                    String condition = conditions.get((k + block) % conditions.size());
                    State s = find(states, condition, g, t);
                    if (!dataConsistent.get(s.key())) {
                        measures.add(RunMetadata.ordered("etat", s.key(), "ordre", k, "mesure", "incoherent"));
                        continue;
                    }
                    Set<OWLAxiom> all = union(s.act(), aboxes.get(dataKey(seededData, g, t)));
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("etat", s.key());
                    m.put("condition", condition);
                    m.put("seed", g);
                    m.put("cycle", t);
                    m.put("ordre", k);
                    m.put("axiomesActifs", s.act().size());
                    m.put("assertionsABox", aboxes.get(dataKey(seededData, g, t)).size());
                    m.put("assertionsDeduites", answers.get(s.key()).values().stream().mapToInt(Set::size).sum());
                    double[] load = new double[runs];
                    for (String op : OPERATIONS) {
                        double[] ms = new double[runs];
                        for (int i = 0; i < warmup + runs; i++) {
                            System.gc();
                            long l0 = System.nanoTime();
                            OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(all, IRI.create("urn:g2:inference"));
                            long t0 = System.nanoTime();
                            OWLReasoner r = Reasoners.HERMIT.factory().createReasoner(o);
                            try {
                                switch (op) {
                                    case "I-coh" -> r.isConsistent();
                                    case "I-cla" -> r.precomputeInferences(InferenceType.CLASS_HIERARCHY);
                                    default -> {
                                        r.precomputeInferences(InferenceType.CLASS_ASSERTIONS);
                                        for (OWLClass q : concepts) {
                                            r.getInstances(q, false);
                                        }
                                    }
                                }
                            } finally {
                                r.dispose();
                            }
                            long t1 = System.nanoTime();
                            if (i >= warmup) {
                                ms[i - warmup] = (t1 - t0) / 1e6;
                                if (op.equals("I-coh")) {
                                    load[i - warmup] = (t0 - l0) / 1e6;
                                }
                            }
                        }
                        m.put(op, quartiles(ms));
                    }
                    m.put("chargement", quartiles(load));
                    measures.add(m);
                    System.out.printf("[E2G2-I] mesure %s (ordre %d) : rea médiane %.1f ms%n", s.key(), k,
                            ((Map<?, ?>) m.get("I-rea")).get("median"));
                }
            }
        }

        // Réponses gagnées et perdues, C2 et A/A contre C0, par concept ; précision des réponses gagnées jugeables.
        List<Map<String, Object>> gains = new ArrayList<>();
        for (State s : states) {
            if (s.condition().equals("C0")) {
                continue;
            }
            State ref = find(states, "C0", s.seed(), s.cycle());
            if (!dataConsistent.get(s.key()) || !dataConsistent.get(ref.key())) {
                continue;
            }
            Map<String, Object> perConcept = new TreeMap<>();
            for (OWLClass k : concepts) {
                String iri = k.getIRI().toString();
                Set<String> mine = answers.get(s.key()).getOrDefault(iri, Set.of());
                Set<String> base = answers.get(ref.key()).getOrDefault(iri, Set.of());
                Set<String> gained = new TreeSet<>(mine);
                gained.removeAll(base);
                Set<String> lost = new TreeSet<>(base);
                lost.removeAll(mine);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("reponses", mine.size());
                row.put("reponsesC0", base.size());
                row.put("gagnees", gained.size());
                row.put("perdues", lost.size());
                row.put("empreinte", sha(mine));
                if (JUDGED.contains(k.getIRI().getShortForm())) {
                    Map<String, Boolean> truth = truths.get(dataKey(seededData, s.seed(), s.cycle()));
                    long judged = gained.stream().filter(truth::containsKey).count();
                    long right = gained.stream().filter(x -> Boolean.TRUE.equals(truth.get(x))).count();
                    row.put("gagneesJugees", judged);
                    row.put("gagneesJustes", right);
                }
                if (!lost.isEmpty()) {
                    row.put("exemplesPerdues", lost.stream().limit(5).toList());
                }
                perConcept.put(k.getIRI().getShortForm(), row);
            }
            gains.add(RunMetadata.ordered("etat", s.key(), "condition", s.condition(), "seed", s.seed(), "cycle", s.cycle(),
                    "concepts", perConcept));
        }

        // Empreintes après.
        Map<String, Boolean> unchanged = new TreeMap<>();
        for (Map.Entry<String, String> e : before.entrySet()) {
            unchanged.put(e.getKey(), G2Referentials.sha256(Path.of(e.getKey())).equals(e.getValue()));
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        out.put("commit", System.getProperty("g2.commit"));
        out.put("arbrePropre", System.getProperty("g2.cleanTree"));
        out.put("mode", pilot ? "pilote" : "campagne");
        out.put("campagne", campaign);
        out.put("scenario", scenario);
        out.put("oracleUnique", Boolean.getBoolean("oracle.single"));
        out.put("versions", RunMetadata.ordered("java", System.getProperty("java.version"), "hermit", Reasoners.HERMIT.name(),
                "openllet", Reasoners.OPENLLET.name()));
        out.put("plan", RunMetadata.ordered("echauffement", warmup, "executions", runs, "conditions", conditions, "graines", seeds,
                "cycles", List.of(first, last), "operations", OPERATIONS, "concepts", concepts.size(),
                "openlletLimiteMs", OPENLLET_TIMEOUT_MS));
        out.put("referentiels", before);
        out.put("referentielsInchanges", unchanged);
        out.put("controles", controls);
        out.put("oracles", oracles);
        out.put("mesures", measures);
        out.put("reponses", gains);
        Path target = root.resolve("results/G2/" + campaign + (pilot ? "-inference-pilote.json" : "-inference.json"));
        json.writeValue(target.toFile(), out);
        System.out.println("[E2G2-I] écrit : " + target);
    }

    /** Clé du jeu de données d'un état : la graine sous S2, un jeu unique sous S0. */
    private static String dataKey(boolean seededData, int seed, int cycle) {
        return (seededData ? seed : 0) + ":" + cycle;
    }

    /** Les 35 concepts nommés de l'ontologie gelée, dans l'ordre de leur IRI. */
    private static List<OWLClass> concepts(Path root) throws Exception {
        OWLOntology o = OWLManager.createOWLOntologyManager()
                .loadOntologyFromOntologyDocument(root.resolve(G2OntologyCheck.ontology()).toFile());
        return o.classesInSignature().filter(c -> !c.isOWLThing() && !c.isOWLNothing())
                .sorted((x, y) -> x.getIRI().compareTo(y.getIRI())).toList();
    }

    /**
     * O^act(t) = O^e ∪ contenus des objets dont la dernière décision à un cycle ≤ t est confirmed (déf. 5.3). Ouverte au paquetage
     * depuis D5-63 : le banc de la porte de H2-B (G2H2bGate) reconstruit O^act par le même calcul.
     */
    static Map<Integer, Set<OWLAxiom>> activeOntologies(Resource resource, Set<OWLAxiom> expert, int first, int last) {
        KnowledgeToOwl k2o = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        Map<EObject, TreeMap<Integer, String>> history = new HashMap<>();
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("ReinjectionDecision")) {
                history.computeIfAbsent((EObject) CwmObjects.get(o, "knowledge"), x -> new TreeMap<>())
                        .put((Integer) CwmObjects.get(o, "cycle"), String.valueOf(CwmObjects.get(o, "status")));
            }
        }
        Map<Integer, Set<OWLAxiom>> out = new HashMap<>();
        for (int t = first; t <= last; t++) {
            Set<OWLAxiom> act = new HashSet<>(expert);
            for (Map.Entry<EObject, TreeMap<Integer, String>> e : history.entrySet()) {
                Map.Entry<Integer, String> d = e.getValue().floorEntry(t);
                if (d != null && d.getValue().equals("confirmed")) {
                    for (Object axiom : (List<?>) CwmObjects.get(e.getKey(), "content")) {
                        act.add(k2o.toAxiom((EObject) axiom));
                    }
                }
            }
            out.put(t, act);
        }
        return out;
    }

    private static boolean consistent(OWLReasonerFactory factory, Set<OWLAxiom> axioms) throws Exception {
        OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(axioms, IRI.create("urn:g2:inference"));
        OWLReasoner r = factory.createReasoner(o);
        try {
            return r.isConsistent();
        } finally {
            r.dispose();
        }
    }

    /** Instances de chaque concept ; limite en ms si > 0 (Openllet). */
    private static Map<String, Set<String>> realize(OWLReasonerFactory factory, Set<OWLAxiom> axioms, List<OWLClass> concepts,
                                                    long timeoutMs) throws Exception {
        OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(axioms, IRI.create("urn:g2:inference"));
        OWLReasoner r = timeoutMs > 0 ? factory.createReasoner(o, new SimpleConfiguration(timeoutMs)) : factory.createReasoner(o);
        Map<String, Set<String>> out = new HashMap<>();
        try {
            for (OWLClass k : concepts) {
                Set<String> ind = new HashSet<>();
                r.getInstances(k, false).entities().filter(i -> i.isNamed()).forEach(i -> ind.add(i.getIRI().toString()));
                out.put(k.getIRI().toString(), ind);
            }
        } finally {
            r.dispose();
        }
        return out;
    }

    private static State find(List<State> states, String condition, int seed, int cycle) {
        return states.stream().filter(s -> s.condition().equals(condition) && s.seed() == seed && s.cycle() == cycle)
                .findFirst().orElseThrow();
    }

    private static Set<OWLAxiom> union(Set<OWLAxiom> a, Set<OWLAxiom> b) {
        Set<OWLAxiom> u = new HashSet<>(a);
        u.addAll(b);
        return u;
    }

    private static Map<String, Object> quartiles(double[] ms) {
        double[] s = ms.clone();
        Arrays.sort(s);
        return RunMetadata.ordered("median", quantile(s, 0.5), "q1", quantile(s, 0.25), "q3", quantile(s, 0.75),
                "executions", ms);
    }

    private static double quantile(double[] sorted, double p) {
        double pos = p * (sorted.length - 1);
        int lo = (int) Math.floor(pos);
        int hi = (int) Math.ceil(pos);
        return sorted[lo] + (sorted[hi] - sorted[lo]) * (pos - lo);
    }

    private static String sha(Set<String> values) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (String v : new TreeSet<>(values)) {
            md.update((v + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return HexFormat.of().formatHex(md.digest());
    }
}
