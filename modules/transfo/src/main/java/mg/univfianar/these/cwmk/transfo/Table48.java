package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Comparaison du résultat de T_MD→K sur le cas d'étude avec le tableau 4.8 du chapitre
 * (section 4.6.2). Chaque ligne du tableau est vérifiée sur les symboles réalisés (nouveaux ou
 * existants), le type des correspondances et le degré d'alignement calculé par HermiT.
 */
public final class Table48 {

    public record Row(String id, String element, String rule, String expected, String observed, boolean match) {
    }

    private Table48() {
    }

    public static List<Row> compare(CaseStudy.Setup s, TransfoContext ctx) throws OWLOntologyCreationException {
        KnowledgeToOwl toOwl = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        List<Row> rows = new ArrayList<>();
        EObject evaluation = s.relational().tables().get("Evaluation");
        EObject note = s.relational().columns().get("Evaluation.note");
        EObject fkEtudiant = Md2k.foreignKeys(evaluation).stream()
                .filter(fk -> Md2k.list(fk, "feature").contains(s.relational().columns().get("Evaluation.id_etudiant")))
                .findFirst().orElseThrow();
        EObject check = Md2k.checks(evaluation).get(0);
        EObject dimension = s.olap().elements().get("dimension:Module");
        EObject programme = s.olap().elements().get("level:Programme");
        EObject domaine = s.olap().elements().get("level:Domaine");
        EObject assocModule = s.olap().elements().get("association:Module");
        EObject assocProgramme = s.olap().elements().get("association:Programme");

        rows.add(row("1", "table Evaluation", "R1", "Évaluation (nouveau) ; réalise",
                symbol(ctx, evaluation) + " ; " + types(ctx, evaluation, t -> true),
                isNew(ctx, evaluation) && has(ctx, evaluation, "Realization")));
        String noteDomain = degree(ctx, note, toOwl, ax -> ax.isOfType(AxiomType.SUBCLASS_OF) && ax.toString().contains("DataSomeValuesFrom"));
        rows.add(row("2", "colonne note", "R2", "note (existant) ; domaine Évaluation : décrit, compatible",
                symbol(ctx, note) + " ; domaine : " + noteDomain, !isNew(ctx, note) && noteDomain.equals("compatible")));
        boolean alpha3 = equivalentToAlpha3(s, ctx, check, toOwl);
        rows.add(row("3", "CHECK sur note", "R6", "α3 ; contraint",
                (alpha3 ? "axiome équivalent à α3" : "axiome non équivalent à α3") + " ; " + types(ctx, check, t -> true),
                alpha3 && has(ctx, check, "Constraint")));
        String fkDegrees = degrees(ctx, fkEtudiant);
        rows.add(row("4a", "clé étrangère id_etudiant", "R5", "concerne (nouveau) ; décrit, compatible",
                symbol(ctx, fkEtudiant) + " ; décrit : " + fkDegrees,
                isNew(ctx, fkEtudiant) && CwmObjects.get(ctx.realized(fkEtudiant), "uri").equals(CaseStudy.SCHEMA_NS + "concerne")
                        && fkDegrees.matches("(compatible, )*compatible")));
        rows.add(row("4b", "clé étrangère id_etudiant", "R5", "concerne, inverse de aPassé",
                "aucune relation d'inverse produite (InverseObjectProperties absent du tableau 4.4, D-17)", false));
        rows.add(row("5", "dimension Module", "O1", "Module (existant) ; réalise",
                symbol(ctx, dimension) + " ; " + types(ctx, dimension, t -> true),
                !isNew(ctx, dimension) && has(ctx, dimension, "Realization")));
        String disjoint = degree(ctx, domaine, toOwl, ax -> ax.isOfType(AxiomType.DISJOINT_CLASSES));
        rows.add(row("6", "niveaux Programme, Domaine", "O2",
                "Programme (existant), Domaine (nouveau) ; disjonction des niveaux : décrit, compatible",
                "Programme " + symbol(ctx, programme) + ", Domaine " + symbol(ctx, domaine) + " ; disjonction : " + disjoint,
                !isNew(ctx, programme) && isNew(ctx, domaine) && disjoint.equals("compatible")));
        String a1 = degree(ctx, assocModule, toOwl, ax -> ax.toString().contains("ObjectSomeValuesFrom"));
        String a2 = degree(ctx, assocModule, toOwl, ax -> ax.toString().contains("ObjectMaxCardinality"));
        rows.add(row("7", "Module → Programme", "O3", "α1 : décrit, aligné ; α2 : décrit, compatible",
                "α1 : " + a1 + " ; α2 : " + a2, a1.equals("aligned") && a2.equals("compatible")));
        String a4 = degree(ctx, assocProgramme, toOwl, ax -> ax.toString().contains("ObjectSomeValuesFrom"));
        String a5 = degree(ctx, assocProgramme, toOwl, ax -> ax.toString().contains("ObjectMaxCardinality"));
        rows.add(row("8", "Programme → Domaine", "O3", "α4 : décrit, compatible ; α5 : décrit, en conflit",
                "α4 : " + a4 + " ; α5 : " + a5, a4.equals("compatible") && a5.equals("conflict")));
        return rows;
    }

    private static Row row(String id, String element, String rule, String expected, String observed, boolean match) {
        return new Row(id, element, rule, expected, observed, match);
    }

    private static boolean isNew(TransfoContext ctx, EObject element) {
        EObject s = ctx.realized(element);
        return s != null && ((String) CwmObjects.get(s, "uri")).startsWith(CaseStudy.SCHEMA_NS);
    }

    private static String symbol(TransfoContext ctx, EObject element) {
        EObject s = ctx.realized(element);
        if (s == null) {
            return "aucun symbole";
        }
        String uri = (String) CwmObjects.get(s, "uri");
        return TransfoContext.localName(uri) + (uri.startsWith(CaseStudy.SCHEMA_NS) ? " (nouveau)" : " (existant)");
    }

    private static List<EObject> correspondences(TransfoContext ctx, EObject source) {
        return ctx.correspondences().stream().filter(c -> CwmObjects.get(c, "source") == source).toList();
    }

    private static boolean has(TransfoContext ctx, EObject source, String kind) {
        return correspondences(ctx, source).stream().anyMatch(c -> c.eClass().getName().equals(kind + "Correspondence"));
    }

    private static String types(TransfoContext ctx, EObject source, Predicate<EObject> filter) {
        List<String> names = new ArrayList<>();
        for (EObject c : correspondences(ctx, source)) {
            String t = switch (c.eClass().getName()) {
                case "RealizationCorrespondence" -> "réalise";
                case "DescriptionCorrespondence" -> "décrit";
                default -> "contraint";
            };
            if (filter.test(c) && !names.contains(t)) {
                names.add(t);
            }
        }
        return String.join(", ", names);
    }

    private static String degree(TransfoContext ctx, EObject source, KnowledgeToOwl toOwl, Predicate<OWLAxiom> which) {
        for (EObject c : correspondences(ctx, source)) {
            if (c.eClass().getName().equals("DescriptionCorrespondence")) {
                EObject target = (EObject) CwmObjects.get(c, "target");
                if (target.eClass().getEAllSuperTypes().stream().anyMatch(x -> x.getName().equals("Axiom"))
                        && which.test(toOwl.toAxiom(target))) {
                    return CwmObjects.get(c, "alignment").toString();
                }
            }
        }
        return "absent";
    }

    private static String degrees(TransfoContext ctx, EObject source) {
        return String.join(", ", correspondences(ctx, source).stream()
                .filter(c -> c.eClass().getName().equals("DescriptionCorrespondence"))
                .map(c -> CwmObjects.get(c, "alignment").toString()).toList());
    }

    /** L'axiome produit par R6 et α3 (DataPropertyRange de note) s'impliquent l'un l'autre. */
    private static boolean equivalentToAlpha3(CaseStudy.Setup s, TransfoContext ctx, EObject check, KnowledgeToOwl toOwl)
            throws OWLOntologyCreationException {
        OWLAxiom alpha3 = s.oeOwl().axioms(AxiomType.DATA_PROPERTY_RANGE).findFirst().orElse(null);
        EObject target = correspondences(ctx, check).stream()
                .filter(c -> c.eClass().getName().equals("ConstraintCorrespondence"))
                .map(c -> (EObject) CwmObjects.get(c, "target")).findFirst().orElse(null);
        if (alpha3 == null || target == null) {
            return false;
        }
        OWLAxiom produced = toOwl.toAxiom(target);
        return entails(produced, alpha3) && entails(alpha3, produced);
    }

    static boolean entails(OWLAxiom premise, OWLAxiom conclusion) throws OWLOntologyCreationException {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(java.util.stream.Stream.of(premise));
        OWLReasoner r = new ReasonerFactory().createReasoner(o);
        try {
            return r.isEntailed(conclusion);
        } finally {
            r.dispose();
        }
    }
}
