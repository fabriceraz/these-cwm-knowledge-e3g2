package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import mg.univfianar.these.cwmk.owlio.OntologyFiles;
import mg.univfianar.these.cwmk.owlio.RoundTrip;
import mg.univfianar.these.cwmk.owlio.RoundTrip.AxiomRow;
import mg.univfianar.these.cwmk.owlio.RoundTrip.Entailed;
import mg.univfianar.these.cwmk.owlio.SyntheticCorpus;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLOntology;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Expérience E1.4 — aller-retour OWL 2 → couche Knowledge (XMI) → OWL 2 (proposition 4.5 (i)).
 *
 * Corpus : (a) l'ontologie du cas d'étude ; (b) les ontologies déposées dans data/ontologies/
 * (s'il y en a) ; (c) le corpus synthétique, un axiome par construction OWL 2 DL, dans et hors F_K.
 * Pour chaque axiome : préservation syntaxique et logique (HermiT) ; réciproquement, aucun
 * axiome ajouté. Les invariants de la couche (versions adaptée et corrigée) sont évalués sur
 * chaque modèle intermédiaire.
 *
 * Sorties : results/E1.4-allerretour-K.csv (une ligne par axiome), results/E1.4-synthese.csv
 * (par corpus, catégorie et type d'axiome), results/E1.4-allerretour-K.json ; modèles
 * intermédiaires dans models/generated/e14/.
 */
public final class E14RoundTripOwl {

    static final String CASE_STUDY = "spec/ontologie-cas-etude.ofn";
    static final String EXTERNAL = "data/ontologies";

    private E14RoundTripOwl() {
    }

    record Run(String corpus, String id, String construct, String category, String probe, RoundTrip.Report report,
               Map<String, Object> ocl) {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        Path models = Files.createDirectories(root.resolve("models/generated/e14"));

        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> metamodel = new ArrayList<>(layer.knowledge());
        metamodel.add(0, layer.cwm());
        RoundTrip roundTrip = new RoundTrip(new CwmObjects(layer.cwm(), layer.knowledge()), metamodel);
        KnowledgeInvariants invariants = new KnowledgeInvariants(
                Files.readString(root.resolve("spec/knowledge-layer.ocl"), StandardCharsets.UTF_8), layer.cwm(), layer.knowledge());

        List<Run> runs = new ArrayList<>();
        // (a) cas d'étude
        runs.add(run(roundTrip, invariants, metamodel, models, "cas-etude", "cas-etude", "ontologie du cas d'étude",
                "cas d'étude", null, OntologyFiles.load(root.resolve(CASE_STUDY))));
        // (b) ontologies externes
        List<Path> external = new ArrayList<>();
        Path ext = root.resolve(EXTERNAL);
        if (Files.isDirectory(ext)) {
            try (Stream<Path> s = Files.list(ext)) {
                s.filter(p -> p.toString().matches(".*\\.(owl|ofn|ttl|rdf|omn|owx)$")).sorted().forEach(external::add);
            }
        }
        for (Path p : external) {
            String name = p.getFileName().toString().replaceAll("\\.[^.]+$", "");
            runs.add(run(roundTrip, invariants, metamodel, models, "externe", name, name, "externe", null,
                    OntologyFiles.load(p)));
        }
        // (c) corpus synthétique
        for (SyntheticCorpus.Case c : SyntheticCorpus.build(OWLManager.createOWLOntologyManager())) {
            runs.add(run(roundTrip, invariants, metamodel, models, "synthetique", c.id(), c.construct(), c.category(),
                    c.probe().toString(), c.ontology()));
        }

        // ------------------------------------------------------------ ligne par axiome
        StringBuilder perAxiom = new StringBuilder(
                "corpus,ontology,construct,category,probe,axiom_type,logical,status,syntactic,entailed,reason,axiom,entailed_openllet\n");
        // (corpus, catégorie, type) -> compteurs
        Map<String, int[]> synthesis = new TreeMap<>();
        for (Run r : runs) {
            for (AxiomRow a : r.report().rows()) {
                boolean probe = r.probe() == null || r.probe().equals(a.axiom());
                perAxiom.append(String.join(",", r.corpus(), r.id(), q(r.construct()), q(r.category()), "" + probe,
                        a.axiomType(), "" + a.logical(), a.status(), "" + a.syntactic(), a.entailed().name(), q(a.reason()),
                        q(a.axiom()), a.entailedSecond().name())).append('\n');
                if (!probe) {
                    continue; // pour le corpus synthétique, la synthèse ne porte que sur l'axiome sonde
                }
                String key = r.corpus() + "|" + r.category() + "|" + (r.corpus().equals("synthetique") ? r.construct() : a.axiomType());
                int[] c = synthesis.computeIfAbsent(key, k -> new int[10]);
                c[0]++;
                c[1] += a.logical() ? 1 : 0;
                c[2] += a.syntactic() ? 1 : 0;
                c[3 + a.entailed().ordinal()]++; // 3 YES, 4 NO, 5 NA
                c[6 + statusIndex(a.status())]++; // 6 SUPPORTED, 7 REWRITTEN, 8 PARTIAL, 9 UNSUPPORTED
            }
        }
        StringBuilder synth = new StringBuilder("corpus,category,axiom_type,axioms,logical,syntactic_preserved,"
                + "entailed_yes,entailed_no,entailed_na,supported,rewritten,partial,unsupported\n");
        for (Map.Entry<String, int[]> e : synthesis.entrySet()) {
            String[] k = e.getKey().split("\\|", 3);
            int[] c = e.getValue();
            synth.append(String.join(",", k[0], q(k[1]), q(k[2]))).append(',');
            StringBuilder nums = new StringBuilder();
            for (int x : c) {
                nums.append(nums.isEmpty() ? "" : ",").append(x);
            }
            synth.append(nums).append('\n');
        }

        // ------------------------------------------------------------ synthèse JSON
        Map<String, Object> byCategory = new LinkedHashMap<>();
        for (Run r : runs) {
            List<AxiomRow> rows = r.report().rows().stream()
                    .filter(a -> r.probe() == null || r.probe().equals(a.axiom())).toList();
            @SuppressWarnings("unchecked")
            Map<String, Object> cat = (Map<String, Object>) byCategory.computeIfAbsent(r.category(),
                    k -> RunMetadata.ordered("axioms", 0, "logical", 0, "syntacticPreserved", 0, "logicallyPreserved", 0,
                            "notPreserved", 0, "undecidedByReasoner", 0, "logicallyPreservedOpenllet", 0,
                            "notPreservedOpenllet", 0, "undecidedByOpenllet", 0, "reasonerDisagreements", 0));
            for (AxiomRow a : rows) {
                inc(cat, "axioms");
                if (a.logical()) {
                    inc(cat, "logical");
                }
                if (a.syntactic()) {
                    inc(cat, "syntacticPreserved");
                }
                if (a.entailed() == Entailed.YES) {
                    inc(cat, "logicallyPreserved");
                } else if (a.entailed() == Entailed.NA) {
                    if (a.logical()) {
                        inc(cat, "undecidedByReasoner");
                    }
                } else {
                    inc(cat, "notPreserved");
                }
                if (a.logical()) {
                    // Croisement des raisonneurs (D-45) : Openllet sur les mêmes implications.
                    inc(cat, switch (a.entailedSecond()) {
                        case YES -> "logicallyPreservedOpenllet";
                        case NO -> "notPreservedOpenllet";
                        default -> "undecidedByOpenllet";
                    });
                    if (a.entailed() != Entailed.NA && a.entailedSecond() != Entailed.NA && a.entailed() != a.entailedSecond()) {
                        inc(cat, "reasonerDisagreements");
                    }
                }
            }
        }
        List<Map<String, Object>> perOntology = new ArrayList<>();
        for (Run r : runs) {
            RoundTrip.Report p = r.report();
            perOntology.add(RunMetadata.ordered("corpus", r.corpus(), "id", r.id(), "construct", r.construct(),
                    "category", r.category(), "iri", p.ontologyIri(), "sourceAxioms", p.sourceAxioms(),
                    "sourceLogicalAxioms", p.sourceLogicalAxioms(), "resultAxioms", p.resultAxioms(),
                    "resultLogicalAxioms", p.resultLogicalAxioms(), "sourceConsistent", p.sourceConsistent(),
                    "resultConsistent", p.resultConsistent(), "modelObjects", p.modelObjects(),
                    "reverseNotEntailed", p.reverseNotEntailed(), "reverseUndecided", p.reverseNa(),
                    "extraAxioms", p.reverseExtra(), "sourceConsistentOpenllet", p.sourceConsistentSecond(),
                    "resultConsistentOpenllet", p.resultConsistentSecond(), "reverseNotEntailedOpenllet",
                    p.reverseNotEntailedSecond(), "reasonerDisagreements", p.reasonerDisagreements(), "oclInvariants", r.ocl()));
        }
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("caseStudyOntology", CASE_STUDY);
        config.put("caseStudySha256", sha256(root.resolve(CASE_STUDY)));
        config.put("externalOntologiesDirectory", EXTERNAL);
        config.put("externalOntologies", external.size());
        config.put("syntheticCases", runs.stream().filter(r -> r.corpus().equals("synthetique")).count());
        config.put("reasoner", "HermiT " + RunMetadata.toolVersions().get("hermit"));
        config.put("secondReasoner", mg.univfianar.these.cwmk.owlio.Reasoners.OPENLLET.name());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.4/aller-retour-K", config));
        out.put("byCategory", byCategory);
        out.put("ontologies", perOntology);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E1.4-allerretour-K.json").toFile(), out);
        Files.writeString(results.resolve("E1.4-allerretour-K.csv"), perAxiom, StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E1.4-synthese.csv"), synth, StandardCharsets.UTF_8);

        StringBuilder line = new StringBuilder("[E1.4] ");
        byCategory.forEach((k, v) -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) v;
            line.append(k).append(" : ").append(m.get("logicallyPreserved")).append('/').append(m.get("logical"))
                    .append(" logiques préservés, ").append(m.get("syntacticPreserved")).append('/').append(m.get("axioms"))
                    .append(" identiques ; ");
        });
        System.out.println(line + "résultats dans " + results);
    }

    private static Run run(RoundTrip roundTrip, KnowledgeInvariants invariants, List<EPackage> metamodel, Path models,
                           String corpus, String id, String construct, String category, String probe, OWLOntology o)
            throws Exception {
        Path xmi = models.resolve(id + ".xmi");
        RoundTrip.Report report = roundTrip.run(o, xmi);
        Resource reloaded = ModelFiles.load(xmi, metamodel);
        Map<String, Object> ocl = new LinkedHashMap<>();
        for (Variant v : List.of(Variant.ADAPTED, Variant.CORRECTED)) {
            int evaluated = 0;
            int notAccepted = 0;
            Map<String, Object> rejected = new LinkedHashMap<>();
            for (Map.Entry<String, int[]> e : invariants.evaluateAll(reloaded.getResourceSet(), v).entrySet()) {
                evaluated += e.getValue()[0];
                notAccepted += e.getValue()[2] + e.getValue()[3];
                if (e.getValue()[2] + e.getValue()[3] > 0) {
                    rejected.put(e.getKey(), e.getValue()[2] + e.getValue()[3]);
                }
            }
            ocl.put(v.name(), RunMetadata.ordered("evaluated", evaluated, "notAccepted", notAccepted, "byInvariant", rejected));
        }
        return new Run(corpus, id, construct, category, probe, report, ocl);
    }

    private static int statusIndex(String status) {
        return switch (status) {
            case "SUPPORTED" -> 0;
            case "REWRITTEN" -> 1;
            case "PARTIAL" -> 2;
            default -> 3;
        };
    }

    private static void inc(Map<String, Object> m, String key) {
        m.put(key, (Integer) m.get(key) + 1);
    }

    private static String q(String s) {
        return "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\"";
    }

    private static String sha256(Path file) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
