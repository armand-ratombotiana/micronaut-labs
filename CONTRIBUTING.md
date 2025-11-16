# Contributing to Micronaut Mastery Labs

Thank you for your interest in contributing to Micronaut Mastery Labs! This document provides guidelines and instructions for contributing.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [How Can I Contribute?](#how-can-i-contribute)
- [Development Setup](#development-setup)
- [Lesson Development Guidelines](#lesson-development-guidelines)
- [Pull Request Process](#pull-request-process)
- [Coding Standards](#coding-standards)

## Code of Conduct

- Be respectful and inclusive
- Provide constructive feedback
- Focus on learning and teaching excellence
- Help others learn and grow

## How Can I Contribute?

### Reporting Issues

- **Bugs**: Report technical issues with lab code
- **Content Errors**: Typos, inaccuracies, or outdated information
- **Enhancement Requests**: Suggestions for new labs or improvements

When reporting issues, please include:
- Lesson number and name
- Steps to reproduce
- Expected vs. actual behavior
- Environment details (OS, Java version, Micronaut version)

### Contributing Code

1. **Fix Bugs**: Address reported issues
2. **Improve Examples**: Enhance existing lab code
3. **Add Tests**: Improve test coverage
4. **Update Documentation**: Fix typos, clarify instructions
5. **Create New Lessons**: Propose and develop new labs (discuss first in an issue)

## Development Setup

### Prerequisites

```bash
# Required
Java 17+
Maven 3.8+
Docker & Docker Compose
Git

# Recommended
IntelliJ IDEA or VS Code
```

### Local Setup

```bash
# Clone your fork
git clone https://github.com/YOUR-USERNAME/micronaut-mastery-labs.git
cd micronaut-mastery-labs

# Create a feature branch
git checkout -b feature/your-feature-name

# Test a specific lesson
cd lessons/01-intro-micronaut/example
./mvnw clean test

# Run all verification tests
./scripts/verify-all.sh
```

## Lesson Development Guidelines

### Universal Lesson Structure

Each lesson MUST follow this structure:

```
lessons/NN-lesson-name/
├── README.md              # Main lesson content
├── example/               # Working code example
│   ├── pom.xml
│   ├── src/
│   │   ├── main/java/
│   │   └── test/java/
│   └── docker-compose.yml (if needed)
├── exercises.md           # Practice exercises
├── quiz.md               # Knowledge check questions
└── solution/             # Complete solutions
    └── README.md
```

### README.md Template

Every lesson README must include:

1. **Title & Difficulty Badge**
2. **Description** (1-2 sentences)
3. **Learning Objectives** (3-6 measurable outcomes)
4. **Estimated Time**
5. **Prerequisites**
6. **Required Files & Layout**
7. **Concept Theory**
8. **Hands-on Lab** (step-by-step)
9. **Example Code Snippets**
10. **Exercises** (3 tasks)
11. **Quiz** (5 questions)
12. **Solutions Reference**
13. **Checkpoint Tests**
14. **Troubleshooting**
15. **Next Steps**
16. **Tags**

### Code Standards

#### Java Code

```java
// Use clear, descriptive names
public class TaskController {

    // Include JavaDoc for public APIs
    /**
     * Retrieves all tasks with optional pagination.
     * @param page Page number (0-based)
     * @param size Page size
     * @return List of tasks
     */
    @Get("/tasks")
    public List<Task> getAllTasks(
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "20") int size) {
        // Implementation
    }
}
```

#### Code Quality Requirements

- **Max File Length**: 200 lines preferred, 400 max
- **Comments**: Explain WHY, not WHAT
- **Naming**: Clear, descriptive, following Java conventions
- **Error Handling**: Include proper exception handling
- **Logging**: Use SLF4J with appropriate levels
- **Testing**: Minimum 60% code coverage

### Example Code Guidelines

```java
// ✅ GOOD - Clear, educational, well-commented
@Controller("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    // Constructor injection preferred in Micronaut
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Post
    public HttpResponse<Task> create(@Valid @Body Task task) {
        Task created = taskService.save(task);
        return HttpResponse.created(created);
    }
}

// ❌ BAD - Unclear, missing validation, no error handling
@Controller("/tasks")
public class TC {
    @Inject TaskService ts;

    @Post
    public Task c(@Body Task t) {
        return ts.save(t);
    }
}
```

### Testing Requirements

Each lesson example must include:

```java
@MicronautTest
class TaskControllerTest {

    @Inject
    @Client("/")
    HttpClient client;

    @Test
    void testCreateTask() {
        // Given
        Task task = new Task("Test Task");

        // When
        HttpResponse<Task> response = client.toBlocking()
            .exchange(HttpRequest.POST("/api/tasks", task), Task.class);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertNotNull(response.body());
        assertEquals("Test Task", response.body().getTitle());
    }
}
```

### Documentation Standards

#### Hands-on Lab Steps

```markdown
## Hands-on Lab

### Step 1: Create the Project

```bash
# Create project using Micronaut CLI
mn create-app example.micronaut.tasks \
  --build maven \
  --lang java \
  --features data-jpa,postgres
```

**Expected Output:**
```
| Generating Java project...
| Application created at /path/to/tasks
```

### Step 2: Configure Database

Edit `src/main/resources/application.yml`:

```yaml
datasources:
  default:
    url: jdbc:postgresql://localhost:5432/tasks
    username: postgres
    password: secret
    driverClassName: org.postgresql.Driver
```

**Verification:**
```bash
# Start Postgres
docker-compose up -d

# Check connection
./mvnw mn:run
# Look for: "Startup completed in XXXms"
```
```

### Quiz Guidelines

```markdown
## Quiz

1. **Which annotation marks a Micronaut controller?**
   - [ ] @RestController
   - [x] @Controller
   - [ ] @Component
   - [ ] @Service

   **Explanation**: `@Controller` is the Micronaut annotation for REST controllers.

2. **How do you inject dependencies in Micronaut?** (Short answer)

   **Answer**: Use constructor injection (preferred) or field injection with `@Inject`.
```

## Pull Request Process

### Before Submitting

- [ ] Code builds successfully: `./mvnw clean package`
- [ ] All tests pass: `./mvnw test`
- [ ] Code follows style guidelines (Spotless): `./mvnw spotless:check`
- [ ] Coverage meets minimum 60%: `./mvnw jacoco:report`
- [ ] Documentation updated (if needed)
- [ ] Verification script passes: `./scripts/verify-all.sh`

### PR Description Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New lesson
- [ ] Enhancement to existing lesson
- [ ] Documentation update
- [ ] Infrastructure/tooling

## Lesson(s) Affected
- Lesson XX: Name

## Testing Completed
- [ ] Unit tests pass
- [ ] Integration tests pass
- [ ] Manual testing completed
- [ ] Checkpoint tests verified

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-reviewed the code
- [ ] Commented complex sections
- [ ] Updated relevant documentation
- [ ] No breaking changes (or documented)
```

### Review Process

1. Automated checks run (CI pipeline)
2. Maintainer review (1-2 reviewers)
3. Address feedback
4. Approval & merge

## Coding Standards

### Java Style

- **Formatting**: Use Spotless plugin configuration
- **Indentation**: 4 spaces (no tabs)
- **Line Length**: 120 characters max
- **Imports**: No wildcards, organized alphabetically
- **Braces**: Always use, even for single-line blocks

### Maven POM Standards

```xml
<project>
    <modelVersion>4.0.0</modelVersion>

    <!-- Use properties for versions -->
    <properties>
        <micronaut.version>4.7.5</micronaut.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>

    <!-- Keep dependencies organized -->
    <dependencies>
        <!-- Micronaut -->
        <dependency>
            <groupId>io.micronaut</groupId>
            <artifactId>micronaut-http-server-netty</artifactId>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

### Git Commit Messages

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**
- `feat`: New lesson or feature
- `fix`: Bug fix
- `docs`: Documentation only
- `style`: Formatting, missing semicolons
- `refactor`: Code refactoring
- `test`: Adding tests
- `chore`: Build, CI, dependencies

**Examples:**
```
feat(lesson-03): add REST API validation example

Added comprehensive validation examples using @Valid and
constraint annotations. Includes custom validator demo.

Closes #42

---

fix(lesson-01): correct HelloController endpoint path

Changed from /greeting to /hello to match documentation.

---

docs(lesson-15): clarify GraphQL federation setup

Added troubleshooting section for common federation errors.
```

## Review Criteria

Reviewers will check for:

### Technical Accuracy
- Code works as described
- Best practices followed
- Security considerations addressed
- Error handling implemented

### Educational Quality
- Clear learning objectives
- Progressive complexity
- Practical examples
- Helpful comments

### Completeness
- All template sections included
- Working example code
- Comprehensive tests
- Quiz with answers

### Clarity
- Step-by-step instructions
- Screenshots/diagrams where helpful
- Common pitfalls documented
- Troubleshooting guidance

## Getting Help

- **Questions**: Open a [Discussion](https://github.com/yourusername/micronaut-mastery-labs/discussions)
- **Issues**: Report on [Issues](https://github.com/yourusername/micronaut-mastery-labs/issues)
- **Chat**: Join our community (link TBD)

## Recognition

Contributors will be recognized in:
- README.md Contributors section
- Individual lesson credits (for new lessons)
- Release notes

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

Thank you for helping make Micronaut Mastery Labs better! 🚀

Generated by Micronaut Mastery Prompt — verify before production use
