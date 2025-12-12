
package cosmetics_sales_management_system;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.sql.SQLException;
import java.util.List;

public class LowStockAlertPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    
    private final ProductDAO productDAO = new ProductDAO();

    public LowStockAlertPanel() {
        initializeUI();
        loadLowStockProducts();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(248, 249, 250));

        buildHeader();
        buildAlertSection();
    }

    private void buildHeader() {
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(248, 249, 250));
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("INVENTORY ALERT");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 44, 44));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Cosmetics Sales Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(102, 102, 102));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void buildAlertSection() {
        JPanel alertPanel = new JPanel();
        alertPanel.setLayout(new BorderLayout(0, 15)); 
        alertPanel.setBackground(Color.WHITE);
        alertPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, new Color(220, 53, 69)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Alert Header with Icon
        JPanel alertHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        alertHeader.setBackground(Color.WHITE);
        
        JLabel alertIcon = new JLabel("⚠");
        alertIcon.setFont(new Font("Segoe UI", Font.BOLD, 18));
        alertIcon.setForeground(new Color(220, 53, 69));
        
        JLabel alertTitle = new JLabel("Low Stock Warning");
        alertTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        alertTitle.setForeground(new Color(220, 53, 69));

        alertHeader.add(alertIcon);
        alertHeader.add(alertTitle);

        JLabel alertMessage = new JLabel(
            "<html><div style='text-align: center;'>The following products are almost out of stock and require immediate attention.</div></html>"
        );
        alertMessage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        alertMessage.setForeground(new Color(44, 44, 44));
        alertMessage.setHorizontalAlignment(SwingConstants.CENTER);
        alertMessage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 227, 227), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        alertMessage.setBackground(new Color(255, 245, 245));
        alertMessage.setOpaque(true);
        alertMessage.setPreferredSize(new Dimension(0, 50)); 

        JPanel tableSection = new JPanel(new BorderLayout(0, 5));
        tableSection.setBackground(Color.WHITE);
        
        JLabel tableTitle = new JLabel("Critical Stock Levels");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tableTitle.setForeground(new Color(44, 44, 44));
        tableTitle.setHorizontalAlignment(SwingConstants.LEFT);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 5, 5, 0));

        tableModel = new DefaultTableModel(new Object[]{"ID", "PRODUCT NAME", "STOCK QTY"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 350)); 
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(233, 236, 239), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        tableSection.add(tableTitle, BorderLayout.NORTH);
        tableSection.add(scrollPane, BorderLayout.CENTER);

        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(new Color(248, 249, 250));
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 48, 108)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel actionsTitle = new JLabel("Recommended Actions:");
        actionsTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        actionsTitle.setForeground(new Color(44, 44, 44));

        JTextArea actionsContent = new JTextArea(
            "• Contact suppliers for immediate restocking\n" +
            "• Consider temporary removal from sales floor\n" +
            "• Update inventory management system\n" +
            "• Notify purchasing department"
        );
        actionsContent.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        actionsContent.setForeground(new Color(102, 102, 102));
        actionsContent.setBackground(new Color(248, 249, 250));
        actionsContent.setEditable(false);
        actionsContent.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));

        actionsPanel.add(actionsTitle);
        actionsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        actionsPanel.add(actionsContent);

        alertPanel.add(alertHeader, BorderLayout.NORTH);
        alertPanel.add(alertMessage, BorderLayout.CENTER);
        
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.add(tableSection, BorderLayout.CENTER);
        centerPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        alertPanel.add(centerPanel, BorderLayout.SOUTH);

        add(alertPanel, BorderLayout.CENTER);
    }

    private void loadLowStockProducts() {
        try {
            List<Product> lowStockProducts = productDAO.getLowStockProducts();
            populateTable(lowStockProducts);
            
            // إذا لم توجد منتجات مخزونها منخفض
            if (lowStockProducts.isEmpty()) {
                showNoAlertsMessage();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading low stock products: " + ex.getMessage(), 
                                        "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product product : products) {
            tableModel.addRow(new Object[]{
                product.getProductId(),
                product.getName(),
                product.getStockQuantity()
            });
        }
        
        // تكبير الصفوف حسب عدد المنتجات
        if (products.size() > 0) {
            table.setRowHeight(35); 
        }
    }

    private void showNoAlertsMessage() {
        JPanel centerPanel = (JPanel) getComponent(1);
        centerPanel.removeAll();
        
        JPanel messagePanel = new JPanel();
        messagePanel.setLayout(new BoxLayout(messagePanel, BoxLayout.Y_AXIS));
        messagePanel.setBackground(Color.WHITE);
        messagePanel.setBorder(BorderFactory.createEmptyBorder(100, 50, 100, 50));
        
        JLabel iconLabel = new JLabel("✅");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        iconLabel.setForeground(new Color(46, 125, 50));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel noAlertsLabel = new JLabel("No Low Stock Alerts");
        noAlertsLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        noAlertsLabel.setForeground(new Color(46, 125, 50));
        noAlertsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel messageLabel = new JLabel("All products are sufficiently stocked.");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(new Color(102, 102, 102));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        messagePanel.add(iconLabel);
        messagePanel.add(Box.createRigidArea(new Dimension(0, 20)));
        messagePanel.add(noAlertsLabel);
        messagePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        messagePanel.add(messageLabel);
        
        centerPanel.add(messagePanel, BorderLayout.CENTER);
        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35); 
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(44, 44, 44));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40)); 
        
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 2 && row < table.getRowCount()) {
                    try {
                        Object qtyObj = table.getValueAt(row, 2);
                        if (qtyObj != null) {
                            int qty = Integer.parseInt(qtyObj.toString());
                            if (qty <= 3) {
                                c.setBackground(new Color(255, 220, 220)); 
                                c.setForeground(new Color(220, 53, 69));
                                ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 13));
                            } else if (qty <= 7) {
                                c.setBackground(new Color(255, 240, 205)); 
                                c.setForeground(new Color(133, 100, 4));
                            } else if (qty <= 15) {
                                c.setBackground(new Color(220, 240, 255)); 
                                c.setForeground(new Color(0, 86, 179));
                            } else {
                                c.setBackground(Color.WHITE);
                                c.setForeground(Color.BLACK);
                            }
                        }
                    } catch (NumberFormatException e) {
                    }
                }
                
                if (isSelected) {
                    c.setBackground(new Color(225, 48, 108, 50));
                }
                
                return c;
            }
        });
        
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(300);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
    }

    void addWindowListener(WindowAdapter windowAdapter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}