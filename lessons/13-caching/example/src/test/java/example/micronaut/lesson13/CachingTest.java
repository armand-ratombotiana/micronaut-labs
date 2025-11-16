package example.micronaut.lesson13;

import example.micronaut.lesson13.model.Product;
import example.micronaut.lesson13.service.ProductService;
import io.micronaut.cache.CacheManager;
import io.micronaut.cache.SyncCache;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for caching functionality.
 *
 * These tests verify that caching works correctly:
 * - Cache hits reduce execution time
 * - Cache invalidation works
 * - Cache updates work
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CachingTest {

    @Inject
    private ProductService productService;

    @Inject
    private CacheManager<Object> cacheManager;

    @BeforeEach
    void setUp() {
        // Clear all caches before each test
        productService.invalidateAllCaches();
    }

    @Nested
    @DisplayName("@Cacheable Tests")
    class CacheableTests {

        @Test
        @DisplayName("Should cache product by ID")
        void testCacheProductById() {
            // Given
            Long productId = 1L;

            // When - First call (cache miss)
            long startTime1 = System.currentTimeMillis();
            Optional<Product> product1 = productService.getProductById(productId);
            long duration1 = System.currentTimeMillis() - startTime1;

            // Then - Should take ~500ms (simulated DB delay)
            assertThat(product1).isPresent();
            assertThat(duration1).isGreaterThan(400);
            log.info("First call took {}ms (cache miss)", duration1);

            // When - Second call (cache hit)
            long startTime2 = System.currentTimeMillis();
            Optional<Product> product2 = productService.getProductById(productId);
            long duration2 = System.currentTimeMillis() - startTime2;

            // Then - Should be much faster (< 50ms)
            assertThat(product2).isPresent();
            assertThat(product2.get().getId()).isEqualTo(product1.get().getId());
            assertThat(duration2).isLessThan(50);
            log.info("Second call took {}ms (cache hit)", duration2);

            // Verify cache contains the entry
            SyncCache<Object> cache = cacheManager.getCache("product-by-id").get();
            assertThat(cache.get(productId, Product.class)).isPresent();
        }

        @Test
        @DisplayName("Should cache all products")
        void testCacheAllProducts() {
            // When - First call
            long startTime1 = System.currentTimeMillis();
            List<Product> products1 = productService.getAllProducts();
            long duration1 = System.currentTimeMillis() - startTime1;

            // Then
            assertThat(products1).isNotEmpty();
            assertThat(duration1).isGreaterThan(400);
            log.info("First getAllProducts took {}ms", duration1);

            // When - Second call
            long startTime2 = System.currentTimeMillis();
            List<Product> products2 = productService.getAllProducts();
            long duration2 = System.currentTimeMillis() - startTime2;

            // Then - Should be cached
            assertThat(products2).hasSize(products1.size());
            assertThat(duration2).isLessThan(50);
            log.info("Second getAllProducts took {}ms (cached)", duration2);
        }

        @Test
        @DisplayName("Should cache products by category")
        void testCacheByCategory() {
            // Given
            String category = "Electronics";

            // When - First call
            long startTime1 = System.currentTimeMillis();
            List<Product> products1 = productService.getProductsByCategory(category);
            long duration1 = System.currentTimeMillis() - startTime1;

            // Then
            assertThat(products1).isNotEmpty();
            assertThat(duration1).isGreaterThan(400);

            // When - Second call with same category
            long startTime2 = System.currentTimeMillis();
            List<Product> products2 = productService.getProductsByCategory(category);
            long duration2 = System.currentTimeMillis() - startTime2;

            // Then - Should be cached
            assertThat(products2).hasSize(products1.size());
            assertThat(duration2).isLessThan(50);
            log.info("Category cache hit: {}ms vs {}ms", duration2, duration1);
        }

        @Test
        @DisplayName("Should cache different categories separately")
        void testDifferentCategoriesCachedSeparately() {
            // When - Fetch two different categories
            List<Product> electronics = productService.getProductsByCategory("Electronics");
            List<Product> furniture = productService.getProductsByCategory("Furniture");

            // Then - Should have different results
            assertThat(electronics).isNotEmpty();
            assertThat(furniture).isNotEmpty();
            assertThat(electronics.size()).isNotEqualTo(furniture.size());

            // When - Fetch again (should be cached)
            long startTime = System.currentTimeMillis();
            List<Product> electronicsCached = productService.getProductsByCategory("Electronics");
            long duration = System.currentTimeMillis() - startTime;

            // Then
            assertThat(electronicsCached).hasSize(electronics.size());
            assertThat(duration).isLessThan(50);
        }
    }

    @Nested
    @DisplayName("@CacheInvalidate Tests")
    class CacheInvalidateTests {

        @Test
        @DisplayName("Should invalidate cache when creating product")
        void testCacheInvalidationOnCreate() {
            // Given - Prime the cache
            List<Product> productsBefore = productService.getAllProducts();
            int sizeBefore = productsBefore.size();

            // When - Create new product (should invalidate cache)
            Product newProduct = new Product();
            newProduct.setName("New Cached Product");
            newProduct.setPrice(new BigDecimal("99.99"));
            newProduct.setCategory("Electronics");
            newProduct.setStockQuantity(10);

            productService.createProduct(newProduct);

            // Then - Next call should fetch fresh data
            long startTime = System.currentTimeMillis();
            List<Product> productsAfter = productService.getAllProducts();
            long duration = System.currentTimeMillis() - startTime;

            assertThat(productsAfter).hasSize(sizeBefore + 1);
            assertThat(duration).isGreaterThan(400); // Cache was invalidated
            log.info("Cache was invalidated, took {}ms", duration);
        }

        @Test
        @DisplayName("Should invalidate cache when deleting product")
        void testCacheInvalidationOnDelete() {
            // Given - Prime the cache
            Optional<Product> product = productService.getProductById(1L);
            assertThat(product).isPresent();

            // Verify it's cached
            long startTime1 = System.currentTimeMillis();
            productService.getProductById(1L);
            long duration1 = System.currentTimeMillis() - startTime1;
            assertThat(duration1).isLessThan(50); // Cached

            // When - Delete product
            productService.deleteProduct(1L);

            // Then - Cache should be invalidated
            SyncCache<Object> cache = cacheManager.getCache("product-by-id").get();
            assertThat(cache.get(1L, Product.class)).isEmpty();
        }

        @Test
        @DisplayName("Should manually invalidate all caches")
        void testManualCacheInvalidation() {
            // Given - Prime multiple caches
            productService.getProductById(1L);
            productService.getAllProducts();
            productService.getProductsByCategory("Electronics");

            // Verify caches are populated
            SyncCache<Object> productCache = cacheManager.getCache("product-by-id").get();
            SyncCache<Object> allCache = cacheManager.getCache("products-all").get();
            SyncCache<Object> categoryCache = cacheManager.getCache("products-by-category").get();

            assertThat(productCache.get(1L, Product.class)).isPresent();

            // When - Invalidate all caches
            productService.invalidateAllCaches();

            // Then - All caches should be empty
            assertThat(productCache.get(1L, Product.class)).isEmpty();
        }
    }

    @Nested
    @DisplayName("@CachePut Tests")
    class CachePutTests {

        @Test
        @DisplayName("Should update cache when updating product")
        void testCacheUpdateOnProductUpdate() {
            // Given - Get product (will be cached)
            Optional<Product> original = productService.getProductById(1L);
            assertThat(original).isPresent();

            String originalName = original.get().getName();

            // When - Update product
            Product updated = original.get();
            updated.setName("Updated Product Name");
            productService.updateProduct(updated);

            // Then - Cache should have updated value
            long startTime = System.currentTimeMillis();
            Optional<Product> fromCache = productService.getProductById(1L);
            long duration = System.currentTimeMillis() - startTime;

            assertThat(fromCache).isPresent();
            assertThat(fromCache.get().getName()).isEqualTo("Updated Product Name");
            assertThat(fromCache.get().getName()).isNotEqualTo(originalName);
            assertThat(duration).isLessThan(50); // Should be from cache
            log.info("Cache was updated, retrieval took {}ms", duration);
        }
    }

    @Nested
    @DisplayName("Non-Cached Operations")
    class NonCachedTests {

        @Test
        @DisplayName("Search should not be cached")
        void testSearchNotCached() {
            // When - Search twice with same keyword
            long startTime1 = System.currentTimeMillis();
            List<Product> results1 = productService.searchProducts("Laptop");
            long duration1 = System.currentTimeMillis() - startTime1;

            long startTime2 = System.currentTimeMillis();
            List<Product> results2 = productService.searchProducts("Laptop");
            long duration2 = System.currentTimeMillis() - startTime2;

            // Then - Both should take similar time (not cached)
            assertThat(results1).hasSize(results2.size());
            assertThat(duration1).isGreaterThan(400);
            assertThat(duration2).isGreaterThan(400);
            log.info("Search not cached: {}ms and {}ms", duration1, duration2);
        }
    }
}
