package example.micronaut.lesson07.model;

import io.micronaut.core.annotation.Introspected;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User model representing an authenticated user.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class User {

  /** Unique username. */
  private String username;

  /** Hashed password (never expose in API responses). */
  private String password;

  /** User email. */
  private String email;

  /** User roles (e.g., ROLE_USER, ROLE_ADMIN). */
  private Set<String> roles;

  /** Whether the account is enabled. */
  private boolean enabled;

  /**
   * Constructor without password (for API responses).
   *
   * @param username username
   * @param email email
   * @param roles roles
   * @param enabled enabled status
   */
  public User(String username, String email, Set<String> roles, boolean enabled) {
    this.username = username;
    this.email = email;
    this.roles = roles;
    this.enabled = enabled;
  }
}
