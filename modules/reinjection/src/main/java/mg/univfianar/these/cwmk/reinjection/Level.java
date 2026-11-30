package mg.univfianar.these.cwmk.reinjection;

/** Niveau d'entrée ℓ d'une connaissance (définition 5.2, tableau 5.5) ; littéraux de Learning::ReinjectionLevel. */
public enum Level {
    TBOX("tbox"), ABOX("abox"), METADATA("metadata"), STRUCTURE("structure"), QUERY("query"),
    ADMINISTRATION("administration");

    private final String literal;

    Level(String literal) {
        this.literal = literal;
    }

    public String literal() {
        return literal;
    }
}
