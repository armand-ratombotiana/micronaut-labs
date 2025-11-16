package example.micronaut.lesson06;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 06 - Messaging with Kafka.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>Kafka producer for publishing events</li>
 *   <li>Kafka consumer for processing events</li>
 *   <li>Event serialization with JSON</li>
 *   <li>Error handling in messaging</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
