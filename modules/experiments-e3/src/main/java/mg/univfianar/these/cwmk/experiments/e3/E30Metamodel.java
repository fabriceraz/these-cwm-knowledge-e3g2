package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.experiments.e2.E21Conservativity;
import mg.univfianar.these.cwmk.governance.GovernanceInvariants;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodelBuilder;
import mg.univfianar.these.cwmk.learning.LearningInvariantCases;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Condition;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Verdict;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignatureExtractor;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.OclContexts;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.ecore.EAnnotation;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.EcoreFactory;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Expérience E3.0 — métamodèle de gouvernance (section 6.3, figure 6.3) et conservativité (corollaire 6.6) :
 * <ol>
 *   <li>structure : les onze métaclasses et la propriété {@code policy} de ReinjectionDecision, sans opération, sous
 *       AnnotatedElement, références unidirectionnelles ;</li>
 *   <li>conditions (S1)–(S4) relativement au CWM 1.1, pour la couche Knowledge, Learning et Reinjection d'E3 et les
 *       invariants des codes 4.1 à 4.7, 5.1 à 5.4, 6.1 et 6.2 ;</li>
 *   <li>mutations : celles d'E2.1 (dont celles d'E1.1), plus une par condition visant les références nouvelles du
 *       chapitre 6, et deux témoins ;</li>
 *   <li>comparaison avec Learning et Reinjection du chapitre 5 (models/learning, E2) : (S4) n'y est pas attendue
 *       (invariant connexionCausale, section 6.3.7) ;</li>
 *   <li>non-régression : les modèles du dépôt (models/**.xmi) se chargent avec les mêmes diagnostics sous les
 *       métamodèles d'E2 et d'E3 ; les cas des invariants des codes 5.1 à 5.4 (E2.1) donnent les mêmes verdicts ;
 *       les invariants des codes 6.1 et 6.2 y sont évalués.</li>
 * </ol>
 * Sorties : results/E3/E3.0-metamodele.json, results/E3/E3.0-mutations.csv.
 */
public final class E30Metamodel {

    static final String KNOWLEDGE_OCL = "spec/knowledge-layer.ocl";
    static final String LEARNING_OCL = "spec/learning-reinjection.ocl";

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    private E30Metamodel() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve(System.getProperty("e30.results", "results/E3")));

        EPackage baseCwm = new MetamodelLoader().loadCwm();
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        LearningMetamodel.Extended e2 = LearningMetamodel.load();
        String learningOcl = Files.readString(root.resolve(LEARNING_OCL), StandardCharsets.UTF_8);
        String governanceOcl = Files.readString(root.resolve(E30Invariants.GOVERNANCE_OCL), StandardCharsets.UTF_8);
        LearningInvariants learningInvariants = new LearningInvariants(learningOcl, mm.cwm(), mm.addedPackages());
        GovernanceInvariants governanceInvariants = new GovernanceInvariants(governanceOcl, mm.cwm(), mm.addedPackages());
        List<OclContexts.Invariant> invariants = new ArrayList<>(
                OclContexts.parse(Files.readString(root.resolve(KNOWLEDGE_OCL), StandardCharsets.UTF_8)));
        learningInvariants.invariants().forEach(i -> invariants.add(new OclContexts.Invariant(i.context(), i.name())));
        governanceInvariants.invariants().forEach(i -> invariants.add(new OclContexts.Invariant(i.context(), i.name())));

        // 1. Structure (figure 6.3, section 6.3.1).
        Map<String, Object> structure = structure(mm, e2);

        // 2. Relativement au CWM 1.1.
        ConservativityConditionsChecker checker = new ConservativityConditionsChecker();
        Report report = checker.check(baseCwm, mm.cwm(), mm.addedPackages(), invariants);

        // 3. Mutations.
        List<Map<String, Object>> mutations = new ArrayList<>();
        for (E21Conservativity.Mutation m : mutations()) {
            E21Conservativity.Copy copy = copy(mm, invariants);
            m.apply().accept(copy);
            Report r = checker.check(baseCwm, copy.cwm(), copy.added(), copy.invariants());
            Map<Condition, Verdict> verdicts = new EnumMap<>(Condition.class);
            for (Condition c : Condition.values()) {
                verdicts.put(c, r.verdict(c));
            }
            boolean expected = m.control()
                    ? verdicts.values().stream().allMatch(v -> v == Verdict.SATISFIED)
                    : verdicts.get(m.target()) == Verdict.VIOLATED;
            mutations.add(RunMetadata.ordered("id", m.id(), "target", m.target(), "control", m.control(),
                    "description", m.description(), "verdicts", verdicts, "asExpected", expected));
        }

        // 4. Relativement à Learning et Reinjection du chapitre 5.
        ConservativeExtensionChecker.Report vsChapter5 = new ConservativeExtensionChecker()
                .compare(signature(e2.learningPackages()), signature(mm.learningPackages()));
        List<String> chapter5Contexts = new ArrayList<>();
        for (GovernanceInvariants.Invariant i : governanceInvariants.invariants()) {
            String metaclass = i.context().substring(i.context().lastIndexOf(':') + 1);
            if (e2.learningPackages().stream().anyMatch(p -> p.getName().equals(i.context().split("::")[0])
                    && p.getEClassifier(metaclass) != null)) {
                chapter5Contexts.add(i.id() + " (context " + i.context() + ")");
            }
        }

        // 5. Non-régression.
        Map<String, Object> nonRegression = nonRegression(root, mm, e2, learningOcl, governanceInvariants);

        Map<String, Object> config = new LinkedHashMap<>();
        for (String f : List.of(ProjectRoot.CWM_ECORE, KnowledgeMetamodel.KNOWLEDGE_ECORE, LearningMetamodel.LEARNING_ECORE,
                LearningMetamodel.REINJECTION_ECORE, GovernanceMetamodel.LEARNING_ECORE, GovernanceMetamodel.REINJECTION_ECORE,
                KNOWLEDGE_OCL, LEARNING_OCL, E30Invariants.GOVERNANCE_OCL)) {
            config.put(f, E3Files.sha256(root.resolve(f)));
        }

        long injected = mutations.stream().filter(m -> !(Boolean) m.get("control")).count();
        long detected = mutations.stream().filter(m -> !(Boolean) m.get("control") && (Boolean) m.get("asExpected")).count();
        long controls = mutations.stream().filter(m -> (Boolean) m.get("control")).count();
        long controlsOk = mutations.stream().filter(m -> (Boolean) m.get("control") && (Boolean) m.get("asExpected")).count();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E3.0/metamodele", config));
        out.put("structure", structure);
        Map<String, Object> verdicts = new LinkedHashMap<>();
        for (Condition c : Condition.values()) {
            verdicts.put(c.name(), report.verdict(c));
        }
        out.put("relativeToCwm11", RunMetadata.ordered("conservative", report.conservative(), "verdicts", verdicts,
                "conditions", report.conditions(), "linksToCwm", report.linksToCwm(),
                "classesNotUnderAnnotatedElement", report.classesNotUnderAnnotatedElement(),
                "addedMetaclasses", E3Files.metaclassCounts(mm.addedPackages())));
        out.put("mutations", mutations);
        out.put("mutationSummary", RunMetadata.ordered("injected", injected, "detected", detected, "controls", controls,
                "controlsAccepted", controlsOk));
        out.put("relativeToReinjectionChapter5", RunMetadata.ordered(
                "differences", vsChapter5.differences(), "countByChange", vsChapter5.countByChange(),
                "invariantsWithChapter5Context", chapter5Contexts,
                "s4", chapter5Contexts.isEmpty() ? "satisfaite" : "non satisfaite",
                "note", "section 6.3.7 : (S4) n'est pas satisfaite vis-à-vis du paquetage Reinjection du chapitre 5"
                        + " (invariant connexionCausale de contexte ReinjectionDecision) ; la propriété policy [0..1] est"
                        + " ajoutée à ReinjectionDecision et KnowledgeFamily reçoit le littéral assertion (D3-2) ; la"
                        + " conformité des modèles antérieurs est vérifiée directement (nonRegression)"));
        out.put("nonRegression", nonRegression);
        boolean structureOk = (Boolean) structure.get("asSpecified");
        boolean conform = structureOk && report.conservative() && detected == injected && controlsOk == controls
                && (Boolean) nonRegression.get("conform") && !chapter5Contexts.isEmpty();
        out.put("verdict", RunMetadata.ordered("criterion",
                "section 6.3, figure 6.3 : onze métaclasses, aucune opération ; corollaire 6.6 : S1–S4 vis-à-vis du CWM 1.1,"
                        + " mutations détectées, témoins acceptés, (S4) non satisfaite vis-à-vis du paquetage Reinjection du"
                        + " chapitre 5, constatée ; modèles d'E2 conformes", "value", conform ? "conforme" : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E3.0-metamodele.json").toFile(), out);
        Files.writeString(results.resolve("E3.0-mutations.csv"), csv(mutations), StandardCharsets.UTF_8);

        System.out.printf("[E3.0] structure %s ; CWM 1.1 : S1=%s S2=%s S3=%s S4=%s ; mutations %d/%d, témoins %d/%d ;"
                        + " vs chapitre 5 : %d différence(s), invariants de contexte ch. 5 : %s ; non-régression %s ; verdict %s%n",
                structureOk ? "conforme" : "en écart", report.verdict(Condition.S1), report.verdict(Condition.S2),
                report.verdict(Condition.S3), report.verdict(Condition.S4), detected, injected, controlsOk, controls,
                vsChapter5.differences().size(), chapter5Contexts, nonRegression.get("conform"),
                conform ? "conforme" : "en écart");
    }

    /** Onze métaclasses nouvelles, propriété policy, aucune opération, sous AnnotatedElement, sans opposée. */
    static Map<String, Object> structure(LearningMetamodel.Extended mm, LearningMetamodel.Extended e2) {
        List<String> missing = new ArrayList<>();
        List<String> alreadyInChapter5 = new ArrayList<>();
        for (String name : GovernanceMetamodelBuilder.GOVERNANCE_METACLASSES) {
            if (!(mm.reinjection().getEClassifier(name) instanceof EClass)) {
                missing.add(name);
            }
            if (e2.reinjection().getEClassifier(name) != null) {
                alreadyInChapter5.add(name);
            }
        }
        List<String> added = new ArrayList<>();
        for (EClassifier c : mm.reinjection().getEClassifiers()) {
            if (c instanceof EClass && e2.reinjection().getEClassifier(c.getName()) == null) {
                added.add(c.getName());
            }
        }
        List<String> withOperations = new ArrayList<>();
        List<String> notUnderAnnotatedElement = new ArrayList<>();
        List<String> withOpposite = new ArrayList<>();
        for (EPackage p : mm.learningPackages()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (c instanceof EClass e) {
                    if (!e.getEOperations().isEmpty()) {
                        withOperations.add(e.getName());
                    }
                    if (e.getEAllSuperTypes().stream().noneMatch(s -> s.getName().equals("AnnotatedElement"))) {
                        notUnderAnnotatedElement.add(e.getName());
                    }
                    for (EReference r : e.getEReferences()) {
                        if (r.getEOpposite() != null) {
                            withOpposite.add(e.getName() + "." + r.getName());
                        }
                    }
                }
            }
        }
        EClass decision = (EClass) mm.reinjection().getEClassifier("ReinjectionDecision");
        EStructuralFeature policy = decision.getEStructuralFeature("policy");
        String policyMultiplicity = policy == null ? null : policy.getLowerBound() + ".." + policy.getUpperBound();
        List<String> containments = new ArrayList<>();
        for (String name : GovernanceMetamodelBuilder.GOVERNANCE_METACLASSES) {
            if (mm.reinjection().getEClassifier(name) instanceof EClass e) {
                e.getEReferences().stream().filter(EReference::isContainment)
                        .forEach(r -> containments.add(name + "." + r.getName()));
            }
        }
        boolean ok = missing.isEmpty() && alreadyInChapter5.isEmpty() && added.size() == (GovernanceMetamodel.g2Traces() ? 12 : 11) && withOperations.isEmpty()
                && notUnderAnnotatedElement.isEmpty() && withOpposite.isEmpty() && "0..1".equals(policyMultiplicity);
        return RunMetadata.ordered("expectedMetaclasses", GovernanceMetamodelBuilder.GOVERNANCE_METACLASSES,
                "addedMetaclasses", added, "addedCount", added.size(), "missing", missing,
                "alreadyInChapter5", alreadyInChapter5, "enumerations", GovernanceMetamodelBuilder.GOVERNANCE_ENUMERATIONS,
                "metaclassesWithOperations", withOperations, "notUnderAnnotatedElement", notUnderAnnotatedElement,
                "referencesWithOpposite", withOpposite, "reinjectionDecisionPolicy", policyMultiplicity,
                "containments", containments,
                "knowledgeFamily", ((org.eclipse.emf.ecore.EEnum) mm.learning().getEClassifier("KnowledgeFamily"))
                        .getELiterals().stream().map(l -> l.getName()).toList(),
                "asSpecified", ok);
    }

    /** Mutations d'E2.1 (dont celles d'E1.1), rejouées sur le métamodèle d'E3, et mutations propres au chapitre 6. */
    static List<E21Conservativity.Mutation> mutations() {
        List<E21Conservativity.Mutation> all = new ArrayList<>();
        for (E21Conservativity.Mutation m : E21Conservativity.mutations()) {
            all.add(new E21Conservativity.Mutation("E2-" + m.id(), m.target(), m.control(),
                    m.description() + " (mutation d'E2.1)", m.apply()));
        }
        all.add(new E21Conservativity.Mutation("G1", Condition.S1, false,
                "WarehouseOperation::ChangeRequest.completionDate rendue obligatoire [1..1]",
                c -> c.cls("WarehouseOperation::ChangeRequest").getEStructuralFeature("completionDate").setLowerBound(1)));
        all.add(new E21Conservativity.Mutation("G2", Condition.S2, false,
                "Reinjection::RevisionSignal insérée comme super-classe de WarehouseOperation::ChangeRequest",
                c -> c.cls("WarehouseOperation::ChangeRequest").getESuperTypes().add(c.cls("Reinjection::RevisionSignal"))));
        all.add(new E21Conservativity.Mutation("G3", Condition.S3, false,
                "opposée [1..*] ajoutée côté CWM à Reinjection::RevisionSignal.request", E30Metamodel::addOppositeOnRequest));
        all.add(new E21Conservativity.Mutation("G4", Condition.S4, false, "invariant OCL ajouté de contexte Core::ModelElement",
                c -> c.invariants().add(new OclContexts.Invariant("Core::ModelElement", "mutationGouvernance"))));
        all.add(new E21Conservativity.Mutation("GC1", Condition.S4, true,
                "témoin : contrainte Ecore ajoutée sur Reinjection::GovernanceDecision (contexte nouveau)",
                c -> addConstraint(c.cls("Reinjection::GovernanceDecision"), "mutationWitness")));
        all.add(new E21Conservativity.Mutation("GC2", Condition.S3, true,
                "témoin : référence facultative [0..1] de Reinjection::StrategyEvaluation vers ChangeRequest (côté nouveau)",
                c -> {
                    EReference r = F.createEReference();
                    r.setName("witness");
                    r.setEType(c.cls("WarehouseOperation::ChangeRequest"));
                    c.cls("Reinjection::StrategyEvaluation").getEStructuralFeatures().add(r);
                }));
        if (GovernanceMetamodel.auditTraces()) {
            all.addAll(auditMutations());
        }
        return all;
    }

    /** Option d'E4 : une mutation par condition visant les ajouts B1 à B8, et un témoin. */
    private static List<E21Conservativity.Mutation> auditMutations() {
        List<E21Conservativity.Mutation> all = new ArrayList<>();
        all.add(new E21Conservativity.Mutation("A1", Condition.S1, false,
                "WarehouseOperation::ChangeRequest.completed rendue facultative [0..1]",
                c -> c.cls("WarehouseOperation::ChangeRequest").getEStructuralFeature("completed").setLowerBound(0)));
        all.add(new E21Conservativity.Mutation("A2", Condition.S2, false,
                "Learning::ModelExplanation insérée comme super-classe de WarehouseOperation::ChangeRequest",
                c -> c.cls("WarehouseOperation::ChangeRequest").getESuperTypes().add(c.cls("Learning::ModelExplanation"))));
        all.add(new E21Conservativity.Mutation("A3", Condition.S3, false,
                "opposée [1..*] ajoutée côté CWM à Reinjection::ChangeRequest vers Learning::ModelExplanation", c -> {
            EClass explanation = c.cls("Learning::ModelExplanation");
            EReference out = F.createEReference();
            out.setName("request");
            out.setEType(c.cls("WarehouseOperation::ChangeRequest"));
            explanation.getEStructuralFeatures().add(out);
            EReference back = F.createEReference();
            back.setName("explanation");
            back.setEType(explanation);
            back.setLowerBound(1);
            back.setUpperBound(-1);
            c.cls("WarehouseOperation::ChangeRequest").getEStructuralFeatures().add(back);
            out.setEOpposite(back);
            back.setEOpposite(out);
        }));
        all.add(new E21Conservativity.Mutation("A4", Condition.S4, false, "invariant OCL ajouté de contexte Core::Namespace",
                c -> c.invariants().add(new OclContexts.Invariant("Core::Namespace", "mutationAudit"))));
        all.add(new E21Conservativity.Mutation("AC1", Condition.S4, true,
                "témoin : contrainte Ecore ajoutée sur Learning::FeatureAttribution (contexte nouveau)",
                c -> addConstraint(c.cls("Learning::FeatureAttribution"), "mutationWitness")));
        return all;
    }

    private static void addOppositeOnRequest(E21Conservativity.Copy c) {
        EClass signal = c.cls("Reinjection::RevisionSignal");
        EReference request = (EReference) signal.getEStructuralFeature("request");
        EReference back = F.createEReference();
        back.setName("revisionSignal");
        back.setEType(signal);
        back.setLowerBound(1);
        back.setUpperBound(-1);
        c.cls("WarehouseOperation::ChangeRequest").getEStructuralFeatures().add(back);
        request.setEOpposite(back);
        back.setEOpposite(request);
    }

    private static void addConstraint(EClass owner, String name) {
        EAnnotation a = F.createEAnnotation();
        a.setSource("http://www.eclipse.org/emf/2002/Ecore");
        a.getDetails().put("constraints", name);
        owner.getEAnnotations().add(a);
    }

    private static E21Conservativity.Copy copy(LearningMetamodel.Extended mm, List<OclContexts.Invariant> invariants) {
        List<EObject> roots = new ArrayList<>();
        roots.add(mm.cwm());
        roots.addAll(mm.addedPackages());
        Collection<EObject> copies = EcoreUtil.copyAll(roots);
        List<EPackage> packages = copies.stream().map(EPackage.class::cast).toList();
        return new E21Conservativity.Copy(packages.get(0), new ArrayList<>(packages.subList(1, packages.size())),
                new ArrayList<>(invariants));
    }

    /**
     * Modèles du dépôt sous les métamodèles d'E2 et d'E3 (mêmes diagnostics attendus) ; cas des codes 5.1 à 5.4 sous les
     * deux métamodèles (mêmes verdicts attendus) ; invariants des codes 6.1 et 6.2 évalués sur les modèles.
     */
    static Map<String, Object> nonRegression(Path root, LearningMetamodel.Extended mm, LearningMetamodel.Extended e2,
                                             String learningOcl, GovernanceInvariants governance) throws Exception {
        List<Path> models;
        try (Stream<Path> s = Files.walk(root.resolve("models"))) {
            models = s.filter(p -> p.toString().endsWith(".xmi")).sorted().toList();
        }
        List<EPackage> e2Metamodel = new ArrayList<>();
        e2Metamodel.add(e2.cwm());
        e2Metamodel.addAll(e2.addedPackages());
        List<EPackage> e3Metamodel = new ArrayList<>();
        e3Metamodel.add(mm.cwm());
        e3Metamodel.addAll(mm.addedPackages());
        List<Map<String, Object>> perModel = new ArrayList<>();
        Map<String, int[]> invariantTotals = new LinkedHashMap<>();
        int sameDiagnostics = 0;
        int newErrors = 0;
        for (Path model : models) {
            List<String> before = ModelFiles.errors(ModelFiles.load(model, e2Metamodel));
            Resource after = ModelFiles.load(model, e3Metamodel);
            List<String> errorsAfter = ModelFiles.errors(after);
            List<String> added = errorsAfter.stream().filter(e -> !before.contains(e)).toList();
            if (added.isEmpty() && before.size() == errorsAfter.size()) {
                sameDiagnostics++;
            }
            newErrors += added.size();
            List<EObject> objects = new ArrayList<>();
            after.getAllContents().forEachRemaining(objects::add);
            governance.evaluateAll(objects, Variant.CORRECTED).forEach((id, c) -> {
                int[] t = invariantTotals.computeIfAbsent(id, k -> new int[4]);
                for (int i = 0; i < 4; i++) {
                    t[i] += c[i];
                }
            });
            perModel.add(RunMetadata.ordered("model", root.relativize(model).toString().replace('\\', '/'),
                    "objects", objects.size(), "errorsE2", before.size(), "errorsE3", errorsAfter.size(),
                    "newErrors", added));
        }
        Map<String, Object> invariantsOnModels = new LinkedHashMap<>();
        invariantTotals.forEach((id, t) -> invariantsOnModels.put(id,
                RunMetadata.ordered("evaluated", t[0], "accepted", t[1], "rejected", t[2], "invalid", t[3])));

        // Cas des invariants des codes 5.1 à 5.4 (E2.1) sous les deux métamodèles.
        List<LearningInvariantCases.Result> casesE2 = LearningInvariantCases.run(
                new LearningInvariants(learningOcl, e2.cwm(), e2.addedPackages()), new CwmObjects(e2.cwm(), e2.addedPackages()));
        List<LearningInvariantCases.Result> casesE3 = LearningInvariantCases.run(
                new LearningInvariants(learningOcl, mm.cwm(), mm.addedPackages()), new CwmObjects(mm.cwm(), mm.addedPackages()));
        List<String> changed = new ArrayList<>();
        for (int i = 0; i < casesE2.size(); i++) {
            LearningInvariantCases.Result a = casesE2.get(i);
            LearningInvariantCases.Result b = casesE3.get(i);
            if (a.adapted() != b.adapted() || a.corrected() != b.corrected()) {
                changed.add(a.c().invariant() + " " + a.c().id() + " : E2 " + a.adapted() + "/" + a.corrected() + ", E3 "
                        + b.adapted() + "/" + b.corrected());
            }
        }
        boolean conform = newErrors == 0 && changed.isEmpty();
        return RunMetadata.ordered("models", models.size(), "sameDiagnostics", sameDiagnostics, "newErrors", newErrors,
                "invariantsCodes61and62", invariantsOnModels, "perModel", perModel,
                "chapter5InvariantCases", casesE2.size(), "chapter5InvariantCasesChanged", changed,
                "e2Repositories", "aucun référentiel d'E2 n'a été conservé (D2-24) : la conformité d'un référentiel produit"
                        + " sous une configuration fixe est vérifiée par le cas connexionCausale/L2 (E3.0-invariants.json)",
                "conform", conform);
    }

    static MetamodelSignature signature(List<EPackage> packages) {
        List<MetamodelSignature.Entry> entries = new ArrayList<>();
        MetamodelSignatureExtractor extractor = new MetamodelSignatureExtractor();
        for (EPackage p : packages) {
            entries.addAll(extractor.extract(p).entries().values());
        }
        return new MetamodelSignature(entries);
    }

    private static String csv(List<Map<String, Object>> mutations) {
        StringBuilder sb = new StringBuilder("id,target,control,S1,S2,S3,S4,as_expected,description\n");
        for (Map<String, Object> m : mutations) {
            @SuppressWarnings("unchecked")
            Map<Condition, Verdict> v = (Map<Condition, Verdict>) m.get("verdicts");
            sb.append(m.get("id")).append(',').append(m.get("target")).append(',').append(m.get("control"));
            for (Condition c : Condition.values()) {
                sb.append(',').append(v.get(c));
            }
            sb.append(',').append(m.get("asExpected")).append(",\"")
                    .append(m.get("description").toString().replace("\"", "\"\"")).append("\"\n");
        }
        return sb.toString();
    }
}
