package mg.univfianar.these.cwmk.experiments.e3;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EEnum;
import org.eclipse.emf.ecore.EPackage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Utilitaires des lanceurs d'E3 (empreintes de fichiers, inventaire des métaclasses), sur le modèle d'E2Files. */
final class E3Files {

    private E3Files() {
    }

    static String sha256(Path file) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Par paquetage : métaclasses (abstraites, concrètes) et énumérations. */
    static Map<String, Object> metaclassCounts(List<EPackage> packages) {
        Map<String, Object> perPackage = new LinkedHashMap<>();
        for (EPackage p : packages) {
            List<String> concrete = new ArrayList<>();
            List<String> abstractNames = new ArrayList<>();
            List<String> enumNames = new ArrayList<>();
            p.getEClassifiers().forEach(c -> {
                if (c instanceof EClass e) {
                    (e.isAbstract() ? abstractNames : concrete).add(e.getName());
                } else if (c instanceof EEnum) {
                    enumNames.add(c.getName());
                }
            });
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("metaclasses", concrete.size() + abstractNames.size());
            entry.put("abstract", abstractNames);
            entry.put("concrete", concrete);
            entry.put("enumerations", enumNames);
            perPackage.put(p.getName(), entry);
        }
        return perPackage;
    }
}
