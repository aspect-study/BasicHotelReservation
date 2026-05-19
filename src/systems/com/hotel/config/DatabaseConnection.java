package systems.com.hotel.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Pre, eto yung mga details para maconnect sa database natin
    // Nasa localhost lang siya kasi development environment pa
	private static final String url = "jdbc:mysql://localhost:3307/hotel_db?allowPublicKeyRetrieval=true&serverTimezone=UTC&useSSL=false";;
    
    // Default credentials lang muna guys
    private static final String user = "root";
    private static final String pw = "root";
    
    // Dito natin store yung connection para di na paulit-ulit mag-connect
    private static Connection connection = null;
    
    // Kuha tayo ng connection. Parang pagtawag mo sa tropa mo para tumambay
    public static Connection getConnection() throws SQLException {
        try {
            // Check muna kung wala pang connection or naputol na
            if (connection == null || connection.isClosed()) {
                // Load muna yung driver, important 'to!
                Class.forName("com.mysql.cj.jdbc.Driver");
                // Sige connect na tayo sa DB using yung credentials natin
                connection = DriverManager.getConnection(url, user, pw);
            }
        } catch (ClassNotFoundException e) {
            // Ay sus, di makita yung driver! Baka di mo pa na-install yung MySQL connector
            throw new SQLException("Database driver not found: " + e.getMessage());
        }
        return connection;
    }
    
    // Cleanup time!
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                // Ay may problem sa pag-close! Log na lang natin para aware tayo
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    // Check lang kung connected pa tayo, parang seen zone ba ganon
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
