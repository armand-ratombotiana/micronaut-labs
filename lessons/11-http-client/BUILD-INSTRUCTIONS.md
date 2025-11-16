# Build Instructions - Lesson 11: HTTP Client

## Prerequisites

- Java 17 or higher
- Maven 3.9+ (or use included Maven wrapper)
- Internet connection (for downloading dependencies and calling GitHub API)

## Quick Start

### 1. Navigate to the Example Directory

```bash
cd lessons/11-http-client/example
```

### 2. Generate Maven Wrapper (First Time Only)

If `mvnw` files are not present:

```bash
mvn wrapper:wrapper
```

### 3. Build the Project

```bash
# On macOS/Linux
./mvnw clean package

# On Windows
mvnw.cmd clean package
```

### 4. Run the Application

```bash
# On macOS/Linux
./mvnw mn:run

# On Windows
mvnw.cmd mn:run
```

The application will start on port 8080 (default).

## Testing the Endpoints

### Using curl

```bash
# Get GitHub user (blocking)
curl http://localhost:8080/api/github/users/micronaut-projects

# Get GitHub user (reactive)
curl http://localhost:8080/api/github/users/micronaut-projects/reactive

# Get user repositories
curl http://localhost:8080/api/github/users/micronaut-projects/repos

# Get user with low-level client
curl http://localhost:8080/api/github/users/micronaut-projects/low-level

# Check if user exists
curl http://localhost:8080/api/github/users/micronaut-projects/exists

# Search repositories
curl "http://localhost:8080/api/github/search?q=micronaut&sort=stars&perPage=5"

# Get organization members
curl http://localhost:8080/api/github/orgs/micronaut-projects/members
```

### Using httpie

```bash
# Get user
http GET http://localhost:8080/api/github/users/micronaut-projects

# Search repositories
http GET http://localhost:8080/api/github/search q==micronaut sort==stars perPage==5
```

### Using Browser

Simply open:
```
http://localhost:8080/api/github/users/micronaut-projects
```

## Running Tests

### Run All Tests

```bash
./mvnw test
```

### Run Specific Test Class

```bash
./mvnw test -Dtest=GitHubClientTest
./mvnw test -Dtest=GitHubControllerTest
./mvnw test -Dtest=HttpClientServiceTest
```

### Run Tests with Coverage

```bash
./mvnw clean test jacoco:report
```

View coverage report:
```bash
open target/site/jacoco/index.html  # macOS
xdg-open target/site/jacoco/index.html  # Linux
start target/site/jacoco/index.html  # Windows
```

## Project Structure

```
example/
├── pom.xml                                 # Maven configuration
├── src/
│   ├── main/
│   │   ├── java/example/micronaut/lesson11/
│   │   │   ├── Application.java            # Main application class
│   │   │   ├── model/
│   │   │   │   ├── User.java               # User model
│   │   │   │   └── Repository.java         # Repository model
│   │   │   ├── client/
│   │   │   │   ├── GitHubClient.java       # Declarative HTTP client
│   │   │   │   └── SearchResult.java       # Search result wrapper
│   │   │   ├── service/
│   │   │   │   └── HttpClientService.java  # Low-level HTTP client
│   │   │   └── controller/
│   │   │       └── GitHubController.java   # REST controller
│   │   └── resources/
│   │       ├── application.yml             # Application configuration
│   │       └── logback.xml                 # Logging configuration
│   └── test/
│       ├── java/example/micronaut/lesson11/
│       │   ├── GitHubClientTest.java       # Client tests
│       │   ├── GitHubControllerTest.java   # Controller tests
│       │   └── HttpClientServiceTest.java  # Service tests
│       └── resources/
│           └── application-test.yml        # Test configuration
```

## Configuration

### Default Configuration (application.yml)

```yaml
micronaut:
  application:
    name: lesson11-http-client
  server:
    port: ${PORT:8080}
  http:
    client:
      read-timeout: 30s
      connect-timeout: 10s
      pool:
        enabled: true
        max-connections: 10
```

### Environment Variables

Override default port:
```bash
PORT=9090 ./mvnw mn:run
```

### Test Configuration

Tests use random ports to avoid conflicts:
```yaml
micronaut:
  server:
    port: -1  # Random port
```

## Troubleshooting

### Issue: GitHub API Rate Limiting

**Symptom:** 403 Forbidden or 429 Too Many Requests

**Solution:** GitHub's public API has rate limits (60 requests/hour for unauthenticated requests). Wait an hour or use an authenticated token:

```yaml
# application.yml
micronaut:
  http:
    client:
      configuration:
        github:
          headers:
            Authorization: "token YOUR_GITHUB_TOKEN"
```

### Issue: Tests Failing Due to Network Issues

**Symptom:** Connection timeout in tests

**Solution:** Increase test timeout or skip integration tests:

```bash
# Skip tests
./mvnw package -DskipTests

# Or increase timeout in application-test.yml
micronaut:
  http:
    client:
      read-timeout: 60s
```

### Issue: Port Already in Use

**Symptom:** `Address already in use` error

**Solution:** Change port:

```bash
PORT=9090 ./mvnw mn:run
```

### Issue: Maven Dependency Download Fails

**Symptom:** Build fails downloading dependencies

**Solution:** Clear Maven cache and retry:

```bash
rm -rf ~/.m2/repository
./mvnw clean install
```

## Dependencies

Key dependencies used in this lesson:

```xml
<dependencies>
    <!-- Micronaut HTTP Client -->
    <dependency>
        <groupId>io.micronaut</groupId>
        <artifactId>micronaut-http-client</artifactId>
    </dependency>

    <!-- Reactive Streams (Project Reactor) -->
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-core</artifactId>
    </dependency>

    <!-- JSON Processing (Jackson) -->
    <dependency>
        <groupId>io.micronaut</groupId>
        <artifactId>micronaut-jackson-databind</artifactId>
    </dependency>

    <!-- Testing -->
    <dependency>
        <groupId>io.micronaut.test</groupId>
        <artifactId>micronaut-test-junit5</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- Reactive Testing -->
    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Performance Tips

### 1. Enable Connection Pooling

Already enabled in `application.yml`:
```yaml
micronaut:
  http:
    client:
      pool:
        enabled: true
        max-connections: 50
```

### 2. Use Reactive Clients for High Throughput

Reactive clients don't block threads:
```java
Flux<User> users = Flux.fromIterable(usernames)
    .flatMap(client::getUserReactive);
```

### 3. Configure Appropriate Timeouts

Adjust based on API response times:
```yaml
micronaut:
  http:
    client:
      read-timeout: 30s
      connect-timeout: 5s
```

## CI/CD Integration

### GitHub Actions

```yaml
- name: Test Lesson 11
  run: |
    cd lessons/11-http-client/example
    ./mvnw clean test
```

### Local Verification

```bash
# From repository root
./scripts/verify-lesson.sh 11
```

## Next Steps

After successfully building and running Lesson 11:

1. Explore the code in `src/main/java/`
2. Run the tests and review test patterns
3. Experiment with different GitHub usernames
4. Try the exercises in the README
5. Proceed to Lesson 12: GraphQL

## Additional Commands

### Clean Build

```bash
./mvnw clean
```

### Compile Only

```bash
./mvnw compile
```

### Run Specific Main Class

```bash
./mvnw exec:java -Dexec.mainClass="example.micronaut.lesson11.Application"
```

### Generate IDE Project Files

**IntelliJ IDEA:**
```bash
./mvnw idea:idea
```

**Eclipse:**
```bash
./mvnw eclipse:eclipse
```

**VS Code:**
Open the folder directly - Maven support is built-in.

---

**Happy Learning!** If you encounter any issues not covered here, please refer to the main README or raise an issue.
