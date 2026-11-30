package mg.univfianar.these.cwmk.strategies.windowed;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Stratégie du catalogue d'E3 (spec/catalogue-strategies.md) sur les cycles par fenêtres : comme une stratégie d'E2
 * (définition 5.8), elle ne produit que des candidats et n'écrit jamais dans le référentiel (règle 9). Une variante de
 * paramètres est une autre stratégie (section 6.3.2) : {@link #id()} est l'identifiant du catalogue (s1a, s4b, …).
 */
public interface WindowedStrategy {

    String id();

    List<Candidate> run(Context ctx) throws Exception;

    /** Lignes de caractéristiques lues par la dernière exécution (proxy de coût, composante « données »). */
    long rowsUsed();

    /**
     * @param cycle      cycle t = (présentation, fenêtre)
     * @param data       données par fenêtres (lecture seule)
     * @param repository référentiel, en lecture
     * @param expert     O^e
     * @param params     paramètres de la variante (config/strategies-e3.json)
     * @param seed       graine de l'exécution (journalisée)
     * @param activeRules lot B : règles confirmées lues dans O^act, par identifiant d'objet, évaluées sur une inscription (C5-7)
     */
    record Context(Cycle cycle, WindowFeatures data, Repository repository, Set<OWLAxiom> expert, JsonNode params,
                   long seed, java.util.Map<String, java.util.function.Predicate<WindowInscription>> activeRules) {

        public Context(Cycle cycle, WindowFeatures data, Repository repository, Set<OWLAxiom> expert, JsonNode params,
                       long seed) {
            this(cycle, data, repository, expert, params, seed, java.util.Map.of());
        }

        /**
         * Exemples étiquetés disponibles au cycle t (règle 11) : les inscriptions vues à la fin d'une fenêtre j′, avec la
         * vérité à court terme de j′ + 1, pour toutes les fenêtres j′ telles que le cycle de j′ + 1 est ≤ t (fenêtres
         * suivantes entièrement observées), présentations antérieures comprises.
         */
        public List<WindowInscription> labelled() throws SQLException {
            List<WindowInscription> out = new ArrayList<>();
            for (Cycle c : WindowFeatures.cycles()) {
                if (c.t() >= cycle.t() || c.lastWindow()) {
                    continue;
                }
                for (WindowInscription i : data.of(c.presentation(), c.window())) {
                    if (i.toFollowNext() != null) {
                        out.add(i);
                    }
                }
            }
            return out;
        }

        /** Inscriptions de la présentation du cycle, vues à la fin de sa fenêtre et encore inscrites. */
        public List<WindowInscription> current() throws SQLException {
            return data.of(cycle.presentation(), cycle.window()).stream().filter(WindowInscription::registeredAtCut).toList();
        }
    }
}
