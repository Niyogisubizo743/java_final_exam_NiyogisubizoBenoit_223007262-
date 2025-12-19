
package com.ui;

import database.DBConnection; 
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginWindow extends JFrame {

    private static final Color PRIMARY_BLUE = new Color(0, 64, 133); 
    private static final Color BACKGROUND_LIGHT = new Color(248, 249, 250);
    private static final Color DANGER_RED = new Color(220, 53, 69); 

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;

    public LoginWindow() {
        setTitle("FMS Dashboard - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null); 
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        
        JLabel titleLabel = new JLabel("SECURE LOGIN");
  
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1; gbc.gridy++;
        panel.add(new JLabel("Username:"), gbc);
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        JButton loginButton = new JButton("Login");
        loginButton.setBackground(PRIMARY_BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.addActionListener(e -> attemptLogin());
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        statusLabel = new JLabel(" ");
        statusLabel.setForeground(DANGER_RED);
        gbc.gridy++;
        panel.add(statusLabel, gbc);

        add(panel);
        setVisible(true);
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        String sql = "SELECT Role, AccountHolderID, FullName FROM AccountHolder WHERE Username = ? AND PasswordHash = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("Role");
                    int accountHolderID = rs.getInt("AccountHolderID");
                    String fullName = rs.getString("FullName");
                    
                    statusLabel.setText("Login Successful! Redirecting...");
                    
                    new MainWindow(accountHolderID, fullName, role);
                    dispose(); 

                } else {
                    statusLabel.setText("Invalid username or password.");
                }
            }
        } catch (SQLException ex) {
            statusLabel.setText("Database Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}