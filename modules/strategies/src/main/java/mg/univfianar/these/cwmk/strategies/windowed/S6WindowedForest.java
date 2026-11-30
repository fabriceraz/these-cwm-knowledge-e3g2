package mg.univfianar.these.cwmk.strategies.windowed;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Explanation;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.G2Lots;
import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import smile.base.cart.CART;
import smile.base.cart.DecisionNode;
import smile.base.cart.InternalNode;
import smile.base.cart.Node;
import smile.base.cart.SplitRule;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.IntVector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.LongStream;

/**
 * s6a, s6b — variantes de s6 d'E2 (forêt aléatoire de Smile, graines fixées) sur les cycles par fenêtres. Apprentissage
 * sur les exemples étiquetés du cycle (cible : vérité à court terme de la fenêtre suivante) ; prédiction, pour les
 * inscriptions encore inscrites à la fin de la fenêtre du cycle, de la fenêtre suivante ; aucune prédiction à la
 * dernière fenêtre d'une présentation. Les prédictions vont dans le concept réservé PreditARisque (séparation des
 * prédictions, section 5.3.2) ; q = 1 − score de Brier sur une part réservée. Variables selon {@code variables} :
 * « activite » (s6a : clics des semaines 1 à 3, à la coupure, dans la fenêtre, jours actifs) ou « evaluation » (s6b :
 * évaluations remises et échouées, moyenne, premier TMA), plus, dans les deux cas, tentatives, crédits, handicap et
 * rang de la fenêtre.
 */
public final class S6WindowedForest implements WindowedStrategy {

    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private final String id;
    private long rows;
    private double brier = Double.NaN;
    private int predictedPositive;
    private RandomForest forest;
    private DataFrame predictFrame;
    private final List<Integer> positives = new ArrayList<>();
    private final List<String> positiveIris = new ArrayList<>();
    private smile.classification.PlattScaling platts;
    private smile.classification.IsotonicRegressionScaling isotonic;

    public S6WindowedForest(String id) {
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

    public double brier() {
        return brier;
    }

    public int predictedPositive() {
        return predictedPositive;
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        brier = Double.NaN;
        predictedPositive = 0;
        rows = 0;
        if (ctx.cycle().lastWindow()) {
            return List.of();
        }
        JsonNode p = ctx.params();
        boolean activity = p.path("variables").asText("activite").equals("activite");
        boolean calibrated = G2Lots.current().q();
        // Lot B (C5-7) : règles confirmées de O^act, variables binaires, dans un ordre fixe ; s6 ne lit pas sa propre famille.
        List<String> ruleIds = new ArrayList<>(new java.util.TreeSet<>(ctx.activeRules().keySet()));
        List<java.util.function.Predicate<WindowInscription>> rules = ruleIds.stream().map(ctx.activeRules()::get).toList();
        List<WindowInscription> train = ctx.labelled();
        List<WindowInscription> next = ctx.current();
        rows = train.size() + next.size();
        if (train.isEmpty() || next.isEmpty()) {
            return List.of();
        }
        Random rnd = new Random(ctx.seed());
        double holdout = p.path("partReservee").asDouble(0.2);
        List<WindowInscription> fit = new ArrayList<>();
        List<WindowInscription> calibration = new ArrayList<>();
        for (WindowInscription i : train) {
            (rnd.nextDouble() < holdout ? calibration : fit).add(i);
        }
        int trees = p.path("arbres").asInt(100);
        forest = RandomForest.fit(Formula.lhs("y"), frame(fit, activity, ruleIds, rules), trees, p.path("mtry").asInt(4),
                SplitRule.GINI, p.path("profondeurMax").asInt(20), p.path("noeudsMax").asInt(500),
                p.path("tailleNoeud").asInt(5), 1.0, null, LongStream.range(ctx.seed(), ctx.seed() + trees));
        // Lot Q (C5-2) : calibration sur la moitié du jeu réservé, précision mesurée sur l'autre moitié.
        double[] calibrationSplit = calibrated ? calibrate(calibration, activity, ruleIds, rules, p) : null;
        double sum = 0;
        DataFrame cal = frame(calibration, activity, ruleIds, rules);
        for (int i = 0; i < cal.size(); i++) {
            double[] post = new double[2];
            forest.predict(cal.get(i), post);
            int y = cal.getInt(i, "y");
            sum += (post[1] - y) * (post[1] - y);
        }
        brier = calibration.isEmpty() ? Double.NaN : sum / calibration.size();
        double threshold = p.path("seuil").asDouble(0.5);
        OWLClass target = Vocabulary.cls("PreditARisque");
        DataFrame predict = frame(next, activity, ruleIds, rules);
        predictFrame = predict;
        Set<OWLAxiom> assertions = new HashSet<>();
        for (int i = 0; i < predict.size(); i++) {
            double[] post = new double[2];
            forest.predict(predict.get(i), post);
            if ((calibrated ? calibratedProbability(post[1]) : post[1]) >= threshold) {
                WindowInscription in = next.get(i);
                assertions.add(DF.getOWLClassAssertionAxiom(target, Vocabulary.inscription(in.module(), in.presentation(),
                        in.student())));
                positives.add(i);
                positiveIris.add(Vocabulary.inscription(in.module(), in.presentation(), in.student()).toStringID());
                predictedPositive++;
            }
        }
        if (assertions.isEmpty() || Double.isNaN(brier)) {
            return List.of();
        }
        double quality = calibrated ? Quality.wilson(calibrationSplit[0], calibrationSplit[1]) : Math.max(0, 1 - brier);
        double q = Math.round(quality * 10000) / 10000.0;
        if (G2Lots.current().m()) {
            // C5-14 : un candidat par module et par fenêtre, dans l'ordre des modules.
            java.util.Map<String, Set<OWLAxiom>> byModule = new java.util.TreeMap<>();
            for (int i : positives) {
                WindowInscription in = next.get(i);
                byModule.computeIfAbsent(in.module(), x -> new HashSet<>()).add(DF.getOWLClassAssertionAxiom(target,
                        Vocabulary.inscription(in.module(), in.presentation(), in.student())));
            }
            List<Candidate> out = new ArrayList<>();
            byModule.forEach((module, part) -> out.add(new Candidate(id + "-" + ctx.cycle().t() + "-" + module, id, Family.LOGICAL,
                    Level.ABOX, part, null, q, Set.copyOf(ruleIds), Set.of())));
            return out;
        }
        return List.of(new Candidate(id + "-" + ctx.cycle().t() + "-1", id, Family.LOGICAL, Level.ABOX, assertions, null,
                q, Set.copyOf(ruleIds), Set.of()));
    }

    /** Ajuste la calibration ; rend {précision à seuil, prédictions positives} sur la seconde moitié du jeu réservé. */
    private double[] calibrate(List<WindowInscription> reserved, boolean activity, List<String> ruleIds,
                               List<java.util.function.Predicate<WindowInscription>> rules, JsonNode p) {
        int half = reserved.size() / 2;
        DataFrame first = frame(reserved.subList(0, half), activity, ruleIds, rules);
        DataFrame second = frame(reserved.subList(half, reserved.size()), activity, ruleIds, rules);
        double[] scores = new double[first.size()];
        int[] y = new int[first.size()];
        for (int i = 0; i < first.size(); i++) {
            double[] post = new double[2];
            forest.predict(first.get(i), post);
            scores[i] = post[1];
            y[i] = first.getInt(i, "y");
        }
        boolean platt = p.path("calibration").asText("platt").equals("platt");
        platts = platt ? smile.classification.PlattScaling.fit(scores, y) : null;
        isotonic = platt ? null : smile.classification.IsotonicRegressionScaling.fit(scores, y);
        double threshold = p.path("seuil").asDouble(0.5);
        int predicted = 0;
        int hits = 0;
        for (int i = 0; i < second.size(); i++) {
            double[] post = new double[2];
            forest.predict(second.get(i), post);
            if (calibratedProbability(post[1]) >= threshold) {
                predicted++;
                hits += second.getInt(i, "y");
            }
        }
        return new double[] {predicted == 0 ? 0 : (double) hits / predicted, predicted};
    }

    private double calibratedProbability(double score) {
        return platts != null ? platts.scale(score) : isotonic.predict(score);
    }

    /**
     * Explication du modèle du dernier {@link #run} (E4.8) : importance des variables et attributions TreeSHAP de chaque
     * prédiction positive, classe positive. Calculée après coup, sans tirage : sans effet sur les candidats. La valeur de
     * base est calculée sur les arbres (effectifs des feuilles), indépendamment des attributions.
     *
     * @param k nombre de variables enregistrées par prédiction
     */
    public Explanation explain(int cycle, int k) {
        double[] rawImportance = forest.importance();
        List<String> names = java.util.Arrays.stream(predictFrame.names()).filter(n -> !n.equals("y")).toList();
        int p = names.size();
        List<Explanation.Attribution> out = new ArrayList<>();
        for (int n = 0; n < positives.size(); n++) {
            int row = positives.get(n);
            double[] post = new double[2];
            forest.predict(predictFrame.get(row), post);
            double[] phi = forest.shap(predictFrame.get(row));
            double[] contributions = new double[p];
            for (int j = 0; j < p; j++) {
                contributions[j] = phi[2 * j + 1];
            }
            List<Integer> ranks = new ArrayList<>();
            for (int j = 0; j < p; j++) {
                ranks.add(j);
            }
            ranks.sort(Comparator.comparingDouble((Integer j) -> -Math.abs(contributions[j])).thenComparingInt(j -> j));
            int top = Math.min(k, p);
            int[] features = new int[top];
            double[] values = new double[top];
            double[] contrib = new double[top];
            double other = 0;
            for (int i = 0; i < p; i++) {
                int j = ranks.get(i);
                if (i < top) {
                    features[i] = j;
                    values[i] = predictFrame.getDouble(row, names.get(j));
                    contrib[i] = contributions[j];
                } else {
                    other += contributions[j];
                }
            }
            out.add(new Explanation.Attribution(positiveIris.get(n), post[1], features, values, contrib, other));
        }
        double base = 0;
        for (CART tree : forest.trees()) {
            base += leafMean(tree.root())[0];
        }
        return new Explanation(cycle, names, rawImportance, base / forest.trees().length, out);
    }

    /** {sortie moyenne pour la classe positive, effectif} du sous-arbre, pondérée par les effectifs des feuilles. */
    private static double[] leafMean(Node node) {
        if (node instanceof InternalNode in) {
            double[] t = leafMean(in.trueChild());
            double[] f = leafMean(in.falseChild());
            return new double[] {(t[0] * t[1] + f[0] * f[1]) / (t[1] + f[1]), t[1] + f[1]};
        }
        DecisionNode leaf = (DecisionNode) node;
        double[] post = new double[2];
        leaf.posteriori(post);
        return new double[] {post[1], leaf.size()};
    }

    static DataFrame frame(List<WindowInscription> rows, boolean activity) {
        return frame(rows, activity, List.of(), List.of());
    }

    static DataFrame frame(List<WindowInscription> rows, boolean activity, List<String> ruleIds,
                           List<java.util.function.Predicate<WindowInscription>> rules) {
        double[][] x = new double[rows.size()][];
        int[] y = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            WindowInscription in = rows.get(i);
            double[] common = {in.previousAttempts(), in.credits(), in.disability() ? 1 : 0, in.window()};
            double[] own = activity
                    ? new double[] {in.clicksWeek1(), in.clicksWeek2(), in.clicksWeek3(), in.clicksToCut(),
                            in.activeDaysToCut(), in.clicksInWindow(), in.activeDaysInWindow()}
                    : new double[] {in.assessmentsToCut(), in.failedToCut(),
                            Double.isNaN(in.averageScoreToCut()) ? -1 : in.averageScoreToCut(),
                            in.firstTmaScore() == null ? -1 : in.firstTmaScore(), in.assessmentsInWindow(), in.failedInWindow()};
            x[i] = new double[own.length + common.length + rules.size()];
            System.arraycopy(own, 0, x[i], 0, own.length);
            System.arraycopy(common, 0, x[i], own.length, common.length);
            for (int r = 0; r < rules.size(); r++) {
                x[i][own.length + common.length + r] = rules.get(r).test(in) ? 1 : 0;
            }
            y[i] = Boolean.TRUE.equals(in.toFollowNext()) ? 1 : 0;
        }
        String[] names = activity
                ? new String[] {"clicsS1", "clicsS2", "clicsS3", "clicsCoupure", "joursActifsCoupure", "clicsFenetre",
                        "joursActifsFenetre", "tentatives", "credits", "handicap", "fenetre"}
                : new String[] {"remisesCoupure", "echecsCoupure", "scoreMoyenCoupure", "premierTMA", "remisesFenetre",
                        "echecsFenetre", "tentatives", "credits", "handicap", "fenetre"};
        List<String> columns = new ArrayList<>(List.of(names));
        ruleIds.forEach(r -> columns.add("regle_" + r.replace('-', '_')));
        return DataFrame.of(x, columns.toArray(String[]::new)).merge(IntVector.of("y", y));
    }
}
