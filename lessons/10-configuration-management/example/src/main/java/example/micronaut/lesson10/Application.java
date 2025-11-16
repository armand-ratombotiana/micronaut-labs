package example.micronaut.lesson10;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 10 - Configuration Management.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>Configuration with application.yml and profiles</li>
 *   <li>Environment variables and property placeholders</li>
 *   <li>@ConfigurationProperties for type-safe config</li>
 *   <li>@Value for injecting individual properties</li>
 *   <li>Secret management best practices</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
