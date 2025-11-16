package example.micronaut.lesson05.service;

import example.micronaut.lesson05.model.SensorReading;
import jakarta.inject.Singleton;
import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * Service for generating and streaming sensor data.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Singleton
public class SensorDataService {

  private final Random random = new Random();

  /**
   * Stream sensor readings at specified interval.
   *
   * @param sensorId sensor identifier
   * @param interval emission interval
   * @return Flux of sensor readings
   */
  public Flux<SensorReading> streamReadings(String sensorId, Duration interval) {
    log.info("Starting sensor stream for: {}", sensorId);

    return Flux.interval(interval)
        .map(tick -> generateReading(sensorId))
        .doOnCancel(() -> log.info("Sensor stream cancelled for {}", sensorId));
  }

  /**
   * Stream sensor readings at 2-second intervals.
   *
   * @param sensorId sensor identifier
   * @return Flux of sensor readings
   */
  public Flux<SensorReading> streamReadings(String sensorId) {
    return streamReadings(sensorId, Duration.ofSeconds(2));
  }

  /**
   * Generate random sensor reading.
   *
   * @param sensorId sensor identifier
   * @return generated sensor reading
   */
  private SensorReading generateReading(String sensorId) {
    double temperature = 20.0 + (random.nextDouble() * 20.0); // 20-40°C
    double humidity = 30.0 + (random.nextDouble() * 40.0); // 30-70%

    return new SensorReading(sensorId, temperature, humidity, Instant.now());
  }
}
