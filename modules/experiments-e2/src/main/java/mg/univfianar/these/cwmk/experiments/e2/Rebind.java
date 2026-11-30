package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Proposal;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import org.eclipse.emf.ecore.EObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Relie à un autre référentiel, construit de la même façon, les éléments du CWM que désignent un descripteur
 * statistique ou une correspondance candidate (même chemin de noms dans l'arbre de contenance).
 */
final class Rebind {

    private Rebind() {
    }

    static Candidate into(Candidate c, Repository repo) {
        if (c.statistic() == null && c.proposal() == null) {
            return c;
        }
        Map<String, EObject> byPath = new HashMap<>();
        repo.resource().getAllContents().forEachRemaining(o -> byPath.putIfAbsent(path(o), o));
        Statistic s = c.statistic();
        if (s != null) {
            List<EObject> d = new ArrayList<>();
            s.describes().forEach(e -> d.add(require(byPath.get(path(e)), e)));
            s = new Statistic(s.quantity(), s.kind(), s.estimate(), s.sampleSize(), d);
        }
        Proposal p = c.proposal();
        if (p != null) {
            p = new Proposal(require(byPath.get(path(p.source())), p.source()), p.targetIri(), p.kind());
        }
        return new Candidate(c.id(), c.strategy(), c.family(), c.level(), c.content(), s, c.quality(), c.background(),
                c.loadConstraints(), p);
    }

    private static EObject require(EObject found, EObject original) {
        if (found == null) {
            throw new IllegalStateException("élément introuvable dans le référentiel : " + path(original));
        }
        return found;
    }

    static String path(EObject o) {
        StringBuilder sb = new StringBuilder();
        for (EObject x = o; x != null; x = x.eContainer()) {
            Object name = x.eClass().getEStructuralFeature("name") != null ? CwmObjects.get(x, "name") : null;
            sb.insert(0, "/" + x.eClass().getName() + "[" + name + "]");
        }
        return sb.toString();
    }
}
