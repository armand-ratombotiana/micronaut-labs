package example.micronaut.lesson04.repository;

import example.micronaut.lesson04.entity.Contact;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.repository.jpa.criteria.DeleteSpecification;
import io.micronaut.data.repository.jpa.criteria.PredicateSpecification;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Contact entity operations.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Extending JpaRepository for basic CRUD operations</li>
 *   <li>Query method derivation from method names</li>
 *   <li>Custom JPQL queries with @Query annotation</li>
 *   <li>Various finder methods (by email, last name, etc.)</li>
 *   <li>Delete operations with custom queries</li>
 * </ul>
 *
 * <p>Micronaut Data generates the implementation at compile-time.
 * No runtime proxies or reflection needed.
 *
 * @author Micronaut Mastery Labs
 */
public interface ContactRepository extends JpaRepository<Contact, Long> {

  /**
   * Find a contact by email address.
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE c.email = :email</code>
   *
   * @param email the email to search for
   * @return Optional containing the contact if found
   */
  Optional<Contact> findByEmail(String email);

  /**
   * Find all contacts with a specific last name.
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE c.lastName = :lastName</code>
   *
   * @param lastName the last name to search for
   * @return list of contacts with the given last name
   */
  List<Contact> findByLastName(String lastName);

  /**
   * Find all contacts with a specific first name.
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE c.firstName = :firstName</code>
   *
   * @param firstName the first name to search for
   * @return list of contacts with the given first name
   */
  List<Contact> findByFirstName(String firstName);

  /**
   * Find contacts whose last name contains the given substring (case-insensitive).
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE LOWER(c.lastName) LIKE LOWER(:lastName)</code>
   *
   * @param lastName substring to search for in last names
   * @return list of matching contacts
   */
  List<Contact> findByLastNameContainsIgnoreCase(String lastName);

  /**
   * Find contacts whose email contains the given substring.
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE c.email LIKE :email</code>
   *
   * @param email substring to search for in emails
   * @return list of matching contacts
   */
  List<Contact> findByEmailContains(String email);

  /**
   * Find contacts by first name and last name.
   *
   * <p>Method name is translated to:
   * <code>SELECT c FROM Contact c WHERE c.firstName = :firstName AND c.lastName = :lastName</code>
   *
   * @param firstName the first name to search for
   * @param lastName the last name to search for
   * @return list of matching contacts
   */
  List<Contact> findByFirstNameAndLastName(String firstName, String lastName);

  /**
   * Check if a contact exists with the given email.
   *
   * <p>Method name is translated to:
   * <code>SELECT COUNT(c) > 0 FROM Contact c WHERE c.email = :email</code>
   *
   * @param email the email to check
   * @return true if a contact with this email exists
   */
  boolean existsByEmail(String email);

  /**
   * Count contacts with a specific last name.
   *
   * <p>Method name is translated to:
   * <code>SELECT COUNT(c) FROM Contact c WHERE c.lastName = :lastName</code>
   *
   * @param lastName the last name to count
   * @return number of contacts with the given last name
   */
  long countByLastName(String lastName);

  /**
   * Delete all contacts with a specific email.
   *
   * <p>Method name is translated to:
   * <code>DELETE FROM Contact c WHERE c.email = :email</code>
   *
   * @param email the email of contacts to delete
   * @return number of contacts deleted
   */
  long deleteByEmail(String email);

  /**
   * Custom JPQL query to search contacts by name pattern.
   *
   * <p>Searches both first and last names for the given pattern.
   *
   * @param pattern the search pattern (use % for wildcards)
   * @return list of matching contacts
   */
  @Query(
      "SELECT c FROM Contact c WHERE "
          + "LOWER(c.firstName) LIKE LOWER(:pattern) OR "
          + "LOWER(c.lastName) LIKE LOWER(:pattern)")
  List<Contact> searchByName(String pattern);

  /**
   * Custom JPQL query to find contacts by domain name in email.
   *
   * <p>Example: findByEmailDomain("gmail.com") finds all Gmail users.
   *
   * @param domain the email domain to search for
   * @return list of contacts with the given email domain
   */
  @Query("SELECT c FROM Contact c WHERE c.email LIKE %:domain")
  List<Contact> findByEmailDomain(String domain);

  /**
   * Custom JPQL query to get contacts ordered by last name.
   *
   * @return all contacts ordered by last name ascending
   */
  @Query("SELECT c FROM Contact c ORDER BY c.lastName ASC, c.firstName ASC")
  List<Contact> findAllOrderedByName();

  /**
   * Custom JPQL query to count total contacts.
   *
   * @return total number of contacts
   */
  @Query("SELECT COUNT(c) FROM Contact c")
  long getTotalContactCount();
}
