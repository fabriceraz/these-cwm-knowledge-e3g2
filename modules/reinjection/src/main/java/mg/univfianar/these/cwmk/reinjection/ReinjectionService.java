package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Service de réinjection (section 5.4.7) : la seule porte par laquelle une connaissance acquise modifie le
 * référentiel (règle 9). Il réalise l'algorithme 1 (un cycle de réinjection) : réévaluation des objets existants,
 * traitement des candidats un par un contre l'ontologie active courante, promotions ; et les opérations Confirmer,
 * Retirer et Remplacer (définition 5.6), les décisions (codes 5.3, une par objet et par cycle, D2-11) et les
 * actions (définition 5.7, code 5.4) avec leur distribution en mode appliqué ou proposé (section 5.3.6).
 *
 * <p>Les variantes des ablations d'E2.5 sont des options : confirmation par lot (exemple 5.1), sans (V2), sans
 * règle d'indépendance. Les corrections de la génération 2 sont derrière {@link G2Lots}.
 */
public final class ReinjectionService {

    /**
     * @param sequential   candidats testés un par un contre O^act courante (algorithme 1) ; faux : testés contre O^act
     *                     du début de l'étape, puis confirmés ensemble (exemple 5.1, ablation C2d)
     * @param withV2       test (V2) appliqué (faux : ablation C2b)
     * @param independence règle d'indépendance des réobservations (faux : ablation C2c)
     * @param unfiltered   réinjection non filtrée (condition C1 d'E2.4) : tout candidat est confirmé dès sa production,
     *                     sans les tests de la définition 5.4, par lot ; les prédictions (niveau abox) d'une stratégie
     *                     remplacent celles qu'elle avait produites aux cycles précédents
     * @param replacePredictions E3 (décision 5 de l'auteur, 31/10/2026) : dans l'algorithme 1, les prédictions (niveau
     *                     abox) d'une stratégie qui en produit au cycle t remplacent les siennes des cycles précédents
     *                     (Retirer vers rejected, événement « remplacée ») ; faux en E2
     */
    public record Options(boolean sequential, boolean withV2, boolean independence, boolean unfiltered,
                          boolean replacePredictions) {
        public Options(boolean sequential, boolean withV2, boolean independence) {
            this(sequential, withV2, independence, false);
        }

        public Options(boolean sequential, boolean withV2, boolean independence, boolean unfiltered) {
            this(sequential, withV2, independence, unfiltered, false);
        }

        /** Algorithme 1 d'E2 avec le remplacement des prédictions (E3, décision 5). */
        public static Options standardReplacingPredictions() {
            return new Options(true, true, true, false, true);
        }

        public static Options standard() {
            return new Options(true, true, true, false);
        }

        public static Options unfilteredBatch() {
            return new Options(false, false, false, true);
        }
    }

    /** Sort d'un candidat dans un cycle. */
    public record Outcome(String candidate, String kind, String object, Status status, Reason reason, TestResults tests) {
    }

    /**
     * Bilan d'un cycle. {@code promotions} : objets en quarantaine examinés à l'étape des promotions (seuils de qualité
     * et de stabilité atteints), avec leurs tests et la décision qui en résulte.
     */
    public record CycleReport(int cycle, List<Outcome> outcomes, List<String> events, int confirmations, int retirements,
                              int newObjects, int reobservations, int dependentObservations, int redundant,
                              List<String> unrecordedChanges, List<Outcome> promotions) {
    }

    private final Repository repo;
    private final DualOracle oracle;
    private Theta theta;
    private final Options options;
    private final String ns;
    private final Map<String, KnowledgeObject> objects = new LinkedHashMap<>();
    private final Map<String, Reason> lastReason = new HashMap<>();
    private final Map<String, List<OWLAxiom>> lastJustification = new HashMap<>();
    /** Tests passés par chaque objet au cycle en cours (B7 de l'option d'E4 ; mesure seulement). */
    private final Map<String, TestResults> cycleTests = new HashMap<>();
    /** D5-32 (L14) : verdicts (V1e), (V2e) de l'étape 1 sous le lot C, lus par {@link #record} seulement, si cycleTests n'a rien. */
    private final Map<String, boolean[]> normVerdicts = new HashMap<>();
    private List<OWLAxiom> schemaAxioms;
    private final Map<OWLAxiom, EObject> schemaAxiomObjects = new HashMap<>();
    private int confirmations;
    private int retirements;
    private long v1eNanos;
    private long v1Nanos;
    private long v2Nanos;
    private final List<String> events = new ArrayList<>();
    private final List<String> unrecorded = new ArrayList<>();
    /** Coût du dernier cycle par stratégie : appels au raisonneur et nanosecondes, attribués par candidat et par objet. */
    private final Map<String, long[]> cycleCost = new TreeMap<>();
    /** Lot G (C6-1) : {tests demandés, justifications} des candidats de chaque stratégie, et de la maintenance (C6-2). */
    private final Map<String, long[]> candidateWork = new TreeMap<>();
    private final long[] maintenanceWork = new long[2];
    private long testsRequested;
    private long justificationsRequested;
    /**
     * Compteurs observants (E3, section 6.2.6) : familles produites par chaque stratégie du catalogue ; null = décompte
     * du chapitre 5 (E2), où tout cycle compte.
     */
    private Map<String, Set<Family>> producedFamilies;
    /** Base de chaque stratégie (E3, D3-17) : seule une stratégie de même base que le producteur de k le réobserve. */
    private Map<String, String> bases;
    /** Par cycle : stratégies exécutées et connaissance de fond (objets) de chacune, lue dans ses candidats. */
    private final Map<Integer, Map<String, Set<String>>> configurations = new TreeMap<>();
    private G2Lots lots = G2Lots.parse("");
    /** Lot Q : seuils {θ_rej, θ_acc} de la position courante, par littéral de KnowledgeFamily (C5-1) ; null sinon. */
    private Map<String, double[]> familyThresholds;
    /** Lot C : dernier cycle de mise en quarantaine ou de réouverture (C5-4, C5-5). */
    private final Map<String, Integer> quarantinedAt = new HashMap<>();
    private final Map<String, Integer> reopenedAt = new HashMap<>();
    /** O^e du cycle précédent, pour voir un axiome retiré par une révision (C5-6). */
    private Set<OWLAxiom> expertBefore;
    /** Candidats qui ont réobservé chaque objet au cycle en cours (MM-2). */
    private final Map<String, Integer> cycleCandidates = new HashMap<>();
    /** Lot B : objets de la connaissance de fond de l'exécution qui a produit chaque objet (C5-7). */
    private final Map<String, Set<String>> supports = new HashMap<>();

    /** C5-11 : grandeur d'une règle à exceptions (même préfixe que s1). */
    static final String RULE_PREFIX = "regle:";
    /** C5-11 : seuils de la famille logique sous le lot R. */
    public static final double STRICT_REJ = 0.5;
    public static final double STRICT_ACC = 0.98;
    /** C5-14 : nombre maximal de réparations d'un candidat de niveau ABox. */
    static final int MAX_REPAIRS = 5;
    /** C5-12 et C5-13 : validité différée des objets confirmés, fournie par le lanceur à chaque cycle (lot D). */
    private Map<String, Double> validity = Map.of();
    private Set<String> pendingInvalidations = Set.of();
    private int arbitrations;
    private int repairs;
    /** D5-22 : vainqueur de l'arbitrage de chaque objet qui cède (lot A), et réparation de chaque candidat réparé (lot M). */
    private final Map<String, KnowledgeObject> supersededBy = new HashMap<>();
    private final Map<String, Repair> pendingRepairs = new HashMap<>();

    /** Réparation d'un candidat au cycle de sa production : assertions retirées (vide si elle n'est pas adoptée), itérations. */
    private record Repair(List<OWLAxiom> removed, int steps, int cycle) {
    }

    public ReinjectionService(Repository repo, DualOracle oracle, Theta theta, Options options, String ns) {
        this.repo = repo;
        this.oracle = oracle;
        this.theta = theta;
        this.options = options;
        this.ns = ns;
    }

    public Repository repository() {
        return repo;
    }

    public Theta theta() {
        return theta;
    }

    /**
     * Politique du cycle suivant (E3 : θ^(p_t) lue dans la configuration du cycle, déf. 6.3 (ii)). Sans effet sur les
     * objets existants ; E2 ne l'appelle pas.
     */
    public void useTheta(Theta next) {
        this.theta = next;
    }

    public void useLots(G2Lots newLots) {
        this.lots = newLots;
    }

    /** Lot D : validité différée connue des objets confirmés, par identifiant (C5-13) ; sert aussi à l'arbitrage (C5-12). */
    public void useValidity(Map<String, Double> known) {
        this.validity = known == null ? Map.of() : Map.copyOf(known);
    }

    /** Lot D : règles à retirer à l'étape 1 du prochain cycle, motif invalidated (C5-13). */
    public void invalidate(Set<String> ids) {
        this.pendingInvalidations = ids == null ? Set.of() : new java.util.TreeSet<>(ids);
    }

    /** Nombre d'arbitrages gagnés par un candidat (C5-12) et de réparations de candidats ABox (C5-14), depuis le début. */
    public int[] arbitrationsAndRepairs() {
        return new int[] {arbitrations, repairs};
    }

    /** Lot Q : seuils de la position courante, {θ_rej, θ_acc} par famille (C5-1, C6-3). */
    public void useFamilyThresholds(Map<String, double[]> thresholds) {
        this.familyThresholds = thresholds == null ? null : Map.copyOf(thresholds);
    }

    /** θ applicable à un objet : θ lui-même hors du lot Q. Les prédictions (niveau abox) forment la famille assertion. */
    private Theta theta(Family family, Level level) {
        if (lots.r() && family == Family.LOGICAL && level != Level.ABOX) {
            // C5-11 : seuils de la famille logique liés à l'exigence de règle stricte, à toutes les positions de la chaîne.
            return new Theta(STRICT_REJ, STRICT_ACC, theta.r(), theta.rAssertions(), theta.w(), theta.rho(), theta.statisticTolerance());
        }
        double[] t = familyThresholds == null ? null : familyThresholds.get(level == Level.ABOX ? "assertion" : family.literal());
        return t == null ? theta : new Theta(t[0], t[1], theta.r(), theta.rAssertions(), theta.w(), theta.rho(), theta.statisticTolerance());
    }

    /**
     * Active les compteurs observants (section 6.2.6) : n_t(k) et la fenêtre w ne comptent que les cycles où S_t
     * contient une stratégie qui produit la famille de k et dont la connaissance de fond ne contient pas k. Avec toutes
     * les stratégies à chaque cycle et sans connaissance de fond qui contienne k, les décomptes sont ceux d'E2.
     */
    public void enableObservingCycles(Map<String, Set<Family>> families) {
        this.producedFamilies = Map.copyOf(families);
    }

    /**
     * Compteurs observants restreints aux stratégies de même base que le producteur de k (décision de l'auteur du
     * 01/11/2026, D3-17) : une stratégie d'une autre base de la même famille ne cherche pas à réobserver k.
     */
    public void enableObservingCycles(Map<String, Set<Family>> families, Map<String, String> strategyBases) {
        this.producedFamilies = Map.copyOf(families);
        this.bases = Map.copyOf(strategyBases);
    }

    public boolean observingCyclesEnabled() {
        return producedFamilies != null;
    }

    /** Vrai si le cycle u est observant pour k (toujours vrai sans compteurs observants). */
    public boolean observing(KnowledgeObject k, int u) {
        if (producedFamilies == null) {
            return true;
        }
        Map<String, Set<String>> executed = configurations.get(u);
        if (executed == null) {
            return false;
        }
        for (Map.Entry<String, Set<String>> e : executed.entrySet()) {
            if (producedFamilies.getOrDefault(e.getKey(), Set.of()).contains(k.family()) && !e.getValue().contains(k.id())
                    && (bases == null || bases.getOrDefault(e.getKey(), e.getKey())
                    .equals(bases.getOrDefault(k.strategy(), k.strategy())))) {
                return true;
            }
        }
        return false;
    }

    /** Cycles écoulés depuis la dernière observation de k, jusqu'à t − 1 : observants seulement (section 6.2.6). */
    int gap(KnowledgeObject k, int t) {
        int from = Math.max(k.lastObservation(), quarantinedAt.getOrDefault(k.id(), 0));
        if (producedFamilies == null) {
            return (t - 1) - from;
        }
        int n = 0;
        for (int u = from + 1; u <= t - 1; u++) {
            if (observing(k, u)) {
                n++;
            }
        }
        return n;
    }

    /** n_t(k) : observations consécutives jusqu'à t, les cycles non observants étant sautés (section 6.2.6). */
    public int stability(KnowledgeObject k, int t) {
        int first = reopenedAt.getOrDefault(k.id(), 1);
        if (producedFamilies == null) {
            return Math.min(k.stability(t), Math.max(0, t - first + 1));
        }
        int n = 0;
        for (int u = t; u >= first; u--) {
            if (!observing(k, u)) {
                continue;
            }
            if (!k.observedAt(u)) {
                break;
            }
            n++;
        }
        return n;
    }

    public Map<String, KnowledgeObject> objects() {
        return objects;
    }

    /** Durées cumulées des tests (V1e), (V1), (V2) depuis la création du service, en secondes (indicateur I6). */
    public Map<String, Double> testSeconds() {
        return Map.of("V1e", v1eNanos / 1e9, "V1", v1Nanos / 1e9, "V2", v2Nanos / 1e9);
    }

    /** Modifications du référentiel que la trace n'a pas pu enregistrer depuis le dernier cycle (traces complètes). */
    public List<String> unrecordedChanges() {
        return List.copyOf(unrecorded);
    }

    /**
     * Coût du traitement des candidats et des objets de chaque stratégie au dernier cycle (E3, C_cost, éq. 6.5 :
     * « traitement de ses candidats par la réinjection, attribué par les traces ») : {appels au raisonneur, ns}. Les
     * réévaluations et promotions sont attribuées à la stratégie de l'objet. Mesure seulement : sans effet sur les
     * décisions.
     */
    public Map<String, long[]> cycleCost() {
        Map<String, long[]> out = new TreeMap<>();
        cycleCost.forEach((k, v) -> out.put(k, v.clone()));
        return out;
    }

    /** {tests demandés, justifications} des candidats de chaque stratégie au dernier cycle (C6-1). */
    public Map<String, long[]> candidateWork() {
        Map<String, long[]> out = new TreeMap<>();
        candidateWork.forEach((k, v) -> out.put(k, v.clone()));
        return out;
    }

    /** {tests demandés, justifications} de la réévaluation et des promotions au dernier cycle (C6-2). */
    public long[] maintenanceWork() {
        return maintenanceWork.clone();
    }

    private long[] costStart() {
        return new long[] {oracle.reasonerCalls(), System.nanoTime()};
    }

    private void costEnd(String strategy, long[] start) {
        long[] acc = cycleCost.computeIfAbsent(strategy == null ? "?" : strategy, s -> new long[2]);
        acc[0] += oracle.reasonerCalls() - start[0];
        acc[1] += System.nanoTime() - start[1];
    }

    /** Ontologie active O^act = O^e ∪ ⋃ c(k) des objets confirmés (définition 5.3). */
    public Set<OWLAxiom> active() {
        Set<OWLAxiom> act = new HashSet<>(repo.expert());
        objects.values().stream().filter(k -> k.status() == Status.CONFIRMED).forEach(k -> act.addAll(k.content()));
        return act;
    }

    // ------------------------------------------------------------------ algorithme 1

    /**
     * Un cycle sous une configuration : {@code executed} = S_t (E3). La connaissance de fond de chaque stratégie est
     * la réunion de celle de ses candidats du cycle. Sans compteurs observants, équivaut à
     * {@link #runCycle(int, List, DataState)}.
     */
    public CycleReport runCycle(int t, List<Candidate> candidates, DataState data, Set<String> executed) {
        Map<String, Set<String>> background = new TreeMap<>();
        executed.forEach(s -> background.put(s, new HashSet<>()));
        for (Candidate c : candidates) {
            background.computeIfAbsent(c.strategy(), x -> new HashSet<>()).addAll(c.background());
        }
        configurations.put(t, background);
        // D5-32 (MM-12, L13) : une exécution par stratégie exécutée, avec son fond, sous toutes les méthodes ; trace seulement.
        for (Map.Entry<String, Set<String>> e : background.entrySet()) {
            if (executed.contains(e.getKey())) {
                repo.execution(t, e.getKey(), e.getValue().stream().map(objects::get).filter(Objects::nonNull).toList());
            }
        }
        return runCycle(t, candidates, data);
    }

    public CycleReport runCycle(int t, List<Candidate> candidates, DataState data) {
        if (producedFamilies != null && !configurations.containsKey(t)) {
            // Configuration non transmise : toutes les stratégies du catalogue sont réputées exécutées.
            Map<String, Set<String>> background = new TreeMap<>();
            producedFamilies.keySet().forEach(s -> background.put(s, new HashSet<>()));
            for (Candidate c : candidates) {
                background.computeIfAbsent(c.strategy(), x -> new HashSet<>()).addAll(c.background());
            }
            configurations.put(t, background);
        }
        events.clear();
        unrecorded.clear();
        cycleCost.clear();
        candidateWork.clear();
        maintenanceWork[0] = 0;
        maintenanceWork[1] = 0;
        cycleTests.clear();
        normVerdicts.clear();
        cycleCandidates.clear();
        int c0 = confirmations;
        int r0 = retirements;
        if (options.unfiltered()) {
            return runUnfiltered(t, candidates, c0, r0);
        }
        Set<OWLAxiom> abox = data.abox();

        // 0. E3 (décision 5) : les prédictions d'une stratégie qui en produit au cycle t remplacent les siennes.
        if (options.replacePredictions()) {
            Set<String> predictors = candidates.stream().filter(c -> c.level() == Level.ABOX).map(Candidate::strategy)
                    .collect(Collectors.toSet());
            for (Status st : List.of(Status.CONFIRMED, Status.TENTATIVE)) {
                for (KnowledgeObject k : sorted(st)) {
                    if (k.level() == Level.ABOX && predictors.contains(k.strategy())) {
                        long[] c0s = costStart();
                        retire(k, Status.REJECTED, Reason.DEMOTED, t);
                        events.add("remplacée(" + k.id() + ") : prédictions de " + k.strategy() + " au cycle " + t);
                        costEnd(k.strategy(), c0s);
                    }
                }
            }
        }

        // 1. Réévaluation des objets existants.
        long tests1 = testsRequested;
        long justifications1 = justificationsRequested;
        for (KnowledgeObject k : sorted(Status.CONFIRMED)) {
            long[] cs = costStart();
            if (data.refusedRatio(k) > 1 - theta(k.family(), k.level()).thetaAcc()) {
                retire(k, Status.REJECTED, Reason.INVALIDATED, t);
            } else if (gap(k, t) >= theta.w()) {
                retire(k, Status.TENTATIVE, Reason.DEMOTED, t);
            }
            costEnd(k.strategy(), cs);
        }
        if (lots.d()) {
            // C5-13 : règles dont la validité différée est sous le seuil, calculée par le lanceur sans lire au-delà de t.
            for (String id : pendingInvalidations) {
                KnowledgeObject k = objects.get(id);
                if (k != null && k.status() == Status.CONFIRMED) {
                    events.add("invalidée(" + id + ") : validité différée sous le seuil");
                    retire(k, Status.REJECTED, Reason.INVALIDATED, t);
                }
            }
            pendingInvalidations = Set.of();
        }
        if (lots.c()) {
            restoreDataConsistency(t, abox);
        }
        for (KnowledgeObject k : sorted(Status.TENTATIVE)) {
            if (lots.c() && quarantinedAt.getOrDefault(k.id(), 0) == t) {
                continue; // C5-4 : rétrogradé à ce cycle, il dispose de w cycles.
            }
            long[] cs = costStart();
            if (gap(k, t) >= theta.w()) {
                setStatus(k, t, Status.REJECTED, Reason.EXPIRED, List.of());
            } else if (!k.isStatistical()) {
                // Lot C : l'expiration ne dépend que de (V1e) et (V2e), testés contre O^e sans O^act (D5-15) ; un objet qui reste
                // en quarantaine n'enregistre pas de verdict à cette étape.
                TestResults tests = lots.c() ? normTests(k.content(), abox) : tests(k.content(), active(), abox, Set.of(k.id()));
                if (!lots.c() || !tests.v1e() || !tests.v2e()) {
                    cycleTests.put(k.id(), tests);
                }
                if (lots.c()) {
                    // D5-32 (L14) : seuls (V1e) et (V2e) ont eu lieu ; écrits sur une décision du cycle qui n'a pas d'autre test.
                    normVerdicts.put(k.id(), new boolean[] {tests.v1e(), tests.v2e()});
                }
                if (!tests.v1e()) {
                    setStatus(k, t, Status.REJECTED, Reason.DOMAIN_CONFLICT, tests.justification());
                } else if (!tests.v2e()) {
                    setStatus(k, t, Status.REJECTED, Reason.DATA_CONFLICT, tests.justification());
                }
            }
            costEnd(k.strategy(), cs);
        }
        if (lots.c()) {
            reopenAfterRevision(t, abox);
        }
        maintenanceWork[0] += testsRequested - tests1;
        maintenanceWork[1] += justificationsRequested - justifications1;

        // 2. Candidats, par qualité puis stabilité décroissantes, identifiant en cas d'égalité.
        List<Candidate> ordered = new ArrayList<>(candidates);
        Map<String, KnowledgeObject> match = new HashMap<>();
        for (Candidate c : ordered) {
            KnowledgeObject k = reobserved(c);
            if (k != null) {
                match.put(c.id(), k);
            }
        }
        ordered.sort(Comparator.comparingDouble(Candidate::quality).reversed()
                .thenComparing(Comparator.comparingInt((Candidate c) -> match.containsKey(c.id())
                        ? stability(match.get(c.id()), t - 1) + 1 : 1).reversed())
                .thenComparing(Candidate::id));
        List<Outcome> outcomes = new ArrayList<>();
        int created = 0;
        int reobs = 0;
        int dependent = 0;
        int redundant = 0;
        Set<OWLAxiom> batchBase = options.sequential() ? null : active();
        List<KnowledgeObject> batch = new ArrayList<>();
        for (Candidate c : ordered) {
            long[] cs = costStart();
            long tests0 = testsRequested;
            long justifications0 = justificationsRequested;
            try {
                KnowledgeObject k = options.sequential() ? reobserved(c) : match.get(c.id());
                if (k != null) {
                    boolean independent = !options.independence() || independent(c, k);
                    cycleCandidates.merge(k.id(), 1, Integer::sum);
                    if (independent) {
                        k.observe(t, c.quality(), c.statistic());
                        reobs++;
                    } else {
                        dependent++;
                    }
                    Reason reason = lastReason.getOrDefault(k.id(), Reason.QUARANTINED);
                    if (lots.c() && independent && k.status() == Status.REJECTED
                            && (reason == Reason.EXPIRED || reason == Reason.LOW_QUALITY) && reopen(k, t, abox)) {
                        outcomes.add(new Outcome(c.id(), "reopened", k.id(), k.status(), Reason.REOPENED, cycleTests.get(k.id())));
                        continue;
                    }
                    if (reason == Reason.REOPENED) {
                        reason = Reason.QUARANTINED;
                    }
                    setStatus(k, t, k.status(), reason, lastJustification.getOrDefault(k.id(), List.of()));
                    if (independent) {
                        demoteContradicted(k, t);
                    }
                    outcomes.add(new Outcome(c.id(), independent ? "reobservation" : "dependent", k.id(), k.status(), reason, null));
                    continue;
                }
                Set<OWLAxiom> base = options.sequential() ? active() : batchBase;
                boolean novel = c.content().isEmpty() || !oracle.entailsAll(base, c.content()).value();
                if (!novel) {
                    redundant++;
                    outcomes.add(new Outcome(c.id(), "redundant", null, null, null, null));
                    continue;
                }
                // Candidats statistiques et correspondances : (V1e), (V1), (V2) satisfaits (pas de contenu logique).
                TestResults tests = c.content().isEmpty() ? TestResults.statistical(true) : tests(c.content(), base, abox, Set.of());
                List<OWLAxiom> removedAssertions = new ArrayList<>();
                int repairSteps = 0;
                if (lots.m() && c.level() == Level.ABOX && !c.content().isEmpty() && (!tests.v2() || !tests.v2e())) {
                    // C5-14 : réparation minimale, au plus MAX_REPAIRS fois ; adoptée seulement si (V2) et (V2e) deviennent vrais.
                    Candidate repaired = c;
                    TestResults repairedTests = tests;
                    for (int n = 0; n < MAX_REPAIRS && (!repairedTests.v2() || !repairedTests.v2e()); n++) {
                        Set<OWLAxiom> drop = new HashSet<>(repaired.content());
                        drop.retainAll(new HashSet<>(repairedTests.justification()));
                        Set<OWLAxiom> rest = new HashSet<>(repaired.content());
                        rest.removeAll(drop);
                        if (drop.isEmpty() || rest.isEmpty()) {
                            break;
                        }
                        removedAssertions.addAll(drop);
                        repairSteps++;
                        repaired = new Candidate(c.id(), c.strategy(), c.family(), c.level(), rest, c.statistic(), c.quality(),
                                c.background(), c.loadConstraints(), c.proposal());
                        repairedTests = tests(rest, base, abox, Set.of());
                    }
                    if (repairedTests.v2() && repairedTests.v2e() && !removedAssertions.isEmpty()) {
                        c = repaired;
                        tests = repairedTests;
                        repairs++;
                        events.add("réparation(" + c.id() + ") : " + removedAssertions.size() + " assertion(s) retirée(s)");
                    } else {
                        removedAssertions.clear();
                    }
                }
                KnowledgeObject k2 = repo.register(c, t);
                if (!removedAssertions.isEmpty()) {
                    repo.tag(k2.unit(), Repository.TAG_PREFIX + "reparation", removedAssertions.stream().map(Object::toString)
                            .sorted().collect(Collectors.joining(" ; ")));
                }
                if (repairSteps > 0) {
                    // D5-22 : réparation tracée sur la décision du cycle (assertions retirées si elle est adoptée, itérations sinon).
                    pendingRepairs.put(k2.id(), new Repair(List.copyOf(removedAssertions), repairSteps, t));
                }
                objects.put(k2.id(), k2);
                cycleTests.put(k2.id(), tests);
                cycleCandidates.merge(k2.id(), 1, Integer::sum);
                if (lots.b()) {
                    supports.put(k2.id(), Set.copyOf(c.background()));
                }
                created++;
                Policy.Decision d = Policy.decide(theta(c.family(), c.level()), tests, c.quality(), stability(k2, t), c.level(), lots.c());
                TestResults arbitrated = arbitrate(k2, d, tests, t, abox);
                if (arbitrated != null) {
                    tests = arbitrated;
                    cycleTests.put(k2.id(), tests);
                    d = Policy.decide(theta(c.family(), c.level()), tests, c.quality(), stability(k2, t), c.level(), lots.c());
                }
                if (d.reason() == Reason.ACQUIRED_CONFLICT) {
                    k2.conflicting().addAll(tests.conflicting());
                }
                setStatus(k2, t, d.status() == Status.CONFIRMED ? Status.TENTATIVE : d.status(), d.reason(), tests.justification());
                if (d.status() == Status.CONFIRMED) {
                    if (options.sequential()) {
                        confirm(k2, t, Reason.ACCEPTED);
                    } else {
                        batch.add(k2);
                    }
                } else if (d.reason() == Reason.DOMAIN_CONFLICT) {
                    proposeIfSchema(k2, t);
                }
                outcomes.add(new Outcome(c.id(), "new", k2.id(), d.status(), d.reason(), tests));
            } finally {
                costEnd(c.strategy(), cs);
                long[] work = candidateWork.computeIfAbsent(c.strategy(), x -> new long[2]);
                work[0] += testsRequested - tests0;
                work[1] += justificationsRequested - justifications0;
            }
        }
        for (KnowledgeObject k : batch) {
            confirm(k, t, Reason.ACCEPTED);
        }

        // 3. Promotions des objets en quarantaine : contre O^act courante (algorithme 1) ; dans la variante par lot,
        // contre O^act du début de l'étape, puis confirmées ensemble (exemple 5.1).
        List<KnowledgeObject> tentative = new ArrayList<>(sorted(Status.TENTATIVE));
        tentative.sort(Comparator.comparingDouble(KnowledgeObject::quality).reversed().thenComparing(KnowledgeObject::id));
        Set<OWLAxiom> promotionBase = options.sequential() ? null : active();
        List<KnowledgeObject> promoted = new ArrayList<>();
        List<Outcome> examined = new ArrayList<>();
        long tests3 = testsRequested;
        long justifications3 = justificationsRequested;
        for (KnowledgeObject k : tentative) {
            if (Policy.below(k.quality(), theta(k.family(), k.level()).thetaAcc(), lots.c()) || stability(k, t) < theta.r(k.level())) {
                continue;
            }
            long[] cs = costStart();
            TestResults tests = k.isStatistical() ? TestResults.statistical(true)
                    : tests(k.content(), options.sequential() ? active() : promotionBase, abox, Set.of(k.id()),
                    !lots.c() || lastReason.get(k.id()) != Reason.ACQUIRED_CONFLICT);
            cycleTests.put(k.id(), tests);
            Policy.Decision d = Policy.decide(theta(k.family(), k.level()), tests, k.quality(), stability(k, t), k.level(), lots.c());
            TestResults arbitrated = options.sequential() ? arbitrate(k, d, tests, t, abox) : null;
            if (arbitrated != null) {
                tests = arbitrated;
                cycleTests.put(k.id(), tests);
                d = Policy.decide(theta(k.family(), k.level()), tests, k.quality(), stability(k, t), k.level(), lots.c());
            }
            examined.add(new Outcome(k.id(), "promotion", k.id(), d.status(), d.reason(), tests));
            if (d.status() == Status.CONFIRMED) {
                if (options.sequential()) {
                    confirm(k, t, Reason.ACCEPTED);
                } else {
                    promoted.add(k);
                }
            } else if (d.status() == Status.REJECTED || d.reason() != lastReason.get(k.id())) {
                if (d.reason() == Reason.ACQUIRED_CONFLICT) {
                    k.conflicting().addAll(tests.conflicting());
                }
                setStatus(k, t, d.status(), d.reason(), tests.justification());
            } else if (repo.g2Traces()) {
                // D5-32 : promotion testée, statut et motif inchangés ; la décision du cycle porte les verdicts. Sans passer par record :
                // lastReason et lastJustification ne bougent pas (relus par une réobservation suivante). Trace seulement.
                repo.testedWithoutChange(k, t, d.reason(), stability(k, t), tests.justification(), tests,
                        cycleCandidates.getOrDefault(k.id(), 0));
            }
            costEnd(k.strategy(), cs);
        }
        for (KnowledgeObject k : promoted) {
            confirm(k, t, Reason.ACCEPTED);
        }
        maintenanceWork[0] += testsRequested - tests3;
        maintenanceWork[1] += justificationsRequested - justifications3;
        return new CycleReport(t, outcomes, List.copyOf(events), confirmations - c0, retirements - r0, created, reobs,
                dependent, redundant, List.copyOf(unrecorded), List.copyOf(examined));
    }

    /**
     * Réinjection non filtrée (condition C1 d'E2.4, référence de comparaison) : ni réévaluation ni tests ; un candidat
     * qui réobserve un objet existant le réobserve, tout autre est enregistré puis confirmé avec les autres en fin
     * d'étape (lot). Les prédictions d'une stratégie remplacent les siennes des cycles précédents (Retirer, rejected).
     */
    private CycleReport runUnfiltered(int t, List<Candidate> candidates, int c0, int r0) {
        List<Outcome> outcomes = new ArrayList<>();
        Set<String> predictors = candidates.stream().filter(c -> c.level() == Level.ABOX).map(Candidate::strategy)
                .collect(Collectors.toSet());
        for (KnowledgeObject k : sorted(Status.CONFIRMED)) {
            if (k.level() == Level.ABOX && predictors.contains(k.strategy())) {
                retire(k, Status.REJECTED, Reason.DEMOTED, t);
            }
        }
        List<KnowledgeObject> batch = new ArrayList<>();
        int created = 0;
        int reobs = 0;
        List<Candidate> ordered = new ArrayList<>(candidates);
        ordered.sort(Comparator.comparing(Candidate::id));
        for (Candidate c : ordered) {
            KnowledgeObject k = c.level() == Level.ABOX ? null : reobserved(c);
            if (k != null && k.status() == Status.CONFIRMED) {
                k.observe(t, c.quality(), c.statistic());
                record(k, t, Status.CONFIRMED, Reason.ACCEPTED, List.of());
                reobs++;
                outcomes.add(new Outcome(c.id(), "reobservation", k.id(), k.status(), Reason.ACCEPTED, null));
                continue;
            }
            KnowledgeObject k2 = repo.register(c, t);
            objects.put(k2.id(), k2);
            created++;
            batch.add(k2);
            outcomes.add(new Outcome(c.id(), "new", k2.id(), Status.CONFIRMED, Reason.ACCEPTED, null));
        }
        for (KnowledgeObject k : batch) {
            confirm(k, t, Reason.ACCEPTED);
        }
        return new CycleReport(t, outcomes, List.copyOf(events), confirmations - c0, retirements - r0, created, reobs,
                0, 0, List.copyOf(unrecorded), List.of());
    }

    // ------------------------------------------------------------------ opérations (définition 5.6)

    /** Confirmer(k) : statut confirmed, contenu versé dans O^act, propagation par T_K→MD, actions opérationnelles. */
    public void confirm(KnowledgeObject k, int t, Reason reason) {
        repo.status(k, Status.CONFIRMED);
        if (!k.axiomObjects().isEmpty()) {
            Propagation.Result r = Propagation.confirm(repo, k, theta, ns);
            unrecorded.addAll(r.unrecorded());
            events.add("Confirmer(" + k.id() + ") : " + r.created() + " objet(s) créé(s), " + r.modified() + " valeur(s) modifiée(s)");
        } else {
            events.add("Confirmer(" + k.id() + ")");
        }
        if (k.proposal() != null) {
            // Correspondance confirmée : extension du vocabulaire du référentiel ; la trace en fait la descendance de k.
            EObject corr = repo.correspondence(k.proposal());
            repo.trace("revision", List.of(k.unit()), List.of(corr), List.of(corr));
        }
        if (k.isStatistical() && k.statistic().quantity().startsWith(RULE_PREFIX)) {
            // C5-11 : règle à exceptions, lue par s6 comme variable ; aucune action opérationnelle.
            events.add("règle à exceptions confirmée : " + k.statistic().quantity());
        } else if (k.isStatistical()) {
            // Statistiques fournies à l'évaluation des requêtes : effet opérationnel, appliqué (tableau 5.5).
            repo.action("statistics", Level.QUERY, "applied", k.statistic().describes(), List.of(k.unit()), null);
        }
        record(k, t, Status.CONFIRMED, reason, List.of());
        confirmations++;
    }

    /**
     * C5-12 (lot A) : un candidat en conflit acquis, confirmable par ailleurs, l'emporte sur les objets confirmés de sa justification
     * si sa qualité dépasse strictement leur valeur (validité différée connue, sinon qualité). Les perdants sont retirés vers tentative,
     * motif superseded, et le candidat est testé à nouveau contre la nouvelle O^act. Égalité : l'objet confirmé garde sa place.
     *
     * @return les nouveaux résultats de tests, ou null si aucun arbitrage n'a lieu
     */
    private TestResults arbitrate(KnowledgeObject k, Policy.Decision d, TestResults tests, int t, Set<OWLAxiom> abox) {
        if (!lots.a() || d.reason() != Reason.ACQUIRED_CONFLICT || k.isStatistical()
                || Policy.below(k.quality(), theta(k.family(), k.level()).thetaAcc(), lots.c())
                || stability(k, t) < theta.r(k.level())) {
            return null;
        }
        List<KnowledgeObject> rivals = tests.conflicting().stream().map(objects::get)
                .filter(x -> x != null && x.status() == Status.CONFIRMED).sorted(Comparator.comparing(KnowledgeObject::id)).toList();
        if (rivals.isEmpty()) {
            return null;
        }
        double best = rivals.stream().mapToDouble(x -> validity.getOrDefault(x.id(), x.quality())).max().orElse(1);
        if (!(k.quality() > best)) {
            return null;
        }
        for (KnowledgeObject rival : rivals) {
            events.add("arbitrage(" + k.id() + " > " + rival.id() + ")");
            supersededBy.put(rival.id(), k);
            retire(rival, Status.TENTATIVE, Reason.SUPERSEDED, t);
        }
        arbitrations++;
        return tests(k.content(), active(), abox, Set.of(k.id()));
    }

    /** Retirer(k, σ′) : descendance supprimée, valeurs antérieures restaurées, actions qu'il supporte retirées. */
    public void retire(KnowledgeObject k, Status to, Reason reason, int t) {
        if (to == Status.CONFIRMED) {
            throw new IllegalArgumentException("Retirer vers tentative ou rejected seulement");
        }
        int removed = k.status() == Status.CONFIRMED && (!k.axiomObjects().isEmpty() || k.proposal() != null)
                ? Propagation.retire(repo, k) : 0;
        for (EObject a : new ArrayList<>(repo.roots("ReinjectionAction"))) {
            boolean applied = "applied".equals(CwmObjects.get(a, "mode").toString());
            if (applied && Propagation.list(a, "support").contains(k.unit())) {
                EcoreUtil.delete(a, true);
                removed++;
            }
        }
        boolean wasConfirmed = k.status() == Status.CONFIRMED;
        repo.status(k, to);
        EObject trace = repo.trace("revision", List.of(k.unit()), List.of(), List.of());
        repo.tag(trace, Repository.TAG_PREFIX + "operation", "Retirer(" + k.id() + ", " + to.literal() + ")");
        record(k, t, to, reason, lastJustification.getOrDefault(k.id(), List.of()));
        events.add("Retirer(" + k.id() + ", " + to.literal() + ") : " + removed + " objet(s) supprimé(s)");
        retirements++;
        if (lots.c() && to == Status.TENTATIVE) {
            quarantinedAt.put(k.id(), t);
        }
        if (lots.b() && wasConfirmed) {
            // C5-7 : ce qui a été produit à partir de k perd son support, dans le même cycle.
            for (KnowledgeObject dependent : sorted(Status.CONFIRMED)) {
                if (supports.getOrDefault(dependent.id(), Set.of()).contains(k.id())) {
                    events.add("cascade(" + k.id() + " -> " + dependent.id() + ")");
                    retire(dependent, Status.TENTATIVE, Reason.DEMOTED, t);
                }
            }
        }
    }

    /**
     * C5-10 : les données du cycle peuvent contredire des objets confirmés compatibles jusque-là. Tant que O^act ∪ A_t est incohérente
     * alors que O^e ∪ A_t ne l'est pas, les objets acquis d'une justification sont rétrogradés ; (V2) reste ainsi un vrai test.
     */
    private void restoreDataConsistency(int t, Set<OWLAxiom> abox) {
        if (abox.isEmpty() || !options.withV2() || !oracle.consistentOnly(union(repo.expert(), abox)).value()) {
            return;
        }
        while (true) {
            Set<OWLAxiom> all = union(active(), abox);
            testsRequested++;
            if (oracle.consistentOnly(all).value()) {
                return;
            }
            justificationsRequested++;
            List<OWLAxiom> justification = oracle.justification(all, Set.of());
            List<KnowledgeObject> involved = sorted(Status.CONFIRMED).stream()
                    .filter(k -> k.content().stream().anyMatch(justification::contains)).toList();
            if (involved.isEmpty()) {
                throw new IllegalStateException("O^act incohérente avec A_" + t + " sans objet acquis en cause");
            }
            for (KnowledgeObject k : involved) {
                if (k.status() == Status.CONFIRMED) {
                    events.add("données(" + k.id() + ")");
                    retire(k, Status.TENTATIVE, Reason.DEMOTED, t);
                }
            }
        }
    }

    /** (V1e) et (V2e) seuls, contre O^e : pas de justification pour un objet qui reste en quarantaine (D5-15). */
    private TestResults normTests(Set<OWLAxiom> c, Set<OWLAxiom> abox) {
        testsRequested += 2;
        Set<OWLAxiom> expert = repo.expert();
        DualOracle.Answer v1e = oracle.compatible(expert, c);
        boolean v2e = true;
        boolean disagreement = v1e.disagreement();
        if (options.withV2() && !abox.isEmpty()) {
            Set<OWLAxiom> withData = union(expert, abox);
            DualOracle.Answer before = oracle.consistentOnly(withData);
            disagreement |= before.disagreement();
            if (before.value()) {
                DualOracle.Answer after = oracle.consistentOnly(union(withData, c));
                v2e = after.value();
                disagreement |= after.disagreement();
            }
        }
        List<OWLAxiom> justification = List.of();
        if (!v1e.value()) {
            justification = oracle.justification(union(expert, c), oracle.newlyUnsatisfiable(expert, c));
        } else if (!v2e) {
            justification = oracle.justification(union(union(expert, abox), c), Set.of());
        }
        if (!justification.isEmpty()) {
            justificationsRequested++;
        }
        return new TestResults(v1e.value(), v1e.value(), v2e, true, justification, Set.of(), disagreement, v2e);
    }

    /** Rouvrir(k) (C5-5) : rejected vers tentative, si (V1e), (V2e) et q ≥ θ_rej ; rien d'autre ne change. */
    private boolean reopen(KnowledgeObject k, int t, Set<OWLAxiom> abox) {
        TestResults tests = k.isStatistical() ? TestResults.statistical(true) : tests(k.content(), active(), abox, Set.of(k.id()));
        cycleTests.put(k.id(), tests);
        if (!tests.v1e() || !tests.v2e() || Policy.below(k.quality(), theta(k.family(), k.level()).thetaRej(), lots.c())) {
            return false;
        }
        // D5-33 (L25) : remise du compteur avant d'écrire la décision, pour que sa stabilité soit n_t(k) après la remise (C5-5) ; record
        // est le seul lecteur entre les deux. Après une révision (C5-6), l'objet n'est pas observé au cycle : stabilité écrite 0.
        quarantinedAt.put(k.id(), t);
        reopenedAt.put(k.id(), t);
        setStatus(k, t, Status.TENTATIVE, Reason.REOPENED, List.of());
        events.add("Rouvrir(" + k.id() + ")");
        return true;
    }

    /** C5-6 : un axiome retiré de O^e rouvre les rejets pour conflit de domaine dont il était la justification. */
    private void reopenAfterRevision(int t, Set<OWLAxiom> abox) {
        Set<OWLAxiom> expert = repo.expert();
        Set<OWLAxiom> removed = new HashSet<>(expertBefore == null ? Set.of() : expertBefore);
        removed.removeAll(expert);
        expertBefore = Set.copyOf(expert);
        if (removed.isEmpty()) {
            return;
        }
        for (KnowledgeObject k : sorted(Status.REJECTED)) {
            if (lastReason.get(k.id()) == Reason.DOMAIN_CONFLICT
                    && lastJustification.getOrDefault(k.id(), List.of()).stream().anyMatch(removed::contains)) {
                reopen(k, t, abox);
            }
        }
    }

    /** Remplacer(k, k′) : Retirer(k, tentative) puis Confirmer(k′), si k′ satisfait les conditions après le retrait. */
    public boolean replace(KnowledgeObject k, KnowledgeObject k2, int t, DataState data) {
        retire(k, Status.TENTATIVE, Reason.DEMOTED, t);
        TestResults tests = k2.isStatistical() ? TestResults.statistical(true)
                : tests(k2.content(), active(), data.abox(), Set.of(k2.id()));
        Policy.Decision d = Policy.decide(theta(k2.family(), k2.level()), tests, k2.quality(), stability(k2, t), k2.level(), lots.c());
        if (d.status() == Status.CONFIRMED) {
            confirm(k2, t, Reason.ACCEPTED);
            return true;
        }
        setStatus(k2, t, d.status(), d.reason(), tests.justification());
        return false;
    }

    /**
     * Description d'une stratégie dans le référentiel (instance d'une spécialisation de Learning::MLModel), valeur
     * de Provenance.strategy des connaissances qu'elle produit (code 5.1). Écrite par le service, à l'installation.
     */
    public void describeStrategy(String strategy, EObject model) {
        repo.registerModel(strategy, model);
    }

    /** Explication d'un modèle et de ses prédictions (B8 de l'option d'E4), écrite par le service, comme les décisions. */
    public void recordExplanation(String objectId, Explanation explanation) {
        repo.explanation(objects.get(objectId), explanation);
    }

    /** Enregistrement direct d'un candidat (tests par propriétés d'E2.2 : P-rev, P-prim), au statut tentative. */
    public KnowledgeObject admit(Candidate c, int t) {
        KnowledgeObject k = repo.register(c, t);
        objects.put(k.id(), k);
        record(k, t, Status.TENTATIVE, Reason.QUARANTINED, List.of());
        return k;
    }

    // ------------------------------------------------------------------ tests (définition 5.4)

    /**
     * (V1e), (V1), (V2) sur un contenu ; (V3) n'est pas évalué ici. {@code exclude} : objets à ne pas compter comme
     * en conflit (l'objet lui-même lors d'un nouvel examen).
     */
    TestResults tests(Set<OWLAxiom> c, Set<OWLAxiom> act, Set<OWLAxiom> abox, Set<String> exclude) {
        return tests(c, act, abox, exclude, true);
    }

    /**
     * D5-63 (lot H2-B, B1) : les tests de la définition 5.4 sur un contenu c, contre une ontologie active et une ABox données, tels
     * que l'algorithme 1 les calcule (même méthode, mêmes options, mêmes lots), avec la justification d'un conflit. Rien n'est
     * enregistré ; aucun statut ne change. Sert au banc de la porte ; l'algorithme 1 ne l'appelle pas.
     */
    public TestResults probe(Set<OWLAxiom> c, Set<OWLAxiom> act, Set<OWLAxiom> abox) {
        return tests(c, act, abox, Set.of(), true);
    }

    /** @param acquiredJustification calculer la justification d'un conflit avec une connaissance acquise, sans rejet */
    private TestResults tests(Set<OWLAxiom> c, Set<OWLAxiom> act, Set<OWLAxiom> abox, Set<String> exclude, boolean acquiredJustification) {
        testsRequested += 3;
        Set<OWLAxiom> expert = repo.expert();
        long t0 = System.nanoTime();
        DualOracle.Answer v1e = oracle.compatible(expert, c);
        long t1 = System.nanoTime();
        DualOracle.Answer v1 = act.equals(expert) ? v1e : oracle.compatible(act, c);
        long t2 = System.nanoTime();
        v1eNanos += t1 - t0;
        v1Nanos += t2 - t1;
        boolean v2 = true;
        boolean v2e = true;
        boolean disagreement = v1e.disagreement() || v1.disagreement();
        if (options.withV2()) {
            // Cohérence seule (sans classification) : la base contient l'ABox induite A_D (DualOracle.consistentOnly).
            Set<OWLAxiom> withData = union(act, abox);
            DualOracle.Answer before = abox.isEmpty() ? oracle.consistent(withData) : oracle.consistentOnly(withData);
            disagreement |= before.disagreement();
            if (before.value()) {
                Set<OWLAxiom> all = union(withData, c);
                DualOracle.Answer after = abox.isEmpty() ? oracle.consistent(all) : oracle.consistentOnly(all);
                v2 = after.value();
                disagreement |= after.disagreement();
            }
            v2e = v2;
            if (!v2 && lots.c()) {
                // C5-9 : (V2) implique (V2e) ; il n'est donc testé qu'après un échec de (V2).
                Set<OWLAxiom> expertData = union(expert, abox);
                DualOracle.Answer e0 = abox.isEmpty() ? oracle.consistent(expertData) : oracle.consistentOnly(expertData);
                DualOracle.Answer e1 = !e0.value() ? e0 : abox.isEmpty() ? oracle.consistent(union(expertData, c))
                        : oracle.consistentOnly(union(expertData, c));
                v2e = !e0.value() || e1.value();
                disagreement |= e0.disagreement() || e1.disagreement();
            }
            v2Nanos += System.nanoTime() - t2;
        }
        List<OWLAxiom> justification = List.of();
        Set<String> conflicting = new LinkedHashSet<>();
        if (!v1e.value()) {
            justification = oracle.justification(union(expert, c), oracle.newlyUnsatisfiable(expert, c));
        } else if (!v2 && (acquiredJustification || !v2e)) {
            justification = oracle.justification(union(union(act, abox), c), Set.of());
        } else if (v2 && !v1.value() && acquiredJustification) {
            justification = oracle.justification(union(act, c), oracle.newlyUnsatisfiable(act, c));
        }
        if (!justification.isEmpty()) {
            justificationsRequested++;
        }
        if (v1e.value() && (!v1.value() || !v2) && v2e) {
            for (KnowledgeObject k : objects.values()) {
                if (k.status() == Status.CONFIRMED && !exclude.contains(k.id())
                        && k.content().stream().anyMatch(justification::contains)) {
                    conflicting.add(k.id());
                }
            }
        }
        return new TestResults(v1e.value(), v1.value(), v2, true, justification, conflicting, disagreement, v2e);
    }

    // ------------------------------------------------------------------ réobservation et indépendance

    /**
     * Objet existant que le candidat réobserve (définition 5.4) : même famille ; pour un descripteur statistique,
     * même grandeur dans la tolérance ; sinon contenus équivalents modulo O^act — chacun conséquence de l'autre en
     * présence de O^act. Si l'un des deux contenus rend O^act incohérente (objet rejeté), l'équivalence est prise
     * sans O^act, pour qu'une ontologie incohérente n'implique pas tout.
     */
    KnowledgeObject reobserved(Candidate c) {
        Set<OWLAxiom> act = active();
        Set<OWLEntity> signature = signature(c.content());
        for (KnowledgeObject k : objects.values()) {
            if (k.family() != c.family() || k.isStatistical() != c.isStatistical()) {
                continue;
            }
            if (c.isStatistical()) {
                if (k.statistic().matches(c.statistic(), theta.statisticTolerance())) {
                    return k;
                }
                continue;
            }
            if (c.proposal() != null) {
                if (k.proposal() != null && k.proposal().source() == c.proposal().source()
                        && k.proposal().targetIri().equals(c.proposal().targetIri())
                        && k.proposal().kind().equals(c.proposal().kind())) {
                    return k;
                }
                continue;
            }
            if (k.content().equals(c.content())) {
                return k;
            }
            if (!signature(k.content()).equals(signature)) {
                continue;
            }
            Set<OWLAxiom> withK = union(act, k.content());
            Set<OWLAxiom> withC = union(act, c.content());
            boolean consistent = oracle.consistent(withK).value() && oracle.consistent(withC).value();
            Set<OWLAxiom> baseK = consistent ? withK : k.content();
            Set<OWLAxiom> baseC = consistent ? withC : c.content();
            if (oracle.entailsAll(baseK, c.content()).value() && oracle.entailsAll(baseC, k.content()).value()) {
                return k;
            }
        }
        return null;
    }

    /**
     * Règle d'indépendance (sections 5.5.3 et 5.6.3) : une réobservation ne compte pas si la stratégie avait k dans
     * sa connaissance de fond, ou si c(k) découle des contraintes appliquées au chargement de ses données.
     */
    boolean independent(Candidate c, KnowledgeObject k) {
        if (c.background().contains(k.id())) {
            return false;
        }
        return k.isStatistical() || c.loadConstraints().isEmpty()
                || !oracle.entailsAll(c.loadConstraints(), k.content()).value();
    }

    /** Un objet confirmé contredit par un candidat réobservé, et non réobservé lui-même, est rétrogradé (algorithme 1). */
    private void demoteContradicted(KnowledgeObject k, int t) {
        if (k.status() != Status.TENTATIVE || k.conflicting().isEmpty()) {
            return;
        }
        for (String id : k.conflicting()) {
            KnowledgeObject other = objects.get(id);
            if (other != null && other.status() == Status.CONFIRMED && !other.observedAt(t)) {
                retire(other, Status.TENTATIVE, Reason.DEMOTED, t);
            }
        }
    }

    // ------------------------------------------------------------------ distributeur (section 5.3.6)

    /**
     * Un candidat rejeté pour conflit avec le domaine, qui coïncide avec un axiome tiré du schéma par T_MD→K, met en
     * cause la structure du CWM d'où vient cet axiome : action de type structure, en mode proposé, portée par une
     * demande de changement (section 5.6.2), support {k}.
     */
    private void proposeIfSchema(KnowledgeObject k, int t) {
        if (schemaAxioms == null) {
            schemaAxioms = new ArrayList<>();
            KnowledgeToOwl toOwl = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
            for (EObject unit : repo.roots("ExplicitKnowledge")) {
                if (unit == repo.expertUnit()) {
                    continue;
                }
                for (EObject a : Propagation.list(unit, "content")) {
                    OWLAxiom ax = toOwl.toAxiom(a);
                    schemaAxioms.add(ax);
                    schemaAxiomObjects.put(ax, a);
                }
            }
        }
        List<EObject> sources = new ArrayList<>();
        for (OWLAxiom ax : k.content()) {
            EObject schemaAxiom = schemaAxiomObjects.get(ax);
            if (schemaAxiom == null) {
                continue;
            }
            for (EObject corr : repo.roots("ConstraintCorrespondence")) {
                if (CwmObjects.get(corr, "target") == schemaAxiom) {
                    sources.add((EObject) CwmObjects.get(corr, "source"));
                }
            }
        }
        if (sources.isEmpty()) {
            return;
        }
        String names = sources.stream().map(s -> String.valueOf(CwmObjects.get(s, "name"))).collect(Collectors.joining(", "));
        EObject cr = repo.changeRequest("réviser " + names + " : la connaissance du domaine contredit "
                + Repository.render(k.content()), "domainConflict (" + k.id() + ")", sources);
        repo.action("structure", Level.STRUCTURE, "proposed", sources, List.of(k.unit()), cr);
        events.add("action proposée sur " + names + " (support " + k.id() + ")");
    }

    // ------------------------------------------------------------------ aides

    private void setStatus(KnowledgeObject k, int t, Status status, Reason reason, List<OWLAxiom> justification) {
        if (status != k.status()) {
            repo.status(k, status);
        }
        record(k, t, status, reason, justification);
    }

    private void record(KnowledgeObject k, int t, Status status, Reason reason, List<OWLAxiom> justification) {
        EObject d = repo.decision(k, t, status, reason, stability(k, t), justification);
        TestResults tested = cycleTests.get(k.id());
        repo.verdicts(d, tested, cycleCandidates.getOrDefault(k.id(), 0));
        boolean[] norm = normVerdicts.get(k.id());
        if (tested == null && norm != null) {
            repo.normVerdicts(d, norm[0], norm[1]); // D5-32 (L14) : (V1e) et (V2e) seuls, les tests de l'étape 1
        }
        // D5-22 : vainqueur d'un arbitrage (lot A) et réparation (lot M), sans effet sur la décision.
        KnowledgeObject winner = reason == Reason.SUPERSEDED ? supersededBy.get(k.id()) : null;
        repo.supersededBy(d, winner == null ? null : winner.unit());
        Repair repair = pendingRepairs.get(k.id());
        if (repair != null && repair.cycle() == t) {
            repo.repair(d, repair.removed(), repair.steps());
        }
        lastReason.put(k.id(), reason);
        if (!justification.isEmpty()) {
            lastJustification.put(k.id(), List.copyOf(justification));
        }
    }

    private List<KnowledgeObject> sorted(Status status) {
        return objects.values().stream().filter(k -> k.status() == status)
                .sorted(Comparator.comparing(KnowledgeObject::id)).toList();
    }

    private static Set<OWLAxiom> union(Set<OWLAxiom> a, Set<OWLAxiom> b) {
        Set<OWLAxiom> u = new HashSet<>(a);
        u.addAll(b);
        return u;
    }

    private static Set<OWLEntity> signature(Set<OWLAxiom> axioms) {
        Set<OWLEntity> s = new HashSet<>();
        axioms.forEach(a -> a.signature().forEach(s::add));
        return s;
    }
}
