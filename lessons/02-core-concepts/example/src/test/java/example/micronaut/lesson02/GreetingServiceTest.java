package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest
class GreetingServiceTest {

    @Inject
    GreetingService greetingService;

    @Inject
    @English
    MessageProvider englishProvider;

    @Test
    void testGreetingService() {
        String greeting = greetingService.greet("Alice");
        assertThat(greeting).contains("Hello");
        assertThat(greeting).contains("Alice");
    }

    @Test
    void testEnglishProvider() {
        String message = englishProvider.getMessage();
        assertThat(message).contains("Hello");
    }
}
