package example.micronaut.lesson03.exception;

import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Error;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for consistent error responses.
 */
@Slf4j
@Singleton
@Requires(classes = {ConstraintViolationException.class, ExceptionHandler.class})
public class GlobalExceptionHandler implements ExceptionHandler<ConstraintViolationException, HttpResponse<ValidationError>> {

    /**
     * Handles validation constraint violations.
     */
    @Override
    public HttpResponse<ValidationError> handle(HttpRequest request, ConstraintViolationException exception) {
        List<ValidationError.FieldError> errors = exception.getConstraintViolations()
            .stream()
            .map(violation -> new ValidationError.FieldError(
                getFieldName(violation),
                violation.getMessage()
            ))
            .collect(Collectors.toList());

        ValidationError error = new ValidationError(
            "Validation failed",
            errors,
            Instant.now(),
            request.getPath()
        );

        log.warn("Validation error on {}: {}", request.getPath(), errors);

        return HttpResponse.badRequest(error);
    }

    private String getFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        int lastDot = propertyPath.lastIndexOf('.');
        return lastDot >= 0 ? propertyPath.substring(lastDot + 1) : propertyPath;
    }

    /**
     * Handles TaskNotFoundException.
     */
    @Error(exception = TaskNotFoundException.class)
    @Produces
    public HttpResponse<String> handleTaskNotFound(HttpRequest request, TaskNotFoundException exception) {
        log.warn("Task not found on {}: {}", request.getPath(), exception.getMessage());
        return HttpResponse.notFound(exception.getMessage());
    }
}
