# Lesson 21: Microservices Patterns with Micronaut

## 📚 Overview

Learn how to build production-ready microservices using proven architectural patterns with Micronaut framework.

**Duration:** 90-120 minutes
**Difficulty:** Advanced
**Prerequisites:** Lessons 01-20

## 🎯 Learning Objectives

By the end of this lesson, you will:

1. Understand microservices architectural patterns
2. Implement service-to-service communication
3. Handle distributed transactions
4. Implement API composition pattern
5. Use service registry and discovery
6. Implement circuit breaker pattern
7. Handle distributed logging and tracing
8. Implement health checks for microservices

## 📖 Core Concepts

### Microservices Architecture

**Microservices** are small, autonomous services that work together. Each service:
- Runs in its own process
- Communicates via lightweight mechanisms (HTTP/REST, messaging)
- Is independently deployable
- Owns its own data
- Can be written in different languages

### Key Patterns

#### 1. Service Discovery Pattern
Services register themselves and discover other services dynamically.

```yaml
# application.yml
consul:
  client:
    registration:
      enabled: true
    defaultZone: http://localhost:8500
```

#### 2. API Gateway Pattern
Single entry point for all client requests, routes to appropriate microservices.

```java
@Client("${services.orders.url}")
public interface OrderServiceClient {
    @Get("/orders/{id}")
    Order getOrder(Long id);
}
```

#### 3. Circuit Breaker Pattern
Prevents cascading failures when a service is down.

```java
@CircuitBreaker(attempts = "3", delay = "2s", reset = "30s")
public Order getOrder(Long id) {
    return orderClient.getOrder(id);
}
```

#### 4. API Composition Pattern
Aggregates data from multiple services.

```java
public class OrderDetailsService {
    public OrderDetails getOrderDetails(Long orderId) {
        Order order = orderService.getOrder(orderId);
        User user = userService.getUser(order.getUserId());
        Payment payment = paymentService.getPayment(orderId);

        return new OrderDetails(order, user, payment);
    }
}
```

## 🛠️ Hands-On Lab

### Architecture

We'll build a simple e-commerce system with 3 microservices:

1. **User Service** (Port 8081) - Manages users
2. **Order Service** (Port 8082) - Manages orders
3. **API Gateway** (Port 8080) - Aggregates and routes requests

### Step 1: Create User Service

```java
// UserController.java
@Controller("/users")
public class UserController {

    @Get("/{id}")
    public HttpResponse<User> getUser(Long id) {
        // Fetch user from database
        User user = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found"));
        return HttpResponse.ok(user);
    }

    @Post
    public HttpResponse<User> createUser(@Body User user) {
        User saved = userRepository.save(user);
        return HttpResponse.created(saved);
    }
}
```

### Step 2: Create Order Service

```java
// OrderController.java
@Controller("/orders")
public class OrderController {

    @Inject
    private OrderRepository orderRepository;

    @Get("/{id}")
    public HttpResponse<Order> getOrder(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Order not found"));
        return HttpResponse.ok(order);
    }

    @Post
    public HttpResponse<Order> createOrder(@Body Order order) {
        Order saved = orderRepository.save(order);
        return HttpResponse.created(saved);
    }
}
```

### Step 3: Create API Gateway with Service Clients

```java
// UserServiceClient.java
@Client("http://localhost:8081")
public interface UserServiceClient {

    @Get("/users/{id}")
    User getUser(Long id);
}

// OrderServiceClient.java
@Client("http://localhost:8082")
public interface OrderServiceClient {

    @Get("/orders/{id}")
    Order getOrder(Long id);
}
```

### Step 4: Implement API Composition

```java
// GatewayController.java
@Controller("/api")
public class GatewayController {

    @Inject
    private UserServiceClient userService;

    @Inject
    private OrderServiceClient orderService;

    @Get("/orders/{orderId}/details")
    public OrderDetails getOrderDetails(Long orderId) {
        // Fetch data from multiple services
        Order order = orderService.getOrder(orderId);
        User user = userService.getUser(order.getUserId());

        return new OrderDetails(order, user);
    }
}
```

### Step 5: Add Health Checks

```java
// OrderServiceHealthIndicator.java
@Singleton
public class OrderServiceHealthIndicator implements HealthIndicator {

    @Inject
    private OrderServiceClient orderService;

    @Override
    public Publisher<HealthResult> getResult() {
        return Mono.fromCallable(() -> {
            try {
                orderService.getOrder(1L); // Test call
                return HealthResult.builder("orderService", HealthStatus.UP)
                    .build();
            } catch (Exception e) {
                return HealthResult.builder("orderService", HealthStatus.DOWN)
                    .details(Map.of("error", e.getMessage()))
                    .build();
            }
        });
    }
}
```

## 📝 Exercises

### Exercise 1: Add Product Service

Create a third microservice for products and integrate it with the API Gateway.

**Requirements:**
- Product service on port 8083
- Products with id, name, price
- Gateway endpoint: `/api/products/{id}`

### Exercise 2: Implement Circuit Breaker

Add circuit breaker to the gateway's service clients.

**Requirements:**
- Use `@CircuitBreaker` annotation
- Configure fallback methods
- Test with service failures

### Exercise 3: Add Distributed Tracing

Implement distributed tracing across all services.

**Requirements:**
- Add Jaeger dependency
- Configure trace IDs
- View traces in Jaeger UI

## 🧪 Testing

### Integration Test Example

```java
@MicronautTest
class GatewayIntegrationTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testOrderDetails() {
        // Arrange
        Long orderId = 1L;

        // Act
        OrderDetails details = client.toBlocking()
            .retrieve(HttpRequest.GET("/api/orders/" + orderId + "/details"),
                     OrderDetails.class);

        // Assert
        assertThat(details).isNotNull();
        assertThat(details.getOrder().getId()).isEqualTo(orderId);
        assertThat(details.getUser()).isNotNull();
    }
}
```

## 🔧 Troubleshooting

### Issue 1: Service Discovery Fails

**Problem:** Services can't find each other

**Solution:**
```yaml
# Ensure Consul is running
docker run -d -p 8500:8500 consul

# Check service registration
curl http://localhost:8500/v1/catalog/services
```

### Issue 2: Circuit Opens Too Quickly

**Problem:** Circuit breaker trips on first failure

**Solution:**
```java
@CircuitBreaker(
    attempts = "5",        // Increase attempts
    delay = "2s",          // Delay between retries
    multiplier = "2",      // Exponential backoff
    reset = "60s"          // Reset timeout
)
```

### Issue 3: Request Timeout

**Problem:** Gateway times out waiting for services

**Solution:**
```yaml
micronaut:
  http:
    client:
      read-timeout: 30s
```

## 🌐 Real-World Applications

### 1. E-Commerce Platform
- User Service: Authentication, profiles
- Product Service: Catalog, inventory
- Order Service: Order processing
- Payment Service: Payment processing
- Notification Service: Emails, SMS

### 2. Banking System
- Account Service: Account management
- Transaction Service: Money transfers
- Fraud Detection Service: Real-time analysis
- Notification Service: Alerts

### 3. Social Media Platform
- User Service: Profiles, authentication
- Post Service: Content creation
- Feed Service: Timeline aggregation
- Notification Service: Real-time updates
- Media Service: Image/video storage

## 🚀 Best Practices

### 1. Database Per Service
Each microservice should own its database:

```yaml
# user-service/application.yml
datasources:
  default:
    url: jdbc:postgresql://localhost:5432/users_db
```

### 2. API Versioning
Version your APIs from day one:

```java
@Controller("/v1/users")
public class UserControllerV1 { }

@Controller("/v2/users")
public class UserControllerV2 { }
```

### 3. Graceful Degradation
Provide fallback responses:

```java
@CircuitBreaker
@Fallback
public Order getOrder(Long id) {
    return orderClient.getOrder(id);
}

public Order getOrderFallback(Long id) {
    return new Order(id, "UNAVAILABLE");
}
```

### 4. Centralized Logging
Use correlation IDs:

```java
@Filter("/**")
public class CorrelationIdFilter implements HttpServerFilter {

    @Override
    public Publisher<MutableHttpResponse<?>> doFilter(HttpRequest<?> request,
                                                       ServerFilterChain chain) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);
        return chain.proceed(request);
    }
}
```

### 5. Security
Implement OAuth2/JWT for service-to-service auth:

```java
@Secured(SecurityRule.IS_AUTHENTICATED)
@Controller("/orders")
public class OrderController { }
```

## 📚 Additional Resources

### Official Documentation
- [Micronaut Service Discovery](https://docs.micronaut.io/latest/guide/#serviceDiscovery)
- [Micronaut HTTP Client](https://docs.micronaut.io/latest/guide/#httpClient)
- [Microservices Patterns (Book)](https://microservices.io/patterns/)

### Tools
- [Consul](https://www.consul.io/) - Service discovery
- [Jaeger](https://www.jaegertracing.io/) - Distributed tracing
- [Prometheus](https://prometheus.io/) - Metrics
- [Grafana](https://grafana.com/) - Visualization

## 🎓 Summary

In this lesson, you learned:

✅ Microservices architecture principles
✅ Service-to-service communication patterns
✅ API Gateway pattern implementation
✅ Service discovery with Consul
✅ Circuit breaker for resilience
✅ Health checks for microservices
✅ Distributed tracing
✅ Best practices for production

**Key Takeaway:** Microservices provide scalability and flexibility but require careful design of communication, resilience, and monitoring patterns.

## 🎯 Next Steps

Continue to **Lesson 22: Kubernetes Deployment** to learn how to deploy and orchestrate your microservices!

---

**Questions or issues?** Check the example code in `example/` directory or review the troubleshooting section.
