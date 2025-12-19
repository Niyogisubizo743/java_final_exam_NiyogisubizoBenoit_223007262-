package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class DBConnection {

   
    private static final String URL = "jdbc:mysql://localhost:3306/FinanceManagementSystem";
    private static final String USER = "root"; 
    private static final String PASSWORD = "newpassword"; 

    
    public static Connection getConnection() {
        Connection conn = null;
        try {
         
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
            
        } catch (ClassNotFoundException e) {
            System.err.println("ERROR: MySQL JDBC Driver not found. Check your classpath.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("ERROR: Failed to connect to the database. Check credentials and server status.");
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Message: " + e.getMessage());
            return null;
        }
    }

    
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
              
            } catch (SQLException e) {
                System.err.println("ERROR: Failed to close the database connection.");
                e.printStackTrace();
            }
        }
    }
}