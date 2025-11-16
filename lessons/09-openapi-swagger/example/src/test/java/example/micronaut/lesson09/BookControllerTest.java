package example.micronaut.lesson09;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson09.model.Book;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

/**
 * Tests for BookController and OpenAPI generation.
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
class BookControllerTest {

  @Inject
  @Client("/")
  HttpClient client;

  @Test
  void testSwaggerUIAccessible() {
    // When - access Swagger UI
    String swaggerUI = client.toBlocking().retrieve(HttpRequest.GET("/swagger-ui/index.html"));

    // Then
    assertThat(swaggerUI).isNotNull();
    assertThat(swaggerUI).contains("swagger");
  }

  @Test
  void testOpenAPISpecGenerated() {
    // When - access OpenAPI spec
    String spec = client.toBlocking().retrieve(HttpRequest.GET("/swagger/lesson09-openapi-swagger-1.0.yml"));

    // Then
    assertThat(spec).isNotNull();
    assertThat(spec).contains("openapi");
    assertThat(spec).contains("Book API");
  }

  @Test
  void testListBooks() {
    // When
    var books = client.toBlocking().retrieve(HttpRequest.GET("/api/books"), Object.class);

    // Then
    assertThat(books).isNotNull();
  }

  @Test
  void testCreateAndGetBook() {
    // Given
    Book book = new Book(null, "Test Book", "Test Author", "123-456", 200, "Test");

    // When - create
    Book created =
        client.toBlocking().retrieve(HttpRequest.POST("/api/books", book), Book.class);

    // Then
    assertThat(created.getId()).isNotNull();
    assertThat(created.getTitle()).isEqualTo("Test Book");

    // When - get
    Book retrieved =
        client
            .toBlocking()
            .retrieve(HttpRequest.GET("/api/books/" + created.getId()), Book.class);

    // Then
    assertThat(retrieved.getTitle()).isEqualTo("Test Book");
  }
}
