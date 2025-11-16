package example.micronaut.lesson04.exception;

import io.micronaut.core.annotation.Introspected;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard error response structure for API errors.
 *
 * <p>Provides consistent error formatting across all error responses.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class ErrorResponse {

  /**
   * Error message describing what went wrong.
   */
  private String message;

  /**
   * Timestamp when the error occurred.
   */
  private Instant timestamp;

  /**
   * The request path that caused the error.
   */
  private String path;

  /**
   * HTTP status code.
   */
  private int status;
}
