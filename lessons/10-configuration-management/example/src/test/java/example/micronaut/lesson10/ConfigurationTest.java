package example.micronaut.lesson10;

import static org.assertj.core.api.Assertions.*;

import example.micronaut.lesson10.config.AppConfig;
import example.micronaut.lesson10.config.DatabaseConfig;
import io.micronaut.context.env.Environment;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Tests for configuration management.
 *
 * @author Micronaut Mastery Labs
 */
@MicronautTest
class ConfigurationTest {

  @Inject AppConfig appConfig;

  @Inject DatabaseConfig databaseConfig;

  @Inject Environment environment;

  @Inject
  @Client("/")
  HttpClient client;

  @Test
  void testAppConfigInjected() {
    assertThat(appConfig).isNotNull();
    assertThat(appConfig.getName()).isEqualTo("Configuration Demo App");
    assertThat(appConfig.getVersion()).isNotBlank();
  }

  @Test
  void testFeatureFlags() {
    assertThat(appConfig.getFeatures()).isNotNull();
    assertThat(appConfig.getFeatures().isEnableMetrics()).isTrue();
  }

  @Test
  void testApiConfig() {
    assertThat(appConfig.getApi()).isNotNull();
    assertThat(appConfig.getApi().getBaseUrl()).isNotBlank();
    assertThat(appConfig.getApi().getTimeout()).isPositive();
  }

  @Test
  void testDatabaseConfig() {
    assertThat(databaseConfig).isNotNull();
    assertThat(databaseConfig.getUrl()).contains("jdbc");
    assertThat(databaseConfig.getMaxPoolSize()).isPositive();
  }

  @Test
  void testConfigEndpoint() {
    // When
    Map info = client.toBlocking().retrieve(HttpRequest.GET("/api/config/info"), Map.class);

    // Then
    assertThat(info).containsKeys("name", "version", "activeEnvironments");
    assertThat(info.get("name")).isEqualTo("Configuration Demo App");
  }

  @Test
  void testEnvironments() {
    // When
    var environments =
        client.toBlocking().retrieve(HttpRequest.GET("/api/config/environments"), Object.class);

    // Then
    assertThat(environments).isNotNull();
  }
}
