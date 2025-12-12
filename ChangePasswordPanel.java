
package cosmetics_sales_management_system;


import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.sql.*;

public class ChangePasswordPanel extends JPanel {

    private JTextField txtUsername;
    private JPasswordField txtOldPassword, txtNewPassword;
    private JButton btnChange, btnExit;
    private JLabel lblPasswordStrength;
    
    private String currentUsername;
    private int currentUserId;

    public ChangePasswordPanel(String username, int userId) {
        this.currentUsername = username;
        this.currentUserId = userId;
        
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        buildHeader();
        buildPasswordForm();
        bindEvents();
    }

    private void buildHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(248, 249, 250));
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("CHANGE PASSWORD");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(44, 44, 44));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Cosmetics Sales Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(102, 102, 102));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void buildPasswordForm() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Update Your Password"),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        
        JPanel formGrid = new JPanel();
        formGrid.setLayout(new GridLayout(4, 1, 10, 20));
        formGrid.setBackground(Color.WHITE);

        // USERNAME
        JPanel usernamePanel = new JPanel(new BorderLayout(0, 8));
        usernamePanel.setBackground(Color.WHITE);
        
        JLabel lblUsername = new JLabel("USER NAME");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsername.setForeground(new Color(85, 85, 85));
        
        txtUsername = new JTextField(currentUsername);
        txtUsername.setEditable(true); 
        styleTextField(txtUsername);

        usernamePanel.add(lblUsername, BorderLayout.NORTH);
        usernamePanel.add(txtUsername, BorderLayout.CENTER);

        // OLD PASSWORD
        JPanel oldPasswordPanel = new JPanel(new BorderLayout(0, 8));
        oldPasswordPanel.setBackground(Color.WHITE);
        
        JLabel lblOldPassword = new JLabel("OLD PASSWORD");
        lblOldPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblOldPassword.setForeground(new Color(85, 85, 85));
        
        txtOldPassword = new JPasswordField();
        styleTextField(txtOldPassword);

        oldPasswordPanel.add(lblOldPassword, BorderLayout.NORTH);
        oldPasswordPanel.add(txtOldPassword, BorderLayout.CENTER);

        // NEW PASSWORD
        JPanel newPasswordPanel = new JPanel(new BorderLayout(0, 8));
        newPasswordPanel.setBackground(Color.WHITE);
        
        JLabel lblNewPassword = new JLabel("NEW PASSWORD");
        lblNewPassword.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNewPassword.setForeground(new Color(85, 85, 85));
        
        txtNewPassword = new JPasswordField();
        styleTextField(txtNewPassword);

        // Password Strength Indicator
        lblPasswordStrength = new JLabel();
        lblPasswordStrength.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPasswordStrength.setVisible(false);

        newPasswordPanel.add(lblNewPassword, BorderLayout.NORTH);
        newPasswordPanel.add(txtNewPassword, BorderLayout.CENTER);
        newPasswordPanel.add(lblPasswordStrength, BorderLayout.SOUTH);

        // BUTTONS
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        
        btnChange = new JButton("Change");
        stylePrimaryButton(btnChange);
        
        btnExit = new JButton("Exit");
        styleSecondaryButton(btnExit);

        buttonPanel.add(btnChange);
        buttonPanel.add(btnExit);

        
        formGrid.add(usernamePanel);
        formGrid.add(oldPasswordPanel);
        formGrid.add(newPasswordPanel);
        formGrid.add(buttonPanel);

        // User Info
        JPanel userInfoPanel = new JPanel();
        userInfoPanel.setBackground(new Color(225, 48, 108));
        userInfoPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel userInfoLabel = new JLabel("Current User: " + currentUsername + " (ID: " + currentUserId + ")");
        userInfoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userInfoLabel.setForeground(Color.WHITE);
        userInfoPanel.add(userInfoLabel);

        // Add to main form
        formPanel.add(formGrid);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(userInfoPanel);

        add(formPanel, BorderLayout.CENTER);
    }

    private void bindEvents() {
        btnChange.addActionListener(e -> changePassword());
        btnExit.addActionListener(e -> exitForm());
        
        txtNewPassword.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                updatePasswordStrength();
            }
        });
    }

    private void changePassword() {
        String oldPassword = new String(txtOldPassword.getPassword());
        String newPassword = new String(txtNewPassword.getPassword());

        // Validation
        if (oldPassword.isEmpty() || newPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        if (newPassword.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters long!");
            return;
        }

        if (oldPassword.equals(newPassword)) {
            JOptionPane.showMessageDialog(this, "New password cannot be the same as old password!");
            return;
        }

        try {
            // Verify old password and update
            if (verifyOldPassword(oldPassword)) {
                updatePassword(newPassword);
                JOptionPane.showMessageDialog(this, "Password changed successfully!");
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect old password!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private boolean verifyOldPassword(String oldPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users_table WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, currentUserId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash").equals(oldPassword);
                }
            }
        }
        return false;
    }

    private void updatePassword(String newPassword) throws SQLException {
        String sql = "UPDATE users_table SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, newPassword);
            pst.setInt(2, currentUserId);
            pst.executeUpdate();
        }
    }

    private void exitForm() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to exit? Any unsaved changes will be lost.",
            "Confirm Exit", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Returning to main menu...");
            clearForm();
        }
    }

    private void updatePasswordStrength() {
        String password = new String(txtNewPassword.getPassword());
        
        if (password.isEmpty()) {
            lblPasswordStrength.setVisible(false);
            return;
        }

        lblPasswordStrength.setVisible(true);
        String strength = "Weak";
        Color color = new Color(220, 53, 69); 

        if (password.length() >= 8) {
            strength = "Medium";
            color = new Color(255, 193, 7); 
        }

        if (password.length() >= 12 && 
            password.matches(".*[A-Z].*") && 
            password.matches(".*[0-9].*") && 
            password.matches(".*[^A-Za-z0-9].*")) {
            strength = "Strong";
            color = new Color(40, 167, 69); 
        }

        lblPasswordStrength.setText("Password Strength: " + strength);
        lblPasswordStrength.setForeground(color);
    }

    private void clearForm() {
        txtOldPassword.setText("");
        txtNewPassword.setText("");
        lblPasswordStrength.setVisible(false);
    }

    private void styleTextField(JTextField textField) {
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setBackground(new Color(250, 250, 250));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 2),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(225, 48, 108));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
    }

    private void styleSecondaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(44, 44, 44));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
    }

    void addWindowListener(WindowAdapter windowAdapter) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}