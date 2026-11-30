package mg.univfianar.these.cwmk.strategies;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lecture des données d'OULAD d'une présentation, inscription par inscription (identité : module, présentation,
 * étudiant ; D-37), pour les stratégies : attributs de studentInfo, clics des semaines 1 à 3 et jusqu'à la
 * mi-présentation (jour {@code module_presentation_length / 2}, spec/oulad-mapping.md), évaluations rendues jusqu'à
 * la mi-présentation, score du premier TMA. Lecture seule ; mise en cache par présentation.
 *
 * <p>Non finale depuis E3 : la vue par fenêtres d'E3 (strategies.windowed.WindowedOuladView) redéfinit {@link #of}
 * pour faire lire à s2 et s3 les inscriptions coupées à la fin d'une fenêtre. Comportement d'E2 inchangé.
 */
public class OuladFeatures {

    /** Une inscription et ses caractéristiques. */
    public record Inscription(String module, String presentation, int student, String finalResult, String region,
                              String education, String imdBand, String ageBand, int previousAttempts, int credits,
                              boolean disability, int length, Integer unregistration, int clicksWeek1, int clicksWeek2,
                              int clicksWeek3, int clicksMid, int activeDaysMid, int assessmentsMid, int failedMid,
                              double averageScoreMid, Integer firstTmaScore) {

        /** Vérité terrain d'I4b et cible de s4 et s6 : résultat final Fail ou Withdrawn. */
        public boolean atRisk() {
            return finalResult.equals("Fail") || finalResult.equals("Withdrawn");
        }

        public boolean activeMid() {
            return clicksMid > 0;
        }

        public boolean unregisteredBeforeMid() {
            return unregistration != null && unregistration <= length / 2;
        }

        public String key() {
            return module + "_" + presentation + "_" + student;
        }
    }

    private final Connection c;
    private final Map<String, List<Inscription>> cache = new HashMap<>();

    public OuladFeatures(Connection c) {
        this.c = c;
    }

    public Connection connection() {
        return c;
    }

    public List<Inscription> of(String presentation) throws SQLException {
        List<Inscription> cached = cache.get(presentation);
        if (cached != null) {
            return cached;
        }
        Map<String, int[]> clicks = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT sv.code_module, sv.id_student,
                  SUM(CASE WHEN sv."date" BETWEEN 0 AND 6 THEN sv.sum_click ELSE 0 END),
                  SUM(CASE WHEN sv."date" BETWEEN 7 AND 13 THEN sv.sum_click ELSE 0 END),
                  SUM(CASE WHEN sv."date" BETWEEN 14 AND 20 THEN sv.sum_click ELSE 0 END),
                  SUM(CASE WHEN sv."date" <= c.module_presentation_length / 2 THEN sv.sum_click ELSE 0 END),
                  COUNT(DISTINCT CASE WHEN sv."date" <= c.module_presentation_length / 2 THEN sv."date" END)
                FROM studentVle sv JOIN courses c ON c.code_module = sv.code_module AND c.code_presentation = sv.code_presentation
                WHERE sv.code_presentation = ?
                GROUP BY sv.code_module, sv.id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clicks.put(rs.getString(1) + "_" + rs.getInt(2),
                            new int[] {rs.getInt(3), rs.getInt(4), rs.getInt(5), rs.getInt(6), rs.getInt(7)});
                }
            }
        }
        Map<String, double[]> assessments = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT a.code_module, sa.id_student,
                  COUNT(CASE WHEN sa.date_submitted <= c.module_presentation_length / 2 THEN 1 END),
                  COUNT(CASE WHEN sa.date_submitted <= c.module_presentation_length / 2 AND sa.score < 40 THEN 1 END),
                  AVG(CASE WHEN sa.date_submitted <= c.module_presentation_length / 2 THEN CAST(sa.score AS DOUBLE) END)
                FROM studentAssessment sa
                JOIN assessments a ON a.id_assessment = sa.id_assessment
                JOIN courses c ON c.code_module = a.code_module AND c.code_presentation = a.code_presentation
                WHERE a.code_presentation = ?
                GROUP BY a.code_module, sa.id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double avg = rs.getDouble(5);
                    assessments.put(rs.getString(1) + "_" + rs.getInt(2),
                            new double[] {rs.getInt(3), rs.getInt(4), rs.wasNull() ? Double.NaN : avg});
                }
            }
        }
        Map<String, Integer> firstTma = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT a.code_module, sa.id_student, sa.score
                FROM studentAssessment sa JOIN assessments a ON a.id_assessment = sa.id_assessment
                WHERE a.code_presentation = ? AND a.assessment_type = 'TMA' AND a."date" = (
                  SELECT MIN(a2."date") FROM assessments a2
                  WHERE a2.code_module = a.code_module AND a2.code_presentation = a.code_presentation
                    AND a2.assessment_type = 'TMA')""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int score = rs.getInt(3);
                    if (!rs.wasNull()) {
                        firstTma.put(rs.getString(1) + "_" + rs.getInt(2), score);
                    }
                }
            }
        }
        List<Inscription> out = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT si.code_module, si.id_student, si.final_result, si.region, si.highest_education, si.imd_band,
                  si.age_band, si.num_of_prev_attempts, si.studied_credits, si.disability, c.module_presentation_length,
                  r.date_unregistration
                FROM studentInfo si
                JOIN courses c ON c.code_module = si.code_module AND c.code_presentation = si.code_presentation
                LEFT JOIN studentRegistration r ON r.code_module = si.code_module
                  AND r.code_presentation = si.code_presentation AND r.id_student = si.id_student
                WHERE si.code_presentation = ?
                ORDER BY si.code_module, si.id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String module = rs.getString(1);
                    int student = rs.getInt(2);
                    String k = module + "_" + student;
                    int[] cl = clicks.getOrDefault(k, new int[5]);
                    double[] as = assessments.getOrDefault(k, new double[] {0, 0, Double.NaN});
                    int unreg = rs.getInt(12);
                    Integer unregistration = rs.wasNull() ? null : unreg;
                    out.add(new Inscription(module, presentation, student, rs.getString(3), rs.getString(4), rs.getString(5),
                            rs.getString(6), rs.getString(7), rs.getInt(8), rs.getInt(9), "Y".equals(rs.getString(10)),
                            rs.getInt(11), unregistration, cl[0], cl[1], cl[2], cl[3], cl[4], (int) as[0], (int) as[1], as[2],
                            firstTma.get(k)));
                }
            }
        }
        List<Inscription> fixed = List.copyOf(out);
        cache.put(presentation, fixed);
        return fixed;
    }

    /** Lignes de la table Module (dimension Module : module, programme, domaine) des modules présents. */
    public List<List<String>> moduleHierarchy(List<String> presentations) throws SQLException {
        Map<String, List<String>> rows = new LinkedHashMap<>();
        String in = String.join(", ", presentations.stream().map(p -> "'" + p.replace("'", "''") + "'").toList());
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT DISTINCT m.code_module, m.programme, m.domaine FROM Module m JOIN courses c ON c.code_module = m.code_module"
                        + " WHERE c.code_presentation IN (" + in + ") ORDER BY m.code_module");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.put(rs.getString(1), List.of(rs.getString(1), rs.getString(2), rs.getString(3)));
            }
        }
        return new ArrayList<>(rows.values());
    }
}
