package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.Spanish;
import jakarta.inject.Singleton;

@Singleton
@Spanish
public class SpanishMessageProvider implements MessageProvider {

    @Override
    public String getMessage() {
        return "¡Hola desde el proveedor español!";
    }
}
