package kfa.worker;

import java.util.Random;

public class KioskWorker extends Thread {
    private String kioskName;

    public KioskWorker(String kioskName) {
        super(kioskName);
        this.kioskName = kioskName;
    }

    @Override
    public void run() {
        System.out.println("[" + kioskName + " / " + Thread.currentThread().getName() + "] Kiosk processing started.");
        try {
            int duration = new Random().nextInt(1000) + 500; // Sleep 500ms to 1500ms
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + kioskName + " / " + Thread.currentThread().getName() + "] Kiosk processing completed.");
    }
}