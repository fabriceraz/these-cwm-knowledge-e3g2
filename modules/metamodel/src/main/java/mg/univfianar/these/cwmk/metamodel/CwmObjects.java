package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.Objects;

/**
 * Création d'instances dynamiques (niveau M1) du CWM et de la couche Knowledge.
 *
 * Les métaclasses sont désignées par leur nom qualifié relatif à la racine du CWM
 * ({@code Relational::Table}) ou au paquetage racine de la couche ({@code Mapping::Correspondence}).
 * {@link #create} renseigne les attributs obligatoires hérités de {@code ModelElement}
 * ({@code name}, {@code visibility = vk_public}) et met à {@code false} les booléens
 * obligatoires restés sans valeur ({@code isAbstract}, {@code isTemporary}…).
 */
public final class CwmObjects {

    private final EPackage cwm;
    private final Iterable<EPackage> extra;

    public CwmObjects(EPackage cwm, Iterable<EPackage> extraRoots) {
        this.cwm = Objects.requireNonNull(cwm, "cwm must not be null");
        this.extra = extraRoots;
    }

    public CwmObjects(EPackage cwm) {
        this(cwm, java.util.List.of());
    }

    public EClass eClass(String qualified) {
        String[] parts = qualified.split("::");
        for (EPackage root : extra) {
            if (root.getName().equals(parts[0])) {
                EClass c = find(root, parts, 1);
                if (c != null) {
                    return c;
                }
            }
        }
        EClass c = find(cwm, parts, parts[0].equals(cwm.getName()) ? 1 : 0);
        if (c == null) {
            throw new IllegalArgumentException("Unknown metaclass " + qualified);
        }
        return c;
    }

    private static EClass find(EPackage root, String[] parts, int start) {
        EPackage p = root;
        for (int i = start; i < parts.length - 1; i++) {
            String segment = parts[i];
            p = p.getESubpackages().stream().filter(s -> s.getName().equals(segment)).findFirst().orElse(null);
            if (p == null) {
                return null;
            }
        }
        return p.getEClassifier(parts[parts.length - 1]) instanceof EClass c ? c : null;
    }

    /** Nouvelle instance nommée de la métaclasse, attributs obligatoires renseignés. */
    public EObject create(String qualified, String name) {
        EClass c = eClass(qualified);
        EObject o = EcoreUtil.create(c);
        if (name != null) {
            set(o, "name", name);
        }
        EStructuralFeature visibility = c.getEStructuralFeature("visibility");
        if (visibility != null) {
            o.eSet(visibility, literal(visibility, "vk_public"));
        }
        for (EStructuralFeature f : c.getEAllStructuralFeatures()) {
            if (f.isRequired() && !f.isMany() && f.getEType().getInstanceClass() == Boolean.class && o.eGet(f) == null) {
                o.eSet(f, Boolean.FALSE);
            }
        }
        return o;
    }

    public static EObject set(EObject o, String feature, Object value) {
        o.eSet(feature(o, feature), value);
        return o;
    }

    /** Valeur d'un littéral d'énumération pour l'attribut nommé de {@code o}. */
    public static EObject setEnum(EObject o, String feature, String literal) {
        EStructuralFeature f = feature(o, feature);
        o.eSet(f, literal(f, literal));
        return o;
    }

    @SuppressWarnings("unchecked")
    public static void add(EObject o, String feature, Object value) {
        ((EList<Object>) o.eGet(feature(o, feature))).add(value);
    }

    public static Object get(EObject o, String feature) {
        return o.eGet(feature(o, feature));
    }

    private static EStructuralFeature feature(EObject o, String name) {
        EStructuralFeature f = o.eClass().getEStructuralFeature(name);
        if (f == null) {
            throw new IllegalArgumentException(o.eClass().getName() + " has no feature " + name);
        }
        return f;
    }

    private static Object literal(EStructuralFeature f, String literal) {
        EEnum e = (EEnum) f.getEType();
        if (e.getEEnumLiteral(literal) == null) {
            throw new IllegalArgumentException(e.getName() + " has no literal " + literal);
        }
        return e.getEEnumLiteral(literal).getInstance();
    }
}
