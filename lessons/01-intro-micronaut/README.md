# Lesson 01 — Introduction to Micronaut

![Difficulty: Beginner](https://img.shields.io/badge/Difficulty-Beginner-green)
![Estimated Time: 30 minutes](https://img.shields.io/badge/Time-30%20minutes-blue)

## Description

Create your first Micronaut application and run a REST endpoint that returns a JSON greeting. This lesson introduces the Micronaut framework, its build tools, and the basic structure of a Micronaut application.

## Learning Objectives

By the end of this lesson, you will be able to:

1. Install and configure the Micronaut CLI and JDK 17
2. Scaffold a new Micronaut project using CLI or Maven
3. Understand the basic structure of a Micronaut application
4. Create a simple REST controller with a JSON endpoint
5. Build and run a Micronaut application locally
6. Test REST endpoints using curl and verify JSON responses

## Estimated Time

- **Reading**: 10 minutes
- **Hands-on Lab**: 15 minutes
- **Exercises**: 15 minutes
- **Total**: ~40 minutes

## Prerequisites

### Required Software
- **JDK 17 or higher** - [Download](https://adoptium.net/)
- **curl** - For testing HTTP endpoints
- **Git** - For version control (optional)

### Optional Tools
- **Micronaut CLI** - Simplifies project creation
- **IntelliJ IDEA** or **VS Code** - IDEs with Micronaut support
- **Postman** - Alternative to curl for API testing

### Verification Commands

```bash
# Verify Java installation
java -version
# Expected: java version "17.0.x" or higher

# Verify curl
curl --version
```

## Required Files & Example Layout

```
lessons/01-intro-micronaut/
├── README.md                           # This file
├── example/                            # Working code example
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── example/micronaut/lesson01/
│   │   │   │       ├── Application.java
│   │   │   │       └── HelloController.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── logback.xml
│   │   └── test/
│   │       └── java/
│   │           └── example/micronaut/lesson01/
│   │               └── HelloControllerTest.java
│   └── mvnw (Maven wrapper)
├── exercises.md                        # Practice exercises
├── quiz.md                            # Knowledge check
└── solution/                          # Exercise solutions
    └── README.md
```

---

## Concept Theory

### What is Micronaut?

**Micronaut** is a modern, JVM-based framework for building modular, easily testable microservices and serverless applications. Created by the team behind Grails, Micronaut addresses the limitations of traditional reflection-based frameworks.

#### Key Features

1. **Fast Startup Time** - No runtime reflection
2. **Low Memory Footprint** - Ahead-of-Time (AOT) compilation
3. **Compile-Time Dependency Injection** - No runtime proxies
4. **Reactive & Non-Blocking** - Built on Netty
5. **Cloud-Native** - First-class support for containers, serverless, service discovery

#### Micronaut vs. Spring Boot

| Feature | Micronaut | Spring Boot |
|---------|-----------|-------------|
| Dependency Injection | Compile-time | Runtime (reflection) |
| Startup Time | ~1 second | ~3-5 seconds |
| Memory Usage | Lower (~50MB base) | Higher (~100MB+ base) |
| GraalVM Native Image | First-class support | Experimental |
| Learning Curve | Moderate | Familiar (large ecosystem) |

### Dependency Injection in Micronaut

Micronaut uses **compile-time dependency injection**, processing annotations during build time rather than runtime. This eliminates reflection overhead and enables:

- Faster application startup
- Lower memory consumption
- Better stack traces (no proxies)
- Compile-time validation

Example:

```java
@Singleton  // Processed at compile time
public class GreetingService {
    public String greet(String name) {
        return "Hello, " + name + "!";
    }
}
```

### Architecture Overview

```
┌─────────────────────────────────────┐
│   HTTP Request (GET /hello)         │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│  Netty HTTP Server (Non-blocking)   │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│     HelloController                 │
│     @Controller                     │
│     @Get("/hello")                  │
└───────────────┬─────────────────────┘
                │
                ▼
┌─────────────────────────────────────┐
│   Response: {"message":"Hello..."}  │
└─────────────────────────────────────┘
```

---

## Hands-on Lab

### Step 1: Install Micronaut CLI (Optional)

The Micronaut CLI simplifies project creation but is not required.

#### On macOS/Linux (SDKMAN):

```bash
# Install SDKMAN
curl -s "https://get.sdkman.io" | bash
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Install Micronaut CLI
sdk install micronaut

# Verify installation
mn --version
```

**Expected Output:**
```
Micronaut Version: 4.7.5
```

#### On Windows (Chocolatey):

```powershell
# Install Chocolatey (if not installed)
# See: https://chocolatey.org/install

# Install Micronaut CLI
choco install micronaut

# Verify
mn --version
```

### Step 2: Create the Project

You can create a project using **Micronaut CLI** or **Maven archetype**.

#### Option A: Using Micronaut CLI (Recommended)

```bash
# Navigate to lessons directory
cd lessons/01-intro-micronaut

# Create project
mn create-app example.micronaut.lesson01 \
  --build maven \
  --lang java \
  --features lombok \
  --test junit

cd lesson01
```

#### Option B: Using Maven Archetype

```bash
mvn archetype:generate \
  -DarchetypeGroupId=io.micronaut \
  -DarchetypeArtifactId=micronaut-maven-archetype \
  -DarchetypeVersion=4.7.5 \
  -DgroupId=example.micronaut \
  -DartifactId=lesson01 \
  -Dversion=1.0.0-SNAPSHOT
```

#### Option C: Use Provided Example

The `example/` directory contains a pre-configured project ready to use.

```bash
cd lessons/01-intro-micronaut/example
```

### Step 3: Explore the Project Structure

```bash
tree -L 3
```

**Key Files:**

- `pom.xml` - Maven build configuration
- `src/main/java/example/micronaut/lesson01/Application.java` - Main entry point
- `src/main/resources/application.yml` - Application configuration
- `src/test/java/` - Test directory

### Step 4: Create HelloController

Create file: `src/main/java/example/micronaut/lesson01/HelloController.java`

```java
package example.micronaut.lesson01;

import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import java.util.Map;

@Controller("/hello")
public class HelloController {

    @Get
    public Map<String, String> index() {
        return Map.of("message", "Hello Micronaut!");
    }
}
```

**Explanation:**

- `@Controller("/hello")` - Marks this as a controller mapped to `/hello`
- `@Get` - Maps HTTP GET requests to this method
- `Map.of(...)` - Returns a JSON response (auto-serialized by Jackson)

### Step 5: Configure the Application

Edit `src/main/resources/application.yml`:

```yaml
micronaut:
  application:
    name: lesson01
  server:
    port: 8080
```

### Step 6: Build the Project

```bash
# Clean and compile
./mvnw clean compile

# Package (creates executable JAR)
./mvnw -q -DskipTests package
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time:  X.XXX s
```

### Step 7: Run the Application

```bash
# Run using Maven plugin
./mvnw mn:run
```

**Expected Output:**
```
 __  __ _                                  _
|  \/  (_) ___ _ __ ___  _ __   __ _ _   _| |_
| |\/| | |/ __| '__/ _ \| '_ \ / _` | | | | __|
| |  | | | (__| | | (_) | | | | (_| | |_| | |_
|_|  |_|_|\___|_|  \___/|_| |_|\__,_|\__,_|\__|

Startup completed in 1234ms. Server Running: http://localhost:8080
```

Leave the server running in this terminal.

### Step 8: Test the Endpoint

Open a **new terminal** and test the endpoint:

```bash
# Test using curl
curl -sS http://localhost:8080/hello

# Pretty print with jq (if installed)
curl -sS http://localhost:8080/hello | jq .
```

**Expected Response:**
```json
{
  "message": "Hello Micronaut!"
}
```

**Success!** You've created your first Micronaut application! 🎉

### Step 9: Run the Tests

Stop the server (Ctrl+C) and run tests:

```bash
./mvnw test
```

View the test file at [HelloControllerTest.java](example/src/test/java/example/micronaut/lesson01/HelloControllerTest.java:1-25)

---

## Example Code Snippets

### Application.java (Main Entry Point)

```java
package example.micronaut.lesson01;

import io.micronaut.runtime.Micronaut;

public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
```

### HelloController.java (Full Version)

```java
package example.micronaut.lesson01;

import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Controller("/hello")
public class HelloController {

    @Get
    public Map<String, String> index(@QueryValue Optional<String> name) {
        String greeting = name
            .map(n -> "Hello, " + n + "!")
            .orElse("Hello Micronaut!");

        log.info("Greeting requested: {}", greeting);

        return Map.of(
            "message", greeting,
            "timestamp", java.time.Instant.now().toString()
        );
    }
}
```

### HelloControllerTest.java

```java
package example.micronaut.lesson01;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest
class HelloControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testHelloEndpoint() {
        HttpRequest<String> request = HttpRequest.GET("/hello");
        Map<String, String> body = client.toBlocking()
            .retrieve(request, Map.class);

        assertThat(body).containsKey("message");
        assertThat(body.get("message")).contains("Hello");
    }
}
```

---

## Exercises

Complete these exercises to reinforce your learning.

### Exercise 1: Add Server Timestamp

**Task**: Modify the `HelloController` to include the current server timestamp in ISO-8601 format.

**Acceptance Criteria**:
- Response includes a `timestamp` field
- Timestamp is in ISO-8601 format (e.g., `2025-01-15T10:30:45Z`)
- Tests verify the timestamp field exists

**Verification**:
```bash
curl -sS http://localhost:8080/hello | jq .timestamp
# Expected: "2025-01-15T10:30:45.123Z"
```

### Exercise 2: Personalized Greeting

**Task**: Add a query parameter `?name=YourName` to personalize the greeting.

**Acceptance Criteria**:
- `GET /hello?name=Alice` returns `"Hello, Alice!"`
- `GET /hello` (no name) returns `"Hello Micronaut!"`
- Parameter is optional (use `Optional<String>`)

**Verification**:
```bash
curl -sS "http://localhost:8080/hello?name=Alice" | jq .message
# Expected: "Hello, Alice!"
```

### Exercise 3: Add Logging

**Task**: Add a log statement when the endpoint is invoked, showing the requested name (if any).

**Acceptance Criteria**:
- Use SLF4J logger (`@Slf4j` with Lombok)
- Log at INFO level: `"Greeting requested for: {name}"`
- Log appears in console when endpoint is called

**Verification**:
```bash
# Terminal running ./mvnw mn:run should show:
# INFO  example.micronaut.lesson01.HelloController - Greeting requested for: Alice
```

**Hint**: See [solution/README.md](solution/README.md) if you get stuck.

---

## Quiz

Test your understanding of this lesson.

### Question 1 (Multiple Choice)

**What command starts a Micronaut application using Maven?**

- [ ] `mvn start`
- [ ] `mvn micronaut:run`
- [x] `./mvnw mn:run`
- [ ] `./mvnw exec:java`

**Explanation**: `./mvnw mn:run` uses the Micronaut Maven Plugin to run the application with hot reload support.

---

### Question 2 (Multiple Choice)

**Which annotation marks a controller in Micronaut?**

- [ ] `@RestController`
- [x] `@Controller`
- [ ] `@Component`
- [ ] `@Service`

**Explanation**: `@Controller` is the Micronaut annotation for defining REST controllers.

---

### Question 3 (Short Answer)

**What is the main advantage of compile-time dependency injection in Micronaut?**

**Answer**: Compile-time DI eliminates runtime reflection, resulting in faster startup times, lower memory usage, and better performance. It also provides compile-time validation of dependencies.

---

### Question 4 (Multiple Choice)

**What is the default port for a Micronaut application?**

- [ ] 80
- [ ] 3000
- [x] 8080
- [ ] 9090

**Explanation**: Micronaut applications run on port 8080 by default (configurable in `application.yml`).

---

### Question 5 (True/False)

**Micronaut uses reflection-based dependency injection like Spring Boot.**

- [ ] True
- [x] False

**Explanation**: False. Micronaut uses compile-time dependency injection via annotation processors, avoiding runtime reflection entirely.

---

## Solutions

Complete solutions for all exercises are available in the [solution/](solution/) directory.

Key files:
- [HelloController.java](solution/HelloController.java) - Enhanced controller with all exercises
- [HelloControllerTest.java](solution/HelloControllerTest.java) - Comprehensive tests

---

## Checkpoint Tests

Run these commands to verify your implementation:

### Test 1: Basic Endpoint

```bash
curl -fsS http://localhost:8080/hello | jq '.message' | grep -q "Hello"
echo $? # Should output: 0 (success)
```

### Test 2: Query Parameter

```bash
RESPONSE=$(curl -fsS "http://localhost:8080/hello?name=Test" | jq -r '.message')
[[ "$RESPONSE" == *"Test"* ]] && echo "PASS" || echo "FAIL"
```

### Test 3: JSON Structure

```bash
curl -fsS http://localhost:8080/hello | jq 'has("message")' | grep -q "true"
echo $? # Should output: 0 (success)
```

### Test 4: Run All Unit Tests

```bash
./mvnw test
# All tests should pass
```

---

## Troubleshooting

### Common Errors

#### Error: "Port 8080 already in use"

**Symptom**:
```
Unable to start server. Port 8080 already in use.
```

**Solutions**:
1. Kill process using port 8080:
   ```bash
   # Linux/Mac
   lsof -ti:8080 | xargs kill -9

   # Windows
   netstat -ano | findstr :8080
   taskkill /PID <PID> /F
   ```
2. Change port in `application.yml`:
   ```yaml
   micronaut:
     server:
       port: 8081
   ```

---

#### Error: "package does not exist"

**Symptom**:
```
[ERROR] package io.micronaut.http.annotation does not exist
```

**Solution**:
```bash
# Clean and rebuild
./mvnw clean compile
```

The annotation processor generates metadata during compilation.

---

#### Error: "No bean of type [XXX] exists"

**Symptom**:
```
io.micronaut.context.exceptions.NoSuchBeanException
```

**Solutions**:
1. Ensure the class is annotated with a scope (`@Singleton`, `@Controller`, etc.)
2. Verify package is scanned (check `Application.java` main method)
3. Clean and recompile: `./mvnw clean compile`

---

#### Application starts but endpoint returns 404

**Symptom**:
```
curl http://localhost:8080/hello
404 Not Found
```

**Solutions**:
1. Verify `@Controller` path matches: `@Controller("/hello")`
2. Check logs for startup errors
3. Ensure controller is in a scanned package

---

## Next Steps

Congratulations on completing Lesson 01! 🎉

### What You Learned

✅ Installed and configured Micronaut tooling
✅ Created your first Micronaut application
✅ Built a simple REST endpoint
✅ Tested with curl and automated tests
✅ Understood compile-time DI basics

### Continue Learning

- **Next Lesson**: [02 - Core Concepts (DI, Beans, Lifecycle)](../02-core-concepts/README.md)
- **Related Topics**:
  - [09 - OpenAPI & Swagger](../09-openapi-swagger/README.md) - API documentation
  - [08 - Testing](../08-testing/README.md) - Advanced testing patterns

### Additional Resources

- [Micronaut Documentation](https://docs.micronaut.io/latest/guide/)
- [Micronaut Guides](https://guides.micronaut.io/)
- [Micronaut Launch](https://micronaut.io/launch/) - Project generator

---

## Tags

`micronaut` `java` `rest-api` `getting-started` `beginner` `dependency-injection` `http-server` `maven`

---

// Generated by Micronaut Mastery Prompt — verify before production use
