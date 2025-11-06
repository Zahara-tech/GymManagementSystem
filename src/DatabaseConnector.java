import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {

    // 1. Set your database name
    private static final String DB_NAME = "gym_db";
    
    // 2. Set the connection URL (port 3306 is default for MySQL)
    // --- THIS LINE IS UPDATED ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gym_db";
    
    // 3. Set the username and password you created
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    public static Connection connect() {
        Connection conn = null;
        try {
            // Load the MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Connect using your new URL, User, and Password
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/gym_db", "root", "root");
            
        } catch (ClassNotFoundException e) {
            System.err.println("CRITICAL ERROR: MySQL JDBC Driver not found!");
            System.err.println("Please add the 'mysql-connector-j.jar' to your project's build path.");
        } catch (SQLException e) {
            System.err.println("Connection Failed! Check your MySQL server status and credentials.");
            e.printStackTrace();
        }
        return conn; // Will be null if connection failed
    }
}