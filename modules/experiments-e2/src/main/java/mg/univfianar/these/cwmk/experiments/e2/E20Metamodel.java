package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelValidator;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expérience E2.0 — métamodèle des paquetages Learning et Reinjection (section 5.4, figure 5.2) et
 * modification de la couche Knowledge annoncée par la section 5.4.4 ({@code KnowledgeUnit.content}
 * [1..*] → [0..*]). Critère (docs/E2-criteres.md) : aucune opération dans les métaclasses (section 5.4.1).
 *
 * Sortie : results/E2/E2.0-metamodele.json.
 * Usage : {@code mvn -q -f modules/experiments-e2/pom.xml exec:java -Dexec.mainClass=mg.univfianar.these.cwmk.experiments.e2.E20Metamodel}
 */
public final class E20Metamodel {

    private E20Metamodel() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E2"));

        LearningMetamodel.Extended mm = LearningMetamodel.load();
        Map<String, Object> config = new LinkedHashMap<>();
        for (String f : List.of(ProjectRoot.CWM_ECORE, KnowledgeMetamodel.KNOWLEDGE_ECORE,
                LearningMetamodel.LEARNING_ECORE, LearningMetamodel.REINJECTION_ECORE)) {
            config.put(f, E2Files.sha256(root.resolve(f)));
        }
        config.put("e2ToolVersions", E2Files.e2Versions());

        // Section 5.4.1 : aucune opération.
        Map<String, Integer> operations = new LinkedHashMap<>();
        List<String> notUnderAnnotated = new ArrayList<>();
        List<String> bidirectional = new ArrayList<>();
        List<Map<String, Object>> features = new ArrayList<>();
        for (EPackage p : mm.learningPackages()) {
            for (EClassifier c : p.getEClassifiers()) {
                if (!(c instanceof EClass e)) {
                    continue;
                }
                operations.put(p.getName() + "::" + e.getName(), e.getEOperations().size());
                if (e.getEAllSuperTypes().stream().noneMatch(s -> s.getName().equals("AnnotatedElement"))) {
                    notUnderAnnotated.add(p.getName() + "::" + e.getName());
                }
                for (EStructuralFeature f : e.getEStructuralFeatures()) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("feature", p.getName() + "::" + e.getName() + "." + f.getName());
                    m.put("type", typeName(f.getEType()));
                    m.put("multiplicity", "[" + f.getLowerBound() + ".." + (f.getUpperBound() < 0 ? "*" : f.getUpperBound()) + "]");
                    m.put("kind", f instanceof EReference ? "reference" : "attribute");
                    features.add(m);
                    if (f instanceof EReference r && r.getEOpposite() != null) {
                        bidirectional.add(m.get("feature").toString());
                    }
                }
            }
        }
        long withOperations = operations.values().stream().filter(n -> n > 0).count();

        // Section 5.4.4 : multiplicité de KnowledgeUnit.content avant (E1-final) et après.
        EStructuralFeature now = ((EClass) mm.knowledge().stream().filter(p -> p.getName().equals("AcquiredExplicit"))
                .findFirst().orElseThrow().getEClassifier("KnowledgeUnit")).getEStructuralFeature("content");
        List<EPackage> e1Knowledge = E2Files.e1Knowledge(root).knowledge();
        EStructuralFeature before = ((EClass) e1Knowledge.stream().filter(p -> p.getName().equals("AcquiredExplicit"))
                .findFirst().orElseThrow().getEClassifier("KnowledgeUnit")).getEStructuralFeature("content");

        Map<String, Integer> validation = new LinkedHashMap<>();
        for (EPackage p : mm.learningPackages()) {
            validation.put(p.getName(), new MetamodelValidator().errors(p).size());
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.0/metamodele", config));
        out.put("addedMetaclasses", E2Files.metaclassCounts(mm.learningPackages()));
        out.put("operationsPerMetaclass", operations);
        out.put("metaclassesWithOperations", withOperations);
        out.put("metaclassesNotUnderAnnotatedElement", notUnderAnnotated);
        out.put("bidirectionalReferences", bidirectional);
        out.put("features", features);
        out.put("knowledgeUnitContent", RunMetadata.ordered(
                "E1-final", "[" + before.getLowerBound() + ".." + (before.getUpperBound() < 0 ? "*" : before.getUpperBound()) + "]",
                "E2", "[" + now.getLowerBound() + ".." + (now.getUpperBound() < 0 ? "*" : now.getUpperBound()) + "]"));
        out.put("ecoreValidationErrors", validation);
        boolean conform = withOperations == 0;
        out.put("verdict", RunMetadata.ordered(
                "criterion", "section 5.4.1 : aucune opération dans les métaclasses Learning / Reinjection",
                "value", conform ? "conforme" : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E2.0-metamodele.json").toFile(), out);

        @SuppressWarnings("unchecked")
        Map<String, Object> total = (Map<String, Object>) ((Map<String, Object>) out.get("addedMetaclasses")).get("total");
        System.out.printf("[E2.0] métaclasses ajoutées : %s (dont %s abstraites), %s énumérations ; opérations : %d métaclasse(s) ;"
                        + " content : %s -> %s ; verdict %s%n", total.get("metaclasses"), total.get("abstract"),
                total.get("enumerations"), withOperations,
                ((Map<?, ?>) out.get("knowledgeUnitContent")).get("E1-final"), ((Map<?, ?>) out.get("knowledgeUnitContent")).get("E2"),
                conform ? "conforme" : "en écart");
    }

    private static String typeName(EClassifier type) {
        EPackage p = type.getEPackage();
        StringBuilder sb = new StringBuilder(type.getName());
        while (p != null) {
            sb.insert(0, p.getName() + "::");
            p = p.getESuperPackage();
        }
        return sb.toString();
    }
}
