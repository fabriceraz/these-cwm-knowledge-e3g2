package mg.univfianar.these.cwmk.experiments.e3;

import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Cycle;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.Submission;
import mg.univfianar.these.cwmk.strategies.windowed.WindowFeatures.WindowInscription;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ABox induite A_{D_t} des données présentées au cycle t = (présentation, fenêtre j), par les seules correspondances
 * explicites de spec/oulad-mapping.md (identité des individus D-37), sur le modèle d'E2Abox (FULL) restreint à la
 * fenêtre (spec/scenarios-derive.md : la réinjection, (V2) et le capteur portent sur les données de la fenêtre t) :
 * <ul>
 *   <li>Etudiant(i) pour chaque inscription encore inscrite au début de la fenêtre ;</li>
 *   <li>aActivite(i, a_i) et Activite(a_i) si l'inscription a au moins un clic dans la fenêtre ; en outre
 *       ActiviteReguliere(a_i) si elle a au moins {@link #REGULAR_ACTIVE_DAYS} jours actifs dans la fenêtre (comptage
 *       au chargement, comme EvaluationEchouee ; présent dès le cycle 1, il ne sert qu'après la redéfinition
 *       d'EtudiantActif du scénario S4, D3-4) ;</li>
 *   <li>aPasse(i, e) pour chaque évaluation remise dans la fenêtre, EvaluationEchouee(e) si le score est inférieur à
 *       40, Evaluation(e) sinon ;</li>
 *   <li>EnAbandon(i) si la désinscription tombe dans la fenêtre ; à la dernière fenêtre, Diplome(i) si le résultat
 *       final est Pass ou Distinction et que l'inscription n'est pas désinscrite (Diplome ⊓ EnAbandon ⊑ ⊥ dans O^e) ;</li>
 *   <li>la dimension Module (Module, Programme, Domaine), comme en E2.</li>
 * </ul>
 */
final class E3Abox {

    /** Seuil d'ActiviteReguliere : au moins un jour actif par semaine (fenêtre la plus courte : 8,6 semaines), D3-4. */
    static final int REGULAR_ACTIVE_DAYS = 8;
    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    private final Map<Integer, Set<OWLAxiom>> cache = new HashMap<>();
    private final Map<Integer, Set<OWLAxiom>> plusCache = new HashMap<>();
    private final Connection c;
    private final WindowFeatures data;
    /** Lignes présentées au chargement et refusées (S5) : {id_assessment, id_student, date_submitted, score}. */
    private final java.util.List<int[]> refused;
    private Set<OWLAxiom> hierarchy;

    E3Abox(Connection c, WindowFeatures data) {
        this(c, data, java.util.List.of());
    }

    E3Abox(Connection c, WindowFeatures data, java.util.List<int[]> refused) {
        this.c = c;
        this.data = data;
        this.refused = java.util.List.copyOf(refused);
    }

    /** Lignes refusées d'un fichier studentAssessment-refusees.csv (S5) ; vide si le fichier n'existe pas. */
    static java.util.List<int[]> readRefused(java.nio.file.Path csv) throws java.io.IOException {
        java.util.List<int[]> out = new java.util.ArrayList<>();
        if (!java.nio.file.Files.exists(csv)) {
            return out;
        }
        java.util.List<String> lines = java.nio.file.Files.readAllLines(csv, java.nio.charset.StandardCharsets.UTF_8);
        for (String line : lines.subList(1, lines.size())) {
            String[] r = line.replace("\"", "").split(",", -1);
            out.add(new int[] {Integer.parseInt(r[0]), Integer.parseInt(r[1]), Integer.parseInt(r[2]), Integer.parseInt(r[4])});
        }
        return out;
    }

    /**
     * ABox induite par D⁺_t (définition 6.5, capteur) : celle de D_t, plus les lignes présentées au chargement et
     * refusées (S5 : un second résultat pour une même inscription et une même évaluation). Égale à {@link #of} sans
     * lignes refusées.
     */
    Set<OWLAxiom> plus(Cycle cycle) throws SQLException {
        if (refused.isEmpty()) {
            return of(cycle);
        }
        Set<OWLAxiom> cached = plusCache.get(cycle.t());
        if (cached != null) {
            return cached;
        }
        Map<Integer, String> moduleOf = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_assessment, code_module FROM assessments WHERE code_presentation = ?")) {
            ps.setString(1, cycle.presentation());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    moduleOf.put(rs.getInt(1), rs.getString(2));
                }
            }
        }
        Map<String, WindowInscription> inscriptions = new HashMap<>();
        for (WindowInscription i : data.of(cycle.presentation(), cycle.window())) {
            inscriptions.put(i.module() + "_" + i.student(), i);
        }
        Set<OWLAxiom> out = new LinkedHashSet<>(of(cycle));
        for (int[] r : refused) {
            String module = moduleOf.get(r[0]);
            WindowInscription i = module == null ? null : inscriptions.get(module + "_" + r[1]);
            if (i == null) {
                continue;
            }
            int lo = WindowFeatures.firstDay(i.length(), cycle.window());
            int hi = WindowFeatures.cutDay(i.length(), cycle.window());
            if (r[2] < lo || r[2] > hi || (i.unregistration() != null && i.unregistration() < lo)) {
                continue;
            }
            OWLNamedIndividual ind = Vocabulary.inscription(i.module(), i.presentation(), i.student());
            OWLNamedIndividual ev = DF.getOWLNamedIndividual(
                    IRI.create(Vocabulary.INDIVIDUAL + "Evaluation_" + r[0] + "_" + r[1]));
            out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aPasse"), ind, ev));
            out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls(r[3] < WindowFeatures.FAILED ? "EvaluationEchouee"
                    : "Evaluation"), ev));
        }
        Set<OWLAxiom> frozen = Set.copyOf(out);
        plusCache.put(cycle.t(), frozen);
        return frozen;
    }

    Set<OWLAxiom> of(Cycle cycle) throws SQLException {
        Set<OWLAxiom> cached = cache.get(cycle.t());
        if (cached != null) {
            return cached;
        }
        Set<OWLAxiom> out = new LinkedHashSet<>(hierarchy());
        Map<String, List<Submission>> submissions = data.submissions(cycle.presentation());
        for (WindowInscription i : data.of(cycle.presentation(), cycle.window())) {
            int lo = WindowFeatures.firstDay(i.length(), cycle.window());
            int hi = WindowFeatures.cutDay(i.length(), cycle.window());
            boolean unregisteredBefore = i.unregistration() != null && i.unregistration() < lo;
            if (unregisteredBefore) {
                continue;
            }
            OWLNamedIndividual ind = Vocabulary.inscription(i.module(), i.presentation(), i.student());
            out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Etudiant"), ind));
            if (i.activeInWindow()) {
                OWLNamedIndividual act = DF.getOWLNamedIndividual(IRI.create(ind.getIRI() + "_activite"));
                out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aActivite"), ind, act));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Activite"), act));
                if (i.activeDaysInWindow() >= REGULAR_ACTIVE_DAYS) {
                    out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("ActiviteReguliere"), act));
                }
            }
            for (Submission s : submissions.getOrDefault(i.module() + "_" + i.student(), List.of())) {
                if (s.dateSubmitted() < lo || s.dateSubmitted() > hi) {
                    continue;
                }
                OWLNamedIndividual ev = DF.getOWLNamedIndividual(
                        IRI.create(Vocabulary.INDIVIDUAL + "Evaluation_" + s.assessment() + "_" + s.student()));
                out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aPasse"), ind, ev));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls(s.failed() ? "EvaluationEchouee" : "Evaluation"), ev));
            }
            if (i.unregistration() != null) {
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("EnAbandon"), ind));
            } else if (cycle.lastWindow() && ("Pass".equals(i.finalResult()) || "Distinction".equals(i.finalResult()))) {
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Diplome"), ind));
            }
        }
        Set<OWLAxiom> frozen = Set.copyOf(out);
        cache.put(cycle.t(), frozen);
        return frozen;
    }

    private Set<OWLAxiom> hierarchy() throws SQLException {
        if (hierarchy != null) {
            return hierarchy;
        }
        Set<OWLAxiom> out = new LinkedHashSet<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT code_module, programme, domaine FROM Module ORDER BY code_module");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OWLNamedIndividual m = individual("Module_" + rs.getString(1));
                OWLNamedIndividual p = individual("Programme_" + rs.getString(2));
                OWLNamedIndividual d = individual("Domaine_" + rs.getString(3));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Module"), m));
                out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("releveDe"), m, p));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Programme"), p));
                out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("rattacheA"), p, d));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Domaine"), d));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls(rs.getString(3).equals("STEM") ? "STEM" : "SciencesSociales"), d));
            }
        }
        hierarchy = Set.copyOf(out);
        return hierarchy;
    }

    private static OWLNamedIndividual individual(String local) {
        return DF.getOWLNamedIndividual(IRI.create(Vocabulary.INDIVIDUAL + local));
    }
}
