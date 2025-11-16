package example.micronaut.lesson06.producer;

import example.micronaut.lesson06.model.NotificationEvent;
import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.Topic;

/**
 * Kafka producer for publishing notification events.
 *
 * @author Micronaut Mastery Labs
 */
@KafkaClient
public interface NotificationProducer {

  /**
   * Send notification event to 'notifications' topic.
   *
   * @param event notification event to send
   */
  @Topic("notifications")
  void sendNotification(NotificationEvent event);
}
