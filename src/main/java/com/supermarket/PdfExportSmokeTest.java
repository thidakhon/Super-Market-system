package com.supermarket;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.ui.MainFrame;
import com.supermarket.ui.ReceiptPanel;

import javax.swing.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** One-off smoke test for receipt PDF export (debug session). */
public class PdfExportSmokeTest {
    public static void main(String[] args) throws Exception {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        System.setProperty("user.dir", "C:\\Users\\thida\\Documents\\POS\\supermarket-billing-system");

        SwingUtilities.invokeAndWait(() -> {
            try {
                MainFrame frame = new MainFrame();
                ReceiptPanel panel = new ReceiptPanel(frame);
                Bill bill = new Bill("TEST-001", LocalDate.now(), LocalTime.now(), "Smoke");
                bill.setItems(List.of(
                        new BillItem("P1", "Sunflower Oil", 2.50, 2),
                        new BillItem("P2", "Rice 5kg", 8.99, 1)
                ));
                panel.showBill(bill);
                File out = new File("debug-ab2c58-test.pdf");
                panel.exportReceipt(out, false);
                System.out.println("PDF_EXPORT_OK:" + out.getAbsolutePath());
            } catch (PrinterException e) {
                System.err.println("PDF_EXPORT_FAIL:" + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
}
