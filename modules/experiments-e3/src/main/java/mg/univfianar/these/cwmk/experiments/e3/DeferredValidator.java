package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.evaluation.ValidityEvaluator;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validation différée du lot V (C6-7) : C_val(s, t − D), calculée au cycle t sur les classes retenues à l'exécution de t − D.
 * Elle réutilise la règle de validité de {@link ValidityEvaluator}, mais ne l'appelle que sur les fenêtres t − D + 1 et t − D + 2,
 * étiquetées au cycle t puisque D = 3 (règles 11 et 16, D5-6) : aucune fenêtre postérieure à t n'est lue.
 */
final class DeferredValidator {

    private static final int HORIZON = 2;

    private final ValidityEvaluator evaluator;
    private final WindowFeatures data;
    private final int delay;
    private int lastEvaluated;

    DeferredValidator(ValidityEvaluator evaluator, WindowFeatures data, int delay) {
        if (delay <= HORIZON) {
            throw new IllegalArgumentException("D > 2 requis : la fenêtre t − D + 2 doit être étiquetée au cycle t");
        }
        this.evaluator = evaluator;
        this.data = data;
        this.delay = delay;
    }

    /**
     * @param retained classes retenues de chaque stratégie exécutée à t − D
     * @return {e, v, C_val} par stratégie dont au moins une classe est évaluable
     */
    Map<String, double[]> evaluate(int t, Map<String, Set<String>> retained, Map<String, KnowledgeObject> objects) throws Exception {
        int u = t - delay;
        if (u <= lastEvaluated) {
            throw new IllegalStateException("cycle déjà évalué : " + u);
        }
        lastEvaluated = u;
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> e : retained.entrySet()) {
            int evaluated = 0;
            int valid = 0;
            for (String id : e.getValue()) {
                KnowledgeObject k = objects.get(id);
                if (k == null || ValidityEvaluator.kind(k) == ValidityEvaluator.Kind.CORRESPONDENCE) {
                    continue;
                }
                if (k.level() == Level.ABOX) {
                    int[] h = assertions(k, u);
                    evaluated += h[0];
                    valid += h[1];
                    continue;
                }
                Boolean b = evaluator.valid(k, u, HORIZON);
                if (b != null) {
                    evaluated++;
                    valid += b ? 1 : 0;
                }
            }
            if (evaluated > 0) {
                out.put(e.getKey(), new double[] {evaluated, valid, Quality.wilson((double) valid / evaluated, evaluated)});
            }
        }
        return out;
    }

    /** {prédictions évaluables, exactes} : une assertion du cycle u est exacte si l'inscription est à suivre à la fenêtre suivante. */
    int[] assertions(KnowledgeObject k, int u) throws Exception {
        Cycle cycle = WindowFeatures.cycles().get(u - 1);
        Map<String, Boolean> truth = new HashMap<>();
        for (WindowInscription i : data.of(cycle.presentation(), cycle.window())) {
            truth.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).toStringID(), i.toFollowNext());
        }
        int evaluated = 0;
        int valid = 0;
        for (OWLAxiom a : k.content()) {
            if (a instanceof OWLClassAssertionAxiom ca) {
                Boolean y = truth.get(ca.getIndividual().toStringID());
                if (y != null) {
                    evaluated++;
                    valid += y ? 1 : 0;
                }
            }
        }
        return new int[] {evaluated, valid};
    }
}
