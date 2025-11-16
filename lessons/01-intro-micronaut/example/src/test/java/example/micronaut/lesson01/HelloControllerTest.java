package example.micronaut.lesson01;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for HelloController.
 *
 * Demonstrates:
 * - @MicronautTest for integration testing
 * - HttpClient for testing HTTP endpoints
 * - AssertJ for fluent assertions
 */
@MicronautTest
class HelloControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testHelloEndpoint() {
        HttpRequest<String> request = HttpRequest.GET("/hello");
        Map<String, String> body = client.toBlocking().retrieve(request, Map.class);

        assertThat(body).containsKey("message");
        assertThat(body.get("message")).isEqualTo("Hello Micronaut!");
    }
}
