package mg.univfianar.these.cwmk.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Repository;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.List;
import java.util.Set;

/**
 * Stratégie d'apprentissage s = ⟨A, P, C, I⟩ (définition 5.8, tableau 5.7), réalisée comme service d'exécution
 * (section 5.4.7) : elle lit le référentiel et les données et rend des candidats ; elle n'écrit jamais dans le
 * référentiel (règle 9, P-porte).
 */
public interface Strategy {

    /** Identifiant du tableau 5.7 (s1 … s6). */
    String id();

    /**
     * Candidats du cycle {@code ctx.cycle()}, appris sur les données des cycles ≤ t seulement (règle 11).
     */
    List<Candidate> run(Context ctx) throws Exception;

    /**
     * Contexte d'une exécution.
     *
     * @param cycle         cycle t (1…4)
     * @param presentations présentations des cycles 1…t
     * @param next          présentation du cycle t + 1 (s6 y prédit à mi-présentation), ou null au dernier cycle
     * @param data          données d'OULAD (lecture seule)
     * @param repository    référentiel, en lecture
     * @param expert        O^e
     * @param params        paramètres P de la stratégie (config/strategies.json)
     * @param seed          graine de l'exécution (journalisée)
     */
    record Context(int cycle, List<String> presentations, String next, OuladFeatures data, Repository repository,
                   Set<OWLAxiom> expert, JsonNode params, long seed) {

        public String presentation() {
            return presentations.get(presentations.size() - 1);
        }
    }
}
