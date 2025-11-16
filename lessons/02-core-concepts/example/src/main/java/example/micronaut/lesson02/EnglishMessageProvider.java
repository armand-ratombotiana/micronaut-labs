package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import jakarta.inject.Singleton;

@Singleton
@English
public class EnglishMessageProvider implements MessageProvider {

    @Override
    public String getMessage() {
        return "Hello from English provider!";
    }
}
