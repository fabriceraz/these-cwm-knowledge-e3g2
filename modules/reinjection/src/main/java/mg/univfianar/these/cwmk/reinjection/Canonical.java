package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

/**
 * Forme canonique d'un état du référentiel pour la proposition 5.5 (réversibilité) : MD (tous les objets du CWM,
 * attributs et références désignées par chemin de noms), μ (correspondances : sorte, source, cible) et l'ontologie
 * active O^act (axiomes OWL triés). Indépendante de l'ordre des racines et des objets d'historique (décisions,
 * traces), qui ne font pas partie de (MD, O, μ).
 */
public final class Canonical {

    private Canonical() {
    }

    public static String of(Repository repo, Collection<OWLAxiom> active) {
        TreeSet<String> lines = new TreeSet<>();
        repo.resource().getAllContents().forEachRemaining(o -> {
            if (isCwm(o)) {
                lines.add("MD " + path(o) + " " + attributes(o) + " " + references(o));
            } else if (o.eClass().getName().endsWith("Correspondence")) {
                lines.add("MU " + o.eClass().getName() + " " + path((EObject) CwmObjects.get(o, "source")) + " -> "
                        + label((EObject) CwmObjects.get(o, "target")));
            }
        });
        for (OWLAxiom ax : active) {
            lines.add("O " + Repository.render(ax));
        }
        return String.join("\n", lines);
    }

    /** Objet du CWM qui n'est pas contenu dans un objet des couches ajoutées (valeur étiquetée d'une trace, etc.). */
    private static boolean isCwm(EObject o) {
        for (EObject x = o; x != null; x = x.eContainer()) {
            EPackage p = x.eClass().getEPackage();
            while (p.getESuperPackage() != null) {
                p = p.getESuperPackage();
            }
            if (!p.getName().equals("CWM")) {
                return false;
            }
        }
        return true;
    }

    static String path(EObject o) {
        if (o == null) {
            return "∅";
        }
        List<String> parts = new ArrayList<>();
        for (EObject x = o; x != null; x = x.eContainer()) {
            Object name = x.eClass().getEStructuralFeature("name") != null ? CwmObjects.get(x, "name") : null;
            if (name == null && x.eClass().getEStructuralFeature("tag") != null) {
                name = "tag=" + CwmObjects.get(x, "tag");
            }
            parts.add(0, x.eClass().getName() + "[" + (name == null ? "?" : name) + "]");
        }
        return String.join("/", parts);
    }

    private static String label(EObject target) {
        if (target == null) {
            return "∅";
        }
        if (target.eClass().getEStructuralFeature("uri") != null && CwmObjects.get(target, "uri") != null) {
            return target.eClass().getName() + "<" + CwmObjects.get(target, "uri") + ">";
        }
        return path(target);
    }

    private static String attributes(EObject o) {
        TreeSet<String> out = new TreeSet<>();
        for (EAttribute a : o.eClass().getEAllAttributes()) {
            if (o.eIsSet(a)) {
                out.add(a.getName() + "=" + o.eGet(a));
            }
        }
        return out.toString();
    }

    private static String references(EObject o) {
        TreeSet<String> out = new TreeSet<>();
        for (EReference r : o.eClass().getEAllReferences()) {
            if (r.isContainment() || r.isContainer() || r.isDerived() || r.isTransient() || !o.eIsSet(r)) {
                continue;
            }
            Object v = o.eGet(r, false);
            List<String> targets = new ArrayList<>();
            if (v instanceof List<?> l) {
                l.forEach(x -> targets.add(path((EObject) x)));
            } else if (v != null) {
                targets.add(path((EObject) v));
            }
            targets.sort(null);
            out.add(r.getName() + "=" + targets);
        }
        return out.toString();
    }
}
