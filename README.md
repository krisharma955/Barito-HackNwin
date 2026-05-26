# Barito ⚡

> *An AI-powered code generation SaaS platform backend — describe what you want, get production-ready React code, streamed and saved automatically.*

Barito is the backend for an AI-driven code generation SaaS platform. You describe what you want to build, and the AI generates a complete React + TypeScript + Tailwind project — streamed token by token, with generated files automatically parsed and persisted to MinIO object storage.

Think Bolt.new or v0.dev, but built from scratch.

---

## How It Works

```
User sends a message  →  Spring AI streams LLM response via SSE
                      →  Backend buffers full response on completion
                      →  Parses <file path="..."> XML tags from LLM output
                      →  Saves each file to MinIO + records metadata in PostgreSQL
```

The LLM is prompted to act as an elite React architect and respond with structured XML containing full file contents. The backend handles everything after that — no frontend required to trigger file saves.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.5, Java 21 |
| AI Integration | Spring AI 1.1.2 (OpenAI-compatible) |
| Streaming | Server-Sent Events (SSE) via Project Reactor / Flux |
| Auth | JWT (JJWT 0.12.6) — access + refresh token rotation |
| Database | PostgreSQL + Spring Data JPA + Hibernate |
| Object Storage | MinIO 8.6 |
| Mapping | MapStruct 1.6.3 |
| Utilities | Lombok, Bean Validation |

---

## Features

- **Streaming AI code generation** — real-time SSE endpoint, tokens stream as the LLM generates them
- **Auto file save** — on stream completion, `<file>` tags are parsed with regex and each file is saved to MinIO asynchronously
- **Project-scoped file system** — every user has isolated projects; generated files are namespaced by `projectId/filePath`
- **JWT auth with refresh token rotation** — access tokens short-lived; refresh tokens stored in DB with expiry validation; logout invalidates refresh token
- **Full project CRUD** — create, read, update, delete projects per user
- **Chat session tracking** — entities ready for full conversation history (in progress)
- **Global exception handling** — structured error responses with `@RestControllerAdvice`
- **Clean layered architecture** — Controller → Service → Repository with interface-based service layer throughout

---

## Project Structure

```
src/main/java/com/K955/barito_Backend/
├── Config/
│   ├── AiConfig.java              # ChatClient bean with SimpleLoggerAdvisor
│   └── StorageConfig.java         # MinIO client configuration
├── Controller/
│   ├── AuthController.java        # signup, login, refresh, logout
│   ├── ChatController.java        # SSE streaming endpoint
│   └── ProjectController.java     # project CRUD
├── DTOs/                          # Records for Auth, Chat, Project, User
├── Entity/                        # JPA entities: User, Project, ProjectFile,
│                                  # ChatSession, ChatMessage, RefreshToken
├── Enums/
│   └── MessageRole.java           # USER, ASSISTANT, SYSTEM, TOOL
├── Exceptions/                    # Custom exceptions + GlobalExceptionHandler
├── LLM/
│   ├── Advisors/                  # FileTreeContextAdvisor (in progress)
│   └── PromptUtils.java           # System prompt for React code generation
├── Mapper/                        # MapStruct mappers (Project, ProjectFile, User)
├── Repository/                    # JPA repositories for all entities
├── Security/
│   ├── JwtAuthFilter.java         # OncePerRequestFilter JWT validation
│   ├── JwtUtil.java               # Token generation, extraction, validation
│   ├── CustomUserDetailsService.java
│   └── WebSecurityConfig.java     # Security filter chain, stateless session
└── Service/
    ├── ImpL/
    │   ├── AiGenerationServiceImpL.java   # Core streaming + file save logic
    │   ├── AuthServiceImpL.java           # Signup, login, token rotation
    │   ├── ProjectFileServiceImpL.java    # MinIO upload + metadata persistence
    │   └── ProjectServiceImpL.java        # Project CRUD with ownership check
    └── [interfaces]
```

---

## API Endpoints

### Auth — `/api/auth`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/signup` | Register a new user |
| POST | `/login` | Login, returns access + refresh token |
| POST | `/refresh` | Get new access token using refresh token |
| POST | `/logout` | Invalidate refresh token |

### Projects — `/api/projects` *(auth required)*
| Method | Endpoint | Description |
|---|---|---|
| POST | `/` | Create a new project |
| GET | `/` | Get all projects for current user |
| GET | `/{projectId}` | Get project by ID |
| PATCH | `/{projectId}` | Update project name |
| DELETE | `/{projectId}` | Delete project |

### Chat — `/api/chat` *(auth required)*
| Method | Endpoint | Description |
|---|---|---|
| POST | `/stream` | Stream AI code generation response (SSE) |

---

## Getting Started

### Prerequisites

- Java 21+
- PostgreSQL
- MinIO (local or cloud)
- OpenAI-compatible API key (OpenAI, OpenRouter, etc.)

### 1. Clone the repo

```bash
git clone https://github.com/krisharma955/your-repo-name.git
cd your-repo-name/backend/barito-Backend
```

### 2. Configure environment

Create `src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/barito
spring.datasource.username=your_db_user
spring.datasource.password=your_db_password
spring.jpa.hibernate.ddl-auto=update

# JWT
jwt.secret-key=your_secret_key_min_32_chars
jwt.expiration=900000
jwt.refresh-token.expiration=604800000

# Spring AI (OpenAI-compatible)
spring.ai.openai.api-key=your_api_key
spring.ai.openai.base-url=https://api.openai.com
spring.ai.openai.chat.options.model=gpt-4o-mini

# MinIO
minio.url=http://localhost:9000
minio.access-key=your_access_key
minio.secret-key=your_secret_key
minio.project-bucket=barito-projects
```

### 3. Run

```bash
./mvnw spring-boot:run
```

API available at `http://localhost:8080`.

---

## Environment Variables

| Variable | Description |
|---|---|
| `SPRING_DATASOURCE_URL` | PostgreSQL connection URL |
| `SPRING_DATASOURCE_USERNAME` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | DB password |
| `JWT_SECRET_KEY` | HMAC secret (min 32 chars) |
| `JWT_EXPIRATION` | Access token expiry in ms |
| `JWT_REFRESH_TOKEN_EXPIRATION` | Refresh token expiry in ms |
| `SPRING_AI_OPENAI_API_KEY` | LLM API key |
| `SPRING_AI_OPENAI_BASE_URL` | LLM base URL (swap for OpenRouter etc.) |
| `MINIO_URL` | MinIO server URL |
| `MINIO_ACCESS_KEY` | MinIO access key |
| `MINIO_SECRET_KEY` | MinIO secret key |
| `MINIO_PROJECT_BUCKET` | Bucket name for project files |

---

## 🚧 In Progress

- File tree context advisor (`FileTreeContextAdvisor`) — passes existing project files to the LLM as context for edits
- Chat session persistence — full conversation history per project
- File content retrieval endpoint
- Frontend (React + TypeScript)

---

## Author

**Krish Sharma**
[@krisharma955](https://github.com/krisharma955)

---

*Describe it. Stream it. Ship it.*
