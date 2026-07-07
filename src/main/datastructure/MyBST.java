package datastructure;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Node;

/**
 * MyBST is a custom Binary Search Tree implementation.
 *
 * A BST keeps keys in sorted order, which makes RANGE QUERIES
 * (e.g., "find everything between date X and date Y") efficient -
 * we don't need to check every single item, only the ones that
 * could possibly fall within the range.
 *
 * This is generic: K is the key type (e.g., a date, or a file size),
 * V is the value type (e.g., a FileRecord).
 * K must be Comparable so the tree knows how to order keys.
 *
 * For this project, we will use this as MyBST<LocalDateTime, FileRecord>
 * or MyBST<Long, FileRecord> depending on whether we're browsing by
 * date or by size.
 */
public class MyBST<K extends Comparable<? super K>, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> left;
        Node<K, V> right;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.left = null;
            this.right = null;
        }
    }

    private Node<K, V> root;
    private int size;

    public MyBST() {
        root = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Inserts a key-value pair into the tree.
     * Duplicate keys are allowed - if the same key is inserted again,
     * it goes into the right subtree alongside the existing one,
     * so no data is lost (e.g., two files with the exact same size).
     */
    public void insert(K key, V value) {
        root = insertRecursive(root, key, value);
        size++;
    }

    private Node<K, V> insertRecursive(Node<K, V> node, K key, V value) {
        if (node == null) {
            return new Node<>(key, value);
        }

        int comparison = key.compareTo(node.key);
        if (comparison < 0) {
            node.left = insertRecursive(node.left, key, value);
        } else {
            // comparison >= 0 -> goes right (this also handles duplicate keys)
            node.right = insertRecursive(node.right, key, value);
        }

        return node;
    }

    /**
     * Returns all values whose key falls between low and high (inclusive).
     * Uses an in-order traversal, but skips entire subtrees that can't
     * possibly contain anything in range - this is faster than checking
     * every single node.
     */
    public List<V> rangeSearch(K low, K high) {
        List<V> results = new ArrayList<>();
        rangeSearchRecursive(root, low, high, results);
        return results;
    }

    private void rangeSearchRecursive(Node<K, V> node, K low, K high, List<V> results) {
        if (node == null) {
            return;
        }

        // If the current node's key is greater than 'low', there might be
        // matching values in the left subtree - explore it.
        if (node.key.compareTo(low) > 0) {
            rangeSearchRecursive(node.left, low, high, results);
        }

        // If the current node's key itself falls within [low, high], include it.
        if (node.key.compareTo(low) >= 0 && node.key.compareTo(high) <= 0) {
            results.add(node.value);
        }

        // If the current node's key is less than 'high', there might be
        // matching values in the right subtree - explore it.
        if (node.key.compareTo(high) < 0) {
            rangeSearchRecursive(node.right, low, high, results);
        }
    }

    /**
     * Returns all values in the tree, in sorted order by key.
     * Useful for displaying everything sorted by date/size.
     */
    public List<V> getAllInOrder() {
        List<V> results = new ArrayList<>();
        inOrderRecursive(root, results);
        return results;
    }

    private void inOrderRecursive(Node<K, V> node, List<V> results) {
        if (node == null) {
            return;
        }
        inOrderRecursive(node.left, results);
        results.add(node.value);
        inOrderRecursive(node.right, results);
    }
}
