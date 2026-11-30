package mg.univfianar.these.cwmk.governance;

import java.util.List;
import java.util.Objects;

/**
 * Politique de gouvernance G (section 6.3.3, figure 6.3 : GovernancePolicy), fixée par le concepteur et jamais modifiée
 * par le contrôleur.
 *
 * @param wCoh, wCov, wStab, wCost poids de l'utilité (éq. 6.6), positifs, de somme 1
 * @param budget          B (éq. 6.5 et sélection, section 6.2.6)
 * @param eta             η_coh (définition 6.6) ; 0 n'est admis que pour l'ablation de l'admissibilité (E3.4)
 * @param qMin            q_min (section 6.2.4)
 * @param xi              ξ (terme d'incertitude, section 6.2.5)
 * @param gammaNom        γ_nom (définition 6.8)
 * @param gammaBas        γ_bas
 * @param driftDuration   L
 * @param lambda          λ (éq. 6.3)
 * @param zeta            ζ (définition 6.7)
 * @param phThreshold     Λ
 * @param epsPlus         ε+ (définition 6.11)
 * @param epsMinus        ε−
 * @param epsE            ε_e
 * @param hysteresis      h
 * @param horizon         H (définition 6.10)
 * @param signalWindow    W (définitions 6.4, 6.12 à 6.14), en cycles
 * @param chainLength     m, longueur de la chaîne de politiques (définition 6.9)
 * @param initialPosition p_1 (1 ≤ p_1 ≤ m), position de la politique nominale
 * @param seasonPeriod    période des séries du capteur (D3-7 : 4 fenêtres) ; 0 = test sur la série brute
 * @param targets         C_cible (éq. 6.3), dans un ordre fixe
 */
public record GovernanceParameters(double wCoh, double wCov, double wStab, double wCost, double budget, double eta,
                                   double qMin, double xi, double gammaNom, double gammaBas, int driftDuration,
                                   double lambda, double zeta, double phThreshold, double epsPlus, double epsMinus,
                                   double epsE, int hysteresis, int horizon, int signalWindow, int chainLength,
                                   int initialPosition, int seasonPeriod, List<String> targets) {

    public GovernanceParameters {
        Objects.requireNonNull(targets, "targets must not be null");
        targets = List.copyOf(targets);
        if (Math.abs(wCoh + wCov + wStab + wCost - 1.0) > 1e-9 || wCoh < 0 || wCov < 0 || wStab < 0 || wCost < 0) {
            throw new IllegalArgumentException("weights must be non-negative and sum to 1");
        }
        if (!(0 < gammaBas && gammaBas <= gammaNom && gammaNom <= 1)) {
            throw new IllegalArgumentException("0 < gammaBas <= gammaNom <= 1 required");
        }
        if (!(epsMinus < epsPlus) || hysteresis < 1 || driftDuration < 1 || horizon < 1 || chainLength < 1
                || initialPosition < 1 || initialPosition > chainLength || budget <= 0 || eta < 0 || eta > 1) {
            throw new IllegalArgumentException("invalid governance parameters");
        }
    }

    /** Même politique, autre budget. */
    public GovernanceParameters withBudget(double b) {
        return new GovernanceParameters(wCoh, wCov, wStab, wCost, b, eta, qMin, xi, gammaNom, gammaBas, driftDuration,
                lambda, zeta, phThreshold, epsPlus, epsMinus, epsE, hysteresis, horizon, signalWindow, chainLength,
                initialPosition, seasonPeriod, targets);
    }
}
