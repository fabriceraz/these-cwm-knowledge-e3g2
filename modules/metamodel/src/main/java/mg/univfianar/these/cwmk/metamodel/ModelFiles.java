package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.Diagnostician;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Modèles (niveau M1) en XMI : écriture canonique (UTF-8, LF) et relecture dans un
 * ResourceSet où seuls les paquetages fournis sont enregistrés — le CWM d'origine seul,
 * ou le CWM étendu par la couche Knowledge (expérience E1.2).
 */
public final class ModelFiles {

    private ModelFiles() {
    }

    public static void save(Path file, Collection<? extends EObject> roots) {
        ResourceSet rs = new ResourceSetImpl();
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        Resource r = rs.createResource(URI.createFileURI(file.toAbsolutePath().normalize().toString()));
        r.getContents().addAll(roots);
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            r.save(Map.of(XMLResource.OPTION_ENCODING, "UTF-8", XMLResource.OPTION_LINE_DELIMITER, "\n"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Relit un modèle avec, pour métamodèle, les paquetages donnés (et tous leurs sous-paquetages). */
    public static Resource load(Path file, List<EPackage> metamodelRoots) {
        ResourceSet rs = new ResourceSetImpl();
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        for (EPackage root : metamodelRoots) {
            register(rs.getPackageRegistry(), root);
        }
        Resource r = rs.createResource(URI.createFileURI(file.toAbsolutePath().normalize().toString()));
        try {
            r.load(Map.of());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return r;
    }

    private static void register(EPackage.Registry registry, EPackage p) {
        registry.put(p.getNsURI(), p);
        p.getESubpackages().forEach(s -> register(registry, s));
    }

    public static int objectCount(Resource r) {
        int n = 0;
        TreeIterator<EObject> it = r.getAllContents();
        while (it.hasNext()) {
            it.next();
            n++;
        }
        return n;
    }

    /** Nombre d'objets par métaclasse (nom qualifié). */
    public static Map<String, Integer> countByMetaclass(Resource r) {
        Map<String, Integer> counts = new TreeMap<>();
        r.getAllContents().forEachRemaining(o ->
                counts.merge(MetamodelSignatureExtractor.qualifiedName(o.eClass()), 1, Integer::sum));
        return counts;
    }

    /**
     * Diagnostics EMF (Diagnostician) de sévérité ERROR ou plus, sous une forme stable :
     * {@code source#code | métaclasse de l'objet | feature | message} (sans adresse mémoire ni chemin de fichier).
     */
    public static List<String> errors(Resource r) {
        List<String> out = new ArrayList<>();
        for (EObject root : r.getContents()) {
            collect(Diagnostician.INSTANCE.validate(root), out);
        }
        out.sort(null);
        return out;
    }

    private static void collect(Diagnostic d, List<String> out) {
        for (Diagnostic c : d.getChildren()) {
            if (c.getSeverity() >= Diagnostic.ERROR) {
                String object = "";
                String feature = "";
                for (Object data : c.getData()) {
                    if (data instanceof EObject o && object.isEmpty() && !(o instanceof EStructuralFeature)) {
                        object = MetamodelSignatureExtractor.qualifiedName(o.eClass());
                    } else if (data instanceof EStructuralFeature f && feature.isEmpty()) {
                        feature = f.getName();
                    }
                }
                out.add(c.getSource() + "#" + c.getCode() + " | " + object + " | " + feature + " | " + c.getMessage()
                        .replaceAll("@[0-9a-f]+", "@*").replaceAll("\\{file:[^#}]*#", "{#"));
            }
            collect(c, out);
        }
    }
}
