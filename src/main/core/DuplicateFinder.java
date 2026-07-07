package core;

import datastructure.MyHashMap;
import datastructure.MyMinHeap;
import model.FileRecord;

import java.util.ArrayList;
import java.util.List;

public class DuplicateFinder {

    private final FileScanner fileScanner;

    public DuplicateFinder() {
        this.fileScanner = new FileScanner();
    }

    public List<List<FileRecord>> findDuplicates(String folderPath) {

        List<FileRecord> allFiles = fileScanner.scanFolder(folderPath);

        MyHashMap<String, List<FileRecord>> hashGroups = new MyHashMap<>();

        for (FileRecord file : allFiles) {
            String hash = HashUtil.computeFileHash(file.getFilePath());

            if (hash == null) {
                continue;
            }

            file.setContentHash(hash);

            List<FileRecord> group = hashGroups.get(hash);
            if (group == null) {
                group = new ArrayList<>();
                hashGroups.put(hash, group);
            }
            group.add(file);
        }

        List<List<FileRecord>> duplicateGroups = new ArrayList<>();

        for (String hash : hashGroups.getAllKeys()) {
            List<FileRecord> group = hashGroups.get(hash);
            if (group.size() >= 2) {
                duplicateGroups.add(group);
            }
        }

        return duplicateGroups;
    }

    public long calculateWastedSpace(List<FileRecord> duplicateGroup) {
        if (duplicateGroup.isEmpty()) {
            return 0;
        }
        long fileSize = duplicateGroup.get(0).getFileSize();
        int extraCopies = duplicateGroup.size() - 1;
        return fileSize * extraCopies;
    }

    public List<List<FileRecord>> getDuplicatesRankedByWaste(String folderPath) {

        List<List<FileRecord>> duplicateGroups = findDuplicates(folderPath);

        MyMinHeap<DuplicateGroupEntry> heap = new MyMinHeap<>();
        for (List<FileRecord> group : duplicateGroups) {
            long wastedSpace = calculateWastedSpace(group);
            heap.insert(new DuplicateGroupEntry(group, wastedSpace));
        }

        List<List<FileRecord>> rankedGroups = new ArrayList<>();
        while (!heap.isEmpty()) {
            DuplicateGroupEntry entry = heap.extractMin();
            rankedGroups.add(entry.group);
        }

        return rankedGroups;
    }

    private static class DuplicateGroupEntry implements Comparable<DuplicateGroupEntry> {
        List<FileRecord> group;
        long wastedSpace;

        DuplicateGroupEntry(List<FileRecord> group, long wastedSpace) {
            this.group = group;
            this.wastedSpace = wastedSpace;
        }

        @Override
        public int compareTo(DuplicateGroupEntry other) {
            return Long.compare(other.wastedSpace, this.wastedSpace);
        }
    }
}