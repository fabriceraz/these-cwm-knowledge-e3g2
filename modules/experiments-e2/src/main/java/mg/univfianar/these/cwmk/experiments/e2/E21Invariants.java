package mg.univfianar.these.cwmk.experiments.e2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.learning.LearningInvariantCases;
import mg.univfianar.these.cwmk.learning.LearningInvariants;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ModelFiles;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceImpl;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expérience E2.1 (suite) — invariants des codes 5.1 à 5.4 (section 5.4.5), comme E1.3 : analyse de chaque
 * invariant tel qu'écrit, après adaptation des noms, après correction minimale ; matrice invariant × cas
 * (positifs, négatifs, limites) sur les deux dernières versions ; observation sur les unités explicites sans
 * axiome que la multiplicité [0..*] admet désormais (section 5.4.4).
 *
 * Sorties : results/E2/E2.1-invariants.json, results/E2/E2.1-invariants.csv,
 * results/E2/E2.1-invariants-corriges.ocl.
 */
public final class E21Invariants {

    private E21Invariants() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results/E2"));

        LearningMetamodel.Extended mm = LearningMetamodel.load();
        String spec = Files.readString(root.resolve(E21Conservativity.LEARNING_OCL), StandardCharsets.UTF_8);
        LearningInvariants invariants = new LearningInvariants(spec, mm.cwm(), mm.addedPackages());
        CwmObjects objects = new CwmObjects(mm.cwm(), mm.addedPackages());
        List<LearningInvariantCases.Result> cases = LearningInvariantCases.run(invariants, objects);

        List<Map<String, Object>> perInvariant = new ArrayList<>();
        StringBuilder corrected = new StringBuilder(
                "-- Invariants des paquetages Learning et Reinjection après adaptation des noms et corrections minimales (E2.1).\n"
                        + "-- Généré par E21Invariants depuis " + E21Conservativity.LEARNING_OCL + " ; écarts : DEVIATIONS-E2.md.\n");
        for (LearningInvariants.Invariant inv : invariants.invariants()) {
            List<LearningInvariantCases.Result> mine = cases.stream().filter(r -> r.c().invariant().equals(inv.id())).toList();
            perInvariant.add(RunMetadata.ordered(
                    "id", inv.id(), "code", inv.code(), "context", inv.context(),
                    "parsedAsWritten", inv.parsedAsWritten(), "parseErrors", inv.parseErrors(),
                    "rewrites", inv.rewrites(), "texts", inv.texts(),
                    "cases", mine.size(),
                    "adaptedAsExpected", mine.stream().filter(LearningInvariantCases.Result::adaptedAsExpected).count(),
                    "correctedAsExpected", mine.stream().filter(LearningInvariantCases.Result::correctedAsExpected).count()));
            corrected.append("\n-- Code ").append(inv.code()).append(" (").append(inv.name()).append(")");
            inv.rewrites().get(Variant.ADAPTED).forEach(r -> corrected.append("\n--   ").append(r));
            inv.rewrites().get(Variant.CORRECTED).forEach(r -> corrected.append("\n--   ").append(r));
            corrected.append('\n').append(inv.texts().get(Variant.CORRECTED)).append('\n');
        }

        List<Map<String, Object>> caseRows = new ArrayList<>();
        StringBuilder csv = new StringBuilder("invariant,case,expected,adapted,corrected,adapted_ok,corrected_ok,basis,description\n");
        for (LearningInvariantCases.Result r : cases) {
            caseRows.add(RunMetadata.ordered("invariant", r.c().invariant(), "case", r.c().id(),
                    "description", r.c().description(), "basis", r.c().basis(), "expected", r.c().expected(),
                    "adapted", r.adapted(), "corrected", r.corrected(),
                    "adaptedAsExpected", r.adaptedAsExpected(), "correctedAsExpected", r.correctedAsExpected()));
            csv.append(r.c().invariant()).append(',').append(r.c().id()).append(',').append(r.c().expected()).append(',')
                    .append(r.adapted()).append(',').append(r.corrected()).append(',').append(r.adaptedAsExpected())
                    .append(',').append(r.correctedAsExpected()).append(",\"").append(r.c().basis().replace("\"", "\"\""))
                    .append("\",\"").append(r.c().description().replace("\"", "\"\"")).append("\"\n");
        }

        // Observation : une unité explicite sans axiome est conforme (multiplicité [0..*]) et aucun invariant ne la vise.
        ResourceSetImpl rs = new ResourceSetImpl();
        Resource resource = new ResourceImpl(URI.createURI("mem:/explicit-sans-axiome.xmi"));
        rs.getResources().add(resource);
        EObject explicit = objects.create("AcquiredExplicit::ExplicitKnowledge", "uniteExpliciteVide");
        CwmObjects.setEnum(explicit, "kind", "domain");
        resource.getContents().add(explicit);
        List<String> explicitErrors = ModelFiles.errors(resource);
        List<String> applicable = invariants.invariants().stream()
                .filter(i -> {
                    var ctx = LearningInvariants.contextClass(i, Variant.CORRECTED);
                    return ctx != null && ctx.isSuperTypeOf(explicit.eClass());
                }).map(LearningInvariants.Invariant::id).toList();

        long total = cases.size();
        long adaptedOk = cases.stream().filter(LearningInvariantCases.Result::adaptedAsExpected).count();
        long correctedOk = cases.stream().filter(LearningInvariantCases.Result::correctedAsExpected).count();
        long parsedWritten = invariants.invariants().stream().filter(LearningInvariants.Invariant::parsedAsWritten).count();

        Map<String, Object> config = new LinkedHashMap<>();
        config.put(E21Conservativity.LEARNING_OCL, E2Files.sha256(root.resolve(E21Conservativity.LEARNING_OCL)));
        config.put(LearningMetamodel.LEARNING_ECORE, E2Files.sha256(root.resolve(LearningMetamodel.LEARNING_ECORE)));
        config.put(LearningMetamodel.REINJECTION_ECORE, E2Files.sha256(root.resolve(LearningMetamodel.REINJECTION_ECORE)));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E2.1/invariants", config));
        out.put("summary", RunMetadata.ordered("invariants", invariants.invariants().size(), "parsedAsWritten", parsedWritten,
                "cases", total, "adaptedAsExpected", adaptedOk, "correctedAsExpected", correctedOk));
        out.put("invariants", perInvariant);
        out.put("cases", caseRows);
        out.put("observations", List.of(RunMetadata.ordered(
                "id", "explicit-sans-axiome",
                "description", "ExplicitKnowledge sans axiome (permise par content [0..*])",
                "emfErrors", explicitErrors, "applicableInvariants", applicable,
                "chapter", "section 5.4.4 : « une unité sans axiome devant alors être décrite par au moins un descripteur »"
                        + " ; StatisticalDescriptor.unit est typée AcquiredKnowledge et le code 5.2 a pour contexte"
                        + " AcquiredKnowledge : rien n'interdit une unité explicite vide (D2-10)")));
        boolean conform = correctedOk == total;
        out.put("verdict", RunMetadata.ordered("criterion",
                "codes 5.1–5.4 : cas positifs acceptés, négatifs rejetés (100 %), cas limites rapportés",
                "value", conform ? (adaptedOk == total ? "conforme" : "conforme après correction") : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E2.1-invariants.json").toFile(), out);
        Files.writeString(results.resolve("E2.1-invariants.csv"), csv.toString(), StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E2.1-invariants-corriges.ocl"), corrected.toString(), StandardCharsets.UTF_8);

        System.out.printf("[E2.1] invariants : %d (%d analysés tels qu'écrits) ; cas : %d, conformes à l'attendu %d (adaptés)"
                        + " / %d (corrigés) ; unité explicite vide : %d erreur(s) EMF, %d invariant(s) applicable(s) ; verdict %s%n",
                invariants.invariants().size(), parsedWritten, total, adaptedOk, correctedOk, explicitErrors.size(),
                applicable.size(), ((Map<?, ?>) out.get("verdict")).get("value"));
    }
}
