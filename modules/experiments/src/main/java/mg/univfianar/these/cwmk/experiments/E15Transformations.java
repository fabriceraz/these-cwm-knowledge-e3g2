package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import mg.univfianar.these.cwmk.transfo.AlignmentDegrees;
import mg.univfianar.these.cwmk.transfo.CaseStudy;
import mg.univfianar.these.cwmk.transfo.FmdRoundTrip;
import mg.univfianar.these.cwmk.transfo.K2md;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.RuleId;
import mg.univfianar.these.cwmk.transfo.Table48;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Expérience E1.5 — transformations CWM ↔ couche Knowledge (tableaux 4.6 et 4.7, proposition 4.5 (ii)).
 *
 * <ol>
 *   <li>cas d'étude (code 4.9 et dimension Module) : T_MD→K, degrés d'alignement par rapport à Oe,
 *       comparaison au tableau 4.8 ;</li>
 *   <li>aller-retour K→MD→K sur des axiomes de F_MD (K1–K6) et hors F_MD ;</li>
 *   <li>schéma d'OULAD : T_MD→K sur toutes les tables, puis aller-retour avec K5 effective ;</li>
 *   <li>nomenclature métier synthétique (règles N1–N3) et option O4 ;</li>
 *   <li>invariants de la couche (codes 4.1–4.7, versions adaptée et corrigée) sur tout le produit ;</li>
 *   <li>temps de T_MD→K et de T_K→MD selon la taille du schéma (échauffement, médiane).</li>
 * </ol>
 * Sorties : results/E1.5-*.csv, results/E1.5-transformations.json ; modèles dans models/generated/e15/.
 */
public final class E15Transformations {

    static final int[] SIZES = {10, 50, 100, 250, 500};
    static final int WARMUP = 2;
    static final int RUNS = 5;

    private E15Transformations() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        Path models = Files.createDirectories(root.resolve("models/generated/e15"));
        String ts = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        String spec = Files.readString(root.resolve("spec/knowledge-layer.ocl"), StandardCharsets.UTF_8);
        Map<String, Object> out = new LinkedHashMap<>();

        // ------------------------------------------------------------ 1. cas d'étude
        CaseStudy.Setup s = CaseStudy.load(root);
        Md2k.Config caseConfig = new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false);
        TransfoContext pass1 = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "schéma CWM", ts, s.alignment(),
                s.existingRoots());
        long t0 = System.nanoTime();
        new Md2k(pass1, caseConfig).run(s.cwmRoots());
        long md2kNanos = System.nanoTime() - t0;
        t0 = System.nanoTime();
        Map<EObject, AlignmentDegrees.Verdict> verdicts = new AlignmentDegrees(s.oeOwl()).apply(pass1);
        long alignNanos = System.nanoTime() - t0;
        List<Table48.Row> table = Table48.compare(s, pass1);
        // Croisement des raisonneurs (D-45) : degrés recalculés par Openllet, sans les enregistrer.
        Map<EObject, AlignmentDegrees.Verdict> second = new AlignmentDegrees(s.oeOwl(),
                mg.univfianar.these.cwmk.owlio.Reasoners.OPENLLET.factory(), false).apply(pass1);
        List<Map<String, Object>> alignmentDisagreements = new ArrayList<>();
        for (Map.Entry<EObject, AlignmentDegrees.Verdict> e : verdicts.entrySet()) {
            AlignmentDegrees.Verdict o = second.get(e.getKey());
            if (o == null || !o.degree().equals(e.getValue().degree())) {
                alignmentDisagreements.add(RunMetadata.ordered("axiom", e.getValue().axiom(), "hermit", e.getValue().degree(),
                        "openllet", o == null ? null : o.degree()));
            }
        }

        // ------------------------------------------------------------ 2. aller-retour F_MD (cas d'étude)
        FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(s.objects(), pass1, CaseStudy.SCHEMA_NS);
        EObject evaluation = b.sym(s.relational().tables().get("Evaluation"));
        EObject idEval = b.sym(s.relational().columns().get("Evaluation.id_eval"));
        EObject note = b.sym(s.relational().columns().get("Evaluation.note"));
        EObject concerne = b.entity("Ontology::ObjectProperty", CaseStudy.SCHEMA_NS + "concerne");
        EObject module = b.entity("Ontology::AtomicClass", CaseStudy.EDU + "Module");
        b.subClassOf("F1", "K1", b.thing(), b.all(idEval, b.facetRange("integer", "minInclusive", "1")))
                .disjoint("F2", "K2", evaluation, module)
                .subClassOf("F3", "K3", evaluation, b.maxOne(concerne))
                .hasKey("F4", "K4", evaluation, note)
                .subClassOf("F5", "K5", evaluation, b.some(note, b.datatype("decimal")))
                .subClassOf("F6", "K6", b.newClass(CaseStudy.EDU + "ModuleARisque"), module)
                .subClassOf("H1", "hors F_MD", evaluation,
                        b.all(concerne, b.entity("Ontology::AtomicClass", CaseStudy.EDU + "EtudiantActif")))
                .subClassOf("H2", "hors F_MD", b.entity("Ontology::AtomicClass", CaseStudy.EDU + "EvaluationEchouee"),
                        b.entity("Ontology::AtomicClass", CaseStudy.EDU + "Evaluation"));
        List<EObject> existing = new ArrayList<>(s.existingRoots());
        existing.addAll(pass1.roots());
        existing.addAll(b.roots());
        FmdRoundTrip.Report caseRoundTrip = FmdRoundTrip.run(s.objects(), s.cwmRoots(), existing, b, s.alignment(),
                caseConfig, CaseStudy.SCHEMA_NS, ts);

        // ------------------------------------------------------------ 4. nomenclature (N1–N3) et option O4
        KnowledgeMetamodel.Layer layer = s.layer();
        EObject glossary = nomenclature(s.objects());
        TransfoContext nCtx = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "nomenclature", ts, Map.of(), List.of());
        new Md2k(nCtx, Md2k.Config.all()).run(List.of(glossary));
        CaseStudy.Setup s4 = CaseStudy.load(root, layer);
        TransfoContext o4Ctx = new TransfoContext(s4.objects(), CaseStudy.SCHEMA_NS, "option O4", ts, s4.alignment(),
                s4.existingRoots());
        new Md2k(o4Ctx, new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), true)).run(s4.cwmRoots());

        // ------------------------------------------------------------ 5. invariants sur le produit du cas d'étude
        KnowledgeInvariants invariants = new KnowledgeInvariants(spec, layer.cwm(), layer.knowledge());
        List<EObject> caseAll = new ArrayList<>(existing);
        Resource caseResource = CaseStudy.gather(caseAll);
        Map<String, Object> caseOcl = ocl(invariants, caseResource);
        Map<String, Object> nOcl = ocl(invariants, CaseStudy.gather(withRoots(List.of(glossary), nCtx)));
        Map<String, Object> o4Ocl = ocl(invariants, CaseStudy.gather(withRoots(s4.existingRoots(), o4Ctx)));
        ModelFiles.save(models.resolve("cas-etude.xmi"), caseResource.getContents());

        // ------------------------------------------------------------ 3. OULAD
        RelationalImporter.Result oulad;
        OuladDatabase.Loaded loaded = OuladDatabase.openFull();
        try (Connection c = loaded.connection()) {
            oulad = new RelationalImporter(s.objects()).importSchema(c, "oulad", "PUBLIC");
        }
        OlapModels.Result ouladOlap = OlapModels.moduleDimension(s.objects(), "ouladOlap", OlapModels.MODULE_HIERARCHY, true);
        List<EObject> ouladRoots = List.of(oulad.catalog(), ouladOlap.schema());
        String ouladNs = "http://fianarantsoa.mg/these/oulad#";
        TransfoContext ouladCtx = new TransfoContext(s.objects(), ouladNs, "schéma OULAD", ts, Map.of(), List.of());
        t0 = System.nanoTime();
        new Md2k(ouladCtx, Md2k.Config.all()).run(ouladRoots);
        long ouladNanos = System.nanoTime() - t0;
        FmdRoundTrip.Builder ob = new FmdRoundTrip.Builder(s.objects(), ouladCtx, ouladNs);
        EObject cStudentAssessment = ob.sym(oulad.tables().get("studentAssessment"));
        EObject uScore = ob.sym(oulad.columns().get("studentAssessment.score"));
        EObject uCredits = ob.sym(oulad.columns().get("studentInfo.studied_credits"));
        EObject uActivity = ob.sym(oulad.columns().get("vle.activity_type"));
        EObject cVle = ob.sym(oulad.tables().get("vle"));
        EObject cRegistration = ob.sym(oulad.tables().get("studentRegistration"));
        EObject rRegistration = ob.sym(Md2kAccess.foreignKeys(oulad.tables().get("studentRegistration")).get(0));
        EObject cModule = ob.sym(ouladOlap.elements().get("dimension:Module"));
        ob.subClassOf("F1", "K1", ob.thing(), ob.all(uCredits, ob.facetRange("integer", "minInclusive", "0")))
                .disjoint("F2", "K2", cVle, ob.sym(oulad.tables().get("assessments")))
                .subClassOf("F3", "K3", cRegistration, ob.maxOne(rRegistration))
                .hasKey("F4", "K4", cVle, uActivity)
                .subClassOf("F5", "K5", cStudentAssessment, ob.some(uScore, ob.datatype("integer")))
                .subClassOf("F6", "K6", ob.newClass(ouladNs + "ModuleSTEM"), cModule)
                .subClassOf("H1", "hors F_MD", cRegistration, ob.all(rRegistration, ob.newClass(ouladNs + "Inconnu")));
        List<EObject> ouladExisting = new ArrayList<>(ouladRoots);
        ouladExisting.addAll(ouladCtx.roots());
        ouladExisting.addAll(ob.roots());
        FmdRoundTrip.Report ouladRoundTrip = FmdRoundTrip.run(s.objects(), ouladRoots, ouladExisting, ob, Map.of(),
                Md2k.Config.all(), ouladNs, ts);
        Map<String, Object> ouladOcl = ocl(invariants, CaseStudy.gather(ouladExisting));

        // ------------------------------------------------------------ 6. temps selon la taille du schéma
        List<Map<String, Object>> timings = new ArrayList<>();
        for (int n : SIZES) {
            timings.add(timing(s.objects(), n));
        }

        // ------------------------------------------------------------ sorties
        StringBuilder t48 = new StringBuilder("ligne,element,regle,attendu,observe,conforme\n");
        table.forEach(r -> t48.append(String.join(",", r.id(), q(r.element()), r.rule(), q(r.expected()), q(r.observed()),
                "" + r.match())).append('\n'));
        StringBuilder rules = new StringBuilder("corpus,regle,applications,symboles_nouveaux,axiomes,structures,correspondances,traces\n");
        appendCounts(rules, "cas-etude", pass1);
        appendCounts(rules, "oulad", ouladCtx);
        appendCounts(rules, "nomenclature", nCtx);
        appendCounts(rules, "cas-etude-O4", o4Ctx);
        StringBuilder fmd = new StringBuilder("corpus,id,attendu,regle_appliquee,structure_k2md,preserve,axiome\n");
        appendRoundTrip(fmd, "cas-etude", caseRoundTrip);
        appendRoundTrip(fmd, "oulad", ouladRoundTrip);
        StringBuilder times = new StringBuilder("tables,colonnes,objets_cwm,axiomes_produits,correspondances,md2k_ms_mediane,"
                + "k2md_axiomes,k2md_ms_mediane\n");
        for (Map<String, Object> t : timings) {
            times.append(String.join(",", "" + t.get("tables"), "" + t.get("columns"), "" + t.get("cwmObjects"),
                    "" + t.get("axioms"), "" + t.get("correspondences"), "" + t.get("md2kMedianMs"),
                    "" + t.get("k2mdAxioms"), "" + t.get("k2mdMedianMs"))).append('\n');
        }
        Files.writeString(results.resolve("E1.5-tableau-4.8.csv"), t48, StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E1.5-regles.csv"), rules, StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E1.5-allerretour-FMD.csv"), fmd, StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E1.5-temps.csv"), times, StandardCharsets.UTF_8);

        Map<String, Object> config = new LinkedHashMap<>();
        config.put("schemaNamespace", CaseStudy.SCHEMA_NS);
        config.put("caseStudyTables", CaseStudy.TABLES_4_8);
        config.put("alignmentTable", "data/alignement-cas-etude.csv");
        config.put("strictHierarchy", "TaggedValue strict=true sur Module_Programme_Domaine (D-19)");
        config.put("k5AllowNotNull", true);
        config.put("timingSizes", Arrays.stream(SIZES).boxed().toList());
        config.put("timingWarmup", WARMUP);
        config.put("timingRuns", RUNS);
        out.put("metadata", RunMetadata.collect(root, "E1.5/transformations", config));
        out.put("caseStudy", RunMetadata.ordered(
                "md2kMs", md2kNanos / 1e6, "alignmentMs", alignNanos / 1e6,
                "correspondences", pass1.correspondences().size(), "traces", pass1.traces().size(),
                "axioms", Md2kAccess.list(pass1.unit(), "content").size(),
                "alignment", alignmentSummary(verdicts), "table48", table,
                "table48Conforming", table.stream().filter(Table48.Row::match).count(), "table48Rows", table.size(),
                "conflicts", verdicts.values().stream().filter(v -> v.degree().equals("conflict"))
                        .map(v -> RunMetadata.ordered("axiom", v.axiom(), "newlyUnsatisfiable", v.newlyUnsatisfiable())).toList(),
                "log", pass1.log(), "oclInvariants", caseOcl,
                "alignmentCrossCheck", RunMetadata.ordered("secondReasoner", mg.univfianar.these.cwmk.owlio.Reasoners.OPENLLET.name(),
                        "correspondences", verdicts.size(), "agree", verdicts.size() - alignmentDisagreements.size(),
                        "disagreements", alignmentDisagreements)));
        out.put("fmdRoundTripCaseStudy", caseRoundTrip);
        out.put("oulad", RunMetadata.ordered("md2kMs", ouladNanos / 1e6, "correspondences", ouladCtx.correspondences().size(),
                "traces", ouladCtx.traces().size(), "axioms", Md2kAccess.list(ouladCtx.unit(), "content").size(),
                "roundTrip", ouladRoundTrip, "oclInvariants", ouladOcl));
        out.put("nomenclature", RunMetadata.ordered("correspondences", nCtx.correspondences().size(),
                "annotations", Md2kAccess.list(nCtx.ontology(), "annotation").size(), "oclInvariants", nOcl));
        out.put("optionO4", RunMetadata.ordered("traces", o4Ctx.traces().size(), "oclInvariants", o4Ocl));
        out.put("timings", timings);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E1.5-transformations.json").toFile(), out);
        System.out.printf("[E1.5] tableau 4.8 : %d/%d conformes ; F_MD cas d'étude %d/%d préservés, OULAD %d/%d ; "
                        + "symboles nouveaux au second passage : %d et %d ; résultats dans %s%n",
                table.stream().filter(Table48.Row::match).count(), table.size(),
                preserved(caseRoundTrip), fmdCount(caseRoundTrip), preserved(ouladRoundTrip), fmdCount(ouladRoundTrip),
                caseRoundTrip.secondPassNewSymbols(), ouladRoundTrip.secondPassNewSymbols(), results);
    }

    /** Nomenclature synthétique : concepts Apprenant et Etudiant (reliés), termes « apprenant » ⊐ « étudiant ». */
    static EObject nomenclature(CwmObjects f) {
        EObject taxonomy = f.create("BusinessNomenclature::Taxonomy", "taxonomie");
        EObject glossary = f.create("BusinessNomenclature::Glossary", "glossaire");
        CwmObjects.set(glossary, "language", "fr");
        CwmObjects.add(glossary, "subglossary", taxonomy);
        EObject apprenant = vocabulary(f, "BusinessNomenclature::Concept", "Apprenant");
        EObject etudiant = vocabulary(f, "BusinessNomenclature::Concept", "Etudiant");
        CwmObjects.add(etudiant, "relatedConcept", apprenant);
        CwmObjects.add(taxonomy, "concept", apprenant);
        CwmObjects.add(taxonomy, "concept", etudiant);
        EObject tApprenant = vocabulary(f, "BusinessNomenclature::Term", "apprenant");
        EObject tEtudiant = vocabulary(f, "BusinessNomenclature::Term", "étudiant");
        CwmObjects.add(tApprenant, "concept", apprenant);
        CwmObjects.add(tEtudiant, "concept", etudiant);
        CwmObjects.add(tApprenant, "narrowerTerm", tEtudiant);
        CwmObjects.add(glossary, "term", tApprenant);
        CwmObjects.add(glossary, "term", tEtudiant);
        return glossary;
    }

    private static EObject vocabulary(CwmObjects f, String metaclass, String name) {
        EObject o = f.create(metaclass, name);
        CwmObjects.set(o, "definition", "");
        CwmObjects.set(o, "example", "");
        CwmObjects.set(o, "usage", "");
        return o;
    }

    private static List<EObject> withRoots(List<EObject> base, TransfoContext ctx) {
        List<EObject> all = new ArrayList<>(base);
        all.addAll(ctx.roots());
        return all;
    }

    private static Map<String, Object> ocl(KnowledgeInvariants invariants, Resource r) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (Variant v : List.of(Variant.ADAPTED, Variant.CORRECTED)) {
            Map<String, Object> per = new LinkedHashMap<>();
            int notAccepted = 0;
            for (Map.Entry<String, int[]> e : invariants.evaluateAll(r.getResourceSet(), v).entrySet()) {
                int[] c = e.getValue();
                per.put(e.getKey(), RunMetadata.ordered("evaluated", c[0], "accepted", c[1], "rejected", c[2], "invalid", c[3]));
                notAccepted += c[2] + c[3];
            }
            m.put(v.name(), RunMetadata.ordered("notAccepted", notAccepted, "byInvariant", per));
        }
        return m;
    }

    private static Map<String, Integer> alignmentSummary(Map<EObject, AlignmentDegrees.Verdict> verdicts) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (String d : List.of("aligned", "compatible", "conflict", "unchecked")) {
            m.put(d, (int) verdicts.values().stream().filter(v -> v.degree().equals(d)).count());
        }
        return m;
    }

    private static void appendCounts(StringBuilder sb, String corpus, TransfoContext ctx) {
        for (Map.Entry<RuleId, TransfoContext.Counts> e : ctx.counts().entrySet()) {
            TransfoContext.Counts c = e.getValue();
            if (c.applications > 0) {
                sb.append(String.join(",", corpus, e.getKey().name(), "" + c.applications, "" + c.newSymbols, "" + c.axioms,
                        "" + c.structures, "" + c.correspondences, "" + c.traces)).append('\n');
            }
        }
    }

    private static void appendRoundTrip(StringBuilder sb, String corpus, FmdRoundTrip.Report r) {
        for (FmdRoundTrip.AxiomResult a : r.axioms()) {
            sb.append(String.join(",", corpus, a.id(), q(a.expected()), a.appliedRule(), q(a.k2md()), q(a.preservedAfterRoundTrip()),
                    q(a.axiom()))).append('\n');
        }
    }

    private static long fmdCount(FmdRoundTrip.Report r) {
        return r.axioms().stream().filter(a -> !a.expected().startsWith("hors")).count();
    }

    private static long preserved(FmdRoundTrip.Report r) {
        return r.axioms().stream().filter(a -> !a.expected().startsWith("hors") && a.preservedAfterRoundTrip().startsWith("oui")).count();
    }

    /**
     * Schéma synthétique de n tables (clé, colonne NOT NULL, colonne DECIMAL avec CHECK BETWEEN,
     * colonne nullable, clé étrangère vers la table précédente), importé de H2 ; temps médian de
     * T_MD→K et de T_K→MD (un axiome K1 par table) après échauffement.
     */
    static Map<String, Object> timing(CwmObjects f, int n) throws Exception {
        RelationalImporter.Result schema;
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e15_timing_" + n + ";DATABASE_TO_UPPER=FALSE");
             Statement st = c.createStatement()) {
            for (int i = 0; i < n; i++) {
                st.execute("CREATE TABLE t" + i + " (id INTEGER PRIMARY KEY, a VARCHAR(20) NOT NULL, "
                        + "b DECIMAL(5,2) CHECK (b BETWEEN 0 AND 100), c INTEGER"
                        + (i > 0 ? ", ref INTEGER REFERENCES t" + (i - 1) + "(id)" : "") + ")");
            }
            schema = new RelationalImporter(f).importSchema(c, "synth" + n, "PUBLIC");
        }
        List<EObject> roots = List.of(schema.catalog());
        String ns = "http://fianarantsoa.mg/these/synth" + n + "#";
        long[] md2k = new long[RUNS];
        long[] k2md = new long[RUNS];
        TransfoContext last = null;
        int k2mdAxioms = 0;
        for (int run = -WARMUP; run < RUNS; run++) {
            TransfoContext ctx = new TransfoContext(f, ns, "synth", "t", Map.of(), List.of());
            long t = System.nanoTime();
            new Md2k(ctx, Md2k.Config.all()).run(roots);
            long d = System.nanoTime() - t;
            FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(f, ctx, ns);
            for (int i = 0; i < n; i++) {
                b.subClassOf("K1-" + i, "K1", b.thing(), b.all(b.sym(schema.columns().get("t" + i + ".c")),
                        b.facetRange("integer", "minInclusive", "0")));
            }
            List<EObject> existing = new ArrayList<>(ctx.roots());
            existing.addAll(b.roots());
            TransfoContext k = new TransfoContext(f, ns, "k2md", "t", Map.of(), existing);
            t = System.nanoTime();
            new K2md(k, false).run(b.probes().stream().map(FmdRoundTrip.Probe::axiom).toList());
            long dk = System.nanoTime() - t;
            // retirer les CHECK ajoutés, pour que chaque exécution parte du même schéma
            k.traces().forEach(tr -> Md2kAccess.list(tr, "outputs").forEach(org.eclipse.emf.ecore.util.EcoreUtil::remove));
            if (run >= 0) {
                md2k[run] = d;
                k2md[run] = dk;
            }
            last = ctx;
            k2mdAxioms = n;
        }
        Arrays.sort(md2k);
        Arrays.sort(k2md);
        int objects = 0;
        for (var it = schema.catalog().eAllContents(); it.hasNext(); it.next()) {
            objects++;
        }
        return RunMetadata.ordered("tables", n, "columns", schema.counts().get("columns"), "cwmObjects", objects + 1,
                "axioms", Md2kAccess.list(last.unit(), "content").size(), "correspondences", last.correspondences().size(),
                "md2kMedianMs", md2k[RUNS / 2] / 1e6, "k2mdAxioms", k2mdAxioms, "k2mdMedianMs", k2md[RUNS / 2] / 1e6);
    }

    private static String q(Object s) {
        return "\"" + String.valueOf(s).replace("\"", "\"\"").replace("\n", " ") + "\"";
    }

    /** Accès aux aides de navigation de {@link Md2k} (visibilité du paquetage transfo). */
    static final class Md2kAccess {
        static List<EObject> foreignKeys(EObject table) {
            return list(table, "ownedElement").stream().filter(o -> o.eClass().getName().equals("ForeignKey")).toList();
        }

        @SuppressWarnings("unchecked")
        static List<EObject> list(EObject o, String feature) {
            return (List<EObject>) CwmObjects.get(o, feature);
        }
    }
}
