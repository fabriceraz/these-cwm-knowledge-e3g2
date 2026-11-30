package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLObjectProperty;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * E1.6 (petit jeu en mémoire) : ABox induite (équation 4.1), détection d'une violation de
 * cardinalité maximale par HermiT avec l'hypothèse du nom unique (proposition 4.1, cas (iii)),
 * et règle K3 telle qu'écrite (« satisfaite par construction ») ou corrigée (D-38).
 */
@Tag("eq-4.1")
@Tag("prop-4.1")
@Tag("prop-4.4")
@Tag("E1.6")
class InducedAboxTest {

    static final String IND = "http://example.org/ind#";

    @Test
    void maxCardinalityViolationAndK3Correction() throws Exception {
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:e16test;DATABASE_TO_UPPER=FALSE")) {
            try (Statement s = c.createStatement()) {
                s.execute("CREATE TABLE \"Cours\" (code VARCHAR(10) NOT NULL PRIMARY KEY)");
                s.execute("CREATE TABLE \"Site\" (id_site INT NOT NULL, code VARCHAR(10), FOREIGN KEY (code) REFERENCES \"Cours\" (code))");
                s.execute("INSERT INTO \"Cours\" VALUES ('A'), ('B')");
                s.execute("INSERT INTO \"Site\" VALUES (1, 'A'), (2, 'B'), (1, 'B')"); // site 1 dans deux cours
            }
            RelationalImporter.Result model = new RelationalImporter(f).importSchema(c, "t", "PUBLIC");
            TransfoContext ctx = new TransfoContext(f, "http://example.org/s#", "test", "t", Map.of(), List.of());
            new Md2k(ctx, Md2k.Config.all()).run(List.of(model.catalog()));
            EObject site = model.tables().get("Site");
            EObject fk = Md2k.foreignKeys(site).get(0);
            Map<String, InducedAbox.Identity> ids = Map.of("Site", new InducedAbox.Identity("site", List.of("id_site")));

            OWLDataFactory df = OWLManager.getOWLDataFactory();
            OWLObjectProperty r = df.getOWLObjectProperty(IRI.create((String) CwmObjects.get(ctx.realized(fk), "uri")));
            OWLAxiom alpha = df.getOWLSubClassOfAxiom(
                    df.getOWLClass(IRI.create((String) CwmObjects.get(ctx.realized(site), "uri"))), df.getOWLObjectMaxCardinality(1, r));
            InducedAbox abox = new InducedAbox(ctx, IND, ids, df);
            List<OWLAxiom> assertions = new ArrayList<>(abox.build(c, "PUBLIC", alpha.signature().collect(Collectors.toSet())));
            assertEquals(6, assertions.size(), "3 ClassAssertion (dont 2 pour site_1) + 3 ObjectPropertyAssertion");

            OWLOntologyManager m = OWLManager.createOWLOntologyManager();
            OWLOntology o = m.createOntology(assertions.stream());
            m.addAxiom(o, alpha);
            assertTrue(new ReasonerFactory().createReasoner(o).isConsistent(), "sans UNA, A et B peuvent être égaux");
            m.addAxiom(o, df.getOWLDifferentIndividualsAxiom(df.getOWLNamedIndividual(IRI.create(IND + "Cours_A")),
                    df.getOWLNamedIndividual(IRI.create(IND + "Cours_B"))));
            assertFalse(new ReasonerFactory().createReasoner(o).isConsistent(), "avec UNA, site_1 viole ≤1");

            FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(f, ctx, "http://example.org/s#");
            b.subClassOf("a", "K3", b.sym(site), b.maxOne(b.sym(fk)));
            List<EObject> existing = new ArrayList<>(List.of(model.catalog()));
            existing.addAll(ctx.roots());
            existing.addAll(b.roots());
            K2md written = new K2md(new TransfoContext(f, "http://example.org/s#", "k", "t", Map.of(), existing), true);
            written.run(List.of(b.probes().get(0).axiom()));
            assertTrue(written.outcomes().get(0).result().startsWith("satisfaite par construction"));
            K2md corrected = new K2md(new TransfoContext(f, "http://example.org/s#", "k", "t", Map.of(), existing), true,
                    Map.of("Site", List.of("id_site")));
            corrected.run(List.of(b.probes().get(0).axiom()));
            assertTrue(corrected.outcomes().get(0).result().startsWith("contrôle ETL etl_k3_"), corrected.outcomes().get(0).result());
            // Identité contenant une clé de la table : satisfaite par construction (précondition de K3 corrigée).
            try (Statement s = c.createStatement()) {
                s.execute("CREATE TABLE \"Site2\" (id_site INT NOT NULL PRIMARY KEY, code VARCHAR(10), "
                        + "FOREIGN KEY (code) REFERENCES \"Cours\" (code))");
            }
            RelationalImporter.Result m2 = new RelationalImporter(f).importSchema(c, "t2", "PUBLIC");
            TransfoContext ctx2 = new TransfoContext(f, "http://example.org/s2#", "test", "t", Map.of(), List.of());
            new Md2k(ctx2, Md2k.Config.all()).run(List.of(m2.catalog()));
            EObject site2 = m2.tables().get("Site2");
            FmdRoundTrip.Builder b2 = new FmdRoundTrip.Builder(f, ctx2, "http://example.org/s2#");
            b2.subClassOf("a", "K3", b2.sym(site2), b2.maxOne(b2.sym(Md2k.foreignKeys(site2).get(0))));
            List<EObject> existing2 = new ArrayList<>(List.of(m2.catalog()));
            existing2.addAll(ctx2.roots());
            existing2.addAll(b2.roots());
            K2md keyed = new K2md(new TransfoContext(f, "http://example.org/s2#", "k", "t", Map.of(), existing2), true,
                    Map.of("Site", List.of("id_site")));
            keyed.run(List.of(b2.probes().get(0).axiom()));
            assertTrue(keyed.outcomes().get(0).result().startsWith("satisfaite par construction (l'identité"),
                    keyed.outcomes().get(0).result());
        }
    }
}
