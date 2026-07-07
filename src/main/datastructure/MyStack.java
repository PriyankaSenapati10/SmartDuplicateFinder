package datastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * MyStack is a custom stack implementation (LIFO - Last In, First Out).
 *
 * This is the simplest data structure in the project. It will be used
 * later for UNDO functionality - every time the user moves/organizes
 * files, we push a record of that action onto the stack. Clicking
 * "Undo" pops the most recent action and reverses it.
 *
 * This is generic: T is the type of item being stored
 * (later, this will be something like an "ActionRecord" describing
 * what was moved and where).
 */
public class MyStack<T> {

    private List<T> items;

    public MyStack() {
        items = new ArrayList<>();
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Adds an item to the top of the stack.
     */
    public void push(T item) {
        items.add(item);
    }

    /**
     * Removes and returns the item at the top of the stack
     * (the most recently added item).
     */
    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty - nothing to pop");
        }
        return items.remove(items.size() - 1);
    }

    /**
     * Returns the item at the top of the stack WITHOUT removing it.
     */
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty - nothing to peek");
        }
        return items.get(items.size() - 1);
    }
}
