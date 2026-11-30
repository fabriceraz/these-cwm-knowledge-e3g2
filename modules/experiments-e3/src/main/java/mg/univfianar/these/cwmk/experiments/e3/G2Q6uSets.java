package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.eclipse.emf.ecore.EPackage;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Ensembles de Q6u par inscription, pour le bootstrap de K2-qualité (procédure de K-qualité d'E2 : rééchantillonnage des inscriptions,
 * stratifié par module). Même calcul que G2Q6u. Contrôle : sur chaque cycle évalué de chaque run, le F1 de Q6a et celui de Q6b
 * recalculés à partir des ensembles exportés doivent égaler ceux que le run a enregistrés.
 *
 * <p>Usage : G2Q6uSets &lt;racine&gt; [&lt;campagne&gt; &lt;scénario&gt; &lt;premier cycle&gt; &lt;dernier cycle&gt;], avec -Dg2.traces=true. Par défaut,
 * E2G2 sur S0, cycles 9 à 16. Sous S2, une base et une ABox par graine de données (D5-20) ; sous l'essai à blanc, cycles 1 à 8 et garde
 * g2.lastCycle = 8 (S11). Conditions lues : C0, C2, C2v1 et A/A, celles qui existent. Sortie : results/G2/&lt;campagne&gt;-Q6u-ensembles.json.
 *
 * <p>Option {@value #CONDITIONS_PROPERTY} (lot 3, D1, écart D5-57), absente par défaut : liste d'autres conditions, séparées par des
 * virgules, par exemple C1. Le calcul est le même ; la sortie va dans results/G2/&lt;campagne&gt;-Q6u-ensembles-&lt;conditions&gt;.json et
 * nomme ses conditions, si bien que la sortie gelée n'est jamais réécrite. Sans l'option, rien ne change.
 */
public final class G2Q6uSets {

    private static final List<String> CONDITIONS = List.of("C0", "C2", "C2v1", "AA");
    static final String CONDITIONS_PROPERTY = "g2.q6uConditions";
    private static final double TOLERANCE = 1e-9;

    private G2Q6uSets() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        String campaign = args.length > 4 ? args[1] : "E2G2";
        String scenario = args.length > 4 ? args[2] : "S0";
        int first = args.length > 4 ? Integer.parseInt(args[3]) : 9;
        int last = args.length > 4 ? Integer.parseInt(args[4]) : 16;
        if (last <= 8) {
            System.setProperty("g2.lastCycle", "8");
        }
        boolean seededData = scenario.equals("S2");
        int seed0 = seededData ? 10 : 0;
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        ObjectMapper json = new ObjectMapper();
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>();
        metamodel.add(mm.cwm());
        metamodel.addAll(mm.addedPackages());
        Set<OWLAxiom> expert = E2Oulad.expert(root, G2OntologyCheck.ontology());
        Path local = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");

        Map<String, Object> cycles = new TreeMap<>();
        Map<String, Set<String>> deduced = new TreeMap<>();
        Map<String, Map<String, Boolean>> truths = new TreeMap<>();
        Set<Integer> evaluatedCycles = new TreeSet<>();
        for (int g = seed0; g < seed0 + (seededData ? 5 : 1); g++) {
            Path db = seededData ? local.resolve("h2").resolve(scenario + "-g" + g) : local.resolve("h2").resolve("S0-g0-w1");
            Path csv = seededData ? local.resolve("data").resolve(scenario + "-g" + g) : root.resolve("data/oulad");
            if (seededData && !Files.exists(db)) {
                continue;
            }
            try (Connection c = OuladDatabase.openFull(db, csv).connection()) {
                WindowFeatures data = new WindowFeatures(c);
                G2Abox abox = new G2Abox(c, data, new E3Abox(c, data));
                for (Cycle cy : WindowFeatures.cycles()) {
                    if (cy.t() < first || cy.t() > last) {
                        continue;
                    }
                    Map<String, Object> inscriptions = new TreeMap<>();
                    Map<String, Boolean> truth = new TreeMap<>();
                    for (WindowInscription i : data.of(cy.presentation(), cy.window())) {
                        if (i.toFollowNext() != null) {
                            String iri = Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString();
                            truth.put(iri, i.toFollowNext());
                            inscriptions.put(iri, Map.of("module", i.module(), "verite", i.toFollowNext()));
                        }
                    }
                    if (truth.isEmpty()) {
                        continue;
                    }
                    Set<OWLAxiom> all = new HashSet<>(expert);
                    all.addAll(abox.of(cy));
                    OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(all, IRI.create("urn:g2:q6u"));
                    OWLReasoner r = new ReasonerFactory().createReasoner(o);
                    Set<String> a = new TreeSet<>();
                    if (r.isConsistent()) {
                        r.getInstances(Vocabulary.cls("EtudiantASuivre"), false).entities().forEach(x -> a.add(x.getIRI().toString()));
                    }
                    r.dispose();
                    String key = key(seededData, g, cy.t());
                    deduced.put(key, a);
                    truths.put(key, truth);
                    evaluatedCycles.add(cy.t());
                    cycles.put(key, Map.of("presentation", cy.presentation(), "cycle", cy.t(), "inscriptions", inscriptions, "deduits", a));
                    System.out.printf("[Q6u-ensembles] %s : %d inscriptions étiquetées%n", key, truth.size());
                }
            }
        }

        List<String> conditions = conditions(System.getProperty(CONDITIONS_PROPERTY));
        List<Map<String, Object>> runs = new ArrayList<>();
        int mismatches = 0;
        for (String condition : conditions) {
            for (int g = seed0; g < seed0 + 5; g++) {
                String name = scenario + "-M0-g" + g + G2Referentials.replicaSuffix(condition);
                Path runJson = root.resolve("results/G2/" + campaign + "/" + condition + "/" + name + ".json");
                Path xmi = local.resolve("runs-" + campaign + "-" + condition).resolve(name + ".xmi");
                if (!Files.exists(runJson) || !G2Referentials.exists(xmi)) {
                    continue;
                }
                JsonNode run = json.readTree(runJson.toFile());
                Map<Integer, Set<String>> predicted = G2Q6u.predictions(G2Referentials.load(xmi, metamodel), evaluatedCycles);
                Map<String, Object> perCycle = new TreeMap<>();
                double sum = 0;
                int n = 0;
                boolean same = true;
                for (int t : evaluatedCycles) {
                    String key = key(seededData, g, t);
                    Map<String, Boolean> truth = truths.get(key);
                    Set<String> b = new TreeSet<>(predicted.getOrDefault(t, Set.of()));
                    b.retainAll(truth.keySet()); // seules les inscriptions étiquetées comptent dans F1
                    Set<String> u = new HashSet<>(deduced.get(key));
                    u.addAll(b);
                    Double f1u = E3Run.f1(u, truth);
                    sum += f1u == null ? 0 : f1u;
                    n++;
                    JsonNode q6 = run.path("cycles").get(t - 1).path("Q6");
                    Double f1a = E3Run.f1(deduced.get(key), truth);
                    Double f1b = E3Run.f1(b, truth);
                    same &= Math.abs((f1a == null ? 0 : f1a) - q6.path("a").asDouble(0)) < TOLERANCE
                            && Math.abs((f1b == null ? 0 : f1b) - q6.path("b").asDouble(0)) < TOLERANCE;
                    perCycle.put(String.valueOf(t), b);
                }
                mismatches += same ? 0 : 1;
                runs.add(Map.of("condition", condition, "seed", g, "Q6u", n == 0 ? 0 : sum / n, "controle", same, "predits", perCycle,
                        "donnees", seededData ? String.valueOf(g) : "0"));
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        out.put("commit", System.getProperty("g2.commit"));
        out.put("campagne", campaign);
        out.put("scenario", scenario);
        if (!conditions.equals(CONDITIONS)) {
            out.put("conditions", conditions);
        }
        out.put("cyclesEvalues", evaluatedCycles);
        out.put("controlesEnEcart", mismatches);
        out.put("cycles", cycles);
        out.put("runs", runs);
        json.writeValue(root.resolve("results/G2/" + outputName(campaign, conditions)).toFile(), out);
        System.out.println("contrôles en écart : " + mismatches);
    }

    /** Conditions lues : celles de la campagne gelée, sauf si l'option en donne d'autres. */
    static List<String> conditions(String property) {
        if (property == null || property.isBlank()) {
            return CONDITIONS;
        }
        List<String> listed = new ArrayList<>();
        for (String c : property.split(",", -1)) {
            String t = c.trim();
            if (!t.matches("[A-Za-z0-9]+") || listed.contains(t)) {
                throw new IllegalArgumentException(CONDITIONS_PROPERTY + " : condition illisible ou répétée « " + c + " »");
            }
            listed.add(t);
        }
        return List.copyOf(listed);
    }

    /** Nom de la sortie : le fichier gelé pour les conditions de la campagne, un autre nom, qui les nomme, sinon. */
    static String outputName(String campaign, List<String> conditions) {
        String base = campaign + "-Q6u-ensembles";
        return conditions.equals(CONDITIONS) ? base + ".json" : base + "-" + String.join("-", conditions) + ".json";
    }

    /** Clé d'un jeu de données et d'un cycle : la graine sous S2, un jeu unique sinon. */
    static String key(boolean seededData, int seed, int cycle) {
        return (seededData ? seed : 0) + ":" + cycle;
    }
}
