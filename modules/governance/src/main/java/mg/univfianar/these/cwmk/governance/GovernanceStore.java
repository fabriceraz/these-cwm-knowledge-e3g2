package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Enregistrements de la gouvernance dans le référentiel (section 6.3, figure 6.3). Deux rôles distincts :
 * <ul>
 *   <li>{@link #setup} : écrit une fois, au début du run, le catalogue (LearningStrategy), la chaîne de politiques et
 *       les politiques fixes (ReinjectionPolicy), les critères et la politique de gouvernance (règle 14 de CLAUDE.md) ;
 *       ce n'est pas le contrôleur ;</li>
 *   <li>{@link #recordConfiguration} et {@link #recordDecision} : l'étape 5 de l'algorithme 2, seule écriture du
 *       contrôleur — LearningConfiguration, GovernanceDecision et ce qu'elle contient (proposition 6.1, règle 13).</li>
 * </ul>
 * {@link #WRITABLE_BY_CONTROLLER} donne les métaclasses que le contrôleur peut créer ou modifier (test G-sûreté).
 */
public final class GovernanceStore {

    /** Politique de réinjection (définition 5.5) : famille facultative (D3-2, D3-11), θ_rej, θ_acc, r, w. */
    public record PolicyParams(String family, double reject, double accept, int r, int w) {
    }

    /** Configuration lue dans le référentiel (définition 6.3 (ii)). */
    public record Configuration(int cycle, List<String> strategies, List<PolicyParams> policies) {
    }

    public static final List<String> WRITABLE_BY_CONTROLLER = List.of("LearningConfiguration", "GovernanceDecision",
            "StrategyEvaluation", "StrategyScore", "Indicator", "RevisionSignal", "ArbitrationSignal", "ChangeRequest");

    private final CwmObjects f;
    private final Resource resource;
    private final Map<String, EObject> strategies = new LinkedHashMap<>();
    private final List<EObject> chain = new ArrayList<>();
    private final List<EObject> fixedPolicies = new ArrayList<>();
    private final Map<String, EObject> targets = new LinkedHashMap<>();
    /** D5-22 : concepts des séries du capteur qui ne sont pas des cibles (vide hors de la génération 2). */
    private final Map<String, EObject> series = new LinkedHashMap<>();
    private final Map<Integer, EObject> configurations = new LinkedHashMap<>();
    private EObject governance;
    private boolean audit;
    /** Lot Q : politiques de famille de chaque position, qui remplacent les politiques hors chaîne (A10). */
    private final List<List<EObject>> familyPolicies = new ArrayList<>();
    /** D5-25 : lot R sans lot Q, politique logique de chaque position (vide sinon). */
    private final List<EObject> strictLogicalPolicies = new ArrayList<>();

    public GovernanceStore(CwmObjects f, Resource resource) {
        this.f = Objects.requireNonNull(f, "f must not be null");
        this.resource = Objects.requireNonNull(resource, "resource must not be null");
    }

    public Resource resource() {
        return resource;
    }

    private EObject root(String metaclass, String name) {
        EObject o = f.create(metaclass, name);
        resource.getContents().add(o);
        return o;
    }

    private EObject policy(PolicyParams p, String name) {
        EObject o = root("Reinjection::ReinjectionPolicy", name);
        if (p.family() != null) {
            EEnum type = (EEnum) o.eClass().getEStructuralFeature("family").getEType();
            CwmObjects.add(o, "family", type.getEEnumLiteral(p.family()).getInstance());
        }
        CwmObjects.set(o, "rejectThreshold", (float) p.reject());
        CwmObjects.set(o, "acceptThreshold", (float) p.accept());
        CwmObjects.set(o, "stabilityThreshold", p.r());
        return CwmObjects.set(o, "window", p.w());
    }

    /**
     * Écrit le catalogue, les politiques et la politique de gouvernance (début du run).
     *
     * @param models  modèle d'apprentissage (spécialisation de Learning::MLModel) de chaque stratégie, dans l'ordre fixe
     * @param chainP  chaîne de politiques θ^(1) ⪯ … ⪯ θ^(m) (définition 6.9), sans famille
     * @param fixed   politiques de famille hors chaîne (famille assertion, r = 1 : D2-5, D3-2)
     */
    public void setup(GovernanceParameters g, List<Controller.Strategy> catalogue, Map<String, EObject> models,
                      List<PolicyParams> chainP, List<PolicyParams> fixed) {
        for (Controller.Strategy s : catalogue) {
            EObject st = root("Reinjection::LearningStrategy", s.id());
            CwmObjects.set(st, "model", Objects.requireNonNull(models.get(s.id()), "no model for " + s.id()));
            CwmObjects.set(st, "aprioriCost", (float) s.aprioriCost());
            strategies.put(s.id(), st);
        }
        for (int i = 0; i < chainP.size(); i++) {
            chain.add(policy(chainP.get(i), "theta" + (i + 1)));
        }
        for (PolicyParams p : fixed) {
            fixedPolicies.add(policy(p, "theta-" + p.family()));
        }
        for (String c : g.targets()) {
            targets.put(c, CwmObjects.set(root("Ontology::AtomicClass", c), "uri", "urn:cible#" + c));
        }
        governance = root("Reinjection::GovernancePolicy", "gouvernance");
        Object[][] floats = {{"discount", g.gammaNom()}, {"driftDiscount", g.gammaBas()}, {"exploration", g.xi()},
                {"admissibilityThreshold", g.eta()}, {"relevanceThreshold", g.qMin()}, {"driftWeight", g.lambda()},
                {"budget", g.budget()}, {"phTolerance", g.zeta()}, {"phThreshold", g.phThreshold()},
                {"tightenRate", g.epsPlus()}, {"relaxRate", g.epsMinus()}, {"expiryRate", g.epsE()}};
        for (Object[] x : floats) {
            CwmObjects.set(governance, (String) x[0], (float) (double) (Double) x[1]);
        }
        CwmObjects.set(governance, "driftDuration", g.driftDuration());
        CwmObjects.set(governance, "hysteresis", g.hysteresis());
        chain.forEach(p -> CwmObjects.add(governance, "policyChain", p));
        String[][] kinds = {{"coherence", "équation 6.2"}, {"coverage", "équation 6.3"}, {"stability", "équation 6.4"},
                {"cost", "équation 6.5"}};
        double[] weights = {g.wCoh(), g.wCov(), g.wStab(), g.wCost()};
        for (int i = 0; i < 4; i++) {
            EObject c = root("Reinjection::EvaluationCriterion", kinds[i][0]);
            CwmObjects.setEnum(c, "kind", kinds[i][0]);
            CwmObjects.set(c, "weight", (float) weights[i]);
            CwmObjects.set(c, "definition", kinds[i][1]);
            CwmObjects.add(governance, "criteria", c);
        }
        targets.values().forEach(c -> CwmObjects.add(governance, "targets", c));
    }

    /** κ_t = (S_t, θ^(p_t)) : LearningConfiguration du cycle (étape 5 ; κ_1 à l'initialisation). */
    public EObject recordConfiguration(int cycle, List<String> selected, int position) {
        EObject c = root("Reinjection::LearningConfiguration", "kappa" + cycle);
        CwmObjects.set(c, "cycle", cycle);
        for (String s : selected) {
            CwmObjects.add(c, "strategies", strategies.get(s));
        }
        CwmObjects.add(c, "policies", chain.get(position - 1));
        (familyPolicies.isEmpty() ? fixedPolicies : familyPolicies.get(position - 1)).forEach(p -> CwmObjects.add(c, "policies", p));
        if (!strictLogicalPolicies.isEmpty()) {
            CwmObjects.add(c, "policies", strictLogicalPolicies.get(position - 1));
        }
        CwmObjects.set(c, "governance", governance);
        configurations.put(cycle, c);
        return c;
    }

    public EObject configuration(int cycle) {
        return configurations.get(cycle);
    }

    public EObject strategy(String id) {
        return strategies.get(id);
    }

    /**
     * Option d'E4, début du run : B1 et B2 (politique de gouvernance), B6 (base des stratégies). Écrit une fois, comme
     * {@link #setup} ; ce n'est pas le contrôleur.
     */
    public void setupAudit(GovernanceParameters g, Map<String, String> bases, String controllerMode, Controller.Options options,
                           boolean observingCounters) {
        audit = true;
        strategies.forEach((id, st) -> CwmObjects.set(st, "base", bases.getOrDefault(id, id)));
        CwmObjects.set(governance, "sensorPeriod", g.seasonPeriod());
        CwmObjects.set(governance, "horizon", g.horizon());
        CwmObjects.set(governance, "signalWindow", g.signalWindow());
        CwmObjects.set(governance, "controllerMode", controllerMode);
        CwmObjects.set(governance, "fixedPosition", options.fixedPosition());
        CwmObjects.set(governance, "deltaHold", options.deltaHold());
        CwmObjects.set(governance, "targetedForgetting", options.targetedForgetting());
        CwmObjects.set(governance, "observingCounters", observingCounters);
    }

    /**
     * Génération 2, début du run : propriétés obligatoires de models/g2 (MM-9, MM-10), et politiques de famille par position (C6-3).
     *
     * @param perPosition par position de la chaîne, politiques de chaque famille, avec q_min^f ({famille → q_min})
     */
    public void setupG2(int validityDelay, double validityShare, double[] costCoefficients, List<List<PolicyParams>> perPosition,
                        Map<String, Double> qMin) {
        CwmObjects.set(governance, "validityDelay", validityDelay);
        CwmObjects.set(governance, "validityShare", (float) validityShare);
        CwmObjects.set(governance, "costLearning", (float) costCoefficients[0]);
        CwmObjects.set(governance, "costTest", (float) costCoefficients[1]);
        CwmObjects.set(governance, "costJustification", (float) costCoefficients[2]);
        for (int i = 0; i < perPosition.size(); i++) {
            List<EObject> policies = new ArrayList<>();
            for (PolicyParams p : perPosition.get(i)) {
                EObject o = policy(p, "theta" + (i + 1) + "-" + p.family());
                Double q = qMin.get(p.family());
                if (q != null) {
                    CwmObjects.set(o, "relevanceThreshold", (float) (double) q);
                }
                policies.add(o);
            }
            familyPolicies.add(policies);
        }
    }

    /**
     * D5-25 : sous le lot R sans le lot Q, politique de la famille logique à chaque position de la chaîne, aux seuils de C5-11 que le
     * service applique ; ajoutée à κ_t après la chaîne et la politique des assertions, que rien ne change. Sous le lot Q, ces seuils
     * passent par les politiques de famille de {@link #setupG2} (D5-22).
     */
    public void setupStrictLogical(List<PolicyParams> perPosition) {
        for (int i = 0; i < perPosition.size(); i++) {
            strictLogicalPolicies.add(policy(perPosition.get(i), "theta" + (i + 1) + "-" + perPosition.get(i).family()));
        }
    }

    /** D5-22 : seuil de validité des lots D et V (C5-13, C6-7), lu dans la configuration du run ; sans effet hors de models/g2. */
    public void recordValidityThreshold(double threshold) {
        if (governance.eClass().getEStructuralFeature("validityThreshold") != null) {
            CwmObjects.set(governance, "validityThreshold", (float) threshold);
        }
    }

    /**
     * D5-32 (MM-11, L12 d'E4G2) : lots actifs du run, dans l'ordre de l'énumération G2Lot, une fois par run (règle 23 : référentiel
     * seul). Sans effet hors de models/g2.
     */
    public void recordLots(Collection<String> active) {
        writeLots(governance, active);
    }

    static void writeLots(EObject governance, Collection<String> active) {
        if (governance.eClass().getEStructuralFeature("lots") == null) {
            return;
        }
        EEnum type = (EEnum) governance.eClass().getEStructuralFeature("lots").getEType();
        for (org.eclipse.emf.ecore.EEnumLiteral l : type.getELiterals()) {
            if (active.contains(l.getLiteral())) {
                CwmObjects.add(governance, "lots", l.getInstance());
            }
        }
        if (active.stream().anyMatch(x -> type.getEEnumLiteral(x) == null)) {
            throw new IllegalArgumentException("lot inconnu dans " + active);
        }
    }

    /**
     * D5-22 (S1 du diagnostic d'E4) : concept de chaque série du capteur qui n'est pas une cible, pour que l'audit ne lise plus le
     * nom de l'indicateur. Appelé par le lanceur avec les concepts lus par le capteur, avant l'enregistrement de la décision ; les
     * concepts cibles gardent leur objet, et la politique de gouvernance ne change pas.
     */
    public void seriesConcepts(java.util.Collection<String> concepts) {
        for (String c : concepts) {
            if (!targets.containsKey(c) && !series.containsKey(c)) {
                series.put(c, CwmObjects.set(root("Ontology::AtomicClass", c), "uri", "urn:serie#" + c));
            }
        }
    }

    /**
     * Génération 2, fin du cycle : règle et positions structurées (MM-4), validation différée et fond de chaque exécution (MM-6, MM-9).
     *
     * @param validity   {e, v, C_val} reçus au cycle t pour l'exécution de t − D, par stratégie ; enregistrés sur l'évaluation de t − D
     * @param statistics {N_val, Σ_val} par stratégie
     * @param background objets de fond de l'exécution, par stratégie
     * @param evidence   décisions de réinjection du cycle, par stratégie
     */
    public void recordG2(EObject gd, Controller.Decision d, int delay, Map<String, double[]> validity, Map<String, double[]> statistics,
                         Map<String, List<EObject>> background, Map<String, List<EObject>> evidence) {
        CwmObjects.setEnum(gd, "rule", switch (d.rule()) {
            case "durcir" -> "tighten";
            case "relâcher" -> "relax";
            default -> "hold";
        });
        CwmObjects.set(gd, "positionBefore", d.position());
        CwmObjects.set(gd, "positionAfter", d.nextPosition());
        for (Object x : (List<?>) CwmObjects.get(gd, "evaluations")) {
            EObject ev = (EObject) x;
            String s = (String) CwmObjects.get((EObject) CwmObjects.get(ev, "strategy"), "name");
            writeBackground(ev, background.getOrDefault(s, List.of()));
            evidence.getOrDefault(s, List.of()).forEach(k -> CwmObjects.add(ev, "evidence", k));
        }
        for (Object x : (List<?>) CwmObjects.get(gd, "scores")) {
            EObject sc = (EObject) x;
            String s = (String) CwmObjects.get((EObject) CwmObjects.get(sc, "strategy"), "name");
            double[] st = statistics.getOrDefault(s, new double[2]);
            CwmObjects.set(sc, "validityWeight", (float) st[0]);
            CwmObjects.set(sc, "validityTotal", (float) st[1]);
        }
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("GovernanceDecision") && Integer.valueOf(d.cycle() - delay).equals(CwmObjects.get(o, "cycle"))) {
                for (Object x : (List<?>) CwmObjects.get(o, "evaluations")) {
                    EObject ev = (EObject) x;
                    double[] v = validity.get((String) CwmObjects.get((EObject) CwmObjects.get(ev, "strategy"), "name"));
                    if (v != null) {
                        CwmObjects.set(ev, "validityEvaluated", (int) v[0]);
                        CwmObjects.set(ev, "validityValid", (int) v[1]);
                        CwmObjects.set(ev, "deferredValidity", (float) v[2]);
                    }
                }
            }
        }
    }

    /**
     * D5-30 : écrit le fond d'une exécution (MM-6) dans un ordre déterministe, par nom d'objet puis par position dans le référentiel.
     * L'ordre venait de {@code Candidate.background()} et variait d'un run à l'autre (premier essai à blanc d'E3G2) ; seule la trace
     * est triée, la liste dont se sert l'algorithme n'est pas touchée.
     */
    static void writeBackground(EObject evaluation, Collection<EObject> background) {
        traceOrder(background).forEach(k -> CwmObjects.add(evaluation, "background", k));
    }

    /** Ordre de trace : nom, puis fragment d'URI dans le référentiel (ex aequo de nom), sans changer la collection reçue. */
    static List<EObject> traceOrder(Collection<EObject> objects) {
        List<EObject> out = new ArrayList<>(objects);
        out.sort(Comparator.comparing((EObject o) -> String.valueOf(CwmObjects.get(o, "name")))
                .thenComparing(o -> o.eResource() == null ? "" : o.eResource().getURIFragment(o)));
        return out;
    }

    /** {@link #recordDecision(Controller.Decision, Map, Map)} sans coûts observés (hors de l'option d'E4). */
    public EObject recordDecision(Controller.Decision d, Map<String, Double> indicators) {
        return recordDecision(d, indicators, Map.of());
    }

    /**
     * Étape 5 : GovernanceDecision du cycle t (évaluations, estimations, indicateurs, γ_t, règles) et κ_{t+1}.
     *
     * @param indicators indicateurs du cycle : clé « domain:proportion:C », « domain:novelty:E », « domain:drift:C »,
     *                   « policy:<IndicatorKind> »
     * @param observedCosts coût observé de chaque stratégie exécutée (B3 ; lu seulement sous l'option d'E4)
     */
    public EObject recordDecision(Controller.Decision d, Map<String, Double> indicators, Map<String, Double> observedCosts) {
        EObject observed = Objects.requireNonNull(configurations.get(d.cycle()), "no configuration for cycle " + d.cycle());
        EObject chosen = recordConfiguration(d.cycle() + 1, d.next(), d.nextPosition());
        EObject gd = root("Reinjection::GovernanceDecision", "decision" + d.cycle());
        CwmObjects.set(gd, "cycle", d.cycle());
        CwmObjects.set(gd, "observed", observed);
        CwmObjects.set(gd, "chosen", chosen);
        CwmObjects.set(gd, "discountUsed", (float) d.gamma());
        CwmObjects.add(gd, "rules", "position " + d.position() + " -> " + d.nextPosition() + " : " + d.rule());
        if (d.alarm()) {
            CwmObjects.add(gd, "rules", "alarme : " + String.join(", ", d.alarmedSeries()));
        }
        for (Map.Entry<String, Criteria.Values> e : d.evaluations().entrySet()) {
            Criteria.Values v = e.getValue();
            EObject ev = f.create("Reinjection::StrategyEvaluation", "evaluation-" + e.getKey() + "-" + d.cycle());
            CwmObjects.set(ev, "strategy", strategies.get(e.getKey()));
            CwmObjects.set(ev, "cycle", d.cycle());
            CwmObjects.set(ev, "candidates", v.candidates());
            CwmObjects.set(ev, "conflicts", v.conflicts());
            CwmObjects.set(ev, "retained", v.retained());
            CwmObjects.set(ev, "coherence", (float) v.coherence());
            CwmObjects.set(ev, "coverage", (float) v.coverage());
            CwmObjects.set(ev, "cost", (float) v.cost());
            CwmObjects.set(ev, "utility", (float) v.utility());
            if (audit) {
                CwmObjects.set(ev, "observedCost", (float) (double) observedCosts.get(e.getKey()));
            }
            if (v.stability() != null) {
                CwmObjects.set(ev, "stability", (float) (double) v.stability());
            }
            CwmObjects.add(gd, "evaluations", ev);
        }
        for (Controller.Score s : d.scores()) {
            EObject sc = f.create("Reinjection::StrategyScore", "score-" + s.strategy() + "-" + d.cycle());
            CwmObjects.set(sc, "strategy", strategies.get(s.strategy()));
            CwmObjects.set(sc, "weight", (float) s.weight());
            if (s.estimatedUtility() != null) {
                CwmObjects.set(sc, "estimatedUtility", (float) (double) s.estimatedUtility());
            }
            if (s.bonus() != null) {
                CwmObjects.set(sc, "bonus", (float) (double) s.bonus());
            }
            if (s.index() != null) {
                CwmObjects.set(sc, "index", (float) (double) s.index());
            }
            CwmObjects.set(sc, "admissible", s.admissible());
            CwmObjects.set(sc, "selected", s.selected());
            if (audit) {
                CwmObjects.set(sc, "estimatedCost", (float) s.estimatedCost());
                CwmObjects.set(sc, "discount", (float) (double) d.discounts().get(s.strategy()));
            }
            CwmObjects.add(gd, "scores", sc);
        }
        for (Map.Entry<String, Double> e : indicators.entrySet()) {
            String[] k = e.getKey().split(":", 3);
            EObject in = f.create("Reinjection::Indicator", "indicator-" + e.getKey() + "-" + d.cycle());
            CwmObjects.setEnum(in, "scope", k[0]);
            CwmObjects.setEnum(in, "kind", k[1]);
            CwmObjects.set(in, "value", (float) (double) e.getValue());
            if (k.length > 2 && targets.containsKey(k[2])) {
                CwmObjects.set(in, "concept", targets.get(k[2]));
            } else if (k.length > 2 && series.containsKey(k[2])) {
                CwmObjects.set(in, "concept", series.get(k[2]));
            }
            CwmObjects.add(gd, "indicators", in);
        }
        return gd;
    }

    /** Lit κ_t dans le référentiel (définition 6.3 (ii)) : stratégies (noms) et politiques en vigueur. */
    public static Configuration read(Resource resource, int cycle) {
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("LearningConfiguration") && Integer.valueOf(cycle).equals(CwmObjects.get(o, "cycle"))) {
                List<String> s = new ArrayList<>();
                for (Object x : (List<?>) CwmObjects.get(o, "strategies")) {
                    s.add((String) CwmObjects.get((EObject) x, "name"));
                }
                List<PolicyParams> p = new ArrayList<>();
                for (Object x : (List<?>) CwmObjects.get(o, "policies")) {
                    EObject po = (EObject) x;
                    List<?> fam = (List<?>) CwmObjects.get(po, "family");
                    p.add(new PolicyParams(fam.isEmpty() ? null : fam.get(0).toString(),
                            (Float) CwmObjects.get(po, "rejectThreshold"), (Float) CwmObjects.get(po, "acceptThreshold"),
                            (Integer) CwmObjects.get(po, "stabilityThreshold"), (Integer) CwmObjects.get(po, "window")));
                }
                return new Configuration(cycle, s, p);
            }
        }
        throw new IllegalArgumentException("no LearningConfiguration for cycle " + cycle);
    }
}
