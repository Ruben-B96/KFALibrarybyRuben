package kfa.worker;

import kfa.model.ReturnsCart;

public class Librarian implements Runnable {
    private ReturnsCart cart;
    private int totalToProcess;

    public Librarian(ReturnsCart cart, int totalToProcess) {
        this.cart = cart;
        this.totalToProcess = totalToProcess;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < totalToProcess; i++) {
                cart.collectReturn();
                Thread.sleep(300); // Processing delay
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}