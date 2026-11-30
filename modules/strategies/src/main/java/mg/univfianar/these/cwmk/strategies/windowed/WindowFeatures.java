package mg.univfianar.these.cwmk.strategies.windowed;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Données d'OULAD découpées en fenêtres (E3, spec/scenarios-derive.md) : chaque présentation est coupée en
 * {@value #WINDOWS} fenêtres par jour, [0, L/4), [L/4, L/2), [L/2, 3L/4), [3L/4, L], où L est
 * {@code module_presentation_length} du cours ; les jours négatifs (activité avant le début) sont rattachés à la
 * première fenêtre, les jours au-delà de L à la dernière. Le cycle t = (présentation, fenêtre j) ; les 16 cycles
 * suivent l'ordre des présentations d'E2 (2013B, 2013J, 2014B, 2014J).
 *
 * <p>Pour chaque inscription et chaque fenêtre j : les caractéristiques connues à la fin de la fenêtre (coupure), et la
 * <b>vérité à court terme</b> de la fenêtre suivante j + 1 de la même présentation (décision de l'auteur du 31/10/2026 :
 * c'est aussi la cible d'apprentissage de s1, s4 et s6) : une inscription encore inscrite au début de j + 1 est « à
 * suivre » si elle se désinscrit pendant j + 1, ou si la première évaluation dont l'échéance tombe dans j + 1 n'est pas
 * remise ou obtient moins de 40. Le résultat final n'est connu qu'à la fin de la dernière fenêtre (règle 11 : aucune
 * donnée d'une fenêtre postérieure à la coupure n'est exposée). Lecture seule ; mise en cache par présentation.
 */
public final class WindowFeatures {

    public static final int WINDOWS = 4;
    public static final List<String> PRESENTATIONS = List.of("2013B", "2013J", "2014B", "2014J");
    /** Seuil d'échec d'OULAD (spec/oulad-mapping.md : EvaluationEchouee). */
    public static final int FAILED = 40;

    /** Cycle t = (présentation, fenêtre), t = 1 … 16. */
    public record Cycle(int t, String presentation, int window) {
        public boolean lastWindow() {
            return window == WINDOWS;
        }
    }

    /** Dernier cycle lisible (g2.lastCycle, 16 par défaut) : le réglage sur 2013 ne peut pas lire 2014 (D5-8). */
    public static int lastCycle() {
        return Integer.getInteger("g2.lastCycle", 16);
    }

    public static List<Cycle> cycles() {
        List<Cycle> out = new ArrayList<>();
        for (String p : PRESENTATIONS) {
            for (int j = 1; j <= WINDOWS; j++) {
                out.add(new Cycle(out.size() + 1, p, j));
            }
        }
        return List.copyOf(out);
    }

    public static Cycle cycle(int t) {
        return cycles().get(t - 1);
    }

    /** Une soumission d'évaluation (studentAssessment ⋈ assessments). */
    public record Submission(int assessment, String module, int student, int dateSubmitted, Integer score) {
        public boolean failed() {
            return score != null && score < FAILED;
        }
    }

    /**
     * Une inscription vue à la fin de la fenêtre {@code window} de sa présentation. Les champs « …ToCut » portent sur
     * les jours ≤ coupure, les champs « …InWindow » sur la fenêtre seule.
     *
     * @param unregistration date de désinscription si elle est ≤ coupure, sinon null
     * @param finalResult    résultat final, connu seulement à la dernière fenêtre (null avant)
     * @param toFollowNext   vérité à court terme de la fenêtre suivante ; null à la dernière fenêtre, ou si
     *                       l'inscription n'est plus inscrite au début de la fenêtre suivante
     */
    public record WindowInscription(String module, String presentation, int student, int window, String region,
                                    String education, String imdBand, String ageBand, int previousAttempts, int credits,
                                    boolean disability, int length, Integer unregistration, int clicksWeek1,
                                    int clicksWeek2, int clicksWeek3, int clicksToCut, int activeDaysToCut,
                                    int clicksInWindow, int activeDaysInWindow, int assessmentsToCut, int failedToCut,
                                    double averageScoreToCut, Integer firstTmaScore, int assessmentsInWindow,
                                    int failedInWindow, String finalResult, Boolean toFollowNext) {

        public String key() {
            return module + "_" + presentation + "_" + student;
        }

        /** Inscrite à la fin de la fenêtre (pas désinscrite à la coupure). */
        public boolean registeredAtCut() {
            return unregistration == null;
        }

        public boolean activeInWindow() {
            return clicksInWindow > 0;
        }
    }

    private record Student(String module, int student, String region, String education, String imdBand, String ageBand,
                           int previousAttempts, int credits, boolean disability, String finalResult, int length,
                           Integer registration, Integer unregistration) {
    }

    private record Assessment(int id, String module, String type, int deadline) {
    }

    /** Données brutes d'une présentation, gardées en mémoire. */
    private record Raw(List<Student> students, Map<String, TreeMap<Integer, Integer>> clicksByDay,
                       Map<String, List<Submission>> submissions, Map<String, List<Assessment>> assessments,
                       Map<String, Integer> lengths) {
    }

    private final Connection c;
    private final Map<String, Raw> raw = new HashMap<>();
    private final Map<String, List<WindowInscription>> cache = new HashMap<>();
    private long rowsRead;
    private int readLimit = Integer.MAX_VALUE;

    public WindowFeatures(Connection c) {
        this.c = c;
    }

    public Connection connection() {
        return c;
    }

    /** Borne les lectures de {@link #of} : garde de la validation différée (règles 11 et 16). */
    public void limitReads(int cycle) {
        readLimit = cycle;
    }

    /** Lignes lues dans la base depuis la création (proxy de coût, composante « données »). */
    public long rowsRead() {
        return rowsRead;
    }

    /** Dernier jour de la fenêtre j (coupure) pour un cours de longueur L ; +∞ pour la dernière fenêtre. */
    public static int cutDay(int length, int window) {
        return window >= WINDOWS ? Integer.MAX_VALUE : window * length / WINDOWS - 1;
    }

    /** Premier jour de la fenêtre j ; −∞ pour la première. */
    public static int firstDay(int length, int window) {
        return window <= 1 ? Integer.MIN_VALUE : (window - 1) * length / WINDOWS;
    }

    /** Inscriptions de la présentation vues à la fin de la fenêtre j (toutes celles de studentInfo). */
    public List<WindowInscription> of(String presentation, int window) throws SQLException {
        int asked = PRESENTATIONS.indexOf(presentation) * WINDOWS + window;
        if (asked > readLimit || asked > lastCycle()) {
            throw new IllegalStateException("lecture interdite : cycle " + asked + " au-delà de la limite " + Math.min(readLimit, lastCycle()));
        }
        String key = presentation + "#" + window;
        List<WindowInscription> cached = cache.get(key);
        if (cached != null) {
            return cached;
        }
        Raw r = raw(presentation);
        List<WindowInscription> out = new ArrayList<>();
        for (Student s : r.students()) {
            String k = s.module() + "_" + s.student();
            int lo = firstDay(s.length(), window);
            int cut = cutDay(s.length(), window);
            int[] clicks = new int[7];
            for (Map.Entry<Integer, Integer> e : r.clicksByDay().getOrDefault(k, new TreeMap<>()).entrySet()) {
                int d = e.getKey();
                int v = e.getValue();
                if (d >= 0 && d <= 6) {
                    clicks[0] += v;
                } else if (d >= 7 && d <= 13) {
                    clicks[1] += v;
                } else if (d >= 14 && d <= 20) {
                    clicks[2] += v;
                }
                if (d <= cut) {
                    clicks[3] += v;
                    clicks[4]++;
                    if (d >= lo) {
                        clicks[5] += v;
                        clicks[6]++;
                    }
                }
            }
            int assessmentsToCut = 0;
            int failedToCut = 0;
            int assessmentsInWindow = 0;
            int failedInWindow = 0;
            double sum = 0;
            int scored = 0;
            for (Submission sub : r.submissions().getOrDefault(k, List.of())) {
                if (sub.dateSubmitted() > cut) {
                    continue;
                }
                assessmentsToCut++;
                failedToCut += sub.failed() ? 1 : 0;
                if (sub.dateSubmitted() >= lo) {
                    assessmentsInWindow++;
                    failedInWindow += sub.failed() ? 1 : 0;
                }
                if (sub.score() != null) {
                    sum += sub.score();
                    scored++;
                }
            }
            Integer firstTma = firstTma(r, s, cut);
            Integer unreg = s.unregistration() != null && s.unregistration() <= cut ? s.unregistration() : null;
            Boolean next = window >= WINDOWS || unreg != null ? null : toFollow(r, s, window + 1);
            out.add(new WindowInscription(s.module(), presentation, s.student(), window, s.region(), s.education(),
                    s.imdBand(), s.ageBand(), s.previousAttempts(), s.credits(), s.disability(), s.length(), unreg,
                    clicks[0], clicks[1], clicks[2], clicks[3], clicks[4], clicks[5], clicks[6], assessmentsToCut,
                    failedToCut, scored == 0 ? Double.NaN : sum / scored, firstTma, assessmentsInWindow, failedInWindow,
                    window >= WINDOWS ? s.finalResult() : null, next));
        }
        List<WindowInscription> fixed = List.copyOf(out);
        cache.put(key, fixed);
        return fixed;
    }

    /** Soumissions de la présentation, par inscription (clé module_étudiant), pour l'ABox induite d'une fenêtre. */
    public Map<String, List<Submission>> submissions(String presentation) throws SQLException {
        return raw(presentation).submissions();
    }

    /** Longueur L de chaque module de la présentation. */
    public Map<String, Integer> lengths(String presentation) throws SQLException {
        return raw(presentation).lengths();
    }

    /** Score du premier TMA (échéance la plus précoce) s'il a été remis à la coupure. */
    private static Integer firstTma(Raw r, Student s, int cut) {
        Assessment first = null;
        for (Assessment a : r.assessments().getOrDefault(s.module(), List.of())) {
            if (a.type().equals("TMA") && (first == null || a.deadline() < first.deadline())) {
                first = a;
            }
        }
        if (first == null) {
            return null;
        }
        for (Submission sub : r.submissions().getOrDefault(s.module() + "_" + s.student(), List.of())) {
            if (sub.assessment() == first.id() && sub.dateSubmitted() <= cut) {
                return sub.score();
            }
        }
        return null;
    }

    /** Vérité à court terme de la fenêtre e pour une inscription encore inscrite au début de e. */
    private static boolean toFollow(Raw r, Student s, int e) {
        int lo = firstDay(s.length(), e);
        int hi = cutDay(s.length(), e);
        if (s.unregistration() != null && s.unregistration() >= lo && s.unregistration() <= hi) {
            return true;
        }
        Assessment next = null;
        for (Assessment a : r.assessments().getOrDefault(s.module(), List.of())) {
            if (a.deadline() >= lo && a.deadline() <= hi && (next == null || a.deadline() < next.deadline()
                    || a.deadline() == next.deadline() && a.id() < next.id())) {
                next = a;
            }
        }
        if (next == null) {
            return false;
        }
        for (Submission sub : r.submissions().getOrDefault(s.module() + "_" + s.student(), List.of())) {
            if (sub.assessment() == next.id()) {
                return sub.failed();
            }
        }
        return true;
    }

    private Raw raw(String presentation) throws SQLException {
        Raw cached = raw.get(presentation);
        if (cached != null) {
            return cached;
        }
        Map<String, Integer> lengths = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT code_module, module_presentation_length FROM courses WHERE code_presentation = ? ORDER BY code_module")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lengths.put(rs.getString(1), rs.getInt(2));
                    rowsRead++;
                }
            }
        }
        Map<String, List<Assessment>> assessments = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT id_assessment, code_module, assessment_type, "date" FROM assessments
                WHERE code_presentation = ? ORDER BY id_assessment""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String module = rs.getString(2);
                    int date = rs.getInt(4);
                    // Échéance absente (examens) : fin du cours.
                    int deadline = rs.wasNull() ? lengths.getOrDefault(module, Integer.MAX_VALUE) : date;
                    assessments.computeIfAbsent(module, m -> new ArrayList<>())
                            .add(new Assessment(rs.getInt(1), module, rs.getString(3), deadline));
                    rowsRead++;
                }
            }
        }
        Map<String, TreeMap<Integer, Integer>> clicks = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT code_module, id_student, "date", SUM(sum_click) FROM studentVle WHERE code_presentation = ?
                GROUP BY code_module, id_student, "date\"""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clicks.computeIfAbsent(rs.getString(1) + "_" + rs.getInt(2), k -> new TreeMap<>())
                            .put(rs.getInt(3), rs.getInt(4));
                    rowsRead++;
                }
            }
        }
        Map<String, List<Submission>> submissions = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT sa.id_assessment, a.code_module, sa.id_student, sa.date_submitted, sa.score
                FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
                WHERE a.code_presentation = ? ORDER BY sa.id_assessment, sa.id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int score = rs.getInt(5);
                    Integer s = rs.wasNull() ? null : score;
                    submissions.computeIfAbsent(rs.getString(2) + "_" + rs.getInt(3), k -> new ArrayList<>())
                            .add(new Submission(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4), s));
                    rowsRead++;
                }
            }
        }
        List<Student> students = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT si.code_module, si.id_student, si.region, si.highest_education, si.imd_band, si.age_band,
                  si.num_of_prev_attempts, si.studied_credits, si.disability, si.final_result, c.module_presentation_length,
                  r.date_registration, r.date_unregistration
                FROM studentInfo si
                JOIN courses c ON c.code_module = si.code_module AND c.code_presentation = si.code_presentation
                LEFT JOIN studentRegistration r ON r.code_module = si.code_module
                  AND r.code_presentation = si.code_presentation AND r.id_student = si.id_student
                WHERE si.code_presentation = ?
                ORDER BY si.code_module, si.id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int reg = rs.getInt(12);
                    Integer registration = rs.wasNull() ? null : reg;
                    int unreg = rs.getInt(13);
                    Integer unregistration = rs.wasNull() ? null : unreg;
                    students.add(new Student(rs.getString(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                            rs.getString(5), rs.getString(6), rs.getInt(7), rs.getInt(8), "Y".equals(rs.getString(9)),
                            rs.getString(10), rs.getInt(11), registration, unregistration));
                    rowsRead++;
                }
            }
        }
        Raw r = new Raw(List.copyOf(students), clicks, submissions, assessments, lengths);
        raw.put(presentation, r);
        return r;
    }
}
