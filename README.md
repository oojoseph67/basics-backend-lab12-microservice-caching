# Laboratory Work 12 — Complete Microservice with Caching

Production-ready task microservice: PostgreSQL persistence via Exposed, Caffeine caching, request logging, centralized error handling, health check and Prometheus metrics.

## Features
- **Caching** — `TaskCache` (Caffeine, 10-minute expiry, max 1000 entries, stats); `CachedTaskService` reads through the cache and invalidates on update/delete
- **Health check** — `GET /health` checks PostgreSQL connectivity (`SELECT 1`) and returns `status`, `database`, `timestamp`
- **Cache metrics** — `GET /metrics/cache` returns hit/miss counts, hit rate and size
- **Prometheus metrics** — `GET /metrics` scrapes Micrometer/Ktor HTTP request metrics
- **Logging** — Ktor `CallLogging` formats `METHOD /path -> status`
- **Error handling** — Ktor `StatusPages` (400 for `IllegalArgumentException`, 404 handler, 500 fallback)
- **Validation** — blank title, title/description length and priority range checks

## Endpoints
| Method | Path | Description |
|---|---|---|
| GET | `/health` | health check (DB) |
| GET | `/metrics` | Prometheus metrics |
| GET | `/metrics/cache` | cache statistics |
| GET | `/api/tasks` | list tasks |
| GET | `/api/tasks/{id}` | get task (cached) |
| POST | `/api/tasks` | create task (201) |
| PUT | `/api/tasks/{id}` | update task (updates cache) |
| DELETE | `/api/tasks/{id}` | delete task (204, invalidates cache) |

## Run with Docker Compose
```bash
docker compose up --build -d
curl http://localhost:8080/health
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Final Project","description":"Complete microservice","priority":5}'
curl http://localhost:8080/api/tasks/1
curl http://localhost:8080/metrics/cache
```
