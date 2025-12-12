/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;

public class UserPanel extends JPanel {

    private static final Color PRIMARY_COLOR = new Color(194, 24, 91);
    private static final Color DARK_COLOR = new Color(51, 51, 51);
    private static final Color LIGHT_COLOR = new Color(245, 245, 245);
    private static final Color WHITE_COLOR = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(224, 224, 224);
    
    private JTextField txtName, txtPassword, txtSearchName, txtSearchId;
    private JComboBox<RoleItem> cmbRole;
    private JButton btnAdd, btnEdit, btnDelete, btnRefresh, btnSearchName, btnSearchId;
    private JTable table;
    private DefaultTableModel tableModel;

    private final UserDAO userDAO = new UserDAO();

    public UserPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        
        add(createHeader(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        
        loadRoles();
        loadUsers();
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(DARK_COLOR);
        header.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel title = new JLabel("User Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Complete user and role management solution");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        
        return header;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(WHITE_COLOR);
        
        // شريط الإحصائيات
        contentPanel.add(createStatsBar());
        
        // قسم البحث
        contentPanel.add(createSearchSection());
        
        // قائمة المستخدمين
        contentPanel.add(createUsersSection());
        
        // إدارة المستخدمين
        contentPanel.add(createManagementSection());
        
        return contentPanel;
    }
    
    private JPanel createStatsBar() {
        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 10));
        statsBar.setBackground(LIGHT_COLOR);
        statsBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        
        try {
            int totalUsers = userDAO.getAllUsers().size();
            int adminUsers = 0;
            int cashierUsers = 0;
            
            // عد المستخدمين حسب الدور
            List<User> users = userDAO.getAllUsers();
            for (User user : users) {
                if (user.getRoleld() == 1) {
                    adminUsers++;
                } else if (user.getRoleld() == 2) {
                    cashierUsers++;
                }
            }
            
            statsBar.add(createStatItem("Total Users:", String.valueOf(totalUsers)));
            statsBar.add(createStatItem("Admins:", String.valueOf(adminUsers)));
            statsBar.add(createStatItem("Cashiers:", String.valueOf(cashierUsers)));
            statsBar.add(createStatItem("Last Updated:", "Now"));
        } catch (SQLException e) {
            statsBar.add(createStatItem("Error:", "DB Connection"));
        }
        
        return statsBar;
    }
    
    private JPanel createStatItem(String label, String value) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        item.setBackground(LIGHT_COLOR);
        
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelLbl.setForeground(new Color(119, 119, 119));
        
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valueLbl.setForeground(DARK_COLOR);
        
        item.add(labelLbl);
        item.add(valueLbl);
        
        return item;
    }
    
    private JPanel createSearchSection() {
        JPanel searchSection = new JPanel();
        searchSection.setLayout(new BoxLayout(searchSection, BoxLayout.Y_AXIS));
        searchSection.setBackground(WHITE_COLOR);
        searchSection.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(WHITE_COLOR);
        
        JLabel sectionTitle = new JLabel("Search Users");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        searchSection.add(sectionHeader);
        searchSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel searchGrid = new JPanel(new GridLayout(1, 2, 20, 0));
        searchGrid.setBackground(WHITE_COLOR);
        
        searchGrid.add(createSearchBox("User Name", "Enter user name...", true));
        searchGrid.add(createSearchBox("User ID", "Enter user ID...", false));
        
        searchSection.add(searchGrid);
        
        return searchSection;
    }
    
    private JPanel createSearchBox(String label, String placeholder, boolean isNameSearch) {
        JPanel searchBox = new JPanel();
        searchBox.setLayout(new BoxLayout(searchBox, BoxLayout.Y_AXIS));
        searchBox.setBackground(WHITE_COLOR);
        
        JLabel searchLabel = new JLabel(label);
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(DARK_COLOR);
        searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setBackground(WHITE_COLOR);
        inputContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 2));
        inputContainer.setMaximumSize(new Dimension(400, 40));
        
        JTextField searchField = new JTextField(placeholder);
        searchField.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JButton searchBtn = createButton("Search", PRIMARY_COLOR);
        searchBtn.setPreferredSize(new Dimension(100, 40));
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        inputContainer.add(searchField, BorderLayout.CENTER);
        inputContainer.add(searchBtn, BorderLayout.EAST);
        
        if (isNameSearch) {
            txtSearchName = searchField;
            searchBtn.addActionListener(e -> searchByName());
        } else {
            txtSearchId = searchField;
            searchBtn.addActionListener(e -> searchById());
        }
        
        searchBox.add(searchLabel);
        searchBox.add(Box.createRigidArea(new Dimension(0, 8)));
        searchBox.add(inputContainer);
        
        return searchBox;
    }
    
    private JPanel createUsersSection() {
        JPanel usersSection = new JPanel();
        usersSection.setLayout(new BoxLayout(usersSection, BoxLayout.Y_AXIS));
        usersSection.setBackground(WHITE_COLOR);
        usersSection.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(WHITE_COLOR);
        
        JLabel sectionTitle = new JLabel("Users List");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        usersSection.add(sectionHeader);
        usersSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // الجدول
        String[] columns = {"ID", "Name", "Password", "Role"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        styleTable(table);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.setPreferredSize(new Dimension(900, 300));
        
        usersSection.add(scrollPane);
        
        return usersSection;
    }
    
    private JPanel createManagementSection() {
        JPanel managementSection = new JPanel();
        managementSection.setLayout(new BoxLayout(managementSection, BoxLayout.Y_AXIS));
        managementSection.setBackground(new Color(248, 249, 250));
        managementSection.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel sectionHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sectionHeader.setBackground(new Color(248, 249, 250));
        
        JLabel sectionTitle = new JLabel("User Management");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setForeground(DARK_COLOR);
        
        sectionHeader.add(sectionTitle);
        managementSection.add(sectionHeader);
        managementSection.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JPanel formGrid = new JPanel(new GridLayout(1, 4, 15, 0));
        formGrid.setBackground(new Color(248, 249, 250));
        
        formGrid.add(createFormField("User Name", "Enter username"));
        formGrid.add(createFormField("Password", "Enter password"));
        formGrid.add(createRoleComboBox());
        formGrid.add(createButtonPanel());
        
        managementSection.add(formGrid);
        
        return managementSection;
    }
    
    private JPanel createFormField(String label, String placeholder) {
        JPanel formGroup = new JPanel();
        formGroup.setLayout(new BoxLayout(formGroup, BoxLayout.Y_AXIS));
        formGroup.setBackground(new Color(248, 249, 250));
        
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fieldLabel.setForeground(DARK_COLOR);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField textField = new JTextField(placeholder);
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        textField.setMaximumSize(new Dimension(300, 45));
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        if (label.equals("User Name")) {
            txtName = textField;
        } else if (label.equals("Password")) {
            txtPassword = textField;
        }
        
        formGroup.add(fieldLabel);
        formGroup.add(Box.createRigidArea(new Dimension(0, 8)));
        formGroup.add(textField);
        
        return formGroup;
    }
    
    private JPanel createRoleComboBox() {
        JPanel formGroup = new JPanel();
        formGroup.setLayout(new BoxLayout(formGroup, BoxLayout.Y_AXIS));
        formGroup.setBackground(new Color(248, 249, 250));
        
        JLabel fieldLabel = new JLabel("Role");
        fieldLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        fieldLabel.setForeground(DARK_COLOR);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        cmbRole = new JComboBox<>();
        cmbRole.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        cmbRole.setMaximumSize(new Dimension(300, 45));
        cmbRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbRole.setBackground(WHITE_COLOR);
        
        formGroup.add(fieldLabel);
        formGroup.add(Box.createRigidArea(new Dimension(0, 8)));
        formGroup.add(cmbRole);
        
        return formGroup;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setBackground(new Color(248, 249, 250));
        
        btnAdd = createButton("Add User", PRIMARY_COLOR);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnEdit = createButton("Edit User", new Color(255, 152, 0));
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnDelete = createButton("Delete User", new Color(198, 40, 40));
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnRefresh = createButton("Refresh", new Color(46, 125, 50));
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnAdd.addActionListener(e -> addUser());
        btnEdit.addActionListener(e -> editUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnRefresh.addActionListener(e -> refreshData());
        
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        
        return buttonPanel;
    }
    
    private JButton createButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(backgroundColor);
        button.setForeground(WHITE_COLOR);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });
        
        return button;
    }
    
    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(35);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setForeground(DARK_COLOR);
        
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 3 && value != null) {
                    String role = value.toString();
                    if (role.equals("Administrator")) {
                        c.setBackground(new Color(220, 240, 255));
                        c.setForeground(new Color(0, 86, 179));
                        ((JLabel) c).setFont(new Font("Segoe UI", Font.BOLD, 13));
                    } else if (role.equals("Cashier")) {
                        c.setBackground(new Color(230, 255, 230));
                        c.setForeground(new Color(0, 128, 0));
                    }
                }
                
                if (isSelected) {
                    c.setBackground(new Color(225, 48, 108, 50));
                } else if (row % 2 == 0) {
                    c.setBackground(new Color(250, 250, 250));
                } else {
                    c.setBackground(WHITE_COLOR);
                }
                
                return c;
            }
        });
        
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
    }
    
    private void fillFormFromSelectedRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPassword.setText(tableModel.getValueAt(selectedRow, 2).toString());
            
            String roleName = tableModel.getValueAt(selectedRow, 3).toString();
            for (int i = 0; i < cmbRole.getItemCount(); i++) {
                RoleItem item = (RoleItem) cmbRole.getItemAt(i);
                if (item.name.equals(roleName)) {
                    cmbRole.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    private void loadRoles() {
        try {
            cmbRole.removeAllItems();
            List<RoleItem> roles = userDAO.getAllRoles();
            for (RoleItem role : roles) {
                cmbRole.addItem(role);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading roles: " + ex.getMessage());
        }
    }
    
    private void loadUsers() {
        try {
            List<User> list = userDAO.getAllUsers();
            populateTable(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading users: " + ex.getMessage());
        }
    }
    
    private void populateTable(List<User> list) {
        tableModel.setRowCount(0);
        try {
            for (User u : list) {
                String roleName = userDAO.getRoleNameById(u.getRoleld());
                tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getPassword(), roleName});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error populating table: " + ex.getMessage());
        }
    }
    
    private void searchByName() {
        try {
            String query = txtSearchName.getText().trim();
            if (query.isEmpty()) {
                loadUsers();
                return;
            }
            List<User> list = userDAO.searchByName(query);
            populateTable(list);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }
    
    private void searchById() {
        try {
            String idText = txtSearchId.getText().trim();
            if (idText.isEmpty()) {
                loadUsers();
                return;
            }
            int id = Integer.parseInt(idText);
            User user = userDAO.searchById(id);
            tableModel.setRowCount(0);
            if (user != null) {
                String roleName = userDAO.getRoleNameById(user.getRoleld());
                tableModel.addRow(new Object[]{user.getId(), user.getUsername(), user.getPassword(), roleName});
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid user ID");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage());
        }
    }
    
    private void addUser() {
        try {
            String username = txtName.getText().trim();
            String password = txtPassword.getText().trim();
            RoleItem selectedRole = (RoleItem) cmbRole.getSelectedItem();
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password");
                return;
            }
            
            if (selectedRole == null) {
                JOptionPane.showMessageDialog(this, "Please select a role");
                return;
            }
            
            User user = new User(0, username, password, selectedRole.id);
            userDAO.insertUser(user);
            loadUsers();
            clearForm();
            JOptionPane.showMessageDialog(this, "User added successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding user: " + ex.getMessage());
        }
    }
    
    private void editUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to edit");
            return;
        }
        
        try {
            int userId = (int) tableModel.getValueAt(selectedRow, 0);
            String username = txtName.getText().trim();
            String password = txtPassword.getText().trim();
            RoleItem selectedRole = (RoleItem) cmbRole.getSelectedItem();
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password");
                return;
            }
            
            if (selectedRole == null) {
                JOptionPane.showMessageDialog(this, "Please select a role");
                return;
            }
            
            User user = new User(userId, username, password, selectedRole.id);
            userDAO.updateUser(user);
            loadUsers();
            clearForm();
            JOptionPane.showMessageDialog(this, "User updated successfully!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating user: " + ex.getMessage());
        }
    }
    
    private void deleteUser() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user: " + username + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(userId);
                loadUsers();
                clearForm();
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting user: " + ex.getMessage());
            }
        }
    }
    
    private void refreshData() {
        loadRoles();
        loadUsers();
        clearForm();
        JOptionPane.showMessageDialog(this, "Data refreshed!");
    }
    
    private void clearForm() {
        txtName.setText("");
        txtPassword.setText("");
        txtSearchName.setText("");
        txtSearchId.setText("");
        cmbRole.setSelectedIndex(-1);
    }
    
    void addWindowListener(WindowAdapter windowAdapter) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    public static class RoleItem {
        public final int id;
        public final String name;
        public RoleItem(int id, String name) { 
            this.id = id; 
            this.name = name; 
        }
        @Override 
        public String toString() { 
            return name; 
        }
    }
}