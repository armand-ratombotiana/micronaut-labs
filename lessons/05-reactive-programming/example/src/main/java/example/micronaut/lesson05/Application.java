package example.micronaut.lesson05;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 05 - Reactive Programming.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>Reactive programming with Project Reactor (Mono and Flux)</li>
 *   <li>Server-Sent Events (SSE) for real-time streaming</li>
 *   <li>Backpressure handling strategies</li>
 *   <li>Non-blocking I/O operations</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
