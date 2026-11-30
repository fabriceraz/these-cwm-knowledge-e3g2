package mg.univfianar.these.cwmk.evaluation;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom;
import org.semanticweb.owlapi.model.OWLObjectIntersectionOf;
import org.semanticweb.owlapi.model.OWLObjectMinCardinality;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Q4, validité prospective (docs/E3-protocole.md, docs/E3-criteres.md) : un objet confirmé au cycle t est valide s'il
 * le reste sur chacune des fenêtres t + 1 … t + k que l'on peut évaluer. Évaluateur indépendant de la réinjection, qui
 * lit les fenêtres futures (règle 16 : jamais lu par le contrôleur). Par sorte de connaissance :
 * <ul>
 *   <li>règle d'association (s1) ⨅ items(A) ⊑ B : précision sur les inscriptions étiquetées de la fenêtre u (items
 *       recalculés comme par la stratégie ; B = « à suivre à la fenêtre suivante » ou premier TMA échoué) ≥ q_min ;</li>
 *   <li>définition (s4) EtudiantEnDifficulte ≡ EtudiantActif ⊓ ≥ n aPasse.EvaluationEchouee : précision (« à suivre »)
 *       des inscriptions qu'elle couvre à la fenêtre u ≥ q_min ;</li>
 *   <li>descripteur statistique (s2, s3) : la stratégie, rejouée sur la fenêtre u, produit un descripteur de même
 *       grandeur ; écart absolu ≤ 0,05 pour une proportion (sélectivité, corrélation), écart relatif ≤ 0,05 sinon
 *       (médiane) — décision de l'auteur du 01/11/2026, D3-20 ;</li>
 *   <li>règle à exceptions (s1 sous le lot R, descripteur {@code regle:A&B=>C}, C5-11) : jugée comme une règle, et non comme une
 *       statistique — précision sur les inscriptions étiquetées qu'elle couvre à la fenêtre u ≥ q_min, avec le décompte de la
 *       validité différée (C5-13) et de Q6r ({@link S1WindowedRules#hits}) ; ce jugement ne dépend pas des réglages de production de
 *       s1 (seuil, gain, doublons, nombre de règles) — décision de l'auteur du 08/11/2026, D5-24 ;</li>
 *   <li>structure (s2) : la stratégie, rejouée sur u, produit le même axiome ;</li>
 *   <li>assertion de prédiction (s6, niveau abox) : exacte si l'inscription est « à suivre » à la fenêtre prédite
 *       (vérité à court terme) — rapportées à part (précision des assertions confirmées) ;</li>
 *   <li>correspondance (s5) : indépendante des données, non évaluée.</li>
 * </ul>
 * Une fenêtre u où la vérité n'est pas définie (dernière fenêtre d'une présentation pour « à suivre ») est sautée ; un
 * objet sans aucune fenêtre évaluable n'entre pas dans Q4.
 */
public final class ValidityEvaluator {

    public enum Kind { RULE, RULE_EXCEPTIONS, DEFINITION, STATISTIC, STRUCTURE, ASSERTIONS, CORRESPONDENCE, OTHER }

    /** Rejoue une stratégie (s2, s3) sur les données vues à la fin de la fenêtre du cycle u. */
    public interface Rerun {
        List<Candidate> run(String strategy, Cycle u) throws Exception;
    }

    private final WindowFeatures data;
    private final JsonNode config;
    private final double qMin;
    private final double tolerance;
    private final Rerun rerun;
    private final Map<String, Boolean> cache = new HashMap<>();
    private final Map<String, List<Candidate>> reruns = new HashMap<>();

    public ValidityEvaluator(WindowFeatures data, JsonNode config, double qMin, double tolerance, Rerun rerun) {
        this.data = data;
        this.config = config;
        this.qMin = qMin;
        this.tolerance = tolerance;
        this.rerun = rerun;
    }

    public static Kind kind(KnowledgeObject k) {
        if (k.level() == Level.ABOX) {
            return Kind.ASSERTIONS;
        }
        if (k.proposal() != null) {
            return Kind.CORRESPONDENCE;
        }
        if (k.isStatistical()) {
            return statisticKind(k.statistic());
        }
        for (OWLAxiom ax : k.content()) {
            if (ax instanceof OWLEquivalentClassesAxiom) {
                return Kind.DEFINITION;
            }
            if (ax instanceof OWLSubClassOfAxiom s && k.level() == Level.TBOX) {
                return Kind.RULE;
            }
        }
        return k.level() == Level.STRUCTURE ? Kind.STRUCTURE : Kind.OTHER;
    }

    /**
     * Sorte d'un descripteur statistique : règle à exceptions si sa grandeur est {@code regle:…} (lot R, C5-11), statistique sinon.
     * Sans le lot R, aucun descripteur {@code regle:} n'existe : la classification d'E3 et d'E2G2 est inchangée (D5-24).
     */
    public static Kind statisticKind(mg.univfianar.these.cwmk.reinjection.Statistic s) {
        return s.quantity().startsWith(S1WindowedRules.RULE_PREFIX) ? Kind.RULE_EXCEPTIONS : Kind.STATISTIC;
    }

    /**
     * D5-24 : validité d'une règle à exceptions sur une fenêtre, jugée comme une règle. Précision de sa conclusion sur les
     * inscriptions étiquetées qu'elle couvre, au moins q_min ; null si elle n'en couvre aucune (fenêtre non évaluable). Même
     * décompte que la validité différée du lot D (C5-13) et que Q6r : {@link S1WindowedRules#hits}.
     */
    public static Boolean ruleWithExceptions(String quantity, Iterable<WindowInscription> labelled, double qMin) {
        int[] h = S1WindowedRules.hits(labelled, S1WindowedRules.coverage(quantity), S1WindowedRules.ruleRisk(quantity));
        return h[0] == 0 ? null : (double) h[1] / h[0] >= qMin;
    }

    /** Validité de k sur la fenêtre du cycle u ; null si non évaluable. */
    public Boolean validAt(KnowledgeObject k, Cycle u) throws Exception {
        String key = k.id() + "@" + u.t();
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        Boolean v = switch (kind(k)) {
            case RULE -> rule(k, u);
            case RULE_EXCEPTIONS -> ruleWithExceptions(k.statistic().quantity(), labelled(u), qMin);
            case DEFINITION -> definition(k, u);
            case STATISTIC -> statistic(k, u);
            case STRUCTURE -> structure(k, u);
            default -> null;
        };
        cache.put(key, v);
        return v;
    }

    /** Valide sur toutes les fenêtres évaluables de t + 1 … t + horizon ; null si aucune ne l'est. */
    public Boolean valid(KnowledgeObject k, int t, int horizon) throws Exception {
        Boolean all = null;
        List<Cycle> cycles = WindowFeatures.cycles();
        for (int u = t + 1; u <= Math.min(t + horizon, Math.min(cycles.size(), WindowFeatures.lastCycle())); u++) {
            Boolean v = validAt(k, cycles.get(u - 1));
            if (v == null) {
                continue;
            }
            all = (all == null || all) && v;
        }
        return all;
    }

    private List<WindowInscription> labelled(Cycle u) throws SQLException {
        if (u.lastWindow()) {
            return List.of();
        }
        List<WindowInscription> out = new ArrayList<>();
        for (WindowInscription i : data.of(u.presentation(), u.window())) {
            if (i.toFollowNext() != null) {
                out.add(i);
            }
        }
        return out;
    }

    private Boolean rule(KnowledgeObject k, Cycle u) throws SQLException {
        OWLSubClassOfAxiom ax = (OWLSubClassOfAxiom) k.content().stream().filter(a -> a instanceof OWLSubClassOfAxiom)
                .findFirst().orElseThrow();
        if (S1WindowedRules.ontologyRule(ax)) {
            // Lot B : règle dans le vocabulaire de O^e, conséquent à la fenêtre suivante.
            java.util.function.Predicate<WindowInscription> covers = S1WindowedRules.coverage(ax);
            boolean risk = ax.getSuperClass().asOWLClass().getIRI().getFragment().equals("PreditARisque");
            int cover = 0;
            int hits = 0;
            for (WindowInscription i : labelled(u)) {
                if (covers.test(i)) {
                    cover++;
                    hits += risk == Boolean.TRUE.equals(i.toFollowNext()) ? 1 : 0;
                }
            }
            return cover == 0 ? null : (double) hits / cover >= qMin;
        }
        Set<String> antecedent = new HashSet<>();
        for (OWLClassExpression e : ax.getSubClass().asConjunctSet()) {
            antecedent.add(local(e.asOWLClass()));
        }
        OWLClassExpression sup = ax.getSuperClass();
        String consequent = sup.isOWLClass() ? local(sup.asOWLClass()) : "premierTMA_echec";
        JsonNode p = config.path(k.strategy());
        List<WindowInscription> examples = consequent.equals(S1WindowedRules.toFollowItem()) ? labelled(u)
                : data.of(u.presentation(), u.window());
        int cover = 0;
        int hits = 0;
        for (WindowInscription i : examples) {
            List<String> items = S1WindowedRules.items(i, p);
            if (!items.containsAll(antecedent)) {
                continue;
            }
            cover++;
            boolean y = consequent.equals(S1WindowedRules.toFollowItem()) ? Boolean.TRUE.equals(i.toFollowNext())
                    : items.contains(consequent);
            hits += y ? 1 : 0;
        }
        return cover == 0 ? null : (double) hits / cover >= qMin;
    }

    private Boolean definition(KnowledgeObject k, Cycle u) throws SQLException {
        int n = -1;
        for (OWLAxiom ax : k.content()) {
            if (ax instanceof OWLEquivalentClassesAxiom eq) {
                for (OWLClassExpression e : eq.getClassExpressions()) {
                    if (e instanceof OWLObjectIntersectionOf in) {
                        for (OWLClassExpression x : in.getOperands()) {
                            if (x instanceof OWLObjectMinCardinality mc) {
                                n = mc.getCardinality();
                            }
                        }
                    }
                }
            }
        }
        if (n < 0) {
            return null;
        }
        int cover = 0;
        int hits = 0;
        for (WindowInscription i : labelled(u)) {
            // Même lecture que la stratégie s4 : actif = au moins un jour actif jusqu'à la coupure.
            if (i.activeDaysToCut() > 0 && i.failedToCut() >= n) {
                cover++;
                hits += Boolean.TRUE.equals(i.toFollowNext()) ? 1 : 0;
            }
        }
        return cover == 0 ? null : (double) hits / cover >= qMin;
    }

    private List<Candidate> rerunAt(String strategy, Cycle u) throws Exception {
        String key = strategy + "@" + u.t();
        List<Candidate> c = reruns.get(key);
        if (c == null) {
            c = rerun.run(strategy, u);
            reruns.put(key, c);
        }
        return c;
    }

    private Boolean statistic(KnowledgeObject k, Cycle u) throws Exception {
        for (Candidate c : rerunAt(k.strategy(), u)) {
            if (c.statistic() != null && c.statistic().quantity().equals(k.statistic().quantity())) {
                String kind = k.statistic().kind();
                if (kind.equals("selectivity") || kind.equals("correlation")) {
                    return Math.abs(k.statistic().estimate() - c.statistic().estimate()) <= tolerance;
                }
                return k.statistic().matches(c.statistic(), tolerance);
            }
        }
        return false;
    }

    private Boolean structure(KnowledgeObject k, Cycle u) throws Exception {
        for (Candidate c : rerunAt(k.strategy(), u)) {
            if (c.content().equals(k.content())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Précision des assertions de prédiction d'un objet de niveau abox : part des inscriptions affirmées
     * PreditARisque qui sont « à suivre » à la fenêtre prédite (celle qui suit la fenêtre de production).
     */
    public double[] assertionHits(KnowledgeObject k) throws SQLException {
        Cycle produced = WindowFeatures.cycles().get(k.firstCycle() - 1);
        Map<String, WindowInscription> byIri = new HashMap<>();
        for (WindowInscription i : data.of(produced.presentation(), produced.window())) {
            byIri.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString(), i);
        }
        int n = 0;
        int hits = 0;
        for (OWLAxiom ax : k.content()) {
            if (ax instanceof OWLClassAssertionAxiom ca && ca.getIndividual().isNamed()) {
                WindowInscription i = byIri.get(ca.getIndividual().asOWLNamedIndividual().getIRI().toString());
                if (i == null || i.toFollowNext() == null) {
                    continue;
                }
                n++;
                hits += i.toFollowNext() ? 1 : 0;
            }
        }
        return new double[] {hits, n};
    }

    private static String local(OWLClass c) {
        String iri = c.getIRI().toString();
        return iri.startsWith(Vocabulary.LEARNED) ? iri.substring(Vocabulary.LEARNED.length()) : c.getIRI().getShortForm();
    }
}
