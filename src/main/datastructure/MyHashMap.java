package datastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * MyHashMap is a custom hashmap implementation built from scratch.
 * It uses SEPARATE CHAINING to handle collisions - each "bucket" in the
 * underlying array holds a list of entries that all hashed to that bucket.
 *
 * This is a generic class - K is the key type, V is the value type.
 * For this project, we will use it as: MyHashMap<String, List<FileRecord>>
 * (hash string -> list of file paths that share that hash)
 *
 * Core operations: put, get, containsKey, remove
 * Average time complexity for all of these: O(1)
 */
public class MyHashMap<K, V> {

    // A single entry stored in the hashmap (one key-value pair)
    private static class Entry<K, V> {
        K key;
        V value;
        Entry<K, V> next; // points to the next entry in the same bucket (chaining)

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Entry<K, V>[] buckets;   // the underlying array of buckets
    private int capacity;             // number of buckets
    private int size;                 // number of key-value pairs currently stored

    // Default starting size for the bucket array
    private static final int DEFAULT_CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        this.capacity = DEFAULT_CAPACITY;
        this.buckets = new Entry[capacity];
        this.size = 0;
    }

    /**
     * Converts a key into a valid bucket index.
     * Uses Java's built-in hashCode(), then makes sure the result
     * is always positive and within array bounds.
     */
    private int getBucketIndex(K key) {
        int hashCode = key.hashCode();
        return Math.abs(hashCode) % capacity;
    }

    /**
     * Inserts a key-value pair into the hashmap.
     * If the key already exists, its value is updated (overwritten).
     */
    public void put(K key, V value) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];

        // Check if this key already exists in this bucket's chain
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value; // update existing value
                return;
            }
            current = current.next;
        }

        // Key doesn't exist yet - add a new entry at the front of the chain
        Entry<K, V> newEntry = new Entry<>(key, value);
        newEntry.next = buckets[index];
        buckets[index] = newEntry;
        size++;

        // Resize if buckets are getting too full (load factor > 0.75)
        if ((double) size / capacity > 0.75) {
            resize();
        }
    }

    /**
     * Returns the value associated with the given key,
     * or null if the key is not found.
     */
    public V get(K key) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }

        return null; // key not found
    }

    /**
     * Returns true if the given key exists in the hashmap.
     */
    public boolean containsKey(K key) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return true;
            }
            current = current.next;
        }

        return false;
    }

    /**
     * Removes the key-value pair with the given key, if it exists.
     */
    public void remove(K key) {
        int index = getBucketIndex(key);
        Entry<K, V> current = buckets[index];
        Entry<K, V> previous = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    buckets[index] = current.next; // removing the first entry in the chain
                } else {
                    previous.next = current.next; // skip over the removed entry
                }
                size--;
                return;
            }
            previous = current;
            current = current.next;
        }
    }

    /**
     * Returns the number of key-value pairs currently stored.
     */
    public int size() {
        return size;
    }

    /**
     * Returns a list of all keys currently stored in the hashmap.
     * Useful for iterating over everything (e.g., to find duplicate groups).
     */
    public List<K> getAllKeys() {
        List<K> keys = new ArrayList<>();
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> current = bucket;
            while (current != null) {
                keys.add(current.key);
                current = current.next;
            }
        }
        return keys;
    }

    /**
     * Doubles the bucket array size and re-inserts all existing entries.
     * This keeps lookups fast (close to O(1)) even as more items are added.
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] oldBuckets = buckets;
        capacity = capacity * 2;
        buckets = new Entry[capacity];
        size = 0;

        // Re-insert every old entry into the new, bigger bucket array
        for (Entry<K, V> bucket : oldBuckets) {
            Entry<K, V> current = bucket;
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}
