package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.governance.Controller;
import mg.univfianar.these.cwmk.governance.Criteria;
import mg.univfianar.these.cwmk.governance.GovernanceInvariants;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.governance.GovernanceParameters;
import mg.univfianar.these.cwmk.governance.ThresholdRule;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Expérience E3.6 — traces et rejouabilité (proposition 6.5, docs/E3-protocole.md), sans run nouveau :
 * <ol>
 *   <li><b>rejeu depuis les enregistrements du run</b> (critère d'E3.6) : pour chaque run gouverné (M3, M4, variantes
 *       d'E3.4), un contrôleur neuf reçoit, cycle par cycle, la politique de gouvernance, les coûts a priori, les
 *       évaluations, les coûts observés et les indicateurs enregistrés ; la décision rejouée (alarme, γ_t, estimations,
 *       admissibilité, indice, S_{t+1}, position) est comparée exactement à la décision enregistrée ;</li>
 *   <li><b>rejeu depuis le seul référentiel</b> (XMI, préparation d'E4) : mêmes entrées lues dans GovernancePolicy,
 *       StrategyEvaluation, Indicator et LearningConfiguration ; ce que le métamodèle n'enregistre pas (période du
 *       capteur, mode et options du contrôleur, concepts des retenus pour V-ciblé, coût brut d'une stratégie dont
 *       C_cost = 1) est pris dans la configuration du run et compté (D3-25) ;</li>
 *   <li><b>invariants</b> sur chaque référentiel final : codes 5.1–5.4 corrigés et {@code decisionUnique} (D2-11),
 *       codes 6.1 et 6.2 corrigés ; empreinte SHA-256 du référentiel comparée à celle du run.</li>
 * </ol>
 * Recalcul partiel des évaluations (équations 6.2, 6.3, 6.5, 6.6) à partir des comptes enregistrés ; C_stab n'est pas
 * recalculable (les classes retenues ne sont enregistrées que par leur nombre).
 *
 * <p>Sorties : results/E3/E3.6-traces.json, results/E3/E3.6-runs.csv.
 */
public final class E36Traces {

    private static final ObjectMapper M = E3Phase0DryRun.JSON;
    private static final double EPS = 1e-12;

    private E36Traces() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = root.resolve("results/E3");
        Path local = Path.of(System.getenv().getOrDefault("LOCALAPPDATA", "/tmp"), "cwmk-e3", "runs");
        int limit = Integer.getInteger("e3.e36.limit", Integer.MAX_VALUE);

        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        LearningInvariants learning = new LearningInvariants(
                Files.readString(root.resolve("spec/learning-reinjection.ocl"), StandardCharsets.UTF_8), mm.cwm(), mm.addedPackages());
        GovernanceInvariants governance = new GovernanceInvariants(
                Files.readString(root.resolve(E30Invariants.GOVERNANCE_OCL), StandardCharsets.UTF_8), mm.cwm(), mm.addedPackages());

        // Runs : E3.3 et E3.4 ; les 20 runs principaux de S0 (M1, M4) dont le XMI avait été écrasé sont pris dans la
        // réexécution (D3-24), dont les enregistrements sont aussi comparés à ceux d'E3.3.
        Map<String, Path> runs = new TreeMap<>();
        for (String d : List.of("results/E3/E3.3/runs", "results/E3/E3.4/runs")) {
            try (var s = Files.list(root.resolve(d))) {
                s.filter(p -> p.toString().endsWith(".json")).forEach(p -> runs.put(stem(p), p));
            }
        }
        Map<String, Path> reexec = new TreeMap<>();
        Path rx = root.resolve("results/E3/E3.6/reexec/runs");
        if (Files.isDirectory(rx)) {
            try (var s = Files.list(rx)) {
                s.filter(p -> p.toString().endsWith(".json")).forEach(p -> reexec.put(stem(p), p));
            }
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, int[]> invariantTotals = new TreeMap<>();
        // Comparateurs sans contrôleur (M0, M1, M1-ind, M2, F) : hors du champ d'E3.6 (M4 et ses ablations, M3), rapportés
        // à part ; « origine » (code 6.2) y est rejeté par construction (aucune GovernanceDecision ne choisit κ_{t+1}).
        Map<String, int[]> comparatorTotals = new TreeMap<>();
        int[] replay = new int[2];
        int[] replayXmi = new int[2];
        int[] firstConfig = new int[2];
        int[] chainOk = new int[2];
        int[] evalChecks = new int[2];
        int[] xmiRecords = new int[2];
        int[] hashes = new int[2];
        int[] reexecIdentical = new int[2];
        Map<String, Integer> complements = new TreeMap<>();
        Map<String, String> expectedViolations = new TreeMap<>();
        List<String> failures = new ArrayList<>();
        int done = 0;
        for (Map.Entry<String, Path> r : runs.entrySet()) {
            if (done++ >= limit) {
                break;
            }
            String name = r.getKey();
            JsonNode run = M.readTree(r.getValue().toFile());
            JsonNode conf = run.path("metadata").path("configuration");
            String method = conf.path("method").asText();
            boolean governed = !List.of("M0", "M1", "M1ind", "M2").contains(method) && !method.matches("F\\d");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("run", name);
            row.put("method", method);
            row.put("governed", governed);

            // 1. Rejeu depuis les enregistrements du run.
            if (governed) {
                Controller c = controller(conf, run, null);
                JsonNode cycles = run.path("cycles");
                boolean first = c.currentStrategies().equals(strings(cycles.get(0).path("configuration").path("strategies")));
                count(firstConfig, first, failures, name + " : κ_1 différente");
                int same = 0;
                boolean deltaHold = conf.path("variant").path("deltaL").asBoolean(false);
                List<Set<String>> drifts = new ArrayList<>();
                for (int i = 0; i < cycles.size(); i++) {
                    JsonNode cy = cycles.get(i);
                    if (cy.has("expertRevision")) {
                        c.restartSensor();
                    }
                    if (i > 0) {
                        boolean chained = strings(cy.path("configuration").path("strategies"))
                                .equals(strings(cycles.get(i - 1).path("governance").path("next")));
                        count(chainOk, chained, failures, name + " cycle " + cy.path("cycle").asInt() + " : S_t ≠ S_{t-1}^next");
                    }
                    Controller.Decision d = c.replay(evaluations(cy.path("governance").path("evaluations")), costs(cy),
                            concepts(cy), sensor(cy.path("sensor")), cy.path("policyIndicators").path("d").asDouble(),
                            cy.path("policyIndicators").path("e").asDouble());
                    boolean ok = governanceNode(recorded(d)).equals(governanceNode(cy.path("governance")));
                    if (ok) {
                        same++;
                    } else {
                        failures.add(name + " cycle " + cy.path("cycle").asInt() + " : décision rejouée différente");
                    }
                    drifts.add(d.driftConcepts());
                    if (!method.equals("M3")) {
                        // ω_t : concepts signalés au cycle, ou pendant les L derniers cycles sous V-δL.
                        Set<String> weighted = new LinkedHashSet<>(d.driftConcepts());
                        if (deltaHold) {
                            for (int u = Math.max(0, drifts.size() - c.parameters().driftDuration()); u < drifts.size(); u++) {
                                weighted.addAll(drifts.get(u));
                            }
                        }
                        recompute(c.parameters(), cy, d, weighted, evalChecks, failures, name);
                    }
                }
                replay[0] += cycles.size();
                replay[1] += same;
                row.put("decisions", cycles.size());
                row.put("replayedIdentical", same);
            }

            // 2. et 3. Référentiel : empreinte, rejeu depuis le XMI, invariants.
            String xmiName = name + ".xmi";
            JsonNode recordsForXmi = run;
            if (reexec.containsKey(name)) {
                JsonNode again = M.readTree(reexec.get(name).toFile());
                boolean identical = comparable(again).equals(comparable(run));
                count(reexecIdentical, identical, failures, name + " : réexécution différente du run d'E3.3");
                row.put("reexecutionIdentical", identical);
                recordsForXmi = again;
            }
            Path xmi = local.resolve(xmiName);
            String expected = recordsForXmi.path("metadata").path("configuration").path("referentielSha256").asText();
            boolean hashOk = Files.exists(xmi) && E3Files.sha256(xmi).equals(expected);
            count(hashes, hashOk, failures, name + " : référentiel absent ou d'empreinte différente");
            row.put("referentiel", xmi.getFileName().toString());
            row.put("referentielHash", hashOk);
            if (hashOk) {
                ResourceSet rs = resourceSet(mm);
                Resource res = rs.getResource(URI.createFileURI(xmi.toString()), true);
                List<EObject> all = new ArrayList<>();
                res.getAllContents().forEachRemaining(all::add);
                Map<String, Object> inv = new LinkedHashMap<>();
                List<Map.Entry<String, int[]>> counts = new ArrayList<>(learning.evaluateAll(all, Variant.CORRECTED).entrySet());
                counts.addAll(governance.evaluateAll(all, Variant.CORRECTED).entrySet());
                boolean invOk = true;
                // η_coh = 0 (ablations Aeta et Acoh, D3-23) viole par construction « 0 < admissibilityThreshold » du code
                // 6.1 (parametres) : ce rejet, unique, est attendu et compté à part.
                boolean etaZero = conf.path("variant").path("etaCoh").isNumber() && conf.path("variant").path("etaCoh").asDouble() == 0;
                for (Map.Entry<String, int[]> e : counts) {
                    int[] v = e.getValue().clone();
                    if (etaZero && e.getKey().equals("code-6.1/parametres") && v[2] == 1) {
                        expectedViolations.merge(name, e.getKey(), (a, b) -> a);
                        v[2] = 0;
                        v[1]++;
                        inv.put(e.getKey() + " (rejet attendu, η_coh = 0)", "1");
                    }
                    (governed ? invariantTotals : comparatorTotals).merge(e.getKey(), v.clone(),
                            (a, b) -> new int[] {a[0] + b[0], a[1] + b[1], a[2] + b[2], a[3] + b[3]});
                    inv.put(e.getKey(), v[0] + "/" + v[1] + "/" + v[2] + "/" + v[3]);
                    boolean byConstruction = !governed && e.getKey().equals("code-6.2/origine") && v[3] == 0;
                    if (!byConstruction && (v[2] != 0 || v[3] != 0)) {
                        invOk = false;
                        failures.add(name + " : " + e.getKey() + " " + v[2] + " rejet(s), " + v[3] + " invalide(s)");
                    }
                }
                row.put("invariantsSatisfied", invOk);
                row.put("invariants", inv);
                Map<String, Object> rec = xmiRecords(res, recordsForXmi, governed);
                boolean recOk = Boolean.TRUE.equals(rec.get("consistent"));
                count(xmiRecords, recOk, failures, name + " : référentiel incohérent avec les enregistrements " + rec);
                row.put("xmiRecords", rec);
                if (governed) {
                    Map<String, Object> rx2 = replayFromXmi(res, recordsForXmi, complements);
                    replayXmi[0] += (int) rx2.get("decisions");
                    replayXmi[1] += (int) rx2.get("identical");
                    row.put("replayFromReferentiel", rx2);
                }
                res.unload();
            }
            rows.add(row);
            System.out.printf("[E3.6] %s : rejeu %s, XMI %s, invariants %s%n", name,
                    governed ? row.get("replayedIdentical") + "/" + row.get("decisions") : "—",
                    row.containsKey("replayFromReferentiel") ? ((Map<?, ?>) row.get("replayFromReferentiel")).get("identical") : "—",
                    row.get("invariantsSatisfied"));
        }

        Map<String, Object> inv = new LinkedHashMap<>();
        invariantTotals.forEach((k, v) -> inv.put(k, RunMetadata.ordered("evaluated", v[0], "accepted", v[1], "rejected", v[2],
                "invalid", v[3])));
        boolean invAll = invariantTotals.values().stream().allMatch(v -> v[2] == 0 && v[3] == 0);
        Map<String, Object> comparators = new LinkedHashMap<>();
        comparatorTotals.forEach((k, v) -> comparators.put(k, RunMetadata.ordered("evaluated", v[0], "accepted", v[1],
                "rejected", v[2], "invalid", v[3])));
        boolean replayAll = replay[0] > 0 && replay[0] == replay[1];
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E3.6/traces", RunMetadata.ordered(
                "sources", List.of("results/E3/E3.3/runs", "results/E3/E3.4/runs", "results/E3/E3.6/reexec/runs (D3-24)"),
                "referentiels", local.toString(), "invariantsVariant", "CORRECTED",
                "invariantsFiles", Map.of("spec/learning-reinjection.ocl", E3Files.sha256(root.resolve("spec/learning-reinjection.ocl")),
                        E30Invariants.GOVERNANCE_OCL, E3Files.sha256(root.resolve(E30Invariants.GOVERNANCE_OCL))),
                "runs", rows.size())));
        out.put("criterion", "prop. 6.5 : 100 % des décisions de gouvernance rejouées à l'identique ; tous les invariants"
                + " satisfaits (docs/E3-criteres.md)");
        out.put("replay", RunMetadata.ordered("decisions", replay[0], "identical", replay[1],
                "rate", replay[0] == 0 ? null : (double) replay[1] / replay[0], "initialConfigurations", firstConfig[1] + "/" + firstConfig[0],
                "configurationChain", chainOk[1] + "/" + chainOk[0]));
        out.put("replayFromReferentielOnly", RunMetadata.ordered("decisions", replayXmi[0], "identical", replayXmi[1],
                "rate", replayXmi[0] == 0 ? null : (double) replayXmi[1] / replayXmi[0],
                "complementsFromRunConfiguration", complements,
                "note", "précision simple (EFloat) des valeurs enregistrées ; éléments absents du métamodèle (D3-25)"));
        out.put("evaluationRecomputation", RunMetadata.ordered("checks", evalChecks[0], "ok", evalChecks[1],
                "scope", "C_coh (éq. 6.2), C_cov (éq. 6.3, ω_t depuis l'alarme rejouée), C_cost (éq. 6.5), U (éq. 6.6) ;"
                        + " C_stab non recalculable ; M3 exclu (q̄ non enregistrée)"));
        out.put("referentiels", RunMetadata.ordered("hashOk", hashes[1] + "/" + hashes[0],
                "recordsConsistent", xmiRecords[1] + "/" + xmiRecords[0],
                "reexecutionIdentical", reexecIdentical[1] + "/" + reexecIdentical[0]));
        out.put("invariants", RunMetadata.ordered("scope", "référentiels gouvernés (M3, M4, variantes d'E3.4)", "totals", inv));
        out.put("invariantsComparators", RunMetadata.ordered("scope", "référentiels des comparateurs sans contrôleur (M0, M1,"
                + " M1-ind, M2, F3 à F6), hors du champ d'E3.6", "totals", comparators, "note", "« origine » (code 6.2) exige"
                + " que chaque configuration après la première soit choisie par une GovernanceDecision : rejeté par"
                + " construction pour κ_2 … κ_17 quand aucun contrôleur ne décide"));
        out.put("expectedViolations", RunMetadata.ordered("runs", expectedViolations.size(), "detail", expectedViolations,
                "note", "η_coh = 0 (Aeta, Acoh, D3-23) : « 0 < admissibilityThreshold » (code 6.1, parametres) rejeté par"
                        + " construction ; compté comme accepté dans les totaux"));
        out.put("verdict", RunMetadata.ordered("replay", replayAll ? "conforme" : "en écart",
                "invariants", invAll && hashes[0] == hashes[1] ? "conforme" : "en écart",
                "value", replayAll && invAll && hashes[0] == hashes[1] ? "conforme" : "en écart"));
        out.put("failures", failures.size() > 500 ? failures.subList(0, 500) : failures);
        out.put("failureCount", failures.size());
        out.put("runs", rows);
        M.writeValue(results.resolve("E3.6-traces.json").toFile(), out);
        StringBuilder csv = new StringBuilder("run,method,governed,decisions,replayed_identical,xmi_replay_identical,"
                + "referentiel_hash,invariants_satisfied,reexecution_identical\n");
        for (Map<String, Object> row : rows) {
            Object x = row.containsKey("replayFromReferentiel") ? ((Map<?, ?>) row.get("replayFromReferentiel")).get("identical") : "";
            csv.append(String.join(",", String.valueOf(row.get("run")), String.valueOf(row.get("method")),
                    String.valueOf(row.get("governed")), Objects.toString(row.get("decisions"), ""),
                    Objects.toString(row.get("replayedIdentical"), ""), String.valueOf(x), String.valueOf(row.get("referentielHash")),
                    Objects.toString(row.get("invariantsSatisfied"), ""), Objects.toString(row.get("reexecutionIdentical"), ""))).append('\n');
        }
        Files.writeString(results.resolve("E3.6-runs.csv"), csv.toString(), StandardCharsets.UTF_8);
        System.out.printf("[E3.6] rejeu %d/%d ; rejeu depuis le référentiel %d/%d ; empreintes %d/%d ; invariants %s ;"
                        + " recalcul des évaluations %d/%d ; échecs %d%n", replay[1], replay[0], replayXmi[1], replayXmi[0],
                hashes[1], hashes[0], invAll ? "satisfaits" : "EN ÉCART", evalChecks[1], evalChecks[0], failures.size());
    }

    private static String stem(Path p) {
        String n = p.getFileName().toString();
        return n.substring(0, n.length() - ".json".length());
    }

    private static void count(int[] c, boolean ok, List<String> failures, String message) {
        c[0]++;
        if (ok) {
            c[1]++;
        } else {
            failures.add(message);
        }
    }

    /** Contrôleur neuf, construit comme dans E3Run à partir de la configuration enregistrée du run. */
    static Controller controller(JsonNode conf, JsonNode run, GovernanceParameters override) {
        String method = conf.path("method").asText();
        JsonNode gc = conf.path("governance");
        double budget = conf.path("budget").asDouble();
        JsonNode variant = conf.path("variant");
        boolean isVariant = !variant.isMissingNode() && !variant.isNull();
        GovernanceParameters gp = override != null ? override
                : isVariant ? E3Run.variantParameters(gc, budget, variant) : E3Run.parameters(gc, budget);
        List<Controller.Strategy> catalogue = new ArrayList<>();
        conf.path("aprioriCosts").fields().forEachRemaining(e -> catalogue.add(new Controller.Strategy(e.getKey(),
                e.getValue().asDouble())));
        if (isVariant) {
            Controller.Options o = new Controller.Options(!variant.path("reglage").asBoolean(true),
                    variant.path("deltaL").asBoolean(false), variant.path("oubliCible").asBoolean(false));
            return new Controller(gp, catalogue, ThresholdRule.Variant.STANDARD, Controller.Mode.ONTOLOGICAL, o);
        }
        return method.equals("M3")
                ? new Controller(gp, catalogue, ThresholdRule.Variant.STANDARD, Controller.Mode.STATISTICAL)
                : new Controller(gp, catalogue);
    }

    static List<String> strings(JsonNode n) {
        List<String> out = new ArrayList<>();
        n.forEach(x -> out.add(x.asText()));
        return out;
    }

    static Map<String, Criteria.Values> evaluations(JsonNode n) {
        Map<String, Criteria.Values> out = new LinkedHashMap<>();
        n.fields().forEachRemaining(e -> {
            JsonNode v = e.getValue();
            out.put(e.getKey(), new Criteria.Values(v.path("candidates").asInt(), v.path("conflicts").asInt(),
                    v.path("retained").asInt(), v.path("coherence").asDouble(), v.path("coverage").asDouble(),
                    v.path("stability").isNull() || v.path("stability").isMissingNode() ? null : v.path("stability").asDouble(),
                    v.path("cost").asDouble(), v.path("utility").asDouble()));
        });
        return out;
    }

    static Map<String, Double> costs(JsonNode cy) {
        Map<String, Double> out = new LinkedHashMap<>();
        cy.path("strategies").fields().forEachRemaining(e -> out.put(e.getKey(), e.getValue().path("reasonerCalls").asDouble()));
        return out;
    }

    static Map<String, Set<String>> concepts(JsonNode cy) {
        Map<String, Set<String>> out = new LinkedHashMap<>();
        cy.path("strategies").fields().forEachRemaining(e -> out.put(e.getKey(),
                new LinkedHashSet<>(strings(e.getValue().path("retainedConcepts")))));
        return out;
    }

    static Map<String, Double> sensor(JsonNode n) {
        Map<String, Double> out = new LinkedHashMap<>();
        n.fields().forEachRemaining(e -> out.put(e.getKey(), e.getValue().asDouble()));
        return out;
    }

    /** La décision telle qu'E3Run l'enregistre (même clés, même sérialisation). */
    static JsonNode recorded(Controller.Decision d) {
        return M.valueToTree(RunMetadata.ordered("alarm", d.alarm(), "alarmedSeries", d.alarmedSeries(), "gamma", d.gamma(),
                "next", d.next(), "position", d.position(), "nextPosition", d.nextPosition(), "rule", d.rule(),
                "evaluations", d.evaluations(), "scores", d.scores()));
    }

    static JsonNode governanceNode(JsonNode n) {
        return M.valueToTree(M.convertValue(n, Map.class));
    }

    /** Recalcul de C_coh, C_cov, C_cost et U à partir des comptes enregistrés et de l'alarme rejouée. */
    static void recompute(GovernanceParameters g, JsonNode cy, Controller.Decision d, Set<String> weighted, int[] checks,
                          List<String> failures, String name) {
        for (Map.Entry<String, Criteria.Values> e : d.evaluations().entrySet()) {
            Criteria.Values v = e.getValue();
            JsonNode st = cy.path("strategies").path(e.getKey());
            double coh = 1.0 - (double) v.conflicts() / Math.max(1, v.candidates());
            Set<String> concepts = new LinkedHashSet<>(strings(st.path("retainedConcepts")));
            double total = 0;
            double covered = 0;
            for (String c : g.targets()) {
                double w = 1 + g.lambda() * (weighted.contains(c) ? 1 : 0);
                total += w;
                covered += concepts.contains(c) ? w : 0;
            }
            double cov = total == 0 ? 0 : covered / total;
            double cost = Math.min(1.0, st.path("reasonerCalls").asDouble() / g.budget());
            double u = v.stability() != null
                    ? g.wCoh() * coh + g.wCov() * cov + g.wStab() * v.stability() + g.wCost() * (1 - cost)
                    : (g.wCoh() * coh + g.wCov() * cov + g.wCost() * (1 - cost)) / (g.wCoh() + g.wCov() + g.wCost());
            boolean ok = Math.abs(coh - v.coherence()) < EPS && Math.abs(cov - v.coverage()) < EPS
                    && Math.abs(cost - v.cost()) < EPS && Math.abs(u - v.utility()) < EPS
                    && v.retained() == st.path("retainedClasses").asInt() && v.conflicts() == st.path("conflicts").asInt();
            count(checks, ok, failures, name + " cycle " + d.cycle() + " " + e.getKey() + " : évaluation non recalculée");
        }
    }

    /** Enregistrements comparables de deux exécutions du même run : tout sauf les durées et les chemins. */
    static JsonNode comparable(JsonNode run) {
        JsonNode copy = run.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) copy).remove(List.of("metadata", "costs", "disagreements"));
        strip(copy);
        return copy;
    }

    private static void strip(JsonNode n) {
        if (n instanceof com.fasterxml.jackson.databind.node.ObjectNode o) {
            List<String> drop = new ArrayList<>();
            o.fieldNames().forEachRemaining(f -> {
                if (f.endsWith("Seconds") || f.equals("seconds") || f.equals("Q5seconds") || f.equals("Q5governanceShare")) {
                    drop.add(f);
                }
            });
            o.remove(drop);
            o.forEach(E36Traces::strip);
        } else if (n.isArray()) {
            n.forEach(E36Traces::strip);
        }
    }

    static ResourceSet resourceSet(LearningMetamodel.Extended mm) {
        ResourceSet rs = new ResourceSetImpl();
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        List<EPackage> roots = new ArrayList<>();
        roots.add(mm.cwm());
        roots.addAll(mm.addedPackages());
        for (EPackage p : roots) {
            register(rs, p);
        }
        return rs;
    }

    private static void register(ResourceSet rs, EPackage p) {
        if (p.getNsURI() != null) {
            rs.getPackageRegistry().putIfAbsent(p.getNsURI(), p);
        }
        p.getESubpackages().forEach(s -> register(rs, s));
    }

    private static List<EObject> roots(Resource res, String metaclass) {
        return res.getContents().stream().filter(o -> o.eClass().getName().equals(metaclass)).toList();
    }

    private static Object get(EObject o, String feature) {
        EStructuralFeature f = o.eClass().getEStructuralFeature(feature);
        return f == null || !o.eIsSet(f) ? null : o.eGet(f);
    }

    private static List<String> strategyNames(EObject configuration) {
        List<String> out = new ArrayList<>();
        for (Object s : (List<?>) CwmObjects.get(configuration, "strategies")) {
            out.add((String) CwmObjects.get((EObject) s, "name"));
        }
        return out;
    }

    /** Le référentiel contient-il les configurations et décisions enregistrées dans le run ? */
    static Map<String, Object> xmiRecords(Resource res, JsonNode run, boolean governed) {
        JsonNode cycles = run.path("cycles");
        Map<Integer, EObject> configs = new TreeMap<>();
        roots(res, "LearningConfiguration").forEach(c -> configs.put((Integer) CwmObjects.get(c, "cycle"), c));
        Map<Integer, EObject> decisions = new TreeMap<>();
        roots(res, "GovernanceDecision").forEach(d -> decisions.put((Integer) CwmObjects.get(d, "cycle"), d));
        boolean ok = configs.size() == cycles.size() + 1 && decisions.size() == (governed ? cycles.size() : 0);
        int mismatches = 0;
        for (JsonNode cy : cycles) {
            int t = cy.path("cycle").asInt();
            EObject c = configs.get(t);
            if (c == null || !strategyNames(c).equals(strings(cy.path("configuration").path("strategies")))) {
                mismatches++;
                continue;
            }
            if (governed) {
                EObject d = decisions.get(t);
                JsonNode gov = cy.path("governance");
                if (d == null || !strategyNames((EObject) CwmObjects.get(d, "chosen")).equals(strings(gov.path("next")))) {
                    mismatches++;
                    continue;
                }
                Map<String, Boolean[]> scores = new LinkedHashMap<>();
                for (Object s : (List<?>) CwmObjects.get(d, "scores")) {
                    EObject sc = (EObject) s;
                    scores.put((String) CwmObjects.get((EObject) CwmObjects.get(sc, "strategy"), "name"),
                            new Boolean[] {(Boolean) CwmObjects.get(sc, "admissible"), (Boolean) CwmObjects.get(sc, "selected")});
                }
                for (JsonNode sc : gov.path("scores")) {
                    Boolean[] x = scores.get(sc.path("strategy").asText());
                    if (x == null || x[0] != sc.path("admissible").asBoolean() || x[1] != sc.path("selected").asBoolean()) {
                        mismatches++;
                    }
                }
                if (((Float) CwmObjects.get(d, "discountUsed")) != (float) gov.path("gamma").asDouble()) {
                    mismatches++;
                }
            }
        }
        return RunMetadata.ordered("configurations", configs.size(), "decisions", decisions.size(), "mismatches", mismatches,
                "consistent", ok && mismatches == 0);
    }

    /**
     * Rejeu depuis le seul référentiel : politique (GovernancePolicy, EvaluationCriterion), catalogue
     * (LearningStrategy), évaluations (StrategyEvaluation), indicateurs (Indicator), κ_1 (LearningConfiguration).
     * Compléments pris dans la configuration du run, comptés : période du capteur, H, W, mode et options du
     * contrôleur, concepts des retenus (V-ciblé), coût brut quand C_cost = 1.
     */
    static Map<String, Object> replayFromXmi(Resource res, JsonNode run, Map<String, Integer> complements) {
        JsonNode conf = run.path("metadata").path("configuration");
        EObject pol = roots(res, "GovernancePolicy").get(0);
        Map<String, Double> w = new LinkedHashMap<>();
        for (Object c : (List<?>) CwmObjects.get(pol, "criteria")) {
            EObject cr = (EObject) c;
            w.put(String.valueOf(CwmObjects.get(cr, "kind")), (double) (Float) CwmObjects.get(cr, "weight"));
        }
        List<String> targets = new ArrayList<>();
        for (Object c : (List<?>) CwmObjects.get(pol, "targets")) {
            targets.add((String) CwmObjects.get((EObject) c, "name"));
        }
        List<?> chain = (List<?>) CwmObjects.get(pol, "policyChain");
        EObject kappa1 = roots(res, "LearningConfiguration").stream()
                .filter(c -> Integer.valueOf(1).equals(CwmObjects.get(c, "cycle"))).findFirst().orElseThrow();
        int p1 = chain.indexOf(((List<?>) CwmObjects.get(kappa1, "policies")).get(0)) + 1;
        GovernanceParameters ref = E3Run.parameters(conf.path("governance"), conf.path("budget").asDouble());
        complements.merge("periodeCapteur, H, W (absents de GovernancePolicy)", 1, Integer::sum);
        // Poids enregistrés en simple précision : renormalisés pour que leur somme vaille 1 en double précision.
        double sum = w.get("coherence") + w.get("coverage") + w.get("stability") + w.get("cost");
        double wCoh = w.get("coherence") / sum;
        double wCov = w.get("coverage") / sum;
        double wStab = w.get("stability") / sum;
        double budget = f(pol, "budget");
        GovernanceParameters gp = new GovernanceParameters(wCoh, wCov, wStab, Math.max(0, 1 - wCoh - wCov - wStab), budget,
                f(pol, "admissibilityThreshold"), f(pol, "relevanceThreshold"), f(pol, "exploration"), f(pol, "discount"),
                f(pol, "driftDiscount"), (Integer) CwmObjects.get(pol, "driftDuration"), f(pol, "driftWeight"),
                f(pol, "phTolerance"), f(pol, "phThreshold"), f(pol, "tightenRate"), f(pol, "relaxRate"), f(pol, "expiryRate"),
                (Integer) CwmObjects.get(pol, "hysteresis"), ref.horizon(), ref.signalWindow(), chain.size(), p1,
                ref.seasonPeriod(), targets);
        List<Controller.Strategy> catalogue = new ArrayList<>();
        for (EObject s : roots(res, "LearningStrategy")) {
            catalogue.add(new Controller.Strategy((String) CwmObjects.get(s, "name"), (double) (Float) CwmObjects.get(s, "aprioriCost")));
        }
        String method = conf.path("method").asText();
        JsonNode variant = conf.path("variant");
        boolean isVariant = !variant.isMissingNode() && !variant.isNull();
        complements.merge("mode et options du contrôleur", 1, Integer::sum);
        Controller c;
        if (isVariant) {
            c = new Controller(gp, catalogue, ThresholdRule.Variant.STANDARD, Controller.Mode.ONTOLOGICAL,
                    new Controller.Options(!variant.path("reglage").asBoolean(true), variant.path("deltaL").asBoolean(false),
                            variant.path("oubliCible").asBoolean(false)));
        } else {
            c = method.equals("M3") ? new Controller(gp, catalogue, ThresholdRule.Variant.STANDARD, Controller.Mode.STATISTICAL)
                    : new Controller(gp, catalogue);
        }
        boolean targeted = isVariant && variant.path("oubliCible").asBoolean(false);
        Map<Integer, EObject> decisions = new TreeMap<>();
        roots(res, "GovernanceDecision").forEach(d -> decisions.put((Integer) CwmObjects.get(d, "cycle"), d));
        Set<Integer> revisions = new LinkedHashSet<>();
        for (EObject cr : roots(res, "ChangeRequest")) {
            String n = (String) CwmObjects.get(cr, "name");
            if (n != null && n.startsWith("S4-c")) {
                revisions.add(Integer.parseInt(n.substring(4)));
            }
        }
        JsonNode cycles = run.path("cycles");
        int identical = 0;
        int firstDiff = -1;
        boolean initial = c.currentStrategies().equals(strategyNames(kappa1));
        for (Map.Entry<Integer, EObject> e : decisions.entrySet()) {
            int t = e.getKey();
            EObject d = e.getValue();
            if (revisions.contains(t)) {
                c.restartSensor();
            }
            Map<String, Criteria.Values> ev = new LinkedHashMap<>();
            Map<String, Double> costs = new LinkedHashMap<>();
            Map<String, Set<String>> concepts = new LinkedHashMap<>();
            for (Object x : (List<?>) CwmObjects.get(d, "evaluations")) {
                EObject v = (EObject) x;
                String s = (String) CwmObjects.get((EObject) CwmObjects.get(v, "strategy"), "name");
                Object stab = get(v, "stability");
                double cost = (Float) CwmObjects.get(v, "cost");
                ev.put(s, new Criteria.Values((Integer) CwmObjects.get(v, "candidates"), (Integer) CwmObjects.get(v, "conflicts"),
                        (Integer) CwmObjects.get(v, "retained"), (Float) CwmObjects.get(v, "coherence"),
                        (Float) CwmObjects.get(v, "coverage"), stab == null ? null : (double) (Float) stab, cost,
                        (Float) CwmObjects.get(v, "utility")));
                if (cost >= 1.0f) {
                    complements.merge("coût brut d'une stratégie à C_cost = 1", 1, Integer::sum);
                    costs.put(s, cycles.get(t - 1).path("strategies").path(s).path("reasonerCalls").asDouble());
                } else {
                    costs.put(s, cost * budget);
                }
                if (targeted) {
                    complements.merge("concepts des retenus (V-ciblé)", 1, Integer::sum);
                    concepts.put(s, new LinkedHashSet<>(strings(cycles.get(t - 1).path("strategies").path(s).path("retainedConcepts"))));
                }
            }
            Map<String, Double> sensor = new LinkedHashMap<>();
            double dt = 0;
            double et = 0;
            for (Object x : (List<?>) CwmObjects.get(d, "indicators")) {
                EObject in = (EObject) x;
                String key = ((String) CwmObjects.get(in, "name")).substring("indicator-".length());
                key = key.substring(0, key.lastIndexOf('-'));
                double value = (Float) CwmObjects.get(in, "value");
                if (key.startsWith("domain:proportion:")) {
                    sensor.put("pi:" + key.substring("domain:proportion:".length()), value);
                } else if (key.startsWith("domain:novelty:")) {
                    sensor.put("nu:" + key.substring("domain:novelty:".length()), value);
                } else if (key.equals("policy:demotionRate")) {
                    dt = value;
                } else if (key.equals("policy:expirationRate")) {
                    et = value;
                }
            }
            Controller.Decision r = c.replay(ev, costs, concepts, sensor, dt, et);
            EObject chosen = (EObject) CwmObjects.get(d, "chosen");
            boolean same = r.next().equals(strategyNames(chosen))
                    && r.nextPosition() == chain.indexOf(((List<?>) CwmObjects.get(chosen, "policies")).get(0)) + 1
                    && (float) r.gamma() == (Float) CwmObjects.get(d, "discountUsed");
            if (same) {
                identical++;
            } else if (firstDiff < 0) {
                firstDiff = t;
            }
        }
        return RunMetadata.ordered("decisions", decisions.size(), "identical", identical, "initialConfiguration", initial,
                "firstDifferentCycle", firstDiff < 0 ? null : firstDiff);
    }

    private static double f(EObject o, String feature) {
        return (Float) CwmObjects.get(o, feature);
    }
}
