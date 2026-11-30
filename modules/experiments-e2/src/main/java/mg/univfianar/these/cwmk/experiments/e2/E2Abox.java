package mg.univfianar.these.cwmk.experiments.e2;

import mg.univfianar.these.cwmk.strategies.OuladFeatures;
import mg.univfianar.these.cwmk.strategies.OuladFeatures.Inscription;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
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
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ABox induite A_D d'une présentation d'OULAD (spec/oulad-mapping.md, identité des individus D-37), en deux
 * lectures :
 * <ul>
 *   <li>{@link Cut#FULL} — données complètes de la présentation (cycle t, test (V2)) : Etudiant(i) ; Diplome(i) si
 *       {@code final_result} ∈ {Pass, Distinction}, EnAbandon(i) si Withdrawn ; aActivite(i, a_i) et Activite(a_i) si
 *       l'inscription a au moins un clic ; aPasse(i, e) pour chaque évaluation rendue, EvaluationEchouee(e) si le score
 *       est inférieur à 40, Evaluation(e) sinon ;</li>
 *   <li>{@link Cut#MID} — à mi-présentation (cycle évalué e, indicateur I4b) : mêmes faits, activité et évaluations
 *       tronquées au jour {@code module_presentation_length / 2}, et sans Diplome ni EnAbandon (le résultat final
 *       n'est pas connu à ce moment : ce serait une fuite de la vérité terrain).</li>
 * </ul>
 * Plus la dimension Module : Module(m), releveDe(m, p), Programme(p), rattacheA(p, d), Domaine(d), STEM(d) ou
 * SciencesSociales(d). Un seul individu d'activité par inscription : l'ontologie n'utilise aActivite que sous ∃
 * (EtudiantActif), une activité par ligne de studentVle n'ajouterait aucune conséquence. Le score (propriété
 * {@code note}) n'est pas asserté : la correspondance n'en prévoit pas (échelle 0–100 d'OULAD contre 0–20 de α3).
 */
final class E2Abox {

    enum Cut { FULL, MID }

    private static final OWLDataFactory DF = OWLManager.getOWLDataFactory();
    private static final Map<String, Set<OWLAxiom>> CACHE = new HashMap<>();

    private E2Abox() {
    }

    static Set<OWLAxiom> of(Connection c, OuladFeatures features, String presentation, Cut cut) throws SQLException {
        String key = presentation + "/" + cut;
        Set<OWLAxiom> cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        Set<OWLAxiom> out = new LinkedHashSet<>(hierarchy(c));
        List<Inscription> rows = features.of(presentation);
        Set<String> known = new HashSet<>();
        Map<String, Integer> totalClicks = cut == Cut.FULL ? totalClicks(c, presentation) : Map.of();
        for (Inscription i : rows) {
            OWLNamedIndividual ind = Vocabulary.inscription(i.module(), i.presentation(), i.student());
            known.add(ind.getIRI().toString());
            out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Etudiant"), ind));
            if (cut == Cut.FULL) {
                if (i.finalResult().equals("Pass") || i.finalResult().equals("Distinction")) {
                    out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Diplome"), ind));
                } else if (i.finalResult().equals("Withdrawn")) {
                    out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("EnAbandon"), ind));
                }
            }
            boolean active = cut == Cut.MID ? i.activeMid() : totalClicks.getOrDefault(i.key(), 0) > 0;
            if (active) {
                OWLNamedIndividual act = DF.getOWLNamedIndividual(IRI.create(ind.getIRI() + "_activite"));
                out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aActivite"), ind, act));
                out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls("Activite"), act));
            }
        }
        String window = cut == Cut.MID ? " AND sa.date_submitted <= co.module_presentation_length / 2" : "";
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT a.code_module, sa.id_student, sa.id_assessment, sa.score
                FROM studentAssessment sa
                JOIN assessments a ON a.id_assessment = sa.id_assessment
                JOIN courses co ON co.code_module = a.code_module AND co.code_presentation = a.code_presentation
                WHERE a.code_presentation = ?""" + window)) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OWLNamedIndividual ind = Vocabulary.inscription(rs.getString(1), presentation, rs.getInt(2));
                    if (!known.contains(ind.getIRI().toString())) {
                        continue;
                    }
                    OWLNamedIndividual ev = DF.getOWLNamedIndividual(
                            IRI.create(Vocabulary.INDIVIDUAL + "Evaluation_" + rs.getInt(3) + "_" + rs.getInt(2)));
                    int score = rs.getInt(4);
                    boolean failed = !rs.wasNull() && score < 40;
                    out.add(DF.getOWLObjectPropertyAssertionAxiom(Vocabulary.objectProperty("aPasse"), ind, ev));
                    out.add(DF.getOWLClassAssertionAxiom(Vocabulary.cls(failed ? "EvaluationEchouee" : "Evaluation"), ev));
                }
            }
        }
        Set<OWLAxiom> frozen = Set.copyOf(out);
        CACHE.put(key, frozen);
        return frozen;
    }

    /** Individus des inscriptions d'une présentation, par IRI. */
    static Map<String, Inscription> inscriptions(OuladFeatures features, String presentation) throws SQLException {
        Map<String, Inscription> out = new java.util.LinkedHashMap<>();
        for (Inscription i : features.of(presentation)) {
            out.put(Vocabulary.inscription(i.module(), i.presentation(), i.student()).getIRI().toString(), i);
        }
        return out;
    }

    private static Set<OWLAxiom> hierarchy(Connection c) throws SQLException {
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
        return out;
    }

    private static Map<String, Integer> totalClicks(Connection c, String presentation) throws SQLException {
        Map<String, Integer> out = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("""
                SELECT code_module, id_student, SUM(sum_click) FROM studentVle WHERE code_presentation = ?
                GROUP BY code_module, id_student""")) {
            ps.setString(1, presentation);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.put(rs.getString(1) + "_" + presentation + "_" + rs.getInt(2), rs.getInt(3));
                }
            }
        }
        return out;
    }

    private static OWLNamedIndividual individual(String local) {
        return DF.getOWLNamedIndividual(IRI.create(Vocabulary.INDIVIDUAL + local));
    }
}
