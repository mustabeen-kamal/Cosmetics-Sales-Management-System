/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

public class SalesStats {
    private double totalSales;
    private double netProfit;
    private double avgWeekly;
    private double avgMonthly;

    public SalesStats() {}
    
    public double getTotalSales() { return totalSales; }
    public void setTotalSales(double totalSales) { this.totalSales = totalSales; }
    
    public double getNetProfit() { return netProfit; }
    public void setNetProfit(double netProfit) { this.netProfit = netProfit; }
    
    public double getAvgWeekly() { return avgWeekly; }
    public void setAvgWeekly(double avgWeekly) { this.avgWeekly = avgWeekly; }
    
    public double getAvgMonthly() { return avgMonthly; }
    public void setAvgMonthly(double avgMonthly) { this.avgMonthly = avgMonthly; }
}