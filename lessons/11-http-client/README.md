# Lesson 11: HTTP Client in Micronaut

## 📚 Overview

Learn how to consume external REST APIs using Micronaut's powerful HTTP client capabilities. This lesson covers both declarative clients (compile-time generated) and low-level programmatic clients, with support for both blocking and reactive operations.

**Duration:** 45-60 minutes
**Difficulty:** Intermediate
**Prerequisites:** Lessons 01-05 (especially Lesson 05 - Reactive Programming)

## 🎯 Learning Objectives

By the end of this lesson, you will:

1. Create declarative HTTP clients using `@Client` annotation
2. Use low-level `HttpClient` for programmatic API calls
3. Handle JSON serialization/deserialization automatically
4. Implement both blocking and reactive HTTP operations
5. Configure HTTP client timeouts and connection pooling
6. Test HTTP clients with real API calls
7. Handle errors and timeouts gracefully
8. Work with query parameters and custom headers

## 📖 Core Concepts

### Declarative HTTP Clients

Micronaut's declarative HTTP clients are **interfaces** annotated with `@Client`. At **compile-time**, Micronaut generates the implementation, eliminating reflection overhead.

**Key benefits:**
- Type-safe API calls
- Automatic JSON serialization/deserialization
- No runtime reflection (AOT compilation)
- Built-in retry and circuit breaker support
- Minimal boilerplate code

```java
@Client("https://api.github.com")
public interface GitHubClient {
    @Get("/users/{username}")
    User getUser(String username);
}
```

### Low-Level HTTP Client

For dynamic scenarios or advanced control, use the programmatic `HttpClient`:

```java
@Inject
@Client("https://api.github.com")
HttpClient httpClient;

User user = httpClient.toBlocking()
    .retrieve(HttpRequest.GET("/users/micronaut"), User.class);
```

### Blocking vs Reactive

Both client styles support **blocking** and **reactive** operations:

**Blocking:**
```java
User user = client.getUser("micronaut-projects"); // Blocks thread
```

**Reactive:**
```java
Mono<User> user = client.getUserReactive("micronaut-projects"); // Non-blocking
```

## 🛠️ Prerequisites

### Dependencies

The example includes these dependencies in `pom.xml`:

```xml
<dependency>
    <groupId>io.micronaut</groupId>
    <artifactId>micronaut-http-client</artifactId>
</dependency>
<dependency>
    <groupId>io.projectreactor</groupId>
    <artifactId>reactor-core</artifactId>
</dependency>
```

### Configuration

HTTP client settings in `application.yml`:

```yaml
micronaut:
  http:
    client:
      read-timeout: 30s
      connect-timeout: 10s
      pool:
        enabled: true
        max-connections: 10
```

## 💻 Hands-On Lab

### Step 1: Create Model Classes

Define POJOs matching the GitHub API response structure:

**User.java:**
```java
@Data
@Introspected
public class User {
    private Long id;
    private String login;
    private String name;

    @JsonProperty("avatar_url")
    private String avatarUrl;

    @JsonProperty("public_repos")
    private Integer publicRepos;

    private Integer followers;
}
```

The `@JsonProperty` annotation maps JSON field names to Java properties.

### Step 2: Create Declarative Client

**GitHubClient.java:**
```java
@Client("https://api.github.com")
@Header(name = "User-Agent", value = "Micronaut-Client")
public interface GitHubClient {

    @Get("/users/{username}")
    User getUser(String username);

    @Get("/users/{username}")
    Mono<User> getUserReactive(String username);

    @Get("/users/{username}/repos")
    List<Repository> getUserRepositories(String username);
}
```

**Key features:**
- `@Client` specifies base URL
- `@Header` adds custom headers to all requests
- Methods map to HTTP endpoints
- Return types determine blocking/reactive behavior

### Step 3: Create Low-Level Client Service

**HttpClientService.java:**
```java
@Singleton
public class HttpClientService {

    private final HttpClient httpClient;

    @Inject
    public HttpClientService(@Client("https://api.github.com") HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public User fetchUser(String username) {
        URI uri = UriBuilder.of("/users").path(username).build();
        HttpRequest<?> request = HttpRequest.GET(uri);
        return httpClient.toBlocking().retrieve(request, User.class);
    }
}
```

### Step 4: Create Controller

**GitHubController.java:**
```java
@Controller("/api/github")
public class GitHubController {

    private final GitHubClient gitHubClient;

    @Get("/users/{username}")
    public User getUser(String username) {
        return gitHubClient.getUser(username);
    }

    @Get("/users/{username}/reactive")
    public Mono<User> getUserReactive(String username) {
        return gitHubClient.getUserReactive(username);
    }
}
```

### Step 5: Test the Clients

Run the application:
```bash
./mvnw mn:run
```

Test endpoints:
```bash
# Blocking request
curl http://localhost:8080/api/github/users/micronaut-projects

# Reactive request
curl http://localhost:8080/api/github/users/micronaut-projects/reactive

# Get repositories
curl http://localhost:8080/api/github/users/micronaut-projects/repos
```

## 📝 Exercises

### Exercise 1: Add Error Handling

Modify `GitHubClient` to handle 404 errors gracefully:

```java
@Get("/users/{username}")
@Fallback(value = "getUserFallback")
User getUser(String username);

default User getUserFallback(String username) {
    return new User(); // Return empty user or throw custom exception
}
```

**Test:** Request a non-existent user and verify the fallback response.

### Exercise 2: Implement Caching

Add caching to reduce API calls:

```java
@Singleton
public class CachedGitHubService {

    private final Map<String, User> cache = new ConcurrentHashMap<>();
    private final GitHubClient client;

    public User getUser(String username) {
        return cache.computeIfAbsent(username, client::getUser);
    }
}
```

**Test:** Make multiple requests for the same user and verify only one API call is made.

### Exercise 3: Add Request Timeout

Implement custom timeout handling:

```java
@Get("/users/{username}")
Mono<User> getUserWithTimeout(String username);

// In controller:
public Mono<User> getUserSafe(String username) {
    return client.getUserWithTimeout(username)
        .timeout(Duration.ofSeconds(5))
        .onErrorResume(e -> Mono.just(new User()));
}
```

**Test:** Verify timeout behavior with slow network conditions.

## 🧪 Quiz

### Question 1: Declarative vs Low-Level Clients

**Which statement is TRUE about Micronaut's declarative HTTP clients?**

A) They use reflection at runtime to generate HTTP calls
B) They are generated at compile-time for better performance
C) They only support blocking operations
D) They require manual JSON serialization

<details>
<summary>Answer</summary>

**B) They are generated at compile-time for better performance**

Micronaut generates declarative client implementations at compile-time using annotation processors, eliminating reflection overhead and improving startup time and performance.
</details>

### Question 2: Reactive Operations

**What is the return type for a reactive HTTP client method that returns a single result?**

A) `Single<T>`
B) `Mono<T>`
C) `Future<T>`
D) `CompletableFuture<T>`

<details>
<summary>Answer</summary>

**B) Mono<T>**

Micronaut uses Project Reactor types. `Mono<T>` represents a stream of 0 or 1 item, perfect for single HTTP responses. `Flux<T>` is used for multiple items (e.g., streaming responses).
</details>

### Question 3: Client Configuration

**Where should you configure HTTP client timeouts in Micronaut?**

A) In the `@Client` annotation
B) In `application.yml` under `micronaut.http.client`
C) In the HTTP request object
D) Both B and C are correct

<details>
<summary>Answer</summary>

**D) Both B and C are correct**

You can set default timeouts in `application.yml`:
```yaml
micronaut:
  http:
    client:
      read-timeout: 30s
```

Or per-request:
```java
HttpRequest.GET("/users/micronaut").timeout(Duration.ofSeconds(10))
```
</details>

### Question 4: JSON Deserialization

**What annotation maps a JSON field `public_repos` to a Java field `publicRepos`?**

A) `@JsonName("public_repos")`
B) `@JsonProperty("public_repos")`
C) `@JsonField("public_repos")`
D) `@JsonMapping("public_repos")`

<details>
<summary>Answer</summary>

**B) @JsonProperty("public_repos")**

Jackson's `@JsonProperty` annotation maps JSON field names to Java properties:
```java
@JsonProperty("public_repos")
private Integer publicRepos;
```
</details>

### Question 5: Client Injection

**How do you inject a low-level HttpClient for a specific service?**

A) `@Inject HttpClient client;`
B) `@Inject @Client("https://api.example.com") HttpClient client;`
C) `@Inject @Named("example") HttpClient client;`
D) All of the above

<details>
<summary>Answer</summary>

**B) @Inject @Client("https://api.example.com") HttpClient client;**

The `@Client` qualifier specifies the base URL:
```java
@Inject
@Client("https://api.github.com")
HttpClient httpClient;
```

Option A injects a default client. Option C uses a named client configured in `application.yml`.
</details>

## 🔧 Troubleshooting

### Issue 1: Connection Timeout

**Problem:** Requests timeout after 10 seconds.

**Solution:** Increase timeout in `application.yml`:
```yaml
micronaut:
  http:
    client:
      read-timeout: 60s
```

### Issue 2: JSON Deserialization Error

**Problem:** `JsonMappingException: Unrecognized field`

**Solution:** Add `@JsonProperty` to match JSON field names:
```java
@JsonProperty("avatar_url")
private String avatarUrl;
```

Or ignore unknown fields:
```java
@JsonIgnoreProperties(ignoreUnknown = true)
public class User { }
```

### Issue 3: 429 Too Many Requests

**Problem:** GitHub API rate limiting.

**Solution:** Implement retry logic with exponential backoff:
```java
@Retryable(
    attempts = "3",
    delay = "2s",
    multiplier = "2.0"
)
User getUser(String username);
```

### Issue 4: SSL Certificate Errors

**Problem:** SSL handshake failures.

**Solution:** Configure SSL trust store or disable SSL validation (dev only):
```yaml
micronaut:
  http:
    client:
      ssl:
        insecure-trust-all-certificates: true  # DEV ONLY!
```

## 🌐 Real-World Applications

### 1. Microservices Communication

**Scenario:** Service A needs to call Service B's REST API.

**Implementation:**
```java
@Client("http://service-b:8081")
public interface ServiceBClient {
    @Get("/api/data/{id}")
    DataResponse getData(Long id);
}
```

### 2. Third-Party API Integration

**Scenario:** Integrate payment gateway (Stripe, PayPal).

**Implementation:**
```java
@Client("https://api.stripe.com")
@Header(name = "Authorization", value = "Bearer ${stripe.api-key}")
public interface StripeClient {
    @Post("/v1/charges")
    Charge createCharge(@Body ChargeRequest request);
}
```

### 3. API Gateway/Proxy

**Scenario:** Create an API gateway that proxies multiple services.

**Implementation:**
```java
@Controller("/proxy")
public class ProxyController {
    @Inject UserServiceClient userService;
    @Inject OrderServiceClient orderService;

    @Get("/user-orders/{userId}")
    public UserOrders getUserOrders(Long userId) {
        User user = userService.getUser(userId);
        List<Order> orders = orderService.getUserOrders(userId);
        return new UserOrders(user, orders);
    }
}
```

## 🚀 Best Practices

### 1. Use Declarative Clients by Default

Prefer `@Client` interfaces for type safety and simplicity:
```java
@Client("${api.base-url}")
public interface ApiClient {
    @Get("/endpoint")
    Data getData();
}
```

### 2. Configure Timeouts

Always set appropriate timeouts:
```yaml
micronaut:
  http:
    client:
      read-timeout: 30s
      connect-timeout: 5s
```

### 3. Enable Connection Pooling

Reuse connections for better performance:
```yaml
micronaut:
  http:
    client:
      pool:
        enabled: true
        max-connections: 50
```

### 4. Handle Errors Gracefully

Implement error handling:
```java
public Mono<User> getUser(String username) {
    return client.getUserReactive(username)
        .onErrorResume(e -> {
            log.error("Error fetching user", e);
            return Mono.empty();
        });
}
```

### 5. Use Reactive for I/O-Bound Operations

Reactive clients don't block threads:
```java
Flux<User> users = Flux.fromIterable(usernames)
    .flatMap(client::getUserReactive);
```

## 📚 Additional Resources

### Official Documentation
- [Micronaut HTTP Client Guide](https://docs.micronaut.io/latest/guide/#httpClient)
- [Declarative Clients](https://docs.micronaut.io/latest/guide/#clientAnnotation)
- [Low-Level HTTP Client](https://docs.micronaut.io/latest/guide/#lowLevelHttpClient)

### Related Lessons
- Lesson 05: Reactive Programming
- Lesson 12: GraphQL (uses HTTP client)
- Lesson 25: Circuit Breaker (resilient HTTP calls)

### External Resources
- [Project Reactor Documentation](https://projectreactor.io/docs)
- [GitHub API Documentation](https://docs.github.com/en/rest)

## 🎓 Summary

In this lesson, you learned:

✅ **Declarative HTTP Clients**: Create type-safe API clients with `@Client` interfaces
✅ **Low-Level Clients**: Use `HttpClient` for programmatic control
✅ **Blocking vs Reactive**: Support both synchronous and asynchronous operations
✅ **JSON Handling**: Automatic serialization/deserialization with Jackson
✅ **Configuration**: Set timeouts, connection pools, and custom headers
✅ **Testing**: Test HTTP clients with real API calls
✅ **Error Handling**: Implement fallbacks, retries, and timeouts

**Key Takeaway:** Micronaut's HTTP client combines compile-time safety, reactive support, and minimal boilerplate, making it ideal for microservices communication and third-party API integration.

## 🎯 Next Steps

Continue to **Lesson 12: GraphQL** to learn how to create and consume GraphQL APIs with Micronaut!

---

**Questions or issues?** Check the troubleshooting section or review the complete example code in the `example/` directory.
