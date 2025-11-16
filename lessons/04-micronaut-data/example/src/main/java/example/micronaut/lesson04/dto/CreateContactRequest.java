package example.micronaut.lesson04.dto;

import io.micronaut.core.annotation.Introspected;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new contact.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Input validation with JSR-380 annotations</li>
 *   <li>@Introspected for Micronaut serialization</li>
 *   <li>Separation of API contract from entity</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class CreateContactRequest {

  /**
   * First name (3-50 characters, required).
   */
  @NotBlank(message = "First name must not be blank")
  @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
  private String firstName;

  /**
   * Last name (3-50 characters, required).
   */
  @NotBlank(message = "Last name must not be blank")
  @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
  private String lastName;

  /**
   * Email address (valid email format, required).
   */
  @NotBlank(message = "Email must not be blank")
  @Email(message = "Email must be valid")
  private String email;

  /**
   * Phone number (optional, max 20 characters).
   */
  @Size(max = 20, message = "Phone number must not exceed 20 characters")
  private String phoneNumber;
}
