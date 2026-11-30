package mg.univfianar.these.cwmk.transfo;

import mg.univfianar.these.cwmk.iccheck.OuladDatabase;
import mg.univfianar.these.cwmk.iccheck.RelationalImporter;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.OlapModels;
import mg.univfianar.these.cwmk.owlio.OntologyFiles;
import mg.univfianar.these.cwmk.owlio.OwlToKnowledge;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.OWLOntology;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Préparation du cas d'étude de la section 4.6 pour l'expérience E1.5 : modèle CWM du code 4.9
 * (importé de H2) et de la dimension Module (hiérarchie Module → Programme → Domaine déclarée
 * stricte, D-19) ; connaissance explicite Oe (ontologie du cas d'étude, désérialisée dans la
 * couche) ; table d'alignement des noms fournie par le concepteur.
 */
public final class CaseStudy {

    public static final String SCHEMA_NS = "http://fianarantsoa.mg/these/schema#";
    public static final String EDU = "http://fianarantsoa.mg/these/education#";
    /** Tables transformées pour reproduire le tableau 4.8 (Module est représentée par la dimension). */
    public static final Set<String> TABLES_4_8 = Set.of("Evaluation");

    public record Setup(KnowledgeMetamodel.Layer layer, CwmObjects objects, List<EObject> cwmRoots,
                        RelationalImporter.Result relational, OlapModels.Result olap,
                        OwlToKnowledge.Result oe, OWLOntology oeOwl, Map<String, String> alignment) {

        /** Racines déjà présentes avant T_MD→K (CWM et Oe). */
        public List<EObject> existingRoots() {
            List<EObject> all = new ArrayList<>(cwmRoots);
            all.addAll(oe.roots());
            return all;
        }
    }

    private CaseStudy() {
    }

    public static Setup load(Path root) throws Exception {
        return load(root, KnowledgeMetamodel.load());
    }

    /** Variante qui réutilise un métamodèle déjà chargé (les invariants OCL ne reconnaissent que ses instances). */
    public static Setup load(Path root, KnowledgeMetamodel.Layer layer) throws Exception {
        return load(root, layer, true);
    }

    /** Variante où la hiérarchie de la dimension Module est déclarée stricte ou non (E1.7, réparation du schéma). */
    public static Setup load(Path root, KnowledgeMetamodel.Layer layer, boolean strictHierarchy) throws Exception {
        return load(root, layer, strictHierarchy, "spec/ontologie-cas-etude.ofn");
    }

    /** Variante pour une autre ontologie du cas d'étude (génération 2, spec/ontologie-g2.ofn). */
    public static Setup load(Path root, KnowledgeMetamodel.Layer layer, boolean strictHierarchy, String ontology) throws Exception {
        CwmObjects objects = new CwmObjects(layer.cwm(), layer.knowledge());
        RelationalImporter.Result relational;
        try (Connection c = OuladDatabase.caseStudy("e15_" + System.nanoTime())) {
            relational = new RelationalImporter(objects).importSchema(c, "casEtude", "PUBLIC");
        }
        OlapModels.Result olap = OlapModels.moduleDimension(objects, "casEtudeOlap", OlapModels.MODULE_HIERARCHY, strictHierarchy);
        OWLOntology oeOwl = OntologyFiles.load(OWLManager.createOWLOntologyManager(), root.resolve(ontology));
        OwlToKnowledge.Result oe = new OwlToKnowledge(objects).deserialize(oeOwl);
        Map<String, String> alignment = TransfoContext.readAlignment(root.resolve("data/alignement-cas-etude.csv"));
        return new Setup(layer, objects, List.of(relational.catalog(), olap.schema()), relational, olap, oe, oeOwl, alignment);
    }

    /** Place toutes les racines dans une même ressource (évaluation OCL : allInstances sur le ResourceSet). */
    public static Resource gather(List<EObject> roots) {
        ResourceSetImpl rs = new ResourceSetImpl();
        Resource r = new ResourceImpl(URI.createURI("mem:/e15.xmi"));
        rs.getResources().add(r);
        r.getContents().addAll(roots);
        return r;
    }
}
