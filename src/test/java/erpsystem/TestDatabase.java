package erpsystem;

import erpsystem.database.Database;
import erpsystem.security.LoginService;
import erpsystem.security.UserSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Gives every test a fresh copy of database/schema.sql and sample_data.sql.
 *
 * Tests use an in-memory database, so nothing needs to be installed. To run them on a real
 * MySQL server, add these to the mvn command (every table in that database is deleted first):
 *   -Dtest.db.url=jdbc:mysql://localhost:3306/erp_test -Dtest.db.user=... -Dtest.db.password=...
 */
public abstract class TestDatabase {
    private static final String IN_MEMORY = "jdbc:h2:mem:erp;MODE=MySQL;DATABASE_TO_LOWER=TRUE;"
            + "CASE_INSENSITIVE_IDENTIFIERS=TRUE;IGNORECASE=TRUE;NON_KEYWORDS=DAY,YEAR;DB_CLOSE_DELAY=-1";
    private static final String[] TABLES = {"grades", "enrollments", "courses_schedule", "courses",
            "students", "faculty", "maintenance_settings", "users_auth"};

    @BeforeEach
    void freshDatabase() throws Exception {
        String url = System.getProperty("test.db.url", IN_MEMORY);
        if (url.startsWith("jdbc:mysql") && !url.split("\\?")[0].endsWith("_test")) {
            throw new IllegalStateException("The test database name must end in _test, because it gets wiped.");
        }
        System.setProperty("db.url", url);
        System.setProperty("db.user", System.getProperty("test.db.user", "sa"));
        System.setProperty("db.password", System.getProperty("test.db.password", ""));

        UserSession.clear();
        try (Connection conn = Database.getConnection(); Statement statement = conn.createStatement()) {
            for (String table : TABLES) {
                statement.execute("DROP TABLE IF EXISTS " + table);
            }
            runScript(statement, "schema.sql");
            runScript(statement, "sample_data.sql");
        }
    }

    @AfterEach
    void endSession() {
        UserSession.clear();
    }

    private static void runScript(Statement statement, String fileName) throws Exception {
        String script = Files.readString(Path.of("database", fileName)).replaceAll("(?m)^\\s*--.*$", "");
        for (String sql : script.split(";")) {
            // The tests choose their own database.
            if (!sql.isBlank() && !sql.strip().startsWith("CREATE DATABASE") && !sql.strip().startsWith("USE ")) {
                statement.execute(sql);
            }
        }
    }

    // ---------- Helpers ----------

    protected static void loginAdmin() throws Exception {
        LoginService.login("admin1", "admin123");
    }

    protected static void loginFaculty(int number) throws Exception {
        LoginService.login("faculty" + number, "faculty123");
    }

    protected static void loginStudent(int number) throws Exception {
        LoginService.login("student" + number, "student123");
    }

    protected static void sql(String sql, Object... values) throws Exception {
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, sql, values);
        }
    }

    /** Reads one number, such as a COUNT(*). */
    protected static int number(String sql, Object... values) throws Exception {
        try (Connection conn = Database.getConnection()) {
            return Database.query(conn, rs -> rs.getInt(1), sql, values).get(0);
        }
    }

    protected static String value(String sql, Object... values) throws Exception {
        try (Connection conn = Database.getConnection()) {
            return Database.query(conn, rs -> rs.getString(1), sql, values).get(0);
        }
    }

    protected interface Step {
        void run() throws Exception;
    }

    /** Checks that the step is refused with a message containing this text. */
    protected static void assertRefused(String expected, Step step) {
        String message = assertThrows(AppException.class, step::run).getMessage();
        assertEquals(true, message.contains(expected), "Message was: " + message);
    }
}
