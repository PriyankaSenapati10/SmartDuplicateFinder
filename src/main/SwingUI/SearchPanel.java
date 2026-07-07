package SwingUI;

import model.FileRecord;
import datastructure.MyTrie;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class SearchPanel extends JPanel {

    private MainWindow mainWindow;

    private MyTrie trie;
    private List<FileRecord> scannedFiles;

    private JTextField prefixField;
    private JButton searchButton;

    private DefaultListModel<String> resultsListModel;
    private JList<String> resultsList;

    private JLabel infoLabel;

    public SearchPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // TOP: prefix input + search button
        JPanel topPanel = new JPanel(new BorderLayout(6, 0));
        prefixField = new JTextField();
        prefixField.setToolTipText("Type a filename prefix to search");
        prefixField.addActionListener(this::onSearch); // Enter key triggers search

        searchButton = new JButton("Search");
        searchButton.addActionListener(this::onSearch);

        topPanel.add(new JLabel("Prefix: "), BorderLayout.WEST);
        topPanel.add(prefixField, BorderLayout.CENTER);
        topPanel.add(searchButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // CENTER: results list
        resultsListModel = new DefaultListModel<>();
        resultsList = new JList<>(resultsListModel);
        JScrollPane resultsScroll = new JScrollPane(resultsList);
        resultsScroll.setBorder(BorderFactory.createTitledBorder("Matching Files"));
        add(resultsScroll, BorderLayout.CENTER);

        // BOTTOM: info label
        infoLabel = new JLabel("Scan a folder to enable search.");
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.ITALIC));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(infoLabel, BorderLayout.SOUTH);

        setSearchEnabled(false);
    }

    public void onScanComplete(List<FileRecord> scannedFiles) {
        this.scannedFiles = scannedFiles;
        resultsListModel.clear();
        prefixField.setText("");

        trie = new MyTrie();
        if (scannedFiles != null) {
            for (FileRecord fr : scannedFiles) {
                trie.insert(fr.getFileName());
            }
        }

        setSearchEnabled(true);
        int count = scannedFiles != null ? scannedFiles.size() : 0;
        infoLabel.setText(count + " file name(s) indexed. Enter a prefix and click Search.");
    }

    private void onSearch(ActionEvent e) {
        if (trie == null) return;

        String prefix = prefixField.getText().trim();
        if (prefix.isEmpty()) {
            infoLabel.setText("Please enter a prefix to search.");
            return;
        }

        List<String> matches = trie.searchByPrefix(prefix);
        resultsListModel.clear();

        if (matches == null || matches.isEmpty()) {
            infoLabel.setText("No files found matching \"" + prefix + "\".");
            return;
        }

        for (String match : matches) {
            resultsListModel.addElement(match);
        }
        infoLabel.setText(matches.size() + " match(es) found for \"" + prefix + "\".");
    }

    private void setSearchEnabled(boolean enabled) {
        prefixField.setEnabled(enabled);
        searchButton.setEnabled(enabled);
    }
}