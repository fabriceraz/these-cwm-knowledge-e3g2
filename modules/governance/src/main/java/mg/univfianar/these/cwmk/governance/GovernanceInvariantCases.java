package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Outcome;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Cas positifs (P), négatifs (N) et limites (L) des invariants des codes 6.1 et 6.2 (E3.0, comme E1.3 et E2.1).
 * L'attendu est celui du chapitre (texte des sections 6.3.3, 6.3.6 et 6.3.7, définitions 6.1 à 6.3), pas celui du code
 * OCL : un écart entre les deux révèle un défaut de l'invariant ou de son évaluation.
 */
public final class GovernanceInvariantCases {

    public record Case(String invariant, String id, String description, Outcome expected, String basis,
                       Function<Builder, EObject> build) {
    }

    public record Result(Case c, Outcome written, Outcome adapted, Outcome corrected) {
        public boolean writtenAsExpected() {
            return c.expected() == written;
        }

        public boolean adaptedAsExpected() {
            return c.expected() == adapted;
        }

        public boolean correctedAsExpected() {
            return c.expected() == corrected;
        }
    }

    /** Fabrique d'objets d'un cas, placés à la racine d'une même ressource. */
    public static final class Builder {
        final CwmObjects f;
        private final Resource resource;
        private int counter;

        Builder(CwmObjects f) {
            this.f = f;
            ResourceSetImpl rs = new ResourceSetImpl();
            this.resource = new ResourceImpl(URI.createURI("mem:/case-e3.xmi"));
            rs.getResources().add(resource);
        }

        public EObject root(String metaclass) {
            EObject o = f.create(metaclass, metaclass.substring(metaclass.lastIndexOf(':') + 1).toLowerCase() + (++counter));
            resource.getContents().add(o);
            return o;
        }

        /** Politique de réinjection (θ_rej, θ_acc, r, w) ; famille facultative. */
        public EObject policy(String family, float reject, float accept, int r, int w) {
            EObject p = root("Reinjection::ReinjectionPolicy");
            if (family != null) {
                family(p, family);
            }
            CwmObjects.set(p, "rejectThreshold", reject);
            CwmObjects.set(p, "acceptThreshold", accept);
            CwmObjects.set(p, "stabilityThreshold", r);
            return CwmObjects.set(p, "window", w);
        }

        /** Ajoute une famille à la politique (family réalisée en [0..*], D3-11). */
        public EObject family(EObject policy, String literal) {
            EEnum type = (EEnum) policy.eClass().getEStructuralFeature("family").getEType();
            CwmObjects.add(policy, "family", type.getEEnumLiteral(literal).getInstance());
            return policy;
        }

        public EObject theta0() {
            return policy(null, 0.5f, 0.85f, 2, 3);
        }

        public EObject criterion(String kind, float weight) {
            EObject c = root("Reinjection::EvaluationCriterion");
            CwmObjects.setEnum(c, "kind", kind);
            CwmObjects.set(c, "weight", weight);
            return CwmObjects.set(c, "definition", "équation 6." + (2 + counter % 4));
        }

        /** Politique de gouvernance de docs/E3-criteres.md, avec les poids donnés (cohérence, couverture, stabilité, coût). */
        public EObject governance(float discount, float driftDiscount, float... weights) {
            EObject g = root("Reinjection::GovernancePolicy");
            CwmObjects.set(g, "discount", discount);
            CwmObjects.set(g, "driftDiscount", driftDiscount);
            CwmObjects.set(g, "exploration", 0.02f);
            CwmObjects.set(g, "admissibilityThreshold", 0.6f);
            CwmObjects.set(g, "relevanceThreshold", 0.5f);
            CwmObjects.set(g, "driftWeight", 1f);
            CwmObjects.set(g, "budget", 45.9f);
            CwmObjects.set(g, "phTolerance", 0.01f);
            CwmObjects.set(g, "phThreshold", 0.08f);
            CwmObjects.set(g, "driftDuration", 2);
            CwmObjects.set(g, "hysteresis", 3);
            CwmObjects.set(g, "tightenRate", 0.15f);
            CwmObjects.set(g, "relaxRate", 0.05f);
            CwmObjects.set(g, "expiryRate", 0.4f);
            String[] kinds = {"coherence", "coverage", "stability", "cost"};
            for (int i = 0; i < weights.length; i++) {
                CwmObjects.add(g, "criteria", criterion(kinds[i % 4], weights[i]));
            }
            CwmObjects.add(g, "policyChain", theta0());
            CwmObjects.add(g, "targets", CwmObjects.set(root("Ontology::AtomicClass"), "uri", "urn:k#EtudiantASuivre"));
            return g;
        }

        public EObject defaultGovernance() {
            return governance(0.9f, 0.6f, 0.35f, 0.25f, 0.25f, 0.15f);
        }

        public EObject model() {
            EObject m = root("Learning::SemanticDataMining");
            CwmObjects.setEnum(m, "reasoningType", "inductive");
            CwmObjects.set(m, "qualityMeasure", "confiance");
            return CwmObjects.setEnum(m, "dataRepresentation", "raw");
        }

        public EObject strategy(EObject model) {
            EObject s = root("Reinjection::LearningStrategy");
            CwmObjects.set(s, "model", model);
            return CwmObjects.set(s, "aprioriCost", 8f);
        }

        public EObject configuration(int cycle, EObject governance, List<EObject> strategies, List<EObject> policies) {
            EObject c = root("Reinjection::LearningConfiguration");
            CwmObjects.set(c, "cycle", cycle);
            strategies.forEach(s -> CwmObjects.add(c, "strategies", s));
            policies.forEach(p -> CwmObjects.add(c, "policies", p));
            return CwmObjects.set(c, "governance", governance);
        }

        /** Connaissance acquise produite au cycle donné par le modèle donné (provenance contenue). */
        public EObject acquired(int cycle, EObject producer) {
            EObject u = root("AcquiredExplicit::AcquiredKnowledge");
            CwmObjects.setEnum(u, "kind", "domain");
            CwmObjects.set(u, "confidence", 0.9f);
            CwmObjects.setEnum(u, "status", "tentative");
            EObject p = f.create("AcquiredExplicit::Provenance", "prov" + (++counter));
            CwmObjects.set(p, "cycle", cycle);
            CwmObjects.set(p, "timestamp", "2026-11-01T00:00:00Z");
            if (producer != null) {
                CwmObjects.set(p, "strategy", producer);
            }
            return CwmObjects.set(u, "provenance", p);
        }

        public EObject decision(EObject knowledge, int cycle, EObject policy) {
            EObject d = root("Reinjection::ReinjectionDecision");
            CwmObjects.set(d, "cycle", cycle);
            CwmObjects.setEnum(d, "status", "tentative");
            CwmObjects.setEnum(d, "reason", "quarantined");
            CwmObjects.setEnum(d, "entryLevel", "tbox");
            CwmObjects.set(d, "quality", 0.9f);
            CwmObjects.set(d, "stability", 1);
            CwmObjects.set(d, "knowledge", knowledge);
            if (policy != null) {
                CwmObjects.set(d, "policy", policy);
            }
            return d;
        }

        public EObject score(EObject strategy, Float index, boolean admissible, boolean selected) {
            EObject s = f.create("Reinjection::StrategyScore", "score" + (++counter));
            CwmObjects.set(s, "strategy", strategy);
            CwmObjects.set(s, "weight", index == null ? 0f : 1.8f);
            if (index != null) {
                CwmObjects.set(s, "estimatedUtility", 0.7f);
                CwmObjects.set(s, "bonus", index - 0.7f);
                CwmObjects.set(s, "index", index);
            }
            CwmObjects.set(s, "admissible", admissible);
            return CwmObjects.set(s, "selected", selected);
        }

        public EObject evaluation(EObject strategy, int cycle) {
            EObject e = f.create("Reinjection::StrategyEvaluation", "evaluation" + (++counter));
            CwmObjects.set(e, "strategy", strategy);
            CwmObjects.set(e, "cycle", cycle);
            CwmObjects.set(e, "candidates", 4);
            CwmObjects.set(e, "conflicts", 0);
            CwmObjects.set(e, "retained", 4);
            for (String n : List.of("coherence", "coverage", "cost", "utility")) {
                CwmObjects.set(e, n, 0.5f);
            }
            return e;
        }

        public EObject governanceDecision(int cycle, EObject observed, EObject chosen) {
            EObject d = root("Reinjection::GovernanceDecision");
            CwmObjects.set(d, "cycle", cycle);
            CwmObjects.set(d, "observed", observed);
            CwmObjects.set(d, "chosen", chosen);
            return CwmObjects.set(d, "discountUsed", 0.9f);
        }

        /**
         * Scénario de référence : stratégies s1 (exécutée au cycle 1, choisie pour le cycle 2) et s2 (exécutée au cycle 1,
         * écartée) ; décision de gouvernance du cycle 1 cohérente. Rend {décision, κ1, κ2, s1, s2, politique, gouvernance}.
         */
        public EObject[] reference() {
            EObject g = defaultGovernance();
            EObject p = theta0();
            EObject s1 = strategy(model());
            EObject s2 = strategy(model());
            EObject k1 = configuration(1, g, List.of(s1, s2), List.of(p));
            EObject k2 = configuration(2, g, List.of(s1), List.of(p));
            EObject d = governanceDecision(1, k1, k2);
            CwmObjects.add(d, "evaluations", evaluation(s1, 1));
            CwmObjects.add(d, "evaluations", evaluation(s2, 1));
            CwmObjects.add(d, "scores", score(s1, 1.2f, true, true));
            CwmObjects.add(d, "scores", score(s2, 0.9f, true, false));
            return new EObject[] {d, k1, k2, s1, s2, p, g};
        }
    }

    private GovernanceInvariantCases() {
    }

    public static List<Case> all() {
        Outcome a = Outcome.ACCEPT;
        Outcome r = Outcome.REJECT;
        String bornes = "code-6.1/bornes";
        String parametres = "code-6.1/parametres";
        String uneParCycle = "code-6.1/uneParCycle";
        String defaut = "code-6.1/politiqueParDefaut";
        String causale = "code-6.1/connexionCausale";
        String coherence = "code-6.2/coherenceDecision";
        String origine = "code-6.2/origine";
        List<Case> cases = new ArrayList<>();

        // ---------------------------------------------------------------- bornes (définition 5.5)
        cases.add(new Case(bornes, "P1", "θ0 = (0,5 ; 0,85 ; 2 ; 3)", a, "définition 5.5, section 5.6", Builder::theta0));
        cases.add(new Case(bornes, "N1", "seuil de rejet supérieur au seuil d'acceptation", r, "définition 5.5",
                b -> b.policy(null, 0.9f, 0.85f, 2, 3)));
        cases.add(new Case(bornes, "N2", "fenêtre nulle", r, "définition 5.5 (w ≥ 1)", b -> b.policy(null, 0.5f, 0.85f, 2, 0)));
        cases.add(new Case(bornes, "N3", "politique de deux familles", r, "figure 6.3 (family [0..1]), D3-11",
                b -> b.family(b.policy("assertion", 0.5f, 0.85f, 1, 3), "logical")));
        cases.add(new Case(bornes, "L1", "seuils égaux à 1, r = w = 1 (bornes atteintes)", a, "définition 5.5",
                b -> b.policy(null, 1f, 1f, 1, 1)));
        cases.add(new Case(bornes, "L2", "politique « assertions » (r = 1, D2-5)", a, "section 6.3.3, D3-2",
                b -> b.policy("assertion", 0.5f, 0.85f, 1, 3)));

        // ---------------------------------------------------------------- parametres (section 6.3.3)
        cases.add(new Case(parametres, "P1", "politique de docs/E3-criteres.md (poids 0,35 ; 0,25 ; 0,25 ; 0,15)", a,
                "section 6.3.3, éq. 6.6", Builder::defaultGovernance));
        cases.add(new Case(parametres, "N1", "poids de somme 0,9", r, "éq. 6.6 (Σ w = 1)",
                b -> b.governance(0.9f, 0.6f, 0.35f, 0.25f, 0.15f, 0.15f)));
        cases.add(new Case(parametres, "N2", "γ_bas > γ_nom", r, "définition 6.8", b -> b.governance(0.6f, 0.9f,
                0.35f, 0.25f, 0.25f, 0.15f)));
        cases.add(new Case(parametres, "N3", "deux critères de même nature", r, "section 6.3.3 (quatre critères)",
                b -> b.governance(0.9f, 0.6f, 0.35f, 0.25f, 0.25f, 0.15f, 0f)));
        cases.add(new Case(parametres, "L1", "pas d'oubli : γ_bas = γ_nom = 1", a, "définition 6.8 (γ ∈ ]0, 1])",
                b -> b.governance(1f, 1f, 0.35f, 0.25f, 0.25f, 0.15f)));
        cases.add(new Case(parametres, "L2", "poids (0,1 ; 0,2 ; 0,3 ; 0,4), de somme 1 en décimal", a,
                "éq. 6.6 (Σ w = 1) ; poids de type Core::Float (simple précision)",
                b -> b.governance(0.9f, 0.6f, 0.1f, 0.2f, 0.3f, 0.4f)));

        // ---------------------------------------------------------------- uneParCycle (définition 6.1)
        cases.add(new Case(uneParCycle, "P1", "configurations des cycles 1 et 2", a, "définition 6.1",
                b -> b.reference()[2]));
        cases.add(new Case(uneParCycle, "N1", "deux configurations au cycle 2", r, "définition 6.1 (κ_t unique)", b -> {
            EObject[] ref = b.reference();
            b.configuration(2, ref[6], List.of(ref[4]), List.of(ref[5]));
            return ref[2];
        }));

        // ---------------------------------------------------------------- politiqueParDefaut (section 6.3.3)
        cases.add(new Case(defaut, "P1", "politique par défaut et politique « assertions »", a, "section 6.3.3", b -> {
            EObject[] ref = b.reference();
            CwmObjects.add(ref[2], "policies", b.policy("assertion", 0.5f, 0.85f, 1, 3));
            return ref[2];
        }));
        cases.add(new Case(defaut, "N1", "deux politiques sans famille", r, "section 6.3.3 (« dont un par défaut »)", b -> {
            EObject[] ref = b.reference();
            CwmObjects.add(ref[2], "policies", b.theta0());
            return ref[2];
        }));
        cases.add(new Case(defaut, "N2", "deux politiques « assertions »", r, "section 6.3.3 (un jeu par famille)", b -> {
            EObject[] ref = b.reference();
            CwmObjects.add(ref[2], "policies", b.policy("assertion", 0.5f, 0.85f, 1, 3));
            CwmObjects.add(ref[2], "policies", b.policy("assertion", 0.5f, 0.9f, 1, 3));
            return ref[2];
        }));
        cases.add(new Case(defaut, "L1", "seule la politique par défaut", a, "section 6.3.3", b -> b.reference()[2]));
        cases.add(new Case(defaut, "L2", "une politique de famille logical, sans politique par défaut", r,
                "section 6.3.3 (« dont un par défaut »)", b -> {
            EObject[] ref = b.reference();
            EObject g = ref[6];
            return b.configuration(3, g, List.of(ref[3]), List.of(b.policy("logical", 0.5f, 0.85f, 2, 3)));
        }));

        // ---------------------------------------------------------------- connexionCausale (définition 6.3 (ii))
        cases.add(new Case(causale, "P1", "décision du cycle 2 sous la politique de κ2, candidat de s1 ∈ S2", a,
                "section 6.3.3, définition 6.3 (ii)", b -> {
            EObject[] ref = b.reference();
            return b.decision(b.acquired(2, CwmObjects.get(ref[3], "model") instanceof EObject m ? m : null), 2, ref[5]);
        }));
        cases.add(new Case(causale, "N1", "politique hors de κ2", r, "section 6.3.3", b -> {
            EObject[] ref = b.reference();
            return b.decision(b.acquired(2, (EObject) CwmObjects.get(ref[3], "model")), 2, b.theta0());
        }));
        cases.add(new Case(causale, "N2", "candidat du cycle 2 produit par s2 ∉ S2", r, "section 6.3.3", b -> {
            EObject[] ref = b.reference();
            return b.decision(b.acquired(2, (EObject) CwmObjects.get(ref[4], "model")), 2, ref[5]);
        }));
        cases.add(new Case(causale, "L1", "expiration au cycle 2 d'un objet produit au cycle 1 par s2 ∉ S2", a,
                "section 6.3.3 (décisions sur des objets antérieurs)", b -> {
            EObject[] ref = b.reference();
            return b.decision(b.acquired(1, (EObject) CwmObjects.get(ref[4], "model")), 2, ref[5]);
        }));
        cases.add(new Case(causale, "L2", "référentiel d'E2 : aucune configuration, politique vide", a, "section 6.3.7",
                b -> b.decision(b.acquired(1, b.model()), 1, null)));
        cases.add(new Case(causale, "L3", "configuration au cycle 2, décision sans politique", r,
                "section 6.3.3 (« chaque décision … désigne la politique »)", b -> {
            EObject[] ref = b.reference();
            return b.decision(b.acquired(2, (EObject) CwmObjects.get(ref[3], "model")), 2, null);
        }));

        // ---------------------------------------------------------------- coherenceDecision (section 6.3.6)
        cases.add(new Case(coherence, "P1", "décision du cycle 1 cohérente", a, "section 6.3.6", b -> b.reference()[0]));
        cases.add(new Case(coherence, "N1", "κ2 contient une stratégie non choisie", r, "section 6.3.6", b -> {
            EObject[] ref = b.reference();
            CwmObjects.add(ref[2], "strategies", ref[4]);
            return ref[0];
        }));
        cases.add(new Case(coherence, "N2", "stratégie choisie non admissible", r, "section 6.3.6, définition 6.6", b -> {
            EObject[] ref = b.reference();
            @SuppressWarnings("unchecked")
            List<EObject> scores = (List<EObject>) CwmObjects.get(ref[0], "scores");
            CwmObjects.set(scores.get(0), "admissible", false);
            return ref[0];
        }));
        cases.add(new Case(coherence, "N3", "politique de gouvernance différente dans κ2", r,
                "section 6.3.3 (le contrôleur ne la modifie pas)", b -> {
            EObject[] ref = b.reference();
            CwmObjects.set(ref[2], "governance", b.defaultGovernance());
            return ref[0];
        }));
        cases.add(new Case(coherence, "N4", "évaluation d'une stratégie non exécutée", r, "section 6.3.6", b -> {
            EObject[] ref = b.reference();
            CwmObjects.add(ref[0], "evaluations", b.evaluation(b.strategy(b.model()), 1));
            return ref[0];
        }));
        cases.add(new Case(coherence, "L1", "stratégie jamais exécutée choisie : indice et bonus vides (+∞)", a,
                "section 6.2.6 (indice infini), algorithme 2 (initialisation)", b -> {
            EObject[] ref = b.reference();
            EObject s3 = b.strategy(b.model());
            CwmObjects.add(ref[0], "scores", b.score(s3, null, true, true));
            CwmObjects.add(ref[2], "strategies", s3);
            return ref[0];
        }));

        // ---------------------------------------------------------------- origine (section 6.3.6)
        cases.add(new Case(origine, "P1", "κ2 choisie par la décision du cycle 1", a, "section 6.3.6", b -> b.reference()[2]));
        cases.add(new Case(origine, "P2", "κ1, première configuration, sans décision", a, "algorithme 2 (initialisation)",
                b -> b.reference()[1]));
        cases.add(new Case(origine, "N1", "κ3 sans décision", r, "section 6.3.6", b -> {
            EObject[] ref = b.reference();
            return b.configuration(3, ref[6], List.of(ref[3]), List.of(ref[5]));
        }));
        cases.add(new Case(origine, "L1", "κ2 choisie par deux décisions", r, "section 6.3.6 (one)", b -> {
            EObject[] ref = b.reference();
            b.governanceDecision(1, ref[1], ref[2]);
            return ref[2];
        }));
        cases.add(new Case(origine, "P3", "κ2 d'un entrepôt sans contrôleur, sans aucune décision (comparateur)", a,
                "D3-25, D4-16", b -> {
            EObject g = b.defaultGovernance();
            EObject p = b.theta0();
            EObject s = b.strategy(b.model());
            b.configuration(1, g, List.of(s), List.of(p));
            return b.configuration(2, g, List.of(s), List.of(p));
        }));
        return cases;
    }

    /** Exécute tous les cas sur les trois versions ; chaque cas a son propre ResourceSet. */
    public static List<Result> run(GovernanceInvariants invariants, CwmObjects objects) {
        List<Result> results = new ArrayList<>();
        for (Case c : all()) {
            EObject target = c.build().apply(new Builder(objects));
            GovernanceInvariants.Invariant inv = invariants.byId(c.invariant());
            results.add(new Result(c, outcome(invariants, inv, Variant.WRITTEN, target),
                    outcome(invariants, inv, Variant.ADAPTED, target), outcome(invariants, inv, Variant.CORRECTED, target)));
        }
        return results;
    }

    private static Outcome outcome(GovernanceInvariants invariants, GovernanceInvariants.Invariant inv, Variant v,
                                   EObject target) {
        if (!GovernanceInvariants.usable(inv, v)) {
            return Outcome.INVALID;
        }
        try {
            return invariants.evaluate(inv, v, target);
        } catch (RuntimeException e) {
            return Outcome.INVALID;
        }
    }
}
