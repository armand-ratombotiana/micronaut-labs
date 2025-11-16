# Lesson 04 — Micronaut Data: JPA & Repositories

![Difficulty: Intermediate](https://img.shields.io/badge/Difficulty-Intermediate-yellow)
![Estimated Time: 120 minutes](https://img.shields.io/badge/Time-120%20minutes-blue)

## Description

Learn how to persist data using Micronaut Data with JPA repositories. Build a complete CRUD application with database integration using both H2 (development) and PostgreSQL (production). Master the repository pattern and understand how Micronaut Data eliminates boilerplate code.

## Learning Objectives

By the end of this lesson, you will be able to:

1. Configure datasources for H2 and PostgreSQL databases
2. Create JPA entities with proper annotations and relationships
3. Implement repositories using Micronaut Data
4. Understand compile-time repository generation
5. Write custom query methods and JPQL queries
6. Use Testcontainers for database integration testing
7. Handle transactions declaratively with @Transactional

## Estimated Time

- **Reading**: 25 minutes
- **Hands-on Lab**: 50 minutes
- **Exercises**: 45 minutes
- **Total**: ~120 minutes

## Prerequisites

### Required
- **Completion of Lessons 01-03**
- **Understanding of SQL basics**
- **Basic knowledge of JPA/Hibernate**

### Optional
- **Docker** - For running PostgreSQL
- **Database client** - DBeaver, pgAdmin, etc.

### Verification

```bash
# Verify Docker (optional)
docker --version

# Start PostgreSQL (if using Docker)
docker run -d --name postgres-lesson04 \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=contactsdb \
  -p 5432:5432 \
  postgres:15-alpine
```

## Required Files & Example Layout

```
lessons/04-micronaut-data/
├── README.md
├── example/
│   ├── pom.xml
│   ├── docker-compose.yml
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/example/micronaut/lesson04/
│   │   │   │   ├── Application.java
│   │   │   │   ├── entity/
│   │   │   │   │   ├── Contact.java
│   │   │   │   │   └── Address.java
│   │   │   │   ├── repository/
│   │   │   │   │   ├── ContactRepository.java
│   │   │   │   │   └── AddressRepository.java
│   │   │   │   └── controller/
│   │   │   │       └── ContactController.java
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       ├── application-dev.yml
│   │   │       ├── application-prod.yml
│   │   │       └── application-test.yml
│   │   └── test/
│   │       └── java/example/micronaut/lesson04/
│   │           ├── ContactRepositoryTest.java
│   │           └── ContactControllerTest.java
│   └── mvnw
└── solution/
    └── README.md
```

---

## Concept Theory

### What is Micronaut Data?

**Micronaut Data** is a database access toolkit that uses ahead-of-time (AOT) compilation to pre-compute queries at compile time. Unlike traditional JPA providers, Micronaut Data:

- ✅ Generates repository implementations at **compile time**
- ✅ Eliminates **reflection** overhead
- ✅ Provides **faster startup** and lower memory usage
- ✅ Supports **multiple databases** (SQL and NoSQL)
- ✅ Compatible with **JPA** and **JDBC**

### Micronaut Data vs Spring Data

```
Spring Data JPA                   Micronaut Data
───────────────                   ───────────────
Runtime proxy creation       →    Compile-time generation
Reflection-based            →    AOT compilation
Slower startup              →    Fast startup (~1s)
Higher memory usage         →    Lower memory usage
Query generation at runtime →    Query generation at compile time
```

### JPA Entity Lifecycle

```
┌──────────────┐
│ Transient    │  New object, not persisted
└──────┬───────┘
       │ persist()
       ▼
┌──────────────┐
│ Managed      │  Tracked by EntityManager
└──────┬───────┘
       │ flush()/commit()
       ▼
┌──────────────┐
│ Database     │  Persisted to database
└──────┬───────┘
       │ find()
       ▼
┌──────────────┐
│ Managed      │  Retrieved and tracked
└──────┬───────┘
       │ remove()
       ▼
┌──────────────┐
│ Removed      │  Marked for deletion
└──────────────┘
```

### Repository Pattern

The repository pattern provides an abstraction layer between the application logic and data access:

```java
// Interface (you write)
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByLastName(String lastName);
    Optional<Contact> findByEmail(String email);
}

// Implementation (Micronaut Data generates at compile time)
// - Parses method names
// - Generates SQL queries
// - Handles parameter binding
// - Manages transactions
```

### Method Name Query Derivation

Micronaut Data derives queries from method names:

| Method Name | Generated Query |
|-------------|-----------------|
| `findByLastName(String name)` | `SELECT * FROM contact WHERE last_name = ?` |
| `findByEmailAndActive(String email, Boolean active)` | `SELECT * FROM contact WHERE email = ? AND active = ?` |
| `findByAgeGreaterThan(Integer age)` | `SELECT * FROM contact WHERE age > ?` |
| `countByLastName(String name)` | `SELECT COUNT(*) FROM contact WHERE last_name = ?` |
| `deleteByEmail(String email)` | `DELETE FROM contact WHERE email = ?` |

**Supported Keywords**: `find`, `save`, `update`, `delete`, `count`, `exists`, `By`, `And`, `Or`, `GreaterThan`, `LessThan`, `Like`, `OrderBy`, etc.

### JPA Annotations

```java
@Entity                          // Marks class as JPA entity
@Table(name = "contacts")        // Database table name
@Id                              // Primary key
@GeneratedValue                  // Auto-generated value
@Column(name = "email", unique = true)  // Column mapping
@OneToMany                       // One-to-many relationship
@ManyToOne                       // Many-to-one relationship
@JoinColumn                      // Foreign key column
```

---

## Hands-on Lab

### Step 1: Create Project with Dependencies

Update `pom.xml` to include Micronaut Data dependencies:

```xml
<dependencies>
    <!-- Micronaut Data JPA -->
    <dependency>
        <groupId>io.micronaut.data</groupId>
        <artifactId>micronaut-data-hibernate-jpa</artifactId>
    </dependency>

    <!-- H2 Database (for development) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- PostgreSQL Driver (for production) -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- JDBC Connection Pool -->
    <dependency>
        <groupId>io.micronaut.sql</groupId>
        <artifactId>micronaut-jdbc-hikari</artifactId>
    </dependency>
</dependencies>
```

### Step 2: Configure Datasources

Create `src/main/resources/application.yml`:

```yaml
micronaut:
  application:
    name: lesson04

datasources:
  default:
    url: jdbc:h2:mem:devDb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driverClassName: org.h2.Driver
    username: sa
    password: ''
    schema-generate: CREATE_DROP
    dialect: H2

jpa:
  default:
    properties:
      hibernate:
        hbm2ddl:
          auto: update
        show_sql: true
        format_sql: true
```

Create `src/main/resources/application-prod.yml`:

```yaml
datasources:
  default:
    url: ${JDBC_URL:`jdbc:postgresql://localhost:5432/contactsdb`}
    driverClassName: org.postgresql.Driver
    username: ${JDBC_USER:postgres}
    password: ${JDBC_PASSWORD:postgres}
    schema-generate: NONE
    dialect: POSTGRES

jpa:
  default:
    properties:
      hibernate:
        hbm2ddl:
          auto: validate
        show_sql: false
```

### Step 3: Create JPA Entity

Create `src/main/java/example/micronaut/lesson04/entity/Contact.java`:

```java
package example.micronaut.lesson04.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "contacts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### Step 4: Create Repository

Create `src/main/java/example/micronaut/lesson04/repository/ContactRepository.java`:

```java
package example.micronaut.lesson04.repository;

import example.micronaut.lesson04.entity.Contact;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Contact entity.
 * Micronaut Data generates implementation at compile time.
 */
@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Method name query derivation
    List<Contact> findByLastName(String lastName);

    Optional<Contact> findByEmail(String email);

    List<Contact> findByFirstNameContainsIgnoreCase(String firstName);

    long countByLastName(String lastName);

    boolean existsByEmail(String email);

    // Custom JPQL query
    @Query("SELECT c FROM Contact c WHERE c.firstName = :firstName AND c.lastName = :lastName")
    Optional<Contact> findByFullName(String firstName, String lastName);

    // Custom native query
    @Query(value = "SELECT * FROM contacts WHERE phone_number LIKE :pattern", nativeQuery = true)
    List<Contact> findByPhonePattern(String pattern);
}
```

### Step 5: Create Controller

Create `src/main/java/example/micronaut/lesson04/controller/ContactController.java`:

```java
package example.micronaut.lesson04.controller;

import example.micronaut.lesson04.entity.Contact;
import example.micronaut.lesson04.repository.ContactRepository;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@Controller("/api/contacts")
public class ContactController {

    private final ContactRepository contactRepository;

    public ContactController(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Get
    public List<Contact> listAll() {
        log.info("Fetching all contacts");
        return contactRepository.findAll();
    }

    @Get("/{id}")
    public HttpResponse<Contact> getById(@PathVariable Long id) {
        return contactRepository.findById(id)
            .map(HttpResponse::ok)
            .orElse(HttpResponse.notFound());
    }

    @Get("/email/{email}")
    public HttpResponse<Contact> getByEmail(@PathVariable String email) {
        return contactRepository.findByEmail(email)
            .map(HttpResponse::ok)
            .orElse(HttpResponse.notFound());
    }

    @Get("/search")
    public List<Contact> searchByLastName(@QueryValue String lastName) {
        return contactRepository.findByLastName(lastName);
    }

    @Post
    public HttpResponse<Contact> create(@Valid @Body Contact contact) {
        log.info("Creating contact: {} {}", contact.getFirstName(), contact.getLastName());
        Contact saved = contactRepository.save(contact);
        return HttpResponse.created(saved);
    }

    @Put("/{id}")
    public HttpResponse<Contact> update(@PathVariable Long id, @Valid @Body Contact contact) {
        return contactRepository.findById(id)
            .map(existing -> {
                contact.setId(id);
                Contact updated = contactRepository.update(contact);
                return HttpResponse.ok(updated);
            })
            .orElse(HttpResponse.notFound());
    }

    @Delete("/{id}")
    public HttpResponse<Void> delete(@PathVariable Long id) {
        contactRepository.deleteById(id);
        return HttpResponse.noContent();
    }

    @Get("/count")
    public long count() {
        return contactRepository.count();
    }
}
```

### Step 6: Create Docker Compose File

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    container_name: lesson04-postgres
    environment:
      POSTGRES_DB: contactsdb
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

### Step 7: Build and Run with H2

```bash
# Build
./mvnw clean compile

# Run with H2 (default)
./mvnw mn:run
```

### Step 8: Test the API

```bash
# Create contact
curl -X POST http://localhost:8080/api/contacts \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "+1-555-0100"
  }'

# List all contacts
curl http://localhost:8080/api/contacts

# Get by ID
curl http://localhost:8080/api/contacts/1

# Search by last name
curl "http://localhost:8080/api/contacts/search?lastName=Doe"

# Get by email
curl http://localhost:8080/api/contacts/email/john.doe@example.com

# Update contact
curl -X PUT http://localhost:8080/api/contacts/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane.doe@example.com",
    "phoneNumber": "+1-555-0101"
  }'

# Delete contact
curl -X DELETE http://localhost:8080/api/contacts/1

# Count contacts
curl http://localhost:8080/api/contacts/count
```

### Step 9: Run with PostgreSQL

```bash
# Start PostgreSQL
docker-compose up -d

# Run with production profile
MICRONAUT_ENVIRONMENTS=prod ./mvnw mn:run
```

### Step 10: Write Tests

Create test in `src/test/java/example/micronaut/lesson04/ContactRepositoryTest.java`:

```java
package example.micronaut.lesson04;

import example.micronaut.lesson04.entity.Contact;
import example.micronaut.lesson04.repository.ContactRepository;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@MicronautTest
class ContactRepositoryTest {

    @Inject
    ContactRepository contactRepository;

    @Test
    void testSaveAndFind() {
        // Given
        Contact contact = new Contact();
        contact.setFirstName("Alice");
        contact.setLastName("Smith");
        contact.setEmail("alice@example.com");

        // When
        Contact saved = contactRepository.save(contact);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();

        Contact found = contactRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void testFindByEmail() {
        // Given
        Contact contact = new Contact();
        contact.setFirstName("Bob");
        contact.setLastName("Jones");
        contact.setEmail("bob@example.com");
        contactRepository.save(contact);

        // When
        Contact found = contactRepository.findByEmail("bob@example.com").orElseThrow();

        // Then
        assertThat(found.getFirstName()).isEqualTo("Bob");
    }

    @Test
    void testFindByLastName() {
        // Given
        contactRepository.save(createContact("John", "Williams", "john.w@example.com"));
        contactRepository.save(createContact("Jane", "Williams", "jane.w@example.com"));

        // When
        List<Contact> contacts = contactRepository.findByLastName("Williams");

        // Then
        assertThat(contacts).hasSizeGreaterThanOrEqualTo(2);
    }

    private Contact createContact(String firstName, String lastName, String email) {
        Contact contact = new Contact();
        contact.setFirstName(firstName);
        contact.setLastName(lastName);
        contact.setEmail(email);
        return contact;
    }
}
```

---

## Exercises

### Exercise 1: Add Address Entity with One-to-Many Relationship

**Task**: Create an Address entity and establish a one-to-many relationship with Contact.

**Acceptance Criteria**:
- Contact can have multiple addresses
- Address has street, city, state, zipCode
- Cascade operations work correctly
- Tests verify relationship

**Hint**: Use `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)`

### Exercise 2: Implement Pagination

**Task**: Add pagination support to the `listAll()` endpoint.

**Acceptance Criteria**:
- Accepts `page` and `size` query parameters
- Returns page metadata (total pages, current page, total elements)
- Repository extends `PageableRepository`

### Exercise 3: Add Full-Text Search

**Task**: Implement a search endpoint that searches across multiple fields.

**Acceptance Criteria**:
- Searches firstName, lastName, and email
- Case-insensitive
- Returns matching contacts
- Uses JPQL or criteria API

---

## Quiz

### Question 1
**Which interface should a Micronaut Data repository extend for JPA support?**
- [ ] CrudRepository
- [x] JpaRepository
- [ ] DataRepository
- [ ] EntityRepository

**Explanation**: JpaRepository provides JPA-specific operations like flush() and is the recommended interface for JPA repositories.

### Question 2
**When are Micronaut Data repository implementations generated?**
- [x] At compile time
- [ ] At runtime
- [ ] When the application starts
- [ ] When first accessed

**Explanation**: Micronaut Data generates repository implementations at compile time using annotation processors.

### Question 3 (Short Answer)
**What is the purpose of @PrePersist and @PreUpdate annotations?**

**Answer**: These JPA lifecycle callbacks execute automatically before an entity is persisted (@PrePersist) or updated (@PreUpdate). They're commonly used to set timestamps, generate IDs, or perform validation.

**Keywords**: lifecycle, callbacks, persist, update, timestamps, automatic

### Question 4
**Which annotation marks a class as a JPA entity?**
- [ ] @Table
- [x] @Entity
- [ ] @Model
- [ ] @Persistent

**Explanation**: @Entity marks a class as a JPA entity that will be mapped to a database table.

### Question 5 (True/False)
**Micronaut Data can only work with SQL databases.**

- [ ] True
- [x] False

**Explanation**: False. Micronaut Data supports both SQL databases (via JDBC/JPA) and NoSQL databases (MongoDB, etc.).

---

## Solutions

See [solution/](solution/) directory for complete implementations.

---

## Checkpoint Tests

```bash
# Verify compilation
./mvnw clean compile

# Run all tests
./mvnw test

# Start application
./mvnw mn:run

# Test CRUD operations
curl -X POST http://localhost:8080/api/contacts -H "Content-Type: application/json" -d '{"firstName":"Test","lastName":"User","email":"test@example.com"}'
curl http://localhost:8080/api/contacts
```

---

## Troubleshooting

### Error: "Table 'contacts' doesn't exist"

**Cause**: Schema not auto-generated
**Solution**: Check `schema-generate: CREATE_DROP` in application.yml

### Error: "No bean of type EntityManager"

**Cause**: Missing Micronaut Data dependency
**Solution**: Add micronaut-data-hibernate-jpa to pom.xml

### Connection refused to database

**Cause**: PostgreSQL not running
**Solution**: `docker-compose up -d`

---

## Next Steps

- **Next**: [Lesson 05 - Reactive Programming](../05-reactive-programming/README.md)
- **Related**: [Lesson 19 - Transaction Management](../19-transaction-management/README.md)

---

## Tags

`micronaut-data` `jpa` `hibernate` `repositories` `database` `postgresql` `h2` `orm`

---

// Generated by Micronaut Mastery Prompt — verify before production use
