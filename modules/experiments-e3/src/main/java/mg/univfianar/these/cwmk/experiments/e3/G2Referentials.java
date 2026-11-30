package mg.univfianar.these.cwmk.experiments.e3;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

/**
 * Référentiels de la génération 2, compressés ou non (scripts/g2_compresser.py, décision de l'auteur du 08/11/2026) : un référentiel
 * se nomme par son chemin .xmi ; s'il n'existe pas, on lit le .xmi.gz voisin. Un référentiel non compressé est lu exactement comme
 * avant (ModelFiles.load, E3Files.sha256) ; un référentiel compressé est chargé depuis le flux décompressé, sous l'URI du .xmi, avec le
 * même ResourceSet que ModelFiles.load. L'empreinte est toujours celle du XMI non compressé, celle qu'enregistre le run.
 */
public final class G2Referentials {

    private G2Referentials() {
    }

    /**
     * Suffixe du nom d'un run selon sa condition, comme E3Run et scripts/g2_campagne.py : « -r1 » pour le témoin A/A (condition AA),
     * « -r<r> » pour sa réplique r de 2 à 9 (condition AA<r>, lot H2-B, D5-63), rien sinon.
     */
    public static String replicaSuffix(String condition) {
        if (condition.equals("AA")) {
            return "-r1";
        }
        return condition.matches("AA[2-9]") ? "-r" + condition.substring(2) : "";
    }

    public static Path gz(Path xmi) {
        return xmi.resolveSibling(xmi.getFileName() + ".gz");
    }

    public static boolean exists(Path xmi) {
        return Files.exists(xmi) || Files.exists(gz(xmi));
    }

    /** Flux du XMI non compressé. */
    public static InputStream open(Path xmi) throws IOException {
        return Files.exists(xmi) ? Files.newInputStream(xmi) : new GZIPInputStream(Files.newInputStream(gz(xmi)), 1 << 16);
    }

    public static Resource load(Path xmi, List<EPackage> metamodelRoots) {
        if (Files.exists(xmi)) {
            return ModelFiles.load(xmi, metamodelRoots);
        }
        ResourceSet rs = new ResourceSetImpl();
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        for (EPackage root : metamodelRoots) {
            register(rs.getPackageRegistry(), root);
        }
        Resource r = rs.createResource(URI.createFileURI(xmi.toAbsolutePath().normalize().toString()));
        try (InputStream in = open(xmi)) {
            r.load(in, Map.of());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return r;
    }

    /** Empreinte SHA-256 du XMI non compressé. */
    public static String sha256(Path xmi) {
        if (Files.exists(xmi)) {
            return E3Files.sha256(xmi);
        }
        try (InputStream in = open(xmi)) {
            MessageDigest d = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 20];
            for (int n; (n = in.read(buf)) > 0; ) {
                d.update(buf, 0, n);
            }
            return HexFormat.of().formatHex(d.digest());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Comme ModelFiles.register : le paquetage et tous ses sous-paquetages. */
    private static void register(EPackage.Registry registry, EPackage p) {
        registry.put(p.getNsURI(), p);
        p.getESubpackages().forEach(s -> register(registry, s));
    }
}
