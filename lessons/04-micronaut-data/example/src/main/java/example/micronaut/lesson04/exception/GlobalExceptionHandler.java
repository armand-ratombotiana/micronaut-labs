package example.micronaut.lesson04.exception;

import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

/**
 * Global exception handler for converting exceptions to HTTP responses.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Centralized exception handling</li>
 *   <li>Custom error response formatting</li>
 *   <li>Proper HTTP status codes for different errors</li>
 *   <li>Logging of exceptions</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
public class GlobalExceptionHandler {

  /**
   * Handler for ContactNotFoundException.
   *
   * <p>Converts to 404 NOT FOUND response.
   */
  @Produces
  @Singleton
  @Requires(classes = {ContactNotFoundException.class, ExceptionHandler.class})
  public static class ContactNotFoundExceptionHandler
      implements ExceptionHandler<ContactNotFoundException, HttpResponse<ErrorResponse>> {

    @Override
    public HttpResponse<ErrorResponse> handle(
        HttpRequest request, ContactNotFoundException exception) {
      log.warn("Contact not found: {}", exception.getMessage());

      ErrorResponse error =
          new ErrorResponse(
              exception.getMessage(),
              Instant.now(),
              request.getPath(),
              HttpStatus.NOT_FOUND.getCode());

      return HttpResponse.notFound(error);
    }
  }

  /**
   * Handler for DuplicateEmailException.
   *
   * <p>Converts to 409 CONFLICT response.
   */
  @Produces
  @Singleton
  @Requires(classes = {DuplicateEmailException.class, ExceptionHandler.class})
  public static class DuplicateEmailExceptionHandler
      implements ExceptionHandler<DuplicateEmailException, HttpResponse<ErrorResponse>> {

    @Override
    public HttpResponse<ErrorResponse> handle(
        HttpRequest request, DuplicateEmailException exception) {
      log.warn("Duplicate email: {}", exception.getMessage());

      ErrorResponse error =
          new ErrorResponse(
              exception.getMessage(),
              Instant.now(),
              request.getPath(),
              HttpStatus.CONFLICT.getCode());

      return HttpResponse.status(HttpStatus.CONFLICT).body(error);
    }
  }

  /**
   * Handler for validation errors (ConstraintViolationException).
   *
   * <p>Converts to 400 BAD REQUEST response with detailed validation errors.
   */
  @Produces
  @Singleton
  @Requires(classes = {ConstraintViolationException.class, ExceptionHandler.class})
  public static class ConstraintViolationExceptionHandler
      implements ExceptionHandler<ConstraintViolationException, HttpResponse<ErrorResponse>> {

    @Override
    public HttpResponse<ErrorResponse> handle(
        HttpRequest request, ConstraintViolationException exception) {
      log.warn("Validation error: {}", exception.getMessage());

      String validationErrors =
          exception.getConstraintViolations().stream()
              .map(this::formatConstraintViolation)
              .collect(Collectors.joining("; "));

      ErrorResponse error =
          new ErrorResponse(
              "Validation failed: " + validationErrors,
              Instant.now(),
              request.getPath(),
              HttpStatus.BAD_REQUEST.getCode());

      return HttpResponse.badRequest(error);
    }

    private String formatConstraintViolation(ConstraintViolation<?> violation) {
      String propertyPath = violation.getPropertyPath().toString();
      return propertyPath + " " + violation.getMessage();
    }
  }
}
