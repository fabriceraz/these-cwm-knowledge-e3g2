package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.E16Concordance.Dataset;
import mg.univfianar.these.cwmk.experiments.E16Concordance.Form;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.legacy.LegacyCwmInventory;
import mg.univfianar.these.cwmk.legacy.LegacyCwmInventory.Inventory;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.owlio.RoundTrip;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.formats.FunctionalSyntaxDocumentFormat;
import org.semanticweb.owlapi.io.StringDocumentTarget;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.profiles.OWL2DLProfile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Expérience E1.9 — tests par propriétés (protocole, ajout du 24/10/2026). Les entrées sont générées
 * aléatoirement (graine maîtresse fixée ; une graine par cas, rejouable) et l'oracle est l'énoncé du
 * chapitre : P1 (prop. 4.5 (i)) sur des ontologies de F_K, P2 (prop. 4.1, rem. 4.1, prop. 4.4) sur des
 * données au schéma d'OULAD, P3 (déf. 4.7 (ii), P5) sur des schémas relationnels. Tout contre-exemple
 * est consigné avec sa graine.
 *
 * Sorties : results/E1.9-proprietes.json et .csv.
 * Propriétés : e19.seed (défaut 20261024), e19.p1, e19.p2 (par forme), e19.p3 : nombres de cas.
 */
public final class E19PropertyTests {

    static final String TS = "2026-10-24T00:00:00Z";
    static final int MAX_EXAMPLES = 20;

    /** Bilan d'une propriété. */
    static final class Tally {
        final String id;
        final String statement;
        int cases;
        int holds;
        int violations;
        int skipped;
        int undecided;
        final Map<String, Integer> details = new LinkedHashMap<>();
        final List<Map<String, Object>> counterexamples = new ArrayList<>();

        Tally(String id, String statement) {
            this.id = id;
            this.statement = statement;
        }

        void ok() {
            cases++;
            holds++;
        }

        void fail(Map<String, Object> example) {
            cases++;
            violations++;
            if (counterexamples.size() < MAX_EXAMPLES) {
                counterexamples.add(example);
            }
        }

        void count(String key) {
            details.merge(key, 1, Integer::sum);
        }

        Map<String, Object> toMap() {
            return RunMetadata.ordered("id", id, "statement", statement, "cases", cases, "holds", holds,
                    "violations", violations, "skipped", skipped, "undecided", undecided, "details", details,
                    "counterexamples", counterexamples);
        }
    }

    private E19PropertyTests() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        long master = Long.parseLong(System.getProperty("e19.seed", "20261024"));
        int n1 = Integer.parseInt(System.getProperty("e19.p1", "500"));
        int n2 = Integer.parseInt(System.getProperty("e19.p2", "200"));
        int n3 = Integer.parseInt(System.getProperty("e19.p3", "200"));
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        List<EPackage> dynamic = new ArrayList<>(List.of(layer.cwm()));
        dynamic.addAll(layer.knowledge());
        Path tmp = Files.createTempDirectory("cwmk-e19");

        long t0 = System.nanoTime();
        List<Tally> tallies = new ArrayList<>(p1(master, n1, f, dynamic, tmp));
        long t1 = System.nanoTime();
        tallies.addAll(p2(master, n2, f));
        long t2 = System.nanoTime();
        tallies.addAll(p3(master, n3, f, layer, dynamic, tmp));
        long t3 = System.nanoTime();
        List<Map<String, Object>> replays = replays(f, dynamic, tmp, Integer.parseInt(System.getProperty("e19.replays", "10")));

        Map<String, Object> config = RunMetadata.ordered("masterSeed", master, "p1Ontologies", n1, "p2DatasetsPerForm", n2,
                "p3Schemas", n3, "caseSeed", "Random(masterSeed + 1 000 003 × propriété + indice)",
                "maxCounterexamplesKept", MAX_EXAMPLES);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.9/proprietes", config));
        out.put("durationsSeconds", RunMetadata.ordered("P1", (t1 - t0) / 1e9, "P2", (t2 - t1) / 1e9, "P3", (t3 - t2) / 1e9));
        out.put("properties", tallies.stream().map(Tally::toMap).toList());
        out.put("reasonerReplays", replays);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E1.9-proprietes.json").toFile(), out);
        StringBuilder csv = new StringBuilder("id,cases,holds,violations,skipped,undecided,statement\n");
        for (Tally t : tallies) {
            csv.append(String.join(",", t.id, String.valueOf(t.cases), String.valueOf(t.holds), String.valueOf(t.violations),
                    String.valueOf(t.skipped), String.valueOf(t.undecided), "\"" + t.statement.replace("\"", "'") + "\"")).append('\n');
        }
        Files.writeString(results.resolve("E1.9-proprietes.csv"), csv.toString(), StandardCharsets.UTF_8);
        for (Tally t : tallies) {
            System.out.printf("[E1.9] %s : %d cas, %d tenus, %d violations, %d écartés, %d non décidés%n",
                    t.id, t.cases, t.holds, t.violations, t.skipped, t.undecided);
        }
    }

    static long seed(long master, int property, int index) {
        return master + 1_000_003L * property + index;
    }

    // ------------------------------------------------------------------ P1 : aller-retour sur F_K

    static List<Tally> p1(long master, int n, CwmObjects f, List<EPackage> dynamic, Path tmp) throws Exception {
        Tally strict = new Tally("P1-FK", "prop. 4.5 (i) : O′ ≡ O pour O dans F_K (axiomes du tableau 4.4)");
        Tally wide = new Tally("P1-FK-elargi", "prop. 4.5 (i) : O′ ≡ O pour O dans F_K élargi (réécritures D-27, DataOneOf D-12)");
        RoundTrip rt = new RoundTrip(f, dynamic);
        for (int i = 0; i < n; i++) {
            boolean extended = i % 2 == 1;
            Tally t = extended ? wide : strict;
            long s = seed(master, 1, i);
            OWLOntologyManager m = OWLManager.createOWLOntologyManager();
            OWLOntology o = new FkOntologyGenerator(m.getOWLDataFactory(), s, extended).generate(m, "o" + i);
            var profile = new OWL2DLProfile().checkOntology(o);
            if (!profile.isInProfile()) {
                t.skipped++;
                t.count("hors profil OWL 2 DL (générateur)");
                profile.getViolations().forEach(v -> t.count("violation de profil : " + v.getClass().getSimpleName()));
                continue;
            }
            try {
                RoundTrip.Report r = rt.run(o, tmp.resolve("p1.xmi"));
                // Préservé = présent à l'identique dans O′, ou impliqué par O′ selon au moins un raisonneur ; violation
                // seulement si aucun ne trouve l'implication (protocole, croisement des raisonneurs). Un axiome présent
                // qu'un raisonneur déclare non impliqué révèle un défaut de ce raisonneur (D-45), compté à part.
                long notEntailed = r.rows().stream().filter(x -> x.logical() && !x.syntactic()
                        && x.entailed() != RoundTrip.Entailed.YES && x.entailedSecond() != RoundTrip.Entailed.YES
                        && (x.entailed() == RoundTrip.Entailed.NO || x.entailedSecond() == RoundTrip.Entailed.NO)).count();
                long hermitDefects = r.rows().stream()
                        .filter(x -> x.logical() && x.syntactic() && x.entailed() == RoundTrip.Entailed.NO).count();
                long openlletDefects = r.rows().stream()
                        .filter(x -> x.logical() && x.syntactic() && x.entailedSecond() == RoundTrip.Entailed.NO).count();
                if (hermitDefects > 0) {
                    t.details.merge("HermiT : axiome présent déclaré non impliqué (D-45)", (int) hermitDefects, Integer::sum);
                    t.details.merge("graines concernées (D-45) : " + s, 1, Integer::sum);
                }
                if (openlletDefects > 0) {
                    t.details.merge("Openllet : axiome présent déclaré non impliqué", (int) openlletDefects, Integer::sum);
                    t.details.merge("graines concernées (Openllet) : " + s, 1, Integer::sum);
                }
                if (r.reasonerDisagreements() > 0) {
                    t.details.merge("désaccords HermiT / Openllet (implications et cohérence)", r.reasonerDisagreements(), Integer::sum);
                    t.details.merge("graines avec désaccord : " + s, 1, Integer::sum);
                }
                if (r.sourceConsistentSecond() != null && r.sourceConsistentSecond() != r.sourceConsistent()) {
                    t.count("cohérence de O : désaccord des raisonneurs");
                }
                long na = r.rows().stream().filter(x -> x.logical() && x.entailed() == RoundTrip.Entailed.NA).count();
                long identical = r.rows().stream().filter(RoundTrip.AxiomRow::syntactic).count();
                t.undecided += (int) na + r.reverseNa();
                t.count(r.sourceConsistent() ? "ontologies cohérentes" : "ontologies incohérentes");
                t.details.merge("axiomes", r.sourceAxioms(), Integer::sum);
                t.details.merge("axiomes identiques après aller-retour", (int) identical, Integer::sum);
                r.rows().stream().filter(x -> !x.status().equals("SUPPORTED")).forEach(x -> t.count("statut " + x.status()
                        + " : " + x.axiomType() + (x.reason().isEmpty() ? "" : " — " + x.reason())));
                boolean reverseOk = r.reverseNotEntailedByBoth() == 0;
                boolean holds = r.sourceConsistent()
                        ? notEntailed == 0 && reverseOk && r.resultConsistent()
                        : !r.resultConsistent();
                if (holds) {
                    t.ok();
                } else {
                    t.fail(RunMetadata.ordered("seed", s, "extended", extended, "sourceConsistent", r.sourceConsistent(),
                            "resultConsistent", r.resultConsistent(), "notEntailed", r.rows().stream()
                                    .filter(x -> x.logical() && !x.syntactic() && x.entailed() == RoundTrip.Entailed.NO)
                                    .map(RoundTrip.AxiomRow::axiom).toList(),
                            "extra", r.reverseExtra(), "ontology", functional(m, o)));
                }
            } catch (Exception | Error e) {
                t.fail(RunMetadata.ordered("seed", s, "extended", extended, "exception", e.getClass().getSimpleName() + " : "
                        + e.getMessage(), "ontology", functional(m, o)));
            }
        }
        return List.of(strict, wide);
    }

    /** Cas de désaccord connus entre raisonneurs (D-45 : HermiT ; D-46 : Openllet), rejoués (protocole). */
    static final List<Object[]> KNOWN_DISAGREEMENTS = List.of(
            new Object[] {21261391L, false, "D-45"}, new Object[] {21261042L, true, "D-46"});

    /**
     * Rejeu des désaccords : R fois, avec des raisonneurs neufs, implications de chaque axiome logique de O sur O
     * (« direct ») puis sur O′ (« aller-retour ») ; nombre de rejeux où un raisonneur répond « non impliqué ».
     */
    static List<Map<String, Object>> replays(CwmObjects f, List<EPackage> dynamic, Path tmp, int runs) throws Exception {
        RoundTrip rt = new RoundTrip(f, dynamic);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object[] k : KNOWN_DISAGREEMENTS) {
            long seed = (Long) k[0];
            boolean extended = (Boolean) k[1];
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (String key : List.of("directHermit", "directOpenllet", "roundTripHermit", "roundTripOpenllet")) {
                counts.put(key, 0);
            }
            for (int i = 0; i < runs; i++) {
                OWLOntologyManager m = OWLManager.createOWLOntologyManager();
                OWLOntology o = new FkOntologyGenerator(m.getOWLDataFactory(), seed, extended).generate(m, "rejeu");
                for (var r : mg.univfianar.these.cwmk.owlio.Reasoners.all()) {
                    var reasoner = r.factory().createReasoner(o);
                    try {
                        boolean no = reasoner.isConsistent() && o.logicalAxioms().anyMatch(a -> {
                            try {
                                return !reasoner.isEntailed(a);
                            } catch (RuntimeException e) {
                                return false; // implication non décidée : pas une réponse « non »
                            }
                        });
                        if (no) {
                            counts.merge(r == mg.univfianar.these.cwmk.owlio.Reasoners.HERMIT ? "directHermit" : "directOpenllet", 1, Integer::sum);
                        }
                    } finally {
                        reasoner.dispose();
                    }
                }
                RoundTrip.Report rep = rt.run(o, tmp.resolve("rejeu.xmi"));
                if (rep.rows().stream().anyMatch(x -> x.logical() && x.entailed() == RoundTrip.Entailed.NO)) {
                    counts.merge("roundTripHermit", 1, Integer::sum);
                }
                if (rep.rows().stream().anyMatch(x -> x.logical() && x.entailedSecond() == RoundTrip.Entailed.NO)) {
                    counts.merge("roundTripOpenllet", 1, Integer::sum);
                }
            }
            Map<String, Object> row = RunMetadata.ordered("seed", seed, "extended", extended, "deviation", k[2], "runs", runs);
            row.putAll(counts);
            out.add(row);
            System.out.printf("[E1.9] rejeu %s (graine %d) : %s sur %d rejeux%n", k[2], seed, counts, runs);
        }
        return out;
    }

    private static String functional(OWLOntologyManager m, OWLOntology o) {
        try {
            StringDocumentTarget t = new StringDocumentTarget();
            m.saveOntology(o, new FunctionalSyntaxDocumentFormat(), t);
            String s = t.toString();
            return s.length() > 6000 ? s.substring(0, 6000) + " …" : s;
        } catch (Exception e) {
            return "(non sérialisable : " + e.getMessage() + ")";
        }
    }

    // ------------------------------------------------------------------ P2 : sémantique des correspondances

    static List<Tally> p2(long master, int n, CwmObjects f) throws Exception {
        Tally concord = new Tally("P2-prop4.1", "prop. 4.1 : pour (i)–(iii), détection SQL ⇔ incohérence de {α} ∪ A_D");
        Tally rem = new Tally("P2-rem4.1", "rem. 4.1 : pour (iv), {α} ∪ A_D n'est jamais incohérente");
        Tally k124 = new Tally("P2-prop4.4-K1K2K3c", "prop. 4.4 (i) : K1, K2 et K3 corrigée, acceptation ⇔ cohérence");
        Tally k5 = new Tally("P2-prop4.4-K5", "prop. 4.4 (ii) : K5, acceptation ⇒ cohérence");
        Tally k3w = new Tally("P2-K3-tel-qu-ecrit", "mesure : K3 telle qu'écrite, acceptation ⇔ cohérence (D-38)");
        ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
            Thread th = new Thread(r, "hermit");
            th.setDaemon(true);
            return th;
        });
        try {
            int index = 0;
            for (Form form : Form.values()) {
                for (int i = 0; i < n; i++, index++) {
                    long s = seed(master, 2, index);
                    Random rnd = new Random(s);
                    int k = rnd.nextInt(6);
                    try (Connection c = OuladDatabase.schemaOnly("e19_" + index)) {
                        Map<String, Object> sizes = randomOulad(c, rnd);
                        Dataset d = E16Concordance.dataset(c, f, form, 100, k);
                        long sql = E16Concordance.sqlDetection(c, form)[0];
                        Map<String, Object> h = E16Concordance.hermit(c, d, 60, pool, 1);
                        Object cons = h.get("consistent");
                        Map<String, Object> ex = RunMetadata.ordered("seed", s, "form", form.code, "k", k, "sizes", sizes,
                                "sqlViolations", sql, "consistent", cons);
                        if (!(cons instanceof Boolean consistent)) {
                            concord.undecided++;
                            continue;
                        }
                        // Croisement des raisonneurs (D-45) : verdict retenu seulement si Openllet concorde.
                        Object cons2 = E16Concordance.secondOpinion(c, d, 60, pool).get("consistent");
                        ex.put("openlletConsistent", cons2);
                        Tally target = form == Form.EXISTENTIAL ? rem : concord;
                        if (!consistent.equals(cons2)) {
                            target.undecided++;
                            target.count(cons2 == null ? "Openllet : délai dépassé ou échec" : "désaccord HermiT / Openllet");
                            if (target.counterexamples.size() < MAX_EXAMPLES) {
                                target.counterexamples.add(new LinkedHashMap<>(ex));
                            }
                            continue;
                        }
                        target.count("raisonneurs concordants");
                        if (form == Form.EXISTENTIAL) {
                            if (consistent) {
                                rem.ok();
                            } else {
                                rem.fail(ex);
                            }
                        } else if ((sql > 0) == !consistent) {
                            concord.ok();
                        } else {
                            concord.fail(ex);
                        }
                        boolean written = Boolean.TRUE.equals(E16Concordance.structureAcceptance(c, f, d, false).get("accepts"));
                        boolean corrected = Boolean.TRUE.equals(E16Concordance.structureAcceptance(c, f, d, true).get("accepts"));
                        Map<String, Object> exs = new LinkedHashMap<>(ex);
                        exs.put("acceptedAsWritten", written);
                        exs.put("acceptedCorrected", corrected);
                        switch (form) {
                            case EXISTENTIAL -> {
                                if (!written || consistent) {
                                    k5.ok();
                                } else {
                                    k5.fail(exs);
                                }
                                k5.count(written ? "acceptés" : "refusés");
                            }
                            case MAX_CARDINALITY -> {
                                if (corrected == consistent) {
                                    k124.ok();
                                } else {
                                    k124.fail(exs);
                                }
                                if (written == consistent) {
                                    k3w.ok();
                                } else {
                                    k3w.fail(exs);
                                }
                            }
                            default -> {
                                if (written == consistent) {
                                    k124.ok();
                                } else {
                                    k124.fail(exs);
                                }
                            }
                        }
                        try (Statement st = c.createStatement()) {
                            st.execute("SHUTDOWN");
                        }
                    } catch (Exception | Error e) {
                        (form == Form.EXISTENTIAL ? rem : concord).fail(RunMetadata.ordered("seed", s, "form", form.code, "k", k,
                                "exception", e.getClass().getSimpleName() + " : " + e.getMessage()));
                    }
                }
            }
        } finally {
            pool.shutdownNow();
        }
        return List.of(concord, rem, k124, k5, k3w);
    }

    /** Remplit le schéma d'OULAD (base vide en mémoire) de données aléatoires ; rend les tailles. */
    static Map<String, Object> randomOulad(Connection c, Random rnd) throws Exception {
        List<String> modules = new ArrayList<>(List.of("AAA", "BBB"));
        for (int i = 0; i < rnd.nextInt(4); i++) {
            modules.add("M" + (char) ('C' + i) + (char) ('C' + i));
        }
        List<String> presentations = List.of("2013J", "2014B", "2014J");
        List<String[]> courses = new ArrayList<>();
        for (String m : modules) {
            for (String p : presentations) {
                if ((p.equals("2013J") && (m.equals("AAA") || m.equals("BBB"))) || rnd.nextInt(3) == 0) {
                    courses.add(new String[] {m, p});
                }
            }
        }
        try (Statement s = c.createStatement()) {
            for (String m : modules) {
                s.execute("INSERT INTO Module VALUES ('" + m + "', 'P" + rnd.nextInt(3) + "', 'D" + rnd.nextInt(2) + "')");
            }
            for (String[] co : courses) {
                s.execute("INSERT INTO courses VALUES ('" + co[0] + "', '" + co[1] + "', 240)");
            }
        }
        int nAssess = 1 + rnd.nextInt(8);
        try (PreparedStatement p = c.prepareStatement("INSERT INTO assessments VALUES (?, ?, ?, 'TMA', NULL, ?)")) {
            for (int i = 1; i <= nAssess; i++) {
                String[] co = courses.get(rnd.nextInt(courses.size()));
                p.setInt(1, i);
                p.setString(2, co[0]);
                p.setString(3, co[1]);
                p.setInt(4, rnd.nextInt(101));
                p.executeUpdate();
            }
        }
        int nSites = rnd.nextInt(40);
        try (PreparedStatement p = c.prepareStatement("INSERT INTO vle VALUES (?, ?, ?, 'page', NULL, NULL)")) {
            for (int i = 1; i <= nSites; i++) {
                String[] co = courses.get(rnd.nextInt(courses.size()));
                p.setInt(1, 1000 + i);
                p.setString(2, co[0]);
                p.setString(3, co[1]);
                p.executeUpdate();
            }
        }
        String[] results = {"Pass", "Distinction", "Withdrawn", "Fail"};
        int pool = 1 + rnd.nextInt(40);
        Set<String> seen = new LinkedHashSet<>();
        int nInfo = rnd.nextInt(80);
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO studentInfo VALUES (?, ?, ?, 'M', 'R', 'HE', NULL, '0-35', 0, 60, 'N', ?)")) {
            for (int i = 0; i < nInfo; i++) {
                String[] co = courses.get(rnd.nextInt(courses.size()));
                int student = 1 + rnd.nextInt(pool);
                if (seen.add(co[0] + "/" + co[1] + "/" + student)) {
                    p.setString(1, co[0]);
                    p.setString(2, co[1]);
                    p.setInt(3, student);
                    p.setString(4, results[rnd.nextInt(results.length)]);
                    p.executeUpdate();
                }
            }
        }
        Set<String> marks = new LinkedHashSet<>();
        int nMarks = rnd.nextInt(150);
        try (PreparedStatement p = c.prepareStatement("INSERT INTO studentAssessment VALUES (?, ?, 0, 0, ?)")) {
            for (int i = 0; i < nMarks; i++) {
                int a = 1 + rnd.nextInt(nAssess);
                int student = 1 + rnd.nextInt(pool);
                if (marks.add(a + "/" + student)) {
                    p.setInt(1, a);
                    p.setInt(2, student);
                    if (rnd.nextInt(10) == 0) {
                        p.setNull(3, java.sql.Types.INTEGER);
                    } else {
                        p.setInt(3, rnd.nextInt(101));
                    }
                    p.executeUpdate();
                }
            }
        }
        return RunMetadata.ordered("modules", modules.size(), "courses", courses.size(), "assessments", nAssess,
                "sites", nSites, "studentInfo", seen.size(), "studentAssessment", marks.size());
    }

    // ------------------------------------------------------------------ P3 : schémas relationnels aléatoires

    static List<Tally> p3(long master, int n, CwmObjects f, KnowledgeMetamodel.Layer layer, List<EPackage> dynamic, Path tmp)
            throws Exception {
        Tally nonReg = new Tally("P3-def4.7", "déf. 4.7 (ii) : mêmes diagnostics avec le CWM d'origine et le CWM étendu");
        Tally leaks = new Tally("P3-fuites", "P5 : aucune référence d'un objet CWM vers la couche après T_MD→K");
        Tally unchanged = new Tally("P3-md2k-cwm-inchange", "section 4.6.5 (d) : T_MD→K laisse l'inventaire CWM inchangé");
        Tally ignorant = new Tally("P3-outil-ignorant", "P5 (D-42) : outil ignorant, lecture tolérante et fichier séparé = projection");
        Tally aware = new Tally("P3-outil-informe", "P5 (D-42) : outil informé = projection + une ligne par racine de la couche");
        E18LegacyTools.ResourceSetFactory awareRs = new E18LegacyTools.ResourceSetFactory(true);
        E18LegacyTools.ResourceSetFactory ignorantRs = new E18LegacyTools.ResourceSetFactory(false);
        for (int i = 0; i < n; i++) {
            long s = seed(master, 3, i);
            Random rnd = new Random(s);
            String ddl = randomDdl(rnd);
            try (Connection c = java.sql.DriverManager.getConnection("jdbc:h2:mem:e19p3_" + i + ";DATABASE_TO_UPPER=FALSE")) {
                try (Statement st = c.createStatement()) {
                    for (String stmt : ddl.split(";\n")) {
                        if (!stmt.isBlank()) {
                            st.execute(stmt);
                        }
                    }
                }
                RelationalImporter.Result model = new RelationalImporter(f).importSchema(c, "p3_" + i, "PUBLIC");
                Path base = tmp.resolve("p3-base.xmi");
                ModelFiles.save(base, EcoreUtil.copyAll(List.of(model.catalog())));
                List<String> eOrig = ModelFiles.errors(ModelFiles.load(base, List.of(layer.cwm())));
                List<String> eExt = ModelFiles.errors(ModelFiles.load(base, dynamic));
                Map<String, Object> ex = RunMetadata.ordered("seed", s, "ddl", ddl);
                if (eOrig.equals(eExt)) {
                    nonReg.ok();
                } else {
                    Map<String, Object> e = new LinkedHashMap<>(ex);
                    e.put("errorsOriginal", eOrig);
                    e.put("errorsExtended", eExt);
                    nonReg.fail(e);
                }

                TransfoContext ctx = new TransfoContext(f, "http://fianarantsoa.mg/these/e19/p3#", "p3", TS, Map.of(), List.of());
                new Md2k(ctx, Md2k.Config.all()).run(List.of(model.catalog()));
                List<EObject> all = new ArrayList<>(List.of(model.catalog()));
                all.addAll(ctx.roots());
                Path ext = tmp.resolve("p3-ext.xmi");
                ModelFiles.save(ext, EcoreUtil.copyAll(all));
                Map<String, Object> lk = E18LegacyTools.leaks(ModelFiles.load(ext, dynamic), layer.cwm());
                if (((Integer) lk.get("total")) == 0) {
                    leaks.ok();
                } else {
                    Map<String, Object> e = new LinkedHashMap<>(ex);
                    e.put("leaks", lk);
                    leaks.fail(e);
                }
                Path proj = tmp.resolve("p3-proj.xmi");
                int knowledgeRoots = E18LegacyTools.project(ext, dynamic, layer.cwm(), proj);
                E18LegacyTools.split(ext, dynamic, layer.cwm(), tmp.resolve("p3-cwm.xmi"), tmp.resolve("p3-k.xmi"));
                Inventory before = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorantRs.create(), base, Map.of()));
                Inventory projection = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorantRs.create(), proj, Map.of()));
                Inventory lax = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorantRs.create(), ext, E18LegacyTools.laxOptions()));
                Inventory split = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorantRs.create(), tmp.resolve("p3-cwm.xmi"), Map.of()));
                Inventory informed = LegacyCwmInventory.inventory(LegacyCwmInventory.load(awareRs.create(), ext, Map.of()));
                if (before.lines().equals(projection.lines())) {
                    unchanged.ok();
                } else {
                    unchanged.fail(ex);
                }
                if (lax.lines().equals(projection.lines()) && split.lines().equals(projection.lines())) {
                    ignorant.ok();
                } else {
                    ignorant.fail(ex);
                }
                if (informed.lines().containsAll(projection.lines())
                        && informed.lines().size() == projection.lines().size() + knowledgeRoots) {
                    aware.ok();
                } else {
                    Map<String, Object> e = new LinkedHashMap<>(ex);
                    e.put("knowledgeRoots", knowledgeRoots);
                    e.put("informedLines", informed.lines().size());
                    e.put("projectionLines", projection.lines().size());
                    aware.fail(e);
                }
                nonReg.details.merge("tables", model.tables().size(), Integer::sum);
                nonReg.details.merge("racines de la couche produites", knowledgeRoots, Integer::sum);
            } catch (Exception | Error e) {
                nonReg.fail(RunMetadata.ordered("seed", s, "ddl", ddl, "exception", e.getClass().getSimpleName() + " : " + e.getMessage()));
            }
        }
        return List.of(nonReg, leaks, unchanged, ignorant, aware);
    }

    /** DDL aléatoire : 1 à 5 tables, colonnes typées, clés primaires, uniques et étrangères, CHECK variés. */
    static String randomDdl(Random rnd) {
        StringBuilder ddl = new StringBuilder();
        int nt = 1 + rnd.nextInt(5);
        List<Integer> withPk = new ArrayList<>();
        for (int t = 0; t < nt; t++) {
            List<String> cols = new ArrayList<>();
            List<String> numeric = new ArrayList<>();
            List<String> text = new ArrayList<>();
            boolean pk = rnd.nextInt(5) != 0;
            cols.add("id INTEGER NOT NULL" + (pk ? " PRIMARY KEY" : ""));
            numeric.add("id");
            int nc = rnd.nextInt(5);
            for (int k = 0; k < nc; k++) {
                String name = "c" + k;
                switch (rnd.nextInt(3)) {
                    case 0 -> {
                        cols.add(name + " INTEGER" + (rnd.nextBoolean() ? " NOT NULL" : ""));
                        numeric.add(name);
                    }
                    case 1 -> {
                        cols.add(name + " DECIMAL(6,2)" + (rnd.nextBoolean() ? " NOT NULL" : ""));
                        numeric.add(name);
                    }
                    default -> {
                        cols.add(name + " VARCHAR(20)" + (rnd.nextBoolean() ? " NOT NULL" : ""));
                        text.add(name);
                    }
                }
            }
            if (!withPk.isEmpty() && rnd.nextInt(5) < 3) {
                int target = withPk.get(rnd.nextInt(withPk.size()));
                cols.add("ref" + target + " INTEGER" + (rnd.nextBoolean() ? " NOT NULL" : "") + " REFERENCES T" + target + "(id)");
            }
            if (numeric.size() > 1 && rnd.nextInt(3) == 0) {
                String col = numeric.get(1 + rnd.nextInt(numeric.size() - 1));
                int a = rnd.nextInt(50);
                cols.add("CHECK (" + switch (rnd.nextInt(4)) {
                    case 0 -> col + " BETWEEN " + a + " AND " + (a + 1 + rnd.nextInt(100));
                    case 1 -> col + " >= " + a;
                    case 2 -> col + " < " + (a + 10);
                    default -> col + " IN (1, 2, 3)";
                } + ")");
            }
            if (!text.isEmpty() && rnd.nextInt(4) == 0) {
                cols.add("CHECK (" + text.get(0) + " IN ('x', 'y'))");
            }
            if (cols.size() > 1 && rnd.nextInt(4) == 0) {
                String col = cols.get(1).split(" ")[0];
                if (!col.equals("CHECK")) {
                    cols.add("UNIQUE (" + col + ")");
                }
            }
            ddl.append("CREATE TABLE T").append(t).append(" (").append(String.join(", ", cols)).append(");\n");
            if (pk) {
                withPk.add(t);
            }
        }
        return ddl.toString();
    }
}
