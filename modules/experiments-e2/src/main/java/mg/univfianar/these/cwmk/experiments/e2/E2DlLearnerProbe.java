package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.workload.E2Database;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.expression.ShortFormEntityChecker;
import org.semanticweb.owlapi.formats.RDFXMLDocumentFormat;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectAllValuesFrom;
import org.semanticweb.owlapi.model.OWLObjectCardinalityRestriction;
import org.semanticweb.owlapi.model.OWLObjectComplementOf;
import org.semanticweb.owlapi.model.OWLObjectExactCardinality;
import org.semanticweb.owlapi.model.OWLObjectIntersectionOf;
import org.semanticweb.owlapi.model.OWLObjectMaxCardinality;
import org.semanticweb.owlapi.model.OWLObjectMinCardinality;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLObjectPropertyAssertionAxiom;
import org.semanticweb.owlapi.model.OWLObjectPropertyExpression;
import org.semanticweb.owlapi.model.OWLObjectSomeValuesFrom;
import org.semanticweb.owlapi.model.OWLObjectUnionOf;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.InferenceType;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.util.BidirectionalShortFormProviderAdapter;
import org.semanticweb.owlapi.util.SimpleShortFormProvider;
import org.semanticweb.owlapi.util.mansyntax.ManchesterOWLSyntaxParser;

import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Comparaison externe (hors protocole d'E2, aucun verdict n'en dépend) : DL-Learner 1.5.0 (CELOE) face à l'apprenant
 * restreint au gabarit de s4 (D2-3). DL-Learner embarque l'OWL API 4.5 et Jena : il est exécuté dans un processus
 * séparé, sur un fichier OWL exporté, sans entrer dans le chemin de classes du projet.
 *
 * <p>Base de connaissances d'une présentation : TBox de O^e et ABox à mi-présentation, lue comme s4 lit les données —
 * Etudiant(i) ; aActivite(i, a_i) et Activite(a_i) si l'inscription a au moins un clic ; aPasse(i, e) pour chaque
 * évaluation rendue, EvaluationEchouee(e) si le score est inférieur à 40, Evaluation(e) sinon. Exemples positifs :
 * résultat final Fail ou Withdrawn ; négatifs : les autres. Chaque mesure compte aussi les inscriptions couvertes déjà
 * désinscrites à mi-présentation (prédiction triviale).
 *
 * <p>Déroulement par cycle t, aligné sur s4 (spec/oulad-mapping.md) : apprentissage sur la présentation t ; CELOE guidé
 * par une F-mesure à β = 0,1 (favorise la précision ; β fixé avant exécution) ; parmi les solutions rendues, sélection
 * par la règle de s4 (précision maximale sur t avec une couverture d'au moins {@code couvertureMin}) ; même règle pour le
 * gabarit (n = 1 … nMax) ; évaluation des deux expressions retenues sur la présentation t + 1 (vérité terrain
 * {@code final_result} de t + 1, données tronquées à mi-présentation). Le cycle 4 n'a pas de t + 1 : seules les mesures
 * sur t sont rapportées. L'évaluation suit la sémantique du raisonneur « closed world » de DL-Learner (types nommés
 * inférés par HermiT, négation par complément, {@code only} au sens standard, constaté sur les exactitudes rapportées par DL-Learner).
 *
 * <p>Usage : {@code -De2.dllearner.home=<dossier de DL-Learner> [-De2.dllearner.cycles=1,2,3,4]
 * [-De2.dllearner.seconds=600] [-De2.dllearner.reevaluate=true]} (réévaluation : relit la sortie brute de DL-Learner
 * déjà enregistrée, sans le relancer). Sortie : results/E2/faisabilite-dllearner/relance/ (un JSON par cycle, un CSV et un
 * JSON de synthèse, les fichiers d'entrée et la sortie brute de DL-Learner).
 */
public final class E2DlLearnerProbe {

    private static final Pattern SOLUTION = Pattern.compile(
            "^\\s*(\\d+): (.+?) \\(pred\\. acc\\.: ([\\d,.]+)%, F-measure: ([\\d,.]+)%\\)");
    private static final double BETA = 0.1;
    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private E2DlLearnerProbe() {
    }

    /** Une présentation exportée : ontologie, exemples, inscriptions. */
    private record Base(String presentation, OWLOntologyManager manager, OWLOntology ontology, Set<String> positives,
                        Set<String> negatives, List<Inscription> rows, Set<String> unregistered, int assessments) {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        int[] cycles = Arrays.stream(System.getProperty("e2.dllearner.cycles", "1,2,3,4").split(","))
                .mapToInt(s -> Integer.parseInt(s.strip())).toArray();
        int seconds = Integer.getInteger("e2.dllearner.seconds", 600);
        boolean reevaluate = Boolean.getBoolean("e2.dllearner.reevaluate");
        Path home = Path.of(System.getProperty("e2.dllearner.home"));
        JsonNode s4 = E2Oulad.config(root).path("s4");
        int nMax = s4.path("nMax").asInt(3);
        int minCover = s4.path("couvertureMin").asInt(50);
        Path out = Files.createDirectories(root.resolve("results/E2/faisabilite-dllearner/relance"));

        List<Map<String, Object>> summary = new ArrayList<>();
        StringBuilder csv = new StringBuilder("cycle,apprentissage,evaluation,methode,expression,precision_t,"
                + "couverture_t,precision_t1,rappel_t1,fmesure_t1,couverture_t1,deja_desinscrits_t1,precision_t1_inscrits,rappel_t1_inscrits,couverture_t1_inscrits,duree_s\n");
        try (Connection c = E2Database.open().connection()) {
            OuladFeatures features = new OuladFeatures(c);
            for (int t : cycles) {
                Base learn = export(c, features, E2Database.presentation(t));
                Path work = Files.createDirectories(out.resolve("cycle-" + t));
                try (OutputStream os = Files.newOutputStream(work.resolve("base.owl"))) {
                    learn.manager().saveOntology(learn.ontology(), new RDFXMLDocumentFormat(), os);
                }
                Files.writeString(work.resolve("s4.conf"), conf(learn, t, seconds), StandardCharsets.UTF_8);
                String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
                List<String> cmd = List.of(java, "--add-opens", "java.base/java.lang.invoke=ALL-UNNAMED",
                        "--add-opens", "java.base/java.lang=ALL-UNNAMED", "--add-opens", "java.base/java.util=ALL-UNNAMED",
                        "-Xmx6g", "-cp", home.resolve("lib") + File.separator + "*",
                        "-Dlog4j.configuration=file:" + home.resolve("etc/log4j.properties"), "org.dllearner.cli.CLI", "s4.conf");
                String output;
                Integer exitCode;
                double wall;
                Path previous = out.resolve("cycle-" + t + ".json");
                if (reevaluate) {
                    // Réévaluation sans relancer DL-Learner : sortie brute et durée de l'exécution précédente.
                    output = Files.readString(work.resolve("sortie-dllearner.txt"), StandardCharsets.UTF_8);
                    JsonNode old = new ObjectMapper().readTree(previous.toFile());
                    exitCode = old.path("exitCode").isNull() ? null : old.path("exitCode").asInt();
                    wall = old.path("wallSeconds").asDouble();
                } else {
                    long t0 = System.nanoTime();
                    Process p = new ProcessBuilder(cmd).directory(work.toFile()).redirectErrorStream(true).start();
                    output = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    boolean done = p.waitFor(seconds + 1200L, TimeUnit.SECONDS);
                    exitCode = done ? p.exitValue() : null;
                    wall = (System.nanoTime() - t0) / 1e9;
                    Files.writeString(work.resolve("sortie-dllearner.txt"), output, StandardCharsets.UTF_8);
                }

                // Solutions de DL-Learner, réévaluées en monde clos sur t (contrôle de cohérence avec l'exactitude
                // rapportée par DL-Learner) puis sélectionnées par la règle de s4.
                ClosedWorld cwT = new ClosedWorld(learn);
                List<Map<String, Object>> solutions = new ArrayList<>();
                Map<String, OWLClassExpression> parsed = new LinkedHashMap<>();
                for (String line : output.split("\\R")) {
                    Matcher mm = SOLUTION.matcher(line);
                    if (!mm.find()) {
                        continue;
                    }
                    String text = mm.group(2).strip();
                    Map<String, Object> s = RunMetadata.ordered("rank", Integer.parseInt(mm.group(1)), "expression", text,
                            "dlLearnerAccuracy", pct(mm.group(3)), "dlLearnerFMeasure", pct(mm.group(4)));
                    try {
                        OWLClassExpression ce = parse(learn, text);
                        parsed.put(text, ce);
                        s.put("onLearning", cwT.measure(ce));
                    } catch (RuntimeException e) {
                        s.put("parseError", e.getMessage());
                    }
                    solutions.add(s);
                }
                String dlChoice = select(parsed.keySet().stream().toList(), k -> cwT.measure(parsed.get(k)), minCover);
                Map<String, OWLClassExpression> templates = new LinkedHashMap<>();
                for (int n = 1; n <= nMax; n++) {
                    templates.put("EtudiantActif and (aPasse min " + n + " EvaluationEchouee)", template(n));
                }
                String tplChoice = select(templates.keySet().stream().toList(), k -> cwT.measure(templates.get(k)), minCover);

                Map<String, Object> cycle = new LinkedHashMap<>();
                cycle.put("metadata", RunMetadata.collect(root, "E2/faisabilite-dllearner/relance", RunMetadata.ordered(
                        "note", "comparaison externe hors protocole ; aucun verdict d'E2 n'en dépend",
                        "dlLearner", "1.5.0 (processus séparé, OWL API 4.5.17, Jena 3.16)",
                        "algorithm", "celoe", "reasoner", "closed world reasoner sur HermiT",
                        "accuracyMethod", "fmeasure", "beta", BETA, "maxExecutionTimeInSeconds", seconds,
                        "selection", "précision maximale sur t, couverture >= " + minCover + " (règle de s4)",
                        "nMax", nMax, "cycle", t, "learning", learn.presentation())));
                cycle.put("learningBase", describe(learn));
                cycle.put("exitCode", exitCode);
                cycle.put("reevaluatedFromSavedOutput", reevaluate);
                cycle.put("wallSeconds", wall);
                cycle.put("dlLearnerSolutions", solutions);
                Map<String, Object> tpl = new LinkedHashMap<>();
                templates.forEach((k, ce) -> tpl.put(k, cwT.measure(ce)));
                cycle.put("s4TemplateOnLearning", tpl);
                cycle.put("selectedDlLearner", dlChoice);
                cycle.put("selectedTemplate", tplChoice);
                Map<String, Object> evaluation = null;
                if (t < E2Database.CYCLES.size()) {
                    Base next = export(c, features, E2Database.presentation(t + 1));
                    ClosedWorld cwN = new ClosedWorld(next);
                    evaluation = new LinkedHashMap<>();
                    evaluation.put("presentation", next.presentation());
                    evaluation.put("base", describe(next));
                    if (dlChoice != null) {
                        evaluation.put("dlLearner", cwN.measure(parse(next, dlChoice)));
                    }
                    if (tplChoice != null) {
                        evaluation.put("template", cwN.measure(templates.get(tplChoice)));
                    }
                    Map<String, Object> all = new LinkedHashMap<>();
                    for (String k : parsed.keySet()) {
                        all.put(k, cwN.measure(parse(next, k)));
                    }
                    evaluation.put("allDlLearnerSolutions", all);
                }
                cycle.put("evaluationNextCycle", evaluation);
                List<String> lines = output.lines().filter(l -> !l.isBlank()).toList();
                cycle.put("outputTail", lines.subList(Math.max(0, lines.size() - 40), lines.size()));
                json().writeValue(out.resolve("cycle-" + t + ".json").toFile(), cycle);

                for (String method : List.of("dllearner", "gabarit")) {
                    String expr = method.equals("dllearner") ? dlChoice : tplChoice;
                    Map<String, Object> onT = expr == null ? null : cwT.measure(
                            method.equals("dllearner") ? parsed.get(expr) : templates.get(expr));
                    @SuppressWarnings("unchecked")
                    Map<String, Object> onN = evaluation == null || expr == null ? null
                            : (Map<String, Object>) evaluation.get(method.equals("dllearner") ? "dlLearner" : "template");
                    Map<String, Object> row = RunMetadata.ordered("cycle", t, "learning", learn.presentation(),
                            "evaluation", evaluation == null ? null : evaluation.get("presentation"), "method", method,
                            "expression", expr, "onLearning", onT, "onNextCycle", onN,
                            "seconds", method.equals("dllearner") ? wall : null);
                    summary.add(row);
                    csv.append(t).append(',').append(learn.presentation()).append(',')
                            .append(evaluation == null ? "" : evaluation.get("presentation")).append(',').append(method)
                            .append(",\"").append(expr == null ? "" : expr).append("\",")
                            .append(field(onT, "precision")).append(',').append(field(onT, "cover")).append(',')
                            .append(field(onN, "precision")).append(',').append(field(onN, "recall")).append(',')
                            .append(field(onN, "fMeasure")).append(',').append(field(onN, "cover")).append(',')
                            .append(field(onN, "unregisteredBeforeMid")).append(',')
                            .append(field(still(onN), "precision")).append(',').append(field(still(onN), "recall")).append(',')
                            .append(field(still(onN), "cover")).append(',')
                            .append(method.equals("dllearner") ? String.format(Locale.ROOT, "%.1f", wall) : "")
                            .append('\n');
                }
                System.out.printf("[E2 DL-Learner] cycle %d (%s) : %d solutions en %.0f s ; DL-Learner retient %s ; gabarit %s%n",
                        t, learn.presentation(), solutions.size(), wall, dlChoice, tplChoice);
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metadata", RunMetadata.collect(root, "E2/faisabilite-dllearner/relance", RunMetadata.ordered(
                "note", "comparaison externe hors protocole ; aucun verdict d'E2 n'en dépend",
                "cycles", Arrays.stream(cycles).boxed().toList(), "beta", BETA, "maxExecutionTimeInSeconds", seconds,
                "couvertureMin", minCover, "nMax", nMax)));
        result.put("rows", summary);
        json().writeValue(out.resolve("synthese.json").toFile(), result);
        Files.writeString(out.resolve("synthese.csv"), csv, StandardCharsets.UTF_8);
    }

    /** Exporte la présentation : O^e, ABox à mi-présentation, exemples. */
    private static Base export(Connection c, OuladFeatures features, String presentation) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLDataFactory df = m.getOWLDataFactory();
        Set<OWLAxiom> axioms = new HashSet<>(E2Oulad.expert(ProjectRoot.locate()));
        Set<String> positives = new HashSet<>();
        Set<String> negatives = new HashSet<>();
        Set<String> known = new HashSet<>();
        Set<String> unregistered = new HashSet<>();
        List<Inscription> rows = features.of(presentation);
        for (Inscription i : rows) {
            OWLNamedIndividual ind = Vocabulary.inscription(i.module(), i.presentation(), i.student());
            axioms.add(df.getOWLClassAssertionAxiom(Vocabulary.cls("Etudiant"), ind));
            if (i.activeMid()) {
                OWLNamedIndividual act = df.getOWLNamedIndividual(IRI.create(ind.getIRI() + "_activite"));
                axioms.add(df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aActivite"), ind, act));
                axioms.add(df.getOWLClassAssertionAxiom(Vocabulary.cls("Activite"), act));
            }
            (i.atRisk() ? positives : negatives).add(ind.getIRI().toString());
            known.add(ind.getIRI().toString());
            if (i.unregisteredBeforeMid()) {
                unregistered.add(ind.getIRI().toString());
            }
        }
        int assessments = 0;
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT a.code_module, sa.id_student, sa.id_assessment, sa.score
                FROM studentAssessment sa
                JOIN assessments a ON a.id_assessment = sa.id_assessment
                JOIN courses co ON co.code_module = a.code_module AND co.code_presentation = a.code_presentation
                WHERE a.code_presentation = ? AND sa.date_submitted <= co.module_presentation_length / 2""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OWLNamedIndividual ind = Vocabulary.inscription(rs.getString(1), presentation, rs.getInt(2));
                    if (!known.contains(ind.getIRI().toString())) {
                        continue;
                    }
                    OWLNamedIndividual ev = df.getOWLNamedIndividual(
                            IRI.create(Vocabulary.INDIVIDUAL + "Evaluation_" + rs.getInt(3) + "_" + rs.getInt(2)));
                    int score = rs.getInt(4);
                    boolean failed = !rs.wasNull() && score < 40;
                    axioms.add(df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aPasse"), ind, ev));
                    axioms.add(df.getOWLClassAssertionAxiom(Vocabulary.cls(failed ? "EvaluationEchouee" : "Evaluation"), ev));
                    assessments++;
                }
            }
        }
        OWLOntology o = m.createOntology(axioms, IRI.create("http://fianarantsoa.mg/these/e2/dllearner/" + presentation));
        return new Base(presentation, m, o, positives, negatives, rows, unregistered, assessments);
    }

    private static String conf(Base b, int cycle, int seconds) {
        return "// Comparaison externe DL-Learner / s4 (E2), cycle " + cycle + " (" + b.presentation() + ").\n"
                + "ks.type = \"OWL File\"\nks.fileName = \"base.owl\"\n"
                + "base.type = \"OWL API Reasoner\"\nbase.sources = { ks }\nbase.reasonerImplementation = \"hermit\"\n"
                + "reasoner.type = \"closed world reasoner\"\nreasoner.sources = { ks }\nreasoner.reasonerComponent = base\n"
                + "acc.type = \"fmeasure\"\nacc.beta = " + BETA + "\n"
                + "lp.type = \"posNegStandard\"\nlp.accuracyMethod = acc\n"
                + "lp.positiveExamples = {" + quote(b.positives()) + "}\n"
                + "lp.negativeExamples = {" + quote(b.negatives()) + "}\n"
                + "alg.type = \"celoe\"\nalg.maxExecutionTimeInSeconds = " + seconds + "\n"
                + "alg.startClass = \"" + Vocabulary.EDU + "Etudiant\"\n";
    }

    private static Map<String, Object> describe(Base b) {
        return RunMetadata.ordered("presentation", b.presentation(), "axioms", b.ontology().getAxiomCount(),
                "inscriptions", b.rows().size(), "assessmentsMid", b.assessments(), "positives", b.positives().size(),
                "negatives", b.negatives().size(), "unregisteredBeforeMid", b.unregistered().size());
    }

    private static OWLClassExpression template(int n) {
        return DF.getOWLObjectIntersectionOf(Vocabulary.cls("EtudiantActif"),
                DF.getOWLObjectMinCardinality(n, Vocabulary.objectProperty("aPasse"),
                        Vocabulary.cls("EvaluationEchouee")));
    }

    /** Analyse une expression rendue par DL-Learner (syntaxe de Manchester, noms courts). */
    private static OWLClassExpression parse(Base b, String text) {
        ManchesterOWLSyntaxParser p = OWLManager.createManchesterParser();
        p.setDefaultOntology(b.ontology());
        BidirectionalShortFormProviderAdapter names = new BidirectionalShortFormProviderAdapter(
                b.manager(), Set.of(b.ontology()), new SimpleShortFormProvider());
        names.add(DF.getOWLThing());
        names.add(DF.getOWLNothing());
        p.setOWLEntityChecker(new ShortFormEntityChecker(names));
        p.setStringToParse(text);
        return p.parseClassExpression();
    }

    /** Règle de sélection de s4 : précision maximale, couverture au moins minCover ; premier rang en cas d'égalité. */
    private static String select(List<String> keys, java.util.function.Function<String, Map<String, Object>> measure,
                                 int minCover) {
        String best = null;
        double bestPrecision = -1;
        for (String k : keys) {
            Map<String, Object> mm = measure.apply(k);
            if (((Number) mm.get("cover")).intValue() >= minCover && (double) mm.get("precision") > bestPrecision) {
                best = k;
                bestPrecision = (double) mm.get("precision");
            }
        }
        return best;
    }

    /**
     * Modèle en monde clos d'une présentation, à la manière du « closed world reasoner » de DL-Learner : types nommés
     * inférés (HermiT), relations assertées étendues aux super-propriétés, négation par complément, {@code only} au sens
     * standard (vrai pour un individu sans successeur).
     */
    private static final class ClosedWorld {
        private final Base base;
        private final Set<OWLNamedIndividual> all;
        private final Map<OWLClass, Set<OWLNamedIndividual>> instances = new HashMap<>();
        private final Map<OWLObjectProperty, Map<OWLNamedIndividual, Set<OWLNamedIndividual>>> successors = new HashMap<>();
        private final Map<OWLObjectProperty, Map<OWLNamedIndividual, Set<OWLNamedIndividual>>> predecessors = new HashMap<>();
        private final Map<OWLClassExpression, Set<OWLNamedIndividual>> cache = new HashMap<>();

        ClosedWorld(Base b) {
            this.base = b;
            OWLOntology o = b.ontology();
            all = o.individualsInSignature().collect(java.util.stream.Collectors.toSet());
            OWLReasoner r = new ReasonerFactory().createReasoner(o);
            r.precomputeInferences(InferenceType.CLASS_HIERARCHY, InferenceType.CLASS_ASSERTIONS,
                    InferenceType.OBJECT_PROPERTY_HIERARCHY);
            o.classesInSignature().forEach(cls -> instances.put(cls,
                    r.getInstances(cls, false).entities().collect(java.util.stream.Collectors.toSet())));
            o.axioms(org.semanticweb.owlapi.model.AxiomType.OBJECT_PROPERTY_ASSERTION).forEach(
                    (OWLObjectPropertyAssertionAxiom a) -> {
                        if (a.getProperty().isAnonymous() || !a.getSubject().isNamed() || !a.getObject().isNamed()) {
                            return;
                        }
                        OWLObjectProperty p = a.getProperty().asOWLObjectProperty();
                        Set<OWLObjectProperty> sup = new HashSet<>(Set.of(p));
                        r.getSuperObjectProperties(p, false).entities()
                                .filter(e -> !e.isAnonymous() && !e.isOWLTopObjectProperty())
                                .forEach(e -> sup.add(e.asOWLObjectProperty()));
                        for (OWLObjectProperty q : sup) {
                            successors.computeIfAbsent(q, k -> new HashMap<>())
                                    .computeIfAbsent(a.getSubject().asOWLNamedIndividual(), k -> new HashSet<>())
                                    .add(a.getObject().asOWLNamedIndividual());
                            predecessors.computeIfAbsent(q, k -> new HashMap<>())
                                    .computeIfAbsent(a.getObject().asOWLNamedIndividual(), k -> new HashSet<>())
                                    .add(a.getSubject().asOWLNamedIndividual());
                        }
                    });
            r.dispose();
        }

        /** Mesures sur tous les exemples, et sur les seules inscriptions encore inscrites à mi-présentation. */
        Map<String, Object> measure(OWLClassExpression ce) {
            Set<OWLNamedIndividual> ext = eval(ce);
            Map<String, Object> m = measure(ext, false);
            m.put("unregisteredBeforeMid", ext.stream().filter(i -> base.unregistered().contains(i.getIRI().toString())).count());
            m.put("stillRegistered", measure(ext, true));
            return m;
        }

        private Map<String, Object> measure(Set<OWLNamedIndividual> ext, boolean stillRegistered) {
            Set<String> pos = base.positives();
            Set<String> neg = base.negatives();
            if (stillRegistered) {
                pos = new HashSet<>(pos);
                neg = new HashSet<>(neg);
                pos.removeAll(base.unregistered());
                neg.removeAll(base.unregistered());
            }
            long tp = 0;
            long fp = 0;
            for (OWLNamedIndividual i : ext) {
                String iri = i.getIRI().toString();
                if (pos.contains(iri)) {
                    tp++;
                } else if (neg.contains(iri)) {
                    fp++;
                }
            }
            double precision = tp + fp == 0 ? 0 : (double) tp / (tp + fp);
            double recall = pos.isEmpty() ? 0 : (double) tp / pos.size();
            return RunMetadata.ordered("precision", precision, "recall", recall,
                    "fMeasure", precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall),
                    "accuracy", (double) (tp + neg.size() - fp) / (pos.size() + neg.size()), "cover", tp + fp,
                    "truePositives", tp, "positives", pos.size(), "negatives", neg.size());
        }

        private Map<OWLNamedIndividual, Set<OWLNamedIndividual>> edges(OWLObjectPropertyExpression p) {
            if (p.isAnonymous()) {
                return predecessors.getOrDefault(p.getNamedProperty(), Map.of());
            }
            return successors.getOrDefault(p.asOWLObjectProperty(), Map.of());
        }

        private Set<OWLNamedIndividual> eval(OWLClassExpression ce) {
            Set<OWLNamedIndividual> hit = cache.get(ce);
            if (hit != null) {
                return hit;
            }
            Set<OWLNamedIndividual> res;
            if (ce.isOWLThing()) {
                res = all;
            } else if (ce.isOWLNothing()) {
                res = Set.of();
            } else if (ce instanceof OWLClass cls) {
                res = instances.getOrDefault(cls, Set.of());
            } else if (ce instanceof OWLObjectIntersectionOf and) {
                res = null;
                for (OWLClassExpression op : and.getOperandsAsList()) {
                    Set<OWLNamedIndividual> e = eval(op);
                    if (res == null) {
                        res = new HashSet<>(e);
                    } else {
                        res.retainAll(e);
                    }
                }
            } else if (ce instanceof OWLObjectUnionOf or) {
                res = new HashSet<>();
                for (OWLClassExpression op : or.getOperandsAsList()) {
                    res.addAll(eval(op));
                }
            } else if (ce instanceof OWLObjectComplementOf not) {
                res = new HashSet<>(all);
                res.removeAll(eval(not.getOperand()));
            } else if (ce instanceof OWLObjectSomeValuesFrom some) {
                res = count(some.getProperty(), eval(some.getFiller()), 1, Integer.MAX_VALUE);
            } else if (ce instanceof OWLObjectAllValuesFrom only) {
                // Sémantique standard : un individu sans successeur satisfait la restriction (vérifié sur les
                // exactitudes rapportées par DL-Learner, malgré la valeur par défaut SomeOnly annoncée).
                Set<OWLNamedIndividual> filler = eval(only.getFiller());
                res = new HashSet<>(all);
                for (Map.Entry<OWLNamedIndividual, Set<OWLNamedIndividual>> e : edges(only.getProperty()).entrySet()) {
                    if (!filler.containsAll(e.getValue())) {
                        res.remove(e.getKey());
                    }
                }
            } else if (ce instanceof OWLObjectCardinalityRestriction card) {
                Set<OWLNamedIndividual> filler = eval(card.getFiller());
                int n = card.getCardinality();
                if (ce instanceof OWLObjectMinCardinality) {
                    res = count(card.getProperty(), filler, n, Integer.MAX_VALUE);
                } else if (ce instanceof OWLObjectMaxCardinality) {
                    res = new HashSet<>(all);
                    res.removeAll(count(card.getProperty(), filler, n + 1, Integer.MAX_VALUE));
                } else if (ce instanceof OWLObjectExactCardinality) {
                    res = count(card.getProperty(), filler, n, n);
                } else {
                    throw new IllegalArgumentException("constructeur non pris en charge : " + ce);
                }
            } else {
                throw new IllegalArgumentException("constructeur non pris en charge : " + ce);
            }
            cache.put(ce, res);
            return res;
        }

        private Set<OWLNamedIndividual> count(OWLObjectPropertyExpression p, Set<OWLNamedIndividual> filler, int min,
                                              int max) {
            Set<OWLNamedIndividual> res = new HashSet<>();
            for (Map.Entry<OWLNamedIndividual, Set<OWLNamedIndividual>> e : edges(p).entrySet()) {
                int k = 0;
                for (OWLNamedIndividual s : e.getValue()) {
                    if (filler.contains(s)) {
                        k++;
                    }
                }
                if (k >= min && k <= max) {
                    res.add(e.getKey());
                }
            }
            return res;
        }
    }

    private static String quote(Set<String> iris) {
        StringBuilder sb = new StringBuilder();
        List<String> sorted = iris.stream().sorted().toList();
        for (int i = 0; i < sorted.size(); i++) {
            sb.append(i == 0 ? "\n  " : ",\n  ").append('"').append(sorted.get(i)).append('"');
        }
        return sb.append('\n').toString();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> still(Map<String, Object> m) {
        return m == null ? null : (Map<String, Object>) m.get("stillRegistered");
    }

    private static String field(Map<String, Object> m, String key) {
        if (m == null) {
            return "";
        }
        Object v = m.get(key);
        return v instanceof Double d ? String.format(Locale.ROOT, "%.4f", d) : String.valueOf(v);
    }

    private static double pct(String s) {
        return Double.parseDouble(s.replace(',', '.')) / 100;
    }

    private static ObjectMapper json() {
        return new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }
}
