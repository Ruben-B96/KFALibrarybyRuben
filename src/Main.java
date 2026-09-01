import kfa.model.*;
import kfa.worker.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    // =======================================================
    // SECTION A: THREAD CREATION, LIFECYCLE & PRIORITIES
    // =======================================================
    public static void runSectionA() throws InterruptedException {
        System.out.println("=========================================================");
        System.out.println("   SECTION A: THREAD CREATION & LIFECYCLE DEMONSTRATION  ");
        System.out.println("=========================================================");

        KioskWorker k1 = new KioskWorker("Kiosk-1");
        KioskWorker k2 = new KioskWorker("Kiosk-2");
        KioskWorker k3 = new KioskWorker("Kiosk-3");

        Thread r1 = new Thread(new ReportWorker("Nightly-Inventory"), "ReportThread-1");
        Thread r2 = new Thread(new ReportWorker("Audit-Log"), "ReportThread-2");

        // Section A2: Priority Scheduling Hint
        k1.setPriority(Thread.MAX_PRIORITY); // Priority 10
        k3.setPriority(Thread.MIN_PRIORITY); // Priority 1

        // Observing state transition: NEW -> RUNNABLE
        System.out.println("Kiosk-1 State BEFORE start(): " + k1.getState());
        k1.start();
        System.out.println("Kiosk-1 State AFTER start() : " + k1.getState());

        k2.start();
        k3.start();
        r1.start();
        r2.start();

        // Using join() to wait for all threads to complete
        k1.join();
        k2.join();
        k3.join();
        r1.join();
        r2.join();

        System.out.println("\n>>> All KFA services closed for the night.\n");
    }

    // =======================================================
    // SECTION B: RACE CONDITIONS & SYNCHRONIZATION
    // =======================================================
    public static void runSectionB() throws InterruptedException {
        System.out.println("=========================================================");
        System.out.println("   SECTION B: RACE CONDITIONS & SYNCHRONIZATION TEST     ");
        System.out.println("=========================================================");

        // Test B1: Unsynchronized Race Condition
        Book testBook1 = new Book("Java Concurrency in Practice", "Goetz", "9780321349606", 1200.00);
        testBook1.setCopiesAvailable(3);
        AtomicInteger successUnsync = new AtomicInteger(0);

        Thread[] threads1 = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads1[i] = new Thread(() -> {
                if (testBook1.borrowCopyUnsynchronized()) {
                    successUnsync.incrementAndGet();
                }
            });
            threads1[i].start();
        }
        for (Thread t : threads1) t.join();

        System.out.println("B1. Unsynchronized Borrow Results:");
        System.out.println("    Successful Borrows: " + successUnsync.get() + " (Initial Stock: 3)");
        System.out.println("    Remaining Stock   : " + testBook1.getCopiesAvailable() + " [Race condition if negative or stock corrupted!]");

        // Test B2: Synchronized Fix
        Book testBook2 = new Book("Java Concurrency in Practice", "Goetz", "9780321349606", 1200.00);
        testBook2.setCopiesAvailable(3);
        AtomicInteger successSync = new AtomicInteger(0);

        Thread[] threads2 = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads2[i] = new Thread(() -> {
                if (testBook2.borrowCopySynchronized()) {
                    successSync.incrementAndGet();
                }
            });
            threads2[i].start();
        }
        for (Thread t : threads2) t.join();

        System.out.println("\nB2. Synchronized Borrow Results:");
        System.out.println("    Successful Borrows: " + successSync.get() + " (Initial Stock: 3)");
        System.out.println("    Remaining Stock   : " + testBook2.getCopiesAvailable() + " [Safely stopped at 0!]");

        // Test B3: Lock-free AtomicInteger Fix
        Book testBook3 = new Book("Java Concurrency in Practice", "Goetz", "9780321349606", 1200.00);
        AtomicInteger successAtomic = new AtomicInteger(0);

        Thread[] threads3 = new Thread[10];
        for (int i = 0; i < 10; i++) {
            threads3[i] = new Thread(() -> {
                if (testBook3.borrowCopyAtomic()) {
                    successAtomic.incrementAndGet();
                }
            });
            threads3[i].start();
        }
        for (Thread t : threads3) t.join();

        System.out.println("\nB3. AtomicInteger Lock-Free Results:");
        System.out.println("    Successful Borrows: " + successAtomic.get() + " (Initial Stock: 3)");
        System.out.println("    Remaining Stock   : " + testBook3.getAtomicCopies().get() + " [Thread-safe lock-free!]\n");
    }

    // =======================================================
    // SECTION C: INTER-THREAD COMMUNICATION (PRODUCER/CONSUMER)
    // =======================================================
    public static void runSectionC() throws InterruptedException {
        System.out.println("=========================================================");
        System.out.println("   SECTION C: PRODUCER / CONSUMER (RETURNS CART DEMO)    ");
        System.out.println("=========================================================");

        ReturnsCart cart = new ReturnsCart(5); // Shared cart capacity = 5
        int totalItems = 6;

        // Consumer Thread (Librarian)
        Thread librarianThread = new Thread(new Librarian(cart, totalItems), "Librarian");

        // Producer Threads (Kiosk Drops)
        Runnable kioskProducer = () -> {
            try {
                cart.addReturn("Book: Clean Code");
                Thread.sleep(100);
                cart.addReturn("Book: Design Patterns");
                Thread.sleep(100);
                cart.addReturn("Book: The Pragmatic Programmer");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread p1 = new Thread(kioskProducer, "KioskProducer-1");
        Thread p2 = new Thread(() -> {
            try {
                cart.addReturn("Book: Head First Java");
                Thread.sleep(100);
                cart.addReturn("Book: Refactoring");
                Thread.sleep(100);
                cart.addReturn("Book: Code Complete");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "KioskProducer-2");

        librarianThread.start();
        p1.start();
        p2.start();

        p1.join();
        p2.join();
        librarianThread.join();

        System.out.println("\n>>> Producer-Consumer handoff completed successfully without deadlock.\n");
    }

    // =======================================================
    // SECTION D: EXECUTOR SERVICE & THREAD-SAFE COLLECTIONS
    // =======================================================
    public static void runSectionD() throws InterruptedException, ExecutionException {
        System.out.println("=========================================================");
        System.out.println("   SECTION D: EXECUTOR SERVICE & CONCURRENT COLLECTIONS ");
        System.out.println("=========================================================");

        // D1. Fixed Thread Pool Execution
        ExecutorService executor = Executors.newFixedThreadPool(4);

        System.out.println("D1. Submitting 8 transaction tasks to FixedThreadPool(4)...");
        for (int i = 1; i <= 8; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("   [Pool Worker " + Thread.currentThread().getName() + "] Processing transaction #" + taskId);
                try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
        }

        // D2. Callable & Future
        Callable<Integer> copyCountTask = () -> {
            // Recomputes total available copies across catalogue
            return 3 + 3 + 3; // Simulated computation return
        };

        Future<Integer> futureResult = executor.submit(copyCountTask);
        // future.get() blocks until the worker thread completes the task
        System.out.println("\nD2. Callable Future Result (Total Stock): " + futureResult.get());

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // D3. Thread-Safe Collections (Collections.synchronizedSet)
        Set<String> safeBorrowedSet = Collections.synchronizedSet(new HashSet<>());
        ExecutorService pool = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 100; i++) {
            final String isbn = "ISBN-" + (i % 10);
            pool.submit(() -> safeBorrowedSet.add(isbn));
        }

        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nD3. Concurrent Collection Test:");
        System.out.println("    Synchronized Set Final Size: " + safeBorrowedSet.size() + " (Expected: 10 distinct items)");
    }

    // =======================================================
    // MAIN ENTRY POINT
    // =======================================================
    public static void main(String[] args) {
        try {
            runSectionA();
            runSectionB();
            runSectionC();
            runSectionD();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}