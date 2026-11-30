package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.owlio.OntologyFiles;
import mg.univfianar.these.cwmk.reinjection.ReinjectionService;
import mg.univfianar.these.cwmk.reinjection.Repository;
import mg.univfianar.these.cwmk.strategies.Vocabulary;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EObject;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.OWLAxiom;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Le référentiel d'OULAD d'E2 : modèle CWM (schéma relationnel d'OULAD importé, dimension Module à hiérarchie stricte
 * Module → Programme → Domaine, D-9, D-10), T_MD→K avec la table d'alignement data/alignement-oulad.csv, et ontologie de
 * l'expert O^e = TBox de spec/ontologie-cas-etude.ofn (sans son ABox d'exemple), plus la déclaration du concept réservé
 * aux prédictions PreditARisque (spec/oulad-mapping.md). Les stratégies sont décrites dans le référentiel d'après
 * config/strategies.json.
 */
public final class E2Oulad {

    public static final String SCHEMA_NS = "http://fianarantsoa.mg/these/schema#";
    static final String TS = "2026-10-27T00:00:00Z";
    static final List<String> STRATEGIES = List.of("s1", "s2", "s3", "s4", "s5", "s6");
    /** Bases en mémoire du schéma seul : une par référentiel construit (elles persistent dans la JVM). */
    private static final java.util.concurrent.atomic.AtomicInteger SCHEMAS = new java.util.concurrent.atomic.AtomicInteger();

    private E2Oulad() {
    }

    static JsonNode config(Path root) {
        try {
            ObjectMapper m = new ObjectMapper();
            m.enable(JsonParser.Feature.ALLOW_COMMENTS);
            return m.readTree(Files.readString(root.resolve("config/strategies.json")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** O^e : TBox et RBox du cas d'étude, déclarations comprises, plus Declaration(PreditARisque). */
    public static Set<OWLAxiom> expert(Path root) throws Exception {
        return expert(root, "spec/ontologie-cas-etude.ofn");
    }

    /** O^e d'une autre ontologie du cas d'étude (génération 2, lot O). */
    public static Set<OWLAxiom> expert(Path root, String ontology) throws Exception {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        OWLOntology o = OntologyFiles.load(manager, root.resolve(ontology));
        Set<OWLAxiom> out = new LinkedHashSet<>();
        o.axioms().filter(a -> !a.isOfType(AxiomType.ABoxAxiomTypes) && !a.isOfType(AxiomType.ANNOTATION_ASSERTION))
                .sorted().forEach(out::add);
        OWLDataFactory df = manager.getOWLDataFactory();
        out.add(df.getOWLDeclarationAxiom(Vocabulary.cls("PreditARisque")));
        return out;
    }

    /** Racines du modèle CWM d'OULAD et sorties de T_MD→K. */
    static List<EObject> roots(Path root, CwmObjects f) throws Exception {
        RelationalImporter.Result oulad;
        try (Connection c = OuladDatabase.schemaOnly("e2schema" + SCHEMAS.incrementAndGet())) {
            oulad = new RelationalImporter(f).importSchema(c, "oulad", "PUBLIC");
        }
        OlapModels.Result olap = OlapModels.moduleDimension(f, "ouladOlap", OlapModels.MODULE_HIERARCHY, true);
        List<EObject> md = List.of(oulad.catalog(), olap.schema());
        TransfoContext ctx = new TransfoContext(f, SCHEMA_NS, "schéma OULAD", TS,
                TransfoContext.readAlignment(root.resolve("data/alignement-oulad.csv")), List.of());
        new Md2k(ctx, Md2k.Config.all()).run(md);
        List<EObject> roots = new ArrayList<>(md);
        roots.addAll(ctx.roots());
        return roots;
    }

    public static Repository repository(Path root, LearningMetamodel.Extended mm, Set<OWLAxiom> expert) throws Exception {
        CwmObjects f = new CwmObjects(mm.cwm(), mm.addedPackages());
        return new Repository(mm, roots(root, f), expert, "http://fianarantsoa.mg/these/education", TS);
    }

    /** Description des stratégies dans le référentiel (spécialisations de Learning::MLModel, code 5.1). */
    static void describe(ReinjectionService service, JsonNode config) {
        CwmObjects f = service.repository().objects();
        for (String s : STRATEGIES) {
            JsonNode d = config.path(s).path("description");
            EObject m = f.create("Learning::" + d.path("metaclasse").asText(), s);
            CwmObjects.setEnum(m, "reasoningType", d.path("reasoningType").asText());
            EEnum family = (EEnum) m.eClass().getEStructuralFeature("produces").getEType();
            d.path("produces").forEach(p -> CwmObjects.add(m, "produces", family.getEEnumLiteral(p.asText()).getInstance()));
            CwmObjects.setEnum(m, "entryLevel", d.path("entryLevel").asText());
            CwmObjects.set(m, "qualityMeasure", d.path("qualityMeasure").asText());
            switch (m.eClass().getName()) {
                case "SemanticDataMining" -> CwmObjects.setEnum(m, "dataRepresentation", d.path("dataRepresentation").asText());
                case "LearningEnhancedOntology" -> {
                    CwmObjects.setEnum(m, "ontologyType", d.path("ontologyType").asText());
                    CwmObjects.set(m, "conceptualMapping", d.path("conceptualMapping").asBoolean());
                    CwmObjects.set(m, "target", service.repository().expertOntology());
                }
                default -> {
                    CwmObjects.set(m, "modelArchitecture", d.path("modelArchitecture").asText());
                    CwmObjects.setEnum(m, "reasoningMechanism", d.path("reasoningMechanism").asText());
                    CwmObjects.set(m, "dynamicKnowledgeBase", d.path("dynamicKnowledgeBase").asBoolean());
                }
            }
            CwmObjects.set(m, "ontology", service.repository().expertOntology());
            service.describeStrategy(s, m);
        }
    }

    static Map<String, Object> describeConfig(JsonNode config) {
        return new ObjectMapper().convertValue(config, Map.class);
    }
}
