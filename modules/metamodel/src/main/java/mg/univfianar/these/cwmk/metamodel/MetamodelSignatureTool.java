package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EPackage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Génère le fichier de référence (baseline) de la signature du CWM 1.1 d'origine.
 *
 * Usage : {@code mvn -q compile exec:java -Dexec.args="src/test/resources/baseline/cwm-1.1-signature.txt"}
 *
 * À n'exécuter qu'une fois, sur le CWM d'origine : le test
 * {@code CwmBaselineSignatureTest} vérifie ensuite que le métamodèle embarqué
 * n'a jamais été modifié.
 */
public final class MetamodelSignatureTool {

    private MetamodelSignatureTool() {
    }

    public static void main(String[] args) throws IOException {
        Path output = Path.of(args.length > 0 ? args[0] : "src/test/resources/baseline/cwm-1.1-signature.txt");
        EPackage cwm = new MetamodelLoader().loadCwm();
        MetamodelSignature signature = new MetamodelSignatureExtractor().extract(cwm);

        List<String> lines = new ArrayList<>();
        lines.add("# Signature canonique du CWM 1.1 d'origine (transformation MOF2Ecore de J. Dinkla)");
        lines.add("# Source : models/cwm/cwm.ecore (copie de net.dinkla.mof2ecore/generated/models/cwm.ecore)");
        lines.add("# SHA-256 de la signature : " + signature.sha256());
        for (Map.Entry<MetamodelSignature.Kind, Integer> count : signature.countByKind().entrySet()) {
            lines.add("# " + count.getKey() + " = " + count.getValue());
        }
        lines.addAll(signature.toLines());

        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, String.join("\n", lines) + "\n", StandardCharsets.UTF_8);
        System.out.println("Signature written to " + output.toAbsolutePath());

        List<String> errors = new MetamodelValidator().errors(cwm);
        List<String> validationLines = new ArrayList<>();
        validationLines.add("# Erreurs de validation Ecore connues du CWM 1.1 d'origine (" + errors.size() + ")");
        validationLines.add("# Toutes concernent les classes *_container ajoutées par MOF2Ecore (racines XMI),");
        validationLines.add("# dont les références de confinement entrent en conflit avec un conteneur obligatoire [1..1].");
        validationLines.addAll(errors);
        Path validationOutput = output.resolveSibling("cwm-1.1-validation-errors.txt");
        Files.writeString(validationOutput, String.join("\n", validationLines) + "\n", StandardCharsets.UTF_8);
        System.out.println("Known validation errors (" + errors.size() + ") written to " + validationOutput.toAbsolutePath());
        System.out.println("Entries: " + signature.entries().size() + " — SHA-256: " + signature.sha256());
        signature.countByKind().forEach((k, v) -> System.out.println("  " + k + " = " + v));
    }
}
