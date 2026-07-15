package com.supermarket.model;

/**
 * A single line item inside a Bill (Billing/POS "Current Bill" list and Receipt rows).
 */
public class BillItem {
    private String productId;
    private String itemName;
    private double price;
    private int qty;

    public BillItem(String productId, String itemName, double price, int qty) {
        this.productId = productId;
        this.itemName = itemName;
        this.price = price;
        this.qty = qty;
    }

    public String getProductId() { return productId; }
    public String getItemName() { return itemName; }
    public double getPrice() { return price; }
    public int getQty() { return qty; }

    public void setQty(int qty) { this.qty = qty; }
    public void incrementQty() { this.qty++; }

    public double getTotal() { return price * qty; }
}
