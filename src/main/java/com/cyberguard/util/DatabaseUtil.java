package com.cyberguard.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages optional MySQL JDBC configuration and connection creation.
 * Falls back cleanly when MySQL is disabled or the JDBC driver JAR is absent.
 */
public final class DatabaseUtil {
    private static final Path CONFIG_PATH = Paths.get("config", "db.properties");
    private static volatile boolean enabled = false;
    private static volatile String url = "jdbc:mysql://localhost:3306/cyberguard_soc?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static volatile String username = "root";
    private static volatile String password = "";
    private static volatile String driverClass = "com.mysql.cj.jdbc.Driver";
    private static volatile String statusMessage = "MySQL disabled in config/db.properties (using File Persistence).";

    static {
        reloadConfig();
    }

    private DatabaseUtil() {
    }

    public static synchronized void reloadConfig() {
        if (!Files.exists(CONFIG_PATH)) {
            enabled = false;
            statusMessage = "config/db.properties not found; using File Persistence.";
            return;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            props.load(in);
            enabled = Boolean.parseBoolean(props.getProperty("db.enabled", "false").trim());
            url = props.getProperty("db.url", url).trim();
            username = props.getProperty("db.username", username).trim();
            password = props.getProperty("db.password", "");
            driverClass = props.getProperty("db.driver", driverClass).trim();
            if (!enabled) {
                statusMessage = "MySQL disabled in config/db.properties (using File Persistence).";
            }
        } catch (IOException e) {
            enabled = false;
            statusMessage = "Unable to read config/db.properties; using File Persistence.";
        }
    }

    public static boolean isConfiguredEnabled() {
        return enabled;
    }

    public static String getUrl() {
        return url;
    }

    public static String getStatusMessage() {
        return statusMessage;
    }

    /** Verifies whether the MySQL JDBC driver is on the classpath and a connection succeeds. */
    public static synchronized boolean isAvailable() {
        if (!enabled) {
            return false;
        }
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            statusMessage = "MySQL driver JAR missing (" + driverClass + "). Place mysql-connector-j in lib/ to enable JDBC.";
            return false;
        }
        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            boolean valid = conn.isValid(3);
            statusMessage = valid
                ? "Connected to MySQL JDBC (" + url + ")."
                : "MySQL connection validation failed; using File Persistence.";
            return valid;
        } catch (SQLException e) {
            statusMessage = "MySQL unreachable (" + e.getMessage() + "); using File Persistence.";
            return false;
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found on classpath: " + driverClass, e);
        }
        return DriverManager.getConnection(url, username, password);
    }
}
