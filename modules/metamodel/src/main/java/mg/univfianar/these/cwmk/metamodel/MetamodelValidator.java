package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.common.util.Diagnostic;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.util.Diagnostician;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

/**
 * Validation Ecore d'un métamodèle, sous une forme normalisée et comparable.
 *
 * Chaque problème est rendu par une ligne stable :
 * {@code SEVERITY source=<code> | <éléments concernés>}, où les éléments sont
 * désignés par leur nom qualifié (et non par une adresse mémoire).
 * La comparaison avec un ensemble de problèmes connus permet de vérifier qu'une
 * extension n'introduit aucune nouvelle erreur dans le métamodèle.
 */
public final class MetamodelValidator {

    /** Problèmes de sévérité ERROR ou supérieure, triés et dédoublonnés. */
    public List<String> errors(EPackage root) {
        Objects.requireNonNull(root, "root must not be null");
        Diagnostic diagnostic = Diagnostician.INSTANCE.validate(root);
        TreeSet<String> lines = new TreeSet<>();
        collect(diagnostic, lines);
        return new ArrayList<>(lines);
    }

    private void collect(Diagnostic diagnostic, TreeSet<String> lines) {
        for (Diagnostic child : diagnostic.getChildren()) {
            if (child.getSeverity() >= Diagnostic.ERROR) {
                lines.add(normalize(child));
            }
            collect(child, lines);
        }
    }

    private static String normalize(Diagnostic diagnostic) {
        List<String> elements = new ArrayList<>();
        for (Object data : diagnostic.getData()) {
            if (data instanceof ENamedElement named) {
                elements.add(name(named));
            }
        }
        return severity(diagnostic.getSeverity())
                + " source=" + diagnostic.getSource() + "#" + diagnostic.getCode()
                + " | " + String.join(" ; ", elements);
    }

    private static String name(ENamedElement element) {
        if (element instanceof EStructuralFeature feature) {
            return MetamodelSignatureExtractor.qualifiedName(feature.getEContainingClass()) + "." + feature.getName();
        }
        if (element instanceof EClassifier classifier) {
            return MetamodelSignatureExtractor.qualifiedName(classifier);
        }
        if (element instanceof EPackage pkg) {
            return MetamodelSignatureExtractor.qualifiedName(pkg);
        }
        return element.eClass().getName() + ":" + element.getName();
    }

    private static String severity(int severity) {
        return switch (severity) {
            case Diagnostic.ERROR -> "ERROR";
            case Diagnostic.CANCEL -> "CANCEL";
            default -> "SEVERITY_" + severity;
        };
    }
}
