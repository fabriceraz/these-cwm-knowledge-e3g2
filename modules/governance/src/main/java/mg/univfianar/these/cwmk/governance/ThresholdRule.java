package mg.univfianar.these.cwmk.governance;

import java.util.ArrayList;
import java.util.List;

/**
 * Ajustement des seuils sur une chaîne de m politiques (définitions 6.9 et 6.11) : durcir si d_t > ε+ ; sinon relâcher
 * si R_t ; sinon inchangé. Positions de 1 à m. Les conditions (c) et (d) portent sur les cycles u ≥ 1 de la fenêtre
 * {t − h + 1, …} (aux premiers cycles, sur les cycles disponibles, comme spec/simulateur-reference/simuler.py).
 *
 * <p>Les variantes {@link Variant#WITHOUT_C} et {@link Variant#WITHOUT_D} retirent une condition : elles ne servent qu'à
 * montrer, en E3.1 (G-var), qu'un contre-exemple apparaît sans elle.
 */
public final class ThresholdRule {

    public enum Variant { STANDARD, WITHOUT_C, WITHOUT_D }

    /** Décision d'un cycle : position suivante et règle appliquée (« durcir », « relâcher », « — »). */
    public record Step(int cycle, int position, int next, double d, double e, String rule) {
    }

    private final GovernanceParameters g;
    private final Variant variant;
    /** positions.get(u − 1) = p_u ; positions.size() = t après t décisions + 1. */
    private final List<Integer> positions = new ArrayList<>();
    private final List<Double> ds = new ArrayList<>();

    public ThresholdRule(GovernanceParameters g, Variant variant) {
        this.g = g;
        this.variant = variant;
        positions.add(g.initialPosition());
    }

    public ThresholdRule(GovernanceParameters g) {
        this(g, Variant.STANDARD);
    }

    /** Position du cycle courant p_t. */
    public int position() {
        return positions.get(positions.size() - 1);
    }

    /** Décide p_{t+1} à partir de d_t et e_t (définition 6.11) ; t = nombre de décisions déjà prises + 1. */
    public Step step(double d, double e) {
        int t = positions.size();
        int p = position();
        ds.add(d);
        int h = g.hysteresis();
        boolean relax = p > 1 && e > g.epsE();
        if (relax && variant != Variant.WITHOUT_C) {
            for (int u = Math.max(1, t - h + 1); u <= t; u++) {
                if (ds.get(u - 1) > g.epsMinus()) {
                    relax = false;
                    break;
                }
            }
        }
        if (relax && variant != Variant.WITHOUT_D) {
            // (d) : aucun relâchement aux cycles t − h + 1, …, t − 1, soit p_{u+1} ≥ p_u.
            for (int u = Math.max(1, t - h + 1); u <= t - 1; u++) {
                if (positions.get(u) < positions.get(u - 1)) {
                    relax = false;
                    break;
                }
            }
        }
        int next;
        String rule;
        if (d > g.epsPlus()) {
            next = Math.min(g.chainLength(), p + 1);
            rule = "durcir";
        } else if (relax) {
            next = p - 1;
            rule = "relâcher";
        } else {
            next = p;
            rule = "—";
        }
        positions.add(next);
        return new Step(t, p, next, d, e, rule);
    }

    public List<Integer> positions() {
        return List.copyOf(positions);
    }
}
