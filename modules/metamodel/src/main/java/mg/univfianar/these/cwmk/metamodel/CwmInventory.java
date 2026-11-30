package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Inventaire du CWM (phase 0 du protocole E1) : décompte des classifieurs par
 * paquetage et recherche des éléments que le chapitre 4 nomme.
 *
 * Un nom du chapitre s'écrit {@code Pkg::Classe}, {@code Pkg::Classe.feature}
 * (feature héritée comprise) ou {@code Pkg::Enum#littéral}. Les chemins de
 * paquetage sont relatifs à la racine {@code CWM}. La recherche est d'abord
 * exacte ; à défaut, le classifieur est cherché par son seul nom dans tout le
 * métamodèle, ce qui révèle les noms qualifiés différents du chapitre.
 */
public final class CwmInventory {

    public record PackageCount(String qualifiedName, int classes, int abstractClasses, int enums, int dataTypes) {
    }

    public enum Status {
        /** Nom qualifié du chapitre présent tel quel. */
        FOUND,
        /** Élément présent, mais sous un autre nom qualifié (paquetage différent). */
        FOUND_ELSEWHERE,
        /** Plusieurs classifieurs portent ce nom et aucun ne correspond exactement. */
        AMBIGUOUS,
        MISSING
    }

    public record ElementCheck(String chapterName, Status status, List<String> actualNames, String detail) {
    }

    private final EPackage root;

    public CwmInventory(EPackage root) {
        this.root = Objects.requireNonNull(root, "root must not be null");
    }

    public List<PackageCount> packageCounts() {
        List<PackageCount> counts = new ArrayList<>();
        collectCounts(root, counts);
        return counts;
    }

    private static void collectCounts(EPackage pkg, List<PackageCount> counts) {
        int classes = 0;
        int abstractClasses = 0;
        int enums = 0;
        int dataTypes = 0;
        for (EClassifier c : pkg.getEClassifiers()) {
            if (c instanceof EClass eClass) {
                classes++;
                if (eClass.isAbstract()) {
                    abstractClasses++;
                }
            } else if (c instanceof EEnum) {
                enums++;
            } else if (c instanceof EDataType) {
                dataTypes++;
            }
        }
        counts.add(new PackageCount(MetamodelSignatureExtractor.qualifiedName(pkg), classes, abstractClasses, enums, dataTypes));
        for (EPackage sub : pkg.getESubpackages()) {
            collectCounts(sub, counts);
        }
    }

    public List<ElementCheck> check(List<String> chapterNames) {
        return chapterNames.stream().map(this::check).toList();
    }

    public ElementCheck check(String chapterName) {
        int hash = chapterName.indexOf('#');
        int dot = chapterName.indexOf('.');
        if (hash >= 0) {
            return checkLiteral(chapterName, chapterName.substring(0, hash), chapterName.substring(hash + 1));
        }
        if (dot >= 0) {
            return checkFeature(chapterName, chapterName.substring(0, dot), chapterName.substring(dot + 1));
        }
        ClassifierMatch match = findClassifier(chapterName);
        return new ElementCheck(chapterName, match.status, match.names(), match.unique() == null ? "" : describe(match.unique()));
    }

    private ElementCheck checkFeature(String chapterName, String classifierName, String featureName) {
        ClassifierMatch match = findClassifier(classifierName);
        if (!(match.unique() instanceof EClass eClass)) {
            return new ElementCheck(chapterName, match.status == Status.MISSING ? Status.MISSING : Status.AMBIGUOUS,
                    match.names(), "classe introuvable ou ambiguë");
        }
        EStructuralFeature feature = eClass.getEStructuralFeature(featureName);
        if (feature == null) {
            return new ElementCheck(chapterName, Status.MISSING, List.of(), "aucune feature '" + featureName + "' (héritées comprises)");
        }
        String declaredIn = MetamodelSignatureExtractor.qualifiedName(feature.getEContainingClass());
        String actual = MetamodelSignatureExtractor.qualifiedName(eClass) + "." + featureName;
        return new ElementCheck(chapterName, match.status, List.of(actual),
                "déclarée dans " + declaredIn + ", type " + MetamodelSignatureExtractor.qualifiedName(feature.getEType())
                        + " [" + feature.getLowerBound() + ".." + feature.getUpperBound() + "]");
    }

    private ElementCheck checkLiteral(String chapterName, String enumName, String literalName) {
        ClassifierMatch match = findClassifier(enumName);
        if (!(match.unique() instanceof EEnum eEnum)) {
            return new ElementCheck(chapterName, match.status == Status.MISSING ? Status.MISSING : Status.AMBIGUOUS,
                    match.names(), "énumération introuvable ou ambiguë");
        }
        EEnumLiteral literal = eEnum.getEEnumLiteral(literalName);
        if (literal == null) {
            return new ElementCheck(chapterName, Status.MISSING, List.of(), "littéraux : " + literals(eEnum));
        }
        return new ElementCheck(chapterName, match.status,
                List.of(MetamodelSignatureExtractor.qualifiedName(eEnum) + "#" + literalName), "valeur " + literal.getValue());
    }

    private record ClassifierMatch(Status status, List<EClassifier> candidates) {
        EClassifier unique() {
            return candidates.size() == 1 ? candidates.get(0) : null;
        }

        List<String> names() {
            return candidates.stream().map(MetamodelSignatureExtractor::qualifiedName).toList();
        }
    }

    private ClassifierMatch findClassifier(String qualified) {
        int sep = qualified.lastIndexOf("::");
        String simpleName = sep >= 0 ? qualified.substring(sep + 2) : qualified;
        EPackage pkg = sep >= 0 ? findPackage(qualified.substring(0, sep)) : null;
        if (pkg != null && pkg.getEClassifier(simpleName) != null) {
            return new ClassifierMatch(Status.FOUND, List.of(pkg.getEClassifier(simpleName)));
        }
        List<EClassifier> byName = new ArrayList<>();
        collectByName(root, simpleName, byName);
        if (byName.isEmpty()) {
            return new ClassifierMatch(Status.MISSING, byName);
        }
        return new ClassifierMatch(byName.size() == 1 ? Status.FOUND_ELSEWHERE : Status.AMBIGUOUS, byName);
    }

    /** Recherche exacte (sensible à la casse) d'un chemin de paquetages sous la racine. */
    private EPackage findPackage(String path) {
        EPackage current = root;
        for (String segment : path.split("::")) {
            current = current.getESubpackages().stream()
                    .filter(p -> p.getName().equals(segment))
                    .findFirst().orElse(null);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private static void collectByName(EPackage pkg, String name, List<EClassifier> out) {
        EClassifier c = pkg.getEClassifier(name);
        if (c != null) {
            out.add(c);
        }
        for (EPackage sub : pkg.getESubpackages()) {
            collectByName(sub, name, out);
        }
    }

    /** Description d'un classifieur : super-types et features (héritées comprises) pour une classe. */
    static String describe(EClassifier classifier) {
        if (classifier instanceof EEnum eEnum) {
            return "énumération : " + literals(eEnum);
        }
        if (!(classifier instanceof EClass eClass)) {
            return "type de données";
        }
        String supers = eClass.getESuperTypes().stream()
                .map(MetamodelSignatureExtractor::qualifiedName).collect(Collectors.joining(", "));
        String own = eClass.getEStructuralFeatures().stream()
                .map(CwmInventory::featureLabel).collect(Collectors.joining(", "));
        return (eClass.isAbstract() ? "abstraite ; " : "") + "super-types : " + supers
                + " ; features propres : " + (own.isEmpty() ? "aucune" : own);
    }

    /** Toutes les features d'une classe, héritées comprises, avec leur classe de déclaration. */
    public static List<String> allFeatures(EClass eClass) {
        return eClass.getEAllStructuralFeatures().stream()
                .map(f -> featureLabel(f) + " @" + f.getEContainingClass().getName())
                .toList();
    }

    private static String featureLabel(EStructuralFeature f) {
        String kind = f instanceof EReference ? "→" : ":";
        return f.getName() + kind + f.getEType().getName() + "[" + f.getLowerBound() + ".." + f.getUpperBound() + "]";
    }

    private static String literals(EEnum eEnum) {
        return eEnum.getELiterals().stream().map(EEnumLiteral::getName).collect(Collectors.joining(", "));
    }

    /** Classe désignée sans ambiguïté par ce nom (exact ou, à défaut, unique dans le métamodèle), sinon null. */
    public EClass findClass(String qualified) {
        ClassifierMatch match = findClassifier(qualified);
        return match.unique() instanceof EClass eClass ? eClass : null;
    }

    /** Classifieur au nom qualifié exact (relatif à la racine CWM), sinon null. */
    public EClassifier findClassifierExactly(String qualified) {
        int sep = qualified.lastIndexOf("::");
        EPackage pkg = sep >= 0 ? findPackage(qualified.substring(0, sep)) : root;
        return pkg == null ? null : pkg.getEClassifier(qualified.substring(sep + 2));
    }
}
