package mg.univfianar.these.cwmk.owlio;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.owlio.OwlToKnowledge.Mapping;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.reasoner.UnsupportedEntailmentTypeException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Aller-retour OWL 2 → couche Knowledge (XMI) → OWL 2 d'une ontologie (proposition 4.5 (i),
 * expérience E1.4). Pour chaque axiome α de l'ontologie source O :
 * <ul>
 *   <li>préservation syntaxique : α appartient à O′ (annotations comprises) ;</li>
 *   <li>préservation logique : O′ ⊨ α (HermiT), pour les axiomes logiques ;</li>
 * </ul>
 * et, réciproquement, pour chaque axiome logique α′ de O′ : O ⊨ α′ (aucun axiome ajouté).
 * Chaque implication et chaque cohérence est calculée par HermiT (champs principaux) et par Openllet
 * (champs {@code …Second}) : croisement des raisonneurs, écart D-45.
 */
public final class RoundTrip {

    public enum Entailed { YES, NO, NA }

    public record AxiomRow(String axiomType, String axiom, boolean logical, String status, String reason,
                           boolean syntactic, Entailed entailed, Entailed entailedSecond) {
    }

    public record Report(String ontologyIri, int sourceAxioms, int sourceLogicalAxioms, int resultAxioms,
                         int resultLogicalAxioms, boolean sourceConsistent, boolean resultConsistent,
                         int modelObjects, int reverseNotEntailed, int reverseNa, List<String> reverseExtra,
                         List<AxiomRow> rows, long millis,
                         Boolean sourceConsistentSecond, Boolean resultConsistentSecond, int reverseNotEntailedSecond,
                         int reverseNotEntailedByBoth, int reasonerDisagreements) {
    }

    private final CwmObjects objects;
    private final List<EPackage> metamodel;

    /** @param metamodel paquetages enregistrés pour relire le XMI (CWM et couche Knowledge) */
    public RoundTrip(CwmObjects objects, List<EPackage> metamodel) {
        this.objects = Objects.requireNonNull(objects, "objects must not be null");
        this.metamodel = List.copyOf(metamodel);
    }

    /** Aller-retour ; le modèle intermédiaire est écrit dans {@code xmi} puis relu avant la sérialisation. */
    public Report run(OWLOntology source, Path xmi) throws OWLOntologyCreationException {
        long start = System.nanoTime();
        OwlToKnowledge.Result model = new OwlToKnowledge(objects).deserialize(source);
        ModelFiles.save(xmi, model.roots());
        Resource reloaded = ModelFiles.load(xmi, metamodel);
        EObject ontologyObject = reloaded.getContents().stream()
                .filter(o -> o.eClass().getName().equals("Ontology")).findFirst().orElseThrow();
        OWLOntology result = new KnowledgeToOwl(OWLManager.createOWLOntologyManager()).serialize(ontologyObject);

        OWLReasoner onResult = Reasoners.HERMIT.factory().createReasoner(result);
        OWLReasoner onSource = Reasoners.HERMIT.factory().createReasoner(source);
        OWLReasoner onResult2 = Reasoners.OPENLLET.factory().createReasoner(result);
        OWLReasoner onSource2 = Reasoners.OPENLLET.factory().createReasoner(source);
        try {
            boolean resultConsistent = onResult.isConsistent();
            boolean sourceConsistent = onSource.isConsistent();
            Boolean resultConsistent2 = consistent(onResult2);
            Boolean sourceConsistent2 = consistent(onSource2);
            int disagreements = 0;
            if (resultConsistent2 != null && resultConsistent2 != resultConsistent) {
                disagreements++;
            }
            if (sourceConsistent2 != null && sourceConsistent2 != sourceConsistent) {
                disagreements++;
            }
            List<AxiomRow> rows = new ArrayList<>();
            for (OWLAxiom a : source.getAxioms()) {
                Mapping m = model.mappings().get(a);
                Entailed e1 = a.isLogicalAxiom() ? entailed(onResult, a) : Entailed.NA;
                Entailed e2 = a.isLogicalAxiom() ? entailed(onResult2, a) : Entailed.NA;
                if (e1 != Entailed.NA && e2 != Entailed.NA && e1 != e2) {
                    disagreements++;
                }
                rows.add(new AxiomRow(a.getAxiomType().getName(), a.toString(), a.isLogicalAxiom(),
                        m == null ? "UNKNOWN" : m.status().name(), m == null ? "" : m.reason(),
                        result.containsAxiom(a), e1, e2));
            }
            int notEntailed = 0;
            int notEntailed2 = 0;
            int notEntailedBoth = 0;
            int na = 0;
            List<String> extra = new ArrayList<>();
            for (OWLAxiom a : result.getAxioms()) {
                if (!a.isLogicalAxiom()) {
                    if (!source.containsAxiom(a)) {
                        extra.add(a.toString());
                    }
                    continue;
                }
                // Un axiome présent dans O est trivialement impliqué par O ; HermiT peut répondre le contraire (D-45).
                boolean present = source.containsAxiom(a);
                Entailed e = present ? Entailed.YES : entailed(onSource, a);
                Entailed e2 = present ? Entailed.YES : entailed(onSource2, a);
                if (e != Entailed.NA && e2 != Entailed.NA && e != e2) {
                    disagreements++;
                }
                if (e == Entailed.NO) {
                    notEntailed++;
                    extra.add(a.toString());
                } else if (e == Entailed.NA) {
                    na++;
                }
                if (e2 == Entailed.NO) {
                    notEntailed2++;
                }
                if (e != Entailed.YES && e2 != Entailed.YES && (e == Entailed.NO || e2 == Entailed.NO)) {
                    notEntailedBoth++;
                }
            }
            String iri = source.getOntologyID().getOntologyIRI().map(Object::toString).orElse("");
            return new Report(iri, source.getAxiomCount(), source.getLogicalAxiomCount(), result.getAxiomCount(),
                    result.getLogicalAxiomCount(), sourceConsistent, resultConsistent, ModelFiles.objectCount(reloaded),
                    notEntailed, na, extra, rows, (System.nanoTime() - start) / 1_000_000,
                    sourceConsistent2, resultConsistent2, notEntailed2, notEntailedBoth, disagreements);
        } finally {
            onResult.dispose();
            onSource.dispose();
            onResult2.dispose();
            onSource2.dispose();
        }
    }

    private static Boolean consistent(OWLReasoner reasoner) {
        try {
            return reasoner.isConsistent();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Entailed entailed(OWLReasoner reasoner, OWLAxiom a) {
        try {
            if (!reasoner.isConsistent()) {
                // Une ontologie incohérente implique tout axiome (les raisonneurs lèveraient InconsistentOntologyException).
                return Entailed.YES;
            }
            return reasoner.isEntailed(a) ? Entailed.YES : Entailed.NO;
        } catch (UnsupportedEntailmentTypeException | UnsupportedOperationException e) {
            // Implication non décidée pour certains types d'axiomes (règles SWRL…).
            return Entailed.NA;
        } catch (RuntimeException e) {
            // Second raisonneur : toute autre défaillance est comptée comme non décidée.
            return Entailed.NA;
        }
    }
}
