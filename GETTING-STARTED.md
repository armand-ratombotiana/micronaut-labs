# Getting Started with Micronaut Mastery Labs

Welcome! This guide will help you get started with your Micronaut learning journey.

## ⚡ Quick Start (5 Minutes)

### Prerequisites Check

```bash
# Verify Java 17+
java -version
# Should show: java version "17.0.x" or higher

# Verify curl (for testing)
curl --version
```

### Your First Lesson

```bash
# Navigate to Lesson 01
cd lessons/01-intro-micronaut

# Read the lesson
cat README.md  # or open in your editor

# Try the working example
cd example
./mvnw mn:run

# In a new terminal, test it
curl http://localhost:8080/hello
```

**Expected Output:**
```json
{"message":"Hello Micronaut!"}
```

🎉 **Congratulations!** You've just run your first Micronaut application!

---

## 📚 Repository Navigation

### Essential Documents

| Document | Purpose | Read Time |
|----------|---------|-----------|
| [README.md](README.md) | Main documentation, learning paths | 10 min |
| [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) | Complete repository overview | 15 min |
| [docs/roadmap.md](docs/roadmap.md) | Detailed learning progression | 20 min |
| [CONTRIBUTING.md](CONTRIBUTING.md) | How to contribute | 15 min |

### Key Directories

```
📁 micronaut-mastery-labs/
├── 📁 lessons/              ← Your learning content
│   └── 📁 01-intro-micronaut/  ← Start here!
├── 📁 templates/            ← Maven & Gradle starters
├── 📁 scripts/              ← Utility scripts
├── 📁 quizzes/              ← Quiz system
└── 📁 docs/                 ← Additional documentation
```

---

## 🎯 Choose Your Learning Path

### Path 1: Complete Beginner (Start Here)

**Who**: Never used Micronaut before
**Time**: 20 hours (Lessons 1-10)
**Outcome**: Build REST APIs with databases

```bash
# Follow lessons in order
lessons/01-intro-micronaut/
lessons/02-core-concepts/
lessons/03-rest-apis/
lessons/04-micronaut-data/
lessons/05-reactive-programming/
lessons/06-messaging-kafka/
lessons/07-security-jwt/
lessons/08-testing/
lessons/09-openapi-swagger/
lessons/10-configuration-management/
```

### Path 2: Experienced Java Developer

**Who**: Know Spring Boot, want to learn Micronaut
**Time**: 30 hours (Selected lessons)
**Outcome**: Understand Micronaut differences, build production apps

**Recommended lessons**: 1, 2, 3, 4, 5, 8, 10, 14, 22, 28, 36, 37

### Path 3: Microservices Architect

**Who**: Building distributed systems
**Time**: 50 hours
**Outcome**: Deploy production microservices to Kubernetes

**Recommended lessons**: 1-10, 14, 21, 22, 23, 28, 31, 32, 36, 38, 40, 45, 50

### Path 4: Full Mastery

**Who**: Want comprehensive Micronaut expertise
**Time**: 115-140 hours (All 50 lessons)
**Outcome**: Expert-level Micronaut skills, portfolio project

```bash
# Complete all lessons sequentially
lessons/01-intro-micronaut/  → lessons/50-capstone-project/
```

---

## 📖 How to Use Each Lesson

Every lesson follows the same structure:

### 1. Read the README

```bash
cd lessons/XX-lesson-name/
cat README.md
```

Each README includes:
- **Learning Objectives** - What you'll learn
- **Concept Theory** - Why it matters
- **Hands-on Lab** - Step-by-step instructions
- **Exercises** - Practice problems
- **Quiz** - Knowledge check

### 2. Complete the Hands-on Lab

```bash
cd example/
# Follow the step-by-step instructions in README.md
./mvnw clean package
./mvnw mn:run
```

### 3. Run the Tests

```bash
./mvnw test
```

All tests should pass ✅

### 4. Complete the Exercises

Each lesson has 3 exercises with clear acceptance criteria.

### 5. Take the Quiz

5 questions per lesson. Passing score: 80% (4/5)

### 6. Verify Completion

```bash
# From repository root
./scripts/verify-all.sh --lesson 01
```

---

## 🛠️ Development Environment Setup

### Option A: Minimal Setup (Recommended for Beginners)

**Required:**
- JDK 17+
- Text editor (VS Code, Sublime, etc.)
- Terminal

**That's it!** Maven wrapper is included.

### Option B: Enhanced Setup

**Additional Tools:**
- **Micronaut CLI** - Project generation
  ```bash
  # Install via SDKMAN (Mac/Linux)
  sdk install micronaut
  ```
- **Docker** - For infrastructure-dependent lessons
  ```bash
  docker --version
  ```
- **IDE** - IntelliJ IDEA or VS Code with extensions

### Option C: Full Development Setup

Includes all infrastructure for advanced lessons:

```bash
# Start all services
./scripts/start-all.sh up

# Services available:
# - PostgreSQL: localhost:5432
# - Redis: localhost:6379
# - Kafka: localhost:9092
# - Jaeger UI: http://localhost:16686
# - Prometheus: http://localhost:9090
# - Grafana: http://localhost:3000
```

---

## 🧪 Verify Your Setup

Run this comprehensive check:

```bash
# Check Java
java -version

# Check Maven (via wrapper)
cd lessons/01-intro-micronaut/example
./mvnw --version

# Build and test Lesson 01
./mvnw clean test

# Run the app
./mvnw mn:run
# Ctrl+C to stop

# Test endpoint
curl http://localhost:8080/hello
```

If all commands succeed, you're ready to go! ✅

---

## 📅 Suggested Study Schedule

### Option 1: Weekend Warrior (12 weeks)

**Saturday & Sunday**: 5 hours each (10 hours/week)

| Week | Lessons | Focus |
|------|---------|-------|
| 1-2 | 1-10 | Fundamentals |
| 3-4 | 11-20 | Intermediate |
| 5-6 | 21-30 | Advanced |
| 7-8 | 31-40 | Expert |
| 9-12 | 41-50 | Advanced + Capstone |

### Option 2: Evening Study (16 weeks)

**Weeknights**: 2 hours, 4 nights/week (8 hours/week)

| Week | Lessons | Focus |
|------|---------|-------|
| 1-3 | 1-10 | Fundamentals |
| 4-6 | 11-20 | Intermediate |
| 7-9 | 21-30 | Advanced |
| 10-12 | 31-40 | Expert |
| 13-16 | 41-50 | Advanced + Capstone |

### Option 3: Intensive Bootcamp (6 weeks)

**Full-time**: 20-25 hours/week

| Week | Lessons | Hours |
|------|---------|-------|
| 1 | 1-10 | 20 |
| 2 | 11-20 | 22 |
| 3 | 21-30 | 25 |
| 4 | 31-40 | 25 |
| 5-6 | 41-50 | 35 |

---

## 🎓 Learning Tips

### 1. **Hands-on First**
Don't just read—type the code yourself. Muscle memory matters.

### 2. **Take Notes**
Create a `notes.md` file for each lesson with key takeaways.

### 3. **Build on Exercises**
Extend the exercises with your own ideas. Experiment!

### 4. **Use the Quiz**
Don't skip quizzes. They highlight gaps in understanding.

### 5. **Ask Questions**
Use [GitHub Discussions](https://github.com/yourusername/micronaut-mastery-labs/discussions) when stuck.

### 6. **Review Solutions**
Even if you solve an exercise, review the official solution. There might be better approaches.

### 7. **Build Projects**
After every 10 lessons, build a small project combining what you learned.

---

## 🚨 Troubleshooting Common Issues

### "Port 8080 already in use"

```bash
# Find and kill the process
# Mac/Linux
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Or change the port in application.yml
```

### "package does not exist"

```bash
# Clean and rebuild
./mvnw clean compile
```

### "No bean of type X exists"

- Ensure class is annotated with `@Singleton` or appropriate scope
- Verify package is scanned by Application.java
- Clean and recompile

### "Tests fail"

```bash
# Clean, recompile, run tests
./mvnw clean test

# Run specific test
./mvnw test -Dtest=HelloControllerTest
```

### Docker containers won't start

```bash
# Stop all containers
docker-compose -f docker-compose.dev.yml down

# Remove volumes
docker-compose -f docker-compose.dev.yml down -v

# Restart
./scripts/start-all.sh up
```

---

## 📊 Track Your Progress

### Lesson Checklist

For each lesson, complete:

- [ ] Read README thoroughly
- [ ] Complete hands-on lab
- [ ] Run tests successfully
- [ ] Complete all 3 exercises
- [ ] Pass quiz (80%+)
- [ ] Run verification script

### Progress Script (Coming Soon)

```bash
# Check your progress
./scripts/progress-tracker.sh

# Example output:
# ✅ Lessons Completed: 15/50 (30%)
# ✅ Quizzes Passed: 13/15 (87% avg score)
# ⏳ Current Track: Intermediate
# 📈 Estimated Completion: 8 weeks
```

---

## 🤝 Get Help

### When You're Stuck

1. **Check troubleshooting** section in lesson README
2. **Review solutions** in `solution/` directory
3. **Search existing issues** on GitHub
4. **Ask in Discussions** - community support
5. **Open an issue** - for bugs or unclear instructions

### Support Channels

- **GitHub Issues**: Bug reports, content errors
- **GitHub Discussions**: Questions, sharing projects
- **Lesson README**: Troubleshooting sections

---

## 🌟 What's Next?

After completing lessons:

### 1. Build a Portfolio Project

Use skills from lessons 1-20 to build:
- **Task Management API** - REST API with auth, database, tests
- **Blog Platform** - GraphQL API with comments, likes
- **Notification Service** - Kafka-based event processing

### 2. Contribute to This Repository

- Add lessons 11-50 (most needed!)
- Improve existing lessons
- Translate content
- Create video walkthroughs

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

### 3. Explore Advanced Topics

- Build a microservices system (Lessons 21-30)
- Deploy to Kubernetes (Lesson 22)
- Optimize for production (Lessons 36-37)
- Complete the capstone (Lesson 50)

### 4. Join the Community

- Share your projects
- Help other learners
- Attend virtual meetups
- Contribute to Micronaut itself

---

## 📚 Additional Resources

### Official Documentation
- [Micronaut Docs](https://docs.micronaut.io/)
- [Micronaut Guides](https://guides.micronaut.io/)
- [API Reference](https://docs.micronaut.io/latest/api/)

### Community
- [Micronaut Gitter](https://gitter.im/micronautfw)
- [Twitter @micronautfw](https://twitter.com/micronautfw)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/micronaut)

### Video Content
- [Micronaut YouTube Channel](https://www.youtube.com/c/MicronautFramework)
- Conference talks and webinars

---

## ✅ Ready to Start?

You're all set! Here's your action plan:

1. ✅ **Read this guide** ← You're here!
2. ⬜ **Verify your setup** (run the verification commands above)
3. ⬜ **Start Lesson 01** (`cd lessons/01-intro-micronaut`)
4. ⬜ **Complete the hands-on lab**
5. ⬜ **Take the quiz**
6. ⬜ **Move to Lesson 02**

---

**Happy Learning!** 🚀

If you have any questions, don't hesitate to ask in [Discussions](https://github.com/yourusername/micronaut-mastery-labs/discussions).

---

// Generated by Micronaut Mastery Prompt — verify before production use
