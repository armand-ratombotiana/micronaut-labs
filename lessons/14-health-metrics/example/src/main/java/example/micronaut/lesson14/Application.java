package example.micronaut.lesson14;

import io.micronaut.runtime.Micronaut;

/**
 * Main application class for Lesson 14: Health Checks & Metrics.
 *
 * This lesson demonstrates application monitoring and observability:
 * - Health check endpoints (/health)
 * - Custom health indicators
 * - Metrics collection with Micrometer
 * - Prometheus metrics export
 * - Application info endpoint
 * - Custom metrics and counters
 *
 * Management Endpoints:
 * - http://localhost:8080/health - Health check
 * - http://localhost:8080/metrics - Metrics
 * - http://localhost:8080/prometheus - Prometheus format
 * - http://localhost:8080/info - Application info
 *
 * To run:
 * ./mvnw mn:run
 */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
