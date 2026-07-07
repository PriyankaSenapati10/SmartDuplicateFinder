package SwingUI;

import model.FileRecord;
import core.ReviewFolderManager;
import datastructure.MyStack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.time.LocalDateTime;

public class ActionPanel extends JPanel {

    private MainWindow mainWindow;
    private JButton undoButton;

    public ActionPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));

        undoButton = new JButton("Undo Last Move");
        undoButton.addActionListener(this::onUndo);
        undoButton.setEnabled(false);

        add(undoButton);
    }

    public void onScanComplete() {
        refreshUndoButtonState();
    }

    private void onUndo(ActionEvent e) {
        MyStack<String[]> undoStack = mainWindow.getUndoStack();
        ReviewFolderManager reviewManager = mainWindow.getReviewManager();

        if (undoStack == null || undoStack.isEmpty() || reviewManager == null) {
            refreshUndoButtonState();
            return;
        }

        String[] entry = undoStack.pop();
        String movedFilePath = entry[0];
        String originalPath = entry[1];

        // Reconstruct a minimal FileRecord pointing at the file's current
        // (moved) location - restoreFromReview only reads/writes filePath,
        // so size and lastModified here are placeholders and don't matter.
        String fileName = new File(movedFilePath).getName();
        FileRecord placeholder = new FileRecord(movedFilePath, fileName, 0L, LocalDateTime.now());

        boolean success = reviewManager.restoreFromReview(placeholder, originalPath);

        if (success) {
            mainWindow.setStatus("Restored \"" + fileName + "\" to its original location.");
        } else {
            mainWindow.setStatus("Failed to restore \"" + fileName + "\". It may have been moved or deleted manually.");
        }

        refreshUndoButtonState();
    }

    public void refreshUndoButtonState() {
        MyStack<String[]> undoStack = mainWindow.getUndoStack();
        undoButton.setEnabled(undoStack != null && !undoStack.isEmpty());
    }
}