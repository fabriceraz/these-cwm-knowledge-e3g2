package mg.univfianar.these.cwmk.governance;

import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Outcome;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Rewrite;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.ocl.OCLInput;
import org.eclipse.ocl.ParserException;
import org.eclipse.ocl.Query;
import org.eclipse.ocl.ecore.Constraint;
import org.eclipse.ocl.ecore.EcoreEnvironmentFactory;
import org.eclipse.ocl.ecore.OCL;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Invariants des codes 6.1 et 6.2 (spec/gouvernance.ocl, sections 6.3.3 et 6.3.6), analysés et évalués par Eclipse OCL
 * (implémentation Ecore, D-3), en trois versions comme en E1.3 et E2.1 : texte de la thèse, texte après adaptation des
 * noms ({@link #NAME_ADAPTATIONS}), texte après corrections minimales ({@link #CORRECTIONS}).
 */
public final class GovernanceInvariants {

    /** Code du chapitre de chaque invariant (code 6.1 : politiques, configuration, connexion causale ; 6.2 : décision). */
    public static final Map<String, String> CODES = Map.of(
            "bornes", "6.1", "parametres", "6.1", "uneParCycle", "6.1", "politiqueParDefaut", "6.1",
            "connexionCausale", "6.1", "coherenceDecision", "6.2", "origine", "6.2");

    /** Clé d'une réécriture : « 6.1 » pour un code entier, « 6.1/connexionCausale » pour un seul invariant. */
    public static final List<Rewrite> NAME_ADAPTATIONS = List.of();

    public static final List<Rewrite> CORRECTIONS = List.of(
            // D3-11 : family réalisée en [0..*] (un énuméré EMF mono-valué n'est jamais vide) ; borne 1 de la figure 6.3.
            new Rewrite("6.1/bornes", "D3-11", "and self.stabilityThreshold >= 1 and self.window >= 1",
                    "and self.stabilityThreshold >= 1 and self.window >= 1\n  and self.family->size() <= 1"),
            // D3-12 : les poids sont de type Core::Float (simple précision) ; une tolérance de 1e-9 rejette des poids
            // dont la somme décimale vaut 1 (0,1 ; 0,2 ; 0,3 ; 0,4).
            new Rewrite("6.1/parametres", "D3-12", "< 1.0e-9", "< 1.0e-6"),
            // D3-25, D4-16 : un entrepôt sans contrôleur (comparateur) n'a aucune GovernanceDecision ; l'invariant ne vaut
            // que pour les entrepôts gouvernés.
            new Rewrite("6.2/origine", "D4-16", "in self.cycle > premier implies",
                    "in Reinjection::GovernanceDecision.allInstances()->notEmpty() and self.cycle > premier implies"));

    public record Invariant(String id, String code, String context, String name,
                            Map<Variant, String> texts, Map<Variant, List<String>> rewrites,
                            Map<Variant, String> parseErrors, Map<Variant, Constraint> constraints) {

        public boolean parsedAsWritten() {
            return parseErrors.get(Variant.WRITTEN) == null;
        }
    }

    private static final Pattern TOKEN = Pattern.compile("context\\s+([\\w:]+)|inv\\s+(\\w+)\\s*:");

    private final OCL ocl;
    private final List<Invariant> invariants;

    public GovernanceInvariants(String specification, EPackage cwm, List<EPackage> addedPackages) {
        Objects.requireNonNull(specification, "specification must not be null");
        EPackage.Registry registry = new EPackageRegistryImpl();
        cwm.getESubpackages().forEach(p -> registerAllLevels(registry, p));
        addedPackages.forEach(p -> registry.put(p.getNsURI(), p));
        this.ocl = OCL.newInstance(new EcoreEnvironmentFactory(registry));
        this.invariants = List.copyOf(parseAll(specification.replace("\r\n", "\n")));
    }

    private static void registerAllLevels(EPackage.Registry registry, EPackage p) {
        registry.put(p.getNsURI(), p);
        p.getESubpackages().forEach(s -> registerAllLevels(registry, s));
    }

    public List<Invariant> invariants() {
        return invariants;
    }

    public Invariant byId(String id) {
        return invariants.stream().filter(i -> i.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No invariant " + id));
    }

    /** Découpe le texte en invariants : chaque {@code inv} relève du dernier {@code context} qui le précède. */
    private List<Invariant> parseAll(String specification) {
        String body = specification.lines().filter(l -> !l.strip().startsWith("--"))
                .reduce((a, b) -> a + "\n" + b).orElse("");
        List<String[]> found = new ArrayList<>();
        List<int[]> spans = new ArrayList<>();
        String context = null;
        Matcher m = TOKEN.matcher(body);
        while (m.find()) {
            if (m.group(1) != null) {
                context = m.group(1);
                if (!spans.isEmpty() && spans.get(spans.size() - 1)[1] < 0) {
                    spans.get(spans.size() - 1)[1] = m.start();
                }
            } else {
                if (!spans.isEmpty() && spans.get(spans.size() - 1)[1] < 0) {
                    spans.get(spans.size() - 1)[1] = m.start();
                }
                found.add(new String[] {context, m.group(2)});
                spans.add(new int[] {m.end(), -1});
            }
        }
        if (!spans.isEmpty() && spans.get(spans.size() - 1)[1] < 0) {
            spans.get(spans.size() - 1)[1] = body.length();
        }
        List<Invariant> out = new ArrayList<>();
        for (int i = 0; i < found.size(); i++) {
            String ctx = found.get(i)[0];
            String name = found.get(i)[1];
            String expression = body.substring(spans.get(i)[0], spans.get(i)[1]).strip();
            String code = CODES.get(name);
            if (code == null) {
                throw new IllegalStateException("Invariant " + name + " has no chapter code");
            }
            out.add(build(code, ctx, name, "context " + ctx + " inv " + name + ":\n  " + expression));
        }
        return out;
    }

    /** Vrai si la version {@code v} de l'invariant a pu être analysée. */
    public static boolean usable(Invariant inv, Variant v) {
        return inv.constraints().get(v) != null;
    }

    private Invariant build(String code, String context, String name, String written) {
        String key = code + "/" + name;
        Map<Variant, String> texts = new LinkedHashMap<>();
        Map<Variant, List<String>> rewrites = new LinkedHashMap<>();
        texts.put(Variant.WRITTEN, written);
        rewrites.put(Variant.WRITTEN, List.of());
        List<String> adapted = new ArrayList<>();
        texts.put(Variant.ADAPTED, apply(written, code, key, NAME_ADAPTATIONS, adapted));
        rewrites.put(Variant.ADAPTED, adapted);
        List<String> fixes = new ArrayList<>();
        texts.put(Variant.CORRECTED, apply(texts.get(Variant.ADAPTED), code, key, CORRECTIONS, fixes));
        rewrites.put(Variant.CORRECTED, fixes);
        Map<Variant, String> errors = new LinkedHashMap<>();
        Map<Variant, Constraint> constraints = new LinkedHashMap<>();
        for (Variant v : Variant.values()) {
            try {
                constraints.put(v, parse(texts.get(v)));
                errors.put(v, null);
            } catch (ParserException | RuntimeException e) {
                constraints.put(v, null);
                errors.put(v, e.getClass().getSimpleName() + ": "
                        + Objects.toString(e.getMessage(), "").replace("\r", "").replace("\n", " "));
            }
        }
        return new Invariant("code-" + key, code, context, name, texts, rewrites, errors, constraints);
    }

    private static String apply(String text, String code, String key, List<Rewrite> rewrites, List<String> applied) {
        String out = text;
        for (Rewrite r : rewrites) {
            boolean targeted = r.code().equals(code) || r.code().equals(key);
            if ((r.code().equals("*") || targeted) && out.contains(r.from())) {
                out = out.replace(r.from(), r.to());
                applied.add(r.deviation() + ": « " + r.from().strip() + " » -> « " + r.to().strip() + " »");
            } else if (targeted) {
                throw new IllegalStateException("Correction " + r.deviation() + " does not apply to " + key);
            }
        }
        return out;
    }

    private Constraint parse(String text) throws ParserException {
        List<Constraint> parsed = ocl.parse(new OCLInput(text));
        if (parsed.size() != 1) {
            throw new IllegalStateException("expected one constraint, got " + parsed.size());
        }
        return parsed.get(0);
    }

    public static EClass contextClass(Invariant inv, Variant v) {
        Constraint c = inv.constraints().get(v);
        return c == null ? null : (EClass) c.getSpecification().getContextVariable().getType();
    }

    /** Évalue une version de l'invariant sur {@code self} ; {@code allInstances()} parcourt le ResourceSet de self. */
    public Outcome evaluate(Invariant inv, Variant v, EObject self) {
        Constraint constraint = inv.constraints().get(v);
        if (constraint == null) {
            throw new IllegalStateException(inv.id() + " (" + v + ") is not usable: " + inv.parseErrors().get(v));
        }
        return evaluate(constraint, self, extents(self));
    }

    private Outcome evaluate(Constraint constraint, EObject self, Map<EClass, Set<EObject>> extents) {
        ocl.setExtentMap(extents);
        Query<EClassifier, EClass, EObject> query = ocl.createQuery(constraint);
        Object value = query.evaluate(self);
        if (value instanceof Boolean b) {
            return b ? Outcome.ACCEPT : Outcome.REJECT;
        }
        return Outcome.INVALID;
    }

    /** Par invariant (version v) : {évalués, acceptés, rejetés, invalides} sur les objets de son contexte. */
    public Map<String, int[]> evaluateAll(Iterable<EObject> objects, Variant v) {
        Map<String, int[]> counts = new LinkedHashMap<>();
        // Les extensions (allInstances) ne changent pas pendant l'appel : calculées une fois par ResourceSet.
        Map<Object, Map<EClass, Set<EObject>>> extents = new HashMap<>();
        for (Invariant inv : invariants) {
            int[] c = new int[4];
            EClass ctx = contextClass(inv, v);
            if (ctx != null) {
                for (EObject o : objects) {
                    if (ctx.isSuperTypeOf(o.eClass())) {
                        c[0]++;
                        Constraint constraint = inv.constraints().get(v);
                        if (constraint == null) {
                            throw new IllegalStateException(inv.id() + " (" + v + ") is not usable: " + inv.parseErrors().get(v));
                        }
                        Map<EClass, Set<EObject>> ext = extents.computeIfAbsent(resourceSetOf(o), k -> extents(o));
                        c[1 + evaluate(constraint, o, ext).ordinal()]++;
                    }
                }
            }
            counts.put(inv.id(), c);
        }
        return counts;
    }

    private static Object resourceSetOf(EObject self) {
        if (self.eResource() == null || self.eResource().getResourceSet() == null) {
            throw new IllegalArgumentException("OCL evaluation needs objects placed in a ResourceSet");
        }
        return self.eResource().getResourceSet();
    }

    private static Map<EClass, Set<EObject>> extents(EObject self) {
        if (self.eResource() == null || self.eResource().getResourceSet() == null) {
            throw new IllegalArgumentException("OCL evaluation needs objects placed in a ResourceSet");
        }
        Map<EClass, Set<EObject>> extents = new HashMap<>() {
            @Override
            public Set<EObject> get(Object key) {
                Set<EObject> s = super.get(key);
                return s != null ? s : Collections.emptySet();
            }
        };
        for (Iterator<Notifier> it = self.eResource().getResourceSet().getAllContents(); it.hasNext(); ) {
            if (it.next() instanceof EObject e) {
                extents.computeIfAbsent(e.eClass(), k -> new LinkedHashSet<>()).add(e);
                for (EClass s : e.eClass().getEAllSuperTypes()) {
                    extents.computeIfAbsent(s, k -> new LinkedHashSet<>()).add(e);
                }
            }
        }
        return extents;
    }
}
