package main;

import publisher.LogPublisher;

import java.util.concurrent.ScheduledExecutorService;

import static java.util.concurrent.Executors.newScheduledThreadPool;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting log generator...");
        try (ScheduledExecutorService executor = newScheduledThreadPool(1, Thread.ofVirtual().factory())) {
            System.out.println("Scheduling log publisher...");
            executor.scheduleAtFixedRate(LogPublisher::publishLog, 0, 100, MILLISECONDS);

            Thread.currentThread().join();
        }
    }
}
