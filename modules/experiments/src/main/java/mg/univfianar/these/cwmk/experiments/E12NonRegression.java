package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Expérience E1.2 — non-régression (définition 4.7, condition (ii)) : tout modèle conforme au
 * CWM d'origine reste conforme au CWM étendu par la couche Knowledge.
 *
 * Corpus : modèles fournis dans models/reference/ (s'il y en a) et modèles générés dans
 * models/generated/ — fragment du code 4.9 (Relational + dimension Module), schéma d'OULAD
 * importé de H2, dimension Module d'OULAD (Module → Programme → Domaine).
 * Pour chaque modèle : chargement et validation EMF avec le CWM d'origine seul, puis avec le CWM
 * étendu ; évaluation des invariants de la couche (codes 4.1–4.7, versions adaptée et corrigée).
 *
 * Sorties : results/E1.2-non-regression.csv, results/E1.2-non-regression.json.
 */
public final class E12NonRegression {

    private E12NonRegression() {
    }

    record Row(String model, String origin, int objectsOriginal, int errorsOriginal, int objectsExtended,
               int errorsExtended, boolean sameDiagnostics, int oclContextObjects, int oclNotAccepted) {
        boolean validOriginal() {
            return errorsOriginal == 0;
        }

        boolean validExtended() {
            return errorsExtended == 0;
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        Path generated = Files.createDirectories(root.resolve("models/generated"));

        // ------------------------------------------------------------ construction du corpus
        EPackage cwmForBuilding = new MetamodelLoader().loadCwm();
        CwmObjects objects = new CwmObjects(cwmForBuilding);
        Map<String, Object> corpus = new LinkedHashMap<>();

        RelationalImporter importer = new RelationalImporter(objects);
        RelationalImporter.Result caseStudy;
        try (Connection c = OuladDatabase.caseStudy("e12_case")) {
            caseStudy = importer.importSchema(c, "casEtude", "PUBLIC");
        }
        OlapModels.Result caseOlap = OlapModels.moduleDimension(objects, "casEtudeOlap", OlapModels.MODULE_HIERARCHY, true);
        ModelFiles.save(generated.resolve("cas-etude-4.9.xmi"), List.of(caseStudy.catalog(), caseOlap.schema()));
        corpus.put("cas-etude-4.9", RunMetadata.ordered("relational", caseStudy.counts(), "olapElements", caseOlap.elements().size()));

        long start = System.nanoTime();
        OuladDatabase.Loaded oulad = OuladDatabase.openFull();
        Map<String, Object> ouladInfo = new LinkedHashMap<>();
        RelationalImporter.Result ouladModel;
        try (Connection c = oulad.connection()) {
            ouladInfo.put("rows", OuladDatabase.rowCounts(c));
            ouladModel = importer.importSchema(c, "oulad", "PUBLIC");
        }
        ouladInfo.put("h2File", oulad.file().toString());
        ouladInfo.put("buildSeconds", oulad.buildNanos() / 1e9);
        ouladInfo.put("openAndImportSeconds", (System.nanoTime() - start) / 1e9);
        ModelFiles.save(generated.resolve("oulad-relational.xmi"), List.of(ouladModel.catalog()));
        corpus.put("oulad-relational", RunMetadata.ordered("relational", ouladModel.counts()));

        OlapModels.Result ouladOlap = OlapModels.moduleDimension(objects, "ouladOlap", OlapModels.MODULE_HIERARCHY, true);
        ModelFiles.save(generated.resolve("oulad-olap-module.xmi"), List.of(ouladOlap.schema()));
        corpus.put("oulad-olap-module", RunMetadata.ordered("olapElements", ouladOlap.elements().size()));

        // Témoin de sensibilité : modèle non conforme (références obligatoires absentes), à rejeter des deux côtés.
        ModelFiles.save(generated.resolve("temoin-non-conforme.xmi"), List.of(nonConformingControl(objects)));

        List<Path> models = new ArrayList<>();
        Path reference = root.resolve("models/reference");
        List<Path> referenceModels = new ArrayList<>();
        if (Files.isDirectory(reference)) {
            try (Stream<Path> s = Files.list(reference)) {
                s.filter(p -> p.toString().endsWith(".xmi")).sorted().forEach(referenceModels::add);
            }
        }
        models.addAll(referenceModels);
        models.add(generated.resolve("cas-etude-4.9.xmi"));
        models.add(generated.resolve("oulad-relational.xmi"));
        models.add(generated.resolve("oulad-olap-module.xmi"));
        Path control = generated.resolve("temoin-non-conforme.xmi");
        models.add(control);

        // ------------------------------------------------------------ validation avant / après
        EPackage originalCwm = new MetamodelLoader().loadCwm();
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> extended = new ArrayList<>();
        extended.add(layer.cwm());
        extended.addAll(layer.knowledge());
        KnowledgeInvariants invariants = new KnowledgeInvariants(
                Files.readString(root.resolve("spec/knowledge-layer.ocl"), StandardCharsets.UTF_8), layer.cwm(), layer.knowledge());

        List<Row> rows = new ArrayList<>();
        Map<String, Object> details = new LinkedHashMap<>();
        for (Path model : models) {
            Resource before = ModelFiles.load(model, List.of(originalCwm));
            Resource after = ModelFiles.load(model, extended);
            List<String> errorsBefore = ModelFiles.errors(before);
            List<String> errorsAfter = ModelFiles.errors(after);
            int contextObjects = 0;
            int notAccepted = 0;
            Map<String, Object> ocl = new LinkedHashMap<>();
            for (Variant v : List.of(Variant.ADAPTED, Variant.CORRECTED)) {
                Map<String, int[]> counts = invariants.evaluateAll(after.getResourceSet(), v);
                Map<String, Object> perInvariant = new LinkedHashMap<>();
                for (Map.Entry<String, int[]> e : counts.entrySet()) {
                    int[] c = e.getValue();
                    perInvariant.put(e.getKey(), RunMetadata.ordered("evaluated", c[0], "accepted", c[1], "rejected", c[2], "invalid", c[3]));
                    contextObjects += c[0];
                    notAccepted += c[2] + c[3];
                }
                ocl.put(v.name(), perInvariant);
            }
            String name = root.relativize(model).toString().replace('\\', '/');
            Row row = new Row(name, model.equals(control) ? "control" : referenceModels.contains(model) ? "reference" : "generated",
                    ModelFiles.objectCount(before), errorsBefore.size(), ModelFiles.objectCount(after), errorsAfter.size(),
                    errorsBefore.equals(errorsAfter), contextObjects, notAccepted);
            rows.add(row);
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("objectsByMetaclass", ModelFiles.countByMetaclass(before));
            d.put("errorsOriginal", errorsBefore);
            d.put("errorsExtended", errorsAfter);
            d.put("oclInvariants", ocl);
            details.put(name, d);
        }

        List<Row> corpusRows = rows.stream().filter(r -> !r.origin().equals("control")).toList();
        Row controlRow = rows.stream().filter(r -> r.origin().equals("control")).findFirst().orElseThrow();
        long validBefore = corpusRows.stream().filter(Row::validOriginal).count();
        long validAfter = corpusRows.stream().filter(r -> r.validOriginal() && r.validExtended()).count();
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("referenceModelsDirectory", "models/reference");
        config.put("referenceModels", referenceModels.size());
        config.put("generatedModelsDirectory", "models/generated");
        config.put("h2Directory", OuladDatabase.defaultDirectory().toString());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.2/non-regression", config));
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("models", corpusRows.size());
        summary.put("validWithOriginalCwm", validBefore);
        summary.put("validWithOriginalAndExtendedCwm", validAfter);
        summary.put("sameDiagnostics", corpusRows.stream().filter(Row::sameDiagnostics).count());
        summary.put("controlRejectedByBoth", !controlRow.validOriginal() && !controlRow.validExtended());
        summary.put("controlSameDiagnostics", controlRow.sameDiagnostics());
        summary.put("nonRegressionRate", validBefore == 0 ? null : (double) validAfter / validBefore);
        out.put("summary", summary);
        out.put("rows", rows);
        out.put("corpus", corpus);
        out.put("oulad", ouladInfo);
        out.put("details", details);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E1.2-non-regression.json").toFile(), out);

        StringBuilder csv = new StringBuilder("model,origin,objects_original,errors_original,valid_original,"
                + "objects_extended,errors_extended,valid_extended,same_diagnostics,ocl_context_objects,ocl_not_accepted\n");
        for (Row r : rows) {
            csv.append(String.join(",", r.model(), r.origin(), "" + r.objectsOriginal(), "" + r.errorsOriginal(),
                    "" + r.validOriginal(), "" + r.objectsExtended(), "" + r.errorsExtended(), "" + r.validExtended(),
                    "" + r.sameDiagnostics(), "" + r.oclContextObjects(), "" + r.oclNotAccepted())).append('\n');
        }
        Files.writeString(results.resolve("E1.2-non-regression.csv"), csv, StandardCharsets.UTF_8);
        System.out.printf("[E1.2] %d modèles (%d de référence) ; valides CWM d'origine %d, valides avant et après extension %d ; "
                        + "diagnostics identiques %d/%d ; témoin rejeté des deux côtés : %s (%d erreurs) ; résultats dans %s%n",
                corpusRows.size(), referenceModels.size(), validBefore, validAfter,
                corpusRows.stream().filter(Row::sameDiagnostics).count(), corpusRows.size(),
                summary.get("controlRejectedByBoth"), controlRow.errorsOriginal(), results);
    }

    /** Table avec une clé étrangère sans clé référencée et une dimension OLAP sans schéma : deux références [1..1] vides. */
    private static EObject nonConformingControl(CwmObjects objects) {
        EObject catalog = objects.create("Relational::Catalog", "temoin");
        CwmObjects.set(catalog, "defaultCharacterSetName", "");
        CwmObjects.set(catalog, "defaultCollationName", "");
        EObject schema = objects.create("Relational::Schema", "PUBLIC");
        CwmObjects.add(catalog, "ownedElement", schema);
        EObject table = objects.create("Relational::Table", "T");
        CwmObjects.add(schema, "ownedElement", table);
        EObject type = objects.create("Relational::SQLSimpleType", "INTEGER");
        CwmObjects.add(schema, "ownedElement", type);
        EObject column = objects.create("Relational::Column", "c");
        CwmObjects.setEnum(column, "changeability", "ck_changeable");
        CwmObjects.setEnum(column, "isNullable", "columnNullable");
        CwmObjects.set(column, "collationName", "");
        CwmObjects.set(column, "characterSetName", "");
        CwmObjects.set(column, "type", type);
        CwmObjects.add(table, "feature", column);
        EObject fk = objects.create("Relational::ForeignKey", "fk_sans_cle");
        CwmObjects.add(fk, "feature", column);
        CwmObjects.setEnum(fk, "updateRule", "importedKeyNoAction");
        CwmObjects.setEnum(fk, "deleteRule", "importedKeyNoAction");
        CwmObjects.setEnum(fk, "deferrability", "notDeferrable");
        CwmObjects.add(table, "ownedElement", fk); // uniqueKey [1..1] non renseignée
        EObject dimension = objects.create("Olap::Dimension", "SansSchema"); // schema [1..1] non renseigné
        CwmObjects.set(dimension, "isTime", Boolean.FALSE);
        CwmObjects.set(dimension, "isMeasure", Boolean.FALSE);
        CwmObjects.add(schema, "ownedElement", dimension);
        return catalog;
    }
}
