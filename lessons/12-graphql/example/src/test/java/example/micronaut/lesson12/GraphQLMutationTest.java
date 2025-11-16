package example.micronaut.lesson12;

import example.micronaut.lesson12.controller.GraphQLController;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for GraphQL mutations.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class GraphQLMutationTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Test
    @Order(1)
    @DisplayName("Should create new book via mutation")
    void testCreateBook() {
        // Given
        String mutation = """
                mutation {
                  createBook(input: {
                    title: "Test-Driven Development"
                    authorId: 1
                    isbn: "978-0321146533"
                    price: 44.99
                    pages: 240
                    genre: "Programming"
                    publishedYear: 2002
                  }) {
                    id
                    title
                    isbn
                    price
                  }
                }
                """;

        GraphQLController.GraphQLRequest request = createRequest(mutation);

        // When
        var response = client.toBlocking().exchange(
                HttpRequest.POST("/graphql", request),
                Map.class
        );

        // Then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.body().get("data");

        @SuppressWarnings("unchecked")
        Map<String, Object> book = (Map<String, Object>) data.get("createBook");
        assertThat(book).isNotNull();
        assertThat(book.get("id")).isNotNull();
        assertThat(book.get("title")).isEqualTo("Test-Driven Development");
        assertThat(book.get("isbn")).isEqualTo("978-0321146533");

        log.info("Created book: ID={}, Title={}", book.get("id"), book.get("title"));
    }

    @Test
    @Order(2)
    @DisplayName("Should create new author via mutation")
    void testCreateAuthor() {
        // Given
        String mutation = """
                mutation {
                  createAuthor(input: {
                    name: "Kent Beck"
                    email: "kent@extremeprogramming.org"
                    bio: "Pioneer of Extreme Programming"
                    country: "USA"
                  }) {
                    id
                    name
                    email
                    bio
                  }
                }
                """;

        GraphQLController.GraphQLRequest request = createRequest(mutation);

        // When
        var response = client.toBlocking().exchange(
                HttpRequest.POST("/graphql", request),
                Map.class
        );

        // Then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) response.body().get("data");

        @SuppressWarnings("unchecked")
        Map<String, Object> author = (Map<String, Object>) data.get("createAuthor");
        assertThat(author).isNotNull();
        assertThat(author.get("id")).isNotNull();
        assertThat(author.get("name")).isEqualTo("Kent Beck");
        assertThat(author.get("email")).isEqualTo("kent@extremeprogramming.org");

        log.info("Created author: ID={}, Name={}", author.get("id"), author.get("name"));
    }

    @Test
    @Order(3)
    @DisplayName("Should delete book via mutation")
    void testDeleteBook() {
        // Given - First create a book to delete
        String createMutation = """
                mutation {
                  createBook(input: {
                    title: "Book to Delete"
                    authorId: 1
                    isbn: "000-0000000000"
                    price: 10.00
                    pages: 100
                  }) {
                    id
                  }
                }
                """;

        var createResponse = client.toBlocking().exchange(
                HttpRequest.POST("/graphql", createRequest(createMutation)),
                Map.class
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> createData = (Map<String, Object>) createResponse.body().get("data");
        @SuppressWarnings("unchecked")
        Map<String, Object> createdBook = (Map<String, Object>) createData.get("createBook");
        String bookId = createdBook.get("id").toString();

        // When - Delete the book
        String deleteMutation = String.format("""
                mutation {
                  deleteBook(id: "%s")
                }
                """, bookId);

        var deleteResponse = client.toBlocking().exchange(
                HttpRequest.POST("/graphql", createRequest(deleteMutation)),
                Map.class
        );

        // Then
        assertThat(deleteResponse.getStatus()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        Map<String, Object> deleteData = (Map<String, Object>) deleteResponse.body().get("data");
        Boolean deleted = (Boolean) deleteData.get("deleteBook");
        assertThat(deleted).isTrue();

        log.info("Deleted book with ID: {}", bookId);
    }

    @Test
    @Order(4)
    @DisplayName("Should handle mutation with missing required fields")
    void testMutationValidation() {
        // Given - Missing required fields
        String mutation = """
                mutation {
                  createBook(input: {
                    title: "Incomplete Book"
                  }) {
                    id
                  }
                }
                """;

        GraphQLController.GraphQLRequest request = createRequest(mutation);

        // When
        var response = client.toBlocking().exchange(
                HttpRequest.POST("/graphql", request),
                Map.class
        );

        // Then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);

        Map<String, Object> body = response.body();
        assertThat(body).containsKey("errors");

        log.info("Validation error returned as expected");
    }

    private GraphQLController.GraphQLRequest createRequest(String query) {
        GraphQLController.GraphQLRequest request = new GraphQLController.GraphQLRequest();
        request.setQuery(query);
        return request;
    }
}
