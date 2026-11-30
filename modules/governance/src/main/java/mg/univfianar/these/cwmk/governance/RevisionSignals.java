package mg.univfianar.these.cwmk.governance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiPredicate;

/**
 * Signaux d'inadéquation et de révision (définition 6.4) : pour chaque axiome α de O^e et la fenêtre W, J_W(α) = les
 * stratégies dont un candidat a été rejeté pendant W avec une justification contenant α. Un couple indépendant dans
 * J_W(α) fait un signal de révision ; sinon, un signal d'inadéquation. Calcul sur les justifications enregistrées, sans
 * appel au raisonneur (proposition 6.8 (iv)).
 */
public final class RevisionSignals {

    /** Rejet d'un candidat pour (V1e) ou (V2) : axiomes de O^e de sa justification. */
    public record Rejection(String strategy, int cycle, Set<String> expertAxioms) {
    }

    /** Signal sur un axiome : {@code revision} vrai pour un signal de révision, faux pour un signal d'inadéquation. */
    public record Signal(String axiom, boolean revision, List<String> strategies) {
    }

    private RevisionSignals() {
    }

    /**
     * @param rejections   rejets de la fenêtre W
     * @param algorithm    algorithme de chaque stratégie (deux variantes d'un même algorithme ne sont pas indépendantes)
     * @param usesProducts usesProducts(s, s') vrai si la connaissance de fond de s contient un objet produit par s'
     */
    public static List<Signal> compute(List<Rejection> rejections, Map<String, String> algorithm,
                                       BiPredicate<String, String> usesProducts) {
        Map<String, Set<String>> j = new TreeMap<>();
        for (Rejection r : rejections) {
            for (String a : r.expertAxioms()) {
                j.computeIfAbsent(a, x -> new TreeSet<>()).add(r.strategy());
            }
        }
        List<Signal> out = new ArrayList<>();
        for (Map.Entry<String, Set<String>> e : j.entrySet()) {
            List<String> strategies = new ArrayList<>(e.getValue());
            boolean revision = false;
            for (int i = 0; i < strategies.size() && !revision; i++) {
                for (int k = i + 1; k < strategies.size() && !revision; k++) {
                    revision = independent(strategies.get(i), strategies.get(k), algorithm, usesProducts);
                }
            }
            out.add(new Signal(e.getKey(), revision, strategies));
        }
        return out;
    }

    /** Indépendance (définition 6.4, section 5.5.3) : algorithmes différents, aucune ne dépend des produits de l'autre. */
    public static boolean independent(String s, String t, Map<String, String> algorithm,
                                      BiPredicate<String, String> usesProducts) {
        return !algorithm.getOrDefault(s, s).equals(algorithm.getOrDefault(t, t)) && !usesProducts.test(s, t)
                && !usesProducts.test(t, s);
    }
}
