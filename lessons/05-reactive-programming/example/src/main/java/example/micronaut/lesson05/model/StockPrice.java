package example.micronaut.lesson05.model;

import io.micronaut.core.annotation.Introspected;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model representing a stock price at a specific moment.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class StockPrice {

  /** Stock symbol (e.g., AAPL, GOOGL, TSLA). */
  private String symbol;

  /** Current price. */
  private BigDecimal price;

  /** Timestamp when this price was recorded. */
  private Instant timestamp;

  /** Price change percentage (e.g., "+2.5%" or "-1.3%"). */
  private String change;
}
