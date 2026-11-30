package mg.univfianar.these.cwmk.owlio;

import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.io.FileDocumentSource;
import org.semanticweb.owlapi.model.MissingImportHandlingStrategy;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyLoaderConfiguration;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Chargement d'ontologies depuis des fichiers locaux, sans accès réseau (règle 6) :
 * les imports manquants sont ignorés silencieusement plutôt que téléchargés.
 */
public final class OntologyFiles {

    private OntologyFiles() {
    }

    public static OWLOntology load(OWLOntologyManager manager, Path file) throws OWLOntologyCreationException {
        Objects.requireNonNull(manager, "manager must not be null");
        Objects.requireNonNull(file, "file must not be null");
        OWLOntologyLoaderConfiguration config = new OWLOntologyLoaderConfiguration()
                .setMissingImportHandlingStrategy(MissingImportHandlingStrategy.SILENT)
                .setStrict(true);
        return manager.loadOntologyFromOntologyDocument(new FileDocumentSource(file.toFile()), config);
    }

    public static OWLOntology load(Path file) throws OWLOntologyCreationException {
        return load(OWLManager.createOWLOntologyManager(), file);
    }
}
