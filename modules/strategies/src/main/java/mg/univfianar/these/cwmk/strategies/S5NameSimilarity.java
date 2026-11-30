package mg.univfianar.these.cwmk.strategies;

import mg.univfianar.these.cwmk.reinjection.Candidate;
import mg.univfianar.these.cwmk.reinjection.Family;
import mg.univfianar.these.cwmk.reinjection.Level;
import mg.univfianar.these.cwmk.reinjection.Proposal;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLEntity;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * s5 — LearningEnhancedOntology (conceptualMapping = vrai) ; similarité des intitulés des tables, colonnes et éléments
 * OLAP avec les symboles de O^e (tableau 5.7), par cosinus de vecteurs TF-IDF de n-grammes de caractères (repli de
 * Word2Vec, D2-4). C : signature de O^e. I = (correspondance, metadata, similarité).
 *
 * <p>Pour chaque élément du CWM qui ne réalise encore aucun symbole de O^e, le symbole le plus proche est proposé s'il
 * dépasse le seuil : correspondance « réalise » d'une table vers un concept, d'une colonne vers une propriété de
 * données, d'un élément OLAP vers un concept ; « décrit » sinon.
 */
public final class S5NameSimilarity implements Strategy {

    @Override
    public String id() {
        return "s5";
    }

    @Override
    public List<Candidate> run(Context ctx) throws Exception {
        int n = ctx.params().path("ngramme").asInt(3);
        double threshold = ctx.params().path("similariteMin").asDouble(0.35);
        Map<String, OWLEntity> symbols = new TreeMap<>();
        for (OWLAxiom ax : ctx.expert()) {
            ax.signature().filter(e -> e.getIRI().toString().startsWith(Vocabulary.EDU) && (e.isOWLClass()
                    || e.isOWLObjectProperty() || e.isOWLDataProperty())).forEach(e -> symbols.put(e.getIRI().toString(), e));
        }
        Map<EObject, String> realized = Vocabulary.realizations(ctx.repository());
        List<EObject> elements = new ArrayList<>();
        for (String metaclass : List.of("Table", "Column", "Dimension", "Level")) {
            for (EObject e : Vocabulary.all(ctx.repository(), metaclass)) {
                String target = realized.get(e);
                if (target == null || !target.startsWith(Vocabulary.EDU)) {
                    elements.add(e);
                }
            }
        }
        List<Map<String, Integer>> docs = new ArrayList<>();
        List<String> symbolIris = new ArrayList<>(symbols.keySet());
        symbolIris.forEach(iri -> docs.add(grams(local(iri), n)));
        elements.forEach(e -> docs.add(grams(Vocabulary.name(e), n)));
        Map<String, Double> idf = idf(docs);
        List<Map<String, Double>> symbolVectors = new ArrayList<>();
        for (int i = 0; i < symbolIris.size(); i++) {
            symbolVectors.add(tfidf(docs.get(i), idf));
        }
        List<Candidate> out = new ArrayList<>();
        for (int k = 0; k < elements.size(); k++) {
            EObject e = elements.get(k);
            Map<String, Double> v = tfidf(docs.get(symbolIris.size() + k), idf);
            double best = 0;
            String bestIri = null;
            for (int i = 0; i < symbolIris.size(); i++) {
                double s = cosine(v, symbolVectors.get(i));
                if (s > best) {
                    best = s;
                    bestIri = symbolIris.get(i);
                }
            }
            if (bestIri == null || best < threshold) {
                continue;
            }
            OWLEntity target = symbols.get(bestIri);
            String metaclass = e.eClass().getName();
            boolean realization = (target.isOWLClass() && !metaclass.equals("Column"))
                    || (target.isOWLDataProperty() && metaclass.equals("Column"));
            out.add(new Candidate("s5-" + ctx.cycle() + "-" + (out.size() + 1), id(), Family.CORRESPONDENCE, Level.METADATA,
                    Set.of(), null, Math.round(best * 10000) / 10000.0, Set.of(), Set.of(),
                    new Proposal(e, bestIri, realization ? "Realization" : "Description")));
        }
        return out;
    }

    private static String local(String iri) {
        return iri.substring(iri.lastIndexOf('#') + 1);
    }

    /** n-grammes de caractères des mots d'un intitulé (camelCase et « _ » séparent les mots ; accents ôtés). */
    static Map<String, Integer> grams(String name, int n) {
        String words = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replaceAll("([a-z])([A-Z])", "$1 $2").replaceAll("[^A-Za-z0-9]+", " ").toLowerCase().strip();
        Map<String, Integer> g = new LinkedHashMap<>();
        for (String w : words.split(" ")) {
            String padded = "#" + w + "#";
            for (int i = 0; i + n <= padded.length(); i++) {
                g.merge(padded.substring(i, i + n), 1, Integer::sum);
            }
        }
        return g;
    }

    private static Map<String, Double> idf(List<Map<String, Integer>> docs) {
        Map<String, Integer> df = new HashMap<>();
        docs.forEach(d -> d.keySet().forEach(t -> df.merge(t, 1, Integer::sum)));
        Map<String, Double> idf = new HashMap<>();
        df.forEach((t, c) -> idf.put(t, Math.log((1.0 + docs.size()) / (1.0 + c)) + 1));
        return idf;
    }

    private static Map<String, Double> tfidf(Map<String, Integer> doc, Map<String, Double> idf) {
        Map<String, Double> v = new HashMap<>();
        doc.forEach((t, c) -> v.put(t, c * idf.get(t)));
        return v;
    }

    static double cosine(Map<String, Double> a, Map<String, Double> b) {
        double dot = 0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            Double y = b.get(e.getKey());
            if (y != null) {
                dot += e.getValue() * y;
            }
        }
        double na = Math.sqrt(a.values().stream().mapToDouble(x -> x * x).sum());
        double nb = Math.sqrt(b.values().stream().mapToDouble(x -> x * x).sum());
        return na == 0 || nb == 0 ? 0 : dot / (na * nb);
    }
}
