package example.micronaut.lesson14.health;

import io.micronaut.context.annotation.Requires;
import io.micronaut.health.HealthStatus;
import io.micronaut.management.health.indicator.HealthIndicator;
import io.micronaut.management.health.indicator.HealthResult;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom health indicator for database connectivity.
 *
 * Health indicators report the health status of various
 * application components. They're called when /health is accessed.
 *
 * This example simulates a database health check.
 */
@Slf4j
@Singleton
@Requires(property = "health.database.enabled", value = "true", defaultValue = "true")
public class DatabaseHealthIndicator implements HealthIndicator {

    private volatile boolean isDatabaseHealthy = true;

    @Override
    public Publisher<HealthResult> getResult() {
        log.debug("Checking database health");

        return Mono.fromCallable(() -> {
            Map<String, Object> details = new HashMap<>();

            try {
                // Simulate database health check
                boolean connected = checkDatabaseConnection();

                if (connected) {
                    details.put("database", "PostgreSQL");
                    details.put("status", "UP");
                    details.put("responseTime", "15ms");
                    details.put("connections", 5);
                    details.put("maxConnections", 20);

                    return HealthResult.builder("database", HealthStatus.UP)
                            .details(details)
                            .build();
                } else {
                    details.put("database", "PostgreSQL");
                    details.put("status", "DOWN");
                    details.put("error", "Connection timeout");

                    return HealthResult.builder("database", HealthStatus.DOWN)
                            .details(details)
                            .build();
                }
            } catch (Exception e) {
                log.error("Database health check failed", e);
                details.put("error", e.getMessage());

                return HealthResult.builder("database", HealthStatus.DOWN)
                        .details(details)
                        .build();
            }
        });
    }

    /**
     * Simulate database connection check.
     */
    private boolean checkDatabaseConnection() {
        // In real app, this would ping the database
        return isDatabaseHealthy;
    }

    /**
     * Simulate database failure (for testing).
     */
    public void simulateFailure() {
        this.isDatabaseHealthy = false;
        log.warn("Database health set to DOWN (simulated)");
    }

    /**
     * Restore database health.
     */
    public void restore() {
        this.isDatabaseHealthy = true;
        log.info("Database health restored to UP");
    }
}
