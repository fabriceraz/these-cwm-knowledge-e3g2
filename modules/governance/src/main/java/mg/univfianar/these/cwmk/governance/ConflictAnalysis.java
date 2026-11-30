package mg.univfianar.these.cwmk.governance;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Conflits et instabilité (section 6.5) : matrice des conflits (définition 6.12), conflit chronique (définition 6.13)
 * et battement (définition 6.14), déduits des décisions de réinjection et de la provenance, sans appel au raisonneur.
 */
public final class ConflictAnalysis {

    /** Mise en quarantaine d'un candidat de s pour échec de (V1) : stratégies des objets confirmés de sa justification. */
    public record AcquiredConflict(String strategy, int cycle, Set<String> confirmedProvenance) {
    }

    /** Histoire d'un objet : statut à chaque cycle, observations, cycles observants pour lui (section 6.2.6). */
    public interface History {
        String status(String object, int cycle);

        boolean observed(String object, int cycle);

        boolean observing(String object, int cycle);
    }

    private ConflictAnalysis() {
    }

    /** K_W(s, s') sur la fenêtre {t − W + 1, …, t} (définition 6.12). */
    public static Map<String, Map<String, Integer>> matrix(List<AcquiredConflict> conflicts, int t, int window) {
        Map<String, Map<String, Integer>> k = new TreeMap<>();
        for (AcquiredConflict c : conflicts) {
            if (c.cycle() > t || c.cycle() < t - window + 1) {
                continue;
            }
            for (String s2 : c.confirmedProvenance()) {
                k.computeIfAbsent(c.strategy(), x -> new TreeMap<>()).merge(s2, 1, Integer::sum);
            }
        }
        return k;
    }

    /** Nombre de cycles observants pour {@code object} dans (from, to]. */
    public static int observingCycles(History h, String object, int from, int to) {
        int n = 0;
        for (int u = from + 1; u <= to; u++) {
            if (h.observing(object, u)) {
                n++;
            }
        }
        return n;
    }

    /**
     * Définition 6.13 : le conflit entre k confirmé et k' en quarantaine, ouvert au cycle t0, est chronique au cycle t
     * si k est toujours confirmé, k' toujours en quarantaine, et si t − t0 ≥ w cycles observants (pour k') se sont
     * écoulés.
     */
    public static boolean chronic(History h, String k, String k2, int t0, int t, int w) {
        return chronic(h, k, k2, t0, t, w, false);
    }

    /**
     * Avec {@code strict} (D3-16), plus de w cycles observants depuis t0 : au cycle où exactement w cycles observants se
     * sont écoulés sans réobservation, l'algorithme 1 n'a pas encore fait expirer k' (il le fait au début du cycle
     * suivant), et le conflit serait chronique sans réobservation.
     */
    public static boolean chronic(History h, String k, String k2, int t0, int t, int w, boolean strict) {
        int elapsed = observingCycles(h, k2, t0, t);
        return "confirmed".equals(h.status(k, t)) && "tentative".equals(h.status(k2, t))
                && (strict ? elapsed > w : elapsed >= w);
    }

    /**
     * Conclusion de la proposition 6.9 : k' réobservé au moins une fois pendant ses w derniers cycles observants
     * jusqu'à t, et, à chacun des cycles de (t0, t] où k' l'a été, k l'a été aussi.
     */
    public static boolean supportedOnBothSides(History h, String k, String k2, int t0, int t, int w) {
        return supportedOnBothSides(h, k, k2, t0, t, w, false);
    }

    /**
     * Avec {@code beforeT} (D3-16), la réobservation récente est cherchée au cycle t ou dans les w cycles observants qui
     * précèdent t : c'est la fenêtre de la règle d'expiration de l'algorithme 1, évaluée au début du cycle.
     */
    public static boolean supportedOnBothSides(History h, String k, String k2, int t0, int t, int w, boolean beforeT) {
        boolean recent = beforeT && h.observed(k2, t);
        int seen = 0;
        for (int u = beforeT ? t - 1 : t; u > t0 && seen < w; u--) {
            if (h.observing(k2, u)) {
                seen++;
                recent |= h.observed(k2, u);
            }
        }
        if (!recent) {
            return false;
        }
        for (int u = t0 + 1; u <= t; u++) {
            if (h.observed(k2, u) && !h.observed(k, u)) {
                return false;
            }
        }
        return true;
    }

    /** Définition 6.14 : confirmé au moins deux fois sur la fenêtre, retiré entre deux confirmations. */
    public static boolean flapping(History h, String object, int t, int window) {
        int confirmations = 0;
        boolean retiredSince = false;
        String previous = h.status(object, t - window);
        for (int u = t - window + 1; u <= t; u++) {
            String s = h.status(object, u);
            if ("confirmed".equals(s) && !"confirmed".equals(previous)) {
                if (confirmations >= 1 && retiredSince) {
                    return true;
                }
                confirmations++;
                retiredSince = false;
            } else if (!"confirmed".equals(s) && "confirmed".equals(previous)) {
                retiredSince = true;
            }
            previous = s;
        }
        return false;
    }
}
