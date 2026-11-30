package mg.univfianar.these.cwmk.experiments;

import CWM.Core.CorePackage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.knowledge.AcquiredExplicit.AcquiredExplicitPackage;
import mg.univfianar.these.cwmk.knowledge.CoreExtension.CoreExtensionPackage;
import mg.univfianar.these.cwmk.knowledge.CoreExtension.impl.AnnotatedElementImpl;
import mg.univfianar.these.cwmk.knowledge.DL.DLPackage;
import mg.univfianar.these.cwmk.knowledge.Mapping.MappingPackage;
import mg.univfianar.these.cwmk.knowledge.Ontology.OntologyPackage;
import mg.univfianar.these.cwmk.legacy.LegacyCwmInventory;
import mg.univfianar.these.cwmk.legacy.LegacyCwmInventory.Inventory;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.transfo.CaseStudy;
import mg.univfianar.these.cwmk.transfo.FmdRoundTrip;
import mg.univfianar.these.cwmk.transfo.K2md;
import mg.univfianar.these.cwmk.transfo.Md2k;
import mg.univfianar.these.cwmk.transfo.TransfoContext;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EPackage;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Expérience E1.8 — outils hérités du CWM (principe P5, seconde conséquence : « tout outil qui exploite
 * le CWM d'origine continue de fonctionner sur le référentiel étendu, en ignorant simplement les éléments
 * qu'il ne connaît pas »).
 *
 * Le CWM y est chargé de deux façons : dynamique (cwm.ecore, comme dans E1.1 à E1.7) et statique (code
 * Java généré en 2014 par EMF à partir du même cwm.ecore, module cwm-generated, compilé sans
 * modification). L'outil hérité ({@link LegacyCwmInventory}) n'est compilé que contre l'API générée.
 * Critères C2 à C5 du protocole (C1, la compilation, est vérifiée par le build).
 *
 * Sorties : results/E1.8-outils-herites.json et .csv ; modèles dans models/generated/e18/.
 */
public final class E18LegacyTools {

    static final String TS = "2026-10-22T00:00:00Z";

    record Model(String name, String kind, Path file) {
    }

    private E18LegacyTools() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));
        Path models = Files.createDirectories(root.resolve("models/generated/e18"));
        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        List<EPackage> dynamic = new ArrayList<>(List.of(layer.cwm()));
        dynamic.addAll(layer.knowledge());

        // ------------------------------------------------------------ modèles (pile dynamique d'E1)
        List<Model> base = List.of(
                new Model("cas-etude-4.9", "CWM (E1.2)", root.resolve("models/generated/cas-etude-4.9.xmi")),
                new Model("oulad-relational", "CWM (E1.2)", root.resolve("models/generated/oulad-relational.xmi")),
                new Model("oulad-olap-module", "CWM (E1.2)", root.resolve("models/generated/oulad-olap-module.xmi")),
                new Model("temoin-non-conforme", "CWM non conforme (E1.2)", root.resolve("models/generated/temoin-non-conforme.xmi")));
        List<Model> extended = buildExtendedModels(root, layer, dynamic, models);

        // ------------------------------------------------------------ C2 : contre-validation statique / dynamique
        ResourceSetFactory aware = new ResourceSetFactory(true);
        List<Map<String, Object>> c2 = new ArrayList<>();
        List<Model> all = new ArrayList<>(base);
        all.addAll(extended);
        all.add(new Model("cas-avant", "CWM avant T_MD->K", models.resolve("cas-avant.xmi")));
        for (Model m : all) {
            Resource d = ModelFiles.load(m.file(), dynamic);
            Resource s = LegacyCwmInventory.load(aware.create(), m.file(), Map.of());
            Map<String, Integer> cd = ModelFiles.countByMetaclass(d);
            Map<String, Integer> cs = ModelFiles.countByMetaclass(s);
            // Le message d'EMF cite la classe Java de l'objet (DynamicEObjectImpl ou classe générée) : normalisé.
            List<String> ed = ModelFiles.errors(d).stream().map(E18LegacyTools::normalize).toList();
            List<String> es = ModelFiles.errors(s).stream().map(E18LegacyTools::normalize).toList();
            c2.add(RunMetadata.ordered("model", m.name(), "kind", m.kind(), "objectsDynamic", ModelFiles.objectCount(d),
                    "objectsStatic", ModelFiles.objectCount(s), "sameCountsByMetaclass", cd.equals(cs),
                    "errorsDynamic", ed.size(), "errorsStatic", es.size(), "sameDiagnostics", ed.equals(es)));
            System.out.printf("[E1.8] C2 %s : objets %d/%d, mêmes comptes %s, diagnostics %d/%d identiques %s%n", m.name(),
                    ModelFiles.objectCount(d), ModelFiles.objectCount(s), cd.equals(cs), ed.size(), es.size(), ed.equals(es));
        }

        // ------------------------------------------------------------ C3, C4 : outil hérité
        ResourceSetFactory ignorant = new ResourceSetFactory(false);
        List<Map<String, Object>> tools = new ArrayList<>();
        for (Model m : extended) {
            Resource d = ModelFiles.load(m.file(), dynamic);
            Map<String, Object> leaks = leaks(d, layer.cwm());
            Path projection = models.resolve(m.name() + "-projection.xmi");
            Path cwmPart = models.resolve(m.name() + "-cwm.xmi");
            Path knowledgePart = models.resolve(m.name() + "-knowledge.xmi");
            int knowledgeRoots = project(m.file(), dynamic, layer.cwm(), projection);
            split(m.file(), dynamic, layer.cwm(), cwmPart, knowledgePart);
            Inventory expected = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(), projection, Map.of()));

            Map<String, Object> c3 = run("C3 outil informé", () -> LegacyCwmInventory.inventory(
                    LegacyCwmInventory.load(aware.create(), m.file(), Map.of())), expected);
            // D-42 : AnnotatedElement spécialise ModelElement ; un outil qui énumère les ModelElement voit donc les
            // racines de la couche, sous leur forme générique. On qualifie ce cas sans changer le critère.
            if ("différente".equals(c3.get("outcome")) && ((List<?>) c3.get("missingLines")).isEmpty()
                    && ((List<?>) c3.get("extraLines")).size() == knowledgeRoots) {
                c3.put("outcome", "projection + " + knowledgeRoots + " racines de la couche vues comme ModelElement");
            }
            Map<String, Object> c4Default = run("C4a outil ignorant, chargement par défaut", () -> LegacyCwmInventory.inventory(
                    LegacyCwmInventory.load(ignorant.create(), m.file(), Map.of())), expected);
            Map<String, Object> c4Lax = run("C4a outil ignorant, chargement tolérant", () -> LegacyCwmInventory.inventory(
                    LegacyCwmInventory.load(ignorant.create(), m.file(), laxOptions())), expected);
            Map<String, Object> c4Split = run("C4b outil ignorant, couche dans un fichier séparé", () -> LegacyCwmInventory.inventory(
                    LegacyCwmInventory.load(ignorant.create(), cwmPart, Map.of())), expected);
            String cwmText = Files.readString(cwmPart, StandardCharsets.UTF_8);
            Map<String, Object> row = RunMetadata.ordered("model", m.name(), "kind", m.kind(), "knowledgeRoots", knowledgeRoots,
                    "inventoryLines", expected.lines().size(), "leaks", leaks, "C3", c3, "C4aDefault", c4Default, "C4aLax", c4Lax,
                    "C4bSplit", c4Split, "cwmFileReferencesKnowledgeFile", cwmText.contains(knowledgePart.getFileName().toString()));
            tools.add(row);
            System.out.printf("[E1.8] %s : %d racines Knowledge, fuites %s ; C3 %s ; C4a %s / %s ; C4b %s%n", m.name(), knowledgeRoots,
                    leaks.get("total"), c3.get("outcome"), c4Default.get("outcome"), c4Lax.get("outcome"), c4Split.get("outcome"));
        }

        // ------------------------------------------------------------ C5 : T_MD->K ne modifie pas le modèle CWM
        Inventory before = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(), models.resolve("cas-avant.xmi"), Map.of()));
        Inventory afterMd2k = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(),
                models.resolve("cas-md2k-projection.xmi"), Map.of()));
        Inventory e12 = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(),
                root.resolve("models/generated/cas-etude-4.9.xmi"), Map.of()));
        Inventory afterK2md = LegacyCwmInventory.inventory(LegacyCwmInventory.load(ignorant.create(),
                models.resolve("cas-k2md-projection.xmi"), Map.of()));
        List<String> added = new ArrayList<>(afterK2md.lines());
        added.removeAll(before.lines());
        Map<String, Object> c5 = RunMetadata.ordered("md2kLeavesCwmUnchanged", before.lines().equals(afterMd2k.lines()),
                "sameAsE12Model", before.lines().equals(e12.lines()), "inventoryLinesBefore", before.lines().size(),
                "linesAddedByK2md", added);
        System.out.println("[E1.8] C5 : T_MD->K laisse le CWM inchangé : " + c5.get("md2kLeavesCwmUnchanged")
                + " ; lignes ajoutées par T_K->MD : " + added.size());

        // ------------------------------------------------------------ sorties
        long sources;
        try (var files = Files.walk(root.resolve("net.dinkla.cwm/src"))) {
            sources = files.filter(p -> p.toString().endsWith(".java")).count();
        }
        Map<String, Object> config = RunMetadata.ordered("generatedCode", "net.dinkla.cwm/src (EMF, 2014), compilé en Java 11 (D-40)",
                "generatedSources", sources,
                "genmodel", "net.dinkla.mof2ecore/generated/models/cwm.genmodel", "cwmEcore", "models/cwm/cwm.ecore",
                "laxOptions", List.of("OPTION_RECORD_UNKNOWN_FEATURE", "OPTION_LAX_FEATURE_PROCESSING", "OPTION_MISSING_PACKAGE_HANDLER (null)"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.8/outils-herites", config));
        out.put("staticCwmLinkedToKnowledge", aware.check());
        out.put("crossValidation", c2);
        out.put("legacyTool", tools);
        out.put("md2kUnchanged", c5);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E1.8-outils-herites.json").toFile(), out);
        StringBuilder csv = new StringBuilder("model,kind,knowledgeRoots,leaks,C3,C4a_default,C4a_lax,C4b_split\n");
        for (Map<String, Object> t : tools) {
            csv.append(String.join(",", List.of(String.valueOf(t.get("model")), "\"" + t.get("kind") + "\"",
                    String.valueOf(t.get("knowledgeRoots")), String.valueOf(((Map<?, ?>) t.get("leaks")).get("total")),
                    outcome(t, "C3"), outcome(t, "C4aDefault"), outcome(t, "C4aLax"), outcome(t, "C4bSplit")))).append('\n');
        }
        Files.writeString(results.resolve("E1.8-outils-herites.csv"), csv.toString(), StandardCharsets.UTF_8);
        System.out.println("[E1.8] résultats dans " + results);
    }

    /** Retire de « 'classe Java/…@*{chemin}' » la classe d'implémentation, seule différence entre les deux modes. */
    static String normalize(String diagnostic) {
        return diagnostic.replaceAll("'[\\w.$]+(/[^'@]*)?@\\*\\{", "'@*{");
    }

    private static String outcome(Map<String, Object> t, String key) {
        return "\"" + ((Map<?, ?>) t.get(key)).get("outcome") + "\"";
    }

    // ------------------------------------------------------------------ construction des modèles étendus

    static List<Model> buildExtendedModels(Path root, KnowledgeMetamodel.Layer layer, List<EPackage> dynamic, Path models)
            throws Exception {
        List<Model> out = new ArrayList<>();
        // Cas d'étude : avant transformation, après T_MD->K (E1.5), puis après T_K->MD sur les sondes F_MD.
        CaseStudy.Setup s = CaseStudy.load(root, layer);
        ModelFiles.save(models.resolve("cas-avant.xmi"), EcoreUtil.copyAll(s.cwmRoots()));
        TransfoContext pass1 = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "schéma CWM", TS, s.alignment(), s.existingRoots());
        new Md2k(pass1, new Md2k.Config(CaseStudy.TABLES_4_8, Set.of(), false)).run(s.cwmRoots());
        List<EObject> md2k = new ArrayList<>(s.existingRoots());
        md2k.addAll(pass1.roots());
        ModelFiles.save(models.resolve("cas-md2k.xmi"), EcoreUtil.copyAll(md2k));
        out.add(new Model("cas-md2k", "cas d'étude après T_MD->K", models.resolve("cas-md2k.xmi")));

        FmdRoundTrip.Builder b = new FmdRoundTrip.Builder(s.objects(), pass1, CaseStudy.SCHEMA_NS);
        EObject evaluation = b.sym(s.relational().tables().get("Evaluation"));
        EObject idEval = b.sym(s.relational().columns().get("Evaluation.id_eval"));
        EObject note = b.sym(s.relational().columns().get("Evaluation.note"));
        EObject concerne = b.entity("Ontology::ObjectProperty", CaseStudy.SCHEMA_NS + "concerne");
        EObject module = b.entity("Ontology::AtomicClass", CaseStudy.EDU + "Module");
        b.subClassOf("F1", "K1", b.thing(), b.all(idEval, b.facetRange("integer", "minInclusive", "1")))
                .disjoint("F2", "K2", evaluation, module)
                .subClassOf("F3", "K3", evaluation, b.maxOne(concerne))
                .hasKey("F4", "K4", evaluation, note)
                .subClassOf("F5", "K5", evaluation, b.some(note, b.datatype("decimal")))
                .subClassOf("F6", "K6", b.newClass(CaseStudy.EDU + "ModuleARisque"), module);
        List<EObject> existing = new ArrayList<>(md2k);
        existing.addAll(b.roots());
        TransfoContext k = new TransfoContext(s.objects(), CaseStudy.SCHEMA_NS, "k2md", TS, s.alignment(), existing);
        new K2md(k, true).run(b.probes().stream().map(FmdRoundTrip.Probe::axiom).toList());
        List<EObject> k2md = new ArrayList<>(existing);
        k2md.addAll(k.roots());
        ModelFiles.save(models.resolve("cas-k2md.xmi"), EcoreUtil.copyAll(k2md));
        out.add(new Model("cas-k2md", "cas d'étude après T_K->MD (F_MD)", models.resolve("cas-k2md.xmi")));

        // OULAD : modèles CWM d'E1.2 transformés par T_MD->K.
        List<EObject> oulad = new ArrayList<>();
        for (String f : List.of("oulad-relational.xmi", "oulad-olap-module.xmi")) {
            Resource r = ModelFiles.load(root.resolve("models/generated").resolve(f), dynamic);
            oulad.addAll(r.getContents());
        }
        CwmObjects f = new CwmObjects(layer.cwm(), layer.knowledge());
        TransfoContext oc = new TransfoContext(f, "http://fianarantsoa.mg/these/oulad#", "schéma OULAD", TS, Map.of(), List.of());
        new Md2k(oc, Md2k.Config.all()).run(List.copyOf(oulad));
        List<EObject> ouladAll = new ArrayList<>(oulad);
        ouladAll.addAll(oc.roots());
        ModelFiles.save(models.resolve("oulad-md2k.xmi"), EcoreUtil.copyAll(ouladAll));
        out.add(new Model("oulad-md2k", "OULAD après T_MD->K", models.resolve("oulad-md2k.xmi")));
        return out;
    }

    // ------------------------------------------------------------------ projection, découpage, fuites

    static boolean isCwm(EObject o, EPackage cwm) {
        return rootPackage(o.eClass()) == cwm;
    }

    private static EPackage rootPackage(EClass c) {
        EPackage p = c.getEPackage();
        while (p.getESuperPackage() != null) {
            p = p.getESuperPackage();
        }
        return p;
    }

    /** Références d'objets CWM vers des objets de la couche (fuites), et objets de la couche contenus dans le CWM. */
    static Map<String, Object> leaks(Resource r, EPackage cwm) {
        int refs = 0;
        int contained = 0;
        Map<String, Integer> byFeature = new LinkedHashMap<>();
        for (var it = r.getAllContents(); it.hasNext(); ) {
            EObject o = it.next();
            if (!isCwm(o, cwm)) {
                if (o.eContainer() != null && isCwm(o.eContainer(), cwm)) {
                    contained++;
                }
                continue;
            }
            for (EReference ref : o.eClass().getEAllReferences()) {
                if (ref.isContainment() || ref.isContainer()) {
                    continue;
                }
                Object v = o.eGet(ref);
                List<?> values = v instanceof List<?> l ? l : v == null ? List.of() : List.of(v);
                for (Object x : values) {
                    if (x instanceof EObject e && !isCwm(e, cwm)) {
                        refs++;
                        byFeature.merge(o.eClass().getName() + "." + ref.getName(), 1, Integer::sum);
                    }
                }
            }
        }
        return RunMetadata.ordered("total", refs + contained, "references", refs, "containedInCwm", contained, "byFeature", byFeature);
    }

    /** Projection CWM : le modèle privé des racines et objets de la couche ; rend le nombre de racines retirées. */
    static int project(Path file, List<EPackage> dynamic, EPackage cwm, Path out) {
        Resource r = ModelFiles.load(file, dynamic);
        List<EObject> keep = new ArrayList<>();
        int removed = 0;
        for (EObject o : List.copyOf(r.getContents())) {
            if (isCwm(o, cwm)) {
                keep.add(o);
            } else {
                removed++;
            }
        }
        List<EObject> nested = new ArrayList<>();
        for (EObject o : keep) {
            o.eAllContents().forEachRemaining(x -> {
                if (!isCwm(x, cwm)) {
                    nested.add(x);
                }
            });
        }
        nested.forEach(EcoreUtil::remove);
        ModelFiles.save(out, keep);
        return removed;
    }

    /** Découpage : le CWM dans un fichier, la couche dans un autre (ses références vers le CWM deviennent des href). */
    static void split(Path file, List<EPackage> dynamic, EPackage cwm, Path cwmOut, Path knowledgeOut) throws IOException {
        Resource r = ModelFiles.load(file, dynamic);
        ResourceSet rs = r.getResourceSet();
        Resource a = rs.createResource(URI.createFileURI(cwmOut.toAbsolutePath().normalize().toString()));
        Resource k = rs.createResource(URI.createFileURI(knowledgeOut.toAbsolutePath().normalize().toString()));
        for (EObject o : List.copyOf(r.getContents())) {
            (isCwm(o, cwm) ? a : k).getContents().add(o);
        }
        Map<String, Object> opts = Map.of(XMLResource.OPTION_ENCODING, "UTF-8", XMLResource.OPTION_LINE_DELIMITER, "\n");
        a.save(opts);
        k.save(opts);
    }

    static Map<String, Object> laxOptions() {
        Map<String, Object> o = new LinkedHashMap<>();
        o.put(XMLResource.OPTION_RECORD_UNKNOWN_FEATURE, Boolean.TRUE);
        o.put(XMLResource.OPTION_LAX_FEATURE_PROCESSING, Boolean.TRUE);
        o.put(XMLResource.OPTION_MISSING_PACKAGE_HANDLER, (XMLResource.MissingPackageHandler) nsURI -> null);
        return o;
    }

    interface Step {
        Inventory get() throws Exception;
    }

    /** Exécute l'outil ; rend l'issue (identique à la projection, différente, ou exception) et les détails. */
    static Map<String, Object> run(String label, Step step, Inventory expected) {
        try {
            Inventory inv = step.get();
            boolean same = inv.lines().equals(expected.lines());
            List<String> missing = new ArrayList<>(expected.lines());
            missing.removeAll(inv.lines());
            List<String> extra = new ArrayList<>(inv.lines());
            extra.removeAll(expected.lines());
            return RunMetadata.ordered("label", label, "outcome", same ? "identique à la projection" : "différente",
                    "ignoredRoots", inv.ignoredRoots(), "missingLines", missing, "extraLines", extra);
        } catch (Exception | Error e) {
            Throwable c = e;
            while (c.getCause() != null && c.getCause() != c) {
                c = c.getCause();
            }
            String msg = Objects.toString(c.getMessage(), "");
            msg = msg.replaceAll("file:/\\S+/", "");
            return RunMetadata.ordered("label", label, "outcome", "exception " + c.getClass().getSimpleName(), "message",
                    msg.length() > 300 ? msg.substring(0, 300) : msg);
        }
    }

    // ------------------------------------------------------------------ CWM statique, avec ou sans la couche

    /**
     * ResourceSet avec le CWM généré (statique). Avec {@code withKnowledge}, les paquetages de la couche
     * sont ceux du code généré par EMF (module knowledge-generated, E18CodeGeneration, D-41) : leurs
     * classes étendent les implémentations générées du CWM (AnnotatedElementImpl extends ModelElementImpl).
     */
    static final class ResourceSetFactory {
        private final boolean withKnowledge;

        ResourceSetFactory(boolean withKnowledge) {
            this.withKnowledge = withKnowledge;
        }

        ResourceSet create() {
            ResourceSet rs = LegacyCwmInventory.cwmOnlyResourceSet();
            if (withKnowledge) {
                for (EPackage p : knowledge()) {
                    LegacyCwmInventory.register(rs.getPackageRegistry(), p);
                }
            }
            return rs;
        }

        static List<EPackage> knowledge() {
            return List.of(CoreExtensionPackage.eINSTANCE, OntologyPackage.eINSTANCE, DLPackage.eINSTANCE,
                    AcquiredExplicitPackage.eINSTANCE, MappingPackage.eINSTANCE);
        }

        /**
         * Contrôle du raccordement : AnnotatedElement (généré) a pour super-type la métaclasse générée du CWM,
         * et le code généré de la couche a les mêmes métaclasses, attributs et références que knowledge.ecore.
         */
        Map<String, Object> check() {
            EClass ae = CoreExtensionPackage.Literals.ANNOTATED_ELEMENT;
            EClass sup = ae.getESuperTypes().get(0);
            List<EPackage> reference = KnowledgeMetamodel.load().knowledge();
            List<String> generated = signature(knowledge());
            List<String> ecore = signature(reference);
            return RunMetadata.ordered("annotatedElementSuperType", sup.getEPackage().getName() + "::" + sup.getName(),
                    "isGeneratedModelElement", sup == CorePackage.Literals.MODEL_ELEMENT,
                    "annotatedElementInstanceClass", String.valueOf(ae.getInstanceClassName()),
                    "annotatedElementImplSuperclass", AnnotatedElementImpl.class.getSuperclass().getName(),
                    "signatureEntries", generated.size(), "sameSignatureAsKnowledgeEcore", generated.equals(ecore));
        }

        /** Signature simple : paquetage, métaclasse, super-types, caractéristiques (nom, type, multiplicité). */
        static List<String> signature(List<EPackage> packages) {
            List<String> out = new ArrayList<>();
            for (EPackage p : packages) {
                for (var c : p.getEClassifiers()) {
                    StringBuilder sb = new StringBuilder(p.getName() + "::" + c.getName());
                    if (c instanceof EClass k) {
                        sb.append(k.isAbstract() ? " abstract" : "").append(" < ")
                                .append(k.getESuperTypes().stream().map(t -> t.getEPackage().getName() + "::" + t.getName()).toList());
                        for (var f : k.getEStructuralFeatures()) {
                            sb.append(" ; ").append(f.getName()).append(':').append(f.getEType().getName()).append('[')
                                    .append(f.getLowerBound()).append("..").append(f.getUpperBound()).append(']');
                        }
                    }
                    out.add(sb.toString());
                }
            }
            out.sort(null);
            return out;
        }
    }
}
