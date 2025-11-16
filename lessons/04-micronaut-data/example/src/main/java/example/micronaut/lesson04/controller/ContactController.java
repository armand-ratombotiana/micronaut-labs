package example.micronaut.lesson04.controller;

import example.micronaut.lesson04.dto.CreateContactRequest;
import example.micronaut.lesson04.dto.UpdateContactRequest;
import example.micronaut.lesson04.entity.Contact;
import example.micronaut.lesson04.exception.ContactNotFoundException;
import example.micronaut.lesson04.exception.DuplicateEmailException;
import example.micronaut.lesson04.repository.ContactRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * REST controller for Contact CRUD operations.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Full CRUD operations with JPA repository</li>
 *   <li>Transactional operations with @Transactional</li>
 *   <li>Request validation with @Valid</li>
 *   <li>Custom search endpoints</li>
 *   <li>Proper HTTP status codes and responses</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

  private final ContactRepository contactRepository;

  /**
   * List all contacts.
   *
   * <p>GET /api/contacts
   *
   * @return list of all contacts
   */
  @Get
  public List<Contact> listContacts() {
    log.info("Listing all contacts");
    return contactRepository.findAll();
  }

  /**
   * Get a contact by ID.
   *
   * <p>GET /api/contacts/{id}
   *
   * @param id the contact ID
   * @return the contact
   * @throws ContactNotFoundException if contact not found
   */
  @Get("/{id}")
  public Contact getContact(@PathVariable Long id) {
    log.info("Getting contact with ID: {}", id);
    return contactRepository.findById(id).orElseThrow(() -> new ContactNotFoundException(id));
  }

  /**
   * Create a new contact.
   *
   * <p>POST /api/contacts
   *
   * @param request the contact creation request
   * @return HTTP 201 CREATED with the created contact
   * @throws DuplicateEmailException if email already exists
   */
  @Post
  @Transactional
  public HttpResponse<Contact> createContact(@Valid @Body CreateContactRequest request) {
    log.info("Creating new contact with email: {}", request.getEmail());

    // Check for duplicate email
    if (contactRepository.existsByEmail(request.getEmail())) {
      throw new DuplicateEmailException(request.getEmail());
    }

    Contact contact =
        new Contact(
            request.getFirstName(),
            request.getLastName(),
            request.getEmail(),
            request.getPhoneNumber());

    Contact saved = contactRepository.save(contact);
    log.info("Created contact with ID: {}", saved.getId());

    return HttpResponse.created(saved).header("Location", "/api/contacts/" + saved.getId());
  }

  /**
   * Update an existing contact.
   *
   * <p>PUT /api/contacts/{id}
   *
   * @param id the contact ID
   * @param request the update request
   * @return the updated contact
   * @throws ContactNotFoundException if contact not found
   * @throws DuplicateEmailException if new email already exists
   */
  @Put("/{id}")
  @Transactional
  public Contact updateContact(@PathVariable Long id, @Valid @Body UpdateContactRequest request) {
    log.info("Updating contact with ID: {}", id);

    Contact contact =
        contactRepository.findById(id).orElseThrow(() -> new ContactNotFoundException(id));

    // Update fields if provided
    if (request.getFirstName() != null) {
      contact.setFirstName(request.getFirstName());
    }
    if (request.getLastName() != null) {
      contact.setLastName(request.getLastName());
    }
    if (request.getEmail() != null && !request.getEmail().equals(contact.getEmail())) {
      // Check for duplicate email
      if (contactRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateEmailException(request.getEmail());
      }
      contact.setEmail(request.getEmail());
    }
    if (request.getPhoneNumber() != null) {
      contact.setPhoneNumber(request.getPhoneNumber());
    }

    Contact updated = contactRepository.update(contact);
    log.info("Updated contact with ID: {}", updated.getId());

    return updated;
  }

  /**
   * Delete a contact.
   *
   * <p>DELETE /api/contacts/{id}
   *
   * @param id the contact ID
   * @return HTTP 204 NO CONTENT
   * @throws ContactNotFoundException if contact not found
   */
  @Delete("/{id}")
  @Transactional
  public HttpResponse<Void> deleteContact(@PathVariable Long id) {
    log.info("Deleting contact with ID: {}", id);

    if (!contactRepository.existsById(id)) {
      throw new ContactNotFoundException(id);
    }

    contactRepository.deleteById(id);
    log.info("Deleted contact with ID: {}", id);

    return HttpResponse.noContent();
  }

  /**
   * Search contacts by last name.
   *
   * <p>GET /api/contacts/search/by-last-name?lastName=Smith
   *
   * @param lastName the last name to search for
   * @return list of matching contacts
   */
  @Get("/search/by-last-name")
  public List<Contact> searchByLastName(@QueryValue String lastName) {
    log.info("Searching contacts by last name: {}", lastName);
    return contactRepository.findByLastNameContainsIgnoreCase(lastName);
  }

  /**
   * Search contacts by email domain.
   *
   * <p>GET /api/contacts/search/by-domain?domain=gmail.com
   *
   * @param domain the email domain to search for
   * @return list of matching contacts
   */
  @Get("/search/by-domain")
  public List<Contact> searchByDomain(@QueryValue String domain) {
    log.info("Searching contacts by email domain: {}", domain);
    return contactRepository.findByEmailDomain(domain);
  }

  /**
   * Search contacts by name pattern.
   *
   * <p>GET /api/contacts/search/by-name?pattern=john
   *
   * @param pattern the name pattern to search for
   * @return list of matching contacts
   */
  @Get("/search/by-name")
  public List<Contact> searchByName(@QueryValue String pattern) {
    log.info("Searching contacts by name pattern: {}", pattern);
    return contactRepository.searchByName("%" + pattern + "%");
  }

  /**
   * Get contacts ordered by name.
   *
   * <p>GET /api/contacts/ordered
   *
   * @return list of contacts ordered by last name, then first name
   */
  @Get("/ordered")
  public List<Contact> getContactsOrdered() {
    log.info("Getting contacts ordered by name");
    return contactRepository.findAllOrderedByName();
  }

  /**
   * Count total contacts.
   *
   * <p>GET /api/contacts/count
   *
   * @return total number of contacts
   */
  @Get("/count")
  public long countContacts() {
    log.info("Counting total contacts");
    return contactRepository.getTotalContactCount();
  }

  /**
   * Count contacts by last name.
   *
   * <p>GET /api/contacts/count/by-last-name?lastName=Smith
   *
   * @param lastName the last name to count
   * @return number of contacts with the given last name
   */
  @Get("/count/by-last-name")
  public long countByLastName(@QueryValue String lastName) {
    log.info("Counting contacts by last name: {}", lastName);
    return contactRepository.countByLastName(lastName);
  }
}
