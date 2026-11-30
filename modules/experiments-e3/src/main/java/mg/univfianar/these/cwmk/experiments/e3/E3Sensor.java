package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Capteur ontologique de la phase 0 (définition 6.5) : une réalisation de O^e ∪ A^e_t par HermiT, puis, pour chaque
 * concept cible C de classe de référence E, π^e_t(C) = |C ∩ E| / max(1, |E|), et la nouveauté ν_t(E), part des instances
 * de E qui ne sont instances d'aucun sous-concept nommé strict de E. Concepts cibles et classes de référence par défaut
 * de spec/scenarios-derive.md ; la classe de référence de EvaluationEchouee est Evaluation, celles de Module et de
 * Programme sont eux-mêmes (proportion constante) : précision à faire valider (écart D3 envisagé). Essai à blanc
 * seulement : le capteur du contrôleur sera écrit dans le module governance (prompt 2).
 */
final class E3Sensor {

    /** Concept cible → classe de référence. */
    static final Map<String, String> TARGETS = targets();

    private static Map<String, String> targets() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("EtudiantASuivre", "Etudiant");
        m.put("EtudiantActif", "Etudiant");
        m.put("EvaluationEchouee", "Evaluation");
        m.put("EnAbandon", "Etudiant");
        m.put("Diplome", "Etudiant");
        m.put("Module", "Module");
        m.put("Programme", "Programme");
        return m;
    }

    static final List<String> NOVELTY = List.of("Etudiant");

    record Reading(Map<String, Double> proportions, Map<String, Double> novelty, Map<String, Integer> counts,
                   double seconds, boolean consistent) {

        Map<String, Object> describe() {
            return RunMetadata.ordered("proportions", proportions, "novelty", novelty, "counts", counts, "seconds", seconds,
                    "consistent", consistent);
        }
    }

    private long realizations;
    /** Lot O : concepts cibles de la génération 2 absents d'E3 ; classe de référence Etudiant. */
    private final List<String> extraTargets;

    E3Sensor() {
        this(List.of());
    }

    E3Sensor(List<String> extraTargets) {
        this.extraTargets = List.copyOf(extraTargets);
    }

    long realizations() {
        return realizations;
    }

    Reading read(Set<OWLAxiom> expert, Set<OWLAxiom> abox) throws Exception {
        long t0 = System.nanoTime();
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        Set<OWLAxiom> all = new HashSet<>(expert);
        all.addAll(abox);
        OWLOntology o = m.createOntology(all, IRI.create("urn:e3:capteur"));
        OWLReasoner r = new ReasonerFactory().createReasoner(o);
        realizations++;
        try {
            Map<String, Double> proportions = new LinkedHashMap<>();
            Map<String, Integer> counts = new LinkedHashMap<>();
            Map<String, Double> novelty = new LinkedHashMap<>();
            if (!r.isConsistent()) {
                return new Reading(proportions, novelty, counts, (System.nanoTime() - t0) / 1e9, false);
            }
            Map<String, Set<OWLNamedIndividual>> instances = new LinkedHashMap<>();
            Map<String, String> targets = new LinkedHashMap<>(TARGETS);
            extraTargets.forEach(c -> targets.put(c, "Etudiant"));
            Set<String> classes = new java.util.LinkedHashSet<>(targets.keySet());
            classes.addAll(targets.values());
            for (String c : classes) {
                instances.put(c, r.getInstances(Vocabulary.cls(c), false).entities().collect(Collectors.toSet()));
                counts.put(c, instances.get(c).size());
            }
            for (Map.Entry<String, String> e : targets.entrySet()) {
                Set<OWLNamedIndividual> ref = instances.get(e.getValue());
                long in = instances.get(e.getKey()).stream().filter(ref::contains).count();
                proportions.put(e.getKey(), (double) in / Math.max(1, ref.size()));
            }
            for (String e : NOVELTY) {
                OWLClass ref = Vocabulary.cls(e);
                Set<OWLNamedIndividual> covered = new HashSet<>();
                for (OWLClass sub : r.getSubClasses(ref, false).entities().filter(x -> !x.isOWLNothing()).toList()) {
                    r.getInstances(sub, false).entities().forEach(covered::add);
                }
                Set<OWLNamedIndividual> refs = r.getInstances(ref, false).entities().collect(Collectors.toSet());
                long fresh = refs.stream().filter(i -> !covered.contains(i)).count();
                novelty.put(e, (double) fresh / Math.max(1, refs.size()));
            }
            return new Reading(proportions, novelty, counts, (System.nanoTime() - t0) / 1e9, true);
        } finally {
            r.dispose();
        }
    }
}
