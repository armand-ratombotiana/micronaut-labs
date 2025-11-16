package example.micronaut.lesson05.controller;

import example.micronaut.lesson05.model.SensorReading;
import example.micronaut.lesson05.service.SensorDataService;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * REST controller for streaming sensor data.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/sensors")
@RequiredArgsConstructor
public class SensorController {

  private final SensorDataService sensorDataService;

  /**
   * Stream sensor readings.
   *
   * <p>GET /api/sensors/stream?sensorId=SENSOR-01
   *
   * @param sensorId sensor identifier
   * @return Flux of sensor readings
   */
  @Get(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<SensorReading> streamReadings(
      @QueryValue(defaultValue = "SENSOR-01") String sensorId) {
    log.info("Starting sensor stream for {}", sensorId);
    return sensorDataService.streamReadings(sensorId);
  }

  /**
   * Stream sensor readings filtered by temperature threshold.
   *
   * <p>GET /api/sensors/stream/hot?sensorId=SENSOR-01&threshold=30
   *
   * @param sensorId sensor identifier
   * @param threshold temperature threshold in Celsius
   * @return Flux of sensor readings above threshold
   */
  @Get(value = "/stream/hot", produces = MediaType.TEXT_EVENT_STREAM)
  public Flux<SensorReading> streamHotReadings(
      @QueryValue(defaultValue = "SENSOR-01") String sensorId,
      @QueryValue(defaultValue = "30.0") double threshold) {
    log.info("Streaming hot readings (>{}) for {}", threshold, sensorId);
    return sensorDataService
        .streamReadings(sensorId)
        .filter(reading -> reading.getTemperature() > threshold);
  }
}
