# Lesson 37: GraalVM Native Image

## Overview

Compile Micronaut applications to native executables with GraalVM for ultra-fast startup and low memory footprint.

## Benefits of Native Image

- **Fast Startup:** < 100ms (vs 1-3s for JVM)
- **Low Memory:** ~30-50MB (vs 200-400MB for JVM)
- **Instant Scale:** Perfect for serverless/containers
- **Smaller Images:** Docker images ~50MB

## Prerequisites

```bash
# Install GraalVM
sdk install java 21.0.1-graal

# Set JAVA_HOME
export JAVA_HOME=$HOME/.sdkman/candidates/java/21.0.1-graal

# Verify
java -version  # Should show GraalVM
```

## Building Native Image

### Method 1: Maven

```bash
./mvnw package -Dpackaging=native-image
```

### Method 2: Docker Multi-Stage Build

```dockerfile
# Build stage
FROM ghcr.io/graalvm/native-image:21 AS builder
WORKDIR /app
COPY . .
RUN ./mvnw package -Dpackaging=native-image

# Runtime stage
FROM frolvlad/alpine-glibc:alpine-3.18
COPY --from=builder /app/target/application /app/application
EXPOSE 8080
ENTRYPOINT ["/app/application"]
```

## Configuration

### application.yml
```yaml
micronaut:
  application:
    name: native-app

# Native image specific
graalvm:
  config:
    enable-all-security-services: true
```

### native-image.properties
```properties
Args = --no-fallback \
       --enable-http \
       --enable-https \
       --initialize-at-build-time=ch.qos.logback \
       --initialize-at-run-time=io.netty
```

## Performance Comparison

| Metric | JVM | Native Image |
|--------|-----|--------------|
| Startup | 1.5s | 0.05s (30x faster) |
| Memory | 350MB | 40MB (8.7x less) |
| Image Size | 150MB | 55MB (2.7x smaller) |

## Limitations

- Reflection requires configuration
- Dynamic class loading not supported
- JNI needs configuration
- Some libraries incompatible

## Testing

```bash
# Run native image
./target/application

# Docker
docker build -t app-native .
docker run -p 8080:8080 app-native

# Measure startup
time ./target/application
```

## Best Practices

1. **Test thoroughly** - Native behaves differently
2. **Use reflection hints** - For dynamic code
3. **Monitor memory** - Tune heap size
4. **Profile** - Use GraalVM profiling tools

## Example Output

```
$ time ./target/application
INFO  Application - Startup completed in 45ms

real    0m0.048s
user    0m0.012s
sys     0m0.010s
```

## Next Steps

See Lesson 38: Service Mesh with Istio
