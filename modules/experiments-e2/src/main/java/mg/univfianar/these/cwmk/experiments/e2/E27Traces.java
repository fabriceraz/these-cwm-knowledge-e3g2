package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.workload.E2Database;
import org.eclipse.emf.ecore.EObject;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * E2.7 — traçabilité (prop. 5.5, code 5.4, (d) de V2 ; docs/E2-protocole.md, préparation d'E4). Les référentiels
 * des campagnes d'E2.4 ne sont pas conservés : chaque run de C1 et de C2 (10 graines) est rejoué sur le commit courant,
 * et le rejeu est d'abord comparé au run de la campagne (statuts, décisions, taille de O^act à chaque cycle). Contrôles,
 * un élément par objet, décision, action ou cycle :
 * <ul>
 *   <li><b>histoire</b> : tout objet acquis a des décisions ; la première est du cycle de sa provenance ; la dernière
 *       porte son statut courant ;</li>
 *   <li><b>justification</b> : toute décision pour conflit (domainConflict, dataConflict, acquiredConflict) porte sa
 *       justification (définition 5.4, D2-7) ;</li>
 *   <li><b>support</b> : toute action appliquée a un support entièrement confirmé (code 5.4) ;</li>
 *   <li><b>descendance</b> : tout objet confirmé dont la confirmation propage (axiomes traduits ou correspondance) a
 *       une trace de révision ; sa descendance Desc_τ(k) est entièrement présente dans le référentiel ;</li>
 *   <li><b>retrait</b> : tout objet confirmé puis retiré a la trace de son opération Retirer ;</li>
 *   <li><b>changements non tracés</b> : aucun, à chaque cycle ;</li>
 *   <li>invariants des codes 5.1 à 5.4 et D2-11 (version corrigée), sur le référentiel final.</li>
 * </ul>
 * Taux de complétude = éléments conformes / éléments contrôlés (critère : 100 %). Sortie :
 * results/E2/E2.7-traces.{json,csv}.
 */
public final class E27Traces {

    private static final Set<String> CONFLICTS = Set.of("domainConflict", "dataConflict", "acquiredConflict");

    private E27Traces() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        List<E24Main.Condition> conditions = List.of(E24Main.Condition.C1, E24Main.Condition.C2);
        List<Integer> seeds = E24Main.seeds(System.getProperty("e2.e27.seeds", "0-9"));
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        LearningInvariants invariants = new LearningInvariants(
                Files.readString(root.resolve("spec/learning-reinjection.ocl"), StandardCharsets.UTF_8), mm.cwm(), mm.addedPackages());

        Map<String, int[]> totals = new TreeMap<>();
        List<Map<String, Object>> runs = new ArrayList<>();
        List<String> failures = new ArrayList<>();
        try (Connection c = E2Database.open().connection()) {
            E24Main.Simulation sim = new E24Main.Simulation(root, c, new OuladFeatures(c));
            for (E24Main.Condition cond : conditions) {
                for (int g : seeds) {
                    E24Main.Spec base = E24Main.Spec.of(cond);
                    E24Main.Spec spec = new E24Main.Spec(base.label(), base.reinjection(), base.theta(), base.options(),
                            base.s6Target(), base.strategies(), base.cycles(), false);
                    ReinjectionService[] last = new ReinjectionService[1];
                    Map<String, int[]> checks = new TreeMap<>();
                    List<String> runFailures = new ArrayList<>();
                    Map<String, Object> run = sim.run("E2.7", spec, g, (t, service, report, candidates) -> {
                        last[0] = service;
                        check(checks, runFailures, "changements non tracés", report.unrecordedChanges().isEmpty(),
                                "cycle " + t + " : " + report.unrecordedChanges());
                    });
                    Map<String, Object> replay = compareWithCampaign(root, cond, g, run);
                    traces(last[0], checks, runFailures);
                    List<EObject> all = new ArrayList<>();
                    last[0].repository().resource().getAllContents().forEachRemaining(all::add);
                    Map<String, Object> ocl = new LinkedHashMap<>();
                    for (Map.Entry<String, int[]> e : invariants.evaluateAll(all, Variant.CORRECTED).entrySet()) {
                        int[] v = e.getValue();
                        ocl.put(e.getKey(), RunMetadata.ordered("evaluated", v[0], "accepted", v[1], "rejected", v[2], "invalid", v[3]));
                        check(checks, runFailures, "invariants (codes 5.1–5.4, D2-11)", v[2] == 0 && v[3] == 0,
                                e.getKey() + " : " + v[2] + " rejet(s), " + v[3] + " invalide(s)");
                    }
                    checks.forEach((k, v) -> totals.merge(k, v.clone(), (x, y) -> new int[] {x[0] + y[0], x[1] + y[1]}));
                    runFailures.forEach(f -> failures.add(cond + " g" + g + " : " + f));
                    runs.add(RunMetadata.ordered("condition", cond.name(), "seed", g, "replayIdenticalToCampaign",
                            replay.get("identical"), "replayDifferences", replay.get("differences"),
                            "checks", summarize(checks), "invariants", ocl, "failures", runFailures));
                    System.out.printf("[E2.7] %s g%d : rejeu %s, %s%n", cond, g,
                            Boolean.TRUE.equals(replay.get("identical")) ? "identique" : "DIFFÉRENT", summarize(checks));
                }
            }
        }
        int checked = totals.values().stream().mapToInt(v -> v[0]).sum();
        int ok = totals.values().stream().mapToInt(v -> v[1]).sum();
        double rate = checked == 0 ? Double.NaN : (double) ok / checked;
        boolean allReplays = runs.stream().allMatch(r -> Boolean.TRUE.equals(r.get("replayIdenticalToCampaign")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.7/traces", RunMetadata.ordered("conditions",
                conditions.stream().map(Enum::name).toList(), "seeds", seeds, "invariantsVariant", "CORRECTED",
                "campaign", "results/E2/E2.4/runs")));
        out.put("criterion", "complétude des traces = 100 % (prop. 5.5, code 5.4, (d) de V2 ; docs/E2-criteres.md)");
        out.put("checked", checked);
        out.put("complete", ok);
        out.put("completenessRate", rate);
        out.put("byCheck", summarize(totals));
        out.put("allReplaysIdenticalToCampaign", allReplays);
        out.put("verdict", checked > 0 && ok == checked ? "conforme" : "en écart");
        out.put("failures", failures.size() > 200 ? failures.subList(0, 200) : failures);
        out.put("runs", runs);
        Path dir = Files.createDirectories(root.resolve("results/E2"));
        E24Main.JSON.writeValue(dir.resolve("E2.7-traces.json").toFile(), out);
        List<String> csv = new ArrayList<>();
        csv.add("controle,elements,conformes,taux");
        totals.forEach((k, v) -> csv.add("\"" + k + "\"," + v[0] + "," + v[1] + "," + (v[0] == 0 ? "" : String.format(java.util.Locale.ROOT, "%.4f", (double) v[1] / v[0]))));
        Files.write(dir.resolve("E2.7-traces.csv"), csv, StandardCharsets.UTF_8);
        System.out.printf("[E2.7] complétude %d/%d (%.4f), rejeux identiques : %s, verdict %s%n", ok, checked, rate,
                allReplays, out.get("verdict"));
    }

    /** Contrôles d'histoire, de justification, de support, de descendance et de retrait sur le référentiel final. */
    static void traces(ReinjectionService service, Map<String, int[]> checks, List<String> failures) {
        Repository repo = service.repository();
        Map<String, List<E2History.Decision>> history = new TreeMap<>();
        for (E2History.Decision d : E2History.decisions(repo).values()) {
            history.computeIfAbsent(d.object(), k -> new ArrayList<>()).add(d);
            if (CONFLICTS.contains(d.reason())) {
                check(checks, failures, "justification des rejets pour conflit", d.justification() != null && !d.justification().isBlank(),
                        d.object() + "@" + d.cycle() + " " + d.reason() + " sans justification");
            }
        }
        List<EObject> traces = repo.roots("TransformationTrace");
        for (KnowledgeObject k : service.objects().values()) {
            List<E2History.Decision> h = history.getOrDefault(k.id(), List.of());
            h.sort(Comparator.comparingInt(E2History.Decision::cycle));
            EObject provenance = (EObject) CwmObjects.get(k.unit(), "provenance");
            int provCycle = provenance == null ? -1 : ((Number) CwmObjects.get(provenance, "cycle")).intValue();
            boolean histOk = !h.isEmpty() && h.get(0).cycle() == provCycle
                    && h.get(h.size() - 1).status().equals(k.status().literal());
            check(checks, failures, "histoire reconstituée", histOk, k.id() + " : provenance " + provCycle + ", décisions "
                    + h.stream().map(d -> d.cycle() + ":" + d.status()).toList() + ", statut " + k.status().literal());
            boolean onceConfirmed = h.stream().anyMatch(d -> d.status().equals("confirmed"));
            if (k.status() == Status.CONFIRMED) {
                if (!k.axiomObjects().isEmpty() || k.proposal() != null) {
                    boolean traced = traces.stream().anyMatch(t -> "revision".equals(String.valueOf(CwmObjects.get(t, "operation")))
                            && E2History.list(t, "inputs").contains(k.unit()));
                    check(checks, failures, "trace de révision des confirmations", traced, k.id() + " sans trace de révision");
                }
                Set<EObject> desc = descendance(k, traces);
                long detached = desc.stream().filter(o -> o.eResource() == null).count();
                check(checks, failures, "descendance présente", detached == 0, k.id() + " : " + detached + " élément(s) détaché(s)");
            } else if (onceConfirmed) {
                String prefix = "Retirer(" + k.id() + ",";
                boolean traced = traces.stream().flatMap(t -> E2History.list(t, "taggedValue").stream())
                        .anyMatch(tv -> String.valueOf(CwmObjects.get(tv, "value")).startsWith(prefix));
                check(checks, failures, "trace des retraits", traced, k.id() + " retiré sans trace Retirer");
            }
        }
        for (EObject a : repo.roots("ReinjectionAction")) {
            if (!"applied".equals(String.valueOf(CwmObjects.get(a, "mode")))) {
                continue;
            }
            List<EObject> support = E2History.list(a, "support");
            boolean ok = !support.isEmpty() && support.stream()
                    .allMatch(u -> Status.CONFIRMED.literal().equals(String.valueOf(CwmObjects.get(u, "status"))));
            check(checks, failures, "support confirmé des actions appliquées (code 5.4)", ok,
                    E2History.name(a) + " : support " + support.stream().map(E2History::name).toList());
        }
    }

    /** Desc_τ(k) (proposition 5.5) : clôture par les traces dont une entrée est dans l'ensemble. */
    static Set<EObject> descendance(KnowledgeObject k, List<EObject> traces) {
        Set<EObject> desc = Collections.newSetFromMap(new IdentityHashMap<>());
        desc.add(k.unit());
        desc.addAll(k.axiomObjects());
        boolean changed = true;
        while (changed) {
            changed = false;
            for (EObject t : traces) {
                if (E2History.list(t, "inputs").stream().anyMatch(desc::contains)) {
                    for (EObject o : E2History.list(t, "outputs")) {
                        changed |= desc.add(o);
                    }
                    for (EObject o : E2History.list(t, "produced")) {
                        changed |= desc.add(o);
                    }
                }
            }
        }
        return desc;
    }

    /** Rejeu contre le run de la campagne : statuts, décisions et taille de O^act à chaque cycle. */
    static Map<String, Object> compareWithCampaign(Path root, E24Main.Condition cond, int g, Map<String, Object> run)
            throws Exception {
        Path file = root.resolve("results/E2/E2.4/runs/" + cond + "-g" + g + ".json");
        if (!Files.exists(file)) {
            return RunMetadata.ordered("identical", null, "differences", List.of("run de la campagne absent"));
        }
        JsonNode campaign = E24Main.JSON.readTree(file.toFile());
        JsonNode replay = E24Main.JSON.valueToTree(run.get("cycles"));
        List<String> diffs = new ArrayList<>();
        for (int i = 0; i < Math.max(campaign.path("cycles").size(), replay.size()); i++) {
            JsonNode a = campaign.path("cycles").path(i);
            JsonNode b = replay.path(i);
            for (String f : List.of("activeAxioms", "objectsByStatus", "decisions", "actions")) {
                if (!a.path("I5").path(f).equals(b.path("I5").path(f))) {
                    diffs.add("cycle " + (i + 1) + " " + f + " : " + a.path("I5").path(f) + " / " + b.path("I5").path(f));
                }
            }
            if (!a.path("report").path("outcomes").equals(b.path("report").path("outcomes"))) {
                diffs.add("cycle " + (i + 1) + " : sorts des candidats différents");
            }
        }
        return RunMetadata.ordered("identical", diffs.isEmpty(), "differences", diffs);
    }

    private static void check(Map<String, int[]> checks, List<String> failures, String name, boolean ok, String detail) {
        int[] c = checks.computeIfAbsent(name, k -> new int[2]);
        c[0]++;
        if (ok) {
            c[1]++;
        } else {
            failures.add(name + " — " + detail);
        }
    }

    private static Map<String, Object> summarize(Map<String, int[]> checks) {
        Map<String, Object> out = new LinkedHashMap<>();
        checks.forEach((k, v) -> out.put(k, v[1] + "/" + v[0]));
        return out;
    }
}
