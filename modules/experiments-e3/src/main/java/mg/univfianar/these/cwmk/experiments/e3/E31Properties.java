package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.governance.ConflictAnalysis;
import mg.univfianar.these.cwmk.governance.Controller;
import mg.univfianar.these.cwmk.governance.Criteria;
import mg.univfianar.these.cwmk.governance.GovernanceInvariants;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.governance.GovernanceParameters;
import mg.univfianar.these.cwmk.governance.GovernanceStore;
import mg.univfianar.these.cwmk.governance.Observation;
import mg.univfianar.these.cwmk.governance.ThresholdRule;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Outcome;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Expérience E3.1 — propriétés du contrôleur (sections 6.2, 6.4, 6.5), vérifiées sur des entrées générées (graine
 * journalisée), avec l'énoncé du chapitre pour seul oracle :
 * <ul>
 *   <li>G-crit (proposition 6.3) : critères dans [0, 1] ; aucun accès au raisonneur ; indépendance vis-à-vis de θ ;</li>
 *   <li>G-readm (proposition 6.4) : réadmission en au plus m* cycles, γ constant puis variable (section 6.4.1) ;</li>
 *   <li>G-var (proposition 6.7 et texte de la définition 6.11) : variation bornée ; contre-exemples des variantes sans
 *       (c) et sans (d) ;</li>
 *   <li>G-chron (proposition 6.9) : un conflit chronique est soutenu des deux côtés ;</li>
 *   <li>G-sûreté (proposition 6.1) : test d'architecture et test dynamique des écritures du contrôleur ;</li>
 *   <li>G-causal (définition 6.3 (ii)) : configuration lue dans le référentiel ; variante fautive détectée par
 *       connexionCausale ; enregistrements conformes aux codes 6.1 et 6.2.</li>
 * </ul>
 * G-obs (section 6.2.6) est vérifiée par ReinjectionServiceTest et par le rejeu d'E2.6 avec compteurs observants
 * (scripts/e3_phase0_reconstruction.py, E3_JAVA_OPTS=-Dcwmk.observingCycles=true).
 *
 * Sortie : results/E3/E3.1-proprietes.json. Propriété système e3.e31.seed (défaut 20261101).
 */
public final class E31Properties {

    private E31Properties() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E3"));
        long seed = Long.getLong("e3.e31.seed", 20261101L);

        Map<String, Object> props = new LinkedHashMap<>();
        props.put("G-crit", gCrit(new Random(seed + 1), 2000));
        props.put("G-readm", gReadm(new Random(seed + 2), 300));
        props.put("G-var", gVar(new Random(seed + 3), 5000));
        props.put("G-chron", gChron(new Random(seed + 4), 5000));
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        GovernanceInvariants invariants = new GovernanceInvariants(
                Files.readString(root.resolve(E30Invariants.GOVERNANCE_OCL), StandardCharsets.UTF_8), mm.cwm(),
                mm.addedPackages());
        props.put("G-surete", gSurete(root, mm, new Random(seed + 5), 50));
        props.put("G-causal", gCausal(mm, invariants, new Random(seed + 6), 50));

        boolean all = props.values().stream().allMatch(v -> Boolean.TRUE.equals(((Map<?, ?>) v).get("holds")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E3.1/proprietes", Map.of("seed", seed)));
        out.put("properties", props);
        out.put("verdict", RunMetadata.ordered("criterion",
                "prop. 6.3, 6.4, 6.7, 6.9 vraies sur 100 % des cas ; contre-exemple pour chaque variante fautive ;"
                        + " G-sûreté : aucune écriture hors configuration et décisions ; G-causal : variante fautive"
                        + " détectée par connexionCausale", "value", all ? "conforme" : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E3.1-proprietes.json").toFile(), out);
        props.forEach((k, v) -> System.out.printf("[E3.1] %s : %s%n", k, ((Map<?, ?>) v).get("summary")));
        System.out.printf("[E3.1] verdict %s (graine %d)%n", all ? "conforme" : "en écart", seed);
    }

    // ------------------------------------------------------------------ générateurs

    static GovernanceParameters randomParameters(Random r, int seasonPeriod) {
        double[] w = {r.nextDouble(), r.nextDouble(), r.nextDouble(), r.nextDouble()};
        double sum = w[0] + w[1] + w[2] + w[3];
        double gNom = 0.5 + 0.49 * r.nextDouble();
        double gBas = 0.3 + (gNom - 0.3) * r.nextDouble();
        int m = 1 + r.nextInt(5);
        return new GovernanceParameters(w[0] / sum, w[1] / sum, w[2] / sum, 1 - (w[0] + w[1] + w[2]) / sum,
                0.3 + 3 * r.nextDouble(), 0.3 + 0.7 * r.nextDouble(), 0.5, 0.005 + 0.05 * r.nextDouble(), gNom, gBas,
                1 + r.nextInt(3), r.nextDouble() * 2, 0.01, 0.08, 0.15, 0.05, 0.4, 1 + r.nextInt(5), 3, 4, m,
                1 + r.nextInt(m), seasonPeriod, List.of("C1", "C2", "C3", "C4", "C5", "C6"));
    }

    static List<Controller.Strategy> randomCatalogue(Random r) {
        int k = 2 + r.nextInt(8);
        List<Controller.Strategy> out = new ArrayList<>();
        for (int i = 1; i <= k; i++) {
            out.add(new Controller.Strategy("s" + i, 0.1 + r.nextDouble()));
        }
        return out;
    }

    /** Observation aléatoire d'une stratégie ; {@code bad} : presque tous ses candidats contredisent la norme. */
    static Observation randomObservation(Random r, boolean bad, double aprioriCost, List<String> targets) {
        int n = r.nextInt(15);
        List<Observation.CandidateRecord> recs = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            boolean conflict = bad ? r.nextDouble() < 0.95 : r.nextDouble() < 0.1;
            Set<String> concepts = new HashSet<>();
            for (String c : targets) {
                if (r.nextDouble() < 0.3) {
                    concepts.add(c);
                }
            }
            recs.add(new Observation.CandidateRecord("k" + i, conflict, r.nextDouble(), "cl" + r.nextInt(8), concepts));
        }
        return Observation.fromRecords(recs, 0.5, aprioriCost * (0.5 + r.nextDouble()));
    }

    // ------------------------------------------------------------------ G-crit

    static Map<String, Object> gCrit(Random r, int cases) {
        int inRange = 0;
        int thetaIndependent = 0;
        List<String> failures = new ArrayList<>();
        String[] reasons = {"accepted", "quarantined", "domainConflict", "dataConflict", "acquiredConflict", "lowQuality"};
        for (int c = 0; c < cases; c++) {
            GovernanceParameters g = randomParameters(r, 0);
            int n = r.nextInt(20);
            // Décisions sous deux politiques : même motif de test (V1e, V2), statut et motif θ-dépendant tirés à part.
            List<Observation.CandidateRecord> a = new ArrayList<>();
            List<Observation.CandidateRecord> b = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                String testReason = reasons[r.nextInt(reasons.length)];
                boolean norm = testReason.equals("domainConflict") || testReason.equals("dataConflict");
                String reasonA = norm ? testReason : reasons[r.nextInt(2) == 0 ? 0 : 1 + 3 * r.nextInt(2)];
                String reasonB = norm ? testReason : reasons[r.nextInt(2) == 0 ? 0 : 1 + 3 * r.nextInt(2)];
                boolean reobs = r.nextDouble() < 0.1;
                double q = r.nextDouble();
                String cls = "cl" + r.nextInt(6);
                Set<String> concepts = new HashSet<>();
                for (String t : g.targets()) {
                    if (r.nextDouble() < 0.25) {
                        concepts.add(t);
                    }
                }
                a.add(Observation.fromDecision("k" + i, reasonA, reobs, q, cls, concepts));
                b.add(Observation.fromDecision("k" + i, reasonB, reobs, q, cls, concepts));
            }
            double cost = 3 * r.nextDouble();
            Map<String, Double> omega = new HashMap<>();
            for (String t : g.targets()) {
                omega.put(t, 1 + g.lambda() * (r.nextBoolean() ? 1 : 0));
            }
            Set<String> previous = r.nextBoolean() ? null : new HashSet<>(List.of("cl" + r.nextInt(6), "cl" + r.nextInt(6)));
            Criteria.Values va = Criteria.evaluate(g, Observation.fromRecords(a, g.qMin(), cost), previous, omega);
            Criteria.Values vb = Criteria.evaluate(g, Observation.fromRecords(b, g.qMin(), cost), previous, omega);
            boolean ok = in01(va.coherence()) && in01(va.coverage()) && (va.stability() == null || in01(va.stability()))
                    && in01(va.cost()) && in01(va.utility());
            if (ok) {
                inRange++;
            } else if (failures.size() < 5) {
                failures.add("cas " + c + " : " + va);
            }
            if (va.equals(vb)) {
                thetaIndependent++;
            } else if (failures.size() < 5) {
                failures.add("cas " + c + " (θ) : " + va + " / " + vb);
            }
        }
        boolean holds = inRange == cases && thetaIndependent == cases;
        return RunMetadata.ordered("cases", cases, "valuesInUnitInterval", inRange, "independentOfTheta", thetaIndependent,
                "reasonerCalls", 0,
                "reasonerCallsNote", "par construction : le module governance ne dépend d'aucun raisonneur (aucune"
                        + " dépendance OWL API, HermiT ou Openllet ; GovernanceArchitectureTest), et Criteria ne reçoit"
                        + " que les décisions enregistrées",
                "failures", failures, "holds", holds,
                "summary", inRange + "/" + cases + " dans [0, 1], " + thetaIndependent + "/" + cases + " indépendants de θ");
    }

    private static boolean in01(double x) {
        return x >= 0 && x <= 1;
    }

    // ------------------------------------------------------------------ G-readm

    /** Borne de la proposition 6.4, avec γ_nom pour la décroissance et γ_bas pour la minoration de N(t) (6.4.1). */
    static double mStar(double eta, double xi, double gammaDecay, double gammaFloor) {
        double v = Math.log(eta * eta / (4 * xi * (1 - gammaDecay) * Math.log(1 + gammaFloor))) / Math.log(1 / gammaDecay);
        return Math.max(0, v);
    }

    static Map<String, Object> gReadm(Random r, int runs) {
        Map<String, Object> out = new LinkedHashMap<>();
        boolean holds = true;
        for (boolean variable : List.of(false, true)) {
            int stretches = 0;
            int readmitted = 0;
            int inconclusive = 0;
            int excluded = 0;
            int excludedReadmitted = 0;
            int maxDelay = 0;
            List<String> failures = new ArrayList<>();
            for (int run = 0; run < runs; run++) {
                GovernanceParameters g0 = randomParameters(r, 0);
                double gNom = g0.gammaNom();
                double gBas = variable ? g0.gammaBas() : gNom;
                GovernanceParameters g = new GovernanceParameters(g0.wCoh(), g0.wCov(), g0.wStab(), g0.wCost(),
                        g0.budget(), g0.eta(), g0.qMin(), g0.xi(), gNom, gBas, g0.driftDuration(), g0.lambda(), g0.zeta(),
                        g0.phThreshold(), g0.epsPlus(), g0.epsMinus(), g0.epsE(), g0.hysteresis(), g0.horizon(),
                        g0.signalWindow(), g0.chainLength(), g0.initialPosition(), 0, g0.targets());
                double bound = variable ? mStar(g.eta(), g.xi(), gNom, gBas) : mStar(g.eta(), g.xi(), gNom, gNom);
                int horizon = (int) Math.ceil(bound) + 30;
                List<Controller.Strategy> cat = randomCatalogue(r);
                Set<String> bad = new HashSet<>();
                for (Controller.Strategy s : cat) {
                    if (r.nextDouble() < 0.5) {
                        bad.add(s.id());
                    }
                }
                Controller ctl = new Controller(g, cat);
                Map<String, Integer> lastExec = new HashMap<>();
                Map<String, Integer> stretchStart = new HashMap<>();
                Map<String, Boolean> stretchDone = new HashMap<>();
                Map<String, Integer> delays = new HashMap<>();
                double level = 0.3;
                for (int t = 1; t <= horizon; t++) {
                    Map<String, Observation> obs = new LinkedHashMap<>();
                    for (String s : ctl.currentStrategies()) {
                        double apriori = cat.stream().filter(x -> x.id().equals(s)).findFirst().orElseThrow().aprioriCost();
                        obs.put(s, randomObservation(r, bad.contains(s), apriori, g.targets()));
                    }
                    if (variable && r.nextDouble() < 0.15) {
                        level = r.nextDouble();
                    }
                    Controller.Decision d = ctl.decide(obs, Map.of("pi:C1", level + 0.005 * r.nextGaussian()), 0, 0);
                    for (Controller.Strategy st : cat) {
                        String s = st.id();
                        if (d.executed().contains(s)) {
                            lastExec.put(s, t);
                            stretchStart.remove(s);
                            continue;
                        }
                        if (!lastExec.containsKey(s)) {
                            continue;
                        }
                        stretchStart.putIfAbsent(s, t);
                        int t0 = stretchStart.get(s);
                        if (t0 < 2) {
                            continue;
                        }
                        String key = s + "@" + t0;
                        if (stretchDone.containsKey(key)) {
                            continue;
                        }
                        boolean admissible = d.scores().stream().filter(x -> x.strategy().equals(s)).findFirst()
                                .orElseThrow().admissible();
                        if (admissible) {
                            stretchDone.put(key, true);
                            delays.put(key, t - t0);
                        } else if (t - t0 >= Math.ceil(bound)) {
                            stretchDone.put(key, false);
                            if (failures.size() < 5) {
                                failures.add(String.format("run %d, %s exclue depuis %d, toujours inadmissible au cycle %d"
                                        + " (m* = %.2f)", run, s, t0, t, bound));
                            }
                        }
                    }
                }
                for (Map.Entry<String, Integer> e : stretchStart.entrySet()) {
                    String key = e.getKey() + "@" + e.getValue();
                    if (e.getValue() >= 2 && !stretchDone.containsKey(key)) {
                        inconclusive++;
                    }
                }
                for (Map.Entry<String, Boolean> v : stretchDone.entrySet()) {
                    stretches++;
                    readmitted += v.getValue() ? 1 : 0;
                    int delay = delays.getOrDefault(v.getKey(), Integer.MAX_VALUE);
                    if (delay > 0) {
                        // Exclusion effective : inadmissible au premier cycle sans exécution.
                        excluded++;
                        if (v.getValue()) {
                            excludedReadmitted++;
                            maxDelay = Math.max(maxDelay, delay);
                        }
                    }
                }
            }
            boolean ok = failures.isEmpty();
            holds &= ok;
            out.put(variable ? "gammaVariable" : "gammaConstant", RunMetadata.ordered("runs", runs, "stretches", stretches,
                    "readmittedWithinBound", readmitted, "effectiveExclusions", excluded,
                    "effectiveExclusionsReadmittedWithinBound", excludedReadmitted, "maxReadmissionDelay", maxDelay,
                    "inconclusiveRunEnded", inconclusive, "failures", failures,
                    "bound", variable ? "m* avec γ_nom (décroissance, 1/(1−γ)) et γ_bas (ln(1+γ)), section 6.4.1"
                            : "m* de la proposition 6.4", "holds", ok));
        }
        out.put("holds", holds);
        Map<?, ?> gc = (Map<?, ?>) out.get("gammaConstant");
        Map<?, ?> gv = (Map<?, ?>) out.get("gammaVariable");
        out.put("summary", "γ constant : " + gc.get("effectiveExclusionsReadmittedWithinBound") + "/"
                + gc.get("effectiveExclusions") + " exclusions levées dans la borne (" + gc.get("readmittedWithinBound") + "/"
                + gc.get("stretches") + " arrêts) ; γ variable : " + gv.get("effectiveExclusionsReadmittedWithinBound") + "/"
                + gv.get("effectiveExclusions") + " (" + gv.get("readmittedWithinBound") + "/" + gv.get("stretches") + ")");
        return out;
    }

    // ------------------------------------------------------------------ G-var

    /** Résultat des quatre vérifications sur une suite : P1 |Δp| ≤ 1, P2 séparation, P3 borne, P4 (c). */
    record VarCheck(boolean p1, boolean p2, boolean p3, boolean p4, int changes, int bound) {
    }

    static VarCheck checkVariation(GovernanceParameters g, ThresholdRule.Variant variant, double[] d, double[] e) {
        ThresholdRule rule = new ThresholdRule(g, variant);
        int h = g.hysteresis();
        boolean p1 = true;
        boolean p2 = true;
        boolean p4 = true;
        int changes = 0;
        int lastRelax = Integer.MIN_VALUE / 2;
        int lastHarden = Integer.MIN_VALUE / 2;
        for (int t = 1; t <= d.length; t++) {
            ThresholdRule.Step s = rule.step(d[t - 1], e[t - 1]);
            if (Math.abs(s.next() - s.position()) > 1) {
                p1 = false;
            }
            if (s.next() != s.position()) {
                changes++;
            }
            if (s.next() < s.position()) {
                if (t - lastRelax < h) {
                    p2 = false;
                }
                // Texte de la définition 6.11 : aucun relâchement pendant les h − 1 cycles qui suivent un durcissement.
                if (t - lastHarden <= h - 1) {
                    p4 = false;
                }
                lastRelax = t;
            }
            if (s.next() > s.position()) {
                lastHarden = t;
            }
        }
        int bound = 2 * (int) Math.ceil((double) d.length / h) + g.chainLength() - 1;
        return new VarCheck(p1, p2, changes <= bound, p4, changes, bound);
    }

    static Map<String, Object> gVar(Random r, int cases) {
        int ok = 0;
        List<String> failures = new ArrayList<>();
        Map<String, Object> variants = new LinkedHashMap<>();
        Map<ThresholdRule.Variant, String> counterexamples = new LinkedHashMap<>();
        for (int c = 0; c < cases; c++) {
            int m = 1 + r.nextInt(6);
            GovernanceParameters g0 = randomParameters(r, 0);
            GovernanceParameters g = new GovernanceParameters(g0.wCoh(), g0.wCov(), g0.wStab(), g0.wCost(), g0.budget(),
                    g0.eta(), g0.qMin(), g0.xi(), g0.gammaNom(), g0.gammaBas(), g0.driftDuration(), g0.lambda(),
                    g0.zeta(), g0.phThreshold(), 0.15, 0.05, 0.4, 1 + r.nextInt(6), g0.horizon(), g0.signalWindow(), m,
                    1 + r.nextInt(m), 0, g0.targets());
            int t = 5 + r.nextInt(196);
            double[] d = new double[t];
            double[] e = new double[t];
            for (int u = 0; u < t; u++) {
                double x = r.nextDouble();
                d[u] = x < 0.6 ? 0.05 * r.nextDouble() : x < 0.8 ? 0.05 + 0.1 * r.nextDouble() : 0.15 + 0.5 * r.nextDouble();
                e[u] = r.nextDouble();
            }
            VarCheck v = checkVariation(g, ThresholdRule.Variant.STANDARD, d, e);
            if (v.p1() && v.p2() && v.p3() && v.p4()) {
                ok++;
            } else if (failures.size() < 5) {
                failures.add("cas " + c + " : " + v);
            }
            for (ThresholdRule.Variant fv : List.of(ThresholdRule.Variant.WITHOUT_C, ThresholdRule.Variant.WITHOUT_D)) {
                if (counterexamples.containsKey(fv)) {
                    continue;
                }
                VarCheck w = checkVariation(g, fv, d, e);
                if (!(w.p1() && w.p2() && w.p3() && w.p4())) {
                    counterexamples.put(fv, "cas " + c + " (T = " + t + ", h = " + g.hysteresis() + ", m = " + m + ") : "
                            + "P1 " + w.p1() + ", P2 séparation " + w.p2() + ", P3 borne " + w.p3() + " (" + w.changes()
                            + "/" + w.bound() + "), P4 (c) " + w.p4());
                }
            }
        }
        for (ThresholdRule.Variant fv : List.of(ThresholdRule.Variant.WITHOUT_C, ThresholdRule.Variant.WITHOUT_D)) {
            variants.put(fv.name(), counterexamples.getOrDefault(fv, "aucun contre-exemple"));
        }
        boolean holds = ok == cases && counterexamples.size() == 2;
        return RunMetadata.ordered("cases", cases, "standardHolds", ok,
                "checks", "P1 |p_{t+1} − p_t| ≤ 1 ; P2 relâchements séparés d'au moins h cycles ; P3 au plus 2⌈T/h⌉ + m − 1"
                        + " changements (prop. 6.7) ; P4 aucun relâchement dans les h − 1 cycles qui suivent un"
                        + " durcissement (texte de la déf. 6.11, effet de (c))",
                "faultyVariants", variants, "failures", failures, "holds", holds,
                "summary", ok + "/" + cases + " suites conformes ; contre-exemples : " + counterexamples.keySet());
    }

    // ------------------------------------------------------------------ G-chron

    /**
     * Modèle des règles de l'algorithme 1 pour un objet confirmé k et un candidat k' mis en quarantaine au cycle t0 par
     * l'échec de (V1) (section 6.5.1) : expiration de k' et rétrogradation de k après w cycles observants sans
     * réobservation (ReinjectionService.gap) ; rétrogradation de k si k' est réobservé à un cycle où k ne l'est pas
     * (demoteContradicted) ; promotion de k' impossible tant que k est confirmé ((V1) échoue).
     */
    static final class PairLifecycle implements ConflictAnalysis.History {
        final Map<String, Map<Integer, String>> status = new HashMap<>();
        final Map<String, Set<Integer>> observed = new HashMap<>();
        final Map<String, Set<Integer>> observing = new HashMap<>();

        public String status(String o, int u) {
            Map<Integer, String> m = status.get(o);
            String s = null;
            for (int v = u; v >= 0 && s == null; v--) {
                s = m.get(v);
            }
            return s;
        }

        public boolean observed(String o, int u) {
            return observed.get(o).contains(u);
        }

        public boolean observing(String o, int u) {
            return observing.get(o).contains(u);
        }

        int gap(String o, int t) {
            int last = observed.get(o).stream().filter(u -> u < t).max(Integer::compare).orElse(0);
            return ConflictAnalysis.observingCycles(this, o, last, t - 1);
        }
    }

    static Map<String, Object> gChron(Random r, int cases) {
        int chronicCases = 0;
        int supported = 0;
        int boundary = 0;
        int strictCases = 0;
        int strictSupported = 0;
        List<String> failures = new ArrayList<>();
        List<String> strictFailures = new ArrayList<>();
        for (int c = 0; c < cases; c++) {
            int w = 1 + r.nextInt(5);
            int t0 = 1 + r.nextInt(3);
            int horizon = t0 + 5 + r.nextInt(30);
            double pObs = r.nextDouble();
            double pK = r.nextDouble();
            double pK2 = r.nextDouble();
            double pSame = r.nextDouble();
            PairLifecycle h = new PairLifecycle();
            for (String o : List.of("k", "k2")) {
                h.status.put(o, new HashMap<>());
                h.observed.put(o, new HashSet<>());
                h.observing.put(o, new HashSet<>());
            }
            h.status.get("k").put(0, "confirmed");
            h.observed.get("k").add(0);
            h.status.get("k2").put(t0, "tentative");
            h.observed.get("k2").add(t0);
            for (int u = 0; u <= horizon; u++) {
                // Les deux objets sont de la même famille : un cycle observant l'est pour les deux.
                if (u <= t0 || r.nextDouble() < pObs) {
                    h.observing.get("k").add(u);
                    h.observing.get("k2").add(u);
                }
            }
            for (int u = t0 + 1; u <= horizon; u++) {
                String sk = h.status("k", u - 1);
                String sk2 = h.status("k2", u - 1);
                // 1. Réévaluation (début du cycle).
                if ("confirmed".equals(sk) && h.gap("k", u) >= w) {
                    h.status.get("k").put(u, "tentative");
                    sk = "tentative";
                }
                if ("tentative".equals(sk2) && h.gap("k2", u) >= w) {
                    h.status.get("k2").put(u, "rejected");
                    sk2 = "rejected";
                }
                // 2. Réobservations, aux seuls cycles observants.
                boolean obsK2 = h.observing("k2", u) && r.nextDouble() < pK2;
                boolean obsK = h.observing("k", u) && (obsK2 ? r.nextDouble() < pSame : r.nextDouble() < pK);
                if (obsK) {
                    h.observed.get("k").add(u);
                }
                if (obsK2 && !"rejected".equals(sk2)) {
                    h.observed.get("k2").add(u);
                    if ("confirmed".equals(sk) && !obsK) {
                        h.status.get("k").put(u, "tentative");
                        sk = "tentative";
                    }
                }
                // 3. Promotion de k' si k n'est plus confirmé (r = 1 dans le modèle).
                if ("tentative".equals(sk2) && !"confirmed".equals(sk) && obsK2) {
                    h.status.get("k2").put(u, "confirmed");
                }
                if (ConflictAnalysis.chronic(h, "k", "k2", t0, u, w)) {
                    chronicCases++;
                    if (ConflictAnalysis.supportedOnBothSides(h, "k", "k2", t0, u, w)) {
                        supported++;
                    } else {
                        // Cas limite : dernière observation de k' (ou son enregistrement en t0) exactement w cycles
                        // observants avant t ; l'algorithme 1 ne le fait expirer qu'au début du cycle suivant.
                        int last = t0;
                        for (int v = t0 + 1; v <= u; v++) {
                            if (h.observed("k2", v)) {
                                last = v;
                            }
                        }
                        if (ConflictAnalysis.observingCycles(h, "k2", last, u) == w) {
                            boundary++;
                        }
                        if (failures.size() < 5) {
                            failures.add("cas " + c + ", cycle " + u + " (w = " + w + ", t0 = " + t0 + ")");
                        }
                    }
                }
                if (ConflictAnalysis.chronic(h, "k", "k2", t0, u, w, true)) {
                    strictCases++;
                    if (ConflictAnalysis.supportedOnBothSides(h, "k", "k2", t0, u, w, true)) {
                        strictSupported++;
                    } else if (strictFailures.size() < 5) {
                        strictFailures.add("cas " + c + ", cycle " + u + " (w = " + w + ", t0 = " + t0 + ")");
                    }
                }
            }
        }
        boolean holds = strictCases > 0 && strictSupported == strictCases;
        return RunMetadata.ordered("cases", cases,
                "asWritten", RunMetadata.ordered("chronicObservations", chronicCases, "supportedOnBothSides", supported,
                        "boundaryCases", boundary, "failures", failures,
                        "note", "définition 6.13 (t − t0 ≥ w cycles observants) et proposition 6.9 (w derniers cycles"
                                + " observants jusqu'à t) telles qu'écrites"),
                "corrected", RunMetadata.ordered("chronicObservations", strictCases, "supportedOnBothSides", strictSupported,
                        "failures", strictFailures,
                        "note", "D3-16 : plus de w cycles observants depuis t0 ; réobservation au cycle t ou dans les w"
                                + " cycles observants qui le précèdent"),
                "model", "règles de l'algorithme 1 sur une paire (k confirmé, k' en quarantaine pour (V1)), cycles"
                        + " observants aléatoires (section 6.2.6) ; vérifie la logique de la proposition, non le service"
                        + " complet", "holds", holds,
                "summary", "tel qu'écrit : " + supported + "/" + chronicCases + " (" + boundary + " cas limites) ;"
                        + " corrigé (D3-16) : " + strictSupported + "/" + strictCases + " états chroniques soutenus des"
                        + " deux côtés");
    }

    // ------------------------------------------------------------------ G-sûreté

    private static final Pattern CREATE = Pattern.compile("(?:root|create)\\(\"([\\w:]+)\"");

    static Map<String, Object> gSurete(Path root, LearningMetamodel.Extended mm, Random r, int runs) throws Exception {
        // Statique : imports et métaclasses créées dans le module governance.
        Path src = root.resolve("modules/governance/src/main/java");
        List<String> forbiddenImports = new ArrayList<>();
        Map<String, Set<String>> created = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(src)) {
            for (Path p : files.filter(x -> x.toString().endsWith(".java")).sorted().toList()) {
                String text = Files.readString(p, StandardCharsets.UTF_8);
                for (String imp : List.of("org.semanticweb", "uk.ac.manchester", "openllet", "mg.univfianar.these.cwmk.reinjection",
                        "mg.univfianar.these.cwmk.strategies")) {
                    if (text.contains("import " + imp)) {
                        forbiddenImports.add(src.relativize(p) + " : " + imp);
                    }
                }
                Matcher m = CREATE.matcher(text);
                while (m.find()) {
                    created.computeIfAbsent(src.relativize(p).toString().replace('\\', '/'), k -> new TreeSet<>())
                            .add(m.group(1));
                }
            }
        }
        Set<String> controllerCreates = new TreeSet<>();
        String store = Files.readString(src.resolve("mg/univfianar/these/cwmk/governance/GovernanceStore.java"),
                StandardCharsets.UTF_8);
        for (String method : List.of("recordConfiguration", "recordDecision")) {
            int start = store.indexOf("public EObject " + method + "(");
            int end = store.indexOf("\n    }\n", start);
            Matcher m = CREATE.matcher(store.substring(start, end));
            while (m.find()) {
                controllerCreates.add(m.group(1).substring(m.group(1).lastIndexOf(':') + 1));
            }
        }
        boolean staticOk = forbiddenImports.isEmpty()
                && GovernanceStore.WRITABLE_BY_CONTROLLER.containsAll(controllerCreates)
                && created.keySet().stream().allMatch(f -> f.endsWith("GovernanceStore.java")
                || f.endsWith("GovernanceInvariantCases.java"));

        // Dynamique : référentiel avec connaissances, décisions de réinjection et ontologie ; étapes 2 à 5.
        int violations = 0;
        int notificationsChecked = 0;
        List<String> examples = new ArrayList<>();
        CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
        for (int run = 0; run < runs; run++) {
            GovernanceParameters g = randomParameters(r, 0);
            List<Controller.Strategy> cat = randomCatalogue(r);
            ResourceSetImpl rs = new ResourceSetImpl();
            Resource res = new ResourceImpl(URI.createURI("mem:/referentiel-" + run + ".xmi"));
            rs.getResources().add(res);
            List<EObject> knowledgeLevel = new ArrayList<>();
            Map<String, EObject> models = new LinkedHashMap<>();
            for (Controller.Strategy s : cat) {
                EObject model = f.create("Learning::SemanticDataMining", "modele-" + s.id());
                CwmObjects.setEnum(model, "reasoningType", "inductive");
                res.getContents().add(model);
                models.put(s.id(), model);
                knowledgeLevel.add(model);
            }
            for (int i = 0; i < 5; i++) {
                EObject cls = CwmObjects.set(f.create("Ontology::AtomicClass", "C" + i), "uri", "urn:oe#C" + i);
                res.getContents().add(cls);
                knowledgeLevel.add(cls);
                EObject k = f.create("AcquiredExplicit::AcquiredKnowledge", "k" + i);
                CwmObjects.setEnum(k, "status", i % 2 == 0 ? "confirmed" : "tentative");
                res.getContents().add(k);
                knowledgeLevel.add(k);
                EObject dec = f.create("Reinjection::ReinjectionDecision", "dec" + i);
                CwmObjects.set(dec, "cycle", 1);
                CwmObjects.set(dec, "knowledge", k);
                res.getContents().add(dec);
                knowledgeLevel.add(dec);
            }
            GovernanceStore st = new GovernanceStore(f, res);
            st.setup(g, cat, models, chain(g.chainLength()), List.of(new GovernanceStore.PolicyParams("assertion", 0.5,
                    0.85, 1, 3)));
            Controller ctl = new Controller(g, cat);
            st.recordConfiguration(1, ctl.currentStrategies(), ctl.currentPosition());
            List<EObject> before = new ArrayList<>(EcoreUtil.copyAll(knowledgeLevel));
            List<Notification> seen = new ArrayList<>();
            EContentAdapter spy = new EContentAdapter() {
                @Override
                public void notifyChanged(Notification n) {
                    super.notifyChanged(n);
                    if (!n.isTouch()) {
                        seen.add(n);
                    }
                }
            };
            res.eAdapters().add(spy);
            for (int t = 1; t <= 6; t++) {
                Map<String, Observation> obs = new LinkedHashMap<>();
                for (String s : ctl.currentStrategies()) {
                    obs.put(s, randomObservation(r, r.nextBoolean(), 0.5, g.targets()));
                }
                Controller.Decision d = ctl.decide(obs, Map.of("pi:C1", r.nextDouble()), r.nextDouble() * 0.3,
                        r.nextDouble());
                st.recordDecision(d, Map.of("policy:demotionRate", d.d(), "policy:expirationRate", d.e()));
            }
            res.eAdapters().remove(spy);
            for (Notification n : seen) {
                notificationsChecked++;
                Notifier who = (Notifier) n.getNotifier();
                String cls = who instanceof EObject eo ? eo.eClass().getName()
                        : n.getNewValue() instanceof EObject nv ? nv.eClass().getName() : "?";
                if (!GovernanceStore.WRITABLE_BY_CONTROLLER.contains(cls)) {
                    violations++;
                    if (examples.size() < 5) {
                        examples.add("run " + run + " : écriture sur " + cls);
                    }
                }
            }
            for (int i = 0; i < knowledgeLevel.size(); i++) {
                if (!EcoreUtil.equals(before.get(i), knowledgeLevel.get(i))) {
                    violations++;
                    if (examples.size() < 5) {
                        examples.add("run " + run + " : " + knowledgeLevel.get(i).eClass().getName() + " modifié");
                    }
                }
            }
        }
        boolean holds = staticOk && violations == 0;
        return RunMetadata.ordered("static", RunMetadata.ordered("forbiddenImports", forbiddenImports,
                        "note", "créations admises : GovernanceStore (setup au début du run ; recordConfiguration et"
                                + " recordDecision pour le contrôleur) et GovernanceInvariantCases (cas des invariants"
                                + " d'E3.0, jamais appelé par le contrôleur)",
                        "creationsPerFile", created, "controllerCreates", controllerCreates,
                        "writableByController", GovernanceStore.WRITABLE_BY_CONTROLLER, "holds", staticOk),
                "dynamic", RunMetadata.ordered("runs", runs, "cyclesPerRun", 6, "notificationsChecked", notificationsChecked,
                        "violations", violations, "examples", examples),
                "holds", holds,
                "summary", (staticOk ? "statique conforme" : "statique en écart") + " ; " + notificationsChecked
                        + " écritures examinées, " + violations + " hors configuration et décisions");
    }

    static List<GovernanceStore.PolicyParams> chain(int m) {
        List<GovernanceStore.PolicyParams> out = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            out.add(new GovernanceStore.PolicyParams(null, 0.5, Math.min(1.0, 0.80 + 0.05 * i), 2, Math.max(1, 4 - i)));
        }
        return out;
    }

    // ------------------------------------------------------------------ G-causal

    static Map<String, Object> gCausal(LearningMetamodel.Extended mm, GovernanceInvariants invariants, Random r, int runs) {
        CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
        int standardDecisions = 0;
        int standardRejected = 0;
        int faultyRuns = 0;
        int faultyDetected = 0;
        Map<String, int[]> recordChecks = new LinkedHashMap<>();
        for (boolean faulty : List.of(false, true)) {
            for (int run = 0; run < runs; run++) {
                GovernanceParameters g0 = randomParameters(r, 0);
                // Budget serré : la configuration n'exécute pas tout le catalogue.
                GovernanceParameters g = g0.withBudget(0.3 + 0.5 * r.nextDouble());
                List<Controller.Strategy> cat = randomCatalogue(r);
                ResourceSetImpl rs = new ResourceSetImpl();
                Resource res = new ResourceImpl(URI.createURI("mem:/causal-" + faulty + "-" + run + ".xmi"));
                rs.getResources().add(res);
                Map<String, EObject> models = new LinkedHashMap<>();
                for (Controller.Strategy s : cat) {
                    EObject model = f.create("Learning::SemanticDataMining", "modele-" + s.id());
                    CwmObjects.setEnum(model, "reasoningType", "inductive");
                    res.getContents().add(model);
                    models.put(s.id(), model);
                }
                GovernanceStore st = new GovernanceStore(f, res);
                st.setup(g, cat, models, chain(g.chainLength()), List.of(new GovernanceStore.PolicyParams("assertion", 0.5,
                        0.85, 1, 3)));
                Controller ctl = new Controller(g, cat);
                st.recordConfiguration(1, ctl.currentStrategies(), ctl.currentPosition());
                boolean detected = false;
                boolean diverged = false;
                List<EObject> decisions = new ArrayList<>();
                for (int t = 1; t <= 5; t++) {
                    // Le service lit κ_t dans le référentiel ; la variante fautive, dans un « fichier » divergent.
                    List<String> read = GovernanceStore.read(res, t).strategies();
                    List<String> used = new ArrayList<>(read);
                    if (faulty) {
                        for (Controller.Strategy s : cat) {
                            if (!read.contains(s.id())) {
                                used.add(s.id());
                                diverged = true;
                                break;
                            }
                        }
                    }
                    EObject policy = (EObject) ((List<?>) CwmObjects.get(st.configuration(t), "policies")).get(0);
                    Map<String, Observation> obs = new LinkedHashMap<>();
                    for (String s : used) {
                        EObject k = f.create("AcquiredExplicit::AcquiredKnowledge", "k-" + s + "-" + t);
                        CwmObjects.setEnum(k, "status", "tentative");
                        EObject prov = f.create("AcquiredExplicit::Provenance", "prov-" + s + "-" + t);
                        CwmObjects.set(prov, "cycle", t);
                        CwmObjects.set(prov, "timestamp", "2026-11-01T00:00:00Z");
                        CwmObjects.set(prov, "strategy", models.get(s));
                        CwmObjects.set(k, "provenance", prov);
                        res.getContents().add(k);
                        EObject dec = f.create("Reinjection::ReinjectionDecision", "dec-" + s + "-" + t);
                        CwmObjects.set(dec, "cycle", t);
                        CwmObjects.set(dec, "knowledge", k);
                        CwmObjects.set(dec, "policy", policy);
                        res.getContents().add(dec);
                        decisions.add(dec);
                        if (read.contains(s)) {
                            obs.put(s, randomObservation(r, r.nextBoolean(), 0.5, g.targets()));
                        }
                    }
                    Controller.Decision d = ctl.decide(obs, Map.of("pi:C1", r.nextDouble()), 0, r.nextDouble());
                    st.recordDecision(d, Map.of("policy:demotionRate", 0.0));
                }
                GovernanceInvariants.Invariant causal = invariants.byId("code-6.1/connexionCausale");
                int rejected = 0;
                for (EObject dec : decisions) {
                    if (invariants.evaluate(causal, Variant.CORRECTED, dec) != Outcome.ACCEPT) {
                        rejected++;
                    }
                }
                if (!faulty) {
                    standardDecisions += decisions.size();
                    standardRejected += rejected;
                    List<EObject> all = new ArrayList<>();
                    res.getAllContents().forEachRemaining(all::add);
                    invariants.evaluateAll(all, Variant.CORRECTED).forEach((id, c) -> {
                        int[] tot = recordChecks.computeIfAbsent(id, k -> new int[4]);
                        for (int i = 0; i < 4; i++) {
                            tot[i] += c[i];
                        }
                    });
                } else if (diverged) {
                    faultyRuns++;
                    detected = rejected > 0;
                    faultyDetected += detected ? 1 : 0;
                }
            }
        }
        Map<String, Object> checks = new LinkedHashMap<>();
        boolean recordsOk = true;
        for (Map.Entry<String, int[]> e : recordChecks.entrySet()) {
            int[] c = e.getValue();
            checks.put(e.getKey(), RunMetadata.ordered("evaluated", c[0], "accepted", c[1], "rejected", c[2], "invalid", c[3]));
            recordsOk &= c[2] == 0 && c[3] == 0;
        }
        boolean holds = standardRejected == 0 && faultyRuns > 0 && faultyDetected == faultyRuns && recordsOk;
        return RunMetadata.ordered("standard", RunMetadata.ordered("runs", runs, "decisions", standardDecisions,
                        "rejectedByConnexionCausale", standardRejected),
                "faulty", RunMetadata.ordered("runsWithDivergence", faultyRuns, "detected", faultyDetected),
                "governanceRecordsInvariants", checks, "holds", holds,
                "summary", "standard : " + standardRejected + "/" + standardDecisions + " décisions rejetées ; variante"
                        + " fautive détectée " + faultyDetected + "/" + faultyRuns + " ; enregistrements conformes aux codes"
                        + " 6.1 et 6.2 : " + recordsOk);
    }
}
