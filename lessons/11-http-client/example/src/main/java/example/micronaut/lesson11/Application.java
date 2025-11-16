package example.micronaut.lesson11;

import io.micronaut.runtime.Micronaut;

/**
 * Lesson 11 - HTTP Client.
 *
 * Demonstrates declarative and low-level HTTP clients,
 * error handling, retries, and service-to-service communication.
 */
public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
