package com.supermarket.ui;

import com.supermarket.model.Bill;
import com.supermarket.model.BillItem;
import com.supermarket.util.UIConstants;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import java.io.ByteArrayOutputStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.HashMap;
import java.util.Map;

public class ReceiptPanel extends JPanel {

    // #region agent log
    private static void agentLog(String location, String message, String hypothesisId, String dataJson) {
        try (java.io.FileWriter fw = new java.io.FileWriter("debug-ab2c58.log", true)) {
            fw.write("{\"sessionId\":\"ab2c58\",\"runId\":\"post-fix\",\"timestamp\":" + System.currentTimeMillis()
                    + ",\"location\":\"" + location + "\",\"message\":\"" + message
                    + "\",\"hypothesisId\":\"" + hypothesisId + "\",\"data\":" + dataJson + "}\n");
        } catch (Exception ignored) {}
    }
    // #endregion

    private final MainFrame mainFrame;
    private Bill currentBill;

    private final JPanel receiptBody = new JPanel();
    private final JLabel dateField = new JLabel();
    private static final Font RECEIPT_FONT_TINY = UIConstants.FONT_SMALL.deriveFont(9f);
    private static final Font RECEIPT_FONT_SMALL = UIConstants.FONT_SMALL.deriveFont(11f);
    private static final Font RECEIPT_FONT_HEADER = UIConstants.FONT_BOLD.deriveFont(14f);
    private static final Font RECEIPT_FONT_TOTAL = UIConstants.FONT_BOLD.deriveFont(20f);
    private static final int BASE_RECEIPT_WIDTH_PX = 300;// design width used for base font sizes (wider for centered receipt)

    // --- FIX: real paper dimensions (in PDF points, 72pt = 1in) used so the
    // exported PDF actually matches the physical thermal roll / letter page,
    // instead of whatever width the on-screen Swing panel happens to be. ---
    private static final float THERMAL_WIDTH_PTS = 216f;   // 3 inches
    private static final float FULLPAGE_WIDTH_PTS = 612f;  // 8.5 inches
    private static final float FULLPAGE_HEIGHT_PTS = 792f; // 11 inches

    public ReceiptPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        JPanel receiptCard = new JPanel(new BorderLayout());
        receiptCard.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        receiptCard.setBackground(Color.WHITE);
        // allow the card to size vertically based on its contents so the receipt shows
        receiptCard.setPreferredSize(new Dimension(BASE_RECEIPT_WIDTH_PX, 600));
        receiptCard.setMaximumSize(new Dimension(BASE_RECEIPT_WIDTH_PX, Integer.MAX_VALUE));
        receiptBody.setLayout(new BoxLayout(receiptBody, BoxLayout.Y_AXIS));
        receiptBody.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        receiptBody.setBackground(Color.WHITE);
        receiptCard.add(receiptBody, BorderLayout.NORTH);
        // center the receipt card horizontally so it looks like a centered paper
        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerWrap.setOpaque(false);
        centerWrap.add(receiptCard);
        body.add(centerWrap, BorderLayout.CENTER);

        body.add(buildActions(), BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        rebuildReceipt();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel("Receipt");
        titleLabel.setFont(UIConstants.FONT_TITLE);
        header.add(titleLabel, BorderLayout.WEST);

        dateField.setOpaque(true);
        dateField.setBackground(Color.WHITE);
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

    private JPanel buildActions() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel actionsLabel = new JLabel("Actions");
        actionsLabel.setFont(UIConstants.FONT_HEADER);
        actionsLabel.setForeground(UIConstants.GREEN_DARK);
        panel.add(actionsLabel);
        panel.add(Box.createVerticalStrut(10));

        // Action buttons removed: Save PDF and Pay & Print

        JButton backBtn = new JButton("\u2190 Back to List");
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(200, 36));
        backBtn.addActionListener(e -> mainFrame.showScreen(MainFrame.HISTORY));
        panel.add(backBtn);

        return panel;
    }

    public void showBill(Bill bill) {
        this.currentBill = bill;
        if (bill != null) {
            dateField.setText(bill.getBillDate().format(DateTimeFormatter.ofPattern("MMMM d,yyyy")));
        } else {
            dateField.setText("");
        }
        rebuildReceipt();
    }
private void rebuildReceipt() {
        receiptBody.removeAll();
        if (currentBill == null) {
            JLabel emptyLabel = new JLabel("No receipt to show yet.");
            emptyLabel.setFont(UIConstants.FONT_HEADER);
            emptyLabel.setForeground(UIConstants.TEXT_DARK);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            receiptBody.add(Box.createVerticalGlue());
            receiptBody.add(emptyLabel);
            receiptBody.add(Box.createVerticalGlue());
            receiptBody.revalidate();
            receiptBody.repaint();
            return;
        }
        
        // --- FIX: Removed the emoji "\uD83D\udce6" to prevent JDK Font Layout Engine crash (-800 error) ---
        addCentered("Supermarket", RECEIPT_FONT_HEADER, UIConstants.GREEN_DARK);
        addCentered("Choy chongva, Phnom Penh", RECEIPT_FONT_TINY, Color.GRAY);
        addCentered("Phone: (+855) 012345678", RECEIPT_FONT_TINY, Color.GRAY);
        receiptBody.add(Box.createVerticalStrut(8));

        // Date left, Time right row
        JPanel dtRow = new JPanel(new BorderLayout());
        dtRow.setOpaque(false);
        JLabel dateLbl = new JLabel("Date: " + currentBill.getBillDate().format(DateTimeFormatter.ofPattern("MM-dd-yyyy")));
        dateLbl.setFont(RECEIPT_FONT_TINY);
        dateLbl.setForeground(Color.DARK_GRAY);
        dtRow.add(dateLbl, BorderLayout.WEST);
        JLabel timeLbl = new JLabel("Time: " + currentBill.getBillTime().format(DateTimeFormatter.ofPattern("h:mm a")));
        timeLbl.setFont(RECEIPT_FONT_TINY);
        timeLbl.setForeground(Color.DARK_GRAY);
        dtRow.add(timeLbl, BorderLayout.EAST);
        receiptBody.add(dtRow);
        receiptBody.add(Box.createVerticalStrut(6));

        // Title centered
        addCentered("RECEIPT", RECEIPT_FONT_HEADER, UIConstants.TEXT_DARK);
        receiptBody.add(Box.createVerticalStrut(6));

        // Bill No row centered
        JLabel billNoLbl = new JLabel("Bill No: #" + currentBill.getBillNo());
        billNoLbl.setFont(RECEIPT_FONT_TINY);
        billNoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptBody.add(billNoLbl);
        receiptBody.add(Box.createVerticalStrut(8));

        addDashedSeparator();

        // Items list
        JPanel itemsWrap = new JPanel();
        itemsWrap.setLayout(new BoxLayout(itemsWrap, BoxLayout.Y_AXIS));
        itemsWrap.setOpaque(false);
        receiptBody.add(itemsWrap);

        for (BillItem item : currentBill.getItems()) {
            String nameText = item.getItemName() + (item.getQty() > 1 ? " x" + item.getQty() : "");
            double unitPrice = item.getQty() > 0 ? item.getTotal() / item.getQty() : item.getTotal();
            // Optional: If you want plain text without HTML symbols breaking strings, pass nameText directly
            addKeyValue(nameText, String.format("$%.2f", unitPrice));
        }

        receiptBody.add(Box.createVerticalStrut(6));
        addDashedSeparator();

        // Totals block
        addKeyValue("Subtotal", String.format("$%.2f", currentBill.getSubtotal()));
        addKeyValue("Discount", String.format("$%.2f", currentBill.getDiscount()));
        receiptBody.add(Box.createVerticalStrut(6));
        addKeyValue("Grand Total", String.format("$%.2f", currentBill.getGrandTotal()), true);

        receiptBody.add(Box.createVerticalStrut(12));
        addCentered("Thank You", UIConstants.FONT_BOLD, UIConstants.TEXT_DARK);
        addCentered("Visit Again", UIConstants.FONT_SMALL, Color.GRAY);
        receiptBody.add(Box.createVerticalStrut(8));

        // Barcode / reference number line
        JLabel ref = new JLabel("#" + currentBill.getBillNo());
        ref.setFont(RECEIPT_FONT_TINY);
        ref.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptBody.add(ref);

        receiptBody.revalidate();
        receiptBody.repaint();
    }

    private void addDashedSeparator() {
        JComponent sep = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Stroke old = g2.getStroke();
                g2.setColor(Color.LIGHT_GRAY);
                g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{3f, 3f}, 0f));
                g2.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
                g2.setStroke(old);
            }
        };
        sep.setPreferredSize(new Dimension(400, 8));
        sep.setOpaque(false);
        receiptBody.add(sep);
    }

    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIConstants.FONT_BOLD);
        return l;
    }

    private void addCentered(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptBody.add(l);
    }

    private void addKeyValue(String key, String value) {
        addKeyValue(key, value, false);
    }

    private void addKeyValue(String key, String value, boolean emphasize) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel k = new JLabel(key);
        k.setFont(RECEIPT_FONT_SMALL);
        row.add(k, BorderLayout.WEST);
        JLabel v = new JLabel(value);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        if (emphasize) {
            v.setFont(RECEIPT_FONT_TOTAL);
            v.setForeground(UIConstants.GREEN_DARK);
        } else {
            v.setFont(RECEIPT_FONT_SMALL);
        }
        row.add(v, BorderLayout.EAST);
        // ensure row stretches to receipt width
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        receiptBody.add(row);
    }

    private void onPayAndPrint() {
        if (currentBill == null) {
            JOptionPane.showMessageDialog(this, "No bill to print.");
            return;
        }
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this::printReceiptPage);
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(this, "Bill #" + currentBill.getBillNo() + " printed and saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onSaveAsPdf() {
        if (currentBill == null) {
            JOptionPane.showMessageDialog(this, "No bill to save.");
            return;
        }
        
        // Ensure bill is saved to database
        com.supermarket.dao.BillDAO billDAO = new com.supermarket.dao.BillDAO();
        if (!billDAO.billExists(currentBill.getBillNo())) {
            boolean ok = billDAO.saveBill(currentBill);
            if (!ok) {
                String reason = billDAO.getLastError();
                JOptionPane.showMessageDialog(this, 
                    "Could not save bill to database:\n" + (reason != null ? reason : "Unknown error"), 
                    "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Receipt as PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        chooser.setSelectedFile(new File("receipt-" + currentBill.getBillNo() + ".pdf"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        if (file.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(this, "File already exists. Replace it?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (overwrite != JOptionPane.YES_OPTION) return;
        }

        // Ask user whether to save as thermal receipt or full-page print
        String[] options = new String[]{"Thermal (3in)", "Full Page (Letter)"};
        int choice = JOptionPane.showOptionDialog(this, "Choose PDF format:", "PDF Format",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        boolean fullPage = choice == 1;
        // If PDFBox is not available on this runtime, offer a PNG fallback and guidance
        if (!isPdfBoxAvailable()) {
            int savePng = JOptionPane.showConfirmDialog(this, "PDF export is not available on this installation. Save receipt as PNG image instead?", "Save as PNG?", JOptionPane.YES_NO_OPTION);
            if (savePng == JOptionPane.YES_OPTION) {
                JFileChooser pngChooser = new JFileChooser();
                pngChooser.setDialogTitle("Save Receipt as PNG");
                pngChooser.setFileFilter(new FileNameExtensionFilter("PNG Image", "png"));
                pngChooser.setSelectedFile(new File("receipt-" + currentBill.getBillNo() + ".png"));
                int pr = pngChooser.showSaveDialog(this);
                if (pr == JFileChooser.APPROVE_OPTION) {
                    File pngFile = pngChooser.getSelectedFile();
                    if (!pngFile.getName().toLowerCase().endsWith(".png")) pngFile = new File(pngFile.getParentFile(), pngFile.getName() + ".png");
                    try {
                        saveReceiptAsPng(pngFile, fullPage);
                        JOptionPane.showMessageDialog(this, "Receipt saved as image:\n" + pngFile.getAbsolutePath());
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Could not save image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "To enable PDF export, run the app with Maven so dependencies are available (e.g. `mvn package`) or install the PDFBox library on your classpath.", "PDF Missing", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        }

        try {
            saveReceiptToPdf(file, fullPage);
            JOptionPane.showMessageDialog(this, "Receipt saved to PDF:\n" + file.getAbsolutePath());
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Could not save PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isPdfBoxAvailable() {
        try {
            Class.forName("org.apache.pdfbox.pdmodel.PDDocument");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void saveReceiptAsPng(File file, boolean fullPage) throws Exception {
        // Layout at a reasonable width (3in or full page width in pixels)
        final int targetPx = fullPage ? 72 * 8 : 72 * 3; // approximate
        Dimension oldSize = receiptBody.getSize();
        Dimension oldPref = receiptBody.getPreferredSize();
        try {
            receiptBody.setPreferredSize(new Dimension(targetPx, Integer.MAX_VALUE));
            receiptBody.setSize(targetPx, 10000);
            receiptBody.doLayout();
            Dimension laid = receiptBody.getPreferredSize();
            BufferedImage img = new BufferedImage(Math.max(1, laid.width), Math.max(1, laid.height), BufferedImage.TYPE_INT_RGB);
            Graphics2D ig = img.createGraphics();
            ig.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ig.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            ig.setColor(receiptBody.getBackground());
            ig.fillRect(0, 0, img.getWidth(), img.getHeight());
            receiptBody.print(ig);
            ig.dispose();
            ImageIO.write(img, "png", file);
        } finally {
            receiptBody.setPreferredSize(oldPref);
            receiptBody.setSize(oldSize);
            receiptBody.revalidate();
            receiptBody.doLayout();
        }
    }
    /**
     * Public wrapper to save the current receipt to PDF programmatically.
     * @param file destination file (will be suffixed with .pdf if needed)
     * @param fullPage true for full-page letter-sized PDF, false for 3-inch thermal
     * @throws PrinterException on failure
     */
    public void exportReceipt(File file, boolean fullPage) throws PrinterException {
        if (currentBill == null) {
            throw new PrinterException("No bill to save.");
        }
        if (file == null) throw new PrinterException("Target file is null");
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        saveReceiptToPdf(file, fullPage);
    }

    /**
     * FIX APPLIED HERE:
     * Previously this method rendered receiptBody at whatever width it
     * happened to be on screen (driven by BASE_RECEIPT_WIDTH_PX), regardless
     * of whether the user picked "Thermal (3in)" or "Full Page (Letter)".
     * That meant the exported PDF's physical size never matched a real
     * thermal roll or Letter page, and didn't match what actually prints
     * via printReceiptPage() (which does resize to the real printer width).
     *
     * The fix: resize/re-layout receiptBody to the correct target width in
     * points BEFORE rendering, exactly like saveReceiptAsPng() already does.
     * This makes the PDF's physical dimensions match the real paper size,
     * and match your printed output.
     */
    private void saveReceiptToPdf(File file, boolean fullPage) throws PrinterException {
        // #region agent log
        agentLog("ReceiptPanel.saveReceiptToPdf", "pdf export start", "C",
                "{\"fullPage\":" + fullPage + ",\"file\":\"" + file.getName().replace("\"", "'") + "\"}");
        // #endregion
        float margin = fullPage ? 36f : 12f;

        // Target layout width in points, matching the real paper width
        // (minus margins) for the format the user chose.
        float targetWidthPts = fullPage
                ? (FULLPAGE_WIDTH_PTS - margin * 2f)
                : (THERMAL_WIDTH_PTS - margin * 2f);
        int targetWidthPx = Math.max(1, Math.round(targetWidthPts));

        Dimension oldSize = receiptBody.getSize();
        Dimension oldPref = receiptBody.getPreferredSize();

        try {
            receiptBody.setPreferredSize(new Dimension(targetWidthPx, Integer.MAX_VALUE));
            receiptBody.setSize(targetWidthPx, 10000);
            receiptBody.doLayout();
            Dimension pref = receiptBody.getPreferredSize();

            // Render 1:1 at layout size — do NOT call ig.scale() before printAll();
            // scaling the Graphics2D during Swing text layout triggers SunLayoutEngine InternalError (-192).
            int imgW = Math.max(1, pref.width);
            int imgH = Math.max(1, pref.height);

            try (PDDocument doc = new PDDocument()) {
                BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_RGB);
                Graphics2D ig = img.createGraphics();
                ig.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ig.setColor(receiptBody.getBackground());
                ig.fillRect(0, 0, imgW, imgH);
                // #region agent log
                agentLog("ReceiptPanel.saveReceiptToPdf", "before printAll 1:1", "C",
                        "{\"imgW\":" + imgW + ",\"imgH\":" + imgH + ",\"targetWidthPx\":" + targetWidthPx + "}");
                // #endregion
                receiptBody.print(ig);
                ig.dispose();
                // #region agent log
                agentLog("ReceiptPanel.saveReceiptToPdf", "after printAll 1:1", "C", "{}");
                // #endregion

                float contentWidthPts = pref.width;
                float contentHeightPts = pref.height;

                float pageWidthPts, pageHeightPts, drawX, drawY;
                if (fullPage) {
                    pageWidthPts = FULLPAGE_WIDTH_PTS;
                    pageHeightPts = FULLPAGE_HEIGHT_PTS;
                    drawX = (pageWidthPts - contentWidthPts) / 2f;
                    drawY = pageHeightPts - margin - contentHeightPts;
                } else {
                    pageWidthPts = contentWidthPts + margin * 2f;
                    pageHeightPts = contentHeightPts + margin * 2f;
                    drawX = margin;
                    drawY = margin;
                }

                PDPage page = new PDPage(new PDRectangle(pageWidthPts, pageHeightPts));
                doc.addPage(page);

                PDImageXObject pdImage = null;
                try {
                    pdImage = LosslessFactory.createFromImage(doc, img);
                } catch (Throwable t) {
                    // Some environments have issues creating lossless images; fall back to PNG bytes
                    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                        ImageIO.write(img, "png", baos);
                        baos.flush();
                        pdImage = PDImageXObject.createFromByteArray(doc, baos.toByteArray(), "receipt.png");
                    }
                }
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    cs.drawImage(pdImage, drawX, drawY, contentWidthPts, contentHeightPts);
                }

                doc.save(file);
                // #region agent log
                agentLog("ReceiptPanel.saveReceiptToPdf", "pdf export success", "C",
                        "{\"pageWidthPts\":" + pageWidthPts + ",\"pageHeightPts\":" + pageHeightPts + "}");
                // #endregion
            } catch (Exception e) {
                // #region agent log
                agentLog("ReceiptPanel.saveReceiptToPdf", "pdf export failed", "C",
                        "{\"error\":\"" + String.valueOf(e.getMessage()).replace("\"", "'")
                                + "\",\"type\":\"" + e.getClass().getSimpleName() + "\"}");
                // #endregion
                e.printStackTrace();
                throw new PrinterException("Failed to write PDF: " + e.getMessage());
            }
        } finally {
            receiptBody.setPreferredSize(oldPref);
            receiptBody.setSize(oldSize);
            receiptBody.revalidate();
            receiptBody.doLayout();
        }
    }

    private float computeFontScaleFactor(float targetWidthPts, float dpi, int basePx) {
        // Convert target width in points to pixels at the given dpi
        if (basePx <= 0) return 1.0f;
        float pixels = targetWidthPts * (dpi / 72f);
        float factor = pixels / (float) basePx;
        // keep factor within reasonable bounds
        return Math.max(0.1f, Math.min(5.0f, factor));
    }

    private void scaleComponentFonts(Component comp, float factor, Map<Component, Font> backup) {
        if (comp == null || backup == null) return;
        if (comp instanceof JComponent) {
            Font f = comp.getFont();
            if (f != null) {
                // only record original font once
                if (!backup.containsKey(comp)) backup.put(comp, f);
                float newSize = Math.max(1f, f.getSize2D() * factor);
                comp.setFont(f.deriveFont(newSize));
            }
        }
        if (comp instanceof Container) {
            for (Component c : ((Container) comp).getComponents()) {
                scaleComponentFonts(c, factor, backup);
            }
        }
    }

    private void restoreComponentFonts(Map<Component, Font> backup) {
        if (backup == null || backup.isEmpty()) return;
        for (Map.Entry<Component, Font> e : backup.entrySet()) {
            Component c = e.getKey();
            Font f = e.getValue();
            if (c != null && f != null) {
                c.setFont(f);
                if (c instanceof JComponent) ((JComponent) c).revalidate();
            }
        }
        backup.clear();
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>");
    }

    // PDF printing is handled via direct PDFBox export; no platform-specific PDF print service needed.

    private int printReceiptPage(Graphics graphics, PageFormat pageFormat, int pageIndex) {
        if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

        // Ensure layout is up-to-date
        receiptBody.doLayout();
        Dimension pref = receiptBody.getPreferredSize();

        // compute available area on the page (in points ~= pixels at 72dpi)
        double imageableW = pageFormat.getImageableWidth();
        double imageableH = pageFormat.getImageableHeight();

        // Layout receiptBody at the target width (imageable width) so contents wrap appropriately
        int targetW = Math.max((int) Math.round(imageableW), Math.max(1, pref.width));
        Dimension oldSize = receiptBody.getSize();
        try {
            // give a generous height so components can compute their preferred heights
            receiptBody.setSize(targetW, 10000);
            receiptBody.doLayout();
            Dimension laidOut = receiptBody.getPreferredSize();

            // Render receiptBody into an image (no font mutation) so we can scale it onto the page
            BufferedImage img = new BufferedImage(Math.max(1, laidOut.width), Math.max(1, laidOut.height), BufferedImage.TYPE_INT_RGB);
            Graphics2D ig = img.createGraphics();
            ig.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ig.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            ig.setColor(receiptBody.getBackground());
            ig.fillRect(0, 0, img.getWidth(), img.getHeight());
            receiptBody.print(ig);
            ig.dispose();

            Graphics2D g2 = (Graphics2D) graphics;
            double scale = Math.min(imageableW / img.getWidth(), imageableH / img.getHeight());

            double tx = pageFormat.getImageableX() + (imageableW - img.getWidth() * scale) / 2.0;
            double ty = pageFormat.getImageableY() + (imageableH - img.getHeight() * scale) / 2.0;

            java.awt.geom.AffineTransform old = g2.getTransform();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.translate(tx, ty);
            g2.scale(scale, scale);
            g2.drawImage(img, 0, 0, null);
            g2.setTransform(old);
            // no component font mutation performed here
        } finally {
            // restore original size/layout
            receiptBody.setSize(oldSize);
            receiptBody.doLayout();
        }
        return Printable.PAGE_EXISTS;
    }
}