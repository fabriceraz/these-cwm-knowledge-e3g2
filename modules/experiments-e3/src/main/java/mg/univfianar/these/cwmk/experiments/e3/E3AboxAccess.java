package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.scenarios.ScenarioGenerator;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

/**
 * Relecture de l'ABox induite d'un cycle, pour J3 sur un conflit avec les données (exception de la règle 23, D4-12). S0 et S4
 * partagent les données d'une même graine ; les bases lues sont les copies de cwmk-e4 (règle 21). Rien n'est écrit.
 */
public final class E3AboxAccess implements AutoCloseable {

    private final Connection connection;
    private final E3Abox abox;
    private final List<Cycle> cycles;

    private E3AboxAccess(Connection connection, E3Abox abox, List<Cycle> cycles) {
        this.connection = connection;
        this.abox = abox;
        this.cycles = cycles;
    }

    /** Données de S4 (graine 0, seule graine de données de ce scénario) sous {@code %LOCALAPPDATA%/cwmk-e4}. */
    public static E3AboxAccess openS4(Path root) throws Exception {
        JsonNode sc = E3Run.governanceConfig(root).path("scenario");
        ScenarioGenerator.Params p = new ScenarioGenerator.Params("S4", sc.path("cStar").asInt(), sc.path("rampe").asInt(),
                sc.path("extensionnelle").asDouble(), sc.path("bruit").asDouble(), sc.path("contradictions").asDouble());
        Path home = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-e4");
        Path data = ScenarioGenerator.dataDirectory(root.resolve("data/oulad"), home.resolve("data"), p, 0);
        OuladDatabase.Loaded loaded = OuladDatabase.openFull(home.resolve("h2").resolve("S4-g0-w1"), data);
        Connection c = loaded.connection();
        WindowFeatures features = new WindowFeatures(c);
        return new E3AboxAccess(c, new E3Abox(c, features, E3Abox.readRefused(data.resolve(ScenarioGenerator.REFUSED))),
                WindowFeatures.cycles());
    }

    /** A_{D_t} du cycle t. */
    public Set<OWLAxiom> abox(int t) throws SQLException {
        return abox.of(cycles.get(t - 1));
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
