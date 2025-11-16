package example.micronaut.lesson13;

import example.micronaut.lesson13.model.Product;
import example.micronaut.lesson13.service.ProductService;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for ProductController.
 */
@Slf4j
@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductControllerTest {

    @Inject
    @Client("/")
    private HttpClient client;

    @Inject
    private ProductService productService;

    @BeforeEach
    void setUp() {
        // Clear caches before each test
        productService.invalidateAllCaches();
    }

    @Test
    @DisplayName("Should get all products with caching benefits")
    void testGetAllProducts() {
        // When - First request (cache miss)
        long startTime1 = System.currentTimeMillis();
        var response1 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products"),
                Product[].class
        );
        long duration1 = System.currentTimeMillis() - startTime1;

        // Then
        assertThat(response1.getStatus()).isEqualTo(HttpStatus.OK);
        Product[] products1 = response1.body();
        assertThat(products1).isNotEmpty();
        log.info("First request took {}ms", duration1);

        // When - Second request (cache hit)
        long startTime2 = System.currentTimeMillis();
        var response2 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products"),
                Product[].class
        );
        long duration2 = System.currentTimeMillis() - startTime2;

        // Then - Should be much faster
        assertThat(response2.getStatus()).isEqualTo(HttpStatus.OK);
        Product[] products2 = response2.body();
        assertThat(products2).hasSameSizeAs(products1);
        assertThat(duration2).isLessThan(duration1);
        log.info("Second request took {}ms (cached, speedup: {}x)",
                duration2, (double) duration1 / duration2);
    }

    @Test
    @DisplayName("Should get product by ID with caching")
    void testGetProductById() {
        // When - First request
        long startTime1 = System.currentTimeMillis();
        var response1 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        long duration1 = System.currentTimeMillis() - startTime1;

        // Then
        assertThat(response1.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(response1.body()).isNotNull();
        assertThat(response1.body().getId()).isEqualTo(1L);

        // When - Second request (cached)
        long startTime2 = System.currentTimeMillis();
        var response2 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        long duration2 = System.currentTimeMillis() - startTime2;

        // Then - Much faster
        assertThat(response2.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(duration2).isLessThan(duration1 / 5); // At least 5x faster
        log.info("Cached request: {}ms vs {}ms ({}x faster)",
                duration2, duration1, duration1 / duration2);
    }

    @Test
    @DisplayName("Should get products by category with caching")
    void testGetProductsByCategory() {
        // When - First request
        long startTime1 = System.currentTimeMillis();
        var response1 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/category/Electronics"),
                Product[].class
        );
        long duration1 = System.currentTimeMillis() - startTime1;

        // Then
        assertThat(response1.getStatus()).isEqualTo(HttpStatus.OK);
        Product[] products = response1.body();
        assertThat(products).isNotEmpty();
        assertThat(products[0].getCategory()).isEqualTo("Electronics");

        // When - Second request (cached)
        long startTime2 = System.currentTimeMillis();
        var response2 = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/category/Electronics"),
                Product[].class
        );
        long duration2 = System.currentTimeMillis() - startTime2;

        // Then
        assertThat(response2.getStatus()).isEqualTo(HttpStatus.OK);
        assertThat(duration2).isLessThan(100);
        log.info("Category cache: {}ms -> {}ms", duration1, duration2);
    }

    @Test
    @DisplayName("Should create product and invalidate cache")
    void testCreateProduct() {
        // Given - Prime the cache
        var initialResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products"),
                Product[].class
        );
        int initialCount = initialResponse.body().length;

        // Verify cache is working
        long cachedStart = System.currentTimeMillis();
        client.toBlocking().exchange(HttpRequest.GET("/api/products"), Product[].class);
        long cachedDuration = System.currentTimeMillis() - cachedStart;
        assertThat(cachedDuration).isLessThan(100); // Cached

        // When - Create new product
        Product newProduct = new Product();
        newProduct.setName("Test Product");
        newProduct.setPrice(new BigDecimal("199.99"));
        newProduct.setCategory("Electronics");
        newProduct.setStockQuantity(50);

        var createResponse = client.toBlocking().exchange(
                HttpRequest.POST("/api/products", newProduct),
                Product.class
        );

        // Then
        assertThat(createResponse.getStatus()).isEqualTo(HttpStatus.CREATED);

        // Verify cache was invalidated (next call should be slow)
        long afterCreateStart = System.currentTimeMillis();
        var afterResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products"),
                Product[].class
        );
        long afterCreateDuration = System.currentTimeMillis() - afterCreateStart;

        assertThat(afterResponse.body().length).isEqualTo(initialCount + 1);
        assertThat(afterCreateDuration).isGreaterThan(400); // Cache invalidated
        log.info("Cache invalidated after create: took {}ms", afterCreateDuration);
    }

    @Test
    @DisplayName("Should update product and update cache")
    void testUpdateProduct() {
        // Given - Get product (will be cached)
        var getResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        Product product = getResponse.body();
        assertThat(product).isNotNull();

        // When - Update product
        product.setName("Updated Product");
        product.setPrice(new BigDecimal("299.99"));

        var updateResponse = client.toBlocking().exchange(
                HttpRequest.PUT("/api/products/1", product),
                Product.class
        );

        // Then
        assertThat(updateResponse.getStatus()).isEqualTo(HttpStatus.OK);

        // Verify cache was updated (should be fast AND have new value)
        long cachedStart = System.currentTimeMillis();
        var cachedResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        long cachedDuration = System.currentTimeMillis() - cachedStart;

        assertThat(cachedResponse.body().getName()).isEqualTo("Updated Product");
        assertThat(cachedDuration).isLessThan(100); // Still cached
        log.info("Cache updated: retrieved in {}ms", cachedDuration);
    }

    @Test
    @DisplayName("Should delete product and invalidate cache")
    void testDeleteProduct() {
        // Given - Get product
        var getResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        assertThat(getResponse.getStatus()).isEqualTo(HttpStatus.OK);

        // Verify cached
        long cachedStart = System.currentTimeMillis();
        client.toBlocking().exchange(HttpRequest.GET("/api/products/1"), Product.class);
        long cachedDuration = System.currentTimeMillis() - cachedStart;
        assertThat(cachedDuration).isLessThan(100);

        // When - Delete product
        var deleteResponse = client.toBlocking().exchange(
                HttpRequest.DELETE("/api/products/1"),
                String.class
        );

        // Then
        assertThat(deleteResponse.getStatus()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify product is gone
        var notFoundResponse = client.toBlocking().exchange(
                HttpRequest.GET("/api/products/1"),
                Product.class
        );
        assertThat(notFoundResponse.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Should manually invalidate all caches")
    void testInvalidateAllCaches() {
        // Given - Prime caches
        client.toBlocking().exchange(HttpRequest.GET("/api/products/1"), Product.class);
        client.toBlocking().exchange(HttpRequest.GET("/api/products"), Product[].class);

        // Verify caches work
        long cachedStart = System.currentTimeMillis();
        client.toBlocking().exchange(HttpRequest.GET("/api/products"), Product[].class);
        long cachedDuration = System.currentTimeMillis() - cachedStart;
        assertThat(cachedDuration).isLessThan(100);

        // When - Invalidate all caches
        var invalidateResponse = client.toBlocking().exchange(
                HttpRequest.DELETE("/api/products/cache/invalidate"),
                String.class
        );

        // Then
        assertThat(invalidateResponse.getStatus()).isEqualTo(HttpStatus.OK);

        // Verify caches were cleared (next call should be slow)
        long afterInvalidateStart = System.currentTimeMillis();
        client.toBlocking().exchange(HttpRequest.GET("/api/products"), Product[].class);
        long afterInvalidateDuration = System.currentTimeMillis() - afterInvalidateStart;

        assertThat(afterInvalidateDuration).isGreaterThan(400);
        log.info("Cache invalidated: took {}ms", afterInvalidateDuration);
    }

    @Test
    @DisplayName("Search should not be cached")
    void testSearchNotCached() {
        // When - Search twice
        long time1 = System.currentTimeMillis();
        client.toBlocking().exchange(
                HttpRequest.GET("/api/products/search?q=Laptop"),
                Product[].class
        );
        long duration1 = System.currentTimeMillis() - time1;

        long time2 = System.currentTimeMillis();
        client.toBlocking().exchange(
                HttpRequest.GET("/api/products/search?q=Laptop"),
                Product[].class
        );
        long duration2 = System.currentTimeMillis() - time2;

        // Then - Both should be slow (not cached)
        assertThat(duration1).isGreaterThan(400);
        assertThat(duration2).isGreaterThan(400);
        log.info("Search not cached: {}ms and {}ms", duration1, duration2);
    }
}
