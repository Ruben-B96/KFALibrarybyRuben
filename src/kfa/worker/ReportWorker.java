package kfa.worker;

import java.util.Random;

public class ReportWorker implements Runnable {
    private String reportName;

    public ReportWorker(String reportName) {
        this.reportName = reportName;
    }

    @Override
    public void run() {
        System.out.println("[" + reportName + " / " + Thread.currentThread().getName() + "] Report generation started.");
        try {
            int duration = new Random().nextInt(1000) + 500;
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("[" + reportName + " / " + Thread.currentThread().getName() + "] Report generation completed.");
    }
}