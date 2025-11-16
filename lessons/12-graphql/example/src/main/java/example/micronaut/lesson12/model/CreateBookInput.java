package example.micronaut.lesson12.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Input type for creating a new book via GraphQL mutation.
 *
 * GraphQL input types are different from regular types and
 * are used for mutations (create, update, delete operations).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class CreateBookInput {

    @NonNull
    @NotBlank
    private String title;

    @NonNull
    @NotNull
    private Long authorId;

    @NonNull
    @NotBlank
    private String isbn;

    @NonNull
    @Positive
    private BigDecimal price;

    @NonNull
    @Positive
    private Integer pages;

    @Nullable
    private String genre;

    @Nullable
    private Integer publishedYear;
}
