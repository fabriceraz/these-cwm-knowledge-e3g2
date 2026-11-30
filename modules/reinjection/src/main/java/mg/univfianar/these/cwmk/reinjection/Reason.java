package mg.univfianar.these.cwmk.reinjection;

/** Motif d'une décision de réinjection (section 5.4.4) ; littéraux de Reinjection::DecisionReason. */
public enum Reason {
    ACCEPTED("accepted"), QUARANTINED("quarantined"), DOMAIN_CONFLICT("domainConflict"), DATA_CONFLICT("dataConflict"),
    ACQUIRED_CONFLICT("acquiredConflict"), LOW_QUALITY("lowQuality"), EXPIRED("expired"), DEMOTED("demoted"),
    INVALIDATED("invalidated"), REOPENED("reopened"), SUPERSEDED("superseded");

    private final String literal;

    Reason(String literal) {
        this.literal = literal;
    }

    public String literal() {
        return literal;
    }

    /** Motifs d'un échec de (V1e), (V1) ou (V2) : la définition 5.4 exige une justification (D2-7). */
    public boolean needsJustification() {
        return this == DOMAIN_CONFLICT || this == DATA_CONFLICT || this == ACQUIRED_CONFLICT;
    }
}
