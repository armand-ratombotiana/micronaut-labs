package example.micronaut.lesson04.dto;

import io.micronaut.core.annotation.Introspected;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating an existing contact.
 *
 * <p>All fields are optional to support partial updates.
 * Only provided fields will be updated.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class UpdateContactRequest {

  /**
   * Updated first name (optional, 3-50 characters if provided).
   */
  @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
  private String firstName;

  /**
   * Updated last name (optional, 3-50 characters if provided).
   */
  @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
  private String lastName;

  /**
   * Updated email (optional, must be valid if provided).
   */
  @Email(message = "Email must be valid")
  private String email;

  /**
   * Updated phone number (optional, max 20 characters if provided).
   */
  @Size(max = 20, message = "Phone number must not exceed 20 characters")
  private String phoneNumber;
}
