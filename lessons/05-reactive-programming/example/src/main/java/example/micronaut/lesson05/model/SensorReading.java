package example.micronaut.lesson05.model;

import io.micronaut.core.annotation.Introspected;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model representing a sensor reading (temperature, humidity).
 *
 * @author Micronaut Mastery Labs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class SensorReading {

  /** Sensor ID. */
  private String sensorId;

  /** Temperature in Celsius. */
  private double temperature;

  /** Humidity percentage (0-100). */
  private double humidity;

  /** Timestamp when reading was taken. */
  private Instant timestamp;
}
