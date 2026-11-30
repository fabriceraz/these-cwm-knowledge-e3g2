package mg.univfianar.these.cwmk.governance;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * L'évaluateur de la politique (section 6.3.5) : indicateurs de portée politique calculés sur les décisions de
 * réinjection enregistrées jusqu'au cycle t, sans lire aucune fenêtre future. Les deux indicateurs de réglage
 * (définition 6.10) entrent dans la règle de la définition 6.11 ; les autres sont enregistrés seulement.
 */
public final class PolicyEvaluator {

    /**
     * Changement de statut d'un objet (décision de réinjection) : statuts « tentative », « confirmed », « rejected » ;
     * motif du code DecisionReason. {@code replaced} : retrait d'une prédiction remplacée (D3-3), exclu de d_t.
     */
    public record Transition(String object, int cycle, String from, String to, String reason, boolean replaced) {
    }

    private PolicyEvaluator() {
    }

    /**
     * d_t : parmi les objets confirmés aux cycles t − H + 1 … t, part de ceux qui ont depuis été rétrogradés ou
     * invalidés (hors prédictions remplacées, D3-3) ; 0 s'il n'y en a aucun.
     */
    public static double prematureConfirmationRate(List<Transition> history, int t, int horizon) {
        Map<String, Integer> confirmedAt = new HashMap<>();
        for (Transition x : history) {
            if (x.cycle() <= t && x.cycle() >= t - horizon + 1 && "confirmed".equals(x.to())
                    && !"confirmed".equals(x.from())) {
                confirmedAt.merge(x.object(), x.cycle(), Math::min);
            }
        }
        if (confirmedAt.isEmpty()) {
            return 0;
        }
        int retired = 0;
        for (Map.Entry<String, Integer> c : confirmedAt.entrySet()) {
            for (Transition x : history) {
                if (x.object().equals(c.getKey()) && x.cycle() >= c.getValue() && x.cycle() <= t
                        && "confirmed".equals(x.from()) && !"confirmed".equals(x.to()) && !x.replaced()
                        && ("demoted".equals(x.reason()) || "invalidated".equals(x.reason()))) {
                    retired++;
                    break;
                }
            }
        }
        return (double) retired / confirmedAt.size();
    }

    /** e_t : parmi les objets sortis de quarantaine au cycle t, part des expirations (contre les promotions). */
    public static double expirationRate(List<Transition> history, int t) {
        int expired = 0;
        int promoted = 0;
        for (Transition x : history) {
            if (x.cycle() != t || !"tentative".equals(x.from())) {
                continue;
            }
            if ("confirmed".equals(x.to())) {
                promoted++;
            } else if ("rejected".equals(x.to()) && "expired".equals(x.reason())) {
                expired++;
            }
        }
        return expired + promoted == 0 ? 0 : (double) expired / (expired + promoted);
    }

    /** Indicateurs de portée politique du cycle t (IndicatorKind), dont d_t et e_t. */
    public static Map<String, Double> indicators(List<Transition> history, int t, int horizon, int quarantineSize) {
        Map<String, Double> out = new LinkedHashMap<>();
        out.put("demotionRate", prematureConfirmationRate(history, t, horizon));
        out.put("expirationRate", expirationRate(history, t));
        int confirmations = 0;
        int invalidations = 0;
        for (Transition x : history) {
            if (x.cycle() != t) {
                continue;
            }
            if ("confirmed".equals(x.to()) && !"confirmed".equals(x.from())) {
                confirmations++;
            }
            if ("invalidated".equals(x.reason())) {
                invalidations++;
            }
        }
        out.put("confirmationRate", (double) confirmations);
        out.put("invalidationRate", (double) invalidations);
        out.put("quarantineSize", (double) quarantineSize);
        return out;
    }
}
