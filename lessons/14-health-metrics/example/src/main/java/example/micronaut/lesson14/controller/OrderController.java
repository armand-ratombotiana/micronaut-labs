package example.micronaut.lesson14.controller;

import example.micronaut.lesson14.service.OrderService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Controller demonstrating metrics collection.
 *
 * Each endpoint call generates metrics automatically.
 *
 * Endpoints:
 * - POST /api/orders/{orderId} - Process order (timed)
 * - GET /api/orders/count - Get order count (counted)
 * - GET /api/orders/stats - Get order statistics
 */
@Slf4j
@Controller("/api/orders")
public class OrderController {

    private final OrderService orderService;

    @Inject
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Process an order (generates timing metrics).
     *
     * Example: POST /api/orders/ORD-123
     */
    @Post("/{orderId}")
    public HttpResponse<String> processOrder(@PathVariable String orderId) {
        log.info("CONTROLLER: Processing order {}", orderId);

        String result = orderService.processOrder(orderId);
        return HttpResponse.ok(result);
    }

    /**
     * Get order count (generates counter metrics).
     *
     * Example: GET /api/orders/count
     */
    @Get("/count")
    public HttpResponse<Integer> getOrderCount() {
        log.info("CONTROLLER: Getting order count");

        int count = orderService.getOrderCount();
        return HttpResponse.ok(count);
    }

    /**
     * Get order statistics.
     *
     * Example: GET /api/orders/stats
     */
    @Get("/stats")
    public HttpResponse<Map<String, Object>> getOrderStats() {
        log.info("CONTROLLER: Getting order statistics");

        double successRate = orderService.getSuccessRate();

        Map<String, Object> stats = Map.of(
                "successRate", successRate,
                "status", successRate > 95 ? "healthy" : "degraded"
        );

        return HttpResponse.ok(stats);
    }

    /**
     * Process order with custom value tracking.
     *
     * Example: POST /api/orders/ORD-123/value?amount=99.99
     */
    @Post("/{orderId}/value")
    public HttpResponse<String> processOrderWithValue(
            @PathVariable String orderId,
            @QueryValue double amount) {

        log.info("CONTROLLER: Processing order {} with value {}", orderId, amount);

        orderService.processOrder(orderId);
        orderService.recordOrderValue(amount);

        return HttpResponse.ok("Order processed with value: $" + amount);
    }
}
