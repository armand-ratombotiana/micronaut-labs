package example.micronaut.lesson06.consumer;

import example.micronaut.lesson06.model.NotificationEvent;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.OffsetReset;
import io.micronaut.configuration.kafka.annotation.Topic;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * Kafka consumer for processing notification events.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
@KafkaListener(groupId = "notification-sender", offsetReset = OffsetReset.EARLIEST)
public class NotificationConsumer {

  /**
   * Process incoming notification events.
   *
   * @param event notification event
   */
  @Topic("notifications")
  public void receiveNotification(NotificationEvent event) {
    log.info("Received notification: {}", event);

    // Simulate sending notification
    sendNotification(event);

    log.info("Notification sent: {} to user {}", event.getType(), event.getUserId());
  }

  /**
   * Simulate sending a notification.
   *
   * @param event notification event
   */
  private void sendNotification(NotificationEvent event) {
    switch (event.getType()) {
      case "EMAIL":
        log.debug("Sending email to user {}: {}", event.getUserId(), event.getMessage());
        break;
      case "SMS":
        log.debug("Sending SMS to user {}: {}", event.getUserId(), event.getMessage());
        break;
      case "PUSH":
        log.debug("Sending push notification to user {}: {}", event.getUserId(), event.getMessage());
        break;
      default:
        log.warn("Unknown notification type: {}", event.getType());
    }
  }
}
