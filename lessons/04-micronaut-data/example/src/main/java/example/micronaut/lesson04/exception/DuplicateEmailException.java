package example.micronaut.lesson04.exception;

/**
 * Exception thrown when attempting to create a contact with an email that already exists.
 *
 * <p>This exception will be caught by the global exception handler
 * and converted to a 409 CONFLICT response.
 *
 * @author Micronaut Mastery Labs
 */
public class DuplicateEmailException extends RuntimeException {

  private final String email;

  /**
   * Creates a new DuplicateEmailException.
   *
   * @param email the email address that already exists
   */
  public DuplicateEmailException(String email) {
    super("A contact with email '" + email + "' already exists");
    this.email = email;
  }

  /**
   * Gets the duplicate email address.
   *
   * @return the email address
   */
  public String getEmail() {
    return email;
  }
}
