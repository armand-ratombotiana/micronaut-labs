package example.micronaut.lesson09.model;

import io.micronaut.core.annotation.Introspected;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Book model with OpenAPI annotations.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
@Schema(description = "Book entity representing a book in the library")
public class Book {

  @Schema(description = "Unique identifier of the book", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
  private Long id;

  @NotBlank(message = "Title is required")
  @Size(min = 1, max = 200)
  @Schema(description = "Title of the book", example = "Clean Code", required = true)
  private String title;

  @NotBlank(message = "Author is required")
  @Size(min = 1, max = 100)
  @Schema(description = "Author of the book", example = "Robert C. Martin", required = true)
  private String author;

  @NotBlank(message = "ISBN is required")
  @Schema(description = "ISBN number", example = "978-0132350884", required = true)
  private String isbn;

  @Positive(message = "Pages must be positive")
  @Schema(description = "Number of pages", example = "464", required = true)
  private int pages;

  @Schema(description = "Book genre", example = "Software Engineering")
  private String genre;
}
