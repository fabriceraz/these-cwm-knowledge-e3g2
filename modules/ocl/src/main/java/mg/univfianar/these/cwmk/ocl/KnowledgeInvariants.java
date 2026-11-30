package mg.univfianar.these.cwmk.ocl;

import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.impl.EPackageRegistryImpl;
import org.eclipse.emf.ecore.resource.ResourceSet;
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
 * Invariants OCL de la couche Knowledge (spec/knowledge-layer.ocl, codes 4.1 à 4.7),
 * analysés et évalués par Eclipse OCL (implémentation Ecore, écart D-3).
 *
 * Chaque invariant existe en trois versions :
 * <ol>
 *   <li>{@link Variant#WRITTEN} : le texte de la spécification ;</li>
 *   <li>{@link Variant#ADAPTED} : le même texte après les seules réécritures de noms consignées
 *       ({@link #NAME_ADAPTATIONS}) ;</li>
 *   <li>{@link Variant#CORRECTED} : la version adaptée, plus les corrections minimales que
 *       l'expérience E1.3 a rendues nécessaires ({@link #CORRECTIONS}).</li>
 * </ol>
 * Les noms qualifiés sont résolus dans un registre où chaque paquetage du CWM, à tous les
 * niveaux, est enregistré sous son propre nom ({@code Relational}, {@code Olap},
 * {@code Enumerations}…), à côté des paquetages de la couche.
 */
public final class KnowledgeInvariants {

    public enum Variant { WRITTEN, ADAPTED, CORRECTED }

    public enum Outcome { ACCEPT, REJECT, INVALID }

    /** Réécriture de texte appliquée à la spécification, avec l'écart qui la justifie. */
    public record Rewrite(String code, String deviation, String from, String to) {
    }

    public static final List<Rewrite> NAME_ADAPTATIONS = List.of(
            new Rewrite("*", "D-4", "OLAP::", "Olap::"),
            // Nom réel : Relational::Enumerations::NullableType (D-5) ; Eclipse OCL 3.3 ne résout pas ce
            // chemin à trois niveaux hors du paquetage Relational, d'où le nom du sous-paquetage seul (D-20).
            new Rewrite("*", "D-5, D-20", "Relational::NullableType::", "Enumerations::NullableType::"));

    /** Corrections minimales, par code (voir DEVIATIONS.md). */
    public static final List<Rewrite> CORRECTIONS = List.of(
            // D-21 : rôle non transitif si l'attribut est vide ; la simplicité ne concerne que les propriétés d'objet.
            new Rewrite("4.1", "D-21",
                    "not self.onProperty.oclAsType(Ontology::ObjectProperty).transitive\n  and ",
                    "self.onProperty.oclIsKindOf(Ontology::ObjectProperty) implies\n  "
                            + "(self.onProperty.oclAsType(Ontology::ObjectProperty).transitive <> true\n  and "),
            new Rewrite("4.1", "D-21",
                    "->forAll(pc | pc.superProperty <> self.onProperty)",
                    "->forAll(pc | pc.superProperty <> self.onProperty))"),
            // D-22 : « réalise » vise un symbole (définition 4.4), non une expression de classe anonyme.
            new Rewrite("4.4", "D-22", "self.target.oclIsKindOf(Ontology::Class)",
                    "self.target.oclIsKindOf(Ontology::AtomicClass)"),
            // D-23 : sources de « décrit » produites par R2 (colonne) et O2 (niveau), tableaux 4.6 et 4.8.
            new Rewrite("4.5", "D-23", "( self.source.oclIsKindOf(Olap::Hierarchy) or",
                    "( self.source.oclIsKindOf(Olap::Hierarchy) or\n    self.source.oclIsKindOf(Olap::Level) or\n"
                            + "    self.source.oclIsKindOf(Relational::Column) or"),
            // D-32 : axiome C_S ⊑ C_L0 produit par O5 depuis une sélection de membres.
            new Rewrite("4.5", "D-32", "self.source.oclIsKindOf(Olap::Level) or",
                    "self.source.oclIsKindOf(Olap::Level) or\n    self.source.oclIsKindOf(Olap::MemberSelection) or"),
            // D-24 (décision du 22/10/2026) : « décrit » d'un concept métier vers un concept atomique (règle N1).
            new Rewrite("4.5", "D-24", "inv bienType:\n  self.target.oclIsKindOf(DL::TBoxAxiom) and",
                    "inv bienType:\n  ( self.source.oclIsKindOf(BusinessNomenclature::Concept) and\n"
                            + "    self.target.oclIsKindOf(Ontology::AtomicClass) )\n  or\n"
                            + "  self.target.oclIsKindOf(DL::TBoxAxiom) and"),
            // D-23 : source de « contraint » produite par O3 (association de niveaux), tableau 4.6.
            new Rewrite("4.6", "D-23", "self.source.oclIsKindOf(KeysIndexes::KeyRelationship) or",
                    "self.source.oclIsKindOf(KeysIndexes::KeyRelationship) or\n"
                            + "    self.source.oclIsKindOf(Olap::HierarchyLevelAssociation) or"));

    /** Un invariant : textes des trois versions, réécritures appliquées, erreurs d'analyse, contraintes analysées. */
    public record Invariant(String id, String code, String context, String name,
                            Map<Variant, String> texts, Map<Variant, List<String>> rewrites,
                            Map<Variant, String> parseErrors, Map<Variant, Constraint> constraints) {

        public boolean parsedAsWritten() {
            return parseErrors.get(Variant.WRITTEN) == null;
        }

        public boolean usable(Variant v) {
            return constraints.get(v) != null;
        }

        public boolean corrected() {
            return !rewrites.get(Variant.CORRECTED).isEmpty();
        }
    }

    private static final Pattern BLOCK = Pattern.compile(
            "--\\s*Code\\s+(4\\.\\d+)[^\\n]*\\n(context\\s+([\\w:]+)\\s+inv\\s+(\\w+):.*?)(?=\\n\\s*\\n--|\\z)",
            Pattern.DOTALL);

    private final OCL ocl;
    private final List<Invariant> invariants;

    public KnowledgeInvariants(String specification, EPackage cwm, List<EPackage> knowledge) {
        Objects.requireNonNull(specification, "specification must not be null");
        EPackage.Registry registry = new EPackageRegistryImpl();
        cwm.getESubpackages().forEach(p -> registerAllLevels(registry, p));
        knowledge.forEach(p -> registry.put(p.getNsURI(), p));
        this.ocl = OCL.newInstance(new EcoreEnvironmentFactory(registry));
        this.invariants = parseAll(specification);
    }

    /** Le CWM a pour racine « CWM » : ses paquetages sont enregistrés à part pour que « Relational::Table » se résolve. */
    private static void registerAllLevels(EPackage.Registry registry, EPackage p) {
        registry.put(p.getNsURI(), p);
        p.getESubpackages().forEach(s -> registerAllLevels(registry, s));
    }

    public List<Invariant> invariants() {
        return invariants;
    }

    private List<Invariant> parseAll(String specification) {
        List<Invariant> out = new ArrayList<>();
        Matcher m = BLOCK.matcher(specification.replace("\r\n", "\n"));
        while (m.find()) {
            String code = m.group(1);
            Map<Variant, String> texts = new LinkedHashMap<>();
            Map<Variant, List<String>> rewrites = new LinkedHashMap<>();
            texts.put(Variant.WRITTEN, m.group(2).strip());
            rewrites.put(Variant.WRITTEN, List.of());
            List<String> names = new ArrayList<>();
            texts.put(Variant.ADAPTED, apply(texts.get(Variant.WRITTEN), code, NAME_ADAPTATIONS, names));
            rewrites.put(Variant.ADAPTED, names);
            List<String> fixes = new ArrayList<>();
            texts.put(Variant.CORRECTED, apply(texts.get(Variant.ADAPTED), code, CORRECTIONS, fixes));
            rewrites.put(Variant.CORRECTED, fixes);

            Map<Variant, String> errors = new LinkedHashMap<>();
            Map<Variant, Constraint> constraints = new LinkedHashMap<>();
            for (Variant v : Variant.values()) {
                try {
                    constraints.put(v, parse(texts.get(v)));
                    errors.put(v, null);
                } catch (ParserException | RuntimeException e) {
                    constraints.put(v, null);
                    errors.put(v, message(e));
                }
            }
            out.add(new Invariant("code-" + code + "/" + m.group(4), code, m.group(3), m.group(4),
                    texts, rewrites, errors, constraints));
        }
        return out;
    }

    private static String apply(String text, String code, List<Rewrite> rewrites, List<String> applied) {
        String out = text;
        for (Rewrite r : rewrites) {
            if ((r.code().equals("*") || r.code().equals(code)) && out.contains(r.from())) {
                out = out.replace(r.from(), r.to());
                applied.add(r.deviation() + ": « " + r.from().strip() + " » -> « " + r.to().strip() + " »");
            } else if (r.code().equals(code)) {
                throw new IllegalStateException("Correction " + r.deviation() + " does not apply to code " + code);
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

    private static String message(Exception e) {
        return e.getClass().getSimpleName() + ": " + Objects.toString(e.getMessage(), "").replace("\r", "").replace("\n", " ");
    }

    public Invariant byCode(String code) {
        return invariants.stream().filter(i -> i.code().equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No invariant for code " + code));
    }

    /** Métaclasse de contexte de l'invariant (null s'il n'a pas pu être analysé). */
    public static EClass contextClass(Invariant inv, Variant v) {
        Constraint c = inv.constraints().get(v);
        return c == null ? null : (EClass) c.getSpecification().getContextVariable().getType();
    }

    /**
     * Évalue une version de l'invariant sur {@code self}. {@code allInstances()} parcourt tous
     * les objets du ResourceSet de {@code self} ; une métaclasse sans instance a une extension vide.
     */
    public Outcome evaluate(Invariant inv, Variant v, EObject self) {
        Constraint constraint = inv.constraints().get(v);
        if (constraint == null) {
            throw new IllegalStateException(inv.id() + " (" + v + ") is not usable: " + inv.parseErrors().get(v));
        }
        ocl.setExtentMap(extents(self));
        Query<EClassifier, EClass, EObject> query = ocl.createQuery(constraint);
        Object value = query.evaluate(self);
        if (value instanceof Boolean b) {
            return b ? Outcome.ACCEPT : Outcome.REJECT;
        }
        return Outcome.INVALID;
    }

    /**
     * Évalue une version de chaque invariant sur les objets du ResourceSet dont le type est
     * son contexte : par invariant, {évalués, acceptés, rejetés, invalides}.
     */
    public Map<String, int[]> evaluateAll(ResourceSet resourceSet, Variant v) {
        Map<String, int[]> counts = new LinkedHashMap<>();
        List<EObject> all = new ArrayList<>();
        resourceSet.getAllContents().forEachRemaining(o -> {
            if (o instanceof EObject e) {
                all.add(e);
            }
        });
        for (Invariant inv : invariants) {
            int[] c = new int[4];
            EClass ctx = contextClass(inv, v);
            if (ctx != null) {
                for (EObject o : all) {
                    if (ctx.isSuperTypeOf(o.eClass())) {
                        c[0]++;
                        c[1 + evaluate(inv, v, o).ordinal()]++;
                    }
                }
            }
            counts.put(inv.id(), c);
        }
        return counts;
    }

    /** Extensions des métaclasses sur le ResourceSet ; l'extension d'une métaclasse sans instance est vide. */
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
