package mg.univfianar.these.cwmk.governance;

/**
 * Test de Page–Hinkley bilatéral avec remise à zéro après alarme (définition 6.7) : moyenne courante incluant
 * l'observation, tolérance ζ, seuil Λ ; même calcul que spec/simulateur-reference/simuler.py (classe PH).
 */
public final class PageHinkley {

    private final double zeta;
    private final double lambda;
    private int count;
    private double sum;
    private double mPlus;
    private double mMinus;
    private double minPlus;
    private double minMinus;

    public PageHinkley(double zeta, double lambda) {
        this.zeta = zeta;
        this.lambda = lambda;
    }

    public void reset() {
        count = 0;
        sum = 0;
        mPlus = 0;
        mMinus = 0;
        minPlus = 0;
        minMinus = 0;
    }

    /** Ajoute x ; vrai si alarme (le test est alors remis à zéro, u0 ← t + 1). */
    public boolean update(double x) {
        count++;
        sum += x;
        double mean = sum / count;
        mPlus += x - mean - zeta;
        mMinus += mean - x - zeta;
        minPlus = Math.min(minPlus, mPlus);
        minMinus = Math.min(minMinus, mMinus);
        boolean alarm = mPlus - minPlus > lambda || mMinus - minMinus > lambda;
        if (alarm) {
            reset();
        }
        return alarm;
    }
}
