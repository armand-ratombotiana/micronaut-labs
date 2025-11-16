package example.micronaut.lesson08.service;

import example.micronaut.lesson08.model.Product;
import jakarta.inject.Singleton;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;

/**
 * Service for managing products (business logic layer).
 *
 * <p>This service demonstrates testable business logic.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
public class ProductService {

  private final Map<Long, Product> products = new ConcurrentHashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  public ProductService() {
    // Initialize with sample data
    createProduct(
        new Product(null, "Laptop", "High-performance laptop", new BigDecimal("1299.99"), 10));
    createProduct(new Product(null, "Mouse", "Wireless mouse", new BigDecimal("29.99"), 50));
    createProduct(new Product(null, "Keyboard", "Mechanical keyboard", new BigDecimal("99.99"), 25));
  }

  /**
   * Create a new product.
   *
   * @param product product to create
   * @return created product with generated ID
   */
  public Product createProduct(Product product) {
    Long id = idGenerator.getAndIncrement();
    product.setId(id);
    products.put(id, product);
    log.info("Created product: {}", product.getName());
    return product;
  }

  /**
   * Find product by ID.
   *
   * @param id product ID
   * @return Optional containing product if found
   */
  public Optional<Product> findById(Long id) {
    return Optional.ofNullable(products.get(id));
  }

  /**
   * Find all products.
   *
   * @return list of all products
   */
  public List<Product> findAll() {
    return new ArrayList<>(products.values());
  }

  /**
   * Update product.
   *
   * @param id product ID
   * @param updatedProduct updated product data
   * @return updated product
   */
  public Optional<Product> updateProduct(Long id, Product updatedProduct) {
    return findById(id)
        .map(
            existing -> {
              existing.setName(updatedProduct.getName());
              existing.setDescription(updatedProduct.getDescription());
              existing.setPrice(updatedProduct.getPrice());
              existing.setQuantity(updatedProduct.getQuantity());
              log.info("Updated product: {}", id);
              return existing;
            });
  }

  /**
   * Delete product.
   *
   * @param id product ID
   * @return true if deleted, false if not found
   */
  public boolean deleteProduct(Long id) {
    boolean removed = products.remove(id) != null;
    if (removed) {
      log.info("Deleted product: {}", id);
    }
    return removed;
  }

  /**
   * Calculate total inventory value.
   *
   * @return total value of all products
   */
  public BigDecimal calculateTotalValue() {
    return products.values().stream()
        .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /**
   * Check if product is in stock.
   *
   * @param id product ID
   * @return true if in stock
   */
  public boolean isInStock(Long id) {
    return findById(id).map(p -> p.getQuantity() > 0).orElse(false);
  }
}
