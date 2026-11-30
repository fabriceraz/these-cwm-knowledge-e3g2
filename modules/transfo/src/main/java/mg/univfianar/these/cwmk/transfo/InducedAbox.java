package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLDatatype;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLNamedIndividual;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ABox induite A_D (chapitre 4, équation (4.1)) : pour chaque correspondance « réalise »
 * (e, k), un fait k(a) par ligne a de la table e, ou k(a, b) par couple de la colonne ou de la
 * clé étrangère e.
 *
 * Deux choix, consignés (D-37) :
 * <ul>
 *   <li>l'identité des individus est donnée par une fonction explicite : pour chaque table, un
 *       nom d'entité et les colonnes qui l'identifient (la clé primaire par défaut). Deux tables
 *       qui désignent la même entité (ex. Diplome et EnAbandon, deux sous-ensembles d'inscriptions)
 *       partagent le même nom d'entité, donc les mêmes individus ;</li>
 *   <li>A_D est restreinte à la signature de l'axiome α étudié : la base {α} ∪ A_D ne contenant
 *       pas d'autre axiome de TBox, les assertions sur d'autres symboles ne changent pas sa cohérence.</li>
 * </ul>
 */
public final class InducedAbox {

    /** Identité des individus d'une table : nom d'entité (préfixe d'IRI) et colonnes identifiantes. */
    public record Identity(String entity, List<String> columns) {
    }

    private final TransfoContext ctx;
    private final String individualNs;
    private final Map<String, Identity> identities;
    private final OWLDataFactory df;

    public InducedAbox(TransfoContext ctx, String individualNs, Map<String, Identity> identities, OWLDataFactory df) {
        this.ctx = Objects.requireNonNull(ctx, "ctx must not be null");
        this.individualNs = individualNs;
        this.identities = Map.copyOf(identities);
        this.df = df;
    }

    /** Assertions de A_D dont le symbole appartient à {@code signature} ; {@code schema} : schéma SQL des tables. */
    public List<OWLAxiom> build(Connection c, String schema, Set<OWLEntity> signature) throws SQLException {
        Set<String> wanted = signature.stream().map(e -> e.getIRI().toString()).collect(Collectors.toSet());
        List<OWLAxiom> out = new ArrayList<>();
        for (EObject corr : ctx.correspondences()) {
            if (!corr.eClass().getName().equals("RealizationCorrespondence")) {
                continue;
            }
            EObject source = (EObject) CwmObjects.get(corr, "source");
            EObject symbol = (EObject) CwmObjects.get(corr, "target");
            String iri = (String) CwmObjects.get(symbol, "uri");
            if (!wanted.contains(iri)) {
                continue;
            }
            switch (source.eClass().getName()) {
                case "Table" -> classAssertions(c, schema, source, iri, out);
                case "Column" -> dataAssertions(c, schema, source, iri, out);
                case "ForeignKey" -> objectAssertions(c, schema, source, iri, out);
                default -> { // dimensions et niveaux : membres non stockés dans ce schéma
                }
            }
        }
        return out;
    }

    private void classAssertions(Connection c, String schema, EObject table, String iri, List<OWLAxiom> out) throws SQLException {
        Identity id = identity(table);
        String sql = "SELECT " + cols(id.columns()) + " FROM " + qualified(schema, table);
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                out.add(df.getOWLClassAssertionAxiom(df.getOWLClass(IRI.create(iri)), individual(id, rs, 1)));
            }
        }
    }

    private void dataAssertions(Connection c, String schema, EObject column, String iri, List<OWLAxiom> out) throws SQLException {
        EObject table = column.eContainer();
        Identity id = identity(table);
        String col = Md2k.name(column);
        OWLDatatype dt = datatype(column);
        String sql = "SELECT " + cols(id.columns()) + ", \"" + col + "\" FROM " + qualified(schema, table)
                + " WHERE \"" + col + "\" IS NOT NULL";
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            int n = id.columns().size();
            while (rs.next()) {
                out.add(df.getOWLDataPropertyAssertionAxiom(df.getOWLDataProperty(IRI.create(iri)), individual(id, rs, 1),
                        df.getOWLLiteral(rs.getString(n + 1), dt)));
            }
        }
    }

    private void objectAssertions(Connection c, String schema, EObject fk, String iri, List<OWLAxiom> out) throws SQLException {
        EObject table = fk.eContainer();
        EObject target = ((EObject) CwmObjects.get(fk, "uniqueKey")).eContainer();
        Identity id = identity(table);
        Identity tid = identity(target);
        List<String> fkCols = Md2k.list(fk, "feature").stream().map(Md2k::name).toList();
        String sql = "SELECT " + cols(id.columns()) + ", " + cols(fkCols) + " FROM " + qualified(schema, table)
                + " WHERE " + fkCols.stream().map(x -> "\"" + x + "\" IS NOT NULL").collect(Collectors.joining(" AND "));
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            int n = id.columns().size();
            while (rs.next()) {
                out.add(df.getOWLObjectPropertyAssertionAxiom(df.getOWLObjectProperty(IRI.create(iri)),
                        individual(id, rs, 1), individual(tid, rs, n + 1)));
            }
        }
    }

    /** Individu désigné par les colonnes identifiantes lues à partir de la position {@code from}. */
    public OWLNamedIndividual individual(Identity id, ResultSet rs, int from) throws SQLException {
        StringBuilder sb = new StringBuilder(individualNs).append(id.entity());
        for (int i = 0; i < id.columns().size(); i++) {
            sb.append('_').append(rs.getString(from + i).strip().replaceAll("[^\\w-]", "_"));
        }
        return df.getOWLNamedIndividual(IRI.create(sb.toString()));
    }

    public Identity identity(EObject table) {
        Identity id = identities.get(Md2k.name(table));
        if (id != null) {
            return id;
        }
        EObject pk = Md2k.keys(table).stream().filter(k -> k.eClass().getName().equals("PrimaryKey")).findFirst()
                .orElseThrow(() -> new IllegalStateException("No identity for table " + Md2k.name(table)));
        return new Identity(Md2k.name(table), Md2k.list(pk, "feature").stream().map(Md2k::name).toList());
    }

    private OWLDatatype datatype(EObject column) {
        String sql = Md2k.name((EObject) CwmObjects.get(column, "type")).toUpperCase();
        String xsd = sql.contains("INT") ? "integer" : sql.contains("DECIMAL") || sql.contains("NUMERIC") ? "decimal" : "string";
        return df.getOWLDatatype(IRI.create(Md2k.XSD + xsd));
    }

    private static String cols(List<String> columns) {
        return columns.stream().map(x -> "\"" + x + "\"").collect(Collectors.joining(", "));
    }

    private static String qualified(String schema, EObject table) {
        return "\"" + schema + "\".\"" + Md2k.name(table) + "\"";
    }
}
