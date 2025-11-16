package example.micronaut.lesson06.controller;

import example.micronaut.lesson06.model.OrderEvent;
import example.micronaut.lesson06.producer.OrderProducer;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for submitting orders.
 *
 * <p>Publishes order events to Kafka for async processing.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderProducer orderProducer;

  /**
   * Create a new order.
   *
   * <p>POST /api/orders
   *
   * @param request order request
   * @return HTTP 202 ACCEPTED
   */
  @Post
  public HttpResponse<OrderEvent> createOrder(@Valid @Body CreateOrderRequest request) {
    log.info("Creating order for customer: {}", request.getCustomerId());

    String orderId = UUID.randomUUID().toString();

    OrderEvent event =
        new OrderEvent(
            orderId,
            request.getCustomerId(),
            request.getProduct(),
            request.getQuantity(),
            request.getAmount(),
            "PENDING",
            Instant.now());

    // Publish to Kafka
    orderProducer.sendOrder(orderId, event);

    log.info("Order published to Kafka: {}", orderId);

    return HttpResponse.accepted().body(event);
  }

  /**
   * Request DTO for creating orders.
   */
  public static class CreateOrderRequest {
    private String customerId;
    private String product;
    private int quantity;
    private BigDecimal amount;

    public String getCustomerId() {
      return customerId;
    }

    public void setCustomerId(String customerId) {
      this.customerId = customerId;
    }

    public String getProduct() {
      return product;
    }

    public void setProduct(String product) {
      this.product = product;
    }

    public int getQuantity() {
      return quantity;
    }

    public void setQuantity(int quantity) {
      this.quantity = quantity;
    }

    public BigDecimal getAmount() {
      return amount;
    }

    public void setAmount(BigDecimal amount) {
      this.amount = amount;
    }
  }
}
