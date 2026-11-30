package mg.univfianar.these.cwmk.governance;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Ce que le contrôleur observe d'une stratégie exécutée au cycle t (section 6.2.4), lu dans les traces de la
 * réinjection : nombre de candidats |C|, candidats en conflit avec la norme |Γ|, classes d'équivalence (∼) et
 * concepts cibles des candidats retenus R, coût cost(s, t). Rien n'y dépend de θ ni du statut final des candidats
 * (proposition 6.3 (iii)).
 *
 * <p>{@code coherenceProfile} et {@code stabilityProfile} ne servent qu'à rejouer les profils hypothétiques de la
 * section 6.6 (E3.2) : ils remplacent alors le calcul des équations 6.2 et 6.4.
 */
public record Observation(int candidates, int conflicts, Set<String> retainedClasses, Set<String> retainedConcepts,
                          double cost, Double coherenceProfile, Double stabilityProfile, double meanQuality) {

    /** Sans qualité moyenne (0) : contrôleur ontologique, qui ne la lit pas. */
    public Observation(int candidates, int conflicts, Set<String> retainedClasses, Set<String> retainedConcepts,
                       double cost, Double coherenceProfile, Double stabilityProfile) {
        this(candidates, conflicts, retainedClasses, retainedConcepts, cost, coherenceProfile, stabilityProfile, 0.0);
    }

    public Observation {
        retainedClasses = Set.copyOf(retainedClasses);
        retainedConcepts = Set.copyOf(retainedConcepts);
        if (candidates < 0 || conflicts < 0 || conflicts > candidates || cost < 0) {
            throw new IllegalArgumentException("invalid observation");
        }
    }

    /** Décision de réinjection sur un candidat de la stratégie (section 6.2.4) : seuls ces champs comptent. */
    public record CandidateRecord(String candidate, boolean normConflict, double quality, String equivalenceClass,
                                  Set<String> targetConcepts) {
        public CandidateRecord {
            Objects.requireNonNull(equivalenceClass, "equivalenceClass must not be null");
            targetConcepts = Set.copyOf(targetConcepts);
        }
    }

    /**
     * Enregistrement d'un candidat à partir de sa décision de réinjection (code DecisionReason) : il est en conflit avec
     * la norme s'il est rejeté pour (V1e) ou (V2) ({@code domainConflict}, {@code dataConflict}), ou s'il réobserve un
     * objet rejeté pour cette raison. Le statut, qui dépend de θ, n'est pas lu (proposition 6.3 (iii)).
     */
    public static CandidateRecord fromDecision(String candidate, String reason, boolean reobservesNormRejected,
                                               double quality, String equivalenceClass, Set<String> concepts) {
        boolean conflict = "domainConflict".equals(reason) || "dataConflict".equals(reason) || reobservesNormRejected;
        return new CandidateRecord(candidate, conflict, quality, equivalenceClass, concepts);
    }

    /**
     * Observation tirée des décisions d'un cycle : Γ = candidats rejetés pour (V1e) ou (V2), ou réobservant un objet
     * rejeté pour cette raison ({@code normConflict}) ; R = candidats hors Γ de qualité ≥ q_min.
     */
    public static Observation fromRecords(List<CandidateRecord> records, double qMin, double cost) {
        return fromRecords(records, r -> qMin, cost);
    }

    /** Lot Q (C6-5) : q_min propre à la famille de chaque candidat. */
    public static Observation fromRecords(List<CandidateRecord> records, java.util.function.ToDoubleFunction<CandidateRecord> qMin,
                                          double cost) {
        int conflicts = 0;
        double quality = 0;
        Set<String> classes = new LinkedHashSet<>();
        Set<String> concepts = new LinkedHashSet<>();
        for (CandidateRecord r : records) {
            quality += r.quality();
            if (r.normConflict()) {
                conflicts++;
            } else if (r.quality() >= qMin.applyAsDouble(r)) {
                classes.add(r.equivalenceClass());
                concepts.addAll(r.targetConcepts());
            }
        }
        return new Observation(records.size(), conflicts, classes, concepts, cost, null, null,
                records.isEmpty() ? 0.0 : quality / records.size());
    }

    /** Profil hypothétique (section 6.6, E3.2) : cohérence et stabilité données, concepts couverts, coût. */
    public static Observation profile(double coherence, double stability, Set<String> concepts, double cost) {
        return new Observation(0, 0, Set.of(), concepts, cost, coherence, stability);
    }
}
