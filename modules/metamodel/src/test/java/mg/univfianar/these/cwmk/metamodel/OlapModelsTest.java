package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * E1.2 : la dimension Module du cas d'étude (section 4.6.1) se représente dans le paquetage
 * Olap du CWM d'origine et reste conforme une fois relue avec le CWM étendu.
 */
@Tag("def-4.7")
@Tag("E1.2")
class OlapModelsTest {

    @Test
    void moduleDimensionShouldHaveThreeOrderedLevels() {
        EPackage cwm = new MetamodelLoader().loadCwm();
        OlapModels.Result r = OlapModels.moduleDimension(new CwmObjects(cwm), "s", OlapModels.MODULE_HIERARCHY, true);
        EObject hierarchy = r.elements().get("hierarchy");
        @SuppressWarnings("unchecked")
        List<EObject> associations = (List<EObject>) CwmObjects.get(hierarchy, "hierarchyLevelAssociation");
        assertEquals(List.of("Module", "Programme", "Domaine"),
                associations.stream().map(a -> (String) CwmObjects.get((EObject) CwmObjects.get(a, "currentLevel"), "name")).toList());
        assertSame(r.elements().get("dimension:Module"), CwmObjects.get(r.elements().get("level:Domaine"), "dimension"));
    }

    @Test
    void savedDimensionShouldBeValidBeforeAndAfterExtension(@TempDir Path dir) {
        EPackage cwm = new MetamodelLoader().loadCwm();
        Path file = dir.resolve("olap.xmi");
        ModelFiles.save(file, List.of(OlapModels.moduleDimension(new CwmObjects(cwm), "s", OlapModels.MODULE_HIERARCHY, true).schema()));
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> extended = new java.util.ArrayList<>(layer.knowledge());
        extended.add(0, layer.cwm());
        Resource before = ModelFiles.load(file, List.of(new MetamodelLoader().loadCwm()));
        Resource after = ModelFiles.load(file, extended);
        assertEquals(List.of(), ModelFiles.errors(before));
        assertEquals(List.of(), ModelFiles.errors(after));
        assertEquals(ModelFiles.objectCount(before), ModelFiles.objectCount(after));
    }
}
