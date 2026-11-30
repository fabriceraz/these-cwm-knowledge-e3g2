package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.E17Illustration;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.owlio.KnowledgeToOwl;
import mg.univfianar.these.cwmk.owlio.OntologyFiles;
import mg.univfianar.these.cwmk.reinjection.DualOracle;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.transfo.AlignmentDegrees;
import mg.univfianar.these.cwmk.transfo.CaseStudy;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * G2.2 : contrôle de l'ontologie de la génération 2, sur les seuls cycles 1 à 8 (2013) : réglage sans lecture de 2014.
 * Fragment F_K et aller-retour OWL (E1.4), α5 contre β1-β3 (E1.7), cohérence de O^e, puis de O^e ∪ A_{D_t} à chaque cycle, sous les deux
 * raisonneurs. Une base incohérente rendrait (V2) sans objet. Sorties : results/G2/G2.2-ontologie.json.
 */
public final class G2OntologyCheck {

    static final String ONTOLOGY = "spec/ontologie-g2.ofn";
    /** S7 (D5-19) : ontologie v2, où PreditReussite devient PreditSansSuivi ; choisie par g2.ontologie=v2. */
    static final String ONTOLOGY_V2 = "spec/ontologie-g2-v2.ofn";

    /** Ontologie gelée de la génération 2 choisie pour ce processus. */
    static String ontology() {
        return "v2".equals(System.getProperty("g2.ontologie")) ? ONTOLOGY_V2 : ONTOLOGY;
    }
    static final int LAST_TUNING_CYCLE = 8;

    private G2OntologyCheck() {
    }

    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("date", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        out.put("ontologie", ONTOLOGY);
        out.put("empreinte", java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(root.resolve(ONTOLOGY)))));
        out.put("commit", System.getProperty("g2.commit"));

        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CaseStudy.Setup s = CaseStudy.load(root, layer, true, ONTOLOGY);
        OWLOntology oe = s.oeOwl();
        Set<OWLAxiom> logical = new LinkedHashSet<>();
        oe.logicalAxioms().filter(a -> !a.isOfType(AxiomType.ABoxAxiomTypes)).forEach(logical::add);
        out.put("axiomesLogiques", logical.size());
        out.put("concepts", oe.classesInSignature().count());

        // E1.4 : aller-retour dans la couche Knowledge.
        OWLOntology back = new KnowledgeToOwl(OWLManager.createOWLOntologyManager()).serialize(s.oe().ontology());
        Set<OWLAxiom> original = new LinkedHashSet<>();
        oe.logicalAxioms().forEach(a -> original.add(a.getAxiomWithoutAnnotations()));
        Set<OWLAxiom> returned = new LinkedHashSet<>();
        back.logicalAxioms().forEach(a -> returned.add(a.getAxiomWithoutAnnotations()));
        Set<String> lost = new TreeSet<>();
        original.stream().filter(a -> !returned.contains(a)).forEach(a -> lost.add(a.toString()));
        Set<String> added = new TreeSet<>();
        returned.stream().filter(a -> !original.contains(a)).forEach(a -> added.add(a.toString()));
        DualOracle equivalence = new DualOracle();
        out.put("allerRetour", Map.of("perdus", lost, "ajoutes", added,
                "nonImpliquesAller", notEntailed(equivalence, returned, original),
                "nonImpliquesRetour", notEntailed(equivalence, original, returned)));

        // E1.7 : le conflit construit reste le même.
        E17Illustration.Run run = E17Illustration.transform(s, oe, out.get("date").toString());
        List<Map<String, Object>> conflicts = new ArrayList<>();
        for (AlignmentDegrees.Verdict v : run.verdicts().values()) {
            if ("conflict".equals(v.degree())) {
                conflicts.add(Map.of("axiome", v.axiom(), "insatisfiables", v.newlyUnsatisfiable()));
            }
        }
        out.put("conflitsAlignement", conflicts);
        Map<String, Integer> degrees = new LinkedHashMap<>();
        run.verdicts().values().forEach(v -> degrees.merge(v.degree(), 1, Integer::sum));
        out.put("degres", degrees);
        CaseStudy.Setup s1 = CaseStudy.load(root, layer);
        Map<String, Integer> degrees1 = new LinkedHashMap<>();
        E17Illustration.transform(s1, s1.oeOwl(), out.get("date").toString()).verdicts().values()
                .forEach(v -> degrees1.merge(v.degree(), 1, Integer::sum));
        out.put("degresOntologieE3", degrees1);

        DualOracle oracle = new DualOracle();
        DualOracle.Analysis tbox = oracle.analyse(logical);
        out.put("Oe", Map.of("coherente", tbox.consistent(), "insatisfiables", names(tbox.unsatisfiable()), "desaccord", tbox.disagreement()));

        // Cycles de réglage : ABox d'E3 sous l'ontologie d'E3 (repère), puis ABox de la génération 2.
        OWLOntology old = OntologyFiles.load(OWLManager.createOWLOntologyManager(), root.resolve("spec/ontologie-cas-etude.ofn"));
        Set<OWLAxiom> oldLogical = new LinkedHashSet<>();
        old.logicalAxioms().filter(a -> !a.isOfType(AxiomType.ABoxAxiomTypes)).forEach(oldLogical::add);
        Path db = Path.of(System.getenv("LOCALAPPDATA"), "cwmk-g2", "h2", "S0-g0");
        OuladDatabase.Loaded loaded = OuladDatabase.openFull(db, root.resolve("data/oulad"));
        List<Map<String, Object>> cycles = new ArrayList<>();
        try (Connection c = loaded.connection()) {
            WindowFeatures data = new WindowFeatures(c);
            E3Abox base = new E3Abox(c, data);
            G2Abox abox = new G2Abox(c, data, base);
            for (Cycle cy : WindowFeatures.cycles()) {
                if (cy.t() > LAST_TUNING_CYCLE) {
                    break;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("cycle", cy.t());
                row.put("presentation", cy.presentation());
                Set<OWLAxiom> a3 = base.of(cy);
                Set<OWLAxiom> a2 = abox.of(cy);
                row.put("axiomesE3", a3.size());
                row.put("axiomesG2", a2.size());
                row.put("E3", consistency(oldLogical, a3));
                row.put("G2", consistency(logical, a2));
                row.putAll(counts(a2));
                cycles.add(row);
                System.out.println(row);
            }
            out.put("injections", injections(logical, abox.of(WindowFeatures.cycles().get(3))));
        }
        out.put("cycles", cycles);
        Files.createDirectories(root.resolve("results/G2"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(root.resolve("results/G2/G2.2-ontologie.json").toFile(), out);
        Map<String, Object> summary = new LinkedHashMap<>(out);
        summary.remove("cycles");
        System.out.println(summary);
    }

    /** Un test qui ne peut pas échouer ne prouve rien : chaque exclusion doit rendre l'ABox incohérente sur un fait injecté. */
    private static List<Map<String, Object>> injections(Set<OWLAxiom> tbox, Set<OWLAxiom> abox) {
        var df = OWLManager.getOWLDataFactory();
        var a = df.getOWLNamedIndividual(org.semanticweb.owlapi.model.IRI.create(Vocabulary.INDIVIDUAL + "injecte"));
        var b = df.getOWLNamedIndividual(org.semanticweb.owlapi.model.IRI.create(Vocabulary.INDIVIDUAL + "injecte2"));
        var m1 = df.getOWLNamedIndividual(org.semanticweb.owlapi.model.IRI.create(Vocabulary.INDIVIDUAL + "Module_AAA"));
        var m2 = df.getOWLNamedIndividual(org.semanticweb.owlapi.model.IRI.create(Vocabulary.INDIVIDUAL + "Module_BBB"));
        List<Object[]> cases = new ArrayList<>();
        for (String[] pair : new String[][] {{"Diplome", "Echec"}, {"Diplome", "EnAbandon"}, {"Echec", "EnAbandon"}, {"EnCours", "Diplome"},
                {"EnCours", "EnAbandon"}, {"EvaluationReussie", "EvaluationEchouee"}, {"Devoir", "Examen"}, {"DevoirTuteur", "DevoirAuto"},
                {"Consultation", "Interaction"}, {"Collaboration", "AutoEvaluation"}, {"Etudiant", "Evaluation"}, {"Etudiant", "Activite"},
                {"Module", "Programme"}, {"EtudiantActif", "EtudiantInactif"}, {"PreditARisque", mg.univfianar.these.cwmk.strategies.windowed.S1WindowedRules.noFollow()}}) {
            cases.add(new Object[] {pair[0] + " + " + pair[1], true, Set.of(df.getOWLClassAssertionAxiom(Vocabulary.cls(pair[0]), a),
                    df.getOWLClassAssertionAxiom(Vocabulary.cls(pair[1]), a))});
        }
        cases.add(new Object[] {"inactif + activite observee", true, Set.of(df.getOWLClassAssertionAxiom(Vocabulary.cls("EtudiantInactif"), a),
                df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aActivite"), a, b))});
        cases.add(new Object[] {"activite sur un module (portee)", true, Set.of(df.getOWLClassAssertionAxiom(Vocabulary.cls("Module"), b),
                df.getOWLClassAssertionAxiom(Vocabulary.cls("Etudiant"), a),
                df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aActivite"), a, b))});
        cases.add(new Object[] {"suit deux modules (pas de nom unique)", false, Set.of(
                df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("suit"), a, m1),
                df.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("suit"), a, m2))});
        cases.add(new Object[] {"temoin : Diplome + Distinction", false, Set.of(df.getOWLClassAssertionAxiom(Vocabulary.cls("Diplome"), a),
                df.getOWLClassAssertionAxiom(Vocabulary.cls("Distinction"), a))});
        cases.add(new Object[] {"temoin : PreditARisque + Diplome", false, Set.of(df.getOWLClassAssertionAxiom(Vocabulary.cls("PreditARisque"), a),
                df.getOWLClassAssertionAxiom(Vocabulary.cls("Diplome"), a))});
        List<Map<String, Object>> out = new ArrayList<>();
        DualOracle oracle = new DualOracle();
        for (Object[] c : cases) {
            Set<OWLAxiom> all = new LinkedHashSet<>(tbox);
            all.addAll(abox);
            @SuppressWarnings("unchecked") Set<OWLAxiom> extra = (Set<OWLAxiom>) c[2];
            all.addAll(extra);
            DualOracle.Answer r = oracle.consistentOnly(all);
            out.add(Map.of("cas", c[0], "incoherenceAttendue", c[1], "coherente", r.value(), "desaccord", r.disagreement(),
                    "conforme", r.value() != (Boolean) c[1]));
        }
        return out;
    }

    private static List<String> notEntailed(DualOracle oracle, Set<OWLAxiom> base, Set<OWLAxiom> axioms) {
        return axioms.stream().filter(x -> !oracle.entailsAll(base, Set.of(x)).value()).map(OWLAxiom::toString).sorted().toList();
    }

    private static Map<String, Object> consistency(Set<OWLAxiom> tbox, Set<OWLAxiom> abox) {
        Set<OWLAxiom> all = new LinkedHashSet<>(tbox);
        all.addAll(abox);
        DualOracle oracle = new DualOracle();
        long t0 = System.nanoTime();
        DualOracle.Answer a = oracle.consistentOnly(all);
        return Map.of("coherente", a.value(), "desaccord", a.disagreement(), "secondes", Math.round((System.nanoTime() - t0) / 1e8) / 10.0);
    }

    private static Map<String, Object> counts(Set<OWLAxiom> abox) {
        Map<String, Long> byConcept = new java.util.TreeMap<>();
        for (OWLAxiom a : abox) {
            if (a instanceof org.semanticweb.owlapi.model.OWLClassAssertionAxiom ca && !ca.getClassExpression().isAnonymous()) {
                byConcept.merge(ca.getClassExpression().asOWLClass().getIRI().getShortForm(), 1L, Long::sum);
            }
        }
        return Map.of("assertions", byConcept);
    }

    private static List<String> names(Set<OWLClass> classes) {
        return classes.stream().map(c -> c.getIRI().getShortForm()).sorted().toList();
    }
}
