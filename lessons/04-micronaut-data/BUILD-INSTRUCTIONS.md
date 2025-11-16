# Build Instructions - Lesson 04: Micronaut Data

## Prerequisites

- JDK 17 or higher
- Maven 3.8+
- Docker and Docker Compose (for PostgreSQL)

## Setup Maven Wrapper

If the Maven wrapper is not present, generate it:

```bash
cd example
mvn wrapper:wrapper
```

This will create:
- `mvnw` (Unix/Mac)
- `mvnw.cmd` (Windows)
- `.mvn/` directory

## Build the Project

```bash
cd example

# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Package the application
./mvnw package
```

## Run with H2 (In-Memory Database)

Default configuration uses H2 in-memory database:

```bash
./mvnw mn:run
```

Access the application at: http://localhost:8080

### H2 Console (Development Profile)

```bash
./mvnw mn:run -Dmicronaut.environments=dev
```

Access H2 console at: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:mem:devDb`
- Username: `sa`
- Password: (empty)

## Run with PostgreSQL

### 1. Start PostgreSQL with Docker Compose

```bash
# From the lesson directory (not example/)
docker-compose up -d
```

This starts:
- PostgreSQL on port 5432
- pgAdmin on port 5050

### 2. Run the Application

```bash
cd example
./mvnw mn:run -Dmicronaut.environments=prod
```

### 3. Access pgAdmin (Optional)

Open http://localhost:5050 in your browser:
- Email: `admin@example.com`
- Password: `admin`

Add server in pgAdmin:
- Host: `postgres` (or `localhost` if connecting from host)
- Port: `5432`
- Database: `contacts_db`
- Username: `postgres`
- Password: `postgres`

## Run Tests

```bash
./mvnw test
```

Tests use H2 in-memory database (configured in `application-test.yml`).

## Verify Endpoints

### Create a Contact

```bash
curl -X POST http://localhost:8080/api/contacts \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "555-1234"
  }'
```

### List All Contacts

```bash
curl http://localhost:8080/api/contacts
```

### Get Contact by ID

```bash
curl http://localhost:8080/api/contacts/1
```

### Update Contact

```bash
curl -X PUT http://localhost:8080/api/contacts/1 \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "555-9999"
  }'
```

### Delete Contact

```bash
curl -X DELETE http://localhost:8080/api/contacts/1
```

### Search by Last Name

```bash
curl "http://localhost:8080/api/contacts/search/by-last-name?lastName=doe"
```

### Search by Email Domain

```bash
curl "http://localhost:8080/api/contacts/search/by-domain?domain=gmail.com"
```

### Count Contacts

```bash
curl http://localhost:8080/api/contacts/count
```

## Troubleshooting

### Port 8080 Already in Use

Change the port in `application.yml`:

```yaml
micronaut:
  server:
    port: 8081
```

### Port 5432 Already in Use

Change PostgreSQL port in `docker-compose.yml`:

```yaml
ports:
  - "5433:5432"
```

Update connection URL in `application-prod.yml`:

```yaml
datasources:
  default:
    url: jdbc:postgresql://localhost:5433/contacts_db
```

### Compilation Errors

Clean and rebuild:

```bash
./mvnw clean compile
```

### Database Connection Errors

Ensure PostgreSQL is running:

```bash
docker-compose ps
```

Check logs:

```bash
docker-compose logs postgres
```

## Stop Services

```bash
# Stop PostgreSQL and pgAdmin
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

## Code Quality

### Run Code Formatting

```bash
./mvnw spotless:apply
```

### Generate Test Coverage Report

```bash
./mvnw test
# Report available at: target/site/jacoco/index.html
```

## Next Steps

After completing this lesson:
1. Complete the exercises in README.md
2. Take the quiz
3. Move on to Lesson 05 - Reactive Programming
