package mg.univfianar.these.cwmk.owlio;

import org.semanticweb.owl.explanation.api.ExplanationGeneratorFactory;
import org.semanticweb.owl.explanation.impl.blackbox.Configuration;
import org.semanticweb.owl.explanation.impl.blackbox.DivideAndConquerContractionStrategy;
import org.semanticweb.owl.explanation.impl.blackbox.InitialEntailmentCheckStrategy;
import org.semanticweb.owl.explanation.impl.blackbox.StructuralTypePriorityExpansionStrategy;
import org.semanticweb.owl.explanation.impl.blackbox.checker.BlackBoxExplanationGeneratorFactory;
import org.semanticweb.owl.explanation.impl.blackbox.checker.SatisfiabilityEntailmentCheckerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;

/**
 * Fabrique de générateurs de justifications (owlexplanation, boîte noire).
 *
 * {@code ExplanationManager.createExplanationGeneratorFactory} de la version 5.0.0
 * laisse la stratégie de vérification initiale à null (NullPointerException dans
 * {@code StructuralTypePriorityExpansionStrategy}) : la configuration est donc
 * construite explicitement, avec les stratégies par défaut de la bibliothèque.
 */
public final class Justifications {

    private Justifications() {
    }

    public static ExplanationGeneratorFactory<OWLAxiom> factory(OWLReasonerFactory reasonerFactory) {
        Configuration<OWLAxiom> configuration = new Configuration<>(
                new SatisfiabilityEntailmentCheckerFactory(reasonerFactory, OWLManager::createOWLOntologyManager),
                new StructuralTypePriorityExpansionStrategy<>(InitialEntailmentCheckStrategy.PERFORM,
                        OWLManager::createOWLOntologyManager),
                new DivideAndConquerContractionStrategy<>(),
                OWLManager::createOWLOntologyManager);
        return new BlackBoxExplanationGeneratorFactory<>(configuration);
    }
}
