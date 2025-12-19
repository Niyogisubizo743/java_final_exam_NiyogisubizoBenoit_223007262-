package com.ui.panels;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Vector;

public class ManagerPanel extends JPanel {

    private static final Color PRIMARY_BLUE = new Color(0, 64, 133);
    private static final Color BACKGROUND_LIGHT = new Color(248, 249, 250);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final Color SUCCESS_GREEN = new Color(40, 167, 69);
    private static final Color WARNING_AMBER = new Color(255, 193, 7);
    private static final Color SECONDARY_GRAY = new Color(108, 117, 125);
    
    private Connection connection;
    private int managerID;
    private JTabbedPane tabbedPane;

    public ManagerPanel(int accountHolderID) {
        this.managerID = accountHolderID;
        initializeDatabaseConnection();
        initializeUI();
    }

    private void initializeDatabaseConnection() {
        try {
       
            String url = "jdbc:mysql://localhost:3306/financemanagementsystem";
            String user = "root"; 
            String password = "newpassword"; 
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage(), 
                "Connection Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(BACKGROUND_LIGHT);

     
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

      
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🏢 Branch Management", createBranchPanel());
        tabbedPane.addTab("👥 User Management", createUserPanel());
        tabbedPane.addTab("💰 Loan Overview", createLoanPanel());
        tabbedPane.addTab("💳 Account Overview", createAccountPanel());
        tabbedPane.addTab("📊 System Analytics", createAnalyticsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        header.setPreferredSize(new Dimension(800, 70));

        JLabel title = new JLabel("Finance Management System - Manager Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        
        String managerName = getManagerName();
        JLabel welcomeLabel = new JLabel("Welcome, " + managerName + " 👋");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        header.add(title, BorderLayout.WEST);
        header.add(welcomeLabel, BorderLayout.EAST);

        return header;
    }

    private String getManagerName() {
        try {
            String sql = "SELECT FullName FROM accountholder WHERE AccountHolderID = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, managerID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("FullName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Manager";
    }

 
    private JPanel createBranchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

      
        JTable branchTable = createBranchTable();
        JScrollPane scrollPane = new JScrollPane(branchTable);

      
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton updateBtn = new JButton("✏️ Update Branch");
        JButton addBtn = new JButton("➕ Add Branch");
        JButton assignManagerBtn = new JButton("👨‍💼 Assign Manager");
        
     
        styleButton(refreshBtn, PRIMARY_BLUE);
        styleButton(updateBtn, WARNING_AMBER);
        styleButton(addBtn, SUCCESS_GREEN);
        styleButton(assignManagerBtn, new Color(151, 117, 250));
        
        refreshBtn.addActionListener(e -> refreshBranchTable(branchTable));
        updateBtn.addActionListener(e -> updateBranchDialog(branchTable));
        addBtn.addActionListener(e -> addNewBranchDialog());
        assignManagerBtn.addActionListener(e -> assignManagerDialog(branchTable));

        buttonPanel.add(refreshBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(assignManagerBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createBranchTable() {
        String[] columns = {"BranchID", "Name", "Address", "Capacity", "Manager", "Contact"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
           
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadBranchData(model);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadBranchData(DefaultTableModel model) {
        try {
            model.setRowCount(0); 
            
            String sql = "SELECT b.BranchID, b.Name, b.Address, b.Capacity, " +
                        "a.FullName as ManagerName, b.Contact " +
                        "FROM branch b LEFT JOIN accountholder a ON b.ManagerID = a.AccountHolderID " +
                        "ORDER BY b.BranchID";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("BranchID"));
                row.add(rs.getString("Name"));
                row.add(rs.getString("Address"));
                row.add(rs.getInt("Capacity"));
                row.add(rs.getString("ManagerName") != null ? rs.getString("ManagerName") : "Not Assigned");
                row.add(rs.getString("Contact"));
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading branch data: " + e.getMessage());
        }
    }

  
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        
        JTable userTable = createUserTable();
        JScrollPane scrollPane = new JScrollPane(userTable);

       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton addUserBtn = new JButton("➕ Add User");
        JButton changeRoleBtn = new JButton("🔄 Change Role");
        JButton resetPasswordBtn = new JButton("🔑 Reset Password");
        JButton deleteBtn = new JButton("🗑️ Delete User");
        
    
        styleButton(refreshBtn, PRIMARY_BLUE);
        styleButton(addUserBtn, SUCCESS_GREEN);
        styleButton(changeRoleBtn, WARNING_AMBER);
        styleButton(resetPasswordBtn, new Color(32, 201, 151));
        styleButton(deleteBtn, DANGER_RED);

        refreshBtn.addActionListener(e -> refreshUserTable(userTable));
        addUserBtn.addActionListener(e -> addNewUserDialog());
        changeRoleBtn.addActionListener(e -> changeUserRoleDialog(userTable));
        resetPasswordBtn.addActionListener(e -> resetUserPasswordDialog(userTable));
        deleteBtn.addActionListener(e -> deleteUserDialog(userTable));

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addUserBtn);
        buttonPanel.add(changeRoleBtn);
        buttonPanel.add(resetPasswordBtn);
        buttonPanel.add(deleteBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createUserTable() {
        String[] columns = {"ID", "Username", "Full Name", "Email", "Role", "Last Login", "Created At"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
          
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        loadUserData(model);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadUserData(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            
            String sql = "SELECT AccountHolderID, Username, FullName, Email, Role, LastLogin, CreatedAt " +
                        "FROM accountholder ORDER BY CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AccountHolderID"));
                row.add(rs.getString("Username"));
                row.add(rs.getString("FullName"));
                row.add(rs.getString("Email"));
                row.add(rs.getString("Role"));
                row.add(rs.getTimestamp("LastLogin") != null ? rs.getTimestamp("LastLogin").toString() : "Never");
                row.add(rs.getTimestamp("CreatedAt").toString());
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading user data: " + e.getMessage());
        }
    }

    private JPanel createLoanPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

     
        JTable loanTable = createLoanTable();
        JScrollPane scrollPane = new JScrollPane(loanTable);

      
        JPanel summaryPanel = createLoanSummaryPanel();

    
        JButton refreshBtn = new JButton("🔄 Refresh Loan Data");
        styleButton(refreshBtn, PRIMARY_BLUE);
        refreshBtn.addActionListener(e -> refreshLoanData(loanTable, summaryPanel));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(refreshBtn);

        panel.add(summaryPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createLoanTable() {
        String[] columns = {"LoanID", "Customer", "Loan Type", "Amount", "Interest Rate", "Created Date", "Branch"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        loadLoanData(model);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadLoanData(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            
            String sql = "SELECT l.LoanID, a.FullName, l.LoanType, l.Amount, l.InterestRate, " +
                        "l.CreatedAt, b.Name as BranchName " +
                        "FROM loan l " +
                        "JOIN accountholder a ON l.AccountHolderID = a.AccountHolderID " +
                        "LEFT JOIN loanbranch lb ON l.LoanID = lb.LoanID " +
                        "LEFT JOIN branch b ON lb.BranchID = b.BranchID " +
                        "ORDER BY l.CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("LoanID"));
                row.add(rs.getString("FullName"));
                row.add(rs.getString("LoanType"));
                row.add(String.format("$%,.2f", rs.getDouble("Amount")));
                row.add(String.format("%.2f%%", rs.getDouble("InterestRate") * 100));
                row.add(rs.getTimestamp("CreatedAt").toString());
                row.add(rs.getString("BranchName") != null ? rs.getString("BranchName") : "Not Assigned");
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading loan data: " + e.getMessage());
        }
    }

    private JPanel createLoanSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("📈 Loan Summary"));
        panel.setBackground(Color.WHITE);

        try {
        
            String totalSql = "SELECT COUNT(*) as total, COALESCE(SUM(Amount), 0) as totalAmount FROM loan";
            PreparedStatement stmt = connection.prepareStatement(totalSql);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JPanel totalLoans = createSummaryPanel("Total Loans", rs.getString("total"), PRIMARY_BLUE, "📊");
                JPanel totalAmount = createSummaryPanel("Total Amount", String.format("$%,.2f", rs.getDouble("totalAmount")), SUCCESS_GREEN, "💰");
                
            
                String avgSql = "SELECT AVG(InterestRate) as avgRate FROM loan";
                stmt = connection.prepareStatement(avgSql);
                rs = stmt.executeQuery();
                rs.next();
                JPanel avgRate = createSummaryPanel("Avg Interest", String.format("%.2f%%", rs.getDouble("avgRate") * 100), WARNING_AMBER, "📈");
                
               
                String recentSql = "SELECT COUNT(*) as recent FROM loan WHERE CreatedAt >= DATE_SUB(NOW(), INTERVAL 30 DAY)";
                stmt = connection.prepareStatement(recentSql);
                rs = stmt.executeQuery();
                rs.next();
                JPanel recentLoans = createSummaryPanel("Recent (30d)", rs.getString("recent"), new Color(151, 117, 250), "🆕");

                panel.add(totalLoans);
                panel.add(totalAmount);
                panel.add(avgRate);
                panel.add(recentLoans);
            }
        } catch (SQLException e) {
            showError("Error loading loan summary: " + e.getMessage());
        }

        return panel;
    }

 
    private JPanel createAccountPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

     
        JTable accountTable = createAccountTable();
        JScrollPane scrollPane = new JScrollPane(accountTable);

     
        JPanel summaryPanel = createAccountSummaryPanel();

     
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton refreshBtn = new JButton("🔄 Refresh");
        JButton updateStatusBtn = new JButton("🔄 Update Status");
        
        styleButton(refreshBtn, PRIMARY_BLUE);
        styleButton(updateStatusBtn, WARNING_AMBER);
        
        refreshBtn.addActionListener(e -> refreshAccountTable(accountTable));
        updateStatusBtn.addActionListener(e -> updateAccountStatusDialog(accountTable));

        buttonPanel.add(refreshBtn);
        buttonPanel.add(updateStatusBtn);

        panel.add(summaryPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JTable createAccountTable() {
        String[] columns = {"AccountID", "Account Holder", "Type", "Balance", "Status", "Created Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        loadAccountData(model);
        
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setRowHeight(25);
        return table;
    }

    private void loadAccountData(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            
            String sql = "SELECT a.AccountID, ah.FullName, a.AccountType, a.Balance, a.Status, a.CreatedAt " +
                        "FROM account a " +
                        "JOIN accountholder ah ON a.AccountHolderID = ah.AccountHolderID " +
                        "ORDER BY a.CreatedAt DESC";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("AccountID"));
                row.add(rs.getString("FullName"));
                row.add(rs.getString("AccountType"));
                row.add(String.format("$%,.2f", rs.getDouble("Balance")));
                row.add(rs.getString("Status"));
                row.add(rs.getTimestamp("CreatedAt").toString());
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError("Error loading account data: " + e.getMessage());
        }
    }

    private JPanel createAccountSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("💳 Account Summary"));
        panel.setBackground(Color.WHITE);

        try {
           
            String totalSql = "SELECT COUNT(*) as total, COALESCE(SUM(Balance), 0) as totalBalance FROM account";
            PreparedStatement stmt = connection.prepareStatement(totalSql);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                JPanel totalAccounts = createSummaryPanel("Total Accounts", rs.getString("total"), PRIMARY_BLUE, "🏦");
                JPanel totalBalance = createSummaryPanel("Total Balance", String.format("$%,.2f", rs.getDouble("totalBalance")), SUCCESS_GREEN, "💰");
                
                
                String activeSql = "SELECT COUNT(*) as active FROM account WHERE Status = 'Active'";
                stmt = connection.prepareStatement(activeSql);
                rs = stmt.executeQuery();
                rs.next();
                JPanel activeAccounts = createSummaryPanel("Active Accounts", rs.getString("active"), new Color(32, 201, 151), "✅");
                
             
                String typeSql = "SELECT COUNT(*) as types FROM (SELECT DISTINCT AccountType FROM account) as t";
                stmt = connection.prepareStatement(typeSql);
                rs = stmt.executeQuery();
                rs.next();
                JPanel accountTypes = createSummaryPanel("Account Types", rs.getString("types"), new Color(151, 117, 250), "📋");

                panel.add(totalAccounts);
                panel.add(totalBalance);
                panel.add(activeAccounts);
                panel.add(accountTypes);
            }
        } catch (SQLException e) {
            showError("Error loading account summary: " + e.getMessage());
        }

        return panel;
    }


    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

     
        JTextArea analyticsArea = new JTextArea();
        analyticsArea.setEditable(false);
        analyticsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        
        loadAnalyticsData(analyticsArea);

        JScrollPane scrollPane = new JScrollPane(analyticsArea);

       
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton auditBtn = new JButton("🔍 Run System Audit");
        JButton archiveBtn = new JButton("📦 Archive Records");
        JButton refreshBtn = new JButton("🔄 Refresh Analytics");
        JButton exportBtn = new JButton("📄 Export Report");
        
       
        styleButton(auditBtn, SECONDARY_GRAY);
        styleButton(archiveBtn, WARNING_AMBER);
        styleButton(refreshBtn, PRIMARY_BLUE);
        styleButton(exportBtn, new Color(32, 201, 151));
        
        auditBtn.addActionListener(e -> runSystemAudit());
        archiveBtn.addActionListener(e -> archiveOldRecordsDialog());
        refreshBtn.addActionListener(e -> loadAnalyticsData(analyticsArea));
        exportBtn.addActionListener(e -> exportAnalyticsReport());

        buttonPanel.add(auditBtn);
        buttonPanel.add(archiveBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

  

    private void refreshBranchTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadBranchData(model);
        showSuccess("Branch data refreshed successfully!");
    }

    private void updateBranchDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a branch to update.");
            return;
        }

        int branchID = (int) table.getValueAt(selectedRow, 0);
        String currentName = (String) table.getValueAt(selectedRow, 1);
        String currentAddress = (String) table.getValueAt(selectedRow, 2);
        int currentCapacity = (int) table.getValueAt(selectedRow, 3);
        String currentContact = (String) table.getValueAt(selectedRow, 5);

        JTextField nameField = new JTextField(currentName, 20);
        JTextField addressField = new JTextField(currentAddress, 20);
        JTextField capacityField = new JTextField(String.valueOf(currentCapacity), 10);
        JTextField contactField = new JTextField(currentContact, 15);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Branch Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Address:"));
        panel.add(addressField);
        panel.add(new JLabel("Capacity:"));
        panel.add(capacityField);
        panel.add(new JLabel("Contact:"));
        panel.add(contactField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Update Branch", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String sql = "UPDATE branch SET Name = ?, Address = ?, Capacity = ?, Contact = ? WHERE BranchID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, nameField.getText());
                stmt.setString(2, addressField.getText());
                stmt.setInt(3, Integer.parseInt(capacityField.getText()));
                stmt.setString(4, contactField.getText());
                stmt.setInt(5, branchID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Branch updated successfully!");
                    refreshBranchTable(table);
                }
            } catch (SQLException | NumberFormatException e) {
                showError("Error updating branch: " + e.getMessage());
            }
        }
    }

    private void addNewBranchDialog() {
        JTextField nameField = new JTextField(20);
        JTextField addressField = new JTextField(20);
        JTextField capacityField = new JTextField(10);
        JTextField contactField = new JTextField(15);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Branch Name:*"));
        panel.add(nameField);
        panel.add(new JLabel("Address:*"));
        panel.add(addressField);
        panel.add(new JLabel("Capacity:*"));
        panel.add(capacityField);
        panel.add(new JLabel("Contact:"));
        panel.add(contactField);

        int option = JOptionPane.showConfirmDialog(this, panel, "Add New Branch", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty() || addressField.getText().trim().isEmpty() || 
                capacityField.getText().trim().isEmpty()) {
                showError("Please fill in all required fields (marked with *)");
                return;
            }

            try {
                String sql = "INSERT INTO branch (Name, Address, Capacity, Contact) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, nameField.getText().trim());
                stmt.setString(2, addressField.getText().trim());
                stmt.setInt(3, Integer.parseInt(capacityField.getText().trim()));
                stmt.setString(4, contactField.getText().trim());
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("New branch added successfully!");
                    
                    refreshCurrentBranchTable();
                }
            } catch (SQLException | NumberFormatException e) {
                showError("Error adding branch: " + e.getMessage());
            }
        }
    }

    private void assignManagerDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a branch to assign a manager.");
            return;
        }

        int branchID = (int) table.getValueAt(selectedRow, 0);
        String branchName = (String) table.getValueAt(selectedRow, 1);

        try {
           
            String sql = "SELECT AccountHolderID, FullName, Role FROM accountholder WHERE Role IN ('Employee', 'Manager') ORDER BY FullName";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            Vector<String> managers = new Vector<>();
            Vector<Integer> managerIDs = new Vector<>();
            managers.add("-- No Manager --");
            managerIDs.add(null);

            while (rs.next()) {
                managers.add(rs.getString("FullName") + " (" + rs.getString("Role") + ")");
                managerIDs.add(rs.getInt("AccountHolderID"));
            }

            JComboBox<String> managerCombo = new JComboBox<>(managers);

            JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
            panel.add(new JLabel("Branch: " + branchName));
            panel.add(new JLabel("Select Manager:"));
            panel.add(managerCombo);

            int option = JOptionPane.showConfirmDialog(this, panel, "Assign Manager to Branch", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                int selectedIndex = managerCombo.getSelectedIndex();
                Integer managerID = managerIDs.get(selectedIndex);

                String updateSql = "UPDATE branch SET ManagerID = ? WHERE BranchID = ?";
                PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                if (managerID == null) {
                    updateStmt.setNull(1, Types.INTEGER);
                } else {
                    updateStmt.setInt(1, managerID);
                }
                updateStmt.setInt(2, branchID);
                
                int rowsAffected = updateStmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Manager assigned successfully!");
                    refreshBranchTable(table);
                }
            }
        } catch (SQLException e) {
            showError("Error assigning manager: " + e.getMessage());
        }
    }

    private void refreshUserTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadUserData(model);
        showSuccess("User data refreshed successfully!");
    }

    private void addNewUserDialog() {
        JTextField usernameField = new JTextField(20);
        JTextField fullNameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        
        String[] roles = {"Customer", "Employee", "Manager"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.add(new JLabel("Username:*"));
        panel.add(usernameField);
        panel.add(new JLabel("Full Name:*"));
        panel.add(fullNameField);
        panel.add(new JLabel("Email:*"));
        panel.add(emailField);
        panel.add(new JLabel("Password:*"));
        panel.add(passwordField);
        panel.add(new JLabel("Role:*"));
        panel.add(roleCombo);

        int option = JOptionPane.showConfirmDialog(this, panel, "Add New User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            String username = usernameField.getText().trim();
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

           
            if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("All fields are required!");
                return;
            }

            if (password.length() < 6) {
                showError("Password must be at least 6 characters long!");
                return;
            }

            try {
             
                String checkSql = "SELECT COUNT(*) as count FROM accountholder WHERE Username = ? OR Email = ?";
                PreparedStatement checkStmt = connection.prepareStatement(checkSql);
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next() && rs.getInt("count") > 0) {
                    showError("Username or email already exists! Please choose different ones.");
                    return;
                }

             
                String passwordHash = hashPassword(password);
                
                String insertSql = "INSERT INTO accountholder (Username, PasswordHash, Email, FullName, Role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement insertStmt = connection.prepareStatement(insertSql);
                insertStmt.setString(1, username);
                insertStmt.setString(2, passwordHash);
                insertStmt.setString(3, email);
                insertStmt.setString(4, fullName);
                insertStmt.setString(5, role);
                
                int rowsAffected = insertStmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("User created successfully!\n\nUsername: " + username + "\nRole: " + role + "\n\nPlease inform the user to change their password on first login.");
                    refreshCurrentUserTable();
                }
            } catch (SQLException e) {
                showError("Error creating user: " + e.getMessage());
            }
        }
    }

    private void changeUserRoleDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to change role.");
            return;
        }

        int userID = (int) table.getValueAt(selectedRow, 0);
        String currentRole = (String) table.getValueAt(selectedRow, 4);
        String userName = (String) table.getValueAt(selectedRow, 2);

        String[] roles = {"Customer", "Employee", "Manager"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setSelectedItem(currentRole);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.add(new JLabel("User: " + userName));
        panel.add(new JLabel("New Role:"));
        panel.add(roleCombo);

        int option = JOptionPane.showConfirmDialog(this, panel, "Change User Role", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String sql = "UPDATE accountholder SET Role = ? WHERE AccountHolderID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, (String) roleCombo.getSelectedItem());
                stmt.setInt(2, userID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("User role updated successfully!");
                    refreshUserTable(table);
                }
            } catch (SQLException e) {
                showError("Error updating user role: " + e.getMessage());
            }
        }
    }

    private void resetUserPasswordDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to reset password.");
            return;
        }

        int userID = (int) table.getValueAt(selectedRow, 0);
        String userName = (String) table.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to reset password for user: " + userName + "?\n" +
            "The new password will be set to 'default123'",
            "Confirm Password Reset", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String defaultPassword = "default123";
                String passwordHash = hashPassword(defaultPassword);
                
                String sql = "UPDATE accountholder SET PasswordHash = ? WHERE AccountHolderID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, passwordHash);
                stmt.setInt(2, userID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Password reset successfully!\nNew password: " + defaultPassword);
                }
            } catch (SQLException e) {
                showError("Error resetting password: " + e.getMessage());
            }
        }
    }

    private void deleteUserDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select a user to delete.");
            return;
        }

        int userID = (int) table.getValueAt(selectedRow, 0);
        String userName = (String) table.getValueAt(selectedRow, 2);

        
        if (userID == managerID) {
            showError("You cannot delete your own account!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "WARNING: This will permanently delete user: " + userName + "\n" +
            "This action cannot be undone!\n\n" +
            "Are you absolutely sure?",
            "Confirm User Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
               
                String sql = "DELETE FROM accountholder WHERE AccountHolderID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setInt(1, userID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("User deleted successfully!");
                    refreshUserTable(table);
                }
            } catch (SQLException e) {
                showError("Error deleting user: " + e.getMessage() + 
                    "\nNote: User might have associated records in other tables.");
            }
        }
    }

    private void refreshLoanData(JTable loanTable, JPanel summaryPanel) {
        refreshLoanTable(loanTable);
      
        showSuccess("Loan data refreshed successfully!");
    }

    private void refreshLoanTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadLoanData(model);
    }

    private void refreshAccountTable(JTable table) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadAccountData(model);
        showSuccess("Account data refreshed successfully!");
    }

    private void updateAccountStatusDialog(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Please select an account to update status.");
            return;
        }

        int accountID = (int) table.getValueAt(selectedRow, 0);
        String currentStatus = (String) table.getValueAt(selectedRow, 4);
        String accountHolder = (String) table.getValueAt(selectedRow, 1);

        String[] statuses = {"Active", "Closed", "Frozen"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(currentStatus);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.add(new JLabel("Account Holder: " + accountHolder));
        panel.add(new JLabel("Account ID: " + accountID));
        panel.add(new JLabel("New Status:"));
        panel.add(statusCombo);

        int option = JOptionPane.showConfirmDialog(this, panel, "Update Account Status", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (option == JOptionPane.OK_OPTION) {
            try {
                String sql = "UPDATE account SET Status = ? WHERE AccountID = ?";
                PreparedStatement stmt = connection.prepareStatement(sql);
                stmt.setString(1, (String) statusCombo.getSelectedItem());
                stmt.setInt(2, accountID);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showSuccess("Account status updated successfully!");
                    refreshAccountTable(table);
                }
            } catch (SQLException e) {
                showError("Error updating account status: " + e.getMessage());
            }
        }
    }

    private void loadAnalyticsData(JTextArea analyticsArea) {
        StringBuilder analytics = new StringBuilder();
        
        try {
            analytics.append("=== FINANCE MANAGEMENT SYSTEM ANALYTICS ===\n\n");
            
       
            String userStats = "SELECT Role, COUNT(*) as count FROM accountholder GROUP BY Role";
            PreparedStatement stmt = connection.prepareStatement(userStats);
            ResultSet rs = stmt.executeQuery();
            
            analytics.append("👥 USER STATISTICS:\n");
            int totalUsers = 0;
            while (rs.next()) {
                analytics.append(String.format("   %-10s: %3d users\n", rs.getString("Role"), rs.getInt("count")));
                totalUsers += rs.getInt("count");
            }
            analytics.append(String.format("   %-10s: %3d users\n", "TOTAL", totalUsers));
            
          
            String accountStats = "SELECT Status, COUNT(*) as count FROM account GROUP BY Status";
            stmt = connection.prepareStatement(accountStats);
            rs = stmt.executeQuery();
            
            analytics.append("\n🏦 ACCOUNT STATISTICS:\n");
            int totalAccounts = 0;
            while (rs.next()) {
                analytics.append(String.format("   %-10s: %3d accounts\n", rs.getString("Status"), rs.getInt("count")));
                totalAccounts += rs.getInt("count");
            }
            analytics.append(String.format("   %-10s: %3d accounts\n", "TOTAL", totalAccounts));
            
          
            String transactionStats = "SELECT Status, COUNT(*) as count, COALESCE(SUM(TotalAmount), 0) as total FROM transaction GROUP BY Status";
            stmt = connection.prepareStatement(transactionStats);
            rs = stmt.executeQuery();
            
            analytics.append("\n💳 TRANSACTION STATISTICS:\n");
            int totalTransactions = 0;
            double totalAmount = 0;
            while (rs.next()) {
                analytics.append(String.format("   %-10s: %3d transactions ($%9.2f)\n", 
                    rs.getString("Status"), rs.getInt("count"), rs.getDouble("total")));
                totalTransactions += rs.getInt("count");
                totalAmount += rs.getDouble("total");
            }
            analytics.append(String.format("   %-10s: %3d transactions ($%9.2f)\n", "TOTAL", totalTransactions, totalAmount));
            
          
            String branchStats = "SELECT COUNT(*) as branchCount, SUM(Capacity) as totalCapacity FROM branch";
            stmt = connection.prepareStatement(branchStats);
            rs = stmt.executeQuery();
            rs.next();
            analytics.append("\n🏢 BRANCH STATISTICS:\n");
            analytics.append(String.format("   Total Branches: %d\n", rs.getInt("branchCount")));
            analytics.append(String.format("   Total Capacity: %d\n", rs.getInt("totalCapacity")));
            
      
            String loanStats = "SELECT COUNT(*) as loanCount, COALESCE(SUM(Amount), 0) as totalLoans FROM loan";
            stmt = connection.prepareStatement(loanStats);
            rs = stmt.executeQuery();
            rs.next();
            analytics.append("\n💰 LOAN STATISTICS:\n");
            analytics.append(String.format("   Total Loans: %d\n", rs.getInt("loanCount")));
            analytics.append(String.format("   Total Amount: $%,.2f\n", rs.getDouble("totalLoans")));
            
            analytics.append("\n📅 Last Updated: " + new java.util.Date());
            
        } catch (SQLException e) {
            analytics.append("❌ Error loading analytics: " + e.getMessage());
        }
        
        analyticsArea.setText(analytics.toString());
    }

    private void runSystemAudit() {
        try {
            StringBuilder auditReport = new StringBuilder();
            auditReport.append("=== SYSTEM AUDIT REPORT ===\n\n");
            auditReport.append("Generated: ").append(new java.util.Date()).append("\n\n");
            
         
            String noAccountsSql = "SELECT COUNT(*) as count FROM accountholder ah " +
                                 "LEFT JOIN account a ON ah.AccountHolderID = a.AccountHolderID " +
                                 "WHERE a.AccountID IS NULL";
            PreparedStatement stmt = connection.prepareStatement(noAccountsSql);
            ResultSet rs = stmt.executeQuery();
            rs.next();
            auditReport.append("👤 Users without accounts: ").append(rs.getInt("count")).append("\n");
            
      
            String noManagerSql = "SELECT COUNT(*) as count FROM branch WHERE ManagerID IS NULL";
            stmt = connection.prepareStatement(noManagerSql);
            rs = stmt.executeQuery();
            rs.next();
            auditReport.append("🏢 Branches without managers: ").append(rs.getInt("count")).append("\n");
            
           
            String failedTxSql = "SELECT COUNT(*) as count FROM transaction WHERE Status = 'Failed'";
            stmt = connection.prepareStatement(failedTxSql);
            rs = stmt.executeQuery();
            rs.next();
            auditReport.append("❌ Failed transactions: ").append(rs.getInt("count")).append("\n");
         
            String frozenSql = "SELECT COUNT(*) as count FROM account WHERE Status = 'Frozen'";
            stmt = connection.prepareStatement(frozenSql);
            rs = stmt.executeQuery();
            rs.next();
            auditReport.append("❄️  Frozen accounts: ").append(rs.getInt("count")).append("\n");
            
           
            String dbSizeSql = "SELECT SUM(data_length + index_length) as size " +
                             "FROM information_schema.TABLES " +
                             "WHERE table_schema = 'financemanagementsystem'";
            stmt = connection.prepareStatement(dbSizeSql);
            rs = stmt.executeQuery();
            rs.next();
            double dbSizeMB = rs.getDouble("size") / (1024 * 1024);
            auditReport.append(String.format("💾 Database size: %.2f MB\n", dbSizeMB));
            
            auditReport.append("\n✅ Audit completed successfully!");
            
            JTextArea auditArea = new JTextArea(auditReport.toString());
            auditArea.setEditable(false);
            auditArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            JScrollPane scrollPane = new JScrollPane(auditArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, "System Audit Report", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (SQLException e) {
            showError("Error running system audit: " + e.getMessage());
        }
    }

    private void archiveOldRecordsDialog() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "This will archive records older than 1 year.\n" +
            "Archived records will be moved to backup tables.\n\n" +
            "This operation may take several minutes.\n" +
            "Continue?",
            "Archive Records", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
          
            JOptionPane.showMessageDialog(this,
                "Archive functionality would be implemented here.\n" +
                "In a production system, this would:\n" +
                "1. Create archive tables if they don't exist\n" +
                "2. Move old records to archive tables\n" +
                "3. Update indexes and optimize tables\n" +
                "4. Generate archive report",
                "Archive Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void exportAnalyticsReport() {
        try {
            StringBuilder report = new StringBuilder();
            report.append("Finance Management System - Analytics Report\n");
            report.append("Generated: ").append(new java.util.Date()).append("\n\n");
            
         
            String[] stats = {
                "SELECT 'Total Users' as metric, COUNT(*) as value FROM accountholder",
                "SELECT 'Total Accounts' as metric, COUNT(*) as value FROM account",
                "SELECT 'Total Branches' as metric, COUNT(*) as value FROM branch",
                "SELECT 'Total Loans' as metric, COUNT(*) as value FROM loan",
                "SELECT 'Total Transactions' as metric, COUNT(*) as value FROM transaction"
            };
            
            for (String sql : stats) {
                PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    report.append(String.format("%-20s: %s\n", rs.getString("metric"), rs.getString("value")));
                }
            }
            
         
            JTextArea reportArea = new JTextArea(report.toString());
            reportArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(reportArea);
            scrollPane.setPreferredSize(new Dimension(400, 300));
            
            int option = JOptionPane.showConfirmDialog(this, scrollPane, "Export Report", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (option == JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(this, 
                    "Report ready for export!\n\n" +
                    "In a production system, this would:\n" +
                    "• Save as PDF/Excel file\n" +
                    "• Email to stakeholders\n" +
                    "• Upload to cloud storage",
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            showError("Error generating export report: " + e.getMessage());
        }
    }

   
    private JPanel createSummaryPanel(String title, String value, Color color, String emoji) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        JLabel titleLabel = new JLabel(emoji + " " + title, JLabel.CENTER);
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }

    private void styleButton(JButton button, Color backgroundColor) {
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            
            return Integer.toString(password.hashCode());
        }
    }

    private void refreshCurrentBranchTable() {
        
        showInfo("Please refresh the branch list to see the new branch.");
    }

    private void refreshCurrentUserTable() {
     
        showInfo("Please refresh the user list to see the new user.");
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