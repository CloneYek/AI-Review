# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

### Backend (Spring Boot)

```bash
# System JAVA_HOME is Java 8 — always override to JDK 17 for Maven:
JAVA_HOME="C:/Users/cy/.jdks/ms-17.0.18" mvn compile

# Run tests
JAVA_HOME="C:/Users/cy/.jdks/ms-17.0.18" mvn test

# Run the app (typically launched from IDEA directly)
JAVA_HOME="C:/Users/cy/.jdks/ms-17.0.18" mvn spring-boot:run
```

Backend starts on `http://localhost:8080`.

### Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev      # starts on http://localhost:5173, proxies /api → :8080
npm run build    # production build
npm run lint     # ESLint
```

### Database

PostgreSQL 18 is installed locally at `D:\PgSQL`. The `vector_store` table is auto-created by Spring AI (`initialize-schema: true`). Business tables (`knowledge_bases`, `questions`, `wrong_answers`) are created by `schema.sql` on startup (`spring.sql.init.mode=always`).

A `docker-compose.yml` exists as a fallback (pgvector/pgvector:pg16), but local PostgreSQL is the primary.

## Architecture

### Dual LLM Provider Setup

This project uses **two different AI providers** because DeepSeek has no embeddings API:

| Concern | Provider | Library | Config prefix |
|---------|----------|---------|---------------|
| **Chat** | DeepSeek (`deepseek-v4-flash`) | `spring-ai-openai-spring-boot-starter` | `spring.ai.openai.*` |
| **Embeddings** | DashScope / 阿里云百炼 (`text-embedding-v3`, 1024 dims) | `spring-ai-alibaba-starter:1.0.0-M6.1` | `spring.ai.dashscope.*` |

Critical configuration in `application.yml`:
- `spring.ai.openai.embedding.enabled=false` — **must disable** OpenAI embeddings, otherwise DeepSeek returns 404
- `spring.ai.vectorstore.pgvector.dimensions=1024` — must match DashScope `text-embedding-v3` output

Sensitive values (API keys, DB password) live in `application-secret.yml` (gitignored). Copy `application-secret.yml.example` and fill in your keys.

`ChatClientConfig.java` binds `ChatClient` to `OpenAiChatModel` explicitly to avoid ambiguity when both starters provide a `ChatModel` bean.

### RAG Pipeline

```
File upload → TikaDocumentReader / MarkdownDocumentReader → TokenTextSplitter (chunking)
→ DashScopeEmbeddingModel → PgVectorStore (pgvector HNSW + COSINE_DISTANCE)

User question → embedding → similarity search (threshold=0.35, topK=10)
→ QuestionAnswerAdvisor injects context → DeepSeek Chat generates answer
```

### Key Service Responsibilities

- **`DocumentService`** — ETL pipeline: parse (Tika/Markdown), chunk (TokenTextSplitter), tag metadata with `knowledge_base_id`, embed via `vectorStore.add()`
- **`ChatService`** — RAG conversation: `QuestionAnswerAdvisor` for retrieval + `MessageChatMemoryAdvisor` for multi-turn memory + system prompt instructing the model to use retrieved context
- **`QuestionService`** — AI question generation: retrieves context from vector store, prompts DeepSeek to generate structured JSON, parses and saves to `questions` table. Auto-records wrong answers on incorrect submissions
- **`WrongAnswerService`** — Spaced repetition: fixed intervals (1d → 3d → 7d → 15d → mastered)

### Database Tables

- `knowledge_bases` — user-created collections of study materials
- `questions` — AI-generated questions (SINGLE_CHOICE / MULTI_CHOICE / SHORT_ANSWER)
- `wrong_answers` — incorrect answers with review scheduling
- `vector_store` — auto-managed by Spring AI PgVectorStore (document chunks + 1024-dim embeddings)

## Gotchas

- **Java version mismatch**: System `JAVA_HOME` is Java 8 (`D:\JDK1.8`). The project requires Java 17. IDEA uses `C:/Users/cy/.jdks/ms-17.0.18`. Always pass `JAVA_HOME` explicitly for CLI Maven commands.

- **DashScope embedding timeouts**: Default `RestClient` read timeout is too short (10–30s). `RestClientConfig.java` extends it to 300s via `RestClientCustomizer`. If `DashScopeAutoConfiguration` already defines a bean named `restClientCustomizer`, rename ours to avoid conflict.

- **vector_store table schema**: If pgvector dimensions change (e.g., 1536 → 1024), the `vector_store` table must be dropped and recreated. Spring AI with `initialize-schema=true` handles recreation on restart.

- **API keys in application-secret.yml**: DeepSeek and DashScope keys are in the gitignored `application-secret.yml`. The `.example` template is committed for reference. Never commit the real secret file.

- **Chinese text chunking**: `TokenTextSplitter` uses token-based splitting; Chinese text may need different chunk sizes. If retrieval quality is poor, experiment with chunk size and overlap settings.

## API Overview

All endpoints under `/api/`:

| Resource | Key endpoints |
|----------|--------------|
| Knowledge bases | `GET/POST /api/knowledge-bases`, `GET/PUT/DELETE /api/knowledge-bases/{id}` |
| Documents | `POST /api/knowledge-bases/{id}/documents` (multipart upload), `DELETE .../documents/{filename}` |
| Chat | `POST /api/knowledge-bases/{id}/chat`, `POST .../chat/stream` (SSE) |
| Questions | `POST .../questions/generate`, `GET .../questions`, `POST .../questions/{qid}/check` |
| Wrong answers | `GET /api/wrong-answers`, `POST /api/wrong-answers/{id}/review`, `GET /api/wrong-answers/stats` |

## JDK address
C:\Users\cy\.jdks\ms-17.0.18;