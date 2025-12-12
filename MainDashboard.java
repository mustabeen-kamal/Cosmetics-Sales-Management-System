
package cosmetics_sales_management_system;


import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainDashboard extends JFrame {
    private JLabel lblInfo, lblDateTime;
    private Timer timer;
    private String username;
    private int userId;
    private int userType;

    // Palette colors
    private final Color PRIMARY_PINK = new Color(225, 48, 108);
    private final Color BLACK_TOP = new Color(44, 44, 44);
    private final Color WHITE_CENTER = Color.WHITE;
    private final Color GRAY_BOTTOM = new Color(233, 236, 239);
    private final Color MENU_BAR_BLACK = new Color(30, 30, 30);

    public MainDashboard(String username, int userId, int userType) {
        this.username = username;
        this.userId = userId;
        this.userType = userType;

        initializeUI();
    }

    private void initializeUI() {
        setTitle("Cosmetic Sales Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        createTopPanel();
        createMenuBar();
        createCenterPanel();
        createBottomPanel();

        setVisible(true);
    }

    //  Top Panel
    private void createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BLACK_TOP);
        topPanel.setPreferredSize(new Dimension(0, 70)); 
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30)); 

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(BLACK_TOP);
        leftPanel.setOpaque(false);

        lblInfo = new JLabel("Welcome " + username + " | ID: " + userId + " | Role: " + getTypeName(userType));
        lblInfo.setForeground(Color.WHITE);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 16)); 

        leftPanel.add(lblInfo);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(BLACK_TOP);
        rightPanel.setOpaque(false);

        JButton alertButton = new JButton("Alerts");
        styleAlertButton(alertButton);
        alertButton.addActionListener(e -> showAlerts());

        rightPanel.add(alertButton);

        topPanel.add(leftPanel, BorderLayout.WEST);
        topPanel.add(rightPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
    }

    //  MenuBar 
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(MENU_BAR_BLACK);
        menuBar.setPreferredSize(new Dimension(0, 45)); 

        // قائمة Users
        JMenu menuUsers = new JMenu("Users");
        styleMenu(menuUsers);
        JMenuItem usersItem = new JMenuItem("Manage Users");
        styleMenuItem(usersItem);
        usersItem.addActionListener(e -> openUsersManagement());
        menuUsers.add(usersItem);

        // قائمة Products
        JMenu menuProducts = new JMenu("Products");
        styleMenu(menuProducts);
        JMenuItem productsItem = new JMenuItem("Manage Products");
        styleMenuItem(productsItem);
        productsItem.addActionListener(e -> openProductsManagement());
        menuProducts.add(productsItem);

        // قائمة Brands
        JMenu menuBrands = new JMenu("Brands");
        styleMenu(menuBrands);
        JMenuItem brandsItem = new JMenuItem("Manage Brands");
        styleMenuItem(brandsItem);
        brandsItem.addActionListener(e -> openBrandsManagement());
        menuBrands.add(brandsItem);

        // قائمة Sales
        JMenu menuSales = new JMenu("Sales");
        styleMenu(menuSales);
        JMenuItem salesItem = new JMenuItem("Sales Report");
        styleMenuItem(salesItem);
        salesItem.addActionListener(e -> openSalesReport());
        menuSales.add(salesItem);

        // قائمة Reports
        JMenu menuReports = new JMenu("Reports");
        styleMenu(menuReports);
        
        JMenuItem generalReport = new JMenuItem("General Report");
        styleMenuItem(generalReport);
        generalReport.addActionListener(e -> openSalesManagement());
        
        JMenuItem productsReport = new JMenuItem("Products Report");
        styleMenuItem(productsReport);
        productsReport.addActionListener(e -> openProductsReport());
        
        menuReports.add(generalReport);
        menuReports.add(productsReport);

        menuBar.add(menuUsers);
        menuBar.add(menuProducts);
        menuBar.add(menuBrands);
        menuBar.add(menuSales);
        if (userType == 1) menuBar.add(menuReports);
        menuBar.add(Box.createHorizontalGlue());

        setJMenuBar(menuBar);
    }


    private void openUsersManagement() {
        if (userType == 1) {
            SwingUtilities.invokeLater(() -> {
                MainFrame mf = new MainFrame();
                mf.setTitle("User Management");
                mf.setContentPanel(new UserPanel());
                mf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                mf.setExtendedState(JFrame.MAXIMIZED_BOTH); 
                mf.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Access denied! Admin privileges required.");
        }
    }

    private void openProductsManagement() {
        SwingUtilities.invokeLater(() -> {
            ProductManagementSystem pms = new ProductManagementSystem();
            pms.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            pms.setExtendedState(JFrame.MAXIMIZED_BOTH); 
            pms.setVisible(true);
        });
    }

    private void openBrandsManagement() {
        SwingUtilities.invokeLater(() -> {
            BrandManagement bm = new BrandManagement();
            bm.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            bm.setExtendedState(JFrame.MAXIMIZED_BOTH); 
            bm.setVisible(true);
        });
    }

    private void openSalesManagement() {
        SwingUtilities.invokeLater(() -> {
            MainFrame mf = new MainFrame();
            mf.setTitle("Sales Management");
            mf.setContentPanel(new SalesPanel());
            mf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            mf.setExtendedState(JFrame.MAXIMIZED_BOTH); 
            mf.setVisible(true);
        });
    }

    private void openSalesReport() {
        SwingUtilities.invokeLater(() -> {
            SalesReport sr = new SalesReport();
            sr.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            sr.setExtendedState(JFrame.MAXIMIZED_BOTH); 
            sr.setVisible(true);
        });
    }

    private void openProductsReport() {
        if (userType == 1) {
            SwingUtilities.invokeLater(() -> {
                JFrame frame = new JFrame("Inventory System");
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setExtendedState(JFrame.MAXIMIZED_BOTH); 
                
                InventoryPanel panel = new InventoryPanel();
                frame.add(panel);
                
                frame.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Access denied! Admin privileges required.");
        }
    }

    private void showAlerts() {
        SwingUtilities.invokeLater(() -> {
            MainFrame mf = new MainFrame();
            mf.setTitle("System Alerts");
            mf.setContentPanel(new LowStockAlertPanel());
            mf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            mf.setExtendedState(JFrame.MAXIMIZED_BOTH); 
            mf.setVisible(true);
        });
    }

    private void createCenterPanel() {
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(WHITE_CENTER);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel lblWelcome = new JLabel("Welcome to Cosmetic Sales Management System!");
        lblWelcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 36)); 
        lblWelcome.setForeground(PRIMARY_PINK);

        JLabel lblSub = new JLabel("Have a productive day!");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 20)); 
        lblSub.setForeground(Color.DARK_GRAY);
        
        JLabel iconLabel = new JLabel("");
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 100)); 

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(iconLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        centerPanel.add(lblWelcome);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(lblSub);
        centerPanel.add(Box.createVerticalGlue());

        add(centerPanel, BorderLayout.CENTER);
    }

    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(GRAY_BOTTOM);
        bottomPanel.setPreferredSize(new Dimension(0, 40)); 

        lblDateTime = new JLabel();
        lblDateTime.setForeground(Color.BLACK);
        lblDateTime.setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
        lblDateTime.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        JLabel versionLabel = new JLabel("Version 1.0 • Cosmetic Sales Management System");
        versionLabel.setForeground(new Color(100, 100, 100));
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));

        bottomPanel.add(lblDateTime, BorderLayout.WEST);
        bottomPanel.add(versionLabel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        timer = new Timer(1000, e -> lblDateTime.setText(new SimpleDateFormat("EEEE, dd/MM/yyyy HH:mm:ss").format(new Date())));
        timer.start();
    }

    private void styleMenu(JMenu menu) {
        menu.setForeground(Color.WHITE);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 15)); 
        menu.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15)); 
        menu.setBackground(MENU_BAR_BLACK);
        menu.setOpaque(true);
    }

    private void styleMenuItem(JMenuItem menuItem) {
        menuItem.setBackground(MENU_BAR_BLACK);
        menuItem.setForeground(Color.WHITE);
        menuItem.setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
        menuItem.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); 
        
        menuItem.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                menuItem.setBackground(new Color(80, 80, 80));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                menuItem.setBackground(MENU_BAR_BLACK);
            }
        });
    }

    private void styleAlertButton(JButton button) {
        button.setBackground(PRIMARY_PINK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14)); 
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); 
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(200, 40, 100));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_PINK);
            }
        });
    }

    private String getTypeName(int type) {
        return switch (type) {
            case 1 -> "Administrator";
            case 2 -> "Cashier";
            default -> "Unknown";
        };
    }
}