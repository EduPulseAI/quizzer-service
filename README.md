# Quizzer Service

**Quiz Content Management System for EduPulse**

The Quizzer service is the content repository and management system for all quiz-related data in the EduPulse platform. It provides a REST API for creating, organizing, and retrieving quiz questions, topics, and student responses. This service acts as the source of truth for educational content and integrates with the event-ingest-service for answer validation.

## Overview

Quizzer is a **content-centric microservice** responsible for managing the educational material that powers adaptive learning experiences. It maintains a hierarchical structure of topics, questions, and quizzes, supporting dynamic content delivery based on student progress and AI-driven difficulty adjustments.

**Key Characteristics:**
- **Content Repository**: Centralized storage for questions, topics, and quiz configurations
- **CRUD Operations**: Full lifecycle management for educational content
- **Batch Processing**: Supports bulk question imports for efficient content onboarding
- **Response Tracking**: Records student answer choices for quiz sessions
- **Relational Data Model**: Rich entity relationships using JPA/Hibernate
- **Multi-Database Support**: PostgreSQL for production, H2 for testing

## Responsibilities

### Primary Functions
- Manage quiz topics (subject areas, categories, tags)
- Create and organize multiple-choice questions with answer options
- Generate quiz instances with ordered question sets
- Persist student answer choices (QuizResponse) for quiz sessions
- Provide content retrieval APIs for frontend and event-ingest-service
- Support batch question creation from JSON payloads
- Validate student answers and return correctness feedback

### What This Service Does NOT Do
- Does not handle event streaming (delegated to event-ingest-service)
- Does not perform real-time analytics or engagement tracking
- Does not manage user authentication or student profiles
- Does not execute AI-driven content adaptation logic

## Architecture

### Technology Stack
- **Framework**: Spring Boot 3.x
- **Language**: Java 21
- **ORM**: Spring Data JPA + Hibernate
- **Database**: PostgreSQL (production), H2 (testing)
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Mapping**: MapStruct (DTO <-> Entity)
- **Build Tool**: Maven

### Data Model

The service uses a relational data model with the following core entities:

**Entity Relationships:**

```
Topic (1) ←→ (N) Question (1) ←→ (N) QuestionOption
                     ↓
                QuestionPosition
                     ↓
Quiz (1) ←→ (N) QuestionPosition
Quiz (1) ←→ (N) QuizResponse
```

**Entities:**
- **Topic**: Subject area or category (e.g., "Algebra", "Python Basics")
- **Question**: Multiple-choice question with text and associated options
- **QuestionOption**: Answer choice for a question (one marked as correct)
- **Quiz**: Collection of questions in a specific order for a session
- **QuestionPosition**: Join table linking Quiz and Question with ordering
- **QuizResponse**: Student's answer choice for a specific quiz session

### Database Schema

**Key Tables:**
- `topics`: Quiz topic/category definitions
- `questions`: Question text and metadata
- `question_options`: Answer choices (one per question is the correct answer)
- `question_topics`: Many-to-many relationship (Question ↔ Topic)
- `quizzes`: Quiz instances with topic assignments
- `quiz_responses`: Student answer choices for quiz sessions

## API Endpoints

### Topic Management API

#### Get All Topics
Retrieves paginated list of all quiz topics.

**Endpoint:** `GET /api/topics`

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "title": "Algebra Basics"
    },
    {
      "id": 2,
      "title": "Python Programming"
    }
  ],
  "totalElements": 2,
  "totalPages": 1
}
```

---

#### Create Topic
Creates a new quiz topic.

**Endpoint:** `POST /api/topics`

**Request Body:**
```json
{
  "title": "Data Structures"
}
```

**Response:** `201 CREATED`
```json
{
  "id": 3,
  "title": "Data Structures"
}
```

---

#### Edit Topic
Updates an existing topic.

**Endpoint:** `PUT /api/topics/{topic}`

**Request Body:**
```json
{
  "title": "Advanced Data Structures"
}
```

**Response:** `200 OK`

---

#### Delete Topic
Soft-deletes a topic (disables it).

**Endpoint:** `DELETE /api/topics/{topic}`

**Response:** `204 NO CONTENT`

---

### Question Management API

#### Get All Questions (Paginated)
Retrieves paginated list of questions with optional topic filtering.

**Endpoint:** `GET /api/questions/page?page=0&size=20&topic=Algebra`

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "question": "What is 2 + 2?",
      "options": [
        {"id": 1, "value": "3"},
        {"id": 2, "value": "4"},
        {"id": 3, "value": "5"}
      ],
      "answer": {"id": 2, "value": "4"},
      "topics": ["Algebra Basics"]
    }
  ],
  "totalElements": 15,
  "totalPages": 1
}
```

---

#### Get All Questions (List)
Retrieves all questions without pagination.

**Endpoint:** `GET /api/questions`

**Response:** `200 OK` (Array of QuestionDetails)

---

#### Create Question
Creates a single question with options.

**Endpoint:** `POST /api/questions`

**Request Body:**
```json
{
  "question": "What is the capital of France?",
  "options": ["London", "Paris", "Berlin", "Madrid"],
  "answer": 1, 
  "topics": ["Geography"]
}
```
**note:** answer field represents the 0-based index of the correct answer

**Response:** `201 CREATED`
```json
{
  "id": 42,
  "question": "What is the capital of France?",
  "options": [
    {"id": 101, "value": "London"},
    {"id": 102, "value": "Paris"},
    {"id": 103, "value": "Berlin"},
    {"id": 104, "value": "Madrid"}
  ],
  "answer": {"id": 102, "value": "Paris"},
  "topics": ["Geography"]
}
```

---

#### Batch Create Questions
Bulk import questions organized by topic.

**Endpoint:** `POST /api/questions/batch`

**Request Body:**
```json
{
  "Algebra": [
    {
      "question": "Solve for x: 2x + 5 = 11",
      "options": ["x = 2", "x = 3", "x = 4"],
      "answer": 1
    },
    {
      "question": "What is the slope of y = 3x + 2?",
      "options": ["2", "3", "5"],
      "answer": 1
    }
  ],
  "Geometry": [
    {
      "question": "What is the area of a circle with radius 5?",
      "options": ["25π", "10π", "5π"],
      "answer": 0
    }
  ]
}
```

**Response:** `201 CREATED`
```json
{
  "Algebra": 2,
  "Geometry": 1
}
```

---

#### Batch Create Questions by Topic
Bulk import questions for a specific topic.

**Endpoint:** `POST /api/questions/batch/{topic}`

**Request Body:**
```json
[
  {
    "question": "What is 5 * 6?",
    "options": ["25", "30", "35"],
    "answer": 1
  },
  {
    "question": "What is 7 + 8?",
    "options": ["14", "15", "16"],
    "answer": 1
  }
]
```

**Response:** `201 CREATED`
```json
{
  "Algebra": 2
}
```

---

#### Get Question Details
Retrieves detailed information for a specific question.

**Endpoint:** `GET /api/questions/{questionId}`

**Response:** `200 OK`

---

#### Edit Question
Updates an existing question.

**Endpoint:** `PUT /api/questions/{questionId}`

**Request Body:**
```json
{
  "question": "Updated question text?",
  "answer": "Updated answer"
}
```

**Response:** `200 OK`

---

#### Delete Question
Soft-deletes a question (disables it).

**Endpoint:** `DELETE /api/questions/{questionId}`

**Response:** `204 NO CONTENT`

---

### Quiz Management API

#### Get All Quizzes
Retrieves paginated list of quiz instances.

**Endpoint:** `GET /api/quizzes?page=0&size=20`

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "topic": "Algebra Basics",
      "questions": [
        {
          "position": 1,
          "questionId": 5,
          "question": "What is 2x + 3 = 7?"
        },
        {
          "position": 2,
          "questionId": 12,
          "question": "Solve for y: y - 4 = 6"
        }
      ],
      "responses": []
    }
  ],
  "totalElements": 10,
  "totalPages": 1
}
```

---

#### Create Quiz
Creates a new quiz instance with questions.

**Endpoint:** `POST /api/quizzes`

**Request Body:**
```json
{
  "topic": "Algebra Basics",
  "questionIds": [1, 5, 12, 18, 23]
}
```

**Response:** `201 CREATED`
```json
{
  "id": 15,
  "topic": "Algebra Basics",
  "questions": [
    {"position": 1, "questionId": 1},
    {"position": 2, "questionId": 5},
    {"position": 3, "questionId": 12},
    {"position": 4, "questionId": 18},
    {"position": 5, "questionId": 23}
  ],
  "responses": []
}
```

---

#### Get Quiz
Retrieves a specific quiz by ID.

**Endpoint:** `GET /api/quizzes/{quizId}`

**Response:** `200 OK`

---

#### Add Question Choice (Record Answer)
Records a student's answer choice for a quiz. **This endpoint is called by event-ingest-service during quiz answer submissions.**

**Endpoint:** `POST /api/quizzes/{id}`

**Request Body:**
```json
{
  "questionId": 5,
  "choiceId": 12
}
```

**Response:** `201 CREATED`
```json
{
  "id": 42,
  "questionId": 5,
  "choiceId": 12,
  "isCorrect": true,
  "attemptNumber": 1
}
```

**Integration Note:** This is the primary integration point with event-ingest-service. When a student submits a quiz answer via the frontend, the event-ingest-service calls this endpoint to:
1. Persist the answer choice in the database
2. Validate correctness by comparing with the question's correct answer
3. Return feedback for the response and Kafka event enrichment

---

#### Edit Quiz
Updates quiz metadata.

**Endpoint:** `PUT /api/quizzes/{quizId}`

**Request Body:**
```json
{
  "topic": "Advanced Algebra"
}
```

**Response:** `200 OK`

---

#### Delete Quiz
Soft-deletes a quiz.

**Endpoint:** `DELETE /api/quizzes/{quizId}`

**Response:** `204 NO CONTENT`

---

### Health & Monitoring

#### Health Check
**Endpoint:** `GET /actuator/health`

**Response:** `200 OK`
```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "diskSpace": {"status": "UP"}
  }
}
```

#### Swagger UI
**Endpoint:** `GET /swagger-ui.html`

Interactive API documentation with request/response schemas.

## Configuration

### Environment Variables

Create a `.env` file in the service root (use `.env.example` as template):

```bash
# Database Configuration
DATABASE_HOST=localhost
DATABASE_PORT=5432
DATABASE_NAME=quizzer
DATABASE_USER=default
DATABASE_PASSWORD=password
```

### Application Profiles

**Available Profiles:**
- `local`: Local development with PostgreSQL or H2
- `dev`: Development environment
- `docker`: Docker Compose deployment (port 8180)
- `prod`: Production configuration

**Set Profile:**
```bash
export SPRING_PROFILES_ACTIVE=local
```

### Database Configuration

**PostgreSQL (Production):**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/quizzer
    username: default
    password: password
  jpa:
    hibernate:
      ddl-auto: update  # Use validate in production
```

**H2 (Testing):**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
```

### Service Ports

- **Local Development**: `8080`
- **Docker Deployment**: `8180` (mapped to avoid conflicts)

## Development Setup

### Prerequisites
- Java 21 or higher
- Maven 3.9+
- PostgreSQL 14+ (or Docker for infrastructure)
- IDE with Lombok support (IntelliJ IDEA recommended)

### Local Development

**Step 1: Start PostgreSQL**
```bash
cd ../../infra
docker-compose up -d postgres
```

**Step 2: Configure Environment**
```bash
cd ../backend/quizzer
cp .env.example .env
# Edit .env with your local database credentials
```

**Step 3: Run Service**
```bash
./mvnw spring-boot:run
```

Service starts on `http://localhost:8080`

### Build & Package

**Build JAR:**
```bash
./mvnw clean package
```

**Build without tests:**
```bash
./mvnw clean package -DskipTests
```

**Run JAR:**
```bash
java -jar target/quizzer-0.0.2-SNAPSHOT.jar
```

### Docker Build

**Build Docker Image:**
```bash
./mvnw spring-boot:build-image \
  -Dspring-boot.build-image.imageName=macchiato23/quizzer:0.0.2-SNAPSHOT
```

**Run with Docker Compose:**
```bash
cd ../../infra
docker-compose up -d quizzer
```

The service will be available at `http://localhost:8180` when run via Docker.

## Testing

### Unit Tests
```bash
./mvnw test
```

**Test Coverage:**
- Entity mapping tests
- Service layer unit tests
- Repository layer tests with H2

### Integration Tests
```bash
./mvnw verify
```

**Test Features:**
- Full JPA entity lifecycle
- REST endpoint testing with MockMvc
- Database transaction rollback

### Sample Data Loading

The service includes SQL scripts for local development:

**Location:** `src/main/resources/db/local_data.sql`

**Auto-Loading:** Enabled in `application-local.yaml`:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create
  sql:
    init:
      mode: always
```

### Manual Testing with cURL

**Create a Topic:**
```bash
curl -X POST http://localhost:8080/api/topics \
  -H "Content-Type: application/json" \
  -d '{"title": "Calculus"}'
```

**Create a Question:**
```bash
curl -X POST http://localhost:8080/api/questions \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the derivative of x^2?",
    "options": ["x", "2x", "x^2"],
    "answer": "2x",
    "topics": ["Calculus"]
  }'
```

**Get All Questions:**
```bash
curl http://localhost:8080/api/questions
```

**Create a Quiz:**
```bash
curl -X POST http://localhost:8080/api/quizzes \
  -H "Content-Type: application/json" \
  -d '{
    "topic": "Calculus",
    "questionIds": [1, 2, 3]
  }'
```

## Service Integration

### Event Ingest Service Integration

The Quizzer service is consumed by the **event-ingest-service** via Spring Cloud OpenFeign.

**Integration Point:** `POST /api/quizzes/{id}` (Add Question Choice)

**Client:** `QuizzerClient` in event-ingest-service (located at `ingest/client/QuizzerClient.java:1`)

**Integration Flow:**
1. Student submits quiz answer via frontend
2. Frontend sends request to event-ingest-service `/api/quiz/submit-answer`
3. Event-ingest-service calls Quizzer `POST /api/quizzes/{quizId}` with choice details
4. Quizzer persists the choice and returns correctness flag
5. Event-ingest-service enriches Kafka event with Quizzer response
6. Event published to `quiz.answers` topic

**Service Discovery:**
Quizzer URL is configured in event-ingest-service:
```yaml
app:
  clients:
    quizzer:
      url: http://localhost:8180  # Docker deployment
      # url: http://localhost:8080  # Local development
```

### Frontend Integration

The frontend (Next.js apps) can call Quizzer directly for:
- Fetching questions for display
- Loading quiz instances
- Retrieving topic lists for navigation

**API Client:** `@edupulse/client` (generated Axios client)

## Database Migrations

### Schema Management

**Development:** Uses `ddl-auto: create` to auto-generate schema

**Production:** Recommended approach:
1. Set `ddl-auto: validate` to prevent auto-changes
2. Use Flyway or Liquibase for versioned migrations
3. Store migration scripts in `src/main/resources/db/migration/`

### Initial Data Seeding

**Production Data Loading:**
1. Create SQL scripts in `src/main/resources/db/`
2. Use Spring's `DataSourceInitializer` or custom `CommandLineRunner`
3. Load questions from JSON: `src/main/resources/static/questions.json`

**Example CommandLineRunner:**
```java
@Component
public class QuestionDataLoader implements CommandLineRunner {
    // Load questions.json on startup
}
```

## Monitoring & Observability

### Logging

**Log Levels** (application.yaml):
```yaml
logging:
  level:
    root: info
    com.evaitcs.content.quizzer: debug
    org.hibernate.SQL: debug  # Show SQL queries
```

**Enable SQL Logging:**
```yaml
spring:
  jpa:
    properties:
      hibernate:
        show_sql: true
        format_sql: true
```

### Metrics

**JVM Metrics:**
```bash
curl http://localhost:8080/actuator/metrics
```

**Database Connection Pool:**
```bash
curl http://localhost:8080/actuator/metrics/hikaricp.connections
```

## Troubleshooting

### Common Issues

**Issue: Database Connection Refused**
```bash
# Verify PostgreSQL is running
docker ps | grep postgres

# Check connection
psql -h localhost -p 5432 -U default -d quizzer

# Verify environment variables
cat .env
```

**Issue: Hibernate Schema Mismatch**
- **Symptom:** `Table 'questions' doesn't exist` or similar errors
- **Solution:** Check `ddl-auto` setting in active profile
- For development: Use `create` or `create-drop`
- For production: Use `validate` and ensure migrations are applied

**Issue: Duplicate Topic Title**
- **Symptom:** `ConstraintViolationException: duplicate key value violates unique constraint`
- **Cause:** Topic titles must be unique (database constraint)
- **Solution:** Use PUT to update existing topic or choose a different title

**Issue: Foreign Key Violation on Question Delete**
- **Symptom:** Cannot delete question that's referenced in quizzes
- **Solution:** Implement soft delete (add `active` boolean field) instead of hard delete

**Issue: Port 8080 Already in Use**
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or change service port
export SERVER_PORT=8081
```

## Performance Considerations

### Query Optimization

**N+1 Query Problem:**
- Question entity uses `FetchType.EAGER` for options
- Consider using `@EntityGraph` for complex queries
- Use pagination for large result sets

**Indexing:**
- Add database indexes on frequently queried fields:
  - `topics.title` (already unique, automatically indexed)
  - `questions.question` (for search functionality)
  - `quiz_responses.quiz_id` (for session queries)

### Connection Pooling

Default HikariCP configuration. Adjust for high load:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

### Caching

Consider adding Spring Cache for frequently accessed data:
- Topic lists (rarely change)
- Question details (static content)

```java
@Cacheable("questions")
public QuestionDetails getQuestionDetails(Long id) { ... }
```

## Related Documentation

- [Backend Services Overview](../README.md)
- [Event Ingest Service README](../event-ingest-service/README.md)
- [EduPulse System Design](../../docs/SYSTEM-DESIGN.md)
- [Database Schema Documentation](../../docs/DATABASE-SCHEMA.md)
- [Deployment Guide](../../docs/DEPLOYMENT.md)

## Contributing

When adding new features:
1. **New Entities**: Create entity class in `domain/entity/`, add repository, mapper, and DTOs
2. **New Endpoints**: Add controller methods with OpenAPI annotations
3. **Database Changes**: Create migration scripts for production
4. **Testing**: Add unit tests for services and integration tests for endpoints
5. **Documentation**: Update this README with new API endpoints

### Code Structure Guidelines

**Package Organization:**
- `controller/`: REST controllers with endpoint definitions
- `service/`: Business logic layer
- `domain/entity/`: JPA entities
- `domain/dto/`: Data transfer objects (request/response)
- `domain/mapper/`: MapStruct mappers (DTO ↔ Entity)
- `domain/repository/`: Spring Data JPA repositories
- `domain/specification/`: JPA Criteria specifications for dynamic queries
- `exception/`: Custom exception classes
- `config/`: Spring configuration classes
