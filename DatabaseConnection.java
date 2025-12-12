
package cosmetics_sales_management_system;


import javax.swing.*;
import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/makeup?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            
            System.out.println("✅ تم الاتصال بنجاح بقاعدة البيانات 'makeup'!");
            
        } catch (ClassNotFoundException e) {
            showErrorDialog("لم يتم العثور على درايفر MySQL!\n\n" +
                          "يرجى التأكد من إضافة ملف mysql-connector-j-9.5.0.jar بشكل صحيح إلى مكتبات المشروع.");
            e.printStackTrace();
            
        } catch (SQLException e) {
            showErrorDialog("فشل الاتصال بقاعدة البيانات!\n\n" +
                          "الخطأ: " + e.getMessage() + 
                          "\n\nيرجى التحقق من:\n" +
                          "• أن خادم MySQL يعمل\n" +
                          "• أن قاعدة البيانات 'makeup' موجودة\n" +
                          "• أن اسم المستخدم وكلمة المرور صحيحة\n" +
                          "• أن البورت 3306 مفتوح");
            e.printStackTrace();
        }
        
        return con;
    }

    private static void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(
            null, 
            message, 
            "خطأ في قاعدة البيانات", 
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static boolean testConnection() {
        System.out.println("🔍 جاري اختبار الاتصال بقاعدة البيانات...");
        Connection conn = getConnection();
        
        if (conn != null) {
            try {
                
Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT 1");
                
                if (rs.next()) {
                    System.out.println("✅ اختبار الاتصال ناجح!");
                }
                
                rs.close();
                stmt.close();
                conn.close();
                
                return true;
                
            } catch (SQLException e) {
                System.err.println("❌ فشل اختبار الاستعلام: " + e.getMessage());
                e.printStackTrace();
                return false;
            }
        }
        
        return false;
    }
    
    // دالة مساعدة لإغلاق الاتصالات
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("✅ تم إغلاق الاتصال بقاعدة البيانات");
            } catch (SQLException e) {
                System.err.println("❌ خطأ في إغلاق الاتصال: " + e.getMessage());
            }
        }
    }
    
    // دالة مساعدة لإغلاق PreparedStatement
    public static void closeStatement(PreparedStatement ps) {
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                System.err.println("❌ خطأ في إغلاق PreparedStatement: " + e.getMessage());
            }
        }
    }
    
    // دالة مساعدة لإغلاق ResultSet
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("❌ خطأ في إغلاق ResultSet: " + e.getMessage());
            }
        }
    }
    
    
}