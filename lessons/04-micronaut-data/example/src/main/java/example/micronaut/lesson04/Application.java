package example.micronaut.lesson04;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 04 - Micronaut Data.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>JPA entity mapping with annotations</li>
 *   <li>Repository pattern with Micronaut Data</li>
 *   <li>Database configuration (H2 and PostgreSQL)</li>
 *   <li>CRUD operations with JPA repositories</li>
 *   <li>Query method derivation from method names</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  /**
   * Application entry point.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
