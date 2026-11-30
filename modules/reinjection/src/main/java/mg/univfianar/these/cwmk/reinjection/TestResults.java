package mg.univfianar.these.cwmk.reinjection;

import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.List;
import java.util.Set;

/**
 * Résultat des tests de la définition 5.4 sur un candidat.
 *
 * @param v1e           compatibilité avec le domaine O^e
 * @param v1            compatibilité avec l'ontologie active O^act
 * @param v2            compatibilité avec les données : si O^act ∪ A_D est cohérente, O^act ∪ c ∪ A_D l'est
 * @param v3            nouveauté : O^act ⊭ c
 * @param justification axiomes d'une justification du premier test en échec ((V1e), puis (V1), puis (V2)), vide sinon
 * @param conflicting   identifiants des objets acquis présents dans la justification d'un échec de (V1)
 * @param disagreement  vrai si HermiT et Openllet ont divergé sur l'une des questions posées (comptée à part)
 * @param v2e           (V2e) de C5-9 : si O^e ∪ A_D est cohérente, O^e ∪ c ∪ A_D l'est ; égal à v2 hors du lot C
 */
public record TestResults(boolean v1e, boolean v1, boolean v2, boolean v3, List<OWLAxiom> justification,
                          Set<String> conflicting, boolean disagreement, boolean v2e) {

    public TestResults {
        justification = List.copyOf(justification);
        conflicting = Set.copyOf(conflicting);
    }

    public TestResults(boolean v1e, boolean v1, boolean v2, boolean v3, List<OWLAxiom> justification, Set<String> conflicting,
                       boolean disagreement) {
        this(v1e, v1, v2, v3, justification, conflicting, disagreement, v2);
    }

    /** Candidat statistique : (V1e), (V1) et (V2) satisfaits par définition (définition 5.4). */
    public static TestResults statistical(boolean novel) {
        return new TestResults(true, true, true, novel, List.of(), Set.of(), false);
    }
}
