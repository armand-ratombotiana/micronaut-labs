package example.micronaut.lesson08;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 08 - Testing Strategies.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>Unit testing with mocks (Mockito)</li>
 *   <li>Integration testing with @MicronautTest</li>
 *   <li>API testing with REST Assured</li>
 *   <li>Test coverage with JaCoCo</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
