package SwingUI;

import model.FileRecord;
import datastructure.MyBST;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class DateRangePanel extends JPanel {

    private MainWindow mainWindow;

    private MyBST<LocalDateTime, FileRecord> dateIndex;

    private JSpinner fromSpinner;
    private JSpinner toSpinner;
    private JButton searchButton;

    private DefaultTableModel tableModel;
    private JTable resultsTable;

    private JLabel infoLabel;

    public DateRangePanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // TOP: from/to date pickers + search button
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));

        fromSpinner = new JSpinner(new SpinnerDateModel());
        fromSpinner.setEditor(new JSpinner.DateEditor(fromSpinner, "yyyy-MM-dd"));

        toSpinner = new JSpinner(new SpinnerDateModel());
        toSpinner.setEditor(new JSpinner.DateEditor(toSpinner, "yyyy-MM-dd"));

        searchButton = new JButton("Search");
        searchButton.addActionListener(this::onSearch);

        topPanel.add(new JLabel("From:"));
        topPanel.add(fromSpinner);
        topPanel.add(new JLabel("To:"));
        topPanel.add(toSpinner);
        topPanel.add(searchButton);

        add(topPanel, BorderLayout.NORTH);

        // CENTER: results table
        tableModel = new DefaultTableModel(new Object[]{"Name", "Path", "Last Modified"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        resultsTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Files in Date Range"));
        add(tableScroll, BorderLayout.CENTER);

        // BOTTOM: info label
        infoLabel = new JLabel("Scan a folder to enable date filtering.");
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.ITALIC));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(infoLabel, BorderLayout.SOUTH);

        setSearchEnabled(false);
    }

    public void onScanComplete(MyBST<LocalDateTime, FileRecord> dateIndex) {
        this.dateIndex = dateIndex;
        tableModel.setRowCount(0);
        setSearchEnabled(true);
        infoLabel.setText("Pick a from/to date and click Search.");
    }

    private void onSearch(ActionEvent e) {
        if (dateIndex == null) return;

        Date fromDate = (Date) fromSpinner.getValue();
        Date toDate = (Date) toSpinner.getValue();

        LocalDateTime from = fromDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .toLocalDate()
                .atStartOfDay();

        LocalDateTime to = toDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .toLocalDate()
                .atTime(23, 59, 59);

        if (from.isAfter(to)) {
            infoLabel.setText("\"From\" date must be on or before \"To\" date.");
            return;
        }

        List<FileRecord> matches = dateIndex.rangeSearch(from, to);
        tableModel.setRowCount(0);

        if (matches == null || matches.isEmpty()) {
            infoLabel.setText("No files found in that date range.");
            return;
        }

        for (FileRecord fr : matches) {
            tableModel.addRow(new Object[]{
                    fr.getFileName(),
                    fr.getFilePath(),
                    fr.getLastModified().toLocalDate().toString()
            });
        }
        infoLabel.setText(matches.size() + " file(s) found between " + from.toLocalDate() + " and " + to.toLocalDate() + ".");
    }

    private void setSearchEnabled(boolean enabled) {
        fromSpinner.setEnabled(enabled);
        toSpinner.setEnabled(enabled);
        searchButton.setEnabled(enabled);
    }
}