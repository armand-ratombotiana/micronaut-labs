package example.micronaut.lesson06.producer;

import example.micronaut.lesson06.model.OrderEvent;
import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;

/**
 * Kafka producer for publishing order events.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>@KafkaClient annotation for producer definition</li>
 *   <li>@Topic annotation for topic specification</li>
 *   <li>@KafkaKey for message key</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@KafkaClient
public interface OrderProducer {

  /**
   * Send order event to 'orders' topic.
   *
   * @param orderId message key (for partitioning)
   * @param event order event to send
   */
  @Topic("orders")
  void sendOrder(@KafkaKey String orderId, OrderEvent event);

  /**
   * Send order event without key.
   *
   * @param event order event to send
   */
  @Topic("orders")
  void sendOrder(OrderEvent event);
}
