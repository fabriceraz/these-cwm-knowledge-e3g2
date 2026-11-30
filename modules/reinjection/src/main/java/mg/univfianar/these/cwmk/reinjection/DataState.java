package mg.univfianar.these.cwmk.reinjection;

import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.Set;

/**
 * État des données D_t d'un cycle, tel que le voit la réinjection : l'ABox induite A_{D_t} (équation 4.1 corrigée,
 * D-37), pour le test (V2), et la proportion de lignes refusées par les structures issues d'un objet confirmé
 * (attribut {@code violations} des correspondances « contraint »), pour la réévaluation de l'algorithme 1.
 */
public interface DataState {

    Set<OWLAxiom> abox();

    /** Proportion de lignes refusées, sur la fenêtre w, par les structures issues de {@code k} ; 0 par défaut. */
    default double refusedRatio(KnowledgeObject k) {
        return 0;
    }

    static DataState of(Set<OWLAxiom> abox) {
        Set<OWLAxiom> copy = Set.copyOf(abox);
        return () -> copy;
    }
}
