package SwingUI;

import core.DuplicateFinder;
import core.FileOrganizer;
import core.FileScanner;
import core.ReviewFolderManager;
import datastructure.MyBST;
import datastructure.MyStack;
import model.FileRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

/**
 * MainWindow is the root JFrame of the application.
 * It owns all shared state (scanned files, BST index, ReviewFolderManager,
 * undo stack) and passes references down to each panel that needs them.
 *
 * Layout:
 *   TOP    - folder path bar (text field + Scan button; user types/pastes path directly)
 *   CENTER - JTabbedPane with DuplicatePanel, SearchPanel, DateRangePanel
 *   BOTTOM - ActionPanel (Undo button + status label)
 */
public class MainWindow extends JFrame {

    // ── Shared state (all panels read from these) ────────────────────────────
    private List<FileRecord> scannedFiles;
    private List<List<FileRecord>> duplicateGroups;
    private MyBST<LocalDateTime, FileRecord> dateIndex;
    private ReviewFolderManager reviewManager;
    private MyStack<String[]> undoStack; // each entry = {filePath, originalPath}

    // ── Top bar components ───────────────────────────────────────────────────
    private JTextField folderPathField;
    private JButton scanButton;

    // ── Panels ───────────────────────────────────────────────────────────────
    private DuplicatePanel duplicatePanel;
    private SearchPanel searchPanel;
    private DateRangePanel dateRangePanel;
    private ActionPanel actionPanel;

    // ── Status label (shared across all panels) ──────────────────────────────
    private JLabel statusLabel;

    public MainWindow() {
        super("Smart Duplicate File Finder");
        undoStack = new MyStack<>();
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null); // center on screen

        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setBorder(new EmptyBorder(10, 10, 10, 10));

        folderPathField = new JTextField();
        folderPathField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        folderPathField.setToolTipText("Type or paste the full folder path you want to scan");

        scanButton = new JButton("Scan");
        scanButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        scanButton.setBackground(new Color(70, 130, 180));
        scanButton.setForeground(Color.WHITE);
        scanButton.setOpaque(true);
        scanButton.addActionListener(e -> onScan());

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonGroup.add(scanButton);

        topBar.add(new JLabel("Folder: "), BorderLayout.WEST);
        topBar.add(folderPathField, BorderLayout.CENTER);
        topBar.add(buttonGroup, BorderLayout.EAST);

        // ── Panels ───────────────────────────────────────────────────────────
        duplicatePanel  = new DuplicatePanel(this);
        searchPanel     = new SearchPanel(this);
        dateRangePanel  = new DateRangePanel(this);
        actionPanel     = new ActionPanel(this);

        // ── Tabbed pane ──────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Duplicates",   new ImageIcon(), duplicatePanel,  "Find and review duplicate files");
        tabs.addTab("Search",       new ImageIcon(), searchPanel,     "Search files by name");
        tabs.addTab("Date Filter",  new ImageIcon(), dateRangePanel,  "Filter files by date range");

        // ── Status bar ───────────────────────────────────────────────────────
        statusLabel = new JLabel("Ready. Enter a folder path and click Scan.");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setBorder(new EmptyBorder(4, 10, 6, 10));

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.add(actionPanel, BorderLayout.CENTER);
        bottomBar.add(statusLabel, BorderLayout.SOUTH);

        // ── Assemble ─────────────────────────────────────────────────────────
        setLayout(new BorderLayout());
        add(topBar,   BorderLayout.NORTH);
        add(tabs,     BorderLayout.CENTER);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // ── Event: Scan button ───────────────────────────────────────────────────
    private void onScan() {
        String folderPath = folderPathField.getText().trim();

        if (folderPath.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a folder path first.",
                "No folder entered",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            JOptionPane.showMessageDialog(this,
                "The path you entered does not exist or is not a folder.",
                "Invalid folder",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Run scan on background thread so UI doesn't freeze
        scanButton.setEnabled(false);
        setStatus("Scanning... please wait.");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                // Scan all files
                FileScanner scanner = new FileScanner();
                scannedFiles = scanner.scanFolder(folderPath);

                // Find duplicates
                DuplicateFinder finder = new DuplicateFinder();
                duplicateGroups = finder.findDuplicates(folderPath);

                // Build date index
                FileOrganizer organizer = new FileOrganizer();
                dateIndex = organizer.buildDateIndex(scannedFiles);

                // Set up review manager
                reviewManager = new ReviewFolderManager(folderPath);

                // Clear undo stack on new scan
                undoStack = new MyStack<>();

                return null;
            }

            @Override
            protected void done() {
                scanButton.setEnabled(true);

                int fileCount = scannedFiles != null ? scannedFiles.size() : 0;
                int groupCount = duplicateGroups != null ? duplicateGroups.size() : 0;

                setStatus("Scan complete. Found " + fileCount + " files, " + groupCount + " duplicate group(s).");

                // Tell each panel to refresh with new data
                duplicatePanel.onScanComplete(duplicateGroups);
                searchPanel.onScanComplete(scannedFiles);
                dateRangePanel.onScanComplete(dateIndex);
                actionPanel.onScanComplete();
            }
        };

        worker.execute();
    }

    // ── Getters used by child panels ─────────────────────────────────────────
    public List<FileRecord> getScannedFiles()               { return scannedFiles; }
    public List<List<FileRecord>> getDuplicateGroups()      { return duplicateGroups; }
    public MyBST<LocalDateTime, FileRecord> getDateIndex()  { return dateIndex; }
    public ReviewFolderManager getReviewManager()           { return reviewManager; }
    public MyStack<String[]> getUndoStack()                 { return undoStack; }
    public ActionPanel getActionPanel()                     { return actionPanel; }

    // ── Status bar helper ────────────────────────────────────────────────────
    public void setStatus(String message) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(message));
    }

    // ── Entry point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainWindow().setVisible(true);
        });
    }
}