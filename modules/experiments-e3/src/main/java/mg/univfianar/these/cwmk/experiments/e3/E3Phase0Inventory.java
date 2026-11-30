package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmInventory;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.ElementCheck;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.Status;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phase 0 du protocole E3 (docs/E3-protocole.md, point 2) : inventaire des noms du CWM et des paquetages ajoutés
 * (Knowledge, Learning, Reinjection) que cite la section 6.3 du chapitre 6 et spec/gouvernance.ocl, avec les noms
 * Ecore réels (leçons D-4, D2-1). Les onze métaclasses de la figure 6.3 sont attendues absentes : elles sont ajoutées
 * par E3.0. Sorties : results/E3/inventaire-cwm-ch6.{json,md}.
 *
 * Usage : {@code mvn -q -f modules/experiments-e3/pom.xml exec:java}
 */
public final class E3Phase0Inventory {

    /** Éléments du CWM 1.1 nommés par la section 6.3 (consigne (1)), tels qu'écrits. */
    static final List<String> CWM_ELEMENTS = List.of(
            "WarehouseOperation::ChangeRequest",
            "WarehouseOperation::ChangeRequest.changeDescription",
            "WarehouseOperation::ChangeRequest.changeReason",
            "WarehouseOperation::ChangeRequest.status",
            "WarehouseOperation::ChangeRequest.completed",
            "WarehouseOperation::ChangeRequest.requestDate",
            "WarehouseOperation::ChangeRequest.completionDate",
            "WarehouseOperation::ChangeRequest.modelElement",
            "Core::ModelElement");

    /**
     * Éléments des paquetages ajoutés (E1, E2) que la figure 6.3 et les codes 6.1-6.2 référencent : supertype commun,
     * types des propriétés, chemins de navigation de {@code connexionCausale}.
     */
    static final List<String> ADDED_ELEMENTS = List.of(
            "CoreExtension::AnnotatedElement",
            "Ontology::Class",
            "DL::Axiom",
            "AcquiredExplicit::AcquiredKnowledge",
            "AcquiredExplicit::AcquiredKnowledge.provenance",
            "AcquiredExplicit::Provenance.cycle",
            "AcquiredExplicit::Provenance.strategy",
            "Learning::MLModel",
            "Learning::KnowledgeFamily",
            "Reinjection::ReinjectionDecision",
            "Reinjection::ReinjectionDecision.cycle",
            "Reinjection::ReinjectionDecision.knowledge",
            "Reinjection::ReinjectionDecision.policy");

    /** Métaclasses et énumérations de la figure 6.3 (spec/gouvernance-spec.md, § 9) : absentes avant E3.0. */
    static final List<String> GOVERNANCE_ELEMENTS = List.of(
            "Reinjection::LearningStrategy", "Reinjection::ReinjectionPolicy", "Reinjection::LearningConfiguration",
            "Reinjection::GovernancePolicy", "Reinjection::EvaluationCriterion", "Reinjection::GovernanceDecision",
            "Reinjection::StrategyEvaluation", "Reinjection::StrategyScore", "Reinjection::Indicator",
            "Reinjection::RevisionSignal", "Reinjection::ArbitrationSignal", "Reinjection::CriterionKind",
            "Reinjection::IndicatorScope", "Reinjection::IndicatorKind");

    private E3Phase0Inventory() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E3"));
        LearningMetamodel.Extended mm = LearningMetamodel.load();

        List<ElementCheck> cwm = new CwmInventory(mm.cwm()).check(CWM_ELEMENTS);
        List<Map<String, Object>> added = ADDED_ELEMENTS.stream().map(n -> check(mm.addedPackages(), n)).toList();
        List<Map<String, Object>> governance = GOVERNANCE_ELEMENTS.stream().map(n -> check(mm.addedPackages(), n)).toList();

        Map<String, Object> inv = new LinkedHashMap<>();
        inv.put("metadata", RunMetadata.collect(root, "E3/phase-0/inventaire-cwm-ch6", RunMetadata.ordered(
                "cwmEcore", "models/cwm/cwm.ecore", "knowledgeEcore", "models/knowledge/knowledge.ecore",
                "learningEcore", LearningMetamodel.LEARNING_ECORE, "reinjectionEcore", LearningMetamodel.REINJECTION_ECORE)));
        inv.put("cwmElements", cwm);
        inv.put("addedElements", added);
        inv.put("governanceElementsBeforeE30", governance);
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        json.writeValue(results.resolve("inventaire-cwm-ch6.json").toFile(), inv);
        Files.writeString(results.resolve("inventaire-cwm-ch6.md"), markdown(cwm, added, governance), StandardCharsets.UTF_8);

        long cwmFound = cwm.stream().filter(c -> c.status() == Status.FOUND).count();
        long addedFound = added.stream().filter(a -> "FOUND".equals(a.get("status"))).count();
        long govMissing = governance.stream().filter(a -> "MISSING".equals(a.get("status"))).count();
        System.out.printf("[E3 phase 0] CWM : %d/%d trouvés tels quels ; paquetages ajoutés : %d/%d ; figure 6.3 : %d/%d absents "
                + "(attendu avant E3.0)%n", cwmFound, cwm.size(), addedFound, added.size(), govMissing, governance.size());
    }

    /** Élément « Paquetage::Classifieur », « …Classe.feature » ou « …Énumération#littéral » des paquetages ajoutés. */
    static Map<String, Object> check(List<EPackage> roots, String name) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("name", name);
        String path = name;
        String member = null;
        int dot = name.indexOf('.');
        if (dot >= 0) {
            path = name.substring(0, dot);
            member = name.substring(dot + 1);
        }
        String[] parts = path.split("::");
        EClassifier classifier = roots.stream().filter(p -> p.getName().equals(parts[0])).findFirst()
                .map(p -> p.getEClassifier(parts[1])).orElse(null);
        if (classifier == null) {
            out.put("status", "MISSING");
            return out;
        }
        if (member != null) {
            EStructuralFeature f = classifier instanceof EClass e ? e.getEStructuralFeature(member) : null;
            out.put("status", f == null ? "MISSING" : "FOUND");
            if (f != null) {
                out.put("type", qualifiedName(f.getEType()));
                out.put("lowerBound", f.getLowerBound());
                out.put("upperBound", f.getUpperBound());
                out.put("declaredIn", qualifiedName(f.getEContainingClass()));
            }
            return out;
        }
        out.put("status", "FOUND");
        if (classifier instanceof EClass e) {
            out.put("abstract", e.isAbstract());
            out.put("superTypes", e.getESuperTypes().stream().map(E3Phase0Inventory::qualifiedName).toList());
            out.put("features", e.getEStructuralFeatures().stream().map(EStructuralFeature::getName).toList());
        } else if (classifier instanceof EEnum e) {
            out.put("literals", e.getELiterals().stream().map(ENamedElement::getName).toList());
        }
        return out;
    }

    static String qualifiedName(EClassifier classifier) {
        if (classifier == null) {
            return "void";
        }
        List<String> names = new ArrayList<>();
        for (EPackage p = classifier.getEPackage(); p != null; p = p.getESuperPackage()) {
            names.add(0, p.getName());
        }
        names.add(classifier.getName());
        return String.join("::", names);
    }

    private static String markdown(List<ElementCheck> cwm, List<Map<String, Object>> added,
                                   List<Map<String, Object>> governance) {
        StringBuilder md = new StringBuilder("# Inventaire des noms cités par la section 6.3 (phase 0 d'E3)\n\n");
        md.append("Généré par `E3Phase0Inventory` ; détail dans `inventaire-cwm-ch6.json`.\n\n");
        md.append("## CWM 1.1\n\n| Nom du chapitre | Statut | Nom Ecore réel | Détail |\n|---|---|---|---|\n");
        for (ElementCheck c : cwm) {
            md.append("| `").append(c.chapterName()).append("` | ").append(c.status()).append(" | ")
                    .append(String.join(", ", c.actualNames())).append(" | ").append(c.detail().replace("|", "\\|")).append(" |\n");
        }
        md.append("\n## Paquetages ajoutés (E1, E2)\n\n| Nom | Statut | Type ou supertypes | Multiplicité |\n|---|---|---|---|\n");
        for (Map<String, Object> a : added) {
            Object type = a.containsKey("type") ? a.get("type") : a.getOrDefault("superTypes", a.get("literals"));
            String mult = a.containsKey("lowerBound") ? "[" + a.get("lowerBound") + ".." + a.get("upperBound") + "]" : "";
            md.append("| `").append(a.get("name")).append("` | ").append(a.get("status")).append(" | ")
                    .append(type == null ? "" : type).append(" | ").append(mult).append(" |\n");
        }
        md.append("\n## Figure 6.3 avant E3.0 (absence attendue)\n\n");
        for (Map<String, Object> g : governance) {
            md.append("- `").append(g.get("name")).append("` : ").append(g.get("status")).append('\n');
        }
        return md.toString();
    }
}
