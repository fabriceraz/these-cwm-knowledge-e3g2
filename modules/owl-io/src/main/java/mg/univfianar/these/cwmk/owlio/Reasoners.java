package mg.univfianar.these.cwmk.owlio;

import openllet.owlapi.OpenlletReasonerFactory;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;

import java.util.List;

/**
 * Raisonneurs OWL 2 DL utilisés comme oracles (écart D-45) : HermiT, raisonneur de référence des
 * expériences, et Openllet (successeur de Pellet), second raisonneur pour croiser les verdicts.
 */
public final class Reasoners {

    /** Raisonneur nommé (nom et version consignés dans les résultats). */
    public record Named(String name, OWLReasonerFactory factory) {
    }

    public static final Named HERMIT = new Named("HermiT 1.4.5.519", new ReasonerFactory());
    public static final Named OPENLLET = new Named("Openllet 2.6.5", OpenlletReasonerFactory.getInstance());

    private Reasoners() {
    }

    public static List<Named> all() {
        return List.of(HERMIT, OPENLLET);
    }
}
