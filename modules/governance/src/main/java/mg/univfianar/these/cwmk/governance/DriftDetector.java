package mg.univfianar.these.cwmk.governance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Détection de dérive sur les séries du capteur (définition 6.7) : un test de Page–Hinkley par série. Avec une période
 * P > 0 (D3-7), le test porte sur y_t = x_t − x_{t−P}, défini à partir du cycle P + 1 (écart à la même position de la
 * présentation précédente) ; avec P = 0, sur la série brute. Les séries sont nommées « pi:C » (proportion du concept
 * cible C) et « nu:E » (nouveauté de la classe de référence E) ; δ_t(C) = 1 si « pi:C » déclenche.
 */
public final class DriftDetector {

    private final double zeta;
    private final double lambda;
    private final int period;
    private final Map<String, PageHinkley> tests = new LinkedHashMap<>();
    private final Map<String, List<Double>> history = new LinkedHashMap<>();

    public DriftDetector(double zeta, double lambda, int period) {
        this.zeta = zeta;
        this.lambda = lambda;
        this.period = period;
    }

    /** Ajoute les lectures du cycle (une valeur par série) ; rend les séries qui déclenchent une alarme. */
    public Set<String> update(Map<String, Double> readings) {
        Set<String> alarms = new LinkedHashSet<>();
        for (Map.Entry<String, Double> e : readings.entrySet()) {
            List<Double> h = history.computeIfAbsent(e.getKey(), k -> new ArrayList<>());
            h.add(e.getValue());
            Double y = period <= 0 ? e.getValue() : h.size() > period ? e.getValue() - h.get(h.size() - 1 - period) : null;
            if (y == null) {
                continue;
            }
            if (tests.computeIfAbsent(e.getKey(), k -> new PageHinkley(zeta, lambda)).update(y)) {
                alarms.add(e.getKey());
            }
        }
        return alarms;
    }

    /**
     * Recommence toutes les séries (révision de schéma ou de O^e, section 6.2.3 ; S4) : historique et tests remis à
     * zéro ; avec une période, le test ne reprend que P cycles plus tard.
     */
    public void restart() {
        tests.clear();
        history.clear();
    }

    /** Concept d'une série « pi:C », ou null pour une série de nouveauté. */
    public static String concept(String series) {
        return series.startsWith("pi:") ? series.substring(3) : null;
    }
}
