package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * État partagé par les règles de T_MD→K et de T_K→MD : fabrique d'objets, ontologie qui
 * accueille les éléments produits, unité de connaissance explicite « schéma CWM », table
 * d'alignement des noms, symboles déjà réalisés, correspondances et traces produites, et
 * comptage par règle (expérience E1.5).
 *
 * Résolution d'un symbole pour un élément CWM (section 4.6.2 et proposition 4.5 (ii)) :
 * (1) symbole déjà réalisé par cet élément (correspondance « réalise » existante) ;
 * (2) table d'alignement — symbole existant de l'ontologie, ou nom imposé d'un symbole nouveau ;
 * (3) symbole nouveau, nommé d'après l'élément, dans {@link #ns}.
 */
public final class TransfoContext {

    /** Compteurs d'une règle : applications, éléments produits, correspondances, traces. */
    public static final class Counts {
        public int applications;
        public int newSymbols;
        public int axioms;
        public int structures;
        public int correspondences;
        public int traces;
    }

    final CwmObjects f;
    final String ns;
    final String timestamp;
    final EObject ontology;
    final EObject unit;
    private final Map<String, String> alignment;
    private final Map<String, EObject> existingByIri = new HashMap<>();
    private final Map<EObject, EObject> realizedBy = new HashMap<>();
    private final Map<EObject, List<EObject>> realizers = new HashMap<>();
    private final Map<EObject, EObject> constraintTargets = new HashMap<>();
    final List<EObject> correspondences = new ArrayList<>();
    final List<EObject> traces = new ArrayList<>();
    final List<String> log = new ArrayList<>();
    final Map<RuleId, Counts> counts = new EnumMap<>(RuleId.class);
    private int counter;

    /**
     * @param existing objets déjà présents (ontologie existante, correspondances d'un passage
     *                 précédent) : leurs entités nommées et leurs correspondances « réalise » sont indexées
     */
    public TransfoContext(CwmObjects f, String ns, String unitSource, String timestamp, Map<String, String> alignment,
                          Iterable<EObject> existing) {
        this.f = Objects.requireNonNull(f, "f must not be null");
        this.ns = ns;
        this.timestamp = timestamp;
        this.alignment = Map.copyOf(alignment);
        this.ontology = f.create("Ontology::Ontology", "schema-" + unitSource.replaceAll("\\W+", "-"));
        CwmObjects.set(ontology, "uri", ns.replace("#", ""));
        this.unit = f.create("AcquiredExplicit::ExplicitKnowledge", "explicite-" + unitSource.replaceAll("\\W+", "-"));
        CwmObjects.setEnum(unit, "kind", "domain");
        CwmObjects.set(unit, "source", unitSource);
        for (RuleId r : RuleId.values()) {
            counts.put(r, new Counts());
        }
        for (EObject root : existing) {
            index(root);
            TreeIterator<EObject> it = root.eAllContents();
            while (it.hasNext()) {
                index(it.next());
            }
        }
    }

    private void index(EObject o) {
        String type = o.eClass().getName();
        if (o.eClass().getEAllSuperTypes().stream().anyMatch(s -> s.getName().equals("OntologyElement"))) {
            Object uri = CwmObjects.get(o, "uri");
            if (uri != null) {
                existingByIri.putIfAbsent((String) uri, o);
            }
        } else if (type.equals("RealizationCorrespondence")) {
            EObject source = (EObject) CwmObjects.get(o, "source");
            EObject target = (EObject) CwmObjects.get(o, "target");
            realizedBy.putIfAbsent(source, target);
            realizers.computeIfAbsent(target, k -> new ArrayList<>()).add(source);
        } else if (type.equals("ConstraintCorrespondence")) {
            constraintTargets.putIfAbsent((EObject) CwmObjects.get(o, "source"), (EObject) CwmObjects.get(o, "target"));
        }
    }

    /** Axiome visé par une correspondance « contraint » existante dont {@code source} est la source, ou null. */
    public EObject constraintTargetOf(EObject source) {
        return constraintTargets.get(source);
    }

    /** Racines produites (ontologie du schéma, unité, correspondances, traces), à placer dans une ressource. */
    public List<EObject> roots() {
        List<EObject> roots = new ArrayList<>();
        roots.add(ontology);
        // Une unité vide (ex. T_K->MD, qui ne produit pas d'axiome) violerait content [1..*] : elle est omise.
        if (!Md2k.list(unit, "content").isEmpty()) {
            roots.add(unit);
        }
        roots.addAll(correspondences);
        roots.addAll(traces);
        return roots;
    }

    public EObject ontology() {
        return ontology;
    }

    public EObject unit() {
        return unit;
    }

    public List<EObject> correspondences() {
        return correspondences;
    }

    public List<EObject> traces() {
        return traces;
    }

    public List<String> log() {
        return log;
    }

    public Map<RuleId, Counts> counts() {
        return counts;
    }

    /** Symbole qui réalise {@code source}, s'il existe déjà. */
    public EObject realized(EObject source) {
        return realizedBy.get(source);
    }

    /** Éléments CWM qui réalisent {@code symbol} (correspondances « réalise »). */
    public List<EObject> realizersOf(EObject symbol) {
        return realizers.getOrDefault(symbol, List.of());
    }

    public EObject existing(String iri) {
        return existingByIri.get(iri);
    }

    // ------------------------------------------------------------------ application d'une règle

    /** Une application de règle : ce qu'elle produit, et sa trace. */
    public final class Application {
        final RuleId rule;
        final EObject source;
        final List<EObject> outputs = new ArrayList<>();
        final List<EObject> produced = new ArrayList<>();

        Application(RuleId rule, EObject source) {
            this.rule = rule;
            this.source = source;
            counts.get(rule).applications++;
        }

        /**
         * Symbole pour {@code element} : réalisé, aligné ou nouveau (voir la classe). Un symbole
         * nouveau est inscrit comme sortie de la trace.
         */
        public EObject symbol(EObject element, String key, String metaclass, String defaultName) {
            EObject s = realizedBy.get(element);
            if (s != null) {
                return s;
            }
            String target = alignment.get(key);
            if (target != null && !target.startsWith("new:")) {
                s = existingByIri.get(target);
                if (s == null) {
                    s = newSymbol(metaclass, target, localName(target));
                }
            } else {
                String name = target != null ? target.substring(4) : defaultName;
                String iri = ns + name.replaceAll("[^\\w-]", "_");
                s = existingByIri.containsKey(iri) ? existingByIri.get(iri) : newSymbol(metaclass, iri, name);
            }
            return s;
        }

        private EObject newSymbol(String metaclass, String iri, String name) {
            EObject s = f.create(metaclass, name);
            CwmObjects.set(s, "uri", iri);
            CwmObjects.add(ontology, "element", s);
            existingByIri.put(iri, s);
            outputs.add(s);
            counts.get(rule).newSymbols++;
            return s;
        }

        /** Symbole aligné de {@code element} (table d'alignement, IRI existant), sans en créer ; null sinon. */
        public EObject symbolIfAligned(EObject element, String key) {
            EObject s = realizedBy.get(element);
            if (s != null) {
                return s;
            }
            String target = alignment.get(key);
            return target == null || target.startsWith("new:") ? null : existingByIri.get(target);
        }

        /** Entité prédéfinie ou existante par son IRI (owl:Thing, xsd:decimal…), créée au besoin. */
        public EObject entity(String metaclass, String iri) {
            EObject s = existingByIri.get(iri);
            if (s == null) {
                s = f.create(metaclass, localName(iri));
                CwmObjects.set(s, "uri", iri);
                CwmObjects.add(ontology, "element", s);
                existingByIri.put(iri, s);
            }
            return s;
        }

        /** Expression anonyme (restriction, combinaison), contenue dans l'ontologie du schéma. */
        public EObject expression(String metaclass) {
            EObject e = f.create(metaclass, "ce" + (++counter) + "-" + simple(metaclass));
            CwmObjects.add(ontology, "element", e);
            return e;
        }

        /** Axiome produit : placé dans l'ontologie du schéma et l'unité « schéma CWM », inscrit en sortie. */
        public EObject axiom(String metaclass) {
            EObject a = f.create(metaclass, "ax" + (++counter) + "-" + rule + "-" + simple(metaclass));
            CwmObjects.add(ontology, "element", a);
            CwmObjects.add(unit, "content", a);
            outputs.add(a);
            counts.get(rule).axioms++;
            return a;
        }

        /** Élément CWM produit par T_K→MD, inscrit en sortie. */
        public EObject structure(EObject cwmElement) {
            outputs.add(cwmElement);
            counts.get(rule).structures++;
            return cwmElement;
        }

        public EObject realise(EObject cwmElement, EObject symbol) {
            realizedBy.putIfAbsent(cwmElement, symbol);
            realizers.computeIfAbsent(symbol, k -> new ArrayList<>()).add(cwmElement);
            return correspondence("Realization", cwmElement, symbol);
        }

        public EObject decrit(EObject cwmElement, EObject knowledgeElement) {
            EObject c = correspondence("Description", cwmElement, knowledgeElement);
            CwmObjects.setEnum(c, "alignment", "unchecked");
            return c;
        }

        public EObject contraint(EObject cwmElement, EObject axiom) {
            constraintTargets.putIfAbsent(cwmElement, axiom);
            return correspondence("Constraint", cwmElement, axiom);
        }

        private EObject correspondence(String kind, EObject source, EObject target) {
            EObject c = f.create("Mapping::" + kind + "Correspondence", "mu" + (++counter) + "-" + rule);
            CwmObjects.set(c, "source", source);
            CwmObjects.set(c, "target", target);
            correspondences.add(c);
            produced.add(c);
            counts.get(rule).correspondences++;
            return c;
        }

        /** Crée la trace de l'application (opération md2k ou k2md). */
        public EObject end(String operation) {
            EObject t = f.create("Mapping::TransformationTrace", "trace" + (++counter) + "-" + rule);
            CwmObjects.set(t, "timestamp", timestamp);
            CwmObjects.setEnum(t, "operation", operation);
            if (source != null) {
                CwmObjects.add(t, "inputs", source);
            }
            outputs.forEach(o -> CwmObjects.add(t, "outputs", o));
            produced.forEach(c -> CwmObjects.add(t, "produced", c));
            traces.add(t);
            counts.get(rule).traces++;
            return t;
        }
    }

    public Application begin(RuleId rule, EObject source) {
        return new Application(rule, source);
    }

    void log(RuleId rule, String message) {
        log.add(rule + " : " + message);
    }

    private static String simple(String metaclass) {
        return metaclass.substring(metaclass.lastIndexOf(':') + 1);
    }

    static String localName(String iri) {
        int i = Math.max(iri.lastIndexOf('#'), iri.lastIndexOf('/'));
        return i >= 0 ? iri.substring(i + 1) : iri;
    }

    /** Lit une table d'alignement (CSV : element,cible ; cible = IRI existant ou new:nom). */
    public static Map<String, String> readAlignment(Path csv) {
        Map<String, String> table = new LinkedHashMap<>();
        try {
            List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
            for (String line : lines.subList(1, lines.size())) {
                if (line.isBlank()) {
                    continue;
                }
                int comma = line.lastIndexOf(',');
                table.put(line.substring(0, comma).strip(), line.substring(comma + 1).strip());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return table;
    }
}
