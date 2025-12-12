/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {
    
    public int saveSale(Sale sale, List<SaleItem> items) throws SQLException {
        Connection conn = null;
        PreparedStatement pstSale = null;
        PreparedStatement pstItem = null;
        ResultSet rs = null;
        
        System.out.println("\n SaleDAO.saveSale: Starting transaction...");
        System.out.println("   Items to save: " + items.size());
        System.out.println("   Total amount: $" + sale.getTotalAmount());
        System.out.println("   User ID: " + sale.getUserId());
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); 
            
            String sqlSale = "INSERT INTO sales_table (sale_date, user_id, total_amount) VALUES (?, ?, ?)";
            pstSale = conn.prepareStatement(sqlSale, Statement.RETURN_GENERATED_KEYS);
            pstSale.setString(1, sale.getSaleDate());
            pstSale.setInt(2, sale.getUserId());
            pstSale.setDouble(3, sale.getTotalAmount());
            
            int affectedRows = pstSale.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating sale failed, no rows affected.");
            }
            
            rs = pstSale.getGeneratedKeys();
            int saleId;
            if (rs.next()) {
                saleId = rs.getInt(1);
                System.out.println("✅ SaleDAO: Sale created with ID: " + saleId);
            } else {
                throw new SQLException("Creating sale failed, no ID obtained.");
            }
            
            String sqlItem = "INSERT INTO sale_items_table (sale_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
            pstItem = conn.prepareStatement(sqlItem);
            
            double calculatedTotal = 0;
            for (SaleItem item : items) {
                double subtotal = item.getQuantity() * item.getUnitPrice();
                calculatedTotal += subtotal;
                
                pstItem.setInt(1, saleId);
                pstItem.setInt(2, item.getProductId());
                pstItem.setInt(3, item.getQuantity());
                pstItem.setDouble(4, item.getUnitPrice());
                pstItem.setDouble(5, subtotal);
                pstItem.addBatch();
                
                System.out.println("   Adding item: " + item.getProductName() + 
                                 " (ID: " + item.getProductId() + 
                                 ") x" + item.getQuantity() + 
                                 " @ $" + item.getUnitPrice());
            }
            
            int[] itemResults = pstItem.executeBatch();
            System.out.println("✅ SaleDAO: Items inserted: " + itemResults.length);
            
            //  تحديث المخزون لكل منتج
            ProductDAO productDAO = new ProductDAO();
            for (SaleItem item : items) {
                boolean stockUpdated = productDAO.updateStockAfterSale(item.getProductId(), item.getQuantity());
                if (!stockUpdated) {
                    System.err.println("⚠️ Warning: Could not update stock for product ID: " + item.getProductId());
                }
            }
            
            conn.commit();
            System.out.println("✅ SaleDAO: Transaction COMMITTED successfully!");
            System.out.println("✅ SaleDAO: Sale ID " + saleId + " saved with " + items.size() + " items");
            
            return saleId;
            
        } catch (SQLException e) {
            System.err.println("❌ SaleDAO ERROR: " + e.getMessage());
            
            // التراجع عن التغييرات في حالة الخطأ
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("❌ SaleDAO: Transaction ROLLED BACK due to error");
                } catch (SQLException ex) {
                    System.err.println("❌ SaleDAO: Error during rollback: " + ex.getMessage());
                }
            }
            throw e; 
            
        } finally {
            // تنظيف الموارد
            if (rs != null) {
                try { rs.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
            if (pstItem != null) {
                try { pstItem.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
            if (pstSale != null) {
                try { pstSale.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
            if (conn != null) {
                try { 
                    conn.setAutoCommit(true);
                    conn.close(); 
                } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }
    
    //  جلب كل المبيعات
    public List<Sale> getAllSales() throws SQLException {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT sale_id, sale_date, user_id, total_amount FROM sales_table ORDER BY sale_date DESC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = new Sale(
                    rs.getInt("sale_id"),
                    rs.getString("sale_date"),
                    rs.getInt("user_id"),
                    rs.getDouble("total_amount")
                );
                list.add(sale);
            }
        }
        return list;
    }

    //  البحث بالتاريخ
    public List<Sale> searchByDate(String date) throws SQLException {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT sale_id, sale_date, user_id, total_amount FROM sales_table WHERE DATE(sale_date) = ? ORDER BY sale_date DESC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, date);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Sale sale = new Sale(
                        rs.getInt("sale_id"),
                        rs.getString("sale_date"),
                        rs.getInt("user_id"),
                        rs.getDouble("total_amount")
                    );
                    list.add(sale);
                }
            }
        }
        return list;
    }

    //  البحث بـ User ID
    public List<Sale> searchByUserId(int userId) throws SQLException {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT sale_id, sale_date, user_id, total_amount FROM sales_table WHERE user_id = ? ORDER BY sale_date DESC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, userId);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Sale sale = new Sale(
                        rs.getInt("sale_id"),
                        rs.getString("sale_date"),
                        rs.getInt("user_id"),
                        rs.getDouble("total_amount")
                    );
                    list.add(sale);
                }
            }
        }
        return list;
    }

    //  البحث بـ Sale ID
    public List<Sale> searchBySaleId(int saleId) throws SQLException {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT sale_id, sale_date, user_id, total_amount FROM sales_table WHERE sale_id = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, saleId);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Sale sale = new Sale(
                        rs.getInt("sale_id"),
                        rs.getString("sale_date"),
                        rs.getInt("user_id"),
                        rs.getDouble("total_amount")
                    );
                    list.add(sale);
                }
            }
        }
        return list;
    }

    //  حساب الإحصائيات
    public SalesStats getSalesStats() throws SQLException {
        SalesStats stats = new SalesStats();
        
        // إجمالي المبيعات
        String sql = "SELECT SUM(total_amount) AS total_sales FROM sales_table";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                stats.setTotalSales(rs.getDouble("total_sales"));
            }
        }

        // صافي الربح
        sql = "SELECT SUM((si.unit_price - p.purchase_price) * si.quantity) AS net_profit " +
              "FROM sale_items_table si " +
              "INNER JOIN products_table p ON si.product_id = p.product_id";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                stats.setNetProfit(rs.getDouble("net_profit"));
            }
        }

        // متوسط الأرباح الأسبوعية
        sql = "SELECT AVG(week_profit) AS avg_weekly FROM " +
              "(SELECT WEEK(s.sale_date) AS week_no, SUM((si.unit_price - p.purchase_price) * si.quantity) AS week_profit " +
              "FROM sale_items_table si " +
              "INNER JOIN sales_table s ON si.sale_id = s.sale_id " +
              "INNER JOIN products_table p ON si.product_id = p.product_id " +
              "GROUP BY WEEK(s.sale_date)) AS weekly_profits";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                stats.setAvgWeekly(rs.getDouble("avg_weekly"));
            }
        }

        // متوسط الأرباح الشهرية
        sql = "SELECT AVG(month_profit) AS avg_monthly FROM " +
              "(SELECT MONTH(s.sale_date) AS month_no, SUM((si.unit_price - p.purchase_price) * si.quantity) AS month_profit " +
              "FROM sale_items_table si " +
              "INNER JOIN sales_table s ON si.sale_id = s.sale_id " +
              "INNER JOIN products_table p ON si.product_id = p.product_id " +
              "GROUP BY MONTH(s.sale_date)) AS monthly_profits";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                stats.setAvgMonthly(rs.getDouble("avg_monthly"));
            }
        }

        return stats;
    }
    
    //   جلب تفاصيل الفاتورة
    public List<SaleItem> getSaleDetails(int saleId) throws SQLException {
        List<SaleItem> items = new ArrayList<>();
        
        String sql = "SELECT si.*, p.name as product_name, p.barcode " +
                     "FROM sale_items_table si " +
                     "INNER JOIN products_table p ON si.product_id = p.product_id " +
                     "WHERE si.sale_id = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, saleId);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    SaleItem item = new SaleItem(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getString("barcode"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price")
                    );
                    items.add(item);
                }
            }
        }
        return items;
    }
    
    //    جلب المبيعات اليومية
    public List<Sale> getTodaySales() throws SQLException {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT sale_id, sale_date, user_id, total_amount " +
                     "FROM sales_table " +
                     "WHERE DATE(sale_date) = CURDATE() " +
                     "ORDER BY sale_date DESC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = new Sale(
                    rs.getInt("sale_id"),
                    rs.getString("sale_date"),
                    rs.getInt("user_id"),
                    rs.getDouble("total_amount")
                );
                list.add(sale);
            }
        }
        return list;
    }
    
    //  جلب إجمالي المبيعات اليومية
    public double getTodayTotal() throws SQLException {
        String sql = "SELECT SUM(total_amount) as today_total FROM sales_table WHERE DATE(sale_date) = CURDATE()";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble("today_total");
            }
        }
        return 0.0;
    }
    
    //  : اختبار الاتصال
    public void testConnection() {
        System.out.println("\n TESTING DATABASE CONNECTION - SaleDAO");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println(" Database connection: SUCCESS");
                
                // اختبار جلب عدد المبيعات
                String sql = "SELECT COUNT(*) as count FROM sales_table";
                try (PreparedStatement stmt = conn.prepareStatement(sql);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println(" Total sales in database: " + rs.getInt("count"));
                    }
                }
                
            } else {
                System.out.println("❌ Database connection: FAILED");
            }
        } catch (SQLException e) {
            System.err.println("❌ Database test error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public List<SaleItem> getAllSoldItems() throws SQLException {
    List<SaleItem> saleItems = new ArrayList<>();
    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        String sql = "SELECT sale_item_id, sale_id, product_id, quantity, unit_price, subtotal " +
                    "FROM sale_items ORDER BY sale_item_id";
        stmt = conn.prepareStatement(sql);
        rs = stmt.executeQuery();
        
        while (rs.next()) {
            SaleItem item = new SaleItem();
            item.setSaleItemId(rs.getInt("sale_item_id"));
            item.setSaleId(rs.getInt("sale_id"));
            item.setProductId(rs.getInt("product_id"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getDouble("unit_price"));
            item.setSubtotal(rs.getDouble("subtotal"));
            saleItems.add(item);
        }
        
    } finally {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
    
    return saleItems;
}
}