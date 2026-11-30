package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.Reasoners;
import mg.univfianar.these.cwmk.transfo.CaseStudy;
import mg.univfianar.these.cwmk.transfo.FmdRoundTrip;
import mg.univfianar.these.cwmk.transfo.InducedAbox;
import mg.univfianar.these.cwmk.transfo.InducedAbox.Identity;
import mg.univfianar.these.cwmk.transfo.K2md;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDataProperty;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.reasoner.OWLReasoner;
import org.semanticweb.owlapi.vocab.OWL2Datatype;
import org.semanticweb.owlapi.vocab.OWLFacet;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Expérience E1.6 — sémantique des correspondances (proposition 4.1, remarque 4.1, proposition 4.4).
 *
 * Quatre formes d'axiomes sur des données OULAD (schéma d'expérience {@code E16}, tables sans
 * les contraintes qui empêcheraient les violations) :
 * (i) disjonction Diplome ⊓ EnAbandon ⊑ ⊥ (exemple 2.1) ; (ii) plage ⊤ ⊑ ∀score.integer[0,100] ;
 * (iii) cardinalité maximale Site ⊑ ≤1 r (axiome de R5) ; (iv) existentielle Resultat ⊑ ∃score.integer.
 * Pour k violations injectées (graine fixée), détection par SQL (lecture en monde clos, éq. 4.2) et
 * par HermiT (incohérence de {α} ∪ A_D, A_D induite par les correspondances « réalise », éq. 4.1 ;
 * pour (iii), DifferentIndividuals sur les cours). Proposition 4.4 : les structures produites par
 * T_K→MD (K2, K1, K3, K5) acceptent-elles exactement les données cohérentes ?
 * Coûts : temps des deux voies selon la taille de l'échantillon, avec un délai maximal pour HermiT.
 *
 * Sorties : results/E1.6-concordance.csv, results/E1.6-concordance.json ; avec e16.costs=true, results/E1.6-couts.csv
 * (mesure unique des coûts, remplacée par la répétition E16CostRepetitions). Propriétés : e16.timeout (secondes, défaut 600).
 */
public final class E16Concordance {

    static final long SEED = 20261022L;
    static final int[] KS = {0, 1, 10, 100};
    static final int[] COST_PCTS = {1, 5, 10, 25, 50, 100};
    static final int COST_K = 10;
    static final int SQL_RUNS = 5;
    static final String SCHEMA = "E16";
    static final String IND_NS = "http://fianarantsoa.mg/these/oulad/individu#";
    static final String NS = "http://fianarantsoa.mg/these/e16#";

    /** Une forme d'axiome et son jeu de données. */
    enum Form {
        DISJOINTNESS("i", "disjonction", "K2", 20, true),
        DATA_RANGE("ii", "plage de valeurs", "K1", 5, true),
        MAX_CARDINALITY("iii", "cardinalité maximale", "K3", 100, true),
        EXISTENTIAL("iv", "existentielle", "K5", 5, false);

        final String code;
        final String label;
        final String rule;
        final int concordancePct;
        /** Proposition 4.1 : les deux voies doivent concorder (formes (i)–(iii)) ; non pour (iv) (remarque 4.1). */
        final boolean expectedAgreement;

        Form(String code, String label, String rule, int concordancePct, boolean expectedAgreement) {
            this.code = code;
            this.label = label;
            this.rule = rule;
            this.concordancePct = concordancePct;
            this.expectedAgreement = expectedAgreement;
        }
    }

    record Dataset(Form form, int pct, int k, RelationalImporter.Result model, TransfoContext ctx, OWLAxiom alpha,
                   List<OWLAxiom> extra, Map<String, Identity> identities, int baseRows) {
    }

    private E16Concordance() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        long timeout = Long.parseLong(System.getProperty("e16.timeout", "600"));
        boolean costs = "true".equals(System.getProperty("e16.costs"));
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "hermit");
            t.setDaemon(true);
            return t;
        });

        List<Map<String, Object>> concordance = new ArrayList<>();
        List<Map<String, Object>> costRows = new ArrayList<>();
        OuladDatabase.Loaded db = OuladDatabase.openFull();
        try (Connection c = db.connection()) {
            measureWithoutResultReuse(c);
            for (Form form : Form.values()) {
                for (int k : KS) {
                    Dataset d = dataset(c, f, form, form.concordancePct, k);
                    long[] sql = sqlDetection(c, form);
                    Map<String, Object> hermit = hermit(c, d, timeout, pool, 1);
                    Map<String, Object> second = secondOpinion(c, d, timeout, pool);
                    Map<String, Object> structure = structureAcceptance(c, f, d, false);
                    Map<String, Object> corrected = structureAcceptance(c, f, d, true);
                    boolean sqlDetected = sql[0] > 0;
                    Object consistent = hermit.get("consistent");
                    Boolean hermitDetected = consistent instanceof Boolean b ? !b : null;
                    Map<String, Object> row = RunMetadata.ordered("form", form.code, "label", form.label,
                            "axiom", d.alpha().toString(), "samplePct", form.concordancePct, "baseRows", d.baseRows(),
                            "kInjected", k, "sqlViolations", sql[0], "sqlDetected", sqlDetected,
                            "hermitConsistent", consistent, "hermitDetected", hermitDetected,
                            "agreement", hermitDetected == null ? null : sqlDetected == hermitDetected,
                            "expectedAgreement", form.expectedAgreement, "aboxAssertions", hermit.get("aboxAssertions"),
                            "hermitMs", hermit.get("hermitMs"), "sqlMs", sql[1] / 1e6,
                            "structureRule", form.rule, "structure", structure.get("structure"),
                            "structureAccepts", structure.get("accepts"), "structureCorrected", corrected.get("structure"),
                            "structureCorrectedAccepts", corrected.get("accepts"),
                            "openlletConsistent", second.get("consistent"), "openlletStatus", second.get("status"),
                            "reasonersAgree", second.get("consistent") == null || consistent == null ? null
                                    : second.get("consistent").equals(consistent));
                    concordance.add(row);
                    System.out.printf("[E1.6] (%s) k=%d : SQL %d violation(s) ; HermiT cohérente=%s ; %s accepte=%s (corrigée D-38 : %s)%n",
                            form.code, k, sql[0], consistent, form.rule, structure.get("accepts"), corrected.get("accepts"));
                }
            }
            if (costs) {
                for (Form form : Form.values()) {
                    for (int pct : COST_PCTS) {
                        Dataset d = dataset(c, f, form, pct, COST_K);
                        long[] times = new long[SQL_RUNS];
                        long violations = 0;
                        for (int i = 0; i < SQL_RUNS; i++) {
                            long[] r = sqlDetection(c, form);
                            violations = r[0];
                            times[i] = r[1];
                        }
                        Arrays.sort(times);
                        Map<String, Object> h = hermit(c, d, timeout, pool, 3);
                        costRows.add(RunMetadata.ordered("form", form.code, "samplePct", pct, "baseRows", d.baseRows(),
                                "kInjected", COST_K, "sqlViolations", violations, "sqlMsMedian", times[SQL_RUNS / 2] / 1e6,
                                "aboxAssertions", h.get("aboxAssertions"), "aboxMs", h.get("aboxMs"),
                                "hermitMs", h.get("hermitMs"), "hermitRuns", h.get("runs"), "hermitStatus", h.get("status")));
                        System.out.printf("[E1.6] coûts (%s) %d %% : %d lignes, SQL %.1f ms, HermiT %s ms (%s)%n", form.code, pct,
                                d.baseRows(), times[SQL_RUNS / 2] / 1e6, h.get("hermitMs"), h.get("status"));
                        if (!"ok".equals(h.get("status"))) {
                            break; // délai dépassé : on n'essaie pas d'échantillon plus grand
                        }
                    }
                }
            }
            try (Statement s = c.createStatement()) {
                s.execute("DROP SCHEMA IF EXISTS \"" + SCHEMA + "\" CASCADE");
            }
        } finally {
            pool.shutdownNow();
        }

        // ------------------------------------------------------------ synthèse
        Map<String, Object> prop41 = new LinkedHashMap<>();
        Map<String, Object> prop44 = new LinkedHashMap<>();
        for (Form form : Form.values()) {
            List<Map<String, Object>> rows = concordance.stream().filter(r -> r.get("form").equals(form.code)).toList();
            long agree = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("agreement"))).count();
            long sqlDet = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("sqlDetected"))).count();
            long hermitDet = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("hermitDetected"))).count();
            long reasonersAgree = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("reasonersAgree"))).count();
            prop41.put(form.code, RunMetadata.ordered("label", form.label, "datasets", rows.size(), "agreements", agree,
                    "sqlDetections", sqlDet, "hermitDetections", hermitDet, "reasonersAgree", reasonersAgree,
                    "expectedAgreement", form.expectedAgreement,
                    "asExpected", form.expectedAgreement ? agree == rows.size() : (hermitDet == 0 && sqlDet == rows.size() - 1)));
            Map<String, Object> variants = new LinkedHashMap<>();
            for (String key : List.of("structureAccepts", "structureCorrectedAccepts")) {
                long accepted = rows.stream().filter(r -> Boolean.TRUE.equals(r.get(key))).count();
                long consistent = rows.stream().filter(r -> Boolean.TRUE.equals(r.get("hermitConsistent"))).count();
                long coincide = rows.stream().filter(r -> r.get(key).equals(r.get("hermitConsistent"))).count();
                boolean implies = rows.stream().noneMatch(r -> Boolean.TRUE.equals(r.get(key))
                        && Boolean.FALSE.equals(r.get("hermitConsistent")));
                variants.put(key.equals("structureAccepts") ? "asWritten" : "correctedD38", RunMetadata.ordered(
                        "structure", rows.get(0).get(key.equals("structureAccepts") ? "structure" : "structureCorrected"),
                        "datasets", rows.size(), "acceptedByStructure", accepted, "consistent", consistent, "coincide", coincide,
                        "acceptedImpliesConsistent", implies,
                        "asExpected", form.rule.equals("K5") ? implies && accepted < consistent : coincide == rows.size()));
            }
            prop44.put(form.rule, RunMetadata.ordered("form", form.code,
                    "expected", form.rule.equals("K5") ? "acceptée ⇒ cohérente, strictement moins de jeux acceptés"
                            : "acceptée ⇔ cohérente", "variants", variants));
        }
        Map<String, Object> config = RunMetadata.ordered("seed", SEED, "kValues", Arrays.stream(KS).boxed().toList(),
                "concordanceSamplePct", Arrays.stream(Form.values()).map(x -> x.code + "=" + x.concordancePct).toList(),
                "costSamplePct", Arrays.stream(COST_PCTS).boxed().toList(), "costK", COST_K, "sqlRuns", SQL_RUNS,
                "hermitTimeoutSeconds", timeout, "h2File", db.file().toString(), "experimentSchema", SCHEMA);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.6/concordance", config));
        out.put("proposition41", prop41);
        out.put("proposition44", prop44);
        out.put("concordance", concordance);
        out.put("costs", costRows);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E1.6-concordance.json").toFile(), out);
        Files.writeString(results.resolve("E1.6-concordance.csv"), csv(concordance), StandardCharsets.UTF_8);
        if (costs) {
            Files.writeString(results.resolve("E1.6-couts.csv"), csv(costRows), StandardCharsets.UTF_8);
        }
        System.out.println("[E1.6] proposition 4.1 : " + prop41.values() + " ; résultats dans " + results);
    }

    /**
     * D-44 : H2 réutilise par défaut le résultat d'une requête identique sur une table inchangée
     * (OPTIMIZE_REUSE_RESULTS) ; les exécutions répétées mesureraient ce cache, non la lecture close.
     */
    static void measureWithoutResultReuse(Connection c) throws java.sql.SQLException {
        try (Statement s = c.createStatement()) {
            s.execute("SET OPTIMIZE_REUSE_RESULTS FALSE");
        }
    }

    // ------------------------------------------------------------------ jeux de données

    static Dataset dataset(Connection c, CwmObjects f, Form form, int pct, int k) throws Exception {
        return dataset(c, f, form, pct, k, false);
    }

    /**
     * Variante : avec {@code joinIndex}, la forme (i) reçoit un index non unique sur les colonnes de jointure
     * de Diplome et d'EnAbandon (complément du protocole, 24/10/2026) ; il n'empêche pas les violations.
     */
    static Dataset dataset(Connection c, CwmObjects f, Form form, int pct, int k, boolean joinIndex) throws Exception {
        int threshold = pct * 100;
        try (Statement s = c.createStatement()) {
            s.execute("DROP SCHEMA IF EXISTS \"" + SCHEMA + "\" CASCADE");
            s.execute("CREATE SCHEMA \"" + SCHEMA + "\"");
            String e = "\"" + SCHEMA + "\".";
            switch (form) {
                case DISJOINTNESS -> {
                    String sample = "MOD(CAST(id_student AS BIGINT) * 7919 + " + SEED + ", 10000) < " + threshold;
                    s.execute("CREATE TABLE " + e + "\"Diplome\" AS SELECT code_module, code_presentation, id_student FROM studentInfo "
                            + "WHERE final_result IN ('Pass', 'Distinction') AND " + sample);
                    s.execute("CREATE TABLE " + e + "\"EnAbandon\" AS SELECT code_module, code_presentation, id_student, "
                            + "ROW_NUMBER() OVER (ORDER BY MOD(CAST(id_student AS BIGINT) * 104729 + " + SEED + ", 1000003), code_module, "
                            + "code_presentation, id_student) AS ord FROM studentInfo WHERE final_result = 'Withdrawn' AND " + sample);
                    s.execute("INSERT INTO " + e + "\"Diplome\" SELECT code_module, code_presentation, id_student FROM "
                            + e + "\"EnAbandon\" WHERE ord <= " + k);
                    if (joinIndex) {
                        s.execute("CREATE INDEX ON " + e + "\"Diplome\" (code_module, code_presentation, id_student)");
                        s.execute("CREATE INDEX ON " + e + "\"EnAbandon\" (code_module, code_presentation, id_student)");
                    }
                }
                case DATA_RANGE, EXISTENTIAL -> {
                    s.execute("CREATE TABLE " + e + "\"Resultat\" AS SELECT id_assessment, id_student, score, "
                            + "ROW_NUMBER() OVER (ORDER BY MOD(CAST(id_student AS BIGINT) * 104729 + id_assessment * 13 + " + SEED + ", 1000003), "
                            + "id_assessment, id_student) AS ord FROM studentAssessment WHERE score IS NOT NULL AND "
                            + "MOD(CAST(id_student AS BIGINT) * 7919 + id_assessment * 31 + " + SEED + ", 10000) < " + threshold);
                    s.execute("UPDATE " + e + "\"Resultat\" SET score = "
                            + (form == Form.DATA_RANGE ? "101 + MOD(id_student, 50)" : "NULL") + " WHERE ord <= " + k);
                }
                case MAX_CARDINALITY -> {
                    s.execute("CREATE TABLE " + e + "\"Cours\" AS SELECT code_module, code_presentation FROM courses");
                    s.execute("ALTER TABLE " + e + "\"Cours\" ALTER COLUMN code_module SET NOT NULL");
                    s.execute("ALTER TABLE " + e + "\"Cours\" ALTER COLUMN code_presentation SET NOT NULL");
                    s.execute("ALTER TABLE " + e + "\"Cours\" ADD PRIMARY KEY (code_module, code_presentation)");
                    s.execute("CREATE TABLE " + e + "\"Site\" AS SELECT id_site, code_module, code_presentation, "
                            + "ROW_NUMBER() OVER (ORDER BY MOD(CAST(id_site AS BIGINT) * 104729 + " + SEED + ", 1000003), id_site) AS ord "
                            + "FROM vle WHERE MOD(CAST(id_site AS BIGINT) * 7919 + " + SEED + ", 10000) < " + threshold);
                    s.execute("INSERT INTO " + e + "\"Site\" SELECT id_site, CASE WHEN code_module = 'AAA' THEN 'BBB' "
                            + "ELSE 'AAA' END, '2013J', -ord FROM " + e + "\"Site\" WHERE ord <= " + k);
                    s.execute("ALTER TABLE " + e + "\"Site\" ADD FOREIGN KEY (code_module, code_presentation) REFERENCES "
                            + e + "\"Cours\" (code_module, code_presentation)");
                }
            }
        }
        RelationalImporter.Result model = new RelationalImporter(f).importSchema(c, "e16", SCHEMA);
        Map<String, String> alignment = Map.of("Table:Diplome", CaseStudy.EDU + "Diplome", "Table:EnAbandon", CaseStudy.EDU + "EnAbandon");
        TransfoContext ctx = new TransfoContext(f, NS, "schéma E16", "e16", alignment, List.of());
        new Md2k(ctx, Md2k.Config.all()).run(List.of(model.catalog()));

        OWLDataFactory df = OWLManager.getOWLDataFactory();
        Map<String, Identity> identities = Map.of(
                "Diplome", new Identity("inscription", List.of("code_module", "code_presentation", "id_student")),
                "EnAbandon", new Identity("inscription", List.of("code_module", "code_presentation", "id_student")),
                "Resultat", new Identity("resultat", List.of("id_assessment", "id_student")),
                "Site", new Identity("site", List.of("id_site")),
                "Cours", new Identity("cours", List.of("code_module", "code_presentation")));
        OWLDatatype integer = OWL2Datatype.XSD_INTEGER.getDatatype(df);
        OWLAxiom alpha;
        List<OWLAxiom> extra = new ArrayList<>();
        int baseRows;
        switch (form) {
            case DISJOINTNESS -> {
                alpha = df.getOWLDisjointClassesAxiom(cls(df, ctx, model.tables().get("Diplome")),
                        cls(df, ctx, model.tables().get("EnAbandon")));
                baseRows = count(c, "Diplome") + count(c, "EnAbandon");
            }
            case DATA_RANGE -> {
                alpha = df.getOWLSubClassOfAxiom(df.getOWLThing(), df.getOWLDataAllValuesFrom(
                        dataProperty(df, ctx, model.columns().get("Resultat.score")),
                        df.getOWLDatatypeRestriction(integer, df.getOWLFacetRestriction(OWLFacet.MIN_INCLUSIVE, df.getOWLLiteral(0)),
                                df.getOWLFacetRestriction(OWLFacet.MAX_INCLUSIVE, df.getOWLLiteral(100)))));
                baseRows = count(c, "Resultat");
            }
            case EXISTENTIAL -> {
                alpha = df.getOWLSubClassOfAxiom(cls(df, ctx, model.tables().get("Resultat")),
                        df.getOWLDataSomeValuesFrom(dataProperty(df, ctx, model.columns().get("Resultat.score")), integer));
                baseRows = count(c, "Resultat");
            }
            default -> {
                EObject site = model.tables().get("Site");
                EObject fk = Md2k.foreignKeys(site).get(0);
                alpha = df.getOWLSubClassOfAxiom(cls(df, ctx, site), df.getOWLObjectMaxCardinality(1,
                        df.getOWLObjectProperty(IRI.create((String) CwmObjects.get(ctx.realized(fk), "uri")))));
                // Hypothèse du nom unique pour les cours (proposition 4.1, cas (iii)).
                Set<OWLNamedIndividual> courses = new HashSet<>();
                InducedAbox abox = new InducedAbox(ctx, IND_NS, identities, df);
                try (Statement s = c.createStatement();
                     ResultSet rs = s.executeQuery("SELECT code_module, code_presentation FROM \"" + SCHEMA + "\".\"Cours\"")) {
                    while (rs.next()) {
                        courses.add(abox.individual(identities.get("Cours"), rs, 1));
                    }
                }
                extra.add(df.getOWLDifferentIndividualsAxiom(courses));
                baseRows = count(c, "Site");
            }
        }
        return new Dataset(form, pct, k, model, ctx, alpha, extra, identities, baseRows);
    }

    /** Lecture en monde clos de α (équation 4.2) : nombre d'individus en violation, et durée. */
    static long[] sqlDetection(Connection c, Form form) throws Exception {
        String e = "\"" + SCHEMA + "\".";
        String sql = switch (form) {
            case DISJOINTNESS -> "SELECT COUNT(*) FROM " + e + "\"Diplome\" d JOIN " + e + "\"EnAbandon\" a ON d.code_module = "
                    + "a.code_module AND d.code_presentation = a.code_presentation AND d.id_student = a.id_student";
            case DATA_RANGE -> "SELECT COUNT(*) FROM " + e + "\"Resultat\" WHERE score < 0 OR score > 100";
            case MAX_CARDINALITY -> "SELECT COUNT(*) FROM (SELECT id_site FROM " + e + "\"Site\" GROUP BY id_site "
                    + "HAVING COUNT(DISTINCT code_module || '/' || code_presentation) > 1)";
            case EXISTENTIAL -> "SELECT COUNT(*) FROM " + e + "\"Resultat\" WHERE score IS NULL";
        };
        long t = System.nanoTime();
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            rs.next();
            long n = rs.getLong(1);
            return new long[] {n, System.nanoTime() - t};
        }
    }

    /** Cohérence de {α} ∪ A_D par HermiT, avec délai maximal ; médiane de {@code runs} exécutions si rapides. */
    static Map<String, Object> hermit(Connection c, Dataset d, long timeoutSeconds, ExecutorService pool, int runs)
            throws Exception {
        return hermit(c, d, timeoutSeconds, pool, runs, true);
    }

    /**
     * Variante : avec {@code oneIfLong} faux, les {@code runs} exécutions sont toutes faites, même au-delà de
     * 30 s (répétitions des coûts) ; la durée de chaque exécution est rendue dans l'ordre ({@code runsMs}).
     */
    static Map<String, Object> hermit(Connection c, Dataset d, long timeoutSeconds, ExecutorService pool, int runs,
                                      boolean oneIfLong) throws Exception {
        long t = System.nanoTime();
        InducedAbox abox = new InducedAbox(d.ctx(), IND_NS, d.identities(), OWLManager.getOWLDataFactory());
        List<OWLAxiom> assertions = abox.build(c, SCHEMA, d.alpha().signature().collect(java.util.stream.Collectors.toSet()));
        long aboxNanos = System.nanoTime() - t;
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(assertions.stream());
        m.addAxiom(o, d.alpha());
        m.addAxioms(o, d.extra().stream());
        List<Long> times = new ArrayList<>();
        Boolean consistent = null;
        String status = "ok";
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            OWLReasoner[] holder = new OWLReasoner[1];
            Future<Boolean> f = pool.submit(() -> {
                holder[0] = new ReasonerFactory().createReasoner(o);
                return holder[0].isConsistent();
            });
            try {
                consistent = f.get(timeoutSeconds, TimeUnit.SECONDS);
                times.add(System.nanoTime() - start);
            } catch (TimeoutException ex) {
                if (holder[0] != null) {
                    holder[0].interrupt();
                }
                f.cancel(true);
                status = "timeout (" + timeoutSeconds + " s)";
                consistent = null;
                break;
            } finally {
                if (holder[0] != null && f.isDone()) {
                    holder[0].dispose();
                }
            }
            if (oneIfLong && times.get(times.size() - 1) > 30_000_000_000L) {
                break; // exécution longue : une seule mesure
            }
        }
        List<Double> runsMs = times.stream().map(x -> x / 1e6).toList();
        times.sort(null);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("runsMs", runsMs);
        r.put("consistent", consistent);
        r.put("aboxAssertions", assertions.size() + d.extra().size());
        r.put("aboxMs", aboxNanos / 1e6);
        r.put("hermitMs", times.isEmpty() ? null : times.get(times.size() / 2) / 1e6);
        r.put("runs", times.size());
        r.put("status", status);
        return r;
    }

    /**
     * Second avis (croisement des raisonneurs, D-45) : cohérence de la même base {α} ∪ A_D par Openllet,
     * avec le même délai maximal. Rend {@code consistent} (null en cas de délai dépassé ou d'échec).
     */
    static Map<String, Object> secondOpinion(Connection c, Dataset d, long timeoutSeconds, ExecutorService pool) throws Exception {
        InducedAbox abox = new InducedAbox(d.ctx(), IND_NS, d.identities(), OWLManager.getOWLDataFactory());
        List<OWLAxiom> assertions = abox.build(c, SCHEMA, d.alpha().signature().collect(java.util.stream.Collectors.toSet()));
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = m.createOntology(assertions.stream());
        m.addAxiom(o, d.alpha());
        m.addAxioms(o, d.extra().stream());
        long start = System.nanoTime();
        OWLReasoner[] holder = new OWLReasoner[1];
        Future<Boolean> f = pool.submit(() -> {
            holder[0] = Reasoners.OPENLLET.factory().createReasoner(o);
            return holder[0].isConsistent();
        });
        Boolean consistent = null;
        String status = "ok";
        try {
            consistent = f.get(timeoutSeconds, TimeUnit.SECONDS);
        } catch (TimeoutException ex) {
            if (holder[0] != null) {
                holder[0].interrupt();
            }
            f.cancel(true);
            status = "timeout (" + timeoutSeconds + " s)";
        } catch (java.util.concurrent.ExecutionException ex) {
            status = "échec : " + ex.getCause();
        } finally {
            if (holder[0] != null && f.isDone()) {
                holder[0].dispose();
            }
        }
        return RunMetadata.ordered("reasoner", Reasoners.OPENLLET.name(), "consistent", consistent, "status", status,
                "ms", (System.nanoTime() - start) / 1e6);
    }

    /**
     * Proposition 4.4 : α (objet de la couche) est traduit par T_K→MD (K1–K3, K5 avec décision
     * explicite) ; la structure produite est évaluée sur les données en SQL.
     */
    static Map<String, Object> structureAcceptance(Connection c, CwmObjects f, Dataset d, boolean corrected) throws Exception {
        FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(f, d.ctx(), NS);
        RelationalImporter.Result m = d.model();
        switch (d.form()) {
            case DISJOINTNESS -> b.disjoint("a", "K2", b.sym(m.tables().get("Diplome")), b.sym(m.tables().get("EnAbandon")));
            case DATA_RANGE -> {
                EObject u = b.sym(m.columns().get("Resultat.score"));
                EObject range = b.facetRange("integer", "minInclusive", "0");
                EObject fr = (EObject) b.facetRange("integer", "maxInclusive", "100");
                CwmObjects.add(range, "facet", ((List<?>) CwmObjects.get(fr, "facet")).get(0));
                b.subClassOf("a", "K1", b.thing(), b.all(u, range));
            }
            case MAX_CARDINALITY -> {
                EObject site = m.tables().get("Site");
                b.subClassOf("a", "K3", b.sym(site), b.maxOne(b.sym(Md2k.foreignKeys(site).get(0))));
            }
            case EXISTENTIAL -> b.subClassOf("a", "K5", b.sym(m.tables().get("Resultat")),
                    b.some(b.sym(m.columns().get("Resultat.score")), b.datatype("integer")));
        }
        List<EObject> existing = new ArrayList<>(List.of(m.catalog()));
        existing.addAll(d.ctx().roots());
        existing.addAll(b.roots());
        TransfoContext k = new TransfoContext(f, NS, "k2md", "e16", Map.of(), existing);
        Map<String, List<String>> ids = new LinkedHashMap<>();
        if (corrected) {
            d.identities().forEach((t, id) -> ids.put(t, id.columns()));
        }
        K2md k2md = new K2md(k, true, ids);
        k2md.run(List.of(b.probes().get(0).axiom()));
        K2md.Outcome outcome = k2md.outcomes().get(0);
        List<EObject> structures = new ArrayList<>();
        k.traces().forEach(t -> structures.addAll(Md2k.list(t, "outputs")));

        String e = "\"" + SCHEMA + "\".";
        long rejected = 0;
        String structure = outcome.result();
        for (EObject s : structures) {
            String sql;
            switch (s.eClass().getName()) {
                case "CheckConstraint" -> sql = "SELECT COUNT(*) FROM " + e + "\"Resultat\" WHERE NOT ("
                        + CwmObjects.get((EObject) CwmObjects.get(s, "body"), "body") + ")";
                case "Constraint" -> {
                    List<EObject> tables = Md2k.list(s, "constrainedElement");
                    if (tables.get(0).eClass().getName().equals("ForeignKey")) {
                        // K3 corrigée (D-38) : dépendance fonctionnelle identité -> clé étrangère.
                        EObject fk = tables.get(0);
                        String id = String.join(", ", tables.subList(1, tables.size()).stream().map(x -> "\"" + Md2k.name(x) + "\"").toList());
                        String fkv = String.join(" || '/' || ", Md2k.list(fk, "feature").stream()
                                .map(x -> "CAST(\"" + Md2k.name(x) + "\" AS VARCHAR)").toList());
                        String notNull = String.join(" AND ", Md2k.list(fk, "feature").stream()
                                .map(x -> "\"" + Md2k.name(x) + "\" IS NOT NULL").toList());
                        sql = "SELECT COUNT(*) FROM (SELECT " + id + " FROM " + e + "\"" + Md2k.name(fk.eContainer()) + "\" WHERE "
                                + notNull + " GROUP BY " + id + " HAVING COUNT(DISTINCT " + fkv + ") > 1)";
                        break;
                    }
                    InducedAbox abox = new InducedAbox(d.ctx(), IND_NS, d.identities(), OWLManager.getOWLDataFactory());
                    List<String> ka = abox.identity(tables.get(0)).columns();
                    List<String> kb = abox.identity(tables.get(1)).columns();
                    StringBuilder on = new StringBuilder();
                    for (int i = 0; i < ka.size(); i++) {
                        on.append(i == 0 ? "" : " AND ").append("x.\"").append(ka.get(i)).append("\" = y.\"").append(kb.get(i)).append('"');
                    }
                    sql = "SELECT COUNT(*) FROM " + e + "\"" + Md2k.name(tables.get(0)) + "\" x JOIN " + e + "\""
                            + Md2k.name(tables.get(1)) + "\" y ON " + on;
                }
                case "UniqueConstraint" -> {
                    String cols = String.join(", ", Md2k.list(s, "feature").stream().map(x -> "\"" + Md2k.name(x) + "\"").toList());
                    sql = "SELECT COUNT(*) FROM (SELECT " + cols + " FROM " + e + "\"" + Md2k.name(s.eContainer())
                            + "\" GROUP BY " + cols + " HAVING COUNT(*) > 1)";
                }
                case "Column" -> sql = "SELECT COUNT(*) FROM " + e + "\"" + Md2k.name(s.eContainer()) + "\" WHERE \""
                        + Md2k.name(s) + "\" IS NULL";
                default -> throw new IllegalStateException("Unexpected structure " + s.eClass().getName());
            }
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                rs.next();
                rejected += rs.getLong(1);
            }
        }
        if (outcome.rule() == mg.univfianar.these.cwmk.transfo.RuleId.K5) {
            // K5 modifie la colonne existante (NOT NULL) : la structure est la colonne elle-même.
            EObject col = m.columns().get("Resultat.score");
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + e + "\"Resultat\" WHERE \"" + Md2k.name(col) + "\" IS NULL")) {
                rs.next();
                rejected += rs.getLong(1);
            }
        }
        return RunMetadata.ordered("structure", structure, "accepts", rejected == 0);
    }

    private static OWLClass cls(OWLDataFactory df, TransfoContext ctx, EObject table) {
        return df.getOWLClass(IRI.create((String) CwmObjects.get(ctx.realized(table), "uri")));
    }

    private static OWLDataProperty dataProperty(OWLDataFactory df, TransfoContext ctx, EObject column) {
        return df.getOWLDataProperty(IRI.create((String) CwmObjects.get(ctx.realized(column), "uri")));
    }

    @SuppressWarnings("unused")
    private static OWLObjectProperty objectProperty(OWLDataFactory df, TransfoContext ctx, EObject fk) {
        return df.getOWLObjectProperty(IRI.create((String) CwmObjects.get(ctx.realized(fk), "uri")));
    }

    private static int count(Connection c, String table) throws Exception {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM \"" + SCHEMA + "\".\"" + table + "\"")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String csv(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(String.join(",", rows.get(0).keySet())).append('\n');
        for (Map<String, Object> r : rows) {
            List<String> cells = new ArrayList<>();
            for (Object v : r.values()) {
                String s = String.valueOf(v);
                cells.add(s.contains(",") || s.contains("\"") || s.contains(" ") ? "\"" + s.replace("\"", "\"\"") + "\"" : s);
            }
            sb.append(String.join(",", cells)).append('\n');
        }
        return sb.toString();
    }
}
