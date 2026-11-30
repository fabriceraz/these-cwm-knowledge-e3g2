package mg.univfianar.these.cwmk.experiments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import mg.univfianar.these.cwmk.metamodel.CwmObjects;
import mg.univfianar.these.cwmk.metamodel.KnowledgeMetamodel;
import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import mg.univfianar.these.cwmk.ocl.InvariantCases;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants;
import mg.univfianar.these.cwmk.ocl.KnowledgeInvariants.Variant;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expérience E1.3 — invariants OCL de la couche Knowledge (section 4.4, codes 4.1 à 4.7) :
 * analyse de chaque invariant tel qu'écrit, après adaptation des noms, après correction
 * minimale ; matrice invariant × cas (positifs, négatifs, limites) sur les deux dernières versions.
 *
 * Sorties : results/E1.3-invariants.csv, results/E1.3-invariants.json,
 * results/E1.3-invariants-corriges.ocl (texte des invariants corrigés, pour la thèse).
 */
public final class E13Invariants {

    static final String OCL_FILE = "spec/knowledge-layer.ocl";

    private E13Invariants() {
    }

    public static void main(String[] args) throws Exception {
        Path root = args.length > 0 ? Path.of(args[0]).toAbsolutePath().normalize() : ProjectRoot.locate();
        System.setProperty(ProjectRoot.PROPERTY, root.toString());
        Path results = Files.createDirectories(root.resolve("results"));

        KnowledgeMetamodel.Layer layer = KnowledgeMetamodel.load();
        String spec = Files.readString(root.resolve(OCL_FILE), StandardCharsets.UTF_8);
        KnowledgeInvariants invariants = new KnowledgeInvariants(spec, layer.cwm(), layer.knowledge());
        List<InvariantCases.Result> cases = InvariantCases.run(invariants, new CwmObjects(layer.cwm(), layer.knowledge()));

        List<Map<String, Object>> perInvariant = new ArrayList<>();
        StringBuilder corrected = new StringBuilder(
                "-- Invariants de la couche Knowledge après adaptation des noms et corrections minimales (E1.3).\n"
                        + "-- Généré par E13Invariants depuis " + OCL_FILE + " ; écarts : DEVIATIONS.md.\n");
        for (KnowledgeInvariants.Invariant inv : invariants.invariants()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", inv.id());
            m.put("code", inv.code());
            m.put("context", inv.context());
            m.put("parsedAsWritten", inv.parsedAsWritten());
            m.put("parseErrors", inv.parseErrors());
            m.put("rewrites", inv.rewrites());
            m.put("texts", inv.texts());
            List<InvariantCases.Result> mine = cases.stream().filter(r -> r.c().code().equals(inv.code())).toList();
            m.put("cases", mine.size());
            m.put("adaptedAsExpected", mine.stream().filter(InvariantCases.Result::adaptedAsExpected).count());
            m.put("correctedAsExpected", mine.stream().filter(InvariantCases.Result::correctedAsExpected).count());
            perInvariant.add(m);
            corrected.append("\n-- Code ").append(inv.code());
            List<String> all = new ArrayList<>(inv.rewrites().get(Variant.ADAPTED));
            all.addAll(inv.rewrites().get(Variant.CORRECTED));
            corrected.append(all.isEmpty() ? " (inchangé)" : " (" + String.join(" ; ", all.stream()
                    .map(s -> s.substring(0, s.indexOf(':'))).distinct().toList()) + ")");
            corrected.append('\n').append(inv.texts().get(Variant.CORRECTED)).append('\n');
        }

        StringBuilder csv = new StringBuilder("code,case,kind,description,basis,expected,adapted,corrected,adapted_ok,corrected_ok\n");
        for (InvariantCases.Result r : cases) {
            String kind = switch (r.c().id().charAt(0)) {
                case 'P' -> "positif";
                case 'N' -> "negatif";
                default -> "limite";
            };
            csv.append(String.join(",", r.c().code(), r.c().id(), kind, quote(r.c().description()), quote(r.c().basis()),
                    r.c().expected().name(), r.adapted().name(), r.corrected().name(),
                    "" + r.adaptedAsExpected(), "" + r.correctedAsExpected())).append('\n');
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("invariants", invariants.invariants().size());
        summary.put("parsedAsWritten", invariants.invariants().stream().filter(KnowledgeInvariants.Invariant::parsedAsWritten).count());
        summary.put("usableAfterNameAdaptation", invariants.invariants().stream().filter(i -> i.usable(Variant.ADAPTED)).count());
        summary.put("corrected", invariants.invariants().stream().filter(KnowledgeInvariants.Invariant::corrected).count());
        for (String kind : List.of("P", "N", "L")) {
            List<InvariantCases.Result> k = cases.stream().filter(r -> r.c().id().startsWith(kind)).toList();
            summary.put(kind + "_cases", k.size());
            summary.put(kind + "_adaptedAsExpected", k.stream().filter(InvariantCases.Result::adaptedAsExpected).count());
            summary.put(kind + "_correctedAsExpected", k.stream().filter(InvariantCases.Result::correctedAsExpected).count());
        }

        Map<String, Object> config = new LinkedHashMap<>();
        config.put("oclFile", OCL_FILE);
        config.put("oclFileSha256", HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(root.resolve(OCL_FILE)))));
        config.put("oclImplementation", "Eclipse OCL (Ecore) " + RunMetadata.toolVersions().get("ocl.ecore") + " (D-3)");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("metadata", RunMetadata.collect(root, "E1.3/invariants", config));
        out.put("summary", summary);
        out.put("invariants", perInvariant);
        new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).writeValue(results.resolve("E1.3-invariants.json").toFile(), out);
        Files.writeString(results.resolve("E1.3-invariants.csv"), csv, StandardCharsets.UTF_8);
        Files.writeString(results.resolve("E1.3-invariants-corriges.ocl"), corrected, StandardCharsets.UTF_8);
        System.out.printf("[E1.3] %d invariants (%d analysés tels qu'écrits) ; P %s/%s, N %s/%s conformes ; limites conformes "
                        + "%s/%s avant correction, %s/%s après ; résultats dans %s%n",
                invariants.invariants().size(), summary.get("parsedAsWritten"),
                summary.get("P_adaptedAsExpected"), summary.get("P_cases"), summary.get("N_adaptedAsExpected"),
                summary.get("N_cases"), summary.get("L_adaptedAsExpected"), summary.get("L_cases"),
                summary.get("L_correctedAsExpected"), summary.get("L_cases"), results);
    }

    private static String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
