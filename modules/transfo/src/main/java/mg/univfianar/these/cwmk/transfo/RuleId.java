package mg.univfianar.these.cwmk.transfo;

/**
 * Identifiants des règles de transformation du chapitre 4 (tableaux 4.6 et 4.7),
 * repris tels quels dans les noms de classes, les journaux et les traces (règle 3).
 * Les transformations sont implémentées en Java, une classe par règle (écart D-2).
 */
public enum RuleId {
    // T_MD->K, paquetage Relational (tableau 4.6)
    R1(Direction.MD2K, "table T -> concept C_T"),
    R2(Direction.MD2K, "colonne c (hors FK) -> propriété de données u_c, domaine, co-domaine, fonctionnalité"),
    R3(Direction.MD2K, "colonne NOT NULL -> C_T ⊑ ∃u_c.dt(c)"),
    R4(Direction.MD2K, "clé primaire / unique -> HasKey(C_T, u_c)"),
    R5(Direction.MD2K, "clé étrangère -> propriété d'objet r_f, domaine, co-domaine, ≤1, existentielle si non nulle"),
    R6(Direction.MD2K, "CHECK de forme reconnue -> restriction de type de données"),
    // T_MD->K, paquetage Olap
    O1(Direction.MD2K, "dimension de niveau de base L0 -> concept C_L0"),
    O2(Direction.MD2K, "niveau L_i -> concept C_Li, niveaux deux à deux disjoints"),
    O3(Direction.MD2K, "association de niveaux -> r_i, C_Li ⊑ ∃r_i.C_Li+1, C_Li ⊑ ≤1 r_i"),
    O4(Direction.MD2K, "hiérarchie (option) -> chaîne de propriétés r*"),
    O5(Direction.MD2K, "sélection de membres -> C_S ⊑ C_L0"),
    // T_MD->K, paquetage BusinessNomenclature
    N1(Direction.MD2K, "concept métier -> concept"),
    N2(Direction.MD2K, "terme -> annotation rdfs:label"),
    N3(Direction.MD2K, "relation « plus général que » -> C ⊑ D ou annotation"),
    // T_K->MD (tableau 4.7)
    K1(Direction.K2MD, "⊤ ⊑ ∀u.dt[facettes] -> CheckConstraint"),
    K2(Direction.K2MD, "A ⊓ B ⊑ ⊥ -> contrainte de contrôle ETL"),
    K3(Direction.K2MD, "A ⊑ ≤1 r -> unicité de la source"),
    K4(Direction.K2MD, "HasKey(A, u) -> clé unique"),
    K5(Direction.K2MD, "A ⊑ ∃r.B, A ⊑ ∃u.dt -> NOT NULL (sur décision explicite)"),
    K6(Direction.K2MD, "A ⊑ B, B réalisé par une dimension -> MemberSelection");

    public enum Direction { MD2K, K2MD }

    private final Direction direction;
    private final String summary;

    RuleId(Direction direction, String summary) {
        this.direction = direction;
        this.summary = summary;
    }

    public Direction direction() {
        return direction;
    }

    public String summary() {
        return summary;
    }
}
