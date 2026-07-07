package core;

import datastructure.MyBST;
import model.FileRecord;

import java.time.LocalDateTime;
import java.util.List;

/**
 * FileOrganizer does NOT physically move files into date folders.
 * Instead, it builds a MyBST index keyed by lastModified date, so
 * the app can answer date-range queries (e.g. "show me files
 * modified between March and May") for display in the UI -
 * without disturbing the user's actual folder structure.
 *
 * This matches the project's safety philosophy: the app should not
 * rearrange the user's files any more than strictly necessary.
 * Duplicates get moved to DuplicateReview (with user consent built
 * into the UI flow); everything else stays exactly where it is.
 */
public class FileOrganizer {

    /**
     * Builds a MyBST indexed by lastModified date from the given files.
     * Used for date-range queries later (e.g. by DateRangePanel in the UI).
     *
     * Note: duplicate dates are fine - MyBST allows duplicate keys
     * (goes right instead of being lost).
     */
    public MyBST<LocalDateTime, FileRecord> buildDateIndex(List<FileRecord> files) {
        MyBST<LocalDateTime, FileRecord> bst = new MyBST<>();

        for (FileRecord file : files) {
            bst.insert(file.getLastModified(), file);
        }

        return bst;
    }
}