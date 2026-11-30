package mg.univfianar.these.cwmk.strategies;

/** Qualité commensurable du lot Q (C5-2) : borne inférieure de Wilson d'une proportion, z = 1,96. */
public final class Quality {

    private static final double Z = 1.96;

    private Quality() {
    }

    /** Borne inférieure de Wilson de p observée sur n cas ; 0 si n = 0. */
    public static double wilson(double p, double n) {
        if (n <= 0) {
            return 0;
        }
        double z2 = Z * Z;
        double centre = p + z2 / (2 * n);
        double margin = Z * Math.sqrt(p * (1 - p) / n + z2 / (4 * n * n));
        return Math.max(0, Math.min(1, (centre - margin) / (1 + z2 / n)));
    }
}
