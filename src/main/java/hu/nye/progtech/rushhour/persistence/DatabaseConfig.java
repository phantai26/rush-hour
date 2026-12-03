package hu.nye.progtech.rushhour.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Properties;

/**
 * Database connection settings. They are read from {@code application.properties}
 * in the resources, so the url and the credentials are not hard-coded in the code.
 *
 * @param url      JDBC url, e.g. {@code jdbc:h2:./rushhour-db}
 * @param user     database user
 * @param password database password
 */
public record DatabaseConfig(String url, String user, String password) {

    /** The default settings file on the classpath. */
    public static final String DEFAULT_RESOURCE = "/application.properties";

    /** Validates the fields. */
    public DatabaseConfig {
        Objects.requireNonNull(url, "url");
        Objects.requireNonNull(user, "user");
        Objects.requireNonNull(password, "password");
    }

    /** Reads the default {@code application.properties}. */
    public static DatabaseConfig load() {
        return load(DEFAULT_RESOURCE);
    }

    /**
     * Reads the settings from a properties file on the classpath.
     *
     * @param resource path of the file, e.g. {@code /application.properties}
     * @return the settings
     * @throws IllegalStateException if the file or the {@code db.url} key is missing
     */
    public static DatabaseConfig load(String resource) {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Missing settings file " + resource);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource, e);
        }
        String url = properties.getProperty("db.url");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Missing db.url in " + resource);
        }
        String user = properties.getProperty("db.user", "");
        String password = properties.getProperty("db.password", "");
        return new DatabaseConfig(url, user, password);
    }

    /** Opens a new connection; the caller must close it (try-with-resources). */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Never print the password (e.g. into the log). */
    @Override
    public String toString() {
        return "DatabaseConfig[url=" + url + ", user=" + user + ", password=***]";
    }
}
