package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.Justifications;
import mg.univfianar.these.cwmk.owlio.Reasoners;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import mg.univfianar.these.cwmk.transfo.AlignmentDegrees;
import mg.univfianar.these.cwmk.transfo.CaseStudy;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owl.explanation.api.Explanation;
import org.semanticweb.owl.explanation.api.ExplanationGenerator;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Expérience E1.7 — reproduction de l'illustration de la section 4.6.4.
 *
 * T_MD→K est appliquée au cas d'étude (hiérarchie Module → Programme → Domaine déclarée
 * stricte, D-19) ; on vérifie que la correspondance « décrit » de α5 : Programme ⊑ ≤1 rattachéÀ
 * est en conflit, que ProgrammeBidisciplinaire est insatisfiable dans Oe ∪ {α5}, et que la
 * justification calculée par owlexplanation est {β1, β2, β3, α5} (minimale : chaque sous-ensemble
 * strict laisse le concept satisfiable). Si la justification calculée diffère, c'est elle qui est
 * gardée (consigne de la section 4.6). Deux contrôles reprennent les réparations du texte :
 * hiérarchie non stricte (révision du schéma) et Oe sans β1–β3 (révision de l'ontologie).
 *
 * Sortie : results/E1.7-illustration.json.
 */
public final class E17Illustration {

    static final int MAX_JUSTIFICATIONS = 10;

    private E17Illustration() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        String ts = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        OWLDataFactory df = OWLManager.getOWLDataFactory();
        OWLClass programme = cls(df, "Programme");
        OWLClass bidisciplinaire = cls(df, "ProgrammeBidisciplinaire");
        OWLObjectProperty rattacheA = df.getOWLObjectProperty(IRI.create(CaseStudy.EDU + "rattacheA"));
        Map<String, OWLAxiom> labels = new LinkedHashMap<>();
        labels.put("β1", df.getOWLSubClassOfAxiom(bidisciplinaire, programme));
        labels.put("β2", df.getOWLSubClassOfAxiom(bidisciplinaire, df.getOWLObjectIntersectionOf(
                df.getOWLObjectSomeValuesFrom(rattacheA, cls(df, "STEM")),
                df.getOWLObjectSomeValuesFrom(rattacheA, cls(df, "SciencesSociales")))));
        labels.put("β3", df.getOWLDisjointClassesAxiom(cls(df, "STEM"), cls(df, "SciencesSociales")));

        // ------------------------------------------------------------ 1. hiérarchie stricte
        CaseStudy.Setup s = CaseStudy.load(root, layer, true);
        Run strict = transform(s, s.oeOwl(), ts);
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Object> main = new LinkedHashMap<>();
        EObject alpha5Corr = null;
        OWLAxiom alpha5 = null;
        KnowledgeToOwl toOwl = new KnowledgeToOwl(OWLManager.createOWLOntologyManager());
        for (AlignmentDegrees.Verdict v : strict.verdicts().values()) {
            EObject target = (EObject) CwmObjects.get(v.correspondence(), "target");
            if (v.axiom().isEmpty()) {
                continue;
            }
            OWLAxiom ax = toOwl.toAxiom(target).getAxiomWithoutAnnotations();
            if (ax.isOfType(org.semanticweb.owlapi.model.AxiomType.SUBCLASS_OF)
                    && ((org.semanticweb.owlapi.model.OWLSubClassOfAxiom) ax).getSubClass().equals(programme)
                    && ((org.semanticweb.owlapi.model.OWLSubClassOfAxiom) ax).getSuperClass()
                    .getClassExpressionType() == org.semanticweb.owlapi.model.ClassExpressionType.OBJECT_MAX_CARDINALITY) {
                alpha5Corr = v.correspondence();
                alpha5 = ax;
                main.put("alpha5", ax.toString());
                main.put("alpha5Source", Md2k.name((EObject) CwmObjects.get(v.correspondence(), "source")));
                main.put("degree", v.degree());
                main.put("newlyUnsatisfiable", v.newlyUnsatisfiable());
            }
        }
        if (alpha5 == null) {
            throw new IllegalStateException("α5 non produit par T_MD->K (hiérarchie stricte)");
        }
        labels.put("α5", alpha5);
        main.put("degreeAsExpected", "conflict".equals(main.get("degree")));
        main.put("bidisciplinaryUnsatisfiable", ((List<?>) main.get("newlyUnsatisfiable")).contains(bidisciplinaire.getIRI().toString()));

        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology withAlpha5 = m.createOntology(s.oeOwl().axioms());
        m.addAxiom(withAlpha5, alpha5);
        OWLAxiom entailment = df.getOWLSubClassOfAxiom(bidisciplinaire, df.getOWLNothing());
        long t = System.nanoTime();
        ExplanationGenerator<OWLAxiom> generator = Justifications.factory(new ReasonerFactory())
                .createExplanationGenerator(withAlpha5);
        Set<Explanation<OWLAxiom>> explanations = generator.getExplanations(entailment, MAX_JUSTIFICATIONS);
        double justificationMs = (System.nanoTime() - t) / 1e6;
        Set<OWLAxiom> expected = new HashSet<>(labels.values());
        List<Map<String, Object>> computed = new ArrayList<>();
        for (Explanation<OWLAxiom> e : explanations) {
            Set<OWLAxiom> axioms = e.getAxioms().stream().<OWLAxiom>map(a -> a.getAxiomWithoutAnnotations()).collect(Collectors.toSet());
            List<String> named = axioms.stream().map(a -> label(labels, a)).sorted().toList();
            computed.add(RunMetadata.ordered("axioms", named, "size", axioms.size(), "equalsExpected", axioms.equals(expected),
                    "minimal", minimal(axioms, bidisciplinaire)));
        }
        main.put("expectedJustification", List.of("β1", "β2", "β3", "α5"));
        main.put("computedJustifications", computed);
        main.put("justificationCount", computed.size());
        main.put("justificationAsExpected", computed.size() == 1 && Boolean.TRUE.equals(computed.get(0).get("equalsExpected")));
        main.put("justificationMs", justificationMs);
        // D-39 : la justification est attachée à la correspondance (valeur étiquetée), faute de trace de vérification.
        if (!computed.isEmpty()) {
            EObject tag = s.objects().create("Core::TaggedValue", null);
            CwmObjects.set(tag, "tag", "justification");
            CwmObjects.set(tag, "value", computed.get(0).get("axioms").toString());
            CwmObjects.add(alpha5Corr, "taggedValue", tag);
            main.put("recordedOn", "taggedValue « justification » de la correspondance " + alpha5Corr.eClass().getName());
        }
        main.put("alignmentSummary", summary(strict.verdicts()));
        // Croisement des raisonneurs (D-45) : degré de α5, insatisfiabilité et justification selon Openllet.
        Map<EObject, AlignmentDegrees.Verdict> second = new AlignmentDegrees(s.oeOwl(), Reasoners.OPENLLET.factory(), false)
                .apply(strict.ctx());
        AlignmentDegrees.Verdict alpha5Second = second.get(alpha5Corr);
        var openllet = Reasoners.OPENLLET.factory().createReasoner(withAlpha5);
        boolean unsatSecond = !openllet.isSatisfiable(bidisciplinaire);
        openllet.dispose();
        Set<Explanation<OWLAxiom>> explanations2 = Justifications.factory(Reasoners.OPENLLET.factory())
                .createExplanationGenerator(withAlpha5).getExplanations(entailment, MAX_JUSTIFICATIONS);
        List<List<String>> computed2 = explanations2.stream().map(e -> e.getAxioms().stream()
                .<OWLAxiom>map(a -> a.getAxiomWithoutAnnotations()).map(a -> label(labels, a)).sorted().toList()).toList();
        Set<Set<String>> named1 = computed.stream().map(c -> Set.copyOf((List<String>) c.get("axioms"))).collect(Collectors.toSet());
        Set<Set<String>> named2 = computed2.stream().map(Set::copyOf).collect(Collectors.toSet());
        main.put("crossCheck", RunMetadata.ordered("secondReasoner", Reasoners.OPENLLET.name(),
                "degree", alpha5Second == null ? null : alpha5Second.degree(),
                "bidisciplinaryUnsatisfiable", unsatSecond, "justifications", computed2,
                "sameDegree", alpha5Second != null && alpha5Second.degree().equals(main.get("degree")),
                "sameJustifications", named1.equals(named2),
                "alignmentDisagreements", strict.verdicts().entrySet().stream()
                        .filter(e -> second.get(e.getKey()) == null || !second.get(e.getKey()).degree().equals(e.getValue().degree()))
                        .count()));
        out.put("strictHierarchy", main);
        System.out.println("[E1.7] α5 " + main.get("degree") + " ; insatisfiables " + main.get("newlyUnsatisfiable")
                + " ; justifications " + computed);

        // ------------------------------------------------------------ 2. réparation du schéma : hiérarchie non stricte
        CaseStudy.Setup ns = CaseStudy.load(root, layer, false);
        Run nonStrict = transform(ns, ns.oeOwl(), ts);
        boolean alpha5Produced = nonStrict.verdicts().values().stream().anyMatch(v -> v.axiom().contains("ObjectMaxCardinality(1")
                && v.axiom().contains("rattacheA"));
        out.put("repairSchemaNonStrict", RunMetadata.ordered("alpha5Produced", alpha5Produced,
                "conflicts", nonStrict.verdicts().values().stream().filter(v -> v.degree().equals("conflict")).count(),
                "bidisciplinarySatisfiable", satisfiable(ns.oeOwl(), List.of(), bidisciplinaire),
                "alignmentSummary", summary(nonStrict.verdicts())));

        // ------------------------------------------------------------ 3. réparation de l'ontologie : Oe sans β1–β3
        OWLOntologyManager m2 = OWLManager.createOWLOntologyManager();
        OWLOntology reduced = m2.createOntology(s.oeOwl().axioms());
        List.of("β1", "β2", "β3").forEach(b -> m2.removeAxiom(reduced, labels.get(b)));
        CaseStudy.Setup s3 = CaseStudy.load(root, layer, true);
        Run withoutBeta = transform(s3, reduced, ts);
        String alpha5Degree = withoutBeta.verdicts().values().stream().filter(v -> v.axiom().contains("ObjectMaxCardinality(1")
                && v.axiom().contains("rattacheA")).map(AlignmentDegrees.Verdict::degree).findFirst().orElse(null);
        out.put("repairOntologyWithoutBeta", RunMetadata.ordered("alpha5Degree", alpha5Degree,
                "conflicts", withoutBeta.verdicts().values().stream().filter(v -> v.degree().equals("conflict")).count(),
                "alignmentSummary", summary(withoutBeta.verdicts())));

        Map<String, Object> config = RunMetadata.ordered("ontology", "spec/ontologie-cas-etude.ofn",
                "alignment", "data/alignement-cas-etude.csv", "tables", CaseStudy.TABLES_4_8.stream().sorted().toList(),
                "hierarchy", "Module -> Programme -> Domaine", "maxJustifications", MAX_JUSTIFICATIONS,
                "explanation", "owlexplanation 5.0.0, boîte noire, HermiT");
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("metadata", RunMetadata.collect(root, "E1.7/illustration", config));
        doc.putAll(out);
        boolean ok = Boolean.TRUE.equals(main.get("degreeAsExpected")) && Boolean.TRUE.equals(main.get("bidisciplinaryUnsatisfiable"))
                && Boolean.TRUE.equals(main.get("justificationAsExpected"));
        doc.put("verdict", ok ? "conforme" : "écart");
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E1.7-illustration.json").toFile(), doc);
        System.out.println("[E1.7] verdict : " + doc.get("verdict") + " ; contrôles : " + out.get("repairSchemaNonStrict") + " / "
                + out.get("repairOntologyWithoutBeta"));
    }

    public record Run(TransfoContext ctx, Map<EObject, AlignmentDegrees.Verdict> verdicts) {
    }

    public static Run transform(CaseStudy.Setup s, OWLOntology oe, String ts) throws Exception {
        TransfoContext ctx = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "schéma CWM", ts, s.alignment(), s.existingRoots());
        new Md2k(ctx, new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false)).run(s.cwmRoots());
        return new Run(ctx, new AlignmentDegrees(oe).apply(ctx));
    }

    /** Aucun sous-ensemble strict (obtenu en retirant un axiome) ne rend le concept insatisfiable. */
    static boolean minimal(Set<OWLAxiom> justification, OWLClass c) throws Exception {
        for (OWLAxiom a : justification) {
            List<OWLAxiom> rest = justification.stream().filter(x -> !x.equals(a)).toList();
            OWLOntology o = OWLManager.createOWLOntologyManager().createOntology(rest.stream());
            OWLReasoner r = new ReasonerFactory().createReasoner(o);
            try {
                if (!r.isSatisfiable(c)) {
                    return false;
                }
            } finally {
                r.dispose();
            }
        }
        return true;
    }

    static boolean satisfiable(OWLOntology base, List<OWLAxiom> extra, OWLClass c) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(base.axioms());
        m.addAxioms(o, extra.stream());
        OWLReasoner r = new ReasonerFactory().createReasoner(o);
        try {
            return r.isSatisfiable(c);
        } finally {
            r.dispose();
        }
    }

    static Map<String, Long> summary(Map<EObject, AlignmentDegrees.Verdict> verdicts) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (String d : List.of("aligned", "compatible", "conflict", "unchecked")) {
            m.put(d, verdicts.values().stream().filter(v -> v.degree().equals(d)).count());
        }
        return m;
    }

    private static String label(Map<String, OWLAxiom> labels, OWLAxiom a) {
        return labels.entrySet().stream().filter(e -> e.getValue().equals(a)).map(Map.Entry::getKey).findFirst()
                .orElse(a.toString());
    }

    private static OWLClass cls(OWLDataFactory df, String name) {
        return df.getOWLClass(IRI.create(CaseStudy.EDU + name));
    }
}
