package example.micronaut.lesson01;

import io.micronaut.runtime.Micronaut;

/**
 * Main application entry point for Lesson 01.
 *
 * This class bootstraps the Micronaut application context and starts the HTTP server.
 */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
