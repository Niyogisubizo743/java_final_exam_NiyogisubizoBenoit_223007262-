package dataaccess;

import java.sql.Timestamp;


public class AccountDAO {

    private int accountID;
    private int accountHolderID;
    private String accountType;
    private double balance;
    private String status;
    private Timestamp createdAt;

  
    public AccountDAO(
        int accountID, 
        int accountHolderID, 
        String accountType, 
        double balance, 
        String status, 
        Timestamp createdAt) 
    {
        this.accountID = accountID;
        this.accountHolderID = accountHolderID;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

   
    public int getAccountID() { return accountID; }
    public int getAccountHolderID() { return accountHolderID; }
    public String getAccountType() { return accountType; }
    public double getBalance() { return balance; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    

}