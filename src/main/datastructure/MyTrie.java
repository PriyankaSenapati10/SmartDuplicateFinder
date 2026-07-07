package datastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MyTrie is a custom Trie (prefix tree) implementation.
 *
 * A Trie stores strings character by character in a tree structure,
 * which makes PREFIX SEARCH very fast - much faster than checking
 * every filename one by one (linear scan).
 *
 * For this project, we use it to store every filename found during
 * a scan, so the user can type a few letters and instantly see
 * every file whose name starts with that text.
 */
public class MyTrie {

    /**
     * A single node in the Trie.
     * Each node holds links to its children (one per next character),
     * and a flag marking whether a complete word ends at this node.
     *
     * We also store the FULL original word at the end node, so that
     * after a case-insensitive search, we can return the filename
     * exactly as it was originally typed/named.
     */
    private static class TrieNode {
        Map<Character, TrieNode> children;
        boolean isEndOfWord;
        String fullWord; // only set when isEndOfWord == true

        TrieNode() {
            children = new HashMap<>();
            isEndOfWord = false;
            fullWord = null;
        }
    }

    private TrieNode root;

    public MyTrie() {
        root = new TrieNode();
    }

    /**
     * Inserts a filename into the Trie.
     * Matching is done in lowercase, so search is case-insensitive
     * (e.g., searching "intro" will match "Introduction.pdf" too).
     */
    public void insert(String word) {
        TrieNode current = root;
        String lowerWord = word.toLowerCase();

        for (char ch : lowerWord.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }

        current.isEndOfWord = true;
        current.fullWord = word; // store the original (non-lowercased) version
    }

    /**
     * Returns true if any inserted filename starts with the given prefix.
     */
    public boolean startsWith(String prefix) {
        return findNode(prefix.toLowerCase()) != null;
    }

    /**
     * Returns a list of all filenames that start with the given prefix.
     * Returns an empty list if no matches are found.
     */
    public List<String> searchByPrefix(String prefix) {
        List<String> results = new ArrayList<>();
        TrieNode prefixNode = findNode(prefix.toLowerCase());

        if (prefixNode == null) {
            return results; // no filenames start with this prefix
        }

        collectWords(prefixNode, results);
        return results;
    }

    /**
     * Helper - walks down the Trie following the given string,
     * one character at a time. Returns the node at the end of
     * that path, or null if the path doesn't exist.
     */
    private TrieNode findNode(String text) {
        TrieNode current = root;

        for (char ch : text.toCharArray()) {
            TrieNode next = current.children.get(ch);
            if (next == null) {
                return null; // path doesn't exist - no matches possible
            }
            current = next;
        }

        return current;
    }

    /**
     * Helper - recursively explores every path below the given node,
     * collecting every complete word (filename) found along the way.
     */
    private void collectWords(TrieNode node, List<String> results) {
        if (node.isEndOfWord) {
            results.add(node.fullWord);
        }

        for (TrieNode child : node.children.values()) {
            collectWords(child, results);
        }
    }
}
