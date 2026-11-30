package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Référentiels compressés (décision de l'auteur du 08/11/2026, scripts/g2_compresser.py) : G2Referentials doit lire un .xmi.gz comme le
 * .xmi d'origine (mêmes objets, mêmes valeurs, mêmes fragments d'URI, même réécriture canonique), donner l'empreinte du XMI non
 * compressé, et ne pas confondre deux contenus. Le test échoue si le .gz est lu sans décompression, si l'empreinte est prise sur les
 * octets compressés, ou si un référentiel absent est déclaré présent.
 */
@Tag("g2-compression")
class G2ReferentialsTest {

    @TempDir
    Path dir;

    static EPackage metamodel() {
        EcoreFactory f = EcoreFactory.eINSTANCE;
        EPackage p = f.createEPackage();
        p.setName("essai");
        p.setNsPrefix("essai");
        p.setNsURI("urn:cwmk:g2:essai-compression");
        EClass item = f.createEClass();
        item.setName("Item");
        EAttribute name = f.createEAttribute();
        name.setName("name");
        name.setEType(EcorePackage.Literals.ESTRING);
        EAttribute quality = f.createEAttribute();
        quality.setName("quality");
        quality.setEType(EcorePackage.Literals.EFLOAT);
        EReference next = f.createEReference();
        next.setName("next");
        next.setEType(item);
        item.getEStructuralFeatures().addAll(List.of(name, quality, next));
        p.getEClassifiers().add(item);
        return p;
    }

    static List<EObject> model(EPackage p, int n, String prefix) {
        EClass item = (EClass) p.getEClassifier("Item");
        List<EObject> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            EObject o = EcoreUtil.create(item);
            o.eSet(item.getEStructuralFeature("name"), prefix + "-" + i + " é");
            o.eSet(item.getEStructuralFeature("quality"), (float) (i / 7.0));
            out.add(o);
        }
        for (int i = 0; i + 1 < n; i++) {
            out.get(i).eSet(item.getEStructuralFeature("next"), out.get(i + 1));
        }
        return out;
    }

    static void gzip(Path from, Path to) throws Exception {
        try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(to))) {
            Files.copy(from, out);
        }
    }

    static List<String> describe(Resource r) {
        List<String> out = new ArrayList<>();
        for (EObject o : r.getContents()) {
            StringBuilder s = new StringBuilder(r.getURIFragment(o));
            for (var feature : o.eClass().getEAllStructuralFeatures()) {
                Object v = o.eGet(feature);
                s.append(' ').append(feature.getName()).append('=').append(v instanceof EObject e ? r.getURIFragment(e) : v);
            }
            out.add(s.toString());
        }
        return out;
    }

    @Test
    void compressedReferentialIsReadLikeTheOriginal() throws Exception {
        EPackage p = metamodel();
        Path plain = dir.resolve("plain/S0-M4-g0.xmi");
        ModelFiles.save(plain, model(p, 200, "objet"));
        Path packed = dir.resolve("packed/S0-M4-g0.xmi");
        Files.createDirectories(packed.getParent());
        gzip(plain, G2Referentials.gz(packed));
        assertFalse(Files.exists(packed));
        assertTrue(G2Referentials.exists(packed));

        Resource a = G2Referentials.load(plain, List.of(p));
        Resource b = G2Referentials.load(packed, List.of(p));
        assertEquals(200, b.getContents().size());
        assertEquals(describe(a), describe(b));
        assertTrue(b.getURI().toFileString().endsWith("S0-M4-g0.xmi"), "URI du .xmi, non du .gz");

        // Réécriture canonique : mêmes octets que l'original.
        Path again = dir.resolve("again/S0-M4-g0.xmi");
        ModelFiles.save(again, new ArrayList<>(b.getContents()));
        assertArrayEquals(Files.readAllBytes(plain), Files.readAllBytes(again));
    }

    @Test
    void fingerprintIsTheUncompressedOne() throws Exception {
        EPackage p = metamodel();
        Path plain = dir.resolve("plain/S0-M4-g1.xmi");
        ModelFiles.save(plain, model(p, 50, "objet"));
        Path packed = dir.resolve("packed/S0-M4-g1.xmi");
        Files.createDirectories(packed.getParent());
        gzip(plain, G2Referentials.gz(packed));
        String expected = E3Files.sha256(plain);
        assertEquals(expected, G2Referentials.sha256(plain));
        assertEquals(expected, G2Referentials.sha256(packed));
        assertNotEquals(expected, E3Files.sha256(G2Referentials.gz(packed)), "les octets compressés ont une autre empreinte");

        // Un autre contenu compressé n'a pas l'empreinte du run : G2Inference refuse alors le référentiel.
        Path other = dir.resolve("other/S0-M4-g1.xmi");
        ModelFiles.save(other, model(p, 50, "autre"));
        Path otherPacked = dir.resolve("other-packed/S0-M4-g1.xmi");
        Files.createDirectories(otherPacked.getParent());
        gzip(other, G2Referentials.gz(otherPacked));
        assertNotEquals(expected, G2Referentials.sha256(otherPacked));
    }

    @Test
    void absentOrDamagedReferentialIsNotRead() throws Exception {
        EPackage p = metamodel();
        Path missing = dir.resolve("none/S0-M4-g2.xmi");
        assertFalse(G2Referentials.exists(missing));
        assertThrows(UncheckedIOException.class, () -> G2Referentials.sha256(missing));

        Path plain = dir.resolve("plain/S0-M4-g2.xmi");
        ModelFiles.save(plain, model(p, 50, "objet"));
        Path damaged = dir.resolve("damaged/S0-M4-g2.xmi");
        Files.createDirectories(damaged.getParent());
        gzip(plain, G2Referentials.gz(damaged));
        byte[] bytes = Files.readAllBytes(G2Referentials.gz(damaged));
        Files.write(G2Referentials.gz(damaged), java.util.Arrays.copyOf(bytes, bytes.length / 2));
        assertThrows(RuntimeException.class, () -> G2Referentials.load(damaged, List.of(p)));
        assertThrows(UncheckedIOException.class, () -> G2Referentials.sha256(damaged));
    }
}
