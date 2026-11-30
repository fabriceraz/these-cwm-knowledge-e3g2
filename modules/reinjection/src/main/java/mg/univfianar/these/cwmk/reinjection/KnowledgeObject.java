package mg.univfianar.these.cwmk.reinjection;

import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Objet de connaissance acquise k = ⟨c, π, m, ℓ, σ⟩ (définition 5.2), vu par le service de réinjection. Le contenu
 * logique fait foi sous forme OWL ; l'objet est représenté dans le référentiel par une AcquiredKnowledge
 * ({@link #unit()}), ses axiomes par des objets du paquetage DL ({@link #axiomObjects()}) et, s'il est statistique,
 * par un StatisticalDescriptor.
 */
public final class KnowledgeObject {

    private final String id;
    private final String strategy;
    private final Family family;
    private final Level level;
    private final Set<OWLAxiom> content;
    private Statistic statistic;
    private double quality;
    private Status status = Status.TENTATIVE;
    private final int firstCycle;
    private final Set<String> background;
    private final Set<OWLAxiom> loadConstraints;
    /** Cycles de production ou de réobservation indépendante (définition 5.4, n_t). */
    private final TreeSet<Integer> observations = new TreeSet<>();
    /** Objets acquis en conflit (justification d'un échec de (V1)), signalés (définition 5.5). */
    private final Set<String> conflicting = new HashSet<>();
    private final EObject unit;
    private final List<EObject> axiomObjects;
    private final EObject descriptor;
    private final Proposal proposal;

    KnowledgeObject(Candidate c, int cycle, EObject unit, List<EObject> axiomObjects, EObject descriptor) {
        this.id = c.id();
        this.strategy = c.strategy();
        this.family = c.family();
        this.level = c.level();
        this.content = Set.copyOf(c.content());
        this.statistic = c.statistic();
        this.quality = c.quality();
        this.firstCycle = cycle;
        this.background = Set.copyOf(c.background());
        this.loadConstraints = Set.copyOf(c.loadConstraints());
        this.unit = unit;
        this.axiomObjects = List.copyOf(axiomObjects);
        this.descriptor = descriptor;
        this.proposal = c.proposal();
        observations.add(cycle);
    }

    public String id() {
        return id;
    }

    public String strategy() {
        return strategy;
    }

    public Family family() {
        return family;
    }

    public Level level() {
        return level;
    }

    public Set<OWLAxiom> content() {
        return content;
    }

    public Statistic statistic() {
        return statistic;
    }

    public double quality() {
        return quality;
    }

    public Status status() {
        return status;
    }

    public int firstCycle() {
        return firstCycle;
    }

    public Set<String> background() {
        return background;
    }

    public Set<OWLAxiom> loadConstraints() {
        return loadConstraints;
    }

    public Set<String> conflicting() {
        return conflicting;
    }

    public EObject unit() {
        return unit;
    }

    public List<EObject> axiomObjects() {
        return axiomObjects;
    }

    public EObject descriptor() {
        return descriptor;
    }

    public Proposal proposal() {
        return proposal;
    }

    public boolean isStatistical() {
        return statistic != null;
    }

    public int lastObservation() {
        return observations.last();
    }

    public boolean observedAt(int cycle) {
        return observations.contains(cycle);
    }

    /** n_t(k) : cycles consécutifs, jusqu'à t inclus, de production ou de réobservation indépendante. */
    public int stability(int t) {
        int n = 0;
        while (observations.contains(t - n)) {
            n++;
        }
        return n;
    }

    void observe(int cycle, double newQuality, Statistic newStatistic) {
        observations.add(cycle);
        // La qualité est mise à jour à chaque réobservation, avec les mesures du dernier cycle (définition 5.4).
        quality = newQuality;
        if (newStatistic != null) {
            statistic = newStatistic;
        }
    }

    void status(Status s) {
        status = s;
    }

    @Override
    public String toString() {
        return id + "[" + status.literal() + "]";
    }
}
