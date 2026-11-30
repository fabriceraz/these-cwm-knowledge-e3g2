package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Condition;
import mg.univfianar.these.cwmk.metamodel.ConservativityConditionsChecker.Report;
import mg.univfianar.these.cwmk.metamodel.ConservativityMutations;
import mg.univfianar.these.cwmk.metamodel.ConservativityMutations.Outcome;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.MetamodelValidator;
import mg.univfianar.these.cwmk.metamodel.OclContexts;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expérience E1.1 — conservativité structurelle (proposition 4.2, corollaire 4.3) :
 * verdict par condition (S1)–(S4) pour la couche Knowledge, décompte des métaclasses
 * ajoutées (consigne 4.7 (1)) et tests de mutation du vérificateur.
 *
 * Sorties : results/E1.1-conservativite.json, results/E1.1-mutations.csv.
 * Usage : {@code mvn -q -f modules/experiments/pom.xml exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.E11Conservativity}
 */
public final class E11Conservativity {

    static final String OCL_FILE = "spec/knowledge-layer.ocl";

    private E11Conservativity() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));

        EPackage baseCwm = new MetamodelLoader().loadCwm();
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<OclContexts.Invariant> invariants =
                OclContexts.parse(Files.readString(root.resolve(OCL_FILE), StandardCharsets.UTF_8));

        Report report = new ConservativityConditionsChecker().check(baseCwm, layer.cwm(), layer.knowledge(), invariants);
        List<Outcome> mutations = ConservativityMutations.run(baseCwm, layer.cwm(), layer.knowledge(), invariants);

        Map<String, Object> config = new LinkedHashMap<>();
        config.put("cwmEcore", ProjectRoot.CWM_ECORE);
        config.put("cwmEcoreSha256", sha256(root.resolve(ProjectRoot.CWM_ECORE)));
        config.put("knowledgeEcore", KnowledgeMetamodel.KNOWLEDGE_ECORE);
        config.put("knowledgeEcoreSha256", sha256(root.resolve(KnowledgeMetamodel.KNOWLEDGE_ECORE)));
        config.put("oclFile", OCL_FILE);
        config.put("oclFileSha256", sha256(root.resolve(OCL_FILE)));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.1/conservativite", config));
        out.put("conservative", report.conservative());
        Map<String, Object> verdicts = new LinkedHashMap<>();
        for (Condition c : Condition.values()) {
            verdicts.put(c.name(), report.verdict(c));
        }
        out.put("verdicts", verdicts);
        out.put("conditions", report.conditions());
        out.put("addedMetaclasses", metaclassCounts(layer.knowledge()));
        out.put("linksToCwm", report.linksToCwm());
        out.put("classesNotUnderAnnotatedElement", report.classesNotUnderAnnotatedElement());
        Map<String, Object> validation = new LinkedHashMap<>();
        validation.put("cwmOriginalErrors", new MetamodelValidator().errors(baseCwm).size());
        validation.put("cwmInExtendedRepositoryErrors", new MetamodelValidator().errors(layer.cwm()).size());
        Map<String, Integer> knowledgeErrors = new LinkedHashMap<>();
        layer.knowledge().forEach(p -> knowledgeErrors.put(p.getName(), new MetamodelValidator().errors(p).size()));
        validation.put("knowledgePackageErrors", knowledgeErrors);
        out.put("ecoreValidation", validation);
        out.put("baseSignature", RunMetadata.ordered("entries", report.baseSignatureEntries(), "sha256", report.baseSignatureSha256()));
        out.put("mutations", mutations);
        // Protocole : M1–M4, une mutation par condition ; M3b et M4b sont des variantes, C1 et C2 des témoins.
        List<String> protocol = List.of("M1", "M2", "M3", "M4");
        long detected = mutations.stream().filter(m -> protocol.contains(m.id()) && m.asExpected()).count();
        long expected = protocol.size();
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("protocolInjected", expected);
        summary.put("protocolDetected", detected);
        summary.put("variantsInjected", mutations.stream().filter(m -> !m.control() && !protocol.contains(m.id())).count());
        summary.put("variantsDetected", mutations.stream()
                .filter(m -> !m.control() && !protocol.contains(m.id()) && m.asExpected()).count());
        summary.put("controls", mutations.stream().filter(Outcome::control).count());
        summary.put("controlsAccepted", mutations.stream().filter(m -> m.control() && m.asExpected()).count());
        out.put("mutationSummary", summary);

        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E1.1-conservativite.json").toFile(), out);
        Files.writeString(results.resolve("E1.1-mutations.csv"), csv(mutations), StandardCharsets.UTF_8);

        System.out.printf("[E1.1] S1=%s S2=%s S3=%s S4=%s ; conservatif=%s ; mutations détectées %d/%d ; résultats dans %s%n",
                report.verdict(Condition.S1), report.verdict(Condition.S2), report.verdict(Condition.S3),
                report.verdict(Condition.S4), report.conservative(), detected, expected, results);
    }

    private static Map<String, Object> metaclassCounts(List<EPackage> packages) {
        Map<String, Object> perPackage = new LinkedHashMap<>();
        int classes = 0;
        int abstracts = 0;
        int enums = 0;
        for (EPackage p : packages) {
            List<String> concrete = new ArrayList<>();
            List<String> abstractNames = new ArrayList<>();
            List<String> enumNames = new ArrayList<>();
            p.getEClassifiers().forEach(c -> {
                if (c instanceof EClass e) {
                    (e.isAbstract() ? abstractNames : concrete).add(e.getName());
                } else if (c instanceof EEnum) {
                    enumNames.add(c.getName());
                }
            });
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("metaclasses", concrete.size() + abstractNames.size());
            entry.put("abstract", abstractNames);
            entry.put("concrete", concrete);
            entry.put("enumerations", enumNames);
            perPackage.put(p.getName(), entry);
            classes += concrete.size() + abstractNames.size();
            abstracts += abstractNames.size();
            enums += enumNames.size();
        }
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("total", RunMetadata.ordered("metaclasses", classes, "abstract", abstracts, "concrete", classes - abstracts,
                "enumerations", enums));
        counts.put("byPackage", perPackage);
        return counts;
    }

    private static String csv(List<Outcome> mutations) {
        StringBuilder sb = new StringBuilder("id,target,control,S1,S2,S3,S4,as_expected,description\n");
        for (Outcome m : mutations) {
            sb.append(m.id()).append(',').append(m.target()).append(',').append(m.control());
            for (Condition c : Condition.values()) {
                sb.append(',').append(m.verdicts().get(c));
            }
            sb.append(',').append(m.asExpected()).append(",\"").append(m.description().replace("\"", "\"\"")).append("\"\n");
        }
        return sb.toString();
    }

    private static String sha256(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
