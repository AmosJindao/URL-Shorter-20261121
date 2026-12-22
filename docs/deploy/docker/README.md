# Docker deployment

All Docker files for this project live in this folder.

```bash
cd docs/deploy/docker
cp .env.example .env   # set real secrets; never commit .env
docker compose up --build
curl localhost:8080/actuator/health
```

Services: `backend` (apps/backend Spring Boot), `postgres` (17), `redis` (7,
allkeys-lru, 256MB). The backend waits for healthy PostgreSQL/Redis, runs Flyway
migrations on startup, and exposes health at `/actuator/health`.
