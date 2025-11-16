package example.micronaut.lesson08;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson08.model.Product;
import example.micronaut.lesson08.service.ProductService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.*;

/**
 * Unit tests for ProductService (no Micronaut context).
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Pure unit testing without framework dependencies</li>
 *   <li>Testing business logic in isolation</li>
 *   <li>Fast execution (no container startup)</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductServiceUnitTest {

  private ProductService productService;

  @BeforeEach
  void setUp() {
    productService = new ProductService();
  }

  @Test
  @DisplayName("Should create product with generated ID")
  void testCreateProduct() {
    // Given
    Product product = new Product(null, "Test Product", "Description", new BigDecimal("99.99"), 5);

    // When
    Product created = productService.createProduct(product);

    // Then
    assertThat(created).isNotNull();
    assertThat(created.getId()).isNotNull();
    assertThat(created.getName()).isEqualTo("Test Product");
    assertThat(created.getPrice()).isEqualByComparingTo("99.99");
  }

  @Test
  @DisplayName("Should find product by ID")
  void testFindById() {
    // Given
    Product product = new Product(null, "Test", "Desc", new BigDecimal("50.00"), 10);
    Product created = productService.createProduct(product);

    // When
    Optional<Product> found = productService.findById(created.getId());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get().getName()).isEqualTo("Test");
  }

  @Test
  @DisplayName("Should return empty when product not found")
  void testFindByIdNotFound() {
    // When
    Optional<Product> found = productService.findById(999L);

    // Then
    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("Should find all products including initial data")
  void testFindAll() {
    // When
    List<Product> products = productService.findAll();

    // Then
    assertThat(products).hasSizeGreaterThanOrEqualTo(3); // Initial data
  }

  @Test
  @DisplayName("Should update existing product")
  void testUpdateProduct() {
    // Given
    Product product = new Product(null, "Original", "Desc", new BigDecimal("100.00"), 5);
    Product created = productService.createProduct(product);

    Product updates = new Product(null, "Updated", "New Desc", new BigDecimal("150.00"), 10);

    // When
    Optional<Product> updated = productService.updateProduct(created.getId(), updates);

    // Then
    assertThat(updated).isPresent();
    assertThat(updated.get().getName()).isEqualTo("Updated");
    assertThat(updated.get().getPrice()).isEqualByComparingTo("150.00");
    assertThat(updated.get().getQuantity()).isEqualTo(10);
  }

  @Test
  @DisplayName("Should return empty when updating non-existent product")
  void testUpdateNonExistentProduct() {
    // Given
    Product updates = new Product(null, "Updated", "Desc", new BigDecimal("100.00"), 5);

    // When
    Optional<Product> updated = productService.updateProduct(999L, updates);

    // Then
    assertThat(updated).isEmpty();
  }

  @Test
  @DisplayName("Should delete existing product")
  void testDeleteProduct() {
    // Given
    Product product = new Product(null, "To Delete", "Desc", new BigDecimal("50.00"), 1);
    Product created = productService.createProduct(product);

    // When
    boolean deleted = productService.deleteProduct(created.getId());

    // Then
    assertThat(deleted).isTrue();
    assertThat(productService.findById(created.getId())).isEmpty();
  }

  @Test
  @DisplayName("Should return false when deleting non-existent product")
  void testDeleteNonExistentProduct() {
    // When
    boolean deleted = productService.deleteProduct(999L);

    // Then
    assertThat(deleted).isFalse();
  }

  @Test
  @DisplayName("Should calculate total inventory value")
  void testCalculateTotalValue() {
    // Given
    ProductService service = new ProductService();
    service.createProduct(new Product(null, "P1", "Desc", new BigDecimal("100.00"), 2)); // 200
    service.createProduct(new Product(null, "P2", "Desc", new BigDecimal("50.00"), 3)); // 150

    // When
    BigDecimal totalValue = service.calculateTotalValue();

    // Then - total should be at least 350 (plus initial data)
    assertThat(totalValue).isGreaterThanOrEqualTo(new BigDecimal("350.00"));
  }

  @Test
  @DisplayName("Should check if product is in stock")
  void testIsInStock() {
    // Given
    Product inStock = new Product(null, "In Stock", "Desc", new BigDecimal("50.00"), 5);
    Product outOfStock = new Product(null, "Out of Stock", "Desc", new BigDecimal("50.00"), 0);

    Product createdInStock = productService.createProduct(inStock);
    Product createdOutOfStock = productService.createProduct(outOfStock);

    // When & Then
    assertThat(productService.isInStock(createdInStock.getId())).isTrue();
    assertThat(productService.isInStock(createdOutOfStock.getId())).isFalse();
    assertThat(productService.isInStock(999L)).isFalse();
  }

  @Nested
  @DisplayName("Edge Cases")
  class EdgeCases {

    @Test
    @DisplayName("Should handle product with zero price")
    void testZeroPrice() {
      Product product = new Product(null, "Free Item", "Desc", BigDecimal.ZERO, 10);
      Product created = productService.createProduct(product);

      assertThat(created.getPrice()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should handle product with large quantity")
    void testLargeQuantity() {
      Product product = new Product(null, "Bulk Item", "Desc", new BigDecimal("1.00"), 1000000);
      Product created = productService.createProduct(product);

      assertThat(created.getQuantity()).isEqualTo(1000000);
    }
  }
}
