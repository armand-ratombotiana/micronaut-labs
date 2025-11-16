package example.micronaut.lesson07.controller;

import example.micronaut.lesson07.model.LoginRequest;
import example.micronaut.lesson07.model.User;
import example.micronaut.lesson07.security.InMemoryUserStore;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.UsernamePasswordCredentials;
import io.micronaut.security.rules.SecurityRule;
import io.micronaut.security.token.generator.TokenGenerator;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Authentication controller for login operations.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final InMemoryUserStore userStore;
  private final TokenGenerator tokenGenerator;

  /**
   * Login endpoint - returns JWT token on successful authentication.
   *
   * <p>POST /api/auth/login
   *
   * @param request login credentials
   * @return JWT access token
   */
  @Post("/login")
  @Secured(SecurityRule.IS_ANONYMOUS)
  public HttpResponse<?> login(@Valid @Body LoginRequest request) {
    log.info("Login attempt for user: {}", request.getUsername());

    if (!userStore.validateCredentials(request.getUsername(), request.getPassword())) {
      log.warn("Invalid credentials for user: {}", request.getUsername());
      return HttpResponse.unauthorized();
    }

    User user =
        userStore
            .findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Generate JWT token
    var token =
        tokenGenerator.generateToken(
            Map.of("username", user.getUsername(), "roles", user.getRoles()));

    if (token.isEmpty()) {
      log.error("Failed to generate token for user: {}", request.getUsername());
      return HttpResponse.serverError();
    }

    log.info("User logged in successfully: {}", request.getUsername());

    return HttpResponse.ok(
        Map.of(
            "access_token", token.get(),
            "token_type", "Bearer",
            "username", user.getUsername()));
  }
}
