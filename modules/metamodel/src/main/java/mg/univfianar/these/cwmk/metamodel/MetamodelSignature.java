package mg.univfianar.these.cwmk.metamodel;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Signature canonique d'un métamodèle Ecore : une entrée par paquetage,
 * classifieur, attribut, référence, opération et littéral, triée par clé.
 *
 * Format texte (une ligne par entrée) : {@code KIND qualifiedName | descripteur}.
 * Les classifieurs sont nommés {@code Pkg::SousPkg::Nom}, les membres
 * {@code Pkg::Classe.membre}. Deux métamodèles ont la même structure
 * si et seulement si leurs signatures sont égales.
 */
public final class MetamodelSignature {

    public enum Kind { PACKAGE, CLASS, DATATYPE, ENUM, LITERAL, ATTRIBUTE, REFERENCE, OPERATION }

    public record Entry(Kind kind, String qualifiedName, String descriptor) {
        public Entry {
            Objects.requireNonNull(kind, "kind must not be null");
            Objects.requireNonNull(qualifiedName, "qualifiedName must not be null");
            Objects.requireNonNull(descriptor, "descriptor must not be null");
        }

        public String key() {
            return kind + " " + qualifiedName;
        }

        /** Élément propriétaire : classe pour un membre, paquetage pour un classifieur. */
        public String ownerQualifiedName() {
            int dot = qualifiedName.indexOf('.');
            if (dot >= 0) {
                return qualifiedName.substring(0, dot);
            }
            int sep = qualifiedName.lastIndexOf("::");
            return sep >= 0 ? qualifiedName.substring(0, sep) : "";
        }

        public String toLine() {
            return key() + " | " + descriptor;
        }

        static Entry parse(String line) {
            int bar = line.indexOf(" | ");
            if (bar < 0) {
                throw new IllegalArgumentException("Invalid signature line: " + line);
            }
            String key = line.substring(0, bar);
            int space = key.indexOf(' ');
            return new Entry(Kind.valueOf(key.substring(0, space)), key.substring(space + 1), line.substring(bar + 3));
        }
    }

    private final SortedMap<String, Entry> entries;

    public MetamodelSignature(Iterable<Entry> entries) {
        SortedMap<String, Entry> map = new TreeMap<>();
        for (Entry entry : entries) {
            if (map.put(entry.key(), entry) != null) {
                throw new IllegalArgumentException("Duplicate signature key: " + entry.key());
            }
        }
        this.entries = Collections.unmodifiableSortedMap(map);
    }

    /** Relit une signature au format texte ; les lignes vides ou commençant par '#' sont ignorées. */
    public static MetamodelSignature parse(List<String> lines) {
        return new MetamodelSignature(lines.stream()
                .map(String::strip)
                .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                .map(Entry::parse)
                .toList());
    }

    public SortedMap<String, Entry> entries() {
        return entries;
    }

    public List<String> toLines() {
        return entries.values().stream().map(Entry::toLine).toList();
    }

    public Map<Kind, Integer> countByKind() {
        Map<Kind, Integer> counts = new EnumMap<>(Kind.class);
        for (Kind kind : Kind.values()) {
            counts.put(kind, 0);
        }
        entries.values().forEach(e -> counts.merge(e.kind(), 1, Integer::sum));
        return counts;
    }

    /** Empreinte SHA-256 du texte canonique (lignes séparées par '\n'). */
    public String sha256() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(String.join("\n", toLines()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MetamodelSignature other && entries.equals(other.entries);
    }

    @Override
    public int hashCode() {
        return entries.hashCode();
    }
}
