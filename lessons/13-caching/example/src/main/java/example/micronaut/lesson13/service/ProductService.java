package example.micronaut.lesson13.service;

import example.micronaut.lesson13.model.Product;
import example.micronaut.lesson13.repository.ProductRepository;
import io.micronaut.cache.annotation.*;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * Product service with caching annotations.
 *
 * This service demonstrates Micronaut's caching capabilities:
 * - @Cacheable: Cache method results
 * - @CachePut: Update cache entries
 * - @CacheInvalidate: Remove cache entries
 *
 * Cache Benefits:
 * - Reduces database load
 * - Improves response times
 * - Scales read-heavy workloads
 */
@Slf4j
@Singleton
public class ProductService {

    private final ProductRepository productRepository;

    @Inject
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Get product by ID with caching.
     *
     * @Cacheable caches the result based on the 'id' parameter.
     * Subsequent calls with the same ID return cached value without
     * hitting the database.
     *
     * Cache key: product-by-id::${id}
     *
     * @param id product ID
     * @return Optional<Product>
     */
    @Cacheable(value = "product-by-id", parameters = "id")
    public Optional<Product> getProductById(Long id) {
        log.info("SERVICE: Fetching product by ID: {} (cache miss)", id);
        return productRepository.findById(id);
    }

    /**
     * Get all products with caching.
     *
     * @Cacheable without parameters caches the entire result.
     * All calls to this method return the same cached list until invalidated.
     *
     * Cache key: products-all
     *
     * @return List of all products
     */
    @Cacheable("products-all")
    public List<Product> getAllProducts() {
        log.info("SERVICE: Fetching all products (cache miss)");
        return productRepository.findAll();
    }

    /**
     * Get products by category with caching.
     *
     * Cache key: products-by-category::${category}
     *
     * @param category product category
     * @return List of products in category
     */
    @Cacheable(value = "products-by-category", parameters = "category")
    public List<Product> getProductsByCategory(String category) {
        log.info("SERVICE: Fetching products by category: {} (cache miss)", category);
        return productRepository.findByCategory(category);
    }

    /**
     * Search products by name (not cached).
     *
     * Search operations typically shouldn't be cached because:
     * - High cardinality of search terms
     * - Low cache hit rate
     * - Memory consumption
     *
     * @param keyword search keyword
     * @return List of matching products
     */
    public List<Product> searchProducts(String keyword) {
        log.info("SERVICE: Searching products with keyword: {} (not cached)", keyword);
        return productRepository.searchByName(keyword);
    }

    /**
     * Create a new product and invalidate relevant caches.
     *
     * @CacheInvalidate removes cache entries that are now stale.
     * When a new product is created, the "all products" cache is invalidated.
     *
     * @param product product to create
     * @return created product
     */
    @CacheInvalidate(value = "products-all", all = true)
    @CacheInvalidate(value = "products-by-category", parameters = "product.category")
    public Product createProduct(Product product) {
        log.info("SERVICE: Creating product: {}", product.getName());
        Product saved = productRepository.save(product);
        log.info("Cache invalidated: products-all, products-by-category::{}", product.getCategory());
        return saved;
    }

    /**
     * Update a product and update cache.
     *
     * @CachePut updates the cache with the new value.
     * Unlike @Cacheable, the method is always executed and the result
     * is stored in the cache.
     *
     * Also invalidates related caches.
     *
     * @param product product to update
     * @return updated product
     */
    @CachePut(value = "product-by-id", parameters = "product.id")
    @CacheInvalidate(value = "products-all", all = true)
    @CacheInvalidate(value = "products-by-category", parameters = "product.category")
    public Product updateProduct(Product product) {
        log.info("SERVICE: Updating product: {}", product.getId());
        Product updated = productRepository.save(product);
        log.info("Cache updated: product-by-id::{}", product.getId());
        log.info("Cache invalidated: products-all, products-by-category::{}", product.getCategory());
        return updated;
    }

    /**
     * Delete a product and invalidate caches.
     *
     * @CacheInvalidate(all = true) removes all entries from the cache.
     *
     * @param id product ID to delete
     * @return true if deleted
     */
    @CacheInvalidate(value = "product-by-id", parameters = "id")
    @CacheInvalidate(value = "products-all", all = true)
    public boolean deleteProduct(Long id) {
        log.info("SERVICE: Deleting product: {}", id);

        // Get product to know its category before deletion
        Optional<Product> product = productRepository.findById(id);
        boolean deleted = productRepository.deleteById(id);

        if (deleted && product.isPresent()) {
            log.info("Cache invalidated: product-by-id::{}, products-all", id);
            invalidateCategoryCache(product.get().getCategory());
        }

        return deleted;
    }

    /**
     * Manually invalidate category cache.
     *
     * This helper method demonstrates programmatic cache invalidation.
     */
    @CacheInvalidate(value = "products-by-category", parameters = "category")
    public void invalidateCategoryCache(String category) {
        log.info("Cache invalidated: products-by-category::{}", category);
    }

    /**
     * Invalidate all caches.
     *
     * Useful for admin operations or testing.
     */
    @CacheInvalidate(value = "product-by-id", all = true)
    @CacheInvalidate(value = "products-all", all = true)
    @CacheInvalidate(value = "products-by-category", all = true)
    public void invalidateAllCaches() {
        log.info("All caches invalidated");
    }
}
