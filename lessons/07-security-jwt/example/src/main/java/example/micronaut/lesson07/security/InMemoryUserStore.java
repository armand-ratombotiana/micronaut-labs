package example.micronaut.lesson07.security;

import example.micronaut.lesson07.model.User;
import jakarta.inject.Singleton;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * In-memory user storage for demonstration purposes.
 *
 * <p>In production, use a database for user storage.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
public class InMemoryUserStore {

  private final Map<String, User> users = new ConcurrentHashMap<>();
  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public InMemoryUserStore() {
    // Initialize with demo users
    createUser("admin", "admin123", "admin@example.com", Set.of("ROLE_ADMIN", "ROLE_USER"));
    createUser("user", "user123", "user@example.com", Set.of("ROLE_USER"));
    createUser("guest", "guest123", "guest@example.com", Set.of("ROLE_GUEST"));

    log.info("Initialized user store with {} users", users.size());
  }

  /**
   * Create a new user with encoded password.
   *
   * @param username username
   * @param rawPassword plain text password
   * @param email email
   * @param roles user roles
   */
  public void createUser(String username, String rawPassword, String email, Set<String> roles) {
    String encodedPassword = passwordEncoder.encode(rawPassword);
    User user = new User(username, encodedPassword, email, roles, true);
    users.put(username, user);
    log.debug("Created user: {}", username);
  }

  /**
   * Find user by username.
   *
   * @param username username to search
   * @return Optional containing user if found
   */
  public Optional<User> findByUsername(String username) {
    return Optional.ofNullable(users.get(username));
  }

  /**
   * Validate user credentials.
   *
   * @param username username
   * @param rawPassword plain text password
   * @return true if credentials are valid
   */
  public boolean validateCredentials(String username, String rawPassword) {
    return findByUsername(username)
        .map(
            user -> {
              if (!user.isEnabled()) {
                log.warn("User account disabled: {}", username);
                return false;
              }
              boolean matches = passwordEncoder.matches(rawPassword, user.getPassword());
              if (matches) {
                log.debug("Credentials validated for user: {}", username);
              } else {
                log.warn("Invalid password for user: {}", username);
              }
              return matches;
            })
        .orElseGet(
            () -> {
              log.warn("User not found: {}", username);
              return false;
            });
  }

  /**
   * Get all users (for admin purposes).
   *
   * @return collection of all users
   */
  public Collection<User> getAllUsers() {
    return new ArrayList<>(users.values());
  }
}
