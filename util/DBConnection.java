package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection.java
 * Singleton pattern – only ONE connection is opened for the whole app.
 * HOW TO USE:
 *   Connection con = DBConnection.getConnection();
 */
public class DBConnection {

    // ── Change these to match YOUR Oracle installation ──────────────────
    private static final String URL      = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USERNAME = "Test";       // your Oracle user
    private static final String PASSWORD = "Test";       // your Oracle password
    // ────────────────────────────────────────────────────────────────────

    private static Connection connection = null;

    // Private constructor – nobody can call new DBConnection()
    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load the Oracle JDBC driver
                Class.forName("oracle.jdbc.driver.OracleDriver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("Database connected successfully!");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Oracle JDBC Driver not found!\n" +
                    "Make sure ojdbc14.jar is in your classpath.\n" +
                    "Original error: " + e.getMessage());
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}