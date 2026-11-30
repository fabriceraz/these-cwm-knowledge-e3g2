package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Repository;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecture de l'historique du référentiel (E2.6, E2.7) : décisions de réinjection (Reinjection::ReinjectionDecision,
 * une par objet et par cycle, D2-11), actions et descriptions des connaissances. Lecture seule.
 */
final class E2History {

    /** Une décision : objet, cycle, statut, motif, qualité, stabilité n_t, justification (rendu des axiomes). */
    record Decision(String object, int cycle, String status, String reason, double quality, int stability,
                    String justification, int justificationObjects) {
    }

    private E2History() {
    }

    /** Décisions par clé « objet@cycle ». */
    static Map<String, Decision> decisions(Repository repo) {
        Map<String, Decision> out = new LinkedHashMap<>();
        for (EObject d : repo.roots("ReinjectionDecision")) {
            EObject unit = (EObject) CwmObjects.get(d, "knowledge");
            String id = unit == null ? null : String.valueOf(CwmObjects.get(unit, "name"));
            int cycle = ((Number) CwmObjects.get(d, "cycle")).intValue();
            String justification = null;
            for (EObject tv : list(d, "taggedValue")) {
                if ((Repository.TAG_PREFIX + "justification").equals(CwmObjects.get(tv, "tag"))) {
                    justification = String.valueOf(CwmObjects.get(tv, "value"));
                }
            }
            Object q = CwmObjects.get(d, "quality");
            Object n = CwmObjects.get(d, "stability");
            out.put(id + "@" + cycle, new Decision(id, cycle, String.valueOf(CwmObjects.get(d, "status")),
                    String.valueOf(CwmObjects.get(d, "reason")), q == null ? Double.NaN : ((Number) q).doubleValue(),
                    n == null ? -1 : ((Number) n).intValue(), justification, list(d, "justification").size()));
        }
        return out;
    }

    /** Contenu d'un objet, pour un tableau : axiomes (Manchester), descripteur statistique ou correspondance. */
    static String describe(KnowledgeObject k) {
        if (k.isStatistical()) {
            return "statistique " + k.statistic().quantity() + " = " + k.statistic().estimate();
        }
        if (k.proposal() != null) {
            return "correspondance " + k.proposal().kind() + " -> " + k.proposal().targetIri();
        }
        return Repository.render(k.content());
    }

    static String describe(Candidate c) {
        if (c.isStatistical()) {
            return "statistique " + c.statistic().quantity() + " = " + c.statistic().estimate();
        }
        if (c.proposal() != null) {
            return "correspondance " + c.proposal().kind() + " -> " + c.proposal().targetIri();
        }
        return Repository.render(c.content());
    }

    static String name(EObject o) {
        return o == null ? null : String.valueOf(CwmObjects.get(o, "name"));
    }

    @SuppressWarnings("unchecked")
    static List<EObject> list(EObject o, String feature) {
        Object v = CwmObjects.get(o, feature);
        return v instanceof List<?> l ? new ArrayList<>((List<EObject>) l) : v == null ? List.of() : List.of((EObject) v);
    }
}
