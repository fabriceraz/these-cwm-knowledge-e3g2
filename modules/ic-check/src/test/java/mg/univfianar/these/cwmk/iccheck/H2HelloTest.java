package mg.univfianar.these.cwmk.iccheck;

import mg.univfianar.these.cwmk.metamodel.ProjectRoot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0 — brique H2 : base embarquée, schéma du code 4.9, lecture monde clos
 * d'une contrainte (équation 4.2) et lecture des CSV OULAD.
 */
@Tag("phase-0")
class H2HelloTest {

    private static Path ouladDir() {
        return ProjectRoot.locate().resolve("data/oulad");
    }

    @Test
    void closedWorldCheckShouldCountViolations() throws SQLException {
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:hello_ic;DB_CLOSE_DELAY=-1");
             Statement s = c.createStatement()) {
            s.execute("CREATE TABLE Module (code_module VARCHAR(10) PRIMARY KEY, programme VARCHAR(10), domaine VARCHAR(10))");
            s.execute("INSERT INTO Module VALUES ('AAA', 'P-SOC-1', 'SOC'), ('CCC', NULL, 'STEM')");
            // Module ⊑ ∃releveDe.Programme lu en monde clos : un module sans programme est une violation.
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM Module WHERE programme IS NULL")) {
                rs.next();
                assertEquals(1, rs.getInt(1));
            }
        }
    }

    @Test
    void ouladCsvFilesShouldBeReadable() throws SQLException {
        Path courses = ouladDir().resolve("courses.csv");
        Path hierarchy = ouladDir().resolve("hierarchie-module.csv");
        assertTrue(Files.isRegularFile(courses), "OULAD not unzipped in " + ouladDir().toAbsolutePath());
        try (Connection c = DriverManager.getConnection("jdbc:h2:mem:hello_oulad");
             Statement s = c.createStatement()) {
            try (ResultSet rs = s.executeQuery("SELECT COUNT(*), COUNT(DISTINCT code_module) FROM CSVREAD('"
                    + courses.toAbsolutePath().toString().replace("'", "''") + "')")) {
                rs.next();
                assertEquals(22, rs.getInt(1));
                assertEquals(7, rs.getInt(2));
            }
            // Tout module d'OULAD a un programme et un domaine dans la hiérarchie construite.
            try (ResultSet rs = s.executeQuery("SELECT COUNT(DISTINCT c.code_module) FROM CSVREAD('"
                    + courses.toAbsolutePath().toString().replace("'", "''") + "') c JOIN CSVREAD('"
                    + hierarchy.toAbsolutePath().toString().replace("'", "''") + "') h ON c.code_module = h.code_module")) {
                rs.next();
                assertEquals(7, rs.getInt(1));
            }
        }
    }
}
