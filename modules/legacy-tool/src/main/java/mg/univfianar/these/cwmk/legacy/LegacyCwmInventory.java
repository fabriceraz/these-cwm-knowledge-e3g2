package mg.univfianar.these.cwmk.legacy;

import CWM.CWMPackage;
import CWM.Core.BooleanExpression;
import CWM.Core.Constraint;
import CWM.Core.Feature;
import CWM.Core.ModelElement;
import CWM.Core.Namespace;
import CWM.Core.StructuralFeature;
import CWM.Core.TaggedValue;
import CWM.KeysIndexes.UniqueKey;
import CWM.Olap.Dimension;
import CWM.Olap.Hierarchy;
import CWM.Olap.HierarchyLevelAssociation;
import CWM.Olap.LevelBasedHierarchy;
import CWM.Olap.MemberSelection;
import CWM.Relational.Catalog;
import CWM.Relational.CheckConstraint;
import CWM.Relational.Column;
import CWM.Relational.ForeignKey;
import CWM.Relational.PrimaryKey;
import CWM.Relational.Table;
import CWM.Relational.UniqueConstraint;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.resource.impl.URIHandlerImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Outil « hérité » de l'expérience E1.8 : un inventaire de référentiel CWM écrit contre la seule API
 * Java générée du CWM 1.1 (paquetages {@code CWM.*}), comme le serait un outil existant antérieur à la
 * couche Knowledge. Il parcourt catalogues, schémas, tables, colonnes, clés, contraintes, dimensions
 * OLAP, niveaux, hiérarchies et valeurs étiquetées, et ignore tout objet qui n'est pas un élément du CWM
 * (principe P5 : « en ignorant simplement les éléments qu'il ne connaît pas »).
 *
 * La sortie est une liste de lignes, dans l'ordre du parcours ; la dernière ligne compte les racines
 * ignorées, qui ne font pas partie de l'inventaire comparé.
 */
public final class LegacyCwmInventory {

    /** Résultat : lignes d'inventaire et nombre d'objets racines ignorés (non CWM). */
    public record Inventory(List<String> lines, int ignoredRoots) {
    }

    private final List<String> lines = new ArrayList<>();

    private LegacyCwmInventory() {
    }

    /** Ressource prête à charger des modèles CWM avec les seuls paquetages générés (outil ignorant de la couche). */
    public static ResourceSet cwmOnlyResourceSet() {
        ResourceSet rs = new ResourceSetImpl();
        // Registre isolé du registre global d'EMF : l'outil ne connaît que les paquetages enregistrés ici, même si
        // d'autres paquetages générés (ex. la couche Knowledge) sont chargés dans la même JVM.
        rs.setPackageRegistry(new EPackageRegistryImpl());
        rs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());
        // Règle 6 (aucun accès réseau) : en lecture stricte, EMF tente de charger un nsURI inconnu comme une ressource
        // distante (http://…). Ce gestionnaire refuse toute URI http(s) sans connexion : le paquetage est alors
        // introuvable, comme lorsque l'hôte ne répond pas (D2-12).
        rs.getURIConverter().getURIHandlers().add(0, new URIHandlerImpl() {
            @Override
            public boolean canHandle(URI uri) {
                return "http".equals(uri.scheme()) || "https".equals(uri.scheme());
            }

            @Override
            public InputStream createInputStream(URI uri, Map<?, ?> options) throws IOException {
                throw new IOException("accès réseau refusé (règle 6) : " + uri);
            }
        });
        register(rs.getPackageRegistry(), CWMPackage.eINSTANCE);
        return rs;
    }

    /** Enregistre un paquetage généré et ses sous-paquetages sous leur nsURI. */
    public static void register(EPackage.Registry registry, EPackage p) {
        registry.put(p.getNsURI(), p);
        p.getESubpackages().forEach(s -> register(registry, s));
    }

    /** Charge un fichier XMI dans le ResourceSet donné, avec les options données. */
    public static Resource load(ResourceSet rs, Path file, Map<?, ?> options) throws IOException {
        Resource r = rs.createResource(URI.createFileURI(file.toAbsolutePath().normalize().toString()));
        r.load(options);
        return r;
    }

    /** Inventaire d'une ressource. */
    public static Inventory inventory(Resource r) {
        LegacyCwmInventory tool = new LegacyCwmInventory();
        int ignored = 0;
        for (EObject root : r.getContents()) {
            if (root instanceof ModelElement me) {
                tool.element(me, 0);
            } else {
                ignored++;
            }
        }
        return new Inventory(List.copyOf(tool.lines), ignored);
    }

    private void element(ModelElement e, int depth) {
        String pad = "  ".repeat(depth);
        if (e instanceof Catalog c) {
            lines.add(pad + "catalogue " + c.getName());
        } else if (e instanceof Table t) {
            lines.add(pad + "table " + t.getName());
            for (Feature f : t.getFeature()) {
                if (f instanceof Column col) {
                    lines.add(pad + "  colonne " + col.getName() + " : " + (col.getType() == null ? "?" : col.getType().getName())
                            + (col.getIsNullable() == null ? "" : " " + col.getIsNullable().getLiteral()));
                }
            }
        } else if (e instanceof PrimaryKey pk) {
            lines.add(pad + "clé primaire " + pk.getName() + " " + names(pk.getFeature()));
        } else if (e instanceof ForeignKey fk) {
            UniqueKey target = fk.getUniqueKey();
            lines.add(pad + "clé étrangère " + fk.getName() + " " + names(fk.getFeature()) + " -> "
                    + (target == null || target.getNamespace() == null ? "?" : target.getNamespace().getName()));
        } else if (e instanceof UniqueConstraint uk) {
            lines.add(pad + "unicité " + uk.getName() + " " + names(uk.getFeature()));
        } else if (e instanceof CheckConstraint ck) {
            lines.add(pad + "vérification " + ck.getName() + " " + body(ck.getBody()));
        } else if (e instanceof Constraint c) {
            lines.add(pad + "contrainte " + c.getName() + " [" + (c.getBody() == null ? "" : c.getBody().getLanguage()) + "] "
                    + body(c.getBody()) + " sur " + c.getConstrainedElement().stream().map(ModelElement::getName).toList());
        } else if (e instanceof Dimension d) {
            lines.add(pad + "dimension " + d.getName());
            for (MemberSelection m : d.getMemberSelection()) {
                lines.add(pad + "  " + m.eClass().getName().toLowerCase() + " " + m.getName());
            }
            for (Hierarchy h : d.getHierarchy()) {
                lines.add(pad + "  hiérarchie " + h.getName() + tags(h));
                if (h instanceof LevelBasedHierarchy lbh) {
                    for (HierarchyLevelAssociation a : lbh.getHierarchyLevelAssociation()) {
                        lines.add(pad + "    niveau " + (a.getCurrentLevel() == null ? "?" : a.getCurrentLevel().getName()));
                    }
                }
            }
            return;
        } else if (e instanceof Namespace ns) {
            lines.add(pad + e.eClass().getName().toLowerCase() + " " + ns.getName() + tags(ns));
        } else {
            lines.add(pad + e.eClass().getName().toLowerCase() + " " + e.getName());
        }
        if (e instanceof Namespace ns && !(e instanceof Dimension)) {
            // Parcours typé de la composition : un objet non CWM placé ici ferait échouer l'outil.
            for (ModelElement child : ns.getOwnedElement()) {
                element(child, depth + 1);
            }
        }
        if (e instanceof CWM.Olap.Schema s) {
            for (Dimension d : s.getDimension()) {
                element(d, depth + 1);
            }
        }
    }

    private static String names(List<? extends StructuralFeature> features) {
        return features.stream().map(ModelElement::getName).collect(Collectors.joining(", ", "(", ")"));
    }

    private static String body(BooleanExpression b) {
        return b == null ? "" : String.valueOf(b.getBody());
    }

    private static String tags(ModelElement e) {
        List<String> t = new ArrayList<>();
        for (TaggedValue v : e.getTaggedValue()) {
            t.add(v.getTag() + "=" + v.getValue());
        }
        return t.isEmpty() ? "" : " " + t;
    }

    /** Utilisation autonome : inventaire d'un fichier XMI avec le seul CWM généré. */
    public static void main(String[] args) throws IOException {
        Inventory inv = inventory(load(cwmOnlyResourceSet(), Path.of(args[0]), Map.of()));
        inv.lines().forEach(System.out::println);
        System.out.println("racines ignorées : " + inv.ignoredRoots());
    }
}
