package example.micronaut.lesson17;

import io.micronaut.runtime.Micronaut;

/**
 * Lesson 17: WebSockets
 *
 * Features:
 * - @ServerWebSocket for WebSocket endpoints
 * - @OnOpen, @OnMessage, @OnClose, @OnError
 * - Broadcasting messages
 * - Session management
 * - Chat application example
 */
public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
