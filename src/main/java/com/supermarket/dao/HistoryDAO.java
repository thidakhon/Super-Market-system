package com.supermarket.dao;

import com.supermarket.db.DatabaseConnection;
import com.supermarket.model.HistoryRecord;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HistoryDAO {

    public List<HistoryRecord> getAllHistory() {
        List<HistoryRecord> list = new ArrayList<>();
        String sql = "SELECT bi.product_id, bi.item_name, bi.price, bi.qty, b.bill_time " +
                "FROM bill_items bi JOIN bills b ON bi.bill_no = b.bill_no " +
                "ORDER BY b.bill_date DESC, b.bill_time DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<HistoryRecord> searchHistory(String keyword) {
        List<HistoryRecord> list = new ArrayList<>();
        String sql = "SELECT bi.product_id, bi.item_name, bi.price, bi.qty, b.bill_time " +
                "FROM bill_items bi JOIN bills b ON bi.bill_no = b.bill_no " +
                "WHERE LOWER(bi.item_name) LIKE ? OR LOWER(bi.product_id) LIKE ? OR LOWER(b.cashier_name) LIKE ? " +
                "ORDER BY b.bill_date DESC, b.bill_time DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + keyword.toLowerCase() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private HistoryRecord mapRow(ResultSet rs) throws SQLException {
        Time t = rs.getTime("bill_time");
        LocalTime time = t != null ? t.toLocalTime() : LocalTime.now();
        return new HistoryRecord(
                rs.getString("product_id"),
                rs.getString("item_name"),
                rs.getDouble("price"),
                rs.getInt("qty"),
                time
        );
    }
}
