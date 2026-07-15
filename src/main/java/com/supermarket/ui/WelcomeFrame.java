package com.supermarket.ui;

import com.supermarket.db.DatabaseConnection;
import com.supermarket.util.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * The very first screen the app shows (matches the "Welcome Back!" Figma mock).
 */
public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        setTitle("SuperMarket");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(575, 413);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new GridBagLayout());
        setContentPane(content);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("\uD83D\uDED2  SuperMarket");
        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(UIConstants.GREEN);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Supermarket Billing System");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel welcome = new JLabel("Welcome Back!");
        welcome.setFont(UIConstants.FONT_HEADER);
        welcome.setForeground(UIConstants.TEXT_DARK);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcome.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        JButton enterBtn = new JButton("\u2192  Enter");
        enterBtn.setFont(UIConstants.FONT_BOLD);
        enterBtn.setForeground(Color.WHITE);
        enterBtn.setBackground(UIConstants.GREEN);
        enterBtn.setFocusPainted(false);
        enterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        enterBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        enterBtn.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));

        enterBtn.addActionListener(e -> {
            String dbError = getDatabaseConnectionError();
            if (dbError != null) {
                JOptionPane.showMessageDialog(this,
                        "Unable to connect to PostgreSQL.\n" + dbError + "\n\n" +
                                "Please verify DB credentials in src/main/java/com/supermarket/db/DatabaseConnection.java " +
                                "or set DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD.",
                        "Database connection failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
            dispose();
        });

        center.add(logo);
        center.add(subtitle);
        center.add(welcome);
        center.add(enterBtn);

        content.add(center);
    }

    private String getDatabaseConnectionError() {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            return null;
        } catch (SQLException e) {
            return e.getMessage() + "\n\nConnection details: " + DatabaseConnection.getDiagnosticInfo();
        }
    }
}
