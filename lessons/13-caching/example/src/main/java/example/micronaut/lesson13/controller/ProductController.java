package example.micronaut.lesson13.controller;

import example.micronaut.lesson13.model.Product;
import example.micronaut.lesson13.service.ProductService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.*;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for Product operations.
 *
 * Demonstrates how caching improves API response times.
 * Check logs to see when cache hits vs cache misses occur.
 *
 * Endpoints:
 * - GET /api/products - Get all products (cached)
 * - GET /api/products/{id} - Get product by ID (cached)
 * - GET /api/products/category/{category} - Get by category (cached)
 * - GET /api/products/search?q=keyword - Search (not cached)
 * - POST /api/products - Create product (invalidates cache)
 * - PUT /api/products/{id} - Update product (updates cache)
 * - DELETE /api/products/{id} - Delete product (invalidates cache)
 * - DELETE /api/products/cache/invalidate - Invalidate all caches
 */
@Slf4j
@Controller("/api/products")
public class ProductController {

    private final ProductService productService;

    @Inject
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get all products (cached).
     *
     * First call: slow (500ms simulated DB delay)
     * Subsequent calls: fast (cached)
     *
     * Example: GET /api/products
     */
    @Get
    public List<Product> getAllProducts() {
        log.info("CONTROLLER: GET all products");
        long startTime = System.currentTimeMillis();

        List<Product> products = productService.getAllProducts();

        long endTime = System.currentTimeMillis();
        log.info("Request completed in {}ms", (endTime - startTime));

        return products;
    }

    /**
     * Get product by ID (cached).
     *
     * Example: GET /api/products/1
     */
    @Get("/{id}")
    public HttpResponse<Product> getProductById(@PathVariable Long id) {
        log.info("CONTROLLER: GET product by ID: {}", id);
        long startTime = System.currentTimeMillis();

        Optional<Product> product = productService.getProductById(id);

        long endTime = System.currentTimeMillis();
        log.info("Request completed in {}ms", (endTime - startTime));

        return product
                .map(HttpResponse::ok)
                .orElse(HttpResponse.notFound());
    }

    /**
     * Get products by category (cached).
     *
     * Example: GET /api/products/category/Electronics
     */
    @Get("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable String category) {
        log.info("CONTROLLER: GET products by category: {}", category);
        long startTime = System.currentTimeMillis();

        List<Product> products = productService.getProductsByCategory(category);

        long endTime = System.currentTimeMillis();
        log.info("Request completed in {}ms", (endTime - startTime));

        return products;
    }

    /**
     * Search products by keyword (NOT cached).
     *
     * Example: GET /api/products/search?q=laptop
     */
    @Get("/search")
    public List<Product> searchProducts(@QueryValue String q) {
        log.info("CONTROLLER: Search products with keyword: {}", q);
        long startTime = System.currentTimeMillis();

        List<Product> products = productService.searchProducts(q);

        long endTime = System.currentTimeMillis();
        log.info("Request completed in {}ms (not cached)", (endTime - startTime));

        return products;
    }

    /**
     * Create a new product (invalidates caches).
     *
     * Example: POST /api/products
     * {
     *   "name": "New Product",
     *   "price": 99.99,
     *   "category": "Electronics"
     * }
     */
    @Post
    @Status(HttpStatus.CREATED)
    public Product createProduct(@Valid @Body Product product) {
        log.info("CONTROLLER: Create product: {}", product.getName());
        return productService.createProduct(product);
    }

    /**
     * Update a product (updates cache).
     *
     * Example: PUT /api/products/1
     */
    @Put("/{id}")
    public HttpResponse<Product> updateProduct(@PathVariable Long id, @Valid @Body Product product) {
        log.info("CONTROLLER: Update product: {}", id);

        // Ensure ID matches
        product.setId(id);

        // Check if product exists
        Optional<Product> existing = productService.getProductById(id);
        if (existing.isEmpty()) {
            return HttpResponse.notFound();
        }

        Product updated = productService.updateProduct(product);
        return HttpResponse.ok(updated);
    }

    /**
     * Delete a product (invalidates caches).
     *
     * Example: DELETE /api/products/1
     */
    @Delete("/{id}")
    public HttpResponse<Void> deleteProduct(@PathVariable Long id) {
        log.info("CONTROLLER: Delete product: {}", id);

        boolean deleted = productService.deleteProduct(id);
        if (deleted) {
            return HttpResponse.noContent();
        } else {
            return HttpResponse.notFound();
        }
    }

    /**
     * Invalidate all caches (admin endpoint).
     *
     * Useful for testing or when you need to force cache refresh.
     *
     * Example: DELETE /api/products/cache/invalidate
     */
    @Delete("/cache/invalidate")
    public HttpResponse<String> invalidateAllCaches() {
        log.info("CONTROLLER: Invalidating all caches");
        productService.invalidateAllCaches();
        return HttpResponse.ok("All caches invalidated");
    }
}
