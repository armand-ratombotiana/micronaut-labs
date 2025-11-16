# Implementation Guide for Micronaut Mastery Labs

This guide provides detailed instructions for completing the remaining 48 lessons (03-50) using Lessons 01 and 02 as reference templates.

## 📊 Current Status

**Completed**: 2/50 lessons (4%)
**Remaining**: 48 lessons (96%)

### Fully Implemented Lessons

- ✅ **Lesson 01** - Introduction to Micronaut
- ✅ **Lesson 02** - Core Concepts (DI, Beans, Lifecycle)

### Template-Ready Lessons

Lessons 03-50 are fully specified in the original prompt document and ready for implementation.

---

## 🎯 Implementation Strategy

### Phase 1: Priority Lessons (High Impact)

Complete these lessons first as they form the foundation:

1. **Lesson 03** - REST APIs (CRUD, Validation, Error Handling)
2. **Lesson 04** - Micronaut Data (JPA, Repositories)
3. **Lesson 07** - Security & JWT
4. **Lesson 08** - Testing
5. **Lesson 22** - Kubernetes Deployments

**Why These?**
- Most commonly requested by learners
- Build practical, marketable skills
- Create portfolio-worthy projects
- Enable real-world application development

### Phase 2: Complete Beginner Track (Lessons 03-10)

Fill out the beginner track to provide a complete learning path:

- Lesson 03 - REST APIs
- Lesson 04 - Micronaut Data
- Lesson 05 - Reactive Programming
- Lesson 06 - Messaging with Kafka
- Lesson 07 - Security & JWT
- Lesson 08 - Testing
- Lesson 09 - OpenAPI & Swagger
- Lesson 10 - Configuration Management

### Phase 3: Intermediate & Advanced (Lessons 11-40)

Systematically complete intermediate and advanced lessons.

### Phase 4: Expert & Capstone (Lessons 41-50)

Complete advanced topics and the capstone project.

---

## 📋 Lesson Creation Checklist

For each new lesson, follow this checklist:

### Documentation (README.md)

- [ ] Title with difficulty badge
- [ ] Short description (1-2 sentences)
- [ ] Learning objectives (3-6 measurable outcomes)
- [ ] Estimated time breakdown
- [ ] Prerequisites with verification commands
- [ ] Required files & layout diagram
- [ ] Concept theory section with diagrams
- [ ] Hands-on lab (8-12 detailed steps)
- [ ] Example code snippets with explanations
- [ ] 3 exercises with acceptance criteria
- [ ] 5-question quiz with answers and explanations
- [ ] Solutions reference
- [ ] 4+ checkpoint tests
- [ ] Troubleshooting section (3-5 common errors)
- [ ] Next steps with related lessons
- [ ] Tags (6-8 relevant keywords)
- [ ] Generation note footer

### Working Code (example/)

- [ ] pom.xml with correct dependencies
- [ ] Application.java main class
- [ ] Core implementation classes (2-5 files)
- [ ] Controller(s) with endpoints
- [ ] application.yml configuration
- [ ] logback.xml (can copy from lesson 01)
- [ ] Unit tests (2-4 test classes)
- [ ] Integration test with @MicronautTest
- [ ] Code compiles: `./mvnw clean compile`
- [ ] Tests pass: `./mvnw test`
- [ ] Application runs: `./mvnw mn:run`
- [ ] Endpoints return expected responses

### Additional Files

- [ ] exercises.md (can be inline in README)
- [ ] solution/ directory with solution files
- [ ] docker-compose.yml (if infrastructure needed)
- [ ] Update quizzes/quiz-items.json with 5 questions

### Quality Checks

- [ ] All code follows Java conventions
- [ ] JavaDoc comments on public methods
- [ ] No hardcoded values (use configuration)
- [ ] Error handling implemented
- [ ] Logging at appropriate levels
- [ ] Test coverage ≥ 60%
- [ ] No security vulnerabilities
- [ ] Checkpoint tests pass

---

## 🔧 Step-by-Step: Creating a New Lesson

### Step 1: Review the Specification

1. Open the original prompt document
2. Find the lesson specification (e.g., "03 — REST APIs")
3. Note the:
   - Description
   - Project name
   - Key files
   - Acceptance criteria

### Step 2: Create Directory Structure

```bash
# From repository root
mkdir -p lessons/XX-lesson-name/example/src/{main,test}/java/example/micronaut/lessonXX
mkdir -p lessons/XX-lesson-name/example/src/main/resources
mkdir -p lessons/XX-lesson-name/solution
```

### Step 3: Copy Template Files

```bash
# Copy pom.xml from lesson 01 or 02
cp lessons/01-intro-micronaut/example/pom.xml lessons/XX-lesson-name/example/

# Update artifactId and mainClass
# Edit pom.xml: change <artifactId>lesson01</artifactId> to lessonXX
# Edit pom.xml: change exec.mainClass to example.micronaut.lessonXX.Application
```

### Step 4: Add Lesson-Specific Dependencies

Edit `pom.xml` to add dependencies for the lesson's topic:

**Lesson 04 (Micronaut Data)**:
```xml
<dependency>
    <groupId>io.micronaut.data</groupId>
    <artifactId>micronaut-data-hibernate-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Lesson 06 (Kafka)**:
```xml
<dependency>
    <groupId>io.micronaut.kafka</groupId>
    <artifactId>micronaut-kafka</artifactId>
</dependency>
```

**Lesson 07 (Security)**:
```xml
<dependency>
    <groupId>io.micronaut.security</groupId>
    <artifactId>micronaut-security-jwt</artifactId>
</dependency>
```

### Step 5: Create Application.java

```java
package example.micronaut.lessonXX;

import io.micronaut.runtime.Micronaut;

public class Application {
    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
```

### Step 6: Implement Core Classes

Based on the lesson specification, create the main classes.

**Example for Lesson 03 (REST APIs - Task CRUD)**:
- Task.java (entity/model)
- TaskRepository.java (in-memory storage)
- TaskController.java (REST endpoints)
- ValidationExceptionHandler.java (error handling)

### Step 7: Create Configuration

Create `src/main/resources/application.yml`:

```yaml
micronaut:
  application:
    name: lessonXX

# Add lesson-specific configuration
# Example for Lesson 04 (Database):
datasources:
  default:
    url: jdbc:h2:mem:devDb
    driverClassName: org.h2.Driver
    username: sa
    password: ''

# Example for Lesson 07 (Security):
micronaut:
  security:
    token:
      jwt:
        signatures:
          secret:
            generator:
              secret: pleaseChangeThisSecretForANewOne
```

### Step 8: Write Tests

Create test classes in `src/test/java/`:

```java
@MicronautTest
class TaskControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testCreateTask() {
        // Test implementation
    }
}
```

### Step 9: Write README.md

Use this template structure (see Lessons 01 and 02 for reference):

```markdown
# Lesson XX — [Title]

![Difficulty: X](badge)
![Time: X minutes](badge)

## Description
[1-2 sentences]

## Learning Objectives
1. Objective 1
2. Objective 2
...

## Concept Theory
[Explanations with diagrams]

## Hands-on Lab
### Step 1: ...
### Step 2: ...
...

## Exercises
### Exercise 1: ...
**Acceptance Criteria**: ...

## Quiz
### Question 1 (Multiple Choice)
...

## Checkpoint Tests
```bash
curl test commands
```

## Troubleshooting
### Error: ...
**Solution**: ...

## Next Steps
...

## Tags
`tag1` `tag2` ...

// Generated by Micronaut Mastery Prompt — verify before production use
```

### Step 10: Add Quiz Questions

Edit `quizzes/quiz-items.json` and add 5 questions:

```json
{
  "lessonId": "XX",
  "lessonName": "Lesson Title",
  "questions": [
    {
      "id": "XX-q1",
      "type": "multiple-choice",
      "question": "...",
      "choices": ["A", "B", "C", "D"],
      "correctAnswer": 1,
      "explanation": "...",
      "difficulty": "easy",
      "tags": ["tag1", "tag2"]
    }
  ]
}
```

### Step 11: Test Everything

```bash
cd lessons/XX-lesson-name/example

# Clean build
./mvnw clean compile

# Run tests
./mvnw test

# Start application
./mvnw mn:run
# (In another terminal) Test endpoints
curl http://localhost:8080/...

# Run verification script
cd ../../..
./scripts/verify-all.sh --lesson XX
```

### Step 12: Create Pull Request

If contributing to the repository:

```bash
git checkout -b lesson-XX-topic-name
git add lessons/XX-*
git commit -m "feat(lessonXX): add [Topic Name] lesson"
git push origin lesson-XX-topic-name
# Open PR on GitHub
```

---

## 📝 Lesson-Specific Implementation Notes

### Lesson 03 - REST APIs

**Key Concepts**: CRUD, Validation, Error Handling

**Classes to Create**:
- `Task.java` - Model with validation annotations
- `TaskRepository.java` - In-memory repository
- `TaskController.java` - CRUD endpoints
- `ValidationExceptionHandler.java` - Global error handler

**Dependencies**:
```xml
<dependency>
    <groupId>io.micronaut.validation</groupId>
    <artifactId>micronaut-validation</artifactId>
</dependency>
```

**Endpoints**:
- `GET /tasks` - List all
- `GET /tasks/{id}` - Get by ID
- `POST /tasks` - Create
- `PUT /tasks/{id}` - Update
- `DELETE /tasks/{id}` - Delete

### Lesson 04 - Micronaut Data

**Key Concepts**: JPA, Repositories, H2/Postgres

**Classes to Create**:
- `ContactEntity.java` - JPA entity
- `ContactRepository.java` - Extends `JpaRepository`
- `ContactController.java` - CRUD via repository

**Dependencies**:
```xml
<dependency>
    <groupId>io.micronaut.data</groupId>
    <artifactId>micronaut-data-hibernate-jpa</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Configuration**:
```yaml
datasources:
  default:
    url: jdbc:h2:mem:devDb
    driverClassName: org.h2.Driver

jpa:
  default:
    properties:
      hibernate:
        hbm2ddl:
          auto: update
```

### Lesson 06 - Messaging with Kafka

**Key Concepts**: Producers, Consumers, Events

**Classes to Create**:
- `OrderEvent.java` - Event model
- `OrderProducer.java` - `@KafkaClient`
- `OrderConsumer.java` - `@KafkaListener`

**Dependencies**:
```xml
<dependency>
    <groupId>io.micronaut.kafka</groupId>
    <artifactId>micronaut-kafka</artifactId>
</dependency>
```

**Infrastructure**:
```yaml
# docker-compose.yml needed for Kafka
```

### Lesson 07 - Security & JWT

**Key Concepts**: Authentication, Authorization, JWT

**Classes to Create**:
- `LoginController.java` - Login endpoint
- `AuthenticationProviderImpl.java` - Credential validation
- `SecuredController.java` - Protected endpoints

**Dependencies**:
```xml
<dependency>
    <groupId>io.micronaut.security</groupId>
    <artifactId>micronaut-security-jwt</artifactId>
</dependency>
```

**Configuration**:
```yaml
micronaut:
  security:
    authentication: bearer
    token:
      jwt:
        signatures:
          secret:
            generator:
              secret: ${JWT_SECRET:pleaseChangeThis}
```

### Lesson 22 - Kubernetes Deployments

**Key Concepts**: Docker, K8s, Helm

**Files to Create**:
- `Dockerfile.jvm` - Docker image
- `k8s/deployment.yaml` - K8s deployment
- `k8s/service.yaml` - K8s service
- `helm/Chart.yaml` - Helm chart

**Commands to Document**:
```bash
# Build Docker image
docker build -f Dockerfile.jvm -t lesson22:latest .

# Deploy to K8s
kubectl apply -f k8s/

# Deploy with Helm
helm install lesson22 ./helm
```

### Lesson 50 - Capstone: JavaCloudStore

**Key Concepts**: Microservices, Event-Driven, Full Stack

**Services to Create** (each is a separate Maven module):
- `auth-service/` - Authentication & JWT
- `catalog-service/` - Product catalog with GraphQL
- `orders-service/` - Order management with Saga
- `payment-service/` - Payment processing
- `notification-service/` - Email/SMS
- `analytics-service/` - Kafka Streams analytics
- `api-gateway/` - Entry point

**Structure**:
```
lessons/50-capstone-project/
├── README.md
├── docker-compose.yml
├── k8s/
│   └── (K8s manifests for all services)
├── helm/
│   └── javacloudstore/
├── services/
│   ├── auth-service/
│   ├── catalog-service/
│   ├── orders-service/
│   ├── payment-service/
│   ├── notification-service/
│   ├── analytics-service/
│   └── api-gateway/
└── scripts/
    ├── start-all.sh
    └── deploy.sh
```

---

## 🎨 Content Creation Tips

### Writing Clear Learning Objectives

**Bad**: "Learn about Micronaut Data"
**Good**: "Create JPA entities and repositories using Micronaut Data annotations"

**Bad**: "Understand security"
**Good**: "Implement JWT-based authentication with login and protected endpoints"

### Creating Effective Exercises

Each exercise should:
1. **Build on the lab** - Extend what was just learned
2. **Have clear criteria** - Testable acceptance criteria
3. **Be progressive** - Easy → Medium → Challenging

**Example**:
```markdown
### Exercise 1: Add Pagination
**Task**: Add pagination parameters (page, size) to the GET /tasks endpoint.
**Acceptance Criteria**:
- Endpoint accepts ?page=0&size=20 query parameters
- Returns paginated results with metadata
- Tests verify pagination works correctly
**Verification**:
```bash
curl "http://localhost:8080/tasks?page=0&size=5"
# Should return max 5 tasks with pagination metadata
```
```

### Writing Good Quiz Questions

**Multiple Choice Tips**:
- Make all options plausible
- Avoid "all of the above" or "none of the above"
- Test conceptual understanding, not memorization

**Short Answer Tips**:
- Provide key words learners should include
- Accept reasonable variations in wording
- Focus on "why" and "how", not just "what"

### Creating Helpful Diagrams

Use ASCII art for architecture diagrams:

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │ HTTP Request
       ▼
┌─────────────┐
│ Controller  │
└──────┬──────┘
       │ Inject
       ▼
┌─────────────┐
│  Service    │
└──────┬──────┘
       │ Inject
       ▼
┌─────────────┐
│ Repository  │
└─────────────┘
```

Or use Mermaid (rendered on GitHub):

```mermaid
graph TD
    A[Client] -->|HTTP| B[Controller]
    B --> C[Service]
    C --> D[Repository]
    D --> E[Database]
```

---

## 🔍 Quality Assurance

### Before Marking a Lesson Complete

- [ ] README is comprehensive and follows template
- [ ] Code compiles without errors
- [ ] All tests pass
- [ ] Application starts successfully
- [ ] All endpoints return expected responses
- [ ] Checkpoint tests pass
- [ ] Quiz questions added to quiz-items.json
- [ ] Code follows style guidelines (Spotless check passes)
- [ ] No hardcoded secrets or credentials
- [ ] JavaDoc on public methods
- [ ] Troubleshooting covers common errors
- [ ] Example is production-quality (not just a demo)

### Peer Review Checklist

When reviewing someone else's lesson:

- [ ] Learning objectives are clear and measurable
- [ ] Hands-on lab is easy to follow
- [ ] Code works as described
- [ ] Tests are comprehensive
- [ ] Exercises are appropriate difficulty
- [ ] Quiz tests understanding (not just memory)
- [ ] Troubleshooting is helpful
- [ ] No typos or grammatical errors

---

## 📚 Resources for Lesson Creation

### Official Documentation

- [Micronaut User Guide](https://docs.micronaut.io/latest/guide/)
- [Micronaut API Reference](https://docs.micronaut.io/latest/api/)
- [Micronaut Guides](https://guides.micronaut.io/)

### Code Examples

- [Micronaut Examples](https://github.com/micronaut-projects/micronaut-examples)
- [Micronaut Test](https://micronaut-projects.github.io/micronaut-test/latest/guide/)

### Learning Resources

- [Baeldung Micronaut Tutorials](https://www.baeldung.com/micronaut)
- [Micronaut YouTube Channel](https://www.youtube.com/c/MicronautFramework)

---

## 🤝 Contributing Your Lessons

### Submission Process

1. **Create a branch**: `git checkout -b lesson-XX-topic`
2. **Implement the lesson** following this guide
3. **Test thoroughly** using the checklist above
4. **Commit**: `git commit -m "feat(lessonXX): add [Topic] lesson"`
5. **Push**: `git push origin lesson-XX-topic`
6. **Open PR** on GitHub with description

### PR Description Template

```markdown
## Lesson XX: [Topic Name]

### Summary
Brief description of what this lesson teaches.

### Checklist
- [x] README.md complete (19 sections)
- [x] Working code example
- [x] Tests pass
- [x] Quiz questions added
- [x] Checkpoint tests work
- [x] Troubleshooting section included

### Testing
```bash
cd lessons/XX-topic/example
./mvnw clean test
./mvnw mn:run
curl http://localhost:8080/...
```

### Related Lessons
- Builds on: Lesson YY
- Prepares for: Lesson ZZ
```

---

## 📊 Progress Tracking

Track your lesson creation progress:

```markdown
## Beginner Track (1-10)
- [x] 01 - Introduction
- [x] 02 - Core Concepts
- [ ] 03 - REST APIs
- [ ] 04 - Micronaut Data
- [ ] 05 - Reactive Programming
- [ ] 06 - Messaging (Kafka)
- [ ] 07 - Security (JWT)
- [ ] 08 - Testing
- [ ] 09 - OpenAPI
- [ ] 10 - Configuration

## Intermediate Track (11-20)
- [ ] 11 - gRPC
- [ ] 12 - GraphQL
...
```

---

## 💡 Getting Help

### Stuck on Implementation?

1. **Review existing lessons**: Lessons 01 and 02 are complete references
2. **Check Micronaut docs**: [https://docs.micronaut.io/](https://docs.micronaut.io/)
3. **Ask in Discussions**: GitHub Discussions for this repo
4. **Search examples**: [Micronaut Examples Repo](https://github.com/micronaut-projects/micronaut-examples)

### Questions About Content?

- Open an issue on GitHub
- Tag it with `question` and `lesson-creation`
- Provide context about which lesson

---

**Happy Creating!** 🚀

Remember: Quality over quantity. Each lesson should be production-ready and provide real value to learners.

---

// Generated by Micronaut Mastery Prompt — verify before production use
