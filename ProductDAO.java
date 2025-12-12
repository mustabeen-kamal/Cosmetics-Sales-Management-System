/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    //  جلب المنتج بواسطة الباركود
    public Product getProductByBarcode(String barcode) {
        String sql = "SELECT * FROM products_table WHERE barcode = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, barcode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setBarcode(rs.getString("barcode"));
                product.setPurchasePrice(rs.getDouble("purchase_price"));
                product.setSalePrice(rs.getDouble("sale_price"));
                product.setStockQuantity(rs.getInt("stock_quantity"));
                product.setBrandId(rs.getInt("brand_id"));
                
                // حساب نسبة الربح
                double purchasePrice = rs.getDouble("purchase_price");
                double salePrice = rs.getDouble("sale_price");
                double profitPercentage = 0;
                if (purchasePrice > 0) {
                    profitPercentage = ((salePrice - purchasePrice) / purchasePrice) * 100;
                }
                product.setProfitPercentage(profitPercentage);
                
                System.out.println("✅ DEBUG ProductDAO.getProductByBarcode:");
                System.out.println("   Found product - ID: " + product.getProductId());
                System.out.println("   Name: " + product.getName());
                System.out.println("   Barcode: " + product.getBarcode());
                System.out.println("   Sale Price: $" + product.getSalePrice());
                System.out.println("   Stock: " + product.getStockQuantity());
                return product;
            }
            
            System.out.println("❌ DEBUG: No product found with barcode: '" + barcode + "'");
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ ERROR in ProductDAO.getProductByBarcode: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // : جلب المنتج بواسطة ID
    public Product getProductById(int productId) {
        String sql = "SELECT * FROM products_table WHERE product_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, productId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setBarcode(rs.getString("barcode"));
                product.setPurchasePrice(rs.getDouble("purchase_price"));
                product.setSalePrice(rs.getDouble("sale_price"));
                product.setStockQuantity(rs.getInt("stock_quantity"));
                product.setBrandId(rs.getInt("brand_id"));
                
                System.out.println("✅ DEBUG ProductDAO.getProductById: Found product - " + product.getName());
                return product;
            }
            
            System.out.println("❌ DEBUG: No product found with ID: " + productId);
            return null;
            
        } catch (SQLException e) {
            System.err.println("❌ ERROR in ProductDAO.getProductById: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    // البحث المنتج بأي طريقة (باركود أو ID)
    public Product searchProductForCashier(String searchCode) {
        System.out.println("🔍 DEBUG ProductDAO.searchProductForCashier: Searching for: '" + searchCode + "'");
        
        // 1. حاول البحث بالباركود أولاً
        Product product = getProductByBarcode(searchCode);
        if (product != null) {
            System.out.println("✅ Found by barcode: " + product.getName());
            return product;
        }
        
        // 2. إذا لم يُعثر، جرب البحث برقم المنتج
        try {
            int productId = Integer.parseInt(searchCode);
            product = getProductById(productId);
            if (product != null) {
                System.out.println("✅ Found by product ID: " + product.getName());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Search code is not a valid number: " + searchCode);
        }
        
        if (product == null) {
            System.out.println("❌ Product not found with code: " + searchCode);
        }
        
        return product;
    }
    
    //  جلب كل المنتجات
    public List<Product> getAllProducts() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products_table ORDER BY name ASC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setBarcode(rs.getString("barcode"));
                product.setPurchasePrice(rs.getDouble("purchase_price"));
                product.setSalePrice(rs.getDouble("sale_price"));
                product.setStockQuantity(rs.getInt("stock_quantity"));
                product.setBrandId(rs.getInt("brand_id"));
                
                list.add(product);
            }
        }
        return list;
    }
    
    //: البحث بالاسم
    public List<Product> searchByProductName(String name) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products_table WHERE name LIKE ? ORDER BY name ASC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, "%" + name + "%");
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setName(rs.getString("name"));
                    product.setBarcode(rs.getString("barcode"));
                    product.setPurchasePrice(rs.getDouble("purchase_price"));
                    product.setSalePrice(rs.getDouble("sale_price"));
                    product.setStockQuantity(rs.getInt("stock_quantity"));
                    product.setBrandId(rs.getInt("brand_id"));
                    
                    list.add(product);
                }
            }
        }
        return list;
    }
    
    // البحث بالرقم (قائمة)
    public List<Product> searchByProductId(int productId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products_table WHERE product_id = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, productId);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setName(rs.getString("name"));
                    product.setBarcode(rs.getString("barcode"));
                    product.setPurchasePrice(rs.getDouble("purchase_price"));
                    product.setSalePrice(rs.getDouble("sale_price"));
                    product.setStockQuantity(rs.getInt("stock_quantity"));
                    product.setBrandId(rs.getInt("brand_id"));
                    
                    list.add(product);
                }
            }
        }
        return list;
    }
    
    //  البحث بالباركود (بحث جزئي)
    public List<Product> searchByBarcode(String barcode) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products_table WHERE barcode LIKE ? ORDER BY name ASC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, "%" + barcode + "%");
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setName(rs.getString("name"));
                    product.setBarcode(rs.getString("barcode"));
                    product.setPurchasePrice(rs.getDouble("purchase_price"));
                    product.setSalePrice(rs.getDouble("sale_price"));
                    product.setStockQuantity(rs.getInt("stock_quantity"));
                    product.setBrandId(rs.getInt("brand_id"));
                    
                    list.add(product);
                }
            }
        }
        return list;
    }
    
    //  تحديث المخزون بعد البيع
    public boolean updateStockAfterSale(int productId, int quantitySold) {
        String sql = "UPDATE products_table SET stock_quantity = stock_quantity - ? WHERE product_id = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, quantitySold);
            pst.setInt(2, productId);
            
            int rowsAffected = pst.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("✅ ProductDAO.updateStockAfterSale: Updated stock for product " + 
                                 productId + " (-" + quantitySold + ")");
                return true;
            } else {
                System.out.println("❌ ProductDAO.updateStockAfterSale: Failed to update stock for product " + productId);
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ ERROR in ProductDAO.updateStockAfterSale: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    //  التحقق من المخزون المتاح
    public boolean checkStockAvailability(int productId, int requestedQuantity) throws SQLException {
        String sql = "SELECT stock_quantity FROM products_table WHERE product_id = ?";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setInt(1, productId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                int currentStock = rs.getInt("stock_quantity");
                boolean available = currentStock >= requestedQuantity;
                
                System.out.println("📊 Stock check - Product ID: " + productId + 
                                 ", Current stock: " + currentStock + 
                                 ", Requested: " + requestedQuantity + 
                                 ", Available: " + available);
                
                return available;
            }
            return false;
        }
    }
    
    //  جلب إحصائيات المخزون
    public InventoryStats getInventoryStats() throws SQLException {
        InventoryStats stats = new InventoryStats();
        
        String sql = "SELECT COUNT(*) as total_products, " +
                     "SUM(stock_quantity) as total_stock, " +
                     "AVG(CASE WHEN purchase_price > 0 THEN ((sale_price - purchase_price) / purchase_price * 100) ELSE 0 END) as avg_profit " +
                     "FROM products_table";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            if (rs.next()) {
                stats.setTotalProducts(rs.getInt("total_products"));
                stats.setTotalStock(rs.getInt("total_stock"));
                stats.setAverageProfit(rs.getDouble("avg_profit"));
            }
        }
        return stats;
    }
    
    //  جلب المنتجات قليلة المخزون
    public List<Product> getLowStockProducts() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products_table WHERE stock_quantity <= 5 ORDER BY stock_quantity ASC";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            
            while (rs.next()) {
                Product product = new Product();
                product.setProductId(rs.getInt("product_id"));
                product.setName(rs.getString("name"));
                product.setBarcode(rs.getString("barcode"));
                product.setPurchasePrice(rs.getDouble("purchase_price"));
                product.setSalePrice(rs.getDouble("sale_price"));
                product.setStockQuantity(rs.getInt("stock_quantity"));
                product.setBrandId(rs.getInt("brand_id"));
                
                list.add(product);
            }
        }
        return list;
    }
    
    //  تحميل المنتجات إلى جدول JTable
    public void loadProductsToTable(String searchTerm, javax.swing.JTable table) throws SQLException {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) table.getModel();
        model.setRowCount(0);
        
        String sql = "SELECT product_id, name, barcode, purchase_price, sale_price, stock_quantity, " +
                     "CASE WHEN purchase_price = 0 THEN 0 " +
                     "ELSE ((sale_price - purchase_price) / purchase_price * 100) END AS profit_percentage " +
                     "FROM products_table " +
                     "WHERE name LIKE ? OR barcode LIKE ? OR CAST(product_id AS CHAR) LIKE ? " +
                     "ORDER BY product_id";
        
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            
            pst.setString(1, "%" + searchTerm + "%");
            pst.setString(2, "%" + searchTerm + "%");
            pst.setString(3, "%" + searchTerm + "%");
            
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("barcode"),
                    String.format("%.2f", rs.getDouble("purchase_price")),
                    String.format("%.2f", rs.getDouble("sale_price")),
                    rs.getInt("stock_quantity"),
                    String.format("%.1f%%", rs.getDouble("profit_percentage"))
                });
            }
        }
    }
    
    // : اختبار الاتصال بقاعدة البيانات
    public void testConnection() {
        System.out.println("\n TESTING DATABASE CONNECTION - ProductDAO");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database connection: SUCCESS");
                
                // اختبار جلب عدد المنتجات
                String sql = "SELECT COUNT(*) as count FROM products_table";
                try (PreparedStatement stmt = conn.prepareStatement(sql);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("✅ Total products in database: " + rs.getInt("count"));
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
}