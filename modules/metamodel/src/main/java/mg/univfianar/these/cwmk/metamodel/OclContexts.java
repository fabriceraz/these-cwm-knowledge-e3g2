package mg.univfianar.these.cwmk.metamodel;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Relève les invariants d'un texte Complete OCL ({@code context X inv nom:}) avec leur
 * métaclasse de contexte, pour la condition (S4) de la proposition 4.2. Les commentaires
 * {@code --} sont ignorés. Seule la déclaration est lue : l'analyse des expressions relève
 * de l'expérience E1.3.
 */
public final class OclContexts {

    public record Invariant(String context, String name) {
    }

    private static final Pattern INVARIANT =
            Pattern.compile("\\bcontext\\s+([A-Za-z_][\\w]*(?:::[A-Za-z_][\\w]*)*)\\s+inv\\s+([A-Za-z_]\\w*)");

    private OclContexts() {
    }

    public static List<Invariant> parse(String oclText) {
        StringBuilder withoutComments = new StringBuilder();
        for (String line : oclText.split("\\R")) {
            int comment = line.indexOf("--");
            withoutComments.append(comment >= 0 ? line.substring(0, comment) : line).append('\n');
        }
        List<Invariant> invariants = new ArrayList<>();
        Matcher m = INVARIANT.matcher(withoutComments);
        while (m.find()) {
            invariants.add(new Invariant(m.group(1), m.group(2)));
        }
        return invariants;
    }
}
