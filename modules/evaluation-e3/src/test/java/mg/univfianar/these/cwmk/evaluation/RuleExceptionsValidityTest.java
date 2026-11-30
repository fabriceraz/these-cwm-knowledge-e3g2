package mg.univfianar.these.cwmk.evaluation;

import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import mg.univfianar.these.cwmk.strategies.Quality;
import mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * D5-24 (E-16) : dans l'évaluateur commun à Q4, Q4v et à la validité différée du lot V (C6-7), une règle à exceptions (C5-11) est
 * jugée comme une règle — précision ≥ seuil de validité sur la fenêtre, avec le décompte du lot D et de Q6r (C5-13) — et non comme
 * une statistique (D3-20). Le test échoue si le descripteur {@code regle:} est classé en statistique, si la conclusion « sans suivi »
 * est inversée, ou si le seuil n'est pas inclusif.
 */
@Tag("c5-11")
@Tag("c5-13")
@Tag("c6-7")
class RuleExceptionsValidityTest {

    private static final double THRESHOLD = 0.66;

    /** Inscription étiquetée, active ou non dans la fenêtre, à suivre ou non à la fenêtre suivante (null : non étiquetée). */
    private static WindowInscription inscription(int student, boolean active, Boolean toFollow) {
        return new WindowInscription("AAA", "2013J", student, 1, "Region", "A Level", "50-60%", "0-35", 0, 60, false, 240, null,
                0, 0, 0, 0, 0, active ? 10 : 0, active ? 3 : 0, 0, 0, Double.NaN, null, 0, 0, "Pass", toFollow);
    }

    /** {@code total} inscriptions étiquetées, dont les {@code toFollow} premières à suivre, plus une non étiquetée. */
    private static List<WindowInscription> sample(boolean active, int total, int toFollow) {
        List<WindowInscription> out = new ArrayList<>();
        for (int s = 0; s < total; s++) {
            out.add(inscription(s, active, s < toFollow));
        }
        out.add(inscription(total, active, null));
        return out;
    }

    private static KnowledgeObject object(String id, Statistic statistic) throws Exception {
        Candidate c = new Candidate(id, "s1a", Family.STATISTICAL, Level.METADATA, Set.of(), statistic, 0.99, Set.of(), Set.of());
        Constructor<KnowledgeObject> ctor = KnowledgeObject.class.getDeclaredConstructor(Candidate.class, int.class, EObject.class,
                List.class, EObject.class);
        ctor.setAccessible(true);
        return ctor.newInstance(c, 5, null, List.of(), null);
    }

    @Test
    void ruleDescriptorIsJudgedAsARule() throws Exception {
        KnowledgeObject rule = object("s1a-4-4", new Statistic(S1WindowedRules.RULE_PREFIX + "ActiviteReguliere=>PreditSansSuivi",
                "correlation", 0.78, 1217, List.of()));
        KnowledgeObject selectivity = object("s2-1-1", new Statistic("selectivite:studentInfo.final_result=Withdrawn",
                "selectivity", 0.31, 5000, List.of()));
        assertEquals(ValidityEvaluator.Kind.RULE_EXCEPTIONS, ValidityEvaluator.kind(rule), "règle à exceptions : jugée comme une règle");
        assertEquals(ValidityEvaluator.Kind.STATISTIC, ValidityEvaluator.kind(selectivity), "autres descripteurs : D3-20 inchangé");
    }

    @Test
    void precisionAboveTheThresholdIsValidWhateverTheEstimate() {
        // 100 inscriptions inactives étiquetées, dont 32 à suivre : « inactif ⇒ sans suivi » est juste 68 fois sur 100. Confirmée à
        // 0,78, sa confiance a bougé de plus de 0,05 : invalide pour le jugement statistique, valide pour le jugement « règle ».
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantInactif=>PreditSansSuivi";
        assertTrue(ValidityEvaluator.ruleWithExceptions(quantity, sample(false, 100, 32), THRESHOLD));
    }

    @Test
    void falseRuleIsInvalid() {
        // 100 inscriptions actives étiquetées, dont 40 à suivre : « actif ⇒ à risque » est juste 40 fois sur 100.
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantActif=>PreditARisque";
        assertFalse(ValidityEvaluator.ruleWithExceptions(quantity, sample(true, 100, 40), THRESHOLD));
    }

    @Test
    void conclusionWithoutFollowUpIsNotInverted() {
        // 100 inscriptions inactives, dont 10 à suivre : « sans suivi » juste 90 fois, « à risque » juste 10 fois.
        List<WindowInscription> labelled = sample(false, 100, 10);
        assertTrue(ValidityEvaluator.ruleWithExceptions(S1WindowedRules.RULE_PREFIX + "EtudiantInactif=>PreditSansSuivi", labelled,
                THRESHOLD));
        assertFalse(ValidityEvaluator.ruleWithExceptions(S1WindowedRules.RULE_PREFIX + "EtudiantInactif=>PreditARisque", labelled,
                THRESHOLD));
    }

    @Test
    void thresholdIsInclusive() {
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantActif=>PreditARisque";
        assertTrue(ValidityEvaluator.ruleWithExceptions(quantity, sample(true, 100, 66), THRESHOLD), "66 sur 100 : valide");
        assertFalse(ValidityEvaluator.ruleWithExceptions(quantity, sample(true, 100, 65), THRESHOLD), "65 sur 100 : invalide");
    }

    @Test
    void windowWithoutCoveredInscriptionIsNotEvaluable() {
        // La règle porte sur les inscriptions actives ; la fenêtre n'en a aucune, et l'inscription non étiquetée ne compte pas.
        assertNull(ValidityEvaluator.ruleWithExceptions(S1WindowedRules.RULE_PREFIX + "EtudiantActif=>PreditARisque",
                sample(false, 50, 10), THRESHOLD));
        assertNull(ValidityEvaluator.ruleWithExceptions(S1WindowedRules.RULE_PREFIX + "EtudiantActif=>PreditARisque",
                List.of(inscription(0, true, null)), THRESHOLD));
    }

    @Test
    void lotDIsStricterThanQ4NearTheThreshold() {
        // Asymétrie retenue (D5-24) : 828 justes sur 1 217 (0,680), comme s1a-4-4 au troisième essai à blanc. Q4 la juge valide sur la
        // fenêtre (précision ≥ 0,66), le lot D l'invalide (borne de Wilson < 0,66).
        String quantity = S1WindowedRules.RULE_PREFIX + "EtudiantInactif=>PreditSansSuivi";
        List<WindowInscription> labelled = sample(false, 1217, 1217 - 828);
        int[] h = S1WindowedRules.hits(labelled, S1WindowedRules.coverage(quantity), S1WindowedRules.ruleRisk(quantity));
        assertEquals(1217, h[0]);
        assertEquals(828, h[1]);
        assertTrue(ValidityEvaluator.ruleWithExceptions(quantity, labelled, THRESHOLD));
        assertTrue(Quality.wilson((double) h[1] / h[0], h[0]) < THRESHOLD);
    }
}
