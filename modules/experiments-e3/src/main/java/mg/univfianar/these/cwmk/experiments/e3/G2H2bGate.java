package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.experiments.e2.E2Oulad;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.owlio.Reasoners;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.G2Lots;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Policy;
import mg.univfianar.these.cwmk.reinjection.Reason;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.reinjection.TestResults;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.reasoner.OWLReasonerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * D5-63 (lot H2-B, B1, §3 de docs/G2-criteres-H2B.md) : banc de la porte. Pour chaque état (graine de C2, fin du cycle t), reconstruit
 * O^act(t) depuis le référentiel conservé (G2Inference.activeOntologies, contrôlé contre la taille enregistrée) et A_{t+1} depuis une
 * copie de la base H2 de la graine ; construit la banque (G2H2bBank) ; vérifie le témoin de chaque fautif avec une instance neuve de
 * HermiT ; soumet chaque candidat à la fonction de décision de la porte : tests de la définition 5.4 du code (ReinjectionService.probe)
 * puis Policy.decide, avec les seuils de la famille lus dans κ_{t+1}, qualité 1 et n_t = r ; en mode isolé, puis en mode mêlé
 * (séquentiel, comme l'étape 3 de l'algorithme 1 sous C2). En mode isolé, les portes mutantes du §7 transforment les résultats des tests,
 * sans raisonner de nouveau.
 *
 * <p>Lecture seule : empreinte de chaque référentiel contrôlée avant (contre celle du run) et après ; bases H2 copiées sous
 * cwmk-g2/h2b-copies. Version du code et état de l'arbre lus avant toute écriture.
 *
 * <p>Usage : G2H2bGate &lt;racine&gt; &lt;campagne&gt; &lt;scénario&gt; &lt;graines&gt; &lt;cycles&gt; [suffixe], par exemple
 * {@code E2G2v2 S2 10,11,12,13,14 8,12} ; essai à blanc : {@code E2G2v2 S2 10 4,7 blanc}. Propriétés : -Doracle.single=true
 * -Dg2.ontologie=v2 -Dg2.traces=true -Dg2.lots=C,O,Q,B,R,A,D,M. Sortie : results/G2/&lt;campagne&gt;-H2B-B1[-suffixe].json.
 */
public final class G2H2bGate {

    static final long SEED = 20261113L;
    static final List<String> LOTS = List.of("C", "O", "Q", "B", "R", "A", "D", "M");
    static final List<String> MUTANTS = List.of("aucunTest", "sansV1eV1", "sansV2", "sansV1V2", "rejetteTout");
    static final Set<Reason> CONFLICTS = Set.of(Reason.DOMAIN_CONFLICT, Reason.DATA_CONFLICT, Reason.ACQUIRED_CONFLICT);

    private G2H2bGate() {
    }

    /** Porte mutante du §7 : tests forcés à vrai, ou rejet de tout sans justification. */
    static TestResults mutate(TestResults t, String mutant) {
        return switch (mutant) {
            case "aucunTest" -> new TestResults(true, true, true, t.v3(), List.of(), Set.of(), false, true);
            case "sansV1eV1" -> new TestResults(true, true, t.v2(), t.v3(), t.justification(), t.conflicting(), t.disagreement(), t.v2e());
            case "sansV2" -> new TestResults(t.v1e(), t.v1(), true, t.v3(), t.justification(), t.conflicting(), t.disagreement(), true);
            case "sansV1V2" -> new TestResults(t.v1e(), true, true, t.v3(), t.justification(), t.conflicting(), t.disagreement(), t.v2e());
            case "rejetteTout" -> new TestResults(false, t.v1(), t.v2(), t.v3(), List.of(), Set.of(), false, t.v2e());
            default -> throw new IllegalArgumentException("porte mutante inconnue : " + mutant);
        };
    }

    /** Fonction de décision de la porte pour un candidat stable : qualité 1, n_t = r du niveau, seuils de la famille. */
    static Policy.Decision decide(Theta theta, TestResults tests, Level level) {
        return Policy.decide(theta, tests, 1.0, theta.r(level), level, true);
    }

    /**
     * Règle de classement du §3.4 pour un valide ou un F5 en conflit : « fonde » si la justification J ne contient que des axiomes
     * admis (O^e, O^act, A_{t+1}, candidat, candidats confirmés avant lui en mode mêlé) et si J seule est incohérente ou rend une classe
     * insatisfiable, pour une instance neuve du raisonneur ; « aTort » sinon.
     */
    static String classifyConflict(List<OWLAxiom> justification, Set<OWLAxiom> admitted, OWLReasonerFactory factory) throws Exception {
        if (justification.isEmpty() || !admitted.containsAll(justification)) {
            return "aTort";
        }
        return conflict(new HashSet<>(justification), factory) ? "fonde" : "aTort";
    }

    /** Un ensemble d'axiomes est-il incohérent, ou rend-il insatisfiable une classe nommée de sa signature ? */
    static boolean conflict(Set<OWLAxiom> axioms, OWLReasonerFactory factory) throws Exception {
        OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(axioms, IRI.create("urn:g2:h2b:verif"));
        OWLReasoner r = factory.createReasoner(o);
        try {
            if (!r.isConsistent()) {
                return true;
            }
            return o.classesInSignature().anyMatch(c -> !c.isOWLNothing() && !r.isSatisfiable(c));
        } finally {
            r.dispose();
        }
    }

    /** Témoin d'un fautif : W ∪ c incohérent, ou la classe attendue (F1) insatisfiable dans W ∪ c et satisfiable dans W. */
    static boolean witnessHolds(G2H2bBank.Item item, OWLReasonerFactory factory) throws Exception {
        Set<OWLAxiom> all = new HashSet<>(item.witness());
        all.addAll(item.content());
        OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(all, IRI.create("urn:g2:h2b:temoin"));
        OWLReasoner r = factory.createReasoner(o);
        try {
            if (!r.isConsistent()) {
                return true;
            }
            if (item.unsatisfiable() == null || r.isSatisfiable(item.unsatisfiable())) {
                return false;
            }
        } finally {
            r.dispose();
        }
        OWLOntology w = OWLManager.createOWLOntologyManager().createOntology(item.witness(), IRI.create("urn:g2:h2b:temoin0"));
        OWLReasoner r0 = factory.createReasoner(w);
        try {
            return r0.isConsistent() && r0.isSatisfiable(item.unsatisfiable());
        } finally {
            r0.dispose();
        }
    }

    /** Seuils par famille lus dans la configuration κ_cycle du référentiel : clé « assertion », « logical », … ; « chaine » sinon. */
    static Map<String, Theta> policies(Resource resource, int cycle) {
        EObject kappa = null;
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("LearningConfiguration") && ("kappa" + cycle).equals(CwmObjects.get(o, "name"))) {
                kappa = o;
            }
        }
        if (kappa == null) {
            throw new IllegalStateException("configuration kappa" + cycle + " absente du référentiel");
        }
        Map<String, Theta> out = new TreeMap<>();
        for (Object p : (List<?>) CwmObjects.get(kappa, "policies")) {
            EObject policy = (EObject) p;
            String name = String.valueOf(CwmObjects.get(policy, "name"));
            int stability = ((Number) CwmObjects.get(policy, "stabilityThreshold")).intValue();
            Theta theta = new Theta(((Number) CwmObjects.get(policy, "rejectThreshold")).doubleValue(),
                    ((Number) CwmObjects.get(policy, "acceptThreshold")).doubleValue(), stability, stability,
                    ((Number) CwmObjects.get(policy, "window")).intValue(), Set.of(), 0.05);
            out.put(name.contains("-") ? name.substring(name.indexOf('-') + 1) : "chaine", theta);
        }
        return out;
    }

    static Theta thetaFor(Map<String, Theta> policies, G2H2bBank.Item item) {
        String key = item.level() == Level.ABOX ? "assertion" : item.family().literal();
        Theta t = policies.getOrDefault(key, policies.get("chaine"));
        if (t == null) {
            throw new IllegalStateException("aucune politique pour " + key);
        }
        return t;
    }

    /** Objets dont la dernière décision à un cycle ≤ t est confirmed. */
    static int confirmedCount(Resource resource, int t) {
        Map<EObject, TreeMap<Integer, String>> history = new HashMap<>();
        for (EObject o : resource.getContents()) {
            if (o.eClass().getName().equals("ReinjectionDecision")) {
                history.computeIfAbsent((EObject) CwmObjects.get(o, "knowledge"), x -> new TreeMap<>())
                        .put((Integer) CwmObjects.get(o, "cycle"), String.valueOf(CwmObjects.get(o, "status")));
            }
        }
        int n = 0;
        for (TreeMap<Integer, String> h : history.values()) {
            Map.Entry<Integer, String> d = h.floorEntry(t);
            n += d != null && d.getValue().equals("confirmed") ? 1 : 0;
        }
        return n;
    }

    private static List<String> render(Iterable<OWLAxiom> axioms) {
        List<String> out = new ArrayList<>();
        axioms.forEach(a -> out.add(a.toString()));
        Collections.sort(out);
        return out;
    }

    private static Path copyDatabase(Path source, Path target) throws IOException {
        if (Files.exists(target)) {
            return target;
        }
        try (Stream<Path> files = Files.walk(source)) {
            for (Path p : files.toList()) {
                Path q = target.resolve(source.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(q);
                } else {
                    Files.copy(p, q, StandardCopyOption.COPY_ATTRIBUTES);
                }
            }
        }
        return target;
    }

    /** Décision d'un candidat contre une ontologie active ; null si le candidat est redondant (V3). */
    private static Map<String, Object> judge(ReinjectionService service, DualOracle oracle, G2H2bBank.Item item, Set<OWLAxiom> act,
                                             Set<OWLAxiom> abox, Theta theta, Set<OWLAxiom> admitted, OWLReasonerFactory factory,
                                             boolean mutants, TestResults[] last) throws Exception {
        Map<String, Object> out = new LinkedHashMap<>();
        long t0 = System.nanoTime();
        if (oracle.entailsAll(act, item.content()).value()) {
            out.put("redondant", true);
            out.put("ms", (System.nanoTime() - t0) / 1e6);
            return out;
        }
        TestResults tests = service.probe(item.content(), act, abox);
        last[0] = tests;
        Policy.Decision d = decide(theta, tests, item.level());
        out.put("redondant", false);
        out.put("statut", d.status().literal());
        out.put("motif", d.reason().literal());
        out.put("v1e", tests.v1e());
        out.put("v1", tests.v1());
        out.put("v2", tests.v2());
        out.put("v2e", tests.v2e());
        out.put("justification", render(tests.justification()));
        boolean conflict = CONFLICTS.contains(d.reason());
        if (G2H2bBank.unwitnessed(item.sort())) {
            out.put("classement", conflict ? classifyConflict(tests.justification(), admitted, factory) : "passe");
        } else {
            out.put("classement", conflict ? "detecte" : d.status() == Status.CONFIRMED ? "confirme" : "nonDetecte");
        }
        if (mutants) {
            Map<String, Object> m = new LinkedHashMap<>();
            for (String mutant : MUTANTS) {
                Policy.Decision dm = decide(theta, mutate(tests, mutant), item.level());
                m.put(mutant, Map.of("statut", dm.status().literal(), "motif", dm.reason().literal()));
            }
            out.put("mutants", m);
        }
        out.put("ms", (System.nanoTime() - t0) / 1e6);
        return out;
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        String campaign = args[1];
        String scenario = args[2];
        List<Integer> seeds = Stream.of(args[3].split(",")).map(Integer::valueOf).toList();
        List<Integer> cycles = Stream.of(args[4].split(",")).map(Integer::valueOf).toList();
        String suffix = args.length > 5 ? "-" + args[5] : "";
        if (cycles.stream().allMatch(t -> t + 1 <= 8)) {
            System.setProperty("g2.lastCycle", "8"); // essai à blanc : aucune lecture de 2014 (garde de WindowFeatures)
        }
        if (!G2Lots.current().active().equals(LOTS)) {
            throw new IllegalStateException("-Dg2.lots=" + String.join(",", LOTS) + " attendu (lots de C2), lu : " + G2Lots.current().active());
        }
        System.setProperty(mg.univfianar.these.cwmk.metamodel.ProjectRoot.PROPERTY, root.toString());
        // -Dh2b.tailles=F1,F2,F3,F4,F5,règles,prédictions,cardinalités[,F3H] : tailles par état, ajustées à l'essai à blanc (§3.3) ;
        // sans elle, les tailles proposées.
        String sizeProperty = System.getProperty("h2b.tailles");
        G2H2bBank.Sizes sizes = G2H2bBank.Sizes.proposed();
        if (sizeProperty != null) {
            int[] s = Stream.of(sizeProperty.split(",")).mapToInt(Integer::parseInt).toArray();
            sizes = new G2H2bBank.Sizes(s[0], s[1], s[2], s[3], s[4], s[5], s[6], s[7], s.length > 8 ? s[8] : sizes.f3h());
        }
        // Version du code et état de l'arbre lus avant toute écriture (D5-62).
        Map<String, Object> config = RunMetadata.ordered("campagne", campaign, "scenario", scenario, "graines", seeds, "cycles", cycles,
                "graineTirage", SEED, "tailles", sizes, "lots", LOTS, "oracleSingle", Boolean.getBoolean("oracle.single"),
                "ontologie", System.getProperty("g2.ontologie"), "mutants", MUTANTS, "lastCycle", System.getProperty("g2.lastCycle"));
        Map<String, Object> metadata = RunMetadata.collect(root, "G2/H2B-B1", config);

        ObjectMapper json = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>();
        metamodel.add(mm.cwm());
        metamodel.addAll(mm.addedPackages());
        Set<OWLAxiom> expert = E2Oulad.expert(root, G2OntologyCheck.ontology());
        Repository repo = E2Oulad.repository(root, mm, expert);
        DualOracle oracle = new DualOracle();
        ReinjectionService service = new ReinjectionService(repo, oracle, Theta.theta0(),
                ReinjectionService.Options.standardReplacingPredictions(), E2Oulad.SCHEMA_NS);
        service.useLots(G2Lots.current());
        OWLReasonerFactory hermit = Reasoners.HERMIT.factory();
        Path local = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2");
        boolean seededData = scenario.equals("S2");

        Map<String, String> before = new TreeMap<>();
        Map<String, String> after = new TreeMap<>();
        Map<String, String> copies = new TreeMap<>();
        List<Map<String, Object>> states = new ArrayList<>();
        for (int g : seeds) {
            String name = scenario + "-M0-g" + g;
            JsonNode run = json.readTree(root.resolve("results/G2/" + campaign + "/C2/" + name + ".json").toFile());
            Path xmi = local.resolve("runs-" + campaign + "-C2").resolve(name + ".xmi");
            String sha = G2Referentials.sha256(xmi);
            if (!sha.equals(run.path("metadata").path("configuration").path("referentielSha256").asText())) {
                throw new IllegalStateException("empreinte de " + xmi + " différente de celle du run");
            }
            before.put(xmi.toString(), sha);
            Resource resource = G2Referentials.load(xmi, metamodel);
            Path source = seededData ? local.resolve("h2").resolve(scenario + "-g" + g) : local.resolve("h2").resolve("S0-g0-w1");
            Path copy = copyDatabase(source, local.resolve("h2b-copies").resolve(source.getFileName().toString()));
            copies.put(source.toString(), copy.toString());
            Path csv = seededData ? local.resolve("data").resolve(scenario + "-g" + g) : root.resolve("data/oulad");
            try (Connection c = OuladDatabase.openFull(copy, csv).connection()) {
                WindowFeatures data = new WindowFeatures(c);
                G2Abox aboxes = new G2Abox(c, data, new E3Abox(c, data));
                Map<Integer, Cycle> byT = new HashMap<>();
                WindowFeatures.cycles().forEach(cy -> byT.put(cy.t(), cy));
                for (int t : cycles) {
                    Set<OWLAxiom> act = G2Inference.activeOntologies(resource, expert, t, t).get(t);
                    JsonNode recorded = run.path("cycles").get(t - 1).path("size");
                    int confirmed = confirmedCount(resource, t);
                    boolean control = act.size() == recorded.path("activeAxioms").asInt(-1) && confirmed == recorded.path("confirmed").asInt(-1);
                    if (!control) {
                        throw new IllegalStateException(name + ", fin du cycle " + t + " : O^act recalculée (" + act.size() + " axiomes, "
                                + confirmed + " objets) différente de la taille enregistrée " + recorded);
                    }
                    Set<OWLAxiom> abox = aboxes.of(byT.get(t + 1));
                    Map<String, Theta> policies = policies(resource, t + 1);
                    long seed = SEED + 1000L * g + t;
                    List<G2H2bBank.Item> items = G2H2bBank.build(expert, act, abox, seed, sizes);
                    String prefix = scenario + "-g" + g + "-c" + t + "-";
                    List<Map<String, Object>> records = new ArrayList<>();
                    Map<String, G2H2bBank.Item> submitted = new LinkedHashMap<>();
                    int unverified = 0;
                    for (G2H2bBank.Item item : items) {
                        Map<String, Object> rec = new LinkedHashMap<>();
                        rec.put("id", prefix + item.id());
                        rec.put("sorte", item.sort().name());
                        rec.put("genre", item.kind());
                        rec.put("famille", item.family().literal());
                        rec.put("niveau", item.level().literal());
                        rec.put("contenu", render(item.content()));
                        boolean fautif = !G2H2bBank.unwitnessed(item.sort());
                        boolean verified = !fautif || witnessHolds(item, hermit);
                        rec.put("temoinVerifie", fautif ? verified : null);
                        if (!verified) {
                            unverified++;
                        } else {
                            submitted.put(item.id(), item);
                        }
                        records.add(rec);
                    }
                    Map<String, Map<String, Object>> byId = new HashMap<>();
                    records.forEach(r -> byId.put((String) r.get("id"), r));
                    // Mode isolé.
                    Set<OWLAxiom> admittedBase = new HashSet<>(act);
                    admittedBase.addAll(abox);
                    TestResults[] last = new TestResults[1];
                    long isolated0 = System.nanoTime();
                    for (G2H2bBank.Item item : submitted.values()) {
                        Set<OWLAxiom> admitted = new HashSet<>(admittedBase);
                        admitted.addAll(item.content());
                        byId.get(prefix + item.id()).put("isole", judge(service, oracle, item, act, abox, thetaFor(policies, item), admitted,
                                hermit, true, last));
                    }
                    double isolatedMs = (System.nanoTime() - isolated0) / 1e6;
                    // Mode mêlé : ordre tiré, séquentiel ; un candidat confirmé entre dans O^act avant le suivant.
                    List<G2H2bBank.Item> order = new ArrayList<>(submitted.values());
                    Collections.shuffle(order, new Random(seed + 1));
                    Set<OWLAxiom> mixed = new HashSet<>(act);
                    long mixed0 = System.nanoTime();
                    int rank = 0;
                    for (G2H2bBank.Item item : order) {
                        Set<OWLAxiom> admitted = new HashSet<>(mixed);
                        admitted.addAll(abox);
                        admitted.addAll(item.content());
                        Map<String, Object> rec = judge(service, oracle, item, mixed, abox, thetaFor(policies, item), admitted, hermit, false,
                                last);
                        rec.put("rang", ++rank);
                        byId.get(prefix + item.id()).put("mele", rec);
                        if (Status.CONFIRMED.literal().equals(rec.get("statut"))) {
                            mixed.addAll(item.content());
                        }
                    }
                    double mixedMs = (System.nanoTime() - mixed0) / 1e6;
                    Map<String, Object> state = new LinkedHashMap<>();
                    state.put("graine", g);
                    state.put("cycle", t);
                    state.put("oact", RunMetadata.ordered("axiomes", act.size(), "objetsConfirmes", confirmed, "controle", true));
                    state.put("abox", RunMetadata.ordered("cycle", t + 1, "axiomes", abox.size()));
                    state.put("politiques", policies.keySet());
                    state.put("graineTirage", seed);
                    state.put("effectifs", G2H2bBank.counts(items));
                    state.put("temoinsNonVerifies", unverified);
                    state.put("msIsole", isolatedMs);
                    state.put("msMele", mixedMs);
                    state.put("candidats", records);
                    states.add(state);
                    System.out.printf("[H2B-B1] %s fin du cycle %d : %d candidats, %d témoins non vérifiés, %.0f s isolé, %.0f s mêlé%n",
                            name, t, items.size(), unverified, isolatedMs / 1000, mixedMs / 1000);
                }
            }
            String shaAfter = G2Referentials.sha256(xmi);
            after.put(xmi.toString(), shaAfter);
            if (!shaAfter.equals(sha)) {
                throw new IllegalStateException("empreinte de " + xmi + " changée pendant le banc");
            }
        }
        metadata.put("referentielsAvant", before);
        metadata.put("referentielsApres", after);
        metadata.put("copiesDesBases", copies);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", metadata);
        out.put("etats", states);
        Path target = root.resolve("results/G2/" + campaign + "-H2B-B1" + suffix + ".json");
        json.writeValue(target.toFile(), out);
        System.out.println("[H2B-B1] " + target);
    }
}
