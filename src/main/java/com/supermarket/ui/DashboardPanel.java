package com.supermarket.ui;

import com.supermarket.dao.ProductDAO;
import com.supermarket.model.Product;
import com.supermarket.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel totalProductsValue = new JLabel("0");
    private final JLabel totalStockValue = new JLabel("0");
    private final JLabel totalLowStockValue = new JLabel("0");
    private final JTextField searchField = new JTextField(20);

    public DashboardPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // ---- Header row: title + date ----
        add(buildHeader("Dashboard"), BorderLayout.NORTH);

        // ---- Center: cards, search, table ----
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        cards.add(buildCard("Total Products", totalProductsValue, UIConstants.GREEN));
        cards.add(buildCard("Total Stock Qty", totalStockValue, UIConstants.ORANGE));
        cards.add(buildCard("Low Stock Items", totalLowStockValue, UIConstants.TEAL));
        center.add(cards);
        center.add(Box.createVerticalStrut(16));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        searchField.putClientProperty("JTextField.placeholderText", "Search by product name");
        JButton searchBtn = new JButton("Search");
        JPanel leftSearch = new JPanel(new BorderLayout(8, 0));
        leftSearch.setOpaque(false);
        leftSearch.add(new JLabel("\uD83D\uDD0D"), BorderLayout.WEST);
        leftSearch.add(searchField, BorderLayout.CENTER);
        searchRow.add(leftSearch, BorderLayout.CENTER);
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setOpaque(false);
        btnWrap.add(searchBtn);
        searchRow.add(btnWrap, BorderLayout.EAST);
        center.add(searchRow);
        center.add(Box.createVerticalStrut(12));

        String[] cols = {"Product ID", "Name", "Product Price", "Product Qty"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(UIConstants.FONT_BOLD);
        table.setFont(UIConstants.FONT_BODY);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        center.add(scroll);

        add(center, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));

        refresh();
    }

    private JPanel buildHeader(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.FONT_TITLE);
        header.add(titleLabel, BorderLayout.WEST);

        JTextField dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d,yyyy")));
        dateField.setEditable(false);
        dateField.setFont(UIConstants.FONT_BOLD);
        dateField.setHorizontalAlignment(SwingConstants.CENTER);
        dateField.setPreferredSize(new Dimension(160, 32));
        dateField.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        JPanel dateWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        dateWrap.setOpaque(false);
        dateWrap.add(dateField);
        header.add(dateWrap, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel l = new JLabel(label);
        l.setFont(UIConstants.FONT_BODY);
        l.setForeground(Color.WHITE);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(Color.WHITE);

        card.add(l);
        card.add(valueLabel);
        return card;
    }

    public void refresh() {
        loadData("");
        List<Product> all = productDAO.getAllProducts();
        int totalQty = all.stream().mapToInt(Product::getQty).sum();
        long lowStock = all.stream().filter(Product::isLowStock).count();
        totalProductsValue.setText(String.valueOf(all.size()));
        totalStockValue.setText(String.valueOf(totalQty));
        totalLowStockValue.setText(String.valueOf(lowStock));
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<Product> list = keyword.isEmpty() ? productDAO.getAllProducts() : productDAO.searchProducts(keyword);
        for (Product p : list) {
            tableModel.addRow(new Object[]{
                    p.getProductId(), p.getName(),
                    String.format("%.2f$", p.getPrice()), p.getQty()
            });
        }
    }
}
