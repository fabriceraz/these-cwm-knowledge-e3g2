package mg.univfianar.these.cwmk.strategies.fd;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Découverte des dépendances fonctionnelles minimales par l'algorithme TANE (Huhtala et al., 1999),
 * pour la stratégie s2 d'E2 (chapitre 5, tableau 5.7 : « découverte de dépendances fonctionnelles »).
 *
 * <p>Les ensembles d'attributs sont des masques de bits (au plus 63 attributs, ce qui suffit aux tables
 * d'OULAD). Les partitions sont « dépouillées » : seules les classes de plus d'une ligne sont gardées.
 * Une dépendance X → A est retenue si son erreur g3 (proportion minimale de lignes à retirer pour qu'elle
 * devienne exacte) est au plus {@code epsilon} ; avec {@code epsilon = 0}, seules les dépendances exactes.
 *
 * <p>Élagage : celui de TANE (ensembles C+ et clés) pour les dépendances exactes ; pour les dépendances
 * approchées, l'élagage par les clés est désactivé (il écarterait des dépendances approchées dont le
 * membre droit appartient à la clé), de sorte que le résultat reste l'ensemble des dépendances minimales
 * et non triviales d'erreur ≤ epsilon (vérifié contre une recherche exhaustive dans les tests).
 */
public final class Tane {

    /** Dépendance X → A ; {@code g3} vaut 0 pour une dépendance exacte. */
    public record FunctionalDependency(List<String> lhs, String rhs, double g3) {
        public FunctionalDependency {
            lhs = List.copyOf(lhs);
            Objects.requireNonNull(rhs, "rhs");
        }

        @Override
        public String toString() {
            return String.join(",", lhs) + " -> " + rhs + (g3 > 0 ? " (g3=" + g3 + ")" : "");
        }
    }

    private final List<String> attributes;
    private final int[][] columns;
    private final int rows;
    private final double epsilon;
    private final Map<Long, Partition> partitions = new HashMap<>();
    private final Map<Long, Long> candidates = new HashMap<>();
    private final List<FunctionalDependency> result = new ArrayList<>();

    private Tane(List<String> attributes, List<List<String>> table, double epsilon) {
        if (attributes.size() > 63) {
            throw new IllegalArgumentException("at most 63 attributes are supported");
        }
        if (epsilon < 0 || epsilon >= 1) {
            throw new IllegalArgumentException("epsilon must be in [0, 1)");
        }
        this.attributes = List.copyOf(attributes);
        this.rows = table.size();
        this.epsilon = epsilon;
        this.columns = new int[attributes.size()][rows];
        for (int a = 0; a < attributes.size(); a++) {
            Map<String, Integer> codes = new HashMap<>();
            for (int r = 0; r < rows; r++) {
                List<String> row = table.get(r);
                if (row.size() != attributes.size()) {
                    throw new IllegalArgumentException("row " + r + " has " + row.size() + " values");
                }
                // Une valeur absente est une valeur comme une autre (sémantique « null = null » de TANE).
                columns[a][r] = codes.computeIfAbsent(String.valueOf(row.get(a)), k -> codes.size());
            }
        }
    }

    /** Dépendances minimales non triviales de {@code table} d'erreur g3 ≤ {@code epsilon}, dans un ordre fixe. */
    public static List<FunctionalDependency> discover(List<String> attributes, List<List<String>> table, double epsilon) {
        Tane tane = new Tane(attributes, table, epsilon);
        tane.run();
        return tane.sorted();
    }

    private void run() {
        int n = attributes.size();
        long all = n == 0 ? 0 : (n == 63 ? Long.MAX_VALUE : (1L << n) - 1);
        partitions.put(0L, Partition.whole(rows));
        candidates.put(0L, all);
        List<Long> level = new ArrayList<>();
        for (int a = 0; a < n; a++) {
            long x = 1L << a;
            partitions.put(x, Partition.ofColumn(columns[a]));
            level.add(x);
        }
        while (!level.isEmpty()) {
            computeDependencies(level, all);
            level = prune(level, all);
            level = nextLevel(level);
        }
    }

    private void computeDependencies(List<Long> level, long all) {
        for (long x : level) {
            long cplus = all;
            for (long rest = x; rest != 0; rest &= rest - 1) {
                long a = Long.lowestOneBit(rest);
                cplus &= candidates.getOrDefault(x & ~a, 0L);
            }
            candidates.put(x, cplus);
        }
        for (long x : level) {
            long cplus = candidates.get(x);
            for (long rest = x & cplus; rest != 0; rest &= rest - 1) {
                long a = Long.lowestOneBit(rest);
                long lhs = x & ~a;
                double g3 = g3(lhs, x);
                if (g3 <= epsilon) {
                    result.add(dependency(lhs, a, g3));
                    cplus &= ~a;
                    if (g3 == 0) {
                        cplus &= x;
                    }
                }
            }
            candidates.put(x, cplus);
        }
    }

    private List<Long> prune(List<Long> level, long all) {
        List<Long> kept = new ArrayList<>();
        for (long x : level) {
            long cplus = candidates.get(x);
            if (cplus == 0) {
                continue;
            }
            // Élagage par les clés : valable pour les dépendances exactes seulement. Avec epsilon > 0, une
            // dépendance approchée Y → B, B dans la clé X, ne se déduit pas de X et doit rester testée.
            if (epsilon == 0 && partition(x).isKey()) {
                for (long rest = cplus & ~x; rest != 0; rest &= rest - 1) {
                    long a = Long.lowestOneBit(rest);
                    long inter = all;
                    for (long bs = x; bs != 0; bs &= bs - 1) {
                        long b = Long.lowestOneBit(bs);
                        inter &= candidatesOf((x | a) & ~b, all);
                    }
                    if ((inter & a) != 0) {
                        result.add(dependency(x, a, 0));
                    }
                }
                continue;
            }
            kept.add(x);
        }
        return kept;
    }

    /** C+ d'un ensemble du niveau suivant, pas encore calculé : intersection des C+ de ses sous-ensembles. */
    private long candidatesOf(long y, long all) {
        Long known = candidates.get(y);
        if (known != null) {
            return known;
        }
        long cplus = all;
        for (long rest = y; rest != 0; rest &= rest - 1) {
            long a = Long.lowestOneBit(rest);
            Long sub = candidates.get(y & ~a);
            cplus &= sub == null ? 0L : sub;
        }
        return cplus;
    }

    private List<Long> nextLevel(List<Long> level) {
        TreeSet<Long> present = new TreeSet<>(level);
        List<Long> sortedLevel = new ArrayList<>(present);
        List<Long> next = new ArrayList<>();
        for (int i = 0; i < sortedLevel.size(); i++) {
            for (int j = i + 1; j < sortedLevel.size(); j++) {
                long x = sortedLevel.get(i);
                long y = sortedLevel.get(j);
                long highX = Long.highestOneBit(x);
                long highY = Long.highestOneBit(y);
                // Même préfixe : x et y ne diffèrent que par leur attribut de rang le plus élevé.
                if ((x & ~highX) != (y & ~highY) || highX == highY) {
                    continue;
                }
                long z = x | y;
                boolean allSubsetsPresent = true;
                for (long rest = z; rest != 0; rest &= rest - 1) {
                    if (!present.contains(z & ~Long.lowestOneBit(rest))) {
                        allSubsetsPresent = false;
                        break;
                    }
                }
                if (allSubsetsPresent) {
                    partitions.put(z, partition(x).product(partition(y), rows));
                    next.add(z);
                }
            }
        }
        return next;
    }

    private Partition partition(long x) {
        Partition p = partitions.get(x);
        if (p == null) {
            long a = Long.lowestOneBit(x);
            p = partition(x & ~a).product(partition(a), rows);
            partitions.put(x, p);
        }
        return p;
    }

    /** Erreur g3 de lhs → (xWithA \ lhs), calculée à partir de π(lhs) et π(lhs ∪ A). */
    private double g3(long lhs, long xWithA) {
        Partition px = partition(lhs);
        Partition pxa = partition(xWithA);
        if (px.errorSize() == pxa.errorSize()) {
            return 0;
        }
        int[] classOfRow = new int[rows];
        Arrays.fill(classOfRow, -1);
        for (int c = 0; c < pxa.classes.length; c++) {
            for (int r : pxa.classes[c]) {
                classOfRow[r] = c;
            }
        }
        int removed = 0;
        int[] counts = new int[pxa.classes.length];
        for (int[] cls : px.classes) {
            int max = 1;
            List<Integer> touched = new ArrayList<>();
            for (int r : cls) {
                int c = classOfRow[r];
                if (c >= 0) {
                    if (counts[c] == 0) {
                        touched.add(c);
                    }
                    counts[c]++;
                    max = Math.max(max, counts[c]);
                }
            }
            for (int c : touched) {
                counts[c] = 0;
            }
            removed += cls.length - max;
        }
        return rows == 0 ? 0 : (double) removed / rows;
    }

    private FunctionalDependency dependency(long lhs, long a, double g3) {
        List<String> names = new ArrayList<>();
        for (long rest = lhs; rest != 0; rest &= rest - 1) {
            names.add(attributes.get(Long.numberOfTrailingZeros(rest)));
        }
        return new FunctionalDependency(names, attributes.get(Long.numberOfTrailingZeros(a)), g3);
    }

    private List<FunctionalDependency> sorted() {
        Map<String, FunctionalDependency> unique = new LinkedHashMap<>();
        for (FunctionalDependency fd : result) {
            unique.putIfAbsent(fd.lhs() + "->" + fd.rhs(), fd);
        }
        List<FunctionalDependency> out = new ArrayList<>(unique.values());
        out.sort(Comparator.comparingInt((FunctionalDependency fd) -> fd.lhs().size())
                .thenComparing(fd -> String.join(",", fd.lhs()))
                .thenComparing(FunctionalDependency::rhs));
        return out;
    }

    /** Partition dépouillée : classes d'équivalence de plus d'une ligne. */
    private static final class Partition {
        final int[][] classes;
        final int coveredRows;

        private Partition(int[][] classes) {
            this.classes = classes;
            int covered = 0;
            for (int[] c : classes) {
                covered += c.length;
            }
            this.coveredRows = covered;
        }

        static Partition whole(int rows) {
            if (rows < 2) {
                return new Partition(new int[0][]);
            }
            int[] all = new int[rows];
            for (int r = 0; r < rows; r++) {
                all[r] = r;
            }
            return new Partition(new int[][] {all});
        }

        static Partition ofColumn(int[] column) {
            Map<Integer, List<Integer>> groups = new LinkedHashMap<>();
            for (int r = 0; r < column.length; r++) {
                groups.computeIfAbsent(column[r], k -> new ArrayList<>()).add(r);
            }
            return of(groups.values());
        }

        private static Partition of(Iterable<List<Integer>> groups) {
            List<int[]> kept = new ArrayList<>();
            for (List<Integer> g : groups) {
                if (g.size() > 1) {
                    kept.add(g.stream().mapToInt(Integer::intValue).toArray());
                }
            }
            return new Partition(kept.toArray(new int[0][]));
        }

        /** ||π|| − |π| : nul si et seulement si l'ensemble d'attributs est une clé. */
        int errorSize() {
            return coveredRows - classes.length;
        }

        boolean isKey() {
            return classes.length == 0;
        }

        Partition product(Partition other, int rows) {
            int[] classOfRow = new int[rows];
            Arrays.fill(classOfRow, -1);
            for (int c = 0; c < classes.length; c++) {
                for (int r : classes[c]) {
                    classOfRow[r] = c;
                }
            }
            List<List<Integer>> out = new ArrayList<>();
            for (int[] cls : other.classes) {
                Map<Integer, List<Integer>> split = new LinkedHashMap<>();
                for (int r : cls) {
                    int c = classOfRow[r];
                    if (c >= 0) {
                        split.computeIfAbsent(c, k -> new ArrayList<>()).add(r);
                    }
                }
                out.addAll(split.values());
            }
            return of(out);
        }
    }
}
