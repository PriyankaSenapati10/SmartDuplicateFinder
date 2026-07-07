package model;

import java.time.LocalDateTime;

/**
 * FileRecord represents a single file that has been scanned.
 * It is a plain data container - no logic here, just fields + getters/setters.
 * Other classes (FileScanner, DuplicateFinder, MyHashMap, etc.) will create
 * and use objects of this class.
 */
public class FileRecord {

    // Full path to the file on disk (e.g., "D:\Downloads\photo.jpg")
    private String filePath;

    // Just the file name, without the full path (e.g., "photo.jpg")
    private String fileName;

    // Size of the file in bytes
    private long fileSize;

    // Last modified date/time of the file
    private LocalDateTime lastModified;

    // SHA-256 content hash - left empty when first scanned, filled in later by HashUtil
    private String contentHash;

    // Constructor - called when FileScanner finds a new file
    public FileRecord(String filePath, String fileName, long fileSize, LocalDateTime lastModified) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.lastModified = lastModified;
        this.contentHash = null; // not computed yet at scan time
    }

    // ---------- Getters ----------

    public String getFilePath() {
        return filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public String getContentHash() {
        return contentHash;
    }

    // ---------- Setters ----------

    // Used when we move a file (e.g., to DuplicateReview folder) and need to update its path
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    // Used by HashUtil after computing the SHA-256 hash for this file
    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    // ---------- Helper: a clean, readable string for printing/debugging ----------
    @Override
    public String toString() {
        return "FileRecord{" +
                "fileName='" + fileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize + " bytes" +
                ", lastModified=" + lastModified +
                ", contentHash='" + contentHash + '\'' +
                '}';
    }
}