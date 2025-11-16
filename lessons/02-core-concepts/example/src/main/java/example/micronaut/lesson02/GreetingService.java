package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class GreetingService {

    private final MessageProvider messageProvider;

    public GreetingService(@English MessageProvider messageProvider) {
        this.messageProvider = messageProvider;
        log.info("GreetingService constructed");
    }

    @PostConstruct
    public void init() {
        log.info("GreetingService initialized - PostConstruct called");
    }

    @PreDestroy
    public void cleanup() {
        log.info("GreetingService cleanup - PreDestroy called");
    }

    public String greet(String name) {
        String message = messageProvider.getMessage();
        return String.format("%s, %s!", message, name);
    }
}
