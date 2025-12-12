/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;
import java.text.DecimalFormat;

public class SalesReport extends JFrame {

    // 🎨 تعريف الألوان الأساسية لمحاكاة CSS Variables
    private static final Color PRIMARY_COLOR = new Color(194, 24, 91); // #c2185b
    private static final Color DARK_COLOR = new Color(51, 51, 51);    // #333
    private static final Color LIGHT_COLOR = new Color(245, 245, 245); // #f5f5f5
    private static final Color WHITE_COLOR = Color.WHITE;             // #ffffff
    private static final Color BORDER_COLOR = new Color(224, 224, 224); // #e0e0e0
    
    // الألوان في الأزرار
    private static final Color BUTTON_SEARCH_COLOR = PRIMARY_COLOR;
    private static final Color BUTTON_REFRESH_COLOR = DARK_COLOR;
    private static final Color BUTTON_PRINT_COLOR = new Color(194, 24, 91);

    private JTextField transIdSearchField;
    private JTextField productNameSearchField;
    private JTextField saleIdActionField;
    private JTable salesTable;
    private DefaultTableModel tableModel;
    
    // مكونات الإحصائيات
    private JLabel totalItemsLabel;
    private JLabel totalSalesLabel;
    private JLabel totalRevenueLabel;
    private JLabel lastUpdatedLabel;
    
    // اتصال قاعدة البيانات
    private Connection connection;

    public SalesReport() {
        // إعداد اتصال قاعدة البيانات
        initializeDatabase();
        
        // إعداد الإطار الرئيسي
        setTitle("Sales Report System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        getContentPane().setBackground(new Color(245, 247, 250));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15)); // تقليل المسافة
        mainPanel.setBackground(new Color(245, 247, 250));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(WHITE_COLOR);
        contentPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        contentPanel.add(createHeaderPanel());
        contentPanel.add(createStatsBar());
        contentPanel.add(createSearchSection());
        contentPanel.add(createSalesSection()); // الجدول سيكون أكبر
        contentPanel.add(createActionsSection());
        
        mainPanel.add(contentPanel);
        add(mainPanel, BorderLayout.CENTER);

        setPreferredSize(new Dimension(1000, 700)); // تصغير حجم النافذة
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        
        // تحميل البيانات الأولية
        fillTable();
    }

    private void initializeDatabase() {
        try {
            connection = DatabaseConnection.getConnection();
            if (connection == null) {
                throw new SQLException("الاتصال غير متوفر");
            }
            System.out.println("✅ تم الاتصال بقاعدة البيانات بنجاح - Sales Report");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "خطأ في الاتصال بقاعدة البيانات: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- 1. بناء لوحة الرأس (Header) ---
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(DARK_COLOR); 
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20)); // تقليل المسافة

        JLabel titleLabel = new JLabel("Sales Report System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24)); // تصغير الخط
        titleLabel.setForeground(WHITE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Manage and View Sales Transaction Details");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // تصغير الخط
        subtitleLabel.setForeground(new Color(200, 200, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(5)); // تقليل المسافة
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    // --- 2. بناء شريط الإحصائيات (Stats Bar) ---
    private JPanel createStatsBar() {
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10)); // تقليل المسافة
        statsPanel.setBackground(LIGHT_COLOR);
        statsPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        // إنشاء عناصر الإحصائيات مع مراجع
        totalItemsLabel = new JLabel("0");
        totalSalesLabel = new JLabel("0");
        totalRevenueLabel = new JLabel("0.00 $");
        lastUpdatedLabel = new JLabel("Today");
        
        // تطبيق التنسيق
        totalItemsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); // تصغير الخط
        totalItemsLabel.setForeground(DARK_COLOR);
        
        totalSalesLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); // تصغير الخط
        totalSalesLabel.setForeground(DARK_COLOR);
        
        totalRevenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); // تصغير الخط
        totalRevenueLabel.setForeground(DARK_COLOR);
        
        lastUpdatedLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); // تصغير الخط
        lastUpdatedLabel.setForeground(DARK_COLOR);

        statsPanel.add(createSimpleStatItem("Total Items Sold:", totalItemsLabel));
        statsPanel.add(createSimpleStatItem("Total Sales:", totalSalesLabel));
        statsPanel.add(createSimpleStatItem("Total Revenue:", totalRevenueLabel));
        statsPanel.add(createSimpleStatItem("Last Updated:", lastUpdatedLabel));

        return statsPanel;
    }
    
    // دالة مبسطة لإنشاء عنصر الإحصائية
    private JPanel createSimpleStatItem(String labelText, JLabel valueLabel) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        itemPanel.setBackground(LIGHT_COLOR);
        
        JLabel labelComp = new JLabel(labelText);
        labelComp.setForeground(new Color(119, 119, 119));
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // تصغير الخط
        
        itemPanel.add(labelComp);
        itemPanel.add(valueLabel);
        
        return itemPanel;
    }

    // --- 3. بناء قسم البحث (Search Section) ---
    private JPanel createSearchSection() {
        JPanel searchPanel = new JPanel(new BorderLayout(0, 15)); // تقليل المسافة
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR), 
            new EmptyBorder(20, 20, 20, 20))); // تقليل المسافة
        searchPanel.setBackground(WHITE_COLOR);

        searchPanel.add(createSectionHeader("Search Sales"), BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(1, 2, 15, 0)); // تقليل المسافة
        gridPanel.setBackground(WHITE_COLOR);
        
        transIdSearchField = new JTextField();
        gridPanel.add(createSearchBox("Transaction ID", "Enter transaction ID...", transIdSearchField));
        
        productNameSearchField = new JTextField();
        gridPanel.add(createSearchBox("Product Name", "Search by product name...", productNameSearchField));

        searchPanel.add(gridPanel, BorderLayout.CENTER);
        return searchPanel;
    }
    
    // دالة مساعدة لإنشاء مربع البحث مع زر
    private JPanel createSearchBox(String labelText, String placeholder, JTextField inputField) {
        JPanel boxPanel = new JPanel(new BorderLayout(0, 5)); // تقليل المسافة
        boxPanel.setBackground(WHITE_COLOR);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13)); // تصغير الخط
        label.setForeground(DARK_COLOR);
        boxPanel.add(label, BorderLayout.NORTH);
        
        inputField.setText(placeholder);
        inputField.setForeground(new Color(150, 150, 150));
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // تصغير الخط
        inputField.setPreferredSize(new Dimension(150, 28)); // تصغير ارتفاع الحقل
        inputField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (inputField.getText().equals(placeholder)) {
                    inputField.setText("");
                    inputField.setForeground(DARK_COLOR);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (inputField.getText().isEmpty()) {
                    inputField.setText(placeholder);
                    inputField.setForeground(new Color(150, 150, 150));
                }
            }
        });
        
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(PRIMARY_COLOR);
        searchButton.setForeground(WHITE_COLOR);
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 12)); // تصغير الخط
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchButton.setPreferredSize(new Dimension(70, 28)); // تصغير حجم الزر
        
        searchButton.addActionListener(e -> {
            if (labelText.equals("Transaction ID")) {
                searchBySaleId();
            } else if (labelText.equals("Product Name")) {
                searchByProductName();
            }
        });
        
        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        inputContainer.add(inputField, BorderLayout.CENTER);
        inputContainer.add(searchButton, BorderLayout.EAST);
        
        boxPanel.add(inputContainer, BorderLayout.CENTER);
        return boxPanel;
    }
    
    // دالة مساعدة لإنشاء رأس القسم
    private JPanel createSectionHeader(String title) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0)); // تقليل المسافة
        header.setBackground(WHITE_COLOR);
        
        JLabel icon = new JLabel("●");
        icon.setFont(new Font("Serif", Font.BOLD, 18)); // تصغير الأيقونة
        icon.setForeground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); // تصغير الخط
        titleLabel.setForeground(DARK_COLOR);
        
        header.add(icon);
        header.add(titleLabel);
        return header;
    }

    // --- 4. بناء قسم تفاصيل المبيعات (Sales Section) ---
    private JPanel createSalesSection() {
        JPanel salesPanel = new JPanel(new BorderLayout(0, 15)); // تقليل المسافة
        salesPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR), 
            new EmptyBorder(20, 20, 20, 20))); // تقليل المسافة
        salesPanel.setBackground(WHITE_COLOR);

        salesPanel.add(createSectionHeader("Sales Details"), BorderLayout.NORTH);

        String[] columnNames = {"Sale Item ID", "Sale ID", "Product", "Quantity", "Unit Price", "Subtotal"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(35); // زيادة ارتفاع الصفوف
        salesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        salesTable.getTableHeader().setBackground(new Color(248, 249, 250));
        salesTable.getTableHeader().setPreferredSize(new Dimension(0, 40)); // زيادة ارتفاع الهيدر
        salesTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        salesTable.getTableHeader().setReorderingAllowed(false);
        salesTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // جعل الأعمدة أوسع
        salesTable.getColumnModel().getColumn(0).setPreferredWidth(100);  // Sale Item ID
        salesTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Sale ID
        salesTable.getColumnModel().getColumn(2).setPreferredWidth(200);  // Product - أوسع
        salesTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // Quantity
        salesTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Unit Price
        salesTable.getColumnModel().getColumn(5).setPreferredWidth(120);  // Subtotal

        // تنسيق عمود Subtotal
        DecimalFormat df = new DecimalFormat("0.00 $");
        salesTable.getColumnModel().getColumn(5).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value != null ? df.format(value) : "0.00 $");
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(PRIMARY_COLOR);
            return label;
        });
        
        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.setPreferredSize(new Dimension(0, 400)); // زيادة ارتفاع الجدول بشكل كبير
        
        salesPanel.add(scrollPane, BorderLayout.CENTER);
        return salesPanel;
    }
    
    // --- 5. بناء قسم الإجراءات السريعة (Actions Section) ---
    private JPanel createActionsSection() {
        JPanel actionsPanel = new JPanel(new BorderLayout(0, 20)); // تقليل المسافة
        actionsPanel.setBorder(new EmptyBorder(20, 20, 20, 20)); // تقليل المسافة
        actionsPanel.setBackground(new Color(248, 249, 250));
        
        actionsPanel.add(createSectionHeader("Quick Actions"), BorderLayout.NORTH);
        
        JPanel fieldsPanel = new JPanel(new GridLayout(1, 3, 15, 0)); // تقليل المسافة
        fieldsPanel.setBackground(actionsPanel.getBackground());
        
        saleIdActionField = new JTextField();
        JPanel saleIdBox = new JPanel(new BorderLayout(0, 5)); // تقليل المسافة
        saleIdBox.setBackground(actionsPanel.getBackground());
        JLabel saleIdLabel = new JLabel("Sale ID");
        saleIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 13)); // تصغير الخط
        saleIdBox.add(saleIdLabel, BorderLayout.NORTH);
        
        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        saleIdActionField.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // تصغير الخط
        saleIdActionField.setText("Enter Sale ID...");
        saleIdActionField.setForeground(new Color(150, 150, 150));
        saleIdActionField.setPreferredSize(new Dimension(0, 28)); // تصغير ارتفاع الحقل
        
        // إضافة FocusListener لحقل Sale ID
        saleIdActionField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (saleIdActionField.getText().equals("Enter Sale ID...")) {
                    saleIdActionField.setText("");
                    saleIdActionField.setForeground(DARK_COLOR);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (saleIdActionField.getText().isEmpty()) {
                    saleIdActionField.setText("Enter Sale ID...");
                    saleIdActionField.setForeground(new Color(150, 150, 150));
                }
            }
        });
        
        inputContainer.add(saleIdActionField, BorderLayout.CENTER);
        saleIdBox.add(inputContainer, BorderLayout.CENTER);
        
        fieldsPanel.add(saleIdBox);
        fieldsPanel.add(new JLabel());
        fieldsPanel.add(new JLabel());

        actionsPanel.add(fieldsPanel, BorderLayout.CENTER);

        // الأزرار
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0)); // تقليل المسافة
        buttonsPanel.setBackground(actionsPanel.getBackground());

        JButton searchButton = createActionButton("Advanced Search", BUTTON_SEARCH_COLOR, e -> {
            searchBySaleIdAction();
        });

        JButton refreshButton = createActionButton("Refresh Data", BUTTON_REFRESH_COLOR, e -> {
            fillTable();
        });

     

        buttonsPanel.add(searchButton);
        buttonsPanel.add(refreshButton);
        actionsPanel.add(buttonsPanel, BorderLayout.SOUTH);

        return actionsPanel;
    }
    
    // دالة مساعدة لإنشاء الأزرار
    private JButton createActionButton(String text, Color background, ActionListener listener) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("Segoe UI", Font.BOLD, 13)); // تصغير الخط
        button.setPreferredSize(new Dimension(160, 40)); // تصغير حجم الأزرار
        button.addActionListener(listener);
        return button;
    }

    // ========================
    // دوال العمل مع قاعدة البيانات
    // ========================

    private void fillTable() {
        try {
            tableModel.setRowCount(0);
            
            String query = "SELECT si.sale_item_id, si.sale_id, si.product_id, p.name AS product_name, " +
                          "si.quantity, si.unit_price, si.subtotal " +
                          "FROM sale_items_table si " +
                          "INNER JOIN products_table p ON si.product_id = p.product_id";
            
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            int totalItems = 0;
            double totalRevenue = 0.0;
            int totalSales = 0;
            
            while (rs.next()) {
                int saleItemId = rs.getInt("sale_item_id");
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double unitPrice = rs.getDouble("unit_price");
                double subtotal = rs.getDouble("subtotal");
                
                tableModel.addRow(new Object[]{
                    saleItemId, saleId, productName, quantity, unitPrice, subtotal
                });
                
                totalItems += quantity;
                totalRevenue += subtotal;
                totalSales++;
            }
            
            // تحديث الإحصائيات
            updateStats(totalItems, totalSales, totalRevenue);
            
            rs.close();
            stmt.close();
            
            System.out.println("✅ Loaded " + totalSales + " sales with " + totalItems + " items");
            
        } catch (SQLException e) {
            System.out.println("❌ Error loading sales data: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في تحميل بيانات المبيعات: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchBySaleId() {
        try {
            String searchText = transIdSearchField.getText().trim();
            if (searchText.equals("Enter transaction ID...") || searchText.isEmpty()) {
                fillTable();
                return;
            }
            
            tableModel.setRowCount(0);
            
            String query = "SELECT si.sale_item_id, si.sale_id, si.product_id, p.name AS product_name, " +
                          "si.quantity, si.unit_price, si.subtotal " +
                          "FROM sale_items_table si " +
                          "INNER JOIN products_table p ON si.product_id = p.product_id " +
                          "WHERE si.sale_id = ?";
            
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(searchText));
            ResultSet rs = stmt.executeQuery();
            
            int totalItems = 0;
            double totalRevenue = 0.0;
            int count = 0;
            
            while (rs.next()) {
                int saleItemId = rs.getInt("sale_item_id");
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double unitPrice = rs.getDouble("unit_price");
                double subtotal = rs.getDouble("subtotal");
                
                tableModel.addRow(new Object[]{
                    saleItemId, saleId, productName, quantity, unitPrice, subtotal
                });
                
                totalItems += quantity;
                totalRevenue += subtotal;
                count++;
            }
            
            updateStats(totalItems, count, totalRevenue);
            transIdSearchField.setText("Enter transaction ID...");
            transIdSearchField.setForeground(new Color(150, 150, 150));
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "لا توجد نتائج للبحث", 
                                            "بحث", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ Error searching by sale ID: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في البحث: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "الرجاء إدخال رقم صحيح لمعرف العملية", 
                                        "خطأ في الإدخال", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void searchByProductName() {
        try {
            String searchText = productNameSearchField.getText().trim();
            if (searchText.equals("Search by product name...") || searchText.isEmpty()) {
                fillTable();
                return;
            }
            
            tableModel.setRowCount(0);
            
            String query = "SELECT si.sale_item_id, si.sale_id, si.product_id, p.name AS product_name, " +
                          "si.quantity, si.unit_price, si.subtotal " +
                          "FROM sale_items_table si " +
                          "INNER JOIN products_table p ON si.product_id = p.product_id " +
                          "WHERE p.name LIKE ?";
            
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, "%" + searchText + "%");
            ResultSet rs = stmt.executeQuery();
            
            int totalItems = 0;
            double totalRevenue = 0.0;
            int count = 0;
            
            while (rs.next()) {
                int saleItemId = rs.getInt("sale_item_id");
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double unitPrice = rs.getDouble("unit_price");
                double subtotal = rs.getDouble("subtotal");
                
                tableModel.addRow(new Object[]{
                    saleItemId, saleId, productName, quantity, unitPrice, subtotal
                });
                
                totalItems += quantity;
                totalRevenue += subtotal;
                count++;
            }
            
            updateStats(totalItems, count, totalRevenue);
            productNameSearchField.setText("Search by product name...");
            productNameSearchField.setForeground(new Color(150, 150, 150));
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "لا توجد نتائج للبحث", 
                                            "بحث", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ Error searching by product name: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في البحث: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchBySaleIdAction() {
        try {
            String searchText = saleIdActionField.getText().trim();
            if (searchText.equals("Enter Sale ID...") || searchText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء إدخال معرف البيع", 
                                            "تحذير", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            tableModel.setRowCount(0);
            
            String query = "SELECT si.sale_item_id, si.sale_id, si.product_id, p.name AS product_name, " +
                          "si.quantity, si.unit_price, si.subtotal " +
                          "FROM sale_items_table si " +
                          "INNER JOIN products_table p ON si.product_id = p.product_id " +
                          "WHERE si.sale_id = ?";
            
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(searchText));
            ResultSet rs = stmt.executeQuery();
            
            int totalItems = 0;
            double totalRevenue = 0.0;
            int count = 0;
            
            while (rs.next()) {
                int saleItemId = rs.getInt("sale_item_id");
                int saleId = rs.getInt("sale_id");
                String productName = rs.getString("product_name");
                int quantity = rs.getInt("quantity");
                double unitPrice = rs.getDouble("unit_price");
                double subtotal = rs.getDouble("subtotal");
                
                tableModel.addRow(new Object[]{
                    saleItemId, saleId, productName, quantity, unitPrice, subtotal
                });
                
                totalItems += quantity;
                totalRevenue += subtotal;
                count++;
            }
            
            updateStats(totalItems, count, totalRevenue);
            saleIdActionField.setText("Enter Sale ID...");
            saleIdActionField.setForeground(new Color(150, 150, 150));
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "لا توجد نتائج للبحث", 
                                            "بحث", JOptionPane.INFORMATION_MESSAGE);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            System.out.println("❌ Error in advanced search: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في البحث المتقدم: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "الرجاء إدخال رقم صحيح لمعرف البيع", 
                                        "خطأ في الإدخال", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateStats(int totalItems, int totalSales, double totalRevenue) {
        DecimalFormat df = new DecimalFormat("0.00 $");
        
        if (totalItemsLabel != null) {
            totalItemsLabel.setText(String.valueOf(totalItems));
        }
        if (totalSalesLabel != null) {
            totalSalesLabel.setText(String.valueOf(totalSales));
        }
        if (totalRevenueLabel != null) {
            totalRevenueLabel.setText(df.format(totalRevenue));
        }
        if (lastUpdatedLabel != null) {
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
            String currentTime = dateFormat.format(new java.util.Date());
            lastUpdatedLabel.setText(currentTime);
        }
        
        System.out.println("📊 Sales Stats Updated - Items: " + totalItems + ", Sales: " + totalSales + ", Revenue: " + totalRevenue);
        
        revalidate();
        repaint();
    }

    // الدالة الرئيسية لتشغيل التطبيق
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesReport());
    }
}