package mg.univfianar.these.cwmk.governance;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Critères d'une stratégie exécutée (équations 6.2 à 6.5) et utilité (équation 6.6). Calcul pur, sans accès au
 * raisonneur ni aux données (proposition 6.3 (ii)) et sans paramètre θ (proposition 6.3 (iii)).
 */
public final class Criteria {

    /**
     * Valeurs d'une évaluation (StrategyEvaluation). {@code stability} est null à la première exécution : son poids est
     * alors reporté proportionnellement sur les autres critères (section 6.2.4).
     */
    public record Values(int candidates, int conflicts, int retained, double coherence, double coverage, Double stability,
                         double cost, double utility) {
    }

    private Criteria() {
    }

    /**
     * @param previousRetained classes [R] de la dernière exécution antérieure de s, ou null si s n'a jamais été exécutée
     * @param omega            ω_t(C) = 1 + λ δ_t(C) pour chaque concept cible
     */
    public static Values evaluate(GovernanceParameters g, Observation o, Set<String> previousRetained,
                                  Map<String, Double> omega) {
        double coherence = o.coherenceProfile() != null ? o.coherenceProfile()
                : 1.0 - (double) o.conflicts() / Math.max(1, o.candidates());
        double total = 0;
        double covered = 0;
        for (String c : g.targets()) {
            double w = omega.getOrDefault(c, 1.0);
            total += w;
            if (o.retainedConcepts().contains(c)) {
                covered += w;
            }
        }
        double coverage = total == 0 ? 0 : covered / total;
        Double stability = null;
        if (previousRetained != null) {
            if (o.stabilityProfile() != null) {
                stability = o.stabilityProfile();
            } else {
                Set<String> inter = new HashSet<>(o.retainedClasses());
                inter.retainAll(previousRetained);
                Set<String> union = new HashSet<>(o.retainedClasses());
                union.addAll(previousRetained);
                stability = (double) inter.size() / Math.max(1, union.size());
            }
        }
        double cost = Math.min(1.0, o.cost() / g.budget());
        double utility;
        if (stability != null) {
            utility = g.wCoh() * coherence + g.wCov() * coverage + g.wStab() * stability + g.wCost() * (1 - cost);
        } else {
            double rest = g.wCoh() + g.wCov() + g.wCost();
            utility = (g.wCoh() * coherence + g.wCov() * coverage + g.wCost() * (1 - cost)) / rest;
        }
        return new Values(o.candidates(), o.conflicts(), o.retainedClasses().size(), coherence, coverage, stability, cost,
                utility);
    }
}
