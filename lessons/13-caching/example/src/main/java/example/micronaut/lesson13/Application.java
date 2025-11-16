package example.micronaut.lesson13;

import io.micronaut.runtime.Micronaut;

/**
 * Main application class for Lesson 13: Caching.
 *
 * This lesson demonstrates Micronaut's caching capabilities:
 * - @Cacheable for caching method results
 * - @CachePut for updating cache entries
 * - @CacheInvalidate for removing cache entries
 * - Caffeine (in-memory) cache provider
 * - Redis cache provider (optional)
 * - Cache configuration and TTL
 * - Cache metrics and monitoring
 *
 * To run:
 * ./mvnw mn:run
 */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
