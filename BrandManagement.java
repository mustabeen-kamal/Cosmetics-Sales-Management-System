
package cosmetics_sales_management_system;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BrandManagement extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(194, 24, 91);
    private static final Color DARK_COLOR = new Color(51, 51, 51);
    private static final Color LIGHT_COLOR = new Color(245, 245, 245);
    private static final Color WHITE_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(224, 224, 224);
    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);

    // مكونات الواجهة
    private JTable brandsTable;
    private JTextField brandNameField;
    private JCheckBox activeCheckBox;
    private JTextField searchByNameField;
    private JTextField searchByIdField;
    
    // مكونات الإحصائيات
    private JLabel totalBrandsLabel;
    private JLabel activeBrandsLabel;
    private JLabel lastUpdateLabel;
    
    // نموذج البيانات
    private DefaultTableModel tableModel;
    
    // اتصال قاعدة البيانات
    private Connection connection;

    public BrandManagement() {
        initializeDatabase();
        
        setTitle("Brand Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(900, 700);
        
        getContentPane().setBackground(new Color(245, 247, 250));

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(245, 247, 250));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(WHITE_COLOR);
        contentPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        contentPanel.add(createHeaderPanel());
        contentPanel.add(createStatsBar());
        contentPanel.add(createSearchSection());
        contentPanel.add(createBrandsSection());
        contentPanel.add(createBrandForm());
        
        mainPanel.add(contentPanel);
        add(mainPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
        
        fillTable();
    }

    private void initializeDatabase() {
        try {
            connection = DatabaseConnection.getConnection();
            if (connection == null) {
                throw new SQLException("الاتصال غير متوفر");
            }
            System.out.println(" تم الاتصال بقاعدة البيانات بنجاح");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "خطأ في الاتصال بقاعدة البيانات: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(DARK_COLOR); 
        headerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Brand Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(WHITE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Comprehensive management of brands and suppliers");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(200, 200, 200));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(3));
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    private JPanel createStatsBar() {
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        statsPanel.setBackground(LIGHT_COLOR);
        statsPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        totalBrandsLabel = new JLabel("0");
        activeBrandsLabel = new JLabel("0");
        lastUpdateLabel = new JLabel("Today");
        
        totalBrandsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        totalBrandsLabel.setForeground(DARK_COLOR);
        
        activeBrandsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        activeBrandsLabel.setForeground(DARK_COLOR);
        
        lastUpdateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lastUpdateLabel.setForeground(DARK_COLOR);

        statsPanel.add(createSimpleStatItem("Total Brands:", totalBrandsLabel));
        statsPanel.add(createSimpleStatItem("Active Brands:", activeBrandsLabel));
        statsPanel.add(createSimpleStatItem("Last Update:", lastUpdateLabel));

        return statsPanel;
    }
    
    private JPanel createSimpleStatItem(String labelText, JLabel valueLabel) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        itemPanel.setBackground(LIGHT_COLOR);
        
        JLabel labelComp = new JLabel(labelText);
        labelComp.setForeground(new Color(119, 119, 119));
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        itemPanel.add(labelComp);
        itemPanel.add(valueLabel);
        
        return itemPanel;
    }

    private JPanel createSearchSection() {
        JPanel searchPanel = new JPanel(new BorderLayout(0, 15));
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR), 
            new EmptyBorder(20, 20, 20, 20)));
        searchPanel.setBackground(WHITE_COLOR);

        JPanel header = createSectionHeader("Search Brands");
        searchPanel.add(header, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        gridPanel.setBackground(WHITE_COLOR);
        
        gridPanel.add(createSearchBox("Brand Name", "Search by brand name..."));
        gridPanel.add(createSearchBox("Brand ID", "Search by brand ID..."));

        searchPanel.add(gridPanel, BorderLayout.CENTER);
        return searchPanel;
    }
    
    private JPanel createSearchBox(String labelText, String placeholder) {
        JPanel boxPanel = new JPanel(new BorderLayout(0, 5));
        boxPanel.setBackground(WHITE_COLOR);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(DARK_COLOR);
        boxPanel.add(label, BorderLayout.NORTH);
        
        JTextField inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputField.setPreferredSize(new Dimension(150, 30));
        
        if (labelText.equals("Brand Name")) {
            searchByNameField = inputField;
        } else if (labelText.equals("Brand ID")) {
            searchByIdField = inputField;
        }
        
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(PRIMARY_COLOR);
        searchButton.setForeground(WHITE_COLOR);
        searchButton.setFocusPainted(false);
        searchButton.setBorderPainted(false);
        searchButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchButton.setPreferredSize(new Dimension(80, 30));
        
        searchButton.addActionListener(e -> {
            if (labelText.equals("Brand Name")) {
                searchByName();
            } else if (labelText.equals("Brand ID")) {
                searchById();
            }
        });
        
        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        inputContainer.add(inputField, BorderLayout.CENTER);
        inputContainer.add(searchButton, BorderLayout.EAST);
        
        boxPanel.add(inputContainer, BorderLayout.CENTER);
        return boxPanel;
    }
    
    private JPanel createSectionHeader(String title) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setBackground(WHITE_COLOR);
        
        JLabel icon = new JLabel("●");
        icon.setFont(new Font("Serif", Font.BOLD, 16));
        icon.setForeground(PRIMARY_COLOR);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_COLOR);
        
        header.add(icon);
        header.add(titleLabel);
        return header;
    }

    private JPanel createBrandsSection() {
        JPanel brandsPanel = new JPanel(new BorderLayout(0, 15));
        brandsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR), 
            new EmptyBorder(20, 20, 20, 20)));
        brandsPanel.setBackground(WHITE_COLOR);

        JPanel header = createSectionHeader("Brand List");
        brandsPanel.add(header, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Name", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        brandsTable = new JTable(tableModel);
        brandsTable.setRowHeight(35);
        brandsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        brandsTable.getTableHeader().setBackground(new Color(248, 249, 250));
        brandsTable.getTableHeader().setPreferredSize(new Dimension(0, 40));
        brandsTable.setSelectionBackground(new Color(248, 249, 250));
        brandsTable.setSelectionForeground(DARK_COLOR);
        brandsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        brandsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        brandsTable.getColumnModel().getColumn(1).setPreferredWidth(300);
        brandsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        
        brandsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && brandsTable.getSelectedRow() != -1) {
                int selectedRow = brandsTable.getSelectedRow();
                brandNameField.setText(brandsTable.getValueAt(selectedRow, 1).toString());
                
                String status = brandsTable.getValueAt(selectedRow, 2).toString();
                activeCheckBox.setSelected(status.equals("Active"));
            }
        });
        
        brandsTable.getColumnModel().getColumn(2).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(value.toString());
            label.setOpaque(true);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(new EmptyBorder(8, 15, 8, 15));
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));

            if (value.equals("Active")) {
                label.setBackground(new Color(46, 125, 50, 25));
                label.setForeground(SUCCESS_COLOR);
                label.setText("● Active");
            } else {
                 label.setBackground(new Color(255, 204, 0, 25)); 
                 label.setForeground(new Color(255, 152, 0));
                 label.setText("● Inactive");
            }
            return label;
        });

        JScrollPane scrollPane = new JScrollPane(brandsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.setPreferredSize(new Dimension(0, 350));
        
        brandsPanel.add(scrollPane, BorderLayout.CENTER);
        return brandsPanel;
    }
    
    private JPanel createBrandForm() {
        JPanel formPanel = new JPanel(new BorderLayout(0, 20));
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        formPanel.setBackground(new Color(248, 249, 250));
        
        JPanel header = createSectionHeader("Manage Brands");
        header.setBackground(new Color(248, 249, 250));
        formPanel.add(header, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        fieldsPanel.setBackground(new Color(248, 249, 250));
        
        JPanel nameGroup = new JPanel(new BorderLayout(0, 5));
        nameGroup.setBackground(new Color(248, 249, 250));
        JLabel nameLabel = new JLabel("Brand Name");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        brandNameField = new JTextField();
        brandNameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brandNameField.setPreferredSize(new Dimension(0, 30));
        nameGroup.add(nameLabel, BorderLayout.NORTH);
        nameGroup.add(brandNameField, BorderLayout.CENTER);
        
        JPanel statusGroup = new JPanel(new BorderLayout(0, 5));
        statusGroup.setBackground(new Color(248, 249, 250));
        JLabel statusLabel = new JLabel("Brand Status");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        activeCheckBox = new JCheckBox("Brand is active and enabled", true);
        activeCheckBox.setBackground(new Color(248, 249, 250));
        activeCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        activeCheckBox.setForeground(DARK_COLOR);
        activeCheckBox.setIconTextGap(8);
        
        statusGroup.add(statusLabel, BorderLayout.NORTH);
        statusGroup.add(activeCheckBox, BorderLayout.CENTER);
        
        fieldsPanel.add(nameGroup);
        fieldsPanel.add(statusGroup);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonsPanel.setBackground(new Color(248, 249, 250));

        JButton addButton = createActionButton(" Add Brand", PRIMARY_COLOR, e -> addBrand());
        JButton editButton = createActionButton(" Edit Brand", PRIMARY_COLOR, e -> editBrand());
        JButton refreshButton = createActionButton(" Refresh List", DARK_COLOR, e -> fillTable());

        buttonsPanel.add(addButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(refreshButton);
        formPanel.add(buttonsPanel, BorderLayout.SOUTH);

        return formPanel;
    }
    
    private JButton createActionButton(String text, Color background, ActionListener listener) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(WHITE_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(130, 35));
        button.addActionListener(listener);
        return button;
    }

    private void fillTable() {
        try {
            tableModel.setRowCount(0);
            
            String query = "SELECT brand_id, brand_name, active FROM brands_table";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            int totalBrands = 0;
            int activeBrands = 0;
            
            while (rs.next()) {
                int brandId = rs.getInt("brand_id");
                String brandName = rs.getString("brand_name");
                boolean active = rs.getBoolean("active");
                
                System.out.println(" Loaded brand: " + brandId + " - " + brandName + " - Active: " + active);
                
                String status = active ? "Active" : "Inactive";
                tableModel.addRow(new Object[]{brandId, brandName, status});
                
                totalBrands++;
                if (active) activeBrands++;
            }
            
            updateStats(totalBrands, activeBrands);
            
            rs.close();
            stmt.close();
            clearFields();
            
            if (totalBrands == 0) {
                System.out.println(" No brands found in database!");
                JOptionPane.showMessageDialog(this, "لا توجد بيانات في جدول الماركات", 
                                            "معلومات", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.out.println("Error loading data: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في تحميل البيانات: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateStats(int totalBrands, int activeBrands) {
        if (totalBrandsLabel != null) {
            totalBrandsLabel.setText(String.valueOf(totalBrands));
            System.out.println("Updated total brands: " + totalBrands);
        } else {
            System.out.println(" totalBrandsLabel is null!");
        }
        
        if (activeBrandsLabel != null) {
            activeBrandsLabel.setText(String.valueOf(activeBrands));
            System.out.println(" Updated active brands: " + activeBrands);
        } else {
            System.out.println("activeBrandsLabel is null!");
        }
        
        if (lastUpdateLabel != null) {
            // تحديث تاريخ آخر تحديث بالوقت الحالي
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            String currentTime = dateFormat.format(new Date());
            lastUpdateLabel.setText(currentTime);
            System.out.println(" Updated last update: " + currentTime);
        } else {
            System.out.println("lastUpdateLabel is null!");
        }
        
        System.out.println(" Stats Updated - Total: " + totalBrands + ", Active: " + activeBrands);
        
        // إعادة رسم المكون للتأكد من التحديث
        revalidate();
        repaint();
    }

    private void addBrand() {
        try {
            String brandName = brandNameField.getText().trim();
            if (brandName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء إدخال اسم الماركة", 
                                            "تحذير", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String query = "INSERT INTO brands_table (brand_name, active) VALUES (?, ?)";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, brandName);
            stmt.setBoolean(2, activeCheckBox.isSelected());
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            if (rowsAffected > 0) {
                System.out.println("Brand added successfully: " + brandName);
                fillTable(); // سيحدث الإحصائيات تلقائياً
                JOptionPane.showMessageDialog(this, "تمت الإضافة بنجاح", 
                                            "نجاح", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.out.println("Error adding brand: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في الإضافة: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void editBrand() {
        try {
            int selectedRow = brandsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "الرجاء اختيار ماركة للتعديل", 
                                            "تحذير", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            int brandId = (int) brandsTable.getValueAt(selectedRow, 0);
            String brandName = brandNameField.getText().trim();
            
            if (brandName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "الرجاء إدخال اسم الماركة", 
                                            "تحذير", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String query = "UPDATE brands_table SET brand_name = ?, active = ? WHERE brand_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, brandName);
            stmt.setBoolean(2, activeCheckBox.isSelected());
            stmt.setInt(3, brandId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            if (rowsAffected > 0) {
                System.out.println("Brand updated successfully: " + brandId + " - " + brandName);
                fillTable(); // سيحدث الإحصائيات تلقائياً
                JOptionPane.showMessageDialog(this, "تم التعديل بنجاح", 
                                            "نجاح", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.out.println("Error updating brand: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في التعديل: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchByName() {
        try {
            String searchText = searchByNameField.getText().trim();
            if (searchText.isEmpty()) {
                fillTable();
                return;
            }
            
            tableModel.setRowCount(0);
            
            String query = "SELECT brand_id, brand_name, active FROM brands_table WHERE brand_name LIKE ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setString(1, "%" + searchText + "%");
            ResultSet rs = stmt.executeQuery();
            
            int count = 0;
            int activeCount = 0;
            
            while (rs.next()) {
                int brandId = rs.getInt("brand_id");
                String brandName = rs.getString("brand_name");
                boolean active = rs.getBoolean("active");
                
                String status = active ? "Active" : "Inactive";
                tableModel.addRow(new Object[]{brandId, brandName, status});
                count++;
                if (active) activeCount++;
            }
            
            updateStats(count, activeCount);
            
            rs.close();
            stmt.close();
            searchByNameField.setText("");
            
            System.out.println("Search by name found: " + count + " results");
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "لا توجد نتائج للبحث", 
                                            "بحث", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.out.println("Error searching by name: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في البحث: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchById() {
        try {
            String searchText = searchByIdField.getText().trim();
            if (searchText.isEmpty()) {
                fillTable();
                return;
            }
            
            tableModel.setRowCount(0);
            
            String query = "SELECT brand_id, brand_name, active FROM brands_table WHERE brand_id = ?";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(searchText));
            ResultSet rs = stmt.executeQuery();
            
            int count = 0;
            int activeCount = 0;
            
            while (rs.next()) {
                int brandId = rs.getInt("brand_id");
                String brandName = rs.getString("brand_name");
                boolean active = rs.getBoolean("active");
                
                String status = active ? "Active" : "Inactive";
                tableModel.addRow(new Object[]{brandId, brandName, status});
                count++;
                if (active) activeCount++;
            }
            
            updateStats(count, activeCount);
            
            rs.close();
            stmt.close();
            searchByIdField.setText("");
            
            System.out.println("Search by ID found: " + count + " results");
            
            if (count == 0) {
                JOptionPane.showMessageDialog(this, "لا توجد نتائج للبحث", 
                                            "بحث", JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (SQLException e) {
            System.out.println("Error searching by ID: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "خطأ في البحث: " + e.getMessage(), 
                                        "خطأ", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "الرجاء إدخال رقم صحيح للبحث", 
                                        "خطأ في الإدخال", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearFields() {
        brandNameField.setText("");
        activeCheckBox.setSelected(true);
        searchByNameField.setText("");
        searchByIdField.setText("");
        brandsTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BrandManagement());
    }
}