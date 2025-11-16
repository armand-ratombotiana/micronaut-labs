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

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for GraphQL queries.
 *
 * These tests verify GraphQL query operations work correctly.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GraphQLQueryTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Nested
    @DisplayName("Book Query Tests")
    class BookQueryTests {

        @Test
        @DisplayName("Should query all books")
        void testQueryAllBooks() {
            // Given
            String query = """
                    {
                      books {
                        id
                        title
                        isbn
                        price
                        pages
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

            // When
            var response = client.toBlocking().exchange(
                    HttpRequest.POST("/graphql", request),
                    Map.class
            );

            // Then
            assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);

            Map<String, Object> body = response.body();
            assertThat(body).containsKey("data");

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) body.get("data");
            assertThat(data).containsKey("books");

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> books = (List<Map<String, Object>>) data.get("books");
            assertThat(books).isNotEmpty();
            assertThat(books).hasSizeGreaterThanOrEqualTo(5);

            Map<String, Object> firstBook = books.get(0);
            assertThat(firstBook).containsKeys("id", "title", "isbn", "price", "pages");

            log.info("Found {} books", books.size());
        }

        @Test
        @DisplayName("Should query single book by ID")
        void testQueryBookById() {
            // Given
            String query = """
                    {
                      book(id: "1") {
                        id
                        title
                        author {
                          name
                          email
                        }
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            Map<String, Object> book = (Map<String, Object>) data.get("book");
            assertThat(book).isNotNull();
            assertThat(book.get("id")).isEqualTo("1");
            assertThat(book.get("title")).isNotNull();

            @SuppressWarnings("unchecked")
            Map<String, Object> author = (Map<String, Object>) book.get("author");
            assertThat(author).isNotNull();
            assertThat(author.get("name")).isNotNull();

            log.info("Found book: {} by {}", book.get("title"), author.get("name"));
        }

        @Test
        @DisplayName("Should search books by keyword")
        void testSearchBooks() {
            // Given
            String query = """
                    {
                      searchBooks(keyword: "Clean") {
                        id
                        title
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            List<Map<String, Object>> books = (List<Map<String, Object>>) data.get("searchBooks");
            assertThat(books).isNotEmpty();

            books.forEach(book -> {
                String title = (String) book.get("title");
                assertThat(title.toLowerCase()).contains("clean");
                log.info("Found book: {}", title);
            });
        }

        @Test
        @DisplayName("Should query books by genre")
        void testQueryBooksByGenre() {
            // Given
            String query = """
                    {
                      booksByGenre(genre: "Programming") {
                        id
                        title
                        genre
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            List<Map<String, Object>> books = (List<Map<String, Object>>) data.get("booksByGenre");
            assertThat(books).isNotEmpty();

            books.forEach(book -> {
                assertThat(book.get("genre")).isEqualTo("Programming");
            });

            log.info("Found {} programming books", books.size());
        }
    }

    @Nested
    @DisplayName("Author Query Tests")
    class AuthorQueryTests {

        @Test
        @DisplayName("Should query all authors")
        void testQueryAllAuthors() {
            // Given
            String query = """
                    {
                      authors {
                        id
                        name
                        email
                        country
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            List<Map<String, Object>> authors = (List<Map<String, Object>>) data.get("authors");
            assertThat(authors).isNotEmpty();

            log.info("Found {} authors", authors.size());
        }

        @Test
        @DisplayName("Should query author with books")
        void testQueryAuthorWithBooks() {
            // Given
            String query = """
                    {
                      author(id: "2") {
                        id
                        name
                        books {
                          title
                          price
                        }
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            Map<String, Object> author = (Map<String, Object>) data.get("author");
            assertThat(author).isNotNull();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> books = (List<Map<String, Object>>) author.get("books");
            assertThat(books).isNotEmpty();

            log.info("Author {} has {} books", author.get("name"), books.size());
        }

        @Test
        @DisplayName("Should search authors by keyword")
        void testSearchAuthors() {
            // Given
            String query = """
                    {
                      searchAuthors(keyword: "Martin") {
                        id
                        name
                      }
                    }
                    """;

            GraphQLController.GraphQLRequest request = createRequest(query);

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
            List<Map<String, Object>> authors = (List<Map<String, Object>>) data.get("searchAuthors");
            assertThat(authors).isNotEmpty();

            authors.forEach(author -> {
                String name = (String) author.get("name");
                assertThat(name.toLowerCase()).contains("martin");
                log.info("Found author: {}", name);
            });
        }
    }

    // Helper method to create GraphQL request
    private GraphQLController.GraphQLRequest createRequest(String query) {
        GraphQLController.GraphQLRequest request = new GraphQLController.GraphQLRequest();
        request.setQuery(query);
        return request;
    }
}
