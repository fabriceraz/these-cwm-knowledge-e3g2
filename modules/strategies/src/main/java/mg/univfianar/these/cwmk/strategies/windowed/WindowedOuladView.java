package mg.univfianar.these.cwmk.strategies.windowed;

import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Vue d'une présentation coupée à la fin d'une fenêtre, sous la forme des inscriptions d'E2, pour exécuter s2 (TANE)
 * et s3 (profilage) d'E2 sans les modifier : les champs « …Mid » d'E2 reçoivent les valeurs à la coupure ; le résultat
 * final vaut « ? » tant qu'il n'est pas connu (avant la dernière fenêtre). s2 et s3 n'utilisent pas le résultat final
 * en E3 (config/strategies-e3.json : final_result retiré des colonnes de s2).
 */
public final class WindowedOuladView extends OuladFeatures {

    public static final String UNKNOWN = "?";

    private final WindowFeatures data;
    private final int window;
    private final String presentation;

    public WindowedOuladView(Connection c, WindowFeatures data, String presentation, int window) {
        super(c);
        this.data = data;
        this.presentation = presentation;
        this.window = window;
    }

    @Override
    public List<Inscription> of(String p) throws SQLException {
        if (!p.equals(presentation)) {
            throw new IllegalArgumentException("vue de " + presentation + " seulement (règle 11) : " + p);
        }
        return data.of(presentation, window).stream().map(WindowedOuladView::toE2).toList();
    }

    static Inscription toE2(WindowInscription i) {
        return new Inscription(i.module(), i.presentation(), i.student(), i.finalResult() == null ? UNKNOWN : i.finalResult(),
                i.region(), i.education(), i.imdBand(), i.ageBand(), i.previousAttempts(), i.credits(), i.disability(),
                i.length(), i.unregistration(), i.clicksWeek1(), i.clicksWeek2(), i.clicksWeek3(), i.clicksToCut(),
                i.activeDaysToCut(), i.assessmentsToCut(), i.failedToCut(), i.averageScoreToCut(), i.firstTmaScore());
    }
}
