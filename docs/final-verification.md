# Final verification (TASK-34, gate G5)

- Full test suite: `./gradlew :apps:backend:cleanTest :apps:backend:test`
- Jar: `./gradlew :apps:backend:bootJar`
- CI on dev_1: tests (incl. Testcontainers PostgreSQL), coverage report,
  jar, Docker image build.
- Demo: README "Demo (5 minutes)" via docs/deploy/docker compose.
- Merge to main: only on explicit human instruction.
