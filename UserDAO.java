/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.username, u.password_hash, u.role_id FROM users_table u";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) { 

            while (rs.next()) {
                int id = rs.getInt("user_id");
                String username = rs.getString("username");
                String password = rs.getString("password_hash");
                int roleId = rs.getInt("role_id");
                list.add(new User(id, username, password, roleId));
            }
        }
        return list;
    }

    // إدراج مستخدم جديد
    public void insertUser(User user) throws SQLException {
        String sql = "INSERT INTO users_table (username, password_hash, role_id) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, user.getUsername());
            pst.setString(2, user.getPassword());
            pst.setInt(3, user.getRoleld()); 
            pst.executeUpdate();

            try (ResultSet gk = pst.getGeneratedKeys()) {
                if (gk.next()) user.setId(gk.getInt(1));
            }
        }
    }

    public void updateUser(User user) throws SQLException {
        String sql = "UPDATE users_table SET username = ?, password_hash = ?, role_id = ? WHERE user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, user.getUsername());
            pst.setString(2, user.getPassword());
            pst.setInt(3, user.getRoleld()); 
            pst.setInt(4, user.getId());
            pst.executeUpdate();
        }
    }

    // حذف مستخدم
    public void deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users_table WHERE user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, userId);
            pst.executeUpdate();
        }
    }

    // البحث بواسطة الاسم 
    public List<User> searchByName(String name) throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, password_hash, role_id FROM users_table WHERE username LIKE ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + name + "%");
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    list.add(new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getInt("role_id")
                    ));
                }
            }
        }
        return list;
    }

    // البحث بواسطة المعرف
    public User searchById(int id) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, role_id FROM users_table WHERE user_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getInt("role_id"));
                }
            }
        }
        return null;
    }

    // جلب كل الأدوار من role_table (id واسم الدور)
    public List<UserPanel.RoleItem> getAllRoles() throws SQLException { 
        List<UserPanel.RoleItem> roles = new ArrayList<>();
        String sql = "SELECT role_id, role FROM role_table";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                roles.add(new UserPanel.RoleItem(rs.getInt("role_id"), rs.getString("role")));
            }
        }
        return roles;
    }

    // جلب اسم الدور من id
    public String getRoleNameById(int roleId) throws SQLException {
        String sql = "SELECT role FROM role_table WHERE role_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, roleId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) return rs.getString("role");
            }
        }
        return "";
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