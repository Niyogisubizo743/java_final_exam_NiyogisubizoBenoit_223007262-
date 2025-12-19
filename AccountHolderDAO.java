package dataaccess;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class AccountHolderDAO {

    public boolean createAccountHolder(String username, String passwordHash, String email, String fullName, String role) {
        String sql = "INSERT INTO AccountHolder (Username, PasswordHash, Email, FullName, Role) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash); 
            pstmt.setString(3, email);
            pstmt.setString(4, fullName);
            pstmt.setString(5, role);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating AccountHolder: " + e.getMessage());
           
            if (e.getSQLState().equals("23000") && e.getErrorCode() == 1062) {
                System.err.println("Username or Email already exists.");
            }
            return false;
        }
    }
    
    
    public ResultSet getAccountHolderByID(int id) {
        
        String sql = "SELECT AccountHolderID, Username, Email, FullName, Role FROM AccountHolder WHERE AccountHolderID = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error reading AccountHolder: " + e.getMessage());
            DBConnection.closeConnection(conn); 
            return null;
        }
    }
    
 
    public boolean updateAccountHolderRole(int id, String newRole) {
        String sql = "UPDATE AccountHolder SET Role = ? WHERE AccountHolderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newRole);
            pstmt.setInt(2, id);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating AccountHolder role: " + e.getMessage());
            return false;
        }
    }
    
   
    public boolean deleteAccountHolder(int id) {
       
        String sql = "DELETE FROM AccountHolder WHERE AccountHolderID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting AccountHolder (ID: " + id + "): " + e.getMessage());
            
            System.err.println("ACTION REQUIRED: Must delete all associated Accounts, Loans, and Cards first.");
            return false;
        }
    }
}