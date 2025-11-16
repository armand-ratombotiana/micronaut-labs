package example.micronaut.lesson16;

import io.micronaut.runtime.Micronaut;

/**
 * Lesson 16: File Upload and Download
 *
 * Features:
 * - Multipart file upload
 * - File download with streaming
 * - File validation (size, type)
 * - Multiple file uploads
 * - Progress tracking
 */
public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
