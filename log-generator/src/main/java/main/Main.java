package main;

import com.fasterxml.jackson.core.JsonProcessingException;
import publisher.LogPublisher;

import java.util.concurrent.ScheduledExecutorService;

import static java.util.concurrent.Executors.newScheduledThreadPool;
import static java.util.concurrent.TimeUnit.MILLISECONDS;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting log generator...");
        final var publisher = new LogPublisher();
        try (ScheduledExecutorService executor = newScheduledThreadPool(1, Thread.ofVirtual().factory())) {
            System.out.println("Scheduling log publisher...");
            executor.scheduleAtFixedRate(() -> {
                        try {
                            publisher.publishLog();
                        } catch (JsonProcessingException e) {
                            System.err.println(e.getMessage());
                        }
                    },
                    0,
                    100,
                    MILLISECONDS);

            Thread.currentThread().join();
        } finally {
            publisher.close();
        }
    }
}
