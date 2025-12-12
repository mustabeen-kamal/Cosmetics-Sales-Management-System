
package cosmetics_sales_management_system;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginForm extends JFrame {

    private JPanel formSide, displaySide;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCashier, btnManager, btnTogglePassword;
    private JLabel lblCurrentRole, lblRoleTitle, lblModeIndicator;
    private JList<String> featuresList;
    private DefaultListModel<String> featuresModel;
    private boolean passwordVisible = false;
    private String selectedRole = "cashier"; // Default

    public LoginForm() {
        setTitle("Cosmetics Sales Management System");
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        initFormSide();
        initDisplaySide();

        add(formSide);
        add(displaySide);

        switchRole("cashier"); // الوضع الافتراضي
        
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initFormSide() {
        formSide = new JPanel(new GridBagLayout());
        formSide.setBackground(Color.WHITE);
        formSide.setBorder(BorderFactory.createEmptyBorder(80, 80, 80, 80));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel lblLogo = new JLabel("Welcome");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblLogo.setForeground(Color.BLACK);

        JLabel lblSubtitle = new JLabel("Cosmetics Sales Management System");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel roleToggle = new JPanel(new GridLayout(1, 2, 10, 0));
        roleToggle.setPreferredSize(new Dimension(600, 60));
        
        btnCashier = new JButton("CASHIER MODE");
        btnManager = new JButton("MANAGER MODE");
        
        btnCashier.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnManager.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        styleButton(btnCashier, true);
        styleButton(btnManager, false);

        roleToggle.add(btnCashier);
        roleToggle.add(btnManager);

        btnCashier.addActionListener(e -> switchRole("cashier"));
        btnManager.addActionListener(e -> switchRole("manager"));

        // Input fields
        JLabel lblUsername = new JLabel("USERNAME");
        lblUsername.setHorizontalAlignment(SwingConstants.LEFT);
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtUsername.setPreferredSize(new Dimension(500, 55));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel lblPassword = new JLabel("PASSWORD");
        lblPassword.setHorizontalAlignment(SwingConstants.LEFT);
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setPreferredSize(new Dimension(500, 55));
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtPassword.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        
        btnTogglePassword = new JButton();
        btnTogglePassword.setPreferredSize(new Dimension(60, 55));
        btnTogglePassword.setBackground(Color.WHITE);
        btnTogglePassword.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        btnTogglePassword.setFocusPainted(false);
        btnTogglePassword.setContentAreaFilled(false);
        btnTogglePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTogglePassword.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        
        updatePasswordToggleIcon();
        btnTogglePassword.addActionListener(e -> togglePasswordVisibility());
        passwordPanel.add(btnTogglePassword, BorderLayout.EAST);
        
        // Login Button
        btnLogin = new JButton("LOGIN TO SYSTEM");
        btnLogin.setBackground(new Color(225, 48, 108));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(500, 60));
        btnLogin.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        btnLogin.addActionListener(e -> performLogin());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formSide.add(lblLogo, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 30, 0);
        formSide.add(lblSubtitle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(30, 0, 40, 0);
        formSide.add(roleToggle, gbc);

        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.anchor = GridBagConstraints.WEST;

        // USERNAME
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.insets = new Insets(20, 0, 10, 0);
        formSide.add(lblUsername, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 25, 0);
        formSide.add(txtUsername, gbc);

        // PASSWORD
        gbc.gridy = 5;
        gbc.insets = new Insets(10, 0, 10, 0);
        formSide.add(lblPassword, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 40, 0);
        formSide.add(passwordPanel, gbc);

        // Login Button
        gbc.gridy = 7;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 0, 10, 0);
        formSide.add(btnLogin, gbc);
    }

    private void initDisplaySide() {
        displaySide = new JPanel(new BorderLayout());
        displaySide.setBackground(new Color(58, 58, 58));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(new Color(58, 58, 58));
        topPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        lblModeIndicator = new JLabel("CASHIER MODE", SwingConstants.CENTER);
        lblModeIndicator.setPreferredSize(new Dimension(250, 55));
        lblModeIndicator.setForeground(Color.WHITE);
        lblModeIndicator.setBackground(new Color(225, 48, 108));
        lblModeIndicator.setOpaque(true);
        lblModeIndicator.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblModeIndicator.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 48, 108), 2),
            BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));

        topPanel.add(lblModeIndicator);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(58, 58, 58));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(100, 100, 100, 100));

        lblRoleTitle = new JLabel("Cashier Point of Sale");
        lblRoleTitle.setForeground(Color.WHITE);
        lblRoleTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblRoleTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        featuresModel = new DefaultListModel<>();
        featuresList = new JList<>(featuresModel);
        featuresList.setBackground(new Color(58, 58, 58));
        featuresList.setForeground(Color.WHITE);
        featuresList.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        featuresList.setFixedCellHeight(45);
        
        featuresList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 20));
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(featuresList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(new Color(58, 58, 58));
        scrollPane.setAlignmentX(Component.CENTER_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(lblRoleTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 60)));
        contentPanel.add(scrollPane);
        contentPanel.add(Box.createVerticalGlue());

        displaySide.add(topPanel, BorderLayout.NORTH);
        displaySide.add(contentPanel, BorderLayout.CENTER);
    }

    private void updatePasswordToggleIcon() {
        if (passwordVisible) {
            btnTogglePassword.setText("O");
            btnTogglePassword.setToolTipText("Hide Password");
        } else {
            btnTogglePassword.setText("-");
            btnTogglePassword.setToolTipText("Show Password");
        }
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        
        if (passwordVisible) {
            txtPassword.setEchoChar((char) 0);
        } else {
            txtPassword.setEchoChar('•');
        }
        
        updatePasswordToggleIcon();
        txtPassword.requestFocus();
    }

    private void styleButton(JButton button, boolean isActive) {
        if (isActive) {
            button.setBackground(new Color(225, 48, 108));
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 48, 108), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));
        } else {
            button.setBackground(Color.LIGHT_GRAY);
            button.setForeground(Color.BLACK);
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            ));
        }
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

    private void switchRole(String role) {
        selectedRole = role;
        
        if (role.equals("cashier")) {
            styleButton(btnCashier, true);
            styleButton(btnManager, false);

            lblRoleTitle.setText("Cashier Point of Sale");
            lblModeIndicator.setText("CASHIER MODE");
            featuresModel.clear();
            featuresModel.addElement("• Process customer sales");
            featuresModel.addElement("• Accept payments");
            featuresModel.addElement("• Print receipts");
            featuresModel.addElement("• View product catalog");
            featuresModel.addElement("• Customer lookup");
        } else {
            styleButton(btnManager, true);
            styleButton(btnCashier, false);

            lblRoleTitle.setText("Management Console");
            lblModeIndicator.setText("MANAGER MODE");
            featuresModel.clear();
            featuresModel.addElement("• Sales analytics & reports");
            featuresModel.addElement("• Inventory management");
            featuresModel.addElement("• Employee management");
            featuresModel.addElement("• Supplier management");
            featuresModel.addElement("• Financial overview");
        }
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password");
            return;
        }
        
        try {
            // التحقق من المستخدم في قاعدة البيانات
            UserLogin loginSystem = new UserLogin();
            User user = loginSystem.login(username, password);
            
            if (user != null) {
                int userType = user.getRoleld();
                String roleName = user.getRoleld() == 1 ? "Administrator" : "Cashier";
                
                // التحقق من توافق صلاحية المستخدم مع الوضع المختار
                if (selectedRole.equals("manager") && userType != 1) {
                    JOptionPane.showMessageDialog(this, 
                        "Access Denied!\n\nOnly Administrators can login as Manager.\n" +
                        "Your role: " + roleName, 
                        "Access Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (selectedRole.equals("cashier") && userType == 1) {
                    int option = JOptionPane.showConfirmDialog(this,
                        "You are logging in as Cashier mode but you have Administrator privileges.\n" +
                        "Would you like to switch to Manager mode instead?",
                        "Role Suggestion", JOptionPane.YES_NO_OPTION);
                    
                    if (option == JOptionPane.YES_OPTION) {
                        selectedRole = "manager";
                        switchRole("manager");
                    }
                }
                
                String welcomeMsg = String.format(
                    "Welcome %s!\n\n" +
                    "Username: %s\n" +
                    "User ID: %d\n" +
                    "Role: %s\n" +
                    "Mode: %s Mode",
                    username, username, user.getId(), roleName, 
                    selectedRole.equals("manager") ? "Manager" : "Cashier"
                );
                
                JOptionPane.showMessageDialog(this, welcomeMsg, 
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                
                dispose();
                
                // فتح الواجهة المناسبة بناءً على الصلاحية
                SwingUtilities.invokeLater(() -> {
                    if (selectedRole.equals("manager") && userType == 1) {
                        // فتح MainDashboard للمدير
                        MainDashboard dashboard = new MainDashboard(username, user.getId(), userType);
                        dashboard.setExtendedState(JFrame.MAXIMIZED_BOTH);
                        dashboard.setVisible(true);
                    } else {
                        // فتح CashierForm للكاشير
                        CashierForm cashier = new CashierForm(username, user.getId(), userType);
                        cashier.setExtendedState(JFrame.MAXIMIZED_BOTH);
                        cashier.setVisible(true);
                    }
                });
                
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Invalid username or password\n\n" +
                    "Please check your credentials and try again.", 
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Database Connection Error:\n" + ex.getMessage(), 
                "System Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}