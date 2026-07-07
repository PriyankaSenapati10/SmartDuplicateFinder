package SwingUI;

import model.FileRecord;
import core.ReviewFolderManager;
import datastructure.MyStack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class DuplicatePanel extends JPanel {

    private MainWindow mainWindow;

    private List<List<FileRecord>> duplicateGroups;

    private DefaultListModel<String> groupListModel;
    private JList<String> groupList;

    private DefaultTableModel tableModel;
    private JTable filesTable;

    // Parallel lists: each row in filesTable corresponds to one entry here.
    // rowFileRecords.get(i) / rowGroupIndex.get(i) describe table row i.
    private List<FileRecord> rowFileRecords;
    private List<Integer> rowGroupIndex;

    private JButton moveButton;

    public DuplicatePanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        rowFileRecords = new ArrayList<>();
        rowGroupIndex = new ArrayList<>();

        // LEFT: group list (overview only - clicking a group highlights its rows on the right)
        groupListModel = new DefaultListModel<>();
        groupList = new JList<>(groupListModel);
        groupList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        groupList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onGroupSelected();
            }
        });
        JScrollPane leftScroll = new JScrollPane(groupList);
        leftScroll.setBorder(BorderFactory.createTitledBorder("Duplicate Groups"));
        leftScroll.setPreferredSize(new Dimension(280, 0));

        // RIGHT: combined files table (every duplicate file from every group)
        tableModel = new DefaultTableModel(new Object[]{"Name", "Path", "Size (KB)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        filesTable = new JTable(tableModel);
        filesTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        filesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                moveButton.setEnabled(filesTable.getSelectedRowCount() > 0);
            }
        });
        JScrollPane rightScroll = new JScrollPane(filesTable);
        rightScroll.setBorder(BorderFactory.createTitledBorder("All Duplicate Files (Ctrl/Shift-click to select multiple)"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftScroll, rightScroll);
        splitPane.setResizeWeight(0.3);
        add(splitPane, BorderLayout.CENTER);

        // BOTTOM: move button
        moveButton = new JButton("Move Selected to Review");
        moveButton.setEnabled(false);
        moveButton.addActionListener(this::onMoveSelected);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(moveButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void onScanComplete(List<List<FileRecord>> duplicateGroups) {
        this.duplicateGroups = duplicateGroups;
        groupListModel.clear();
        tableModel.setRowCount(0);
        rowFileRecords.clear();
        rowGroupIndex.clear();
        moveButton.setEnabled(false);

        for (int i = 0; i < duplicateGroups.size(); i++) {
            List<FileRecord> group = duplicateGroups.get(i);
            groupListModel.addElement(buildGroupLabel(i, group));

            // Only files at index 1..end are movable duplicates (index 0 is kept).
            // These are the rows shown in the combined table.
            for (int j = 1; j < group.size(); j++) {
                FileRecord fr = group.get(j);
                addTableRow(fr, i);
            }
        }
    }

    private String buildGroupLabel(int groupIndex, List<FileRecord> group) {
        long wastedBytes = 0;
        if (group.size() > 1) {
            wastedBytes = group.get(0).getFileSize() * (group.size() - 1);
        }
        double wastedMB = wastedBytes / (1024.0 * 1024.0);
        return String.format("Group %d - %d file%s - %.2fMB wasted",
                groupIndex + 1, group.size(), group.size() == 1 ? "" : "s", wastedMB);
    }

    private void addTableRow(FileRecord fr, int groupIndex) {
        double sizeKB = fr.getFileSize() / 1024.0;
        tableModel.addRow(new Object[]{
                fr.getFileName(),
                fr.getFilePath(),
                String.format("%.1f", sizeKB)
        });
        rowFileRecords.add(fr);
        rowGroupIndex.add(groupIndex);
    }

    // Convenience only: clicking a group in the left list highlights that group's
    // rows in the combined table on the right. Selecting is NOT required to move files.
    private void onGroupSelected() {
        int index = groupList.getSelectedIndex();
        if (index < 0) return;

        filesTable.clearSelection();
        int firstRow = -1;
        for (int row = 0; row < rowGroupIndex.size(); row++) {
            if (rowGroupIndex.get(row) == index) {
                filesTable.addRowSelectionInterval(row, row);
                if (firstRow == -1) firstRow = row;
            }
        }
        if (firstRow != -1) {
            filesTable.scrollRectToVisible(filesTable.getCellRect(firstRow, 0, true));
        }
    }

    private void onMoveSelected(ActionEvent e) {
        int[] selectedRows = filesTable.getSelectedRows();
        if (selectedRows.length == 0 || duplicateGroups == null) return;

        ReviewFolderManager reviewManager = mainWindow.getReviewManager();
        MyStack<String[]> undoStack = mainWindow.getUndoStack();

        // Sort descending so we can safely remove rows/list entries without
        // shifting the indices of rows we haven't processed yet.
        Integer[] sortedRows = new Integer[selectedRows.length];
        for (int i = 0; i < selectedRows.length; i++) sortedRows[i] = selectedRows[i];
        java.util.Arrays.sort(sortedRows, java.util.Collections.reverseOrder());

        java.util.Set<Integer> changedGroups = new java.util.TreeSet<>();
        int movedCount = 0;

        for (int row : sortedRows) {
            FileRecord file = rowFileRecords.get(row);
            int groupIndex = rowGroupIndex.get(row);

            try {
                String originalPath = reviewManager.moveToReview(file);
                String movedPath = file.getFilePath();
                undoStack.push(new String[]{movedPath, originalPath});
                movedCount++;

                // Remove this file from its group's underlying list
                duplicateGroups.get(groupIndex).remove(file);
                changedGroups.add(groupIndex);

                // Remove the row from the table and the parallel tracking lists
                tableModel.removeRow(row);
                rowFileRecords.remove(row);
                rowGroupIndex.remove(row);
            } catch (Exception ex) {
                mainWindow.setStatus("Error moving " + file.getFileName() + ": " + ex.getMessage());
            }
        }

        mainWindow.setStatus("Moved " + movedCount + " file(s) to DuplicateReview.");

        // Let ActionPanel know the undo stack now has entries, so its
        // Undo button enables immediately instead of waiting for the next scan.
        mainWindow.getActionPanel().refreshUndoButtonState();

        // Refresh labels for every group that lost a file
        for (int groupIndex : changedGroups) {
            groupListModel.set(groupIndex, buildGroupLabel(groupIndex, duplicateGroups.get(groupIndex)));
        }

        moveButton.setEnabled(filesTable.getSelectedRowCount() > 0);
    }
}