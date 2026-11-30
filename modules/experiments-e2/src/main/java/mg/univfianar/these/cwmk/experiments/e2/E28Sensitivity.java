package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.workload.E2Database;
import mg.univfianar.these.cwmk.workload.Workload;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * E2.8 — sensibilité à θ (docs/E2-protocole.md ; descriptif : ni test ni correction, docs/E2-criteres.md). Grille
 * θ_acc ∈ {0,7 ; 0,85 ; 0,95} × r ∈ {1 ; 2 ; 3} × w ∈ {2 ; 3}, θ_rej = 0,5, ρ = ∅, r = 1 pour les assertions (D2-5) ;
 * politique C2 (algorithme 1), s1 à s6, 4 cycles, 10 graines. Indicateurs : sûreté (I1, I2), utilité (I4b ; I3 par
 * une exécution de W, seulement pour un état qui porte une structure SQL — sinon la base interrogée est celle de C0,
 * D2-22), taille (I5). Reprenable : {@code results/E2/E2.8/runs/<point>-g<graine>.json}, puis synthèse
 * {@code results/E2/E2.8-sensibilite.{json,csv}}.
 */
public final class E28Sensitivity {

    static final double[] ACC = {0.7, 0.85, 0.95};
    static final int[] R = {1, 2, 3};
    static final int[] W = {2, 3};

    private E28Sensitivity() {
    }

    static String label(double acc, int r, int w) {
        return String.format(Locale.ROOT, "acc%.2f-r%d-w%d", acc, r, w);
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        List<Integer> seeds = E24Main.seeds(System.getProperty("e2.e28.seeds", "0-9"));
        Path out = Files.createDirectories(root.resolve("results/E2/E2.8"));
        String commit = String.valueOf(RunMetadata.collect(root, "E2.8", Map.of()).get("gitCommit"));
        List<Map<String, Object>> points = new ArrayList<>();
        try (Connection c = E2Database.open().connection()) {
            List<String> recovered = E24Structures.recover(c);
            if (!recovered.isEmpty()) {
                System.out.println("[E2.8] base restaurée après interruption : " + recovered);
            }
            E24Main.Simulation sim = new E24Main.Simulation(root, c, new OuladFeatures(c));
            List<Workload.Query> w = null;
            for (double acc : ACC) {
                for (int r : R) {
                    for (int win : W) {
                        String label = label(acc, r, win);
                        String only = System.getProperty("e2.e28.only");
                        if (only != null && !only.equals(label)) {
                            continue; // essai sur un seul point
                        }
                        Theta theta = new Theta(0.5, acc, r, 1, win, Set.of(), Theta.theta0().statisticTolerance());
                        E24Main.Spec spec = new E24Main.Spec(label, true, theta, ReinjectionService.Options.standard(), null,
                                E2Oulad.STRATEGIES, E2Database.CYCLES.size(), true);
                        List<JsonNode> runs = new ArrayList<>();
                        for (int g : seeds) {
                            Path file = out.resolve("runs/" + label + "-g" + g + ".json");
                            if (!E24Main.reusable(file, commit)) {
                                Files.createDirectories(file.getParent());
                                E24Main.JSON.writeValue(file.toFile(), sim.run("E2.8", spec, g, null));
                            }
                            JsonNode run = E24Main.JSON.readTree(file.toFile());
                            runs.add(run);
                            // I3 : seulement si l'état d'un cycle évalué porte une structure SQL (une exécution de W).
                            for (JsonNode cyc : run.path("cycles")) {
                                if (cyc.path("evaluation").path("sqlState").path("structures").size() == 0) {
                                    continue;
                                }
                                int e = cyc.path("cycle").asInt() + 1;
                                Path wf = out.resolve("W/" + label + "-g" + g + "-e" + e + ".json");
                                if (!E24Main.reusable(wf, commit)) {
                                    Files.createDirectories(wf.getParent());
                                    if (w == null) {
                                        w = Workload.load();
                                    }
                                    E24Main.JSON.writeValue(wf.toFile(), E24Main.workload(root, "E2.8", c, w, run, label, g, e, 0, 1));
                                }
                            }
                        }
                        points.add(summarize(label, theta, runs));
                    }
                }
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metadata", RunMetadata.collect(root, "E2.8/sensibilite", RunMetadata.ordered("grid",
                RunMetadata.ordered("thetaAcc", ACC, "r", R, "w", W, "thetaRej", 0.5, "rAssertions", 1, "rho", "∅"),
                "seeds", seeds, "note", "descriptif : ni test ni correction (docs/E2-criteres.md) ; aucun verdict",
                "rawCommits", List.of(commit))));
        result.put("points", points);
        E24Main.JSON.writeValue(root.resolve("results/E2/E2.8-sensibilite.json").toFile(), result);
        List<String> csv = new ArrayList<>();
        csv.add("point,theta_acc,r,w,cycles_incoherents,nouveaux_insatisfiables,rejets_a_tort,confirmations,retraits,"
                + "confirmes_c4,quarantaine_c4,rejetes_c4,axiomes_actifs_c4,structures_sql_max,f1_e3,f1_e4,"
                + "reinjection_s,etats_avec_structure");
        for (Map<String, Object> p : points) {
            csv.add(String.join(",", List.of(String.valueOf(p.get("point")), String.valueOf(p.get("thetaAcc")),
                    String.valueOf(p.get("r")), String.valueOf(p.get("w")), String.valueOf(p.get("inconsistentCycles")),
                    String.valueOf(p.get("newlyUnsatisfiable")), String.valueOf(p.get("wrongfulRejections")),
                    String.valueOf(p.get("confirmations")), String.valueOf(p.get("retirements")),
                    fmt(p.get("confirmedC4")), fmt(p.get("tentativeC4")), fmt(p.get("rejectedC4")), fmt(p.get("activeAxiomsC4")),
                    String.valueOf(p.get("sqlStructuresMax")), fmt(p.get("f1E3")), fmt(p.get("f1E4")),
                    fmt(p.get("reinjectionSecondsPerRun")), String.valueOf(p.get("statesWithStructures")))));
        }
        Files.write(root.resolve("results/E2/E2.8-sensibilite.csv"), csv, StandardCharsets.UTF_8);
        System.out.printf("[E2.8] %d points, %d graines%n", points.size(), seeds.size());
    }

    /** Indicateurs d'un point de la grille, sur les graines (sommes, ou moyennes « par run »). */
    static Map<String, Object> summarize(String label, Theta theta, List<JsonNode> runs) {
        int inconsistent = 0;
        int unsat = 0;
        long wrongful = 0;
        int confirmations = 0;
        int retirements = 0;
        int structuresMax = 0;
        int statesWithStructures = 0;
        double conf4 = 0;
        double tent4 = 0;
        double rej4 = 0;
        double act4 = 0;
        double f1e3 = 0;
        double f1e4 = 0;
        double seconds = 0;
        boolean disagreement = false;
        for (JsonNode run : runs) {
            disagreement |= run.path("disagreements").size() > 0;
            for (JsonNode cyc : run.path("cycles")) {
                int t = cyc.path("cycle").asInt();
                if (!cyc.path("I1").path("consistent").asBoolean(true)) {
                    inconsistent++;
                }
                unsat += cyc.path("I1").path("newlyUnsatisfiable").size();
                confirmations += cyc.path("report").path("confirmations").asInt();
                retirements += cyc.path("report").path("retirements").asInt();
                seconds += cyc.path("I6").path("reinjectionSeconds").asDouble();
                int s = cyc.path("I5").path("sqlStructures").asInt();
                structuresMax = Math.max(structuresMax, s);
                JsonNode ev = cyc.path("evaluation");
                if (!ev.isMissingNode()) {
                    wrongful += ev.path("I2").path("wrongfulRejections").asLong();
                    if (ev.path("sqlState").path("structures").size() > 0) {
                        statesWithStructures++;
                    }
                    if (t + 1 == 3) {
                        f1e3 += ev.path("I4b").path("f1").asDouble();
                    } else if (t + 1 == 4) {
                        f1e4 += ev.path("I4b").path("f1").asDouble();
                    }
                }
                if (t == 4) {
                    JsonNode st = cyc.path("I5").path("objectsByStatus");
                    conf4 += st.path("confirmed").asInt();
                    tent4 += st.path("tentative").asInt();
                    rej4 += st.path("rejected").asInt();
                    act4 += cyc.path("I5").path("activeAxioms").asInt();
                }
            }
        }
        int n = runs.size();
        return RunMetadata.ordered("point", label, "thetaAcc", theta.thetaAcc(), "r", theta.r(), "w", theta.w(),
                "runs", n, "inconsistentCycles", inconsistent, "newlyUnsatisfiable", unsat, "wrongfulRejections", wrongful,
                "confirmations", confirmations, "retirements", retirements, "confirmedC4", conf4 / n, "tentativeC4", tent4 / n,
                "rejectedC4", rej4 / n, "activeAxiomsC4", act4 / n, "sqlStructuresMax", structuresMax,
                "statesWithStructures", statesWithStructures, "f1E3", f1e3 / n, "f1E4", f1e4 / n,
                "reinjectionSecondsPerRun", seconds / n, "reasonerDisagreements", disagreement);
    }

    private static String fmt(Object v) {
        return v instanceof Number x ? String.format(Locale.ROOT, "%.4f", x.doubleValue()) : String.valueOf(v);
    }
}
