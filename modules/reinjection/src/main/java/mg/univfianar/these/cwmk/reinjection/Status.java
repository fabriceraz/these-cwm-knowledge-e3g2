package mg.univfianar.these.cwmk.reinjection;

/** Statut σ d'un objet de connaissance acquise (définition 5.2) ; littéraux de AcquiredExplicit::KnowledgeStatus. */
public enum Status {
    TENTATIVE("tentative"), CONFIRMED("confirmed"), REJECTED("rejected");

    private final String literal;

    Status(String literal) {
        this.literal = literal;
    }

    public String literal() {
        return literal;
    }
}
