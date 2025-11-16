package example.micronaut.lesson14;

import example.micronaut.lesson14.health.DatabaseHealthIndicator;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for health check endpoints.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HealthCheckTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Inject
    private DatabaseHealthIndicator databaseHealthIndicator;

    @BeforeEach
    void setUp() {
        // Restore database health before each test
        databaseHealthIndicator.restore();
    }

    @Test
    @DisplayName("Should return UP status when all systems healthy")
    void testHealthEndpointUp() {
        // When
        var response = client.toBlocking().exchange(
                HttpRequest.GET("/health"),
                Map.class
        );

        // Then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);

        Map<String, Object> health = response.body();
        assertThat(health).containsKey("status");
        assertThat(health.get("status")).isEqualTo("UP");

        log.info("Health status: {}", health);
    }

    @Test
    @DisplayName("Should return DOWN status when database is down")
    void testHealthEndpointDown() {
        // Given - Simulate database failure
        databaseHealthIndicator.simulateFailure();

        // When
        var response = client.toBlocking().exchange(
                HttpRequest.GET("/health"),
                Map.class
        );

        // Then
        Map<String, Object> health = response.body();
        assertThat(health.get("status")).isEqualTo("DOWN");

        log.info("Health status when DB down: {}", health);
    }

    @Test
    @DisplayName("Should provide health details")
    void testHealthDetails() {
        // When
        var response = client.toBlocking().exchange(
                HttpRequest.GET("/health"),
                Map.class
        );

        // Then
        Map<String, Object> health = response.body();
        assertThat(health).containsKey("details");

        @SuppressWarnings("unchecked")
        Map<String, Object> details = (Map<String, Object>) health.get("details");
        assertThat(details).isNotEmpty();

        log.info("Health details: {}", details);
    }
}
