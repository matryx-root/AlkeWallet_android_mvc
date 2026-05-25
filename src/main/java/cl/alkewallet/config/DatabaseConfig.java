package cl.alkewallet.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConfig {
    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/WalletRepository"
                    + "?useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Santiago";
    private static final String DEFAULT_USER = "wallet_app";
    private static final String DEFAULT_PASSWORD = "wallet_app_2026";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(url(), username(), password());
    }

    public static String url() {
        return read("alkewallet.db.url", "ALKEWALLET_DB_URL", DEFAULT_URL);
    }

    public static String username() {
        return read("alkewallet.db.user", "ALKEWALLET_DB_USER", DEFAULT_USER);
    }

    public static String password() {
        return read("alkewallet.db.password", "ALKEWALLET_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    private static String read(String propertyName, String environmentName, String defaultValue) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        return defaultValue;
    }

    private static void loadDriver() {
        try {
            Class.forName(MYSQL_DRIVER);
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException("No se encontro el driver JDBC de MySQL.", error);
        }
    }
}
