package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.CwmInventory;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.ElementCheck;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.PackageCount;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.Status;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.MetamodelValidator;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.OntologyFiles;
import org.eclipse.emf.ecore.EPackage;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Phase 0 du protocole E1 : inventaire du CWM (results/inventaire-cwm.md et .json)
 * et état de l'outillage sur les entrées du dépôt (results/phase0-outillage.json).
 *
 * Usage : {@code mvn -q -f modules/experiments/pom.xml exec:java -Dexec.args="<racine du dépôt>"}
 */
public final class Phase0Inventory {

    /** Éléments du CWM nommés par les sections 4.3 à 4.5 et par spec/knowledge-layer.ocl, tels qu'écrits. */
    static final List<String> CHAPTER_NAMES = List.of(
            "Core::ModelElement",
            "Core::Constraint",
            "Relational::Table",
            "Relational::Column",
            "Relational::Column.isNullable",
            "Relational::Column.owner",
            "Relational::Column.type",
            "Relational::ForeignKey",
            "Relational::PrimaryKey",
            "Relational::UniqueConstraint",
            "Relational::CheckConstraint",
            "Relational::NullableType",
            "Relational::NullableType#columnNoNulls",
            "KeysIndexes::UniqueKey",
            "KeysIndexes::KeyRelationship",
            "OLAP::Dimension",
            "OLAP::Level",
            "OLAP::Hierarchy",
            "OLAP::LevelBasedHierarchy",
            "OLAP::HierarchyLevelAssociation",
            "OLAP::MemberSelection",
            "Relationships::Association",
            "BusinessNomenclature::Concept",
            "BusinessNomenclature::Term");

    private Phase0Inventory() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        Path results = Files.createDirectories(root.resolve("results"));
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

        Path ecore = root.resolve("models/cwm/cwm.ecore");
        EPackage cwm = new MetamodelLoader().load(ecore);
        CwmInventory inventory = new CwmInventory(cwm);
        List<PackageCount> packages = inventory.packageCounts();
        List<ElementCheck> checks = inventory.check(CHAPTER_NAMES);
        Map<String, List<String>> nomenclature = new LinkedHashMap<>();
        for (String name : List.of("BusinessNomenclature::Concept", "BusinessNomenclature::Term")) {
            nomenclature.put(name, CwmInventory.allFeatures(inventory.findClass(name)));
        }
        int validationErrors = new MetamodelValidator().errors(cwm).size();

        Map<String, Object> config = new LinkedHashMap<>();
        config.put("cwmEcore", root.relativize(ecore).toString().replace('\\', '/'));
        config.put("cwmEcoreSha256", sha256(ecore));
        Map<String, Object> inventoryJson = new LinkedHashMap<>();
        inventoryJson.put("metadata", RunMetadata.collect(root, "phase-0/inventaire-cwm", config));
        inventoryJson.put("packages", packages);
        inventoryJson.put("totals", totals(packages));
        inventoryJson.put("ecoreValidationErrors", validationErrors);
        inventoryJson.put("chapterElements", checks);
        inventoryJson.put("businessNomenclatureFeatures", nomenclature);
        json.writeValue(results.resolve("inventaire-cwm.json").toFile(), inventoryJson);
        Files.writeString(results.resolve("inventaire-cwm.md"),
                markdown(inventoryJson, packages, checks, nomenclature, validationErrors), StandardCharsets.UTF_8);

        Map<String, Object> toolchain = new LinkedHashMap<>();
        toolchain.put("metadata", RunMetadata.collect(root, "phase-0/outillage", RunMetadata.ordered()));
        toolchain.put("caseStudyOntology", ontologyCheck(root.resolve("spec/ontologie-cas-etude.ofn")));
        toolchain.put("oulad", ouladCheck(root.resolve("data/oulad")));
        json.writeValue(results.resolve("phase0-outillage.json").toFile(), toolchain);

        long notExact = checks.stream().filter(c -> c.status() != Status.FOUND).count();
        System.out.printf("[phase-0] %d paquetages, %d classes ; %d/%d noms du chapitre trouvés tels quels ; résultats dans %s%n",
                packages.size(), packages.stream().mapToInt(PackageCount::classes).sum(),
                checks.size() - notExact, checks.size(), results);
    }

    private static Map<String, Integer> totals(List<PackageCount> packages) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        totals.put("packages", packages.size());
        totals.put("classes", packages.stream().mapToInt(PackageCount::classes).sum());
        totals.put("abstractClasses", packages.stream().mapToInt(PackageCount::abstractClasses).sum());
        totals.put("enums", packages.stream().mapToInt(PackageCount::enums).sum());
        totals.put("dataTypes", packages.stream().mapToInt(PackageCount::dataTypes).sum());
        return totals;
    }

    private static Map<String, Object> ontologyCheck(Path file) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("file", file.getFileName().toString());
        try {
            OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
            OWLOntology ontology = OntologyFiles.load(manager, file);
            out.put("parsed", true);
            out.put("format", manager.getOntologyFormat(ontology).getKey());
            out.put("axioms", ontology.getAxiomCount());
            out.put("logicalAxioms", ontology.getLogicalAxiomCount());
            Map<String, Integer> byType = new TreeMap<>();
            ontology.axioms().forEach(a -> byType.merge(a.getAxiomType().getName(), 1, Integer::sum));
            out.put("axiomsByType", byType);
            OWLReasoner reasoner = new ReasonerFactory().createReasoner(ontology);
            try {
                out.put("hermitConsistent", reasoner.isConsistent());
                out.put("hermitUnsatisfiableClasses", reasoner.getUnsatisfiableClasses().getEntitiesMinusBottom()
                        .stream().map(c -> c.getIRI().toString()).sorted().toList());
            } finally {
                reasoner.dispose();
            }
        } catch (Exception e) {
            out.put("parsed", false);
            out.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        return out;
    }

    /** Nombre de lignes de données de chaque CSV OULAD, lu par H2 (CSVREAD). */
    private static Map<String, Object> ouladCheck(Path dir) throws Exception {
        Map<String, Object> rows = new LinkedHashMap<>();
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:phase0");
             Statement s = c.createStatement()) {
            for (String name : List.of("courses", "assessments", "vle", "studentInfo", "studentRegistration",
                    "studentAssessment", "studentVle", "hierarchie-module")) {
                Path csv = dir.resolve(name + ".csv");
                if (!Files.isRegularFile(csv)) {
                    rows.put(name, "absent");
                    continue;
                }
                try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM CSVREAD('"
                        + csv.toAbsolutePath().toString().replace("'", "''") + "')")) {
                    rs.next();
                    rows.put(name, rs.getLong(1));
                }
            }
        }
        return rows;
    }

    private static String sha256(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }

    @SuppressWarnings("unchecked")
    private static String markdown(Map<String, Object> inventoryJson, List<PackageCount> packages, List<ElementCheck> checks,
                                   Map<String, List<String>> nomenclature, int validationErrors) {
        Map<String, Object> meta = (Map<String, Object>) inventoryJson.get("metadata");
        Map<String, Integer> totals = (Map<String, Integer>) inventoryJson.get("totals");
        List<String> l = new ArrayList<>();
        l.add("# Inventaire du métamodèle CWM 1.1 (phase 0 du protocole E1)");
        l.add("");
        l.add("Fichier généré par `Phase0Inventory` — ne pas modifier à la main.");
        l.add("");
        l.add("- Date : " + meta.get("date"));
        l.add("- Commit : `" + meta.get("gitCommit") + "`"
                + (Boolean.TRUE.equals(meta.get("gitWorkingTreeModified")) ? " (arbre de travail modifié)" : ""));
        Map<String, Object> config = (Map<String, Object>) meta.get("configuration");
        l.add("- Métamodèle : `" + config.get("cwmEcore") + "`, SHA-256 `" + config.get("cwmEcoreSha256") + "`");
        l.add("- Totaux : " + totals.get("packages") + " paquetages, " + totals.get("classes") + " classes (dont "
                + totals.get("abstractClasses") + " abstraites), " + totals.get("enums") + " énumérations, "
                + totals.get("dataTypes") + " types de données");
        l.add("- Erreurs de validation Ecore du CWM d'origine : " + validationErrors + " (classes `*_container`, conservées)");
        l.add("");
        l.add("## Éléments nommés par le chapitre 4");
        l.add("");
        l.add("Statuts : `FOUND` nom qualifié exact ; `FOUND_ELSEWHERE` présent sous un autre nom qualifié ;");
        l.add("`AMBIGUOUS` plusieurs classifieurs de ce nom ; `MISSING` absent.");
        l.add("");
        l.add("| Nom dans le chapitre | Statut | Nom réel dans le CWM | Détail |");
        l.add("|---|---|---|---|");
        for (ElementCheck c : checks) {
            l.add("| `" + c.chapterName() + "` | " + c.status() + " | "
                    + String.join("<br>", c.actualNames().stream().map(n -> "`" + n + "`").toList()) + " | "
                    + c.detail().replace("|", "\\|") + " |");
        }
        l.add("");
        l.add("## Relations du paquetage BusinessNomenclature (règles N1–N3)");
        l.add("");
        l.add("Features, héritées comprises (`→` référence, `:` attribut, `@` classe de déclaration).");
        l.add("");
        nomenclature.forEach((cls, features) -> {
            l.add("- `" + cls + "` : " + String.join(", ", features.stream().map(f -> "`" + f + "`").toList()));
        });
        l.add("");
        l.add("## Classifieurs par paquetage");
        l.add("");
        l.add("| Paquetage | Classes | dont abstraites | Énumérations | Types de données |");
        l.add("|---|---:|---:|---:|---:|");
        for (PackageCount p : packages) {
            l.add("| `" + p.qualifiedName() + "` | " + p.classes() + " | " + p.abstractClasses() + " | "
                    + p.enums() + " | " + p.dataTypes() + " |");
        }
        l.add("");
        return String.join("\n", l);
    }
}
