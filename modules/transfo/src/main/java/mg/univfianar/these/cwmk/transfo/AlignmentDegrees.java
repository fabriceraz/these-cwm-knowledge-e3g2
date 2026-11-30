package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Degré d'alignement d'une correspondance « décrit » par rapport à la connaissance explicite Oe
 * (section 4.3.2), calculé par HermiT pour l'axiome visé α :
 * {@code aligned} si Oe ⊨ α ; {@code conflict} si Oe ∪ {α} est incohérente ou rend insatisfiable un
 * concept satisfiable dans Oe ; {@code compatible} sinon. Chaque axiome est jugé isolément.
 * Une correspondance « décrit » vers un concept (règle N1, D-24) reste {@code unchecked}.
 */
public final class AlignmentDegrees {

    /** Verdict pour une correspondance, avec les concepts devenus insatisfiables en cas de conflit. */
    public record Verdict(EObject correspondence, String axiom, String degree, List<String> newlyUnsatisfiable) {
    }

    private final OWLOntology explicitKnowledge;
    private final OWLReasonerFactory reasoner;
    private final boolean record;

    public AlignmentDegrees(OWLOntology explicitKnowledge) {
        this(explicitKnowledge, new ReasonerFactory(), true);
    }

    /**
     * @param reasoner raisonneur utilisé (HermiT par défaut ; Openllet pour le croisement, D-45)
     * @param record   enregistre le degré sur la correspondance (faux pour un second avis)
     */
    public AlignmentDegrees(OWLOntology explicitKnowledge, OWLReasonerFactory reasoner, boolean record) {
        this.explicitKnowledge = Objects.requireNonNull(explicitKnowledge, "explicitKnowledge must not be null");
        this.reasoner = Objects.requireNonNull(reasoner, "reasoner must not be null");
        this.record = record;
    }

    /** Calcule et enregistre (attribut {@code alignment}) le degré de chaque correspondance « décrit » de {@code ctx}. */
    public Map<EObject, Verdict> apply(TransfoContext ctx) throws OWLOntologyCreationException {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        KnowledgeToOwl toOwl = new KnowledgeToOwl(manager);
        OWLReasoner base = reasoner.createReasoner(explicitKnowledge);
        Set<OWLClass> unsatBefore = base.getUnsatisfiableClasses().getEntitiesMinusBottom();
        Map<EObject, Verdict> verdicts = new LinkedHashMap<>();
        try {
            for (EObject c : ctx.correspondences()) {
                if (!c.eClass().getName().equals("DescriptionCorrespondence")) {
                    continue;
                }
                EObject target = (EObject) CwmObjects.get(c, "target");
                if (target.eClass().getEAllSuperTypes().stream().noneMatch(s -> s.getName().equals("Axiom"))) {
                    verdicts.put(c, new Verdict(c, "", "unchecked", List.of()));
                    continue;
                }
                OWLAxiom alpha = toOwl.toAxiom(target);
                String degree;
                List<String> unsat = List.of();
                if (base.isEntailed(alpha)) {
                    degree = "aligned";
                } else {
                    OWLOntology extended = manager.createOntology(explicitKnowledge.axioms());
                    manager.addAxiom(extended, alpha);
                    OWLReasoner r = reasoner.createReasoner(extended);
                    try {
                        if (!r.isConsistent()) {
                            degree = "conflict";
                            unsat = List.of("(ontologie incohérente)");
                        } else {
                            Set<OWLClass> after = r.getUnsatisfiableClasses().getEntitiesMinusBottom();
                            after.removeAll(unsatBefore);
                            degree = after.isEmpty() ? "compatible" : "conflict";
                            unsat = after.stream().map(x -> x.getIRI().toString())
                                    .collect(Collectors.toCollection(TreeSet::new)).stream().toList();
                        }
                    } finally {
                        r.dispose();
                        manager.removeOntology(extended);
                    }
                }
                if (record) {
                    CwmObjects.setEnum(c, "alignment", degree);
                }
                verdicts.put(c, new Verdict(c, alpha.toString(), degree, unsat));
            }
        } finally {
            base.dispose();
        }
        return verdicts;
    }
}
