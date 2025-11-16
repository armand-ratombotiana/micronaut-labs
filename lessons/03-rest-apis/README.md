# Lesson 03 — Building REST APIs with Micronaut

![Difficulty: Beginner to Intermediate](https://img.shields.io/badge/Difficulty-Beginner%20to%20Intermediate-yellow)
![Estimated Time: 90 minutes](https://img.shields.io/badge/Time-90%20minutes-blue)

## Description

Build a complete CRUD (Create, Read, Update, Delete) REST API with validation, error handling, and proper HTTP semantics. Learn how to create production-ready RESTful endpoints that handle edge cases and return appropriate status codes.

## Learning Objectives

By the end of this lesson, you will be able to:

1. Design RESTful endpoints following REST principles and HTTP semantics
2. Implement full CRUD operations (Create, Read, Update, Delete) with proper status codes
3. Apply Bean Validation (JSR-380) annotations to validate request payloads
4. Handle validation errors and return structured error responses
5. Implement global exception handlers for consistent error handling
6. Use different HTTP methods (@Get, @Post, @Put, @Delete) appropriately
7. Extract path variables, query parameters, and request bodies

## Estimated Time

- **Reading**: 20 minutes
- **Hands-on Lab**: 40 minutes
- **Exercises**: 30 minutes
- **Total**: ~90 minutes

## Prerequisites

### Required
- **Completion of Lessons 01 and 02**
- **Understanding of REST principles**
- **Basic knowledge of HTTP status codes**

### Verification

```bash
# Verify previous lessons
cd ../02-core-concepts/example
./mvnw test
```

## Required Files & Example Layout

```
lessons/03-rest-apis/
├── README.md
├── example/
│   ├── pom.xml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/example/micronaut/lesson03/
│   │   │   │   ├── Application.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── Task.java
│   │   │   │   │   ├── CreateTaskRequest.java
│   │   │   │   │   └── UpdateTaskRequest.java
│   │   │   │   ├── repository/
│   │   │   │   │   └── TaskRepository.java
│   │   │   │   ├── controller/
│   │   │   │   │   └── TaskController.java
│   │   │   │   └── exception/
│   │   │   │       ├── TaskNotFoundException.java
│   │   │   │       ├── ValidationError.java
│   │   │   │       └── GlobalExceptionHandler.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── logback.xml
│   │   └── test/
│   │       └── java/example/micronaut/lesson03/
│   │           ├── TaskControllerTest.java
│   │           └── ValidationTest.java
│   └── mvnw
├── exercises.md
└── solution/
    └── README.md
```

---

## Concept Theory

### REST Principles

**REST** (Representational State Transfer) is an architectural style for designing networked applications. Key principles:

1. **Resources** - Everything is a resource (Task, User, Order)
2. **HTTP Methods** - Use standard HTTP verbs
3. **Stateless** - Each request contains all necessary information
4. **Uniform Interface** - Consistent API design
5. **Resource Representations** - JSON, XML, etc.

### HTTP Methods & CRUD Mapping

```
CRUD Operation  →  HTTP Method  →  Endpoint          →  Status Code
──────────────────────────────────────────────────────────────────────
Create          →  POST         →  /tasks            →  201 Created
Read (all)      →  GET          →  /tasks            →  200 OK
Read (one)      →  GET          →  /tasks/{id}       →  200 OK / 404 Not Found
Update          →  PUT          →  /tasks/{id}       →  200 OK / 404 Not Found
Delete          →  DELETE       →  /tasks/{id}       →  204 No Content / 404 Not Found
```

### HTTP Status Codes

**Success Codes**:
- `200 OK` - Request succeeded (GET, PUT)
- `201 Created` - Resource created (POST)
- `204 No Content` - Success with no response body (DELETE)

**Client Error Codes**:
- `400 Bad Request` - Invalid request (validation failed)
- `404 Not Found` - Resource doesn't exist
- `409 Conflict` - Resource conflict (duplicate)

**Server Error Codes**:
- `500 Internal Server Error` - Unexpected server error

### Request/Response Flow

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ POST /tasks
       │ {"title": "Learn Micronaut", "done": false}
       ▼
┌──────────────────────┐
│   TaskController     │
│   @Post              │
└──────┬───────────────┘
       │ Validation
       │ (@Valid)
       ▼
┌──────────────────────┐
│  Bean Validator      │
│  Check constraints   │
└──────┬───────────────┘
       │ Valid ✓
       ▼
┌──────────────────────┐
│  TaskRepository      │
│  save(task)          │
└──────┬───────────────┘
       │ Task saved
       ▼
┌──────────────────────┐
│   Response           │
│   201 Created        │
│   Location: /tasks/1 │
│   {"id": 1, ...}     │
└──────────────────────┘
```

### Validation Annotations

Common JSR-380 (Bean Validation) annotations:

```java
@NotNull        // Must not be null
@NotBlank       // Must not be null or empty (strings)
@Size(min, max) // String/collection size constraints
@Min(value)     // Minimum numeric value
@Max(value)     // Maximum numeric value
@Email          // Valid email format
@Pattern(regex) // Matches regex pattern
@Past           // Date in the past
@Future         // Date in the future
```

### Error Response Structure

Consistent error responses:

```json
{
  "message": "Validation failed",
  "errors": [
    {
      "field": "title",
      "message": "must not be blank"
    }
  ],
  "timestamp": "2025-01-15T10:30:00Z",
  "path": "/tasks"
}
```

---

## Hands-on Lab

### Step 1: Create the Project Structure

```bash
cd lessons/03-rest-apis/example
```

Or create from scratch:

```bash
mn create-app example.micronaut.lesson03 \
  --build maven \
  --lang java \
  --features validation,lombok
```

### Step 2: Create the Task Model

Create `src/main/java/example/micronaut/lesson03/model/Task.java`:

```java
package example.micronaut.lesson03.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Task entity representing a todo item.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {
    private Long id;
    private String title;
    private String description;
    private Boolean done;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Creates a new task from a create request.
     */
    public static Task from(CreateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDone(false);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        return task;
    }

    /**
     * Updates this task from an update request.
     */
    public void updateFrom(UpdateTaskRequest request) {
        if (request.getTitle() != null) {
            this.title = request.getTitle();
        }
        if (request.getDescription() != null) {
            this.description = request.getDescription();
        }
        if (request.getDone() != null) {
            this.done = request.getDone();
        }
        this.updatedAt = Instant.now();
    }
}
```

### Step 3: Create Request DTOs with Validation

Create `src/main/java/example/micronaut/lesson03/model/CreateTaskRequest.java`:

```java
package example.micronaut.lesson03.model;

import io.micronaut.core.annotation.Introspected;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new task.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class CreateTaskRequest {

    @NotBlank(message = "Title must not be blank")
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
}
```

Create `src/main/java/example/micronaut/lesson03/model/UpdateTaskRequest.java`:

```java
package example.micronaut.lesson03.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing task.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class UpdateTaskRequest {

    @Nullable
    @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters")
    private String title;

    @Nullable
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Nullable
    private Boolean done;
}
```

### Step 4: Create In-Memory Repository

Create `src/main/java/example/micronaut/lesson03/repository/TaskRepository.java`:

```java
package example.micronaut.lesson03.repository;

import example.micronaut.lesson03.model.Task;
import jakarta.inject.Singleton;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for tasks.
 * In production, this would be replaced with a database.
 */
@Singleton
public class TaskRepository {

    private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Finds all tasks.
     */
    public List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    /**
     * Finds a task by ID.
     */
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    /**
     * Saves a new task.
     */
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(idGenerator.getAndIncrement());
        }
        tasks.put(task.getId(), task);
        return task;
    }

    /**
     * Updates an existing task.
     */
    public Optional<Task> update(Long id, Task task) {
        if (!tasks.containsKey(id)) {
            return Optional.empty();
        }
        task.setId(id);
        tasks.put(id, task);
        return Optional.of(task);
    }

    /**
     * Deletes a task by ID.
     * @return true if deleted, false if not found
     */
    public boolean deleteById(Long id) {
        return tasks.remove(id) != null;
    }

    /**
     * Counts all tasks.
     */
    public long count() {
        return tasks.size();
    }
}
```

### Step 5: Create Custom Exception

Create `src/main/java/example/micronaut/lesson03/exception/TaskNotFoundException.java`:

```java
package example.micronaut.lesson03.exception;

/**
 * Exception thrown when a task is not found.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task with ID " + id + " not found");
    }
}
```

### Step 6: Create Validation Error Response

Create `src/main/java/example/micronaut/lesson03/exception/ValidationError.java`:

```java
package example.micronaut.lesson03.exception;

import io.micronaut.core.annotation.Introspected;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Structured validation error response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Introspected
public class ValidationError {

    private String message;
    private List<FieldError> errors;
    private Instant timestamp;
    private String path;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Introspected
    public static class FieldError {
        private String field;
        private String message;
    }
}
```

### Step 7: Create Global Exception Handler

Create `src/main/java/example/micronaut/lesson03/exception/GlobalExceptionHandler.java`:

```java
package example.micronaut.lesson03.exception;

import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.Error;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import io.micronaut.validation.exceptions.ConstraintExceptionHandler;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for consistent error responses.
 */
@Slf4j
@Singleton
@Requires(classes = {ConstraintViolationException.class, ExceptionHandler.class})
public class GlobalExceptionHandler implements ExceptionHandler<ConstraintViolationException, HttpResponse<ValidationError>> {

    /**
     * Handles validation constraint violations.
     */
    @Override
    public HttpResponse<ValidationError> handle(HttpRequest request, ConstraintViolationException exception) {
        List<ValidationError.FieldError> errors = exception.getConstraintViolations()
            .stream()
            .map(violation -> new ValidationError.FieldError(
                getFieldName(violation),
                violation.getMessage()
            ))
            .collect(Collectors.toList());

        ValidationError error = new ValidationError(
            "Validation failed",
            errors,
            Instant.now(),
            request.getPath()
        );

        log.warn("Validation error on {}: {}", request.getPath(), errors);

        return HttpResponse.badRequest(error);
    }

    private String getFieldName(ConstraintViolation<?> violation) {
        String propertyPath = violation.getPropertyPath().toString();
        // Extract field name from property path (e.g., "createTask.title" -> "title")
        int lastDot = propertyPath.lastIndexOf('.');
        return lastDot >= 0 ? propertyPath.substring(lastDot + 1) : propertyPath;
    }

    /**
     * Handles TaskNotFoundException.
     */
    @Error(exception = TaskNotFoundException.class)
    @Produces
    public HttpResponse<String> handleTaskNotFound(HttpRequest request, TaskNotFoundException exception) {
        log.warn("Task not found on {}: {}", request.getPath(), exception.getMessage());
        return HttpResponse.notFound(exception.getMessage());
    }
}
```

### Step 8: Create REST Controller

Create `src/main/java/example/micronaut/lesson03/controller/TaskController.java`:

```java
package example.micronaut.lesson03.controller;

import example.micronaut.lesson03.exception.TaskNotFoundException;
import example.micronaut.lesson03.model.CreateTaskRequest;
import example.micronaut.lesson03.model.Task;
import example.micronaut.lesson03.model.UpdateTaskRequest;
import example.micronaut.lesson03.repository.TaskRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

/**
 * REST controller for Task CRUD operations.
 */
@Slf4j
@Controller("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * GET /api/tasks - List all tasks
     */
    @Get
    public List<Task> listTasks() {
        log.info("Listing all tasks");
        return taskRepository.findAll();
    }

    /**
     * GET /api/tasks/{id} - Get task by ID
     */
    @Get("/{id}")
    public Task getTask(@PathVariable Long id) {
        log.info("Getting task with id: {}", id);
        return taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));
    }

    /**
     * POST /api/tasks - Create new task
     */
    @Post
    public HttpResponse<Task> createTask(@Valid @Body CreateTaskRequest request) {
        log.info("Creating task: {}", request.getTitle());

        Task task = Task.from(request);
        Task saved = taskRepository.save(task);

        log.info("Task created with id: {}", saved.getId());

        return HttpResponse.created(saved)
            .header("Location", "/api/tasks/" + saved.getId());
    }

    /**
     * PUT /api/tasks/{id} - Update existing task
     */
    @Put("/{id}")
    public Task updateTask(@PathVariable Long id, @Valid @Body UpdateTaskRequest request) {
        log.info("Updating task with id: {}", id);

        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new TaskNotFoundException(id));

        task.updateFrom(request);
        taskRepository.save(task);

        log.info("Task updated: {}", id);

        return task;
    }

    /**
     * DELETE /api/tasks/{id} - Delete task
     */
    @Delete("/{id}")
    public HttpResponse<Void> deleteTask(@PathVariable Long id) {
        log.info("Deleting task with id: {}", id);

        boolean deleted = taskRepository.deleteById(id);
        if (!deleted) {
            throw new TaskNotFoundException(id);
        }

        log.info("Task deleted: {}", id);

        return HttpResponse.noContent();
    }

    /**
     * GET /api/tasks/count - Count all tasks
     */
    @Get("/count")
    public long countTasks() {
        long count = taskRepository.count();
        log.info("Task count: {}", count);
        return count;
    }
}
```

### Step 9: Configure Application

Edit `src/main/resources/application.yml`:

```yaml
micronaut:
  application:
    name: lesson03
  server:
    port: 8080
    cors:
      enabled: true

logger:
  levels:
    example.micronaut.lesson03: INFO
```

### Step 10: Build and Run

```bash
# Build
./mvnw clean compile

# Run
./mvnw mn:run
```

**Expected Output**:
```
INFO  Startup completed in 1234ms. Server Running: http://localhost:8080
```

### Step 11: Test the API

```bash
# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Learn Micronaut", "description": "Complete lesson 03"}'

# Expected: 201 Created with Location header
# {"id":1,"title":"Learn Micronaut","description":"Complete lesson 03","done":false,...}

# List all tasks
curl http://localhost:8080/api/tasks

# Get specific task
curl http://localhost:8080/api/tasks/1

# Update task
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{"done": true}'

# Delete task
curl -X DELETE http://localhost:8080/api/tasks/1

# Test validation (should fail)
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "AB"}'

# Expected: 400 Bad Request with validation errors
```

---

## Example Code Snippets

### Advanced Query Parameters

```java
@Get
public List<Task> listTasks(
        @QueryValue Optional<Boolean> done,
        @QueryValue(defaultValue = "0") int page,
        @QueryValue(defaultValue = "20") int size) {

    List<Task> tasks = taskRepository.findAll();

    // Filter by done status
    if (done.isPresent()) {
        tasks = tasks.stream()
            .filter(t -> t.getDone().equals(done.get()))
            .collect(Collectors.toList());
    }

    // Pagination
    return tasks.stream()
        .skip((long) page * size)
        .limit(size)
        .collect(Collectors.toList());
}
```

### Custom Validation

```java
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@Pattern(regexp = "^[A-Z].*", message = "Must start with uppercase letter")
public @interface StartsWithCapital {
    String message() default "Must start with a capital letter";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

// Usage
@StartsWithCapital
private String title;
```

---

## Exercises

### Exercise 1: Add Pagination Support

**Task**: Add pagination to the GET /api/tasks endpoint with page, size, and total count.

**Acceptance Criteria**:
- Accepts `?page=0&size=10` query parameters
- Returns paginated results
- Includes metadata: total count, current page, total pages
- Tests verify pagination works correctly

**Response Format**:
```json
{
  "content": [...],
  "page": 0,
  "size": 10,
  "totalElements": 100,
  "totalPages": 10
}
```

**Verification**:
```bash
curl "http://localhost:8080/api/tasks?page=0&size=5"
```

### Exercise 2: Add Search by Title

**Task**: Add GET /api/tasks/search?title={query} endpoint that searches tasks by title (case-insensitive).

**Acceptance Criteria**:
- Endpoint accepts title query parameter
- Returns tasks where title contains the search term (case-insensitive)
- Returns empty list if no matches
- Tests verify search works

**Verification**:
```bash
curl "http://localhost:8080/api/tasks/search?title=micronaut"
```

### Exercise 3: Add Bulk Delete

**Task**: Add DELETE /api/tasks endpoint that deletes multiple tasks by IDs.

**Acceptance Criteria**:
- Accepts array of IDs in request body
- Deletes all specified tasks
- Returns count of deleted tasks
- Returns 404 if any ID doesn't exist
- Tests verify bulk delete

**Request**:
```json
{
  "ids": [1, 2, 3]
}
```

**Response**:
```json
{
  "deleted": 3
}
```

---

## Quiz

### Question 1 (Multiple Choice)

**Which annotation is used to validate request body parameters?**

- [ ] @Validate
- [x] @Valid
- [ ] @Check
- [ ] @Constraint

**Explanation**: @Valid triggers validation of the annotated parameter using Bean Validation (JSR-380) constraints.

---

### Question 2 (Multiple Choice)

**What HTTP status code should be returned when creating a new resource successfully?**

- [ ] 200 OK
- [x] 201 Created
- [ ] 204 No Content
- [ ] 202 Accepted

**Explanation**: 201 Created indicates successful resource creation. The Location header should point to the new resource.

---

### Question 3 (Short Answer)

**What is the difference between @PathVariable and @QueryValue?**

**Answer**: @PathVariable extracts values from the URL path (e.g., /tasks/{id}), while @QueryValue extracts values from query parameters (e.g., /tasks?done=true). Path variables are typically used for resource identification, while query parameters are used for filtering, sorting, or pagination.

**Keywords**: path, query, URL, parameters, filtering, identification

---

### Question 4 (Multiple Choice)

**Which HTTP status code should be returned when a resource is not found?**

- [ ] 400 Bad Request
- [ ] 204 No Content
- [x] 404 Not Found
- [ ] 500 Internal Server Error

**Explanation**: 404 Not Found indicates the requested resource doesn't exist.

---

### Question 5 (True/False)

**RESTful APIs should use verbs in endpoint paths (e.g., /getTasks).**

- [ ] True
- [x] False

**Explanation**: False. RESTful APIs should use nouns for resources and HTTP methods for actions (e.g., GET /tasks, not /getTasks).

---

## Solutions

Complete solutions for all exercises are available in the [solution/](solution/) directory.

Key files:
- [TaskController.java](solution/TaskController.java) - With pagination and search
- [BulkDeleteRequest.java](solution/BulkDeleteRequest.java) - Bulk delete DTO
- [Page.java](solution/Page.java) - Pagination wrapper

---

## Checkpoint Tests

### Test 1: Create Task

```bash
RESPONSE=$(curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Test Task", "description": "Testing"}' \
  -s -w "%{http_code}")

echo $RESPONSE | grep -q "201" && echo "PASS" || echo "FAIL"
```

### Test 2: Validation Error

```bash
RESPONSE=$(curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": ""}' \
  -s -o /dev/null -w "%{http_code}")

[[ "$RESPONSE" == "400" ]] && echo "PASS" || echo "FAIL"
```

### Test 3: Get Task

```bash
curl -fsS http://localhost:8080/api/tasks/1 && echo "PASS" || echo "FAIL"
```

### Test 4: Delete Task

```bash
RESPONSE=$(curl -X DELETE http://localhost:8080/api/tasks/1 \
  -s -o /dev/null -w "%{http_code}")

[[ "$RESPONSE" == "204" ]] && echo "PASS" || echo "FAIL"
```

### Test 5: Unit Tests

```bash
./mvnw test
```

---

## Troubleshooting

### Error: "Validation failed for argument"

**Symptom**:
```
jakarta.validation.ConstraintViolationException:
createTask.request.title: must not be blank
```

**Cause**: Request body violates validation constraints.

**Solution**: Ensure request meets validation rules:
```java
{
  "title": "Valid title",  // Not blank, 3-100 chars
  "description": "..."     // Optional, max 500 chars
}
```

---

### Error: "Task with ID X not found"

**Symptom**: GET /api/tasks/999 returns 404

**Cause**: Task doesn't exist in repository.

**Solution**:
1. Check that task was created successfully
2. Verify ID is correct
3. Check logs for task creation

---

### Validation Not Working

**Symptom**: Invalid requests pass through without errors

**Possible Causes**:
1. Missing @Valid annotation on controller method
2. Validation dependency not included
3. DTO class missing @Introspected

**Solution**:
```xml
<!-- Ensure dependency is included -->
<dependency>
    <groupId>io.micronaut.validation</groupId>
    <artifactId>micronaut-validation</artifactId>
</dependency>
```

```java
// Ensure @Valid is present
@Post
public HttpResponse<Task> create(@Valid @Body CreateTaskRequest request) {
    // ...
}

// Ensure DTO has @Introspected
@Introspected
public class CreateTaskRequest {
    // ...
}
```

---

### Error: "No bean of type TaskRepository exists"

**Symptom**: Application fails to start

**Cause**: Repository not annotated with @Singleton

**Solution**:
```java
@Singleton  // Don't forget this!
public class TaskRepository {
    // ...
}
```

---

## Next Steps

Congratulations on completing Lesson 03! 🎉

### What You Learned

✅ RESTful API design principles
✅ Full CRUD implementation with proper HTTP methods
✅ Bean Validation with JSR-380 annotations
✅ Global exception handling
✅ Structured error responses
✅ Path variables and query parameters

### Continue Learning

- **Next Lesson**: [04 - Micronaut Data (JPA & Repositories)](../04-micronaut-data/README.md)
- **Related Topics**:
  - [09 - OpenAPI & Swagger](../09-openapi-swagger/README.md) - API documentation
  - [27 - OpenAPI Advanced](../27-openapi-advanced/README.md) - API versioning

### Additional Resources

- [Micronaut HTTP Server](https://docs.micronaut.io/latest/guide/#httpServer)
- [Micronaut Validation](https://docs.micronaut.io/latest/guide/#validator)
- [Bean Validation Specification](https://beanvalidation.org/)
- [RESTful API Design Best Practices](https://restfulapi.net/)

---

## Tags

`micronaut` `rest-api` `crud` `validation` `http` `json` `error-handling` `jsr-380`

---

// Generated by Micronaut Mastery Prompt — verify before production use
