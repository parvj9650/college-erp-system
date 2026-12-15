package erpsystem.database;

import erpsystem.AppException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Database settings. They are never written in the code. Each one is looked up in a
 * Java system property (db.url), then an environment variable (ERP_DB_URL), then
 * config.properties in the folder the app is started from.
 */
record AppConfig(String url, String user, String password) {
    private static final Path FILE = Path.of("config.properties");

    static AppConfig load() throws AppException {
        Properties file = new Properties();
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                file.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                throw new AppException("config.properties could not be read.");
            }
        }
        return new AppConfig(
                setting(file, "db.url", "ERP_DB_URL"),
                setting(file, "db.user", "ERP_DB_USER"),
                setting(file, "db.password", "ERP_DB_PASSWORD"));
    }

    private static String setting(Properties file, String key, String variable) throws AppException {
        String value = System.getProperty(key);
        if (value == null) {
            value = System.getenv(variable);
        }
        if (value == null) {
            value = file.getProperty(key);
        }
        if (value == null) {
            throw new AppException("Database settings are missing (" + key + "). "
                    + "Copy config.example.properties to config.properties and fill it in.");
        }
        return value.trim();
    }

    /** Leaves the password out, so it cannot end up in a log by accident. */
    @Override
    public String toString() {
        return "AppConfig[url=" + url + ", user=" + user + "]";
    }
}
