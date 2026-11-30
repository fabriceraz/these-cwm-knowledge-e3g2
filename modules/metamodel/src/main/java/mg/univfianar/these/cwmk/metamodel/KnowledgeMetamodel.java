package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Le métamodèle de la couche Knowledge : fichier models/knowledge/knowledge.ecore,
 * produit par {@link KnowledgeMetamodelBuilder} (outil {@link #main}) et chargé
 * avec le CWM qu'il référence.
 */
public final class KnowledgeMetamodel {

    public static final String KNOWLEDGE_ECORE = "models/knowledge/knowledge.ecore";

    /** Le CWM d'origine et les cinq paquetages de la couche, chargés dans un même ResourceSet. */
    public record Layer(EPackage cwm, List<EPackage> knowledge, MetamodelLoader loader) {

        public EPackage knowledgePackage(String name) {
            return knowledge.stream().filter(p -> p.getName().equals(name)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No Knowledge package " + name));
        }
    }

    private KnowledgeMetamodel() {
    }

    public static Path file() {
        return ProjectRoot.locate().resolve(KNOWLEDGE_ECORE);
    }

    /** Charge le CWM puis models/knowledge/knowledge.ecore, dont les renvois au CWM visent les mêmes objets. */
    public static Layer load() {
        MetamodelLoader loader = new MetamodelLoader();
        EPackage cwm = loader.loadCwm();
        List<EPackage> knowledge = loader.loadAll(file());
        return new Layer(cwm, knowledge, loader);
    }

    /** Sérialisation canonique (UTF-8, fins de ligne LF, renvois relatifs au CWM) de la couche construite. */
    public static byte[] generate() {
        MetamodelLoader loader = new MetamodelLoader();
        EPackage cwm = loader.loadCwm();
        List<EPackage> packages = new KnowledgeMetamodelBuilder(cwm).build();
        Path target = file().toAbsolutePath().normalize();
        Resource resource = loader.getResourceSet().createResource(URI.createFileURI(target.toString()));
        resource.getContents().addAll(packages);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            resource.save(out, Map.of(
                    XMLResource.OPTION_ENCODING, "UTF-8",
                    XMLResource.OPTION_LINE_DELIMITER, "\n"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toByteArray();
    }

    /**
     * Écrit models/knowledge/knowledge.ecore. Usage :
     * {@code mvn -q -f modules/metamodel/pom.xml compile exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel}
     */
    public static void main(String[] args) throws IOException {
        Path target = file();
        Files.createDirectories(target.getParent());
        Files.write(target, generate());
        System.out.println("Knowledge metamodel written to " + target);
    }
}
