package dataaccess;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class TransactionDAO {
    
  
    public boolean createTransaction(Connection conn, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transaction (AccountID, OrderNumber, Status, TotalAmount, PaymentMethod, Notes, Date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transaction.getAccountID());
            pstmt.setString(2, transaction.getOrderNumber());
            pstmt.setString(3, transaction.getStatus());
            pstmt.setDouble(4, transaction.getTotalAmount());
            pstmt.setString(5, transaction.getPaymentMethod());
            pstmt.setString(6, transaction.getNotes());
            pstmt.setTimestamp(7, new Timestamp(System.currentTimeMillis())); 
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
   
    public boolean createTransaction(Transaction transaction) {
        String sql = "INSERT INTO transaction (AccountID, OrderNumber, Status, TotalAmount, PaymentMethod, Notes, Date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, transaction.getAccountID());
            pstmt.setString(2, transaction.getOrderNumber());
            pstmt.setString(3, transaction.getStatus());
            pstmt.setDouble(4, transaction.getTotalAmount());
            pstmt.setString(5, transaction.getPaymentMethod());
            pstmt.setString(6, transaction.getNotes());
            pstmt.setTimestamp(7, new Timestamp(System.currentTimeMillis()));
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
            return false;
        }
    }

   
    
 
    
    public List<Transaction> getTransactionsByAccount(int accountID) {
        List<Transaction> transactions = new ArrayList<>();
        
        String sql = "SELECT TransactionID, AccountID, OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes " +
                     "FROM transaction WHERE AccountID = ? ORDER BY Date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountID);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction(
                        rs.getInt("TransactionID"),
                        rs.getInt("AccountID"),
                        rs.getString("OrderNumber"),
                        rs.getTimestamp("Date"),
                        rs.getString("Status"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("PaymentMethod"),
                        rs.getString("Notes")
                    );
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transactions: " + e.getMessage());
        }
        return transactions;
    }
    
   
     
    public List<Transaction> getTransactionsByAccountPaginated(int accountID, int limit, int offset) {
        List<Transaction> transactions = new ArrayList<>();
        
        String sql = "SELECT TransactionID, AccountID, OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes " +
                     "FROM transaction WHERE AccountID = ? ORDER BY Date DESC LIMIT ? OFFSET ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountID);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction transaction = new Transaction(
                        rs.getInt("TransactionID"),
                        rs.getInt("AccountID"),
                        rs.getString("OrderNumber"),
                        rs.getTimestamp("Date"),
                        rs.getString("Status"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("PaymentMethod"),
                        rs.getString("Notes")
                    );
                    transactions.add(transaction);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving paginated transactions: " + e.getMessage());
        }
        return transactions;
    }
    
    
    public Transaction getTransactionById(int transactionId) {
        String sql = "SELECT TransactionID, AccountID, OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes " +
                     "FROM transaction WHERE TransactionID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, transactionId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Transaction(
                        rs.getInt("TransactionID"),
                        rs.getInt("AccountID"),
                        rs.getString("OrderNumber"),
                        rs.getTimestamp("Date"),
                        rs.getString("Status"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("PaymentMethod"),
                        rs.getString("Notes")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transaction by ID: " + e.getMessage());
        }
        return null;
    }
    
    
    public Transaction getTransactionByOrderNumber(String orderNumber) {
        String sql = "SELECT TransactionID, AccountID, OrderNumber, Date, Status, TotalAmount, PaymentMethod, Notes " +
                     "FROM transaction WHERE OrderNumber = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, orderNumber);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Transaction(
                        rs.getInt("TransactionID"),
                        rs.getInt("AccountID"),
                        rs.getString("OrderNumber"),
                        rs.getTimestamp("Date"),
                        rs.getString("Status"),
                        rs.getDouble("TotalAmount"),
                        rs.getString("PaymentMethod"),
                        rs.getString("Notes")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transaction by order number: " + e.getMessage());
        }
        return null;
    }

       
  
    public boolean updateTransactionStatus(int transactionId, String newStatus) {
        String sql = "UPDATE transaction SET Status = ? WHERE TransactionID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating transaction status: " + e.getMessage());
            return false;
        }
    }
    
    
    public boolean updateTransaction(int transactionId, String newStatus, String notes) {
        String sql = "UPDATE transaction SET Status = ?, Notes = ? WHERE TransactionID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newStatus);
            pstmt.setString(2, notes);
            pstmt.setInt(3, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating transaction: " + e.getMessage());
            return false;
        }
    }

      
  
    public boolean deleteTransaction(int transactionId) {
        String sql = "DELETE FROM transaction WHERE TransactionID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, transactionId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting transaction: " + e.getMessage());
            return false;
        }
    }
    
   public double getAccountBalanceBetweenDates(int accountId, Timestamp startDate, Timestamp endDate) {
        String sql = "SELECT COALESCE(SUM(TotalAmount), 0) as total FROM transaction " +
                     "WHERE AccountID = ? AND Date BETWEEN ? AND ? AND Status = 'Completed'";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountId);
            pstmt.setTimestamp(2, startDate);
            pstmt.setTimestamp(3, endDate);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calculating account balance: " + e.getMessage());
        }
        return 0.0;
    }
    
    public TransactionStatistics getTransactionStatistics(int accountId) {
        String sql = "SELECT " +
                     "COUNT(*) as totalCount, " +
                     "SUM(CASE WHEN Status = 'Completed' THEN 1 ELSE 0 END) as completedCount, " +
                     "SUM(CASE WHEN Status = 'Pending' THEN 1 ELSE 0 END) as pendingCount, " +
                     "SUM(CASE WHEN Status = 'Failed' THEN 1 ELSE 0 END) as failedCount, " +
                     "COALESCE(SUM(CASE WHEN Status = 'Completed' THEN TotalAmount ELSE 0 END), 0) as totalAmount " +
                     "FROM transaction WHERE AccountID = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, accountId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new TransactionStatistics(
                        rs.getInt("totalCount"),
                        rs.getInt("completedCount"),
                        rs.getInt("pendingCount"),
                        rs.getInt("failedCount"),
                        rs.getDouble("totalAmount")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transaction statistics: " + e.getMessage());
        }
        return new TransactionStatistics(0, 0, 0, 0, 0.0);
    }
}

class Transaction {
    private int transactionID;
    private int accountID;
    private String orderNumber;
    private Timestamp date;
    private String status;
    private double totalAmount;
    private String paymentMethod;
    private String notes;

    public Transaction(int transactionID, int accountID, String orderNumber, Timestamp date, 
                      String status, double totalAmount, String paymentMethod, String notes) {
        this.transactionID = transactionID;
        this.accountID = accountID;
        this.orderNumber = orderNumber;
        this.date = date;
        this.status = status;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
    }
    
    public Transaction(int accountID, String orderNumber, String status, double totalAmount, 
                      String paymentMethod, String notes) {
        this.accountID = accountID;
        this.orderNumber = orderNumber;
        this.status = status;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.date = new Timestamp(System.currentTimeMillis());
    }

    public int getTransactionID() { return transactionID; }
    public int getAccountID() { return accountID; }
    public String getOrderNumber() { return orderNumber; }
    public Timestamp getDate() { return date; }
    public String getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getNotes() { return notes; }
    
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public boolean isDeposit() {
        return totalAmount > 0;
    }
    
    public boolean isWithdrawal() {
        return totalAmount < 0;
    }
    
    public boolean isCompleted() {
        return "Completed".equalsIgnoreCase(status);
    }
    
    public String getFormattedAmount() {
        return String.format("%s$%.2f", isWithdrawal() ? "-" : "", Math.abs(totalAmount));
    }
    
    public String toString() {
        return String.format("Transaction{id=%d, account=%d, amount=%s, status='%s', date=%s}", 
            transactionID, accountID, getFormattedAmount(), status, date);
    }
}

class TransactionStatistics {
    private int totalCount;
    private int completedCount;
    private int pendingCount;
    private int failedCount;
    private double totalAmount;
    
    public TransactionStatistics(int totalCount, int completedCount, int pendingCount, 
                                int failedCount, double totalAmount) {
        this.totalCount = totalCount;
        this.completedCount = completedCount;
        this.pendingCount = pendingCount;
        this.failedCount = failedCount;
        this.totalAmount = totalAmount;
    }
    
    public int getTotalCount() { return totalCount; }
    public int getCompletedCount() { return completedCount; }
    public int getPendingCount() { return pendingCount; }
    public int getFailedCount() { return failedCount; }
    public double getTotalAmount() { return totalAmount; }
    public double getSuccessRate() { 
        return totalCount > 0 ? (double) completedCount / totalCount * 100 : 0; 
    }
    
    public String toString() {
        return String.format(
            "TransactionStatistics{total=%d, completed=%d, pending=%d, failed=%d, successRate=%.1f%%, totalAmount=$%.2f}",
            totalCount, completedCount, pendingCount, failedCount, getSuccessRate(), totalAmount
        );
    }
}