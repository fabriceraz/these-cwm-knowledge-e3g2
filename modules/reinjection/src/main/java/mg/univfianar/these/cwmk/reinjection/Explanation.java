package mg.univfianar.these.cwmk.reinjection;

import java.util.List;

/**
 * Explication d'un modèle appris à un cycle (E4.8, ajout B8) : importance globale de ses variables et, pour chaque
 * prédiction positive, les k variables de plus forte attribution. Calculée après l'apprentissage, elle n'entre dans
 * aucune décision.
 *
 * @param features   noms des variables, dans l'ordre du modèle
 * @param importance importance globale de chaque variable
 * @param baseValue  valeur de base : moyenne, pondérée par les effectifs des feuilles, de la sortie des arbres
 */
public record Explanation(int cycle, List<String> features, double[] importance, double baseValue,
                          List<Attribution> attributions) {

    /**
     * @param individual        IRI de l'individu prédit
     * @param score             score de la forêt pour la classe positive
     * @param topFeatures       rangs (dans {@code features}) des k variables de plus forte attribution absolue
     * @param topValues         valeurs de ces variables pour l'individu
     * @param topContributions  attributions de ces variables
     * @param otherContribution somme des attributions des autres variables
     */
    public record Attribution(String individual, double score, int[] topFeatures, double[] topValues,
                              double[] topContributions, double otherContribution) {
    }
}
