package main;

import publisher.LogPublisher;

import java.util.concurrent.ScheduledExecutorService;

import static java.util.concurrent.Executors.newScheduledThreadPool;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        try (ScheduledExecutorService executor = newScheduledThreadPool(1, Thread.ofVirtual().factory())) {
            executor.scheduleAtFixedRate(LogPublisher::publishLog, 0, 100, MILLISECONDS);

            Thread.currentThread().join();
        }
    }
}
