package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Centralized JDBC connection provider for SmartWaste.
 *
 * <p>Connection settings are loaded once from {@code database.properties}
 * on the classpath. Callers are responsible for closing the returned
 * {@link Connection} (try-with-resources is recommended).</p>
 */
public final class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String CONFIG_FILE = "database.properties";

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Configuration file not found on classpath: " + CONFIG_FILE);
            }
            props.load(in);

            String driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            // Explicitly load the driver so DriverManager can resolve the URL.
            Class.forName(driver);

            URL = props.getProperty("db.url");
            USERNAME = props.getProperty("db.username");
            PASSWORD = props.getProperty("db.password");

            if (URL == null || USERNAME == null) {
                throw new IllegalStateException(
                        "db.url and db.username must be set in " + CONFIG_FILE);
            }
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Failed to read " + CONFIG_FILE, ex);
            throw new ExceptionInInitializerError(ex);
        } catch (ClassNotFoundException ex) {
            LOGGER.log(Level.SEVERE, "JDBC driver class not found. "
                    + "Add the MySQL connector JAR to web/WEB-INF/lib.", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    private DatabaseConnection() {
        // Prevent instantiation.
    }

    /**
     * Opens a new database connection.
     *
     * @return an open JDBC {@link Connection}
     * @throws SQLException if a connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
