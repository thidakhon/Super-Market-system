package com.supermarket.ui;

import com.supermarket.util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Left navigation bar: logo + nav buttons (Dashboard, Products, Billing (POS), History, Receipt).
 * Highlights whichever screen is active, matching the Figma sidebar.
 */
public class Sidebar extends JPanel {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activeKey;

    public Sidebar(MainFrame mainFrame) {
        setLayout(new BorderLayout());
        setBackground(UIConstants.SIDEBAR_BG);
        setPreferredSize(new Dimension(190, 0));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 16));

        JLabel logo = new JLabel("\uD83D\uDED2  SuperMarket");
        logo.setFont(UIConstants.FONT_HEADER);
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(logo);
        top.add(Box.createVerticalStrut(24));

        String[][] items = {
                {"DashBoard", MainFrame.DASHBOARD},
                {"Products", MainFrame.PRODUCTS},
                {"Billing (POS)", MainFrame.BILLING},
                {"History", MainFrame.HISTORY},
                {"Receipt", MainFrame.RECEIPT}
        };

        for (String[] item : items) {
            JButton btn = makeNavButton(item[0]);
            btn.addActionListener(e -> mainFrame.showScreen(item[1]));
            navButtons.put(item[1], btn);
            top.add(btn);
            top.add(Box.createVerticalStrut(6));
        }

        // Receipt should only be available after a sale has been completed.
        setReceiptVisible(false);

        add(top, BorderLayout.NORTH);
        setActive(MainFrame.DASHBOARD);
    }

    private JButton makeNavButton(String text) {
        JButton btn = new JButton("  " + text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(UIConstants.FONT_BODY);
        btn.setForeground(UIConstants.SIDEBAR_TEXT);
        btn.setBackground(UIConstants.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void setActive(String key) {
        this.activeKey = key;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? UIConstants.SIDEBAR_ACTIVE : UIConstants.SIDEBAR_BG);
            entry.getValue().setForeground(active ? Color.WHITE : UIConstants.SIDEBAR_TEXT);
        }
    }

    public void setReceiptVisible(boolean visible) {
        JButton receiptBtn = navButtons.get(MainFrame.RECEIPT);
        if (receiptBtn != null) {
            receiptBtn.setVisible(visible);
            if (!visible && MainFrame.RECEIPT.equals(activeKey)) {
                setActive(MainFrame.DASHBOARD);
            }
        }
    }
}
