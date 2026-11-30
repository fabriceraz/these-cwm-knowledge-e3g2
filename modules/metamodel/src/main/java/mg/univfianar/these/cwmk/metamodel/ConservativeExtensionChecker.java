package mg.univfianar.these.cwmk.metamodel;

import mg.univfianar.these.cwmk.metamodel.MetamodelSignature.Entry;
import mg.univfianar.these.cwmk.metamodel.MetamodelSignature.Kind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Instrument de vérification de H1a (conservativité de l'extension du CWM).
 *
 * Compare la signature du CWM d'origine (base) à celle du CWM étendu et classe
 * chaque différence :
 * <ul>
 *   <li>{@link Change#REMOVED} : élément d'origine supprimé — violation ;</li>
 *   <li>{@link Change#MODIFIED} : élément d'origine modifié (type, multiplicité,
 *       super-types, opposée...) — violation ;</li>
 *   <li>{@link Change#ADDED_TO_EXISTING_CLASSIFIER} : membre ajouté à une classe
 *       ou une énumération d'origine (ex. référence opposée ajoutée à
 *       {@code ModelElement}) — violation ;</li>
 *   <li>{@link Change#ADDED_TO_EXISTING_PACKAGE} : nouveau classifieur ou
 *       sous-paquetage placé dans un paquetage d'origine (ex. « Core v2 ») —
 *       enrichissement, sans modification des classes existantes ;</li>
 *   <li>{@link Change#ADDED_IN_NEW_ELEMENT} : nouveau paquetage de premier niveau
 *       (nouvelle couche) ou ajout dans un paquetage ou une classe nouvelle —
 *       ajout conservatif.</li>
 * </ul>
 */
public final class ConservativeExtensionChecker {

    public enum Change {
        REMOVED, MODIFIED, ADDED_TO_EXISTING_CLASSIFIER, ADDED_TO_EXISTING_PACKAGE, ADDED_IN_NEW_ELEMENT;

        public boolean isViolation() {
            return this == REMOVED || this == MODIFIED || this == ADDED_TO_EXISTING_CLASSIFIER;
        }
    }

    public enum Verdict {
        /** Aucune différence sur le métamodèle d'origine ; ajouts uniquement dans de nouveaux paquetages. */
        STRICTLY_CONSERVATIVE,
        /** Aucune classe d'origine modifiée, mais de nouveaux éléments placés dans des paquetages d'origine. */
        CONSERVATIVE_WITH_PACKAGE_ENRICHMENT,
        /** Au moins un élément d'origine supprimé ou modifié. */
        NON_CONSERVATIVE
    }

    public record Difference(Change change, Kind kind, String qualifiedName, String before, String after) {
    }

    public record Report(List<Difference> differences, Verdict verdict, int baseEntryCount, int extendedEntryCount) {

        public Map<Change, Long> countByChange() {
            Map<Change, Long> counts = new EnumMap<>(Change.class);
            for (Change change : Change.values()) {
                counts.put(change, differences.stream().filter(d -> d.change() == change).count());
            }
            return counts;
        }

        public List<Difference> violations() {
            return differences.stream().filter(d -> d.change().isViolation()).toList();
        }

        /** Part des entrées d'origine conservées à l'identique (1.0 = aucune altération). */
        public double preservationRate() {
            long altered = differences.stream()
                    .filter(d -> d.change() == Change.REMOVED || d.change() == Change.MODIFIED)
                    .count();
            return baseEntryCount == 0 ? 1.0 : 1.0 - (double) altered / baseEntryCount;
        }
    }

    public Report compare(MetamodelSignature base, MetamodelSignature extended) {
        Objects.requireNonNull(base, "base must not be null");
        Objects.requireNonNull(extended, "extended must not be null");
        Map<String, Entry> baseEntries = base.entries();
        Map<String, Entry> extEntries = extended.entries();
        List<Difference> differences = new ArrayList<>();

        for (Entry b : baseEntries.values()) {
            Entry e = extEntries.get(b.key());
            if (e == null) {
                differences.add(new Difference(Change.REMOVED, b.kind(), b.qualifiedName(), b.descriptor(), null));
            } else if (!e.descriptor().equals(b.descriptor())) {
                differences.add(new Difference(Change.MODIFIED, b.kind(), b.qualifiedName(), b.descriptor(), e.descriptor()));
            }
        }

        for (Entry e : extEntries.values()) {
            if (baseEntries.containsKey(e.key())) {
                continue;
            }
            differences.add(new Difference(classifyAddition(e, baseEntries), e.kind(), e.qualifiedName(), null, e.descriptor()));
        }

        return new Report(Collections.unmodifiableList(differences), verdict(differences),
                baseEntries.size(), extEntries.size());
    }

    private static Change classifyAddition(Entry added, Map<String, Entry> baseEntries) {
        String owner = added.ownerQualifiedName();
        if (owner.isEmpty()) {
            return Change.ADDED_IN_NEW_ELEMENT;
        }
        // Un nouveau paquetage directement sous la racine (ex. la couche Knowledge à côté de
        // Core, Relational, Olap...) est une nouvelle couche, pas un enrichissement d'un paquetage existant.
        if (added.kind() == Kind.PACKAGE && !owner.contains("::")) {
            return Change.ADDED_IN_NEW_ELEMENT;
        }
        if (baseEntries.containsKey(Kind.CLASS + " " + owner) || baseEntries.containsKey(Kind.ENUM + " " + owner)) {
            return Change.ADDED_TO_EXISTING_CLASSIFIER;
        }
        if (baseEntries.containsKey(Kind.PACKAGE + " " + owner)) {
            return Change.ADDED_TO_EXISTING_PACKAGE;
        }
        return Change.ADDED_IN_NEW_ELEMENT;
    }

    private static Verdict verdict(List<Difference> differences) {
        if (differences.stream().anyMatch(d -> d.change().isViolation())) {
            return Verdict.NON_CONSERVATIVE;
        }
        if (differences.stream().anyMatch(d -> d.change() == Change.ADDED_TO_EXISTING_PACKAGE)) {
            return Verdict.CONSERVATIVE_WITH_PACKAGE_ENRICHMENT;
        }
        return Verdict.STRICTLY_CONSERVATIVE;
    }
}
