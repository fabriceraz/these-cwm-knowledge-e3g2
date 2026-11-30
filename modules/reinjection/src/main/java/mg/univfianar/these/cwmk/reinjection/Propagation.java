package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.transfo.K2md;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EDataType;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EEnumLiteral;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Effets des opérations Confirmer et Retirer (définition 5.6) sur le référentiel.
 *
 * <p>Confirmer(k) traduit le contenu de k par T_K→MD (règles K1 à K6 d'E1, K3 corrigée par défaut, D-38 ; K4 et
 * K5 seulement pour les concepts de ρ). La trace « revision » qui en résulte est <em>complète</em> : un instantané du
 * référentiel avant la propagation permet d'y inscrire tout objet créé — y compris ceux qu'une règle ne déclare pas
 * comme structure, telle la valeur étiquetée « hiérarchie stricte » de K3 — et, pour toute propriété modifiée d'un
 * objet existant (K5 sur {@code isNullable}), sa valeur antérieure, dans une valeur étiquetée {@code
 * reinjection:previous:<propriété>} attachée à l'objet (D2-13). Les sorties des traces définissent la descendance
 * Desc_τ(k) ; Retirer(k) restaure les valeurs antérieures et supprime Desc_τ(k) hors des axiomes de k.
 */
final class Propagation {

    /** Bilan d'une propagation. */
    record Result(List<K2md.Outcome> outcomes, int created, int modified, List<String> unrecorded, EObject trace) {
    }

    private static final String NULL = "∅";

    private Propagation() {
    }

    static Result confirm(Repository repo, KnowledgeObject k, Theta theta, String ns) {
        Resource resource = repo.resource();
        Snapshot before = Snapshot.take(resource);
        TransfoContext ctx = new TransfoContext(repo.objects(), ns, "reinjection-" + k.id(), repo.timestamp(), Map.of(),
                new ArrayList<>(resource.getContents()));
        Map<String, List<String>> identities = identities(resource);
        List<K2md.Outcome> outcomes = new ArrayList<>();
        for (EObject axiom : k.axiomObjects()) {
            String type = axiom.eClass().getName();
            if (type.equals("HasKey") && !theta.inRho(iri(CwmObjects.get(axiom, "keyClass")))) {
                continue; // K4 seulement pour ρ (tableau 5.5) : l'axiome reste dans l'ontologie active
            }
            boolean allowNotNull = type.equals("SubClassOf") && theta.inRho(iri(CwmObjects.get(axiom, "subClass")));
            K2md rules = new K2md(ctx, allowNotNull, identities);
            rules.run(List.of(axiom));
            outcomes.addAll(rules.outcomes());
        }
        resource.getContents().addAll(ctx.correspondences());
        resource.getContents().addAll(ctx.traces());

        Snapshot.Diff diff = before.diff(resource);
        List<EObject> outputs = new ArrayList<>(diff.created());
        List<String> unrecorded = new ArrayList<>(diff.unrecorded());
        for (Map.Entry<EObject, Map<EAttribute, Object>> e : diff.modified().entrySet()) {
            EObject owner = e.getKey();
            if (owner.eClass().getEStructuralFeature("taggedValue") == null) {
                unrecorded.add("valeur modifiée sans valeur étiquetée possible : " + owner.eClass().getName());
                continue;
            }
            for (Map.Entry<EAttribute, Object> a : e.getValue().entrySet()) {
                if (a.getKey().isMany()) {
                    unrecorded.add("attribut multivalué modifié : " + owner.eClass().getName() + "." + a.getKey().getName());
                    continue;
                }
                outputs.add(repo.tag(owner, Repository.PREVIOUS + a.getKey().getName(), serialize(a.getKey(), a.getValue())));
            }
        }
        List<EObject> inputs = new ArrayList<>();
        inputs.add(k.unit());
        inputs.addAll(k.axiomObjects());
        EObject trace = repo.trace("revision", inputs, outputs, ctx.correspondences());
        return new Result(outcomes, diff.created().size(), diff.modified().values().stream().mapToInt(Map::size).sum(),
                unrecorded, trace);
    }

    /**
     * Desc_τ(k) : plus petit ensemble qui contient k et ses axiomes et qui est clos par « si une trace a un élément de
     * l'ensemble parmi ses entrées, ses sorties et ses correspondances produites y sont ».
     */
    static Set<EObject> descendance(Repository repo, KnowledgeObject k) {
        Set<EObject> desc = Collections.newSetFromMap(new IdentityHashMap<>());
        desc.add(k.unit());
        desc.addAll(k.axiomObjects());
        List<EObject> traces = repo.roots("TransformationTrace");
        boolean changed = true;
        while (changed) {
            changed = false;
            for (EObject t : traces) {
                if (list(t, "inputs").stream().anyMatch(desc::contains)) {
                    for (EObject o : list(t, "outputs")) {
                        changed |= desc.add(o);
                    }
                    for (EObject o : list(t, "produced")) {
                        changed |= desc.add(o);
                    }
                }
            }
        }
        return desc;
    }

    /** Retirer(k, ·) côté référentiel : valeurs antérieures restaurées, Desc_τ(k) hors axiomes de k supprimée. */
    static int retire(Repository repo, KnowledgeObject k) {
        Set<EObject> desc = descendance(repo, k);
        desc.remove(k.unit());
        k.axiomObjects().forEach(desc::remove);
        for (EObject o : desc) {
            if (o.eClass().getName().equals("TaggedValue")) {
                String tag = (String) CwmObjects.get(o, "tag");
                if (tag != null && tag.startsWith(Repository.PREVIOUS) && o.eContainer() != null) {
                    restore(o.eContainer(), tag.substring(Repository.PREVIOUS.length()), (String) CwmObjects.get(o, "value"));
                }
            }
        }
        int removed = 0;
        for (EObject o : desc) {
            if (o.eResource() != null || o.eContainer() != null) {
                EcoreUtil.delete(o, true);
                removed++;
            }
        }
        return removed;
    }

    // ------------------------------------------------------------------ aides

    /** Fonction d'identité par défaut de K3 corrigée (D-37, D-38) : colonnes de la clé primaire de chaque table. */
    static Map<String, List<String>> identities(Resource resource) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        resource.getAllContents().forEachRemaining(o -> {
            if (o.eClass().getName().equals("Table")) {
                for (EObject owned : list(o, "ownedElement")) {
                    if (owned.eClass().getName().equals("PrimaryKey")) {
                        out.put((String) CwmObjects.get(o, "name"),
                                list(owned, "feature").stream().map(c -> (String) CwmObjects.get(c, "name")).toList());
                    }
                }
            }
        });
        return out;
    }

    private static String iri(Object entity) {
        return entity instanceof EObject e && e.eClass().getEStructuralFeature("uri") != null
                ? (String) CwmObjects.get(e, "uri") : null;
    }

    @SuppressWarnings("unchecked")
    static List<EObject> list(EObject o, String feature) {
        Object v = CwmObjects.get(o, feature);
        return v instanceof List<?> l ? (List<EObject>) l : v == null ? List.of() : List.of((EObject) v);
    }

    private static String serialize(EAttribute a, Object value) {
        if (value == null) {
            return NULL;
        }
        if (a.getEType() instanceof EEnum) {
            return value instanceof EEnumLiteral l ? l.getLiteral() : value.toString();
        }
        return EcoreUtil.convertToString((EDataType) a.getEType(), value);
    }

    private static void restore(EObject owner, String featureName, String value) {
        EAttribute a = (EAttribute) owner.eClass().getEStructuralFeature(featureName);
        if (NULL.equals(value)) {
            owner.eUnset(a);
        } else if (a.getEType() instanceof EEnum e) {
            owner.eSet(a, e.getEEnumLiteralByLiteral(value).getInstance());
        } else {
            owner.eSet(a, EcoreUtil.createFromString((EDataType) a.getEType(), value));
        }
    }

    /** Instantané des objets du référentiel et des valeurs de leurs attributs et références non contenantes. */
    static final class Snapshot {
        private final Set<EObject> objects = Collections.newSetFromMap(new IdentityHashMap<>());
        private final Map<EObject, Map<EAttribute, Object>> attributes = new IdentityHashMap<>();
        private final Map<EObject, Map<EReference, List<EObject>>> references = new IdentityHashMap<>();

        record Diff(List<EObject> created, Map<EObject, Map<EAttribute, Object>> modified, List<String> unrecorded) {
        }

        static Snapshot take(Resource resource) {
            Snapshot s = new Snapshot();
            resource.getAllContents().forEachRemaining(o -> {
                s.objects.add(o);
                Map<EAttribute, Object> attrs = new LinkedHashMap<>();
                for (EAttribute a : o.eClass().getEAllAttributes()) {
                    Object v = o.eGet(a);
                    attrs.put(a, a.isMany() ? new ArrayList<>((List<?>) v) : v);
                }
                s.attributes.put(o, attrs);
                Map<EReference, List<EObject>> refs = new LinkedHashMap<>();
                for (EReference r : o.eClass().getEAllReferences()) {
                    if (!r.isContainment() && !r.isContainer() && !r.isDerived() && !r.isTransient()) {
                        refs.put(r, values(o, r));
                    }
                }
                s.references.put(o, refs);
            });
            return s;
        }

        Diff diff(Resource resource) {
            List<EObject> created = new ArrayList<>();
            Map<EObject, Map<EAttribute, Object>> modified = new LinkedHashMap<>();
            List<String> unrecorded = new ArrayList<>();
            resource.getAllContents().forEachRemaining(o -> {
                if (!objects.contains(o)) {
                    // Objet créé : seul le plus haut objet créé de chaque branche est inscrit (le supprimer supprime le reste).
                    if (o.eContainer() == null || objects.contains(o.eContainer())) {
                        created.add(o);
                    }
                    return;
                }
                Map<EAttribute, Object> was = attributes.get(o);
                for (Map.Entry<EAttribute, Object> e : was.entrySet()) {
                    Object now = e.getKey().isMany() ? new ArrayList<>((List<?>) o.eGet(e.getKey())) : o.eGet(e.getKey());
                    if (!java.util.Objects.equals(now, e.getValue())) {
                        modified.computeIfAbsent(o, x -> new LinkedHashMap<>()).put(e.getKey(), e.getValue());
                    }
                }
                for (Map.Entry<EReference, List<EObject>> e : references.get(o).entrySet()) {
                    List<EObject> now = values(o, e.getKey());
                    // Une référence ajoutée vers un objet créé disparaît avec lui ; toute autre modification n'est pas tracée.
                    List<EObject> addedOld = now.stream().filter(x -> objects.contains(x) && !e.getValue().contains(x)).toList();
                    List<EObject> removed = e.getValue().stream().filter(x -> !now.contains(x)).toList();
                    if (!addedOld.isEmpty() || !removed.isEmpty()) {
                        unrecorded.add("référence modifiée : " + o.eClass().getName() + "." + e.getKey().getName());
                    }
                }
            });
            return new Diff(created, modified, unrecorded);
        }

        @SuppressWarnings("unchecked")
        private static List<EObject> values(EObject o, EReference r) {
            Object v = o.eGet(r, false);
            if (r.isMany()) {
                return new ArrayList<>((List<EObject>) v);
            }
            return v == null ? List.of() : List.of((EObject) v);
        }
    }
}
