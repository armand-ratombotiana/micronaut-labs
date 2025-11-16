package example.micronaut.lesson10.config;

import io.micronaut.context.annotation.ConfigurationProperties;
import io.micronaut.context.annotation.Requires;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * Database configuration properties.
 *
 * @author Micronaut Mastery Labs
 */
@Data
@ConfigurationProperties("database")
public class DatabaseConfig {

  @NotBlank
  private String url;

  @NotBlank
  private String username;

  @NotBlank
  private String password;

  @NotBlank
  private String driver = "org.postgresql.Driver";

  @Positive
  private int maxPoolSize = 10;

  @Positive
  private int minPoolSize = 2;
}
