package com.supermarket.model;

/**
 * Represents a single product row (Products screen / Dashboard table).
 */
public class Product {
    private String productId;
    private String name;
    private double price;
    private int qty;
    private String imagePath;
    private int lowStockLimit;

    public Product() {}

    public Product(String productId, String name, double price, int qty, String imagePath, int lowStockLimit) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.imagePath = imagePath;
        this.lowStockLimit = lowStockLimit;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getLowStockLimit() { return lowStockLimit; }
    public void setLowStockLimit(int lowStockLimit) { this.lowStockLimit = lowStockLimit; }

    public boolean isLowStock() { return qty <= lowStockLimit; }

    @Override
    public String toString() { return name; }
}
