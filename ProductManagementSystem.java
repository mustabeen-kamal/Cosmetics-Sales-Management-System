/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.border.EmptyBorder;

public class ProductManagementSystem extends JFrame {
    private JTable productsTable;
    private DefaultTableModel tableModel;
    private JTextField productNameField, barcodeField, purchasePriceField, salePriceField, stockQtyField;
    private JTextField searchNameField, searchIdField, searchBarcodeField;
    private JComboBox<String> brandComboBox;
    
    private final Color PRIMARY_COLOR = new Color(194, 24, 91);
    private final Color DARK_COLOR = new Color(51, 51, 51);
    private final Color LIGHT_COLOR = new Color(245, 245, 245);
    private final Color BORDER_COLOR = new Color(224, 224, 224);
    
    private final ProductDAO productDAO = new ProductDAO();

    public ProductManagementSystem() {
        initializeUI();
        setupComponents();
        loadProductsData();
        loadBrandsData();
    }
    
    private void initializeUI() {
        setTitle("Product Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800); 
        setLocationRelativeTo(null);
        
        getContentPane().setBackground(new Color(245, 247, 250));
        setLayout(new BorderLayout());
    }
    
    private void setupComponents() {
        JPanel container = new JPanel();
        container.setLayout(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        container.add(createHeader(), BorderLayout.NORTH);
        container.add(createContentPanel(), BorderLayout.CENTER);
        
        add(container);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DARK_COLOR);
        header.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel title = new JLabel("Product Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Complete inventory and product management solution");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 5)));
        header.add(subtitle);
        
        return header;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        
        // شريط الإحصائيات
        contentPanel.add(createStatsBar());
        
        // قسم البحث
        contentPanel.add(createSearchSection());
        
        // قائمة المنتجات
        contentPanel.add(createProductsSection());
        
        // إدارة المنتجات
        contentPanel.add(createManagementSection());
        
        return contentPanel;
    }
    
    private JPanel createStatsBar() {
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        statsBar.setBackground(LIGHT_COLOR);
        statsBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        
        try {
            int totalProducts = productDAO.getAllProducts().size();
            int lowStockProducts = productDAO.getLowStockProducts().size();
            
            statsBar.add(createStatItem("Total Products:", String.valueOf(totalProducts)));
            statsBar.add(createStatItem("Low Stock Items:", String.valueOf(lowStockProducts)));
            statsBar.add(createStatItem("Last Updated:", "Now"));
        } catch (SQLException e) {
            statsBar.add(createStatItem("Error:", "DB Connection"));
        }
        
        return statsBar;
    }
    
    private JPanel createStatItem(String label, String value) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        item.setBackground(LIGHT_COLOR);
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        item.add(labelLbl);
        item.add(valueLbl);
        
        return item;
    }
    
    private JPanel createSearchSection() {
        JPanel searchSection = new JPanel();
        searchSection.setLayout(new BoxLayout(searchSection, BoxLayout.Y_AXIS));
        searchSection.setBackground(Color.WHITE);
        searchSection.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(Color.WHITE);
        
        JLabel sectionTitle = new JLabel("Advanced Search");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        searchSection.add(sectionHeader);
        searchSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        searchGrid.setBackground(Color.WHITE);
        
        searchGrid.add(createSearchBox("Product Name", "Enter product name...", "name"));
        searchGrid.add(createSearchBox("Product ID", "Enter product ID...", "id"));
        searchGrid.add(createSearchBox("Barcode", "Enter barcode...", "barcode"));
        
        searchSection.add(searchGrid);
        
        return searchSection;
    }
    
    private JPanel createSearchBox(String label, String placeholder, String type) {
        JPanel searchBox = new JPanel();
        searchBox.setLayout(new BoxLayout(searchBox, BoxLayout.Y_AXIS));
        searchBox.setBackground(Color.WHITE);
        
        JLabel searchLabel = new JLabel(label);
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchLabel.setForeground(DARK_COLOR);
        searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBackground(Color.WHITE);
        inputContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        inputContainer.setMaximumSize(new Dimension(300, 35));
        
        JTextField searchField = new JTextField(placeholder);
        searchField.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JButton searchBtn = createButton("  Search  ", PRIMARY_COLOR);
        searchBtn.setPreferredSize(new Dimension(90, 35));
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        inputContainer.add(searchField, BorderLayout.CENTER);
        inputContainer.add(searchBtn, BorderLayout.EAST);
        
        switch(type) {
            case "name":
                searchNameField = searchField;
                searchBtn.addActionListener(e -> searchByName());
                break;
            case "id":
                searchIdField = searchField;
                searchBtn.addActionListener(e -> searchById());
                break;
            case "barcode":
                searchBarcodeField = searchField;
                searchBtn.addActionListener(e -> searchByBarcode());
                break;
        }
        
        searchBox.add(searchLabel);
        searchBox.add(Box.createRigidArea(new Dimension(0, 5)));
        searchBox.add(inputContainer);
        
        return searchBox;
    }
    
    private JPanel createProductsSection() {
        JPanel productsSection = new JPanel();
        productsSection.setLayout(new BoxLayout(productsSection, BoxLayout.Y_AXIS));
        productsSection.setBackground(Color.WHITE);
        productsSection.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(Color.WHITE);
        
        JLabel sectionTitle = new JLabel("Products List");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        productsSection.add(sectionHeader);
        productsSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // الجدول مع عمود البراند والباركود
        String[] columns = {"ID", "Name", "Brand", "Barcode", "Purchase Price", "Sale Price", "Stock Qty"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        productsTable = new JTable(tableModel);
        productsTable.setRowHeight(35);
        productsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        productsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        productsTable.getTableHeader().setBackground(new Color(248, 249, 250));
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        productsTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                fillFormFromSelectedRow();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(productsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.setPreferredSize(new Dimension(1000, 280));
        
        productsSection.add(scrollPane);
        
        return productsSection;
    }
    
    private JPanel createManagementSection() {
        JPanel managementSection = new JPanel();
        managementSection.setLayout(new BoxLayout(managementSection, BoxLayout.Y_AXIS));
        managementSection.setBackground(new Color(248, 249, 250));
        managementSection.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(new Color(248, 249, 250));
        
        JLabel sectionTitle = new JLabel("Product Management");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        managementSection.add(sectionHeader);
        managementSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel formGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        formGrid.setBackground(new Color(248, 249, 250));
        
        formGrid.add(createFormField("Product Name", "Enter product name"));
        formGrid.add(createBrandComboBox());
        formGrid.add(createFormField("Barcode", "Enter barcode"));
        formGrid.add(createFormField("Purchase Price", "0.00"));
        formGrid.add(createFormField("Sale Price", "0.00"));
        formGrid.add(createFormField("Stock Qty", "0"));
        
        managementSection.add(formGrid);
        managementSection.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // أزرار التعديل والحذف
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setBackground(new Color(248, 249, 250));
        
        JButton btnAdd = createButton("Add Product", PRIMARY_COLOR);
        JButton btnEdit = createButton("Edit Product", new Color(255, 152, 0));
        JButton btnDelete = createButton("Delete Product", new Color(198, 40, 40));
        JButton btnRefresh = createButton("Refresh", new Color(46, 125, 50));
        
        btnAdd.addActionListener(e -> addProduct());
        btnEdit.addActionListener(e -> editProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnRefresh.addActionListener(e -> refreshData());
        
        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnEdit);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnRefresh);
        
        managementSection.add(buttonsPanel);
        
        return managementSection;
    }
    
    private JPanel createFormField(String label, String placeholder) {
        JPanel formGroup = new JPanel();
        formGroup.setLayout(new BoxLayout(formGroup, BoxLayout.Y_AXIS));
        formGroup.setBackground(new Color(248, 249, 250));
        
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setForeground(DARK_COLOR);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField textField = new JTextField(placeholder);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        textField.setMaximumSize(new Dimension(300, 35));
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // حفظ المرجع للحقول
        switch(label) {
            case "Product Name": productNameField = textField; break;
            case "Barcode": barcodeField = textField; break;
            case "Purchase Price": purchasePriceField = textField; break;
            case "Sale Price": salePriceField = textField; break;
            case "Stock Qty": stockQtyField = textField; break;
        }
        
        formGroup.add(fieldLabel);
        formGroup.add(Box.createRigidArea(new Dimension(0, 5)));
        formGroup.add(textField);
        
        return formGroup;
    }
    
    private JPanel createBrandComboBox() {
        JPanel formGroup = new JPanel();
        formGroup.setLayout(new BoxLayout(formGroup, BoxLayout.Y_AXIS));
        formGroup.setBackground(new Color(248, 249, 250));
        
        JLabel fieldLabel = new JLabel("Brand");
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fieldLabel.setForeground(DARK_COLOR);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        brandComboBox = new JComboBox<>();
        brandComboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        brandComboBox.setMaximumSize(new Dimension(300, 35));
        brandComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        brandComboBox.setBackground(Color.WHITE);
        
        formGroup.add(fieldLabel);
        formGroup.add(Box.createRigidArea(new Dimension(0, 5)));
        formGroup.add(brandComboBox);
        
        return formGroup;
    }
    
    private JButton createButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    // دالة لتحميل البراندات من قاعدة البيانات
    private void loadBrandsData() {
        try {
            List<String> brands = getBrandsFromDatabase();
            brandComboBox.removeAllItems();
            brandComboBox.addItem(""); 
            
            for (String brand : brands) {
                brandComboBox.addItem(brand);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading brands: " + e.getMessage());
        }
    }
    
    private List<String> getBrandsFromDatabase() throws SQLException {
        List<String> brands = new ArrayList<>();
        String sql = "SELECT brand_name FROM brands_table ORDER BY brand_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                brands.add(rs.getString("brand_name"));
            }
        }
        return brands;
    }
    
    // دالة جديدة لجلب brand_id من اسم البراند
    private int getBrandIdByName(String brandName) throws SQLException {
        if (brandName == null || brandName.isEmpty()) {
            return 0;
        }
        
        String sql = "SELECT brand_id FROM brands_table WHERE brand_name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, brandName);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("brand_id");
                }
            }
        }
        return 0;
    }
    
    private void loadProductsData() {
        try {
            List<Product> products = productDAO.getAllProducts();
            populateTable(products);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }
    }
    
    private void populateTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product product : products) {
            try {
                tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getName(),
                    getBrandName(product.getProductId()),
                    getBarcode(product.getProductId()), 
                    String.format("$%.2f", product.getPurchasePrice()),  // التعديل هنا
                    String.format("$%.2f", product.getSalePrice()),      // التعديل هنا
                    product.getStockQuantity()
                });
            } catch (SQLException e) {
                tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getName(),
                    "N/A",
                    "N/A",
                    String.format("$%.2f", product.getPurchasePrice()),
                    String.format("$%.2f", product.getSalePrice()),
                    product.getStockQuantity()
                });
            }
        }
    }
    
    // دالة جديدة لجلب اسم البراند من product_id
    private String getBrandName(int productId) throws SQLException {
        String sql = "SELECT b.brand_name FROM products_table p " +
                    "JOIN brands_table b ON p.brand_id = b.brand_id " +
                    "WHERE p.product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, productId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("brand_name");
                }
            }
        }
        return "";
    }
    
    // دالة جديدة لجلب الباركود من product_id
    private String getBarcode(int productId) throws SQLException {
        String sql = "SELECT barcode FROM products_table WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, productId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String barcode = rs.getString("barcode");
                    return (barcode != null && !barcode.isEmpty()) ? barcode : "N/A";
                }
            }
        }
        return "N/A";
    }
    
    // دالة  لملء النموذج من الصف المحدد
    private void fillFormFromSelectedRow() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow >= 0) {
            try {
                productNameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                
                String brand = tableModel.getValueAt(selectedRow, 2).toString();
                brandComboBox.setSelectedItem(brand.equals("N/A") ? "" : brand);
                
                String barcode = tableModel.getValueAt(selectedRow, 3).toString();
                barcodeField.setText(barcode.equals("N/A") ? "" : barcode);
                
                String purchasePrice = tableModel.getValueAt(selectedRow, 4).toString();
                purchasePriceField.setText(purchasePrice.replace("$", ""));
                
                String salePrice = tableModel.getValueAt(selectedRow, 5).toString();
                salePriceField.setText(salePrice.replace("$", ""));
                
                stockQtyField.setText(tableModel.getValueAt(selectedRow, 6).toString());
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error loading product data: " + e.getMessage());
            }
        }
    }
    
    private void searchByName() {
        try {
            String name = searchNameField.getText().trim();
            List<Product> products;
            
            if (name.isEmpty()) {
                products = productDAO.getAllProducts();
            } else {
                products = productDAO.searchByProductName(name);
            }
            
            populateTable(products);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
        }
    }
    
    private void searchById() {
        try {
            String idText = searchIdField.getText().trim();
            List<Product> products;
            
            if (idText.isEmpty()) {
                products = productDAO.getAllProducts();
            } else {
                int id = Integer.parseInt(idText);
                products = productDAO.searchByProductId(id);
            }
            
            populateTable(products);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid product ID");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
        }
    }
    
    private void searchByBarcode() {
        try {
            String barcode = searchBarcodeField.getText().trim();
            List<Product> products;
            
            if (barcode.isEmpty()) {
                products = productDAO.getAllProducts();
            } else {
                products = productDAO.searchByBarcode(barcode);
            }
            
            populateTable(products);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search error: " + e.getMessage());
        }
    }
    
    private void addProduct() {
        try {
            String name = productNameField.getText().trim();
            String brandName = (String) brandComboBox.getSelectedItem();
            String barcode = barcodeField.getText().trim();
            double purchasePrice = Double.parseDouble(purchasePriceField.getText().trim());
            double salePrice = Double.parseDouble(salePriceField.getText().trim());
            int stockQty = Integer.parseInt(stockQtyField.getText().trim());
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name");
                return;
            }
            
            if (brandName == null || brandName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a brand");
                return;
            }
            
            int brandId = getBrandIdByName(brandName);
            
            // التحقق من عدم تكرار الباركود
            if (!barcode.isEmpty()) {
                String checkSql = "SELECT COUNT(*) FROM products_table WHERE barcode = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pst = conn.prepareStatement(checkSql)) {
                    pst.setString(1, barcode);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            JOptionPane.showMessageDialog(this, "Barcode already exists!");
                            return;
                        }
                    }
                }
            }
            
            String sql = "INSERT INTO products_table (name, brand_id, barcode, purchase_price, sale_price, stock_quantity) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, name);
                pst.setInt(2, brandId);
                pst.setString(3, barcode);
                pst.setDouble(4, purchasePrice);
                pst.setDouble(5, salePrice);
                pst.setInt(6, stockQty);
                pst.executeUpdate();
            }
            
            JOptionPane.showMessageDialog(this, "Product added successfully!");
            clearForm();
            refreshData();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for prices and quantity");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
    
    private void editProduct() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to edit");
            return;
        }
        
        try {
            int productId = (int) tableModel.getValueAt(selectedRow, 0);
            String name = productNameField.getText().trim();
            String brandName = (String) brandComboBox.getSelectedItem();
            String barcode = barcodeField.getText().trim();
            double purchasePrice = Double.parseDouble(purchasePriceField.getText().trim());
            double salePrice = Double.parseDouble(salePriceField.getText().trim());
            int stockQty = Integer.parseInt(stockQtyField.getText().trim());
            
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name");
                return;
            }
            
            if (brandName == null || brandName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a brand");
                return;
            }
            
            int brandId = getBrandIdByName(brandName);
            
            // التحقق من عدم تكرار الباركود (استثناء المنتج الحالي)
            if (!barcode.isEmpty()) {
                String checkSql = "SELECT COUNT(*) FROM products_table WHERE barcode = ? AND product_id != ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pst = conn.prepareStatement(checkSql)) {
                    pst.setString(1, barcode);
                    pst.setInt(2, productId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            JOptionPane.showMessageDialog(this, "Barcode already exists for another product!");
                            return;
                        }
                    }
                }
            }
            
            // تحديث المنتج في قاعدة البيانات
            String sql = "UPDATE products_table SET name = ?, brand_id = ?, barcode = ?, " +
                        "purchase_price = ?, sale_price = ?, stock_quantity = ? " +
                        "WHERE product_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, name);
                pst.setInt(2, brandId);
                pst.setString(3, barcode);
                pst.setDouble(4, purchasePrice);
                pst.setDouble(5, salePrice);
                pst.setInt(6, stockQty);
                pst.setInt(7, productId);
                pst.executeUpdate();
            }
            
            JOptionPane.showMessageDialog(this, "Product updated successfully!");
            clearForm();
            refreshData();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values for prices and quantity");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }
    
    private void deleteProduct() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete");
            return;
        }
        
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        String productName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete product: " + productName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // حذف المنتج من قاعدة البيانات
                String sql = "DELETE FROM products_table WHERE product_id = ?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pst = conn.prepareStatement(sql)) {
                    pst.setInt(1, productId);
                    pst.executeUpdate();
                }
                
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                refreshData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }
    
    private void refreshData() {
        loadProductsData();
        loadBrandsData();
        clearForm();
        JOptionPane.showMessageDialog(this, "Data refreshed!");
    }
    
    private void clearForm() {
        productNameField.setText("");
        brandComboBox.setSelectedIndex(0);
        barcodeField.setText("");
        purchasePriceField.setText("0.00");
        salePriceField.setText("0.00");
        stockQtyField.setText("0");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new ProductManagementSystem().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error starting application: " + e.getMessage());
            }
        });
    }
}