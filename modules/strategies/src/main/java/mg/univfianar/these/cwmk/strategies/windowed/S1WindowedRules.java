package mg.univfianar.these.cwmk.strategies.windowed;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.G2Lots;
import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import smile.association.ARM;
import smile.association.AssociationRule;
import smile.association.FPTree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * s1a, s1b — variantes de s1 d'E2 (règles d'association, FP-growth de Smile) sur les cycles par fenêtres
 * (spec/catalogue-strategies.md). Transactions : les exemples étiquetés du cycle ({@link WindowedStrategy.Context#labelled}),
 * une par inscription et par fenêtre j′, avec l'item {@code suivre_fenetre_suivante} si la vérité à court terme de
 * j′ + 1 est vraie. Antécédents admis selon la variante ({@code attributs}) :
 * <ul>
 *   <li>« activite » (s1a) : clics des semaines 1 à 3 et de la fenêtre (faible / moyen / fort), niveau d'études,
 *       tranche d'âge ; conséquents : {@code suivre_fenetre_suivante}, {@code premierTMA_echec} ;</li>
 *   <li>« evaluation » (s1b) : évaluations remises et échouées à la coupure, moyenne des scores, premier TMA ;
 *       conséquent : {@code suivre_fenetre_suivante}.</li>
 * </ul>
 * Une règle A → B devient ⨅ items(A) ⊑ expr(B), avec expr(premierTMA = échec) = ∃aPasse.EvaluationEchouee comme en
 * E2 ; les autres items sont des concepts nouveaux de l'espace {@code appris#}.
 */
public final class S1WindowedRules implements WindowedStrategy {

    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    static final String TO_FOLLOW = "suivre_fenetre_suivante";
    /** Lot B : jours actifs d'ActiviteReguliere, comme l'ABox (D3-4). */
    private static final int REGULAR_ACTIVE_DAYS = 8;
    /** Concepts de prédiction de l'ontologie choisie : v2 renomme PreditReussite en PreditSansSuivi (S7, D5-19). */
    private static final Set<String> PREDICTIONS = Set.of("PreditARisque", noFollow());
    /** C5-11 : grandeur d'une règle à exceptions, {@code regle:<antécédent>=><conséquent>}. */
    public static final String RULE_PREFIX = "regle:";
    /** C5-11 : borne basse de Wilson exigée d'une règle stricte, et gain minimal sur le taux de base ; fixés a priori. */
    static final double STRICT_WILSON = 0.98;
    static final double MIN_LIFT = 1.1;

    private final String id;
    private long rows;

    public S1WindowedRules(String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public long rowsUsed() {
        return rows;
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        JsonNode p = ctx.params();
        List<WindowInscription> examples = ctx.labelled();
        rows = examples.size();
        if (examples.isEmpty()) {
            return List.of();
        }
        boolean activity = activity(p);
        boolean ontological = G2Lots.current().b();
        Map<String, Integer> items = new LinkedHashMap<>();
        List<String> names = new ArrayList<>();
        int[][] transactions = new int[examples.size()][];
        for (int r = 0; r < examples.size(); r++) {
            WindowInscription i = examples.get(r);
            List<String> t = ontological ? ontologyItems(i, activity) : items(i, p);
            if (ontological) {
                t.add(Boolean.TRUE.equals(i.toFollowNext()) ? "PreditARisque" : noFollow());
            } else if (Boolean.TRUE.equals(i.toFollowNext())) {
                t.add(TO_FOLLOW);
            }
            int[] tx = new int[t.size()];
            for (int k = 0; k < t.size(); k++) {
                tx[k] = items.computeIfAbsent(t.get(k), n -> {
                    names.add(n);
                    return names.size() - 1;
                });
            }
            transactions[r] = tx;
        }
        Set<String> consequents = ontological ? PREDICTIONS : activity ? Set.of(TO_FOLLOW, "premierTMA_echec") : Set.of(TO_FOLLOW);
        int maxAntecedent = p.path("antecedentMax").asInt(2);
        FPTree tree = FPTree.of(p.path("supportMin").asDouble(0.05), transactions);
        List<AssociationRule> kept = new ArrayList<>();
        for (AssociationRule rule : ARM.apply(p.path("confianceMin").asDouble(0.6), tree).toList()) {
            if (rule.consequent.length != 1 || rule.antecedent.length > maxAntecedent
                    || !consequents.contains(names.get(rule.consequent[0]))) {
                continue;
            }
            boolean antecedentsOk = Arrays.stream(rule.antecedent).mapToObj(names::get).allMatch(n -> ontological
                    ? !PREDICTIONS.contains(n) : activity
                    ? n.startsWith("clics_") || n.startsWith("etudes_") || n.startsWith("age_")
                    : n.startsWith("remises_") || n.startsWith("echecs_") || n.startsWith("moyenne_")
                    || n.startsWith("premierTMA_"));
            if (antecedentsOk) {
                kept.add(rule);
            }
        }
        kept.sort(Comparator.comparingDouble((AssociationRule r) -> r.confidence).reversed()
                .thenComparing(Comparator.comparingDouble((AssociationRule r) -> r.support).reversed())
                .thenComparing(r -> Arrays.toString(r.antecedent) + Arrays.toString(r.consequent)));
        int max = p.path("reglesMax").asInt(10);
        List<Candidate> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        if (ontological && G2Lots.current().r()) {
            // D5-23 : à confiance et support égaux, l'antécédent le plus court d'abord, pour garder la règle la plus générale quand deux
            // règles couvrent les mêmes inscriptions.
            kept.sort(Comparator.comparingDouble((AssociationRule r) -> r.confidence).reversed()
                    .thenComparing(Comparator.comparingDouble((AssociationRule r) -> r.support).reversed())
                    .thenComparingInt((AssociationRule r) -> r.antecedent.length)
                    .thenComparing(r -> Arrays.toString(r.antecedent) + Arrays.toString(r.consequent)));
        }
        Set<Map.Entry<String, java.util.BitSet>> coverages = new HashSet<>();
        double validityMin = p.path("seuilValidite").asDouble(0);
        for (AssociationRule rule : kept) {
            if (out.size() >= max) {
                break;
            }
            List<OWLClassExpression> ante = Arrays.stream(rule.antecedent).mapToObj(names::get).sorted()
                    .map(n -> ontological ? ontologyExpression(n) : (OWLClassExpression) DF.getOWLClass(IRI.create(Vocabulary.LEARNED + n)))
                    .toList();
            OWLClassExpression sub = ante.size() == 1 ? ante.get(0) : DF.getOWLObjectIntersectionOf(ante);
            OWLClassExpression sup = ontological ? Vocabulary.cls(names.get(rule.consequent[0])) : consequent(names.get(rule.consequent[0]));
            OWLAxiom ax = DF.getOWLSubClassOfAxiom(sub, sup);
            double covered = rule.support * examples.size() / rule.confidence;
            double quality = G2Lots.current().q() ? Quality.wilson(rule.confidence, covered) : rule.confidence;
            if (ontological && G2Lots.current().r()) {
                // C5-11 : stricte en monde clos, sinon règle à exceptions (descripteur statistique), et jamais sans gain.
                String consequent = names.get(rule.consequent[0]);
                double base = baseRate(examples, consequent);
                long counterexamples = Math.round(covered * (1 - rule.confidence));
                if (base <= 0 || rule.confidence / base < MIN_LIFT || !seen.add(ax.toString())) {
                    continue;
                }
                // D5-23 : une règle qui couvre exactement les mêmes inscriptions qu'une règle déjà retenue de même conséquent est un
                // doublon (ActiviteReguliere et ActiviteReguliere ∧ EtudiantActif : l'un des items implique l'autre).
                if (!coverages.add(Map.entry(consequent, coveredRows(transactions, rule.antecedent)))) {
                    continue;
                }
                String n = id + "-" + ctx.cycle().t() + "-" + (out.size() + 1);
                if (counterexamples == 0 && Quality.wilson(rule.confidence, covered) >= STRICT_WILSON) {
                    out.add(new Candidate(n, id, Family.LOGICAL, Level.TBOX, Set.of(ax), null, Math.round(quality * 10000) / 10000.0,
                            Set.of(), Set.of()));
                } else if (Quality.wilson(rule.confidence, covered) >= validityMin) {
                    // D5-23 : règle à exceptions produite seulement au-dessus du seuil de validité du lot D (C5-13) ; en dessous, elle
                    // serait confirmée sur sa seule stabilité, puis invalidée par construction.
                    EObject described = Vocabulary.column(ctx.repository(), "studentInfo", "final_result");
                    if (described != null) {
                        List<String> antecedent = Arrays.stream(rule.antecedent).mapToObj(names::get).sorted().toList();
                        String quantity = RULE_PREFIX + String.join("&", antecedent) + "=>" + consequent;
                        out.add(new Candidate(n, id, Family.STATISTICAL, Level.METADATA, Set.of(),
                                new Statistic(quantity, "correlation", Math.round(rule.confidence * 1e6) / 1e6,
                                        (int) Math.round(covered), List.of(described)),
                                Math.round(halfStability(examples, (OWLSubClassOfAxiom) ax) * 10000) / 10000.0, Set.of(), Set.of()));
                    }
                }
                continue;
            }
            if (seen.add(ax.toString())) {
                out.add(new Candidate(id + "-" + ctx.cycle().t() + "-" + (out.size() + 1), id, Family.LOGICAL, Level.TBOX,
                        Set.of(ax), null, Math.round(quality * 10000) / 10000.0, Set.of(), Set.of()));
            }
        }
        return out;
    }

    /** Variante de la stratégie : attributs d'activité (s1a) ou d'évaluation (s1b). */
    public static boolean activity(JsonNode p) {
        return p.path("attributs").asText("activite").equals("activite");
    }

    /**
     * Items d'une inscription vue à la fin d'une fenêtre, hors conséquent « à suivre » (aussi utilisés par
     * l'évaluateur d'E3 pour recalculer la précision d'une règle sur les fenêtres futures, Q4).
     */
    public static List<String> items(WindowInscription i, JsonNode p) {
        int low = p.path("clicsFaibleMax").asInt(9);
        int mid = p.path("clicsMoyenMax").asInt(49);
        int windowLow = p.path("clicsFenetreFaibleMax").asInt(49);
        int windowMid = p.path("clicsFenetreMoyenMax").asInt(299);
        List<String> t = new ArrayList<>();
        if (activity(p)) {
            t.add("clics_s1_" + level(i.clicksWeek1(), low, mid));
            t.add("clics_s2_" + level(i.clicksWeek2(), low, mid));
            t.add("clics_s3_" + level(i.clicksWeek3(), low, mid));
            t.add("clics_fenetre_" + level(i.clicksInWindow(), windowLow, windowMid));
            t.add("etudes_" + slug(i.education()));
            t.add("age_" + slug(i.ageBand()));
            t.add("premierTMA_" + (i.firstTmaScore() == null ? "absent" : i.firstTmaScore() < WindowFeatures.FAILED
                    ? "echec" : "reussite"));
        } else {
            t.add("remises_" + Math.min(i.assessmentsToCut(), 3));
            t.add("echecs_" + Math.min(i.failedToCut(), 2));
            t.add("moyenne_" + (Double.isNaN(i.averageScoreToCut()) ? "absente"
                    : i.averageScoreToCut() < WindowFeatures.FAILED ? "faible" : i.averageScoreToCut() < 70 ? "moyenne" : "forte"));
            t.add("premierTMA_" + (i.firstTmaScore() == null ? "absent" : i.firstTmaScore() < WindowFeatures.FAILED
                    ? "echec" : "reussite"));
        }
        return t;
    }

    /** Lot B (O5) : items dans le vocabulaire de O^e, lus comme l'ABox de la fenêtre. */
    public static List<String> ontologyItems(WindowInscription i, boolean activity) {
        List<String> t = new ArrayList<>();
        if (activity) {
            t.add(i.activeInWindow() ? "EtudiantActif" : "EtudiantInactif");
            if (i.activeDaysInWindow() >= REGULAR_ACTIVE_DAYS) {
                t.add("ActiviteReguliere");
            }
        } else {
            if (i.failedInWindow() > 0) {
                t.add("EvaluationEchouee");
            }
            if (i.assessmentsInWindow() > i.failedInWindow()) {
                t.add("EvaluationReussie");
            }
        }
        if (i.previousAttempts() > 0) {
            t.add("Reprise");
        }
        if (i.credits() > 60) {
            t.add("ChargeElevee");
        }
        return t;
    }

    private static OWLClassExpression ontologyExpression(String item) {
        return switch (item) {
            case "ActiviteReguliere" -> DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aActivite"), Vocabulary.cls(item));
            case "EvaluationEchouee", "EvaluationReussie" -> DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aPasse"), Vocabulary.cls(item));
            default -> Vocabulary.cls(item);
        };
    }

    /** Item de O^e d'un conjoint d'antécédent : le concept nommé, ou le remplisseur de l'existentielle. */
    public static String ontologyItem(OWLClassExpression e) {
        return e instanceof org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom some
                ? some.getFiller().asOWLClass().getIRI().getFragment() : e.asOWLClass().getIRI().getFragment();
    }

    /** Concept des inscriptions prédites sans suivi : PreditReussite (ontologie gelée), PreditSansSuivi sous g2.ontologie=v2. */
    public static String noFollow() {
        return "v2".equals(System.getProperty("g2.ontologie")) ? "PreditSansSuivi" : "PreditReussite";
    }

    /** Taux du conséquent parmi les inscriptions étiquetées. */
    private static double baseRate(List<WindowInscription> examples, String consequent) {
        boolean risk = consequent.equals("PreditARisque");
        return examples.isEmpty() ? 0 : (double) examples.stream().filter(i -> Boolean.TRUE.equals(i.toFollowNext()) == risk).count()
                / examples.size();
    }

    /** Confiance de la règle sur les inscriptions de rang pair, puis impair : stabilité comme celle de s3 (C5-11). */
    private static double halfStability(List<WindowInscription> examples, OWLSubClassOfAxiom ax) {
        java.util.function.Predicate<WindowInscription> covers = coverage(ax);
        boolean risk = ax.getSuperClass().asOWLClass().getIRI().getFragment().equals("PreditARisque");
        double[] conf = new double[2];
        for (int half = 0; half < 2; half++) {
            int n = 0;
            int hit = 0;
            for (int r = half; r < examples.size(); r += 2) {
                WindowInscription i = examples.get(r);
                if (covers.test(i)) {
                    n++;
                    hit += Boolean.TRUE.equals(i.toFollowNext()) == risk ? 1 : 0;
                }
            }
            conf[half] = n == 0 ? Double.NaN : (double) hit / n;
        }
        if (Double.isNaN(conf[0]) || Double.isNaN(conf[1])) {
            return 0;
        }
        return Math.max(0, 1 - Math.abs(conf[0] - conf[1]) / Math.max(Math.max(conf[0], conf[1]), 0.01));
    }

    /** Règle à exceptions (C5-11) : l'antécédent de sa grandeur {@code regle:A&B=>C}, évalué sur une inscription. */
    public static java.util.function.Predicate<WindowInscription> coverage(String quantity) {
        String body = quantity.substring(RULE_PREFIX.length(), quantity.indexOf("=>"));
        Set<String> antecedent = Set.of(body.split("&"));
        return i -> {
            Set<String> have = new HashSet<>(ontologyItems(i, true));
            have.addAll(ontologyItems(i, false));
            return have.containsAll(antecedent);
        };
    }

    /** Lignes d'un tableau de transactions qui contiennent tous les items d'un antécédent : clé de couverture (D5-23). */
    static java.util.BitSet coveredRows(int[][] transactions, int[] antecedent) {
        java.util.BitSet rows = new java.util.BitSet(transactions.length);
        for (int r = 0; r < transactions.length; r++) {
            boolean all = true;
            for (int item : antecedent) {
                boolean found = false;
                for (int x : transactions[r]) {
                    if (x == item) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    all = false;
                    break;
                }
            }
            if (all) {
                rows.set(r);
            }
        }
        return rows;
    }

    /**
     * Inscriptions étiquetées couvertes par une règle, et parmi elles celles dont elle prédit juste la conclusion (à suivre ou non) :
     * {couvertes, justes}. Commun à la validité différée (C5-13) et à Q6r, pour les règles de O^act et les règles à exceptions (D5-23).
     */
    public static int[] hits(Iterable<WindowInscription> labelled, java.util.function.Predicate<WindowInscription> covers, boolean risk) {
        int n = 0;
        int ok = 0;
        for (WindowInscription i : labelled) {
            if (i.toFollowNext() != null && covers.test(i)) {
                n++;
                ok += i.toFollowNext() == risk ? 1 : 0;
            }
        }
        return new int[] {n, ok};
    }

    /** Conséquent d'une règle à exceptions. */
    public static String ruleConsequent(String quantity) {
        return quantity.substring(quantity.indexOf("=>") + 2);
    }

    /**
     * Conclusion d'une règle à exceptions : vrai si elle conclut « à risque » (PreditARisque), faux si « sans suivi ». Commune au
     * lot D, à Q6r et à l'évaluateur de Q4 et du lot V (D5-24).
     */
    public static boolean ruleRisk(String quantity) {
        return ruleConsequent(quantity).equals("PreditARisque");
    }

    /** L'axiome est-il une règle du lot B (conséquent PreditARisque ou PreditReussite) ? */
    public static boolean ontologyRule(org.semanticweb.owlapi.model.OWLSubClassOfAxiom ax) {
        return ax.getSuperClass().isOWLClass() && PREDICTIONS.contains(ax.getSuperClass().asOWLClass().getIRI().getFragment());
    }

    /** Règle du lot B évaluée sur une inscription : tous les items de l'antécédent, attributs d'activité et d'évaluation confondus. */
    public static java.util.function.Predicate<WindowInscription> coverage(org.semanticweb.owlapi.model.OWLSubClassOfAxiom ax) {
        Set<String> antecedent = new HashSet<>();
        ax.getSubClass().asConjunctSet().forEach(e -> antecedent.add(ontologyItem(e)));
        return i -> {
            Set<String> have = new HashSet<>(ontologyItems(i, true));
            have.addAll(ontologyItems(i, false));
            return have.containsAll(antecedent);
        };
    }

    /** Nom de l'item conséquent « à suivre à la fenêtre suivante ». */
    public static String toFollowItem() {
        return TO_FOLLOW;
    }

    private static OWLClassExpression consequent(String item) {
        return item.equals("premierTMA_echec")
                ? DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aPasse"), Vocabulary.cls("EvaluationEchouee"))
                : DF.getOWLClass(IRI.create(Vocabulary.LEARNED + item));
    }

    private static String level(int clicks, int low, int mid) {
        return clicks <= low ? "faible" : clicks <= mid ? "moyen" : "fort";
    }

    static String slug(String s) {
        return s == null ? "inconnu" : java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
    }
}
