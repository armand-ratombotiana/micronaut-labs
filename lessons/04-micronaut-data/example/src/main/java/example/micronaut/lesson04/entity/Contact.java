package example.micronaut.lesson04.entity;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.data.annotation.DateCreated;
import io.micronaut.data.annotation.DateUpdated;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Contact JPA entity representing a contact record.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>JPA annotations (@Entity, @Table, @Id, @GeneratedValue, @Column)</li>
 *   <li>Validation constraints (@NotBlank, @Email, @Size)</li>
 *   <li>Automatic timestamp management (@DateCreated, @DateUpdated)</li>
 *   <li>Micronaut Data integration with @Introspected</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Entity
@Table(name = "contacts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class Contact {

  /**
   * Primary key with auto-increment strategy.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /**
   * Contact's first name (3-50 characters).
   */
  @NotBlank(message = "First name must not be blank")
  @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
  @Column(name = "first_name", nullable = false, length = 50)
  private String firstName;

  /**
   * Contact's last name (3-50 characters).
   */
  @NotBlank(message = "Last name must not be blank")
  @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
  @Column(name = "last_name", nullable = false, length = 50)
  private String lastName;

  /**
   * Contact's email address (unique).
   */
  @NotBlank(message = "Email must not be blank")
  @Email(message = "Email must be valid")
  @Column(name = "email", nullable = false, unique = true, length = 100)
  private String email;

  /**
   * Contact's phone number (optional).
   */
  @Size(max = 20, message = "Phone number must not exceed 20 characters")
  @Column(name = "phone_number", length = 20)
  private String phoneNumber;

  /**
   * Record creation timestamp (automatically set).
   */
  @DateCreated
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  /**
   * Record last update timestamp (automatically updated).
   */
  @DateUpdated
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  /**
   * Constructor for creating new contacts (without ID and timestamps).
   *
   * @param firstName contact's first name
   * @param lastName contact's last name
   * @param email contact's email address
   * @param phoneNumber contact's phone number (optional)
   */
  public Contact(String firstName, String lastName, String email, String phoneNumber) {
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.phoneNumber = phoneNumber;
  }

  /**
   * Returns the contact's full name.
   *
   * @return full name (first name + last name)
   */
  public String getFullName() {
    return firstName + " " + lastName;
  }
}
