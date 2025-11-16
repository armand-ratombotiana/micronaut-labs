package example.micronaut.lesson10.controller;

import example.micronaut.lesson10.config.AppConfig;
import example.micronaut.lesson10.config.DatabaseConfig;
import io.micronaut.context.annotation.Value;
import io.micronaut.context.env.Environment;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Controller demonstrating various configuration techniques.
 *
 * @author Micronaut Mastery Labs
 */
@Slf4j
@Controller("/api/config")
@RequiredArgsConstructor
public class ConfigController {

  private final AppConfig appConfig;
  private final DatabaseConfig databaseConfig;
  private final Environment environment;

  @Value("${app.name}")
  private String appName;

  @Value("${app.version:1.0.0}")
  private String appVersion;

  @Value("${app.features.enable-beta-features}")
  private boolean betaFeaturesEnabled;

  @Get("/info")
  public Map<String, Object> getAppInfo() {
    Map<String, Object> info = new HashMap<>();
    info.put("name", appName);
    info.put("version", appVersion);
    info.put("betaFeatures", betaFeaturesEnabled);
    info.put("activeEnvironments", environment.getActiveNames());
    return info;
  }

  @Get("/app")
  public AppConfig getAppConfig() {
    return appConfig;
  }

  @Get("/database")
  public Map<String, Object> getDatabaseConfig() {
    // Don't expose sensitive info like passwords
    Map<String, Object> safeConfig = new HashMap<>();
    safeConfig.put("url", databaseConfig.getUrl());
    safeConfig.put("username", databaseConfig.getUsername());
    safeConfig.put("driver", databaseConfig.getDriver());
    safeConfig.put("maxPoolSize", databaseConfig.getMaxPoolSize());
    safeConfig.put("minPoolSize", databaseConfig.getMinPoolSize());
    safeConfig.put("password", "***REDACTED***");
    return safeConfig;
  }

  @Get("/environments")
  public Set<String> getActiveEnvironments() {
    return environment.getActiveNames();
  }
}
