package mg.univfianar.these.cwmk.experiments.e3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.experiments.RunMetadata;
import mg.univfianar.these.cwmk.governance.GovernanceInvariantCases;
import mg.univfianar.these.cwmk.governance.GovernanceInvariants;
import mg.univfianar.these.cwmk.governance.GovernanceMetamodel;
import mg.univfianar.these.cwmk.learning.LearningMetamodel;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Expérience E3.0 (suite) — invariants des codes 6.1 et 6.2 (sections 6.3.3 et 6.3.6), comme E1.3 et E2.1 : analyse de
 * chaque invariant tel qu'écrit, après adaptation des noms, après correction minimale ; matrice invariant × cas
 * (positifs, négatifs, limites) sur les trois versions.
 *
 * Sorties : results/E3/E3.0-invariants.json, results/E3/E3.0-invariants.csv, results/E3/E3.0-invariants-corriges.ocl.
 */
public final class E30Invariants {

    static final String GOVERNANCE_OCL = "spec/gouvernance.ocl";

    private E30Invariants() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve(System.getProperty("e30.results", "results/E3")));

        LearningMetamodel.Extended mm = GovernanceMetamodel.load();
        String spec = Files.readString(root.resolve(GOVERNANCE_OCL), StandardCharsets.UTF_8);
        GovernanceInvariants invariants = new GovernanceInvariants(spec, mm.cwm(), mm.addedPackages());
        CwmObjects objects = new CwmObjects(mm.cwm(), mm.addedPackages());
        List<GovernanceInvariantCases.Result> cases = GovernanceInvariantCases.run(invariants, objects);

        List<Map<String, Object>> perInvariant = new ArrayList<>();
        StringBuilder corrected = new StringBuilder(
                "-- Invariants des codes 6.1 et 6.2 après adaptation des noms et corrections minimales (E3.0).\n"
                        + "-- Généré par E30Invariants depuis " + GOVERNANCE_OCL + " ; écarts : DEVIATIONS-E3.md.\n");
        for (GovernanceInvariants.Invariant inv : invariants.invariants()) {
            List<GovernanceInvariantCases.Result> mine = cases.stream().filter(r -> r.c().invariant().equals(inv.id())).toList();
            perInvariant.add(RunMetadata.ordered(
                    "id", inv.id(), "code", inv.code(), "context", inv.context(),
                    "parsedAsWritten", inv.parsedAsWritten(), "parseErrors", inv.parseErrors(),
                    "rewrites", inv.rewrites(), "texts", inv.texts(),
                    "cases", mine.size(),
                    "writtenAsExpected", count(mine, GovernanceInvariantCases.Result::writtenAsExpected),
                    "adaptedAsExpected", count(mine, GovernanceInvariantCases.Result::adaptedAsExpected),
                    "correctedAsExpected", count(mine, GovernanceInvariantCases.Result::correctedAsExpected)));
            corrected.append("\n-- Code ").append(inv.code()).append(" (").append(inv.name()).append(")");
            inv.rewrites().get(Variant.ADAPTED).forEach(r -> corrected.append("\n--   ").append(r));
            inv.rewrites().get(Variant.CORRECTED).forEach(r -> corrected.append("\n--   ").append(r));
            corrected.append('\n').append(inv.texts().get(Variant.CORRECTED)).append('\n');
        }

        List<Map<String, Object>> caseRows = new ArrayList<>();
        StringBuilder csv = new StringBuilder(
                "invariant,case,expected,written,adapted,corrected,written_ok,adapted_ok,corrected_ok,basis,description\n");
        for (GovernanceInvariantCases.Result r : cases) {
            caseRows.add(RunMetadata.ordered("invariant", r.c().invariant(), "case", r.c().id(),
                    "description", r.c().description(), "basis", r.c().basis(), "expected", r.c().expected(),
                    "written", r.written(), "adapted", r.adapted(), "corrected", r.corrected(),
                    "writtenAsExpected", r.writtenAsExpected(), "adaptedAsExpected", r.adaptedAsExpected(),
                    "correctedAsExpected", r.correctedAsExpected()));
            csv.append(r.c().invariant()).append(',').append(r.c().id()).append(',').append(r.c().expected()).append(',')
                    .append(r.written()).append(',').append(r.adapted()).append(',').append(r.corrected()).append(',')
                    .append(r.writtenAsExpected()).append(',').append(r.adaptedAsExpected()).append(',')
                    .append(r.correctedAsExpected()).append(",\"").append(r.c().basis().replace("\"", "\"\""))
                    .append("\",\"").append(r.c().description().replace("\"", "\"\"")).append("\"\n");
        }

        long total = cases.size();
        long writtenOk = count(cases, GovernanceInvariantCases.Result::writtenAsExpected);
        long adaptedOk = count(cases, GovernanceInvariantCases.Result::adaptedAsExpected);
        long correctedOk = count(cases, GovernanceInvariantCases.Result::correctedAsExpected);
        long parsedWritten = invariants.invariants().stream().filter(GovernanceInvariants.Invariant::parsedAsWritten).count();

        Map<String, Object> config = new LinkedHashMap<>();
        for (String f : List.of(GOVERNANCE_OCL, GovernanceMetamodel.LEARNING_ECORE, GovernanceMetamodel.REINJECTION_ECORE)) {
            config.put(f, E3Files.sha256(root.resolve(f)));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E3.0/invariants", config));
        out.put("summary", RunMetadata.ordered("invariants", invariants.invariants().size(), "parsedAsWritten", parsedWritten,
                "cases", total, "writtenAsExpected", writtenOk, "adaptedAsExpected", adaptedOk,
                "correctedAsExpected", correctedOk));
        out.put("invariants", perInvariant);
        out.put("cases", caseRows);
        boolean conform = correctedOk == total;
        out.put("verdict", RunMetadata.ordered("criterion",
                "codes 6.1 et 6.2 : cas positifs acceptés, négatifs rejetés (100 %), cas limites rapportés",
                "value", conform ? (writtenOk == total ? "conforme" : "conforme après correction") : "en écart"));
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT)
                .writeValue(results.resolve("E3.0-invariants.json").toFile(), out);
        Files.writeString(results.resolve("E3.0-invariants.csv"), csv.toString(), StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E3.0-invariants-corriges.ocl"), corrected.toString(), StandardCharsets.UTF_8);

        for (GovernanceInvariants.Invariant inv : invariants.invariants()) {
            System.out.printf("[E3.0] %s : écrit %s, adapté %s, corrigé %s%n", inv.id(),
                    status(inv, Variant.WRITTEN), status(inv, Variant.ADAPTED), status(inv, Variant.CORRECTED));
        }
        for (GovernanceInvariantCases.Result r : cases) {
            if (!r.writtenAsExpected() || !r.correctedAsExpected()) {
                System.out.printf("[E3.0]   %s %s attendu %s : écrit %s, adapté %s, corrigé %s%n", r.c().invariant(),
                        r.c().id(), r.c().expected(), r.written(), r.adapted(), r.corrected());
            }
        }
        System.out.printf("[E3.0] invariants : %d (%d analysés tels qu'écrits) ; cas : %d, conformes à l'attendu %d (écrits)"
                        + " / %d (adaptés) / %d (corrigés) ; verdict %s%n", invariants.invariants().size(), parsedWritten,
                total, writtenOk, adaptedOk, correctedOk, ((Map<?, ?>) out.get("verdict")).get("value"));
    }

    private static String status(GovernanceInvariants.Invariant inv, Variant v) {
        String e = inv.parseErrors().get(v);
        return e == null ? "analysé" : e;
    }

    private static <T> long count(List<T> rows, Predicate<T> p) {
        return rows.stream().filter(p).count();
    }
}
