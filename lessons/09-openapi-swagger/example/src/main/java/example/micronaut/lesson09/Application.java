package example.micronaut.lesson09;

import io.micronaut.runtime.Micronaut;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;

/**
 * Main application entry point for Lesson 09 - OpenAPI & Swagger.
 *
 * <p>This lesson demonstrates:
 * <ul>
 *   <li>OpenAPI spec generation with annotations</li>
 *   <li>Swagger UI integration</li>
 *   <li>API documentation best practices</li>
 *   <li>Request/response examples</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@OpenAPIDefinition(
    info =
        @Info(
            title = "Book API",
            version = "1.0",
            description = "API for managing books in a library",
            license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT"),
            contact = @Contact(name = "Micronaut Mastery Labs", email = "info@example.com")))
public class Application {

  public static void main(String[] args) {
    Micronaut.run(Application.class, args);
  }
}
