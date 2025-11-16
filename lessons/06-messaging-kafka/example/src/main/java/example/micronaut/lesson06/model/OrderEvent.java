package example.micronaut.lesson06.model;

import io.micronaut.core.annotation.Introspected;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Event representing an order placement.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class OrderEvent {

  /** Unique order ID. */
  private String orderId;

  /** Customer ID. */
  private String customerId;

  /** Product name. */
  private String product;

  /** Quantity ordered. */
  private int quantity;

  /** Total amount. */
  private BigDecimal amount;

  /** Order status. */
  private String status;

  /** Timestamp when order was created. */
  private Instant createdAt;
}
