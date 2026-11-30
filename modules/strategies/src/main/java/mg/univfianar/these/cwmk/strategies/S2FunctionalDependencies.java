package mg.univfianar.these.cwmk.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Statistic;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import mg.univfianar.these.cwmk.strategies.fd.Tane;
import mg.univfianar.these.cwmk.strategies.fd.Tane.FunctionalDependency;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * s2 — SemanticDataMining ; découverte de dépendances fonctionnelles par TANE (tableau 5.7). C : domaines des
 * propriétés réalisées (élagage : seules les colonnes réalisées entrent dans la recherche). I = (structurelle, tbox,
 * 1 − erreur g3).
 *
 * <p>Deux recherches. (1) Dimension Module (module, programme, domaine des modules présents jusqu'au cycle t),
 * dépendances exactes : une dépendance entre niveaux consécutifs X → parent(X) devient X ⊑ ≤1 r_X, r_X étant la
 * propriété qui réalise l'association du niveau X (règle O3) ; si la hiérarchie est déclarée stricte, cette
 * contrainte a été appliquée au chargement des données : elle est portée comme contrainte de chargement (section
 * 5.6.3). (2) studentInfo du cycle t, dépendances approchées (g3 ≤ ε) : candidats statistiques (une dépendance
 * approchée n'est pas un axiome ; définition 5.4, (V2)). Sont exclues les dépendances impliquées par une clé et
 * celles dont un attribut est constant.
 */
public final class S2FunctionalDependencies implements Strategy {

    /** Niveau parent dans la hiérarchie Module → Programme → Domaine. */
    static final Map<String, String> PARENT = Map.of("Module", "Programme", "Programme", "Domaine");

    /** Dépendances écartées au dernier appel, avec leur motif (pour E2.3). */
    private final List<String> excluded = new ArrayList<>();

    @Override
    public String id() {
        return "s2";
    }

    public List<String> excluded() {
        return List.copyOf(excluded);
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        excluded.clear();
        JsonNode p = ctx.params();
        List<Candidate> out = new ArrayList<>();

        // (1) Dimension Module.
        List<String> levelColumns = List.of("code_module", "programme", "domaine");
        Map<String, String> levelOf = Map.of("code_module", "Module", "programme", "Programme", "domaine", "Domaine");
        List<List<String>> hierarchy = ctx.data().moduleHierarchy(ctx.presentations());
        Map<EObject, String> realized = Vocabulary.realizations(ctx.repository());
        EObject hierarchyElement = Vocabulary.all(ctx.repository(), "LevelBasedHierarchy").stream().findFirst().orElse(null);
        boolean strict = hierarchyElement != null && OlapModels.isStrict(hierarchyElement);
        for (FunctionalDependency fd : Tane.discover(levelColumns, hierarchy, 0)) {
            if (fd.lhs().contains("code_module")) {
                excluded.add("Module : " + fd + " (impliquée par la clé code_module)");
                continue;
            }
            if (fd.lhs().size() != 1) {
                excluded.add("Module : " + fd + " (membre gauche composé, hors niveaux consécutifs)");
                continue;
            }
            String level = levelOf.get(fd.lhs().get(0));
            if (!levelOf.get(fd.rhs()).equals(PARENT.get(level))) {
                excluded.add("Module : " + fd + " (pas de niveau vers son parent : coïncidence sur les modules présents)");
                continue;
            }
            String classIri = iriOf(realized, "Level", level);
            String propertyIri = iriOf(realized, "HierarchyLevelAssociation", level);
            if (classIri == null || propertyIri == null) {
                excluded.add("Module : " + fd + " (niveau ou association non réalisé)");
                continue;
            }
            OWLAxiom ax = Vocabulary.DF.getOWLSubClassOfAxiom(Vocabulary.DF.getOWLClass(IRI.create(classIri)),
                    Vocabulary.DF.getOWLObjectMaxCardinality(1, Vocabulary.DF.getOWLObjectProperty(IRI.create(propertyIri))));
            Set<OWLAxiom> load = strict ? Set.of(ax) : Set.of();
            out.add(new Candidate("s2-" + ctx.cycle() + "-" + (out.size() + 1), id(), Family.STRUCTURAL, Level.STRUCTURE,
                    Set.of(ax), null, mg.univfianar.these.cwmk.reinjection.G2Lots.current().q()
                    ? Quality.wilson(1 - fd.g3(), hierarchy.size()) : 1 - fd.g3(), Set.of(), load));
        }

        // (2) studentInfo du cycle t, dépendances approchées.
        List<String> attrs = new ArrayList<>();
        p.path("colonnesStudentInfo").forEach(n -> attrs.add(n.asText()));
        double epsilon = p.path("epsilon").asDouble(0.05);
        List<Inscription> rows = ctx.data().of(ctx.presentation());
        List<List<String>> table = new ArrayList<>();
        for (Inscription i : rows) {
            List<String> r = new ArrayList<>();
            for (String a : attrs) {
                r.add(value(i, a));
            }
            table.add(r);
        }
        Set<String> constant = new HashSet<>();
        for (int a = 0; a < attrs.size(); a++) {
            int col = a;
            if (table.stream().map(r -> r.get(col)).distinct().count() <= 1) {
                constant.add(attrs.get(a));
            }
        }
        for (FunctionalDependency fd : Tane.discover(attrs, table, epsilon)) {
            if (fd.lhs().isEmpty() || constant.contains(fd.rhs()) || fd.lhs().stream().anyMatch(constant::contains)) {
                excluded.add("studentInfo : " + fd + " (attribut constant)");
                continue;
            }
            List<EObject> describes = new ArrayList<>();
            for (String a : fd.lhs()) {
                describes.add(Vocabulary.column(ctx.repository(), "studentInfo", a));
            }
            describes.add(Vocabulary.column(ctx.repository(), "studentInfo", fd.rhs()));
            describes.removeIf(java.util.Objects::isNull);
            out.add(new Candidate("s2-" + ctx.cycle() + "-" + (out.size() + 1), id(), Family.STATISTICAL, Level.METADATA,
                    Set.of(), new Statistic("fd:studentInfo:" + String.join(",", fd.lhs()) + "->" + fd.rhs(), "correlation",
                    fd.g3(), rows.size(), describes), Math.round((1 - fd.g3()) * 10000) / 10000.0, Set.of(), Set.of()));
        }
        return out;
    }

    private static String iriOf(Map<EObject, String> realized, String metaclass, String name) {
        for (Map.Entry<EObject, String> e : realized.entrySet()) {
            if (e.getKey().eClass().getName().equals(metaclass) && name.equals(CwmObjects.get(e.getKey(), "name"))) {
                return e.getValue();
            }
        }
        return null;
    }

    static String value(Inscription i, String attribute) {
        return switch (attribute) {
            case "code_module" -> i.module();
            case "region" -> i.region();
            case "highest_education" -> i.education();
            case "imd_band" -> String.valueOf(i.imdBand());
            case "age_band" -> i.ageBand();
            case "disability" -> i.disability() ? "Y" : "N";
            case "final_result" -> i.finalResult();
            case "num_of_prev_attempts" -> String.valueOf(i.previousAttempts());
            case "studied_credits" -> String.valueOf(i.credits());
            default -> throw new IllegalArgumentException("attribut inconnu : " + attribute);
        };
    }

    /** Pour les rapports : dépendances par motif. */
    static Map<String, Integer> tally(List<String> excluded) {
        Map<String, Integer> m = new LinkedHashMap<>();
        excluded.forEach(e -> m.merge(e.substring(e.indexOf('(') + 1, e.length() - 1), 1, Integer::sum));
        return m;
    }
}
