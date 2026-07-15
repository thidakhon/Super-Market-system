package com.supermarket.ui;

import com.supermarket.dao.ProductDAO;
import com.supermarket.model.Product;
import com.supermarket.util.UIConstants;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ProductsPanel extends JPanel {
    private final MainFrame mainFrame;
    private final ProductDAO productDAO = new ProductDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField qtyField = new JTextField();
    private final JTextField searchField = new JTextField();
    private String selectedImagePath = null;
    private final JLabel imgLabel = new JLabel("No image");

    public ProductsPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(buildForm());
        center.add(Box.createVerticalStrut(10));
        center.add(buildButtonRow());
        center.add(Box.createVerticalStrut(12));
        center.add(buildSearchRow());
        center.add(Box.createVerticalStrut(10));

        String[] cols = {"Product ID", "Name", "Product Price", "Product Qty"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getTableHeader().setFont(UIConstants.FONT_BOLD);
        table.setFont(UIConstants.FONT_BODY);
        table.getSelectionModel().addListSelectionListener(e -> onRowSelected());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        center.add(scroll);

        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel("Products");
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

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridLayout(2, 2, 16, 8));
        form.setOpaque(false);
        form.add(labeled("Product ID", idField));
        form.add(labeled("Name", nameField));
        form.add(labeled("Price", priceField));
        form.add(labeled("QTY", qtyField));
        return form;
    }

    private JPanel labeled(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UIConstants.FONT_SMALL);
        field.setFont(UIConstants.FONT_BODY);
        field.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildButtonRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setOpaque(false);

        JButton addBtn = coloredButton("Add", UIConstants.GREEN);
        JButton editBtn = coloredButton("Edit", new Color(0x3498DB));
        JButton deleteBtn = coloredButton("Delete", UIConstants.RED);
        JButton clearBtn = coloredButton("Clear", Color.LIGHT_GRAY);
        clearBtn.setForeground(Color.BLACK);
        JButton imgBtn = coloredButton("+ img", new Color(0x9B59B6));

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());
        imgBtn.addActionListener(e -> onPickImage());

        row.add(addBtn);
        row.add(editBtn);
        row.add(deleteBtn);
        row.add(clearBtn);
        row.add(imgBtn);
        row.add(imgLabel);
        return row;
    }

    private JButton coloredButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(UIConstants.FONT_BOLD);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildSearchRow() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        searchField.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        row.add(new JLabel("\uD83D\uDD0D Search by name/ID"), BorderLayout.WEST);
        row.add(searchField, BorderLayout.CENTER);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));
        row.add(searchBtn, BorderLayout.EAST);
        return row;
    }

    private void onPickImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "png", "jpg", "jpeg", "gif"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            selectedImagePath = f.getAbsolutePath();
            imgLabel.setText(f.getName());
        }
    }

    private void onAdd() {
        if (!validateForm()) return;
        Product p = new Product(idField.getText().trim(), nameField.getText().trim(),
                parsePrice(), parseQty(), selectedImagePath, 10);
        if (productDAO.addProduct(p)) {
            JOptionPane.showMessageDialog(this, "Product added.");
            clearForm();
            refresh();
            // notify billing panel to refresh product grid
            try { mainFrame.refreshBilling(); } catch (Exception ignored) {}
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add product (duplicate ID?).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEdit() {
        if (!validateForm()) return;
        Product p = new Product(idField.getText().trim(), nameField.getText().trim(),
                parsePrice(), parseQty(), selectedImagePath, 10);
        if (productDAO.updateProduct(p)) {
            JOptionPane.showMessageDialog(this, "Product updated.");
            clearForm();
            refresh();
            try { mainFrame.refreshBilling(); } catch (Exception ignored) {}
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update. Does that Product ID exist?", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete product " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && productDAO.deleteProduct(id)) {
            clearForm();
            refresh();
            try { mainFrame.refreshBilling(); } catch (Exception ignored) {}
        }
    }

    private boolean validateForm() {
        if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Product ID and Name are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            parsePrice();
            parseQty();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and QTY must be valid numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private double parsePrice() { return Double.parseDouble(priceField.getText().trim()); }
    private int parseQty() { return Integer.parseInt(qtyField.getText().trim()); }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        qtyField.setText("");
        selectedImagePath = null;
        imgLabel.setText("No image");
        table.clearSelection();
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        String priceStr = String.valueOf(tableModel.getValueAt(row, 2)).replace("$", "");
        priceField.setText(priceStr);
        qtyField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    public void refresh() {
        loadData("");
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
