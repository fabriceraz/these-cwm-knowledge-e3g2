package mg.univfianar.these.cwmk.reinjection;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lots de la génération 2 (spec/corrections-g2.md), tous désactivés par défaut : sans eux, le code redonne les décisions d'E3.
 *
 * @param c corrections de l'algorithme 1 et de d_t (C5-3 à C5-6, C5-9, C6-4)
 * @param o ontologie gelée et ABox enrichie (spec/ontologie-g2.ofn)
 * @param q seuils par famille et qualité commensurable (C5-1, C5-2, C6-3, C6-5)
 * @param b boucle hybride, mémoire de s2 (C5-7, C5-8)
 * @param g coût proxy et maintenance imputée au budget (C6-1, C6-2)
 * @param v utilité à validation différée (C6-7)
 * @param r règles strictes et règles à exceptions, seuils de la famille logique (C5-11, D5-19)
 * @param a arbitrage symétrique des conflits acquis (C5-12)
 * @param d validation différée des règles confirmées, dans la réinjection (C5-13)
 * @param m prédictions par module et réparation minimale (C5-14)
 */
public record G2Lots(boolean c, boolean o, boolean q, boolean b, boolean g, boolean v, boolean r, boolean a, boolean d, boolean m) {

    /** Lots d'avant le diagnostic d'E2G2 : les six premiers, sans R, A, D, M. */
    public G2Lots(boolean c, boolean o, boolean q, boolean b, boolean g, boolean v) {
        this(c, o, q, b, g, v, false, false, false, false);
    }

    public static final String PROPERTY = "g2.lots";

    /** Lots de la propriété {@code g2.lots}, par exemple {@code C,O,Q}. */
    public static G2Lots current() {
        return parse(System.getProperty(PROPERTY, ""));
    }

    public static G2Lots parse(String lots) {
        Set<String> s = Arrays.stream(lots.split(",")).map(String::trim).filter(x -> !x.isEmpty()).collect(Collectors.toSet());
        if (!Set.of("C", "O", "Q", "B", "G", "V", "R", "A", "D", "M").containsAll(s)) {
            throw new IllegalArgumentException("lots inconnus : " + lots);
        }
        return new G2Lots(s.contains("C"), s.contains("O"), s.contains("Q"), s.contains("B"), s.contains("G"), s.contains("V"),
                s.contains("R"), s.contains("A"), s.contains("D"), s.contains("M"));
    }

    /** Lots actifs, dans l'ordre C, O, Q, B, G, V, R, A, D, M (D5-32 : écrits dans la politique de gouvernance). */
    public java.util.List<String> active() {
        boolean[] on = {c, o, q, b, g, v, r, a, d, m};
        String[] names = {"C", "O", "Q", "B", "G", "V", "R", "A", "D", "M"};
        java.util.List<String> out = new java.util.ArrayList<>();
        for (int i = 0; i < on.length; i++) {
            if (on[i]) {
                out.add(names[i]);
            }
        }
        return out;
    }

    public boolean any() {
        return c || o || q || b || g || v || r || a || d || m;
    }
}
