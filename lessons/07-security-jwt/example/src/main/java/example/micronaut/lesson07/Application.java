package example.micronaut.lesson07;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 07 - Security with JWT.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>JWT token generation and validation</li>
 *   <li>User authentication with username/password</li>
 *   <li>Protected endpoints with @Secured</li>
 *   <li>Role-based access control (RBAC)</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
