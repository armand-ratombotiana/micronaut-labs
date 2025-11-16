package example.micronaut.lesson10.config;

import io.micronaut.context.annotation.ConfigurationProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Type-safe configuration properties.
 *
 * <p>Demonstrates:
 * <ul>
 *   <li>@ConfigurationProperties for binding configuration</li>
 *   <li>Validation of configuration values</li>
 *   <li>Nested configuration objects</li>
 * </ul>
 *
 * @author Micronaut Mastery Labs
 */
@Data
@ConfigurationProperties("app")
public class AppConfig {

  @NotBlank
  private String name;

  private String version;

  private FeatureFlags features = new FeatureFlags();

  private ApiConfig api = new ApiConfig();

  /**
   * Feature flags configuration.
   */
  @Data
  public static class FeatureFlags {
    private boolean enableBetaFeatures = false;
    private boolean enableMetrics = true;
    private boolean enableCaching = true;
  }

  /**
   * API configuration.
   */
  @Data
  public static class ApiConfig {
    @NotBlank
    private String baseUrl;

    @Positive
    private int timeout = 30;

    @Positive
    private int maxRetries = 3;
  }
}
