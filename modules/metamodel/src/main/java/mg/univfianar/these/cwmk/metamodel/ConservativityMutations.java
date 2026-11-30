package mg.univfianar.these.cwmk.metamodel;

import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Condition;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Verdict;
import org.eclipse.emf.ecore.EAnnotation;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Tests de mutation du vérificateur S1–S4 (protocole E1.1) : chaque mutation injecte,
 * dans une copie du CWM étendu, une violation d'une condition de la proposition 4.2.
 * Les mutations M1 à M4 sont les quatre détections attendues ; C1 et C2 sont des
 * témoins qui ne doivent violer aucune condition.
 */
public final class ConservativityMutations {

    /** Copie mutable du CWM étendu (CWM et paquetages ajoutés copiés ensemble) et des invariants. */
    public static final class Copy {
        public final EPackage cwm;
        public final List<EPackage> knowledge;
        public final List<OclContexts.Invariant> invariants;

        Copy(EPackage cwm, List<EPackage> knowledge, List<OclContexts.Invariant> invariants) {
            this.cwm = cwm;
            this.knowledge = knowledge;
            this.invariants = new ArrayList<>(invariants);
        }

        public EClass cwmClass(String packageName, String className) {
            return (EClass) cwm.getESubpackages().stream().filter(p -> p.getName().equals(packageName))
                    .findFirst().orElseThrow().getEClassifier(className);
        }

        public EClass knowledgeClass(String packageName, String className) {
            return (EClass) knowledge.stream().filter(p -> p.getName().equals(packageName))
                    .findFirst().orElseThrow().getEClassifier(className);
        }
    }

    public record Mutation(String id, Condition target, boolean control, String description, Consumer<Copy> apply) {
    }

    public record Outcome(String id, Condition target, boolean control, String description,
                          Map<Condition, Verdict> verdicts, boolean asExpected) {
    }

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private ConservativityMutations() {
    }

    public static List<Mutation> all() {
        return List.of(
                new Mutation("M1", Condition.S1, false,
                        "Relational::Table rendue abstraite (élément d'origine modifié)",
                        c -> c.cwmClass("Relational", "Table").setAbstract(true)),
                new Mutation("M2", Condition.S2, false,
                        "AnnotatedElement insérée comme super-classe de Relational::Table",
                        c -> c.cwmClass("Relational", "Table").getESuperTypes()
                                .add(c.knowledgeClass("CoreExtension", "AnnotatedElement"))),
                new Mutation("M3", Condition.S3, false,
                        "attribut obligatoire ontologyUri [1..1] ajouté à Core::ModelElement",
                        c -> addAttribute(c, c.cwmClass("Core", "ModelElement"), "ontologyUri", 1)),
                new Mutation("M4", Condition.S4, false,
                        "invariant OCL ajouté de contexte Relational::Table",
                        c -> c.invariants.add(new OclContexts.Invariant("Relational::Table", "mutation"))),
                new Mutation("C1", Condition.S3, true,
                        "témoin : attribut facultatif [0..1] ajouté à Core::ModelElement (admis par S3)",
                        c -> addAttribute(c, c.cwmClass("Core", "ModelElement"), "ontologyUri", 0)),
                new Mutation("C2", Condition.S4, true,
                        "témoin : contrainte Ecore ajoutée sur Mapping::Correspondence (contexte nouveau)",
                        c -> addConstraint(c.knowledgeClass("Mapping", "Correspondence"), "mutationWitness")),
                new Mutation("M4b", Condition.S4, false,
                        "contrainte Ecore ajoutée sur Relational::Table",
                        c -> addConstraint(c.cwmClass("Relational", "Table"), "mutation")),
                new Mutation("M3b", Condition.S3, false,
                        "opposée [1..1] ajoutée côté CWM à Mapping::Correspondence.source",
                        ConservativityMutations::addMandatoryOpposite));
    }

    /** Applique chaque mutation à une copie fraîche et compare les verdicts à l'attendu. */
    public static List<Outcome> run(EPackage baseCwm, EPackage cwm, List<EPackage> knowledge,
                                    List<OclContexts.Invariant> invariants) {
        ConservativityConditionsChecker checker = new ConservativityConditionsChecker();
        List<Outcome> outcomes = new ArrayList<>();
        for (Mutation m : all()) {
            Copy copy = copy(cwm, knowledge, invariants);
            m.apply().accept(copy);
            Report report = checker.check(baseCwm, copy.cwm, copy.knowledge, copy.invariants);
            Map<Condition, Verdict> verdicts = new EnumMap<>(Condition.class);
            for (Condition c : Condition.values()) {
                verdicts.put(c, report.verdict(c));
            }
            boolean expected = m.control()
                    ? verdicts.values().stream().allMatch(v -> v == Verdict.SATISFIED)
                    : verdicts.get(m.target()) == Verdict.VIOLATED;
            outcomes.add(new Outcome(m.id(), m.target(), m.control(), m.description(), verdicts, expected));
        }
        return outcomes;
    }

    static Copy copy(EPackage cwm, List<EPackage> knowledge, List<OclContexts.Invariant> invariants) {
        List<EObject> roots = new ArrayList<>();
        roots.add(cwm);
        roots.addAll(knowledge);
        Collection<EObject> copies = EcoreUtil.copyAll(roots);
        List<EPackage> packages = copies.stream().map(EPackage.class::cast).toList();
        return new Copy(packages.get(0), new ArrayList<>(packages.subList(1, packages.size())), invariants);
    }

    private static void addAttribute(Copy c, EClass owner, String name, int lowerBound) {
        EAttribute a = F.createEAttribute();
        a.setName(name);
        a.setEType((EDataType) c.cwm.getESubpackages().stream().filter(p -> p.getName().equals("Core"))
                .findFirst().orElseThrow().getEClassifier("String"));
        a.setLowerBound(lowerBound);
        owner.getEStructuralFeatures().add(a);
    }

    private static void addConstraint(EClass owner, String name) {
        EAnnotation a = F.createEAnnotation();
        a.setSource("http://www.eclipse.org/emf/2002/Ecore");
        a.getDetails().put("constraints", name);
        owner.getEAnnotations().add(a);
    }

    private static void addMandatoryOpposite(Copy c) {
        EClass correspondence = c.knowledgeClass("Mapping", "Correspondence");
        EReference source = (EReference) correspondence.getEStructuralFeature("source");
        EReference back = F.createEReference();
        back.setName("correspondence");
        back.setEType(correspondence);
        back.setLowerBound(1);
        back.setUpperBound(-1);
        c.cwmClass("Core", "ModelElement").getEStructuralFeatures().add(back);
        source.setEOpposite(back);
        back.setEOpposite(source);
    }
}
