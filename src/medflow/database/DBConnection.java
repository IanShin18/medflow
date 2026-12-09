package medflow.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens the connection to the shared MySQL server.
 *
 * The login details are NOT stored in the code. They are read from a file named
 * db.properties (next to where you run the app) or from environment variables:
 *   MEDFLOW_DB_HOST, MEDFLOW_DB_PORT, MEDFLOW_DB_NAME, MEDFLOW_DB_USER, MEDFLOW_DB_PASSWORD
 * Copy db.properties.example to db.properties and fill it in.
 */
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        Properties p = loadProperties();

        String host = get(p, "db.host", "MEDFLOW_DB_HOST", null);
        String port = get(p, "db.port", "MEDFLOW_DB_PORT", "3306");
        String database = get(p, "db.name", "MEDFLOW_DB_NAME", "medflow");
        String user = get(p, "db.user", "MEDFLOW_DB_USER", "root");
        String password = get(p, "db.password", "MEDFLOW_DB_PASSWORD", null);

        if (host == null || password == null) {
            throw new SQLException("Database is not configured. Copy db.properties.example to "
                    + "db.properties and fill in your MySQL host and password.");
        }

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Manila";

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException ignored) {
            // no file: fall back to environment variables
        }
        return p;
    }

    private static String get(Properties p, String key, String envName, String fallback) {
        String value = p.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(envName);
        }
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
