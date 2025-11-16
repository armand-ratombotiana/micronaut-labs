package example.micronaut.lesson01;

import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import java.util.Map;

/**
 * Simple REST controller that returns a greeting message.
 *
 * This controller demonstrates:
 * - @Controller annotation for defining REST endpoints
 * - @Get annotation for HTTP GET mapping
 * - Automatic JSON serialization of return values
 */
@Controller("/hello")
public class HelloController {

    /**
     * Returns a simple greeting message in JSON format.
     *
     * @return Map containing greeting message
     */
    @Get
    public Map<String, String> index() {
        return Map.of("message", "Hello Micronaut!");
    }
}
