package example.micronaut.lesson06;

import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.*;

import example.micronaut.lesson06.consumer.OrderConsumer;
import example.micronaut.lesson06.model.OrderEvent;
import example.micronaut.lesson06.producer.OrderProducer;
import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.micronaut.test.support.TestPropertyProvider;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/**
 * Integration tests for Kafka messaging.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>Testing Kafka with Testcontainers</li>
 *   <li>Verifying producer-consumer flow</li>
 *   <li>Async testing with Awaitility</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
@Testcontainers
class OrderMessagingTest implements TestPropertyProvider {

  @Container
  static final KafkaContainer kafka =
      new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

  @Inject OrderProducer orderProducer;

  @Inject OrderConsumer orderConsumer;

  @BeforeEach
  void setUp() {
    orderConsumer.resetCounter();
  }

  @Test
  void testOrderProducerAndConsumer() {
    // Given
    String orderId = UUID.randomUUID().toString();
    OrderEvent event =
        new OrderEvent(
            orderId,
            "customer-123",
            "Laptop",
            2,
            new BigDecimal("2999.99"),
            "PENDING",
            Instant.now());

    // When
    orderProducer.sendOrder(orderId, event);

    // Then - wait for consumer to process
    await()
        .atMost(Duration.ofSeconds(10))
        .untilAsserted(() -> assertThat(orderConsumer.getMessagesProcessed()).isGreaterThan(0));

    assertThat(orderConsumer.getMessagesProcessed()).isEqualTo(1);
  }

  @Test
  void testMultipleOrders() {
    // Given
    int orderCount = 5;

    // When
    for (int i = 0; i < orderCount; i++) {
      String orderId = UUID.randomUUID().toString();
      OrderEvent event =
          new OrderEvent(
              orderId,
              "customer-" + i,
              "Product-" + i,
              1,
              new BigDecimal("99.99"),
              "PENDING",
              Instant.now());

      orderProducer.sendOrder(orderId, event);
    }

    // Then
    await()
        .atMost(Duration.ofSeconds(15))
        .untilAsserted(
            () -> assertThat(orderConsumer.getMessagesProcessed()).isEqualTo(orderCount));
  }

  @Override
  public Map<String, String> getProperties() {
    return Map.of("kafka.bootstrap.servers", kafka.getBootstrapServers());
  }
}
