package com.supermarket.ui;

import com.supermarket.dao.HistoryDAO;
import com.supermarket.model.HistoryRecord;
import com.supermarket.util.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryPanel extends JPanel {  

    private final HistoryDAO historyDAO = new HistoryDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField();

    public HistoryPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        searchField.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER_GRAY));
        searchRow.add(new JLabel("\uD83D\uDD0D Search"), BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> loadData(searchField.getText().trim()));
        searchField.addActionListener(e -> loadData(searchField.getText().trim()));
        searchRow.add(searchBtn, BorderLayout.EAST);
        center.add(searchRow);
        center.add(Box.createVerticalStrut(12));

        String[] cols = {"Product ID", "Product Price", "Product Qty", "Time"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UIConstants.FONT_BOLD);
        table.setFont(UIConstants.FONT_BODY);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.GREEN));
        center.add(scroll);

        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titleLabel = new JLabel("History");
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

    public void refresh() {
        loadData("");
    }

    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        List<HistoryRecord> list = keyword.isEmpty() ? historyDAO.getAllHistory() : historyDAO.searchHistory(keyword);
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("h:mma");
        for (HistoryRecord r : list) {
            tableModel.addRow(new Object[]{
                    r.getProductId(),
                    String.format("%.2f$", r.getPrice()),
                    r.getQty(),
                    r.getTime().format(tf)
            });
        }
    }
}
