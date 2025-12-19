package services;

import dataaccess.AccountDAO;
import dataaccess.TransactionDAO;
import database.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;
import dataaccess.Account; // Assuming we use the Account class from AccountDAO
import dataaccess.Transaction; // Assuming we use the Transaction class from TransactionDAO

public class TransactionService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public TransactionService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
    }
    
    public TransactionService(AccountDAO accountDAO2, TransactionDAO transactionDAO2) {
		// TODO Auto-generated constructor stub
	}

	/**
     * Executes a financial transfer between two accounts.
     * This method requires Atomicity (all or nothing) and uses a JDBC transaction.
     * * @param fromAccountID The ID of the account to debit.
     * @param toAccountID The ID of the account to credit.
     * @param amount The amount to transfer.
     * @return true if the transfer was successful, false otherwise.
     */
    public boolean performTransfer(int fromAccountID, int toAccountID, double amount) {
        if (amount <= 0) return false;

        Connection conn = null;
        try {
            // 1. Get connection and disable auto-commit
            conn = DBConnection.getConnection();
            if (conn == null) return false;
            conn.setAutoCommit(false); 

            // --- Step 2: Debit the sender's account ---
            
            // In a real scenario, you'd fetch the current balance first to check for sufficient funds.
            // For simplicity, we'll assume a method exists to get the current account object.
            // Account fromAccount = accountDAO.getAccount(fromAccountID); 
            // if (fromAccount.getBalance() < amount) { throw new InsufficientFundsException(); }
            
            // Assume the DAO method can handle the balance change (or use a dedicated method in DAO)
            // For demonstration, we'll use a placeholder for balance update logic within the TransactionService.
            double newFromBalance = 5000.00; // Placeholder value
            boolean debitSuccess = accountDAO.updateAccountBalance(fromAccountID, newFromBalance - amount); // Must use a version that accepts a connection!
            
            if (!debitSuccess) {
                throw new SQLException("Failed to debit sender account.");
            }

            // --- Step 3: Record the debit transaction ---
            String debitOrder = "TRSF_OUT_" + System.currentTimeMillis();
            Transaction debitTx = new Transaction(fromAccountID, amount, "Completed", debitOrder);
            boolean debitTxSuccess = transactionDAO.createTransaction(conn, debitTx);

            if (!debitTxSuccess) {
                throw new SQLException("Failed to record debit transaction.");
            }

            // --- Step 4: Credit the receiver's account ---
            double newToBalance = 1000.00; // Placeholder value
            boolean creditSuccess = accountDAO.updateAccountBalance(toAccountID, newToBalance + amount); // Must use a version that accepts a connection!
            
            if (!creditSuccess) {
                throw new SQLException("Failed to credit receiver account.");
            }

            // --- Step 5: Record the credit transaction ---
            String creditOrder = "TRSF_IN_" + System.currentTimeMillis();
            Transaction creditTx = new Transaction(toAccountID, amount, "Completed", creditOrder);
            boolean creditTxSuccess = transactionDAO.createTransaction(conn, creditTx);
            
            if (!creditTxSuccess) {
                throw new SQLException("Failed to record credit transaction.");
            }

            // --- Step 6: COMMIT the changes if all steps succeeded ---
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed: " + e.getMessage());
            // --- Step 7: ROLLBACK if any step failed ---
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("Transaction successfully rolled back.");
                } catch (SQLException rollbackEx) {
                    System.err.println("Rollback failed: " + rollbackEx.getMessage());
                }
            }
            return false;
        } finally {
            // --- Step 8: Close connection and restore auto-commit ---
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.err.println("Error closing connection: " + closeEx.getMessage());
                }
            }
        }
    }

	public boolean performWithdrawal(int accountToDebit, double amount) {
		// TODO Auto-generated method stub
		return false;
	}
}