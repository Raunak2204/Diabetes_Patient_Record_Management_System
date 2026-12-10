package com.dprms.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Central database connection utility backed by a HikariCP connection pool.
 * Reads credentials from environment variables (DB_URL, DB_USERNAME, DB_PASSWORD)
 * with fallback to db.properties.
 */
public final class DBUtil {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final HikariDataSource DATA_SOURCE;

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
            String driver = props.getProperty("db.driver", DEFAULT_DRIVER);
            String url = resolveConfig("DB_URL", props, "db.url");
            String username = resolveConfig("DB_USERNAME", props, "db.username");
            String password = resolveConfig("DB_PASSWORD", props, "db.password");
            if (url == null || username == null || password == null) {
                throw new IllegalStateException(
                        "Missing database configuration: set DB_URL, DB_USERNAME, DB_PASSWORD or provide "
                                + PROPERTIES_FILE + " on the classpath.");
            }

            HikariConfig config = new HikariConfig();
            config.setPoolName("DPRMS-HikariPool");
            config.setDriverClassName(driver);
            config.setJdbcUrl(url);
            config.setUsername(username);
            config.setPassword(password);

            // Sized for Aiven & Render free-tier limits
            config.setMaximumPoolSize(5);
            config.setMinimumIdle(2);

            // Recycle connections proactively to avoid stale/dropped Aiven connections
            config.setMaxLifetime(600_000L);        // 10 minutes
            config.setIdleTimeout(300_000L);        // 5 minutes
            config.setKeepaliveTime(120_000L);      // 2 minutes
            config.setConnectionTimeout(20_000L);   // 20 seconds
            config.setValidationTimeout(5_000L);    // 5 seconds
            config.setInitializationFailTimeout(-1L);

            // MySQL JDBC PreparedStatement & socket timeout tuning
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("connectTimeout", "10000");
            config.addDataSourceProperty("socketTimeout", "30000");

            DATA_SOURCE = new HikariDataSource(config);
            Runtime.getRuntime().addShutdownHook(new Thread(DBUtil::closePool, "dprms-hikari-shutdown"));
        } catch (IOException e) {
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
     * Borrows and returns a pooled JDBC connection to the configured MySQL database.
     * Callers must close the connection (via try-with-resources) to return it to the pool.
     */
    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    /**
     * Closes the HikariCP pool cleanly on application shutdown.
     */
    public static void closePool() {
        if (!DATA_SOURCE.isClosed()) {
            DATA_SOURCE.close();
        }
    }
}
