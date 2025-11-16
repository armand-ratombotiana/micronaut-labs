package example.micronaut.lesson04;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson04.dto.CreateContactRequest;
import example.micronaut.lesson04.dto.UpdateContactRequest;
import example.micronaut.lesson04.entity.Contact;
import example.micronaut.lesson04.exception.ErrorResponse;
import example.micronaut.lesson04.repository.ContactRepository;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.util.List;
import org.junit.jupiter.api.*;

/**
 * Integration tests for ContactController.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Testing REST endpoints with HttpClient</li>
 *   <li>Testing CRUD operations</li>
 *   <li>Testing validation errors</li>
 *   <li>Testing custom search endpoints</li>
 *   <li>Verifying HTTP status codes</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ContactControllerTest {

  @Inject
  @Client("/")
  HttpClient client;

  @Inject ContactRepository contactRepository;

  @BeforeEach
  void setUp() {
    // Clean up before each test
    contactRepository.deleteAll();
  }

  @Test
  @Order(1)
  void testCreateContact() {
    // Given
    CreateContactRequest request =
        new CreateContactRequest("John", "Doe", "john.doe@example.com", "555-1234");

    // When
    HttpResponse<Contact> response =
        client
            .toBlocking()
            .exchange(HttpRequest.POST("/api/contacts", request), Contact.class);

    // Then
    assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.header("Location")).contains("/api/contacts/");

    Contact body = response.body();
    assertThat(body).isNotNull();
    assertThat(body.getId()).isNotNull();
    assertThat(body.getFirstName()).isEqualTo("John");
    assertThat(body.getLastName()).isEqualTo("Doe");
    assertThat(body.getEmail()).isEqualTo("john.doe@example.com");
    assertThat(body.getPhoneNumber()).isEqualTo("555-1234");
  }

  @Test
  @Order(2)
  void testCreateContactWithValidationError() {
    // Given - first name too short (min 3 chars)
    CreateContactRequest request = new CreateContactRequest("Jo", "Doe", "jo@example.com", null);

    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.POST("/api/contacts", request), Contact.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
            });
  }

  @Test
  @Order(3)
  void testCreateContactWithDuplicateEmail() {
    // Given
    CreateContactRequest request1 =
        new CreateContactRequest("John", "Doe", "duplicate@example.com", null);
    CreateContactRequest request2 =
        new CreateContactRequest("Jane", "Smith", "duplicate@example.com", null);

    client.toBlocking().exchange(HttpRequest.POST("/api/contacts", request1), Contact.class);

    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.POST("/api/contacts", request2), Contact.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT);

              ErrorResponse error = ex.getResponse().getBody(ErrorResponse.class).orElse(null);
              assertThat(error).isNotNull();
              assertThat(error.getMessage()).contains("duplicate@example.com");
            });
  }

  @Test
  @Order(4)
  void testListContacts() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john@example.com", null));
    contactRepository.save(new Contact("Jane", "Smith", "jane@example.com", null));

    // When
    List<Contact> contacts =
        client.toBlocking().retrieve(HttpRequest.GET("/api/contacts"), List.class);

    // Then
    assertThat(contacts).hasSize(2);
  }

  @Test
  @Order(5)
  void testGetContact() {
    // Given
    Contact saved =
        contactRepository.save(new Contact("John", "Doe", "john@example.com", "555-1234"));

    // When
    Contact contact =
        client
            .toBlocking()
            .retrieve(HttpRequest.GET("/api/contacts/" + saved.getId()), Contact.class);

    // Then
    assertThat(contact).isNotNull();
    assertThat(contact.getId()).isEqualTo(saved.getId());
    assertThat(contact.getEmail()).isEqualTo("john@example.com");
  }

  @Test
  @Order(6)
  void testGetContactNotFound() {
    // When & Then
    assertThatThrownBy(
            () -> client.toBlocking().retrieve(HttpRequest.GET("/api/contacts/999"), Contact.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
            });
  }

  @Test
  @Order(7)
  void testUpdateContact() {
    // Given
    Contact saved = contactRepository.save(new Contact("John", "Doe", "john@example.com", null));
    UpdateContactRequest updateRequest = new UpdateContactRequest();
    updateRequest.setPhoneNumber("555-9999");

    // When
    Contact updated =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.PUT("/api/contacts/" + saved.getId(), updateRequest), Contact.class);

    // Then
    assertThat(updated.getPhoneNumber()).isEqualTo("555-9999");
    assertThat(updated.getFirstName()).isEqualTo("John"); // Unchanged
  }

  @Test
  @Order(8)
  void testUpdateContactWithDuplicateEmail() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john@example.com", null));
    Contact saved = contactRepository.save(new Contact("Jane", "Smith", "jane@example.com", null));

    UpdateContactRequest updateRequest = new UpdateContactRequest();
    updateRequest.setEmail("john@example.com"); // Try to use existing email

    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .retrieve(
                        HttpRequest.PUT("/api/contacts/" + saved.getId(), updateRequest),
                        Contact.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.CONFLICT);
            });
  }

  @Test
  @Order(9)
  void testDeleteContact() {
    // Given
    Contact saved = contactRepository.save(new Contact("John", "Doe", "john@example.com", null));

    // When
    HttpResponse<Void> response =
        client
            .toBlocking()
            .exchange(HttpRequest.DELETE("/api/contacts/" + saved.getId()), Void.class);

    // Then
    assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT);
    assertThat(contactRepository.findById(saved.getId())).isEmpty();
  }

  @Test
  @Order(10)
  void testDeleteContactNotFound() {
    // When & Then
    assertThatThrownBy(
            () ->
                client.toBlocking().exchange(HttpRequest.DELETE("/api/contacts/999"), Void.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
            });
  }

  @Test
  @Order(11)
  void testSearchByLastName() {
    // Given
    contactRepository.save(new Contact("John", "Smith", "john.smith@example.com", null));
    contactRepository.save(new Contact("Jane", "Smithson", "jane.smithson@example.com", null));
    contactRepository.save(new Contact("Bob", "Jones", "bob.jones@example.com", null));

    // When
    List<Contact> results =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.GET("/api/contacts/search/by-last-name?lastName=smith"), List.class);

    // Then
    assertThat(results).hasSize(2);
  }

  @Test
  @Order(12)
  void testSearchByDomain() {
    // Given
    contactRepository.save(new Contact("User1", "Test", "user1@gmail.com", null));
    contactRepository.save(new Contact("User2", "Test", "user2@gmail.com", null));
    contactRepository.save(new Contact("User3", "Test", "user3@yahoo.com", null));

    // When
    List<Contact> results =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.GET("/api/contacts/search/by-domain?domain=gmail.com"), List.class);

    // Then
    assertThat(results).hasSize(2);
  }

  @Test
  @Order(13)
  void testSearchByName() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john@example.com", null));
    contactRepository.save(new Contact("Jane", "Johnson", "jane@example.com", null));
    contactRepository.save(new Contact("Bob", "Smith", "bob@example.com", null));

    // When
    List<Contact> results =
        client
            .toBlocking()
            .retrieve(HttpRequest.GET("/api/contacts/search/by-name?pattern=jo"), List.class);

    // Then
    assertThat(results).hasSize(2);
  }

  @Test
  @Order(14)
  void testGetContactsOrdered() {
    // Given
    contactRepository.save(new Contact("Charlie", "Brown", "charlie@example.com", null));
    contactRepository.save(new Contact("Alice", "Anderson", "alice@example.com", null));
    contactRepository.save(new Contact("Bob", "Baker", "bob@example.com", null));

    // When
    List<?> results =
        client.toBlocking().retrieve(HttpRequest.GET("/api/contacts/ordered"), List.class);

    // Then
    assertThat(results).hasSize(3);
  }

  @Test
  @Order(15)
  void testCountContacts() {
    // Given
    contactRepository.save(new Contact("User1", "Test", "user1@example.com", null));
    contactRepository.save(new Contact("User2", "Test", "user2@example.com", null));
    contactRepository.save(new Contact("User3", "Test", "user3@example.com", null));

    // When
    String countStr = client.toBlocking().retrieve(HttpRequest.GET("/api/contacts/count"));

    // Then
    assertThat(Long.parseLong(countStr)).isEqualTo(3);
  }

  @Test
  @Order(16)
  void testCountByLastName() {
    // Given
    contactRepository.save(new Contact("John", "Doe", "john@example.com", null));
    contactRepository.save(new Contact("Jane", "Doe", "jane@example.com", null));
    contactRepository.save(new Contact("Bob", "Smith", "bob@example.com", null));

    // When
    String countStr =
        client
            .toBlocking()
            .retrieve(HttpRequest.GET("/api/contacts/count/by-last-name?lastName=Doe"));

    // Then
    assertThat(Long.parseLong(countStr)).isEqualTo(2);
  }
}
