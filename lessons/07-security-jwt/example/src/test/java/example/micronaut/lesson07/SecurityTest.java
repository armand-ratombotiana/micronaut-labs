package example.micronaut.lesson07;

import static org.assertj.core.api.Assertions.*;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests for JWT security.
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
class SecurityTest {

  @Inject
  @Client("/")
  HttpClient client;

  @Test
  void testLoginWithValidCredentials() {
    // Given
    Map<String, String> credentials = Map.of("username", "user", "password", "user123");

    // When
    HttpResponse<Map> response =
        client.toBlocking().exchange(HttpRequest.POST("/api/auth/login", credentials), Map.class);

    // Then
    assertThat(response.getStatus()).isEqualTo(HttpStatus.OK);
    assertThat(response.body()).containsKeys("access_token", "token_type", "username");
    assertThat(response.body().get("token_type")).isEqualTo("Bearer");
    assertThat(response.body().get("username")).isEqualTo("user");
  }

  @Test
  void testLoginWithInvalidCredentials() {
    // Given
    Map<String, String> credentials = Map.of("username", "user", "password", "wrongpassword");

    // When & Then
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(HttpRequest.POST("/api/auth/login", credentials), Map.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
            });
  }

  @Test
  void testAccessSecuredEndpointWithoutToken() {
    // When & Then
    assertThatThrownBy(
            () -> client.toBlocking().exchange(HttpRequest.GET("/api/secure/profile"), String.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
            });
  }

  @Test
  void testAccessSecuredEndpointWithToken() {
    // Given - login to get token
    Map<String, String> credentials = Map.of("username", "user", "password", "user123");
    Map loginResponse =
        client
            .toBlocking()
            .retrieve(HttpRequest.POST("/api/auth/login", credentials), Map.class);
    String token = (String) loginResponse.get("access_token");

    // When - access secured endpoint with token
    Map profile =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.GET("/api/secure/profile")
                    .bearerAuth(token),
                Map.class);

    // Then
    assertThat(profile).containsKeys("username", "email", "roles");
    assertThat(profile.get("username")).isEqualTo("user");
  }

  @Test
  void testAdminEndpointWithUserRole() {
    // Given - login as regular user
    Map<String, String> credentials = Map.of("username", "user", "password", "user123");
    Map loginResponse =
        client
            .toBlocking()
            .retrieve(HttpRequest.POST("/api/auth/login", credentials), Map.class);
    String token = (String) loginResponse.get("access_token");

    // When & Then - try to access admin endpoint
    assertThatThrownBy(
            () ->
                client
                    .toBlocking()
                    .exchange(
                        HttpRequest.GET("/api/secure/admin/users").bearerAuth(token),
                        String.class))
        .isInstanceOf(HttpClientResponseException.class)
        .satisfies(
            e -> {
              HttpClientResponseException ex = (HttpClientResponseException) e;
              assertThat(ex.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
            });
  }

  @Test
  void testAdminEndpointWithAdminRole() {
    // Given - login as admin
    Map<String, String> credentials = Map.of("username", "admin", "password", "admin123");
    Map loginResponse =
        client
            .toBlocking()
            .retrieve(HttpRequest.POST("/api/auth/login", credentials), Map.class);
    String token = (String) loginResponse.get("access_token");

    // When - access admin endpoint
    var users =
        client
            .toBlocking()
            .retrieve(
                HttpRequest.GET("/api/secure/admin/users").bearerAuth(token),
                Object.class);

    // Then
    assertThat(users).isNotNull();
  }
}
