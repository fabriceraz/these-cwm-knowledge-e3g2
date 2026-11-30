package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.reinjection.Canonical;
import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.reinjection.KnowledgeObject;
import mg.univfianar.these.cwmk.reinjection.Reason;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.reinjection.Status;
import mg.univfianar.these.cwmk.reinjection.TestResults;
import mg.univfianar.these.cwmk.reinjection.Theta;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.workload.E2Database;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * E2.6 — déroulé réel de la section 5.6 (docs/E2-protocole.md) : référentiel d'OULAD (dimension Module stricte,
 * T_MD→K, O^e avec β1–β3), stratégies s1 à s4, θ0, deux premiers cycles (2013B, 2013J), graine 0.
 * <ul>
 *   <li>tableau qui remplace le tableau 5.8 : par candidat, tests (V1e), (V1), (V2), (V3), qualité, stabilité n et
 *       décision (motif), mesurés ;</li>
 *   <li>état final : objets par statut, décisions, actions (dont la demande de changement sur la hiérarchie
 *       Programme → Domaine), cohérence de O^act et satisfiabilité de ProgrammeBidisciplinaire (prop. 5.2) ;</li>
 *   <li>critère (docs/E2-criteres.md) : le candidat « programme → domaine » de s2 est rejeté pour conflit avec le
 *       domaine, avec la justification {k_a, β1, β2, β3} ;</li>
 *   <li>réversibilité (prop. 5.5) : après le second cycle, Retirer chaque objet confirmé au second cycle ; l'état
 *       canonique (MD, μ, O^act) doit redevenir celui de la fin du premier cycle.</li>
 * </ul>
 * Sorties : results/E2/E2.6-illustration.{json,csv}.
 */
public final class E26Illustration {

    static final List<String> STRATEGIES = List.of("s1", "s2", "s3", "s4");
    static final int CYCLES = 2;
    static final int SEED = 0;

    private E26Illustration() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        OWLDataFactory df = OWLManager.getOWLDataFactory();
        OWLClass pb = Vocabulary.cls("ProgrammeBidisciplinaire");
        List<OWLAxiom> beta = List.of(
                df.getOWLSubClassOfAxiom(pb, Vocabulary.cls("Programme")),
                df.getOWLSubClassOfAxiom(pb, df.getOWLObjectIntersectionOf(
                        df.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("rattacheA"), Vocabulary.cls("STEM")),
                        df.getOWLObjectSomeValuesFrom(Vocabulary.objectProperty("rattacheA"), Vocabulary.cls("SciencesSociales")))),
                df.getOWLDisjointClassesAxiom(Vocabulary.cls("STEM"), Vocabulary.cls("SciencesSociales")));

        List<Map<String, Object>> rows = new ArrayList<>();
        Map<String, String> statusEnd1 = new HashMap<>();
        String[] canonicalEnd1 = new String[1];
        ReinjectionService[] last = new ReinjectionService[1];
        Map<String, Object> run;
        try (Connection c = E2Database.open().connection()) {
            E24Main.Simulation sim = new E24Main.Simulation(root, c, new OuladFeatures(c));
            E24Main.Spec spec = new E24Main.Spec("E2.6", true, Theta.theta0(), ReinjectionService.Options.standard(), null,
                    STRATEGIES, CYCLES, false);
            run = sim.run("E2.6", spec, SEED, (t, service, report, candidates) -> {
                last[0] = service;
                rows.addAll(table(t, service, report, candidates));
                if (t == 1) {
                    service.objects().forEach((id, k) -> statusEnd1.put(id, k.status().literal()));
                    canonicalEnd1[0] = Canonical.of(service.repository(), service.active());
                }
            });
        }
        ReinjectionService service = last[0];
        Repository repo = service.repository();
        Map<String, E2History.Decision> decisions = E2History.decisions(repo);

        // Critère : k_a (s2, programme → domaine) rejeté pour conflit avec le domaine, justification {k_a, β1, β2, β3}.
        boolean betaInExpert = repo.expert().containsAll(beta);
        List<Map<String, Object>> kaChecks = new ArrayList<>();
        boolean conform = false;
        for (KnowledgeObject k : service.objects().values()) {
            if (!k.strategy().equals("s2") || k.isStatistical() || k.proposal() != null) {
                continue;
            }
            E2History.Decision d = decisions.get(k.id() + "@" + k.firstCycle());
            Set<OWLAxiom> expected = new LinkedHashSet<>(k.content());
            expected.addAll(beta);
            String expectedText = Repository.render(expected);
            boolean rejected = d != null && d.status().equals("rejected") && d.reason().equals("domainConflict");
            boolean justified = d != null && expectedText.equals(d.justification());
            conform |= rejected && justified;
            kaChecks.add(RunMetadata.ordered("object", k.id(), "content", E2History.describe(k), "firstCycle", k.firstCycle(),
                    "decision", d == null ? null : d.status() + " (" + d.reason() + ")", "justification",
                    d == null ? null : d.justification(), "expectedJustification", expectedText, "rejectedForDomainConflict",
                    rejected, "justificationIsKaBeta", justified));
        }

        // État à l'issue des deux cycles.
        Map<String, Integer> byStatus = new TreeMap<>();
        service.objects().values().forEach(k -> byStatus.merge(k.status().literal(), 1, Integer::sum));
        List<Map<String, Object>> actions = new ArrayList<>();
        for (EObject a : repo.roots("ReinjectionAction")) {
            EObject cr = (EObject) CwmObjects.get(a, "changeRequest");
            actions.add(RunMetadata.ordered("kind", String.valueOf(CwmObjects.get(a, "kind")),
                    "mode", String.valueOf(CwmObjects.get(a, "mode")),
                    "support", E2History.list(a, "support").stream().map(E2History::name).toList(),
                    "targets", E2History.list(a, "target").stream().map(E2History::name).toList(),
                    "changeRequest", cr == null ? null : RunMetadata.ordered(
                            "description", String.valueOf(CwmObjects.get(cr, "changeDescription")),
                            "reason", String.valueOf(CwmObjects.get(cr, "changeReason")),
                            "status", String.valueOf(CwmObjects.get(cr, "status")),
                            "modelElements", E2History.list(cr, "modelElement").stream().map(E2History::name).toList())));
        }
        DualOracle oracle = new DualOracle();
        DualOracle.Analysis a = oracle.analyse(service.active());
        // Section 5.6.2 : le raisonneur classe le concept appris par s4 sous EtudiantASuivre (raffinement du domaine).
        DualOracle.Answer refines = oracle.entailsAll(service.active(), Set.of(df.getOWLSubClassOfAxiom(
                Vocabulary.cls("EtudiantEnDifficulte"), Vocabulary.cls("EtudiantASuivre"))));
        Map<String, Object> state = RunMetadata.ordered("objectsByStatus", byStatus, "decisions", decisions.size(),
                "actions", actions, "activeConsistent", a.consistent(), "programmeBidisciplinaireSatisfiable",
                !a.unsatisfiable().contains(pb), "unsatisfiable", a.unsatisfiable().stream().map(x -> x.getIRI().toString()).sorted().toList(),
                "expertUnchanged", repo.expert().equals(E2Oulad.expert(root)), "activeMinusExpert",
                service.active().size() - repo.expert().size(), "etudiantEnDifficulteSousEtudiantASuivre", refines.value(),
                "disagreement", a.disagreement() || refines.disagreement());

        // Réversibilité (prop. 5.5) : Retirer les objets confirmés au second cycle ; l'opération est hypothétique et
        // datée du cycle 3, pour ne pas remplacer les décisions du cycle 2 (une par objet et par cycle, D2-11).
        List<Map<String, Object>> retired = new ArrayList<>();
        boolean eachOk = true;
        for (KnowledgeObject k : new ArrayList<>(service.objects().values())) {
            if (k.status() != Status.CONFIRMED || "confirmed".equals(statusEnd1.get(k.id()))) {
                continue;
            }
            Set<OWLAxiom> before = service.active();
            Set<OWLAxiom> kept = new HashSet<>(repo.expert());
            service.objects().values().stream().filter(o -> o != k && o.status() == Status.CONFIRMED)
                    .forEach(o -> kept.addAll(o.content()));
            Set<OWLAxiom> expected = new HashSet<>(before);
            k.content().stream().filter(x -> !kept.contains(x)).forEach(expected::remove);
            long supported = appliedSupportedBy(repo, k);
            service.retire(k, Status.TENTATIVE, Reason.DEMOTED, CYCLES + 1);
            boolean activeOk = service.active().equals(expected);
            long left = appliedSupportedBy(repo, k);
            eachOk &= activeOk && left == 0;
            retired.add(RunMetadata.ordered("object", k.id(), "strategy", k.strategy(), "content", E2History.describe(k),
                    "activeRestored", activeOk, "appliedActionsSupportedBefore", supported, "appliedActionsSupportedAfter", left));
        }
        String after = Canonical.of(repo, service.active());
        boolean restored = after.equals(canonicalEnd1[0]);
        Map<String, Object> reversibility = RunMetadata.ordered("retired", retired, "eachRetirementOk", eachOk,
                "canonicalStateEqualsEndOfCycle1", restored,
                "firstDifference", restored ? null : firstDifference(canonicalEnd1[0], after));

        Map<String, Object> out = new LinkedHashMap<>();
        @SuppressWarnings("unchecked")
        Map<String, Object> runMeta = (Map<String, Object>) run.get("metadata");
        out.put("metadata", RunMetadata.collect(root, "E2.6/illustration", RunMetadata.ordered("seed", SEED,
                "strategies", STRATEGIES, "cycles", E2Database.CYCLES.subList(0, CYCLES), "theta", Theta.theta0().toString(),
                "run", runMeta.get("configuration"))));
        out.put("criterion", RunMetadata.ordered("statement", "le candidat « programme → domaine » (s2) est rejeté pour"
                + " conflit avec le domaine, avec la justification {k_a, β1, β2, β3} (section 5.6, docs/E2-criteres.md)",
                "betaInExpert", betaInExpert, "beta", beta.stream().map(Repository::render).toList(), "candidates", kaChecks));
        out.put("verdict", conform && betaInExpert ? "conforme" : "en écart");
        out.put("table", rows);
        out.put("finalState", state);
        out.put("reversibility", reversibility);
        out.put("cycles", run.get("cycles"));
        out.put("disagreements", run.get("disagreements"));
        Path dir = Files.createDirectories(root.resolve("results/E2"));
        E24Main.JSON.writeValue(dir.resolve("E2.6-illustration.json").toFile(), out);
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(dir.resolve("E2.6-illustration.csv"), StandardCharsets.UTF_8))) {
            w.println("cycle,candidat,strategie,sorte,objet,V1e,V1,V2,V3,q,n,statut,motif,contenu");
            for (Map<String, Object> r : rows) {
                w.println(String.join(",", List.of(String.valueOf(r.get("cycle")), String.valueOf(r.get("candidate")),
                        String.valueOf(r.get("strategy")), String.valueOf(r.get("kind")), String.valueOf(r.get("object")),
                        mark(r.get("V1e")), mark(r.get("V1")), mark(r.get("V2")), mark(r.get("V3")),
                        String.valueOf(r.get("quality")), String.valueOf(r.get("stability")), String.valueOf(r.get("status")),
                        String.valueOf(r.get("reason")), "\"" + String.valueOf(r.get("content")).replace("\"", "\"\"") + "\"")));
            }
        }
        System.out.printf("[E2.6] verdict : %s ; %d lignes ; état %s ; réversibilité %s%n", out.get("verdict"), rows.size(),
                byStatus, restored && eachOk ? "conforme" : "en écart");
    }

    /** Lignes du tableau du cycle t : un candidat par ligne, et les objets réévalués sans candidat. */
    static List<Map<String, Object>> table(int t, ReinjectionService service, ReinjectionService.CycleReport report,
                                           List<Candidate> candidates) {
        Map<String, E2History.Decision> decisions = E2History.decisions(service.repository());
        Map<String, Candidate> byId = new HashMap<>();
        candidates.forEach(c -> byId.put(c.id(), c));
        Map<String, TestResults> promotions = new HashMap<>();
        report.promotions().forEach(o -> promotions.put(o.object(), o.tests()));
        List<Map<String, Object>> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (ReinjectionService.Outcome o : report.outcomes()) {
            Candidate cand = byId.get(o.candidate());
            KnowledgeObject k = o.object() == null ? null : service.objects().get(o.object());
            E2History.Decision d = o.object() == null ? null : decisions.get(o.object() + "@" + t);
            TestResults tests = o.tests() != null ? o.tests() : o.object() == null ? null : promotions.get(o.object());
            boolean redundant = o.kind().equals("redundant");
            if (o.object() != null) {
                seen.add(o.object());
            }
            rows.add(row(t, o.candidate(), cand == null ? null : cand.strategy(), o.kind(), o.object(), tests, redundant,
                    cand == null ? null : cand.quality(), d, k != null ? E2History.describe(k) : cand == null ? null : E2History.describe(cand)));
        }
        for (Map.Entry<String, E2History.Decision> e : decisions.entrySet()) {
            E2History.Decision d = e.getValue();
            if (d.cycle() == t && !seen.contains(d.object())) {
                KnowledgeObject k = service.objects().get(d.object());
                rows.add(row(t, null, k == null ? null : k.strategy(), "réévaluation", d.object(), promotions.get(d.object()),
                        false, null, d, k == null ? null : E2History.describe(k)));
            }
        }
        return rows;
    }

    private static Map<String, Object> row(int t, String candidate, String strategy, String kind, String object,
                                           TestResults tests, boolean redundant, Double candidateQuality,
                                           E2History.Decision d, String content) {
        return RunMetadata.ordered("cycle", t, "candidate", candidate, "strategy", strategy, "kind", kind, "object", object,
                "V1e", tests == null ? null : tests.v1e(), "V1", tests == null ? null : tests.v1(),
                "V2", tests == null ? null : tests.v2(), "V3", redundant ? Boolean.FALSE : tests == null ? null : tests.v3(),
                "candidateQuality", candidateQuality, "quality", d == null ? null : d.quality(),
                "stability", d == null ? null : d.stability(), "status", d == null ? null : d.status(),
                "reason", d == null ? null : d.reason(), "justification", d == null ? null : d.justification(),
                "content", content);
    }

    private static long appliedSupportedBy(Repository repo, KnowledgeObject k) {
        return repo.roots("ReinjectionAction").stream()
                .filter(a -> "applied".equals(String.valueOf(CwmObjects.get(a, "mode"))))
                .filter(a -> E2History.list(a, "support").contains(k.unit())).count();
    }

    private static String mark(Object v) {
        return v == null ? "--" : Boolean.TRUE.equals(v) ? "oui" : "non";
    }

    private static String firstDifference(String a, String b) {
        Set<String> la = new LinkedHashSet<>(List.of(a.split("\n")));
        Set<String> lb = new LinkedHashSet<>(List.of(b.split("\n")));
        for (String x : la) {
            if (!lb.contains(x)) {
                return "absent après : " + x;
            }
        }
        for (String x : lb) {
            if (!la.contains(x)) {
                return "ajouté après : " + x;
            }
        }
        return "ordre";
    }
}
