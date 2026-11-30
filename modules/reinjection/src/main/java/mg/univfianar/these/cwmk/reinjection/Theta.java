package mg.univfianar.these.cwmk.reinjection;

import java.util.Set;

/**
 * Paramètres θ = (θ_rej, θ_acc, r, w, ρ) de la politique de réinjection (définition 5.5).
 *
 * <p>Le seuil de stabilité r dépend de la famille pour les seules assertions (niveau abox, prédictions de s6) :
 * {@code rAssertions}, 1 par décision de l'auteur (D2-5) ; {@code r} vaut pour tous les autres candidats. ρ est
 * l'ensemble des IRI des concepts pour lesquels K5 (et K4) sont autorisées.
 *
 * @param statisticTolerance tolérance relative de réobservation d'un descripteur statistique (définition 5.4,
 *                           « diffèrent de moins d'une tolérance fixée » ; choix provisoire, consigne (3) de 5.2)
 */
public record Theta(double thetaRej, double thetaAcc, int r, int rAssertions, int w, Set<String> rho,
                    double statisticTolerance) {

    /** Valeur de ρ qui désigne tous les concepts (réinjection non filtrée C1 d'E2.4 : K4 et K5 pour tous). */
    public static final String ALL = "*";

    public Theta {
        if (!(0 <= thetaRej && thetaRej <= thetaAcc && thetaAcc <= 1)) {
            throw new IllegalArgumentException("0 <= thetaRej <= thetaAcc <= 1 required");
        }
        if (r < 1 || rAssertions < 1 || w < 1) {
            throw new IllegalArgumentException("r >= 1 and w >= 1 required");
        }
        rho = Set.copyOf(rho);
    }

    /** θ0 de la section 5.6 : (0,5 ; 0,85 ; 2 ; 3 ; ∅), avec r = 1 pour les assertions (D2-5). */
    public static Theta theta0() {
        return new Theta(0.5, 0.85, 2, 1, 3, Set.of(), 0.05);
    }

    /** Le concept d'IRI {@code iri} est-il dans ρ (K4, K5 autorisées) ? */
    public boolean inRho(String iri) {
        return rho.contains(ALL) || iri != null && rho.contains(iri);
    }

    /** θ0 avec r = 1 pour toutes les familles (ablation C2a d'E2.5). */
    public Theta withR(int newR) {
        return new Theta(thetaRej, thetaAcc, newR, Math.min(rAssertions, newR), w, rho, statisticTolerance);
    }

    /** Seuil de stabilité applicable à un candidat de ce niveau (D2-5 : r = rAssertions au niveau abox). */
    public int r(Level level) {
        return level == Level.ABOX ? rAssertions : r;
    }

    /** θ ⪯ θ′ (définition 5.5) : θ′ est au moins aussi stricte que θ, composante par composante (D2-5 pour r). */
    public boolean atMostAsStrictAs(Theta other) {
        return thetaRej <= other.thetaRej && thetaAcc <= other.thetaAcc && r <= other.r
                && rAssertions <= other.rAssertions && other.w <= w && rho.containsAll(other.rho);
    }

    public Theta withRho(Set<String> newRho) {
        return new Theta(thetaRej, thetaAcc, r, rAssertions, w, newRho, statisticTolerance);
    }
}
