<div align="center">

# EchoInk

**An AI journaling backend that answers questions from your own past entries**

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
![Spring AI](https://img.shields.io/badge/Spring%20AI-1.1-6db33f)
![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas%20Vector%20Search-47A248)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED)

[Live App](https://echo-ink-frontend.vercel.app) · [API Docs](https://echoink-backend-latest.onrender.com/swagger-ui.html)

</div>

![EchoInk homepage](homepage.png)

## Why it matters
A journal is easy to write and hard to look back on. EchoInk lets you ask it questions, tags the mood of each entry and sends a monthly reflection by email.

## Screenshots
### Dashboard
Entry count, latest mood and an AI reflection. Personal details are blurred.

![Dashboard with entry count, mood and AI reflection](dashboard.png)

### Keeper of Echoes
The AI companion: reflect on past entries, ask anything or write what was left unsaid.

![Keeper of Echoes chat screen](keeper.png)

## Engineering highlights
| Challenge | Solution |
|---|---|
| Answers must come from the user's own history | RAG with Atlas Vector Search, top 5 matches filtered by user ID |
| Slow AI responses feel broken | Token streaming over Server-Sent Events |
| Not every message needs a journal lookup | Intent classification routes each message first |
| JWTs stay valid after logout | Revocation list that stores SHA-256 token hashes, not raw tokens |
| AI calls cost quota | Daily token usage limit per user |
| Dashboard reflection is expensive to regenerate | Caffeine cache, evicted when entries are added or deleted |
| Manual deploys are error-prone | GitHub Actions to Docker Hub to Render on every push to `main` |

## How a chat request flows
```mermaid
sequenceDiagram
    participant U as User
    participant A as Spring Boot API
    participant C as Intent classifier
    participant V as Vector Search
    participant G as Gemini
    U->>A: GET /chat/echoink (JWT)
    A->>A: Check daily token limit
    A->>C: Classify intent
    opt Journal analysis
        A->>V: Find this user's relevant entries
        V-->>A: Top 5 matches
    end
    A->>G: Prompt, context and chat memory
    G-->>U: Streamed reply (SSE)
```

## Architecture

### System overview
```mermaid
flowchart LR
    UI["Web frontend"] -->|"REST / SSE"| F["JWT filter and rate limiter"]
    F --> C["Controllers"]
    C --> S["Services"]
    S --> DB[("MongoDB Atlas")]
    S --> VS[("Atlas Vector Search")]
    S --> G["Gemini: chat and embeddings"]
    S --> OR["OpenRouter: intent and mood"]
    S --> M["Gmail SMTP"]
```

### Saving a journal entry
```mermaid
flowchart LR
    A["New entry"] --> B["Detect mood"]
    B --> C[("Save to MongoDB")]
    C --> D["Create embedding"]
    D --> E[("Vector store, tagged by user ID")]
    E --> F["Evict cached dashboard"]
```

### Authentication
```mermaid
flowchart LR
    R["Request with JWT"] --> V{"Token valid?"}
    V -->|No| X["Rejected on protected routes"]
    V -->|Yes| K{"Revoked?"}
    K -->|Yes| U["401"]
    K -->|No| P["Load user and roles"]
```
- Stateless sessions, with Google Sign-In as a second way to get a token
- Logout stores a hash of the token, and a MongoDB TTL index removes it after expiry

### Monthly reflection job
```mermaid
flowchart LR
    T["1st of the month, 2 AM IST"] --> U["Opted-in users"]
    U --> J["Last month's entries"]
    J --> G["Gemini writes a reflection"]
    G --> E["HTML email"]
```

### Deployment
```mermaid
flowchart LR
    P["Push to main"] --> B["Maven build"]
    B --> D["Docker image"]
    D --> H["Docker Hub"]
    H --> R["Render"]
```

Chat memory is stored in MongoDB and limited to a window of 10 messages per user.

## More features
- Google Sign-In, BCrypt password hashing and role-based admin APIs
- Automatic mood detection and AI monthly reflection emails
- Bucket4j rate limiting on journal and user APIs, with `429` and `Retry-After`

## Tech stack
Java 17, Spring Boot 3.5, Spring Security, Spring AI, MongoDB Atlas, Bucket4j, Caffeine, Maven, Docker, GitHub Actions

## Run locally
Requires Java 17, Maven and a MongoDB Atlas cluster (for Vector Search).

Set these environment variables:

| Variable | Used for |
|---|---|
| `MONGODB_URI` | Database and vector store |
| `JWT_SECRET` | Signing tokens |
| `GEMINI_API_KEY` | Chat and embeddings |
| `OPENROUTER_API_KEY` | Intent and mood classification |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Google Sign-In |
| `GMAIL_APP_PASSWORD` | Email |
| `REDIS_PASSWORD`, `WEATHER_APIKEY` | Referenced in `application.properties` |

```bash
mvn spring-boot:run
```

**Live API docs:** https://echoink-backend-latest.onrender.com/swagger-ui.html

When running locally: http://localhost:8080/swagger-ui.html

## Main endpoints
| Method | Path | Purpose |
|---|---|---|
| POST | `/public/signup`, `/public/login` | Register and log in |
| POST | `/auth/google` | Google Sign-In |
| GET | `/journal/all` | List entries (paginated) |
| POST | `/journal/create` | Create an entry |
| POST | `/journal/search` | Filter by title and mood |
| GET | `/chat/echoink` | Chat with the AI companion (SSE) |
| GET | `/User/overview` | Dashboard with AI reflection |
