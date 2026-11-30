package mg.univfianar.these.cwmk.reinjection;

import org.eclipse.emf.ecore.EObject;

import java.util.List;

/**
 * Contenu d'un candidat statistique (définition 5.2 : sans contenu logique), représenté dans le référentiel par un
 * Learning::StatisticalDescriptor.
 *
 * @param quantity  grandeur estimée (clé de réobservation : même grandeur, écart relatif inférieur à la tolérance)
 * @param kind      littéral de Learning::StatisticKind
 * @param describes éléments du CWM décrits (lus dans le référentiel par la stratégie, jamais modifiés par elle)
 */
public record Statistic(String quantity, String kind, double estimate, int sampleSize, List<EObject> describes) {

    public Statistic {
        describes = List.copyOf(describes);
    }

    /** Même grandeur et écart relatif au plus {@code tolerance}. */
    public boolean matches(Statistic other, double tolerance) {
        if (!quantity.equals(other.quantity)) {
            return false;
        }
        double scale = Math.max(Math.abs(estimate), Math.abs(other.estimate));
        return scale == 0 || Math.abs(estimate - other.estimate) <= tolerance * scale;
    }
}
