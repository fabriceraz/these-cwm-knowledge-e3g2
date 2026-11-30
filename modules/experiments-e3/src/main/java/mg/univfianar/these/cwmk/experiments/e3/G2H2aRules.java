package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;

import java.nio.file.Path;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Lot H2-A, analyse P5 (docs/G2-plan-H2A.md, écart D5-60) : règles en vigueur sous une condition d'une campagne, lues dans les
 * référentiels conservés, en lecture seule, empreinte contrôlée avant et après. Pour chaque cycle évalué et chaque règle en vigueur,
 * inscriptions couvertes et justes, au décompte de Q6r ({@link S1WindowedRules#hits}), et taux de base de son conséquent : le même
 * décompte sur toutes les inscriptions étiquetées de la fenêtre. N'appelle ni le contrôleur ni la politique ; ne réécrit pas le calcul
 * des items, qui reste celui de {@link S1WindowedRules}.
 *
 * <p>Règles : celles que compte Q6r ({@code E3Run.rulesOf}) — un descripteur statistique {@code regle:A&B=>C} (règle à exceptions),
 * ou un axiome de sous-classe de niveau tbox dont le conséquent est une prédiction (règle stricte). En vigueur au cycle t : dernière
 * décision à un cycle au plus t égale à confirmed, comme pour O^act (déf. 5.3) ; Q6 est évalué à la fin du cycle. Contrôle : pour
 * chaque exécution et chaque cycle évalué, le nombre de règles, les inscriptions couvertes et le Q6r recalculés égalent ceux que
 * l'exécution a enregistrés ; sinon le lecteur s'arrête sans rien écrire.
 *
 * <p>Usage : G2H2aRules &lt;racine&gt; [&lt;campagne&gt; &lt;scénario&gt; &lt;condition&gt;], par défaut E2G2v2 S2 C2, avec
 * -Dg2.ontologie=v2 et -Dg2.commit=&lt;version du code&gt;. Écrit results/G2/&lt;campagne&gt;-H2A-regles-&lt;condition&gt;.json.
 */
public final class G2H2aRules {

    static final String EXCEPTIONS = "à exceptions";
    static final String STRICT = "stricte";
    /** Cycles de 2014 (présentations 2014B et 2014J) ; seuls ceux qui ont une vérité sont évalués. */
    static final int FIRST = 9;
    static final int LAST = 16;
    private static final double TOLERANCE = 1e-9;

    private G2H2aRules() {
    }

    /** Une règle d'un objet : sorte, antécédent (items triés), conséquent, couverture et conclusion (vrai : à risque). */
    record Rule(String sort, List<String> antecedent, String consequent, Predicate<WindowInscription> covers, boolean risk) {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        String campaign = args.length > 3 ? args[1] : "E2G2v2";
        String scenario = args.length > 3 ? args[2] : "S2";
        String condition = args.length > 3 ? args[3] : "C2";
        if (!"v2".equals(System.getProperty("g2.ontologie"))) {
            throw new IllegalStateException("-Dg2.ontologie=v2 attendu : les règles de la campagne concluent sur PreditSansSuivi");
        }
        boolean seededData = scenario.equals("S2");
        int seed0 = seededData ? 10 : 0;
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>();
        metamodel.add(mm.cwm());
        metamodel.addAll(mm.addedPackages());
        Path local = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");

        List<Map<String, Object>> runs = new ArrayList<>();
        for (int g = seed0; g < seed0 + 5; g++) {
            String name = scenario + "-M0-g" + g + G2Referentials.replicaSuffix(condition);
            JsonNode run = json.readTree(root.resolve("results/G2/" + campaign + "/" + condition + "/" + name + ".json").toFile());
            Path xmi = local.resolve("runs-" + campaign + "-" + condition).resolve(name + ".xmi");
            String before = G2Referentials.sha256(xmi);
            if (!before.equals(run.path("metadata").path("configuration").path("referentielSha256").asText())) {
                throw new IllegalStateException("empreinte de " + xmi + " différente de celle de l'exécution");
            }
            Resource resource = G2Referentials.load(xmi, metamodel);
            Map<String, TreeMap<Integer, String>> history = new TreeMap<>();
            Map<String, List<Rule>> rules = rules(resource, history);

            Path db = seededData ? local.resolve("h2").resolve(scenario + "-g" + g) : local.resolve("h2").resolve("S0-g0-w1");
            Path csv = seededData ? local.resolve("data").resolve(scenario + "-g" + g) : root.resolve("data/oulad");
            Map<String, Object> perRule = new TreeMap<>();
            Map<String, Object> perCycle = new TreeMap<>();
            try (Connection c = OuladDatabase.openFull(db, csv).connection()) {
                WindowFeatures data = new WindowFeatures(c);
                for (Cycle cy : WindowFeatures.cycles()) {
                    if (cy.t() < FIRST || cy.t() > LAST) {
                        continue; // données de 2014 seulement (plan, section 1) ; 2013 n'est lu que comme historique des décisions
                    }
                    List<WindowInscription> window = data.of(cy.presentation(), cy.window());
                    int labelled = (int) window.stream().filter(i -> i.toFollowNext() != null).count();
                    if (labelled == 0) {
                        continue; // cycle non évalué : pas de vérité « à suivre à la fenêtre suivante »
                    }
                    int t = cy.t();
                    int ruleCount = 0;
                    int covered = 0;
                    int correct = 0;
                    for (Map.Entry<String, List<Rule>> e : rules.entrySet()) {
                        if (!inForce(history.get(e.getKey()), t)) {
                            continue;
                        }
                        for (int j = 0; j < e.getValue().size(); j++) {
                            Rule r = e.getValue().get(j);
                            int[] h = S1WindowedRules.hits(window, r.covers(), r.risk());
                            int[] base = S1WindowedRules.hits(window, i -> true, r.risk());
                            ruleCount++;
                            covered += h[0];
                            correct += h[1];
                            String key = ruleKey(e.getKey(), j, e.getValue().size());
                            @SuppressWarnings("unchecked")
                            Map<String, Object> entry = (Map<String, Object>) perRule.computeIfAbsent(key, k -> describe(e.getKey(), r));
                            @SuppressWarnings("unchecked")
                            Map<String, Object> cycles = (Map<String, Object>) entry.get("cycles");
                            cycles.put(String.valueOf(t), Map.of("couvertes", h[0], "justes", h[1], "etiquetees", base[0],
                                    "conformesAuConsequent", base[1]));
                        }
                    }
                    JsonNode q6 = run.path("cycles").get(t - 1).path("Q6");
                    Double recomputed = covered == 0 ? null : (double) correct / covered;
                    Double recorded = q6.path("r").isNull() || q6.path("r").isMissingNode() ? null : q6.path("r").asDouble();
                    check(name, t, ruleCount, q6.path("regles").asInt(-1), covered, q6.path("couvertes").asInt(-1), recomputed, recorded);
                    perCycle.put(String.valueOf(t), RunMetadata.ordered("etiquetees", labelled,
                            "positives", (int) window.stream().filter(i -> Boolean.TRUE.equals(i.toFollowNext())).count(),
                            "regles", ruleCount, "couvertes", covered, "justes", correct, "q6rRecalcule", recomputed,
                            "q6rEnregistre", recorded));
                }
            }
            for (Object v : perRule.values()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> entry = (Map<String, Object>) v;
                entry.put("decisions", history.get((String) entry.get("objet")));
            }
            String after = G2Referentials.sha256(xmi);
            if (!after.equals(before)) {
                throw new IllegalStateException("référentiel modifié pendant la lecture : " + xmi);
            }
            runs.add(RunMetadata.ordered("execution", name, "seed", g, "donnees", seededData ? String.valueOf(g) : "0",
                    "referentiel", xmi.getFileName().toString(), "sha256Avant", before, "sha256Apres", after,
                    "cycles", perCycle, "regles", perRule));
            System.out.printf("[H2-A P5] %s : %d règles en vigueur à un cycle évalué ; contrôle de Q6r vert%n", name, perRule.size());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        out.put("commit", System.getProperty("g2.commit"));
        out.put("campagne", campaign);
        out.put("scenario", scenario);
        out.put("condition", condition);
        out.put("plan", "docs/G2-plan-H2A.md, P5");
        out.put("executions", runs);
        Path target = root.resolve("results/G2/" + campaign + "-H2A-regles-" + condition + ".json");
        json.writeValue(target.toFile(), out);
        System.out.println("[H2-A P5] écrit : " + target);
    }

    /** Historique des décisions par objet (nom → cycle → statut) et règles de chaque objet, au sens de Q6r. */
    static Map<String, List<Rule>> rules(Resource resource, Map<String, TreeMap<Integer, String>> history) {
        Map<EObject, String> level = new HashMap<>();
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("ReinjectionDecision")) {
                EObject unit = (EObject) CwmObjects.get(o, "knowledge");
                history.computeIfAbsent(nameOf(unit), x -> new TreeMap<>())
                        .put((Integer) CwmObjects.get(o, "cycle"), String.valueOf(CwmObjects.get(o, "status")));
                level.put(unit, String.valueOf(CwmObjects.get(o, "entryLevel")));
            }
        }
        Map<EObject, String> quantities = new HashMap<>();
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("StatisticalDescriptor") && CwmObjects.get(o, "unit") instanceof EObject unit) {
                quantities.put(unit, quantityOf(String.valueOf(CwmObjects.get(o, "estimate"))));
            }
        }
        KnowledgeToOwl k2o = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        Map<String, List<Rule>> out = new TreeMap<>();
        for (Map.Entry<EObject, String> e : level.entrySet()) {
            EObject unit = e.getKey();
            List<Rule> found = new ArrayList<>();
            String quantity = quantities.get(unit);
            if (quantity != null) {
                if (quantity.startsWith(S1WindowedRules.RULE_PREFIX)) {
                    found.add(exceptionRule(quantity));
                }
            } else if (e.getValue().equals("tbox")) {
                for (Object a : (List<?>) CwmObjects.get(unit, "content")) {
                    OWLAxiom ax = k2o.toAxiom((EObject) a);
                    if (ax instanceof OWLSubClassOfAxiom sub && S1WindowedRules.ontologyRule(sub)) {
                        found.add(strictRule(sub));
                    }
                }
            }
            if (!found.isEmpty()) {
                out.put(nameOf(unit), found);
            }
        }
        return out;
    }

    /** Grandeur d'un descripteur, écrit « grandeur = estimation » par le référentiel. */
    static String quantityOf(String estimate) {
        int at = estimate.lastIndexOf(" = ");
        if (at < 0) {
            throw new IllegalArgumentException("estimation illisible : « " + estimate + " »");
        }
        return estimate.substring(0, at);
    }

    /** Règle à exceptions d'une grandeur {@code regle:A&B=>C}. */
    static Rule exceptionRule(String quantity) {
        String body = quantity.substring(S1WindowedRules.RULE_PREFIX.length(), quantity.indexOf("=>"));
        List<String> antecedent = new ArrayList<>(new TreeSet<>(Arrays.asList(body.split("&"))));
        return new Rule(EXCEPTIONS, antecedent, S1WindowedRules.ruleConsequent(quantity), S1WindowedRules.coverage(quantity),
                S1WindowedRules.ruleRisk(quantity));
    }

    /** Règle stricte : axiome de sous-classe dont le conséquent est une prédiction. */
    static Rule strictRule(OWLSubClassOfAxiom sub) {
        TreeSet<String> antecedent = new TreeSet<>();
        sub.getSubClass().asConjunctSet().forEach(x -> antecedent.add(S1WindowedRules.ontologyItem(x)));
        String consequent = sub.getSuperClass().asOWLClass().getIRI().getFragment();
        return new Rule(STRICT, new ArrayList<>(antecedent), consequent, S1WindowedRules.coverage(sub), consequent.equals("PreditARisque"));
    }

    /** En vigueur au cycle t : dernière décision à un cycle au plus t égale à confirmed. */
    static boolean inForce(TreeMap<Integer, String> decisions, int t) {
        if (decisions == null) {
            return false;
        }
        Map.Entry<Integer, String> d = decisions.floorEntry(t);
        return d != null && d.getValue().equals("confirmed");
    }

    /** Contrôle : décompte recalculé égal au décompte enregistré par l'exécution ; sinon arrêt. */
    static void check(String run, int t, int rules, int recordedRules, int covered, int recordedCovered, Double recomputed,
                      Double recorded) {
        boolean same = rules == recordedRules && covered == recordedCovered
                && (recomputed == null ? recorded == null : recorded != null && Math.abs(recomputed - recorded) <= TOLERANCE);
        if (!same) {
            throw new IllegalStateException(String.format("%s, cycle %d : Q6r recalculé (%d règles, %d couvertes, %s) différent de "
                    + "l'enregistré (%d, %d, %s)", run, t, rules, covered, recomputed, recordedRules, recordedCovered, recorded));
        }
    }

    /** Clé d'une règle : le nom de son objet, suivi de son rang si l'objet en porte plusieurs. */
    static String ruleKey(String object, int index, int count) {
        return count == 1 ? object : object + "#" + (index + 1);
    }

    private static Map<String, Object> describe(String object, Rule r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("objet", object);
        m.put("sorte", r.sort());
        m.put("antecedent", r.antecedent());
        m.put("consequent", r.consequent());
        m.put("cycles", new TreeMap<String, Object>());
        return m;
    }

    private static String nameOf(EObject unit) {
        return String.valueOf(CwmObjects.get(unit, "name"));
    }
}
