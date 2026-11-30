package mg.univfianar.these.cwmk.strategies.windowed;

import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D5-23 : validité différée et Q6r des règles à exceptions (C5-13, S9), et doublons de couverture sous le lot R (C5-11). Montre que
 * K2-règles et le lot D peuvent échouer sur un descripteur construit faux (essai à blanc, S11, point 3).
 */
@Tag("c5-11")
@Tag("c5-13")
class S1RuleValidityTest {

    /** Inscription étiquetée, active ou non dans la fenêtre, à suivre ou non à la fenêtre suivante (null : non étiquetée). */
    private static WindowInscription inscription(int student, boolean active, Boolean toFollow) {
        return new WindowInscription("AAA", "2013J", student, 1, "Region", "A Level", "50-60%", "0-35", 0, 60, false, 240, null,
                0, 0, 0, 0, 0, active ? 10 : 0, active ? 3 : 0, 0, 0, Double.NaN, null, 0, 0, "Pass", toFollow);
    }

    private static List<WindowInscription> sample(boolean active, int total, int toFollow) {
        List<WindowInscription> out = new ArrayList<>();
        for (int s = 0; s < total; s++) {
            out.add(inscription(s, active, s < toFollow));
        }
        out.add(inscription(total, active, null));
        return out;
    }

    @Test
    void falseDescriptorFallsUnderTheValidityThreshold() {
        // 100 inscriptions actives étiquetées, dont 40 à suivre : « actif ⇒ à risque » est juste 40 fois sur 100.
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantActif=>PreditARisque";
        int[] h = S1WindowedRules.hits(sample(true, 100, 40), S1WindowedRules.coverage(quantity),
                S1WindowedRules.ruleConsequent(quantity).equals("PreditARisque"));
        assertEquals(100, h[0], "l'inscription non étiquetée est ignorée");
        assertEquals(40, h[1]);
        assertTrue(Quality.wilson((double) h[1] / h[0], h[0]) < 0.66, "invalidée par le lot D, Q6r sous 0,66");
    }

    @Test
    void validDescriptorStaysAboveTheValidityThreshold() {
        // 100 inscriptions inactives, dont 10 à suivre : « inactif ⇒ sans suivi » est juste 90 fois sur 100.
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantInactif=>PreditSansSuivi";
        int[] h = S1WindowedRules.hits(sample(false, 100, 10), S1WindowedRules.coverage(quantity),
                S1WindowedRules.ruleConsequent(quantity).equals("PreditARisque"));
        assertEquals(100, h[0]);
        assertEquals(90, h[1]);
        assertTrue(Quality.wilson((double) h[1] / h[0], h[0]) >= 0.66);
    }

    @Test
    void rulesWithTheSameCoverageAreDuplicates() {
        // Items : 0 = ActiviteReguliere, 1 = EtudiantActif, 2 = EtudiantInactif, 5 et 6 = conséquents. 0 n'apparaît qu'avec 1.
        int[][] transactions = {{0, 1, 5}, {0, 1, 6}, {2, 5}, {0, 1, 5}, {1, 6}};
        assertEquals(S1WindowedRules.coveredRows(transactions, new int[] {0}),
                S1WindowedRules.coveredRows(transactions, new int[] {0, 1}), "ActiviteReguliere ∧ EtudiantActif : doublon");
        assertNotEquals(S1WindowedRules.coveredRows(transactions, new int[] {0}),
                S1WindowedRules.coveredRows(transactions, new int[] {1}), "EtudiantActif couvre une inscription de plus");
    }
}
