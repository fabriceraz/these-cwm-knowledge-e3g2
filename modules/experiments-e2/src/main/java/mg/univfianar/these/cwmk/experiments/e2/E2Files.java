package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/** Utilitaires communs aux lanceurs d'E2 : empreintes, versions, décomptes de métaclasses, fichiers d'E1-final. */
final class E2Files {

    static final String E1_TAG = "E1-final";

    private E2Files() {
    }

    static String sha256(Path file) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static Map<String, String> e2Versions() {
        Properties p = new Properties();
        try (InputStream in = E2Files.class.getResourceAsStream("/e2-versions.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> out = new TreeMap<>();
        p.stringPropertyNames().forEach(k -> out.put(k, p.getProperty(k)));
        return out;
    }

    /** Décompte des métaclasses et énumérations par paquetage (forme du résultat d'E1.1). */
    static Map<String, Object> metaclassCounts(List<EPackage> packages) {
        Map<String, Object> perPackage = new LinkedHashMap<>();
        int classes = 0;
        int abstracts = 0;
        int enums = 0;
        for (EPackage p : packages) {
            List<String> concrete = new ArrayList<>();
            List<String> abstractNames = new ArrayList<>();
            List<String> enumNames = new ArrayList<>();
            p.getEClassifiers().forEach(c -> {
                if (c instanceof EClass e) {
                    (e.isAbstract() ? abstractNames : concrete).add(e.getName());
                } else if (c instanceof EEnum) {
                    enumNames.add(c.getName());
                }
            });
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("metaclasses", concrete.size() + abstractNames.size());
            entry.put("abstract", abstractNames);
            entry.put("concrete", concrete);
            entry.put("enumerations", enumNames);
            perPackage.put(p.getName(), entry);
            classes += concrete.size() + abstractNames.size();
            abstracts += abstractNames.size();
            enums += enumNames.size();
        }
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("total", RunMetadata.ordered("metaclasses", classes, "abstract", abstracts, "concrete", classes - abstracts,
                "enumerations", enums));
        counts.put("byPackage", perPackage);
        return counts;
    }

    /** Le CWM d'origine et la couche Knowledge telle qu'elle est sous l'étiquette E1-final, dans un même ResourceSet. */
    record E1Knowledge(EPackage cwm, List<EPackage> knowledge) {
    }

    /**
     * Charge models/knowledge/knowledge.ecore tel qu'il est sous l'étiquette E1-final (extrait dans un répertoire
     * temporaire) ; son renvoi relatif ../cwm/cwm.ecore est redirigé vers le CWM du dépôt, chargé une seule fois.
     */
    static E1Knowledge e1Knowledge(Path root) {
        try {
            Path dir = Files.createTempDirectory("e2-e1final-");
            Path target = dir.resolve(KnowledgeMetamodel.KNOWLEDGE_ECORE);
            Files.createDirectories(target.getParent());
            Process p = new ProcessBuilder("git", "show", E1_TAG + ":./" + KnowledgeMetamodel.KNOWLEDGE_ECORE)
                    .directory(root.toFile()).redirectOutput(target.toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            if (!p.waitFor(60, TimeUnit.SECONDS) || p.exitValue() != 0) {
                throw new IllegalStateException("git show " + E1_TAG + ":" + KnowledgeMetamodel.KNOWLEDGE_ECORE + " failed");
            }
            MetamodelLoader loader = new MetamodelLoader();
            EPackage cwm = loader.loadCwm();
            loader.getResourceSet().getURIConverter().getURIMap().put(
                    URI.createFileURI(dir.resolve(ProjectRoot.CWM_ECORE).toAbsolutePath().normalize().toString()),
                    URI.createFileURI(root.resolve(ProjectRoot.CWM_ECORE).toAbsolutePath().normalize().toString()));
            return new E1Knowledge(cwm, loader.loadAll(target));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
