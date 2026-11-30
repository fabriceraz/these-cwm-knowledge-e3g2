package mg.univfianar.these.cwmk.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClassExpression;
import smile.association.ARM;
import smile.association.AssociationRule;
import smile.association.FPTree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * s1 — SemanticDataMining ; règles d'association (FP-growth, Smile) sur les inscriptions du cycle t, attributs
 * discrétisés (tableau 5.7). C : concepts réalisés (choix des attributs). I = (logique, tbox, confiance).
 *
 * <p>Items : clics des semaines 1, 2 et 3 (faible / moyen / fort), niveau d'études, tranche d'âge (antécédents
 * admis) ; premier TMA (échec / réussite / absent) et résultat final (conséquents admis). Une règle A → B devient
 * l'inclusion ⨅ items(A) ⊑ expr(B), avec expr(premierTMA = échec) = ∃aPasse.EvaluationEchouee (section 5.6.2),
 * expr(résultat = Withdrawn) = EnAbandon ; les autres items sont des concepts nouveaux de l'espace {@code appris#}.
 */
public final class S1AssociationRules implements Strategy {

    @Override
    public String id() {
        return "s1";
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        JsonNode p = ctx.params();
        int low = p.path("clicsFaibleMax").asInt(9);
        int mid = p.path("clicsMoyenMax").asInt(49);
        List<Inscription> rows = ctx.data().of(ctx.presentation());
        Map<String, Integer> items = new LinkedHashMap<>();
        List<String> names = new ArrayList<>();
        int[][] transactions = new int[rows.size()][];
        for (int r = 0; r < rows.size(); r++) {
            Inscription i = rows.get(r);
            List<String> t = List.of(
                    "clics_s1_" + level(i.clicksWeek1(), low, mid), "clics_s2_" + level(i.clicksWeek2(), low, mid),
                    "clics_s3_" + level(i.clicksWeek3(), low, mid), "etudes_" + slug(i.education()), "age_" + slug(i.ageBand()),
                    "premierTMA_" + (i.firstTmaScore() == null ? "absent" : i.firstTmaScore() < 40 ? "echec" : "reussite"),
                    "resultat_" + i.finalResult());
            int[] tx = new int[t.size()];
            for (int k = 0; k < t.size(); k++) {
                String item = t.get(k);
                Integer code = items.get(item);
                if (code == null) {
                    code = items.size();
                    items.put(item, code);
                    names.add(item);
                }
                tx[k] = code;
            }
            transactions[r] = tx;
        }
        Set<String> consequents = new HashSet<>();
        p.path("consequents").forEach(n -> consequents.add(n.asText()));
        int maxAntecedent = p.path("antecedentMax").asInt(2);
        FPTree tree = FPTree.of(p.path("supportMin").asDouble(0.05), transactions);
        List<AssociationRule> rules = new ArrayList<>(ARM.apply(p.path("confianceMin").asDouble(0.6), tree).toList());
        List<AssociationRule> kept = new ArrayList<>();
        for (AssociationRule rule : rules) {
            if (rule.consequent.length != 1 || rule.antecedent.length > maxAntecedent
                    || !consequents.contains(names.get(rule.consequent[0]))) {
                continue;
            }
            boolean antecedentsOk = Arrays.stream(rule.antecedent).mapToObj(names::get)
                    .allMatch(n -> n.startsWith("clics_") || n.startsWith("etudes_") || n.startsWith("age_"));
            if (antecedentsOk) {
                kept.add(rule);
            }
        }
        kept.sort(Comparator.comparingDouble((AssociationRule r) -> r.confidence).reversed()
                .thenComparing(Comparator.comparingDouble((AssociationRule r) -> r.support).reversed())
                .thenComparing(r -> Arrays.toString(r.antecedent) + Arrays.toString(r.consequent)));
        int max = p.path("reglesMax").asInt(10);
        List<Candidate> out = new ArrayList<>();
        for (AssociationRule rule : kept.subList(0, Math.min(max, kept.size()))) {
            List<OWLClassExpression> ante = Arrays.stream(rule.antecedent).sorted().mapToObj(names::get)
                    .map(n -> (OWLClassExpression) Vocabulary.DF.getOWLClass(IRI.create(Vocabulary.LEARNED + n))).toList();
            OWLClassExpression sub = ante.size() == 1 ? ante.get(0) : Vocabulary.DF.getOWLObjectIntersectionOf(ante);
            OWLAxiom ax = Vocabulary.DF.getOWLSubClassOfAxiom(sub, consequent(names.get(rule.consequent[0])));
            out.add(new Candidate("s1-" + ctx.cycle() + "-" + (out.size() + 1), id(), Family.LOGICAL, Level.TBOX, Set.of(ax),
                    null, Math.round(rule.confidence * 10000) / 10000.0, Set.of(), Set.of()));
        }
        return out;
    }

    private static OWLClassExpression consequent(String item) {
        return switch (item) {
            case "premierTMA_echec" -> Vocabulary.DF.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("aPasse"),
                    Vocabulary.cls("EvaluationEchouee"));
            case "resultat_Withdrawn" -> Vocabulary.cls("EnAbandon");
            default -> Vocabulary.DF.getOWLClass(IRI.create(Vocabulary.LEARNED + item));
        };
    }

    private static String level(int clicks, int low, int mid) {
        return clicks <= low ? "faible" : clicks <= mid ? "moyen" : "fort";
    }

    static String slug(String s) {
        return s == null ? "inconnu" : java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
    }
}
