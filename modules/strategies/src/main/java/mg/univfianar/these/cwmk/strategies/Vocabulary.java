package mg.univfianar.these.cwmk.strategies;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.reinjection.Repository;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vocabulaire du cas d'étude (spec/ontologie-cas-etude.ofn, spec/oulad-mapping.md) et lectures du référentiel
 * communes aux stratégies.
 */
public final class Vocabulary {

    public static final String EDU = "http://fianarantsoa.mg/these/education#";
    /** Symboles appris par s1 (items discrétisés) : espace propre, aucun n'est déclaré d'avance. */
    public static final String LEARNED = "http://fianarantsoa.mg/these/appris#";
    /** Individus de l'ABox induite : une inscription (module, présentation, étudiant) par individu (D-37). */
    public static final String INDIVIDUAL = "http://fianarantsoa.mg/these/oulad/individu#";

    static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private Vocabulary() {
    }

    public static OWLClass cls(String local) {
        return DF.getOWLClass(IRI.create(EDU + local));
    }

    public static OWLObjectProperty objectProperty(String local) {
        return DF.getOWLObjectProperty(IRI.create(EDU + local));
    }

    /** Individu d'une inscription. */
    public static OWLNamedIndividual inscription(String module, String presentation, int student) {
        return DF.getOWLNamedIndividual(IRI.create(INDIVIDUAL + "Etudiant_" + module + "_" + presentation + "_" + student));
    }

    /** Colonne du CWM {@code table.column} du référentiel, ou null. */
    public static EObject column(Repository repo, String table, String column) {
        for (EObject t : repo.resource().getContents()) {
            EObject found = find(t, table, column);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static EObject find(EObject root, String table, String column) {
        for (java.util.Iterator<EObject> it = root.eAllContents(); it.hasNext(); ) {
            EObject o = it.next();
            if (o.eClass().getName().equals("Column") && column.equals(CwmObjects.get(o, "name"))
                    && o.eContainer() != null && table.equals(CwmObjects.get(o.eContainer(), "name"))) {
                return o;
            }
        }
        return null;
    }

    /** Élément du CWM → IRI du symbole qu'il réalise (correspondances « réalise » du référentiel). */
    public static Map<EObject, String> realizations(Repository repo) {
        Map<EObject, String> out = new LinkedHashMap<>();
        for (EObject c : repo.roots("RealizationCorrespondence")) {
            EObject target = (EObject) CwmObjects.get(c, "target");
            Object uri = target == null ? null : CwmObjects.get(target, "uri");
            if (uri != null) {
                out.put((EObject) CwmObjects.get(c, "source"), (String) uri);
            }
        }
        return out;
    }

    /** Objets du CWM d'une métaclasse (nom simple), dans l'ordre du référentiel. */
    public static List<EObject> all(Repository repo, String metaclass) {
        List<EObject> out = new java.util.ArrayList<>();
        repo.resource().getAllContents().forEachRemaining(o -> {
            if (o.eClass().getName().equals(metaclass)) {
                out.add(o);
            }
        });
        return out;
    }

    public static String name(EObject o) {
        return String.valueOf(CwmObjects.get(o, "name"));
    }
}
