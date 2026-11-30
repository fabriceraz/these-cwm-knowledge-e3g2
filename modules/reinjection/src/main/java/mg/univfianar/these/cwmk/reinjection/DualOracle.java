package mg.univfianar.these.cwmk.reinjection;

import mg.univfianar.these.cwmk.owlio.Reasoners;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Oracle logique des tests de la définition 5.4 : HermiT et Openllet interrogés sur chaque question (leçon d'E1,
 * D-45 et D-46). Règle de décision, prudente pour la sûreté : une ontologie n'est déclarée cohérente que si les deux
 * raisonneurs le disent ; un concept est insatisfiable si l'un des deux le dit ; un axiome n'est impliqué que si les
 * deux le disent. Toute divergence est comptée à part ({@link #disagreements()}).
 *
 * <p>Les analyses sont mises en cache par ensemble d'axiomes ; un oracle sert à un scénario.
 */
public final class DualOracle {

    /** Cohérence et concepts nommés insatisfiables d'un ensemble d'axiomes. */
    public record Analysis(boolean consistent, Set<OWLClass> unsatisfiable, boolean disagreement) {
    }

    /** Réponse booléenne et divergence éventuelle des deux raisonneurs. */
    public record Answer(boolean value, boolean disagreement) {
    }

    private static final int CACHE = 4096;
    /** Taille au-delà de laquelle une base est traitée sans classification (ABox induite, E2.4) : voir justification. */
    static final int LARGE = 2000;

    private final OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
    private final OWLDataFactory df = manager.getOWLDataFactory();
    private final Map<Set<OWLAxiom>, Analysis> analyses = lru();
    private final Map<List<Object>, Answer> entailments = lru();
    private final Map<Set<OWLAxiom>, Answer> consistency = lru();
    private final List<String> disagreements = new ArrayList<>();
    private final Map<Integer, long[]> consistencyByReasoner = new java.util.TreeMap<>();
    private static final long OPENLLET_TIMEOUT_MS = Long.getLong("oracle.openlletTimeoutMs", 0);
    /** D5-18 : HermiT seul ({@code oracle.single=true}) ; la réponse d'Openllet est alors réputée égale à celle de HermiT. */
    static final boolean SINGLE = Boolean.getBoolean("oracle.single");
    private long openlletTimeouts;
    private long reasonerCalls;
    private long reasonerNanos;
    private long justificationNanos;
    private long justifications;
    private long justificationCalls;

    private static <K, V> Map<K, V> lru() {
        return new LinkedHashMap<>(256, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > CACHE;
            }
        };
    }

    /** Raisonneurs interrogés : HermiT et Openllet, ou HermiT seul sous D5-18. */
    private static List<Reasoners.Named> reasoners() {
        return SINGLE ? List.of(Reasoners.HERMIT) : Reasoners.all();
    }

    /** Tests de cohérence par raisonneur (0 HermiT, 1 Openllet) : {nombre, ns cumulées, ns maximum}. Mesure seulement. */
    public Map<Integer, long[]> consistencyByReasoner() {
        return consistencyByReasoner;
    }

    /** Tests de cohérence où Openllet n'a pas conclu dans le temps imparti (D5-14). */
    public long openlletTimeouts() {
        return openlletTimeouts;
    }

    public OWLDataFactory dataFactory() {
        return df;
    }

    public List<String> disagreements() {
        return disagreements;
    }

    public long reasonerCalls() {
        return reasonerCalls;
    }

    public double reasonerSeconds() {
        return reasonerNanos / 1e9;
    }

    /** ϱ : justifications demandées (proposition 6.8, E3.7). */
    public long justifications() {
        return justifications;
    }

    /** Appels au raisonneur faits pendant les justifications (HermiT seul) ; les autres font deux appels par test. */
    public long justificationCalls() {
        return justificationCalls;
    }

    public double justificationSeconds() {
        return justificationNanos / 1e9;
    }

    /** Cohérence et concepts nommés insatisfiables (hors owl:Nothing) de {@code axioms}. */
    public Analysis analyse(Collection<OWLAxiom> axioms) {
        Set<OWLAxiom> key = Set.copyOf(axioms);
        Analysis cached = analyses.get(key);
        if (cached != null) {
            return cached;
        }
        boolean[] consistent = new boolean[2];
        List<Set<OWLClass>> unsat = new ArrayList<>();
        withOntology(key, o -> {
            int i = 0;
            for (Reasoners.Named r : reasoners()) {
                long t0 = System.nanoTime();
                OWLReasoner reasoner = r.factory().createReasoner(o);
                try {
                    consistent[i] = reasoner.isConsistent();
                    unsat.add(consistent[i] ? new HashSet<>(reasoner.getUnsatisfiableClasses().getEntitiesMinusBottom())
                            : Set.of());
                } finally {
                    reasoner.dispose();
                    reasonerCalls++;
                    reasonerNanos += System.nanoTime() - t0;
                }
                i++;
            }
        });
        if (SINGLE) {
            consistent[1] = consistent[0];
            unsat.add(unsat.get(0));
        }
        boolean disagree = consistent[0] != consistent[1]
                || (consistent[0] && consistent[1] && !unsat.get(0).equals(unsat.get(1)));
        Set<OWLClass> union = new HashSet<>(unsat.get(0));
        union.addAll(unsat.get(1));
        Analysis a = new Analysis(consistent[0] && consistent[1], Set.copyOf(union), disagree);
        if (disagree) {
            disagreements.add("analyse : cohérence HermiT=" + consistent[0] + " Openllet=" + consistent[1]
                    + " ; insatisfiables HermiT=" + unsat.get(0).size() + " Openllet=" + unsat.get(1).size());
        }
        analyses.put(key, a);
        return a;
    }

    /**
     * « O′ est compatible avec c » (définition 5.4) : O′ ∪ c est cohérente et tout concept nommé satisfiable dans
     * O′ le reste dans O′ ∪ c (un nom absent de O′ y est satisfiable).
     */
    public Answer compatible(Collection<OWLAxiom> base, Collection<OWLAxiom> c) {
        Analysis before = analyse(base);
        Set<OWLAxiom> union = new HashSet<>(base);
        union.addAll(c);
        Analysis after = analyse(union);
        boolean ok = after.consistent() && before.unsatisfiable().containsAll(after.unsatisfiable());
        return new Answer(ok, before.disagreement() || after.disagreement());
    }

    /** Concepts nommés satisfiables dans {@code base} et insatisfiables dans {@code base} ∪ {@code c}. */
    public Set<OWLClass> newlyUnsatisfiable(Collection<OWLAxiom> base, Collection<OWLAxiom> c) {
        Set<OWLAxiom> union = new HashSet<>(base);
        union.addAll(c);
        Set<OWLClass> out = new HashSet<>(analyse(union).unsatisfiable());
        out.removeAll(analyse(base).unsatisfiable());
        return out;
    }

    /** Cohérence de {@code axioms}. */
    public Answer consistent(Collection<OWLAxiom> axioms) {
        Analysis a = analyse(axioms);
        return new Answer(a.consistent(), a.disagreement());
    }

    /**
     * Cohérence seule, sans calcul des concepts insatisfiables : pour (V2), où la base contient l'ABox induite des
     * données et où la classification coûterait un test de satisfiabilité par concept en présence de toute l'ABox.
     * Réutilise une analyse complète déjà en cache.
     */
    public Answer consistentOnly(Collection<OWLAxiom> axioms) {
        Set<OWLAxiom> key = Set.copyOf(axioms);
        Analysis cached = analyses.get(key);
        if (cached != null) {
            return new Answer(cached.consistent(), cached.disagreement());
        }
        Answer known = consistency.get(key);
        if (known != null) {
            return known;
        }
        boolean[] consistent = new boolean[2];
        withOntology(key, o -> {
            int i = 0;
            for (Reasoners.Named r : reasoners()) {
                long t0 = System.nanoTime();
                // Génération 2 (D5-14) : Openllet borné sur la cohérence avec l'ABox ; au-delà, seul HermiT répond, et c'est compté.
                OWLReasoner reasoner = i == 1 && OPENLLET_TIMEOUT_MS > 0
                        ? r.factory().createReasoner(o, new org.semanticweb.owlapi.reasoner.SimpleConfiguration(OPENLLET_TIMEOUT_MS))
                        : r.factory().createReasoner(o);
                try {
                    consistent[i] = reasoner.isConsistent();
                } catch (org.semanticweb.owlapi.reasoner.TimeOutException | org.semanticweb.owlapi.reasoner.ReasonerInterruptedException e) {
                    consistent[i] = consistent[0];
                    openlletTimeouts++;
                } finally {
                    reasoner.dispose();
                    reasonerCalls++;
                    long elapsed = System.nanoTime() - t0;
                    reasonerNanos += elapsed;
                    long[] by = consistencyByReasoner.computeIfAbsent(i, x -> new long[3]);
                    by[0]++;
                    by[1] += elapsed;
                    by[2] = Math.max(by[2], elapsed);
                }
                i++;
            }
        });
        if (SINGLE) {
            consistent[1] = consistent[0];
        }
        boolean disagree = consistent[0] != consistent[1];
        if (disagree) {
            disagreements.add("cohérence : HermiT=" + consistent[0] + " Openllet=" + consistent[1]);
        }
        Answer a = new Answer(consistent[0] && consistent[1], disagree);
        consistency.put(key, a);
        return a;
    }

    /** {@code base} ⊨ chaque axiome logique de {@code axioms} (les deux raisonneurs doivent l'affirmer). */
    public Answer entailsAll(Collection<OWLAxiom> base, Collection<OWLAxiom> axioms) {
        boolean all = true;
        boolean disagree = false;
        for (OWLAxiom ax : axioms) {
            if (!ax.isLogicalAxiom()) {
                continue;
            }
            Answer a = entails(base, ax);
            all &= a.value();
            disagree |= a.disagreement();
            if (!all) {
                break;
            }
        }
        return new Answer(all, disagree);
    }

    private Answer entails(Collection<OWLAxiom> base, OWLAxiom ax) {
        Set<OWLAxiom> key = Set.copyOf(base);
        if (key.contains(ax)) {
            return new Answer(true, false);
        }
        List<Object> cacheKey = List.of(key, ax);
        Answer cached = entailments.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        boolean[] entailed = new boolean[2];
        withOntology(key, o -> {
            int i = 0;
            for (Reasoners.Named r : reasoners()) {
                long t0 = System.nanoTime();
                OWLReasoner reasoner = r.factory().createReasoner(o);
                try {
                    // Une ontologie incohérente implique tout.
                    entailed[i] = !reasoner.isConsistent() || (reasoner.isEntailmentCheckingSupported(ax.getAxiomType())
                            && reasoner.isEntailed(ax));
                } finally {
                    reasoner.dispose();
                    reasonerCalls++;
                    reasonerNanos += System.nanoTime() - t0;
                }
                i++;
            }
        });
        if (SINGLE) {
            entailed[1] = entailed[0];
        }
        boolean disagree = entailed[0] != entailed[1];
        if (disagree) {
            disagreements.add("implication de " + ax + " : HermiT=" + entailed[0] + " Openllet=" + entailed[1]);
        }
        Answer a = new Answer(entailed[0] && entailed[1], disagree);
        entailments.put(cacheKey, a);
        return a;
    }

    /**
     * Une justification de l'incohérence de {@code axioms} ou, si elles sont cohérentes, de l'insatisfiabilité du
     * premier concept de {@code newlyUnsatisfiable} (ordre des IRI) : ensemble minimal (pour l'inclusion) d'axiomes
     * qui suffit à produire le défaut. Calcul boîte noire par contraction (Kalyanpur et al., 2007) : les axiomes sont
     * retirés un à un, dans un ordre fixe, tant que le défaut subsiste ; le résultat est donc reproductible. HermiT
     * sert d'oracle de la contraction (le générateur d'owlexplanation interroge HermiT sur des sous-ensembles
     * incohérents, ce que HermiT refuse). Liste vide s'il n'y a pas de défaut.
     */
    public List<OWLAxiom> justification(Collection<OWLAxiom> axioms, Set<OWLClass> newlyUnsatisfiable) {
        long t0 = System.nanoTime();
        long c0 = reasonerCalls;
        justifications++;
        try {
            boolean large = axioms.size() > LARGE;
            Analysis a = large ? new Analysis(consistentOnly(axioms).value(), Set.of(), false) : analyse(axioms);
            java.util.function.Predicate<Set<OWLAxiom>> defect;
            if (!a.consistent()) {
                defect = set -> !hermitConsistent(set);
            } else if (!newlyUnsatisfiable.isEmpty()) {
                OWLClass target = new TreeSet<>(newlyUnsatisfiable).first();
                defect = set -> hermitConsistent(set) && !hermitSatisfiable(set, target);
            } else {
                return List.of();
            }
            List<OWLAxiom> ordered = new ArrayList<>(new TreeSet<>(axioms));
            Set<OWLAxiom> kept = new LinkedHashSet<>(ordered);
            if (!defect.test(kept)) {
                return List.of(); // le défaut n'est vu que par Openllet : pas de justification HermiT
            }
            if (large) {
                return new ArrayList<>(new TreeSet<>(quickXplain(Set.of(), false, ordered, defect)));
            }
            for (OWLAxiom ax : ordered) {
                kept.remove(ax);
                if (!defect.test(kept)) {
                    kept.add(ax);
                }
            }
            return new ArrayList<>(new TreeSet<>(kept));
        } finally {
            justificationCalls += reasonerCalls - c0;
            justificationNanos += System.nanoTime() - t0;
        }
    }

    /**
     * QuickXplain (Junker, 2004) : sous-ensemble minimal X de {@code c} tel que {@code base} ∪ X présente le défaut,
     * en O(|X| log |c|) tests ; pour les bases qui contiennent une ABox induite (au-delà de {@link #LARGE} axiomes),
     * où la contraction linéaire demanderait un test par axiome. Ordre de {@code c} déterministe.
     */
    private List<OWLAxiom> quickXplain(Set<OWLAxiom> base, boolean delta, List<OWLAxiom> c,
                                       java.util.function.Predicate<Set<OWLAxiom>> defect) {
        if (delta && defect.test(base)) {
            return List.of();
        }
        if (c.size() == 1) {
            return c;
        }
        List<OWLAxiom> c1 = c.subList(0, c.size() / 2);
        List<OWLAxiom> c2 = c.subList(c.size() / 2, c.size());
        Set<OWLAxiom> b1 = new LinkedHashSet<>(base);
        b1.addAll(c1);
        List<OWLAxiom> x2 = quickXplain(b1, !c1.isEmpty(), c2, defect);
        Set<OWLAxiom> b2 = new LinkedHashSet<>(base);
        b2.addAll(x2);
        List<OWLAxiom> x1 = quickXplain(b2, !x2.isEmpty(), c1, defect);
        List<OWLAxiom> out = new ArrayList<>(x1);
        out.addAll(x2);
        return out;
    }

    private boolean hermitConsistent(Set<OWLAxiom> axioms) {
        boolean[] out = new boolean[1];
        withOntology(Set.copyOf(axioms), o -> {
            long t0 = System.nanoTime();
            OWLReasoner r = Reasoners.HERMIT.factory().createReasoner(o);
            try {
                out[0] = r.isConsistent();
            } finally {
                r.dispose();
                reasonerCalls++;
                reasonerNanos += System.nanoTime() - t0;
            }
        });
        return out[0];
    }

    private boolean hermitSatisfiable(Set<OWLAxiom> axioms, OWLClass c) {
        boolean[] out = new boolean[1];
        withOntology(Set.copyOf(axioms), o -> {
            long t0 = System.nanoTime();
            OWLReasoner r = Reasoners.HERMIT.factory().createReasoner(o);
            try {
                out[0] = r.isSatisfiable(c);
            } finally {
                r.dispose();
                reasonerCalls++;
                reasonerNanos += System.nanoTime() - t0;
            }
        });
        return out[0];
    }

    private void withOntology(Set<OWLAxiom> axioms, java.util.function.Consumer<OWLOntology> body) {
        OWLOntology o;
        try {
            o = manager.createOntology(axioms);
        } catch (OWLOntologyCreationException e) {
            throw new IllegalStateException(e);
        }
        try {
            body.accept(o);
        } finally {
            manager.removeOntology(o);
        }
    }
}
