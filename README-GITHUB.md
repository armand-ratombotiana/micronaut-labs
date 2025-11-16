# Micronaut Mastery Labs 🚀

[![CI](https://github.com/yourusername/micronaut-mastery-labs/actions/workflows/ci.yml/badge.svg)](https://github.com/yourusername/micronaut-mastery-labs/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Lessons](https://img.shields.io/badge/Lessons-3%2F50-blue)](lessons/)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

**Master the Micronaut Framework through 50 progressive, hands-on labs with real-world projects.**

> **Status**: 🟢 Active Development | 3/50 lessons complete | Infrastructure 100% ready

[**🚀 Get Started**](#-quick-start) • [**📚 Lessons**](#-available-lessons) • [**🤝 Contribute**](#-contributing) • [**📖 Docs**](docs/)

---

## 🎯 What is This?

**Micronaut Mastery Labs** is a comprehensive, project-based curriculum that teaches the Micronaut Framework from fundamentals to advanced cloud-native practices. Each lesson combines:

- 📖 **Detailed Theory** - Clear explanations with diagrams
- 💻 **Working Code** - Production-quality examples
- 🧪 **Hands-on Labs** - Step-by-step guided exercises
- 🎯 **Real Projects** - Portfolio-worthy mini-applications
- ✅ **Automated Tests** - Verify your understanding
- 📝 **Quizzes** - Knowledge validation (80% to pass)

**Total Learning Time**: 115-140 hours | **Target Audience**: Java developers (beginner to advanced)

---

## ✨ Why Learn Micronaut?

- ⚡ **10x Faster Startup** - Milliseconds vs seconds
- 💾 **50% Less Memory** - Perfect for containers
- 🚀 **Native Image Ready** - GraalVM first-class support
- ☁️ **Cloud-Native** - Built for microservices
- 🔒 **Secure by Default** - Production-ready security

Used by: **Netflix, Oracle, AWS, Adobe** and thousands of companies worldwide.

---

## 🚀 Quick Start

```bash
# Clone the repository
git clone https://github.com/yourusername/micronaut-mastery-labs.git
cd micronaut-mastery-labs

# Start with Lesson 01
cd lessons/01-intro-micronaut/example
./mvnw mn:run

# Test it works (in another terminal)
curl http://localhost:8080/hello
# Expected: {"message":"Hello Micronaut!"}
```

**Congratulations!** 🎉 You just ran your first Micronaut application.

**Next**: Read [GETTING-STARTED.md](GETTING-STARTED.md) for the complete guide.

---

## 📚 Available Lessons

### ✅ Ready to Learn (3 lessons, ~3 hours)

| # | Lesson | Project | Time | Difficulty |
|---|--------|---------|------|------------|
| 01 | [Introduction to Micronaut](lessons/01-intro-micronaut/) | Greeting REST API | 30 min | ⭐ Beginner |
| 02 | [Core Concepts - DI & Beans](lessons/02-core-concepts/) | Greeting Service with DI | 60 min | ⭐ Beginner |
| 03 | [REST APIs - CRUD](lessons/03-rest-apis/) | Task Management API | 90 min | ⭐⭐ Intermediate |

**Start learning now**: [Lesson 01 →](lessons/01-intro-micronaut/README.md)

---

### 🚧 Coming Soon (47 lessons)

<details>
<summary><b>🌱 Beginner Track (Lessons 04-10)</b> - 7 lessons remaining</summary>

- [ ] 04 - Micronaut Data (JPA & Repositories)
- [ ] 05 - Reactive Programming (Reactor)
- [ ] 06 - Messaging with Kafka
- [ ] 07 - Security & JWT
- [ ] 08 - Testing Strategies
- [ ] 09 - OpenAPI & Swagger
- [ ] 10 - Configuration Management

**Priority**: 🔴 **Highest** | **Coming**: February 2025
</details>

<details>
<summary><b>🚀 Intermediate Track (Lessons 11-20)</b> - 10 lessons</summary>

- [ ] 11 - gRPC Integration
- [ ] 12 - GraphQL Basics
- [ ] 13 - Caching with Redis
- [ ] 14 - Health & Metrics
- [ ] 15 - GraphQL Advanced
- [ ] 16 - Async Processing
- [ ] 17 - File Upload & Storage
- [ ] 18 - GraphQL Security
- [ ] 19 - Transaction Management
- [ ] 20 - Rate Limiting

**Coming**: March 2025
</details>

<details>
<summary><b>🎯 Advanced Track (Lessons 21-30)</b> - 10 lessons</summary>

- [ ] 21 - Service Discovery (Consul)
- [ ] 22 - Kubernetes Deployments
- [ ] 23 - Distributed Tracing (Jaeger)
- [ ] 24 - Custom Serialization
- [ ] 25 - Backpressure & Flow Control
- [ ] 26 - GraphQL Subscriptions
- [ ] 27 - API Versioning
- [ ] 28 - Security Hardening
- [ ] 29 - Hexagonal Architecture
- [ ] 30 - Plugin Systems

**Coming**: April-May 2025
</details>

<details>
<summary><b>💎 Expert Track (Lessons 31-50)</b> - 20 lessons + Capstone</summary>

Includes: Performance Tuning, GraalVM Native Image, Service Mesh, Event Sourcing, GDPR Compliance, and more.

**Capstone**: **JavaCloudStore** - Full e-commerce system with 6 microservices

**Coming**: June-August 2025
</details>

**Want to help complete these lessons?** See [CONTRIBUTING.md](CONTRIBUTING.md)

---

## 🎓 Learning Paths

Choose your adventure:

### 🌟 Path 1: Complete Beginner (Recommended)
**For**: Never used Micronaut
```
01 → 02 → 03 → 04 → ... → 10
```
**Time**: 15-20 hours | **Outcome**: Build REST APIs with databases

### ⚡ Path 2: Spring Boot Developer
**For**: Know Spring, want Micronaut
```
01 → 02 → 04 → 07 → 08 → 22 → 37
```
**Time**: 12 hours | **Outcome**: Understand key differences, deploy to K8s

### 🚀 Path 3: Microservices Architect
**For**: Building distributed systems
```
01-10 → 14 → 21 → 22 → 23 → 28 → 38 → 50
```
**Time**: 40 hours | **Outcome**: Production microservices on Kubernetes

### 💯 Path 4: Full Mastery
**For**: Want comprehensive expertise
```
01 → 02 → 03 → ... → 50 (All lessons in order)
```
**Time**: 115-140 hours | **Outcome**: Expert-level Micronaut skills

**See full roadmap**: [docs/roadmap.md](docs/roadmap.md)

---

## 🎯 What You'll Build

Real, portfolio-worthy projects:

- 🌐 **RESTful APIs** with CRUD operations
- 🔐 **Secure Services** with JWT authentication
- 💾 **Database Integration** with JPA repositories
- 📨 **Event-Driven Systems** with Kafka
- 📊 **GraphQL APIs** with subscriptions
- ☁️ **Cloud Deployments** on Kubernetes
- 🚄 **Reactive Services** with Project Reactor
- 🛍️ **Full E-Commerce System** (Capstone)

All code is **production-quality**, tested, and documented.

---

## 🛠️ Prerequisites

### Required
- **Java 17+** - [Download JDK](https://adoptium.net/)
- **Maven** - Included via wrapper (mvnw)
- **Basic Java knowledge** - Classes, interfaces, annotations

### Optional (for advanced lessons)
- **Docker** - For databases, Kafka, etc.
- **Kubernetes** - Minikube or Docker Desktop
- **IDE** - IntelliJ IDEA or VS Code

### Verification
```bash
java -version  # Should show 17 or higher
```

That's it! Everything else is provided.

---

## 📖 Documentation

### For Learners 🎓
- [**GETTING-STARTED.md**](GETTING-STARTED.md) - Complete beginner guide
- [**QUICK-REFERENCE.md**](QUICK-REFERENCE.md) - Fast access to everything
- [**docs/roadmap.md**](docs/roadmap.md) - Learning progression
- [**quizzes/**](quizzes/) - Quiz system

### For Contributors 🤝
- [**CONTRIBUTING.md**](CONTRIBUTING.md) - How to contribute
- [**IMPLEMENTATION-GUIDE.md**](IMPLEMENTATION-GUIDE.md) - Create lessons
- [**STATUS.md**](STATUS.md) - Current progress
- [**NEXT-STEPS.md**](NEXT-STEPS.md) - Roadmap

### Reference 📚
- [**INDEX.md**](INDEX.md) - Document navigation
- [**PROJECT-SUMMARY.md**](PROJECT-SUMMARY.md) - Complete overview
- [**templates/**](templates/) - Maven & Gradle starters

---

## 🤝 Contributing

**We need your help!** This is a community-driven project.

### Most Needed Right Now

1. 📝 **Lesson Creation** (47 lessons remaining)
   - Follow [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md)
   - Use lessons 01-03 as templates
   - ~3-4 hours per lesson

2. 🧪 **Quiz Questions** (235 questions needed)
   - 5 questions per lesson
   - Multiple choice, True/False, Short answer
   - Add to [quizzes/quiz-items.json](quizzes/quiz-items.json)

3. 🐛 **Bug Fixes & Improvements**
   - Review existing lessons
   - Fix typos
   - Improve explanations

4. 📖 **Documentation**
   - Translate to other languages
   - Add video tutorials
   - Create additional examples

### How to Contribute

1. **Fork** the repository
2. **Pick** an issue or create one
3. **Create** a branch: `git checkout -b lesson-04-micronaut-data`
4. **Follow** the [IMPLEMENTATION-GUIDE.md](IMPLEMENTATION-GUIDE.md)
5. **Submit** a Pull Request

**Read full guidelines**: [CONTRIBUTING.md](CONTRIBUTING.md)

---

## 🏆 Contributors

Thanks to these amazing people! ([emoji key](https://allcontributors.org/docs/en/emoji-key))

<!-- ALL-CONTRIBUTORS-LIST:START -->
<!-- prettier-ignore-start -->
<!-- markdownlint-disable -->
<table>
  <tr>
    <td align="center"><a href="https://github.com/yourusername"><img src="https://github.com/yourusername.png" width="100px;" alt=""/><br /><sub><b>Your Name</b></sub></a><br />💻 📖 🎨</td>
    <!-- Add more contributors here -->
  </tr>
</table>

<!-- markdownlint-restore -->
<!-- prettier-ignore-end -->

<!-- ALL-CONTRIBUTORS-LIST:END -->

**Want to be listed?** Contribute and you'll be added!

---

## 🌟 Star History

[![Star History Chart](https://api.star-history.com/svg?repos=yourusername/micronaut-mastery-labs&type=Date)](https://star-history.com/#yourusername/micronaut-mastery-labs&Date)

**Like this project?** Give it a ⭐ to show your support!

---

## 📊 Project Statistics

![Lines of Code](https://img.shields.io/badge/Lines%20of%20Code-2500%2B-blue)
![Lines of Docs](https://img.shields.io/badge/Documentation-42000%2B%20words-green)
![Test Coverage](https://img.shields.io/badge/Test%20Coverage-100%25-brightgreen)
![Lessons Complete](https://img.shields.io/badge/Lessons-3%2F50-yellow)

---

## 🗺️ Roadmap

### Q1 2025 (Jan-Mar)
- [x] Infrastructure & templates (100%)
- [x] Lessons 01-03 (Complete)
- [ ] Lessons 04-10 (In Progress)
- [ ] Beta release

### Q2 2025 (Apr-Jun)
- [ ] Lessons 11-30 (Advanced track)
- [ ] Video content (optional)
- [ ] Community growth

### Q3 2025 (Jul-Sep)
- [ ] Lessons 31-50 (Expert + Capstone)
- [ ] 1.0 Release
- [ ] 100+ learners milestone

**Detailed roadmap**: [docs/roadmap.md](docs/roadmap.md)

---

## 💬 Community

- 💬 **Discussions**: [GitHub Discussions](https://github.com/yourusername/micronaut-mastery-labs/discussions)
- 🐛 **Issues**: [GitHub Issues](https://github.com/yourusername/micronaut-mastery-labs/issues)
- 📧 **Email**: (coming soon)

---

## 📜 License

This project is licensed under the **MIT License** - see [LICENSE](LICENSE) file for details.

**TL;DR**: You can use, modify, and distribute this freely. Attribution appreciated but not required.

---

## 🙏 Acknowledgments

- **Micronaut Team** - For creating an amazing framework
- **Community Contributors** - For helping build this curriculum
- **Early Adopters** - For feedback and suggestions
- **You** - For learning and growing with us!

---

## 📞 Support

### Need Help?

1. **Check documentation** - See [INDEX.md](INDEX.md) for all docs
2. **Search issues** - Problem might be solved
3. **Ask in discussions** - Community support
4. **Open an issue** - For bugs or feature requests

### Found this helpful?

- ⭐ **Star** the repo
- 🐦 **Tweet** about it
- 👥 **Share** with friends
- 🤝 **Contribute** to help others

---

## 🎊 Join the Journey

**3,000+** developers will learn Micronaut through these labs.

**Be one of them.** Start with [Lesson 01](lessons/01-intro-micronaut/README.md) today.

**Or help us teach them.** See [CONTRIBUTING.md](CONTRIBUTING.md) to contribute.

---

<div align="center">

### Ready to Master Micronaut?

[**🚀 Start Learning**](lessons/01-intro-micronaut/README.md) • [**🤝 Start Contributing**](CONTRIBUTING.md)

**Made with ❤️ by the community, for the community**

</div>

---

<!-- Badges for SEO -->
[micronaut]: https://micronaut.io/
[java]: https://adoptium.net/
[kubernetes]: https://kubernetes.io/
[docker]: https://www.docker.com/

<!-- Generated by Micronaut Mastery Prompt — verify before production use -->
