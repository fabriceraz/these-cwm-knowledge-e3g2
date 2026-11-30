package mg.univfianar.these.cwmk.strategies;

import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * s3 — SemanticDataMining ; profilage des données du cycle t (tableau 5.7) : sélectivités des prédicats de la famille
 * W2 de la charge, séparés et conjoints, corrélation entre colonnes corrélées, distribution des scores. C : —.
 * I = (statistique, metadata, validité). La validité est la stabilité de l'estimation entre deux moitiés tirées au
 * hasard (graine journalisée) : q = max(0, 1 − |e1 − e2| / max(|e1|, |e2|, 0,01)).
 */
public final class S3Profiling implements Strategy {

    @Override
    public String id() {
        return "s3";
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        List<Inscription> rows = ctx.data().of(ctx.presentation());
        boolean[] half = new boolean[rows.size()];
        Random rnd = new Random(ctx.seed());
        for (int i = 0; i < half.length; i++) {
            half[i] = rnd.nextBoolean();
        }
        int threshold = ctx.params().path("clicsSemaines1a3Seuil").asInt(30);
        int failed = ctx.params().path("echecSeuil").asInt(40);
        Predicate<Inscription> lowClicks = i -> i.clicksWeek1() + i.clicksWeek2() + i.clicksWeek3() < threshold;
        Predicate<Inscription> firstFailed = i -> i.firstTmaScore() != null && i.firstTmaScore() < failed;
        Predicate<Inscription> scotland = i -> "Scotland".equals(i.region());
        Predicate<Inscription> poor = i -> "0-10%".equals(i.imdBand());
        Predicate<Inscription> lowEducation = i -> "Lower Than A Level".equals(i.education());
        EObject clicks = Vocabulary.column(ctx.repository(), "studentVle", "sum_click");
        EObject score = Vocabulary.column(ctx.repository(), "studentAssessment", "score");
        EObject region = Vocabulary.column(ctx.repository(), "studentInfo", "region");
        EObject imd = Vocabulary.column(ctx.repository(), "studentInfo", "imd_band");
        EObject education = Vocabulary.column(ctx.repository(), "studentInfo", "highest_education");

        List<Candidate> out = new ArrayList<>();
        selectivity(ctx, out, rows, half, "selectivite:W2-01:clics_s1_3<" + threshold, lowClicks, clicks);
        selectivity(ctx, out, rows, half, "selectivite:W2-01:premierTMA<" + failed, firstFailed, score);
        selectivity(ctx, out, rows, half, "selectivite:W2-01:conjointe", lowClicks.and(firstFailed), clicks, score);
        correlation(ctx, out, rows, half, "correlation:W2-01:clics_s1_3,premierTMA", lowClicks, firstFailed, clicks, score);
        selectivity(ctx, out, rows, half, "selectivite:W2-02:region=Scotland", scotland, region);
        selectivity(ctx, out, rows, half, "selectivite:W2-02:imd=0-10%", poor, imd);
        selectivity(ctx, out, rows, half, "selectivite:W2-02:etudes=LowerThanALevel", lowEducation, education);
        selectivity(ctx, out, rows, half, "selectivite:W2-02:conjointe", scotland.and(poor).and(lowEducation), region, imd, education);
        median(ctx, out, rows, half, "mediane:moyenne_scores_mi_presentation",
                i -> Double.isNaN(i.averageScoreMid()) ? Double.NaN : i.averageScoreMid(), score);
        return out;
    }

    private void selectivity(Context ctx, List<Candidate> out, List<Inscription> rows, boolean[] half, String quantity,
                             Predicate<Inscription> p, EObject... describes) {
        double all = fraction(rows, half, p, null);
        double a = fraction(rows, half, p, true);
        double b = fraction(rows, half, p, false);
        add(ctx, out, quantity, "selectivity", all, rows.size(), stability(a, b), describes);
    }

    private void correlation(Context ctx, List<Candidate> out, List<Inscription> rows, boolean[] half, String quantity,
                             Predicate<Inscription> x, Predicate<Inscription> y, EObject... describes) {
        double all = phi(rows, half, x, y, null);
        add(ctx, out, quantity, "correlation", all, rows.size(),
                stability(phi(rows, half, x, y, true), phi(rows, half, x, y, false)), describes);
    }

    private void median(Context ctx, List<Candidate> out, List<Inscription> rows, boolean[] half, String quantity,
                        ToDoubleFunction<Inscription> f, EObject... describes) {
        add(ctx, out, quantity, "distribution", median(rows, half, f, null), rows.size(),
                stability(median(rows, half, f, true), median(rows, half, f, false)), describes);
    }

    private void add(Context ctx, List<Candidate> out, String quantity, String kind, double estimate, int n, double q,
                     EObject... describes) {
        List<EObject> d = Arrays.stream(describes).filter(Objects::nonNull).toList();
        if (d.isEmpty() || Double.isNaN(estimate)) {
            return;
        }
        out.add(new Candidate("s3-" + ctx.cycle() + "-" + (out.size() + 1), id(), Family.STATISTICAL, Level.METADATA, Set.of(),
                new Statistic(quantity, kind, Math.round(estimate * 1e6) / 1e6, n, d), Math.round(q * 10000) / 10000.0,
                Set.of(), Set.of()));
    }

    static double stability(double a, double b) {
        if (Double.isNaN(a) || Double.isNaN(b)) {
            return 0;
        }
        return Math.max(0, 1 - Math.abs(a - b) / Math.max(Math.max(Math.abs(a), Math.abs(b)), 0.01));
    }

    private static double fraction(List<Inscription> rows, boolean[] half, Predicate<Inscription> p, Boolean side) {
        int n = 0;
        int k = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (side == null || half[i] == side) {
                n++;
                if (p.test(rows.get(i))) {
                    k++;
                }
            }
        }
        return n == 0 ? Double.NaN : (double) k / n;
    }

    /** Coefficient φ (corrélation de deux indicatrices). */
    private static double phi(List<Inscription> rows, boolean[] half, Predicate<Inscription> x, Predicate<Inscription> y,
                              Boolean side) {
        double n11 = 0, n10 = 0, n01 = 0, n00 = 0;
        for (int i = 0; i < rows.size(); i++) {
            if (side != null && half[i] != side) {
                continue;
            }
            boolean a = x.test(rows.get(i));
            boolean b = y.test(rows.get(i));
            if (a && b) {
                n11++;
            } else if (a) {
                n10++;
            } else if (b) {
                n01++;
            } else {
                n00++;
            }
        }
        double den = Math.sqrt((n11 + n10) * (n01 + n00) * (n11 + n01) * (n10 + n00));
        return den == 0 ? Double.NaN : (n11 * n00 - n10 * n01) / den;
    }

    private static double median(List<Inscription> rows, boolean[] half, ToDoubleFunction<Inscription> f, Boolean side) {
        List<Double> v = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            if (side == null || half[i] == side) {
                double x = f.applyAsDouble(rows.get(i));
                if (!Double.isNaN(x)) {
                    v.add(x);
                }
            }
        }
        if (v.isEmpty()) {
            return Double.NaN;
        }
        v.sort(null);
        int m = v.size() / 2;
        return v.size() % 2 == 1 ? v.get(m) : (v.get(m - 1) + v.get(m)) / 2;
    }
}
