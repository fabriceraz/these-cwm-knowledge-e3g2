package mg.univfianar.these.cwmk.metamodel;

import org.eclipse.emf.ecore.EPackage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Référence H1a : le CWM 1.1 embarqué est identique, élément par élément,
 * à la signature figée le 21/10/2026 (src/test/resources/baseline/cwm-1.1-signature.txt).
 *
 * Toute modification du métamodèle d'origine fait échouer ce test et liste les
 * différences : l'extension Knowledge devra être portée par un autre fichier Ecore.
 */
@Tag("prop-4.2")
@Tag("def-4.7")
class CwmBaselineSignatureTest {

    private static final String BASELINE = "/baseline/cwm-1.1-signature.txt";

    @Test
    void embeddedCwmShouldMatchFrozenBaseline() throws IOException {
        MetamodelSignature baseline = readBaseline();
        EPackage cwm = new MetamodelLoader().loadCwm();
        MetamodelSignature current = new MetamodelSignatureExtractor().extract(cwm);

        ConservativeExtensionChecker.Report report = new ConservativeExtensionChecker().compare(baseline, current);
        String details = report.differences().stream()
                .map(d -> d.change() + " " + d.kind() + " " + d.qualifiedName())
                .collect(Collectors.joining("\n"));
        assertTrue(report.differences().isEmpty(), "CWM metamodel differs from baseline:\n" + details);
        assertEquals(baseline.sha256(), current.sha256());
    }

    @Test
    void baselineShouldHaveExpectedSize() throws IOException {
        MetamodelSignature baseline = readBaseline();
        assertEquals(1359, baseline.entries().size());
        assertEquals(38, baseline.countByKind().get(MetamodelSignature.Kind.PACKAGE));
        assertEquals(289, baseline.countByKind().get(MetamodelSignature.Kind.CLASS));
    }

    @Test
    void signatureShouldSurviveTextRoundTrip() {
        MetamodelSignature signature = new MetamodelSignatureExtractor().extract(new MetamodelLoader().loadCwm());
        assertEquals(signature, MetamodelSignature.parse(signature.toLines()));
    }

    private static MetamodelSignature readBaseline() throws IOException {
        try (InputStream in = CwmBaselineSignatureTest.class.getResourceAsStream(BASELINE)) {
            assertNotNull(in, "Baseline resource not found: " + BASELINE);
            List<String> lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            return MetamodelSignature.parse(lines);
        }
    }
}
