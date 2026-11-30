package mg.univfianar.these.cwmk.metamodel;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Règle 1 de CLAUDE.md et condition (S1) de la proposition 4.2 : le fichier
 * models/cwm/cwm.ecore chargé par le prototype est, octet pour octet, celui de
 * net.dinkla.mof2ecore (empreinte relevée le 21/10/2026, voir models/cwm/ORIGINE.txt).
 */
@Tag("prop-4.2")
@Tag("phase-0")
class CwmSourceIntegrityTest {

    static final String CWM_SHA256 = "c3d0660342cabe74a721c87ac1670ad52e8765c3a1884df5ea33d28607e46d8d";

    @Test
    void cwmEcoreShouldBeByteIdenticalToTheOriginal() throws IOException, NoSuchAlgorithmException {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(ProjectRoot.cwmEcore()));
        assertEquals(CWM_SHA256, HexFormat.of().formatHex(hash));
    }
}
