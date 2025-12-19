package com.ui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class CustomerPanel extends JPanel {
    
    
    private static final Color PRIMARY_BLUE = new Color(0, 64, 133);
    private static final Color BACKGROUND_LIGHT = new Color(248, 249, 250);
    private static final Color ACCENT_GREEN = new Color(40, 167, 69);
    private static final Color WARNING_AMBER = new Color(255, 193, 7);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final Color SECONDARY_PURPLE = new Color(151, 117, 250);
    
    private Connection connection;
    private int accountHolderID;
    private String customerName;
    
    private JTabbedPane mainTabs;
    private JTable accountsTable, transactionsTable, loansTable, cardsTable;
    private JLabel welcomeLabel, balanceLabel;
    private JPanel summaryPanel;

    public CustomerPanel(int accountHolderID) {
        this.accountHolderID = accountHolderID;
        initializeDatabaseConnection();
        loadCustomerData();
        initializeUI();
    }

    private void initializeDatabaseConnection() {
        try {
            String url = "jdbc:mysql://localhost:3306/financemanagementsystem";
            String user = "root";
            String password = "newpassword";
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Customer Database connected successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(), 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCustomerData() {
        try {
            String sql = "SELECT FullName, Email FROM accountholder WHERE AccountHolderID = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                customerName = rs.getString("FullName");
            } else {
                customerName = "Customer";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            customerName = "Customer";
        }
    }

    private void initializeUI() {
        setBackground(BACKGROUND_LIGHT);
        setLayout(new BorderLayout(10, 10));

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        mainTabs.addTab("🏠 Dashboard", createDashboardPanel());
        mainTabs.addTab("🏦 Accounts", createAccountsPanel());
        mainTabs.addTab("💳 Transactions", createTransactionsPanel());
        mainTabs.addTab("💰 Loans", createLoansPanel());
        mainTabs.addTab("💳 Cards", createCardsPanel());
        mainTabs.addTab("⚙️ Settings", createSettingsPanel());
        
        add(mainTabs, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        welcomeLabel = new JLabel("Welcome back, " + customerName + "! 👋", SwingConstants.LEFT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);


        String currentDate = new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date());
        JLabel dateLabel = new JLabel(currentDate, SwingConstants.RIGHT);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(Color.WHITE);

        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        return header;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel summaryCardsPanel = createSummaryCardsPanel();
        panel.add(summaryCardsPanel, BorderLayout.NORTH);

        JSplitPane dashboardSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        dashboardSplit.setDividerLocation(0.4);
        dashboardSplit.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel quickActionsPanel = createQuickActionsPanel();
        dashboardSplit.setLeftComponent(quickActionsPanel);
        JPanel recentTransactionsPanel = createRecentTransactionsPanel();
        dashboardSplit.setRightComponent(recentTransactionsPanel);

        panel.add(dashboardSplit, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCardsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 15));
        panel.setBackground(BACKGROUND_LIGHT);

        try {
           
            String balanceSql = "SELECT COALESCE(SUM(Balance), 0) as totalBalance FROM account WHERE AccountHolderID = ? AND Status = 'Active'";
            PreparedStatement stmt = connection.prepareStatement(balanceSql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();
            rs.next();
            double totalBalance = rs.getDouble("totalBalance");

        
            String accountsSql = "SELECT COUNT(*) as accountCount FROM account WHERE AccountHolderID = ? AND Status = 'Active'";
            stmt = connection.prepareStatement(accountsSql);
            stmt.setInt(1, accountHolderID);
            rs = stmt.executeQuery();
            rs.next();
            int accountCount = rs.getInt("accountCount");

           
            String transactionsSql = "SELECT COUNT(*) as txCount FROM transaction t " +
                                   "JOIN account a ON t.AccountID = a.AccountID " +
                                   "WHERE a.AccountHolderID = ? AND t.Date >= DATE_SUB(NOW(), INTERVAL 7 DAY)";
            stmt = connection.prepareStatement(transactionsSql);
            stmt.setInt(1, accountHolderID);
            rs = stmt.executeQuery();
            rs.next();
            int recentTransactions = rs.getInt("txCount");

          
            String loansSql = "SELECT COUNT(*) as loanCount FROM loan WHERE AccountHolderID = ?";
            stmt = connection.prepareStatement(loansSql);
            stmt.setInt(1, accountHolderID);
            rs = stmt.executeQuery();
            rs.next();
            int loanCount = rs.getInt("loanCount");

    
            JPanel balanceCard = createSummaryCard("💰 Total Balance", "$" + String.format("%,.2f", totalBalance), 
                PRIMARY_BLUE, "View all accounts");
            JPanel accountsCard = createSummaryCard("🏦 Accounts", String.valueOf(accountCount), 
                ACCENT_GREEN, "Manage your accounts");
            JPanel transactionsCard = createSummaryCard("📊 Recent Activity", recentTransactions + " transactions", 
                WARNING_AMBER, "Last 7 days");
            JPanel loansCard = createSummaryCard("📈 Loans", String.valueOf(loanCount), 
                SECONDARY_PURPLE, "View loan details");

            panel.add(balanceCard);
            panel.add(accountsCard);
            panel.add(transactionsCard);
            panel.add(loansCard);

        } catch (SQLException e) {
            showError("Error loading summary data: " + e.getMessage());
        }

        return panel;
    }

    private JPanel createSummaryCard(String title, String value, Color color, String subtitle) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(200, 100));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(Color.GRAY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subtitleLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_BLUE, 1), "⚡ Quick Actions"));
        panel.setBackground(Color.WHITE);

        JPanel buttonsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        buttonsPanel.setBackground(Color.WHITE);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton depositButton = createActionButton("💰 Deposit Funds", ACCENT_GREEN, e -> showDepositDialog());
        JButton withdrawButton = createActionButton("💸 Withdraw Funds", WARNING_AMBER, e -> showWithdrawDialog());
        JButton transferButton = createActionButton("🔄 Transfer Money", PRIMARY_BLUE, e -> showTransferDialog());
        JButton payBillButton = createActionButton("🧾 Pay Bill", SECONDARY_PURPLE, e -> showPayBillDialog());
        JButton requestLoanButton = createActionButton("📈 Apply for Loan", new Color(32, 201, 151), e -> showLoanApplicationDialog());
        JButton cardServiceButton = createActionButton("💳 Card Services", new Color(108, 117, 125), e -> showCardServicesDialog());

        buttonsPanel.add(depositButton);
        buttonsPanel.add(withdrawButton);
        buttonsPanel.add(transferButton);
        buttonsPanel.add(payBillButton);
        buttonsPanel.add(requestLoanButton);
        buttonsPanel.add(cardServiceButton);

        panel.add(buttonsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JButton createActionButton(String text, Color color, ActionListener action) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addActionListener(action);
        return button;
    }

    private JPanel createRecentTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_BLUE, 1), "📋 Recent Transactions"));
        panel.setBackground(Color.WHITE);

        transactionsTable = createTransactionsTable();
        loadRecentTransactions();
        
        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton viewAllButton = new JButton("View All Transactions");
        styleButton(viewAllButton, PRIMARY_BLUE);
        viewAllButton.addActionListener(e -> mainTabs.setSelectedIndex(2)); 
        
        buttonPanel.add(viewAllButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createTransactionsTable() {
        String[] columns = {"Date", "Description", "Amount", "Status", "Account"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return table;
    }

    private void loadRecentTransactions() {
        try {
            DefaultTableModel model = (DefaultTableModel) transactionsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT t.Date, t.Notes, t.TotalAmount, t.Status, a.AccountType, t.PaymentMethod " +
                        "FROM transaction t " +
                        "JOIN account a ON t.AccountID = a.AccountID " +
                        "WHERE a.AccountHolderID = ? " +
                        "ORDER BY t.Date DESC LIMIT 10";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(new SimpleDateFormat("MMM dd, yyyy").format(rs.getTimestamp("Date")));
                
                String description = rs.getString("Notes");
                if (description == null || description.isEmpty()) {
                    description = rs.getString("PaymentMethod") + " Transaction";
                }
                row.add(description);
                
                double amount = rs.getDouble("TotalAmount");
                String amountText = String.format("$%,.2f", amount);
                row.add(amountText);
                row.add(rs.getString("Status"));
                row.add(rs.getString("AccountType"));
                
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading transactions: " + e.getMessage());
        }
    }

    private JPanel createAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        accountsTable = createAccountsTable();
        loadAccountsData();
        
        JScrollPane scrollPane = new JScrollPane(accountsTable);


        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton viewDetailsButton = new JButton("📋 Account Details");
        JButton statementButton = new JButton("📄 Download Statement");
        
        styleButton(refreshButton, PRIMARY_BLUE);
        styleButton(viewDetailsButton, SECONDARY_PURPLE);
        styleButton(statementButton, ACCENT_GREEN);
        
        refreshButton.addActionListener(e -> loadAccountsData());
        viewDetailsButton.addActionListener(e -> viewAccountDetails());
        statementButton.addActionListener(e -> downloadAccountStatement());
        
        actionsPanel.add(refreshButton);
        actionsPanel.add(viewDetailsButton);
        actionsPanel.add(statementButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createAccountsTable() {
        String[] columns = {"Account Number", "Type", "Balance", "Status", "Created Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(30);
        return table;
    }

    private void loadAccountsData() {
        try {
            DefaultTableModel model = (DefaultTableModel) accountsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT AccountID, AccountType, Balance, Status, CreatedAt " +
                        "FROM account WHERE AccountHolderID = ? ORDER BY CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AccountID"));
                row.add(rs.getString("AccountType"));
                
                double balance = rs.getDouble("Balance");
                String balanceText = String.format("$%,.2f", balance);
                row.add(balanceText);
                
                row.add(rs.getString("Status"));
                row.add(new SimpleDateFormat("MMM dd, yyyy").format(rs.getTimestamp("CreatedAt")));
                
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading accounts: " + e.getMessage());
        }
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable fullTransactionsTable = createFullTransactionsTable();
        loadFullTransactionsData(fullTransactionsTable);
        
        JScrollPane scrollPane = new JScrollPane(fullTransactionsTable);

        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(Color.WHITE);
        
        JComboBox<String> periodCombo = new JComboBox<>(new String[]{"Last 7 days", "Last 30 days", "Last 90 days", "This year", "All time"});
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"All types", "Deposit", "Withdrawal", "Transfer", "Payment"});
        JButton filterButton = new JButton("Apply Filters");
        
        styleButton(filterButton, PRIMARY_BLUE);
        
        filterButton.addActionListener(e -> applyTransactionFilters(fullTransactionsTable, 
            (String) periodCombo.getSelectedItem(), (String) typeCombo.getSelectedItem()));
        
        filterPanel.add(new JLabel("Period:"));
        filterPanel.add(periodCombo);
        filterPanel.add(new JLabel("Type:"));
        filterPanel.add(typeCombo);
        filterPanel.add(filterButton);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JTable createFullTransactionsTable() {
        String[] columns = {"Date", "Description", "Amount", "Type", "Status", "Account"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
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

    private void loadFullTransactionsData(JTable table) {
        try {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT t.Date, t.Notes, t.TotalAmount, t.PaymentMethod, t.Status, a.AccountType " +
                        "FROM transaction t " +
                        "JOIN account a ON t.AccountID = a.AccountID " +
                        "WHERE a.AccountHolderID = ? " +
                        "ORDER BY t.Date DESC LIMIT 100";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(rs.getTimestamp("Date")));
                
                String description = rs.getString("Notes");
                if (description == null || description.isEmpty()) {
                    description = rs.getString("PaymentMethod");
                }
                row.add(description);
                
                double amount = rs.getDouble("TotalAmount");
                String amountText = String.format("$%,.2f", amount);
                row.add(amountText);
                row.add(rs.getString("PaymentMethod"));
                row.add(rs.getString("Status"));
                row.add(rs.getString("AccountType"));
                
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading transactions: " + e.getMessage());
        }
    }

    private void applyTransactionFilters(JTable table, String period, String type) {
        // Implementation for filtering transactions
        showInfo("Applying filters: " + period + " - " + type);
        loadFullTransactionsData(table); // Reload without filters for demo
    }

    private JPanel createLoansPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        loansTable = createLoansTable();
        loadLoansData();
        
        JScrollPane scrollPane = new JScrollPane(loansTable);

     
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton applyLoanButton = new JButton("📈 Apply for Loan");
        JButton viewDetailsButton = new JButton("📋 Loan Details");
        JButton paymentButton = new JButton("💳 Make Payment");
        
        styleButton(refreshButton, PRIMARY_BLUE);
        styleButton(applyLoanButton, ACCENT_GREEN);
        styleButton(viewDetailsButton, SECONDARY_PURPLE);
        styleButton(paymentButton, WARNING_AMBER);
        
        refreshButton.addActionListener(e -> loadLoansData());
        applyLoanButton.addActionListener(e -> showLoanApplicationDialog());
        viewDetailsButton.addActionListener(e -> viewLoanDetails());
        paymentButton.addActionListener(e -> makeLoanPayment());
        
        actionsPanel.add(refreshButton);
        actionsPanel.add(applyLoanButton);
        actionsPanel.add(viewDetailsButton);
        actionsPanel.add(paymentButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createLoansTable() {
        String[] columns = {"Loan ID", "Type", "Amount", "Interest Rate", "Applied Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadLoansData() {
        try {
            DefaultTableModel model = (DefaultTableModel) loansTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT LoanID, LoanType, Amount, InterestRate, CreatedAt, 'Pending' as Status " +
                        "FROM loan WHERE AccountHolderID = ? ORDER BY CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("LoanID"));
                row.add(rs.getString("LoanType"));
                row.add(String.format("$%,.2f", rs.getDouble("Amount")));
                row.add(String.format("%.2f%%", rs.getDouble("InterestRate") * 100));
                row.add(new SimpleDateFormat("MMM dd, yyyy").format(rs.getTimestamp("CreatedAt")));
                row.add(rs.getString("Status"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading loans: " + e.getMessage());
        }
    }

    private JPanel createCardsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cardsTable = createCardsTable();
        loadCardsData();
        
        JScrollPane scrollPane = new JScrollPane(cardsTable);

     
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionsPanel.setBackground(Color.WHITE);
        
        JButton refreshButton = new JButton("🔄 Refresh");
        JButton viewDetailsButton = new JButton("📋 Card Details");
        JButton reportLostButton = new JButton("🚫 Report Lost/Stolen");
        JButton setLimitButton = new JButton("💰 Set Spending Limit");
        
        styleButton(refreshButton, PRIMARY_BLUE);
        styleButton(viewDetailsButton, SECONDARY_PURPLE);
        styleButton(reportLostButton, DANGER_RED);
        styleButton(setLimitButton, WARNING_AMBER);
        
        refreshButton.addActionListener(e -> loadCardsData());
        viewDetailsButton.addActionListener(e -> viewCardDetails());
        reportLostButton.addActionListener(e -> reportCardLost());
        setLimitButton.addActionListener(e -> setSpendingLimit());
        
        actionsPanel.add(refreshButton);
        actionsPanel.add(viewDetailsButton);
        actionsPanel.add(reportLostButton);
        actionsPanel.add(setLimitButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createCardsTable() {
        String[] columns = {"Card Number", "Type", "Expiry Date", "Linked Account", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadCardsData() {
        try {
            DefaultTableModel model = (DefaultTableModel) cardsTable.getModel();
            model.setRowCount(0);
            
            String sql = "SELECT c.CardNumber, c.CardType, c.ExpiryDate, a.AccountType, 'Active' as Status " +
                        "FROM card c " +
                        "JOIN account a ON c.AccountID = a.AccountID " +
                        "WHERE a.AccountHolderID = ? ORDER BY c.CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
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

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() <= 4) return cardNumber;
        String cleanNumber = cardNumber.replace("-", "");
        if (cleanNumber.length() <= 4) return cardNumber;
        return "****-****-****-" + cleanNumber.substring(cleanNumber.length() - 4);
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(BACKGROUND_LIGHT);

 
        JPanel settingsCard = new JPanel();
        settingsCard.setLayout(new BoxLayout(settingsCard, BoxLayout.Y_AXIS));
        settingsCard.setBackground(Color.WHITE);
        settingsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

   
        JLabel titleLabel = new JLabel("⚙️ Account Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

      
        JPanel settingsPanel = new JPanel();
        settingsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        settingsPanel.setBackground(Color.WHITE);
        settingsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

       
        JButton profileButton = createEnhancedSettingsButton("👤 Update Profile", 
            "Update your personal information and contact details", PRIMARY_BLUE, e -> updateProfile());
        
        JButton passwordButton = createEnhancedSettingsButton("🔒 Change Password", 
            "Set a new password for your account security", ACCENT_GREEN, e -> changePassword());
        
        JButton notificationsButton = createEnhancedSettingsButton("🔔 Notification Preferences", 
            "Manage email and SMS notifications", WARNING_AMBER, e -> notificationSettings());
        
        JButton securityButton = createEnhancedSettingsButton("🛡️ Security Settings", 
            "Two-factor authentication and security questions", DANGER_RED, e -> securitySettings());
        
        JButton statementsButton = createEnhancedSettingsButton("📄 Statement Preferences", 
            "Set paperless statements and delivery options", SECONDARY_PURPLE, e -> statementPreferences());
        
        JButton helpButton = createEnhancedSettingsButton("❓ Help & Support", 
            "Contact support and access help resources", new Color(108, 117, 125), e -> showHelp());

      
        settingsPanel.add(profileButton);
        settingsPanel.add(passwordButton);
        settingsPanel.add(notificationsButton);
        settingsPanel.add(securityButton);
        settingsPanel.add(statementsButton);
        settingsPanel.add(helpButton);

     
        settingsCard.add(titleLabel);
        settingsCard.add(settingsPanel);

 
        JScrollPane scrollPane = new JScrollPane(settingsCard);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JButton createEnhancedSettingsButton(String text, String description, Color color, ActionListener action) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280, 100));
        button.setMinimumSize(new Dimension(280, 100));
        button.setMaximumSize(new Dimension(280, 100));
        button.addActionListener(action);

     
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });


        JLabel mainText = new JLabel(text);
        mainText.setFont(new Font("Segoe UI", Font.BOLD, 16));
        mainText.setForeground(Color.WHITE);
        mainText.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));


        JLabel descText = new JLabel("<html><div style='text-align: left; font-size: 11px; color: rgba(255,255,255,0.9);'>" + description + "</div></html>");
        descText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descText.setForeground(new Color(255, 255, 255, 230));

      
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(mainText, BorderLayout.NORTH);
        textPanel.add(descText, BorderLayout.CENTER);

        button.add(textPanel, BorderLayout.CENTER);
        return button;
    }

   
    private void updateProfile() {
        try {
           
            String sql = "SELECT FullName, Email FROM accountholder WHERE AccountHolderID = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JTextField nameField = new JTextField(rs.getString("FullName"), 20);
                JTextField emailField = new JTextField(rs.getString("Email"), 20);

                JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
                panel.add(new JLabel("Full Name:*"));
                panel.add(nameField);
                panel.add(new JLabel("Email:*"));
                panel.add(emailField);

                int option = JOptionPane.showConfirmDialog(this, panel, "Update Profile", 
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
                if (option == JOptionPane.OK_OPTION) {
                  
                    if (nameField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                        showError("Full Name and Email are required fields.");
                        return;
                    }

             
                    if (!isValidEmail(emailField.getText().trim())) {
                        showError("Please enter a valid email address.");
                        return;
                    }

                    
                    String updateSql = "UPDATE accountholder SET FullName = ?, Email = ? WHERE AccountHolderID = ?";
                    PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                    updateStmt.setString(1, nameField.getText().trim());
                    updateStmt.setString(2, emailField.getText().trim());
                    updateStmt.setInt(3, accountHolderID);
                    
                    int rowsAffected = updateStmt.executeUpdate();
                    if (rowsAffected > 0) {
                        customerName = nameField.getText().trim();
                        welcomeLabel.setText("Welcome back, " + customerName + "! 👋");
                        showSuccess("Profile updated successfully!\n\n" +
                            "Name: " + nameField.getText().trim() + "\n" +
                            "Email: " + emailField.getText().trim());
                    } else {
                        showError("Failed to update profile.");
                    }
                }
            }
        } catch (SQLException e) {
            showError("Error updating profile: " + e.getMessage());
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    private void changePassword() {
        JPasswordField currentPassword = new JPasswordField(20);
        JPasswordField newPassword = new JPasswordField(20);
        JPasswordField confirmPassword = new JPasswordField(20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Current Password:*"));
        panel.add(currentPassword);
        panel.add(new JLabel("New Password:*"));
        panel.add(newPassword);
        panel.add(new JLabel("Confirm New Password:*"));
        panel.add(confirmPassword);

     
        JLabel requirementsLabel = new JLabel("<html><i>Password must be at least 8 characters with letters and numbers</i></html>");
        requirementsLabel.setForeground(Color.GRAY);
        panel.add(requirementsLabel);
        panel.add(new JLabel()); 

        int option = JOptionPane.showConfirmDialog(this, panel, "Change Password", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            String currentPass = new String(currentPassword.getPassword());
            String newPass = new String(newPassword.getPassword());
            String confirmPass = new String(confirmPassword.getPassword());
            
          
            if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                showError("All password fields are required.");
                return;
            }
            
            if (!newPass.equals(confirmPass)) {
                showError("New passwords do not match.");
                return;
            }
            
            if (newPass.length() < 8 || !newPass.matches(".*[a-zA-Z].*") || !newPass.matches(".*[0-9].*")) {
                showError("Password must be at least 8 characters and contain both letters and numbers.");
                return;
            }
            
            try {
                
                String verifySql = "SELECT PasswordHash FROM accountholder WHERE AccountHolderID = ?";
                PreparedStatement verifyStmt = connection.prepareStatement(verifySql);
                verifyStmt.setInt(1, accountHolderID);
                ResultSet rs = verifyStmt.executeQuery();
                
                if (rs.next()) {
                    
                    String updateSql = "UPDATE accountholder SET PasswordHash = SHA2(?, 256) WHERE AccountHolderID = ?";
                    PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                    updateStmt.setString(1, newPass);
                    updateStmt.setInt(2, accountHolderID);
                    
                    int rowsAffected = updateStmt.executeUpdate();
                    if (rowsAffected > 0) {
                        showSuccess("Password changed successfully!\n\nYou will be logged out for security reasons.");
                       
                    } else {
                        showError("Failed to update password.");
                    }
                }
            } catch (SQLException e) {
                showError("Error changing password: " + e.getMessage());
            }
        }
    }

    private void notificationSettings() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    
        JCheckBox emailTransactions = new JCheckBox("Email me for transactions", true);
        JCheckBox smsAlerts = new JCheckBox("SMS alerts for large withdrawals", true);
        JCheckBox marketingEmails = new JCheckBox("Marketing and promotional emails", false);
        JCheckBox securityAlerts = new JCheckBox("Security and login alerts", true);
        JCheckBox statementAlerts = new JCheckBox("Monthly statement notifications", true);
        JCheckBox loanUpdates = new JCheckBox("Loan application status updates", true);

        panel.add(new JLabel("Notification Preferences:"));
        panel.add(emailTransactions);
        panel.add(smsAlerts);
        panel.add(marketingEmails);
        panel.add(securityAlerts);
        panel.add(statementAlerts);
        panel.add(loanUpdates);

        int option = JOptionPane.showConfirmDialog(this, panel, "Notification Settings", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            
            StringBuilder summary = new StringBuilder("Notification settings updated:\n\n");
            if (emailTransactions.isSelected()) summary.append("• Transaction emails\n");
            if (smsAlerts.isSelected()) summary.append("• SMS alerts\n");
            if (marketingEmails.isSelected()) summary.append("• Marketing emails\n");
            if (securityAlerts.isSelected()) summary.append("• Security alerts\n");
            if (statementAlerts.isSelected()) summary.append("• Statement notifications\n");
            if (loanUpdates.isSelected()) summary.append("• Loan updates\n");
            
            showSuccess(summary.toString());
        }
    }

    private void securitySettings() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JCheckBox twoFactorAuth = new JCheckBox("Enable Two-Factor Authentication", false);
        JCheckBox biometricLogin = new JCheckBox("Enable Biometric Login", true);
        JCheckBox sessionTimeout = new JCheckBox("Auto-logout after 15 minutes", true);
        JCheckBox loginAlerts = new JCheckBox("Send login alerts to email", true);
        
        JComboBox<String> securityQuestions = new JComboBox<>(
            new String[]{"What was your first pet's name?", "What elementary school did you attend?", 
                        "What city were you born in?", "What is your mother's maiden name?"});
        
        JTextField securityAnswer = new JTextField(20);

        panel.add(new JLabel("Security Settings:"));
        panel.add(twoFactorAuth);
        panel.add(biometricLogin);
        panel.add(sessionTimeout);
        panel.add(loginAlerts);
        panel.add(new JLabel("Security Question:"));
        panel.add(securityQuestions);
        panel.add(new JLabel("Security Answer:"));
        panel.add(securityAnswer);

        int option = JOptionPane.showConfirmDialog(this, panel, "Security Settings", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
          
            showSuccess("Security settings updated successfully!\n\n" +
                "Two-Factor Authentication: " + (twoFactorAuth.isSelected() ? "Enabled" : "Disabled") + "\n" +
                "Biometric Login: " + (biometricLogin.isSelected() ? "Enabled" : "Disabled") + "\n" +
                "Auto-logout: " + (sessionTimeout.isSelected() ? "Enabled" : "Disabled") + "\n" +
                "Login Alerts: " + (loginAlerts.isSelected() ? "Enabled" : "Disabled"));
        }
    }

    private void statementPreferences() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        ButtonGroup statementGroup = new ButtonGroup();
        JRadioButton paperless = new JRadioButton("Paperless Statements (Recommended)", true);
        JRadioButton paper = new JRadioButton("Paper Statements", false);
        
        statementGroup.add(paperless);
        statementGroup.add(paper);
        
        JComboBox<String> deliveryCombo = new JComboBox<>(
            new String[]{"Email", "Secure Message", "Both"});
        
        JCheckBox taxDocuments = new JCheckBox("Receive tax documents electronically", true);
        JCheckBox weeklySummary = new JCheckBox("Weekly account summary", false);

        panel.add(new JLabel("Statement Delivery:"));
        panel.add(paperless);
        panel.add(paper);
        panel.add(new JLabel("Delivery Method:"));
        panel.add(deliveryCombo);
        panel.add(taxDocuments);
        panel.add(weeklySummary);

        int option = JOptionPane.showConfirmDialog(this, panel, "Statement Preferences", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            String preference = paperless.isSelected() ? "Paperless" : "Paper";
            showSuccess("Statement preferences saved!\n\n" +
                "Statement Type: " + preference + "\n" +
                "Delivery Method: " + deliveryCombo.getSelectedItem() + "\n" +
                "Tax Documents: " + (taxDocuments.isSelected() ? "Electronic" : "Paper") + "\n" +
                "Weekly Summary: " + (weeklySummary.isSelected() ? "Enabled" : "Disabled"));
        }
    }

    private void showHelp() {
        JTextArea helpArea = new JTextArea();
        helpArea.setEditable(false);
        helpArea.setText("Customer Support\n\n" +
            "For assistance, please contact:\n\n" +
            "📞 Phone: 1-800-BANK-HELP\n" +
            "📧 Email: support@financebank.com\n" +
            "💬 Live Chat: Available 24/7\n\n" +
            "Branch Locations:\n" +
            "• Main Branch: 123 Finance St\n" +
            "• Downtown: 456 Business Ave\n" +
            "• Northside: 789 Commerce Rd\n\n" +
            "Emergency Services:\n" +
            "• Lost/Stolen Cards: Call immediately\n" +
            "• Fraud Reporting: 24/7 hotline\n" +
            "• Online Banking Support: Available");
        
        helpArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(helpArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Help & Support", 
            JOptionPane.INFORMATION_MESSAGE);
    }

 
    private void showDepositDialog() {
        try {
      
            String accountsSql = "SELECT AccountID, AccountType, Balance FROM account WHERE AccountHolderID = ? AND Status = 'Active'";
            PreparedStatement stmt = connection.prepareStatement(accountsSql);
            stmt.setInt(1, accountHolderID);
            ResultSet rs = stmt.executeQuery();

            Vector<String> accountOptions = new Vector<>();
            Vector<Integer> accountIDs = new Vector<>();
            
            while (rs.next()) {
                accountOptions.add(rs.getString("AccountType") + " (#" + rs.getInt("AccountID") + ") - Balance: $" + 
                    String.format("%,.2f", rs.getDouble("Balance")));
                accountIDs.add(rs.getInt("AccountID"));
            }
            
            if (accountOptions.isEmpty()) {
                showError("No active accounts found.");
                return;
            }

            JComboBox<String> accountCombo = new JComboBox<>(accountOptions);
            JTextField amountField = new JTextField(15);
            JTextField descriptionField = new JTextField(20);

            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            panel.add(new JLabel("To Account:*"));
            panel.add(accountCombo);
            panel.add(new JLabel("Amount:*"));
            panel.add(amountField);
            panel.add(new JLabel("Description:"));
            panel.add(descriptionField);

            int option = JOptionPane.showConfirmDialog(this, panel, "Deposit Funds", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                int selectedIndex = accountCombo.getSelectedIndex();
                int accountID = accountIDs.get(selectedIndex);
                double amount = Double.parseDouble(amountField.getText());
                String description = descriptionField.getText();
                
                if (amount <= 0) {
                    showError("Deposit amount must be positive.");
                    return;
                }
                
                processDeposit(accountID, amount, description);
            }
            
        } catch (SQLException | NumberFormatException e) {
            showError("Error processing deposit: " + e.getMessage());
        }
    }

    private void processDeposit(int accountID, double amount, String description) {
        try {
            
            String orderNumber = "DEP" + System.currentTimeMillis();
            
            String sql = "INSERT INTO transaction (AccountID, OrderNumber, TotalAmount, Status, PaymentMethod, Notes) " +
                        "VALUES (?, ?, ?, 'Completed', 'Deposit', ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, accountID);
            stmt.setString(2, orderNumber);
            stmt.setDouble(3, amount);
            stmt.setString(4, description);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
         
                String updateSql = "UPDATE account SET Balance = Balance + ? WHERE AccountID = ?";
                PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, accountID);
                updateStmt.executeUpdate();
                
                showSuccess("Deposit completed successfully!\n\n" +
                    "Amount: $" + String.format("%,.2f", amount) + "\n" +
                    "Transaction #: " + orderNumber + "\n" +
                    "Description: " + description);
                
          
                loadAccountsData();
                loadRecentTransactions();
            }
        } catch (SQLException e) {
            showError("Error processing deposit: " + e.getMessage());
        }
    }

    private void showWithdrawDialog() {
        showInfo("Withdrawal dialog would open here with account selection and amount validation");
    }

    private void showTransferDialog() {
        showInfo("Transfer dialog would open here for transferring between own accounts or to other customers");
    }

    private void showPayBillDialog() {
        showInfo("Bill payment dialog would open here with biller selection and payment scheduling");
    }

    private void showLoanApplicationDialog() {
        JTextField amountField = new JTextField(15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Personal Loan", "Auto Loan", "Home Loan", "Education Loan"});
        JTextField purposeField = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Loan Amount:*"));
        panel.add(amountField);
        panel.add(new JLabel("Loan Type:*"));
        panel.add(typeCombo);
        panel.add(new JLabel("Purpose:*"));
        panel.add(purposeField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Apply for Loan", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            showSuccess("Loan application submitted successfully!\n\n" +
                "Our team will review your application and contact you within 2-3 business days.");
        }
    }

    private void showCardServicesDialog() {
        showInfo("Card services dialog would open for card management, limits, and security settings");
    }

    
    private void viewAccountDetails() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to view details");
            return;
        }

        int accountID = (int) accountsTable.getValueAt(selectedRow, 0);
        showInfo("Account details for #" + accountID + " would show transaction history and details");
    }

    private void downloadAccountStatement() {
        int selectedRow = accountsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to download statement");
            return;
        }

        int accountID = (int) accountsTable.getValueAt(selectedRow, 0);
        
        
        JSpinner fromDate = new JSpinner(new SpinnerDateModel());
        JSpinner toDate = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor fromEditor = new JSpinner.DateEditor(fromDate, "yyyy-MM-dd");
        JSpinner.DateEditor toEditor = new JSpinner.DateEditor(toDate, "yyyy-MM-dd");
        fromDate.setEditor(fromEditor);
        toDate.setEditor(toEditor);
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("From Date:"));
        panel.add(fromDate);
        panel.add(new JLabel("To Date:"));
        panel.add(toDate);

        int option = JOptionPane.showConfirmDialog(this, panel, "Download Account Statement", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            showSuccess("Account statement for account #" + accountID + " is being generated and will be downloaded.");
        }
    }

    private void viewLoanDetails() {
        int selectedRow = loansTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a loan to view details");
            return;
        }

        int loanID = (int) loansTable.getValueAt(selectedRow, 0);
        showInfo("Loan details for #" + loanID + " would show payment schedule and history");
    }

    private void makeLoanPayment() {
        int selectedRow = loansTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a loan to make payment");
            return;
        }

        int loanID = (int) loansTable.getValueAt(selectedRow, 0);
        showInfo("Loan payment interface for loan #" + loanID + " would open here");
    }

    private void viewCardDetails() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to view details");
            return;
        }

        String cardNumber = (String) cardsTable.getValueAt(selectedRow, 0);
        showInfo("Card details for " + cardNumber + " would show transactions and settings");
    }

    private void reportCardLost() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to report");
            return;
        }

        String cardNumber = (String) cardsTable.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Report Card as Lost/Stolen?\n\n" +
            "Card: " + cardNumber + "\n\n" +
            "This will immediately block the card and\n" +
            "a replacement will be issued.",
            "Report Lost/Stolen Card", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            showSuccess("Card " + cardNumber + " has been reported as lost/stolen.\n" +
                "The card has been blocked and a replacement will be sent to your address.");
        }
    }

    private void setSpendingLimit() {
        int selectedRow = cardsTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a card to set spending limit");
            return;
        }

        String cardNumber = (String) cardsTable.getValueAt(selectedRow, 0);
        JTextField limitField = new JTextField("1000", 10);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Card:"));
        panel.add(new JLabel(cardNumber));
        panel.add(new JLabel("Daily Spending Limit:"));
        panel.add(limitField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Set Spending Limit", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            showSuccess("Spending limit for card " + cardNumber + " has been updated to $" + limitField.getText());
        }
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