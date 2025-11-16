package example.micronaut.lesson03.exception;

import io.micronaut.core.annotation.Introspected;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Structured validation error response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class ValidationError {

    private String message;
    private List<FieldError> errors;
    private Instant timestamp;
    private String path;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Introspected
    public static class FieldError {
        private String field;
        private String message;
    }
}
