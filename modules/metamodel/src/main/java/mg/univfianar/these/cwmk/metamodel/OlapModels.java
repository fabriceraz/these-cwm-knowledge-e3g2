package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Modèles du paquetage {@code Olap} du CWM : la dimension Module du cas d'étude
 * (section 4.6.1), de niveau de base Module, avec la hiérarchie Module → Programme → Domaine.
 *
 * Les niveaux sont des {@code memberSelection} de la dimension (dans le CWM, {@code Level}
 * spécialise {@code MemberSelection}) ; la hiérarchie est une {@code LevelBasedHierarchy}
 * dont les {@code HierarchyLevelAssociation} sont ordonnées du niveau de base vers le sommet.
 * Le CWM n'a pas d'attribut pour le caractère strict d'une hiérarchie : une hiérarchie
 * « déclarée stricte » (section 4.6.1) porte la valeur étiquetée {@link #STRICT_TAG} = {@code true}
 * (décision D-19) ; sans elle, la règle O3 ne produit pas l'axiome ≤1.
 */
public final class OlapModels {

    /** Schéma OLAP et index des éléments par nom (dimension, niveaux, hiérarchie, associations). */
    public record Result(EObject schema, Map<String, EObject> elements) {
    }

    private OlapModels() {
    }

    /** Étiquette (Core::TaggedValue) qui déclare une hiérarchie stricte (D-19). */
    public static final String STRICT_TAG = "strict";

    public static Result moduleDimension(CwmObjects cwm, String schemaName, List<String> levelsFromBase, boolean strict) {
        Map<String, EObject> elements = new LinkedHashMap<>();
        EObject schema = cwm.create("Olap::Schema", schemaName);
        EObject dimension = cwm.create("Olap::Dimension", "Module");
        CwmObjects.set(dimension, "isTime", Boolean.FALSE);
        CwmObjects.set(dimension, "isMeasure", Boolean.FALSE);
        CwmObjects.add(schema, "dimension", dimension);
        elements.put("dimension:Module", dimension);

        EObject hierarchy = cwm.create("Olap::LevelBasedHierarchy", String.join("_", levelsFromBase));
        CwmObjects.add(dimension, "hierarchy", hierarchy);
        if (strict) {
            EObject tag = cwm.create("Core::TaggedValue", null);
            CwmObjects.set(tag, "tag", STRICT_TAG);
            CwmObjects.set(tag, "value", "true");
            CwmObjects.add(hierarchy, "taggedValue", tag);
        }
        elements.put("hierarchy", hierarchy);
        for (String levelName : levelsFromBase) {
            EObject level = cwm.create("Olap::Level", levelName);
            CwmObjects.add(dimension, "memberSelection", level);
            elements.put("level:" + levelName, level);
            EObject association = cwm.create("Olap::HierarchyLevelAssociation", levelName);
            CwmObjects.set(association, "currentLevel", level);
            CwmObjects.add(hierarchy, "hierarchyLevelAssociation", association);
            elements.put("association:" + levelName, association);
        }
        return new Result(schema, elements);
    }

    /** Vrai si l'élément porte la valeur étiquetée {@code strict = true}. */
    public static boolean isStrict(EObject element) {
        @SuppressWarnings("unchecked")
        List<EObject> tags = (List<EObject>) CwmObjects.get(element, "taggedValue");
        return tags.stream().anyMatch(t -> STRICT_TAG.equals(CwmObjects.get(t, "tag"))
                && "true".equalsIgnoreCase((String) CwmObjects.get(t, "value")));
    }

    /** Hiérarchie du cas d'étude : Module → Programme → Domaine. */
    public static final List<String> MODULE_HIERARCHY = List.of("Module", "Programme", "Domaine");
}
