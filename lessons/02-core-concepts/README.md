# Lesson 02 — Core Concepts: Dependency Injection, Beans & Lifecycle

![Difficulty: Beginner](https://img.shields.io/badge/Difficulty-Beginner-green)
![Estimated Time: 60 minutes](https://img.shields.io/badge/Time-60%20minutes-blue)

## Description

Explore the core concepts of Micronaut's dependency injection system, including bean scopes, factories, qualifiers, and lifecycle hooks. Learn how Micronaut's compile-time DI differs from traditional reflection-based frameworks.

## Learning Objectives

By the end of this lesson, you will be able to:

1. Understand and use different bean scopes (@Singleton, @Prototype, @RequestScope)
2. Implement constructor and field injection with @Inject
3. Create and use @Factory classes for complex bean creation
4. Apply qualifiers (@Named, custom qualifiers) to select bean implementations
5. Use lifecycle hooks (@PostConstruct, @PreDestroy) for initialization and cleanup
6. Configure beans conditionally using @Requires annotations

## Estimated Time

- **Reading**: 15 minutes
- **Hands-on Lab**: 25 minutes
- **Exercises**: 20 minutes
- **Total**: ~60 minutes

## Prerequisites

### Required
- **Completion of Lesson 01** - Basic Micronaut setup
- **JDK 17 or higher**
- **Understanding of Java interfaces and classes**

### Verification

```bash
# Verify previous lesson
cd ../01-intro-micronaut/example
./mvnw test
```

## Required Files & Example Layout

```
lessons/02-core-concepts/
├── README.md
├── example/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/example/micronaut/lesson02/
│   │   │   │   ├── Application.java
│   │   │   │   ├── GreetingController.java
│   │   │   │   ├── GreetingService.java
│   │   │   │   ├── MessageProvider.java
│   │   │   │   ├── MessageProviderFactory.java
│   │   │   │   ├── EnglishMessageProvider.java
│   │   │   │   ├── SpanishMessageProvider.java
│   │   │   │   ├── LifecycleBean.java
│   │   │   │   └── qualifiers/
│   │   │   │       ├── English.java
│   │   │   │       └── Spanish.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── application-dev.yml
│   │   └── test/
│   │       └── java/example/micronaut/lesson02/
│   │           ├── GreetingServiceTest.java
│   │           └── QualifierTest.java
│   └── mvnw
├── exercises.md
└── solution/
    └── README.md
```

---

## Concept Theory

### Dependency Injection in Micronaut

**Dependency Injection (DI)** is a design pattern where objects receive their dependencies from external sources rather than creating them internally. This promotes loose coupling, testability, and maintainability.

#### Compile-Time vs. Runtime DI

```
Traditional Framework (Spring)          Micronaut
─────────────────────────────          ─────────

Runtime                                Compile Time
  ↓                                      ↓
Reflection                             Annotation Processing
  ↓                                      ↓
Dynamic Proxies                        Generated Code
  ↓                                      ↓
Slower Startup                         Fast Startup
Higher Memory                          Lower Memory
```

**Key Advantage**: Micronaut generates DI code at compile time, avoiding reflection overhead.

### Bean Scopes

Scopes control the lifecycle and visibility of beans.

#### @Singleton (Most Common)

```java
@Singleton
public class DatabaseService {
    // One instance for entire application
}
```

- **Created**: Once, on first use
- **Shared**: Across entire application
- **Thread-Safe**: Must be thread-safe!

#### @Prototype

```java
@Prototype
public class RequestHandler {
    // New instance each time
}
```

- **Created**: Every time it's injected
- **Shared**: Never (each injection gets new instance)
- **Use Case**: Stateful beans, different state per injection

#### @RequestScope

```java
@RequestScope
public class RequestContext {
    // One instance per HTTP request
}
```

- **Created**: Once per HTTP request
- **Shared**: Within the same request only
- **Use Case**: Request-specific data (user context, request metadata)

### Dependency Injection Patterns

#### Constructor Injection (Preferred)

```java
@Singleton
public class UserService {
    private final UserRepository repository;

    // Constructor injection - preferred!
    public UserService(UserRepository repository) {
        this.repository = repository;
    }
}
```

**Benefits**:
- Makes dependencies explicit
- Enables immutability (final fields)
- Easier to test (just call constructor)

#### Field Injection

```java
@Singleton
public class UserService {
    @Inject
    private UserRepository repository;
}
```

**Drawbacks**:
- Dependencies not visible in constructor
- Cannot use final fields
- Harder to test (need reflection or DI container)

**Recommendation**: Use constructor injection unless you have a good reason not to.

### Qualifiers

When you have multiple implementations of an interface, qualifiers specify which one to inject.

#### @Named Qualifier

```java
@Singleton
@Named("english")
public class EnglishMessageProvider implements MessageProvider {
    public String getMessage() { return "Hello"; }
}

@Singleton
@Named("spanish")
public class SpanishMessageProvider implements MessageProvider {
    public String getMessage() { return "Hola"; }
}

// Injection
@Inject @Named("english")
private MessageProvider provider;
```

#### Custom Qualifiers

```java
@Qualifier
@Retention(RUNTIME)
public @interface English {}

@Singleton
@English
public class EnglishMessageProvider implements MessageProvider {
    public String getMessage() { return "Hello"; }
}

// Injection
@Inject @English
private MessageProvider provider;
```

### Factories

Factories create beans programmatically, useful for:
- Complex creation logic
- Third-party libraries
- Conditional bean creation

```java
@Factory
public class MessageProviderFactory {

    @Bean
    @Named("custom")
    public MessageProvider customProvider(
            @Property(name = "greeting.message") String message) {
        return () -> message;
    }
}
```

### Lifecycle Hooks

#### @PostConstruct

Called after construction and dependency injection:

```java
@Singleton
public class DatabaseService {
    private Connection connection;

    @PostConstruct
    public void initialize() {
        // Called after all dependencies are injected
        connection = createConnection();
        log.info("Database connected");
    }
}
```

#### @PreDestroy

Called before bean destruction (application shutdown):

```java
@Singleton
public class DatabaseService {

    @PreDestroy
    public void cleanup() {
        // Called on application shutdown
        connection.close();
        log.info("Database connection closed");
    }
}
```

### Architecture Diagram

```
┌─────────────────────────────────────────────────┐
│         Application Context                     │
│                                                  │
│  ┌──────────────────────────────────────┐      │
│  │  @Singleton Beans (Created once)     │      │
│  │  ├─ GreetingService                  │      │
│  │  ├─ DatabaseService                  │      │
│  │  └─ UserRepository                   │      │
│  └──────────────────────────────────────┘      │
│                                                  │
│  ┌──────────────────────────────────────┐      │
│  │  @Factory Beans (Factory methods)    │      │
│  │  └─ MessageProvider (from config)    │      │
│  └──────────────────────────────────────┘      │
│                                                  │
│  ┌──────────────────────────────────────┐      │
│  │  @Prototype Beans (New each time)    │      │
│  │  └─ RequestHandler                   │      │
│  └──────────────────────────────────────┘      │
│                                                  │
└─────────────────────────────────────────────────┘
```

---

## Hands-on Lab

### Step 1: Create the Project

Navigate to the lesson directory and examine the example project:

```bash
cd lessons/02-core-concepts/example
```

Or create from scratch:

```bash
mn create-app example.micronaut.lesson02 \
  --build maven \
  --lang java \
  --features lombok
```

### Step 2: Create the MessageProvider Interface

Create `src/main/java/example/micronaut/lesson02/MessageProvider.java`:

```java
package example.micronaut.lesson02;

/**
 * Interface for providing greeting messages.
 * Multiple implementations demonstrate qualifiers.
 */
public interface MessageProvider {
    String getMessage();
}
```

### Step 3: Create Implementations with Qualifiers

Create `src/main/java/example/micronaut/lesson02/qualifiers/English.java`:

```java
package example.micronaut.lesson02.qualifiers;

import jakarta.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface English {
}
```

Create `src/main/java/example/micronaut/lesson02/qualifiers/Spanish.java`:

```java
package example.micronaut.lesson02.qualifiers;

import jakarta.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface Spanish {
}
```

Create the implementations:

**EnglishMessageProvider.java**:
```java
package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import jakarta.inject.Singleton;

@Singleton
@English
public class EnglishMessageProvider implements MessageProvider {

    @Override
    public String getMessage() {
        return "Hello from English provider!";
    }
}
```

**SpanishMessageProvider.java**:
```java
package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.Spanish;
import jakarta.inject.Singleton;

@Singleton
@Spanish
public class SpanishMessageProvider implements MessageProvider {

    @Override
    public String getMessage() {
        return "¡Hola desde el proveedor español!";
    }
}
```

### Step 4: Create GreetingService with Lifecycle

Create `src/main/java/example/micronaut/lesson02/GreetingService.java`:

```java
package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class GreetingService {

    private final MessageProvider messageProvider;

    // Constructor injection (preferred)
    public GreetingService(@English MessageProvider messageProvider) {
        this.messageProvider = messageProvider;
        log.info("GreetingService constructed");
    }

    @PostConstruct
    public void init() {
        log.info("GreetingService initialized - PostConstruct called");
    }

    @PreDestroy
    public void cleanup() {
        log.info("GreetingService cleanup - PreDestroy called");
    }

    public String greet(String name) {
        String message = messageProvider.getMessage();
        return String.format("%s, %s!", message, name);
    }
}
```

### Step 5: Create Factory for Configuration-Based Beans

Create `src/main/java/example/micronaut/lesson02/MessageProviderFactory.java`:

```java
package example.micronaut.lesson02;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Property;
import jakarta.inject.Named;

@Factory
public class MessageProviderFactory {

    /**
     * Creates a MessageProvider from configuration.
     * Demonstrates @Factory pattern for complex bean creation.
     */
    @Bean
    @Named("configured")
    public MessageProvider configuredProvider(
            @Property(name = "greeting.custom-message",
                      defaultValue = "Hello from config")
            String customMessage) {

        // Return anonymous implementation
        return () -> customMessage;
    }
}
```

### Step 6: Create Controller

Create `src/main/java/example/micronaut/lesson02/GreetingController.java`:

```java
package example.micronaut.lesson02;

import example.micronaut.lesson02.qualifiers.English;
import example.micronaut.lesson02.qualifiers.Spanish;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.QueryValue;
import jakarta.inject.Named;

import java.util.Map;
import java.util.Optional;

@Controller("/greet")
public class GreetingController {

    private final GreetingService greetingService;
    private final MessageProvider englishProvider;
    private final MessageProvider spanishProvider;
    private final MessageProvider configuredProvider;

    // Constructor injection with multiple qualified dependencies
    public GreetingController(
            GreetingService greetingService,
            @English MessageProvider englishProvider,
            @Spanish MessageProvider spanishProvider,
            @Named("configured") MessageProvider configuredProvider) {

        this.greetingService = greetingService;
        this.englishProvider = englishProvider;
        this.spanishProvider = spanishProvider;
        this.configuredProvider = configuredProvider;
    }

    @Get
    public Map<String, String> greet(
            @QueryValue Optional<String> name,
            @QueryValue Optional<String> lang) {

        String userName = name.orElse("World");
        String language = lang.orElse("service");

        String message = switch (language.toLowerCase()) {
            case "english" -> englishProvider.getMessage() + ", " + userName + "!";
            case "spanish" -> spanishProvider.getMessage() + ", " + userName + "!";
            case "config" -> configuredProvider.getMessage() + ", " + userName + "!";
            default -> greetingService.greet(userName);
        };

        return Map.of(
            "message", message,
            "language", language
        );
    }
}
```

### Step 7: Configure the Application

Edit `src/main/resources/application.yml`:

```yaml
micronaut:
  application:
    name: lesson02

greeting:
  custom-message: "Greetings from application.yml"
```

Create `src/main/resources/application-dev.yml`:

```yaml
greeting:
  custom-message: "Hello from DEV environment"
```

### Step 8: Build and Run

```bash
# Build
./mvnw clean compile

# Run
./mvnw mn:run
```

**Expected Output**:
```
INFO  GreetingService - GreetingService constructed
INFO  GreetingService - GreetingService initialized - PostConstruct called
Startup completed in 1234ms. Server Running: http://localhost:8080
```

### Step 9: Test the Endpoints

```bash
# Test default (uses GreetingService with English provider)
curl http://localhost:8080/greet

# Test with name
curl "http://localhost:8080/greet?name=Alice"

# Test English explicitly
curl "http://localhost:8080/greet?name=Alice&lang=english"

# Test Spanish
curl "http://localhost:8080/greet?name=Carlos&lang=spanish"

# Test configured provider
curl "http://localhost:8080/greet?name=Bob&lang=config"
```

### Step 10: Test with Different Profile

```bash
# Stop the application (Ctrl+C)

# Run with dev profile
MICRONAUT_ENVIRONMENTS=dev ./mvnw mn:run

# Test configured provider - should show dev message
curl "http://localhost:8080/greet?lang=config"
```

---

## Example Code Snippets

### Prototype Scope Example

```java
@Prototype
public class RequestHandler {
    private final String requestId;

    public RequestHandler() {
        // Each injection creates new instance with unique ID
        this.requestId = UUID.randomUUID().toString();
    }

    public String getRequestId() {
        return requestId;
    }
}

// Each injection gets a different instance
@Inject RequestHandler handler1;
@Inject RequestHandler handler2;
// handler1.getRequestId() != handler2.getRequestId()
```

### Conditional Beans with @Requires

```java
@Singleton
@Requires(property = "email.enabled", value = "true")
public class EmailService {
    // Only created if email.enabled=true in config
}

@Singleton
@Requires(env = "prod")
public class ProductionMonitoring {
    // Only created in production environment
}

@Singleton
@Requires(beans = DataSource.class)
public class DatabaseHealthCheck {
    // Only created if DataSource bean exists
}
```

---

## Exercises

### Exercise 1: Create a Request-Scoped Bean

**Task**: Create a `RequestContext` class that is request-scoped and tracks request metadata.

**Acceptance Criteria**:
- Class is annotated with `@RequestScope`
- Stores request ID (UUID generated in constructor)
- Stores timestamp of creation
- Controller can inject and use it
- Each request gets a different instance

**Verification**:
```bash
curl http://localhost:8080/context
# Should return unique request ID

curl http://localhost:8080/context
# Should return different request ID
```

### Exercise 2: Create a Custom Qualifier

**Task**: Create a `@Primary` qualifier and use it to mark the default MessageProvider implementation.

**Acceptance Criteria**:
- `@Primary` annotation created with `@Qualifier`
- One MessageProvider marked as `@Primary`
- Can inject without specifying qualifier: `@Inject MessageProvider provider`
- Gets the primary implementation

**Hint**: Look at how `@English` and `@Spanish` qualifiers are implemented.

### Exercise 3: Add Lifecycle Logging

**Task**: Create a `LifecycleBean` that logs detailed information during initialization and destruction.

**Acceptance Criteria**:
- Uses `@PostConstruct` to log initialization with timestamp
- Uses `@PreDestroy` to log cleanup with timestamp
- Logs how long the bean was alive (time between init and destroy)
- Logs appear in console during startup and shutdown

**Verification**:
```bash
# Start application - should see init log
./mvnw mn:run

# Stop application (Ctrl+C) - should see destroy log with duration
```

---

## Quiz

### Question 1 (Multiple Choice)

**Which scope creates a single instance of a bean for the entire application lifetime?**

- [ ] @Prototype
- [x] @Singleton
- [ ] @RequestScope
- [ ] @Factory

**Explanation**: @Singleton creates one instance that is shared across the application. This is the most common scope for services.

---

### Question 2 (Multiple Choice)

**What annotation is used to inject dependencies in Micronaut?**

- [ ] @Autowired
- [x] @Inject
- [ ] @Resource
- [ ] @Dependency

**Explanation**: @Inject is the standard JSR-330 annotation used by Micronaut for dependency injection.

---

### Question 3 (Multiple Choice)

**Which lifecycle hook is called after bean construction and dependency injection?**

- [ ] @PreConstruct
- [x] @PostConstruct
- [ ] @PreDestroy
- [ ] @Init

**Explanation**: @PostConstruct is invoked after the bean is constructed and all dependencies are injected, useful for initialization logic.

---

### Question 4 (Short Answer)

**What is a @Factory in Micronaut and when would you use it?**

**Answer**: A @Factory is a class that produces beans using @Bean annotated methods. You use it when you need complex bean creation logic, need to create beans from third-party libraries, or want to conditionally create beans based on configuration.

**Keywords**: factory, beans, creation, third-party, conditional, configuration

---

### Question 5 (True/False)

**Constructor injection is preferred over field injection in Micronaut.**

- [x] True
- [ ] False

**Explanation**: True. Constructor injection is preferred because it makes dependencies explicit, enables immutability (final fields), and simplifies testing.

---

## Solutions

Complete solutions for all exercises are available in the [solution/](solution/) directory.

Key files:
- [RequestContext.java](solution/RequestContext.java)
- [Primary.java](solution/Primary.java)
- [LifecycleBean.java](solution/LifecycleBean.java)

---

## Checkpoint Tests

### Test 1: Service Injection

```bash
curl -fsS http://localhost:8080/greet | jq '.message' | grep -q "Hello"
echo $? # Should output: 0
```

### Test 2: Qualifier Selection

```bash
RESPONSE=$(curl -fsS "http://localhost:8080/greet?lang=spanish" | jq -r '.message')
[[ "$RESPONSE" == *"Hola"* ]] && echo "PASS" || echo "FAIL"
```

### Test 3: Factory Bean

```bash
curl -fsS "http://localhost:8080/greet?lang=config" | jq '.message' | grep -q "application.yml"
echo $? # Should output: 0
```

### Test 4: Unit Tests

```bash
./mvnw test
# All tests should pass
```

---

## Troubleshooting

### Error: "No bean of type MessageProvider exists"

**Symptom**:
```
io.micronaut.context.exceptions.NoSuchBeanException:
No bean of type [MessageProvider] exists
```

**Cause**: Missing qualifier when multiple implementations exist.

**Solution**:
```java
// Add qualifier
@Inject @English MessageProvider provider;

// Or use @Named
@Inject @Named("english") MessageProvider provider;
```

---

### Error: "Multiple possible bean candidates"

**Symptom**:
```
Multiple possible bean candidates found: [EnglishMessageProvider, SpanishMessageProvider]
```

**Solution**: Specify which implementation to inject using a qualifier:
```java
@Inject @English MessageProvider provider;
```

---

### @PostConstruct not being called

**Possible Causes**:
1. Bean not actually being created (lazy initialization)
2. Method is private (must be package-private or public)
3. Method has parameters (should be no-arg)

**Solution**:
```java
@PostConstruct
public void init() {  // Public, no-arg method
    log.info("Initialized");
}
```

---

### Circular Dependency Error

**Symptom**:
```
Circular dependency detected: BeanA -> BeanB -> BeanA
```

**Solutions**:
1. Redesign to remove circular dependency (preferred)
2. Use `Provider<T>` to lazy-load dependency:
```java
@Inject
Provider<BeanB> beanBProvider;

public void someMethod() {
    BeanB beanB = beanBProvider.get();
}
```

---

## Next Steps

Congratulations on completing Lesson 02! 🎉

### What You Learned

✅ Bean scopes (@Singleton, @Prototype, @RequestScope)
✅ Constructor vs. field injection
✅ Qualifiers for selecting implementations
✅ Factories for complex bean creation
✅ Lifecycle hooks (@PostConstruct, @PreDestroy)
✅ Conditional bean creation (@Requires)

### Continue Learning

- **Next Lesson**: [03 - REST APIs (Controllers, Validation, Error Handling)](../03-rest-apis/README.md)
- **Related Topics**:
  - [04 - Micronaut Data](../04-micronaut-data/README.md) - Repository beans
  - [08 - Testing](../08-testing/README.md) - Testing beans and injection

### Additional Resources

- [Micronaut IoC Documentation](https://docs.micronaut.io/latest/guide/#ioc)
- [Bean Scopes](https://docs.micronaut.io/latest/guide/#scopes)
- [Bean Factories](https://docs.micronaut.io/latest/guide/#factories)

---

## Tags

`micronaut` `dependency-injection` `beans` `ioc` `qualifiers` `lifecycle` `factories` `java`

---

// Generated by Micronaut Mastery Prompt — verify before production use
