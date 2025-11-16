package example.micronaut.lesson08.model;

import io.micronaut.core.annotation.Introspected;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Product model.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class Product {

  private Long id;
  private String name;
  private String description;
  private BigDecimal price;
  private int quantity;
}
