package kfa.model;

import java.util.concurrent.atomic.AtomicInteger;

public abstract class LibraryItem {
    private String title;
    private String isbn;
    private double price;
    private boolean available;

    // Section B: Stock count for multi-threaded race condition tests
    private int copiesAvailable = 3;
    private AtomicInteger atomicCopies = new AtomicInteger(3);

    public LibraryItem(String title, String isbn, double price) {
        this.title = title;
        this.isbn = isbn;
        setPrice(price);
        this.available = true;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public double getPrice() { return price; }

    public void setPrice(double price) {
        if (price < 0) {
            this.price = 0.0;
        } else {
            this.price = price;
        }
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getCopiesAvailable() { return copiesAvailable; }
    public void setCopiesAvailable(int copies) { this.copiesAvailable = copies; }

    public AtomicInteger getAtomicCopies() { return atomicCopies; }

    // Section B1: Unsynchronized borrow copy (Intentionally flawed to reproduce race condition)
    public boolean borrowCopyUnsynchronized() {
        if (copiesAvailable > 0) {
            try {
                // Sleep to widen the timing window and trigger race condition
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            copiesAvailable--;
            return true;
        }
        return false;
    }

    // Section B2: Thread-safe borrow using synchronized method
    public synchronized boolean borrowCopySynchronized() {
        if (copiesAvailable > 0) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            copiesAvailable--;
            return true;
        }
        return false;
    }

    // Section B3: Lock-free atomic borrow using AtomicInteger
    public boolean borrowCopyAtomic() {
        while (true) {
            int current = atomicCopies.get();
            if (current <= 0) {
                return false;
            }
            // CAS (Compare-And-Swap) operation
            if (atomicCopies.compareAndSet(current, current - 1)) {
                return true;
            }
        }
    }

    public abstract int getLendingPeriodDays();
}