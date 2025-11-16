package example.micronaut.lesson04.exception;

/**
 * Exception thrown when a requested contact is not found.
 *
 * <p>This exception will be caught by the global exception handler
 * and converted to a 404 NOT FOUND response.
 *
 * @author Micronaut Mastery Labs
 */
public class ContactNotFoundException extends RuntimeException {

  private final Long contactId;

  /**
   * Creates a new ContactNotFoundException.
   *
   * @param contactId the ID of the contact that was not found
   */
  public ContactNotFoundException(Long contactId) {
    super("Contact with ID " + contactId + " not found");
    this.contactId = contactId;
  }

  /**
   * Gets the ID of the contact that was not found.
   *
   * @return the contact ID
   */
  public Long getContactId() {
    return contactId;
  }
}
