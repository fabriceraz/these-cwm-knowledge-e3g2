package mg.univfianar.these.cwmk.experiments.e3;

import java.util.ArrayList;
import java.util.List;

/**
 * Test de Page–Hinkley bilatéral avec remise à zéro après alarme (définition 6.7), tel que l'applique
 * spec/simulateur-reference/simuler.py (classe PH) : moyenne courante incluant l'observation, tolérance ζ, seuil Λ.
 * Utilisé hors ligne en phase 0 sur les séries du capteur de S0 (décision 11) ; le contrôleur aura le sien.
 */
final class PageHinkley {

    private final double zeta;
    private final double lambda;
    private final List<Double> xs = new ArrayList<>();
    private double mp;
    private double mm;
    private double minp;
    private double minm;

    PageHinkley(double zeta, double lambda) {
        this.zeta = zeta;
        this.lambda = lambda;
    }

    private void reset() {
        xs.clear();
        mp = 0;
        mm = 0;
        minp = 0;
        minm = 0;
    }

    /** Ajoute x ; vrai si alarme (le test est alors remis à zéro). */
    boolean update(double x) {
        xs.add(x);
        double mean = xs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        mp += x - mean - zeta;
        mm += mean - x - zeta;
        minp = Math.min(minp, mp);
        minm = Math.min(minm, mm);
        boolean alarm = mp - minp > lambda || mm - minm > lambda;
        if (alarm) {
            reset();
        }
        return alarm;
    }
}
