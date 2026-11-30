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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ABox induite de la génération 2 (lot O) : celle d'{@link E3Abox}, plus les assertions de spec/ontologie-g2.ofn. Les états
 * sont exclusifs par construction : la désinscription prime, comme en E3. Le monde clos passe par μ : EtudiantInactif,
 * EnCours et les issues sont matérialisés au chargement, à partir d'un fait de la fenêtre. Les concepts de familles d'activité
 * restent dans l'ontologie gelée, sans instance : décision de l'auteur du 06/11/2026, pour le coût de (V2) (D5-9).
 */
final class G2Abox {

    /** ChargeElevee : plus de 60 crédits, soit plus d'un mi-temps annuel de l'Open University. */
    static final int HIGH_LOAD_CREDITS = 60;
    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();

    private final Connection c;
    private final WindowFeatures data;
    private final E3Abox base;
    private final Map<String, Map<Integer, String>> assessmentTypes = new HashMap<>();
    private final Map<String, Set<Long>> banked = new HashMap<>();

    G2Abox(Connection c, WindowFeatures data, E3Abox base) {
        this.c = c;
        this.data = data;
        this.base = base;
    }

    Set<OWLAxiom> of(Cycle cycle) throws SQLException {
        Set<OWLAxiom> out = new LinkedHashSet<>(base.of(cycle));
        String p = cycle.presentation();
        Map<String, List<Submission>> submissions = data.submissions(p);
        Map<Integer, String> types = assessmentTypes(p);
        Set<Long> reported = banked(p);
        for (WindowInscription i : data.of(p, cycle.window())) {
            int lo = WindowFeatures.firstDay(i.length(), cycle.window());
            int hi = WindowFeatures.cutDay(i.length(), cycle.window());
            if (i.unregistration() != null && i.unregistration() < lo) {
                continue;
            }
            OWLNamedIndividual ind = Vocabulary.inscription(i.module(), p, i.student());
            state(out, ind, i, cycle);
            out.add(type("Module", module(i.module())));
            out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("suit"), ind, module(i.module())));
            if (i.previousAttempts() > 0) {
                out.add(type("Reprise", ind));
            }
            if (i.credits() > HIGH_LOAD_CREDITS) {
                out.add(type("ChargeElevee", ind));
            }
            if (!i.activeInWindow()) {
                out.add(type("EtudiantInactif", ind));
            }
            for (Submission s : submissions.getOrDefault(i.module() + "_" + i.student(), List.of())) {
                if (s.dateSubmitted() < lo || s.dateSubmitted() > hi) {
                    continue;
                }
                OWLNamedIndividual ev = DF.getOWLNamedIndividual(
                        IRI.create(Vocabulary.INDIVIDUAL + "Evaluation_" + s.assessment() + "_" + s.student()));
                switch (types.get(s.assessment())) {
                    case "TMA" -> out.add(type("DevoirTuteur", ev));
                    case "CMA" -> out.add(type("DevoirAuto", ev));
                    default -> out.add(type("Examen", ev));
                }
                if (s.score() != null && !s.failed()) {
                    out.add(type("EvaluationReussie", ev));
                }
                if (reported.contains(s.assessment() * 10_000_000L + s.student())) {
                    out.add(type("EvaluationReportee", ev));
                }
            }
        }
        return Set.copyOf(out);
    }

    /** EnCours, ou une issue ; {@link E3Abox} a déjà écrit EnAbandon pour une désinscription et Diplome à la dernière fenêtre. */
    private static void state(Set<OWLAxiom> out, OWLNamedIndividual ind, WindowInscription i, Cycle cycle) {
        if (i.unregistration() != null) {
            return;
        }
        if (!cycle.lastWindow()) {
            out.add(type("EnCours", ind));
            return;
        }
        switch (i.finalResult()) {
            case "Fail" -> out.add(type("Echec", ind));
            case "Distinction" -> out.add(type("Distinction", ind));
            case "Withdrawn" -> out.add(type("EnAbandon", ind));
            default -> {
            }
        }
    }

    private static OWLAxiom type(String concept, OWLNamedIndividual a) {
        return DF.getOWLClassAssertionAxiom(Vocabulary.cls(concept), a);
    }

    private static OWLNamedIndividual module(String code) {
        return DF.getOWLNamedIndividual(IRI.create(Vocabulary.INDIVIDUAL + "Module_" + code));
    }

    private Map<Integer, String> assessmentTypes(String presentation) throws SQLException {
        Map<Integer, String> cached = assessmentTypes.get(presentation);
        if (cached != null) {
            return cached;
        }
        Map<Integer, String> out = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_assessment, assessment_type FROM assessments WHERE code_presentation = ?")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getInt(1), rs.getString(2));
                }
            }
        }
        assessmentTypes.put(presentation, out);
        return out;
    }

    private Set<Long> banked(String presentation) throws SQLException {
        Set<Long> cached = banked.get(presentation);
        if (cached != null) {
            return cached;
        }
        Set<Long> out = new java.util.HashSet<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT s.id_assessment, s.id_student FROM studentAssessment s JOIN assessments a"
                + " ON a.id_assessment = s.id_assessment WHERE a.code_presentation = ? AND s.is_banked = 1")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getInt(1) * 10_000_000L + rs.getInt(2));
                }
            }
        }
        banked.put(presentation, out);
        return out;
    }
}
