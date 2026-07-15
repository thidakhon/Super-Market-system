package com.supermarket.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents one completed transaction (the Receipt screen is a rendering of this).
 */
public class Bill {
    private String billNo;
    private LocalDate billDate;
    private LocalTime billTime;
    private String cashierName;
    private List<BillItem> items = new ArrayList<>();
    private double discount;

    public Bill(String billNo, LocalDate billDate, LocalTime billTime, String cashierName) {
        this.billNo = billNo;
        this.billDate = billDate;
        this.billTime = billTime;
        this.cashierName = cashierName;
    }

    public String getBillNo() { return billNo; }
    public LocalDate getBillDate() { return billDate; }
    public LocalTime getBillTime() { return billTime; }
    public String getCashierName() { return cashierName; }
    public List<BillItem> getItems() { return items; }
    public void setItems(List<BillItem> items) { this.items = items; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getSubtotal() {
        return items.stream().mapToDouble(BillItem::getTotal).sum();
    }

    public double getGrandTotal() {
        return getSubtotal() - discount;
    }
}
