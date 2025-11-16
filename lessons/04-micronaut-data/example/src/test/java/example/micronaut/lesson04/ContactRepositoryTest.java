package example.micronaut.lesson04;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson04.entity.Contact;
import example.micronaut.lesson04.repository.ContactRepository;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;

/**
 * Integration tests for ContactRepository.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Testing JPA repositories with @MicronautTest</li>
 *   <li>Verifying query method derivation</li>
 *   <li>Testing custom JPQL queries</li>
 *   <li>AssertJ assertions for readable tests</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ContactRepositoryTest {

  @Inject ContactRepository contactRepository;

  @BeforeEach
  void setUp() {
    // Clean up before each test
    contactRepository.deleteAll();
  }

  @Test
  @Order(1)
  void testSaveContact() {
    // Given
    Contact contact = new Contact("John", "Doe", "john.doe@example.com", "555-1234");

    // When
    Contact saved = contactRepository.save(contact);

    // Then
    assertThat(saved).isNotNull();
    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getFirstName()).isEqualTo("John");
    assertThat(saved.getLastName()).isEqualTo("Doe");
    assertThat(saved.getEmail()).isEqualTo("john.doe@example.com");
    assertThat(saved.getPhoneNumber()).isEqualTo("555-1234");
    assertThat(saved.getCreatedAt()).isNotNull();
    assertThat(saved.getUpdatedAt()).isNotNull();
  }

  @Test
  @Order(2)
  void testFindById() {
    // Given
    Contact contact = new Contact("Jane", "Smith", "jane.smith@example.com", null);
    Contact saved = contactRepository.save(contact);

    // When
    Optional<Contact> found = contactRepository.findById(saved.getId());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().getEmail()).isEqualTo("jane.smith@example.com");
  }

  @Test
  @Order(3)
  void testFindByEmail() {
    // Given
    Contact contact = new Contact("Alice", "Johnson", "alice@example.com", "555-5678");
    contactRepository.save(contact);

    // When
    Optional<Contact> found = contactRepository.findByEmail("alice@example.com");

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().getFirstName()).isEqualTo("Alice");
    assertThat(found.get().getLastName()).isEqualTo("Johnson");
  }

  @Test
  @Order(4)
  void testFindByLastName() {
    // Given
    contactRepository.save(new Contact("John", "Smith", "john.smith@example.com", null));
    contactRepository.save(new Contact("Jane", "Smith", "jane.smith@example.com", null));
    contactRepository.save(new Contact("Bob", "Jones", "bob.jones@example.com", null));

    // When
    List<Contact> smiths = contactRepository.findByLastName("Smith");

    // Then
    assertThat(smiths).hasSize(2);
    assertThat(smiths).extracting(Contact::getLastName).containsOnly("Smith");
    assertThat(smiths).extracting(Contact::getFirstName).containsExactlyInAnyOrder("John", "Jane");
  }

  @Test
  @Order(5)
  void testFindByLastNameContainsIgnoreCase() {
    // Given
    contactRepository.save(new Contact("John", "Smith", "john.smith@example.com", null));
    contactRepository.save(new Contact("Jane", "Smithson", "jane.smithson@example.com", null));
    contactRepository.save(new Contact("Bob", "Jones", "bob.jones@example.com", null));

    // When
    List<Contact> results = contactRepository.findByLastNameContainsIgnoreCase("smith");

    // Then
    assertThat(results).hasSize(2);
    assertThat(results)
        .extracting(Contact::getLastName)
        .containsExactlyInAnyOrder("Smith", "Smithson");
  }

  @Test
  @Order(6)
  void testExistsByEmail() {
    // Given
    contactRepository.save(new Contact("Test", "User", "test@example.com", null));

    // When & Then
    assertThat(contactRepository.existsByEmail("test@example.com")).isTrue();
    assertThat(contactRepository.existsByEmail("nonexistent@example.com")).isFalse();
  }

  @Test
  @Order(7)
  void testCountByLastName() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john.doe@example.com", null));
    contactRepository.save(new Contact("Jane", "Doe", "jane.doe@example.com", null));
    contactRepository.save(new Contact("Bob", "Smith", "bob.smith@example.com", null));

    // When
    long doeCount = contactRepository.countByLastName("Doe");
    long smithCount = contactRepository.countByLastName("Smith");

    // Then
    assertThat(doeCount).isEqualTo(2);
    assertThat(smithCount).isEqualTo(1);
  }

  @Test
  @Order(8)
  void testSearchByName() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john.doe@example.com", null));
    contactRepository.save(new Contact("Jane", "Johnson", "jane.johnson@example.com", null));
    contactRepository.save(new Contact("Bob", "Smith", "bob.smith@example.com", null));

    // When
    List<Contact> results = contactRepository.searchByName("%jo%");

    // Then
    assertThat(results).hasSize(2);
    assertThat(results)
        .extracting(Contact::getFullName)
        .containsExactlyInAnyOrder("John Doe", "Jane Johnson");
  }

  @Test
  @Order(9)
  void testFindByEmailDomain() {
    // Given
    contactRepository.save(new Contact("User1", "Test", "user1@gmail.com", null));
    contactRepository.save(new Contact("User2", "Test", "user2@gmail.com", null));
    contactRepository.save(new Contact("User3", "Test", "user3@yahoo.com", null));

    // When
    List<Contact> gmailUsers = contactRepository.findByEmailDomain("gmail.com");

    // Then
    assertThat(gmailUsers).hasSize(2);
    assertThat(gmailUsers).allMatch(c -> c.getEmail().endsWith("gmail.com"));
  }

  @Test
  @Order(10)
  void testFindAllOrderedByName() {
    // Given
    contactRepository.save(new Contact("Charlie", "Brown", "charlie@example.com", null));
    contactRepository.save(new Contact("Alice", "Anderson", "alice@example.com", null));
    contactRepository.save(new Contact("Bob", "Baker", "bob@example.com", null));

    // When
    List<Contact> ordered = contactRepository.findAllOrderedByName();

    // Then
    assertThat(ordered).hasSize(3);
    assertThat(ordered)
        .extracting(Contact::getLastName)
        .containsExactly("Anderson", "Baker", "Brown");
  }

  @Test
  @Order(11)
  void testUpdateContact() {
    // Given
    Contact contact = new Contact("John", "Doe", "john.doe@example.com", "555-1234");
    Contact saved = contactRepository.save(contact);

    // When
    saved.setPhoneNumber("555-9999");
    Contact updated = contactRepository.update(saved);

    // Then
    assertThat(updated.getPhoneNumber()).isEqualTo("555-9999");
    assertThat(updated.getUpdatedAt()).isAfter(updated.getCreatedAt());
  }

  @Test
  @Order(12)
  void testDeleteContact() {
    // Given
    Contact contact = new Contact("John", "Doe", "john.doe@example.com", null);
    Contact saved = contactRepository.save(contact);
    Long id = saved.getId();

    // When
    contactRepository.deleteById(id);

    // Then
    assertThat(contactRepository.findById(id)).isEmpty();
  }

  @Test
  @Order(13)
  void testDeleteByEmail() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john.doe@example.com", null));
    contactRepository.save(new Contact("Jane", "Doe", "jane.doe@example.com", null));

    // When
    long deleted = contactRepository.deleteByEmail("john.doe@example.com");

    // Then
    assertThat(deleted).isEqualTo(1);
    assertThat(contactRepository.findByEmail("john.doe@example.com")).isEmpty();
    assertThat(contactRepository.findByEmail("jane.doe@example.com")).isPresent();
  }

  @Test
  @Order(14)
  void testGetTotalContactCount() {
    // Given
    contactRepository.save(new Contact("User1", "Test", "user1@example.com", null));
    contactRepository.save(new Contact("User2", "Test", "user2@example.com", null));
    contactRepository.save(new Contact("User3", "Test", "user3@example.com", null));

    // When
    long count = contactRepository.getTotalContactCount();

    // Then
    assertThat(count).isEqualTo(3);
  }
}
