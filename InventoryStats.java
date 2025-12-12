
package cosmetics_sales_management_system;

public class InventoryStats {
    private int totalProducts;
    private int totalStock;
    private double averageProfit;

    public InventoryStats() {}
    
    public int getTotalProducts() { return totalProducts; }
    public void setTotalProducts(int totalProducts) { this.totalProducts = totalProducts; }
    
    public int getTotalStock() { return totalStock; }
    public void setTotalStock(int totalStock) { this.totalStock = totalStock; }
    
    public double getAverageProfit() { return averageProfit; }
    public void setAverageProfit(double averageProfit) { this.averageProfit = averageProfit; }
}