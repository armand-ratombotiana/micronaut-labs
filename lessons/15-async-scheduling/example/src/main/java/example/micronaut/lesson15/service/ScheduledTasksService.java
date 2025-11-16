package example.micronaut.lesson15.service;

import io.micronaut.scheduling.annotation.Scheduled;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service demonstrating scheduled tasks.
 *
 * @Scheduled supports:
 * - fixedDelay: Delay between executions
 * - fixedRate: Fixed rate execution
 * - cron: Cron expressions
 * - initialDelay: Delay before first execution
 */
@Slf4j
@Singleton
public class ScheduledTasksService {

    private int executionCount = 0;

    /**
     * Runs every 10 seconds.
     */
    @Scheduled(fixedDelay = "10s")
    public void everyTenSeconds() {
        executionCount++;
        log.info("Scheduled task executed {} times at {}",
                executionCount,
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME));
    }

    /**
     * Runs every minute using cron.
     */
    @Scheduled(cron = "0 * * * * *")
    public void everyMinute() {
        log.info("Cron task executed at {}",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME));
    }

    /**
     * Runs every 5 seconds with initial delay.
     */
    @Scheduled(fixedRate = "5s", initialDelay = "2s")
    public void periodicTask() {
        log.info("Periodic task running at {}",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME));
    }

    public int getExecutionCount() {
        return executionCount;
    }
}
