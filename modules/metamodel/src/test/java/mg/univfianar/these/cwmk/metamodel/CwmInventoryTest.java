package mg.univfianar.these.cwmk.metamodel;

import mg.univfianar.these.cwmk.metamodel.CwmInventory.ElementCheck;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.PackageCount;
import mg.univfianar.these.cwmk.metamodel.CwmInventory.Status;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0 : l'inventaire retrouve les éléments que nomment les sections 4.4 et 4.5,
 * et signale les noms qualifiés qui diffèrent du chapitre (consigne « À vérifier (1) »).
 */
@Tag("phase-0")
@Tag("sec-4.4")
class CwmInventoryTest {

    private static CwmInventory inventory;

    @BeforeAll
    static void load() {
        inventory = new CwmInventory(new MetamodelLoader().loadCwm());
    }

    @Test
    void packageCountsShouldCoverAll289Classes() {
        List<PackageCount> counts = inventory.packageCounts();
        assertEquals(38, counts.size());
        assertEquals(289, counts.stream().mapToInt(PackageCount::classes).sum());
    }

    @Test
    void exactChapterNamesShouldBeFound() {
        for (String name : List.of("Core::ModelElement", "Relational::Table", "Relational::ForeignKey",
                "KeysIndexes::UniqueKey", "Relationships::Association", "BusinessNomenclature::Concept")) {
            assertEquals(Status.FOUND, inventory.check(name).status(), name);
        }
    }

    @Test
    void olapPackageShouldBeNamedOlapNotOLAP() {
        ElementCheck level = inventory.check("OLAP::Level");
        assertEquals(Status.FOUND_ELSEWHERE, level.status());
        assertEquals(List.of("CWM::Olap::Level"), level.actualNames());
    }

    @Test
    void dimensionShouldBeAmbiguousBetweenMultidimensionalAndOlap() {
        ElementCheck dimension = inventory.check("OLAP::Dimension");
        assertEquals(Status.AMBIGUOUS, dimension.status());
        assertTrue(dimension.actualNames().contains("CWM::Olap::Dimension"));
        assertTrue(dimension.actualNames().contains("CWM::Multidimensional::Dimension"));
        assertEquals(Status.FOUND, inventory.check("Olap::Dimension").status());
    }

    @Test
    void nullableTypeShouldLiveInRelationalEnumerations() {
        ElementCheck literal = inventory.check("Relational::NullableType#columnNoNulls");
        assertEquals(Status.FOUND_ELSEWHERE, literal.status());
        assertEquals(List.of("CWM::Relational::Enumerations::NullableType#columnNoNulls"), literal.actualNames());
    }

    @Test
    void inheritedFeaturesShouldBeResolved() {
        ElementCheck owner = inventory.check("Relational::Column.owner");
        assertEquals(Status.FOUND, owner.status());
        assertTrue(owner.detail().contains("CWM::Core::Feature"), owner.detail());
        assertEquals(Status.MISSING, inventory.check("Relational::Column.doesNotExist").status());
    }
}
