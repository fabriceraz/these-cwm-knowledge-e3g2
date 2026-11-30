package mg.univfianar.these.cwmk.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDisjointClassesAxiom;
import smile.base.cart.SplitRule;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.IntVector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.LongStream;

/**
 * s6 — LearningAndReasoningSystem ; forêt aléatoire de prédiction du risque (Smile, graines fixées), sorties filtrées
 * par les disjonctions de O^e (tableau 5.7). C : disjonctions de O^e. I = (logique : assertions PreditARisque ; abox ;
 * calibrage, q = 1 − score de Brier sur une part réservée de l'apprentissage).
 *
 * <p>Apprentissage sur les inscriptions des cycles ≤ t, caractéristiques à mi-présentation, cible Fail ou Withdrawn ;
 * prédiction, à mi-présentation, des inscriptions du cycle t + 1. Les prédictions vont dans le concept réservé
 * PreditARisque, jamais dans EtudiantASuivre (section 5.3.2, séparation des prédictions) ; un individu asserté dans
 * un concept disjoint de PreditARisque selon O^e serait écarté.
 */
public final class S6RiskForest implements Strategy {

    private int filtered;
    private int predictedPositive;
    private double brier = Double.NaN;

    @Override
    public String id() {
        return "s6";
    }

    public int filtered() {
        return filtered;
    }

    public int predictedPositive() {
        return predictedPositive;
    }

    public double brier() {
        return brier;
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        filtered = 0;
        predictedPositive = 0;
        brier = Double.NaN;
        if (ctx.next() == null) {
            return List.of();
        }
        JsonNode p = ctx.params();
        List<Inscription> train = new ArrayList<>();
        for (String pres : ctx.presentations()) {
            train.addAll(ctx.data().of(pres));
        }
        Random rnd = new Random(ctx.seed());
        double holdout = p.path("partReservee").asDouble(0.2);
        List<Inscription> fit = new ArrayList<>();
        List<Inscription> calibration = new ArrayList<>();
        for (Inscription i : train) {
            (rnd.nextDouble() < holdout ? calibration : fit).add(i);
        }
        int trees = p.path("arbres").asInt(100);
        int mtry = p.path("mtry").asInt(4);
        RandomForest forest = RandomForest.fit(Formula.lhs("y"), frame(fit), trees, mtry, SplitRule.GINI,
                p.path("profondeurMax").asInt(20), p.path("noeudsMax").asInt(500), p.path("tailleNoeud").asInt(5), 1.0,
                null, LongStream.range(ctx.seed(), ctx.seed() + trees));
        double sum = 0;
        DataFrame cal = frame(calibration);
        for (int i = 0; i < cal.size(); i++) {
            double[] post = new double[2];
            forest.predict(cal.get(i), post);
            int y = cal.getInt(i, "y");
            sum += (post[1] - y) * (post[1] - y);
        }
        brier = calibration.isEmpty() ? Double.NaN : sum / calibration.size();
        double threshold = p.path("seuil").asDouble(0.5);

        // Classe cible des prédictions : PreditARisque (section 5.3.2) ; le paramètre « classeCible », absent de
        // config/strategies.json, n'est fourni que par l'ablation C2e d'E2.5 (prédictions assertées dans EtudiantASuivre).
        OWLClass target = Vocabulary.cls(p.path("classeCible").asText("PreditARisque"));
        Set<OWLClassExpression> disjoint = new HashSet<>();
        for (OWLAxiom ax : ctx.expert()) {
            if (ax instanceof OWLDisjointClassesAxiom d && d.getClassExpressions().contains(target)) {
                d.getClassExpressions().stream().filter(x -> !x.equals(target)).forEach(disjoint::add);
            }
        }
        List<Inscription> next = ctx.data().of(ctx.next());
        DataFrame predict = frame(next);
        Set<OWLAxiom> assertions = new HashSet<>();
        for (int i = 0; i < predict.size(); i++) {
            double[] post = new double[2];
            forest.predict(predict.get(i), post);
            if (post[1] >= threshold) {
                Inscription in = next.get(i);
                // Filtre par les disjonctions de O^e : concepts connus de l'inscription à mi-présentation. Diplome et
                // EnAbandon ne sont connus qu'au résultat final ; aucun concept n'est donc connu à ce moment (compté).
                Set<OWLClassExpression> known = Set.of();
                if (known.stream().anyMatch(disjoint::contains)) {
                    filtered++;
                    continue;
                }
                assertions.add(Vocabulary.DF.getOWLClassAssertionAxiom(target,
                        Vocabulary.inscription(in.module(), in.presentation(), in.student())));
                predictedPositive++;
            }
        }
        if (assertions.isEmpty() || Double.isNaN(brier)) {
            return List.of();
        }
        return List.of(new Candidate("s6-" + ctx.cycle() + "-1", id(), Family.LOGICAL, Level.ABOX, assertions, null,
                Math.round(Math.max(0, 1 - brier) * 10000) / 10000.0, Set.of(), Set.of()));
    }

    static DataFrame frame(List<Inscription> rows) {
        double[][] x = new double[rows.size()][];
        int[] y = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            Inscription in = rows.get(i);
            x[i] = new double[] {in.clicksWeek1(), in.clicksWeek2(), in.clicksWeek3(), in.clicksMid(), in.activeDaysMid(),
                    in.assessmentsMid(), in.failedMid(), Double.isNaN(in.averageScoreMid()) ? -1 : in.averageScoreMid(),
                    in.firstTmaScore() == null ? -1 : in.firstTmaScore(), in.previousAttempts(), in.credits(),
                    in.disability() ? 1 : 0, in.unregisteredBeforeMid() ? 1 : 0};
            y[i] = in.atRisk() ? 1 : 0;
        }
        return DataFrame.of(x, "clicsS1", "clicsS2", "clicsS3", "clicsMi", "joursActifsMi", "evaluationsMi", "echecsMi",
                "scoreMoyenMi", "premierTMA", "tentatives", "credits", "handicap", "desinscritMi").merge(IntVector.of("y", y));
    }
}
