package mg.univfianar.these.cwmk.strategies;

import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * s4 — LearningEnhancedOntology ; apprentissage d'une expression de classe à partir d'exemples (tableau 5.7), par un
 * apprenant par raffinement <em>restreint</em> au gabarit {@code EtudiantActif ⊓ ≥n aPasse.EvaluationEchouee} (repli
 * de DL-Learner, D2-3). C : O^e uniquement (signature et gabarit). I = (logique, tbox, précision).
 *
 * <p>Exemples : inscriptions du cycle t, évaluées à mi-présentation ; positifs : résultat final Fail ou Withdrawn.
 * Le raffinement parcourt n = 1 … nMax ; l'expression retenue est celle de précision maximale (plus petit n en cas
 * d'égalité) parmi celles qui couvrent au moins {@code couvertureMin} exemples ; elle définit le concept nouveau
 * EtudiantEnDifficulte (section 5.6.2), qui n'est déclaré nulle part d'avance.
 */
public final class S4RestrictedRefinement implements Strategy {

    /** Mesures de chaque raffinement au dernier appel (précision, rappel, couverture), pour E2.3. */
    private final Map<Integer, double[]> measures = new LinkedHashMap<>();

    @Override
    public String id() {
        return "s4";
    }

    public Map<Integer, double[]> measures() {
        return Map.copyOf(measures);
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        measures.clear();
        int nMax = ctx.params().path("nMax").asInt(3);
        int minCover = ctx.params().path("couvertureMin").asInt(50);
        int failed = ctx.params().path("echecSeuil").asInt(40);
        List<Inscription> rows = ctx.data().of(ctx.presentation());
        long positives = rows.stream().filter(Inscription::atRisk).count();
        int best = -1;
        double bestPrecision = -1;
        for (int n = 1; n <= nMax; n++) {
            int nn = n;
            long cover = rows.stream().filter(i -> i.activeMid() && i.failedMid() >= nn).count();
            long hits = rows.stream().filter(i -> i.activeMid() && i.failedMid() >= nn && i.atRisk()).count();
            double precision = cover == 0 ? 0 : (double) hits / cover;
            measures.put(n, new double[] {precision, positives == 0 ? 0 : (double) hits / positives, cover});
            if (cover >= minCover && precision > bestPrecision) {
                best = n;
                bestPrecision = precision;
            }
        }
        if (best < 0 || failed != 40) {
            // Le gabarit suppose le seuil d'échec d'OULAD (40) : EvaluationEchouee est défini ainsi (spec/oulad-mapping.md).
            return List.of();
        }
        OWLClassExpression definition = Vocabulary.DF.getOWLObjectIntersectionOf(Vocabulary.cls("EtudiantActif"),
                Vocabulary.DF.getOWLObjectMinCardinality(best, Vocabulary.objectProperty("aPasse"),
                        Vocabulary.cls("EvaluationEchouee")));
        OWLAxiom ax = Vocabulary.DF.getOWLEquivalentClassesAxiom(Vocabulary.cls("EtudiantEnDifficulte"), definition);
        List<Candidate> out = new ArrayList<>();
        out.add(new Candidate("s4-" + ctx.cycle() + "-1", id(), Family.LOGICAL, Level.TBOX, Set.of(ax), null,
                Math.round(bestPrecision * 10000) / 10000.0, Set.of(), Set.of()));
        return out;
    }
}
