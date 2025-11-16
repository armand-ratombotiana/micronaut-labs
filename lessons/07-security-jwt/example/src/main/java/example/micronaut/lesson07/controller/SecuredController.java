package example.micronaut.lesson07.controller;

import example.micronaut.lesson07.model.User;
import example.micronaut.lesson07.model.UserProfile;
import example.micronaut.lesson07.security.InMemoryUserStore;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.security.annotation.Secured;
import io.micronaut.security.authentication.Authentication;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Secured controller demonstrating role-based access control.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/secure")
@RequiredArgsConstructor
public class SecuredController {

  private final InMemoryUserStore userStore;

  /**
   * Get current user profile (requires authentication).
   *
   * <p>GET /api/secure/profile
   *
   * @param authentication current authenticated user
   * @return user profile
   */
  @Get("/profile")
  @Secured("ROLE_USER")
  public UserProfile getProfile(Authentication authentication) {
    String username = authentication.getName();
    log.debug("Fetching profile for user: {}", username);

    User user =
        userStore
            .findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

    return new UserProfile(user.getUsername(), user.getEmail(), user.getRoles());
  }

  /**
   * Admin-only endpoint to list all users.
   *
   * <p>GET /api/secure/admin/users
   *
   * @param authentication current authenticated user
   * @return list of all user profiles
   */
  @Get("/admin/users")
  @Secured("ROLE_ADMIN")
  public List<UserProfile> getAllUsers(Authentication authentication) {
    log.info("Admin {} fetching all users", authentication.getName());

    return userStore.getAllUsers().stream()
        .map(user -> new UserProfile(user.getUsername(), user.getEmail(), user.getRoles()))
        .collect(Collectors.toList());
  }

  /**
   * Public endpoint accessible to all authenticated users.
   *
   * <p>GET /api/secure/public
   *
   * @param authentication current authenticated user
   * @return welcome message
   */
  @Get("/public")
  @Secured("ROLE_USER")
  public String publicEndpoint(Authentication authentication) {
    return "Hello, " + authentication.getName() + "! This is a public secure endpoint.";
  }
}
