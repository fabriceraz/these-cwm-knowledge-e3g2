package mg.univfianar.these.cwmk.experiments.e3;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * D5-57 (lot 3, D1) : l'option g2.q6uConditions fait lire à G2Q6uSets d'autres conditions que celles de la campagne gelée, par le même
 * calcul, et écrit alors dans un autre fichier. Sans l'option, les conditions et le nom de la sortie sont ceux d'avant : la sortie
 * gelée (results/G2/&lt;campagne&gt;-Q6u-ensembles.json) n'est jamais réécrite par une analyse ajoutée.
 */
@Tag("d5-57")
class G2Q6uSetsTest {

    @Test
    void sansOptionRienNeChange() {
        assertEquals(List.of("C0", "C2", "C2v1", "AA"), G2Q6uSets.conditions(null));
        assertEquals(List.of("C0", "C2", "C2v1", "AA"), G2Q6uSets.conditions(" "));
        assertEquals("E2G2v2-Q6u-ensembles.json", G2Q6uSets.outputName("E2G2v2", G2Q6uSets.conditions(null)));
    }

    @Test
    void autresConditionsDansUnAutreFichier() {
        List<String> c1 = G2Q6uSets.conditions("C1");
        assertEquals(List.of("C1"), c1);
        assertEquals("E2G2v2-Q6u-ensembles-C1.json", G2Q6uSets.outputName("E2G2v2", c1));
        assertEquals("E2G2v2-S0-Q6u-ensembles-C1-C0.json", G2Q6uSets.outputName("E2G2v2-S0", G2Q6uSets.conditions("C1, C0")));
    }

    @Test
    void conditionIllisibleOuRepetee() {
        assertThrows(IllegalArgumentException.class, () -> G2Q6uSets.conditions("C1,C1"));
        assertThrows(IllegalArgumentException.class, () -> G2Q6uSets.conditions("C1,"));
        assertThrows(IllegalArgumentException.class, () -> G2Q6uSets.conditions("C1/../x"));
    }
}
