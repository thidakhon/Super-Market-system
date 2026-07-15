package com.supermarket;

import com.supermarket.ui.WelcomeFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use a clean cross-platform look so colors render consistently
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            WelcomeFrame welcome = new WelcomeFrame();
            welcome.setVisible(true);
        });
    }
}
