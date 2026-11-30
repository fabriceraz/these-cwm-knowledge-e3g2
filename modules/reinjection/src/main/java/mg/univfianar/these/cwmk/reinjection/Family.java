package mg.univfianar.these.cwmk.reinjection;

/** Famille d'une connaissance candidate (section 5.1.2) ; littéraux de Learning::KnowledgeFamily. */
public enum Family {
    LOGICAL("logical"), STRUCTURAL("structural"), STATISTICAL("statistical"), CORRESPONDENCE("correspondence");

    private final String literal;

    Family(String literal) {
        this.literal = literal;
    }

    public String literal() {
        return literal;
    }
}
