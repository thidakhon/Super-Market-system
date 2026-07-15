package com.supermarket.ui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.awt.print.PrinterException;

/**
 * The main application window shown after "Enter" on the Welcome screen.
 * Contains the sidebar and a CardLayout region that swaps between the 5 screens.
 */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "DASHBOARD";
    public static final String PRODUCTS = "PRODUCTS";
    public static final String BILLING = "BILLING";
    public static final String HISTORY = "HISTORY";
    public static final String RECEIPT = "RECEIPT";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Sidebar sidebar;

    private DashboardPanel dashboardPanel;
    private ProductsPanel productsPanel;
    private BillingPanel billingPanel;
    private HistoryPanel historyPanel;
    private ReceiptPanel receiptPanel;

    public MainFrame() {
        setTitle("SuperMarket - Supermarket Billing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        sidebar = new Sidebar(this);
        add(sidebar, BorderLayout.WEST);

        dashboardPanel = new DashboardPanel(this);
        productsPanel = new ProductsPanel(this);
        billingPanel = new BillingPanel(this);
        historyPanel = new HistoryPanel(this);
        receiptPanel = new ReceiptPanel(this);

        contentPanel.add(dashboardPanel, DASHBOARD);
        contentPanel.add(productsPanel, PRODUCTS);
        contentPanel.add(billingPanel, BILLING);
        contentPanel.add(historyPanel, HISTORY);
        contentPanel.add(receiptPanel, RECEIPT);

        add(contentPanel, BorderLayout.CENTER);

        showScreen(DASHBOARD);
    }

    public void showScreen(String key) {
        cardLayout.show(contentPanel, key);
        sidebar.setActive(key);

        // Refresh panels with fresh data every time they're shown
        switch (key) {
            case DASHBOARD -> dashboardPanel.refresh();
            case PRODUCTS -> productsPanel.refresh();
            case BILLING -> billingPanel.refreshProducts();
            case HISTORY -> historyPanel.refresh();
            default -> {}
        }
    }

    /** Called by other panels when product data changes and Billing needs to refresh its product grid. */
    public void refreshBilling() {
        if (billingPanel != null) billingPanel.refreshProducts();
    }

    /** Called by BillingPanel when the cashier hits Print, to hand the bill to the Receipt screen. */
    public void openReceipt(com.supermarket.model.Bill bill) {
        receiptPanel.showBill(bill);
        sidebar.setReceiptVisible(true);
        showScreen(RECEIPT);
    }

    /**
     * Programmatic export helper that forwards to the ReceiptPanel.
     */
    public void exportCurrentReceipt(File file, boolean fullPage) throws PrinterException {
        if (receiptPanel == null) throw new PrinterException("Receipt panel not initialized");
        receiptPanel.exportReceipt(file, fullPage);
    }
}
