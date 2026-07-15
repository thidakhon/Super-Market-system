package com.supermarket.dao;

import com.supermarket.db.DatabaseConnection;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BillDAO {

    private final ProductDAO productDAO = new ProductDAO();
    // last error message from the most recent save attempt (helpful for UI diagnostics)
    private String lastError;

    /**
     * Saves the bill header + line items in one transaction, and reduces stock for each product.
     * Returns true on success (and rolls back everything on any failure).
     */
    public boolean saveBill(Bill bill) {
        String insertBillSql = "INSERT INTO bills (bill_no, bill_date, bill_time, cashier_name, subtotal, discount, grand_total) " +
                "VALUES (?,?,?,?,?,?,?)";
        String insertItemSql = "INSERT INTO bill_items (bill_no, product_id, item_name, price, qty, total) " +
                "VALUES (?,?,?,?,?,?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(insertBillSql)) {
                    ps.setString(1, bill.getBillNo());
                    ps.setObject(2, bill.getBillDate());
                    ps.setObject(3, bill.getBillTime());
                    ps.setString(4, bill.getCashierName());
                    ps.setDouble(5, bill.getSubtotal());
                    ps.setDouble(6, bill.getDiscount());
                    ps.setDouble(7, bill.getGrandTotal());
                    ps.executeUpdate();
                }

                for (BillItem item : bill.getItems()) {
                    try (PreparedStatement ps = con.prepareStatement(insertItemSql)) {
                        ps.setString(1, bill.getBillNo());
                        ps.setString(2, item.getProductId());
                        ps.setString(3, item.getItemName());
                        ps.setDouble(4, item.getPrice());
                        ps.setInt(5, item.getQty());
                        ps.setDouble(6, item.getTotal());
                        ps.executeUpdate();
                    }
                    // reduce stock for this product; if reduceStock returns false it means
                    // there wasn't enough stock (UPDATE affected 0 rows) — treat as failure
                    boolean stockOk = productDAO.reduceStock(item.getProductId(), item.getQty(), con);
                    if (!stockOk) {
                        throw new SQLException("Insufficient stock for product: " + item.getProductId());
                    }
                }

                con.commit();
                return true;
                    } catch (SQLException e) {
                        con.rollback();
                        e.printStackTrace();
                        lastError = e.getMessage();
                        return false;
                    } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
                e.printStackTrace();
                lastError = e.getMessage();
                return false;
        }
    }

        public String getLastError() {
            return lastError;
        }

    /** Checks if a bill with the given bill number already exists in the database. */
    public boolean billExists(String billNo) {
        String sql = "SELECT COUNT(*) as cnt FROM bills WHERE bill_no = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, billNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt") > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /** Generates a bill number like IN-2026-0015 based on the current count of bills. */
   public String generateNextBillNo() {
    int year = java.time.LocalDate.now().getYear();
    String prefix = "IN-" + year + "-";
    String sql = "SELECT bill_no FROM bills WHERE bill_no LIKE ? ORDER BY bill_no DESC LIMIT 1";
    try (Connection con = DatabaseConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, prefix + "%");
        try (ResultSet rs = ps.executeQuery()) {
            int nextSeq = 1;
            if (rs.next()) {
                String lastBillNo = rs.getString("bill_no");
                String seqPart = lastBillNo.substring(prefix.length());
                try {
                    nextSeq = Integer.parseInt(seqPart) + 1;
                } catch (NumberFormatException ignored) {
                    nextSeq = 1;
                }
            }
            return String.format("%s%04d", prefix, nextSeq);
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return "IN-" + System.currentTimeMillis();
    }
}
}
