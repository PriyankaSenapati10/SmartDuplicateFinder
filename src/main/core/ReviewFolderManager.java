package core;

import model.FileRecord;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * ReviewFolderManager handles moving duplicate files into a separate
 * "DuplicateReview" folder, instead of deleting them directly.
 *
 * The app never deletes anything on its own. It just moves redundant
 * duplicate copies into one place, so the user can look through them
 * and delete manually whenever they're confident.
 */
public class ReviewFolderManager {

    private final String reviewFolderPath;

    public ReviewFolderManager(String scannedFolderPath) {
        this.reviewFolderPath = scannedFolderPath + File.separator + "DuplicateReview";
        ensureReviewFolderExists();
    }

    private void ensureReviewFolderExists() {
        File folder = new File(reviewFolderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public String getReviewFolderPath() {
        return reviewFolderPath;
    }

    /**
     * Moves (cuts) a file into the DuplicateReview folder.
     * Returns the file's ORIGINAL path, remembered for undo later.
     */
    public String moveToReview(FileRecord file) {
        String originalPath = file.getFilePath();

        try {
            Path source = Paths.get(originalPath);
            Path destination = buildSafeDestinationPath(file.getFileName());

            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);

            file.setFilePath(destination.toString());

            return originalPath;

        } catch (IOException e) {
            System.out.println("Error moving file to review folder: " + originalPath + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * Moves a file back from DuplicateReview to its original location.
     * Used for "Undo".
     */
    public boolean restoreFromReview(FileRecord file, String originalPath) {
        try {
            Path source = Paths.get(file.getFilePath());
            Path destination = Paths.get(originalPath);

            Files.createDirectories(destination.getParent());
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);

            file.setFilePath(originalPath);
            return true;

        } catch (IOException e) {
            System.out.println("Error restoring file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Total bytes currently sitting in DuplicateReview = potential space savings.
     */
    public long getReviewFolderSize() {
        File folder = new File(reviewFolderPath);
        File[] files = folder.listFiles();

        if (files == null) {
            return 0;
        }

        long totalSize = 0;
        for (File file : files) {
            if (file.isFile()) {
                totalSize += file.length();
            }
        }
        return totalSize;
    }

    public int getReviewFolderFileCount() {
        File folder = new File(reviewFolderPath);
        File[] files = folder.listFiles();
        return (files == null) ? 0 : files.length;
    }

    /**
     * Builds a destination path inside DuplicateReview, avoiding
     * filename collisions by appending _1, _2, etc.
     */
    private Path buildSafeDestinationPath(String fileName) {
        Path destination = Paths.get(reviewFolderPath, fileName);

        if (!Files.exists(destination)) {
            return destination;
        }

        String nameWithoutExtension = fileName;
        String extension = "";

        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            nameWithoutExtension = fileName.substring(0, dotIndex);
            extension = fileName.substring(dotIndex);
        }

        int counter = 1;
        Path newDestination;
        do {
            String newFileName = nameWithoutExtension + "_" + counter + extension;
            newDestination = Paths.get(reviewFolderPath, newFileName);
            counter++;
        } while (Files.exists(newDestination));

        return newDestination;
    }
}