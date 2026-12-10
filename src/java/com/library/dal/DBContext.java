package com.library.dal;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBContext {

    private static final Logger LOGGER = Logger.getLogger(DBContext.class.getName());

    private static final String DEFAULT_SERVER = "localhost";
    private static final String DEFAULT_PORT = "1433";
    private static final String DEFAULT_DB_NAME = "LibraryDB";
    private static final String DEFAULT_USERNAME = "sa";
    private static final String DEFAULT_PASSWORD = "Bboytqa1@";
    private static final String DEFAULT_ENCRYPT = "true";
    private static final String DEFAULT_TRUST_CERT = "true";

    private static final Properties FILE_PROPS = loadProperties();

    private static Properties loadProperties() {
        Properties props = new Properties();
        loadFromClasspath(props, "db.properties");
        loadFromClasspath(props, "db.local.properties");
        return props;
    }

    private static void loadFromClasspath(Properties props, String resourceName) {
        try (InputStream is = DBContext.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (is != null) {
                props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Khong the doc file cau hinh " + resourceName, e);
        }
    }

    private static String getConfig(String key, String defaultValue) {
        String envVal = System.getenv(key);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.trim().isEmpty()) {
            return sysVal.trim();
        }
        String fileVal = FILE_PROPS.getProperty(key);
        if (fileVal != null && !fileVal.trim().isEmpty()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public static String buildJdbcUrl() {
        String customUrl = getConfig("DB_URL", "");
        if (!customUrl.isEmpty()) {
            return customUrl;
        }

        String server = getConfig("DB_SERVER", DEFAULT_SERVER);
        String port = getConfig("DB_PORT", DEFAULT_PORT);
        String instance = getConfig("DB_INSTANCE", "");
        String dbName = getConfig("DB_NAME", DEFAULT_DB_NAME);
        String encrypt = getConfig("DB_ENCRYPT", DEFAULT_ENCRYPT);
        String trustCert = getConfig("DB_TRUST_CERT", DEFAULT_TRUST_CERT);

        StringBuilder url = new StringBuilder("jdbc:sqlserver://").append(server);
        if (!instance.isEmpty() && !server.contains("\\") && !server.contains(":")) {
            url.append(";instanceName=").append(instance);
        } else if (!server.contains("\\") && !server.contains(":") && !port.isEmpty()) {
            url.append(":").append(port);
        }

        url.append(";databaseName=").append(dbName)
                .append(";encrypt=").append(encrypt)
                .append(";trustServerCertificate=").append(trustCert);
        return url.toString();
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Khong tim thay SQLServerDriver", e);
            throw new SQLException("Missing SQLServerDriver", e);
        }
        String url = buildJdbcUrl();
        String username = getConfig("DB_USERNAME", DEFAULT_USERNAME);
        String password = getConfig("DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, username, password);
    }
}

