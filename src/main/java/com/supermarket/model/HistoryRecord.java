package com.supermarket.model;

import java.time.LocalTime;

/**
 * One row of the History screen: a product sold, its price, quantity, and the time it was sold.
 */
public class HistoryRecord {
    private String productId;
    private String productName;
    private double price;
    private int qty;
    private LocalTime time;

    public HistoryRecord(String productId, String productName, double price, int qty, LocalTime time) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.qty = qty;
        this.time = time;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getPrice() { return price; }
    public int getQty() { return qty; }
    public LocalTime getTime() { return time; }
}
