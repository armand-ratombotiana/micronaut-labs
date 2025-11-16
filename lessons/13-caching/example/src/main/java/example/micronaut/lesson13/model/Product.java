package example.micronaut.lesson13.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Product entity for caching examples.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class Product {

    @Nullable
    private Long id;

    @NonNull
    @NotBlank
    private String name;

    @Nullable
    private String description;

    @NonNull
    @Positive
    private BigDecimal price;

    @Nullable
    private String category;

    @Nullable
    private Integer stockQuantity;

    @Nullable
    private Instant createdAt;

    @Nullable
    private Instant updatedAt;

    public Product(Long id, String name, String description, BigDecimal price, String category, Integer stockQuantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
