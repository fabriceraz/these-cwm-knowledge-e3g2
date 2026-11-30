package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Q6u de docs/G2-criteres.md (D5-13) : F1 des étudiants signalés par le référentiel, Q6a ∪ Q6b, cycles 9 à 16. Se calcule après la campagne,
 * à partir des référentiels et des données, sans rejouer de run. Contrôle : les F1 de Q6a et de Q6b recalculés ici doivent égaler ceux que le
 * run a enregistrés, cycle par cycle ; sinon Q6u n'est pas valide. Usage : G2Q6u &lt;racine&gt;, avec -Dg2.traces=true.
 * Sortie : results/G2/E2G2-Q6u.json.
 */
public final class G2Q6u {

    private static final List<String> CONDITIONS = List.of("C0", "C2", "AA");
    private static final double TOLERANCE = 1e-9;

    private G2Q6u() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>();
        metamodel.add(mm.cwm());
        metamodel.addAll(mm.addedPackages());
        Set<OWLAxiom> expert = E2Oulad.expert(root, G2OntologyCheck.ONTOLOGY);
        Path db = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2", "h2", "S0-g0-w1");
        Map<Integer, Set<String>> deduced = new HashMap<>();
        Map<Integer, Map<String, Boolean>> truths = new HashMap<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        int mismatches = 0;
        try (Connection c = OuladDatabase.openFull(db, root.resolve("data/oulad")).connection()) {
            WindowFeatures data = new WindowFeatures(c);
            G2Abox abox = new G2Abox(c, data, new E3Abox(c, data));
            for (Cycle cy : WindowFeatures.cycles()) {
                if (cy.t() < 9) {
                    continue;
                }
                Map<String, Boolean> truth = new HashMap<>();
                for (WindowInscription i : data.of(cy.presentation(), cy.window())) {
                    if (i.toFollowNext() != null) {
                        truth.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString(), i.toFollowNext());
                    }
                }
                if (truth.isEmpty()) {
                    continue;
                }
                truths.put(cy.t(), truth);
                Set<OWLAxiom> all = new HashSet<>(expert);
                all.addAll(abox.of(cy));
                OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(all, IRI.create("urn:g2:q6u"));
                OWLReasoner r = new ReasonerFactory().createReasoner(o);
                Set<String> a = new HashSet<>();
                r.getInstances(Vocabulary.cls("EtudiantASuivre"), false).entities().forEach(i -> a.add(i.getIRI().toString()));
                r.dispose();
                deduced.put(cy.t(), a);
            }
            for (String condition : CONDITIONS) {
                for (int g = 0; g < 5; g++) {
                    String name = "S0-M0-g" + g + G2Referentials.replicaSuffix(condition);
                    JsonNode run = json.readTree(root.resolve("results/G2/E2G2/" + condition + "/" + name + ".json").toFile());
                    Path xmi = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2", "runs-E2G2-" + condition, name + ".xmi");
                    Map<Integer, Set<String>> predicted = predictions(G2Referentials.load(xmi, metamodel), truths.keySet());
                    Map<String, Object> perCycle = new TreeMap<>();
                    double sum = 0;
                    for (Map.Entry<Integer, Map<String, Boolean>> e : truths.entrySet()) {
                        int t = e.getKey();
                        JsonNode stored = run.path("cycles").get(t - 1).path("Q6");
                        Set<String> b = predicted.getOrDefault(t, Set.of());
                        Set<String> union = new HashSet<>(deduced.get(t));
                        union.addAll(b);
                        double f1a = value(E3Run.f1(deduced.get(t), e.getValue()));
                        double f1b = value(E3Run.f1(b, e.getValue()));
                        double f1u = value(E3Run.f1(union, e.getValue()));
                        boolean same = Math.abs(f1a - stored.path("a").asDouble(0)) < TOLERANCE
                                && Math.abs(f1b - stored.path("b").asDouble(0)) < TOLERANCE;
                        mismatches += same ? 0 : 1;
                        sum += f1u;
                        perCycle.put(String.valueOf(t), RunMetadata.ordered("Q6a", f1a, "Q6b", f1b, "Q6u", f1u, "controle", same));
                    }
                    rows.add(RunMetadata.ordered("condition", condition, "seed", g, "Q6u", sum / truths.size(), "cycles", perCycle));
                    System.out.printf("[Q6u] %s g%d traité%n", condition, g);
                }
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        out.put("commit", System.getProperty("g2.commit"));
        out.put("cyclesEvalues", truths.keySet().stream().sorted().toList());
        out.put("controlesEnEcart", mismatches);
        out.put("runs", rows);
        json.writeValue(root.resolve("results/G2/E2G2-Q6u.json").toFile(), out);
        System.out.println("contrôles en écart : " + mismatches);
    }

    private static double value(Double f1) {
        return f1 == null ? 0 : f1;
    }

    /** Individus des prédictions confirmées à la fin de chaque cycle : dernière décision de l'objet jusqu'à t. */
    static Map<Integer, Set<String>> predictions(Resource resource, Set<Integer> cycles) {
        Map<EObject, Map<Integer, String>> history = new HashMap<>();
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("ReinjectionDecision") && "abox".equals(String.valueOf(CwmObjects.get(o, "entryLevel")))) {
                history.computeIfAbsent((EObject) CwmObjects.get(o, "knowledge"), x -> new TreeMap<>())
                        .put((Integer) CwmObjects.get(o, "cycle"), String.valueOf(CwmObjects.get(o, "status")));
            }
        }
        Map<Integer, Set<String>> out = new HashMap<>();
        for (Map.Entry<EObject, Map<Integer, String>> e : history.entrySet()) {
            Set<String> individuals = new HashSet<>();
            for (Object axiom : (List<?>) CwmObjects.get(e.getKey(), "content")) {
                individuals.add((String) CwmObjects.get((EObject) CwmObjects.get((EObject) axiom, "individual"), "uri"));
            }
            for (int t : cycles) {
                String status = null;
                for (Map.Entry<Integer, String> d : e.getValue().entrySet()) {
                    if (d.getKey() <= t) {
                        status = d.getValue();
                    }
                }
                if ("confirmed".equals(status)) {
                    out.computeIfAbsent(t, x -> new HashSet<>()).addAll(individuals);
                }
            }
        }
        return out;
    }
}
