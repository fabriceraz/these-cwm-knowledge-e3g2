package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EOperation;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EParameter;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.ETypedElement;
import org.eclipse.emf.ecore.EcorePackage;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature.Entry;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Calcule la signature canonique d'un métamodèle Ecore.
 *
 * Sont pris en compte : paquetages (nsURI, nsPrefix), classes (abstraite,
 * interface, super-types dans l'ordre déclaré), types de données, énumérations
 * et littéraux, attributs, références (confinement, opposée) et opérations.
 * Les annotations Ecore (documentation) ne sont pas prises en compte.
 */
public final class MetamodelSignatureExtractor {

    public MetamodelSignature extract(EPackage root) {
        Objects.requireNonNull(root, "root must not be null");
        List<Entry> entries = new ArrayList<>();
        visitPackage(root, entries);
        return new MetamodelSignature(entries);
    }

    private void visitPackage(EPackage pkg, List<Entry> entries) {
        entries.add(new Entry(Kind.PACKAGE, qualifiedName(pkg),
                "nsURI=" + pkg.getNsURI() + " nsPrefix=" + pkg.getNsPrefix()));
        for (EClassifier classifier : pkg.getEClassifiers()) {
            visitClassifier(classifier, entries);
        }
        for (EPackage sub : pkg.getESubpackages()) {
            visitPackage(sub, entries);
        }
    }

    private void visitClassifier(EClassifier classifier, List<Entry> entries) {
        String qn = qualifiedName(classifier);
        if (classifier instanceof EClass eClass) {
            String supers = eClass.getESuperTypes().stream()
                    .map(MetamodelSignatureExtractor::qualifiedName)
                    .collect(Collectors.joining(",", "[", "]"));
            entries.add(new Entry(Kind.CLASS, qn,
                    "abstract=" + eClass.isAbstract() + " interface=" + eClass.isInterface() + " supertypes=" + supers));
            for (EStructuralFeature feature : eClass.getEStructuralFeatures()) {
                visitFeature(qn, feature, entries);
            }
            for (EOperation operation : eClass.getEOperations()) {
                String params = operation.getEParameters().stream()
                        .map(EParameter::getEType)
                        .map(MetamodelSignatureExtractor::qualifiedName)
                        .collect(Collectors.joining(","));
                entries.add(new Entry(Kind.OPERATION, qn + "." + operation.getName() + "(" + params + ")",
                        "returns=" + qualifiedName(operation.getEType()) + " " + multiplicity(operation)));
            }
        } else if (classifier instanceof EEnum eEnum) {
            entries.add(new Entry(Kind.ENUM, qn, "literals=" + eEnum.getELiterals().size()));
            for (EEnumLiteral literal : eEnum.getELiterals()) {
                entries.add(new Entry(Kind.LITERAL, qn + "." + literal.getName(),
                        "value=" + literal.getValue() + " literal=" + literal.getLiteral()));
            }
        } else if (classifier instanceof EDataType dataType) {
            entries.add(new Entry(Kind.DATATYPE, qn,
                    "instanceClass=" + dataType.getInstanceClassName() + " serializable=" + dataType.isSerializable()));
        }
    }

    private void visitFeature(String classQn, EStructuralFeature feature, List<Entry> entries) {
        String common = "type=" + qualifiedName(feature.getEType())
                + " " + multiplicity(feature)
                + " changeable=" + feature.isChangeable()
                + " volatile=" + feature.isVolatile()
                + " transient=" + feature.isTransient()
                + " derived=" + feature.isDerived()
                + " unsettable=" + feature.isUnsettable();
        String qn = classQn + "." + feature.getName();
        if (feature instanceof EReference ref) {
            entries.add(new Entry(Kind.REFERENCE, qn, common
                    + " containment=" + ref.isContainment()
                    + " opposite=" + (ref.getEOpposite() == null ? "-" : ref.getEOpposite().getName())
                    + " resolveProxies=" + ref.isResolveProxies()));
        } else if (feature instanceof EAttribute attr) {
            entries.add(new Entry(Kind.ATTRIBUTE, qn, common
                    + " id=" + attr.isID()
                    + " default=" + Objects.toString(attr.getDefaultValueLiteral(), "-")));
        }
    }

    private static String multiplicity(ETypedElement element) {
        return "[" + element.getLowerBound() + ".." + element.getUpperBound() + "]"
                + " ordered=" + element.isOrdered() + " unique=" + element.isUnique();
    }

    static String qualifiedName(EPackage pkg) {
        EPackage parent = pkg.getESuperPackage();
        return parent == null ? pkg.getName() : qualifiedName(parent) + "::" + pkg.getName();
    }

    static String qualifiedName(EClassifier classifier) {
        if (classifier == null) {
            return "void";
        }
        if (classifier.eIsProxy()) {
            return "PROXY<" + org.eclipse.emf.ecore.util.EcoreUtil.getURI(classifier) + ">";
        }
        EPackage pkg = classifier.getEPackage();
        if (pkg == null) {
            return "?::" + classifier.getName();
        }
        if (pkg == EcorePackage.eINSTANCE) {
            return "ecore::" + classifier.getName();
        }
        return qualifiedName(pkg) + "::" + classifier.getName();
    }
}
