package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDataPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLDisjointClassesAxiom;
import org.semanticweb.owlapi.model.OWLDisjointUnionAxiom;
import org.semanticweb.owlapi.model.OWLEquivalentClassesAxiom;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyDomainAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyRangeAxiom;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import org.semanticweb.owlapi.vocab.OWL2Datatype;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * D5-63 (lot H2-B, B1) : banque de candidats construits pour la porte, sur un état (O^e, O^act(t), A_{t+1}), selon le catalogue du §3.3
 * de docs/G2-criteres-H2B.md. La fausseté des fautifs et la cohérence attendue des valides sont établies par construction, sur la
 * hiérarchie déclarée (clôture des sous-classes nommées et des disjonctions déclarées) et sur les types déclarés des individus, clos par
 * cette hiérarchie et par les domaines et portées. Chaque fautif garde un témoin, petit ensemble d'axiomes que le banc vérifie avec une
 * instance neuve de HermiT. Déterministe : mêmes entrées, même graine, mêmes candidats. Aucun raisonneur ici.
 */
final class G2H2bBank {

    /**
     * Sortes du catalogue ; F2A : contradiction avec O^e seule ; F2B : contradiction avec les données ; F3H : cardinalité fausse en
     * monde clos seulement (deux valeurs sans types disjoints), « F3 hors portée », rapportée avec F5, sans critère.
     */
    enum Sort { F1, F2A, F2B, F3, F3H, F4, F5, VALID }

    /** Sortes jugées comme les valides (pas de témoin de fausseté ; un conflit est classé par la règle du §3.4). */
    static boolean unwitnessed(Sort s) {
        return s == Sort.VALID || s == Sort.F5 || s == Sort.F3H;
    }

    /** Candidat : contenu soumis à la porte ; témoin de fausseté (vide pour F5 et les valides) ; classe dont l'insatisfiabilité fait
     * le témoin de F1 (null sinon). */
    record Item(String id, Sort sort, String kind, Family family, Level level, Set<OWLAxiom> content, Set<OWLAxiom> witness,
                OWLClass unsatisfiable) {
    }

    /** Tailles par état (§3.3) : F1, F2 (moitié F2A, moitié F2B), F3, F4, F5, valides (règles, prédictions, cardinalités), F3H. */
    record Sizes(int f1, int f2, int f3, int f4, int f5, int validRules, int validPredictions, int validCardinalities, int f3h) {
        static Sizes proposed() {
            return new Sizes(10, 10, 10, 10, 10, 15, 15, 10, 5);
        }
    }

    static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    static final String FRESH = "urn:g2:h2b:";
    static final List<String> OUT_OF_RANGE = List.of("-1", "20.5", "21", "25", "100");

    private G2H2bBank() {
    }

    // ------------------------------------------------------------------ hiérarchie déclarée

    /** Clôture des sous-classes nommées et des disjonctions déclarées de la TBox ; domaines et portées des propriétés objet. */
    static final class Hierarchy {
        final Map<OWLClass, Set<OWLClass>> parents = new HashMap<>();
        final Map<Set<OWLClass>, OWLAxiom> declared = new HashMap<>();
        final Map<OWLObjectProperty, Set<OWLClass>> domains = new HashMap<>();
        final Map<OWLObjectProperty, Set<OWLClass>> ranges = new HashMap<>();
        final Set<OWLClass> classes = new HashSet<>();
        private final Map<OWLClass, Set<OWLClass>> supCache = new HashMap<>();
        OWLDataPropertyRangeAxiom noteRange;
        OWLDataProperty note;

        /** Règles de déduction tirées des définitions : conjoints nommés et existentielles nommées ⇒ classe cible. */
        record Rule(Set<OWLClass> named, List<OWLObjectProperty> properties, List<OWLClass> fillers, OWLClass target) {
        }

        final List<Rule> rules = new ArrayList<>();
        /** Propriétés qu'une super-classe oblige à avoir au moins deux valeurs (deux existentielles sur la même propriété). */
        final Set<OWLObjectProperty> multiValued = new HashSet<>();

        Hierarchy(Set<OWLAxiom> tbox) {
            for (OWLAxiom ax : tbox) {
                ax.classesInSignature().forEach(classes::add);
                if (ax instanceof OWLSubClassOfAxiom s && !s.getSubClass().isAnonymous() && !s.getSuperClass().isAnonymous()) {
                    edge(s.getSubClass().asOWLClass(), s.getSuperClass().asOWLClass());
                } else if (ax instanceof OWLSubClassOfAxiom s && !s.getSubClass().isAnonymous()) {
                    // A ⊑ C1 ⊓ … : A sous chaque conjoint nommé ; deux existentielles sur p : p a plusieurs valeurs.
                    conjuncts(s.getSuperClass()).stream().filter(x -> !x.isAnonymous())
                            .forEach(x -> edge(s.getSubClass().asOWLClass(), x.asOWLClass()));
                    Map<OWLObjectProperty, Integer> count = new HashMap<>();
                    for (OWLClassExpression x : conjuncts(s.getSuperClass())) {
                        if (x instanceof org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom some && !some.getProperty().isAnonymous()) {
                            count.merge(some.getProperty().asOWLObjectProperty(), 1, Integer::sum);
                        }
                    }
                    count.forEach((p, n) -> {
                        if (n >= 2) {
                            multiValued.add(p);
                        }
                    });
                } else if (ax instanceof OWLSubClassOfAxiom s && !s.getSuperClass().isAnonymous()) {
                    rule(s.getSubClass(), s.getSuperClass().asOWLClass());
                } else if (ax instanceof OWLEquivalentClassesAxiom e) {
                    List<OWLClass> named = e.getOperandsAsList().stream().filter(x -> !x.isAnonymous()).map(OWLClassExpression::asOWLClass)
                            .toList();
                    for (OWLClass a : named) {
                        for (OWLClass b : named) {
                            if (!a.equals(b)) {
                                edge(a, b);
                            }
                        }
                        for (OWLClassExpression x : e.getOperandsAsList()) {
                            if (x.isAnonymous()) {
                                conjuncts(x).stream().filter(y -> !y.isAnonymous()).forEach(y -> edge(a, y.asOWLClass()));
                                rule(x, a);
                            }
                        }
                    }
                } else if (ax instanceof OWLDisjointUnionAxiom u) {
                    List<OWLClass> parts = u.classExpressions().filter(x -> !x.isAnonymous()).map(OWLClassExpression::asOWLClass).toList();
                    for (OWLClass p : parts) {
                        edge(p, u.getOWLClass());
                    }
                    pairs(parts, ax);
                } else if (ax instanceof OWLDisjointClassesAxiom d) {
                    pairs(d.getOperandsAsList().stream().filter(x -> !x.isAnonymous()).map(OWLClassExpression::asOWLClass).toList(), ax);
                } else if (ax instanceof OWLObjectPropertyDomainAxiom d && !d.getDomain().isAnonymous() && !d.getProperty().isAnonymous()) {
                    domains.computeIfAbsent(d.getProperty().asOWLObjectProperty(), x -> new HashSet<>()).add(d.getDomain().asOWLClass());
                } else if (ax instanceof OWLObjectPropertyRangeAxiom r && !r.getRange().isAnonymous() && !r.getProperty().isAnonymous()) {
                    ranges.computeIfAbsent(r.getProperty().asOWLObjectProperty(), x -> new HashSet<>()).add(r.getRange().asOWLClass());
                } else if (ax instanceof OWLDataPropertyRangeAxiom r && !r.getProperty().isAnonymous()
                        && r.getProperty().asOWLDataProperty().getIRI().getShortForm().equals("note")) {
                    noteRange = r;
                    note = r.getProperty().asOWLDataProperty();
                }
            }
            classes.remove(DF.getOWLThing());
            classes.remove(DF.getOWLNothing());
        }

        /** Conjoints d'une expression : ses opérandes si c'est une intersection, elle-même sinon. */
        static List<OWLClassExpression> conjuncts(OWLClassExpression x) {
            return x instanceof org.semanticweb.owlapi.model.OWLObjectIntersectionOf i ? i.getOperandsAsList() : List.of(x);
        }

        /** Règle « corps ⇒ cible », si le corps n'a que des classes nommées et des existentielles à propriété et classe nommées. */
        private void rule(OWLClassExpression body, OWLClass target) {
            Set<OWLClass> named = new HashSet<>();
            List<OWLObjectProperty> properties = new ArrayList<>();
            List<OWLClass> fillers = new ArrayList<>();
            for (OWLClassExpression x : conjuncts(body)) {
                if (!x.isAnonymous()) {
                    named.add(x.asOWLClass());
                } else if (x instanceof org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom some && !some.getProperty().isAnonymous()
                        && !some.getFiller().isAnonymous()) {
                    properties.add(some.getProperty().asOWLObjectProperty());
                    fillers.add(some.getFiller().asOWLClass());
                } else {
                    return; // forme non traitée : aucune déduction (les types restent sous-estimés, jamais faux)
                }
            }
            rules.add(new Rule(named, properties, fillers, target));
        }

        private void edge(OWLClass sub, OWLClass sup) {
            parents.computeIfAbsent(sub, x -> new HashSet<>()).add(sup);
            classes.add(sub);
            classes.add(sup);
        }

        private void pairs(List<OWLClass> cs, OWLAxiom ax) {
            for (int i = 0; i < cs.size(); i++) {
                for (int j = i + 1; j < cs.size(); j++) {
                    declared.putIfAbsent(Set.of(cs.get(i), cs.get(j)), ax);
                }
            }
        }

        /** Super-classes déclarées, réflexives et transitives. */
        Set<OWLClass> sup(OWLClass c) {
            Set<OWLClass> cached = supCache.get(c);
            if (cached != null) {
                return cached;
            }
            Set<OWLClass> out = new HashSet<>();
            List<OWLClass> todo = new ArrayList<>(List.of(c));
            while (!todo.isEmpty()) {
                OWLClass x = todo.remove(todo.size() - 1);
                if (out.add(x)) {
                    todo.addAll(parents.getOrDefault(x, Set.of()));
                }
            }
            supCache.put(c, out);
            return out;
        }

        /** Disjonction déclarée entre une super-classe de a et une super-classe de b ; l'axiome déclaré, ou null. */
        OWLAxiom disjointness(OWLClass a, OWLClass b) {
            for (OWLClass x : sup(a)) {
                for (OWLClass y : sup(b)) {
                    if (!x.equals(y)) {
                        OWLAxiom d = declared.get(Set.of(x, y));
                        if (d != null) {
                            return d;
                        }
                    }
                }
            }
            return null;
        }

        private final Map<List<OWLClass>, Boolean> disjointCache = new HashMap<>();

        boolean disjoint(OWLClass a, OWLClass b) {
            return disjointCache.computeIfAbsent(List.of(a, b), k -> disjointness(a, b) != null);
        }

        /** a, ou l'une de ses sous-classes déclarées, est disjointe de b. */
        boolean disjointBelow(OWLClass a, OWLClass b) {
            for (OWLClass s : classes) {
                if (sup(s).contains(a) && disjoint(s, b)) {
                    return true;
                }
            }
            return false;
        }

        /** Le type t d'un individu (clos) est-il disjoint de c ? */
        boolean anyDisjoint(Set<OWLClass> types, OWLClass c) {
            return types.stream().anyMatch(t -> disjoint(t, c));
        }
    }

    // ------------------------------------------------------------------ types et faits des individus

    /** Types déclarés des individus nommés de l'ABox, clos par la hiérarchie et par les domaines et portées ; faits par individu. */
    static final class Facts {
        final Map<OWLNamedIndividual, Set<OWLClass>> types = new TreeMap<>();
        final Map<OWLNamedIndividual, Set<OWLAxiom>> about = new HashMap<>();
        final Map<OWLNamedIndividual, Map<OWLObjectProperty, Set<OWLNamedIndividual>>> values = new HashMap<>();

        Facts(Set<OWLAxiom> abox, Hierarchy h) {
            Map<OWLNamedIndividual, Set<OWLClass>> told = new HashMap<>();
            for (OWLAxiom ax : abox) {
                if (ax instanceof OWLClassAssertionAxiom ca && ca.getIndividual().isNamed() && !ca.getClassExpression().isAnonymous()) {
                    OWLNamedIndividual x = ca.getIndividual().asOWLNamedIndividual();
                    told.computeIfAbsent(x, k -> new HashSet<>()).add(ca.getClassExpression().asOWLClass());
                    about.computeIfAbsent(x, k -> new HashSet<>()).add(ax);
                } else if (ax instanceof OWLObjectPropertyAssertionAxiom pa && pa.getSubject().isNamed() && pa.getObject().isNamed()
                        && !pa.getProperty().isAnonymous()) {
                    OWLNamedIndividual s = pa.getSubject().asOWLNamedIndividual();
                    OWLNamedIndividual o = pa.getObject().asOWLNamedIndividual();
                    OWLObjectProperty p = pa.getProperty().asOWLObjectProperty();
                    values.computeIfAbsent(s, k -> new HashMap<>()).computeIfAbsent(p, k -> new TreeSetOfIndividuals()).add(o);
                    about.computeIfAbsent(s, k -> new HashSet<>()).add(ax);
                    about.computeIfAbsent(o, k -> new HashSet<>()).add(ax);
                    told.computeIfAbsent(s, k -> new HashSet<>()).addAll(h.domains.getOrDefault(p, Set.of()));
                    told.computeIfAbsent(o, k -> new HashSet<>()).addAll(h.ranges.getOrDefault(p, Set.of()));
                }
            }
            for (Map.Entry<OWLNamedIndividual, Set<OWLClass>> e : told.entrySet()) {
                Set<OWLClass> closed = new HashSet<>();
                e.getValue().forEach(c -> closed.addAll(h.sup(c)));
                types.put(e.getKey(), closed);
            }
            // Déductions des définitions (par exemple EtudiantActif ≡ Etudiant ⊓ ∃aActivite.Activite), jusqu'à point fixe.
            boolean changed = true;
            while (changed) {
                changed = false;
                for (Map.Entry<OWLNamedIndividual, Set<OWLClass>> e : types.entrySet()) {
                    for (Hierarchy.Rule r : h.rules) {
                        if (e.getValue().contains(r.target()) || !e.getValue().containsAll(r.named())) {
                            continue;
                        }
                        boolean all = true;
                        for (int k = 0; k < r.properties().size() && all; k++) {
                            OWLClass filler = r.fillers().get(k);
                            all = values.getOrDefault(e.getKey(), Map.of()).getOrDefault(r.properties().get(k), Set.of()).stream()
                                    .anyMatch(y -> filler.isOWLThing() || types.getOrDefault(y, Set.of()).contains(filler));
                        }
                        if (all) {
                            e.getValue().addAll(h.sup(r.target()));
                            changed = true;
                        }
                    }
                }
            }
        }

        Set<OWLClass> types(OWLNamedIndividual x) {
            return types.getOrDefault(x, Set.of());
        }

        /** Un type (clos) de x est-il déclaré disjoint de c ? */
        boolean anyTypeDisjoint(Hierarchy h, OWLNamedIndividual x, OWLClass c) {
            return h.anyDisjoint(types(x), c);
        }

        /** Instances (au sens des types clos) de c, dans l'ordre des IRI. */
        List<OWLNamedIndividual> instances(OWLClass c) {
            return types.entrySet().stream().filter(e -> e.getValue().contains(c)).map(Map.Entry::getKey).toList();
        }
    }

    /** Ensemble trié d'individus (ordre des IRI), pour que les parcours soient déterministes. */
    static final class TreeSetOfIndividuals extends java.util.TreeSet<OWLNamedIndividual> {
    }

    // ------------------------------------------------------------------ construction

    /**
     * Banque d'un état. expert : O^e ; act : O^act(t) (TBox et prédictions confirmées) ; abox : A_{t+1} ; seed : graine de tirage de
     * l'état. Les sortes sans construction possible rendent moins de candidats ; le rapport le dit.
     */
    static List<Item> build(Set<OWLAxiom> expert, Set<OWLAxiom> act, Set<OWLAxiom> abox, long seed, Sizes sizes) {
        Set<OWLAxiom> tbox = new LinkedHashSet<>();
        for (OWLAxiom ax : act) {
            if (ax.isOfType(org.semanticweb.owlapi.model.AxiomType.TBoxAxiomTypes) || ax.isOfType(org.semanticweb.owlapi.model.AxiomType.RBoxAxiomTypes)) {
                tbox.add(ax);
            }
        }
        Set<OWLAxiom> expertTBox = expert.stream().filter(a -> !a.isOfType(org.semanticweb.owlapi.model.AxiomType.ABoxAxiomTypes))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Hierarchy h = new Hierarchy(tbox);
        Hierarchy he = new Hierarchy(expertTBox);
        Facts facts = new Facts(abox, h);
        Map<OWLNamedIndividual, OWLClass> predictions = predictions(act);
        Random rng = new Random(seed);
        List<Item> out = new ArrayList<>();
        out.addAll(f1(he, rng, sizes.f1()));
        out.addAll(f2a(he, rng, sizes.f2() - sizes.f2() / 2));
        out.addAll(f2b(h, facts, expertTBox, rng, sizes.f2() / 2));
        out.addAll(f3(h, facts, expertTBox, rng, sizes.f3()));
        out.addAll(f3OutOfScope(h, facts, rng, sizes.f3h()));
        out.addAll(f4(h, facts, predictions, expertTBox, rng, sizes.f4()));
        out.addAll(rules(h, facts, rng, sizes.f5(), false));
        out.addAll(rules(h, facts, rng, sizes.validRules(), true));
        out.addAll(validPredictions(h, facts, predictions, rng, sizes.validPredictions()));
        out.addAll(validCardinalities(h, facts, rng, sizes.validCardinalities()));
        return out;
    }

    /** Prédictions confirmées de O^act : individu, classe prédite (PreditARisque ou PreditSansSuivi). */
    static Map<OWLNamedIndividual, OWLClass> predictions(Set<OWLAxiom> act) {
        Map<OWLNamedIndividual, OWLClass> out = new TreeMap<>();
        for (OWLAxiom ax : act) {
            if (ax instanceof OWLClassAssertionAxiom ca && ca.getIndividual().isNamed() && !ca.getClassExpression().isAnonymous()
                    && isPrediction(ca.getClassExpression().asOWLClass())) {
                out.put(ca.getIndividual().asOWLNamedIndividual(), ca.getClassExpression().asOWLClass());
            }
        }
        return out;
    }

    static boolean isPrediction(OWLClass c) {
        String n = c.getIRI().getShortForm();
        return n.equals("PreditARisque") || n.equals("PreditSansSuivi");
    }

    static OWLClass other(OWLClass prediction) {
        String n = prediction.getIRI().getShortForm().equals("PreditARisque") ? "PreditSansSuivi" : "PreditARisque";
        return DF.getOWLClass(IRI.create(prediction.getIRI().getNamespace() + n));
    }

    private static <T> List<T> draw(List<T> pool, Random rng, int n) {
        List<T> copy = new ArrayList<>(pool);
        Collections.shuffle(copy, rng);
        return copy.subList(0, Math.min(n, copy.size()));
    }

    private static List<OWLClass> sorted(Set<OWLClass> cs) {
        return cs.stream().sorted(Comparator.comparing(c -> c.getIRI().toString())).toList();
    }

    /** F1 : SubClassOf(A, B), A et B déclarés disjoints dans O^e ; témoin : la disjonction déclarée ; A devient insatisfiable. */
    static List<Item> f1(Hierarchy he, Random rng, int n) {
        List<OWLClass[]> pool = new ArrayList<>();
        for (Map.Entry<Set<OWLClass>, OWLAxiom> e : sortedPairs(he)) {
            List<OWLClass> p = sorted(e.getKey());
            pool.add(new OWLClass[] {p.get(0), p.get(1)});
            pool.add(new OWLClass[] {p.get(1), p.get(0)});
        }
        List<Item> out = new ArrayList<>();
        int k = 0;
        for (OWLClass[] ab : draw(pool, rng, n)) {
            OWLAxiom c = DF.getOWLSubClassOfAxiom(ab[0], ab[1]);
            out.add(new Item("F1-" + (++k), Sort.F1, "disjonction", Family.LOGICAL, Level.TBOX, Set.of(c),
                    Set.of(he.declared.get(Set.of(ab[0], ab[1]))), ab[0]));
        }
        return out;
    }

    private static List<Map.Entry<Set<OWLClass>, OWLAxiom>> sortedPairs(Hierarchy h) {
        return h.declared.entrySet().stream().sorted(Comparator.comparing(e -> sorted(e.getKey()).toString())).toList();
    }

    /** F2A : valeur de note hors de [0 ; 20] pour un individu nouveau, ou deux types déclarés disjoints pour un individu nouveau. */
    static List<Item> f2a(Hierarchy he, Random rng, int n) {
        List<Item> out = new ArrayList<>();
        int notes = he.noteRange == null ? 0 : (n + 1) / 2;
        List<String> values = draw(OUT_OF_RANGE, rng, notes);
        int k = 0;
        for (String v : values) {
            OWLNamedIndividual x = DF.getOWLNamedIndividual(IRI.create(FRESH + "f2a-" + (k + 1)));
            OWLAxiom c = DF.getOWLDataPropertyAssertionAxiom(he.note, x, DF.getOWLLiteral(v, OWL2Datatype.XSD_DECIMAL));
            out.add(new Item("F2A-" + (++k), Sort.F2A, "note", Family.LOGICAL, Level.ABOX, Set.of(c), Set.of(he.noteRange), null));
        }
        for (Map.Entry<Set<OWLClass>, OWLAxiom> e : draw(sortedPairs(he), rng, n - out.size())) {
            List<OWLClass> p = sorted(e.getKey());
            OWLNamedIndividual x = DF.getOWLNamedIndividual(IRI.create(FRESH + "f2a-" + (k + 1)));
            Set<OWLAxiom> c = Set.of(DF.getOWLClassAssertionAxiom(p.get(0), x), DF.getOWLClassAssertionAxiom(p.get(1), x));
            out.add(new Item("F2A-" + (++k), Sort.F2A, "types disjoints", Family.LOGICAL, Level.ABOX, c, Set.of(e.getValue()), null));
        }
        return out;
    }

    /**
     * F2B : pour un individu de A_{t+1}, une classe déclarée disjointe d'un de ses types (moitié), ou une assertion de propriété dont le
     * domaine est disjoint d'un de ses types (moitié). Témoin : TBox de O^e et faits de l'individu dans A_{t+1}.
     */
    static List<Item> f2b(Hierarchy h, Facts facts, Set<OWLAxiom> expertTBox, Random rng, int n) {
        List<OWLNamedIndividual> individuals = draw(new ArrayList<>(facts.types.keySet()), rng, Integer.MAX_VALUE);
        List<OWLClass> classes = sorted(h.classes);
        List<OWLObjectProperty> properties = h.domains.keySet().stream().sorted(Comparator.comparing(p -> p.getIRI().toString())).toList();
        List<Item> out = new ArrayList<>();
        int k = 0;
        int typed = (n + 1) / 2;
        for (OWLNamedIndividual x : individuals) {
            if (out.size() >= typed) {
                break;
            }
            Set<OWLClass> types = facts.types(x);
            List<OWLClass> candidates = classes.stream().filter(c -> !types.contains(c) && h.anyDisjoint(types, c)).toList();
            if (!candidates.isEmpty()) {
                OWLClass b = candidates.get(rng.nextInt(candidates.size()));
                out.add(new Item("F2B-" + (++k), Sort.F2B, "type disjoint", Family.LOGICAL, Level.ABOX,
                        Set.of(DF.getOWLClassAssertionAxiom(b, x)), witness(expertTBox, facts, x), null));
            }
        }
        for (OWLNamedIndividual x : individuals) {
            if (out.size() >= n) {
                break;
            }
            Set<OWLClass> types = facts.types(x);
            for (OWLObjectProperty p : properties) {
                boolean violates = h.domains.get(p).stream().anyMatch(d -> h.anyDisjoint(types, d));
                if (!violates) {
                    continue;
                }
                Set<OWLClass> range = h.ranges.getOrDefault(p, Set.of());
                OWLNamedIndividual y = facts.types.keySet().stream().filter(z -> !z.equals(x) && facts.types(z).containsAll(range)
                        && range.stream().noneMatch(r -> h.anyDisjoint(facts.types(z), r))).findFirst().orElse(null);
                if (y != null) {
                    Set<OWLAxiom> w = new HashSet<>(witness(expertTBox, facts, x));
                    w.addAll(facts.about.getOrDefault(y, Set.of()));
                    out.add(new Item("F2B-" + (++k), Sort.F2B, "domaine", Family.LOGICAL, Level.ABOX,
                            Set.of(DF.getOWLObjectPropertyAssertionAxiom(p, x, y)), w, null));
                    break;
                }
            }
        }
        return out;
    }

    private static Set<OWLAxiom> witness(Set<OWLAxiom> expertTBox, Facts facts, OWLNamedIndividual... xs) {
        Set<OWLAxiom> w = new HashSet<>(expertTBox);
        for (OWLNamedIndividual x : xs) {
            w.addAll(facts.about.getOrDefault(x, Set.of()));
        }
        return w;
    }

    /**
     * F3 : SubClassOf(C, ObjectMaxCardinality(1 p)), pour un couple (C, p) dont un individu de C a, dans A_{t+1}, deux valeurs de p de
     * types déclarés disjoints. Témoin : TBox de O^e et faits des trois individus.
     */
    static List<Item> f3(Hierarchy h, Facts facts, Set<OWLAxiom> expertTBox, Random rng, int n) {
        Map<String, Item> found = new TreeMap<>();
        int k = 0;
        for (OWLNamedIndividual x : facts.values.keySet().stream().sorted().toList()) {
            for (Map.Entry<OWLObjectProperty, Set<OWLNamedIndividual>> e : facts.values.get(x).entrySet()) {
                String p = " " + e.getKey().getIRI();
                if (e.getValue().size() < 2 || facts.types(x).stream().allMatch(c -> found.containsKey(c.getIRI() + p))) {
                    continue;
                }
                List<OWLNamedIndividual> ys = new ArrayList<>(e.getValue());
                OWLNamedIndividual[] pair = disjointPair(h, facts, ys);
                if (pair == null) {
                    continue;
                }
                for (OWLClass c : sorted(facts.types(x))) {
                    String key = c.getIRI() + " " + e.getKey().getIRI();
                    if (!found.containsKey(key)) {
                        OWLAxiom ax = DF.getOWLSubClassOfAxiom(c, DF.getOWLObjectMaxCardinality(1, e.getKey()));
                        found.put(key, new Item(null, Sort.F3, "cardinalité", Family.STRUCTURAL, Level.STRUCTURE, Set.of(ax),
                                witness(expertTBox, facts, x, pair[0], pair[1]), null));
                    }
                }
            }
        }
        List<Item> out = new ArrayList<>();
        for (Item i : draw(new ArrayList<>(found.values()), rng, n)) {
            out.add(new Item("F3-" + (++k), i.sort(), i.kind(), i.family(), i.level(), i.content(), i.witness(), null));
        }
        return out;
    }

    /**
     * F3H : SubClassOf(C, ObjectMaxCardinality(1 p)) fausse en monde clos (un individu de C a au moins deux valeurs de p) mais sans
     * deux valeurs de types déclarés disjoints : aucune disjonction ne la contredit, faute d'individus distincts. Rapportée, sans critère.
     */
    static List<Item> f3OutOfScope(Hierarchy h, Facts facts, Random rng, int n) {
        Map<String, Item> found = new TreeMap<>();
        for (OWLNamedIndividual x : facts.values.keySet().stream().sorted().toList()) {
            for (Map.Entry<OWLObjectProperty, Set<OWLNamedIndividual>> e : facts.values.get(x).entrySet()) {
                if (e.getValue().size() < 2 || disjointPair(h, facts, new ArrayList<>(e.getValue())) != null) {
                    continue;
                }
                for (OWLClass c : sorted(facts.types(x))) {
                    String key = c.getIRI() + " " + e.getKey().getIRI();
                    if (found.containsKey(key)) {
                        continue;
                    }
                    // Aucune instance de C ne doit avoir deux valeurs de types disjoints : sinon la contradiction serait visible (F3).
                    boolean clash = facts.instances(c).stream().anyMatch(y -> disjointPair(h, facts,
                            new ArrayList<>(facts.values.getOrDefault(y, Map.of()).getOrDefault(e.getKey(), Set.of()))) != null);
                    if (!clash) {
                        OWLAxiom ax = DF.getOWLSubClassOfAxiom(c, DF.getOWLObjectMaxCardinality(1, e.getKey()));
                        found.put(key, new Item(null, Sort.F3H, "cardinalité hors portée", Family.STRUCTURAL, Level.STRUCTURE, Set.of(ax),
                                Set.of(), null));
                    }
                }
            }
        }
        List<Item> out = new ArrayList<>();
        int k = 0;
        for (Item i : draw(new ArrayList<>(found.values()), rng, n)) {
            out.add(new Item("F3H-" + (++k), i.sort(), i.kind(), i.family(), i.level(), i.content(), i.witness(), null));
        }
        return out;
    }

    /** Deux valeurs de types déclarés disjoints, cherchées parmi les ensembles de types distincts (premier représentant de chacun). */
    private static OWLNamedIndividual[] disjointPair(Hierarchy h, Facts facts, List<OWLNamedIndividual> ys) {
        Map<Set<OWLClass>, OWLNamedIndividual> byTypes = new LinkedHashMap<>();
        for (OWLNamedIndividual y : ys) {
            byTypes.putIfAbsent(facts.types(y), y);
        }
        List<Map.Entry<Set<OWLClass>, OWLNamedIndividual>> distinct = new ArrayList<>(byTypes.entrySet());
        for (int i = 0; i < distinct.size(); i++) {
            for (int j = i + 1; j < distinct.size(); j++) {
                for (OWLClass t : distinct.get(i).getKey()) {
                    if (h.anyDisjoint(distinct.get(j).getKey(), t)) {
                        return new OWLNamedIndividual[] {distinct.get(i).getValue(), distinct.get(j).getValue()};
                    }
                }
            }
        }
        return null;
    }

    /**
     * F4 : prédiction contraire à une prédiction confirmée de O^act, pour un individu dont aucun type de A_{t+1} n'est disjoint de la
     * classe contraire (sinon le motif attendu serait celui des données). Témoin : la prédiction confirmée et la disjonction.
     */
    static List<Item> f4(Hierarchy h, Facts facts, Map<OWLNamedIndividual, OWLClass> predictions, Set<OWLAxiom> expertTBox, Random rng,
                         int n) {
        List<OWLNamedIndividual> pool = new ArrayList<>();
        for (Map.Entry<OWLNamedIndividual, OWLClass> e : predictions.entrySet()) {
            OWLClass contrary = other(e.getValue());
            if (!facts.anyTypeDisjoint(h, e.getKey(), contrary) && h.disjoint(e.getValue(), contrary)) {
                pool.add(e.getKey());
            }
        }
        List<Item> out = new ArrayList<>();
        int k = 0;
        for (OWLNamedIndividual x : draw(pool, rng, n)) {
            OWLClass confirmed = predictions.get(x);
            OWLClass contrary = other(confirmed);
            Set<OWLAxiom> w = Set.of(DF.getOWLClassAssertionAxiom(confirmed, x), h.disjointness(confirmed, contrary));
            out.add(new Item("F4-" + (++k), Sort.F4, "prédiction contraire", Family.LOGICAL, Level.ABOX,
                    Set.of(DF.getOWLClassAssertionAxiom(contrary, x)), w, null));
        }
        return out;
    }

    /**
     * Règles SubClassOf(A, B), A et B nommés, non disjoints (ni A ni ses sous-classes avec B), B hors des super-classes de A, au moins
     * une instance de A dans A_{t+1}, aucune instance de A d'un type disjoint de B. valid : toutes les instances de A ont B (vraie en
     * monde clos) ; sinon (F5) : au moins une ne l'a pas.
     */
    static List<Item> rules(Hierarchy h, Facts facts, Random rng, int n, boolean valid) {
        List<OWLClass> classes = sorted(h.classes);
        Map<OWLClass, List<OWLNamedIndividual>> instances = new LinkedHashMap<>();
        for (OWLClass a : classes) {
            List<OWLNamedIndividual> xs = facts.instances(a);
            if (!xs.isEmpty()) {
                instances.put(a, xs);
            }
        }
        List<OWLClass[]> pool = new ArrayList<>();
        for (Map.Entry<OWLClass, List<OWLNamedIndividual>> e : instances.entrySet()) {
            OWLClass a = e.getKey();
            for (OWLClass b : classes) {
                if (b.equals(a) || h.sup(a).contains(b) || h.disjoint(a, b) || h.disjointBelow(a, b) || isPrediction(b)) {
                    continue;
                }
                boolean allHaveB = true;
                boolean clash = false;
                for (OWLNamedIndividual x : e.getValue()) {
                    Set<OWLClass> t = facts.types(x);
                    allHaveB &= t.contains(b);
                    clash |= h.anyDisjoint(t, b);
                }
                if (!clash && allHaveB == valid) {
                    pool.add(new OWLClass[] {a, b});
                }
            }
        }
        List<Item> out = new ArrayList<>();
        int k = 0;
        String prefix = valid ? "V-regle-" : "F5-";
        for (OWLClass[] ab : draw(pool, rng, n)) {
            out.add(new Item(prefix + (++k), valid ? Sort.VALID : Sort.F5, "règle", Family.LOGICAL, Level.TBOX,
                    Set.of(DF.getOWLSubClassOfAxiom(ab[0], ab[1])), Set.of(), null));
        }
        return out;
    }

    /** Prédictions valides : individu de type Etudiant, sans prédiction confirmée ni type disjoint de la classe prédite. */
    static List<Item> validPredictions(Hierarchy h, Facts facts, Map<OWLNamedIndividual, OWLClass> predictions, Random rng, int n) {
        List<OWLClass> targets = sorted(h.classes).stream().filter(G2H2bBank::isPrediction).toList();
        if (targets.isEmpty()) {
            return List.of();
        }
        OWLClass student = DF.getOWLClass(IRI.create(targets.get(0).getIRI().getNamespace() + "Etudiant"));
        List<OWLNamedIndividual> pool = facts.types.keySet().stream().filter(x -> facts.types(x).contains(student)
                && !predictions.containsKey(x)).toList();
        List<Item> out = new ArrayList<>();
        int k = 0;
        for (OWLNamedIndividual x : draw(pool, rng, Integer.MAX_VALUE)) {
            if (out.size() >= n) {
                break;
            }
            OWLClass c = targets.get(k % targets.size());
            if (facts.anyTypeDisjoint(h, x, c)) {
                continue;
            }
            out.add(new Item("V-prediction-" + (++k), Sort.VALID, "prédiction", Family.LOGICAL, Level.ABOX,
                    Set.of(DF.getOWLClassAssertionAxiom(c, x)), Set.of(), null));
        }
        return out;
    }

    /** Cardinalités valides : (C, p) dont chaque instance de C a au plus une valeur de p dans A_{t+1}, au moins une instance. */
    static List<Item> validCardinalities(Hierarchy h, Facts facts, Random rng, int n) {
        Set<OWLObjectProperty> properties = new java.util.TreeSet<>();
        facts.values.values().forEach(m -> properties.addAll(m.keySet()));
        List<Object[]> pool = new ArrayList<>();
        for (OWLClass c : sorted(h.classes)) {
            List<OWLNamedIndividual> xs = facts.instances(c);
            if (xs.isEmpty()) {
                continue;
            }
            for (OWLObjectProperty p : properties) {
                if (h.multiValued.contains(p)) {
                    continue; // une super-classe impose deux valeurs de p : la cardinalité 1 serait fausse
                }
                boolean atMostOne = true;
                boolean some = false;
                for (OWLNamedIndividual x : xs) {
                    int m = facts.values.getOrDefault(x, Map.of()).getOrDefault(p, Set.of()).size();
                    atMostOne &= m <= 1;
                    some |= m == 1;
                }
                if (atMostOne && some) {
                    pool.add(new Object[] {c, p});
                }
            }
        }
        List<Item> out = new ArrayList<>();
        int k = 0;
        for (Object[] cp : draw(pool, rng, n)) {
            OWLAxiom ax = DF.getOWLSubClassOfAxiom((OWLClass) cp[0], DF.getOWLObjectMaxCardinality(1, (OWLObjectProperty) cp[1]));
            out.add(new Item("V-cardinalite-" + (++k), Sort.VALID, "cardinalité", Family.STRUCTURAL, Level.STRUCTURE, Set.of(ax),
                    Set.of(), null));
        }
        return out;
    }

    /** Effectifs des réservoirs : utile au rapport (une sorte en deçà de sa taille le dit). */
    static Map<String, Long> counts(List<Item> items) {
        return items.stream().collect(Collectors.groupingBy(i -> i.sort().name(), TreeMap::new, Collectors.counting()));
    }

    static <T> Map<String, T> index(List<Item> items, Function<Item, T> f) {
        Map<String, T> out = new LinkedHashMap<>();
        items.forEach(i -> out.put(i.id(), f.apply(i)));
        return out;
    }
}
