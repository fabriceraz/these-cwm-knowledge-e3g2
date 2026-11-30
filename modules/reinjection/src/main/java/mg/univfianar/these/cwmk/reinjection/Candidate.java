package mg.univfianar.these.cwmk.reinjection;

import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.Set;

/**
 * Connaissance candidate produite par une stratégie (définition 5.8) : un service d'apprentissage ne produit que
 * des candidats ; seul le service de réinjection modifie le référentiel (section 5.4.7, règle 9).
 *
 * @param content         axiomes (vide pour un candidat statistique)
 * @param statistic       contenu statistique, ou null
 * @param quality         q ∈ [0, 1] (définition 5.4)
 * @param background      identifiants des objets de connaissance acquise utilisés comme connaissance de fond
 *                        par l'exécution qui a produit le candidat (règle d'indépendance, section 5.5.3)
 * @param loadConstraints contraintes appliquées au chargement des données d'apprentissage (section 5.6.3) :
 *                        un candidat qui leur est équivalent n'est pas une observation indépendante
 */
public record Candidate(String id, String strategy, Family family, Level level, Set<OWLAxiom> content,
                        Statistic statistic, double quality, Set<String> background, Set<OWLAxiom> loadConstraints,
                        Proposal proposal) {

    public Candidate(String id, String strategy, Family family, Level level, Set<OWLAxiom> content, Statistic statistic,
                     double quality, Set<String> background, Set<OWLAxiom> loadConstraints) {
        this(id, strategy, family, level, content, statistic, quality, background, loadConstraints, null);
    }

    public Candidate {
        content = Set.copyOf(content);
        background = Set.copyOf(background);
        loadConstraints = Set.copyOf(loadConstraints);
        if (quality < 0 || quality > 1) {
            throw new IllegalArgumentException("quality must be in [0, 1]: " + quality);
        }
        if ((statistic == null) == (family == Family.STATISTICAL)) {
            throw new IllegalArgumentException("a statistic is required exactly for the statistical family");
        }
        if ((proposal == null) == (family == Family.CORRESPONDENCE)) {
            throw new IllegalArgumentException("a proposal is required exactly for the correspondence family");
        }
    }

    public static Candidate logical(String id, String strategy, Family family, Level level, Set<OWLAxiom> content,
                                    double quality) {
        return new Candidate(id, strategy, family, level, content, null, quality, Set.of(), Set.of());
    }

    public Candidate withProvenance(Set<String> newBackground, Set<OWLAxiom> newLoadConstraints) {
        return new Candidate(id, strategy, family, level, content, statistic, quality, newBackground, newLoadConstraints,
                proposal);
    }

    public boolean isStatistical() {
        return statistic != null;
    }
}
