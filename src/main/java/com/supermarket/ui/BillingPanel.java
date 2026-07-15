package com.supermarket.ui;

import com.supermarket.dao.BillDAO;
import com.supermarket.dao.ProductDAO;
import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.model.Product;
import com.supermarket.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.awt.print.PrinterException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BillingPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final BillDAO billDAO = new BillDAO();
    private final MainFrame mainFrame;

    private final JPanel productGrid = new JPanel(new GridLayout(0, 3, 10, 10));
    private DefaultTableModel billTableModel;
    private JTable billTable;
    private final JLabel grandTotalLabel = new JLabel("$0.00");

    // productId -> BillItem currently in the cart
    private final Map<String, BillItem> cart = new LinkedHashMap<>();

    public BillingPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        // Left: product grid
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        JLabel productsLabel = new JLabel("Products");
        productsLabel.setFont(UIConstants.FONT_HEADER);
        left.add(productsLabel, BorderLayout.NORTH);
        productGrid.setOpaque(false);
        JScrollPane gridScroll = new JScrollPane(productGrid);
        gridScroll.setBorder(BorderFactory.createEmptyBorder());
        left.add(gridScroll, BorderLayout.CENTER);
        body.add(left, BorderLayout.CENTER);

        // Right: current bill
        body.add(buildBillPanel(), BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        loadProducts();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel("Billing (POS)");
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

    private JPanel buildBillPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));

        JLabel currentBillLabel = new JLabel("  Current Bill");
        currentBillLabel.setOpaque(true);
        currentBillLabel.setBackground(UIConstants.GREEN);
        currentBillLabel.setForeground(Color.WHITE);
        currentBillLabel.setFont(UIConstants.FONT_BOLD);
        currentBillLabel.setPreferredSize(new Dimension(0, 34));
        panel.add(currentBillLabel, BorderLayout.NORTH);

        String[] cols = {"Item", "Price", "Qty", "Total"};
        billTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        billTable = new JTable(billTableModel);
        billTable.setRowHeight(26);
        billTable.setFont(UIConstants.FONT_SMALL);
        JScrollPane billScroll = new JScrollPane(billTable);
        panel.add(billScroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel totalRow = new JPanel(new BorderLayout());
        JLabel grandLabel = new JLabel("Grand Total");
        grandLabel.setFont(UIConstants.FONT_BOLD);
        grandTotalLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        grandTotalLabel.setForeground(UIConstants.GREEN_DARK);
        totalRow.add(grandLabel, BorderLayout.WEST);
        totalRow.add(grandTotalLabel, BorderLayout.EAST);
        bottom.add(totalRow);
        bottom.add(Box.createVerticalStrut(8));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton deleteBtn = new JButton("\uD83D\uDDD1 Delete");
        deleteBtn.setBackground(UIConstants.RED);
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> removeSelectedItem());
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { cart.clear(); refreshBillTable(); });
        btnRow.add(deleteBtn);
        btnRow.add(clearBtn);
        bottom.add(btnRow);
        bottom.add(Box.createVerticalStrut(6));

        JButton printBtn = new JButton("\uD83D\uDDA8 Print");
        printBtn.setBackground(UIConstants.GREEN);
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(UIConstants.FONT_BOLD);
        printBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        printBtn.addActionListener(e -> onPrint());
        bottom.add(printBtn);

        // Debug export button: render current cart as a receipt and save to temp PDF
        JButton debugExportBtn = new JButton("Export PDF (debug)");
        debugExportBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        debugExportBtn.addActionListener(e -> {
            if (cart.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Cart is empty. Add products first.", "Empty bill", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Build a temporary Bill object (does not touch DB)
            String billNo = "DEBUG-" + System.currentTimeMillis();
            com.supermarket.model.Bill bill = new com.supermarket.model.Bill(billNo, LocalDate.now(), LocalTime.now(), "Debug");
            bill.setItems(new java.util.ArrayList<>(cart.values()));

            // Show it in the receipt panel, then export after the UI has a chance to layout
            mainFrame.openReceipt(bill);

            // Prompt user for save location (default filename)
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Receipt PDF");
            chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files", "pdf"));
            chooser.setSelectedFile(new File(System.getProperty("user.home"), "receipt-" + billNo + ".pdf"));
            int res = chooser.showSaveDialog(this);
            if (res != JFileChooser.APPROVE_OPTION) return;
            File dest = chooser.getSelectedFile();
            if (!dest.getName().toLowerCase().endsWith(".pdf")) {
                dest = new File(dest.getParentFile(), dest.getName() + ".pdf");
            }

            // Run export later so the ReceiptPanel has been laid out and repainted
            File finalDest = dest;
            SwingUtilities.invokeLater(() -> {
                // #region agent log
                try (java.io.FileWriter fw = new java.io.FileWriter("debug-ab2c58.log", true)) {
                    fw.write("{\"sessionId\":\"ab2c58\",\"timestamp\":" + System.currentTimeMillis()
                            + ",\"location\":\"BillingPanel.debugExport\",\"message\":\"invokeLater export start\",\"hypothesisId\":\"D\",\"data\":{\"dest\":\""
                            + finalDest.getName().replace("\"", "'") + "\"}}\n");
                } catch (Exception ignored) {}
                // #endregion
                try {
                    mainFrame.exportCurrentReceipt(finalDest, false);
                    // #region agent log
                    try (java.io.FileWriter fw = new java.io.FileWriter("debug-ab2c58.log", true)) {
                        fw.write("{\"sessionId\":\"ab2c58\",\"timestamp\":" + System.currentTimeMillis()
                                + ",\"location\":\"BillingPanel.debugExport\",\"message\":\"export success\",\"hypothesisId\":\"D\",\"data\":{}}\n");
                    } catch (Exception ignored) {}
                    // #endregion
                    JOptionPane.showMessageDialog(this, "Exported receipt to:\n" + finalDest.getAbsolutePath(), "Exported", JOptionPane.INFORMATION_MESSAGE);
                } catch (PrinterException ex) {
                    // #region agent log
                    try (java.io.FileWriter fw = new java.io.FileWriter("debug-ab2c58.log", true)) {
                        fw.write("{\"sessionId\":\"ab2c58\",\"timestamp\":" + System.currentTimeMillis()
                                + ",\"location\":\"BillingPanel.debugExport\",\"message\":\"export failed\",\"hypothesisId\":\"D\",\"data\":{\"error\":\""
                                + ex.getMessage().replace("\"", "'") + "\"}}\n");
                    } catch (Exception ignored) {}
                    // #endregion
                    JOptionPane.showMessageDialog(this, "Failed to export receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(debugExportBtn);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadProducts() {
        productGrid.removeAll();
        List<Product> products = productDAO.getAllProducts();
        for (Product p : products) {
            productGrid.add(buildProductCard(p));
        }
        productGrid.revalidate();
        productGrid.repaint();
    }

    private JPanel buildProductCard(Product p) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(120, 110));

        JLabel iconLabel = createProductIconLabel(p);
        card.add(iconLabel, BorderLayout.CENTER);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel nameLabel = new JLabel(p.getName());
        nameLabel.setFont(UIConstants.FONT_SMALL);
        JLabel priceLabel = new JLabel(String.format("$%.2f", p.getPrice()));
        priceLabel.setFont(UIConstants.FONT_SMALL);
        info.add(nameLabel);
        info.add(priceLabel);

        JButton addBtn = new JButton("+");
        addBtn.setBackground(UIConstants.GREEN);
        addBtn.setForeground(Color.WHITE);
        addBtn.setMargin(new Insets(2, 6, 2, 6));
        addBtn.addActionListener(e -> addToCart(p));

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(info, BorderLayout.CENTER);
        south.add(addBtn, BorderLayout.EAST);

        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private JLabel createProductIconLabel(Product p) {
        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(80, 80));
        String imagePath = p.getImagePath();
        if (imagePath != null && !imagePath.isBlank()) {
            ImageIcon icon = null;
            // Try absolute/relative filesystem path first
            try {
                java.io.File f = new java.io.File(imagePath);
                if (f.exists()) {
                    icon = new ImageIcon(f.getAbsolutePath());
                }
            } catch (Exception ignored) {}

            // Fallback: try to load from resources (/images/...) or as-is on classpath
            if (icon == null || icon.getIconWidth() <= 0) {
                try {
                    java.net.URL res = getClass().getResource("/images/" + imagePath);
                    if (res == null) res = getClass().getResource(imagePath);
                    if (res != null) icon = new ImageIcon(res);
                } catch (Exception ignored) {}
            }

            // If still missing, try a name-based resource (e.g. 'Sunflower Oil' -> '/images/sunflower_oil.png')
            if ((icon == null || icon.getIconWidth() <= 0) && (imagePath == null || imagePath.isBlank())) {
                try {
                    String fileName = p.getName().toLowerCase().replaceAll("[^a-z0-9]+", "_") + ".png";
                    java.net.URL res2 = getClass().getResource("/images/" + fileName);
                    if (res2 != null) icon = new ImageIcon(res2);
                } catch (Exception ignored) {}
            }

            if (icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
                Image image = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                iconLabel.setIcon(new ImageIcon(image));
            } else {
                iconLabel.setText("\uD83D\uDECD");
                iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 30));
            }
        } else {
            iconLabel.setText("\uD83D\uDECD");
            iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 30));
        }
        return iconLabel;
    }

    /** Public refresh hook used by other panels (e.g. ProductsPanel) when product data changes. */
    public void refreshProducts() {
        loadProducts();
    }

    private void addToCart(Product p) {
        // Refresh stock from DB in case it changed (another sale just happened)
        Product fresh = productDAO.getProductById(p.getProductId());
        if (fresh == null) {
            JOptionPane.showMessageDialog(this,
                    "Could not verify stock for " + p.getName() + ". Please try again.",
                    "Stock check failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int available = fresh.getQty();
        BillItem existing = cart.get(fresh.getProductId());
        int desired = (existing != null ? existing.getQty() : 0) + 1;
        if (available <= 0) {
            JOptionPane.showMessageDialog(this, fresh.getName() + " is out of stock.", "Out of stock", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (desired > available) {
            JOptionPane.showMessageDialog(this, "Cannot add more of " + fresh.getName() + ". Available: " + available + ", in cart: " + (existing != null ? existing.getQty() : 0), "Stock limit", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cart.merge(fresh.getProductId(),
                new BillItem(fresh.getProductId(), fresh.getName(), fresh.getPrice(), 1),
                (old, incoming) -> { old.incrementQty(); return old; });
        refreshBillTable();
    }

    private void removeSelectedItem() {
        int row = billTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in the bill to delete.");
            return;
        }
        // LinkedHashMap preserves insertion order, which matches table row order
        String[] keys = cart.keySet().toArray(new String[0]);
        if (row < keys.length) {
            cart.remove(keys[row]);
            refreshBillTable();
        }
    }

    private void refreshBillTable() {
        billTableModel.setRowCount(0);
        double subtotal = 0;
        for (BillItem item : cart.values()) {
            billTableModel.addRow(new Object[]{
                    item.getItemName(),
                    String.format("$%.2f", item.getPrice()),
                    item.getQty(),
                    String.format("$%.2f", item.getTotal())
            });
            subtotal += item.getTotal();
        }
        grandTotalLabel.setText(String.format("$%.2f", subtotal));
    }

    private void onPrint() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty. Add products first.", "Empty bill", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String billNo = billDAO.generateNextBillNo();
        Bill bill = new Bill(billNo, LocalDate.now(), LocalTime.now(), "Cashier");
        bill.setItems(new java.util.ArrayList<>(cart.values()));

        boolean ok = billDAO.saveBill(bill);
        if (!ok) {
            String reason = billDAO.getLastError();
            String msg = "Could not save the bill. Check DB connection / stock levels.";
            if (reason != null && !reason.isBlank()) {
                msg += "\nReason: " + reason;
            }
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        cart.clear();
        refreshBillTable();
        loadProducts(); // refresh stock qty shown on cards
        mainFrame.openReceipt(bill);
    }
}
