package mg.univfianar.these.cwmk.strategies.windowed;

import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.G2Lots;
import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;

import java.util.List;
import java.util.Set;

/**
 * s4a, s4b — variantes de s4 d'E2 (repli de DL-Learner par raffinement restreint, D2-3) à gabarit fixé :
 * {@code EtudiantEnDifficulte ≡ EtudiantActif ⊓ ≥n aPasse.EvaluationEchouee}, n = 2 (s4a) ou 3 (s4b), paramètre
 * {@code n}. Exemples : les exemples étiquetés du cycle, positifs = vérité à court terme de la fenêtre suivante ; une
 * inscription est couverte si elle a eu une activité et au moins n évaluations échouées à la coupure. Le candidat est
 * produit si la couverture atteint {@code couvertureMin} ; q = précision.
 */
public final class S4WindowedRefinement implements WindowedStrategy {

    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private final String id;
    private long rows;
    private double[] measures = new double[3];

    public S4WindowedRefinement(String id) {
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

    /** Précision, rappel, couverture de la dernière exécution. */
    public double[] measures() {
        return measures.clone();
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        int n = ctx.params().path("n").asInt(2);
        int minCover = ctx.params().path("couvertureMin").asInt(50);
        List<WindowInscription> examples = ctx.labelled();
        rows = examples.size();
        long positives = examples.stream().filter(i -> i.toFollowNext()).count();
        long cover = examples.stream().filter(i -> i.activeDaysToCut() > 0 && i.failedToCut() >= n).count();
        long hits = examples.stream().filter(i -> i.activeDaysToCut() > 0 && i.failedToCut() >= n && i.toFollowNext()).count();
        double precision = cover == 0 ? 0 : (double) hits / cover;
        measures = new double[] {precision, positives == 0 ? 0 : (double) hits / positives, cover};
        if (cover < minCover) {
            return List.of();
        }
        OWLClassExpression definition = DF.getOWLObjectIntersectionOf(Vocabulary.cls("EtudiantActif"),
                DF.getOWLObjectMinCardinality(n, Vocabulary.objectProperty("aPasse"), Vocabulary.cls("EvaluationEchouee")));
        OWLAxiom ax = DF.getOWLEquivalentClassesAxiom(Vocabulary.cls("EtudiantEnDifficulte"), definition);
        return List.of(new Candidate(id + "-" + ctx.cycle().t() + "-1", id, Family.LOGICAL, Level.TBOX, Set.of(ax), null,
                Math.round((G2Lots.current().q() ? Quality.wilson(precision, cover) : precision) * 10000) / 10000.0, Set.of(), Set.of()));
    }
}
