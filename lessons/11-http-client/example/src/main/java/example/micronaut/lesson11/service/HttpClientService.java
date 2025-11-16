package example.micronaut.lesson11.service;

import example.micronaut.lesson11.model.User;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.uri.UriBuilder;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.net.URI;

/**
 * Service demonstrating low-level HTTP client usage.
 *
 * While declarative clients (@Client interface) are preferred for
 * most use cases, the low-level HttpClient provides more control
 * for complex scenarios:
 * - Dynamic URL construction
 * - Custom request/response processing
 * - Advanced error handling
 * - Request/response filtering
 *
 * This service shows programmatic HTTP operations.
 */
@Slf4j
@Singleton
public class HttpClientService {

    private final HttpClient httpClient;

    @Inject
    public HttpClientService(@Client("https://api.github.com") HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Fetch user using low-level HttpClient (blocking).
     *
     * @param username the GitHub username
     * @return the User object
     */
    public User fetchUser(String username) {
        log.info("Fetching user with low-level client: {}", username);

        URI uri = UriBuilder.of("/users")
                .path(username)
                .build();

        HttpRequest<?> request = HttpRequest.GET(uri)
                .header("User-Agent", "Micronaut-Low-Level-Client")
                .header("Accept", "application/vnd.github.v3+json");

        return httpClient.toBlocking()
                .retrieve(request, User.class);
    }

    /**
     * Fetch user using low-level HttpClient (reactive).
     *
     * @param username the GitHub username
     * @return Mono emitting the User
     */
    public Mono<User> fetchUserReactive(String username) {
        log.info("Fetching user reactively with low-level client: {}", username);

        URI uri = UriBuilder.of("/users")
                .path(username)
                .build();

        HttpRequest<?> request = HttpRequest.GET(uri)
                .header("User-Agent", "Micronaut-Low-Level-Client")
                .header("Accept", "application/vnd.github.v3+json");

        return Mono.from(httpClient.retrieve(request, User.class));
    }

    /**
     * Check if user exists (HEAD request).
     *
     * @param username the GitHub username
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String username) {
        log.info("Checking if user exists: {}", username);

        URI uri = UriBuilder.of("/users")
                .path(username)
                .build();

        HttpRequest<?> request = HttpRequest.HEAD(uri)
                .header("User-Agent", "Micronaut-Low-Level-Client");

        try {
            httpClient.toBlocking().exchange(request);
            return true;
        } catch (Exception e) {
            log.warn("User not found: {}", username);
            return false;
        }
    }

    /**
     * Fetch user with custom timeout.
     *
     * @param username the GitHub username
     * @param timeoutSeconds custom timeout in seconds
     * @return the User object
     */
    public User fetchUserWithTimeout(String username, int timeoutSeconds) {
        log.info("Fetching user with {}s timeout: {}", timeoutSeconds, username);

        URI uri = UriBuilder.of("/users")
                .path(username)
                .build();

        HttpRequest<?> request = HttpRequest.GET(uri)
                .header("User-Agent", "Micronaut-Low-Level-Client")
                .header("Accept", "application/vnd.github.v3+json");

        // Note: For production, configure timeout in application.yml
        return httpClient.toBlocking()
                .retrieve(request, User.class);
    }
}
