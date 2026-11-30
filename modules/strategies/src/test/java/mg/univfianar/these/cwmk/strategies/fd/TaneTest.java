package mg.univfianar.these.cwmk.strategies.fd;

import mg.univfianar.these.cwmk.strategies.fd.Tane.FunctionalDependency;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TANE (stratégie s2, tableau 5.7) contre une recherche exhaustive des dépendances minimales. */
@Tag("tab-5.7-s2")
class TaneTest {

    @Test
    void hierarchyDependenciesAreFound() {
        List<String> attrs = List.of("module", "programme", "domaine");
        List<List<String>> rows = List.of(
                List.of("AAA", "P1", "SOC"), List.of("GGG", "P1", "SOC"), List.of("BBB", "P2", "SOC"),
                List.of("CCC", "P3", "STEM"), List.of("DDD", "P3", "STEM"));
        Set<String> found = names(Tane.discover(attrs, rows, 0));
        assertEquals(Set.of("module -> programme", "module -> domaine", "programme -> domaine"), found);
    }

    @Test
    void approximateDependencyCarriesItsG3Error() {
        List<String> attrs = List.of("a", "b");
        List<List<String>> rows = List.of(List.of("1", "x"), List.of("1", "x"), List.of("1", "y"), List.of("2", "z"));
        List<FunctionalDependency> fds = Tane.discover(attrs, rows, 0.3);
        FunctionalDependency ab = fds.stream().filter(fd -> fd.lhs().equals(List.of("a")) && fd.rhs().equals("b"))
                .findFirst().orElseThrow();
        assertEquals(0.25, ab.g3(), 1e-12);
        assertTrue(Tane.discover(attrs, rows, 0).stream().noneMatch(fd -> fd.lhs().equals(List.of("a"))));
    }

    @Test
    void matchesExhaustiveSearchOnRandomTables() {
        long seed = 20261025L;
        Random random = new Random(seed);
        for (int t = 0; t < 300; t++) {
            int nAttrs = 1 + random.nextInt(5);
            int nRows = random.nextInt(12);
            int domain = 1 + random.nextInt(4);
            List<String> attrs = new ArrayList<>();
            for (int a = 0; a < nAttrs; a++) {
                attrs.add("c" + a);
            }
            List<List<String>> rows = new ArrayList<>();
            for (int r = 0; r < nRows; r++) {
                List<String> row = new ArrayList<>();
                for (int a = 0; a < nAttrs; a++) {
                    row.add(String.valueOf(random.nextInt(domain)));
                }
                rows.add(row);
            }
            for (double eps : new double[] {0, 0.1, 0.25}) {
                Map<String, Double> expected = bruteForce(attrs, rows, eps);
                Map<String, Double> actual = new HashMap<>();
                for (FunctionalDependency fd : Tane.discover(attrs, rows, eps)) {
                    actual.put(fd.toString().replaceAll(" \\(g3=.*\\)", ""), fd.g3());
                }
                assertEquals(new TreeSet<>(expected.keySet()), new TreeSet<>(actual.keySet()),
                        "graine " + seed + ", table " + t + ", epsilon " + eps + " : " + rows);
                expected.forEach((k, g3) -> assertEquals(g3, actual.get(k), 1e-12, k));
            }
        }
    }

    private static Set<String> names(List<FunctionalDependency> fds) {
        Set<String> out = new TreeSet<>();
        fds.forEach(fd -> out.add(fd.toString()));
        return out;
    }

    /** Dépendances minimales non triviales X → A d'erreur g3 ≤ eps, par énumération de tous les X. */
    private static Map<String, Double> bruteForce(List<String> attrs, List<List<String>> rows, double eps) {
        int n = attrs.size();
        Map<String, Double> out = new HashMap<>();
        for (int a = 0; a < n; a++) {
            for (int x = 0; x < (1 << n); x++) {
                if ((x & (1 << a)) != 0) {
                    continue;
                }
                double g3 = g3(rows, x, a);
                if (g3 > eps) {
                    continue;
                }
                boolean minimal = true;
                for (int y = (x - 1) & x; minimal && y != x; y = (y - 1) & x) {
                    if (g3(rows, y, a) <= eps) {
                        minimal = false;
                    }
                    if (y == 0) {
                        break;
                    }
                }
                if (minimal && x != 0 && g3(rows, 0, a) <= eps) {
                    minimal = false;
                }
                if (minimal) {
                    List<String> lhs = new ArrayList<>();
                    for (int b = 0; b < n; b++) {
                        if ((x & (1 << b)) != 0) {
                            lhs.add(attrs.get(b));
                        }
                    }
                    out.put(String.join(",", lhs) + " -> " + attrs.get(a), g3);
                }
            }
        }
        return out;
    }

    private static double g3(List<List<String>> rows, int x, int a) {
        if (rows.isEmpty()) {
            return 0;
        }
        Map<String, Map<String, Integer>> groups = new HashMap<>();
        for (List<String> row : rows) {
            StringBuilder key = new StringBuilder();
            for (int b = 0; b < row.size(); b++) {
                if ((x & (1 << b)) != 0) {
                    key.append(row.get(b)).append('\u0001');
                }
            }
            groups.computeIfAbsent(key.toString(), k -> new HashMap<>()).merge(row.get(a), 1, Integer::sum);
        }
        int removed = 0;
        for (Map<String, Integer> g : groups.values()) {
            int total = g.values().stream().mapToInt(Integer::intValue).sum();
            int max = g.values().stream().mapToInt(Integer::intValue).max().orElse(0);
            removed += total - max;
        }
        return (double) removed / rows.size();
    }
}
