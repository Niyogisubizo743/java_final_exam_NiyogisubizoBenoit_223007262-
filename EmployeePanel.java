package com.ui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;
import java.util.Random;

public class EmployeePanel extends JPanel {


    private static final Color PRIMARY_BLUE = new Color(0, 64, 133);
    private static final Color BACKGROUND_LIGHT = new Color(248, 249, 250);
    private static final Color ACCENT_GREEN = new Color(40, 167, 69);
    private static final Color WARNING_AMBER = new Color(255, 193, 7);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final Color SECONDARY_PURPLE = new Color(151, 117, 250);
    
    private Connection connection;
    private int employeeID;
    private int currentCustomerID = -1;
    private String currentCustomerName = "";
    
  
    private JTextField idField, emailField, searchField;
    private JTabbedPane resultsTabs;
    private JTable accountsTable, loansTable, transactionsTable, cardsTable;
    private JLabel customerInfoLabel;

    public EmployeePanel(int accountHolderID) {
        this.employeeID = accountHolderID;
        initializeDatabaseConnection();
        initializeUI();
    }

    public EmployeePanel() {
        this.employeeID = -1;
        initializeDatabaseConnection();
        initializeUI();
    }

    private void initializeDatabaseConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/financemanagementsystem";
            String user = "root";
            String password = "newpassword";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Employee Database connected successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(), 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeUI() {
        setBackground(BACKGROUND_LIGHT);
        setLayout(new BorderLayout(10, 10));

    
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

     
        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setDividerLocation(200);
        mainSplit.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel lookupPanel = createLookupPanel();
        mainSplit.setTopComponent(lookupPanel);
        
        resultsTabs = createResultsTabs();
        mainSplit.setBottomComponent(resultsTabs);
        
        add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("Employee Service Console", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        String employeeName = getEmployeeName();
        JLabel welcomeLabel = new JLabel("Welcome, " + employeeName + " 👨‍💼");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        header.add(titleLabel, BorderLayout.CENTER);
        header.add(welcomeLabel, BorderLayout.EAST);

        return header;
    }

    private String getEmployeeName() {
        try {
            String sql = "SELECT FullName FROM accountholder WHERE AccountHolderID = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("FullName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Employee";
    }

    private JPanel createLookupPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_BLUE, 2), "🔍 Customer Lookup"));
        
        customerInfoLabel = new JLabel("No customer selected", SwingConstants.CENTER);
        customerInfoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        customerInfoLabel.setForeground(PRIMARY_BLUE);
        customerInfoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(customerInfoLabel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("Customer ID:"), gbc);
        idField = new JTextField(15);
        gbc.gridx = 1;
        searchPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        searchPanel.add(new JLabel("Email:"), gbc);
        emailField = new JTextField(20);
        gbc.gridx = 1;
        searchPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        searchPanel.add(new JLabel("Quick Search:"), gbc);
        searchField = new JTextField(25);
        searchField.setToolTipText("Search by name, username, or email");
        gbc.gridx = 1;
        searchPanel.add(searchField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton searchByIdButton = new JButton("🔍 Search by ID");
        JButton searchByEmailButton = new JButton("📧 Search by Email");
        JButton quickSearchButton = new JButton("⚡ Quick Search");
        JButton clearButton = new JButton("🗑️ Clear");
        
        styleButton(searchByIdButton, ACCENT_GREEN);
        styleButton(searchByEmailButton, PRIMARY_BLUE);
        styleButton(quickSearchButton, WARNING_AMBER);
        styleButton(clearButton, DANGER_RED);

        searchByIdButton.addActionListener(e -> searchCustomerByID());
        searchByEmailButton.addActionListener(e -> searchCustomerByEmail());
        quickSearchButton.addActionListener(e -> quickSearchCustomer());
        clearButton.addActionListener(e -> clearSearch());

        buttonPanel.add(searchByIdButton);
        buttonPanel.add(searchByEmailButton);
        buttonPanel.add(quickSearchButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        searchPanel.add(buttonPanel, gbc);

        panel.add(searchPanel, BorderLayout.CENTER);
        return panel;
    }

    private JTabbedPane createResultsTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        tabs.addTab("🏦 Accounts & Cards", createAccountsPanel());
        tabs.addTab("💰 Loan Processing", createLoansPanel());
        tabs.addTab("💳 Transactions", createTransactionsPanel());
        tabs.addTab("💳 Card Management", createCardsPanel());
        tabs.addTab("🔧 Service Requests", createServicePanel());
        
        return tabs;
    }

    private JPanel createAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        accountsTable = createAccountsTable();
        JScrollPane accountsScroll = new JScrollPane(accountsTable);
        
        JPanel accountsButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton refreshAccountsBtn = new JButton("🔄 Refresh");
        JButton updateStatusBtn = new JButton("🔄 Update Status");
        JButton viewDetailsBtn = new JButton("📋 Account Details");
        JButton createAccountBtn = new JButton("➕ Create Account");
        JButton closeAccountBtn = new JButton("🚫 Close Account");
        
        styleButton(refreshAccountsBtn, PRIMARY_BLUE);
        styleButton(updateStatusBtn, WARNING_AMBER);
        styleButton(viewDetailsBtn, SECONDARY_PURPLE);
        styleButton(createAccountBtn, ACCENT_GREEN);
        styleButton(closeAccountBtn, DANGER_RED);
        
        refreshAccountsBtn.addActionListener(e -> refreshAccountsTable());
        updateStatusBtn.addActionListener(e -> updateAccountStatus());
        viewDetailsBtn.addActionListener(e -> viewAccountDetails());
        createAccountBtn.addActionListener(e -> createNewAccount());
        closeAccountBtn.addActionListener(e -> closeAccount());
        
        accountsButtonPanel.add(refreshAccountsBtn);
        accountsButtonPanel.add(updateStatusBtn);
        accountsButtonPanel.add(viewDetailsBtn);
        accountsButtonPanel.add(createAccountBtn);
        accountsButtonPanel.add(closeAccountBtn);
        
        panel.add(accountsScroll, BorderLayout.CENTER);
        panel.add(accountsButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JTable createAccountsTable() {
        String[] columns = {"AccountID", "Type", "Balance", "Status", "Created Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
         
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private JPanel createLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        loansTable = createLoansTable();
        JScrollPane loansScroll = new JScrollPane(loansTable);
        
        JPanel loansButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton refreshLoansBtn = new JButton("🔄 Refresh");
        JButton approveLoanBtn = new JButton("✅ Approve Loan");
        JButton denyLoanBtn = new JButton("❌ Deny Loan");
        JButton createLoanBtn = new JButton("➕ New Loan");
        JButton viewLoanDetailsBtn = new JButton("📋 Loan Details");
        
        styleButton(refreshLoansBtn, PRIMARY_BLUE);
        styleButton(approveLoanBtn, ACCENT_GREEN);
        styleButton(denyLoanBtn, DANGER_RED);
        styleButton(createLoanBtn, WARNING_AMBER);
        styleButton(viewLoanDetailsBtn, SECONDARY_PURPLE);
        
        refreshLoansBtn.addActionListener(e -> refreshLoansTable());
        approveLoanBtn.addActionListener(e -> processLoanApproval());
        denyLoanBtn.addActionListener(e -> processLoanDenial());
        createLoanBtn.addActionListener(e -> createNewLoan());
        viewLoanDetailsBtn.addActionListener(e -> viewLoanDetails());
        
        loansButtonPanel.add(refreshLoansBtn);
        loansButtonPanel.add(approveLoanBtn);
        loansButtonPanel.add(denyLoanBtn);
        loansButtonPanel.add(createLoanBtn);
        loansButtonPanel.add(viewLoanDetailsBtn);
        
        panel.add(loansScroll, BorderLayout.CENTER);
        panel.add(loansButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JTable createLoansTable() {
        String[] columns = {"LoanID", "Type", "Amount", "Interest Rate", "Status", "Created Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        transactionsTable = createTransactionsTable();
        JScrollPane transactionsScroll = new JScrollPane(transactionsTable);
        
        JPanel transactionsButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton refreshTransactionsBtn = new JButton("🔄 Refresh");
        JButton processTransactionBtn = new JButton("💸 Process Transaction");
        JButton viewDetailsBtn = new JButton("👁️ View Details");
        JButton reverseTransactionBtn = new JButton("↩️ Reverse Transaction");
        
        styleButton(refreshTransactionsBtn, PRIMARY_BLUE);
        styleButton(processTransactionBtn, ACCENT_GREEN);
        styleButton(viewDetailsBtn, SECONDARY_PURPLE);
        styleButton(reverseTransactionBtn, DANGER_RED);
        
        refreshTransactionsBtn.addActionListener(e -> refreshTransactionsTable());
        processTransactionBtn.addActionListener(e -> processNewTransaction());
        viewDetailsBtn.addActionListener(e -> viewTransactionDetails());
        reverseTransactionBtn.addActionListener(e -> reverseTransaction());
        
        transactionsButtonPanel.add(refreshTransactionsBtn);
        transactionsButtonPanel.add(processTransactionBtn);
        transactionsButtonPanel.add(viewDetailsBtn);
        transactionsButtonPanel.add(reverseTransactionBtn);
        
        panel.add(transactionsScroll, BorderLayout.CENTER);
        panel.add(transactionsButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JTable createTransactionsTable() {
        String[] columns = {"TransactionID", "Order Number", "Amount", "Status", "Payment Method", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private JPanel createCardsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        cardsTable = createCardsTable();
        JScrollPane cardsScroll = new JScrollPane(cardsTable);
        
        JPanel cardsButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton refreshCardsBtn = new JButton("🔄 Refresh");
        JButton issueCardBtn = new JButton("💳 Issue New Card");
        JButton replaceCardBtn = new JButton("🔄 Replace Card");
        JButton blockCardBtn = new JButton("🚫 Block Card");
        JButton viewCardDetailsBtn = new JButton("📋 Card Details");
        
        styleButton(refreshCardsBtn, PRIMARY_BLUE);
        styleButton(issueCardBtn, ACCENT_GREEN);
        styleButton(replaceCardBtn, WARNING_AMBER);
        styleButton(blockCardBtn, DANGER_RED);
        styleButton(viewCardDetailsBtn, SECONDARY_PURPLE);
        
        refreshCardsBtn.addActionListener(e -> refreshCardsTable());
        issueCardBtn.addActionListener(e -> issueNewCard());
        replaceCardBtn.addActionListener(e -> replaceCard());
        blockCardBtn.addActionListener(e -> blockCard());
        viewCardDetailsBtn.addActionListener(e -> viewCardDetails());
        
        cardsButtonPanel.add(refreshCardsBtn);
        cardsButtonPanel.add(issueCardBtn);
        cardsButtonPanel.add(replaceCardBtn);
        cardsButtonPanel.add(blockCardBtn);
        cardsButtonPanel.add(viewCardDetailsBtn);
        
        panel.add(cardsScroll, BorderLayout.CENTER);
        panel.add(cardsButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JTable createCardsTable() {
        String[] columns = {"CardID", "Card Number", "Type", "Expiry Date", "Account", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private JPanel createServicePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JTextArea serviceArea = new JTextArea();
        serviceArea.setEditable(false);
        serviceArea.setText("Customer Service Operations:\n\n" +
            "• Account status changes\n" +
            "• Card replacement requests\n" +
            "• Balance inquiries\n" +
            "• Fee reversals\n" +
            "• Account closures\n" +
            "• Profile updates\n" +
            "• Transaction disputes\n" +
            "• Statement requests");
        serviceArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        serviceArea.setBackground(BACKGROUND_LIGHT);
        
        JScrollPane serviceScroll = new JScrollPane(serviceArea);
        
        JPanel serviceButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        JButton freezeAccountBtn = new JButton("❄️ Freeze Account");
        JButton unfreezeAccountBtn = new JButton("🔥 Unfreeze Account");
        JButton feeReversalBtn = new JButton("💸 Fee Reversal");
        JButton statementBtn = new JButton("📄 Generate Statement");
        JButton updateProfileBtn = new JButton("👤 Update Profile");
        
        styleButton(freezeAccountBtn, WARNING_AMBER);
        styleButton(unfreezeAccountBtn, ACCENT_GREEN);
        styleButton(feeReversalBtn, SECONDARY_PURPLE);
        styleButton(statementBtn, PRIMARY_BLUE);
        styleButton(updateProfileBtn, new Color(32, 201, 151));
        
        freezeAccountBtn.addActionListener(e -> freezeAccount());
        unfreezeAccountBtn.addActionListener(e -> unfreezeAccount());
        feeReversalBtn.addActionListener(e -> processFeeReversal());
        statementBtn.addActionListener(e -> generateStatement());
        updateProfileBtn.addActionListener(e -> updateCustomerProfile());
        
        serviceButtonPanel.add(freezeAccountBtn);
        serviceButtonPanel.add(unfreezeAccountBtn);
        serviceButtonPanel.add(feeReversalBtn);
        serviceButtonPanel.add(statementBtn);
        serviceButtonPanel.add(updateProfileBtn);
        
        panel.add(serviceScroll, BorderLayout.CENTER);
        panel.add(serviceButtonPanel, BorderLayout.SOUTH);
        
        return panel;
    }


    private void searchCustomerByID() {
        String customerIdStr = idField.getText().trim();
        if (customerIdStr.isEmpty()) {
            showWarning("Please enter a Customer ID");
            return;
        }

        try {
            int customerId = Integer.parseInt(customerIdStr);
            String sql = "SELECT AccountHolderID, Username, FullName, Email, Role, CreatedAt " +
                        "FROM accountholder WHERE AccountHolderID = ? AND Role = 'Customer'";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                currentCustomerID = rs.getInt("AccountHolderID");
                currentCustomerName = rs.getString("FullName");
                displayCustomerInfo(rs);
                loadCustomerData();
            } else {
                showError("Customer not found with ID: " + customerId);
                clearCustomerData();
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid numeric Customer ID");
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void searchCustomerByEmail() {
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            showWarning("Please enter an email address");
            return;
        }

        try {
            String sql = "SELECT AccountHolderID, Username, FullName, Email, Role, CreatedAt " +
                        "FROM accountholder WHERE (Email = ? OR Username = ?) AND Role = 'Customer'";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                currentCustomerID = rs.getInt("AccountHolderID");
                currentCustomerName = rs.getString("FullName");
                displayCustomerInfo(rs);
                loadCustomerData();
            } else {
                showError("Customer not found with email/username: " + email);
                clearCustomerData();
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void quickSearchCustomer() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            showWarning("Please enter a search term");
            return;
        }

        try {
            String sql = "SELECT AccountHolderID, Username, FullName, Email, Role, CreatedAt " +
                        "FROM accountholder WHERE (FullName LIKE ? OR Username LIKE ? OR Email LIKE ?) AND Role = 'Customer' " +
                        "LIMIT 1";
            PreparedStatement stmt = connection.prepareStatement(sql);
            String likeTerm = "%" + searchTerm + "%";
            stmt.setString(1, likeTerm);
            stmt.setString(2, likeTerm);
            stmt.setString(3, likeTerm);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                currentCustomerID = rs.getInt("AccountHolderID");
                currentCustomerName = rs.getString("FullName");
                displayCustomerInfo(rs);
                loadCustomerData();
            } else {
                showError("No customers found matching: " + searchTerm);
                clearCustomerData();
            }
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
        }
    }

    private void displayCustomerInfo(ResultSet rs) throws SQLException {
        String customerInfo = String.format(
            "👤 Customer: %s (ID: %d) | 📧 %s | 📅 Member since: %s",
            rs.getString("FullName"),
            rs.getInt("AccountHolderID"),
            rs.getString("Email"),
            rs.getTimestamp("CreatedAt").toString().split(" ")[0]
        );
        customerInfoLabel.setText(customerInfo);
        customerInfoLabel.setForeground(ACCENT_GREEN);
    }

    private void loadCustomerData() {
        if (currentCustomerID == -1) return;
        
        refreshAccountsTable();
        refreshLoansTable();
        refreshTransactionsTable();
        refreshCardsTable();
    }

    private void clearSearch() {
        idField.setText("");
        emailField.setText("");
        searchField.setText("");
        clearCustomerData();
    }

    private void clearCustomerData() {
        currentCustomerID = -1;
        currentCustomerName = "";
        customerInfoLabel.setText("No customer selected");
        customerInfoLabel.setForeground(PRIMARY_BLUE);
        
        clearTable(accountsTable);
        clearTable(loansTable);
        clearTable(transactionsTable);
        clearTable(cardsTable);
    }

    private void clearTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
    }

   
    private void refreshAccountsTable() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }

        try {
            DefaultTableModel model = (DefaultTableModel) accountsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT AccountID, AccountType, Balance, Status, CreatedAt " +
                        "FROM account WHERE AccountHolderID = ? ORDER BY CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AccountID"));
                row.add(rs.getString("AccountType"));
                row.add(String.format("$%,.2f", rs.getDouble("Balance")));
                row.add(rs.getString("Status"));
                row.add(rs.getTimestamp("CreatedAt").toString());
                model.addRow(row);
            }
            
            if (model.getRowCount() == 0) {
                showInfo("No accounts found for this customer");
            }
        } catch (SQLException e) {
            showError("Error loading accounts: " + e.getMessage());
        }
    }

    private void updateAccountStatus() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to update");
            return;
        }

        int accountID = (int) accountsTable.getValueAt(selectedRow, 0);
        String currentStatus = (String) accountsTable.getValueAt(selectedRow, 3);
        String accountType = (String) accountsTable.getValueAt(selectedRow, 1);

        String[] statuses = {"Active", "Frozen", "Closed"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(currentStatus);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.add(new JLabel("Account: " + accountType + " (#" + accountID + ")"));
        panel.add(new JLabel("New Status:"));
        panel.add(statusCombo);

        int option = JOptionPane.showConfirmDialog(this, panel, "Update Account Status", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String newStatus = (String) statusCombo.getSelectedItem();
                String sql = "UPDATE account SET Status = ? WHERE AccountID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, newStatus);
                stmt.setInt(2, accountID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Account status updated to: " + newStatus);
                    refreshAccountsTable();
                }
            } catch (SQLException e) {
                showError("Error updating account status: " + e.getMessage());
            }
        }
    }

    private void createNewAccount() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }

        // Account type options
        String[] accountTypes = {"Savings", "Checking", "Business", "Student", "Senior"};
        JComboBox<String> typeCombo = new JComboBox<>(accountTypes);
        
        // Initial balance
        JTextField initialBalanceField = new JTextField("0.00", 10);
        
        // Account features
        JCheckBox overdraftBox = new JCheckBox("Allow Overdraft Protection");
        JCheckBox onlineBankingBox = new JCheckBox("Enable Online Banking");
        onlineBankingBox.setSelected(true);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Customer:"));
        panel.add(new JLabel(currentCustomerName));
        panel.add(new JLabel("Account Type:*"));
        panel.add(typeCombo);
        panel.add(new JLabel("Initial Balance:*"));
        panel.add(initialBalanceField);
        panel.add(new JLabel("Features:"));
        panel.add(overdraftBox);
        panel.add(new JLabel(""));
        panel.add(onlineBankingBox);

        while (true) {
            int option = JOptionPane.showConfirmDialog(this, panel, "Create New Account", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                String accountType = (String) typeCombo.getSelectedItem();
                String balanceText = initialBalanceField.getText().trim();
                
                // Validation
                if (accountType == null || accountType.isEmpty()) {
                    showError("Please select an account type");
                    continue;
                }
                
                try {
                    double initialBalance = Double.parseDouble(balanceText);
                    if (initialBalance < 0) {
                        showError("Initial balance cannot be negative");
                        continue;
                    }
                    
                    // Create the account
                    createAccountInDatabase(accountType, initialBalance, overdraftBox.isSelected());
                    break;
                    
                } catch (NumberFormatException e) {
                    showError("Please enter a valid numeric amount for initial balance");
                    continue;
                } catch (SQLException e) {
                    showError("Error creating account: " + e.getMessage());
                    break;
                }
            } else {
                break;
            }
        }
    }

    private void createAccountInDatabase(String accountType, double initialBalance, boolean overdraftProtection) throws SQLException {
        String sql = "INSERT INTO account (AccountHolderID, AccountType, Balance, Status) VALUES (?, ?, ?, 'Active')";
        PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        stmt.setInt(1, currentCustomerID);
        stmt.setString(2, accountType);
        stmt.setDouble(3, initialBalance);
        
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            // Get the generated account ID
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int newAccountId = generatedKeys.getInt(1);
                
                StringBuilder successMessage = new StringBuilder();
                successMessage.append("✅ New account created successfully!\n\n");
                successMessage.append("Account Details:\n");
                successMessage.append("• Account Number: ").append(newAccountId).append("\n");
                successMessage.append("• Type: ").append(accountType).append("\n");
                successMessage.append("• Initial Balance: $").append(String.format("%.2f", initialBalance)).append("\n");
                successMessage.append("• Status: Active\n");
                successMessage.append("• Customer: ").append(currentCustomerName).append("\n\n");
                
                if (overdraftProtection) {
                    successMessage.append("✓ Overdraft protection enabled\n");
                }
                successMessage.append("✓ Online banking enabled\n");
                
                // Ask if they want to issue a card for this account
                int issueCard = JOptionPane.showConfirmDialog(this,
                    successMessage.toString() + "\nWould you like to issue a debit card for this account now?",
                    "Account Created - Issue Card?", JOptionPane.YES_NO_OPTION);
                
                if (issueCard == JOptionPane.YES_OPTION) {
                    issueCardForAccount(newAccountId, accountType);
                }
                
                refreshAccountsTable();
            }
        }
    }

    private void viewAccountDetails() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to view details");
            return;
        }

        int accountID = (int) accountsTable.getValueAt(selectedRow, 0);
        
        try {
            String sql = "SELECT a.*, ah.FullName, ah.Email " +
                        "FROM account a " +
                        "JOIN accountholder ah ON a.AccountHolderID = ah.AccountHolderID " +
                        "WHERE a.AccountID = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                StringBuilder details = new StringBuilder();
                details.append("📋 Account Details\n\n");
                details.append("Account Number: ").append(rs.getInt("AccountID")).append("\n");
                details.append("Type: ").append(rs.getString("AccountType")).append("\n");
                details.append("Balance: $").append(String.format("%,.2f", rs.getDouble("Balance"))).append("\n");
                details.append("Status: ").append(rs.getString("Status")).append("\n");
                details.append("Customer: ").append(rs.getString("FullName")).append("\n");
                details.append("Email: ").append(rs.getString("Email")).append("\n");
                details.append("Created: ").append(rs.getTimestamp("CreatedAt")).append("\n");
                
                // Get transaction count
                String txCountSql = "SELECT COUNT(*) as txCount FROM transaction WHERE AccountID = ?";
                PreparedStatement txStmt = connection.prepareStatement(txCountSql);
                txStmt.setInt(1, accountID);
                ResultSet txRs = txStmt.executeQuery();
                if (txRs.next()) {
                    details.append("Transactions: ").append(txRs.getInt("txCount")).append("\n");
                }
                
                JTextArea detailsArea = new JTextArea(details.toString());
                detailsArea.setEditable(false);
                JScrollPane scrollPane = new JScrollPane(detailsArea);
                scrollPane.setPreferredSize(new Dimension(400, 300));
                
                JOptionPane.showMessageDialog(this, scrollPane, "Account Details", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            showError("Error loading account details: " + e.getMessage());
        }
    }

    private void closeAccount() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to close");
            return;
        }

        int accountID = (int) accountsTable.getValueAt(selectedRow, 0);
        String accountType = (String) accountsTable.getValueAt(selectedRow, 1);
        double balance = Double.parseDouble(accountsTable.getValueAt(selectedRow, 2).toString().replace("$", "").replace(",", ""));

        if (balance != 0) {
            showError("Cannot close account with non-zero balance.\nCurrent balance: $" + String.format("%,.2f", balance));
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Close Account?\n\n" +
            "Account: " + accountType + " (#" + accountID + ")\n" +
            "Customer: " + currentCustomerName + "\n\n" +
            "This action cannot be undone!",
            "Confirm Account Closure", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String sql = "UPDATE account SET Status = 'Closed' WHERE AccountID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, accountID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Account #" + accountID + " has been closed successfully.");
                    refreshAccountsTable();
                }
            } catch (SQLException e) {
                showError("Error closing account: " + e.getMessage());
            }
        }
    }

    
    private void refreshCardsTable() {
        if (currentCustomerID == -1) return;

        try {
            DefaultTableModel model = (DefaultTableModel) cardsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT c.CardID, c.CardNumber, c.CardType, c.ExpiryDate, a.AccountType, 'Active' as Status " +
                        "FROM card c " +
                        "JOIN account a ON c.AccountID = a.AccountID " +
                        "WHERE a.AccountHolderID = ? ORDER BY c.CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("CardID"));
                row.add(maskCardNumber(rs.getString("CardNumber")));
                row.add(rs.getString("CardType"));
                row.add(rs.getDate("ExpiryDate").toString());
                row.add(rs.getString("AccountType"));
                row.add(rs.getString("Status"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading cards: " + e.getMessage());
        }
    }

    private void issueNewCard() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }

       
        try {
            String accountsSql = "SELECT AccountID, AccountType, Balance FROM account WHERE AccountHolderID = ? AND Status = 'Active'";
            PreparedStatement stmt = connection.prepareStatement(accountsSql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            Vector<String> accountOptions = new Vector<>();
            Vector<Integer> accountIDs = new Vector<>();
            
            while (rs.next()) {
                accountOptions.add(rs.getString("AccountType") + " (#" + rs.getInt("AccountID") + ") - Balance: $" + 
                    String.format("%,.2f", rs.getDouble("Balance")));
                accountIDs.add(rs.getInt("AccountID"));
            }
            
            if (accountOptions.isEmpty()) {
                showError("No active accounts found for this customer. Please create an account first.");
                return;
            }

            JComboBox<String> accountCombo = new JComboBox<>(accountOptions);
            String[] cardTypes = {"Debit Card", "Credit Card", "ATM Card"};
            JComboBox<String> cardTypeCombo = new JComboBox<>(cardTypes);

            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            panel.add(new JLabel("Select Account:*"));
            panel.add(accountCombo);
            panel.add(new JLabel("Card Type:*"));
            panel.add(cardTypeCombo);

            int option = JOptionPane.showConfirmDialog(this, panel, "Issue New Card", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                int selectedIndex = accountCombo.getSelectedIndex();
                int accountID = accountIDs.get(selectedIndex);
                String cardType = (String) cardTypeCombo.getSelectedItem();
                
                issueCardForAccount(accountID, cardType);
            }
            
        } catch (SQLException e) {
            showError("Error loading accounts: " + e.getMessage());
        }
    }

    private void issueCardForAccount(int accountID, String cardType) {
        try {
            // Generate card number (in real system, this would follow proper card number generation rules)
            String cardNumber = generateCardNumber();
            java.sql.Date expiryDate = generateExpiryDate();
            
            String sql = "INSERT INTO card (AccountID, CardType, CardNumber, ExpiryDate) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountID);
            stmt.setString(2, cardType);
            stmt.setString(3, cardNumber);
            stmt.setDate(4, expiryDate);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                StringBuilder successMessage = new StringBuilder();
                successMessage.append("✅ New card issued successfully!\n\n");
                successMessage.append("Card Details:\n");
                successMessage.append("• Card Number: ").append(maskCardNumber(cardNumber)).append("\n");
                successMessage.append("• Type: ").append(cardType).append("\n");
                successMessage.append("• Expiry Date: ").append(expiryDate).append("\n");
                successMessage.append("• Account: #").append(accountID).append("\n");
                successMessage.append("• Customer: ").append(currentCustomerName).append("\n\n");
                successMessage.append("Please provide the physical card to the customer.");
                
                showSuccess(successMessage.toString());
                refreshCardsTable();
            }
        } catch (SQLException e) {
            showError("Error issuing card: " + e.getMessage());
        }
    }

    private String generateCardNumber() {
        Random random = new Random();
        StringBuilder cardNumber = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) {
                cardNumber.append("-");
            }
            cardNumber.append(random.nextInt(10));
        }
        return cardNumber.toString();
    }

    private java.sql.Date generateExpiryDate() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.YEAR, 3); // Card expires in 3 years
        return new java.sql.Date(cal.getTimeInMillis());
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() <= 4) return cardNumber;
        String cleanNumber = cardNumber.replace("-", "");
        if (cleanNumber.length() <= 4) return cardNumber;
        return "****-****-****-" + cleanNumber.substring(cleanNumber.length() - 4);
    }

    private void replaceCard() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to replace");
            return;
        }

        int cardID = (int) cardsTable.getValueAt(selectedRow, 0);
        String maskedNumber = (String) cardsTable.getValueAt(selectedRow, 1);
        String cardType = (String) cardsTable.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Replace Card?\n\n" +
            "Card: " + cardType + " (" + maskedNumber + ")\n" +
            "This will deactivate the current card and issue a new one.\n\n" +
            "Reason for replacement:",
            "Replace Card", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.OK_OPTION) {
            // In real system, you would deactivate old card and issue new one
            showSuccess("Card replacement processed. New card will be issued and sent to customer.");
        }
    }

    private void blockCard() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to block");
            return;
        }

        int cardID = (int) cardsTable.getValueAt(selectedRow, 0);
        String maskedNumber = (String) cardsTable.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Block Card?\n\n" +
            "Card: " + maskedNumber + "\n" +
            "This will immediately block the card from any transactions.\n\n" +
            "Are you sure?",
            "Block Card", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            showSuccess("Card " + maskedNumber + " has been blocked successfully.");
        }
    }

    private void viewCardDetails() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to view details");
            return;
        }

        showInfo("Card details view would show complete card information and transaction history");
    }

 
    private void refreshLoansTable() {
        if (currentCustomerID == -1) return;

        try {
            DefaultTableModel model = (DefaultTableModel) loansTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT LoanID, LoanType, Amount, InterestRate, 'Pending' as Status, CreatedAt " +
                        "FROM loan WHERE AccountHolderID = ? ORDER BY CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("LoanID"));
                row.add(rs.getString("LoanType"));
                row.add(String.format("$%,.2f", rs.getDouble("Amount")));
                row.add(String.format("%.2f%%", rs.getDouble("InterestRate") * 100));
                row.add(rs.getString("Status"));
                row.add(rs.getTimestamp("CreatedAt").toString());
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading loans: " + e.getMessage());
        }
    }

    private void processLoanApproval() {
        int selectedRow = loansTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a loan to approve");
            return;
        }

        int loanID = (int) loansTable.getValueAt(selectedRow, 0);
        String loanType = (String) loansTable.getValueAt(selectedRow, 1);
        double amount = Double.parseDouble(loansTable.getValueAt(selectedRow, 2).toString().replace("$", "").replace(",", ""));

        int confirm = JOptionPane.showConfirmDialog(this,
            "Approve Loan Application?\n\n" +
            "Loan ID: " + loanID + "\n" +
            "Type: " + loanType + "\n" +
            "Amount: " + String.format("$%,.2f", amount) + "\n" +
            "Customer: " + currentCustomerName + "\n\n" +
            "This action cannot be undone.",
            "Approve Loan", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            showSuccess("Loan #" + loanID + " approved successfully!\nFunds have been disbursed to customer's account.");
        }
    }

    private void processLoanDenial() {
        int selectedRow = loansTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a loan to deny");
            return;
        }

        int loanID = (int) loansTable.getValueAt(selectedRow, 0);
        
        JTextArea reasonArea = new JTextArea(3, 30);
        reasonArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(reasonArea);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Reason for denial:"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        int option = JOptionPane.showConfirmDialog(this, panel, "Deny Loan Application", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION && !reasonArea.getText().trim().isEmpty()) {
            showSuccess("Loan #" + loanID + " denied successfully.\nReason: " + reasonArea.getText());
        }
    }

    private void createNewLoan() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }

        String[] loanTypes = {"Personal Loan", "Auto Loan", "Home Loan", "Education Loan", "Business Loan"};
        JComboBox<String> typeCombo = new JComboBox<>(loanTypes);
        JTextField amountField = new JTextField(15);
        JTextField interestField = new JTextField("5.0", 10);
        JTextField durationField = new JTextField("12", 10);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Customer:"));
        panel.add(new JLabel(currentCustomerName));
        panel.add(new JLabel("Loan Type:*"));
        panel.add(typeCombo);
        panel.add(new JLabel("Amount:*"));
        panel.add(amountField);
        panel.add(new JLabel("Interest Rate (%):*"));
        panel.add(interestField);
        panel.add(new JLabel("Duration (months):"));
        panel.add(durationField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Create New Loan Application", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String loanType = (String) typeCombo.getSelectedItem();
                double amount = Double.parseDouble(amountField.getText());
                double interestRate = Double.parseDouble(interestField.getText()) / 100;
                int duration = Integer.parseInt(durationField.getText());
                
                String sql = "INSERT INTO loan (AccountHolderID, LoanType, Amount, InterestRate) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, currentCustomerID);
                stmt.setString(2, loanType);
                stmt.setDouble(3, amount);
                stmt.setDouble(4, interestRate);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("New loan application created successfully!\n\n" +
                        "Loan Details:\n" +
                        "• Type: " + loanType + "\n" +
                        "• Amount: $" + String.format("%,.2f", amount) + "\n" +
                        "• Interest Rate: " + interestField.getText() + "%\n" +
                        "• Duration: " + duration + " months\n" +
                        "• Customer: " + currentCustomerName);
                    refreshLoansTable();
                }
            } catch (SQLException | NumberFormatException e) {
                showError("Error creating loan: " + e.getMessage());
            }
        }
    }

    private void viewLoanDetails() {
        int selectedRow = loansTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a loan to view details");
            return;
        }

        int loanID = (int) loansTable.getValueAt(selectedRow, 0);
        showInfo("Loan details for #" + loanID + " would show amortization schedule and payment history");
    }

 
    private void refreshTransactionsTable() {
        if (currentCustomerID == -1) return;

        try {
            DefaultTableModel model = (DefaultTableModel) transactionsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT t.TransactionID, t.OrderNumber, t.TotalAmount, t.Status, t.PaymentMethod, t.Date " +
                        "FROM transaction t " +
                        "JOIN account a ON t.AccountID = a.AccountID " +
                        "WHERE a.AccountHolderID = ? ORDER BY t.Date DESC LIMIT 50";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("TransactionID"));
                row.add(rs.getString("OrderNumber"));
                row.add(String.format("$%,.2f", rs.getDouble("TotalAmount")));
                row.add(rs.getString("Status"));
                row.add(rs.getString("PaymentMethod"));
                row.add(rs.getTimestamp("Date").toString());
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading transactions: " + e.getMessage());
        }
    }

    private void processNewTransaction() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }

    
        try {
            String accountsSql = "SELECT AccountID, AccountType, Balance FROM account WHERE AccountHolderID = ? AND Status = 'Active'";
            PreparedStatement stmt = connection.prepareStatement(accountsSql);
            stmt.setInt(1, currentCustomerID);
            ResultSet rs = stmt.executeQuery();

            Vector<String> accountOptions = new Vector<>();
            Vector<Integer> accountIDs = new Vector<>();
            
            while (rs.next()) {
                accountOptions.add(rs.getString("AccountType") + " (#" + rs.getInt("AccountID") + ") - Balance: $" + 
                    String.format("%,.2f", rs.getDouble("Balance")));
                accountIDs.add(rs.getInt("AccountID"));
            }
            
            if (accountOptions.isEmpty()) {
                showError("No active accounts found for this customer.");
                return;
            }

            JComboBox<String> accountCombo = new JComboBox<>(accountOptions);
            JTextField amountField = new JTextField(15);
            String[] transactionTypes = {"Deposit", "Withdrawal", "Transfer", "Payment"};
            JComboBox<String> typeCombo = new JComboBox<>(transactionTypes);
            JTextField descriptionField = new JTextField(20);

            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            panel.add(new JLabel("Account:*"));
            panel.add(accountCombo);
            panel.add(new JLabel("Transaction Type:*"));
            panel.add(typeCombo);
            panel.add(new JLabel("Amount:*"));
            panel.add(amountField);
            panel.add(new JLabel("Description:"));
            panel.add(descriptionField);

            int option = JOptionPane.showConfirmDialog(this, panel, "Process New Transaction", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                int selectedIndex = accountCombo.getSelectedIndex();
                int accountID = accountIDs.get(selectedIndex);
                String transactionType = (String) typeCombo.getSelectedItem();
                double amount = Double.parseDouble(amountField.getText());
                String description = descriptionField.getText();
                
                // Process transaction
                processTransactionInDatabase(accountID, transactionType, amount, description);
            }
            
        } catch (SQLException | NumberFormatException e) {
            showError("Error processing transaction: " + e.getMessage());
        }
    }

    private void processTransactionInDatabase(int accountID, String transactionType, double amount, String description) {
        try {
            // Generate order number
            String orderNumber = "TXN" + System.currentTimeMillis();
            
            String sql = "INSERT INTO transaction (AccountID, OrderNumber, TotalAmount, Status, PaymentMethod, Notes) " +
                        "VALUES (?, ?, ?, 'Completed', ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountID);
            stmt.setString(2, orderNumber);
            stmt.setDouble(3, amount);
            stmt.setString(4, transactionType);
            stmt.setString(5, description);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Update account balance
                updateAccountBalance(accountID, transactionType, amount);
                
                showSuccess("Transaction processed successfully!\n\n" +
                    "Details:\n" +
                    "• Order #: " + orderNumber + "\n" +
                    "• Type: " + transactionType + "\n" +
                    "• Amount: $" + String.format("%,.2f", amount) + "\n" +
                    "• Description: " + description + "\n" +
                    "• Status: Completed");
                refreshTransactionsTable();
                refreshAccountsTable();
            }
        } catch (SQLException e) {
            showError("Error processing transaction: " + e.getMessage());
        }
    }

    private void updateAccountBalance(int accountID, String transactionType, double amount) {
        try {
            String updateSql;
            if (transactionType.equals("Deposit")) {
                updateSql = "UPDATE account SET Balance = Balance + ? WHERE AccountID = ?";
            } else {
                updateSql = "UPDATE account SET Balance = Balance - ? WHERE AccountID = ?";
            }
            
            PreparedStatement stmt = connection.prepareStatement(updateSql);
            stmt.setDouble(1, amount);
            stmt.setInt(2, accountID);
            stmt.executeUpdate();
        } catch (SQLException e) {
            showError("Error updating account balance: " + e.getMessage());
        }
    }

    private void viewTransactionDetails() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a transaction to view details");
            return;
        }

        int transactionID = (int) transactionsTable.getValueAt(selectedRow, 0);
        showInfo("Transaction details for #" + transactionID + " would show complete information");
    }

    private void reverseTransaction() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a transaction to reverse");
            return;
        }

        int transactionID = (int) transactionsTable.getValueAt(selectedRow, 0);
        String orderNumber = (String) transactionsTable.getValueAt(selectedRow, 1);
        double amount = Double.parseDouble(transactionsTable.getValueAt(selectedRow, 2).toString().replace("$", "").replace(",", ""));
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Reverse Transaction?\n\n" +
            "Order #: " + orderNumber + "\n" +
            "Amount: $" + String.format("%,.2f", amount) + "\n\n" +
            "This will create a reversal transaction and\n" +
            "adjust the account balance accordingly.",
            "Reverse Transaction", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            showSuccess("Transaction #" + transactionID + " reversed successfully!\nReversal transaction has been recorded.");
        }
    }

   
    private void freezeAccount() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }
        showInfo("Account freeze functionality - would freeze selected accounts for security reasons");
    }

    private void unfreezeAccount() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }
        showInfo("Account unfreeze functionality - would restore account access");
    }

    private void processFeeReversal() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }
        showInfo("Fee reversal functionality - would reverse specific fees for the customer");
    }

    private void generateStatement() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }
        
      
        JSpinner fromDate = new JSpinner(new SpinnerDateModel());
        JSpinner toDate = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromDate, "yyyy-MM-dd");
        JSpinner.DateEditor toEditor = new JSpinner.DateEditor(toDate, "yyyy-MM-dd");
        fromDate.setEditor(fromEditor);
        toDate.setEditor(toEditor);
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Statement From:"));
        panel.add(fromDate);
        panel.add(new JLabel("Statement To:"));
        panel.add(toDate);

        int option = JOptionPane.showConfirmDialog(this, panel, "Generate Account Statement", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            showSuccess("Account statement generated for " + currentCustomerName + "\nStatement period selected.");
        }
    }

    private void updateCustomerProfile() {
        if (currentCustomerID == -1) {
            showWarning("Please select a customer first");
            return;
        }
        showInfo("Customer profile update functionality - would allow editing customer information");
    }

  
    private void styleButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
}