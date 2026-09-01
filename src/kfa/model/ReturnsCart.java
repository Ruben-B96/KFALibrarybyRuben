package kfa.model;

import java.util.LinkedList;
import java.util.Queue;

public class ReturnsCart {
    private final int capacity;
    private final Queue<String> cart = new LinkedList<>();

    public ReturnsCart(int capacity) {
        this.capacity = capacity;
    }

    // Section C1: Synchronized Producer Method
    public synchronized void addReturn(String title) throws InterruptedException {
        // Must use a while loop to re-check condition after waking up
        while (cart.size() == capacity) {
            System.out.println("   [Cart Full] Kiosk waiting to drop off: " + title);
            wait(); // Releases lock and waits for space
        }
        cart.add(title);
        System.out.println("-> [Cart Added] Return dropped off: " + title + " (Cart Size: " + cart.size() + ")");
        notifyAll(); // Wakes up librarian or other waiting threads
    }

    // Section C1: Synchronized Consumer Method
    public synchronized String collectReturn() throws InterruptedException {
        // Must use a while loop to re-check condition after waking up
        while (cart.isEmpty()) {
            System.out.println("   [Cart Empty] Librarian waiting for returns...");
            wait(); // Releases lock and waits for items
        }
        String item = cart.poll();
        System.out.println("<- [Cart Collected] Librarian processed: " + item + " (Cart Size: " + cart.size() + ")");
        notifyAll(); // Wakes up kiosk threads waiting for cart space
        return item;
    }
}