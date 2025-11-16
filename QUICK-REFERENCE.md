# Micronaut Mastery Labs - Quick Reference Guide

**Fast access to everything you need**

---

## 🚀 **5-Minute Quick Start**

```bash
# Navigate to repository
cd micronaut-learning

# Start learning immediately
cd lessons/01-intro-micronaut/example
./mvnw mn:run

# In another terminal
curl http://localhost:8080/hello
# Expected: {"message":"Hello Micronaut!"}
```

**You're now running Micronaut!** 🎉

---

## 📚 **Available Lessons (3/50)**

| # | Lesson | Time | Status |
|---|--------|------|--------|
| 01 | [Introduction](lessons/01-intro-micronaut/README.md) | 30 min | ✅ |
| 02 | [Core Concepts (DI)](lessons/02-core-concepts/README.md) | 60 min | ✅ |
| 03 | [REST APIs (CRUD)](lessons/03-rest-apis/README.md) | 90 min | ✅ |

**Total available learning**: 3 hours

---

## 🎯 **Learning Paths**

### Path 1: Complete Beginner
```
01 → 02 → 03
(~3 hours)
```

### Path 2: Jump to REST APIs
Already know DI? Go straight to:
```
01 → 03
(~2 hours)
```

---

## 📖 **Essential Commands**

### Build & Run
```bash
cd lessons/XX-lesson-name/example

# Build
./mvnw clean compile

# Run tests
./mvnw test

# Start application
./mvnw mn:run

# Build without tests
./mvnw clean package -DskipTests
```

### Verification
```bash
# Verify specific lesson
./scripts/verify-all.sh --lesson 01

# Verify all lessons
./scripts/verify-all.sh
```

### Infrastructure
```bash
# Start all services (Postgres, Redis, Kafka, etc.)
./scripts/start-all.sh up

# Stop all services
./scripts/start-all.sh down

# Check service status
./scripts/start-all.sh ps
```

---

## 🧪 **Testing Endpoints**

### Lesson 01 - Hello API
```bash
curl http://localhost:8080/hello
```

### Lesson 02 - Greeting Service
```bash
# English
curl "http://localhost:8080/greet?lang=english&name=Alice"

# Spanish
curl "http://localhost:8080/greet?lang=spanish&name=Carlos"

# From config
curl "http://localhost:8080/greet?lang=config"
```

### Lesson 03 - Task API (CRUD)
```bash
# Create task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Learn Micronaut", "description": "Complete lesson 03"}'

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

# Count tasks
curl http://localhost:8080/api/tasks/count
```

---

## 📂 **Directory Navigation**

```bash
# Root
cd micronaut-learning

# Lessons
cd lessons/01-intro-micronaut
cd lessons/02-core-concepts
cd lessons/03-rest-apis

# Example code
cd lessons/XX-lesson-name/example

# Documentation
cd docs

# Scripts
cd scripts

# Templates
cd templates/maven-starter
```

---

## 📝 **Key Documents**

### For Learners
- [GETTING-STARTED.md](GETTING-STARTED.md) - Complete beginner guide
- [README.md](README.md) - Repository overview
- [docs/roadmap.md](docs/roadmap.md) - Learning progression

### For Contributors
- [CONTRIBUTING.md](CONTRIBUTING.md) - How to contribute
- [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md) - Create lessons
- [STATUS.md](STATUS.md) - Current progress

### For Reference
- [INDEX.md](INDEX.md) - Document navigation
- [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) - Complete overview
- [VERIFICATION-CHECKLIST.md](VERIFICATION-CHECKLIST.md) - QA checklist

---

## 🛠️ **Common Tasks**

### Create a New Lesson (Contributors)

```bash
# 1. Create directory structure
mkdir -p lessons/XX-lesson-name/example/src/{main,test}/java/example/micronaut/lessonXX

# 2. Copy template
cp templates/maven-starter/pom.xml lessons/XX-lesson-name/example/

# 3. Follow IMPLEMENTATION-GUIDE.md
cat IMPLEMENTATION-GUIDE.md

# 4. Use lessons 01-03 as reference
```

### Run All Tests
```bash
# All lessons
for lesson in lessons/*/example; do
  cd "$lesson"
  ./mvnw clean test
  cd -
done

# Or use verification script
./scripts/verify-all.sh
```

### Update Dependencies
```bash
# Edit pom.xml
<properties>
  <micronaut.version>4.7.5</micronaut.version>
</properties>

# Rebuild
./mvnw clean compile
```

---

## 🐛 **Troubleshooting**

### Port Already in Use
```bash
# Kill process on port 8080
lsof -ti:8080 | xargs kill -9

# Or change port in application.yml
micronaut:
  server:
    port: 8081
```

### Compilation Errors
```bash
# Clean rebuild
./mvnw clean compile

# Check Java version
java -version  # Should be 17+
```

### Tests Failing
```bash
# Run specific test
./mvnw test -Dtest=HelloControllerTest

# Skip tests
./mvnw package -DskipTests
```

### Docker Issues
```bash
# Stop all containers
docker-compose -f docker-compose.dev.yml down

# Remove volumes
docker-compose -f docker-compose.dev.yml down -v

# Restart
./scripts/start-all.sh up
```

---

## 🎓 **Quiz System**

### Take a Quiz
```bash
# View quiz questions
cat lessons/01-intro-micronaut/README.md
# Scroll to Quiz section

# Or view all quizzes
cat quizzes/quiz-items.json | jq '.quizzes[] | select(.lessonId == "01")'
```

### Quiz Format
- **Multiple Choice**: Select best answer
- **True/False**: Select correct option
- **Short Answer**: Write concise answer (2-4 sentences)

**Passing Score**: 80% (4 out of 5)

---

## 📊 **Project Status**

### Completion
- **Infrastructure**: 100% ✅
- **Documentation**: 100% ✅
- **Lessons**: 6% (3/50) ✅
- **Quizzes**: 6% (15/250) ✅

### What's Ready
- ✅ 3 complete lessons
- ✅ Full development environment
- ✅ CI/CD pipelines
- ✅ Contribution framework

### What's Next
- ⏳ Lessons 04-10 (Beginner Track)
- ⏳ Remaining quiz questions
- ⏳ Infrastructure configs

---

## 🔗 **Quick Links**

### Documentation
- [Main README](README.md)
- [Getting Started](GETTING-STARTED.md)
- [Roadmap](docs/roadmap.md)
- [Contributing](CONTRIBUTING.md)

### Lessons
- [Lesson 01](lessons/01-intro-micronaut/README.md)
- [Lesson 02](lessons/02-core-concepts/README.md)
- [Lesson 03](lessons/03-rest-apis/README.md)

### Resources
- [Micronaut Docs](https://docs.micronaut.io/)
- [Micronaut Guides](https://guides.micronaut.io/)
- [Micronaut GitHub](https://github.com/micronaut-projects/micronaut-core)

---

## 🎯 **By Role**

### I'm a Learner
1. Read [GETTING-STARTED.md](GETTING-STARTED.md)
2. Start [Lesson 01](lessons/01-intro-micronaut/README.md)
3. Complete exercises and quizzes
4. Move to next lesson

### I'm a Contributor
1. Read [CONTRIBUTING.md](CONTRIBUTING.md)
2. Review [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md)
3. Study lessons 01-03 as templates
4. Pick a lesson to create
5. Submit a PR

### I'm an Instructor
1. Review [docs/roadmap.md](docs/roadmap.md)
2. Assess student prerequisites
3. Assign appropriate lessons
4. Use quizzes for assessment
5. Reference troubleshooting guides

---

## 💡 **Tips & Tricks**

### Faster Development
```bash
# Hot reload with continuous compilation
./mvnw mn:run &
./mvnw compile -Dmicronaut.openapi.enabled=false
```

### Better Logging
```bash
# Edit logback.xml for DEBUG level
<logger name="example.micronaut" level="DEBUG"/>
```

### IDE Setup
```bash
# IntelliJ IDEA
# File → Open → Select pom.xml
# Enable annotation processing

# VS Code
# Install: Java Extension Pack
# Install: Micronaut Extension
```

### Clean Start
```bash
# Remove all build artifacts
find . -name "target" -type d -exec rm -rf {} +

# Rebuild everything
./mvnw clean compile
```

---

## 📞 **Getting Help**

### Order of Operations
1. **Check lesson README** - Troubleshooting section
2. **Search existing issues** - May already be solved
3. **Ask in Discussions** - Community support
4. **Open an issue** - For bugs or unclear docs

### What to Include
- Lesson number
- Steps to reproduce
- Expected vs actual behavior
- Environment (OS, Java version)
- Error messages (full stack trace)

---

## 🎊 **Success Checklist**

### Completed a Lesson?
- [ ] Read README thoroughly
- [ ] Completed hands-on lab
- [ ] All tests passing
- [ ] Finished all 3 exercises
- [ ] Passed quiz (80%+)
- [ ] Reviewed solutions

### Ready for Next Lesson?
- [ ] Previous lesson completed
- [ ] Prerequisites met
- [ ] Environment working
- [ ] Tests passing

---

## 📈 **Track Your Progress**

### Create Your Progress File
```bash
# Create progress tracker
cat > my-progress.md << 'EOF'
# My Micronaut Learning Progress

## Completed
- [ ] Lesson 01 - Introduction
- [ ] Lesson 02 - Core Concepts
- [ ] Lesson 03 - REST APIs

## Current
Working on: Lesson __

## Notes
-
EOF
```

### Update After Each Lesson
- Mark lesson as complete
- Note key takeaways
- Record challenges faced
- List questions for later

---

## 🚀 **Next Actions**

### Today
```bash
cd lessons/01-intro-micronaut
cat README.md
# Start learning!
```

### This Week
- Complete lessons 01-03
- Build a simple project
- Take all quizzes

### This Month
- Wait for lessons 04-10
- Practice building APIs
- Contribute to the project

---

**Need something not here?** Check [INDEX.md](INDEX.md) for complete navigation.

---

// Generated by Micronaut Mastery Prompt — verify before production use
