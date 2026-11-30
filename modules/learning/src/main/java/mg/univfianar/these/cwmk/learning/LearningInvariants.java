package mg.univfianar.these.cwmk.learning;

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
 * Invariants des paquetages Learning et Reinjection (spec/learning-reinjection.ocl, codes 5.1 à 5.4,
 * section 5.4.5), analysés et évalués par Eclipse OCL (implémentation Ecore, D-3), en trois versions
 * comme en E1.3 : texte de la spécification, texte après adaptation des noms ({@link #NAME_ADAPTATIONS}),
 * texte après corrections minimales ({@link #CORRECTIONS}). Un code peut porter plusieurs invariants
 * (codes 5.3 et 5.4) : chacun est analysé séparément.
 */
public final class LearningInvariants {

    /** Clé d'une réécriture : « 5.3 » pour un code entier, « 5.3/rejetJustifie » pour un seul invariant. */
    public static final List<Rewrite> NAME_ADAPTATIONS = List.of(
            // D2-1 : paquetage Data Mining éclaté dans la conversion Ecore ; nom du sous-paquetage seul (cf. D-20).
            new Rewrite("*", "D2-1", "DataMining::MiningModel", "MiningModel::MiningModel"),
            // D2-9 : KnowledgeStatus appartient à AcquiredExplicit ; depuis un contexte du paquetage Reinjection,
            // OCL ne résout le littéral que qualifié par son paquetage.
            new Rewrite("*", "D2-9", "= KnowledgeStatus::", "= AcquiredExplicit::KnowledgeStatus::"));

    public static final List<Rewrite> CORRECTIONS = List.of(
            // D2-16 : une correspondance acquise (famille « correspondance », s5) n'a ni axiome ni descripteur ; sa
            // proposition est portée par la valeur étiquetée reinjection:correspondence.
            new Rewrite("5.2", "D2-16", "Learning::StatisticalDescriptor.allInstances()->exists(d | d.unit = self)",
                    "(Learning::StatisticalDescriptor.allInstances()->exists(d | d.unit = self) or\n"
                            + "     self.taggedValue->exists(t | t.tag = 'reinjection:correspondence'))"),
            // D2-7 : la définition 5.4 exige une justification pour tout échec de (V1e), (V1) ou (V2) ; le conflit
            // avec une connaissance acquise ((V1) faux, quarantaine) en est un.
            new Rewrite("5.3/rejetJustifie", "D2-7", "self.reason = DecisionReason::dataConflict)",
                    "self.reason = DecisionReason::dataConflict or\n     self.reason = DecisionReason::acquiredConflict)"));

    /**
     * Invariants absents de la spécification, ajoutés par un écart : ils n'ont qu'une version corrigée (les versions
     * écrite et adaptée sont marquées absentes).
     */
    public record Addition(String code, String deviation, String context, String name, String expression) {
    }

    public static final List<Addition> ADDITIONS = List.of(
            // D2-11 (décision de l'auteur du 27/10/2026) : une seule décision par objet et par cycle, la dernière.
            new Addition("5.3", "D2-11", "Reinjection::ReinjectionDecision", "decisionUnique",
                    "Reinjection::ReinjectionDecision.allInstances()\n"
                            + "    ->select(d | d.knowledge = self.knowledge and d.cycle = self.cycle)->size() = 1"));

    public record Invariant(String id, String code, String context, String name,
                            Map<Variant, String> texts, Map<Variant, List<String>> rewrites,
                            Map<Variant, String> parseErrors, Map<Variant, Constraint> constraints) {

        public boolean parsedAsWritten() {
            return parseErrors.get(Variant.WRITTEN) == null;
        }
    }

    private static final Pattern CODE = Pattern.compile("--\\s*Code\\s+(5\\.\\d+)[^\\n]*\\n(.*?)(?=\\n--\\s*Code|\\n--\\s*Remarque|\\z)",
            Pattern.DOTALL);
    private static final Pattern CONTEXT = Pattern.compile("context\\s+([\\w:]+)");
    private static final Pattern INV = Pattern.compile("inv\\s+(\\w+)\\s*:");

    private final OCL ocl;
    private final List<Invariant> invariants;

    public LearningInvariants(String specification, EPackage cwm, List<EPackage> addedPackages) {
        Objects.requireNonNull(specification, "specification must not be null");
        EPackage.Registry registry = new EPackageRegistryImpl();
        cwm.getESubpackages().forEach(p -> registerAllLevels(registry, p));
        addedPackages.forEach(p -> registry.put(p.getNsURI(), p));
        this.ocl = OCL.newInstance(new EcoreEnvironmentFactory(registry));
        List<Invariant> all = new ArrayList<>(parseAll(specification.replace("\r\n", "\n")));
        ADDITIONS.forEach(a -> all.add(addition(a)));
        this.invariants = List.copyOf(all);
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

    private List<Invariant> parseAll(String specification) {
        List<Invariant> out = new ArrayList<>();
        Matcher block = CODE.matcher(specification);
        while (block.find()) {
            String code = block.group(1);
            String body = block.group(2).lines().filter(l -> !l.strip().startsWith("--"))
                    .reduce((a, b) -> a + "\n" + b).orElse("");
            Matcher ctx = CONTEXT.matcher(body);
            if (!ctx.find()) {
                throw new IllegalStateException("No context in code " + code);
            }
            String context = ctx.group(1);
            List<int[]> spans = new ArrayList<>();
            List<String> names = new ArrayList<>();
            Matcher inv = INV.matcher(body);
            while (inv.find()) {
                spans.add(new int[] {inv.start(), inv.end()});
                names.add(inv.group(1));
            }
            for (int i = 0; i < names.size(); i++) {
                int end = i + 1 < spans.size() ? spans.get(i + 1)[0] : body.length();
                String expression = body.substring(spans.get(i)[1], end).strip();
                String written = "context " + context + " inv " + names.get(i) + ":\n  " + expression;
                out.add(build(code, context, names.get(i), written));
            }
        }
        return out;
    }

    private Invariant addition(Addition a) {
        String text = "context " + a.context() + " inv " + a.name() + ":\n  " + a.expression();
        String absent = "absent de la spécification (ajout " + a.deviation() + ")";
        Map<Variant, String> texts = new LinkedHashMap<>();
        Map<Variant, List<String>> rewrites = new LinkedHashMap<>();
        Map<Variant, String> errors = new LinkedHashMap<>();
        Map<Variant, Constraint> constraints = new LinkedHashMap<>();
        for (Variant v : List.of(Variant.WRITTEN, Variant.ADAPTED)) {
            texts.put(v, "");
            rewrites.put(v, List.of());
            errors.put(v, absent);
            constraints.put(v, null);
        }
        texts.put(Variant.CORRECTED, text);
        rewrites.put(Variant.CORRECTED, List.of(a.deviation() + ": invariant ajouté"));
        try {
            constraints.put(Variant.CORRECTED, parse(text));
            errors.put(Variant.CORRECTED, null);
        } catch (ParserException | RuntimeException e) {
            constraints.put(Variant.CORRECTED, null);
            errors.put(Variant.CORRECTED, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        return new Invariant("code-" + a.code() + "/" + a.name(), a.code(), a.context(), a.name(), texts, rewrites,
                errors, constraints);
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
