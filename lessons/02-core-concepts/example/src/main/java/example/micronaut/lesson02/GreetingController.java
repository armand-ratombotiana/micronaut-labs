package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import example.micronaut.lesson02.qualifiers.Spanish;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import jakarta.inject.Named;

import java.util.Map;
import java.util.Optional;

@Controller("/greet")
public class GreetingController {

    private final GreetingService greetingService;
    private final MessageProvider englishProvider;
    private final MessageProvider spanishProvider;
    private final MessageProvider configuredProvider;

    public GreetingController(
            GreetingService greetingService,
            @English MessageProvider englishProvider,
            @Spanish MessageProvider spanishProvider,
            @Named("configured") MessageProvider configuredProvider) {

        this.greetingService = greetingService;
        this.englishProvider = englishProvider;
        this.spanishProvider = spanishProvider;
        this.configuredProvider = configuredProvider;
    }

    @Get
    public Map<String, String> greet(
            @QueryValue Optional<String> name,
            @QueryValue Optional<String> lang) {

        String userName = name.orElse("World");
        String language = lang.orElse("service");

        String message = switch (language.toLowerCase()) {
            case "english" -> englishProvider.getMessage() + ", " + userName + "!";
            case "spanish" -> spanishProvider.getMessage() + ", " + userName + "!";
            case "config" -> configuredProvider.getMessage() + ", " + userName + "!";
            default -> greetingService.greet(userName);
        };

        return Map.of(
            "message", message,
            "language", language
        );
    }
}
