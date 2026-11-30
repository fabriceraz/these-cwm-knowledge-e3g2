package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.CwmInventory;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.ElementCheck;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.Status;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.strategies.fd.Tane;
import mg.univfianar.these.cwmk.strategies.fd.Tane.FunctionalDependency;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import smile.association.ARM;
import smile.association.AssociationRule;
import smile.association.FPGrowth;
import smile.association.FPTree;
import smile.base.cart.SplitRule;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.data.vector.IntVector;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.stream.LongStream;

/**
 * Phase 0 du protocole E2 (docs/E2-protocole.md) : inventaire des noms du CWM et de la couche Knowledge
 * cités par les sections 5.3 et 5.4 et par spec/learning-reinjection.ocl (results/E2/inventaire-cwm-ch5.md
 * et .json), et test hors ligne de l'outillage d'apprentissage (results/E2/phase0-outillage-E2.json) :
 * Smile (FP-growth pour s1, forêt aléatoire pour s6), TANE (s2), DL-Learner (s4) et plongements (s5).
 *
 * <p>Les sorties de l'outillage sont des essais de fonctionnement, non des résultats d'E2 : elles ne
 * servent à aucun verdict.
 *
 * Usage : {@code mvn -q -f modules/experiments-e2/pom.xml exec:java}
 */
public final class E2Phase0 {

    /** Classes du CWM nommées par le chapitre 5, telles qu'écrites (paquetage indiqué par le texte). */
    static final List<String> CWM_CLASSES = List.of(
            "Core::ModelElement",
            "DataMining::MiningModel",
            "WarehouseOperation::ChangeRequest",
            "WarehouseOperation::ActivityExecution",
            "WarehouseOperation::StepExecution",
            "WarehouseOperation::Measurement",
            "WarehouseProcess::WarehouseProcess",
            "WarehouseProcess::WarehouseActivity",
            "WarehouseProcess::WarehouseEvent",
            "Relational::View",
            "Relational::View.queryExpression",
            "Relational::SQLIndex",
            "Olap::MemberSelection",
            "Olap::LevelBasedHierarchy",
            "BusinessNomenclature::Concept",
            "BusinessNomenclature::Term");

    /** Paquetages du CWM nommés par le chapitre 5 (tableau 5.5, section 5.3), tels qu'écrits. */
    static final List<String> CWM_PACKAGES = List.of(
            "DataMining", "WarehouseOperation", "WarehouseProcess", "Expressions", "InformationReporting",
            "BusinessNomenclature", "Olap", "Relational");

    /** Éléments de la couche Knowledge (E1) que les codes 5.1 à 5.4 et la section 5.4.4 supposent. */
    static final List<String> KNOWLEDGE_ELEMENTS = List.of(
            "CoreExtension::AnnotatedElement",
            "AcquiredExplicit::KnowledgeUnit.content",
            "AcquiredExplicit::AcquiredKnowledge",
            "AcquiredExplicit::AcquiredKnowledge.status",
            "AcquiredExplicit::Provenance.strategy",
            "AcquiredExplicit::KnowledgeStatus#confirmed",
            "Mapping::TransformationTrace",
            "Mapping::TraceKind#revision");

    static final long SEED = 20261025L;

    private E2Phase0() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        Path results = Files.createDirectories(root.resolve("results/E2"));
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

        MetamodelLoader loader = new MetamodelLoader();
        EPackage cwm = loader.load(root.resolve("models/cwm/cwm.ecore"));
        CwmInventory inventory = new CwmInventory(cwm);
        List<ElementCheck> classes = inventory.check(CWM_CLASSES);
        List<Map<String, Object>> packages = CWM_PACKAGES.stream().map(p -> packageCheck(cwm, p)).toList();
        List<String> eventSubclasses = subclasses(cwm, inventory.findClassifierExactly("WarehouseProcess::Events::WarehouseEvent"));
        List<EPackage> knowledgeRoots = new MetamodelLoader().loadAll(root.resolve("models/knowledge/knowledge.ecore"));
        List<Map<String, Object>> knowledge = KNOWLEDGE_ELEMENTS.stream().map(n -> knowledgeCheck(knowledgeRoots, n)).toList();

        Map<String, Object> inv = new LinkedHashMap<>();
        inv.put("metadata", RunMetadata.collect(root, "E2/phase-0/inventaire-cwm-ch5",
                RunMetadata.ordered("cwmEcore", "models/cwm/cwm.ecore", "knowledgeEcore", "models/knowledge/knowledge.ecore",
                        "e2ToolVersions", e2Versions())));
        inv.put("cwmClasses", classes);
        inv.put("cwmPackages", packages);
        inv.put("warehouseEventSubclasses", eventSubclasses);
        inv.put("knowledgeElements", knowledge);
        json.writeValue(results.resolve("inventaire-cwm-ch5.json").toFile(), inv);
        Files.writeString(results.resolve("inventaire-cwm-ch5.md"), markdown(inv, classes, packages, eventSubclasses, knowledge),
                StandardCharsets.UTF_8);

        Map<String, Object> tools = new LinkedHashMap<>();
        tools.put("metadata", RunMetadata.collect(root, "E2/phase-0/outillage",
                RunMetadata.ordered("seed", SEED, "e2ToolVersions", e2Versions(),
                        "note", "essais de fonctionnement hors ligne ; aucun verdict d'E2 n'en dépend")));
        Path oulad = root.resolve("data/oulad");
        tools.put("smileFpGrowth_s1", fpGrowthCheck(oulad));
        tools.put("smileRandomForest_s6", randomForestCheck(oulad));
        tools.put("tane_s2", taneCheck(oulad));
        tools.put("dlLearner_s4", classPresence("org.dllearner.core.AbstractCELA",
                "repli : apprenant par raffinement restreint au gabarit de spec/strategies.md (décision de l'auteur, 25/10/2026)"));
        tools.put("embeddings_s5", classPresence("org.deeplearning4j.models.word2vec.Word2Vec",
                "repli : similarité n-grammes de caractères TF-IDF, cosinus (décision de l'auteur, 25/10/2026)"));
        json.writeValue(results.resolve("phase0-outillage-E2.json").toFile(), tools);

        long exact = classes.stream().filter(c -> c.status() == Status.FOUND).count();
        long packagesFound = packages.stream().filter(p -> "FOUND".equals(p.get("status"))).count();
        System.out.printf("[E2 phase 0] classes du CWM : %d/%d trouvées telles quelles ; paquetages : %d/%d ; résultats dans %s%n",
                exact, classes.size(), packagesFound, packages.size(), results);
    }

    // ------------------------------------------------------------------ inventaire

    private static Map<String, Object> packageCheck(EPackage cwm, String name) {
        List<String> paths = new ArrayList<>();
        collectPackages(cwm, name, paths);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("chapterName", name);
        boolean direct = cwm.getESubpackages().stream().anyMatch(p -> p.getName().equals(name));
        out.put("status", direct ? "FOUND" : paths.isEmpty() ? "MISSING" : "FOUND_ELSEWHERE");
        out.put("actualPaths", paths);
        return out;
    }

    private static void collectPackages(EPackage pkg, String name, List<String> out) {
        for (EPackage sub : pkg.getESubpackages()) {
            if (sub.getName().equals(name)) {
                out.add(qualifiedName(sub));
            }
            collectPackages(sub, name, out);
        }
    }

    private static List<String> subclasses(EPackage cwm, EClassifier base) {
        List<String> out = new ArrayList<>();
        if (!(base instanceof EClass baseClass)) {
            return out;
        }
        collectSubclasses(cwm, baseClass, out);
        out.sort(null);
        return out;
    }

    private static void collectSubclasses(EPackage pkg, EClass base, List<String> out) {
        for (EClassifier c : pkg.getEClassifiers()) {
            if (c instanceof EClass e && e != base && base.isSuperTypeOf(e)) {
                out.add(qualifiedName(e) + (e.isAbstract() ? " (abstraite)" : ""));
            }
        }
        for (EPackage sub : pkg.getESubpackages()) {
            collectSubclasses(sub, base, out);
        }
    }

    /** Élément « Paquetage::Classe », « …Classe.feature » ou « …Énumération#littéral » de la couche Knowledge. */
    private static Map<String, Object> knowledgeCheck(List<EPackage> roots, String name) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("name", name);
        String path = name;
        String member = null;
        char kind = ' ';
        int hash = name.indexOf('#');
        int dot = name.indexOf('.');
        if (hash >= 0) {
            path = name.substring(0, hash);
            member = name.substring(hash + 1);
            kind = '#';
        } else if (dot >= 0) {
            path = name.substring(0, dot);
            member = name.substring(dot + 1);
            kind = '.';
        }
        String[] parts = path.split("::");
        EPackage pkg = roots.stream().filter(p -> p.getName().equals(parts[0])).findFirst().orElse(null);
        EClassifier classifier = pkg == null ? null : pkg.getEClassifier(parts[1]);
        if (classifier == null) {
            out.put("status", "MISSING");
            return out;
        }
        if (kind == '.') {
            EStructuralFeature f = classifier instanceof EClass e ? e.getEStructuralFeature(member) : null;
            out.put("status", f == null ? "MISSING" : "FOUND");
            if (f != null) {
                out.put("type", qualifiedName(f.getEType()));
                out.put("lowerBound", f.getLowerBound());
                out.put("upperBound", f.getUpperBound());
                out.put("declaredIn", qualifiedName(f.getEContainingClass()));
            }
        } else if (kind == '#') {
            boolean found = classifier instanceof EEnum e && e.getEEnumLiteral(member) != null;
            out.put("status", found ? "FOUND" : "MISSING");
            if (classifier instanceof EEnum e) {
                out.put("literals", e.getELiterals().stream().map(l -> l.getName()).toList());
            }
        } else {
            out.put("status", "FOUND");
            if (classifier instanceof EClass e) {
                out.put("abstract", e.isAbstract());
                out.put("features", e.getEStructuralFeatures().stream().map(EStructuralFeature::getName).toList());
            }
        }
        return out;
    }

    /** Nom qualifié par les paquetages englobants, racine comprise (même forme que dans l'inventaire d'E1). */
    private static String qualifiedName(EPackage pkg) {
        EPackage parent = pkg.getESuperPackage();
        return parent == null ? pkg.getName() : qualifiedName(parent) + "::" + pkg.getName();
    }

    private static String qualifiedName(EClassifier classifier) {
        if (classifier == null) {
            return "void";
        }
        EPackage pkg = classifier.getEPackage();
        return pkg == null ? "?::" + classifier.getName() : qualifiedName(pkg) + "::" + classifier.getName();
    }

    // ------------------------------------------------------------------ outillage

    /** s1 : FP-growth de Smile sur les attributs catégoriels de studentInfo (présentation 2013J). */
    private static Map<String, Object> fpGrowthCheck(Path oulad) {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            List<String> cols = List.of("gender", "region", "highest_education", "age_band", "disability", "final_result");
            List<List<String>> rows = csv(oulad.resolve("studentInfo.csv"), cols, "code_presentation = '2013J'");
            Map<String, Integer> items = new TreeMap<>();
            int[][] transactions = new int[rows.size()][];
            for (int r = 0; r < rows.size(); r++) {
                int[] t = new int[cols.size()];
                for (int c = 0; c < cols.size(); c++) {
                    String item = cols.get(c) + "=" + rows.get(r).get(c);
                    items.putIfAbsent(item, items.size());
                    t[c] = items.get(item);
                }
                transactions[r] = t;
            }
            long start = System.nanoTime();
            FPTree tree = FPTree.of(0.1, transactions);
            long itemsets = FPGrowth.apply(tree).count();
            List<AssociationRule> rules = ARM.apply(0.8, tree).toList();
            out.put("ok", true);
            out.put("transactions", rows.size());
            out.put("distinctItems", items.size());
            out.put("minSupport", 0.1);
            out.put("minConfidence", 0.8);
            out.put("frequentItemsets", itemsets);
            out.put("rules", rules.size());
            out.put("ms", (System.nanoTime() - start) / 1e6);
        } catch (Throwable e) {
            out.put("ok", false);
            out.put("error", e.getClass().getName() + ": " + e.getMessage());
        }
        return out;
    }

    /** s6 : forêt aléatoire de Smile (graine fixée), apprise sur 2013B–2013J, appliquée à 2014B (Fail/Withdrawn). */
    private static Map<String, Object> randomForestCheck(Path oulad) {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            List<String> cols = List.of("num_of_prev_attempts", "studied_credits", "disability", "final_result");
            List<List<String>> train = csv(oulad.resolve("studentInfo.csv"), cols, "code_presentation IN ('2013B', '2013J')");
            List<List<String>> test = csv(oulad.resolve("studentInfo.csv"), cols, "code_presentation = '2014B'");
            DataFrame trainDf = frame(train);
            DataFrame testDf = frame(test);
            long start = System.nanoTime();
            RandomForest forest = RandomForest.fit(Formula.lhs("y"), trainDf, 50, 2, SplitRule.GINI, 20, 500, 5, 1.0,
                    null, LongStream.range(SEED, SEED + 50));
            int correct = 0;
            for (int i = 0; i < testDf.size(); i++) {
                if (forest.predict(testDf.get(i)) == testDf.getInt(i, "y")) {
                    correct++;
                }
            }
            out.put("ok", true);
            out.put("trainRows", train.size());
            out.put("testRows", test.size());
            out.put("trees", 50);
            out.put("testAccuracy", (double) correct / testDf.size());
            out.put("ms", (System.nanoTime() - start) / 1e6);
        } catch (Throwable e) {
            out.put("ok", false);
            out.put("error", e.getClass().getName() + ": " + e.getMessage());
        }
        return out;
    }

    private static DataFrame frame(List<List<String>> rows) {
        double[][] x = new double[rows.size()][3];
        int[] y = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            List<String> r = rows.get(i);
            x[i][0] = Double.parseDouble(r.get(0));
            x[i][1] = Double.parseDouble(r.get(1));
            x[i][2] = "Y".equals(r.get(2)) ? 1 : 0;
            y[i] = ("Fail".equals(r.get(3)) || "Withdrawn".equals(r.get(3))) ? 1 : 0;
        }
        return DataFrame.of(x, "prevAttempts", "studiedCredits", "disability").merge(IntVector.of("y", y));
    }

    /** s2 : TANE (dépendances exactes et approchées) sur la hiérarchie des modules et sur courses. */
    private static Map<String, Object> taneCheck(Path oulad) {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            List<String> hierarchy = List.of("code_module", "code_programme", "code_domaine");
            out.put("hierarchieModule", taneRun(hierarchy, csv(oulad.resolve("hierarchie-module.csv"), hierarchy, null), 0));
            List<String> courses = List.of("code_module", "code_presentation", "module_presentation_length");
            out.put("courses", taneRun(courses, csv(oulad.resolve("courses.csv"), courses, null), 0));
            List<String> info = List.of("code_module", "code_presentation", "region", "highest_education", "age_band",
                    "final_result");
            out.put("studentInfo2013J_epsilon0.05", taneRun(info,
                    csv(oulad.resolve("studentInfo.csv"), info, "code_presentation = '2013J'"), 0.05));
            out.put("ok", true);
        } catch (Throwable e) {
            out.put("ok", false);
            out.put("error", e.getClass().getName() + ": " + e.getMessage());
        }
        return out;
    }

    private static Map<String, Object> taneRun(List<String> attrs, List<List<String>> rows, double epsilon) {
        long start = System.nanoTime();
        List<FunctionalDependency> fds = Tane.discover(attrs, rows, epsilon);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("rows", rows.size());
        out.put("epsilon", epsilon);
        out.put("dependencies", fds.stream().map(FunctionalDependency::toString).toList());
        out.put("ms", (System.nanoTime() - start) / 1e6);
        return out;
    }

    private static Map<String, Object> classPresence(String className, String fallback) {
        Map<String, Object> out = new LinkedHashMap<>();
        boolean present;
        try {
            Class.forName(className, false, E2Phase0.class.getClassLoader());
            present = true;
        } catch (ClassNotFoundException | LinkageError e) {
            present = false;
        }
        out.put("probeClass", className);
        out.put("onClasspath", present);
        out.put("decision", present ? "bibliothèque disponible" : fallback);
        return out;
    }

    /** Colonnes {@code cols} d'un CSV d'OULAD, lues par H2 (CSVREAD, qui met les en-têtes en majuscules), filtrées et triées pour un ordre stable. */
    private static List<List<String>> csv(Path file, List<String> cols, String where) throws Exception {
        String select = String.join(", ", cols.stream().map(c -> "\"" + c.toUpperCase(java.util.Locale.ROOT) + "\"").toList());
        String sql = "SELECT " + select + " FROM CSVREAD('" + file.toAbsolutePath().toString().replace("'", "''") + "')"
                + (where == null ? "" : " WHERE " + where.replace("code_presentation", "\"CODE_PRESENTATION\""))
                + " ORDER BY " + select;
        List<List<String>> rows = new ArrayList<>();
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e2phase0");
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                List<String> row = new ArrayList<>();
                for (int i = 1; i <= cols.size(); i++) {
                    row.add(rs.getString(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static Map<String, String> e2Versions() {
        Properties p = new Properties();
        try (InputStream in = E2Phase0.class.getResourceAsStream("/e2-versions.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> out = new TreeMap<>();
        p.stringPropertyNames().forEach(k -> out.put(k, p.getProperty(k)));
        return out;
    }

    // ------------------------------------------------------------------ rapport

    @SuppressWarnings("unchecked")
    private static String markdown(Map<String, Object> inv, List<ElementCheck> classes, List<Map<String, Object>> packages,
                                   List<String> eventSubclasses, List<Map<String, Object>> knowledge) {
        Map<String, Object> meta = (Map<String, Object>) inv.get("metadata");
        List<String> l = new ArrayList<>();
        l.add("# Inventaire des noms cités par le chapitre 5 (phase 0 du protocole E2)");
        l.add("");
        l.add("Fichier généré par `E2Phase0` — ne pas modifier à la main.");
        l.add("");
        l.add("- Date : " + meta.get("date"));
        l.add("- Commit : `" + meta.get("gitCommit") + "`"
                + (Boolean.TRUE.equals(meta.get("gitWorkingTreeModified")) ? " (arbre de travail modifié)" : ""));
        l.add("");
        l.add("## Classes du CWM (sections 5.3, 5.4, figure 5.2, codes 5.1 à 5.4)");
        l.add("");
        l.add("Statuts : `FOUND` nom qualifié exact ; `FOUND_ELSEWHERE` présent sous un autre nom qualifié ;");
        l.add("`AMBIGUOUS` plusieurs classifieurs de ce nom ; `MISSING` absent.");
        l.add("");
        l.add("| Nom dans le chapitre | Statut | Nom réel dans le CWM |");
        l.add("|---|---|---|");
        for (ElementCheck c : classes) {
            l.add("| `" + c.chapterName() + "` | " + c.status() + " | "
                    + String.join("<br>", c.actualNames().stream().map(n -> "`" + n + "`").toList()) + " |");
        }
        l.add("");
        l.add("Sous-classes de `WarehouseEvent` : " + String.join(", ", eventSubclasses.stream().map(s -> "`" + s + "`").toList()) + ".");
        l.add("");
        l.add("## Paquetages du CWM (tableau 5.5)");
        l.add("");
        l.add("| Nom dans le chapitre | Statut | Chemin réel |");
        l.add("|---|---|---|");
        for (Map<String, Object> p : packages) {
            l.add("| `" + p.get("chapterName") + "` | " + p.get("status") + " | "
                    + String.join("<br>", ((List<String>) p.get("actualPaths")).stream().map(n -> "`" + n + "`").toList()) + " |");
        }
        l.add("");
        l.add("## Couche Knowledge (E1) supposée par les codes 5.1 à 5.4 et la section 5.4.4");
        l.add("");
        l.add("| Élément | Statut | Détail |");
        l.add("|---|---|---|");
        for (Map<String, Object> k : knowledge) {
            Map<String, Object> detail = new LinkedHashMap<>(k);
            detail.remove("name");
            detail.remove("status");
            l.add("| `" + k.get("name") + "` | " + k.get("status") + " | " + detail.toString().replace("|", "\\|") + " |");
        }
        l.add("");
        return String.join("\n", l);
    }
}
