package example.micronaut.lesson08;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson08.model.Product;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.*;

/**
 * Integration tests for ProductController with Micronaut context.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Testing with @MicronautTest (full application context)</li>
 *   <li>HTTP client for testing REST endpoints</li>
 *   <li>End-to-end request/response validation</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerIntegrationTest {

  @Inject
  @Client("/")
  HttpClient client;

  @Test
  @Order(1)
  @DisplayName("Should list all products")
  void testListProducts() {
    // When
    List products = client.toBlocking().retrieve(HttpRequest.GET("/api/products"), List.class);

    // Then
    assertThat(products).isNotEmpty();
  }

  @Test
  @Order(2)
  @DisplayName("Should create new product via API")
  void testCreateProduct() {
    // Given
    Product product = new Product(null, "API Product", "Created via API", new BigDecimal("199.99"), 15);

    // When
    HttpResponse<Product> response =
        client
            .toBlocking()
            .exchange(HttpRequest.POST("/api/products", product), Product.class);

    // Then
    assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.body()).isNotNull();
    assertThat(response.body().getId()).isNotNull();
    assertThat(response.body().getName()).isEqualTo("API Product");
  }

  @Test
  @Order(3)
  @DisplayName("Should get product by ID")
  void testGetProduct() {
    // Given - create a product first
    Product product = new Product(null, "Get Test", "Description", new BigDecimal("50.00"), 10);
    Product created =
        client.toBlocking().retrieve(HttpRequest.POST("/api/products", product), Product.class);

    // When
    Product retrieved =
        client
            .toBlocking()
            .retrieve(HttpRequest.GET("/api/products/" + created.getId()), Product.class);

    // Then
    assertThat(retrieved).isNotNull();
    assertThat(retrieved.getId()).isEqualTo(created.getId());
    assertThat(retrieved.getName()).isEqualTo("Get Test");
  }

  @Test
  @Order(4)
  @DisplayName("Should return 404 when product not found")
  void testGetNonExistentProduct() {
    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.GET("/api/products/999999"), Product.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
            });
  }

  @Test
  @Order(5)
  @DisplayName("Should update existing product")
  void testUpdateProduct() {
    // Given
    Product product = new Product(null, "Update Test", "Original", new BigDecimal("100.00"), 5);
    Product created =
        client.toBlocking().retrieve(HttpRequest.POST("/api/products", product), Product.class);

    Product updates =
        new Product(
            created.getId(), "Updated Name", "Updated Description", new BigDecimal("150.00"), 10);

    // When
    Product updated =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.PUT("/api/products/" + created.getId(), updates), Product.class);

    // Then
    assertThat(updated.getName()).isEqualTo("Updated Name");
    assertThat(updated.getDescription()).isEqualTo("Updated Description");
    assertThat(updated.getPrice()).isEqualByComparingTo("150.00");
    assertThat(updated.getQuantity()).isEqualTo(10);
  }

  @Test
  @Order(6)
  @DisplayName("Should delete product")
  void testDeleteProduct() {
    // Given
    Product product = new Product(null, "Delete Test", "To be deleted", new BigDecimal("25.00"), 1);
    Product created =
        client.toBlocking().retrieve(HttpRequest.POST("/api/products", product), Product.class);

    // When
    HttpResponse<Void> response =
        client
            .toBlocking()
            .exchange(HttpRequest.DELETE("/api/products/" + created.getId()), Void.class);

    // Then
    assertThat(response.getStatus()).isEqualTo(HttpStatus.NO_CONTENT);

    // Verify deleted
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.GET("/api/products/" + created.getId()), Product.class))
        .isInstanceOf(HttpClientResponseException.class);
  }

  @Test
  @Order(7)
  @DisplayName("Should return 404 when deleting non-existent product")
  void testDeleteNonExistentProduct() {
    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.DELETE("/api/products/999999"), Void.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
            });
  }

  @Nested
  @DisplayName("Data Validation Tests")
  @MicronautTest
  class ValidationTests {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    @DisplayName("Should handle large dataset")
    void testLargeDataset() {
      // Given - create multiple products
      for (int i = 0; i < 10; i++) {
        Product product =
            new Product(null, "Product " + i, "Description " + i, new BigDecimal("10.00"), i);
        client.toBlocking().retrieve(HttpRequest.POST("/api/products", product), Product.class);
      }

      // When
      List products = client.toBlocking().retrieve(HttpRequest.GET("/api/products"), List.class);

      // Then
      assertThat(products).hasSizeGreaterThanOrEqualTo(10);
    }
  }
}
