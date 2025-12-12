/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;


public class Product {
    
    private int productId;
    private String name;
    private String barcode;
    private int stockQuantity;
    private double profitPercentage;
    private int totalSold;
    private double purchasePrice;
    private double salePrice;
    private int brandId;
    private int categoryId;
    private int supplierId;

    
    public Product() {
    }
    
    // Constructor للمشرف (Administrator)
    public Product(int productId, String name, int stockQuantity, double profitPercentage, int totalSold) {
        this.productId = productId;
        this.name = name;
        this.stockQuantity = stockQuantity;
        this.profitPercentage = profitPercentage;
        this.totalSold = totalSold;
    }

    // Constructor للكاشير
    public Product(int productId, String name, String barcode, double salePrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.barcode = barcode;
        this.salePrice = salePrice;
        this.stockQuantity = stockQuantity;
    }

    
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    
    public double getProfitPercentage() { return profitPercentage; }
    public void setProfitPercentage(double profitPercentage) { this.profitPercentage = profitPercentage; }
    
    public int getTotalSold() { return totalSold; }
    public void setTotalSold(int totalSold) { this.totalSold = totalSold; }
    
    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    
    public double getSalePrice() { return salePrice; }
    public void setSalePrice(double salePrice) { this.salePrice = salePrice; }
    
    public int getBrandId() { return brandId; }
    public void setBrandId(int brandId) { this.brandId = brandId; }
    
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + productId +
                ", name='" + name + '\'' +
                ", barcode='" + barcode + '\'' +
                ", stock=" + stockQuantity +
                ", salePrice=" + salePrice +
                '}';
    }
}