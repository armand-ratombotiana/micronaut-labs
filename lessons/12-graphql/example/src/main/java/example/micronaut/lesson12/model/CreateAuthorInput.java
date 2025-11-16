package example.micronaut.lesson12.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.NonNull;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Input type for creating a new author via GraphQL mutation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class CreateAuthorInput {

    @NonNull
    @NotBlank
    private String name;

    @Nullable
    @Email
    private String email;

    @Nullable
    private String bio;

    @Nullable
    private String country;
}
