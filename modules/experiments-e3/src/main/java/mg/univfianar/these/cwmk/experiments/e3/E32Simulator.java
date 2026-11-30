package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.governance.Controller;
import mg.univfianar.these.cwmk.governance.GovernanceParameters;
import mg.univfianar.these.cwmk.governance.Observation;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Expérience E3.2 — les hypothèses de spec/simulateur-reference/simuler.py (profils des stratégies, séries du capteur,
 * indicateurs de réglage, section 6.6) rejouées dans le contrôleur Java, sans apprentissage ni réinjection. Les
 * décisions sont comparées à celles du simulateur par scripts/e3_e32_compare.py.
 *
 * Sortie : results/E3/E3.2-controleur.json.
 */
public final class E32Simulator {

    static final int T = 10;
    static final int T_DERIVE = 6;
    static final List<String> STRATS = List.of("s1", "s2", "s3", "s4", "s5", "s6");
    static final Map<String, Double> COUT = Map.of("s1", 0.25, "s2", 0.45, "s3", 0.10, "s4", 0.40, "s5", 0.15, "s6", 0.30);
    static final List<String> CIBLES = List.of("ES", "EA", "EE", "MO", "PR", "IN");
    static final Map<String, Set<String>> COUVRE = Map.of("s1", Set.of("EA", "EE", "ES"), "s2", Set.of("MO", "PR"),
            "s3", Set.of("EE", "MO"), "s4", Set.of("ES", "EA", "EE"), "s5", Set.of("MO", "PR"), "s6", Set.of("ES", "IN"));
    static final Map<String, double[]> AVANT = Map.of("s1", new double[] {0.95, 0.80}, "s2", new double[] {0.25, 0.50},
            "s3", new double[] {1.00, 0.90}, "s4", new double[] {0.90, 0.70}, "s5", new double[] {1.00, 0.60},
            "s6", new double[] {0.92, 0.50});
    static final Map<String, double[]> APRES = Map.of("s1", new double[] {0.70, 0.30}, "s2", new double[] {0.25, 0.50},
            "s3", new double[] {1.00, 0.50}, "s4", new double[] {0.88, 0.70}, "s5", new double[] {1.00, 0.60},
            "s6", new double[] {0.75, 0.20});
    static final double[] PI_ES = {0.12, 0.13, 0.12, 0.13, 0.12, 0.24, 0.25, 0.24, 0.25, 0.24};
    static final double[] NU = {0.03, 0.03, 0.04, 0.03, 0.03, 0.07, 0.07, 0.06, 0.07, 0.07};
    static final double[] PI_EA = {0.61, 0.60, 0.61, 0.62, 0.61, 0.48, 0.47, 0.48, 0.47, 0.48};
    static final double[] D = {0.00, 0.00, 0.02, 0.00, 0.02, 0.10, 0.25, 0.04, 0.02, 0.00};
    static final double[] E = {0.10, 0.20, 0.20, 0.15, 0.20, 0.30, 0.30, 0.50, 0.55, 0.50};
    static final List<String> CHAINE = List.of("souple", "nominale", "stricte");

    private E32Simulator() {
    }

    /** Paramètres de la section 6.6 (simuler.py) : B = 1, chaîne de trois politiques, position initiale nominale. */
    static GovernanceParameters parameters() {
        return new GovernanceParameters(0.35, 0.25, 0.25, 0.15, 1.0, 0.60, 0.5, 0.02, 0.90, 0.60, 2, 1.0, 0.01, 0.08,
                0.15, 0.05, 0.40, 3, 3, 4, 3, 2, 0, CIBLES);
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E3"));

        List<Controller.Strategy> catalogue = STRATS.stream().map(s -> new Controller.Strategy(s, COUT.get(s))).toList();
        Controller controller = new Controller(parameters(), catalogue);
        List<Map<String, Object>> cycles = new ArrayList<>();
        for (int t = 1; t <= T; t++) {
            Map<String, double[]> profile = t >= T_DERIVE ? APRES : AVANT;
            Map<String, Observation> obs = new LinkedHashMap<>();
            for (String s : controller.currentStrategies()) {
                obs.put(s, Observation.profile(profile.get(s)[0], profile.get(s)[1], COUVRE.get(s), COUT.get(s)));
            }
            Map<String, Double> sensor = new LinkedHashMap<>();
            sensor.put("pi:ES", PI_ES[t - 1]);
            sensor.put("pi:EA", PI_EA[t - 1]);
            sensor.put("nu:Etudiant", NU[t - 1]);
            double cost = controller.currentStrategies().stream().mapToDouble(COUT::get).sum();
            Controller.Decision d = controller.decide(obs, sensor, D[t - 1], E[t - 1]);
            List<String> delta = CIBLES.stream().filter(d.driftConcepts()::contains).toList();
            List<String> admissible = new ArrayList<>(new TreeSet<>(d.scores().stream()
                    .filter(Controller.Score::admissible).map(Controller.Score::strategy).toList()));
            Map<String, Object> scores = new LinkedHashMap<>();
            for (Controller.Score s : d.scores()) {
                scores.put(s.strategy(), RunMetadata.ordered("U", s.estimatedUtility(), "ind", s.index(),
                        "coh", s.estimatedCoherence(), "adm", s.admissible()));
            }
            Map<String, Object> evaluations = new LinkedHashMap<>();
            d.evaluations().forEach((s, v) -> evaluations.put(s, RunMetadata.ordered("coh", v.coherence(),
                    "cov", v.coverage(), "stab", v.stability(), "cost", v.cost(), "U", v.utility())));
            cycles.add(RunMetadata.ordered("t", t, "S", new ArrayList<>(new TreeSet<>(d.executed())), "A", d.alarm() ? 1 : 0,
                    "delta", delta, "gamma", d.gamma(), "adm", admissible, "Snext", new ArrayList<>(new TreeSet<>(d.next())),
                    "pol", CHAINE.get(d.position() - 1), "d", d.d(), "e", d.e(), "regle", d.rule(), "cout", cost,
                    "evaluations", evaluations, "scores", scores));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E3.2/controleur", Map.of(
                "spec/simulateur-reference/simuler.py", E3Files.sha256(root.resolve("spec/simulateur-reference/simuler.py")))));
        out.put("cycles", cycles);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E3.2-controleur.json").toFile(), out);
        System.out.printf("[E3.2] contrôleur : %d cycles rejoués ; comparer avec scripts/e3_e32_compare.py%n", T);
    }
}
