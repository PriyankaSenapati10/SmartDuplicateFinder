package datastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * MyMinHeap is a custom array-based binary min-heap.
 *
 * A min-heap keeps the SMALLEST element always at the top (root),
 * and lets us insert new elements and remove the smallest element
 * efficiently - both operations run in O(log n) time.
 *
 * This is generic: T must be Comparable, so the heap knows how to
 * compare two elements to decide which one is "smaller".
 *
 * For this project, we will later use this heap (with a small trick -
 * see DuplicateGroupEntry) to rank duplicate file groups by wasted
 * space, biggest waster first.
 */
public class MyMinHeap<T extends Comparable<T>> {

    private List<T> heap;

    public MyMinHeap() {
        heap = new ArrayList<>();
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Returns the smallest element WITHOUT removing it.
     */
    public T peek() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }
        return heap.get(0);
    }

    /**
     * Inserts a new element into the heap.
     * Standard approach: add at the end, then "sift up" (bubble up)
     * until the heap property is restored.
     */
    public void insert(T value) {
        heap.add(value);
        siftUp(heap.size() - 1);
    }

    /**
     * Removes and returns the smallest element in the heap.
     * Standard approach: swap the root with the last element,
     * remove the last element, then "sift down" (bubble down)
     * from the root until the heap property is restored.
     */
    public T extractMin() {
        if (heap.isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }

        T minValue = heap.get(0);
        T lastValue = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, lastValue);
            siftDown(0);
        }

        return minValue;
    }

    // ---------- Helper methods for navigating the heap array ----------

    private int parentIndex(int i) {
        return (i - 1) / 2;
    }

    private int leftChildIndex(int i) {
        return 2 * i + 1;
    }

    private int rightChildIndex(int i) {
        return 2 * i + 2;
    }

    private void swap(int i, int j) {
        T temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    /**
     * Moves the element at index i UP the heap until it's
     * no longer smaller than its parent (restores heap property
     * after an insert).
     */
    private void siftUp(int i) {
        while (i > 0) {
            int parent = parentIndex(i);
            if (heap.get(i).compareTo(heap.get(parent)) < 0) {
                swap(i, parent);
                i = parent;
            } else {
                break; // heap property satisfied, stop
            }
        }
    }

    /**
     * Moves the element at index i DOWN the heap until it's
     * no longer larger than its children (restores heap property
     * after an extractMin).
     */
    private void siftDown(int i) {
        int size = heap.size();

        while (true) {
            int left = leftChildIndex(i);
            int right = rightChildIndex(i);
            int smallest = i;

            if (left < size && heap.get(left).compareTo(heap.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < size && heap.get(right).compareTo(heap.get(smallest)) < 0) {
                smallest = right;
            }

            if (smallest == i) {
                break; // heap property satisfied, stop
            }

            swap(i, smallest);
            i = smallest;
        }
    }
}
