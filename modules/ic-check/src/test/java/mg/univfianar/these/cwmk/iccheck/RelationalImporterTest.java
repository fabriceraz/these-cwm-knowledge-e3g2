package mg.univfianar.these.cwmk.iccheck;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.MetamodelLoader;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * E1.2 (définition 4.7 (ii)) : le schéma relationnel d'une base H2 s'importe en modèle
 * CWM {@code Relational} conforme au CWM d'origine ; cas du fragment du code 4.9.
 */
@Tag("def-4.7")
@Tag("E1.2")
class RelationalImporterTest {

    private static EPackage cwm;
    private static RelationalImporter.Result caseStudy;

    @BeforeAll
    static void importCaseStudy() throws Exception {
        cwm = new MetamodelLoader().loadCwm();
        try (Connection c = OuladDatabase.caseStudy("importer_test")) {
            caseStudy = new RelationalImporter(new CwmObjects(cwm)).importSchema(c, "casEtude", "PUBLIC");
        }
    }

    @Test
    void shouldImportTheThreeTablesOfCode49() {
        assertEquals(List.of("Etudiant", "Evaluation", "Module"), caseStudy.tables().keySet().stream().sorted().toList());
        assertEquals(Map.of("tables", 3, "columns", 8, "sqlTypes", 3, "primaryKeys", 3, "foreignKeys", 2,
                "checkConstraints", 1, "notNullColumns", 8), caseStudy.counts());
    }

    @Test
    void foreignKeyShouldReferenceThePrimaryKeyOfModule() {
        EObject fk = caseStudy.keys().entrySet().stream()
                .filter(e -> e.getKey().startsWith("Evaluation#") && e.getValue().eClass().getName().equals("ForeignKey"))
                .map(Map.Entry::getValue)
                .filter(k -> ((List<?>) CwmObjects.get(k, "feature")).contains(caseStudy.columns().get("Evaluation.code_module")))
                .findFirst().orElseThrow();
        assertSame(caseStudy.keys().get("Module#PK"), CwmObjects.get(fk, "uniqueKey"));
    }

    @Test
    void checkConstraintShouldKeepItsSqlClauseAndColumn() {
        EObject check = caseStudy.keys().entrySet().stream()
                .filter(e -> e.getValue().eClass().getName().equals("CheckConstraint"))
                .map(Map.Entry::getValue).findFirst().orElseThrow();
        EObject body = (EObject) CwmObjects.get(check, "body");
        assertEquals("SQL", CwmObjects.get(body, "language"));
        assertEquals(List.of(caseStudy.columns().get("Evaluation.note")), CwmObjects.get(check, "constrainedElement"));
        System.out.println("[E1.2] CHECK importé : " + CwmObjects.get(body, "body"));
    }

    @Test
    void savedModelShouldReloadAndValidateAgainstTheOriginalCwm(@TempDir Path dir) {
        Path file = dir.resolve("cas-etude.xmi");
        ModelFiles.save(file, List.of(caseStudy.catalog()));
        Resource r = ModelFiles.load(file, List.of(new MetamodelLoader().loadCwm()));
        assertEquals(List.of(), ModelFiles.errors(r));
    }
}
