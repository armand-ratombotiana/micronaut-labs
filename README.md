# Micronaut Mastery Labs

[![CI](https://github.com/yourusername/micronaut-mastery-labs/actions/workflows/ci.yml/badge.svg)](https://github.com/yourusername/micronaut-mastery-labs/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A comprehensive, hands-on learning path for mastering the Micronaut Framework through 50 progressive labs and real-world projects.

## 📚 About This Repository

Micronaut Mastery Labs is a task-oriented, project-based curriculum designed to take you from Micronaut beginner to expert. Each lab combines:

- **Conceptual Theory** - Clear explanations of Micronaut features
- **Hands-on Labs** - Step-by-step guided exercises
- **Real Projects** - Practical mini-applications
- **Automated Tests** - Verification and checkpoint tests
- **Quizzes** - Knowledge validation

## 🎯 Prerequisites

- **Java**: JDK 17 or higher
- **Build Tools**: Maven (included via mvnw wrapper)
- **Docker**: For infrastructure-dependent labs (Postgres, Kafka, Redis)
- **Git**: Version control
- **IDE**: IntelliJ IDEA, VS Code, or Eclipse (recommended)

## 🚀 Quick Start

```bash
# Navigate to the repository
cd micronaut-learning

# Start with Lesson 01
cd lessons/01-intro-micronaut
cat README.md  # Read the lesson

# Try the working example
cd example
./mvnw mn:run

# In another terminal, test it
curl http://localhost:8080/hello
# Expected: {"message":"Hello Micronaut!"}

# Verify the lesson
cd ../../..
./scripts/verify-all.sh --lesson 01
```

**✨ NEW**: Check out [GETTING-STARTED.md](GETTING-STARTED.md) for a complete beginner's guide!
**📖 Lesson 01 & 02 are fully implemented** - Complete reference examples with working code!

## 📖 Learning Path

### Beginner (Lessons 1-10)
| # | Lesson | Project | Difficulty |
|---|--------|---------|------------|
| 01 | [Introduction to Micronaut](lessons/01-intro-micronaut/README.md) | Greeting REST API | ⭐ |
| 02 | [Core Concepts - DI & Beans](lessons/02-core-concepts/README.md) | Configurable Greeting Service | ⭐ |
| 03 | [REST APIs](lessons/03-rest-apis/README.md) | Task CRUD API | ⭐⭐ |
| 04 | [Micronaut Data](lessons/04-micronaut-data/README.md) | Contacts CRUD with JPA | ⭐⭐ |
| 05 | [Reactive Programming](lessons/05-reactive-programming/README.md) | Stock Price Streamer | ⭐⭐ |
| 06 | [Messaging - Kafka](lessons/06-messaging-kafka/README.md) | Order Events System | ⭐⭐ |
| 07 | [Security - JWT](lessons/07-security-jwt/README.md) | Secure Task API | ⭐⭐ |
| 08 | [Testing](lessons/08-testing/README.md) | Comprehensive Test Suite | ⭐⭐ |
| 09 | [OpenAPI & Swagger](lessons/09-openapi-swagger/README.md) | API Documentation | ⭐ |
| 10 | [Configuration Management](lessons/10-configuration-management/README.md) | Multi-Environment Config | ⭐⭐ |

### Intermediate (Lessons 11-20)
| # | Lesson | Project | Difficulty |
|---|--------|---------|------------|
| 11 | [gRPC Integration](lessons/11-grpc/README.md) | Currency Conversion Service | ⭐⭐⭐ |
| 12 | [GraphQL Basics](lessons/12-graphql/README.md) | Product Explorer | ⭐⭐⭐ |
| 13 | [Caching with Redis](lessons/13-caching/README.md) | Cached Product Lookup | ⭐⭐ |
| 14 | [Health & Metrics](lessons/14-health-and-metrics/README.md) | Metrics Dashboard | ⭐⭐ |
| 15 | [GraphQL Advanced](lessons/15-graphql-advanced/README.md) | Federated Graph | ⭐⭐⭐ |
| 16 | [Async Processing](lessons/16-async-processing/README.md) | Email Queue System | ⭐⭐ |
| 17 | [File Upload & Storage](lessons/17-file-upload-and-storage/README.md) | File Upload Service | ⭐⭐ |
| 18 | [GraphQL Security](lessons/18-graphql-security/README.md) | Secure GraphQL API | ⭐⭐⭐ |
| 19 | [Transaction Management](lessons/19-transaction-management/README.md) | Money Transfer System | ⭐⭐ |
| 20 | [Rate Limiting](lessons/20-rate-limiting-and-throttling/README.md) | API Gateway Rate Limiter | ⭐⭐ |

### Advanced (Lessons 21-30)
| # | Lesson | Project | Difficulty |
|---|--------|---------|------------|
| 21 | [Service Discovery](lessons/21-service-discovery/README.md) | Consul-based Discovery | ⭐⭐⭐ |
| 22 | [Kubernetes Deployments](lessons/22-kubernetes-deployments/README.md) | K8s Deployment with Helm | ⭐⭐⭐ |
| 23 | [Metrics & Tracing](lessons/23-metrics-tracing/README.md) | OpenTelemetry + Jaeger | ⭐⭐⭐ |
| 24 | [Custom Serialization](lessons/24-serialization-custom/README.md) | High-Performance Serializers | ⭐⭐⭐ |
| 25 | [Backpressure & Flow Control](lessons/25-backpressure-and-flow-control/README.md) | Streaming Ingestion | ⭐⭐⭐ |
| 26 | [GraphQL Subscriptions](lessons/26-graphql-subscriptions/README.md) | Live Inventory Updates | ⭐⭐⭐ |
| 27 | [OpenAPI Advanced](lessons/27-openapi-advanced/README.md) | API Versioning & Contract Tests | ⭐⭐⭐ |
| 28 | [Security Hardening](lessons/28-security-hardening/README.md) | Production Security Checklist | ⭐⭐⭐ |
| 29 | [Hexagonal Architecture](lessons/29-adapters-and-ports/README.md) | Ports & Adapters Pattern | ⭐⭐⭐ |
| 30 | [Plugin System](lessons/30-plugin-system/README.md) | Runtime Plugin Loader | ⭐⭐⭐ |

### Expert (Lessons 31-40)
| # | Lesson | Project | Difficulty |
|---|--------|---------|------------|
| 31 | [Observability Runbook](lessons/31-observability-runbook/README.md) | SLOs & Incident Playbooks | ⭐⭐⭐ |
| 32 | [Async Messaging Patterns](lessons/32-async-messaging-patterns/README.md) | Event-Driven Order Pipeline | ⭐⭐⭐ |
| 33 | [GraphQL Performance](lessons/33-graphql-perf-and-caching/README.md) | Cached GraphQL Queries | ⭐⭐⭐ |
| 34 | [Testing Strategies](lessons/34-testing-strategies/README.md) | TDD & Property Testing | ⭐⭐⭐ |
| 35 | [Edge Computing](lessons/35-edge-computing/README.md) | Lightweight Edge Service | ⭐⭐⭐ |
| 36 | [Performance Tuning](lessons/36-performance-tuning/README.md) | JVM Profiling & Optimization | ⭐⭐⭐ |
| 37 | [GraalVM Native Image](lessons/37-native-image-production/README.md) | Production Native Build | ⭐⭐⭐ |
| 38 | [Service Mesh Integration](lessons/38-service-mesh-integration/README.md) | Istio/Linkerd Patterns | ⭐⭐⭐ |
| 39 | [Feature Flags](lessons/39-feature-flags-and-ff4j/README.md) | Runtime Feature Toggles | ⭐⭐ |
| 40 | [Data Migration](lessons/40-data-migration-and-versioning/README.md) | Zero-Downtime Migrations | ⭐⭐⭐ |

### Advanced & Capstone (Lessons 41-50)
| # | Lesson | Project | Difficulty |
|---|--------|---------|------------|
| 41 | [Real-time Analytics](lessons/41-analytics-and-event-aggregation/README.md) | Event Aggregation Pipeline | ⭐⭐⭐ |
| 42 | [Telemetry Enrichment](lessons/42-telemetry-enrichment/README.md) | Business Context in Traces | ⭐⭐⭐ |
| 43 | [Cost Optimization](lessons/43-cost-optimization/README.md) | Cloud Cost Modeling | ⭐⭐⭐ |
| 44 | [Privacy & Compliance](lessons/44-privacy-and-compliance/README.md) | GDPR Data Pipeline | ⭐⭐⭐ |
| 45 | [Observability Advanced](lessons/45-observability-advanced/README.md) | Metrics-Driven Alerts | ⭐⭐⭐ |
| 46 | [Developer Experience](lessons/46-developer-experience/README.md) | Hot Reload Dev Environment | ⭐⭐ |
| 47 | [GraphQL Federation](lessons/47-graphql-federation/README.md) | Multi-Service GraphQL | ⭐⭐⭐ |
| 48 | [Policy as Code](lessons/48-policy-as-code/README.md) | OPA Integration | ⭐⭐⭐ |
| 49 | [Tracing Advanced](lessons/49-observability-tracing-advanced/README.md) | Sampling & Baggage | ⭐⭐⭐ |
| 50 | [**Capstone: JavaCloudStore**](lessons/50-capstone-project/README.md) | Full E-Commerce System | ⭐⭐⭐⭐ |

## 🎓 Learning Approach

Each lesson follows a consistent structure:

1. **Learning Objectives** - Clear, measurable outcomes
2. **Concept Theory** - Concise explanations with diagrams
3. **Hands-on Lab** - Step-by-step guided exercise
4. **Example Code** - Working, well-commented code
5. **Exercises** - 3 tasks to reinforce learning
6. **Quiz** - 5 questions to validate understanding
7. **Solutions** - Complete solutions with explanations
8. **Checkpoint Tests** - Automated verification

## 🛠️ Technology Stack

- **Framework**: Micronaut 4.x
- **Language**: Java 17+
- **Build**: Maven (primary), Gradle (template)
- **Database**: H2 (dev), PostgreSQL (prod)
- **Messaging**: Apache Kafka
- **Cache**: Redis
- **Testing**: JUnit 5, Testcontainers, MicronautTest
- **Observability**: Micrometer, OpenTelemetry, Jaeger
- **Security**: Micronaut Security, JWT
- **API**: REST, gRPC, GraphQL
- **Container**: Docker, Docker Compose
- **Orchestration**: Kubernetes, Helm

## 📊 Estimated Time Investment

- **Beginner Track (1-10)**: ~15-20 hours
- **Intermediate Track (11-20)**: ~20-25 hours
- **Advanced Track (21-30)**: ~25-30 hours
- **Expert Track (31-40)**: ~25-30 hours
- **Advanced & Capstone (41-50)**: ~30-35 hours
- **Total**: ~115-140 hours

## 🧪 Testing & Verification

```bash
# Run all smoke tests
./scripts/verify-all.sh

# Run tests for a specific lesson
cd lessons/03-rest-apis/example
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## 🤝 Contributing

We welcome contributions! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🔗 Additional Resources

- [Micronaut Official Documentation](https://docs.micronaut.io/)
- [Micronaut Guides](https://guides.micronaut.io/)
- [Roadmap](docs/roadmap.md) - Detailed learning progression
- [Quiz System](quizzes/README.md) - Interactive quizzes

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/yourusername/micronaut-mastery-labs/issues)
- **Discussions**: [GitHub Discussions](https://github.com/yourusername/micronaut-mastery-labs/discussions)

## ⚙️ Version Information

**Note**: This repository uses Micronaut 4.x and Java 17. To update to the latest versions:

1. Update `micronaut.version` in [templates/maven-starter/pom.xml](templates/maven-starter/pom.xml)
2. Update JDK version in `.github/workflows/ci.yml`
3. Review release notes for breaking changes

---

**Happy Learning!** 🚀

Generated by Micronaut Mastery Prompt — verify before production use
