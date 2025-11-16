package example.micronaut.lesson15;

import io.micronaut.runtime.Micronaut;
import io.micronaut.scheduling.annotation.Scheduled;

/**
 * Lesson 15: Async Operations & Scheduling
 *
 * Features:
 * - @Async for asynchronous method execution
 * - @Scheduled for periodic tasks
 * - CompletableFuture support
 * - Task executors and thread pools
 * - Cron expressions
 */
public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
