package mg.univfianar.these.cwmk.owlio;

import java.util.Set;

/**
 * Délimitation du fragment F_K (chapitre 4, section 4.5.4) au niveau des types d'axiomes OWL 2.
 *
 * {@link #OUTSIDE_F_K} : types d'axiomes que la section 4.5.4 déclare hors de F_K. Les autres
 * types sans métaclasse dans le tableau 4.4 ne sont classés ni dans ni hors F_K par le chapitre
 * (écart D-17).
 */
public final class FragmentK {

    public static final Set<String> OUTSIDE_F_K = Set.of(
            "ReflexiveObjectProperty", "AsymmetricObjectProperty",
            // nom du type dans l'OWL API 5 (sic), et graphie correcte par précaution
            "IrrefexiveObjectProperty", "IrreflexiveObjectProperty",
            "DisjointObjectProperties", "DisjointDataProperties",
            "NegativeObjectPropertyAssertion", "NegativeDataPropertyAssertion", "Rule");

    private FragmentK() {
    }
}
