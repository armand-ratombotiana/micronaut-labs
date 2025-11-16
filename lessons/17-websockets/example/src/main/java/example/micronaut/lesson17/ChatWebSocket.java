package example.micronaut.lesson17;

import io.micronaut.websocket.WebSocketBroadcaster;
import io.micronaut.websocket.WebSocketSession;
import io.micronaut.websocket.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket server for chat application.
 *
 * Annotations:
 * - @ServerWebSocket: Defines WebSocket endpoint
 * - @OnOpen: Called when connection opens
 * - @OnMessage: Called when message received
 * - @OnClose: Called when connection closes
 * - @OnError: Called on error
 */
@Slf4j
@ServerWebSocket("/chat/{username}")
public class ChatWebSocket {

    private final WebSocketBroadcaster broadcaster;
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public ChatWebSocket(WebSocketBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @OnOpen
    public void onOpen(String username, WebSocketSession session) {
        log.info("User {} connected", username);
        sessions.put(username, session);

        // Broadcast join message
        String joinMessage = username + " joined the chat";
        broadcaster.broadcastSync(joinMessage);
    }

    @OnMessage
    public void onMessage(String username, String message, WebSocketSession session) {
        log.info("Message from {}: {}", username, message);

        // Broadcast message to all connected clients
        String formattedMessage = username + ": " + message;
        broadcaster.broadcastSync(formattedMessage);
    }

    @OnClose
    public void onClose(String username, WebSocketSession session) {
        log.info("User {} disconnected", username);
        sessions.remove(username);

        // Broadcast leave message
        String leaveMessage = username + " left the chat";
        broadcaster.broadcastSync(leaveMessage);
    }

    @OnError
    public void onError(String username, Throwable error) {
        log.error("Error for user {}", username, error);
    }
}
