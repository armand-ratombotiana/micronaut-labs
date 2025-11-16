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
 * Book entity for GraphQL operations.
 *
 * This model is used in GraphQL queries and mutations.
 * Fields are exposed through GraphQL schema.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class Book {

    @Nullable
    private Long id;

    @NonNull
    @NotBlank
    private String title;

    @NonNull
    @NotNull
    private Long authorId;

    @Nullable
    private Author author;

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

    public Book(Long id, String title, Long authorId, String isbn, BigDecimal price, Integer pages, String genre, Integer publishedYear) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.isbn = isbn;
        this.price = price;
        this.pages = pages;
        this.genre = genre;
        this.publishedYear = publishedYear;
    }
}
