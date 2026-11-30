package mg.univfianar.these.cwmk.metamodel;

import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker.Change;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature.Kind;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EAnnotation;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Vérificateur des conditions suffisantes de conservativité (S1)–(S4) de la
 * proposition 4.2, appliqué au CWM étendu (corollaire 4.3).
 *
 * <ul>
 *   <li>(S1) toute métaclasse, propriété, énumération et contrainte du CWM d'origine est
 *       présente et identique (nom, type, multiplicité, caractère abstrait, super-types) ;</li>
 *   <li>(S2) toute généralisation ajoutée a pour sous-classe une métaclasse nouvelle ;</li>
 *   <li>(S3) toute propriété ajoutée à une métaclasse d'origine a une multiplicité minimale nulle
 *       (idéalement : aucune propriété ajoutée) ;</li>
 *   <li>(S4) toute contrainte ajoutée (invariant Complete OCL ou annotation de contrainte Ecore)
 *       a pour contexte une métaclasse nouvelle.</li>
 * </ul>
 * Le métamodèle étendu est donné par le CWM tel qu'il figure dans le référentiel étendu et par
 * les paquetages ajoutés ; le CWM d'origine est chargé indépendamment.
 */
public final class ConservativityConditionsChecker {

    public enum Condition { S1, S2, S3, S4 }

    public enum Verdict { SATISFIED, VIOLATED, UNDETERMINED }

    /** Élément en cause : sévérité VIOLATION (la condition échoue), TOLERATED (admis) ou INFO. */
    public record Finding(String severity, String element, String detail) {
    }

    public record ConditionResult(Condition condition, Verdict verdict, List<Finding> findings) {
        public List<Finding> violations() {
            return findings.stream().filter(f -> f.severity().equals("VIOLATION")).toList();
        }
    }

    /** Lien d'une métaclasse nouvelle vers une métaclasse d'origine (généralisation ou référence). */
    public record CwmLink(String kind, String from, String to, String multiplicity, boolean bidirectional) {
    }

    public record Report(Map<Condition, ConditionResult> conditions, boolean conservative,
                         List<CwmLink> linksToCwm, List<String> classesNotUnderAnnotatedElement,
                         int baseSignatureEntries, String baseSignatureSha256) {

        public Verdict verdict(Condition c) {
            return conditions.get(c).verdict();
        }
    }

    /** Sources d'annotations Ecore qui portent des contraintes (Ecore, délégués OCL). */
    static boolean isConstraintAnnotation(EAnnotation a) {
        String source = Objects.toString(a.getSource(), "");
        return (source.equals("http://www.eclipse.org/emf/2002/Ecore") && a.getDetails().containsKey("constraints"))
                || source.contains("/OCL");
    }

    public Report check(EPackage baseCwm, EPackage extendedCwm, List<EPackage> addedPackages,
                        List<OclContexts.Invariant> addedInvariants) {
        Objects.requireNonNull(baseCwm, "baseCwm must not be null");
        Objects.requireNonNull(extendedCwm, "extendedCwm must not be null");
        MetamodelSignatureExtractor extractor = new MetamodelSignatureExtractor();
        MetamodelSignature baseSig = extractor.extract(baseCwm);
        ConservativeExtensionChecker.Report diff = new ConservativeExtensionChecker().compare(baseSig, extractor.extract(extendedCwm));

        Map<String, EClass> baseClasses = classesByName(List.of(baseCwm));
        Map<String, EClass> extClasses = classesByName(concat(extendedCwm, addedPackages));
        Map<Condition, ConditionResult> results = new LinkedHashMap<>();
        results.put(Condition.S1, s1(diff, baseCwm, extendedCwm));
        results.put(Condition.S2, s2(baseClasses, extClasses));
        results.put(Condition.S3, s3(diff, baseClasses, extClasses));
        results.put(Condition.S4, s4(baseCwm, extendedCwm, addedPackages, addedInvariants, baseClasses));

        List<CwmLink> links = new ArrayList<>();
        List<String> notUnderAnnotated = new ArrayList<>();
        for (Map.Entry<String, EClass> e : extClasses.entrySet()) {
            if (baseClasses.containsKey(e.getKey())) {
                continue;
            }
            EClass c = e.getValue();
            boolean onlyOriginalSupers = !c.getESuperTypes().isEmpty();
            for (EClass s : c.getESuperTypes()) {
                String sn = MetamodelSignatureExtractor.qualifiedName(s);
                if (baseClasses.containsKey(sn)) {
                    links.add(new CwmLink("generalization", e.getKey(), sn, "", false));
                } else {
                    onlyOriginalSupers = false;
                }
            }
            // Corollaire 4.3 : toute métaclasse nouvelle spécialise AnnotatedElement ou une métaclasse nouvelle.
            if ((c.getESuperTypes().isEmpty() || onlyOriginalSupers) && !c.getName().equals("AnnotatedElement")) {
                notUnderAnnotated.add(e.getKey());
            }
            for (EReference r : c.getEReferences()) {
                String tn = MetamodelSignatureExtractor.qualifiedName(r.getEReferenceType());
                if (baseClasses.containsKey(tn)) {
                    links.add(new CwmLink("reference", e.getKey() + "." + r.getName(), tn,
                            "[" + r.getLowerBound() + ".." + r.getUpperBound() + "]", r.getEOpposite() != null));
                }
            }
        }
        boolean conservative = results.values().stream().allMatch(r -> r.verdict() == Verdict.SATISFIED);
        return new Report(results, conservative, links, notUnderAnnotated, baseSig.entries().size(), baseSig.sha256());
    }

    // ------------------------------------------------------------------ (S1)

    private static ConditionResult s1(ConservativeExtensionChecker.Report diff, EPackage baseCwm, EPackage extendedCwm) {
        List<Finding> findings = new ArrayList<>();
        for (ConservativeExtensionChecker.Difference d : diff.differences()) {
            if (d.change() == Change.REMOVED) {
                findings.add(new Finding("VIOLATION", d.kind() + " " + d.qualifiedName(), "supprimé : " + d.before()));
            } else if (d.change() == Change.MODIFIED) {
                findings.add(new Finding("VIOLATION", d.kind() + " " + d.qualifiedName(),
                        "modifié : " + d.before() + " -> " + d.after()));
            } else if (d.change() == Change.ADDED_TO_EXISTING_PACKAGE) {
                findings.add(new Finding("INFO", d.kind() + " " + d.qualifiedName(), "ajouté dans un paquetage d'origine"));
            }
        }
        // Contraintes d'origine (annotations Ecore) : présentes et identiques.
        Map<String, String> base = constraintAnnotations(baseCwm);
        Map<String, String> ext = constraintAnnotations(extendedCwm);
        base.forEach((owner, text) -> {
            if (!text.equals(ext.get(owner))) {
                findings.add(new Finding("VIOLATION", "CONSTRAINT " + owner, "contrainte d'origine supprimée ou modifiée"));
            }
        });
        if (base.isEmpty()) {
            findings.add(new Finding("INFO", "CONSTRAINT *",
                    "le CWM d'origine (Ecore) ne porte aucune contrainte : K = ∅ dans ce métamodèle"));
        }
        return result(Condition.S1, findings);
    }

    // ------------------------------------------------------------------ (S2)

    private static ConditionResult s2(Map<String, EClass> baseClasses, Map<String, EClass> extClasses) {
        List<Finding> findings = new ArrayList<>();
        for (Map.Entry<String, EClass> e : extClasses.entrySet()) {
            EClass original = baseClasses.get(e.getKey());
            if (original == null) {
                continue; // métaclasse nouvelle : toute généralisation est admise
            }
            Set<String> before = supertypeNames(original);
            for (String s : supertypeNames(e.getValue())) {
                if (!before.contains(s)) {
                    findings.add(new Finding("VIOLATION", e.getKey() + " ≺ " + s,
                            "généralisation ajoutée à une métaclasse d'origine"));
                }
            }
        }
        return result(Condition.S2, findings);
    }

    // ------------------------------------------------------------------ (S3)

    private static ConditionResult s3(ConservativeExtensionChecker.Report diff, Map<String, EClass> baseClasses,
                                      Map<String, EClass> extClasses) {
        List<Finding> findings = new ArrayList<>();
        for (ConservativeExtensionChecker.Difference d : diff.differences()) {
            if (d.change() != Change.ADDED_TO_EXISTING_CLASSIFIER) {
                continue;
            }
            if (d.kind() == Kind.LITERAL) {
                findings.add(new Finding("VIOLATION", d.qualifiedName(), "littéral ajouté à une énumération d'origine"));
                continue;
            }
            String owner = d.qualifiedName().substring(0, d.qualifiedName().indexOf('.'));
            String featureName = d.qualifiedName().substring(d.qualifiedName().indexOf('.') + 1);
            EClass c = extClasses.get(owner);
            EStructuralFeature f = c == null ? null : c.getEStructuralFeature(featureName);
            if (f == null) {
                findings.add(new Finding("VIOLATION", d.qualifiedName(), "membre ajouté : " + d.after()));
            } else if (f.getLowerBound() > 0) {
                findings.add(new Finding("VIOLATION", d.qualifiedName(),
                        "propriété ajoutée de multiplicité minimale " + f.getLowerBound()));
            } else {
                findings.add(new Finding("TOLERATED", d.qualifiedName(),
                        "propriété ajoutée de multiplicité minimale nulle (admise par S3, à éviter)"));
            }
        }
        return result(Condition.S3, findings);
    }

    // ------------------------------------------------------------------ (S4)

    private static ConditionResult s4(EPackage baseCwm, EPackage extendedCwm, List<EPackage> addedPackages,
                                      List<OclContexts.Invariant> invariants, Map<String, EClass> baseClasses) {
        List<Finding> findings = new ArrayList<>();
        Map<String, String> baseConstraints = constraintAnnotations(baseCwm);
        constraintAnnotations(extendedCwm).forEach((owner, text) -> {
            if (!text.equals(baseConstraints.get(owner))) {
                findings.add(new Finding("VIOLATION", "CONSTRAINT " + owner,
                        "contrainte Ecore ajoutée sur une métaclasse d'origine : " + text));
            }
        });
        for (EPackage p : addedPackages) {
            constraintAnnotations(p).keySet().forEach(owner ->
                    findings.add(new Finding("INFO", "CONSTRAINT " + owner, "contrainte Ecore sur une métaclasse nouvelle")));
        }
        for (OclContexts.Invariant inv : invariants) {
            String label = "inv " + inv.name() + " (context " + inv.context() + ")";
            EClassifier ctx = resolveContext(inv.context(), extendedCwm, addedPackages);
            if (ctx == null) {
                findings.add(new Finding("UNRESOLVED", label, "contexte introuvable dans le métamodèle étendu"));
            } else if (baseClasses.containsKey(MetamodelSignatureExtractor.qualifiedName(ctx))) {
                findings.add(new Finding("VIOLATION", label,
                        "contexte d'origine " + MetamodelSignatureExtractor.qualifiedName(ctx)));
            } else {
                findings.add(new Finding("INFO", label, "contexte nouveau " + MetamodelSignatureExtractor.qualifiedName(ctx)));
            }
        }
        return result(Condition.S4, findings);
    }

    /**
     * Résout un contexte OCL : d'abord dans les paquetages ajoutés (premier segment = paquetage
     * racine), puis dans le CWM, avec ou sans le préfixe {@code CWM::}.
     */
    static EClassifier resolveContext(String qualified, EPackage cwm, List<EPackage> added) {
        String[] parts = qualified.split("::");
        for (EPackage root : added) {
            if (root.getName().equals(parts[0])) {
                EClassifier c = lookup(root, parts, 1);
                if (c != null) {
                    return c;
                }
            }
        }
        int start = parts[0].equals(cwm.getName()) ? 1 : 0;
        return lookup(cwm, parts, start);
    }

    private static EClassifier lookup(EPackage root, String[] parts, int start) {
        EPackage current = root;
        for (int i = start; i < parts.length - 1; i++) {
            String segment = parts[i];
            current = current.getESubpackages().stream().filter(p -> p.getName().equals(segment)).findFirst().orElse(null);
            if (current == null) {
                return null;
            }
        }
        return current.getEClassifier(parts[parts.length - 1]);
    }

    // ------------------------------------------------------------------

    private static ConditionResult result(Condition c, List<Finding> findings) {
        Verdict v;
        if (findings.stream().anyMatch(f -> f.severity().equals("VIOLATION"))) {
            v = Verdict.VIOLATED;
        } else if (findings.stream().anyMatch(f -> f.severity().equals("UNRESOLVED"))) {
            v = Verdict.UNDETERMINED;
        } else {
            v = Verdict.SATISFIED;
        }
        return new ConditionResult(c, v, List.copyOf(findings));
    }

    private static List<EPackage> concat(EPackage first, List<EPackage> rest) {
        List<EPackage> all = new ArrayList<>();
        all.add(first);
        all.addAll(rest);
        return all;
    }

    static Map<String, EClass> classesByName(List<EPackage> roots) {
        Map<String, EClass> classes = new TreeMap<>();
        for (EPackage root : roots) {
            collect(root, classes);
        }
        return classes;
    }

    private static void collect(EPackage pkg, Map<String, EClass> out) {
        for (EClassifier c : pkg.getEClassifiers()) {
            if (c instanceof EClass eClass) {
                out.put(MetamodelSignatureExtractor.qualifiedName(eClass), eClass);
            }
        }
        pkg.getESubpackages().forEach(sub -> collect(sub, out));
    }

    private static Set<String> supertypeNames(EClass c) {
        return c.getESuperTypes().stream().map(MetamodelSignatureExtractor::qualifiedName)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /** Annotations de contrainte par élément propriétaire (nom qualifié), texte normalisé. */
    static Map<String, String> constraintAnnotations(EPackage root) {
        Map<String, String> out = new TreeMap<>();
        TreeIterator<EObject> it = root.eAllContents();
        while (it.hasNext()) {
            EObject o = it.next();
            if (o instanceof EAnnotation a && isConstraintAnnotation(a) && a.getEModelElement() instanceof EClassifier owner) {
                String text = a.getSource() + " " + new TreeMap<>(a.getDetails().map());
                out.merge(MetamodelSignatureExtractor.qualifiedName(owner), text, (x, y) -> x + " | " + y);
            }
        }
        return out;
    }
}
