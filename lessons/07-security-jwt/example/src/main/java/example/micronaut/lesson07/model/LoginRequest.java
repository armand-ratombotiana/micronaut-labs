package example.micronaut.lesson07.model;

import io.micronaut.core.annotation.Introspected;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login request DTO.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class LoginRequest {

  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "Password is required")
  private String password;
}
