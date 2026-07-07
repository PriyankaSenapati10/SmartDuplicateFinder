package core;

import model.FileRecord;

import java.io.File;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * FileScanner recursively walks through a folder (and all its subfolders)
 * and creates a FileRecord object for every file it finds.
 *
 * This is the entry point of the whole pipeline - everything else
 * (hashing, duplicate detection, search, etc.) works on the list
 * of FileRecords this class produces.
 */
public class FileScanner {

    /**
     * Public method - call this with the folder path you want to scan.
     * Returns a list of FileRecord objects for every file found
     * inside that folder and all its subfolders.
     */
    public List<FileRecord> scanFolder(String folderPath) {
        List<FileRecord> results = new ArrayList<>();
        File rootFolder = new File(folderPath);

        if (!rootFolder.exists()) {
            System.out.println("Error: Folder does not exist - " + folderPath);
            return results;
        }

        if (!rootFolder.isDirectory()) {
            System.out.println("Error: Path is not a folder - " + folderPath);
            return results;
        }

        // Start the recursive scan
        scanRecursive(rootFolder, results);

        return results;
    }

    /**
     * Private helper method - does the actual recursive work.
     * Looks at everything inside "folder":
     *   - if it's a file -> create a FileRecord, add to results
     *   - if it's a subfolder -> call this method again on that subfolder
     */
    private void scanRecursive(File folder, List<FileRecord> results) {
        File[] items = folder.listFiles();

        // listFiles() can return null if the folder is empty,
        // or if Java doesn't have permission to read it
        if (items == null) {
            return;
        }

        for (File item : items) {
            if (item.isDirectory()) {
                // Skip the DuplicateReview folder - it holds files we've already
                // moved out for review, and re-scanning it would treat them as
                // duplicates all over again on the next scan.
                if (item.getName().equals("DuplicateReview")) {
                    continue;
                }
                // It's a subfolder - go inside it (this is the recursion)
                scanRecursive(item, results);
            } else if (item.isFile()) {
                // It's a real file - build a FileRecord for it
                String filePath = item.getAbsolutePath();
                String fileName = item.getName();
                long fileSize = item.length();

                // Convert the file's last-modified timestamp (milliseconds since 1970)
                // into a LocalDateTime, so it matches what FileRecord expects
                LocalDateTime lastModified = LocalDateTime.ofInstant(
                        java.time.Instant.ofEpochMilli(item.lastModified()),
                        ZoneId.systemDefault()
                );

                FileRecord record = new FileRecord(filePath, fileName, fileSize, lastModified);
                results.add(record);
            }
            // Note: we skip anything that's neither a file nor directory
            // (e.g., broken symlinks) - isFile() and isDirectory() will both be false for those
        }
    }
}