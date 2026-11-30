package mg.univfianar.these.cwmk.learning;

import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Les paquetages Learning et Reinjection : fichiers models/learning/Learning.ecore et
 * models/learning/Reinjection.ecore, produits par {@link LearningMetamodelBuilder} (outil {@link #main})
 * et chargés avec le CWM et la couche Knowledge qu'ils référencent.
 */
public final class LearningMetamodel {

    public static final String LEARNING_ECORE = "models/learning/Learning.ecore";
    public static final String REINJECTION_ECORE = "models/learning/Reinjection.ecore";

    /** Le CWM d'origine, les cinq paquetages de la couche Knowledge et les deux paquetages du chapitre 5. */
    public record Extended(EPackage cwm, List<EPackage> knowledge, EPackage learning, EPackage reinjection,
                           MetamodelLoader loader) {

        /** Couche Knowledge, Learning et Reinjection : les paquetages ajoutés au CWM 1.1. */
        public List<EPackage> addedPackages() {
            List<EPackage> all = new ArrayList<>(knowledge);
            all.add(learning);
            all.add(reinjection);
            return all;
        }

        public List<EPackage> learningPackages() {
            return List.of(learning, reinjection);
        }
    }

    private LearningMetamodel() {
    }

    public static Path learningFile() {
        return ProjectRoot.locate().resolve(LEARNING_ECORE);
    }

    public static Path reinjectionFile() {
        return ProjectRoot.locate().resolve(REINJECTION_ECORE);
    }

    /** Charge le CWM, la couche Knowledge, puis Learning.ecore et Reinjection.ecore dans un même ResourceSet. */
    public static Extended load() {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        EPackage learning = layer.loader().load(learningFile());
        EPackage reinjection = layer.loader().load(reinjectionFile());
        return new Extended(layer.cwm(), layer.knowledge(), learning, reinjection, layer.loader());
    }

    /** Sérialisation canonique (UTF-8, fins de ligne LF, renvois relatifs) des deux paquetages construits. */
    public static Map<Path, byte[]> generate() {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> packages = new LearningMetamodelBuilder(layer.cwm(), layer.knowledge()).build();
        Map<Path, byte[]> out = new LinkedHashMap<>();
        List<Path> files = List.of(learningFile(), reinjectionFile());
        List<Resource> resources = new ArrayList<>();
        for (int i = 0; i < packages.size(); i++) {
            Path target = files.get(i).toAbsolutePath().normalize();
            Resource resource = layer.loader().getResourceSet().createResource(URI.createFileURI(target.toString()));
            resource.getContents().add(packages.get(i));
            resources.add(resource);
        }
        for (int i = 0; i < resources.size(); i++) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try {
                resources.get(i).save(bytes, Map.of(
                        XMLResource.OPTION_ENCODING, "UTF-8",
                        XMLResource.OPTION_LINE_DELIMITER, "\n"));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            out.put(files.get(i), bytes.toByteArray());
        }
        return out;
    }

    /**
     * Écrit models/learning/Learning.ecore et Reinjection.ecore. Usage :
     * {@code mvn -q -f modules/learning/pom.xml compile exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.learning.LearningMetamodel}
     */
    public static void main(String[] args) throws IOException {
        for (Map.Entry<Path, byte[]> e : generate().entrySet()) {
            Files.createDirectories(e.getKey().getParent());
            Files.write(e.getKey(), e.getValue());
            System.out.println("Learning metamodel written to " + e.getKey());
        }
    }
}
