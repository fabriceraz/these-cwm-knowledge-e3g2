package mg.univfianar.these.cwmk.governance;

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

/**
 * Le contrôleur M (définition 6.2), étapes 2 à 4 de l'algorithme 2 : évaluation des stratégies exécutées, capteur et
 * alarme, oubli, statistiques actualisées, admissibilité, indice, sélection sous budget, ajustement des seuils. Il ne
 * lit que ses entrées (indicateurs et traces), jamais les données ni l'ontologie, et n'écrit rien : l'enregistrement
 * (étape 5) est fait par {@link GovernanceRecorder}. Déterministe (proposition 6.5) : égalités départagées par l'ordre
 * fixe du catalogue, aucun tirage.
 *
 * <p>Deux précisions, consignées dans DEVIATIONS-E3.md (D3-14) : le capteur et l'alarme du cycle sont calculés avant
 * l'évaluation, pour que la couverture du cycle soit pondérée par δ_t (comme le simulateur de la section 6.6) ; et
 * b(s, t) = +∞ lorsque N(t) ≤ 1 (ln N(t) ≤ 0).
 */
public final class Controller {

    /**
     * ONTOLOGICAL : algorithme 2 (M4). STATISTICAL : méthode M3 d'E3.3 (docs/E3-protocole.md) — même indice et même
     * budget, utilité = (1 − w_cost) q̄ + w_cost (1 − C_cost), q̄ qualité moyenne des candidats ; ni cohérence, ni
     * couverture, ni admissibilité (toutes admissibles), ni capteur (γ = γ_nom), ni réglage des seuils (θ0).
     */
    public enum Mode { ONTOLOGICAL, STATISTICAL }

    /**
     * Variantes de M4 évaluées par E3.4 (section 6.6.3) : {@code fixedPosition} (sans réglage des seuils),
     * {@code deltaHold} (V-δL : δ_t(C) maintenu pendant L cycles après une alarme, comme l'oubli),
     * {@code targetedForgetting} (V-ciblé : γ_bas pour les seules stratégies dont un candidat retenu a concerné un
     * concept signalé dans les L derniers cycles, γ_nom pour les autres).
     */
    public record Options(boolean fixedPosition, boolean deltaHold, boolean targetedForgetting) {
        public static final Options STANDARD = new Options(false, false, false);
    }

    /** Stratégie du catalogue S, dans l'ordre fixe qui départage les égalités. */
    public record Strategy(String id, double aprioriCost) {
    }

    /** Estimations d'une stratégie au cycle t (StrategyScore) ; {@code index} et {@code bonus} null = +∞ (D3-10). */
    public record Score(String strategy, Double estimatedUtility, double weight, Double bonus, Double index,
                        Double estimatedCoherence, double estimatedCost, boolean admissible, boolean selected) {
    }

    /** Décision de gouvernance du cycle t (étapes 2 à 4 de l'algorithme 2). */
    public record Decision(int cycle, List<String> executed, Map<String, Criteria.Values> evaluations,
                           Set<String> alarmedSeries, Set<String> driftConcepts, boolean alarm, double gamma,
                           List<Score> scores, List<String> next, int position, int nextPosition, String rule,
                           double d, double e, Map<String, Double> discounts) {
    }

    private final GovernanceParameters g;
    private final List<Strategy> catalogue;
    private final DriftDetector drift;
    private final ThresholdRule tuning;
    private final Mode mode;
    private final Options options;
    private final List<Set<String>> alarmedConcepts = new ArrayList<>();
    private final Map<String, Set<String>> concernedConcepts = new HashMap<>();
    private final Map<String, Double> n = new HashMap<>();
    private final Map<String, Double> sumU = new HashMap<>();
    private final Map<String, Double> sumCoh = new HashMap<>();
    private final Map<String, Double> sumCost = new HashMap<>();
    private final Map<String, Set<String>> lastRetained = new HashMap<>();
    private final Set<String> executedEver = new HashSet<>();
    private final List<Boolean> alarms = new ArrayList<>();
    private List<String> current;
    private int cycle;
    /** Lot V (C6-7) : w_val, et C_val reçues au cycle pour l'exécution de t − D, par stratégie. */
    private double validityShare;
    private Map<String, Double> pendingValidity = Map.of();
    private final Map<String, Double> nValidity = new HashMap<>();
    private final Map<String, Double> sumValidity = new HashMap<>();
    /** Lot G (C6-2) : M_t du cycle, et M̄_t actualisée, retirée du budget à la sélection. */
    private boolean maintenance;
    private double pendingMaintenance;
    private double nMaintenance;
    private double sumMaintenance;
    private double budgetNow;

    public Controller(GovernanceParameters g, List<Strategy> catalogue) {
        this(g, catalogue, ThresholdRule.Variant.STANDARD);
    }

    public Controller(GovernanceParameters g, List<Strategy> catalogue, ThresholdRule.Variant variant) {
        this(g, catalogue, variant, Mode.ONTOLOGICAL);
    }

    public Controller(GovernanceParameters g, List<Strategy> catalogue, ThresholdRule.Variant variant, Mode mode) {
        this(g, catalogue, variant, mode, Options.STANDARD);
    }

    public Controller(GovernanceParameters g, List<Strategy> catalogue, ThresholdRule.Variant variant, Mode mode,
                      Options options) {
        this.options = Objects.requireNonNull(options, "options must not be null");
        this.mode = Objects.requireNonNull(mode, "mode must not be null");
        this.g = Objects.requireNonNull(g, "g must not be null");
        this.catalogue = List.copyOf(catalogue);
        this.drift = new DriftDetector(g.zeta(), g.phThreshold(), g.seasonPeriod());
        this.tuning = new ThresholdRule(g, variant);
        this.budgetNow = g.budget();
        for (Strategy s : catalogue) {
            n.put(s.id(), 0.0);
            sumU.put(s.id(), 0.0);
            sumCoh.put(s.id(), 0.0);
            sumCost.put(s.id(), 0.0);
        }
        // Initialisation (section 6.4.3) : indices infinis, coûts a priori, ordre fixe.
        Map<String, Double> index = new HashMap<>();
        Map<String, Double> cost = new HashMap<>();
        for (Strategy s : catalogue) {
            index.put(s.id(), Double.POSITIVE_INFINITY);
            cost.put(s.id(), s.aprioriCost());
        }
        this.current = select(index, new LinkedHashSet<>(ids()), cost);
    }

    public GovernanceParameters parameters() {
        return g;
    }

    public List<Strategy> catalogue() {
        return catalogue;
    }

    /** Active l'utilité à validation différée (C6-7), avec w_val. */
    public void useValidity(double share) {
        this.validityShare = share;
    }

    /** C_val(s, t − D) arrivées au cycle en cours, à lire dans le référentiel (déf. 6.2) ; appelé avant la décision. */
    public void observeValidity(Map<String, Double> values) {
        this.pendingValidity = Map.copyOf(values);
    }

    /** Active l'imputation de la maintenance au budget (C6-2). */
    public void useMaintenance() {
        this.maintenance = true;
    }

    /** M_t du cycle en cours ; appelé avant la décision. */
    public void observeMaintenance(double m) {
        this.pendingMaintenance = m;
    }

    /** {N_val, Σ_val} de chaque stratégie, à enregistrer (MM-9). */
    public Map<String, double[]> validityStatistics() {
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Strategy s : catalogue) {
            out.put(s.id(), new double[] {nValidity.getOrDefault(s.id(), 0.0), sumValidity.getOrDefault(s.id(), 0.0)});
        }
        return out;
    }

    /** S_t de la configuration courante (κ_1 avant la première décision). */
    public List<String> currentStrategies() {
        return List.copyOf(current);
    }

    /** p_t. */
    public int currentPosition() {
        return tuning.position();
    }

    /** Recommence les séries du capteur (révision de O^e, section 6.2.3). */
    public void restartSensor() {
        drift.restart();
    }

    /**
     * Étapes 2 à 4 du cycle t pour la configuration courante.
     *
     * @param observations une observation par stratégie exécutée (S_t)
     * @param sensor       lectures du capteur du cycle (séries « pi:C », « nu:E »)
     * @param d            d_t (définition 6.10)
     * @param e            e_t
     */
    public Decision decide(Map<String, Observation> observations, Map<String, Double> sensor, double d, double e) {
        return decide(observations, null, sensor, d, e);
    }

    /**
     * Rejeu du cycle t à partir des seuls enregistrements (proposition 6.5, E3.6) : les évaluations enregistrées
     * remplacent l'étape 2 ; le capteur, l'oubli, les statistiques, l'admissibilité, la sélection et le réglage sont
     * recalculés par le même code que {@link #decide}.
     *
     * @param evaluations     StrategyEvaluation du cycle, une par stratégie de S_t
     * @param costs           coût observé de chaque stratégie exécutée (appels au raisonneur, D3-9)
     * @param retainedConcepts concepts cibles concernés par les retenus (V-ciblé seulement)
     */
    public Decision replay(Map<String, Criteria.Values> evaluations, Map<String, Double> costs,
                           Map<String, Set<String>> retainedConcepts, Map<String, Double> sensor, double d, double e) {
        Map<String, Observation> observations = new LinkedHashMap<>();
        for (String s : evaluations.keySet()) {
            observations.put(s, new Observation(0, 0, Set.of(), retainedConcepts.getOrDefault(s, Set.of()),
                    costs.get(s), null, null, 0));
        }
        return decide(observations, evaluations, sensor, d, e);
    }

    private Decision decide(Map<String, Observation> observations, Map<String, Criteria.Values> recorded,
                            Map<String, Double> sensor, double d, double e) {
        cycle++;
        List<String> executed = List.copyOf(current);
        if (!observations.keySet().equals(new HashSet<>(executed))) {
            throw new IllegalArgumentException("observations must cover exactly S_t = " + executed);
        }
        // 3. Observation (avant l'évaluation : la couverture du cycle est pondérée par δ_t, D3-14).
        Set<String> alarmed = mode == Mode.STATISTICAL ? Set.of() : drift.update(sensor);
        Set<String> concepts = new LinkedHashSet<>();
        for (String s : alarmed) {
            String c = DriftDetector.concept(s);
            if (c != null) {
                concepts.add(c);
            }
        }
        boolean alarm = !alarmed.isEmpty();
        alarms.add(alarm);
        alarmedConcepts.add(Set.copyOf(concepts));
        Set<String> recentConcepts = new LinkedHashSet<>();
        for (int u = Math.max(1, cycle - g.driftDuration() + 1); u <= cycle; u++) {
            recentConcepts.addAll(alarmedConcepts.get(u - 1));
        }
        Set<String> weighted = options.deltaHold() ? recentConcepts : concepts;
        Map<String, Double> omega = new LinkedHashMap<>();
        for (String c : g.targets()) {
            omega.put(c, 1 + g.lambda() * (weighted.contains(c) ? 1 : 0));
        }
        // 2. Évaluation des stratégies exécutées.
        Map<String, Criteria.Values> evaluations = new LinkedHashMap<>();
        for (String s : executed) {
            if (recorded != null) {
                evaluations.put(s, recorded.get(s));
                continue;
            }
            Observation o = observations.get(s);
            Criteria.Values v = Criteria.evaluate(g, o, executedEver.contains(s) ? lastRetained.get(s) : null, omega);
            if (mode == Mode.STATISTICAL) {
                double u = (1 - g.wCost()) * o.meanQuality() + g.wCost() * (1 - v.cost());
                v = new Criteria.Values(v.candidates(), v.conflicts(), v.retained(), v.coherence(), v.coverage(),
                        v.stability(), v.cost(), u);
            }
            evaluations.put(s, v);
        }
        // 4. Oubli (définition 6.8), statistiques actualisées pour toutes les stratégies.
        boolean recent = false;
        for (int u = Math.max(1, cycle - g.driftDuration() + 1); u <= cycle; u++) {
            recent |= alarms.get(u - 1);
        }
        double gamma = recent ? g.gammaBas() : g.gammaNom();
        for (String s : evaluations.keySet()) {
            concernedConcepts.computeIfAbsent(s, x -> new HashSet<>()).addAll(observations.get(s).retainedConcepts());
        }
        Map<String, Double> discounts = new LinkedHashMap<>();
        for (Strategy st : catalogue) {
            String s = st.id();
            boolean ex = evaluations.containsKey(s);
            double gs = gamma;
            if (options.targetedForgetting() && recent) {
                Set<String> c = new HashSet<>(concernedConcepts.getOrDefault(s, Set.of()));
                c.retainAll(recentConcepts);
                gs = c.isEmpty() ? g.gammaNom() : g.gammaBas();
            }
            discounts.put(s, gs);
            Double val = pendingValidity.get(s);
            nValidity.put(s, gs * nValidity.getOrDefault(s, 0.0) + (val == null ? 0 : 1));
            sumValidity.put(s, gs * sumValidity.getOrDefault(s, 0.0) + (val == null ? 0 : val));
            n.put(s, gs * n.get(s) + (ex ? 1 : 0));
            sumU.put(s, gs * sumU.get(s) + (ex ? evaluations.get(s).utility() : 0));
            sumCoh.put(s, gs * sumCoh.get(s) + (ex ? evaluations.get(s).coherence() : 0));
            sumCost.put(s, gs * sumCost.get(s) + (ex ? observations.get(s).cost() : 0));
            if (ex) {
                executedEver.add(s);
                lastRetained.put(s, observations.get(s).retainedClasses());
            }
        }
        if (maintenance) {
            nMaintenance = gamma * nMaintenance + 1;
            sumMaintenance = gamma * sumMaintenance + pendingMaintenance;
            budgetNow = g.budget() - sumMaintenance / nMaintenance;
        }
        double total = 0;
        for (Strategy st : catalogue) {
            total += n.get(st.id());
        }
        Map<String, Double> index = new HashMap<>();
        Map<String, Double> cost = new HashMap<>();
        Set<String> admissible = new LinkedHashSet<>();
        Map<String, double[]> estimates = new HashMap<>();
        for (Strategy st : catalogue) {
            String s = st.id();
            if (!executedEver.contains(s)) {
                index.put(s, Double.POSITIVE_INFINITY);
                cost.put(s, st.aprioriCost());
                admissible.add(s);
                continue;
            }
            double ns = n.get(s);
            double b = total > 1 ? 2 * Math.sqrt(g.xi() * Math.log(total) / ns) : Double.POSITIVE_INFINITY;
            double u = sumU.get(s) / ns;
            if (validityShare > 0 && nValidity.getOrDefault(s, 0.0) > 0) {
                u = (1 - validityShare) * u + validityShare * sumValidity.get(s) / nValidity.get(s);
            }
            double coh = sumCoh.get(s) / ns;
            cost.put(s, sumCost.get(s) / ns);
            index.put(s, u + b);
            if (mode == Mode.STATISTICAL || coh + b >= g.eta()) {
                admissible.add(s);
            }
            estimates.put(s, new double[] {u, coh, b});
        }
        List<String> next = select(index, admissible, cost);
        // Ajustement des seuils, après la sélection (section 6.4.3).
        ThresholdRule.Step step = mode == Mode.STATISTICAL || options.fixedPosition()
                ? new ThresholdRule.Step(cycle, tuning.position(), tuning.position(), d, e, "—") : tuning.step(d, e);
        List<Score> scores = new ArrayList<>();
        for (Strategy st : catalogue) {
            String s = st.id();
            double[] est = estimates.get(s);
            Double idx = Double.isInfinite(index.get(s)) ? null : index.get(s);
            Double bonus = est == null || Double.isInfinite(est[2]) ? null : est[2];
            scores.add(new Score(s, est == null ? null : est[0], n.get(s), bonus, idx, est == null ? null : est[1],
                    cost.get(s), admissible.contains(s), next.contains(s)));
        }
        current = next;
        return new Decision(cycle, executed, evaluations, alarmed, concepts, alarm, gamma, scores, List.copyOf(next),
                step.position(), step.next(), step.rule(), d, e, discounts);
    }

    /**
     * Sélection (section 6.2.6, algorithme 2, lignes 13 à 15) : admissibles par indice décroissant puis ordre fixe ; s
     * est ajoutée si S_{t+1} est vide ou si la somme des coûts estimés reste ≤ B (les suivantes sont examinées).
     */
    List<String> select(Map<String, Double> index, Set<String> admissible, Map<String, Double> cost) {
        List<String> order = new ArrayList<>(ids());
        List<String> ranked = new ArrayList<>(admissible);
        ranked.sort(Comparator.comparingDouble((String s) -> -index.get(s)).thenComparingInt(order::indexOf));
        List<String> out = new ArrayList<>();
        double sum = 0;
        for (String s : ranked) {
            if (out.isEmpty() || sum + cost.get(s) <= budgetNow) {
                out.add(s);
                sum += cost.get(s);
            }
        }
        return out;
    }

    private List<String> ids() {
        return catalogue.stream().map(Strategy::id).toList();
    }
}
