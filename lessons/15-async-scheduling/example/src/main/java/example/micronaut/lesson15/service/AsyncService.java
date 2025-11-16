package example.micronaut.lesson15.service;

import io.micronaut.scheduling.annotation.Async;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.CompletableFuture;

/**
 * Service demonstrating asynchronous operations.
 *
 * @Async methods run in separate threads from the executor pool.
 */
@Slf4j
@Singleton
public class AsyncService {

    /**
     * Asynchronous method returning CompletableFuture.
     */
    @Async
    public CompletableFuture<String> processDataAsync(String data) {
        log.info("Processing data async in thread: {}", Thread.currentThread().getName());

        try {
            Thread.sleep(2000); // Simulate long operation
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return CompletableFuture.completedFuture("Processed: " + data);
    }

    /**
     * Fire-and-forget async method.
     */
    @Async
    public void logEventAsync(String event) {
        log.info("Logging event async: {} in thread: {}",
                event, Thread.currentThread().getName());

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Event logged: {}", event);
    }
}
