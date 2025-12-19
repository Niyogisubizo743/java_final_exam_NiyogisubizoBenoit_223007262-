package com.ui;

import javax.swing.*;
import java.awt.*;
import com.ui.panels.CustomerPanel;
import com.ui.panels.EmployeePanel;
import com.ui.panels.ManagerPanel;
public class MainWindow extends JFrame {
   private int accountHolderID;
    private String fullName;
    private String userRole;
       private static final Color PRIMARY_BLUE = new Color(0, 64, 133); 
    private static final Color ACCENT_GREEN = new Color(40, 167, 69); 
  public MainWindow(int id, String name, String role) {
        this.accountHolderID = id;
        this.fullName = name;
        this.userRole = role;
   setTitle("FMS Dashboard - " + role + " View");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
          setLayout(new BorderLayout());
    JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_BLUE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
   JLabel welcomeLabel = new JLabel("Welcome, " + fullName + " (" + role + ")");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
  JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(ACCENT_GREEN);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutButton.addActionListener(e -> {
            new LoginWindow(); 
            dispose(); 
        });
        headerPanel.add(logoutButton, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
 JPanel contentPanel = loadRolePanel();
        
        
        if (contentPanel != null) { 
            add(contentPanel, BorderLayout.CENTER);
        } else {
            add(new JLabel("Error: Failed to load user panel."), BorderLayout.CENTER);
        }

        setVisible(true);
    }

    private JPanel loadRolePanel() {
        JPanel panel = null; 
        
        try {
            switch (userRole) {
                case "Manager":
                    panel = new ManagerPanel(accountHolderID); 
                    break;
                case "Employee":
                    panel = new EmployeePanel(accountHolderID);
                    break;
                case "Customer":
                    panel = new CustomerPanel(accountHolderID); 
                    break;
                default:
                    panel = new JPanel();
                    panel.add(new JLabel("ERROR: Invalid user role: " + userRole));
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error creating panel for role " + userRole + ": " + e.getMessage());
            e.printStackTrace();
            panel = null; 
        }
        return panel;
    }
}