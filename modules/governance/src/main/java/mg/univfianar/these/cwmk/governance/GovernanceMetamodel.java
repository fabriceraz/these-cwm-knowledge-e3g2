package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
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
 * Les paquetages Learning et Reinjection d'E3 : fichiers models/governance/Learning.ecore et
 * models/governance/Reinjection.ecore, produits par {@link GovernanceMetamodelBuilder} (outil {@link #main}). Ils gardent
 * les noms et espaces de noms de ceux du chapitre 5 (models/learning, inchangés pour E2), qu'ils étendent : un document
 * conforme au métamodèle d'E2 se charge tel quel avec celui d'E3 (section 6.3.7). Sous l'option d'E4
 * ({@code -De4.auditTraces=true}, désactivée par défaut), ce sont models/audit/Learning.ecore et Reinjection.ecore, qui
 * les étendent (ajouts B1 à B8 de docs/E4-criteres.md) sans changer leurs noms ni leurs espaces de noms. Sous l'option de la
 * génération 2 ({@code -Dg2.traces=true}), ce sont ceux de models/g2 (MM-1 à MM-10 de spec/corrections-g2.md).
 */
public final class GovernanceMetamodel {

    public static final String LEARNING_ECORE = "models/governance/Learning.ecore";
    public static final String REINJECTION_ECORE = "models/governance/Reinjection.ecore";
    public static final String AUDIT_LEARNING_ECORE = "models/audit/Learning.ecore";
    public static final String AUDIT_REINJECTION_ECORE = "models/audit/Reinjection.ecore";
    public static final String AUDIT_PROPERTY = "e4.auditTraces";
    public static final String G2_LEARNING_ECORE = "models/g2/Learning.ecore";
    public static final String G2_REINJECTION_ECORE = "models/g2/Reinjection.ecore";
    public static final String G2_PROPERTY = "g2.traces";

    private GovernanceMetamodel() {
    }

    /** Vrai sous l'option de la génération 2. */
    public static boolean g2Traces() {
        return Boolean.getBoolean(G2_PROPERTY);
    }

    /** Vrai sous l'option d'E4, que la génération 2 reprend. */
    public static boolean auditTraces() {
        return Boolean.getBoolean(AUDIT_PROPERTY) || g2Traces();
    }

    public static Path learningFile() {
        return ProjectRoot.locate().resolve(g2Traces() ? G2_LEARNING_ECORE : auditTraces() ? AUDIT_LEARNING_ECORE : LEARNING_ECORE);
    }

    public static Path reinjectionFile() {
        return ProjectRoot.locate().resolve(g2Traces() ? G2_REINJECTION_ECORE : auditTraces() ? AUDIT_REINJECTION_ECORE : REINJECTION_ECORE);
    }

    /** Charge le CWM, la couche Knowledge, puis les deux paquetages d'E3, dans un même ResourceSet. */
    public static LearningMetamodel.Extended load() {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        EPackage learning = layer.loader().load(learningFile());
        EPackage reinjection = layer.loader().load(reinjectionFile());
        return new LearningMetamodel.Extended(layer.cwm(), layer.knowledge(), learning, reinjection, layer.loader());
    }

    /** Sérialisation canonique (UTF-8, fins de ligne LF, renvois relatifs) des deux paquetages construits. */
    public static Map<Path, byte[]> generate() {
        return g2Traces() ? generateG2() : generate(auditTraces());
    }

    /** Idem, pour le métamodèle de la génération 2, quelle que soit la propriété. */
    public static Map<Path, byte[]> generateG2() {
        return generate(true, true);
    }

    /** Idem, pour le métamodèle d'E3 (faux) ou celui de l'option d'E4 (vrai), quelle que soit la propriété. */
    public static Map<Path, byte[]> generate(boolean audit) {
        return generate(audit, false);
    }

    private static Map<Path, byte[]> generate(boolean audit, boolean g2) {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> packages = new GovernanceMetamodelBuilder(layer.cwm(), layer.knowledge(), audit, g2).build();
        Map<Path, byte[]> out = new LinkedHashMap<>();
        Path root = ProjectRoot.locate();
        List<Path> files = List.of(root.resolve(g2 ? G2_LEARNING_ECORE : audit ? AUDIT_LEARNING_ECORE : LEARNING_ECORE),
                root.resolve(g2 ? G2_REINJECTION_ECORE : audit ? AUDIT_REINJECTION_ECORE : REINJECTION_ECORE));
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
     * Écrit Learning.ecore et Reinjection.ecore de models/governance, models/audit et models/g2. Usage :
     * {@code mvn -q -f modules/governance/pom.xml compile exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.governance.GovernanceMetamodel}
     */
    public static void main(String[] args) throws IOException {
        for (Map<Path, byte[]> files : List.of(generate(false), generate(true), generateG2())) {
            for (Map.Entry<Path, byte[]> e : files.entrySet()) {
                Files.createDirectories(e.getKey().getParent());
                Files.write(e.getKey(), e.getValue());
                System.out.println("Governance metamodel written to " + e.getKey());
            }
        }
    }
}
