package main;

import com.fasterxml.jackson.core.JsonProcessingException;
import publisher.LogPublisher;
import store.ChargerStore;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        final ChargerStore chargerStore = ChargerStore.getInstance();
        System.out.println("Starting log generator...");
        final var publisher = new LogPublisher();

        CountDownLatch shutdownLatch = new CountDownLatch(1);

        try (ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                scheduler.shutdown();
                publisher.close();
                shutdownLatch.countDown();
            }));

            scheduler.scheduleWithFixedDelay(() -> {
                try {
                    publisher.publishLog();
                } catch (JsonProcessingException e) {
                    System.err.println(e.getMessage());
                }
            }, 0, 100, MILLISECONDS);

            scheduler.scheduleAtFixedRate(chargerStore::cleanUpChargerStates, 10, 10, SECONDS);

            shutdownLatch.await();
        }
    }
}
