package example.micronaut.lesson06.consumer;

import example.micronaut.lesson06.model.OrderEvent;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.OffsetReset;
import io.micronaut.configuration.kafka.annotation.Topic;
import io.micronaut.messaging.annotation.MessageBody;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * Kafka consumer for processing order events.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>@KafkaListener annotation for consumer definition</li>
 *   <li>@Topic annotation for subscribing to topics</li>
 *   <li>Message deserialization</li>
 *   <li>Error handling in consumers</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
@KafkaListener(groupId = "order-processor", offsetReset = OffsetReset.EARLIEST)
public class OrderConsumer {

  private int messagesProcessed = 0;

  /**
   * Process incoming order events.
   *
   * @param event the order event
   */
  @Topic("orders")
  public void receiveOrder(@MessageBody OrderEvent event) {
    log.info("Received order: {}", event);

    try {
      // Simulate order processing
      processOrder(event);
      messagesProcessed++;
      log.info("Successfully processed order: {}", event.getOrderId());
    } catch (Exception e) {
      log.error("Error processing order: {}", event.getOrderId(), e);
      // In production, you might want to send to a dead-letter queue
    }
  }

  /**
   * Simulate order processing logic.
   *
   * @param event order event to process
   */
  private void processOrder(OrderEvent event) {
    // Validate order
    if (event.getAmount() == null || event.getAmount().signum() <= 0) {
      throw new IllegalArgumentException("Invalid order amount");
    }

    // Process order (simulated)
    log.debug(
        "Processing order {} for customer {} - {} x {}",
        event.getOrderId(),
        event.getCustomerId(),
        event.getQuantity(),
        event.getProduct());
  }

  /**
   * Get the number of messages processed (for testing).
   *
   * @return messages processed count
   */
  public int getMessagesProcessed() {
    return messagesProcessed;
  }

  /** Reset counter (for testing). */
  public void resetCounter() {
    messagesProcessed = 0;
  }
}
