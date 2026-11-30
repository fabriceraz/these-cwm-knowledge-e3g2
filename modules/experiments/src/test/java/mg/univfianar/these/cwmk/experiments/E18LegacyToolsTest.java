package mg.univfianar.these.cwmk.experiments;

import CWM.Core.ModelElement;
import mg.univfianar.these.cwmk.legacy.LegacyCwmInventory;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.PackageNotFoundException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.8 (principe P5, seconde conséquence) : le CWM généré se raccorde à la couche Knowledge, se
 * charge comme le CWM dynamique, et l'outil hérité lit un modèle étendu (avec ou sans la couche) ;
 * le code généré de la couche (knowledge-generated) correspond à knowledge.ecore.
 * Modèle étendu : models/generated/e15/cas-etude.xmi (sortie d'E1.5, versionnée).
 */
@Tag("P5")
@Tag("E1.8")
class E18LegacyToolsTest {

    @Test
    void generatedCwmAndLegacyTool() throws Exception {
        Path root = ProjectRoot.locate();
        Path base = root.resolve("models/generated/cas-etude-4.9.xmi");
        Path extended = root.resolve("models/generated/e15/cas-etude.xmi");
        E18LegacyTools.ResourceSetFactory aware = new E18LegacyTools.ResourceSetFactory(true);
        E18LegacyTools.ResourceSetFactory ignorant = new E18LegacyTools.ResourceSetFactory(false);
        Map<String, Object> link = aware.check();
        assertEquals(Boolean.TRUE, link.get("isGeneratedModelElement"));
        // Le code généré de la couche (knowledge-generated) est à jour de knowledge.ecore.
        assertEquals(Boolean.TRUE, link.get("sameSignatureAsKnowledgeEcore"));
        assertEquals("CWM.Core.impl.ModelElementImpl", link.get("annotatedElementImplSuperclass"));

        // C2 : mêmes objets et mêmes diagnostics en statique et en dynamique.
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> dynamic = new ArrayList<>(List.of(layer.cwm()));
        dynamic.addAll(layer.knowledge());
        Resource d = ModelFiles.load(extended, dynamic);
        Resource s = LegacyCwmInventory.load(aware.create(), extended, Map.of());
        assertEquals(ModelFiles.countByMetaclass(d), ModelFiles.countByMetaclass(s));

        // C3 : avec la couche, ses éléments sont des ModelElement (D-41, D-42) ; aucune ligne du CWM n'est perdue.
        EObject first = s.getContents().stream().filter(o -> !(o.eClass().getEPackage().getName().equals("Relational")
                || o.eClass().getEPackage().getName().equals("Olap"))).findFirst().orElseThrow();
        assertTrue(first instanceof ModelElement);
        List<String> withLayer = LegacyCwmInventory.inventory(s).lines();
        List<String> cwmOnly = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(), base, Map.of())).lines();
        assertTrue(withLayer.containsAll(cwmOnly));

        // C4a : sans la couche, échec par défaut, lecture tolérante identique au modèle CWM seul.
        IOException e = assertThrows(IOException.class, () -> LegacyCwmInventory.load(ignorant.create(), extended, Map.of()));
        assertTrue(e.getCause() instanceof PackageNotFoundException, String.valueOf(e.getCause()));
        LegacyCwmInventory.Inventory lax = LegacyCwmInventory.inventory(
                LegacyCwmInventory.load(ignorant.create(), extended, E18LegacyTools.laxOptions()));
        // Le modèle d'E1.5 contient aussi les structures de T_K->MD : la référence est la lecture informée,
        // privée d'une ligne par racine de la couche.
        assertFalse(lax.ignoredRoots() == 0);
        assertTrue(withLayer.containsAll(lax.lines()));
        assertEquals(withLayer.size() - lax.ignoredRoots(), lax.lines().size());
    }
}
