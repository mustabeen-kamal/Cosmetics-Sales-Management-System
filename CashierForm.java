
package cosmetics_sales_management_system;

import java.lang.Thread;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class CashierForm extends JFrame {
    private JTextField txtBarcode, txtQty;
    private JTable tblInvoice;
    private JLabel lblTotal, lblUserInfo;
    private JPanel topPanel, middlePanel, bottomPanel, buttonPanel;
    private JButton btnSave, btnAdd;
    private String username;
    private int userId;
    private int userType;
    private SaleDAO saleDAO = new SaleDAO();
    private ProductDAO productDAO = new ProductDAO();
    private List<SaleItem> currentItems = new ArrayList<>();
    private JTextField activeTextField; // لتتبع الحقل النشط

    public CashierForm(String username, int userId, int userType) {
        this.username = username;
        this.userId = userId;
        this.userType = userType;
        initializeUI();
    }

    public CashierForm() {
        this("Guest", 0, 2);
    }

    private void initializeUI() {
        setTitle("Cashier System - Welcome " + username);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ===== Top Panel =====
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLACK);
        topPanel.setPreferredSize(new Dimension(getWidth(), 100));
        add(topPanel, BorderLayout.NORTH);
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userPanel.setBackground(Color.BLACK);
        String roleName = userType == 1 ? "Administrator" : "Cashier";
        lblUserInfo = new JLabel("Welcome " + username + "    ID: " + userId + "    Role: " + roleName);
        lblUserInfo.setForeground(Color.WHITE);
        lblUserInfo.setFont(new Font("Arial", Font.BOLD, 20));
        userPanel.add(lblUserInfo);
        topPanel.add(userPanel, BorderLayout.WEST);

        JButton btnChangePassword = new JButton("Change Password");
        btnChangePassword.setBackground(new Color(225, 48, 108));
        btnChangePassword.setForeground(Color.WHITE);
        btnChangePassword.setFont(new Font("Arial", Font.BOLD, 16));
        btnChangePassword.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnChangePassword.setFocusPainted(false);
        btnChangePassword.setPreferredSize(new Dimension(200, 45));
        btnChangePassword.addActionListener(e -> openChangePassword());

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(44, 44, 44));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 16));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btnLogout.setFocusPainted(false);
        btnLogout.setPreferredSize(new Dimension(150, 45));
        btnLogout.addActionListener(e -> logout());

        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        passwordPanel.setBackground(Color.BLACK);
        passwordPanel.add(btnChangePassword);
        passwordPanel.add(btnLogout);
        topPanel.add(passwordPanel, BorderLayout.EAST);

        // ===== Main Content =====
        JPanel contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        // Left Panel - Number Buttons
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(350, 0));
btnSave = new JButton("Save Invoice (F2)");
        btnSave.setBackground(new Color(225, 48, 108));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 18));
        btnSave.setPreferredSize(new Dimension(320, 50));
        JPanel savePanel = new JPanel();
        savePanel.setBackground(Color.WHITE);
        savePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        savePanel.add(btnSave);
        leftPanel.add(savePanel, BorderLayout.NORTH);

        buttonPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        for (int i = 1; i <= 9; i++) {
            buttonPanel.add(createNumberButton(String.valueOf(i)));
        }
        JButton btnBackspace = createNumberButton("←");
        btnBackspace.setBackground(Color.GRAY);
        btnBackspace.setForeground(Color.BLACK);
        buttonPanel.add(btnBackspace);
        JButton btn0 = createNumberButton("0");
        buttonPanel.add(btn0);
        JButton btnDot = createNumberButton(".");
        btnDot.setBackground(Color.GRAY);
        btnDot.setForeground(Color.BLACK);
        buttonPanel.add(btnDot);
        leftPanel.add(buttonPanel, BorderLayout.CENTER);
        contentPanel.add(leftPanel, BorderLayout.WEST);

        // Middle panel
        middlePanel = new JPanel(new BorderLayout());
        middlePanel.setBackground(Color.WHITE);
        contentPanel.add(middlePanel, BorderLayout.CENTER);

        JPanel barcodePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barcodePanel.setBackground(Color.WHITE);
        barcodePanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JLabel lblBarcode = new JLabel("Enter barcode or product code:");
        lblBarcode.setFont(new Font("Arial", Font.BOLD, 18));
        txtBarcode = new JTextField(15);
        txtBarcode.setFont(new Font("Arial", Font.PLAIN, 18));
        txtBarcode.setPreferredSize(new Dimension(200, 45));
        txtBarcode.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        txtBarcode.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                activeTextField = txtBarcode;
            }
        });

        JLabel lblQty = new JLabel("Qty:");
        lblQty.setFont(new Font("Arial", Font.BOLD, 18));
        txtQty = new JTextField("1", 5);
        txtQty.setFont(new Font("Arial", Font.PLAIN, 18));
        txtQty.setPreferredSize(new Dimension(80, 45));
        txtQty.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        txtQty.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                activeTextField = txtQty;
            }
        });

        btnAdd = new JButton("Add");
        btnAdd.setBackground(new Color(0, 153, 76));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Arial", Font.BOLD, 16));
        btnAdd.addActionListener(e -> processBarcodeWithQty());

        barcodePanel.add(lblBarcode);
        barcodePanel.add(txtBarcode);
        barcodePanel.add(lblQty);
        barcodePanel.add(txtQty);
        barcodePanel.add(btnAdd);
        middlePanel.add(barcodePanel, BorderLayout.NORTH);
String[] columns = {"ID", "Product Name", "Barcode", "Qty", "Price", "Subtotal"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInvoice = new JTable(model);
        tblInvoice.setRowHeight(40);
        tblInvoice.setFont(new Font("Arial", Font.PLAIN, 16));
        tblInvoice.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        tblInvoice.getTableHeader().setBackground(new Color(240, 240, 240));
        tblInvoice.getTableHeader().setPreferredSize(new Dimension(0, 50));
        JScrollPane scroll = new JScrollPane(tblInvoice);
        middlePanel.add(scroll, BorderLayout.CENTER);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalPanel.setBackground(Color.WHITE);
        totalPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        lblTotal = new JLabel("Total: 0.00 $");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 24));
        lblTotal.setForeground(new Color(225, 48, 108));
        totalPanel.add(lblTotal);
        middlePanel.add(totalPanel, BorderLayout.SOUTH);

        // Bottom
        bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setPreferredSize(new Dimension(getWidth(), 100));
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 25, 25));
        bottomButtons.setBackground(Color.WHITE);

        JButton btnViewReceipt = new JButton("Print Receipt");
        btnViewReceipt.setBackground(new Color(225, 48, 108));
        btnViewReceipt.setForeground(Color.WHITE);
        btnViewReceipt.setFont(new Font("Arial", Font.BOLD, 18));
        btnViewReceipt.setPreferredSize(new Dimension(180, 55));
        btnViewReceipt.addActionListener(e -> {
            Thread t = new Thread(this::saveReceiptInThread);
            t.start();
        });

        JButton btnDelete = new JButton("Delete Item");
        btnDelete.setBackground(Color.GRAY);
        btnDelete.setForeground(Color.BLACK);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 18));
        btnDelete.setPreferredSize(new Dimension(180, 55));

        JButton btnClearAll = new JButton("Clear All");
        btnClearAll.setBackground(new Color(255, 152, 0));
        btnClearAll.setForeground(Color.WHITE);
        btnClearAll.setFont(new Font("Arial", Font.BOLD, 18));
        btnClearAll.setPreferredSize(new Dimension(160, 55));
        btnClearAll.addActionListener(e -> clearAllItems());

        bottomButtons.add(btnClearAll);
        bottomButtons.add(btnDelete);
        bottomButtons.add(btnViewReceipt);
        bottomPanel.add(bottomButtons, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        setupBarcodeListener();
        setupQtyListener();
        setupSaveButton();
        setupDeleteButton(btnDelete);
        setupKeyboardShortcuts();

        activeTextField = txtBarcode; // افتراضي
        SwingUtilities.invokeLater(() -> txtBarcode.requestFocus());
        setVisible(true);
    }

    // ====== الأزرار ======
    private JButton createNumberButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(225, 48, 108));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 24));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(200, 40, 100)); }
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(225, 48, 108)); }
        });
        btn.addActionListener(e -> {
            if (activeTextField == null) activeTextField = txtBarcode;
if (text.equals("←")) {
                String s = activeTextField.getText();
                if (s.length() > 0) activeTextField.setText(s.substring(0, s.length() - 1));
            } else if (text.equals(".")) {
                String currentText = activeTextField.getText();
                if (!currentText.contains(".")) activeTextField.setText(currentText + text);
            } else {
                activeTextField.setText(activeTextField.getText() + text);
            }
            activeTextField.requestFocus();
        });
        return btn;
    }

    private void setupBarcodeListener() {
        txtBarcode.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) processBarcodeWithQty();
            }
        });
    }

    private void setupQtyListener() {
        txtQty.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) processBarcodeWithQty();
            }
        });
    }

    private void processBarcodeWithQty() {
        String code = txtBarcode.getText().trim();
        if (code.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter barcode!"); return; }
        int quantity;
        try { quantity = Integer.parseInt(txtQty.getText().trim()); if (quantity <= 0) throw new NumberFormatException(); }
        catch(NumberFormatException e){ JOptionPane.showMessageDialog(this,"Invalid quantity!"); txtQty.setText("1"); return; }
        try {
            Product product = productDAO.searchProductForCashier(code);
            if(product==null){ JOptionPane.showMessageDialog(this,"Product not found!"); txtBarcode.setText(""); return; }
            if(product.getStockQuantity() < quantity){ JOptionPane.showMessageDialog(this,"Not enough stock!"); return; }

            boolean found = false;
            for(SaleItem item: currentItems){
                if(item.getProductId() == product.getProductId()){
                    if(item.getQuantity() + quantity > product.getStockQuantity()){ JOptionPane.showMessageDialog(this,"Cannot add more than stock!"); return; }
                    item.setQuantity(item.getQuantity() + quantity); found=true; break;
                }
            }
            if(!found){ SaleItem newItem = new SaleItem(product.getProductId(), product.getName(), quantity, product.getSalePrice()); newItem.setBarcode(product.getBarcode()); currentItems.add(newItem);}
            refreshInvoiceTable();
            txtBarcode.setText(""); txtQty.setText("1"); txtBarcode.requestFocus(); activeTextField = txtBarcode;
        } catch(Exception e){ JOptionPane.showMessageDialog(this,"Error: "+e.getMessage()); }
    }

    private void refreshInvoiceTable() {
        DefaultTableModel model = (DefaultTableModel) tblInvoice.getModel();
        model.setRowCount(0);
        double total=0;
        for(SaleItem item: currentItems){
            double subtotal = item.getQuantity()*item.getUnitPrice();
            total+=subtotal;
            model.addRow(new Object[]{ item.getProductId(), item.getProductName(), item.getBarcode()!=null?item.getBarcode():"N/A", item.getQuantity(), String.format("$%.2f",item.getUnitPrice()), String.format("$%.2f",subtotal)});
        }
        lblTotal.setText(String.format("Total: $%.2f",total));
    }

    private void setupSaveButton() {
        btnSave.addActionListener(e -> {
            if(currentItems.isEmpty()){ JOptionPane.showMessageDialog(this,"No items to save!"); return; }
            double totalAmount=0; for(SaleItem item: currentItems) totalAmount+=item.getQuantity()*item.getUnitPrice();
            Sale sale = new Sale(); sale.setUserId(userId); sale.setTotalAmount(totalAmount);
            try{ int saleId = saleDAO.saveSale(sale,currentItems); JOptionPane.showMessageDialog(this,"Invoice saved! ID: "+saleId);}
            catch(Exception ex){ JOptionPane.showMessageDialog(this,"Error saving: "+ex.getMessage()); }
        });
    }
private void setupDeleteButton(JButton btnDelete){
        btnDelete.addActionListener(e -> {
            int row = tblInvoice.getSelectedRow();
            if(row>=0 && row<currentItems.size()){ currentItems.remove(row); refreshInvoiceTable(); }
            else JOptionPane.showMessageDialog(this,"Select an item first!");
        });
    }

    private void setupKeyboardShortcuts(){
        InputMap im = txtBarcode.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap am = txtBarcode.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2,0),"saveInvoice");
        am.put("saveInvoice", new AbstractAction(){ public void actionPerformed(ActionEvent e){ btnSave.doClick(); } });
    }

    private void clearAllItems(){ if(currentItems.isEmpty()) return; currentItems.clear(); refreshInvoiceTable(); }
    private void logout(){ dispose(); SwingUtilities.invokeLater(() -> new LoginForm()); }
    private void openChangePassword(){ JFrame frame = new JFrame("Change Password"); frame.setSize(400,300); frame.setLocationRelativeTo(this); frame.add(new ChangePasswordPanel(username,userId)); frame.setVisible(true); }

    // ====== طباعة الفاتورة بالصورة واضحة ======
    private void saveReceiptInThread(){
        Thread t = new Thread(() -> {
            try{
                JPanel receiptPanel = buildReceiptPanel();
                receiptPanel.setSize(receiptPanel.getPreferredSize());
                BufferedImage image = new BufferedImage(receiptPanel.getWidth(), receiptPanel.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = image.createGraphics();
                g2d.setColor(Color.WHITE); g2d.fillRect(0,0,image.getWidth(),image.getHeight());
                receiptPanel.paint(g2d);
                g2d.dispose();

                JFileChooser chooser = new JFileChooser();
                int option = chooser.showSaveDialog(this);
                if(option == JFileChooser.APPROVE_OPTION){
                    File file = chooser.getSelectedFile();
                    if(!file.getName().toLowerCase().endsWith(".png")) file = new File(file.getAbsolutePath()+".png");
                    ImageIO.write(image,"png",file);
                    JOptionPane.showMessageDialog(this,"Receipt saved successfully:\n"+file.getAbsolutePath());
                }
            }catch(Exception e){ JOptionPane.showMessageDialog(this,"Error saving receipt: "+e.getMessage()); e.printStackTrace(); }
        });
        t.start();
    }

    private JPanel buildReceiptPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel,BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel lblHeader = new JLabel("INVOICE RECEIPT");
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblHeader);
        panel.add(Box.createRigidArea(new Dimension(0,15)));

        JLabel lblCashier = new JLabel("Cashier: "+username);
        lblCashier.setFont(new Font("Arial", Font.PLAIN, 18));
        lblCashier.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblCashier);

        JLabel lblDate = new JLabel("Date: "+java.time.LocalDateTime.now());
        lblDate.setFont(new Font("Arial", Font.PLAIN, 18));
        lblDate.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblDate);

        panel.add(Box.createRigidArea(new Dimension(0,10)));

        for(SaleItem item: currentItems){
            JLabel lblItem = new JLabel(item.getProductName()+" x"+item.getQuantity()+" - $"+String.format("%.2f",item.getQuantity()*item.getUnitPrice()));
            lblItem.setFont(new Font("Arial", Font.PLAIN, 18));
            lblItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(lblItem);
        }

        panel.add(Box.createRigidArea(new Dimension(0,10)));
double total = currentItems.stream().mapToDouble(i->i.getQuantity()*i.getUnitPrice()).sum();
        JLabel lblTotal = new JLabel("Total: $"+String.format("%.2f",total));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 20));
        lblTotal.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTotal);

        panel.setSize(panel.getPreferredSize());
        panel.doLayout();

        return panel;
    }

    public static void main(String[] args){
        try{ UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }catch(Exception e){}
        SwingUtilities.invokeLater(() -> new CashierForm("Test Cashier",1,2));
    }
}
