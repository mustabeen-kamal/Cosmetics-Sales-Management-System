
package cosmetics_sales_management_system;


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.sql.SQLException;
import java.util.List;

public class InventoryPanel extends JPanel {

    private JTextField txtSearchId, txtSearchName;
    private JButton btnSearch, btnRefresh;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private JLabel lblTotalProducts, lblTotalStock, lblSalesPercentage;

    private final ProductDAO productDAO = new ProductDAO();

    public InventoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        UIStyleHelper.stylePanel(this, UIStyleHelper.LIGHT_GRAY);

        buildHeader();
        buildMainLayout();
        bindEvents();

        loadInventoryData();
        loadInventoryStats();
    }

    private void buildHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        UIStyleHelper.stylePanel(headerPanel, UIStyleHelper.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("INVENTORY REPORTS");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 44, 44));

        JLabel subtitleLabel = new JLabel("Cosmetics Sales Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(102, 102, 102));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        UIStyleHelper.stylePanel(titlePanel, UIStyleHelper.WHITE);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        JLabel userLabel = new JLabel("Logged in as: Manager");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        userLabel.setOpaque(true);
        userLabel.setBackground(new Color(225, 48, 108));
        userLabel.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void buildMainLayout() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        UIStyleHelper.stylePanel(mainPanel, UIStyleHelper.LIGHT_GRAY);

        // العمود الأيسر
        JPanel leftColumn = new JPanel(new BorderLayout(0, 15));
        UIStyleHelper.stylePanel(leftColumn, UIStyleHelper.LIGHT_GRAY);
        leftColumn.add(buildSearchSection(), BorderLayout.NORTH);
        leftColumn.add(buildTableSection(), BorderLayout.CENTER);

        // العمود الأيمن
        JPanel rightColumn = buildReportsSection();

        mainPanel.add(leftColumn);
        mainPanel.add(rightColumn);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildSearchSection() {
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        UIStyleHelper.stylePanel(searchPanel, UIStyleHelper.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Products"));

        JPanel searchGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        UIStyleHelper.stylePanel(searchGrid, UIStyleHelper.WHITE);

        JLabel lblId = new JLabel("PRODUCT ID");
        lblId.setFont(UIStyleHelper.FONT_LABEL);
        txtSearchId = new JTextField();
        UIStyleHelper.styleTextField(txtSearchId);
        
        JLabel lblName = new JLabel("PRODUCT NAME");
        lblName.setFont(UIStyleHelper.FONT_LABEL);
        txtSearchName = new JTextField();
        UIStyleHelper.styleTextField(txtSearchName);

        searchGrid.add(lblId);
        searchGrid.add(txtSearchId);
        searchGrid.add(lblName);
        searchGrid.add(txtSearchName);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        UIStyleHelper.stylePanel(buttonPanel, UIStyleHelper.WHITE);
        
        btnSearch = new JButton("Search");
        UIStyleHelper.stylePrimaryButton(btnSearch);
        
        btnRefresh = new JButton("Clear");
        UIStyleHelper.styleSecondaryButton(btnRefresh);

        buttonPanel.add(btnSearch);
        buttonPanel.add(btnRefresh);

        searchPanel.add(searchGrid);
        searchPanel.add(Box.createVerticalStrut(10));
        searchPanel.add(buttonPanel);

        return searchPanel;
    }

    private JPanel buildTableSection() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        UIStyleHelper.stylePanel(tablePanel, UIStyleHelper.WHITE);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Product Inventory"));

        tableModel = new DefaultTableModel(new Object[]{"PRODUCT ID", "PRODUCT NAME", "STOCK QUANTITY", "PROFIT %"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UIStyleHelper.styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane scrollPane = new JScrollPane(table);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel buildReportsSection() {
        JPanel reportsPanel = new JPanel();
        reportsPanel.setLayout(new BoxLayout(reportsPanel, BoxLayout.Y_AXIS));
        UIStyleHelper.stylePanel(reportsPanel, UIStyleHelper.WHITE);
        reportsPanel.setBorder(BorderFactory.createTitledBorder("Reports"));

        JPanel statsGrid = new JPanel(new GridLayout(3, 1, 10, 10));
        UIStyleHelper.stylePanel(statsGrid, UIStyleHelper.WHITE);

        // إحصائيات مبسطة
        JPanel totalProductsCard = createStatCard("Number of Products", "0");
        lblTotalProducts = (JLabel) ((JPanel) totalProductsCard.getComponent(1)).getComponent(0);

        JPanel totalStockCard = createStatCard("Total Stock", "0");
        lblTotalStock = (JLabel) ((JPanel) totalStockCard.getComponent(1)).getComponent(0);

        JPanel salesCard = createStatCard("Average Profit", "0%");
        lblSalesPercentage = (JLabel) ((JPanel) salesCard.getComponent(1)).getComponent(0);

        statsGrid.add(totalProductsCard);
        statsGrid.add(totalStockCard);
        statsGrid.add(salesCard);

        JPanel reportButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        UIStyleHelper.stylePanel(reportButtons, UIStyleHelper.WHITE);

     

        JButton btnRefreshStats = new JButton("Refresh");
        UIStyleHelper.styleSecondaryButton(btnRefreshStats);

        reportButtons.add(btnRefreshStats);

        reportsPanel.add(statsGrid);
        reportsPanel.add(Box.createVerticalStrut(20));
        reportsPanel.add(reportButtons);

        return reportsPanel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIStyleHelper.LIGHT_GRAY);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(225, 48, 108)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setForeground(new Color(102, 102, 102));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(new Color(44, 44, 44));

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        UIStyleHelper.stylePanel(valuePanel, UIStyleHelper.LIGHT_GRAY);
        valuePanel.add(valueLabel);

        card.add(titleLabel);
        card.add(valuePanel);

        return card;
    }

    private void bindEvents() {
        btnSearch.addActionListener(e -> performSearch());
        btnRefresh.addActionListener(e -> clearSearch());
    }

    private void performSearch() {
        try {
            String searchId = txtSearchId.getText().trim();
            String searchName = txtSearchName.getText().trim();

            List<Product> products;

            if (!searchId.isEmpty()) {
                int productId = Integer.parseInt(searchId);
                products = productDAO.searchByProductId(productId);
            } else if (!searchName.isEmpty()) {
                products = productDAO.searchByProductName(searchName);
            } else {
                products = productDAO.getAllProducts();
            }

            populateTable(products);
            loadInventoryStats();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Product ID");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private void clearSearch() {
        txtSearchId.setText("");
        txtSearchName.setText("");
        loadInventoryData();
    }

    private void printReport() {
        JOptionPane.showMessageDialog(this, "Print functionality would be implemented here");
    }

    private void loadInventoryData() {
        try {
            List<Product> products = productDAO.getAllProducts();
            populateTable(products);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading inventory data: " + ex.getMessage());
        }
    }

    private void loadInventoryStats() {
        try {
            InventoryStats stats = productDAO.getInventoryStats();
            lblTotalProducts.setText(String.valueOf(stats.getTotalProducts()));
            lblTotalStock.setText(String.valueOf(stats.getTotalStock()));
            lblSalesPercentage.setText(String.format("%.1f%%", stats.getAverageProfit()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading inventory stats: " + ex.getMessage());
        }
    }

    private void populateTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product product : products) {
            tableModel.addRow(new Object[]{
                product.getProductId(),
                product.getName(),
                product.getStockQuantity(),
                String.format("%.1f%%", product.getProfitPercentage())
            });
        }
    }

    void addWindowListener(WindowAdapter windowAdapter) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
