package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.ConservativeExtensionChecker;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Condition;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Verdict;
import mg.univfianar.these.cwmk.metamodel.ConservativityMutations;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignatureExtractor;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.OclContexts;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.ecore.EAnnotation;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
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
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Expérience E2.1 — conservativité du CWM étendu par Learning et Reinjection (corollaire 5.7) :
 * <ol>
 *   <li>conditions (S1)–(S4) relativement au CWM 1.1, pour la couche Knowledge, Learning, Reinjection et les
 *       invariants des codes 4.1 à 4.7 et 5.1 à 5.4 ;</li>
 *   <li>mutations : celles d'E1.1, plus une par condition visant les références nouvelles du chapitre 5 ;</li>
 *   <li>comparaison avec la couche Knowledge d'E1-final (section 5.4.6 : S1 n'y est pas satisfaite, attendu) ;</li>
 *   <li>non-régression : les modèles produits par E1 (models/**.xmi) restent conformes, sans nouvelle erreur,
 *       et les invariants des codes 5.1 à 5.4 y sont évalués (violations du code 5.1 comptées).</li>
 * </ol>
 * Sorties : results/E2/E2.1-conservativite.json, results/E2/E2.1-mutations.csv.
 */
public final class E21Conservativity {

    static final String KNOWLEDGE_OCL = "spec/knowledge-layer.ocl";
    static final String LEARNING_OCL = "spec/learning-reinjection.ocl";

    private static final EcoreFactory F = EcoreFactory.eINSTANCE;

    /** Copie mutable du CWM et des paquetages ajoutés, et liste des invariants (réutilisée par E3.0). */
    public record Copy(EPackage cwm, List<EPackage> added, List<OclContexts.Invariant> invariants) {
        public EClass cls(String path) {
            String[] parts = path.split("::");
            EPackage p = Stream.concat(Stream.of(cwm), added.stream()).filter(r -> r.getName().equals(parts[0]))
                    .findFirst().orElse(null);
            int start = 1;
            if (p == null) {
                p = cwm;
                start = 0;
            }
            for (int i = start; i < parts.length - 1; i++) {
                String s = parts[i];
                p = p.getESubpackages().stream().filter(x -> x.getName().equals(s)).findFirst().orElseThrow();
            }
            return (EClass) p.getEClassifier(parts[parts.length - 1]);
        }
    }

    public record Mutation(String id, Condition target, boolean control, String description, Consumer<Copy> apply) {
    }

    private E21Conservativity() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E2"));

        EPackage baseCwm = new MetamodelLoader().loadCwm();
        LearningMetamodel.Extended mm = LearningMetamodel.load();
        String learningOcl = Files.readString(root.resolve(LEARNING_OCL), StandardCharsets.UTF_8);
        LearningInvariants learningInvariants = new LearningInvariants(learningOcl, mm.cwm(), mm.addedPackages());
        List<OclContexts.Invariant> invariants = new ArrayList<>(
                OclContexts.parse(Files.readString(root.resolve(KNOWLEDGE_OCL), StandardCharsets.UTF_8)));
        learningInvariants.invariants().forEach(i -> invariants.add(new OclContexts.Invariant(i.context(), i.name())));

        // 1. Relativement au CWM 1.1.
        ConservativityConditionsChecker checker = new ConservativityConditionsChecker();
        Report report = checker.check(baseCwm, mm.cwm(), mm.addedPackages(), invariants);

        // 2. Mutations.
        List<Map<String, Object>> mutations = new ArrayList<>();
        for (Mutation m : mutations()) {
            Copy copy = copy(mm, invariants);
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

        // 3. Relativement à la couche Knowledge d'E1-final.
        E2Files.E1Knowledge e1 = E2Files.e1Knowledge(root);
        List<EPackage> e1Knowledge = e1.knowledge();
        ConservativeExtensionChecker.Report vsKnowledge = new ConservativeExtensionChecker()
                .compare(signature(e1Knowledge), signature(mm.knowledge()));
        List<String> knowledgeContexts = learningInvariants.invariants().stream()
                .filter(i -> mm.knowledge().stream().anyMatch(p -> i.context().startsWith(p.getName() + "::")))
                .map(i -> i.id() + " (context " + i.context() + ")").toList();

        // 4. Non-régression des modèles d'E1.
        List<Path> models;
        try (Stream<Path> s = Files.walk(root.resolve("models"))) {
            models = s.filter(p -> p.toString().endsWith(".xmi")).sorted().toList();
        }
        List<EPackage> e1Metamodel = new ArrayList<>();
        e1Metamodel.add(e1.cwm());
        e1Metamodel.addAll(e1Knowledge);
        List<EPackage> e2Metamodel = new ArrayList<>();
        e2Metamodel.add(mm.cwm());
        e2Metamodel.addAll(mm.addedPackages());
        List<Map<String, Object>> perModel = new ArrayList<>();
        Map<String, int[]> invariantTotals = new LinkedHashMap<>();
        int sameErrors = 0;
        int newErrors = 0;
        for (Path model : models) {
            List<String> before = ModelFiles.errors(ModelFiles.load(model, e1Metamodel));
            Resource after = ModelFiles.load(model, e2Metamodel);
            List<String> errorsAfter = ModelFiles.errors(after);
            List<String> added = errorsAfter.stream().filter(e -> !before.contains(e)).toList();
            if (added.isEmpty() && before.size() == errorsAfter.size()) {
                sameErrors++;
            }
            newErrors += added.size();
            List<EObject> objects = new ArrayList<>();
            after.getAllContents().forEachRemaining(objects::add);
            learningInvariants.evaluateAll(objects, Variant.CORRECTED).forEach((id, c) -> {
                int[] t = invariantTotals.computeIfAbsent(id, k -> new int[4]);
                for (int i = 0; i < 4; i++) {
                    t[i] += c[i];
                }
            });
            perModel.add(RunMetadata.ordered("model", root.relativize(model).toString().replace('\\', '/'),
                    "objects", objects.size(), "errorsE1", before.size(), "errorsE2", errorsAfter.size(),
                    "newErrors", added));
        }
        Map<String, Object> invariantsOnModels = new LinkedHashMap<>();
        invariantTotals.forEach((id, t) -> invariantsOnModels.put(id,
                RunMetadata.ordered("evaluated", t[0], "accepted", t[1], "rejected", t[2], "invalid", t[3])));

        Map<String, Object> config = new LinkedHashMap<>();
        for (String f : List.of(ProjectRoot.CWM_ECORE, KnowledgeMetamodel.KNOWLEDGE_ECORE, LearningMetamodel.LEARNING_ECORE,
                LearningMetamodel.REINJECTION_ECORE, KNOWLEDGE_OCL, LEARNING_OCL)) {
            config.put(f, E2Files.sha256(root.resolve(f)));
        }
        config.put("knowledgeReference", E2Files.E1_TAG + ":" + KnowledgeMetamodel.KNOWLEDGE_ECORE);

        long injected = mutations.stream().filter(m -> !(Boolean) m.get("control")).count();
        long detected = mutations.stream().filter(m -> !(Boolean) m.get("control") && (Boolean) m.get("asExpected")).count();
        long controls = mutations.stream().filter(m -> (Boolean) m.get("control")).count();
        long controlsOk = mutations.stream().filter(m -> (Boolean) m.get("control") && (Boolean) m.get("asExpected")).count();
        int rejected51 = invariantTotals.getOrDefault("code-5.1/strategieApprentissage", new int[4])[2];

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.1/conservativite", config));
        Map<String, Object> verdicts = new LinkedHashMap<>();
        for (Condition c : Condition.values()) {
            verdicts.put(c.name(), report.verdict(c));
        }
        out.put("relativeToCwm11", RunMetadata.ordered("conservative", report.conservative(), "verdicts", verdicts,
                "conditions", report.conditions(), "linksToCwm", report.linksToCwm(),
                "classesNotUnderAnnotatedElement", report.classesNotUnderAnnotatedElement(),
                "addedMetaclasses", E2Files.metaclassCounts(mm.addedPackages())));
        out.put("mutations", mutations);
        out.put("mutationSummary", RunMetadata.ordered("injected", injected, "detected", detected, "controls", controls,
                "controlsAccepted", controlsOk));
        out.put("relativeToKnowledgeE1", RunMetadata.ordered(
                "differences", vsKnowledge.differences(), "countByChange", vsKnowledge.countByChange(),
                "invariantsWithKnowledgeContext", knowledgeContexts,
                "note", "section 5.4.6 : (S1) n'est pas satisfaite vis-à-vis de la couche Knowledge (multiplicité modifiée,"
                        + " deux invariants de contexte Knowledge) ; la conformité des modèles antérieurs est vérifiée directement"));
        out.put("nonRegression", RunMetadata.ordered("models", models.size(), "sameDiagnostics", sameErrors,
                "newErrors", newErrors, "invariantsCodes51to54", invariantsOnModels, "code51Violations", rejected51,
                "perModel", perModel));
        boolean conform = report.conservative() && detected == injected && controlsOk == controls && newErrors == 0;
        out.put("verdict", RunMetadata.ordered("criterion",
                "corollaire 5.7 : S1–S4 vis-à-vis du CWM 1.1 ; toutes les mutations détectées ; modèles E1 conformes"
                        + " (violations du code 5.1 comptées)", "value", conform ? "conforme" : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E2.1-conservativite.json").toFile(), out);
        Files.writeString(results.resolve("E2.1-mutations.csv"), csv(mutations), StandardCharsets.UTF_8);

        System.out.printf("[E2.1] CWM 1.1 : S1=%s S2=%s S3=%s S4=%s ; mutations %d/%d, témoins %d/%d ; différences avec"
                        + " Knowledge d'E1 : %d ; modèles E1 : %d, nouvelles erreurs %d, violations du code 5.1 : %d ; verdict %s%n",
                report.verdict(Condition.S1), report.verdict(Condition.S2), report.verdict(Condition.S3),
                report.verdict(Condition.S4), detected, injected, controlsOk, controls, vsKnowledge.differences().size(),
                models.size(), newErrors, rejected51, conform ? "conforme" : "en écart");
    }

    /** Mutations d'E1.1 (rejouées sur le métamodèle étendu) et mutations propres au chapitre 5. */
    public static List<Mutation> mutations() {
        List<Mutation> all = new ArrayList<>();
        for (ConservativityMutations.Mutation m : ConservativityMutations.all()) {
            all.add(new Mutation("E1-" + m.id(), m.target(), m.control(), m.description() + " (mutation d'E1.1)", c -> {
                // Les mutations d'E1 travaillent sur ConservativityMutations.Copy : on rejoue leur effet par nom.
                applyE1(m.id(), c);
            }));
        }
        all.add(new Mutation("M5", Condition.S1, false, "WarehouseOperation::ChangeRequest rendue abstraite",
                c -> c.cls("WarehouseOperation::ChangeRequest").setAbstract(true)));
        all.add(new Mutation("M6", Condition.S2, false, "Learning::MLModel insérée comme super-classe de MiningModel",
                c -> c.cls("MiningCore::MiningModel::MiningModel").getESuperTypes().add(c.cls("Learning::MLModel"))));
        all.add(new Mutation("M7", Condition.S3, false,
                "opposée [1..*] ajoutée côté CWM à Reinjection::ReinjectionAction.changeRequest",
                E21Conservativity::addMandatoryOppositeOnChangeRequest));
        all.add(new Mutation("M8", Condition.S4, false, "invariant OCL ajouté de contexte WarehouseOperation::ChangeRequest",
                c -> c.invariants().add(new OclContexts.Invariant("WarehouseOperation::ChangeRequest", "mutation"))));
        all.add(new Mutation("C3", Condition.S4, true, "témoin : contrainte Ecore ajoutée sur Learning::MLModel (contexte nouveau)",
                c -> addConstraint(c.cls("Learning::MLModel"), "mutationWitness")));
        all.add(new Mutation("C4", Condition.S3, true,
                "témoin : référence facultative [0..1] de Reinjection::ReinjectionDecision vers MiningModel (côté nouveau)",
                c -> {
                    EReference r = F.createEReference();
                    r.setName("witness");
                    r.setEType(c.cls("MiningCore::MiningModel::MiningModel"));
                    c.cls("Reinjection::ReinjectionDecision").getEStructuralFeatures().add(r);
                }));
        return all;
    }

    private static void applyE1(String id, Copy c) {
        switch (id) {
            case "M1" -> c.cls("Relational::Table").setAbstract(true);
            case "M2" -> c.cls("Relational::Table").getESuperTypes().add(c.cls("CoreExtension::AnnotatedElement"));
            case "M3" -> addAttribute(c, c.cls("Core::ModelElement"), 1);
            case "M4" -> c.invariants().add(new OclContexts.Invariant("Relational::Table", "mutation"));
            case "C1" -> addAttribute(c, c.cls("Core::ModelElement"), 0);
            case "C2" -> addConstraint(c.cls("Mapping::Correspondence"), "mutationWitness");
            case "M4b" -> addConstraint(c.cls("Relational::Table"), "mutation");
            case "M3b" -> {
                EClass correspondence = c.cls("Mapping::Correspondence");
                EReference source = (EReference) correspondence.getEStructuralFeature("source");
                EReference back = F.createEReference();
                back.setName("correspondence");
                back.setEType(correspondence);
                back.setLowerBound(1);
                back.setUpperBound(-1);
                c.cls("Core::ModelElement").getEStructuralFeatures().add(back);
                source.setEOpposite(back);
                back.setEOpposite(source);
            }
            default -> throw new IllegalArgumentException("Unknown E1.1 mutation " + id);
        }
    }

    private static Copy copy(LearningMetamodel.Extended mm, List<OclContexts.Invariant> invariants) {
        List<EObject> roots = new ArrayList<>();
        roots.add(mm.cwm());
        roots.addAll(mm.addedPackages());
        Collection<EObject> copies = EcoreUtil.copyAll(roots);
        List<EPackage> packages = copies.stream().map(EPackage.class::cast).toList();
        return new Copy(packages.get(0), new ArrayList<>(packages.subList(1, packages.size())), new ArrayList<>(invariants));
    }

    private static void addAttribute(Copy c, EClass owner, int lowerBound) {
        EAttribute a = F.createEAttribute();
        a.setName("ontologyUri");
        a.setEType((EDataType) c.cls("Core::ModelElement").getEPackage().getEClassifier("String"));
        a.setLowerBound(lowerBound);
        owner.getEStructuralFeatures().add(a);
    }

    private static void addConstraint(EClass owner, String name) {
        EAnnotation a = F.createEAnnotation();
        a.setSource("http://www.eclipse.org/emf/2002/Ecore");
        a.getDetails().put("constraints", name);
        owner.getEAnnotations().add(a);
    }

    private static void addMandatoryOppositeOnChangeRequest(Copy c) {
        EClass action = c.cls("Reinjection::ReinjectionAction");
        EReference changeRequest = (EReference) action.getEStructuralFeature("changeRequest");
        EReference back = F.createEReference();
        back.setName("reinjectionAction");
        back.setEType(action);
        back.setLowerBound(1);
        back.setUpperBound(-1);
        c.cls("WarehouseOperation::ChangeRequest").getEStructuralFeatures().add(back);
        changeRequest.setEOpposite(back);
        back.setEOpposite(changeRequest);
    }

    private static MetamodelSignature signature(List<EPackage> packages) {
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
