package example.micronaut.lesson14.service;

import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Service demonstrating custom metrics with Micrometer.
 *
 * Key Metrics Annotations:
 * - @Timed: Records execution time
 * - @Counted: Counts method invocations
 *
 * Manual Metrics:
 * - Counter: Increment-only counter
 * - Timer: Timing measurements
 * - Gauge: Current value measurement
 */
@Slf4j
@Singleton
public class OrderService {

    private final MeterRegistry meterRegistry;
    private final Counter ordersCreatedCounter;
    private final Counter ordersFailedCounter;

    @Inject
    public OrderService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // Create custom counters
        this.ordersCreatedCounter = Counter.builder("orders.created")
                .description("Total number of orders created")
                .tag("service", "order")
                .register(meterRegistry);

        this.ordersFailedCounter = Counter.builder("orders.failed")
                .description("Total number of failed orders")
                .tag("service", "order")
                .register(meterRegistry);
    }

    /**
     * Process an order with automatic timing metrics.
     *
     * @Timed creates a timer metric: order_processing_seconds
     */
    @Timed(value = "order.processing", description = "Time to process an order")
    public String processOrder(String orderId) {
        log.info("Processing order: {}", orderId);

        try {
            // Simulate processing time
            simulateProcessing();

            // Increment success counter
            ordersCreatedCounter.increment();

            log.info("Order processed successfully: {}", orderId);
            return "Order " + orderId + " processed";

        } catch (Exception e) {
            log.error("Order processing failed: {}", orderId, e);
            ordersFailedCounter.increment();
            throw e;
        }
    }

    /**
     * Get order count with automatic counting.
     *
     * @Counted increments a counter: order_count_total
     */
    @Counted(value = "order.count", description = "Number of order queries")
    public int getOrderCount() {
        log.info("Getting order count");
        return ThreadLocalRandom.current().nextInt(100, 1000);
    }

    /**
     * Manual timer example.
     */
    public void processOrderWithManualTiming(String orderId) {
        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            simulateProcessing();
            ordersCreatedCounter.increment();

            sample.stop(Timer.builder("order.manual.processing")
                    .description("Manual timing of order processing")
                    .tag("orderId", orderId)
                    .register(meterRegistry));

        } catch (Exception e) {
            ordersFailedCounter.increment();
            throw e;
        }
    }

    /**
     * Record custom metric value.
     */
    public void recordOrderValue(double value) {
        meterRegistry.summary("order.value",
                "service", "order")
                .record(value);
    }

    /**
     * Simulate processing delay.
     */
    private void simulateProcessing() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(100, 500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Get success rate (custom metric).
     */
    public double getSuccessRate() {
        double created = ordersCreatedCounter.count();
        double failed = ordersFailedCounter.count();
        double total = created + failed;

        return total > 0 ? (created / total) * 100 : 100.0;
    }
}
