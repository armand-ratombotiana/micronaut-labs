package example.micronaut.lesson03.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing task.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class UpdateTaskRequest {

    @Nullable
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    @Nullable
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Nullable
    private Boolean done;
}
