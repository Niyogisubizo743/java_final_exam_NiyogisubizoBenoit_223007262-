package dataaccess;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


class Transaction {
    int transactionID;
    int accountID;
    String orderNumber;
    double totalAmount;
    String status; 
    
   
    public Transaction(int accountID, double totalAmount, String status, String orderNumber) {
        this.accountID = accountID;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderNumber = orderNumber;
    }
    
    public int getAccountID() { return accountID; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public String getOrderNumber() { return orderNumber; }
    
   public List<Transaction> getTransactionsByAccount(int accountID) {
        List<Transaction> transactions = new ArrayList<>();
        
        String sql = "SELECT AccountID, TotalAmount, Status, OrderNumber FROM Transaction WHERE AccountID = ? ORDER BY Date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction(
                        rs.getInt("AccountID"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("Status"),
                        rs.getString("OrderNumber")
                    );
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transactions: " + e.getMessage());
        }
        return transactions;
    }
    
   
}