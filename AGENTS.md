# Gym App — Agent Guide

## Stack

Spring Boot 4.1.2, Java 21, Maven wrapper (`./mvnw`). Enforcer requires Maven >= 3.9.6 and Java `[21,22)`. Hexagonal/DDD with ten feature modules under `features/`. REST only; the SPA lives outside this repo (`http://localhost:5173`). There is no README — `HELP.md` is generated and gitignored.

## Commands

| Action | Command |
|---|---|
| Dev infrastructure | `make dev-build` (build/start) or `make dev-up` |
| Dev logs / stop / down | `make dev-logs`, `make dev-stop`, `make dev-down` |
| Prod build with Infisical | `make prod-infisical-build` (requires root; see below) |
| Prod build from existing secrets | `make prod-build` |
| Regenerate prod secrets | `sudo -E ./prepare-secrets.sh` (or `infisical run -- sudo -E ./prepare-secrets.sh`) |
| Package (skip tests) | `./mvnw clean package -Dmaven.test.skip=true -Dspotless.check.skip=true` |
| Unit tests | `./mvnw test -Dspotless.check.skip=true` |
| Single test | `./mvnw test -Dspotless.check.skip=true -Dtest=JwtUtilsTest` |
| Format | `./mvnw spotless:apply` (repo-wide; see below) |

- **Dev compose has no backend service.** `make dev-*` starts only PostgreSQL, Redis, and MongoDB (via `docker-compose.yaml` + `docker-compose.dev.yaml`). Run the app from the IDE or `./mvnw spring-boot:run`.
- `make dev-build` needs `.env.dev`; `make prod-build` needs `secrets/` already generated and uses `.env.prod` for Compose interpolation. `make dev-down-vol` / `clean-dev` wipes the dev database volumes.
- `make prod-secrets` and `make prod-infisical-*` invoke `./prepare-secrets.sh` as the current user; the script refuses to run as non-root, so run those targets as root (or generate secrets separately and use `make prod-build`). `prod-infisical-*` do **not** pass `--env-file`, so they rely on Infisical-exported variables (Compose also auto-loads `.env`).
- `.infisical.yaml` currently points at `env: dev`; confirm the environment before a production build.
- `APP_PORT_BIND` is not wired: `docker-compose.prod.yaml` hardcodes `127.0.0.1:8080:8080`. `.env.prod` only supplies `DB_NAME` / `DATASOURCE_USERNAME` to Compose.

## Build and test gotchas

- **Spotless is bound to `validate`** and the tree is not Spotless-clean (hundreds of files). `test`/`package` fail before compiling unless you pass `-Dspotless.check.skip=true`. Do not run `spotless:apply` unless a repo-wide reformat is intended; CI runs plain `mvn -B test`, so a PR needs formatting fixed.
- Checkstyle also runs at `validate` (`google_checks.xml`, includes test sources).
- **Do not run `./mvnw verify` casually.** It runs failsafe, JaCoCo (35% line / 30% branch), SpotBugs (`threshold=High`), and binds Spring Boot `start`/`stop` to pre/post-integration-test. There are no `*IT` tests today.
- **`testCompile` is currently broken:** `SubscriptionAdministrationControllerTest` imports the removed `...features.subscription.infrastructure.notification.service.SubscriptionNotificationAppService`. `-Dtest=...` does not help because compilation fails first.
- Tests live in legacy packages (`com.jame.dev.gymApp.<feature>`) while main code lives under `features/`; test imports reference `features.*`.
- CI (`.github/workflows/test.yml`) runs `mvn -B test` on push/PR to `main` when `src/main`, `src/test`, or `pom.xml` change.

## Testing

- JUnit 5 + Mockito. No `@SpringBootTest` and no integration tests; repositories are mocked.
- Service tests: `@ExtendWith(MockitoExtension.class)` + `@Mock` / `@InjectMocks`.
- Controller tests: use Boot 4 imports `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` / `AutoConfigureMockMvc`; exclude `CustomAuthorizationFilter`; add `@AutoConfigureMockMvc(addFilters = false)`; `@Import({GlobalExceptionHandler.class, TestConfig.class, TestValidationConfig.class})`; `@ImportAutoConfiguration(ValidationAutoConfiguration.class)`. Use `@MockitoBean`, not the removed `@MockBean`.
- With filters disabled, MockMvc passes `Authentication == null`; stub/verify auth parameters with `any()`, not `any(Authentication.class)`.
- Shared CSV fixtures live in `src/test/java/config/TestDataSource.java`; test-only beans in `config/TestConfig` and `config/TestValidationConfig`.

## Production secrets and containers

- `./prepare-secrets.sh` **must run as root**. It validates every required variable before deleting anything, then fully rebuilds `secrets/{backend,mongo,db,redis,redis-config}`. There are no releases, symlinks, or rollback: a successful run replaces the tree, a failed preflight preserves it.
- The authoritative env→file mapping is the `BACKEND_SECRETS` / `MONGO_SECRETS` / `DB_SECRETS` / `REDIS_SECRETS` arrays near the top of `prepare-secrets.sh`. Backend config-tree files have no `.txt` extension because Spring uses the full filename as the property name; infrastructure files keep `.txt` for Compose.
- Ownership is per service: `backend` belongs to `10001:10001` (files `0640`, dirs `0750`), `mongo`/`db`/`redis` to their container UIDs. `secrets/` itself is root-owned `0711`. Recreate the consuming containers after regenerating secrets.
- The backend image runs as `10001:10001` with a read-only root filesystem, `no-new-privileges`, all capabilities dropped, and only `/app/backups` + `/tmp` writable. Its Compose healthcheck probes `/actuator/health`; the endpoint is public and exposes status only.
- `docker-compose.prod.yaml` bind-mounts `./secrets/backend` with `create_host_path: false`, so `prepare-secrets.sh` must run before `make prod-build` / `make prod-up`.
- If the `backups` volume predates the non-root image, chown it once to `10001:10001` (`docker run --rm -v gym-app_backups:/app/backups alpine chown -R 10001:10001 /app/backups`).

## MongoDB init

- `docker/mongo/init/01-create-app-user.sh` only runs on an **empty** `/data/db`. It creates the app user in `admin` with `readWrite` on the hardcoded `utilities_db`; the app URI must therefore use `authSource=admin`.
- `mongosh` `db.auth()` returns `{ ok: 1 }` (the legacy shell returned `1`) and throws on failure. Do not "simplify" the guard back to `authenticated !== 1`.
- Rotating `MONGO_APP_USER`, `MONGO_APP_PASSWORD`, or `MONGO_PASSWORD_ROOT` does not update users inside an existing `mongo_data` volume. Recreate the volume (destroys audit logs) or reconcile the users manually.
- The Mongo healthcheck authenticates as **root** only, so it can be green while the app user is missing. `depends_on: service_healthy` does not prove the app user exists.

## Databases and Redis

- PostgreSQL is the primary JPA store; MongoDB stores audit logs (`utilities_db`); Redis handles cache, tokens/blacklist, rate limiting, blocking lists, notifications, and locks.
- `MongoAutoConfiguration` is excluded in `GymAppApplication`; MongoDB is configured manually in `MongoConfig` (`MongoClient` + `MongoTemplate`).
- Redis logical DBs: 0 cache, 1 tokens/blacklist, 2 rate limiting, 3 blocking, 4 notifications, 5 locks. Jedis `StringRedisTemplate` beans are defined in `RedisConfig`.
- Dev uses `ddl-auto=create` (schema and seed data are recreated on restart); prod uses `update`. Dev seeding is `InitConfig` (`@Profile("dev")`, `CommandLineRunner` beans ordered by `@Priority`); it creates admin/user plus 20 demo customers/subscriptions/payments.

## Profiles and configuration

- `dev` is the default profile; `prod` is the deployment profile.
- `application.properties` imports `optional:file:.env[.properties]` and sets `spring.profiles.active=dev`; `application-dev.properties` imports `.env` and `.env.dev`; `application-prod.properties` imports only `optional:configtree:/run/secrets/`.
- `.env*` and `secrets/` are gitignored; `.dockerignore` excludes them from the image.
- Prod property names are the secret file names: `${mongo_uri}`, `${db_password}`, `${datasource-url}`, `${redis-host}`, etc.
- `docker-compose.dev.yaml` mounts `docker/postgresql/init.sql`. If that file is absent, Compose creates an empty directory at the path and the Postgres container exits with `could not read from input file: Is a directory` (the current state). Create the file (it can be empty) or remove the mount before relying on `make dev-build`.

## Architecture

```
com.jame.dev.gymApp
├── application/          shared contracts, DTOs, services
├── domain/               BaseEntity, generic exceptions, CustomJpaRepository
├── features/             audit, auth, backup, comments, current, customer,
│                         metrics, notification, subscription, user
├── infrastructure/       config, cache, web, annotation, security, properties
└── presentation/         GlobalExceptionHandler, ApiErrorResponse
```

Each feature follows `api/` (controllers, request/response) → `application/` (ports, use cases, services, mappers) → `domain/` (entities, repositories, events) → `infrastructure/` (adapters, persistence, security, listeners).

- `audit` is cross-cutting: an AOP aspect publishes audit events that are persisted to MongoDB.
- `backup` shells out to `pg_dump`/`pg_restore`; the prod image installs `postgresql-client`.
- `comments` uses OpenAI moderation (`OffenseTextFilter`).
- `current` exposes the authenticated user's overview/user info.
- `subscription` is the core domain: memberships, periods, payments, Stripe checkout/webhooks.
- Async listeners use `@Async("taskExecutor")` / `@Async("mailExecutor")`; subscription mutations publish `@TransactionalEventListener(..., AFTER_COMMIT)` events.

## API and security

- Public: `/auth/**`, OAuth2 routes, `/error`, `/favicon.ico`, `/actuator/health`, and `POST /app/v1/checkout/webhook/stripe`. Dev also permits `/public/**`.
- Everything else is authenticated; admin routes live under `/app/v1/administration/**` (and `/app/v2/administration/**`) and use `@PreAuthorize("hasRole('ADMIN')")`.
- API versions are `/app/v1/**` and `/app/v2/**`; some controllers use `${app.context-path.v1}` / `${app.context-path.v2}` properties while others hardcode the path — check the actual mapping before adding routes.
- `@EnableMethodSecurity` is active. Security is stateless JWT via `CustomAuthorizationFilter`, plus OAuth2 (Google/Facebook) and Redis-backed sessions/rate limits.

## Constraints

- Package name is `com.jame.dev.gymApp` (not `gym-app`).
- No Liquibase/Flyway — schema is managed solely by Hibernate `ddl-auto`.
- No static resources or templates.
- Custom validators live in `infrastructure/annotation` (`@EmailValid`, `@Minimum`, `@PositiveNum`, `@SortPropertyValid`, `@NoAdminRole`, `@NotEmptyNull`, `@NotNullObject`).
- `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` in `AppConfig`; page responses use `PageDto`/`SliceDto`.
- Virtual threads are enabled (`spring.threads.virtual.enabled=true`).
- MapStruct and Lombok are annotation processors configured in `pom.xml`; regenerate through Maven/IDE annotation processing after adding mappers/DTOs.
- Scheduler: daily notification cron `0 15 0 * * *` (`America/Mexico_City`, hardcoded in `NotifyExpirationScheduler`); Stripe reconciliation every 300000 ms.

## Pull request process

Follow this workflow when opening a PR (`gh` is not installed; use `git` + the GitHub MCP server):

1. **Inspect the change against `main` first.** Run `git diff main --stat` and review the full `git diff main` before staging anything.
2. **Stage explicitly, never blindly.** Prefer `git add <files changed>`. Avoid `git add .` / `git add -A` unless the user explicitly asks.
3. **Ask the user for the commit message.** Do not invent it. You may suggest one in repo style (imperative, `refactor:`/`feat:`/`fix:` prefix), but use exactly what the user provides.
4. **Push, then open the PR.** `git push -u origin <branch>` (set upstream on first push), then call `tools.github.create_pull_request` (owner `jame-dev13`, repo `GymAdmin`, base `main`).

### PR description structure

- **Description** — what the PR introduces / its purpose.
- **Main Changes** — the most relevant, substantive changes.
- **Minimal Changes** — formatting, typos, style, whitespace only.
- **Notes** — future improvements/key decisions, only product-related.

> If the PR does not contain several distinct changes, collapse `Main Changes` + `Minimal Changes` into a single **`Changes`** section.
