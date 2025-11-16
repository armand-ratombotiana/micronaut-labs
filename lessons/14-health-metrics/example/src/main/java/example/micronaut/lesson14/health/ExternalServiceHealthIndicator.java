package example.micronaut.lesson14.health;

import io.micronaut.context.annotation.Requires;
import io.micronaut.health.HealthStatus;
import io.micronaut.management.health.indicator.HealthIndicator;
import io.micronaut.management.health.indicator.HealthResult;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Health indicator for external service dependencies.
 *
 * Demonstrates checking external API availability.
 */
@Slf4j
@Singleton
@Requires(property = "health.external-service.enabled", value = "true", defaultValue = "true")
public class ExternalServiceHealthIndicator implements HealthIndicator {

    private static final String SERVICE_URL = "https://api.example.com";

    @Override
    public Publisher<HealthResult> getResult() {
        log.debug("Checking external service health");

        return Mono.fromCallable(() -> {
            Map<String, Object> details = new HashMap<>();
            details.put("url", SERVICE_URL);

            try {
                // Simulate external service ping
                long responseTime = pingExternalService();

                if (responseTime < 1000) {
                    details.put("responseTime", responseTime + "ms");
                    details.put("status", "reachable");

                    return HealthResult.builder("externalService", HealthStatus.UP)
                            .details(details)
                            .build();
                } else {
                    details.put("responseTime", responseTime + "ms");
                    details.put("status", "slow");

                    return HealthResult.builder("externalService",
                            HealthStatus.valueOf("DEGRADED"))
                            .details(details)
                            .build();
                }
            } catch (Exception e) {
                log.error("External service health check failed", e);
                details.put("status", "unreachable");
                details.put("error", e.getMessage());

                return HealthResult.builder("externalService", HealthStatus.DOWN)
                        .details(details)
                        .build();
            }
        }).timeout(Duration.ofSeconds(5))
          .onErrorResume(e -> {
              Map<String, Object> details = new HashMap<>();
              details.put("url", SERVICE_URL);
              details.put("error", "Timeout");

              return Mono.just(HealthResult.builder("externalService", HealthStatus.DOWN)
                      .details(details)
                      .build());
          });
    }

    /**
     * Simulate external service ping.
     */
    private long pingExternalService() {
        // Simulate random response time
        return (long) (Math.random() * 500);
    }
}
