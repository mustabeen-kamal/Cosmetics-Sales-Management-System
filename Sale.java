/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cosmetics_sales_management_system;

import java.util.List;

public class Sale {
    private int saleId;
    private String saleDate;
    private int userId;
    private double totalAmount;
    private List<SaleItem> items; 

    public Sale(int saleId, String saleDate, int userId, double totalAmount) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.userId = userId;
        this.totalAmount = totalAmount;
    }
    
    public Sale() {}


    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public String getSaleDate() { return saleDate; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public List<SaleItem> getItems() { return items; }
    public void setItems(List<SaleItem> items) { this.items = items; }
}