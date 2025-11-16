package example.micronaut.lesson13.repository;

import example.micronaut.lesson13.model.Product;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory repository for Product entities.
 *
 * Simulates database operations with artificial delays
 * to demonstrate caching benefits.
 */
@Slf4j
@Singleton
public class ProductRepository {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public ProductRepository() {
        initSampleData();
    }

    private void initSampleData() {
        save(new Product(null, "Laptop", "High-performance laptop", new BigDecimal("999.99"), "Electronics", 50));
        save(new Product(null, "Mouse", "Wireless mouse", new BigDecimal("29.99"), "Electronics", 200));
        save(new Product(null, "Keyboard", "Mechanical keyboard", new BigDecimal("89.99"), "Electronics", 150));
        save(new Product(null, "Monitor", "27-inch 4K monitor", new BigDecimal("399.99"), "Electronics", 75));
        save(new Product(null, "Desk", "Adjustable standing desk", new BigDecimal("499.99"), "Furniture", 30));

        log.info("Initialized ProductRepository with {} sample products", products.size());
    }

    /**
     * Simulate slow database operation.
     */
    private void simulateDelay() {
        try {
            Thread.sleep(500); // 500ms delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Product save(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.getAndIncrement());
            product.setCreatedAt(Instant.now());
            product.setUpdatedAt(Instant.now());
            log.info("Creating new product: {} (ID: {})", product.getName(), product.getId());
        } else {
            product.setUpdatedAt(Instant.now());
            log.info("Updating product: {} (ID: {})", product.getName(), product.getId());
        }
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        log.info("Database query: findById({})", id);
        simulateDelay();
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        log.info("Database query: findAll()");
        simulateDelay();
        return new ArrayList<>(products.values());
    }

    public List<Product> findByCategory(String category) {
        log.info("Database query: findByCategory({})", category);
        simulateDelay();
        return products.values().stream()
                .filter(product -> category.equalsIgnoreCase(product.getCategory()))
                .collect(Collectors.toList());
    }

    public List<Product> searchByName(String keyword) {
        log.info("Database query: searchByName({})", keyword);
        simulateDelay();
        return products.values().stream()
                .filter(product -> product.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean deleteById(Long id) {
        Product removed = products.remove(id);
        if (removed != null) {
            log.info("Deleted product: {} (ID: {})", removed.getName(), id);
            return true;
        }
        log.warn("Product not found for deletion: ID {}", id);
        return false;
    }

    public long count() {
        return products.size();
    }

    public void deleteAll() {
        products.clear();
        log.info("Deleted all products");
    }
}
