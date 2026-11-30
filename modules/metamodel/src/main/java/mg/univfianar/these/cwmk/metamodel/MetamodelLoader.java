package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Chargement autonome (sans Eclipse) d'un métamodèle Ecore.
 *
 * Le CWM 1.1 utilisé est la transformation MOF -> Ecore de J. Dinkla
 * (net.dinkla.mof2ecore/generated/models/cwm.ecore), installée sans modification dans
 * models/cwm/cwm.ecore (lecture seule) et lue directement depuis ce fichier
 * (aucune copie dans les sources ni sur le classpath du module).
 */
public final class MetamodelLoader {

    private final ResourceSet resourceSet;

    public MetamodelLoader() {
        this.resourceSet = new ResourceSetImpl();
        Map<String, Object> factories = resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap();
        factories.put("ecore", new EcoreResourceFactoryImpl());
        resourceSet.getPackageRegistry().put(EcorePackage.eNS_URI, EcorePackage.eINSTANCE);
    }

    /** Charge le CWM 1.1 d'origine depuis models/cwm/cwm.ecore. */
    public EPackage loadCwm() {
        return load(ProjectRoot.cwmEcore());
    }

    /** Charge un métamodèle Ecore depuis un fichier et rend son premier paquetage racine. */
    public EPackage load(Path ecoreFile) {
        return loadAll(ecoreFile).get(0);
    }

    /**
     * Charge un fichier Ecore et rend tous ses paquetages racines (la couche Knowledge en a cinq).
     * Les références vers un autre fichier (ex. ../cwm/cwm.ecore) sont résolues dans le même
     * ResourceSet : charger le CWM d'abord garantit qu'elles visent les mêmes objets.
     */
    public List<EPackage> loadAll(Path ecoreFile) {
        URI uri = URI.createFileURI(ecoreFile.toAbsolutePath().normalize().toString());
        Resource resource = resourceSet.getResource(uri, false);
        if (resource == null) {
            resource = resourceSet.createResource(uri);
            try (InputStream in = Files.newInputStream(ecoreFile)) {
                resource.load(in, Collections.emptyMap());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        List<EPackage> roots = new ArrayList<>();
        for (EObject o : resource.getContents()) {
            if (!(o instanceof EPackage root)) {
                throw new IllegalStateException("Resource root is not an EPackage: " + uri);
            }
            roots.add(root);
        }
        if (roots.isEmpty()) {
            throw new IllegalStateException("Resource does not contain a root EPackage: " + uri);
        }
        EcoreUtil.resolveAll(resourceSet);
        for (EPackage root : roots) {
            List<String> proxies = findUnresolvedProxies(root);
            if (!proxies.isEmpty()) {
                throw new IllegalStateException("Unresolved proxies in metamodel " + uri + ": " + proxies);
            }
        }
        return roots;
    }

    /** Références non résolues (renvoi vers un élément absent du métamodèle). */
    public static List<String> findUnresolvedProxies(EPackage root) {
        Objects.requireNonNull(root, "root must not be null");
        List<String> proxies = new ArrayList<>();
        for (Map.Entry<EObject, java.util.Collection<org.eclipse.emf.ecore.EStructuralFeature.Setting>> e
                : EcoreUtil.UnresolvedProxyCrossReferencer.find(root).entrySet()) {
            proxies.add(EcoreUtil.getURI(e.getKey()).toString());
        }
        return proxies;
    }

    public ResourceSet getResourceSet() {
        return resourceSet;
    }
}
