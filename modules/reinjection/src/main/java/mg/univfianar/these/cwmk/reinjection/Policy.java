package mg.univfianar.these.cwmk.reinjection;

/**
 * Politique de réinjection P_θ (définition 5.5), pour un candidat non redondant (V3) :
 * <ul>
 *   <li>rejected si non (V1e), ou non (V2), ou q &lt; θ_rej ;</li>
 *   <li>confirmed si (V1), (V2), q ≥ θ_acc et n_t ≥ r ;</li>
 *   <li>tentative sinon — en particulier (V1e) vrai et (V1) faux : conflit avec une connaissance acquise.</li>
 * </ul>
 * La fonction ne dépend de θ que par θ_rej, θ_acc et r : la monotonie (proposition 5.1) en découle, et E2.2 la
 * vérifie (P-mono).
 *
 * <p>Lot C : (V2e) remplace (V2) pour le rejet (C5-9), et les seuils se comparent dans la précision de l'enregistrement (C5-3).
 */
public final class Policy {

    /** Statut attribué et motif enregistré dans la ReinjectionDecision. */
    public record Decision(Status status, Reason reason) {
    }

    private Policy() {
    }

    /**
     * @param n stabilité n_t(k) : nombre de cycles consécutifs, jusqu'à t inclus, de production ou de réobservation
     *          indépendante
     */
    public static Decision decide(Theta theta, TestResults tests, double quality, int n, Level level) {
        return decide(theta, tests, quality, n, level, false);
    }

    /** @param recordedPrecision C5-3 : q et les seuils sont ramenés à la précision de l'enregistrement (Float). */
    public static Decision decide(Theta theta, TestResults tests, double quality, int n, Level level, boolean recordedPrecision) {
        if (!tests.v1e()) {
            return new Decision(Status.REJECTED, Reason.DOMAIN_CONFLICT);
        }
        if (!tests.v2e()) {
            return new Decision(Status.REJECTED, Reason.DATA_CONFLICT);
        }
        if (below(quality, theta.thetaRej(), recordedPrecision)) {
            return new Decision(Status.REJECTED, Reason.LOW_QUALITY);
        }
        if (!tests.v1() || !tests.v2()) {
            return new Decision(Status.TENTATIVE, Reason.ACQUIRED_CONFLICT);
        }
        if (!below(quality, theta.thetaAcc(), recordedPrecision) && n >= theta.r(level)) {
            return new Decision(Status.CONFIRMED, Reason.ACCEPTED);
        }
        return new Decision(Status.TENTATIVE, Reason.QUARANTINED);
    }

    /** q &lt; seuil, éventuellement dans la précision de l'enregistrement. */
    public static boolean below(double quality, double threshold, boolean recordedPrecision) {
        return recordedPrecision ? (float) quality < (float) threshold : quality < threshold;
    }
}
