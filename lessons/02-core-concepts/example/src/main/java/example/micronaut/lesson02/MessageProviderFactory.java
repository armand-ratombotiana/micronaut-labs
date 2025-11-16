package example.micronaut.lesson02;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Property;
import jakarta.inject.Named;

@Factory
public class MessageProviderFactory {

    @Bean
    @Named("configured")
    public MessageProvider configuredProvider(
            @Property(name = "greeting.custom-message",
                      defaultValue = "Hello from config")
            String customMessage) {
        return () -> customMessage;
    }
}
