package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reusable JDBC connection helper for Microsoft SQL Server.
 *
 * Configuration (environment variables):
 *   DB_URL      - full JDBC URL (optional)
 *   DB_USER     - database username
 *   DB_PASSWORD - database password
 *
 * Example:
 *   export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=LostAndFoundDB;encrypt=true;trustServerCertificate=true;"
 *   export DB_USER="sa"
 *   export DB_PASSWORD="YourPassword123"
 */
public class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:sqlserver://localhost:1433;databaseName=LostAndFoundDB;encrypt=true;trustServerCertificate=true;";

    private DBConnection() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {
        String url = getEnvOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (user == null || user.trim().isEmpty()) {
            throw new SQLException("DB_USER environment variable is not set.");
        }
        if (password == null) {
            throw new SQLException("DB_PASSWORD environment variable is not set.");
        }

        try {
            // Optional for modern JDBC drivers, but safe when JAR is on classpath.
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "SQL Server JDBC driver not found. Add mssql-jdbc.jar to the classpath.", e);
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String getEnvOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }
}
