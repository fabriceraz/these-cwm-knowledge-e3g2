package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.codegen.ecore.generator.Generator;
import org.eclipse.emf.codegen.ecore.genmodel.GenJDKLevel;
import org.eclipse.emf.codegen.ecore.genmodel.GenModel;
import org.eclipse.emf.codegen.ecore.genmodel.GenModelFactory;
import org.eclipse.emf.codegen.ecore.genmodel.GenModelPackage;
import org.eclipse.emf.codegen.ecore.genmodel.GenPackage;
import org.eclipse.emf.codegen.ecore.genmodel.generator.GenBaseGeneratorAdapter;
import org.eclipse.emf.codegen.ecore.genmodel.generator.GenModelGeneratorAdapterFactory;
import org.eclipse.emf.common.util.BasicMonitor;
import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.plugin.EcorePlugin;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * E1.8 — génération du code Java de la couche Knowledge (écart D-41) avec le générateur EMF autonome.
 *
 * Le genmodel de la couche ({@code models/knowledge/knowledge.genmodel}) référence celui du CWM de J. Dinkla
 * ({@code usedGenPackages}) sans le regénérer : le code produit étend directement l'API générée du CWM
 * (AnnotatedElementImpl extends CWM.Core.impl.ModelElementImpl). {@code knowledge.ecore} référence
 * {@code models/cwm/cwm.ecore}, copie à l'identique du {@code cwm.ecore} du genmodel de Dinkla : les deux URI
 * sont confondues (table d'URI du ResourceSet) pour que les deux genmodels désignent les mêmes paquetages.
 * Seul le code du modèle est généré (ni edit, ni editor, ni tests) ; il est écrit dans
 * {@code modules/knowledge-generated/src/main/java}. L'empreinte de {@code net.dinkla.cwm/src} est mesurée
 * avant et après : la conservativité vaut aussi au niveau du code.
 *
 * Sortie : results/E1.8-generation-code.json.
 */
public final class E18CodeGeneration {

    static final String PROJECT = "knowledge-generated";
    static final String BASE_PACKAGE = "mg.univfianar.these.cwmk.knowledge";

    private E18CodeGeneration() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path cwmSrc = root.resolve("net.dinkla.cwm/src");
        Path dinklaGen = root.resolve("net.dinkla.mof2ecore/generated/models/cwm.genmodel");
        Path dinklaEcore = root.resolve("net.dinkla.mof2ecore/generated/models/cwm.ecore");
        Path target = root.resolve("modules/knowledge-generated/src/main/java");
        Path genmodelFile = root.resolve("models/knowledge/knowledge.genmodel");
        String before = treeHash(cwmSrc);

        ResourceSet rs = new ResourceSetImpl();
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("ecore", new EcoreResourceFactoryImpl());
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("genmodel", new XMIResourceFactoryImpl());
        rs.getPackageRegistry().put(EcorePackage.eNS_URI, EcorePackage.eINSTANCE);
        rs.getPackageRegistry().put(GenModelPackage.eNS_URI, GenModelPackage.eINSTANCE);
        rs.getURIConverter().getURIMap().put(fileUri(ProjectRoot.cwmEcore()), fileUri(dinklaEcore));

        GenModel cwmGen = (GenModel) rs.getResource(fileUri(dinklaGen), true).getContents().get(0);
        Resource k = rs.getResource(fileUri(KnowledgeMetamodel.file()), true);
        EcoreUtil.resolveAll(rs);
        List<EPackage> knowledge = new ArrayList<>();
        for (EObject o : k.getContents()) {
            knowledge.add((EPackage) o);
        }
        long proxies = knowledge.stream().mapToLong(p -> EcoreUtil.UnresolvedProxyCrossReferencer.find(p).size()).sum();

        GenModel gm = GenModelFactory.eINSTANCE.createGenModel();
        gm.setModelName("Knowledge");
        gm.setModelPluginID("cwmk.knowledge");
        gm.setModelDirectory("/" + PROJECT + "/src/main/java");
        gm.setComplianceLevel(GenJDKLevel.JDK110_LITERAL);
        gm.setCopyrightText("Couche Knowledge du CWM 1.1 (chapitre 4) : code généré par EMF, ne pas modifier à la main.");
        gm.initialize(knowledge);
        gm.getUsedGenPackages().addAll(cwmGen.getGenPackages());
        for (GenPackage gp : gm.getGenPackages()) {
            gp.setBasePackage(BASE_PACKAGE);
        }
        gm.setCanGenerate(true);
        Resource gr = rs.createResource(fileUri(genmodelFile));
        gr.getContents().add(gm);
        gr.save(Map.of(XMLResource.OPTION_ENCODING, "UTF-8", XMLResource.OPTION_LINE_DELIMITER, "\n"));
        Diagnostic validation = gm.diagnose();

        // Le générateur écrit dans platform:/resource/<projet>/… : le projet est un dossier temporaire.
        Path tmp = Files.createTempDirectory("cwmk-codegen");
        EcorePlugin.getPlatformResourceMap().put(PROJECT, URI.createFileURI(tmp.toAbsolutePath() + "/"));
        Generator generator = new Generator();
        generator.getAdapterFactoryDescriptorRegistry().addDescriptor(GenModelPackage.eNS_URI, GenModelGeneratorAdapterFactory.DESCRIPTOR);
        generator.setInput(gm);
        Diagnostic generation = generator.generate(gm, GenBaseGeneratorAdapter.MODEL_PROJECT_TYPE, new BasicMonitor.Printing(System.out));

        // Seules les sources Java vont dans le module (le générateur produit aussi plugin.xml, MANIFEST.MF…).
        if (Files.exists(target)) {
            try (Stream<Path> s = Files.walk(target)) {
                s.sorted((a, b) -> b.compareTo(a)).forEach(p -> p.toFile().delete());
            }
        }
        Path generatedSrc = tmp.resolve("src/main/java");
        List<String> files = new ArrayList<>();
        try (Stream<Path> s = Files.walk(generatedSrc)) {
            for (Path p : s.filter(Files::isRegularFile).sorted().toList()) {
                Path dest = target.resolve(generatedSrc.relativize(p).toString());
                Files.createDirectories(dest.getParent());
                Files.copy(p, dest);
                files.add(generatedSrc.relativize(p).toString().replace('\\', '/'));
            }
        }
        List<String> otherOutputs;
        try (Stream<Path> s = Files.walk(tmp)) {
            otherOutputs = s.filter(Files::isRegularFile).filter(p -> !p.startsWith(generatedSrc))
                    .map(p -> tmp.relativize(p).toString().replace('\\', '/')).sorted().toList();
        }
        String after = treeHash(cwmSrc);

        Map<String, Object> config = RunMetadata.ordered("cwmGenmodel", "net.dinkla.mof2ecore/generated/models/cwm.genmodel",
                "knowledgeEcore", "models/knowledge/knowledge.ecore", "knowledgeGenmodel", "models/knowledge/knowledge.genmodel",
                "basePackage", BASE_PACKAGE, "complianceLevel", "11", "projectTypes", List.of("model"),
                "uriMap", "models/cwm/cwm.ecore -> net.dinkla.mof2ecore/generated/models/cwm.ecore (contenus identiques)");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.8/generation-code", config));
        out.put("unresolvedProxies", proxies);
        out.put("usedGenPackages", cwmGen.getGenPackages().stream().map(GenPackage::getPackageName).toList());
        out.put("genModelDiagnostic", severity(validation) + (validation.getChildren().isEmpty() ? "" : " : "
                + validation.getChildren().stream().map(Diagnostic::getMessage).limit(10).toList()));
        out.put("generationDiagnostic", severity(generation) + (generation.getChildren().isEmpty() ? "" : " : "
                + generation.getChildren().stream().map(Diagnostic::getMessage).limit(10).toList()));
        out.put("generatedJavaFiles", files.size());
        out.put("files", files);
        out.put("otherGeneratorOutputsNotKept", otherOutputs);
        out.put("cwmSourceTreeSha256Before", before);
        out.put("cwmSourceTreeSha256After", after);
        out.put("cwmSourceUnchanged", before.equals(after));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(root.resolve("results/E1.8-generation-code.json").toFile(), out);
        System.out.printf("[E1.8] code de la couche : %d fichiers Java ; génération %s ; code du CWM inchangé : %s%n",
                files.size(), severity(generation), before.equals(after));
    }

    private static String severity(Diagnostic d) {
        return switch (d.getSeverity()) {
            case Diagnostic.OK -> "OK";
            case Diagnostic.INFO -> "INFO";
            case Diagnostic.WARNING -> "WARNING";
            case Diagnostic.ERROR -> "ERROR";
            default -> "CANCEL";
        };
    }

    private static URI fileUri(Path p) {
        return URI.createFileURI(p.toAbsolutePath().normalize().toString());
    }

    /** Empreinte d'une arborescence : SHA-256 de la liste triée « chemin relatif + SHA-256 du contenu ». */
    static String treeHash(Path dir) throws IOException {
        try {
            MessageDigest all = MessageDigest.getInstance("SHA-256");
            try (Stream<Path> s = Files.walk(dir)) {
                for (Path p : s.filter(Files::isRegularFile).sorted().toList()) {
                    byte[] h = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p));
                    all.update((dir.relativize(p).toString().replace('\\', '/') + " " + HexFormat.of().formatHex(h) + "\n")
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            }
            return HexFormat.of().formatHex(all.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
