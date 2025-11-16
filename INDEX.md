# Micronaut Mastery Labs - Document Index

Quick reference guide to all documentation in this repository.

---

## 🚀 Getting Started

**New here? Start with these documents in order:**

1. [README.md](README.md) - Repository overview and learning paths
2. [GETTING-STARTED.md](GETTING-STARTED.md) - Complete beginner's guide
3. [lessons/01-intro-micronaut/README.md](lessons/01-intro-micronaut/README.md) - Your first lesson

---

## 📚 Main Documentation

### Essential Reading

| Document | Purpose | Who Should Read |
|----------|---------|-----------------|
| [README.md](README.md) | Main repository overview | Everyone |
| [GETTING-STARTED.md](GETTING-STARTED.md) | Quick start guide | Beginners |
| [STATUS.md](STATUS.md) | Current project status | Contributors, learners |
| [CONTRIBUTING.md](CONTRIBUTING.md) | How to contribute | Contributors |

### Reference Guides

| Document | Purpose | Who Should Read |
|----------|---------|-----------------|
| [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) | Detailed project overview | Contributors, maintainers |
| [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md) | Lesson creation guide | Contributors creating lessons |
| [docs/roadmap.md](docs/roadmap.md) | Learning progression | Learners planning their path |

### Legal & Community

| Document | Purpose |
|----------|---------|
| [LICENSE](LICENSE) | MIT License terms |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Contribution guidelines |

---

## 📖 Lessons

### Completed Lessons (Ready to Learn)

| Lesson | Topic | Difficulty | Time |
|--------|-------|------------|------|
| [01](lessons/01-intro-micronaut/README.md) | Introduction to Micronaut | Beginner | 30 min |
| [02](lessons/02-core-concepts/README.md) | Core Concepts (DI, Beans) | Beginner | 60 min |

### Planned Lessons (Not Yet Implemented)

| Lessons | Track | Status |
|---------|-------|--------|
| 03-10 | Beginner | Specified, not implemented |
| 11-20 | Intermediate | Specified, not implemented |
| 21-30 | Advanced | Specified, not implemented |
| 31-40 | Expert | Specified, not implemented |
| 41-50 | Master & Capstone | Specified, not implemented |

**Note**: All lessons are fully specified in the original prompt. Contributors can use [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md) to create them.

---

## 🎓 Quiz System

| Document | Purpose |
|----------|---------|
| [quizzes/README.md](quizzes/README.md) | Quiz system documentation |
| [quizzes/quiz-items.json](quizzes/quiz-items.json) | Quiz question database |

**Quiz Coverage**: 3/50 lessons (Lessons 01-03)

---

## 🛠️ Templates & Examples

### Build Templates

| Template | Purpose | Location |
|----------|---------|----------|
| Maven Starter | Maven project template | [templates/maven-starter/](templates/maven-starter/) |
| Gradle Starter | Gradle project template | [templates/gradle-starter/](templates/gradle-starter/) |

### Reference Examples

| Example | Location | Purpose |
|---------|----------|---------|
| Lesson 01 Example | [lessons/01-intro-micronaut/example/](lessons/01-intro-micronaut/example/) | Simple REST API |
| Lesson 02 Example | [lessons/02-core-concepts/example/](lessons/02-core-concepts/example/) | DI and beans |

---

## 🔧 Scripts & Automation

| Script | Purpose | Usage |
|--------|---------|-------|
| [scripts/verify-all.sh](scripts/verify-all.sh) | Verify all lessons | `./scripts/verify-all.sh [--lesson NN]` |
| [scripts/start-all.sh](scripts/start-all.sh) | Start dev infrastructure | `./scripts/start-all.sh up` |

---

## 🔄 CI/CD

| Workflow | Purpose | Location |
|----------|---------|----------|
| CI Pipeline | Test all lessons | [.github/workflows/ci.yml](.github/workflows/ci.yml) |
| Native Build | GraalVM native images | [.github/workflows/native.yml](.github/workflows/native.yml) |

---

## 🐳 Infrastructure

| File | Purpose |
|------|---------|
| [docker-compose.dev.yml](docker-compose.dev.yml) | Local dev services (Postgres, Redis, Kafka, Jaeger, Prometheus, Grafana) |
| [.gitignore](.gitignore) | Git ignore patterns |

---

## 📊 Project Meta

| File | Purpose |
|------|---------|
| [STATUS.md](STATUS.md) | Current project status and metrics |
| [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) | Complete project summary |
| [INDEX.md](INDEX.md) | This document - document index |

---

## 🎯 Quick Links by Role

### I'm a Learner

**Start here:**
1. [GETTING-STARTED.md](GETTING-STARTED.md) - Setup and first steps
2. [README.md](README.md) - Choose your learning path
3. [docs/roadmap.md](docs/roadmap.md) - Understand the progression
4. [lessons/01-intro-micronaut/](lessons/01-intro-micronaut/) - Begin learning!

**Reference:**
- [quizzes/README.md](quizzes/README.md) - Quiz system
- [STATUS.md](STATUS.md) - See what's available

### I'm a Contributor

**Start here:**
1. [CONTRIBUTING.md](CONTRIBUTING.md) - Contribution guidelines
2. [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md) - How to create lessons
3. [STATUS.md](STATUS.md) - See what needs work
4. [lessons/01-intro-micronaut/](lessons/01-intro-micronaut/) - Reference template
5. [lessons/02-core-concepts/](lessons/02-core-concepts/) - Advanced reference

**Reference:**
- [templates/maven-starter/](templates/maven-starter/) - Maven template
- [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) - Project overview

### I'm a Maintainer

**Key documents:**
- [STATUS.md](STATUS.md) - Track progress
- [PROJECT-SUMMARY.md](PROJECT-SUMMARY.md) - Complete overview
- [CONTRIBUTING.md](CONTRIBUTING.md) - Contribution process
- [.github/workflows/](github/workflows/) - CI/CD pipelines

---

## 📁 Directory Structure Overview

```
micronaut-mastery-labs/
├── 📄 README.md                    ← Start here
├── 📄 GETTING-STARTED.md           ← Beginner guide
├── 📄 STATUS.md                    ← Current status
├── 📄 PROJECT-SUMMARY.md           ← Complete overview
├── 📄 IMPLEMENTATION-GUIDE.md      ← Create lessons
├── 📄 CONTRIBUTING.md              ← How to contribute
├── 📄 LICENSE                      ← MIT License
├── 📄 INDEX.md                     ← This file
├── 📄 .gitignore
├── 📄 docker-compose.dev.yml
│
├── 📁 .github/
│   └── workflows/
│       ├── ci.yml                  ← CI pipeline
│       └── native.yml              ← Native builds
│
├── 📁 docs/
│   └── roadmap.md                  ← Learning roadmap
│
├── 📁 lessons/
│   ├── 01-intro-micronaut/         ← ✅ Complete
│   ├── 02-core-concepts/           ← ✅ Complete
│   ├── 03-rest-apis/               ← ⏳ Pending
│   ├── ...
│   └── 50-capstone-project/        ← ⏳ Pending
│
├── 📁 quizzes/
│   ├── README.md                   ← Quiz documentation
│   └── quiz-items.json             ← Quiz database
│
├── 📁 scripts/
│   ├── verify-all.sh               ← Verification
│   └── start-all.sh                ← Infrastructure
│
└── 📁 templates/
    ├── maven-starter/              ← Maven template
    └── gradle-starter/             ← Gradle template
```

---

## 🔍 Find Something Specific

### By Topic

| Topic | Documents |
|-------|-----------|
| **Getting Started** | README.md, GETTING-STARTED.md |
| **Learning Path** | docs/roadmap.md, README.md |
| **Contributing** | CONTRIBUTING.md, IMPLEMENTATION-GUIDE.md |
| **Project Status** | STATUS.md, PROJECT-SUMMARY.md |
| **Lessons** | lessons/*/README.md |
| **Quizzes** | quizzes/ |
| **Examples** | lessons/*/example/ |
| **Templates** | templates/ |
| **Scripts** | scripts/ |
| **CI/CD** | .github/workflows/ |

### By Audience

| Audience | Key Documents |
|----------|---------------|
| **Absolute Beginners** | GETTING-STARTED.md, lessons/01-intro-micronaut/ |
| **Learners** | README.md, docs/roadmap.md, lessons/ |
| **Contributors** | CONTRIBUTING.md, IMPLEMENTATION-GUIDE.md |
| **Maintainers** | STATUS.md, PROJECT-SUMMARY.md |
| **Educators** | All lesson READMEs, quizzes/ |

### By Purpose

| Purpose | Documents |
|---------|-----------|
| **Learn Micronaut** | lessons/, README.md |
| **Create Content** | IMPLEMENTATION-GUIDE.md, templates/ |
| **Test Knowledge** | quizzes/ |
| **Set Up Environment** | GETTING-STARTED.md, docker-compose.dev.yml |
| **Track Progress** | STATUS.md |
| **Understand Project** | PROJECT-SUMMARY.md, README.md |

---

## 📊 Documentation Statistics

- **Total Documents**: 15+
- **Total Word Count**: ~35,000 words
- **Lesson READMEs**: 2 complete (48 pending)
- **Code Examples**: 2 complete
- **Scripts**: 2
- **Workflows**: 2
- **Templates**: 2

---

## 🔄 Document Update Frequency

| Document | Update Frequency |
|----------|------------------|
| STATUS.md | After each lesson completion |
| README.md | Quarterly or when structure changes |
| IMPLEMENTATION-GUIDE.md | As needed (when process changes) |
| lessons/*/README.md | Once (then only for corrections) |
| quiz-items.json | After each lesson |
| PROJECT-SUMMARY.md | After major milestones |

---

## 🎯 Recommended Reading Order

### For New Learners

1. README.md (5 min)
2. GETTING-STARTED.md (10 min)
3. lessons/01-intro-micronaut/README.md (20 min)
4. docs/roadmap.md (15 min)
5. Start coding! 💻

### For New Contributors

1. README.md (5 min)
2. STATUS.md (10 min)
3. CONTRIBUTING.md (15 min)
4. IMPLEMENTATION-GUIDE.md (20 min)
5. Study lessons/01 and 02 (30 min)
6. Start contributing! 🚀

### For Maintainers

1. PROJECT-SUMMARY.md (15 min)
2. STATUS.md (10 min)
3. IMPLEMENTATION-GUIDE.md (20 min)
4. All lesson READMEs (as needed)
5. Community feedback (ongoing)

---

## 🆘 Can't Find Something?

1. **Check this index first** - You're here!
2. **Use GitHub search** - Press `/` and search
3. **Check STATUS.md** - Might not exist yet
4. **Ask in Discussions** - Community can help
5. **Open an issue** - We'll add it or clarify

---

**Last Updated**: January 15, 2025

**Maintained By**: Project maintainers

**Contributions**: See [CONTRIBUTING.md](CONTRIBUTING.md)

---

// Generated by Micronaut Mastery Prompt — verify before production use
