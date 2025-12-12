/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

public class SaleItem {
    private int saleItemId;    // للربط مع جدول sale_items في قاعدة البيانات
    private int saleId;        // رقم الفاتورة
    private int productId;
    private String productName;
    private String barcode;
    private int quantity;
    private double unitPrice;
    private double subtotal;
    
    // المُنشئ الأساسي (للكاشير)
    public SaleItem(int productId, String productName, int quantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
        this.barcode = "";
        this.saleItemId = 0;
        this.saleId = 0;
    }
    
    // مُنشئ مع باركود (للكاشير)
    public SaleItem(int productId, String productName, String barcode, int quantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.barcode = barcode;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = quantity * unitPrice;
        this.saleItemId = 0;
        this.saleId = 0;
    }
    
    // مُنشئ كامل (للتقارير وقراءة البيانات من قاعدة البيانات)
    public SaleItem(int saleItemId, int saleId, int productId, String productName, String barcode, 
                    int quantity, double unitPrice, double subtotal) {
        this.saleItemId = saleItemId;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        this.barcode = barcode;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }
    
    // مُنشئ فارغ (لقراءة البيانات من قاعدة البيانات)
    public SaleItem() {
        // مُنشئ فارغ لاستخدامه مع setters
    }
    
    // Getters and Setters
    public int getSaleItemId() { return saleItemId; }
    public void setSaleItemId(int saleItemId) { this.saleItemId = saleItemId; }
    
    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }
    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
        this.subtotal = quantity * unitPrice;
    }
    
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { 
        this.unitPrice = unitPrice; 
        this.subtotal = quantity * unitPrice;
    }
    
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    
    // طريقة مساعدة لحساب الإجمالي تلقائياً
    public void calculateSubtotal() {
        this.subtotal = this.quantity * this.unitPrice;
    }
    
    // طريقة للحصول على صف بيانات للتقرير
    public Object[] toReportRow() {
        return new Object[]{
            saleItemId,
            saleId,
            productId,
            quantity,
            String.format("%.2f", unitPrice),
            String.format("%.2f", subtotal)
        };
    }
    
    // طريقة للحصول على صف بيانات لعرضه في الكاشير
    public Object[] toCashierRow() {
        return new Object[]{
            productId,
            productName,
            barcode,
            quantity,
            String.format("$%.2f", unitPrice),
            String.format("$%.2f", subtotal)
        };
    }
    
    @Override
    public String toString() {
        return "SaleItem{" +
                "saleItemId=" + saleItemId +
                ", saleId=" + saleId +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", barcode='" + barcode + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
    
    // طريقة مساعدة للتحقق إذا كان المنتج نفسه
    public boolean isSameProduct(SaleItem other) {
        return this.productId == other.productId;
    }
    
    // طريقة مساعدة للدمج مع عنصر آخر (نفس المنتج)
    public void mergeWith(SaleItem other) {
        if (this.productId == other.productId) {
            this.quantity += other.quantity;
            calculateSubtotal();
        }
    }
    
    // طريقة لإنشاء نسخة من الكائن
    public SaleItem copy() {
        return new SaleItem(
            saleItemId,
            saleId,
            productId,
            productName,
            barcode,
            quantity,
            unitPrice,
            subtotal
        );
    }
}