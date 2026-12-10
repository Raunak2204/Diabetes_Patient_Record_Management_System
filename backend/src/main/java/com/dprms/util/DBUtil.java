package com.dprms.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central database connection utility reading credentials from environment
 * variables (DB_URL, DB_USERNAME, DB_PASSWORD) with fallback to db.properties.
 */
public final class DBUtil {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static String url;
    private static String username;
    private static String password;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
            String driver = props.getProperty("db.driver", DEFAULT_DRIVER);
            url = resolveConfig("DB_URL", props, "db.url");
            username = resolveConfig("DB_USERNAME", props, "db.username");
            password = resolveConfig("DB_PASSWORD", props, "db.password");
            if (url == null || username == null || password == null) {
                throw new IllegalStateException(
                        "Missing database configuration: set DB_URL, DB_USERNAME, DB_PASSWORD or provide "
                                + PROPERTIES_FILE + " on the classpath.");
            }
            Class.forName(driver);
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Failed to initialize database configuration: " + e.getMessage());
        }
    }

    private DBUtil() {
    }

    private static String resolveConfig(String envKey, Properties props, String propKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return props.getProperty(propKey);
    }

    /**
     * Opens and returns a new JDBC connection to the configured MySQL database.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
