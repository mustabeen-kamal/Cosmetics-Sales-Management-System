/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class SalesPanel extends JPanel {

    private JTextField txtSearchDate, txtSearchTransaction, txtSearchUserId;
    private JButton btnSearchDate, btnSearchTransaction, btnSearchUserId, btnRefresh;
    private JTable table;
    private DefaultTableModel tableModel;
    
    private JLabel lblTotalSales, lblNetProfit, lblAvgWeekly, lblAvgMonthly;

    private final SaleDAO saleDAO = new SaleDAO();

    public SalesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        UIStyleHelper.stylePanel(this, UIStyleHelper.LIGHT_GRAY);

        buildHeader();
        buildMainLayout();
        bindEvents();

        loadSalesData();
        loadSalesStats();
    }

    private void buildHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        UIStyleHelper.stylePanel(headerPanel, UIStyleHelper.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // العنوان
        JLabel titleLabel = new JLabel("SALES REPORTS");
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

        // معلومات المستخدم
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

        // العمود الأيسر - البحث والجدول
        JPanel leftColumn = new JPanel(new BorderLayout(0, 15));
        UIStyleHelper.stylePanel(leftColumn, UIStyleHelper.LIGHT_GRAY);

        leftColumn.add(buildSearchSection(), BorderLayout.NORTH);
        leftColumn.add(buildTableSection(), BorderLayout.CENTER);

        // العمود الأيمن - التقارير
        JPanel rightColumn = buildReportsSection();

        mainPanel.add(leftColumn);
        mainPanel.add(rightColumn);

        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel buildSearchSection() {
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));
        UIStyleHelper.stylePanel(searchPanel, UIStyleHelper.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Search Transactions"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // شبكة البحث
        JPanel searchGrid = new JPanel(new GridLayout(3, 2, 10, 10));
        UIStyleHelper.stylePanel(searchGrid, UIStyleHelper.WHITE);

        // تاريخ البحث
        JLabel lblDate = new JLabel("SEARCH BY DATE");
        lblDate.setFont(UIStyleHelper.FONT_LABEL);
        txtSearchDate = new JTextField();
        UIStyleHelper.styleTextField(txtSearchDate);
        txtSearchDate.setText(new SimpleDateFormat("MM/dd/yyyy").format(new Date()));
        
        btnSearchDate = new JButton("Search by Date");
        UIStyleHelper.stylePrimaryButton(btnSearchDate);

        // بحث برقم المعاملة
        JLabel lblTransaction = new JLabel("SEARCH BY TRANSACTION ID");
        lblTransaction.setFont(UIStyleHelper.FONT_LABEL);
        txtSearchTransaction = new JTextField();
        UIStyleHelper.styleTextField(txtSearchTransaction);
        
        btnSearchTransaction = new JButton("Search by Transaction");
        UIStyleHelper.stylePrimaryButton(btnSearchTransaction);

        // بحث برقم المستخدم
        JLabel lblUserId = new JLabel("SEARCH BY USER ID");
        lblUserId.setFont(UIStyleHelper.FONT_LABEL);
        txtSearchUserId = new JTextField();
        UIStyleHelper.styleTextField(txtSearchUserId);
        
        btnSearchUserId = new JButton("Search by User");
        UIStyleHelper.stylePrimaryButton(btnSearchUserId);

        // إضافة المكونات
        searchGrid.add(lblDate);
        searchGrid.add(txtSearchDate);
        searchGrid.add(lblTransaction);
        searchGrid.add(txtSearchTransaction);
        searchGrid.add(lblUserId);
        searchGrid.add(txtSearchUserId);

        // أزرار البحث
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        UIStyleHelper.stylePanel(buttonPanel, UIStyleHelper.WHITE);
        buttonPanel.add(btnSearchDate);
        buttonPanel.add(btnSearchTransaction);
        buttonPanel.add(btnSearchUserId);

        searchPanel.add(searchGrid);
        searchPanel.add(Box.createVerticalStrut(10));
        searchPanel.add(buttonPanel);

        return searchPanel;
    }

    private JPanel buildTableSection() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        UIStyleHelper.stylePanel(tablePanel, UIStyleHelper.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Sales History"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        tableModel = new DefaultTableModel(new Object[]{"SALE ID", "SALE DATE", "USER ID", "TOTAL AMOUNT"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UIStyleHelper.styleTable(table);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel buildReportsSection() {
        JPanel reportsPanel = new JPanel();
        reportsPanel.setLayout(new BoxLayout(reportsPanel, BoxLayout.Y_AXIS));
        UIStyleHelper.stylePanel(reportsPanel, UIStyleHelper.WHITE);
        reportsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Reports"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // شبكة الإحصائيات
        JPanel statsGrid = new JPanel(new GridLayout(4, 1, 10, 10));
        UIStyleHelper.stylePanel(statsGrid, UIStyleHelper.WHITE);

        // إجمالي المبيعات
        JPanel totalSalesCard = createStatCard("Total Profits", "$0.00", true);
        lblTotalSales = (JLabel) ((JPanel) totalSalesCard.getComponent(1)).getComponent(0);

        // صافي الربح
        JPanel netProfitCard = createStatCard("Net Profit", "$0.00", true);
        lblNetProfit = (JLabel) ((JPanel) netProfitCard.getComponent(1)).getComponent(0);

        // متوسط الأسبوعي
        JPanel avgWeeklyCard = createStatCard("Weekly Average Profit", "$0.00", false);
        lblAvgWeekly = (JLabel) ((JPanel) avgWeeklyCard.getComponent(1)).getComponent(0);

        // متوسط الشهري
        JPanel avgMonthlyCard = createStatCard("Monthly Average Profit", "$0.00", false);
        lblAvgMonthly = (JLabel) ((JPanel) avgMonthlyCard.getComponent(1)).getComponent(0);

        statsGrid.add(totalSalesCard);
        statsGrid.add(netProfitCard);
        statsGrid.add(avgWeeklyCard);
        statsGrid.add(avgMonthlyCard);

        // أزرار التقارير
        JPanel reportButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        UIStyleHelper.stylePanel(reportButtons, UIStyleHelper.WHITE);

     

        btnRefresh = new JButton("Refresh");
        UIStyleHelper.styleSecondaryButton(btnRefresh);

        reportButtons.add(btnRefresh);

        reportsPanel.add(statsGrid);
        reportsPanel.add(Box.createVerticalStrut(20));
        reportsPanel.add(reportButtons);

        return reportsPanel;
    }

    private JPanel createStatCard(String title, String value, boolean isLarge) {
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
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, isLarge ? 24 : 18));
        valueLabel.setForeground(new Color(44, 44, 44));

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        UIStyleHelper.stylePanel(valuePanel, UIStyleHelper.LIGHT_GRAY);
        valuePanel.add(valueLabel);

        card.add(titleLabel);
        card.add(valuePanel);

        return card;
    }

    private void bindEvents() {
        btnSearchDate.addActionListener(e -> searchByDate());
        btnSearchTransaction.addActionListener(e -> searchByTransactionId());
        btnSearchUserId.addActionListener(e -> searchByUserId());
        btnRefresh.addActionListener(e -> refreshData());
    }

    private void searchByDate() {
        try {
            String date = txtSearchDate.getText().trim();
            if (date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a date");
                return;
            }
            List<Sale> sales = saleDAO.searchByDate(date);
            populateTable(sales);
            loadSalesStats(); 
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private void searchByTransactionId() {
        try {
            String transactionId = txtSearchTransaction.getText().trim();
            if (transactionId.isEmpty()) {
                loadSalesData();
                return;
            }
            int saleId = Integer.parseInt(transactionId);
            List<Sale> sales = saleDAO.searchBySaleId(saleId);
            populateTable(sales);
            loadSalesStats();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid transaction ID");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private void searchByUserId() {
        try {
            String userId = txtSearchUserId.getText().trim();
            if (userId.isEmpty()) {
                loadSalesData();
                return;
            }
            int user = Integer.parseInt(userId);
            List<Sale> sales = saleDAO.searchByUserId(user);
            populateTable(sales);
            loadSalesStats();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid user ID");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }

    private void refreshData() {
        loadSalesData();
        loadSalesStats();
        clearSearchFields();
        JOptionPane.showMessageDialog(this, "Data refreshed successfully!");
    }

    private void generateReport1() {
        try {
            // جلب بيانات العناصر المباعة من قاعدة البيانات
            List<SaleItem> saleItems = saleDAO.getAllSoldItems();
            
            if (saleItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No sales items found in the database!", 
                    "Empty Report", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // تحويل البيانات إلى مصفوفة Object[][]
            Object[][] data = convertSaleItemsToData(saleItems);
            
           
            JOptionPane.showMessageDialog(this, 
                "Report generated successfully!\n" +
                "Total items: " + saleItems.size(), 
                "Report Ready", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error generating report: " + ex.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private Object[][] convertSaleItemsToData(List<SaleItem> saleItems) {
        Object[][] data = new Object[saleItems.size()][6];
        
        for (int i = 0; i < saleItems.size(); i++) {
            SaleItem item = saleItems.get(i);
            data[i][0] = item.getSaleItemId();
            data[i][1] = item.getSaleId();
            data[i][2] = item.getProductId();
            data[i][3] = item.getQuantity();
            data[i][4] = String.format("%.2f", item.getUnitPrice());
            data[i][5] = String.format("%.2f", item.getSubtotal());
        }
        
        return data;
    }

    private void loadSalesData() {
        try {
            List<Sale> sales = saleDAO.getAllSales();
            populateTable(sales);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading sales data: " + ex.getMessage());
        }
    }

    private void loadSalesStats() {
        try {
            SalesStats stats = saleDAO.getSalesStats();
            if (lblTotalSales != null) lblTotalSales.setText(String.format("$%.2f", stats.getTotalSales()));
            if (lblNetProfit != null) lblNetProfit.setText(String.format("$%.2f", stats.getNetProfit()));
            if (lblAvgWeekly != null) lblAvgWeekly.setText(String.format("$%.2f", stats.getAvgWeekly()));
            if (lblAvgMonthly != null) lblAvgMonthly.setText(String.format("$%.2f", stats.getAvgMonthly()));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading sales stats: " + ex.getMessage());
        }
    }

    private void populateTable(List<Sale> sales) {
        tableModel.setRowCount(0);
        for (Sale sale : sales) {
            tableModel.addRow(new Object[]{
                sale.getSaleId(),
                sale.getSaleDate(),
                sale.getUserId(),
                String.format("$%.2f", sale.getTotalAmount())
            });
        }
    }

    private void clearSearchFields() {
        txtSearchTransaction.setText("");
        txtSearchUserId.setText("");
    }

    void addWindowListener(WindowAdapter windowAdapter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}