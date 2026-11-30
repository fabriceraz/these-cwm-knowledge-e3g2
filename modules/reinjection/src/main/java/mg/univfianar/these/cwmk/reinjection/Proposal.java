package mg.univfianar.these.cwmk.reinjection;

import org.eclipse.emf.ecore.EObject;

/**
 * Correspondance candidate (famille « correspondance », section 5.1.2 ; stratégie s5) : un élément du CWM et le
 * symbole de l'ontologie qu'il réalise ou décrit. Confirmée, elle devient une correspondance μ du référentiel.
 *
 * @param kind « Realization » ou « Description » (métaclasses Mapping::RealizationCorrespondence, …)
 */
public record Proposal(EObject source, String targetIri, String kind) {

    public Proposal {
        if (!kind.equals("Realization") && !kind.equals("Description")) {
            throw new IllegalArgumentException("kind : Realization ou Description");
        }
    }
}
